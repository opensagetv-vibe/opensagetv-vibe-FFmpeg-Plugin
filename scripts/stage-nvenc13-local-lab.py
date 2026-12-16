#!/usr/bin/env python3
"""Stage a private NVENC-13.0 runtime through the stock plugin catalog.

This is restricted to the named, isolated local-PC SageTV Docker lab. Staging
does not install files: SageTV's normal plugin manager must own installation.
"""
from __future__ import annotations

import argparse
import copy
import hashlib
import json
import subprocess
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

CONTAINER = "stock020-local-a2000-lab"
SERVER = "/opt/sagetv/server"
PREFIX = "plugins/SageTVFFmpegPlugin/runtime/"
VERSION = "0.1.43.20261215.1"


def docker(*args: str) -> bytes:
    return subprocess.run(["docker", *args], check=True, capture_output=True).stdout


def token() -> str:
    props = docker("exec", CONTAINER, "cat", SERVER + "/Sage.properties").decode()
    matches = [line.split("=", 1)[1].strip() for line in props.splitlines()
               if line.startswith("vibe/core_mcp/token=")]
    if len(matches) != 1 or len(matches[0]) != 64:
        raise RuntimeError("Exact local MCP token unavailable")
    return matches[0]


def activity() -> dict:
    request = urllib.request.Request(
        "http://127.0.0.1:18370/v1/control",
        data=urllib.parse.urlencode({"action": "server.activity"}).encode(),
        headers={"Authorization": "Bearer " + token()}, method="POST")
    with urllib.request.urlopen(request, timeout=10) as response:
        row = json.load(response)
    if not row.get("ok") or not row.get("safeToRestart") or any(
        row.get(key) != 0 for key in
        ("recordingCount", "uiContextCount", "connectedClientCount")):
        raise RuntimeError("Local lab activity is not verified idle")
    return {key: row[key] for key in
            ("recordingCount", "uiContextCount", "connectedClientCount")}


def verify_stock() -> dict:
    """Check the active official release, not the image's older build manifest."""
    manifest = json.loads(docker("exec", CONTAINER, "cat",
                                 SERVER + "/.sagetv-gpu-stock/release.json"))
    files = manifest.get("files")
    if not isinstance(files, dict) or len(files) < 20 or not manifest.get("url", "").startswith(
            "https://github.com/OpenSageTV/"):
        raise RuntimeError("Active stock-release manifest is not trusted")
    protected = docker("exec", CONTAINER, "cat",
                       "/usr/local/share/sagetv-stock/protected.sha256").decode()
    names = [line.split("  ", 1)[1] for line in protected.splitlines()]
    if len(names) != 20 or any(name not in files for name in names):
        raise RuntimeError("Protected stock-file inventory changed")
    if any(name.startswith("/") or ".." in Path(name).parts for name in names):
        raise RuntimeError("Invalid stock-release file path")
    hashes = docker("exec", "-w", SERVER, CONTAINER, "sha256sum", *names).decode()
    actual = {line.split("  ", 1)[1]: line.split("  ", 1)[0] for line in hashes.splitlines()}
    if any(actual.get(name) != files[name] for name in names):
        raise RuntimeError("Active official stock-release bytes differ")
    return {"version": manifest["version"], "verifiedFiles": len(names)}


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--stage", action="store_true",
                        help="Copy only to the isolated lab's developer catalog")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[3]
    source = root / "workspace/opensagetv-vibe-ffmpeg-mim/output/plugin/OpenSageTVVibeMIMRuntimeLinux-0.4.40.zip"
    candidate = root / "workspace/opensagetv-vibe-ffmpeg-mim/output/linux-x64-nv13/ffmpeg.real"
    output = root / "workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/active/FFMPEG-COMPAT-001"
    output.mkdir(parents=True, exist_ok=True)
    if not source.is_file() or not candidate.is_file():
        raise RuntimeError("Exact qualified source or compatibility engine missing")
    if docker("inspect", CONTAINER, "--format", "{{.Name}}").strip() != ("/" + CONTAINER).encode():
        raise RuntimeError("Isolated container identity changed")
    old = ET.fromstring(docker("exec", CONTAINER, "cat", SERVER + "/SageTVPluginsV9.xml"))
    entries = [entry for entry in old.findall("SageTVPlugin")
               if entry.findtext("Identifier") == "SageTVFFmpegPluginLinux"]
    if len(entries) != 1 or entries[0].findtext("Version") != "0.1.42":
        raise RuntimeError("Expected installed public plugin descriptor missing")
    entry = copy.deepcopy(entries[0])
    packages = entry.findall("Package")
    if len(packages) != 3 or packages[2].findtext("PackageType") != "System" or \
            "OpenSageTVVibeMIMRuntimeLinux-0.4.40.zip" not in packages[2].findtext("Location", ""):
        raise RuntimeError("Unexpected runtime package descriptor")
    archive = output / ("OpenSageTVVibeMIMRuntimeLinux-nv13-" + VERSION + ".zip")
    if not archive.exists():
        with zipfile.ZipFile(source) as original, zipfile.ZipFile(archive, "w") as target:
            names = original.namelist()
            if names.count(PREFIX + "ffmpeg.real") != 1 or len(names) != 5:
                raise RuntimeError("Unexpected source runtime contents")
            for item in original.infolist():
                payload = candidate.read_bytes() if item.filename == PREFIX + "ffmpeg.real" else original.read(item)
                target.writestr(item, payload)
    with zipfile.ZipFile(archive) as existing:
        if hashlib.sha256(existing.read(PREFIX + "ffmpeg.real")).digest() != hashlib.sha256(
                candidate.read_bytes()).digest() or len(existing.namelist()) != 5:
            raise RuntimeError("Existing private package differs from candidate")
    entry.find("Version").text = VERSION
    packages[2].find("Location").text = (
        "file://" + SERVER + "/SageTVPluginsDev.d/" + archive.name)
    packages[2].find("MD5").text = hashlib.md5(archive.read_bytes()).hexdigest()
    catalog = output / "SageTVPluginsDev.xml"
    if not catalog.exists():
        root_xml = ET.Element("PluginRepository", {"version": VERSION})
        root_xml.append(entry)
        ET.ElementTree(root_xml).write(catalog, encoding="utf-8", xml_declaration=True)
    elif ET.parse(catalog).getroot().findtext("SageTVPlugin/Version") != VERSION:
        raise RuntimeError("Existing private catalog differs")
    result = {"version": VERSION, "runtimeSha256": hashlib.sha256(archive.read_bytes()).hexdigest(),
              "candidateSha256": hashlib.sha256(candidate.read_bytes()).hexdigest(),
              "staged": False, "normalPluginInstallPending": True}
    if args.stage:
        result["activity"] = activity()
        result["activeStockRelease"] = verify_stock()
        if docker("exec", CONTAINER, "sh", "-lc",
                  "test ! -e " + SERVER + "/SageTVPluginsDev.xml && echo absent").strip() != b"absent":
            raise RuntimeError("Developer catalog already exists")
        docker("exec", CONTAINER, "mkdir", "-p", SERVER + "/SageTVPluginsDev.d")
        docker("cp", str(archive), CONTAINER + ":" + SERVER + "/SageTVPluginsDev.d/" + archive.name)
        docker("cp", str(catalog), CONTAINER + ":" + SERVER + "/SageTVPluginsDev.xml")
        result["staged"] = True
    print(json.dumps(result, indent=2))


if __name__ == "__main__":
    main()
