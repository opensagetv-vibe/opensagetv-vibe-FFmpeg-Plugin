# OpenSageTV Vibe FFmpeg Plugin tasks

- [ ] **FFMPEG-BACKUP-001 - Versioned stock transcoder backups and lifecycle.**
  Preserve a Windows stock `SageTVTranscoder.exe` beside the active bridge as
  `SageTVTranscoder.original.exe` and `SageTVTranscoder.<VERSION>.exe` before
  replacement; retain older versions when SageTV updates its executable and
  restore the latest original on plugin disable/uninstall. On Linux, never
  replace stock `ffmpeg`; save `ffmpeg.original` and `ffmpeg.<VERSION>` and
  use the saved executable if the active stock file disappears. Exact-byte
  verification, same-version collision protection, synthetic Windows/Linux
  lifecycle tests, real native bridge tests and stock-JAR compilation pass in
  the isolated branch. Stock-manager updates pass on Linux `.232` and native
  Windows `.185`, with protected files unchanged. The Linux backup now uses
  the actual stock `FFmpeg version git-2e5a8927,` identifier. Main-plugin
  removal was safely blocked by installed STVI dependents on both servers;
  at the user's request the disabled STVI add-ons were subsequently removed
  through the stock manager and verified absent after Windows' required
  restart. The Web Client dependents were then removed as authorized, and
  real main-plugin uninstall/reinstall passed on both stock test servers.
  Linux `.232` ran its saved stock `ffmpeg` and verified all 20 protected files;
  both FFmpeg plugins are installed/enabled again and Web Client 3.4.7 is
  restored. A second 2026-12-25 full stock cycle also passed disable/enable,
  dependent removal, uninstall/restart, reinstall and dependent restoration on
  both. Exact jobs: workspace result `STOCK_LIFECYCLE_20261225.md`. `.185` had
  already lost its original transcoder before this fix;
  it could not restore missing bytes on uninstall. A subsequent official
  SageTV 9.2.17 Setup repair restored the genuine stock executable on `.185`;
  the stock plugin-manager disable and uninstall returned its exact SHA-256,
  while enabling/reinstalling returned the Vibe launcher. After Setup replaced
  the active launcher a second time, enabled-plugin startup repaired it while
  preserving the stock original and `Sage.jar`. Evidence:
  `workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/FFMPEG-BACKUP-001/STOCK_REINSTALL_20261225.md`.
  Remaining: release packaging/catalog publication. Do not claim recovery of
  an original already overwritten by older plugin versions without Setup.

STOCK-020 dependency update, 2026-12-17: the optional settings test plus
MIM0.4.47/private manager `.185` now qualify generic per-selected-device
RX5500 VA-API in-place control. The installed test measured
6004/2017/2493 kbps for 6000/2000/2500 with one encoder and clean decode;
Chromium/WebKit HLS pass two control steps, video, seek and EOF. The later
private manager `.7` loads MIM0.4.51: scoped same-encoder warm start fixes
fixed-rate 2500 kbps cold startup; Non-Pro fixed/adaptive A/V/seek/EOF and
Chromium/WebKit fixed HLS start/seek/EOF pass. Non-Pro completed-file
active-rate is closed; live/growing and browser caption-after-seek remain in
the owning STOCK-020/MIM task. The site runtime-rate opt-in was restored
false; no public release or all-GPU default-on claim follows.

PUBLISH-002 (Web owner),2026-12-09: user authorizes0.1.42 beta publication with
MIM0.4.40 dependencies. Package/provider version identity is aligned to42;
revalidate stock-JAR contracts, launchers and deterministic complete packages.
Existing physical qualification retains its exact scope; no paused Mesa claim.

FFMPEG-WIN-004 is scoped complete2026-12-09; see artifacts/results/FFMPEG-WIN-004/RESULT.md
and parent STOCK-015 for exact acceptance, builds, final preservation and limits.

FFMPEG-AMD-LINUX-001 is scoped complete2026-12-08: see artifacts/results/FFMPEG-AMD-LINUX-001/RESULT.md
and parent STOCK-013 for installed builds, actual affected consumer/output
proof and final preservation. Explicit unsupported/unexplained observations
remain non-PASS; no other-card/platform, Pro or publication inference.

FFMPEG-AMD-WSL-002 is scoped complete: qualified profile/native output,
15s capability-only cold discovery, actual Non-Pro/browser consumers, final
portable-package diagnostic and preservation pass. See its ledger/result;
ordinary status remains7s and explicit fixed/switching fallback is preserved.

FFMPEG-AMD-WIN-002 is scoped complete; its ledger/result records qualified
native HLS/Push control. Native HTTP/WS in-place is not newly advertised.

FFMPEG-AMD-WIN-001 is scoped complete: native AMF first, then separate WSL
VAAPI provider/Non-Pro/browser qualification and213141Z final preservation.
Driver/in-place limitations remain explicit, not all-hardware PASS. See ledger
and parent STOCK-012 compact result; no Pro update or publication.

FFMPEG-INTEL-WIN-001 is scoped complete; native APIs/output/rates and actual
recorded/growing Non-Pro/browser consumers retain explicit hardware/fallback
scope in the owning MIM-INTEL-WIN-001 result. Stock36/engines/settings/setup
and final zero owners/tuner/power-task restoration verify. Unsupported GPU
and older-browser failure rows are not PASS; no Core/Pro/WSL/release change.

PUSH-STOP-001 is scoped complete in the ledger. Exact installation/final audit:
artifacts/results/PUSH-STOP-001/. Consumer comparison and preserved boundaries:
../opensagetv-vibe-android-client/artifacts/results/TRANSPORT-017/RESULT.md.

PUSH-START-001 is scoped complete in its ledger and Android
artifacts/results/TRANSPORT-014/RESULT.md. DIRECT-TS-001/ADAPT-004 are also
scoped complete with independent Android007-016/009 consumer proof, not an
automatic browser/other-platform PASS. Exact bounds stay in the ledger/results.

> **Pre-commit task maintenance:** Immediately before every repository commit, move
> completed `[x]` items out of active sections and into
> `## Checklist change ledger`. Preserve IDs, evidence, and context; never
> discard completion history. Active sections contain unchecked work only.

This is the only authoritative backlog for this repository. Completed work is
retained with checked boxes in the checklist change ledger and is also recorded
in `CHANGELOG.md` and `HANDOFF.md`.

Historical Windows `.185` non-DVD validation remains recorded in
`CHANGELOG.md` and `HANDOFF.md`; its older owned-DVD deferral is superseded by
the explicitly requested MIM-WIN-001 qualification recorded below.

## Active tasks

- [ ] **FFMPEG-COMPAT-001 - Select an actually compatible NVENC engine by
  capability, not GPU model or a blanket FFmpeg build pin.** On the local
  RTX A2000 Laptop/driver 596.59, the packaged engine requests NVENC API 13.1
  while the driver exposes 13.0; a direct 320x180 encode fails before output.
  An isolated same-source FFmpeg 9.0.1 build against official 13.0.19.1
  headers passes a direct 60-frame NVENC encode and MIM's finite MPEG-2
  decode/filter/encode/caption pipeline with a test-only engine-path INI.
  Preserve the packaged special-feature build and stock SageTV FFmpeg. The
  private 0.1.43.20261215.1 runtime was installed through the stock plugin
  manager in the isolated local Docker lab; 20/20 protected stock files and
  the exact installed engine hash passed. The installed plugin's launcher and
  MIM hardware test select NVENC, and Chromium Web 3.4.2 played the 1080i
  MPEG-2/AC3 fixture using CUDA decode, CUDA deinterlace/scale and NVENC
  H.264 encode after a required browser autoplay gesture. The installed engine
  repeated the same-process external packet-rate pass. Stock MCP's
  installed-plugin synthetic bitrate test also passed: measured
  6010/1998/2501 kb/s for requested 6000/2000/2500, unchanged process and
  clean decode. Physical Non-Pro and
  Windows Playwright WebKit HLS playback remain unqualified; the former cannot
  reach this PC through the expired narrow LAN exception, and the latter has
  no supported HLS player in this test runtime. The isolated patched-engine same-process
  4000→2000→4000 kb/s probe passed external video-packet rates
  4009→1985→3999 kb/s, unchanged PID/start ticks, monotonic PTS and clean
  decode. Generalized package selection, Android continuity and physical
  WebKit/iPhone continuity remain open; do not advertise this lab build as a
  public all-client release.
  Do not infer plugin acceptance
  from the diagnostic GPU checker or advertise an untested fallback.

FFMPEG-WIN-002 is scoped complete in its ledger/results. Do not replay its
completed Windows/Non-Pro/browser rows for unrelated future work.

FFMPEG-NVENC-003 is scoped complete: unchanged installed provider passes
extended owners/output/growing/load/admission and actual consumers. Loader
defects stay client-side; see owning results/ledger for exact boundaries.

FFMPEG-NVENC-002 is scoped complete; optional capability/native confirmation,
settings diagnostic and affected actual consumers pass. See its ledger/results.

ADAPT-006 is scoped complete on normal-manager stock232063925/JAR39f7299c,
with native/INI/stock20 unchanged. Actual Chrome and Non-Pro Media3 confirm
seven healthy2000-to8000 steps; WebKit and legacy Exo pass the third change.
Separate pressure/seek/pause/restoration gates and failure-budget negatives
pass to their recorded scopes. See results/ADAPT-006/RESULT.md; no Pro175,
physical WAN/all-vendor qualification or publication.

PUSH-AUDIO-002 is scoped complete in the ledger/results. Exact source-load menu,
single encoded output and actual Non-Pro consumers pass; Pro175 is unchanged.

STARTUP-CACHE-001 is qualified and installed on stock232; see its ledger and
artifacts/results/STARTUP-CACHE-001. No source metadata cache or persistent
worker route was added. Preserve independent remaining commissioning below.

Selected-audio AUDIO-SELECT-001 is scoped complete in the ledger, with
independent Android AUDIO-007 and Web WEB-140 consumer evidence. Native delivery
and shared startup-policy parent acceptance below remains independent work.



DVD-WEB-001 is scoped complete; additive browser service, public packaging
capability and stock232 consumer proof are in the ledger and its compact result.

ADAPT-003 / WEB-139 and ADAPT-002 are ledger-complete to their recorded Java
policy/Web consumer scopes. Preserve remaining platform/network/non-repeatable
limits and Android's explicit future-task hold; a shared provider is not native
client integration or device certification.

TRANSPORT-005 affected package/stock232 qualification is ledger-complete;
see artifacts/results/TRANSPORT-005/RESULT.md. Independent platform/vendor
boundaries and MIM-STOCK-001 below remain, not new failures of that scope.

TRANSPORT-003's requested Linux/Non-Pro scope is complete in the ledger and
artifacts/results/TRANSPORT-003. Keep the qualified QSV completed-file boundary;
unsupported callers retain fixed-rate Push. No broad vendor/live certification.

MIM-PROBE-001 affected Linux/Non-Pro qualification is complete in the ledger
and artifacts/results/MIM-PROBE-001. Preserve independent platform/vendor
limitations and the deferred original-stock routing boundary; no publication.

- [ ] **MIM-STOCK-001 - Qualify optional per-client original-stock routing.**
  Split from MIM-OUTPUT-001 at the user's explicit2026-11-25 decision to
  preserve existing clients. Stock protocol does not identify a per-client
  encoder policy to the shared launcher; global redirection could remove MIM
  from older clients. Investigate a supported, negotiated plugin path without
  source guessing, hidden flags, Core edits or INI/global switches. Until
  qualified, preserve legacy launcher behavior and disclose the boundary.

MIM-OUTPUT-001 affected provider/client scope is complete in the ledger.
Keep the non-repeatable initial502 observation, per-client stock-routing
deferral and unsupported segmented containers explicit; no publication.

