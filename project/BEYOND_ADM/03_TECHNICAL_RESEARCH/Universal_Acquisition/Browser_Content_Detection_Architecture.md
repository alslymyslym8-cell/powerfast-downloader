# Browser and Content Detection Architecture — Download module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 (finalised at Phase 9) — fast track D-075, download module only |
| Owner role | UA-5 (Universal Acquisition README deliverable 5) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/research/team6_media_capture.md` §1, §3B (B20, B21), §3C (C01–C30), §4, §7, §8 (T6); `board_B_review.md` §2.3 rows 15, 26, §5 (BB, BB-L); `board_C_review.md` V16, V37, V50, M8, X10, X15 (BC); `team7_platform_tech.md` §4.2, §5.3 item 4, §6.1 (T7); ADR-008 (WebView behind `BrowserEngine`), ADR-018 (ad blocking), ADR-019 (proxy), ADR-009 (pack); `System_Architecture.md` §3, §4 modules 6–7, §6, §8.1, §9.5 (SA); `API_Specifications.md` §4 (intent API, ADM/1DM extras); FR-082, FR-086, FR-087, FR-092, FR-103, FR-107, FR-108, FR-114, FR-116, FR-117, FR-128, FR-153; baseline B1, B2 rows; Decision_Log D-078 (OD-2, OD-3, OD-6 approved) |
| Limits | No WebView prototype was built. The `WebViewClient` reference page was truncated when Team 6 read it, so exact interception coverage (service workers, schemes) is UNKNOWN until S5. Security hardening beyond the §24 items is DEFERRED (Research_Standards §25). No code. |

**ملخص عربي.** الاكتشاف يأتي من ثلاثة مصادر: (1) المتصفح المدمج المبني على WebView النظام في عملية منفصلة `:browser` (ADR-008): نرى عناوين الطلبات ورؤوسها عبر `shouldInterceptRequest` لكن لا نرى محتوى الطلبات، وروابط `blob:` و MSE ليست روابط قابلة للتنزيل، فنلتقط طلب ملف التشغيل (m3u8 أو mpd) أو نحقن سكربتاً يراقب `fetch` و `MediaSource`؛ (2) المشاركة وفتح الروابط من التطبيقات الأخرى (`SEND` و `VIEW` و `PROCESS_TEXT` و magnet وملفات torrent)، مع شاشة تأكيد دائماً؛ (3) الحافظة، وتُقرأ فقط عند عودة التطبيق للواجهة لأن Android 10 فأعلى يمنع قراءتها في الخلفية. لا نستخدم خدمات الوصول (accessibility) ولا نافذة فوق التطبيقات للالتقاط، لأن Play Protect والإعدادات المقيدة تمنعها للتطبيقات المثبتة من خارج المتجر. حجب الإعلانات: قوائم hosts في الإصدار الأول، ومحرك فلاتر adblock-rust من الإصدار الثاني (ADR-018، قرار OD-6 الذي اعتمده صاحب المشروع في D-078).

---

## 1. Capture sources and where they are handled

| # | Source | Mechanism | Module | Release (FR) | Evidence |
|---|---|---|---|---|---|
| CS-1 | Built-in browser, page downloads | `DownloadListener` (URL, user agent, content disposition, MIME, length) | `browser` → `capture` | R1 (FR-103) | ADR-008 |
| CS-2 | Built-in browser, media sniffing | `shouldInterceptRequest` observation + injected scripts | `browser` → `capture` | R1 (FR-107 P0), R2 (FR-114, FR-153) | ADR-008; T6 C02 |
| CS-3 | Share sheet | `ACTION_SEND`, `ACTION_SEND_MULTIPLE` (text, shared files) | `capture` | R1 (FR-082 P0) | API §4.1; T6 C22 |
| CS-4 | Open-with | `ACTION_VIEW` for http/https and by file extension; `magnet:`; `.torrent` (`application/x-bittorrent`) | `capture` | R1 (FR-082) | API §4.1 |
| CS-5 | Text selection | `PROCESS_TEXT`; `ftp://`, `sftp://` handlers | `capture` | R2 (FR-086) | API §4.1 |
| CS-6 | Clipboard | Read when the app comes to the foreground; multi-link import | `capture` | R2 (FR-087) | BB §2.3 row 26 |
| CS-7 | Automation intents | Own action `{pkg}.action.ADD`; ADM and 1DM compatible extras | `capture` | R2 (FR-092, FR-293, FR-296) | API §4.2–4.4 |
| CS-8 | Extractor Pack | `extract` result for a pasted or shared page URL | `plugin-host` → `capture` | R4 (FR-144) | ADR-009; API §3 |
| CS-9 | Import files, QR | Link lists, Metalink, `.torrent`; QR code (ZXing Apache-2.0, BB-L) | `capture` | FR-084 and others | SA §4 module 7 |

Rule for every source (SA §4 module 7; NFR-SAF-04): a discovery is shown on a visible confirmation sheet; nothing starts silently except for a caller the user put on the trusted-caller list.

## 2. WebView capture: what the platform gives and what it does not

