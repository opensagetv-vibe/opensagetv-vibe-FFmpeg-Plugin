# Changelog

## 0.1.45 beta - versioned stock transcoder preservation

- Windows keeps `SageTVTranscoder.original.exe` and immutable
  `SageTVTranscoder.<VERSION>.exe` backups beside the active bridge, rotates
  them when SageTV replaces its transcoder, and restores the latest original
  when the plugin is disabled or uninstalled. A same-version binary change is
  disambiguated by its hash; a missing pre-plugin original is never fabricated.
- Linux leaves stock `ffmpeg` untouched while keeping `ffmpeg.original` and
  `ffmpeg.<VERSION>` snapshots. Its bridges can use the preserved copy if the
  active stock file is absent.
- Stock-plugin-manager lifecycle tests passed on Windows `.185` and Linux
  `.232`: install, disable/enable, uninstall, and reinstall. On a fresh stock
  Windows installation, the exact original executable was restored on disable
  and uninstall. After SageTV Setup replaced the active launcher, the enabled
  plugin restored its bridge on the next SageTV startup. Stock `Sage.jar`
  remained unchanged. A prior installation that already lost the stock
  executable still requires the matching SageTV Setup repair or a verified
  backup; this plugin cannot recreate missing stock bytes.

## 0.1.44 beta - Windows disabled-MIM fallback (issue #1)

- Stage only the canonical Windows bridge in the System package. The Standard
  plugin saves an existing `SageTVTranscoder.exe` byte-for-byte before it
  installs its bridge. Disabled or missing MIM uses that preserved executable,
  not an assumed `ffmpeg.exe`.
- For a 0.1.43 install whose original was already overwritten, use the packaged
  `ffmpeg.real.exe` compatibility fallback and report that it is not stock via
  `health.fallback`. Recovering the exact original requires that installation's
  SageTV installer or a verified backup; no stock binary is fabricated.
- Refuse to overwrite a different preserved original. Keep MIM Job Object
  ownership, argument/exit propagation and Linux stock-FFmpeg behavior.

## 0.1.43 beta candidate — 2026-12-19

- Package the scoped MIM 0.4.51 Linux/Windows runtime and expose the selected
  VA-API rate-test result without changing stock SageTV Core or FFmpeg.
- Reuse confirmed completed-source probe metadata for Direct/HLS seeks and
  preserve the existing source/encoder/fallback guards.
- Signal HLS MPEG-TS segment discontinuity and preserve the original-video
  caption side channel. Installed affected Non-Pro and Chromium/WebKit checks
  retain their exact host/backend scope; other GPUs and native Safari are not
  inferred from those tests.

## Unreleased — measured VA-API rate qualification (2026-12-17)

- The optional settings test can explicitly qualify a usable Linux VA-API
  device with a bounded, packet-measured high/low/recovery run, then perform
  the normal isolated plugin test. The ordinary playback path never probes
  for sixty seconds or changes a global encoder setting.
- Installed private manager `.185`/RX5500 test passes same-process
  6004/2017/2493 kbps with strict decode. Web Chromium and WebKit clients
  negotiate in-place HLS adjustment and continue through seek/EOF. This is
  scoped hardware evidence, not a default-on or all-vendor claim.

## Unreleased — WSL D3D12 completed-file guard (2026-12-15)

- Rename the plugin UI setting label to a generic Mesa D3D12 completed-file
  EOF guard while retaining the existing INI key/default/opt-out for upgrades.
  Private manager `.21` bundles MIM0.4.43; stock `.185` UHD770 Web/Non-Pro
  full-GPU completed-file gates pass. No public release or other-vendor claim.

## Unreleased — HLS-CONTINUITY-001 (2026-12-12)

- Signal reset continuity counters when each Direct HLS MPEG-TS segment opens.
  Preserve broadcast subtitle maps, timestamps, cadence and continuous TS.
  Actual strict playlist/concatenation decoding and affected isolated Intel185
  Non-Pro/Chromium/WebKit A/V, captions, seeks and EOF pass. Stock Core/FFmpeg,
  engines and shared INI remain unchanged. No public release or other-host claim.

## 0.1.42 beta release preparation (2026-12-09)

- Consolidate optional continuous Transcoded Push, source audio controls,
  hardware encoder options and shared buffer-driven adaptation since0.1.36.
- Include MIM0.4.40 runtime dependencies and align reported provider/package
  versions to42. Preserve stock Core/FFmpeg, settings and safe missing-plugin
  fallback. Revalidated stock-JAR/native launcher/package gates pass.
- Existing Intel/NVIDIA/RX5500 physical matrices retain exact platform scope;
  experimental WSL Mesa qualification remains paused and is not bundled.

## 0.1.42 development — MIM40 growing-source seeks

- FFMPEG-WIN-004 now qualifies actual native Windows172 and dedicated WSL
  RTX2060 provider41/wrapper40 installs, settings diagnostics and affected
  consumers through the normal manager. Protected native37/Linux20 and INI
  survive installation; no engine/Core substitution or universal GPU claim.

- Package MIM40's bounded source-keyframe byte-window correction through the
  normal plugin manager. Provider JAR code remains41; no engine/Core/INI change.
  Independent source-frame reference, fresh Non-Pro/browser growing paths and
  final settings6002/2005/2486kbps/same encoder/decode pass on native RX5500.
  Later FFMPEG-WIN-004 physically qualifies returned172 native/WSL40 to its
  separate recorded scope; no universal GPU claim.

## 0.1.41 development — explicit Linux render device

- Expose MIM's existing Linux render-node setting in Hardware Setup and the
  public plugin configuration API. Canonical renderD128..255 only; existing
  default128 is preserved. Multi-GPU RX5500 commissioning uses129 instead of
  onboard Radeon128, without manual INI changes or a Core patch. Physical
  qualification is scoped complete in FFMPEG-AMD-LINUX-001/STOCK-013; not a
  universal AMD/VAAPI or other-platform PASS.

## 0.1.40 development — qualified WSL VAAPI rate control

- Negotiate the exact runtime-qualified RX5500/Mesa26.2.4/WSL profile, native
  CBR submission plus produced-progress receipts, existing bounds/owner/cooldown
  and fixed/switching fallback. Final portable settings output5964/1995/2493kbps,
  full Media3/legacy HLS/Push, focused GSY and Chrome/WebKit native-rate consumers,
  site-Off and final stock/settings restoration pass FFMPEG-AMD-WSL-002.
- Recover Direct/HLS availability from a transient initial capability failure
  using the existing identity-bound metadata cache, without replaying a media
  command, changing user settings or overriding explicit Off/close.
- Allow15s for cold capability subprocesses; status remains7s. The previous
  common7s budget could kill WSL multi-backend probes before JSON, leaving
  both clients without optional rate control. An8s cold-response regression,
  warm-cache reuse, full local plugin suite and actual final client consumers
  pass FFMPEG-AMD-WSL-002; no ordered request replay.

## 0.1.39 development — native Windows AMF rate bridge

