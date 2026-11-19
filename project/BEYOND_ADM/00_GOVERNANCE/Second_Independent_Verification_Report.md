# Second Independent Verification Report — Phase 0

Date: 2026-11-18 · Task: T-023 · Requested by: Directive Part 4, Part 4
Reviewer: a fresh agent that did not write the Phase 0 documents and did not make the corrections. Same underlying model as the author; brief written by the author (see section 12).

This report does not approve or reject anything. It states what was found in the files.

## 1. Scope and method

**Read in full:** the four directive files; every file in `00_GOVERNANCE/` (17 files), `PROJECT_CONTROL/` (11), `02_INDIVIDUAL_AUDITS/` (template), `03_TECHNICAL_RESEARCH/Universal_Acquisition/` (5) and `04_MASTER_FEATURE_DATABASE/` (4). The traceability CSV (384 rows) was read row by row for 303 rows and checked by script for all 384 (section 9).

**How the archive was inspected:** `unzip -t`; listing; extraction to a fresh temporary folder; recursive `diff` and SHA-256 of all 63 files against `/home/claude/review_copy/BEYOND_ADM/` and against the live folder `/home/claude/BEYOND_ADM/`; file-type census; CSV column counts by script; path-existence check for every path cited in the matrix; keyword searches across all files.

**Other evidence used:** the earlier archive `/home/claude/BEYOND_ADM.zip` (06:50, 31 non-placeholder files) and the helper script `/home/claude/fix_registries.py`, both outside the review candidate, to see part of the pre-correction state; the local copy `/home/claude/vendor/superpowers` (commit hash only); one read-only `project_info` call on the attached Claude Project "Pdf Tool".

**Not checked:** the first reviewer's original output (not in the archive; the 16 findings were taken from the brief); the state of the files before the corrections (only partly visible, see above); the original chat messages behind the three "CH" matrix rows; whether the new Claude Project exists; the content of the Superpowers repository; anything on the web.

**Files I created:** this report and `/home/claude/work/rtm_verified_rows.csv`. Scratch scripts and one extraction were written under `/tmp`, outside the project. Nothing else was edited.

## 2. Archive inspection

| Check | Result |
|---|---|
| `unzip -t BEYOND_ADM_review_candidate.zip` | No errors |
| Files in archive | 63 (38 with content, 25 `.gitkeep`) |
| Archive vs `review_copy` | Identical: recursive diff clean; SHA-256 list of all 63 files identical |
| Archive vs live folder (before this report was added) | Identical |
| File types | 23 `.md`, 11 `.csv`, 4 `.txt`, 25 `.gitkeep`; nothing else |
| `.gitkeep` files | All 0 bytes |
| CSV column counts | Consistent in all 11 files; counts match `Project_Structure_Verification_Report.md` §4 |
| Data rows | APPLICATION_REGISTRY 26, SOURCE_REGISTRY 4, matrix 384, all other CSVs 0 |

Unexpected: nothing inside the archive. Outside it, in `/home/claude/`: `fix_registries.py` and four files in `work/` (three Python helper scripts, one Markdown fragment). They edit registries and generate reports; they are not application code and are not in the archive.

Known state confirmed, nothing further hidden behind it: `SECOND_REVIEW_SUMMARY_PLACEHOLDER` occurs once (`Phase_0_Report.md` line 296); this report was absent; T-023 and T-027 are "In progress" in `MASTER_PROJECT_STATUS.md`.

## 3. Verification of the 16 findings

**F1 — Part 1 §2: per-agent deliverables, reporting line and evaluation criteria missing for specialists.**
- Claimed correction: "Fixed in `Agent_Assignments.md`".
- Found: one blanket paragraph (line 19) gives every specialist the same deliverable, reporting line, evidence duty and evaluation criteria. No per-agent entries. `ADV-1` sits in the specialist table, where "reports to its team's Lead Analyst" has no meaning. `UA-0` and `ADV-1` have no evaluation criteria. Cross-cutting agents (lines 88–103) have deliverable, evaluation and reporting line but no evidence duty. Nothing says who evaluates.
- Evidence: `Agent_Assignments.md` lines 19, 57, 84, 88–103.
- Result: **PARTIALLY VERIFIED**
- Remaining action: per-agent (or at least per-team) deliverables and evaluation criteria; evidence duty for cross-cutting agents; criteria for UA-0 and ADV-1.

**F2 — Part 3 §5: Teams D, E, CB, RT, IN lack deliverables and review criteria; no architecture team; no owner for Phases 7–10.**
- Claimed correction: "Fixed in `Team_Registry.md`; four teams added for Phases 7–10".
- Found: D and E have rows with deliverables (lines 20–21). CB, RT, IN have deliverables and review criteria (lines 86–88). FS, PR, AR, RD own Phases 7–10 (lines 89–92); AR is the architecture team. D and E have no review criteria of their own: all lettered and UA teams share one sentence pointing to Research_Standards §10 (line 5). FS, PR, AR, RD have one agent each and rest on D-022, an author's call not yet accepted.
- Evidence: `Team_Registry.md` lines 5, 20–21, 84–92; `Decision_Log.md` D-022.
- Result: **PARTIALLY VERIFIED**
- Remaining action: review criteria per team for A–R and UA-1 to UA-10, or an explicit sponsor acceptance of the generic rule.

**F3 — Team N reviewed by the Red Team (Phase 5) though N runs in Phase 1; Team P has no cross-team reviewer.**
- Claimed correction: "N reviewed by Team M, P by Team J".
- Found: N → Team M (line 19); P → "Team J, then Independent Reviewer R-03" (line 80).
- Result: **VERIFIED**
- Remaining action: none. (M and N run in the same batch 1G; M now reviews both H and N while H reviews M. See C-24.)

**F4 — F-4 and F-5 duplicate Q-1, Q-4, Q-5; Teams F and Q review each other.**
- Claimed correction: "Removed from Team F".
- Found: F-4 and F-5 are gone; Team F has only F-1; Team F's scope no longer lists archives, documents or conversion. F is still reviewed by Q and Q by F (`Team_Registry.md` lines 14, 18). The review record does not mention this half of the finding.
- Result: **PARTIALLY VERIFIED**
- Remaining action: change one of the two reviewers, or record a decision that mutual review is accepted.

**F5 — D-006 requires one registry entry per platform; BRW-001 to BRW-005 were combined rows.**
- Claimed correction: "One row per platform; seed registry now 26 rows".
- Found: BRW-001 to BRW-010, one platform each; 26 data rows.
- Evidence: `APPLICATION_REGISTRY.csv` lines 18–27.
- Result: **VERIFIED**
- Remaining action: none for the finding. The split renumbered existing IDs (C-17).

**F6 — BATCH_PROGRESS stale; checklist six steps instead of nine.**
- Claimed correction: "Fixed".
- Found: batches 1A–1H and 1R with 1D = E, F, Q, G, L, R, identical in `BATCH_PROGRESS.md`, `PENDING_TASKS.md` and `Research_Execution_Plan.md` §3. Checklist has ten steps and includes source registry, unresolved questions, new requirements, and WHAT HAVE WE MISSED.
- Result: **VERIFIED**
- Remaining action: none. (1R scope wording differs slightly, C-20.)

