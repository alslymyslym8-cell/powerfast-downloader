# Application Dossier — uGet (historical reference)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, open-source product, audited as a historical reference (D-081(1): abandoned products after the active ones) |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams"); verifier Team K (Team Registry) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `team3_desktop.md` §1.11, §2, §3 (row "uGet"), §5 item 13; `board_B_review.md` (uGet licence "not checkable"); `team8_user_needs.md` row 13; `team4_android.md` (uGet for Android, AND-019); `baseline_master.csv` (19:27, 41 rows matching "uGet", one of them only through "uGet for Android"); `Feature_Traceability_import.csv` (40 DSK-007 rows); `Wave1_Discovery_Records.csv` W1-0014; repository data fetched 2026-11-18 (S4–S9) |
| Limits | uGet was not built, installed or run. The canonical source is on SourceForge (`urlget/uget2`), whose pages are blocked to automated reading (robots); Debian's source browser is blocked by a JavaScript challenge. The source was read from the GitHub import `github.com/urlget/uget2` ("Imported from SourceForge", last push 2021-07-17), which may lag SourceForge. Only two source files were read in full (settings structure and menubar); dialogs, the node view and the curl / aria2 / media plug-ins are known by file name only. No release notes or changelog were read. EV IDs not assigned; local labels S1–S9 |

**ملخص عربي.** ملف تدقيق كامل لبرنامج uGet كمرجع تاريخي، مدير تحميل مفتوح المصدر بواجهة GTK لسطح المكتب. المستودع الرسمي على GitHub يقول الآن: «uGet ليس قيد التطوير النشط حالياً». قرأنا من نسخة الشيفرة المستوردة من SourceForge بنية الإعدادات كاملة وقوائم البرنامج كاملة. أهم ما وجدناه: (1) جدول تشغيل أسبوعي بشبكة 7 أيام × 24 ساعة، لكل ساعة حالة: متوقف، سرعة محدودة، عادي — مع حدّي سرعة منفصلين (عادي ومجدول). هذا يختلف عمّا سجّله فريق 3 («بدء في تاريخ ووقت محددين»). (2) محركات تحميل كإضافات (curl وaria2 وmedia لليوتيوب وMEGA) مع «ترتيب المطابقة» بينها، وإمكانية الاتصال بخادم aria2 بعيد برابط ورمز. (3) وضع «عدم الاتصال» (Offline)، وحفظ فئة كاملة في ملف وفتحها لاحقاً، واستيراد روابط من ملف HTML، وتصدير إلى ملف نصي، وإجراءات بعد الانتهاء (إسبات، تعليق، إيقاف، إعادة تشغيل، أمر مخصص، وأمر عند الخطأ). (4) الترخيص LGPL-2.1 حسب كشف GitHub لملف COPYING. أكدنا 21 من 41 صفاً في القائمة الرئيسية، ونقترح 4 صفوف جديدة.

