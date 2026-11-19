# Application Dossier — Persepolis Download Manager

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, open-source product |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams") |
| Date | 2026-11-18 |
| Status | DRAFT — correction round under Board ruling D-090 (every cited file re-read verbatim; IR-05 `Phase_2_Dossier_Review_2.md` N-02, N-05, N-11 and the §5.7 wording point). Awaiting re-check by a reviewer other than the authors. Not yet accepted |
| Inputs used | Read-only clone `/home/claude/clones/persepolis_vrb2/repo` of https://github.com/persepolisdm/persepolis (`git clone --depth 50 --no-single-branch`): `master` **109e952** (2025-08-11 01:22 +0330, "Merge pull request #1095 … native-messaging-gui-config"; the commit IR-05 read) and branch `test` **8940bcf** (2025-10-09). Read-only clone `/home/claude/clones/persepolis_ext_vrb2/repo` of https://github.com/persepolisdm/Persepolis-WebExtension (`--depth 20`, master **6ecc318**, 2024-04-19). Tags (`git ls-remote`). Release list page (WebFetch). `team3_desktop.md`, `board_B_review.md` (import provenance). `/home/claude/out/baseline_master.csv` (20:55; 53 rows name Persepolis). `04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv` (5 Persepolis lines) |
| Limits | Nothing was installed or run. Release notes exist only on GitHub's release pages, which were read through WebFetch (summarising): **items found only in release notes are class D, confidence Low (D-090)**; release versions and dates are read verbatim from `xdg/com.github.persepolisdm.persepolis.appdata.xml` (A). Labels were extracted from the `QCoreApplication.translate(...)` calls by reading the files and a read-only helper run outside the clone. The wiki and the Properties / Progress / After-download / Log windows were not read. EV IDs not assigned; local labels P1–P12 |

**ملخص عربي.** أُعيدت قراءة كل ملف مذكور حرفياً من نسخة مستنسخة للقراءة فقط (الفرع master عند 109e952، وإضافة المتصفح عند 6ecc318). قرأنا هذه المرة نصوص نافذة الإعدادات المرئية وقيمها الافتراضية (الدالة `returnDefaultSettings()`): ثماني تبويبات، والقيم الافتراضية: 5 محاولات، انتظار 5 ثوانٍ، مهلة 10 ثوانٍ، 64 اتصالاً، حجم قطعة 100 كيلوبايت؛ لذلك صار البند 2 «مفحوصاً» بسبب مذكور. أكدنا ثلاثة صفوف كانت غير مؤكدة: «تحميل كل الروابط» مع تصفية حسب الامتداد، وتمرير كوكيز المتصفح، واستخراج الفيديو عبر مكتبة yt-dlp. المحرك الحالي مبني على مكتبة Python Requests (HTTP/HTTPS فقط، لا FTP). كلمات مرور الوكيل والتحميل تُخزَّن في أعمدة نصية بقاعدة SQLite المحلية (لم نرَ تشفيراً). صُحّح وصف الصيانة: آخر التزام على الفرع الرئيسي 2025-08-11، وآخر دفع (فرع test) 2025-10-09. تواريخ الإصدارات بالسنوات من ملف appdata: ‏5.2.0 بتاريخ 2025-07-14.

Application ID: DSK-006 · Team: B · Lead Analyst: B-T1 (original author, overnight fast-track agent) · **Verifier: VR-B2 (correction round, not the original author)** · Batch: 2B (fast track) · Research date: 2026-11-18 (correction round read 21:20–21:35) · Dossier status: DRAFT (correction round, D-090)

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| Python / Qt source and extension JavaScript read verbatim in the clones | C (D-079(1), D-090); read, never run |
| `README.md`, `LICENSE`, `xdg/…appdata.xml` (release versions and dates), extension `README.md`, read verbatim | A (D-079(4)) |
| GitHub release notes read through WebFetch | D, confidence Low (D-090) |
| team3 / Board B rows not re-read | D, the import's provisional class (32 D, 1 E) |

## Sources

