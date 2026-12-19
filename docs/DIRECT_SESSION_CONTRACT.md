# Optional Direct playback contract

## Native continuous delivery (DIRECT-TS-001)

Numeric `mimDirect.continuousTsRevision=1` plus its bounded media port negotiates
`delivery=http_ts|websocket_ts` on the existing owned start/restart contract.
Missing delivery retains HLS. Source authentication, seek epoch, captions,
selected audio, shared adjustment and teardown stay with that same session.
The media listener has bounded workers/deadlines and a 2 MiB retained-byte
window. Its exact-token route and `X-Vibe-Epoch` / `X-Vibe-Byte-Start` witnesses
must agree before the Android reader consumes bytes. No redirect or arbitrary
URL proxy is accepted. An interrupted WS reader may request its exact consumed
offset once through HTTP on the same producer; retired/out-of-window offsets,
wrong epochs and protocol faults refuse, never replay bytes or seek by guess.
Stop cancels pending reads and source replacement retires old custody. EOF is
terminal, not an automatic recording replay. This is continuous TS, not HLS
segments over a socket; it adds no Web plugin or MCP playback dependency.

## Source-aware adaptive Push startup (PUSH-START-001)

Optional top-level numeric `continuousPushStartupRevision=1` additionally
requires the native runtime's `pushStartupRevision=1`. Only an explicit
adaptive/in-place reserve sends `startupPolicy=true`. The ordinary public
quality remains at the ceiling for old/native-unqualified callers. Before
launch, the native owner binds a regular completed input's identity and uses
the shared bounded seed/recent-safe-rate memory. Same-source seek keeps a
confirmed pressure reduction; different sources reset, and stale high health
does not force a high start. Unknown/raw/growing inputs retain ordinary
maximum behavior rather than inventing identity. Strict bounded files,
atomic replacement and exact generation fencing protect custody. A reduction
is persisted before it is sent. Primary video options precede the primary
output; a secondary caption tap must not steal their scope. Stock owns all
media bytes, FLUSH and file-relative time. No extra producer or Core change.

## AUDIO-SELECT-001 selected audio (development)

Optional numeric `audioSelectionRevision=1` is advertised independently of
output options. New callers send `outputRevision=1`, `audioSelectionRevision=1`,
`audioStreamIndex=-1` (automatic) and optional BCP-47 `audioLanguage` at start.
An explicit nonnegative index is the source FFprobe **absolute stream index**,
not an audio ordinal, decoder track-group ID or the single output track index.
Automatic chooses preferred language, then default/primary audio in stable
source order. An explicit track wins and a missing explicit track refuses
before allocating a producer. No audio is valid for an automatic silent source.

Responses contain `audioSelection` with revision, selectedStreamIndex and the
source inventory (streamIndex/codec/language/title). `outputAudioStreams` is
the mapping contract, not observed packet/decoder evidence; `effectiveOutput`
separately reports observed `audioStreamCount`. Exactly one audio stream is
mapped for negotiated clients. Codec/bitrate Source options refer to that
selected stream, not the first unused track. Automatic resolution is pinned
to its source identity across seek and adaptive replacements.

An owned `/v1/direct/restart` may carry `audioSelectionRevision=1` and an
explicit `audioStreamIndex` to change tracks at the supplied file position.
Invalid/stale choices retain current playback; existing replacement ownership,
caption leases, cancellation and transport rules apply. Switching audio may
restart the producer; a bitrate-only in-place reset does not. Old clients and
unnegotiated Copy retain their existing all-track map. Normal playback never
requires MCP, and stock Core/FFmpeg, native runtime and shared INI stay intact.

Web's existing AudioTrackPolicy/StreamPlan already emits one selected map;
WEB-140 verifies that production route rather than replacing it with Android's
API. Source indices must be reset on a different recording, while a persistent
language preference remains. Android AUDIO-007 qualifies native menu/seek/rate
integration independently. Provider/host proof does not certify a device.

## TRANSPORT-005 caption-safe Push pipeline

