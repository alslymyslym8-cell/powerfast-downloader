# Pending Tasks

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

## Pending after Board ruling D-091 (2026-11-18) (final sync)

| ID | Task | Owner | Status |
|---|---|---|---|
| FS-1 | Final independent review of Phases 1–10 after D-091 (counts, D-091 rows, master overrides, import refresh) | IR (fresh agent) | PENDING |
| FS-2 | Third-reviewer re-check of the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (IR-05 §7 step 5) | IR | PENDING |
| FS-3 | Draw the 6 new user-facing rows (`PROJECT_CONTROL/Screen_Rows_To_Draw.csv`) | Design team (H, M) | PENDING |
| FS-4 | Register the sources the dossiers proposed (DSK-004 P-14, DSK-005 P-07, DSK-006 P-04, DSK-221 K1–K17) in SOURCE_REGISTRY | PM-1 | PENDING |
| FS-5 | Counsel questions C-32 (S-0014, S-0021), C-33 (xdm-core 9.0.9), C-34 (S-0012) with the rest of Counsel_Brief | Sponsor → counsel | WAITING FOR SPONSOR |
| FS-6 | Team P: class of B-0280 player-client selection (ADJ-001 T-Y-08) and Cat-Catch key harvesting / class (c) referrals (DSK-221 T-K-01, T-K-02) — not ruled by D-091 | Team P | PENDING |
| SY-6 | Re-issue the Phase 11 package with the D-091 counts (see below) | Board secretary / PM | PENDING |

## Pending after the sync pass (2026-11-18, evening)

| ID | Task | Owner | Status |
|---|---|---|---|
| SY-1 | Independent review of the sync pass (counts, D-083 application, master overrides, import refresh) | IR (fresh agent) | PENDING |
| SY-2 | GIP C-5: move N-013 commit card and FR-313 from R5 to R2a (roadmap check passed, Development_Roadmap §3.3) | PR | DONE (D-084 (3), 2026-11-18): N-013 R2, roadmap R2a; FR-313 R2 |
| SY-3 | D-083 (1): set N-052 (pre-install malware-judging report) to DEFERRED in Feature_Prioritization.csv; limit RTF-0006 in registry staging to "update signed with the same key" | PR; registry staging | DONE for N-052 (D-084 (2), 2026-11-18): DEFERRED; P3 98, R5+ 63; FR-338 9 rows. The RTF-0006 limit in registry staging is not part of D-084 and stays OPEN |
| SY-4 | Reconcile the R1a weak-evidence count: Feature_Prioritization.md says 24 rows, the CSV `evidence_status` column gives 17 (15 likely, 2 unverified); freeze condition F-c uses the larger list | PR | DONE (D-084 (4), 2026-11-18): 17 rows (15 likely, 2 unverified), the CSV is the source of truth; Feature_Prioritization.md §2.1, §12.2, §13, PRD §7 and F-c corrected (24 had included the 7 R1a innovation rows) |
| SY-5 | D-082 (2) names "IP reconnect to reset per-IP hoster limits" as circumvention, but its five rows (A-0451, A-0452, A-0454, B-0728, B-0730) are class (c) "legal review" in Circumvention_Exclusions.md; the master override was applied to class (a) only | Board / Team P | DONE (D-084 (1), 2026-11-18): the five rows moved to class (a) and EXCLUDED; master overrides appended (796); FR-072/FR-189 refusal rule; plain reconnect after network loss stays a feature |
| SY-6 | Re-issue the Phase 11 package: `14_FINAL_BOARD_APPROVAL/` files date from 11:58 and carry pre-round-3 counts (annotated, not rewritten) | Board secretary / PM | PENDING |
| SY-7 | Full import refresh (sources, stored files, applications) on the 2,738-row master before promotion | PM-1 | DONE (Board ruling D-091 final sync, IMPORT_NOTE §9: full refresh on the 2,845-row master, 2,738 pre-Phase-1 rows; 75 files re-hashed) |
| SY-8 | DT-002 results → release or close the held rows (665 after D-091; 680 at the sync pass); then split R2 if confirmed | Sponsor, then PR/RD | WAITING FOR SPONSOR |



> **Overnight status — 2026-11-18 12:10 (Asia/Aden); superseded by the sync status above (history).** Download-module fast track (D-075, awaiting sponsor). Done as reviewed drafts: Phase 8 requirements (FR-001…FR-381, 2,847 rows prioritised), Phase 9 architecture (19 ADRs), Phase 10 roadmap, dependency map, test plan and 1,099 test cases (805 active; 330/330 P0 criteria designed, none run); final check IR-03 recommends Phases 8–10 APPROVED WITH CONDITIONS (provisional). Spikes S2, S16, X2–X6 run on the server workspace (SPIKES/SUMMARY.md). Board Phase 11 draft: REJECTED — FURTHER RESEARCH REQUIRED, because Phases 1–7 have no project-format deliverables (ten teams stopped at the 09:40 restart, not rerun). Open for the sponsor: 14_FINAL_BOARD_APPROVAL/Final_Board_Approval_Report.md (nine actions), PROJECT_CONTROL/Overnight_Open_Decisions.md (OD-1…OD-8), DEVICE_TESTS/DT-001…004.


## Phase 0 close-out

