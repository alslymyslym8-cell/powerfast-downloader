# Application Dossier — Xtreme Download Manager (XDM)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, open-source product |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams") |
| Date | 2026-11-18 |
| Status | DRAFT — correction round under Board ruling D-090 (redo from a clone after IR-05 rejection, `Phase_2_Dossier_Review_2.md` N-01, N-02, N-07). Awaiting re-check by a reviewer other than the authors. Not yet accepted |
| Inputs used | Read-only clone `/home/claude/clones/xdm_vrb2/repo` of https://github.com/subhra74/xdm (`git clone --depth 50 --no-single-branch`, master **9cbbbb3**, 2026-11-17 00:30 +0530, "Brighter selection and contrast-checked list colors"; the same commit IR-05 read). Tags fetched read-only: v9.0.9 (805ded0), v9.0.10 (e002d24), 9.0.11 (80d9b2d), 9.0.7, 9.0.8. `git ls-remote --tags` (24 tags). Release pages for v9.0.10 and 9.0.11 and the release list (WebFetch, see Limits). `team3_desktop.md`, `board_B_review.md` (import provenance only). `/home/claude/out/baseline_master.csv` (file time 20:55, 2,837 rows; 81 rows name XDM). `04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv` (22 XDM lines). `07_FEASIBILITY/Circumvention_Exclusions.md`; `DSK-221_Dossier.md` §8; `ADJ-001_Dossier.md` (B-0278) |
| Limits | Nothing was built, installed or run; the clone was read as text with `git show`, `grep` and two small read-only scripts kept outside the clone (`/home/claude/vrb2_scripts/keys.py` maps a source file's string keys to `en.txt`; `rows.py` reads the master). The GitHub API, the releases Atom feed and raw release pages returned 403 to direct requests in this session, so **release-page labels ("Latest", dates, assets) were read only through WebFetch, a summarising tool: class D, confidence Low under D-090**; tags, tag commits and `app-version.json` are class C. The release list page returned a stale view (7.2.11 "Latest", no v9 releases) while the tag pages for v9.0.10 and 9.0.11 each showed "Latest" — conflict C6. After the tag fetches the clone became multi-graft shallow, so per-file "last changed" commits are not cited except those read before the fetches (licence history); every content citation is "at 9cbbbb3". The Android app source is not in the repository (§2); the Android edition is known only from vendor documentation. EV IDs not assigned; local labels X1–X14 |

**ملخص عربي.** أُعيد هذا الملف بالكامل من نسخة مستنسخة للقراءة فقط من مستودع XDM (الالتزام 9cbbbb3 بتاريخ 2026-11-17)، بعد أن رُفض الإصدار السابق لأنه قرأ الملفات عبر أداة تلخيص. أهم ما تغيّر: (1) XDM 9 **منشور**: الوسم v9.0.10 (12 نوفمبر) ثم الوسم 9.0.11 (15 نوفمبر)، وملف `app-version.json` على الفرع الرئيسي يقول 9.0.11 — إذن أحدث إصدار هو 9.0.11 وليس 9.0.10 كما ذكرت المراجعة. (2) الترخيص: محرك `xdm-core` كان Apache-2.0 حتى 9.0.9 فقط؛ منذ أول إصدار بعد 9.0.9 صار GPL v3 مع شروط إضافية واستثناء لنسخ متاجر أندرويد الرسمية (الالتزام 275e686 بتاريخ 8 نوفمبر حذف ملف ترخيص Apache). لذلك سُحب اقتراح دراسته كمحرك Apache. (3) ملف README يقول صراحة إن XDM لا يدعم التحميل من يوتيوب ولا المحتوى المحمي بـ DRM، والشيفرة ترفض بيانات DASH المحمية وتشفير SAMPLE-AES. (4) المجلد `xdm-android/` موجود لكنه يحتوي ملفات قانونية فقط؛ شيفرة تطبيق أندرويد «تتبع لاحقاً»، بينما سياسة الخصوصية تصف تطبيق أندرويد بمتصفح مدمج وحظر إعلانات. (5) خيار «هوية العميل» في التورنت يتيح انتحال qBittorrent وDeluge — صُنّف (أ) مستبعداً (A-0342). (6) خطاف HLS المحقون في الصفحة موجود لأن بعض شبكات التوزيع توقّع رابط القائمة «لطلب واحد» — صُنّف (ج) بانتظار الفريق القانوني، كما في ملف Cat-Catch. أكدنا الآن 48 من 56 صفاً سابقاً (كانت 38)، و3 جزئياً، و5 غير مؤكدة.

Application ID: DSK-004 · Team: B · Lead Analyst: B-T1 (original author, overnight fast-track agent) · **Verifier: IR-06 (Verifier of record, D-092(1))** · Correction round: VR-B2 (not the original author) · Batch: 2B (fast track) · Research date: 2026-11-18 (correction round read 20:50–21:05) · Dossier status: DRAFT (correction round, D-090)

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| Files in the read-only clone at 9cbbbb3 (Kotlin, JavaScript, JSON, `en.txt`, packaging files), read verbatim | C — readable source code of an open-source project (D-079(1), D-090); read, never built or run |
| `README.md`, `PRIVACY.md`, `CONTRIBUTING.md`, `LICENSE`, `xdm-core/NOTICE`, `xdm-android/NOTICE`, `LICENSES/…` read verbatim in the clone | A — vendor documentation (D-079(4)), verbatim per D-090 |
| Tags and tag commits (`git ls-remote`, `git log -1 <tag>`) | C |
| GitHub release pages (labels, dates, assets) read through WebFetch | D, confidence Low (D-090: summarising fetch) |
| team3 / Board B rows not re-read | D, the import's provisional class |
| Android edition behaviour (no source in the repository) | A only (vendor documentation); not C |

## Sources

| Label | Source | Version / commit | Read |
|---|---|---|---|
| X1 | `README.md` (263 lines) | 9cbbbb3 | 2026-11-18, verbatim |
| X2 | `LICENSE` (GPL v3), `xdm-core/NOTICE`, `xdm-android/NOTICE`, `xdm-android/TRADEMARK.md`, `LICENSES/AdditionRef-XDM-Android-Official-Store-Builds.txt`, `CONTRIBUTING.md` lines 59–82, 136–139 | 9cbbbb3; history: 8498fc5 (2026-10-17 "license set to gpl-v3"), c48d83c (2026-10-24 "license update", adds `xdm-core/LICENSE` Apache-2.0), **275e686** (2026-11-08 "Shared modules for Android…", deletes `xdm-core/LICENSE`, rewrites NOTICE, adds `xdm-android/NOTICE`); tree at tag v9.0.9 still holds `xdm-core/LICENSE` (Apache-2.0); tree at v9.0.10 holds the GPL NOTICE | verbatim |
| X3 | `PRIVACY.md` ("Last updated: 8 November 2026"), incl. "XDM for Android" lines 66–108 | 9cbbbb3 | verbatim |
| X4 | `xdm-app/src/main/java/xdm/app/AppConfig.kt` (835 lines) | 9cbbbb3 | verbatim |
| X5 | Settings: `ui/screens/SettingsWindow.kt`; `ui/screens/settings/{GeneralPanel, DownloadsPanel, FoldersPanel, BrowserMonitorPanel, NetworkConfigPanel, TorrentPanel, AdvancedConfigPanel, CategorySection, CategoryEditDialog, CommandRuleSection}.kt`; labels from `xdm-app/src/main/resources/lang/en.txt` (717 lines; 32 language files) | 9cbbbb3 | verbatim |
| X6 | Windows and menus: `ui/components/DownloadRowMenu.kt`, `utils/WindowsTrayMenu.kt`, `ui/components/DownloadListView.kt`, `ui/screens/{ScheduleWindow, BatchUrlDialog, PropertiesDialog, DownloadCompleteWindow, TorrentWindow, AddTorrentDialog}.kt`, `ui/components/ChecksumPanel.kt`, `DownloadScheduler.kt`, `Queues.kt`, `QueueService.kt`, `ui/components/AppMenuHandler.kt` | 9cbbbb3 | verbatim (labels via `en.txt`) |
| X7 | `torrent/TorrentClients.kt` (32 lines) | 9cbbbb3 | verbatim |
| X8 | Browser extension (Chrome MV3): `browser-extension/chrome-extension/{manifest.json, app.js, connector.js, hls-hook.js, blocked-sites.js}` | 9cbbbb3 (`hls-hook.js` header as of 1e532da, 2026-11-15, read before the tag fetches) | verbatim |
| X9 | Local integration server: `xdm-app/src/main/java/xdm/integration/{BrowserIntegration, HttpServer}.kt` | 9cbbbb3 | verbatim |
| X10 | Engine (now GPL v3 + terms): `xdm-core/.../streaming/manifest/hls/HlsParser.kt` lines 150–185; `.../dash/MpdParser.kt` lines 66–80 | 9cbbbb3 | verbatim |
| X11 | yt-dlp / Deno integration: `ytdlp/{ToolInstaller, ExternalTools, YtDlp, ToolSources}.kt`; `en.txt` line 697 | 9cbbbb3 | verbatim |
| X12 | Packaging: `packaging/linux/xdm-app.desktop` line 11; `packaging/windows/xdm.wxs` line 410; `packaging/build-bundle.sh` lines 696–713; `xdm-app/src/main/resources/app-version.json` | 9cbbbb3 | verbatim |
| X13 | Tags (24): 7.2.7, 7.2.10, 7.2.11, 8.0.26, 8.0.29, v9.0.1-pre.3 … v9.0.9-pre.32 (12 pre-release tags), 9.0.7 (2026-10-25), 9.0.8 (2026-10-25), v9.0.9 (2026-11-01), v9.0.10 (e002d24, 2026-11-12), 9.0.11 (80d9b2d, 2026-11-15, on master) | `git ls-remote`, `git log -1 <tag>` | C |
| X14 | Release pages: `/releases` list; `/releases/tag/v9.0.10`; `/releases/tag/9.0.11` | WebFetch 2026-11-18 ~20:55–21:00 | D, Low |
| X15 | Import provenance: `team3_desktop.md` §1.7, §2–§5; `board_B_review.md` rows 18, 26 | not re-read for facts | D (provisional) |

Proposed SRC IDs (import registry): X1 SRC-00493 (README; now read verbatim from the clone, not raw page); repository page SRC-00399; issue list SRC-00400; team3 SRC-00049; Board B SRC-00027. X2–X14 not registered: **proposed new SRC entries** "XDM repository clone at 9cbbbb3 (files listed in X2–X12)" and "XDM release pages v9.0.10 / 9.0.11 (WebFetch, D Low)".

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: feature list (README "What's new in XDM 9", "Features"), row menu, list modes Classic / Modern, sidebar filters (All Downloads, Incomplete, Completed, file-type categories); main-window layout code (`AppWindow.kt`) not read | A, C | X1, X5, X6 |
| 2 | Every settings screen and submenu | INSPECTED: all seven pages read with their visible English labels — General, Downloads, Folders, Browser (key `SETTINGS_MONITORING`), Network, BitTorrent, Advanced — plus the category editor and command-rule section (inventory below). Note: `SettingsWindow.kt` lines 51–53 say "Six pages" while lines 77–84 list seven | C | X5 |
| 3 | Advanced and expert settings | INSPECTED: Advanced page (System, Video detection, Run commands after download, Antivirus) and every `AppConfig` field with default | C | X4, X5 |
| 4 | Hidden, contextual, long-press actions | INSPECTED: row menu (16 items incl. conditional ones), bulk menu, list key bindings (select all, Esc, Delete), tray menu (Windows: Restore Window, Exit), extension context menu (4 entries) and browser shortcut | C | X6, X8 |
| 5 | Task details and context menus | PARTIAL: Properties (fields, Files tab, Request headers, Verify checksum), Download complete window, Torrent window (General, Files with per-file priority, Peers, Trackers); progress window segment table not read | C | X6 |
| 6 | Queue management and scheduling | INSPECTED: simultaneous downloads (default 3, max 256), per-download scheduler (One-time or Weekly, optional stop time), shut down when downloads finish; named queues: only an empty stub (`Queues.kt` `attachToQueue` does nothing) | C | X4, X5, X6 |
| 7 | Browser integrations and extensions | INSPECTED: MV3 manifest, hand-off by `downloads.onDeterminingFilename`, transport `http://127.0.0.1:8597` with an `X-XDM-Extension` header and no token, server-side Origin / Host / POST-only filter, YouTube block list, HLS page hook, version handshake | C | X8, X9 |
| 8 | Protocols and file formats | INSPECTED: HTTP(S), HLS (clear AES-128 only), MPEG-DASH (rejects `ContentProtection`), BitTorrent (.torrent file or link, magnet, bare info-hash), subtitles WebVTT / SRT / TTML saved as SRT, MP4 or TS output; FTP: no FTP setting or string found in v9 | A, C | X1, X5, X10 |
| 9 | Import and export | PARTIAL: link-list input only (batch dialog one link per line; paste a list from the clipboard); no export, settings import / export or list import found in the full `en.txt` string table (searched "export", "import": none) | C | X5, X6 |
| 10 | Notifications and background behavior | INSPECTED: completion notice Dialog / Notification / Nothing (default Dialog), sounds on finish / fail with custom WAV, progress window, launch at login, keep awake (default on), tray, update-available notice | C | X4, X5 |
| 11 | Error handling and recovery | PARTIAL: retries 5, read timeout 5–600 s, refresh link, retry failed files of a batch, disk-full keeps progress (README), auto-rename; engine retry logic in `xdm-core` not read | A, C | X1, X4, X5, X6 |
| 12 | Advanced configuration | INSPECTED: tagged config file fields 1–82 with defaults; proxy password field 29 never saved | C | X4 |
| 13 | Accessibility and customization | PARTIAL: theme System / Dark / Light, interface size 90–150 %, 32 language files incl. Arabic, translation-override folder, native Wayland; screen-reader support not looked at | C | X4, X5 |
| 14 | Developer APIs and integrations | PARTIAL: local endpoints `/download`, `/media`, `/vid`, `/batch`, `/clear`, `/clear-tab`, `/tab-update`, `/show`, `/poll`, `/preview`, `/sync` (loopback only); headless CLI; no public API documentation | C, A | X1, X9 |
| 15 | Release-note-only features | PARTIAL: v9.0.10 release notes contain only "What's Changed" and a compare link (X14, D Low); no CHANGELOG file in the repository | D | X14 |
| 16 | Documentation, source code or testing discoveries | INSPECTED: §8 (licence change, Android legal docs without app source, client-identity impersonation option, HLS page hook rationale, SAMPLE-AES / ContentProtection refusal, yt-dlp / Deno installer with SHA-256 check, loopback request filter, memory-only proxy password) | C, A | X2–X11 |
| 17 | Release history | PARTIAL: 24 tags with commit dates for v9 (X13, C); release-page labels and dates D Low (X14); notes for 7.x / 8.x not read | C, D | X13, X14 |
| 18 | Developer documentation | PARTIAL: README build section (JDK 25, Maven, three modules listed), CONTRIBUTING licence and DCO sections, `docs/why-a-download-manager.md` exists (not read) | A | X1, X2 |

## Screen and setting inventory

| Screen or menu | Path to reach it | Items and options found (English labels, `en.txt`) | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Settings > General | Settings, page 1 | Behavior: Show progress window; Start downloads immediately; Overwrite existing files. Completion: Notify me with (Dialog / Notification / Nothing); Play a sound; Download finished sound; Download failed sound (WAV). Appearance: Theme (System / Dark / Light); Interface size; Download list (Classic / Modern); Language; Translation files (Open folder) | INSPECTED | C | X5 |
| Settings > Downloads | page 2 | Speed: Limit download speed ("Applies across all downloads at once"); Maximum speed KB/s; Simultaneous downloads. Connection: Connections per download; Retries on failure | INSPECTED | C | X5 |
| Settings > Folders | page 3 | Default locations: Download folder ("Where downloads without a category are saved (None)"); Temporary folder ("Video segments are downloaded here and then joined into the final file. Other downloads are written straight to their folder."); Categorize browser downloads automatically; File categories (Add, Edit, Delete, Reset to defaults) | INSPECTED | C | X5 |
| Category editor | Folders > Add / Edit category | Name; File types; Address matches ("checked against the download and the page address"); File name matches; Match Any rule / All rules; Color; Folder ("Changing the folder only affects new downloads") | INSPECTED | C | X5 |
| Settings > Browser | page 4 (key `SETTINGS_MONITORING`) | Supported browsers (install links; "Using other browsers?"); File types; Video types; Only detect videos larger than (max 100 MB); Detect subtitle files; Site exceptions: Blocked sites; Use the server's file timestamp; Reset to defaults | INSPECTED | C | X4, X5 |
| Settings > Network | page 5 | Proxy: No Proxy / HTTP Proxy / Socks Proxy; Host; Port; Username; Password. Timeouts: Read timeout (seconds). Security: Ignore certificate errors ("Skips certificate and hostname checks"), with a confirmation warning | INSPECTED | C | X5 |
| Settings > BitTorrent | page 6 | Session: Keep BitTorrent running while XDM is open. Connection: Use a fixed port; Port; Forward the port on the router (UPnP and NAT-PMP); Find peers through DHT; on the local network (LSD); through peer exchange; Encryption (Off / Prefer encrypted / Encrypted only); **Client identity**. Trackers: Add these trackers to new torrents (public torrents only). Speed: Limit torrent downloads / uploads. Seeding: Keep seeding; Stop at ratio; Stop after (minutes) | INSPECTED | C | X5, X7 |
| Settings > Advanced | page 7 | System: Launch at login; Keep the computer awake; Shut down when downloads finish; Native Wayland; Always use the built-in file chooser; Use IPv4 only; Log files (last five launches). Video detection: Skip repeated playlist requests; Use ffmpeg for muxing + path. Run commands after download: per-extension rules with placeholders; Run a command for all other files. Antivirus: Mark downloaded files as coming from the internet; Scan downloads with an antivirus; executable; parameter | INSPECTED | C | X5 |
| Download row menu | Right-click a row (Classic mode) | Open file; Open folder; Pause; Resume; Stop seeding / Start seeding; Refresh link; Schedule; Show progress; Retry failed files; Change folder...; Restart; Copy magnet link / Copy URL; Properties; Delete | INSPECTED | C | X6 |
| List keys | Download list | Ctrl/Cmd+A select all; Esc clear selection; Delete | INSPECTED | C | X6 |
| Tray menu (Windows) | Tray icon | Restore Window; Exit | INSPECTED | C | X6 |
| Scheduler | Row menu > Schedule | Download; Type One-time / Weekly; Date and Time; Repeat On (days); Stop the download at: Stop date / Stop time | INSPECTED | C | X6 |
| Batch download (links) | App menu > Batch download | "Enter the links to download, one per line"; only http / https accepted | INSPECTED | C | X6 |
| Properties | Row menu > Properties | File name; Folder; URL; Web page; Referer; Type; Size; Date; Status; Failed files; Files tab; Request headers; Verify checksum; Open containing folder; Open in browser | INSPECTED | C | X6 |
| Download complete | After a finish (Dialog mode) | Open file; Open folder; Don't show this again; Verify checksum; Drag to a folder to move the file | INSPECTED | C | X6 |
| Verify checksum | Complete window or Properties | Checksum URL or hash (sidecar `file.sha256`, folder `SHA256SUMS`, any URL, or the hash); Algorithm (Auto); Expected / Actual | INSPECTED | C | X6 |
| Add torrent | Open .torrent / link / magnet / info-hash | File selection; "Download in order" | PARTIAL (dialog layout not read) | C | X6 |
| Torrent window | Torrent row | Tabs General, Files (priority per file), Peers, Trackers ("Add trackers…" while running; never to a private torrent) | INSPECTED | C | X6 |
| Progress window | Row menu > Show progress | Segment table ("More") exists; contents not read | PARTIAL | C | X4 |
| New download / video download / stream dialogs | Captures | Quality and audio-track choice (README); not read | PARTIAL | A | X1 |
| Video download (yt-dlp) | Video download dialog | Use my own… yt-dlp / deno, or let XDM install them; extra arguments | PARTIAL | C | X4, X11 |
| Extension context menu | Right-click in Chrome | Download with XDM; Download Image with XDM; Download all with XDM…; Download selected links with XDM… | INSPECTED | C | X8 |
| Extension shortcut / badge | Alt+Shift+D; toolbar | "Grab all links for this page with XDM"; badge "!" when XDM older than 9.0.9 | INSPECTED | C | X8 |
| Headless CLI | `xdm-app --headless -o <folder> <url>` | `-q best|720p|audio`; HTTP, HLS, DASH and torrents | INSPECTED | A | X1 |
| Android app (not in repository) | — | Known from PRIVACY.md: in-app browser, ad-blocking lists, private tabs, per-site certificate exceptions, clipboard offer on app switch | NOT INVESTIGATED (no source, no build) | A (existence) | X3 |

## Sections

### 1. Application identity and developer
Xtreme Download Manager, github.com/subhra74/xdm; copyright holder "Subhra Das Gupta" (`xdm-core/NOTICE` line 2; `xdm-android/NOTICE` line 2) (X2, A). README: "XDM 9 is a ground-up rewrite" (line 90) and "As of 2026 XDM is being rebuilt and is in **active development**" (line 61) (X1, A). Kotlin on the JVM, Swing desktop app (FlatLaf) (README line 166) (X1).

### 2. Supported platforms
Windows (incl. ARM64), macOS (Apple Silicon and Intel), Linux with native Wayland (README lines 104–105) (X1, A). Chrome and Firefox extensions; README line 138 names Edge, Opera, Vivaldi, Brave (X1). **Android:** README lines 220–227 describe "the Android app itself ([`xdm-android`])", "The F-Droid build and the APKs on GitHub releases", and official store builds; `PRIVACY.md` line 4 lists "Windows, macOS, Linux and Android" and lines 66–108 describe the Android app (X1, X3, A). The folder `xdm-android/` holds only `NOTICE`, `TRADEMARK.md` and `branding/LICENSE.md`; no Android source or build file exists in the tree (no `AndroidManifest.xml` or Gradle file found). Commit 275e686 message: "Squashed from android-platform (8d56ff02): everything outside xdm-android, plus the xdm-android legal docs (NOTICE, TRADEMARK.md, branding/LICENSE.md). The Android app itself follows separately." The shared modules `xdm-capture` and `xdm-manager` are in the repository and named by CONTRIBUTING line 61 as "shared modules built into the Android app" (X2, C). No APK appears in the asset names WebFetch listed for v9.0.10 or 9.0.11 (X14, D Low).

### 3. Current version and research date
**Newest release: XDM 9.0.11.** Tag `9.0.11` → 80d9b2d (2026-11-15 20:28 +0530, "updated classlist and app version"), on master; `app-version.json` on master: `"currentVersion": "9.0.11"` (X12, X13, C). The 9.0.11 release page shows "XDM 9.0.11", "released this 15 Nov 21:08", "Latest", 13 installer names for macOS, Windows and Linux (X14, D Low). Previous: v9.0.10 → e002d24 (2026-11-12), page "released this 12 Nov 22:55", notes only "What's Changed" and a compare link (X14, D Low); v9.0.9 → 805ded0 (2026-11-01). The extension (3.6) requires app 9.0.9 or later (`app.js` line 34) (X8). Research date 2026-11-18. The Phase 2 review's "9.0.10 'Latest'" was true on 12–15 Nov only; see C6.

### 4. Official documentation and sources
README, PRIVACY.md, CONTRIBUTING.md, CODE_SIGNING_POLICY.md (not read), TRANSLATING.md (not read), `docs/why-a-download-manager.md` (not read), homepage xtremedownloadmanager.com (not read), issue tracker and r/xtremedownloadmanager (X1).

### 5. Complete feature inventory
The master (20:55) names XDM in **81 rows**: the 56 rows the first version re-checked, plus 16 `found_in` widenings and 8 staging rows S-0014…S-0021 that D-088(2)/(3) applied from the first version. All 81 were re-checked today against the clone.

**5a. The 56 rows of the first version**

| Feature ID | Feature | Tier | Today's result | Class | Evidence (at 9cbbbb3) |
|---|---|---|---|---|---|
| A-0001 | Multi-part segmented download | T0 | Confirmed; default 8 connections | A, C | README l.123; AppConfig l.438; Downloads page "Connections per download" |
| A-0094 | Hash of finished file | T0 | Confirmed (verify against expected hash) | A, C | README l.113–114; ChecksumPanel |
| A-0143 | Manual URL replacement | T0 | Confirmed (Refresh link) | C | DownloadRowMenu `MENU_REFRESH_LINK` |
| A-0011 | Direct-to-final-file writing | T1 | Confirmed; temporary folder only for video segments | A, C | README l.92–93; `en.txt` l.318 |
| A-0049 | Resume after crash / power cut | T1 | Confirmed | A | README l.127 |
| A-0092 | Disk-error safety | T1 | **Confirmed** (was not confirmed): "a full disk or a missing folder stops the download and keeps its progress" | A | README l.111–112 |
| A-0156 / A-0157 | HLS / MPEG-DASH | T0 | Confirmed | A, C | README l.94–95, 125; HlsParser, MpdParser |
| A-0238 | SOCKS5 proxy | T1 | Confirmed as "Socks Proxy"; version not stated | C | NetworkConfigPanel |
| A-0244 | Proxy authentication | T1 | Confirmed (Username / Password) | A, C | README l.132; NetworkConfigPanel |
| A-0285 | HTTP authentication schemes | T2 | Confirmed for server / proxy auth and NTLM; Kerberos not stated in README (code not searched) | A | README l.117, 132 |
| A-0292 | Built-in torrent client | T0 | Confirmed | A, C | README l.96–99; TorrentPanel |
| A-0293 | Add .torrent file / URL | T0 | **Confirmed** (was not confirmed) | A, C | README l.96 "open a `.torrent` file, a link to one, a magnet link or an info-hash"; `en.txt` l.564 |
| A-0306 | DHT | T0 | Confirmed (default on) | C | AppConfig l.491; `BT_DHT` |
| A-0327 | Protocol encryption | T0 | Confirmed: Off / Prefer encrypted / Encrypted only; default Off (0) | C | AppConfig l.493; TorrentPanel l.35 |
| A-0328 | UPnP / NAT-PMP | T0 | Confirmed: "UPnP and NAT-PMP" | C | `BT_PORT_MAPPING_SUB` |
| A-0347 | Sequential download | T0 | **Confirmed** (was not confirmed): "Download in order" in the add-torrent dialog | A, C | README l.97; AddTorrentDialog l.108; `en.txt` l.554 |
| A-0374 | Global up / down limits | T0 | Confirmed (torrent limits, separate from HTTP limit) | C | TorrentPanel |
| A-0381 / A-0382 | Share ratio / seeding time | T0 | Confirmed (1.0; 0 minutes = no limit) | C | AppConfig l.473–474 |
| A-0392 | Torrent statistics and peer views | T0 | **Confirmed** (was not confirmed): Peers and Trackers tabs, swarm and availability rows | C | TorrentWindow l.141–153; `en.txt` TW_* |
| A-0295 | Bare info-hash | T1 | **Confirmed** (was not confirmed) | A, C | README l.96; `en.txt` l.656 "magnet:?xt=urn:btih:… or an info-hash" |
| A-0315 | Edit trackers per torrent | T1 | **PARTIAL**: trackers can be *added* to a running, non-private torrent; no edit or remove found | C | TorrentWindow l.151; `en.txt` l.678–680 |
| A-0493 / A-0494 | Command-line switches / headless CLI | T2 | Confirmed | A | README l.106–108 |
| A-0522 | Multiple named queues | T1 | **Not confirmed — evidence against for v9:** `Queues.kt` is a stub whose `attachToQueue` body is empty; `QueueService.kt` holds only its package line; README's "queues" means waiting for a free slot ("The rest wait in the queue", `en.txt` `MSG_MAX_DOWNLOAD_SUB`) | C | X6 |
| A-0536 | Post-queue actions | T2 | Confirmed: "Shut down when downloads finish" | C | AdvancedConfigPanel |
| B-0006 / B-0007 | magnet handler / .torrent association | T0 | **Confirmed** (was not confirmed): README "XDM can be chosen as the app for magnet links and `.torrent` files"; Linux `MimeType=…x-scheme-handler/magnet;application/x-bittorrent;`; Windows `URLAssociations` magnet; macOS `CFBundleURLSchemes` magnet and `application/x-bittorrent` | A, C | README l.98–99; X12 |
| B-0029 | Background clipboard monitoring | T0 | **Not confirmed — evidence against for desktop v9:** no clipboard listener in `xdm-app` (grep for `FlavorListener`, `ClipboardMonitor`); the clipboard is read only on a menu action (`AppMenuHandler.kt` l.253–262). The Android edition offers a copied link "when you switch to the app" (PRIVACY.md) — that is B-0031, not B-0029 | C, A | X6, X3 |
| B-0063 | Multi-line link entry | T0 | **Confirmed** (was not confirmed): "Enter the links to download, one per line"; http / https only | C | BatchUrlDialog l.41; `en.txt` l.443 |
| B-0016 | Set as default BitTorrent client | T1 | **PARTIAL**: the installers register XDM as a handler; no in-app "make default" setting found on any of the seven settings pages | C | X12, X5 |
| B-0032 | Multi-link clipboard import | T1 | Confirmed | A | README l.131 |
| B-0048 | "Download all links" with filter | T1 | Confirmed | A, C | README l.129; extension `bulk-page` |
| B-0115 | Batch as one or per link | T1 | Confirmed (browser true / clipboard false) | C | AppConfig l.460–461 |
| B-0039 / B-0040 / B-0046 / B-0054 | Extension; automatic takeover; context menu; local port 8597 | T2 | Confirmed | A, C | README l.124, 145–146; X8 |
| B-0301 | Quality picker | T1 | Confirmed (GUI "a choice of quality and audio track"; CLI `-q`) | A | README l.94, 107 |
| B-0350 | Subtitles | T1 | Confirmed (WebVTT, SRT, TTML; save as SRT) | C | `LBL_DETECT_SUBTITLES_SUB`; AppConfig l.456–457 |
| B-0364 | Merge audio and video | T1 | Confirmed (built-in muxer; optional ffmpeg) | A, C | README l.94–95; Advanced "Use ffmpeg for muxing" |
| B-0388 | Adobe HDS | T2 | **Not confirmed — evidence against for v9:** no HDS downloader in `xdm-core`; `xdm-capture/VideoHelper.kt` l.294 says HDS fragments are "never offered as a plain HTTP video"; F4M appears only in the default video-extension list. v7/8 not read | C | X10 |
| B-0425 | DRM detection and refusal | T2 | **Confirmed** (was not confirmed): README "XDM does not support DRM-protected content and does not circumvent DRM or any other technical protection measure"; DASH: `if (root.getElementsByTagName("ContentProtection").length != 0) { throw MpdParserException("Encrypted manifest") }`; HLS: SAMPLE-AES / -CTR / -CENC rejected "(only full-segment AES-128)" | A, C | README l.247; MpdParser l.78–80; HlsParser l.173–181 |
| B-0486 | Social-media profile saver | T2 | Confirmed | A | README l.100–102, 128 |
| B-0501 | Verify against expected hash | T0 | Confirmed (hash, checksum URL or sidecar; Auto algorithm) | C | ChecksumPanel l.57, 97–98 |
| B-0502 | On-demand hash in details | T0 | **Not confirmed**: Properties offers "Verify checksum", which needs an expected hash or URL ("Enter a checksum URL or a hash."); no compute-and-show action found | C | PropertiesDialog l.295; ChecksumPanel `CS_ERR_INPUT` |
| B-0553 | Category rules by extension, URL pattern, site | T1 | **Confirmed** (was partial): File types, Address matches (download and page address), File name matches, Any / All | C | CategoryEditDialog l.95–149; AppConfig l.303–313 |
| B-0528 | Converter device presets | T2 | Not confirmed (nothing in v9 strings; v7/8 not read) | — | X5 |
| B-0562 / C-0395 | Antivirus scan hook | T2 | Confirmed (executable + parameter) | C | AdvancedConfigPanel |
| B-0590 | Scheduler start at a set time | T0 | Confirmed (one-time or weekly) | C | ScheduleWindow; DownloadScheduler l.1–16 |
| B-0646 | Shutdown when done | T2 | Confirmed for shut down; sleep / hibernate not offered | C | `MSG_HALT` |
| C-0299 | Change folder of existing download | T0 | Confirmed ("Change folder...") | C | DownloadRowMenu |
| C-0400 | Mark-of-the-Web / quarantine flag | T2 | Confirmed (default on) | A, C | README l.115–116; AppConfig l.459 |
| X-0025 | Android edition in the same repository | T1 | **PARTIAL** (was not confirmed): vendor docs describe the Android app, its F-Droid / GitHub APK builds and store builds; the shared engine and modules are in the repository; the app source is not ("follows separately") | A, C | README l.220–227; PRIVACY l.66–108; 275e686; CONTRIBUTING l.61 |

Totals (56): **confirmed 48, partial 3 (A-0315, B-0016, X-0025), not confirmed 5 (A-0522, B-0029, B-0388, B-0502, B-0528).** First version: 38 / 1 / 17.

**5b. The 25 rows added to the master from the first version (D-088), re-checked**

| Feature ID | Feature | Today's result | Class | Evidence |
|---|---|---|---|---|
| A-0065 | Max retries | Confirmed (5) | C | AppConfig l.439; "Retries on failure" |
| A-0077 | Read timeout | Confirmed (5–600 s) | C | AppConfig l.320–321; Network page |
| A-0137 | Server file time | Confirmed (off) | C | "Use the server's file timestamp"; AppConfig l.437 |
| A-0260 | Force IPv4 | Confirmed | C | "Use IPv4 only" |
| A-0310 | LSD | Confirmed (on) | C | AppConfig l.492; "Find peers on the local network" |
| A-0380 | Start / stop seeding | Confirmed | C | row menu |
| **A-0342** | Peer ID / client spoofing | Fact confirmed — **class (a), EXCLUDED, restricted or infeasible**; competitor fact only (§8, §23) | C | TorrentClients.kt l.13–18 |
| B-0047 | Download selected links | Confirmed | C | `app.js` l.705–706 |
| B-0051 | Blocked hosts | Confirmed | C | "Blocked sites" |
| B-0664 | Command hooks per extension | Confirmed (placeholders for full path, name, base name, extension, folder, folder name and download type) | C | CommandRuleSection l.51–213 |
| C-0166 | Per-event sounds | Confirmed (finished / failed WAV) | C | GeneralPanel |
| C-0207 / C-0208 | Themes | Confirmed (System / Dark / Light; default "dark" migrated to "system") | C | AppConfig l.375, 517–520 |
| C-0225 | UI scale | Confirmed (90, 100, 110, 125, 150) | C | AppConfig l.325 |
| C-0250 | Folder history | Confirmed (10) | C | AppConfig l.322 |
| C-0334 | Keep awake | Confirmed (default on) | C | AppConfig l.448 |
| C-0391 | Ignore certificate errors | Confirmed (default off; confirmation warning) | C | AppConfig l.453; `en.txt` l.280 |
| S-0014 | Skip duplicate stream manifests | Fact confirmed; **purpose stated by the vendor is anti-replay: "Helps with sites that reject repeated requests (HTTP 410)"** — **class (c), with counsel, by Board ruling D-091(2)** (with S-0021; see §23; P-04 decided) | C | `en.txt` l.361 |
| S-0015 | Minimum media size threshold | Confirmed (1024 KB; Settings in MB, max 100) | C | AppConfig l.373, 318 |
| S-0016 | External yt-dlp integration | Fact confirmed but **row text wrong**: XDM installs yt-dlp and Deno on request from their GitHub releases (SHA-256 checked) or uses the user's own copies; Deno is passed to yt-dlp as `--js-runtimes deno:<path>` — the JS-challenge runtime that ADJ-001 records as B-0278, class (a) | C | ToolInstaller header; YtDlp.kt l.120–124; `en.txt` l.697 |
| S-0017 | Proxy password memory-only | Confirmed | C | AppConfig l.211–212, 445–446; l.507–510 deletes old-format configs "because older builds saved the proxy password in it" |
| S-0018 | Retry only failed items of a batch | Confirmed ("Retry failed files") | C | DownloadRowMenu l.66 |
| S-0019 | Extension ↔ app version handshake | Confirmed (`MIN_XDM_VERSION` "9.0.9"; badge "!") | C | `app.js` l.34–50, 453 |
| S-0020 | Browser shortcut to grab all links | Confirmed (Alt+Shift+D) | C | `manifest.json` l.28–34 |
| S-0021 | HLS playlist capture by injected page hook | Fact confirmed — **class (c), legal review required before scheduling** (§8, §23; N-07) | C | `hls-hook.js` l.3–17; `app.js` l.15–28 |
| — | (S-0016 / S-0021 / S-0014 changes were proposals P-02…P-04; D-091(2) has ruled on all three — see P-02…P-04 below) | | | |

Totals (25): confirmed 25 as facts; 1 class (a) (A-0342), 2 class (c) with counsel (S-0021, S-0014; D-091(2)), 1 row text to correct (S-0016).

### 6. Advanced features
HLS / DASH muxed to MP4 without ffmpeg, subtitle to SRT (README l.94–95); social-profile bulk saver (README l.100–102); torrent client with file selection, in-order download, per-file priority, peers / trackers views (X6); per-extension post-download command rules with placeholders (X5); optional yt-dlp "Video download" that only resolves formats ("nothing is downloaded by yt-dlp. XDM downloads the formats with its own engine. No browser cookies are passed and the user's yt-dlp config is ignored", `YtDlp.kt`) (X11); checksum verification from a sidecar file, a `SHA256SUMS` manifest, any URL or a pasted hash (`ChecksumPanel.kt` l.57) (X6).

### 7. Small features and settings
Minimum video size (1024 KB); subtitle detection; "Save as MP4 where possible" remembered per capture; blocked hosts; batch-as-one default differs by source (browser true, clipboard false); folder history 10; "None" category memory; finish / fail sounds with custom WAV; interface size; Classic / Modern list; translation-override folder; logs of the last five launches; force IPv4 (X4, X5).

### 8. Hidden or less obvious capabilities
- **Licence change inside the 9.x line** (X2): `xdm-core/NOTICE` lines 4–10: "From the first release after 9.0.9, xdm-core is licensed under the GNU General Public License version 3 or later … with the additional terms and the "Exception for official Android store builds" in xdm-android/NOTICE. Versions up to and including 9.0.9 were released under the Apache License 2.0. Those released versions remain available under that license." Commit 275e686 (2026-11-08) deleted `xdm-core/LICENSE` (Apache-2.0, added by c48d83c on 2026-10-24); 225 of 229 Kotlin / Java files under `xdm-core/src` carry `SPDX-License-Identifier: GPL-3.0-or-later WITH AdditionRef-XDM-Android-Official-Store-Builds` (0 carry an Apache identifier).
- **Client identity (A-0342)** (X7): `TorrentClients.kt` offers "libtorrent" (default), "XDM <version>", "qBittorrent 5.1.3" (peer-ID prefix `-qB…`, UA `qBittorrent/5.1.3`) and "Deluge 2.2.0" (`Deluge/2.2.0 libtorrent/2.0.11`). The vendor's own label: "What peers and trackers see. Some private trackers ban clients that report another client: keep libtorrent unless a tracker asks otherwise" (`en.txt` l.667). Reporting another client's identity is class (a) under `Circumvention_Exclusions.md` row A-0342 (EXCLUDED; restricted or infeasible). Recorded as a competitor fact only.
- **HLS page hook (S-0021)** (X8): `hls-hook.js` lines 3–9: "Runs in the page's own JavaScript world, in every frame, from document_start … Players load HLS playlists with fetch() or XMLHttpRequest, and webRequest never shows the extension a response body. Some CDNs sign a playlist link for a single request, so when XDM fetches it again it gets a 403 and never learns the resolutions a master playlist lists. This hands the text the player received to hls-relay.js…". It replaces `window.fetch` and wraps `XMLHttpRequest` in the page (l.105–107 and l.138; line numbers corrected 2026-11-19, IR-06 R-04) and is registered for every page except the blocked sites (`app.js` l.15–28). Class (c), see §23.
- **YouTube block in the extension** (X8): `blocked-sites.js` lines 4–11: "The Chrome Web Store does not allow extensions that download from YouTube, so the extension stays out of it entirely: no video capture, no bulk picker, no download or context-menu handover … this list is not configurable: it is part of what the store reviewed." Domains youtube.com, youtu.be, youtube-nocookie.com, youtubekids.com, ytimg.com.
- **DRM refusal in the engine** (X10): DASH manifests with any `ContentProtection` element are rejected ("Encrypted manifest"); HLS supports only "Full-segment AES-128 with a clear (identity) key — the only encryption we support"; SAMPLE-AES variants throw "SAMPLE-AES encryption is not supported (only full-segment AES-128)".
- **Proxy password never saved** (X4): AppConfig l.211–212 "29 is unused: the proxy password is never saved"; l.445 "Kept in memory only: [save] never writes it".
- **Loopback request filter** (X9): server binds `127.0.0.1:8597` only and rejects non-loopback connections (`HttpServer.kt` l.85–86); `BrowserIntegration.kt` l.244–259: any `Origin` that is not a browser-extension scheme is refused, state-changing paths accept only POST, and only the loopback `Host` names are accepted (DNS-rebinding guard). No shared token was found in `connector.js` (only the header `X-XDM-Extension`).
- **Tool installer** (X11): "Every file is checked against the SHA-256 GitHub publishes for the asset and, where the release has one, its checksum file. The new binary is started once (`--version`) before it replaces the old one." On macOS a quarantine attribute on the tools is removed; on Windows the `Zone.Identifier` stream is left (header comment).
- Tagged binary config file with field numbers never reused (AppConfig l.211).

### 9. Download engine technologies
`xdm-core`: "Download engine (HTTP, HLS, DASH, batch), no UI dependencies, JDK 8 compatible" (README l.165) (X1, A). Built-in MP4 muxer; optional ffmpeg muxer. Torrent engine: libtorrent (default client identity "libtorrent", `TorrentClients.kt` l.11; release workflow "fetch the pinned torrent library", v9.0.10 tag message) (X7, X13). Read timeout default `CoreConfig.DEFAULT_READ_TIMEOUT_SECONDS` (value not read). **Licence of the engine as of 9.0.10 and later: GPL-3.0-or-later with additional terms (§8).**

### 10. Supported protocols and file types
HTTP(S); HLS (clear AES-128 only); MPEG-DASH (unprotected only); BitTorrent: .torrent file or link, magnet, bare info-hash; subtitles WebVTT, SRT, TTML; output MP4 (or TS kept as `.ts`) (X1, X4, X10). FTP: no FTP option, label or string in v9 (`en.txt` searched) — UNKNOWN in the engine, not offered in the UI. Default capture list: 53 extensions (AppConfig l.426–431).

### 11. Browser integrations
MV3 "XDM Integration Module" 3.6, "Works with XDM 9.0 and higher", Chrome 103+; permissions downloads, cookies, webRequest, storage, contextMenus, alarms, scripting; host permission `*://*/*` (`manifest.json`) (X8). Hand-off via `downloads.onDeterminingFilename` (`app.js` l.196, 311). Transport: plain HTTP to `127.0.0.1:8597`, header `X-XDM-Extension: chrome/<version>`, long poll, at most one connect attempt per 5 s (`connector.js` l.4–29) (X8). Server-side guards in §8. Firefox extension present (`browser-extension/firefox-extension/`, not read).

### 12. Automation capabilities
Per-download scheduler (one-time or weekly with stop time); shut down when downloads finish; per-extension command rules with placeholders and a catch-all command; antivirus command; headless CLI alongside the app; launch at login (X1, X5, X6).

### 13. User interface and customization
Swing + FlatLaf; System / Dark / Light; interface size 90–150 %; Classic / Modern list; 32 language files incl. Arabic (`lang/ar.txt`, 432 lines vs 717 in `en.txt` — partial translation); translation files folder; native Wayland (X4, X5).

### 14. Performance characteristics
No measurements. Defaults: 8 connections per download, 3 simultaneous downloads, speed limit off (100 KB/s when on) (X4). README "speeds up downloads by splitting them across multiple connections" (l.52) is a vendor claim; §9c: no speed claim adopted.

### 15. Security and privacy (six essential considerations only)

| Consideration | What XDM visibly does / states | Class | Source |
|---|---|---|---|
| Secure credential storage | Proxy password memory-only; old-format configs deleted because older builds saved it; server credentials storage not read | C | X4 |
| Safe network connections | Certificate and hostname checks on by default; "Ignore certificate errors" shows a warning before turning off. Android app (docs only): per-site certificate exceptions with fingerprint, reviewable in Settings | C, A | X4, X5, X3 |
| Authentication compatibility | Server and proxy authentication; NTLM | A | X1 |
| Basic data protection | "no accounts, analytics or tracking" (README l.213; PRIVACY summary); loopback-only integration server with Origin / Host / POST checks; update check sends a plain request to `api.github.com` | A, C | X1, X3, X9 |
| File integrity verification | Verify checksum (sidecar, manifest, URL or hash); tool installer checks SHA-256 | C | X6, X11 |
| Safe archive extraction | No extraction feature | — | X5 |

Recorded as facts only, not researched (§25): antivirus hook; Mark-of-the-Web / quarantine marking (default on); removal of the macOS quarantine attribute from installed tools; code signing via SignPath (README l.208).

### 16. Offline capabilities
Local app, no account; downloads need network (X1, X3).

### 17. Limitations
No named queues (stub only); no export or settings backup; no FTP in v9; YouTube excluded from the extension; DRM-protected streams refused; Android app source not public yet; README warns contributors to "hold off on code contributions" during the rewrite (l.68–72) (X1, X6).

### 18. Missing features
Named queues, list / settings export, on-demand hash display, archive extraction, RSS, remote control for third parties beyond the loopback extension endpoints (X5, X6, X9).

### 19. Pricing and licensing
Free (README l.217). Licences (X2, A, read verbatim):

| Part | Licence | Source |
|---|---|---|
| Whole project | GNU GPL v3 (root `LICENSE`); "XDM 8 and earlier were released under GPL v2" | README l.217–218 |
| `xdm-core` up to and including 9.0.9 | Apache License 2.0 (those released versions stay available under it) | `xdm-core/NOTICE` l.9–10; tree at v9.0.9 |
| `xdm-core` from the first release after 9.0.9 (i.e. 9.0.10, 9.0.11) | GPL-3.0-or-later with the additional terms and the "Exception for official Android store builds" in `xdm-android/NOTICE` | `xdm-core/NOTICE` l.4–7; SPDX headers |
| `xdm-android/`, `xdm-capture`, `xdm-manager` | Same as `xdm-core` (new) | CONTRIBUTING l.61 |
| `xdm-app`, browser extensions | GPL v3 | README l.229–230; CONTRIBUTING l.62 |
| Branding (logo, icons, store graphics) | Not GPL; "All rights reserved" licence in `branding/LICENSE.md` | `xdm-android/NOTICE` l.86–90 |

Additional terms (`xdm-android/NOTICE` l.16–50): no trademark rights; a modified version must change name, icon and app ID (not starting `com.xtremedownloadmanager`); keep NOTICE and the About-screen credit. The store-build exception is granted "only to the copyright holder and to parties the copyright holder authorizes in writing" (l.67–69). CONTRIBUTING l.137–139: code copied into the shared modules must be under a permissive licence. Payment and monetization not researched (D-040).

### 20. Strengths and weaknesses
Strengths: ffmpeg-free stream muxing; strict DRM refusal in the engine; memory-only proxy password; hardened loopback hand-off (Origin, Host, POST-only); checksum verification from sidecars and manifests; tool installer with SHA-256 checks; clear licence history. Weaknesses: rapid rewrite (releases days apart); no named queues or export; Android app not yet public in source; engine no longer permissively licensed.

### 21. Features worth adopting
Duplicate-manifest skip only if counsel's written opinion allows it (S-0014 class (c), D-091(2), D-089; §23); minimum-size threshold for the sniffer; retry only the failed items of a batch; batch-as-one default by source; memory-only proxy password; extension / app version handshake; checksum verification that accepts a sidecar URL, a manifest or a pasted hash; refusal of `ContentProtection` / SAMPLE-AES as a model for our §23 DRM refusal; loopback request filter design (Origin, Host, POST-only) for any local endpoint; external-tool installer that verifies SHA-256 and test-runs the binary before replacing it.

### 22. Features worth improving
Command rules → Android share / intent actions; checksum UI → offer the sidecar automatically when the page links one; the Android app's per-site certificate exception (docs only) is the better pattern than a global "ignore certificate errors" switch (§24).

### 23. Features not worth implementing
- **Client identity choice that reports another client (A-0342)** — **restricted or infeasible; class (a) EXCLUDED** per `Circumvention_Exclusions.md` row A-0342 and D-082(2). Only the product's own identity may be sent.
- **HLS playlist capture by an injected page hook (S-0021)** — **class (c), held for Team P and counsel; not scheduled (D-089).** The vendor states the hook exists because "Some CDNs sign a playlist link for a single request". This is the same question DSK-221 §8 refers as class (c) ("one-time URLs", "manifest hooking", T-K-02): observing what the page itself loads is ordinary sniffing, while overriding page built-ins to recover a single-use resource may defeat a protection. The first version called it "worth adopting" without a class; withdrawn.
- **Skip repeated playlist requests (S-0014)** — **class (c), with counsel; not scheduled until counsel's written opinion (Board ruling D-091(2), D-089)**: the vendor's stated purpose is "sites that reject repeated requests (HTTP 410)".
- **Deno / JS runtime for yt-dlp (part of S-0016)** — the runtime serves yt-dlp's JavaScript challenge solving, B-0278, class (a) EXCLUDED (ADJ-001; ADR-010; D-089 spike wording). Competitor fact only.
- Native Wayland / Swing chooser toggles (desktop only); antivirus executable hook (no exec on Android; malware judgement DEFERRED, D-083(1)).

### 24. Technical feasibility on Android
Muxing HLS / DASH to MP4 without ffmpeg is feasible with platform `MediaMuxer` (team3 §4, D). Extension hand-off has no Android equivalent: share / VIEW intents and the in-app WebView (ADR-008). **Engine reuse: withdrawn.** The first version suggested studying `xdm-core` "as a reference engine … Apache-2.0"; that is wrong for every release after 9.0.9. Under licence strategy (b) (D-076) the closed core cannot take GPL-3.0 code, and the Android-store exception is personal to the copyright holder (`xdm-android/NOTICE` l.67–69). The Apache-2.0 snapshot of `xdm-core` at v9.0.9 (805ded0) remains available under Apache-2.0; whether to study or reuse that snapshot is for counsel and the Engine_Embedding_Table owner (P-05). Design ideas (not code) remain usable. The vendor's Android app (docs only) has the same shape as ours — WebView browser, ad-blocking lists, private tabs, foreground service, `Download/XDM` folder — and is a direct competitor once published (X3).

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution |
|---|---|---|---|---|
| C1 | Licence of `xdm-core` | First version / Board B: Apache-2.0 (S4 summarised, "no version limit") | `xdm-core/NOTICE`, SPDX headers, tree at v9.0.9 vs v9.0.10 (X2) | **Resolved**: Apache-2.0 up to and including 9.0.9; GPL-3.0-or-later with additional terms from the first release after 9.0.9. The repository sidebar "GPL-2.0" seen by the first version (S5) is not supported by the root `LICENSE` (GPL v3 since 8498fc5); left as a stale or mis-read page |
| C2 | Android module | First version: "not mentioned in README; not seen" | README l.220–227; PRIVACY l.66–108; `xdm-android/` (legal files only); 275e686 message | **Resolved**: Android edition exists in vendor documentation; its source is not in the repository yet; shared modules are |
| C3 | Temp files vs "write straight to final file" | README l.92 | `tempFolder` setting | **Resolved**: "Video segments are downloaded here and then joined into the final file. Other downloads are written straight to their folder." (`en.txt` l.318) |
| C4 | YouTube / DRM | First version: README has no statement | README l.246–247; `blocked-sites.js`; MpdParser / HlsParser | **Resolved**: both statements present; engine enforces DRM refusal; extension blocks YouTube. Note: the desktop app's yt-dlp "Video download" takes any page URL and no YouTube block was found in `xdm-app` (not searched exhaustively) — T-D4-07 |
| C5 | Repository page | First version: page showed `app`, `docs`, 497 commits, no releases | Clone: modules `xdm-core`, `xdm-capture`, `xdm-manager`, `xdm-app`, `browser-extension`, `xdm-android`; 24 tags | **Resolved**: the summarised page was stale or condensed; superseded by the clone |
| C6 | Current release | IR-05 (fetched ~evening 18 Nov): v9.0.10 "Latest"; release list page (WebFetch today): 7.2.11 "Latest", no v9 release | Tag 9.0.11 on master (2026-11-15); `app-version.json` 9.0.11; 9.0.11 page "Latest" (WebFetch today) | **9.0.11 taken as current** (two class C facts plus one D). The pages that WebFetch returns are inconsistent with each other (both v9.0.10 and 9.0.11 pages say "Latest"), so every release-page label stays D Low |
| C7 | Number of settings pages | `SettingsWindow.kt` l.51 comment "Six pages" | Same file l.77–84: seven pages | Seven (the list is what runs); comment stale |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-D4-01 | Closed: licence files read (X2) | — |
| T-D4-02 | Closed: full tree read in the clone (Android source absent) | — |
| T-D4-03 | Closed: all seven settings pages read with labels | — |
| T-D4-04 | Closed: `connector.js` (no token) and server filter read | — |
| T-D4-05 | Partly closed: scheduler and properties read; `NewDownloadWindow.kt`, `NewVideoDownloadWindow.kt`, `StreamDownloadDialog.kt`, `ProgressWindow.kt` not read | None |
| T-D4-06 | Release notes of 7.x / 8.x and release-page labels read verbatim (needs API or raw page access) | None |
| T-D4-07 | Does the desktop "Video download" (yt-dlp) refuse YouTube URLs as the extension does? Search `xdm-app` and `xdm-capture` fully | None |
| T-D4-08 | When the Android app source is published: re-audit it (minSdk, WebView use, ad-block engine, certificate-exception store) — it is a direct Android competitor | None (source reading) |
| T-D4-09 | FTP in `xdm-core` (engine read) | None |

No question maps to DT-001…DT-004 (desktop product; Android app not yet public).

## Proposed changes (not applied; for the Phase 4 owner, Team P and the Engine_Embedding_Table owner)

| # | Target | Proposed change | Evidence | Class |
|---|---|---|---|---|
| P-01 | A-0342 | Keep XDM in `found_in` as a competitor fact; the row stays EXCLUDED (class (a)); add the evidence "XDM 9: qBittorrent 5.1.3 and Deluge 2.2.0 identities offered" to the notes | X7 | C |
| P-02 | S-0016 wording | Replace "External yt-dlp integration with user-set yt-dlp, ffmpeg and Deno paths and extra arguments" by "Optional external format resolver (yt-dlp) installed on request from its official release with SHA-256 check, or a user-chosen copy; the app downloads the resolved formats with its own engine". Record the Deno / JS-runtime part as a fact under B-0278 (class (a)), not as part of this row | X11 | C |
| P-03 | S-0021 | Set scope_status "IN SCOPE — LEGAL REVIEW REQUIRED BEFORE SCHEDULING" (class (c)), with the DSK-221 one-time-URL / manifest-hooking question (T-K-02); add a line to `Circumvention_Exclusions.md` class (c) (Team P owns that file) | X8 | C |
| P-04 | S-0014 | **Decided by D-091(2): class (c), with counsel** (applied in `Circumvention_Exclusions.md`); nothing left to propose (vendor purpose: sites that reject repeated playlist requests, HTTP 410) | `en.txt` l.361 | C |
| P-05 | Engine_Embedding_Table / ADR-002 notes | Record: `xdm-core` ≥ 9.0.10 is GPL-3.0-or-later + additional terms (not reusable in the closed core); the v9.0.9 Apache-2.0 snapshot (805ded0) is a counsel question, not a recommendation | X2 | A, C |
| P-06 | B-0029 | Remove XDM from `found_in` for v9, or label it "XDM v7/8 (not re-read)" | X6 | C |
| P-07 | A-0522 | Same as P-06 (stub only in v9) | X6 | C |
| P-08 | B-0502 | Remove XDM (verification needs an expected hash); XDM stays in A-0094 / B-0501 | X6 | C |
| P-09 | B-0388, B-0528 | Label "XDM v7/8 legacy (not read); absent in v9" | X5, X10 | C |
| P-10 | X-0025 | Reword "XDM 9 keeps an xdm-android module in the same repository that shares the engine" to "XDM 9's Android app shares the engine and capture / manager modules kept in the same repository; the app source itself is not yet published (2026-11-18)" | X1, X2 | A, C |
| P-11 | `found_in` additions (widenings) | B-0593 Start and stop times (scheduler stop time); B-0595 One-time or recurring schedule; A-0300 Private torrents (trackers not added, DHT not used); A-0314 Multi-tracker tiers ("a blank line starts the next tier"); B-0505 Sidecar / manifest checksum compare; B-0357 HLS AES-128 clear key (class (b) boundary applies); ODM-0859 Select files (torrent); B-0031 Clipboard check when the app comes to the foreground — **XDM for Android, class A (docs only)** | X5, X6, X10, X3 | C (A for B-0031) |
| P-12 | New rows | **N9** Loopback integration endpoint that refuses web-page origins, non-loopback Host names and state-changing GETs (C6 / §24 basic data protection) — X9, C. **N10** External helper-tool installer that checks SHA-256 against the publisher's digest and test-runs the binary before replacing the old one (§24 file integrity) — X11, C. **N11** Per-site certificate exception with fingerprint, reviewable and removable in Settings (Android, docs only) — X3, A; check against ADM-0399 first | X3, X9, X11 | C / A |
| P-13 | Registry DSK-004 | `current_version` 9.0.11 (2026-11-15, tag 80d9b2d); licence "GPL-3.0 (app); xdm-core Apache-2.0 ≤ 9.0.9, GPL-3.0-or-later + additional terms after"; platforms add "Android (announced; source not yet public)" | X2, X12, X13 | C, A |
| P-14 | SRC registry | Two new entries (see Sources) | — | — |

## Master rows citing XDM that could not be confirmed

Five: A-0522, B-0029, B-0388, B-0502, B-0528 (not confirmed; for A-0522, B-0029, B-0388 the v9 source points against them). Three partial: A-0315, B-0016, X-0025. They stay in the master (D-087) at their import class; `Unverified_Findings.csv` lines 1039–1056 should be updated: **close** A-0092, A-0293, A-0347, A-0392, A-0295, B-0006, B-0007, B-0063, B-0425, B-0553 (now confirmed, class A / C); **change to partly confirmed** A-0315, B-0016, X-0025; **keep** the five above with the P-06…P-09 notes. Lines 61, 571, 624, 1008 (class F lines for A-0295, B-0388, B-0528, X-0025) cite this dossier's old line numbers; A-0295 and X-0025 now have admissible XDM evidence.

## Coverage statement

Checklist lines inspected: **9/18** (2, 3, 4, 6, 7, 8, 10, 12, 16); PARTIAL 9 (1, 5, 9, 11, 13, 14, 15, 17, 18); NOT INVESTIGATED 0 · Features by evidence class (81 master rows naming XDM, master 20:55): confirmed 73 (A / C), partial 3, not confirmed 5; of the 73, one is class (a) EXCLUDED (A-0342) and two are class (c) with counsel (S-0021, S-0014; D-091(2)) · Tier 1 verification file: no XDM rows (NOT CHECKED) · Proposed changes: 14 (P-01…P-14), incl. 3 new rows (N9–N11) and 8 widenings · Open questions: 5 (T-D4-05…09) · Release-page facts: class D Low only

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-05 (independent) | 2026-11-18 | First version REJECTED — FURTHER WORK REQUIRED | N-01 (release, licence, README statements, Android module), N-02 (summarised reads as C / A), N-05 (no Verifier), N-07 (A-0342, HLS hook) |
| VR-B2 (Verifier, correction round, not the original author) | 2026-11-18 | Redone from a read-only clone; all cited files read verbatim; N-01, N-02, N-05, N-07 addressed | Release-page labels remain D Low (no raw access); Android app not auditable; re-check by a reviewer other than B-T1 and VR-B2 still needed |

Verifier: VR-B2 (correction round, not the original author)

## Correction log (VR-B2, 2026-11-18)

| # | Finding | Action |
|---|---|---|
| 1 | N-01 release status | §3 rewritten: XDM 9 is released; newest 9.0.11 (tag + `app-version.json`, C); v9.0.10 previous; conflict C6 records the inconsistent release pages |
| 2 | N-01 licence | §8, §19, §24, C1 rewritten from `xdm-core/NOTICE`, `xdm-android/NOTICE`, CONTRIBUTING, git history (c48d83c, 275e686) and the trees at v9.0.9 / v9.0.10; Apache reuse suggestion withdrawn (P-05) |
| 3 | N-01 README YouTube / DRM (B-0425) | Quoted verbatim (README l.246–247); engine refusal code added; B-0425 confirmed |
| 4 | N-01 Android module (X-0025) | `xdm-android/` read: legal files only; README and PRIVACY describe the app; X-0025 PARTIAL with rewording P-10 |
| 5 | N-02 method | Every claim re-read from the clone; release pages downgraded to D Low; evidence-class rule rewritten |
| 6 | N-05 Verifier | Verifier named: VR-B2 |
| 7 | N-07 (1) A-0342 | Named class (a) EXCLUDED, restricted or infeasible (§8, §23, P-01); "low value" wording removed |
| 8 | N-07 (2) HLS page hook | Class (c), held for Team P, consistent with DSK-221 (§23, P-03); removed from §21 |
| 9 | Not in the review: S-0014 purpose | Same class (c) referral proposed (P-04) |
| 10 | Not in the review: S-0016 wording, Deno | Row text corrected (P-02); Deno linked to B-0278 class (a) |
| 11 | Not in the review: 18 unconfirmed rows re-tested | 10 confirmed, 3 partial, 5 not confirmed; `Unverified_Findings.csv` update listed |
| 12 | Not in the review: the 25 rows D-088 added from this dossier | All re-checked against the clone |
| 13 | Checklist | Lines 2, 4, 6, 8, 10 → INSPECTED with contents read; line 9 NOT INVESTIGATED → PARTIAL; line 15 class A → D; line 17 now C (tags) + D |
| 14 | Conflicts C3, C5 | Resolved from the clone; C7 added |
| 15 | IR-06 R-02 (VR-D1, 2026-11-19, D-092(3)) | S-0014 wording brought into line with Board ruling D-091(2): class (c), with counsel (§5b row, §5b note row and totals, §22, §23, P-04, coverage). No status changed |
| 16 | IR-06 R-04 (VR-D1, 2026-11-19, D-092(3)) | §8 `hls-hook.js` line numbers corrected from "l.46–48, 79" to l.105–107 (`window.fetch`) and l.138 (`XMLHttpRequest.prototype`), checked in clone 9cbbbb3 |

## Changes against the previous version (B-T1, 19:54)

| Area | Previous | Now |
|---|---|---|
| Method | Raw pages via WebFetch (summarised), truncated tree | Read-only clone at 9cbbbb3, verbatim |
| Current version | "XDM 9 has no published release; latest 7.2.11" | 9.0.11 (2026-11-15); 9.0.10 (2026-11-12); 9.0.9 (2026-11-01) |
| `xdm-core` licence | Apache-2.0, "could be studied as a reference engine" | Apache-2.0 only ≤ 9.0.9; GPL-3.0-or-later + terms after; reuse withdrawn |
| README YouTube / DRM | "no such statement" | Present (l.246–247); B-0425 confirmed |
| Android | "not mentioned; not seen" | Documented by vendor; legal folder only; source "follows separately" |
| A-0342 | "low value" | Class (a) EXCLUDED |
| HLS page hook (N8 → S-0021) | "worth adopting", no class | Class (c), held for counsel |
| Settings pages | 1 of 7 read panel by panel; key-to-page mapping inferred | 7 of 7 read with labels; page 4 is labelled "Browser" |
| Rows confirmed (of 56) | 38 | 48 (+3 partial) |
| Checklist INSPECTED | 4 (3, 7, 12, 16) | 9 (2, 3, 4, 6, 7, 8, 10, 12, 16) |
| Proposed rows | N1–N8 (since accepted as S-0014…S-0021) | P-01…P-14: corrections to S-0014, S-0016, S-0021; 3 new rows N9–N11; 8 widenings |
| Verifier | "Team K (not yet assigned)" | VR-B2 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Header Verifier changed from "VR-B2 (correction round, not the original author)" to "IR-06 (Verifier of record, D-092(1))"; VR-B2 kept as the correction-round author. Final_Independent_Review_3.md §1 item 7 (R-01) | Header line |
