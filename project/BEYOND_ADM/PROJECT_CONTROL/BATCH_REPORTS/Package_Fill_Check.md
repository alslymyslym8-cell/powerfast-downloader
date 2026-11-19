# Package Fill Check — Phase 11 Board Package and Sponsor Decision Sheet (IR-09)

| Field | Value |
|---|---|
| Checked | `14_FINAL_BOARD_APPROVAL/Phase11_Board_Package.md` and `Sponsor_Decision_Sheet_FINAL.md` (both written 02:42:05 by `/home/claude/pkgtools/fill_tokens.py` from the DRAFT files; values in `/home/claude/pkgtools/tokens.json`) |
| Against | `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` (IR-08) §1, §2, §4 and the live data files |
| Reviewer | IR-09, independent checker. Wrote and filled none of these files; took part in no earlier review |
| Date | 2026-11-19 |
| Method | Read-only Python (`python3 -I`, scripts in `/tmp/ir09`, outside the tree); `diff` of DRAFT against filled files; `grep` for the token marker. No project file other than this report was written |
| Result | **FAIL** — every count matches the live data, but two tokens (`LAST_RULING`, `LAST_RULING_SUFFIX`) are filled wrongly and some sponsor-facing text is now inconsistent (§3) |

## 1. Numbers recomputed (72 checked, 0 mismatched)

All values recomputed independently from the live files and compared with the filled text and `tokens.json`.

| Token(s) | Package value | My recount | Source | Match |
|---|---|---|---|---|
| MASTER_ROWS | 2,845 | 2,845 registry = 2,845 `/home/claude/out/baseline_master.csv` = 2,845 `Registry_Source_baseline_master.csv` | csv | yes |
| MASTER_SHA | ba17d035… | `ba17d0350898…1a6889cb` (master); the in-tree copy has the same SHA | sha256 | yes |
| CLASS_A/B/C/D/E/F | 279 / 0 / 255 / 1,289 / 107 / 915 | 279 / 0 / 255 / 1,289 / 107 / 915 | FEATURE_REGISTRY `evidence_class` | yes (6) |
| T0_ROWS | 467 | 467 (registry `tier`; master gives the same) | registry | yes |
| REPACKAGED_ROWS | 774 | 774 in master `status`; **0 in registry `verification_status`** | see note 1 | yes (value) |
| BASELINE | 1,271 | 1,271; 0 class F | Minimum_Baseline.csv | yes |
| BASELINE layers | 406 / 508 / 301 / 54 / 2 | 406 / 508 / 301 / 54 / 2 | same | yes (5) |
| UNVERIFIED_ITEMS | 1,322 | 1,322 | Unverified_Findings.csv | yes |
| FP_ROWS / PRIORITISED_TOTAL | 2,970 / 2,690 | 2,970 / 2,690 | Feature_Prioritization.csv | yes (2) |
| P0…P4 | 438 / 1,447 / 610 / 98 / 97 | 438 / 1,447 / 610 / 98 / 97 | same | yes (5) |
| R1A R1B R2 R3 R4 R5 R5PLUS | 343 / 100 / 669 / 537 / 173 / 25 / 63 | 343 / 100 / 669 / 537 / 173 / 25 / 63 | same | yes (7) |
| R2A / R2B | 439 / 230 | 439 / 230 (R2b = categories B2, B4, C1, C2, C3, C5, C8, C9 + N-002) | same + Roadmap §3.2 rule | yes (2) |
| UNSCHEDULED / HELD / LEGAL_REVIEW / EXCLUDED_CIRC | 97 / 665 / 18 / 22 | 97 / 665 / 18 / 22 | same | yes (4) |
| FR_ACTIVE | 383 | 384 FR blocks name a prioritised row; 383 of them are FP fr_ids (FR-211 is md-only, inactive, IR4-11); 383 distinct FP fr_ids, 0 FP-only | Functional_Requirements.md + FP | yes |
| R1A_FRS | 73 | 73 | FP | yes |
| TESTS / ACTIVE / HELD / RETIRED | 1,151 / 798 / 49 / 304 | 1,151 (unique IDs) / 798 PLANNED / 49 HELD / 304 RETIRED | Test_Case_Inventory_staging.csv | yes (4) |
| APP_REGISTRY | 630 | 630 rows, 630 unique | APPLICATION_REGISTRY.csv | yes |
| TECH_REGISTRY | 144 | 144 rows, 144 unique; TEC-010 present | TECHNOLOGY_REGISTRY.csv | yes (note 2) |
| APP_IDS_UNRESOLVED | 0 | 0 real IDs; 167 cited values, 2 unresolved strings are "none (Android platform)" and "none (F-Droid client, …)" | registries | yes (note 3) |
| DISCOVERY_RECORDS | 661 | 661 unique | Wave1_Discovery_Records.csv | yes |
| TIER1/2/3_RECORDS | 21 / 137 / 503 | 21 / 137 / 503 | same | yes (3) |
| VERSIONS_UNKNOWN | 550 | 550 (exact "UNKNOWN") | same | yes |
| COVERAGE_REPORTS | 9 | 9 | glob | yes |
| ADRS | 19 | 19 | glob | yes |
| DOSSIERS_TOTAL | 20 | 20 | glob | yes |
| COUNSEL_QUESTIONS / COUNSEL_R1A | 34 / 9 | 34 (34 distinct) / 9 headings in §3 | Counsel_Brief.md | yes (2) |
| RT_OBJECTIONS | 21 | 21 distinct headings | Red_Team_Report.md | yes |
| RT_CLOSED / PARTLY / OPEN | 7 / 13 / 1 | 7 / 13 / 1 (§2 table, line by line) | Objection_Responses.md | yes (3) |
| RISKS | 25 | 25 distinct RR-/FS-R IDs | Risk_Register.md | yes |
| NFR | 80 | 80 distinct IDs in table rows | Non_Functional_Requirements.md | yes |
| FREEZE_LIST / R1A / R1B | 51 / 43 / 8 | 51 / 43 / 8 (§18.3 table rows) | Feature_Prioritization.md | yes (3) |
| COV_R1A / COV_R1B / COV_ALL | 98% / 97% / 99% | 300/305 = 98.4% / 92/95 = 96.8% / 2,337/2,369 = 98.6% (USER-FACING; COVERED + COVERED-UNAVAILABLE) | Screen_Feature_Coverage_Pass3.csv | yes (3) |
| ARTBOARDS | 132 | 132 pages in `canvas.json`; Pass3 "Inputs" states 132 | canvas.json | yes |
| T0_EXCEPTIONS | 13 | 13 "Recorded T0 exception" lines; §1 verdict states 13 | Quality_Control_Record.md | yes |
| CIRC_CLASS_A / C | 25 / 23 | 25 / 23 as stated in §2 (table rows in §3 / §4 not reconciled one for one) | Circumvention_Exclusions.md | yes (as stated) |

