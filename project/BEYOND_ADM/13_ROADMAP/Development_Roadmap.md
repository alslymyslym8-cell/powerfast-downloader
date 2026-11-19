# Development Roadmap — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD (Deliverables_Map.md item 20), with CQO for gates |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-091 (2026-11-18): counts re-synced (R1a 343, R1b 100, R2a 439, R2b 230, R3 537, R4 173, unscheduled 97, held 665, legal review 18); R1a freeze list and F-c unchanged (no P0 row changed). Earlier: Board ruling D-088 (2026-11-18): counts re-synced with Feature_Prioritization.csv after the 99 accepted rows and the Phase 3/4 change proposals (R1a 343, R1b 100, R2a 439, R2b 229, R3 533, R4 173; F-c uses the 51-row list of Feature_Prioritization.md §18.3; see the last correction log). Earlier: Correction round 4 (Verifier with PR, 2026-11-18): IR4-04 counts applied (R1a 346, R1b 100, R2a 429, R2b 225; F-c uses the 45-row weak-evidence list of Feature_Prioritization.md §17.3; see the last correction log). Earlier: Board ruling D-084 (2026-11-18) applied: N-013 / FR-313 in R2a, N-052 DEFERRED, five IP-reconnect rows EXCLUDED, F-c uses 17 rows (see the last correction log). Sync pass after Phase 8 correction round 3 (PM with the Chief Architect, 2026-11-18, evening): every "to sync" count replaced with Phase 8 numbers; R1a freeze conditions added; GIP C-5 roadmap check, C-10 and C-2 (narrow form of D-083 (1)) applied; D-083 (2) recorded (see Correction log — sync pass). Before that: correction round 3 (Chief Architect with RD, 2026-11-18): D-077 (no Google registration), D-078 (overnight decisions approved), D-079 (evidence classes; 1DM+-only rows held), Phases 1–7 review conflicts C-1, C-2, C-5, C-6, C-13, C-17, C-18, Red Team RT-OBJ-002, -007, -009, -012, -013, -014; R1 split into R1a and R1b; R0 reduced; spikes made gates (see Correction log — correction round 3). Before that: Final-check sync (2026-11-18, NF-1, wording and references only) and NF-2: exit-check test row re-synced; Release_Strategy §2.2 tamper-monitoring row removed (see Correction log). Before that: revised after re-review (correction round 2), RD, 2026-11-18 (all Phase 10 findings of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; see the Correction log at the end). Earlier: aligned after correction round 1. Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15); this round has not been re-reviewed. Nothing here is sponsor-approved. **Entry condition not met:** Phase 9 is not accepted (re-review recommendation: accepted with conditions; the Board and the sponsor have not decided) and D-075 was approved by sponsor ruling D-078. Overnight decisions OD-1…OD-8 cited here are approved by sponsor ruling D-078 |
| Inputs used | `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (2,863 rows after Phase 8 correction round 3 and the sync pass; row counts in this file recomputed with Python, `python3 -I`, sync pass 2026-11-18 evening; earlier: 2,847 rows, correction round 2) and `.md` §2, §12, §13, `PRD.md`, `Functional_Requirements.md` (FR-001…FR-384, 381 active), Decision_Log D-080…D-083, `06_INNOVATION/Global_Innovation_Proposal.md` §3, §7 (C-2, C-5, C-10), `Non_Functional_Requirements.md`, `Performance_Standards.md`; `11_UI_UX/UI_UX_Specification.md`; `12_TESTING/Quality_Acceptance_Standards.md`; `09_SYSTEM_ARCHITECTURE/` (System_Architecture incl. §9.7 removal list and §13.1 FR trace, 19 ADRs ADR-001…ADR-019, Database_Design, API_Specifications, Performance_Engineering_Plan); `PROJECT_CONTROL/Overnight_Open_Decisions.md` (OD-1…OD-8); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; `/home/claude/project/SPIKES/SUMMARY.md`, each `RESULT.md`, `DEVICE_SPIKE_REQUESTS.md`; `/home/claude/out/build_plan.md` (cited "BP §n"; payment- and security-stripped copy) §5, §6, §12; `/home/claude/out/baseline_master.csv` (found_in column, for the R2 split); Decision_Log D-073 to D-079; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (C-1…C-18); `05_RED_TEAM/Red_Team_Report.md`; `07_FEASIBILITY/Technical_Feasibility.md` §5 (FS-R1…FS-R14), `Risk_Register.md`, `Circumvention_Exclusions.md`; `03_TECHNICAL_RESEARCH/Android_APIs/Version_Changes.md` §5 (D77-1…D77-12); Google help page 16561738 (re-read 2026-11-18); Research_Standards §12, §17, §24, §25, §27; companion files `Dependency_Map.md`, `Release_Strategy.md`, `Maintenance_Strategy.md`, `../12_TESTING/Testing_QA_Plan.md` |
| Not available | At first writing (11:00–12:00) Phases 2, 5, 6, 7 had no deliverables. They now exist as drafts (reviewed by IR-02: Phase 1 and 6 REJECTED — FURTHER WORK REQUIRED, Phases 2, 5, 7 ACCEPTED WITH CONDITIONS, recommendations only) and were used in correction round 3. Release row counts are now those of Phase 8 correction round 3 plus the sync pass (no count is "to sync") |
| Limits | Durations are the build plan's labelled estimates, reused with their stated assumptions; no new duration is created here. No calendar date is given. No measurement of team productivity exists (BP §5, "assumptions"). Release contents are Phase 8's, which ran without Phases 5–7 |

## ملخص عربي

هذه خارطة تطوير وحدة التنزيل حتى الإصدار الخامس، بعد جولة التصحيح الثالثة. التغييرات الأساسية: (1) لا تسجيل لدى Google (قرار الراعي D-077): لا يوجد أي شرط خروج أو اعتماد يتطلب التسجيل؛ نُجمِّد اسم الحزمة ونولّد مفتاح التوقيع ونحفظه في مكانين فقط، ونسجل خطر فرض التحقق (30 سبتمبر 2026 في أربع دول، ثم عالمياً في 2027) مع البدائل: التوزيع المحدود (20 جهازاً) أو التثبيت عبر ADB أو «المسار المتقدم». (2) القرارات الليلية OD-1…OD-4 وOD-6…OD-8 معتمدة بقرار الراعي D-078، وOD-5 مفتوح حتى اختبارات الأجهزة. (3) صغّرنا R0: لا يُطلب حكم على كل الـ spikes العشرين، بل على ما يحتاجه R1a فقط، والباقي يصبح شرط دخول للإصدار الذي يحتاجه. (4) قسمنا R1 كما طلب الفريق الأحمر: R1a «نواة التنزيل» (المحرك والسجل، الالتقاط بالمشاركة والحافظة والـ intent، الطابور، الإشعارات، التخزين، المحدِّث) وR1b (التورنت والمتصفح المدمج والوسائط HLS/DASH). (5) شرط «تجربة مع 200 مختبر» استُبدل بشرط ممكن دون تسجيل. (6) صفوف 1DM+ المأخوذة فقط من النسخة المعاد تغليفها مُعلَّقة (D-079) ولا تُجدول حتى تُؤكَّد على التطبيق الأصلي. المدد ما زالت تقديرات خطة البناء غير المقيسة، ولا تواريخ.

## 1. Two kinds of phase

Research phases (0–11) and build releases (R0–R5) are different things. "R" is used for build releases so they are not confused with research phases (Feature_Prioritization.md §1, release legend).

| Step | What it is | State on 2026-11-18 | Source |
|---|---|---|---|
| Research Phase 10 (this phase) | Roadmap, dependency map, test plan, test cases, release and maintenance strategy for the download module | Draft, fast track | D-075 |
| Research Phase 11 | Final Board approval, then the sponsor's decision. No product coding before it | Not started | Research_Standards §27 |
| Re-run of Phases 5–10 on the full baseline | Required by D-075 after the other waves; Phases 2, 5, 6, 7 of Wave 1 also still owe their deliverables | Not started | D-075; AUTONOMOUS_PLAN.md log 10:16 |
| R0 | Foundations, reduced in correction round 3: key custody (no registration, D-077), the device spikes that gate R1a, ADM inventory, velocity measurement, engineering base | Not started; JVM spikes S2, S16, X2–X6 done on a server (throwaway, D-076 (c), approved by D-078) | BP §5.2; SPIKES/SUMMARY.md; RT-OBJ-012 |
| R1a, R1b, R2a, R2b, R3, R4, R5 | Build releases (R1 split into R1a and R1b in correction round 3) | Not started | BP §5.3–§5.7; Feature_Prioritization.md §2.2; RT-OBJ-012 |

## 2. Release overview

Row counts are from `Feature_Prioritization.csv` (Board ruling D-091 (2026-11-18): 2,970 rows: 2,690 prioritised, of which 665 held; 280 not prioritised. Board ruling D-088: 2,962 rows: 2,683 prioritised, of which 666 are held pending DT-002 under D-079; 279 not prioritised; before D-088: 2,863 / 2,609 / 680 / 254), recomputed with Python after Board ruling D-084 (2026-11-18) (sync pass figures: 2,615 / 248). FR counts are the number of distinct `fr_id` values with scheduled (not held) rows in that release. Every FR has exactly one release for its scheduled rows (0 FRs span releases; FR-384 was split from FR-023 so no FR spans R1a and R1b); rows held under D-079 stay in their FR and are counted separately.

| Release | Purpose | Rows | FRs | Main content | Source |
|---|---|---|---|---|---|
| R0 Foundations (reduced) | Key custody, gating device spikes, ADM device inventory, velocity pilot, engineering base | 0 features | — | SP-1…SP-3, SP-9 (SP-4 is no longer an action: D-077); spikes that gate R1a (§4.0); S18 baseline; CI, licence scan, 16 KB check, fault-injection server | BP §5.2, §12; RT-OBJ-012 |
| R1a Download core — ADM parity without browser and torrent | The part of ADM a Yemeni user needs every day: reliable segmented downloads that survive kills, shared and pasted links, one queue, notifications, storage, scheduling, data-cost rules, Arabic/English UI, self-updater | 343 (Board ruling D-088 (2026-11-18): 336 P0 + 3 P1 + 4 P3; B-0579, C-0062, C-0206 moved to R2 as P1; was 346: 339 P0 + N-003, N-006, N-008 at P1 + N-004, N-084, N-085, N-086 at P3) | 73 | Segmented HTTP engine with verified resume and journal (ADR-002…ADR-004); retry with ADM-level persistence (API §2.1, C-10), speed-floor watchdog, checksum; HTTP(S) headers/cookies/auth; Wi-Fi-only, metered rules, speed limits, basic proxy fail-closed (ADR-019); one queue; share / VIEW / clipboard-on-open capture and intent API; notifications, widget, tile; scheduling with the 6 h fallback (ADR-005); Arabic/English UI, TalkBack, RTL; self-updater with refused-update fallback (ADR-015 item 9; OD-4 approved by D-078) | Feature_Prioritization.md §2.2, §12.2; RT-OBJ-012; PRD §7; BP §5.3 |
| R1b ADM parity — torrent, browser, streams | The rest of ADM's T0: basic torrent, built-in browser with sniffer and hosts-list ad blocking (ADR-018; OD-6 approved by D-078), HLS/DASH merge and DRM refusal, overlays | 100 P0 (unchanged by D-088; B2 browser 45, A4 torrent 44, C2 overlays 6, B3 media 3, A2 HLS/DASH 2) | 20 | ADR-007, ADR-008, ADR-011, ADR-018; FR-384 (HLS/DASH protocols) and FR-221 (overlays) | Feature_Prioritization.md §12.2; RT-OBJ-012 |
| R2a Android parity — engine and data | Engine, network, protocols, torrent, queues, capture, media, post-processing, scheduling, storage, privacy, diagnostics, content detection | 439 (Board ruling D-091 (2026-11-18): unchanged; held pending DT-002 and proposed for this half: 201. Board ruling D-088: 439; was 429: 424 P1 + N-111 at P1 + N-007, N-022, N-101, N-013 at P3); held pending DT-002 (D-079) and proposed for this half: 202 more | 80 | Categories A1–A4, A6, B1, B3, B5, B6, C4, C6, C7, content detection; FR-333 (N-007), FR-382 (N-022), FR-380 (N-101), FR-324 (N-111, D-083 (1)), FR-313 (N-013 commit card, user-entered tariff; D-084 (3)) | §3 of this document |
| R2b Android parity — browser and interface | Built-in browser, site capture, list UI, notifications, appearance, settings, platform integration | 230 (Board ruling D-091 (2026-11-18): + S-0102 per-site certificate exception, FR-141; held and proposed for this half: 453. Board ruling D-088: 229; was 225: 224 P1 + N-002 at P3); held pending DT-002 (D-079) and proposed for this half: 453 more | 40 | Categories B2, B4, C1, C2, C3, C5, C8, C9; FR-332 (N-002) | §3 |
| R3 Desktop parity | What transfers from IDM, JDownloader, aria2 and torrent clients | 537 (Board ruling D-091 (2026-11-18): 481 P2 + 55 P1 + 1 P3: + S-0100, S-0101, S-0103, S-0105, S-0106, ODM-0859; − S-0014, S-0021 to legal review. Board ruling D-088: 533; was 481); held: 7 more | 38 | Named queues, site grabber, link-grabber rules, safe archive extraction, Metalink and mirrors, SFTP/SMB/WebDAV, aria2-compatible RPC and web UI, RSS rules, large screens; FR-383 delta self-updates (N-107) | PRD §7; BP §5.5 |
| R4 Universal sources and plug-ins | One app for everything through a plug-in system | 173 (Board ruling D-088 (2026-11-18): 110 P2 + 62 P1 + 1 P0 C-0463 Android TV; was 162); held: 3 more; 12 more proposed for R4 are held for legal review | 29 | Extractor Pack (no challenge solver, no PO tokens), plug-in SDK, debrid (after lawyer review; never hoster-link unlocking) and hosters (the user's own accounts), cloud drives, Usenet/ed2k/IPFS, gallery and e-book capture, TV interface | PRD §7; BP §5.6 |
| R5 Signature innovations | Data economy, offline sharing, usability | 25 P3 (N-111 moved to R2a by D-083 (1); N-013 moved to R2a by D-084 (3)) | 16 | Tariff pack for the commit card, spend history, ledger, planners, visit mode, offline sharing, sneakernet, phone-to-phone update, provenance, decision trace | PRD §7; BP §5.7 |
| R5+ | P3 innovations after R5 | 63 P3 (N-052 DEFERRED by D-084 (2)) | 12 | To be placed after R5 measurements | Feature_Prioritization.md §2.2 |
| Unscheduled | P4 experimental | 97 P4 (Board ruling D-091 (2026-11-18): + S-0104; Board ruling D-088: 96; was 83) | 23 | Revisit after Phase 7 feasibility | Feature_Prioritization.md §1 rule 9 |
| Held pending DT-002 (D-079) | Rows resting only on the repackaged 1DM+ 20.0 APK; enter no release until confirmed on the genuine app (D-082 (1)) | 665 (Board ruling D-091 (2026-11-18): ODM-0859 left — admissible XDM desktop evidence, now P2 R3; proposed R2 654. Board ruling D-088: 666, the 14 alias rows left; proposed R1 1, R2 655, R3 7, R4 3; was 680) | — (stay in their FRs) | — | Feature_Prioritization.md §12.3 |
| Not scheduled — legal review | Rows held until counsel's opinion (Circumvention_Exclusions.md class (c)) | 18 (Board ruling D-091 (2026-11-18): + S-0014, S-0021, class (c), Counsel_Brief C-32. Board ruling D-088: 16: + S-0012 resource search, + S-0096 / S-0098 Premiumize and TorBox transfer parts, − A-0434 / A-0436 now umbrella headers; ODM-0974 counted under held; was 15) | — | — | Feature_Prioritization.md §4.8 |
| Not prioritised | Not a feature (126), duplicate (9), retired (5), folded (3), out of scope (45), deferred (18, with N-052 by D-084 (2)), blocked (15), excluded (33: 12 non-goal, infeasible or channel, 21 access-control or DRM circumvention, 5 of them by D-084 (1)); the 15 blocked include 3 rows restricted to a separately distributed pack or companion; Board ruling D-088 (2026-11-18): + 15 aliases (14 + R-0021), + 6 umbrella headers, + 4 accepted rows EXCLUDED (2 non-goal, 2 hoster-link unlocking) | 279 (was 254) | — | Kept on record; never built in this roadmap | Feature_Prioritization.md §2.1, §4, §12 |

Check (Board ruling D-091 (2026-11-18), Python): 343 + 100 + 439 + 230 + 537 + 173 + 25 + 63 + 97 = 2,007 scheduled + 665 held + 18 legal review = 2,690 prioritised; + 280 not prioritised = 2,970 CSV rows. Check (Board ruling D-088 (2026-11-18), Python, history): 343 + 100 + 439 + 229 + 533 + 173 + 25 + 63 + 96 = 2,001 scheduled + 666 held + 16 legal review = 2,683 prioritised; + 279 not prioritised = 2,962 CSV rows. Check (Correction round 4 (Verifier with PR, 2026-11-18), Python, history): 346 + 100 + 429 + 225 + 481 + 162 + 25 + 63 + 83 = 1,914 scheduled + 680 held + 15 legal review = 2,609 prioritised; + 254 not prioritised = 2,863 CSV rows. Check (Board ruling D-084 (2026-11-18), history): 350 + 101 + 426 + 223 + 481 + 162 + 25 + 63 + 83 = 1,914 scheduled + 680 held + 15 legal review = 2,609 prioritised; + 254 not prioritised = 2,863 CSV rows. Sync-pass check (history): 1,915 + 680 + 20 = 2,615; + 248 = 2,863. Earlier checks (2,756 and 2,742 prioritised rows of the 2,847-row CSV; R1 498, R2 1,394) are superseded. Every baseline row (2,738 in the 18:34 master) has a priority or a listed scope status, so the former open node ON-13 stays closed.

## 3. Splitting the overloaded R2

### 3.1 The problem

**Sync pass (2026-11-18, evening).** After Phase 8 correction round 3, R2 holds 648 scheduled rows (647 + N-111, D-083 (1); 649 with N-013 after D-084 (3)) and 669 more rows proposed for R2 are held under D-079 (Feature_Prioritization.md §12.3). The size problem below is answered mainly by the hold, not by the split; the split is kept so that, if DT-002 confirms the held rows, they fall into a half by the same rule. The table below is the correction-round-2 history.

Phase 8 put 1,399 rows in R2 (after its correction round 1) and asked Phase 10 to split it (Feature_Prioritization.md §2.2 "Finding"). Counted again from the CSV with Python (correction round 2):

| Fact | Value | Source |
|---|---|---|
| R2 rows | 1,399 (1,397 P1 + N-002 + N-007) | Feature_Prioritization.csv |
| R2 rows in category B2 Built-in browser | 371 | same |
| of which carry ODM- IDs (read from the 1DM+ 20.0 APK, a third-party repackaged copy) | 301 | same; `onedm_android_apk.md` |
| of which are B-/TDM-/FDM- rows whose `found_in` names 1DM | 56 | `/home/claude/out/baseline_master.csv` column `found_in` |
| of which do not name 1DM | 14 | same |
| All R2 rows with ODM- IDs (all categories) | 759 | Feature_Prioritization.csv |
| Phase 8's earlier wording "368 of them are 1DM+ 20.0 built-in-browser settings" | counted the whole B2 group; by ID, 301 are 1DM+ APK rows | this check |

The risk is not only size. The 1DM+ rows come from a third-party repackaged APK, so some P1 rows may not exist in the genuine app (PRD §10). Board ruling D-079 (5) settles their status: 1DM+ evidence is class D, confidence Low, flagged "repackaged source"; it counts toward no verified or T0/T1 status and **schedules no release item until confirmed on the genuine app** (DT-002 or a genuine APK); the 759 R2 rows that rest on it only are held (D-079's figure; Phase 8 round 3 holds 680 prioritised rows, 669 of them proposed for R2 — the other 89 1DM+-only rows were classed UI copy or APK annex, Feature_Prioritization.md §12.3). The R2a/R2b split below is kept, but a held row enters neither half until it is confirmed (RT-OBJ-002 resolution 4, applied to R2a as well as R2b). Phase 8 itself recommended a split "R2a engine, network, torrent and queues; R2b browser and appearance parity" (Feature_Prioritization.md §2.2).

### 3.2 The split

Rule: whole categories move together, so no FR is split between R2a and R2b (checked: 0 FRs span both). The browser-dependent categories go to R2b; everything that changes download outcomes goes to R2a.

| | R2a — engine and data parity | R2b — browser and interface parity |
|---|---|---|
| Categories (scheduled rows, sync pass) | A1 engine (77), A2 protocols (12), A3 network (49), A4 torrent (47), A6 queues (23), B1 link capture (63), B3 media (22), B5 post-processing (37), B6 scheduling (12), C4 files and storage (40), C6 privacy (14), C7 statistics and diagnostics (22), content detection (3), innovations N-007 voucher and captive-network guard, N-022 waste meter, N-101 thermal back-off, N-111 genuine-copy verifier, N-013 commit card (5; N-013 added by D-084 (3)). A5 has no scheduled R2 row | B2 browser (70), B4 site capture (5), C1 list UI (49), C2 notifications and widgets (26), C3 appearance (16), C5 settings (30), C8 platform integration (22), C9 distribution (4), N-002 link re-capture (1) |
| Rows | 439 (Board ruling D-088 (2026-11-18); 429 after correction round 4; 426 after D-084; 425 in the sync pass; 691 in round 2) | 229 (Board ruling D-088 (2026-11-18); 225 after correction round 4; 223 after D-084; was 708) |
| FRs with scheduled rows | 80 (Board ruling D-088 (2026-11-18); was 80) | 40 (Board ruling D-088 (2026-11-18); was 40) |
| Held pending DT-002 and proposed for this half (D-079) | 202 (Board ruling D-088 (2026-11-18); was 206) | 453 (Board ruling D-088 (2026-11-18); was 463) |
| Scheduled rows with ODM- IDs (1DM+ cited with other evidence) | 3 | 0 |
| Rows with evidence "likely" or "unverified" | 64 (Board ruling D-088 (2026-11-18); was 38) | 62 (Board ruling D-088 (2026-11-18); was 20) |
| Rows whose dependency string names S5 | 22 (all B3, for DRM detection, not the browser) | 75 |
| B3 rows carrying the Extractor Pack dependency | 22 | 0 |
| Main spikes gating it | S1, S19, S16, X4, S2, S3, S10, S20, S6–S8; S4/S11/S12 for B3 rows that need the pack | S5, S9, S6, S8 |
| Why this order | Its rows extend R1's engine, journal, queue and storage; it carries the data-cost rules users depend on (Team 8 needs 5, 6, 9 via Feature_Prioritization.md §3) | Its rows extend R1's browser and UI; N-002 needs R2a's FR-305 (HTML-instead-of-file) (Feature_Prioritization.md §5.2) |
| Order | First | Second; may run in parallel with R2a for a team of four once R2a's FR-305 is done |

Checked with Python (Board ruling D-088 (2026-11-18)): 439 + 229 = 668 = R2; the accepted R2 rows sit in FRs of one half (B1, C2, C4, A1, B5 → R2a; B2, C1, C3 → R2b). Checked with Python (Correction round 4 (Verifier with PR, 2026-11-18)): 0 FRs span R2a and R2b; 429 + 225 = 654 = R2 (the five re-tiered rows joined FRs that already sat in one half: FR-035, FR-062, FR-183 in R2a; FR-215, FR-237 in R2b). Earlier (D-084): 426 + 223 = 649. Innovations follow their FR's home (FR-324 `updater`, FR-333 `net`/`engine-core`, FR-380 `engine-core`/`scheduler`, FR-382 and FR-313 byte accounting → R2a; FR-332 `capture`/`browser` → R2b).

Counts by category are from Feature_Prioritization.csv; the split rule is RD's (this phase), following Phase 8's suggestion.

Follow-up for the Phase 8 re-run (Dependency_Map §8.1): 22 B3 rows in R2a (70 in round 2; the others are now held under D-079 or moved) carry the Extractor Pack dependency string although the pack ships in R4, so each must be checked before the R2a scope freeze. (The former second follow-up, 16 unprioritised rows, is closed: Phase 8 now prioritises every baseline row.)

### 3.3 Roadmap check of GIP C-5 (N-013 commit card in R2) — sync pass

Phase 6 proposed (Global_Innovation_Proposal §7 C-5) shipping the N-013 commit card in R2 with a user-entered tariff only, leaving the tariff pack N-109, the bundle ledger N-015 and the planner N-016 in R5; Phase 8 left it to a roadmap check by PM (Feature_Prioritization.md §12.7, §13). PM check, done with the Chief Architect:

| Question | Answer | Source |
|---|---|---|
| Are its inputs built before R2? | Yes. Byte accounting is R1a (OD-1, approved by D-078; System_Architecture §13.3); size probe and speed estimate are R1a engine rows; metered-network rules are R1a | Feature_Prioritization.md §5.2; System_Architecture §13.3 |
| Does it need anything held or deferred? | No held 1DM+ row, no Extractor Pack, no tariff pack (user enters the price) | GIP §3 S-2; Feature_Prioritization.csv N-013 |
| Which half? | R2a (data-cost rules, next to N-022 waste meter, FR-382) | §3.2 rule |
| Does it change a gate? | R2a exit gains one item: the S-2 criteria of GIP §3 (including "unknown size shows no cost", C-10) on the R2a test set | §4.3 |
| Effect on size | +1 row (R2a 426, R5 25) if PR moves it | — |

**Verdict: fits R2a.** The move itself (N-013 and FR-313 from R5 to R2) is a Phase 8 change; it was proposed to PR and not made in the sync pass. **Made by Board ruling D-084 (2026-11-18) (3):** counts in this file now include it (R2a 426, R5 25); R2a exit item 7 added (§4.3).

## 4. Gates: entry and exit criteria per release

Rules for every gate: the Board marks the gate (APPROVED, APPROVED WITH CONDITIONS, REJECTED); the sponsor decides (D-007, Research_Standards §27). A release ships with 0 open blockers and 0 open critical defects (Quality_Acceptance_Standards §1). Every result needs a stored record (Quality_Acceptance_Standards §4). Test-level entry and exit criteria are in `../12_TESTING/Testing_QA_Plan.md` §7.

Items removed from the build plan's exit criteria, with the reason:

| Build-plan criterion | Release | Treatment | Reason |
|---|---|---|---|
| "Internal security review against the §7.5 list, no critical item open" | R1 (BP §5.3 exit 8) | Replaced by: every NFR-SAF-01…06 acceptance test for the release's scope passes, checked by the Chief Architect (BD-06) | Dedicated security research DEFERRED (Directive Part 6; Research_Standards §25); the six §24 considerations stay (§24) |
| "External penetration test of WebView, intents and file handling, no critical item" | R2 (BP §5.4) | Not a gate. Kept only the §24 checks: WebView file/content access off and mixed content blocked (NFR-SAF-02), manifest review and scripted intent tests of exported components (NFR-SAF-04, TC-01083), safe-extraction suite (NFR-SAF-06). Fuzzing removed (correction round 2) | Security review and security testing DEFERRED (§25); System_Architecture §9.7 |
| "First real sale with a licence key" | R2 (BP §5.4) | Removed | Payment OUT OF CURRENT SCOPE (Directive Part 6; D-040) |
| "Sandbox escape test with no success" | R4 (BP §5.6) | Not a gate; the plug-in sandbox structure (ADR-012) is tested for function only | Sandboxing is listed as deferred security research (§25) |
| Signed update manifest with offline key and pinned keys; signed plug-in repository; signed pack/rule manifests | R1, R4 (BP §3.12, §9.1; full build plan §9.3) | Not built and not tested. Update checks are TLS, SHA-256 match and Android's own signer rule only | Supply-chain security DEFERRED (§25); System_Architecture §9.7 items 4–6; OD-4 (approved by sponsor ruling D-078) |

### 4.0 Spikes as gates (correction round 3)

A spike is a gate for the first release that needs its answer, not for R0 as a whole (RT-OBJ-012, -013, -014). A failed spike reopens the named ADR before that release's scope freeze. "Freeze" = the release's scope is fixed and build starts; "accept" = the release's exit check.

| Spike | Question (SPIKES/DEVICE_SPIKE_REQUESTS.md) | State 2026-11-18 | Gate | ADR reopened on failure |
|---|---|---|---|---|
| S2 device part | Real power cut and journal durability | JVM part INCONCLUSIVE (partial PASS: 55/55 SHA-256 after 1,306 kills); device part not run | R0 exit (before R1a freeze) | ADR-004 |
| S1, S19 | Random writes through SAF/FUSE; pre-allocation and volumes | X3 on ext4 only (INCONCLUSIVE for phones) | R0 exit | ADR-006 |
| S6, S7, S8 | UIDT across OEMs; FGS in Doze and the 6 h limit; stopped state after swipe | Not run | R0 exit — **entry condition of the R1a freeze**, not only of acceptance (RT-OBJ-013) | ADR-005 |
| S16 device part + OkHttp tests OT-1…OT-6 | OkHttp 5 segmentation, SOCKS5, proxy leak, timeouts | JDK clients only (INCONCLUSIVE); OkHttp not fetched. OT-1…OT-6 need no device and run on the JVM as soon as the dependency can be fetched (RT-OBJ-014) | OT-1…OT-6: R0 exit; device part: before FR-032 is accepted (R1a exit) | ADR-002, ADR-003, ADR-019 |
| S15 | Self-update via PackageInstaller, incl. update of an unverified app with the advanced flow on and off (D77-4) | Not run | R1a exit (updater features) | ADR-015 |
| S18 | Baseline of ADM, 1DM, FDM; ADM settings inventory | Not run | R0 exit (PS thresholds; ADM parity list) | — (Performance_Standards) |
| S9 | Arabic text at targetSdk 36 | Not run | R1a exit | — (UI) |
| S17 | Android 17 memory limiter | Not run | R1a exit | ADR-016 |
| S3 | Torrent wrapper on 16 KB-page devices | Not run | R1b freeze | ADR-007 |
| S5 | WebView capture limits | Not run | R1b freeze | ADR-008, ADR-018 |
| S11 | FFmpeg build and Media3 coverage | Not run | R1b freeze (HLS/DASH merge) | ADR-011 |
| S10, S20 | Multi-network binding; Cronet/HttpEngine | Not run | R2a entry | ADR-002 (lane), ADR-005 |
| S4, S12 | yt-dlp on Android; IPC and legal separation | Not run | R4 entry | ADR-009, ADR-010 |
| S13 | Formerly "developer registration from Yemen" | **No longer a gate (D-077).** Reduced to a key-custody check: package names frozen, keys generated and backed up in two places, recovery tested once | R0 exit (key custody only) | — |
| X2, X4, X5, X6 | Journal cost, rate limiter, captive portal, multi-mirror | PASS on the JVM (X4 at 0.1 s burst only) | Done (design inputs) | — |

### 4.1 R0 Foundations (reduced in correction round 3)

| Entry | Exit (all required) | Source |
|---|---|---|
| Phase 11 approval by the sponsor (SP-1) | 1. A written verdict for every spike gated at R0 in §4.0 (S1, S2 device part, S6, S7, S8, S18, S19, OkHttp OT-1…OT-6). The other spikes are **not** R0 exit conditions; each gates the release named in §4.0 | BP §5.2 exit 1 (narrowed, RT-OBJ-012) |
| | 2. Signed ADM parity list for R1a from the ADM 14.0.x device inventory (DT-001), with the yes/no answers BP §5.2 lists (proxy, retry, timeout, buffer, checksum algorithms, backup format); T0 rows without ADM evidence re-tiered or closed (RT-OBJ-007) | BP §5.2 exit 2; SP-9; RT-OBJ-007 |
| | 3. Licence scan of the R1a dependency set (all permissive; NFR-COMP-08). The lawyer's written opinion on strategy (b) is **no longer an R0 exit**: it gates R4 (SP-5, Extractor Pack) and is requested in R0 so that it is ready in time | D-076 (a); BP §5.2 exit 3 (moved) |
| | 4. Package names frozen; signing keys (core, Extractor Pack) generated and backed up in two places, recovery tested once. **No developer registration and no registration attempt (D-077).** A dated revisit point for D-077 is set before the first public release (Release_Strategy RS-D3) | BP §5.2 exit 4 as changed by D-077; Version_Changes D77-8 |
| | 5. Prototype: a segmented download resumes after kill -9 on three storage back-ends | BP §5.2 exit 5 |
| | 6. PS thresholds fixed from S18 and written into Performance_Standards (rule 5) | Performance_Standards §1 rule 5 |
| | 7. ADR-002…ADR-006, ADR-016, ADR-019 re-read against the R0 verdicts; each accepted or reopened. (ADR-007, -008, -011, -018 are re-read at the R1b freeze) | System_Architecture §10 |
| | 8. Engineering base: module-graph check, CI with licence scan, SBOM, 16 KB alignment, product fault-injection server, reference devices and media | BP §12 E |
| | 9. Device set declared: the sponsor states which phones he can actually test on (Q3) and whether Q7 (Huawei) applies; every device-dependent exit criterion below uses that set (RT-OBJ-012) | PRD §9; RT-OBJ-012 |
| | 10. Velocity pilot: rows and test cases delivered per week, measured on the R0 prototype work, and R1a re-estimated from it before the R1a freeze (§5.3 method brought forward) | RT-OBJ-012 |

### 4.2 R1a Download core

**R1a freeze conditions (sync pass; from Feature_Prioritization.md §12.2, proposed there to this roadmap and adopted here).** The R1a scope (343 rows, 73 FRs after Board ruling D-088 (2026-11-18); 346 rows, 73 FRs after correction round 4) is frozen — fixed, and build starts — only when all four hold:

| # | Freeze condition | Where it is checked |
|---|---|---|
| F-a | Velocity measured in R0 and the R1a estimate re-done from it (§5.3 method) | R0 exit 10 |
| F-b | Device results of S6 and S7 (background survival, six-hour limit) and DT-001 (ADM device inventory) in hand | §4.0; R0 exit 1, 2; `PROJECT_CONTROL/DEVICE_TESTS/DT-001.md` |
| F-c | Board ruling D-088 (2026-11-18): the 51 P0 rows of R1a (43) and R1b (8) in Feature_Prioritization.md §18.3 — the §17.3 list less B-0579, C-0062, C-0206 (now P1) plus the 13 recorded T0 exceptions of D-088 (1) (W5; provisional until DT-001) — re-checked or closed; the W5 rows and C-0142, C-0467 go first to DT-001. Earlier: Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: the 45 P0 rows of R1a (40) and R1b (5) with weak evidence in any evidence column — status likely/unverified, a Tier 1 NOT FOUND or CONTRADICTED result, a stale merge link re-checked to PARTIAL or NOT FOUND, or a T0 row with no admissible ADM evidence (Feature_Prioritization.md §17.3) — re-checked or closed; the five T0 rows without admissible ADM evidence (B-0579, C-0062, C-0142, C-0206, C-0467) go first to DT-001. Earlier: the 17 R1a rows still "likely" or "unverified" (15 likely, 2 unverified; all P0; listed in Feature_Prioritization.md §2.1) re-checked or closed. Board ruling D-084 (2026-11-18) (4): the CSV `evidence_status` column is the source of truth; the earlier figure 24 also counted the 7 R1a innovation rows ("proposal") | Entry row 3 below |
| F-d | A beta criterion reachable without Google registration (D-077: free limited distribution covers ≤ 20 devices; direct APK works until the global verification phase) | Exit 6 below |

| Entry | Exit (all required) | Source |
|---|---|---|
| R0 exit met, including S6/S7/S8 verdicts (freeze condition, RT-OBJ-013) | 1. ≥ 95% of the signed R1a ADM parity list passes; the rest is in the exceptions register with a reason | BP §5.3 exit 1; G8 |
| R1a scope = the 343 R1a rows of Feature_Prioritization.csv (Board ruling D-088 (2026-11-18); 346 after correction round 4, 350 before) (Phase 8 correction round 3 removed string, permission and non-feature rows and applied the P0 exception list: A-0018, A-0019, C-0368, C-0505, C-0510 not features; C-0515 excluded; C-0407 → R2; RT-OBJ-003, -007; C-6) and freeze conditions F-a…F-d met | 2. 10,000 random kill/resume cycles: 100% byte match (PS-06) | BP §5.3 exit 2; NFR-REL-01 |
| The P0 rows with evidence "likely" or "unverified" re-checked or closed; no row whose only evidence is the repackaged 1DM+ copy (D-079 (5)) | 3. Power cuts on every device of the declared set (count per device fixed in R0 from the S2 device result; build-plan figure 200 on 3 devices kept as the target where the set allows): 0 silently corrupted files | BP §5.3 exit 3; NFR-REL-01; RT-OBJ-012 |
| Velocity re-estimate done (R0 exit 10) | 4. 72-hour soak on the declared device set: no lost download; every kill detected and explained | BP §5.3 exit 4; NFR-REL-09 |
| User-visible fallbacks written for each background failure (e.g. "6-hour limit reached — tap to continue"; clipboard offered when the app opens, B-0029 re-worded; overlay rows only after the restricted-setting check) | 5. Manual Arabic and English TalkBack pass on every R1a screen: 0 blocking issues; 0 first-class RTL defects | BP §5.3 exit 5; NFR-A11Y-07; NFR-RTL-01; RT-OBJ-013 |
| | 6. **Closed test reachable without registration (replaces "beta with ≥ 200 testers", C-2):** direct-APK test build to testers recruited by the sponsor; crash-free ≥ 99.5% and ANR < 0.2% (PS-11) over a minimum number of user sessions fixed in R0 [proposal; not a measured figure]. Where testers are in a country with verification enforced, they install by the advanced flow or ADB, or through a free limited-distribution account (≤ 20 devices, no ID, no fee — Google help 16561738); whether that account is compatible with D-077 is a sponsor question (D77-9) | BP §5.3 exit 6 as changed; D-077; RT-OBJ-009 (4) |
| | 7. Base APK per ABI within the target fixed in R0 (build-plan proposal < 25 MB, PS-12) | BP §5.3 exit 7 |
| | 8. NFR-SAF-01…05 acceptance passes for R1a scope | NFR §12; §24 |
| | 9. Quality standards 1–13 for R1a scope; every P0/P1 test case of R1a FRs designed and executed with a record; each test that cites a row exercises that row (RT-OBJ-011); spike-defect tests TC-00602…TC-00608 green; RT-1 proxy conformance green for every R1a transport (ADR-019) | Quality_Acceptance_Standards §2–§3; PEP §9 |
| | 10. PS thresholds met on the declared devices; 0 bytes on a forbidden network (PS-15 b) | Performance_Standards; NFR-DATA-01 |
| | 11. S15 verdict, including the refused-update case of an unverified app (advanced flow on and off); the updater's fallback (ADR-015 item 9) shown to work | ADR-015; D77-4 |

### 4.2b R1b ADM parity — torrent, browser, streams

| Entry | Exit (all required) | Source |
|---|---|---|
| R1a shipped (or R1a accepted, for a team of four working in parallel) | 1. ≥ 95% of the R1b share of the signed ADM parity list passes | BP §5.3 exit 1 |
| S3, S5, S11 verdicts; ADR-007, ADR-008, ADR-011, ADR-018 re-read and accepted | 2. DRM pages refused 100% (NFR-LEG-01); hosts-list ad blocking only (OD-6, approved by D-078) | NFR-LEG-01; ADR-018 |
| Overlay restriction for sideloaded apps verified against platform documentation (RT-OBJ-013 (3)) | 3. Torrent: IP visibility disclosed; Wi-Fi-only and metered rules honoured, 0 bytes on a forbidden network | ADR-007; NFR-DATA-01 |
| | 4. WebView file/content access off and mixed content blocked, 100% (NFR-SAF-02) | NFR-SAF-02 |
| | 5. All R1a gates still pass (regression) | Quality_Acceptance_Standards §3 |

### 4.3 R2a Android parity — engine and data

| Entry | Exit (all required) | Source |
|---|---|---|
| R1a and R1b shipped | 1. ≥ 90% of the R2a share of the unified Android list passes (BP's ≥ 90% applies to R2 as a whole; applying it to each half is RD's proposal) | BP §5.4 |
| S10 and S20 verdicts (multi-network, HTTP/3 lane) | 2. Crash-free ≥ 99.5% in public beta (PS-11) | BP §5.4 |
| Each of the 22 B3 rows with the Extractor Pack dependency checked: ships in R2a only if it needs no pack | 3. Published performance comparison with ADM, 1DM and FDM on the same device, with method (PS-01…PS-05; Performance_Standards §5) | BP §5.4 |
| The 206 held rows proposed for R2a (D-079 (5), D-082 (1)) enter only when confirmed on the genuine app (DT-002 or a genuine APK); the 3 scheduled ODM- rows (1DM+ cited with other evidence) re-checked (RT-OBJ-002 (4)) | 4. RT-1 proxy conformance green for SOCKS5 and authenticated proxies; multi-network: 0 bytes on a forbidden network (NFR-DATA-01) | PEP §6; NFR-DATA-01 |
| | 5. All R1 gates still pass (regression) | Quality_Acceptance_Standards §3 |
| | 6. FR-324 genuine-copy verifier (N-111): hash and signing-certificate verdicts correct on 100% of fixtures, offline (TC-01117); no verdict on third-party software (D-083 (1)) | FR-324; D-083 (1) |
| | 7. FR-313 commit card (N-013, user-entered tariff): FR-313 criteria and the S-2 criteria of Global_Innovation_Proposal §3 (including "unknown size shows no cost", GIP C-10) pass on the R2a test set (§3.3; D-084 (3)) | FR-313; GIP §3 S-2 |

### 4.4 R2b Android parity — browser and interface

| Entry | Exit (all required) | Source |
|---|---|---|
| R1a and R1b shipped; R2a's FR-305 accepted (for N-002) | 1. ≥ 90% of the R2b share of the unified Android list passes (RD's proposal, as for R2a) | BP §5.4 |
| S5 verdict; capture threshold PS-24 fixed | 2. Browser capture rate meets PS-24 on the S5 page set; 100% of DRM pages refused (NFR-LEG-01) | PS-24; NFR-LEG-01 |
| The 463 held rows proposed for R2b (296 of them B2) stay held under D-079 (5) until confirmed on the genuine 1DM app; rows not found there are closed, not built | 3. WebView file/content access off and mixed content blocked, 100% (NFR-SAF-02, TC-01084; no wider hardening checklist, §25); incognito leaves no data (NFR-PRIV-07) | PRD §10; NFR |
| | 4. Crash-free ≥ 99.5% in public beta | BP §5.4 |
| | 5. All R1a, R1b and R2a gates still pass | Quality_Acceptance_Standards §3 |

### 4.5 R3 Desktop parity

| Entry | Exit (all required) | Source |
|---|---|---|
| R2a and R2b shipped | 1. ≥ 85% of the portable list passes | BP §5.5 |
| P2 group FRs split into row-level criteria and test cases | 2. AriaNg drives the app without modification | BP §5.5; ADR-013 |
| ADR for the archive library recorded (ON-4) | 3. Site grabber passes on 50 reference sites | BP §5.5 |
| | 4. 72-hour soak with the API server running | BP §5.5 |
| | 5. Safe-extraction suite: 0 escapes (NFR-SAF-06); served API without credentials returns 401 in 100% of calls (NFR-SAF-02) | NFR §12 |

### 4.6 R4 Universal sources and plug-ins

| Entry | Exit (all required) | Source |
|---|---|---|
| R3 shipped | 1. An extractor fix reaches users ≤ 72 hours after the upstream yt-dlp release | BP §5.6 |
| Lawyer opinions SP-5 (pack; requested in R0, no longer an R0 exit) and SP-6 (debrid and hosters) in writing; legal-review-held rows (Circumvention_Exclusions.md) released only by that opinion | 2. Three third-party plug-ins work with the SDK alone | BP §5.6 |
| S4 and S12 verdicts; ADR-009, ADR-010, ADR-012 accepted; `hosters` design recorded (ON-5) | 3. Pack size and extraction time within the S4 limits (PS-23); EJS solve time retired 2026-11-18 (no challenge solver ships) | BP §5.6 |
| | 4. Tokens and passwords meet NFR-SAF-01; revoked tokens leave storage | A5 FR criteria |

### 4.7 R5 Signature innovations

| Entry | Exit (all required) | Source |
|---|---|---|
| R4 shipped (BP order); success and correctness measure written for each innovation before build — for the signature ideas, the per-signature criteria of Global_Innovation_Proposal §3 (S-1…S-12, field 10) that go beyond Phase 8 are adopted as these measures (GIP C-10, applied in the sync pass), e.g. S-2 "unknown size shows no cost", S-1 per-format parsing accuracy, S-7 "no credential in exported files"; they become row-level criteria and test cases when the rows are scheduled (D-083 (2)) | 1. Each innovation's predefined success measure measured in beta | BP §5.7 |
| ≥ 10 Yemeni users recruited per feature (SP-10) | 2. Usability test with ≥ 10 Yemeni users per feature reaches the task-success rate of Testing_QA_Plan §6.6 | BP §5.7; Testing_QA_Plan |

## 5. Duration estimates (labelled; not commitments)

### 5.1 Source and assumptions

Every number in this section is the build plan's own estimate, tagged **[estimate]** there, with a stated margin of ±30%. The build plan says: "No productivity measurement exists in the reports" (BP §5, "assumptions"). This roadmap adds no duration of its own.

| Assumption (BP §5) | Text |
|---|---|
| A1 | Scenario (i) solo developer with AI agents: one full-time expert Android engineer using AI coding agents daily, with part-time external help (designer, Arabic reviewer, lawyer). The bottleneck is device testing and review, not writing code |
| A2 | Scenario (ii) team of four: engine and network engineer, two Android engineers (UI and platform), one QA and release engineer; the team also uses AI agents; product, design and legal are part-time outside the four |
| A3 | Client decisions D1–D6 are settled in Phase 0 without delay; every week of delay is added as is |
| A4 | The parity list of each phase is the confirmed report rows after the Board corrections, minus the exceptions register |
| A5 | For the team, Phase 4 and Phase 5 can overlap partly, which shortens the total [estimate] |
| A6 | Continuous tracks (BP §5.8) run throughout; their time is inside the phase figures |
| A7 | Each spike is bounded to 2–5 working days [estimate] (BP §6) |

### 5.2 Estimates by release

| Release | Build-plan phase | Solo + AI agents, weeks [estimate] | Team of four, weeks [estimate] | Source |
|---|---|---|---|---|
| R0 | Phase 0 | 6–8 | 4–5 | BP §5.1 |
| R1a + R1b together | Phase 1 | 18–22 (both halves together) | 10–12 (both halves together) | BP §5.1 |
| R2a + R2b together | Phase 2 | 16–20 (both halves together) | 9–11 (both halves together) | BP §5.1 |
| R3 | Phase 3 | 20–26 | 12–15 | BP §5.1 |
| R4 | Phase 4 | 18–24 | 10–14 | BP §5.1 |
| R5 | Phase 5 | 12–16 | 7–9 | BP §5.1 |
| **Total R0–R5** | | **90–116** | **52–66** | BP §5.1 (sums checked: 6+18+16+20+18+12 = 90; 8+22+20+26+24+16 = 116; 4+10+9+12+10+7 = 52; 5+12+11+15+14+9 = 66) |
| R1a alone, R1b alone, R2a alone, R2b alone | — | **No estimate** | **No estimate** | No source gives one; a split by row count would be an unsupported assumption. R1a is re-estimated from the R0 velocity pilot (§4.1 exit 10) |
| R5+ (63 P3), Unscheduled (96 P4; 83 before Board ruling D-088 (2026-11-18)), 666 rows held under D-079 (680 before) | — | **Not estimated** | **Not estimated** | Outside BP §5.1 |
| Calendar dates | — | **None** | **None** | Start depends on SP-1…SP-5; no date can be supported |

### 5.3 Why the estimates may not fit the current scope

These are reasons to re-estimate, not new numbers.

| # | Issue | Effect | Source |
|---|---|---|---|
| E1 | The build plan sized its phases on its own scope lists (BP §5.3–§5.7). Board ruling D-088 (2026-11-18): Phase 8 now assigns 443 rows to R1 (R1a 343 + R1b 100), 668 to R2 (R2a 439 + R2b 229), 533 to R3 and 173 to R4, with 655 more held for R2. Before D-088: Phase 8 (after correction round 3 and the sync pass) assigns 446 rows to R1 (R1a 346 + R1b 100) and 654 to R2 (R2a 429 + R2b 225; correction round 4), with 669 more held for R2 under D-079, from the 2,738-row baseline (2,863 CSV rows) | Whether 18–22 / 10–12 weeks covers 446 R1 rows and 16–20 / 9–11 weeks covers 654 R2 rows (up to 1,323 if DT-002 confirms every held row) is UNKNOWN; no productivity measurement exists | BP §5.1, §5.4; Feature_Prioritization.md §2.2; Feature_Prioritization.csv |
| E2 | The ADM device inventory may add rows | BP lists "scope growth from the ADM inventory" as a Phase 1 risk | BP §5.3 risks; §10 risk 11, 12 |
| E3 | Device spikes not yet run; a failure (S1, S6, S2 device part) changes the design | BP §5.2 risks | BP §5.2; §6 last line |
| E4 | Sponsor and lawyer turnaround are outside the team's control (registration removed: D-077) | Added week for week (A3) | BP §5 assumption |
| E5 | Re-verifying the 666 held rows (655 proposed for R2; Board ruling D-088 (2026-11-18); 680 / 669 before) against the genuine 1DM app (DT-002) is new work not in the build plan | Not estimated | PRD §10; §3 above |
| E6 | Wave 2–6 work and the Phase 5–10 re-runs (D-075) are outside these figures | Not estimated | D-075 |
| E7 | The build-plan schedule (R0 6–8 + R1 18–22 weeks solo [estimate]) puts R1 after the start of 2027, inside Google's global verification rollout ("expanded globally … in 2027") | Testers and first users of R1a/R1b may already need the advanced flow or ADB (D-077) | RT-OBJ-009; Google help 16561738 |

Re-estimation method (not a number): first in R0 (velocity pilot, §4.1 exit 10) for R1a; then at the R1a gate, measure delivered rows and test cases per week for R1, then re-estimate R2a, R2b and later releases from that rate; publish the method with the figure (Research_Standards §9c applied by analogy).

## 6. Continuous tracks

| Track | Activity | Cadence [estimate] | Source |
|---|---|---|---|
| Quality | Release gates; soak per manufacturer; corpus of real-world server misbehaviour | Every release; monthly soak | BP §5.8 |
| Licence and dependency review | Licence scan, SBOM, dependency review | Weekly automated | BP §5.8 (the external penetration-test and fuzzing parts of that track are DEFERRED, §25; removed in correction round 2) |
| Localisation | Native-speaker Arabic review; pseudo-locale and forced RTL in CI; Arabic help content | Every release | BP §5.8; NFR-L10N-03 |
| Extractor maintenance | Track yt-dlp releases; daily automated run on reference sites; publish T1 rules | Daily automated; publish as needed | BP §5.8; Maintenance_Strategy.md |
| Platform | Follow Android 18 previews; yearly targetSdk raise; developer-verification dates | Quarterly | BP §5.8; Maintenance_Strategy.md |
| Legal | Complaint log; review of marketing wording | Monthly | BP §5.8 |

## 7. Roadmap risks

| # | Risk | Effect on the roadmap | Mitigation in this roadmap | Source |
|---|---|---|---|---|
| RR-1 | Phases 1, 2, 5, 6, 7 exist only as drafts with open gates (IR-02: Phase 1 and 6 REJECTED, 2, 5, 7 ACCEPTED WITH CONDITIONS — recommendations) | Priorities, implementation classes and channel decisions may change; R-release contents are provisional | Re-run gate before the R1a scope freeze; open nodes listed | Dependency_Map §7; Phases_1_7_Independent_Review §9 |
| RR-2 | 1DM+ rows from a repackaged APK | R2 scope may shrink | Held under D-079 (5); R2a and R2b entry gates admit only rows confirmed on the genuine app | PRD §10; D-079; RT-OBJ-002 |
| RR-3 | Device spikes fail | ADRs reopen; R1a slips | Spikes are gates of the release that needs them (§4.0); S2, S6–S8, S1 first | BP §6; RT-OBJ-013 |
| RR-4 | **No developer registration (D-077) meets verification enforcement**: from 30 Sep 2026 in the first countries (Indonesia, Singapore, Thailand on Google's page; Brazil per team7 §4 — conflict RT-OBJ-019 open) and globally in 2027, apps of unverified developers are "unavailable for new installation" on certified devices; updates may fail when the advanced flow is off (team7 §4 [K]) | New users of R1a and later need the advanced flow (one-time setup) or ADB; Play and participating stores closed; reach falls for non-technical users | Accepted risk (sponsor decision). Paths kept open: direct APK with advanced-flow and ADB help; free limited distribution (≤ 20 devices) for testers, subject to D77-9; keys kept so registration stays possible (D77-8); refused-update fallback (ADR-015 item 9); dated revisit of D-077 before the first public release (Release_Strategy RS-D3) | D-077; Google help 16561738; FS-R1, FS-R2; Version_Changes D77-1…D77-12 |
| RR-5 | Lawyer rejects GPL separation | R4 content | Permissive pack with the same IPC contract | ADR-009 |
| RR-6 | Estimates do not fit Phase 8 scope (E1) | Total longer than 90–116 / 52–66 weeks | Re-estimate at the R1 gate from measured rate | §5.3 |
| RR-7 | Solo developer is a single point of failure; one sponsor holds the signing key and the only test phones | Everything | Key succession, documentation, part-time second reviewer; device set declared in R0 | BP §10 risk 22; RT-OBJ-012 |
| RR-8 | Libraries chosen but not exercised (OkHttp 5, jlibtorrent, Chaquopy, own FFmpeg build) | ADR reopens late | OT-1…OT-6 at R0 exit; a "library unavailable" fallback row in ADR-002, -007, -010, -011, -019; S3/S11 at the R1b freeze; S4 at R4 entry | RT-OBJ-014 |
| RR-9 | Background limits (6 h `dataSync`, exact alarms, stopped state) break night downloads | Core Yemeni scenario fails silently | S6–S8 before the R1a freeze; user-visible fallbacks as an R1a entry condition | RT-OBJ-013; ADR-005 |

Cross-reference (C-17): the feasibility risks FS-R1…FS-R14 (`07_FEASIBILITY/Technical_Feasibility.md` §5) and the Red Team risks RR-RT-… (`07_FEASIBILITY/Risk_Register.md`) are the register of record; RR-1…RR-9 above are their roadmap view. FS-R1/FS-R2 ↔ RR-4; FS-R3 ↔ RR-9; FS-R4/FS-R6 ↔ RR-5; FS-R8 ↔ RR-8; FS-R9 ↔ RR-8 (OT-3); FS-R10 ↔ R0 exit 9; FS-R12 ↔ RR-6; FS-R14 ↔ RR-1. Merging FS-R1…FS-R14 and RR-1…RR-9 into Risk_Register.md is for the Risk Register owner (Phase 5), not done here.

## 8. Count sync with Phase 8 (correction round 3)

**Status: SYNCED (sync pass, PM with the Chief Architect, 2026-11-18, evening).** Phase 8 correction round 3 finished at 18:58 (AUTONOMOUS_PLAN.md log). Every count in §2, §3, §4, §5 and the exit check is now recomputed with Python from `Feature_Prioritization.csv` (2,863 rows) and `Functional_Requirements.md` (FR-001…FR-384): (1) R1a 350 / R1b 101 — Phase 8 applied the split by category and also moved FR-384 (HLS/DASH) and the overlay rows into R1b; (2) R2a 425 / R2b 223 scheduled, with 206 / 463 held under D-079 (5); (3) FR counts per release in §2. One change after Phase 8: N-111 (FR-324) moved P3 R5 → P1 R2a by D-083 (1). The split rule (by category) is unchanged. *Re-synced after Board ruling D-084 (2026-11-18): R2a 426 (FR-313 / N-013 added), R5 25, R5+ 63, legal review 15, prioritised 2,609.*

*Earlier status (18:49, correction round 3): "TO SYNC" — counts were those of the 18:27 CSV (R1 498, R2 1,394, R3 485, R4 165, R5 29, R5+ 68, Unscheduled 82). Superseded.*

## Phase 10 exit check

Research_Standards §27, Phase 10 exit gate: "Dependency map complete; no unsupported timelines." Re-done by RD on 2026-11-18 in correction round 2, against the files as they stand after this round. This is RD's self-check; it is not a Board or sponsor decision. RD wrote the files it checks, so this check is not independent (§15); the previous version of this section overstated the result (re-review claim #29, OUTDATED).

| Condition | Verdict | Evidence |
|---|---|---|
| Dependency map complete — coverage | **Met.** *Sync pass: every active FR of FR-001…FR-384 (381 of 381; FR-382…FR-384 added, FR-277, FR-297, FR-304 emptied) and every NFR (80 of 80; NFR-REL-11, NFR-COMP-09, NFR-LEG-03 added to Dependency_Map §8.3).* Round 2 wording: every FR-001…FR-381 (381 of 381), every NFR (77 of 77, NFR-PRIV-08 added), every ADR ADR-001…ADR-019 (19 of 19; ADR-018 and ADR-019 were missing before this round), 20 modules, spikes S1–S20 and X2–X6, 7 spike defects and 11 sponsor actions have a sourced place. ADR-018 is linked to FR-103, FR-108, FR-116, FR-128, FR-132; ADR-019 decides FR-032, FR-037, FR-043, FR-044, FR-045, FR-377 and binds 193 FRs in all through DR11; S16's silent SOCKS bypass is recorded on FR-032, FR-037, NFR-PRIV-08 and defect 7 | Dependency_Map §1–§4, §8.2, §8.3, §9.1 rules 8–9, §11 (Python counts) |
| Dependency map complete — correctness | **Partly met.** The FR table is still derived mechanically from Phase 8's category-level dependency strings. The wrong edges the re-review found (FR-373, FR-318) and four more found in a hand review of all 33 split FRs (FR-349, FR-352, FR-360, FR-367) are corrected. The 34 innovation FRs and the 315 non-split FRs were not reviewed by hand; inherited category edges may still be wrong (e.g. FR-176, a P4 archive group, carries the HTTP/3 lane from its category string) | Dependency_Map §9.1 rule 9, §11.3 |
| Dependency map complete — resolution | **Not met.** *Sync pass: 109 of 381 active FRs (28.6%) depend on at least one of 13 open nodes (recomputed: FR-108/FR-116 no longer count, OD-6 approved by D-078; FR-277/FR-304 emptied; FR-384 added; FR-070/FR-357/FR-358 still count for the lawyer review). 87 FRs carry rows held under D-079.* Round 2 wording: 112 of 381 FRs (29.4%) depend on at least one of 13 open nodes or on an overnight decision (OD-6 for FR-108/FR-116; OD-8 for FR-357/FR-358). The open nodes are named, not hidden; most need Phases 2, 5, 6, 7 or a Phase 8/9 re-run, lawyers or the sponsor | Dependency_Map §7, §11 |
| **Condition 1 overall** | **PARTLY MET.** Complete as an inventory of dependencies; not complete as a verified, resolved dependency graph. RD does not claim the condition is met | — |
| No unsupported timelines | **Met, with a reservation.** No calendar date is given. Every duration is the build plan's own estimate, tagged [estimate] with ±30% and its assumptions (BP §5.1; re-review claims #21–#22 CONFIRMED). No duration was created: R2a and R2b have no separate estimate; R5+ and P4 are not estimated. Reservation (re-review N-10): the estimates are the build-plan author's judgement, not measurements ("no productivity measurement exists"), and were sized on the build plan's scope, not on Phase 8's 451 R1 (R1a 350 + R1b 101) and 648 R2 rows (sync pass; 498 and 1,399 in round 2), so their fit is UNKNOWN (§5.3 E1, now with current counts). The Board should read 90–116 / 52–66 weeks as indicative only. Re-estimation method at the R1 gate is defined | §5 |
| Scope (security, payment) | **Met after this round.** Excluded security work removed from all five Phase 10 files (list in the Correction log); only the six §24 items and the OD-4 update checks remain (OD-4 approved by sponsor ruling D-078). No payment item is scheduled | Correction log; System_Architecture §9.7 |
| Test cases (deliverable of this phase, not a §27 exit condition) | **Sync pass: met for P0 and P1; P2–P4 deferred by Board ruling D-083 (2); nothing executed.** 1,117 cases (767 PLANNED, 49 HELD, 301 RETIRED; TC-01117 added for FR-324). Active case per FR: P0 87/87, P1 157/201 (44 more have only HELD cases, whose rows wait for DT-002), P2 8/33, P3 8/38, P4 0/22. NF-5 closed: TC-00137 and TC-00074 now test their whole criterion (PARTIAL → full). Round 2 wording: **Met for P0 in design; mostly met for P1; not met for P2–P4; nothing executed** (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1). 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run | Testing_QA_Plan header, "Test design status (correction round 2)"; final check NF-1 |
| Entry condition (Phase 9 accepted) | **Not met.** Phase 9 not accepted (D-075 itself approved by D-078); Phases 1, 2, 5, 6, 7 exist as drafts with open gates | Header; Dependency_Map ON-1, ON-9…ON-11 |
| Independent review | **Not met for this round.** IR-01 reviewed the previous version (Phase 10: REJECTED — FURTHER WORK REQUIRED, recommendation only); correction round 2 has not been re-reviewed | Research_Standards §15; re-review §8 |

**Result of the exit check: NOT MET as a whole.** Condition 1 (dependency map complete) is PARTLY MET: coverage complete including ADR-018/ADR-019, correctness partly reviewed, resolution not complete (112 FRs on open nodes or pending decisions). Condition 2 (no unsupported timelines) is MET with the reservation that the only durations are unmeasured build-plan estimates. RD's recommendation to the Board (the Board decides, then the sponsor): do not mark the Phase 10 gate passed on this self-check. At most, after an independent re-review of this round, "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)" with these conditions: (1) the 13 open nodes are carried into the Phase 11 package as named conditions (OD-1…OD-4 and OD-6…OD-8 were approved by sponsor ruling D-078; OD-5 stays open until device tests); (2) a hand review of the innovation FRs and of the category-level edges before the R1 scope freeze; (3) the 13 OUTLINE and 4 facet-only P1 designs completed before R2 test entry, and the 2 PARTIAL P0 matches (FR-074.1, FR-046.1) completed before R1 test entry (*done in the sync pass, NF-5*) (P0 designs: 330 of 330 done); (4) Phases 1, 2, 5, 6 and 7 pass their gates before the R1a scope freeze; (5) the build-plan estimates are re-estimated from the R0 velocity pilot and again at the R1a gate.

## Correction log

### Correction round 2 (RD, 2026-11-18, after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`)

