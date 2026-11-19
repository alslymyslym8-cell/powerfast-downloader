# Session Handoff

> **IR7-01 / IR7-04 / IR-08 status (2026-11-19, PM-1; current evidence-class, baseline, registry and master-SHA figures — supersede those in the blocks below).** Nothing here is a Board or sponsor decision.
> - **Master:** 2,845 rows, SHA-256 `ba17d035…1a6889cb` (`04_MASTER_FEATURE_DATABASE/Registry_Source_Manifest.csv`); live `FEATURE_REGISTRY.csv` = the D-090 re-derived registry (SHA-256 `13818324…2aa168c4`), adopted by the registry owner at about 02:20; backup `FEATURE_REGISTRY_backup_before_IR701_2026-11-19.csv`.
> - **Phase 3–4:** classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271; unverified findings 1,322; repackaged-only rows 774; application registry 630; technology registry 144 (73 import rows promoted under IR8-08).
> - **Tests:** 1,151 (798 active, 49 HELD, 304 retired; D-093).
> - **Review:** `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` (IR-08): IR7-01 CLOSED; IR8-01…IR8-04 text fixes applied by PM-1.

> **D-091 status — Board ruling D-091 (2026-11-18) applied in the final sync (PR with the consolidation team; supersedes every count in the blocks below).** Board rulings are under D-076; nothing here is a sponsor approval.
> - **Master and registry:** 2,845 rows (2,738 + S-0001…S-0099 of D-088 + S-0100…S-0107 of D-091, read by merge.py from `/home/claude/work/accepted_staging_rows.csv`), SHA-256 `ba17d035…1a6889cb` (IR7-01 rebuild 2026-11-19, D-090 relabel; same 2,845 rows); D-091 overrides: 22 found_in additions, 7 found_in removals or relabels, 9 rewordings, notes, ODM-0859 T1 → T2, 11 statuses re-derived. Workbook rebuilt, recalc 0 errors.
> - **Phase 3–4:** registry 2,845 rows, classes A 279 / C 255 / D 1,289 / E 107 / F 915 (IR7-01, D-090 relabel, 2026-11-19); T0 467; QC 18 checks, 0 failing (tier check met with 13 recorded exceptions); draft baseline 1,271 (floor 406; IR7-01); traceability 4,061 records; unverified findings 1,322 (IR7-01; repackaged-only rows 774; XDM 18 → 8, Persepolis 5 → 2, qBittorrent 11 → 6 dossier citations after the corrected dossiers); application registry 630 (IR7-04, 2026-11-19: all 138 import applications live); technology registry 144 (71 after IR7-04 + 73 import rows promoted under IR8-08, 2026-11-19, incl. TEC-010); earlier D-091 registry edits: (DSK-004, -005, -006, ADJ-001, DSK-029, DSK-221 versions and licences updated; DSK-035 Xunlei (desktop) added).
> - **Phase 8:** 2,970 CSV rows; **2,690 prioritised** — P0 438, P1 1,447, P2 610, P3 98, P4 97; R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97, held 665, legal review 18, not prioritised 280 (EXCLUDED as circumvention 24). FRs 383 active, no new FR; every prioritised row in exactly one FR (checked both ways). Tests 1,151 (798 active, 49 HELD, 304 retired; D-093 added TC-01139…TC-01151 and retired TC-00266, TC-00275; TC-01138 for S-0102 under D-091).
> - **D-091 (2) classes:** S-0107 (vendor-client User-Agent preset, Motrix 'du') and A-0342 (XDM / Motrix client identity) class (a) EXCLUDED; JS-challenge part of S-0016 under B-0278; S-0014, S-0021 class (c) with counsel. Counsel_Brief now 34 questions (C-32 S-0014/S-0021, C-33 xdm-core 9.0.9 snapshot, C-34 S-0012).
> - **Phases 9–10:** System_Architecture §13.1 re-run FR-001…FR-387 (383 active, 316 with a designed home; FR-385…FR-387 rows added); Dependency_Map §9 (9 FRs re-read; FR-385…FR-387 reviewed by hand) and §11.1 (109 FRs with an open node); roadmap and release counts re-synced; R1a scope and freeze list unchanged (no P0 row changed).
> - **Import package:** full refresh SY-7 done (IMPORT_NOTE §9; 75 files re-hashed; traceability kept stable).
> - **Design:** 6 new user-facing prioritised rows to draw — `PROJECT_CONTROL/Screen_Rows_To_Draw.csv`.
> - **Open for the sponsor:** `UNRESOLVED_QUESTIONS.md`, "Sponsor items open" (SP-A…SP-J; SP-C updated by D-091).

