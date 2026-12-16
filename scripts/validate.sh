#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
python3 "$ROOT/workspace.py" >/dev/null

test -f "$ROOT/AGENTS.md"
test -f "$ROOT/README.md"
test -f "$ROOT/HANDOFF.md"
test -f "$ROOT/TASKS.md"
test -f "$ROOT/WORKFLOW.md"
test -f "$ROOT/CHANGELOG.md"
test -f "$ROOT/THIRD_PARTY_NOTICES.md"
test -f "$ROOT/LICENSE"
test -f "$ROOT/VERSION"
test -f "$ROOT/release-deletions.lst"
test -f "$ROOT/workspace.py"
test "$(tr -d '\r\n' < "$ROOT/VERSION")" = "$(sed -n 's/^VERSION=//p' "$ROOT/release.properties" | tr -d '\r')"
test "$(tr -d '\r\n' < "$ROOT/VERSION")" = "$(sed -n 's/^PLUGIN_VERSION=//p' "$ROOT/release.properties" | tr -d '\r')"
grep -Fq "public static final String VERSION = \"$(tr -d '\r\n' < "$ROOT/VERSION")\";" \
  "$ROOT/src/main/java/org/opensagetv/vibe/ffmpeg/SageTVFFmpegPlugin.java"
test -x "$ROOT/dev.sh"
test -x "$ROOT/update.sh"
test -x "$ROOT/scripts/build.sh"
test -x "$ROOT/scripts/test.sh"
test -x "$ROOT/scripts/build_stvi.py"
grep -Fq -- '-ProjectRoot "%~dp0."' "$ROOT/create_ai_handoff_zip.cmd"

# Windows must not leave MIM/FFmpeg jobs alive when stock SageTV replaces a
# Fixed-transcoding process during seek or stream recovery.
grep -Fq 'JOB_OBJECT_LIMIT_KILL_ON_JOB_CLOSE' "$ROOT/launcher/SageTVTranscoderLauncher.cpp"
grep -Fq 'CREATE_SUSPENDED' "$ROOT/launcher/SageTVTranscoderLauncher.cpp"
grep -Fq 'AssignProcessToJobObject' "$ROOT/launcher/SageTVTranscoderLauncher.cpp"

if find "$ROOT" -type f \( -name 'Sage.jar' -o -name 'ffmpeg.real.ini' \) \
    -not -path "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/deps/*" -not -path "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/build/*" -not -path "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/*" \
    -print -quit | grep -q .; then
  echo 'ERROR: private/live runtime file present in publishable source' >&2
  exit 1
fi

if [[ -f "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" ]]; then
  ! jar tf "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" | grep -q '^sage/'
  jar tf "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" | grep -Fxq 'META-INF/services/sage.DVDStreamTransformProvider'
  if strings "$ROOT/../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar" | grep -E 'VIBE_|MEDIA_STATE_URL|DVD_REMOTE_NAV|MiniDVDStreamTranscoder' >/dev/null; then
    echo 'ERROR: plugin references a Vibe-only Core protocol/symbol' >&2
    exit 1
  fi
fi

echo 'PASS: stock Sage.jar and repository source contracts'
