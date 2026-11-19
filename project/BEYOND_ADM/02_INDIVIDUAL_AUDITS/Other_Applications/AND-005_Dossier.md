# Application Dossier — Turbo Download Manager (Android)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); short form, every section present |
| Owner role | Team A, Android download managers (Deliverables Map row 3); verifier Team B |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS (short form). Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `turbodm_android_apk.md` (static APK reading 8.05, 241 rows); `turbodm_apk_delta.csv`; `turbodm_merge_map.csv` as of 18:27 after merge review 2 (187 MATCH, 42 NEW, 12 NOISE); `turbodm_merge_review2.csv`, `merge_review2_summary.md`; `team4_android.md` §2 and open item 7; `baseline_master.csv` (rebuilt 18:27, 2,738 rows) rows naming Turbo (230); `PROJECT_CONTROL/DEVICE_TESTS/DT-003.md` |
| Limits | Nothing was installed or run. Code is R8-obfuscated: engine findings rest on string constants and framework method references. The Google Play listing could not be read by team4 and was not fetched here; no official vendor page was found. `Tier1_Evidence_Verification.csv` holds no Turbo rows (it covers ADM, 1DM, IDM, FDM Android, FDM desktop and JDownloader only). SRC / EV IDs not assigned; local labels S1–S7 |

**ملخص عربي.** ملف تدقيق مختصر لتطبيق Turbo Download Manager للمطوّر Point Blank (الحزمة com.okythoos.android.tdmpro)، الإصدار 8.05، مبني على قراءة ثابتة للـ APK. أهم ما فيه: ميزة «تعزيز الشبكات المتعددة» التي توزّع اتصالات التحميل الواحد على الواي فاي وبيانات الجوال معاً. الشيفرة تُظهر أن التطبيق يعدّد الشبكات النشطة (getAllNetworks) ويربط كل اتصال بشبكة محددة، لكنها لا تُظهر أي طلب لتشغيل شبكة الجوال (requestNetwork)، أي أنه يعتمد على أن يُبقي النظام بيانات الجوال نشطة بجانب الواي فاي؛ والسلوك الفعلي يحتاج هاتفاً — وهذا موضوع طلب الاختبار DT-003. اسم «Turbo» لا يعني تحميلاً من مصادر متعددة: هو فقط خيار «استخدام كل الاتصالات المفتوحة». الحدود: 1–9 اتصالات لكل ملف (افتراضي 3)، و1–4 تحميلات متزامنة (افتراضي 1). يدعم HTTP وHTTPS وdata: فقط؛ لا FTP ولا تورنت ولا جدولة. فيه إعلانات AdMob، ولا ترجمة عربية للتطبيق.