> **D-088 status — Board ruling D-088 (2026-11-18) applied (consolidation team with the PR owner, 2026-11-18; supersedes every count in the blocks below).** The Board ruling is under D-076; nothing here is a sponsor approval.
> - **Master and registry:** `/home/claude/out/baseline_master.csv` and `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` 2,837 rows (2,738 + 99 accepted staging rows S-0001…S-0099 read by merge.py from `/home/claude/work/accepted_staging_rows.csv`), SHA-256 `3f0893e0…1b5cc6ec`; `master_overrides.csv` with 135 D-088 rows (76 found_in additions, 4 widenings, 7 Xunlei relabels, aliases, splits, D-088 (1) notes, 4 re-derived statuses). Registry 2,837 rows, no staging rows; classes A 664, C 182, D 959, E 111, F 921; tiers T0 467, T1 1,618 (760 without class F), T2 470, T3 217, T4 65.
> - **QC (Phase 3):** passed — met with 13 recorded T0 exceptions (D-088 (1)); 18 checks, 0 failing. **Draft baseline (Phase 4):** 1,248 rows (floor 406, Android 498, desktop 288, specialised 54, outside 2); not approved. Application registry 513 (DSK-010, ADJ-001, DSK-029 added, D-088 (6)).
> - **Phase 8:** 2,962 CSV rows; **2,683 prioritised** — P0 438 (407 T0 + 31 promotions), P1 1,447, P2 604, P3 98, P4 96; R1a 343, R1b 100, R2 668 (R2a 439 / R2b 229), R3 533, R4 173, R5 25, R5+ 63, Unscheduled 96, held 666, legal review 16, not prioritised 279. FRs 383 active (FR-385…FR-387 new, FR-211 emptied), every prioritised row in exactly one FR. Tests 1,137 (786 active, 49 HELD, 302 retired; 20 new). R1a/R1b weak-evidence freeze list 51 rows (R1a 43, R1b 8).
> - **Import package:** `FEATURE_REGISTRY_import.csv` refreshed by the §6 method (2,738 pre-Phase-1 rows; IMPORT_NOTE §8); 3 traceability records appended; IMPORT_MANIFEST re-hashed. Workbook rebuilt and recalculated (0 errors).

