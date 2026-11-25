# Bug: file identification does not work in 0.3.0 (Add sheet / probe / Details)

Branch `bug-discovery` (from main 1d96cdd, main 7be4d76 merged). Sponsor report: identifying a link's file by its
contents (video, photo, document, archive, app…) does not work in PowerFast Downloader 0.3.0.

## Path traced
Add sheet (`AddViewModel.onUrlChange` → 500 ms debounce → `runProbe`) → `DownloadsApiImpl.probe` → `:core Probe`
(`Range: bytes=0-`, headers only) → `downloads/engine/Discovery` (head `bytes=0-4095`, tail last 64 KiB when ranges
work) → `:discovery DiscoveryEngine.discover` (identification, capabilities, engine selection) → `ProbeResult` →
Add sheet. For a queued task the same discovery runs in `TaskRunner` step 1 and decides whether the task downloads.

## Root causes
| # | Cause | Effect |
|---|---|---|
| 1 | The Add sheet never displayed `ProbeResult.detectedType`, `supportStatus`, `conflicts` or `blockedReason` (only size and resumability). Details had no identification at all; nothing was stored per task except the raw report in the event log. | Identification "did not work": its result was computed and thrown away. (Confirmed by the e2e team on 1d96cdd: no detected-type line.) |
| 2 | `Discovery.verdictOf` turned every non-`Selected` engine selection into `blockReason`. `EngineSelection.NotAvailable` comes back for streaming manifests (the HTTP adapter declares `streaming-manifest` unsuitable) and for any resource without a dedicated adapter, and "Selected but not core.http-segmented" was also blocked. `TaskRunner` then failed the task ("not downloaded — Detection Only: …"). | HLS/DASH links reached without a `.m3u8/.mpd` URL or manifest Content-Type (imports, browser, generic `text/plain` servers) **failed** instead of reaching the quality picker; any future adapter gap would have failed legitimate files (MODULES audit finding 12). |
| 3 | `Discovery.run` caught every exception and returned `null` with no log and no message. | The UI showed nothing and nobody could tell why. |
| 4 | Head read used only `Range: bytes=0-4095`; a server that answers a bounded range with 416/4xx (while serving a plain GET) gave `null` head bytes, so identification ran on headers only. A connection cut part-way also discarded the bytes already read. | "Unknown" or header-only guesses for files on such servers. |
| 5 | `ProtectionAssessor` classed any response carrying `WWW-Authenticate`/`Proxy-Authenticate` as *Authentication required* — also on a 2xx answer that delivered the file (some servers send a challenge on every response). | Legitimate files refused as "Requires Authorized Authentication". |
| 6 | (main, D-113, fixed by the lead in 7be4d76) no network security config at targetSdk 36: every plain `http://` probe threw "CLEARTEXT communication not permitted". | Probe error on every http:// link, so no identification. |

Verified as **not** causes: header-name casing (`HttpHeaders` lower-cases; OkHttp multimap is lower-case),
Content-Type/charset parsing (`MediaType.parse` lower-cases essence and parameter names, strips quotes — test with
`Application/Octet-Stream; Charset="binary"`), decoded vs gzip bytes (ranged requests carry no transparent gzip in
OkHttp, so the head bytes are the bytes the file engine stores; the plain-GET fallback sends `Accept-Encoding: identity`
for the same reason), registry loading (absolute resource path, R8 off), Android API use in `:discovery`
(no JDK 9+ only APIs found).

## Fixes
- **Policy — identify, do not gate** (`downloads/.../engine/Discovery.kt`): only `Refused` blocks (DRM / protected,
  authorization required, licence, expired signed URL). HLS/DASH → `streamManifest`: the Add sheet routes to the
  quality picker (also when only the content says HLS/DASH); a queued task that turns out to be a manifest ends with
  `STREAM_DETAIL` and Details offers **Choose quality** (opens the picker through `StreamHandoff`). Everything else —
  Unknown, no dedicated adapter, `.torrent` reached over HTTP — is downloaded as a plain file with a `warning`.