| Label | Source | Commit | Read |
|---|---|---|---|
| P1 | `persepolis/gui/setting_ui.py` (697 lines; tab names, labels, tooltips) | master 109e952 | verbatim |
| P2 | `persepolis/scripts/setting.py` (cited lines 101–293, 410–430, 632–695, 805–943) | 109e952 | verbatim |
| P3 | `persepolis/scripts/useful_tools.py` `returnDefaultSettings()` lines 194–261 | 109e952 | verbatim |
| P4 | `persepolis/gui/addlink_ui.py` (467 lines; labels 412–467; proxy 188–196; connections 320–328) | 109e952 | verbatim |
| P5 | `persepolis/gui/mainwindow_ui.py` (757 lines; menus 67–73, table header 396–403, queue panel 338–343, labels 736–753) | 109e952 | verbatim |
| P6 | `persepolis/scripts/mainwindow.py` (tray menu 630–637; context menus 4069–4218) | 109e952 | verbatim |
| P7 | `persepolis/scripts/data_base.py` (`addlink_db_table` 420–445); `persepolis/scripts/addlink.py` l.503; `persepolis_lib_prime.py` (imports, speed limiting); `ytdlp_downloader.py` l.16; `persepolis.py` argparse 151–167 | 109e952 | verbatim |
| P8 | `README.md` (97 lines), `LICENSE` (GPL v3), `xdg/com.github.persepolisdm.persepolis.appdata.xml`, `resources/locales/` (18 `.ts` files) | 109e952 | verbatim |
| P9 | Branch heads: `master` 109e952 (2025-08-11); `test` 8940bcf (2025-10-09, "upload limit speed checkbox has been added"); tags newest 5.2.0, 5.1.1, 5.1.0, 5.0.2, 5.0.1 | `git log`, `git ls-remote` | C |
| P10 | Persepolis-WebExtension: `README.md`, `WebExtension/manifest.json` (version 4.0.0), `background.js` (cookies 136–187, context menus 413–432), `scripts/getall.js` | ext 6ecc318 | verbatim |
| P11 | https://github.com/persepolisdm/persepolis/releases (page 1: 4.0.1 → 5.2.0) | WebFetch 2026-11-18 | D, Low |
| P12 | Import provenance: `team3_desktop.md` §1.10, §2, §3, §5; `board_B_review.md` row 21 | not re-read for facts | D |

Proposed SRC IDs: P2 SRC-00386 (same `setting.py`, now read verbatim from the clone); PE-RAW SRC-00490; PE-SITE SRC-00459; PE-ISS SRC-00387. **Proposed new SRC entries:** "Persepolis clone, master 109e952 (P1–P8)"; "Persepolis-WebExtension clone 6ecc318 (P10)"; "Persepolis release page (WebFetch, D Low)".

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED: menubar (File, Edit, View, Download, Queue, Video Finder, Help), toolbar per category, side panel "Category" tree, queue panel, 13 table columns (Gid and Link hidden), Video Finder pane | C | P5, P6 |
| 2 | Every settings screen and submenu | **INSPECTED** (N-11 answered): all eight Preferences tabs read **with their visible labels and tooltips** (P1) and **their default values** (`returnDefaultSettings()`, P3). The first version marked this INSPECTED without labels or defaults; both are now read, which is why it stays INSPECTED rather than moving to PARTIAL | C | P1, P2, P3 |
| 3 | Advanced and expert settings | INSPECTED (was PARTIAL): tries 5, retry wait 5 s, timeout 10 s, connections 64, chunk size 100 KiB ("python requests library chunk size"), wait between queue items 0:0, don't check certificate (off) | C | P1, P3 |
| 4 | Hidden, contextual, long-press actions | INSPECTED (was PARTIAL): table context menu per category (incl. "Send to" / "Send selected downloads to", Sort by), category-tree menu, tray menu, 9 remappable shortcuts with defaults | C | P1, P3, P6 |
| 5 | Task details and context menus | PARTIAL: Add Download Link window (4 tabs) read with labels; Properties, Progress and After-download windows exist, not read | C | P4, P5 |
| 6 | Queue management and scheduling | INSPECTED: create / remove / start / stop queue, move up / down, queue start and end time, "Download bottom of the list first", speed dial 0–10, after download Shut Down, Keep System Awake; per-download start and end time; wait between items | C | P4, P5, P6 |
| 7 | Browser integrations and extensions | PARTIAL: seven per-browser native-messaging switches with defaults; "start Persepolis in system tray" when the browser opens; extension context menus, cookie passing and "download all" link collection read; extension popup not read | C, A | P1, P3, P10 |
| 8 | Protocols and file formats | INSPECTED (was PARTIAL): engine built on Python Requests — HTTP(S) only; no FTP code found; proxy HTTP and SOCKS5 (HTTPS option hidden); Video Finder via the `yt_dlp` library; no BitTorrent | C | P4, P7 |
| 9 | Import and export | PARTIAL: import links from a text file and from the clipboard; no export found in any menu read | C | P5 |
| 10 | Notifications and background behavior | INSPECTED: sounds (on, volume 100), notification type (Qt default; native only on Linux non-bundle), after-download dialog (on), progress window (on), tray icon (on), hide window on close (on), start at login (off), keep awake (off) | C | P1, P2, P3 |
| 11 | Error handling and recovery | PARTIAL: tries, retry wait, timeout; release-note fixes (pause corrupting the file 5.0.1; crash without headers 5.1.1; RAM on large files 5.2.0) only through WebFetch | C, D | P3, P11 |
| 12 | Advanced configuration | INSPECTED (was PARTIAL): QSettings keys and defaults (P3); inconsistent paths `download_path` vs `settings/download_path` (P2 l.111, 684) | C | P2, P3 |
| 13 | Accessibility and customization | PARTIAL: style (platform-dependent default), colour scheme, icons (default Papirus), toolbar icon size 32, custom font (off; Ubuntu 9), language (default `en_US`; 18 translation files = `ui.ts` + 17 languages incl. `ar`, `fa_IR`), column visibility; screen-reader support not looked at | C | P1, P3, P8 |
| 14 | Developer APIs and integrations | PARTIAL (was NOT INVESTIGATED): command-line arguments `--link`, `--referer`, `--load-cookies`, `--agent`, `--headers`, `--name`, `--default`, `--clear`, `--tray`, `--parent-window`, `--version`; no API | C | P7 |
| 15 | Release-note-only features | PARTIAL: page 1 (4.0.1 → 5.2.0) through WebFetch only; pages 2–3 not read | D | P11 |
| 16 | Documentation, source code or testing discoveries | INSPECTED: §8 | C | P1–P7, P10 |
| 17 | Release history | PARTIAL: versions and dates 2.3.0 (2017-01-09) → 5.2.0 (2025-07-14) verbatim from `appdata.xml` (A); notes only through WebFetch (D) | A, D | P8, P11 |
| 18 | Developer documentation | NOT INVESTIGATED — README points to the wiki for installation; the wiki was not read | — | P8 |

