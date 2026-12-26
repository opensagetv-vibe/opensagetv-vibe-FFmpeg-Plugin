# OpenSageTV Vibe FFmpeg Plugin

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

Current 0.1.43 beta candidate packages MIM0.4.51 with the scoped RX5500
WSL completed-file warm start, qualified selected-device rate control and
completed-source probe reuse. Earlier development0.1.42 packages MIM40
growing-source seek correction; native RX5500
renderD129 qualification covers actual output/in-place rates, supported
Non-Pro and Chromium/WebKit paths and final stock/settings preservation.
The release42 provider now reports42 consistently with its manager package;
earlier qualified development builds reported41. See artifacts/results/FFMPEG-AMD-LINUX-001/RESULT.md for exact scope
and explicit limits. No stock SageTV/FFmpeg replacement or publication.

Development0.1.40 adds only the runtime-qualified RX5500/Mesa26.2.4 WSL VAAPI
native-rate profile, preserving explicit opt-ins, bounds and fixed/switching
fallback. Installed packet-output diagnostics and actual Non-Pro HLS/Push and
Chromium/WebKit HLS consumers verify unchanged encoder identity. Cold optional
capability discovery has a15s subprocess budget; status remains7s. Software
MPEG2 decode/filtering is not mislabeled full-GPU. See FFMPEG-AMD-WSL-002's
result for exact scope and protected stock/settings preservation.

Development0.1.39 negotiates native Windows H264 AMF in-place bitrate control
only with MIM37 and its matching capability-marked engine. It retains the
existing site/session opt-ins, bounds, cooldowns, generation ownership and
ordinary fixed/switching fallback. RX5500 native settings self-test, eight
Non-Pro rows, real slow-link recovery and Chromium/WebKit same-process output
pass FFMPEG-AMD-WIN-002. Exact scope/limits and final stock/settings restoration
are in its result. HEVC/D3D12 in-place are not advertised client paths.

Development0.1.38 selects the original stock FFmpeg before spawning when MIM
is disabled or its INI is missing/unreadable. Both Linux and Windows bridges
preserve arguments and stock bytes. A MIM process which has already started is
never automatically replayed through stock after failure. Original stock
codec/container limits still apply; this is not hardware-encoding support in
the original FFmpeg. See FFMPEG-FALLBACK-001 and the Android FIXED-AAC-001 alias
correction for actual qualification.

Development0.1.37 exposes the existing INI option as **Owned Stream GPU Decode**
under Hardware Setup. Its existing true default is preserved. Explicit Off
allows Software decode/filter with a working selected hardware encoder; it is
not a request for software encoding. Core MCP provides a fixed typed CAS
commissioning control for this public setting; playback itself needs no MCP.
MIM0.4.32 supplies the separate narrow WSL/d3d12 VAAPI compatibility fixes.

Development FFMPEG-WIN-002 adds optional Windows H.264 NVENC in-place control
and Transcoded Push with MIM0.4.26, alongside Linux QSV/NVENC.
Enable **Allow In-Place Hardware Bitrate Control** and
the client's **Bit Rate Adjusted / in-place** choice. Both remain explicit
opt-ins; saved settings are preserved. The settings bitrate test selects a
qualified available backend and measures real encoded output without modifying
the live INI. Missing/old capabilities retain ordinary playback/fallback.
See artifacts/results/FFMPEG-NVENC-002 for the exact RTX2060 qualification.

Development ADAPT-006 separates successful rate changes from consecutive
unconfirmed attempts. One pending advice awaits actual owned target feedback;
eligible confirmation replenishes the failure allowance, not the cooldown.
Both clients also require their matching presented-custody correction. Installed
Java-only stock232 qualification and exact client scopes are recorded in
artifacts/results/ADAPT-006/RESULT.md. No native/INI or stock Core change.

Current unreleased DIRECT-TS-001/ADAPT-004 scope is complete: optional native
HTTP/WS consumed-byte custody and shared conservative startup/seek policy are
qualified independently on Non-Pro1213/stock232 Linux. Full provider tests,
869client JVM tests, affected Exo/GSY tails/seeks/negatives and two QSV timing
rounds pass; see owning compact results and sibling Android TRANSPORT-009.
HLS stays default. No physical VPN/Windows-runtime/all-vendor certification,
mandatory Web/MCP, public release or protected stock-file replacement.