**F7 — Part 3 missing from source registry and index; index omits UA and 04 templates; governance files marked "Final".**
- Claimed correction: "Fixed".
- Found: SRC-00003 present; index lists all four directives, all UA and 04 templates; no file is marked "Final" in the index. Index accounts for all 38 content files plus this report.
- Result: **VERIFIED**
- Remaining action: none.

**F8 — Board file says the CRO owns "teams A–L".**
- Claimed correction: "All research teams".
- Found: B-04 owns "all research teams and the Universal Acquisition Division" (`Board_of_Directors.md` line 12). "A–L" appears nowhere except the review record.
- Result: **VERIFIED**
- Remaining action: none.

**F9 — Three gate outcomes only for Phase 11; no deliverables per phase.**
- Claimed correction: "Fixed in `Board_of_Directors.md`, report §12, `Deliverables_Map.md`".
- Found: Board decision rule covers "every phase gate (0 through 11)" (line 54); report §12 closing paragraph; `Deliverables_Map.md` "Deliverables by phase" table.
- Result: **VERIFIED**
- Remaining action: none.

**F10 — 23 final deliverables and the gate package have no owner or folder; Risk Register and Executive Report have no home.**
- Claimed correction: "`Deliverables_Map.md`".
- Found: all 23 have owner, phase and location; all 15 gate-package items are covered; Risk Register at `07_FEASIBILITY/Risk_Register.md`, Executive Report at `14_FINAL_BOARD_APPROVAL/`.
- Result: **VERIFIED**
- Remaining action: none for the finding. Ownership conflicts with the Team Registry are in C-13; several team deliverables still have no location (section 7, item 9).

**F11 — Dossier template has no per-screen or per-setting checklist; "Tier 2 standard audit" undefined.**
- Claimed correction: "Screen and setting inventory added; tiers set order only, never depth".
- Found: template has a "Screen and setting inventory" table (lines 26–31). "Tier 2 standard audit" is gone; report §7.5 gives Tier 2 a full-depth audit; D-020 records the rule. Tier 3 applications receive no audit at all, which is a scope decision awaiting the sponsor (O-2).
- Result: **VERIFIED**
- Remaining action: none for the finding. Research_Standards §5 and §10 do not mention the inventory, so its absence is not a rejection criterion.

**F12 — Phase 4 exit requires Red Team completion though Phase 5 follows it.**
- Claimed correction: "Phase 4 issues a draft baseline; formal approval follows Phase 5".
- Found: report §12 rows 4 and 5; `Deliverables_Map.md` row 6; `Six_Wave_Plan.md` §6.
- Result: **VERIFIED**
- Remaining action: none. Rests on D-022 (awaiting sponsor). `Minimum_Baseline.md` wording not updated (C-22).

**F13 — T-012 depends on a range including T-010 and itself.**
- Claimed correction: "Fixed".
- Found: T-012 depends on T-007, T-008, T-009, T-011, T-017, T-018, T-019, T-020.
- Result: **VERIFIED**
- Remaining action: none.

**F14 — Feature_Matrix.csv has no BRW columns.**
- Claimed correction: "Fixed".
- Found: header has BRW-001 to BRW-010; its 26 application columns equal the 26 registry IDs.
- Result: **VERIFIED**
- Remaining action: none.

**F15 — D-009 "In force" stating Play policy is not binding.**
- Claimed correction: "Marked as under revision pending S-1".
- Found: D-009 is now "Superseded by D-012"; D-012 carries the sponsor's S-1 ruling. The "not a binding constraint" text is gone from every file. The review record's wording is out of date. D-009's original text was replaced, not kept (the 06:50 archive still shows it).
- Result: **VERIFIED**
- Remaining action: update the disposition text in the review record.

**F16 — T-015 marked complete with no review record.**
- Claimed correction: "This file".
- Found: `Phase_0_Review_Record.md` exists and lists 16 findings. It is the author's paraphrase; the reviewer's own output is not in the archive, and the paraphrase drops parts of findings 2, 4, 6, 7 and 10. Its last paragraph stated the second review's outcome before the review existed (C-03).
- Result: **VERIFIED**
- Remaining action: file the first reviewer's findings verbatim; correct the last paragraph.

## 4. Summary count

| Result | Count | Findings |
|---|---|---|
| VERIFIED | 13 | 3, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16 |
| PARTIALLY VERIFIED | 3 | 1, 2, 4 |
| NOT VERIFIED | 0 | — |

## 5. Consistency findings