Optional `pushPipelineRevision=1` is independent of continuous runtime bitrate
control. POST `/v1/push/pipeline` accepts the same bounded output parameters as
`/v1/push/reserve` and returns an opaque token/public named-quality format, not
a media URL. It permits the native `pushCaptionWaitRevision=1` hint only on
Linux completed-file encodes. Core rebuilds before sending FLUSH, so a profile
may wait at most two seconds for the existing caption client to reserve its
replacement listener. Actual claim, not this flag, enables GPU decode/filter.
Absent taps keep conservative caption-safe decoding. Old callers have no new
wait; engines, authoritative INI and stock Core are unchanged.

Pipeline-only leases return `fixed_rate_pipeline`; buffer reports keep their
bounded ownership alive but never adjust bitrate, and explicit rate requests
refuse. Existing runtime leases retain exact-generation QSV control. Teardown,
expiry and restart profile cleanup are shared; no duplicate producer/service
or guessed PID/source association is introduced. This is optional processing
negotiation, not HLS or all-platform hardware qualification.

## TRANSPORT-003 continuous Push (development qualification)

This is control-only: stock MiniPlayer/FFMPEGTranscoder own the continuous
MPEG-TS media socket, source, seek/restart and file clock. Android cannot safely
write another process's encoder stdin through the existing MiniClient protocol.
Neither filenames, last-job status, a PID guess nor an HLS reservation proves
that ownership. The unchanged stock compile-contract FFMPEGTranscoder bytecode
first looks up `media_server/transcode_quality/<selected-format>` through
Sage.get, before parsing ordinary format fields. The optional plugin uses public
SetProperty/RemoveProperty calls to register a bounded named profile; no Core
class, bytecode, server installation file or original FFmpeg is modified.

Numeric `continuousPushRevision=1` requires the matching native runtime and
site in-place opt-in, actually usable qualified QSV/NVENC and the standard runtime status
directory. Custom status directories decline control rather than guessing.
POST `/v1/push/reserve` accepts only typed output/range
values and returns a private HTTP token plus a non-secret selected format.
Only that profile carries a random public owner handle into its own MIM argv.
Every native invocation creates a new generation mailbox; seek restarts cannot
reuse old commands. Multiple fresh generation claims refuse rather than choose
one by PID/age. POST buffer reports reuse BufferAdaptiveController's min/max,
warmup, hysteresis, cooldown and leased commissioning override. No measured
bandwidth input or permanent rendition ladder is introduced.

Runtime scope is Linux H.264 QSV/NVENC or Windows H.264 NVENC file input, explicit in-place client
selection and enabled site policy. Require the encoder's matching target/reset
AND two seconds of subsequent produced media before applied acknowledgement.
Ambiguous writes/ACK hold control, never replay a bitrate delta. Missing/old/
disabled providers, unsupported output/players, live inputs and stream-switching
selection retain fixed-rate stock Push with an honest diagnostic. This is NOT
HLS, raw-pipe support, all-GPU qualification or a live/WAN claim. Source audio
codec/bitrate requests remain unavailable on ordinary stock Push. Blank/Source
channels preserve the stock stereo -ac2 default; omitting it caused a physically
reproduced AAC PCE5.1 decoder initialization failure, corrected in this provider.

The HTTP token is not placed in the Core format/argv; only the random public
profile handle is. Requests/status contain no source path or arbitrary command.
STOP/disconnect removes just the owned public profile/authorization; normal
stock media teardown remains authoritative. Startup retires only exactly named
abandoned profiles. Ambiguous process-generation checks refuse control. Native
stop removes only exactly known owned generation files after exit; foreign
contents and symlinks remain untouched. TRANSPORT-003 now qualifies six affected
Non-Pro/stock232 rows and measured same-generation output changes. See compact
results for build/row provenance and limits; qualification is not inferred from
compilation or acceptance of an HTTP command.

Development24; stock Linux232 qualification only where explicitly recorded.
This is the existing FFmpeg Plugin/MIM owner, not a new Web/Android service.
Neither client requires the other client, Client Extension or MCP for normal
playback. Keep stock Sage.jar, original FFmpeg and native Core unchanged.

## Negotiation and ownership

