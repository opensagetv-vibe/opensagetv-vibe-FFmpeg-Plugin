#!/usr/bin/env python3
"""Submit one exact private NVENC compatibility package to stock MCP manager."""
from __future__ import annotations

import importlib.util
import json
import time
import urllib.parse
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
STAGE = ROOT / "projects/opensagetv-vibe-FFmpeg-Plugin/scripts/stage-nvenc13-local-lab.py"
RECEIPT = ROOT / "workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/active/FFMPEG-COMPAT-001/install.json"
VERSION = "0.1.43.20261215.1"
PLUGIN = "SageTVFFmpegPluginLinux"


def main() -> None:
    spec = importlib.util.spec_from_file_location("stage_nv13", STAGE)
    stage = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(stage)
    if RECEIPT.exists():
        raise RuntimeError("Existing install receipt; inspect its job, never replay")
    state = {"plugin": PLUGIN, "expectedVersion": VERSION,
             "activityBefore": stage.activity(), "submitted": False}
    def call(action: str, **args: str) -> dict:
        body = urllib.parse.urlencode({"action": action, **args}).encode()
        request = urllib.request.Request("http://127.0.0.1:18370/v1/control",
                                         data=body,
                                         headers={"Authorization": "Bearer " + stage.token()},
                                         method="POST")
        with urllib.request.urlopen(request, timeout=20) as response:
            row = json.load(response)
        if not row.get("ok"):
            raise RuntimeError("MCP action failed: " + str(row.get("error", action)))
        return row
    catalog = call("plugin.inspect", plugin_id=PLUGIN, refresh="true")
    if catalog.get("version") != VERSION or catalog.get("installedVersion") == VERSION or \
            not catalog.get("compatible") or not catalog.get("catalogCheckpoint"):
        raise RuntimeError("Exact compatible catalog checkpoint unavailable")
    state["catalogCheckpoint"] = catalog["catalogCheckpoint"]
    RECEIPT.parent.mkdir(parents=True, exist_ok=True)
    state["submitted"] = True
    RECEIPT.write_text(json.dumps(state, indent=2) + "\n")
    try:
        job = call("plugin.install", plugin_id=PLUGIN, expected_version=VERSION,
                   catalog_checkpoint=catalog["catalogCheckpoint"],
                   confirm="true", activate="true")
        state["job"] = job
        RECEIPT.write_text(json.dumps(state, indent=2) + "\n")
        deadline = time.monotonic() + 240
        while not job.get("terminal"):
            if time.monotonic() > deadline:
                raise TimeoutError("Inspect saved job ID; do not resubmit")
            time.sleep(2)
            job = call("plugin.install_status", job_id=job["jobId"])
            state["job"] = job
            RECEIPT.write_text(json.dumps(state, indent=2) + "\n")
        state["installed"] = call("plugin.inspect", plugin_id=PLUGIN)
        if job.get("phase") not in ("complete", "restart_required"):
            raise RuntimeError("Install failed; inspect saved job")
    finally:
        RECEIPT.write_text(json.dumps(state, indent=2) + "\n")
    print(json.dumps({"phase": job.get("phase"), "jobId": job.get("jobId"),
                      "installedVersion": state["installed"].get("installedVersion"),
                      "receipt": str(RECEIPT)}, indent=2))


if __name__ == "__main__":
    main()