## Screen and setting inventory

Labels are the English source strings; defaults from `returnDefaultSettings()` (P3).

| Screen or menu | Path | Items and options found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Main window | App start | Hamburger menu; side panel "Category"; table columns File Name, Status, Size, Downloaded, Percentage, Connections, Transfer Rate, Estimated Time Left, Gid (hidden), Link (hidden), First Try Date, Last Try Date, Category | INSPECTED | C | P5 l.396–403 |
| File menu | Menubar | Add New Download Link...; Import Links from Text File... ("Create a text file and put links in it, line by line!"); Import Links from Clipboard...; Open File...; Open Download Folder; Open Default Download Folder; Exit | INSPECTED | C | P5 |
| Edit menu | Menubar | Clear Download List; Remove Selected Downloads from List; Delete Selected Download Files; Move Selected Download Files to Another Folder...; Preferences | INSPECTED | C | P5 |
| View menu | Menubar | Sort by File Name / File Size / First Try Date / Last Try Date / Download Status; Show System Tray Icon; Show Menubar; Show Side Panel; Minimize to System Tray | INSPECTED | C | P5 |
| Download menu | Menubar | Stop All Active Downloads; Resume Download; Pause Download; Stop Download; Properties; Progress | INSPECTED | C | P5 |
| Queue menu | Menubar | Create New Queue...; Remove Queue; Start this queue; Stop this queue; Move Selected Items Up; Move Selected Items Down | INSPECTED | C | P5 |
| Video Finder menu | Menubar | Find Video Links... ("Download video or audio from Youtube, Vimeo, etc.") | INSPECTED | C | P5 |
| Help menu | Menubar | About; Report an Issue; Show Log File; Help | INSPECTED | C | P5 |
| Queue options panel | Select a queue | Hide Options; Start Time; End Time; "Download bottom of the list first"; speed dial 0–10; After download → Shut Down + Apply; Keep System Awake! | INSPECTED | C | P5 l.338–343, 736–749 |
| Video Finder pane | Video Finder | "Start Mixing"; Video / Audio File Status; Mixing status; max links setting (default 3) | INSPECTED | C | P5 l.751–753; P3 |
| Table context menu | Right-click, "All Downloads" / "Single Downloads" | Send to (category list); Open File; Open Download Folder; Resume; Pause; Stop; Remove; Delete; Properties; Progress; Move to another folder; Sort by | INSPECTED | C | P6 l.4069–4218 |
| Table context menu | Right-click, a queue | Send to; Open File; Open Download Folder; Remove; Delete; Properties; … (queue actions on the toolbar); Sort by | INSPECTED | C | P6 |
| Category tree menu | Right-click a queue | Start Queue; Stop Queue; Remove Queue | INSPECTED | C | P6 l.4173–4175 |
| Tray menu | Tray icon | Add New Download Link; Find Video Links; Stop All Active Downloads; Import Links from Clipboard; Minimize to System Tray; Exit | INSPECTED | C | P6 l.630–637 |
| Add Download Link > Link | File > Add New Download Link | Download link; Add to category; Change file name | INSPECTED | C | P4 |
| Add Download Link > Proxy | same | Proxy; Detect System Proxy Settings; IP; Port; Proxy username; Proxy password; HTTP / SOCKS5 (HTTPS radio hidden "until https support") | INSPECTED | C | P4 l.188–196, 420–429 |
| Add Download Link > More Options | same | Download username and password; Change Download Folder; Remember this path; Start time; End time; Number of connections 1–64 (default 64); speed-limit frame present but empty | INSPECTED | C | P4 l.299–328, 431–442 |
| Add Download Link > Advanced Options | same | Referrer; Header; Load cookies; User agent | INSPECTED | C | P4 l.459–467 |
| Add Download Link buttons | same | Download Later; Cancel; OK | INSPECTED | C | P4 |
| Preferences > Download Options | Edit > Preferences | Number of tries (5); Wait period between retries (5 s); Timeout (10 s); Number of connections (64); Chunk size (100 KiB); Wait period between each download in queue (0:0); "Don't use certificate to verify the peers" (off; "use it at your own risk!") | INSPECTED | C | P1 l.557–592; P3 |
| Preferences > Save As | Preferences | Download folder (`~/Downloads/Persepolis`); "Create subfolders for Music,Videos, ... in default download folder" (on) | INSPECTED | C | P1 l.597–601; P3 l.198 |
| Preferences > Notifications | Preferences | Enable Notification Sounds (on); Volume (100) | INSPECTED | C | P1 l.607–612; P3 |
| Preferences > Preferences (appearance and behaviour) | Preferences | Style; Color scheme; Icons; Toolbar icons size (32); Notification type (Native / QT; QT default; hidden and forced to QT outside Linux non-bundle); Font, Size (custom off); Language; "Hide main window if close button clicked." (on); "If browser is opened, start Persepolis in system tray" (on); Enable system tray icon (on); Show download complete dialog (on); Show menubar (off); Show side panel (on); Show download progress window (on); Run Persepolis at startup (off); Keep system awake! (off); Check system clipboard for copied links (off); "Download requests from the browser will be executed immediately." (off) | INSPECTED | C | P1 l.614–660; P2 l.172–188, 283–293, 805–808; P3 |
| Preferences > Browser Integration | Preferences | One checkbox per browser: Firefox, Brave, LibreWolf, Chrome, Chromium, Opera, Vivaldi; defaults on for Chrome, Chromium, Firefox; off for Brave, LibreWolf, Opera, Vivaldi | INSPECTED | C | P1 l.396–416; P2 l.410–430; P3 l.257–259 |
| Preferences > Columns Customization | Preferences | Show these columns: 11 visible columns (all on) | INSPECTED | C | P1 l.668–682; P3 |
| Preferences > Video Finder Options | Preferences | Maximum number of links to capture (3) | INSPECTED | C | P1 l.686–688; P3 |
| Preferences > Shortcuts | Preferences | Quit (Ctrl+Q); Minimize to System Tray (Ctrl+W); Remove Download Items (Ctrl+R); Delete Download Items (Ctrl+D); Move Selected Items Up (Ctrl+Up) / Down (Ctrl+Down); Add New Download Link (Ctrl+N); Add New Video Link (Ctrl+V); Import Links from Text File (Ctrl+O); "Press new keys" capture | INSPECTED | C | P1 l.80, 499–518; P3 l.234–242 |
| Properties; Progress; After-download dialog; Log window; About | Respective menus | Exist (`gui/*_ui.py`); not read | NOT INVESTIGATED | C (existence) | P8 |
| Browser extension | Chrome / Firefox / Opera | Context menu: Download with Persepolis; Download Selected links with Persepolis; Download All Links with Persepolis; cookies of the link's URL sent with the request; "download all" lists the page's links with an extension filter | PARTIAL (popup not read) | C, A | P10 |

