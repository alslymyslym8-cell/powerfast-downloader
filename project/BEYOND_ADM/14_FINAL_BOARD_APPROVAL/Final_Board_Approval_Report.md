# Final Board Approval Report — Phase 11, download module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 11 — Final Board Approval (fast track D-075, download module only) |
| Owner role | Board of Directors, seats BD-01…BD-10 (BD-05 CISO DEFERRED, D-043) — Deliverables_Map item 23 |
| Date | 2026-11-18 |
| Status | **DRAFT — fast track D-075, not yet reviewed.** Board **recommendation only**. The sponsor decides (Research_Standards §27; Board_of_Directors.md "Decision rules"; D-007). Nothing in this report is a sponsor decision, and no gate below has been approved by the sponsor — **Sync-pass note (2026-11-18, evening): this draft dates from 11:57 and predates correction round 3, D-077…D-083 and the sync pass. Its counts (2,727-row master, FR-001…FR-381, 1,099 test cases, 2,847/2,756 prioritised rows) are superseded; see `PROJECT_CONTROL/MASTER_PROJECT_STATUS.md` (sync status). A re-issued Phase 11 package is pending (PENDING_TASKS SY-6)** |
| Inputs used | FAST_TRACK_BRIEF.md; `/home/claude/project/AUTONOMOUS_PLAN.md` (Log); `00_GOVERNANCE/Decision_Log.md` D-073…D-076; `00_GOVERNANCE/Research_Standards.md` §24, §25, §27; `00_GOVERNANCE/Board_of_Directors.md`; `PROJECT_CONTROL/Overnight_Open_Decisions.md`; `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` (IR-02), `Phase_8_10_Re_Review.md` (IR-01), `Phase_8_10_Final_Check.md` (IR-03, see §7); correction logs (Feature_Prioritization.md §9–§10, System_Architecture.md §16–§17, Development_Roadmap.md "Correction log", Testing_QA_Plan.md "Test design status"); `PROJECT_CONTROL/DEVICE_TESTS/DT-001…DT-004`; `/home/claude/project/SPIKES/SUMMARY.md`; `/home/claude/research/` (board_A/B/C reviews, APK readings, innovations_summary.md, build_plan_brief.md); `/home/claude/out/baseline_master.csv` |
| Limits | The Board read the files; it re-ran no review and no test. Counts are quoted from the cited files; the baseline tier counts were recomputed read-only from `baseline_master.csv` (2,727 rows, SHA-256 `89b6f423…5991ab`, the hash recorded in Phase_8_10_Re_Review.md header). All Board seats and reviewers are roles played by agents on the same underlying model (Research_Standards §15 disclosure). No device was used by anyone overnight |


> **Count note — Board ruling D-091 (2026-11-18), final sync:** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107); draft baseline 1,267; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,138 test cases (787 active). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

**توصية المجلس: مرفوض — يلزم بحث إضافي (REJECTED — FURTHER RESEARCH REQUIRED).** هذه توصية فقط، والقرار لصاحب المشروع، ولا يبدأ أي ترميز للمنتج قبل قراره (§27).

السبب باختصار: شرط دخول المرحلة 11 هو اكتمال كل المراحل من 0 إلى 10، والواقع أن المراحل 1 إلى 7 غير موجودة بصيغة المشروع. فِرق الاكتشاف (المرحلة 1) والتحقق والملفات التفصيلية والمواصفات (المرحلة 2) والفريق الأحمر (5) والابتكار (6) والجدوى (7) — عشرة فرق — أوقفها النظام عند إعادة تشغيل بيئة العمل (سُجِّل «stopped by the user») ولم يُعَد تشغيلها. المراحل 8 و9 و10 كُتبت فوق مادة البحث السابقة لـ Phase 1 (D-074) لا فوق مخرجات المراحل 1–7.

ما أُنجز فعلاً جيد ويستحق الإبقاء عليه: خط أساس من 2,727 ميزة، و381 متطلباً وظيفياً، و19 قرار معمارية (ADR)، وخارطة طريق R0–R5، و805 حالة اختبار فعّالة (تصميم فقط، لم يُنفَّذ أي منها)، وتجارب JVM أثبتت سلامة الاستئناف بعد 1,306 قتلاً مفاجئاً (55 من 55 ملفاً سليماً) لكنها ليست على هاتف. المراجعتان المستقلتان: المرحلة 8 «مرفوضة» مرتين (بسبب الاختبارات)، والمرحلة 9 «مقبولة بشروط»، والمرحلة 10 «مرفوضة» مرة. وبعد جولة التصحيح الثانية أوصى الفحص النهائي المستقل (IR-03) بأن تكون المراحل 8 و9 و10 «مقبولة بشروط» (مؤقتاً، بانتظار صاحب المشروع)، إذ صارت حالات اختبار P0 حقيقية (38 جيدة من عيّنة 40)، مع شرط توحيد أرقام التغطية المتناقضة بين الملفات. هذا لا يغيّر توصية المرحلة 11 لأن المراحل 1–7 ما زالت غير موجودة.

