#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
python3 "$ROOT/workspace.py" >/dev/null
bash "$ROOT/scripts/test-owned-process-api.sh"
STOCK_STV="${SAGETV_STOCK_STV:-$ROOT/../../workspace/opensagetv-vibe-build-env/tmp/deps/stock-reference/stvs/SageTV7/SageTV7.xml}"
if [[ ! -f "$STOCK_STV" && -f /workspace/stock-reference/stvs/SageTV7/SageTV7.xml ]]; then
  STOCK_STV=/workspace/stock-reference/stvs/SageTV7/SageTV7.xml
fi
GENERATED_STVI="$(mktemp)"
python3 "$ROOT/scripts/build_stvi.py" --stock-stv "$STOCK_STV" --output "$GENERATED_STVI"
cmp "$GENERATED_STVI" "$ROOT/stvi/SageTVFFmpegPlugin.stvi"
rm -f "$GENERATED_STVI"
python3 "$ROOT/scripts/test_stvi.py" --stvi "$ROOT/stvi/SageTVFFmpegPlugin.stvi" --stock-stv "$STOCK_STV"
python3 "$ROOT/scripts/test_launcher_fallback.py"
"$ROOT/scripts/build.sh" >/dev/null
mkdir -p "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes"
CP="$(cat "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/compile-classpath.txt")"
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/PluginSmokeTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/WindowsLauncherPreservationTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/CaptionSideChannelServiceTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/MimDirectSessionServiceTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/MimDirectHttpTest.java"
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/RuntimeBitrateControlTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/RuntimeBitrateSelfTestTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.RuntimeBitrateControlTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/CapabilitySnapshotCacheTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.CapabilitySnapshotCacheTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/MimRuntimeQueryOutputTest.java"
(
  QUERY_TEST_DIR="$(mktemp -d /tmp/vibe-query-output.XXXXXX)"
  trap 'case "$QUERY_TEST_DIR" in /tmp/vibe-query-output.*) test ! -L "$QUERY_TEST_DIR" && rm -rf -- "$QUERY_TEST_DIR";; esac' EXIT
  java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.MimRuntimeQueryOutputTest "$QUERY_TEST_DIR"
)
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/MimRuntimeCapabilityIdentityTest.java"
(
  CAPABILITY_TEST_DIR="$(mktemp -d /tmp/vibe-capability-identity.XXXXXX)"
  trap 'case "$CAPABILITY_TEST_DIR" in /tmp/vibe-capability-identity.*) test ! -L "$CAPABILITY_TEST_DIR" && rm -rf -- "$CAPABILITY_TEST_DIR";; esac' EXIT
  java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.MimRuntimeCapabilityIdentityTest "$CAPABILITY_TEST_DIR"
)
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.RuntimeBitrateSelfTestTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/BufferAdaptiveControllerTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.BufferAdaptiveControllerTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/BufferAdaptiveRampTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.BufferAdaptiveRampTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/OwnedTsBufferTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.OwnedTsBufferTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/ContinuousPushServiceTest.java"
PUSH_TEST_DIR="$(mktemp -d)"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.ContinuousPushServiceTest "$PUSH_TEST_DIR"
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/ContinuousPushWindowsTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.ContinuousPushWindowsTest "$PUSH_TEST_DIR/windows"
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/PushAudioMenuTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.PushAudioMenuTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/CompletedSourceProbeCacheTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/MimThumbnailJobTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/ScrubPreviewCacheTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/ScrubPreviewHttpTest.java"
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/StockDvdStreamServiceTest.java"
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectWatchSnapshotTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectWatchRecoveryTicketsTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectWatchRestoreCoordinatorTest.java" \
  "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectWatchRecoveryHttpTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectWatchSnapshotTest
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectWatchRecoveryTicketsTest
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectWatchRestoreCoordinatorTest
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectOutputOptionsTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectOutputOptionsTest
javac --release 8 -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP" -d "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" "$ROOT/tests/org/opensagetv/vibe/ffmpeg/DirectAudioSelectionTest.java"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectAudioSelectionTest
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.CompletedSourceProbeCacheTest "$TMP/probe-cache"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.MimThumbnailJobTest "$TMP/thumbnail-job"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.ScrubPreviewCacheTest "$TMP/scrub-preview"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.ScrubPreviewHttpTest "$TMP/scrub-preview-http"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:${CP%%:*}:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" \
  org.opensagetv.vibe.ffmpeg.StockDvdStreamServiceTest "$TMP/stock-dvd-service"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.DirectWatchRecoveryHttpTest "$TMP/watch-recovery-http"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.PluginSmokeTest "$TMP"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.WindowsLauncherPreservationTest "$TMP/windows-preservation"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.CaptionSideChannelServiceTest "$TMP/caption-service"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.MimDirectSessionServiceTest "$TMP/direct-service"
