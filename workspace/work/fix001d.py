from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/IDM/DSK-001_Dossier.md'
R = [
("| Status | DRAFT — fast track D-075, not yet reviewed |",
 "| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |"),
("Several menus and dialogs are known only from memory and are marked F. `Tier1_Evidence_Verification.csv` appeared at 17:58 and is summarised in its own section near the end.",
 "Menus and dialogs not described on the vendor pages read are recorded as UNKNOWN investigation tasks; no value from memory is stated (corrected 2026-11-18, review F-07). `Tier1_Evidence_Verification.csv` (rewritten 18:25, relabelled under D-079 on 2026-11-18) is summarised in its own section near the end."),
("## ملخص بالعربية\n",
 "## ملخص بالعربية\n\n(تصحيح 2026-11-18: قسم التحقق Tier1 استُبدل بالنتيجة الحالية — 228 مؤكَّد، 23 غير موجود، 7 لم تُفحص من 258؛ صفحة الميزات التسويقية صارت من الفئة E بقرار المجلس D-079؛ حُذفت القيم المأخوذة من الذاكرة وصارت مهام «غير معروف».)\n"),
("Evidence-class convention: vendor page read (internetdownloadmanager.com) = **A (proposed: official, not tested)**; Wikipedia, Softpedia and other third-party pages = **D/E**; \"likely\" = **E**; \"unverified\" (analyst or Board recollection) = **F**.",
 "Evidence-class convention (Board ruling D-079): vendor manuals, help pages, FAQ pages and the version history (internetdownloadmanager.com) = **A** (official, not tested); the vendor features page (SRC-00598) and other marketing pages = **E** (D-079(4)); Wikipedia, Softpedia and other third-party pages = **D/E**; \"likely\" = **E**; \"unverified\" = **F**. Pretrained knowledge or recollection is never evidence (Research_Standards §1 rule 2): such items are UNKNOWN investigation tasks with no values stated."),
("| 13 | Accessibility and customization | INSPECTED (fonts, DPI, dark mode, skins, languages) | A | I-150–I-153, I-208–I-210 |",
 "| 13 | Accessibility and customization | PARTIAL (fonts, DPI, dark mode, skins, languages documented; screen-reader support NOT INVESTIGATED — review F-10) | A | I-150–I-153, I-208–I-210 |"),
("| 7 | Browser integrations and extensions | INSPECTED (features page, options, news) | A | I-038–I-059 |",
 "| 7 | Browser integrations and extensions | INSPECTED (options help, news; features page E) | A, E | I-038–I-059 |"),
("From vendor help pages unless marked. \"F\" rows are recollection only and are listed so they are not lost; they are not findings.",
 "From vendor help pages unless marked. Items not found on the vendor pages read are marked UNKNOWN with a task number; no values from recollection are given (corrected 2026-11-18, review F-07)."),
("Music, Video, Programs, Documents \"etc.\" (General, Compressed per Softpedia only); Unfinished/Finished (unverified), Grabber projects, Queues; add/edit/delete category | Documented / partly third-party | A, D, F |",
 "Music, Video, Programs, Documents \"etc.\" (General, Compressed per Softpedia only); other tree nodes UNKNOWN (U11); Grabber projects, Queues; add/edit/delete category | Documented / partly third-party | A, D |"),
("Add to Queue, Delete from Queue, Properties (documented); Refresh download address (FAQ); Redownload, Move/Rename, Open with (F) | Partial | A, F |",
 "Add to Queue, Delete from Queue, Properties (documented); Refresh download address (FAQ); other items UNKNOWN (U5) | Partial | A |"),
("| Only \"Downloads\" named on the vendor page; Tasks > Import > From text file documented; other menu contents F | Partial | A, F |",
 "| Only \"Downloads\" named on the vendor page; Tasks > Import > From text file documented; other menu contents UNKNOWN (U5) | Partial | A |"),
("| Connection type/speed; default max connections (8 default, up to 32); per-server Exceptions table; Download Limits quota \"N MB per M hours\"; dropdown values (1,2,4,8,16,24,32) F | Partial | A, F | SRC-00633; I-005–I-008, I-018 |",
 "| Connection type/speed; per-server Exceptions table; Download Limits quota \"N MB per M hours\" (SRC-00633). Default max connections 8, selectable up to 32 (6.18 b8): team2 I-005, sourced to I-NEWS (SRC-00599), I-F8 (SRC-00611, FAQ connections), X-HDG (SRC-00426, third-party) and I-OPT-OLD (SRC-00527, old manual) — **not** stated on SRC-00633 (review F-14). Full dropdown value list UNKNOWN (U1) | Partial | A | SRC-00633; I-005 (SRC-00599, SRC-00611, SRC-00426, SRC-00527); I-006–I-008, I-018 |"),
("| Sound file per event, Browse, Play; event list F | Partial | A, F |",
 "| Sound file per event, Browse, Play; event list UNKNOWN (U5) | Partial | A |"),
("Progress, average speed, time left, state, resume capability, per-connection segment chart, Pause, Cancel; tab chooser (tab names F: Download status, Speed Limiter, Options on completion) | Partial | A, F |",
 "Progress, average speed, time left, state, resume capability, per-connection segment chart, Pause, Cancel; tab chooser (tab names UNKNOWN, U3) | Partial | A |"),
("| Turn on, Turn off, Settings; per-download limit; \"always turn on\" F | Partial | A, F |",
 "| Turn on, Turn off, Settings; per-download limit; further options UNKNOWN (U4) | Partial | A |"),
("| Download with IDM; Download all links with IDM (filter/tick dialog); selected-text links; customisable items | Documented (filter dialog details F) | A, F |",
 "| Download with IDM; Download all links with IDM (filter/tick dialog); selected-text links; customisable items | Documented (filter dialog details UNKNOWN, U12) | A |"),
("| Asterisk template, range, wildcard width | NOT documented — recollection only | F |",
 "| Existence and contents UNKNOWN: not described on the vendor pages read (U2) | NOT INVESTIGATED | — |"),
("| Baseline rows naming IDM | 258 (T2 128, T1 70, T0 60); status 246 confirmed, 7 likely, 5 unverified | `baseline_master.csv` |",
 "| Baseline rows naming IDM | 258 (recounted on the 18:27 rebuild: T2 129, T1 69, T0 60; was T2 128, T1 70); status 246 confirmed, 7 likely, 5 unverified | `baseline_master.csv` |"),
("| Evidence records in the import (proposed) | 258 on 258 features: D 246, E 7, F 5 (provisional; per-row links not carried) | `Feature_Traceability_import.csv` (filter DSK-001) |",
 "| Evidence records in the import (proposed) | 258 on 258 features: D 246, E 7, F 5 (provisional; per-row links not carried; rows whose app_id contains DSK-001) | `Feature_Traceability_import.csv` (filter DSK-001) |\n| Tier 1 verification (per row, after D-079) | 258: 228 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED; A 241, E 10, F 7 | `Tier1_Evidence_Verification.csv` |"),
("| U1 | Connection dropdown values (believed 1, 2, 4, 8, 16, 24, 32), timeout and retry defaults | UNKNOWN — needs trial install (board_A remediation 8) |",
 "| U1 | Connection dropdown values, timeout and retry defaults | UNKNOWN — needs trial install (board_A remediation 8); no values from recollection are recorded |"),
("| U2 | Batch-download dialog; batch from clipboard; export format `.ef2` | UNKNOWN — F rows |",
 "| U2 | Batch-download dialog; batch from clipboard; list export and its file format | UNKNOWN — investigation task (not on the vendor pages read) |"),
("| U4 | Speed-limiter units and \"always turn on\" option | UNKNOWN |",
 "| U4 | Speed-limiter units and further limiter options | UNKNOWN |"),
("| U5 | Sound event list; full menu bar and context menu (Redownload, Move/Rename, Open with) | UNKNOWN |",
 "| U5 | Sound event list; full menu bar and download context menu | UNKNOWN |"),
("| U10 | Vendor pages not yet read (board_A remediation 9) | NOT INVESTIGATED |",
 "| U10 | Vendor pages not yet read (board_A remediation 9) | NOT INVESTIGATED |\n| U11 | Category-tree nodes beyond Music, Video, Programs, Documents | UNKNOWN |\n| U12 | \"Download all links\" filter dialog contents | UNKNOWN |\n| U13 | The 23 Tier 1 NOT FOUND rows (see Tier 1 section) | UNKNOWN for IDM |"),
("## Tier 1 evidence verification (another team's file, read at 17:58)\n\n`04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` appeared while this dossier was being finished. All 258 IDM rows are marked **NOT CHECKED** (web-only rows not reached in that session), evidence class F, confidence Low. This dossier's own re-reads on 2026-11-18 cover only the news page (current version and release list), the Options help page (nine tabs) and the Using-IDM page (toolbar, columns, categories, context items). Per-row verification of the other IDM rows is still outstanding.",
 "## Tier 1 evidence verification (replaced 2026-11-18; file rewritten 18:25, relabelled under D-079)\n\nThe earlier text of this section (\"all 258 rows NOT CHECKED, class F, Low\") described the 17:58 state of the file and is withdrawn (review F-03). Current state of `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` for IDM:\n\n| Result | Rows | Note |\n|---|---|---|\n| CONFIRMED | 228 | Vendor help, FAQ and version-history pages read directly by the Verifier on 2026-11-18 (251 rows with a direct read) |\n| NOT FOUND | 23 | A-0029, A-0117, A-0270, A-0290, A-0496, A-0542, B-0034, B-0043, B-0122, B-0367, B-0384, B-0425, B-0426, B-0594, B-0595, B-0653, C-0167, C-0183, C-0224, C-0287, C-0356, C-0386, C-0388 — carried as **UNKNOWN** for IDM (U13); absence on the pages read is not proof of absence |\n| NOT CHECKED | 7 | A-0419, C-0469, C-0472, C-0494, C-0498, C-0499, C-0500 (no source read; several are out of scope: payment) |\n| Classes (after D-079) | A 241, E 10, F 7 | The 10 E rows rest only on the vendor features page (marketing, D-079(4)) |\n| Confidence | High 200, Medium 46, Low 12 | — |\n\nThis dossier's own re-reads (news page, Options help, Using-IDM page) agree with the CSV."),
("Checklist lines inspected: 7 INSPECTED, 10 PARTIAL, 1 NOT INVESTIGATED (line 16) of 18 · Features by evidence class (import evidence records for DSK-001, provisional classes): A 0 / B 0 / C 0 / D 246 / E 7 / F 5 (total 258); in this dossier's convention about 190 of the 215 team2 rows rest on vendor pages and are A-candidates once per-row links are recorded · Tier 1 verification: 0 of 258 rows checked (all NOT CHECKED) · Open questions: 10 (U1–U10); conflicts 9 (2 open).",
 "Checklist lines inspected: 6 INSPECTED, 11 PARTIAL, 1 NOT INVESTIGATED (line 16) of 18 · Features by evidence class (per row, Tier 1 CSV after D-079): A 241 / B 0 / C 0 / D 0 / E 10 / F 7 (total 258); the import's provisional classes (D 246, E 7, F 5) are superseded for these rows by the verified per-row classes · Tier 1 verification: 251 of 258 rows checked — 228 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED · Open questions: 13 (U1–U13); conflicts 9 (2 open)."),
("| (pending — independent reviewer per §15) | — | — | — |",
 "| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-03 stale Tier 1 section; F-07 memory-sourced F rows; F-10 line 13; F-14 source attribution; trial-install gap |\n| Correction round (author side) | 2026-11-18 | Conditions applied except the trial-install decision (PM / sponsor) | Re-check by a reviewer other than the author still required (§15, review F-20) |"),
]
LOG = """
## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: Tier 1 section replaced with the current CSV result (228 / 23 / 7; A 241, E 10, F 7); memory-sourced F values removed and turned into UNKNOWN tasks (U1, U2, U4, U5 reworded; U11–U13 added; batch-download dialog row → NOT INVESTIGATED); line 13 → PARTIAL; Options > Connection \"8 default, up to 32\" re-attributed to I-005's sources; evidence convention restated under D-079 (features page E); master recount on the 18:27 rebuild (T2 129, T1 69, T0 60); header, Arabic note and review record updated. Not fixed here: the trial-install gap (board_A remediation 8) needs a PM / sponsor decision | Review F-03, F-07, F-10, F-14; D-079 |
"""
apply(P, R, LOG)
