# Batch 1Z - Final Discovery Pass for Categories Still Open

| Field | Value |
|---|---|
| Phase | 1 (Discovery), Wave 1 download domain - final pass 1Z |
| Owner role | Discovery team |
| Date | 2026-11-18 |
| Status | DRAFT - fast track D-075, not yet reviewed |
| Inputs | `FAST_TRACK_BRIEF.md`; `Batch_1X_Independent_Search_Report.md`; `Batch_1Y_Report.md` (§2, §6, §9a); `PROJECT_CONTROL/APPLICATION_REGISTRY.csv`, `_wave1_new.csv`, `_1X_new.csv`, `_1Y_new.csv`; `TECHNOLOGY_REGISTRY*.csv`; `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv`, `Batch_1X_blind_list.csv` (all read only); `IMPORT_PRE_PHASE1/RESEARCH_RECORDS/torrent_apps_apk.md` (Flud and tTorrent engine versions) |
| Output | `PROJECT_CONTROL/APPLICATION_REGISTRY_1Z_new.csv` (27 rows, live registry header) |
| Limits | 38 searches and fetches. Direct `curl` to the AMO API is blocked by the proxy (403); the AMO API was read through WebFetch, and long result pages were cut off after 10-15 items. Chrome Web Store search is robots-blocked; only some detail pages render. Edge Add-ons detail pages do not render (landing page only), so Edge rows are title-only. AppBrain and AppGoblin app pages often failed. Huawei AppGallery is robots-blocked; Xiaomi GetApps, Coolapk and HarmonyOS NEXT were again **not reachable**. Nothing was installed or tested. Worldwide exhaustiveness is not claimed (§9a). |

**ملخص بالعربية.** هذه هي الدفعة الأخيرة (1Z) للفئات المفتوحة، وبطريقة مختلفة عن 1X و1Y: قوائم ترتيب Google Play في السعودية ومصر، وترتيب الإضافات حسب عدد المستخدمين في متجر Firefox (بما فيه Firefox للأندرويد)، وسجلات التغييرات لعملاء التورنت على أندرويد. أضفنا 27 سجلاً جديداً: 5 تطبيقات من تمريرة Google Play العربية و22 إضافة متصفح، ولا شيء جديد في التورنت أو المتاجر الصينية. المرشحان المؤقتان للمستوى الثاني هما: تطبيق "All Video Downloader & Player" (نحو 393 مليون تثبيت، المرتبة 8 في أدوات السعودية، لكن مطوره من سنغافورة وليس عربياً)، وإضافة "Simple mass downloader" لجمع الروابط دفعة واحدة (100 ألف مستخدم). أهم تصحيح: تطبيق Flud أضاف دعم BitTorrent v2 والتورنت الهجين في الإصدار 2.0.1 (أبريل 2026)، بينما سجلاتنا تقول إنه لا يدعمه. لم نجد مطوراً عربياً جديداً على أندرويد؛ النتائج العربية كانت تطبيقات iOS. التوصية: إيقاف مؤقت لفئة التورنت بعد تحديث تقرير التغطية، وإبقاء الفئة العربية وإضافات المتصفح مفتوحة، وتسجيل المتاجر الصينية كفجوة وصول وليس كتشبع.

## 1. Method (different from 1X and 1Y)