المطلوب من صاحب المشروع (التفاصيل في §6): الحكم على المسار السريع D-075 وعلى نطاق التجارب D-076(ج)؛ الحكم على القرارات الليلية OD-1…OD-8 وعلى حذف البنود الأمنية الأحد عشر؛ تقرير إعادة تشغيل الفرق العشرة الموقوفة؛ تنفيذ اختبارات الجهاز DT-001…DT-004؛ التسجيل في توثيق مطوّري Google (بعد تثبيت اسم الحزمة وتوليد مفتاح التوقيع ونسخه احتياطياً)؛ طلب رأي محامٍ في فصل الترخيص (نواة مغلقة + حزمة GPL منفصلة)؛ ثم قرار المرحلة 11 نفسه.

---

## 1. Status of every phase (download module)

Legend: **done** = exists and approved by the sponsor; **reviewed** = exists as draft and has had an independent review; **draft** = exists, not independently reviewed; **missing** = no deliverable in the project's required location and format. "Pre-Phase-1 input" = research done before D-073, registered under D-074 as input "not treated as verified".

| Phase | Status | §27 exit condition | Met? | Evidence |
|---|---|---|---|---|
| 0 Organization and Governance | **done** | Sponsor approves the Phase 0 package | **Met** | Decision_Log D-073 ("Phase 0 package approved (OI-4); Phase 1 authorised (OI-5)") |
| 1 Competitor and Technology Discovery | **missing** (pre-Phase-1 input only) | Registries verified; independent search done; coverage report per category; sponsor approves the Tier 1 list | **Not met** | `01_COMPETITOR_DISCOVERY/` subfolders are empty; `Wave1_Discovery_Records.csv` and `Tier1_Evidence_Verification.csv` do not exist; Wave 1 discovery and Tier 1 verification agents were stopped (AUTONOMOUS_PLAN Log 10:16); search 1X "not started" (Log 10:39); every `APPLICATION_REGISTRY.csv` row is an unverified seed (SESSION_HANDOFF "Warnings"). Input available: 8 team reports and 3 Board reviews in `/home/claude/research/` |
| 2 Individual Audits | **missing** (pre-Phase-1 input only) | Every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted | **Not met** | `02_INDIVIDUAL_AUDITS/{ADM,1DM,IDM,FDM,JDownloader,Other_Applications}/` are empty; both dossier teams and both specification teams stopped (Log 10:16). Input available: 6 static APK readings (ADM 14.0.38, 1DM+ 20.0 repackaged copy, FDM 6.36.0, Turbo DM 8.05, Flud 1.8.3.1, tTorrent Lite 1.8.3 — FAST_TRACK_BRIEF "Inputs") |
| 3 Research Consolidation | **missing** in project format; working master exists | Database QC passed; every feature traces to evidence | **Not met** | `04_MASTER_FEATURE_DATABASE/All_Features.md` still reads "Features recorded: **0**" (09:16 template). Working master `/home/claude/out/baseline_master.csv` rebuilt at 10:39 with the four-app merge review: 2,727 rows (Log 10:39). No Quality_Control_Record. Merge package staging files "never verified or zipped" (Log 10:16) |
| 4 Competitive Baseline | **missing** | Draft baseline issued; completeness conditions 1–8 and 10 met | **Not met** | `04_MASTER_FEATURE_DATABASE/Minimum_Baseline.md`: "Status: **NOT ESTABLISHED**", conditions 1–5 "Not met" |
| 5 Red Team | **missing** | Every major objection answered; condition 9 met; baseline formally approved | **Not met** | `05_RED_TEAM/` empty; Red Team agent stopped (Log 10:16) |
| 6 Innovation | **missing** (pre-Phase-1 input only) | Each proposal has the ten fields and a prior-art search | **Not met** | `06_INNOVATION/` empty; innovation agent stopped. Input: `innovations.csv`, 120 ideas, with a novelty check its own author calls limited (innovations_summary.md §5) |
| 7 Feasibility (security part DEFERRED) | **missing** | Technical, legal, financial sign-offs; BD-06 essential-safety check; distribution and licence decisions made | **Not met** | `07_FEASIBILITY/` empty; feasibility agent stopped. Licence, browser, platform and SDK choices exist only as working decisions under D-076 (a), "subject to a lawyer's review". BD-06 §24 check "has not taken place" (re-review F-21, OPEN) |
| 8 Product Requirements | **reviewed** (three times) + corrected twice | Every feature has ID, priority, acceptance criteria and tests; essential-safety section in the NFRs | **Not met as a whole** | ID and priority: met (re-review F-1 CLOSED; P0 492, P1 1,525, P2 543, P3 106, P4 90, not prioritised 91). Criteria: met for P0/P1, provisional for the 95 P2–P4 FRs (re-review N-6). Tests: IR-01 found 299 of 330 P0 criteria backed only by restated templates (N-1); the test-design team then reports 330/330 P0 and 187/200 P1 with real designs, none executed, and 81 P2–P4 FRs with no case (Testing_QA_Plan "Test design status"). IR-03 then sampled 40 P0 criteria: 38 GOOD, 2 PARTIAL, 0 POOR; P1 sample 4 GOOD, 8 PARTIAL, 3 POOR (Phase_8_10_Final_Check §2, NF-3). Coverage statements across the files still contradict the rewritten inventory (NF-1). Safety section: met (NFR §12). Entry (Phase 7) not met. IR-02 and IR-01 recommended **REJECTED — FURTHER WORK REQUIRED**; IR-03 now recommends **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)**, or a short re-sync rejection if the Board will not condition contradictory documents (Final_Check §7) |
| 9 System Architecture | **reviewed** (three times) + corrected | Alternatives, trade-offs and risks for every major decision | **Met in form; entry not met** | 19 ADRs (ADR-001…ADR-019); IR-01: "Met: 19 ADRs; remaining decisions scheduled with a release" (re-review §8). 381/381 FRs traced, 313 designed, 68 architecture-deferred (Overnight_Open_Decisions §2). IR-01 **ACCEPTED WITH CONDITIONS**; IR-03 **APPROVED WITH CONDITIONS (provisional)**, "no regression" (Final_Check §7) |
| 10 Roadmap and Testing | **reviewed** (twice: REJECTED, then APPROVED WITH CONDITIONS) + corrected (round 2) | Dependency map complete; no unsupported timelines | **Met as written (IR-03); author's self-check: not met as a whole** | IR-01 recommended **REJECTED** (N-2, N-3, N-4, N-5). After correction round 2 the author's own exit check reads "**NOT MET as a whole**": map coverage complete (381 FRs, 77 NFRs, 19 ADRs) but 112 of 381 FRs (29.4%) depend on open nodes or pending sponsor decisions; timelines "Met, with a reservation" — only unmeasured build-plan estimates (Development_Roadmap "Phase 10 exit check"). IR-03: both §27 exit conditions "met as written", correctness of mechanical edges "partly met (disclosed)"; one excluded tamper-monitoring item remains (NF-2); recommends **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** (Final_Check §3, §7) |
| 11 Final Board Approval | **draft** (this report) | Board outcome, then the sponsor's decision; no coding before this | Pending sponsor | This document |

