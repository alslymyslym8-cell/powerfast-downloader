# Bug: HLS / DASH links do not open the quality picker (PowerFast Downloader 0.3.0)

Branch `bug-streams` (from main 1d96cdd, main merged again at 7be4d76 / D-113). Status per D-107:
**Partially Supported** — JVM-tested end to end (probe → plan → download → join) against an in-process server;
the Android path (intent → picker → merge service → publish) still needs the emulator run (branch `e2e-media`).

## Symptom

The sponsor reports that HLS (`.m3u8`) and DASH (`.mpd`) video links do not open the quality picker and that
streams do not work.

## How a link travels (traced end to end)

| Entry | Path on 0.3.0 | Where it broke |
|---|---|---|
| "Open with" from another app (VIEW) | `AndroidManifest.xml` filters → `MainActivity` → `Capture` → add sheet | **No filter claimed HLS/DASH.** The MIME filter lists `video/*`, `audio/*`; `application/vnd.apple.mpegurl` and `application/dash+xml` are neither, and the path filter had no `.m3u8` / `.mpd`. The app was never offered. |
| Share / paste in the add sheet | `AddViewModel.onUrlChange` → `.m3u8`/`.mpd` by URL → `AddRoute.Stream` → `StreamPickerHost` | Worked for `.m3u8`/`.mpd` URLs. Links **without the extension** went through the plain probe; only the exact HLS/DASH Content-Type routed. Playlists served as `text/plain` / `application/octet-stream` (common on CDNs and APIs), or recognised only by the discovery engine, were **added as plain files**. |
| Browser hand-off | `BrowserBridgeService.ADD` → `StreamHandoff.isManifest(url, null)` | **URL extension only.** Tokenised CDN manifests (`/play?id=…`, `index.php`) went to the HTTP queue; the MIME type the browser saw was not sent, and the name suffix the browser adds was skipped when the guessed name already had a dot. |
| Probe | `StreamsHost.probe` → `StreamsEngine.probe` → `StreamResolver.probe` | (a) **Plain `http://` refused** at targetSdk 36 (fixed on main by the lead, D-113). (b) **Relative URIs resolved against the URL as typed, not the URL after redirects** — any short link or CDN redirect into another folder produced 404s for every variant ⇒ "link expired". (c) Network errors (DNS, TLS, timeout, proxy, cleartext) were reported as **"The stream's playlist could not be read."** with no cause; the message was dropped by the picker. (d) If the first variant of a master could not be read, the whole probe failed. (e) `EXT-X-DEFINE` QUERYPARAM / IMPORT left `{$var}` in URIs; an `EXT-X-BYTERANGE` without `@offset` on the first part was refused. |
| Picker | `StreamPickerHost` → `QualityPickerSheet` | Shown only after the probe; a refusal showed only the generic reason text, no detail, no retry. |
| Running job | `StreamsEngine.runJob` → `StreamDownloader` → merge | Failed rows: engine codes such as `UNKNOWN` or `StreamFailure.NETWORK` / `HTTP` / `KEY` are not `RefusalReason` names, so the row said only "Failed". Loss of the downloads host (Android 15 dataSync limit) was ignored (`onHostReleased` empty): jobs kept running unprotected. |
| Merge service | `StreamMergeService` (`dataSync|mediaProcessing`, permissions declared, channel created) | `startForeground` could throw on Android 14/15 (mediaProcessing budget used up, type not allowed) and **crash the app**. |
| Publish / list | `StreamsHost.publish` → `DownloadsShared.publish`; `StreamsSection` above the Downloads tab | No defect found. |

## Root causes and fixes

1. **Intent filters** — `app/src/main/AndroidManifest.xml`: two new VIEW filters (http/https): by type
   (`application/vnd.apple.mpegurl`, `application/x-mpegurl`, `application/mpegurl`, `application/dash+xml`,
   `video/vnd.mpeg.dash.mpd`) and by `.m3u8` / `.M3U8` / `.mpd` path (query strings are not part of the path, so
   signed links match). A VIEW whose type is HLS/DASH goes straight to the picker (`IncomingCapture.streamFromView`),
   so the type is not lost on the way through the add sheet.
2. **One routing decision** — new `integration/StreamRouting.kt` (pure, JVM-tested): body signature
   (`#EXTM3U`, `<MPD`, BOM / XML declaration skipped) → MIME (any case, parameters) → discovery verdict
   (`… (hls)`, `… (dash-mpd)`) → URL (`.m3u8`/`.mpd` with query, fragment, `;jsessionid`; `format=m3u8|mpd`;
   `manifest(format=m3u8-aapl|mpd-…)`) → suggested name. `StreamHandoff.isManifest` delegates to it.
3. **Add sheet** — `AddViewModel.runProbe` decides HLS/DASH *before* showing a plain-file result: Content-Type,
   discovery, the final URL after redirects; when the type is generic or the probe failed, `StreamsHost.sniff`
   reads the first 4 KiB. `submit()` also routes on the name and the discovery verdict.
4. **Browser hand-off** — `BrowserBridgeService.ADD` uses the MIME type (`K_MIME`, the same key the MIME-aware
   client on `team-r1b-complete` sends — not duplicated here), the name, and a 4 KiB sniff when nothing else
   decides. `BrowserController.candidateFor` always appends `.m3u8` / `.mpd` to manifest names.