## Sections

### 1. Application identity and developer
Persepolis Download Manager, github.com/persepolisdm/persepolis, site persepolisdm.github.io; `appdata.xml` `<developer_name>AliReza AmirSamimi</developer_name>` (P8, A). README: "a download manager written in Python … developed for GNU/Linux distributions, BSDs, macOS, and Microsoft Windows" (l.16). Qt for Python (PySide, README acknowledgments l.92).

### 2. Supported platforms
GNU/Linux, BSDs, macOS, Microsoft Windows (README l.16, A). Release-note details (FreeBSD in 5.2.0; Windows 64-bit only since 4.0.1; standalone Linux bundle in 5.2.0) come only from the release page through WebFetch (P11, D Low).

### 3. Current version and research date
**5.2.0**, released 2025-07-14 (`appdata.xml` `<release version="5.2.0" date="2025-07-14"/>`, A); newest tag 5.2.0 (P9, C); release page "Latest" (P11, D Low). Maintenance: `master` HEAD 2025-08-11 (109e952); **last push** on branch `test`, 2025-10-09 (8940bcf, "upload limit speed checkbox has been added") (P9). The first version's "No commits since 2025-10-09" is reworded: no commits on `master` since 2025-08-11; last push (branch `test`) 2025-10-09. Research date 2026-11-18.

### 4. Official documentation and sources
README (P8), `appdata.xml` (P8), releases page (P11), extension README (P10), wiki (not read), man page `man/persepolis.1` (not read).

### 5. Complete feature inventory
The master (20:55) names Persepolis in **53 rows**: the 33 rows of the first version, 14 `found_in` widenings and 6 staging rows S-0032…S-0037 applied by D-088. All 53 re-checked.

**5a. The 33 rows of the first version**

