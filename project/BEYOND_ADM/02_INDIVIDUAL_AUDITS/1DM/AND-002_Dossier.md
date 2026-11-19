# Application Dossier — 1DM / 1DM+ (and 1DM Lite)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module) |
| Owner role | Audit teams (Deliverables Map row 3); this dossier: Team A, Phase 2 audit team (Teams A and B) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); **all APK-based content is provisional (repackaged source, D-079(5))**; the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `team2_idm_1dm.md` Part B, B3, C, D (SRC-00048); `onedm_android_apk.md` (SRC-00038) and `onedm_apk_delta.csv` 1,369 rows; `onedm_corrections.csv`; `board_A_review.md` §2.2, §3, §4, §6 (SRC-00026); 1DM rows of `/home/claude/out/baseline_master.csv` (1,242 rows); import `Feature_Traceability_import.csv` (evidence-class counts); DT-002, DT-004; Google Play 1DM listing and vendor 1DM+ changelog re-read 2026-11-18 (SRC-00471, SRC-00566). |
| Limits | **All APK evidence comes from a third-party repackaged copy of 1DM+ 20.0** (signing file `META-INF/BALA.RSA`; repackager strings LITEAPKS, liteapks.com, update.9mod.com; source SRC-00010). It is not the developer's build: gates may be unlocked and code may be altered. The genuine app has not been examined (DT-002 open). Nothing was installed or run. `Tier1_Evidence_Verification.csv` (relabelled under D-079 on 2026-11-18) is summarised in its own section near the end. No security testing (§25). Prices recorded as facts only. |


> ⚠ **REPACKAGED SOURCE — Board ruling D-079(5) applies to this whole dossier.** Every APK finding below comes from a third-party repackaged ("Premium") copy of 1DM+ 20.0 (file `1DM_v20_0__Premium_.apk`, signing file `META-INF/BALA.RSA`, LITEAPKS / 9mod strings; SRC-00010), not from the developer's build. Under D-079(5) this evidence is **class D, confidence Low, flagged "repackaged source"**; it **counts toward no verified, T0 or T1 status** and **schedules no release item** until it is confirmed on the genuine app (DT-002 or a genuine APK). The 759 R2 rows that rest on it only are **held** (`13_ROADMAP/Development_Roadmap.md`). In the 18:27 master list, 775 rows (all T1) name only the 1DM+ APK and are affected. Vendor sources (apps2sd.info changelog and FAQ) are not affected and keep class A; Play listings are class E (D-079(4)). **Admissibility is ruled — D-082(1):** under Research_Standards §8 a third-party repackaged ("cracked") APK is **not an admissible source of evidence**; it may be used only as a pointer to what to check on the genuine app. The 1DM+ rows keep the D-079(5) label, count toward nothing, and the only remedy is the genuine app (DT-002 on the Play version, or a genuine APK). No further cracked copies are to be requested or accepted (D-082(1)); every count of verified or baseline rows excludes this evidence (D-088(5)).

## ملخص بالعربية

(تصحيح 2026-11-18، قرار المجلس D-079(5): كل أدلة الـ APK هنا من نسخة معاد تغليفها (Premium) — فئة D بثقة منخفضة، موسومة «مصدر معاد تغليفه»، لا تُحتسب لأي حالة «مؤكَّد» أو T0/T1 ولا تُجدول أي بند إصدار حتى تُؤكَّد على التطبيق الأصلي (DT-002)؛ والـ 759 سطراً في R2 موقوفة. أرقام الدمج الصحيحة: 578 مطابق، 778 جديد، 13 ضجيج.)

هذا ملف التدقيق الكامل لعائلة 1DM (النسخة المجانية 1DM، والمدفوعة 1DM+، و1DM Lite المتوقفة). أهم تحفّظ: كل ما قُرئ من ملف APK جاء من **نسخة معدّلة أعاد تغليفها طرف ثالث** (توقيع BALA.RSA وسلاسل LITEAPKS)، وليست نسخة المطوّر الأصلية، لذلك يجب تأكيدها على التطبيق الأصلي من Google Play عبر طلب الاختبار DT-002. تحتوي النسخة على 1,369 عنصراً من الإعدادات والقوائم والحوارات، وهي أغنى بكثير من ADM: متصفح كامل مع مانع إعلانات من نوع uBlock وسكربتات مستخدم ومدير كلمات مرور وترجمة وDNS مخصص ومشغل فيديو عائم، ونسخ احتياطي إلى Google Drive وDropbox. المحركات: محرك تحميل خاص مبني على مكتبة aspsine مع OkHttp 5.3.2، ومحرك تورنت jlibtorrent، وffmpeg-kit للدمج والتحويل، ومتصفح Lightning على WebView. الحدود في 1DM+: 30 تحميلاً متزامناً و32 جزءاً؛ النسخة المجانية 16 جزءاً وعدد التحميلات غير مؤكد. الترجمة العربية تغطي 37.5% فقط من نصوص التطبيق.

Application ID: AND-002 · Team: A (Phase 2 audit team A/B) · Lead Analyst: Team A agent (fast track) · Verifier: VR-C2 (correction round, not the original author) · Batch: Phase 2 fast track (Wave 1) · Research date: 2026-11-18 · Dossier status: DRAFT

