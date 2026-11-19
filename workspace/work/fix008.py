from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/Other_Applications/DSK-008_Dossier.md'
R = [
("| Status | DRAFT — fast track D-075, not yet reviewed |",
 "| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS (short form). Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |"),
("`Tier1_Evidence_Verification.csv` did not exist. SRC / EV IDs not assigned; local labels S1–S7 |",
 "`Tier1_Evidence_Verification.csv` holds no aria2 rows (it covers ADM, 1DM, IDM, FDM Android, FDM desktop and JDownloader only). SRC / EV IDs not assigned; local labels S1–S7 |"),
("Official manual, README and release page → A. Source file headers (licence) read by Board B → C. GitHub issue reactions (user demand) → D. Packaging observations (Termux, youtubedl-android shipping 1.37.0) → D.",
 "Board ruling D-079 applies. Official manual, README and release page → A (D-079(4)), but a feature row is recorded as A only once its per-row link to a manual section exists; until then the row keeps the import's provisional class (review F-11). Published aria2 source code, including the file headers (licence) read by Board B → C (D-079(1): C is for readable source code of open-source projects such as aria2). GitHub issue reactions (user demand) → D. Packaging observations (Termux, youtubedl-android shipping 1.37.0) → D. Rows with status \"likely\" → E (import, provisional)."),
("| S6 | `/home/claude/out/baseline_master.csv` (159 rows naming aria2) | — | 2026-11-18 |",
 "| S6 | `/home/claude/out/baseline_master.csv` (file time 18:27, 2,738 rows; 159 rows naming aria2, recounted after the rebuild) | — | 2026-11-18 |"),
("| 4 | Hidden, contextual, long-press actions | Not applicable to a CLI; hidden options: none known. Marked INSPECTED for applicability, no content | A | S4 |",
 "| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED — not applicable: a CLI has no contextual or long-press actions; nothing was inspected (review F-10) | — | S4 |"),
("80 of them name only aria2 or aria2 plus one front-end, for example",
 "81 of them (18:27 master) name aria2 alone or aria2 plus one other product, which is not always a front-end (IR-03 counted 80 on the earlier master, and 59 if the other product must be a front-end); examples:"),
("Class A for all confirmed rows (manual); D for the 4 likely rows. EV IDs not assigned.",
 "Recorded class (review F-11, D-079(4)): the import's provisional class — D 155, E 4 (`Feature_Traceability_import.csv`, rows whose app_id contains DSK-008) — because no per-row link to a manual section has been recorded. The 155 confirmed rows are A-candidates (manual); they become A when each row carries its manual section. EV IDs not assigned."),
("Checklist lines inspected: 13/18 (1–6, 8–12, 14, 18); PARTIAL 5 (7, 13, 15, 16, 17); NOT INVESTIGATED 0 · Features by evidence class (159 master rows): A 155 / B 0 / C 0 (licence fact only) / D 4 / E 0 / F 0 · Open questions: 4 (T-D8-01…04)",
 "Checklist lines inspected: 12/18 (1–3, 5, 6, 8–12, 14, 18); PARTIAL 5 (7, 13, 15, 16, 17); NOT INVESTIGATED 1 (line 4, not applicable to a CLI) · Features by evidence class (159 master rows, provisional per import until per-row manual links exist): A 0 / B 0 / C 0 (licence fact only) / D 155 (A-candidates) / E 4 / F 0 · Tier 1 verification: no aria2 rows in the file (NOT CHECKED) · Open questions: 5 (T-D8-01…05)"),
("| T-D8-04 | RPC numeric error codes (marked NOT INVESTIGATED in API_Specifications §5) | None |",
 "| T-D8-04 | RPC numeric error codes (marked NOT INVESTIGATED in API_Specifications §5) | None |\n| T-D8-05 | Link each of the 155 confirmed rows to its manual section so that it can be recorded as class A (review F-11) | None |"),
("| — | — | Not yet reviewed (fast track D-075) | Short-form dossier |",
 "| — | — | Not yet reviewed (fast track D-075) | Short-form dossier |\n| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (short form) | F-10 line 4; F-11 per-row class; F-19 \"80 rows\" wording; ADR-003 correction to be routed to the Phase 9 owner |\n| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log); the ADR-003 correction is listed for the Phase 9 owner, ADR-003 not edited | Re-check by a reviewer other than the author still required (§15, review F-20) |"),
]
LOG = """
## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence-class rule restated under D-079; blanket "A for all confirmed rows" replaced by the import's provisional class (D 155, E 4) with A-candidate note and task T-D8-05; line 4 → NOT INVESTIGATED (not applicable); "80 rows" wording corrected (81 on the 18:27 master); master recount after the 18:27 rebuild (159 unchanged); Tier 1 status recorded; header status and review record updated. The proposed ADR-003 correction (aria2 defaults 1 per server, 20M min split) stands and is routed to the Phase 9 owner; ADR-003 was not edited | Review F-10, F-11, F-19, §7; D-079 |
"""
apply(P, R, LOG)
