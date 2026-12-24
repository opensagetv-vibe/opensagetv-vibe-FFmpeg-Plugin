# OpenSageTV Vibe FFmpeg Plugin handoff

## FFMPEG-FALLBACK-002 - Windows issue #1 (2026-12-24)

The Windows 0.1.43 bridge incorrectly routes disabled MIM to `ffmpeg.exe`,
which a stock SageTV Windows install need not have. Version 0.1.44 stages only
the canonical Windows bridge in its System ZIP. The Standard plugin preserves
the original root `SageTVTranscoder.exe` before replacing it, and the bridge
uses that executable when MIM is disabled or unavailable. A 0.1.43 upgrade
cannot recover original bytes that were not saved: it uses the packaged
`ffmpeg.real.exe` compatibility path and reports it as non-stock through
`health.fallback`. The exact original may be restored from the matching
SageTV installer. No stock Sage.jar or FFmpeg change is required.

Affected qualification on stock Windows `.185`: the normal SageTV plugin
manager installed development catalog version `0.1.44.20261224.1`, containing
the exact 0.1.44 JAR/System archives and public MIM 0.4.51 runtime. After a
guarded native SageTV-service restart, the root launcher matched the packaged
canonical launcher. With `general.enabled=false`, no `ffmpeg.exe` and no saved
original (a pre-existing 0.1.42/0.1.43-style installation), its compatibility
fallback generated a 283-byte JPEG thumbnail with exit 0; `--mim-version` no
longer returned the MIM identity. With `general.enabled=true` restored, the
same launcher reported MIM 0.4.51 and generated the same thumbnail. Sage.jar
SHA-256 remained `d76ded981b9bc51e25b9cec821b6abeb771b46c2996dc45e453349b5e703fcb0`.
The Java preservation regression, real Windows bridge regression, full plugin
suite, deterministic packages and stock-source validation pass. The direct
stock-Windows executable/thumbnail gate is qualified; this is not a new
Android, Web, GPU or all-version playback claim. See the compact result under
`workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/FFMPEG-FALLBACK-002/`.

