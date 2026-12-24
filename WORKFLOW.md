# Common project workflow

When publishing a fix for a public issue, update the qualified repository and
plugin catalog, then reply with the release and exact verification scope. Leave
the issue open for the user to close; avoid GitHub auto-closing keywords in
commits and pull requests.

## Current local storage

Run this project's `python workspace.py` from any directory to recreate
`../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp`, `output` and `persistent`.
Build/test/run entrypoints use these external folders; source stays here.
`tmp` holds caches/staging/active captures; `output` holds packages, fixtures
and compact results; `persistent` holds local settings, credentials and keys.
Do not delete the whole workspace without backing up persistent data and
private email. Missing folders are recreated; missing unique contents are not.
Retire obsolete owned data to `workspace/_deleteme/opensagetv-vibe-FFmpeg-Plugin/` with its
original relative path. Never empty it automatically. Emails belong only in
`workspace/_EMAIL/` and never in Git/packages. Older artifact paths below are
historical; see `workspace/shared/output/STOCK-CLEANUP-001/LAYOUT_MOVES.jsonl`
for the hash-verified relocation map. Shared scripts now live in
`projects/shared/scripts/`, but this project's initializer is self-contained.

## Task evidence lifecycle (current workspace layout)

Use this project's `python workspace.py` before writing task data. Active raw
captures, logs and staging belong in `../../workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/active/<task-ID>/`;
compact results belong in `../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/<task-ID>/`.
The root `../../artifacts/` path and project-local `artifacts/` capture roots
are legacy paths, not destinations for new output. Update old tool arguments
before running them; do not recreate those folders.

At task closure, preserve the compact result and any unresolved failure or
canonical input. Preview `python -B ../shared/scripts/workspace-artifacts.py
retire --project opensagetv-vibe-FFmpeg-Plugin --task TASK-001 --reason "completed and reviewed"`,
then rerun with `--execute` in the same session after checking the exact
source/destination. This moves redundant raw data to
`../../workspace/_deleteme/opensagetv-vibe-FFmpeg-Plugin/tmp/active/<task-ID>/` with a verified
receipt; it never permanently deletes it. If evidence is mixed, first isolate
only the reviewed redundant files and use the exact-path retirement tool.
Run `python -B ../shared/scripts/workspace-artifacts.py audit` after the test
session to catch old roots and result-backed raw folders that still need review.
A result is a review candidate, not automatic proof that all raw data is safe
to retire. The canonical cleanup report is
`../../workspace/shared/output/CLEANUP_REPORT.md`.


Cold capability queries may need more time than ordinary status. The bounded
metadata-only15s subprocess budget has an8s real-response regression; status
retains7s. Do not declare an absent in-place controller a hardware limitation
when metadata discovery timed out. Qualify actual requested/negotiated control
and same-encoder output; never count a playable fixed fallback as a rate pass.

Windows NVENC qualification uses MIM-WIN-002 / FFMPEG-WIN-002 with explicit
Windows native revisions, not a Linux result. Run the bounded synthetic
settings bitrate test while independently idle, then Non-Pro HLS/stock
Transcoded Push and both host browsers. Keep engines/live INI/Core unchanged.
Normal plugin-manager updates must retain ALL required package types even
when their bytes are unchanged: omitting the canonical launcher System package
lets SageTV remove it during replacement and restore stock routing. Inspect
the saved terminal job and installed bytes before any new submission/restart.
Do not replay an install merely because post-restart capability probing is
still running. Verify canonical/root launcher hashes as well as the plugin JAR.

ADAPT-003: qualify recurring real low-buffer pressure across segment refills,
not merely a single downshift. Preserve pressure only within its bounded age;
healthy reserve and quiet/isolated pressure reset it. Keep cooldown, min/max,
epoch/eligibility/Stop and handoff guards, with fail-before and old negatives.
Account for audio/mux/request overhead when testing a minimum against a cap;
never silently change a saved minimum to make a test pass. Shared Java policy
does not certify an Android consumer; native audit/integration remains held
under TRANSPORT-011/012/010 until explicitly started.

