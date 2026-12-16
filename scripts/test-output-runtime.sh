#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
python3 "$ROOT/workspace.py" >/dev/null
MIM_ROOT="${MIM_ROOT:-/project}"
CP="$(cat "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/compile-classpath.txt")"
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectOutputRuntimeTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectOutputRuntimeTest "$scratch" "$MIM_ROOT/output/linux-x64"