**Entry conditions.** Under §27 Phase 11 needs "All above". Phases 1–7 are missing; Phases 8–10 were run without their entry conditions, disclosed in each header under D-075, which is itself an author's call "taken overnight, for sponsor review" (Decision_Log D-075).

## 2. What happened overnight (facts the sponsor needs)

1. **Fast track.** At 09:26 the sponsor asked for all phases up to 10 by wake-up; PM-1 recorded D-075 (Phases 2–10, download module only, gates provisional, Phases 5+ to be re-run on the full baseline) (AUTONOMOUS_PLAN "REVISED 09:30"; Decision_Log D-075).
2. **Ten teams stopped.** The ten agents started before about 09:35 — merge package, Wave 1 discovery, Tier 1 verification, two dossier teams, engine specifications, Android/media/browser specifications, Red Team, innovation, feasibility — were reported by the system as "stopped by the user" at a workspace restart, and were **not restarted** (AUTONOMOUS_PLAN Log 10:16; SESSION_HANDOFF "Decisions taken overnight"). The Board records this as a system stop at a restart, not as a sponsor instruction to cancel the research; whether to rerun them is the sponsor's decision.
3. **What was built instead.** Phase 8 (8 files), Phase 9 (4 documents, 17 then 19 ADRs), Phase 10 (roadmap, dependency map, test plan, release and maintenance strategy), JVM spikes, two correction rounds, an alignment pass and a test-design round (AUTONOMOUS_PLAN Log 09:58–11:50).
4. **Spikes.** Run under D-076 (c), whose scope "is PM-1's reading, for sponsor review" (Decision_Log D-076). The spike agent ran `rm -f /tmp/dl/*` (loose top-level files in an existing `/tmp/dl` only; "unknown whether anything else was there") (AUTONOMOUS_PLAN Log 10:45). IR-02 found the spikes go "beyond the letter of the coding exception" (F-12); still OPEN (re-review F-12, N-7).
5. **Baseline drift.** The master grew from 2,711 to 2,727 rows at 10:39 after the four-app merge review (+16 features that wrong matches had hidden) (Log 10:39); Phase 8 was re-synced (re-review F-1 CLOSED).

