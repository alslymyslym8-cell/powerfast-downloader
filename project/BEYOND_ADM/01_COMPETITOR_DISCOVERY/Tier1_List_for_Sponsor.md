# Proposed Tier 1 list, Tier 2 list and discovery status (Phase 1, Wave 1, download module)

| Field | Value |
|---|---|
| Phase | 1 — Discovery, correction round (Research_Standards §9a, §15, §23) |
| Owner role | Phase 1 Verifier (fresh agent; did not do the discovery or batches 1X, 1Y, 1Z) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed. Tiers are provisional: the Board confirms them (T-013) and the sponsor approves the Tier 1 list. **Nothing here is sponsor-approved.** My own corrections need a re-check by another reviewer (§15) |
| Inputs used | `Wave1_Discovery_Records.csv` (515 rows before this round); the 9 `Coverage_Report_Wave1_*.md`; `Batch_1X_Independent_Search_Report.md`, `Batch_1Y_Report.md`, `Batch_1Z_Report.md`; `PROJECT_CONTROL/APPLICATION_REGISTRY_1X_new.csv` (50), `_1Y_new.csv` (69), `_1Z_new.csv` (27); `APPLICATION_REGISTRY_wave1_new.csv`; `TECHNOLOGY_REGISTRY_wave1_new.csv`; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (F-01, F-13); `00_GOVERNANCE/Directive_Part_1_Sections_1-16.txt` §4; `00_GOVERNANCE/Decision_Log.md` D-080; GitHub search API (repo: queries, 2026-11-18, about 280 repositories); 45 web pages read (listed per record in `Phase1_Verifier_Recheck.csv`) |
| Limits | 66 of 265 re-check rows rest mainly on record or import fields (16 Tier 2 commercial/store items not re-read; 50 pre-Phase-1 import rows tiered from import facts, 6 with one further cited source). The 1Y/1Z record corrections other than Xunlei were applied from the batch reports without re-reading their sources. GitHub stars are a popularity proxy, not market share. Several GitHub release pages show day and month without the year. MediaGo's release page and savefrom.net could not be read. Worldwide exhaustiveness is not claimed |

## ملخص بالعربية

راجعتُ بصفتي مُتحقِّقاً مستقلاً جميع سجلات المستوى الأول والثاني (بما فيها مرشحو الدفعات 1X و1Y و1Z)، وأعطيتُ مستوى لكل السجلات الـ115 المستوردة التي كانت بلا مستوى، وفحصتُ عيّنة عشوائية من 40 سجلاً من المستوى الثالث مقابل مصادرها: المجموع 265 سجلاً. دمجتُ الدفعات الثلاث في ملفات السجلات (146 سجلاً جديداً؛ نُقلت سجلات التقنية TEC-142 وTEC-143 وTEC-144 إلى سجل التقنيات)، وصحّحتُ سجلات Mister Download Manager وomniget (نُقل إلى فئة الوسائط) وXunlei وQNAP وFrostWire وY2Mate وFlud. استبدلتُ كل أسباب المستوى القالبية بسبب محدد لكل سجل (661 سجلاً). القائمة المقترحة للمستوى الأول: 21 سجلاً (20 منتجاً): الستة عشر المسماة في التوجيهات، ويُضاف إليها yt-dlp وqBittorrent لتصدّرهما فئتيهما بالأدلة، ويُقترح على المجلس النظر في Cat-Catch وXunlei (أندرويد). خُفِّض 10 سجلات من المستوى الثاني إلى الثالث. حالة الاكتشاف حسب قرار المجلس D-080: إضافات المتصفح والعربية مفتوحتان وتُرحَّلان إلى الموجة الثانية؛ المتاجر الصينية «لم تُبحث» بسبب تعذّر الوصول؛ وباقي الفئات متوقفة «حسب التغطية المذكورة». لم يوافق الراعي على أي شيء بعد.

## 1. What changed in this round

| Item | Result |
|---|---|
| Batch merge | 1X (50), 1Y (69), 1Z (27) appended to `Wave1_Discovery_Records.csv` as W1-0516…W1-0661 (515 → 661), `found_in_pass` names the batch. 143 application rows appended to `PROJECT_CONTROL/APPLICATION_REGISTRY_wave1_new.csv` (341 → 484); TEC-142 RxDownload, TEC-143 Rapel and TEC-144 VideoDownloader (JeffMony) moved to `TECHNOLOGY_REGISTRY_wave1_new.csv` (43 → 46; §13 licence fields NOT INVESTIGATED). The three batch staging files are left unchanged as their authors' files |
| DSK-053 Mister Download Manager | 1X facts applied and re-checked on https://misterdownloadmanager.com: version **0.5.2** (official site; 0.5.0 per opensourcealternatives.to); Real-Debrid, AllDebrid, Premiumize and Mega-Debrid; import of an IDM export list; local API and MCP server; 86 interface languages including right-to-left; headless server mode on NAS, Docker or Unraid. **Conflict recorded:** the GitHub releases page shows v0.2.4 (01 Nov 2026) as newest tag; the site says up to 128 connections in one place and 32 in another |
| DSK-054 omniget | Recategorised to Media and stream downloaders (team E). Tauri desktop media downloader on yt-dlp and FFmpeg (plus gallery-dl per LinuxLinks), torrents and magnets in one queue, optional MCP server; GPL-3.0. **Version: the brief and 1X say 0.10.1 (LinuxLinks, Chocolatey); the official site https://getomniget.com/ now shows 1.0.0, released 19 Oct 2026.** Both recorded |
| 1Y/1Z record corrections | AND-050 Xunlei Android: V25.2.10, updated 2026-08-28, active (re-read on Tencent YYB). ADJ-125 QNAP Download Station and AND-095 Qget: maintenance ended 2026-09-30 → discontinued (ADJ-125 Tier 2 → 3). AND-075 FrostWire Android: 3.0.12 (2025-12-02) with BitTorrent v2/hybrid. ADJ-159 Y2Mate: shut down after IFPI enforcement (Oct 2025), historical and legal-precedent flags. AND-028 Flud: 2.0.1 (2026-04-27) with v2/hybrid; the 1.8.3.1 APK reading is historical. Also applied from 1Z: tTorrent newest changelog 1.8.6 (2023-08-23, no v2); LibreTorrent 4.1.1 downgrades libtorrent4j for Android 8.1 and below (relevant to minSdk 26) |
| Tier reasons | All 661 reasons rewritten or made record-specific (popularity, distinct capability, or why low); all 661 are distinct. No "NOT RE-ASSESSED", "Under 1,000 stars" or generic clone/marginal template remains. The star threshold is dropped as a criterion (not in §23); stars appear only as evidence |
| TBD tiers | 115 pre-Phase-1 import rows had tier "TBD". Assigned: 3 → Tier 1, 59 → Tier 2, 53 → Tier 3 |
| Re-check | 265 rows in `Phase1_Verifier_Recheck.csv`: 16 Tier 1, 83 Tier 2 (80 discovery + 3 from 1X), 7 Tier 2 from 1Y/1Z, 115 TBD, 40 random Tier 3 (seed 20261118, drawn from 351 Tier 3 rows incl. 1X, before 1Y/1Z arrived), 2 record corrections from 1Y, 2 incidental |
| Versions | Filled where a source gave one (e.g. qBittorrent 5.3.0, yt-dlp 2026.10.26, aria2 1.37.0, XDM 7.2.11, AB DM 1.10.2, Gopeed 1.9.3, Ghost Downloader 3 4.4.0, FluxDown 0.5.0, File Centipede 2.9, Xunlei Android V25.2.10, superseedr 1.0.15, Downie 4.13.5, BitComet 2.23, Cat-Catch 2.7.2, Flud 2.0.1, FrostWire Android 3.0.12) |
| Coverage reports | Status line of all 9 reports set to D-080; "1X not run" row replaced; correction-log section added |

