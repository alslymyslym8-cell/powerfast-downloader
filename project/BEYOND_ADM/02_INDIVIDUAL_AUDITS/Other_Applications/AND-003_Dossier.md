# Application Dossier — Download Navi (Android)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); **full form** (public source code is available and was read) |
| Owner role | Team A, Android download managers (Deliverables Map row 3). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-13 / N-05 applied by VR-C2 (correction log). Tier 1 by D-081; **historical reference** (stalled: last release 1.6.2, March 2022) |
| Inputs used | Public repository cloned read-only (master, commit 10c7f9e, 2025-05-24): manifest, 6 preference XML files, 7 menu files, `strings.xml` (264 strings), Java engine and settings classes, `NEWS.md`, `README.md`, `PRIVACY.md`, fastlane metadata and 7 vendor screenshots; F-Droid page (WebFetch); `team4_android.md` §4; `board_A_review.md` §2.3 rows 1–6; `team8_user_needs.md`; `baseline_master.csv` (2,738 rows; 127 rows cite Download Navi) |
| Limits | Nothing installed or run (no APK; D-079). The source read is the **master branch**, which carries two commits after the 1.6.2 release (Android 13 support, 2023; browser fix) and still says versionName 1.6.2; where master and the released build may differ this is noted. Runtime behaviour is not observed. TalkBack not checked. The GitHub API was not reachable (session policy), so star and issue counts come from the discovery record only |

**ملخص عربي.** ملف تدقيق كامل لتطبيق Download Navi مفتوح المصدر (GPL-3.0-or-later) للمطوّر Yaroslav Pronin، مبني على قراءة الشيفرة المصدرية العامة (فئة دليل C) وملاحظات الإصدار والصور التي ينشرها المطوّر (فئة A). التطبيق متوقف عملياً: آخر إصدار 1.6.2 في مارس 2022، وآخر تعديل في المستودع مايو 2025، لذلك يُعامل كمرجع تاريخي. أبرز ما فيه: محرّك HTTP/HTTPS خاص حتى 16 جزءاً للملف، وقواعد طاقة واضحة (التحميل أثناء الشحن فقط، الإيقاف عند نسبة بطارية يحددها المستخدم، إبقاء المعالج مستيقظاً)، وحقل تحقق MD5/SHA-256 عند الإضافة، وفك ضغط تلقائي لعدة صيغ، وترجمة عربية كاملة لنصوص الواجهة. لا يدعم FTP فعلياً رغم تسجيله لروابط ftp (نافذة الإضافة ترفض أي رابط غير HTTP)، ولا تورنت ولا جدولة ولا تصدير. لاحظنا في الشيفرة أن فك الضغط يضمّ اسم الملف داخل الأرشيف إلى مسار الحفظ دون فحص ظاهر لعبارة «..»، وهي نقطة من نقاط السلامة الست (§24) يجب تجنّبها في منتجنا.