## 3. Assessment by Board seat

| Seat | Remit (Board_of_Directors.md) | Assessment |
|---|---|---|
| **BD-01** CEO | Every phase exit; Phase 11 decision | Seven of eleven prior phases have no deliverable in the project; §27 makes Phase 11 depend on all of them. The product direction is clear and not an "ADM clone" (R1 = ADM parity, R5 = signature innovations, Development_Roadmap §2). Recommends REJECTED — FURTHER RESEARCH REQUIRED, keeping Phases 8–10 as drafts to be re-validated. |
| **BD-02** CTO | Phases 7, 9, 10; rejects a feasibility claim without a named mechanism | Mechanisms are named in 19 ADRs, and spike defects SR-1…SR-14 have a home (re-review F-4 CLOSED). But the main transport (OkHttp, ADR-002) is untested: "no OkHttp code ran in any spike" (System_Architecture header). Phase 7 does not exist, so the CTO cannot sign it. |
| **BD-03** CPO | Phases 4, 8; UI/UX | Every baseline row has ID and priority (F-1 CLOSED). P2–P4 criteria are provisional (N-6) and no Phase 4 baseline was issued. 759 R2 rows rest on a repackaged 1DM+ copy until DT-002 returns (DT-002 §6). Not signed. |
| **BD-04** CRO | Phases 1–3; every dossier | No Phase 1 registry verification, no search 1X, no dossier, no QC record (§1 rows 1–3). Pre-Phase-1 reports were accepted with conditions by Boards A–C, but Team 1 was REJECTED as primary reference (board_A_review §1) and was later revised from the APK. Not signed. |
| BD-05 CISO | — | DEFERRED (D-039, D-043). Holds no sign-off. Eleven security items removed overnight await the sponsor's confirmation (Overnight_Open_Decisions §3). |
| **BD-06** Chief Architect | Phase 9; ADRs; §24 essential-safety coverage | ADRs meet the alternatives/trade-offs/risks rule (re-review §8). The §24 check across the six owner reports has not taken place and the six owner reports do not exist (F-21 OPEN). Phase 9 acceptable with conditions; essential-safety sign-off withheld. |
| **BD-07** CQO | QA, acceptance standards, test plan | 1,099 test rows, 805 active, 294 retired; test designs reported for 330/330 P0 criteria and 187/200 P1 FRs, 13 only outlines; none executed; 81 P2–P4 FRs have no case; PS-07, PS-13, PS-14, PS-18 thresholds unset (Testing_QA_Plan "Test design status"). IR-03 confirms the P0 designs are now real (38 of 40 sampled GOOD) but P1 is weaker (4/8/3) and the coverage statements contradict each other (Final_Check NF-1, NF-3). Test plan acceptable with conditions; nothing executed, so quality not signed. |
| **BD-08** Chief Innovation Officer | Phase 6; prior-art search | 120 ideas, 52 "not found in any app examined" (innovations_summary §2), but the novelty search was ~90 keywords, 5 web searches and 5 fetches (same, §5). Board C found only 15 of Team 8's 50 ideas still "not found" (board_C_review §1). No Phase 6 deliverable. Not signed. |
| **BD-09** Chief Android Engineer | Android feasibility; channel restrictions | No Android Feasibility Report (Phase 7 missing). No device was used; S1, S3–S13, S15, S17–S20 and the power-cut part of S2 need a phone, and some need a test build that cannot be made before Phase 11 (SPIKES/SUMMARY "Still needs a phone"; F-12). Not signed. |
| **BD-10** Chief Performance Engineer | Performance Engineering Plan; benchmark method | Methods exist and JVM results are honest (X2 PASS 0.53 ms p95; X4 FAIL at 1 s burst, PASS at 0.1 s; S16 dynamic split 7.15 s vs 26.44 s) (SPIKES/SUMMARY). No phone measurement; DT-004 baseline outstanding. Plan acceptable as draft; thresholds not signed. |

Independent reviewers: IR-02 (first review, 58 claims, 6 failed), IR-01 (re-review: 15 of 21 findings closed, 3 partly, 3 open; 15 new findings N-1…N-15), IR-03 (final check after correction round 2: P0 sample 38 GOOD / 2 PARTIAL of 40; Phases 8–10 APPROVED WITH CONDITIONS, provisional — §7). ADV-1 (legal adviser, non-voting): the licence split rests on the verified licence table (board_B_review §5) and still needs a qualified lawyer (D-076 (a)).

## 4. Board recommendation

**REJECTED — FURTHER RESEARCH REQUIRED.**

Reasons:

1. §27: Phase 11 needs "All above". Phases 1–7 have no deliverable in the project (§1). Board decision rule: "If any critical research area is incomplete, the outcome is REJECTED" (Board_of_Directors.md "Decision rules"). Discovery, audits, the Red Team and feasibility are critical areas, not deferred or excluded ones.
2. Phases 8–10 now carry an independent recommendation of APPROVED WITH CONDITIONS (provisional) from IR-03, but its conditions are open (NF-1 contradictory coverage statements, NF-2 one excluded security item, P2–P4 deferral, OD rulings), and IR-03 itself notes the entry conditions "remain unmet" (Final_Check §7).
3. Nothing has run on a phone. The claims that matter most for R1 (background survival, power-cut resume, OEM killers, OkHttp segmentation and SOCKS) are UNKNOWN (SPIKES/SUMMARY; DEVICE_SPIKE_REQUESTS.md).
4. Several decisions taken overnight change requirements (OD-1 relaxes "exact" byte accounting to "bounded", re-review N-9) and await the sponsor.

What this recommendation does **not** mean: the Phases 8–10 work is not discarded. IR-01 called the requirements "now sound" apart from tests, Phase 9 "ACCEPTED WITH CONDITIONS", and the R2 split, critical path and sponsor-action list "good work worth keeping" (re-review §8). The Board recommends keeping them as provisional drafts, to be re-validated once Phases 1–7 exist.

## 5. Conditions for a resubmission to reach at least APPROVED WITH CONDITIONS

| # | Condition | Source of the condition |
|---|---|---|
| C-1 | Sponsor rulings on D-075, D-076 (c), OD-1…OD-8 and the 11 security removals | Decision_Log D-075, D-076; Overnight_Open_Decisions §1, §3 |
| C-2 | Phase 1 for Wave 1: verified registries, independent search 1X, coverage report per category, Tier 1 list approved by the sponsor | §27 Phase 1 |
| C-3 | Phase 2: dossiers for Tier 1 download apps (ADM, 1DM, IDM, FDM, JDownloader at least), verified and cross-reviewed; DT-001 and DT-002 results filed | §27 Phase 2; DT-001, DT-002 |
| C-4 | Phases 3–4: QC record and a draft Minimum Baseline from the frozen 2,727-row master | §27 Phases 3–4; Minimum_Baseline.md |
| C-5 | Phase 5 Red Team objections answered; Phase 6 proposals with ten fields and prior-art search; Phase 7 sign-offs incl. lawyer opinion on the licence split and BD-06 §24 check | §27 Phases 5–7; F-21 |
| C-6 | Phase 8: re-sync every coverage statement to the test CSV and cite TC-01089…TC-01099 in their FRs; P2–P4 deferral accepted by the sponsor or written; P1 facet-only and outline cases designed before R2 test entry | Final_Check NF-1, NF-3, §7; re-review N-6 |
| C-7 | Phase 10: remove or refer the tamper-monitoring row; hand-review innovation and category edges before R1 scope freeze; reduce the 13 open nodes; re-estimate durations from a measured rate at the R1 gate | Final_Check NF-2, NF-4, §7 |
| C-8 | Device evidence: DT-003, DT-004 and the device spikes that need no unauthorised build | DT-003, DT-004; SPIKES/DEVICE_SPIKE_REQUESTS.md |
| C-9 | Remaining record items: F-20 (X6 CSV), N-11 (evidence store), N-12, N-13, N-15 | re-review §2, §7 |

