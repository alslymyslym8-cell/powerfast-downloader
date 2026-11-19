# Unresolved Questions and Open Items

> **D-084 update (19:45, lead):** after D-084 the current counts are 2,609 prioritised (680 held); P0 446 / P1 1,446 / P2 536 / P3 98 / P4 83; R1a 350, R1b 101, R2 649 (R2a 426 / R2b 223), R3 481, R4 162, R5 25, R5+ 63, Unscheduled 83, legal review 15; not prioritised 254 (21 excluded as circumvention, 18 deferred). Figures below that say 2,615 / 648 / 26 / 64 / 20 are the pre-D-084 state.

> **Sync status — 2026-11-18, evening (PM with the Chief Architect, after Phase 8 correction round 3; supersedes the 12:10 and earlier notes below for every count).** Fast track D-075 approved by the sponsor (D-078). Gates stay provisional; nothing below is a sponsor approval of a phase.
> - **Phase 1:** discovery 661 records, application registry 484, technology registry 46 (Verifier, 18:49); Tier 1 = 20 products (21 records) approved by the Board under D-081; Wave 1 discovery paused by D-080 (Chinese stores NOT INVESTIGATED; extensions and Arabic carried to Wave 2).
> - **Phase 2:** 8 dossiers corrected; DSK-003 documentation-only (D-082 (3)); 1DM+ evidence from a repackaged APK is inadmissible and counts toward nothing (D-079, D-082 (1)).
> - **Phase 4 master:** `/home/claude/out/baseline_master.csv` 2,738 rows (18:34 baseline; `merge.py` made deterministic in the sync pass and reproduces SHA-256 `210d5082…`; with the 791 sync-pass overrides `3c51c219…`). 16 circumvention rows "restricted or infeasible" (D-082 (2)); 775 rows carry the D-079 note. Workbook recalculated: 0 errors.
> - **Phase 8:** 2,863 CSV rows; **2,615 prioritised** — R1a 350, R1b 101, R2 648 (+669 held for R2 under D-079; 680 held in all), R3 481, R4 162, R5 26, R5+ 64, Unscheduled 83, legal review 20; P1 1,446 / P3 99 after N-111 moved to P1 R2 (GIP C-2 in the narrow form of D-083 (1)). FR-001…FR-384 (381 active); NFR 80 IDs (the NFR file said 79; corrected). Tests 1,117 (767 active, 49 HELD, 301 retired); P2–P4 criteria and tests deferred by D-083 (2).
> - **Phases 9–10:** §13.1 trace and Dependency_Map §9/§11 re-run for FR-001…FR-384; roadmap counts synced (R2a 425 / R2b 223); R1a freeze conditions F-a…F-d; GIP C-5 roadmap check done (fits R2a; move proposed to PR), C-10 applied to the R5 gate.
> - **Import package:** FEATURE_REGISTRY_import refreshed to 2,738 rows; D-079-relabelled traceability kept (+24 records).
> - **Open for the sponsor:** see `UNRESOLVED_QUESTIONS.md`, "Sponsor items open (sync pass)".

## Sponsor items open (current after Board ruling D-091 (2026-11-18); list unchanged in number: SP-A…SP-J, SP-C updated; SP-D: DT-002 now decides 665 held rows)

Everything else in the overnight lists is decided: D-075 and OD-1…OD-4, OD-6…OD-8 by D-078; P2–P4 test deferral (N-6) and the F-11 security scope by the Board in D-083; Tier 1 by D-081 (the sponsor may overrule any line).

