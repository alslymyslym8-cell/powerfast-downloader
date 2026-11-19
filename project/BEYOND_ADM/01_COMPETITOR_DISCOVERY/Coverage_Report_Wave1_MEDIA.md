# Coverage Report — Media and stream downloaders (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: E (UA-6), run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY PAUSED, coverage as reported** (Board ruling D-080 item 1 pauses the SaveFrom-class web-downloader area that kept this category open after 1X; D-080 lists no media sub-area as open — Verifier reading, Board to confirm) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Media and stream downloaders" ضمن الموجة الأولى. سُجّل 86 مرشحًا جديدًا (منها 16 في المستوى المبدئي 1 أو 2) إضافة إلى 17 عنصرًا مغطى سابقًا. أُجريت 7 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 1 | Catalogues: F-Droid Download category, Wikipedia download-manager comparison, English review lists (techloy, propakistani) | NOT TALLIED (known names were not counted) | 11 | 1 | Wave 1 discovery agent |
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries) | NOT TALLIED (known names were not counted) | 42 | 12 | Wave 1 discovery agent |
| 3 | Alternative-listing site: alternativeto.net (Snaptube, 4K Video Downloader, IDM) | NOT TALLIED (known names were not counted) | 6 | 0 | Wave 1 discovery agent |
| 4 | Regional: Chinese and other regional projects found via GitHub topic results and V2EX | NOT TALLIED (known names were not counted) | 13 | 0 | Wave 1 discovery agent |
| 5 | Targeted official sites and single-repository lookups (Downie, Tartube, you-get) | NOT TALLIED (known names were not counted) | 3 | 3 | Wave 1 discovery agent |
| 6 | Desktop package repository: Chocolatey community search "video downloader"; Stacher and alternativeto DownloadHelper checks | NOT TALLIED (known names were not counted) | 11 | 0 | Wave 1 discovery agent |
| 7 | Encyclopaedia: Wikipedia youtube-dl article (forks) | NOT TALLIED (known names were not counted) | 0 | 0 | Wave 1 discovery agent |

Note: pass numbers are shared across categories (the same method family has the same number). A category skips a number when that method was not applied to it.

## Independent search

| Reviewer | Method (designed without seeing the passes above) | Candidates found | New | New with provisional Tier 1 or 2 |
|---|---|---|---|---|
| 1X, 1Y, 1Z run (see `Batch_1X_Independent_Search_Report.md`, `Batch_1Y_Report.md`, `Batch_1Z_Report.md`); status per D-080 | — | — | — | — |

## Result

| Provisional tier | New candidates | Already covered (in scope) |
|---|---|---|
| 1 | 0 | 0 |
| 2 | 16 | 0 |
| 3 | 70 | 0 |
| TBD | 0 | 17 |
| Total | 86 | 17 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 6 added 0, pass 7 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| ADJ-047 | lux (formerly annie) | CLI + Go library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); strong coverage of Chinese video sites | 2 |
| ADJ-048 | you-get | CLI (Python) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); historically important | 5 |
| ADJ-055 | tdl | CLI (Go) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); Telegram as a download source | 2 |
| ADJ-064 | MeTube | Self-hosted web UI | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| ADJ-065 | Tube Archivist | Self-hosted server | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| ADJ-066 | Pinchflat | Self-hosted server | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| ADJ-067 | ytdl-sub | CLI/self-hosted | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); automation and metadata generation | 2 |
| DSK-120 | YoutubeDownloader (Tyrrrz) | Windows (desktop) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| DSK-121 | ytDownloader (aandrew-me) | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| DSK-122 | Open Video Downloader (youtube-dl-gui) | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| DSK-124 | Parabolic | Linux, Windows | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| DSK-125 | Tartube | Windows, Linux, macOS | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); channel/playlist monitoring and archive | 5 |
| DSK-126 | VidBee | Desktop | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); local transcription with speaker labels | 2 |
| DSK-127 | MediaGo | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); m3u8/HLS sniffing from pages | 2 |
| DSK-139 | Downie | macOS | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); macOS leader candidate | 5 |
| AND-058 | Super Video Downloader (SuperX) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); in-app browser with M3U8 and MPD | 1 |

Regional rows: Chinese site focus 1, Chinese 14, Chinese (bilingual) 2, Arabic store name on F-Droid (سوبر-اكس) 1. Legal or terms flags: 6 rows. Historical/abandoned flags: 5 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = MEDIA).

## Known gaps and unknowns

- Web-based downloaders (SaveFrom-type sites) not registered: only search titles seen.
- Google Play video-downloader listings not read.
- Supported-site lists of extractors are batch 1F work, not done here.
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

A new extractor family or a media tool with a sourced capability not in the registry. Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