java -cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/classes:$CP:$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/test-classes" org.opensagetv.vibe.ffmpeg.MimDirectHttpTest "$TMP/direct-http"

# Native bridge argument/exit-code passthrough.
mkdir -p "$TMP/plugins/SageTVFFmpegPlugin/runtime"
cat > "$TMP/plugins/SageTVFFmpegPlugin/runtime/ffmpeg_MIM" <<'SH'
#!/bin/sh
printf '%s\n' "$@" > "$(dirname "$0")/args.txt"
exit 23
SH
chmod +x "$TMP/plugins/SageTVFFmpegPlugin/runtime/ffmpeg_MIM"
printf '[general]\nenabled=true\n' > "$TMP/plugins/SageTVFFmpegPlugin/runtime/ffmpeg.real.ini"
cp "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVTranscoder" "$TMP/SageTVTranscoder"
cat > "$TMP/ffmpeg" <<'SH'
#!/bin/sh
exit 0
SH
chmod +x "$TMP/ffmpeg"
STOCK_BEFORE="$(sha256sum "$TMP/ffmpeg" | cut -d' ' -f1)"
set +e
"$TMP/SageTVTranscoder" -i "file with space.ts" -f mpegts >/dev/null 2>&1
RC=$?
set -e
[[ "$RC" == 23 ]]
grep -Fx -- '-i' "$TMP/plugins/SageTVFFmpegPlugin/runtime/args.txt" >/dev/null
grep -Fx -- 'file with space.ts' "$TMP/plugins/SageTVFFmpegPlugin/runtime/args.txt" >/dev/null

# A missing or removed plugin runtime must delegate to SageTV's stock ffmpeg
# so a partial install, disabled plugin, or uninstall cannot break playback.
rm "$TMP/plugins/SageTVFFmpegPlugin/runtime/ffmpeg_MIM"
cat > "$TMP/ffmpeg" <<'SH'
#!/bin/sh
printf '%s\n' "$@" > "$(dirname "$0")/stock-args.txt"
exit 29
SH
chmod +x "$TMP/ffmpeg"
set +e
"$TMP/SageTVTranscoder" -i "stock fallback.ts" -f mpegts >/dev/null 2>&1
RC=$?
set -e
[[ "$RC" == 29 ]]
grep -Fx -- 'stock fallback.ts' "$TMP/stock-args.txt" >/dev/null
[[ "$(sha256sum "$TMP/ffmpeg" | cut -d' ' -f1)" != "$STOCK_BEFORE" ]]
# The bridge never writes stock ffmpeg. Re-establish a stable hash and prove
# plugin invocation leaves it byte-identical.
STOCK_BEFORE="$(sha256sum "$TMP/ffmpeg" | cut -d' ' -f1)"
set +e
"$TMP/SageTVTranscoder" -version >/dev/null 2>&1
set -e
[[ "$(sha256sum "$TMP/ffmpeg" | cut -d' ' -f1)" == "$STOCK_BEFORE" ]]
echo "LauncherSmokeTest PASS"
