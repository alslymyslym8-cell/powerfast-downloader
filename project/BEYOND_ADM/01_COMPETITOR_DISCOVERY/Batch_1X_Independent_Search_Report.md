# Batch 1X - Independent Missing-Candidate Search (Phase 1, Wave 1, download domain)

Date: 2026-11-18 · Author: independent reviewer agent (batch 1X), fresh agent · Basis: `00_GOVERNANCE/Research_Execution_Plan.md` (batch 1X), `Research_Standards.md` §9a and §23.
Status: research only. Provisional tiers below await Board confirmation (§23); nothing here is verified by a Verifier yet.

## 1. Method

**Blind phase (step 1).** Before opening any discovery record, registry or name map, I ran my own search. I read only the governance texts (§9a, §23 and the batch 1X line of the execution plan) and saw the file names in `01_COMPETITOR_DISCOVERY/`. I chose methods the earlier passes had not emphasised:

- recommendation and launch sites: Hacker News "Show HN", Product Hunt and Hunted.Space, dev.to "I built" posts, trendshift/GitHub trend pages;
- curated lists: awesome-download-manager (tamld) on awesome.ecosyste.ms, awesome-debrid, opensourcealternatives.to;
- store and package listings: F-Droid "Download" category (Arabic and Indonesian locale pages, which list the newest additions), Flathub, Tencent YYB (sj.qq.com) "similar apps" and topic pages, Cafe Bazaar via search titles, RuStore and trashbox (Russian), AppGoblin and APKMirror for Android TV, and AUR and winget listings seen in result titles;
- Telegram-bot and Telegram-downloader repositories;
- regional-language searches in Chinese, Russian, Persian, Arabic, Turkish, Indonesian, Vietnamese, Korean, Japanese and Portuguese (Brazil), plus an Indian-market search.

**Budget.** I ran 33 WebSearch queries and about 30 WebFetch reads. The GitHub search API was used only afterwards, to check stars, last push and licence for the NEW items. The direct GitHub repo endpoint was blocked in this session; the search endpoint worked.

**Blind list.** `01_COMPETITOR_DISCOVERY/Batch_1X_blind_list.csv` has 152 items. It was written before step 2.

**Comparison (step 2).** I matched each blind item against these files:
- `Wave1_Discovery_Records.csv` (515 rows)
- `APPLICATION_REGISTRY_wave1_new.csv`
- `APPLICATION_REGISTRY.csv`
- `TECHNOLOGY_REGISTRY_wave1_new.csv`
- `IMPORT_PRE_PHASE1/PROJECT_CONTROL/app_name_map.csv`
- the `IMPORT_PRE_PHASE1` application and technology registries

Matching was automatic first, on name, repo slug, package name and domain. I then checked every non-match and every doubtful match by grep and by reading the rows. An item counts as covered when the same product (any platform edition) has an ID. A fork or a different project with a similar name counts as NEW.

**Limits.**
- Several regional pages could not be read: Zhihu returns metadata only; Faradars and Digikala refuse robots. So the Persian and Chinese passes rely on store pages and search-result titles.
- The Tencent YYB items are mostly title-only evidence.
- The Japanese, Korean and Vietnamese searches returned global roundups only. That is a finding in itself, but it is not proof that no local tools exist.
- Worldwide exhaustiveness is not claimed (§9a).