Application ID: DSK-007 · Team: B · Lead Analyst: B-T1 (overnight fast-track agent, audit team B Phase 2) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: 2B (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED. 17 claims checked, 0 failed (all confirmed). Read verbatim from new read-only clones, never built or run: `/home/claude/clones/vrd1_uget2/repo` (github.com/urlget/uget2, HEAD 6ee0ed2, 2020-02-27, the same commit IR-05 used) and `/home/claude/clones/vrd1_uget/repo` (github.com/ugetdm/uget, HEAD 0529b91, 2024-10-04); also `Feature_Traceability_import.csv`. Labels: D-079 and D-090 conform (class C files read raw; GitHub licence detection class D). N-17 / R-06 applied by VR-D1: `COPYING` is read and confirmed as GNU LGPL 2.1, C2 is closed and T-D7-01 part 1 is closed (see Correction log).**

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| C source files read in `github.com/urlget/uget2` | C (D-079(1)); read, not run; mirror of SourceForge, may lag |
| A file's existence in the source tree (name only) | C for existence only; contents NOT INVESTIGATED |
| GitHub API repository metadata (licence detection, push dates) and the official README | A for the README; D for GitHub's automatic licence detection |
| `COPYING` of the SourceForge import, read verbatim in a read-only clone (S10; added 2026-11-19, IR-05 N-17 / IR-06 R-06) | C (licence text read; nothing built or run) |
| team3 rows not re-read today | D, the import's provisional class (38 D, 2 E) |

## Sources

| Label | Source | Version covered | Access date |
|---|---|---|---|
| S1 | `/home/claude/research/team3_desktop.md` §1.11, §3, §5 item 13 (team3 sources U-GH = ghacks.net article, U-FH = Flathub listing) | 2.2.3 per Flathub | 2026-11-18 |
| S2 | `/home/claude/research/board_B_review.md` (licence table: uGet "Not verified") | — | 2026-11-18 |
| S3 | `/home/claude/out/baseline_master.csv` (41 rows); `Feature_Traceability_import.csv` (40 rows) | — | 2026-11-18 |
| S4 | https://api.github.com/orgs/ugetdm/repos — repositories `uget`, `uget-integrator`, `uget-extension`, `uget-windows-installer`, `documentation` with licences and push dates | — | 2026-11-18 |
| S5 | https://raw.githubusercontent.com/ugetdm/uget/master/README.md — "uGet is currently not under active development." | — | 2026-11-18 |
| S6 | https://api.github.com/search/repositories?q=uget2+in:name — `urlget/uget2` "Imported from SourceForge", LGPL-2.1 (GitHub detection), pushed 2021-07-17 | — | 2026-11-18 |
| S7 | https://api.github.com/repos/urlget/uget2/git/trees/master?recursive=1 (not truncated) | master | 2026-11-18 |
| S8 | `ui-gtk/UgtkSetting.h` (raw) — settings structure | master | 2026-11-18 |
| S9 | `ui-gtk/UgtkMenubar-ui.c` (raw) — all menus | master | 2026-11-18 |
| S10 | `COPYING` in a read-only clone of `github.com/urlget/uget2` (`/home/claude/clones/vrd1_uget2/repo`, commit 6ee0ed2, 2020-02-27; the commit IR-05 read): l.1–2 "GNU LESSER GENERAL PUBLIC LICENSE / Version 2.1, February 1999" | 6ee0ed2 | 2026-11-19 (VR-D1) |

Proposed SRC IDs (import source registry): U-FH SRC-00257; U-GH SRC-00590; S4–S9 not registered. Failed sources (recorded for the next pass): SourceForge `urlget/uget2` tree (robots), sources.debian.org (JavaScript challenge).

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: window parts (toolbar, statusbar, category tree, summary, banner), all menus, 14 download columns and 5 summary items read; status views and node tree contents not read | C | S8, S9 |
| 2 | Every settings screen and submenu | PARTIAL: every field of the settings structure read; the Settings dialog pages (`UgtkSettingDialog.c`, `UgtkSettingForm.c`, `UgtkScheduleForm.c`, `UgtkCategoryForm.c`) not read | C | S7, S8 |
| 3 | Advanced and expert settings | PARTIAL: plug-in matching order, aria2 plug-in (URI, token, path, arguments, launch, shutdown, limits), media plug-in (match mode, quality, type), auto-save interval, completion commands; defaults not read | C | S8 |
| 4 | Hidden, contextual, long-press actions | PARTIAL: Edit-menu toggles (clipboard quiet, command-line quiet, skip existing URI, apply recent settings); right-click and tray menus not read | C | S9 |
| 5 | Task details and context menus | PARTIAL: Download menu (delete entry, delete entry and file, open, open containing folder, force start, runnable, pause, move to, move up / down / top / bottom, priority, properties); download / properties dialog (`UgtkNodeDialog.c`) not read | C | S9 |
| 6 | Queue management and scheduling | PARTIAL: weekly 7 × 24 schedule grid with states off / limited speed / normal (upload-only reserved), separate normal and scheduled bandwidth limits, priority, force start, move commands, completion auto-actions; per-category limits not read | C | S8, S9 |
| 7 | Browser integrations and extensions | PARTIAL: `uget-integrator` (native-messaging host, GPL-3.0, last push 2019-01-12) and `uget-extension` (Chrome, Chromium, Vivaldi, Opera, Firefox; GPL-3.0; last push 2021-07-16) seen as repository metadata; code not read | A, D | S4 |
| 8 | Protocols and file formats | PARTIAL: engines as plug-ins — curl, aria2, media (YouTube file), MEGA, empty; "New Torrent" and "New Metalink" entries; curl's protocol set not enumerated | C | S7, S9 |
| 9 | Import and export | INSPECTED: clipboard batch, URL sequence batch, text-file import, HTML-file import, export to text, open category, save category as, save all settings | C | S9 |
| 10 | Notifications and background behavior | PARTIAL: start notification, sound notification, tray icon, start in tray, close to tray, app indicator, start in offline mode, exit / delete confirmation (flags only) | C | S8 |
| 11 | Error handling and recovery | PARTIAL: retry column, command on error, skip existing URI; retry and timeout settings not read | C | S8, S9 |
| 12 | Advanced configuration | PARTIAL: settings structure read; no defaults (`ugtk_setting_init` not read) | C | S8 |
| 13 | Accessibility and customization | PARTIAL: large icons, column and summary visibility, column widths, sort; languages per team3; screen-reader support not looked at | C, D | S1, S8, S9 |
| 14 | Developer APIs and integrations | PARTIAL: command line `--quiet` and `--category-index`; remote aria2 client (URI + token); no API documentation read | C | S8 |
| 15 | Release-note-only features | NOT INVESTIGATED — no release notes reachable: SourceForge blocked, GitHub repositories have no releases section read, `po/ChangeLog` is translation-only | — | S7 |
| 16 | Documentation, source code or testing discoveries | INSPECTED: discoveries in §8 (hour-grid scheduler, offline mode, category files, MEGA and RSS modules, plug-in order values) | C | S7–S9 |
| 17 | Release history | NOT INVESTIGATED — same blockage as line 15; registry and team3 give 2.2.3 as the latest stable (S1, W1-0014) | — | S1 |
| 18 | Developer documentation | NOT INVESTIGATED — `ugetdm/documentation` repository exists (last push 2018-01-28) but was not read | — | S4 |

## Screen and setting inventory

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Main window | App start | Toolbar, statusbar, category tree, summary pane, banner (each can be hidden); paned layout | PARTIAL | C | S8, S9 |
| File menu | Menubar | New Download; New Category; New Torrent; New Metalink; Batch Downloads (Clipboard batch, URL Sequence batch, Text file import (.txt), HTML file import (.html), Export to Text file (.txt)); Open category; Save category as; Save all settings; Offline Mode; Quit | INSPECTED | C | S9 |
| Edit menu | Menubar | Clipboard Monitor; Clipboard works quietly; Command-line works quietly; Skip existing URI; Apply recent download settings; Completion Auto-Actions (Disable, Hibernate, Suspend, Shutdown, Reboot, Custom, Remember setting, Help); Settings | INSPECTED | C | S9 |
| View menu | Menubar | Toolbar; Statusbar; Category; Summary; Summary Items (Name, Folder, Category, URL, Message); Download Columns (Complete, Size, Percent, Elapsed, Left, Speed, Up Speed, Uploaded, Ratio, Retry, Category, URL, Added On, Completed On) | INSPECTED | C | S9 |
| Category menu | Menubar | New Category; Delete Category; Properties; Move Up; Move Down | INSPECTED | C | S9 |
| Download menu | Menubar | New; Delete Entry; Delete Entry and File; Open; Open Containing folder; Force Start; Runnable; Pause; Move To (categories); Move Up / Down / Top / Bottom; Priority High / Normal / Low; Properties | INSPECTED | C | S9 |
| Help menu | Menubar | Get Help Online; Documentation; Support Forum; Submit Feedback; Report a Bug; Keyboard Shortcuts; Check for Updates; About | INSPECTED | C | S9 |
| Settings dialog | Edit > Settings | Fields known from the structure: UI flags, clipboard (pattern, monitor, quiet, website, default category), bandwidth (normal and scheduled up / down KiB/s), scheduler (enable, 7 × 24 grid), command line, plug-in order, aria2, media, completion, auto-save; page layout not read | PARTIAL | C | S8 |
| Schedule form | Settings | Week grid, states Turn off / Limited speed / Normal (Upload only reserved) | PARTIAL (form file not read) | C | S7, S8 |
| Category form | New / Properties of a category | Not read (team3: own folder, max active downloads, max up / down speed, S1) | NOT INVESTIGATED (exists) | C, D | S1, S7 |
| New download / properties dialog | File > New Download; Download > Properties | Not read (team3: URL, mirrors, file name, folder, referrer, login, proxy, S1) | NOT INVESTIGATED (exists) | C, D | S1, S7 |
| Batch dialog | File > Batch Downloads | Not read (`UgtkBatchDialog.c`) | NOT INVESTIGATED (exists) | C | S7 |
| Tray menu | Tray icon | Not read (team3: new download, clipboard batch, torrent, S1) | NOT INVESTIGATED (exists) | C, D | S1, S7 |
| Confirm dialog; About dialog; Banner | — | Exist; not read | NOT INVESTIGATED | C | S7 |

## Sections

### 1. Application identity and developer
uGet, organisation `ugetdm` on GitHub; canonical source on SourceForge project `urlget` (`uget2`) (S4, S6). README: "uGet is currently not under active development." (S5, A).

### 2. Supported platforms
Linux (GTK 3), Windows (installer repository, last push 2020-06-08), BSD and Android per team3 / Flathub (S1, S4). A separate macOS bundling project exists by a third party (S6). Android: "uGet for Android" is a separate registry record (AND-019), marked discontinued.

### 3. Current version and research date
2.2.3 latest stable per Flathub (S1; W1-0014); not re-read. GitHub import last updated 2021-07-17; `ugetdm/uget` README last pushed 2024-10-04 (S4, S6). Research date 2026-11-18.

### 4. Official documentation and sources
ugetdm.com (features page blocked by robots, team3 §5); `ugetdm/documentation` (not read); Help menu links to online help, documentation and forum (S9).

### 5. Complete feature inventory
41 master rows match "uGet": T1 14, T2 14, T0 13; 39 confirmed, 2 likely; import class D 38, E 2 (40 rows; A-0461 cites "uGet for Android", a different record) (S3).

| Feature ID | Feature | Tier | Today's result | Class |
|---|---|---|---|---|
| A-0112 | Global speed limit | T0 | Confirmed (normal up / down KiB/s) | C |
| A-0043 | External engine aria2c | T1 | Confirmed (aria2 plug-in with path, arguments, launch, shutdown) | C |
| X-0012 | Engine plug-in matching order | T2 | Confirmed (curl, aria2, curl+aria2, aria2+curl) | C |
| A-0461 | aria2 remote client | T1 | Confirmed for desktop uGet (aria2 URI + token); the row cites "uGet for Android" (AND-019), not checked | C |
| A-0493 | Command-line switches | T2 | Confirmed (`--quiet`, `--category-index`) | C |
| B-0029 / B-0035 / B-0026 | Clipboard monitor; filtered by extension pattern | T0 / T2 / T1 | Confirmed (monitor, pattern) | C |
| B-0067 / C-0186 | Quiet / silent add | T0 / T2 | Confirmed ("Clipboard works quietly", "Command-line works quietly") | C |
| B-0110 | Batch pattern | T0 | Confirmed as "URL Sequence batch"; placeholder syntax not read | C |
| B-0032 | Multi-link clipboard import | T1 | Confirmed (Clipboard batch) | C |
| B-0039 | Browser extension | T2 | Confirmed (repository) | A, D |
| B-0277 / B-0300 | YouTube downloading; quality / type presets | T1 | Confirmed as code present (`UgetMedia-youtube.c`; media quality and type settings); whether it still works is UNKNOWN | C |
| B-0590 | Scheduler | T0 | Confirmed, but as a weekly hour grid, not a date / time start (C1) | C |
| B-0640 | Automatic actions after completion | T0 | Confirmed (hibernate, suspend, shutdown, reboot, custom command) | C |
| C-0017 / C-0080 / C-0180 / C-0469 | Columns; summary pane; tray; keyboard shortcuts | T2 | Confirmed | C |
| A-0001, A-0102, A-0159, A-0163, A-0246, A-0273, A-0284, A-0494, A-0526, A-0533, B-0069, B-0083, B-0082, B-0084, B-0595, C-0005, C-0104, C-0007, C-0268, C-0406 | Multi-connection; mirrors; FTP; FTP login; per-download proxy; referer; credentials; headless CLI; category queues and limits; per-download folder; mirrors field; one-time schedule; status counts; login fields; Recycled view; history | — | **NOT CONFIRMED** — they live in dialogs, the node tree or plug-ins that were not read; B-0595 "one-time" conflicts with the weekly grid | D (import) |

Totals: 21 confirmed, 20 not confirmed.

### 6. Advanced features
Pluggable engines with a matching order (S8); remote or locally launched aria2 with token (S8); weekly 7 × 24 schedule with per-hour speed state (S8); MEGA plug-in (file present, S7); Metalink and torrent creation of tasks (S9).

### 7. Small features and settings
Apply recent download settings; skip existing URI; auto-save interval; folder history; start in tray; close to tray; large icons; remember completion action (S8, S9).

### 8. Hidden or less obvious capabilities
Offline mode, including "start in offline mode" (S8, S9). Save a category with its downloads to a file and reopen it (S9). Completion "on error" command separate from the completion command (S8). `UgetRss.c` and the banner (likely a project news feed; not read) (S7). Upload-only schedule state reserved but not implemented (S8).

### 9. Download engine technologies
libcurl plug-in (`UgetCurl`), aria2 plug-in (`UgetAria2`, JSON-RPC client with token), media plug-in, MEGA plug-in (S7, S8).

### 10. Supported protocols and file types
Through curl: HTTP(S), FTP (curl capabilities; uGet's exposure not read — row A-0159 unconfirmed). Through aria2: BitTorrent, magnet, Metalink ("New Torrent", "New Metalink") (S9). MEGA links (plug-in file). Import formats: `.txt`, `.html`; export `.txt` (S9).

### 11. Browser integrations
Native-messaging host `uget-integrator` and WebExtension `uget-extension` for Chrome, Chromium, Vivaldi, Opera, Firefox (GPL-3.0) (S4). Users report the extensions as outdated (S1, D). Persepolis's extension started as a fork of uGet's wrapper (DSK-006 S8).

### 12. Automation capabilities
Weekly scheduler; completion auto-actions with custom and on-error commands; command-line quiet add into a chosen category (S8, S9).

### 13. User interface and customization
GTK 3; hideable toolbar, statusbar, category tree, summary and banner; 14 optional columns with widths and sort; large icons (S8, S9).

### 14. Performance characteristics
No measurements; nothing read on connection counts.

### 15. Security and privacy (six essential considerations only)

| Consideration | What uGet visibly does / states | Class | Source |
|---|---|---|---|
| Secure credential storage | aria2 token held as a plain string in the settings structure; storage of per-download logins not read | C | S8 |
| Safe network connections | Not read (curl options in dialogs / plug-in) — UNKNOWN | — | — |
| Authentication compatibility | Login fields per download (team3, not re-read) | D | S1 |
| Basic data protection | Not investigated | — | — |
| File integrity verification | No checksum feature found in settings or menus | C | S8, S9 |
| Safe archive extraction | None | — | — |

No security testing.

### 16. Offline capabilities
Explicit "Offline Mode" that holds all transfers, and an option to start in it (S8, S9).

### 17. Limitations
Not under active development (S5); extensions outdated; setup needs manual file edits (S1, D); YouTube code dates from before 2021 and is unlikely to work (UNKNOWN).

### 18. Missing features
Checksum verification, HLS / DASH capture, modern browser integration (S8, S9; S1).

### 19. Pricing and licensing
Free. Core: LGPL-2.1 — `COPYING` read verbatim: "GNU LESSER GENERAL PUBLIC LICENSE Version 2.1, February 1999" (S10, C; corrected 2026-11-19, IR-05 N-17), consistent with GitHub's licence detection (S6, D) and team3's AlternativeTo reading; Board B's "not verified" is resolved for the SourceForge import (which may lag SourceForge itself). Integrator and extension: GPL-3.0 (S4, GitHub detection, D).

### 20. Strengths and weaknesses
Strengths: pluggable engines with explicit order; hour-grid scheduler with speed states; offline mode; portable category files; full import / export menu. Weaknesses: abandoned; dated browser integration; no integrity checks.

### 21. Features worth adopting
Weekly hour-grid scheduler with per-hour speed state (normal / limited / off) and a separate scheduled bandwidth limit — maps directly to data-budget and Wi-Fi windows on Android; offline mode toggle; "apply recent download settings"; on-error command → on Android an on-error notification action or webhook; HTML-file link import.

### 22. Features worth improving
Category files → share a category (queue) with its links as one exportable file; engine order → automatic engine choice per URL with a user override.

### 23. Features not worth implementing
Separate "command-line works quietly" toggle (desktop CLI); news banner.

### 24. Technical feasibility on Android
Hour-grid scheduling: feasible with WorkManager constraints and alarms. Remote aria2 client: covered by ADR-013 (aria2-compatible RPC). LGPL-2.1 core: study only; no code reuse planned (licence strategy b).

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution |
|---|---|---|---|---|
| C1 | Scheduler | team3: "Start queue processing at a chosen date/time" (S1, from ghacks) | Settings structure: enable flag and a 7 × 24 weekly state grid (S8) | Source code preferred; B-0590 confirmed, B-0595 "one-time" not confirmed |
| C2 | Licence | team3: LGPL-2.1 (AlternativeTo); Board B: not verifiable (S1, S2) | GitHub detection LGPL-2.1 on the SourceForge import (S6); `COPYING` text (S10) | **Closed 2026-11-19 (N-17):** `COPYING` is GNU LGPL 2.1 (S10, C) |
| C3 | Status | Registry: "Discontinued per AlternativeTo; repository looks abandoned" | README: "not under active development"; organisation still pushed 2024-10-04 (S4, S5) | Inactive, not formally discontinued |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-D7-01 | Read `COPYING` and `UgtkSetting.c` (defaults). Part 1 (`COPYING`) **closed 2026-11-19**: LGPL 2.1 (S10); part 2 (`UgtkSetting.c` defaults) open | None |
| T-D7-02 | Read `UgtkNodeDialog.c`, `UgtkCategoryForm.c`, `UgtkSettingForm.c`, `UgtkScheduleForm.c` to settle the 20 unconfirmed rows | None |
| T-D7-03 | Release notes / version history from SourceForge (blocked here; needs a person or another mirror) | None |
| T-D7-04 | Read `UgetPluginMega.c` and `UgetRss.c` for purpose | None |
| T-D7-05 | Read `uget-integrator` and `uget-extension` code | None |

## Proposed new master rows (not added; for the Phase 4 owner)

| # | Proposed feature | Category | Evidence | Class |
|---|---|---|---|---|
| N1 | Weekly 7 × 24 hour-grid scheduler with a state per hour (off / limited speed / normal) and a separate "scheduled" bandwidth limit | B6 Scheduling and automation | `UgtkSchedulerSetting`, `UgtkBandwidthSetting.scheduler` (S8) | C |
| N2 | Offline mode, including start in offline mode | A6 Queues and concurrency | `offline_mode`, `start_in_offline_mode`, File > Offline Mode (S8, S9) | C |
| N3 | Save a category (queue) with its downloads to a file and open it later | C4 File management / data | File > Open category / Save category as (S9) | C |
| N4 | Apply the most recent download settings to new downloads | B1 Link capture and adding | `apply_recent`, Edit menu (S8, S9) | C |

Additions to `found_in` of existing rows (not new rows): B-0124 import links from an HTML file; B-0120 export links to text; A-0547 per-download priority; A-0371 / A-0518 force start; C-0125 move top / bottom; A-0136 duplicate link policy (skip existing URI); B-0664 command hooks (completion and on-error); B-0646 hibernate / suspend / shutdown / reboot; A-0417 MEGA public links (plug-in file only, C existence); A-0050 auto-save interval (list, not control file); C-0250 folder history.

## Master rows citing uGet that could not be confirmed (20)
A-0001, A-0102, A-0159, A-0163, A-0246, A-0273, A-0284, A-0494, A-0526, A-0533, B-0069, B-0083, B-0082, B-0084, B-0595, C-0005, C-0104, C-0007, C-0268, C-0406. They stay at their import class; most sit in dialogs not read (T-D7-02). A-0461 is confirmed for desktop uGet only; its "uGet for Android" citation was not checked.

## Coverage statement

Checklist lines inspected: 2/18 (9, 16); PARTIAL 13 (1–8, 10–14); NOT INVESTIGATED 3 (15, 17, 18) · Features (41 master rows, today's re-check): confirmed 21 (C, one A / D), not confirmed 20 · Tier 1 verification file: no uGet rows (NOT CHECKED) · Proposed new rows: 4 · Open questions: 5 (T-D7-01…05)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | — |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED. 17 claims checked, 0 failed. **Confirmed in clone 6ee0ed2 unless stated:** (1) `COPYING` "GNU LESSER GENERAL PUBLIC LICENSE Version 2.1, February 1999"; (2) ugetdm/uget README "Notice: uGet is currently not under active development" (clone 0529b91); (3) ugetdm/uget last commit 2024-10-04; (4)–(9) the File, Edit, View (14 download columns; 5 summary items, with Elapsed commented out), Category, Download (Open from GTK_STOCK_OPEN) and Help (About from STOCK_ABOUT) menus as listed, in `UgtkMenubar-ui.c` (771 lines); (10) scheduler `state` "[7][24] 1 week, 7 days, 24 hours" with states TURN_OFF, UPLOAD_ONLY ("reserve"), LIMITED_SPEED, NORMAL; (11) bandwidth `normal` and `scheduler` upload / download in KiB/s; (12) plug-in order CURL, ARIA2, CURL_ARIA2, ARIA2_CURL; (13) `--quiet` and `--category-index`; (14) `offline_mode`, `start_in_offline_mode`, `apply_recent`; (15) the aria2 `token` held as a `char*`; (16) `UgetPluginMega.c`, `UgetRss.c` and `UgetMedia-youtube.c` present; (17) 40 import records (D 38, E 2). Not checked: the GitHub API push date 2021-07-17 (API metadata, not in the clone) | None for this dossier. N-17 / R-06 applied by VR-D1 (Correction log); spot-check in the final independent review (D-092(3)) |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | IR-05 N-17 / IR-06 R-06 applied by VR-D1 (D-092(3)): `COPYING` read verbatim in a new read-only clone (S10, commit 6ee0ed2): GNU LGPL 2.1. Evidence-class rule: the COPYING row added and the "COPYING not read" remark removed; Sources: S10 added; §19: licence now class C from S10; conflict C2 closed; T-D7-01 part 1 closed. Verifier line and Review record row added. No other content changed. To be spot-checked in the final independent review (D-092(3)) | IR-05 N-17; IR-06 R-06; D-092(2), (3) |