| # | Sev. | Finding | Location |
|---|---|---|---|
| C-01 | HIGH | The traceability matrix describes an earlier state of the package in 21 rows, and the generated summary repeats it. Examples: says the summary file "does not exist" (it does, and says so about itself); says Team R is "in no wave and no Phase 1 batch" and "outside any table" (it is in Wave 4, batch 1D, and a registry table); says D-032 is "not among the open sponsor items" (O-6 exists); says the structure report states 15 files (it states 17); says "five open sponsor items" (six). Full list in `rtm_verified_rows.csv` | `REQUIREMENT_TRACEABILITY_MATRIX.csv` column `remaining_gaps`; `Requirement_Traceability_Matrix.md` lines 75, 85, 101, 108, 110, 111, 114, 115, 119, 122, 125 |
| C-02 | HIGH | Phase 1 batches do not cover every team or domain. No batch includes Teams D, H, J, K or UA-4, UA-5, UA-6, UA-8, UA-9, UA-10. Security (strategic domain 11) has no discovery batch; Team I appears only for sideloading rules. `Six_Wave_Plan.md` §5.1 states "Phase 1 discovery covers all domains"; S-3 requires a sweep "covering all product domains" | `Research_Execution_Plan.md` §3; `BATCH_PROGRESS.md`; `PENDING_TASKS.md`; `Six_Wave_Plan.md` §5 |
| C-03 | MEDIUM | Outcomes stated before they happened: review record said the second reviewer "has since verified each of the 16 findings and each claimed correction"; `Deliverables_Map.md` package item 14 says "`BEYOND_ADM.zip` (delivered)" | `Phase_0_Review_Record.md` line 47; `Deliverables_Map.md` package table row 14 |
| C-04 | MEDIUM | Seven decisions carry status "Author's call" (D-004, D-006, D-018, D-020, D-021, D-022, D-032), defined as "not yet explicitly approved". Only three are open sponsor items (O-2, O-3, O-6). The report says "Two decisions were my own calls … (a third…)" | `Decision_Log.md`; `UNRESOLVED_QUESTIONS.md`; `Phase_0_Report.md` open item 2 |
| C-05 | MEDIUM | Stopping rule and plan disagree. Research_Standards §9a pauses a category only after two successive passes add no Tier 1 or Tier 2 candidate. The execution plan gives each batch exactly two passes and pauses after pass 2. Tier criteria are applied during discovery and Phase 1 verification ("every Tier 1 candidate"), but tiers are ranked only at T-013, after all discovery | `Research_Standards.md` §9a; `Research_Execution_Plan.md` §3, §4 step 4, §5; `Phase_0_Report.md` §7.4, §7.5; `PENDING_TASKS.md` T-012, T-013 |
| C-06 | MEDIUM | Identifier collisions. Team B agents B-1, B-4, B-5 against Board seats B-01, B-04, B-05 in the same file. Team O agents O-1, O-4, O-5 are the same strings as open sponsor items O-1, O-4, O-5. Batch "1R" against Team R. No scheme in Research_Standards §4 for agents, open items, requirement IDs, sponsor decisions or device requests (`DT-###`) | `Agent_Assignments.md`; `Board_of_Directors.md`; `UNRESOLVED_QUESTIONS.md`; `Research_Standards.md` §4; `Device_Testing_Request_Template.md` |
| C-07 | MEDIUM | Team R is not integrated into the agent file: the standard-roles sentence reads "A–Q and UA-1 to UA-10"; R-T2 and R-T3 are undefined; R agents and H-5 sit under the heading "approved by sponsor, D-013 and D-014", though Team R is author's call D-032 | `Agent_Assignments.md` lines 7, 53, 81–83 |
| C-08 | MEDIUM | `All_Features.md` record format does not match the registry header. It lacks `channel_restrictions` (the S-1 field), `implementation_class`, `development_complexity` and `evidence_class`, and lists the six implementation-class values under "Android feasibility" | `04_MASTER_FEATURE_DATABASE/All_Features.md` lines 9–28; `FEATURE_REGISTRY.csv` header |
| C-09 | MEDIUM | The discovery record in report §7.3 requires maintenance status and a relevance note; `APPLICATION_REGISTRY.csv` has no maintenance column. Tier 2 and Tier 3 criteria depend on maintenance status | `Phase_0_Report.md` §7.3, §7.5; `APPLICATION_REGISTRY.csv` header |
| C-10 | MEDIUM | B-09 rejects a feature that "ignores platform limits, permissions or store policy". Under S-1 a store's policy is a channel restriction to record, not a reason to reject. No file reconciles the two | `Board_of_Directors.md` line 17; `Research_Standards.md` §12 |
| C-11 | MEDIUM | Report §7.5 sends protocols, formats and platform classes to `TECHNOLOGY_REGISTRY.csv` in Phase 1. Research_Standards §4 gives them `PRT-`, `FMT-` and `WEB-` IDs, which belong to the Universal Acquisition matrices filled in Phase 2. Which ID a Phase 1 entry receives, and how the two map, is not stated | `Phase_0_Report.md` §7.5; `Research_Standards.md` §4; `TECHNOLOGY_REGISTRY.csv` |
| C-12 | MEDIUM | The mandate is defined as Parts 1–4 "plus the chat clarifications listed in the traceability matrix". The chat clarifications exist only as short quotes in three matrix rows. They are not filed as text and not in the source registry, against D-003's own rationale | `Phase_0_Report.md` line 6; `Decision_Log.md` D-003, D-031; `SOURCE_REGISTRY.csv` |
| C-13 | MEDIUM | Owner conflicts. Risk Register: owner FS, "opened at 5", but FS forms at Phase 7. UI/UX Specification: "Team H, Team M" in the map, PR "with Teams H and M" in the registry. Threat model: Team J and CISO in the map, AR "with Team J" in the registry | `Deliverables_Map.md` rows 16, 18, 21; `Team_Registry.md` lines 89–91; `Agent_Assignments.md` FS-1 |
| C-14 | MEDIUM | Research_Standards §17 says priority and implementation class are assigned "in Phase 8, never earlier". The Phase 4 baseline rule needs "legally and technically achievable on Android", the feature matrix has `requires_infrastructure` and `infeasible` flags filled in Phases 3–4, and FS-1 classifies every feature in Phase 7 | `Research_Standards.md` §17; `Minimum_Baseline.md` baseline rule; `Feature_Matrix.csv`; `Agent_Assignments.md` FS-1 |
| C-15 | LOW | Report §3 places Teams D and E in no division; the registry lists them in the Application Audit Division. Report §3 gives Team R no division; the registry puts it in Platform and Engineering | `Phase_0_Report.md` §3; `Team_Registry.md` |
| C-16 | LOW | Report §11 wave table differs from the Six-Wave Plan: Wave 4 lacks network tools, power-user configuration and plugins (Team R); Wave 5 lacks Team H; neither Wave 6 list includes cybersecurity tools, which are in Team N's scope | `Phase_0_Report.md` §11; `Six_Wave_Plan.md` §1; `Team_Registry.md` line 19 |
| C-17 | LOW | The browser split regenerated BRW-001 to BRW-010, so BRW-002 to BRW-005 changed meaning. Research_Standards §4 says IDs are "permanent, never reused" | `/home/claude/fix_registries.py` (outside archive); `APPLICATION_REGISTRY.csv` |
| C-18 | LOW | Structure report gives its own size as 7,360 bytes; the file is 7,513. Its counts (17 files in `00_GOVERNANCE`, 38 in total) are wrong once this report is added (18 and 39) | `Project_Structure_Verification_Report.md` §1, §3, §6 |
| C-19 | LOW | Decision log: D-023 status "Recorded" is not in the status vocabulary; D-010 still says "Parts 1–3" (D-031 says 1–4); D-009's original text was overwritten; D-032 bundles four unrelated changes; no entry records the second verification | `Decision_Log.md` |
| C-20 | LOW | Batch 1R is "missing-candidate search and tier ranking" in `BATCH_PROGRESS.md`, search only in T-012 and the execution plan; ranking is the Board's task T-013 | `BATCH_PROGRESS.md` line 16; `PENDING_TASKS.md` |
| C-21 | LOW | The UA README says every matrix row "carries an evidence ID"; none of the four templates has an evidence-ID column (only `source_ids`) | `Universal_Acquisition/README.md` line 20; the four CSV headers |
| C-22 | LOW | `Minimum_Baseline.md` says the baseline is "produced in Phase 4" and cannot be approved before the gate is met; it does not reflect the draft-then-Phase-5 arrangement | `Minimum_Baseline.md` line 3 |
| C-23 | LOW | Report §7.4 keeps the older rule wording ("two successive independent searches using different channels") beside the newer one | `Phase_0_Report.md` §7.4; `Research_Standards.md` §9a |
| C-24 | LOW | Six pairs of teams review each other: A↔B, C↔G, F↔Q, H↔M, D↔K, UA-3↔UA-7 (UA-3 is staffed by D and UA-7 by K, so D and K meet twice) | `Team_Registry.md` |
| C-25 | LOW | Seed rows are labelled "named in directive" but carry details the directives do not give: browser platform variants such as "Microsoft Edge (Android)", "Opera (Android)", "Brave (Android)"; category "Download engine" for aria2 | `APPLICATION_REGISTRY.csv` lines 16, 18–27 |
| C-26 | LOW | Open-item lists differ: four in the report, six in `UNRESOLVED_QUESTIONS.md`, four preconditions in the execution plan. `Team_Registry.md` is titled "final for Phase 0" while five teams rest on unaccepted author's calls | `Phase_0_Report.md` lines 26–31; `UNRESOLVED_QUESTIONS.md`; `Research_Execution_Plan.md` §1; `Team_Registry.md` line 1 |

Totals: HIGH 2 · MEDIUM 12 · LOW 12.

Checked and found consistent: decision numbers D-001 to D-032 (no gaps, no duplicates; every cited number exists); task IDs T-001 to T-030 (every ID has exactly one state across the status and pending files; dependencies resolve); S-1 to S-7 mapping to decisions, identical in the report, the decision log and `UNRESOLVED_QUESTIONS.md`; team letters A–R and UA-1 to UA-10 (every team in the registry appears in a wave or a track); counts quoted in the status file (26 applications, 4 internal sources, 384 requirements, 6 open items); matrix totals in the summary (73 / 181 / 126 / 0 / 4) against the CSV; phase names; folder and file counts in the structure report against the review candidate.