- Require new engine AMF capability and native target/peak receipt plus output
  progress before acknowledging owned H264 AMF rate changes. Preserve explicit
  opt-ins, bounds, cooldowns and safe old-engine/fixed/switching fallback.
- Optional Transcoded Push may negotiate AMF through the existing owned route.
  RX5500 settings self-test, eight Non-Pro rows, actual slow-link recovery and
  Chrome/WebKit in-place/seek pass; native stock/settings/restoration verify.
  See FFMPEG-AMD-WIN-002 result for scope and explicit limitations.

## 0.1.38 development - disabled MIM stock fallback

- FFMPEG-AMD-WIN-001 completes RX5500 native-first and separate WSL provider/
  Non-Pro/browser acceptance, including real growing/constrained recovery and
  final stock/settings/tuner/zero-owner preservation. Native MIM35/Linux36 are
  installed through the normal manager; engine/INI/Core unchanged. AMF/VAAPI
  in-place and driver limits remain non-PASS; no Pro or publication change.

- FFMPEG-INTEL-WIN-001 completes native185 installed-provider qualification,
  including actual supported recorded and real growing Non-Pro/browser routes.
  Stock36/engines/effective INI/setup, tuner release and zero-owner/power-task
  restoration verify. Unsupported GPU and older Chromium WS failure rows remain
  explicit. No new plugin binary, Core/Pro/WSL or publication change in closure.

- Drain bounded MIM query output concurrently with process execution. Native
  Windows hardware diagnostics previously blocked on an8.9KB report and hit
  the120s timeout despite completing in8.7s with file-drained output. Preserve
  byte/time limits, nonzero-exit rejection, cancellation and child ownership.
  MIM-INTEL-WIN-001 owns installed acceptance; no stock/GPU setting changes.

- The plugin-owned launchers now check the authoritative INI before spawning.
  Disabled or partial/missing-config MIM selects untouched stock FFmpeg, instead
  of starting MIM and stopping on exit78. Started process errors are propagated,
  never retried as a second stream. Windows canonical launcher copies resolve
  the same exact SageTV root as the Linux bridge. Existing enabled routing,
  argv, process custody, Core/engines/INI and native Linux defaults stay intact.
- Forty actual Linux and20 Windows PE launcher cases, actual Non-Pro native/WSL
  disabled-MIM fallback and enabled-path acceptance pass. Normal-manager1845
  Linux and1910 native wrapper installation preserve stock/engines/INI and the
  native previously qualified MIM/JAR. Owning results retain exact scope;
  FFMPEG-FALLBACK-001 / WSL-001 / WIN-003 are scoped complete, not released.

## Owned decode setting (unreleased0.1.37, MIM-WSL-003)

- Expose existing hardware/direct_hardware_decode through the public plugin
  API and generated Hardware Setup STVI as Owned Stream GPU Decode, with true
  default unchanged. Smoke tests verify Off/readback/restore; paired MIM32
  packages preserve qualified engine and protected Core bytes. The setting
  supports explicit Software decode/filter plus GPU encode, not an invented
  full-GPU driver capability. Installed consumer/restoration proof stays owned
  by the WSL commissioning tasks; no publication implied.

## WSL in-place producer readiness (unreleased, FFMPEG-WSL-001)

- Separate in-place readiness from stream-switching reserve in the shared MIM
  policy. Require >1s actual published lead for a retained encoder, retaining
  >5s for switching/old callers and fresh-publication, valid-position and
  surrounding producer/ownership/error guards. Both Direct and Web consumers
  use the optional method; no client can override an unavailable producer.
- Actual WSL observation retained a healthy full-GPU producer but only3-4s
  ahead, so the old handoff threshold prevented recovery decisions. A browser
  or Android-only change cannot correct the provider-owned readiness gate.
  Full provider suite passes; physical/installed consumer qualification remains
  owned by FFMPEG-WSL-001/WEB-162/TRANSPORT-038, not inferred from unit tests.

## Windows NVENC / Transcoded Push (unreleased, 2026-12-06)

- Negotiate MIM0.4.26 Windows/NVENC revisions for optional same-process Direct
  rate control and stock continuous Push. Old runtimes and Windows QSV refuse
  the optional controls; ordinary stock fallback remains available.
- Require the native Windows generation's live kernel marker before choosing
  a producer, avoiding stale-generation ownership after forced termination.
- Enable the settings bitrate diagnostic on qualified Windows NVENC. Author
  its looping fixture with intra-only GOPs so source cuts do not invalidate
  the unchanged strict timestamp oracle. Full provider tests pass.
- Share the identity-bound capability snapshot between runtime facades, so
  client capability negotiation reuses the already completed startup probe.
  Explicit reload, INI/engine/wrapper changes and runtime-failure markers still
  invalidate it; a failed probe never becomes a permanent positive cache.

## FFMPEG-NVENC-003 extended provider qualification (2026-12-05, unreleased)

- Qualify independent concurrent owners, output-rate isolation, bounded lease
  admission and consumer recovery on the installed225 RTX2060 provider.
  External active-file and HEVC feasibility results remain separately scoped.
- No Java/provider/runtime package update is needed: the discovered outage
  defects belong to the Web/Android HLS loaders and are corrected there.
  Keep stock files, engine/INI bytes, opt-in defaults and unsupported fallback.

## In-place NVIDIA runtime control (unreleased, 2026-12-05)

- Negotiate MIM0.4.25's optional NVENC revision, acknowledge native RC updates
  plus continuing output, and hold on an actual reconfigure error or timeout.
- Reuse the existing shared controller, per-process Direct ownership and
  per-generation stock Push profiles. Select a qualified actual backend rather
  than forcing QSV. Existing site/session opt-ins and fallback remain.
- Settings self-test now supports the qualified NVIDIA backend. Stock Core,
  stock FFmpeg, engine binaries and authoritative INI remain unchanged.

## Software-frame runtime pairing (unreleased, 2026-12-05)

- Pair MIM0.4.24's legacy CPU-frame NVENC/software deinterlace correction.
  Actual mapper/pixel/Non-Pro acceptance is owned by MIM-DEINT-001/STOCK-009.
  Wrapper-only normal-manager225034317 preserves stock20, installed Java,
  engine/default/live INI bytes; local paired package gate passes.
- No new Java API, server defaults,175/232 update or publication. Keep actual
  software filtering distinct from NVENC hardware encoding/full GPU processing.

## NVIDIA runtime qualification (unreleased, 2026-12-04)

- Package MIM0.4.23's NVENC-only minimum-frame probe correction, preserving
  qualified engines and live INI. Install development snapshot213235 through
  the normal SageTV manager on isolated stock Ubuntu225/RTX2060.
- Actual H.264/HEVC, full GPU pipeline, selected-only AAC, Non-Pro and both
  host-browser delivery/adaptation gates pass their documented scopes.
  NVIDIA uses qualified HLS stream switching; QSV-only in-place capability
  remains unavailable rather than falsely advertised. No Core replacement.

## ADAPT-006 successful automatic ramps (unreleased, 2026-12-03)

