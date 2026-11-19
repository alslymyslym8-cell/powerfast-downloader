# Batch 1Y - Follow-up Discovery for Categories Left Open by Batch 1X

| Field | Value |
|---|---|
| Phase | 1 (Discovery), Wave 1 download domain - follow-up batch 1Y |
| Owner role | Discovery team |
| Date | 2026-11-18 |
| Status | DRAFT - fast track D-075, not yet reviewed |
| Inputs | `FAST_TRACK_BRIEF.md`; `01_COMPETITOR_DISCOVERY/Batch_1X_Independent_Search_Report.md` (§5, §6); `PROJECT_CONTROL/APPLICATION_REGISTRY.csv`, `APPLICATION_REGISTRY_wave1_new.csv`, `APPLICATION_REGISTRY_1X_new.csv`, `TECHNOLOGY_REGISTRY_wave1_new.csv`; `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` (515 rows, read only) |
| Output | `PROJECT_CONTROL/APPLICATION_REGISTRY_1Y_new.csv` (69 rows, live registry header) |
| Limits | 34 WebSearch queries, about 30 WebFetch reads, GitHub search API for stars, last push and licence. Huawei AppGallery, Xiaomi GetApps, Coolapk and HarmonyOS NEXT store pages were **not reachable**. Many rows rest on search-result titles only; they say so. Nothing was installed or tested. Worldwide exhaustiveness is not claimed (§9a). |

**ملخص بالعربية.** هذه الدفعة (1Y) تابعت الفئات التي تركتها الدفعة 1X مفتوحة. وجدنا 69 سجلاً جديداً، منها خمسة مرشحين مؤقتين للمستوى الثاني: أداة res-downloader الصينية لالتقاط موارد الشبكة (21 ألف نجمة على GitHub)، وثلاث إضافات متصفح لتنزيل البث (HLS Downloader، وMedia Downloader Unleashed التي تعمل في Firefox على أندرويد، وMAX Video Downloader)، وتطبيق "حمّل" السعودي لإدارة التنزيلات (نحو 309 آلاف تقييم). وتأكدنا أن تاريخ تطبيق Xunlei للأندرويد في السجل (2022) قديم، فالإصدار الحالي V25.2.10 بتاريخ 2026-08-28. نوصي بإبقاء فئات إضافات المتصفح والصينية والعربية مفتوحة، وبإيقاف فئة مواقع التنزيل عبر الويب مؤقتاً، وبتمريرة خفيفة أخيرة لفئة التورنت.

## 1. Method

- **Exclusion check first.** Every candidate was matched by name, package, repository slug and URL against the five files above with a substring search, then by an automatic exact-name and URL check on the final CSV (0 duplicates). Another agent is merging 1X into the wave-1 file now; this batch only read those files.
- **IDs.** The highest IDs anywhere in the project CSVs were AND-113, DSK-243, ADJ-164 and TEC-143 (all from the 1X file). 1Y continues from AND-114, DSK-244, ADJ-165 and TEC-144. No collision was found.
- **Sources by category.**
  - (a) Tencent YYB app pages (`sj.qq.com`), Chinese-language searches for Coolapk, Huawei AppGallery, Xiaomi, HarmonyOS, m3u8 and cloud-drive downloaders, plus sspai, bilibili and V2EX.
  - (b) Chrome Web Store, Firefox Add-ons (AMO), Edge Add-ons, and Chinese searches for Cat-Catch alternatives.
  - (c) AlternativeTo (BitTorrent v2 list, torrent-client news), LinuxLinks BitTorrent tag, FrostWire blog, lib.rs/GitHub, Show HN and Product Hunt.
  - (d) ahrefstop competitor list for savefrom.net, AlternativeTo SaveFrom page, TorrentFreak.
  - (e) Japanese, Korean, Vietnamese, Indonesian, Arabic, Spanish (LatAm) and Brazilian Portuguese searches, AppGoblin and App Store pages.
- **Tiers** follow §23. Every row in the CSV has a specific tier reason. Web-service downloaders carry a legal/terms flag; circumvention is not evaluated as a feature.

## 2. Per-category counts

"Found" counts distinct products this batch identified as in scope. "Already registered" means the product (any edition) already has an ID.