- [ ] **ADAPT-001 - Shared MIM buffer adaptation.** User explicitly requests
  server-owned decisions: accept min/max at session start, then owner-scoped
  buffer/paused/seek eligibility reports. One shared Java policy serves Direct
  Android and optional Web bridge; no native runtime/Core replacement required.
  Enforce range, monotonic report IDs, fresh sampling, output/EOF guards,
  cooldown/hysteresis and finite handoff budget. Missing capability retains
  ordinary Fixed; lost/stale reports hold bitrate. Reuse existing in-place/
  actual-frame handoff ownership. Verify policy/HTTP/bridge/build and affected
  stock232 consumer rows, preserving native packages and settings.
  Include MCP-ADAPT-TEST-001: bounded exact-session test override/clear, range/
  revision/lease/isolation and once-only advice; hold automatic adjustment while
  leased, retain renderer health/frame-ACK and finite replacement safeguards.
  Record accepted versus actually observed bitrate separately for each client.
  Current Linux shared-policy/HTTP/runtime/stock-STVI/build, four physical
  Non-Pro HLS delegates, both host-browser QSV in-place packet/identity rows
  and six negative browser profiles pass. Remaining linked acceptance is
  actual native-Safari integration (WEB-127); Linux host-native also stalls
  with adaptation disabled, so no speculative provider fix or Safari PASS.
  Compact Web WEB-127/AUTOMATIC_TEST.md / Android HLS-005/AUTOMATIC_TEST.md own
  results. Do not repeat completed matrices or publish at this boundary.
Current Windows follow-up:0.1.35/MIM0.4.20 is manager-loaded. This repository's
Java8 owned-start/stop dependency is complete and moved to the ledger; actual
Chromium/WebKit recording/DVD and Non-Pro native DVD qualify that boundary.
MIM's separate forced-stop caption lease also passes final installed Direct
seek/caption/EOF/cleanup. Owning runtime MIM-WIN-001 is now scoped-complete,
including growing rows/final restoration, with Portmaster and intermittent
Windows raw-QSV caveats retained; no full
Windows/platform promotion is inferred from this completed dependency.

Current2026-11-20 reconciliation: no uncompleted Linux implementation remains
in the four provider dependencies formerly listed here. MIM-STDIN-001,
REMOTE-001/003 and STOCK-DVD-001 move to the ledger with their exact supported
scope and evidence. Windows owned-DVD/pipe qualification remains DEFERRED;
Android's physical WAN requirement and Web's two original intermittent failures
stay in their owning backlogs. No runtime change or new certification.








No active MIM-DIRECT-005 commissioning work remains. Release packaging and
publication remain separately gated by WORKFLOW.md.

## Checklist change ledger

