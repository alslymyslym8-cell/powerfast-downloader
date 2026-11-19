# Coverage Report — Browser download managers and extensions (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: C (UA-5), run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY OPEN — carried to Wave 2, not saturated** (Board ruling D-080 item 2: GitHub-topic tracing next; Chrome/Edge user counts are a tool gap) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Browser download managers and extensions" ضمن الموجة الأولى. سُجّل 33 مرشحًا جديدًا (منها 4 في المستوى المبدئي 1 أو 2) إضافة إلى 2 عنصرًا مغطى سابقًا. أُجريت 6 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries) | NOT TALLIED (known names were not counted) | 7 | 1 | Wave 1 discovery agent |
| 3 | Alternative-listing site: alternativeto.net (Chrono, ADM pages) | NOT TALLIED (known names were not counted) | 1 | 0 | Wave 1 discovery agent |
| 4 | Regional: Chinese userscripts and extensions (LinkSwift, 115 extension) | NOT TALLIED (known names were not counted) | 2 | 1 | Wave 1 discovery agent |
| 5 | Extension review lists and store pages via search: theluckystrike Chrome DM list, web-highlights video-extension list, Chrome Web Store result pages; debrid extension lists | NOT TALLIED (known names were not counted) | 16 | 2 | Wave 1 discovery agent |
| 6 | alternativeto Video DownloadHelper alternatives and DownloadHelper-alternatives search | NOT TALLIED (known names were not counted) | 0 | 0 | Wave 1 discovery agent |
| 7 | Firefox Add-ons via search-engine results (AMO pages refuse automated reading) | NOT TALLIED (known names were not counted) | 7 | 0 | Wave 1 discovery agent |

Note: pass numbers are shared across categories (the same method family has the same number). A category skips a number when that method was not applied to it.

## Independent search

| Reviewer | Method (designed without seeing the passes above) | Candidates found | New | New with provisional Tier 1 or 2 |
|---|---|---|---|---|
| 1X, 1Y, 1Z run (see `Batch_1X_Independent_Search_Report.md`, `Batch_1Y_Report.md`, `Batch_1Z_Report.md`); status per D-080 | — | — | — | — |

## Result

| Provisional tier | New candidates | Already covered (in scope) |
|---|---|---|
| 1 | 0 | 0 |
| 2 | 4 | 0 |
| 3 | 29 | 0 |
| TBD | 0 | 2 |
| Total | 33 | 2 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 6 added 0, pass 7 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| DSK-191 | FetchV - Video Downloader for m3u8 & HLS | Chrome extension | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); HLS capture in the browser | 5 |
| DSK-192 | Stream Recorder - HLS & m3u8 Video Downloader | Chrome extension | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); live HLS recording | 5 |
| DSK-200 | Aria2 Explorer | Chromium extension | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); full aria2 task management in the browser | 2 |
| DSK-209 | LinkSwift (网盘直链下载助手) | Userscript (browser) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); direct-link extraction for many Chinese cloud drives | 4 |

Regional rows: Chinese 2. Legal or terms flags: 1 rows. Historical/abandoned flags: 2 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = BRX).

## Known gaps and unknowns

- Chrome Web Store and AMO category listings could not be read directly; user counts come from third-party articles.
- Edge Add-ons, Opera add-ons and Safari extensions not searched.
- Userscript hubs (Greasy Fork) not searched as a source.
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

Readable extension-store category data; a new capture mechanism (for example new manifest-based capture). Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