| Category | 1X / 1Y method | 1Z method |
|---|---|---|
| (a) Arabic Google Play | Arabic web searches, AppGoblin title hits (1Y) | Store **charts**: AppBrain Google Play top-free rankings for Saudi Arabia (Tools, Video Players) and Egypt (Video Players), page 1 (ranks 1-100); AppGoblin app pages for installs and ratings; Arabic searches for Arabic-developer listings and Arabic torrent apps (F-Droid Arabic locale) |
| (b) Browser extensions | Store keyword searches and roundups (1Y) | **Sorted by user count**: AMO API `category=download-management&sort=users` for Firefox desktop and Firefox for Android (`app=android`), and keyword queries ("download manager", "link grabber") sorted by users; Chrome Web Store detail pages from `site:` searches; Edge Add-ons titles |
| (c) Android BitTorrent v2 | AlternativeTo, LinuxLinks, HN, Product Hunt (1Y) | **Changelogs and repositories**: APKMirror "What's new" pages, GitHub release notes (LibreTorrent), F-Droid and IzzyOnDroid package pages, AlternativeTo "BitTorrent v2 supported" list, earlier static APK reading |
| (d) Chinese stores | YYB pages, Chinese searches (1Y) | Direct AppGallery search URL, YYB topic page, Chinese search for Coolapk/Huawei/Xiaomi listings |

**Exclusion check.** Every candidate was searched by name, package, AMO slug, store ID and URL in all `APPLICATION_REGISTRY*.csv` files (including `_1X_new` and `_1Y_new`), `TECHNOLOGY_REGISTRY*.csv`, `Wave1_Discovery_Records.csv` and `Batch_1X_blind_list.csv`. The final CSV was then checked automatically for exact name and URL duplicates. That check caught two Edge extensions already registered by 1Y (DSK-256 Unlimited Video Downloader, DSK-257 Simple Video Downloader); they were removed and the IDs renumbered.

**IDs.** The highest IDs in any project CSV were AND-129, DSK-267, ADJ-192 and TEC-144 (1Y file). The Batch 1A/1B report names fallback ranges (AND-200, ADJ-200, TEC-300) that were never used. 1Z uses AND-130 to AND-134 and DSK-268 to DSK-289. No ADJ or TEC ID was needed.

**Tiers** follow §23. Every row carries a specific tier reason. Single-site and social downloaders carry a legal/terms flag. Proxy and similar access functions are not evaluated as features.

## 2. Per-category counts

"Found" counts distinct in-scope products this pass identified. "Already registered" means the product (any edition) already has an ID.

| Category | Found | Already registered | New (in 1Z CSV) | New at provisional Tier 1-2 |
|---|---|---|---|---|
| (a) Arabic Google Play pass | 9 | 4 | 5 (AND-130 to AND-134) | 1 (AND-130 All Video Downloader & Player) |
| (b) Browser extensions (Chrome, AMO incl. Firefox for Android, Edge) | 39 | 17 | 22 (DSK-268 to DSK-289) | 1 (DSK-268 Simple mass downloader) |
| (c) Android BitTorrent clients (v2 pass) | 17 | 17 | 0 | 0 |
| (d) Huawei AppGallery, Xiaomi GetApps, Coolapk, HarmonyOS NEXT | 1 (RxDownload, library) | 1 | 0 | 0 |
| **Total** | **66** | **39** | **27** | **2** |

Already-registered matches:
- (a) Downloader by AFTVnews (AND-036), Super-X (AND-058, Arabic F-Droid listing), Hammel / حمّل (AND-118), مقاطع فيديو (ADJ-185).
- (b) Video DownloadHelper (DSK-020), IDM Integration Module (part of DSK-001), SaveFrom.net helper (ADJ-156), DownThemAll (DSK-019), Video Downloader Professional (DSK-193), FDM official extension (part of DSK-003), Ant Video Downloader (DSK-158), Download with Ant Download Manager (part of DSK-060), Media Downloader Unleashed (DSK-246), Download Manager (S3) (DSK-214), Cat-Catch (DSK-221), FluxDown extension (DSK-051), Unlimited Video Downloader (DSK-256), Simple Video Downloader (DSK-257), Video Downloader Plus (DSK-197), CocoCut (DSK-196), Download Master (DSK-061).
- (c) LibreTorrent (AND-030), Flud (AND-028), tTorrent (AND-029), BiglyBT Android (AND-031), FrostWire (AND-075), µTorrent Android (AND-032), BitTorrent Android (AND-074), Vuze Android (AND-076), PikPak (ADJ-037), BitComet Android (AND-049), TorrDroid (AND-078), WeTorrent (AND-082), TorrServe (AND-085), qBitController (AND-090), TorrentSearch (AND-094), Torrents Digger (AND-093), DebForge (AND-097).
- (d) RxDownload (TEC-142).