Unreleased AUDIO-SELECT-001 adds an optional source-audio inventory and maps
only the chosen track for negotiating Direct clients. Track changes use the
existing owned replacement path; Source codec/bitrate values refer to the
chosen track. Old clients and unnegotiated Copy remain unchanged. Real packet/
tone output, affected Non-Pro Android HLS/HTTP/WS selection/seek/in-place and
independent Chrome/WebKit HLS/WS consumer qualification pass their recorded
scopes. This is not physical Safari or overall native-transport certification.
See docs/DIRECT_SESSION_CONTRACT.md. No stock Core/FFmpeg/native/INI change.

Unreleased DVD-WEB-001 adds the finite DVD service's browser profile: H.264/AAC
MPEG-TS, bounded physical audio IDs and the existing physical-SPU/DVB map.
Job-local policy preserves global GPU/fallback settings and leaves the shared
INI untouched. A fixed public capability supplies the installed modern engine
for copy-only Web HLS packaging, avoiding a second encode even under global
MIM `mode=always`. Original Copy/Transcode services remain unchanged; the Web
profile is separately negotiated/default-off and never installs/replaces Core.

Development ADAPT-003 preserves recent proven low-buffer pressure across short
segment refills, clearing it on healthy reserve or10s without pressure. Range,
cooldown and ownership guards remain; no bandwidth estimate, second client
controller, native/Core/INI change or silently lowered minimum. Java-only
stock232/Web host qualification and limitations are in artifacts/results/ADAPT-003.
Android011/012/010 are now authorized/in progress; provider evidence does not certify a client.

Development ADAPT-002 adds optional `startupPolicyVersion=1` to the existing
shared buffer controller. Supporting clients may request a conservative
remote-first seed within their minimum/maximum and reuse a recently healthy
same-source rate across seek epochs. Original `observe` advice, drain/recovery
bounds and older clients remain unchanged. The pure Java policy does not change
native encoders, shared INI, stock Core or stock FFmpeg. Missing capability keeps
the caller's ordinary startup. User2026-12-01 authorizes Android
TRANSPORT-007/008/009/010/011/012 integration and Non-Pro qualification;
Web host tests do not qualify Android or a real VPN.

For the optional Direct continuous HTTP/WebSocket MPEG-TS delivery, the
plugin's `caption_side_channel.continuous_ts_port` setting defaults to TCP
31911. It is separate from the caption/Direct API port (default 31910).
Docker **bridge** deployments must publish the same host and container port,
for example `-p 31911:31911`, and allow that port from the intended client
network. The server advertises its listener port to clients; remapping it to
a different external number is not supported by this setting. Docker host
network deployments need no port mapping. If the listener cannot bind, the
plugin reports the continuous transport unavailable; HLS remains available.
Older test constructors may still request an ephemeral port, but that is not
a reliable bridge-network deployment configuration.

Development TRANSPORT-005 adds optional pipeline-only continuous Push quality
leases, independent of bitrate opt-in. They retain caption-safe Linux GPU
processing across stock-owned seeks; rate mutation refuses unless separately
qualified. Manager232 installation/readback, full provider/native tests and
three affected Non-Pro Push rows plus HLS control pass. Core, stock FFmpeg,
INI and engines stay unchanged. See artifacts/results/TRANSPORT-005; no
Windows runtime/live/WAN/all-vendor claim or publication.

Development TRANSPORT-003 adds optional control-only continuous Push custody.
Public stock named-quality profiles identify exactly one native generation;
the existing buffer-only controller may adjust qualified Linux H.264 QSV
completed-file output without replacing its socket/process. Native/site/usable
QSV/default-status-dir guards fail closed to ordinary fixed-rate Push. Normal
manager232 installation, six affected Non-Pro rows and actual muxed-rate output
pass with stock20 unchanged; no live/WAN/all-GPU/Windows-control claim or release.
See artifacts/results/TRANSPORT-003/RESULT.md and the Direct session contract.