Evidence-class convention (Board ruling D-079, applied 2026-11-18): APK static reading of the **repackaged** 1DM+ copy = **D, confidence Low, flagged "repackaged source"** (D-079(5)) — including rows the reader marked "likely"; vendor text (apps2sd.info FAQ and changelogs) = **A** (official, not tested); Play listings = **E** (D-079(4)); third-party review = **D/E**; "unverified" = **F**. In the tables below "D Low (repackaged)" marks evidence from SRC-00010. Row references: `ODM-####` = `onedm_apk_delta.csv` / `onedm_android_apk.md`; `D-###` = team2 Part B rows.

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs | Repackaged-source flag (D-079(5)) |
|---|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED (static; repackaged copy) | D Low (repackaged source) | SRC-00010; ODM Main screen, Navigation drawer, Download row | ⚠ **REPACKAGED SOURCE (D-079(5))** — rests only on SRC-00010; provisional pending DT-002 |
| 2 | Every settings screen and submenu | INSPECTED (21 preference files, 394 entries / 311 unique; repackaged copy) | D Low (repackaged source) | onedm_android_apk §2 | ⚠ **REPACKAGED SOURCE (D-079(5))** — rests only on SRC-00010; provisional pending DT-002 |
| 3 | Advanced and expert settings | PARTIAL (downloader Advanced 30, browser Advanced 32, torrent 30); code-built lists not read — PARTIAL by the dossier's own qualifier (review F-05) | D Low (repackaged source) | §3 Advanced Settings | ⚠ **REPACKAGED SOURCE (D-079(5))** — APK part rests only on SRC-00010; provisional pending DT-002 |
| 4 | Hidden, contextual, long-press actions | INSPECTED (51 menu files incl. row menus, browser long-press) | D Low (repackaged source) | §3 menus | ⚠ **REPACKAGED SOURCE (D-079(5))** — rests only on SRC-00010; provisional pending DT-002 |
| 5 | Task details and context menus | INSPECTED (Download row menu 33, Properties 18, Torrent details 18) | D Low (repackaged source) | §3 | ⚠ **REPACKAGED SOURCE (D-079(5))** — rests only on SRC-00010; provisional pending DT-002 |
| 6 | Queue management and scheduling | INSPECTED (scheduler screen 17 items; single implicit queue) | D Low (repackaged source), A | §3 Scheduler; D-118–D-127 | ⚠ **REPACKAGED SOURCE (D-079(5))** for the APK part — that part provisional pending DT-002; the vendor (A) part stands |
| 7 | Browser integrations and extensions | INSPECTED (manifest handlers, intent API; no desktop extension exists in sources) | D Low (repackaged source), A | ODM-1321–1326, D-168 | ⚠ **REPACKAGED SOURCE (D-079(5))** for the APK part — that part provisional pending DT-002; the vendor (A) part stands |
| 8 | Protocols and file formats | INSPECTED (http/https, magnet/torrent, HLS, DASH, blob/data; FTP not evidenced) | D Low (repackaged source), A | ODM-1359; §8.2 | ⚠ **REPACKAGED SOURCE (D-079(5))** for the APK part — that part provisional pending DT-002; the vendor (A) part stands |
| 9 | Import and export | INSPECTED (backup 2.0, export/import data, .1dm/.idm per-download export) | D Low (repackaged source), A | §3 Backup & Restore; D-139, D-165, D-166 | ⚠ **REPACKAGED SOURCE (D-079(5))** for the APK part — that part provisional pending DT-002; the vendor (A) part stands |
| 10 | Notifications and background behavior | PARTIAL (settings and services read; real survival untested — DT-004) | D Low (repackaged source) | §3 Notification settings; §4 | ⚠ **REPACKAGED SOURCE (D-079(5))** — APK part rests only on SRC-00010; provisional pending DT-002 |
| 11 | Error handling and recovery | INSPECTED (Download row status/error strings, retry settings) | D Low (repackaged source) | §3 Download row, Retry | ⚠ **REPACKAGED SOURCE (D-079(5))** — rests only on SRC-00010; provisional pending DT-002 |
| 12 | Advanced configuration | PARTIAL (ranges read from preference XML; code-built lists not read) | D Low (repackaged source) | §6; §9 | ⚠ **REPACKAGED SOURCE (D-079(5))** — APK part rests only on SRC-00010; provisional pending DT-002 |
| 13 | Accessibility and customization | PARTIAL (accessibility screen 14, theme editor 38, RTL flags read); TalkBack untested — PARTIAL, as in AND-001 and AND-006 (review F-05) | D Low (repackaged source) | §3; §7 | ⚠ **REPACKAGED SOURCE (D-079(5))** — APK part rests only on SRC-00010; provisional pending DT-002 |
| 14 | Developer APIs and integrations | INSPECTED (schemes, extras, service actions, broadcasts; vendor FAQ) | A, D Low (repackaged source) | D-168, D-169; ODM-1325, 1350, 1351, 1369 | ⚠ **REPACKAGED SOURCE (D-079(5))** for the APK part — that part provisional pending DT-002; the vendor (A) part stands |
| 15 | Release-note-only features | INSPECTED (1DM+ changelog 11.0–20.0; Lite 5.0–15.2) | A | SRC-00566, SRC-00565 | No repackaged-source dependence (vendor sources only) |
| 16 | Documentation, source code or testing discoveries | PARTIAL (static reading of a repackaged copy only; no test) | D Low (repackaged source) | SRC-00010 | ⚠ **REPACKAGED SOURCE (D-079(5))** — APK part rests only on SRC-00010; provisional pending DT-002 |
| 17 | Release history | PARTIAL (1DM+ 11.0 to 20.0 complete as published; before 11.0 (March 2020) not published) | A | SRC-00566 re-read 2026-11-18 | No repackaged-source dependence (vendor sources only) |
| 18 | Developer documentation | INSPECTED (vendor FAQ with intent API documentation) | A | SRC-00567 | No repackaged-source dependence (vendor sources only) |

## Screen and setting inventory