Files changed (each marked "DRAFT — revised after re-review (correction round 2)"): `13_ROADMAP/Development_Roadmap.md`, `13_ROADMAP/Dependency_Map.md`, `13_ROADMAP/Release_Strategy.md`, `13_ROADMAP/Maintenance_Strategy.md`, `12_TESTING/Testing_QA_Plan.md`; one line added to `PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-4 "Files changed" (the earlier claim that Release_Strategy was aligned was false, re-review claim #20). Not touched: the test-case steps in `Test_Case_Inventory_staging.csv` (another team is rewriting them), `Quality_Acceptance_Standards.md`, Phase 8 and 9 files.

| Finding | What was done | Where |
|---|---|---|
| N-4 stale counts | All Phase 10 counts recomputed with Python from `Feature_Prioritization.csv` (2,847 rows; 2,756 prioritised): R1 498 (491 P0 + 7 P3), 92 FRs; R2 1,399 → R2a 691 (99 FRs) / R2b 708 (71 FRs); R3 488 (427 P2 + 61 P1); R4 184 (116 P2 + 67 P1 + 1 P0); R5 29; R5+ 68 (12 FRs); Unscheduled P4 90; Not scheduled 91; 0 FRs span releases; B2 in R2 371 (301 ODM-); B2 in CSV 421. FR range FR-001…FR-381, 19 ADRs, 77 NFRs, 2,756 prioritised rows (ON-11). ON-13 (16 unprioritised rows) closed by Phase 8 and removed; Dependency_Map §11 recomputed (362 FRs with an ADR, 276 with a spike, 112 with an open node) | Development_Roadmap header, Arabic summary, §2, §3, §5.3 E1, exit check; Dependency_Map header, Arabic summary, §1, §5, §7, §11; Testing_QA_Plan header, §8, §9.1 |
| N-3 ADR-018/ADR-019 missing | Both ADRs added to §1, §2 (M18, M19), §3, §4, §5 (S3, S5, S16), §8.1, §8.2 defect 7, §8.3 (NFR-PRIV-08 row added; NFR-SAF-02, NFR-SAF-04, NFR-COMP-03), §9.1 rule 8, §9 rows, §10 CP-8/CP-9, §11. ADR-018 → FR-103, FR-108, FR-116, FR-128, FR-132. ADR-019 → FR-032, FR-037, FR-043, FR-044, FR-045, FR-377 as deciding ADR, and to every FR with a network-opening module (DR11): 193 FRs in all. S16's proxy-bypass finding linked to FR-032, FR-037 (with RT-1, TC-00608, S16 device part), NFR-PRIV-08 and defect 7; FR-032 and FR-037 no longer point to ON-3 | Dependency_Map; Testing_QA_Plan §6.3 |
| N-5 inherited edges | All 33 split FRs compared by hand with their own rows: FR-349, FR-352, FR-360, FR-367, FR-373 corrected; FR-318 given S2 device part and RT-11. Innovation FRs not reviewed one by one (stated) | Dependency_Map §9.1 rule 9, §9 rows |
| N-2 excluded security work | Removed (list below) from all Phase 10 files; only the six §24 items and the OD-4 update checks kept | Release_Strategy header, §2, §3, §5–§8, §10; Maintenance_Strategy §2, §5, §6; Testing_QA_Plan §2, §6.5; Development_Roadmap §4, §6 |
| N-9 (Phase 10 part) | Every Phase 10 mention of OD-1, OD-4, OD-6, OD-8 now reads "provisional — overnight decision awaiting the sponsor"; headers say so for OD-1…OD-8 | Dependency_Map §5 S15, §8.1, §8.4, §9.1, FR-108/FR-116 rows; Release_Strategy §5, §6, §8; Development_Roadmap §2, §4 |
| N-14 Arabic summary | Release_Strategy Arabic summary now says direct APK is a working assumption (D-012), not a sponsor decision; RS-D1 status reworded; `MANAGE_EXTERNAL_STORAGE` temporary-exception nuance added | Release_Strategy |
| N-8 headers | Entry-condition statement added to all five files | Headers |
| N-1 (wording only) | Coverage claim restated as "case row exists; 299 P0 criteria and 166 P1 FRs have placeholders" (superseded by the final-check sync below); placeholders do not count at R1 test entry. Test-case steps not touched | Testing_QA_Plan header, §8, §9.2 W7; exit check |
| N-10 | E1 now uses current scope; exit check states the estimates are unmeasured and indicative | §5.3, exit check |
| Exit check | Redone (above): NOT MET as a whole; condition 1 PARTLY MET, condition 2 MET with reservation | This section |

**Removed because the sponsor excluded dedicated security work (§25) and Phase 9 removed it (System_Architecture §9.7):**

| # | Removed item | File and section (before this round) | §9.7 item | What remains |
|---|---|---|---|---|
| 1 | Update manifest signed with an offline key, two public keys pinned in the app | Release_Strategy §6 "Signed manifest" row | 5 | Manifest over TLS with platform trust store; SHA-256 match; Android's own signer rule (OD-4, provisional) |
| 2 | Update-manifest key and plug-in repository key in the key list | Release_Strategy §5 "Separate keys" | 4, 5 | Core APK and Extractor Pack APK signing keys (needed for registration) |
| 3 | Update-manifest key rotation readiness (second pinned public key) | Maintenance_Strategy §6 | 5 | — |
| 4 | yt-dlp Python files "hash-verified against a manifest signed with an offline key" | Release_Strategy §7; Maintenance_Strategy §2.2 | 4 | TLS + hash check against the update manifest (NFR-SAF-02, -05); read-only storage (AD9) |
| 5 | T1 rules in a "signed manifest" / "signed JSON" | Release_Strategy §3 flavour table, §7; Maintenance_Strategy §2.2 and Arabic summary | 4 | TLS + hash check, versions only move forward (ADR-012) |
| 6 | Signed plug-in repository; "unsigned only in developer mode" | Release_Strategy §7; Maintenance_Strategy §2.2 | 4 | Basic isolation in `:sandbox` for stability (ADR-012) |
| 7 | "Signed list of mirrors" | Release_Strategy §8 | 5 | Mirror list delivered with the manifest over TLS |
| 8 | Anti-tampering: published signing-certificate fingerprint, in-app "is this copy authentic" screen, monitoring of third-party catalogues; support answer pointing to them | Release_Strategy §5, §8; Maintenance_Strategy §5 | 5 (with OD-4: detached signature DEFERRED) | Published SHA-256 per APK (file integrity) |
| 9 | `security.txt` on the download page | Release_Strategy §8 | (security disclosure process; §25) | — |
| 10 | Exported-component fuzzing; file-name fuzzing; TC-00575 (RETIRED) cited for NFR-SAF-04 | Testing_QA_Plan §2 L1, L10, §6.5; Development_Roadmap §4, §6 | (NFR-SAF-04 fuzzing removed in Phase 8; §25) | Manifest review and scripted intent tests (TC-01083); property-based file-name tests |
| 11 | Citations of the excluded full build plan §9.3 ("BP-full §9.3") | Release_Strategy header, §3, §6 | 10 | — |

Each item can be reinstated only on the sponsor's instruction (Research_Standards §25). RD asks for none of them to be reinstated.

### Final-check sync (2026-11-18, after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md`, wording and references only)

