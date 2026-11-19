# Coverage Report — Android download managers (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: A, run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY PAUSED, coverage as reported** (Board ruling D-080 item 1; batches 1X, 1Y, 1Z added no Tier 1/2 Android download manager) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Android download managers" ضمن الموجة الأولى. سُجّل 20 مرشحًا جديدًا (منها 5 في المستوى المبدئي 1 أو 2) إضافة إلى 20 عنصرًا مغطى سابقًا. أُجريت 5 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 1 | Catalogue listings: IzzyOnDroid "Download Manager" category; F-Droid Download category (2 pages) and F-Droid search; Wikipedia BitTorrent comparison (Android rows); English review lists (geekchamp) | NOT TALLIED (known names were not counted) | 8 | 2 | Wave 1 discovery agent |
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries); Android Kotlin/Java keyword queries | NOT TALLIED (known names were not counted) | 3 | 2 | Wave 1 discovery agent |
| 3 | Alternative-listing site: alternativeto.net ADM alternatives pages 1-7, FDM (Android filter), 1DM page 2 | NOT TALLIED (known names were not counted) | 3 | 1 | Wave 1 discovery agent |
| 4 | Non-English and regional: Russian (lifehacker.ru, trashbox), Chinese (sspai, v2ex, zhihu - zhihu unreadable), Persian (Cafe Bazaar via search; store pages refuse robots), Arabic and Indonesian web searches | NOT TALLIED (known names were not counted) | 6 | 0 | Wave 1 discovery agent |
| 6 | Confirmation search: 2026 Play-Store-oriented review search; alternativeto qBittorrent page (Android rows) | NOT TALLIED (known names were not counted) | 0 | 0 | Wave 1 discovery agent |

Note: pass numbers are shared across categories (the same method family has the same number). A category skips a number when that method was not applied to it.

## Independent search

| Reviewer | Method (designed without seeing the passes above) | Candidates found | New | New with provisional Tier 1 or 2 |
|---|---|---|---|---|
| 1X, 1Y, 1Z run (see `Batch_1X_Independent_Search_Report.md`, `Batch_1Y_Report.md`, `Batch_1Z_Report.md`); status per D-080 | — | — | — | — |

## Result

| Provisional tier | New candidates | Already covered (in scope) |
|---|---|---|
| 1 | 0 | 7 |
| 2 | 5 | 0 |
| 3 | 15 | 0 |
| TBD | 0 | 13 |
| Total | 20 | 20 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 4 added 0, pass 6 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| AND-037 | Maglev | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| AND-044 | KnightLoader (Android remote) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 1 |
| AND-047 | net-merge (Android) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); multi-interface bonding is relevant to acceleration | 2 |
| AND-049 | BitComet (Android) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 3 |
| AND-050 | Xunlei (Android) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); regional leader candidate (needs source) | 1 |

Regional rows: Chinese 1, Persian (Iran, Cafe Bazaar) 6. Legal or terms flags: 1 rows. Historical/abandoned flags: 0 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = AND_DM).

## Known gaps and unknowns

- Google Play category pages were not read (no store-listing fetch); install counts and current versions are UNKNOWN for most closed-source apps.
- Cafe Bazaar, Myket, Huawei AppGallery, Xiaomi GetApps, Aptoide and APKPure pages refuse automated reading or were not tried; Persian rows rest on search-result titles.
- Indian and Indonesian Android download managers: searches returned only global apps; no regional store was readable.
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

A new Android manager with store evidence of wide use, or any source showing a capability absent from ADM; readable Play/Bazaar/AppGallery category data. Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
