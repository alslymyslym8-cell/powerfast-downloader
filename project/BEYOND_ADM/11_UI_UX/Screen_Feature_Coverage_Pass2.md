# Screen–feature coverage audit, pass 2 (feature-id tags vs prioritised features)

| Field | Value |
|---|---|
| Date | 2026-11-18 |
| Inputs | 132 artboards `/home/claude/design/project/*.dc.html` and `canvas.json`; pass 1 `Screen_Feature_Coverage.csv` (2,609 rows); `Feature_Prioritization.csv` read once (2,962 rows, 2,683 with priority P0–P4); `07_FEASIBILITY/Circumvention_Exclusions.md` §3 class (a) |
| Output | `Screen_Feature_Coverage_Pass2.csv` (pass-1 columns + `tag_found`; one row per prioritised feature, 2,683 rows) and this file |
| Method | Python/BeautifulSoup extraction of every feature-id tag (`A-/B-/C-/R-/S-/X-/ADM-/ODM-/TDM-/FDM-/FLD-/TTL-nnnn`, `N-nnn`) with the text of the element it sits on; per-row verdict from the rules below; meaning checked by hand on a stratified random sample and on targeted scans (tag clusters, unavailable/disabled states, English-only rows, circumvention keywords) |
| Status | DRAFT — second-pass audit of mock-ups by an auditor who did not draw them; not a usability review |


> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## Rules used

- **USER-FACING / BACKGROUND** as in pass 1 (pass-1 `ui_class` kept). The 95 prioritised rows not in pass 1 (all `S-` rows) were classified here: 69 USER-FACING, 26 BACKGROUND. Four rows were reclassified BACKGROUND → USER-FACING (section 6).
- **COVERED**: a tag for the id exists on an artboard and the element next to it shows that feature in Arabic (a control, a setting row, a status text, a menu item, or a catalogue row with an Arabic description).
- **PARTLY**: (a) the target artboard exists but no tag for the id (includes controls that are drawn but untagged); (b) the tag exists but is on a wrong element, on an element shown as unavailable / not possible, or on an English-only feature-name placeholder.
- **MISSING**: no artboard exists where the feature belongs. Every target screen named NEW in pass 1 now exists, so no row is MISSING in pass 2.
- Releases come from the current `release_phase` (same mapping as pass 1). "Before" figures are the pass-1 CSV as written; "after" figures are this pass. Tags on non-prioritised ids (aliases, umbrella headers) do not count.

## 1. Totals by release — before (pass 1) → after (pass 2)

| Release | Rows before → after | User-facing | Covered | Partly | Missing | Covered % of user-facing |
|---|---|---|---|---|---|---|
| **R1a** | 346 → 343 | 307 → 305 | 117 → 252 | 53 → 53 | 137 → 0 | 38% → 83% |
| **R1b** | 100 → 100 | 95 → 95 | 22 → 76 | 17 → 19 | 56 → 0 | 23% → 80% |
| R2 | 654 → 668 | 553 → 564 | 74 → 510 | 122 → 54 | 357 → 0 | 13% → 90% |
| R3 | 481 → 533 | 396 → 433 | 33 → 377 | 125 → 56 | 238 → 0 | 8% → 87% |
| R4 | 162 → 173 | 148 → 156 | 14 → 134 | 60 → 22 | 74 → 0 | 9% → 86% |
| R5 | 25 → 25 | 24 → 24 | 12 → 16 | 5 → 8 | 7 → 0 | 50% → 67% |
| R5+ | 63 → 63 | 55 → 55 | 8 → 33 | 18 → 22 | 29 → 0 | 15% → 60% |
| HELD(prop. R1) | 1 → 1 | 0 → 0 | 0 → 0 | 0 → 0 | 0 → 0 | — → — |
| HELD(prop. R2) | 669 → 655 | 657 → 643 | 36 → 624 | 96 → 19 | 525 → 0 | 5% → 97% |
| HELD(prop. R3) | 7 → 7 | 7 → 7 | 0 → 5 | 4 → 2 | 3 → 0 | 0% → 71% |
| HELD(prop. R4) | 3 → 3 | 3 → 3 | 0 → 3 | 1 → 0 | 2 → 0 | 0% → 100% |
| LEGAL(prop. R2) | 2 → 2 | 1 → 1 | 0 → 1 | 1 → 0 | 0 → 0 | 0% → 100% |
| LEGAL(prop. R3) | 1 → 2 | 0 → 1 | 0 → 0 | 0 → 1 | 0 → 0 | — → 0% |
| LEGAL(prop. R4) | 12 → 12 | 10 → 10 | 0 → 8 | 10 → 2 | 0 → 0 | 0% → 80% |
| UNSCHEDULED(P4) | 83 → 96 | 56 → 70 | 0 → 49 | 19 → 21 | 37 → 0 | 0% → 70% |
| R1 (a+b) | 446 → 443 | 402 → 400 | 139 → 328 | 70 → 72 | 193 → 0 | 35% → 82% |
| Scheduled R1a–R5+ | 1831 → 1905 | 1578 → 1632 | 280 → 1398 | 400 → 234 | 898 → 0 | 18% → 86% |
| **All prioritised rows** | 2609 → 2683 | 2312 → 2367 | 316 → 2088 | 531 → 279 | 1465 → 0 | 14% → 88% |

