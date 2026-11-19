# Application Dossier — JDownloader 2 (with MyJDownloader)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only) |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams"). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `team3_desktop.md` §1.5, §2, §3, §4, §5 item 3; `board_B_review.md` (rows 8, 13; added rows 15–21; conflicts 5; recommendation 5); `baseline_master.csv` rows naming "JDownloader" or "JDownloader 2" (175 rows when written; 174 in the 18:27 rebuild, B-0429 no longer names JDownloader); `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (175 JD rows, after the D-079 relabel); official pages fetched 2026-11-18 (S4–S6) |
| Limits | No JDownloader build was installed or run. Setting names and defaults were read by team3 from a public source mirror (github.com/mirror/jdownloader) that may lag the live build; Board B confirmed they match the mirror on 2026-11-18, not the live build. The complete Advanced Settings list was not read. `Tier1_Evidence_Verification.csv` did not exist at first writing; its per-row class and result are now carried in §5 and in the Tier 1 section. EV IDs not yet assigned; local labels S1–S9 are used, with proposed SRC IDs listed under Sources |

**ملخص عربي.** (تصحيح 2026-11-18: حلّ الكابتشا آلياً (OCR)، وخدمات حل الكابتشا المدفوعة، وإعادة الاتصال لتغيير عنوان IP لتجاوز حدود المستضيفين، وفك الروابط عبر خدمات debrid — كلها مصنّفة الآن «مقيّدة أو غير ممكنة (تحايل على ضوابط الوصول، المعايير §23)»، وهي ميزات لدى المنافس فقط وليست ميزات لمنتجنا. فئة الدليل لكل سطر صارت من ملف التحقق Tier1: ‏C ‏118، A ‏31، D ‏17، E ‏2، F ‏7.) هذا ملف تدقيق JDownloader 2 من شركة AppWork GmbH، برنامج Java لسطح المكتب (ويندوز وماك ولينكس وأجهزة NAS وDocker) مع خدمة MyJDownloader للتحكم عن بُعد من المتصفح وتطبيق أندرويد رسمي (للتحكم فقط، لا يحمّل بنفسه). JDownloader هو «التصميم المرجعي» لمرحلة تجميع الروابط قبل التحميل (LinkGrabber): فحص الروابط، وتجميعها في حزم، وقواعد التسمية والتوجيه (Packagizer)، والفلاتر، وقواعد النطاقات، ومئات الإضافات للمواقع (لقطة المرآة تضم 1,104 ملف إضافة مستضيف و680 ملف فك روابط)، وحسابات المستضيفين المميزة، وحل الكابتشا، وفك الضغط التلقائي مع قائمة كلمات مرور، وإعادة الاتصال لتغيير عنوان IP، والجدولة، ومحرّر سكربتات JavaScript، ومراقبة المجلدات. أغلب هذه الميزات من الفئة T2 (سطح مكتب فقط): 110 من 175 سطراً في القائمة الرئيسية. الإصدار الحالي غير منشور برقم؛ والترخيص متعارض بين المصادر (صفحة التحميل تقول «مفتوح المصدر»، والفريق 3 يقول GPLv3 مع أجزاء مغلقة). لا توجد اختبارات أجهزة لهذا التطبيق.