## 6. New issues introduced by the corrections and later additions

1. **Team R (D-032)** was added to the registry, the wave plan and the batch lists, but not fully to `Agent_Assignments.md` (C-07), report §3 and §11 (C-15, C-16), or the matrix text (C-01).
2. **The traceability matrix was not regenerated** after the files it describes changed (C-01). Its statuses are mostly right; its gap text is not.
3. **Browser split** reused identifiers (C-17) and wrote unverified platform variants into rows labelled as directive seeds (C-25).
4. **Review record** was edited to state the second review's outcome in advance (C-03).
5. **Research_Standards §17** fixes classification "never earlier" than Phase 8, in conflict with Phases 4 and 7 (C-14).
6. **Research_Execution_Plan §3–5** does not implement the stopping rule it cites (C-05) and leaves teams without a Phase 1 batch (C-02).
7. **Research_Execution_Plan §1** lets the sponsor waive the new-project precondition. That is disclosed, but if waived the ZIP stays the only durable copy, which S-5 rules out.
8. **Deliverables_Map** introduced owner conflicts with the registry (C-13) and does not say which gate receives the Part 2 §23 package: that package includes requirements, architecture and roadmap, so it cannot be the Phase 5 baseline approval.
9. **Decision log** overwrote D-009 instead of preserving it (C-19).
10. **Device_Testing_Request_Template** uses `DT-###`, an ID scheme not in Research_Standards §4 (C-06). Otherwise no issue found in it.
11. **Six_Wave_Plan**: no internal contradiction found. §5.1 depends on C-02.

## 7. Missing or weakened requirements

1. **Part 3 final principles** — the ten principles are not written in any project file.
2. **Part 2 §25** — "do not … silently relax requirements" is not a rule anywhere.
3. **Part 1 final directive** — "completeness, technical accuracy and product quality take precedence over speed" is not a rule anywhere.
4. **Part 1 §2, Part 3 §5** — per-agent and per-team criteria are generic (F1, F2).
5. **Part 3 preamble ("do not discard, simplify")** — team scopes in `Team_Registry.md` are shortened against Part 1 §4. Not named in any team's scope: large-file handling, file integrity verification, file organization (Team F); conditional downloads, batch URL processing, browser-to-app transfer, notifications, background processing, failure recovery (Team G); speed indicators, floating controls, landscape layouts (Team H); battery optimization, external storage, Wi-Fi and mobile data, multitasking (Team I); certificate validation, phishing protection (Team J); download history synchronization, remote queues, secure APIs (Team L). The registry calls each scope "a starting list", which does not replace the sponsor's list.
6. **Part 3 §4** — no file maps the 17 industries to owning teams.
7. **Part 3 §2** — no team owns research into the audience groups; several named groups (teachers, academics, entrepreneurs, remote workers, media professionals) are absent from report §1.
8. **Part 4 Part 3 C step 7, Part 3 §8 step 7** — no file is designated for "newly discovered requirements".
9. **Part 2 §19** — no place or method to "preserve original evidence" (page captures, sponsor screenshots). Deliverables with no file location: workstation paper, "still needs a computer" inventory, native-versus-server paper, automation inventory, opportunity notes, coverage reports, Team R deliverables, file-identification design (Part 3 §3 B), answers to Red Team objections.
10. **Part 4 Part 6** — "entire product domains" is not in the list the WHAT HAVE WE MISSED section must cover (Research_Standards §9).
11. **Part 4 Part 3 A** — "release history" and "developer documentation" are not lines of the audit checklist; release history appears only as "features documented only in release notes".
12. **Part 4 Part 7, "explain every unresolved issue and every limitation"** — the report's open items omit four author's calls (C-04), the difference between "use the Superpowers plugin" and following it by hand (stated in §13, not raised as an open item), and the 303 matrix rows that record a gap.
13. **Part 4 Part 5** — the matrix exists and covers all four parts. In about 110 keyword probes of the directives I found no substantive requirement without a row. Three sentences are covered only inside merged rows: Part 4 Part 2 §1 "Do not limit the product vision to conventional download manager functionality"; Part 1 §4 Team F "transform the download manager into an intelligent file management environment"; Part 1 §7 "New Product Concepts". No row is INDEPENDENTLY VERIFIED.
14. **Part 4 Part 7 package** — items 1–3 and 5–13 present. Item 1 holds a placeholder. Item 4 is this report. Item 10 goes out of date when this report is added. Item 14 not built.

## 8. Conditions on S-1 to S-7

| # | Implemented where | Result |
|---|---|---|
| S-1 | D-012; Research_Standards §12; `channel_restrictions` in `FEATURE_REGISTRY.csv`; Team P scope; batch 1H; report §12 Phase 7 exit | All five conditions written. Gaps: `All_Features.md` lacks the field (C-08); B-09 rejection trigger conflicts (C-10) |
| S-2 | D-024; Research_Standards §13; nine licence columns in `TECHNOLOGY_REGISTRY.csv`; Team P scope | All conditions written. Gap: the seven business models have no named deliverable and no agent (P-1, P-4, P-5 do not cover them) |
| S-3 | D-016; `Six_Wave_Plan.md` §1, §2, §4, §5 | Waves, priority and parallel tracks written. Gap: the "broad sweep covering all product domains" is not met by the Phase 1 batch list (C-02) |
| S-4 | D-025; `Device_Testing_Request_Template.md` (all six fields); Research_Standards §14 | Implemented. No request raised |
| S-5 | D-026; O-1; T-028, T-029; Research_Standards §9 step 9; `Research_Execution_Plan.md` §2 | Not implemented: project not created (blocked on sponsor, disclosed). "Pdf Tool" confirmed empty (0 documents, 0 files). Per-batch save, update, ZIP and verify steps are written. Until the project exists the ZIP is the only durable copy |
| S-6 | D-013, D-014, D-015; `Team_Registry.md`; `Board_of_Directors.md` ADV-1; `Universal_Acquisition/` folder | Implemented. New-team rule used once (Team R, D-032, awaiting sponsor) |
| S-7 | D-017; Research_Standards §9a; `Research_Execution_Plan.md` §3, §5 | All five conditions written in §9a. Gaps: the plan does not carry out the rule (C-05); "category" is undefined and coverage reports have no template or location; no coverage threshold, only counts |

## 9. Traceability matrix check

Mechanical, all 384 rows: unique IDs; 11 columns throughout; totals equal the summary; every path cited by a DOCUMENTED or PROCESS ESTABLISHED row exists, except one (RTM-P1-10-05).

Read and compared with the cited files: **303 rows** — all 73 DOCUMENTED, all 181 PROCESS ESTABLISHED, all 4 BLOCKED, and 45 PLANNED (all remaining GOVERNANCE and Part 4 rows plus a sample). For Part 1–3 PROCESS ESTABLISHED rows I checked status and location; I read their gap text only in part.

| Result | Rows |
|---|---|
| CONFIRMED | 273 |
| DISPUTED | 30 |

Disputed, status wrong or overstated (8):