Eight rows moved release since pass 1 (B-0579, C-0062, C-0206 R1a → R2; A-0145, A-0239, A-0371, C-0407 R2 → R3; A-0203 R4 → UNSCHEDULED); "before" keeps pass-1 placement. Rows before → after also change because 95 `S-` rows were added and 21 pass-1 rows left the prioritised set (merged, split or excluded).

## 2. Totals by release and priority — before → after (user-facing / covered / partly / missing)

| Release | Priority | User-facing | Covered | Partly | Missing |
|---|---|---|---|---|---|
| R1a | P0 | 303 → 301 | 113 → 250 | 53 → 51 | 137 → 0 |
| R1a | P1 | 1 → 1 | 1 → 1 | 0 → 0 | 0 → 0 |
| R1a | P3 | 3 → 3 | 3 → 1 | 0 → 2 | 0 → 0 |
| R1b | P0 | 95 → 95 | 22 → 76 | 17 → 19 | 56 → 0 |
| R2 | P1 | 549 → 560 | 71 → 509 | 122 → 51 | 356 → 0 |
| R2 | P3 | 4 → 4 | 3 → 1 | 0 → 3 | 1 → 0 |
| R3 | P1 | 47 → 45 | 5 → 40 | 14 → 5 | 28 → 0 |
| R3 | P2 | 349 → 388 | 28 → 337 | 111 → 51 | 210 → 0 |
| R3 | P3 | 0 → 0 | 0 → 0 | 0 → 0 | 0 → 0 |
| R4 | P0 | 1 → 1 | 1 → 1 | 0 → 0 | 0 → 0 |
| R4 | P1 | 60 → 58 | 8 → 49 | 25 → 9 | 27 → 0 |
| R4 | P2 | 87 → 97 | 5 → 84 | 35 → 13 | 47 → 0 |
| R5 | P3 | 24 → 24 | 12 → 16 | 5 → 8 | 7 → 0 |
| R5+ | P3 | 55 → 55 | 8 → 33 | 18 → 22 | 29 → 0 |
| HELD(prop. R1) | P0 | 0 → 0 | 0 → 0 | 0 → 0 | 0 → 0 |
| HELD(prop. R2) | P1 | 657 → 643 | 36 → 624 | 96 → 19 | 525 → 0 |
| HELD(prop. R3) | P1 | 4 → 4 | 0 → 4 | 4 → 0 | 0 → 0 |
| HELD(prop. R3) | P2 | 3 → 3 | 0 → 1 | 0 → 2 | 3 → 0 |
| HELD(prop. R4) | P1 | 3 → 3 | 0 → 3 | 1 → 0 | 2 → 0 |
| LEGAL(prop. R2) | P1 | 1 → 1 | 0 → 1 | 1 → 0 | 0 → 0 |
| LEGAL(prop. R3) | P2 | 0 → 1 | 0 → 0 | 0 → 1 | 0 → 0 |
| LEGAL(prop. R4) | P2 | 10 → 10 | 0 → 8 | 10 → 2 | 0 → 0 |
| UNSCHEDULED(P4) | P4 | 56 → 70 | 0 → 49 | 19 → 21 | 37 → 0 |

| Priority (all releases) | User-facing | Covered | Partly | Missing |
|---|---|---|---|---|
| P0 | 399 → 397 | 136 → 327 | 70 → 70 | 193 → 0 |
| P1 | 1322 → 1315 | 121 → 1231 | 263 → 84 | 938 → 0 |
| P2 | 449 → 499 | 33 → 430 | 156 → 69 | 260 → 0 |
| P3 | 86 → 86 | 26 → 51 | 23 → 35 | 37 → 0 |
| P4 | 56 → 70 | 0 → 49 | 19 → 21 | 37 → 0 |