Application ID: AND-003 · Team: A · Lead Analyst: A-T1 (Phase 2 audit team A agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2A (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule

D-079 applies. Readable public source code (manifest, resources, Java) → **C**, confidence High where the code is unambiguous, Medium where behaviour depends on runtime. Vendor documentation (README, NEWS.md, fastlane metadata, vendor screenshots, PRIVACY.md) → **A**. F-Droid listing → **E** (store listing, D-079(4); corrected in the D-090 round, IR-05 N-13). Version, date and licence facts now rest on the repository itself: `NEWS.md` (A) for versions and dates, `LICENSE.md` (GPL v3 text) and the README licence notice (A) for the licence; F-Droid agrees and is kept as E corroboration. Third-party lists → D or E. No device testing (B).

## Sources

| Label | Source | Version | Access date | SRC ID |
|---|---|---|---|---|
| S1 | Repository https://github.com/TachibanaGeneralLaboratories/download-navi (git clone, master 10c7f9e, 2025-05-24) | master, versionName 1.6.2, versionCode 15 | 2026-11-18 | SRC-00287 (repo); SRC-00288 manifest; SRC-00289 strings |
| S2 | `NEWS.md` in S1 (changelog 1.0 → 1.6.2) | 1.0–1.6.2 | 2026-11-18 | under SRC-00287 |
| S3 | `README.md`, fastlane `full_description.txt`, `PRIVACY.md` in S1 | — | 2026-11-18 | under SRC-00287 |
| S4 | Vendor screenshots `fastlane/.../phoneScreenshots/s1–s7.png` (dated April 2019 in the status bar) | about 1.0 | 2026-11-18 | under SRC-00287 |
| S5 | F-Droid https://f-droid.org/en/packages/com.tachibana.downloader/ (WebFetch) — class **E** (store listing) | 1.6.2 (added 19 Mar 2022) | 2026-11-18 | SRC-00251 |
| S6 | `/home/claude/research/team4_android.md` §4 (72 rows), line 1309, 1335, 1361, 1416 | — | 2026-11-18 | — |
| S7 | `/home/claude/research/board_A_review.md` §2.3 rows 1–6 (spot-check, all V) | — | 2026-11-18 | — |
| S8 | `/home/claude/research/team8_user_needs.md` (issues #4, #26, #113, #154, #190, #195) | — | 2026-11-18 | SRC-00290 (#190) |
| S9 | `/home/claude/out/baseline_master.csv` (127 rows citing Download Navi) | — | 2026-11-18 | — |
| S10 | `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` W1-0003 | — | 2026-11-18 | — |

Source paths cited below are relative to `app/src/main/` in S1 unless stated.

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED: main menu, Queued / Completed tabs, row templates, FAB, drawer; matches vendor screenshots | C, A | S1 `res/menu/main.xml`, strings; S4 |
| 2 | Every settings screen and submenu | INSPECTED: 5 headers, 39 preference entries, defaults from `SettingsRepositoryImpl.Default` | C | S1 `res/xml/pref_*.xml` |
| 3 | Advanced and expert settings | INSPECTED: no hidden settings beyond two internal "ask" flags (battery optimisation, notification permission) | C | S1 `SettingsRepositoryImpl` |
| 4 | Hidden, contextual, long-press actions | PARTIAL: download item popup and multi-select read; browser long-press dialog known only from strings (Download / Copy link), layout not read | C | S1 `menu/download_item_popup.xml`, `ui/browser/BrowserContextMenuDialog.java` (name only) |
| 5 | Task details and context menus | INSPECTED: details sheet fields and actions | C, A | S1 strings `detail_*`; S4 s5 |
| 6 | Queue management and scheduling | INSPECTED: max active (default 3), Pause all / Resume all; WorkManager constraints by network type; **no time scheduler** | C | S1 `DownloadScheduler.java`, `pref_limitations.xml` |
| 7 | Browser integrations and extensions | INSPECTED: VIEW (http, https, ftp; about 870 file-extension path patterns), SEND, built-in WebView browser; no browser extension | C | S1 manifest |
| 8 | Protocols and file formats | INSPECTED: HTTP / HTTPS only; ftp handler registered but add dialog rejects non-HTTP (code comment "TODO: change after add FTP support") | C | S1 `AddDownloadViewModel.java` line 260 |
| 9 | Import and export | INSPECTED (absence): no list, link or settings import / export in menus, strings or preference files | C | S1 menus, strings |
| 10 | Notifications and background behavior | PARTIAL: settings, foreground service, boot receivers and WorkManager read; real behaviour on Android 12+ not observed (NEWS 1.6.1 says background work there needs battery-optimisation exemption) | C, A | S1; S2 |
| 11 | Error handling and recovery | INSPECTED: retries (default 5), adaptive delay with Retry-After, waiting-for-network state, ETag If-Match on resume, delete-on-error, error notifications | C, A | S1 `DownloadThreadImpl`, `PieceThreadImpl`; S2 1.1, 1.6 |
| 12 | Advanced configuration | INSPECTED: timeout (ms, default 20 s), pieces per download (1–16), per-piece speed limit, user-agent list, Referer | C | S1 |
| 13 | Accessibility and customization | PARTIAL: Light / Dark / Black themes; 27 locales incl. Arabic (264 of 264 string entries present); 23 contentDescription attributes in 35 layouts; TalkBack behaviour NOT INVESTIGATED | C | S1 `res/values-*`, layouts |
| 14 | Developer APIs and integrations | INSPECTED: no public API, no plug-ins; only intent filters and an "Add download" shortcut | C | S1 manifest, `xml/shortcuts.xml` |
| 15 | Release-note-only features | INSPECTED: Retry-After handling, adaptive retry delay, auto extension, Drive fix, mixed-content mode, temporary redirects saved as permanent | A | S2 |
| 16 | Documentation, source code or testing discoveries | INSPECTED (source): Content-Range length probe, Accept-Encoding identity, If-Match on piece resume, archive path handling | C | S1 `HttpConnection.java`, `PieceThreadImpl.java`, `ArchiveExtractor.java` |
| 17 | Release history | INSPECTED: 14 versions 1.0 (2019-04-14) → 1.6.2 (2022-03-15) from `NEWS.md`; F-Droid lists 1.4, 1.5, 1.6.2 (E, corroboration) | A, E | S2; S5 |
| 18 | Developer documentation | PARTIAL: no developer or API documentation exists beyond README / CONTRIBUTING; CONTRIBUTING.md not read | A | S3 |

## Screen and setting inventory

| Screen or menu | Path | Items found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Main screen | Launcher | Toolbar title, Search, overflow; tabs Queued / Completed; rows with pause/resume, name, "done/total • ETA • speed" or "size • status"; delete (×) per row; FAB Add | INSPECTED | C, A | S1 strings `download_queued_progress_template`; S4 s1, s2 |
| Main overflow menu | ⋮ | Search, Browser, Pause all, Resume all, Settings, About, Shutdown | INSPECTED | C | S1 `menu/main.xml` |
| Navigation drawer (left) | ☰ | Category: All, Others, Documents, Images, Video, APK, Audio, Archives; Status: Running / Stopped; Date added: Today, Yesterday, Week, Month, Year; Sorting: Date added, Name, Size, Category, No sorting | INSPECTED | C, A | S1 strings `drawer_*`; S4 s7 |
| Download row popup | ⋮ on a row | Details, Redownload, Share, Share URL, Delete | INSPECTED | C | S1 `menu/download_item_popup.xml` |
| Multi-select action mode | Long-press a row | Delete, Share, Share URL, Select all | INSPECTED | C | S1 `menu/download_list_action_mode.xml` |
| Delete confirmation | Delete | "Delete with downloaded file" checkbox | INSPECTED | C | S1 strings |
| Add download dialog | FAB, share, VIEW link, shortcut | Link, Clipboard picker, Name, Description, Path + folder picker, Free space, Size, Retry, Replace file, Unmetered connections only, Uncompress archive; Advanced: Number of pieces (1–16), User agent (list + add), Referer, Checksum (MD5, SHA-256); buttons Cancel / Add / Connect; partial-download warning; not-enough-space error | INSPECTED | C, A | S1 strings `download_*`, `add_dialog_*`; S4 s3 |
| Details sheet | Row → Details | Name, Description, Path (editable, "Applying params"), Free space, Unmetered only, Retry, Downloaded x/y (%), Pieces, Date added, User agent, MD5, SHA-256 (calculated on demand); Redownload, Close | INSPECTED | C, A | S1 strings `detail_*`; S4 s5 |
| Foreground notification | Status bar | "Download Navi running in the background"; Pause all, Resume all, Shutdown | INSPECTED | C, A | S1 strings; S4 s4, s6 |
| Per-download notification | Status bar | Progress line; Pause, Stop; waiting for network / waiting for retry; finished; error; move-file and checksum errors | INSPECTED | C, A | S1 strings; S2 1.6; S4 |
| File manager dialog | Folder icon | Home directory, OK, New folder; hides non-writable folders on Android 11+; SAF system picker option | INSPECTED | C, A | S1 `menu/filemanager.xml`, `SafFsModule.java`; S2 1.5 |
| Settings home | ⋮ → Settings | Appearance, Behavior, Limitations, Storage, Browser | INSPECTED | C | S1 `xml/pref_headers.xml` |
| Settings → Appearance | Settings | Theme (Light default / Dark / Black, restart prompt); Notifications: progress (on), finish (on), pending (on), play sound (on), sound picker, LED indicator (on), LED colour, vibration (on) | INSPECTED | C | S1 `pref_appearance.xml`; defaults |
| Settings → Behavior | Settings | Unmetered connections only (off); Roaming (allowed); Autostart (off); Timeout ms (20,000; 0 = infinite); Replace duplicate downloads (on); Auto connect in add dialog (on); Power management: Keep CPU awake (off), Download only when charging (off), Battery control (off), Custom battery level (off) + seek bar | INSPECTED | C | S1 `pref_behavior.xml`; defaults |
| Settings → Limitations | Settings | Max active downloads (3); Max retries (5; 0 = none); Speed limit KiB/s per piece (0 = unlimited) | INSPECTED | C | S1 `pref_limitations.xml`; `PieceThreadImpl` line 446 |
| Settings → Storage | Settings | Save downloads in; Delete file if error (off); Pre-allocate disk space (on); Move after download (off) + target folder | INSPECTED | C | S1 `pref_storage.xml` |
| Settings → Browser | Settings | Bottom address bar (on); Search engine (DuckDuckGo default); Start page (duckduckgo.com); Allow JavaScript (on); Do Not Track (on); Allow pop-ups (off); Cookies (on), Delete cookies; Caching (on), Clear cache; Launcher icon (off); Disable from system (off); Hide menu icon (off) | INSPECTED | C | S1 `pref_browser.xml`; defaults |
| Navi Browser | Menu → Browser or launcher alias | Refresh, Close, Forward, Start page, Share, Add / Edit bookmark, Bookmarks, Desktop version, Settings | INSPECTED | C | S1 `menu/browser.xml` |
| Browser long-press | Long-press link | Download, Copy link (per team4 and strings); full option list | PARTIAL | C | S6; S1 |
| Bookmarks | Browser → Bookmarks | List; popup Edit / Share / Delete; multi-select Delete / Share / Edit / Select all; edit dialog Name / URL | INSPECTED | C | S1 `menu/browser_bookmark*.xml` |
| Crash report dialog | After a crash (ACRA) | Comment field, Report | INSPECTED | C | S1 `ErrorReportActivity.java`, build.gradle ACRA mail |
| Battery-optimisation prompt | First run / settings | Ask to exempt app | INSPECTED | C | S1 `BatteryOptimizationDialog.java` |
| About dialog | ⋮ → About | Contents | NOT INVESTIGATED (layout not read) | — | — |
| Android TV launcher | Leanback | TV banner, leanback launcher entry; TV screens | PARTIAL (entry read; TV UI not examined beyond one vendor screenshot that was not opened) | C | S1 manifest line 54 |
| Launcher shortcut | Long-press app icon | Add download | INSPECTED | C | S1 `xml/shortcuts.xml` |

## Sections

1. **Identity and developer.** Download Navi, package `com.tachibana.downloader`, Tachibana General Laboratories / Yaroslav Pronin (S1 README; S5). Licence GPL-3.0-or-later: `LICENSE.md` is the GNU GPL version 3 text, and the README notice says "either version 3 of the License, or (at your option) any later version" (S1 `LICENSE.md`; S3 `README.md` lines 86–92; A, re-read from the clone in the correction round); F-Droid says the same (S5, E). Distributed via F-Droid, GitHub releases, OpenAPK and a direct-download FTP site (README); not on Google Play per the README badges (no Play badge; absence only, F).
2. **Platforms.** Android 4.4+ (minSdk 19), targetSdk 33 on master; phone, tablet, Android TV (leanback), Chrome OS (README) (S1 `build.gradle`, manifest; S3).
3. **Version and research date.** Latest release 1.6.2 (versionCode 15), changelog date 2022-03-15, F-Droid added 19 Mar 2022 (S2, S5). Master has later commits to 2025-05-24 without a new release (S1 git log). Research date 2026-11-18. **Historical reference** (D-081): stalled; AlternativeTo marks it discontinued (S10).
4. **Official documentation.** README, NEWS.md, PRIVACY.md, fastlane descriptions and screenshots, Weblate translation page, Matrix and Telegram chats (S1, S3). No user manual or FAQ found.
5. **Complete feature inventory.** 72 feature rows already in team4 §4 (S6; Board A spot-check 6/6 V, S7). This audit re-read them against source and added items. Per-row classes below; EV IDs not assigned.

   | Local ID | Feature | Status | Class | Evidence |
   |---|---|---|---|---|
   | NAV-01 | Multi-part HTTP download, 1–16 pieces per download | Verified in source | C | `download_pieces_number_title`; README |
   | NAV-02 | Max active downloads, default 3 | Verified in source | C | `Default.maxActiveDownloads` |
   | NAV-03 | Max retries, default 5, 0 = none | Verified in source | C | `Default.maxDownloadRetries` |
   | NAV-04 | Adaptive delay between retries, honours Retry-After (clamped to min / max) | Verified in source | C, A | `DownloadThreadImpl` 656; NEWS 1.1 |
   | NAV-05 | Timeout in ms, default 20 s, 0 = infinite | Verified in source | C | `HttpConnection.DEFAULT_TIMEOUT`; strings |
   | NAV-06 | Speed limit KiB/s applied per piece thread | Verified in source | C | `PieceThreadImpl` 446–450 |
   | NAV-07 | Resume with Range; If-Match ETag on piece requests; restart if no ETag and data written | Verified in source | C | `PieceThreadImpl` 333; `DownloadThreadImpl` 367 |
   | NAV-08 | Content-Range length probe ("Range: bytes=0-") when length unknown | Verified in source | C | `HttpConnection` 86–171 |
   | NAV-09 | "Accept-Encoding: identity" on download requests | Verified in source | C | `HttpConnection` 116 |
   | NAV-10 | WebView cookies sent with download requests | Verified in source | C | `HttpConnection` 119–124 |
   | NAV-11 | Referer field; per-download user agent from list or custom | Verified in source | C | strings; `UserAgentDao` |
   | NAV-12 | Content-Disposition parsing; non-Unicode file names (juniversalchardet); auto-add extension from MIME | Documented + code | A, C | NEWS 1.1, 1.3.1, 1.4; build.gradle |
   | NAV-13 | HTTP 307 handling; temporary redirects saved as permanent | Documented | A | NEWS 1.4, 1.6 |
   | NAV-14 | Google Drive links with progress and pause | Documented | A | NEWS 1.5 |
   | NAV-15 | Checksum (MD5 / SHA-256) entered at add time, verified after download; error notification | Documented + code | A, C | NEWS 1.1.1, 1.6; strings |
   | NAV-16 | On-demand MD5 / SHA-256 in details | Verified in source | C | strings `detail_*_hash_sum` |
   | NAV-17 | Auto-uncompress (Android 8+): zip, tar, 7z, ar, cpio, dump; gzip, bzip2, xz, lzma, Pack200, DEFLATE(64), Z; RAR removed (licence) | Documented + code | A, C | README; NEWS 1.6, 1.6.2; commons-compress 1.23.0, xz 1.9 |
   | NAV-18 | Unmetered-only (global and per download); roaming control | Verified in source | C | prefs; `DownloadScheduler.getConstraints` |
   | NAV-19 | Download only when charging; battery threshold (default system low level or custom %); keep CPU awake | Verified in source | C | `pref_behavior.xml`; `PowerReceiver` |
   | NAV-20 | Autostart at boot incl. QUICKBOOT_POWERON (HTC / fast boot) | Verified in source | C | manifest; `BootReceiver` |
   | NAV-21 | Pre-allocate disk space (default on); free-space check before start | Verified in source | C | prefs; `FreeSpaceException` |
   | NAV-22 | Move after download; delete file on error; replace-file prompt; replace duplicate downloads (same URL) | Verified in source | C | prefs; strings |
   | NAV-23 | Add dialog remembers its options after closing | Documented | A | NEWS 1.3 |
   | NAV-24 | Auto connect (fetch info) when the add dialog opens | Verified in source | C | prefs |
   | NAV-25 | Clipboard link picker in add dialog | Verified in source | C | `ClipboardDialog.java` |
   | NAV-26 | VIEW handler for http, https (any MIME and about 870 extension patterns) and ftp; SEND text | Verified in source | C | manifest (999 pathPattern lines) |
   | NAV-27 | Built-in WebView browser with bookmarks, desktop mode, DNT, JS / pop-up / cookie / cache toggles, data-URI handling, mixed-content compatibility | Verified + documented | C, A | `pref_browser.xml`; NEWS 1.5 |
   | NAV-28 | Browser launcher icon, hide from menu, disable as system link handler (three switches) | Verified in source | C | prefs |
   | NAV-29 | Lists: tabs, category / status / date filters, five sort keys, search (includes description) | Verified in source | C, A | strings; NEWS 1.3.1 |
   | NAV-30 | Details sheet edits name, path, description, unmetered, retry ("Applying params") | Verified in source | C, A | strings; S4 s5 |
   | NAV-31 | Notifications: progress / finish / pending toggles, sound + picker, LED + colour, vibration; foreground notification with Pause all / Resume all / Shutdown | Verified in source | C | prefs; strings |
   | NAV-32 | Themes Light / Dark / Black (restart) | Verified in source | C | prefs |
   | NAV-33 | 27 locales including Arabic | Verified in source | C | `res/values-*` |
   | NAV-34 | Crash reports by e-mail with user comment (ACRA mail + dialog); no ads or analytics libraries | Verified in source | C | build.gradle |
   | NAV-35 | Launcher shortcut "Add download"; Android TV leanback entry; Chrome OS | Verified + documented | C, A | shortcuts.xml; manifest; README |
6. **Advanced features.** Power rules (NAV-19); per-download network flags (NAV-18); checksum at add time (NAV-15); auto-uncompress (NAV-17); Retry-After-aware retry (NAV-04); ETag If-Match resume safety (NAV-07); length probe (NAV-08).
7. **Small features and settings.** Description field searchable (NAV-29); LED colour (NAV-31); "Replace duplicate downloads" with the same URL (NAV-22); hide non-writable folders (S2 1.5); notification for file-move errors (S2 1.6); restart prompt after theme change (S2 1.1).
8. **Hidden or less obvious capabilities.** ftp:// VIEW handler that leads to an "invalid URL" error (S1 manifest; `AddDownloadViewModel` 260); `REQUEST_INSTALL_PACKAGES` permission (opening downloaded APKs) (S1 manifest, C); QUICKBOOT receivers (NAV-20); WebView cookies reused by the engine (NAV-10).
9. **Download engine technologies.** Own engine on `HttpURLConnection` with a custom `TLSSocketFactory` that enables TLS 1.1 / 1.2 on old Android and disables the SSL session cache (S1, C; NEWS 1.3 "SSL cache optimization"). One `PieceThread` per piece; Room database for downloads, pieces, headers, user agents, bookmarks; WorkManager one-time workers with network constraints; a foreground `DownloadService`; RxJava 2 (S1 build.gradle, `core/model`). No OkHttp, no aria2 (contradicts one 2026 list, S6 line 1416).
10. **Protocols and file types.** HTTP and HTTPS only (C). FTP: not supported (code TODO). No BitTorrent, magnet, HLS / DASH, Metalink. data: URIs handled in the built-in browser only (NEWS 1.5). Archive formats in NAV-17.
11. **Browser integrations.** System intent filters (NAV-26), share target, built-in browser (NAV-27, NAV-28). No browser extension or desktop companion.
12. **Automation capabilities.** Autostart and resume after boot; network- and power-driven pause / resume; move after download; auto-uncompress. **No scheduler** (time-based start) and no rules engine (S1: `DownloadScheduler` only sets WorkManager constraints).
13. **Interface and customization.** Material Design; three themes; tablet layout (vendor tablet screenshot, S1 `art/screenshots/tablet.png`, not opened); bottom address bar; 27 locales; Arabic string file complete in count (264 / 264), quality not checked; RTL layout support NOT INVESTIGATED.
14. **Performance characteristics.** No measurements. Limits: 16 pieces, default 3 active, buffer `DEFAULT_BUFFER_SIZE = 8192` bytes (`PieceThreadImpl.java` line 81, C; value added in the correction round), per-piece speed cap. Users report speed drops with the screen off — hence "Keep CPU awake" (S1 string summary).
15. **Security and privacy (six §24 considerations, as visible in source; no testing).**
    - Credential storage: no site-login or password feature; WebView cookie store only (S1, C). Backup: `allowBackup=true`, `fullBackupContent=true`, data-extraction rules are the empty sample (S1 manifest, C) — download list and settings may be included in device backups.
    - Safe connections: default system trust managers (`SSLContext.init(null, null, null)`), no trust-all code seen; `usesCleartextTraffic=true` (S1, C).
    - Authentication: no HTTP auth prompt or credential field found; cookies and Referer only (C).
    - Data protection: permissions INTERNET, network / Wi-Fi state, storage read / write, WAKE_LOCK, VIBRATE, boot, FOREGROUND_SERVICE, POST_NOTIFICATIONS, INSTALL_SHORTCUT, REQUEST_INSTALL_PACKAGES (C); privacy policy says data stays on the device (S3, A); no analytics; crash reports only by user-sent e-mail (C).
    - File integrity: expected MD5 / SHA-256 check and on-demand hashes (NAV-15, NAV-16).
    - Safe archive extraction: in the code read, an archive entry name is concatenated to the target folder (`ArchiveExtractor.uncompressEntry` → `FileSystemFacadeImpl.createFile` → `DefaultFsModule.getFileUri`) with **no canonical-path or ".." check and no size or file-count limit visible** (C, Medium — SAF path and runtime not checked; not tested). Recorded as a design lesson, not as a finding about exploitability.
16. **Offline capabilities.** Lists, details, hashing, file manager and extraction work on local data; downloads wait for network ("Waiting for network").
17. **Limitations.** HTTP(S) only; no scheduler; no import / export or backup; no proxy setting; no authentication; speed limit only per piece; stalled since 2022; master targets SDK 33 (S1).
18. **Missing features.** Torrent, FTP (despite handler), HLS / media extraction, proxy, scheduler, queues, list export, site logins, per-download speed limit.
19. **Pricing and licensing.** Free, GPL-3.0-or-later, donations (README). No ads, no billing. Payment infrastructure out of scope.
20. **Strengths and weaknesses.** Strengths: clean FOSS code, power rules, checksum at add time, resume safety with ETag, complete Arabic string set, TV support. Weaknesses: narrow protocols, no scheduler, abandoned, ftp handler that cannot work, extraction without path checks.
21. **Features worth adopting.** Power rules as user-visible settings (charging-only, battery threshold with custom %, keep-CPU-awake with stated battery cost); per-download unmetered and retry flags in the add dialog; checksum field at add time; Retry-After-aware adaptive retry; If-Match on resumed ranges; Content-Range length probe; separate browser switches (launcher icon / menu / system handler); description field included in search.
22. **Features worth improving.** Speed limit global and per download, not per piece; archive extraction with canonical-path check and size / count limits (§24); FTP handler only when FTP is supported; scheduled downloads; export / import of the list; `allowBackup` with explicit rules.
23. **Features not worth implementing.** TLS 1.1 enabling and Android 4.4 workarounds (our minSdk 26, D-076); QUICKBOOT vendor receivers (low value); registering a scheme the engine cannot handle.
24. **Technical feasibility on Android.** All Navi features run on Android 8+ (minSdk 26): WorkManager constraints, foreground service, SAF, boot receiver. Android 12+ background limits needed battery-optimisation exemption (NEWS 1.6.1, A) — consistent with our foreground-service design (ADR-005 per AND-005 dossier). Auto-uncompress uses Apache commons-compress (Apache-2.0) and XZ for Java (public domain) — licences per S1 build.gradle; §13 licence record to be confirmed by the owner of the technology registry.

## Master list cross-check (S9)

127 master rows cite Download Navi. 122 are confirmed by the source or vendor docs read here. **Not confirmed or contradicted (5):**

| Master row | Claim for Navi | Finding |
|---|---|---|
| A-0159 FTP | Navi listed as supporting FTP ("ftp scheme") | Contradicted: VIEW handler only; add dialog rejects non-HTTP URLs (`AddDownloadViewModel` 260, TODO) |
| B-0015 Disable link handler / Editor from system | Navi cited | Partly: Navi's switch disables only the **browser** as a system handler (B-0269); the download VIEW handler has no switch |
| B-0087 Duplicate-link dialog on add | Navi cited | Not found: Navi has a silent "Replace duplicate downloads" setting (B-0557) and a replace-file prompt, no duplicate-link dialog |
| C-0032 Right drawer for filter and sort | Navi cited | Contradicted: Navi's drawer opens from the start (left) edge (`MainActivity` 435 `GravityCompat.START`; S4 s7) |
| C-0099 Per-download threads and speed | Navi cited | Partly: pieces per download yes; speed limit is global per piece, not per download |

## Proposed new master rows (not added to the master)

| # | Proposed feature | Domain | Evidence | Note |
|---|---|---|---|---|
| P-NAV-1 | Length probe with "Range: bytes=0-" when the server sends no Content-Length | ENG | C, `HttpConnection` 86–171 | Not in master (no "Content-Range" row) |
| P-NAV-2 | Request "Accept-Encoding: identity" so byte offsets match the file | ENG | C, `HttpConnection` 116 | Not in master |
| P-NAV-3 | Notifications for post-download failures (file move failed, checksum mismatch, extraction failed) | UIX | A, NEWS 1.6; C strings | Not in master |
| P-NAV-4 | Add a missing file extension from the MIME type after adding | FIL | A, NEWS 1.1 | Check overlap with A-0138 |
| P-NAV-5 | Store temporary redirects (302 / 307) as the item's permanent URL | ENG | A, NEWS 1.6 | Not in master; needs design review (may conflict with expiring-link handling) |
| P-NAV-6 | Browser mixed-content compatibility mode | BRW | A, NEWS 1.5 | Not in master |
| P-NAV-7 | Add dialog remembers its last options | UIX | A, NEWS 1.3 | Near B-0091 (remember last queue) but wider |
| P-NAV-8 | Archive extraction with entry-path and size / count checks (negative lesson from Navi) | SEC (§24) | C, `ArchiveExtractor` | Our requirement, prompted by the absence in Navi; Phase 4 owner to decide whether it is a row or an NFR |

## Conflicts between sources

| # | Topic | Claim A | Claim B | Resolution |
|---|---|---|---|---|
| C1 | Engine | GeekChamp 2026 list: aria2-based with FTP and magnet (S6 line 1416) | Source: own HttpURLConnection engine, no torrent | Source wins (C) |
| C2 | FTP | Master A-0159, team4 "Open http/https/ftp links" | Add dialog rejects non-HTTP | Handler yes, protocol no |
| C3 | Maintenance | "Discontinued" (AlternativeTo, S10) | Commits to 2025-05-24, no release since 2022 | Stalled; historical reference |
| C4 | Version of code read | Released 1.6.2 (2022) | Master 10c7f9e (2025), versionName unchanged | Findings apply to master; release may lack the 2023 Android 13 changes |

## Unknowns and investigation tasks

| Task | Question | How |
|---|---|---|
| T-A3-01 | Does extraction under SAF also lack path checks; does the release 1.6.2 code match master | Read `SafFsModule.getFileUri` and the 1.6.2 tag (source reading, no execution) |
| T-A3-02 | TalkBack labels and RTL layout | Device test; not requested (historical product) |
| T-A3-03 | Browser long-press dialog full option list | Read `BrowserContextMenuDialog` layout |
| T-A3-04 | About screen contents | Read layout |
| T-A3-05 | GitHub stars and open issues now | API blocked in this session; discovery record says 1,088 stars |

## Coverage statement

Checklist lines inspected: 14/18 — **INSPECTED 14** (1, 2, 3, 5, 6, 7, 8, 9, 11, 12, 14, 15, 16, 17); **PARTIAL 4** (4, 10, 13, 18); **NOT INVESTIGATED 0** · Features by evidence class (35 local rows, some dual): A 11 / B 0 / C 32 / D 0 / E 0 / F 0 · Master: 127 rows cite Navi, 122 confirmed, 5 not confirmed or contradicted · Proposed new rows: 8 · Open questions: 5 (T-A3-01…05) · Conflicts: 4 · Tier1_Evidence_Verification.csv: no Navi rows (NOT CHECKED)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | EV IDs not assigned; per-row master mapping done for the 127 citing rows only |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (11 claims checked / 0 failed) | N-13 (F-Droid classed A), N-05 (no Verifier); minor: buffer size "not recorded" |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Conditions applied (log below) | Needs a re-check by a reviewer other than VR-C2 |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source re-read verbatim |
|---|---|---|---|
| 1 | N-13 F-Droid class | Evidence-class rule: F-Droid listing A → E (D-079(4)); licence re-sourced to the repository (`LICENSE.md`, README notice); versions and dates rest on `NEWS.md`; S5 and line 17 relabelled | Existing read-only clone `/tmp/src/download-navi` (10c7f9e): LICENSE.md, README.md lines 86–92 |
| 2 | IR-05 minor (§14) | Buffer size recorded: 8,192 bytes | `PieceThreadImpl.java` line 81 |
| 3 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
| 4 | Not changed | All other claims (IR-05: 11 / 0 / 0); master counts predate the 20:37 rebuild (Navi now 135 rows, N-18) | — |