Development SETTINGS-005 adds optional Direct `hardwareBackendRevision=1`,
advertised only with a supporting MIM runtime. Immutable `hardwareBackend`
requests preserve Auto/legacy defaults or pin one server accelerator without
editing shared INI. The service verifies the exact observed hardware backend
and encoder before accepting a pinned stream; seek and quality retain the same
options. Unsupported explicit choices refuse, never silently become another
backend or original Pull. Copy/Software-only conflicting API requests reject.
Android and Web use consistent accelerator names; their transports and Web's
existing explicit Allow Fallback control remain distinct.

Development0.1.36 shares one buffer-only adjustment controller between Android
and Web. Clients send startup min/max and report their buffer; encoder ownership,
readiness, cooldowns and handoff limits stay enforced. Optional MCP commissioning
can override one adjusted session within its range for 15..300 seconds. It holds
automatic decisions until clear/expiry and emits a target once through the
existing rate/handoff path. Accepted override, observed encoder target and
measured output/playback are separate evidence. Nothing changes shared INI or
stock Sage.jar/FFmpeg; missing capability retains ordinary Fixed playback.

Repository: https://github.com/opensagetv-vibe/opensagetv-vibe-FFmpeg-Plugin

Development MIM-OUTPUT-001 adds optional Direct outputSettingsRevision1 and
native encoderPolicyRevision1. A request may select server default, prefer
hardware, software only or hardware only, plus supported codec/size/FPS/audio
options. Explicit unavailable hardware never silently becomes software. Options
are session-owned, survive seek/quality replacement and do not edit the live
INI. Source audio is detected/validated; requested targets remain separate from
observed output. Current delivery is MPEG-TS segments; MKV/DVD refuse explicitly.
Per-client original-stock routing is deferred MIM-STOCK-001: existing legacy
launcher clients retain behavior, not a global engine switch. See TASKS.md and
artifacts/results/MIM-OUTPUT-001/RESULT.md for scoped qualification/limitations.

The repository was renamed; installed SageTVFFmpegPlugin IDs, JAR names and
configuration paths are unchanged. Existing releases remain available.