### How the covered rows are drawn

Of 2088 COVERED rows: 1574 sit on a drawn control or row in the screen body; 396 only on a catalogue-style row (Arabic description, the English feature name, tag and a generic action such as «تنفيذ» or «قيمة ›»); 118 only in a «يُضاف إلى هذه الشاشة» appendix list. The last two groups name and place the feature but are not a finished control design; they are flagged in the CSV `note`. 43 covered rows use generic template wording («عنصر يفتح نافذة أو ينفّذ إجراء …»).

## 3. Sample check of tag meaning and error rate

- **Main sample:** 189 tagged prioritised ids, stratified random (seed 20261118) over release × artboard group, 58 strata, proportional allocation with at least one id per stratum. All 10 artboard groups (Settings 64, Browser 32, Core list 25, Other screens 15, Remote/cloud 15, Media 10, Site capture 10, Add flow 9, List variants 5, Torrent 4) and releases R1a 23, R1b 11, R2 44, R3 31, R4 15, HELD 56, LEGAL 2, UNSCHEDULED 7. Each element text was read against `feature_en` (and the raw HTML where the extracted text was thin). Errors: **3 / 189** — ODM-0310 and B-0154 (wrong element), B-0615 (shown as «غير متاح»).
- **Supplement for `N-` ids:** the first extraction pass missed `N-nnn` tags (three-digit ids), so R5/R5+ were absent from the main sample; 15 random N tags were added (R2 2, R5 3, R5+ 8, UNSCHEDULED 2). Errors: **6 / 15** — N-113, N-108, N-080, N-038, N-082, N-081 are English-only feature-name rows with no Arabic label or control.
- **Sample error rate: 9 / 204 = 4.4 %** (raw). Weighted by the population (2,137 non-N tag occurrences at 1.6 %, 75 N tag occurrences at 40 %), the estimated error rate over all tags is **≈ 2.9 %**. Errors are concentrated in English-only placeholder rows on the R5/R5+ screens; outside those the rate is 1.6 %.
- **Targeted scans after the sample** (whole population, not sampled): every tag cluster of 3+ ids on one label (17 clusters, 62 ids; mostly legitimate duplicates of one feature from several sources); every tag on an element marked unavailable, not possible, later, blocked or pending counsel; every English-only doubled feature-name row (31). All findings are applied in the CSV and listed in section 5.

Sample ids judged correct (main sample): A-0027, A-0052, A-0066, A-0070, A-0083, A-0123, A-0125, A-0211, A-0213, A-0222, A-0265, A-0286, A-0306, A-0333, A-0341, A-0346, A-0360, A-0368, A-0376, A-0384, A-0389, A-0391, A-0394, A-0423, A-0432, A-0441, A-0449, A-0463, A-0483, A-0497, A-0516, A-0518, A-0535, A-0547, ADM-0157, ADM-0160, ADM-0163, ADM-0226, ADM-0359, B-0025, B-0029, B-0044, B-0050, B-0101, B-0120, B-0138, B-0148, B-0177, B-0192, B-0202, B-0208, B-0210, B-0216, B-0222, B-0231, B-0236, B-0241, B-0263, B-0271, B-0291, B-0298, B-0305, B-0309, B-0367, B-0375, B-0394, B-0412, B-0420, B-0468, B-0469, B-0472, B-0475, B-0487, B-0490, B-0494, B-0503, B-0520, B-0548, B-0570, B-0629, B-0632, B-0661, B-0669, B-0731, C-0034, C-0036, C-0043, C-0046, C-0085, C-0086, C-0089, C-0108, C-0139, C-0172, C-0173, C-0176, C-0178, C-0193, C-0194, C-0204, C-0212, C-0230, C-0231, C-0244, C-0256, C-0288, C-0291, C-0314, C-0358, C-0359, C-0372, C-0418, C-0421, C-0429, C-0444, C-0463, C-0472, FDM-0098, FDM-0155, ODM-0021, ODM-0038, ODM-0039, ODM-0047, ODM-0114, ODM-0176, ODM-0180, ODM-0210, ODM-0236, ODM-0267, ODM-0271, ODM-0326, ODM-0334, ODM-0339, ODM-0362, ODM-0369, ODM-0375, ODM-0379, ODM-0389, ODM-0400, ODM-0451, ODM-0499, ODM-0516, ODM-0524, ODM-0560, ODM-0578, ODM-0579, ODM-0595, ODM-0613, ODM-0628, ODM-0649, ODM-0660, ODM-0666, ODM-0668, ODM-0678, ODM-0684, ODM-0690, ODM-0696, ODM-0701, ODM-0712, ODM-0725, ODM-0730, ODM-0765, ODM-0768, ODM-0775, ODM-0837, ODM-0863, ODM-0903, ODM-0927, ODM-1047, ODM-1053, ODM-1104, ODM-1111, ODM-1135, ODM-1146, R-0006, R-0048, R-0058, R-0063, TDM-0021, TDM-0042, TDM-0045, TDM-0058, TDM-0074, TDM-0086, TTL-0049, TTL-0083.