Verdict counts (265 rows): TIER ASSIGNED 115 · CONFIRMED 105 · NOT RE-READ (tier held) 16 · DOWNGRADED 2→3 10 · PARTIAL 7 · CORRECTED 9 · UPGRADED 2→1 2 · NOT VERIFIABLE 1.


## 2. Proposed Tier 1 list (21 records, 20 products)

Basis per §23: named in the directives; or sourced evidence that it leads its category; or sourced evidence of a capability no other candidate has. Tiers set audit order, never depth.

| # | ID | Name | Category | Basis | Why (one line, sourced in the record) |
|---|---|---|---|---|---|
| 1 | AND-001 | Advanced Download Manager (ADM) | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A and the minimum benchmark (Directive Part 3); Play 14.0.44 updated 9 Nov 2026; Play 'In-app purchases' flag is in conflict (ADM dossier C1) |
| 2 | AND-002 | 1DM / 1DM+ | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A; 1DM/1DM+ 20.0 per vendor changelog of 15 Oct 2026 (confirmed in Phases_1_7 review row 24) |
| 3 | AND-003 | Download Navi | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A; stalled: 1,088 GitHub stars, last push 2025-05-24, AlternativeTo flags it discontinued - audit as a historical reference |
| 4 | AND-004 | Download Accelerator Plus | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A; abandoned (last Android build Oct 2021; AlternativeTo flags desktop DAP discontinued and bundleware) - historical reference |
| 5 | AND-005 | Turbo Download Manager | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A; maintenance only (last build 8.05, 29 Aug 2024, APK read statically) |
| 6 | AND-006 | FDM (Android) | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A; active; FDM Android 6.36.0.7132 read statically |
| 7 | AND-007 | Loader Droid | Android DM | Named (Team A) | Named in Directive Part 1 §4 Team A; discontinued (last builds 2018, website gone) - historical reference |
| 8 | DSK-001 | Internet Download Manager (IDM) | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B and the desktop minimum benchmark; 6.43 Build 18 of 4 Nov 2026 confirmed on IDM news page |
| 9 | DSK-002 | JDownloader 2 | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; hoster/link-crawler manager; continuous-deployment builds, nominal version 2.0 |
| 10 | DSK-003 | Free Download Manager (FDM) | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; active; 6.35 named current on the official features page (Wikipedia table lists 6.30.3.6518 of 2025-10-31) |
| 11 | DSK-004 | Xtreme Download Manager (XDM) | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; 8,606 GitHub stars, last push 2026-11-16; latest stable 7.2.11, XDM 8 in pre-release (8.0.29) |
| 12 | DSK-005 | Motrix | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; 58,493 GitHub stars, last push 2026-11-17 (highest-starred OSS desktop DM in the registry); v1 stalled, v2 in pre-release beta.52 |
| 13 | DSK-006 | Persepolis | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; 7,500 GitHub stars, last push 2025-10-09 - no commit for 13 months, 5.2.0 (Jul 2025) is the latest release recorded |
| 14 | DSK-007 | uGet | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; discontinued per AlternativeTo (2.2.3 latest stable) - historical reference |
| 15 | DSK-008 | aria2 | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; core segmented engine reused by many front-ends; 43,553 GitHub stars, last push 2026-06-25; release 1.37.0 |
| 16 | DSK-009 | EagleGet | Desktop DM | Named (Team B) | Named in Directive Part 1 §4 Team B; discontinued, AlternativeTo flags bundleware - historical reference |
| 17 | ADJ-001 | yt-dlp | Media/stream | Leads its category (proposed) | Leads media acquisition: 208,853 GitHub stars, last push 2026-11-17 (more than 3x cobalt 46,297; you-get 56,845); engine behind most registered media front-ends; 2026.10.26 |
| 18 | TEC-010 | yt-dlp (as embedded engine) | Engine/library | Same product as ADJ-001 | yt-dlp as embedded engine: technology row of proposed Tier 1 yt-dlp (ADJ-001); 208,853 GitHub stars, last push 2026-11-17 |
| 19 | DSK-029 | qBittorrent | Torrent/P2P | Leads its category (proposed) | Leads open-source BitTorrent clients by popularity: 41,718 GitHub stars, last push 2026-11-16 vs Transmission 15,435, rTorrent 4,894, BiglyBT 1,982, Deluge 1,806; v5.3.0 (19 Oct 2026) |
| 20 | DSK-221 | Cat-Catch (猫抓) | Browser ext. | Leads its sub-category (Board to consider) | Leads open-source resource-sniffing extensions: 23,015 GitHub stars, last push 2026-11-17 vs Motrix WebExtension 1,955, Aria2 Explorer 1,257, DownThemAll 1,137; m3u8/HLS parser; 2.7.2 - Board to consider Tier 1 |
| 21 | AND-050 | Xunlei (Android) | Android DM | Leads Chinese Android DMs (Board to consider) | Xunlei Android: 260 million downloads and 4.7 rating on Tencent YYB, V25.2.10 (28 Aug 2026) - far ahead of other YYB download apps (e.g. 15,000 for 视频链接下载器); Board to consider Tier 1 |