| # | Item | What is needed | Recommendation / note | Where |
|---|---|---|---|---|
| SP-A | ByeDPI-type DPI-circumvention transport (RTF-0005) | Keep out, or instruct otherwise | **Recommended: keep OUT** (class (a) circumvention; D-082 (2) forbids such capabilities as product functionality) | `05_RED_TEAM/Red_Team_Missing_Features.csv`; `07_FEASIBILITY/Circumvention_Exclusions.md` §3 |
| SP-B | App name and package names (core, Extractor Pack) | Choose and freeze | Needed before the signing keys are generated (SP-2, SP-3; R0 exit 4); D-077 makes package-name squatting a risk (FS-R1) | Development_Roadmap §4.1; Dependency_Map §6 |
| SP-C | Lawyer's written opinion | Engage counsel | **Board ruling D-091 (2026-11-18): give counsel `07_FEASIBILITY/Counsel_Brief.md` (34 questions: R1a 9, R1b 4, R2 4, R3 3, R4 13, none 1); 18 CSV rows are held for legal review (+ ODM-0974, counted as held), incl. S-0014 / S-0021 (single-request playlists, C-32), S-0012 (resource search, C-34); xdm-core 9.0.9 snapshot (C-33, blocks nothing).** Earlier text: licence strategy (b) and IPC separation of the Extractor Pack (SP-5, S12); debrid and hosters (SP-6); the 20 rows held for legal review (YouTube B-0277, IP reconnect, DLC containers, user-supplied HLS key B-0358/FR-149, …); needed at R4 entry, requested in R0 | Feature_Prioritization.md §4.8; Circumvention_Exclusions §4 |
| SP-D | Phone tests DT-001…DT-004 | Run them on a phone | DT-001 ADM inventory; **DT-002 on the genuine 1DM / 1DM+ installed from Google Play** (amended in the sync pass: lines 1, 4, 5, 11, U6, optional U9); DT-003, DT-004. DT-001 and the S6/S7 results are R1a freeze conditions | `PROJECT_CONTROL/DEVICE_TESTS/`; Development_Roadmap §4.2 |
| SP-E | Chinese stores (Huawei AppGallery, Xiaomi, Coolapk, HarmonyOS NEXT, Tencent) | Searches done on a Chinese phone, or a readable source | NOT INVESTIGATED (D-080 (3)); never to be reported as saturated | Decision_Log D-080 |
| SP-F | OD-5: default speed floor and watchdog window | Decide after the device tests | Open until S6–S8 and S18 results exist | Overnight_Open_Decisions §1 |
| SP-G | Scope of the second requirements document | Sponsor to state its scope | Listed by the PM; no further detail in the files read for this pass | — |
| SP-H | IDM screenshots on Windows | Trial install on a Windows PC and screenshots | All IDM rows are NOT CHECKED; no Windows test request exists yet | `02_INDIVIDUAL_AUDITS/IDM/DSK-001_Dossier.md` (Windows items) |
| SP-I | D-077 revisit date | Set a dated revisit point before the first public release | No Google developer registration for now; the decision can be revisited | Release_Strategy RS-D3; Development_Roadmap §4.1 exit 4 |
| SP-J | Brazil among the first enforcement countries, or only Indonesia, Singapore and Thailand? | Confirm by reading Google's page in full (release manager) or rule on it | Recorded as Release_Strategy **RS-Q8** (the brief cited RS-Q7, which is a separate question: whether a free limited-distribution account, ≤ 20 devices, is compatible with D-077 — also open, before the R1a closed test) | Release_Strategy RS-Q7, RS-Q8; RT-OBJ-019 |



> **Status update — 2026-11-18 09:16 (Asia/Aden), sponsor ruling D-073 (history).** All Author's calls approved as recommended; OI-12 answered: business models OUT OF CURRENT SCOPE (D-034.14 rejected); Phase 0 approved (OI-4); **Phase 1 authorised** (OI-5); OI-1 closed (the project continues in the research conversation, no Claude Project needed); OI-2, OI-3, OI-6, OI-7, OI-8, OI-10, OI-11 closed by the same ruling. Pre-authorisation research is being imported under D-074 (`IMPORT_PRE_PHASE1/`). Sponsor's priority for Phase 1: finish the download domain first (Wave 1), then the wider platform. Text below this note is as it stood before the ruling.


Each open item is classified the way you asked (Directive Part 5 item 1):

- **Decision** — requires your approval. Nothing here is treated as approved until you rule.
- **My action** — something I can complete myself; the state says whether it is done.
- **Your action** — needs your intervention.
- **Limitation** — cannot be removed; it is disclosed instead.

## Open items

| ID | Item | Decision | My action | Your action | Limitation | State |
|---|---|---|---|---|---|---|
| OI-1 | The Claude Project "BEYOND ADM — Universal Digital Platform" does not exist | — | After you create it: unpack the latest ZIP there, write every document listed in `PROJECT_TRANSFER_MANIFEST.md` to the project, read each back and compare its SHA-256 with the manifest, report the result | Create the project; start a conversation in it; attach the latest ZIP; ask me to resume | I cannot create projects, and a project holds text documents only, so large media evidence stays with you and in the ZIP | OPEN — waiting for you. Transfer manifest prepared |
| OI-2 | D-020: tiers set order, never depth; tier criteria; Phase 1 inclusion and review rules | Yes | — | Rule on it | — | OPEN |
| OI-3 | D-022 (a) teams for Phases 7–10; (b) draft baseline until after the Red Team | Yes, two separate rulings | — | Rule on each part | — | OPEN |
| OI-4 | Approval of the completed Phase 0 package | Yes | Package assembled; a third, fresh reviewer reviewed the candidate (`Final_Change_Verification_Report.md`); its re-check of the later corrections is section 14 of that report | Approve, approve with conditions, or reject | — | OPEN |
| OI-5 | Authorization of Phase 1 | Yes, separately from OI-4 | — | Authorize when ready | — | OPEN. No discovery, audit, feature collection or coding has started |
| OI-6 | D-032, now split into D-032.1 to D-032.5 (Team R and four related additions) | Yes, one ruling each | Split done | Rule on each | — | OPEN |
| OI-7 | D-004, D-006, D-018, D-021 (and D-003, D-005, D-007, D-010.1, D-031, relabelled as my decisions) | Yes, one ruling each | Presented with reasons and alternatives in `Author_Decisions_for_Approval.md` | Rule on each | — | OPEN |
| OI-8 | Superpowers is followed by hand, not installed | Yes: accept the by-hand method, or enable the plugin | — | Optionally enable the Superpowers plugin from the plugin directory in Claude on web or desktop, inside the new project | I cannot install plugins from a conversation | OPEN |
| OI-9 | Items still open after the second verification and its re-check | — | Done in this round: per-agent deliverables and evaluators; evaluation ownership; per-team criteria; no mutual review pairs; exact file locations; evidence preservation; Board and reviewer IDs; meaning of INDEPENDENTLY VERIFIED; matrix redrafted; D-034 split and raised; control files reconciled. The third reviewer's verdict on the 27 items (section C of its report): 11 closed, 10 partly closed, 2 open (both waiting for you), 4 limitations. The partly closed ones were corrected again after its review; its re-check (section 14 of its report) found 17 of its 19 findings closed and 2 partly closed | — | See the limitations below | CLOSED as far as corrections allow. What remains is in "Limitations" and in the third reviewer's report |
| OI-10 | D-034, now split into D-034.1 to D-034.20 | Yes, one ruling each | Split done | Rule on each | — | OPEN |
| OI-11 | My decisions made in this round to carry out your instructions of 07:52 and 07:53 (D-041 to D-056), and after the third review (D-059, D-061 to D-069) | Yes, one ruling each | Presented in `Author_Decisions_for_Approval.md` section C | Rule on each | — | OPEN |
| OI-12 | Business models. Your S-2 (06:55) asked to investigate proprietary, free, open-source, freemium, paid, subscription and hybrid models. Your scope adjustment (07:53) excludes subscriptions and monetization infrastructure. I cannot tell whether comparing business models (agent P-T6, Business Model Options report) is excluded | Yes | Kept on hold. Recording each technology's licence compatibility with each model continues, because that is a licence fact | Say whether the business-model comparison is (a) kept, (b) deferred, or (c) out of current scope | — | OPEN |