| Category | Found | Already registered | New (in 1Y CSV) | New at provisional Tier 1-2 |
|---|---|---|---|---|
| (a) Chinese stores and ecosystems | 19 | 12 | 7 | 1 (res-downloader) |
| (b) Browser extensions | 28 | 11 | 17 | 3 (HLS Downloader, Media Downloader Unleashed, MAX Video Downloader) |
| (c) P2P / BitTorrent clients | 33 | 19 | 14 | 0 |
| (d) Web / online downloaders (SaveFrom class) | 15 | 4 | 11 | 0 |
| (e) Regional: Arabic | 10 | 3 | 7 | 1 (Hammel / حمّل) |
| (e) Regional: Japanese | 6 | 2 | 4 | 0 |
| (e) Regional: Korean | 6 | 4 | 2 | 0 |
| (e) Regional: Vietnamese | 7 | 3 | 4 | 0 |
| (e) Regional: Indonesian | 2 | 2 | 0 | 0 |
| (e) Regional: Latin America (Spanish, Portuguese) | 9 | 6 | 3 | 0 |
| **Total** | **135** | **66** | **69** | **5** |

Already-registered matches, by category:
- (a) Xunlei Android (AND-050), Xunlei Cloud Drive (ADJ-119), Quark Drive (ADJ-120), SuperX Video Downloader (AND-058, F-Droid 0.9.1.4 of 2026-11-11), Motrix Next (DSK-013, now "Rayburst"), Motrix (DSK-005), FluxDown (AND-017/DSK-051), QNAP Download Station and Qget (ADJ-125/AND-095), Cat-Catch (DSK-221), N_m3u8DL (ADJ-005), LibreTorrent (AND-030), BiglyBT Android (AND-031).
- (b) Cat-Catch (DSK-221), FetchV (DSK-191), Video DownloadHelper (DSK-020), Video Downloader Plus (DSK-197), CocoCut (DSK-196), Video Downloader Professional (DSK-193), Live Stream Downloader (DSK-195), IDM integration modules (part of IDM, DSK-001), Download Master (DSK-061), FluxDown extension (DSK-051), Motrix WebExtension (DSK-201).
- (c) qBittorrent, Transmission, Deluge, BiglyBT, LibreTorrent, BitComet, rTorrent, PicoTorrent, libtorrent, jlibtorrent, rqbit, superseedr, PikaTorrent, porla, NanoTorrent, BATorrent, FrostWire Android, Gabut Download Manager, Captain qBit.
- (d) SaveFrom.net (ADJ-156), Y2Mate (ADJ-159), cobalt (ADJ-008), AllTube (ADJ-074).
- (e) ADM, SuperX, Snaptube (Arabic); TubeMate, Videoder (Japanese); LibreTorrent, Captain qBit, uTorrent Android, BitTorrent Android (Korean); Coc Coc (ADJ-117), ADM, an "IDM" Android listing (AND-039/AND-056 class, exact match NOT VERIFIED) (Vietnamese); Download Navi, KnightLoader (Indonesian); ADM, Download Accelerator Plus, Turbo DM, Loader Droid, Renkmobil DM (AND-014), Snaptube (LatAm).

## 3. Provisional Tier 1-2 candidates

| ID | Name | Proposed tier | Evidence |
|---|---|---|---|
| DSK-244 | res-downloader (putyy) | 2; Board to consider 1 | Has 21,351 stars, Apache-2.0, last push 2026-11-11 (GitHub search API). Repository description: one tool for WeChat Channels, mini-programs, Douyin, Kuaishou, Xiaohongshu, live streams, m3u8, Kugou and QQ Music. Its capture mechanism is NOT INVESTIGATED and must be read against the §24 safe-network consideration before audit. Legal/terms flag. Together with Cat-Catch, this is the second 20K+-star Chinese capture tool that earlier passes missed. |
| DSK-245 | HLS Downloader (puemos) | 2 | Has 2,771 stars, MIT, last push 2026-11-17. Detects m3u8 automatically, lets the user pick the rendition and audio track, and merges locally with ffmpeg.wasm. Builds for Firefox (Manifest V2) and Chromium (Manifest V3). Unencrypted streams only (brightcoding.dev, 2026-05-06). |
| DSK-246 | Media Downloader Unleashed!! | 2 | Version 4.3.0, updated 2026-11-12, 57,632 users, MIT. Captures m3u8 and mpd, and **runs in Firefox for Android** (AMO). This is a direct reference for capture inside a browser on Android. |
| DSK-247 | MAX Video Downloader | 2 | Version 2.51.1, updated 2026-11-10, 100,000 users, 5.0 from 2.5K ratings. Supports HLS, DASH, live recording, subtitle extraction and audio/video/subtitle merge. States no YouTube and no DRM support. Its optional desktop CoApp is said to be open source (Chrome Web Store). |
| AND-118 | إدارة الملفات (حمّل) - Hammel (Gyoom Designing, Saudi Arabia) | 2; Board may consider a regional-leader Tier 1 case | About 309K ratings at 4.65, store update 2026-11-11 (AppGoblin). Features: pause/resume, parallel and background downloads, one-tap download without pasting a link, documents by direct link. It is the largest Arabic-market download app found so far, and the sponsor's market is Arabic-speaking. |