All rows come from the **third-party repackaged 1DM+ 20.0 copy** (D, SRC-00010) unless marked. Item counts are the rows in `onedm_android_apk.md` §3. The free 1DM and its upsell screens were seen only as layouts shared in this package.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Main screen (download list) | Launcher → 1DM+ | Tabs ALL, DOWNLOADING, FINISHED, ERROR, SCHEDULED FILES, SCHEDULER, Torrents; customize home tabs; add link / from clipboard / text file / multiple links / torrent or magnet / pick torrent; storage free; thumbnails; compact mode; quick scroll; counters; scoped-storage and file-size warnings; battery-optimisation prompt; remote banner system (36) | Read (repackaged) | D Low (repackaged) | §3 Main screen |
| Main toolbar / overflow menu | Main screen menu | Search; sort (date, name, size, custom); Browser; Add torrent; Start/Pause/Select/Remove all; Remove all finished; Remove leftover part files; Import download; Other stuffs; Preview video; Batch download; Export links; Password manager; Limit parts for domains; Website download limit; Storage info; Capture app log; Download theme; Download location; Adblock hosts & filters; Grabber; Update app; Disable battery optimisation; Data usage limit; Settings search; Help/FAQ/tutorial; Fix background downloading; Backup & Restore; Save tokens; Give folder permission; Export/Import data … (52) | Read (repackaged) | D Low (repackaged) | §3 toolbar |
| Navigation drawer | Swipe / menu | Categories (All, Compressed, Documents, Music, Programs, Videos, Photos, Apk, Others); time filters (Today … All time); state filters (Active, Inactive, Finished, Errored, Scheduled) (21) | Read | D Low (repackaged) | §3 drawer |
| Download row and statuses | List row | 73 status/error rows: queued, connecting, allocating, merging/converting/decrypting/decompressing with %, seeding, access denied, auth failed, DNS/timeout/no network, Wi-Fi not connected, … | Read | D Low (repackaged) | §3 Download row |
| Download row context menu | Long-press a download | Resume, Remove, Move up/down, Decrypt file, Merge file(s), Force file merge, Merge audio and video, Open, Share, Open folder, Seed, Torrent details, Force recheck, Force start, Login/Create account (hosters), Refresh link, Refresh link in browser, Update referer page link, Add/Remove scheduler, Change settings, Redownload (with options), Copy link, Export download, Copy/Move/Rename, Update decryption key, Properties (33) | Read | D Low (repackaged) | §3 row menu |
| Add download dialog | Add link / captured link / share | Link, stream link, preview, open in browser, storage info, secure URL, AES key and IV (base64), referer page, save as, size, select files, edit trackers, location, external SD, page-title name, Wi-Fi only, retry, proxy, hidden file, advanced method, sequential, disable move, system download manager, category, parts, download/upload speed limit, User-Agent, authorization + save password + subdomains, duplicate handling (numbered, overwrite, redownload) (52) | Read | D Low (repackaged) | §3 Add download dialog |
| Video + audio download dialog | Add menu / captured list | Video link, audio link, merge, delete old files/links (8) | Read | D Low (repackaged) | §3 |
| Batch download dialog | Overflow → Batch download | `*` wildcard, number or letter range, discard errors/duplicates, skip server connection, shared options (8) | Read | D Low (repackaged) | §3 |
| Change settings, import/export links, import download dialogs | Row menu / overflow | Skip if URL/file exists; import from text with hide duplicates; export all/selected links with file names; import `.1dm` export (11 rows total) | Read | D Low (repackaged) | §3 |
| Download properties | Row menu → Properties | Hash, name, page, link, path, Wi-Fi only, resume, size, times, MD5, SHA-256, compare with clipboard hash (18) | Read | D Low (repackaged) | §3 Properties |
| Scheduler screen | Tab SCHEDULER | Start/stop time, system alarm clock, Wi-Fi only, switch Wi-Fi on/off, custom retry count, speed limit, disable notifications, vibration, sound, ringtone, recurrence picker (17) | Read; free build shows upsell layout | D Low (repackaged) | §3 Scheduler; ODM-1277 |
| Grabber screen + menu | Browser menu / overflow → Grabber | Recursion level, same-domain only, file types, filter, tabs to grab, export page links; sort, threads, export (20) | Read | D Low (repackaged) | §3 Grabber |
| Torrent: file selection, details tabs (Status, Details, Files, Trackers, Peers), menu, edit trackers | Add torrent / row → Torrent details | Folder view, priority, search; resume, pause, sort, force recheck, reannounce, copy hash, copy magnet, save .torrent, remove, edit trackers, speed limit (≈30) | Read | D Low (repackaged) | §3 Torrent* |
| Data usage limit dialog | Overflow → Data usage limit | Profiles mobile / Wi-Fi / both; count all apps; subscriber ID; exceeded message (7) | Read | D Low (repackaged) | §3; onedm_corrections A-0127 |
| Limit parts for domains; Website download limit | Overflow | Domain + parts; concurrent download limit per site (4) | Read | D Low (repackaged) | §3 |
| Move files, Download location, Copy/Move/Rename, Folder picker | Settings / row menu | Disable move, target, torrent vs non-torrent move, phone / SD / custom path, cataloging toggle; folder picker sort and create (≈24) | Read | D Low (repackaged) | §3 |
| Storage info, Saved passwords, Authentication (Sign In) | Overflow / auth prompt | Storage dialog; saved site credentials; sign-in dialog | Read | D Low (repackaged) | §3 |
| Backup & Restore | Overflow → Backup & Restore | Local, Google Drive, Dropbox, custom server; data categories; password; automatic backups, interval, keep count, Wi-Fi only; backup, restore, delete; reset; "continue without encryption?" (21) | Read | D Low (repackaged) | §3 Backup |
| Downloader settings (root, 9 sections) | Overflow → Settings | General, Automation, Notification, Retry, Proxy, Torrent, Advanced, Overlay notification window, Browser settings | Read | D Low (repackaged) | §3 sections; onedm_corrections C-0317 |
| Settings > General | Settings | App icon, theme, follow system, language, 4 tile actions, Smart download (clipboard), persistent notification, capture all URLs, exclude extensions, auto-open web page, auto rename, skip editor, action dialog, autostart, toast/vibration toggles, animations, cataloging, Wi-Fi only, filters, refresh, help, VPN offer, bits/bytes, progress bar, active time, multipart view, floating button (39) | Read | D Low (repackaged) | §3 General |
| Settings > Automation | Settings | Remove links after download / after n days, move files, Wi-Fi off after all downloads, app behaviour after all finished (7) | Read | D Low (repackaged) | §3 |
| Settings > Notification | Settings | Individual progress, lock screen, close-app action, progress bar, action buttons, combine, detailed, filename title, toasts, sounds and vibration for start/error/complete/all complete (23) | Read | D Low (repackaged) | §3 |
| Settings > Retry | Settings | Always retry, retry on, count (default 999999, 0 = unlimited), interval (5 s) (4) | Read | D Low (repackaged) | §3; §6 |
| Settings > Proxy | Settings | Use proxy, disable WebRTC with proxy, provider (Manual, Orbot, I2P), type (NONE, HTTP/HTTPS, SOCKS4, SOCKS5), host, port, user, password (8) | Read; Plus-only per upsell string | D Low (repackaged) | §3; ODM-1361, ODM-1278 |
| Settings > Torrent | Settings | Disable torrent, client name, random port / port, contact all trackers, fetch tracker list URL, default trackers, metadata from magnet, peer info, auto-add trackers, validate HTTPS tracker certs, DHT, LSD, PeX, μTP, UPnP, NAT-PMP, sequential, folder view, seed finished, encryption in/out and level, max connections (500), max peers (500), IP filter + path, separate disk thread, verify pieces from memory, merge disk writes (30) | Read | D Low (repackaged) | §3 Torrent; §6 |
| Settings > Advanced | Settings | Default apps, adblock hosts, keep screen on, wake lock, Wi-Fi lock, TS→MP4 / AAC conversion, merge format, force phone storage, temp-delete service, subtitles, advanced method, real OkHttp provider, create empty file, scheduler add, visible tabs, url handler toggles, auto restart non-resumable, connection timeout (60 s), User-Agent, number of downloads (1–30, default 3), parts (1–32, default 8), battery stop (0–80 %), speed limits (30) | Read | D Low (repackaged) | §3 Advanced; §6 |
| Settings > Overlay notification window | Settings | Show window, combine, information shown, width/height/text size/colours/alignment/offsets (14) | Read | D Low (repackaged) | §3 |
| Browser settings (root, 11) and screens General (25), Media (19), Bookmark (7), Display (12), Privacy (18), Website permissions (9), Accessibility (14), Advanced (32) | Browser → Settings | See onedm_android_apk §3; includes overlay player settings, password manager entry, custom DNS, 3rd-party cookie block, ignore SSL errors, Do Not Track, WebRTC leak, clear on exit, permissions incl. incognito, address bar at bottom, translation, gesture override, popup handling, DRM video handling option, text encoding, rendering mode | Read | D Low (repackaged) | §3 Browser settings |
| Browser menu | Browser overflow | 65 items: tabs, incognito, proxy, block ads, whitelist, capture audio/video, grabber, history, print, bookmarks, find, desktop site, JavaScript, reader mode, login via external browser, clear data, page source, save page, saved pages, add to home screen, QR scan, clone tab, read aloud, site settings, page resources, open in app, dark mode … | Read | D Low (repackaged) | §3 Browser menu |
| Browser in-page dialogs | Browser | Adblock outdated, add filter list, fix Cloudflare issue, translate, save as PDF, SSL status, permission prompts, set as default browser, DRM video playback … (37) | Read | D Low (repackaged) | §3 Browser |
| Captured files list + row menu + additional file types | Browser badge | File(s) detected, filter dialog, experimental links, no-audio links, AES-128 key view, convert to audio, subtitles; row: stream, preview, download, copy/share link, search by image (24) | Read | D Low (repackaged) | §3 Captured |
| Ad blocker screens (hosts, sources, filters, whitelist, disabled, hide-element, page resources) | Browser / settings | uBlock-style filters with scriptlets, cosmetic filters, hosts sources, whitelists, per-resource allow/block (≈130 rows across menus) | Read | D Low (repackaged) | §3 Hosts & filters, Page resources |
| Password manager (browser) + menu | Browser privacy settings | Enable, system Autofill, biometric, PIN, generate, prompts, export, vault excluded from backup (20) | Read | D Low (repackaged) | §3 |
| Userscripts, info, permissions, logs + menus | Browser settings → Userscripts | Install from URL, sources, auto updates, GM_* API, SRI, permissions, logs (≈45) | Read | D Low (repackaged) | §3 |
| Overlay video player | Play video in browser | Play/pause, lock, loop, mute, rotate, aspect, speed (0.25–5), equalizer, visual boost, PiP, background play, download, go live, subtitles (23) | Read | D Low (repackaged) | §3 Overlay video player |
| Start page, translation, custom DNS, site settings, domain-to-app mapping, reader mode, text viewer, history, search engines | Browser | Shortcut tiles, news feed, voice search; translation target and exclusions; DNS type, DoH/DoT presets; per-site settings; mapping table; reader menu (TTS, colours) (≈60) | Read | D Low (repackaged) | §3 |
| Custom theme editor + menu | Settings → Theme | 38 colour slots; export, import, share, submit, download themes | Read; Plus-only per upsell | D Low (repackaged) | §3; ODM-1279 |
| Site-specific screens | Captured links | Mega folder, Google Drive login, Instagram, Facebook, TikTok, multi-post dialog, YouTube refusal message | Read (strings) | D Low (repackaged) | §3 Mega … YouTube |
| About, settings search, sync settings, consent, first-run copyright dialog | Menu | About with device/WebView info, donation, rating; settings search; remote "Sync settings"; change consent; copyright agreement | Read | D Low (repackaged) | ODM-1268–1290 |
| Free-build upsell screen | Free 1DM: Scheduler tab | "Upgrade to plus": remove ads, scheduler, proxies, 30 downloads, 32 parts | Read as layout in repackaged Plus; genuine free app NOT INVESTIGATED | D Low (repackaged) | ODM-1277–1284; DT-002 |
| Quick Settings tiles (4) and app shortcuts | System | 4 tile services with own action list; shortcuts Settings, New Incognito Tab, New Tab | Read (manifest) | D Low (repackaged) | ODM-1331–1332; §4 |
| Home-screen widget | — | None declared in this build | Read (absence) | D Low (repackaged) | ODM-1345 |
| Genuine 1DM (free) and genuine 1DM+ settings screens | Google Play builds | NOT INVESTIGATED | NOT INVESTIGATED | — | DT-002 |
| 1DM Lite screens | — | NOT INVESTIGATED (no APK; Lite discontinued at 15.2) | NOT INVESTIGATED | — | — |