- Separate successful changes from consecutive unconfirmed attempts in shared
  buffer adaptation and presented Direct handoff custody. Preserve cooldown,
  min/max, one pending replacement, manual-test and legacy-failure safeguards.
- Full virtual8000 ramp, failure/reset/pressure and provider regressions pass.
  Normal-manager Java-only063925/JAR39f7299c and actual Chrome/Non-Pro Media3
  seven-step8000 ramps, WebKit/legacy third changes and both-client pressure/
  seek/restoration pass scoped gates. Native/INI/stock20 preserved; physical
  phone/WAN/other vendors and publication are not claimed. See ADAPT-006 results.

## PUSH-AUDIO-002 optional source menu (unreleased, 2026-12-02)

- Add exact lease/load source inventory and idempotent source selection for
  Transcoded Push's Android menu, retaining a single encoded audio track.
- Full provider tests pass; stock232124920/aa4b09c5 is manager-installed with
  stock20 unchanged. Actual Non-Pro Media3/legacy tones, STV/one output,
  seek/source-reset/disabled fallback and final restoration pass. PUSH-AUDIO-002
  is scoped complete; no Pro175 deployment or publication.

## PUSH-AUDIO-001 optional stock source audio (unreleased, 2026-12-02)

- Publish the typed audio selector only after successful service start; keep
  disable/failure/Stop unavailable. Lifecycle/full provider regressions pass.
- Normal-manager stock232092800 and Non-Pro1222 expose original STV source
  labels with one output; actual second440Hz HDMI, seek/new-source/disabled
  fallback pass. No ownership bypass/Core/real-engine change or publication.

## STARTUP-CACHE-001 identity-bound capabilities (unreleased, 2026-12-02)

- Replace30s successful-capability expiry with per-runtime-owner identity-bound
  single-flight reuse; retain sparse older capability JSON, forced setting/tool/
  marker invalidation and bounded error retry. No source metadata cache.
- Full provider/focused identity/concurrency/negative tests, normal-manager
  stock232013600/JAR835f5ab0, Non-Pro1215 affected GPU/caption/audio/seek/EOF
  and host browser controls pass.31.1s API comparison drops385-403ms/four native
  starts to49-95ms/zero; not a universal startup-speed guarantee. Stock20,
  engines/INI/settings and independent final idle state preserved. No release.

## PUSH-STOP-001 negotiated obsolete-Push shutdown (unreleased, 2026-12-02)

- Add the private abandoned-output hint only for exact Linux runtime revision1;
  old/missing/Windows capability retains the existing profile. Stock Core
  still owns source/seek/process lifetime; this does not introduce persistent
  seeking or alter HLS routing.
- Full provider/native boundary suites, normal-manager stock232003523 exact
  bytes and current1214 Non-Pro Exo/GSY/CEA/audio/seek/EOF plus independent host
  Chrome/WebKit HLS controls pass. Final stock20/engines/INI/sitefalse/activity0
  verify. Consumer timings/limits remain in Android TRANSPORT-017 result.
  No Pro, Windows runtime or publication claim.

## AUDIO-SELECT-001 selected audio (unreleased, 2026-12-01)

- Add optional revision1 source audio inventory/selection to Direct HLS and
  native continuous TS. Map only the chosen source stream and preserve it
  through seek/quality; use that stream for Source codec/bitrate options.
- Reject absent explicit indices before replacing current playback. Existing
  clients, unnegotiated Copy, Core, stock FFmpeg, native runtime and shared INI
  stay unchanged. Normal-manager stock232175507/0313bb11 readback passes.
- Real first1000Hz/second440Hz/seek-retained440Hz output has exactly one AAC
  track; same550kbps D1 mux falls from~930 to790-800kbps. Provider policy and
  fake-producer lifecycle pass. Affected Non-Pro1206 four player variants and
  HLS/HTTP/WS selection/seek, HLS/WS in-place retention and independent Web
  Chrome/WebKit16 stages pass. Exact settings/20stock/runtime/INI restoration
  passes; no physical Safari, Pro, Windows or publication claim.

## DVD-WEB-001 typed browser DVD profile (unreleased, 2026-12-01)

- Extend the existing finite stock DVD service with H.264/AAC TS and bounded
  physical audio identity, preserving existing SPU maps and MIM lifetime.
- Supply a fixed public installed-engine capability for copy-only Web HLS
  packaging, independent of global MIM always policy. Add `web` status queries.
- Preserve original service modes, shared GPU/fallback policy, native engines
  and stock files. Full provider and actual stock232 browser gates pass;
  no second video encode, Core/native replacement, Android or publication change.

## ADAPT-003 recent-pressure persistence (unreleased, 2026-12-01)

- Keep recent proven low-buffer pressure through brief segment refills below
  five seconds, so recurring underruns do not continually reset the downshift
  counter. Healthy reserve or ten seconds without pressure clears the history.
- Preserve existing rate floors/ceilings, cooldowns, source/epoch/eligibility
  ownership, strict fallback and recovery. No bandwidth estimate, encoder/native
  change, Core modification or silent saved-minimum reduction.
- Java-only stock232 manager qualification belongs to WEB-139; Android feedback
  parity is separately planned, not inferred from the shared provider build.

## ADAPT-002 remote-first lifecycle policy (unreleased, 2026-12-01)

- Optional startupPolicyVersion1 chooses a conservative min/max-bounded seed
  and remembers recent healthy same-source output across seek epochs. Pressure,
  age and clock guards prevent reuse of unsafe evidence; test overrides and
  ineligible/unknown observations cannot teach a rate.
- Existing observe advice, hysteresis, recovery and handoff budgets remain;
  this is one pure Java capability, not a native encoder/INI/Core change or
  automatic enrollment of older clients. Android integration remains held.

## TRANSPORT-005 caption-safe GPU Push (unreleased, 2026-12-01)

- Add optional pipeline-only public-quality lease independently of runtime
  bitrate opt-in; require negotiated native caption wait and refuse rate
  mutations for fixed-rate leases. Existing caption service/producer ownership
  remains, with conservative old/missing capability fallback.
- Manager0.1.36.20261201.012642/JAR68d59fdb/native3c199975 and stock20 readback,
  full provider/native suites, three Non-Pro Push GPU/caption/seek rows and HLS
  control/HDMI pass. Sitefalse/preferences/power restore. No Core/stock FFmpeg/
  INI/engine edit, publication or universal platform/vendor claim.

## TRANSPORT-003 continuous Push control (unreleased, 2026-11-28)

- Register bounded named-quality profiles through public SageTV properties;
  keep separate HTTP authorization, exact native generation custody, shared
  buffer-only adaptation and honest unsupported fixed-rate fallback. No Core,
  original FFmpeg, INI or existing encoder mutation. Correct omitted stock -ac2
  default after reproduced AAC PCE decoder failure. Require usable QSV and the
  standard status directory; ambiguous process identity refuses control.
