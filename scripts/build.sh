#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
python3 "$ROOT/workspace.py" >/dev/null
rm -rf "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build" "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVTranscoder"
mkdir -p "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes" "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/stubs" "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/dvd-spi-stubs" "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev"
if [[ -n "${SAGETV_JAR:-}" ]]; then
  CP="$SAGETV_JAR"
elif [[ -f "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/deps/stock/Sage.jar" ]]; then
  CP="$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/deps/stock/Sage.jar"
elif [[ "${ALLOW_SAGETV_STUBS:-false}" == true ]]; then
  javac --release 8 -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/stubs" "$ROOT"/tools/sagetv-stubs/sage/*.java
  CP="$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/stubs"
else
  echo 'ERROR: unmodified stock Sage.jar is required (set SAGETV_JAR or populate .deps/stock/Sage.jar)' >&2
  exit 2
fi
test -f "$CP" || test -d "$CP" || { echo "ERROR: SageTV compile contract missing: $CP" >&2; exit 2; }
javac --release 8 -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/dvd-spi-stubs" "$ROOT"/tools/dvd-spi-stubs/sage/*.java
COMPILE_CP="$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/dvd-spi-stubs"
printf '%s\n' "$COMPILE_CP" > "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/compile-classpath.txt"
find "$ROOT/src/main/java" -name '*.java' -print0 | xargs -0 javac --release 8 -cp "$COMPILE_CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes"
jar cf "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" -C "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes" . -C "$ROOT/src/main/resources" .
if jar tf "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" | grep -q '^sage/'; then
  echo 'ERROR: SageTV compile-contract classes leaked into the plugin JAR' >&2
  exit 3
fi
cp "$ROOT/launcher/SageTVTranscoder" "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVTranscoder"
chmod +x "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVTranscoder"
echo "Built dist/dev/SageTVFFmpegPlugin.jar and ABI-neutral Linux SageTVTranscoder launcher"