### Top AMO download-management extensions by daily users (accessed 2026-11-18)

This list is the evidence for the user-count method. Ranks come from the AMO API sorted by users; only the first 14 items of the Firefox list and 15 of the Android list were readable.

| AMO list | Top items (daily users) | Status |
|---|---|---|
| Firefox desktop (5,717 results) | Video DownloadHelper 1,866,761; IDM Integration Module 580,500; Easy Youtube Video Downloader Express 463,677; SaveFrom.net helper 338,305; DownThemAll! 192,707; Video Downloader professional 139,954; FDM extension 117,981; Ant Video Downloader 68,102; YouTube Video and Audio Downloader (WebEx) 60,165; Media Downloader Unleashed 57,632 | Two new (Easy Youtube, WebEx); the rest registered |
| Firefox for Android (1,294 results) | Media Downloader Unleashed 57,632; Download Manager (S3) 52,307; Instagram Downloader 42,737; "Video DownloadHelper" (allinone copy) 31,978; YouTube Downloader (UDL Helper) 26,662; Video Downloader Pro 24,721; Image Downloader 22,185; Video Download 19,413; ImageAssistant 18,068; 猫抓 cat-catch 16,797; Image Picka 15,698; Youtube Download Tool 13,195 | Media Downloader Unleashed (DSK-246) still leads the Android list; no Android-specific download manager ranks above it |

## 3. Provisional Tier 1-2 candidates

| ID | Name | Proposed tier | Evidence |
|---|---|---|---|
| AND-130 | All Video Downloader & Player (QR Code Scanner., Singapore) | 2; Board may consider a category-leader Tier 1 case for player-plus-downloader apps | 393.1M installs, 4.50 from 2M ratings, store update 2026-10-08 (AppGoblin). Ranked 8 in AppBrain Saudi top-free Tools and 63 in Saudi Video Players. Description: player with background and multiple downloads, private password folder. It is not an Arabic-region developer. Supported sites NOT INVESTIGATED. Legal/terms flag. |
| DSK-268 | Simple mass downloader (George Prec, Chrome) | 2 | 100,000 users, 4.4 from 413 ratings, v0.906, updated 2026-08-10 (Chrome Web Store). Collects links from pages, selections, tabs, clipboard, local files and generated URL patterns; filters by type, size and text; rename masks; per-server limits and sequential mode; export to external download managers. It is the Chrome counterpart of DownThemAll (DSK-019). |

All other 25 rows are provisional Tier 3 (title-only, abandoned, single-site, clones or very small).

## 4. BitTorrent v2 (BEP 52) status on Android clients

"Yes" means a source states support; it was not tested. Engine facts from the earlier static APK reading are marked as such.