IR-08 §4 figures (master 2,845 / `ba17d035…`; classes; baseline 1,271 = 406 / 508 / 301 / 54 / 2; apps 630; app IDs unresolved 0; tests 1,151 / 798 / 49 / 304; RT 7 / 13 / 1) all match the fill. The one difference from IR-08 is tech 144 against its 71 (note 2).

Notes:
1. Appendix A's method for `REPACKAGED_ROWS` ("registry rows whose `verification_status` contains 'repackaged'") gives 0. The fill used the master's `status` column (774). The value is right, matches IR-08 and D-091, but the method in Appendix A was not the one followed. The tool recorded this.
2. `TECHNOLOGY_REGISTRY.csv` changed at 02:32, after IR-08 (02:30). `MASTER_PROJECT_STATUS.md` records "technology registry 144 (73 import rows promoted under IR8-08)", and 71 + 73 = 144. This is consistent, but no non-author has checked it.
3. Read literally, the method ignores only "none (document or standard)", so it would give 2. Both values are "none (…)" notes, not IDs, so 0 is right in substance.

## 2. Token markers

No `{{` is left in either file (grep count 0 and 0). Diffs against the DRAFT files show only token replacements plus the expected file-name and Status-line changes. One exception is the Appendix A closing instruction, which was reworded.

## 3. Problems found

### 3.1 Wrong token values (substantive)

- **`LAST_RULING` and `LAST_RULING_SUFFIX` are filled wrongly.** The Decision_Log has no ruling after D-093 (its last row is D-093). Under Appendix A's own rule the values should be "None after D-093" and empty. Instead they are "D-092, D-093 (2 rows added to the table above)" and ", D-092…D-093". This causes three errors:
  - §6 now lists D-092 and D-093 twice. Lines 139–140 are the new stub rows, and lines 141–142 are the original full rows.
  - The confirmation line reads "D-079…D-093, D-092…D-093" in package §10 B (l.238) and in sheet item 2 (l.15). That is redundant and confusing on the sponsor's tick-box.
  - Line 144 says that rulings "after D-093" are D-092 and D-093.

### 3.2 Text made inconsistent by the fill