- Manager0.1.36.20261128.054053/JAR20dbbfc5,104 entries/stock20 verified. Full
  provider tests, six affected Non-Pro1195 rows and actual same-process output
  changes pass; policy/settings/power restore. Linux QSV completed-file only,
  no live/WAN/all-vendor/Windows qualification or publication.

## 0.1.36 release preparation - 2026-11-26

- User authorizes beta publication of the qualified output/hardware controls,
  shared buffer-only adaptation, completed-file reserve and recovery work below.
- Full stock-contract Java/service/HTTP/launcher and deterministic package gates
  pass; preserve per-platform/device limits and optional negotiated fallback.

## HLS-BUFFER-001 negotiated forward reserve (unreleased development)

- Advertise optional hlsBufferRevision1. A client may request bufferAheadMs
  from0..20000 for responsive HLS; only an independently confirmed completed
  source receives the bounded initial production burst. Steady pacing,
  live/unknown writers and old callers remain unchanged.
- Preserve the reserve intent through owned seek and quality replacement.
  No shared INI, stock Core, native encoder or launcher change. Java contract
  tests pass; normal-manager installation on232 verifies99entries and20stock
  files. Android515609fb passes four HLS delegates/eight seeks, Direct control,
  remote/rapid-input recovery and HDMI with reserve up to19.806s. Its old0|6
  confirmation was corrected client-side. All210prefs/CC/power restore; Pro
  deployment remains user-deferred. Compact HLS-BUFFER-001/HLS-006 results own
  exact scope; no175/Core/publication or unrelated matrix replay.

## SETTINGS-005 per-session hardware backend (unreleased development)

- Add negotiated hardwareBackendRevision1 with validated immutable backend
  intent; confirm actual hardware/backend/encoder and retain it through seek/
  quality. Auto/old callers remain unchanged. Copy/software conflicts and
  unsupported explicit choices refuse; never edit shared INI or stock Core.
- Full tests,12actual QSV/VAAPI Legacy/responsive output/seek/quality rows,
  normal-manager232 install and Non-Pro4routes/8seeks/2FF/2negative controls
  with independent HDMI pass.210prefs/CC/power restored, final activity/provider0,
  protected stock20/INI/engines unchanged. Compact SETTINGS-005 results retain
  scope. No Pro/175/Windows/vendor-wide certification or publication.

## FIXED-002 recording-seek runtime correction (unreleased development)

- Deliver the optional MIM H.264 VAAPI caption-repacking correction through
  normal SageTV plugin manager0.1.36.20261126.111501. Java99class/resource
  entries remain unchanged; wrapper349452c7 is verified after an independently
  idle restart, with all20stock files unchanged. No Core/original FFmpeg or
  qualified engine replacement, shared INI edit or175 update.
- Reported-source Non-Pro11routes/33seeks plus actual FF pass; independent HLS
  caption/motion/audio and IJK motion/audio HDMI verify output. All210prefs/CC/
  power restored, final activity/provider0. No Pro/Windows physical, instant-seek
  or native Web VAAPI claim/publication. Compact FIXED-002 results retain scope;
  reviewed raw retired recoverably, not inferred from earlier fixture tests.

## MIM-PROBE-001 file-TS discovery (unreleased development)

- Integrate the bounded runtime correction for delayed MPEG-2 sequence headers
  through the normal SageTV plugin manager. The former500ms discovery limit
  misreported90kTBR and failed VAAPI; a5s file-TS floor discovers actual cadence.
  Preserve Copy/stdin/non-TS, larger/auto budgets, qualified engines and live INI.
- Stock232 developer install0.1.36.20261126.013741 matches99tested class/resource
  entries and wrappercc794701; all20protected stock files match. Exact reported
  recording passes old/current API requests with real VAAPI/QSV/software output;
  13policy/output/isolation/restart/negative rows pass. Android115/92df378a
  completes18Non-Pro routes and affected Source6 policy/failure/fallback/UI/HLS
  handoff gates;210prefs restored and final sessions/activity0. No publication,
  Windows runtime or every-vendor claim; original-stock routing stays deferred.

## MIM-OUTPUT-001 owned output options (unreleased development)

- Add opt-in output/policy revisions, validated immutable per-source encoding
  options, Source audio and actual bounded ffprobe output. Old omitted requests
  retain their existing contract; unsupported containers/policies fail explicitly.
- Enforce exact Software/Hardware Only attribution without INI/Core changes;
  preserve options across seek/quality replacement. Actual232 software/QSV,
  concurrent isolation/seek/Source AC3/HEVC/legacy-negative gates pass after normal
  manager install. First startup502 remains unexplained, not a proven fix.
- Keep global legacy launcher behavior by user decision; per-client original-
  stock routing is MIM-STOCK-001. Android affected software/QSV/HEVC/status/
  native-Pull gates pass on final115/05697001 with203preferences restored.
  Native regression/independent HEVC-segment tests pass; initial transient
  observations remain unproven. No publication or all-device claim.

## ADAPT-001 recovery stability follow-up (development)

- Correct automatic recovery being held forever by healthy segment-sized
  buffer refill oscillation. Require ten high-reserve observations with bounded
  cumulative loss, preserving cooldowns, range and finite handoff budget.
- Real Chrome failed-before/refill-trace regression and corrected4000→3000→3750
  handoffs pass on stock232 Java020729. Sustained drain stays ineligible for
  recovery; no client/Core/native-runtime rewrite or publication.
- Correct the8s recovery floor being unreachable on intentionally paced6s
  responsive HLS. Java023018 retains ten samples/cumulative stability but uses
  a5s floor; below5s cannot recover. Actual Non-Pro Media3 down/up/seek/pause/
  resume and restoration pass with the unchanged APK/producer burst.

## Unreleased development0.1.36 - Shared MIM buffer controller

- Own a single buffer-only adaptation policy used by Android Direct/HLS and
  the optional Web bridge. Limits arrive at source start; reports contain
  reserve and playback eligibility, never measured bandwidth.
- Bound targets, sampling, cooldown/recovery, stale report handling and handoff
  attempts. Verify published output independently; missing reports hold rate.
- Reuse existing runtime control and actual-frame handoff. No stock Core or
  native FFmpeg/MIM change is required for this Java control-layer feature.
- Add exact-session leased test override/clear through MCP/public plugin
  configuration. Preserve startup range, readiness and renderer/encoder guards;
  distinguish accepted targets from observed and independently measured output.
- Correct readiness for fully fetched healthy output: actual recent segment
  publication and playable reserve qualify; an additional unfetched reserve is
  not required. Stale output and near-tail playback still hold the bitrate.

## Unreleased development0.1.35 - Windows forced-stop caption custody

- Pair MIM0.4.20's OS-owned Windows caption marker. A dead ordinary stock
  encoder must not consume the slot needed for Direct seek handoff.
- Preserve0.1.34's optional Java8 owned-start API and unchanged native launcher.
  Focused public API/ownership guards and deterministic packages pass; stock
  files and saved INI remain protected. MIM-WIN-001 now completes its scoped
  stock185/Non-Pro/browser qualification and restoration; retain Windows GPU/
  in-place-rate/Portmaster limitations, not an all-platform certification.