N supplement judged correct: N-002, N-032, N-033, N-043, N-057, N-061, N-066, N-104, N-111.

## 4. User-facing ids still not covered, by the screen they belong on (279 ids: 279 PARTLY, 0 MISSING)

Legend: **[T]** = control already drawn on that screen (pass-1 element text found) but carries no feature-id tag — 148 ids, fixed by adding the tag; **[W]** = tag on a wrong element; **[U]** = shown as unavailable; **[P]** = English-only placeholder; **[N]** = row new since pass 1; no mark = control not drawn. Release shown after the id when not R1a.

- **AddExpert** — 27 (19 in R1a/R1b): A-0003 [T], A-0028 [T], A-0093 [T], A-0095 [T], A-0114 [T], A-0246 [T], A-0268 [T], A-0269 [T], A-0270 [T], A-0271 [T], A-0272 [T], A-0275 [T], B-0075 [T], B-0076 [T], B-0496, B-0498, C-0098 [T], C-0099 [T], C-0105, A-0102 [T] R2, A-0273 [T] R2, B-0056 [T] R2, B-0080 [T] R2, B-0081 [T] R2, B-0084 [T] R2, B-0106 [T] R2, A-0108 UNSCHEDULED(P4)
- **Main** — 18 (13 in R1a/R1b): A-0512 [T], ADM-0014, C-0001 [T], C-0010 [T], C-0013, C-0023 [T], C-0024 [T], C-0069 [T], C-0070, C-0071, C-0406, C-0467, N-084, TDM-0139 R2, TDM-0150 [T] R2, N-001 [T] R5, ODM-0455 [T] HELD(prop. R2), ODM-0777 HELD(prop. R2)
- **AddSheet** — 17 (7 in R1a/R1b): A-0035 [T], A-0227 [T], B-0069 [T], B-0096 [T], C-0097 [T], C-0100 [T], C-0110 [T], A-0225 [T] R2, B-0625 [T] R2, N-013 [T] R2, S-0041 [N] R3, N-037 [T] R5+, N-089 [T] R5+, ODM-0848 [T] HELD(prop. R2), ODM-0857 [T] HELD(prop. R2), ODM-0858 [T] HELD(prop. R2), ODM-0861 [T] HELD(prop. R2)
- **TorrentAdd** — 15 (7 in R1a/R1b): A-0292 [T] R1b, A-0293 [T] R1b, A-0294 [T] R1b, A-0343 [T] R1b, ADM-0134 [T] R1b, ADM-0148 [T] R1b, ADM-0164 [T] R1b, A-0299 R2, A-0364 [T] R2, S-0077 [N] R3, S-0078 [N] R3, S-0079 [N] R3, ODM-0811 [T] HELD(prop. R2), ODM-0859 [T] HELD(prop. R2), ODM-0982 [T] HELD(prop. R2)
- **TorrentDetails** — 14 (7 in R1a/R1b): ADM-0153, A-0322 [T] R1b, A-0352 [T] R1b, A-0390 [T] R1b, ADM-0140 [T] R1b, ADM-0149 [T] R1b, ADM-0169 [T] R1b, A-0314 [T] R2, A-0392 [T] R2, C-0093 [T] R2, C-0114 [T] R2, A-0319 [T] R3, A-0393 [T] R3, ODM-0708 [T] HELD(prop. R2)
- **Browser** — 8 (5 in R1a/R1b): ADM-0374 [T] R1b, B-0169 R1b, B-0170 R1b, B-0197 R1b, B-0198 R1b, S-0068 [N] R2, S-0072 [N] R2, TDM-0209 [T] R2
- **BatchAdd** — 11 (3 in R1a/R1b): B-0063 [T], B-0110 [T], B-0117 [T], B-0032 [T] R2, TDM-0155 [T] R2, B-0114 [T] R3, ODM-0808 [T] HELD(prop. R2), ODM-0904 [T] HELD(prop. R2), ODM-0908 [T] HELD(prop. R2), ODM-0909 [T] HELD(prop. R2), ODM-0917 [T] HELD(prop. R2)
- **Notifications** — 9 (3 in R1a/R1b): A-0048, C-0151 [T], C-0278 [T], A-0092 [T] R2, C-0137 [T] R2, C-0140 [T] R2, C-0141 [T] R2, S-0003 [N] R2, A-0096 [T] R3
- **Details** — 8 (2 in R1a/R1b): C-0433 [T], N-085 [T], A-0140 [T] R2, C-0091 R2, C-0092 R2, C-0416 [T] R2, C-0417 [T] R2, N-087 [T] R5
- **ErrorExplainer** — 6 (2 in R1a/R1b): C-0432 [T], C-0434 [T], A-0132 [T] R2, N-007 [T] R2, R-0087 [T] R2, N-063 [T] R5
- **MediaChoice** — 9 (1 in R1a/R1b): ADM-0097 R1b, B-0425 R3, B-0426 R3, B-0297 [T] R4, B-0301 [T] R4, B-0306 [T] R4, B-0307 [T] R4, B-0314 [T] R4, N-027 [T] R5
- **Onboarding** — 4 (1 in R1a/R1b): C-0234 [T], C-0325 [T] R2, C-0326 [T] R2, N-088 [T] R5
- **QueueManager** — 7 (1 in R1a/R1b): A-0543, A-0522 [T] R2, A-0528 [T] R2, A-0532 [T] R2, A-0534 [T] R2, S-0032 [N] R3, S-0036 [N] R3
- **Scheduler** — 3 (1 in R1a/R1b): B-0596, S-0038 [N] R3, B-0615 [U] UNSCHEDULED(P4)
- **AboutLicences** — 1 (0 in R1a/R1b): S-0031 [N] R3
- **Accounts** — 5 (0 in R1a/R1b): A-0170 R3, A-0412 R4, A-0443 [T] R4, A-0448 [T] R4, B-0702 [T] R4
- **Accounts2** — 3 (0 in R1a/R1b): S-0011 [N] R4, S-0096 [N] LEGAL(prop. R4), S-0098 [N] LEGAL(prop. R4)
- **ArchiveExtract** — 1 (0 in R1a/R1b): N-044 [P] R5+
- **BrowserUserscripts** — 1 (0 in R1a/R1b): B-0233 [U] R3
- **Categories** — 1 (0 in R1a/R1b): S-0040 [N] R3
- **ChecksumVerify** — 1 (0 in R1a/R1b): S-0091 [N] R3
- **CompanionIntegration** — 5 (0 in R1a/R1b): S-0019 [N] UNSCHEDULED(P4), S-0020 [N] UNSCHEDULED(P4), S-0030 [N] UNSCHEDULED(P4), S-0033 [N] UNSCHEDULED(P4), S-0034 [N] UNSCHEDULED(P4)
- **ConvertDialog** — 1 (0 in R1a/R1b): S-0089 [N] UNSCHEDULED(P4)
- **Data** — 3 (0 in R1a/R1b): N-022 [T] R2, N-015 [T] R5, N-016 [T] R5
- **DeviceTransfer** — 2 (0 in R1a/R1b): N-071 [P] R5+, N-074 [P] UNSCHEDULED(P4)
- **ExpiredLink** — 1 (0 in R1a/R1b): A-0144 R2
- **FamilyProfiles** — 1 (0 in R1a/R1b): N-069 [P] R5+
- **ImportExport** — 1 (0 in R1a/R1b): S-0026 [N] R3
- **LogViewer** — 1 (0 in R1a/R1b): S-0045 [N] R4
- **MediaPlayer** — 1 (0 in R1a/R1b): S-0090 [N] UNSCHEDULED(P4)
- **OfflineShare** — 2 (0 in R1a/R1b): N-072 [P] R5+, N-112 [P] R5+
- **PlaylistPicker** — 1 (0 in R1a/R1b): S-0050 [N] R4
- **Plugins** — 16 (0 in R1a/R1b): B-0232 [T] R2, B-0273 [T] R4, B-0275 [T] R4, B-0283 [T] R4, B-0284 [T] R4, S-0023 [N] R4, S-0024 [N] R4, S-0044 [N] R4, S-0046 [N] R4, S-0049 [N] R4, N-045 [T] R5+, N-097 [T] R5+, N-113 [P] UNSCHEDULED(P4), S-0093 [N] UNSCHEDULED(P4), S-0094 [N] UNSCHEDULED(P4), S-0095 [N] UNSCHEDULED(P4)
- **RemoteControl** — 13 (0 in R1a/R1b): A-0484 [T] R3, A-0486 [T] R3, A-0487 [T] R3, A-0490 [T] R3, S-0022 [N] R3, S-0029 [N] R3, S-0061 [N] R3, S-0062 [N] R3, S-0063 [N] R3, N-070 [P] R5+, N-095 [P] R5+, S-0064 [N] UNSCHEDULED(P4), S-0065 [N] UNSCHEDULED(P4)
- **RepositoryBrowser** — 1 (0 in R1a/R1b): S-0076 [N] R3
- **RowMenu** — 1 (0 in R1a/R1b): S-0018 [N] R3
- **RulesEditor** — 2 (0 in R1a/R1b): S-0067 [N] R2, N-108 [P] R5+
- **SearchSources** — 1 (0 in R1a/R1b): S-0012 [N] LEGAL(prop. R3)
- **SettingsAdvanced** — 3 (0 in R1a/R1b): S-0027 [N] R3, S-0028 [N] R3, S-0066 [N] UNSCHEDULED(P4)
- **SettingsAutomation** — 7 (0 in R1a/R1b): S-0069 [N] R2, S-0070 [N] R3, S-0071 [N] R3, ODM-0054 [U] HELD(prop. R3), B-0646 [U] UNSCHEDULED(P4), B-0647 [U] UNSCHEDULED(P4), B-0650 [U] UNSCHEDULED(P4)
- **SettingsBrowser** — 4 (0 in R1a/R1b): S-0006 [N] R2, S-0073 [N] R2, S-0075 [N] R2, ODM-0186 [U] HELD(prop. R3)
- **SettingsBrowser3** — 2 (0 in R1a/R1b): ODM-0310 [W] HELD(prop. R2), ODM-0735 [W] HELD(prop. R2)
- **SettingsInterface** — 1 (0 in R1a/R1b): S-0037 [N] R3
- **SettingsMedia** — 4 (0 in R1a/R1b): B-0292 R2, S-0015 [N] R3, S-0042 [N] R4, S-0016 [N] UNSCHEDULED(P4)
- **SettingsNetwork** — 2 (0 in R1a/R1b): S-0039 [N] R3, S-0051 [N] R3
- **SettingsNotifications** — 1 (0 in R1a/R1b): S-0035 [N] R3
- **SettingsPrivacy** — 1 (0 in R1a/R1b): C-0387 [U] R2
- **SettingsTorrent** — 5 (0 in R1a/R1b): S-0054 [N] R3, S-0055 [N] R3, S-0056 [N] R3, S-0057 [N] R3, S-0058 [N] R3
- **SiteGrabber** — 13 (0 in R1a/R1b): B-0431 [T] R3, B-0432 [T] R3, B-0443 [T] R3, B-0445 [T] R3, B-0446 [T] R3, B-0449 [T] R3, B-0454 [T] R3, B-0464 [T] R3, R-0001 [T] R3, R-0004 [T] R3, N-054 [T] R5+, ODM-0962 [T] HELD(prop. R2), ODM-0963 [T] HELD(prop. R2)
- **SiteProfiles** — 2 (0 in R1a/R1b): S-0074 [N] R2, N-038 [P] R5
- **StorageManager** — 7 (0 in R1a/R1b): N-011 [P] R5+, N-077 [P] R5+, N-079 [P] R5+, N-080 [P] R5+, N-081 [P] R5+, N-082 [P] R5+, N-083 [P] R5+
- **Subscriptions** — 3 (0 in R1a/R1b): S-0059 [N] R3, S-0060 [N] R3, N-053 [P] R5+
- **TV** — 1 (0 in R1a/R1b): B-0154 [W] R2
- **Updates** — 1 (0 in R1a/R1b): N-110 [P] R5+

