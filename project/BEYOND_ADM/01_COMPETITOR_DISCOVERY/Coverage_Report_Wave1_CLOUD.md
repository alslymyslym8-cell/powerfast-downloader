# Coverage Report — Cloud, remote and offline download services (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: L (UA-8), run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY PAUSED, coverage as reported** (Board ruling D-080 item 1, cloud/debrid) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Cloud, remote and offline download services" ضمن الموجة الأولى. سُجّل 71 مرشحًا جديدًا (منها 16 في المستوى المبدئي 1 أو 2) إضافة إلى 10 عنصرًا مغطى سابقًا. أُجريت 7 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 1 | Catalogues: IzzyOnDroid and F-Droid (debrid and remote clients) | NOT TALLIED (known names were not counted) | 2 | 1 | Wave 1 discovery agent |
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries) | NOT TALLIED (known names were not counted) | 19 | 2 | Wave 1 discovery agent |
| 3 | Alternative-listing site: alternativeto.net Real-Debrid alternatives | NOT TALLIED (known names were not counted) | 1 | 0 | Wave 1 discovery agent |
| 4 | Regional: Chinese cloud/offline download (v2ex threads, awesome-debrid Chinese section) | NOT TALLIED (known names were not counted) | 8 | 4 | Wave 1 discovery agent |
| 5 | Specialist lists and vendor pages: awesome-debrid, debrid-services-comparison, QNAP and ASUSTOR app pages | NOT TALLIED (known names were not counted) | 35 | 9 | Wave 1 discovery agent |
| 6 | Seedbox vendor lists: Pulsed Media seedbox comparison wiki, RapidSeedbox blog, r/seedboxes vendor wiki (via search) | NOT TALLIED (known names were not counted) | 5 | 0 | Wave 1 discovery agent |
| 7 | Container catalogue: linuxserver.io images on Docker Hub | NOT TALLIED (known names were not counted) | 1 | 0 | Wave 1 discovery agent |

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
| 3 | 55 | 0 |
| TBD | 0 | 10 |
| Total | 71 | 10 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 6 added 0, pass 7 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| ADJ-088 | Debrid-Link | Web service | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-089 | Offcloud | Web service | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-090 | put.io | Web service | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-091 | Seedr | Web service | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-106 | Webtor.io | Web service | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-110 | MultCloud | Web service | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); remote upload into 30+ cloud drives | 5 |
| ADJ-118 | 115 cloud (offline download) | Web service and apps | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); server-side offline download, regional leader candidate | 4 |
| ADJ-119 | Xunlei Cloud Drive (offline download) | Web service and apps | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); server-side offline download, regional leader candidate | 4 |
| ADJ-120 | Quark Drive (BT/magnet) | Web service and apps | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); server-side offline download, regional leader candidate | 4 |
| ADJ-121 | Baidu Netdisk (offline download) | Web service and apps | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); server-side offline download, regional leader candidate | 4 |
| ADJ-125 | QNAP Download Station | NAS application (QTS) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-126 | ASUSTOR Download Center | NAS application (ADM 4.0+) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| ADJ-127 | KnightLoader (server) | Self-hosted server | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| ADJ-128 | rdt-client | Self-hosted | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); exposes debrid as a qBittorrent-style API | 5 |
| AND-096 | Unchained (Real-Debrid Android client) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); debrid client on Android | 1 |
| ADJ-134 | mirror-leech-telegram-bot | Self-hosted Telegram bot | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); chat-bot driven remote download to cloud | 2 |

Regional rows: Russian 1, Polish 3, Czech 1, Brazilian 1, Vietnamese 2, Chinese 11. Legal or terms flags: 0 rows. Historical/abandoned flags: 1 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = CLOUD).

## Known gaps and unknowns

- Debrid service rows rest on community lists; service terms and APIs not read (Team P / UA-8 work).
- TerraMaster, UGREEN, Unraid and TrueNAS download apps not found this session.
- Many defunct debrid services seen in awesome-debrid were not registered (listed as defunct by the source).
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

A new remote/offline download class (for example a new NAS vendor app or cloud API with server-side fetch). Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