| Finding | What was done | Where |
|---|---|---|
| NF-2 | Item 8 above was not fully applied: Release_Strategy §2.2 row 4 "Monitoring of third-party catalogues for tampered copies — Continuous" was still there. Removed now; §2.1 "Monitor, do not rely on" changed to "Do not rely on" | Release_Strategy §2.1, §2.2, Status |
| NF-1 | All test-status statements re-synced to one count (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1): 1,099 cases (805 active, 294 retired); P0 330 / 330 designed (final-check sample 38 GOOD / 2 PARTIAL of 40); P1 about 183 / 200 designed, 13 OUTLINE, 4 facet-only (FR-041, FR-087, FR-168, FR-283); 81 P2–P4 FRs without a case; no case run. TC-01089…TC-01099 cited in FR-001, FR-003, FR-006, FR-032, FR-048, FR-073 (×2), FR-082, FR-167, FR-177, FR-232. Requirement substance and test steps unchanged | This file (exit check, condition (3), Status); Testing_QA_Plan; Quality_Acceptance_Standards §5; Functional_Requirements; Feature_Prioritization §7; Overnight_Open_Decisions §2 |

Not fixed in this round (outside Phase 10 or outside RD's remit): N-1 test designs (another team); N-6 (Phase 8 exit wording); N-7 / F-12 spike scope to the sponsor; N-9 for the Phase 8 requirement texts (NFR-DATA-03, NFR-COMP-06, FR-115, FR-108/116, NFR-SAF-01, FR-070/357/358); N-11 evidence store; N-12 Phase 9 header range; N-13 CSV fields; N-15 test environments; F-20, F-21.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Release table: R2a 686, R3 485, R4 165 after 14 rows were EXCLUDED as access-control circumvention and 21 rows marked "legal review required before scheduling" (5 left R2a: A-0266, A-0342 excluded, A-0034, B-0358, ODM-0974 held; 3 left R3; 19 left R4; 8 left Unscheduled). Counts computed with Python from `Feature_Prioritization.csv`. R4 exit 3 no longer measures EJS solving. Estimates were not re-derived. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — correction round 3 (Chief Architect with RD, 2026-11-18)

Inputs: Decision_Log D-077, D-078, D-079; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` §7; `05_RED_TEAM/Red_Team_Report.md`; `03_TECHNICAL_RESEARCH/Android_APIs/Version_Changes.md` §5; `07_FEASIBILITY/Technical_Feasibility.md` §5; SPIKES/SUMMARY.md; Google help 16561738 (re-read 2026-11-18).

| Item | Change | Where |
|---|---|---|
| C-1, RT-OBJ-009 | R0 exit 4 no longer asks for a registration attempt; S13 is a key-custody check, not a gate; Arabic summary no longer says "register with Google"; RR-4 rewritten as an accepted D-077 risk with the limited-distribution / advanced-flow / ADB paths; E4 no longer counts registration turnaround; E7 added | Header, summary, §2, §4.0, §4.1, §5.3, §7 |
| C-2, RT-OBJ-009 (4) | R1 exit 6 "beta with ≥ 200 testers" replaced by a closed direct-APK test reachable without registration; tester count replaced by a session minimum fixed in R0 [proposal] | §4.2 exit 6 |
| C-5, RT-OBJ-002, D-079 (5) | 1DM+-only rows held in R2a as well as R2b; R1a admits no such row | §3.1, §4.2, §4.3, §4.4 |
| C-6, RT-OBJ-007 | R1a entry lists the P0 exceptions (C-0407, C-0510, C-0368, A-0018, A-0019, C-0515) and the T0 re-tier at R0 | §4.1 exit 2, §4.2 entry |
| C-13, RT-OBJ-013 | S6–S8 are an entry condition of the R1a freeze; user-visible fallbacks are an R1a entry condition; RR-9 | §4.0, §4.2, §7 |
| C-17 | Cross-reference of RR-1…RR-9 to FS-R1…FS-R14 and the Risk Register | §7 |
| C-18 | Overlay rows (restricted setting for sideloaded apps) gated at the R1b freeze; C-18 row classes are Phase 8's (Feature_Prioritization.csv) | §4.2b |
| RT-OBJ-012 | R1 split into R1a (download core) and R1b (torrent, browser, streams); R0 reduced (spike verdicts only for R1a's spikes; lawyer opinion moved to R4 entry; device set declared; velocity pilot) | §2, §4.0–§4.2b, §5.2 |
| RT-OBJ-014 | OkHttp OT-1…OT-6 at R0 exit (JVM, no device); RR-8 | §4.0, §7 |
| D-078 | Provisional markers removed; OD-1…OD-4, OD-6…OD-8 cited as approved; OD-5 open | Throughout |
| Counts | R1a/R1b counts were indicative (18:27 CSV) and marked "to sync" with Phase 8's parallel correction — *synced in the sync pass below* | §2 |

Not fixed here: C-3, C-4, C-7, C-8, C-9, C-11, C-12, C-14, C-16 (Phase 8, Phase 12 or Phase 5–7 files). The Phase 10 exit check above was not re-done in full; its conditions (1)–(5) were updated only where these changes touch them.

## Correction log — sync pass after Phase 8 correction round 3 (PM with the Chief Architect, 2026-11-18, evening)

Inputs: `Feature_Prioritization.csv` / `.md` §12–§13 (2,863 rows; 2,615 prioritised); `Functional_Requirements.md` (FR-001…FR-384); `Test_Case_Inventory_staging.csv`; Decision_Log D-080…D-083; Global_Innovation_Proposal §3, §7. All counts with Python (`python3 -I`).

| Item | Change | Where |
|---|---|---|
| "To sync" counts | Replaced with Phase 8 numbers: R1a 350 (73 FRs), R1b 101 (20), R2a 425 (79), R2b 223 (40), R3 481 (37), R4 162 (28), R5 26 (17), R5+ 64 (12), Unscheduled 83 (22); held 680; legal review 20; not prioritised 248. Check line rebuilt; §8 status SYNCED | §2, §3.1, §3.2, §4.3, §4.4, §5.2, §5.3 E1/E5, §8 |
| R1a freeze conditions | F-a…F-d from Feature_Prioritization.md §12.2 adopted; R1a entry row points to them | §4.2 |
| GIP C-5 | Roadmap check done: N-013 commit card fits R2a; the Phase 8 move is proposed to PR, not made | §3.3 |
| GIP C-10 | Per-signature criteria of GIP §3 adopted as the R5 "predefined success measures"; written as row-level criteria when scheduled (D-083 (2)) | §4.7 |
| GIP C-2 / D-083 (1) | N-111 (FR-324) P1 in R2a, limited to hash and signing-certificate checks of copies of this app; R2a exit item 6 | §2, §3.2, §4.3 |
| D-083 (2) | P2–P4 row-level criteria and tests deferred until scheduled; exit-check test row re-worded | Exit check |
| NF-5 | TC-00137 and TC-00074 rewritten in the test inventory; exit-check condition (3) annotated done | Exit check |
| NF-2 | Checked again: no tamper-monitoring row remains in Release_Strategy (§2.1 and §2.2 already corrected in the final-check sync); nothing to do | Release_Strategy |
| Stale figures | Header inputs (2,847 rows, FR-001…FR-381) and E1 (2,727 baseline) updated; history rows in earlier logs kept | Header, §5.3 |

## Correction log — Board ruling D-084 (PM with PR, 2026-11-18)

| Item | Change | Where |
|---|---|---|
| D-084 (3), GIP C-5 | N-013 commit card / FR-313 moved R5 → R2a (user-entered tariff only); R2a 426 rows / 80 FRs (102 with held-only FRs), R2 649, R5 25 / 16 FRs; R2a exit item 7 added | §2, §3.1, §3.2, §3.3, §4.3, §5.3 |
| D-084 (2) | N-052 DEFERRED (§25, D-083 (1)): R5+ 63 (FR-338 keeps 9 rows, 12 FRs unchanged) | §2, §5.2 |
| D-084 (1) | A-0451, A-0452, A-0454, B-0728, B-0730 EXCLUDED as access-control circumvention: legal-review rows 20 → 15; not prioritised 248 → 254 (deferred 18, excluded 33) | §2 |
| D-084 (4) | F-c uses the CSV count: 17 R1a weak-evidence rows | §4.2 |
| Check | 350 + 101 + 426 + 223 + 481 + 162 + 25 + 63 + 83 = 1,914 scheduled + 680 held + 15 legal review = 2,609 prioritised; + 254 = 2,863 (Python) | §2 |

## Correction log — Correction round 4 (Verifier with PR, 2026-11-18)

| Item | Change | Where |
|---|---|---|
| IR4-04 | A-0225 (A3), B-0625 (B6), A-0392 (A4) → R2a; C-0209 (C3), C-0112 (C1) → R2b, all P0 → P1 after re-tiering T0 → T1 on evidence (Feature_Prioritization.md §17.2). R1a 350 → 346, R1b 101 → 100, R2a 426 → 429, R2b 223 → 225; FR counts per release unchanged (73, 20, 80, 40); 0 FRs span R2a and R2b | §2, §3.2, §4.2, §5.3 |
| IR4-04 | F-c now uses the 45-row weak-evidence list built from every evidence column (Feature_Prioritization.md §17.3) | §4.2 |
| IR4-03 | 775 rows resting only on the repackaged 1DM+ APK: evidence "unverified (repackaged source, D-082)"; all were already held, so held counts (680; 206 / 463 by half) are unchanged | — |
| Check | 346 + 100 + 429 + 225 + 481 + 162 + 25 + 63 + 83 = 1,914 scheduled + 680 held + 15 legal review = 2,609 prioritised; + 254 = 2,863 (Python) | §2 |

## Correction log — Board ruling D-088 (2026-11-18) (RD with PR)

| Change | Where |
|---|---|
| Counts re-synced with `Feature_Prioritization.csv` (2,962 rows; master of 2,837 rows, SHA-256 `3f0893e0…`): 343 + 100 + 439 + 229 + 533 + 173 + 25 + 63 + 96 = 2,001 scheduled + 666 held + 16 legal review = 2,683 prioritised; + 279 not prioritised = 2,962 CSV rows. R2 split by the §3 category rule: R2a 439, R2b 229 | §2, §3 |
| R1a 343 rows / 73 FRs (B-0579, C-0062, C-0206 left as P1); F-c now names the 51-row weak-evidence list (R1a 43, R1b 8) with the 13 recorded T0 exceptions of D-088 (1) | §4.2 |
| Accepted rows (D-088 (2)) placed by rule 9: R2 15 (R2a 13, R2b 2), R3 51, R4 12, Unscheduled 14, legal review 3. No estimate in §5 was re-done (the R3 and R4 rows add work not sized in the build plan) | §2, §5 E1 |
| §5 E1, E5 and the not-estimated row re-synced to the D-088 counts (no estimate re-done) | §5 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| §2 release table and check line re-synced with Python: 343 + 100 + 439 + 230 + 537 + 173 + 25 + 63 + 97 = 2,007 scheduled + 665 held + 18 legal review = 2,690 prioritised; + 280 not prioritised = 2,970 CSV rows | §2 |
| R1a/R1b scope and freeze conditions unchanged: D-091 touched no P0 row; the 51-row weak-evidence list stands (Feature_Prioritization.md §18.3) | §4.2 |
| R3 entry now also waits for counsel on S-0014, S-0021 (class (c), D-089); xdm-core 9.0.9 snapshot question C-33 blocks no release | §2, legal row |