## Unreleased development0.1.34 - Windows185/Java8 ownership

- Pair MIM0.4.19's Windows raw-input throughput and explicit D3D11 QSV fix.
- Add optional public Process-owned start registration for the verified
  kill-on-close Windows native launcher. Java8 stop accepts only those exact
  registered Processes; Java9 public ProcessHandle behavior is unchanged.
- Stock DVD streams use the registered launcher on Windows. Keep arbitrary
  processes, Core, Java, stock FFmpeg and existing INI unchanged. Actual Java8
  blocked-writer/tree cleanup37ms and unrelated-process refusal tests pass;
  installed consumers remain MIM-WIN-001 acceptance, not a publication claim.

## Unreleased development0.1.32 - MIM-QSV-001 dependency

- Pair MIM0.4.17's caption-safe Linux system-memory QSV encode queue.
  Preserve the four qualified engines, authoritative INI, optional adaptive
  contract and stock Core/FFmpeg. Internal0.1.31 staging is superseded by
  version-consistent0.1.32 packages; no public version was changed.
- Stock compile/source contracts, regression tests and deterministic packages
  pass. Actual Non-Pro/stock232 acceptance remains in the owning runtime task.

## Unreleased development0.1.30 — optional Linux-QSV control

- Shared Process-owned runtime bitrate protocol, absolute request identities,
  reset-plus-progress confirmation, ceiling/cooldown and ambiguous-result hold.
  Explicit site/client opt-ins; unsupported paths keep ordinary playback.
- Settings/STVI synthetic bitrate test measures actual packets/clock/decode,
  protects activity, uses a copied INI and saves a compact server report.
  Correct inherited diagnostic VPP doubling; production deinterlacing unchanged.
- Normal-manager stock232 diagnostic PASS67.548s with6091.888/2016.281/
  2473.861kbps, same QSV process/clean60fps decode; active playback refusal409.
  Generated three-button STVI dashboard stays within its viewport.
- Both platform packages/builds and focused tests pass. Shared Web Chromium/
  WebKit and Non-Pro supported-HLS in-place consumers now qualify the eligible
  Linux-QSV file profile. Original Auto/sitefalse restored; known classic-QSV
  rc139, Windows/NVENC/physical WAN/audio remain unqualified. No publication.

## Unreleased development0.1.28 — responsive Android HLS

- Negotiate an explicit responsive Transcode profile with MIM0.4.15: one-second
  subtitle-preserving segments, backend-scoped QSV IDRs, proven-completed-only
  six-second read burst with steady pacing, bounded faster readiness and
  accepted-policy/startup diagnostics. Seek/quality preserve profile ownership.
- Legacy callers, Copy, growing/unknown pacing, INI and stock Core unchanged.
  Local CPU comparison2,525→472ms for the first completed segment; no GPU or
  device certification implied. Local packages only; no install/publication.

## Task reconciliation2026-11-20 (documentation only)

- Close stale Linux MIM-STDIN-001/REMOTE-001/REMOTE-003/STOCK-DVD-001 checklist
  entries using already-recorded provider/consumer/physical evidence. Preserve
  exact scope, Windows/Android-WAN deferrals and original failure limits.
  No code, package, installed bytes or public release changed.

## Unreleased development0.1.27

- Pair MIM0.4.14 bounded Linux raw-media duplex forwarding, fixing a proven
  child-stdin/stderr backpressure cycle without Core, engine or INI changes.
  Shared lifecycle protocol1 and existing Direct/preview APIs are unchanged.
  Normal-manager commissioning and affected physical EOF gates pending.

## Unreleased development0.1.26

- Expose optional versioned OwnedProcessControl protocol1 over the existing
  DVD process-tree stop utility, for other plugins' actual owned Process
  references. No PID/command endpoint, duplicated kill implementation or Core
  change. Public ProcessHandle requires Java9+; Java8 linkage remains valid.
- Independent blocked-duplex/unrelated-process tests and the existing stock-only
  DVD service finite/full-queue/both-blocked-pipes close tests pass. Web WEB097
  owns consumer integration and field qualification. MIM0.4.13, FFmpeg/probe
  engines, INI and existing Direct/preview APIs are unchanged. Not published.

## Unreleased development0.1.25

- Pair MIM0.4.13 raw-stdin EOF preservation: Linux no longer discards buffered
  video/PES bytes on POLLIN|POLLHUP. Required by genuine one-picture Web DVD
  gate; runtime before/after count/hash regression is proven. Java/preview/
  Direct API and FFmpeg/probe engines unchanged. Installation/affected physical
  gates pending, no publication or Core/INI change implied.

## Unreleased development0.1.24

- Add optional bounded source-owned scrub preview requests through the existing
  MIM thumbnail passthrough, not another playback stream. One finite job,
  source/tool/INI identity, strict completed writer, per-load cancellation,
  memory/byte/entry bounds and explicit bucket timestamps. Preview-only leases
  let Web reuse this service without allocating a Direct producer.
- Windows/non-passthrough/unisolated policies remain unavailable. Local Java8,
  job/cache/binary HTTP/provider regression tests pass; manager/actual image
  and Android/Web consumer qualification are still in progress. Not released.

## Unreleased development0.1.23

- Reuse bounded duration-probe results only for publicly confirmed completed
  sources with unchanged source and probe-executable identity/size/mtime.
  Unknown/live/identity-less input still probes; mutation, failure, tool change
  and lifecycle invalidation cannot reuse stale bounds.32-entry memory LRU,
  no background work or shared-INI/Core/engine changes.
- Add optional sourceProbeCacheRevision1 and a closed per-session
  durationProbeCache disposition for affected seek qualification. Java8 owner/
  HTTP/cache mutation/LRU/concurrent-I/O tests pass; normal-manager candidate
  installation and exact-source device checks still pending. Stock232 remains22.
- Validate the runtime Java version constant against both release metadata
  version fields so a packaged update cannot silently report the prior version.

## Unreleased development0.1.22

- Negotiate session-only initial bitrate/ceiling and gradual recovery with one
  temporary candidate. Recovery is explicit, at most25%, never above the
  original request, and shares the existing cooldown/two-attempt budget.
  Legacy reduction-only requests/defaults and stock Core/INI/engines unchanged.
- Require exact producer PID for execution attribution. Same-input overlapping
  handoffs must not inherit each other's hardware claims; unavailable PID
  evidence stays unknown, including older Java/MIM without that witness.
- Normal manager22/API and exact independent two-producer VAAPI decode/filter/
  encode gates pass. Android115c90 actual Non-Pro25/stock232 Media3/legacy
  measured down/up and GSY manual recovery/control/trace rows pass to recorded
  scopes; remaining negative/fallback/settled-caption acceptance is tracked in
  Android EXPERIENCE-002. Not a public release or all-device/WAN certification.

## Unreleased development0.1.21

- Correct a stale MiniClient active-file hint only when stock SageTV's public
  IsFileCurrentlyRecording API independently proves the source completed. A
  completed Direct seek/handoff must not silently render frame zero behind a
  nonzero reported clock. Unknown/actual writers keep existing follow policy.
