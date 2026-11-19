# Screen–feature coverage audit, pass 3 (final; feature-id tags vs prioritised features)

| Field | Value |
|---|---|
| Date | 2026-11-18 |
| Inputs (read only) | 132 artboards `/home/claude/design/project/*.dc.html` and `canvas.json`; `Screen_Feature_Coverage_Pass2.csv` / `.md`; `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (2,962 rows, 2,683 with priority P0–P4); `07_FEASIBILITY/Circumvention_Exclusions.md` §3 class (a) |
| Output | `Screen_Feature_Coverage_Pass3.csv` (one row per prioritised feature, 2,683 rows; checked with Python `csv`) and this file |
| Auditor | Third auditor, did not draw the screens |
| Status | DRAFT — coverage audit of mock-ups, not a usability review |


> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## Rules used

- **Tag extraction:** every text node in `<x-dc>` whose content is only feature ids plus a release label (regex `(?<![A-Za-z0-9-])[A-Z]{1,4}-\d{3,4}(?!\d)`, so `N-089`, `S-0012`, `ODM-0054`, `TTL-0049` are all caught; `SHA-256`, `MD5`, decision ids such as `D-089` and `DT-002` inside prose are excluded). **2,460 tag occurrences, 2,390 distinct ids, all of them rows of `Feature_Prioritization.csv`**; 17 are non-prioritised aliases / umbrella headers (no effect on totals). The element text is the nearest enclosing label (with `aria-label` / option / row context read in the raw HTML when the label was thin).
- **USER-FACING / BACKGROUND:** pass-2 `ui_class` kept, except two rows re-classified in the BACKGROUND re-check (section 6).
- **COVERED:** a tag for the id sits on an element whose Arabic text shows the feature (control, setting row, status, menu item, legend entry naming a drawn control, or a catalogue row with an Arabic description). `coverage_style` says which: DRAWN (screen body), LEGEND (the «مرسوم أعلاه» legend of the 42 original boards, which names a drawn but untagged control), CATALOGUE («خيارات أخرى في هذه الشاشة», «كل عناصر هذه الشاشة», «عناصر أخرى في هذه الشاشة»), APPENDIX («يُضاف إلى هذه الشاشة»).
- **COVERED-UNAVAILABLE:** Android does not allow the feature and the screen labels it so (e.g. «غير ممكن على Android — غير متاح»).
- **PARTLY:** `W` tag on a wrong element; `U` shown as unavailable without an Android reason, or for a non-Android reason; `P` English-only feature-name placeholder (no Arabic label, no control); `D` target screen exists but the feature is not drawn or tagged.
- **MISSING:** no tag and no artboard where the feature belongs.
- Pass 1 and pass 2 figures are copied from `Screen_Feature_Coverage_Pass2.md` (its "before → after" columns). Covered % = (COVERED + COVERED-UNAVAILABLE) / user-facing.

## 1. Totals by release — pass 1 → pass 2 → pass 3

| Release | Rows | User-facing | Covered | Covered-unavailable (p3) | Partly | Missing | Covered % (p3) | of which catalogue-style (p3) |
|---|---|---|---|---|---|---|---|---|
| **R1a** | 346 → 343 → 343 | 307 → 305 → 305 | 117 → 252 → 300 | 0 | 53 → 53 → 5 | 137 → 0 → 0 | 98% | 38 |
| **R1b** | 100 → 100 → 100 | 95 → 95 → 95 | 22 → 76 → 92 | 0 | 17 → 19 → 3 | 56 → 0 → 0 | 97% | 14 |
| R2 | 654 → 668 → 668 | 553 → 564 → 566 | 74 → 510 → 560 | 0 | 122 → 54 → 6 | 357 → 0 → 0 | 99% | 114 |
| R3 | 481 → 533 → 533 | 396 → 433 → 433 | 33 → 377 → 431 | 0 | 125 → 56 → 2 | 238 → 0 → 0 | 100% | 219 |
| R4 | 162 → 173 → 173 | 148 → 156 → 156 | 14 → 134 → 156 | 0 | 60 → 22 → 0 | 74 → 0 → 0 | 100% | 123 |
| R5 | 25 → 25 → 25 | 24 → 24 → 24 | 12 → 16 → 21 | 0 | 5 → 8 → 3 | 7 → 0 → 0 | 88% | 2 |
| R5+ | 63 → 63 → 63 | 55 → 55 → 55 | 8 → 33 → 48 | 0 | 18 → 22 → 7 | 29 → 0 → 0 | 87% | 18 |
| HELD(prop. R1) | 1 → 1 → 1 | 0 → 0 → 0 | 0 → 0 → 0 | 0 | 0 → 0 → 0 | 0 → 0 → 0 | — | 0 |
| HELD(prop. R2) | 669 → 655 → 655 | 657 → 643 → 643 | 36 → 624 → 639 | 0 | 96 → 19 → 4 | 525 → 0 → 0 | 99% | 83 |
| HELD(prop. R3) | 7 → 7 → 7 | 7 → 7 → 7 | 0 → 5 → 5 | 2 | 4 → 2 → 0 | 3 → 0 → 0 | 100% | 4 |
| HELD(prop. R4) | 3 → 3 → 3 | 3 → 3 → 3 | 0 → 3 → 3 | 0 | 1 → 0 → 0 | 2 → 0 → 0 | 100% | 3 |
| LEGAL(prop. R2) | 2 → 2 → 2 | 1 → 1 → 1 | 0 → 1 → 1 | 0 | 1 → 0 → 0 | 0 → 0 → 0 | 100% | 0 |
| LEGAL(prop. R3) | 1 → 2 → 2 | 0 → 1 → 1 | 0 → 0 → 1 | 0 | 0 → 1 → 0 | 0 → 0 → 0 | 100% | 1 |
| LEGAL(prop. R4) | 12 → 12 → 12 | 10 → 10 → 10 | 0 → 8 → 10 | 0 | 10 → 2 → 0 | 0 → 0 → 0 | 100% | 9 |
| UNSCHEDULED(P4) | 83 → 96 → 96 | 56 → 70 → 70 | 0 → 49 → 65 | 3 | 19 → 21 → 2 | 37 → 0 → 0 | 97% | 47 |
| R1 (a+b) | 446 → 443 → 443 | 402 → 400 → 400 | 139 → 328 → 392 | 0 | 70 → 72 → 8 | 193 → 0 → 0 | 98% | 52 |
| Scheduled R1a–R5+ | 1831 → 1905 → 1905 | 1578 → 1632 → 1634 | 280 → 1398 → 1608 | 0 | 400 → 234 → 26 | 898 → 0 → 0 | 98% | 528 |
| **All prioritised rows** | 2609 → 2683 → 2683 | 2312 → 2367 → 2369 | 316 → 2088 → 2332 | 5 | 531 → 279 → 32 | 1465 → 0 → 0 | 99% | 675 |

Pass-2 covered % for comparison: R1a 83%, R1b 80%, all 88%. Pass 1: R1a 38%, R1b 23%, all 14%.

## 2. Totals by release and priority — pass 1 → pass 2 → pass 3 (user-facing / covered / partly / missing)

| Release | Priority | User-facing | Covered (p3 incl. covered-unavailable) | Partly | Missing |
|---|---|---|---|---|---|
| R1a | P0 | 303 → 301 → 301 | 113 → 250 → 296 | 53 → 51 → 5 | 137 → 0 → 0 |
| R1a | P1 | 1 → 1 → 1 | 1 → 1 → 1 | 0 → 0 → 0 | 0 → 0 → 0 |
| R1a | P3 | 3 → 3 → 3 | 3 → 1 → 3 | 0 → 2 → 0 | 0 → 0 → 0 |
| R1b | P0 | 95 → 95 → 95 | 22 → 76 → 92 | 17 → 19 → 3 | 56 → 0 → 0 |
| R2 | P1 | 549 → 560 → 562 | 71 → 509 → 557 | 122 → 51 → 5 | 356 → 0 → 0 |
| R2 | P3 | 4 → 4 → 4 | 3 → 1 → 3 | 0 → 3 → 1 | 1 → 0 → 0 |
| R3 | P1 | 47 → 45 → 45 | 5 → 40 → 45 | 14 → 5 → 0 | 28 → 0 → 0 |
| R3 | P2 | 349 → 388 → 388 | 28 → 337 → 386 | 111 → 51 → 2 | 210 → 0 → 0 |
| R3 | P3 | 0 → 0 → 0 | 0 → 0 → 0 | 0 → 0 → 0 | 0 → 0 → 0 |
| R4 | P0 | 1 → 1 → 1 | 1 → 1 → 1 | 0 → 0 → 0 | 0 → 0 → 0 |
| R4 | P1 | 60 → 58 → 58 | 8 → 49 → 58 | 25 → 9 → 0 | 27 → 0 → 0 |
| R4 | P2 | 87 → 97 → 97 | 5 → 84 → 97 | 35 → 13 → 0 | 47 → 0 → 0 |
| R5 | P3 | 24 → 24 → 24 | 12 → 16 → 21 | 5 → 8 → 3 | 7 → 0 → 0 |
| R5+ | P3 | 55 → 55 → 55 | 8 → 33 → 48 | 18 → 22 → 7 | 29 → 0 → 0 |
| HELD(prop. R1) | P0 | 0 → 0 → 0 | 0 → 0 → 0 | 0 → 0 → 0 | 0 → 0 → 0 |
| HELD(prop. R2) | P1 | 657 → 643 → 643 | 36 → 624 → 639 | 96 → 19 → 4 | 525 → 0 → 0 |
| HELD(prop. R3) | P1 | 4 → 4 → 4 | 0 → 4 → 4 | 4 → 0 → 0 | 0 → 0 → 0 |
| HELD(prop. R3) | P2 | 3 → 3 → 3 | 0 → 1 → 3 | 0 → 2 → 0 | 3 → 0 → 0 |
| HELD(prop. R4) | P1 | 3 → 3 → 3 | 0 → 3 → 3 | 1 → 0 → 0 | 2 → 0 → 0 |
| LEGAL(prop. R2) | P1 | 1 → 1 → 1 | 0 → 1 → 1 | 1 → 0 → 0 | 0 → 0 → 0 |
| LEGAL(prop. R3) | P2 | 0 → 1 → 1 | 0 → 0 → 1 | 0 → 1 → 0 | 0 → 0 → 0 |
| LEGAL(prop. R4) | P2 | 10 → 10 → 10 | 0 → 8 → 10 | 10 → 2 → 0 | 0 → 0 → 0 |
| UNSCHEDULED(P4) | P4 | 56 → 70 → 70 | 0 → 49 → 68 | 19 → 21 → 2 | 37 → 0 → 0 |

| Priority (all releases) | User-facing | Covered (p3 incl. covered-unavailable) | Partly | Missing |
|---|---|---|---|---|
| P0 | 399 → 397 → 397 | 136 → 327 → 389 | 70 → 70 → 8 | 193 → 0 → 0 |
| P1 | 1322 → 1315 → 1317 | 121 → 1231 → 1308 | 263 → 84 → 9 | 938 → 0 → 0 |
| P2 | 449 → 499 → 499 | 33 → 430 → 497 | 156 → 69 → 2 | 260 → 0 → 0 |
| P3 | 86 → 86 → 86 | 26 → 51 → 75 | 23 → 35 → 11 | 37 → 0 → 0 |
| P4 | 56 → 70 → 70 | 0 → 49 → 68 | 19 → 21 → 2 | 37 → 0 → 0 |

Of 2332 COVERED rows: 1548 DRAWN, 109 LEGEND only, 571 CATALOGUE only, 104 APPENDIX only. All 2,367 pass-2 user-facing ids now carry at least one tag (pass 2: 279 PARTLY, 148 of them drawn but untagged); what remains are wrong placements, placeholders and unavailable states.

## 3. Sample check of tag meaning and error rate

- **Sample:** 263 tagged user-facing prioritised ids, stratified random (seed 2026111803). First one id per (release, artboard) for every artboard that carries an R1a or R1b tag — **57 R1a artboards and 23 R1b artboards, all represented** — then a proportional draw over release × artboard group (Settings, Browser, Core list, Add flow, Torrent, Media, Remote/cloud, Site capture, Other; 68 strata, at least one per stratum). By release: R1a 73, R1b 27, R2 43, R3 34, R4 12, R5 7, R5+ 7, HELD 49, LEGAL 3, UNSCHEDULED 8.
- Each id was judged by reading every occurrence's element against `feature_en`, opening the raw HTML when the label was thin or the tag sat in a cluster.
- **Errors: 7 / 263 = 2.7 % (Wilson 95 % interval 1.3 % – 5.4 %).** Wrong element (5): C-0052, C-0234, C-0010, ADM-0140, A-0319. English-only placeholder (2): N-055, N-047. R1 sub-sample: 4 / 100 (C-0052, C-0234, C-0010, ADM-0140).
- **Targeted whole-population scans after the sample:** all 204 tag clusters (2+ ids on one label; 494 ids) read against `feature_en` and raw HTML; every tag whose element or row says unavailable / not possible / not supported / pending; every English-only element. These found 11 further wrong placements and 9 further placeholders (section 5); all are applied in the CSV.

Sample ids (judged correct unless listed above): C-0133, C-0097, B-0117, C-0262, B-0587, B-0029, C-0205, N-085, B-0087, A-0143, C-0432, A-0142, C-0033, C-0271, C-0359, B-0118, C-0208, C-0237, C-0052, C-0468, C-0435, C-0070, ADM-0016, C-0151, C-0234, C-0372, ADM-0132, A-0543, C-0068, B-0591, C-0297, C-0085, C-0345, C-0333, C-0358, A-0129, A-0514, C-0121, C-0128, A-0223, A-0237, C-0193, C-0164, C-0370, B-0541, C-0307, C-0220, C-0244, C-0256, C-0336, C-0242, ADM-0153, C-0388, C-0199, B-0191, B-0223, B-0186, ADM-0398, B-0208, B-0257, B-0178, ADM-0097, C-0175, A-0389, A-0363, ADM-0371, B-0211, B-0269, A-0374, A-0334, A-0391, ADM-0134, ADM-0166, A-0344, ODM-0893, ODM-0911, ODM-1160, ODM-0625, ODM-0418, ODM-0764, ODM-0537, ODM-0663, ODM-0676, ODM-0559, ODM-0650, ODM-1093, ODM-1054, ODM-0745, ODM-0622, ODM-0408, ODM-1066, ODM-0682, ODM-1143, ODM-0377, ODM-0660, ODM-0952, ODM-0802, ODM-0938, ODM-0455, ODM-1122, ODM-1102, ODM-0365, ODM-0522, ODM-0690, ODM-0516, ODM-0166, ODM-0469, ODM-0066, ODM-0281, ODM-0039, ODM-0386, ODM-0228, ODM-0156, ODM-0589, ODM-0238, ODM-0320, ODM-0064, ODM-1173, ODM-0140, ODM-0009, ODM-1255, ODM-0604, ODM-0987, A-0449, S-0012, A-0430, C-0210, A-0272, B-0497, A-0246, ADM-0152, C-0122, C-0054, C-0010, B-0623, B-0596, C-0270, C-0171, C-0357, ADM-0347, C-0126, C-0436, A-0085, A-0228, C-0338, B-0195, B-0190, C-0176, ADM-0226, A-0388, A-0326, ADM-0140, B-0084, B-0091, C-0288, B-0561, B-0132, B-0480, B-0179, FDM-0121, B-0192, TTL-0049, C-0141, C-0140, TDM-0151, FDM-0241, A-0092, B-0581, B-0373, C-0241, C-0087, C-0310, B-0236, B-0234, R-0050, C-0154, TDM-0044, A-0241, A-0238, C-0329, C-0254, A-0339, FDM-0183, B-0410, TDM-0092, C-0152, B-0549, FDM-0247, C-0066, C-0380, TDM-0045, A-0068, C-0351, A-0288, C-0093, B-0146, B-0140, R-0022, B-0293, C-0116, A-0542, A-0121, B-0499, X-0013, A-0139, R-0115, B-0060, B-0126, A-0474, A-0219, A-0469, A-0218, A-0211, B-0367, B-0038, C-0169, B-0342, C-0217, A-0181, C-0079, B-0418, B-0656, R-0029, A-0325, B-0487, A-0217, B-0677, B-0486, A-0319, B-0286, B-0331, B-0353, B-0349, B-0371, B-0670, S-0024, A-0193, A-0418, B-0281, R-0080, B-0321, N-019, N-001, N-027, N-015, N-028, N-030, N-038, N-089, N-042, N-104, N-080, N-055, N-102, N-047, A-0108, B-0475, A-0187, B-0394, S-0093, A-0172, S-0016, B-0494.

## 4. Ids still not covered (COVERED-UNAVAILABLE listed separately)

| Id | Release | Priority | Status | Flag | Screen | Feature | What is wrong / fix |
|---|---|---|---|---|---|---|---|
| A-0035 | R1a | P0 | PARTLY | W | AddSheet | Fetch size and name before start | Tag on the «الرابط» label; the size/name probe is shown on the «قبل أن يبدأ — الحجم تحقّق منه الخادم» card |
| B-0096 | R1a | P0 | PARTLY | W | AddSheet | Rename before download / keep original name | Tag on the «الرابط» label; the «الاسم» field below (tagged ODM-0857) is where rename-before-download is shown |
| C-0052 | R1a | P0 | PARTLY | W | ListExpert | Invert selection / select inside | Tag on legend «تحديد نطاق» (select range); no invert-selection / select-inside control drawn |
| C-0010 | R1a | P0 | PARTLY | W | Main | Unified list for HTTP and torrent items | Tag on the «المكتملة» tab label; nothing on it shows HTTP and torrent items in one list |
| C-0234 | R1a | P0 | PARTLY | W | Onboarding | First-launch language detection | Tag on «كيف تريد الواجهة؟» (interface mode); the language choice «اللغة: العربية / English» above it is untagged |
| A-0322 | R1b | P0 | PARTLY | W | TorrentDetails | Manual announce | Tag on the «فحص القطع» (recheck) button; the adjacent «إعلان الآن» (announce) button is untagged |
| ADM-0140 | R1b | P0 | PARTLY | W | TorrentDetails | Properties window: Upload | Tag on the «القطع» (pieces) tab; no upload figure on that element |
| ADM-0169 | R1b | P0 | PARTLY | W | TorrentDetails | Properties window: trackers | Tag on the «القطع» (pieces) tab; belongs on the «المتتبعات» (trackers) tab |
| N-002 | R2 | P3 | PARTLY | P | ExpiredLink | Re-capture recipe for expired links | English-only feature-name row (no Arabic label, no control) |
| C-0423 | R2 | P1 | PARTLY | W | Help | Friendly error messages with fixes | Tag on the Help legend «المساعدة + بحث + الأكثر قراءة»; friendly error messages with fixes are on ErrorExplainer (untagged there) |
| A-0053 | R2 | P1 | PARTLY | D | SettingsExpert | Allow overwrite / remove control file | Allow overwrite / remove control file is a user setting (expert); not drawn / BACKGROUND→USER-FACING (pass 3 re-check) |
| A-0100 | R2 | P1 | PARTLY | D | SettingsExpert | Want-Digest header control | Want-Digest header control is a user setting (expert); not drawn / BACKGROUND→USER-FACING (pass 3 re-check) |
| C-0387 | R2 | P1 | PARTLY | U | SettingsPrivacy | Usage-analytics toggle | Shown as «غير متاح» (build has no trackers); a product decision, not an Android limit; the toggle itself is not drawn |
| A-0314 | R2 | P1 | PARTLY | W | TorrentDetails | Multi-tracker tiers and UDP trackers | Tag on the «المتتبعات» tab label only; tracker tiers / UDP trackers not drawn |
| A-0319 | R3 | P2 | PARTLY | W | TorrentDetails | Tracker health checks / probing | Tag on the «المتتبعات» tab label only; tracker health / probing not drawn |
| A-0393 | R3 | P2 | PARTLY | W | TorrentDetails | Deep swarm diagnostics | Tag on the «النظراء» tab label only; swarm diagnostics not drawn |
| N-073 | R5 | P3 | PARTLY | P | DeviceTransfer | One-step hand-off of an unfinished download | English-only feature-name row (no Arabic label, no control) |
| N-033 | R5 | P3 | PARTLY | P | LinkInbox | Link inbox with zero-cost triage | English-only feature-name row (no Arabic label, no control) |
| N-025 | R5 | P3 | PARTLY | P | RemoteArchive | Remote archive file picker on the phone | English-only feature-name row (no Arabic label, no control) |
| N-049 | R5+ | P3 | PARTLY | P | KnowledgePacks | Offline knowledge packs catalogue, Arabic-first | English-only feature-name row (no Arabic label, no control) |
| N-068 | R5+ | P3 | PARTLY | P | RemoteControl | Household web page with no install | English-only feature-name row (no Arabic label, no control) |
| N-055 | R5+ | P3 | PARTLY | P | RemoteFolder | Open directory and remote folder browser | English-only feature-name row (no Arabic label, no control) |
| N-047 | R5+ | P3 | PARTLY | P | RepositoryBrowser | Model and dataset repository mode | English-only feature-name row (no Arabic label, no control) |
| N-035 | R5+ | P3 | PARTLY | P | RulesEditor | Natural-language rules in Arabic and English | English-only feature-name row (no Arabic label, no control) |
| N-098 | R5+ | P3 | PARTLY | P | RulesEditor | Rule simulator with history replay | English-only feature-name row (no Arabic label, no control) |
| N-078 | R5+ | P3 | PARTLY | P | StorageManager | Cost-aware cleanup with a recycle bin | English-only feature-name row (no Arabic label, no control) |
| ODM-0848 | HELD(prop. R2) | P1 | PARTLY | W | AddSheet | Download link | «Download link» tagged on the «الحجم تحقّق منه الخادم» size label instead of the link field |
| ODM-0909 | HELD(prop. R2) | P1 | PARTLY | W | BatchAdd | Discard duplicate links | «Discard duplicate links» tagged on the «غير صالح» (invalid) marker; the «١ مكرر» count is untagged |
| ODM-0917 | HELD(prop. R2) | P1 | PARTLY | W | BatchAdd | Hide duplicate | «Hide duplicate» tagged on the «غير صالح» (invalid) marker; no hide-duplicates control drawn |
| ODM-1084 | HELD(prop. R2) | P1 | PARTLY | W | Vault | Vault excluded from Android backup | Tag on the export legend; nothing states the vault is excluded from Android backup |
| B-0608 | UNSCHEDULED(P4) | P4 | PARTLY | U | Scheduler | Scheduled actions: accounts, reconnect, captcha service, restart | Shown as «غير متاح» (reconnect to bypass site limits forbidden; own network only); the allowed actions (accounts, user-solving captcha mode, restart, own-network reconnect) are not drawn as working |
| B-0615 | UNSCHEDULED(P4) | P4 | PARTLY | U | Scheduler | Scheduled launch of programs or shutdown | Shown only as «غير مجدول — غير متاح» with no reason; add the Android limit (apps cannot launch programs or shut the device down) to make it COVERED-UNAVAILABLE |

**COVERED-UNAVAILABLE (5, clearly labelled on screen):** ODM-0186 (HELD(prop. R3), SettingsBrowser: «غير مدعوم في Android — غير متاح»); ODM-0054 (HELD(prop. R3), SettingsAutomation: «Android الحديث لا يسمح للتطبيقات بذلك — غير متاح»); B-0646 (UNSCHEDULED(P4), SettingsAutomation: «غير ممكن على Android — غير متاح»); B-0647 (UNSCHEDULED(P4), SettingsAutomation: «غير ممكن على Android — غير متاح»); B-0650 (UNSCHEDULED(P4), SettingsAutomation: «غير ممكن على Android — غير متاح»).

## 5. Wrong-element ids

| Id | Release | Artboard | Problem |
|---|---|---|---|
| A-0035 | R1a | AddSheet | Tag on the «الرابط» label; the size/name probe is shown on the «قبل أن يبدأ — الحجم تحقّق منه الخادم» card |
| A-0322 | R1b | TorrentDetails | Tag on the «فحص القطع» (recheck) button; the adjacent «إعلان الآن» (announce) button is untagged |
| ADM-0140 | R1b | TorrentDetails | Tag on the «القطع» (pieces) tab; no upload figure on that element |
| ADM-0169 | R1b | TorrentDetails | Tag on the «القطع» (pieces) tab; belongs on the «المتتبعات» (trackers) tab |
| A-0314 | R2 | TorrentDetails | Tag on the «المتتبعات» tab label only; tracker tiers / UDP trackers not drawn |
| A-0319 | R3 | TorrentDetails | Tag on the «المتتبعات» tab label only; tracker health / probing not drawn |
| A-0393 | R3 | TorrentDetails | Tag on the «النظراء» tab label only; swarm diagnostics not drawn |
| B-0096 | R1a | AddSheet | Tag on the «الرابط» label; the «الاسم» field below (tagged ODM-0857) is where rename-before-download is shown |
| ODM-0848 | HELD(prop. R2) | AddSheet | «Download link» tagged on the «الحجم تحقّق منه الخادم» size label instead of the link field |
| ODM-0909 | HELD(prop. R2) | BatchAdd | «Discard duplicate links» tagged on the «غير صالح» (invalid) marker; the «١ مكرر» count is untagged |
| ODM-0917 | HELD(prop. R2) | BatchAdd | «Hide duplicate» tagged on the «غير صالح» (invalid) marker; no hide-duplicates control drawn |
| C-0010 | R1a | Main | Tag on the «المكتملة» tab label; nothing on it shows HTTP and torrent items in one list |
| C-0052 | R1a | ListExpert | Tag on legend «تحديد نطاق» (select range); no invert-selection / select-inside control drawn |
| C-0234 | R1a | Onboarding | Tag on «كيف تريد الواجهة؟» (interface mode); the language choice «اللغة: العربية / English» above it is untagged |
| ODM-1084 | HELD(prop. R2) | Vault | Tag on the export legend; nothing states the vault is excluded from Android backup |
| C-0423 | R2 | Help | Tag on the Help legend «المساعدة + بحث + الأكثر قراءة»; friendly error messages with fixes are on ErrorExplainer (untagged there) |

Tags on non-prioritised ids (no effect on totals): A-0405, A-0434, A-0436, B-0675 (umbrella headers); ODM-0350, ODM-0460, ODM-0502, ODM-0525, ODM-1056, ODM-1059, ODM-1089, ODM-1092, ODM-1139, ODM-1141, ODM-1142, ODM-1171, ODM-1261 (aliases). Pass-2 wrong-element ids B-0154, ODM-0310, ODM-0735 and unavailable-only B-0233 now have their own correct rows (COVERED).

## 6. BACKGROUND verdicts re-checked

Random sample of 40 of the 316 pass-2 BACKGROUND rows (seed 4040): A-0111, C-0236, R-0108, R-0113, C-0371, ODM-1319, FDM-0234, A-0024, A-0105, C-0455, A-0204, A-0188, C-0302, R-0092, A-0179, C-0452, B-0021, A-0100, ODM-1366, B-0369, A-0221, A-0082, R-0100, C-0276, S-0088, A-0107, R-0099, ODM-1368, A-0053, R-0091, B-0388, N-023, B-0006, A-0185, S-0048, A-0267, A-0149, C-0031, A-0153, B-0357.
**2 / 40 (5 %) misclassified**, now USER-FACING / PARTLY (D) with SettingsExpert as target: A-0053 Allow overwrite / remove control file and A-0100 Want-Digest header control — both are user-set options in their source tools and neither is drawn. The other 38 stand (protocols, formats, engine behaviour, platform posture). The 6 BACKGROUND rows tagged as explanatory items (B-0196, B-0240, ODM-1096, ODM-1097, ODM-1365, B-0599) stay BACKGROUND.

## 7. Catalogue-style coverage per release

Rows COVERED only through a generic catalogue row (Arabic description, often the English feature name, tag and a generic action such as «تنفيذ», «قيمة ›», «اختيار ›» or a plain switch) in «خيارات أخرى في هذه الشاشة», «كل عناصر هذه الشاشة», «عناصر أخرى في هذه الشاشة» or the «يُضاف إلى هذه الشاشة» appendix. They name and place the feature but are not a finished control design.

| Release | Catalogue | Appendix | Total catalogue-style | Share of covered |
|---|---|---|---|---|
| R1a | 38 | 0 | 38 | 13% |
| R1b | 14 | 0 | 14 | 15% |
| R2 | 72 | 42 | 114 | 20% |
| R3 | 192 | 27 | 219 | 51% |
| R4 | 122 | 1 | 123 | 79% |
| R5 | 1 | 1 | 2 | 10% |
| R5+ | 14 | 4 | 18 | 38% |
| HELD(prop. R1) | 0 | 0 | 0 | 0% |
| HELD(prop. R2) | 61 | 22 | 83 | 13% |
| HELD(prop. R3) | 0 | 4 | 4 | 80% |
| HELD(prop. R4) | 3 | 0 | 3 | 100% |
| LEGAL(prop. R2) | 0 | 0 | 0 | 0% |
| LEGAL(prop. R3) | 1 | 0 | 1 | 100% |
| LEGAL(prop. R4) | 9 | 0 | 9 | 90% |
| UNSCHEDULED(P4) | 44 | 3 | 47 | 72% |
| R1 (a+b) | 52 | 0 | 52 | 13% |
| Scheduled R1a–R5+ | 453 | 75 | 528 | 33% |
| All prioritised rows | 571 | 104 | 675 | 29% |

**R1a catalogue-style ids (38):** A-0006 (SettingsExpert), A-0142 (ExpiredLink), A-0048 (Notifications), A-0514 (SettingsExpert), A-0543 (QueueManager), A-0544 (ListExpert), B-0067 (SettingsExpert), B-0118 (ImportExport), B-0120 (ImportExport), B-0496 (AddExpert), B-0498 (AddExpert), B-0596 (Scheduler), ADM-0014 (Main), ADM-0153 (TorrentDetails), C-0013 (Main), C-0028 (FilterSort), C-0036 (FilterSort), C-0050 (ListExpert), C-0054 (ListExpert), C-0058 (ListExpert), C-0060 (ListExpert), C-0070 (Main), C-0071 (Main), C-0105 (AddExpert), C-0125 (ListExpert), C-0130 (More), C-0174 (WidgetTiles), C-0199 (WidgetTiles), C-0200 (WidgetTiles), C-0242 (Tablet), C-0246 (Tablet), C-0278 (Notifications), C-0345 (Settings), ADM-0492 (Updates), C-0406 (Main), C-0435 (LogViewer), C-0467 (Main), N-084 (Main).

**R1b catalogue-style ids (14):** A-0344 (TorrentFiles), A-0391 (SiteProfiles), ADM-0134 (TorrentAdd), ADM-0144 (TorrentDetails), ADM-0150 (TorrentDetails), ADM-0160 (TorrentDetails), ADM-0164 (TorrentAdd), ADM-0165 (TorrentDetails), ADM-0166 (TorrentDetails), B-0169 (Browser), B-0170 (Browser), B-0197 (Browser), B-0198 (Browser), ADM-0097 (MediaChoice).

## 8. Artboard validity (all 132)

Checks on every `*.dc.html`: exactly one `<x-dc>` and one `</x-dc>`; exactly one `<script type="text/x-dc" data-dc-script …>` after `</x-dc>` with a `Component extends DCLogic` class; `data-props` parses with `json.loads` after decoding `&amp;` and `&#39;`; `$preview.height` equals the board `h` in `canvas.json`; every board in `canvas.json` exists on disk and vice versa.