| ID | Client | v2 status | Version and date | Evidence |
|---|---|---|---|---|
| AND-030 | LibreTorrent | **Yes** (v2 and WebTorrent); can create v1, v2 and hybrid torrents | 4.1.1, F-Droid 2026-07-28 | F-Droid feature list: "BitTorrent 2.0 and WebTorrent support". GitHub release notes: 3.5.1 "Added the option to create V1/V2/hybrid torrents"; 4.0 moved to libtorrent4j 2.1.0-37; **4.1.1 "temporarily downgrade libtorrent4j to maintain support for Android 8.1 and below"** - the downgraded version is not stated, so v2 on that build is UNKNOWN for older Android. Release years not shown on the page. |
| AND-028 | Flud | **Yes** (v2 and hybrid), since 2.0.1 | 2.0.1, 2026-04-27; 2.0.2-beta01, 2026-05-05; APKMirror also lists 2.0.8 (title only) | APKMirror: "Added support for v2 torrents and hybrid torrents! Updated OpenSSL to 3.5.5". **Correction:** our records rest on Flud 1.8.3.1 (libtorrent 1.1.13, no v2); that is now stale. |
| AND-075 | FrostWire Android | **Yes** (v2 and hybrid) | 3.0.12, 2025-12-02 | FrostWire blog 2025-11-30 (recorded by 1Y); jlibtorrent 2.0.12.9 released 2026-05-14 (FrostWire blog title). |
| AND-031 | BiglyBT Android | **Yes** (BEP 52 listed); hybrid not stated | 1.3.4.3, 2023-10-05 on IzzyOnDroid (may lag the Play build) | IzzyOnDroid feature list: "v2 Torrent Support (BEP 52)". TorrentFreak headline: BiglyBT was the first client to support v2 (2020, title only). |
| AND-049 | BitComet Android | Listed as v2-capable; **Android edition NOT VERIFIED** | UNKNOWN | AlternativeTo list "BitTorrent v2 supported Torrent Clients" (updated 2025-11-30) lists BitComet with Windows, Mac and Android; list curator warns of reported adware. |
| AND-029 | tTorrent (Lite) | **No evidence of support** | Newest changelog seen 1.8.6, 2023-08-23 | Static APK read of 1.8.3: libtorrent 1.2.17, no v2 strings. The 1.8.6 changelog mentions no v2. |
| AND-032 | µTorrent Android | UNKNOWN | APKMirror lists 8.2.59 (title only) | No statement found. |
| AND-074 | BitTorrent Android | UNKNOWN | UNKNOWN | No statement found. |
| AND-076 | Vuze Android | No (inferred) | Last release 2017-11-02 (registry) | Last release predates the first v2 implementations (libtorrent 2.0 and BiglyBT, 2020). Inference, not a source statement. |
| ADJ-037 | PikPak | NOT INVESTIGATED | - | Cloud offline download; client-side v2 is not the relevant question. |
| AND-078, AND-082, AND-033, AND-034 | TorrDroid, WeTorrent, aTorrent, zetaTorrent | NOT INVESTIGATED | - | Budget. |

**Finding.** Among maintained Android clients, v2 support is now the norm (LibreTorrent, Flud, FrostWire, BiglyBT). tTorrent is the main exception found. This supports ADR-007 (libtorrent 2.0 line required, `Protocol_Transfer_Matrix_staging.csv` PRT-026) and lowers the uniqueness of v2 as a differentiator. LibreTorrent's temporary downgrade for Android 8.1 and below is a compatibility warning that is relevant to the minSdk 26 decision (D-076): Android 8.0/8.1 are API 26/27. Proposed: the Phase 9 owner should check which libtorrent4j line still runs on API 26-27.

## 5. Corrections to existing records (proposed; registries not edited)

| Record | Current value | Proposed change | Source |
|---|---|---|---|
| AND-028 Flud | Version 1.8.3.1 (APK read); engine libtorrent 1.1.13, "no v2" | Current line is 2.0.x; v2 and hybrid support since 2.0.1 (2026-04-27). Mark the APK reading as historical. | https://www.apkmirror.com/apk/delphi-softwares/flud/flud-torrent-downloader-2-0-2-beta01-release/ |
| AND-029 tTorrent | Version 1.8.3 (APK read) | A newer changelog exists (1.8.6, 2023-08-23: web-interface dark mode, target SDK 33). No v2 mention. | https://www.apkmirror.com/apk/tagsoft/ttorrent-lite-torrent-client/ttorrent-lite-torrent-client-1-8-6-release/ |
| AND-030 LibreTorrent | 4.1.1 (28 Jul 2026) | Add note: 4.1.1 temporarily downgrades libtorrent4j for Android 8.1 and below. | https://github.com/proninyaroslav/libretorrent/releases |
| AND-031 BiglyBT Android | Licence UNKNOWN | Add feature fact: BEP 52 support listed. | https://apt.izzysoft.de/fdroid/index/apk/com.biglybt.android.client?repo=main |
| DSK-020 Video DownloadHelper | - | Note a copycat AMO listing with the same name (slug video-downloadhelper-allinone, MIT, rating 2.47), registered as DSK-273 with an impersonation flag. | AMO API, accessed 2026-11-18 |

