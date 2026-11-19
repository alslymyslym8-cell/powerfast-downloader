# Browser Media Instrumentation — discovery inside the built-in browser

| Field | Value |
|---|---|
| Directive | §6.1–§6.5, §14.2, §19.4, §20.3 item 32, §24 items 7–9; AR-03 (advanced browser network diagnostics) |
| Decision | D-105 (b): R1b adopts the media discovery panel fields and grouping of §6.5 and the seven-class protection classification |
| Builds on | `Browser_Content_Detection_Architecture.md` (BCD) §1–§7, ADR-008 (System WebView behind `BrowserEngine`, process `:browser`), ADR-018 (ad blocking), ADR-019 (proxy), `System_Architecture.md` §6 (process model) |
| Code | `:browser` on branch `r1b-browser` (CI run 44462917778, 131d009, green): MediaClassifier, Sniffer, correlation, DrmClassification, BrowserRules, Compose media panel (66ff4f9); spike plan `docs/S5_Capture.md` |
| Registry | `MASTER_BROWSER_RESOURCE_REGISTRY.csv` (31 resource types: the 20 of §6.1 plus 11 additions) |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED. *Implemented* = JVM logic tests; no WebView capture rate has been measured (S5) |

**ملخص عربي.** المتصفح المدمج يعتمد على WebView النظام في عملية منفصلة، ولا يرى أجسام الطلبات (BCD WV-1)، وروابط blob وMSE ليست روابط قابلة للتنزيل (WV-2). لذلك يجمع الأدلة من ثلاثة مصادر مسموحة: مراقبة الطلبات عبر shouldInterceptRequest، وسكربتات نحقنها عند بداية الصفحة تراقب عناصر الفيديو وfetch/XHR وMediaSource وEME، وقراءة ملفات البث نفسها. ثم يجمع الطلبات حسب «هوية الوسيط» (نفس الفيديو، نفس البث، المسار الصوتي المطابق، الصور المصغرة، الترجمات) بدل سرد مئات الطلبات، ويصنّف الحماية في سبع فئات، ولا تنتقل الكوكيز إلا لأصل محدد وبموافقة المستخدم.

## 1. What Android System WebView exposes (from BCD §2; tags as there)

| Fact | Consequence for instrumentation |
|---|---|
| `shouldInterceptRequest` gives URL, method, headers; not request bodies [V] | POST-body downloads cannot be replayed; told to the user |
| `blob:` / MSE playback is not a URL [V] | capture the manifest/segment requests or hook MSE |
| Service-worker requests and some schemes may not reach interception [U] | `ServiceWorkerClient` observation (proposed S-0121); "not visible" diagnostic; measured in S5 |
| Document-start script injection availability [U] | `WebViewCompat.addDocumentStartJavaScript` where supported; fallback on `onPageStarted` [K] |
| Cookies of other browsers are not readable [V] | only the built-in browser's own cookies, per origin, with consent |

## 2. Instrumentation layers

| Layer | Observes | Registry rows | State |
|---|---|---|---|
| L1 Network observation (`shouldInterceptRequest`, `DownloadListener`) | URL, method, request headers (Range, Referer, Sec-Fetch-Dest [K]), downloads with Content-Disposition/MIME/length | BRR-012…BRR-021 | classification logic *implemented* (MediaClassifierTest) |
| L2 Script hooks (own scripts only, message channel limited to them, BCD §6) | `<video>/<audio>/<source>/<track>`, `fetch`, XHR, `MediaSource.addSourceBuffer`, `SourceBuffer.appendBuffer` sizes and codecs, `URL.createObjectURL`, `requestMediaKeySystemAccess`, `RTCPeerConnection` (record only), MutationObserver for lazy media | BRR-001…BRR-011, BRR-016, BRR-024…BRR-026 | SourceBuffer codec logic *implemented* (CorrelationTest.sourceBufferCodecsAndFilters); hooks proposed S-0119 |
| L3 Manifest reading by the app | variants, renditions, subtitles, protection | MASTER_MANIFEST_REGISTRY | *implemented* in `:streams-core` / `:discovery` |
| L4 Page metadata | JSON-LD VideoObject, OpenGraph `og:video`, oEmbed | BRR-023 | design (R2b) |