**Notes on the list**
- Rows 1–16 are Tier 1 because the directives name them (Directive Part 1 §4). Five are abandoned or discontinued (Download Navi, Download Accelerator Plus, Loader Droid, uGet, EagleGet), Turbo DM is maintenance-only and Persepolis has had no commit for 13 months. They stay Tier 1 by rule; I recommend auditing them as historical references after the active ones. Dropping them needs a sponsor decision.
- yt-dlp (ADJ-001, with engine row TEC-010) and qBittorrent (DSK-029) are proposed on popularity evidence read today from the GitHub search API, compared within their category. They were TBD imports before this round.
- **Board to consider: Cat-Catch (DSK-221).** 23,015 stars against 1,955 for the next resource-capture extension in the registry; m3u8/HLS parser; 2.7.2. Caveats: LinkSwift (DSK-209, 40,452 stars) is the most-starred browser item but fetches cloud-drive direct links rather than sniffing pages; Video DownloadHelper (DSK-020) leads AMO by users (1,866,761 per 1Z) but is not open source. Leadership holds for the open-source resource-sniffing sub-category only.
- **Board to consider: Xunlei Android (AND-050).** Tencent YYB: 260 million downloads, rating 4.7, V25.2.10 updated 28 Aug 2026. Comparison within one Chinese store only.
- **Not proposed, Board may wish to rule:** Mister Download Manager (DSK-053, plausible 'capability no other candidate has' case: IDM-list import + debrid + MCP + RTL + headless; uniqueness of IDM import not verified); Gopeed (AND-009/DSK-012, 27,785 stars); res-downloader (DSK-244, 21,352 stars; local capture proxy needs a §24 review; maintainer reports reduced time); All Video Downloader & Player (AND-130, 393.1M installs; sites not investigated, terms flag); Hammel (AND-118, 5.3M installs, largest Arabic-developer download app found). All stay Tier 2; audit DSK-053 and Gopeed first among Tier 2.
- Phase 2 consequence (for the Board, not edited here): the four additions (yt-dlp, qBittorrent, Cat-Catch, Xunlei Android) have no dossiers yet.

## 3. Proposed Tier 2 list (137 records)

Rows marked NOT RE-READ in the re-check file keep Tier 2 on record fields only.