- Refuse optional adaptive handoff on real/unknown growing sources until its
  nonzero content position is qualified; preserve original playback/budget.
  Normal playback and legacy callers remain available. Focused writer/HTTP/
  lifecycle/deterministic packages, manager install/eight API gates pass. Actual
  Non-Pro115 completed-file handoff/content/captions/seek/pause passes Media3,
  legacy and both GSY delegates. Broader network/failure qualification remains
  open; not released. Stock20/INI/engines unchanged.

## Unreleased development0.1.20

- Add optional atomic Direct quality-seek revision1: explicit user seek
  resolves pending, committed or expired old/candidate lineage without client
  token guessing or replay. Exact foreign/stale/STOP guards preserve ownership.
  Required by Android's new optional handoff consumer; legacy callers unchanged.
- Service/HTTP/build/package and normal-manager stock232 deployment plus seven
  actual API gates pass (synthetic ACK, not rendered proof). Android physical
  acceptance remains pending. Stock Core/FFmpeg/MIM engines
  and shared INI unchanged; not a public release.

## Unreleased development0.1.19

- Add explicitly negotiated Direct quality handoff revision1: one temporary
  replacement,45s deadline and presented-commit/abort. Preparation keeps the
  original producer alive; timeout/failure cancels only the candidate. Exact
  source STOP/seek supersession, finite admission and idempotent commit preserve
  ownership. Legacy quality revision1 remains compatible. Consumer/physical
  qualification and publication remain pending; MIM engines/Core unchanged.

## Unreleased development0.1.18

- Add optional sessionQualityRevision1 to the existing Direct service:
  source-owned session-only bitrate reductions, no shared INI/default edits,
  Copy/upshift/stale-token refusal, serialized replacement,60s cooldown and
  two-attempt per-load budget. Ordinary seek preserves the effective quality.
  Existing starts/restarts retain their defaults. Java/service/HTTP gates pass;
  new stock-server/Android physical qualification remains pending.
- Use one encoder for adaptive quality changes: confirm old producer exit
  before replacement, retain its published media, and refuse another encoder
  if stopping cannot be confirmed. No multi-rendition ladder or upshift claim.
- MIM0.4.12 engines, stock Core/FFmpeg, caption ownership and DVD processing
  stay unchanged. No publication or cross-platform qualification is claimed.

## Unreleased development0.1.17

- Publish bounded actual DVD SPU inventory for Copy/Transcode. Per-job probe/
  logging snapshots preserve post-seek sparse subtitles without shared-INI or
  MIM engine changes. Direct stderr avoids a Linux raw-input mirror wait; public
  owned ProcessHandle shutdown fixes the reproduced Java11 stdin-close deadlock.
  Stock232/Non-Pro PAL/sparse/lifecycle/fallback gates pass; Windows deferred.

## Unreleased development0.1.13

- Close plugin-owned DVD transform children on Standard Disable/destroy and
  serialize new session creation against shutdown. Reject stopped providers;
  keep process/INI/GPU ownership here, not in Android or Client Extension.
- Expose only an exact-session child-failure action for authenticated bounded
  MCP commissioning, never a caller-supplied PID/path/executable. Real full-GPU
  child termination on stock232 falls back to Native with advancing A/V/HDMI.
- Stock-JAR tests, stopped/open guards and deterministic packages pass.
- Linux stock232/Non-Pro Copy/full_gpu Transcode subtitles/controls, actual
  child failure/Standard Disable and old-client Native fallback pass to compact
  VCE-003 scope; settings/stock hashes/no-orphan checks pass. Windows deferred.

## Unreleased development0.1.11

- Preserve authored DVD subpicture ordinals by mapping optional physical SPU
  IDs in order, not FFmpeg discovery order. Canonical English0x20/Spanish0x21
  discovery is reversed; the local probe verifies corrected output ordering.
  Physical0.1.11 qualification remains pending; engines/Core are unchanged.

- Extract finite DVD transforms into a stock-only service with a thin optional
  legacy Core-SPI adapter. Keep one FFmpeg-owned process/INI/hardware policy.
- Bound full-output-queue cancellation and distinguish nonzero encoder exit
  from successful EOF. Exit7 regression first failed, then passes after the
  correction. Stock232 manager installation and scoped transformed playback
  pass; complete lifecycle/fallback and Windows qualification remain open.

- STOCK-CEA-001 candidate: stop checking FUSE-backed claim files for every
  caption datagram. Discover initial claims immediately, recheck active claims
  within200ms using a monotonic clock, preserve synchronous teardown and bounded
  record/socket buffers. Fresh-claim, release and timer-wrap tests pass. Real
  manager0.1.8/stock232 restart, independent2s/500ms HDMI captions, seek/pause
  recovery and0 drops across161117 received datagrams qualify the correction.

- Pair MIM0.4.12's bounded stream-mapping fix; unchanged FFmpeg engines and
  installed plugin IDs/settings. Local stock232 qualification candidate only.
- Real manager updates Standard/STVI0.1.7 and MIM0.4.12, with guarded restart,
  unchanged stock hashes/settings, actual Non-Pro Fixed/DVB fallback and Direct
  controls plus HDMI verification. Public0.1.6 remains unchanged.

## 0.1.6 - 2026-10-21

- Published ten independently verified public assets at e07a7b9 with green
  CI39653287756; submitted four catalog entries in plugin-repo#131 (pending).

- Rename the source repository to opensagetv-vibe-FFmpeg-Plugin and use its
  canonical URLs in future Linux/Windows Standard and STVi manifests.
- Preserve installed IDs, Java classes, JAR/launcher names and settings. Only
  the plugin version constant changes; playback code and MIM0.4.11 are unchanged.
- Impact gates: stock-JAR Java8 compilation under JDK11, pinned stock-STV and
  recovery/session/caption/launcher tests, source contracts, Windows launcher,
  deterministic packaging and public manifest/checksum verification.
- No new hardware/physical qualification or resolution of existing playback
  limitations is claimed by this naming-only release.

- 2026-10-08 commissioning: MIM-DIRECT-005 stock-plugin recovery qualifies on
  tablet/stock175 and232 with Media3/legacy/both GSY delegates, latest intent,
  canceled/expired tickets, readable2s CEA, seek/pause and unavailable fallback.
  Actual232 VAAPI decode+encode and zero-orphan/settings restoration verified;
  CPU175500ms stress readability remains an explicit unproven limitation.
  Test candidates are not a new published Linux/Windows release.

## 0.1.5 - 2026-10-09

- Published10 public assets and independently verified their GitHub SHA256s,
  ZIP integrity and catalog MD5 values. Four Standard/STVi manifest updates
  submitted in plugin-repo#127; ordinary catalog availability awaits merge.
  Post-release ledger closure is documentation-only; tag/runtime unchanged.