## 5. Ids tagged on a wrong or non-working element

| Id | Release | Artboard | Problem |
|---|---|---|---|
| B-0154 | R2 | TV | TAG ON WRONG ELEMENT: Element is «إرسال رابط من الهاتف (QR)» (phone-to-TV send); no short-code / URL entry with the TV remote is drawn |
| C-0387 | R2 | SettingsPrivacy | SHOWN AS UNAVAILABLE: Shown as «غير متاح» (build has no trackers); the toggle itself is not drawn |
| B-0233 | R3 | BrowserUserscripts | SHOWN AS UNAVAILABLE: Shown only as a «لاحقاً» placeholder, no control |
| N-038 | R5 | SiteProfiles | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-011 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-044 | R5+ | ArchiveExtract | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-053 | R5+ | Subscriptions | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-069 | R5+ | FamilyProfiles | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-070 | R5+ | RemoteControl | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-071 | R5+ | DeviceTransfer | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-072 | R5+ | OfflineShare | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-077 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-079 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-080 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-081 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-082 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-083 | R5+ | StorageManager | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-095 | R5+ | RemoteControl | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-108 | R5+ | RulesEditor | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-110 | R5+ | Updates | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-112 | R5+ | OfflineShare | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| ODM-0310 | HELD(prop. R2) | SettingsBrowser3 | TAG ON WRONG ELEMENT: Tag sits on the B-0241 toggle «حل تحقق Cloudflare بنفسك»; no own control for skipping ad-block scriptlets in challenge frames |
| ODM-0735 | HELD(prop. R2) | SettingsBrowser3 | TAG ON WRONG ELEMENT: Summary row «قائمة ربط النطاقات: حذف، استيراد، تصدير، إعادة» does not show «Export all» |
| ODM-0054 | HELD(prop. R3) | SettingsAutomation | SHOWN AS UNAVAILABLE: Shown as unavailable («Android الحديث لا يسمح للتطبيقات بذلك») |
| ODM-0186 | HELD(prop. R3) | SettingsBrowser | SHOWN AS UNAVAILABLE: Shown as «غير مدعوم في Android» |
| B-0615 | UNSCHEDULED(P4) | Scheduler | SHOWN AS UNAVAILABLE: Shown as «غير متاح» |
| B-0646 | UNSCHEDULED(P4) | SettingsAutomation | SHOWN AS UNAVAILABLE: Shown as «غير ممكن على Android — غير متاح» |
| B-0647 | UNSCHEDULED(P4) | SettingsAutomation | SHOWN AS UNAVAILABLE: Shown as «غير ممكن على Android — غير متاح» |
| B-0650 | UNSCHEDULED(P4) | SettingsAutomation | SHOWN AS UNAVAILABLE: Shown as «غير ممكن على Android — غير متاح» |
| N-074 | UNSCHEDULED(P4) | DeviceTransfer | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |
| N-113 | UNSCHEDULED(P4) | Plugins | PLACEHOLDER: English feature name only (no Arabic label, no control) in the screen's feature list |

