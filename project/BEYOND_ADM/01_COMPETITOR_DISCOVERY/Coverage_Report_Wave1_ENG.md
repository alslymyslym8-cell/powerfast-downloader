# Coverage Report — Download engines and libraries (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: K (with D, UA-7), run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY PAUSED, coverage as reported — low confidence** (Board ruling D-080 item 1) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Download engines and libraries" ضمن الموجة الأولى. سُجّل 43 مرشحًا جديدًا (منها 12 في المستوى المبدئي 1 أو 2) إضافة إلى 27 عنصرًا مغطى سابقًا. أُجريت 5 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries); Android library and BitTorrent library queries | NOT TALLIED (known names were not counted) | 26 | 9 | Wave 1 discovery agent |
| 5 | Targeted single-repository lookups (rqbit, Transmission core, OkDownload) | NOT TALLIED (known names were not counted) | 2 | 2 | Wave 1 discovery agent |
| 6 | Dependency tracing: Gopeed go.mod, AB Download Manager libs.versions.toml, LibreTorrent and YTDLnis build.gradle | NOT TALLIED (known names were not counted) | 12 | 1 | Wave 1 discovery agent |
| 7 | Package registry: Maven Central search ("bittorrent", "downloader android") | NOT TALLIED (known names were not counted) | 2 | 0 | Wave 1 discovery agent |
| 8 | Encyclopaedia: Wikipedia BitTorrent comparison (library notes) | NOT TALLIED (known names were not counted) | 1 | 0 | Wave 1 discovery agent |

Note: pass numbers are shared across categories (the same method family has the same number). A category skips a number when that method was not applied to it.

## Independent search

| Reviewer | Method (designed without seeing the passes above) | Candidates found | New | New with provisional Tier 1 or 2 |
|---|---|---|---|---|
| 1X, 1Y, 1Z run (see `Batch_1X_Independent_Search_Report.md`, `Batch_1Y_Report.md`, `Batch_1Z_Report.md`); status per D-080 | — | — | — | — |

## Result

| Provisional tier | New candidates | Already covered (in scope) |
|---|---|---|
| 1 | 0 | 0 |
| 2 | 12 | 0 |
| 3 | 31 | 0 |
| TBD | 0 | 27 |
| Total | 43 | 27 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 7 added 0, pass 8 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| TEC-099 | PRDownloader | Android library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| TEC-100 | Fetch (tonyofrancis) | Android library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| TEC-101 | FileDownloader (lingochamp) | Android library | 2 | Widely adopted (11k stars) multi-connection resume library; maintenance slowing (§23 Tier 2) | 2 |
| TEC-103 | Ketch (khushpanchal) | Android library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); built on WorkManager, matches the planned Android stack | 2 |
| TEC-109 | axel | CLI (Linux/Unix) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| TEC-110 | anacrolix/torrent | Go library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| TEC-111 | bt (atomashpolskiy) | Java library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); pure-Java BitTorrent stack relevant to a JVM core (D-076) | 2 |
| TEC-114 | rqbit / librqbit | Rust library + client | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| TEC-115 | WebTorrent | JavaScript library (browser and Node) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); BitTorrent over WebRTC in browsers | 2 |
| TEC-116 | libtransmission (Transmission core) | C/C++ library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| TEC-119 | TrackersListCollection | Data list | 2 | Maintained daily data source used to speed up magnet links (§23 Tier 2) | 2 |
| TEC-127 | goed2k | Go library | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); eD2K engine embedded in a covered product (Gopeed) | 6 |

Regional rows: Chinese (bilingual) 1. Legal or terms flags: 4 rows. Historical/abandoned flags: 0 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = ENG).

## Known gaps and unknowns

- Licence facts (§13) for new technologies are NOT INVESTIGATED beyond repository metadata.
- Metalink, zsync and HTTP/3 client libraries for Android not searched as a class.
- Dependency tracing covered 4 projects only.
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

Further dependency tracing of open-source products (batch 1E pass 2) finding an engine not registered. Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