### Queries (33)
1 reddit best download manager android 2026 · 2 awesome download managers github list · 3 IDM alternative windows 2026 open source download manager · 4 Show HN download manager · 5 dev.to open source alternative to IDM mac linux windows · 6 github download manager trending 2026 Tauri Rust segmented · 7 下载器 推荐 2026 开源 多线程 安卓 · 8 менеджер загрузок андроид 2026 лучший · 9 flathub download manager app · 10 برنامه دانلود منیجر اندروید کافه بازار · 11 telegram bot downloader open source github yt-dlp · 12 Telegram Media Downloader tdl telegram downloader go · 13 aplikasi download manager android terbaik indonesia 2026 · 14 en iyi indirme yöneticisi android 2026 · 15 Gopeed Motrix NDM 替代 下载工具 推荐 Windows 2026 新 · 16 ダウンロードマネージャー おすすめ 2026 Windows フリーソフト · 17 다운로드 매니저 추천 2026 무료 · 18 phần mềm tải file nhanh thay thế IDM 2026 · 19 安卓 下载器 磁力 推荐 2026 比迅雷好用 app · 20 cloud torrent offline download service seedbox alternative put.io pikpak 2026 · 21 Android TV download manager app sideload downloader · 22 أفضل برنامج تحميل للاندرويد 2026 مدير تنزيل · 23 gerenciador de downloads android melhor 2026 · 24 HarmonyOS NEXT 下载器 鸿蒙 下载管理 应用 磁力 · 25 homebrew cask download manager macOS new open source 2026 · 26 new torrent client 2026 open source released github · 27 omniget desktop media downloader · 28 Ferrix download manager Rust Tauri · 29 best video downloader browser extension 2026 Chrome Firefox stream HLS · 30 best download manager app India 2026 Snaptube Vidmate alternative · 31-33: GitHub search API checks (kelpsget, rapel, batorrent, nanotorrent, velox), used for verification rather than discovery.

### Main sources read (all accessed 2026-11-18)
F-Droid Download category: https://f-droid.org/ar/categories/download/index.html and https://f-droid.org/id/categories/download/2/ · Tencent YYB: https://sj.qq.com/appdetail/com.lightning.dl and https://sj.qq.com/topic/200075936 · https://github.com/debridmediamanager/awesome-debrid · https://sourceforge.net/software/download-managers/windows · https://geekchamp.com/?p=247989 and https://geekchamp.com/?p=250596 · https://trashbox.ru/link/top-android-downloads-managers · Cafe Bazaar search titles · https://www.opensourcealternatives.to/item/misterdownloadmanager · https://www.linuxlinks.com/omniget-download-media-other-files/ · https://www.linuxlinks.com/superseedr-rust-bittorrent-client/ · https://www.producthunt.com/products/dlman · https://www.hunted.space/product/rivlet · HN item 44069405 (KelpsGet) · dev.to posts (FluxDown, NextGen DLM, best DMs 2026) · https://gitcode.csdn.net/6aa0e3421a35784c8420a87e.html · https://www.bilibili.com/read/cv44977759 · https://www.tribuneindia.com/news/business/top-8-free-newpipe-alternatives-for-video-downloads · https://github.ddaodan.workers.dev/mpiton/vortex · https://github.com/exxvius/moin · Flathub results.

## 2. Overlap with existing records (completeness measure)

| Category (blind-list code) | Blind items | Already covered | NEW | Overlap | NEW at provisional Tier 1/2 |
|---|---|---|---|---|---|
| Android download managers (AND_DM) | 15 | 12 | 3 | 80% | none |
| Desktop download managers (DSK_DM) | 47 | 29 | 18 | 62% | none |
| Engines and libraries (ENG) | 4 | 1 | 3 | 25% | none |
| Media, stream and Telegram downloaders (MEDIA) | 23 | 16 | 7 | 70% | SaveFrom.net |
| Torrent and P2P (P2P) | 18 | 14 | 4 | 78% | superseedr |
| Browser extensions (BRX) | 4 | 3 | 1 | 75% | Cat-Catch (猫抓) |
| Cloud, remote, debrid, self-hosted (CLOUD) | 24 | 21 | 3 | 88% | none |
| Regional store apps (11 Chinese + 5 Persian + 1 China-store DM) (REGIONAL) | 17 | 6 | 11 | 35% | none |
| **Total** | **152** | **102** | **50** | **67.1%** | **3** |

**Sub-measures.**
- **Chinese sub-category:** 12 Chinese items in the blind list (11 from Tencent YYB plus Xunlei). Only 1 was covered (8%). Cat-Catch (猫抓), the Chinese-developed extension that is the largest miss, is counted under BRX.
- **Persian:** all 5 Cafe Bazaar items were covered (one, `com.pro.downlod`, only as a title in the notes of AND-056).
- **Russian and Turkish:** all named apps were covered.
- **Importance-weighted overlap:** every blind item that is a recognised category leader is covered, including ADM, 1DM, IDM, FDM, JDownloader, qBittorrent, Real-Debrid, yt-dlp front-ends, Snaptube and VidMate. 47 of the 50 NEW items are provisional Tier 3: thin evidence, abandoned, clones, or title-only store listings.

