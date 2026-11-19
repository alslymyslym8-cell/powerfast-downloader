# Master Project Status

> **D-093 status — Board ruling D-093 (2026-11-19) applied (Chief Architect with the PR owner and the QA lead; supersedes the test counts below).** Board rulings are under D-076; nothing here is a sponsor approval.
> - **BD-06 §24 coverage check (CP-3):** done — `07_FEASIBILITY/BD06_Safety_Coverage_Check.md` (2026-11-19), COVERED WITH GAPS; fixes F-1…F-14 applied where the files allow (status column of that file); recorded in `07_FEASIBILITY/Phase_7_Signoff.md` §1.
> - **Requirements:** certificate rule per D-093 (1) (R1a "allow this server once"; R2 per-site opt-in with fingerprint); file-name containment is a P0 R1a criterion in FR-246 with release-blocking test TC-01147 (D-093 (2)); F-14 rewording of six later-release criteria to the D-083 (1)/D-085 form; FRs 383 active (unchanged); prioritised rows unchanged (2,690); 10 `essential_safety_24` tags corrected in `Feature_Prioritization.csv`.
> - **Architecture:** System_Architecture §9.2, §9.3 (default extraction limits), §9.5, §13.5; ADR-015 item 3 and Consequences.
> - **Tests:** 1,151 (798 active, 49 HELD, 304 retired); new TC-01139…TC-01151; TC-00266, TC-00275 retired (mis-mapped); NFR-SAF cases split per release (Testing_QA_Plan §6.5); TC-01084 at the R1b exit.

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
> - **Phase 4 master:** `/home/claude/out/baseline_master.csv` 2,738 rows (18:34 baseline; `merge.py` made deterministic in the sync pass and reproduces SHA-256 `210d5082…`; with the 791 sync-pass overrides `3c51c219…`; with the 796 overrides after D-084 `f0050153…`; with the 2,367 overrides of correction round 4 `0ab249c0…`). Correction round 4 (Verifier with PR, 2026-11-18): T0 479 → 473 (A-0225, B-0625, A-0392, C-0209, C-0112 → T1; A-0012 → T2; IR4-04); the 775 rows resting only on the repackaged 1DM+ APK now have status "unverified (repackaged source, D-082)", tier T1 provisional (IR4-03); master status: confirmed 1,758, unverified (repackaged source, D-082) 775, likely 167, unverified 38. 21 circumvention rows "restricted or infeasible" (16 by D-082 (2), 5 IP-reconnect rows by D-084 (1)); 775 rows carry the D-079 note. Workbook recalculated: 0 errors.
> - **Phase 8 (after Correction round 4 (Verifier with PR, 2026-11-18)):** 2,863 CSV rows; **2,609 prioritised** — R1a 346, R1b 100, R2 654 (+669 held for R2 under D-079; 680 held in all), R3 481, R4 162, R5 25, R5+ 63, Unscheduled 83, legal review 15; P0 441 / P1 1,451 / P2 536 / P3 98 / P4 83 (round 4, IR4-04: five T0 rows re-tiered T1 and moved P0 → P1; N-111 P1 R2 by D-083 (1); D-084: five IP-reconnect rows EXCLUDED, N-052 DEFERRED, N-013 → R2a). R1a/R1b weak-evidence rows: 45 (R1a 40, R1b 5), rebuilt from every evidence column (IR4-04; was 17 from `evidence_status` only, D-084 (4)). D-085 applied to B-0608, B-0662, RTF-0006 (IR4-05); TC-00567 rewritten without registration (IR4-06, D-077). Tier 1: 1,217 admissible CONFIRMED of 2,540 records; 1,133 INADMISSIBLE (D-082) (was 2,341 CONFIRMED; IR4-03). FR-001…FR-384 (381 active); NFR 80 IDs (the NFR file said 79; corrected). Tests 1,117 (767 active, 49 HELD, 301 retired); P2–P4 criteria and tests deferred by D-083 (2).
> - **Phases 9–10:** §13.1 trace and Dependency_Map §9/§11 re-run for FR-001…FR-384; roadmap counts synced (R2a 429 / R2b 225 after correction round 4; 426 / 223 after D-084); R1a freeze conditions F-a…F-d (F-c: 45 rows, correction round 4); GIP C-5 applied by D-084 (3) (N-013 / FR-313 in R2a), C-10 applied to the R5 gate.
> - **Import package:** FEATURE_REGISTRY_import refreshed to 2,738 rows (again after D-084: 5 rows' feasibility; IMPORT_MANIFEST re-hashed); D-079-relabelled traceability kept (+24 records).
> - **Open for the sponsor:** see `UNRESOLVED_QUESTIONS.md`, "Sponsor items open (sync pass)".


> **Overnight status — 2026-11-18 12:10 (Asia/Aden); superseded by the sync status above (history).** Download-module fast track (D-075, awaiting sponsor). Done as reviewed drafts: Phase 8 requirements (FR-001…FR-381, 2,847 rows prioritised), Phase 9 architecture (19 ADRs), Phase 10 roadmap, dependency map, test plan and 1,099 test cases (805 active; 330/330 P0 criteria designed, none run); final check IR-03 recommends Phases 8–10 APPROVED WITH CONDITIONS (provisional). Spikes S2, S16, X2–X6 run on the server workspace (SPIKES/SUMMARY.md). Board Phase 11 draft: REJECTED — FURTHER RESEARCH REQUIRED, because Phases 1–7 have no project-format deliverables (ten teams stopped at the 09:40 restart, not rerun). Open for the sponsor: 14_FINAL_BOARD_APPROVAL/Final_Board_Approval_Report.md (nine actions), PROJECT_CONTROL/Overnight_Open_Decisions.md (OD-1…OD-8), DEVICE_TESTS/DT-001…004.


> **Status update — 2026-11-18 09:16 (Asia/Aden), sponsor ruling D-073 (history).** All Author's calls approved as recommended; OI-12 answered: business models OUT OF CURRENT SCOPE (D-034.14 rejected); Phase 0 approved (OI-4); **Phase 1 authorised** (OI-5); OI-1 closed (the project continues in the research conversation, no Claude Project needed); OI-2, OI-3, OI-6, OI-7, OI-8, OI-10, OI-11 closed by the same ruling. Pre-authorisation research is being imported under D-074 (`IMPORT_PRE_PHASE1/`). Sponsor's priority for Phase 1: finish the download domain first (Wave 1), then the wider platform. Text below this note is as it stood before the ruling.


Last updated: 2026-11-18 · Current phase: **0 — Organization and Research Governance (final package, correction round 4)** · Coding: **PROHIBITED** · Phase 1: **NOT AUTHORIZED**

Mandate: Directive Parts 1–6 plus the chat clarifications (D-010, D-031, D-038). Scope: dedicated security research DEFERRED (D-039); payment OUT OF CURRENT SCOPE (D-040).

## Dashboard

| Measure | Value |
|---|---|
| Research performed | None |
| Code written | None |
| Applications registered (seed, unverified) | 26 |
| Applications discovered and sourced | 0 |
| Technologies, formats, protocols, platforms registered | 0 |
| Dossiers accepted | 0 |
| Features in Master Feature Database | 0 |
| Evidence records | 0 |
| External sources registered | 0 (internal charter documents only; see `SOURCE_REGISTRY.csv`) |
| Device testing requests raised | 0 |
| Open items | 11 open (OI-1 to OI-8, OI-10 to OI-12); OI-9 closed |
| Author's decisions awaiting your ruling | Listed one by one in `00_GOVERNANCE/Author_Decisions_for_Approval.md` |

## Phase status

| Phase | Status |
|---|---|
| 0 Organization and Research Governance | Final package assembled; third independent review of this round's changes; awaiting your rulings and approval |
| 1 Competitor and Technology Discovery | Not started — not authorized |
| 2–11 | Not started |

## Task lists

### Completed
- T-001 Create documentation structure
- T-002 Define Board, teams, agent roles (Version 1)
- T-003 Define research standards and ID schemes
- T-004 Create registries and templates
- T-005 Phase 0 report, Version 1
- T-014 Phase 0 reworked for the unified mandate (Version 2)
- T-015 First independent review (16 findings)
- T-021 Sponsor decisions S-1 to S-7 recorded
- T-022 Requirement Traceability Matrix drafted (separate drafting agent)
- T-023 Second independent verification
- T-024 Project Structure Verification Report
- T-025 Research Execution Plan
- T-026 Six-Wave Dependency and Prioritization Plan
- T-027 Phase 0 package Version 3 and verified archive
- T-032 Corrections after the second verification
- T-033 Re-check of those corrections by the second reviewer
- T-035 Correction round 4: Directive Parts 5 and 6 filed; decisions split and presented for approval; security deferred and payment excluded across all documents; per-agent table and evaluation; review map; file locations; evidence method; ID convention; matrix redraft; inventory and transfer manifest
- T-036 Third independent review of round 4 by a fresh agent (`00_GOVERNANCE/Final_Change_Verification_Report.md`): no high findings, 9 medium, 10 low
- T-038 Corrections after the third review (D-059 to D-070)
- T-037 Re-check of the corrections by the third reviewer: of its 19 findings 17 closed and 2 partly closed; one medium issue (matrix lagging the files) and six low
- T-039 Final corrections after the re-check, final matrix pass, regenerated reports and archive

### In progress
None.

### Pending
See `PENDING_TASKS.md`.

### Waiting for the sponsor
- T-028 Create the new Claude Project
- T-030 Rulings on the author's decisions and OI-12
- T-006 Approval of the Phase 0 package
- T-016 Authorization of Phase 1

### Deferred
- T-031 Batch 1I (security), by Directive Part 6

### Rejected
None.

## Correction log — sync pass (2026-11-18, evening)

| Change | Where |
|---|---|
| Sync status block added at the top with the Phase 8 round-3 numbers and D-078…D-083; older status notes kept as history and marked superseded | Top |

## Correction log — Board ruling D-084 (2026-11-18)

| Change | Where |
|---|---|
| Status block re-synced after D-084 (SY-2…SY-5): prioritised 2,609; R2 649 (R2a 426), R5 25, R5+ 63, legal review 15; P3 98, P4 83; 21 circumvention rows; master SHA-256 `f0050153…ecda965bc` (796 overrides); FRs 381 active and tests 1,117 / 767 active unchanged | Top |

## Correction log — Correction round 4 (Verifier with PR, 2026-11-18)

| Change | Where |
|---|---|
| IR4-03…IR4-06 applied: Tier 1 1,217 admissible CONFIRMED / 1,133 INADMISSIBLE; master overrides 796 → 2,367 (SHA-256 `0ab249c0…`; workbook recalculated, 0 errors); T0 473; P0 441, P1 1,451; R1a 346, R1b 100, R2 654 (R2a 429, R2b 225); weak-evidence list 45; D-085 in FR-185, FR-370, B-0608, B-0662, RTF-0006; TC-00567 rewritten (D-077). Prioritised 2,609, FRs 381 active and tests 1,117 / 767 active unchanged | Top |

## Correction log — Board ruling D-088 (2026-11-18)

| Change | Basis |
|---|---|
| D-088 status block added at the top; counts after the D-088 pass (master 2,837, QC met with 13 recorded exceptions, baseline 1,248, prioritised 2,683, FRs 383, tests 1,137) | Decision_Log D-088; Quality_Control_Record.md; Feature_Prioritization.md §18 |

## Correction log — Board ruling D-091 (2026-11-18)

| Change | Where |
|---|---|
| D-091 status block added (counts from the CSVs with Python); older blocks are history | top |

## Correction log — Board ruling D-093 (2026-11-19)

| Change | Where |
|---|---|
| D-093 status block added (test counts from the CSV with Python: 1,151 rows, PLANNED 798, HELD 49, RETIRED 304); older blocks are history | top |


## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| IR7-01 / IR7-04 / IR-08 status block added at the top | top |
| D-091 block brought to current values in place: master SHA-256 `bc829411…996a7a00` → `ba17d035…1a6889cb`; classes A 670 / C 200 / D 950 / F 918 → A 279 / C 255 / D 1,289 / F 915; draft baseline 1,267 → 1,271; unverified findings 1,331 → 1,322; application registry 514 → 630; technology registry 144 added. Old values were current as of 2026-11-18 (D-091). Final_Independent_Review_3.md IR8-04 | D-091 block, Master and Phase 3–4 lines |
| Phase 8 line: tests 1,138 (787 active, 302 retired; as of 2026-11-18) → 1,151 (798 active, 49 HELD, 304 retired; D-093) | D-091 block, Phase 8 line |