| Feature ID | Feature | Tier | Today's result | Class | Evidence |
|---|---|---|---|---|---|
| A-0001 | Multi-part segmented download | T0 | Confirmed (1–64, default 64; README "Multi-segment downloading (64 connections)") | C, A | P4 l.323–326; P3 l.250; P8 |
| A-0031 | Unknown-size downloads | T1 | Confirmed only through the 5.1.0 release note | D, Low | P11 |
| A-0237 / A-0238 | HTTP proxy with auth / SOCKS5 | T0 / T1 | Confirmed (per-download proxy tab: HTTP, SOCKS5; username / password) | C | P4 |
| A-0272 | Custom request headers | T0 | Confirmed ("Header:") | C | P4 l.463 |
| A-0277 | Load / save cookie files | T1 | Confirmed for load ("Load cookies:", `--load-cookies`); save not found | C | P4 l.465; P7 |
| A-0522 | Multiple named queues | T1 | Confirmed ("Create New Queue...") | C | P5 |
| B-0029 | Clipboard monitoring | T0 | Confirmed ("Check system clipboard for copied links", off by default) | C | P1 l.651; P2 l.283, 805 |
| B-0067 | Quick auto-add without editor | T0 | Confirmed ("Download requests from the browser will be executed immediately.", off) | C | P1 l.656–658; P2 l.290, 808 |
| B-0048 | "Download all links" with filter dialog | T1 | **Confirmed** (was not confirmed): context menu "Download All Links with Persepolis"; `getall.js` collects the page's `<a>` links, de-duplicates them, builds an extension list and keeps `filteredLinks` / `uncheckedLinkIndexes` | C | P10 `background.js` l.431; `getall.js` |
| B-0056 | Browser cookies passed to downloader | T1 | **Confirmed** (was not confirmed): `getCookies(url, …)` reads the URL's cookies and `setCookies` joins them into `message.cookies` | C | P10 `background.js` l.136–187 |
| B-0081 | Cookies per download | T1 | Confirmed | C | P4 |
| B-0039 | Browser extension | T2 | Confirmed (Chrome, Chromium, Firefox, Opera; Brave manual) | A, C | P10 README l.6, 18–19 |
| B-0273 | Site extractor framework | T1 | **Confirmed** (was not confirmed): Video Finder runs the `yt_dlp` library (`import yt_dlp`); tooltip "Download video or audio from Youtube, Vimeo, etc." YouTube downloading is held class (c) (B-0277) — competitor fact | C | P7 `ytdlp_downloader.py` l.16; P5 |
| B-0364 | Merge audio and video | T1 | Confirmed ("Start Mixing") | C | P5 l.751 |
| B-0551 / C-0254 | Cataloguing / sub-folders by type | T0 / T1 | Confirmed (on by default) | C | P1 l.600–601; P3 `subfolder` |
| C-0017 | Column customisation | T2 | Confirmed | C | P1 |
| C-0080 / C-0228 | Side panel / show-hide parts | T2 | Confirmed | C | P1, P5 |
| C-0116 | Per-download progress window | T2 | Confirmed (default on) | C | P1 l.642; P3 |
| C-0161 | Completion sound | T0 | Confirmed (volume 100) | C | P1 l.607; P3 |
| C-0183 | Completion dialog toggle, global and per download | T1 | **Not confirmed for per download**; global toggle confirmed (default on). The `addlink_db_table` `after_download` column holds the after-download action, not a dialog switch (not read further) | C (global only) | P1 l.637; P7 |
| C-0180 / C-0332 | Tray / window behaviour | T2 | Confirmed | C | P1, P6 |
| C-0182 | Download-complete dialog | T2 | Confirmed as existing (`after_download_ui.py`); contents not read | C | P8 |
| C-0224 / C-0218 / C-0232 | Custom font / style and icons / language | T1 / T2 / T1 | Confirmed | C | P1, P3 |
| C-0298 | Move after download | T1 | Confirmed as manual move of selected files | C | P5 |
| C-0334 | Keep device awake | T1 | Confirmed (global, off; queue "Keep System Awake!") | C | P1, P5 |
| C-0391 | Ignore SSL certificate errors | T1 | Confirmed ("Don't use certificate to verify the peers", off) | C | P1 l.590–592; P3 l.256 |
| C-0421 | Log window | T1 | Confirmed (Show Log File); levels not seen | C | P5 |

Totals (33): **confirmed 32** (A-0031 only at D Low; A-0277 load only), **not confirmed 1** (C-0183 per-download part). First version: 29 / 4.

**5b. The 20 rows added from the first version (D-088), re-checked**