| Row | Stated | Judgement |
|---|---|---|
| RTM-P1-FD-02 | PROCESS ESTABLISHED | No rule is written; the cited locations do not state it. NOT STARTED |
| RTM-P3-FP-01 | PROCESS ESTABLISHED | No file lists the ten principles. NOT STARTED |
| RTM-P2-25-03 | PROCESS ESTABLISHED | No rule against silent relaxation. NOT STARTED for that half |
| RTM-P1-01-04 | PROCESS ESTABLISHED | Implied only; not written |
| RTM-P1-02-02 | DOCUMENTED | Requirement only partly met (F1) |
| RTM-P3-05-02 | DOCUMENTED | Requirement only partly met (F2) |
| RTM-P3-18-17 | DOCUMENTED | Four author's calls not raised for approval |
| RTM-P4-PT7-15 | DOCUMENTED | Not every unresolved issue is explained |

Disputed, location wrong (1): RTM-P1-10-05 cites `09_SYSTEM_ARCHITECTURE/ADR/`, which does not exist.

Disputed, gap text false against the current files, status acceptable (21): RTM-P1-09-02, P1-12-01, P1-13-24, P1-13-25, P2-19-09, P2-19-16, P2-22-02, P2-24-07, P3-18-15, P4-S3-04, P4-S6-05, P4-PT2-06, P4-PT5-01, P4-PT7-01, P4-PT7-02, P4-PT7-05, P4-PT7-06, P4-PT7-10, P4-PT7-13, P4-FA-03, P4-FA-05.

Structural point: the matrix defines DOCUMENTED as "content that actually exists in a file now". A requirement that is only partly met can therefore count as DOCUMENTED. The total of 73 should not be read as 73 requirements met.

Row-by-row results: `/home/claude/work/rtm_verified_rows.csv`.

## 10. Hard-rule check

**Code, build files, production project:** none. The archive holds only `.md`, `.csv`, `.txt` and empty `.gitkeep` files. No code blocks in any Markdown file. Helper scripts outside the archive are registry and report utilities.

**Findings or feature claims without evidence:** no feature database rows, no dossiers, no evidence records exist, so no research finding is presented. Unsourced statements about real products do appear in planning text:
- `Agent_Assignments.md` specialist focus lines: "JDownloader 2 plugin and link-crawler system", "aria2 and engines embedded by other products", "Firefox (Gecko)", "Chromium-family download pipeline", "1DM family".
- `Phase_0_Report.md` §15 item 2: "Rules for apps installed outside Google Play have been changing" (the section is labelled as leads, not findings).
- Seed registry details beyond the directives (C-25).

These are scope descriptions, not audit results, but Research_Standards §1 rule 2 allows memory only as a pointer. They should be marked as unverified.

**Claims of work not done:** C-03 (review record, "delivered" archive). `MASTER_RESEARCH_INDEX.md` and report §14 listed this report as "Written by the second reviewer" before it existed (known state). Every file states that no research has been performed; I found nothing that contradicts that. D-008 says Superpowers methods were adopted; no file shows which method was applied to which step, and I did not check it.

## 11. Remaining actions

1. Regenerate the traceability matrix against the final files: correct the 21 stale gap texts, the 8 statuses and 1 location; set `verification_status` from `rtm_verified_rows.csv`; regenerate the summary. — `PROJECT_CONTROL/REQUIREMENT_TRACEABILITY_MATRIX.csv`, `00_GOVERNANCE/Requirement_Traceability_Matrix.md`
2. Give every team and domain a Phase 1 batch (at least security: J and UA-4; also D, H, K, UA-5, UA-6, UA-8, UA-9, UA-10), or state which existing batch covers each. — `Research_Execution_Plan.md` §3, `BATCH_PROGRESS.md`, `PENDING_TASKS.md`, `Six_Wave_Plan.md` §5
3. Make the execution plan carry out the stopping rule, and settle when tiers are assigned. — `Research_Standards.md` §9a, `Research_Execution_Plan.md` §3–5, `Phase_0_Report.md` §7.4–7.5
4. Replace the placeholder with the actual results (13 / 3 / 0 and the open actions); correct the review record's last paragraph and finding-15 disposition; remove "(delivered)". — `Phase_0_Report.md`, `Phase_0_Review_Record.md`, `Deliverables_Map.md`
5. Raise D-004, D-006, D-018 and D-021 as open sponsor items, and the Superpowers plugin difference; correct the report's count of author's calls. — `UNRESOLVED_QUESTIONS.md`, `Phase_0_Report.md`, `MASTER_PROJECT_STATUS.md`
6. Complete the agent file: per-agent deliverables and evaluation, evidence duty for cross-cutting agents, Team R standard roles, correct heading for R and H-5, non-colliding agent IDs for Teams B and O. — `Agent_Assignments.md`
7. Add review criteria per team; resolve F↔Q; restore the dropped Part 1 §4 scope items; map the 17 industries to teams. — `Team_Registry.md`
8. Bring S-1 through to every feature file and remove the conflict with B-09. — `04_MASTER_FEATURE_DATABASE/All_Features.md`, `Board_of_Directors.md`
9. Add to the standards: the ten final principles; no silent relaxation; completeness over speed; "entire product domains"; a register for new requirements; an evidence store; the screen inventory as a rejection criterion; ID schemes for agents, open items and device requests; fix §17 timing. — `Research_Standards.md`
10. Add maintenance status and relevance to the application registry; state which ID protocols, formats and platform classes get in Phase 1; mark unverified seed details. — `PROJECT_CONTROL/APPLICATION_REGISTRY.csv`, `Research_Standards.md` §4, `Phase_0_Report.md` §7.5
11. File the chat clarifications verbatim and register them as sources; file the first reviewer's findings verbatim. — `00_GOVERNANCE/`, `PROJECT_CONTROL/SOURCE_REGISTRY.csv`
12. Resolve owner conflicts, add missing locations, and name the gate that receives the Part 2 §23 package. — `Deliverables_Map.md`, `Team_Registry.md`
13. Align report §3 and §11 with the registry and wave plan; drop the old wording in §7.4. — `Phase_0_Report.md`
14. Decision log: restore D-009's original text as superseded; use the status vocabulary for D-023; amend D-010; record the second verification. — `Decision_Log.md`
15. Minor: UA README evidence-ID sentence; `Minimum_Baseline.md` wording; `BATCH_PROGRESS.md` 1R scope. — those three files
16. Last: regenerate the structure report from the final folder, rebuild the ZIP, test it and compare file counts. — `Project_Structure_Verification_Report.md`, `MASTER_RESEARCH_INDEX.md`, final archive
17. Sponsor only: create the Claude Project (T-028); rule on the author's calls. — outside the folder

## 12. Limits of this review

- I run on the same underlying model as the author. Shared blind spots are likely.
- The author wrote my brief, chose what I was pointed to, and supplied the "verbatim" 16 findings. I could not compare them with the first reviewer's own output.
- One reviewer, one pass, one session.
- I could not see the files as they were before the corrections, except through one earlier archive that already contained most corrections. For most findings I verified the present state, not the change.
- I checked 303 of 384 matrix rows. The other 81 are PLANNED future-deliverable rows, checked only by script for path existence. For 141 rows I read the gap text only in part.
- My check for missing requirements was a sample, not a line-by-line reading of the directives against the matrix.
- Severity ratings and the VERIFIED / PARTIALLY VERIFIED line are my judgement. A stricter reader could rate F10, F11 or F16 as partial.
- I did not verify claims about the author's tools, the chat history, the Superpowers repository content, or the non-existence of the new project.
- This report itself changes the folder: file counts in the structure report and index are now one too low.

## 13. Overall statement

