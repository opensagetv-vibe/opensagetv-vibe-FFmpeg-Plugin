#!/usr/bin/env python3
"""Run the real Windows bridge against harmless Windows executable stand-ins."""

import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = (ROOT / "../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp").resolve()
BRIDGE = Path(os.environ["SAGETV_WINDOWS_BRIDGE_TEST_EXE"]) if os.environ.get("SAGETV_WINDOWS_BRIDGE_TEST_EXE") else DATA.parent / "output/dist/dev/SageTVTranscoder.exe"


def run(path, env):
    return subprocess.run([str(path)], env=env, capture_output=True, text=True, timeout=10)


def main():
    if os.name != "nt":
        print("SKIP: Windows launcher execution requires Windows")
        return 0
    assert BRIDGE.is_file(), f"build Windows launcher first: {BRIDGE}"
    system = Path(os.environ["SystemRoot"]) / "System32"
    expected_stock = run(system / "whoami.exe", os.environ).stdout.strip()
    expected_plugin = run(system / "hostname.exe", os.environ).stdout.strip()
    assert expected_stock and expected_plugin and expected_stock != expected_plugin
    DATA.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="windows-launcher-", dir=DATA) as temp:
        home = Path(temp) / "SageTV test home"
        runtime = home / "plugins/SageTVFFmpegPlugin/runtime"
        launcher = home / "plugins/SageTVFFmpegPlugin/launcher"
        runtime.mkdir(parents=True)
        launcher.mkdir(parents=True)
        root = home / "SageTVTranscoder.exe"
        canonical = launcher / "SageTVTranscoder.exe"
        original = home / "SageTVTranscoder.original.exe"
        shutil.copy2(BRIDGE, root)
        shutil.copy2(BRIDGE, canonical)
        shutil.copy2(system / "whoami.exe", original)
        shutil.copy2(system / "hostname.exe", runtime / "ffmpeg_MIM.exe")
        shutil.copy2(system / "hostname.exe", runtime / "ffmpeg.real.exe")
        ini = runtime / "ffmpeg.real.ini"
        env = dict(os.environ)
        env.pop("SAGETV_FFMPEG_MIM_INI", None)
        ini.write_text("[general]\nenabled=false\n", encoding="utf-8")
        for path in (root, canonical):
            result = run(path, env)
            assert result.returncode == 0, result.stderr
            assert result.stdout.strip() == expected_stock, (path, result.stdout)
        ini.write_text("[general]\nenabled=true\n", encoding="utf-8")
        result = run(root, env)
        assert result.returncode == 0 and result.stdout.strip() == expected_plugin, result
        ini.write_text("[general]\nenabled=false\n", encoding="utf-8")
        original.unlink()
        result = run(root, env)
        assert result.returncode == 0 and result.stdout.strip() == expected_plugin, result
        shutil.copy2(BRIDGE, original)
        result = run(root, env)
        assert result.returncode == 0 and result.stdout.strip() == expected_plugin, "bridge-backup recursion"
        (runtime / "ffmpeg.real.exe").unlink()
        result = run(root, env)
        assert result.returncode == 127 and "runtimes missing" in result.stderr, result
    print("PASS: real Windows launcher routes disabled MIM to preserved original, "
          "then compatibility fallback without ffmpeg.exe")
    return 0


if __name__ == "__main__":
    sys.exit(main())