- **CP-1 cell (§4, l.109)** still says "NOT MET (tokens unfilled) … the token fill remains". The tokens are now filled. The cell should show the state after the fill, for example "met subject to this check", or stay NOT MET while this check fails.
- **Correction log rows were changed by the fill.** In l.318, history text that quoted the token now reads "`LAST_RULING` = D-092, D-093 (2 rows added to the table above) rules moved to 'after D-093'", which is garbled. Line 319 still says "Tokens kept as tokens" with no new log row recording the fill. The closing instruction on l.312 was also reworded.
- **The sheet header (l.3)** still says "counts pending (tokens)" and names only IR-07. It does not mention IR-08.

### 3.3 Stale against IR-08 (not caused by the fill; carried over from the DRAFT)

- **§3 row 1:** "IR7-04 … not yet re-checked by a non-author". IR-08 re-checked IR7-04 and found it PARTLY.
- **§3 Screen designs row** and the **Arabic table row** ("يُعاد رسم S-0016"): these still say S-0016 is to be redrawn. IR-08 CLOSED IR7-02.
- **§3 row 7** ("D-093 fixes being applied") and the **Arabic Phase 7 row** ("إصلاحاته جارية ولم تُفحص بعد"): these contradict CP-3 and IR-08 item 6, which re-checked the fixes and found they hold.
- **§4 l.114:** "the D-093 and IR7 fixes are not yet independently checked". This too is outdated after IR-08.

### 3.4 Arabic text

The numbers sit correctly in the Arabic summary and phase table: 661, 20, 5, 2,845, 1,271, 383, 2,690, 19, 798, 98%, "20 ملفاً", "0 من 137", "(1,271 ميزة)". They use Western digits with comma separators, consistent with the rest of the file, and nothing reverses or breaks the text direction.

One awkward phrase: the Phase 5 row reads "1 مفتوحة", which has no noun and a plural agreement. It should be something like "اعتراض واحد مفتوح". The row also gives only the open count, with no closed or partly-closed counts. This is minor.

## 4. Recommendation, CP states and the two override tokens

- **Recommendation:** "APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12". It appears identically in Arabic, §3 (row 11), §4, §10 and sheet item 1, and it matches IR-08 §4. Consistent.
- **CP-1:** the cell is stale (§3.2 above). IR-08 says CP-1 is met only after the sync pass and the fill, with the fill checked by a non-author. Spot checks show the sync pass is in place: the old SHA appears only in dated "→" log lines, `Maintenance_Strategy.md` l.45 is reworded (IR8-02), and the manifest records adoption of the staging registry. The package cell does not reflect this.
- **CP-2 MET:** consistent with IR-08 §4. §7 lists RT-OBJ-001 (Critical) under SD-12; IR4-02, R-05 and the seven High objections RT-OBJ-003, -004, -005, -007, -010, -011, -013 (confirmed PARTLY CLOSED in Objection_Responses §2); and IR7-01 as CLOSED, citing IR-08.
- **CP-3 and CP-4:** consistent with IR-08 §4.
- **`FINAL_REVIEW_CRIT_HIGH_OPEN`:** faithful. It matches IR-08's "No new Critical or High", its §1 closing line (RT-OBJ-001 Critical PARTLY; IR4-02 and R-05 High PARTLY), the seven objections, and the §7 table (1 + 9). It is not in the "n Critical / m High" format Appendix A asks for, but it is accurate.
- **`FINAL_REVIEW_VERDICT`:** faithful in meaning but not a quote, although Appendix A says "quoted".
  - Exact words: "after one sync pass (IR8-01, IR8-04, IR8-05), the §7 listing (IR8-03) and the token fill, the package can go out with its current recommendation (APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12)".
  - The fill drops "one" and the finding IDs.
  - It also drops IR-08's two riders: IR8-02 should be fixed in the same pass, and the fill should be checked by a non-author against §4.
  - IR-08 has no "verdict table"; the value comes from its Recommendation line.
  - Acceptable in substance; the "quoted" label is not strictly true.

## 5. Outcome

- **Numbers:** 72 checked, 0 mismatched.
- **Tokens wrong:** 2 (`LAST_RULING`, `LAST_RULING_SUFFIX`). They duplicate the D-092 and D-093 rows in §6 and garble the confirmation line in §10 B and sheet item 2.
- **Text:** the CP-1 cell, the sheet header and the correction log are out of date or garbled after the fill. Several §3 and Arabic rows are stale against IR-08.

**FAIL.** To fix: re-fill with `LAST_RULING` = "None after D-093" and an empty suffix, and remove the duplicate §6 stub rows. Then update the CP-1 cell and the sheet header, add a log row for the fill, and restore l.318. Optionally, refresh the §3 rows 1 and 7, the Screen-designs row, the Arabic rows and l.114 for IR-08. A text-only re-check of those lines is enough.