5. **Resolver** — `StreamResolver.fetchDoc` returns the final URL; every playlist and MPD (probe and plan) resolves
   relative URIs against it; `StreamManifest.sourceUrl` stays the original link so re-reads follow the redirect
   again. Transport failures become the new `RefusalReason.NETWORK` with the cause (`network: …`); HTTP 401 / 403 /
   404 / 410 keep their reasons (URLs no longer copied into messages). The master probe tries up to three variants.
   `HlsParser`: QUERYPARAM and IMPORT defines (master defines carried in `StreamManifest.hlsDefines`), first
   BYTERANGE without offset starts at 0. MPD without Period is refused as MALFORMED instead of crashing.
6. **Errors shown with a reason** — `QualityPickerSheet`: reason text (new NETWORK string, ar/en), a "Details:"
   line with the technical cause, a **Try again** button for NETWORK / LINK_EXPIRED / MALFORMED / AUTH. Stream rows
   show the engine message when the code is not a refusal reason. `StreamsEngine.probe` never throws.
7. **Host loss** — `HostLossPolicy` + `StreamsHost.hostedWork`: on `onHostReleased` the fetching jobs (queued,
   resolving, downloading) pause at their segment journal and keep asking for a host; on `onHostAttached` they
   resume. A running merge keeps its own mediaProcessing service. A user pause / cancel wins.
8. **Merge service** — `startForeground` wrapped: a refusal logs and stops the service; the merge continues in the
   engine coroutine (it already ran inline when `startForegroundService` was refused).

## Verification

- `streams-core/src/test/kotlin/com/powerfast/streams/StreamsEndToEndTest.kt` — 15 tests, self-made playlists/MPDs
  and seeded random bytes from an in-process JDK HTTP server (no third-party media): master HLS with 3 variants +
  audio group (video + English audio joined byte-exact), media-only playlist, fMP4 HLS with EXT-X-MAP, DASH
  SegmentTemplate (`$Number%05d$`, video + audio), DASH SegmentBase with a synthetic sidx (joined file equals the
  original), redirects (master, media, MPD) with relative URIs, signed query-string URLs (403 without the token),
  EXT-X-DEFINE QUERYPARAM and IMPORT, playlists served as `text/plain`, `application/octet-stream`, MPD as
  `text/xml`, BYTERANGE without offset, network error → NETWORK, 404/403/HTML → LINK_EXPIRED / NOT_A_STREAM,
  variant fallback, BOM / XML declaration.
- `app/src/test/kotlin/com/powerfast/downloader/integration/StreamRoutingTest.kt` — 6 tests: URL forms, MIME
  case/parameters, body signatures, after-probe evidence order, browser names and sniff decision, host-loss policy.
- **CI not run (GitHub Actions billing block since ~03:12Z).** Checked locally instead: all :streams-core
  sources and the 6 existing + 1 new test classes compiled with Kotlin 2.0.21 and run with a local harness
  (OkHttp replaced by a JDK HttpURLConnection transport and an `HttpUrl` stub; harness kept outside the repo):
  53 tests, 52 pass, 1 harness artefact (`assertEquals(Int, Long)` overload missing in the stub; passes under JUnit 5).
  `StreamRouting` + `HostLossPolicy` + `StreamRoutingTest` compiled and passed (6/6). Android modules (:app,
  :streams, :browser) were reviewed but **not compiled** — the first CI run must confirm them.

## Debug seam for the emulator team (branch `e2e-media`)

- Real path: `adb shell am start -a android.intent.action.VIEW -d http://10.0.2.2:8000/master.m3u8`
  (or `-t application/vnd.apple.mpegurl -d http://10.0.2.2:8000/play?id=1` for a typed link without extension).
- Debuggable builds only: `adb shell am start -n com.powerfast.downloader/.MainActivity -a com.powerfast.downloader.debug.PICK_STREAM --es url <manifest>`
  opens the picker like a browser hand-off (`IncomingCapture.ACTION_DEBUG_PICK_STREAM`).
- Compose test tags (`QualityPickerTags`): `pf_quality_picker`, `pf_stream_refusal`, `pf_stream_refusal_detail`,
  `pf_stream_download`.
- Logcat tag `PfStreams`: one line per probe — `probe ok host=… protocol=… variants=… audio=… subs=…` or
  `probe refused host=… reason=…` (host only; no path, query, headers or cookies).
- `StreamRouting` is pure Kotlin and can be called from instrumented tests; `AddViewModel.streamKind` says which
  engine the add sheet chose.
- Cleartext test servers on 10.0.2.2 work since D-113 (network security config on main).

## Merge notes for the lead

- `BrowserBridge.kt` conflicts with `team-r1b-complete` on `StreamHandoff.isManifest` (theirs:
  `BridgeListRules.isManifest(url, mime)`; ours: `StreamRouting.isStream(url, mime, name)`) and on the ADD branch
  (both read `K_MIME`). Keep ours for the decision (it adds the name and sniff) and their client for sending `K_MIME`.
- Additive contract changes: `RefusalReason.NETWORK` (new last value), `StreamManifest.hlsDefines`,
  `HlsMasterPlaylist.defines`, `HlsParser.parse(…, imports)` — all with defaults.