## Sections

### 1. Application identity and developer

| Item | Finding | Class | Source |
|---|---|---|---|
| Developer | Vicky Bonick (Nadia, West Bengal, India); support site apps2sd.info | E (Play listing), A (vendor site) | SRC-00471 re-read 2026-11-18; D-SITE (SRC-00563) |
| Editions and packages | 1DM free with ads `idm.internet.download.manager`; 1DM+ paid `idm.internet.download.manager.plus`; 1DM Lite `idm.internet.download.manager.adm.lite` (discontinued) | A | team2 B1 |
| Naming | IDM / IDM+ / IDM Lite renamed 1DM in 12.5/12.6 (January 2021); not related to Tonec IDM | A | SRC-00566, SRC-00565 |
| Browser base | Modified Lightning browser (`acr.browser.lightning`) | D (repackaged copy) | ODM-1365 |

### 2. Supported platforms

Android only. The repackaged 1DM+ 20.0 declares minSdk 24 (Android 7.0), targetSdk 35, ABIs arm64-v8a and armeabi-v7a (no x86), Android TV leanback launcher, PiP, touchscreen not required (ODM-1319, 1320, 1348, 1366). No iOS, desktop or browser extension in any source (team2 B3 #11).

### 3. Current version and research date

| Item | Value | Class | Source |
|---|---|---|---|
| Current version | 20.0 (version codes 20257 free, 30257 Plus), changelog dated 15 Oct 2026; previous 18.2 on 8 Apr 2025 | A | SRC-00566 re-read 2026-11-18 |
| Version audited | 1DM+ 20.0, versionCode 30257, third-party repackaged copy | D | SRC-00010 |
| Play listing (free 1DM), 2026-11-18 | Updated on Oct 14, 2026; 50M+ installs; 4.5 stars; 597K reviews (header) / 578K (section); "Contains ads" | E (store listing, D-079(4)) | SRC-00471 re-read |
| 1DM Lite | Stopped at 15.2 (27/28 Oct 2021) | A | SRC-00565, SRC-00566 |
| Research date | 2026-11-18 | — | — |

### 4. Official documentation and sources

| Source | Status | ID |
|---|---|---|
| Play listings 1DM, 1DM+, 1DM Lite | Read (team2); 1DM re-read 2026-11-18 | SRC-00471, SRC-00473, SRC-00472 |
| Vendor site apps2sd.info/idm | Read | SRC-00563 |
| Vendor FAQ apps2sd.info/idmp/faq (incl. intent API) | Read | SRC-00567 |
| 1DM+ changelog 11.0 (15 Mar 2020) to 20.0 (15 Oct 2026), 44 releases | Read; re-read 2026-11-18 | SRC-00566 |
| 1DM changelog; 1DM Lite changelog 5.0–15.2 | Read | SRC-00564, SRC-00565 |
| Repackaged 1DM+ 20.0 APK | Read statically | SRC-00010 |
| Independent reviews | Mostly blocked; one aggregator | SRC-00423 |

### 5. Complete feature inventory

| Inventory | Rows | Where |
|---|---|---|
| APK rows (repackaged 1DM+ 20.0) | 1,369 (`ODM-0001`…`ODM-1369`; 1,341 confirmed-from-APK, 28 likely) | `onedm_apk_delta.csv`; `onedm_android_apk.md` §3 |
| Team 2 vendor-sourced rows | 174 (D-001…D-174) | team2 Part B |
| Baseline rows naming 1DM | 1,242 (T1 1,022; T0 220 — shared with ADM); status 1,217 confirmed, 22 likely, 3 unverified; origin: 778 new rows from the 1DM+ APK | `baseline_master.csv` |
| Evidence records in the import (after the D-079 relabel) | 1,243 records on 1,242 feature IDs (app_id contains AND-002): D 1,235 (1,123 Low — repackaged source, incl. the 26 former E "likely" rows; 112 Medium — provisional baseline records), E 5, F 3 | `Feature_Traceability_import.csv` |
| Merge map | **578 MATCH, 778 NEW, 13 NOISE** (reviewed map; matches the 778 new master rows above). The earlier figures 691 / 665 / 13 are the **pre-review** map `onedm_merge_map_before_review.csv`; the review found 165 of the 691 matches wrong or partial (83 WRONG, 82 PARTIAL, `onedm_merge_review.csv`) and corrected them (review F-02). Merge review 2 (18:26) did not cover 1DM | `onedm_merge_map.csv`; `onedm_merge_review.csv`; import notes |

**Feature counts by category — APK delta (1,369 rows, repackaged copy)**

| Category | Rows | Category | Rows |
|---|---|---|---|
| Browser | 407 | Files/Storage | 54 |
| Capture | 128 | Settings/Profiles/Backup | 53 |
| Torrent | 84 | Platform integration | 49 |
| Engine | 78 | Network | 43 |
| Media | 74 | Statistics/Logs | 40 |
| Interface | 72 | Scheduling/Automation | 36 |
| Security/Privacy | 71 | Post-processing | 31 |
| Appearance | 63 | Queue | 17 |
| Notifications/Widgets | 54 | Monetisation | 15 |
| | | **Total** | **1,369** |

**Feature counts by category — baseline rows naming 1DM (1,242)**

| Category | Rows | Category | Rows |
|---|---|---|---|
| B2 Built-in browser | 383 | C5 Settings and profiles | 43 |
| C1 Main interface and download list | 104 | A1 Download engine | 41 |
| B1 Link capture and adding downloads | 76 | C6 Security and privacy | 40 |
| C7 Statistics, logs and diagnostics | 71 | C8 Platform integration and accessibility | 37 |
| B3 Media and stream download | 68 | A3 Network | 31 |
| A4 Torrent/P2P | 67 | B5 Post-download processing | 27 |
| C3 Appearance and personalisation | 60 | B4 Site and content capture | 25 |
| C2 Notifications, widgets, tiles, overlays, dialogs | 49 | B6 Scheduling and automation | 25 |
| C4 File management and storage | 45 | C9 Monetisation and distribution | 16 |
| A6 Queues and concurrency | 10 | A2 Protocols and sources | 9 |
| A5 Cloud/hosters/remote/sync | 9 | B7 Hoster/account and captcha | 6 |

Baseline feasibility: high 1,158, medium 74, low 7, blocked 3.

**Key features (selection)**

| Feature (row ID) | Description | Status | Class |
|---|---|---|---|
| Parts and concurrency (ODM-1352, 1353) | Plus: 1–30 downloads (default 3), 1–32 parts (default 8); free: 16 parts, concurrency UNKNOWN | Read (repackaged) + vendor | D / A |
| Advanced download method (D-006) | Extra queued parts for steadier speed; global and per download | Officially documented | A |
| Retry (ODM-1354) | Count 999999 / unlimited, 5 s interval, 60 s timeout, always-retry | Read | D |
| Link refresh (D-012, D-013) | Manual new URL or in-browser "Update existing download link"; multiple at once | Officially documented | A |
| HLS with AES-128 key/IV input (D-032) | Key and IV via URL params or dialog | Officially documented | A |
| Merge audio + video, TS→MP4 (D-093, D-094) | ffmpeg-kit based | Officially documented; library read | A / D |
| System DownloadManager hand-off (D-027) | Optional for eligible direct files | Officially documented | A |
| Data usage limit (A-0127 correction) | Three profiles with session period, MB limit, upload counting | Read | D |
| Per-domain part limit, per-site concurrency (D-005) | Domain table | Read + documented | D / A |
| Browser stack (D-040–D-082) | Tabs, incognito, uBlock-style filters, userscripts, password manager, translation, custom DNS via VpnService, reader mode, save page, QR | Officially documented (20.0 changelog) + read | A / D |
| Torrent (Torrent settings) | DHT, LSD, PeX, μTP, UPnP, NAT-PMP, encryption, IP filter, sequential, trackers from URL; no ratio/time limits | Read | D |
| Backup & Restore 2.0 (D-166) | Local, Google Drive, Dropbox, custom REST; encrypted; scheduled | Officially documented + read | A / D |
| Intent API (D-168, D-169) | `1dmdownload`/`idmdownload` schemes, extras for headers, cookies, referer, UA, lists; service actions | Officially documented | A |
| Per-download export (D-139) | `.1dm`/`.idm` + partial file, resumable on another device | Officially documented | A |

### 6. Advanced features

Per-domain part limits and per-site concurrency limits; data-usage limit profiles; system DownloadManager hand-off; choice of OkHttp vs HttpURLConnection provider (ODM-1355); separate processes for download, media scan, temp deletion (ODM-1367); torrent disk tuning (separate disk thread, piece verification from memory, merge disk writes, §6); IP filter with URL auto-update; secure URL mode (D-025); AES-128 HLS decryption with user-supplied key; userscript manager with GM_* API and permissions; uBlock-style filter engine with scriptlets and page-resources inspector; custom DNS through local VpnService (ODM-1338); Orbot / I2P proxy providers (ODM-1361); diagnostics and log capture (D-028, ODM-1339).

### 7. Small features and settings

Settings search; 5 app icons; bits/bytes speed unit; customise progress bar and active time; compact mode and thumbnails; customise home tabs; skip editor options; exclude extensions from capture; numbered duplicate naming; hidden file option; remove leftover part files; storage info; keep screen on, wake lock, Wi-Fi lock; vibration per event (0–1000 ms); notification refresh 1 s (D-158); copyright first-run dialog; donation link.

### 8. Hidden or less obvious capabilities

| Capability | Evidence | Class |
|---|---|---|
| Remote "Sync settings" (server-side configuration refresh, rate limited) and remote banner system | ODM-1272; Main screen rows | D |
| Exported exit activities usable by automation apps | ODM-1330 | D |
| Internal broadcast and state actions (start/pause/toggle all, scheduled, smart download, get state) | ODM-1350, 1351 | D (inferred) |
| Guardian Project panic trigger clears browser | ODM-1328 | D |
| Theme deep links `idmtheme://` | ODM-1329 | D |
| DRM request handling option that may make a site fall back to plain HLS | D-082 | A — recorded only; DRM circumvention is never researched as product functionality (§8) |
| Repackager additions (LITEAPKS, 9mod update check) | onedm_android_apk §1 | D — not part of the genuine app; ignored |

### 9. Download engine technologies (engines embedded)

| Engine / component | Finding | Class | Source |
|---|---|---|---|
| HTTP downloader | Own engine extending `com.aspsine.multithreaddownload`; segment table with byte ranges, resume flags, per-download proxy/UA/referer | D (inferred from code strings, repackaged) | ODM-1356, 1357 |
| HTTP client | OkHttp 5.3.2 (switch "Use real OkHttp provider") and HttpURLConnection provider; legacy `com.squareup.okhttp`; `org.apache.http.legacy`; Conscrypt/BouncyCastle hooks | D | ODM-1355; §5 |
| System DownloadManager | Optional delegation; receiver for DOWNLOAD_COMPLETE | A, D | D-027; ODM-1343 |
| Torrent | FrostWire jlibtorrent (`libjlibtorrent.so`); version not stated in the report | D | ODM-1362 |
| Media processing | ffmpeg-kit (`libffmpegkit.so` + libavcodec, avformat, avfilter, avdevice, swresample, swscale) | D | §5 |
| Player | androidx.media3 / ExoPlayer UI | D | §5 |
| Browser | Lightning browser on Android System WebView + androidx.webkit | D, A | ODM-1365; D-FAQ |
| Parsing | jsoup, Gson, Snacktory (reader mode) | D | §5 |
| Background | Foreground service type specialUse for downloads ("can run for days … over 100 GB"), dataSync for helpers, WorkManager for backups | D | §4 |

### 10. Supported protocols and file types

| Item | Status | Class | Source |
|---|---|---|---|
| HTTP, HTTPS (cleartext allowed) | Supported | A, D | D-030; ODM-1359 |
| BitTorrent: magnet, .torrent URL/file, info hash | Supported | A, D | D-103; ODM-1323, 1324 |
| HLS incl. AES-128; MPEG-DASH; M3U | Supported | A | D-032–D-034 |
| blob: and data: URIs from WebView | Supported | A, D | D-038; ODM-1359 |
| MEGA, Google Drive files and folders | Supported | A | D-036, D-037 |
| FTP | Not evidenced: no intent filter; browser says "Can only download http or https URLs" | D (absence) | onedm_android_apk §8.2 |
| SFTP, RTMP, ed2k | No strings found | D (absence) | ODM-1359 |
| Link-capture extensions | 1,032 distinct extensions in 5,853 path patterns + MIME groups | D | §4 |
| Subtitles | SRT, VTT, ASS, TTML | D | ODM-1363 |
| Image types added in 20.0 | AVIF, HEIC, HEIF, JPEG XL | A | D-137 |

### 11. Browser integrations

No desktop or mobile browser extension in any source. Integration via Android: share target (priority 860/870), http/https VIEW handler for downloadable links, magnet and torrent handlers (ODM-1321–1324); "Login using external browser" with cookie import (D-076); web pages can start a download with an `intent:` URL using scheme `1dmdownload` (board_A §4 #9); 1DM+ can be the default browser (ODM-1326). Other apps can choose 1DM as external downloader (board_A §4 #4).

### 12. Automation capabilities

Scheduler with system alarm clock, recurrence picker, Wi-Fi switching, per-schedule retry and speed limit (Scheduler screen); automation: remove links after N days, move files, Wi-Fi off after all done, app behaviour after finish (Automation screen); battery stop level 0–80 %; 4 configurable QS tiles; URL schemes and intent extras; service actions and state broadcasts; exported exit activities; scheduled backups via WorkManager. No Tasker/Locale plug-in declared (ODM-1346).

### 13. User interface and customization

Themes light/dark/follow-system and a 38-slot custom theme editor with an online theme marketplace (Plus-only per upsell string ODM-1279); 5 launcher icons; customise home tabs; compact mode; overlay notification window; address bar at bottom, one-hand mode, gesture overrides, 50+ assignable shortcuts (D-064–D-066); RTL resources present (`supportsRtl=true`, `layout-ldrtl`). Arabic coverage: 1,150 of 3,068 app strings (37.5 %); new 20.0 features (password manager, overlay player, userscripts, backup, translation) almost untranslated (§7). Russian 69.9 %.

### 14. Performance characteristics

No measurement exists. Vendor advice: drop to 2–3 downloads if the device overheats; fewer than 10 parts for SD cards (D-003, D-004). Notification refresh lowered from 500 to 1000 ms in 18.0 (D-158). Parallel post-processing in 20.0 (D-029). One review reports a 100 MB merge taking 45 minutes and failing (SRC-00423, E). Measured speed and background survival are open in **DT-004**.

### 15. Security and privacy (six essential considerations only, §24)

| Consideration | What 1DM+ visibly does (read in repackaged copy, not tested) | Class | Source |
|---|---|---|---|
| Secure credential storage | Password vault encrypted (AES-GCM, Android Keystore), PIN ≥ 6 digits / biometric; vault excluded from Android backup; encrypted backup with password; unencrypted export needs confirmation. Downloader "Saved passwords" storage method UNKNOWN | D | ODM-1364; §6; Password manager rows |
| Safe network connections | Cleartext permitted globally; trust anchors include **user** certificates; browser option "Ignore SSL errors on websites"; torrent option "Validate HTTPS tracker certificates" | D | ODM-1347; Privacy Settings; Torrent settings |
| Authentication compatibility | Basic auth (incl. without password), per-download authorization with subdomain scope, saved credentials, cookie import, hoster login (Mega token, Google Drive OAuth) | A, D | D-026, D-036, D-037, D-076; Add download dialog |
| Basic data protection | 31 permissions incl. MANAGE_EXTERNAL_STORAGE, QUERY_ALL_PACKAGES, READ_PHONE_STATE, PACKAGE_USAGE_STATS, CAMERA, RECORD_AUDIO, FINE_LOCATION, REQUEST_INSTALL_PACKAGES; exported DownloadService without permission attribute; hidden-folder option; Play data-safety (free 1DM): no data collected or shared, not encrypted, cannot be deleted | D, A | §4; SRC-00471 re-read |
| File integrity verification | MD5 and SHA-256 with compare-to-clipboard | D, A | Properties; D-134 |
| Safe archive extraction | "Decompressing file" status exists (gzip/deflate streams, D-019); no archive-extraction feature found; path/size safety UNKNOWN | D | Download row; D-019 |

No security testing (§25).

### 16. Offline capabilities

No account required. Saved pages (offline web pages, PDF save) and reader mode work offline once saved (D-057; Browser rows). Local backup works without network; cloud backup and remote "Sync settings" need network.

### 17. Limitations (and user complaints)

| # | Limitation / complaint | Source | Class |
|---|---|---|---|
| 1 | Ads in the free edition incl. full-screen ads; ~10 s interstitial after a download | SRC-00471; board_A §4 #21 | E |
| 2 | Background kills; large FAQ on battery exemptions, wake locks, locking in Recents | D-FAQ | A |
| 3 | 1DM+ "license check failed" and repeat-payment prompts | D-FAQ | A |
| 4 | No YouTube; Facebook and Instagram downloads removed in 12.8 | D-FAQ, D-CLP | A |
| 5 | Slow or failed merges | SRC-00423 | E |
| 6 | SD-card permission errors, slow writes, FAT32 4 GB limit | D-FAQ, D-CLP | A |
| 7 | Overheating / crashes at high concurrency | D-FAQ | A |
| 8 | Ad blocker breaks sites; Cloudflare / CAPTCHA loops | D-FAQ | A |
| 9 | Steep learning curve, settings sprawl | SRC-00423 | E |
| 10 | Long release gaps (18.2 Apr 2025 → 20.0 Oct 2026); Lite abandoned 2021 | SRC-00566 | A |
| 11 | WebView dependence: media capture breaks until WebView is updated | D-FAQ | A |
| 12 | Single implicit queue; no named queues | D-126, D-127 | E / F |
| 13 | No home-screen widget; no Tasker plug-in | ODM-1345, 1346 | D |
| 14 | No share-ratio or seeding-time limits | onedm_android_apk §8.2 | D |
| 15 | Arabic coverage 37.5 % | §7 | D |

### 18. Missing features

Not evidenced in the repackaged copy or vendor text: FTP/SFTP; named multiple queues; site mirroring with link conversion; synchronisation queue; antivirus hook; home-screen widget; Tasker plug-in; torrent ratio/seeding-time limits; torrent creation (no string reported); desktop companion or remote control; download quota per time window (only data-usage sessions) (team2 B3 #11, C; onedm_android_apk §8.2, ODM-1345–1346).

### 19. Pricing and licensing

| Item | Finding | Class | Source |
|---|---|---|---|
| Licence | Proprietary, closed source | D | team2 B1 |
| Editions | 1DM free with ads; 1DM+ paid one-time; Lite free (discontinued) | A | team2 B1 |
| Price | 1DM+ list price USD 3.99 (sale 2.67 seen); AlternativeTo ~USD 1; refund within 15 days. Board A could not see the price on the fetched page | A / E | D-PLAYP, D-FAQ, X-ALT; board_A §2.2 #25 |
| Plus-only items (upsell text) | No ads, scheduler, proxy, themes, custom DNS servers, individual speed limits, 30 downloads, 32 parts | D (repackaged, strings) | ODM-1277–1284 |
| Free limits | 16 parts (Play listing); simultaneous downloads: Play says "several", MakeUseOf says 10, resource names hint 5 | E / E / D Low (repackaged) | SRC-00471; board_A §4 #20; ODM-1282 |
| Licensing check | Google Play Licensing (LVL) classes; no Play Billing client | D | §5 |
| SDKs found (1DM+ repackaged) | Ads: none in this build; leftover `admob_id`, "applovin,bidmachine" strings show the free build carries ad SDKs (NOT INVESTIGATED which). Analytics/crash: no Crashlytics, no Firebase Analytics; Firebase Cloud Messaging + Installations + DataTransport. Consent form strings (no UMP classes seen). Cloud: Dropbox Core SDK, Google Drive REST + Google Sign-In. Billing/licence: Play LVL | D | §5; ODM-1368 |
| Embedded open-source components (licences not re-read here) | jlibtorrent, ffmpeg-kit + FFmpeg libraries, media3, Lightning browser, OkHttp, jsoup, Gson, Snacktory, Material Components, ButterKnife, material-dialogs, BetterPickers, Tray, WorkManager, Room | D | §5 |

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Richest Android feature set seen: full browser stack, ad blocker with filters and scriptlets, userscripts, password manager, translation, custom DNS | Settings sprawl; learning curve |
| 30 / 32 limits in Plus; per-domain and per-site limits; data-usage profiles | Free edition ads and interstitials; Plus gates (scheduler, proxy) |
| Documented intent API and URL schemes | Wide permission set incl. all-files, phone state, usage stats |
| Cloud backup (Drive, Dropbox, REST) with encryption; per-download export | Cleartext and user CAs trusted; "ignore SSL errors" option |
| HLS AES-128, DASH, audio+video merge, subtitles, overlay player | No FTP; single queue; no widget; no ratio limits |
| Android TV, 5 icons, 4 tiles | Arabic coverage 37.5 %; long release gaps |

### 21. Features worth adopting

Documented intent/URL-scheme API with headers, cookies, lists; per-download export/import resumable on another device; data-usage limit profiles; per-domain part and per-site concurrency limits; system DownloadManager hand-off; link refresh from browser; HLS AES-128 with user key (this is decryption of an AES-128-encrypted HLS stream with a key the user is authorised to hold — an encrypted file, not DRM; it does not defeat any access control, Research_Standards §8; review F-16); audio+video merge; encrypted backup to local/cloud with retention; settings search; page-resources inspector; captured-list filters (size, duration, resolution, regex); 4 configurable tiles; diagnostics switch with log sharing.

### 22. Features worth improving

Single queue → named queues with own limits (IDM model); torrent → add ratio/time limits and libtorrent 2.x (ADR-007); security defaults (no "ignore SSL errors" by default, no user-CA trust for downloads); Arabic coverage of new features; merge speed (complaint 5); background reliability (DT-004); permission footprint.

### 23. Features not worth implementing

Remote banner system and remote server-side settings sync (ODM-1272) — opaque behaviour; theme marketplace with online submission (low value vs effort; not in scope of Wave 1); dedicated social-site download buttons that the vendor itself had to remove for policy reasons (Facebook, Instagram in 12.8); DRM request handling option (D-082) — outside legal boundaries (§8, never researched as functionality). Recorded, not removed from the baseline (§12).

### 24. Technical feasibility on Android

| Aspect | Finding | Source |
|---|---|---|
| Overall | APK rows: high 1,315, medium 46, low 8 | `onedm_apk_delta.csv` |
| Baseline | high 1,158, medium 74, low 7, blocked 3 | `baseline_master.csv` |
| Android constraints visible | specialUse FGS for long downloads (needs Play justification; irrelevant under D-077 direct APK but recorded); MANAGE_EXTERNAL_STORAGE (Play-restricted; allowed for direct APK); REQUEST_INSTALL_PACKAGES; QUERY_ALL_PACKAGES; CHANGE_WIFI_STATE restricted for targetSdk 29+; exact alarms; POST_NOTIFICATIONS; VpnService for DNS; WebView update dependence; scoped storage and SAF for torrents (D-110) | §4; ODM-1294, 1307–1310, 1338 |
| Consistency with our architecture | 1DM+ uses OkHttp 5.x (matches ADR-002), WebView browser (ADR-008), ffmpeg-kit (ADR-011 prefers Media3 first with an LGPL-only FFmpeg build; ffmpeg-kit build flags unknown), jlibtorrent (ADR-007 requires libtorrent 2.0+; version in 1DM+ UNKNOWN), separate download process (ADR-016 single-writer process model — compatible), custom DNS via VpnService (not in ADRs; proposed for review). minSdk 24 vs our 26: no conflict | ADR-002, -007, -008, -011, -016 |
| Evidence caveat | Feasibility judgements rest on a repackaged copy; R2 rows from this copy (759 per DT-002) wait on DT-002 | DT-002 |

## Conflicts between sources

| # | Conflict | Sources | Status |
|---|---|---|---|
| C1 | Free 1DM listing date: team2 "14 Oct 2026"; Board A saw 7 Apr 2025; re-read 2026-11-18 shows Oct 14, 2026 | team2 B1; board_A §2.2 #24; SRC-00471 | Team2 date reproduced today; Board's reading may have been a cached page. OPEN for the 1DM+ listing |
| C2 | Free simultaneous-download limit: MakeUseOf 10; resource name `upto_5_downloads`; Play "several files" | board_A §4 #20; ODM-1282; SRC-00471 | OPEN → DT-002 |
| C3 | Scheduler Plus-only (store, upsell) vs Lite changelog 13.0.5 adding a scheduler | D-118; board_A §6.12 | OPEN → DT-002 |
| C4 | Hashes listed as Plus item vs Lite changelog | D-134; board_A §6.13 | OPEN → DT-002 |
| C5 | Version codes: changelog 20257/30257 vs FAQ mentioning 20262/30262 | board_A §3 #13 | OPEN (newer build may exist) |
| C6 | "Download limit" in scheduler (board_A says 15.0; Tier 1 verification says changelog 15.4) vs APK scheduler has a speed limit only | board_A §4 #17; onedm_corrections A-0128; Tier1 A-0128 | Resolved: it is a speed limit; version is 15.4 |
| C7 | Grabber "single recursion level" vs numeric recursion level in APK | onedm_corrections B-0443 | Resolved in favour of APK (repackaged) |
| C8 | Settings tree: six vs eight browser sub-screens; Proxy section missing | onedm_corrections C-0317 | Resolved in favour of APK |
| C9 | Review counts 597K header vs 578K section | SRC-00471 re-read | Recorded both |
| C10 | Every APK finding vs genuine build | SRC-00010 provenance | OPEN → DT-002 |

## Unknowns and investigation tasks

| # | Unknown | Linked request |
|---|---|---|
| U1 | Whether the 1,369 APK rows (759 planned for R2) exist in the genuine 1DM / 1DM+ | DT-002 |
| U2 | Free-version limits: simultaneous downloads, parts, scheduler, proxy, per-download limiter, hashes, themes | DT-002 |
| U3 | Genuine settings screens (General, Advanced, Automation, Notifications, Overlay, Proxy, Retry, Torrent; browser screens) | DT-002 |
| U4 | Upgrade screen contents in the genuine free app | DT-002 |
| U5 | Real speed, resume after swipe-away, screen-off survival | DT-004 |
| U6 | Code-built lists: tile actions, downloader UA presets, backup categories, per-site setting names | **Not in DT-002's current steps** — needs a DT-002 amendment (screenshots of the open lists, IR-03 §7); until then NOT INVESTIGATED |
| U7 | jlibtorrent version; ffmpeg-kit build licence (LGPL vs GPL) | NOT INVESTIGATED (needs native library inspection; no request raised) |
| U8 | Which ad SDKs the free 1DM bundles | NOT INVESTIGATED (free APK not supplied) |
| U9 | FTP support at run time | **Not in DT-002's current steps**; not requested (would need the sponsor's agreement to add an FTP link) — UNKNOWN |
| U10 | Changelog before 11.0 (not published) | UNKNOWN — not available from vendor |

## What DT-002 must confirm (D-079(5))

*Sync pass (2026-11-18, evening): DT-002 was amended — items 7 and 8 (lines 1, 4, 5, 11; U6) are now steps 5–9, item 10 (U9, FTP) is optional step 10 at the sponsor's choice; the "In DT-002 now?" column below is as written before the amendment.*

Until these are confirmed on the genuine app, every item below stays provisional and schedules nothing.

| # | To confirm on the genuine 1DM / 1DM+ (Google Play build) | Rows or lines affected | In DT-002 now? |
|---|---|---|---|
| 1 | Every settings screen exists with the items read from the copy: General, Advanced, Automation, Notifications, Overlay, Proxy, Retry, Torrent | Checklist lines 2, 3, 10, 12; inventory; U3 | Yes (step 2) |
| 2 | Browser settings: General, Display, Media, Privacy, Advanced, Accessibility | Lines 2, 7, 13; U3 | Yes (step 2) |
| 3 | Upgrade / premium screen: what the paid version adds | U4; conflicts C3, C4 | Yes (step 3) — screenshot only, no purchase |
| 4 | Free-version limits: maximum parts and simultaneous downloads | U2; conflict C2 | Yes (step 4) |
| 5 | Version 20.0 or newer (About) | §3 | Yes (field 2) |
| 6 | That the 759 R2 rows (and the 774 master rows naming only the 1DM+ APK, D-091) exist in the genuine app | U1; C10; roadmap R2 hold | Yes (field 6, by the screenshots above); rows not visible on any requested screen stay held |
| 7 | Main list, row menus, Properties, Torrent details, long-press menus, error and status strings | Lines 1, 4, 5, 11 | **No** — needs a DT-002 amendment |
| 8 | Code-built lists (tile actions, UA presets, backup categories, per-site settings) | U6 | **No** — needs a DT-002 amendment |
| 9 | Scheduler and hashes in the free build | C3, C4 | Partly (upgrade screen) |
| 10 | FTP at run time | U9 | **No** — not requested |

## Tier 1 evidence verification (updated 2026-11-18 from the current file, after the D-079 relabel)

`04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` now separates CONFIRMED from LIKELY and records a verification basis per row. Its 1DM rows:

| Measure | 1DM rows (1,242) |
|---|---|
| Verification result | CONFIRMED 1,208; LIKELY 21; NOT FOUND 7; CONTRADICTED 3; NOT CHECKED 3 (price not shown; Lite changelog not re-fetched). A CONFIRMED result on a repackaged-source row is a reading result only and counts toward no verified status (D-079(5)) |
| Verification basis | Cross-reference through the merge map 346; APK delta row cited directly 787; source read directly by the Verifier 106; no source read 3 |
| Evidence class (after D-079) | D (static APK reading; repackaged source) 1,133 — all confidence Low; A 93 (vendor changelog / FAQ); E 12 (Play listings only, were A); C 1 (integrator source code); F 3 |
| Confidence (after D-079) | Low 1,143; High 76; Medium 23 |

CONTRADICTED: A-0128 (scheduler "download limit" came in changelog **15.4**, not 15.0 as board_A §4 #17 says, and the APK shows a speed limit — refines conflict C6); B-0443 (recursion level, = C7); C-0511 (12.8 removed Facebook and Instagram *downloads*, not "buttons"). NOT FOUND: A-0498 (APK named but no delta row mapped), B-0526 remux, B-0724 pause capture during Cloudflare checks (row overstates 18.0), C-0045 group by time, C-0222 adaptive icon, C-0235 community translation, C-0478 ad format. All NOT FOUND rows are carried as **UNKNOWN** for 1DM. Genuine-build confirmation for all APK rows remains DT-002 (see the table above).

## Coverage statement

Checklist lines inspected: 12 INSPECTED, 6 PARTIAL, 0 NOT INVESTIGATED of 18 — of the 12 INSPECTED, 5 (lines 1, 2, 4, 5, 11) rest only on the repackaged copy and 5 (6, 7, 8, 9, 14) partly; all such lines are **provisional pending DT-002** (D-079(5)) · Features by evidence class (import records after D-079, app_id contains AND-002): A 0 / B 0 / C 0 / D 1,235 (1,123 Low repackaged, 112 Medium provisional baseline) / E 5 / F 3 (total 1,243) · APK rows 1,369 (all D Low, repackaged source) · Merge map 578 MATCH / 778 NEW / 13 NOISE · Tier 1 verification: 1,208 CONFIRMED (reading result only), 21 LIKELY, 7 NOT FOUND, 3 CONTRADICTED, 3 NOT CHECKED · Rows counting toward verified / T0 / T1 status from the copy: none until DT-002 · Open questions: 10 (U1–U10; U6 and U9 not in DT-002's steps); conflicts 10 (5 open). Coverage is of discovered features in one repackaged copy; it is not a claim of 100 % of 1DM's features and not a claim about the genuine build.

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-02 merge counts; F-04 repackaged source; F-05 lines 3, 13 and provisional lines; F-16 HLS AES-128 wording; U6 / U9 not in DT-002 |
| Correction round (author side) | 2026-11-18 | Conditions applied under D-079(5) (see Correction log) | Admissibility of the cracked copy as a source (§8) — since ruled by D-082(1) (inadmissible; pointer only); re-check by a reviewer other than the author required (§15) |
| IR-05 (independent reviewer) | 2026-11-18 | F-02, F-05, F-16 closed; F-04 partly closed | N-14: banner still said admissibility was for the Board and sponsor after D-082(1) had ruled |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | N-14 applied (log below) | Evidence stays provisional until DT-002 / genuine APK; re-check by a reviewer other than VR-C2 |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: D-079(5) repackaged-source banner added at the top; every checklist line carries a repackaged-source flag (15 lines provisional pending DT-002 — 10 rest only on the copy, 5 partly; 3 lines vendor-only); APK evidence relabelled D Low (repackaged) — 18 checklist and 42 inventory rows; Play listings A → E; lines 3 and 13 → PARTIAL (coverage 12 / 6 / 0); merge map corrected to the reviewed 578 / 778 / 13 (691 / 665 / 13 was the pre-review map); "What DT-002 must confirm" table added; U6 and U9 marked as not in DT-002's steps; HLS AES-128 sentence added in §8 terms; Tier 1 section updated to the current file and relabel; import counts after relabel; header, Arabic note and review record updated | Review F-02, F-04, F-05, F-16; D-079(4), (5); DT-002; `onedm_merge_map.csv` |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Note that DT-002 now covers lines 1, 4, 5, 11, U6 and (optionally) U9 | "What DT-002 must confirm" |

## Correction log — D-090 correction round (VR-C2, 2026-11-18)

| # | Finding | Change made | Basis |
|---|---|---|---|
| 1 | IR-05 N-14 (F-04 wording) | Banner and review record no longer leave admissibility "for the Board and the sponsor": they cite D-082(1) (inadmissible; pointer only; genuine app is the only remedy; no further cracked copies) and D-088(5) | Decision_Log D-082(1), D-088(5) |
| 2 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
| 3 | Not changed | Labels, counts, held R2 rows and DT-002 links (IR-05 re-check: closed) | — |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Line 6 of the phone-test table: 775 → 774 master rows naming only the 1DM+ APK (D-091). Labels and verification results not changed. Final_Independent_Review_3.md IR8-05 | phone-test table, line 6 |
