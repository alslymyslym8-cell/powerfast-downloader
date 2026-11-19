# Quality and Acceptance Standards — Download Module (fast track)

> **D-084 update (19:45, lead):** after D-084 the current counts are 2,609 prioritised (680 held); P0 446 / P1 1,446 / P2 536 / P3 98 / P4 83; R1a 350, R1b 101, R2 649 (R2a 426 / R2b 223), R3 481, R4 162, R5 25, R5+ 63, Unscheduled 83, legal review 15; not prioritised 254 (21 excluded as circumvention, 18 deferred). Figures below that say 2,615 / 648 / 26 / 64 / 20 are the pre-D-084 state.

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (requirements part); test cases follow in Phase 10 (Research_Standards §18) |
| Owner role | CQO with Team K and the owning technical teams (Deliverables_Map.md, "Quality and Acceptance Standards (Part 1 §12)") |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-093 (2026-11-19): essential-safety acceptance now per release (Testing_QA_Plan §6.5) with default extraction limits (§6.5.1) and the P0 R1a file-name containment case; see the last correction log. Earlier: Board ruling D-091 (2026-11-18): count block added (the 19:45 D-084 note above is history). Earlier: sync pass (PM with the Chief Architect, 2026-11-18, evening): D-083 (2) recorded for P2–P4, NF-5 closed, §5 re-synced (see Correction log — sync pass). Before that: DRAFT — correction round 3 (PR with CQO, 2026-11-18): held, UI-copy and annex classes; R1a/R1b gates; one-case-per-row rule for P2/P3 (RT-OBJ-011); coverage re-synced; D-077 beta wording (see the correction log at the end). Earlier: aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: credential rule CR-1). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) carried the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced (marker resolved in correction round 3: the sponsor approved OD-1…OD-4 and OD-6…OD-8 in D-078; OD-5 stays open); requirement substance unchanged. Final-check sync (2026-11-18, NF-1, wording and references only): §5 "Every feature has tests" and Limits re-synced to the test inventory; no standard changed. |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, pending sponsor review) |
| Inputs used | Research_Standards §18 (sponsor's starting list), §24, §27; `/home/claude/out/build_plan.md` §5 (exit criteria), §7.1–§7.4; `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md`, `Non_Functional_Requirements.md`, `Performance_Standards.md`, `Feature_Prioritization.csv`; `11_UI_UX/UI_UX_Specification.md`; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` (Phase 10 draft, 617 cases); `SPIKES/SUMMARY.md`; `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` |
| Limits | Test cases exist only as a Phase 10 draft (`Test_Case_Inventory_staging.csv`: 1,117 cases, 767 active, 49 held, 301 retired after the sync pass; 1,099 / 805 / 294 at the final check; none executed). Thresholds depending on measurement point to PS- IDs. No device or emulator was available; nothing here has been executed. Scope: payment and licence sales are OUT OF CURRENT SCOPE; dedicated security testing (penetration, sandbox escape, fuzzing, threat modelling) is DEFERRED; only the six §24 essential items gate releases |


> **Current counts — Board ruling D-093 (2026-11-19):** as D-091 below, except test cases: 1,151 (798 active, 49 held, 304 retired).

> **Current counts — Board ruling D-091 (2026-11-18); master SHA-256 and test counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04)** (Python, from `Feature_Prioritization.csv`, `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv`; master 2,845 rows, SHA-256 `ba17d035…1a6889cb` after the IR7-01 rebuild; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271): 2,690 prioritised of 2,970 CSV rows — P0 438, P1 1,447, P2 610, P3 98, P4 97; 665 held pending DT-002 (D-079); 18 not scheduled until legal review; R1a 343, R1b 100, R2 669 (R2a 439, R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; 383 active FRs (FR-001…FR-387); 1,151 test cases (798 active, 49 held, 304 retired; D-093). Figures elsewhere in this file that differ are history (the round or ruling named beside them).

## ملخص عربي

بعد جولة التصحيح الأولى: بوابات الإصدار مكتوبة صراحةً لكل إصدار، وأُزيلت منها عملية البيع بمفتاح ترخيص واختبار الاختراق واختبار الهروب من الـ sandbox لأنها خارج النطاق الحالي. هذه معايير القبول لكل صنف من المتطلبات: متى نقول إن ميزة P0 أو P1 أو ابتكاراً «مقبول»، ومتى يُوقف الإصدار. لكل بند من قائمة صاحب المشروع (الاستئناف الموثوق، سلامة الملفات، الملفات الكبيرة، الاتصالات المنقطعة، استهلاك الموارد، السلوك في الخلفية، عدم الإفساد الصامت، حفظ بيانات الدخول، تقارير الأخطاء، الصيغ، إمكانية الوصول، سرعة الواجهة، الاختبار الآلي) عتبة قابلة للقياس وطريقة اختبار. مسودة حالات الاختبار موجودة من فريق المرحلة 10 ويجب مواءمتها مع المعايير الجديدة.

## 1. Acceptance standards by requirement class

| Class | What "accepted" means | Evidence required | Who signs |
|---|---|---|---|
| **P0 functional (FR with P0 rows)** | Every row passes on the R1 reference devices (U1); every FR criterion naming the row passes (P0 criteria are written per FR and name their rows); ADM parity (U4); accessibility/RTL (U2); no reliability regression (U3). Release R1 may ship with ≤ 5% of the ADM list in the exceptions register (build plan §5.3 exit 1) | Automated test where the behaviour is testable on JVM or instrumentation; manual device test record otherwise; side-by-side ADM record for U4 | CQO; owning team lead; independent reviewer (§15) |
| **P1 functional** | The FR's behaviour-specific criteria pass; otherwise as P0 except U4; release R2 needs ≥ 90% of the unified Android list (build plan §5.4) | Same | CQO; owning team |
| **P2 grouped** | Before scheduling: the group FR is split into row-level criteria (its current criteria are provisional, category level). **Board ruling D-083 (2): for P2–P4, row-level acceptance criteria and test cases are deferred until each row is scheduled for a release** (the rule of the next lines then applies). At release: as P1; R3 needs ≥ 85% of the portable list (build plan §5.5) | Same | CQO |
| **Held rows (D-079)** | Not accepted, built or counted for any release while held; when DT-002 or a genuine APK confirms a row, it returns to its proposed release and is accepted by the rules of its priority | DT-002 record or genuine-APK reading cited in the row | CQO; PR |
| **UI copy (RT-OBJ-003)** | Accepted with its parent FR: present in Arabic and English, shown in the state it describes, with a reason code and one suggested action where it is an error (NFR-REL-05) | String catalogue review; the parent FR's UI-copy case | CQO; Team H |
| **Tests per row (RT-OBJ-011, review C-16; correction round 3)** | A test case that names a row must exercise that row's own behaviour; before a P2 or P3 row enters a release build, it has at least one active case of its own | Inventory check with Python before each release freeze | CQO |
| **P3 innovation** | The FR's measurable criteria pass; a success measure and a correctness measure are defined before build and measured in beta; usability test with ≥ 10 target users passes the task-success rate set in Phase 10 (build plan §5.7) | Beta metrics (opt-in), usability test report | CQO; PR; Team H |
| **P4** | Not accepted for release until Phase 7 feasibility gives a path and the item is re-prioritised | — | PR |
| **NFR reliability** | NFR-REL thresholds; absolute ones (100% byte match, 0 silent corruption) never waived | Rig and device suites, soak logs, power-cut log | CQO; Team K |
| **NFR performance** | PS thresholds as fixed after S18; until fixed, a release cannot claim performance | PS measurement records with method and conditions | Team K |
| **NFR accessibility / RTL / localisation** | 0 unlabeled controls; 0 blocking TalkBack issues (Arabic and English manual pass); 0 first-class RTL defects; 0 untranslated strings | Scanner output; manual pass checklist per screen; native-speaker review record | Team H; CQO |
| **NFR privacy** | 0 ad or tracker SDKs; 0 unexpected network endpoints; permissions equal the approved list | Class scan, network capture, manifest diff | CQO; Chief Architect |
| **NFR compatibility** | Device matrix pass; 16 KB alignment; licence scan clean under strategy (b) | CI reports; device records | Chief Architect |
| **Essential safety (NFR-SAF-01..06)** | Every NFR-SAF acceptance passes; none can be waived for a release. These six items are the only safety gates; dedicated security work is DEFERRED (§25). Each release is gated only by the NFR-SAF cases of its own release and earlier ones (Testing_QA_Plan §6.5; Board ruling D-093 (3)); archive extraction is judged at the default limits of System_Architecture §9.3 | Storage inspection, fixture suites (certificates, archives, hashes, auth endpoints), manifest review, scripted intent tests | Chief Architect (BD-06) check; CQO |

**Severity and release blocking.** Blocker: any data loss or silent corruption; any NFR-SAF failure; crash or ANR in a P0 flow; TalkBack cannot complete a P0 flow; bytes on a forbidden network. Critical: P0 row failing on one reference manufacturer; first-class RTL defect. A release ships with 0 open blockers and 0 open critical defects (critical may be accepted only through the exceptions register with a reason and a fix release).

## 2. The sponsor's starting list (Research_Standards §18)

Each item has a measurable threshold and a test method. "Rig" = the fault-injection server and network shaper of build plan §7.1.

| # | Standard | Threshold | Test method | Linked requirements |
|---|---|---|---|---|
| 1 | Reliable download resumption | 100% SHA-256 match after resume in 10,000 random kill/resume cycles; resume validator matrix 100% correct, including If-Range on every resumed range and captive-portal classification before ETag logic; the queue restores after process death (R1) | Property-based JVM tests plus rig (method proven in spike S2: 1,306 kills, 55/55 match on the VM); device kill cycles (`am kill`, `kill -9`, Task-Manager Stop) | NFR-REL-01, -04; PS-06; FR-348 |
| 2 | Accurate file integrity verification | Hashes equal reference tools on 100% of files (incl. > 4 GiB); 100% of corrupted fixtures detected when a hash exists; failed files never marked complete | Hash fixture corpus; corruption injection on the rig | NFR-SAF-05; B5, A1 integrity FRs |
| 3 | Stable large-file downloads | 20 GB screen-off download completes on 4 manufacturers after the readiness check (build-plan proposal, S6); > 4 GiB files on capable filesystems; FAT32 limit refused before start | Device runs; storage matrix | NFR-REL-08; NFR-STO-03 |
| 4 | Correct handling of interrupted connections | 100% of rig fault cases (mid-body cut, stall, slow-loris trickle, 429/503 + Retry-After, GOAWAY, redirect loop, expired signed link, captive-portal HTML, length change with If-Range ignored) reach the expected state without restarting a segment from zero; the slow-loris case is dropped by the minimum-speed watchdog | Rig scenarios; network shaper profiles N4, N5 | NFR-REL-06; A1 retry/timeout FRs |
| 5 | Efficient resource consumption | PS-03, PS-04, PS-08, PS-10, PS-21 thresholds (fixed after S18) | Macrobenchmarks; PSS sampling; energy measurement | NFR-PERF-03, -05; NFR-BAT |
| 6 | Predictable background behaviour | Every system stop detected and explained at next launch (100% of induced stops on the S6/S8 set); six-hour limit handled with checkpoint and one-tap continue in 20 of 20 shortened-timeout runs (S7) | adb-driven job/FGS tests, Doze forcing, standby buckets, reboots, swipe-away | NFR-REL-07; C8 FRs |
| 7 | No silent data corruption | 0 silently corrupted files in 200 power cuts on 3 devices (build-plan proposal); 0 in the 72 h soak | Power-cut rig (removable battery or dev board), hash after boot | NFR-REL-01, -09 |
| 8 | Secure credential management | 0 plain-text secrets in app storage, logs, exports, crash reports; 0 secrets in Android backup and device transfer; an export contains secrets only after the user opted in with an export password, and then only encrypted (rule CR-1) (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export) | Debug-build storage inspection; automated secret scan of exports, backups and logs | NFR-SAF-01 |
| 9 | Robust error reporting | 100% of error codes have Arabic and English text and one action; 0 raw stack traces shown to users | Error catalogue review; UI test forcing each error | NFR-REL-05; S-15 |
| 10 | Comprehensive format handling | HLS/DASH reference streams merge to playable files with duration within one segment of the manifest; content detection matches the reference corpus at the rate fixed in Phase 10; HTML-instead-of-file flagged 100% | Media fixture set; FMT corpus (from File_Format_Registry, Phase 2) | B3, NEW content-detection FRs |
| 11 | Accessibility | 0 unlabeled controls; 0 blocking issues in the manual Arabic and English TalkBack pass on every screen; 200% font scale without clipping | Accessibility Scanner and Compose semantics tests in CI; manual pass per release | NFR-A11Y-01..07 |
| 12 | Responsive UI | PS-05, PS-09, PS-16 thresholds; 0 ANR in P0 flows during the soak | Macrobenchmarks; StrictMode clean in CI | NFR-PERF-04; PS-11 |
| 13 | Automated regression testing | Every FR has at least one automated test before its release unless the record states why it is manual-only; the full automated suite runs on every merge; resume, storage, proxy-leak and essential-safety suites run nightly | CI configuration review; test-to-FR trace in the Phase 10 test inventory | All FRs |
| 14 | No network leakage | 0 task bytes on a forbidden network (PS-15b); 0 direct connections when a proxy is configured, for every transport (proxy-leak test, spike S16 defect 7) | Device traffic counter; connection counts at proxy and origin | NFR-DATA-01, NFR-PRIV-08; FR-031, FR-032, FR-037 |

## 3. Release gates

Each release's exit criteria are listed in full (correction round 1, finding F-9). They come from build plan §5.3–§5.7; numbers are build-plan proposals. Build-plan items under excluded scope are listed at the end of the table and are **not** gates.

| Gate | Must pass |
|---|---|
| Every merge | Unit and property tests; lint; StrictMode; licence scan; 16 KB alignment; manifest permission diff; tracker scan |
| Nightly | Rig suite (faults, shaping, slow-loris, captive portal, length change); kill/resume sample; proxy-leak test; storage matrix (emulated); accessibility scanner; forced-RTL screenshots |
| R1 release (R1a, then R1b; correction round 3) | (1) ≥ 95% of the ADM list passing, the rest in the exceptions register with a reason; (2) 10,000 random kill/resume cycles with 100% byte match; (3) 200 power cuts on 3 devices with no silent corruption; (4) 72 h soak on Pixel, Samsung and Xiaomi: no lost download, every kill detected and explained; (5) manual Arabic TalkBack pass on every screen, 0 first-class RTL defects; (6) crash-free ≥ 99.5% and ANR < 0.2% with ≥ 200 beta testers; (7) base APK per ABI within the target fixed after R0. Plus section 2 items 1–14 for R1 scope and the NFR-SAF cases of R1a and R1b (Testing_QA_Plan §6.5 and §8), including the file-name containment case TC-01147 (R1a, D-093 (2)) and the WebView case TC-01084 (R1b) |
| R2 release | ≥ 90% of the unified Android list; crash-free ≥ 99.5% in public beta; published performance comparison with ADM, 1DM and FDM on the same device; all R1 gates for regressions; NFR-SAF for the new rows (credential vault, proxies, per-site certificate exception, authentication methods, private folders: the R2 cases of Testing_QA_Plan §6.5) |
| R3 release | ≥ 85% of the portable list; AriaNg drives the app unmodified; 50 reference sites in the site-grabber test; 72 h soak with the API server running; safe-extraction suite (NFR-SAF-06) at the default limits with fixtures AX-01…AX-14 (Testing_QA_Plan §6.5.1) and Metalink-name containment; served APIs off by default and authenticated (NFR-SAF-02); all earlier gates for regressions |
| R4 release | Extractor fix delivered ≤ 72 h after an upstream release; three third-party plugins working with the SDK alone; Extractor Pack size and resolve time within the S4 limits; cloud OAuth token case TC-01144 (NFR-SAF-03); all earlier gates for regressions |
| R5 release | Each innovation has a predefined success measure measured in beta (for example cost estimate within ±10% of the user-entered tariff calculation); usability test with ≥ 10 Yemeni users per feature; all earlier gates for regressions |
| **Not gates (excluded scope)** | Build plan §5.3 item 8 "internal security review against the §7.5 checklist", §5.4 "external penetration test of WebView, intents and file handling" and §5.6 "sandbox-escape test": dedicated security work, DEFERRED (Directive Part 6, Research_Standards §25). Build plan §5.4 "first real sale with a licence key": payment, OUT OF CURRENT SCOPE. They return only if the sponsor brings that scope back |

## 4. Evidence rules for acceptance

1. A test passes only with a stored record: build, device model, Android version, network profile, server, date, result. No result is claimed without a record (Research_Standards §1 rule 3).
2. Results from the JVM rig are labelled "rig", not "device". Device behaviour is accepted only from device runs (sponsor-run device tests are class B evidence, Research_Standards §14).
3. Competitor comparisons are run in the same session, same device and network, order randomised (Performance_Standards.md §1).
4. A failing row may be moved to the exceptions register only with a reason, an owner and a target release; the register is reviewed at each gate.

## 5. Phase 8 exit status (Research_Standards §27)

| Exit condition | Status after correction round 1 |
|---|---|
| Every feature has an ID | Met against the 18:34 baseline (2,738 rows; 5 retired IDs kept as marker rows) plus 120 innovations (sync pass; round 1: 2,727 rows of 10:39) |
| Every feature has a priority | Met: 2,615 prioritised (680 held under D-079); 248 with an explicit not-prioritised status and reason (sync pass; round 1: 2,756 and 91) |
| Every feature has acceptance criteria | **Sync pass: met for P0 and P1; P2–P4 deferred by D-083 (2)** (Board ruling under D-076: row-level criteria written when each row is scheduled). Round 1 wording: met for P0 (per FR, naming rows) and P1 (per behaviour) in FR-001…FR-381; P2/P4 groups have provisional criteria and need row-level criteria before scheduling |
| Every feature has tests | **Correction round 3 (Python, 2026-11-18): 1,116 cases TC-00001…TC-01116 — 766 active (PLANNED), 49 HELD (all rows held under D-079), 301 RETIRED with a reason (7 this round), none deleted, none run. FRs with at least one active case: P0 87/87, P1 156/200 (+44 with HELD cases only), P2 8/33, P3 8/39, P4 0/22. Non-held prioritised rows named by an active case: P0 444/445, P1 747/769, P2 12/533, P3 8/100, P4 0/88. Not met for P2–P4 (deferral still needs the sponsor's explicit acceptance, final check N-6).** **Sync pass (Python, 2026-11-18 evening): 1,117 cases — 767 PLANNED, 49 HELD, 301 RETIRED; TC-01117 added for FR-324 (N-111 now P1, D-083 (1)); NF-5 closed (TC-00137 and TC-00074 now test the whole criterion). FRs with an active case: P0 87/87, P1 157/201 (+44 HELD only), P2 8/33, P3 8/38, P4 0/22. Non-held prioritised rows named by an active case: P0 444/445, P1 748/770, P2 12/533, P3 8/99, P4 0/88. Status: met for P0 and P1; P2–P4 deferred by D-083 (2) — no longer an open sponsor question.** Earlier text: **Met for P0 in design; mostly met for P1; not met for P2–P4; nothing executed** (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1). 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run |
| Essential safety section in the NFRs | Met in requirements; owning-domain research not yet written (BD-06 check pending) |
| Entry condition (Phase 7 complete) | **Not met** (D-075, pending sponsor review) |


## Correction log — correction round 3 (PR with CQO, 2026-11-18)

| Change | Where |
|---|---|
| New acceptance classes: held rows (D-079), UI copy (RT-OBJ-003), one-case-per-row rule before a P2/P3 row enters a build (RT-OBJ-011, review C-16) | §1 |
| R1 gate applies to R1a, then R1b (RT-OBJ-012) | §3 |
| Exit status re-synced to the inventory after this round (1,116 cases; 766 active, 49 held, 301 retired) | §5 |
| D-078: OD-7 marker in item 8 now reads "approved by the sponsor in D-078" | §2 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Board ruling D-083 (2): row-level criteria and tests for P2–P4 deferred until each row is scheduled; Phase 8 exit recorded as "met for P0 and P1; P2–P4 deferred by D-083" | §1 P2 row; §5 |
| NF-5: TC-00137 (FR-074 criterion 1, every reorder operation) and TC-00074 (FR-046 criterion 1, SHA-256 against a reference) rewritten in `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`; PARTIAL → full | §5 |
| D-083 (1): TC-01117 for FR-324 (N-111 P1 R2, hash and signing-certificate check only) | §5 |
| §5 counts re-synced: 2,738-row baseline, 2,615 prioritised, 1,117 cases | §5 |
| Limits line re-synced to 1,117 cases | Header |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| Exit lines: every feature has an ID (2,845 master rows + 5 retired markers + 120 innovations = 2,970); every feature has a priority (2,690 prioritised, 280 with a stated reason); tests 1,138 (787 active). Earlier figures in §5 are history | header, §5 |

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where | BD-06 fix |
|---|---|---|
| Essential-safety row: gates use the NFR-SAF cases of their own release (D-093 (3)); extraction judged at the default limits | §1 | F-5, F-11 |
| R1 gate names the R1a/R1b NFR-SAF cases, including TC-01147 (containment, D-093 (2)) and TC-01084 (WebView at R1b); R2, R3, R4 gates name their NFR-SAF parts | §3 | F-4, F-5, F-11, F-12 |
| Tests 1,151 (798 active) | header | — |


## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Current-count block: master SHA-256 `bc829411…996a7a00` (current as of 2026-11-18, D-091) → `ba17d035…1a6889cb` (IR7-01 rebuild, 2026-11-19); classes and baseline 1,271 added; test cases 1,138 (787 / 49 / 302) → 1,151 (798 active, 49 held, 304 retired; D-093). Final_Independent_Review_3.md IR8-04 | count block at top |
