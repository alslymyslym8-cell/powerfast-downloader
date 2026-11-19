# Application Dossier — Advanced Download Manager (ADM)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module) |
| Owner role | Audit teams (Deliverables Map row 3); this dossier: Team A, Phase 2 audit team (Teams A and B) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `/home/claude/research/team1_adm_android.md` rev 3 incl. §2A APK section (SRC-00047); `adm_apk_delta.csv` 553 rows (SRC-00015); `board_A_review.md` (SRC-00026); ADM rows of `/home/claude/out/baseline_master.csv` (479 T0 rows, SRC-00066); import `Feature_Traceability_import.csv` (evidence-class counts); DT-001, DT-004; Google Play listing re-read 2026-11-18 (SRC-00464). SRC IDs are those proposed in `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`. |
| Limits | Nothing was installed or run. The APK (14.0.38, sponsor-supplied, SRC-00009) was read statically as data; the newest release reported is 14.0.44 — **unconfirmed** (conflict C8): the Play page re-read on 2026-11-18 showed "Updated on Aug 22, 2026" and no version number; 14.0.44 was not read. "Confirmed" means read, never tested. `Tier1_Evidence_Verification.csv` (relabelled under D-079 on 2026-11-18) is summarised in its own section near the end. No security testing (Research_Standards §25). Payment infrastructure out of scope; prices are recorded as facts only. |

## ملخص بالعربية

(تصحيح 2026-11-18: الإصدار 14.0.44 غير مؤكَّد — صفحة المتجر المعاد قراءتها أظهرت «آخر تحديث 22 أغسطس 2026» دون رقم إصدار؛ القراءة الثابتة للـ APK من الفئة D بثقة متوسطة بقرار المجلس D-079، وصفحة المتجر من الفئة E؛ شاشة الشراء ليست ضمن طلب الاختبار DT-001 والدفع خارج النطاق، فصارت «لم يُبحث».)

هذا ملف التدقيق الكامل لتطبيق ADM (com.dv.adm)، وهو المرجع الأدنى للمشروع. المصدر الأساسي قراءة ثابتة لملف APK للإصدار 14.0.38 دون تشغيله، إضافة إلى تقرير الفريق الأول وملاحظات صفحات المتجر والمرايا. وُثّقت 553 عنصراً من الشاشات والإعدادات والقوائم والرسائل و479 ميزة في القائمة الأساسية (المستوى T0). المحرك: محرك HTTP مكتوب داخل التطبيق بلغة Java (بدون FFmpeg)، ومحرك تورنت jlibtorrent 1.2.19.0، ومتصفح مبني على Android WebView. يحتوي التطبيق على أكثر من اثنتي عشرة مكتبة إعلانات وتتبع، ويُصرّح في المتجر بمشاركة البيانات وعدم تشفيرها. أهم النقاط: لا يوجد FTP ولا مرايا ولا حقول ترويسات أو تسجيل دخول لكل تحميل، والحد 5 تحميلات متزامنة و16 جزءاً لكل ملف (مستنتج، غير مقاس). ما يزال مفتوحاً: نطاقات المنزلقات، نوع البروكسي، الفروق مع 14.0.44، والسلوك الفعلي في الخلفية — وهذه مرتبطة بطلبي الاختبار DT-001 وDT-004.

Application ID: AND-001 · Team: A (Phase 2 audit team A/B) · Lead Analyst: Team A agent (fast track) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: Phase 2 fast track (Wave 1) · Research date: 2026-11-18 · Dossier status: DRAFT

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED WITH CONDITIONS. 15 claims checked, 0 failed, 2 partial (13 confirmed). Sources, all read-only: the APK reading in `/home/claude/apk_out/` (manifest_info.json, AndroidManifest.xml, locales.json, strings_*.xml), the sponsor APK `/home/claude/apk_in/adm.apk` listed as a zip (never installed or run), `adm_apk_delta.csv`, `team1_adm_android.md`, `Tier1_Evidence_Verification.csv` and `Feature_Traceability_import.csv`. Labels: D-079 conforms (static APK reading D Medium, 'likely' D Low, Play listing E). D-090: the vendor changelogs mirrored on APKMirror / Aptoide (S3–S14, S26, S27, S37) are class A but no verbatim read is recorded; they should be class D Low until re-read verbatim (condition V-01). Partial: the Tier 1 and import counts are out of date because both files were rebuilt after this dossier (condition V-02).**

Evidence-class convention used here (Board ruling D-079, applied 2026-11-18): APK static reading = **D, confidence Medium** (D-079(1)); items the APK reader only inferred ("likely") = **D, confidence Low** — they cannot by themselves establish T0 or confirmed status (D-079(2)); vendor changelogs and release notes (also as mirrored on APKMirror / Aptoide) and help pages = **A**; store listing, official site marketing text and app descriptions = **E** (D-079(4)); readable third-party source code (integrator) = **C** (D-079(1)); third-party review or tutorial = **D/E**; "unverified" = **F**. In the tables below "D Medium" marks static APK reading. Row references: `A###` = team1 §2A rows, `ADM-####` = `adm_apk_delta.csv`, `#n` = team1 §2.x row n, `S#` = team1 source keys.