ADAPT-002: keep startup/rate-memory capability optional and old observe advice
unchanged. Test range/epoch/source/age/clock/pressure and ineligible/override
learning negatives with existing policy suites. Java-only manager updates must
diff installed JAR entries, preserve native packages/engines/INI/Core and verify
actual consumer calls after the guarded restart. Web's constrained proxy proves
only its stated host scope:800kbps downshift alone is not smooth playback or
physical VPN qualification. Preserve WEB-139's compact timing/failure limits and
Android's007/008/009/010/011/012 explicit hold; no inherited device PASS.

SETTINGS-005: validate immutable hardwareBackend, negotiate the runtime revision
and verify actual matching hardware/encoder before returning a pinned session.
Never change authoritative INI to satisfy a single client. Run Direct output
and old-wrapper negative tests, native backend scope tests, then the explicit
`scripts/commission-hardware-backend.py --run-stock232` owned API gate while
independently idle. It checks QSV/VAAPI Legacy/responsive output, seek and quality
prepare/abort using real segments, not browser rendering or hardware menu intent.
Follow normal manager installation, protected-stock hashes and independent
activity guards; use affected Non-Pro playback gates for client certification.

General MCP installation now supersedes FIXED-002's legacy UI workaround:
MCP-PLUGIN-INSTALL-001/runtime26 on stock232 supports any compatible configured
repository or administrator-registered local XML/ZIP catalog plugin. Use
sage_plugin_catalog / sage_plugin_inspect, then sage_plugin_install with exact
version/catalogCheckpoint/confirmation and poll sage_plugin_install_status.
Do not use the old fixed-ID plugin.commission_install route for FFmpeg. This
still invokes the stock manager; no arbitrary API/expression/registry/JAR seed.
Pending RESTART means staged, not runtime-loaded: independently wait for actual
recording/UI/client idle, then use the separately authorized guarded restart.
Verify installed wrapper/classes/stock hashes before affected consumer tests.
For Direct continuous HTTP/WebSocket in Docker bridge mode, compare the
plugin-advertised `continuousTsPort` with the actual published host/container
port and client reachability **before** attributing `Connection refused` to
Media3, WebKit or GPU decode. The fixed listener defaults to TCP31911; publish
the same number externally. Host-network Unraid needs no Docker port map.
If binding fails, require advertised revision0 and verify HLS fallback. Never
count API port reachability alone as continuous data-port reachability.
Only a legacy server missing these controls needs the one-time normal STV
bootstrap. A retiring UI is not idle; never change its count to satisfy a gate.

ADAPT-001 test control uses MCP-ADAPT-TEST-001, never a shared INI bitrate edit.
Match testSessionId from the owned client's buffer response to the provider's
session list, then use confirm + expected revision and a 15..300s lease. Preserve
min/max, pause/readiness and the separate two-attempt manual-test safeguard. Readback overrideKbps is a
request, observedKbps is the latest encoder target reported by its owner; neither
is independent output measurement or video proof. Clear with fresh revision in
finally; expiry backs up cleanup. No automatic retry of an uncertain mutation.

ADAPT-006 automatic advice keeps one pending target until eligible current-rate
confirmation. Only prompt eligible observations of the unchanged old rate spend
its60s unconfirmed budget; pauses, missing reports and producer-unready time do
not. Two consecutive unconfirmed attempts stop further automatic switching.
Exact presented commits reset the Web/Android/Direct custody attempt counters,
never their60s cooldown timestamp. Preparation, seek, abort, stale frames or an
ambiguous commit do not reset them. Exercise a full virtual2000-to-8000 ramp,
failure and success-reset negatives in each owning suite, then separately
qualify actual consumers. Unit/fake-producer success is not physical A/V proof.

