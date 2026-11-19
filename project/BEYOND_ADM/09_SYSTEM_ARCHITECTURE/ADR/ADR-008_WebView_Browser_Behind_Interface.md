# ADR-008 — Built-in browser: Android System WebView behind a `BrowserEngine` interface, in its own process

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed (working decision D-076 (a)); capture limits pending S5 · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §2.4, §3.4, §3.10; T6 lines 23, 166, 203, 366, 382; T7 §5.2, §6.2; BC V50; NFR-SAF-02, NFR-SAF-04; ADR-018 (ad blocking); review F-8. Limits: `shouldInterceptRequest` coverage of service-worker requests, WebView process isolation and multi-profile support are UNKNOWN; GeckoView licence and size not verified.

**ملخص عربي.** المتصفح المدمج يستخدم WebView النظام (حجم صفر ويتحدث تلقائياً) خلف واجهة `BrowserEngine` حتى يمكن لاحقاً إضافة GeckoView دون تغيير بقية الكود. يعمل في عملية منفصلة `:browser` لأنه أكبر مستهلك للذاكرة، وانهياره يجب ألا يوقف التنزيلات. حُذف تفعيل Safe Browsing كقرار أمني في جولة التصحيح الأولى لأن الحماية من الروابط الخبيثة مؤجلة (§25) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced Safe Browsing as a WebView security policy). لا يبدأ تنزيلاً بنفسه؛ يرسل «اكتشافات» إلى وحدة الالتقاط.

## Context

- WebView: zero size, auto-updated; `shouldInterceptRequest` gives URL, method and headers but not bodies; `blob:`/MSE are not downloadable URLs, so the manifest request must be captured or JS hooks injected (T6 line 23, 166).
- GeckoView: real WebExtensions; about 50–80 MB per ABI [K/U]; MPL-2.0 unverified (BC V50).
- ADM and 1DM both ship a built-in browser (T1 A521; T2 line 739).

## Options

| Option | For | Against |
|---|---|---|
| **A. System WebView behind `BrowserEngine`** | Size zero; updates with the system; good on low-end devices | No extension API; capture limits |
| B. GeckoView in base APK | Extensions; native messaging | 50–80 MB per ABI; memory on 2 GB devices; licence unverified |
| C. No built-in browser; rely on share/intent only | Smallest app and memory footprint | Loses capture of streams and page grabbing that ADM/1DM users expect |

## Decision

Option A. The browser module talks to the engine only through `BrowserEngine` (load, navigation events, request observation, download requests, script injection with an origin allow-list, cookie export for an origin with consent). It runs in process `:browser` with its own database for history, tabs and site permissions. Sniffing uses `shouldInterceptRequest`, `DownloadListener` and injected scripts for MSE/`fetch` observation. Discoveries go to `capture`; no silent download start. WebView settings limited to what a §24 item needs (NFR-SAF-02, NFR-SAF-04): `allowFileAccess` and `allowContentAccess` off, no universal file access (app-private data stays private), mixed content blocked (no silent downgrade). Safe Browsing as a security policy and the `addJavascriptInterface` origin rule were removed in correction round 1 (System_Architecture §9.7 items 1–2) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced Safe Browsing as a security policy and the `addJavascriptInterface` origin rule); the FR-115 "Safe Browsing toggle" row is a Phase 8 scope question (OD-3) (overnight decision OD-3, approved by sponsor ruling D-078; it replaced keeping the Safe Browsing toggle as a plain browser setting). Ad blocking runs in this process (ADR-018). WebView proxy settings come from `ProxyResolver` (ADR-019). Incognito uses a separate data profile if S5 shows profile support; otherwise incognito clears data on exit and says so. GeckoView may be evaluated later as a separate optional flavour (BP §2.4).

## Consequences

- Capture success depends on S5 (pass criterion ≥ 80% manifest capture on 30 unprotected pages; 100% DRM detection on 10 protected pages [estimates], BP §6).
- Cookies cross from `:browser` to main process only as a message for a named origin, with user consent stored per site.

## Risks

| Risk | Mitigation |
|---|---|
| Service-worker or token-bound segment URLs not visible | JS hooks; Extractor Pack for supported sites |
| WebView bugs differ across versions | Minimum WebView version check; feature detection |
| Blob bridge for large files exhausts memory (T6 line 203, unverified) | Disable blob bridge above a size limit |
| Downloads that need a POST body cannot be replayed from `shouldInterceptRequest` data (WebView exposes no request body) | Offer "download through the browser session" only for a GET after a redirect; otherwise tell the user plainly that this download must be started from the page again (Browser_Content_Detection_Architecture §2 consequence 1) |
| URI grants from other apps may be missing on newer Android versions (IC-4) | Receiving side handles a missing grant: ask the user to share again or pick the file; never fail silently (Browser_Content_Detection_Architecture IC-4) |

## Evidence

T6 (team6_media_capture.md) lines 23, 166, 203, 366, 382; BP §2.4; BC V50; T7 §6.2 WebView controls; NFR-SAF-02, NFR-SAF-04.

## Revisit when

S5 fails (expand hooks or evaluate GeckoView); extension support becomes a requirement in Phase 8.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| Browser_Content_Detection B-1, B-2 | POST-body limit and missing-URI-grant handling added to Risks | 03_TECHNICAL_RESEARCH/Universal_Acquisition |
| D-078 | Provisional markers on OD-2/OD-3 replaced | D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