**Board ruling D-090 applied to the text labels (PM-1, 2026-11-19, for IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 7) and gate-record condition V-01):** vendor web pages read only through a summarising fetch — the Play listing, the advancedapp.kz pages and privacy policy, and the vendor changelogs mirrored on APKMirror / Aptoide (S3–S14, S26, S27, S37) — are **class D, confidence Low** until re-read verbatim. Every former class A cell in this dossier now reads "D Low". Verification results (CONFIRMED / NOT FOUND / NOT CHECKED, claims checked by the Verifier) are not changed. The current `Tier1_Evidence_Verification.csv` holds no class A row for ADM (D 460, E 16, C 1, F 2); class counts below marked "after D-079" are as of 2026-11-18.

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED (static: strings, layouts; placement and gestures not observed) | D Medium | SRC-00009; team1 §2A Main list A001–A023 |
| 2 | Every settings screen and submenu | INSPECTED (all 10 categories named and itemised; slider ranges unread) | D Medium | team1 §2A Settings > *; A491 |
| 3 | Advanced and expert settings | PARTIAL (connection profiles, torrent network options, hidden TORR_* keys without UI) | D Medium | team1 §2A; §4 items 1, 7 |
| 4 | Hidden, contextual, long-press actions | PARTIAL (context menu and action bar items read; which appear per state unknown) | D Medium | team1 §2A context menu |
| 5 | Task details and context menus | INSPECTED (Properties window 45 rows, context menu 19 rows) | D Medium | team1 §2A Properties, context menu |
| 6 | Queue management and scheduling | INSPECTED (global and per-download scheduler, queue moves) | D Medium, D Low | team1 §2A Scheduler, Editor; S5 |
| 7 | Browser integrations and extensions | INSPECTED (manifest link capture, share target, browser role; no extension exists in any source) | D Medium | A516–A521 |
| 8 | Protocols and file formats | INSPECTED (http, https, magnet, .torrent, HLS, DASH; no FTP) | D Medium, D Low | A518–A520; S3 |
| 9 | Import and export | PARTIAL (functions read; .db and .xml formats not read) | D Medium | A405–A410, A492 |
| 10 | Notifications and background behavior | PARTIAL (settings read; real background survival not tested — DT-004) | D Medium | team1 §2A Notifications, A525 |
| 11 | Error handling and recovery | INSPECTED (61 status and error strings, retry keys and defaults) | D Medium | A426–A486 |
| 12 | Advanced configuration | PARTIAL (defaults read; ranges and step tables computed in code) | D Medium | team1 §4 item 1 |
| 13 | Accessibility and customization | PARTIAL (theme, colours, 29 locales read; TalkBack behaviour unknown) | D Medium, E | A547; S42b |
| 14 | Developer APIs and integrations | INSPECTED (intent extras, exported receivers; contract confirmed by integrator code) | D Medium (manifest); C (third-party integrator source code, SRC-00482 — readable source code, D-079(1)) | A516, A517, A527; SRC-00482 |
| 15 | Release-note-only features | PARTIAL (changelogs 5.1.2–13.0.8 sampled; 9.x–14.x missing) | D Low | S3–S14, S26, S27, S37 |
| 16 | Documentation, source code or testing discoveries | PARTIAL (APK static reading done; no device test) | D Medium | SRC-00009 |
| 17 | Release history | PARTIAL (lineage known, many versions without notes; since 2023 notes say only "Fixed bugs") | D Low, D | team1 §1 lineage; S46 |
| 18 | Developer documentation | NOT INVESTIGATED in full: the vendor FAQ (advancedapp.kz/faq_en.htm) could not be read; no developer API documentation exists in any source found | — | team1 §0 remediation note; SRC-00082 |

## Screen and setting inventory