The stock232 Java-only follow-up uses scripts/stage-adaptive-java.py through
the reusable container's /opt/opensagetv-vibe/web-python/bin/python (its
commissioning SSH dependency lives there, not in bare system python3). Stage
only after focused provider tests and idle/stock guards. It changes only the
normal developer-catalog JAR input, preserving native packages/dependencies;
SageTV's ordinary plugin manager still installs it. Close the owned installer
UI, independently observe actual retirement, then use the guarded stock232
restart helper; a still-retiring context is not idle proof.

## Current stock-only server boundary

`.232` now uses protected official stock9.2.17. Earlier non-stock/Core-change
exceptions below are superseded. Keep original Sage.jar/native Core/FFmpeg;
deliver separate MIM/runtime upgrades only through SageTV's plugin manager,
preserve INI/settings, and verify protected hashes plus fresh restart activity.

## Task fix and server-boundary policy

Apply this policy to every task workflow, including dependency fixes across
Vibe repositories. Fix and test necessary plugins and update the test-server
plugin without asking again solely for repository-boundary approval.

Prefer client fixes, then the owning stock-compatible plugin. All commissioned
servers, including `.232`, preserve stock Sage.jar, bundled Core natives and
stock FFmpeg. Missing interfaces use supported plugin/container options or stay
documented unavailable; never patch Core as a production or testing fallback.

Stock `.175` installation changes are limited to plugin installation/update.
Do not modify its stock Sage.jar, stock FFmpeg, Core binaries, or server
installation/configuration files. Preserve user settings, recordings and
unrelated clients; reversible supported SageTV playback APIs remain allowed.

Stock `.232` restarts are authorized for task updates without asking
again; coordinate them with active test guards and preserve data/settings.
  Always ask the user before restarting stock `.175`, even when it appears idle,
  unless an explicit user-granted bounded restart window is active. Record
  its UTC expiry in the task/handoff, and check expiry and revocation before
  every restart. After expiry or revocation, ask again; stock files stay protected.

Update owning TASKS.md, linked dependencies and the workspace suggested order
as work changes; move completed checkoffs into the checklist change ledger.
Test only affected gates, preserve unrelated completed matrices, and do not
stop independent authorized work for a status question or a dependency-only
permission request. Unrelated work, publication, destructive actions and
interruption of recordings/other users still require their own authority.

Run `dev.cmd` or `./dev.sh` with `test`, `validate`, `build`, `install`, or
`all`. Every command delegates to the one sibling
`opensagetv-vibe-build-env` image/container. `install` only reports the
artifact boundary; physical SageTV commissioning is an explicit guarded step.

Serialize build/test/package operations within this repository: each build
recreates the shared `build/` tree. Running package/build while Java tests
are executing can remove their unloaded classes and cause a false
NoClassDefFoundError. Independent projects may build concurrently; read-only
checks are safe. After an overlap, discard the invalid run and rerun serially.

When a gate proves a plugin defect needed for the active user task, fix and
test it, then update the test-server plugin as part of that task without asking
again solely for cross-repository permission. Preserve settings and unrelated
completed gates. On stock `.175`, only plugin installation/update is allowed;
never modify stock Core, Sage.jar, stock FFmpeg or server installation/config
files. This standing rule does not authorize unrelated publication, destructive
cleanup or interruption of recordings/other users.

The build requires an unmodified stock `Sage.jar` through `SAGETV_JAR` or the
ignored `.deps/stock/Sage.jar`. Compile-only API classes must never be packaged.
The plugin runtime is produced separately by `opensagetv-vibe-ffmpeg-mim` and
is installed under `plugins/SageTVFFmpegPlugin/runtime/`.

The reusable development container mounts that runtime repository at `/project`,
not `/workspace/opensagetv-vibe-ffmpeg-mim`. For packaging in that container,
set `MIM_REPO_ROOT=/project`; do not duplicate runtime archives to compensate
for a guessed sibling path. Check mounted paths before a resumed package build.

Do not publish a plugin manifest, runtime archive, GitHub repository, or
release until all stock-server and physical-device gates pass and the user
gives explicit final approval.