Application ID: AND-005 · Team: A · Lead Analyst: A-T1 (overnight fast-track agent) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: 2A (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED. 14 claims checked, 0 failed, 1 partial (13 confirmed). Sources, all read-only: `/home/claude/apk_out/tdm/` (manifest_info.json, AndroidManifest.xml, extracted/integers.xml, dexstrings.tsv, code.tsv, app_strings.tsv, xml/), `turbodm_apk_delta.csv` and `turbodm_merge_map.csv`. Labels: D-079 conforms (static reading D Medium, 'likely' D Low, no class C, third-party pages D). D-090: no class A or C claim rests on a summarised fetch. Short form confirmed. Partial: the import count is out of date after the 20:55 sync pass (condition V-01).**

## Evidence-class rule

Board ruling D-079 (Decision_Log) applies. Items read statically from the APK (preference XML, layouts, manifest, strings) → **D, confidence Medium**; class C is reserved for readable source code and is not used here. Items the APK reader only inferred from symbols or code strings (S2 status "likely") → **D, confidence Low**; they cannot by themselves establish a T0 or confirmed status. Third-party listings quoted by team4 (APKMirror, Malavida) → D. Store listings and marketing pages → E. Device testing → B, none yet (DT-003 open). Per-row class follows the S2 status column (176 confirmed → D Medium, 65 likely → D Low); conflict C9 records the S1 census difference.

## Sources

| Label | Source | Version | Access date |
|---|---|---|---|
| S1 | `/home/claude/research/turbodm_android_apk.md` | 8.05, versionCode 805 | 2026-11-18 |
| S2 | `/home/claude/research/turbodm_apk_delta.csv` (TDM-0001…0241) | 8.05 | 2026-11-18 |
| S3 | `/home/claude/research/turbodm_merge_map.csv` (18:27, after merge review 2), `turbodm_merge_review.csv`, `turbodm_merge_review2.csv`, `merge_review2_summary.md`; earlier states `turbodm_merge_map_before_review.csv`, `turbodm_merge_map_before_review2.csv` | 8.05 | 2026-11-18 |
| S4 | `/home/claude/research/team4_android.md` §2 (APKMirror https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 ; Malavida https://malavida.com/en/soft/turbo-download-manager/android ; IzzyOnDroid list) | Last build 8.05, 29 Aug 2024 | 2026-11-18 (team4) |
| S5 | `/home/claude/out/baseline_master.csv` (file time 18:27, 2,738 rows; 230 rows naming Turbo) | — | 2026-11-18 |
| S6 | `PROJECT_CONTROL/DEVICE_TESTS/DT-003.md` | — | 2026-11-18 |
| S7 | Online FAQ pointblankstudio.weebly.com (URL found in the APK, TDM-0174); not fetched | — | — |

Proposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00060 (the APK itself SRC-00012); S2 SRC-00061; S3 SRC-00062, SRC-00064 (review-2 files not yet registered); S4 SRC-00050 (APKMirror SRC-00561, Malavida SRC-00444); S5 SRC-00066; S6 project file; S7 not registered.

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED (static: queue, drawer, browser launcher) | D | TDM-0148–0151, 0207 |
| 2 | Every settings screen and submenu | INSPECTED: 13 preference XML files, 70 entries | D | S1 §2 census |
| 3 | Advanced and expert settings | PARTIAL: 28 hidden keys read in code but not declared; their effects are unknown (same keys as line 12) | D | TDM-0092–0103; S1 §7 |
| 4 | Hidden, contextual, long-press actions | PARTIAL: browser link and image long-press menus read; download long-press menu is built in code, order unknown | D | TDM-0223, 0224; S1 §13 |
| 5 | Task details and context menus | PARTIAL: properties dialog, actions from strings; menu order unknown | D | TDM-0156–0171 |
| 6 | Queue management and scheduling | INSPECTED: queue, concurrency 1–4, periodic queue retry; no scheduler | D | TDM-0002, 0019, 0020, 0147, 0172 |
| 7 | Browser integrations and extensions | INSPECTED (static): Turbo Browser, VIEW and SEND handlers | D | TDM-0194–0228 |
| 8 | Protocols and file formats | INSPECTED: HTTP, HTTPS, data:; FTP / FTPS rejected | D | TDM-0107–0109 |
| 9 | Import and export | INSPECTED: no list or settings export; block-list import only | D | TDM-0091, 0219 |
| 10 | Notifications and background behavior | PARTIAL: settings and service read; real behaviour untested (DT-003) | D | TDM-0047–0058, 0126–0128 |
| 11 | Error handling and recovery | INSPECTED (static) | D | TDM-0017–0023, 0106, 0119–0122 |
| 12 | Advanced configuration | PARTIAL: hidden engine flags' effects unknown | D | TDM-0092–0103 |
| 13 | Accessibility and customization | PARTIAL: no dark theme, five languages, supportsRtl; TalkBack NOT INVESTIGATED | D | TDM-0237, 0238 |
| 14 | Developer APIs and integrations | INSPECTED: no public API; service not exported; intent extras of the prompt activity | D | TDM-0127, 0197 |
| 15 | Release-note-only features | NOT INVESTIGATED: Play "What's new" not readable (team4) | — | S4 |
| 16 | Documentation, source code or testing discoveries | INSPECTED (static APK) | D | S1 |
| 17 | Release history | NOT INVESTIGATED (only "last build 8.05, 29 Aug 2024, Android 14 compatibility" via team4) | — | S4 |
| 18 | Developer documentation | NOT INVESTIGATED: none known; online FAQ URL not fetched | — | S7 |

## Screen and setting inventory

| Screen or menu | Path | Items found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Turbo Browser (launcher) | App icon | Tabs tray, address bar with autocomplete, find in page, menu: Desktop Site, Set as Home, Share Webpage, Back / Forward / Refresh / Stop, Add to Homescreen, Block Domain | INSPECTED | D | TDM-0207–0217 |
| Browser link long-press | Long-press link | Open in New Window, Save Link As, Copy, Share Link, Add to Bookmarks, Get Files From Link, Block Link | INSPECTED | D | TDM-0223 |
| Browser image long-press | Long-press image | Save Image, Save Image Normal, Share Image Link, Add to Bookmarks, Block Image | INSPECTED | D | TDM-0224 |
| Navigation drawer | ☰ | Turbo Browser, Downloads, History, Media Library, Settings; total speed | INSPECTED | D | TDM-0150, 0151 |
| Downloads (queue) | Drawer → Downloads | Rows with network icons and segmented progress; Start / Queue / Pause / Resume / Cancel / Remove / Remove and Delete / Restart / Reset; multi-select; sort; properties; rename; Move To; open / share / copy; checksum; Update URL; Show Error | PARTIAL (menu order unknown) | D | TDM-0148–0173 |
| Add Download dialog | Share / VIEW link, or add | URL, Save As, directory, size, Threads button, network spinner (hidden flag), Save / Cancel | INSPECTED | D | TDM-0152, 0142 |
| Threads chooser | Add dialog → Threads | Max Connections, Max Downloads, Max Speed | INSPECTED | D | TDM-0153 |
| Get Files from Webpage | Browser or link | Result list with filters (file type, text, terms, regex), batch download | INSPECTED | D | TDM-0198–0205 |
| History | Drawer | Finished downloads, search, paging | INSPECTED | D | TDM-0178 |
| Media Library | Drawer | Categories, search, list / grid | INSPECTED | D | TDM-0179, 0180 |
| Media player, image viewer, text / HTML viewer | Open a file | Player with stream-and-download mode; photo viewer; text viewer | INSPECTED | D | TDM-0187–0193 |
| Turbo Download Exporter | Move To | File and overall progress | INSPECTED | D | TDM-0168 |
| Directory / file picker | Storage settings or Save As | Path, new folder, select | INSPECTED | D | TDM-0182 |
| Settings home | Drawer → Settings | Settings Categories (Downloads, Web Browser, Storage, Thumbnails, Notifications, User Interface) and Service Preferences (Keep Alive, Auto Retry, Background) | INSPECTED | D | TDM-0087 |
| Settings → Downloads | Settings | Max Connections 1–9 (3); Max Downloads 1–4 (1); Max Speed; Multiple Network Boost (4 modes, default Any (Single)); User Defined Networks; Enable Wifi and Mobile shortcut; Maximize All Open Connections (on); Buffer Size (32 KiB) | INSPECTED | D | TDM-0001–0012 |
| Settings → Keep Alive | Settings | Keep Wifi On; Read Timeout 20–60 s; Keep Alive (off); Defensive Connection (on) | INSPECTED | D | TDM-0013–0016 |
| Settings → Auto Retry | Settings | Reconnect on disconnect; retry when Internet returns; periodic queue retry (2–60 min); Wi-Fi only on auto-retry; max trials 1–20 (5) | INSPECTED | D | TDM-0017–0023 |
| Settings → Background | Settings | Keep Wi-Fi on during sleep; Background Mobile Data status; Battery Optimization; Battery Saver | INSPECTED | D | TDM-0024–0028 |
| Settings → Storage | Settings | Save directory; preallocate; title options; add to Media Library; SAF / SD access | INSPECTED | D | TDM-0029–0036 |
| Settings → Thumbnails | Settings | 10 thumbnail and preview options | INSPECTED | D | TDM-0037–0046 |
| Settings → Notifications | Settings | Enable; per-download; on start / completion / fail; sound; vibration; lights; lock-screen info | INSPECTED | D | TDM-0047–0055 |
| Settings → User Interface | Settings | Show Detail Progress; Speed Format | INSPECTED | D | TDM-0059, 0060 |
| Settings → Web Browser | Settings | Home Page; Search Engine (Google / DuckDuckGo / Bing); Address Bar Position; JavaScript; cookies; third-party cookies; Block Manager; aggressive popup blocking; no popups; no images; clear history / cookies / cache | INSPECTED | D | TDM-0069–0081 |
| Block Manager | Browser settings / menu | Domain allow / block list; hosts-format import | INSPECTED | D | TDM-0218–0220 |
| Bookmarks, Web history | Browser menu | Lists with search | INSPECTED | D | TDM-0211, 0212 |
| Empty settings shells (Debug, Search for Embedded Links, Service) | Not reachable in practice | Category titles only | INSPECTED | D | TDM-0088–0090 |
| Language dialog | Main menu → Language | en, es, fr, it, pt | INSPECTED | D | TDM-0068 |
| EULA, Privacy Policy, Licences | First run / menu | Accept / not accept; links | INSPECTED | D | TDM-0177 |
| Widget, tile, shortcuts | — | None declared | INSPECTED (absence) | D | TDM-0235 |

## Sections

1. **Identity and developer.** Turbo Download Manager, publisher Point Blank, package `com.okythoos.android.tdmpro` (S1 header; S4). Proprietary; a 2026 list calling it open source is believed wrong, no repository found (S4).
2. **Platforms.** Android only; minSdk 26, targetSdk 34; largeHeap; supportsRtl (TDM-0236).
3. **Version and research date.** 8.05 (versionCode 805); team4 reports 8.05 as the last build (29 Aug 2024) (S4). Research date 2026-11-18.
4. **Official documentation.** Only an in-app help text and an online FAQ on pointblankstudio.weebly.com in five languages (TDM-0174, not fetched). Play listing not read (team4 could not open it).
5. **Complete feature inventory.** 241 rows TDM-0001…TDM-0241 are in S2 with per-row confidence; in this short-form dossier they are summarised by group. Classes (D-079): D Medium for the 176 rows S2 marks confirmed; D Low for the 65 rows S2 marks likely. S1 §2 counts 185 confirmed (preference XML 69, strings 73, manifest 17, layouts 26) and 56 inferred; the two sources differ by 9 rows (conflict C9). EV IDs not assigned. Master-list result in the current map (S3, 18:27, after merge review 2): **187 MATCH, 42 NEW, 12 NOISE**. Earlier states: 195 / 34 / 12 before review 1; 190 / 39 / 12 after review 1 (09:21). Merge review 2 checked all 190 MATCH rows and changed 16 (8.4 %); TDM-0127, TDM-0143 and TDM-0230 became NEW. The current master (18:27) has 230 rows naming Turbo: 182 matched rows labelled "Turbo Download Manager 8.05 (APK)", 42 new APK rows, and 6 rows naming Turbo only from market research. (IR-03's 239 was a recount of the earlier master.)

   | Group | ID range | Rows | Classes (D-079) |
   |---|---|---|---|
   | Settings: Downloads, Keep Alive, Auto Retry, Background, Storage, Thumbnails, Notifications, UI | TDM-0001–0067 | 67 | D Medium 59 / D Low 8 (S2 status column) |
   | Main menu, Web Browser settings, settings home, empty shells | TDM-0068–0091 | 24 | D Medium 19 / D Low 5 (S2 status column) |
   | Hidden engine flags | TDM-0092–0103 | 12 | D Medium 0 / D Low 12 (S2 status column) |
   | Download engine | TDM-0104–0134 | 31 | D Medium 17 / D Low 14 (S2 status column) |
   | Multi-network | TDM-0135–0147 | 13 | D Medium 6 / D Low 7 (S2 status column) |
   | Queue screen | TDM-0148–0177 | 30 | D Medium 29 / D Low 1 (S2 status column) |
   | History, Media Library, files | TDM-0178–0186 | 9 | D Medium 8 / D Low 1 (S2 status column) |
   | Media player and viewers | TDM-0187–0193 | 7 | D Medium 4 / D Low 3 (S2 status column) |
   | Capture and link grabber | TDM-0194–0206 | 13 | D Medium 8 / D Low 5 (S2 status column) |
   | Turbo Browser | TDM-0207–0228 | 22 | D Medium 16 / D Low 6 (S2 status column) |
   | Platform, manifest, monetisation | TDM-0229–0241 | 13 | D Medium 10 / D Low 3 (S2 status column) |
6. **Advanced features.** Multiple Network Boost with four modes and a user-defined network list (TDM-0004–0010, 0135–0143); per-download connections and speed (TDM-0131); segmented engine with per-chunk state in SQLite (TDM-0104, 0125); periodic queue retry by alarm (TDM-0019, 0147); page link grabber with regex filters and iframe scan (TDM-0198–0201); browser block manager with hosts-list import (TDM-0218, 0219).
7. **Small features and settings.** Network icons on each row (TDM-0139); "Defensive Connection" for servers that dislike multiple connections (TDM-0016); Wi-Fi-only on auto-retry (TDM-0021); background-restriction and battery status shortcuts (TDM-0025–0027); ten-tip failure checklist (TDM-0121); lock-screen notification detail level (TDM-0055); speed in MB/s or Mbit/s (TDM-0060); notification lights (TDM-0054).
8. **Hidden or less obvious capabilities.** 28 hidden keys: HTTP client selector Native / OkHttp / Custom (default custom socket client), chunk splitting, connection balancer, trust-all-SSL (default off), private storage, User-Agent Android / Desktop, cookie and tracking policy, notification tap action, priority, add mode (TDM-0058, 0061–0067, 0082, 0083, 0092–0103). 250 of 686 app strings are unreferenced (dormant upload, plugins, overwrite policy) (S1 §6). Whether any hidden key is reachable: UNKNOWN.
9. **Download engine technologies.** Own segmented HTTP engine, default custom socket client subclassing HttpURLConnection with SNI (TDM-0092, D); Range resume with Last-Modified (TDM-0105); Content-Disposition naming (TDM-0110); manual redirects (TDM-0115); unknown-size transfers on one connection (TDM-0117); per-Network socket binding (TDM-0136, 0137); foreground service of type dataSync with wake and Wi-Fi locks (TDM-0126, 0128); SQLite databases TURBODOWNLOADER, TURBOBROWSER, FAVTURBODPRO (S1 §7). No OkHttp, ExoPlayer, FFmpeg or torrent library in the APK (S1 §9).
10. **Protocols and file types.** HTTP, HTTPS, `data:` (base64). FTP and FTPS are recognised only to be rejected (TDM-0107–0109). No torrent, magnet, HLS merger, Metalink or mirrors (TDM-0133, 0185; S1 §1). `.m3u8`, `ts`, `m4s` resources are tagged in the browser but not merged (TDM-0133).
11. **Browser integrations.** VIEW handler for http / https with any MIME on "Turbo Download"; second VIEW / SEND handler opening "Turbo Browser"; SEND text/plain; intent extras url, referer, originUrl, userAgent, pageTitle (TDM-0194–0197). Browser built on Mozilla Android Components over the system WebView, not GeckoView (TDM-0207). Browser cookies are passed to the downloader (TDM-0114).
12. **Automation capabilities.** Only auto-retry and periodic queue retry (AlarmManager.setAndAllowWhileIdle) plus connectivity / screen / power triggers (TDM-0017–0023, 0146, 0147). No scheduler (resolves master row B-0590), no boot receiver, no API.
13. **Interface and customization.** Single theme, no dark mode setting (TDM-0237, D); thumbnails size and quality (TDM-0039, 0040); address bar position (TDM-0071); list / grid in Media Library (TDM-0180); five languages; **Arabic app coverage effectively 0 %** — only library strings exist in `strings_ar.xml` (S1 §10).
14. **Performance characteristics.** No measurements. Limits: 9 connections per file, 4 simultaneous downloads, speed slider up to "MAX" (scale about 5 MB/s inferred from two constants), buffer up to 128 KiB (S1 §7). The app's own help admits interval retries may not work with the screen off on newer Android (TDM-0023). Multi-network speed effect: untested; DT-003.
15. **Security and privacy (six considerations).** Credential storage: HTTP Basic auth prompt; browser cookie store; storage encryption UNKNOWN; `allowBackup=false` (TDM-0091, 0123). Safe connections: browser SSL error prompt with Proceed; hidden trust-all-SSL key default off; `usesCleartextTraffic=true` (TDM-0096, 0225, 0234). Authentication: Basic only seen; HTTP auth can be switched off by a hidden key (TDM-0103). Data protection: 13 permissions incl. CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS; AdMob with UMP consent classes; legacy storage flag (TDM-0229–0232, 0240). File integrity: MD5, SHA-1, SHA-256 calculation, no compare field (TDM-0124). Archive extraction: none. No security testing done.
16. **Offline capabilities.** History, Media Library, player and viewers work on local files (TDM-0178–0193). Downloads wait and auto-retry when the Internet returns (TDM-0018).
17. **Limitations.** HTTP / HTTPS only; 1–4 simultaneous downloads; no scheduler; no proxy setting; no free-text User-Agent; YouTube hosts blocked (TDM-0129); no dark theme; no Arabic; no widget or tile; targetSdk 34 (older than current) (S1).
18. **Missing features.** Torrent, FTP, HLS merge, mirrors / multi-source, scheduler, proxy, settings backup, cloud, archive extraction (S1 §1, §8; TDM-0091, 0185).
19. **Pricing and licensing.** Free with AdMob banners on list screens; no billing library; "Upgrade" text dormant; package name ends in "tdmpro" yet shows ads (TDM-0239–0241, D Medium). Licence proprietary (S4, D). Payment infrastructure out of scope.
20. **Strengths and weaknesses.** Strengths: only app in the Android set that spreads one download over Wi-Fi and cellular (S4 line 1307); honest background-restriction shortcuts and troubleshooting tips; capable page link grabber. Weaknesses: narrow protocol set, low concurrency cap, ads, no scheduler, maintenance-only since 2024 (S4).
21. **Features worth adopting.** Multi-network modes including "User Defined" and the "need at least 2 active networks" rule (TDM-0004–0009, 0140); network icons per row (TDM-0139); background-restriction and battery status rows with shortcuts (TDM-0025–0027); Wi-Fi-only for auto-retry (TDM-0021); "Defensive Connection" fallback (TDM-0016); grabber regex filter (TDM-0199); failure checklist (TDM-0121).
22. **Features worth improving.** Multi-network: request and hold the cellular network explicitly and schedule segments per network by measured speed (our FR-036, segment `networkTag`); checksum: add compare-to-expected; notification tap action exposed instead of hidden.
23. **Features not worth implementing.** Trust-all-SSL switch (TDM-0096); dormant upload-to-Google-account code (TDM-0134); force-enable Wi-Fi texts (TDM-0145) — not allowed to normal apps on current Android per team3 §4 for similar toggles; empty settings shells.
24. **Technical feasibility on Android.** Everything Turbo does runs on minSdk 26 / targetSdk 34. Multi-network: Turbo enumerates active networks and binds sockets per `Network` but makes no `requestNetwork` call (TDM-0135, 0136), so it can only use cellular when the system already keeps it up beside Wi-Fi (hence its "Enable Wifi and Mobile" shortcut, TDM-0010). Our architecture lists multi-network as FR-036 (P1, R2) with `segment.networkTag` (Database_Design, System_Architecture line 483) and spike S10 — consistent. **Proposed note for Phase 9:** the Turbo evidence suggests the request-and-hold path (`ConnectivityManager.requestNetwork` for cellular while on Wi-Fi) must be part of S10, because the enumerate-only approach depends on device settings. Foreground service type: Turbo uses dataSync (TDM-0126), which ADR-005 also uses on Android 8–13 — consistent.

## Conflicts between sources

| # | Topic | Earlier claim | APK 8.05 | Resolution |
|---|---|---|---|---|
| C1 | Connections per file | 10 (Malavida, master A-0001) | 9 (`maxDownloadsConnsDefault`); unused 1–10 array | 9 in 8.05; master already corrected |
| C2 | "Turbo mode" | Unlocks max thread count (likely) | "Maximize All Open Connections", default on; thread cap is separate | Corrected wording (S1 §11, A-0017) |
| C3 | Custom User-Agent | Listed in B-0207 | Android / Desktop only, via hidden key and Desktop Site | Contradicted |
| C4 | Content block manager | Blocks images, ads and scripts | Domain allow / block list, popup blocking, image switch; no script or cosmetic filters | Partly contradicted |
| C5 | Scheduling | "unverified" (B-0590) | No scheduler; only periodic queue retry | Resolved: none |
| C6 | SDKs | AdMob + Firebase (IzzyOnDroid via team4) | AdMob + UMP; no Firebase SDK beyond gms measurement classes | Firebase contradicted |
| C7 | Open link in external browser | Listed (APKMirror) | String unreferenced; enum only | Unverified |
| C8 | Open source | One 2026 list | No repository; proprietary per team4 | Treated as wrong |
| C9 | Confirmed / inferred split | S1 §2 census: 185 confirmed, 56 inferred | S2 status column: 176 confirmed, 65 likely (9 rows differ) | Open. Per-row classes follow S2 (D-079 keys on the per-row "likely" status); the 9 rows need a re-read of S1 to settle (review F-17) |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-A5-01 | How cellular stays up beside Wi-Fi; whether mobile data is really used; what happens when Wi-Fi drops mid-download | **DT-003** (open) — exactly this |
| T-A5-02 | How connections are split across networks (per chunk, round-robin, by speed) | DT-003 screenshots of the download row with network icons and connection detail |
| T-A5-03 | Effect of "Maximize All Open Connections", connection balancer, chunk splitting | Not requested; could extend DT-003 |
| T-A5-04 | Max Speed slider scale | Not requested |
| T-A5-05 | Behaviour above 4 GB and on SD under scoped storage | Not requested |
| T-A5-06 | Whether hidden keys are reachable | Not requested |
| T-A5-07 | Whether consent form shows and which ad formats run | Not requested |

## Coverage statement

Checklist lines inspected: 9/18 (1, 2, 6, 7, 8, 9, 11, 14, 16); PARTIAL 6 (3, 4, 5, 10, 12, 13); NOT INVESTIGATED 3 (15, 17, 18) · Features by evidence class (241 APK rows, D-079): A 0 / B 0 / C 0 / D 241 (176 Medium, 65 Low) / E 0 / F 0 · Import records for AND-005 (`Feature_Traceability_import.csv`, exact app_id): 236 — D 234 (176 Medium, 58 Low), E 1, F 1 · Master list (18:27): 230 rows naming Turbo; map 187 MATCH / 42 NEW / 12 NOISE · Tier 1 verification: no Turbo rows in the file (NOT CHECKED) · Open questions: 7 (T-A5-01…07), two covered by DT-003; conflicts 9 (C9 open)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | Short-form dossier: per-row table kept in S2, not copied here |
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (short form) | F-02 merge counts (second request), F-01 evidence class, line 3 → PARTIAL, F-17 S1 / S2 split |
| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED. 14 claims checked, 0 failed, 1 partial. **Confirmed:** (1) package `com.okythoos.android.tdmpro`; (2) 8.05, versionCode 805, minSdk 26, targetSdk 34; (3) 13 permissions, including CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE and REQUEST_IGNORE_BATTERY_OPTIMIZATIONS; (4) `allowBackup=false`, `usesCleartextTraffic=true`, `supportsRtl`, `largeHeap`; (5) foreground service type 0x1 (dataSync); (6) `maxDownloadsConnsDefault` = 9; (7) FAQ URLs on pointblankstudio.weebly.com in the dex strings; (8) `getAllNetworks` is present and there is no `requestNetwork` in code.tsv or dexstrings.tsv; (9) 13 `settings_*.xml` preference files; (10) 686 app strings; (11) delta 241 rows, 176 confirmed and 65 likely; (12) all eleven group splits in §5; (13) merge map 187 MATCH / 42 NEW / 12 NOISE (file time 18:27). **Partial:** (14) import records with an exact app_id are now 240 (D 180 Medium, 58 Low; E 1; F 1) after the 20:55 sync pass, not 236 | V-01 (Low): refresh the import count in the coverage statement (owner: Team A) |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence classes relabelled per D-079 (C → D Medium; inferred → D Low; 43 checklist / inventory class cells and 11 group rows changed); merge counts set to the current map 187 / 42 / 12 and 230 master rows (were 195 / 34 / 12 and 240; IR-03 asked for 190 / 39 / 12 and 239, which merge review 2 at 18:27 has since superseded); line 3 → PARTIAL, line 17 class → "—"; conflict C9 added; Tier 1 status recorded; header status and review record updated | Review F-01, F-02, F-10, F-17; D-079; `turbodm_merge_map.csv` 18:27; `merge_review2_summary.md` |
| 2026-11-18 | Proposed SRC IDs from the import source registry listed under Sources (local labels kept until the live registries exist) | Review F-13 |