This repository owns the SageTV integration, settings and install manifests.
The separate [FFmpeg/MIM runtime project](https://github.com/opensagetv-vibe/opensagetv-vibe-ffmpeg-mim)
builds its runtime dependencies; packaging FFmpeg as a plugin does not replace
that build project. Their versions can advance independently.

OpenSageTV Vibe SageTV Standard plugin and companion STVi that utilizes the separate `opensagetv-vibe/opensagetv-vibe-ffmpeg-mim` FFmpeg runtime.

User-facing plugin name: **OpenSageTV Vibe FFmpeg Plugin**.

## Non-negotiable architecture

- No changes to stock `Sage.jar`.
- Never replace or patch SageTV's stock `ffmpeg`.
- MIM runtime stays owned/released by `opensagetv-vibe-ffmpeg-mim`.
- `ffmpeg.real.ini` remains the authoritative configuration and is user-editable.
- The plugin edits individual INI keys while preserving comments/order/unknown settings.
- The plugin installs/repairs a small `SageTVTranscoder` bridge because stock SageTV prefers that executable before its `ffmpeg` fallback. On Windows, Java preserves an existing stock `SageTVTranscoder.exe` beside it as `SageTVTranscoder.original.exe` and an immutable `SageTVTranscoder.<version>.exe` copy before replacing the root bridge. If the executable has no readable version, the copy uses a SHA-256-based name. SageTV updates that replace the root executable get a new backup; old versions are never overwritten. If a vendor reuses a version for different bytes, a SHA-256 suffix disambiguates that backup. On plugin disable/uninstall, Java restores the latest original if the root still contains the Vibe bridge. The Windows System ZIP never overwrites the root executable. An older installation that already lost its original cannot reconstruct it: disabled MIM uses the packaged FFmpeg compatibility fallback, reported by `health.fallback`.
- If an older plugin installation already overwrote the stock Windows transcoder, run the **matching official SageTV Setup repair/reinstall** (or restore a verified backup) to put the stock `SageTVTranscoder.exe` back. Then restart SageTV with this plugin enabled: it preserves that stock executable and repairs its Vibe launcher at startup. This is a startup check, not a live watcher. A SageTV update may replace the launcher again; the same enabled-plugin startup repair applies. Do not copy an executable from another SageTV version or assume the plugin can reconstruct one that was already lost.
- On Linux the stock `ffmpeg` is never replaced. Java copies it beside the active file as `ffmpeg.original` and `ffmpeg.<version>` before bridge repair, retaining earlier versions across SageTV updates. When the active stock file is unavailable, the bridge uses `ffmpeg.original`, then its packaged compatibility FFmpeg; disable/uninstall does not rewrite Linux's stock `ffmpeg`.
- The STVi talks to the server-side Standard plugin; it never executes MIM locally on a remote UI.
- Updated Core builds may discover the optional, provider-neutral DVD stream
  transform through Java `ServiceLoader`. The plugin, not Core, owns all MIM
  capability probing and process management. Stock Core never loads the absent
  SPI and continues to use the same Standard plugin normally.

## Current implementation status

Development0.1.35 pairs MIM0.4.20's Windows forced-stop caption lease and retains
MIM0.4.19's pipe/device corrections plus
optional Java8 Windows process ownership. The shared API registers only an
exact Process launched through the byte-verified native kill-on-close Job
launcher; unrelated Processes are refused. Java9 public-handle behavior is
unchanged. Stock Java/Core/FFmpeg and existing INI are preserved. See runtime
MIM-WIN-001 for actual Windows185 acceptance; no publication is implied.

Development0.1.32 pairs MIM0.4.17's ordinary Fixed Linux H.264 QSV
caption-safe encode queue. It corrects the reproduced Intel async-worker
crash without disabling captions/GPU or changing requested bitrate/VBV.
Normal-manager stock232 install and Non-Pro Media3/Legacy Exo repeated-seek,
pause/resume/EOF gates pass. Authoritative INI, engines and stock20 remain
unchanged; Auto remains the default preference. See sibling runtime
`artifacts/results/MIM-QSV-001/RESULT.md`; not universal vendor certification.

Development0.1.30 / MIM0.4.16 adds optional Linux-QSV same-process bitrate
control. Enable the plugin's **Allow In-Place Bitrate Control** and the client's
separate session preference; both default off. Unsupported encoders/platforms
keep existing playback/handoff. No rendition ladder or stock Core change.
See [the shared contract](docs/DIRECT_SESSION_CONTRACT.md).

**Hardware Test → BITRATE TEST** (also in generic plugin configuration) runs
a bounded synthetic encoder test and saves measured results under the plugin's
`reports/Vibe-Bitrate-Test-latest.json`. Actual stock232 test passed:
6.09→2.02→2.47Mbps for6→2→2.5Mbps targets, same process/clean60fps decode.
It refuses active playback/recordings/unknown activity and preserves user INI.
This tests software-source/QSV-encode only; Windows/NVENC are not qualified.
Web/Android use the same optional diagnostic rather than duplicating it.

Development0.1.28 pairs MIM0.4.15 for Android's optional responsive HLS
profile. New capability negotiation protects older wrappers/callers; only
explicit HLS Transcode changes segment cadence, bounded completed-source
startup read-ahead and QSV IDR handling. Existing Direct/Copy/Fixed, subtitles,
INI and stock Core remain unchanged. See [the contract](docs/DIRECT_SESSION_CONTRACT.md).
Candidate packages are local, not installed/published or physically certified.

The later HLS-BUFFER-001 development contract optionally negotiates a bounded
completed-file forward reserve (`hlsBufferRevision=1`, `bufferAheadMs`0..20000).
Old callers keep the six-second burst; live/unknown writers and steady pacing
are unchanged. The Java-only update is manager-installed on stock232 and
qualified with Android Non-Pro HLS delegates; reserve reaches19.806s against20s.
See `artifacts/results/HLS-BUFFER-001/RESULT.md` for exact scope and the shared
contract for request/response rules. No Core, native wrapper, INI or175 change;
Pro deployment remains user-deferred, and this is not a published release.

Implemented and commissioned:

- Java 8-compatible Standard plugin source.
- Line-preserving INI editor with `.bak` and atomic replacement.
- First-run creation of `ffmpeg.real.ini` from `ffmpeg.real.ini.default` without overwriting user config on upgrades.
- MIM `--mim-status` and `--mim-capabilities` query/cache layer.
- Virtual status/capability values for the STVi.
- ABI-neutral POSIX `SageTVTranscoder` bridge for Linux and a native Windows
  bridge source.
- Startup launcher health/repair logic.
- Linux/Windows plugin manifest templates.
- Stock SageTV7/SageTV9 STVi setup screen, status views, common settings,
  launcher repair, reload, and restore-default confirmation actions.
- Deterministic release packages, rendered Linux/Windows/STVi plugin manifests,
  SHA-256 checksums, and the common Vibe update/handoff workflow.
- Hardware capability/status reporting from MIM with safe software fallback.
- Explicit, synthetic hardware testing that independently reports decode,
  hardware filtering, encode, full-pipeline, and known compatibility-fallback
  results without reading user media or changing `ffmpeg.real.ini`.
- Credential-free JSON report export to
  `plugins/SageTVFFmpegPlugin/reports/`, including a timestamped report and
  `OpenSageTV-Vibe-Hardware-Test-latest.json`.
- Install, upgrade, user-INI preservation, root-launcher repair, uninstall, and
  stock-FFmpeg fallback validation on an unmodified SageTV server.
- Separate FFmpeg/MIM patch/merge instructions in the handoff package.
- Optional `dvd_mpegts_v1` DVD transform provider for updated Core, with
  native-DVD fallback when the provider is absent or fails.
- Tokenless LAN-scoped caption/session API with SageTV source authorization
  and opaque bounded handles; no API credential is stored in the STVi.
- Explicit MIM Direct Copy and Direct Transcode sessions. Copy performs no
  video/audio decode or encode. Transcode reports the actual full-GPU, mixed,
  or software fallback stage.
- Require MIM's explicit ownedDirectStreams feature before Direct negotiation.
  MPEG-2-less Android clients can additionally negotiate bounded exact-source
  stock-API fresh Watch/video/Seek recovery for startup failure. Older/missing
  support safely retains ordinary Fixed; MCP is not a playback dependency.
- Bounded live MPEG-TS segmentation that preserves CEA, Teletext, DVB bitmap,
  language, and timing metadata for Android-local caption rendering.

The `.232` commissioning server and non-Pro Fire TV validation passed recorded
and live Fixed/MIM playback through VAAPI (`h264_vaapi`), including real
video/audio output and HDMI continuity. Version0.1.5 is published as a beta,
paired with MIM0.4.11. Catalog update PR127 is submitted for upstream review;
submission is not immediate plugin-manager availability.

## Hardware test and report export

In the plugin configuration, select **Run Hardware Test**. The server creates
a one-second synthetic MPEG-2 fixture and tests the same MPEG-2-to-H.264 stages
used by Fixed/DVD transcoding. It removes the fixture after the bounded test,
does not inspect recordings, and does not change the selected backend.
The plugin refuses to start the test while a MIM transcode job is active.

Select **Export Hardware Report** after the test. The plugin writes a
credential-free JSON report under `plugins/SageTVFFmpegPlugin/reports` and
shows the exact timestamped path in **Exported Hardware Report**. The stable
`OpenSageTV-Vibe-Hardware-Test-latest.json` copy is overwritten only when the
user explicitly exports another completed result.

## Build

### Development bounded Direct handoff (0.1.23; stock232 qualification)

Candidate23 also advertises `mimDirect.sourceProbeCacheRevision=1`. Nonzero
Direct starts/seeks may reuse a duration only when the public server API says
the source is not recording and both source and ffprobe identities remain
unchanged (regular file, file key, size, modification and creation times).
The in-memory cache holds at most32 entries. Unknown/live writers, missing
identity and failed probes retain the original bounded probe path; mutation
during a probe cannot establish a seek bound. There is no disk cache, TTL,
background scan or change to encoder/segment/caption policy. Session status
reports only the closed `durationProbeCache` disposition, not source identity.
Local mutation, replacement, LRU and concurrent lifecycle tests pass.23 is
normal-manager loaded on stock Linux232; real API reuse/clamp and affected
Non-Pro Media3/legacy seek/pause/content/caption checks pass. This is not a
Windows/all-device qualification or public release. See
[the shared contract](docs/DIRECT_SESSION_CONTRACT.md).

Latest user clarification allows temporary overlap, not a permanent rendition
ladder. The existing FFmpeg/MIM session owner advertises
`mimDirect.qualityHandoffRevision=1` separately from legacy quality revision1.
Only an opting-in client uses these POST operations:

- `qualityStartRevision=1` accepts `videoKbps=250..50000` on ordinary start;
  omitted retains6000. This initial request becomes the immutable ceiling.
  `qualityRecoveryRevision=1` permits a higher target only on handoff prepare
  with `recovery=true`, at most25% above current and never above that ceiling.
  Both directions share60s cooldown and two consecutive unconfirmed attempts;
  only an exact presented commit resets that attempt budget, never cooldown.
  Seek preserves budget and ceiling. Legacy `/quality` remains strictly reduction-only. This is not
  a certified WAN adaptation result. GPU execution requires exact wrapper PID;
  same-input/latest-job matching or missing PID is not hardware evidence.

- `/v1/direct/quality/prepare?token=<old>&startMs=<absolute-ms>&videoKbps=<lower>`
  prepares a replacement and returns its ordinary session/caption/media handles.
  The original remains active. At most one pending handoff across the service,
 45s including startup, within the existing four-session admission limit.
- `/v1/direct/quality/commit?token=<old>&replacementToken=<new>&presentedMs=<absolute-ms>`
  confirms the exact replacement was presented. Only then retire the old
  producer, keeping its published files for the normal15s grace. Exact commit
  retries are idempotent. Playlist readiness alone is not presentation.
- `/v1/direct/quality/abort?token=<old>&replacementToken=<new>` cancels only the
  still-pending candidate. Expiry/preparation failure also preserves original.
  User seek/STOP supersedes a pending handoff; stale acknowledgements cannot
  retire a new source. Failed attempts consume the existing cooldown/budget.
- Optional `qualitySeekRevision=1` (20+) adds POST
  `/v1/direct/quality/seek?token=<old>&replacementToken=<new>&startMs=<absolute-ms>`.
  Resolve pending/committed/expired exact lineage atomically for a user seek;
  never guess which token won or replay an ordered seek after ambiguity.

21 corrects a true MiniClient active-file hint only when public SageTV
`IsFileCurrentlyRecording` returns Boolean.FALSE for the authorized source.
Unknown/actual writers retain follow behavior. New adaptive handoff on a real/
unknown writer is refused safely until its nonzero source-content position is
qualified; original playback and provider change budget remain unchanged.
Completed-file qualification must compare rendered content, not merely an API
offset or a client clock. No stock Core, MIM engine or shared INI edit is needed.

This is session-only Transcode with optional bounded recovery, not Copy/DVD, global INI edits,
two-way ramp certification or a new encoder manager in either client. Admission
limits cannot guarantee driver/GPU headroom: an encoder startup failure must
roll back safely. Clients without the advertised optional contract retain
their established paths; `/v1/direct/quality` revision1 below stays compatible.
Candidate service/HTTP tests are not Android/browser/physical presentation
qualification. Stock232 now has manager21; eight provider API rows pass with
synthetic ACK only. Non-Pro115 completed-file manual handoff/correct content/
captions/seek/pause passes actual renderer ACK in Media3/legacy/both GSY.
Measured-WAN, two-way/shared quality and remaining failure/device scope are
separate; do not claim seamless/all-device or writer adaptation from those rows.

Legacy Placeshifter instead sent `videorateadapt <delta-kbps>` to one running
patched encoder after measuring Push throughput/client buffering. MIM already
has compatibility code, but actual output-rate response must be verified per
encoder before claiming live bitrate support. It does not change resolution.

### Development Direct quality contract (0.1.18)

Clients must discover `mimDirect.sessionQualityRevision == 1` from
`GET /v1/capabilities` before using `POST /v1/direct/quality` with the exact
owned `token`, absolute `startMs` and lower `videoKbps`. Revision1 allows
Transcode only, minimum250kbps,60s cooldown and two attempted reductions per
source load. Copy, upward changes and retired tokens are refused. The reply
uses the existing Direct session schema with a new media/caption ownership
token, effective bitrate and change counter. Subsequent ordinary restart keeps
that effective quality. Missing/old providers retain existing client behavior.

This is one encoder/output, not simultaneous quality renditions. The current
producer must exit before its replacement starts; published old segments remain
readable for the normal handoff. A failed stop refuses another encoder. A
quality change may briefly interrupt playback; clients must not retry in a
loop or claim an accepted response is a presented frame. Shared INI/defaults
remain unchanged. Two-way ramping and Android consumer qualification remain
unfinished; native Push/Pull/DVD are not automatically adapted.

Explicit provider-only stock232 gate:
`py -3.12 scripts/commission-direct-quality.py --run-stock232`.
It requires the existing canonical imported fixture/ignored commissioning
configuration and independently idle recordings/clients; never run it as CI or
claim it is physical Android/visible-caption proof. It has no Web Client runtime
dependency, never accepts arbitrary source paths and retires only its own tokens.

Linux development build:

```bash
./scripts/build.sh
./scripts/package-dev.sh
```

Use a real stock SageTV jar for release compilation:

```bash
SAGETV_JAR=/path/to/Sage.jar ./scripts/build.sh
```

Release builds require `SAGETV_JAR` or `.deps/stock/Sage.jar`. Isolated source
checks may explicitly set `ALLOW_SAGETV_STUBS=true` to use the compile-only API
stubs under `tools/sagetv-stubs`; those stubs are never included in the plugin
JAR.

Windows launcher from the common Linux builder:

```bash
./scripts/build-windows-launcher.sh
```

## Runtime layout

```text
SAGE_HOME/
  Sage.jar                         stock, untouched
  ffmpeg                           stock, untouched
  ffmpeg.original                  Linux latest stock backup, if present
  ffmpeg.<version>                 Linux preserved prior versions, if present
  SageTVTranscoder[.exe]           tiny plugin bridge
  SageTVTranscoder.original.exe    Windows latest stock backup, if present
  SageTVTranscoder.<version>.exe   Windows preserved prior versions, if present
  plugins/
    SageTVFFmpegPlugin/
      launcher/
        SageTVTranscoder[.exe]     canonical repair copy
      runtime/
        ffmpeg_MIM[.exe]
        ffmpeg.real[.exe]
        ffprobe[.exe]
        ffmpeg.real.ini.default
        ffmpeg.real.ini            user-owned live config
        cache/
```

See `HANDOFF.md` for the exact Codex continuation and merge order.

## Standard workflow

Use the same location-independent commands as the other Vibe projects:

```text
dev.cmd test|validate|build|install|all
update.cmd
create_ai_handoff_zip.cmd
```

`install` is intentionally artifact-only. Physical SageTV installation is an
explicit commissioning action through SageTV's plugin manager.

## Windows plugin visibility

The Windows x64 Standard plugin and its STVi are beta plugins. In the stock
STV plugin manager, enable **Beta Versions: Show** and refresh the available
plugin list.

SageTV lists plugins from the aggregate `SageTVPluginsV9.xml` catalog, not
directly from individual manifests merged under `plugins/` in the catalog
repository. If a newly accepted plugin is still absent, verify that the
aggregate catalog contains `SageTVFFmpegPluginWinx64`. A temporary
`SageTVPluginsDev.xml` containing the Windows manifests can commission an
isolated server while waiting for the official aggregate catalog to refresh;
remove that temporary override after the official catalog contains the same
version.
