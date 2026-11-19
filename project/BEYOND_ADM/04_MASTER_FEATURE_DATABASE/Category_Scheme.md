# Feature Category Scheme — Wave 1

| Header | Value |
|---|---|
| Phase | 3 — Research Consolidation |
| Owner role | CB-2 |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `Registry_Source_baseline_master.csv`; `IMPORT_PRE_PHASE1/PROJECT_CONTROL/category_domain_map.csv`; Research_Standards §4 domain codes |
| Limits | Categories are those the research teams used; mapping to §4 domains was set by rules (import), not by reading every row |

**ملخص عربي.** مخطط الفئات: 22 فئة عمل (A1…C9) وأربع فئات جديدة أضافها تتبّع المتطلبات (26 في المجموع)، تُربط كل منها بأحد رموز المجالات الثمانية عشر في المعيار §4، وتُستخدم في معرّف الميزة F-<DOMAIN>-####. يبيّن الجدول عدد الصفوف لكل فئة ومستوى وفئة دليل.

## 1. Two levels

1. **Domain** (Research_Standards §4): the three letters inside the permanent feature ID. 18 codes; SEC is essential safety only (§24).
2. **Working category** (`functional_category`): the research teams' 22 categories in three groups — A engine and transfer, B acquisition and automation, C interface and platform — plus four NEW categories from the requirements trace (26 in all). Subcategories are free text and are not controlled.

Rule for a new row: take the category of the nearest existing row; the domain follows `category_domain_map.csv` (subcategory rules first, then the category default). A row is never moved between domains after its ID is issued; a wrong domain is recorded in `phase3_note` (3 such rows: A-0498, C-0256, C-0267 per IMPORT_NOTE §3).

## 2. Category → domain, with counts (master rows)

| Category | Domain(s) | Rows | T0 | T1 | T2 | T3 | T4 | A–D | E | F |
|---|---|---|---|---|---|---|---|---|---|---|
| A1 Download engine | ENG | 171 | 32 | 93 | 41 | 2 | 3 | 147 | 6 | 18 |
| A2 Protocols and sources | PRO | 87 | 4 | 28 | 11 | 43 | 1 | 69 | 14 | 4 |
| A3 Network | NET | 105 | 12 | 64 | 18 | 6 | 5 | 86 | 5 | 14 |
| A4 Torrent/P2P | PRO | 190 | 46 | 94 | 49 | 1 | 0 | 155 | 5 | 30 |
| A5 Cloud, hosters, debrid, remote control and sync | CLD, NET, SYN | 112 | 1 | 33 | 41 | 36 | 1 | 89 | 14 | 9 |
| A6 Queues and concurrency | ENG | 56 | 9 | 23 | 20 | 1 | 3 | 48 | 2 | 6 |
| B1 Link capture and adding downloads | BRW | 201 | 29 | 110 | 55 | 5 | 2 | 148 | 8 | 45 |
| B2 Built-in browser | BRW | 423 | 47 | 375 | 0 | 1 | 0 | 92 | 1 | 330 |
| B3 Media and stream download | MED | 211 | 3 | 130 | 20 | 58 | 0 | 152 | 3 | 56 |
| B4 Site and content capture | BRW, DOC, MED | 92 | 0 | 26 | 43 | 23 | 0 | 63 | 10 | 19 |
| B5 Post-download processing | AOS, ARC, FIL, MED, MSC | 100 | 8 | 58 | 25 | 8 | 1 | 74 | 4 | 22 |
| B6 Scheduling and automation | AUT, PLG | 99 | 16 | 34 | 46 | 3 | 0 | 76 | 6 | 17 |
| B7 Hoster/account and captcha features | CLD, NET | 27 | 0 | 7 | 19 | 1 | 0 | 14 | 4 | 9 |
| C1 Main interface and download list | UIX | 234 | 96 | 112 | 26 | 0 | 0 | 168 | 1 | 65 |
| C2 Notifications, widgets, tiles, overlays and dialogs | UIX | 95 | 35 | 49 | 11 | 0 | 0 | 67 | 4 | 24 |
| C3 Appearance and personalisation | UIX | 94 | 18 | 67 | 5 | 4 | 0 | 41 | 2 | 51 |
| C4 File management and storage | FIL | 98 | 21 | 64 | 11 | 2 | 0 | 72 | 0 | 26 |
| C5 Settings and profiles | CFG | 83 | 22 | 56 | 4 | 1 | 0 | 53 | 0 | 30 |
| C6 Security and privacy | MSC, SEC/CFG | 70 | 7 | 50 | 11 | 2 | 0 | 30 | 1 | 39 |
| C7 Statistics, logs and diagnostics | MSC, UIX | 124 | 32 | 81 | 8 | 2 | 1 | 60 | 1 | 63 |
| C8 Platform integration and accessibility | AOS | 72 | 13 | 40 | 5 | 2 | 12 | 52 | 0 | 20 |
| C9 Monetisation and distribution | MSC | 47 | 16 | 23 | 7 | 1 | 0 | 28 | 7 | 12 |
| NEW: Content detection and file identification | FIL | 22 | 0 | 0 | 1 | 0 | 21 | 12 | 7 | 3 |
| NEW: Enterprise and managed-device transfer | ENG, MSC, PRO | 6 | 0 | 0 | 0 | 0 | 6 | 4 | 0 | 2 |
| NEW: Research, education and open-data sources | CLD | 17 | 0 | 1 | 0 | 10 | 6 | 11 | 2 | 4 |
| NEW: Transfer modes and resumable upload | ENG | 9 | 0 | 0 | 1 | 5 | 3 | 9 | 0 | 0 |

## 3. Domains (all registry rows)

| Domain | Meaning | Rows |
|---|---|---|
| ENG | engine | 238 |
| PRO | protocols | 277 |
| BRW | browser integration | 703 |
| MED | media | 263 |
| FIL | file management | 154 |
| DOC | documents | 4 |
| ARC | archives | 16 |
| NET | network tools | 111 |
| AUT | automation | 85 |
| CLD | cloud and remote | 140 |
| AIX | AI | 0 |
| SEC | essential safety only (§24) | 44 |
| CFG | configuration | 105 |
| SYN | sync | 10 |
| PLG | plugins | 14 |
| UIX | interface | 548 |
| AOS | Android platform | 74 |
| MSC | other | 59 |

AIX has no row: AI belongs to a later wave (D-075). C6 rows split between SEC (essential safety) and CFG by rule; the dedicated security workstream is DEFERRED (§25).

## 4. Desktop-only and Android-only (§21 condition 7)

Tier T2 marks desktop-only today (478 rows); `Feature_Matrix.csv` adds `desktop_only` and `android_only` flags per row (android_only = every application named is an AND- product: 1,619 rows).

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Created: category scheme for the Wave 1 consolidated database | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Counts re-computed with the 99 accepted rows (all placed in existing categories) | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |
