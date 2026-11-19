# Independent Re-Review — Phases 8, 9 and 10 (download-module fast track)

| Field | Value |
|---|---|
| Phase | Re-review of Phase 8 (Product Requirements) and Phase 9 (System Architecture) after correction round 1 and the alignment pass; first review of Phase 10 (Development and Testing Roadmap). Fast track D-075, download module only |
| Reviewer | IR-01 (Independent Reviewer). A freshly started agent. It wrote none of the reviewed documents, did not take part in the first review (IR-02), in correction round 1 or in the alignment pass |
| Date | 2026-11-18 |
| Status | Reviewer's report (complete). Recommendations only: the Board decides the gate, then the sponsor (Research_Standards §27, D-007). Nothing here is a Board or sponsor decision |
| Reviewed | `08_PRODUCT_REQUIREMENTS/*` (PRD, Feature_Prioritization .md/.csv, Functional_Requirements, Non_Functional_Requirements, Performance_Standards); `09_SYSTEM_ARCHITECTURE/*` (System_Architecture, ADR-001…ADR-019, Database_Design, API_Specifications, Performance_Engineering_Plan); `13_ROADMAP/*` (Dependency_Map, Development_Roadmap, Release_Strategy, Maintenance_Strategy); `12_TESTING/Testing_QA_Plan.md` and `Quality_Acceptance_Standards.md`; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`; `PROJECT_CONTROL/Overnight_Open_Decisions.md` |
| Rules applied | FAST_TRACK_BRIEF.md; Research_Standards §1–4, §15, §17, §18, §24–27; Decision_Log D-073, D-075 (author's call, awaiting the sponsor), D-076 |
| Sources used for tracing | `/home/claude/out/baseline_master.csv` (SHA-256 `89b6f423…5991ab`, 2,727 rows, 10:39); `/home/claude/research/` (team and board reports, APK readings, build_plan.md); `/home/claude/out/build_plan.md`; `/home/claude/project/SPIKES/` (SUMMARY.md, RESULT.md files, CSVs) |
| Limits | Sample-based. Python was used read-only (`python3 -I`, scripts outside the project tree) to parse the FR file, the prioritisation CSV, the baseline and the test inventory. No web source fetched, no device, nothing executed from the project. Standing disclosure (§15): the reviewer and the authors run on the same underlying model, and the project controller writes all briefs. No reviewed file was edited |


> **Count note — Board ruling D-091 (2026-11-18), final sync:** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107); draft baseline 1,267; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,138 test cases (787 active). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

تحققتُ من حالة ملاحظات المراجعة الأولى الـ 21: أُغلقت 15، وأُغلقت 3 جزئياً (F-2 معايير القبول لأولويات P2–P4 ما زالت مؤقتة، F-3 حالات الاختبار، F-8 بنود أمنية مستبعدة عادت في وثائق المرحلة 10)، وبقيت 3 مفتوحة (F-12 نطاق الـ spikes لم يُعرض على صاحب المشروع، F-20 سجلات spike، F-21 فحص المهندس المعماري لبنود §24). تحقق Python: ملف الأولويات يطابق خط الأساس المجمَّد تماماً (2,727 صفاً، البصمة نفسها)، وأرقام المتطلبات (381 متطلباً) والإصدارات متسقة بين المرحلتين 8 و 9. أخطر ما وجدت: (1) 299 من 330 معيار قبول P0 (91%) «مغطاة» بحالات اختبار تنسخ نص المعيار مع خطوات قالبية واحدة، فادعاء «330 من 330» شكلي لا فعلي؛ في عينة عشوائية من 32 زوجاً كان 3 جيدة و 1 جزئية و 28 ضعيفة؛ (2) وثائق المرحلة 10 أعادت بنوداً أمنية استبعدها صاحب المشروع وحذفتها المرحلة 9 (توقيع ملف التحديث بمفتاح offline ومفاتيح مثبتة، اختبار fuzzing)، وسجل القرارات الليلية يزعم أن ذلك صُحِّح ولم يُصحَّح؛ (3) خريطة الاعتمادات تُغفل ADR-018 و ADR-019 (حجب الإعلانات وطبقة الـ proxy) فلا يتحقق شرط «خريطة اعتمادات كاملة»؛ (4) أرقام المرحلة 10 لم تُحدَّث بعد التصحيح (347 متطلباً، 17 ADR، 16 صفاً بلا أولوية…)؛ (5) القرارات الليلية OD-1…OD-8 كُتبت في نصوص المتطلبات قبل أن يقرر فيها صاحب المشروع، ومنها تخفيف «الحساب الدقيق للبيانات». لم أجد كوداً ولا ميزة دفع مجدولة ولا ادعاءً بموافقة لم تحدث، باستثناء عبارة في الملخص العربي لاستراتيجية الإصدار تقدّم «افتراض عمل» على أنه قرار. توصيتي (والقرار للمجلس ثم لصاحب المشروع): المرحلة 8 «مرفوضة — يلزم عمل إضافي» (محدود: حالات اختبار حقيقية لمعايير P0)، المرحلة 9 «مقبولة بشروط»، المرحلة 10 «مرفوضة — يلزم عمل إضافي».

## 1. Method

1. Read the brief, the rules (§1–4, §15, §17, §18, §24–27), D-073, D-075, D-076, the first review (IR-02, F-1…F-21), the correction log (Feature_Prioritization.md §9–§10; System_Architecture.md §15–§17) and `Overnight_Open_Decisions.md`.
2. **Re-computation with Python** (read-only):
   - Parsed all 381 `#### FR-nnn` blocks of `Functional_Requirements.md` (priority, rows, release, criteria, test references).
   - Compared `Feature_Prioritization.csv` (2,847 rows) with the frozen baseline row by row (IDs, tiers), re-ran the T0 rule, checked every `fr_id` against the FR's source-row list, priority and release.
   - Parsed `Test_Case_Inventory_staging.csv` (1,084 cases); checked every TC- reference in the FRs; rebuilt the criterion-to-case mapping from the case notes (old cases: "ALIGNED … tests FR-nnn criterion k", matched by word overlap; new cases: scenario equals the criterion text).
   - Drew a random sample of 32 of the 330 P0 row-named criteria (seed 20261118) and read every matched case; additionally read **all 31** P0 criteria whose match is an older case aligned by word overlap.
3. Checked each first-review finding F-1…F-21 against the current files (status table, §2).
4. Reviewed Phase 10 against its §27 exit ("dependency map complete; no unsupported timelines"), read Dependency_Map, Development_Roadmap, Release_Strategy, Maintenance_Strategy and Testing_QA_Plan, and checked FR coverage of the dependency map with Python.
5. Traced a further sample of claims in Phases 8–10 to sources (§4).
6. Checked consistency between Phase 8, Phase 9 and Phase 10 (FR numbering, releases, open decisions), and scope (payment, §24, no code or pseudocode, sponsor approval) (§5–§6).

Verdict vocabulary for claims: CONFIRMED, PARTIAL, OUTDATED, FAILED (as in IR-02). Finding status: CLOSED (the correction removes the defect and I found no residue), PARTLY CLOSED (corrected in part, or corrected but with a material residue), OPEN.

## 2. Status of the first review's findings (F-1…F-21)

| # | Sev. (IR-02) | Status now | Evidence (what I checked) |
|---|---|---|---|
| F-1 | HIGH | **CLOSED** (Phase 8) | Baseline SHA-256 equals the hash in the FP header. Python: all 2,727 baseline IDs have exactly one FP row, 0 FP IDs absent from the baseline (except 120 N- rows), 0 tier differences; T0: 463 of 479 P0, the 16 others are payment/ads (10), blocked Wi-Fi switching (3), excluded (3), each with a reason; counts P0 492, P1 1,525, P2 543, P3 106, P4 90, not prioritised 91 reproduce exactly. Residue in Phase 10 (stale counts, ON-13): see N-4 |
| F-2 | HIGH | **PARTLY CLOSED** | P0: 330 row-named criteria for 86 FRs; Python check: every P0 row is named in at least one criterion. Criteria I read (FR-001…FR-006, FR-348 and the 63 criteria read in §3.4) are specific and testable. P1: criteria are behaviour-specific in the FRs I read. Residue: the 95 P2/P3/P4 FRs (739 rows) still carry provisional category-level criteria (disclosed, made a scheduling condition); a few P0 criteria are circular ("see FR-004 criteria", FR-083 crit 5 and 7) or are closure rules rather than tests (A-0019). §27 says "every feature" |
| F-3 | HIGH | **PARTLY CLOSED** | `Test_Case_Inventory_staging.csv` parses cleanly (1,084 rows, 13 columns, unique IDs; 794 PLANNED, 290 RETIRED with reasons). Every TC- reference in the FRs exists and is active. But 299 of the 330 P0 criteria and 166 of the 200 P1 FRs are "covered" only by **new cases that copy the criterion text into `expected_result` and use one generic four-step template** (465 of 467 new cases share identical steps apart from the row IDs; the notes say "Steps are generic and are detailed in Phase 10" — this is Phase 10). 81 FRs (P2/P3/P4) have no case. See §3.2 and N-1 |
| F-4 | HIGH | **CLOSED** | ADR-002/003/004/006/017 status lines carry the filed verdicts; ADR-017 sets 0.1 s burst and records the 1 s FAIL; API §2.1b replaces silence-only STALL with STALL_SILENT + STALL_SLOW; SA §8.2 classifies portal HTML before validator logic (SR-8); SR-1…SR-14 give every SUMMARY defect a home; interim 0.78 s / 47 jobs no longer appear in Phases 8–9; Performance_Standards header and FP §5.1 cite SUMMARY.md |
| F-5 | HIGH | **CLOSED** | No "5.3.2"/"exercised" in ADR-002; SA header, §10 and AR-R8 state that no OkHttp code ran; OT-1…OT-6 added |
| F-6 | HIGH | **CLOSED** (design); requirement change pending the sponsor | SA §13.1 has one row per FR for all 381 FRs (Python: 381 distinct, release in every row matches the FR file); 313 designed / 68 deferred as stated; N-004 designed (`block_hash`, Database_Design §3/§4.4, SA §13.2); ledger committed in the tick (Database_Design line 265); R5 items marked "architecture deferred" (§13.5). The "exact" accounting requirement was relaxed to "bounded" by overnight decision OD-1, which awaits the sponsor (N-9) |
| F-7 | MEDIUM | **CLOSED** for Phases 8–9 | Every Phase 8 and 9 header states "entry condition not met (D-075, pending sponsor review)". Phase 10 headers do not (N-8) |
| F-8 | MEDIUM | **PARTLY CLOSED** | Phase 9: 11 items removed and listed (SA §9.7; ADR-012, ADR-015 notes), copied for the sponsor into `Overnight_Open_Decisions.md` §3; every kept control mapped to a §24 item (SA §9.0). Phase 8: fuzzing removed from NFR-SAF-04. **Residue in Phase 10:** Release_Strategy §6 still prescribes a manifest "signed with an offline key; two public keys pinned in the app" (removed item 5) and cites the excluded full build plan §9.3; Release_Strategy §7 and Maintenance_Strategy §2.2 keep the signed plug-in repository and signed pack/rule manifests (removed item 4); Testing_QA_Plan L10 and its NFR-SAF-04 row keep "exported-component fuzzing" and cite TC-00575, which is RETIRED; Development_Roadmap §4 ("Kept: … exported-component fuzzing") and §6 (weekly fuzzing track) do the same. See N-2 |
| F-9 | MEDIUM | **CLOSED** | QAS §3 lists each release's gates and a "Not gates (excluded scope)" row; Development_Roadmap §4 lists the removed build-plan criteria (licence-key sale removed) |
| F-10 | MEDIUM | **CLOSED** | A-0407 → EXCLUDED (non-goal); ADM-0492 → P0 for About/Help only, purchase part OUT OF CURRENT SCOPE. Minor residue: A-0407 `scope_status` still reads "IN SCOPE" (N-13) |
| F-11 | MEDIUM | **CLOSED** | A-0048, A-0049, A-0050 (and A-0056, A-0061) are P0/R1 in FR-348; A-0354 in FR-048 and B-0599 in FR-177, both P0/R1 (CSV checked) |
| F-12 | MEDIUM | **OPEN** | SPIKES/SUMMARY.md (10:40) and DEVICE_SPIKE_REQUESTS.md (10:29) unchanged: S1/S3 still ask the sponsor to "run a test build"; no Decision_Log entry or sponsor question on the scope of D-076 (c). Only SA §10 mentions the question |
| F-13 | MEDIUM | **CLOSED** (Phase 9) | ADR-018 (ad-block engine) and ADR-019 (proxy stack) exist with options, trade-offs, risks; other missing ADRs scheduled (SA §11). Phase 10 does not include them (N-5) |
| F-14 | MEDIUM | **CLOSED** | Android Auto: the cited primary page (developer.android.com/training/cars) was fetched by this reviewer: it lists media, communication, navigation, POI, IoT, weather, and parked video, games, browsers; no download-manager category — the corrected claim holds. Jetpack Security claim marked UNVERIFIED and no longer a design reason (SA §9.1). Note: the correction team's own fetch left no record in `EVIDENCE_STORE` |
| F-15 | LOW | **CLOSED** | PRD §1 and NFR-COMP-06: "working assumption (D-012), channel strategy open until Phase 7" |
| F-16 | LOW | **CLOSED** | Rule CR-1 is the same in NFR-SAF-01, SA §9.1, Database_Design §1/§4.6, UI S-12/S-14, FR-117/278/356 |
| F-17 | LOW | **CLOSED** | API §5.2 lists the six aria2 notifications; §5.4 specifies webhooks; FR-369 gives events, payload, retry |
| F-18 | LOW | **CLOSED** | Performance_Standards §6 crosswalk; PEP §2; "PS governs" |
| F-19 | LOW | **CLOSED** (Phase 8) | Python: every FR has one release; FR-349…FR-381 carry "Split from"; 0 rows in two FRs; FP `release_phase` equals the FR's release for all 2,756 prioritised rows. Development_Roadmap §2 still says "31 do [span releases]" (N-4) |
| F-20 | LOW | **OPEN** | `X6_multi_mirror/mirror_runs.csv` (10:32) still lists only ports 18162 and 18161; SUMMARY S16 row unchanged. Owner: spike runner |
| F-21 | LOW | **OPEN** (disclosed) | NFR header: "The Chief Architect's §24 coverage check (BD-06) has not taken place"; the six owner reports do not exist (Dependency_Map ON-1). Belongs to the Phase 7 gate |

**Count:** 15 CLOSED (F-1, F-4, F-5, F-6, F-7, F-9, F-10, F-11, F-13, F-14, F-15, F-16, F-17, F-18, F-19); 3 PARTLY CLOSED (F-2, F-3, F-8); 3 OPEN (F-12, F-20, F-21).

## 3. Phase 10 review (first review)

### 3.1 Exit condition "dependency map complete"

| Check | Result |
|---|---|
| Every FR placed | Met in form: Dependency_Map §9 has one row for each of FR-001…FR-381 (Python: 381 distinct, none missing) |
| Every ADR placed | **Not met.** Dependency_Map §3–§4 and §11.2 list "ADR 17 of 17"; ADR-018 (ad-block engine) and ADR-019 (proxy stack), both added in correction round 1, appear nowhere in Phase 10 (grep: 0 occurrences in all four 13_ROADMAP files and Testing_QA_Plan). Consequences: FR-108/FR-116 (ad blocking, P0 R1 / P1 R2) map only to ADR-008; FR-032 (Proxy, P0 R1) maps to ADR-001…ADR-005 and an open node "multi-network bonding has no ADR", not to ADR-019 — the very dependency where S16 found a silent proxy bypass |
| Mechanical inheritance | §9.1 rule 7 gives split FRs the parent's dependencies. FR-373 (Android TV interface, R4) therefore depends on the signing key, self-updater, S13 and S15, which are the updater's dependencies, not the TV interface's. FR-318 (N-004 block ledger, R1) shows no spike, though SA §13.2 makes S2 device part and RT-11 its test |
| Open nodes | ON-1…ON-14 named (good practice). ON-13 says 16 baseline rows have no priority; Phase 8 now prioritises all 2,727 rows (FP §7, §8; Python check), so ON-13 is false |
| Counts | §11.1 is re-run for 381 FRs, but its note still describes "the pre-alignment reading of 347 FRs"; §11.2 says 76 NFRs (the NFR file has 77 distinct NFR rows); §5 says B2 has 417 rows (CSV: 421) |
| Development_Roadmap exit self-check | Stale: "FR-001…FR-347 (347 of 347)", "ADR (17 of 17)", "98 FRs (28%)", "16 unprioritised rows", although the file was re-saved at 11:21 by the alignment pass |

Verdict on this condition: **not met as written**. The map covers every FR but omits two ADRs that decide two P0 R1 FRs, carries inherited dependencies that are wrong for at least one split FR, and states an open node that Phase 8 has already closed.

### 3.2 Exit condition "no unsupported timelines"

| Check | Result |
|---|---|
| Durations | Development_Roadmap §5.2 reproduces the build plan's table exactly (R0 6–8 / 4–5 … total 90–116 / 52–66 weeks; `/home/claude/out/build_plan.md` §5.1 lines 488–494) with its ±30 % margin and the statement that no productivity measurement exists (line 477). No calendar date is given; R2a/R2b and R5+/P4 are explicitly not estimated |
| Support behind the durations | The figures are the build plan author's judgement, not measurements; the roadmap says so and calls the fit to Phase 8's scope UNKNOWN (§5.3 E1). The rationale in E1 uses stale scope (491 R1 rows, 1,394 R2 rows, 2,711-row baseline) |
| Cadences | Release_Strategy (beta every two weeks, stable every 4–6 weeks) and Maintenance (72 h extractor fix, monthly pack) are tagged [estimate] with a BP source; one cadence is marked "[RD proposal, no source for a cadence]" — honest labelling |

Verdict on this condition: **met**, with the reservation that the only timeline is an unmeasured estimate (N-10).

### 3.3 Other Phase 10 checks

- **Stale scope figures (N-4).** Development_Roadmap §2–§3: CSV "2,831 rows" (actual 2,847); R1 491 rows "484 P0 + 7" (actual 498 = 491 P0 + 7); R2 1,394 (actual 1,399); R2a 696 / R2b 698 (by the stated category rule: 691 / 708); R3 484 (actual 488); "31 [FRs] span releases" (0 now); "16 baseline rows … no priority yet". Testing_QA_Plan header inputs "FR-001…FR-347"; §8 R1 exit "232 facet cases + 84 parity cases" (now 86 P0 FRs and 330 P0 criteria); §9 table describes the original 617 cases. PRD §7 still shows R1 as "491 P0 + 7" (Phase 8 file; the CSV gives 491 P0 in R1 plus 1 P0 in R4, so PRD is correct and the roadmap's "484 P0" is the stale figure).
- **Excluded security content (N-2)**: Release_Strategy §6 (signed manifest, offline key, two pinned keys, citing the full build plan §9.3), §7 and Maintenance_Strategy §2.2 (signed plug-in repository, signed Python files, signed rule manifests); Testing_QA_Plan L10 and NFR-SAF-04 row (fuzzing; TC-00575 RETIRED); Development_Roadmap §4 and §6 (fuzzing kept). These contradict ADR-015, ADR-012, SA §9.7, NFR-COMP-06 and OD-4, and `Overnight_Open_Decisions.md` OD-4 claims Release_Strategy was already aligned.
- **Headers (N-8).** None of the six Phase 10 files states that its entry condition (Phase 9 accepted) is not met; Maintenance_Strategy was not touched by the alignment pass (11:01).
- **Positive.** The R2 split is reasoned and checked (0 FRs span R2a and R2b; 99 and 71 FRs reproduce); the 759 ODM- rows from a repackaged APK are made an entry condition for re-verification; the critical path, sponsor actions SP-1…SP-11 and the spike table are clear and sourced; no calendar date is invented.

### 3.4 Test inventory: does each matched case really test its criterion?

Python result: 330 P0 row-named criteria; each is matched to at least one active case. The match is of two kinds:

| Kind | P0 criteria | How matched | What the case contains |
|---|---|---|---|
| Older case re-aligned by word overlap (note "ALIGNED … tests FR-nnn criterion k") | 31 | Automatic, word overlap ≥ 0.32 (the retirement notes give the threshold) | Real steps written before correction round 1 |
| New case "written one-to-one from the criterion" (TC-00618…TC-01084) | 299 | Scenario and `expected_result` are the criterion text | One generic template: "1. Prepare the fixture or device state named in the criterion. 2. Exercise rows … as the criterion describes. 3. Measure or observe each value the criterion names … 4. Compare with the expected result …" (465 of the 467 new cases have this identical text, differing only in the row IDs inserted); `preconditions` and `failure_mode_covered` are templates too; notes: "Steps are generic and are detailed in Phase 10" |

**Random sample (32 P0 criteria, seed 20261118).** Grading: GOOD = the case's steps and expected result exercise what the criterion requires; PARTIAL = tests part of it; POOR = does not test it, or contains no test design (criterion restated).

| Result | Pairs | Examples |
|---|---|---|
| GOOD | 3 | FR-006 crit 6 ↔ TC-00604 (slow-loris, speed-floor watchdog); FR-085 crit 2 ↔ TC-00159 (clipboard foreground only); FR-246 crit 7 ↔ TC-00418 (Arabic and RTL-override names) |
| PARTIAL | 1 | FR-001 crit 2 ↔ TC-00002: expects connection count = segment count on the HTTP/2 endpoint too, while the criterion allows "records that the origin multiplexed"; uses packet capture where the criterion uses 50 ms sampling |
| POOR | 28 | All 28 are new criterion-copy cases with the generic template, e.g. FR-003 crit 1 ↔ TC-00624 (no fault list, no retry count, no Retry-After check), FR-001 crit 4 ↔ TC-00619 (no rig profile, no comparison run), FR-053 crit 5 ↔ TC-00705, FR-108 crit 1 ↔ TC-00781, FR-234 crit 1 ↔ TC-00957. Two are circular: FR-083 crit 5 ↔ TC-00733 "(see FR-004 criteria)", FR-083 crit 7 ↔ TC-00735 "(see FR-005)" |

**Census of all 31 word-overlap matches** (every one read): 16 GOOD (e.g. FR-001.1↔TC-00001, FR-032.1↔TC-00055/00608, FR-348.4↔TC-00505/00607, FR-269.1↔TC-00449); 11 PARTIAL (e.g. FR-003.3↔TC-00603 tests the length-change loop but not the "too many errors" limit; FR-006.4↔TC-00602 tests interrupt safety but not pause-within-1 s or restart; FR-032.2↔TC-00056 never makes the proxy fail; FR-048.1↔TC-00085 has no mid-download selection change; FR-073.3↔TC-00134 omits pause-all and the notification; FR-232.2↔TC-00383 never switches the system dark mode); 4 POOR (FR-083.1 pasting links ↔ TC-00152 file import; FR-110.3 "Clear cookies, history and cache" ↔ TC-00209 incognito; FR-194.1 filter correctness ↔ TC-00313 reachability and scroll speed; FR-242.2 folder-picker functions ↔ TC-00400 storage back-end hash match).

**Combined: 63 pairs read — 19 GOOD, 12 PARTIAL, 32 POOR.** Extrapolated to the 330 P0 criteria: about 16 GOOD + 11 PARTIAL + 4 POOR among the 31 overlap matches, and 299 criteria (91 %) backed only by a restated criterion with no test design. The same holds for 166 of the 200 P1 FRs, whose only cases are new template cases. The claim "every P0 criterion (330 of 330) … has a matching active case" (FP §7, FR §3, Testing_QA_Plan header, Overnight_Open_Decisions §2, Development_Roadmap exit check) is true only in the sense that a row exists; it does not show that tests exist. Also: 358 new cases carry the device-matrix environment and 45 ENG/BRW/UIX ones the JVM-rig environment, assigned by category rather than by what the criterion measures (e.g. TC-00705, a swarm rate-limit check, is a device-matrix case).

## 4. Further claims traced (38 claims, Phases 8–10)

| # | Document, location | Claim (short) | Source checked | Verdict |
|---|---|---|---|---|
| 1 | FP header | Baseline frozen, SHA-256 `89b6f423…5991ab`, 2,727 rows | `sha256sum`; row count | CONFIRMED |
| 2 | FP §2.1, FR §3 | P0 492, P1 1,525, P2 543, P3 106, P4 90; 91 not prioritised; 2,847 rows | FP CSV recount | CONFIRMED |
| 3 | FP §7 | All 479 T0 rows are P0 or listed with a reason | CSV: 463 P0 + 16 listed | CONFIRMED |
| 4 | FR §3 | 381 FRs: 86 / 200 / 33 / 40 / 22 | FR file parse | CONFIRMED |
| 5 | FR §1 | 2,756 of 2,756 prioritised rows mapped, one FR each | CSV `fr_id` vs FR source-row lists (0 mismatches) | CONFIRMED |
| 6 | FP §7; FR §3; Testing_QA_Plan; OOD §2; Dev. Roadmap exit | "Every P0 criterion (330 of 330) and every P1 FR (200 of 200) has a matching active case" | Case contents (§3.4) | PARTIAL (a row exists; 299 P0 criteria and 166 P1 FRs have only a restated criterion with generic steps) |
| 7 | FP §8 | A-0358 now carried by C-0256 | baseline notes of C-0256 "merged duplicate A-0358" | CONFIRMED |
| 8 | FP §8 | TDM-0049 → C-0152 | `research/turbodm_merge_review.csv` line 5 (DUPLICATE) | CONFIRMED |
| 9 | FP §8 | FDM-0233 → ODM-0362 | `research/fdm_merge_review.csv` line 18 | CONFIRMED |
| 10 | FP C-0466; PRD §6 | Android for Cars categories exclude download managers | developer.android.com/training/cars (fetched by this reviewer) | CONFIRMED |
| 11 | FR-001 crit 4 | S16: dynamic 7.15 s vs fixed 26.44 s at 8 connections; +1.2 % / +6.5 % on equal links | S16/RESULT.md lines 35–36, 60 | CONFIRMED |
| 12 | FR-006 crit 6; API §2.1b | Slow-loris 41 s instead of ~6 s; floor 4 KiB/s over 3 s; 6 aborts | S2/RESULT.md line 78 | CONFIRMED |
| 13 | ADR-017; SA §10.1 | 1 s burst: D1 27.35 MB/s for 8 s, 9.4 % over 25 MB/s | X4/RESULT.md lines 23, 28 | CONFIRMED |
| 14 | SA §9.6 | `HttpURLConnection` SOCKS5 with auth: 4 authenticated connections, SHA-256 match; wrong password refused | S16/RESULT.md lines 55–56 | CONFIRMED |
| 15 | ADR-018; OOD OD-6 | ADM blocks ads with hosts files only (T1 A363–A365) | team1 lines 801–803: hosts-based blocker, auto-update hosts, host sources | PARTIAL (rows show hosts blocking; "only" is an inference from absence) |
| 16 | SA §13.3 | 1.3 Mbit/s × 2 s tick ≈ 0.33 MB [computed] | arithmetic (0.325 MB) | CONFIRMED |
| 17 | SA §13.2 | 4 GiB at 1 MiB blocks = 4,096 `block_hash` rows | arithmetic | CONFIRMED |
| 18 | SA §13.1; §17 | 381 FRs traced; 313 designed, 68 deferred; release from the current FR file | Python: 381 rows, releases match | CONFIRMED |
| 19 | OOD §2 | 1,084 cases: 794 active, 290 retired, 467 new | CSV | CONFIRMED |
| 20 | OOD OD-4 "Files changed" | Release_Strategy aligned to OD-4 ("release integrity, download page") | Release_Strategy §6 still: manifest "signed with an offline key; two public keys pinned in the app" | FAILED |
| 21 | Dev. Roadmap §5.2 | R0 6–8/4–5 … total 90–116 / 52–66 weeks | build_plan.md §5.1 lines 488–494 | CONFIRMED |
| 22 | Dev. Roadmap §5.1 | ±30 % margin; no productivity measurement | build_plan.md line 477 | CONFIRMED |
| 23 | Dev. Roadmap §2 | Row counts from FP CSV "(2,831 rows)" | CSV: 2,847 | FAILED |
| 24 | Dev. Roadmap §2 | R1 491 rows = 484 P0 + 7 | CSV: 498 = 491 P0 + 7 P3 | OUTDATED |
| 25 | Dev. Roadmap §3 | R2 1,394 rows; R2a 696 / R2b 698 | CSV: 1,399; by the stated category rule 691 / 708 | OUTDATED |
| 26 | Dev. Roadmap §3.1 | 759 R2 rows carry ODM- IDs | CSV | CONFIRMED |
| 27 | Dev. Roadmap §4.2 | 23 P0 rows with evidence likely/unverified | CSV: 20 likely + 3 unverified | CONFIRMED |
| 28 | Dev. Roadmap §3.2 | 0 FRs span R2a and R2b; 99 and 71 FRs | CSV | CONFIRMED |
| 29 | Dev. Roadmap exit check | "347 of 347 FRs", "ADR 17 of 17", "16 unprioritised rows", "98 FRs" | FR file (381), ADR folder (19), FP (0 unprioritised), Dependency_Map §11 (113) | OUTDATED |
| 30 | Dependency_Map §11.2 | "ADR 17 of 17 placed" | ADR folder has ADR-001…ADR-019; ADR-018/019 absent from the map | FAILED |
| 31 | Dependency_Map ON-13 | 16 baseline rows have no priority, FR or dependency | FP CSV: every baseline ID prioritised or listed | FAILED |
| 32 | Dependency_Map §5 S5 | All B2 FRs = 417 rows | CSV: 421 B2 rows | OUTDATED |
| 33 | Dependency_Map §11.2 | NFR 76 of 76 | NFR file: 77 distinct NFR rows | OUTDATED |
| 34 | Testing_QA_Plan §3 | 1,156 kills in ~20 min; 150 kills on 2 GiB in ~9 min | S2/RESULT.md line 94 | CONFIRMED |
| 35 | Testing_QA_Plan NFR-SAF-04 row | Covered by TC-00575 (with fuzzing) | CSV: TC-00575 RETIRED, replaced by TC-01083 without fuzzing | FAILED |
| 36 | Testing_QA_Plan §8 R1 exit | "232 facet cases + 84 parity cases" | 86 P0 FRs; 330 P0 criteria | OUTDATED |
| 37 | Release_Strategy §2 | Google Play: `MANAGE_EXTERNAL_STORAGE` not allowed for download managers | requirements_report.md line 113: not a permitted use, temporary exception by declaration form only | PARTIAL (exception omitted) |
| 38 | Release_Strategy Arabic summary | Direct APK first "as the sponsor decided (D-012)" | D-012: "initial primary working assumption … strategy not finalized before Phase 7" | PARTIAL (the English body says "working assumption"; the Arabic summary for the sponsor overstates) |

**Totals:** 38 claims: 23 CONFIRMED, 4 PARTIAL (#6, #15, #37, #38), 6 OUTDATED (#24, #25, #29, #32, #33, #36), 5 FAILED (#20, #23, #30, #31, #35). Every sampled Phase 8 and Phase 9 claim holds (one PARTIAL each: #6 and #15); every FAILED and OUTDATED claim sits in a Phase 10 file or in the overnight decision record.

## 5. Consistency between Phase 8, Phase 9 and Phase 10

| Check | Phase 8 | Phase 9 | Phase 10 | Result |
|---|---|---|---|---|
| FR numbering | FR-001…FR-381, contiguous, no duplicates | §13.1 rows for all 381 | Dependency_Map §9: all 381; Development_Roadmap exit check and Testing_QA_Plan inputs: FR-001…FR-347 | Inconsistent in Phase 10 (N-4); SA header "Inputs used" and its Arabic summary also still say FR-001…FR-347 (N-12) |
| Release per FR | One release per FR; FP `release_phase` equals FR release for 2,756 rows | §13.1 release column matches for 381 rows | Dependency_Map §9 matches; Development_Roadmap §2–§3 totals stale | Phase 8 ↔ 9 consistent; Phase 10 totals stale (N-4) |
| R2 split | FP §2.2 recommends a split | — | R2a/R2b by whole categories, 0 FRs span both | Consistent; counts stale |
| ADRs | — | 19 ADRs | 17 ADRs | Inconsistent (N-3) |
| Updater integrity (OD-4) | NFR-COMP-06: no signed-manifest chain, no pinning | ADR-015: same; SA §9.7 item 5 removed | Release_Strategy §6: signed manifest, offline key, pinned keys | Inconsistent (N-2) |
| Plug-in / pack signing | — | ADR-012, §9.7 item 4 removed | Release_Strategy §7, Maintenance §2.2: signed repository and manifests | Inconsistent (N-2) |
| NFR-SAF-04 fuzzing | Removed | Not present | Testing_QA_Plan L10, NFR-SAF-04 row; Dev. Roadmap §4, §6 | Inconsistent (N-2) |
| Byte ledger (OD-1) | "bounded, crash-consistent" (X-7, NFR-DATA-03) | §13.3 same | Dependency_Map §8.1/§8.4 changed per OOD | Consistent; decision pending the sponsor (N-9) |
| Credential rule CR-1 (OD-7) | NFR-SAF-01, FR-117/278/356 | SA §9.1, DB §4.6 | — | Consistent |
| B-0223 split (OD-6) | FR-108 R1, FR-116 R2 | ADR-018 | Dependency_Map: FR-108/116 → ADR-008 only | Phase 10 does not reflect ADR-018 (N-3) |
| Open decisions | OD-1, OD-3, OD-4, OD-6, OD-7, OD-8 applied; OD-2 (§9.7 list) and OD-5 open | SA §14 same | ON-1…ON-14; OD list not referenced | Applied overnight in all phases before the sponsor's ruling (N-9) |
| Unprioritised rows | None | — | ON-13 says 16 | Inconsistent (N-4) |

## 6. Scope and sponsor-approval checks

| Check | Result |
|---|---|
| Payment out of scope | Met in Phases 8 and 9: payment rows OUT OF CURRENT SCOPE (45), `Entitlement` module removed (§9.7 item 9), licence-key sale not a gate (QAS §3, Dev. Roadmap §4). "Voucher" and "tariff" in N-013/N-015 are the user's mobile-data costs, not app payment. Release_Strategy disclaims payment. Minor: A-0407 `scope_status` still "IN SCOPE" (N-13) |
| Security limited to the six §24 items | Met in Phases 8 and 9 (SA §9.0 map; §9.7 removal list). **Not met in Phase 10** (N-2) |
| No code or pseudocode | None found: no code fences in any Phase 8–10 file; scan for declarations, SQL and manifest XML found nothing; API and DB documents use tables only |
| Nothing presented as sponsor-approved that he did not approve | No document states that the sponsor approved a gate or a decision he did not take. D-076 items are described as "sponsor instruction, applied by PM-1"; overnight decisions are marked "awaits the sponsor's decision; none is a sponsor decision" in `Overnight_Open_Decisions.md` and "for sponsor review" in SA §14. Two overstatements: Release_Strategy Arabic summary "as the sponsor decided (D-012)" for a working assumption (N-14); overnight choices are written into the requirement texts as settled requirements (N-9). Note: D-076 (b) applies "the D-075 fast track" under the sponsor's blanket instruction, while D-075 itself is still recorded as "Author's call … for sponsor review"; the documents cite D-075 as pending, which is the cautious reading |

## 7. New findings

Severity: **HIGH** = must be corrected before the gate can pass; **MEDIUM** = must be corrected or explicitly accepted by the Board with a reason; **LOW** = correct when convenient.

### HIGH

**N-1. The test inventory restates criteria instead of testing them, and the coverage claim overstates it.** `Test_Case_Inventory_staging.csv` TC-00618…TC-01084; claim repeated in FP §7, FR §3, Testing_QA_Plan header, Development_Roadmap exit check, `Overnight_Open_Decisions.md` §2. 299 of 330 P0 criteria (91 %) and 166 of 200 P1 FRs are covered only by cases whose `expected_result` is the criterion text and whose steps, preconditions and failure mode are one template ("Prepare the fixture … named in the criterion. Exercise rows … as the criterion describes …"), identical in 465 of 467 new cases; the notes defer the steps to "Phase 10", which is this phase. Of the 31 older cases matched by word overlap, 16 are good, 11 partial, 4 test something else (§3.4). In a random sample of 32 P0 criteria, 3 pairs are good, 1 partial, 28 poor. §18 requires test cases for every feature before the Phase 8 gate; a restated criterion is not a test case. *Correction:* for every P0 criterion write steps, fixture or data, and the measurement that decides pass/fail (the older spike-defect cases TC-00602…TC-00608 are the model); fix the 15 partial/poor overlap matches; re-word the coverage claim everywhere as "N criteria with a designed case, M with a placeholder".

**N-2. Phase 10 reinstates security content the sponsor excluded and that Phase 9 removed.** Release_Strategy §6 (update manifest "signed with an offline key; two public keys pinned in the app", source "BP-full §9.3"), §7 (signed Python files, signed rule manifests, signed plug-in repository); Maintenance_Strategy §2.2 (same); Testing_QA_Plan §2 L10 and §5 NFR-SAF-04 row ("exported-component fuzzing", TC-00575, which is RETIRED); Development_Roadmap §4 ("Kept: … exported-component fuzzing") and §6 (weekly fuzzing track). These are supply-chain security and fuzzing (§25 DEFERRED), contradict ADR-012, ADR-015, SA §9.7 items 4–6, NFR-SAF-04, NFR-COMP-06 and OD-4, and cite the build-plan section removed at the client's request. `Overnight_Open_Decisions.md` OD-4 records Release_Strategy as already aligned (claim #20, FAILED). *Correction:* align the four Phase 10 files with SA §9.7 / OD-4; list anything RD wants kept in the sponsor's list (OOD §3); correct the OD-4 "files changed" entry.

**N-3. The dependency map is not complete: two ADRs and their dependencies are missing.** Dependency_Map §3, §4, §9, §11.2 ("ADR 17 of 17"). ADR-018 (ad-block engine) and ADR-019 (proxy stack) are absent from all Phase 10 files. FR-032 (Proxy, P0, R1) is not linked to ADR-019 or RT-1's proxy-conformance dependency through it, although S16 found a silent proxy bypass; FR-108 (P0, R1) and FR-116 (R2) are not linked to ADR-018, which decides their split. This fails the §27 Phase 10 exit as written ("dependency map complete"). *Correction:* add ADR-018 and ADR-019 to §3, §4, §9 and §11; re-derive FR-032, FR-037, FR-108, FR-116 and every FR using the `net` proxy resolver.

### MEDIUM

**N-4. Phase 10 was not re-synced with the corrected Phase 8.** Development_Roadmap §2, §3, §5.3 E1 and exit check; Dependency_Map ON-11, ON-13, §5, §11.1 note, §11.2; Testing_QA_Plan header and §8–§9 (claims #23–#25, #29, #31–#33, #36). The roadmap's own exit self-check rests on 347 FRs, 17 ADRs, 98 open-node FRs and 16 unprioritised rows; ON-13 asserts a gap Phase 8 has closed. *Correction:* regenerate every Phase 10 count from the frozen CSV and the FR file, delete ON-13, update ON-11 (2,756 rows), and re-run the exit check.

**N-5. Mechanical dependency inheritance produces wrong edges.** Dependency_Map §9.1 rule 7: FR-373 (Android TV interface, R4) inherits signing key, self-updater, S13, S15 from FR-294; FR-318 (N-004, R1) shows no spike although SA §13.2 names the S2 device part and RT-11 as its test. *Correction:* review each split FR (FR-349…FR-381) and each innovation FR by hand.

**N-6. Gaps in Phase 8 exit conditions are presented as met.** FP §7 says tests "Met for P0 and P1" and criteria "Met for P0 and P1"; the 95 P2/P3/P4 FRs (739 rows) have provisional category criteria and 81 FRs have no case. §27 says "every feature". Rule 10 of §1 forbids silent relaxation. *Correction:* state the exit condition as not met for P2–P4 and ask the sponsor to accept the deferral explicitly (it is a sound proposal: write them when scheduled), or write them.

**N-7. Spike-scope question still not put to the sponsor (F-12, carried).** SUMMARY.md and DEVICE_SPIKE_REQUESTS.md unchanged; device requests still ask the sponsor to run "test builds" (Android code nobody is authorised to write before Phase 11). *Correction:* as F-12.

**N-8. Phase 10 headers omit the entry-condition statement.** None of Dependency_Map, Development_Roadmap, Release_Strategy, Maintenance_Strategy, Testing_QA_Plan states that Phase 9 is not accepted and D-075 is pending; Maintenance_Strategy (11:01) was not touched by the alignment pass. *Correction:* add the line as in Phases 8–9.

**N-9. Overnight decisions are written into the requirements as settled text before the sponsor rules.** NFR-DATA-03 (OD-1 relaxes "exact" to "bounded"), NFR-COMP-06 (OD-4), FR-115 (OD-3), FR-108/FR-116 (OD-6), NFR-SAF-01 (OD-7), FR-070/357/358 (OD-8). The decision record says each awaits the sponsor, but the requirement texts cite "alignment decision OD-n" without "pending sponsor". OD-1 is a relaxation of a stated requirement (§1 rule 10). The substance of each choice is reasonable and evidence-based (OD-1 rests on S2's measured kill behaviour). *Correction:* add "(pending sponsor decision, Overnight_Open_Decisions.md)" to each requirement that carries an OD choice; put OD-1 to the sponsor before the gate is closed.

### LOW

**N-10. The only timelines are unmeasured estimates.** Development_Roadmap §5 reproduces the build plan faithfully and labels it, but the build plan has no productivity data; E1 explains the fit with stale scope. Not an exit failure; the Board should read 90–116 / 52–66 weeks as indicative.

**N-11. Correction-round evidence not stored.** The Android for Cars page read on 2026-11-18 (F-14) has no record in `PROJECT_CONTROL/EVIDENCE_STORE/` (I re-fetched it; the claim holds).

**N-12. Stale FR range in Phase 9 headers.** System_Architecture "Inputs used" ("FR-001 to FR-347, file of 10:12") and its Arabic summary ("FR-001 إلى FR-347") although §13.1 covers FR-381.

**N-13. CSV field inconsistencies.** A-0407 `priority` EXCLUDED but `scope_status` IN SCOPE; B-0215's deferred Safe Browsing part and B-0223's R2 filter-engine part are recorded only in `rationale`, not as rows with their own scope or release, so they do not appear in the DEFERRED or R2 counts.

**N-14. Distribution wording in the sponsor's language.** Release_Strategy Arabic summary "كما قرر صاحب المشروع (D-012)" presents a working assumption as a sponsor decision; the channel table drops the temporary-exception nuance on `MANAGE_EXTERNAL_STORAGE` (claims #37–#38).

**N-15. Test environment assigned by category.** 358 new cases carry the full device matrix and others the JVM rig by domain, not by what the criterion measures (e.g. TC-00705, a torrent swarm rate-limit check, is a device-matrix case; UI cases in UIX with JVM-rig environment exist: 15).

## 8. Phase exit conditions and recommended verdicts (recommendation only; the Board and then the sponsor decide)

| Phase | §27 exit | State found |
|---|---|---|
| 8 | ID and priority for every feature | Met (F-1 closed) |
| 8 | Acceptance criteria for every feature | Met for P0 and P1; provisional for P2–P4 (N-6) |
| 8 | Tests for every feature | Not met in substance (N-1); P2–P4 none (N-6) |
| 8 | Essential safety section in the NFRs | Met; BD-06 check outstanding (F-21) |
| 9 | Alternatives, trade-offs and risks for every major decision | Met: 19 ADRs; remaining decisions scheduled with a release (SA §11) |
| 10 | Dependency map complete | Not met as written (N-3, N-5, N-4) |
| 10 | No unsupported timelines | Met (N-10 reservation) |
| All | Entry conditions | Not met (Phases 5–7 absent; D-075 pending the sponsor) — disclosed in Phases 8–9, not in Phase 10 (N-8) |

| Phase | Recommendation | Reasons and conditions |
|---|---|---|
| **Phase 8** | **REJECTED — FURTHER WORK REQUIRED** | The requirements themselves are now sound: the baseline drift, P0/P1 criteria, R1 resume scope, payment and anti-feature rows are corrected and reproduce exactly. The rejection rests on one §27 condition: tests. 91 % of the P0 "coverage" is a restated criterion with template steps, and the documents call the condition met (N-1, N-6). Limited resubmission: real test cases for all 330 P0 criteria (at least), fix the 15 partial/poor overlap matches, correct the coverage claims, put the P2–P4 deferral and OD-1 to the sponsor (N-6, N-9) |
| **Phase 9** | **ACCEPTED WITH CONDITIONS** | F-4, F-5, F-6, F-8 (Phase 9 part), F-13, F-16–F-18 are closed with evidence; all sampled Phase 9 claims hold. Not effective before Phase 8 is accepted and the sponsor rules on D-075. Conditions: sponsor confirmation of the §9.7 removals and OD-1…OD-8 (N-9); F-12 put to the sponsor (N-7); header FR range corrected (N-12) |
| **Phase 10** | **REJECTED — FURTHER WORK REQUIRED** | First review. The dependency-map exit is not met (two ADRs missing, wrong inherited edges, a false open node: N-3, N-5); the four roadmap/test files contradict the Phase 9 scope removals and reinstate excluded security work (N-2); the files are not re-synced to the corrected Phase 8 (N-4) and the test inventory is mostly placeholders (N-1). The timeline condition is met, and the R2 split, critical path, sponsor-action list and open-node practice are good work worth keeping |

**Spikes and records.** No spike file was re-checked beyond the claims in §4 (all matched). F-20 is still open.

## 9. Agent evaluation

Not given here. Under Research_Standards §26 the evaluator of each author is the owner named in `Agent_Assignments.md`, not IR-01. The findings above are the evidence the evaluators can use.