Shared buffer-policy recovery requires ten spaced, non-buffering observations,
at least5s reserve, at least75% of the observed high-water mark and no more than
1500ms cumulative loss across that window. Normal segment refill oscillation
must not reset it on every adjacent sample. Responsive HLS is intentionally
paced about6s ahead; requiring8s would make recovery impossible. Preserve the
existing cooldown, min/max, producer-health and separate two-attempt manual-test limit. No client
buffer/startup-burst increase or measured-bandwidth input is required for that
recovery controller. Optional forward-reserve negotiation below is independent.

Development0.1.28 / MIM0.4.15 adds `mimDirect.responsiveHlsRevision=1`
only when the installed wrapper advertises the same numeric capability.
An explicit Transcode start may then send `hlsProfile=responsive`. Omitted
keeps legacy behavior; unknown profile, Copy/profile combinations and an old
wrapper refuse the request without leaking private flags to FFmpeg.

The accepted response exposes `hlsProfile`, `segmentTargetMs`,
`startupBurstSeconds` and `startupReadyMs` (publication/probe wait, not displayed
video latency). Responsive uses one-second MPEG-TS segments, an equal-time
180-segment window, original optional subtitle mappings and forced keyframes.
Only MIM's actual H.264 QSV mapping adds `-forced_idr 1`; other encoders,
Copy, ordinary Fixed and legacy Direct are unchanged. The segment muxer is
retained because FFmpeg's HLS/WebVTT path cannot preserve DVB/Teletext PIDs.

By default, only independently proven completed recordings get a six-second initial read
burst; `-re` still bounds steady production. Real/unknown writers stay paced,
including when the client claims completed. FFmpeg documents the bounded
[initial read burst](https://ffmpeg.org/ffmpeg.html#Advanced-options).
Seek and quality candidates inherit the profile and recheck writer truth.
Readiness checks run every20ms for at most the first2s, then the existing50ms;
header-only/undecodable segments are still rejected. No input/keyframe/CPU
change is imposed on older clients or existing sessions.

HLS-BUFFER-001 adds optional numeric `mimDirect.hlsBufferRevision=1`. After
negotiating it, responsive HLS clients may send `bufferAheadMs` from0..20000
(non-responsive positive values and out-of-range values are rejected). Omitted
or0 preserves the six-second default. For independently confirmed completed
files only, a positive request selects `max(6, ceil(bufferAheadMs/1000)+3)`
seconds of initial burst; steady production remains paced. Responses expose
`bufferAheadTargetMs`; owned seek and quality candidates retain the intent and
independently recheck writer status. This is a bounded production allowance,
not a promise that the decoder or network can fill that reserve immediately.
No shared INI, original FFmpeg, native wrapper or stock Core change is needed.

DIRECT-SEEK-003 adds two independent numeric capabilities:
`shortHlsSegmentRevision=1` accepts `hlsProfile=responsive_fast`, and
`hlsBufferExtendedRevision=1` extends the optional `bufferAheadMs` ceiling to
30000. The fast profile keeps the response's `hlsProfile=responsive` contract
but reports `segmentTargetMs=500`; it forces half-second keyframes and uses a
360-entry half-second playlist so the retained time span stays near 180 s.
Omitted capability/profile requests retain the one-second/20000 policy.
Only confirmed completed files can use the larger bounded initial burst;
active or unknown writers remain paced even if the client supplies a reserve.
The response also reports `preflightMs`, `launchMs`, `captionClaimMs`, and
`totalStartMs` beside `startupReadyMs`. These are server phases, not end-to-end
first-video measurements. Updated Android Media3/Exo may refill close to their
configured 30 s ceiling only when that completed HLS session confirms the
full 30000 ms reserve; neither the reserve nor the ceiling guarantees that a
future target is downloaded. See DIRECT-SEEK-003's focused physical result.

Android explicitly starts this profile at the representation origin (or its
existing quality join position), never the HLS library's default live edge.
It shortens only the startup reserve to at most250ms, preserving configured
lower reserves, max/rebuffer bounds and native play/pause decisions. The
negotiated completed-file refill exception above is the only min-buffer change.
Missing support uses legacy HLS, not a false responsive acceptance. These are
development automated/CPU-qualified features; physical GPU/Android/WAN and
Windows runtime acceptance are not claimed by the capability flag.

Read `/v1/capabilities` before opting in. Missing, disabled, old, incompatible
or failed optional APIs retain the established native stock playback route.
Ignore unknown additive fields; do not infer support from a version label.
An opaque `sessionToken` identifies one authorized source/load, not a file path
that a client can reuse for another source. Do not log tokens/media URLs.
POST operations are explicit ordered mutations; no automatic replay of start,
prepare or seek after a lost response. Read-only publication requests may be
retried inside their original deadline. Exact commit retries are idempotent.

| Optional capability | Request/result obligation |
| --- | --- |
| `sessionQualityRevision=1` | Legacy `/v1/direct/quality` remains reduction-only; do not silently give old callers a presentation-ACK obligation. |
| `qualityStartRevision=1` | Ordinary start accepts session-local `videoKbps=250..50000`; omitted keeps6000. This is an immutable source ceiling, never a shared INI edit. |
| `qualityHandoffRevision=1` | `quality/prepare` reserves one candidate; playlist/API readiness does not retire the original. |
| `qualityRecoveryRevision=1` | Explicit `recovery=true` permits at most25% increase, never above the initial ceiling. Same60s cooldown and two consecutive unconfirmed attempts in either direction. Only an exact presented commit resets attempts; cooldown survives success/seek. |
| `qualitySeekRevision=1` | `quality/seek` atomically resolves exact old/candidate lineage for a superseding seek; a client must not guess the winning token or replay a seek. |
| `sourceProbeCacheRevision=1` | Server-side completed-source duration reuse only. No extra client request, client-supplied duration or cache lifetime assumption. |

Admission permits at most four Direct sessions and ONE globally pending
quality handoff. A candidate expires after45s including startup. Capacity,
hardware/preparation failure, explicit abort and expiry preserve the original;
superseding seek/STOP/source retirement cannot resurrect an old candidate.
Actual/unknown growing writers currently refuse adaptive handoff while keeping
ordinary playback available. Copy, DVD, native Push/Pull are not adaptive
transcodes. A submitted command or encoder name is not full-hardware evidence.

## Bounded replacement sequence

1. Prepare with exact old token, absolute `startMs` and target `videoKbps`.
2. Preserve old playback while verifying the candidate's publication and join
   point. Real-time Direct may require ahead preroll for a moving old stream;
   a truly stalled measured downshift may prepare at current position.
3. Attach only the current load's replacement. Commit exact old/new lineage
   only after a real current renderer-frame callback at/after candidate start.
   Do not manufacture an ACK from API readiness, a requested or held clock.
4. On commit, retire old producer; published files have ordinary15s grace.
   Abort only an uncommitted candidate. A lost commit response is ambiguous:
   reconcile exact lineage rather than blindly returning to an expired old URL.

This is temporary overlap, not a permanent rendition ladder. Client adaptation
is default off and uses existing body deliveries, not bandwidth-test encodes.
Hardware bitrate reconfiguration is not certified merely because MIM accepts
`videorateadapt`; bounded replacement is the qualified fallback.

## Completed-source duration bounds

For each nonzero start/seek, public writer truth must be strictly false before
reuse. Source AND ffprobe must remain regular files with stable file key, size,
modification/creation times. Before/after mismatch, unknown/live writer, missing
identity or probe failure never seeds a reusable duration.32entry in-memory LRU,
no TTL/disk/background scan; generation-clear fences in-flight probes. Unknown
inputs retain the original bounded probe. `durationProbeCache` is a closed
status (`hit`, `miss`, `not_needed`, or bounded bypass/unknown reason), never an
export of file identity. Seek clamping, source authorization, timeouts, caption
and producer policy remain owned by this service.

The same completed-file and tool-identity rule now applies to the source
stream/output metadata needed by revision-1 transcodes. `sourceOutputProbeCache`
reports its hit/miss/bypass state without exposing paths or identities. Every
request rechecks SageTV writer truth; live or unknown-writer inputs are never
reused. The first readable output segment's full FFprobe result can satisfy
the existing positive-width-and-height transcode readiness check, avoiding a
second equivalent FFprobe while retaining the narrow fallback on failure.

## Optional24 scrub-preview contract (consumer qualification in progress)

`sourcePreviewRevision=1` opts in to POST `/v1/direct/preview` with the current
Direct `token` and file-relative `positionMs`. It returns a bounded JPEG, not
another playback URL/stream. Headers `X-Vibe-Preview-Position-Ms` identify the
actual10s bucket and `X-Vibe-Preview-Cached` distinguishes reuse; never label
this bucket as an exact requested frame. GET cannot allocate thumbnail work.

An existing Web HLS owner must not create a Direct playback stream just to get
previews. Separately negotiate `sourcePreviewLeaseRevision=1`:

- POST `/v1/previews/reserve?source=<known-library-file>` returns an opaque
  `previewToken`,120000ms lifetime,10s bucket and32768byte bound. This lease
  cannot watch, seek, control, or produce an A/V stream. At most4 reservations.
- POST `/v1/previews/image?previewToken=<lease>&positionMs=<file-ms>` returns
  the same source-owned JPEG/header contract. Caller retains its current
  source/load guard; preview selection is NOT a seek or displayed-playback ACK.
- POST `/v1/previews/teardown?previewToken=<lease>` retires just that lease's
  image work/cache. Expiry/provider stop also retires it; stale leases refuse.

Both routes share ONE finite single-frame MIM job,3s process budget/32KiB
output/one decode thread,2s admission spacing and16JPEGs/512KiB memory. No
image files, work queue, background captures, new GPU playback stream or INI
changes. Source/MIM/FFmpeg/INI identities must remain unchanged and public
writer truth strictly false on every request. Playback handoff takes priority;
source retirement cancels outstanding image work. Windows, disabled MIM,
always-transcode or unisolated-child policies advertise revision0, not a false
capability. Missing/refused previews retain all normal native controls.

Manager24 is loaded on stock232. Java8/job/cache/HTTP boundaries plus actual
40s/10s image/cache/reference comparisons, teardown and120s lease expiry pass.
Android115/8f3e6c05 Media3 production menu/coexistence/seek-invalidation/reopen
also passes its affected Non-Pro25 row. Other consumers/fallbacks remain under
qualification; these sub-gates are not all-client feature closure. Previews
are optional navigation aids, never a requirement for playback/quality changes.

## Honest playback diagnostics

Android's on-demand `playbackExperience` schema1 retains up to64 lifecycle
events with source/operation generations. Requested/local acceptance and
owned-producer preparation are not renderer landing. Untagged first-frame
callbacks leave `presentedPositionMs` and `stockUiProcessedAtMs` null. Basic
stock Fixed can send only FLUSH: server file-relative time and decoder-relative
transcode epoch are different coordinates; never invent a client offset.
Web retains its own browser/native bridge state and actual presentation ACK;
Android must not depend on the Web API to obtain these diagnostics.

## Recorded validation boundaries

Provider22 API lifecycle/capacity/expiry/lineage tests and independent exact
VAAPI child decode/filter/encode overlap pass. Android115c90/Non-Pro25/stock232
measured constrained delivery down/up, both HTTP families, GSY delegates,
actual renderer commits, seeks/pause/captions, rollback/supersession and old/
missing capability/native/Copy fallbacks pass their scoped results. Capability
404 is not a whole-plugin uninstall test. Host-WebKit Web handoff/recovery is
separate from physical iPhone/WAN acceptance.23 cache API and affected Non-Pro
Media3/legacy metadata/seek/content/caption checks pass. Windows remains deferred, and none of
these receipts claims all-device, all-disc, audible sync or physical WAN parity.
Owning task ledgers/results remain authoritative; this is not publication.
# Optional in-place bitrate control (development)

FFmpeg Plugin 0.1.30 / MIM 0.4.16 initially qualified Linux H.264 QSV only.
MIM0.4.26 additionally negotiates Windows H.264 NVENC using
`runtimeBitrateWindowsRevision=1` and, for continuous Push,
`pushWindowsRevision=1`. Windows QSV is not qualified. Windows producer
selection also requires its kernel-owned `alive` marker; leftover generation
metadata after abrupt termination is not a live producer. Installed Windows
acceptance is tracked by FFMPEG-WIN-002/WEB-160/TRANSPORT-036, not Linux results.
MIM0.4.25 and the paired development plugin additionally negotiate Linux
H.264 NVENC with `runtimeBitrateNvencRevision=1`. Old wrappers/providers do
not acquire NVIDIA support merely by reporting the original protocol version.
RTX2060 qualification belongs to MIM-NVENC-002/FFMPEG-NVENC-002; it is not
HEVC/AV1, Windows, live-Push or all-NVIDIA-card certification. Existing engines
already implement NVENC's native reconfigure API; no engine rebuild, second
encode, codec/resolution/FPS change or encoder-process replacement is used.
Both the site's `stdinctrl.runtime_bitrate_control` and the client's session
opt-in must be enabled. Defaults remain off. Copy, raw pipe input, unsupported
encoders/platforms and older providers retain ordinary playback and the
existing bounded quality handoff. Normal playback never requires Core MCP.
Stock Sage.jar, bundled Core natives and stock FFmpeg remain unchanged.

`mimDirect.runtimeBitrateControlRevision=1` negotiates the optional start field
`runtimeRateControl=true`. Each owned status has `runtimeBitrateControl` with
revision, availability, state, requested/applied/ceiling kbps and request ID.
`POST /v1/direct/rate?token=...&requestId=...&videoKbps=...` sends one absolute
target; GET on the same route reads status. IDs are increasing safe integers;
same ID/target is idempotent, conflicting or older IDs are refused. Never log
bearer tokens or replay a relative encoder mutation after an ambiguous reply.

The shared controller owns the actual Process, not an externally supplied PID.
It requires a matching QSV reset receipt and subsequent produced video time.
NVENC requires the same owned encoder's context-mutation witness, exact native
average AND maximum bitrate-change receipts, no reconfigure error and more
than two seconds of subsequent produced media. A failure/timeout holds further
changes. These receipts are distinct from independent encoded-packet bitrate
measurement, which the settings diagnostic and qualification tests perform;
request acceptance alone is not measured bitrate proof. One producer and fixed
codec/resolution remain. Minimum command spacing is 15 seconds; recovery steps
are at most 25% and cannot exceed the initial session ceiling. Buffered segments
retain their original bitrate. Unconfirmed application holds further adaptation
without restarting a healthy decoder or blindly switching using stale metadata.

The Web Client reuses this Java protocol for its own Process; Android uses the
Direct HTTP owner or explicitly negotiated stock Push custody. Current
Fixed (Adjusted) decisions live in one shared MIM buffer-driven controller:
clients supply minimum/maximum and real buffer/underrun reports. There is no
measured-bandwidth prerequisite or competing client policy. The earlier
transfer-EWMA implementation is historical, not the current controller.
Pressure retention, hysteresis, cooldown and gradual recovery preserve user
bounds; body-transfer counters remain diagnostics, not invented bandwidth.

Policy reference designs: hls.js's
[fast/slow EWMA bandwidth estimator](https://github.com/video-dev/hls.js/blob/master/src/utils/ewma-bandwidth-estimator.ts)
and [ABR controller](https://github.com/video-dev/hls.js/blob/master/src/controller/abr-controller.ts),
plus Media3's [buffer/hysteresis-aware adaptive selection](https://github.com/androidx/media/blob/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/trackselection/AdaptiveTrackSelection.java).
Vibe's shared MIM policy serves Web/Android consumers; it changes one
encoder's bitrate, not a multi-rendition track-selection ladder.

Plugin settings / STVI Hardware Test offer **BITRATE TEST**. It runs a bounded
synthetic 6 → 2 → 2.5 Mbps encode, measures packets/timestamps and decodes output.
It checks recording/client/transcode activity, uses a private copied INI,
refuses concurrent playback and stores `reports/Vibe-Bitrate-Test-latest.json`.
This proves software-source/QSV-encode reconfiguration, not audio/captions,
full-GPU decoding, Windows or NVENC. The same optional diagnostic is available
to clients; it is not a normal-playback dependency.