The [source fix PR #2](https://github.com/opensagetv-vibe/opensagetv-vibe-FFmpeg-Plugin/pull/2)
passed CI and merged. [0.1.44 beta](https://github.com/opensagetv-vibe/opensagetv-vibe-FFmpeg-Plugin/releases/tag/v0.1.44)
has nine uploaded assets; all eight payloads passed independent SHA-256
download verification. [Catalog PR #153](https://github.com/OpenSageTV/sagetv-plugin-repo/pull/153)
passed validation, merged, and its generated SageTV V9 catalog contains all
four 0.1.44 Linux/Windows Standard/STVI entries. The issue received the
[exact-scope reply](https://github.com/opensagetv-vibe/opensagetv-vibe-FFmpeg-Plugin/issues/1#issuecomment-8039550615)
and remains open for the user to close. The temporary `.185` development
catalog was restored exactly;
the native SageTV64 service is back to its pre-test Stopped/Disabled state,
and `general.enabled=true` is restored. Local test staging remains only as
installed-package provenance; no production `.175` or stock Core change.

## 2026-12-19 0.1.43 beta published

Stock-JAR Java 8 tests, source validation and deterministic package checks
pass with the released MIM0.4.51 Linux/Windows runtime archives. The package
checksum list is now limited to the exact current-version release assets,
not stale output from previous builds. Exact-head `241647f` CI passed; the
[0.1.43 beta](https://github.com/opensagetv-vibe/opensagetv-vibe-FFmpeg-Plugin/releases/tag/v0.1.43)
has nine independently downloaded assets and the eight payload checksums
match. Matching [SageTV catalog PR144](https://github.com/OpenSageTV/sagetv-plugin-repo/pull/144)
passes validation, merged and appears in the generated catalog. Installed
RX5500/Intel/NVIDIA results below retain their recorded scopes.

## DIRECT-SEEK-002 — completed-source seek probe reuse, 2026-12-18

Stock `.232` now runs manager-installed developer version
`0.1.42.20261218.133147`. Confirmed-completed Direct/HLS sources reuse
identity-checked output metadata; growing/unknown sources never do. The
first readable output-segment probe no longer repeats its dimension check.
The plugin suite and affected Non-Pro Media3 HLS/Direct seeks pass. Measured
first-frame HLS seeks were 3.50/2.70/2.36 seconds in the focused run and
Direct 3.44 seconds; variable, not a universal speed guarantee. The remaining
wait is mostly producer/segment preparation, so Transcoded Push remains the
low-latency continuous option. No client APK, Core or stock FFmpeg change.
[Result](../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/DIRECT-SEEK-002/RESULT.md).

## STOCK-020 RX5500 measured rate, 2026-12-17

The optional settings test now qualifies a selected usable Linux VA-API
adapter before the existing isolated plugin test. Private manager `.185`
version 0.1.42.20261217.3/MIM0.4.47 passes installed 6004/2017/2493 kbps,
same encoder and strict decode. Web Chromium/WebKit pass two in-place HLS
steps and seek/EOF. The rate opt-in is restored off. Non-Pro active-rate and
live/growing still need separate evidence; stock Core/FFmpeg remain protected.

## FFMPEG-INTEL185-FULLGPU-001 — scoped installed follow-up 2026-12-15

Private manager `.21` installed MIM0.4.43 and the generic Mesa D3D12 EOF
guard label on `.185` stock Docker. Pinned patched Mesa26.2.4 inside the image
passes UHD770 Non-Pro/Chromium/WebKit hardware video/caption/seek/EOF; ArcA750
passes isolated full-chain EOF. Catalog retired, stock20/20. Client-facing
in-place bitrate remains disabled pending external packet-rate qualification.
See stock owner `output/results/STOCK-020/full-gpu-workaround/RESULT.md`.

## FFMPEG-INTEL185-EOF-001 — scoped PASS 2026-12-15

The completed-file Intel185 WSL EOF profile now defaults on, with a SageTV
plugin configuration opt-out. Direct HLS uses it only after SageTV confirms a
finished source; the caption tap is required for the exact VAAPI path. Private
FFmpeg.20/MIM0.4.42 on `.185` passes actual Non-Pro A/V, CC, seek and EOF.
Web HLS also passes both browser engines. Stock Core/FFmpeg unchanged. Parent
STOCK-020 in-place bitrate and Mesa cause remain open. Compact evidence:
stock GPU owner `output/results/STOCK-020/eof-loop-plugin/RESULT.md`.

## FFMPEG-INTEL185-PROFILES-001 — configuration scope complete2026-12-14

Two Intel185 Open-GOP rate opt-ins default false. HardwareDeviceSelection now
optionally exposes the existing owned-stream decode preference read-only;
Web honors Off without dropping the hardware encoder. Full provider tests,
normal-manager private0.1.42.20261214.3 and readback/restoration pass. The
candidate's ordinary VAAPI startup asserts in Mesa; no rate/hardware pass or
publication is claimed. Parent STOCK-020 remains failed/open, Non-Pro offline.
Stock GPU owner output/results/STOCK-020/handoff-20261214/RESULT.md records
installed artifacts, restored settings and protected native37/container20.

## HLS-CONTINUITY-001 — scoped complete2026-12-12

Found during STOCK-020 Intel185 Docker investigation: the segment muxer opens
a new MPEG-TS child for each chunk, resetting continuity counters without
transport discontinuity signaling. Exact production-shape old output fails
strict HLS/byte-concat decode3/3 while independent segments decode cleanly;
adding segment_format_options mpegts_flags=+resend_headers+initial_discontinuity
passes all three decoders3/3. Source/service regression and full scripts/test.sh
pass against stock Sage.jar. No Core/engine/INI/cadence/subtitle-map change.
Normal MCP manager jobf4244880b7294fc3bfea7f6c0dd6ede3 installs private metadata
0.1.42.20261212.4; one independently idle185 lab restart loads JARaed4893e with
MIMc5fe6030/engine0e7015a6 unchanged and20 protected stock files verified.
Non-Pro HLS A/V, ordered seek, captions and EOF pass (startup5.887s), as do
WebKit11.767s and Chromium4.954s with actual ended/caption clearing. Replaying
the installed producer argv externally passes all three strict decode oracles
3/3. Final activity0/0/0, native37 stock files and216 preferences preserved.
No175/232/Pro/publication change. See owning output/results/HLS-CONTINUITY-001.
Parent Intel UMD/surface-sharing failure is separate and remains unresolved;
do not call it fixed based on this HLS repair. Evidence: stock owner
tmp/active/STOCK-020/continuity-*. A package-permission replacement interrupted
one external GPU experiment; serialize installation and those OS-level jobs.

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

## Stock-only cleanup and central raw storage (2026-12-09)

Raw captures/logs formerly under this project now resolve through workspace
`artifacts/results/STOCK-CLEANUP-001/CAPTURE_RELOCATIONS.jsonl` plus `PROJECT_FIRST_RELOCATIONS.jsonl`, or exact
retirement receipts. Ongoing evidence is under workspace
`artifacts/opensagetv-vibe-FFmpeg-Plugin/active/`; retired data is in root `deleteme/`.
Written task/results retain their original build, device, settings and scope;
relocation does not establish a new PASS. Source/settings/current interfaces
and canonical fixtures remain. Follow workspace `artifacts/README.md` and use
`scripts/workspace-artifacts.py`; older project-local capture paths below are
historical. Mesa/WSL investigations remain paused; no publication in cleanup.


## FFMPEG-WIN-004 — scoped complete2026-12-09

Scoped complete2026-12-09: native Windows172 first, then dedicated NVIDIA
WSL113; supported Non-Pro1259/Chromium/WebKit recorded/growing/source/audio/
caption/seek/pause and same-process packet-rate gates pass. Final native37/
Linux20 stock, current215 preferences, settings, exact tuner and exclusive WSL
ownership verify. Old unused image and finite awake lease retired; permanent
plan/WSL keeper preserved. D3D12/VAAPI failures and unexplained host/browser
observations remain non-PASS. No Core/Pro175/232/publication change.

Normal-manager42/provider41/MIM40/current Web were loaded through required
separate manager restarts; no accepted job replay. Retained9.2.17 enrollment,
not baked9.2.18 defaults, owns Linux protected hashes. Hardware profile uses
public CAS after installation. Actual NVDEC/filter/NVENC/CC and selected audio
are verified separately from encoder rate-control acknowledgements.
Native5988/1988/2499kbps and WSL growing5985/2014/5966kbps retain encoder PID/
start identity, continuous clocks and clean decode. All four Non-Pro and six
browser growing rows cross prior write heads with correct source/preroll.

The180s mirrored-port guard/240s service allowance passes the final idle
native-to-WSL handoff with zero automatic retries. Native SageTV stays Stopped/
Disabled; one healthy review004-gpucheck113 NVIDIA container remains. Permanent
CPU-idle workaround and authenticated SSH are unchanged. Tuner3 is restored;
owned disposable recording82214 is stopped/deleted through public APIs.

Source-frame A/V reference, explicit fresh-start clock, adaptive-test setup
and exact public-UI control binding corrections are test-oracle/tooling changes,
not new player fixes. Docker uses runc plus an exact NVIDIA DeviceRequest;
the runtime name alone is not the GPU-allocation oracle. Earlier host/discovery/
controller failures retain minimum evidence; successful independent rows are
not proof of their repair. GPU-check
CUDA14PASS/1UNSUPPORTED and D3D12 VAAPI6PASS/4FAIL/3UNSUPPORTED remain separate.
No physical iPhone or other-card/platform qualification is inferred.

See artifacts/results/FFMPEG-WIN-004/RESULT.md; parent STOCK-015 retains exact builds,
QUALIFICATION.json, UNRESOLVED_OBSERVATIONS.json and recoverable RETIREMENT.json.
Android FRAME_TIMINGS.json and workspace PLAYBACK_TIMINGS.md preserve distinct
timing boundaries. No new APK/application code or publication in this batch.

## FFMPEG-AMD-LINUX-001 — scoped complete2026-12-08

Native225 HP RX5500/radeonsi/renderD129 qualifies actual decode/filter/encode,
same-process runtime rates, both clients' supported paths,800kbps recovery
and real growing recordings. Manager42.20261208.172625 installs MIM40 with
unchanged41 provider JAR23e5ec50/engine0e7015a6/INI21ebfff6. Provider's runtime
diagnostic still correctly reports its JAR version41; manager42 packages the
wrapper-only correction. Final40 installed diagnostic6002/2005/2486kbps,
same encoder/decode passes. MIM40 fixes proven follow/input-seek replay with
source-frame and affected growing consumers; no Core/engine replacement.
Final stock40/settings/tuner/idle restore and raw cleanup pass; opt-in remains
false at rest. See artifacts/results/FFMPEG-AMD-LINUX-001/RESULT.md and parent
STOCK-013. Unexplained browser/network observations are retained separately,
not marked repaired by successful reruns. No Pro or publication update.

### Historical native225 investigation (superseded by final result)

Dedicated native Linux225 RX5500 uses renderD129 through the typed public
HardwareDeviceSelection bridge, normal-manager41.20261208.124508/MIM39.
Actual pipeline preflight64x64 rejected by the driver;320x180 succeeds, fixed
in owning Web/MIM providers. External6006/2018/5975 and installed settings
diagnostic6002/2005/2486kbps prove actual native-rate output/same process/clean
decode. Native profile remains opt-in/exact; engine0e7015a6 and stock20 retained.
Browser baseline/native-rate and resumed Non-Pro Media3 four routes/12 seeks/
same-encoder rates/A-V/CC/pause pass. Web Auto/On/Off/YADIF pass their rows;
remaining filters/delegates/audio/EOF/growing/fallback and parent final
preservation are active, not all consumers PASS. Test-controller TCP connect
timeouts remain explicit observations, not GPU limitations or Core changes.
No Pro175/232/Windows/publication changes.

## FFMPEG-AMD-WSL-002 — scoped complete2026-12-08

Normal-manager110534/JAR928993f9/MIM38 portable3774 is loaded on172; engine,
authoritative INI, stock Core/FFmpeg and native Windows37 stay unchanged.
Exact profile/native receipts, final settings5964→1995→2493kbps/same encoder/
clean decode, actual Non-Pro1259 and Chrome/WebKit consumers/site-Off pass.
Capability-only15s/ordinary status7s has actual8s regression/full suite proof.
Final stock20/native38/settings/zero owners and finite awake release verify;
permanent plan and WSL keeper remain. No Pro175/232/publication. See
artifacts/results/FFMPEG-AMD-WSL-002/RESULT.md/EVIDENCE.json and parent result.
Unsupported GPU/filter paths remain non-PASS; no executable batch gate remains.

### Historical002 investigation (superseded by final result above)

1258 Push and WEB167 first Chromium HLS play through actual VAAPI encode but
cannot claim in-place control: controller unavailable/inPlace=false. Cold WSL
GPU probes can exhaust MimRuntime's common seven-second query budget before
the capability JSON is available. The optional service owns that subprocess;
client retry cannot recover JSON from a process the provider already killed.
Capability discovery alone now has a15s budget; ordinary status remains7s.
An actual8s fake capability query passes once and is reused by the warm facade.
Full plugin tests pass, including stock linkage/launcher/Direct/HLS lifecycle;
normal-manager metadata-only JAR update is being loaded on the dedicated172
test container. Final client1259 and affected browser/delegate gates remain.
No Core, engine, authoritative INI, Pro175/232 or publication change.

## FFMPEG-AMD-WIN-002 — scoped complete2026-12-08

Final native manager0.1.39.20261208.005516/MIM37/engine85cc37b9 is installed
through SageTV's manager. Settings diagnostic6115.473/1993.981/2486.435kbps
with same encoder and clean decode, Hardware Test AMF, eight Non-Pro1255 rows,
real800kbps recovery, site-Off and Chromium/WebKit same-process rates/seek/CC
pass. Final stock38/original INI/boot/power/zero Windows workers verify; original
exclusive WSL service/keeper restored. Optional VPP, GPU deinterlace and other
API/driver limits are not PASS. See artifacts/results/FFMPEG-AMD-WIN-002/RESULT.md
and parent MIM result. No Core/stock FFmpeg/Pro175/232/publication changes.

### Historical002 feasibility checkpoint (superseded by final result)

MIM-AMD-WIN-002 proves a fixable native property propagation gap, independently
measured same-process H264/HEVC6→2→6; old context-only changes did not apply.
New wrapper+engine capability, CBR/forced-IDR profile, AMF property/readback+
produced-progress ACK and optional Push negotiation are implemented. Old
engine remains refused. Normal manager installs native0.1.39.20261207.230355/
MIM37, optional engineEFA3F7F1; settings self-test6115/1996/2481kbps and AMF
decode/filter/encode/pipeline/original-video CC pass. WEB-166 Chrome/WebKit
same-process measured750→900 and seek pass. Android042, final negatives and
restoration remain. Native Running/Manual, WSL stopped/keeper Disabled, finite
SYSTEM awake guard active. No stock Core/FFmpeg, Pro175/232 or publication.

## Current FFMPEG-AMD-WIN-001 - SCOPED COMPLETE2026-12-07

Native Windows176 AMF first and separate stock WSL VAAPI provider/consumer
qualification are complete. Normal-manager native35/Linux1925 MIM36 and
Web1640 retain exact stock/engine/live-INI bytes. Non-Pro040/041 final1255,
Chrome158/WebKit recorded/filter/audio/source/EOF/fallback, actual800kbps
adaptation/recovery and real tuner3 growing/HDMI/new-write-head checks pass.
Linux36 avoids proven WSL default resize VPP crash with CPU scale before
upload; original-video CC remains qualified. In-place AMF/VAAPI requests do
not produce measured bitrate reduction, so remain disabled; HLS switching is
independently proven. Final213141Z stock20/native38/runtime/INI/WAR/tuner/zero
owners verify;213308Z releases temporary awake, preserving permanent plan.
Native Stopped/Disabled, AMD-only Docker enabled/keeper Running. No Pro175/232,
Core, public release-pin or publication change. Owning MIM native/WSL results
and parent container STOCK-012 compact summary/retirement retain exact scope.

## Historical FFMPEG-AMD-WIN-001 commissioning notes

User prioritizes native before Docker. Provider JAR75c9ad35 is unchanged;
normal MCP plugin manager installs development1000 with MIM.35, all engines
unchanged. Public backend CAS nvenc→amf is checkpointed; no Core/stock FFmpeg
change. Native settings hardware job cec168b2e completes honestly: AMF decode/
encode pass, scaler/pipeline fail, D3D12 encode passes but decode fails.
All affected Non-Pro delegates/transports and mapped deinterlace pixels pass
recorded scope; partial HDMI audio verifies both HLS source tones. Around
10:43Z176 loses SSH/Web/MCP during HTTP's third seek; former226 also fails,
one WOL does not restore. Do not replay Seek/install jobs or infer final idle/
stock checks. Native acceptance/remaining browser/adaptive/growing/restoration
and queued STOCK-012 stay open. Recovery124320Z proves desktop restart12:35Z,
no new dump, unchanged stock38/engines/.35 and native idle; prior outage cause
remains UNKNOWN. New124639Z HTTP/WS audio and all four actual HDMI tone checks
pass after independent service/keeper ownership recovery. Seven ordinary/
provider-absent/source-replacement rows and actual browser filters/audio now
pass. Chrome144106Z/WebKit145205Z and Non-Pro150149Z capped800kbps tests
stabilize400/retain across seeks/recover500. True CBS81236/media122214 native
growing passes four Non-Pro routes/12 seeks150930Z and native Chrome three
write-head rows151631Z; WebKit is running. Final preservation then STOCK-012
remain, not a Docker or in-place-AMF PASS. No .175/.232/Pro update. See
[current parent evidence](../opensagetv-vibe-ffmpeg-mim/artifacts/active/MIM-AMD-WIN-001/PROGRESS.md).

## Current native185 Intel qualification - SCOPED COMPLETE2026-12-07

FFMPEG-INTEL-WIN-001 now has loaded MCP1700/idle after explicit full185 approval.
Intel signed drivers updated; provider.38/MIM.33 now normally manager-loaded
with36 protected Core files, engine/probe and live INI unchanged. Exact
provider75c9ad35/MIM12caa032 are recorded in the native progress report.
Web0210 is manager-loaded and available browser/Non-Pro recorded acceptance is
finished. Final035708Z stock36/engine/JRE audit passes; only an absent/default-
false INI setting materializes, proven by exact original-byte reconstruction.
Android explicit-QSV502 is Java8's missing public Process.pid witness, not
decoder failure. Hardware Test correctly refuses a false active job from MIM
Windows PID reuse (old1192 metadata now csrss.exe). Owning MIM.33 fix is loaded;
signed side-by-side Java11/actual jvm.dll verified, Java8/registry rollback
retained.36 Core/INI/engines match. SYSTEM awake task survives SSH disconnect.
The120s MCP diagnostic timeout is corrected: provider waited before draining
its Windows pipe, despite file-drained oracle finishing8.7s/8896bytes.
Concurrent bounded query drain and real large-output/limit/exit/timeout tests,
full plugin suite/package and normal-manager0030/current-runtime proof pass.
HardwareTest f0aea98c2382487d9f9af911ed66b534 completes with actual QSV stages.
Native positive-only reboot qualifies both adapters' file/raw output; Arc
BWDIF/AV1/D3D12HEVC now pass, exact prior poisoning trigger remains unknown.
Both H264 external same-process rates pass; HEVC reset stays unsupported,
not a newly enabled production QSV runtime capability. Non-Pro1251 corrects
stale glyph atlases client-side, preserving Core; recorded consumers, selected
audio/EOF/adaptation and disabled-provider Push/Pull/Copy pass. Remaining true
live/growing passes on approved tuner3 recording129697: four Non-Pro routes/
12 seeks and six successful browser rows. Older Chromium153 WS seek fallback
remains a failed environment observation; QSV production in-place remains
unavailable. Final080108Z setup/tuner/zero owners,080112Z stock36/runtime and
080238Z owned-task/power release verify. Recovery proves sleep/hibernation with
unchanged00:57:24Z boot, not a new reboot. Only owned test media is removed;
no additional executable gate or repeated completed matrix is required.
External GPU results are not installed-provider qualification; failed driver/
VAOn12 paths stay explicit. [Native evidence](../opensagetv-vibe-ffmpeg-mim/artifacts/active/MIM-INTEL-WIN-001/PROGRESS.md).
Do not inherit Linux232 or completed NVIDIA226/WSL proof.

## Current Windows226 disposition — scoped complete2026-12-06

FFMPEG-FALLBACK-001, FFMPEG-WSL-001, FFMPEG-WIN-003 are complete to the available native/WSL RTX2060 scope.
Final WSL `review004-gpucheck111` is healthy; native service is preserved
Stopped/Disabled. Non-Pro1250 and actual Chrome/WebKit affected acceptance,
stock fallback and restoration pass. Checker1.1.1 records14P/1U NVENC and
6P/4F/3U WSL VAAPI; these failures/unsupported features are NOT fixed or PASS.
Native D3D12VA MPEG2 hardware frames do not imply WSL Mesa profile support.
Host network cause remains unknown; no Core/Pro175/232/release change.
[Final result](../opensagetv-vibe-container/artifacts/results/STOCK-011/RESULT.md)
owns final state, consumer metrics and recoverable raw-evidence retirement.

Earlier dated pending/checkpoint notes below are historical observations;
the final result and task ledger supersede their current-status wording.

FFMPEG-FALLBACK-001 ACTIVE: WSL stock Fixed with general.enabled=false
receives0 bytes; installed bridge starts present MIM, which returns78 before
output. A client cannot choose the server-side stock executable through this
protocol, and Pull does not satisfy Fixed transcoding.0.1.38 fixes pre-launch
INI selection in Linux shell/Windows C++ bridges; explicit disabled/missing
configuration selects untouched stock FFmpeg. No arbitrary failure/exit retry,
stdin replay, engine/Core/INI replacement or global routing change. Real shell/
native-Linux process tests cover40 root/canonical routing combinations with
argv/stock-byte preservation. Windows build/full provider/package gates and
normal-manager/physical acceptance are in progress; no publication/closure yet.

Current2026-12-06 **FFMPEG-WSL-001 ACTIVE**: normal manager1256 loads
JARcbb53a7b after guarded systemd restart, with stock20/runtime0.4.28/engines/
INI unchanged. Shared optional producerReady(...,sameEncoder) retains >5s
switching/older behavior but accepts >1s fresh actual output for an available
retained encoder. Actual healthy WSL HLS had only3-4s lead; browser/Android-only
changes cannot override this provider-owned threshold. Full provider suite
passes, including pause/stale/tail/unknown/failure guards. Actual Web/Non-Pro
down/up qualification remains in progress; do not infer a full matrix PASS.

Current2026-12-06 **FFMPEG-WIN-002 scoped COMPLETE**, parent MIM-WIN-002.
Stock Windows226 normal-manager021627/MIM0.4.26/JAR8e4bcd3f qualifies Windows
H264 NVENC native rate and stock continuous Push, installed settings6010/2006/
2503kbps, Non-Pro036 and both host browsers160. Shared identity-bound capability
cache avoids duplicate cold probes; exact Windows revisions/alive generation
and unsupported-QSV/old/dead/stale guards remain. Full provider/cache/native/
package tests pass. Canonical/root launchers and36 stock files/original fallback/
engines/INI verify, with214 preferences/site/power restored and zero owners.
Site opt-in remains false, not implicitly enabled. Complete normal-manager
packages correct the initial omitted local launcher package; raw seeding was
not used. Results/FFMPEG-WIN-002 and sibling MIM002 FINAL_STATE retain exact
bytes, native/consumer scope and unproven observations. No release/Pro update.

Current2026-12-05 FFMPEG-NVENC-003 scoped COMPLETE: installed225083701/MIM
0.4.25 unchanged; independent owners/output/rates, growing input, bounded
4-lease/fifth409 admission, six-encoder load and real Web/Non-Pro gates pass.
Client loaders own the outage corrections; no extra server package/Core.
Final stock20/engine/INI/hash/healthy/zero-session audit and213 preferences/
site/power restoration pass. See results/FFMPEG-NVENC-003 and owning MIM003/
Web158/Android034. No production adaptive HEVC/new tuner/Pro175/232/Windows/
phone/release claim; corrected raw files retire recoverably.

Current2026-12-05 FFMPEG-NVENC-002 scoped COMPLETE. Normal-manager225083701
MIM0.4.25 negotiates optional Linux H264 NVENC, pins actual encoder ownership,
confirms native avg+max change plus output and refuses unsupported/stale/error
cases. Full Java8/service/HTTP/launcher/QSV/runtime package gates pass. External
and settings diagnostic measure actual bitrate; Web157 and Android033 prove
same-process HLS/Push client continuity/down/up/seek. Final stock20/engines/
live/default INI/idle unchanged and site opt-in/preferences restored. No Core,
Pro175/232/Windows/live/all-card/publication change. Every new GPU requires
this gate. See artifacts/results/FFMPEG-NVENC-002/RESULT.md and linked compact
proof. Supersedes earlier unavailable-NVENC-in-place notes for this scope only.

Current2026-12-05 MIM-DEINT-001/STOCK-009: pair development MIM0.4.24. The
runtime corrects consumed legacy -deinterlace on CPU-decode/NVENC/software;
no Java/API/engine/INI changes required. Wrapper-only normal manager225034317
loads69bac27c and preserves installed Java9a5577a1, stock20 and both INIs/engines.
Eight actual pixels and Non-Pro classic controls/HDMI pass; owning runtime
results/MIM-DEINT-001 retains full evidence. Local paired Linux/Windows package
gate passes; rebuilt JARac5343ea is NOT deployed by the wrapper-only update.
Do not infer a fresh installed Java/full-browser/Windows physical matrix or
publication. Existing WEB-156 full-GPU paths remain separately qualified.

Current 2026-12-04 FFMPEG-NVENC-001 / MIM-NVENC-001 / STOCK-008: .225 RTX2060
driver620 performs a real320x180 NVENC encode; old64x64 native preflight falsely
rejects minimum dimensions. Wrapper-only0.4.23 corrects NVENC input dimensions,
preserving engine bytes/settings. Normal-manager213235 loads Linux0.4.23 with
stock20/engines/INI unchanged. Twelve real H.264/HEVC/profile/start/seek/quality
rows, full-GPU/caption self-test, Non-Pro Media3/legacy/HDMI and both host-browser
delivery/actual buffer adaptation pass their recorded scopes. Native NVENC
in-place control remains unavailable; HLS uses actual bounded stream switching.
Explicit Software/no-GPU Auto output decode and pinned unavailable-hardware
refusal pass separately. FFMPEG-NVENC-001 and parent225 guide/live/final audit
are scoped COMPLETE2026-12-05UTC. Existing normal plugin UI enables live GPU
decode specifically for225; live HLS full video GPU and Push caption-safe
decode/NVENC pass. Settings/tuner restored and final stock20/zero activity/
encoders/service verified. See artifacts/results/FFMPEG-NVENC-001/RESULT.md
and parent STOCK-008.175/232 and Windows runtime unchanged, no publication.

## Current2026-12-03 - ADAPT-006 automatic ramp correction

Shared policy no longer spends a lifetime two-change budget on successful
switches. One pending advice awaits eligible actual target feedback; only60s
of prompt eligible unchanged-rate reports count an unconfirmed attempt. Pause,
unready/gaps do not; two consecutive failures hold. Direct exact presented
commit resets its custody attempts, retaining cooldown/ceiling/one-pending and
legacy unconfirmed reduction limits. Web152/Android030 require corresponding
custody-counter changes, not only this Java update. Full provider suite passes.
Normal manager stock232063925/JAR39f7299c is installed/loaded after independent
idle guards, with stock20/native/INI unchanged. Actual Non-Pro Media3 and Chrome
confirm all seven steps to8000; Chrome fresh packets8097.604kbps/GPU. WebKit
third-change/pressure/pause/seek scope passes separately in WEB-152. Android
legacy third-change and actual2Mbps safe-seek/1250 recovery also pass; parent
ADAPT-006 and TRANSPORT-030 are scoped complete. No Core,
Pro175, native/INI or publication changes. See results/ADAPT-006/RESULT.md.

## Current2026-12-02 - PUSH-AUDIO-002 consumer qualification

Stock232 normal manager124920/JARaa4b09c5 adds optional
continuousPushAudioMenuRevision1 and exact lease/load audio-menu/audio-select
routes. VCE-028 supplies only the existing public TS hook's original inventory
and audio control; no source/PID guessing, second encode, Core or native changes.
Source expiry/replacement/disable and exact request-ID duplicates are bounded.
Full provider suite passes, including source/menu negative tests. Installed
protected20 matches. Non-Pro125 Media3/128 legacy consumers pass actual tones,
STV agreement, single output, seek/source reset and disabled fallback. Final
129 client/settings/hook/power, stock20/engines/INI/Web and0activity/encoders/
Direct-caption sessions verify. Scoped complete, no175/Pro/publication operation.
Android AUDIO-008/009 own end-to-end proof; artifacts/results/PUSH-AUDIO-002/RESULT.md.

## Current2026-12-02 UTC - active ADAPT-005 / PUSH-AUDIO-001

ADAPT-005 exact healthy paced trace and full provider tests pass; tested
stock232072500/JAR1e257499 makes both host browsers retain1250 after2Mbps/100ms
recovery and seeks. Web142 is scoped complete. Independent Non-Pro029 now
passes actual HLS2Mbps/100ms1250 retained seek and Push800kbps down550/up600/
safe seek on1222/provider092800/native1780876e, with network/stock/settings/site
restoration. ADAPT-005 is scoped complete, not all-network/device certification.
Provider091000/JAR8c24fd25 now additionally logs coarse opt-in audio refusal
reasons; its full suite passes and normal manager/original-job resume plus
guarded restart verifies exact bytes and protected20. Native wrapper6a353dc2,
real engines and liveINI remain unchanged. No publication or Pro/175 operation.

PUSH-AUDIO-001 is scoped complete. Coarse diagnostics proved startup registered
the bridge before caption initialization immediately unregistered it. Registration
now follows successful HTTP start; initial start/refresh/disable/bind-failure/Stop
regression and full provider suite pass. Normal-manager091500/JAR959ad3af installs
with protected20 and unchanged engines/INI. Extension090000 now reaches ready_2.
Its first actual source then receives no bytes: native post-rewrite selection
rejects the qualified prepended 0:s? map. Native MIM-PUSH-AUDIO-001 adds an exact
three-map regression/fix, preserving subtitle/video/sidecar maps and refusing
unknown extra maps. Final provider092800/JAR959ad3af/native1780876e installs
through the normal manager, protected20/engines preserved. Non-Pro1222 actual
STV selection/HDMI440Hz/picture/rolling CC,120s seek retention, new-source reset,
disabled fallback and settings/hook/power restoration pass. Consumer evidence:
../opensagetv-vibe-android-client/artifacts/results/AUDIO-008/.
No ownership guard bypass. MCP081800 public ui.state labels remain test-only.
Directory output/packages is local development staging, not release.

## Current2026-12-02 UTC - startup cache qualified and installed

STARTUP-CACHE-001 completes the actual30s capability expiry/duplicate-query fix.
Identity-bound per-runtime-owner validated positives no longer expire; force,
tool/INI/native marker changes invalidate, errors retry boundedly. Sparse older
capability objects remain valid; exact consumer revision checks remain. Full
provider suite and focused fake-tool identity/concurrency/negative tests pass.
Normal-manager stock2320.1.36.20261202.013600/JAR835f5ab0 and nativefd30c2cf
read back exactly. Public31.1s comparison385/403ms/four launches becomes49-95ms/
zero. Affected Non-Pro1215 full GPU Exo/GSY/CEA/audio/seek/EOF and host Chrome/
WebKit HLS pass; preserve Chromium10.431s outlier, no universal startup claim.
Final independent protected20/engine/INI/sitefalse and activity/jobs/processes/
sessions0 verify. Exact records: artifacts/results/STARTUP-CACHE-001/.
Android021/022 own consumer evidence. No Pro/publication/physical Safari claim.
No unsafe source metadata cache or persistent worker route: native002 external
study is production NO_GO, not an installed/advertised provider capability.

### Previous optional obsolete-Push dependency (superseded install003523)

PUSH-STOP-001 qualifies exact numeric Linux pushFastStopRevision1 only; old,
missing or Windows capability retains its existing command. This is a MIM-
owned obsolete-output lifetime gap, not a client clock workaround. Normal
manager stock2320.1.36.20261202.003523/JARaae2c90d loads exact MIMfd30c2cf;
protected20, engines and authoritative INI remain unchanged. Provider/native
boundary tests and current Non-Pro1214 both Exo/GSY/audio/CEA/seek/pause/EOF/new
Watch plus host Chromium/WebKit HLS controls pass. Final independent activity/
producer/jobs/sessions0 and sitefalse verify. Installation/final audit are in
artifacts/results/PUSH-STOP-001/; meaningful consumer comparison/limitations:
../opensagetv-vibe-android-client/artifacts/results/TRANSPORT-017/RESULT.md.
Persistent-seek external experiment is production NO_GO, no new route here.
No Pro/Windows runtime/physical Safari/VPN/publication claim.

### Previously qualified Android native dependencies (2026-12-01)

Normal-manager stock2320.1.36.20261201.210427/JAR05d665f4 exposes optional
adaptiveStartupRevision1 and continuousTsRevision1. Native continuous HTTP/WS
reuses one authorized MIM producer/caption/clock with a2MiB bounded exact-byte
ring and a separately advertised ephemeral media port; HLS/old callers remain.
No Core/engine/shared-INI changes. Installed MIM0.4.22/Linux0ccb7e68 includes
qualified cache/QSV/Push-start dependencies; both wrappers compile and full
native/provider suites pass.20 protected stock files verify. Current Android
qualification and exact
receipts live in Android TRANSPORT-007/008/010. Initial HTTP and WS playback,
seek/pause plus WS actual same-process in-place control pass their scoped rows;
all-delegate source/audio rows, actual HTTP takeover, growing files and
constrained HLS/Push down/up/seek pass independently. Final009/client015/016
caption/EOF custody and two matched comparisons now pass; DIRECT-TS-001 and
ADAPT-004 are ledger-complete to their Non-Pro/Linux scopes. No universal
closed-file restart, Windows runtime, physical VPN or all-vendor claim.
Also AUDIO-SELECT-001 adds optional revision1 source inventory/selected-only
audio mapping, immutable selected identity through seek/quality and bounded
owned audio-change restart. Old callers/Copy remain unchanged. Actual provider
output passes first1000Hz, second440Hz and retained-seek440Hz, exactly one AAC
stream each;550kbps/D1 mux drops~930 to790-800kbps. Protected20/native/INI and
normal-manager readback pass. Android1206 Media3 HTTP/WS and legacy Exo HLS/
HTTP/WS selected-source/seek/paused-seek rows pass; both GSY delegates all-three
and Media3 HLS/WS in-place selection retention also pass. HLS1205 has actual
HDMI440Hz/picture/CEA proof. Final exact preferences/20stock/runtime/INI and
activity0 verify; AUDIO-SELECT-001/AUDIO-007 are scoped complete. Web WEB-140
is host-scoped complete: Chromium/WebKit HLS/WS,
all16 phases one AAC stream, selected identity retained through seek/quality
and actual pictures. No physical iPhone claim. Full provider selection and
lifecycle suite passes; no overall Android completion or publication claim.
ADAPT-004 and DIRECT-TS-001 compact acceptance is retained through Android009.
Prior Android task-only holds below
are superseded by the user's2026-12-01 implementation request/revision580.

## Previous2026-12-01 UTC - DVD-WEB-001 scoped complete

Stock232 normal manager145606/JARe3dbea0e adds browser profile1 to the existing
finite DVD service. H264/AAC TS, actual bounded physical audio IDs and existing
SPU/DVB mapping, owned MIM/process/private-INI cleanup. The provider supplies
its fixed modern engine for Web copy-only HLS packaging; global always policy
cannot create a second video encode. Legacy modes and all native bytes/INI
remain unchanged. mode=web diagnostics are additive. Full provider suite plus
mode=always/missing-engine/lifetime/stock linkage tests and final actual Web
Chrome/WebKit18 each pass. Nested service executable-byte comparison accounts
for debug line-table-only rebuild changes. Installed bytes/20stock/engines/INI,
final0activity/children/snapshots pass; normal manager owns updates/restarts.
See artifacts/results/DVD-WEB-001/RESULT.md and Web WP15-002 integrated result.
No native/Core/175/Pro/Windows/Android change or publication.

## Previous2026-12-01 UTC - ADAPT-003 scoped complete

Stock232 normal manager120923/JAR744d8db1 changes only BufferAdaptiveController.
Keep bounded recent proven pressure across low refills; healthy reserve/10s
quiet clears it. Full provider/fail-before/old negative suites and actual Web
Chrome/WebKit up1250/retained seek,800kbps allowed-min250 down300/stable tail,
CEA/Pause/refill/EOF pass. Original range/cooldown/ownership/override/handoff
guards remain. No bandwidth estimator, silent floor reduction or native/Core/
INI change. Final20stock/engines/INI exact, sitefalse/activity+encoders0.
Parent WEB-139 compact results preserve timings, failed intermediates, proxy/
TCP and non-repeatable DVD-clock limits. Provider results/ADAPT-003 owns
INSTALL/RESULT; raw retired recoverably through parent receipt. Android
011/012/010 and007/008/009 remain planned/held, not device-qualified. No
publication/Pro/175/185/physical VPN/native Safari/all-vendor claim.

## Previous2026-12-01 UTC - ADAPT-002 scoped complete

Normal-manager stock232 provider0.1.36.20261201.103434/JAR13cb4e86 changes only
BufferAdaptiveController.class; independent idle restart/readback and20stock/
native/INI checks pass. Optional startupPolicyVersion1 is pure Java range-
bounded seed/recent healthy same-source seek memory, not changed old observe
advice, native encoder code, shared INI or Core. Existing and new policy/
override/range/age/clock/epoch/isolation suites pass. Web manager104630 uses
the real capability: constrained host Chrome/WebKit actual1000->1250,4000
ceiling and retained1250 seek, full captions/Pause/refill/EOF pass. Runtime
opt-in restoredfalse/finalactivity+encoders0. See results/ADAPT-002 and parent
Web results/WEB-138 for exact hashes/metrics/retirement.800kbps still rebuffers
despite downshift; WEB-139 is the separately added timing/feedback follow-up.
No publication, Pro/175, Windows, physical VPN/Safari or Android-held-task start.

## Previous2026-12-01 UTC - TRANSPORT-005 affected scope complete

Manager0.1.36.20261201.012642/JAR68d59fdb/native3c199975 read back on stock232,
20protected files unchanged. New optional pushPipelineRevision1 lease reuses
public quality profiles/caption service independently of bitrate opt-in;
profile-only rate mutation refuses. Native bounded wait addresses reproduced
encoder replacement before client FLUSH, without Core/stock FFmpeg/INI edits.
Full provider/native suites and Android1197 Non-Pro three Push GPU/caption/
seek rows plus HLS/HDMI pass.211prefs/CC/power/sitefalse restored; final activity/
provider0. Pro APK separately installed with explicit unqualified full-settings
checksum comparison, newer175 playback preserved. No publication/175 server
change/Windows runtime/live/WAN/all-vendor claim. Compact owning result records
exact component/physical boundaries and recoverable raw retirement.

## Current 2026-11-28 UTC - TRANSPORT-003 scoped complete

New optional ContinuousPushService uses public named transcode-quality profiles
and separate exact per-generation native custody, never Core replacement.
Actual initial QSV Push failed AAC initialization because the new profile lacked
stock -ac2 default, causing PCE5.1; final JAR20dbbfc5 is manager-installed
as0.1.36.20261128.054053 on stock232. Nativec388c208 is installed;20 protected
stock files unchanged,104 current Java/resource entries verified. Full provider
tests and six affected Android1195 Non-Pro rows pass, including both GSY
delegates and disabled-site fixed-rate fallback. Same encoder generation output
measured4357/3310/4081kbps muxed at4000/3000/3750 targets; includes audio/TS.
Usable-QSV/default-status-dir and fail-closed generation guards pass. Runtime
sitefalse/211preferences/power restored, final activity/producer/auth0.
See artifacts/results/TRANSPORT-003/RESULT.md and linked Android validation.
Qualified control is Linux H.264 QSV completed-file only, not live/WAN/all-GPU.
MCP26 now qualifies general local/repository direct installation on stock232;
use MCP-PLUGIN-INSTALL-001 tools rather than UI navigation for further updates.
No Core change, Pro/175/Windows mutation or publication; old publication notes
below describe earlier artifacts and do not authorize publishing this candidate.

## Current2026-11-26 - authorized publication preparation

PUBLISH-001 user approval covers0.1.36 beta and MIM0.4.20. Full Java/service/
HTTP/launcher checks pass; regenerated package60d58439 references current
runtime Linux7addbdea/Windows3e6269b2. Preserve scoped physical results and
unsupported original-stock routing/native-Safari/vendor boundaries. Wait for
serial repository CI and verified public MIM assets before this release.

## Current2026-11-26 - HLS-BUFFER-001 affected qualification complete

Android HLS-006 proves the existing paced six-second producer caps completed-
file reserve below the20s player maximum. Optional hlsBufferRevision1 and
bufferAheadMs0..20000 preserve old callers/default six seconds. Only a source
independently confirmed not recording gets the bounded max(6,ceil(target/1000)+3)s
initial burst; steady -re pacing and live/unknown writer protection remain.
Immutable request survives restart/quality; no INI/engine/native/Core edit.
Full Java8/service/HTTP/owned-stop suite passes. Java8d380ae5 staged by guarded
helper as0.1.36.20261126.144439; normal manager232 installation and guarded
restart complete, independently recording/UI/client0 before restart. Installed
99class/resource entries and stock20 verified; wrapper unchanged1e3eddf6.
Actual QSV comparison0->burst6,20000->burst23 passes1080p59.94/AAC6. Android
old0|6 confirmation rejected the valid23s response; client-only correction
515609fb passes all four HLS delegates/eight seeks plus Direct/two-seek control,
reserve up to19.806s, remote/rapid-input recovery and independent8s HDMI. All210
prefs/CC/power restore, activity/provider0. Compact HLS-BUFFER-001 and Android
HLS-006 results own exact scope, oracle correction and retired raw references.
Pro deployment is explicitly user-deferred; leave its175 Push playback running.
No175/Core/new live/WAN/vendor-wide physical verdict or publication.

## Current2026-11-26 - SETTINGS-005 affected scope complete

Optional hardwareBackendRevision1 requires matching native support; validated
immutable hardwareBackend is preserved by seek/quality and confirmed against
actual job backend/hardware/encoder before a session is accepted. Auto/old
callers unchanged; strict unsupported choices refuse, never edit global INI.
Normal manager122427 installed817272bb JAR/99entries identical to current local
b8286a12 JAR despite ZIP timestamps, wrapper1e3eddf6. Guarded restart independently
recording/UI/client0, stock20 preserved. Full provider/native tests and actual
QSV/VAAPI Legacy/responsive12output/seek/quality-prepare rows pass; INI/engines
unchanged and sessions0. Android115/e0d85ea1 passes controls/reset, four QSV/
VAAPI Direct/HLS routes/eight seeks/two FF, two unsupported-AMF refusals and
independent HDMI captions/motion/audio on Non-Pro25/stock232.210prefs/CC/power
restored, final activity/provider0. Compact owning results and linked Android
VALIDATION/CLEANUP retain scope;87reviewed raw files retired recoverably.
No175/Core/engine/publication change or Windows/macOS/NVIDIA execution claim.
Linked tasks are ledger-complete; no unrelated matrix replay is a next step.

## Current2026-11-26 - FIXED-002 affected acceptance complete

Normal manager0.1.36.20261126.111501 installs corrected wrapper349452c7 and
unchanged Javaec96a781/99entries. Stock Installed Plugins/Update was used;
non-allowlisted MCP commission correctly refused and was not bypassed. First
idle guard aborted while our UI retired; subsequent independent recording/UI/
client0 allowed one232 restart, all20stock hashes unchanged. Engines/default/
live INI remain intact. Runtime proves VAAPI caption-header overflow on exact
reported recording and corrects it with existing metadata-only ccrepack.
Unchanged Android115/92df378a passes11Non-Pro routes/33seeks plus remote FF.
Independent HLS HDMI shows changing captions/motion/audio; IJK HDMI shows
motion/audio (no IJK caption claim). All210prefs/CC/power restored; final
activity/provider0. Results/FIXED-002/INSTALL.json and linked Android compact
validation/cleanup retain evidence. No Pro/Windows physical PASS, native Web
VAAPI certification,175/Core/APK/publication change. Seek recovery remains
several seconds; not an instant-seek claim. Canonical FIXED-001 evidence stays
scoped to its earlier fixture, distinct from this real-source qualification.

## Current2026-11-26 - MIM-PROBE-001 complete affected scope

Normal manager0.1.36.20261126.013741 installs Javaec96a781/wrappercc794701.
Guarded restart records independent recording/UI/client0 and stock20 matches
before/after. INI and engines unchanged. Runtime fixes isolated short TS
discovery/90kFPS/VAAPI error24, not Android settings or Core. The exact reported
recording passes old/current actual VAAPI29.97/QSV59.94/software29.97 output;
13row API policy/isolation/restart/Source-audio/HEVC/refusal suite passes.
Android115/92df378a completes18Non-Pro/stock232 routes, actual Source6 QSV/
software controls,2explicit failures,7compatibility cases, inline menus and
HLS4M/current2.8M/next-default3M with continuing six-channel audio.210prefs/CC/
power restored, final activity/owned sessions0. Results and13-row OUTPUT_API.json
are under artifacts/results/MIM-PROBE-001; reviewed raw retired recoverably.
No Windows runtime/vendor-wide/publication/Pro claim. Per-client original-stock
routing remains user-deferred; original stock FFmpeg feature limits are distinct
from modern MIM Legacy Transcode. No protected Core/INI/engine changes.

## Current2026-11-25 - MIM-OUTPUT-001 development

Normal SageTV manager installs0.1.36.20261125.230424/JAR5305664cd4ae8fb798657dc3f369c498ab80e826515f4e5471700fd83e6da08a
and scoped encoder-policy wrapper. Restart verified recording/UI/client0 and
all20protected stock hashes before/after; live INI/qualified engines unchanged.
Optional outputSettingsRevision1 and native encoderPolicyRevision1 accept
validated immutable resolution/FPS/codec/audio/remux intent, preserve it across
restart/quality replacement, and return requested versus observed metadata.
Hardware Only requires an exact owned job reporting hardware encoding; Software
Only also needs actual software attribution. No shared INI changes.

Full local suite, real CPU output/seek/INI test and installed232 software/QSV,
concurrent-policy isolation, seek, Source AC3, software HEVC, negative-container/
policy and omitted-options legacy Copy rows pass. First API software start502
did not recur on unchanged reruns; cause remains unproven. Preserve failure
report; do not call it fixed. Android affected software/QSV/HEVC/status/native-
Pull qualification passes on final115/05697001, all203preferences restored.
An initial HEVC repeated frame is non-repeatable in controlled comparisons;
cause remains unproven, no speculative decoder/GOP patch. Native full mapping/
raw-input/owned-stop and real independently decoded HEVC segment tests pass.
commission-output-settings.py is the guarded reproducible production-API gate.
MIM-STOCK-001 now defers true per-client stock-engine routing by explicit user
choice to preserve existing launcher clients. Non-TS segment delivery refuses,
not fake MKV/PS support. No Core/175/185/publication change.

Current automatic-policy follow-up: stock232 normal-manager Java snapshot
0.1.36.20261125.023018/JAR8de986335f650f768acc9ceb04952c2fd4f7c83296459e460e90e6d964007a00
loads after independently idle restart; stock20 unchanged. A real Chrome HLS
run reproduced missing recovery at~30s reserve because normal segment refill
oscillation reset the adjacent250ms test. Recovery now bounds cumulative loss
over ten high-reserve samples; recorded oscillation and sustained-drain tests
plus the full Java/HTTP/runtime/stock-STVI regression pass. Chrome/WebKit actual
4000→3000→3750 handoffs pass on020729. Non-Pro then proves8s recovery cannot
be reached by paced6s HLS;023018 uses a5s floor without buffer/burst inflation.
All four supported Non-Pro HLS delegates pass actual down/up/seek/pause/resume
and full restoration. Current Chrome/WebKit automatic QSV in-place down/up
pass independently measured output/same-process/frame checks; six real
off/healthy/transient browser negatives pass. Linux WebKit native stalls even
without adaptation; the actual native-Safari consumer row remains separate.
See Web WEB-127/AUTOMATIC_TEST.md and Android HLS-005/AUTOMATIC_TEST.md. Do not
infer universal/phone/Windows acceptance or publication.

## Current2026-11-25 — ADAPT-001 / MCP-ADAPT-TEST-001

Shared Java buffer controller and Direct buffer-report HTTP scope pass policy,
HTTP and existing runtime-rate contracts against stock-JAR Java8. Java-only
normal-manager0.1.36.20261125.011454/JAR87be307ccee1b0006f4f900a48db0a6d4badf73ddbec784d2d0d055e1eda3caf
is loaded on stock232, native packages/dependencies unchanged;20stock hashes
pass after guarded restart. Exact-session leased test override/clear uses only
public plugin config through authenticated MCP23, not global INI/encoder edits.
Range/CAS/lease/pause/isolation/once-only/handoff-budget tests pass. Actual
MCP test control qualifies both-browser same-QSV packet2000/2500 changes and
Non-Pro VAAPI presented handoffs/clear/139prefs/power/zero-session restoration.
Corrected fully-fetched-output readiness uses actual publication freshness,
not extra unfetched reserve. Parent ADAPT001 automatic-pressure/recovery gates
remain open; no175/185/Core mutation or publication. Compact MCP control RESULT.

## Current Windows185 - MIM-WIN-001

Normal manager loads0.1.35/MIM0.4.20 with final Web3.3.0 on stock Windows
Java8u441. Optional registered native Job start/stop is qualified: exact37ms
blocked-writer stop, unrelated-process refusal, Non-Pro native DVD and both
Chromium/WebKit recording-to-DVD/root/feature/chapter/Stop pass. Final installed
Direct transcode repeated seeks/captions/EOF/zero markers pass after MIM's
OS-owned forced-stop claim correction.37protected stock files/INI intact.
Runtime MIM-WIN-001 is scoped-complete: Non-Pro growing HLS/Copy/Direct/classic
controls and actual Chromium/WebKit growing consumers pass;37stock files/INI
intact,136preferences/awake restored, test recordings/tuner released, final
19:57Z185/232 idle/jobs/claims0. Windows in-place rate/full hardware decode
remain unavailable; intermittent raw-QSV device failure/hung WebKit inspection
does not recur on fresh Auto/four file/four raw tests, not claimed fixed.
A real0x13A dump implicates Portmaster1.1.2/PMas, not Intel/FFmpeg; user says
leave Portmaster unchanged and continue. Authorized SYSTEM V: restoration
corrects post-reboot desktop-only mapping without new credentials/Core edits.
Do not patch Java/Core/drivers or repeat completed Linux scopes. No publication.

## Current2026-11-24 — qualified optional Linux-QSV scope

MIM-QSV-001 is now corrected/qualified for ordinary Fixed Linux system-memory
H.264/captions: normal-manager0.1.32/MIM0.4.17 installed, JAR646a8db9 and
wrapperd2c042eb, stock20/INI/engines preserved. One-frame queue avoids the
independently reproduced Intel async-worker SIGSEGV, preserving captions/GPU
and existing bitrate/VBV. Non-Pro Media3/Legacy Exo actual startup/42s sustained
seek/repeated seek/Pause/Play/EOF/no orphan pass; HDMI caption/picture reviewed.
Auto/sitefalse restored. Runtime RESULT.md owns evidence and exact limits;
below0.1.30/classic-failure notes are historical, not the current open defect.
No public release or175/Windows install.

Optional site/client Linux-QSV control and settings-accessible synthetic test
are qualified to the scope recorded below. Shared RuntimeBitrateControl uses absolute
idempotent targets, matching QSV reset plus later progress, immutable ceiling,
bounded cooldown/recovery and uncertain-result hold; no Core/stock-FFmpeg edit.
Self-test is in generic plugin settings and generated STVI Hardware Test;
clients reuse its optional API. Synthetic6->2->2.5Mbps output/clock/decode proof
uses copied INI and owned scratch, protects recordings/playback/new activity,
saves compact report and never claims audio/caption/device certification.

TEST SETTINGS RESTORED2026-11-24: normal Configure Plugin readback confirms
hardware.backend **auto**; public plugin CAS readback confirms site **false**.
No other user setting changed. The INI may now explicitly contain the new
false key; do not claim original whole-file byte identity after these authorized
settings tests. Adaptation itself never edits shared INI. Temporary forced
classic-QSV fallback reproduced known post-seek rc139; original Auto native
fallback retest passes. Do not certify classic QSV from the eligible CBR profile.

Normal manager0.1.30/MIM0.4.16/MCP0.1.22 loaded on stock232 after independent
0recording/UI/client restart guard1795485419161 and protected20 verification.
JAR997a5097; wrapper00c7f0a4; engines unchanged. Actual corrected public-settings
test PASS67.548s, measured6091.888/2016.281/2473.861kbps, same process/60fps/
clean decode; active-playback409 refusal passes. RATE-TEST-001 ledger-complete.
First diagnostic's inherited progressive VPP120fps mismatch is corrected only
in private diagnostic settings, not production deinterlacing. Compact result
artifacts/results/RATE-TEST-001/RESULT.md. Earlier MCP self-upgrade bootstrap
activity was UNKNOWN, never zero proof; that restart is separate history.

Full plugin local regression, both wrapper/package builds, Android focused
compile/tests and Web settings Chromium/WebKit local DOM pass. Web full local
validation passes; corrected stale test-only fresh-session/resize
assertions and explicitly regenerated reviewed272-entry Android inventory.
User now authorizes full affected Non-Pro/Web testing, including outstanding
Android HLS-001/002 physical scope, superseding that earlier device skip.
Non-Pro25/AFTMM/API25 ADB authorized, timeout0; candidate signed debug APK
f47e91c9 installed successfully/settings preserved. Four supported Non-Pro HLS
delegates/quality/seek/pause and Media3 actual EOF pass; live HDMI captions
reviewed. Final Chromium/WebKit actual production-policy output/GPU/PID
reduction/recovery pass, including fresh3segment541.168→609.249kbps in Chrome.
All four supported Android delegates pass actual in-place reduction;
Media3/legacy controlled-delivery4000→2200→2750 and missing-provider fallback
pass. Focused optional/old/uncertainty/idempotency/lifecycle negatives pass.
Compact consumer/shared results retain exact scope; no physical WAN,
Windows/NVENC/acoustic/classic-QSV or universal certification. No publication
or175/Windows mutation. Preserve held release and unrelated deferred tasks.

## Current2026-11-21 — HLS-START-001 development complete

Candidate0.1.28/MIM0.4.15 implements Android HLS-002's optional responsive
profile. Only explicit negotiated Transcode changes segment cadence/initial
read-ahead/QSV handling. Actual completed-source truth gates6s burst; steady
pacing, subtitle PIDs and180s nominal window stay bounded. Known writer truth
also enables following when the client hint is false; old/unknown callers
retain legacy semantics. Seek/quality candidates inherit and revalidate policy.
Full local plugin tests including HTTP/negative/lineage and source validation
PASS; both platform packages/manifests/checksums PASS. Final packaged JAR
7a4b44434e4f667ccc60264b68c4c2376fa168e9ade5e230a2d36e53c36d4a05.
Current server remains unchanged; no installation/restart or publication.
Physical GPU/Windows/Android/WAN remains untested for this candidate by user
direction. Compact artifacts/results/HLS-START-001/RESULT.md. Serialize
build/test/package operations within this project; independent projects only
may compile concurrently, as documented in WORKFLOW.md.

## Current task reconciliation2026-11-20

Linux MIM-STDIN-001, REMOTE-001/003 provider contracts and STOCK-DVD-001 are
ledger-complete to their existing physical/consumer scope. Web WP08-006/WEB087,
Android GATE-001/revision502, Web052/053/055/105, Android EXPERIENCE ledgers and
the prior stock-DVD report supply the formerly missing completion updates.
Web023 final physical cellular/VPN is now complete. Android physical WAN,
Windows and the two original Web intermittent stalls remain separate, not
claimed fixed. No runtime/build/install/restart/publication in this docs-only
reconciliation. Older ACTIVE, three-hour and pending-Linux notes are history;
no runner remains. Workspace task.md is the concise current index.

Current2026-11-19 21:43Z: paired MIM-PIPE-002 commissioning ledger-complete:
same-channel WTTW fullGPU960s/natural ended/exit0/ENDLIST/ownedcleanup plus
affected CBS/still/DVD/caption/control/package proof. Repeated stock20/INI/
four-engine/JAR/wrapper checks pass. Original84256 tail absent; no exact-stall
cause claim. Web three-hour elapsed public-HLS test now running on stock232;
do not restart/compete. MIM-STDIN-001 legacy Fixed/Windows and unrelated
tasks remain separate. No public release/Core/175/settings change.

Current2026-11-19 21:16Z supersedes historical ACTIVE notes: installed
0.1.27/MIM0.4.14/JARdd1fc8e0/wrapper8fc256aa verified; WTTW194346 natural
fullGPU D/F/E completion passes960s/28640actual phone frames/exit0/ENDLIST,
exact owned recording cleanup and restored profiles/schedule. Web caption-only
updates100/101 installed via normal manager202559, affected actual phone
PMT/EOF/reconnect/original UK/ordinary90sEOF pass. Stock20/INI/engines unchanged.
Original failed84256 tail absent; preserve prefix/logs, no exact replay claim.
Windows physical deferred; no publication or175 change.

## Current2026-11-19 at17:52Z — shared-process Linux qualification complete

MIM-PROC-001 moved to checklist ledger: local blocked-duplex/retained-owner/
admission/independent linkage plus actual phone CBS natural494s/ENDLIST/Stop,
one-picture4rows, ALADDIN20s/pixels/clock and original UK captions5rows PASS.
JARdd1fc8e0/MIM0.4.14/stock20/INI/engines match171125/173507/174758 checks.
Web default-HLS missing-IDR defect independently reproduced and corrected in
its owning plugin; normal manager174337/WAR2821a856 installed. WTTW11.1 phone
natural runner11778 ACTIVE through18:00Z, fullGPU D/F/E stage0 startup; do not
restart or compete with its encoder/inspector. PIPE002 original-channel final
acceptance still active. Windows physical deferred, no publication/Core change.

## Current2026-11-19 at17:19Z — MIM-PIPE-002 commissioning

Paired0.1.27/MIM0.4.14 normal-manager39001 update completed; Restart Later,
independent retirement, guarded232 restart171009Z.171125 verification PASS:
JARdd1fc8e0/wrapper8fc256aa match packages,20protected stock files/INI/engines/
Web WAR63184ec8 unchanged. Both wrapper builds, raw EOF6/duplex/control/signal/
actual-media/deterministic runtime and plugin package gates PASS. Physical
phone natural-completion27016 ACTIVE; do not compete with its encoder or
inspector. Keeper ON60s. No175/Windows/Core/publication changes. Earlier
runner5627 and old package statuses below are historical, not active work.

## Current2026-11-19 — MIM-PROC-001 / Web WEB-097 local dependency

15:51Z:0.1.26 installed via normal SageTV manager; one independently idle
guarded232 restart153119 loaded JARc234b3d8. Read-only154431 verifies stock20,
unchanged INI/FFmpeg/probe/MIM0.4.13 and Web154016/WAR63184ec8. Actual Web health
reports protocol1 available. Completed-original default fullQSV Stop62ms and
independent encoder retirement pass. Natural-phone recording runner5627 remains
active until16:00Z under Web WP11-008; do not interrupt/compete. Initial growth
passes, software fallback is explicit, original startup/stall still separate.
No release/Core/engine/175/Windows changes. Physical completion/teardown remains.

Historical15:27Z: candidate0.1.26 built/deterministic package tests PASS, JAR SHA256
c234b3d813555b40a0f0d6d7b3da2c866ed8e65d178ab89939982e8e5d9fd8248.
Independent public API and existing stock-only DVD blocked-pipe/close tests pass.
Web's affected lifecycle integration/tests pass locally. New package staged
only as normal-manager input on idle232; manager25882 ACTIVE under Web project
WEB097. Do not install/restart around it. Installed runtime remains0.1.25
until that manager actually updates and the guarded global-JAR restart loads
the new API. MIM0.4.13/engine/INI unchanged; baseline WEB097/152507 captured.
WEB099 physical motion is now user-accepted; former in-progress notes below
are historical. No publication or175/Windows/Core change.

Web's actual stock232 natural-completion Stop deadlocked in Process.destroy
while its feeder held buffered stdin's monitor. Browser-only correction cannot
release that OS pipe. New optional OwnedProcessControl protocol1 exposes the
existing OwnedProcessStop implementation to other plugins by actual Process
reference only; no new PID/shell/remote endpoint or duplicated kill algorithm.
Independent-package blocked-duplex/ownership regression added. Not packaged or
installed yet; runtime remains0.1.25. Current iPhone WEB099600s motion test is
not interrupted. Web consumer integration/affected close tests and normal
manager commissioning remain required; Core/engine/INI/Windows unchanged.

## Current2026-11-18 13:19Z — MIM-STDIN-001 dependency installed

Normal manager installed unpublished0.1.25/MIM0.4.13 after guarded232 restart
13:09:31Z and independent0recording/UI/client proof. Packaged JAR34808b77 and
wrapper hashes match server;20protected stock/INI24c1652f/FFmpegceaf236a/probe
b9b6bed1 are unchanged. Six exact raw-stdin count/hash/control/media/init and
deterministic package gates PASS; four engines unchanged, both wrappers built.
Actual one-picture DVD now produces one HLS segment/highlight, so missing
input is fixed. Web Safari zero-target manifest failure is separately owned
and under qualification. Continue affected still/Fixed/caption/teardown tests;
Windows physical deferred. No publication/Core/stockFFmpeg/INI edits.

## Candidate24 REMOTE-003 loaded; Android and Web browser rows pass

Final browser update: Web013345 actual stock232 Chrome153/WebKit source-image/
coexistence/full-QSV/quality recovery/abort and independent preview retirement
PASS. No extra playback stream or Core/INI/engine change. User-owned physical
iPhone HDMI acceptance follows; Windows remains deferred. Compact Web053
BROWSER_ACCEPTANCE and owning REMOTE-003 PROGRESS retain exact scope; prior
browser-in-progress text below is historical, not current status.

Current2026-11-15 Chicago: actual provider image/cache/identity/expiry gates
PASS. Android115/8f3e6c05 now passes Media3, legacy Exo, Copy, GSY/Media3 and
native-off preview coexistence/fallback on Non-Pro25/stock232.53 focused JVM
tests and65 source contracts pass; settings restored and final0activity/Direct.
Web053 source consumer is built/staged for normal manager installation; actual
Chromium/WebKit qualification follows. User will perform physical iPhone HDMI
testing afterward. No stock Core/INI/engine change or publication. Historical
unhooked-client/provisional provider wording below is superseded.

Normal manager installed corrected24 JARc4fc5f0c / ZIP0bbee59d, never earlier
c76b2990. Fresh immediate restart guard1794788430027ms UTC independently
0recording/UI/NetworkClient; post1794788484800ms UTC0activity/encoders and
20stock hashes. All INI/three engine hashes match23/22 baseline. Loaded source
preview1/previewLease1,0active sessions/leases. Actual API image/cache/independent
fixture byte-match checks have reached the real120s no-encoder lease-expiry
wait (driver99213); final receipt/consumers/coexistence remain OPEN. Do not stop
at this provider checkpoint or call it Android/Web feature certification.

Update:002136Z FIVE actual API rows PASS, including independently matching
40s/10s JPEGs, cache47ms versus718ms first image, stale refusal and real120s
expiry. Final1794788623437ms UTC0activity/playback/preview leases, stock20
verified. Keep source10/source40 JPEGs for active consumer comparison. Android
pure preview-client source/five tests now exist but are unhooked; JVM41979 is
running, installed APK remainsc90 and Web source unchanged. Continue consumer
integration/coexistence, not a provider checkpoint stop.

### Historical source/packaging checkpoint

Optional source-owned preview reuses ordinary MIM single-frame MJPEG, not the
blocking stock GenerateThumbnail API or another playback stream. Source now
has finite owned ThumbnailJob, bounded memory/identity/cancel cache and POST
exact-token preview route/revision. Initial job/cache tests PASS; HTTP/service
qualification, packaging/manager/actual-image/consumers remain open. Windows/
always-transcode/unisolated policy unavailable. Do not install/claim24 from
these partial tests. Results/REMOTE-003/PROGRESS.md records before/after scope.
Stable suite34241 PASS including binary HTTP/source release/preview-only
lease capacity/writer/teardown with zero new playback producers. Actual MIM
baseline generates4655byte JPEG, exit0. Candidate24 packaging is in progress;
The earlier source-only checkpoints below are historical; loaded state above
supersedes them. Consumers remain unqualified.

## Current23 loaded: REMOTE-002 Linux scope COMPLETE

Fresh restart guard1794785242747ms UTC0activity; loaded JAR879c0900 matches
package, post1794785292527ms UTC0activity/encoders and20stock hashes. INI and
all three engines match22 baseline.232821Z real API miss42s/hit42s/hit999999
clamped86016ms/not_needed zero pass, final1794785319699ms UTC0activity/Direct.
Non-Pro25/Android115c90 affected Media3232910Z and legacy233115Z physical
seek42s/actual new frames/pendingfalse/pause/resume and source-owned traces
PASS; reviewed burned46.813s/readable42/44/46s cues in both captures. Actual
audio decoder identities independently distinguish the HTTP families. All
136prefs/CC/power restore, final1794785475627/1794785593048ms UTC0activity/Direct.
No Android rebuild, repeated network matrix, Core/INI/engine change or release.
REMOTE-002's Linux scope is complete; remote quality/shared experience parents
remain open for their separate remaining requirements. Windows deferred.
Exact contracts now documented in docs/DIRECT_SESSION_CONTRACT.md.

## REMOTE-002 candidate23: normal-manager installed, guarded restart pending

Local Java8/source/HTTP/service/launcher and bounded cache tests PASS. Source
and ffprobe file identities (regular/fileKey/size/mtime/creation) must match;
strict public writer=false on every request,32entry LRU, no negative cache or
probe under shared lock, lifecycle-clear epoch guards. Existing mandatory
duration/seek bounds remain; unknown/live/identity-less sources use original
bounded probe. No TTL/disk/background/encoder/Core/INI change.
Normal deterministic23 package JAR879c0900, JAR ZIP1e4edbf2; Linux System ZIP
721b527d and MIM0.4.12 package6a16b5a9 unchanged. Shared stager verified plugin
ID/type/ZIP boundaries/checksums and normal SageTV manager installed23 through
the owned browser UI, reporting RESTART. Runtime22 remains until restart.
The first restart guard correctly refused the retiring owned Web UI; no
restart occurred on refusal. Subsequent idle proof1794785210071ms UTC is
zero recordings/UI/NetworkClient/encoders; protected20 bytes verified. INI and
three engine hashes match the22 baseline exactly. Fresh immediate guard still
required before actual restart; then cache API and affected Non-Pro source/
content/caption/seek checks, not repeated network/negative matrices.

Current22 consumer sub-gates now pass pending seek/STOP cancellation,
prepare/candidate-media failure (both Android HTTP families), old/missing
quality capability and native Fixed-Off/actual Copy fallback. Settled fast
captions pass GSY/Media3230959Z (burn25.092s,24/24.5s cues) and legacy231349Z
(burn25.058s,23.5/24/24.5s cues). Both have actual4000->2800->3500 renderer
commits/42s and5s seek/pause, current-generation diagnostic traces, restored
136prefs/CC/power and final zero activity/Direct. Detailed Android result is
authoritative; no physical WAN/HDMI/audible-sync or publication claim.

## Current22 loaded: shared two-way quality and exact producer proof

Negotiated qualityStartRevision1 accepts session-local initial videoKbps
(default6000 for legacy callers); ceiling is immutable across handoffs/seeks.
qualityRecoveryRevision1 requires explicit recovery=true, maximum25% increase
and original ceiling, same60s cooldown/two-attempt total budget. Legacy quality
stays downshift-only. Exact MIM PID attribution replaces ambiguous same-input/
newest-job matching during overlap; missing PID stays unknown. Local service/
HTTP/Android custody/advisor tests/builds PASS. Normal-manager22 is loaded,
JAR4280236b, restart guard1794771042623ms UTC independently0activity and
post1794771092382ms UTC stock20/INI/engines unchanged.193610Z11API rows PASS,
synthetic ACK only, real60s recovery/ceiling/cooldown.195109Z exact owned
wrapper+child witnesses independently prove both overlap producers use VAAPI
decode/deinterlace/encode. Results/REMOTE-001/PROGRESS.md records hashes/scope.
Android current115c90a2193 corrects the stale seek guard and preserves adaptive
budget across seeks. Exact Non-Pro25/stock232 measured network Media3215855Z
4000->1800->2250 and legacy220349Z4000->2000->2500 functional/control rows PASS;
actual renderer ACK, stock42s output and pause/resume. Both GSY delegates pass
manual4000->2800->3500 and production requested/accepted/unknown-display trace.
Media3 fast and settled GSY/legacy captions are readable; early other recovery
captures need settled follow-up.222354Z client prepare503 keeps actual original
A/V/1producer, final0activity/0Direct and protected20/settings restored.
External HTTP1.0 test forwarding caused artificial starvation; known-length
HTTP1.1 reuse matches native control. No production thresholds were weakened.
Continue candidate failure/seek/STOP/optional fallback/remaining consumer gates,
not a checkpoint or REMOTE-001 closure. No provider/runtime change since22.

## REMOTE-001 shared Android/Web experience batch IN PROGRESS

CURRENT21 is manager-loaded: restart guard1794768410807ms UTC independently
0recording/UI/native; post1794768460939ms UTC exact JAR432cdb12, protected20/
shared INI/engines unchanged. Focused service/HTTP/deterministic package and
EIGHT actual API184850Z rows pass (synthetic ACK only). Non-Pro Media3/115
APK82ceb4ef184908Z correct burn21.755s after handoff and45.812s after42s seek,
readable captions and actual ACK/reported pause controls. Continue remaining
affected rows; no publication. Update: legacy185137Z, GSY-Media3185407Z and
GSY-legacy185911Z also pass all four scoped completed-file handoff/content/
caption/seek/pause rows. Android32JVM/58backend/5quality/39MCP tests pass,
136prefs/CC/power restored. Final1794769295674ms UTC0activity/encoders, stock20
verified. Continue remaining failure/supersession/fallback/network/two-way/
independent GPU-overlap qualification, not repeated completed device rows.

The21 dependency correction: Android115 APK82ceb4ef ahead-preroll now gets
actual frame-ACK6000->4200 and reported seek/pause in Media3/legacy/GSY-Media3,
but independent burned content remains near zero after a42s reported seek.
Isolated stock232 provider start42s reproduces: active=false frame42.042s,
active=true frame0. Actual Android source is the canonical file, not a wrong
fixture; MiniClient supplied a stale true timeshifted hint. Client cannot infer
server writer truth from that bit.21 uses existing public SageTV API to remove
true hint ONLY when IsFileCurrentlyRecording is strictly Boolean.FALSE;
unknown/real writers preserve follow. New adaptive handoff refuses unqualified
real/unknown writers while leaving original playback/budget intact. No engine/
INI/Core change. Earlier failure is corrected in Media3; remaining affected
burned-picture/current-clock gates continue. Installed runtime is21.

CURRENT manager20 is LOADED on stock232 with optional atomic qualitySeekRevision1.
Fresh restart guard1794765278031ms UTC proved0recordings/UI/native; loaded proof
1794765334256ms UTC and exact JAR7173e907 verified. All20 protected stock files,
shared INI/three engines unchanged. Seven real API rows175657Z pass pending/
committed atomic seek plus existing handoff, with SYNTHETIC ACK only. Android
115 production-menu test retains original but fails publication reserve; its
client preroll correction and actual frame/caption gates remain open. No
publication or Core/engine replacement. Prior checkpoints below are historical.

The atomic qualitySeekRevision1 design addresses Android's native
seek can race prepare/presentation commit: old token may disappear after commit,
candidate restart is refused before commit. Choosing a token, blocking the UI
or replaying an ordered seek cannot resolve that ownership race client-only.
New existing-owner /quality/seek resolves exact old/candidate lineage once,
including expiry; foreign/stale/STOP cases refuse and no source resurrects.
No Core/INI/engine changes. Complete service/HTTP/strict lineage suite,
deterministic package/normal-manager install/restart/actual API pass; affected
Non-Pro consumer gates remain required. Runtime232 is20. Do not stop at
this provider checkpoint, publish, or mark Android/video acceptance from it.

LATEST: normal manager19 is LOADED on stock232. Optional handoff1 production
API five rows PASS20261115T160422Z (SYNTHETIC presented ACK, not renderer proof),
complete service/HTTP suite and failed-start/cancel/expiry/capacity gates pass.
Installed JAR matches0f984b75;20 stock hashes/INI/three engines unchanged, final
0activity/encoders/Direct sessions. Compact results/REMOTE-001/PROGRESS.md.
Web/Android consumers and actual presentation/caption/GPU attribution gates
remain OPEN;19 is unpublished. Prior18 checkpoints below are historical.

Latest clarification: user permits temporary overlap while the new stream is
prepared/switched, not a permanent rendition ladder. This supersedes the strict
single-encoder policy described in historical checkpoints below. New optional
qualityHandoffRevision1 adds prepare/presented-commit/abort with one global
pending candidate,45s monotonic expiry, capacity/seek/STOP/stale-token guards;
legacy /quality revision1 remains unchanged. First service/HTTP suite passes,
final cancellation-race hardening/consumer/device/deployment gates still open.
Stock232 remains manager18; no new candidate installed at this checkpoint.
Placeshifter audit: MiniPlayer1872 estimates Push throughput/client buffering;
FFMPEGTranscoder1775 writes videorateadapt through stdin; legacy FFmpeg changes
video codec bitrate in place. MIM already has command forwarding/compat code,
but actual output-rate support per GPU encoder must be measured, not assumed.

LATEST: stock232 manager18 is LOADED; actual Direct capability revision1 and
seven provider gates PASS, including VAAPI hardware decode/encode6000->1000,
published old media, token/cooldown/Copy refusal, preserved quality on42000ms
seek and exact teardown. Shared INI/three engine hashes and20 stock hashes
unchanged, final0activity/encoders. See results/REMOTE-001/PROGRESS.md; Android
consumer/visible captions/two-way quality remain open. Earlier checkpoints below
describe installation progress, not the current loaded version.

Latest2026-11-15: manager update18 completed and requests RESTART. Its pending
state is not a runtime failure/pass. Both restart attempts use fresh independent
0recordings/UI/native-client proof; unknown/stale activity aborts. Plugin-owned
ffmpeg.real.ini and all three existing runtime executables hash-identical before/
after manager installation; stock20 hashes pass. New JAR ZIP SHA256
9d2fe028cab68bc50307c712adb1ef70282fad29f9364d58071d99675eb810e4,
JAR SHA25663d8e0c4d95b8d03db064a93cd68265a2c9accbba560def5500ef2fdec9b2da8.
Confirm running revision1 after restart, then affected Direct/client rows.

Current local candidate0.1.18 adds optional revision1 session-only Direct
quality reductions, exact-token/lifecycle guards, cooldown/two-attempt budget,
caption/deinterlace/source ownership and default preservation. User rejects
multi-rendition encoding: quality now stops/confirms the old producer before
starting its replacement, retaining old published media for handoff. Service
regression proves STOP precedes new launch and refuses unconfirmed termination
without allocating another session. Latest complete Java/service/HTTP suite PASS.
The prior HTTP fixture slept through STOP; corrected to obey existing MIM
control, not relaxed production termination. Candidate is NOT installed:
stock232 still has17/MIM0.4.12. No engine/Core/INI replacement or publication.
Revision1 is downshift-only; two-way ramping/Android physical consumption open.

Earlier task-addition checkpoint:

User explicitly requests all useful Web transcoding/remote improvements for
Android too, without requiring Client Extension/Web for normal playback.
Audit proves Direct service hardcodes6000k and has no per-session quality API;
client cannot change that existing producer via supported current contract.
Add bounded optional quality capability to this existing owner, not shared
INI edits, another transcoder or Web dependency. Linked Android EXPERIENCE-
002/004/005; owning TASKS contains gates. No plugin runtime changes/install
or physical results yet at task-addition checkpoint; current loaded1.17 stays.

## DVD-SPU-002 COMPLETE (2026-11-10; VCE-014)

Supersedes progress below. Actual manager0.1.17/c84b2a4e on stock232 passes
sparse Transcode first/post-seek long-pause Spanish/full_gpu, Copy inventory
with revision3 client remap, PAL controls and real child/Standard Disable/
old-client Native fallback. Bounded5s/8MB per-job probe/direct stderr avoids
missing SPUs/Linux mirror circular wait; public owned ProcessHandle fixes
Java11 buffered-stdin close deadlock, blocked-pipes regression PASS. Shared INI,
MIM0.4.12 engines/Core untouched. Original settings/power restored,
final0activity/no child. Extension artifacts/results/VCE-014/RESULT.md retains
evidence/limits. Windows physical DVD DEFERRED; candidates unpublished.

## VCE-014 dependency IN PROGRESS

Current1.17 is LOADED after guarded restart. Sparse physical0x22/wire66 first
start visibly passes Spanish. Seek50s/long pause restores both DVB tracks,
selected bitmap3, advancing A/V/full_gpu; visible cue after seek still pending.
Extension1.14 separately corrects first-input representation clock custody and
actual-sector angle guard. Stock hashes intact, shared INI and engines unchanged.

Newest1.17 candidate is manager-installed, awaiting guarded restart.1.16 wider
probe reproduced a15s identity wait and correctly chose Native; it was NOT a
Transcode pass.1.17 routes child stderr directly to the plugin reader (per-job
log_ffmpeg_stderr=false), avoiding MIM's Linux raw-input mirror circular wait;
MIM engine remains0.4.12. Shared INI remains untouched. Focused suite/package
passes; actual sparse seek/subtitles still pending. Extension1.13 owns angle
resync; compact Extension VCE-014 report records exact failures and partial passes.

Latest runtime1.15 /6a417454 on stock232. Sparse Spanish wire66 visibly passes
Transcode, PAL Copy/Transcode English passes. Post-seek+pause A/V recovered but
SPUs absent: actual input header has no subtitle streams because ordinary0.5s
probe misses the next authored cue. Candidate1.16 changes only the job snapshot
to bounded5s/8MB probe;1.12 companion rejects omitted declared/selected streams
and safely uses Native instead of silently removing subtitles. Shared INI and
hardware policy remain unchanged; MIM0.4.12 unchanged. Focused suite/package
pass, manager install in progress, affected physical reruns pending.

1.14 actual startup deadline reproduced a provider-close deadlock: Java11
Process.destroy waits on buffered stdin held by a blocked writer; thread dump
20261110T052250559549Z proves it. Exact owned FFmpeg child324 was recovered
under fresh0recordings/only abandoned testUI, no server restart/Core mutation.
Candidate1.15 uses public Java9 ProcessHandle to stop this process tree without
pipe monitors; unsupported Java8 declines optional DVD mode, normal playback
unaffected. Both-pipes-blocked regression passes. Per-session INI snapshot
enables input info (MIM normally overrides CLI loglevel), keeps shared INI byte
identical and cleans generated snapshots on close/start failure. Engines stay
0.4.12; actual physical correction still pending.

Sparse physical DVD SPU0x22 loses identity when converted to DVB. Client alone
cannot recover this from two und output tracks. Candidate1.14 exposes bounded
input-probe physical IDs before first transformed OPEN; unknown syntax must
fail safely to Native. Unit suite passed identity implementation; package and
physical requalification pending. Loaded232 remains1.13, engine0.4.12 unchanged.
Extended PAL/angle/scan gates remain active; Windows explicitly DEFERRED.
Fresh borrowed settings/awake lease ACTIVE; Extension VCE-014 owns restoration.

Linux DVD service qualification COMPLETE2026-11-10 to recorded NTSC/ALADDIN
scope. Windows185 explicitly DEFERRED, never accessed. Stock232 real manager
loads1.13 JARf179a083e69c7f10aa021e6d9b3c415ee6351e5e9496614a23cfff59b1ad601f;
engines0.4.12 unchanged. Atomic stopped-provider/creation guard, active-session
cleanup and bounded exact-session real child failure tests pass. Physical
Standard Disable, real full_gpu session4 failure -> advancing Native/HDMI and
fresh provider-disabled Native load pass. Copy and full_gpu Transcode English/
Spanish bitmap ordering, seek/long pause controls retain scoped acceptance.
Client07 fixes empty-PES native-menu parsing and viewport; do not attribute
that source error to MIM. Public114 no-ack client stays Native/no child.
All borrowed options/hook/136prefs/power restored;0recordings/UIs/clients,
protected stock files PASS, no DVD orphan. Compact Extension VCE-003 result
owns numeric evidence/format limits. No commits/publication or Core replacement.

## Latest loaded and scoped physical result

0.1.11/5a330dc0 now loaded through actual manager on stock232; fresh0recordings/
UIs/clients guard and protected hashes PASS. Canonical Copy English/Spanish
and full_gpu Transcode English subtitle identity visually pass after ordered
SPU mapping, with client05's palette/bitmap-track fixes. No MIM engine/Core
change. Android and companion test settings/power restored, final idle proof.
Full provider-failure/Standard-Disable/lifecycle and Windows185 qualification
remain open; user leaves Windows PENDING. No publication/commit. Earlier
not-yet-loaded statements below are historical. See Extension compact report.

## STOCK-DVD-001 subtitle-identity correction

Development0.1.11 is packaged/tested and catalog staged (CASa05453b1), not yet
loaded. Actual canonical VOB ffprobe order is SPU0x21 then0x20. Generic0:s?
reverses authored selectors after remux/DVB conversion; both output languages
are und, so client ordinal filtering alone cannot recover their origin.
Use fixed bounded optional physical0x20..0x3f maps instead. Focused stock-JAR
suite, deterministic Linux/Windows packages and local5s Copy probe pass:
outputSPU0x20 then0x21. JAR5a330dc0. Same MIM0.4.12; protected stock files stay
untouched. Actual manager install/idle restart and bitmap/language retest next.
Windows185 remains PENDING by user direction, not a current Linux blocker.
No release/commit. Extension VCE-003 compact report owns physical observations.

## STOCK-DVD-001 runtime checkpoint (2026-11-10)

Actual manager0.1.10 development loaded on stock232, JAR5c9b354b. Protected
stock hashes PASS after fresh0recordings/0UIs/0clients guarded restarts. Engines
remain MIM0.4.12. Stock-only service/optional SPI separation is exercised by
Extension/Non-Pro25: Copy/Transcode starts and source-NAV anchored seek30 reach
independent HDMI; Transcode reportsfull_gpu, Copy reportscopy. Spanish menu
selection reaches clientstream48513 and independent HDMI440Hz tone. Exit7
regression first failed (EOF wrongly complete);0.1.10 bounds exit-status
inspection and exposes an IOException rather than clean EOS. Stock-JAR Java8
plugin contracts and deterministic Linux/Windows packaging PASS. Physical
provider-failure fallback/lifecycle/Windows qualification remain open. Windows
185 SSH unreachable this session; no Windows mutation or physical pass.
No release. Extension compact VCE-003 qualification record owns cross-project
observations; newer menu/title transition failure stays open in Extension.

## STOCK-DVD-001 / VCE-003 active migration (2026-11-09)

User requests remaining stock Core migration. Development0.1.9 extracts the
existing DVD finite-stream implementation into StockDvdStreamService (fixed
contract1), with a thin optional legacy Core-SPI adapter. Stock-only classpath
resolves the service/Session without sage.DVDStreamTransform*, bounded finite
and full-output-queue shutdown tests pass. Process ownership stays here, never
in Extension/MCP/Android. Service/HTTP status has no optional Core linkage.
Same MIM0.4.12 engines, existing copy/VOB/transcode/INI semantics unchanged.
Not yet installed or physically qualified. Public0.1.6 and qualified local
0.1.8 caption fix remain distinct; do not relabel their evidence for0.1.9.

## STOCK-CEA-001 corrected (2026-11-09)

Parent STOCK-005 found malformed CEA608 text in independent HDMI even with a
fresh90s fixture using2s captions. Isolated loopback31920 kernel drops increase
15795 in one run (54401->70196), identical RcvbufErrors delta; Android cannot
reconstruct lost upstream character pairs. Public0.1.6 stays immutable. Local
unpublished0.1.8/MIM0.4.12 candidate removes per-datagram FUSE stat/service-lock
work while preserving initial claim discovery and200ms active lifecycle checks.
All stock-JAR Java8/STVI/caption/session/recovery/launcher tests pass, including
monotonic wrap/pending/released claim checks. Deterministic package checks pass.
Real manager installs0.1.8, guarded idle restart21:48:06UTC loads it with stock
hashes intact. Fresh2s and original500ms fixtures now show complete readable
HDMI text; both caption socket drops and kernel receive errors remain0 across
161117 observed datagrams. Off/CC1/CC2/Off/CC1, pause/resume and fast fixture
FF/REW event225 recovery1048/1033ms pass. This is caption/output recovery, not
exact-frame seek evidence. Compact artifacts/results/STOCK-CEA-001/RESULT.md;
parent container commissioning/restoration remains separate.
No Core/native/stock FFmpeg replacement; no guessed Android timing delay.

## Current stock232 dependency candidate (2026-11-09)

STOCK-MAP-001/parent container STOCK-005 packages MIM0.4.12's automatic A/V
mapping correction as unpublished plugin0.1.7. Public0.1.6 remains immutable.
No new Java API/launcher/dependency policy; wrappers rebuild against unchanged
engines. Stock232 actual unmapped H.264 fallback previously yielded940bytes
without A/V, while explicitly mapped MPEG-2 and owned Direct/DVB pass. Preserve
INI, install/update only through manager, guard restart and recheck Core hashes.
Stock-JAR Java8/JDK11, session/caption/launcher/STVI, deterministic packaging,
both wrapper builds and real-media mapping tests pass. Actual manager updated
the Standard plugin to0.1.7/MIM0.4.12; guarded restart20:15:58UTC loaded it with
unchanged stock protected hashes and preserved INI. Previously failing unmapped
TheChase Fixed/DVB, endpoint-unavailable legacy Fixed fallback, and re-enabled
Direct VAAPI transcode/DVB seek/pause gates pass on Non-Pro25. HDMI confirms
picture/readable bitmap captions. Matching STVI0.1.7 metadata update now returns
Done-OK in the real manager, with no extra restart; STOCK-MAP-001 is complete.
Only parent commissioning/restoration remain. No public release or new Windows
physical qualification is claimed; engines are unchanged.

## Canonical repository / 0.1.6 (2026-10-21)

PLUGIN-RENAME-001 published the requested naming-only beta. GitHub/local root
is opensagetv-vibe-FFmpeg-Plugin; installed plugin IDs, JAR, Java API, launcher
and settings stay unchanged. The separate ffmpeg-mim repository still owns
runtime binaries: this release retains exact public MIM0.4.11 Linux/Windows
SHA256 b0113e24... and 5f0643d3.... Stock Sage.jar d76ded98... Java8/JDK11 build,
pinned stock-STV and recovery/session/caption/launcher tests pass. No server
restart or physical matrix replay is needed for these metadata changes.
Tag v0.1.6 identifies e07a7b9e95137aed6dd3c49823ae8dfc19be3c6d; exact-HEAD
CI39653287756 passed. Two complete builds match all ten artifacts, and ten
independent public downloads match GitHub/local SHA256 plus every dependency
MD5. Public release checksums and output/packages/SHA256SUMS are canonical.
Four entries submitted in OpenSageTV/sagetv-plugin-repo#131; merge remains
external, so ordinary catalog availability is not yet claimed. Existing release
history is retained. This follow-up is documentation only, not a rebuilt tag.

## PLUGIN-RELEASE-001 published and catalog submitted (2026-10-09)

Beta0.1.5: https://github.com/opensagetv-vibe/opensagetv-vibe-SageTVFFmpegPlugin/releases/tag/v0.1.5
Tag68fbbe4e0dcb21e3c8b13f0c41afb9166cff94e9 has green CI; all10 public
assets independently downloaded/GitHub digest verified. Four changed Standard/
STVi manifests reference exact verified MIM0.4.11 and package MD5s.
Catalog PR127 OPEN/MERGEABLE: https://github.com/OpenSageTV/sagetv-plugin-repo/pull/127
Plugin-manager availability awaits upstream merge/aggregate generation. No
test-server installation/restart or recording interruption. Completed task is
in ledger; post-release documentation keeps tag/runtime unchanged.

Qualification detail: beta0.1.5 has paired MIM0.4.11 Linux/Windows payloads. Stock-JAR
Java8/JDK11 and all affected STVi/recovery/session/caption/launcher contracts
pass. Initial2s loopback HTTP timeout during concurrent builds is not a proven
runtime defect; complete repeat passes unchanged. Existing device/stock/GPU
evidence is retained by row, not relabeled a new full matrix. New Windows
wrapper physical execution and CPU175500ms caption stress remain explicit
limits. Verify clean source/CI, immutable assets/hashes and all manifest MD5s
before the upstream catalog PR; no server restart or stock file change.

Stock175 restart permission renewed2026-10-08 23:52:59 UTC for four hours,
through2026-10-09 03:52:59 UTC (10:52:59 p.m. Central), unless revoked sooner. Check time
and revocation before every restart; plugins only, no stock Core/files changes.
Historical2 p.m. expiry notes below are superseded by this explicit renewal.

## Current state: MIM-DIRECT-005 qualified, publication separate

MIM-DIRECT-005 closes in bounded single-segment/non-DVD scope after Android
DEVICE-002/TABLET-MIM-001/GSY-CAP-001 qualification. Current candidates on175/232:
FFplugin efe2bb7b, CoreMCP6fff42f0, Linux MIM6e80a2d9; current tablet APKc62911ae.
Stock175 Core/root FFmpeg and232 Core/root FFmpeg/live INI unchanged.
Both GSY175 real Direct-only recovery61.328/64.402s,232 owned2s captions/
seek/pause86.354/77.837s and175 unavailable-service ordinary Fixed69.333/68.573s
pass. Media3/legacy, playing/paused public boundary, latest nonzero bookmark/
real canceled Watch409, actual fresh H.264 before final Seek and absent/false/
untyped MIM feature guards pass. No normal runtime MCP requirement or atomic
Watch guarantee. Latest compact proof is Android
artifacts/results/DEVICE-002/owned-watch-recovery.json.

232 actual fresh VAAPI job confirms hardware decode+encode; no measured GPU
load.175 CPU500ms caption stress picture remains malformed, exact cause unproven;
2s controls readable on both servers. Final original175 caption listenerfalse,
15 prefs/group and power restored; both activeJobs/contexts empty. Generated
2s shared file and232 temporary import retired, case disabled; completed raw
and staging are recoverable below rootdeleteme. No new canonical Windows
runtime package, release or publication claimed. Existing paired release gate
still applies before approval-based publication.

### Superseded revision300 deployment notes

Revision300 integration is now deployed on stock175: FFmpeg JAR efe2bb7b,
Core MCP6fff42f0, plugin-owned static MIM6e80a2d9, FFmpegceaf236a and
probeb9b6bed1. Execution/ABI, public health and unchanged stock Core/root
FFmpeg hashes pass. Initial old-runtime private-marker failure is corrected;
explicit ownedDirectStreams feature guard passes absent/false/untyped/foreign
capability tests plus Direct service/HTTP/recovery regressions. Typed public
plugin caption-listener control passes false/true/false; original false is
currently borrowed true for Android tests and must restore on completion.

Tablet APKd9e9e500 is installed with15 prefs restored. Normal integrated run
FAIL74.794s reports DEBUG_CONTROL broadcast ANR during startup seek, not a
qualified owned support PASS; sole leftover gate producer was retired by its
exact private token without a global process kill. Forced recovery qualification
is next, then normal defect investigation and232 GPU. No runtime MCP dependency,
stock Core patch, publication or unrelated completed matrix rerun.

### Superseded revision299 local-only checkpoint

Current2026-10-08 revision299: staged coordinator and injectable recovery HTTP
candidate implemented/tested locally against stockAPI/Java8. JDK8/11/17 gates
cover exact source/owner/intent/expiry/cancel/replay, canceled claims, source
change at Pause, ready-only Pause and closed-listener late work. Existing
Direct HTTP regression passes. Candidate routes are absent from the existing
production4-argument HTTP constructor and are not advertised/deployed.
DirectWatchRecoveryService retains typed sources server-local; no normal MCP
dependency. Never claim Watch acceptance as actual playback or use its async
task marker/private Catbert state as readiness.

Stock175/tablet644596ae public fresh Watch/42s Seek proof passes91.843s playing
and98.834s paused: real Exynos H.264 A/V, reviewed source labels43.710s,
42.042s paused and46.947s resumed;15prefs/power restored. Public source time
includes transcode offset; Android backend epoch resets at Fixed Push FLUSH.
Clock-oracle failures are qualified in the compact Android results report,
not claimed as production defects. Core MCP only controls this proof.
Next: actual plugin wiring/Android latest-intent fresh-session integration,
then forced creation/replacement failure, captions/controls/zero-orphan gates
on175 and GPU232. Safe existing client guard remains; full support is open.
No server install/restart/Core/runtime change yet. Active system staging is
/tmp/mim-watch-intent.ivvJj5; don't overwrite active dist merely to run tests.

### Earlier prerequisite evidence (superseded next-action wording)

Initial-failure captureIntent is also implemented/tested locally: exact UI
current MediaFile must equal the library-resolved source ID; single segment,
non-DVD, requested playing/relative target, safe absolute metadata conversion
and explicitIntent flag. No decoder state/clock API called. Zero, mismatch,
source race, multi-segment/DVD, negative/overflow guards pass JDK8/11/17 stock
API compilation. This is not an observed playback snapshot or enabled replay.
Next: coordinator/latest-intent-after-claim, fresh-connection restore and
physical gates, then negotiated Android integration. Safe Fixed remains.

Snapshot/ticket custody compiles against stock API/Java8; tests pass on
JDK8/11/17. Tickets are bounded4/120s/one-use/exact context-media-intent and
guard cancellation/supersession/expiry/clock regression. All plugin sources
compile in isolated staging; active/deployed JAR untouched. Next coordinator
must revalidate cancellation/latest intent after claim, reject a changed/new
user Watch, and avoid decoder-owned state/time reads synchronously during
OPENURL/SEEK/replacement. Stock getters cross the media socket; initial-failure
capture needs metadata/explicit intent instead. No HTTP endpoint, recovery or
input-capability advertisement enabled yet.

Owned temporary compile tree /tmp/mim-watch-snapshot.BtndPa is now removed
after59 .class-only/no-symlink/exact-target checks and successful tests;
source/tests and active/deployed JARs remain intact. Recreate in system mktemp
staging when further affected validation is needed, not beside project roots.

Read-only DirectWatchSnapshot sub-stage compiles against stock Sage.jar
d76ded98 at Java8 bytecode level and passes deterministic tests on JDK8/11/17.
Exact unique context, typed media identity, separate absolute/raw clocks,
loading/DVD/error rejection and before/after source guards are covered.
It is not wired to negotiation/HTTP; no Watch/Seek/Pause or new producer is
performed. Recovery-ticket cancellation/expiry/latest-intent, real restore and
physical fallback remain. Core MCP175 test bridge is available read-only;
no server binary/configuration/restart or new support claim. Prototype test
classes were built in owned system temporary staging, not the active JAR.

Android IJK best-effort disposition and affected fixes are qualified; its
DEVICE-002 remains open for owned Transcode on the MPEG-2-less tablet.
Prove optional stock-public-API watch recovery before new input-capability
negotiation. Current ordinary Fixed guard remains; rejected capability and
fresh-session experiments stay withdrawn. No runtime change/deployment or
new support claim yet. MiniPlayer793-807 rejects original Pull when advertised
native codecs cannot play it. GetMediaTime is non-DVD airing/wall-clock based;
GetRawMediaTime is current-file-relative. Seek routes to queued timeJump.
Exact client/media identity, coordinate, cancellation, expiry, latest intent
and one-shot restore require tests before HTTP exposure. Core MCP already
offers both clocks for testing and must not become a runtime dependency.
Stock175 changes are plugins only. Its user-granted restart window expired
2026-10-08 at19:00 UTC (2 p.m. Central); no restart used. Ask before another
175 restart;232 restarts remain authorized. Continue local contract work.

## Current: verified Direct-segment cleanup; publication not authorized (2026-10-08)

MIM-DIRECT-004 supports Android DEVICE-003/MINIMX-MIM-001. Physical232 Copy
seek fails in both Exo families. Current-session segment9 gets404 media_not_ready;
read-only open-file witness sees it become `(deleted)` while still being
written, followed by a playlist reference to its absent pathname.15s age-only
unlisted cleanup is the cause. Candidate now removes only aged files BELOW
the first published segment, never referenced/newer/unpublished writers, and
skips an empty/transient playlist. No codec, timing, HTTP, MIM-native or Core
change. Portable boundary avoids Linux-only /proc checks in production.
Stock-Sage.jar build and plugin/session/HTTP/caption/launcher tests pass.
Minimal Direct-service overlay deployed on232: only Session and outer service
class bytes differ. JAR SHAe62bee7731bbd0202fe3ceb2dafb12a84134db06a5b5331d100b0035eb949cbd;
originald2fd13c0 remains backup-direct-cleanup-20261008, non-jar suffix.
User confirms idle and standing232 restart authorization; restarted only its
named test container, running expectedIP232/healthy CoreMCP/caption API ready/
Directavailable/zero sessions before test. Sage.jar dc6891c8, stockffmpeg bdf6aabf
and live INI4a5f3e78 hashes unchanged. No175 files/service touched. Original
MIM-DIRECT-004 CLOSED: original long Copy Media3224.062s/legacy247.007s PASS,
same budgets/20s Off-On14 cues, actual seek/pause/strict ownership,32 prefs/
server CC/power restored. Provider18 listed/no missing/segment9 exists.
Clean2s CEA owned Transcode200.781s PASS with readable CC1 initial/post-seek,
Off clear, fresh VAAPI decode+encode, and zero caption/Direct/process orphans.
CC2 blank expected: fixture has one608 channel/708 service1, not two languages.
Android DEVICE-003 optional DVD Copy/Transcode/hybrid and stock fallback gates
are complete with their documented limits. No new Windows
physical claim: portable unit retention boundaries pass against stock API.
User explicitly authorizes necessary plugin fixes/tests/updates as a standing
rule; no repeat repository-boundary approval. Stock175 installation changes
are PLUGINS ONLY, never Core/server files. No publication authorized here.

## MIM-FIXED-003 legacy compatibility closure (2026-10-05)

MIM-FIXED-003 is complete. The last physical legacy row passed on replacement
HD200 `001d6a4bfafe` against unmodified stock `.175`. The extender retained its
normal non-Direct path through generated MPEG-2/AC-3/CEA, H.264 transitions,
authored-DVD navigation/audio/subpicture controls, STOP/Home repaint, and a
growing 5.1-to-7.1 channel transition. Stable UK H.264/AC-3 playback also
passed; Teletext/DVB absence was reproduced as the stock server's old FFmpeg
boundary. Automatic Power Off 1.0.7 caused the two observed extender
shutdowns and was removed by the user. Combined with the already completed
Android cross-player, plugin-state/failure, Linux/Windows Direct, caption,
seek, restart, and process-cleanup evidence, this closes the compatibility
matrix without changing stock `Sage.jar`. Evidence is indexed in the workspace
at `artifacts/mimfix003-hd200/RESULTS.md`.

## Stock-Windows lifecycle closure (2026-10-05)

The remaining current-plugin lifecycle rows passed on stock Windows `.185`
with non-Pro Fire TV `.25`. Because `SageTV64` runs as `LocalSystem`, the
fixture share was mapped persistently in that service-account context; the
mapped fixture remained readable after a real service restart.

Strict Direct Transcode and Direct Copy sessions were both owned by the plugin
and consumed through Android's MIM Direct HTTP data source. Transcode produced
hardware-decoded H.264 plus AC-3; Copy preserved hardware-decoded MPEG-2 plus
AC-3. Deterministic seek, FF/REW recovery, pause/play, repeated start,
Stop/exact rewatch, crash checks, and settings restoration passed. While an
active Transcode session existed, `SageTV64` was restarted. The old session was
removed, the API returned `ready`, and a fresh strict Direct Transcode run
again reached sustained A/V and stopped cleanly. Final checks reported zero
caption/Direct sessions and no `SageTVTranscoder`, MIM, or FFmpeg process.

All 110 Android settings and the prior sleep policy were restored. Stock
`Sage.jar` was unchanged. Prior Windows QSV/software fallback,
CEA/Teletext/DVB, and caption-after-seek evidence remains valid and was not
repeated. The final legacy row subsequently closed above. No publication
occurred.

## CEA caption tap correction and physical A/B (2026-10-03)

Equal-duration 90-second generated MPEG-2/AC-3/CEA files with 0.5-second and
2-second cue spacing were compared on stock `.175` Pull, Vibe `.232` Direct,
and stock Windows `.185` Direct, all using non-Pro Fire TV `.25`. Event-225
continued after FF; the 2-second fixture now visibly renders correctly
spelled 30/32/34-second rows at video ~35 seconds on both Direct servers.
The fast fixture can be blank in an isolated still at a caption transition,
but other post-seek stills show correct text on all three paths. Treat it as
a stress fixture, not the sole visual-quality oracle.

Before the `.232` correction, the authored elementary stream and static
remux contained all cues, while the Linux MIM Direct loopback tap had missing
CEA character/control pairs. The host default UDP receive queue was ~208 KiB.
The optional side-channel socket now requests a bounded 4 MiB queue before
binding; the local Java socket test confirmed 4,194,304 bytes, and the `.232`
raw tap became complete with visually clean slow-cue rows. This is strong
before/after evidence for UDP receive overflow, though kernel drop counters
were not captured. `Session.read` also stops at a future decode-order PTS
instead of advancing the cursor past it; the deterministic nonmonotonic-PTS
test covers that loss case. `dev.cmd test` passes, including the side-channel,
Direct session, HTTP, and launcher tests.

Only the two changed caption classes were overlaid on the known-working
`.232` FFmpeg plugin JAR; SHA-256
`d2fd13c0e26571320702055a96807a5be8e7295b994a60a304dc73c6a6bdc834`.
The original JAR remains recoverable as a non-`.jar` backup; this overlay is
test-only and **not** the published artifact. Stock Windows `.185` retained
its JAR hash `1898cc772378cc894aa825fb46dce3fd4a9f96af56f7bc37b36e0548f3e7dfc9`.
No Sage.jar was changed. The three servers' generated A/B imports/files were
removed and rescanned. `.232`'s separate Core MCP control plugin was updated
to 0.1.4 solely to remove its temporary import through the stock SageTV API.
The parent MIM-FIXED-003 legacy/lifecycle matrix remains open; no commit or
publication occurred.

## Windows owned seek/pause follow-up (2026-10-03)

On stock Core Windows `.185` / non-Pro `.25`, the existing FFmpeg plugin JAR
retained MIM Direct Transcode ownership through FF/REW and pause/play with a
deterministic zero start. STV-authoritative FF/REW event-225 recovery took
3.282/3.535 seconds. A post-seek screenshot visibly contains malformed
roll-up PTS caption rows; correct caption rendering is not yet accepted on
that generated fixture. Forward-slash `C:/...` exact-path Watch works through
the Windows-to-WSL test wrapper; the backslash variant did not. The server
import and generated file were removed and rescanned. Stock `Sage.jar` and
installed plugin JAR hashes remain unchanged. The generated local copy was
moved to workspace cleanup quarantine after direct deletion was blocked.

## Windows visual caption control (2026-10-03)

The earlier blank-STV observation was specific to the canonical generated
fixture's 0.5-second caption cadence, or to another property of that fixture;
it is not proof that Fixed/MIM Direct cannot display CEA captions. A separate
90-second fixture from the same generator with `--caption-interval 2.0`
visibly passed STV CC1/Off/CC1 on stock-Core Windows `.185` / non-Pro `.25`
using Media3 Fixed/MIM Direct Transcode, deinterlacing Off, an active caption
side channel, and standard event-225 callbacks. The first CC1 capture showed
three timestamped caption rows and the final CC1 capture showed two; Off was
visually clear. A real PBS broadcast also visibly passed stock `.175`/Pull
CC1 on the same client. The cause is a fixture-cadence inference until a
same-duration A/B, so retain the broader MIM-FIXED-003 matrix as open.
The local and Windows temporary fixture copies and import were removed after
hash/size verification and stock-library rescan. Installed FFmpeg JAR hash
`1898cc772378cc894aa825fb46dce3fd4a9f96af56f7bc37b36e0548f3e7dfc9`
and stock `Sage.jar` were not changed.

## Windows Direct caption diagnostic checkpoint (2026-10-03)

On stock-Core Windows `.185` with non-Pro Fire TV `.25`, the existing installed
plugin JAR (`1898cc772378cc894aa825fb46dce3fd4a9f96af56f7bc37b36e0548f3e7dfc9`)
started an owned MIM Direct Transcode session with advancing A/V. The Android
caption side channel attached and was active, but the generated CEA-608/708
fixture produced no non-empty rendered cue. One FF/REW run failed and a repeat
passed, so seek stability is also not closed.

The local source now adds read-only aggregate `sourceDatagrams`,
`retainedRecords`, and `latestPtsMs` fields to the caption capability response;
focused Java tests and a local package build pass. A full diagnostic plugin
JAR (`06c1ef873b87e9ff4f0126db53cb3a8a50eeda39cc5e2460df733cfecece3801`)
was temporarily installed on `.185`, but the next Android attempt fell back
before Direct ownership. That result does not prove which of the diagnostic
build's differences caused startup failure. The original known-working JAR
was restored, and a final strict Direct-owned A/V smoke passed. The diagnostic
copy remains recoverable under a non-`.jar` suffix, not loaded. Isolate the
binary/version difference before another deployment. A read-only ZIP-entry
comparison found 21 differing entries between the installed JAR and the
locally rebuilt JAR, including Direct HTTP/session classes as well as caption
classes; the replacement therefore was not a caption-metrics-only experiment.
The downloaded comparison copy was removed after the hash-verified audit.
MIM-FIXED-003 remains
open; the read-only metrics are not a caption fix and are not published.

## 0.1.4 release preparation (2026-09-29)

Version 0.1.4 packages the active/growing Direct-session correction documented
below and remains paired with MIM 0.4.10. The release reruns the affected Java,
HTTP/session, stock-Sage API, deterministic package, manifest, and launcher
gates; unrelated completed physical matrices remain retained evidence.

## Growing Direct-session checkpoint (2026-09-29)

Direct Transcode now treats SageTV's active/timeshifted bit as an input hint,
not an unquestioned fact. MIM receives `-activefile` for a real growing source;
if that advisory bit describes a just-closed recording and MIM exits cleanly
without media, the plugin retries once without active-file behavior. A session
is exposed only after its playlist names a nonempty segment and FFprobe proves
the promised H.264 video. MPEG-TS FFprobe output may repeat the selected video
under both its program and global stream table, so any exact nonzero dimension
record is accepted.

For seek requests beyond the currently available recording, the plugin probes
the present source duration, retains a four-second playable preroll, and returns
both `requestedStartMs` and the effective `startMs`. This prevents an impossible
requested offset from becoming Android's SageTV timeline anchor.

Focused plugin tests and deterministic packaging pass. The deployed `.232` JAR
SHA-256 is `abb4b81e298ad0556c4bea233e5bda9c1a726620cb7f924927d9c3d574b4d0f3`.
On non-Pro `.25`, Direct Transcode passed hardware A/V startup, a 24-hour
live-edge clamp, server-owned REW/FF recovery, two channel changes with retained
ownership, clean zero-session teardown, and restoration of all 103 settings.
Per release policy, unrelated plugin/device gates were not rerun.

## 0.1.3 public prerelease (2026-09-29)

Version 0.1.3 is paired with MIM 0.4.10. The affected release gate passed
stock Sage.jar and STVi contracts, caption side-channel and Direct HTTP/session
tests, optional DVD Copy/Transcode provider tests, Linux and Windows launcher
builds, deterministic archives, rendered manifests, and checksums. Package
SHA-256 values are:

- JAR: `04cf63ac241a240e3d3cfda59024c09f4b687d4ba2731be1a54bd8ec2da6dea7`
- STVi: `0476cc8555a5d43d9af9880ed631f357289317455d04700dfd7dc08788439158`
- Linux system: `492724f0d22e0affe9895b32386988a3ab9269c993ccb8240cbd4589a2ffb8c6`
- Windows x64 system: `3cc6091d5260dde2dc177a8ddc2790fc76812b1060528728b2b9ee4edadab68c`

Per the workspace release policy, only gates affected by this plugin/runtime
change were rerun. The broader deferred physical matrix remains visible in
`TASKS.md`.

The public v0.1.3 prerelease contains the four packages above. Downloaded
assets match their local hashes, the current GitHub repository workflow passes,
and the verified SageTV catalog update is submitted in pull request 126.

## Direct deinterlace/full-hardware checkpoint (2026-09-28)

The current plugin/MIM contract accepts `auto`, `on`, and `off` for each Direct
Transcode session. Linux `.232` reports `full_gpu` with VAAPI for all three.
Stock Windows `.185` reports `full_gpu` with QSV when deinterlacing is Off;
Auto/On correctly retain the mixed fallback because Haswell QSV VPP rejects
the interlaced surface contract. Non-Pro `.25` passed startup, hardware Android
decode, seek, pause/resume, crash checks, and synchronized event-225 CEA with
Off on both platforms. Linux CC1/CC2/Off visual cycling also proved one SageTV
renderer after the Android ownership correction.

The rebuilt plugin passed `dev.cmd all`; packaged JAR SHA-256 is
`52db1548af64f1cac50459278059526b54088582d88e804961e3ecff318cc2b8`.
The rebuilt Linux MIM deployed to `.232` is
`79640cb17e6fd25a81920b73721cd417c8761ef50933a525a004c167481943ee`.
The server ended with zero caption/Direct sessions and no MIM/FFmpeg process.
Windows AC standby was restored to ten minutes and the two verified temporary
deinterlace deployment files were removed. MIM-FIXED-003 remains open for the
remaining DVD, growing/transition, legacy-client, and failure-fallback rows.

## Caption side channel and Direct transport checkpoint (2026-09-28)

MIM-FIXED-001 and MIM-FIXED-002 are complete. The Standard plugin provides a
tokenless, LAN-scoped capability/session API with opaque bounded handles,
source authorization through SageTV, explicit Direct Copy and Direct
Transcode policies, status/restart/media/teardown operations, and no stock
`Sage.jar` or stock `ffmpeg` replacement.

The Direct service uses FFmpeg's segment muxer with MPEG-TS segments and an
M3U8 list. Unlike the HLS muxer, it does not force DVB or Teletext subtitle
streams through WebVTT, so video, audio, CEA, Teletext, DVB bitmap, language,
and timing metadata survive. The live playlist is bounded and a monitor
removes segments that are no longer listed after the retention interval.

The corrected JAR is deployed on `.232` with SHA-256
`35352767f1954c49782d23646f1f38da907c8ec4adab9709ed05e16e7eb473f9`.
Non-Pro `.25` passed Copy, full-GPU Transcode, CEA, Teletext, DVB, pause,
restart/reconnect, and teardown through the Android client. Stock `.175`
without the plugin reported the optional path unavailable and continued on
ordinary stock Fixed/Push without a crash. MIM-FIXED-003 remains open for the
broader stock-Windows, plugin-version/failure, legacy-client, and cross-player
matrix.

The final `dev.cmd all` gate passed stock-STV contracts, stock-`Sage.jar`
source contracts, Java/plugin/caption/Direct HTTP and session tests, Linux and
Windows launcher builds, and deterministic plugin archives/manifests. Its
packaged release-candidate JAR SHA-256 is
`465a992bf34a6abe0befba289980dcd9930ff54dd0f82f44f7bc3babaeae80b8`;
the physically tested deployed `.232` JAR remains the separately recorded
build above because this final gate did not redeploy or change the server.

## LAN-scoped caption and MIM Direct API (2026-09-27)

The caption/MIM Direct HTTP interface no longer has a bearer-token setting or
authentication header. It is intended only for a trusted LAN. Direct starts
remain limited by SageTV library/source authorization, and short-lived opaque
reservation/session identifiers still scope caption, status, restart, media,
and teardown operations. The regenerated STVi exposes only enable, bind
address, and port controls.

All plugin Java, STVi, launcher, caption, and MIM Direct tests pass. The
tokenless JAR SHA-256 is
`6865b7c503a496a209d938d61cec7f683d787a139c9ed9b64922e199c8cd961a`.
It is deployed on `.232`; unauthenticated capability, caption reservation, and
teardown calls passed with the service reporting `ready` and MIM Direct
available.

## Windows stock-server acceptance (2026-09-26)

The current development plugin was commissioned on the stock Windows SageTV
server at `.185` and physically validated with non-Pro Fire TV `.25`. The
stock `Sage.jar` remained unchanged at SHA-256
`d76ded981b9bc51e25b9cec821b6abeb771b46c2996dc45e453349b5e703fcb0`.
Commissioned component hashes are:

- Standard-plugin JAR: `5edb191e7bb5e2812bcb2e054e84e69b58cc7dc661ed765f71c8db1d2d4209c7`
- categorized STVi: `671c0b4d33b880c946477e54169b16671a2d4ea1bb85ffa6dfb47184de9e4679`
- root Windows launcher: `c585ab11d3da30364de9e5da7e6f4de2654ba6db9d464c8d540b807bdd3a095e`
- Windows MIM: `b188e33cb9a85c831bb74dcdac3569209afbad31ec220b877cd454f0008e15e1`
- plugin FFmpeg runtime: `9f2b8005e96226c0ce36e41b5a53bdb8f4050a3c45dfef23812cfae4f9101d46`
- restored runtime INI: `c951637c96fa8651afcf01a3746525c606a571c6c3eba237f14a86845256ea54`

The exported synthetic hardware report is
`plugins/SageTVFFmpegPlugin/reports/OpenSageTV-Vibe-Hardware-Test-20260926-163603.json`
(SHA-256 `fbdd7a91c4f54359e845d647c36729e4579bb7b464946a48d50baf8b2bd65284`).
Hardware Fixed playback used QSV; an explicit temporary `backend=software`
gate selected `libx264`, passed real MPEG-TS/AAC playback, FF/REW, and
pause/resume, then restored the INI byte-for-byte. STOP left zero launcher,
MIM, or FFmpeg processes and Android reported no crash signature.

Physical evidence under the Android project's `artifacts/firetv` includes:

- `windows185-fixed-full-matrix-20260926.log`
- `windows185-fixed-software-fallback-20260926.log`
- `windows185-fixed-cea-stv-legacy-20260926.log`
- `windows185-fixed-teletext-local-20260926.log`
- `windows185-fixed-dvb-bitmap-20260926.log`
- `windows185-stock-native-authored-dvd-20260926-retry.json`
- `windows185-stock-native-aladdin-boundary-20260926.json`
- `windows185-stock-native-aladdin-8m-20260926-retry.json`

The authored disc passed native startup/menu/title, pause/play, FF/REW,
chapter, audio, and subtitle selection. Real ALADDIN passed the supported
native MPEG-2/AC-3 cadence and navigation gates. Stock Windows Core accepted
the public 480,000 ms DVD `Seek(long)` request but did not land accurately in
two bounded attempts; this is a stock Core/DVD-reader limitation. Fixed file
transcoding and native disc playback are intentionally separate on stock Core,
which has no transformed-DVD provider SPI.

The startup dump shows the registered STVi as `state=Failed`, but this is a
stock diagnostic formatting defect: state 4 (`PLUGIN_STATE_PASSIVE`) falls
through to the word `Failed` in `PluginWrapper.toString()`. The real failure
API tests only state 3. Every client connection successfully imported the
commissioned STVi and ran its auto-cleanup hook with no import exception, so
the server Core was not patched for this cosmetic log output.

## Categorized stock-STV interface (unreleased)

The generated STVi now presents seven focused category editors plus an All
Settings fallback instead of one long stock plugin list. Generation remains
deterministic against the stock SageTV7 STV. On 2026-09-26 the generated STVi
passed structural and Java smoke tests and was commissioned on stock Windows
server `.185`; the non-Pro Fire TV physically rendered Playback & Transcoding
and Hardware Setup, Back returned to the category list, and direct category
transitions no longer retained the previous title. The commissioned STVi
SHA-256 is
`671c0b4d33b880c946477e54169b16671a2d4ea1bb85ffa6dfb47184de9e4679`.

The recoverable pre-deployment copy is under
`/mnt/user/appdata/sagetv-vibe-server-u26-gpu-j11/.component-backups/stvi-self-contained-20260926-105903`.

## Hardware diagnostic and export (unreleased)

Development version 0.1.3 adds explicit **Run Hardware Test** and **Export
Hardware Report** plugin actions. The test calls MIM's bounded synthetic
`--mim-hardware-test`; it does not read recordings or edit the live INI. The
exporter writes credential-free timestamped JSON plus
`plugins/SageTVFFmpegPlugin/reports/OpenSageTV-Vibe-Hardware-Test-latest.json`
and exposes the timestamped server path through `hardwareTest.reportPath`.

On 2026-09-26 this development build and the matching rebuilt Linux MIM 0.4.9
runtime were installed on the isolated `.232` server. SageTV logged
`started version=0.1.3-dev`; the container remained healthy and MIM had no
active job after the test. Exact commissioned SHA-256 values are:

- plugin JAR: `5edb191e7bb5e2812bcb2e054e84e69b58cc7dc661ed765f71c8db1d2d4209c7`
- MIM: `b4b3ec83010f90c6a923245b8dfda94cbb1795eb33d9f15918c24f92f95a959b`
- root/canonical launcher: `4d9a5669795efb9003f270d01d439ffe9cd6c102d0b857da2eaaab1d741e9667`
- preserved stock FFmpeg: `bdf6aabffdba7411edff8d36c389d695257fcdf823d196020176e117612862f6`
- preserved live INI: `70141e19d0d68d7540f6c8eac85e11efeaac1b47e587bcad9eaef927f3aa38a3`

The synthetic hardware test passed complete decode/filter/encode/pipeline
stages for VAAPI and QSV plus the software fallback. NVENC was correctly
unavailable because this host has no NVIDIA runtime/device. The recoverable
pre-update backup is
`/mnt/user/appdata/sagetv-vibe-server-u26-gpu-j11/.component-backups/ffmpeg-plugin-20260926-152331`.

## Provider-neutral DVD transform integration (2026-09-20)

Updated SageTV Core exposes a small optional `DVDStreamTransformProvider` SPI.
This repository supplies `MimDVDStreamTransformProvider` through
`META-INF/services`, advertises `dvd_mpegts_v1`, and owns the MIM capability
probe, custom command, child process, bounded output queue, and teardown. Core
does not resolve or execute MIM/FFmpeg itself.

The provider class is separate from the Standard-plugin entry class. On stock
Core the SPI types do not exist, the service is never loaded, and established
stock-compatible plugin behavior remains available. Compile-only SPI stubs
under `tools/dvd-spi-stubs` are never packaged. Missing, unavailable, or failed
providers cause updated Core to retain or restore native DVD playback.

The complete `dev.cmd all` gate passes: stock-Sage.jar source contracts,
fake-MIM provider byte round-trip, launcher tests, Linux/Windows builds,
deterministic packages, manifests, and checksums. The development plugin JAR
SHA-256 is
`2d87c5f949290331b5249e6b70d5cd7c919162510f1dd4e7ebb9765070f7a7c5`.

## Goal

The GitHub repository under the `opensagetv-vibe` organization is named:

`opensagetv-vibe-SageTVFFmpegPlugin`

Full repository: `opensagetv-vibe/opensagetv-vibe-SageTVFFmpegPlugin`

The public SageTV plugin name is **OpenSageTV Vibe FFmpeg Plugin**. MIM remains an internal/runtime implementation detail supplied by the separate FFmpeg/MIM repository.

Use the contents of this directory as the starting tree. Do **not** merge this repository into `opensagetv-vibe-ffmpeg-mim`.

The existing FFmpeg/MIM repository stays independent and remains the owner of FFmpeg, MIM, its INI schema/defaults, runtime hardware detection, transcoding policy and native tests.

## Hard requirements

1. **Stock SageTV only.** No patched/custom `Sage.jar` may be required.
2. **Never replace stock SageTV `ffmpeg`.** SageTV updates must be free to replace their own ffmpeg without breaking this plugin.
3. Use the stock `FFMPEGTranscoder.getTranscoderPath()` behavior: SageTV prefers `SageTVTranscoder` before `ffmpeg`. The plugin owns a small bridge named `SageTVTranscoder[.exe]`.
4. The bridge delegates to the plugin-owned MIM runtime under `plugins/SageTVFFmpegPlugin/runtime`.
5. `ffmpeg.real.ini` is the single source of truth. Do not mirror all MIM configuration into Sage.properties/plugin config storage.
6. Manual INI edits must remain supported. STVi/Standard-plugin changes modify only the selected key and preserve comments, blank lines, ordering, unknown keys and future MIM settings.
7. On upgrade, replace `ffmpeg.real.ini.default` only. Never overwrite an existing live `ffmpeg.real.ini`.
8. STVi is a client of the server-side Standard plugin. It must not directly execute MIM or edit the server INI from a remote UI.

## What is implemented in this seed

- `SageTVFFmpegPlugin`: SageTV Standard plugin implementation using only the stock plugin interface.
- `IniDocument`: line-preserving INI read/update + `.bak` + atomic save.
- `MimRuntime`: server-side execution/cache for `--mim-status` and `--mim-capabilities`.
- `MiniJson`: dependency-free parser for MIM JSON.
- `LauncherRepair`: verifies and repairs the root bridge from the plugin-owned canonical copy.
- `launcher/SageTVTranscoder`: ABI-neutral POSIX bridge used by Linux packages.
- `SageTVTranscoderLauncher.cpp`: native Windows bridge source.
- API stubs used only for local compilation when a real Sage.jar is not supplied.
- Linux and Windows manifest templates.
- STVi manifest and a starter `.stvi` module.

Run `./scripts/build.sh` immediately. It must pass before further work.

## Phase 1 — create repository and CI

1. Create `opensagetv-vibe/opensagetv-vibe-SageTVFFmpegPlugin`.
2. Commit this seed unchanged first so provenance is clear.
3. Add GitHub Actions using the Vibe shared build environment where practical.
4. Release artifacts from this repo must include:
   - `SageTVFFmpegPlugin-jar-VERSION.zip`
   - `SageTVFFmpegPlugin-system-linux-VERSION.zip`
   - `SageTVFFmpegPlugin-system-windows-x64-VERSION.zip`
   - `SageTVFFmpegPlugin-STVI-VERSION.zip`
   - rendered plugin XML manifests and checksums.
5. Compile the Java plugin against an unmodified stock Sage.jar. Compile-only stubs must never be packaged.
6. Build the Windows launcher in the same/common Vibe builder if MinGW is available.

## Phase 2 — finish the STVi

The starter STVi intentionally does not guess a stock SageTV7 base-widget symbol. Open the current stock SageTV7 STV in Studio and create/export the final module.

Required screen behavior:

- Add `OpenSageTV Vibe FFmpeg Plugin` under Setup/Detailed Setup (or another stable Setup location).
- Resolve the Standard plugin from `GetInstalledPlugins()` + `GetPluginIdentifier()`.
- Read/write values with `GetPluginConfigValue()` / `SetPluginConfigValue()`.
- Show common INI settings and monitoring values described in `docs/STVI_DESIGN.md`.
- Refresh status while the screen is open; do not cause FFmpeg/MIM process execution from the UI client. Calls must route through the server Standard plugin.
- Add confirmation before `action.restoreDefaultIni`.
- Include `Reload`, `Repair launcher`, `Hardware details`, `Current/last transcode`, and raw diagnostic views.
- Validate importing/uninstalling/reimporting the STVi against stock SageTV7/SageTV9 STV without duplicate menu entries.

## Phase 3 — FFmpeg/MIM repository changes

The sibling handoff folder `ffmpeg-mim-changes/` contains the requested upstream changes. Apply those to:

`opensagetv-vibe/opensagetv-vibe-ffmpeg-mim`

Do this as a **separate PR/branch in that repository**. Do not copy FFmpeg/MIM source into the plugin repo.

Required MIM changes:

1. Expand the existing `--mim-capabilities` JSON. It currently only reports protocol/compatibility flags. It must become the authoritative hardware capability response for the STVi.
2. Preserve the existing keys for compatibility.
3. Report at minimum:
   - `mimVersion`
   - `platform`
   - `ffmpegVersion`
   - `selectedBackend`
   - per backend (`vaapi`, `qsv`, `nvenc`, `amf`, `d3d12va`, `software`): compiled encoder, device/detection state where available, preflight result where available, and `usable`.
4. Reuse existing MIM code (`load_capabilities`, vendor detection, hardware preflight, backend selection) rather than implementing a second detector.
5. Continue honoring `SAGETV_FFMPEG_MIM_INI` so the plugin queries the live user INI.
6. Add native tests for the JSON schema and software fallback.
7. Add plugin-runtime release packages:
   - `OpenSageTVVibeMIMRuntimeLinux-VERSION.zip`
   - `OpenSageTVVibeMIMRuntimeWindowsx64-VERSION.zip`

Runtime ZIP layout must be relative to SageTV home and contain **only plugin-owned files**:

```text
plugins/SageTVFFmpegPlugin/runtime/
  ffmpeg_MIM[.exe]
  ffmpeg.real[.exe]
  ffprobe[.exe]
  ffmpeg.real.ini.default
  THIRD_PARTY_NOTICES.md (optional/recommended)
```

For Windows, rename/copy the MIM wrapper artifact from its current `SageTVTranscoder.exe` build name to `ffmpeg_MIM.exe` in this runtime package. The root `SageTVTranscoder.exe` belongs to the plugin repo and is only the bridge.

The runtime package must **not** contain `ffmpeg.real.ini`; the Standard plugin creates that live file from `.default` only when it does not already exist.

## Phase 4 — wire plugin manifests to the MIM release

The plugin repo manifest must reference the MIM runtime asset directly from the separate FFmpeg/MIM GitHub release. Do not vendor/copy the MIM binaries into this Git repository.

The release pipeline should receive/pin:

- `PLUGIN_VERSION`
- `MIM_VERSION`
- MIM runtime URL/MD5 (or generate XML with the release URL + checksum)

A plugin release and MIM release do not need the same version number.

## Phase 5 — update/repair behavior

At startup the Standard plugin must:

1. Leave stock `ffmpeg` untouched.
2. Ensure a live INI exists; copy `.default` only if the live file is absent.
3. Check the canonical plugin bridge exists.
4. Check the root `SageTVTranscoder[.exe]` bridge exists and has the same SHA-256.
5. Repair the root bridge if missing/different.
6. Query capabilities and expose health to the STVi.

Important: a SageTV update may overwrite/remove the root bridge. The canonical copy under `plugins/.../launcher` survives, and the Standard plugin repairs the root bridge on the next startup. Never repair by replacing stock ffmpeg.

Automation must wait for the Standard plugin's
`startup launcher repair: OK` log event (or poll for the expected bridge hash),
not merely for the container health check. On the commissioned `.232` server,
SageTV became healthy before delayed plugin initialization completed.

## Phase 6 — tests that must pass

Automate where possible:

1. Start with stock SageTV `ffmpeg`; save SHA-256.
2. Install plugin.
3. Confirm stock ffmpeg SHA-256 is unchanged.
4. Confirm root `SageTVTranscoder` points/delegates to plugin MIM.
5. Confirm plugin-created live INI equals default on first install.
6. Add comments/custom/unknown keys manually to the INI, change one setting through plugin API, and verify all unrelated lines are byte/line-preserved except intended edit and backup creation.
7. Replace stock ffmpeg to simulate a SageTV update; verify MIM still works.
8. Remove/corrupt root launcher; restart Standard plugin; verify repair from canonical copy.
9. Upgrade MIM default INI; verify live INI is not overwritten.
10. `--mim-capabilities` and `--mim-status` values appear through plugin virtual config keys.
11. Uninstall plugin; verify stock SageTV still has its original ffmpeg path and can fall back normally.
12. Run existing FFmpeg/MIM non-Android suite after the capabilities/package change.

## Merge order

Use this order to avoid publishing a plugin that references missing runtime assets:

1. **FFmpeg/MIM PR first**: capabilities expansion + runtime package build + tests.
2. Build/test FFmpeg/MIM release candidate and obtain exact runtime asset names/checksums.
3. **Plugin repo PR**: finish STVi, CI, Windows system package and manifest rendering.
4. Point plugin manifests at the exact MIM release/runtime checksums.
5. Test via `SageTVPluginsDev.d` on an isolated stock SageTV server.
6. Publish MIM release.
7. Publish plugin release.
8. Only after isolated + physical playback commissioning, submit the rendered plugin XML entries to `OpenSageTV/sagetv-plugin-repo`.

## Do not do these things

- Do not patch Sage.jar.
- Do not create a plugin-specific Sage.jar.
- Do not make MediaFormatParserPlugin a dependency.
- Do not replace `/opt/sagetv/server/ffmpeg` or Windows stock ffmpeg.
- Do not store all MIM settings in Sage.properties.
- Do not overwrite `ffmpeg.real.ini` during a MIM/plugin upgrade.
- Do not move FFmpeg/MIM source into this repo.
- Do not claim QSV/VAAPI/NVENC works based only on an encoder name; use MIM's real device/preflight logic.

## Current upstream facts used by this design

- Stock SageTV checks `SageTVTranscoder` first and falls back to `ffmpeg` in `FFMPEGTranscoder.getTranscoderPath()`.
- Stock SageTV supports Standard plugins, STVI plugins, and plugin config API calls.
- Current MIM already has `--mim-status`, an existing minimal `--mim-capabilities`, capability caching, Linux vendor detection and hardware encode preflight.

Continue from this handoff; do not restart architecture discovery unless upstream behavior has changed.

## Commissioned state - 2026-09-20

The implementation phases above are complete and version 0.1.2 is published
as a GitHub prerelease. The repository includes the finished Standard plugin, stock-STV
STVi, ABI-neutral Linux/native Windows launchers, deterministic release packaging, rendered
manifests, checksums, CI, and the common Vibe update/handoff interface.

Verified results:

- The complete `dev.cmd all` suite passes against an unmodified stock
  `Sage.jar`; compile-only API stubs never enter the plugin JAR.
- Linux and Windows packages are deterministic. Current SHA-256 values are
  recorded in `output/packages/SHA256SUMS` after each build.
- `.232` passed clean install, upgrade, customized-INI preservation, STVI
  import/reload/uninstall/reimport without duplicate controls, root-launcher
  deletion and startup repair, no-GPU software fallback, uninstall/restart,
  stock fallback, and clean reinstall.
- The final post-playback repair repeat also passed. The container reached its
  health gate before plugin initialization, then logged
  `startup launcher repair: OK`; the restored executable was mode `755` and
  byte-identical to the canonical bridge.
- The stock server `ffmpeg` remained byte-identical with SHA-256
  `bdf6aabffdba7411edff8d36c389d695257fcdf823d196020176e117612862f6`.
- The installed canonical/root bridge SHA-256 was
  `cde13e4ef390fc090b81fbfb2e00bc6454c972282de3096ef559d14c1a468af0`.
- Non-Pro Fire TV `.25` passed Media3 hardware playback through Fixed/MIM for
  the generated 1080i MPEG-2/AC-3 fixture, including FF/REW, large jumps,
  pause/resume, repeated start, stop/restart, and crash gates.
- Live Fixed/MIM passed channel `2.1`, a change to `5.1`, and a change back to
  `2.1`. MIM 0.4.9 reported `backend=vaapi`, `encoder=h264_vaapi`, hardware
  encode enabled, stopped state, and no active jobs after each session.
- HDMI evidence is retained in the Android repository at
  `artifacts/firetv/ffmpeg-plugin-fixed-hdmi-20260920.mp4`. FFprobe reports
  25.0 seconds, 1920x1080 H.264 video, and 48 kHz stereo AAC audio. FFmpeg
  reported no qualifying freeze, black interval, or silence.
- The build environment's eleven-repository workflow contract and isolated
  handoff apply/test/validate/build/install self-test pass with this component
  ordered after `opensagetv-vibe-ffmpeg-mim`.
- Stock server `.175` passed a native PluginAPI install and restart-persistence
  gate with plugin `0.1.1` enabled, `devmode=false`, and no plugin failure.
  Its Ubuntu 20.04-era container uses glibc 2.31, which exposed and verified
  the need for the ABI-neutral Linux launcher. The launcher reached MIM 0.4.9,
  reported healthy software fallback, and completed a generated 1080i
  MPEG-2/AC-3 to H.264/AAC MPEG-TS smoke transcode. The output probed as
  3.029 seconds with both audio and video before its verified cleanup.
- On `.175`, stock `Sage.jar` remained SHA-256
  `d76ded981b9bc51e25b9cec821b6abeb771b46c2996dc45e453349b5e703fcb0`
  and stock `ffmpeg` remained SHA-256
  `ff4289cd6aeb9808dc5928e16cac8880c0f5493f88adc8df1f6bc7dc0b097448`.
  The installed root and canonical POSIX launchers are byte-identical at
  SHA-256 `4d9a5669795efb9003f270d01d439ffe9cd6c102d0b857da2eaaab1d741e9667`.

Two Android diagnostic assertions remain separate from this plugin: live-edge
recovery worked without emitting the expected clamp marker, and live rewind
moved the timeline back about 41 seconds with healthy A/V but did not increment
the newer `serverSeekSequence` counter. Neither caused playback or transcoder
failure.

### Detailed Setup-style STVi repair - 2026-09-26

The custom bare category grid was replaced after physical non-Pro Fire TV
testing showed that its labels rendered but did not expose a usable remote
selection path. `scripts/build_stvi.py` now derives each category row and its
focused artwork from stock SageTV7 Detailed Setup, uses an explicit two-pane
layout that does not depend on imported Theme inheritance, and routes Select
through an action to the stock-derived configuration editor. Editors use five
rows per page, explicit foreground/focus styling, and an opaque content pane.
`scripts/test_stvi.py` rejects a return to the bare grid and requires every
category to have a focus widget and activation target. Choice and Multichoice
dialogs now have explicit layout, text, background, and focus rendering rather
than relying on external stock theme/panel references. On `.185` with non-Pro
Fire TV `.25`, category Select opened Playback & Transcoding and Hardware
Setup; the first Boolean control toggled through the stock Plugin API and was
restored to its original `true` value. Audio Mode rendered `copy`, `ac3`, and
`inherit`, remote focus moved between choices, and Back canceled without
changing the original `copy` value. Hardware Backend likewise rendered its
available choices. The heading repaint guard prevented the prior category
title from remaining under the next editor title.

On 2026-09-27 the same generated STVi was installed atomically on Vibe test
server `.232`. Its deployed SHA-256 is
`160fdd47cd205ca4ff12dbe9da98ed09c61e769b29dd4e595597b6465a8544f8`;
the already-installed JAR and Linux launcher matched the current package at
`5edb191e7bb5e2812bcb2e054e84e69b58cc7dc661ed765f71c8db1d2d4209c7`
and `4d9a5669795efb9003f270d01d439ffe9cd6c102d0b857da2eaaab1d741e9667`.
The previous STVi remains recoverable under
`.component-backups/ffmpeg-stvi-detailed-setup-20260927-1`. After one
controlled restart to enable the authenticated Core MCP LAN listener, `.232`
returned healthy, the non-Pro Fire TV `.25` reconnected, the category menu and
Audio Mode choices rendered correctly, and Back left `MIM Enabled=true` and
`Audio Mode=copy` unchanged. `.232` is now the default server in the ignored
local Android commissioning configuration.

The `.232` commissioning was then repeated after converting the category UI
to a single Detailed Setup-style screen. All seven categories render as stable
stock-derived rows in the compact left rail. Select keeps that rail visible
and redraws the matching settings in the right pane. The stable rows are
intentional: recycled table cells retained stale setup-area context on remote
MiniClients. Generation fails if a future ninth category is added until a
physical-device-tested overflow rail is supplied, rather than silently
clipping it. Native focus artwork, the stock dialog background, and private
choice pagination render correctly without stock references `6454`-`6461`.

The final 2026-09-27 non-Pro Fire TV `.25` gate selected `Hardware Setup` and
`Hardware Availability`; each changed the right pane in place, while the full
category rail remained visible. The Hardware Backend choice dialog opened in
the stock Detailed Setup style and Back closed it without changing `auto`.
The deployed STVi SHA-256 is
`2114b7bd0a7fcdf1efb590cc840f88c87a994f2ed055387e044f04865eb87b6c`.
Its immediately preceding version remains recoverable under
`.component-backups/ffmpeg-stvi-stock-selection-20260927-0625`.

The last physical comparison used stock Detailed Setup's focused value cell as
the reference. The plugin value cell now begins at the same horizontal bound,
has the same broad selection glow, and centers `True`, `auto`, `copy`, and
other values instead of focusing only their text width. The title and editor
labels no longer inherit the dark text shadow. The compact Choice dialog,
translucent dark-gray content, light-gray separators, and right-hand scrollbar
were also visible on `.25`. Back canceled the Deinterlace dialog without
changing `auto`; the observed `MIM Enabled=true` and `Audio Mode=copy` values
also remained unchanged. Generated validation aliases were removed after the
gate; only the installed canonical STVi and its recoverable component backup
remain.

Explicit publication approval was received. The public source/release is at
`opensagetv-vibe/opensagetv-vibe-SageTVFFmpegPlugin`, the required MIM 0.4.9
runtime assets are published separately, and the four beta catalog manifests
are submitted to `OpenSageTV/sagetv-plugin-repo` as pull request #124.

The final `.232`/non-Pro refinement on 2026-09-27 made focus movement update
the right pane without Select, changed the chrome to the same darker
translucent Detailed Setup palette, widened the stable left rail enough for
every category, and converted Hardware Test results and Runtime Status into
compact read-only label/value tables. Repeated row help was removed, runtime
labels were shortened, and the FFmpeg banner is normalized to its version
token for display. The complete local suite passed before deployment. The
installed JAR SHA-256 is
`c69603afc5b8346972ec93db2cfce85c30e0f99abe255c2c7231edc98cf8f1c1`;
the STVi SHA-256 is
`819fa90a60ab737415ed5caedb303edb03527fc7508fed905de49860e650ef7c`.
The prior pair remains recoverable under
`.component-backups/ffmpeg-ui-20260927-132418`.
Run, Export, and every read-only hardware pipeline result now share the single
Hardware Test category. The separate Hardware Test Results rail entry was
removed because only Run and Export are actionable.
On the final non-Pro gate, remote focus changed categories without Select,
right-arrow skipped every read-only status cell, Select did not open the
Android keypad, and Back returned to Setup. Running Hardware Test from the TV
completed successfully and displayed `2 HW passed`; the result table showed
VAAPI and QSV `pass`, QSV fallback `unsupported`, NVENC `fail` because the
container has no CUDA device/library, and AMF `unsupported`. The NVENC value is
the authoritative MIM synthetic-pipeline result rather than a UI inference.

The final two-column dashboard refinement was rebuilt and commissioned on
`.232` / non-Pro Fire TV `.25` on 2026-09-27. Hardware Test and Runtime Status
now use separate synchronized label/value text objects, both left aligned;
they no longer depend on padding glyphs or `gFontNameClock`. Runtime Status
uses its full content height and visibly includes VAAPI, QSV, QSV Fallback,
NVENC, AMF, D3D12VA, and Software without clipping or ellipses. Hardware Test
physically passed Run (`2 HW PASS`), Export, non-focusable result navigation,
and Back to Setup. The exported files include
`OpenSageTV-Vibe-Hardware-Test-20260927-202754.json` and the stable
`OpenSageTV-Vibe-Hardware-Test-latest.json`. The installed JAR SHA-256 is
`b2ef272786df93f6bafa1f955cd5a28ddba67342dadaa476c146408af02a16d1` and
the STVi SHA-256 is
`6229120c578f2f88cf8524186600315a39b1f893155846c7aa125d826ecf2c59`.
The immediately preceding pair remains recoverable under
`.component-backups/ffmpeg-ui-20260927-152043`.

### Windows catalog commissioning - 2026-09-22

Pull request #124 was merged, but the official aggregate
`SageTVPluginsV9.xml` and MD5 had not been regenerated since 2024. Stock
servers therefore could not discover the merged Windows manifests. Pull
request #125 refreshes the aggregate with the five source entries that were
missing, including both Windows FFmpeg plugin entries.

Windows server `.212` was commissioned without changing `Sage.jar` or stock
`ffmpeg.exe`: Sagex wrote a temporary `SageTVPluginsDev.xml` containing only
the Windows x64 Standard/STVi manifests, refreshed the plugin catalog, and set
the stock STV beta-version filter to show. SageTV then resolved both version
0.1.2 plugins as compatible. All referenced release assets downloaded, their
MD5 values matched, and their ZIP layouts were verified. Remove the temporary
development catalog after the official aggregate contains version 0.1.2.

### Historical optional DVD MIM integration proof

The first physical proof used a Core-owned `MiniDVDStreamTranscoder`. That
implementation has now been replaced by the provider-neutral SPI above. The
evidence remains useful for the MIM media path, but Core now has no MIM/FFmpeg
dependency and this plugin owns the complete transform implementation.
Ordinary prerecorded and live Fixed/MIM still work with stock Core; optional
transformed DVD playback needs an updated Core because stock Core has no
provider discovery hook.

Non-Pro Fire TV `.25` passed the generated authored DVD with `video/avc`,
MediaTek hardware AVC decoding, 92,659,936 bytes pushed, 1.002x measured
cadence, zero video drops, and recovered pause/play, FF, REW, chapter-up, and
STOP. The active server job reported `backend=vaapi`,
`encoder=h264_vaapi`, and `hardwareEncode=true`; no active job remained after
teardown. Android evidence is retained as
`artifacts/firetv/ffmpeg-plugin-dvd-mim-main-feature-20260920.json` and the
generated-content HDMI proof as
`artifacts/firetv/ffmpeg-plugin-dvd-mim-hdmi-20260920.mp4`.