Tags on ids that are not prioritised (no effect on totals; may be removed or re-pointed to the surviving id): A-0405 (UMBRELLA HEADER (split, RT-OBJ-017)) on MediaPlayer; A-0434 (UMBRELLA HEADER (split, RT-OBJ-017)) on Accounts2; A-0436 (UMBRELLA HEADER (split, RT-OBJ-017)) on Accounts2; B-0675 (UMBRELLA HEADER (split, RT-OBJ-017)) on Plugins; ODM-0350 (DUPLICATE (alias of ODM-0349)) on MediaPlayer2; ODM-0460 (DUPLICATE (alias of C-0050)) on ListExpert; ODM-0502 (DUPLICATE (alias of C-0050)) on ListExpert; ODM-0525 (DUPLICATE (alias of C-0084)) on RowMenu; ODM-1056 (DUPLICATE (alias of ODM-0562)) on BrowserAdblock2; ODM-1059 (DUPLICATE (alias of ODM-0549)) on BrowserAdblock; ODM-1089 (DUPLICATE (alias of ODM-0743)) on BrowserUserscripts; ODM-1092 (DUPLICATE (alias of ODM-0757)) on BrowserUserscripts; ODM-1139 (DUPLICATE (alias of B-0173)) on BrowserTabs; ODM-1141 (DUPLICATE (alias of ODM-0577)) on BrowserBookmarks; ODM-1142 (DUPLICATE (alias of ODM-0578)) on BrowserBookmarks; ODM-1171 (DUPLICATE (alias of ODM-0304)) on SettingsBrowser; ODM-1261 (DUPLICATE (alias of ODM-0592)) on SettingsThemeEditor.

