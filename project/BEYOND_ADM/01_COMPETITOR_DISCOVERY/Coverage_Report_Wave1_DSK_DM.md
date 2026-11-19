# Coverage Report — Desktop download managers (Windows, macOS, Linux) (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: B, run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY PAUSED, coverage as reported** (Board ruling D-080 item 1) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Desktop download managers (Windows, macOS, Linux)" ضمن الموجة الأولى. سُجّل 70 مرشحًا جديدًا (منها 11 في المستوى المبدئي 1 أو 2) إضافة إلى 27 عنصرًا مغطى سابقًا. أُجريت 7 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 1 | Encyclopaedia: Wikipedia Comparison of download managers (and 2023 Kiwix copy of the list) | NOT TALLIED (known names were not counted) | 7 | 1 | Wave 1 discovery agent |
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries) | NOT TALLIED (known names were not counted) | 10 | 5 | Wave 1 discovery agent |
| 3 | Alternative-listing site: alternativeto.net (ADM pages 1-7, IDM, 1DM p2, DownThemAll, Chrono) | NOT TALLIED (known names were not counted) | 43 | 4 | Wave 1 discovery agent |
| 4 | Non-English and regional: Russian (lifehacker.ru, comss.ru, ixbt), Chinese (v2ex thread), Japanese (forest.watch.impress), Arabic/Indonesian (GitHub regional projects) | NOT TALLIED (known names were not counted) | 8 | 1 | Wave 1 discovery agent |
| 5 | Platform lists: macOS lists (eltima 13 Mac managers, dev.to 2026 list) | NOT TALLIED (known names were not counted) | 2 | 0 | Wave 1 discovery agent |
| 6 | Targeted official-site/listing checks (WFDownloader, Ant DM, Stacher) and alternativeto qBittorrent | NOT TALLIED (known names were not counted) | 0 | 0 | Wave 1 discovery agent |
| 7 | Desktop package repository: Chocolatey community search "download manager" | NOT TALLIED (known names were not counted) | 0 | 0 | Wave 1 discovery agent |

Note: pass numbers are shared across categories (the same method family has the same number). A category skips a number when that method was not applied to it.

## Independent search

| Reviewer | Method (designed without seeing the passes above) | Candidates found | New | New with provisional Tier 1 or 2 |
|---|---|---|---|---|
| 1X, 1Y, 1Z run (see `Batch_1X_Independent_Search_Report.md`, `Batch_1Y_Report.md`, `Batch_1Z_Report.md`); status per D-080 | — | — | — | — |

## Result

| Provisional tier | New candidates | Already covered (in scope) |
|---|---|---|
| 1 | 0 | 9 |
| 2 | 11 | 0 |
| 3 | 59 | 0 |
| TBD | 0 | 18 |
| Total | 70 | 27 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 6 added 0, pass 7 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| DSK-050 | Ghost Downloader 3 (desktop) | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| DSK-051 | FluxDown (desktop) | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 3 |
| DSK-052 | File Centipede (文件蜈蚣) | Windows, Linux, browser extensions | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); combines upload and download, SSH/FTP and BitTorrent | 2 |
| DSK-053 | Mister Download Manager | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); very fast star growth, verify | 2 |
| DSK-054 | omniget | Desktop (local MCP server) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); agent-driven interface (MCP) worth checking | 2 |
| DSK-055 | net-merge (desktop) | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| DSK-059 | WFDownloader App | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); site crawling and batch categorisation | 3 |
| DSK-060 | Ant Download Manager (AntDM) | Windows + extensions for many browsers | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 3 |
| DSK-061 | Download Master | Windows | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); long-running in Russian-speaking markets | 4 |
| DSK-063 | KGet | Linux (KDE); macOS/Windows per Wikipedia | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 1 |
| DSK-089 | Transloader | macOS, iPhone, iPad | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); start downloads on a Mac from iPhone/iPad (remote trigger) | 3 |

Regional rows: Chinese (bilingual project) 1, Chinese (project text) 1, Chinese 4, Russian/Ukrainian 1, Russian 1, Indonesian 1, Arabic 1, Japanese 1. Legal or terms flags: 0 rows. Historical/abandoned flags: 15 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = DSK_DM).

## Known gaps and unknowns

- Mac App Store, Microsoft Store, winget and Homebrew were not searched.
- Japanese and Korean current managers beyond Irvine not investigated.
- NetAnts, Orbit Downloader, Mass Downloader and other historic Windows managers: no readable source found this session (NOT INVESTIGATED).
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

Store-category data (Microsoft Store, Mac App Store, winget, Homebrew); any new manager with a sourced unique capability. Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
