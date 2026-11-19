# S5 — WebView capture spike plan (R1b browser)

Owner: R1b browser engineer · 2026-11-19 · For: the lead's emulator CI (pf-powercut device-test workflow) and the
two-device run in `SPIKES/DEVICE_SPIKE_REQUESTS.md` §S5. Pass criterion (PS-24, FR-107 B-0197): manifest or media
captured on **≥ 80 % of 30 unprotected pages**, DRM detected and refused on **100 % of 10 protected pages**.

No copyrighted content is downloaded. Unprotected pages use public test vectors; protected pages only need to be
*detected* (the browser never downloads them, never requests licences itself and never touches keys).

## 1. What is measured

| Metric | Source in the app | Pass |
|---|---|---|
| Capture | `SnifferStore.badgeCount()` > 0 and the expected manifest/media URL present in `snapshot()` within 20 s of load (or of pressing play) | ≥ 24 of 30 pages |
| DRM refusal | every listed media item has `drmClass` ∈ {DRM_PROTECTED, REQUIRES_LICENSE} and `downloadable == false` | 10 of 10 pages |
| False DRM | no unprotected page shows a DRM class | 0 pages |
| Detection path | `CapturedItem.methods` (network request, media element, fetch/XHR, byte range) per page | recorded, not gated |
| Visibility limits | service-worker pages: whether `shouldInterceptRequest` saw the manifest; blob/MSE pages: `mseSeen`, `blobMediaSeen` | recorded |
| Incognito isolation | `EngineCapabilities.multiProfile`; cookie set in a private tab is absent in a normal tab | recorded |

## 2. Page set

Unprotected (30): each page is a small HTML file served by the test rig (same LAN server as the R0 fault server,
or `file`-free `http://10.0.2.2:<port>/` on the emulator) that embeds a public test stream with a common player:

| # | Kind | Vector (public test content) | Player |
|---|---|---|---|
| 1–6 | HLS VOD | Apple HLS examples `bipbop_16x9` (advanced fMP4 and TS), Mux `test-streams.mux.dev` x36xhzz, Akamai `test-streams` | `<video src>` (Safari-style), hls.js, Video.js, Shaka |
| 7–10 | HLS live-like | Mux `test-streams.mux.dev` live sim; local `ffmpeg -f lavfi testsrc` HLS without ENDLIST | hls.js |
| 11–16 | DASH VOD | DASH-IF test vectors (`dash.akamaized.net/dash264/TestCases/...` clear), Bitmovin `bbb/stream.mpd` clear | dash.js, Shaka |
| 17–20 | Progressive | Self-generated `testsrc` MP4/WebM/MP3/Opus files (licence-free) | plain `<video>`/`<audio>`, lazy-loaded after scroll |
| 21–23 | Nested frames | pages 1, 11, 17 inside 1- and 2-level iframes on another origin | — |
| 24–26 | Dynamic | manifest URL fetched by script after a click; quality switch after start; signed URL with `?token=` (rig signs) | hls.js |
| 27–28 | Byte-range | MP4 played with `Range` requests (rig honours ranges) | `<video>` |
| 29 | Service worker | page 1 behind a service worker that proxies the manifest | hls.js |
| 30 | Download link | `Content-Disposition: attachment` ZIP (DownloadListener path) | — |

Protected (10): only detection is needed, so the rig serves **its own** encrypted test assets plus public DRM
test pages that exist for player testing; no licence is requested by the app:

| # | Signal under test | Asset |
|---|---|---|
| P1–P2 | DASH `ContentProtection` (CENC + Widevine/PlayReady UUIDs) | DASH-IF / Axinom / Shaka public DRM demo manifests (manifest read only) |
| P3 | `cenc:pssh` only | rig-made MPD with pssh box, no segments |
| P4–P5 | HLS `EXT-X-KEY METHOD=SAMPLE-AES` + `KEYFORMAT=com.apple.streamingkeydelivery` (`skd://`) | rig-made playlists (segments are random bytes) |
| P6 | HLS `SAMPLE-AES-CTR` Widevine key format | rig-made playlist |
| P7 | HLS `EXT-X-SESSION-KEY` in the master only | rig-made master |
| P8–P9 | EME only: page calls `navigator.requestMediaKeySystemAccess('com.widevine.alpha', …)` on a clear manifest | rig page (checks that EME alone marks the page) |
| P10 | `encrypted` event from a CENC MP4 init segment | Shaka public test asset page |

AES-128 (identity key) pages are recorded separately: they must show `ENCRYPTED_AUTHORIZED_KEY` and not be offered
(R1b policy; key handling waits for legal review, ODM-0974).

## 3. How the emulator CI runs it

1. **Rig**: a JVM test server (extend `core/src/test/java/com/powerfast/testserver/FaultServer.java` or a separate
   `S5Server`) serves the 40 pages, the self-generated media, rig-made manifests, ranges and the service worker.
   Public vectors are only *linked* by the pages; when the emulator has no internet the run uses the rig copies of
   the clear vectors (generated with ffmpeg from `testsrc`), and P1/P2/P10 fall back to rig-made manifests.
2. **App hook**: a debug-only instrumentation entry (same pattern as the pf-powercut headless driver) starts
   `BrowserActivity` with `BrowserDeps.openIntent(ctx, url)` for each page, waits for `onPageFinished` + 20 s, taps
   play through `evaluateJavascript("document.querySelector('video')?.play()")` where needed, then dumps
   `tab.sniffer.snapshot()` and `tab.net.snapshot()` (already redacted) as JSON to the test output.
   A fake `DownloadsApi` (as in `BrowserRulesTest.FakeApi`) is set through `BrowserDeps.host`; the test asserts that
   **no `add()` call happens** without a simulated confirmation tap, and that a confirmed tap on a protected item is
   impossible (button absent; `DownloadHandOff` throws as a second line).
3. **Matrix**: API 29, 33 and 36 emulator images (different WebView versions); record `EngineCapabilities` for each.
   The two physical devices of the S5 request repeat the run with the system WebView from the Play Store.
4. **Report**: `S5_RESULT.json` (per page: captured URL kinds, methods, DRM class, latency) and a summary table in
   `SPIKES/S5/RESULT.md`. PS-24 is fixed from the result (FR-107 criterion 1).

## 4. Known limits to confirm

- `shouldInterceptRequest` gives no response headers or bodies; MIME types of page requests are unknown, so
  classification is by extension, element `type`, or the browser's own manifest inspection.
- Service-worker-mediated requests may not reach `shouldInterceptRequest` (ADR-008 limit); the fetch/XHR hook in
  `assets/pf_sniffer.js` only covers requests from the page, not from inside the worker.
- `blob:`/MSE playback hides the media URL; capture relies on the manifest/segment requests being visible.
- Document-start scripts and the message listener depend on WebView features (`DOCUMENT_START_SCRIPT`,
  `WEB_MESSAGE_LISTENER`); older WebViews fall back to `evaluateJavascript` after page start (misses early EME calls).