## 6. Seen but not registered

| Item | Reason |
|---|---|
| HDrezka Grabber (AMO, 607 users) | Single-site grabber for a streaming site whose licensing status is unknown; legal risk; not registered unless the Board wants it as a legal-risk example. |
| SingleFile, Obsidian Web Clipper, MarkDownload, Save image as Type | Page archiving, clipping or image-format tools, outside the download-module scope. |
| Proxy Browser (DS tools), Aura Browser, BrowseHere (Saudi Tools chart) | Browsers; a download function is not shown in the source. Proxy use is not evaluated. |
| Arabic iOS apps (طرب الفيديو, فيديو بلس, حفظ الفيديو و ادارة الملفات, One - فيديو بدون نت, بانوراما فيديو) | iOS only, title-level evidence; 1Y already registered the iOS example (ADJ-185). Kept as a note on the Arabic-developer gap. |
| APK downloader tools (dev.to roundup) | App-store APK fetchers, not download managers. |

## 7. Category notes

**(a) Arabic Google Play.**
- The Saudi Tools chart is the most useful view: 5 of its top 100 are downloaders (ranks 8, 23, 30, 75, 90). Four are global or clone-class apps; one (rank 30) is already registered.
- The Egypt Video Players page returned no downloader in its readable part.
- No new **Arabic-region developer** download app was found on Android. Arabic-language results were iOS savers. Hammel (AND-118, 1Y) remains the only Arabic-developer Tier 2. This is a finding, not proof of absence (§1.4).
- Charts for UAE, Iraq, Morocco and Algeria were NOT INVESTIGATED.

**(b) Browser extensions.**
- The user-count method confirms that the registered leaders are the real leaders (VDH, IDM module, SaveFrom helper, DownThemAll, FDM extension).
- New items are mainly single-site downloaders and batch image grabbers. The one feature-rich miss is Simple mass downloader on Chrome.
- On Firefox for Android, Media Downloader Unleashed (DSK-246) is the top download extension; the rest are single-site tools or copies.
- Chrome and Edge user counts are mostly unavailable to this environment (robots and rendering), so the Chrome/Edge side is weaker than the AMO side.

**(c) P2P.** No new Android client. The pass produced status facts and one significant correction (Flud).

**(d) Chinese stores.** AppGallery search is robots-blocked; the YYB topic page returned a server error; Chinese search returned Zhihu, YYB and an already-registered library. Xiaomi GetApps, Coolapk and HarmonyOS NEXT store listings: **not reachable**, third pass in a row.

## 9a. Close-or-keep-open recommendation per category

The strongest permitted wording for any paused category is "discovery paused, coverage as reported".