## 4. Corrections to existing records (proposed; registries not edited)

| Record | Current value | Proposed change | Source |
|---|---|---|---|
| AND-050 Xunlei (Android) | "Last release in table 2022-10-11 (Wikipedia comparison)" | **Stale.** Tencent YYB shows V25.2.10 (build 25.2.10.195), updated 2026-08-28, developer 深圳市迅雷网络技术有限公司. Set maintenance to Active. | https://sj.qq.com/appdetail/com.xunlei.downloadprovider |
| ADJ-125 QNAP Download Station; AND-095 Qget | Maintenance UNKNOWN | QNAP confirmed end of maintenance on 2026-09-30; removal from app channels expected 2026-10-31. Mark both as discontinued. | https://sspai.com/post/118177 (2026-11-02) |
| AND-075 FrostWire (Android) | - | Version 3.0.12 (build 766, 2025-12-02) adds full BitTorrent v2 and hybrid support (jlibtorrent 2.0.12.7) and removes third-party ads. | FrostWire blog, 2025-11-30 |
| ADJ-159 Y2Mate | Web clone class | Y2mate.com, yt1s.com and 10 related ripping domains were shut down after IFPI enforcement (announced 2025-10-14). IFPI holds most of the domains. Mark as historical/legal precedent. | TorrentFreak, 2025-10-15 |
| AND-103 Xunlei private cloud | "Possibly part of Xunlei" | The Xunlei YYB page lists 迅雷网盘 (com.xunlei.tdmcloud) as a separate app. Its relation to ADJ-119 still needs checking. | sj.qq.com Xunlei page |
| Qualifying context for P2P records | - | Transmission 4.1 (2026-01-29) adds IPv6, µTP gains and sequential download. qBittorrent 5.3 was released 2026-10-21. | AlternativeTo news (headlines only) |

## 5. Seen but not registered

| Item | Reason |
|---|---|
| 迅雷融合版 (bilibili "Xunlei fusion edition") | An unofficial modified repack of AND-050. Not a product. Legal/terms risk. |
| Zoe (iOS, "m3u8解密合并") | Title only. The name claims m3u8 decryption, so any such capability would be "restricted or infeasible" (§23). Register only if the Board wants it as an example. |
| Chihaya, ExTracker | BitTorrent tracker server software, not clients (outside Wave 1 client scope). |
| mtorrent, xerus (lib.rs crates) | Library titles only. Left for a technology-registry pass. |
| kol.id, YouTubeGet | Identity unclear (kol.id appears only as a traffic competitor; YouTubeGet is a sponsored AlternativeTo slot with no details). |
| 9convert, yt1s, tomp3, utomp3, youtubepp, vidcombo and others | Part of the Y2Mate network shut down in October 2025. Recorded as a note on ADJ-159 instead of 10 rows. |
| HarmonyOS NEXT downloader apps | None found. ifanr (AppGallery redesign, 2024-12-18) and developer articles name no downloader. **NOT INVESTIGATED at store level.** |

## 6. Category notes

**(a) Chinese ecosystems.**
- Tencent YYB pages could be read. Several YYB pages returned server errors, including com.xunlei.tdmcloud and com.widdit.downloadmanager.
- Huawei AppGallery, Xiaomi GetApps and Coolapk store pages were not reached: searches returned help pages, App Store listings and APK mirrors. Zhihu and jb51 pages refuse fetches.
- The main miss is res-downloader. Store items are again clone-class and Tier 3.

**(b) Browser extensions.**
- Store searches show a long tail of m3u8 extensions. Eleven of them are title-only Tier 3 rows.
- Two techniques stand out for the Android WebView design: local merging with ffmpeg.wasm (HLS Downloader, media-sniffer-vibe), and Origin Private File System plus offscreen documents (Video Saver).
- Media Downloader Unleashed proves that browser-side capture works on Firefox for Android.

