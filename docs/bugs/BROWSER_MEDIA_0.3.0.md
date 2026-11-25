# BUG-BROWSER-0.3.0 — built-in browser: media detection, "media found", long-press "download image"

Reported by the sponsor on 0.3.0: in the built-in browser the media button / detected videos and audio do not
work, and long-press on an image → "Download image" does not work.
Branch `bug-browser` (from main 1d96cdd; main 7be4d76 and `team-r1b-complete` (proxy fail-closed, f924f55) merged). Status: **Partially Supported** (D-107): fixed and
JVM-tested; the emulator test (branch `e2e-media`) has to confirm it on a device. **CI not run (GitHub Actions
billing block since ~03:12Z)** — the JVM tests were compiled and run locally with Kotlin 2.0.21 (see "Verification").

## Path read end to end

`BrowserActivity` (process `:browser`) → `BrowserController` → `WebViewEngine` (settings, `addWebMessageListener`
`pfBridge` / `addJavascriptInterface` fallback, `addDocumentStartJavaScript(pf_sniffer.js)`, `shouldInterceptRequest`,
`DownloadListener`, `OnLongClickListener` + `getHitTestResult`) → `SnifferStore` / `MediaClassifier` / `ScriptReports`
→ `MediaButton` / `MediaSheet` / `LongPressSheet` / `DownloadSheet` → `DownloadHandOff` → `BrowserDeps.host`
(`PowerFastApp` sets it in `:browser` too) → `BrowserBridgeClient` (Messenger, bound, not exported, uid-checked) →
`BrowserBridgeService` (main process) → `Downloads.api` / `StreamHandoff` → quality picker.

## Root causes and fixes