| Feature ID | Today's result | Class | Evidence |
|---|---|---|---|
| A-0065 max retries | Confirmed (5) | C | P3 |
| A-0076 / A-0077 timeout | Confirmed (10 s) | C | P3 |
| A-0242 use system proxy | Confirmed ("Detect System Proxy Settings") | C | P4 l.420 |
| A-0543 manual reorder | Confirmed | C | P5 |
| A-0534 per-queue start / stop | Confirmed | C | P5 |
| A-0533 per-queue speed limit | Confirmed (dial 0–10, no units) | C | P5 l.339–342 |
| B-0089 Download later | Confirmed | C | P4 l.447 |
| B-0117 import from text file | Confirmed | C | P5 |
| B-0032 clipboard import | Confirmed ("Import Links from Clipboard...") | C | P5, P6 |
| B-0380 chunk size | Confirmed (100 KiB) | C | P1 l.583–585; P3 |
| B-0593 start and stop times (per download) | Confirmed | C | P4 l.439–440 |
| B-0646 shutdown after queue | Confirmed | C | P5 l.741–742 |
| C-0469 keyboard shortcuts | Confirmed (9, remappable) | C | P1, P3 |
| S-0032 reverse queue order | Confirmed | C | P5 l.738–739 |
| S-0033 start with the browser | Confirmed ("If browser is opened, start Persepolis in system tray", on) | C | P1 l.631; P3 |
| S-0034 per-browser integration switch | Confirmed (7 browsers; defaults in P3 l.257–259) | C | P1, P2 |
| S-0035 notification sound volume | Confirmed | C | P1 l.609 |
| S-0036 fixed wait between queue items | Confirmed ("Wait period between each download in queue:") | C | P1 l.587–588 |
| S-0037 remappable shortcuts with key capture | Confirmed ("Press new keys") | C | P1 l.80 |

Totals (20): 20 confirmed.

### 6. Advanced features
Own segmented engine (`persepolis_lib_prime.py`, built on Python Requests, up to 64 connections); per-download start and end times plus queue time windows; reverse queue order; Video Finder with the `yt_dlp` library and audio / video mixing; per-browser native-messaging installation from Preferences (P4–P7, P1).

### 7. Small features and settings
"Remember this path"; Download Later; sort by first / last try date; hidden Gid and Link columns; toolbar icon size; notification type; sound volume; wait between queue items; "Send to" a queue from the context menu (P1–P6).

### 8. Hidden or less obvious capabilities
- HTTPS proxy radio exists but is hidden: "# hide this widget until https support" (P4 l.190–194).
- "If browser is opened, start Persepolis in system tray" is on by default (P3 `browser-persepolis: 'yes'`).
- Notification type is hidden and forced to "QT notification" unless Persepolis runs on Linux / BSD outside a bundle (P2 l.179–184).
- Settings use two paths for the folder (`download_path` and `settings/download_path`) (P2 l.111, 684).
- Credentials: `addlink_db_table` stores `proxy_user`, `proxy_passwd`, `download_user`, `download_passwd` as `TEXT` columns in the local SQLite database (P7 `data_base.py` l.420–445); no encryption seen in the schema.
- A per-download `limit_value` column exists and the add dialog writes 10 (`addlink.py` l.503), but the add window's speed-limit frame is empty (P4 l.299–309); the speed dial is on the queue panel.
- The `--agent` help text still says "Default: aria2/$VERSION" (P7 `persepolis.py` l.157–158) although aria2 is no longer used — stale text.
- Default style is platform-dependent: System on KDE / LXQt and similar; Breeze or Adwaita when available; macOS style on macOS; windows11 on Windows; Fusion with "Dark Fusion" only as the fallback (P3 l.200–231).

### 9. Download engine technologies
`persepolis_lib_prime.py`: `import requests`, `requests.Session()` with `HTTPAdapter`; speed limiting by sleeping between chunks ("The more it is, the more sleep time is given") (P7 l.17, 28, 97, 691–695). README acknowledges "Python Requests project" and "YT-DLP project" (l.88–94). The first version's "replacing aria2 since 5.0.0" rests on the release note (D Low); the code confirms aria2 is not the current engine except for stale strings.

### 10. Supported protocols and file types
HTTP(S) (Requests). **FTP: not supported** — no FTP code in the engine and Requests has no FTP adapter (C; the first version said UNKNOWN). BitTorrent: absent. Proxy HTTP and SOCKS5. Video sites through `yt_dlp` (P7).

### 11. Browser integrations
WebExtension 4.0.0 (`manifest.json`), "started as fork from uget-chrome-wrapper", GPL v3, for Chrome / Chromium / Firefox / Opera; Brave needs manual setup (README l.6–19) (P10). Context menus: Download with Persepolis; Download Selected links with Persepolis; Download All Links with Persepolis. Cookies of the target URL are sent (P10). Native-messaging host per browser from Preferences (P1, P2). Option to start downloads from the browser without the add window (P1).

### 12. Automation capabilities
Queue time windows, after-queue shutdown, start at login, start with the browser, clipboard watch, command-line `--link` with referer, cookies, agent, headers and name (P1, P5, P7). No scripting or hooks.

