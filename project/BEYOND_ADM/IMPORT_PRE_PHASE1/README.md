# IMPORT_PRE_PHASE1 — staging import of the pre-authorisation research (D-074)

> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.


Status: REGENERATED, NOT YET INDEPENDENTLY REVIEWED. Feature files refreshed on the 2,738-row master in the sync pass (2026-11-18, evening; IMPORT_NOTE §6).

Regenerated on 2026-11-18 (after the 17:50 brief update) against the current master list `/home/claude/out/baseline_master.csv` (2,727 rows, rebuilt 10:39 after the four-app merge review; stored copy in RESEARCH_RECORDS/). The stale files built at 09:32 against the old 2,711-row list were replaced. RESEARCH_RECORDS/ was refreshed from `/home/claude/research/` and `/home/claude/out/`.

- Read `IMPORT_NOTE.md` first: counts per file, ID rules, known weaknesses and the review procedure.
- `IMPORT_MANIFEST.csv` lists every file with bytes, SHA-256 and row count.
- Feature IDs follow `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv`; other IDs are stable from the previous build.
- Every CSV parses with Python's csv module; FEATURE_REGISTRY_import has exactly 2,738 rows (sync pass, 2026-11-18 evening; 2,727 before); headers equal the live project files.

Nothing here was reviewed by an independent agent. Nothing here may be promoted to the live registries until it is reviewed under Research_Standards. The live registries were not touched.

Every row is pre-Phase-1 material: read from documents, source code or APKs on 2026-11-18, never tested, and not verified under the project's standards.

Correction log — sync pass (2026-11-18, evening): FEATURE_REGISTRY_import and _extra refreshed on the 2,738-row master; 24 traceability records appended (D-079 relabel kept); counts and IMPORT_MANIFEST updated. The paragraph above describes the 17:53 build (2,727 rows).

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