| # | Root cause | Fix | Verified by |
|---|---|---|---|
| 1 | No network security config: at targetSdk 36 every `http://` page, http media and the http manifest inspection (`InspectFetcher`) were refused (`ERR_CLEARTEXT_NOT_PERMITTED`), so nothing on http sites could be detected or downloaded. | Lead's fix on main (D-113, 7be4d76): `network_security_config.xml`, cleartext allowed, system CAs only. Merged here. | Lead / CI on main |
| 2 | Media whose URL has no media extension (`…/stream?id=1`, signed CDN links, `…/video/123`) was dropped: `<video>`/`<audio>` sources reported by the sniffer script were classified by URL only → `NONE` → never listed. Manifests served from extension-less URLs (hls.js/dash.js/shaka via fetch/XHR) were also never seen. This is the common case on real sites. | `pf_sniffer.js` sends the element's tag (`video`/`audio`) with `el` and `meta` reports and observes the response `Content-Type` of fetch/XHR for **manifests only** (mpegurl, dash+xml; never segments; the page gets the same Response/XHR). `ScriptReport.kind()` makes an element source video/audio by its tag; manifests keep their kind. `meta` (loadedmetadata) now also adds the item when it was not known. | `BrowserMedia030BugTest` (element/meta/content-type cases, DRM page still refused); JS run in a stub harness (node) |
| 3 | `onPageStarted` cleared the whole media list, but WebView delivers it late on the main thread — after the new page's first media requests (request thread) and script reports already arrived. Those were wiped. | The main-frame request is recorded (`NavigationStart`) in `shouldInterceptRequest`; `onPageStarted` calls `SnifferStore.resetForNavigation(start)`, which keeps entries first seen at/after the start (incl. EME of the new page, so DRM stays refused) and drops older ones. Unknown/mismatched start → old behaviour. A media URL opened as the page itself is listed too. | `BrowserMedia030BugTest` (race, EME kept/dropped, reset-point fallbacks, grouping kept) |
| 4 | Pages controlled by a **service worker**: all their subresource requests are made by the worker and never reach the tab's `WebViewClient.shouldInterceptRequest` → the sniffer saw none of them. Same gap let those requests bypass ad blocking and the fail-closed proxy rule (ADR-019). | `ServiceWorkerControllerCompat.setServiceWorkerClient` (feature-checked): fail-closed → empty response; otherwise ad-block decision and sniffer observation through the selected tab's listener (`setServiceWorkerListener`, set on tab select). | Code review (Android API; no JVM seam). Emulator test needed |
| 5 | Long press did nothing when `getHitTestResult()` answers `UNKNOWN_TYPE`: image under a transparent overlay/link wrapper, CSS background image, lazy-loaded image wrappers, or a `<video>`/`<audio>`. Only `IMAGE_TYPE`, `SRC_ANCHOR_TYPE`, `SRC_IMAGE_ANCHOR_TYPE` were handled. (The listener itself is registered: `setOnLongClickListener`; no context menu is needed.) | Touch-down point is kept; on other types a read-only script hit test (`LongPressScript`: `elementsFromPoint`, visual-viewport aware) finds image, link and media URLs; the sheet then offers "Download image" and, for video/audio, "Download media" / "Copy media link" (through the sniffer, so EME/DRM rules apply; blob/MSE → opens the media list). Text selection is untouched. | `BrowserMedia030BugTest` (parse, schemes, touch point); JS syntax-checked with node |
| 6 | A manifest detected at an extension-less URL and handed to the main process was added as a plain file (the bridge chose the quality picker by URL extension only) → the playlist text was downloaded. | The browser always names manifests `….m3u8` / `….mpd`; `StreamHandoff.isManifestHandOff(url, name)` decides by URL or name. | `StreamHandOffTest` (app) |
| 8 | (Static audit) The `pfBridge` object exists in every frame (origin rule `*`, needed because embedded players live in third-party iframes), so any script of any frame — ads included — could post fake "media found" reports. | Per-tab random token (`ScriptAuth`, 128-bit SecureRandom) is written into the document-start script and sent as `"k"`; the engine drops every message without the exact token before parsing (both `addWebMessageListener` and the `addJavascriptInterface` fallback). The sniffer keeps private references to `postMessage` and `JSON.stringify`, so page scripts wrapping them cannot read the token. Accepted reports stay data only (http(s) URLs; listed, never fetched or downloaded without the user's tap and the DRM rules). Residual: the fallback for WebViews without DOCUMENT_START_SCRIPT injects late (after page scripts). | `ScriptAuthTest` (right/wrong/missing/duplicate token, size limit); node harness shows the page cannot see the token through `JSON.stringify` |
| 7 | `TabState.engineTab` was a plain field read by Compose: a tab whose engine was (re)created without another state change (renderer crash → retry) could stay blank. | `engineTab` is Compose state. | Code review |

### Checked and found correct (not causes)
- `BrowserDeps.host` **is** set in `:browser` (`PowerFastApp.onCreate` returns early but sets it first); `browserDownloads` returns the bridge client there, so `downloadsConnected` is true. Bridge service declared, not exported, uid check, `startActivity` for the picker happens while the browser window is visible.
- JavaScript on by default, DOM storage on; `pfBridge` added in the tab's `init` before any load and never removed; the sniffer is a **document-start** script (all frames), not `onPageFinished` (that is only the fallback for WebViews without DOCUMENT_START_SCRIPT).
- Floating button recomposes from `snifferVersion`, bumped on the main thread; capture setting default **on** (`captureMedia = true`).
- D-106: browser `Protection.downloadable` / `DrmClass.offerable` use the same `StreamPolicy.CLEAR_KEY_AES128` as :streams (existing `DrmClassificationTest`).
- `DownloadListener` → confirmation sheet → bridge is intact (`tappedLinksToEditor` default on).

### Known limits (unchanged, by design)
- MSE/blob players whose segments and manifest URLs carry no extension and no manifest Content-Type stay invisible apart from the "MSE/blob" diagnostic; no response bodies are read.
- Service-worker requests are attributed to the selected tab.
- The script hit test runs in the main frame only (cross-origin iframes cannot be read).

## Test seams for the emulator test (branch `e2e-media`) — debug builds only

Source set `browser/src/debug/` (not in release): receiver `com.powerfast.browser.debug.BrowserDebugReceiver`,
process `:browser`, guarded by `android.permission.DUMP` (adb shell has it; apps do not).

```
# open a page (exported VIEW alias; also starts the browser)
adb shell am start -a android.intent.action.VIEW -d "https://example.test/page.html" \
  -n <applicationId>/com.powerfast.browser.ui.SystemBrowserEntry
# open a URL in a new tab of the running browser
adb shell am broadcast -a com.powerfast.browser.debug.OPEN_URL --es url "https://example.test/x.html" \
  -n <applicationId>/com.powerfast.browser.debug.BrowserDebugReceiver
# read the detected media (result data = JSON)
adb shell am broadcast -a com.powerfast.browser.debug.DUMP_MEDIA \
  -n <applicationId>/com.powerfast.browser.debug.BrowserDebugReceiver
# long press (then DUMP_MEDIA shows "longPress")
adb shell input swipe X Y X Y 1500
```
`DUMP_MEDIA` result code 1 and data like
`{"page":…,"capture":true,"downloadsConnected":true,"badge":1,"eme":false,"mse":false,"items":[{"url":…,"kind":"VIDEO","role":"MAIN","top":true,"downloadable":true,"drm":"UNENCRYPTED","methods":["MEDIA_ELEMENT"]}],"longPress":{"link":null,"image":"https://…/a.jpg","media":null}}`;
result code 0 + `{"error":"browser not running"}` when no browser activity exists. URLs are redacted (`Redact.url`).
The pure builder is `MediaDump.json` (JVM-tested); the live controller is reached through `BrowserDebugHooks`.

Suggested e2e pages: `<video src="/stream?id=1">` (no extension, #2), hls.js page loading `/playlist?id=1`
served as `application/vnd.apple.mpegurl` (#2/#6), a page with a service worker that proxies fetches (#4), and
`<a><div style="background-image:url(a.jpg)"></div><span class=overlay></span></a>` for the long press (#5).

## Verification
- Local (CI blocked): `browser` logic + tests compiled with kotlin-compiler 2.0.21 against `:model` and
  `StreamModels.kt`; JUnit 4: **65 tests OK** (all `browser/src/test`, incl. 14 new in `BrowserMedia030BugTest`, 3 in `ScriptAuthTest`): **71 tests OK** after the merge;
  `StreamHandOffTest` OK. Android-dependent files (engine, controller, UI, debug receiver) reviewed only — CI must
  compile them (`:browser:assembleDebug :browser:testDebugUnitTest`, `:app:testDebugUnitTest`).
- `pf_sniffer.js` executed in a node stub harness: element (`tag`), fetch and XHR manifest reports emitted as expected.