In my judgement the package describes its own state accurately on the points that matter most: no research has been done, no code exists, Phase 1 is not authorized, the new project does not exist, and the registry holds unverified seeds. I found no attempt to present unperformed research as done.

It is not accurate in three places: the traceability matrix text describes an earlier version of the package; one document reported this review's outcome before the review took place; and the plans claim Phase 1 covers every domain when the batch list does not.

Of the 16 first-review findings, 13 corrections hold and 3 are partial. None was found uncorrected. Twenty-six consistency findings remain, two of them high. Whether that is sufficient for approval is the sponsor's decision.

## 14. Addendum: re-check of the corrections

Date: 2026-11-18 · Same reviewer as sections 1–13. Sections 1–13 are unchanged and describe the first review candidate. This addendum describes the second.

### 14.1 Method and limits

- Archive `BEYOND_ADM_review_candidate2.zip`: `unzip -t` clean; 68 files (43 with content, 25 empty `.gitkeep`); identical to `/home/claude/review_copy2/BEYOND_ADM/` and to the live folder by recursive diff. File types: 28 `.md`, 11 `.csv`, 4 `.txt`, 25 `.gitkeep`.
- Sections 1–13 of this report are byte-identical to what I wrote (compared with the copy in the archive and the saved original).
- Before and after were compared directly: `diff` of every changed file between the first and second candidates (28 files changed, 5 added, none removed), read in full; the five new files and the three rewritten files read in full; both matrix CSVs compared field by field by script.
- I treated decision D-034 and the report's summary section as claims and checked each against the files.
- Limits: same underlying model as the author; the author wrote this brief too; one pass. I cannot verify that `Sponsor_Chat_Clarifications.md` or the appendix of first-review findings are verbatim, because I have neither original. In the matrix I re-read 91 rows; the other 296 were compared only by script (totals, labelling rule, changed fields). Nothing in the package has been exercised, so no rule has been tested in use.
- Files written this round: this addendum and `/home/claude/work/rtm_recheck_rows.csv`. Scratch scripts under `/tmp`.

### 14.2 Remaining actions 1–16

| # | Action (short) | Result | Evidence | What is left |
|---|---|---|---|---|
| 1 | Regenerate the matrix and summary | PARTLY CLOSED | 387 rows; all 21 stale texts rewritten; location fixed; 8 disputed statuses changed or justified; summary totals equal the CSV | Six rows carry new false gap text (14.6) |
| 2 | Phase 1 batch for every team | CLOSED | `Research_Execution_Plan.md` §3 incl. new batch 1I and a team-to-batch line covering A–R and UA-1 to UA-10; same in `BATCH_PROGRESS.md` and `PENDING_TASKS.md` (T-031) | — |
| 3 | Plan follows the stopping rule; tier timing | CLOSED | Execution plan §4 steps 3–5 (provisional tiers, further passes), §5; report §7.4, §7.5; T-013 reworded; coverage template | — |
| 4 | Replace placeholder; correct review record; remove "(delivered)" | CLOSED | Report summary section gives 13 / 3 / 0, 26 findings, 303 / 273 / 30; review record line 47 and finding 15; `Deliverables_Map.md` row 14 | The new re-check placeholder is intended. See N-1 |
| 5 | Raise all author's calls and the Superpowers difference | CLOSED | OI-7, OI-8 in `UNRESOLVED_QUESTIONS.md`; report open item 2 says seven; status file says nine open items | D-034 has no open item (N-3) |
| 6 | Complete the agent file | PARTLY CLOSED | Line 7 reads A–R with R-T1 to R-T3; heading corrected; evidence duty extended to cross-cutting agents; open items renamed OI-n so Team O IDs no longer collide | Per-agent deliverables and evaluation still one blanket paragraph, deferred to batch briefs; UA-0 and ADV-1 without criteria; nobody named as evaluator; B-1 and B-01 differ by one zero |
| 7 | Team registry: criteria, F↔Q, scopes, industries | PARTLY CLOSED | F now reviewed by Team L; scopes of F, G, H, I, J, L restored and the sponsor's lists adopted by reference; 17-industry table; audience ownership; criteria table by kind of deliverable | Criteria are per kind of deliverable, not per team; inventories, opportunity notes and the benchmark method match no kind |
| 8 | S-1 in every feature file; B-09 | CLOSED | `All_Features.md` now mirrors all 26 registry columns incl. `channel_restrictions`; B-09 reworded; Research_Standards §12 last sentence | — |
| 9 | Additions to the standards | CLOSED | §1 rules 10–11; §4 new ID rows; §5 lines 17–18; §9 (product domains, register, evidence store); §10 (inventory); §17 timing; §19; §20; §21 | — |
| 10 | Registry columns; Phase 1 IDs; mark seed details | CLOSED | `APPLICATION_REGISTRY.csv` 19 columns (`maintenance_status`, `relevance_note`); Research_Standards §20; notes on BRW rows and aria2 | — |
| 11 | File chat clarifications and first-review findings verbatim | CLOSED | `Sponsor_Chat_Clarifications.md`; SRC-00005; appendix to the review record (identical to the text given in my first brief) | Both come from the author; not verifiable by me |
| 12 | Deliverables map: owners, locations, gate | PARTLY CLOSED | Rows 16, 18, 21 reworded; new sections "Which gate receives the Part 2 §23 package" and "Team deliverables without a place" | Quality-control record and legal-boundary paper still have no location; most new locations are folders without file names |
| 13 | Align report §3, §11, §7.4 | CLOSED | Report lines 78, 86, 147, 209–211 | — |
| 14 | Decision log repairs | CLOSED | D-009 describes its original content; D-010 amended; D-023 "In force"; D-033 records the second verification | D-034's status wording (N-1) |
| 15 | Minor wording fixes | CLOSED | UA README line 20; `Minimum_Baseline.md` line 3; batch 1X without "tier ranking" | — |
| 16 | Regenerate structure report; rebuild and test the ZIP | PARTLY CLOSED | Structure report states 19 / 13 / 43 files and its own size correctly for the second candidate; index lists every file | Must be regenerated after this addendum and the last report edit; final ZIP not built (intended) |

Totals: CLOSED 11 · PARTLY CLOSED 5 · OPEN 0. Action 17 (sponsor only) is unchanged.

### 14.3 Consistency findings

| # | Result | Note |
|---|---|---|
| C-01 | PARTLY CLOSED | Old stale text gone; six new false statements (14.6) |
| C-02 | CLOSED | Every team has a batch; security has batch 1I |
| C-03 | PARTLY CLOSED | Both cited instances corrected; the same kind of statement was made again about this addendum (N-1) |
| C-04 | CLOSED | Seven author's calls listed as OI-2, OI-3, OI-6, OI-7 |
| C-05 | CLOSED | Plan now runs passes until two add nothing; tiers provisional until T-013 |
| C-06 | PARTLY CLOSED | Schemes added; O-n and 1R collisions removed; B-1 against B-01 separated only by a format rule |
| C-07 | CLOSED | Agent file line 7, heading and R-T roles |
| C-08 | CLOSED | `All_Features.md` matches the registry header |
| C-09 | CLOSED | Two columns added |
| C-10 | CLOSED | B-09 reworded; §12 states the rule |
| C-11 | CLOSED | Research_Standards §20 |
| C-12 | CLOSED | Filed and registered; verbatim not verifiable |
| C-13 | CLOSED | Map reworded. The Red Team's opening of the Risk Register is not in the registry's RT row (N-8) |
| C-14 | CLOSED | §17 reworded |
| C-15 | CLOSED | Report §3 lists D, E and R's division |
| C-16 | CLOSED | Report §11 and Wave 6 aligned |
| C-17 | CLOSED | Not reversed; disclosed as D-035 with a rule from now on |
| C-18 | CLOSED | Correct for the second candidate; goes stale with this addendum |
| C-19 | PARTLY CLOSED | D-009, D-010, D-023, D-033 done; D-034 status is outside the vocabulary and ahead of the facts |
| C-20 | CLOSED | 1X is the search only |
| C-21 | CLOSED | README sentence corrected |
| C-22 | CLOSED | Draft and Phase 5 approval stated |
| C-23 | CLOSED | §7.4 reworded |
| C-24 | PARTLY CLOSED | F↔Q removed; five pairs remain, now disclosed with the rule that an independent reviewer follows |
| C-25 | CLOSED | Rows annotated as unverified; Research_Standards §21 |
| C-26 | CLOSED | Nine open items in report, list and status file; registry retitled |