**How to read this.** Discovery is close to complete for the international, English-language and F-Droid/GitHub space. It is weakest in two places:
1. Chinese app stores, and Chinese tools generally outside GitHub topics.
2. Small 2025-2026 desktop launches (Show HN, Product Hunt, dev.to), which the GitHub-topic method misses when the authors do not set topics.

## 3. NEW items (50): evidence and proposed tier (§23)

Every NEW item is in `PROJECT_CONTROL/APPLICATION_REGISTRY_1X_new.csv`, using the live registry header. IDs continue after the highest existing IDs: AND-097, DSK-220, ADJ-155 and TEC-141. TEC-142 and TEC-143 are technologies placed in the application staging file only because this batch was asked to write one file; move them to the technology registry on merge and fill the §13 licence fields.

### 3a. Provisional Tier 2: priority items
1. **Cat-Catch (猫抓)**, DSK-221, browser extension.
   - Evidence: xifangczy/cat-catch has 23,016 GitHub stars, licence GPL-3.0, last push 2026-11-17 (GitHub search API). It also appears in Tencent YYB's similar-apps list.
   - What it does: sniffs page resources, including m3u8/HLS.
   - Why it matters: this is the largest omission. It has more stars than most registered extensions.
   - Recommendation: the Board should consider Tier 1 ("leads its category") once comparative evidence is collected.
2. **superseedr**, DSK-222, Rust terminal BitTorrent client.
   - Evidence: 684 stars, GPL-3.0, pushed 2026-11-09. LinuxLinks review lists BitTorrent v2/hybrid support, VPN port-change reload, network-interface binding, RSS ingest, background integrity checks and shared-catalogue failover.
3. **SaveFrom.net**, ADJ-156, mass-market web downloader with a browser helper.
   - Evidence: named in Indian-market roundups (Tribune India).
   - Legal/terms flag.

### 3b. Provisional Tier 3 (registry entry only)