**Invalid artboards: 0.** All 132 pass; the 17 pass-2 failures (extra closing brace in `data-props`) are fixed.

## 9. Circumvention check (Circumvention_Exclusions.md §3, class (a))

- None of the 21 class (a) ids (A-0252, B-0285, A-0266, A-0342, B-0278, B-0279, B-0287, A-0428, A-0431, A-0439, B-0709, A-0458, A-0455, B-0700, B-0428, B-0429, A-0451, A-0452, A-0454, B-0728, B-0730) nor RTF-0005 is tagged or named on any of the 132 artboards.
- Keyword scan of all visible text (X-Forwarded-For, TLS fingerprint, peer ID, PO token / EJS, watermark, debrid / unrestrict, DLC/CCF/RSDF, captcha / OCR, Cloudflare, CENC / CDM / Widevine / RTMPE / DRM, reconnect / new IP, geo, DPI / VPN): **no class (a) item is shown as a working feature.** DRM is shown as refused (Browser, MediaChoice, MediaPlayer, Plugins); captcha items on HosterPrompt are solve-by-hand / relay to own device only, with D-082 stated; Cloudflare on SettingsBrowser3 is «حل تحقق Cloudflare بنفسك — لا حلّ آلي»; Scheduler B-0608 says reconnect to bypass site limits is forbidden; class (c) debrid rows on Accounts2 and A-0449 on BatchAdd are shown pending counsel / legal review with switches off.
- Remaining gap (class (b), not (a)): Plugins B-0662 «مشغّلات: … قبل/بعد reconnect و captcha …» still does not show the D-085 boundary (own-network reconnect only, captcha trigger starts user-facing actions only).

## 10. Limits

- Meaning was judged by hand on the 263-id sample plus the targeted scans, not on every one of the 2,390 tagged ids; un-clustered DRAWN tags outside the sample were not each read.
- LEGEND coverage relies on the legend naming a control that is drawn above; 16 legend labels are paraphrases (e.g. «بحث في الإعدادات + groups») and were not matched word-for-word to the body.

## Correction log — Board ruling D-091 (2026-11-18)

| Change | Where |
|---|---|
| 6 new user-facing prioritised rows from D-091 (S-0101…S-0106) are not yet drawn; listed for the design team in `PROJECT_CONTROL/Screen_Rows_To_Draw.csv` with suggested artboards. ODM-0859 left the held set (now P2, R3; already tagged on TorrentAdd). S-0014 and S-0021 are background rows held for legal review | header note |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