| # | Fact | Tag | Source |
|---|---|---|---|
| WV-1 | `shouldInterceptRequest` exposes URL, method and headers, **not request bodies**. | [V] (Team 6, primary page partly read) | T6 key finding 6, B20 |
| WV-2 | `blob:` / MSE playback is not a downloadable URL; the manifest (m3u8/mpd) or segment requests must be captured at network level, or JS hooks injected. | [V] | T6 B20 |
| WV-3 | Whether service-worker requests reach the app (through `ServiceWorkerClient`) and which schemes are not delivered to `shouldInterceptRequest`. | [U] | T6 §8 question 6; S5 |
| WV-4 | Document-start script injection (`WebViewCompat.addDocumentStartJavaScript`). | [U] | T6 C09 |
| WV-5 | A blob download bridge (read the blob in page JS and pass bytes to native) is memory-bound for large files. | [U] (source page unreachable) | T6 C27 |
| WV-6 | WebView has no extension API; GeckoView supports bundled WebExtensions with native messaging but adds roughly 50–80 MB per ABI [K/U]; GeckoView licence MPL-2.0 is unverified. | [V] / [K] | T6 C10; BC V50; ADR-008 |
| WV-7 | WebView process isolation and multi-profile availability across WebView versions. | [U] | T7 §6.5; SA §6 rule 5; S5 |
| WV-8 | Cookies from other installed browsers cannot be read (app sandbox). | [V] | T6 A45; baseline A-0281 (infeasible) |
| WV-9 | Chrome for Android has no extensions; there is no global hook to take over other browsers' downloads. | [V] (Team 6 High) / baseline | T6 C23; B-0039, B-0040 (restricted) |

**Consequences.**

1. Downloads that need a POST body (form submissions that return a file) cannot be replayed from `shouldInterceptRequest` data alone (WV-1). The `DownloadListener` path gives a URL only. For such cases the browser offers "download through the browser session" only where the response is a GET after a redirect; otherwise the user is told the link cannot be captured. **This limit is not stated in ADR-008**; proposed addition in the hand-off report.
2. Streams on MSE players are captured through their manifest request (WV-2). If the manifest URL is token-bound and short-lived, the capture records the time and the page URL so the link can be refreshed (FR-317, FR-332).
3. Service-worker-mediated and fetch-streamed media may be invisible (WV-3); S5 measures the share. Pass criterion: manifest captured on ≥ 80 % of 30 unprotected pages; DRM detected on 100 % of 10 protected pages [estimates] (ADR-008 Consequences).

## 3. Sniffing: how a request becomes a "discovery"

Each observed request is classified in `:browser` and only a compact discovery message crosses to the main process (SA §6, "discovery" message).

| # | Signal | Classification | Evidence |
|---|---|---|---|
| SN-1 | URL path extension (`.m3u8`, `.mpd`, `.ism/Manifest`, `.mp4`, `.webm`, `.mp3`, `.m4a`, `.ts`, archives, `.apk`, `.torrent`) | Candidate type | T6 C02 ("MIME/extension heuristics") |
| SN-2 | Response `Content-Type` and `Content-Disposition` (only for requests the app itself fetches; WebView's own responses are not exposed through interception unless the app proxies the request) | Confirms type and name | T6 C02; inference from WV-1 |
| SN-3 | First bytes of a manifest fetched by the core (`#EXTM3U` for HLS; `<MPD` for DASH) | Confirms stream type | Media_Acquisition_Specification §2 |
| SN-4 | Injected script hooks on `fetch` / XHR / `MediaSource.addSourceBuffer` | Detects MSE players and the manifest URL they load | T6 B20 (detail UNVERIFIED) |
| SN-5 | EME licence requests in the page | DRM signal → refuse (Media_Acquisition_Specification §8) | T6 B21 |
| SN-6 | Segment noise: individual `.ts` / `.m4s` segments are grouped under their manifest and not listed one by one | Clean captured list | T6 C04 |
| SN-7 | Size and duration thresholds; "hide experimental or no-audio items" | Captured-list filters (FR-114) | baseline B2 rows |

The captured list keeps page title, origin, headers needed for replay (referer, user agent, cookies by consent) and the time of capture. Variant lists for a detected stream come from parsing the manifest (Media_Acquisition_Specification §4).

**Cookies and headers.** Cookies cross from `:browser` to the main process only as a message for a named origin, with per-site consent stored (ADR-008 Consequences). The user agent used to fetch must match the one used when the cookies were obtained, or Cloudflare-protected sites fail (T6 C11). Cookies are stored under rule CR-1 (Authentication_Encryption_Report §7).

**Proxy.** WebView takes its proxy from `ProxyResolver`; if the WebView version cannot honour it, the browser is disabled behind that proxy with a warning (fail closed, ADR-019 Risks; AndroidX WebKit proxy API not re-read [K]).

## 4. Share, intent and clipboard capture

| # | Rule | Evidence |
|---|---|---|
| IC-1 | Exported entry points are the minimum set; each only parses, validates and shows the confirmation sheet; `PendingIntent`s immutable. | API §4.1; SA §9.5 |
| IC-2 | From `SEND`: take http/https/ftp/magnet links from text; a shared `content:` URI becomes a local-source copy task (FR-024); other schemes → `UNSUPPORTED_SCHEME`. | SA §8.1 step 2 |
| IC-3 | ADM and 1DM compatibility extras are mapped to our fields (headers allow-listed; Cookie and Authorization stored as credentials; folder extras are hints, never raw write paths). Intents addressed explicitly to another app's component cannot reach us. 1DM's private schemes (`1dmdownload://`) are not registered. | API §4.3, §4.4 |
| IC-4 | Shared files received from another app's provider: names go through the single filename sanitiser (SA §9.5). Implicit URI grants on `ACTION_SEND` are removed in Android 18; senders that rely on them will fail to grant us access, so the sheet must report "no permission to read the shared item" rather than a generic error. | BC V16; inference for the receiving side |
| IC-5 | Clipboard: Android 10+ lets only the focused app or the default input method read the clipboard (verified by Board B from the Android 10 privacy page). The app checks the clipboard when it comes to the foreground and offers the link; background monitoring (B-0029) is restricted. | BB §2.3 row 26; FR-087 |
| IC-6 | No accessibility service for link capture: Play Protect blocks sideloaded installs that declare it in select markets, and it is a restricted setting. | BC V37, M8, X10 |
| IC-7 | No overlay capture: overlay is a restricted setting for sideloaded apps; the floating "download card drawn over the sharing app" (FR-086) is implemented as a translucent activity on top of the sender, not as a system overlay [K: translucent activity needs no overlay permission]. | T7 §4.2; BC X15 |
| IC-8 | Network-level capture from any app (B-0041) would need `VpnService` (TLS hides content anyway) or accessibility; restricted, not planned. | baseline B-0041 |
| IC-9 | Desktop browser hand-off to the phone (FR-088) needs a relay or LAN pairing; LAN access needs `ACCESS_LOCAL_NETWORK` at target 37. | T6 C24; BC V17 |

## 5. Ad blocking (consistent with ADR-018; OD-6 approved by D-078)

| Release | Engine | Scope | Where |
|---|---|---|---|
| R1 (FR-108, FR-103) | Own Kotlin hosts-list matcher | Host blocking in `shouldInterceptRequest`; bundled default list plus user-editable sources; auto-update every N days through the core download engine (proxy, network rules and byte accounting apply); "list is outdated" banner (ADM-0396); pop-up blocking (B-0221); per-site disable | `:browser` |
| R2 (FR-116, FR-128, FR-132) | adblock-rust (MPL-2.0, BB-L) through our own JNI wrapper behind `AdBlockEngine` | Network rules, cosmetic filters by CSS injection, subscriptions, element-hiding picker; hosts matcher stays as fallback | `:browser`; native `.so` must be 16 KB aligned (SA AD10) |

Rejected: AdblockAndroid (LGPL-2.1, maintenance unclear, T6 §4 and BB-L), GeckoView with uBlock Origin (size and memory, ADR-008). Ad blocking is a product feature here, not malicious-URL protection (DEFERRED, §25). Requests invisible to `shouldInterceptRequest` (WV-3) are also invisible to the blocker; cosmetic rules cover part of that (ADR-018 Risks). Filter lists are "system" tasks visible in data usage (ADR-018 Consequences).

## 6. Browser settings that serve a §24 item

Only these (ADR-008; NFR-SAF-02, NFR-SAF-04): `allowFileAccess` and `allowContentAccess` off; no universal file access; mixed content blocked. Safe Browsing as a security policy and the `addJavascriptInterface` origin rule stay removed (OD-2, approved by D-078); the FR-115 "Safe Browsing toggle" row is deferred (OD-3, approved by D-078). Incognito uses a separate data profile if S5 shows profile support; otherwise incognito clears data on exit and says so (ADR-008). Injected capture scripts talk to native code through a message channel limited to our own scripts; design detail belongs to Phase 9 finalisation.

## 7. Memory and process

The browser runs in `:browser` because it is the largest memory user and a crash must not kill downloads (SA §6; AD8 memory limiter). Blob bridging is disabled above a size limit (ADR-008 Risks; WV-5). Tabs are separate WebView instances and memory-heavy (T6 C15); the low-memory mode of the Performance Engineering Plan applies (ADR-018 Risks cites PEP §7).

## 8. Open items

| Item | Settles |
|---|---|
| Service-worker and scheme coverage of interception; blob/MSE visibility; incognito profile isolation; DRM signal reliability | S5 |
| WebView proxy override availability per WebView version | S5 / RT-1 |
| Memory with browser + torrent + FFmpeg on Android 17 | S17 |

## 9. Proposed changes (for Phases 8–10; not edited here)

- **B-1** ADR-008: add the POST-body limit (§2 consequence 1) to Context and Risks, with the user-facing message.
- **B-2** ADR-008 / API: state that the receiving side must handle missing URI grants after Android 18 (IC-4).
- **B-3** FR-086 "Download card drawn over the sharing app": acceptance criterion should say "without overlay permission" (IC-7).