> **Sync status — 2026-11-18, evening (PM with the Chief Architect, after Phase 8 correction round 3; supersedes the 12:10 and earlier notes below for every count).** Fast track D-075 approved by the sponsor (D-078). Gates stay provisional; nothing below is a sponsor approval of a phase.
> - **Phase 1:** discovery 661 records, application registry 484, technology registry 46 (Verifier, 18:49); Tier 1 = 20 products (21 records) approved by the Board under D-081; Wave 1 discovery paused by D-080 (Chinese stores NOT INVESTIGATED; extensions and Arabic carried to Wave 2).
> - **Phase 2:** 8 dossiers corrected; DSK-003 documentation-only (D-082 (3)); 1DM+ evidence from a repackaged APK is inadmissible and counts toward nothing (D-079, D-082 (1)).
> - **Phase 4 master:** `/home/claude/out/baseline_master.csv` 2,738 rows (18:34 baseline; `merge.py` made deterministic in the sync pass and reproduces SHA-256 `210d5082…`; with the 791 sync-pass overrides `3c51c219…`; with the 796 overrides after D-084 `f0050153…`). 21 circumvention rows "restricted or infeasible" (16 by D-082 (2), 5 IP-reconnect rows by D-084 (1)); 775 rows carry the D-079 note. Workbook recalculated: 0 errors.
> - **Phase 8 (after Board ruling D-084, 2026-11-18):** 2,863 CSV rows; **2,609 prioritised** — R1a 350, R1b 101, R2 649 (+669 held for R2 under D-079; 680 held in all), R3 481, R4 162, R5 25, R5+ 63, Unscheduled 83, legal review 15; P0 446 / P1 1,446 / P2 536 / P3 98 / P4 83 (N-111 P1 R2 by D-083 (1); D-084: five IP-reconnect rows EXCLUDED, N-052 DEFERRED, N-013 → R2a). R1a weak-evidence rows: 17 (CSV, D-084 (4)). FR-001…FR-384 (381 active); NFR 80 IDs (the NFR file said 79; corrected). Tests 1,117 (767 active, 49 HELD, 301 retired); P2–P4 criteria and tests deferred by D-083 (2).
> - **Phases 9–10:** §13.1 trace and Dependency_Map §9/§11 re-run for FR-001…FR-384; roadmap counts synced (R2a 426 / R2b 223 after D-084); R1a freeze conditions F-a…F-d (F-c: 17 rows); GIP C-5 applied by D-084 (3) (N-013 / FR-313 in R2a), C-10 applied to the R5 gate.
> - **Import package:** FEATURE_REGISTRY_import refreshed to 2,738 rows (again after D-084: 5 rows' feasibility; IMPORT_MANIFEST re-hashed); D-079-relabelled traceability kept (+24 records).
> - **Open for the sponsor:** see `UNRESOLVED_QUESTIONS.md`, "Sponsor items open (sync pass)".

## Next exact task (Board ruling D-091 (2026-11-18) final sync — replaces the lists below)

1. Final independent review (Phases 1–10) by a reviewer who wrote none of it: check the D-091 status block above against the CSVs with Python; re-check the six corrected dossiers (third reviewer, IR-05 §7 step 5) and the 8 new rows S-0100…S-0107.
2. Design team: draw the 6 rows in `PROJECT_CONTROL/Screen_Rows_To_Draw.csv`.
3. Re-issue the Phase 11 package (SY-6) with the D-091 counts; every gate stays "provisional, sponsor approval pending".
4. Bring the sponsor list (UNRESOLVED_QUESTIONS.md) and Counsel_Brief.md (34 questions) to the sponsor.
5. Leftovers: SRC registry entries proposed by the dossiers (DSK-004 P-14, DSK-005 P-07, DSK-006 P-04, DSK-221 K1–K17) not registered; TEC-010 is only in the import registry (version 2026.10.26 recorded on ADJ-001).

## Next exact task (sync pass, 2026-11-18 evening — history)

1. Run an independent review of the sync pass (PENDING_TASKS SY-1): check the counts in the status block above against `Feature_Prioritization.csv`, `Functional_Requirements.md`, the test inventory and the master, with Python.
2. ~~PR items SY-2…SY-5~~ — done under Board ruling D-084 (2026-11-18); left over: the RTF-0006 limit in registry staging (SY-3 second half). The independent review (item 1) should cover the D-084 changes too.
3. Re-issue the Phase 11 package (SY-6) with the synced numbers; every gate stays "provisional, sponsor approval pending".
4. Bring the sponsor list in `UNRESOLVED_QUESTIONS.md` ("Sponsor items open (sync pass)") to the sponsor.

Warnings: `/home/claude/work/merge.py` is now deterministic (tie-break on preferred survivors, then ID); before the fix, runs could change which duplicate survived. The master on disk before the sync pass (SHA-256 `d5293cd7…`) did not match the 18:34 baseline used by Phase 8 (4 survivor IDs differed); it was rebuilt.



> **17:47 — D-077:** sponsor said to skip Google developer registration. Release_Strategy, Distribution and the risk register must reflect it at the next pass (install-help page for the advanced flow; updates may fail for users without the flow; limited distribution for testers).

> **Overnight status — 2026-11-18 12:10 (Asia/Aden); superseded by the sync status above (history).** Download-module fast track (D-075, awaiting sponsor). Done as reviewed drafts: Phase 8 requirements (FR-001…FR-381, 2,847 rows prioritised), Phase 9 architecture (19 ADRs), Phase 10 roadmap, dependency map, test plan and 1,099 test cases (805 active; 330/330 P0 criteria designed, none run); final check IR-03 recommends Phases 8–10 APPROVED WITH CONDITIONS (provisional). Spikes S2, S16, X2–X6 run on the server workspace (SPIKES/SUMMARY.md). Board Phase 11 draft: REJECTED — FURTHER RESEARCH REQUIRED, because Phases 1–7 have no project-format deliverables (ten teams stopped at the 09:40 restart, not rerun). Open for the sponsor: 14_FINAL_BOARD_APPROVAL/Final_Board_Approval_Report.md (nine actions), PROJECT_CONTROL/Overnight_Open_Decisions.md (OD-1…OD-8), DEVICE_TESTS/DT-001…004.


> **Status update — 2026-11-18 09:16 (Asia/Aden), sponsor ruling D-073 (history).** All Author's calls approved as recommended; OI-12 answered: business models OUT OF CURRENT SCOPE (D-034.14 rejected); Phase 0 approved (OI-4); **Phase 1 authorised** (OI-5); OI-1 closed (the project continues in the research conversation, no Claude Project needed); OI-2, OI-3, OI-6, OI-7, OI-8, OI-10, OI-11 closed by the same ruling. Pre-authorisation research is being imported under D-074 (`IMPORT_PRE_PHASE1/`). Sponsor's priority for Phase 1: finish the download domain first (Wave 1), then the wider platform. Text below this note is as it stood before the ruling.

## Decisions taken overnight (for sponsor review)

- D-075 (09:30): Phases 2–10 fast-tracked for the download module; Phases 5+ to be re-run on the full baseline later; gates provisional.
- 10:16: ten overnight agents (merge package, Wave 1 discovery, Tier 1 verification, dossiers, engine and Android specs, Red Team, innovation, feasibility) were stopped (system reports "stopped by the user"; it coincided with a workspace restart). Not restarted, per that instruction; the sponsor decides in the morning whether to rerun them.
- D-076 (09:35): sponsor said "do what you and your team recommend": recommended licence, browser, platform and SDK decisions adopted; JVM-only throwaway spikes allowed in SPIKES/ (my reading of the instruction).
- 09:25: four-app merge review applied (originals kept as *_before_review.csv).


## Start-of-session protocol

Read, in order: `MASTER_PROJECT_STATUS.md` → `00_GOVERNANCE/Decision_Log.md` → `MASTER_RESEARCH_INDEX.md` → `PENDING_TASKS.md` → `UNRESOLVED_QUESTIONS.md` → this file. Then read `00_GOVERNANCE/Research_Standards.md` before any research. The mandate is the six directive files in `00_GOVERNANCE/` plus `Sponsor_Chat_Clarifications.md`, read as one. Resume the exact task below. Do not redo completed work unless a reviewer names a specific deficiency.

## Last session: 2026-11-18

- Completed: Phase 0 package through correction round 4; third independent review of the candidate; corrections after that review. Re-check of those corrections by the third reviewer (T-037, section 14 of its report); final corrections and archive (T-039).
- Research performed: none. Code written: none. Phase 1: NOT AUTHORIZED.
- Scope: dedicated security research DEFERRED; payment OUT OF CURRENT SCOPE (Directive Part 6).

## Next exact task

1. **T-028 (sponsor):** create the Claude Project "BEYOND ADM — Universal Digital Platform", open a conversation in it, attach the latest `BEYOND_ADM.zip`, ask to resume.
2. **T-029:** in that conversation, unpack the archive into a new empty folder, then follow `PROJECT_TRANSFER_MANIFEST.md`: write each listed document to the project, read each back, compare its SHA-256 with the manifest, and report every match and mismatch. Nothing is written to the "Pdf Tool" project.
3. **T-030 (sponsor):** rulings on every item in `00_GOVERNANCE/Author_Decisions_for_Approval.md` and on OI-12. Anything not ruled on stays an Author's call.
4. **T-034:** apply the rulings (statuses, undo rejected changes), re-run the checks, rebuild and verify the ZIP.
5. **T-006, T-016 (sponsor):** approval of the Phase 0 package, then separately the Phase 1 authorization. Do not begin discovery on approval of the package alone.

On authorization: run discovery batches 1A–1H then 1X as set out in `00_GOVERNANCE/Research_Execution_Plan.md`. Batch 1I is deferred. Registry entries only; no feature audits in Phase 1.

## Warnings for the next session

- Every row in `APPLICATION_REGISTRY.csv` is an unverified seed copied from the directives.
- Every decision with status "Author's call" is unapproved.
- The second reviewer's report uses the old identifiers (B-0n, R-0n, O-n); it is a historical record (D-057).
- `Phase_0_Report.md` is frozen; the report of record is `Phase_0_Final_Consolidated_Report.md`.
- The working environment may not persist. If `BEYOND_ADM/` is missing, ask the sponsor for the latest `BEYOND_ADM.zip`.
- Superpowers lives in the original workspace only; re-download from github.com/obra/superpowers if needed. Only its non-coding methods apply (D-008).

## Correction log — sync pass (2026-11-18, evening)

| Change | Where |
|---|---|
| Sync status block added at the top with the Phase 8 round-3 numbers and D-078…D-083; older status notes kept as history and marked superseded; "Next exact task (sync pass)" added | Top, new section |

## Correction log — Board ruling D-084 (2026-11-18)

| Change | Where |
|---|---|
| Status block re-synced after D-084 (SY-2…SY-5): prioritised 2,609; R2 649 (R2a 426), R5 25, R5+ 63, legal review 15; P3 98, P4 83; 21 circumvention rows; master SHA-256 `f0050153…ecda965bc` (796 overrides); FRs 381 active and tests 1,117 / 767 active unchanged | Top; next task 2 |

## Correction log — Board ruling D-088 (2026-11-18)

| Change | Basis |
|---|---|
| D-088 status block added at the top; counts after the D-088 pass (master 2,837, QC met with 13 recorded exceptions, baseline 1,248, prioritised 2,683, FRs 383, tests 1,137) | Decision_Log D-088; Quality_Control_Record.md; Feature_Prioritization.md §18 |

## Correction log — Board ruling D-091 (2026-11-18)

| Change | Where |
|---|---|
| D-091 status block added (counts from the CSVs with Python); older blocks are history | top |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| IR7-01 / IR7-04 / IR-08 status block added at the top | top |
| D-091 block brought to current values in place: master SHA-256 `bc829411…996a7a00` → `ba17d035…1a6889cb`; classes A 670 / C 200 / D 950 / F 918 → A 279 / C 255 / D 1,289 / F 915; draft baseline 1,267 → 1,271; unverified findings 1,331 → 1,322; application registry 514 → 630; technology registry 144 added. Old values were current as of 2026-11-18 (D-091). Final_Independent_Review_3.md IR8-04 | D-091 block, Master and Phase 3–4 lines |
| Phase 8 line: tests 1,138 (787 active, 302 retired; as of 2026-11-18) → 1,151 (798 active, 49 HELD, 304 retired; D-093) | D-091 block, Phase 8 line |