## Limitations that cannot be eliminated

| ID | Limitation | Effect | How it is handled |
|---|---|---|---|
| LIM-1 | All agents, including every reviewer, run on the same underlying model as the author, and I write their briefs | Reviewers may share my blind spots | Reviewers are fresh agents that see only the files and sources; disclosed in every review |
| LIM-2 | I cannot install or run applications; there is no Android device or emulator | Evidence class B depends on you; closed-source apps will have NOT INVESTIGATED areas | Device-testing requests to you (S-4) |
| LIM-3 | I cannot create Claude Projects or install plugins | OI-1 and OI-8 need you | Steps given |
| LIM-4 | No performance measurement in the research environment | No benchmark results; only benchmark methods | Measurements recorded as required tests |
| LIM-5 | Web pages behind logins, or that refuse automated reading, are unreachable; shell network access is limited | Some sources cannot be read or captured | Recorded as NOT INVESTIGATED, with the reason |
| LIM-6 | No memory between conversations | Continuity depends on saved files | Control files, ZIP and (once it exists) the Claude Project |
| LIM-7 | Evidence from third-party pages is kept as excerpts plus a hash, not full copies (copyright) | Full page text is not preserved | Archive-snapshot address recorded where one exists |
| LIM-8 | Directive Parts 5 and 6 and the chat messages were copied by me from the conversation; they have no uploaded original to compare with | Their exact wording rests on my copy | You can check them against the conversation (`Sponsor_Chat_Clarifications.md`) |
| LIM-9 | Legal findings are not legal advice | — | Stated in every legal document |
| LIM-10 | The second reviewer's report and addendum use the old identifiers and describe the files before this round | Readers may be confused by B-0n, R-0n, O-n there | Kept unchanged as historical records (D-057) |

## Resolved sponsor decisions

| ID | Question | Outcome |
|---|---|---|
| S-1 | Distribution | Accepted with conditions — D-012 |
| S-2 | Licence and business model | Accepted — D-024 (business-model comparison: OI-12) |
| S-3 | Research order | Approved — D-016 (security track deferred by D-039) |
| S-4 | Device testing | Accepted — D-025 |
| S-5 | Project storage | Approved with a new project — D-026 (blocked on OI-1) |
| S-6 | Organizational additions | Approved — D-013, D-014, D-015 |
| S-7 | Stopping rules | Approved with conditions — D-017 |
| Part 6 | Security and payment scope | Security DEFERRED — D-039; payment OUT OF CURRENT SCOPE — D-040 |

## History

| ID | Question | Outcome |
|---|---|---|
| Q-001 | Persistence | Became S-5 |
| Q-002 | Distribution target | Answered "direct APK" (D-009), reopened by Part 3 §15, settled as S-1 (D-012) |
| Q-003 | Hands-on testing | Became S-4 |
| Q-004 | Batch size per session | Closed: measured in the first batch |

## Research questions

None yet. No research has been performed.

## Correction log — sync pass (2026-11-18, evening)

| Change | Where |
|---|---|
| Sync status block added at the top with the Phase 8 round-3 numbers and D-078…D-083; older status notes kept as history and marked superseded; "Sponsor items open (sync pass)" table added | Top, new section |

## Correction log — Board ruling D-091 (2026-11-18)

| Change | Where |
|---|---|
| SP-C updated (Counsel_Brief 34 questions; 18 legal-review rows); heading marks the list current; no new sponsor item (D-091 was a Board ruling under D-076) | Sponsor items open |