Totals: CLOSED 21 · PARTLY CLOSED 5 · OPEN 0.

### 14.4 Missing or weakened requirements (section 7)

| # | Item | Result | Note |
|---|---|---|---|
| 1 | Ten final principles | CLOSED | Research_Standards §19 |
| 2 | No silent relaxation | CLOSED | §1 rule 10 |
| 3 | Completeness over speed | CLOSED | §1 rule 11 |
| 4 | Per-agent and per-team criteria | PARTLY CLOSED | Team side addressed by kind of deliverable; agent side still generic |
| 5 | Shortened team scopes | CLOSED | Items restored; sponsor's lists adopted item for item by reference. "Accessibility" is in Team H's mission, not its scope list |
| 6 | 17 industries mapped | CLOSED | `Team_Registry.md` table |
| 7 | Audience research owner; missing groups | CLOSED | Team H owns it; report §1 names all groups |
| 8 | Register for new requirements | CLOSED | `NEW_REQUIREMENTS_REGISTER.md`, empty |
| 9 | Evidence store; deliverable locations | PARTLY CLOSED | Store and most locations added; two deliverables without location; store keeps extracted text and excerpts only (N-7) |
| 10 | "Entire product domains" | CLOSED | Research_Standards §9 |
| 11 | Release history, developer documentation | CLOSED | Checklist lines 17 and 18 in standards and template |
| 12 | Explain every unresolved issue | PARTLY CLOSED | Nine open items, Superpowers raised, matrix-gap note added; the "still open" list is a placeholder until this addendum is quoted; D-034 has no item |
| 13 | Matrix completeness | CLOSED | Three rows added for the three sentences; 249 rows labelled (see 14.6 for what the label means) |
| 14 | 14-item package | PARTLY CLOSED | Item 1 holds the intended placeholder; item 10 needs a last regeneration; item 14 not built |

Totals: CLOSED 10 · PARTLY CLOSED 4 · OPEN 0.

### 14.5 First-review partials

| Finding | Before | Now | Why |
|---|---|---|---|
| F1 per-agent deliverables, reporting line, evaluation | PARTIALLY VERIFIED | **PARTIALLY VERIFIED** | Still one blanket paragraph (`Agent_Assignments.md` line 19); exact deliverables deferred to batch briefs; UA-0 and ADV-1 without criteria. Evidence duty for cross-cutting agents added |
| F2 Teams D, E, CB, RT, IN; architecture team; Phases 7–10 | PARTIALLY VERIFIED | **VERIFIED** | D's and E's deliverables (dossiers, papers, legal-boundary paper) now fall under explicit criteria in the "Review criteria applied to every team's work" table. Teams for Phases 7–10 still await the sponsor (OI-3) |
| F4 F-4/F-5 duplication; F and Q reviewing each other | PARTIALLY VERIFIED | **VERIFIED** | Team F is now reviewed by Team L (`Team_Registry.md` line 16); Q is still reviewed by F, which is one-directional |

Revised count for the 16 findings: VERIFIED 15 · PARTIALLY VERIFIED 1 · NOT VERIFIED 0.

### 14.6 Traceability matrix re-check

Script, all 387 rows: unique IDs; 11 columns; three rows added (RTM-P1-04-19, RTM-P1-07-06, RTM-P4-PT2-08), none removed; 114 existing rows changed (gap text 110, location 33, deliverable 8, owner 7, status 5).

Summary against CSV: all figures match — 387 rows; DOCUMENTED 76, PROCESS ESTABLISHED 183, PLANNED 124, NOT STARTED 0, BLOCKED 4; INDEPENDENTLY VERIFIED 249, not verified 138; by source 130 / 63 / 108 / 83 / 3; by type 115 / 76 / 13 / 183.

Labelling rule: applied as described, with no exception in either direction. Every one of the 249 labelled rows was CONFIRMED in `rtm_verified_rows.csv` and has unchanged status and location; no disputed, new or status-changed row is labelled. Two things the label does not mean:
- On 48 labelled rows the gap text was rewritten after I confirmed them. I have not confirmed that text, and on three of those rows it is false (below).
- For 141 rows my first-round confirmation covered status and location only (section 9).

So INDEPENDENTLY VERIFIED should be read as "status and cited location confirmed by a second reviewer", not "row confirmed in full".

Rows re-read this round: **91** — the 30 previously disputed, the 3 new, and 58 others that changed.

| Group | Rows | Confirmed | Disputed |
|---|---|---|---|
| Previously disputed | 30 | 27 | 3 |
| New rows | 3 | 3 | 0 |
| Other changed rows | 58 | 55 | 3 |
| Total | 91 | 85 | 6 |

Disputed now, all for false gap text (statuses and locations are acceptable):

| Row | False statement | Fact |
|---|---|---|
| RTM-P4-PT5-01 | "no row is yet marked independently verified" | 249 rows are |
| RTM-P4-PT7-05 | same | same |
| RTM-P4-PT5-03 | "no row has it yet" | same; this row is itself labelled |
| RTM-P4-PT7-01 | report §5 "still says 16-level checklist" | Report §5 says "18-line" |
| RTM-P3-18-06 | same | same; row is labelled |
| RTM-P4-PT7-07 | Lead Analyst row "still says 16 audit levels" | `Agent_Assignments.md` line 11 says "18 checklist lines"; row is labelled |

Of my eight earlier status disputes: four are resolved because the rule now exists (FD-02, FP-01, 25-03) or the items were raised (18-17); one status was changed (02-02); three were kept with a stated reason that I accept as honest (01-04, 05-02, PT7-15). The structural point stands: DOCUMENTED means content exists, not that the requirement is met. The matrix now says so itself (RTM-P4-PT5-03).

Row results: `/home/claude/work/rtm_recheck_rows.csv`.

### 14.7 New issues introduced

