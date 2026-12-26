#!/usr/bin/env python3
"""Stage exact backup-lifecycle candidate packages for stock plugin-manager tests.

No installed file is copied/replaced here. The existing FFmpeg/MIM runtime
package and all unrelated catalog entries stay byte-for-byte equivalent.
"""
import argparse
import hashlib
import importlib.util
import io
import json
import os
from pathlib import Path
import stat
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parents[1]
PROJECT = "opensagetv-vibe-FFmpeg-Plugin"
VERSION = "0.1.44.20261224.4"


def module(path, name):
    spec = importlib.util.spec_from_file_location(name, path)
    result = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(result)
    return result


def archive(items):
    stream = io.BytesIO()
    with zipfile.ZipFile(stream, "w", zipfile.ZIP_DEFLATED) as output:
        for name, data, mode in sorted(items):
            info = zipfile.ZipInfo(name, (2026, 12, 24, 0, 0, 0))
            info.create_system = 3
            info.external_attr = (stat.S_IFREG | mode) << 16
            info.compress_type = zipfile.ZIP_DEFLATED
            output.writestr(info, data)
    return stream.getvalue()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("server", choices=("vibe", "windows_fixed"))
    args = parser.parse_args()
    data_root = Path(os.environ["SAGETV_DATA_ROOT"]).resolve()
    data = data_root / PROJECT
    source = data / "tmp/FFMPEG-BACKUP-001/candidate"
    jar = (source / "SageTVFFmpegPlugin.jar").read_bytes()
    with zipfile.ZipFile(io.BytesIO(jar)) as compiled:
        classes = [compiled.read(name) for name in compiled.namelist() if name.endswith(".class")]
        if (not any(b"SageTVTranscoder.original.exe" in code for code in classes)
                or not any(b"ffmpeg.original" in code for code in classes)
                or any(name.startswith("sage/") for name in compiled.namelist())):
            raise RuntimeError("Candidate Java backup logic unavailable or bundled Core class present")
    if args.server == "vibe":
        plugin_id, system_name = "SageTVFFmpegPluginLinux", "SageTVTranscoder"
        launcher = (source / system_name).read_bytes()
        system_items = [("SageTVTranscoder", launcher, 0o755),
                        ("plugins/SageTVFFmpegPlugin/launcher/SageTVTranscoder", launcher, 0o755)]
        base = "/mnt/user/appdata/sagetvopen-sagetv-server-java11-gpu/server"
        uri = "file:///opt/sagetv/server/SageTVPluginsDev.d/"
    else:
        plugin_id, system_name = "SageTVFFmpegPluginWinx64", "SageTVTranscoder.exe"
        launcher = (source / system_name).read_bytes()
        if b"SageTVTranscoder.original.exe" not in launcher:
            raise RuntimeError("Candidate Windows bridge fallback unavailable")
        system_items = [("plugins/SageTVFFmpegPlugin/launcher/SageTVTranscoder.exe", launcher, 0o755)]
        base = "C:/Program Files/SageTV/SageTV"
        uri = "file:///C:/Program%20Files/SageTV/SageTV/SageTVPluginsDev.d/"
    blobs = {
        "JAR": archive([("SageTVFFmpegPlugin.jar", jar, 0o644)]),
        "System": archive(system_items),
    }
    output = data / "output/results/FFMPEG-BACKUP-001" / args.server
    output.mkdir(parents=True, exist_ok=True)
    receipt = output / (VERSION + "-stage.json")
    if receipt.exists():
        raise RuntimeError("Stage receipt exists; inspect before retry")
    web = ROOT.parent.parent.parent.parent.parent.parent / "projects/opensagetv-vibe-WebClient-Plugin"
    # A nested Git worktree lives in workspace/<project>/tmp/worktrees/<name>.
    if not web.is_dir():
        web = data_root.parent / "projects/opensagetv-vibe-WebClient-Plugin"
    commission = module(web / "scripts/commission-mobile.py", "commission")
    cfg = commission.configuration(args.server)
    activity = commission.activity(cfg)
    if not activity.get("safeToRestart") or any(activity[k] != 0 for k in
            ("recordingCount", "uiContextCount", "connectedClientCount")):
        raise RuntimeError("Server is not independently idle")
    if args.server == "vibe":
        ssh = commission.ssh(cfg)
    else:
        helper = module(web / "tests/windows_encoder_evidence.py", "windows_encoder_evidence")
        ssh = helper.WindowsEncoderEvidence(web, "0" * 32, server="windows_fixed").client
    try:
        catalog = base + "/SageTVPluginsDev.xml"
        directory = base + "/SageTVPluginsDev.d"
        with ssh.open_sftp() as sftp:
            if not stat.S_ISREG(sftp.lstat(catalog).st_mode) or not stat.S_ISDIR(sftp.lstat(directory).st_mode):
                raise RuntimeError("Unexpected local catalog/staging path")
            with sftp.open(catalog, "rb") as stream:
                original = stream.read()
            tree = ET.fromstring(original, parser=ET.XMLParser(target=ET.TreeBuilder(insert_comments=True)))
            entries = [item for item in tree.findall("SageTVPlugin") if item.findtext("Identifier") == plugin_id]
            if len(entries) != 1:
                raise RuntimeError("Expected one exact FFmpeg descriptor")
            entry = entries[0]
            packages = entry.findall("Package")
            if [x.findtext("PackageType") for x in packages] != ["JAR", "System", "System"]:
                raise RuntimeError("Unexpected FFmpeg package layout")
            retained_runtime = ET.tostring(packages[2])
            entry.find("Version").text = VERSION
            staged = {}
            for index, kind in enumerate(("JAR", "System")):
                name = f"{plugin_id}-{kind.lower()}-{VERSION}.zip"
                path = directory + "/" + name
                try:
                    sftp.lstat(path)
                except FileNotFoundError:
                    pass
                else:
                    raise RuntimeError("Staged candidate exists; inspect before retry")
                packages[index].find("Location").text = uri + name
                packages[index].find("MD5").text = hashlib.md5(blobs[kind]).hexdigest()
                staged[kind] = (path, blobs[kind])
            if ET.tostring(packages[2]) != retained_runtime:
                raise RuntimeError("Existing FFmpeg/MIM runtime package changed")
            replacement = ET.tostring(tree, encoding="utf-8", xml_declaration=True)
            for path, blob in staged.values():
                with sftp.open(path, "wb") as stream:
                    stream.set_pipelined(True)
                    stream.write(blob)
                with sftp.open(path, "rb") as stream:
                    if hashlib.sha256(stream.read()).digest() != hashlib.sha256(blob).digest():
                        raise RuntimeError("Staged package hash mismatch")
            with sftp.open(catalog, "rb") as stream:
                if stream.read() != original:
                    raise RuntimeError("Concurrent catalog change")
            (output / (VERSION + "-catalog-original.xml")).write_bytes(original)
            with sftp.open(catalog, "wb") as stream:
                stream.write(replacement)
            with sftp.open(catalog, "rb") as stream:
                if stream.read() != replacement:
                    raise RuntimeError("Catalog readback differs")
        receipt.write_text(json.dumps({
            "server": args.server, "pluginId": plugin_id, "version": VERSION,
            "beforeActivity": {k: activity[k] for k in ("recordingCount", "uiContextCount", "connectedClientCount")},
            "jarSha256": hashlib.sha256(jar).hexdigest(),
            "launcherSha256": hashlib.sha256(launcher).hexdigest(),
            "stagedPackages": {kind: hashlib.sha256(blob).hexdigest() for kind, (_, blob) in staged.items()},
            "runtimePackagePreserved": True, "installation": "PENDING_STOCK_PLUGIN_MANAGER",
        }, indent=2) + "\n", encoding="utf-8")
        print(json.dumps({"server": args.server, "version": VERSION, "receipt": str(receipt)}))
    finally:
        ssh.close()


if __name__ == "__main__":
    main()