**(c) P2P.**
- Since 2024, new clients are mostly small Rust or terminal projects: TorrentNG, ftorrent, TorrentTUI, gosh-dl.
- Several terminal and web front-ends were also found: Torrra, qui, stig, tremc, Rustmission, Tewi, aria2tui.
- The established clients shipped updates (BitTorrent v2 in FrostWire Android, Transmission 4.1, qBittorrent 5.3), which are corrections, not new candidates.
- TorrentNG's qBittorrent/Transmission/Deluge-compatible APIs and ftorrent's BitTorrent+WebTorrent bridge are worth one line each in the innovation list. Both are too small for Tier 2.

**(d) Web downloaders.**
- The SaveFrom class is dominated by single-platform sites (TikTok, Instagram, Facebook). Traffic figures come from an undated ahrefstop page.
- All rows carry the legal/terms flag, and the class is held at Tier 2 by SaveFrom.net (ADJ-156). The class adds no download-engine feature beyond "paste a link" and server-side extraction.
- The 2025 IFPI action is a legal precedent for §23 records.

**(e) Regional.**
- **Arabic** produced the only regional Tier 2: Hammel. It also produced several Play/iOS listings known by title only.
- **Japanese, Korean and Vietnamese** results were mostly iOS "video saver" apps and global apps. Clipbox+ is the one Japanese-origin Android name.
- **Indonesian** results returned only registered apps and spam pages.
- **LatAm** results were global roundups. Note that the Spanish internetpasoapaso list is dated 2022 despite a "2026" title.

## 9a. Close-or-keep-open recommendation per category (§9a)

The strongest permitted wording for any paused category is "discovery paused, coverage as reported".

| Category | 1Y adds Tier 1/2? | Recommendation |
|---|---|---|
| (a) Chinese stores and ecosystems | **Yes** (res-downloader) | **Keep open.** Store-level coverage of Huawei AppGallery, Xiaomi, Coolapk and HarmonyOS NEXT is still NOT INVESTIGATED, so this is a tool and access gap, not saturation. The next pass should use another method: GitHub/Gitee Chinese topic tracing (stars over 1K) and APK-mirror listings for Coolapk apps. |
| (b) Browser extensions | **Yes** (3) | **Keep open.** Run one more pass sorted by user count on the Chrome Web Store, AMO and Edge, plus Firefox-for-Android add-ons specifically. Two successive clean passes are needed. |
| (c) P2P / BitTorrent clients | No (14 new, all Tier 3) | **Keep open, light.** This is the first clean pass after 1X added superseedr. §9a condition 1 needs one more pass with a different method, such as Android-client BitTorrent v2 status from changelogs and F-Droid. Then pause. |
| (d) Web / online downloaders | No (11 new, all Tier 3, all legal-flagged) | **Pause** ("discovery paused, coverage as reported"), subject to Board agreement that this low-value, high-legal-risk class does not need a second clean pass. SaveFrom.net (ADJ-156) and cobalt (ADJ-008) represent it. |
| (e) Arabic | **Yes** (Hammel) | **Keep open.** Run a dedicated Arabic Google Play pass (AppGoblin/Play category pages, Saudi/Egypt/UAE charts). This is the sponsor's home market, and only one pass has been made. |
| (e) Japanese, Korean, Vietnamese | No | **Pause conditionally, recorded as a gap.** Local results are iOS savers and global apps. Absence of local Android download managers is not proven (§1.4). |
| (e) Indonesian | No (0 new) | **Pause conditionally, recorded as a gap.** Same reason. |
| (e) Latin America | No | **Pause conditionally, recorded as a gap.** Same reason. |

## 10. Files

- `PROJECT_CONTROL/APPLICATION_REGISTRY_1Y_new.csv`
  - 69 rows: AND-114 to AND-129, DSK-244 to DSK-267, ADJ-165 to ADJ-192, TEC-144.
  - The header is identical to `APPLICATION_REGISTRY.csv` (19 columns).
  - Checked with Python's csv module: consistent widths, unique IDs, no collision with any ID in the project CSVs, and no exact name or URL duplicate.
  - TEC-144 is a library placed here only because one file was asked for. Move it to the technology registry on merge.
- No other project file was edited.