## 6. BACKGROUND verdicts re-checked

A random sample of 60 pass-1 BACKGROUND rows (seed 60) was re-read. **3 / 60 (5 %) misclassified**, now USER-FACING and PARTLY: A-0144 Listen for URL update (prompt on ExpiredLink), A-0108 Automatic mirror search (needs a switch and the found-mirror list; AddExpert), B-0292 File name from page title (a user setting, as ODM-0863; SettingsMedia). Outside the sample, TDM-0226 Fullscreen video in browser is tagged on Browser as a user-facing item and was reclassified USER-FACING / COVERED. Six other BACKGROUND rows carry tags on Browser or Scheduler as explanatory list items (B-0196, B-0240, ODM-1096, ODM-1097, ODM-1365, B-0599); they stay BACKGROUND. The other 57 sampled verdicts stand (engine, protocol, format and platform behaviour shown only through generic row state, Details › Why/Log or the add sheet).

## 7. Artboard quality spot check

Random sample of 20 artboards (seed 77): AboutLicences, Browser, DeleteConfirm, FileManager, KnowledgePacks, LinkGrabber, ListDark, ListEnglish, ListExpert, Notifications, OfflineShare, Permissions, QuitConfirm, RemoteControl, SearchSources, SettingsNetwork, Tablet, Vault, VisitMode, WearOS.