### 13. User interface and customization
Platform-dependent style and colour scheme; icon sets (default Papirus); toolbar icon size 32; custom font (off; Ubuntu 9); 18 translation files (`ui.ts` and 17 languages incl. `ar` and `fa_IR`); column visibility; menubar (off) and side panel (on) toggles (P1, P3, P8).

### 14. Performance characteristics
No measurements. 5.2.0 note on "a large amount of user RAM when downloading large files" (P11, D Low).

### 15. Security and privacy (six essential considerations only)

| Consideration | What Persepolis visibly does / states | Class | Source |
|---|---|---|---|
| Secure credential storage | Proxy and download passwords typed in the add window are stored in SQLite `TEXT` columns; no encryption seen (T-D6-05 closed as far as the schema shows) | C | P7 |
| Safe network connections | Certificate check on by default; global switch "Don't use certificate to verify the peers" ("use it at your own risk!") | C | P1, P3 |
| Authentication compatibility | Download username / password; proxy username / password; cookies file; header; user agent | C | P4 |
| Basic data protection | Not investigated beyond the above | — | — |
| File integrity verification | No checksum feature found in menus, Preferences or the add window | C | P1, P4, P5 |
| Safe archive extraction | None | — | — |

No security testing.

### 16. Offline capabilities
None beyond local operation.

### 17. Limitations
No commits on `master` since 2025-08-11 (last push 2025-10-09 on `test`); no BitTorrent; no FTP; no checksum; HTTPS proxy not offered; passwords stored without visible encryption; issue reactions (Google Drive downloads fail, global speed limit requested) from team3 only (P12, D).

### 18. Missing features
BitTorrent, FTP, checksum, list export, remote GUI (requested, P12) (P1, P5, P7).

### 19. Pricing and licensing
Free; GPL v3 (`LICENSE`; `appdata.xml` `project_license` GPL-3.0) (P8). Extension GPL v3 (P10). Payment not researched (D-040).

### 20. Strengths and weaknesses
Strengths: rich queue model; per-download proxy, auth, header, cookies; many languages incl. Arabic and Persian; per-browser integration switch; remappable shortcuts. Weaknesses: slowing maintenance; HTTP(S) only; no integrity check; plain-text credential columns.

### 21. Features worth adopting
Queue time window with reverse-order option; per-browser integration toggle (Android: per-app share-target / capture toggles); fixed wait between queue items; per-download Referrer / Header / UA / cookies on one "Advanced Options" tab; "Download Later" in the add dialog; "Send to" queue from the context menu.

### 22. Features worth improving
Speed dial 0–10 → real units; global certificate bypass → per-site exception with warning (§24); credential storage → Android Keystore-backed storage (§24); notification type → Android notification channels.

### 23. Features not worth implementing
Start-with-browser launch (desktop only); Qt style and toolbar icon size lists (desktop only).

### 24. Technical feasibility on Android
Queue and per-download options map to WorkManager / foreground-service scheduling and our own engine (ADR-002). Native-messaging integration maps to Android share intents. GPL-3.0: study only, no code reuse in the closed core (licence strategy b, D-076).

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution |
|---|---|---|---|---|
| C1 | Speed limit per download | team3 / master: per-download limit implied | Add-window limit frame empty; DB column `limit_value` set to 10 by the add dialog; queue dial 0–10 (P4, P7, P5) | Queue-level limit confirmed; per-download value stored but not user-settable in the add window |
| C2 | Scheduling mechanism | team3: per-download start / end times "believed" | Add window and queue panel both have start and end time | Resolved: both exist |
| C3 | HTTPS proxy | team3 / master "HTTP and SOCKS5" | Hidden HTTPS radio | HTTPS proxy not offered; recorded |
| C4 | 5.0.2 release date | Release page (WebFetch): "19 Mar" | `appdata.xml`: 2025-03-25 | Unresolved; `appdata.xml` (A) preferred over the D Low page |
| C5 | Default appearance | First version / team3: "Fusion dark (default)" | `returnDefaultSettings()`: platform-dependent; Dark Fusion only as fallback | Source wins |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-D6-01 | Closed: `returnDefaultSettings()` read | — |
| T-D6-02 | Closed: context menus and tray menu read | — |
| T-D6-03 | Closed for protocols (Requests, no FTP); resume and connection logic in `persepolis_lib_prime.py` not analysed | None |
| T-D6-04 | Closed: extension cookies and "download all" read; popup filter UI not read | None |
| T-D6-05 | Closed as far as the schema shows (plain `TEXT` columns) | — |
| T-D6-06 | Partly closed: CLI arguments read; wiki not read (line 18) | None |
| T-D6-07 | Release notes 2.x–4.0.0 (pages 2–3) and a verbatim read of page 1 | None |

## Proposed changes (not applied; for the Phase 4 owner)