Application ID: DSK-002 · Team: B · Lead Analyst: B-T1 (overnight fast-track agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2B (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| Board ruling D-079 applies | Per-row class is taken from `Tier1_Evidence_Verification.csv` (after the D-079 relabel) |
| Setting or behaviour read in the public source mirror (team3 sources J-GS, J-LG, J-EX, J-RC, J-LC, J-PK, J-FWC, J-CRC, J-FF, J-ACC, J-MYCFG, J-API-CFG and others) | C — readable source code of an open-source project (D-079(1)); read, not run; mirror may lag the live build |
| Official knowledge-base article, my.jdownloader.org developer documentation, jdownloader.org download page | A (D-079(4)) |
| my.jdownloader.org apps page (product / client list) and other marketing pages | E (D-079(4)) |
| Third-party review (RapidSeedbox, VideoProc, TechRadar) or Wikipedia | D |
| team3 or Board B "names-only" or "likely" rows | D (likely) or F (names only / unverified) |

## Sources

| Label | Source | Version covered | Access date |
|---|---|---|---|
| S1 | `/home/claude/research/team3_desktop.md` §1.5 (with its sources J-WIKI, J-KB, J-GS … J-TR listed in its "Sources" section), §2 matrix, §3 complaints, §4 porting table, §5 item 3 | Mirror snapshot as of 2026-11-18 | 2026-11-18 |
| S2 | `/home/claude/research/board_B_review.md` | Mirror shallow clone 2026-11-18 | 2026-11-18 |
| S3 | `/home/claude/out/baseline_master.csv` (175 rows naming JDownloader) | — | 2026-11-18 |
| S4 | https://jdownloader.org/download/index | Page last-modified 2025/04/23 per metadata | 2026-11-18 |
| S5 | https://support.jdownloader.org/en/knowledgebase | Category index (partial titles shown) | 2026-11-18 |
| S6 | https://my.jdownloader.org/apps | — | 2026-11-18 |
| S7 | https://my.jdownloader.org/developers/ | As read by team3 (API namespaces) | 2026-11-18 (team3) |
| S8 | https://github.com/mirror/jdownloader | Source mirror (team3 and Board B) | 2026-11-18 |
| S9 | `09_SYSTEM_ARCHITECTURE` ADR-012, ADR-013; `team3_desktop.md` §4 | Our Phase 9 drafts, for §24 consistency only | 2026-11-18 |
| S10 | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (JD rows, after the D-079 relabel) | Per-row source verification | 2026-11-18 |

Proposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00049; S2 SRC-00027; S3 SRC-00066; S4 not registered; S5 SRC-00515 (KB index; articles SRC-00516 onward); S6 not registered; S7 SRC-00449; S8 SRC-00352; S9 and S10 are project files. Final IDs come when the live registries are built.

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: download list, LinkGrabber, bottom search bar with regex, toolbar described; no screenshots read | C, D | S1 §1.5 |
| 2 | Every settings screen and submenu | PARTIAL: General, LinkGrabber, Extraction, Reconnect, Captcha, Accounts, MyJDownloader, Bubbles, Sounds, Updates read from source; layout and full list NOT read | C | S1 |
| 3 | Advanced and expert settings | PARTIAL: Domain rules (JSON), crawler limits, write buffer, mirror detection; the full Advanced Settings table was not read (S1 §5 item 3) | C, A | S1; S5 |
| 4 | Hidden, contextual, long-press actions | PARTIAL: Event Scripter custom buttons in toolbar, menus, context menus and tray; full context-menu list NOT read | C | S1 (J-ES, J-ESSRC) |
| 5 | Task details and context menus | PARTIAL: force download, stop mark, priority, reset, split package by hoster, online check, variants | C, A | S1; S7 |
| 6 | Queue management and scheduling | INSPECTED from source: limits, per-host limits, forced downloads, auto-increase, stop mark, scheduler rule types and actions | C | S1 (J-GS, J-SCH) |
| 7 | Browser integrations and extensions | PARTIAL: Click'n'Load 2 / FlashGot listener on port 9666; MyJDownloader extensions for Chrome, Firefox, Edge (Opera link placeholder); MV3 install problem article | A, C | S1; S5; S6 |
| 8 | Protocols and file formats | PARTIAL: HTTP(S) via plugins, Usenet (NNTP / nntps), Metalink, containers DLC / CCF / RSDF, HLS / DASH via FFmpeg; NZB and extra formats names-only | C, A, F | S1; S2 rows 16, 18 |
| 9 | Import and export | PARTIAL: containers import; proxy-list import / export (names-only); 5 list backups; JD2 list and account import (names-only) | C, F | S1; S2 rows 16, 20 |
| 10 | Notifications and background behavior | PARTIAL: bubbles with position, timeout 15 s, fade 900 ms; silent mode; anti-standby; headless | C | S1 (J-BUB) |
| 11 | Error handling and recovery | PARTIAL: retry waits per error class, plugin retries, crawler retry tasks, "plugin defect" status, captcha skip logic | C, A | S1 |
| 12 | Advanced configuration | PARTIAL (same as line 3) | C | S1 |
| 13 | Accessibility and customization | PARTIAL: themes, languages, font-size setting (KB article "How to adjust font size"); screen-reader support NOT INVESTIGATED | A, D | S1; S5 |
| 14 | Developer APIs and integrations | PARTIAL: published API namespaces and transport read; method-level behaviour not read (review F-10) | A | S1 (J-API); S7 |
| 15 | Release-note-only features | NOT INVESTIGATED: JDownloader ships by continuous update; no release notes were found or read | — | S1 |
| 16 | Documentation, source code or testing discoveries | PARTIAL: source mirror read by team3 and Board B (1,104 hoster and 680 decrypter plugin files) | C | S2 row 21 |
| 17 | Release history | NOT INVESTIGATED: no public version history; download page shows no version number | — | S4 |
| 18 | Developer documentation | PARTIAL: KB "Developer" category (self-compiled build, IntelliJ / Eclipse setup) and the MyJDownloader API page exist; not read in full | A | S5; S7 |

## Screen and setting inventory

None of these screens was seen. Items come from source classes and KB articles.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Download list | Main window, Downloads tab | Packages and links; priorities HIGHEST…LOWEST; stop mark; force download; reset; bottom search bar (regex) | PARTIAL | C, A | S1 |
| LinkGrabber | Main window, LinkGrabber tab | Staging area; online check; packages; Various / offline packages; split by hoster; variants; views sidebar; restore filtered links | PARTIAL | C, A | S1 |
| Add links dialog | LinkGrabber → Add new links | Destination, package name, comment, archive password, auto-extract, download password, priority; pre-parser for passwords; clipboard pre-fill | PARTIAL | C, D | S1 (J-LG, J-RSB) |
| Settings → General | Settings | Max simultaneous downloads (default 3); chunks per file (1, range 1–20); per-host limit; speed limit; free-space check (128 MB kept); if-file-exists (ask); hash check; clean-up policy; auto-start countdown | PARTIAL | C | S1 (J-GS); S2 row 8 |
| Settings → Connection / Proxy manager | Settings | HTTP, HTTPS, SOCKS4, SOCKS5, direct, PAC; list import; per-proxy ban 15 min | PARTIAL | C, D | S1; S2 row 20 |
| Settings → Account manager | Settings or menu | Hoster and multi-hoster accounts; premium toggle; account refresh; cookie login; temp-disable timeouts; account usage rules | PARTIAL | C, A | S1 (J-ACC, J-COOKIE); S2 row 15 |
| Settings → Captcha | Settings | Dialog solvers (user solves); browser solver (user solves); paid services (9kw, Anti-Captcha, 2Captcha, DeathByCaptcha, ImageTyperz, CheapCaptcha, CaptchaSolutions, EndCaptcha) — the paid services and OCR are **restricted or infeasible (access-control circumvention, Research_Standards §23)**; sound; countdowns | PARTIAL | C, A | S1 |
| Settings → Reconnect | Settings | Methods (LiveHeader, UPnP, external program, batch, device scripts — names only); wizard; IP check; timings. Purpose: a new IP to get past per-IP hoster limits — **restricted or infeasible (access-control circumvention, Research_Standards §23)** | PARTIAL | C, F | S1 (J-RC); S2 row 17 |
| Settings → Archive extractor | Settings / Extensions | Auto-extract; password list; extraction path and sub-folder pattern; deep extraction; file blacklist; delete after extraction; overwrite; CPU priority | PARTIAL | C | S1 (J-EX) |
| Settings → Packagizer | Settings | Rules: conditions → actions; variables `<jd:…>` | PARTIAL | C, A | S1 (J-PK, J-PKC) |
| Settings → LinkGrabber filter | Settings | Filters and views; conditions incl. name, size, type, hoster, source, origin, status; wildcard / regex | PARTIAL | A, C | S1 (J-FILT, J-FR) |
| Advanced Settings | Settings → Advanced | Domain rules JSON; LinkCrawler rules JSON; crawler limits; write buffer; mirror detection; file-name clean-up maps; full table NOT read | PARTIAL | C, A | S1 §5 item 3 |
| Extensions → Scheduler | Settings → Extensions | Rule types once / hourly / daily / weekdays / interval; actions listed in §12 | PARTIAL | C | S1 (J-SCH) |
| Extensions → Event Scripter | Settings → Extensions | JavaScript scripts, triggers, permission prompts, custom buttons | PARTIAL | A, C | S1 (J-ES, J-ESSRC) |
| Extensions → Folder Watch | Settings → Extensions | Watched folder, interval, `.crawljob` fields | PARTIAL | A, C | S1 (J-FW, J-FWC) |
| Extensions → Shutdown, Anti-Standby, Info Bar, Chat, Translator | Settings → Extensions | As named | PARTIAL (names; behaviour of Anti-Standby inferred) | C | S1 (J-EXT) |
| Settings → MyJDownloader | Settings | Account, device name, direct connection LAN / LAN+WAN manual / LAN+WAN UPnP, port 3129 | PARTIAL | C | S1 (J-MYCFG); S2 row 13 |
| Settings → Bubble notifications | Settings | Events, position, transparency, timeout, fade | PARTIAL | C | S1 (J-BUB) |
| Settings → Plugins | Settings | Per-plugin settings; plugin blacklist | PARTIAL | C, A | S1 |
| Update dialog | Automatic | Silent plugin updates; check every 10 min; install on exit | PARTIAL | C | S1 (J-UPD) |
| Captcha dialogs | During downloads | Text, click, multi-click; countdown | PARTIAL | C | S1 |
| Download-list context menu | Right-click | Items not enumerated (force, priority, reset, stop mark, online check from API names) | PARTIAL | A | S1 (J-API) |
| Tray menu | System tray | Exists (Event Scripter can add buttons there); items NOT INVESTIGATED | PARTIAL | C | S1 |
| MyJDownloader web UI | my.jdownloader.org | Start / stop / pause, add links and containers, Click'n'Load from another computer, captcha solving | PARTIAL | A | S6 |
| MyJDownloader Android app | Play / official link | Remote control only; its own feature list is not published on the apps page | PARTIAL | A | S6 |

## Sections

### 1. Application identity and developer

JDownloader 2, developer AppWork GmbH (S1, D via Wikipedia; not re-read on an AppWork page). Java application. Companion cloud service MyJDownloader with web UI, official Android app and browser extensions (S6, A).

### 2. Supported platforms

| Platform | Evidence | Class |
|---|---|---|
| Windows | Alternative installer "x86, Java 1.8" without optional offers; team3 adds x64 and ARM64 installers | A (S4); D (S1) |
| macOS | Separate downloads for Catalina and later, High Sierra / Mojave, Lion 10.7+, Snow Leopard 10.6 | A (S4) |
| Linux | Installer | A (S4) |
| Any OS with Java | MULTIOS JAR without installer | A (S4) |
| NAS / embedded, Synology, Docker | Installation guides; KB "Docker container for JDownloader"; headless mode | A (S4, S5) |
| Android | No downloader; MyJDownloader Android app controls a desktop instance | A (S6) |
| Java requirement | Java 8+ / OpenJDK 11+ per team3; download page states only "Java 1.8" on the Windows alternative installer | D, A |

### 3. Current version and research date

UNKNOWN. The download page shows no version number (page metadata last-modified 2025/04/23, S4). JDownloader uses continuous deployment with plugin updates every few minutes and an update check every 10 minutes (S1, C). Research date 2026-11-18; source mirror state of the same date (S2).

### 4. Official documentation and sources

Support knowledge base with categories Advanced features, Captchas, Community Projects, Developer, Event Scripter, Extraction, FAQ, Folder Watch, General, Headless & Embedded Devices, Installation, LinkCrawler Rules, Linkgrabber, MyJDownloader, Packagizer, Plugins, Premium, Reconnect, Settings, Troubleshooting, Usenet (S5, A). MyJDownloader developer API page (S7). Public source mirror (S8). No user manual or full settings reference.

### 5. Complete feature inventory

All 175 master-list rows that named JDownloader when this dossier was written (174 in the 18:27 rebuild: B-0429 no longer names it), with tier and Android feasibility from the master list. Class (corrected 2026-11-18, review F-11): the per-row class and verification result now come from `Tier1_Evidence_Verification.csv` after the D-079 relabel (S10) — C 118, A 31, D 17, E 2, F 7. Rows marked **restricted or infeasible (access-control circumvention, Research_Standards §23)** describe JDownloader's means of getting past site access controls and per-IP limits (captcha OCR, paid captcha solvers, IP reconnect, debrid unlock); they are recorded as competitor facts only and are not product features (review F-06). EV IDs: not assigned.

| Feature ID | Category | Feature | Tier | Android feasibility | Status | Class |
|---|---|---|---|---|---|---|
| A-0001 | A1 Download engine | Multi-part segmented download | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0026 | A1 Download engine | Per-server connection exceptions table | T0 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0062 | A1 Download engine | Session list backups | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0070 | A1 Download engine | Per-error-class retry wait times | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0071 | A1 Download engine | Plugin retry count | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0080 | A1 Download engine | Write buffer size | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0096 | A1 Download engine | Automatic hash check after download (CRC/SFV/MD5/SHA1) | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0107 | A1 Download engine | Mirror detection by name and size | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0112 | A1 Download engine | Global speed limit, changeable live | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0118 | A1 Download engine | Remember limiter state across restarts | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0119 | A1 Download engine | Pause mode as trickle throttle | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0121 | A1 Download engine | Speed schedule by weekday and time | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0136 | A1 Download engine | Duplicate link policy | T0 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| A-0137 | A1 Download engine | Server file time on local file | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0139 | A1 Download engine | Link checker before download | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0148 | A1 Download engine | File-exists conflict policy | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0178 | A2 Protocols and sources | Metalink v3 and v4 files | T1 | high | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0193 | A2 Protocols and sources | NNTP binary download | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0194 | A2 Protocols and sources | NZB files | T2 | high | Advertised but unclear | A (Tier 1: NOT FOUND) |
| A-0238 | A3 Network | SOCKS5 proxy | T1 | high | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0239 | A3 Network | SOCKS4 / SOCKS4a proxy | T1 | high | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0241 | A3 Network | PAC script | T1 | medium | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0242 | A3 Network | Use system proxy | T1 | high | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0248 | A3 Network | Proxy manager with multiple proxies | T0 | high | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0279 | A3 Network | Cookie login with pasted browser export | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0283 | A3 Network | Saved site logins list | T1 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0419 | A5 Cloud, hosters, debrid, remote control and sync | MediaFire links | T2 | medium | Unknown | F (Tier 1: NOT CHECKED) |
| A-0440 | A5 Cloud, hosters, debrid, remote control and sync | Hoster and decrypter plugin ecosystem | T2 | low | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0442 | A5 Cloud, hosters, debrid, remote control and sync | Free-hoster handling | T2 | medium | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0443 | A5 Cloud, hosters, debrid, remote control and sync | Premium / multi-hoster account manager — multi-hoster ("debrid") part: **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature; the user's own premium account login is not affected | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0444 | A5 Cloud, hosters, debrid, remote control and sync | Account usage rules | T2 | medium | Advertised but unclear | C (Tier 1: NOT FOUND) |
| A-0445 | A5 Cloud, hosters, debrid, remote control and sync | Per-plugin settings | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0449 | A5 Cloud, hosters, debrid, remote control and sync | Container files (DLC / CCF / RSDF and others) | T2 | medium | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0450 | A5 Cloud, hosters, debrid, remote control and sync | Click'n'Load 2 listener | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0451 | A5 Cloud, hosters, debrid, remote control and sync | Automatic IP reconnect — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0452 | A5 Cloud, hosters, debrid, remote control and sync | Reconnect timing and retries — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0453 | A5 Cloud, hosters, debrid, remote control and sync | External IP check — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature (part of the IP-reconnect family) | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0454 | A5 Cloud, hosters, debrid, remote control and sync | Reconnect methods and wizard — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0455 | A5 Cloud, hosters, debrid, remote control and sync | Built-in captcha OCR — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0456 | A5 Cloud, hosters, debrid, remote control and sync | Captcha dialogs | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0457 | A5 Cloud, hosters, debrid, remote control and sync | Browser-based captcha solver | T2 | medium | Officially documented, not independently verified | A (Tier 1: NOT FOUND) |
| A-0458 | A5 Cloud, hosters, debrid, remote control and sync | Paid captcha-solver services — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | medium | Officially documented, not independently verified | A (Tier 1: PARTIAL) |
| A-0459 | A5 Cloud, hosters, debrid, remote control and sync | Remote captcha solving / relay | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0460 | A5 Cloud, hosters, debrid, remote control and sync | Captcha quality rules and skip logic | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0470 | A5 Cloud, hosters, debrid, remote control and sync | MyJDownloader remote | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0471 | A5 Cloud, hosters, debrid, remote control and sync | MyJDownloader direct connection modes | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0472 | A5 Cloud, hosters, debrid, remote control and sync | Remote extraction and account management | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0486 | A5 Cloud, hosters, debrid, remote control and sync | Self-hosted web UI / headless server | T2 | medium | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| A-0491 | A5 Cloud, hosters, debrid, remote control and sync | Local deprecated API port | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0501 | A5 Cloud, hosters, debrid, remote control and sync | Cloud-relayed remote control without port forwarding | T1 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0509 | A6 Queues and concurrency | Maximum simultaneous downloads | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0513 | A6 Queues and concurrency | Max simultaneous downloads per host | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0516 | A6 Queues and concurrency | Auto-increase parallel downloads on low speed | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0518 | A6 Queues and concurrency | Force download (bypass the limit) | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| A-0531 | A6 Queues and concurrency | Packages / groups as queue units | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| A-0547 | A6 Queues and concurrency | Per-download priority | T1 | high | Advertised but unclear | A (Tier 1: CONFIRMED) |
| A-0548 | A6 Queues and concurrency | Stop mark / stop after current download | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0029 | B1 Link capture and adding downloads | Background clipboard monitoring | T0 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0037 | B1 Link capture and adding downloads | Add-links dialog pre-filled from clipboard | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0038 | B1 Link capture and adding downloads | Pre-parser finds archive passwords in pasted text | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0039 | B1 Link capture and adding downloads | Browser extension / integration module | T2 | low | Officially documented, not independently verified | E (Tier 1: CONFIRMED) |
| B-0057 | B1 Link capture and adding downloads | Desktop extension sends links to the phone app | T1 | medium | Officially documented, not independently verified | E (Tier 1: CONFIRMED) |
| B-0086 | B1 Link capture and adding downloads | Per-download auto-extract flag | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0087 | B1 Link capture and adding downloads | Duplicate-link dialog on add | T0 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0103 | B1 Link capture and adding downloads | Add-links dialog package fields | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0104 | B1 Link capture and adding downloads | Download-folder and package-name history | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0128 | B1 Link capture and adding downloads | Extra container and import formats | T2 | medium | Advertised but unclear | C (Tier 1: NOT FOUND) |
| B-0129 | B1 Link capture and adding downloads | Auto-import and auto-open containers after download | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0137 | B1 Link capture and adding downloads | LinkGrabber staging area | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0138 | B1 Link capture and adding downloads | Deep analyse of arbitrary pages | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0139 | B1 Link capture and adding downloads | Crawler thread pool | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0140 | B1 Link capture and adding downloads | Crawler retry tasks by error type | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0141 | B1 Link capture and adding downloads | LinkCrawler rules (five types) | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0142 | B1 Link capture and adding downloads | Direct-HTTP acceptance policy | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0143 | B1 Link capture and adding downloads | Auto-confirm and auto-start of grabbed links | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0144 | B1 Link capture and adding downloads | Offline package and Various package | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0145 | B1 Link capture and adding downloads | Archive packagizer | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0146 | B1 Link capture and adding downloads | Split package by hoster | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0147 | B1 Link capture and adding downloads | File-name correction across split parts | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0148 | B1 Link capture and adding downloads | LinkGrabber filters (permanent exclusion) | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0149 | B1 Link capture and adding downloads | Views (quick filters) | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0150 | B1 Link capture and adding downloads | Sub-folder by package | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0245 | B2 Built-in browser | Site logins scoped by URL path | T1 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0273 | B3 Media and stream download | Site extractor framework | T1 | medium | Officially documented, not independently verified | D (Tier 1: NOT FOUND) |
| B-0314 | B3 Media and stream download | Variants per media link | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0315 | B3 Media and stream download | Playlist download | T1 | medium | Officially documented, not independently verified | A (Tier 1: NOT FOUND) |
| B-0318 | B3 Media and stream download | Single video or whole playlist prompt | T2 | high | Officially documented, not independently verified | F (Tier 1: NOT CHECKED) |
| B-0364 | B3 Media and stream download | Merge separate audio and video | T1 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0429 | B3 Media and stream download | CDM key extraction / licence-server spoofing / RTMPE | T3 | blocked | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| B-0482 | B4 Site and content capture | Image gallery download | T3 | medium | Officially documented, not independently verified | D (Tier 1: NOT FOUND) |
| B-0496 | B5 Post-download processing | MD5 | T0 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0497 | B5 Post-download processing | SHA-1 | T0 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0499 | B5 Post-download processing | CRC / SFV | T2 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0504 | B5 Post-download processing | Automatic hash check with retry | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0505 | B5 Post-download processing | Sidecar / Metalink checksum compare | T2 | high | Advertised but unclear | F (Tier 1: NOT CHECKED) |
| B-0508 | B5 Post-download processing | Auto-extract after download | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0509 | B5 Post-download processing | Supported archive formats | T1 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0510 | B5 Post-download processing | RAR / RAR5 extraction | T2 | medium | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0511 | B5 Post-download processing | Multi-part archives | T1 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0512 | B5 Post-download processing | Archive password | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0513 | B5 Post-download processing | Password list with auto-try | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0514 | B5 Post-download processing | Delete archives after extraction | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0515 | B5 Post-download processing | Custom extraction path and sub-folder pattern | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0516 | B5 Post-download processing | Deep extraction | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0517 | B5 Post-download processing | Do-not-extract file blacklist | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0518 | B5 Post-download processing | Extraction overwrite policy and CPU priority | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0519 | B5 Post-download processing | Extraction queue and progress | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0530 | B5 Post-download processing | FFmpeg command templates | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0539 | B5 Post-download processing | File time from server | T1 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0547 | B5 Post-download processing | Regex file-name clean-up maps | T2 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| B-0605 | B6 Scheduling and automation | Scheduler rule types | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0606 | B6 Scheduling and automation | Scheduled actions: start, stop, pause, unpause | T1 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0607 | B6 Scheduling and automation | Scheduled actions: speed, chunks, connections, stop mark | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0608 | B6 Scheduling and automation | Scheduled actions: accounts, reconnect, captcha service, restart — the reconnect and captcha-service actions: **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0614 | B6 Scheduling and automation | Start queues or unfinished tasks at launch | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0633 | B6 Scheduling and automation | Domain rules | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0634 | B6 Scheduling and automation | Packagizer rule engine | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0635 | B6 Scheduling and automation | Packagizer actions: folder, name, rename, move | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0636 | B6 Scheduling and automation | Packagizer actions: priority, extract, start, chunks | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0637 | B6 Scheduling and automation | Packagizer variables | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0644 | B6 Scheduling and automation | Remove finished entries automatically | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0646 | B6 Scheduling and automation | Shutdown / sleep / hibernate | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0657 | B6 Scheduling and automation | Growl notifications | T2 | low | Advertised but unclear | C (Tier 1: NOT FOUND) |
| B-0660 | B6 Scheduling and automation | Event Scripter (JavaScript) | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0661 | B6 Scheduling and automation | Script triggers: download and package events | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0662 | B6 Scheduling and automation | Script triggers: extraction, crawler, reconnect, captcha, timer, API — the reconnect and captcha triggers: **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0663 | B6 Scheduling and automation | Custom-button script triggers | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0674 | B6 Scheduling and automation | Built-in extension modules | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0678 | B6 Scheduling and automation | Folder Watch with job files | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0679 | B6 Scheduling and automation | Crawl-job fields | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0690 | B7 Hoster/account and captcha features | Silent plugin updates | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0691 | B7 Hoster/account and captcha features | Plugin blacklist | T2 | high | Officially documented, not independently verified | F (Tier 1: NOT CHECKED) |
| B-0695 | B7 Hoster/account and captcha features | Hoster-unavailable retry waits | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0702 | B7 Hoster/account and captcha features | Premium on/off toggle and account refresh | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0703 | B7 Hoster/account and captcha features | Account temp-disable timeouts | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0706 | B7 Hoster/account and captcha features | Download password for protected hoster files | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0709 | B7 Hoster/account and captcha features | Debrid link unlock — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | medium | Officially documented, not independently verified | F (Tier 1: NOT CHECKED) |
| B-0718 | B7 Hoster/account and captcha features | Browser / WebView captcha solver | T2 | medium | Officially documented, not independently verified | A (Tier 1: NOT FOUND) |
| B-0722 | B7 Hoster/account and captcha features | Silent mode for captcha dialogs | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| B-0728 | B7 Hoster/account and captcha features | Reconnect wizard — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0730 | B7 Hoster/account and captcha features | Reconnect control from scheduler and API — **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| B-0731 | B7 Hoster/account and captcha features | Bulk online-status check | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| C-0039 | C1 Main interface and download list | Saved views and permanent filters | T2 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| C-0043 | C1 Main interface and download list | Regex search | T2 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| C-0046 | C1 Main interface and download list | Packages (grouped links) | T1 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| C-0087 | C1 Main interface and download list | Delete options: list only, trash, permanent | T1 | medium | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| C-0094 | C1 Main interface and download list | Description / comment field | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0124 | C1 Main interface and download list | Stop-or-force prompt for queued items | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0189 | C2 Notifications, widgets, tiles, overlays and dialogs | Configurable notification bubbles | T2 | low | Officially documented, not independently verified | F (Tier 1: NOT CHECKED) |
| C-0190 | C2 Notifications, widgets, tiles, overlays and dialogs | Silent / gaming mode | T2 | medium | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| C-0192 | C2 Notifications, widgets, tiles, overlays and dialogs | Third-party notification relays | T2 | medium | Advertised but unclear | C (Tier 1: NOT FOUND) |
| C-0250 | C4 File management and storage | Recent and favourite folders | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0254 | C4 File management and storage | Sub-folder per site, playlist or metadata | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0278 | C4 File management and storage | Free-space check before start | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0282 | C4 File management and storage | Illegal-character and long-name fixes | T1 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| C-0300 | C4 File management and storage | Move / rename follow-through | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0301 | C4 File management and storage | Delete empty sub-folders | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0303 | C4 File management and storage | Use server time for the file | T1 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0308 | C4 File management and storage | Auto-clean finished items policy | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0314 | C4 File management and storage | Custom data directory / portable mode | T2 | low | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| C-0323 | C5 Settings and profiles | Resume unfinished downloads at launch | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0324 | C5 Settings and profiles | Launch countdown before auto-start | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0334 | C5 Settings and profiles | Keep device awake (wake lock / Wi-Fi lock) | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0337 | C5 Settings and profiles | Per-host rules with wildcards | T1 | high | Officially documented, not independently verified | A (Tier 1: CONFIRMED) |
| C-0343 | C5 Settings and profiles | Live limit change while downloading | T0 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0344 | C5 Settings and profiles | Speed limiter on/off switch | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0429 | C7 Statistics, logs and diagnostics | Plugin-defect status and error reports | T2 | high | Officially documented, not independently verified | F (Tier 1: NOT CHECKED) |
| C-0468 | C8 Platform integration and accessibility | Large text / OS font scale | T1 | high | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |
| C-0475 | C8 Platform integration and accessibility | Periodic update check with change list | T1 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| C-0504 | C9 Monetisation and distribution | Donation / sponsorship option | T1 | medium | Officially documented, not independently verified | D (Tier 1: CONFIRMED) |
| X-0001 | C4 File management and storage | Create destination folder at download start | T2 | high | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| X-0002 | B6 Scheduling and automation | Info Bar extension | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| X-0003 | B6 Scheduling and automation | Chat extension | T2 | low | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| X-0004 | B6 Scheduling and automation | Translator extension | T2 | medium | Officially documented, not independently verified | C (Tier 1: CONFIRMED) |
| X-0013 | B5 Post-download processing | In-app FFmpeg installer | T2 | medium | Officially documented, not independently verified | C (Tier 1: NOT FOUND) |

Rows added by Board B as "names-only" and not yet in the list above as separate rows: account usage rules (A-0444 covers it), extra container formats NZB / SFDL / AMZ / Metalink / internet-shortcut / JD2 list and account import / SFT, reconnect plugin set, generic NZB decrypter, Growl extension, PAC proxy selector and proxy list import / export, plugin volume 1,104 hoster + 680 decrypter files (S2 rows 15–21; class F except the plugin count, which is a snapshot count, class C).

### 6. Advanced features

| Feature | Detail | Class |
|---|---|---|
| LinkGrabber staging | Collect, check online status, size, group into packages before download; auto-confirm after 15 s optional | C, A |
| Packagizer | Condition → action rules (folder, priority, name, rename, move, extract, auto-start, forced start, chunks, comment); variables | C, A |
| Domain rules | JSON by domain / plugin / account / file-name regex setting chunks and parallelism | A |
| LinkCrawler rules | DIRECTHTTP, DEEPDECRYPT, REWRITE, SUBMITFORM, FOLLOWREDIRECT | A, C |
| Hoster and decrypter plugins | 1,104 + 680 plugin files in the mirror snapshot; silent updates | C |
| Accounts | Premium accounts and cookie login from browser exports; multi-hoster ("debrid") unlock is **restricted or infeasible (access-control circumvention, Research_Standards §23)** | C, A |
| Captcha | Dialogs, browser solver and remote solving through MyJDownloader (the user solves the captcha); OCR (JAntiCaptcha) and paid solving services are **restricted or infeasible (access-control circumvention, Research_Standards §23)** | C, A |
| Archive extraction | ZIP, RAR, 7z incl. multi-part; password list; deep extraction with blacklist | C |
| IP reconnect | Router scripts / UPnP / external program to obtain a new IP for per-IP hoster limits — **restricted or infeasible (access-control circumvention, Research_Standards §23)** | C, F |
| Event Scripter | JavaScript with per-API permission prompts; many triggers | A, C |
| MyJDownloader | Cloud relay remote control; AES-128-CBC payload encryption and HMAC-SHA256 signatures | A |
| Usenet | Provider plugins and generic `nntps://` accounts | A |
| FFmpeg muxing | HLS / DASH, mux to MP4 / MKV / WebM, audio extraction; FFmpeg installable from inside JD | C, D |

### 7. Small features and settings

Pause as a trickle (10240 B/s) to keep sessions alive; stop mark; force download up to 5 above the limit; auto-increase parallel downloads when total speed is low; 128 MB always kept free; write buffer 500 KB flushed at 80 % or 2 min; create folder at download start; move / rename follow-through; delete empty sub-folders; 25-entry folder and package-name histories; regex file-name clean-up maps; launch countdown 10 s; 5 list backups (S1, C; Board B verified the defaults in row 8, S2).

### 8. Hidden or less obvious capabilities

Advanced Settings exposes many keys not on the normal pages (S1 §5 item 3, full list NOT read). Event Scripter can add custom buttons to toolbar, menus, context menus, bottom bars and tray (C). Local deprecated API on port 3128, localhost only by default (C). Pre-parser finds archive passwords in pasted text (B-0038, C).

### 9. Download engine technologies

Java download controller with per-plugin download logic; chunked HTTP up to 20 chunks; write buffer and delayed-write mode; hash check; FFmpeg / ffprobe as external tools with command templates (S1, C). Specific HTTP library: NOT INVESTIGATED.

### 10. Supported protocols and file types

HTTP / HTTPS (direct and via plugins), Usenet NNTP / NNTPS, Metalink, containers DLC / CCF / RSDF (C, A); HLS and DASH through FFmpeg (C; KB FAQ "HLS streaming downloads and related problems", A); NZB parsed into Usenet downloads (names-only, F). FTP, BitTorrent and SFTP: not supported per team3 matrix (○ for BitTorrent and SFTP; FTP NOT INVESTIGATED).

### 11. Browser integrations

Click'n'Load 2 / FlashGot listener on port 9666, localhost by default with an authorised-websites list (C); MyJDownloader extensions for Chrome, Firefox, Edge; Opera link is a placeholder on the apps page (A, S6); Chrome Manifest V3 broke the extension install path (KB article title, A, S5); clipboard observer on by default (C); KB "How to Set the Default Browser for Links" (A).

### 12. Automation capabilities

Scheduler actions: start, stop, pause, unpause; set speed; disable limit; set chunks; set connections; set stop mark; add all downloads; enable / disable account; enable / disable reconnect; reconnect now; switch captcha service; restart JD (C). The reconnect and captcha-service actions are restricted or infeasible (access-control circumvention, Research_Standards §23). Event Scripter triggers: controller start / stop, running / paused / stopped, package finished, archive extracted, JD started, new file, new crawler job, new link, packagizer, before / after reconnect, before / after captcha, interval, remote API event, custom buttons (C, A). Folder Watch with 19-field `.crawljob` files (A, C). Shutdown extension (C).

### 13. User interface and customization

Swing desktop UI with themes, multilingual interface, font-size setting (S1, D; KB article, A). Users call the UI dated (S1 §3, D). Views, filters, regex search (C).

### 14. Performance characteristics

No measurements. Defaults that bound throughput: 3 simultaneous downloads, 1 chunk per file (max 20), optional per-host limit (C, Board B verified). Reviewers recommend 3–5 chunks (D). Complaints: periodic HDD wake-ups on NAS (KB article, A). No device test applies (desktop software).

### 15. Security and privacy (six essential considerations only)

| Consideration | What is known | Class |
|---|---|---|
| Secure credential storage | Account passwords, cookie logins and basic-auth store kept by JD; storage format and encryption NOT INVESTIGATED | C (existence) |
| Safe network connections | TLS behaviour and certificate-validation defaults NOT INVESTIGATED; MyJDownloader uses AES-128-CBC and HMAC-SHA256 on top of its transport | A |
| Authentication compatibility | Premium accounts, cookie login, HTTP / FTP basic-auth store per host, Usenet accounts | C, A |
| Basic data protection | Automated beta error reports exclude IP and file name (S1, A / D); local API restricted to localhost by default; Click'n'Load localhost-only with authorised-websites list | C, A |
| File integrity verification | CRC / SFV / MD5 / SHA1 check after download on by default; retry on failure | C, A |
| Safe archive extraction | Extraction path and sub-folder pattern; deep-extraction blacklist (exe, msi, bat, sh…); overwrite policy "ask" by default. Path-traversal and size / count limits NOT INVESTIGATED | C |

History recorded as fact only (security research is deferred): installer adware complaints in 2012 and 2014; a clean alternative installer exists (S1; S4 confirms an installer "without any optional software offers", A).

### 16. Offline capabilities

Extraction, hash checks, Packagizer and list management work locally; captcha solving and plugin updates need network. NOT INVESTIGATED beyond this.

### 17. Limitations

Captchas not solvable for free (Cloudflare Turnstile, CutCaptcha) end as "skipped – captcha required" (A); plugins break after site changes ("Plugin Defect / Outdated", A); links shown offline (A); reconnect "not always effective" (D); Java dependency; dated UI; partly closed source (D) (S1 §3).

### 18. Missing features

BitTorrent, SFTP, ed2k, adaptive mirror selection with server statistics, documented JSON-RPC in aria2 style, media preview while downloading (S1 §2 matrix, D).

### 19. Pricing and licensing

Free; donation button (S4, A); team3: "donationware". Licence: see conflict C1 — the download page says "free, open-source download management tool" (S4, A); team3 says "stated as GPLv3 but partly closed-source (Wikipedia notes some source files are not public)" (S1, D). Captcha-solving services are paid third-party services (about $1.50 per 1000 per team3, D) — recorded as a fact only; they are restricted or infeasible (access-control circumvention, Research_Standards §23). Payment infrastructure out of scope.

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Reference design for link staging, packaging and rule-based routing | Desktop-only Java app; Android app is a remote only |
| Very large site coverage through plugins updated continuously | Plugin breakage and captcha walls |
| Deep automation: scheduler, Event Scripter, Folder Watch | Dated UI; installer history |
| Cloud relay remote control with documented API and end-to-end style payload encryption | Licence status unclear |
| Archive extraction with password list | Reconnect depends on router control |

### 21. Features worth adopting

LinkGrabber staging with online check and packages (B-0137, B-0731); Packagizer rules and variables (B-0634–B-0637); filters and views (B-0148, B-0149); domain rules (B-0633); pause-as-trickle (A-0119); stop mark (A-0548); auto-increase parallel downloads (A-0516); per-error-class retry waits (A-0070); free-space reserve; move / rename follow-through (C-0300); archive password list and auto-try (B-0513); hash check after download with retry (B-0504); Folder Watch with job files, adapted to SAF (B-0678, B-0679); scheduler actions (B-0605–B-0607).

### 22. Features worth improving

Event Scripter → a sandboxed, permissioned script engine with a smaller API (our ADR-012); MyJDownloader relay → LAN-first local API (our ADR-013); captcha → only user-solved in WebView (the user answers the challenge); automatic OCR and paid solving services are restricted or infeasible (access-control circumvention, Research_Standards §23) and are not offered at all, not merely off by default (review F-06; **ruled** by D-082(2) — access-control circumvention can never be product functionality — and D-084(1) / D-085: IP reconnect to reset a hoster's per-IP limit is class (a) EXCLUDED; a plain reconnect after network loss, and the scheduler / script "reconnect" action B-0608 / B-0662 used only for the user's own network, stay class (b)); bubbles → Android notifications with actions.

### 23. Features not worth implementing

IP reconnect via router scripts (A-0451–A-0454, B-0728, B-0730), built-in captcha OCR (A-0455), paid captcha solvers (A-0458) and debrid link unlock (B-0709): **restricted or infeasible (access-control circumvention, Research_Standards §23)** — they exist to get past site access controls and per-IP rate limits; this is the reason they are excluded, not only feasibility (phones rarely control the router, and on mobile data there is none, S1 §4); Chat and Translator extensions (X-0003, X-0004); Growl; tray and Swing-specific UI; the historical RTMPE / DRM item B-0429 is T3 "blocked" and is never product functionality (Research_Standards §8).

### 24. Technical feasibility on Android

Of the 175 master rows naming JDownloader when written, 110 were T2 (desktop only), 44 T1, 19 T0, 2 T3; feasibility high 107, medium 51, low 16, blocked 1. Recount on the 18:27 rebuild: 174 rows — T2 111, T1 43, T0 19, T3 1; feasibility high 107, medium 51, low 16; status confirmed 166, likely 7, unverified 1 (S3). **Proposed change (Phase 4 owner):** under Research_Standards §23 the circumvention rows (A-0451–A-0455, A-0458, B-0709, B-0728, B-0730) should be classified "restricted or infeasible" in the master list, which today carries them with feasibility low / medium / high. The rule engine, staging area, filters, extraction and Folder Watch are app-layer logic and feasible (S1 §4). Plugin ecosystems delivered as code need a sandbox (team3 §4; consistent with ADR-012 QuickJS in an isolated process). The MyJDownloader cloud relay needs a server; our ADR-013 chose a local aria2-compatible RPC instead — consistent, no change proposed. The reconnect family is low feasibility and is listed under §23.

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution or task |
|---|---|---|---|---|
| C1 | Licence | Download page: "free, open-source" (S4) | team3: GPLv3 stated, partly closed source (Wikipedia) (S1) | Unresolved; Board B did not verify JD's licence. Task T-D2-01 |
| C2 | Folder Watch interval | Source: 10 s | KB article: 1 s | Disclosed by team3, unresolved (S2 conflict 14) |
| C3 | JD internals verified or not | team6: link-crawler rules, clipboard observer, Event Scripter, Packagizer, delete-after-extract, DLC "unverified" | team3: confirmed from source and KB | Board B sides with team3 (S2 conflict 5, recommendation 24) |
| C4 | Reconnect methods | team3: LiveHeader / UPnP / external tool "from prior knowledge" (likely) | Board B: names found in the mirror's reconnect plugin folder (names-only) | Names now evidenced (C), behaviour still unread |
| C6 | Tier 1 verification vs this dossier | Rows listed here as JD features | S10: 23 rows NOT FOUND for JD (A-0136, A-0194, A-0444, A-0457, B-0087, B-0128, B-0273, B-0315, B-0482, B-0496, B-0497, B-0499, B-0509, B-0510, B-0511, B-0547, B-0657, B-0718, C-0043, C-0192, C-0282, C-0468, X-0013); A-0458 PARTIAL | NOT FOUND rows carried as UNKNOWN (see Tier 1 section) |
| C5 | Java requirement | team3: Java 8+ / OpenJDK 11+ | Download page: only "Java 1.8" on one installer | Both recorded |

## Unknowns and investigation tasks

| Task | Question | How to close | Device test |
|---|---|---|---|
| T-D2-01 | Licence of the shipped build and which parts are closed | Read the licence file in the mirror and the official licence statement | None |
| T-D2-02 | Full Advanced Settings list | Read the remaining config interfaces in the mirror or screenshots of Advanced Settings | None |
| T-D2-03 | Current build identifier | About dialog of a live install | None (desktop) |
| T-D2-04 | NZB handling; reconnect plugins only as a competitor fact (reconnect is restricted or infeasible (access-control circumvention, Research_Standards §23)) | Read the named source files | None |
| T-D2-05 | MyJDownloader Android app features | Play listing of the official app | None (could be added to a future phone test if the sponsor wishes) |
| T-D2-06 | Credential storage and TLS defaults | Source reading of account storage and HTTP client settings | None |

No question here maps to DT-003 or DT-004.

## Tier 1 evidence verification (S10, read 2026-11-18 after the D-079 relabel)

`Tier1_Evidence_Verification.csv` holds 175 JD rows (168 sources read directly by the Verifier on 2026-11-18; 7 not read).

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 144 | C 118 (source mirror), A 31 (KB, API docs), D 17 (Wikipedia, third-party blog), E 2 (apps page) — classes across all 175 rows |
| PARTIAL | 1 | A-0458 paid captcha solvers (also restricted, see §5) |
| NOT FOUND | 23 | Listed in conflict C6; carried as **UNKNOWN** for JDownloader; absence from the sources read is not proof of absence |
| NOT CHECKED | 7 | A-0419, B-0318, B-0505, B-0691, B-0709, C-0189, C-0429 |

## Coverage statement

Checklist lines inspected: 1/18 (6), 15 PARTIAL, 2 NOT INVESTIGATED (15, 17) · Features by evidence class (175 rows, per-row from S10 after D-079): A 31 / B 0 / C 118 / D 17 / E 2 / F 7 · Tier 1 verification (S10): 144 CONFIRMED, 1 PARTIAL, 23 NOT FOUND (UNKNOWN for JD), 7 NOT CHECKED · Master list (18:27): 174 rows · Circumvention rows marked restricted or infeasible: 12 (9 whole rows, 3 in part) · Open questions: 6 (T-D2-01…06)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | — |
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-06 circumvention items; F-11 per-row class; F-03 Tier 1 section; line 14 → PARTIAL; F-13 SRC IDs |
| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |
| IR-05 (independent reviewer) | 2026-11-18 | F-03, F-10, F-11, F-13 closed; F-06 closed in substance | N-14: text still asked the Board to confirm rulings already given (D-082(2), D-084, D-085) |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | N-14 applied (log below) | Re-check by a reviewer other than VR-C2 |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: captcha OCR (A-0455), paid captcha solvers (A-0458), IP reconnect for per-IP limits (A-0451–A-0454, B-0728, B-0730) and debrid unlock (B-0709), plus the related parts of A-0443, B-0608, B-0662 and the Captcha / Reconnect / Accounts entries in the inventory, §6, §12, §19, §22 and §23, marked **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor facts only, not product features; per-row class and result for all 175 §5 rows taken from the Tier 1 CSV after D-079 (was "C/A" for 167 rows); evidence-class rule restated; line 14 → PARTIAL; Tier 1 section and conflict C6 added; master recount on the 18:27 rebuild (174); proposed SRC IDs listed; header status and review record updated. The exclusion register `07_FEASIBILITY/Circumvention_Exclusions.md` is written by another agent and was not edited. Still open: a Board ruling that these capabilities may never be product functionality (review F-06), and the master-list relabel (Phase 4 owner) | Review F-03, F-06, F-10, F-11, F-13; D-079; Research_Standards §23 |

## Correction log — D-090 correction round (VR-C2, 2026-11-18)

| # | Finding | Change made | Basis |
|---|---|---|---|
| 1 | IR-05 N-14 (F-06 wording) | §22 no longer asks the Board to confirm: it cites D-082(2) (circumvention never product functionality), D-084(1) (IP reconnect for per-IP limits moved to class (a), EXCLUDED; plain reconnect after network loss is ordinary) and D-085 (B-0608 / B-0662 class (b) only for the user's own network). The "Still open: a Board ruling …" item in the earlier correction log is closed by these rulings; the master-list relabel stays with the Phase 4 owner | Decision_Log D-082(2), D-084(1), D-085 |
| 2 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
| 3 | Not changed | Per-row classes, counts and conflicts (IR-05 re-check: closed) | — |