Checks: exactly one `<x-dc>…</x-dc>` block; exactly one `<script type="text/x-dc" data-dc-script data-props=…>` after it with a `Component extends DCLogic` class; `data-props` parses as JSON; `$preview` height and width equal the board in `canvas.json`.

- **Sample: 2 / 20 invalid** — Notifications.dc.html: data-props not valid JSON: {"$preview":{"width":390,"height":1944}}}; RemoteControl.dc.html: data-props not valid JSON: {"$preview":{"width":390,"height":2392}}}. In both, `$preview` height matches `canvas.json` but `data-props` ends in `}}}` (one closing brace too many), so `JSON.parse` fails.
- **Same check on all 132 artboards:** 17 invalid, all with the same extra brace: Accounts.dc.html, AddExpert.dc.html, AddSheet.dc.html, BatchAdd.dc.html, Data.dc.html, Details.dc.html, ErrorExplainer.dc.html, Main.dc.html, MediaChoice.dc.html, Notifications.dc.html, Onboarding.dc.html, Plugins.dc.html, QueueManager.dc.html, RemoteControl.dc.html, SiteGrabber.dc.html, TorrentAdd.dc.html, TorrentDetails.dc.html. Fix: remove the last `}` in `data-props`. Heights match `canvas.json` on all 132; `<x-dc>` and the script block are present once in all 132.
- Every artboard loads `./support.js`, which is not in `/home/claude/design/project/` (it may be supplied by the canvas runtime; not checked further).
- **Circumvention (Circumvention_Exclusions.md §3, class (a)):** none of the 21 class (a) ids (and no RTF-0005 DPI item) is tagged on any of the 132 artboards, and a keyword scan of all artboards (debrid unlock, captcha solving/OCR, Cloudflare, X-Forwarded-For, TLS fingerprint, peer-ID spoofing, PO token/EJS, watermark removal, IP reconnect, CENC/CDM/DRM) found no class (a) item shown as working. DRM-protected media is shown as refused (Browser, MediaChoice, MediaPlayer, Plugins); captcha items (HosterPrompt) are manual solving only; Cloudflare (SettingsBrowser3) is «حل تحقق Cloudflare بنفسك — لا حلّ آلي»; Scheduler B-0608 says reconnect to bypass site limits is forbidden. Class (c) debrid rows on Accounts2 are shown pending counsel with switches off. One gap: Plugins B-0662 (class (b) script triggers incl. reconnect and captcha) does not repeat the D-085 boundary (own-network reconnect only, no captcha solving) on screen.

## 8. What changed since pass 1, in short

- Covered user-facing rows 316 → 2088: the 90 new artboards and the feature-id tags explain most of the rise; pass 1 judged coverage by keyword without tags.
- 148 rows that pass 1 counted COVERED are drawn but untagged on the original 42 boards (mainly AddExpert, AddSheet, Main, TorrentDetails, TorrentAdd, BatchAdd, Details); under the tag rule they are PARTLY until tagged. 28 more pass-1 COVERED rows have neither a tag nor their pass-1 element text on the board.
- MISSING fell to 0 because every screen pass 1 asked for now exists; the remaining work is PARTLY (draw or tag on an existing board).
- Known limits: meaning was checked on a sample plus targeted scans, not on all 2,142 tagged ids; the extracted element text is the nearest label, so a tag placed between two rows may read against the wrong one (checked in the raw HTML for every doubtful sample item).

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