| ID | Name | Category | Evidence (source; GitHub metadata where any) | Tier reason |
|---|---|---|---|---|
| ADJ-157 | telegram_media_downloader | Media and stream downloaders | https://pypi.org/project/telegram-media-downloader/; Active (last push 2026-04-27); MIT (GitHub licence metadata) | Overlaps tdl (ADJ-055) mechanism; no sourced unique capability (§23 Tier 3) - promote if Board wants a second Telegram acquisition reference |
| TEC-142 | RxDownload | Download engines and libraries | https://blog.gitcode.com/09c10378ff1b3a6073e4c41436c30798.html; Inactive (last push 2021-10-28); Apache-2.0 (GitHub licence metadata) | Abandoned (last push 2021-10-28), no sourced unique capability (§23 Tier 3) |
| DSK-223 | WarpDL | Desktop download managers (Windows, macOS, Linux) | https://sourceforge.net/software/download-managers/windows; Active (last push 2026-10-05); MIT (GitHub licence metadata) | Thin evidence on features; no sourced unique capability (§23 Tier 3) |
| DSK-224 | Cross Platform Download Manager (CDM) | Desktop download managers (Windows, macOS, Linux) | https://awesome.ecosyste.ms/projects/github.com%2Fadel-bakhshi%2Fcrossplatformdownloadmanager; Active (last push 2026-06-13); AGPL-3.0 (GitHub licence metadata) | Clone-class OSS DM; no sourced unique capability (§23 Tier 3) |
| DSK-225 | Risuko | Desktop download managers (Windows, macOS, Linux) | https://awesome.ecosyste.ms/projects/github.com%2FYueMiyuki%2FRisuko; Active (last push 2026-11-18); MIT (GitHub licence metadata) | Thin evidence on features (§23 Tier 3); active - promote to 2 if features confirmed |
| DSK-226 | Ferrix | Desktop download managers (Windows, macOS, Linux) | https://relatedrepos.com/gh/mehranTaslimi/Ferrix; Possibly dormant (last push 2025-10-21); Apache-2.0 (GitHub licence metadata) | No push for ~13 months; clone-class Rust/Tauri DM (§23 Tier 3) |
| ADJ-158 | OneDL | Cloud, remote and offline download services | https://github.com/debridmediamanager/awesome-debrid; Active (last push 2026-05-03); AGPL-3.0 (GitHub licence metadata) | Small project; no sourced unique capability (§23 Tier 3) |
| DSK-227 | BATorrent | Torrent and P2P clients | https://www.neowin.net/software/batorrent-410/; Active (last push 2026-10-22); UNKNOWN | Thin evidence; no sourced unique capability (§23 Tier 3) |
| TEC-143 | Rapel | Download engines and libraries | https://bittide.aicompass.dev/article/8d5c02d1-fc58-4c4a-ab0c-329e83171325; Active (last push 2026-05-29); UNKNOWN | Small project (§23 Tier 3); technique relevant to mobile networks |
| DSK-228 | NextGen DLM | Desktop download managers (Windows, macOS, Linux) | https://dev.to/faisal_rehman_5a8de221423/show-hn-nextgen-dlm-a-lightweight-open-source-download-manager-built-in-rust-tauri-memory-4if2; UNKNOWN; Claimed open source (NOT VERIFIED) | Thin evidence, no repository found (§23 Tier 3) |
| DSK-229 | Rivlet | Desktop download managers (Windows, macOS, Linux) | https://www.hunted.space/product/rivlet; UNKNOWN; UNKNOWN | New closed free DM, thin evidence (§23 Tier 3) |
| DSK-230 | KelpsGet | Desktop download managers (Windows, macOS, Linux) | https://hn-341ss1ggs-svelte.vercel.app/item/44069405; UNKNOWN; UNKNOWN | Thin evidence, repository not located (§23 Tier 3) |
| DSK-231 | Velox / VeloxFetch segmented download manager | Desktop download managers (Windows, macOS, Linux) | https://sourceforge.net/p/velox-download-manager/; Active (VeloxFetch push 2026-11-05); UNKNOWN | Thin evidence (§23 Tier 3) |
| DSK-232 | moin | Desktop download managers (Windows, macOS, Linux) | https://github.com/exxvius/moin; Active (last push 2026-07-25); MIT (GitHub licence metadata) | Early project, 1 star (§23 Tier 3) |
| DSK-233 | Ariafx | Desktop download managers (Windows, macOS, Linux) | https://awesome.ecosyste.ms/projects/github.com%2Fmuhammad-salem%2Fariafx; Active (last push 2026-08-17); GPL-3.0 (GitHub licence metadata) | Small aria2-style GUI (§23 Tier 3) |
| DSK-234 | yoDownet | Desktop download managers (Windows, macOS, Linux) | https://awesome.ecosyste.ms/projects/github.com%2Falir3z4%2Fyodownet; Abandoned (last push 2014-10-04); None stated | Abandoned since 2014 (§23 Tier 3) |
| DSK-235 | QuantumDownloadManager | Desktop download managers (Windows, macOS, Linux) | https://awesome.ecosyste.ms/projects/github.com%2Ftimothyl96%2Fquantumdownloadmanager; Abandoned (last push 2020-11-13); None stated | Abandoned 2020 (§23 Tier 3) |
| DSK-236 | TERRA Download Manager | Desktop download managers (Windows, macOS, Linux) | https://awesome.ecosyste.ms/projects/github.com%2Fn-elmer%2Fterra-download-manager; Inactive (last push 2023-03-24); GPL-3.0 (GitHub licence metadata) | Inactive since 2023 (§23 Tier 3) |
| DSK-237 | FreeRapid Downloader | Desktop download managers (Windows, macOS, Linux) | https://sourceforge.net/software/download-managers/windows; UNKNOWN (likely abandoned); UNKNOWN | Historical hoster DM, no sourced unique capability (§23 Tier 3) |
| DSK-238 | GetGo Download Manager | Desktop download managers (Windows, macOS, Linux) | https://sourceforge.net/software/download-managers/windows; UNKNOWN; UNKNOWN | Thin evidence (§23 Tier 3) |
| DSK-239 | CloudGrab | Desktop download managers (Windows, macOS, Linux) | https://sourceforge.net/software/download-managers/windows; UNKNOWN; UNKNOWN | Thin evidence (§23 Tier 3) |
| DSK-240 | Website Ripper Copier | Desktop download managers (Windows, macOS, Linux) | https://sourceforge.net/software/download-managers/windows; UNKNOWN; UNKNOWN | Site ripper, HTTrack (DSK-049) covers the class (§23 Tier 3) |
| DSK-241 | Mipony | Desktop download managers (Windows, macOS, Linux) | https://github.com/debridmediamanager/awesome-debrid; UNKNOWN; UNKNOWN | Hoster DM; JDownloader (DSK-002) covers the class (§23 Tier 3) |
| AND-098 | pyLoad Android client | Android download managers | https://f-droid.org/ar/categories/download/index.html; UNKNOWN; UNKNOWN | Companion remote for pyLoad (DSK-018) (§23 Tier 3) |
| AND-099 | Punch-hole Download Progress | Android download managers | https://f-droid.org/ar/categories/download/index.html; UNKNOWN; UNKNOWN | Marginal relevance (§23 Tier 3); UX idea (progress ring around camera cut-out) |
| AND-100 | Downloader TV Browser & Files | Android download managers | https://appgoblin.info/apps/com.downloader.tv.installer.xapk; UNKNOWN; UNKNOWN | Clone of Downloader by AFTVnews (AND-036) (§23 Tier 3) |
| AND-101 | Odin (IPFS lite node) | Torrent and P2P clients | https://f-droid.org/ar/categories/download/index.html; UNKNOWN; UNKNOWN | Marginal relevance (§23 Tier 3); IPFS class covered by ADJ-017/TEC-057 |
| DSK-242 | NanoTorrent | Torrent and P2P clients | https://alternativeto.net/software/nanotorrent/about/; Active (Power2All/nanotorrent push 2026-11-16); UNKNOWN | Small project (§23 Tier 3) |
| AND-102 | VMate | Media and stream downloaders | https://www.tribuneindia.com/news/business/top-8-free-newpipe-alternatives-for-video-downloads; UNKNOWN; UNKNOWN | Marginal relevance (§23 Tier 3) |
| DSK-243 | VideoHunter | Media and stream downloaders | https://www.tribuneindia.com/news/business/top-8-free-newpipe-alternatives-for-video-downloads; UNKNOWN; Proprietary | Commercial yt-dlp-class clone (§23 Tier 3) |
| ADJ-159 | Y2Mate | Media and stream downloaders | https://www.tribuneindia.com/news/business/top-8-free-newpipe-alternatives-for-video-downloads; UNKNOWN; UNKNOWN | Web clone class (§23 Tier 3) |
| ADJ-160 | KeepVid | Media and stream downloaders | https://www.tribuneindia.com/news/business/top-8-free-newpipe-alternatives-for-video-downloads; UNKNOWN; UNKNOWN | Historical web downloader (§23 Tier 3) |
| ADJ-161 | yt-dlp-telegram-bot | Media and stream downloaders | https://github.com/nonoo/yt-dlp-telegram-bot; Inactive (last push 2024-08-16); MIT (GitHub licence metadata) | Inactive since 2024-08; bot pattern covered by ADJ-134 (§23 Tier 3) |
| ADJ-162 | Boxbit | Cloud, remote and offline download services | https://github.com/debridmediamanager/awesome-debrid; UNKNOWN; UNKNOWN | Thin evidence (§23 Tier 3) |
| ADJ-163 | Simple Torrent (fork of cloud-torrent) | Cloud, remote and offline download services | https://github.com/debridmediamanager/awesome-debrid; UNKNOWN; UNKNOWN | Fork of ADJ-080 (§23 Tier 3) |
| ADJ-164 | LazyDebrid | Cloud, remote and offline download services | https://github.com/debridmediamanager/awesome-debrid; UNKNOWN; UNKNOWN | Small client (§23 Tier 3) |
| AND-103 | Xunlei private cloud (迅雷私有云) | Cloud, remote and offline download services | https://sj.qq.com/appdetail/com.lightning.dl; UNKNOWN; UNKNOWN | Possibly part of Xunlei (DSK-035/AND-050) - check before audit (§23 Tier 3) |
| AND-104 | 星速BT磁力种子下载器 (Xingsu BT) | Torrent and P2P clients | https://sj.qq.com/topic/200075936; UNKNOWN; UNKNOWN | Regional store clone, thin evidence (§23 Tier 3) |
| AND-105 | 磁力宅 (Magnet Otaku) | Torrent and P2P clients | https://sj.qq.com/topic/200075936; UNKNOWN; UNKNOWN | Regional store clone (§23 Tier 3) |
| AND-106 | 磁力云 (Cili Yun) | Torrent and P2P clients | https://sj.qq.com/topic/200075936; UNKNOWN; UNKNOWN | Regional store clone (§23 Tier 3) |
| AND-107 | 磁力猫 (Cili Mao) | Torrent and P2P clients | https://sj.qq.com/topic/200075936; UNKNOWN; UNKNOWN | Regional store clone (§23 Tier 3) |
| AND-108 | M3U8下载器 (singxie) | Media and stream downloaders | https://sj.qq.com/topic/200075936; UNKNOWN; UNKNOWN | Regional store app, thin evidence (§23 Tier 3) |
| AND-109 | MU迅虎下载器 | Android download managers | https://sj.qq.com/appdetail/com.lightning.dl; UNKNOWN; UNKNOWN | Regional store app, title only (§23 Tier 3) |
| AND-110 | 柚子下载 (Youzi Download) | Android download managers | https://sj.qq.com/appdetail/com.lightning.dl; UNKNOWN; UNKNOWN | Regional store app, title only (§23 Tier 3) |
| AND-111 | 闪电下载器 / 视频链接下载器 | Media and stream downloaders | https://sj.qq.com/appdetail/com.lightning.dl; UNKNOWN; UNKNOWN | Regional store app (§23 Tier 3) |
| AND-112 | 网页资源捕捉器 (web resource catcher) | Media and stream downloaders | https://sj.qq.com/appdetail/com.lightning.dl; UNKNOWN; UNKNOWN | Regional store app, title only (§23 Tier 3) |
| AND-113 | Download app com.idownow.dadownload | Android download managers | https://sj.qq.com/appdetail/com.idownow.dadownload; UNKNOWN; UNKNOWN | Identity unknown; may be a re-listing of Download Accelerator Plus (AND-004) - check (§23 Tier 3) |