| # | Target | Proposed change | Evidence | Class |
|---|---|---|---|---|
| P-01 | `found_in` additions | A-0493 Command-line switches (`--link`, `--referer`, `--load-cookies`, `--agent`, `--headers`, `--name`); B-0047 Download selected links (extension); C-0087 is **not** proposed (no trash option) | P7, P10 | C |
| P-02 | `Unverified_Findings.csv` | Close lines 1059 (B-0048), 1060 (B-0056), 1061 (B-0273) — now confirmed, class C; keep 1058 (A-0277, load only) and 1062 (C-0183 per-download) | §5 | C |
| P-03 | Registry DSK-006 | `maintenance_status` wording: "master last commit 2025-08-11; last push (branch test) 2025-10-09"; developer "AliReza AmirSamimi (appdata.xml)"; current version 5.2.0 (2025-07-14) | P8, P9 | A, C |
| P-04 | SRC registry | Three new entries (see Sources) | — | — |
| — | New rows | None proposed: everything found matches existing rows or the accepted S-0032…S-0037 | — | — |

## Master rows citing Persepolis that could not be confirmed (1)
C-0183 (per-download part). A-0277 is confirmed for loading only. A-0031 rests only on a release note read through WebFetch (D Low). They stay at their import class; absence from the files read is not proof of absence.

## Coverage statement

Checklist lines inspected: **9/18** (1, 2, 3, 4, 6, 8, 10, 12, 16); PARTIAL 8 (5, 7, 9, 11, 13, 14, 15, 17); NOT INVESTIGATED 1 (18) · Features (53 master rows naming Persepolis, master 20:55): confirmed 52 (C / A; A-0031 D Low only), not confirmed 1 (C-0183, per-download part) · Tier 1 verification file: no Persepolis rows (NOT CHECKED) · Proposed changes: 4 (P-01…P-04), 2 widenings, no new rows · Open questions: 3 (T-D6-03, -06, -07, partly open)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-05 (independent) | 2026-11-18 | ACCEPTED WITH CONDITIONS | N-11 (line 2 INSPECTED without labels / defaults), N-02 (method also summarised here), N-05 (no Verifier), wording "No commits since 2025-10-09" |
| VR-B2 (Verifier, correction round, not the original author) | 2026-11-18 | Every cited file re-read verbatim from the clones; labels and defaults read; N-02, N-05, N-11 and the wording point addressed | Wiki and secondary windows not read; release notes D Low; re-check by a reviewer other than B-T1 and VR-B2 still needed |

Verifier: VR-B2 (correction round, not the original author)

## Correction log (VR-B2, 2026-11-18)

| # | Finding | Action |
|---|---|---|
| 1 | N-11 line 2 | Labels (P1) and defaults (P3) read; line 2 stays INSPECTED with the reason stated in the checklist |
| 2 | §5.7 wording "No commits since 2025-10-09" | §3, §17, header and P-03: master last commit 2025-08-11; last push (test) 2025-10-09 |
| 3 | N-02 method | All cited files re-read from the clones; release-note-only items downgraded to D Low; S8 extension README re-read from a clone of the extension repository |
| 4 | N-05 Verifier | VR-B2 named |
| 5 | Not in the review: B-0048, B-0056, B-0273 | Confirmed from the extension and `ytdlp_downloader.py` (T-D6-04 closed) |
| 6 | Not in the review: defaults and labels | Inventory rewritten with labels and defaults; lines 3, 4, 8, 12 → INSPECTED; line 14 → PARTIAL |
| 7 | Not in the review: FTP | Now "not supported" (Requests engine) instead of UNKNOWN |
| 8 | Not in the review: credential storage (§15) | SQLite `TEXT` columns recorded |
| 9 | Not in the review: 20 rows added by D-088 | All re-checked |
| 10 | Not in the review: C4, C5 | Added |

## Changes against the previous version (B-T1, 20:02)

| Area | Previous | Now |
|---|---|---|
| Method | Summarising fetch | Clones (app and extension), verbatim |
| Settings | Widget and key names; "visible labels not read"; defaults not read | Eight tabs with labels and defaults |
| Maintenance wording | "No commits since 2025-10-09" | master 2025-08-11; last push (test) 2025-10-09 |
| Release dates | Day and month only (year from W1-0013) | Full dates from `appdata.xml` (5.2.0 = 2025-07-14) |
| Developer | Not named | AliReza AmirSamimi (`appdata.xml`) |
| Default style | "Fusion dark (default per team3)" | Platform-dependent; Dark Fusion fallback |
| FTP | UNKNOWN | Not supported (Requests) |
| Credentials (§15) | UNKNOWN | SQLite `TEXT` columns |
| Rows | 33 checked (29 / 4) | 53 checked (52 / 1) |
| Checklist INSPECTED | 5 (1, 2, 6, 10, 16) | 9 (1, 2, 3, 4, 6, 8, 10, 12, 16) |
| Locales | "18 locales" | 18 translation files = `ui.ts` + 17 languages |
| Proposed rows | N1–N6 (since accepted as S-0032…S-0037) | No new rows; 2 widenings; 3 unverified-findings closures |
| Verifier | "Team K (not yet assigned)" | VR-B2 |