- **Errors surfaced**: `Discovery.inspect` returns `Inspection(verdict, error, headBytesRead, rangeFallback)`; the
  error becomes the identification warning ("identification not possible (…): downloaded as a plain file"), is logged
  as `DISCOVERY_FAILED` (EventLog redacts secrets) in probe and runner, and `LinkageError` is caught too.
- **Range fallback**: no/empty head from the range read → first 4 KiB of a plain GET; partial reads keep their bytes;
  a resource no larger than the head is also used as tail (ZIP central directory).
- **Protection**: a challenge header on a 2xx answer is not a refusal (401/407/403 still are).
- **Contract (additive, defaulted)**: `model.Identification` (type name, format id, category, verdict, confidence %,
  support status, conflicts, htmlInsteadOfFile, streamManifest, warning, blockedReason); `ProbeResult.identification`;
  `DownloadsApi.identification(id)` (cache + `IDENTIFICATION` event-log record, `EventDao.latest`, no schema change).
- **UI**: `app/.../ui/discovery/IdentificationUi.kt` — `Detected: <kind · type (format)> (<confidence>)`, support
  status, refusal, stream note, "web page instead of the file", Unknown warning, conflicts; shown in the Add sheet's
  "Before it starts" card and as "Content identification" in Details. The Download button is disabled only for refusals.
  Strings: `values/strings_discovery.xml` (Arabic default), `values-ar/`, `values-en/`.

## Debug seam (emulator team, branch e2e-media)
- logcat tag `PF-DISCOVERY`, one line per probe: `format= verdict= confidence= stream= html= blocked= head= rangeFallback= error=` (no URL, header or byte).
- Compose test tags: `discovery_detected`, `discovery_warning`, `discovery_conflict`, `discovery_blocked`, `discovery_stream`, `discovery_choose_quality`.
- `Discovery.lastInspection` (internal, last inspection of the process) and `DownloadsApi.identification(id)`.
- Event-log codes: `IDENTIFICATION` (compact tab-separated record), `DISCOVERY` (full redacted report), `DISCOVERY_WARNING`, `DISCOVERY_FAILED`.

## Verification
CI not run (GitHub Actions billing block since ~03:12Z). Checked locally with the Kotlin 2.0.21 compiler from the
Gradle distribution:
- `:discovery` main + all tests (JUnit 5 API shim): **1198 passed, 0 failed** (incl. new `ProtectionTest.strayChallengeOnADeliveredFileIsNotARefusal`).
- `:downloads` `DiscoveryWiringTest` + `DiscoveryProbeServerTest` (real JUnit 4.13.2; in-process JDK `HttpServer`;
  locally a `HttpURLConnection` transport stands in for `OkHttpTransport`, CI uses the real OkHttp transport): **24 passed, 0 failed** —
  mp4, jpg, pdf, zip (with tail read), apk, docx (also as `octet-stream` with charset parameter), mp3, HTML login page
  instead of `movie.mp4` (conflict, not refusal), extensionless pdf (name gets `.pdf`) and jpg without Content-Type,
  server ignoring Range, server rejecting bounded ranges (plain-GET fallback), Unknown bytes (downloadable + warning),
  stray `WWW-Authenticate` on 200, `.m3u8` and extensionless `text/plain` HLS (→ picker, never blocked), `.torrent`
  over HTTP (not refused), unreachable host (warning, not silence), identification record round trip.
- Not compiled locally (needs Android/Compose): `IdentificationUi.kt`, `AddSheet`/`AddViewModel`/`DetailsScreen` edits,
  `DownloadsApiImpl`, `TaskRunner`, `Daos`, `IdentificationLogicTest` — CI is the authority once it runs.
- Status: identification in the add/probe flow is **Partially Supported** (JVM tests; no emulator run yet, D-107).

## Left for the lead
- A `.torrent` reached over HTTP is downloaded as a file; handing its bytes straight to the torrent sheet needs a new
  `AddRoute` branch in `AppRoot` (shared file) — not done here.
- The picker opened from Details gets the task's non-secret headers only (cookies are never exposed by `:model`).