All rows below come from the static APK reading of 14.0.38 (D, SRC-00009) unless marked. "Read" = the items exist in resources; it does not prove they are visible on every device or version. Ranges of sliders and lists filled in code were not readable.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Main list | Launcher → ADM | Tabs Queue, Finished, Torrents, All; Add; Start all; Stop all; Clear all / failed / successful; To seed all; Search; Help; List; Filter; Settings; Browser; Exit; Select all; Invert; Interval; "service is started"; "list is empty" (23 rows) | Read | D Medium | A001–A023 |
| Download context menu / action bar | Long-press a download | Start, Stop, Restart, Delete (with file / with torrent / with torrent and files), Properties, Edit, Send, Open, Up, Down, To top, To bottom, Force recheck, Force announce, To seed, Options (19 rows) | Read; per-state visibility NOT INVESTIGATED | D Medium | team1 §2A context menu |
| Confirmation dialogs | Triggered by actions | Clear list?, Delete download?, Restart download?, Stop without resume support?, Stop and exit?, Disable scheduler and exit?, Stop or force?, Open or download again?, Apply sorting?, Close without saving?, Set default settings?, Clear browser cache / cookies / history?, Don't ask again (16 rows) | Read | D Medium | team1 §2A dialogs |
| Options drawer (left menu, quick settings) | Swipe from left / menu | Downloading: folder, simultaneous downloads, threads, speed, Smart download, Auto-resume, Torrent, Notifications; Options: Exit after finishing; Interface: Dark theme; Tools: Site manager, Batch loading, Export/Import txt; App; Show folders (20 rows) | Read | D Medium | team1 §2A Options drawer |
| Filter drawer (right menu) | Swipe from right | Category; Status (Stopped, Running, Failed, Successful, Seeding…); Time (Today, Yesterday, Week, Month, Year); Sorting (Order, Size, …) (7 rows) | Read | D Medium | team1 §2A Filter drawer |
| Editor (add / edit download) | "+" button, share, link tap, Edit | Link, Name, Start, Add, Close, Refresh, Paste, Add all, Start all, Change all, Files, Streams; Advanced: Path (default/saved/cataloged/remembered), Threads, Download speed, Upload speed, Category, Downloading flags, Scheduler, After finishing, Checksum (MD5/SHA-1/SHA-256, Check), User-Agent, Proxy, Remember settings / folder, Cataloging, rename/delete conflict options (34 rows) | Read | D Medium | team1 §2A Editor; layout stub_expa |
| Per-download scheduler dialog | Editor → Advanced → Scheduler | Start time, stop time, mobile internet, Wi-Fi, silent mode, turn off scheduler, close program, system alarm clock | Read | D Medium | #44; dialog_plan |
| Streams chooser | Editor → Streams (detected stream) | Chooser exists; list contents (quality, tracks) NOT INVESTIGATED | Partial | D Medium | A-rows s1003; #70 |
| Batch loading | Left menu → Tools → Batch loading | URL with `$` placeholder, From, To, Step, Generate (4 rows) | Read | D Medium | team1 §2A Batch loading |
| Folder picker | Any path field | Path, New folder, SD-card, Clear all, Give permission STORAGE (5 rows) | Read | D Medium | team1 §2A Folder picker |
| Properties window | Context menu → Properties | 45 rows: status, name, category, path, link, percent, sizes, downloaded/remaining/uploaded, share ratio, speeds, times, availability, peers/seeds/leechers, selected files, pieces, piece size, threads, speed limits, message, flags, scheduler, after finishing, checksum, resuming, creation/addition/start/finish time, hash sum, comment, created in app, User-Agent, proxy, trackers, Copy link | Read | D Medium | team1 §2A Properties |
| Site manager (per-site profile) | Left menu → Tools → Site manager | Site, Folder, Simultaneous downloads, Threads, Download speed, Simultaneous seeding, Upload speed, Downloading flags, User-Agent, Proxy (11 rows) | Read | D Medium | #97; layout activity_site |
| Settings (root) | Menu → Settings | Downloading, Torrent, Notifications, Automation, Cataloging, Scheduler, Top window, Interface, Browser, Data | Read | D Medium | A491 |
| Settings > Downloading | Settings | Folder for files (+ SD access), Create empty file, Auto-resume, Proxy (global + saved list, host:port), Use profiles per connection type, profile for mobile / Wi-Fi / combined, Simultaneous downloads, Threads, Speed, Minimum thread size (kbyte), Maximum number of errors (default 128), Pause after error (default 16 s), Multi-threading Classic/Smart, User-Agent + Custom, help texts on 4 GB / SD temp folder (21 rows) | Read; ranges NOT INVESTIGATED (DT-001) | D Medium | team1 §2A Downloading; #95, #163, #164 |
| Settings > Torrent | Settings | Download torrents, Sequential, Default trackers, Seeding, Simultaneous seeding (5), Upload speed, Share-ratio limit, Seeding-time limit, Individual settings, Cataloging, Folder, Auto-add torrents, Remove added torrents, Watch directory, Connections (210), per torrent (70), Upload slots (4), DHT, LSD, uTP, UPnP, NAT-PMP, Incoming connections, Anonymous mode, Encryption (prefer/require/disable; incoming/outgoing), Random port or range 37000–57010, hidden TORR_* keys (32 rows) | Read; hidden keys without UI | D Medium | team1 §2A Torrent; #80 |
| Settings > Notifications | Settings | Pop-up messages, Service icon (priority max…min, lock screen), Command buttons (8 slots, labels built in code), Show command names, Download statistics, Icons downloads, Clear after closing, Vibration (intercept/success/error/total finish, defaults 50/150/300/500 ms), Sounds (4 events, internal/external, stream alarm/music/notification/ring/system) (27 rows) | Read; button list contents NOT INVESTIGATED | D Medium | team1 §2A Notifications |
| Settings > Automation | Settings | Add downloads to top/bottom, After finishing (incl. turn off mobile internet / Wi-Fi), clipboard auto-interception, auto-request info, auto-open web pages, auto-add without Editor, auto-start after adding / after service start, autostart service after boot, auto-stop service when idle (minutes), start/stop on Wi-Fi on/off, Only via Wi-Fi, auto-stop when file too big for mobile, battery-low stop and resume, start/stop on charging, clear finished older than N days, Disable Editor from system, Keep screen on, First/Second tile action (27 rows) | Read; Android 10+ effect of Wi-Fi/clipboard items NOT INVESTIGATED | D Medium | team1 §2A Automation |
| Settings > Cataloging | Settings | Sort files into folders by category; folder name; extensions; folder; categories Others, Archives, Programs, Video, Music, Images, … (5 rows) | Read | D Medium | team1 §2A Cataloging |
| Settings > Scheduler | Settings | Download on schedule, Start/Stop time (default 00:01–07:59), mobile internet and Wi-Fi switching, silent mode, turn off scheduler, close program, use system alarm clock (10 rows) | Read | D Medium | team1 §2A Scheduler |
| Settings > Top window (overlay) | Settings | Show window over all windows, statistics, text/background/progress colours, transparency (70), width (350 px), line height (37), text size (9), alignment, offsets (13 rows) | Read | D Medium | team1 §2A Top window |
| Settings > Interface | Settings | Material You, theme light/dark, accent, ~10 colour slots, size and speed units, additional statistics, marks for non-resumable / missing files, Single list, Swap side menus, Hide left menu on tablets, Colored icons, Top bar at bottom, Bottom action bars, Buttons in menu, Palette presets (29 rows) | Read | D Medium | team1 §2A Interface |
| Settings > Browser | Settings | Visit history, JavaScript, Load images, Save open tabs, landscape video, bookmark folders on top, Dark web mode, Search system (Google, Bing, Yahoo, Baidu, Yandex), User-Agent + Custom, Pop-up tabs (Question / New tab / In background / Open), Block Ads, hosts auto-update (days), host sources, clear cookies/history/cache, launcher icon, Disable browser from system, menu layout options, address bar at bottom (26 rows) | Read | D Medium | team1 §2A Settings > Browser |
| Settings > Data | Settings | Export/Import list of downloads (.db), Export/Import settings (.xml), Reset settings, result messages (7 rows) | Read; formats NOT INVESTIGATED | D Medium | A405–A411 |
| ADM Browser | Left menu → Browser, launcher shortcut, share a page | Url, Back, Forward, Home, Refresh, Tabs, New tab, Bookmarks, History, To bookmarks, Media Sniffer, Desktop mode, Media/Video lists, blocked new tab, close tab options, Copy link, Send, Open, Save image, bookmark folders, ad-blocker update banner, import/export list, HTTP Authorization dialog, SSL certificate error dialog with "continue anyway?", WebView error (28 rows) | Read | D Medium | team1 §2A Browser |
| Media-sniffer picker | Browser → Media Sniffer | Exists (Media / Video lists); detection rules and contents NOT INVESTIGATED | Partial | D Medium | team1 §2A Browser; §4 item 5 |
| Import downloads from txt | Left menu → Tools → Import | Import list with stop, sorting, Delete doubles | Read | D Medium | A492 |
| About, help and purchase | Menu → About / Help / Disable Ads | About (version, author, icon, thanks), Send feedback, Rate, Privacy policy, Need help? (FAQ, Chat, Email), Telegram group, "App crash? Send me video!", Disable Ads, Buy (five options: monthly, annual, lifetime, cheap, expensive), store fallback messages ("Google blocked ADM. Get update from AppGallery."), ad consent prompts | Read; prices NOT INVESTIGATED | D Medium | A412–A425 |
| Home-screen widget + its configuration | Launcher widget picker | Resizable widget, up to 5 progress rows, scheduler indicator; config: dark theme, transparency, six statistics | Read | D Medium | A487–A490 |
| Quick Settings tiles (2) | System quick settings | Configurable action: Service, List, Editor +, Paste, Browser, Settings, Scheduler; long-press opens Settings | Read | D Medium | A524; #135 |
| App shortcuts (3) | Long-press launcher icon | Browser, Settings, Editor | Read | D Medium | A523 |
| Notifications (service and per-download) | Status bar | Service icon with progress and speed; per-download icons; command buttons | Read; runtime look NOT INVESTIGATED | D Medium, D Low | #141–#143 |
| Android TV layout | TV launcher | Leanback launcher, TV banner, TV bar and menu layouts | Read; behaviour NOT INVESTIGATED | D Medium | A522 |
| Legacy 13.0.x line screens | — | NOT INVESTIGATED (no APK of the 13.0.x line was read) | NOT INVESTIGATED | — | — |
| 14.0.44 screens (newest reported, version unconfirmed — C8) | — | NOT INVESTIGATED (only 14.0.38 read; differences unknown) | NOT INVESTIGATED | — | DT-001 |

## Sections

### 1. Application identity and developer

| Item | Finding | Class | Source |
|---|---|---|---|
| Name | Advanced Download Manager (ADM); in-app labels "ADM" and "ADM Browser" | D Low, D | S1; A424 |
| Package | `com.dv.adm` | D Low, D | S1 (SRC-00464); manifest |
| Developer / publisher | Play publisher "admtorrent"; "About the developer" lists an individual (re-read 2026-11-18). Earlier names "DimonVideo", "AdvancedApp". In-app credits: author Dmitrij Voronoj. Official site advancedapp.kz; feedback mail in APK admandtorrent@gmail.com | D Low, D | S1 re-read 2026-11-18; team1 §1; A413–A414 |
| Country | Address in Pavlodar, Kazakhstan (Play "About the developer", per team1) | D Low | team1 §1 [S1] |
| First release | January 2012 (tertiary page only) | E | S31 |
| Sibling build | DVGet (shared `com.dv.get` code prefix); maintenance status UNKNOWN | F | team1 §1 |

