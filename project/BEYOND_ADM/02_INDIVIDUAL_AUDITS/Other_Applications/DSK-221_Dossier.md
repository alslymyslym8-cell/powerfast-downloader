# Application Dossier — Cat-Catch (猫抓), browser resource-sniffing extension

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, every template part present |
| Owner role | Audit team C (Phase 2 fast track); registry team C (UA-5, browser download managers and extensions). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-02 / N-08 / N-11 applied in the D-090 correction round by VR-C2 (see correction log); awaits re-check by a reviewer other than VR-C2 |
| Application ID | DSK-221 |
| Inputs used | `PROJECT_CONTROL/APPLICATION_REGISTRY_1X_new.csv` (DSK-221); `01_COMPETITOR_DISCOVERY/Batch_1X_Independent_Search_Report.md` §§ on BRX and the largest miss; `Tier1_List_for_Sponsor.md` row 20; `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_Phases_1_10.md` IR4-02, IR4-11, V12; `/home/claude/out/baseline_master.csv` (**no row cites Cat-Catch**); `/home/claude/research/` (no report names Cat-Catch); `07_FEASIBILITY/Circumvention_Exclusions.md`; thirteen WebFetch calls on 2026-11-18, one refused by robots rules (K1–K12); **D-090 correction round:** read-only `git clone` of `xifangczy/cat-catch` at f86e980 (2026-11-18 04:10 +0800) in `/home/claude/clones/vrc2_cat-catch/` |
| Limits | Cat-Catch was not installed, built or run; no screenshot was read. **D-090:** the first draft read source files through WebFetch (a summarising helper). In the correction round every cited repository file was re-read verbatim from the clone (`README.md`, `README_en.md`, `options.html`, `manifest.json`, `manifest.firefox.json`, `CHANGELOG.md`, `catch-script/` listing, `catch-script/ump.js`, `catch-script/search.js`), and the files the first draft could not read for labels and defaults were added: `_locales/en/messages.json` and `_locales/zh_CN/messages.json` (labels; `js/i18n.js` only loads them), `js/init.js` (defaults, `G.OptionLists`; the first draft's `options.js` holds no defaults), plus named lines of `js/m3u8.js`, `js/mpd.js`, `catch-script/catch.js`. The three documentation pages K3–K5 (cat-catch.94cat.com) could **not** be re-read verbatim: the site is not in the repository and a raw fetch was refused by the network proxy (HTTP 403); under D-090 claims resting on them alone are class D, confidence Low, until re-read. `popup.html`, `m3u8.html`, `mpd.html`, `js/background.js`, `recorder.js`, `recorder2.js`, `webrtc.js` were NOT read. Chrome Web Store and Edge Add-ons user counts NOT INVESTIGATED (tool gap, D-080 (2)). SRC / EV IDs not assigned; local labels K1–K14 |

**ملخص عربي.** ملف تدقيق كامل لـ «猫抓» (Cat-Catch)، إضافة متصفح صينية مفتوحة المصدر (GPL-3.0) تلتقط الموارد في الصفحة (فيديو، صوت، صور، قوائم m3u8 وmpd) وتعرضها للتحميل، مع محلّل m3u8 يدمج المقاطع ويفك تشفير AES-128 إن كان المفتاح في القائمة نفسها، وإرسال الروابط إلى aria2 أو N_m3u8DL أو إلى عنوان محلي أو عبر MQTT. الإصدار الحالي 2.7.4 (26 أكتوبر 2026؛ وملف manifest.json يقول 2.7.4 منذ 27 أكتوبر، فسُحب التعارض CK-1 في جولة التصحيح D-090) على Chrome وEdge وFirefox (16,797 مستخدماً يومياً على Firefox). القائمة الرئيسية لا تحتوي أي سطر يذكر Cat-Catch، فلا توجد استشهادات غير مؤكدة؛ نقترح 9 أسطر جديدة وإضافة Cat-Catch إلى 14 سطراً موجوداً. أهم ملاحظة: «البحث العميق» يعترض دوال JavaScript في الصفحة ليلتقط مفاتيح فك التشفير من ذاكرة المشغّل، ويقترح «مفاتيح مشتبهاً بها» ويجرّبها — نقترح تصنيفه (أ) تحايلاً «مقيّداً أو غير ممكن» بانتظار تأكيد الفريق P. والتقاط ذاكرة التخزين المؤقت، وتسجيل الفيديو والشاشة وWebRTC، والتقاط بيانات YouTube بصيغة UMP، تُحال إلى الفريق P والمحامي (فئة ج) ولا تُقترح ميزات.

Application ID: DSK-221 · Team: C (UA-5) · Lead Analyst: C-T1 (overnight fast-track agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2C (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| Repository README, CHANGELOG.md (read verbatim from the clone) | A (D-079 (4), D-090) |
| GitHub releases API (K10), read only through WebFetch and not re-read verbatim | **D, confidence Low** (D-090; IR-06 R-03, corrected 2026-11-19). The 2.7.4 date it gives agrees with the verbatim manifest commit 7a05f7a and CHANGELOG (K7) |
| Documentation site cat-catch.94cat.com (K3–K5), read only through a summarising fetch and not re-readable verbatim in the correction round | **D, confidence Low** (D-090) until re-read verbatim |
| Source files read verbatim from the clone (`options.html`, `manifest.json`, `manifest.firefox.json`, `js/init.js`, `_locales/*/messages.json`, `catch-script/ump.js`, `catch-script/search.js`, named lines of `js/m3u8.js`, `js/mpd.js`, `catch-script/catch.js`) | C (D-079 (1), D-090; read, not run) |
| Firefox Add-ons (AMO) listing data; GitHub star counts | E (store listing / popularity) |
| Not found in any source read | F (UNKNOWN) |

## Sources

| Label | Source | Version covered | Access date |
|---|---|---|---|
| K1 | Repository README — re-read verbatim from the clone (`README.md` Chinese, `README_en.md`) | master f86e980 | 2026-11-18 |
| K2 | `options.html` — re-read verbatim from the clone (1,006 lines; 18 `optionsTitle` sections; 133 control ids; 134 `data-i18n` keys) | master f86e980 | 2026-11-18 |
| K3 | https://cat-catch.94cat.com/ (documentation home) — WebFetch only; class D Low (D-090) | — | 2026-11-18 |
| K4 | https://cat-catch.94cat.com/docs/m3u8parse — WebFetch only; class D Low (D-090) | — | 2026-11-18 |
| K5 | https://cat-catch.94cat.com/docs/cache-capture — WebFetch only; class D Low (D-090) | — | 2026-11-18 |
| K6 | `manifest.json` (and `manifest.firefox.json`) — re-read verbatim from the clone. **`"version": "2.7.4"`** (line 88), set by commit 7a05f7a on 2026-10-27 +0800 and unchanged since; the first draft's "2.7.2" was a reading-tool error (IR-05 N-08) | master f86e980 | 2026-11-18 |
| K7 | `CHANGELOG.md` — re-read verbatim from the clone (756 lines) | 1.0.17 … 2.7.4 (63 headings, no dates) | 2026-11-18 |
| K8 | https://addons.mozilla.org/api/v5/addons/search/?q=cat-catch&type=extension&app=firefox | AMO 2.7.4 | 2026-11-18 |
| K9 | `catch-script/` folder in the clone: catch.js, i18n.js, recorder.js, recorder2.js, search.js, ump.js, webrtc.js | master f86e980 | 2026-11-18 |
| K10 | https://api.github.com/repos/xifangczy/cat-catch/releases?per_page=10 (WebFetch, not re-read; **class D Low**, D-090) | 2.6.5 … 2.7.4 | 2026-11-18 |
| K11 | `catch-script/ump.js` — re-read verbatim from the clone (211 lines) | master f86e980 | 2026-11-18 |
| K12 | `catch-script/search.js` — re-read verbatim from the clone (988 lines) | master f86e980 | 2026-11-18 |
| K13 | `APPLICATION_REGISTRY_1X_new.csv` DSK-221; `Tier1_List_for_Sponsor.md`; `Batch_1X_Independent_Search_Report.md` | — | 2026-11-18 |
| K14 | `/home/claude/out/baseline_master.csv` (zero rows naming Cat-Catch, 猫抓 or cat catch at the first read; 23 rows after the D-088(3) widenings of the 20:37 rebuild, IR-05 N-18) | — | 2026-11-18 |
| K15 | `js/init.js` `G.OptionLists` (lines 32–186): default value of every setting — read verbatim from the clone | master f86e980 | 2026-11-18 |
| K16 | `_locales/en/messages.json`, `_locales/zh_CN/messages.json`: label texts of the i18n keys (133 of the 134 keys in options.html resolve in `en`; `port` does not) | master f86e980 | 2026-11-18 |
| K17 | Named lines of `js/m3u8.js` (792–793 SAMPLE-AES-CTR; 1259–1262 and 1889–1891 size limits), `js/mpd.js` (104–138 DRM detection), `catch-script/catch.js` (186–188 file-name selector) | master f86e980 | 2026-11-18 |

No source is registered yet (Cat-Catch was discovered in batch 1X after the pre-Phase-1 source registry was built). Proposed: register K1–K12 and K15–K17 as new SRC IDs.

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: popup or side panel with the captured-resource list, toolbar badge count, preview, grouping and reverse order known from settings and changelog; `popup.html` not read; no screenshot | C, A | K2; K6; K7 |
| 2 | Every settings screen and submenu | INSPECTED (justified in the D-090 round, IR-05 N-11): all 18 sections of `options.html` read verbatim with every control id (133); label texts resolved from `_locales/en` and `zh_CN` (133 of 134 keys); default values read from `js/init.js` `G.OptionLists` (69 of the 133 controls have a stored default there; the rest are buttons, testers or table rows). The first draft had neither labels nor defaults and pointed to the wrong file (`options.js`) | C | K2; K15; K16 |
| 3 | Advanced and expert settings | PARTIAL: script settings (always-on deep search, default off), regex rules with block flag and tester (4 default rules, all disabled), send-to-local, MQTT, invoke-app and m3u8DL protocol read as controls with their defaults (K15); behaviour from K3–K5 (D Low) for some; MPD parser options NOT read | C, D | K2; K15; K3–K5 |
| 4 | Hidden, contextual, long-press actions | PARTIAL: right-click menu (2.7.0) exists; eight keyboard commands declared (pause / enable, auto download, cache capture, m3u8 parser, clear, restart, deep search, preview) without default keys; the menu items NOT read | C, A | K6; K7 |
| 5 | Task details and context menus | PARTIAL: m3u8 parser page documented (K4, D Low under D-090; labels partly confirmed in K16); per-item details in the popup and the MPD parser page NOT read (MPD DRM detection read in `mpd.js`) | D, C | K4; K16; K17 |
| 6 | Queue management and scheduling | PARTIAL: no queue or scheduler documented; parallel segment threads 1–32 (Chrome caps concurrency at 6); auto-download of matched items; downloads otherwise go to the browser or external tools | C, A | K2; K4 |
| 7 | Browser integrations and extensions | INSPECTED: Manifest V3 extension; permissions `tabs, webRequest, downloads, storage, webNavigation, alarms, declarativeNetRequest, scripting, sidePanel, contextMenus`; optional permission `clipboardRead` (2.7.4); host permissions all URLs; content scripts `js/content-script.js` and `js/video-float.js` on http(s) pages at `document_start` in all frames, also `about:blank` frames (commit d630dd2, 16 Nov); `incognito: split`; Chrome / Edge / Firefox (Firefox sidebar via `sidebar_action` since commit 7529f1e, 16 Nov); Chromium 93+ (104+ for everything); Edge Android by QR; Firefox for Android fixed in 2.7.2 | C, A | K6; K1; K7 |
| 8 | Protocols and file formats | PARTIAL: capture by suffix, MIME type and regex; HLS with AES-128-CBC only; DASH MPD parser (2.2.4); live m3u8 recording; WebRTC recording; YouTube UMP tracks; MPD details and supported containers of the converter beyond TS→MP4 NOT read | C, A | K2; K4; K7; K11 |
| 9 | Import and export | INSPECTED: settings export / import / reset / clear captured data; copy templates for m3u8, mpd and other files; export of an m3u8 segment list to text; hand-off to aria2 RPC, local HTTP endpoint, MQTT, N_m3u8DL-CLI / -RE and other apps by URL protocol | C, A | K2; K4 |
| 10 | Notifications and background behavior | PARTIAL: background service worker; toolbar badge count; auto-download; page auto-close after download; system notifications NOT read | C | K6; K2 |
| 11 | Error handling and recovery | PARTIAL: m3u8 automatic retry on download errors (2.7.1); clear failed items (2.6.9); recording retry (2.6.2, test); memory warnings for in-memory merge and recording | A | K7; K4; K5 |
| 12 | Advanced configuration | PARTIAL: same as line 3; defaults now read (K15) | C | K2; K15 |
| 13 | Accessibility and customization | PARTIAL: custom CSS, popup mode (preview / popup, in page or window), side panel, icons, badge, grouping; languages added 2.5.0–2.7.3 (Traditional Chinese, Portuguese, Japanese, Turkish, Spanish, Vietnamese, Russian, Korean, French; English default locale); accessibility NOT INVESTIGATED | C, A | K2; K6; K7 |
| 14 | Developer APIs and integrations | PARTIAL: "External API for other extensions to read data" (2.7.3); send-to-local HTTP request with method, body and header templates; MQTT publish with topic and data template; message format of the external API NOT read | A, C | K7; K2 |
| 15 | Release-note-only features | PARTIAL: CHANGELOG read for all 63 headings and searched by topic; detailed entries read for the newest 8; features found only there: external API, `${clipboard}` tag, data preprocessing, one-time URLs from cache, key sending (2.5.2) | A | K7 |
| 16 | Documentation, source code or testing discoveries | PARTIAL: source files read verbatim (`options.html`, `manifest.json`, `manifest.firefox.json`, `js/init.js`, locales, `ump.js`, `search.js`, named lines of `m3u8.js`, `mpd.js`, `catch.js`); found only in source: the YouTube UMP capture, the key-harvesting hooks, the MPD DRM detection with PSSH display (`mpd.js` 104–138), the video-side download panel (`videoFloat`, 16 Nov); other scripts NOT read | C | K2; K6; K9; K11; K12; K15–K17 |
| 17 | Release history | PARTIAL: 63 versions 1.0.17 … 2.7.4 (changelog has no dates); dates for the last 10 releases from the GitHub API (2.6.5, 2025-11-21 … 2.7.4, 2026-10-26; K10, D Low) | A (versions, K7); D Low (dates, K10) | K7; K10 |
| 18 | Developer documentation | NOT INVESTIGATED: no developer documentation was found in the pages read (README gives only source and CRX install); the documentation sidebar could not be read | — | K1; K3 |

## Screen and setting inventory

Labels are the i18n keys of the source (K2); Chinese texts not read.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Popup / side panel (captured list) | toolbar button or side panel (Firefox sidebar since 16 Nov, `manifest.firefox.json` `sidebar_action`) | Captured resources; preview; badge count; grouping by time (`showGroup`, `groupTime`); reverse order; clear; failed-item clear; hide downloaded segments | PARTIAL (popup.html unread) | C, A | K2; K6; K7 |
| Settings → Suffix | options page | Table: suffix, size filter (expressions and units, 2.6.8), enable, delete; add, reset, enable / disable all | INSPECTED | C | K2 |
| Settings → Type (MIME) | same | Table: type, size filter, enable, delete; add, reset, enable / disable all | INSPECTED | C | K2 |
| Settings → Regex | same | Table: flag, expression, suffix, block resource, enable, delete; regex tester (URL, expression, flag default `ig`, result) | INSPECTED | C | K2 |
| Settings → Block URL | same | Block list or white list mode; URL table | INSPECTED | C | K2 |
| Settings → Script | same | "Always enable deep search" (default off) | INSPECTED | C | K2; K15; K16 |
| Settings → Copy | same | Templates for HLS m3u8, DASH mpd and other files | INSPECTED | C | K2 |
| Settings → Aria2 RPC | same | Enable (default off); auto-set Referer and cookie parameters (default on); secret token; address (default `http://localhost:6800/jsonrpc`); download directory | INSPECTED | C | K2; K15 |
| Settings → Send to local | same | Auto send; manual send (both default off); method GET / POST / PUT (default POST); content type JSON / multipart / urlencoded / text; URL (default `http://127.0.0.1:8000/`); body template; headers (JSON) | INSPECTED | C | K2; K15 |
| Settings → m3u8DL URL protocol | same | Off / N_m3u8DL-CLI / N_m3u8DL-RE; confirm parameters; parameter template | INSPECTED | C | K2 |
| Settings → Invoke app | same | Enable; confirm parameters; parameter template (custom URL protocol) | INSPECTED | C | K2 |
| Settings → Replace tags | same | Custom save-file name; `${userAgent}`; `${mobileUserAgent}` (simulate mobile); tag tester with URL, referer, initiator, web URL, title | INSPECTED | C | K2 |
| Settings → Downloader | same | Never use Cat-Catch downloader; auto-close after download; open downloader page in background; download while saving | INSPECTED | C | K2 |
| Settings → m3u8 parser | same | Auto download (default on); threads 1–32 (default 6); MP4 format; audio only; skip decryption; download while saving; ffmpeg transcoding; auto-close | INSPECTED | C | K2 |
| Settings → Other | same | Preview player template; custom file name option; save-as dialog; badge number; site icons; auto-clear mode (never / normal / more frequent); exclude duplicate resources; online-service address (within China / Cloudflare); default popup; popup mode (4); side panel; iframe ffmpeg; context menus; reverse order; show groups (default on); group time (default 120); **"Decode YouTube media streams (UMP)"** (`umpDecode`, default on); **"Show a download panel next to videos"** (`videoFloat`, default on; added by commit d630dd2, 16 Nov) | INSPECTED | C | K2; K15; K16 |
| Settings → Custom CSS | same | CSS text | INSPECTED | C | K2 |
| Settings → MQTT | same | Enable (default off); broker (default `test.mosquitto.org`, a public test broker); port 1–65535 (default 8081); path (`/mqtt`); protocol wss / ws (default wss); client id; title length (default 100); user; password; topic (default `cat-catch/media`); QoS 0 / 1 / 2 (default 0); data-format template | INSPECTED | C | K2; K15 |
| Settings → Operation / About | same | Export, import, clear captured data, reset all, restart extension; version; docs link | INSPECTED | C | K2 |
| m3u8 parser page | captured m3u8 → parse (documentation K4, D Low; labels cross-checked in K16: "Possible Key Found", "Searching for real key", "Incorrect Key", "Download Range", "Data Preprocessing", "Record") | Merge download (in memory); custom key (base64, hex or key URL)†; suspected keys from deep search and key verification‡; download range by segment or time; threads; data preprocessing (strip image wrappers)†; MP4 conversion (TS→MP4 only); audio only; online ffmpeg (≤ 2 GB, WebAssembly); stream saver (not Firefox); live recording; export segment list; send to N_m3u8DL-RE; custom request headers / Referer; GET-parameter handling; input as link, file text or segment list; BaseURL; `${range}` URL generator | PARTIAL (documentation D Low; page source `m3u8.html` not read; labels and limits partly confirmed in source) | D, C | K4; K16; K17 |
| MPD parser page | captured mpd → parse | Exists (2.2.4; audio-track fix 2.2.5) | NOT INVESTIGATED (page not read) | A | K7 |
| Cache capture | command or popup | Capture buffered media of the playing video; from-start capture; filename from page element (CSS selector + regex; `#fileName`, `#selector` in `catch.js` 186–188); separate audio / video; ffmpeg merge ≤ 2 GB; one video at a time† | PARTIAL (mechanism not read; catch.js read at named lines only) | D, C, A | K5; K17; K7 |
| Recording: video element, screen region, WebRTC | popup scripts | Video recording ("cannot record copyright-protected video" — documentation only, D Low); screen-region capture via screen sharing (Chromium 104+, webm); WebRTC stream recording (labels "Video Recording", "Record WebRTC" in K16)† | PARTIAL (recorder*.js, webrtc.js unread) | D, A, C | K5; K7; K9; K16 |
| Deep search | command or Settings → Script | Hooks page network and parsing functions to find hidden m3u8 / mpd and media; collects candidate keys‡ | INSPECTED (source) | C | K12; K3 |
| YouTube UMP capture | automatic on YouTube pages (setting `umpDecode`, default on) | Copies the player's UMP responses into per-track blobs (cap `MAX_BYTES = 4 * 1024 * 1024 * 1024`, line 18; at most 2 videos kept on pages without a video ID)† | INSPECTED (source) | C | K11; K15 |
| Download panel next to videos ("video float") | automatic beside page `video` / `audio` elements (`videoFloat`, default on; commit d630dd2, 16 Nov) | Icon with resource count next to each media element; panel with media controls and that element's resources (copy / parse / preview / download / aria2 / invoke / send / MQTT) | PARTIAL (`js/video-float.js` not read; behaviour from the commit message and settings) | C | K2; K6; K15 |
| Downloader page, JSON viewer, install page | extension pages | `downloader.html`, `json.html`, `install.html`, `preview.html` exist | NOT INVESTIGATED | — | K1 |

† class (c) — referred to Team P and counsel; not proposed as a feature (see §8). ‡ proposed class (a) — restricted or infeasible (see §8).

## Sections

### 1. Application identity and developer

Cat-Catch (猫抓), "浏览器资源嗅探扩展" (browser resource-sniffing extension) by xifangczy (repository owner; AMO lists author 笨猫猫 with xifangczy's GUID and support e-mail) (K1, K8). README (English version): "Cat-Catch is a resource sniffing extension that can help you filter and list the resources of the current page" (`README_en.md` line 5, K1, A). Popularity (E): 22.5k stars on the repository page; 23,016 / 23,015 in our records (conflict CK-2); AMO 16,797 average daily users, rating 4.64 from 69 ratings (K8). The registry also notes an Android app "猫抓" on Tencent YYB (title only, not verified) (K13).

### 2. Supported platforms

| Platform | Evidence | Class |
|---|---|---|
| Chrome / Chromium 93+ (full features 104+) | README; `minimum_chrome_version` 93 | A, C (K1, K6) |
| Microsoft Edge (desktop) | Edge Add-ons link; `-edge.crx` release asset | A (K1, Edge link); D Low (K10, release asset) |
| Firefox desktop | AMO listing 2.7.4; Manifest V3 since 2.5.7; Firefox 113+ since 2.4.6; sidebar support added 16 Nov (commit 7529f1e, unreleased after 2.7.4) | E, A, C (K8, K7, K6) |
| Firefox for Android | 2.7.2 "修复 firefox android下无法使用问题" (fixed: could not be used on Firefox for Android) | A (K7) |
| Edge for Android | README QR code only | A (K1) |
| Chinese browsers / stores | NOT INVESTIGATED (D-080 (3)) | — |

### 3. Current version and research date

**2.7.4**, released 2026-10-26 on GitHub (K10, D Low) and on AMO the same day (K8, E); consistent with the verbatim `manifest.json` commit below. `manifest.json` on master reads `"version": "2.7.4"` (line 88; set by commit 7a05f7a, 2026-10-27 07:16 +0800, = 2026-10-26 23:16 UTC). The first draft's "manifest still reads 2.7.2" was a reading-tool error; conflict CK-1 is withdrawn (D-090 correction round, IR-05 N-08). Our registry / Tier 1 list still record 2.7.2 (K13) — a registry update, not a source conflict. Master has changed after 2.7.4 (16–18 Nov: video-side download panel, UMP decoding, Firefox sidebar, sniffer fixes) without a new version number. Research date 2026-11-18.

### 4. Official documentation and sources

README in Chinese, English, Spanish and Russian (K1); documentation site with pages install, settings, m3u8parse, cache-capture, m3u8dl, sponsor (K3); CHANGELOG.md (K7); releases with CRX / XPI files (K10, D Low). No developer guide found.

### 5. Complete feature inventory

**Master rows citing Cat-Catch: none** (K14). Nothing to confirm; unconfirmed citations: 0. Feature list from this audit (status "Officially documented, not independently verified" for A; "read in source" for C):

| # | Feature | Status | Class | Source |
|---|---|---|---|---|
| 1 | Resource sniffing of video, audio, images and other resources on the page, through request observation and a content script in all frames | Documented / in manifest | A, C | K3; K6 |
| 2 | Capture rules by suffix and by MIME type, each with a size filter (expressions and units) and enable switch | In source | C | K2; K7 |
| 3 | Regex capture rules with flags, suffix, block action and a built-in regex tester | In source | C | K2 |
| 4 | Block list or white list of page URLs | In source | C | K2 |
| 5 | Captured list in popup, window or side panel, with badge count, preview, site icons, grouping by time and reverse order | In source / notes | C, A | K2; K7 |
| 6 | Auto-clear policy for the captured list and duplicate exclusion | In source | C | K2 |
| 7 | Copy templates per resource type with replaceable tags (`${url}`, `${referer}`, `${userAgent}`, `${mobileUserAgent}`, `${clipboard}` …) and a tag tester | In source / notes | C, A | K2; K7 |
| 8 | Custom file name and save-as dialog | In source | C | K2 |
| 9 | Send to aria2 RPC with token, directory, Referer and cookies | In source / notes | C, A | K2; K7 |
| 10 | Send to a local HTTP endpoint (method, content type, body and header templates; auto or manual) | In source | C | K2 |
| 11 | Publish captured items over MQTT (wss / ws, QoS, topic, data template) | In source | C | K2 |
| 12 | Invoke an external app or N_m3u8DL-CLI / -RE through a URL protocol with parameter template and confirmation | In source / docs | C, A | K2; K3 |
| 13 | m3u8 parser: merge segments to one file, TS→MP4 conversion, audio only, threads 1–32 (default 6), range by segment or time, retries, live recording, export segment list, custom headers / Referer, GET parameters, `${range}` generator, BaseURL | Documented / settings and labels in source | D, C, A | K4 (D Low); K2; K15; K16; K7 |
| 14 | HLS AES-128-CBC decryption when the key comes with the playlist; "skip decryption" switch; other methods not supported: SAMPLE-AES-CTR (`m3u8.js` 792–793, "Resources encrypted with SAMPLE-AES-CTR cannot be handled at the moment."), AES-128-ECB ("ADTSerror": "not currently supported for decryption. Please use third-party merging software.") | In source / documented | C, D | K17; K16; K2; K4 |
| 15 | Custom HLS key (base64, hex or key URL) | In source labels / documented | C, D | K16 "Enter a custom key in hexadecimal or Base64, or enter the key URL."; K4 |
| 16 | DASH MPD parser | Notes only | A | K7 |
| 17 | Stream saver (write while downloading; not Firefox) | In source / documented | C, D | K2; K15 (`M3u8StreamSaver`, `downStream` default off); K4 |
| 18 | Online ffmpeg conversion (uploads to a web page running ffmpeg in WebAssembly; size limit `chromeLimitSize` = 1.8 GiB, shown to users as "2G"; server within China or Cloudflare) | In source / documented | C, D | K2; K15; K17 (`m3u8.js` 1262, 1889–1891); K4 |
| 19 | Cache capture of the playing video's buffered data | Documented (D Low); command in manifest | D, C | K5; K6 (`catch` command) |
| 20 | Video-element recording; screen-region recording; WebRTC recording | Notes / labels / documented | A, C, D | K7; K16; K5 |
| 21 | Deep search: hooks page network, parsing and binary functions to find hidden manifests, media and candidate keys | In source | C | K12 |
| 22 | Suspected-key list and automatic key verification in the m3u8 parser | Labels in source / notes / documented | C, A, D | K16 ("Possible Key Found", "Searching for real key", "Real key not found", "Incorrect Key"); K7; K4 |
| 23 | YouTube UMP capture of player responses into per-track files | In source | C | K11 |
| 24 | Data preprocessing that strips image data from disguised segments; one-time URLs read from cached data | Notes (2.7.0) / docs | A, D | K7; K4 |
| 25 | Mobile User-Agent simulation | In source / notes | C, A | K2; K7 |
| 26 | External API for other extensions to read captured data | Notes only | A | K7 |
| 27 | Settings export, import, reset; clear captured data; restart extension | In source | C | K2 |
| 28 | Custom CSS for the extension UI | In source | C | K2 |
| 29 | Eight keyboard commands; right-click menu | In manifest / notes | C, A | K6; K7 |
| 30 | Site opt-out on request (issue titled "`[Opt-Out Request] 您的网站域名`", i.e. "[Opt-Out Request] your site domain") | Documented | A | K1 (`README.md` lines 64–76) |
| 31 | Local-only data statement: "本扩展收集所有信息都在本地储存处理，不会发送到远程服务器，不包含任何跟踪器" (all collected information is stored and processed locally, not sent to remote servers, no trackers) | Documented (see CK-3) | A | K1 (`README.md` line 81) |
| 32 | Download panel next to each page video / audio with media controls and that element's resources ("Show a download panel next to videos", default on; commit d630dd2, 16 Nov 2026, after 2.7.4) | In source (settings, manifest, commit) | C | K2; K6; K15; K16 |
| 33 | DASH DRM detection: the MPD parser reads `ContentProtection`, names the system (Widevine, PlayReady, FairPlay …) and shows "This media is DRM-protected. Please use a third-party tool to download it." with the PSSH value | In source | C | K17 (`mpd.js` 104–138); K16 `DRMerror` |

**Proposed new rows (features the master lacks; proposed, not added — owner Phase 4 / master-list owner).**

| Proposed ID | Category | Feature | Description | Tier (proposed) | Android feasibility (proposed) | Class | Source |
|---|---|---|---|---|---|---|---|
| P-DSK221-01 | B1 Link capture and adding downloads | Capture-rule regex tester | Test a URL against a capture rule (expression, flags) before saving it | T1 | high | C | K2 |
| P-DSK221-02 | B1 Link capture and adding downloads | Copy templates for captured items | Per-type templates (m3u8, mpd, other) with tags for URL, Referer, User-Agent, title, clipboard; tag tester | T1 | high | C, A | K2; K7 |
| P-DSK221-03 | B1 Link capture and adding downloads | Hand-off to an external downloader with an argument template | Send a captured stream to another app (N_m3u8DL, any URL-protocol app) with a parameter template and a confirm step; Android analogue: an explicit intent with extras | T1 | high (intent) | C, A | K2; K3 |
| P-DSK221-04 | A5 Remote control | Send captured items to a user HTTP endpoint | GET / POST / PUT to a user address with body and header templates, auto or manual | T1 | high | C | K2 |
| P-DSK221-05 | A5 Remote control | Publish captured items over MQTT | MQTT over wss / ws with topic, QoS and data template | T3 | medium | C | K2 |
| P-DSK221-06 | B1 Link capture and adding downloads | Captured-list grouping by time | Group captured items by capture time window; newest-first option | T1 | high | C, A | K2; K7 |
| P-DSK221-07 | B1 Link capture and adding downloads | Captured-list auto-clear policy | Never / normal / more frequent clearing of the captured list on navigation | T1 | high | C | K2 |
| P-DSK221-08 | B5 Post-download processing | File name from a page element | Pick the file name from page text by CSS selector, refined by regex | T1 | medium (WebView JS) | D, C | K5 (D Low); `catch.js` 186–188 `#fileName`, `#selector` (K17) |
| P-DSK221-09 | X Legal and compliance | Site opt-out list | Maintainer-run list of site domains excluded on the site owner's request | T1 | high | A | K1 |

**Existing master rows Cat-Catch also has (propose adding "Cat-Catch" to `found_in`; not edited):** B-0197 media sniffer; B-0198 badge and captured list; B-0204 custom sniffer types (suffix / MIME with enable); A-0156 HLS; A-0157 DASH; B-0357 HLS AES-128 clear-key (class (b) boundary applies); B-0358 user-supplied key (class (c)); B-0372 partial range of a stream; B-0377 concurrent fragment downloads (1–32); B-0389 live stream recording (live m3u8); A-0461 aria2 remote client (send-only subset); C-0357 settings export / import; C-0358 reset; A-0269 mobile User-Agent (class (b) boundary). 14 rows (applied by D-088(3)). **Added in the correction round (2 more, proposed):** B-0290 "Download this video" floating panel and B-0193 floating download button over pages — Cat-Catch's `videoFloat` panel (feature 32, class C).

### 6. Advanced features

m3u8 parser with range, threads, conversion, live recording and stream saving (K4); hand-off to aria2, local HTTP, MQTT and external apps (K2); external API for other extensions (K7); deep search, cache capture and recording scripts (§8, restricted or referred).

### 7. Small features and settings

Size filters with units; regex tester; tag tester; badge number; site icons; duplicate exclusion; save-as dialog; popup modes; custom CSS; keyboard commands; hide downloaded segments (2.7.2); retry (2.7.1) (K2, K6, K7).

### 8. Hidden or less obvious capabilities — circumvention boundary (D-082, Circumvention_Exclusions.md)

| Capability | What the sources show | Proposed class | Treatment |
|---|---|---|---|
| HLS AES-128-CBC decryption with the key from the playlist | Documentation: "currently only AES-128-CBC resources are supported"; other methods "please use third-party tools" (K4, D Low); source: SAMPLE-AES-CTR and AES-128-ECB not handled (`m3u8.js` 792–793; locale `encryptedSAMPLE`, `ADTSerror`, K16–K17); "skip decryption" switch (K2) | (b), as B-0357 | Kept only within the B-0357 boundary: key from the playlist's own key URI in the same session, stop on any DRM signal. HLS DRM refusal not found; the DASH parser does detect DRM (next row) |
| DASH DRM detection | `mpd.js` `isDRM()` reads `ContentProtection` with `cenc:pssh` / `mspr:pro`, names the DRM system and shows "This media is DRM-protected. Please use a third-party tool to download it.", then lists the encryption type and the PSSH value in a text field (K17, K16) | refusal message = (b) as B-0425; PSSH display — fact only | Detection and message match NFR-LEG-01. Showing the PSSH for use elsewhere is recorded as a competitor fact, not proposed; Team P may class it (T-K-04) |
| Custom key input (base64, hex, key URL) | For sites where the key is not in the m3u8 (K4) | (c), as B-0358 | Held for counsel; not proposed |
| **Deep-search key harvesting, suspected-key list and automatic key verification** | search.js hooks `atob`, `JSON.parse`, `TextDecoder`, typed-array constructors, `DataView`, `Array.prototype.slice / join` and more, in the page and its Web Workers, and reports 16-byte arrays, 24-character base64 and 32-character hex strings as candidate keys (`catCatchAddKey`) (K12); the parser lists "suspected keys" and tries them one by one (K4); keys can also be sent to aria2 and to a local address (2.4.8, 2.5.2) (K7) | **(a) proposed** — the key is taken from the player's memory when the service does not serve it through the playlist ("decrypting protected … keys", "fetching what the service withholds", Circumvention_Exclusions §1) | **Restricted or infeasible** — competitor fact only. Team P to confirm the class (closest existing row ODM-0974, class (c)) (T-K-01) |
| Deep-search discovery of hidden manifests and media | Same hooks plus XHR / fetch and inline-script scanning find m3u8, mpd, Vimeo playlist JSON and media by file header (K12) | (c) | Referred to Team P: observing what the page itself loads is ordinary sniffing; overriding page built-ins to recover deliberately hidden manifests may defeat a protection (T-K-02) |
| Cache capture | Captures the buffered data of a playing video, the user may play it faster; mechanism undocumented (K5) | (c) | Referred (T-K-02); not proposed |
| Video-element, screen-region and WebRTC recording | Video recording "cannot record copyright-protected video" (K5, D Low); screen capture via screen sharing; WebRTC recording for live video-chat sites (K5, K7) | (c) | Referred (T-K-02); WebRTC recording of calls also raises consent questions outside §24 |
| YouTube UMP capture | ump.js wraps `fetch` and XHR on YouTube pages, decodes the player's UMP responses into per-track blobs (cap 4 GB, line 18), no own requests (K11); on by default (`umpDecode: true`, K15) | (c), with B-0277 / B-0386 | Referred; YouTube downloading is already held for counsel |
| Segment "data preprocessing" and one-time URLs | Strips image data from segments disguised as images; reads cached data to handle one-time URLs (K4, K7) | (c) | Referred (T-K-02) |
| Mobile User-Agent simulation; Referer / cookie forwarding to aria2 | `${mobileUserAgent}`; auto-set Referer and cookie parameters (K2) | (b) | Boundary as A-0268 / C-0105: standard strings and the user's own session values, sent only to the user's own downloader |

### 9. Download engine technologies

Browser downloads API (`downloads` permission) for single files; its own downloader page with parallel segment fetch (threads 1–32, browser cap 6 in Chrome), in-memory merge or stream saving, built-in TS→MP4 converter, optional online ffmpeg (WebAssembly); external engines aria2 (RPC) and N_m3u8DL-CLI / -RE (K2, K4, K6). Libraries named in notes: m3u8-decrypt, mpd-parser (K7).

### 10. Supported protocols and file types

HTTP(S) resources selected by suffix, MIME type or regex; HLS (m3u8, EXT-X-MAP, EXT-X-BYTERANGE from 2.6.8; AES-128-CBC only); DASH (mpd); blob URLs; WebRTC streams; YouTube UMP (K2, K4, K7, K11, K12).

### 11. Browser integrations

It is a browser extension (line 7): Manifest V3, all-URL host permissions, content script in all frames at document start, service worker, side panel, context menu, commands (K6). External API for other extensions (K7).

### 12. Automation capabilities

Auto-download of matched resources (and of m3u8 via the parser); auto-send to local endpoint, MQTT or aria2; auto-close pages after download; always-on deep search (K2, K4).

### 13. User interface and customization

Popup, window or side panel; four popup modes; grouping and order; custom CSS; preview player template; about ten languages (K2, K7).

### 14. Performance characteristics

No measurements. Limits in source: files above `chromeLimitSize` (1.8 GiB, shown as "2G") are offered stream saving or bypass online ffmpeg (K17); default m3u8 threads 6 (K15); duplicate checking "too many resources will consume a lot of CPU" (locale `excludeDuplicateResources`, K16); deep search off by default (K15). Documentation only (K4, K5, D Low): in-memory merge "needs enough memory" and may crash the page; Chrome caps parallel requests at 6; deep search "uses a lot of resources" and can stop pages loading; one cache capture at a time.

### 15. Security and privacy (six essential considerations only)

| Consideration | What is known | Class |
|---|---|---|
| Secure credential storage | aria2 RPC secret and MQTT password are settings (password fields) kept with the `storage` permission; encryption NOT documented | C (K2, K6) |
| Safe network connections | MQTT offers wss (default) or ws, default broker the public `test.mosquitto.org:8081` when the user enables MQTT (K15); aria2 RPC over plain HTTP allowed (2.7.0 Firefox); online ffmpeg sends the user's merged file to a web service (within China or Cloudflare) | C, A (K2, K4, K7) |
| Authentication compatibility | Passes the page's Referer, cookies and User-Agent to aria2 and the parser; custom request headers as JSON; aria2 token | C, A (K2, K4) |
| Basic data protection | README: all collected information is stored and processed locally, not sent to remote servers, no trackers — but send-to-local, MQTT, online ffmpeg and key sending send data out when the user enables them (CK-3); broad permissions (all URLs, all frames, document start); clipboard read optional since 2.7.4 | A, C (K1, K6, K7) |
| File integrity verification | None documented for downloads or for CRX / XPI releases (no checksums seen) — UNKNOWN | — |
| Safe archive extraction | Not applicable (no archive extraction) | — |

### 16. Offline capabilities

Local merge and TS→MP4 conversion of already-downloaded segments work in the browser; capture needs live pages. Beyond this NOT INVESTIGATED.

### 17. Limitations

AES-128-CBC only; memory-bound merges; 2 GB online-ffmpeg cap; Chrome concurrency cap; deep search can break pages; MP4 conversion only from TS; Firefox lacks stream saving (K4, K5).

### 18. Missing features

No queue, scheduler or resume across browser restarts documented; no torrent; no integrity checks; no HLS DRM refusal found (the DASH parser detects DRM, §8) (K1–K5, K17; absence in documentation only).

### 19. Pricing and licensing

Free; sponsorship page on the documentation site (K3). Licence GPL-3.0 (repository metadata, K1; AMO "GPL-3.0-only", K8); version 1.0 was MIT, version 2.0 moved to GPL v3; the README gives the reason "希望使用猫抓源码的扩展仍然保持开源" (that extensions using Cat-Catch's source stay open source) (`README.md` lines 96–102, K1). Disclaimer: only for videos the user owns or is authorised to download; users bear full legal responsibility (`README.md` line 62, K1). A design reference, not a component (GPL). Payment infrastructure out of scope.

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Leading open-source resource sniffer (22.5k stars; next registry item 1,955, K13) | Several capabilities sit on or past the circumvention line (§8) |
| Very configurable capture rules and hand-off targets | All-URL permissions and page-function hooking |
| Strong m3u8 tooling with range, live recording, stream saving | Memory-bound processing; 2 GB cap for online ffmpeg |
| Active (2.7.4 on 2026-10-26; master commits to 18 Nov), frequent releases | Unreleased master changes (16–18 Nov) not yet versioned |
| Clear user-responsibility disclaimer and site opt-out | No integrity checks; online ffmpeg sends files to a web service |

### 21. Features worth adopting

Capture rules by suffix / MIME / regex with size filters and a tester (B-0204, P-DSK221-01); copy templates with tags (P-DSK221-02); hand-off with argument templates (P-DSK221-03); captured-list grouping and auto-clear policy (P-DSK221-06, -07); file name from page element (P-DSK221-08); segment range by time (B-0372); site opt-out list (P-DSK221-09); user-responsibility disclaimer text.

### 22. Features worth improving

Online ffmpeg → on-device LGPL FFmpeg or Media3 (ADR-011), never uploading user files; send-to-local and MQTT → local API with authentication (ADR-013); m3u8 merge in memory → streamed to storage with resume.

### 23. Features not worth implementing

Key harvesting, suspected keys and key verification (restricted or infeasible, proposed class (a)); cache capture, recording of video elements / screen / WebRTC, UMP capture, image-wrapper stripping (class (c), referred — not features until counsel says otherwise); online ffmpeg upload; custom CSS; desktop keyboard commands.

### 24. Technical feasibility on Android

No master rows. Cat-Catch runs as a browser extension (Edge and Firefox for Android only). For our product the equivalent surface is the built-in WebView browser (ADR-008) with request interception and injected scripts: rule tables, copy templates, hand-off intents and list policies are app-layer logic (feasible); the class (c) capture scripts depend on counsel; the class (a) key-harvesting hooks are excluded. Proposed tiers above are T1 because Cat-Catch runs on Android browsers; the Phase 4 owner should confirm.

**Proposed changes to other files (not edited here):** registry DSK-221 `current_version` 2.7.4 (2026-10-26) and `audit_tier` 1 per D-081; add Cat-Catch to `found_in` of the 14 rows in §5; Team P to class the deep-search key harvesting (T-K-01) and the class (c) referrals (T-K-02).

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution or task |
|---|---|---|---|---|
| CK-1 | ~~Current version~~ **WITHDRAWN** (D-090 correction round, IR-05 N-08) | GitHub releases and AMO: 2.7.4 (2026-10-26); CHANGELOG lists 2.7.4 (K10, K8, K7) | `manifest.json` re-read verbatim: 2.7.4 since commit 7a05f7a (27 Oct +0800); the first draft's "2.7.2" was a reading-tool artefact | No conflict between sources. Registry and Tier 1 list (2.7.2) still need the update (proposal kept) |
| CK-2 | GitHub stars | Registry 23,016; Tier 1 list 23,015 (GitHub search API) | Repository page 22.5k (K1) | Known (IR4-11); popularity only, no effect on findings |
| CK-3 | Data leaving the device | README: nothing sent to remote servers, no trackers (K1) | Opt-in features send captured data and keys to user endpoints, MQTT brokers and online ffmpeg pages (K2, K4, K7) | Both true: the statement covers default behaviour; record the opt-in flows in §15 |
| CK-4 | Licence wording | Repository metadata: GPL-3.0 (K1) | AMO metadata: "GPL-3.0-only" (K8) | Not a contradiction (same licence family); recorded |

## Unknowns and investigation tasks

| Task | Question | How to close | Device test |
|---|---|---|---|
| T-K-01 | Class of deep-search key harvesting, suspected-key verification and key sending | Team P ruling under Circumvention_Exclusions §1 | None |
| T-K-02 | Class of cache capture, element / screen / WebRTC recording, UMP capture, manifest hooking, image-wrapper stripping | Team P with counsel; read `catch.js`, `recorder*.js`, `webrtc.js` | None |
| T-K-03 | ~~Defaults of every setting; labels~~ — **closed** in the correction round (`js/init.js`, `_locales/*/messages.json`) | — | None |
| T-K-04 | Partly answered: DASH parser detects DRM and shows a refusal message plus the PSSH (`mpd.js` 104–138); HLS refuses SAMPLE-AES-CTR / AES-128-ECB as "not supported". Open: any HLS DRM signal handling, EME detection, and Team P's view on displaying the PSSH | Read `js/m3u8.js` in full; Team P | None |
| T-K-05 | Popup layout, context-menu items, MPD parser options | Read `popup.html`, `mpd.html`, background script | None |
| T-K-06 | Chrome Web Store and Edge Add-ons user counts | Tool gap (D-080 (2)); needs a readable source | None |
| T-K-07 | Format of the external API for other extensions | Read background script | None |
| T-K-08 | Behaviour on Edge / Firefox for Android | Could join a future phone test if the sponsor wishes | Not requested |

## Coverage statement

Checklist lines inspected: 3/18 (2, 7, 9; line 2 kept INSPECTED because labels and defaults are now read, IR-05 N-11); PARTIAL 14 (1, 3–6, 8, 10–17); NOT INVESTIGATED 1 (18) · Features by evidence class (33 features of this audit after the correction round; first class listed): A 7 / B 0 / C 24 / D 2 / E 0 / F 0 (16 features carry more than one class; claims resting only on the documentation site K3–K5 are D Low under D-090) · Master rows citing Cat-Catch: 0 at the first read (23 after D-088(3)); unconfirmed citations 0 · Proposed new rows: 9 (P-DSK221-01…09); `found_in` additions proposed: 14 (applied by D-088(3)) + 2 new (B-0290, B-0193) · Circumvention: 1 group proposed class (a) (key harvesting), 6 groups referred as class (c), 3 kept as class (b) (AES-128 with playlist key, mobile UA / Referer forwarding, DASH DRM refusal message) · Open questions: 7 (T-K-01, -02, -04 partly answered, -05…-08; T-K-03 closed)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075); needs a §15 reviewer who did not write it | — |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (12 claims checked / 1 failed / 0 partial) | N-08 (CK-1 spurious), N-11 (line 2 INSPECTED without labels and defaults), N-02 (summarised reads), N-05 (no Verifier) |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Corrections applied under D-090 (log below); every cited repository file re-read verbatim from a read-only clone; documentation site K3–K5 could not be re-read and is now class D Low | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source re-read verbatim |
|---|---|---|---|
| 1 | N-02 / D-090 (summarised reads) | All cited repository files re-read from a read-only clone (f86e980); header, evidence-class rule and Sources rewritten; K3–K5 documentation pages could not be re-read (not in the repository; raw fetch refused by the proxy, HTTP 403) and are re-classed **D, confidence Low**; claims resting on them alone are marked so, and where source supports a claim the C evidence is now cited instead | README.md, README_en.md, options.html, manifest.json, manifest.firefox.json, CHANGELOG.md, catch-script/ump.js, catch-script/search.js |
| 2 | N-08 CK-1 | Conflict withdrawn: `manifest.json` reads 2.7.4 (line 88) since commit 7a05f7a (27 Oct +0800); §3 and K6 corrected; registry update (2.7.2 → 2.7.4) still proposed | manifest.json; git log |
| 3 | N-11 line 2 | Labels resolved from `_locales/en` and `zh_CN` (133 of 134 keys) and defaults read from `js/init.js` (the first draft named the wrong file, `options.js`); line 2 kept INSPECTED with this reason; T-K-03 closed; defaults added to the inventory (aria2, send-to-local, m3u8 threads 6, MQTT public test broker, deep search off, grouping) | js/init.js lines 32–186; _locales/*/messages.json |
| 4 | Found on the verbatim read (changes before the first read) | Settings → Other gains "Decode YouTube media streams (UMP)" (default on) and "Show a download panel next to videos" (default on, 16 Nov); new inventory row and feature 32; content script `js/video-float.js`, `match_about_blank`; optional `clipboardRead`; Firefox sidebar (16 Nov) — "side panel not Firefox" corrected | options.html lines 741, 840; manifest*.json; commits d630dd2, 7529f1e |
| 5 | T-K-04 (DRM) | DASH parser DRM detection with refusal message and PSSH display found (feature 33, §8 row, §18); HLS SAMPLE-AES-CTR / AES-128-ECB "not supported" confirmed in source (feature 14) | js/mpd.js 104–138; js/m3u8.js 792–793; locales |
| 6 | Proposed rows | P-DSK221-01…09 unchanged; P-DSK221-08 gains C support (`catch.js` 186–188); `found_in` widening proposed for B-0290 and B-0193 (feature 32) | catch.js; baseline_master.csv |
| 7 | Wording | README quote corrected ("of the current page"); Chinese originals given for the Firefox-Android fix, opt-out title, privacy and licence statements; §14 limits split into source (C) and documentation (D Low); §20 weakness "manifest mismatch" replaced | README.md, README_en.md, CHANGELOG.md |
| 8 | Not changed | §8 circumvention classes (a) / (c) unchanged (IR-05 PASS); K8 AMO and K10 releases API (E / A metadata) not re-fetched | — |
| 9 | IR-06 R-03 (VR-D1, 2026-11-19, D-092(3)) | K10 (GitHub releases API, read only through WebFetch, not re-read) relabelled **class D, confidence Low** under D-090: evidence-class rule ("GitHub releases" removed from the A row, new D Low row), K10 source row, checklist line 17, §2 Edge row, §3 and §4 citations. The 2.7.4 date is consistent with the verbatim manifest commit and CHANGELOG; no claim changed | IR-06 §3.6 claim 2 |