- [x] **FFMPEG-FALLBACK-002 - Windows disabled-MIM stock transcoder preservation
  (issue #1), completed 2026-12-24.** The 0.1.44 Windows package stages only
  the canonical bridge; Java startup preserves a pre-plugin
  `SageTVTranscoder.exe` byte-for-byte before replacement. Disabled/missing MIM
  uses that original, then a pre-existing `ffmpeg.exe`, then the packaged
  FFmpeg compatibility fallback for installations that already lost stock
  bytes. The bridge rejects a saved Vibe launcher to avoid recursion. Full
  plugin/Windows regression and deterministic package checks pass; stock
  `.185` plugin-manager installation, MIM-off/on launcher/thumbnail probes and
  protected Sage.jar hash pass. Development catalog and original disabled
  native service startup state were restored. Source PR #2, beta release
  v0.1.44, SageTV catalog PR #153 and issue #1 reply are published. Exact
  scope/limitations: `workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/FFMPEG-FALLBACK-002/RESULT.md`.

- [x] **FFMPEG-RELEASE-043 — scoped 0.1.43 beta published and catalog update
  submitted (2026-12-19).** Exact-head `241647f` CI, stock-JAR Java 8 tests,
  source contracts and deterministic package validation pass with MIM0.4.51.
  Nine release assets were independently downloaded; the eight payloads match
  `SHA256SUMS`. SageTV plugin catalog PR144 changes four existing Linux/Windows
  and STVI leaves; catalog validation, merge and generated aggregation pass.
  GPU evidence remains source/host-specific, with stock fallback.

- [x] **DIRECT-SEEK-003 (2026-12-18) — negotiated fast HLS and startup
  phases.** Optional 500 ms segments and a 30 s completed-file reserve
  preserve the old 1 s contract and live no-burst rule. Three-run provider
  median first-output time was 895 ms versus 1002 ms for 1 s segments.
  Stock `.232` manager install, 20 protected-file checks, plugin suite,
  Non-Pro Media3/Exo buffered-seek/A/V and final zero-owner gates pass.
  Out-of-buffer seeks remain variable; no Pro/live/publication inference.
  [Result](../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/DIRECT-SEEK-003/RESULT.md).

- [x] **DIRECT-SEEK-002 (2026-12-18) — remove redundant completed-file
  Direct/HLS seek probes.** Client tracing isolated provider replacement as
  most of the Non-Pro first-frame wait. Bounded source-output metadata reuse
  requires SageTV-confirmed completed state and unchanged source/tool identity;
  active/unknown writers bypass it. One successful first-segment output probe
  now satisfies the identical dimension check instead of launching a second
  FFprobe. Stock `.232` manager-installed developer build, protected Core/FFmpeg
  checks and affected Non-Pro HLS/Direct seek/A/V gates pass. Updated 120s
  HLS first-frame samples are 3,501/2,701 ms versus the prior 3,972 ms
  single sample; Direct is 3,443 ms versus prior 3,637 ms. Variability and
  the remaining producer/segment wait are explicit; no universal latency
  guarantee or live-source cache claim. [Result](../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/DIRECT-SEEK-002/RESULT.md).

- [x] **MIM-CONTINUOUS-DOCKER-001 / STOCK-020 (2026-12-17).** Replaced the
  ephemeral continuous HTTP/WS port with validated configurable default31911;
  occupied-port fallback leaves the main API available. The full plugin suite
  passes. Private manager `.8` was installed through SageTV on the isolated
  stock Docker `.185` lab, then `-p 31911:31911` was published with the same
  image and mounts. A fresh tuner-3 growing recording (media49615) passed
  physical Non-Pro Media3 HTTP/WS and Chromium HTTP/WS with advancing A/V.
  The recording stopped, tuner 3 was released, stock20/20 passed, and the
  verified stopped predecessor was retired. HLS remains the fallback; this
  does not qualify physical Safari or other GPUs. See STOCK-020 live-guide
  result and cleanup receipt.

- [x] **FFMPEG-INTEL185-FULLGPU-001 — scoped installed follow-up PASS
  2026-12-15.** Generic Mesa D3D12 label, unchanged compatibility INI key,
  private manager `.21` loads MIM0.4.43 in stock Docker `.185`; installed
  UHD770 and isolated ArcA750 full-GPU EOF checks pass. Protected stock20/20;
  temporary catalog retired. Parent STOCK-020 rate/newer-driver work stays
  open. See stock owner full-gpu-workaround/RESULT.md.

- [x] **FFMPEG-INTEL185-EOF-001 — completed-file workaround scoped PASS
  2026-12-15.** Default `stdinctrl.intel185_completed_eof_loop=true` with
  explicit false opt-out; only confirmed completed Direct HLS on exact Intel
  WSL driver advertises/requests the private MIM profile. The installed
  Non-Pro gate passes hardware A/V, original-video CC, seek and EOF. Private
  SageTV-managed FFmpeg.20/MIM0.4.42 loaded; stock20 unchanged. Parent
  STOCK-020 runtime-rate/Mesa cause stays open. See stock owner
  `output/results/STOCK-020/eof-loop-plugin/RESULT.md`.

- [x] **FFMPEG-INTEL185-PROFILES-001** — configuration scope complete2026-12-14.
  Parent STOCK-020 remains failed/open. Two opt-ins default false; optional
  read-only owned-stream decode preference supports Web's client-side fix.
  Full affected provider tests and normal-manager private0.1.42.20261214.3
  installation/readback/restoration pass. Existing INI/unknown values preserved.
  Actual VAAPI startup asserted; no hardware/rate qualification or publication.
  Evidence: stock owner output/results/STOCK-020/handoff-20261214/RESULT.md.

- [x] **HLS-CONTINUITY-001 — completed2026-12-12 to isolated185 scope.**
  Explicit per-segment transport discontinuity fixes strict HLS/concatenated
  output3/3 without changing independent segment decode, cadence or subtitles.
  Full local suite, normal-manager private42.20261212.4 install/load, actual
  installed producer output, Non-Pro/Chromium/WebKit A/V/seek/caption/EOF pass.
  Container20/native37 stock files and216 Non-Pro preferences preserved;
  final activity0/0/0. Separate Intel submission failure remains unresolved.
  No Core/Pro175/232/publication change. Compact record:
  `workspace/opensagetv-vibe-FFmpeg-Plugin/output/results/HLS-CONTINUITY-001/RESULT.md`.

- [x] **FFMPEG-WIN-004 — RTX2060 Windows172 affected runtime integration.**
  Parent MIM-WIN-004: normal-manager current MIM40/optional Web dependencies,
  preserve engine/authoritative INI/stock and rollback. Verify loaded versions,
  actual native bitrate diagnostic, requested/actual hardware, source audio/
  captions and affected native/WSL consumers. Native first; safe site-Off and
  final settings/activity guards. No175/232/Pro/publication.
  Completed2026-12-09 to the recorded scope.
  Scoped complete2026-12-09: native Windows172 first, then dedicated NVIDIA
  WSL113; supported Non-Pro1259/Chromium/WebKit recorded/growing/source/audio/
  caption/seek/pause and same-process packet-rate gates pass. Final native37/
  Linux20 stock, current215 preferences, settings, exact tuner and exclusive WSL
  ownership verify. Old unused image and finite awake lease retired; permanent
  plan/WSL keeper preserved. D3D12/VAAPI failures and unexplained host/browser
  observations remain non-PASS. No Core/Pro175/232/publication change.
  Evidence: artifacts/results/FFMPEG-WIN-004/RESULT.md and parent STOCK-015/QUALIFICATION.json.


- [x] **FFMPEG-AMD-LINUX-001 — Native Linux225 RX5500 provider integration.**
  Parent STOCK-013/MIM-AMD-LINUX-001: exact engine/driver/device capability,
  real installed hardware/settings bitrate diagnostics, native same-process
  output or honest fixed/switching fallback, selected audio and captions,
  all supported Non-Pro/browser routes and safe Off/old-provider behavior.
  Update only through normal manager, preserve authoritative INI/protected20,
  restore borrowed settings and independent idle. No WSL proof inheritance.
  Completed2026-12-08 to the recorded native225/RX5500 scope. Final40 stock
  hashes, INI/engine/settings, exact tuner3 release and idle pass; compact
  results retain MIM40 source-frame proof and explicit browser observations.
  Raw completed captures retired recoverably; no Core/Pro/publication change.

- [x] **FFMPEG-AMD-WSL-002 — Qualified VAAPI native-rate integration.**
  Completed2026-12-08: manager110534/MIM38 portable3774, exact RX5500/Mesa
  profile, actual5964→1995→2493kbps settings output/same encoder/clean decode,
  Non-Pro1259 and Chrome/WebKit consumers, site-Off and final stock/settings/
  ownership restoration pass. Actual8s cold capability regression and full
  provider suite pass; status remains7s, no ordered-command replay. See
  artifacts/results/FFMPEG-AMD-WSL-002/RESULT.md/EVIDENCE.json and parent result.
  Unsupported GPU/filter paths remain explicit; no Core/Pro/publication.

- [x] **FFMPEG-AMD-WIN-002 — Native AMF runtime-control integration.**
  Completed2026-12-08, parent MIM-AMD-WIN-002: manager005516/MIM37, exact
  native property+progress ACK, settings diagnostics, eight Non-Pro rows,
  real slow-link and Chromium/WebKit HLS pass; old-engine/site-Off fallback,
  stock38/INI/boot/plan and original exclusive WSL ownership preserved.
  See artifacts/results/FFMPEG-AMD-WIN-002/RESULT.md; no Core/publication claim.

- [x] **FFMPEG-AMD-WIN-001 - Qualify installed RX5500 provider on .176.**
  Parent MIM-AMD-WIN-001/STOCK-012; native Windows completed first, stock38
  protected. Normal-manager native MIM35 and Linux1925/MIM36 with actual
  AMF/D3D12 versus WSL VAAPI output/filter/audio/CC and safe unsupported settings
  qualify supported Non-Pro040/041 and Chrome/WebKit164 routes. Actual rate
  experiments do not show AMF/VAAPI reduction; in-place stays disabled and HLS
  switching is separately proven. Real growing/remote/three-seek/HDMI/EOF and
  final213141Z stock20/native38/runtime/INI/WAR/tuner/zero owners pass. Engines
  and live INI unchanged; no raw plugin seeds/Core/Pro/publication or inferred
  other-vendor result. Parent artifacts/results/STOCK-012/RESULT.md and owning
  MIM-AMD-WIN-001/MIM-AMD-WSL-001 results retain exact scope and limits.

- [x] **FFMPEG-INTEL-WIN-001 - Native185 Intel installed-provider qualification**
  (2026-12-07). Parent MIM-INTEL-WIN-001. Exact provider.38/MIM.33, normal-manager
  installation and bounded MCP hardware diagnostic, both Intel adapters' native
  output/API distinctions, encoding/fallback/rate evidence and affected recorded
  consumers retain their qualified scope. Actual approved tuner3 growing capture
  adds four Non-Pro/12 seeks and six successful Chrome/WebKit delivery rows.
  Older Chromium153 WS fallback remains non-PASS; QSV production in-place control
  remains unavailable, not inherited from external H264 feasibility. Final
  080108Z setup/tuner/zero owners,080112Z stock36/engines/effective INI and
  080238Z owned-task/power release verify. See owning native RESULT.md and
  CONSUMER_SUMMARY.json; no stock Core/engine/Pro/other-server/publication change.

- [x] **FFMPEG-FALLBACK-001 - Select stock FFmpeg before launching disabled MIM.**
  Parent STOCK-011/FFMPEG-WSL-001. Actual stock Fixed sends zero bytes with
  general.enabled=false: bridge still starts MIM, which returns78. The client
  cannot select the server executable through the stock Fixed protocol; ordinary
  Pull is not equivalent transcoding. Fix the plugin-owned Linux/Windows bridge
  selection before spawning, preserve argv/stock bytes and propagate any started
  MIM failure without replay. Require real process routing/disabled/partial/INI
  override tests, normal-manager installation, actual Non-Pro stock fallback and
  affected Windows acceptance; no Core or stock FFmpeg replacement.

  Completion2026-12-06: available Windows226 qualification is complete to the
  recorded scope, with unsupported/failed capabilities and host unknowns
  explicit. Earlier pending statements above are retained historical context,
  not remaining gates. [Final result](../opensagetv-vibe-container/artifacts/results/STOCK-011/RESULT.md); exact compact evidence and
  retirement references are recorded there. No publication or Pro update.

- [x] **FFMPEG-WSL-001 - Stock Windows-hosted Linux Docker GPU integration.**
  Parent STOCK-011/MIM-WSL-001. Normal-manager Linux runtime installation,
  capability checks for NVENC/NVDEC versus D3D12 VAAPI, backend/settings diagnostics,
  buffer adaptation/seek/CC and honest per-path fallback. Preserve stock Core,
  native Linux compatibility and all unaffected server/user settings. Qualify
  actual Non-Pro and Chromium/WebKit output, not only native probes.
  Active dependency correction: healthy low-latency in-place output held only
  3-4s ahead and was rejected by the shared5s handoff gate. Optional same-encoder
  readiness now requires >1s real fresh output; switching/older callers retain
  >5s and all ownership/failed/stale/pause guards. Full provider tests pass;
  Actual recorded Non-Pro HLS/Push same-encoder down/up passes with provider
  cbb53a7b/MIM0.4.29; later0.4.30 only changes explicit Linux growing caption
  decode policy. Growing NVDEC/NVENC/CC/HDMI passes under MIM-WSL-002. MCP
  installed hardware-test job control now replaces diagnostic UI clicking.
  Remaining parent VAAPI/delegate/filter/fallback/restoration rows stay open.

  Completion2026-12-06: available Windows226 qualification is complete to the
  recorded scope, with unsupported/failed capabilities and host unknowns
  explicit. Earlier pending statements above are retained historical context,
  not remaining gates. [Final result](../opensagetv-vibe-container/artifacts/results/STOCK-011/RESULT.md); exact compact evidence and
  retirement references are recorded there. No publication or Pro update.

- [x] **FFMPEG-WIN-003 - Qualify Windows growing Push update.** Parent
  MIM-WIN-003. Deliver the externally qualified0.4.28 wrapper through the normal
  plugin manager with complete unchanged launcher/JAR packages; verify protected
  stock/engine/INI bytes, exact generation and affected Non-Pro/browser consumers.
  Do not infer broadcast-live or HEVC adaptive negotiation from external proof.
  Manager045854 installed0.4.28 with protected stock/engines/INI unchanged.
  Deterministic cooldown queue regression/full native suite/both wrapper builds
  pass; fresh post-fix broadcast051529Z verifies1000->750->900 queue race,
  same encoder/new frames,10s/25s seeks/CC/pause. Growing-startup052432Z and
  independent053909Z stock/idle/site/settings audit pass. Parent's remaining
  browser investigation/affected acceptance remains open; no blanket closure.

  Completion2026-12-06: available Windows226 qualification is complete to the
  recorded scope, with unsupported/failed capabilities and host unknowns
  explicit. Earlier pending statements above are retained historical context,
  not remaining gates. [Final result](../opensagetv-vibe-container/artifacts/results/STOCK-011/RESULT.md); exact compact evidence and
  retirement references are recorded there. No publication or Pro update.

- [x] **FFMPEG-WIN-002 - Windows negotiated NVENC rate / Transcoded Push.**
  Completed2026-12-06, parent MIM-WIN-002. Normal-manager226021627/MIM0.4.26,
  qualified Windows/NVENC revisions, exact live generation and old/dead/stale
  refusals, shared identity-bound capability cache, synthetic settings6010/
  2006/2503kbps, full provider/native/package and actual Android036/Web160
  rates/A-V/CC/seek/source/EOF pass. Original files/engines/INI,214 preferences,
  site/power and pcuser storage preserved; independent zero-owner final audit.
  Local incomplete-catalog launcher removal was corrected by a complete manager
  update, not binary copying. Results/FFMPEG-WIN-002; no publication/Pro/Core fix.

- [x] **FFMPEG-NVENC-003 - Concurrent/live/recovery NVIDIA provider gates.**
  Owning MIM003's five current225 tests pass, with actual Web158/Non-Pro034
  independent owners/rates/seeks/recovery and bounded4-lease/fifth409 refusal.
  Existing083701/MIM0.4.25 and negotiation/fallback stay unchanged; discovered
  Web/Android loader defects are fixed there. Final stock20/exact provider/
  engines/INI/healthy/zero-resource and settings/power restoration pass.
  Generated growing input not new tuner; external HEVC not production adaptive
  exposure. No Pro175/232/Windows/phone/other GPU/release. See results/FFMPEG-
  NVENC-003 and linked owning measurements/retirement; no repeated matrices.

- [x] **FFMPEG-NVENC-002 - Negotiate and verify in-place NVIDIA bitrate control.**
  MIM-NVENC-002 measured external proof precedes normal-manager225083701.
  Qualified optional Linux H264 NVENC, actual encoder pin/custody, native
  avg+max/progress acknowledgement and failure/old-provider/QSV regression
  cases; full Java8/service/HTTP/launcher/package pass. Settings diagnostic
  measures6043/2008/2515kbps with same process; Web157 and Android033 confirm
  actual down/up/A-V/captions/seek. Final stock20/engines/INIs/idle unchanged,
  site opt-in/preferences restored. No Core/Pro/Windows/live/all-GPU/publication
  claim. Exact builds/evidence/boundaries: results/FFMPEG-NVENC-002/RESULT.md.

- [x] **FFMPEG-DEINT-001 - Pair corrected software-frame runtime.**
  Dependency MIM-DEINT-001/STOCK-009. Pair development0.4.24; deterministic
  Linux/Windows plugin packages/manifests pass. Wrapper-only normal manager
 225034317 loads69bac27c, preserving Java9a5577a1/stock20/engines/default/live
  INI. Runtime53 guards/eight real pixel cases and Non-Pro classic three seeks/
  Pause/Play/HDMI/CEA/audio pass. Local rebuilt Javaac5343ea is not deployed;
  installed active-file growing CPU/YADIF/NVENC pixels also pass, with finite
  exit/cleanup and no tuner/configuration/image package changes;
  no new Java/API or Windows physical/publication claim. Exact result:
  ../opensagetv-vibe-ffmpeg-mim/artifacts/results/MIM-DEINT-001/RESULT.md.

- [x] **FFMPEG-NVENC-001 — installed stock225 qualification (2026-12-04).**
  Parent STOCK-008 / native MIM-NVENC-001. Manager0.1.36.20261204.213235 loads
  MIM0.4.23; package/native contracts and actual provider/Non-Pro/both-host-
  browser GPU/A/V/caption/seek/EOF/adaptive-recovery/fallback gates pass.
  Protected20 and engine pins unchanged. Existing normal plugin setting
  qualifies live/growing GPU decode on this RTX2060; not a global default.
  NVENC in-place remains unavailable, no Windows/P400/AMD/iPhone claim or
  publication. See artifacts/results/FFMPEG-NVENC-001/RESULT.md and parent.

- [x] **ADAPT-006 - Healthy ramp beyond two successful stream switches.**
  Completed2026-12-03 to Linux/host/Non-Pro scope. Shared policy and each
  Direct/Web/Android custody owner replenish only confirmed successes, not
  cooldown/one-pending/ceiling/consecutive-failure bounds. Failed-before8000!=3100
  and full suite/virtual switching+in-place/negative cases pass. Normal-manager
  Java-only063925/JAR39f7299c installs with stock20/native/INI preserved. Actual
  Chrome/Non-Pro Media3 reach8000 in seven steps; independent Chrome fresh
  packets8097.604kbps/GPU. WebKit/legacy Exo third change, both-client pressure,
  pause/seek/saved-state restoration pass independently in WEB-152/TRANSPORT-030.
  Preserve Web observer/extraction/startup distinctions and actual shaped-LAN
  limits; no physical Safari/VPN, Pro175, all-vendor or publication claim.
  Workspace order reviewed625; focused settings acceptance precedes matrices.

- [x] **PUSH-AUDIO-002 - Owned Transcoded Push source menu for Android.**
  AUDIO-008/009/VCE-028 dependency. Optional revision1 exact lease/load menu and
  idempotent index selection retain one encoded output and existing Core custody.
  Full source/menu/stale/wrong-owner/duplicate/retirement/refusal suite and actual
  Non-Pro Media3/legacy HDMI1000/440Hz, STV agreement, seek/source reset/disabled
  fallback pass. Normal-manager stock232124920/JARaa4b09c5; protected20/real
  engines/INI/Web unchanged, final0activity/known encoders/provider sessions.
  No Core/native/MCP playback dependency, Pro175 change or publication. See
  artifacts/results/PUSH-AUDIO-002/RESULT.md.

- [x] **ADAPT-005 - Preserve healthy paced-rate memory across seeks.**
  Exact7527->6746ms healthy trace plus acute/repeated-pressure/buffering
  negatives and full provider tests pass; bitrate decision/cooldown/minmax
  unchanged. Web142 actual two-engine2Mbps/100ms1250 retention and measured
  same-PID encoded down/up pass independently. Native029 Non-Pro1222/provider
  092800/JAR959ad3af now passes HLS2Mbps/100ms1250 retained seek and Push800kbps
  automatic down550/up600/safe seek, protected20/settings/network restoration.
  Detailed native scope: sibling Android artifacts/results/TRANSPORT-029/.

- [x] **PUSH-AUDIO-001 - Negotiated single-source audio for stock Push.**
  AUDIO-008/VCE-027 typed exact-profile/canonical-source/ordinal bridge is
  qualified on Non-Pro1222/stock232092800/JAR959ad3af with native1780876e.
  Register only after successful service start; start/refresh/disable/failure/
  Stop regression, full suite and package checks pass. One encoded output,
  actual HDMI440Hz, retained seek, source reset, disabled fallback and stock20/
  settings restoration pass. Ownership guards remain; no Core/engine changes.
  Detailed consumer proof: ../opensagetv-vibe-android-client/artifacts/results/AUDIO-008/.
  Other native player selection remains AUDIO-009, not provider scope.

- [x] **STARTUP-CACHE-001 - Identity-bound, single-flight capability cache.**
  Completed2026-12-02: valid per-runtime-owner positive snapshots no longer
  expire30s; cold queries are single-flight, sparse older JSON preserved,
  forced/engine/probe/INI/marker changes invalidate and errors retry boundedly.
  Full provider/focused identity/concurrency tests, normal-manager232013600/
  JAR835f5ab0 readback and actual Non-Pro1215/host browser controls pass.
  Controlled31.1s calls385/403ms/four native starts become49-95ms/zero.
  Stock20/engines/INI preserved; independent final idle/sitefalse/worker0 audit.
  No native metadata cache or universal startup claim. Compact results:
  artifacts/results/STARTUP-CACHE-001/RESULT.md; Android021/022 own consumers.

- [x] **PUSH-STOP-001 - Optional obsolete-Push shutdown qualification.**
  Parent Android017/native MIM-PUSH-STOP-001. Exact Linux numeric revision1
  adds private disposable-output hint; old/missing/Windows capabilities retain
  existing profile. Native qualified boundary preserves stock source lifetime.
  Provider negatives/full suite/source contracts and normal-manager stock232
  0.1.36.20261202.003523/JARaae2c90d/MIMfd30c2cf readback pass. Current Non-Pro
  1214 both Exo/GSY delegates, audio/CEA/forward/back/pause/EOF and independent
  host HLS Chrome/WebKit pass. Final stock20, engines/INI/sitefalse and0activity/
  producers/sessions verify in artifacts/results/PUSH-STOP-001/. No universal
  startup improvement, persistent integration, Windows runtime or publication.

Completed2026-12-01: original acceptance/context retained below.
Scoped results and exact provenance: ../opensagetv-vibe-android-client/artifacts/results/TRANSPORT-009/RESULT.md.
Actual native consumers, protocol/ownership/strict negatives and shared startup/
pressure source lifecycle pass. Preserve platform/physical-VPN/closed-file limits;
rejected1212 reconnect is not adopted. No publication or stock-file replacement.

- [x] **DIRECT-TS-001 - Optional bounded native HTTP/WebSocket TS delivery.**
  Android TRANSPORT-007/008/009 dependency: existing Direct service exposes
  HLS artifacts only; the browser bridge's MSE/JS/socket owner is not a native
  Android transport. Reuse this service's source authorization, producer,
  captions, clocks, cleanup and shared controller. One2MiB retained-byte owner,
  isolated bounded I/O workers/deadlines, exact-offset same-producer HTTP
  takeover, optional WS and explicit strict/range/retired errors. No Core,
  mandatory Web/MCP or second encoder. Scoped qualification complete; no publication.

- [x] **ADAPT-004 - Expose shared startup/seek policy to native Android.**
  Dependency Android TRANSPORT-010: current public Direct API only accepts an
  initial rate equal to its ceiling; Android cannot invoke the existing shared
  controller's conservative seed/recent safe-rate policy. Add optional negotiated
  adaptiveStartupRevision1 with immutable min/max, owner-scoped controller and
  pre-launch ceiling; old callers/Copy/plain Fixed retain behavior. Verify range,
  missing policy, startup/seek/pressure-reduced-rate, stale/Stop/caption cleanup,
  provider tests and affected Non-Pro playback. No Core/native/shared-INI change.


- [x] **PUSH-START-001** (2026-12-01): explicit capability/opt-in, bounded
  shared seed/source-generation memory and atomic reduction custody pass full
  provider/native tests, normal-manager210427/JAR05d665f4 and actual Non-Pro
  Media3/legacy startup1000, reduction/seek250, recovery300 and source reset1000.
  Independent SDK receipts verify actual rates, not only planned status. Stock20,
  four engines/live INI preserved. Android results/TRANSPORT-014 own compact
  evidence, corrected secondary-output defect and exact platform boundaries.

- [x] **AUDIO-SELECT-001 - Shared selected-audio-only output contract.**
  Completed2026-12-01 with Android AUDIO-007 / Web WEB-140. Client decoder
  selection cannot remove the proven extra server encode from `0:a?`; this
  owning provider therefore exposes optional revision1 bounded source inventory
  and exact-index/default/language selection. Map only that source, use its
  Source codec/bitrate, pin seek/quality identity and refuse invalid explicit
  changes before retiring playback. Older callers/unnegotiated Copy remain.
  Full policy/lifecycle suite, actual one-AAC first1000Hz/second440Hz/retained
  seek output and reduced matching mux rate pass. Android1206 four affected
  player variants/three delivery paths, normal audio menu, paused seeks and
  HLS/WS in-place selection retention pass; independent Chrome/WebKit16 stages
  pass. Normal-manager232175507/0313bb11 and final20stock/runtime/INI/settings/
  sitefalse/activity0 verify. No Core/stock-FFmpeg/native/INI replacement,
  physical Safari/Windows/Pro/publication or overall transport/rate-floor PASS.
  Compact consumer evidence: ../opensagetv-vibe-android-client/artifacts/results/AUDIO-007/RESULT.md
  and ../opensagetv-vibe-WebClient-Plugin/artifacts/results/WEB-140/RESULT.md.

- [x] **DVD-WEB-001 - Browser-compatible stock DVD transform (WP15-002/VCE-026).**
  Completed2026-12-01: finite typed H.264/AAC TS profile, bounded physical audio
  input identities and existing SPU/DVB map; MIM/process/private-INI lifetime
  reused. Fixed public modern-engine capability prevents global MIM always
  policy from encoding Web packaging again; mode=web status supported. Full
  provider/source suites, mode=always/missing-engine/identity/lifetime negatives
  and final actual stock232 Chrome/WebKit18 each pass. Original modes, engines,
  shared INI and20stock files unchanged; manager145606/JARe3dbea0e, final0.
  Scope/evidence: artifacts/results/DVD-WEB-001/RESULT.md; parent Web WP15-002.
  No Core/native,175/Pro/Windows/Android change or publication. Acceptance:
  actual packets/inventories/backward compatibility, no second video encoder.

- [x] **ADAPT-003 - Preserve recent pressure across low-buffer segment refills.**
  Completed2026-12-01, parent WEB-139. Prompt reports exposed pressure forgotten
  on every brief low refill. Preserve recent proven pressure below5s; healthy
  reserve/10s quiet clears it. No invented pressure, bandwidth estimate or
  changed min/max/cooldown/ownership/override/handoff bounds. Fail-before segment
  regression and full existing provider/Direct/HTTP/launcher/source suites pass.
  Normal-manager stock232120923/JAR744d8db1 changes only controller.class;
  independent idle restart/readback and20stock/native/INI unchanged. Actual Web
  Chrome/WebKit2Mbps up1250/retained seek and800kbps allowed-min250 down300/
  stable-tail/seek/CEA/Pause/EOF pass. Initial rebuffering/overhead and host proxy
  limits explicit; no universal VPN guarantee or silent saved-floor reduction.
  Final opt-in false/activity+encoders0. Android011/012/010 remain planned, not
  implemented/device-qualified. See artifacts/results/ADAPT-003/RESULT.md and
  parent Web compact results/retirement; no Core/native/Pro/175/185/publication.

- [x] **ADAPT-002 - Optional shared remote-start and seek-rate memory policy.**
  Completed2026-12-01, parent WEB-138. Optional pure Java startupPolicyVersion1
  chooses a min/max-bounded seed and recent healthy same-source seek memory.
  Three healthy samples/120s age/clock/pressure guards, ineligible/unknown/
  paused/test-override learning negatives, source/range/epoch isolation and
  original drain/recovery/cooldown/handoff/override suites pass. Existing
  observe advice and older callers are unchanged; no duplicated client policy,
  bandwidth requirement or native/Core/INI change. Normal-manager stock232
  0.1.36.20261201.103434/JAR13cb4e86 changes only BufferAdaptiveController.class;
  independent idle restart/runtime readback,20stock/native/INI/final0 verified.
  Web real-media same-process1000->1250/4000ceiling and retained seek pass both
  constrained host engines.800kbps downshift is not smooth-playback proof;
  WEB-139 retains timing/feedback investigation. Android007/008/009 remain
  explicitly PLANNED_USER_HOLD / NOT_STARTED. See artifacts/results/ADAPT-002
  and parent Web results; no publication/physicalVPN/Pro/175/Windows claim.

- [x] **TRANSPORT-005 - Package qualified caption-safe Push GPU runtime.**
  Optional pushPipelineRevision1 public-quality lease works independently of
  runtime bitrate opt-in; profile-only rate mutation refuses. Native bounded
  caption wait fixes reproduced replacement-before-FLUSH handoff without Core,
  stock FFmpeg, INI or engine changes. Normal manager0.1.36.20261201.012642/
  JAR68d59fdb and Linux3c199975 read back on stock232;20protected files unchanged.
  Full provider/native suites and Android1197 Non-Pro Media3/VAAPI, Exo/QSV,
  GSY Auto Push seek/caption/GPU rows plus HLS/HDMI pass.211prefs/CC/power/
  sitefalse restore; final activity/provider0. Requested Pro install completed
  separately with explicit unqualified full-settings checksum comparison.
  See compact result and Android TRANSPORT-005. No publication/175 server
  change/Windows runtime/live/WAN/all-vendor claim; order573 reviewed.

- [x] **TRANSPORT-003 - Optional continuous Push custody and adaptation.**
  Linked Android task required public stock named-quality profiles, bounded
  per-connection ownership, exact-generation ACK and shared buffer controller;
  no Core/INI/shared-encoder mutation or implicit HLS, stale/ambiguous/duplicate
  refusal and teardown/actual media tests before qualification. Completed on
  manager0.1.36.20261128.054053/JAR20dbbfc5,104 matching entries, stock20 unchanged.
  Full Java tests and six affected Non-Pro1195 rows pass; same-process QSV rate
  output measured, disabled-site fixed-rate fallback honest. Restore stock -ac2
  default fixes first AAC PCE failure. Usable-QSV/default-status-dir guards and
  fail-closed generation checks pass.211prefs/sitefalse/power restore; final
  activity/producer/auth0. See compact result and linked Android validation.
  No Pro/175/Windows mutation, all-vendor/live/WAN claim or publication.

- [x] **PUBLISH-001 provider preparation (2026-11-26).** Explicit user
  authorization; full Java/service/HTTP/launcher tests pass against the stock
  compile contract. Deterministic0.1.36 packages verify archive/manifest/runtime
  checksums and reference current MIM0.4.20. Existing affected physical evidence
  remains scoped; source CI and public runtime assets must pass before release.

- [x] **HLS-BUFFER-001 - Honor an optional bounded HLS forward reserve.**
  Android HLS-006 proves six-second paced production cannot fill its20s player
  buffer; a client cannot fetch unpublished segments. Negotiate revision1 and
  per-session0..20000ms, only independently completed sources receive the bounded
  initial burst. Preserve steady pacing, old default6, live/unknown writers,
  seek/quality ownership, INI/native engines and stock Core. Full Java8 tests,
  actual QSV0->6/20000->23 comparison and normal-manager232 installation pass;
 99installed entries and stock20 verified. Android515609fb qualifies four HLS
  delegates/eight seeks and Direct control/two seeks, reserve up to19.806s,
  remote/rapid inputs and independent HDMI. Android's old0|6 confirmation was
  corrected client-side, not by weakening provider policy.210prefs/CC/power
  restore, final activity/provider0. Compact HLS-BUFFER-001/HLS-006 results own
  evidence; Pro deployment explicitly user-deferred, no175/Core/publication.

- [x] **SETTINGS-005 - Negotiate per-session hardware backend selection.**
  Linked Android/runtime task. Validate immutable hardwareBackend, require native
  revision1, preserve seek/quality options and verify actual hardware/backend
  before returning a playable session. Auto/old clients unchanged; normal manager
  installation only, no shared INI or stock Core changes. Qualify affected tests.
  Completed2026-11-26: validated optional backend revision and immutable pin,
  old-wrapper/conflict refusals, full native/provider tests and12actual QSV/
  VAAPI Legacy/responsive output/seek/quality rows pass. Normal manager232
  wrapper1e3eddf6/99matching Java entries preserve stock20/INI/engines.
  Non-Pro115/e0d85ea1 passes4Direct/HLS routes/8seeks/2FF, independent HDMI,
  controls/reset and2AMF refusals.210prefs/CC/power restored; final activity/
  provider0. Compact artifacts/results/SETTINGS-005 and linked Android report
  own exact scope/retirement; no Core/175/Windows/vendor-wide/publication claim.

- [x] **FIXED-002 - Deliver and qualify the recording-seek caption-header fix.**
  Complete2026-11-26, linked Android/runtime FIXED-002. Normal manager111501
  installs wrapper349452c7 with unchanged Java99entries/ec96a781, engines and
  default/live INI. Retiring-UI guard aborts safely; subsequent independent
  recording/UI/client0 allows one232 restart, protected stock20 unchanged.
  Non-Pro11routes/33reported-source seeks plus remote FF and HLS caption/motion/
  audio and IJK motion/audio HDMI pass.210prefs/CC/power restored, final sessions/
  activity0. Results/INSTALL.json and Android compact validation own exact limits.
  No Pro/Windows physical PASS,175/Core/original FFmpeg/publication change or
  guessed per-client original-stock routing claim.

- [x] **MIM-PROBE-001 - Integrate and qualify TS discovery runtime correction.**
  Parent Android FIXED-001; runtime owns the isolated90kFPS/VAAPI error24 cause.
  Old/current output API both reproduce; video-only tests with adequate analysis
  succeed. Deliver rebuilt wrapper through normal manager, preserve stock20,
  engines/live INI and all existing clients. Verify actual VAAPI output on the
  reported recording, every requested Fixed processing route and truthful
  failure behavior. No global backend/software workaround or publication.

**Completion2026-11-26 supersedes the archived pending wording.** Normal
manager232 loads tested Javaec96a781/wrappercc794701, stock20/INI/engines
unchanged. Native failed-before/mapping/QSV/caption/raw-input/owned-stop and
13installed old/current API/output/policy/isolation/refusal rows pass. Android
115/92df378a passes18supported routes, actual Source6 QSV/software controls,
two explicit failures, seven compatibility rows and HLS session/default A/V.
All210prefs/power/CC restored and final activity/owned sessions0. Written
reproduction/provider API and compact Android validation retained; reviewed
raw retired recoverably. No Windows runtime/all-vendor/Pro/Core/publication claim.

### MIM-OUTPUT-001 completion - 2026-11-25

Normal-manager232 output/policy and affected Non-Pro consumer qualification
complete; full Java/CPU/native/installed API regressions pass.99installed
class/resource entries match tested sources; stock20/INI/engines preserved.
See artifacts/results/MIM-OUTPUT-001/RESULT.md and Android SETTINGS-003 result.
Initial502 and brief HEVC repeat are unproven observations, not claimed fixed.

- [x] **MIM-OUTPUT-001 - Per-session output/encoder policy; stock routing separately deferred.**
  Authorized dependency of Android SETTINGS-003/DIAG-014. Development Java
  0.1.36.20261125.230424/JAR5305664c and updated native wrapper are normal-manager
  installed on232; protected20/engines/INI unchanged. Full local tests and actual
  software/QSV/concurrent-isolation/seek/Source AC3/negative/legacy API rows pass.
  First startup502 remains unproven, not called fixed. Android affected physical
  software/QSV/HEVC/status/Pull gates pass; see SETTINGS-003 result. True-stock routing is now deferred MIM-STOCK-001 by user
  decision; MKV/DVD MIM segmentation is explicitly unsupported, not ignored.
  Existing Direct API previously supplied bitrate/deinterlace
  but not the full requested resolution/FPS/audio/container/remux contract;
  launcher existence/MIM passthrough alone does not prove original-stock engine
  execution. Add explicit optional capability negotiation and strict validated
  per-session fields; preserve omitted-field behavior and older clients.
  Stock must route via MIM to the unchanged original stock FFmpeg, with direct
  original-stock fallback when MIM is absent. Do not use a global switch or
  classify the modern separate engine's software mode as stock. Direct Copy
  may change container/remux but never audio/video encoding. Transcode exposes
  supported output controls and Maximum, not Minimum; HLS exposes supported
  output controls plus its adjustment range. Qualify actual container/player/
  caption compatibility; unsupported combinations must be explicit, not ignored.
  Enforce Server Default / Prefer Hardware / Software Only / Hardware Only
  for the exact owned transcode, including seek/quality replacement. Hardware
  Only refuses unsupported/unavailable hardware encoding without software or
  stock fallback. Never edit shared INI/Core/stock FFmpeg or other sessions.
  Audio Bitrate Use Source needs measurable codec-valid source bitrate or an
  explicit Auto fallback. Audio Codec Use Source retains the detected codec
  only when encoder/container/player support it; changes to bitrate/channels
  may require re-encoding, so Source is not synonymous with stream-copy.
  Unknown/incompatible codecs require an explicit compatible fallback or
  refusal, never a guessed codec. Retain AAC/128kbps client defaults. Return requested
  versus actual encoder/output and fallback reasons for shared consumers.
  Validate old/missing capability, policy failures, simultaneous-client
  isolation, replacement preservation, actual encoded output and affected
  Non-Pro/stock232 gates. Qualified scope is recorded in artifacts/results/MIM-OUTPUT-001/RESULT.md;
  no universal-platform or publication claim. Runtime policy is owned by the
  linked native task, not copied into this repository.

2026-11-25: Queue MIM-OUTPUT-001 as the owning provider dependency for Android
SETTINGS-003/DIAG-014. Requirements only; no implementation, server install,
INI/Core change or publication. Qualify the optional per-session contract
before affected consumer acceptance; completed unrelated matrices stay valid.

- [x] **MIM-WIN-001 dependency - Java8 Windows owned-process lifecycle.**
  Completed2026-11-24 to exact stock185/Java8u441 scope. ProcessHandle-only
  admission prevented HLS/DVD; a browser/client cannot supply the JVM's missing
  public process-tree capability. Additive owned-start API registers only the
  byte-verified native kill-on-close root launcher; Java8 destroyForcibly may
  target only that exact registered Process. Arbitrary-process refusal and
  Java9 behavior remain intact. Actual Java8 blocked-duplex stop37ms/no orphan,
  policy negatives/full plugin/package gates pass. Normal-manager0.1.35/
  MIM0.4.20/final Web loads; Chromium/WebKit recording-to-DVD/root/feature/
  chapter/Stop cleanup and Non-Pro native DVD pass.37stock files/INI unchanged.
  Runtime MIM-WIN-001 owns raw-input/device/claim fixes, remaining growing
  qualification and the separately diagnosed Portmaster kernel crash. No Core,
  Java/driver replacement, unrelated process control or publication.

- [x] **MIM-QSV-001 dependency - Package and commission runtime0.4.17.**
  Completed2026-11-24: normal-manager0.1.32 installed on stock232 after verified
  idle restart guard. JAR646a8db9 / MIMd2c042eb, engines/INI/stock20 unchanged.
  Runtime confines asyncdepth1 to Linux mapped system-memory H.264/captions;
  actual Non-Pro Media3/Legacy Exo sustained/repeated seek/Pause/Play/EOF and
  HDMI captions/picture pass. Focused compile/source/plugin/packages pass.
  Auto/sitefalse/settings restored. Adaptive/native/other-vendor guards pass;
  no unrelated matrix, publication or175/Windows install. Owning runtime
  `artifacts/results/MIM-QSV-001/RESULT.md` retains before/after evidence.

- [x] **REMOTE-004 - Integrate negotiated single-process bitrate adaptation.**
  Added2026-11-23 at user request; implementation underway2026-11-24UTC. Depends
  on runtime MIM-RATE-001; its E1 external QSV proof now passes on232:
  measured6->2->6Mbps in one
  encoder PID with clean HLS decode/timestamps; see sibling runtime
  artifacts/results/MIM-RATE-001/RESULT.md. This is NOT provider/client or
  NVENC/Windows/caption/network qualification. Optional Linux-QSV protocol,
  both client controls and shared settings self-test are implemented locally;
  final build/API/actual settings-test qualification remains pending. Reuse and
  extend the completed REMOTE-001 quality owner, not a duplicate producer/
  controller. Prefer same-process QSV/NVENC bitrate
  updates only after actual runtime capability and output-rate qualification.
  Expose session-local targets/immutable ceilings, bounded feedback/results,
  hysteresis/cooldown and gradual recovery shared by Web and Android. Keep
  selected transport separate from actual producer/encoder state; do not edit
  shared INI or claim resolution adaptation from a bitrate-only change.
  Preserve seek/STOP/source-generation fencing, captions and existing quality
  lineage; reconcile ambiguous results without blind delta replay. Unsupported,
  absent or failed runtime control retains the existing qualified bounded
  replacement/ordinary-playback fallback. No stock Core/FFmpeg changes, MCP
  playback dependency, mandatory Client Extension or permanent rendition ladder.
  Gate affected Java/API/lifecycle/capability negatives and plugin-manager
  packages before available stock-server/Web/Android physical continuity tests;
  show requested versus applied versus measured bitrate and buffered-segment
  delay. Preserve user-deferred Windows/device scopes and report qualification
  limits explicitly. User subsequently authorized implementation and testing;
  publication remains held.

  **Completion (supersedes earlier pending checkpoints):** Completed2026-11-24 to available Linux-QSV profile scope. Manager0.1.30/MIM0.4.16, settings test and Web/Non-Pro same-process consumers pass actual output/continuity; Java/API/optional/old/timeout/idempotency/lifecycle/package gates pass. All four supported Android HLS delegates pass reduction; Media3/legacy controlled-delivery reduction/recovery pass. Auto/sitefalse restored. Known classic-QSV rc139 remains unqualified, not hidden. Windows/NVENC/physical WAN scopes unchanged; publication held. Consumer HLS-003/WEB-124 and RATE-TEST-001 results retain exact evidence.

- [x] **RATE-TEST-001 - Settings-accessible runtime bitrate self-test.**
  Completed2026-11-24 on stock232 with normal-manager0.1.30/MIM0.4.16.
  Actual public settings invocation through MCP0.1.22 PASS67.548s:
  targets6000/2000/2500, measured6091.888/2016.281/2473.861kbps; same process,
  continuous60fps video clock and clean decode. Copied INI/owned scratch,
  default site switch false; active playback POST409 refusal verified.
  Initial diagnostic120fps inherited-VPP oracle failure corrected only in
  test settings. Java/measurement/HTTP/old-provider tests and both packages
  pass; generated STVI includes third action and bounded dashboard height.
  Web settings both-engine DOM pass; Android compiled consumer/physical
  adaptation remains HLS-003. No NVENC/Windows/audio/caption certification.
  `artifacts/results/RATE-TEST-001/RESULT.md` records exact scope/evidence.

- [x] **HLS-START-001 - Responsive Android HLS producer profile.** Parent
  Android HLS-002, completed development scope2026-11-21. New MIM capability
  gates explicit Transcode profile,1s subtitle-preserving segments, bounded
  completed-source6s read burst,20ms bounded readiness and policy/timing reply.
  Known writers override a false completed hint; unknown writers keep original
  hint/no burst. Legacy/Copy, INI, captions and seek/quality lineage preserved.
  Java8 build, full plugin local regression including profile HTTP/lifecycle/
  unknown/false-writer/old-wrapper negatives and final0.1.28 package validation
  PASS. No Core/server mutation/install/publication or physical certification.
  Compact artifacts/results/HLS-START-001/RESULT.md; paired MIM0.4.15.

- [x] **MIM-STDIN-001 — Package/commission raw-pipe EOF preservation.** Required
  Reconciled2026-11-20: Linux dependency COMPLETE. Web WP08-006/WEB087 records six raw-EOF count/hash regressions, unchanged engines, normal-manager0.1.25, actual one-picture/feature/root/Stop/captions. Android GATE-001/revision502 qualifies affected Non-Pro classic Fixed; later0.1.27/MIM0.4.14 acceptance verifies teardown/stock integrity. Physical Windows remains separately DEFERRED.

  Original specification and dated checkpoints (historical; pending wording
  below is superseded only within the scoped closure above):
  by Web WP08-006/WEB085. Runtime0.4.13 drains Linux buffered stdin before EOF;
  real stock still DVD18432bytes loses video in current MIM, while real FFmpeg
  works. Synthetic1025→1024 regression proves cause. Package0.1.25 via normal
  SageTV manager, preserve INI/engine/probe/stock hashes and qualify actual
  one-picture/menu/feature/captions/ordinary legacy Fixed/teardown only. Existing
  Direct/preview APIs unchanged; no broad unrelated matrix, Core replacement,
  public release or new Windows physical claim. Runtime task owns source fix.

- [x] **REMOTE-003 - Optional source-owned scrub previews (Android
  Reconciled2026-11-20: Available Linux provider/consumer scope COMPLETE. REMOTE-003/PROGRESS.md, Web053/BROWSER_ACCEPTANCE.md and Android EXPERIENCE-003 ledger prove cache/image/expiry/cancellation, source coexistence and both browser engines/affected Non-Pro backends with restoration. WEB023 now closes its commissioned-phone scope. Windows and Android EXPERIENCE-002 physical WAN remain separate.

  Original specification and dated checkpoints (historical; pending wording
  below is superseded only within the scoped closure above):
  EXPERIENCE-003 / Web053).** Browser viewed-frame cache cannot supply unseen
  positions to Android/native STV. Stock GenerateThumbnail is a synchronous
  blocking call with no cancellation contract; do not add an unbounded Core
  worker. Reuse this plugin's authorized source/session and existing MIM
  thumbnail passthrough with strict opt-in/bounds, one short job, byte/entry
  limits, source/tool identity invalidation and teardown cancellation. Do not
  launch another playback stream, alter INI/Core, accept arbitrary source/output
  paths or advertise unsupported platforms/providers. Version the optional
  result and consume it without replacing existing STV/Comskip/chapter controls;
  unavailable previews preserve native playback. Local timeout/capacity/stale/
  invalidation tests precede normal-manager and affected stock232/Non-Pro/Web
  gates. Windows physical remains deferred.
  Development24 is manager-loaded on unchanged stock232. Java8/job/cache/
  HTTP/provider tests PASS;002136Z real image/cache/independent40s/10s reference/
  teardown/120s expiry sub-gates PASS with no playback producer, final zero
  activity/leases/stock20 verified. Android115/8f consumer/coexistence passes
  Media3/legacy/Copy/GSY/native-off Non-Pro/Linux rows; Web013345 consumer is
  installed for actual Chromium/WebKit qualification. No parent closure
  from provider results. Results/REMOTE-003/PROGRESS.md is authoritative.

- [x] **REMOTE-001 - Shared session-only Direct quality contract.** Parent:
  Reconciled2026-11-20: Linux shared provider-contract scope COMPLETE. REMOTE-001/PROGRESS.md proves API/admission/abort/lineage/seek/ceiling/cooldown and exact producer hardware attribution. Android EXPERIENCE-002/revisions487..491 prove rendered handoff/down/up/captions/failure/fallback; Web052/105 and WEB023 prove their own browser/phone scope. Real/unknown adaptive writers remain safely refused. Android physical WAN, Windows and seamless/all-source certification remain separate.

  Original specification and dated checkpoints (historical; pending wording
  below is superseded only within the scoped closure above):
  Android EXPERIENCE-002/004/005 and Web052 shared ownership. Existing Direct
  API fixes its bitrate at6000k and exposes no safe session-only reduction;
  a client cannot change that producer without editing shared INI or creating
  an unrelated producer. Add explicitly advertised optional revision1 quality
  operation on the existing exact session token; preserve source/active hint,
  deinterlace/caption ownership and settings, reject Copy/upshifts/stale tokens,
  serialize replacement ownership and bound reductions/cooldown. Existing
  start/restart callers retain defaults. Gate focused Java/HTTP, stock hashes,
  manager install and affected Non-Pro Direct/caption/fallback rows. Do not
  depend on Web Client/MCP or modify stock Core/runtime engines.
  Latest user2026-11-15 permits temporary two-stream overlap for a MIM-owned
  handoff, superseding the earlier stop-before-start constraint. No permanent
  rendition ladder: reserve one bounded pending replacement, preserve old until
  exact client presentation acknowledgement, abort/timeout only the candidate,
  capacity-refuse safely and cancel on user seek/STOP/source change. Keep
  revision1 compatibility; negotiate the new handoff separately. Investigate
  existing Placeshifter videorateadapt as a one-encoder alternative: prove
  actual encoder output-rate change before advertising support; command
  acceptance/AVCodecContext mutation alone is not proof for every GPU encoder.
  Revision1 remains downshift-only, not certified two-way/seamless adaptation.
  2026-11-15: manager-loaded18 on stock232 advertises revision1; seven real
  production-API start/reduce/seek/cooldown/Copy/teardown rows PASS, VAAPI hardware
  decode/encode and unchanged INI/engines/stock hashes. Compact results/REMOTE-
  001/PROGRESS.md; visible captions/Android consumer/device acceptance still open.
  New manager19/handoff1 five API lifecycle rows PASS20261115T160422Z,
  SYNTHETIC presented ACK only. Regression failed-start/timeout/capacity/seek/
  STOP/in-flight cancellation and deterministic package checks pass. Actual
  client presentation/caption continuity and independent per-producer hardware
  attribution during overlap remain open; do not close parent from provider
  receipts.20 stock hashes/INI/engines unchanged; no publication.
  Android consumer race review requires optional qualitySeekRevision1: an
  explicit seek must resolve old-vs-committed candidate atomically in this
  existing owner. Client-only token guessing, delayed UI or blind seek replay
  cannot cover both outcomes. Candidate20 adds exact lineage pending/committed/
  expired/foreign/STOP guards. Complete build/service/HTTP, deterministic package,
  normal-manager deployment/restart and seven actual API rows175657Z PASS;
  runtime20 advertises qualitySeek1, stock20/INI/engines unchanged. ACK remains
  synthetic, not Android presentation. Actual Non-Pro115 manual quality fails
  published-reserve readiness while original plays; client preroll correction
  and affected presentation/caption/control/fallback gates remain open.
  Candidate21 follows independent visual failure: Android frame ACK/clock gates
  pass but burned picture resets. Isolated active=false42s frame42.042 vs
  active=true frame0 proves stale active hint changes producer output. Existing
  public SageTV writer check corrects only proven completed sources; unknown/
  actual writers preserve follow and refuse new unqualified adaptive handoff.
  No client-only reliable writer classification exists. Gate normal-manager21,
  actual content/timeline/captions and affected backends before acceptance.
  21 is now manager-loaded, JAR432cdb12, stock20/INI/engines unchanged;
  eight real API184850Z rows pass with synthetic ACK only. Actual Non-Pro115
  APK82ceb4ef completed-file handoff6000->4200/correct burned content/readable
  CEA/42s seek retaining quality/pause passes Media3/legacy/both GSY. Owning
  Android results/EXPERIENCE-002/PROGRESS.md records exact scope/settings and
  superseded false receipts. Remaining failure/supersession/fallback/network/
  two-way/independent GPU-overlap acceptance stays open; real/unknown writer
  adaptive handoff safely refused, not certified. No publication.
  Candidate22 extends the existing owner with explicitly negotiated initial
  bitrate/immutable ceiling and gradual recovery (<=25%, explicit recovery=true,
  shared cooldown/two-attempt budget). Legacy reduction remains unchanged.
  Exact producer PID is required for execution proof during overlap; missing
  evidence stays unknown. Local tests/build and normal-manager deployment/
  affected Android two-way/failure/network gates continue, not parent closure.

- [x] **STOCK-DVD-001 - Stock-only DVD stream service (parent VCE-003).**
  Reconciled2026-11-20: Linux service COMPLETE, matching its existing checked Linux qualification and VCE-003/VCE-014 compact reports. Only the separately deferred Windows platform gate remains, not active Linux implementation. No new runtime/certification claim.

  Original specification and dated checkpoints (historical; pending wording
  below is superseded only within the scoped closure above):
  Extract the existing bounded FFmpeg-owned finite-segment service from its
  optional modified-Core SPI adapter. Ordinary stock Core must load the service
  and status route without that absent SPI; retain the old thin provider for
  historical compatible Core. No duplicated runtime/process/INI policy. Gate
  stock-only linkage, queues/close/error/finite output and real owned Copy/
  Transcode/native fallback through Extension on stock232/Non-Pro. Engines stay
  MIM0.4.12; development candidates remain unpublished. Windows qualification
  is DEFERRED by latest user direction; historical completed Windows gates
  above do not qualify this new owned-DVD path.
  2026-11-10: Copy/Transcode starts and forward seek reach HDMI on stock232;
  GPU Transcode reports full_gpu. New child-exit7 regression first failed
  (EOF incorrectly complete), bounded process-exit correction now passes the
  local suite and loaded0.1.10. Media3 Transcode/Exo Copy feature-Off fallback
  physically pass with client03. Current subtitle gate proves a provider-owned
  ordinal bug: canonical VOB discovers0x21 before0x20; generic0:s? reverses
  authored English/Spanish after remux/DVB conversion. Original IDs/languages
  are absent downstream (both DVB tracks und), so a client cannot infer the
  lost identity.0.1.11 maps fixed optional physical0x20..0x3f in order; focused
  stock-JAR/package/local FFmpeg probe pass. Actual manager deployment and
  physical authored language/bitmap retests PASS to compact VCE-003 scope.
  Genuine process failure/Standard Disable/re-enable/fresh disabled-provider
  Native acceptance now pass with loaded1.13/f179a083, not only feature-Off.
  Linux scope COMPLETE; only Windows platform qualification remains DEFERRED.

- [x] **MIM-PIPE-002 — Commission paired raw-duplex fix** (Web097),2026-11-19.
  FFmpeg0.1.27/MIM0.4.14 installed through normal manager39001 and independently
  guarded stock232 restart171009. JARdd1fc8e0/wrapper8fc256aa/INI/four engines/
  stock20 verified212149. Real WTTW fullGPU growth→natural end194346960s/
  28640phoneframes/exit0/ENDLIST/ownedcleanup, CBS494s, one-picture4/DVD20s/
  originalUK5 and deterministic duplex/EOF6/control/media/packages pass.
  Exact original84256 tail absent; do not claim original-stall cause proved.
  Source runtime owns correction; Windows builds/CLI only, physical deferred.
  Compact sibling Web artifacts/results/WEB-097/RUNTIME_ACCEPTANCE.md retains
  exact evidence; no stock Core/INI/engine/175/publication change.

- [x] **MIM-PROC-001 - Share owned-process teardown with Web WEB-097**
  (Linux owning-plugin scope,2026-11-19). Physical JVM trace proves full-stdin
  Process.destroy/close monitor deadlock; browser events cannot release it.
  Versioned Process-only facade reuses existing OwnedProcessStop, no arbitrary
  PID API, duplicate kill code, Core patch or MCP production dependency.
  Java8 linkage/missing-provider refusal, blocked-duplex bounded stop,
  unrelated preservation and DVD close pass. Web retains unconfirmed Process,
  refuses overlap and clears only verified retirement; negative tests pass.
  Normal manager0.1.26 then0.1.27/JARdd1fc8e0 and Web154016 consumer loaded
  on stock232 with20stock/INI/engines unchanged. Actual phone CBS natural EOF/
  Stop/owned removal, one-picture4rows, ALADDIN20s/pixels/clock/Stop and UK
  captions5rows pass on0.1.27/MIM0.4.14. Web consumer update174337 retains the
  same facade; clean194inputs/12commands and focused HLS10/stream17/quality4/
  recovery11/playback92 pass. Compact owning Web artifacts/results/WEB-097/
  RUNTIME_ACCEPTANCE.md and LOCAL_LIFECYCLE.md retain proof/limitations.
  Original long-encode stall causality remains WEB097, not falsely closed;
  no new physical Windows or full unrelated device-matrix claim.

- [x] **REMOTE-002 - Completed-source duration-probe reuse (Android
  EXPERIENCE-005 / Web045).** Development23 normal-manager installed/loaded on
  stock232; JAR879c0900, stock20/INI/engines unchanged.32entry memory cache
  requires strict completed-writer truth and source/tool file identity, size,
  mtime/creation; unknown/live/identity-less/failure bypass, mutation/LRU/
  concurrency/clear-generation tests PASS. Actual232821Z API miss42s ->hit42s,
  hit out-of-range999999 clamped86016ms, zero start not_needed; final0activity/
  Direct. Exact Non-Pro25/c90 Media3232910Z and legacy233115Z actual42s output,
  seekPending=false/pause/resume/current traces/readable42/44/46s captions at
  burn46.813s PASS.136prefs/CC/power restored, final0activity. API time2125ms
  miss versus1813ms hit is an isolated observation, not a universal speedup.
  Linux scope complete; Windows physical remains deferred. Results/REMOTE-002/
  PROGRESS.md records hashes, restart guards, scoped evidence and cleanup.

- [x] **DVD-SPU-002 - Sparse SPU identity (2026-11-10; parent VCE-014).**
  Manager-loaded0.1.17 on stock232/Non-Pro: actual0x20/0x22 inventory, bounded
  per-job5s/8MB probe and direct stderr preserve post-seek Spanish/full_gpu;
  Copy mux renumbering is consumed by revision3 client-only remap. PAL controls,
  real child failure/Standard Disable/old-client Native fallback pass. Public
  owned ProcessHandle fixes proven Java11 pipe-close deadlock; blocked-pipes
  regression passes, Java8 optional conversion safely declines. Shared INI,
  MIM0.4.12 engines/Core untouched. See Extension results/VCE-014/RESULT.md.
  Original settings/power restored; Windows physical DVD remains DEFERRED.

- [x] **STOCK-DVD-001 Linux qualification (2026-11-10; parent VCE-003).**
  Stock-only service loads without optional Core SPI; provider owns processes/
  queues/INI.1.13/f179a083 from actual stock232 manager, engines0.4.12 unchanged.
  Stock-JAR unit/build/deterministic packaging, finite-output/exit7/full-queue
  close/stopped-provider/atomic child lifecycle tests pass. Physical Copy/
  full_gpu Transcode seek/pause/subtitle identity, Standard Disable, exact real
  child4 failure -> Native A/V/HDMI and fresh disabled-provider Native pass.
  Public114 no-ack client starts no transform. All borrowed settings restored,
  final0recordings/UIs/clients/stock hashes/no DVD process. Compact Extension
  VCE-003 report owns versions/captures/numeric evidence/format limits.
  Windows DEFERRED, not a pass; no Core/stock FFmpeg replacement or publication.

- [x] **STOCK-CEA-001 - Stop caption-tap loss on stock232 (2026-11-09;
  parent STOCK-005).** Proven15795 loopback drops in one run, not an Android
  text-decoder/fixture assumption. Remove per-datagram FUSE stat/locks with
  immediate initial claim discovery and monotonic200ms active checks. Unit/
  stock-JAR/session/STVI/launcher/package gates pass. Real manager0.1.8 and
  guarded restart21:48:06UTC preserve Core/stock FFmpeg/INI/MIM0.4.12. Both2s
  and500ms fixtures now show readable HDMI text, normal CC state cycling,
  FF/REW caption recovery1048/1033ms and pause/resume. Socket/kernel drops0
  across161117 observed datagrams. DVB/Teletext parsers/selection are unchanged;
  their completed affected parent gates are retained. Compact evidence:
  artifacts/results/STOCK-CEA-001/RESULT.md. Public0.1.6 stays unchanged.
- [x] **STOCK-MAP-001 - Deliver MIM-MAP-001 through the stock manager
  (2026-11-09; parent container STOCK-005).** Local unpublished0.1.7 pairs
  wrapper0.4.12, unchanged engine/probe pairs and protected stock Core/FFmpeg.
  Stock-JAR Java8/JDK11 session/caption/recovery/launcher/STVI and deterministic
  paired package tests pass. Real manager installs Standard0.1.7, guarded
  restart20:15:58UTC loads it; separate STVI0.1.7 update returns Done-OK without
  another JVM restart. INI retained, listener restored on after negative test.
  Non-Pro25 actual unmapped H.264 classic Fixed/DVB, endpoint-off Direct request
  => unavailable_stock_fixed, and positive Direct VAAPI transcode/DVB seek/
  pause pass. Explicit-map regression/generated MPEG-2 fallback retained.
  HDMI shows real video/readable DVB; parent compact STOCK-005 report records
  exact runs/hashes. No public asset/tag mutation or Windows physical claim.

- [x] **PLUGIN-RENAME-001 (2026-10-21):** Canonical FFmpeg-Plugin repository
  and beta0.1.6 published at e07a7b9; exact-source CI39653287756 passed.
  Stock-JAR Java8/JDK11, pinned stock-STV, recovery/session/caption/launcher,
  source and Windows bridge checks pass. Two complete builds match all ten
  assets; independent public downloads match GitHub/local SHA256 and every
  manifest dependency MD5. Canonical checksums remain output/packages/SHA256SUMS
  and the public release. Four Standard/STVi catalog entries submitted in
  OpenSageTV/sagetv-plugin-repo#131 (merge pending, not catalog availability).
  Installed identities/settings and exact MIM0.4.11 remain unchanged; no
  playback changes, server restart or new physical qualification claimed.

- [x] **PLUGIN-RELEASE-001 - Publish approved beta0.1.5 and catalog update.**
  Closed2026-10-09: Linux/Windows Standard/STVi packages paired with MIM0.4.11;
  stock-JAR Java8/JDK11 affected recovery/session/HTTP/caption/launcher/STVi and
  deterministic packaging pass. Release68fbbe4e0dcb21e3c8b13f0c41afb9166cff94e9
  has green CI; all10 public assets downloaded/GitHub SHA256 verified. Every
  package MD5 matches five changed catalog entries. PR127 OPEN/MERGEABLE at
  OpenSageTV/sagetv-plugin-repo; submission is not merged/live availability.
  Existing physical evidence/500ms stress/Windows limits retained; no server
  restart or stock file change. Compact workspace PLUGIN-RELEASE-001 evidence;
  completed staging retires recoverably, canonical packages remain. Follow-up
  documentation does not rewrite the release tag or rebuild runtime.

- 2026-10-09 pre-commit publication review:0.1.5 Java8/JDK11 affected suites,
  stock linkage/STVi/launchers and Linux/Windows manifests paired with0.4.11
  pass. Initial concurrent-build2s HTTP timeout does not recur in the complete
  unchanged JDK11 repeat. Public verification/catalog submission pending;
  no completed active checkoffs, workspace publication priority reviewed.

- 2026-10-08 pre-commit source-sync review: stock-JAR Java8 recovery/identity/
  ticket/HTTP/session/caption/launcher tests and source validation pass. Preserve
  MIM-DIRECT-005 per-device scope and explicit caption limits; no new paired
  runtime or catalog release under Android RELEASE-001. Completed entries
  remain ledger-only and workspace execution order reviewed305.

- [x] **MIM-DIRECT-005 qualified closure,2026-10-08.** Historical staged
  notes below are superseded by integrated production recovery qualification.
  Android DEVICE-002/TABLET-MIM-001/GSY-CAP-001 pass their supported scope on
  stock175 first and GPU232. Fresh Watch -> actual new video -> final Seek;
  never claim atomic Watch or replay ambiguous mutations. Current FFplugin
  efe2bb7b/CoreMCP6fff42f0/MIM6e80a2d9 and APKc62911ae commissioning is recorded
  in Android artifacts/results/DEVICE-002/owned-watch-recovery.json.
  Both GSY real-failure61.328/64.402s, owned readable2s86.354/77.837s and
  unavailable69.333/68.573s pass. Media3/legacy, latest nonzero intent,
  playing/paused public boundary, real canceled Watch409 and false/old/untyped
  MIM feature guards pass; zero jobs/contexts and stock file hashes intact.
 232 fresh VAAPI hardware decode+encode confirmed; GPU load unmeasured.
 175500ms CEA visual stress remains malformed, not a sustained-readability PASS;
 2s control readable. Exact prefs/power/borrowed captionfalse restored and
  temporary fixture/import retired. Completed raw recoverable in rootdeleteme.
  No Core/private events, normal runtime MCP dependency, canonical new Windows
  package or publication. Paired release packages retain their existing gate.

- [x] **MIM-DIRECT-005 - Stock-compatible watch recovery for MPEG-2-less
  owned-Transcode clients.** Dependency of Android TABLET-MIM-001/DEVICE-002.
  Safe ordinary Fixed is verified, but full owned Transcode is not supported
  on SM-P610. Prove a bounded optional plugin-owned recovery transaction through
  public api/apiUI only: capture the exact client's typed current MediaFile,
  watch/paused state and coordinate before disconnect; restore only that same
  commissioned context/media on a fresh ordinary Fixed connection. Reject
  expired, canceled, mismatched, ambiguous or superseded tickets and avoid
  duplicate Watch/Seek. No normal runtime MCP dependency, Core/private event
  change, arbitrary source path or change to older clients.
  Source review2026-10-08: MiniPlayer.java793-807 ties Pull to container and
  advertised native video/audio support. Non-DVD GetMediaTime is airing/wall-
  clock based; GetRawMediaTime is current-file-segment-relative. Do not
  interchange these coordinates. GetUIContextNames/apiUI, GetCurrentMediaFile,
  Watch, Seek and Pause are the public boundary to prove. Core MCP already
  exposes both clocks for testing; no test-only Core change is required.
  Current revision301: recovery is integrated/advertised and deployed only as
  a candidate on175/232; stock Core/root FFmpeg hashes remain unchanged.
  Missing/false/untyped MIM ownedDirectStreams refuses Direct safely. Stock175
  double-startup-failure68.390s passes fresh H.264 A/V/final Seek/visible generated
  frame. Normal owned78.483s passes A/V, FF/REW and pause/resume after Android
  moved HTTP outside its UI progress lock; picture/caption and232 GPU remain.
  Direct-only real audio-only fallback still failed134.299s, so that track
  trigger is under affected qualification, not a full recovery PASS. Gate invalid/
  replayed tickets and older/missing plugin before negotiated Android enablement.
  Physically prove actual owned H.264/readable captions, seeks/pause/STOP and
  forced creation/replacement failure -> real ordinary Fixed output, preserved
  settings/identity and zero orphan producers. Stock175 first (CPU/no-GPU),232
  for actual GPU decode/encode. Do not repeat unrelated completed matrices.
  First stage implemented locally: DirectWatchSnapshot captures only an exact,
  unique12-hex MiniClient context, typed MediaFile/ID, distinct absolute/raw
  clocks and actual playing value. Reject loading/DVD/missing clocks/API
  failures and observed source/context replacement. Snapshot capture performs
  no Watch/Seek/Pause and is not wired to production negotiation. Compile against stock
  JARd76ded98 at Java8 bytecode level; deterministic tests pass on JDK8/11/17
  and script syntax passes. Production HTTP wiring, client fresh-session
  integration and forced-failure physical gates remain. Core MCP175
  discovery confirms the existing test bridge; no server binaries/configuration/
  service changed. No atomic Watch guarantee or full runtime support claimed.

MIM-DIRECT-005 ticket custody sub-stage is also implemented: at most4
server-local snapshots,120s monotonic leases, opaque handles, exact context/
media/intent matching, one-use claim, cancellation, newer-intent supersession
and fail-closed clock regression. Deterministic tests pass on JDK8/11/17 and
all plugin Java compiles against stock API/Java8 in isolated staging. No
production endpoint/restore yet. Claim is custody transfer, not atomic playback
proof; cancellation after claim/latest intent guards each staged API call.
Core review confirms time/state reads cross the decoder/socket: never call
settled-player capture synchronously from OPENURL/SEEK/replacement.
Initial-failure source/intent capture is now implemented without those reads:
exact current UI MediaFile must match the library-resolved typed source, with
single-segment/non-DVD guards, explicit requested playing/relative target,
overflow checks and a separate intent-vs-observation flag. Zero targets stay
zero. Source review verifies GetCurrentMediaFile directly reads currFile and
GetFileStartTime is global recording/file metadata; no decoder clock/state API
is called by captureIntent. Wrong source, replacement, multi-segment/DVD,
negative offset/overflow and no-decoder-query tests pass on JDK8/11/17. This
remains unexposed in production and cannot by itself prove restoration.
Coordinator plus injectable candidate HTTP routes now pass local stock-API
Java8 compilation/JDK8/11/17 tests. Pause waits until independently witnessed
replacement readiness: stock Watch returns an AsyncWatch task marker. Source,
context, cancel-after-claim/Pause, one-use Watch/Seek, expiry, closed listener
and old-constructor/no-route guards are tested. Typed source/path/clock stay
private. Existing production construction still supplies no recovery service,
capabilities do not advertise it, and no deployed JAR/client changed.
Stock175/tablet644596ae public Watch/Seek boundary passes91.843s playing and
98.834s paused with actual Exynos H.264 A/V, visible source PTS43.710/42.042
paused/46.947 resumed and15preferences/power restored. These are existing
MCP-controlled API proofs, not the candidate endpoint or automatic fallback
PASS. Stock Fixed resets the Android decoder epoch after FLUSH; independent
source-burned labels/public raw clock verify source position. Paused readiness
must await the fresh FLUSH, not accept the preceding player's clock.
Next: production recovery wiring and latest-intent-aware Android fresh-session
integration, then normal/forced-failure captions/control/cleanup gates on175
and GPU232. No enabled input capability or full owned-support claim yet.

- [x] MIM-DIRECT-005 staged restore/candidate HTTP/API-boundary sub-stage,
  2026-10-08: stock-API/Java8 compilation and JDK8/11/17 coordinator/HTTP guards
  pass, existing Direct HTTP regression passes. Pause is deferred until ready;
  cancel/new source blocks stale Seek, listener shutdown revokes late custody.
  Stock175/tablet public fresh Watch/42s Seek playing91.843s and paused98.834s
  have reviewed source labels and15prefs/exact power restoration. Parent open
  for Android integration/deployment/forced failure; no production route,
  negotiation, Core change, server restart, normal-runtime MCP dependency or
  full owned Transcode PASS. Compact report in Android DEVICE-002 results.

- [x] MIM-DIRECT-005 initial-failure capture sub-stage2026-10-08: read-only
  metadata/explicit intent uses exact UI current MediaFile/library identity,
  single-segment/non-DVD and separate coordinate/provenance checks; no decoder
  state/clock API calls. Zero target, mismatch/replacement, multi-segment,
  DVD, invalid offset/overflow tests pass on JDK8/11/17 against stock API.
  No HTTP exposure, input enablement, restore or physical fallback PASS yet.

- [x] MIM-DIRECT-005 ticket-custody sub-stage2026-10-08: capacity4, monotonic
 120s expiry, opaque exact owner/source/intent handles, one-use claim, cancel
  and newer-intent replacement pass deterministic JDK8/11/17 checks. Whole
  plugin source compile against stock API/Java8 passes in isolated staging.
  Coordinator/latest-intent-after-claim and no decoder reads at startup remain.

- [x] MIM-DIRECT-005 read-only snapshot sub-stage2026-10-08: stock API compile
  against Sage.jar d76ded981b9bc51e25b9cec821b6abeb771b46c2996dc45e453349b5e703fcb0
  and JDK8/11/17 deterministic exact-identity/coordinate/race/unavailable tests
  PASS. Source stays server-local/typed; no replay or public endpoint.
  Parent remains active for bounded ticket/cancellation/restore/physical proof.

- [x] **MIM-DIRECT-004 - Protect unfinished Direct segments during cleanup.**
  Dependency of Android DEVICE-003 / MINIMX-MIM-001. On232, a read-only
  open-file witness proves segment9 is unlinked before publication after a
  Copy seek; later M3U8 references the missing file and Android receives404
  media_not_ready. Cleanup must retire only old segments below the lowest
  published sequence, preserving newer writers, referenced files, retention
  grace and empty-playlist safety without platform-specific open-file probes.
  Focused Java session/HTTP and stock-plugin tests pass. Deploy only changed
  Direct-service classes on232 with recoverable backup and unchanged Core,
  runtime and INI; verify the original Copy seek/captions in both Exo families,
  Direct Transcode smoke and zero-orphan cleanup. Do not reopen unrelated
  completed legacy/device matrices or publish before required release gates.
  Closed2026-10-08: focused stock-Sage.jar plugin/session/HTTP/caption/launcher
  tests PASS. Minimal232 overlaye62bee77 changes only outer/Session class bytes;
  Core/stock FFmpeg/INI hashes unchanged, recoverable original backup retained.
  Original longer Copy Media3224.062s and legacy247.007s PASS:20s Off-On14
  new cues each, FF/REW5439/10571 and5937/11648ms, actual pause/resume/ownership.
  Provider18 listed/no missing/segment9 exists. Clean2s CEA Direct Transcode
  200.781s passes readable CC1 initial/post-seek/Off and controls with fresh
  VAAPI hardware decode+encode. CC2 blank is expected for one608channel/708svc1.
  Final APIs have zero caption/Direct sessions and no FFmpeg/MIM/transcoder
  process. All32 app prefs/server CC/power restored. Portable unit tests cover
  Windows semantics; this patch has no new physical Windows claim/publication.

- [x] **MIM-FIXED-003 - Stock and legacy compatibility matrix (2026-10-05).**
  Closed after the final physical legacy-extender row passed on a replacement
  HD200 against unmodified stock `.175`. MPEG-2/AC-3/CEA, generated H.264 codec
  transitions, authored-DVD menus/title/chapter/pause/audio/subpicture/return,
  STOP/Home reconnect, and a growing 5.1-to-7.1 transition retained advancing
  A/V and the same extender UI context. The optional plugin does not alter the
  HD200 path. UK H.264/AC-3 samples also remained stable; missing Teletext/DVB
  rendering is the proven 2010-era stock FFmpeg boundary, not a regression.
  The apparent shutdown regression was independently traced to Automatic
  Power Off 1.0.7 and ceased after the user removed that plugin. Earlier
  Android cross-player, missing/disabled/old/failed-plugin, Linux and Windows
  Copy/Transcode, completed/growing, codec/caption, seek/fallback/restart, and
  zero-orphan evidence completes the matrix. Stock `Sage.jar` was unchanged.
  Evidence: workspace `artifacts/mimfix003-hd200/RESULTS.md`.

- [x] **MIM-FIXED-003 stock-Windows lifecycle sub-gate (2026-10-05).** On
  unmodified stock Windows `.185` and non-Pro `.25`, Media3 Fixed/MIM Direct
  Transcode and Direct Copy each retained plugin-owned HTTP playback through
  deterministic seek, FF/REW recovery, pause/play, repeated source start,
  Stop/exact rewatch, and crash checks. Transcode delivered hardware H.264 and
  AC-3; Copy preserved hardware MPEG-2 and AC-3. A real `SageTV64` restart
  terminated the active Direct session; the API returned `ready` with zero
  sessions, and a fresh post-restart strict Direct Transcode session again
  reached sustained A/V. Final API and process checks found zero caption/Direct
  sessions and no launcher, MIM, or FFmpeg process. The service-account
  persistent `V:` mapping survived restart, and all 110 Android settings plus
  sleep policy were restored. Existing Windows QSV/software, CEA/Teletext/DVB,
  and post-seek caption evidence was retained rather than rerun. Stock
  `Sage.jar` was unchanged; no commit or publication occurred.

- [x] **MIM-FIXED-003 caption-after-seek sub-gate (2026-10-03).** Equal-duration
  0.5-second/2-second generated CEA-608 fixtures were compared on stock
  `.175` Pull, stock Windows `.185` Direct, and Vibe `.232` Direct with non-Pro
  `.25`. After FF, the 2-second Direct cue rows visibly read 30/32/34 at
  video ~35 seconds on both Windows and Linux; the fast fixture also displays
  correctly spelled text, though individual stills may hit short gaps. Linux
  Direct's malformed rows correlated with missing caption pairs from its
  default ~208 KiB loopback UDP receive queue. A bounded 4 MiB receive request
  restored complete raw records; a decode-order cursor fix prevents skipping
  future-PTS records. `dev.cmd test` passes, including deterministic cursor
  coverage. A minimal class overlay, not a published plugin build, remains
  installed on `.232` with its original JAR recoverable; `.185` and `.175`
  binaries stayed unchanged. Temporary fixture imports/files were removed and
  rescanned. The parent matrix remains open.


### Archived completed checklist items (2026-09-30)

These completed items were moved from active task sections immediately
before commit. Stable IDs, acceptance evidence, and source context are
preserved; active sections contain unchecked work only.

#### From `# OpenSageTV Vibe FFmpeg Plugin tasks`

- [x] **MIM-FIXED-001 - Stock-compatible caption side channel.** Extend the
  Standard plugin and MIM session boundary without modifying `Sage.jar` so an
  opted-in Vibe Android Fixed session can obtain synchronized CEA-608/708 data
  extracted from the original compressed video while the primary video uses
  full hardware decode/deinterlace/encode. Use LAN-scoped access with bounded,
  opaque session identifiers; expose capability, caption, clock/status, and teardown endpoints;
  never expose media paths or credentials; and leave the established single
  SageTV Fixed output unchanged for every older client. Absence, old version,
  endpoint failure, caption failure, or MIM failure must automatically retain
  ordinary stock Fixed playback. Prove CEA Off/On, seek, pause/resume, source
  replacement, live/growing input, teardown, and no orphan processes on an
  unmodified stock server before enabling Auto selection.

- [x] **MIM-FIXED-002 - Optional MIM Direct playback transport.** After the
  caption-only side channel passes, add a separately selectable Standard-plugin
  transport in which the plugin owns the MIM transcode session and exposes
  synchronized media, caption/subtitle, status, seek, reconnect, and teardown
  endpoints to Vibe Android. Preserve SageTV UI, OSD, watched state, and control
  authority; require explicit capability/version negotiation; bind every
  request to the active client/media session; and provide two explicit output
  policies: `Direct Copy`, which performs no video/audio decode or encode and
  only remuxes when the negotiated wire container requires it, and `Direct
  Transcode`, with bounded full-GPU -> GPU-encode/software-decode -> software
  fallback. Direct Copy must preserve original video, audio, CEA, Teletext,
  DVB, language, and timing metadata; an incompatible copy contract must be
  reported and fall back rather than silently transcoding unless the user
  explicitly selected an Auto policy that permits it. Do not patch Core or add
  private MiniClient events. Missing/failed support must fall back to ordinary
  SageTV Fixed without interrupting playback.


#### From `# OpenSageTV Vibe FFmpeg Plugin tasks`

Parent context: `- [ ] **MIM-FIXED-003 - Stock and legacy compatibility matrix.** Validate both`

  - [x] Prove Direct Transcode deinterlacing Off uses full-GPU VAAPI on Linux
    and full-GPU QSV on Windows, with physical non-Pro startup, seek,
    pause/resume, hardware-client decode, STV CEA callback, teardown, and
    zero-orphan evidence. Linux Auto/On also use full-GPU VAAPI; Windows
    Auto/On truthfully report the Haswell QSV VPP mixed fallback.

  - [x] Prove Linux active/growing Direct Transcode startup, bounded live-edge
    seek, server-owned REW/FF recovery, and two channel transitions on non-Pro
    `.25` / `.232`, with retained ownership, clean teardown, and all 103
    settings restored.

The explicitly approved v0.1.3 GitHub prerelease is published with all four
verified plugin/runtime packages. Version 0.1.4 packages the completed
active/growing Direct-session correction and is pending publication. The
SageTV catalog update is submitted in OpenSageTV/sagetv-plugin-repo pull
request 126. MIM-FIXED-003 is complete; the final legacy-extender evidence is
recorded in the checklist ledger above.
