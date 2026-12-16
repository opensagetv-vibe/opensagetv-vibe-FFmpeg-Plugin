#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
output=../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/process-api-test-classes
mkdir -p "$output"
javac --release 8 -d "$output" \
  src/main/java/org/opensagetv/vibe/ffmpeg/OwnedProcessStop.java \
  src/main/java/org/opensagetv/vibe/ffmpeg/OwnedProcessControl.java \
  src/main/java/org/opensagetv/vibe/ffmpeg/WindowsJobProcessStop.java \
  src/main/java/org/opensagetv/vibe/ffmpeg/RuntimePaths.java \
  tests/processapi/ExternalOwnedProcessControlSmoke.java \
  tests/processapi/WindowsJobProcessStopTest.java
java -cp "$output" org.opensagetv.processapitest.ExternalOwnedProcessControlSmoke
java -cp "$output" org.opensagetv.vibe.ffmpeg.WindowsJobProcessStopTest