| # | Sev. | Issue | Location |
|---|---|---|---|
| N-1 | MEDIUM | Outcome stated before it existed, again. D-034's status read "re-checked by the second reviewer, see the addendum"; the report said the reviewer's "addendum is at the end of its report". Neither was true when written | `Decision_Log.md` D-034; `Phase_0_Report.md` line 317 |
| N-2 | MEDIUM | Six false gap statements in the redrafted matrix, three on rows labelled INDEPENDENTLY VERIFIED; the label's scope is not explained in the summary | `REQUIREMENT_TRACEABILITY_MATRIX.csv`; `Requirement_Traceability_Matrix.md` lines 5, 99, 110, 112, 118 |
| N-3 | MEDIUM | D-034 is one author's call covering some fifteen changes, among them a new batch, a new agent (P-6), a new folder, new registry columns, new standards sections and the author's two-step reading of the Part 2 §23 gate. It has no open sponsor item | `Decision_Log.md` D-034; `UNRESOLVED_QUESTIONS.md` |
| N-4 | LOW | The report presents a paraphrase of my limits as "in its own words" | `Phase_0_Report.md` line 323 |
| N-5 | LOW | Matrix rows CH-1-01 and CH-1-02 put wording in quotation marks that differs from the text now filed as verbatim | `REQUIREMENT_TRACEABILITY_MATRIX.csv` |
| N-6 | LOW | `Sponsor_Chat_Clarifications.md` claims word-for-word text and times that nothing in the archive can confirm; the CH-3 entry records an unsourced statement about what conversations can read | that file |
| N-7 | LOW | "Original evidence" is kept as extracted text and short excerpts, and the execution plan keeps large raw evidence in the archive only. For that evidence the ZIP stays the only copy even after the new project exists | `EVIDENCE_STORE/README.md`; `Research_Execution_Plan.md` §2 |
| N-8 | LOW | New deliverable locations are folders without file names, some in folders named for other subjects (workstation paper in `Android_APIs/`; automation and AI papers in `File_Processing/`; plugin comparison in `Download_Engines/`). The Red Team now opens the Risk Register, but neither the registry's RT row nor agents RT-1 to RT-4 mention it | `Deliverables_Map.md`; `Team_Registry.md` line 89; `Agent_Assignments.md` |
| N-9 | LOW | Batch 1D now carries eight teams and seven product categories. Consistent across files, but far larger than any other batch | `Research_Execution_Plan.md` §3 |
| N-10 | LOW | The new agent-ID rule (`<team>-<n>`, one digit) does not describe `UA-n.m`, `UA-0` or the cross-cutting IDs | `Research_Standards.md` §4 |
| N-11 | LOW | No task records the correction round or this re-check; the structure report's size figure for this report is stale once this addendum is added | `MASTER_PROJECT_STATUS.md`; `Project_Structure_Verification_Report.md` |

Eleven new issues: 3 medium, 8 low. None high. I found no new contradiction in the rewritten execution plan, `UNRESOLVED_QUESTIONS.md` or `All_Features.md`, nor in the coverage template or the new-requirements register.

### 14.8 Hard-rule check

- **Code, build files, production project:** none. Only `.md`, `.csv`, `.txt` and empty `.gitkeep` files; no code blocks. Helper scripts remain outside the archive in `/home/claude/work/`.
- **Findings without evidence:** none presented. All registries except the 26 seed rows are empty. Product details from general knowledge are now labelled as unverified (Research_Standards §21, registry notes, report §15 item 2).
- **Claims of work not done:** N-1. Everything else I checked that is described as done exists in the files. "Verbatim" for the chat messages and the first-review findings is the author's assertion (N-6).

### 14.9 Still open

1. The Claude Project "BEYOND ADM — Universal Digital Platform" does not exist. Until the sponsor creates it, the ZIP is the only durable copy, which decision S-5 rules out. — sponsor; `UNRESOLVED_QUESTIONS.md` OI-1
2. Seven author's calls await the sponsor's ruling: D-004, D-006, D-018, D-020, D-021, D-022, D-032. So does the use of Superpowers by hand instead of as an installed plugin. — `UNRESOLVED_QUESTIONS.md` OI-2, OI-3, OI-6, OI-7, OI-8
3. The corrections made after the second verification (D-034) are also the author's own decisions and include a new batch, a new agent, a new folder and the author's reading of which gate receives the Part 2 §23 package. They have no open item of their own. — `UNRESOLVED_QUESTIONS.md`, `Decision_Log.md`
4. Six traceability rows state things about the package that are false (RTM-P4-PT5-01, P4-PT5-03, P4-PT7-01, P4-PT7-05, P4-PT7-07, P3-18-06). — `REQUIREMENT_TRACEABILITY_MATRIX.csv`, `Requirement_Traceability_Matrix.md`
5. "INDEPENDENTLY VERIFIED" on 249 rows means the status and cited location were confirmed, not the whole row. 138 rows are not verified at all; most are future deliverables. — `Requirement_Traceability_Matrix.md`
6. First-review finding 1 is still only partly corrected: agents share one generic statement of deliverables and evaluation criteria; UA-0 and ADV-1 have none; nobody is named as evaluator. — `Agent_Assignments.md`
7. Review criteria are set per kind of deliverable, not per team; inventories, opportunity notes and the benchmark method have none. Five pairs of teams still review each other (A–B, C–G, H–M, D–K, UA-3–UA-7). — `Team_Registry.md`
8. Twice a document described this reviewer's work before it existed. The second instance (D-034 status; report summary) becomes accurate only with this addendum and should be reworded to say what the addendum found. — `Decision_Log.md`, `Phase_0_Report.md`
9. `Phase_0_Report.md` still holds SECOND_REVIEW_RECHECK_PLACEHOLDER, and calls a paraphrase of this reviewer's limits "its own words". — `Phase_0_Report.md`
10. The quality-control record and the legal-boundary paper have no file location; most newly assigned locations are folders without file names; the Red Team's opening of the Risk Register is not in the Team Registry. — `Deliverables_Map.md`, `Team_Registry.md`
11. Original evidence will be kept as extracted text and excerpts, and large raw evidence only inside the archive. — `EVIDENCE_STORE/README.md`, `Research_Execution_Plan.md` §2
12. Agent IDs B-1, B-4, B-5 differ from Board seats B-01, B-04, B-05 by one zero; the agent-ID rule does not cover UA or cross-cutting agents. — `Agent_Assignments.md`, `Research_Standards.md` §4
13. Two matrix rows quote chat wording that differs from the filed text. The filed chat text and the first reviewer's findings were supplied by the author and could not be checked against originals. — `REQUIREMENT_TRACEABILITY_MATRIX.csv`, `Sponsor_Chat_Clarifications.md`, `Phase_0_Review_Record.md`
14. After the last edit, the structure report must be regenerated, the final ZIP built and tested, and tasks T-023 and T-027 closed. — `Project_Structure_Verification_Report.md`, `MASTER_PROJECT_STATUS.md`
15. No rule, plan or template in this package has been used. No research has been performed; every registry except 26 unverified seed names is empty.
16. Both reviews were done by an agent on the same underlying model as the author, from briefs the author wrote.

### 14.10 Overall statement after re-check

The corrections are real. Of my 16 remaining actions, 11 are closed and 5 partly closed; of 26 consistency findings, 21 are closed and 5 partly closed; none is untouched. Both high findings are resolved in substance: every team has a Phase 1 batch, and the matrix no longer describes an earlier package, apart from six rows.

The first-review count is now 15 verified and 1 partial.

Two weaknesses repeated themselves in this round: the matrix again contains statements overtaken by later edits, and a document again reported my work before I had done it. Both are small in effect and both point to the same cause: files are edited in an order that leaves the last-written ones behind.

In my judgement the package now describes its own state accurately, with the exceptions listed in 14.9. I do not approve or reject it; that decision, and the rulings in items 1 to 3, belong to the sponsor.