- Prepare the approved beta update with qualified bounded watch recovery and
  explicit owned-Direct feature negotiation, paired with MIM0.4.11. Stock-JAR
  Java8/JDK11, STVi, snapshot/ticket/coordinator/HTTP/session/caption/launcher
  checks pass. An initial2s loopback timeout occurred during concurrent builds;
  the complete JDK11 repeat passes without a production code change.
  Known500ms caption stress and new Windows-wrapper physical limits remain
  explicit; no unrelated hardware matrix or server restart.

- Integrate bounded stock-API watch-recovery coordination and optional HTTP
  routes with exact source/client/intent, expiry, cancellation and replay guards.
  Defer paused intent until asynchronous Watch has independently loaded.
  Stock-API/Java8 compile and JDK8/11/17 loopback tests pass; plugin-only175
  deployment preserves stock Core/FFmpeg. The bounded recovery physical scope
  is qualified above; asynchronous Watch acceptance alone is not playback proof.
- Require MIM's explicit Boolean ownedDirectStreams capability before
  advertising Direct. Older wrappers safely retain ordinary Fixed instead of
  forwarding unsupported private options into FFmpeg; missing/false/untyped
  and unrelated-feature Java gates pass.

- Protect unfinished plugin-owned Direct segments from retention cleanup:
  only aged segments below the published playlist window are retired. This
  corrects a proven missing-segment404 after Copy seeking without changing
  codecs, timestamps, user INI, stock Core or ordinary Fixed playback.
  Focused Java tests and original MiniMX Copy gates pass in both Exo families;
  clean CEA hardware Transcode and zero-orphan teardown also pass on `.232`.

- Close MIM-FIXED-003 after a replacement HD200 passed the final stock-server
  legacy row for MPEG-2/AC-3/CEA, H.264 transitions, authored DVD, STOP/Home,
  and growing channel change. The optional plugin left the extender path
  unaffected. Stock Teletext/DVB absence was verified as the server's old
  FFmpeg limitation; the observed power-offs came from Automatic Power Off
  1.0.7 and ceased after its removal.

- Completed the remaining current-plugin stock-Windows `.185` MIM Direct
  lifecycle rows with non-Pro `.25`. Direct Transcode and Direct Copy each
  retained owned HTTP playback through seek, pause, repeated source start,
  Stop/exact rewatch, and clean teardown. A real `SageTV64` restart cleared the
  active session; the plugin returned ready, and a fresh strict Direct
  Transcode session recovered sustained A/V. Final capability and process
  checks showed zero active sessions and no launcher, MIM, or FFmpeg process.
- Corrected the optional Fixed/MIM Direct CEA-608 side channel's Linux
  loopback tap by requesting a bounded 4 MiB UDP receive queue before bind.
  Also prevent the caption cursor from advancing past a not-yet-due record
  when MPEG B-frame PTS arrives out of decode order. Focused Java tests and
  an equal-duration 0.5-second/2-second caption fixture comparison pass;
  a test-only class overlay on `.232` visibly restores clean post-seek STV
  text. The broader legacy/lifecycle matrix and publication remain open.

## 0.1.4 - 2026-09-29

- Fixed plugin-owned Direct Transcode startup and seeking for active/growing
  recordings. The active-file hint now reaches MIM, a stale SageTV active hint
  gets one bounded completed-file retry, readiness requires a listed nonempty
  FFprobe-readable segment, and repeated MPEG-TS program/global FFprobe records
  are accepted. Out-of-range live seeks are bounded to the currently available
  source duration with a four-second preroll and return the effective timeline
  anchor to the client.
- Physically validated the affected Linux `.232` / non-Pro `.25` path with
  hardware H.264/AC-3 output, a 24-hour live-edge request clamped to playable
  media, REW/FF recovery, two channel transitions, retained Direct Transcode
  ownership, clean teardown, and restoration of all 103 client settings.

## 0.1.3 - 2026-09-29

- Completed the Linux/Windows Direct deinterlace policy gate. Linux `.232`
  reports full-GPU VAAPI for Auto, On, and Off; stock Windows `.185` reports
  full-GPU QSV for Off and the expected mixed fallback for Auto/On. The Off
  policy passed non-Pro Android startup, seek, pause/resume, hardware-client
  decode, synchronized STV captions, clean teardown, and zero-orphan checks.
- Corrected the Android STV-authority boundary exposed by this gate: when the
  plugin's Fixed caption side channel is actively forwarding CEA through event
  225, the preserved Direct CEA track is no longer rendered locally as a
  duplicate. CC1/CC2/Off cycling passed on `.232` with one renderer.
- Completed the stock-compatible caption side channel and optional MIM Direct
  media service without modifying `Sage.jar` or replacing stock `ffmpeg`.
  Direct Copy leaves video/audio compressed and remuxes only when required;
  Direct Transcode exposes the actual negotiated hardware or fallback stage.
- Changed Direct live output from FFmpeg's HLS muxer to bounded MPEG-TS
  segmentation with an M3U8 list. This avoids the HLS WebVTT conversion crash
  on DVB/Teletext inputs and preserves CEA, Teletext, DVB bitmap, language, and
  timing data in every segment. A monitor removes unlisted stale segments.
- Deployed the corrected plugin to `.232` and passed tokenless capability and
  session APIs, Direct Copy, full-GPU Transcode, caption continuity,
  restart/reconnect, teardown, and Android settings-restoration gates. Stock
  `.175` without the plugin safely retained ordinary Fixed/Push playback.

- Removed the caption/MIM Direct bearer-token setting and authorization
  requirement. Port `31910` is now an explicitly LAN-scoped interface; direct
  media starts still require SageTV-authorized source paths, and all subsequent
  caption/media operations retain bounded opaque reservation/session IDs.
  The STVi no longer displays or stores an API token. Tokenless caption
  reserve/teardown and MIM Direct capability gates passed after deployment to
  `.232`.

- Rebuilt the FFmpeg STVi as one Detailed Setup-style two-pane screen.
  All five categories are stable stock-derived Detailed Setup rows in the
  compact left rail. Moving focus redraws the chosen category's stock-derived
  settings editor on the right without requiring Select or opening another
  full-screen menu.
  Using stable rows avoids stale setup-area context from recycled table cells;
  generation now fails rather than silently clipping if a future sixth category
  is added without a deliberately tested overflow design. Choice and
  Multichoice dialogs use the stock dialog background plus private
  option/focus/pagination widgets, so imported modules do not depend on
  unresolved theme references. This fixes the prior bare grid, separate
  category screens, blank choices, stale right pane, and inconsistent dialog
  appearance on remote MiniClients.
  The content chrome now matches stock Detailed Setup's translucent dark-gray
  panel, white text, light-gray row separators, and scrollbar. Value controls
  use the same measured broad right-hand focus cell and centered label as the
  stock screen instead of a text-width underline. This final layout and its
  choice dialog were physically verified on Vibe server `.232` and non-Pro
  Fire TV `.25` without changing saved playback values.
  Hardware Test results and Runtime Status now use synchronized left-aligned
  label and value text columns, omit repeated explanatory prose, and use short
  labels plus a normalized FFmpeg version. Runtime Status uses the complete
  content height, so VAAPI, QSV, QSV fallback, NVENC, AMF, D3D12VA, and
  Software all remain visible without ellipses. Read-only values are
  non-focusable and carry no edit action, preventing Select from opening
  Android's text-entry keyboard. An unused hardware result consistently shows
  `Not Run` rather than the former lowercase variant.
  Run, Export, and all read-only pipeline results now share the single
  Hardware Test category; the redundant Hardware Test Results rail entry was
  removed.
  The exact `.232` / non-Pro `.25` build physically passed Run (`2 HW PASS`),
  Export, read-only focus skipping, complete Runtime rendering, and Back to
  Setup. Export created both a timestamped report and the stable latest JSON.

