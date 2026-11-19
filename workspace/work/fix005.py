from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/Other_Applications/AND-005_Dossier.md'
R = [
("| Status | DRAFT — fast track D-075, not yet reviewed |",
 "| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS (short form). Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |"),
("`turbodm_merge_map.csv` (195 MATCH, 34 NEW, 12 NOISE); `team4_android.md` §2 and open item 7; `baseline_master.csv` rows naming Turbo (240);",
 "`turbodm_merge_map.csv` as of 18:27 after merge review 2 (187 MATCH, 42 NEW, 12 NOISE); `turbodm_merge_review2.csv`, `merge_review2_summary.md`; `team4_android.md` §2 and open item 7; `baseline_master.csv` (rebuilt 18:27, 2,738 rows) rows naming Turbo (230);"),
("`Tier1_Evidence_Verification.csv` did not exist. SRC / EV IDs not assigned; local labels S1–S7 |",
 "`Tier1_Evidence_Verification.csv` holds no Turbo rows (it covers ADM, 1DM, IDM, FDM Android, FDM desktop and JDownloader only). SRC / EV IDs not assigned; local labels S1–S7 |"),
("## Evidence-class rule\n\nItems \"confirmed from APK preference XML / layout / manifest / strings\" → C (shipped build read statically). Items \"inferred from code strings\" or resting on unreferenced (dormant) strings → D, confidence Medium or Low. Third-party listings quoted by team4 (APKMirror, Malavida) → E or D. Device testing → B, none yet (DT-003 open).",
 "## Evidence-class rule\n\nBoard ruling D-079 (Decision_Log) applies. Items read statically from the APK (preference XML, layouts, manifest, strings) → **D, confidence Medium**; class C is reserved for readable source code and is not used here. Items the APK reader only inferred from symbols or code strings (S2 status \"likely\") → **D, confidence Low**; they cannot by themselves establish a T0 or confirmed status. Third-party listings quoted by team4 (APKMirror, Malavida) → D. Store listings and marketing pages → E. Device testing → B, none yet (DT-003 open). Per-row class follows the S2 status column (176 confirmed → D Medium, 65 likely → D Low); conflict C9 records the S1 census difference."),
("| S3 | `/home/claude/research/turbodm_merge_map.csv`, `turbodm_merge_review.csv` | 8.05 | 2026-11-18 |",
 "| S3 | `/home/claude/research/turbodm_merge_map.csv` (18:27, after merge review 2), `turbodm_merge_review.csv`, `turbodm_merge_review2.csv`, `merge_review2_summary.md`; earlier states `turbodm_merge_map_before_review.csv`, `turbodm_merge_map_before_review2.csv` | 8.05 | 2026-11-18 |"),
("| S5 | `/home/claude/out/baseline_master.csv` (240 rows naming Turbo) | — | 2026-11-18 |",
 "| S5 | `/home/claude/out/baseline_master.csv` (file time 18:27, 2,738 rows; 230 rows naming Turbo) | — | 2026-11-18 |"),
("| 3 | Advanced and expert settings | INSPECTED: 28 hidden keys read in code but not declared | D |",
 "| 3 | Advanced and expert settings | PARTIAL: 28 hidden keys read in code but not declared; their effects are unknown (same keys as line 12) | D |"),
("| 17 | Release history | NOT INVESTIGATED (only \"last build 8.05, 29 Aug 2024, Android 14 compatibility\" via team4) | D | S4 |",
 "| 17 | Release history | NOT INVESTIGATED (only \"last build 8.05, 29 Aug 2024, Android 14 compatibility\" via team4) | — | S4 |"),
("Classes: C for the 185 rows confirmed from preference XML (69), strings (73), manifest (17) and layouts (26); D for the 56 rows inferred from code strings (S1 §2). EV IDs not assigned. Master-list result: 195 MATCH, 34 NEW, 12 NOISE (S3).",
 "Classes (D-079): D Medium for the 176 rows S2 marks confirmed; D Low for the 65 rows S2 marks likely. S1 §2 counts 185 confirmed (preference XML 69, strings 73, manifest 17, layouts 26) and 56 inferred; the two sources differ by 9 rows (conflict C9). EV IDs not assigned. Master-list result in the current map (S3, 18:27, after merge review 2): **187 MATCH, 42 NEW, 12 NOISE**. Earlier states: 195 / 34 / 12 before review 1; 190 / 39 / 12 after review 1 (09:21). Merge review 2 checked all 190 MATCH rows and changed 16 (8.4 %); TDM-0127, TDM-0143 and TDM-0230 became NEW. The current master (18:27) has 230 rows naming Turbo: 182 matched rows labelled \"Turbo Download Manager 8.05 (APK)\", 42 new APK rows, and 6 rows naming Turbo only from market research. (IR-03's 239 was a recount of the earlier master.)"),
("package name ends in \"tdmpro\" yet shows ads (TDM-0239–0241, C).", "package name ends in \"tdmpro\" yet shows ads (TDM-0239–0241, D Medium)."),
("| C8 | Open source | One 2026 list | No repository; proprietary per team4 | Treated as wrong |",
 "| C8 | Open source | One 2026 list | No repository; proprietary per team4 | Treated as wrong |\n| C9 | Confirmed / inferred split | S1 §2 census: 185 confirmed, 56 inferred | S2 status column: 176 confirmed, 65 likely (9 rows differ) | Open. Per-row classes follow S2 (D-079 keys on the per-row \"likely\" status); the 9 rows need a re-read of S1 to settle (review F-17) |"),
("Checklist lines inspected: 10/18 (1, 2, 3, 6, 7, 8, 9, 11, 14, 16); PARTIAL 5 (4, 5, 10, 12, 13); NOT INVESTIGATED 3 (15, 17, 18) · Features by evidence class (241 APK rows): A 0 / B 0 / C 185 / D 56 / E 0 / F 0 · Open questions: 7 (T-A5-01…07), two covered by DT-003",
 "Checklist lines inspected: 9/18 (1, 2, 6, 7, 8, 9, 11, 14, 16); PARTIAL 6 (3, 4, 5, 10, 12, 13); NOT INVESTIGATED 3 (15, 17, 18) · Features by evidence class (241 APK rows, D-079): A 0 / B 0 / C 0 / D 241 (176 Medium, 65 Low) / E 0 / F 0 · Import records for AND-005 (`Feature_Traceability_import.csv`, exact app_id): 236 — D 234 (175 Medium, 59 Low), E 1, F 1 · Master list (18:27): 230 rows naming Turbo; map 187 MATCH / 42 NEW / 12 NOISE · Tier 1 verification: no Turbo rows in the file (NOT CHECKED) · Open questions: 7 (T-A5-01…07), two covered by DT-003; conflicts 9 (C9 open)"),
("| — | — | Not yet reviewed (fast track D-075) | Short-form dossier: per-row table kept in S2, not copied here |",
 "| — | — | Not yet reviewed (fast track D-075) | Short-form dossier: per-row table kept in S2, not copied here |\n| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (short form) | F-02 merge counts (second request), F-01 evidence class, line 3 → PARTIAL, F-17 S1 / S2 split |\n| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |"),
]
LOG = """
## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence classes relabelled per D-079 (C → D Medium; inferred → D Low; 43 checklist / inventory class cells and 11 group rows changed); merge counts set to the current map 187 / 42 / 12 and 230 master rows (were 195 / 34 / 12 and 240; IR-03 asked for 190 / 39 / 12 and 239, which merge review 2 at 18:27 has since superseded); line 3 → PARTIAL, line 17 class → "—"; conflict C9 added; Tier 1 status recorded; header status and review record updated | Review F-01, F-02, F-10, F-17; D-079; `turbodm_merge_map.csv` 18:27; `merge_review2_summary.md` |
"""
apply(P, R, LOG)