| Category | Pass history (Tier 1/2 added) | §9a conditions | Recommendation |
|---|---|---|---|
| (a) Arabic (Google Play) | 1Y: Hammel (T2). 1Z: AND-130 (T2, global developer found via Saudi chart) | (1) not met: 1Z added a Tier 2 | **Keep open, one light pass.** Use another method: AppBrain/AppGoblin charts for UAE, Egypt (Tools), Iraq and Morocco, and Arabic developer pages. If that pass adds no Tier 1/2, pause with the recorded gap that no Arabic-developer Android app beyond Hammel was found. |
| (b) Browser extensions | 1X: Cat-Catch. 1Y: 3 (T2). 1Z: Simple mass downloader (T2) | (1) not met | **Keep open.** Next method: GitHub topic tracing (webextension + download/m3u8/batch, stars over 500) and a Chrome user-count source that this environment can read. Chrome and Edge user counts are a recorded tool gap. |
| (c) P2P / BitTorrent clients | 1X: superseedr (T2). 1Y: none. 1Z: none (different method: Android changelogs and repositories) | (1) met by 1Y and 1Z. (2) the independent search 1X added superseedr before the two clean passes: Board to rule whether a fresh independent check is needed. (3) `Coverage_Report_Wave1_P2P.md` must be updated with 1Y/1Z counts and the v2 table. | **Pause - "discovery paused, coverage as reported"**, once the P2P coverage report is updated and the Board rules on condition 2. Apply the Flud correction first. |
| (d) Huawei AppGallery, Xiaomi GetApps, Coolapk, HarmonyOS NEXT | 1Y: res-downloader (T2, found via GitHub, not via these stores). 1Z: none | (1) not met (1Y added a Tier 2 in the Chinese category); store level NOT INVESTIGATED in three passes | **Keep open, blocked by access.** Do not record as paused or saturated. Park until a reachable source exists (a person with a device or a China-region browser, or a readable mirror). Record "store-level coverage NOT INVESTIGATED - access gap" in the coverage report. |

## 10. Files

- `PROJECT_CONTROL/APPLICATION_REGISTRY_1Z_new.csv`
  - 27 rows: AND-130 to AND-134, DSK-268 to DSK-289.
  - Header identical to `APPLICATION_REGISTRY.csv` (19 columns).
  - Checked with Python's csv module: equal widths, unique IDs, no collision with any ID in any project CSV, no exact name or URL duplicate against the registries and `Wave1_Discovery_Records.csv`, and a tier reason in every row.
- No other project file was edited.

## Sources (all accessed 2026-11-18)

AppBrain: https://www.appbrain.com/stats/google-play-rankings/top_free/tools/sa · https://www.appbrain.com/stats/google-play-rankings/top_free/video_players/sa · https://www.appbrain.com/stats/google-play-rankings/top_free/video_players/eg · AppGoblin: https://appgoblin.info/apps/videoplayer.videodownloader.downloader · AppFollow (title): https://apps.appfollow.io/android/mtsfh-lwkyl-wtnzyl-lfydyw/com.proxyvpn.downloader?country=sa · AMO API: `https://addons.mozilla.org/api/v5/addons/search/?category=download-management&sort=users&type=extension&app=firefox` and `...&app=android`, `?q=download%20manager&sort=users&app=android`, `?q=link%20grabber&sort=users&app=firefox` · Chrome Web Store: https://chromewebstore.google.com/detail/simple-mass-downloader/abdkkegmcbiomijcbdaodaflgehfffed · Edge Add-ons titles from search results (IDs in CSV) · https://alternativeto.net/lists/32585/bittorrent-v2-supported-torrent-clients · https://github.com/proninyaroslav/libretorrent/releases · https://f-droid.org/packages/org.proninyaroslav.libretorrent/ · https://apt.izzysoft.de/fdroid/index/apk/com.biglybt.android.client?repo=main · https://www.apkmirror.com/apk/delphi-softwares/flud/flud-torrent-downloader-2-0-2-beta01-release/ · https://www.apkmirror.com/apk/tagsoft/ttorrent-lite-torrent-client/ttorrent-lite-torrent-client-1-8-6-release/ · https://apkmirror.com/apk/proninyaroslav/libretorrent/libretorrent-2-0-release · https://dev.to/fludapp/7-best-free-torrent-apps-for-android-in-2025-that-actually-have-android-apps-3k3f (vendor-authored) · https://blog.frostwire.com/2026/05/14/jlibtorrent-2-0-12-9-is-out-86-upstream-fixes-v2-torrent-precision-and-sharper-nat-traversal/ (title) · https://torrentfreak.com/biglybt-is-the-first-torrent-client-to-support-the-bittorrent-v2-spec-201011/ (title) · AppGallery search (robots-disallowed): https://appgallery.huawei.com/search/下载器 · YYB topic (server error): https://sj.qq.com/topic/202872160