| ID | Task | Owner | Depends on | Status |
|---|---|---|---|---|
| T-028 | Create Claude Project "BEYOND ADM — Universal Digital Platform", open a conversation in it, attach the latest ZIP | Sponsor | — | WAITING FOR SPONSOR (OI-1) |
| T-029 | Transfer to the new project by `PROJECT_TRANSFER_MANIFEST.md`: write, read back, compare hashes, report | PM-1 | T-028 | PENDING |
| T-030 | Sponsor rules on each author's decision (`00_GOVERNANCE/Author_Decisions_for_Approval.md`; OI-2, OI-3, OI-6, OI-7, OI-8, OI-10, OI-11) and on OI-12 | Sponsor | — | PENDING |
| T-034 | Apply the sponsor's rulings: update decision statuses; undo any rejected change; re-run the consistency checks; rebuild and verify the ZIP | PM-1 | T-030 | PENDING |
| T-006 | Sponsor inspects and approves the completed Phase 0 package (OI-4) | Sponsor | T-034 recommended first | PENDING |
| T-016 | Explicit sponsor authorization to begin Phase 1 (OI-5) | Sponsor | T-006 | PENDING |

## Phase 1 (not authorized)

| ID | Task | Owner | Depends on | Status |
|---|---|---|---|---|
| T-007 | Batch 1A: Android download managers | Team A | T-016 | PENDING |
| T-008 | Batch 1B: desktop download managers and download engines | Teams B, K | T-016 | PENDING |
| T-009 | Batch 1C: browsers; download, extension and content-detection models | Team C, UA-5 | T-016 | PENDING |
| T-011 | Batch 1D: media, file-manager, document, archive, automation, cloud and remote, network-tool and extensibility discovery | Teams E, F, Q, G, L, R, UA-6, UA-8 | T-016 | PENDING |
| T-017 | Batch 1E: protocol clients and libraries, authentication and encryption compatibility, engines, format-identification tools, recovery mechanisms | Team D, UA-2, UA-3, UA-4, UA-7, UA-9 | T-016 | PENDING |
| T-018 | Batch 1F: platform classes for the compatibility matrix | UA-1 | T-016 | PENDING |
| T-019 | Batch 1G: workstation, AI and search, interface references, cross-industry | Teams M, O, H, N | T-016 | PENDING |
| T-020 | Batch 1H: Android platform capabilities, distribution channels, sideloading rules, business-model precedents (business models subject to OI-12) | Teams I, P, UA-10 | T-016 | PENDING |
| T-031 | Batch 1I: security, privacy and file-verification tools | — | — | **DEFERRED** (Directive Part 6, D-044) |
| T-012 | Batch 1X: independent missing-candidate search | Independent reviewer | T-007, T-008, T-009, T-011, T-017, T-018, T-019, T-020 | PENDING |
| T-013 | Board confirms provisional tiers; sponsor approves Tier 1 list | Board, Sponsor | T-012 | PENDING |

## Standing

| ID | Task | Owner | Status |
|---|---|---|---|
| T-010 | Device testing by the sponsor (evidence class B) | Sponsor, on request | AVAILABLE on request (D-025); no request raised yet |

## Device testing requests

None raised. No audit has started.

## Research backlog (items raised by "WHAT HAVE WE MISSED?")

None yet.

## Applications requiring deeper inspection

None yet.

## Correction log — sync pass (2026-11-18, evening)

| Change | Where |
|---|---|
| Sync status block added at the top with the Phase 8 round-3 numbers and D-078…D-083; older status notes kept as history and marked superseded; "Pending after the sync pass" table added | Top, new section |

## Correction log — Board ruling D-084 (2026-11-18)

| Change | Where |
|---|---|
| Status block re-synced after D-084 (SY-2…SY-5): prioritised 2,609; R2 649 (R2a 426), R5 25, R5+ 63, legal review 15; P3 98, P4 83; 21 circumvention rows; master SHA-256 `f0050153…ecda965bc` (796 overrides); FRs 381 active and tests 1,117 / 767 active unchanged | Top; SY-2…SY-5 |

| ID | Task | Owner | Status |
|---|---|---|---|
| D88-1 | Independent re-check (§15, IR4-12) of the D-088 changes: the 99 accepted rows (tiers, PR feasibility readings), the 80 dossier found_in records, the 13 recorded T0 exceptions, the Phase 8 re-prioritisation and the 3 new FRs | Verifier | PENDING |
| D88-2 | DT-001 for the 13 recorded T0 exceptions and C-0142, C-0467 (freeze list W5 / W4) | Sponsor | WAITING FOR SPONSOR |
| D88-3 | DSK-035 Xunlei (desktop) is named by 7 rows (D-088 (4)) but is not in the live application registry (D-088 (6) named only DSK-010, ADJ-001, DSK-029) | Board / PM-1 | OPEN |
| D88-4 | Feasibility of 42 accepted rows is a PR provisional reading (dossiers said NOT INVESTIGATED): Feasibility team to confirm (§17) | Feasibility team | PENDING |
| D88-5 | Dependency_Map §9 rows for FR-385…FR-387 copied from same-category FRs: review; SA §13.1 trace not re-run for the new rows | Chief Architect | PENDING |

## Correction log — Board ruling D-088 (2026-11-18)

| Change | Basis |
|---|---|
| D-088 status block added at the top; counts after the D-088 pass (master 2,837, QC met with 13 recorded exceptions, baseline 1,248, prioritised 2,683, FRs 383, tests 1,137); tasks D88-1…D88-5 added | Decision_Log D-088; Quality_Control_Record.md; Feature_Prioritization.md §18 |

## Correction log — Board ruling D-091 (2026-11-18)

| Change | Where |
|---|---|
| FS-1…FS-6 added; SY-7 DONE; SY-8 held count updated | top tables |