### 2. Supported platforms

Android phones and tablets; Android TV launcher entry exists in the manifest (A522); Samsung multi-window launcher category. Stores: Google Play, Huawei AppGallery, Amazon Appstore, plus APK mirrors (S15, S19). No iOS, desktop, web or browser-extension version in any source (team1 §1). ABIs in 14.0.38: arm64-v8a, armeabi-v7a, x86, x86_64 (A531).

### 3. Current version and research date

| Item | Value | Class | Source |
|---|---|---|---|
| Current release | **14.0.44 — UNCONFIRMED.** Reported by team1 §1 and mirrors (S46, S47) and by an earlier listing read ("Updated on Nov 9, 2026", What's new "Fixed bugs"). The Play page as re-read by IR-03 on 2026-11-18 showed "Updated on Aug 22, 2026" and **no version number** (conflict C8). DT-001 (About screen) settles it | E (store listing) / D (mirrors) | SRC-00464 (IR-03 WebFetch 2026-11-18); team1 §1; S46, S47 |
| Version audited | 14.0.38, versionCode 140038, minSdk 26, targetSdk 34 (APK read statically) | D | A493; SRC-00009 |
| Minimum Android of 14.0.44 | Android 10 on two mirrors; one mirror says 12.1+ for its 32-bit build | D / E | S46, S47 |
| Research date | 2026-11-18 | — | — |
| Play metrics (2026-11-18) | 100M+ installs; 4.4 stars; review count shown as 1.01M (header) and 957K (reviews section) | E (store listing, D-079(4)) | SRC-00464 re-read |

### 4. Official documentation and sources

| Source | Status | ID |
|---|---|---|
| Google Play listing (en, ru) | Read (team1; re-read 2026-11-18) | SRC-00464, SRC-00465 |
| Official site advancedapp.kz | Home page read; inner pages (FAQ, Russian page) failed | SRC-00081, SRC-00082 |
| Privacy policy advancedapp.kz/privacy_policy_en.htm | Read | SRC-00083 |
| Vendor changelogs mirrored on APKMirror / Aptoide | 5.1.2, 6.1.1, 6.2.4, 6.3.5, 7.5.2, 7.6, 7.7, 7.22o, 8.5, 10.0.8, 10.5.2c, 12.3, 14.0.32 read; 9.x–14.x mostly refused | S3–S14, S26, S27, S37 |
| Sponsor-supplied APK 14.0.38 | Read statically | SRC-00009 |
| Telegram group t.me/adm_torrent | Link only, not read | SRC-00525 |
| Developer API documentation | None published in any source found | — |

### 5. Complete feature inventory

The row-level inventory is held in three linked files; this dossier does not copy every row.

| Inventory | Rows | Where |
|---|---|---|
| APK screen-by-screen rows | 553 (`ADM-0001`…`ADM-0553`; 545 confirmed-from-APK, 8 likely) | `adm_apk_delta.csv`; team1 §2A |
| Team 1 feature rows from web sources and APK | 193 (§2.1–§2.19) | team1 §2 |
| Baseline T0 rows (the minimum) naming ADM | 479 (454 confirmed, 23 likely, 2 unverified) | `baseline_master.csv` |
| Evidence records in the import (after the D-079 relabel) | 484 records on 483 feature IDs: D 474 (451 Medium, 23 Low — the 23 were E "likely"), E 7, F 2, A 1. Counted on rows whose app_id **contains** AND-001 (records shared with other apps included); an exact app_id match gives 460 records (review F-18) | `IMPORT_PRE_PHASE1/04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv` |

**Feature counts by category — APK delta (553 rows)**

| Category | Rows | Category | Rows |
|---|---|---|---|
| Engine | 87 | Files/Storage | 25 |
| Torrent | 65 | Scheduling/Automation | 24 |
| Browser | 55 | Capture | 24 |
| Notifications/Widgets | 47 | Settings/Profiles/Backup | 21 |
| Security/Privacy | 40 | Network | 14 |
| Interface | 37 | Platform integration | 12 |
| Queue | 34 | Media | 5 |
| Appearance | 30 | Monetisation | 5 |
| Statistics/Logs | 28 | **Total** | **553** |

**Feature counts by category — baseline T0 rows (479)**

| Category | Rows | Category | Rows |
|---|---|---|---|
| C1 Main interface and download list | 98 | C4 File management and storage | 21 |
| A4 Torrent/P2P | 47 | C3 Appearance and personalisation | 20 |
| B2 Built-in browser | 47 | B6 Scheduling and automation | 18 |
| C2 Notifications, widgets, tiles, overlays, dialogs | 36 | C9 Monetisation and distribution | 16 |
| A1 Download engine | 33 | C8 Platform integration and accessibility | 14 |
| C7 Statistics, logs and diagnostics | 32 | A3 Network | 13 |
| B1 Link capture and adding downloads | 29 | A6 Queues and concurrency | 9 |
| C5 Settings and profiles | 22 | B5 Post-download processing | 9 |
| C6 Security and privacy | 7 | A2 Protocols and sources | 4 |
| B3 Media and stream download | 3 | A5 Cloud/hosters/remote/sync | 1 |

Android feasibility of the 479 rows (baseline column, recounted on the 18:27 rebuild): high 436, medium 37, blocked 4, low 2 (was 435 / 38 / 4 / 2).

**Key features (selection; full list in the files above)**

| Feature (row ID) | Description | Status | Class |
|---|---|---|---|
| Segmented download (#2) | Up to 16 parts per file (was 9 in 7.x); maximum inferred from code constant, not measured | Officially documented (16 on listing), not verified | D Low / D |
| Simultaneous downloads (#1) | Up to 5 (was 3); defaults 2 on Wi-Fi | Officially documented | D Low / D |
| Connection-type profiles (#95) | Separate sets for mobile, Wi-Fi or combined: downloads, threads, speed, min thread size, errors, pause, Classic/Smart algorithm, UA | Read from APK | D |
| Retry (#21) | Max errors 128, pause 16 s, auto-resume toggle | Read from APK | D |
| Link refresh (#24) | Editor Refresh, "link is outdated" status, remembers source page | Read from APK; flow not tested | D |
| Checksum (#18) | MD5, SHA-1, SHA-256 with Check | Read from APK | D |
| Per-download options (#46) | Path, threads, speeds, category, flags, scheduler, after finishing, checksum, UA, proxy | Read from APK | D |
| Site manager (#97) | Per-site folder, concurrency, threads, speeds, seeding, flags, UA, proxy | Read from APK | D |
| Built-in browser (#49–#65) | Tabs, bookmarks, history, desktop mode, 5 search engines, hosts ad blocker, UA presets, dark web mode, upload | Read from APK + vendor changelog | D / D Low |
| Media sniffer, HLS, DASH, TS→MP4 (#66–#69) | Detects streams in the built-in browser | Officially documented | D Low |
| Torrent (#74–#85) | jlibtorrent 1.2.19.0; DHT, LSD, uTP, UPnP, NAT-PMP, encryption, ratio/time limits, sequential, watch folder | Read from APK | D |
| Scheduler (#86, #44) | Global window with system alarm; per-download scheduler dialog | Read from APK | D |
| Automation (#93, Automation screen) | Wi-Fi, battery, charging, mobile-size guard, after-finish actions, auto-clear | Read from APK | D |
| Widget, 2 tiles, 3 shortcuts, overlay (#134–#136, #146) | Home-screen and system surfaces | Read from manifest | D |
| Intent API (#40, #186–#189, A516–A517) | `com.dv.get.ACTION_LIST_ADD`, `_PATH`, headers bundle, START_ALL/STOP_ALL | Read from manifest + integrator code | D |
| Backup (#174) | Downloads .db, settings .xml, reset; Android system backup on | Read from APK | D |

### 6. Advanced features

Connection-type profiles (#95); Classic vs Smart multi-threading (behaviour UNKNOWN, team1 §4 item 6); minimum thread size; per-site profiles (#97); per-download proxy and UA (#46); global proxy list (#163); torrent network controls incl. anonymous mode, encryption directions, port range (#80); watch directory; batch URL generator with `$` placeholder (Batch loading rows); checksum verification (#18); 937-extension link capture filter (A518); exported START_ALL/STOP_ALL intents and receivers for automation (A516, A527); top-window overlay with position and colour control.

### 7. Small features and settings

Create empty file (pre-allocation, #14); beautiful file name (#117); add to top or bottom of list; marks for non-resumable and missing files; Single list (merge Queue and Finished); swap side menus; colored icons; size/speed units (#132); speed graph and summary progress in left menu (#130–#131); four bundled sounds and per-event vibration lengths (A550); keep screen on; auto-stop service after idle minutes; CP1251 fallback for link lists (A552); built-in extension→MIME table (A551); "Don't ask again" on confirmations.

### 8. Hidden or less obvious capabilities

| Capability | Evidence | Class |
|---|---|---|
| Hidden torrent preference keys TORR_WIFI, TORR_CHARGING, TORR_MOVE*, TORR_BEFORE without visible strings | team1 §4 item 7 | D (meaning UNKNOWN) |
| Exported receivers ReceiverOpen/Start/Stop/Exit/Plan callable by any app without permission | A527 | D |
| Intent extras beyond the documented trio: "secure_uri", "secure_loads", "secure_threads", "hash", "Backup", `<line>` separator | A517 | D (inferred from code strings) |
| Store fallback to Huawei AppGallery ("Google blocked ADM") and remote data endpoint adm.dimonvideo.ru/data | A422, A425 | D |
| Ad-blocker hosts list auto-updated from adm.dimonvideo.ru | A549 | D (inferred) |
| Android TV support | A522 | D |
| Optional second launcher icon for ADM Browser; can act as a system browser | A521 | D |

### 9. Download engine technologies (engines embedded)

| Engine / component | Finding | Class | Source |
|---|---|---|---|
| HTTP/HTTPS downloader | ADM's own code (`com.dv.get.*`, Java/DEX); multi-part ranges, profiles, retry. No third-party download library identified in team1's reading | D | team1 §2A; A532 |
| HTTP client library | UNKNOWN which stack the downloader uses. Cronet is bundled as part of the Google Mobile Ads / Play services set (A533); whether the downloader uses it was NOT INVESTIGATED | F | A533 |
| Torrent | `libjlibtorrent-1.2.19.0.so` (FrostWire jlibtorrent wrapping libtorrent 1.2.19) for 4 ABIs | D | A531 |
| Browser | Android System WebView (WebView error string, blank-page fix, default UA "Android 14 SM-S911B WebView Chrome 121") | D, D Low | A403, A553, S5 |
| Media conversion | No FFmpeg library present; TS→MP4 "converting file" done in Java code (team1 inference) | D (absence read) / inference | A532, A483 |
| Ad blocker | Hosts-file blocker, bundled `alive_hosts.txt` | D | A549 |
| Foreground service | `com.dv.get.Back`, type dataSync | D | A525 |

### 10. Supported protocols and file types

| Item | Status | Class | Source |
|---|---|---|---|
| HTTP, HTTPS | Supported | D Low, D | S5; manifest |
| BitTorrent (.torrent, magnet) | Supported since 10.0.8 | D Low, D | S37; A519 |
| HLS (m3u8), MPEG-DASH | Via media sniffer | D Low | S3 |
| FTP | Absent: no intent filter, no string; "unsupported protocol" error exists | D (absence) | A520 |
| file:// and content:// | For .torrent files | D | A519 |
| Link-capture file extensions | 937 extensions registered (archives, APK variants, media, documents, ISO, torrents, m3u8, mpd…) | D | A518 |
| MIME map for naming | ~43 extensions | D | A551 |
| SFTP, metalink, ed2k, mirrors | Not found in strings | D (absence) | #25 |

### 11. Browser integrations

No browser extension exists in any source (team1 §1, #173). Integration is through Android: (a) "ADM Editor" handler for http/https links of 937 extensions, BROWSABLE (A518); (b) share target SEND / SEND_MULTIPLE any MIME (A516); (c) magnet and .torrent handlers (A519); (d) ADM Browser can be selected as a system browser and receives shared pages (A521); (e) clipboard interception, which Android 10+ restricts (#36). ADM is not the system download handler, so plain browser downloads are not captured unless the user shares or opens the link with ADM (#171, complaint 5). Third-party apps hand downloads to ADM by explicit intent (#189, SRC-00482).

### 12. Automation capabilities

Scheduler with start/stop window and system alarm clock (Settings > Scheduler); per-download scheduler; condition triggers: Wi-Fi on/off, charging on/off, battery low and restored, file too big for mobile data; auto-add, auto-start, auto-start after boot; auto-stop service when idle; clear finished after N days; after-finishing actions (send, delete, open, exit, turn off Wi-Fi / mobile data); two QS tiles; exported START_ALL / STOP_ALL intents (all D, team1 §2A Automation, A516). No Tasker plug-in found (NOT INVESTIGATED beyond manifest reading; no plug-in component listed in A516–A530).

### 13. User interface and customization

Material design with Material You switch; light/dark/pure black theme; accent and about ten colour slots with palette presets; bottom or top bars; FAB toggle; swap side menus; tablet option to hide the left menu; single list; units; widget with dark theme and transparency; overlay window with colours and position (team1 §2A Interface, Top window). Localisation: 29 resource locales; Arabic covers 563 of 566 UI strings (A547, #179). Accessibility: no explicit features documented; listed on a blind-users site (E, S42b). TalkBack behaviour NOT INVESTIGATED.

### 14. Performance characteristics

No measurement exists. Vendor claims: "smart algorithm for increased speed", "boost for 2G/3G/4G" (D Low, S3; behaviour unverified). Limits read: 5 simultaneous downloads, 16 parts (inferred maxima, team1 §4 item 1). Defaults: threads 4 mobile / 6 Wi-Fi / 5 combined; min thread size 256 / 1024 / 512 KB. One reviewer saw no speed gain from multithreading on some links (S40). Measured speed, resume after app kill and screen-off survival are open in **DT-004**. UNKNOWN until DT-004 returns.

### 15. Security and privacy (six essential considerations only, §24)

| Consideration | What ADM visibly does (read, not tested) | Class | Source |
|---|---|---|---|
| Secure credential storage | Browser HTTP Authorization dialog (username, password); storage location of saved credentials UNKNOWN. Android system backup includes databases and preferences (allowBackup=true), so any stored credentials would travel with backups | D | A401, A529 |
| Safe network connections | Cleartext traffic allowed (usesCleartextTraffic=true). Browser shows an SSL certificate error dialog with "Do you want to continue anyway?" — the user can bypass a certificate failure. Downloader TLS behaviour on bad certificates UNKNOWN | D | A493, A402 |
| Authentication compatibility | HTTP auth in browser; Cookie, Referer, Authorization, UA headers accepted from browser and intents; no per-download login fields in Editor | D | #47, #48, A517 |
| Basic data protection | 15 app permissions + 6 advertising permissions; legacy external storage; no MANAGE_EXTERNAL_STORAGE; exported receivers without permission. Play data-safety: data may be shared, not encrypted in transit, cannot be deleted | D, D Low | A494–A515, A527; SRC-00464 |
| File integrity verification | MD5 / SHA-1 / SHA-256 per download with mismatch message | D | #18, A476–A477 |
| Safe archive extraction | Not applicable: ADM has no archive extraction (#120) | D (absence, likely) | #120 |

Documentation statements: privacy policy names Google Play Services, AdMob, Facebook, AppBrain, Huawei, Appodeal; error logs may include IP, device name, OS version (S16, SRC-00083). No security testing done (§25).

### 16. Offline capabilities

Local utility, no account (E, S36). Downloads need a network by nature; the app, list, settings and browser bookmarks work without sign-in. Offline-page saving in the browser: not found in strings (D, absence). Ads and remote hosts updates need network.

### 17. Limitations (and user complaints)

| # | Limitation / complaint | Source | Class |
|---|---|---|---|
| 1 | Torrent regressions reported for 14.0.43 (no peers, stuck at zero) | S1 reviews | D/E |
| 2 | "Too many errors" and redirect failures mid-download | S1 | E |
| 3 | Lost queue lists; "operation not permitted" after reinstall (scoped storage) | S1 | E |
| 4 | SD-card confusion; manual folder grant needed | S2, S25 | E |
| 5 | Not the default download handler; Chrome downloads not captured; clipboard capture gone on Android 10+ | S22, S12, S2 | D Low (8.5 changelog) / E |
| 6 | No capture of embedded players in other browsers (most-upvoted request) | S1 | E |
| 7 | No YouTube by policy; explicit message in app | S3; A469 | D Low, D |
| 8 | Ads: permanent banner, interstitials, some adult ads reported | S2, S30, S17 | E |
| 9 | Pro / ad-removal not restored after phone change | S2 | E |
| 10 | Stagnant release notes ("Fixed bugs" only since 2023) | S1, SRC-00464 | D Low |
| 11 | Learning curve; confusing icon semantics | S33, S17, S24 | E |
| 12 | Background kills unless battery optimisation is disabled; app shows two warnings | S6; A485–A486 | D Low, D |
| 13 | Hosts blocking download managers | S34 | E |
| 14 | Caps: 5 simultaneous downloads, 16 parts | S3, S1 | D Low |
| 15 | Privacy: many ad SDKs; data-safety admits sharing and no deletion | S1, S16 | D Low |
| 16 | No FTP, no mirrors, no per-download header/cookie fields, no proxy type choice visible, no private mode, no file manager or player | team1 §2A absences | D (absence) |

### 18. Missing features

Read as absent in 14.0.38 strings or manifest (D, absence of evidence; not proof): FTP/SFTP; multi-source mirrors; per-download custom headers, cookies and login fields; proxy type and authentication UI (only host:port hint); custom DNS/DoH; IPv6 preference; connection timeout and buffer size settings; incognito/private browsing; offline page saving; PEX toggle, tracker editor, torrent creation, IP filter, torrent proxy; stream quality / audio / subtitle choice (not in strings); built-in file manager, player, archive extraction; app lock; cloud backup or sync; desktop or browser companion; REQUEST_INSTALL_PACKAGES (no APK install prompt). Sources: team1 #25, #28, #48, #65, #85, #120, #163, #164, #170, #173; A515.

### 19. Pricing and licensing

| Item | Finding | Class | Source |
|---|---|---|---|
| Licence | Proprietary, closed source (no source repository found) | D | team1 §1 |
| Price model | Free with ads; ad removal by purchase | D Low | S1, S15 |
| Purchase options in 14.0.38 | Five options with ids monthly, annual, lifetime, cheap, expensive; labels and prices filled at run time | D | A421 |
| Reported prices | About USD 1.99 (2023 review), about USD 4 (GuidingTech), Rs 130 (2019) | E | S1, S17, S32 |
| Play "In-app purchases" flag | Conflict: team1 rev 2 saw it; Board A and the 2026-11-18 re-read did not | D Low (conflict) | see Conflicts |
| SDKs found (ads, analytics, billing) | AdMob + UMP; AppLovin MAX (with ExoPlayer); Appodeal + BidMachine + Bidon + Explorestack; Pangle/ByteDance + APM Insight; Mintegral; Unity Ads; Vungle/Liftoff; Amazon APS; AppBrain; Huawei HMS + AGConnect + IAP 6.13.0.300; Sentry (Appodeal DSN); IAB OM SDK 1.4.12; Google Play Billing; mediated A4G, Notsy, GAM | D | A533–A546 |
| Third-party libraries with licences relevant to us | jlibtorrent (FrostWire wrapper; licence not re-read in this dossier — see TECHNOLOGY_REGISTRY), libtorrent 1.2.19 | D | A531 |

Payment systems are out of scope (§25); the above is recorded as fact only.

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Very large installed base (100M+) and the sponsor's minimum reference | Ads with 13+ ad/analytics SDKs; data-safety admits sharing |
| Dense per-download and per-site control (threads, speed, UA, proxy, scheduler, after-finish, checksum) | No FTP, no mirrors, no header/cookie/login fields per download |
| Connection-type profiles and condition automation (Wi-Fi, charging, battery, mobile-size guard) | Hard caps of 5 downloads and 16 parts |
| Built-in browser with media sniffer, hosts ad blocker and link refresh | Sniffer limited to the built-in browser; no quality picker evidence |
| Full torrent client with network controls | jlibtorrent 1.2 line (no evidence of BitTorrent v2) |
| Widget, 2 tiles, 3 shortcuts, overlay, Android TV | Release notes empty since 2023; regressions reported |
| Near-complete Arabic translation (563/566) | Background survival depends on user disabling battery optimisation |

### 21. Features worth adopting

All T0 rows are the minimum by definition (baseline tier T0). Of particular value: connection-type profiles; per-site profiles; per-download scheduler; link refresh from remembered source page; condition triggers (charging, battery, Wi-Fi, mobile-size guard); checksum with three algorithms; batch URL generator; widget + tiles + shortcuts; Android TV entry; complete error-message taxonomy (A426–A486) as a model for user-facing errors; Arabic coverage.

### 22. Features worth improving

Media capture only inside the built-in browser (#72) → wider capture; proxy without type/auth (#163) → typed proxies with auth (ADR-019); 5 / 16 caps; no per-download headers/cookies; certificate bypass dialog → safer default; background reliability (DT-004); export formats undocumented (.db, .xml) → documented formats; scheduling granularity complaint (S17); notification command buttons opaque.

### 23. Features not worth implementing

Ad SDK stack and in-app ad consent prompts (A423, A533–A546) — conflicts with privacy goals (ADR-014 no telemetry); scheduler Wi-Fi / mobile-data switching (blocked for normal apps on Android 10+, adm_apk_delta feasibility column, 24 rows); clipboard background auto-capture (restricted on Android 10+, 24 rows); store-blocking fallback messages specific to ADM's distribution (A422); CP1251-only fallback (replace with general charset detection). These are recorded, not removed from the baseline (§12).

### 24. Technical feasibility on Android

| Aspect | Finding | Source |
|---|---|---|
| Overall | 428 of 553 APK rows "feasible"; 47 need SYSTEM_ALERT_WINDOW grant; 25 need SAF / scoped-storage rules; 24 blocked or restricted (Wi-Fi / mobile-data switching on Android 10+); 24 restricted (clipboard auto-capture on Android 10+); 5 not required | `adm_apk_delta.csv` android_feasibility |
| Baseline view | high 436, medium 37, low 2, blocked 4 (479 T0 rows; 18:27 rebuild) | `baseline_master.csv` |
| Android constraints visible in ADM | minSdk 26 / targetSdk 34 in 14.0.38 (14.0.44 needs Android 10 per mirrors); foreground service type dataSync; SCHEDULE_EXACT_ALARM; POST_NOTIFICATIONS; legacy external storage flag; 4 GB file limit on FAT32 SD (help text); battery-saver warnings | A493–A515, A525; team1 §2A Downloading |
| Consistency with our architecture | Our targets minSdk 26 / targetSdk 36 (D-076). ADM's dataSync FGS type is time-limited on recent Android; our ADR-005 chooses an execution host per Android version. ADM's jlibtorrent 1.2 line is the line ADR-007 says to avoid (libtorrent 2.0+ required). ADM's WebView browser matches ADR-008. ADM's lack of FFmpeg matches ADR-011's Media3-first approach. No disagreement with Phases 8–10 found | ADR-005, ADR-007, ADR-008, ADR-011 |
| Distribution note | D-077 (no Google developer registration) does not affect ADM feasibility rows; ADM itself relies on Play + AppGallery | A422 |

## Conflicts between sources

| # | Conflict | Sources | Status |
|---|---|---|---|
| C1 | Play "In-app purchases" flag: team1 rev 2 says shown; Board A saw none; re-read 2026-11-18 shows "Contains ads" only. The APK contains Play Billing, Huawei IAP and a five-option purchase dialog | team1 #193; board_A §6.9; SRC-00464 re-read; A421 | OPEN — APK shows purchase exists; store flag unconfirmed. NOT INVESTIGATED further: DT-001 does not include the purchase screen, and payment is out of current scope (Research_Standards §25) |
| C2 | Per-download scheduling: reviewer says only whole-app scheduling; APK 14.0.38 has a per-download Scheduler dialog | S17 vs #44 | Resolved in favour of the APK for 14.0.38; 14.0.44 unchecked (DT-001) |
| C3 | Official site still says 3 files / 9 parts; listing and APK say 5 / 16 | S15 vs S3, S1 | Site outdated; APK constants 5 and 16 inferred |
| C4 | SD-card support "Android 5/6/7" vs four sources saying 5 and 6 | S25 vs board_A §2.1 #26 | Corrected to 5–6 (team1 #115) |
| C5 | Language count: Uptodown 24 vs APK 29 resource locales (some may be SDK-only) | board_A §4 #8 vs A547 | APK count used; app-translation status verified only for ar, ru |
| C6 | Review count: 1.01M header vs 957K section on the same page | SRC-00464 re-read | Recorded both |
| C7 | Release dates on mirrors out of order (Uptodown, Softpedia) | S46, S45 | Mirror dates unreliable |
| C8 | Current version: 14.0.44 with Play "Updated on Nov 9, 2026" (team1, earlier listing read) vs the Play page served on 2026-11-18 to IR-03: "Updated on Aug 22, 2026", no version shown (all other listing facts reproduced) | team1 §1; S46, S47; SRC-00464 (IR-03 WebFetch) | OPEN — 14.0.44 recorded as **unconfirmed**; DT-001 step 4 (About screen) settles it |

## Unknowns and investigation tasks

No new device-test requests are raised; open items link to existing requests.

| # | Unknown | Linked request |
|---|---|---|
| U1 | Slider ranges and step tables (speed, upload, simultaneous downloads, threads, battery level, large-file size, idle minutes, ratio, seeding time) | DT-001 |
| U2 | Proxy type (HTTP/SOCKS) and authentication | DT-001 |
| U3 | User-Agent preset labels per list | DT-001 |
| U4 | Notification command-button list (8 slots) and "Buttons in menu" list | DT-001 |
| U5 | Media-sniffer picker contents; whether quality variants appear in Streams | DT-001 (media-sniffer picker screen) |
| U6 | Differences between 14.0.38 and 14.0.44 (Android 10 minimum, settings added or removed) | DT-001 |
| U7 | Long-press menus of a finished download and of a torrent as shown at run time | DT-001 |
| U8 | Purchase options shown and store flag (C1) | NOT INVESTIGATED — DT-001 does not include the purchase / Disable Ads screen, and payment is out of current scope (§25); no request raised |
| U9 | Real speed, resume after swipe-away, screen-off survival | DT-004 |
| U10 | Smart vs Classic algorithm behaviour; hidden TORR_* keys | DT-001 partly (visible effects only); behaviour otherwise UNKNOWN — needs decompilation, not requested |
| U11 | Export formats (.db schema, .xml keys) | NOT INVESTIGATED; no request (would need sample files from DT-001 device) |
| U12 | Changelog 9.x–14.x; 4PDA threads; vendor FAQ | NOT INVESTIGATED (sites blocked to automated reading); human reading needed |

## Tier 1 evidence verification (updated 2026-11-18 from the current file, after the D-079 relabel)

`04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` now separates CONFIRMED from LIKELY and records a verification basis per row. Its ADM rows:

| Measure | ADM rows (479) |
|---|---|
| Verification result | CONFIRMED 461; LIKELY 7; NOT FOUND 9; NOT CHECKED 2 (user reviews; 4PDA) |
| Verification basis | Cross-reference through the merge map 340; APK delta row cited directly 100; source read directly by the Verifier 37; no source read 2 ("Cross-reference" = APK not re-read) |
| Evidence class (after D-079) | D (static APK reading) 440 (433 Medium, 7 Low); E 19 (store listing, developer website, app description — were A); A 13; D 4; C 1 (integrator source code); F 2 |
| Confidence (after D-079) | Medium 454; High 11; Low 14 |
| Merge review 2 effect | `adm_merge_review2.csv` (18:33) re-checked 78 ADM match rows: 77 keep MATCH with corrected ids (stale, wrong or too-broad ids dropped), 1 NEW becomes MATCH. The review was applied to `adm_merge_map.csv` at 18:40 (lead correction): the map now has 488 MATCH, 55 NEW, 10 NOISE (ADM-0305 and ADM-0465 became NEW; ADM-0299 became MATCH to A-0232 and B-0592); master rebuilt, still 2,738 rows. 17 Tier 1 rows lost an ADM link and are flagged in the CSV's correction column for re-check: A-0136, A-0225, A-0392, A-0395, B-0579, B-0625, C-0018, C-0024, C-0062, C-0132, C-0142, C-0206, C-0367, C-0434, C-0459, C-0499, C-0505 |

NOT FOUND rows (absence of documentation, not proof of absence): A-0012 merge of parts at end (pre-allocation suggests in-place writing); A-0275 browser login/cookie hand-over (code strings only); C-0112 per-part progress bar; C-0368 no-account statement; C-0407 statistics screen (none exists; statistics shown in notification, overlay, widget, rows); C-0467 accessibility statement; C-0478 interstitial format; C-0481 Play "In-app purchases" flag (matches conflict C1 above); C-0485 Pro version on site. All nine are carried as **UNKNOWN** for ADM. Follow-up (corrected 2026-11-18, review F-12): A-0012, C-0112 and C-0407 may be visible in the DT-001 settings and Properties screenshots; A-0275 needs runtime observation and is not requested; C-0467 (accessibility statement) and C-0485 (Pro version on the site) are document questions that no phone screenshot can settle — NOT INVESTIGATED; C-0368 and C-0478 have no request; C-0481 (store purchase flag) is NOT INVESTIGATED — payment is out of current scope and DT-001 does not include the purchase screen.

## Coverage statement

Checklist lines inspected: 8 INSPECTED, 9 PARTIAL, 1 NOT INVESTIGATED (line 18) of 18 · Features by evidence class (import evidence records for AND-001 after D-079, app_id contains AND-001): A 1 / B 0 / C 0 / D 474 (451 Medium, 23 Low) / E 7 / F 2 (total 484) · APK rows: 553 (545 confirmed-from-APK → D Medium, 8 likely → D Low) · Tier 1 verification: 461 CONFIRMED, 7 LIKELY, 9 NOT FOUND (UNKNOWN), 2 NOT CHECKED of 479 · Current version 14.0.44 unconfirmed · Open questions: 12 (U1–U12; U8 NOT INVESTIGATED), 8 conflicts (3 open). Coverage is of discovered features in one older build (14.0.38); it is not a claim of 100% of ADM's features.

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-01 evidence class; F-09 version not reproduced; F-12 DT-001 links (U8, C1, Tier 1 rows); F-18 import count method |
| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED WITH CONDITIONS. 15 claims checked, 0 failed, 2 partial. **Confirmed:** (1) `com.dv.adm` 14.0.38, versionCode 140038, minSdk 26, targetSdk 34; (2) 15 app permissions plus 6 advertising permissions (22 entries counting the dynamic-receiver permission); (3) 29 resource locales; (4) Arabic 563 / 566 and Russian 566 / 566 of the `s###` UI strings; (5) `usesCleartextTraffic`, `allowBackup` and `requestLegacyExternalStorage` are all true; (6) `com.dv.get.Back` foreground service type 0x1 (dataSync); (7) ReceiverOpen / Start / Stop / Exit / Plan are exported with no permission; (8) two tile services (CustomTile, CustomTileTwo) and a LEANBACK_LAUNCHER entry; (9) 937 distinct extensions in the `AEditorBrow` path patterns; (10) `libjlibtorrent-1.2.19.0.so` for arm64-v8a, armeabi-v7a, x86 and x86_64, and `res/raw/alive_hosts.txt`; (11) delta 553 rows, 545 confirmed and 8 likely, all 17 category counts; (12) feasibility split 428 / 47 / 25 / 24 / 24 / 5; (13) Tier 1 verification basis 340 / 100 / 37 / 2. **Partial:** (14) Tier 1 results, classes and confidence: the CSV was rewritten at 19:52, after this dossier, and now reads CONFIRMED 451, LIKELY 9, PARTIAL 8, NOT FOUND 9, NOT CHECKED 2; D (static) 441 (434 Medium, 7 Low), E 16, A 13, D 6, F 2, C 1; Medium 452, High 11, Low 16; (15) import counts: the 20:55 sync pass now gives 493 records (app_id contains) / 464 (exact). Neither file change alters a finding | V-01 (Low): reclass the mirrored vendor changelogs D Low under D-090, or re-read them verbatim. V-02 (Low): refresh the Tier 1 section and the coverage counts to the current files (owner: Team A); spot-check in the final independent review |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence-class convention replaced by D-079 (static APK D Medium, likely D Low, store listing / marketing E, integrator code C); 47 checklist / inventory rows relabelled; current version 14.0.44 recorded as **unconfirmed** (§3, Limits, conflict C8); DT-001 pointers for the purchase screen removed (U8, C1 → NOT INVESTIGATED, payment out of scope) and the Tier 1 NOT FOUND follow-ups re-assigned; Tier 1 section updated to the current file (CONFIRMED / LIKELY split, verification basis, classes after relabel, merge review 2 flags); import count method stated (contains vs exact); feasibility recounted on the 18:27 rebuild; header, Arabic note and review record updated | Review F-01, F-09, F-12, F-18; D-079; `adm_merge_review2.csv` |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Class A labels resting on vendor pages read only through summaries (Play listing, advancedapp.kz, mirrored changelogs S3–S14, S26, S27, S37) relabelled to class D, confidence Low per D-090: 26 table cells and 1 prose label; D-090 note added under the evidence-class convention. Verification results not changed | Audit depth checklist; §1, §5, §9, §10, §14, §15, §17, §19 tables; §14 prose; convention paragraph |