## 4. The two fast-growing repositories flagged by discovery

**Mister Download Manager (DSK-053): covered.** The provisional Tier 2 is confirmed as a minimum. My source adds facts missing from the record:
- Repository and platforms: https://github.com/anefzaoui/misterdownloadmanager, licence GPL-3.0. Windows 10/11 is the stable target; macOS and Linux builds are experimental; a headless server mode runs on NAS, Docker or Unraid.
- Features: up to 128 connections; HTTP, FTP, torrent and magnet in one queue; Real-Debrid, AllDebrid and Premiumize links; yt-dlp video; extensions for 6 browsers; resume after crash; scheduler; **import of an IDM download list**; local API for MCP assistants; **86 interface languages including right-to-left**.
- Version: 0.5.0 per opensourcealternatives.to and 0.5.2 per the MajorGeeks listing title. The record currently says UNKNOWN.
- Stars: about 9.6K in that undated snapshot against 12,810 recorded on 2026-11-18, which is consistent with fast growth.
- Recommendation: audit it first among the Tier 2 items. A Tier 1 case ("capability no other candidate has": IDM-list import plus debrid plus MCP in one Android-relevant feature set) needs a Board decision.

**omniget (DSK-054): covered, but the record describes it wrongly.** The current relevance note reads "Local MCP server giving a coding agent a desktop toolbox". LinuxLinks (reviewed April 2026, updated September 2026, version 0.10.1) describes something else:
- It is a Tauri desktop **media downloader**, licence GPL-3.0.
- It relies on yt-dlp and FFmpeg (which it installs and updates itself) and on gallery-dl.
- It handles torrents and magnet links in one queue with pause, resume and retry.
- The MCP server is optional and disabled by default.
- The course downloader, Telegram downloader and plugin system were removed.
- Packages: Linux DEB, RPM and AppImage builds for x86_64 and ARM64. Search titles also show AUR (`omniget-git`) and winget (`tonhowtf.OmniGet`) listings.
- Recommendation: recategorise it to Media and stream downloaders (team E), correct the relevance note, and keep Tier 2.

