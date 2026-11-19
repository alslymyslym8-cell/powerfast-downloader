# Coverage Report — Torrent and P2P clients (Wave 1)

Phase: 1 (discovery), Wave 1 fast track (D-075) · Batch: 1A/1B (Wave 1 download domain) · Team: D (UA-3), run by the Wave 1 discovery agent · Owner role: PM-1 files; Verifier and 1X reviewer pending · Date: 2026-11-18 · Status: **DISCOVERY PAUSED, coverage as reported** (Board ruling D-080 item 1: two clean passes 1Y and 1Z by different methods; superseedr from 1X accepted) — DRAFT, fast track D-075, not yet reviewed

**ملخص بالعربية:** هذا تقرير التغطية لفئة "Torrent and P2P clients" ضمن الموجة الأولى. سُجّل 61 مرشحًا جديدًا (منها 16 في المستوى المبدئي 1 أو 2) إضافة إلى 28 عنصرًا مغطى سابقًا. أُجريت 7 جولات بحث بطرق مختلفة؛ شرط الجولتين المتتاليتين دون مرشح جديد من المستوى 1 أو 2 تحقق. البحث المستقل (1X) لم يُنفّذ بعد، لذلك تبقى الفئة مفتوحة. لا يُدّعى الشمول الكامل.

Inputs: web searches and fetches listed below (access date 2026-11-18); pre-Phase-1 import snapshot (IMPORT_PRE_PHASE1/PROJECT_CONTROL, read-only). Limits: no app was installed or tested; tiers are provisional; "candidates found" per pass was not tallied for already-known names; many store pages refuse automated reading.

A category is never described as fully researched. The strongest permitted statement is "discovery paused, coverage as reported".

## Passes

| Pass | Sources and method (must differ in kind from earlier passes) | Candidates found | New in this pass | New with provisional Tier 1 or 2 | Run by |
|---|---|---|---|---|---|
| 1 | Catalogues: Wikipedia Comparison of BitTorrent clients, IzzyOnDroid, F-Droid Download category | NOT TALLIED (known names were not counted) | 26 | 10 | Wave 1 discovery agent |
| 2 | Code hosting: GitHub search API (topics download-manager, downloader, aria2, torrent-client, bittorrent-client, yt-dlp, youtube-dl, m3u8, debrid, seedbox, video-downloader, browser-extension; keyword and star-threshold queries) | NOT TALLIED (known names were not counted) | 9 | 3 | Wave 1 discovery agent |
| 3 | Alternative-listing site: alternativeto.net qBittorrent alternatives | NOT TALLIED (known names were not counted) | 2 | 0 | Wave 1 discovery agent |
| 4 | Non-English and regional: Chinese (v2ex), Russian (securitylab, ghacks on Zona), Japanese (Impress, ScanNetSecurity on Winny/Share/Perfect Dark) | NOT TALLIED (known names were not counted) | 9 | 1 | Wave 1 discovery agent |
| 5 | Specialist lists and targeted lookups: privacysavvy Android torrent list, awesome-debrid self-hosted section, repository lookups (TorrServer, RetroShare, EiskaltDC++) | NOT TALLIED (known names were not counted) | 5 | 2 | Wave 1 discovery agent |
| 6 | Desktop package repository: Chocolatey community search "torrent" | NOT TALLIED (known names were not counted) | 10 | 0 | Wave 1 discovery agent |
| 7 | Container catalogue: linuxserver.io images on Docker Hub | NOT TALLIED (known names were not counted) | 0 | 0 | Wave 1 discovery agent |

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
| 3 | 45 | 0 |
| TBD | 0 | 28 |
| Total | 61 | 28 |

Stopping conditions (Research_Standards §9a): two successive passes with different methods added no Tier 1 or 2 candidate: **yes** (last two passes: pass 6 added 0, pass 7 added 0) · independent search added none: **no (not yet run)** · this report filed: **yes**.

## New candidates with provisional Tier 1 or 2

| ID | Name | Platform | Tier | Reason | Pass |
|---|---|---|---|---|---|
| DSK-159 | BitComet (desktop) | Windows, macOS | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); HTTP+BitTorrent hybrid, long-running | 1 |
| AND-074 | BitTorrent (Android) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); major brand | 1 |
| AND-075 | FrostWire (Android) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 1 |
| AND-085 | TorrServe (Android) | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); torrent streaming server | 1 |
| ADJ-077 | TorrServer | Server (cross-platform) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 5 |
| AND-087 | Mule on Android | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); eD2K network on Android | 1 |
| AND-088 | Transdroid / Transdrone | Android | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); remote control of many torrent clients | 1 |
| DSK-162 | KTorrent | Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 1 |
| DSK-163 | rTorrent | Linux/Unix (terminal, server) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 1 |
| DSK-164 | Tribler | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); built-in anonymity and P2P content discovery | 1 |
| DSK-165 | MLDonkey | Linux, Windows, web UI | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); multi-network P2P core | 1 |
| ADJ-078 | PeerBanHelper | Add-on for BT clients (cross-platform) | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); automatic blocking of leeching/abnormal peers | 4 |
| DSK-173 | RetroShare | Windows, macOS, Linux | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); friend-to-friend encrypted sharing | 5 |
| ADJ-079 | exatorrent | Self-hosted | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); stream files in browser from a cloud host | 2 |
| ADJ-080 | Cloud Torrent (jpillora) | Self-hosted | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2) | 2 |
| ADJ-082 | PikaTorrent | Windows, macOS, Linux, Android, iOS, web | 2 | Actively maintained, relevant, own features (Research_Standards §23 Tier 2); one client across desktop, mobile and web | 2 |

Regional rows: Chinese (developer, NOT VERIFIED) 1, Russian (developer site .ru) 1, Russian 4, Chinese community 2, Chinese 1, Japanese 3. Legal or terms flags: 6 rows. Historical/abandoned flags: 8 rows. Full rows: `Wave1_Discovery_Records.csv` (category_code = P2P).

## Known gaps and unknowns

- Historic P2P networks (Kazaa, Napster, Ares, BearShare, Soulseek history) only partly covered: no readable source for most.
- Android torrent apps from Chinese stores not searched.
- Most versions, release dates, pricing and developer names are UNKNOWN; GitHub "last push" dates are activity evidence, not release dates.
- Tier 1 was not given to any new candidate: no source in this batch showed category leadership or a capability no other candidate has. The Board may promote rows after the Verifier pass.

## Sources and places not searched, and why

- Google Play, Apple App Store, Cafe Bazaar, Aptoide, Firefox Add-ons: pages refuse automated reading (robots) or were not reachable; only search-result titles used where noted.
- F-Droid search API and Flathub API: blocked by the network proxy (HTTP 403); Flathub web search rendered no results.
- Single-repository GitHub API calls were refused for this session; repository facts come from GitHub search API results.

## What would reopen this category

A new protocol client (for example a new P2P network) or a torrent engine not registered. Any newly discovered significant competitor or technology reopens it (§9a).

## Correction log

- 2026-11-18, Phase 1 Verifier (correction round): status line updated to Board ruling D-080 (`00_GOVERNANCE/Decision_Log.md`); the "1X not run" row replaced by a pointer to batches 1X/1Y/1Z. Counts and tiers in the tables above are the batch 1A/1B values; current tiers are in `Wave1_Discovery_Records.csv` and `Phase1_Verifier_Recheck.csv`. Nothing here is sponsor-approved.