- Completed Windows x64 commissioning against the stock SageTV server on
  `.185` and non-Pro Fire TV `.25`. Hardware QSV and forced software/libx264
  Fixed MPEG-TS playback passed audio, pause/resume, FF/REW, large skip,
  Comskip, restart, captions, and clean teardown gates. CEA callbacks,
  Teletext text, and DVB bitmap overlays were physically verified.

- Added deterministic Windows process containment to both launcher layers.
  The root `SageTVTranscoder.exe` owns MIM in a kill-on-close Job Object and
  MIM owns `ffmpeg.real.exe`, so stock SageTV seek/recovery replacement and
  STOP no longer leave orphaned encoder processes.

- Verified authored and real ALADDIN discs through stock-Core native DVD
  playback. Menus, title selection, pause/play, chapter, audio, subtitle, and
  sustained MPEG-2/AC-3 output pass. Stock Windows Core accepting but not
  accurately landing an exact public `Seek(long)` request on the real disc is
  recorded as a Core/DVD-reader boundary, not a plugin failure.

- Confirmed that stock SageTV's startup dump labels normal passive STVi state
  as `Failed` in `PluginWrapper.toString()`. The actual categorized STVi was
  enabled and imported successfully on every client connection, with no import
  errors; no `Sage.jar` change was made.

- Replaced the stock STV's single long plugin configuration list with compact
  Playback, Hardware, Runtime, and Maintenance category screens. Each editor
  resolves the installed Linux/Windows plugin independently, displays five
  relevant rows per page, and retains an All Settings compatibility entry.

- Added explicit **Run Hardware Test** and **Export Hardware Report** actions.
  The bounded MIM diagnostic uses synthetic MPEG-2 input and reports decode,
  filtering, H.264 encode, complete pipeline, and the Windows HD 4600
  D3D11VA/QSV compatibility fallback independently. Export writes
  credential-free timestamped and stable-latest JSON files under the plugin
  reports directory without changing the live INI. Tests are refused while a
  MIM transcode job is active.

- Commissioned development version 0.1.3 on the isolated `.232` Vibe server.
  SageTV loaded the new Standard-plugin JAR, stock `ffmpeg` and the live MIM
  INI remained byte-identical, and the rebuilt Linux MIM runtime passed its
  bounded hardware test with complete VAAPI, QSV, and software pipelines.

- Documented Windows beta-plugin visibility and the safe
  `SageTVPluginsDev.xml` commissioning fallback. The source manifests were
  merged upstream in pull request #124, but the stale aggregate catalog kept
  the plugin invisible to stock SageTV servers; aggregate refresh pull request
  #125 was submitted with validated Windows package URLs, MD5 values, and ZIP
  layouts.

## 0.1.2 - 2026-09-20

- Published the public source repository and beta v0.1.2 release with Linux,
  Windows x64, STVi, rendered manifest, and checksum assets. Submitted the four
  beta catalog entries to `OpenSageTV/sagetv-plugin-repo` in pull request #124.

- Added the optional `DVDStreamTransformProvider` service for updated SageTV
  Core builds. The provider advertises the generic `dvd_mpegts_v1` transport
  and owns the MIM capability probe, command line, process lifetime, bounded
  output queue, and teardown. Its implementation is loaded lazily, so the same
  Standard-plugin JAR remains usable on an unmodified stock `Sage.jar`.
- Added compile-only SPI stubs and a fake-MIM round-trip test. The stubs are
  excluded from the plugin JAR, preventing duplicate `sage.*` classes.

## 0.1.1 - 2026-09-20

- Replaced the Linux C++ launcher with an ABI-neutral POSIX bridge so the
  plugin runs on stock SageTV containers with glibc 2.31 and newer hosts.
- Strengthened launcher health checks to execute the bridge and verify that it
  reaches the packaged MIM runtime, rather than checking only files and hashes.

## 0.1.0-dev - 2026-09-20

- Established public repository/plugin identity as `SageTVFFmpegPlugin` / **OpenSageTV Vibe FFmpeg Plugin**.
- Initial project scaffold.
- Added stock-Sage.jar-compatible Standard plugin.
- Kept `ffmpeg.real.ini` authoritative and manually editable.
- Added line-preserving INI edits, backup and atomic save.
- Added MIM status/capability monitoring bridge.
- Added self-repairing `SageTVTranscoder` launcher design/source.
- Added Linux/Windows manifest templates and STVi starter.
- Completed the stock SageTV7/SageTV9 STVi setup and monitoring interface.
- Added safe startup repair of the root `SageTVTranscoder` bridge while leaving
  stock `ffmpeg` byte-identical.
- Added bridge fallback to stock `ffmpeg` when the plugin runtime is absent,
  disabled, partially installed, or uninstalled.
- Added line-preserving live-INI edits, backup creation, user customization
  preservation, and default-only upgrade behavior.
- Added expanded MIM status/capability exposure and real software fallback when
  hardware initialization is unavailable.
- Added deterministic Java, Linux, Windows, STVI, manifest, and checksum
  packaging plus current GitHub Actions source/package checks.
- Added the common Vibe root workflow, update runner, changed-files handoff, and
  eleven-project build-environment integration.
- Passed clean install, upgrade, duplicate-free STVI reimport, launcher repair,
  uninstall, restart, stock fallback, and clean reinstall on `.232` without a
  modified `Sage.jar`.
- Passed non-Pro Fire TV recorded Fixed/MIM playback, FF/REW, large jumps,
  pause/resume, repeated start, stop/restart, two live channel changes, and
  crash checks using VAAPI `h264_vaapi` server encoding.
- Captured 25 seconds of 1920x1080 HDMI evidence with H.264 video and 48 kHz
  stereo AAC audio; FFmpeg detected no two-second freeze, one-second black
  interval, or two-second silence.
- Passed explicit DVD MIM main-feature playback on isolated `.232` with the
  optional updated Vibe Core resolver. The generated authored DVD used the
  plugin bridge without replacing stock `ffmpeg`; MIM selected VAAPI
  `h264_vaapi`, Android selected a hardware AVC decoder, cadence measured
  1.002x with zero dropped frames, and pause/play, FF, REW, chapter, STOP, and
  teardown recovered cleanly. Ordinary recorded/live plugin use remains
  compatible with an unmodified stock `Sage.jar`; DVD MIM specifically needs
  the optional Core DVD transform integration.