| ID | Name | Category | Reason |
|---|---|---|---|
| AND-008 | AB Download Manager (Android) | Android DM | Android edition of AB Download Manager: 19,368 GitHub stars, last push 2026-11-16, v1.10.2 (22 Aug 2026) ships an Android APK; one of the two most-starred OSS Android DMs |
| AND-009 | Gopeed (Android) | Android DM | Gopeed Android: 27,785 GitHub stars, last push 2026-11-15, the most-starred active OSS Android DM in the registry; stable 1.9.3 (18 Mar 2026), 2.0.0-beta.1 ships APKs - Board may consider Tier 1 |
| AND-016 | Ghost Downloader 3 | Android DM | Ghost Downloader 3 Android: v4.4.0 (15 Oct 2026) ships an arm64 APK; 11,985 GitHub stars, last push 2026-11-18 |
| AND-017 | FluxDown | Android DM | FluxDown Android: official site lists native Android APK; Rust engine with HTTP/FTP/BT/eD2K/HLS/DASH in one queue, MCP API; 0.5.0 |
| AND-036 | Downloader by AFTVnews | Android DM | Downloader by AFTVnews: Android TV/Fire TV downloader with URL entry and sideloading (cloned by AND-100) - distinct TV form factor |
| AND-037 | Maglev | Android DM | Maglev: Android-native downloader for page video, links and torrents; 99 GitHub stars, last push 2026-11-18; listed on AlternativeTo (GPL-3.0) |
| AND-047 | net-merge (Android) | Android DM | net-merge Android: 3,365 GitHub stars, last push 2026-11-09; bonds all network interfaces for one download (Plexo DSK-026 claims similar, unsourced) |
| AND-049 | BitComet (Android) | Android DM | BitComet Android: official site lists 2.23 for Windows, macOS, Linux and Android; HTTP/FTP/BitTorrent client |
| AND-118 | إدارة الملفات (حمّل) - Hammel | Android DM | Hammel (حمّل): Saudi developer Gyoom Designing; 5.3M installs, 4.65 from 309K ratings, updated 11 Nov 2026; pause/resume, parallel background downloads, one-tap download - largest Arabic-developer download app... |
| DSK-011 | AB Download Manager (desktop) | Desktop DM | AB Download Manager desktop: 19,368 GitHub stars, last push 2026-11-16; v1.10.2 (22 Aug 2026); IDM-like OSS DM with browser integration |
| DSK-012 | Gopeed (desktop) | Desktop DM | Gopeed desktop: 27,785 GitHub stars, last push 2026-11-15; HTTP/BT/eD2K with extension engine and MCP; stable 1.9.3 (18 Mar 2026) - Board may consider Tier 1 |
| DSK-013 | Rayburst (formerly Motrix Next) | Desktop DM | Rayburst (formerly Motrix Next): active successor line of Motrix (DSK-005) per import |
| DSK-017 | Folx | Desktop DM | Folx: active freemium macOS DM (AlternativeTo lists it, not discontinued) with torrent support - macOS reference |
| DSK-018 | pyLoad (pyload-ng) | Desktop DM | pyLoad: 3,917 GitHub stars, last push 2026-11-16; self-hosted hoster/debrid download server with web UI (no stable pyload-ng release yet) |
| DSK-022 | Varia | Desktop DM | Varia: 1,919 GitHub stars, last push 2026-11-18; aria2-based GTK/Windows DM listed on AlternativeTo (MPL-2.0) - active Linux-mobile-capable UI |
| DSK-023 | Brisk | Desktop DM | Brisk: 1,802 GitHub stars, last push 2026-11-12; Flutter DM with its own browser extension, active |
| DSK-035 | Xunlei (Thunder) | Desktop DM | Xunlei desktop: P2SP and cloud download client; its Android edition has 260M Tencent YYB downloads; desktop maintenance UNKNOWN |
| DSK-049 | HTTrack | Desktop DM | HTTrack: 4,844 GitHub stars, last push 2026-11-17; whole-site mirroring - capability no DM in the registry has |
| DSK-050 | Ghost Downloader 3 (desktop) | Desktop DM | Ghost Downloader 3: 11,985 GitHub stars, last push 2026-11-18; v4.4.0 (15 Oct 2026) for Windows, macOS, Linux and Android |
| DSK-051 | FluxDown (desktop) | Desktop DM | FluxDown: 5,793 GitHub stars, last push 2026-11-18; one queue for HTTP/FTP/BT/eD2K/HLS/DASH, runtime segment rebalancing, REST/aria2/MCP APIs; 0.5.0 |
| DSK-052 | File Centipede (文件蜈蚣) | Desktop DM | File Centipede: 10,958 GitHub stars, last push 2026-10-26; upload+download over HTTP/FTP/SFTP/WebDAV/BT and m3u8/DASH; desktop 2.9 (2026.10.20) |
| DSK-053 | Mister Download Manager | Desktop DM | Mister Download Manager: 12,834 GitHub stars, last push 2026-11-18; only candidate combining IDM-list import, debrid unlocking, MCP control, 86 UI languages (RTL) and headless NAS mode; 0.5.2 - audit first... |
| DSK-055 | net-merge (desktop) | Desktop DM | net-merge desktop: 3,365 GitHub stars, last push 2026-11-09; multi-interface bonding for single downloads |
| DSK-059 | WFDownloader App | Desktop DM | WFDownloader: bulk downloader with a customisable site crawler and batch grouping (Instagram, Twitter, Pinterest...); version and maintenance not shown on site |
| DSK-061 | Download Master | Desktop DM | Download Master: free Windows DM with HTTP/FTP/BT, site manager, FTP explorer, remote-download plugin and video capture; version not on homepage |
| DSK-063 | KGet | Desktop DM | KGet: KDE download manager with metalink and BitTorrent; listed free/open source, not discontinued |
| DSK-089 | Transloader | Desktop DM | Transloader: starts downloads on a Mac from iPhone/iPad (remote trigger); pay-once, not discontinued on AlternativeTo |
| ADJ-003 | gallery-dl | Media/stream | gallery-dl: 20,557 GitHub stars, last push 2026-11-14; image/gallery acquisition from many sites - distinct from yt-dlp's video focus |
| ADJ-004 | streamlink | Media/stream | streamlink: 11,954 GitHub stars, last push 2026-11-14; live-stream extraction to players/files |
| ADJ-005 | N_m3u8DL-RE | Media/stream | N_m3u8DL-RE: 9,094 GitHub stars, last push 2026-11-04; HLS/DASH/MSS downloader with decryption-key handling (DRM stays restricted) |
| ADJ-008 | cobalt | Media/stream | cobalt: 46,297 GitHub stars, last push 2026-04-06; ad-free web media downloader with public API |
| ADJ-047 | lux (formerly annie) | Media/stream | lux: 31,850 GitHub stars, last push 2026-03-29; Go video downloader library and CLI covering many Chinese sites |
| ADJ-048 | you-get | Media/stream | you-get: 56,845 GitHub stars, last push 2026-11-15; long-running media scraper with strong Chinese-site coverage |
| ADJ-055 | tdl | Media/stream | tdl: 8,285 GitHub stars, last push 2026-11-17; Telegram download/upload toolkit - Telegram as an acquisition source |
| ADJ-064 | MeTube | Media/stream | MeTube: 15,299 GitHub stars, last push 2026-11-14; most-starred self-hosted yt-dlp web UI |
| ADJ-065 | Tube Archivist | Media/stream | Tube Archivist: 8,607 GitHub stars, last push 2026-10-25; self-hosted YouTube archive with indexing and player |
| ADJ-066 | Pinchflat | Media/stream | Pinchflat: 5,473 GitHub stars, last push 2025-12-16; subscription-to-library YouTube manager; 11 months without a push - recheck before audit |
| ADJ-067 | ytdl-sub | Media/stream | ytdl-sub: 3,043 GitHub stars, last push 2026-11-16; rule-based yt-dlp automation with metadata for media servers |
| ADJ-156 | SaveFrom.net | Media/stream | SaveFrom.net: mass-market web downloader; Firefox helper has 338,305 users, 4.1 rating, v10.63 (2 Nov 2026), MPL-2.0 |
| AND-020 | Seal | Media/stream | Seal: 30,788 GitHub stars, last push 2026-09-25 - most-starred yt-dlp Android front-end in the registry; stable v1.13.1, v2.0.0-alpha.5 in pre-release |
| AND-021 | YTDLnis | Media/stream | YTDLnis: 11,200 GitHub stars, last push 2026-11-16; very active yt-dlp Android client (1.9.1.1, 19 Oct 2026 per import) with own queue/scheduling features |
| AND-022 | NewPipe | Media/stream | NewPipe: 40,798 GitHub stars, last push 2026-11-18; open YouTube client on Android with built-in downloader and own extractor (TEC-016) |
| AND-024 | Snaptube | Media/stream | Snaptube: mass-market Android video downloader distributed outside Google Play; named in Indian-market roundups (Tribune India) |
| AND-025 | VidMate | Media/stream | VidMate: mass-market Android downloader outside Play (6.1.9 cited); built-in player and download manager per Tribune India; security history noted |
| AND-027 | TubeMate | Media/stream | TubeMate: long-running Android YouTube downloader, active outside Play per import |
| AND-058 | Super Video Downloader (SuperX) | Media/stream | SuperX: 1,005 GitHub stars, last push 2026-11-18; Android browser-based video/audio downloader with player |
| AND-130 | All Video Downloader & Player | Media/stream | All Video Downloader & Player: 393.1M installs, 4.50 from 2M ratings, updated 8 Oct 2026 (Singapore developer); player with background and multiple downloads; supported sites NOT INVESTIGATED; terms flag -... |
| DSK-028 | 4K Video Downloader Plus | Media/stream | 4K Video Downloader Plus: commercial desktop video downloader; Chocolatey package 26.4.0 |
| DSK-054 | omniget | Media/stream | omniget: 14,496 GitHub stars, last push 2026-11-18; Tauri desktop media downloader on yt-dlp/FFmpeg (gallery-dl per LinuxLinks) with torrent/magnet queue and an optional MCP server; 1.0.0 |
| DSK-120 | YoutubeDownloader (Tyrrrz) | Media/stream | YoutubeDownloader (Tyrrrz): 16,755 GitHub stars, last push 2026-11-06; most-starred desktop YouTube GUI in the registry |
| DSK-121 | ytDownloader (aandrew-me) | Media/stream | ytDownloader: 10,700 GitHub stars, last push 2026-11-18; cross-platform yt-dlp desktop app for hundreds of sites |
| DSK-122 | Open Video Downloader (youtube-dl-gui) | Media/stream | Open Video Downloader: 9,733 GitHub stars, last push 2026-10-31; Rust/Tauri yt-dlp GUI; Chocolatey 2.4.0 |
| DSK-124 | Parabolic | Media/stream | Parabolic: 7,694 GitHub stars, last push 2026-11-15; GNOME/Windows yt-dlp front-end on Flathub |
| DSK-125 | Tartube | Media/stream | Tartube: 3,213 GitHub stars, last push 2026-10-27; channel/playlist manager for yt-dlp with scheduling |
| DSK-126 | VidBee | Media/stream | VidBee: 11,171 GitHub stars, last push 2026-11-15; 1,000+ sites with local transcription |
| DSK-127 | MediaGo | Media/stream | MediaGo: 9,402 GitHub stars, last push 2026-11-14; desktop m3u8/HLS sniffer and downloader (releases page not readable: rate-limited) |
| DSK-139 | Downie | Media/stream | Downie: macOS downloader for 1,000+ sites (1,200 per meta), 4.13.5, one-time 19.99 USD - paid Mac video downloader |
| DSK-244 | res-downloader | Media/stream | res-downloader: 21,352 GitHub stars, last push 2026-11-11; Go/Wails desktop tool (Windows, macOS, Linux) capturing video/audio/image/m3u8/live resources from WeChat Channels, Douyin, Kuaishou, Xiaohongshu via... |
| ADJ-077 | TorrServer | Torrent/P2P | TorrServer: 3,239 GitHub stars, last push 2026-11-16; torrent-to-HTTP stream server with DLNA |
| ADJ-078 | PeerBanHelper | Torrent/P2P | PeerBanHelper: 6,404 GitHub stars, last push 2026-11-18; automatic leech/abnormal-peer banning for BT clients - distinct capability |
| ADJ-080 | Cloud Torrent (jpillora) | Torrent/P2P | Cloud Torrent (jpillora): 6,249 GitHub stars, last push 2026-11-14; maintained again (awesome-debrid notes Simple Torrent fork archived Jul 2024) |
| ADJ-082 | PikaTorrent | Torrent/P2P | PikaTorrent: 1,032 GitHub stars, last push 2026-08-21; cross-device torrent streaming/downloading |
| AND-028 | Flud | Torrent/P2P | Flud: major Android torrent client; current line 2.0.x with BitTorrent v2 and hybrid torrents since 2.0.1 (2026-04-27); the 1.8.3.1 APK reading is now historical |
| AND-029 | tTorrent (Lite) | Torrent/P2P | tTorrent Lite: established Android torrent client; newest changelog seen 1.8.6 (2023-08-23) with no BitTorrent v2 - the main v2 exception among maintained Android clients |
| AND-030 | LibreTorrent | Torrent/P2P | LibreTorrent: 4,092 GitHub stars, last push 2026-07-24; most-starred open-source Android torrent client in the registry; BitTorrent v2/WebTorrent; 4.1.1 temporarily downgrades libtorrent4j for Android 8.1 and... |
| AND-031 | BiglyBT Android | Torrent/P2P | BiglyBT Android: 540 GitHub stars, last push 2026-01-12; full Vuze-lineage client on Android with remote control |
| AND-032 | µTorrent Android | Torrent/P2P | µTorrent Android: mass-market torrent client of the BitTorrent Inc. family; maintenance UNKNOWN in import |
| AND-074 | BitTorrent (Android) | Torrent/P2P | BitTorrent (Android): official BitTorrent Inc. client (com.bittorrent.client) - mass-market Android torrent reference |
| AND-075 | FrostWire (Android) | Torrent/P2P | FrostWire Android: 605 GitHub stars, last push 2026-11-18 (shared repo); torrent + cloud downloader; 3.0.12 (2025-12-02) adds BitTorrent v2 and hybrid support and removes third-party ads |
| AND-085 | TorrServe (Android) | Torrent/P2P | TorrServe Android: 3,239 GitHub stars, last push 2026-11-16 (TorrServer repo); torrent streaming front-end |
| AND-088 | Transdroid / Transdrone | Torrent/P2P | Transdroid/Transdrone: established Android remote for many torrent clients |
| DSK-030 | Transmission | Torrent/P2P | Transmission: 15,435 GitHub stars, last push 2026-11-15; lightweight cross-platform client whose core is TEC-116 |
| DSK-031 | Deluge | Torrent/P2P | Deluge: 1,806 GitHub stars, last push 2026-03-07; daemon/thin-client architecture with plugins |
| DSK-032 | BiglyBT | Torrent/P2P | BiglyBT desktop: 1,982 GitHub stars, last push 2026-11-18; feature-rich Vuze successor (swarm merging, I2P) |
| DSK-033 | µTorrent | Torrent/P2P | µTorrent desktop: mass-market proprietary client; ads/bundling history - commercial reference |
| DSK-036 | FrostWire | Torrent/P2P | FrostWire desktop: 605 GitHub stars, last push 2026-11-18; BitTorrent plus cloud downloader with search |
| DSK-047 | NZBGet | Torrent/P2P | NZBGet: 795 GitHub stars, last push 2026-11-18; Usenet (NZB) downloader - distinct protocol capability |
| DSK-048 | SABnzbd | Torrent/P2P | SABnzbd: 3,185 GitHub stars, last push 2026-11-18; Usenet downloader with par2 repair and unpack (more stars than NZBGet's 795) |
| DSK-159 | BitComet (desktop) | Torrent/P2P | BitComet desktop: long-running BT/HTTP/FTP client; official site lists 2.23 (Wikipedia: 2.10 of 2024-10-09) |
| DSK-162 | KTorrent | Torrent/P2P | KTorrent: KDE BitTorrent client (GitHub mirror 98 GitHub stars, last push 2026-11-17; development on invent.kde.org) |
| DSK-163 | rTorrent | Torrent/P2P | rTorrent: 4,894 GitHub stars, last push 2026-11-18; seedbox-standard terminal client |
| DSK-164 | Tribler | Torrent/P2P | Tribler: 5,352 GitHub stars, last push 2026-11-17; onion-routed anonymous BitTorrent - distinct privacy capability |
| DSK-165 | MLDonkey | Torrent/P2P | MLDonkey: multi-network P2P core (eD2K, BT, others), 3.2.1; maintenance UNKNOWN |
| DSK-173 | RetroShare | Torrent/P2P | RetroShare: 2,026 GitHub stars, last push 2026-11-17; friend-to-friend encrypted sharing |
| DSK-222 | superseedr | Torrent/P2P | superseedr: 684 GitHub stars, last push 2026-11-09; Rust TUI client with BitTorrent v2/hybrid, VPN port-change reload and interface binding; v1.0.15 (22 Sep 2026) |
| DSK-019 | DownThemAll | Browser ext. | DownThemAll: 1,137 GitHub stars, last push 2026-10-17; the classic mass-link extension (filters, batch selection) |
| DSK-020 | Video DownloadHelper | Browser ext. | Video DownloadHelper: long-standing cross-browser video capture extension with companion app; widely listed |
| DSK-191 | FetchV - Video Downloader for m3u8 & HLS | Browser ext. | FetchV: m3u8/HLS extension with about 800k users per source - large user base |
| DSK-192 | Stream Recorder - HLS & m3u8 Video Downloader | Browser ext. | Stream Recorder: HLS/m3u8 recorder extension with about 1M users per source |
| DSK-200 | Aria2 Explorer | Browser ext. | Aria2 Explorer: 1,257 GitHub stars, last push 2026-11-05; browser takeover to aria2 with built-in AriaNg |
| DSK-209 | LinkSwift (网盘直链下载助手) | Browser ext. | LinkSwift: 40,452 GitHub stars, last push 2026-11-17 - most-starred browser item in the registry; direct links from Baidu/Aliyun/Xunlei and other Chinese drives |
| DSK-245 | HLS Downloader (puemos) | Browser ext. | HLS Downloader (puemos): 2,771 GitHub stars, last push 2026-11-17; automatic m3u8 detection, rendition/audio-track choice and local ffmpeg.wasm merge (technique relevant to the WebView design) |
| DSK-246 | Media Downloader Unleashed!! | Browser ext. | Media Downloader Unleashed: 57,632 users, 4.2 from 96, v4.3.0 (12 Nov 2026), MIT; m3u8/mpd capture that runs in Firefox for Android - top download extension on Firefox for Android (1Z AMO ranking) |
| DSK-247 | MAX Video Downloader | Browser ext. | MAX Video Downloader: 100,000 users, 5.0 from 2.5K, v2.51.1 (10 Nov 2026); HLS, DASH, live recording, subtitles and merge; states no YouTube and no DRM; optional open-source CoApp |
| DSK-268 | Simple mass downloader | Browser ext. | Simple mass downloader: 100,000 users, 4.4 from 413, v0.906 (10 Aug 2026); link collection from pages/tabs/clipboard/URL patterns, filters, rename masks, per-server limits, export to external DMs - Chrome... |
| ADJ-012 | rclone | Cloud/remote | rclone: 61,086 GitHub stars, last push 2026-11-18 - most-starred cloud-transfer tool in the registry (70+ storage backends) |
| ADJ-033 | Real-Debrid | Cloud/remote | Real-Debrid: hoster and torrent unlocking; the service most registered debrid clients target (rdt-client ADJ-128, Unchained AND-096, Debrid Media Manager ADJ-130) |
| ADJ-034 | AllDebrid | Cloud/remote | AllDebrid: debrid service for hosters and torrents; supported by Mister Download Manager (official site) |
| ADJ-035 | Premiumize | Cloud/remote | Premiumize: debrid plus cloud storage and Usenet |
| ADJ-036 | TorBox | Cloud/remote | TorBox: newer debrid with torrents, Usenet and web downloads |
| ADJ-037 | PikPak | Cloud/remote | PikPak: cloud offline-download service (Xunlei family per ADJ-119 note) |
| ADJ-038 | Synology Download Station | Cloud/remote | Synology Download Station: NAS download manager (HTTP/FTP/BT/NZB) |
| ADJ-046 | AriaNg | Cloud/remote | AriaNg: 13,278 GitHub stars, last push 2026-10-05; reference web front-end for aria2 RPC |
| ADJ-088 | Debrid-Link | Cloud/remote | Debrid-Link: debrid for torrents and hosters with daily allowance |
| ADJ-089 | Offcloud | Cloud/remote | Offcloud: debrid/cloud-download for torrents and hosters |
| ADJ-090 | put.io | Cloud/remote | put.io: cloud torrent downloader with storage and public API |
| ADJ-091 | Seedr | Cloud/remote | Seedr: cloud torrent with in-browser streaming and Chrome extension |
| ADJ-106 | Webtor.io | Cloud/remote | Webtor.io: browser torrent streaming, self-hostable |
| ADJ-110 | MultCloud | Cloud/remote | MultCloud: cloud-to-cloud transfer and remote upload |
| ADJ-118 | 115 cloud (offline download) | Cloud/remote | 115 cloud: server-side offline download (Chinese phone required) - regional leader candidate |
| ADJ-119 | Xunlei Cloud Drive (offline download) | Cloud/remote | Xunlei Cloud Drive: offline download of the Xunlei family (PikPak parent) |
| ADJ-120 | Quark Drive (BT/magnet) | Cloud/remote | Quark Drive: Alibaba drive with BT/magnet offline download |
| ADJ-121 | Baidu Netdisk (offline download) | Cloud/remote | Baidu Netdisk: large Chinese drive with offline download; throttled free tier |
| ADJ-126 | ASUSTOR Download Center | Cloud/remote | ASUSTOR Download Center 1.1.5.r1337: NAS DM with BT keyword search |
| ADJ-128 | rdt-client | Cloud/remote | rdt-client: 1,607 GitHub stars, last push 2026-10-18; Real-Debrid client emulating qBittorrent for *arr apps |
| ADJ-134 | mirror-leech-telegram-bot | Cloud/remote | mirror-leech-telegram-bot: 4,369 GitHub stars, last push 2026-11-05; Telegram-driven downloads (links, torrents, NZB, MEGA) to cloud |
| AND-096 | Unchained (Real-Debrid Android client) | Cloud/remote | Unchained: 653 GitHub stars, last push 2026-09-02; only Android Real-Debrid client in the registry |
| ADJ-009 | curl | Engine/library | curl: 43,568 GitHub stars, last push 2026-11-18; reference transfer tool for HTTP/FTP/SFTP and more |
| ADJ-010 | GNU Wget | Engine/library | GNU Wget: reference recursive downloader (mirroring, resume) |
| TEC-001 | libtorrent (arvidn, Rasterbar) | Engine/library | libtorrent (Rasterbar): 6,129 GitHub stars, last push 2026-11-16; engine under qBittorrent, Deluge and LibreTorrent |
| TEC-002 | jlibtorrent (FrostWire) | Engine/library | jlibtorrent: 519 GitHub stars, last push 2026-11-13; Java/Android binding of libtorrent used by FrostWire |
| TEC-003 | libtorrent4j | Engine/library | libtorrent4j: 289 GitHub stars, last push 2026-02-07; Android libtorrent binding used by LibreTorrent - candidate engine |
| TEC-004 | OkHttp | Engine/library | OkHttp: de-facto Android HTTP client - candidate engine layer |
| TEC-005 | Cronet | Engine/library | Cronet: Chromium network stack for Android (HTTP/2, QUIC) - candidate engine layer |
| TEC-012 | youtubedl-android | Engine/library | youtubedl-android: 1,389 GitHub stars, last push 2025-11-16; the yt-dlp-on-Android embedding used by Seal/YTDLnis - candidate component |
| TEC-013 | FFmpeg | Engine/library | FFmpeg: 67,521 GitHub stars, last push 2026-11-18; muxing/conversion engine required by every media downloader |
| TEC-016 | NewPipe Extractor | Engine/library | NewPipe Extractor: 2,066 GitHub stars, last push 2026-11-18; JVM extraction library - Android-native alternative to yt-dlp |
| TEC-037 | AndroidX WorkManager | Engine/library | AndroidX WorkManager: platform scheduler for background downloads on Android - architecture constraint |
| TEC-038 | Android DownloadManager (system service) | Engine/library | Android DownloadManager system service: the platform baseline every Android DM is measured against |
| TEC-099 | PRDownloader | Engine/library | PRDownloader: 3,395 GitHub stars, last push 2026-01-28; Android library with pause/resume - candidate engine reference |
| TEC-103 | Ketch (khushpanchal) | Engine/library | Ketch: 582 GitHub stars, last push 2026-01-10; WorkManager-based Android download library - matches the chosen Android architecture |
| TEC-109 | axel | Engine/library | axel: 3,431 GitHub stars, last push 2026-09-30; lightweight multi-connection CLI accelerator |
| TEC-110 | anacrolix/torrent | Engine/library | anacrolix/torrent: 6,134 GitHub stars, last push 2026-11-18; Go BT engine used by Gopeed (go.mod v1.62.0) |
| TEC-111 | bt (atomashpolskiy) | Engine/library | bt (atomashpolskiy): 2,480 GitHub stars, last push 2026-02-21; Java BitTorrent library (DHT, magnet, MSE) - JVM engine option |
| TEC-114 | rqbit / librqbit | Engine/library | rqbit/librqbit: 2,001 GitHub stars, last push 2026-11-03; Rust BT client and library with HTTP API |
| TEC-115 | WebTorrent | Engine/library | WebTorrent: 31,479 GitHub stars, last push 2026-11-14; BitTorrent over WebRTC for browsers |
| TEC-116 | libtransmission (Transmission core) | Engine/library | libtransmission: 15,435 GitHub stars, last push 2026-11-15; engine inside Transmission (DSK-030) |

## 4. Discovery status per category (Board ruling D-080)

Source: `00_GOVERNANCE/Decision_Log.md`, D-080 (Board ruling under the sponsor's delegation D-076, after batches 1X, 1Y and 1Z). This replaces the 1X recommendation. The coverage reports' status lines now say the same. The strongest permitted wording for a paused category is "discovery paused, coverage as reported".

| Category | Status (D-080) | Note |
|---|---|---|
| Android download managers | **Paused**, coverage as reported | No Tier 1/2 Android DM from 1X, 1Y, 1Z (Hammel and All Video Downloader are counted under regional/media) |
| Desktop download managers | **Paused**, coverage as reported | Watch-list for small 2025–2026 launches (1X) |
| Cloud, remote, debrid | **Paused**, coverage as reported | QNAP now discontinued; Synology remains the NAS reference |
| Engines and libraries | **Paused**, coverage as reported — low confidence | — |
| Torrent and P2P | **Paused**, coverage as reported | Two clean passes (1Y, 1Z) by different methods; superseedr from 1X accepted |
| Web downloaders of the SaveFrom class (Media) | **Paused**, coverage as reported | Low value, high legal risk. D-080 names no other media sub-area as open; I read the Media category as paused — Board to confirm |
| Browser extensions | **Open — carried to Wave 2, not saturated** | Next: GitHub-topic tracing; Chrome/Edge user counts are a tool gap |
| Regional: Arabic | **Open — carried to Wave 2** | One light pass on UAE, Egypt, Iraq and Morocco charts |
| Regional: Chinese stores (Huawei AppGallery, Xiaomi, Coolapk, HarmonyOS NEXT, Tencent store pages) | **NOT INVESTIGATED** — blocked by access after three passes | Needs a person with a device or a readable source; never to be reported as paused or saturated |
| Regional: Persian, Russian, Turkish | **Paused**, coverage as reported | — |
| Regional: Japanese, Korean, Vietnamese, Indonesian, Latin American | **Paused — recorded as a gap, not saturation** | — |
| Historical sweep | Not ruled in D-080 | Records stay registry entries |

D-080 also states that discovery no longer blocks Phases 8–11. The Phase 1 gate still needs the sponsor's approval of the Tier 1 list in §2.

## 5. Tier changes from the re-check

| ID | Name | Old → new | Why |
|---|---|---|---|
| DSK-221 | Cat-Catch | 2 → 1 (proposed) | Leads open-source resource-sniffing extensions (23,015 stars vs 1,955 next) |
| AND-050 | Xunlei (Android) | 2 → 1 (proposed) | 260M downloads on Tencent YYB; active (V25.2.10, 28 Aug 2026) |
| AND-044 / ADJ-127 | KnightLoader (Android remote / server) | 2 → 3 | 31 stars; class covered by Transdroid, pyLoad and JDownloader |
| AND-087 | Mule on Android | 2 → 3 | Last push 2024-04-06 |
| ADJ-079 | exatorrent | 2 → 3 | Repository archived (last push 2025-05-12) |
| ADJ-125 | QNAP Download Station | 2 → 3 | Maintenance ended 2026-09-30 (1Y) |
| DSK-060 | Ant Download Manager | 2 → 3 | Official page states last version 1.13.1 (07.04.2019); current maintenance not evidenced — promote if a current release is sourced |
| TEC-100 | Fetch (tonyofrancis) | 2 → 3 | Inactive since 2024-12-03 |
| TEC-101 | FileDownloader (lingochamp) | 2 → 3 | Inactive since 2024-08-04 |
| TEC-119 | TrackersListCollection | 2 → 3 | A tracker list (data), not software |
| TEC-127 | goed2k | 2 → 3 | 10 stars; relevant only as a Gopeed dependency |

TBD imports: ADJ-001 yt-dlp, TEC-010 yt-dlp engine and DSK-029 qBittorrent → 1; 59 → 2; 53 → 3. The 7 Tier 2 candidates of 1Y/1Z (DSK-244, DSK-245, DSK-246, DSK-247, AND-118, AND-130, DSK-268) were all confirmed at Tier 2 against their cited source (GitHub API/README, AMO, Chrome Web Store, AppGoblin). Other notable corrections: Persepolis (no push since 2025-10-09), Fresh Download (discontinued), File Centipede (active 2.9 despite an AlternativeTo "discontinued" flag), Simple Torrent and LazyDebrid (archived), DSK-219 "HTTP Downloader" identified as the companion extension of Eric Kutcher's HTTP Downloader (AMO: 1,935 users, 1.0.2.9).

## 6. Correction log (files changed in this round)

| File | Change |
|---|---|
| `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` | 515 → 661 rows (1X, 1Y, 1Z merged as W1-0516…W1-0661); every `tier_reason` rewritten; tiers changed as in §5; DSK-053/DSK-054 and the 1Y/1Z record corrections applied; versions, maintenance and platform filled where sourced; a `[Verifier correction 2026-11-18, Phase 1 correction round]` note appended to every row's `notes` |
| `PROJECT_CONTROL/APPLICATION_REGISTRY_wave1_new.csv` | 341 → 484 rows (48 from 1X, 68 from 1Y, 27 from 1Z); `audit_tier` and `discovery_status` updated on every row to match the discovery record; same correction note per row; DSK-054 category/team moved to Media (E) |
| `PROJECT_CONTROL/TECHNOLOGY_REGISTRY_wave1_new.csv` | 43 → 46 rows (TEC-142, TEC-143 from 1X; TEC-144 from 1Y; §13 fields NOT INVESTIGATED); `audit_tier`/`discovery_status` updated; correction note per row |
| `01_COMPETITOR_DISCOVERY/Coverage_Report_Wave1_*.md` (9 files) | Status line set to D-080; "1X not run" row replaced by a pointer to 1X/1Y/1Z; "Correction log" section added at the end |
| `01_COMPETITOR_DISCOVERY/Phase1_Verifier_Recheck.csv` | New: 265 rows (id, record_id, name, old_tier, new_tier, verdict, reason, source_checked, check_group) |
| `01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md` | New: this file |

All three CSVs and the re-check file were read back with Python's `csv` module: constant column widths (27, 19, 25, 9), unique IDs, registry tiers identical to the discovery tiers. Live registries (`PROJECT_CONTROL/*_REGISTRY.csv`) and the batch staging files were not touched.

## 7. Open points for the Board

1. Rule on the two proposed Tier 1 additions (Cat-Catch, Xunlei Android) and on the Tier 1 cases listed in §2 (Mister Download Manager, Gopeed, res-downloader, All Video Downloader & Player, Hammel).
2. Decide whether the five abandoned directive-named products keep their place in the Tier 1 audit queue or go to its end (the tier itself is fixed by the directives).
3. Accept GitHub stars and store installs, read on one date, as popularity evidence for "leads its category" — or ask for a second measure.
4. Confirm the reading that D-080 pauses the whole Media category.
5. Have a fresh reviewer re-check this round's corrections (§15), with priority on the 16 Tier 2 rows marked NOT RE-READ, the 50 TBD rows tiered from import facts, and the 1Y/1Z corrections applied without re-reading.