## 5. Chinese category
- **Result:** the discovery team said the Chinese category was not saturated, and this search confirms it. Of 12 Chinese blind items, only Xunlei was registered.
- **What was missed:** a whole Android store segment, found through Tencent YYB similar-apps and topic pages (none of the earlier passes searched a Chinese Android store):
  - magnet/BT apps: 星速BT, 磁力宅, 磁力云, 磁力猫
  - an HLS downloader: M3U8下载器
  - general downloaders: MU迅虎下载器, 柚子下载, 闪电下载器, 网页资源捕捉器
  - Xunlei private cloud
  - the Cat-Catch extension
  - the RxDownload library
- **How strong the evidence is:** most store items are title-only and look like low-quality clones, so they are Tier 3.
- **Gap that remains:** Huawei AppGallery, Xiaomi GetApps, Coolapk (酷安) and HarmonyOS NEXT were **not reached**. The HarmonyOS search returned only developer API articles (ohos.request).
- **Related check:** AND-050 (Xunlei Android) records "Last release 2022-10-11 (Wikipedia comparison)" as its maintenance status. Re-check this against the YYB listing; it is probably stale.

## 6. Can each category be closed? (§9a condition 2: an independent search adds no Tier 1/2 candidate)

| Category | 1X adds a Tier 1/2? | Recommendation |
|---|---|---|
| Android download managers (AND_DM) | No (3 Tier 3 only) | Condition 2 met. Can pause if the coverage report shows two passes with no Tier 1/2 additions (condition 1) and is filed (condition 3). Record the Android TV clone and the Xposed UX idea. |
| Desktop download managers (DSK_DM) | No (18 NEW, all Tier 3) | Condition 2 met, but its overlap (62%) is the lowest of the large categories, driven by new small Rust/Tauri projects. Pause, and put a periodic Show HN / Product Hunt / dev.to sweep on the watch-list. |
| Engines and libraries (ENG) | No (Rapel, RxDownload, OneDL; all Tier 3) | Condition 2 met. The blind sample is small (4), so the confidence is low. Pause with a note that Chinese Android libraries were not searched in depth. |
| Media and stream downloaders (MEDIA) | **Yes** (SaveFrom.net) | **Do not close.** Add a web-service downloader pass (SaveFrom, Y2Mate class) and Telegram downloaders (telegram_media_downloader, 2.7K stars). |
| Torrent and P2P (P2P) | **Yes** (superseedr) | **Do not close.** Run one more pass on new 2025-2026 clients (Neowin, LinuxLinks, AlternativeTo "new") and on Chinese-store magnet apps. |
| Browser extensions (BRX) | **Yes** (Cat-Catch, 23K stars) | **Do not close.** Run a pass on the Chrome Web Store, Edge Add-ons and Chinese extension lists (resource sniffers, m3u8). |
| Cloud, remote and debrid (CLOUD) | No (3 Tier 3) | Condition 2 met, and this category has the highest overlap (88%). Can pause. |
| Regional: Chinese | Tier 3 only, but 8% overlap | **Do not close.** Run a dedicated Chinese pass on Tencent YYB, Huawei AppGallery, Xiaomi, Coolapk and HarmonyOS. The low overlap shows a method gap even though the items found are Tier 3. |
| Regional: Persian, Russian, Turkish | No (all covered) | Can pause. |
| Regional: Japanese, Korean, Vietnamese, Indonesian, Arabic, LatAm | Searches returned only global tools | Conditionally pause. Evidence of no local tools is weak, so record it as a gap rather than as saturation. |

The strongest permitted statement for any paused category is "discovery paused, coverage as reported" (§9a).

## 7. Files
- `01_COMPETITOR_DISCOVERY/Batch_1X_blind_list.csv`: 152 rows, 8 columns, written before the comparison.
- `PROJECT_CONTROL/APPLICATION_REGISTRY_1X_new.csv`: 50 rows, live registry header (19 columns). Both files were checked with Python's csv module (consistent widths, unique IDs, header identical to `APPLICATION_REGISTRY.csv`).
- No other project file was edited.