## 6. What the sponsor must decide or do

1. **D-075 (fast track):** accept the Phase 8–10 files as provisional drafts, or reject them. (Decision_Log D-075)
2. **D-076 (c) (spikes):** confirm or narrow the throwaway-spike exception; note the `rm -f /tmp/dl/*` incident. (Decision_Log D-076; review F-12/N-7; AUTONOMOUS_PLAN Log 10:45)
3. **Overnight decisions OD-1…OD-8:** rule on OD-1 (byte ledger "bounded"), OD-2 (keep the 11 security removals or name items to reinstate), OD-3 (Safe Browsing toggle deferred), OD-4 (updater relies on Android signature check + TLS + SHA-256), OD-6 (ad-block split R1/R2), OD-7 (credential backup rule CR-1), OD-8 (sync/hosters architecture deferred). OD-5 (speed floor) stays open until device tests. (Overnight_Open_Decisions §1, §3)
4. **Stopped teams:** decide whether to rerun the ten stopped teams (merge package, Wave 1 discovery, Tier 1 verification, two dossier teams, engine specs, Android/media/browser specs, Red Team, innovation, feasibility). The Board recommends yes. (AUTONOMOUS_PLAN Log 10:16)
5. **Device tests DT-001…DT-004:** ADM settings screenshots; genuine 1DM from Google Play (gate for 759 R2 rows); Turbo Wi-Fi + mobile data; ADM/1DM/FDM speed and background baseline. All four are OPEN. (PROJECT_CONTROL/DEVICE_TESTS)
6. **Google developer verification:** freeze the package name, generate and back up the signing key, then register (fee USD 25, spike S13). (D-076 (a); build_plan_brief §1 item 3; re-review §4)
7. **Lawyer opinion:** on the licence split (closed core with permissive libraries + separately distributed GPL-3.0 Extractor Pack over IPC). (D-076 (a); build_plan_brief §4 risk 5)
8. **P2–P4 criteria and tests:** accept writing them when each release is scheduled, or require them now. (re-review N-6)
9. **Phase 11 decision:** accept, change or overrule this recommendation. No coding of the product starts before this decision. (Research_Standards §27)

## 7. Final check by IR-03

`PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` was "IN PROGRESS" when this report was first drafted; at the re-read before filing its status was "Reviewer's report (complete)". Its verdicts (recommendations only; each "provisional, sponsor approval pending" and of "no effect until the sponsor rules on D-075"):

| Phase | IR-03 recommendation | Main conditions (Final_Check §7) |
|---|---|---|
| 8 | APPROVED WITH CONDITIONS | Re-sync coverage statements (NF-1); sponsor accepts P2–P4 deferral; sponsor rules on OD-1…OD-8 and the §9.7 removals; P1 facet/outline cases before R2 test entry (NF-3); F-21 at Phase 7 |
| 9 | APPROVED WITH CONDITIONS | Sponsor confirms removals and OD-1…OD-8; spike-scope question F-12/N-7 put to the sponsor; F-20 fixed |
| 10 | APPROVED WITH CONDITIONS | Tamper-monitoring row (NF-2); exit check and test-plan counts re-synced (NF-1); hand review of edges (NF-4); open nodes carried into Phase 11; durations re-estimated at R1 |

IR-03 adds: "If the Board will not attach conditions to a gate whose documents contradict each other on test status (NF-1), the alternative for Phases 8 and 10 is 'REJECTED — FURTHER WORK REQUIRED' for a short re-sync only. The substance does not need rework." Its five open items: NF-1; outstanding sponsor rulings (D-075, OD-1…OD-8, the 11 removals); 81 P2–P4 FRs without tests; NF-2; F-12/N-7 (Final_Check §8).

**Effect on the Board's recommendation.** The Board accepts IR-03's view that Phases 8–10 are acceptable drafts with conditions. This does not change the Phase 11 recommendation: Phases 1–7 are still missing, and Phase 11 requires "All above" (§27). The recommendation stays **REJECTED — FURTHER RESEARCH REQUIRED**.

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header note: report superseded by correction round 3 and the sync pass; re-issue pending (SY-6) | Header |