Rules: no accessibility service, no overlay capture, no VPN capture (BCD IC-6…IC-8); the browser never starts a download silently (NFR-SAF-04); proxy from `ProxyResolver`, browser disabled behind a proxy it cannot honour (ADR-019).

## 3. Correlation into media identities (Directive §6.3; proposed S-0118)

| Question (§6.3) | Rule | State |
|---|---|---|
| Which requests belong to the same video | group under the master manifest or the media element that requested them | *implemented* (variantsSegmentsAndRenditionsGroupUnderTheMaster) |
| Which segments belong to the same stream | segment URL listed in a parsed playlist / template expansion | *implemented* (same test) |
| Which audio track belongs to which video | `EXT-X-MEDIA GROUP-ID` ↔ `STREAM-INF AUDIO`; DASH AdaptationSets in one Period; SourceBuffer pairs | partly (renditions grouped) |
| Which requests are thumbnails or previews | image MIME, small size, VTT thumbnail tracks, poster attribute | design |
| Which requests are subtitles | MIME/extension (vtt, ttml, srt…) and `EXT-X-MEDIA TYPE=SUBTITLES` | classification *implemented* |
| Which requests are unrelated | MIME/extension NONE class; binary requests that are not media are ignored | *implemented* (binaryRequestsThatAreNotMediaAreIgnored) |
| Byte-range requests of one file | collapse ranges of one URL into one item | *implemented* (byteRangeRequestsCollapseIntoOneFile) |
| Protected child makes the master protected | DRM on any variant marks the identity | *implemented* (encryptedChildMakesMasterProtected) |

## 4. Media discovery panel (Directive §6.5, §14.2; proposed S-0160)

Fields shown per media identity: source name, source URL (where permitted), media type, detection method (L1–L4), protocol, container, codec, resolution, bitrate, frame rate, audio tracks and languages, subtitle tracks, duration, live/VOD, encryption status, DRM status (seven classes), authentication requirement, download compatibility (§22 status per capability), unsupported features, diagnostics. Filters: video, audio, subtitles, images, manifests, other; protocol, quality, language, encryption, downloadability. The Compose panel is coded on `r1b-browser` (66ff4f9); no UI test was read, so its status stays Unsupported in the registries.

## 5. Advanced browser network diagnostics (AR-03; proposed S-0164)

A request inspector built on L1/L2 data: request list with timing (Resource Timing entries read by script where available [K]), redirect chain, response metadata the app fetched itself, grouping view of §3, export as a redacted bundle (P_LOG_REDACTION, S-0156). Cookies, Authorization and signed query parameters are masked (`:browser` BrowserRulesTest.redaction).

## 6. Cookies and authorization (Directive §6.4 last rule)

Cookies cross from `:browser` to the main process only as a message for one named origin with stored per-site consent (ADR-008); handed to the engine only with consent (BrowserRulesTest.handOffSendsRefererUaAndCookiesOnlyWithConsent); protected items are never handed over (protectedItemsAreNeverHandedOver). The user agent used for the download matches the one used when the cookies were obtained (BCD §3).

## 7. Tests

Logic: 51 JVM test functions on `r1b-browser`. Functional: proposed TC-01188…TC-01199 (§19.4: direct video, audio, iframes, nested iframes, JS-generated media, blob, MSE, dynamic manifests, fetch/XHR, expiring URLs, cookie-dependent resources, multi-CDN) on local test pages in emulators (D-100). `MASTER_BROWSER_DETECTION_TESTS.xlsx` will be produced from those runs; it is not produced now.
