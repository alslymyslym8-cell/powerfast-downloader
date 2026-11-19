# Final Independent Review — Phases 1 to 10 (download module, fast track D-075)

| Field | Value |
|---|---|
| Phase | Final independent review of Phases 1–10 after the evening correction rounds (Phase 1 Verifier, Phase 2 correction round, merge review 2, circumvention exclusions, Phase 6 prior-art completion, Phase 8 round 3, sync pass, Board rulings D-079…D-085) |
| Reviewer | IR-04, a freshly started agent. It wrote none of the reviewed files, took part in no earlier review or correction, and received no author reasoning beyond the files themselves |
| Date | 2026-11-18 (evening, after the 19:31 log entry of `AUTONOMOUS_PLAN.md`) |
| Status | Reviewer's report. Recommendations only: the Board decides each gate, then the sponsor (Research_Standards §27). Nothing here is a Board or sponsor decision |
| Governance applied | Research_Standards §2, §10, §11, §15, §16, §22, §23, §24, §25, §27; Decision_Log D-073…D-085 |
| Earlier reviews whose findings are tracked | `Phases_1_7_Independent_Review.md` (F-01…F-14 and conflicts C-1…C-18); `Phase_2_Dossier_Review.md` (20 findings, here DR-F-01…DR-F-20); `Phase_8_10_Re_Review.md` (N-1…N-15) and its first review (F-1…F-21, tracked as P8-F-1…P8-F-21); `Phase_8_10_Final_Check.md` (NF-1…NF-6); `05_RED_TEAM/Red_Team_Report.md` (RT-OBJ-001…021) |
| Method | Evidence, not correction logs. Read-only Python (`python3 -I`, scripts in `/tmp/ir04`, outside the project tree) over every count claimed; full re-run of `merge.py` into a scratch copy to reproduce the master; census checks where cheap (Tier 1 cross-references against the current merge maps; circumvention rows; FR mapping both ways; test references); random samples with fixed seeds for the rest. Web: 8 page fetches (budget 15) and 3 web searches |
| Limits | Same underlying model as every author (§15 standing disclosure); the project controller wrote the brief. Samples are samples. GitHub API access was refused in this session, so repository facts were re-read from the repository pages through the fetch tool, which shows rounded star counts and no commit dates. No application was run. No project file other than this report was written |


> **Count note — Board ruling D-091 (2026-11-18), final sync:** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107); draft baseline 1,267; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,138 test cases (787 active). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص بالعربية

راجعتُ المراحل 1–10 بعد تصحيحات المساء، بالأدلة لا بسجلات التصحيح. **الأرقام سليمة:** أعدتُ عدّ ملف الأولويات (2,863 صفاً؛ 2,609 مرتَّبة؛ R1a ‏350، R1b ‏101، R2 ‏649 = R2a ‏426 + R2b ‏223، R3 ‏481، R4 ‏162، R5 ‏25، R5+ ‏63، 680 معلّقة) فطابق ملف ‎.md‎ وخارطة الطريق وPRD وملف الحالة؛ والربط بين الصفوف والمتطلبات سليم في الاتجاهين (381 متطلباً فعّالاً، صفر أخطاء)؛ والاختبارات 1,117 (767 فعّالة)؛ وأعدتُ بناء القائمة الرئيسية بالسكربت فخرجت مطابقة بايتاً ببايت (2,738 صفاً، 796 تعديلاً، البصمة ‎f0050153…‎). الاكتشاف 661 والسجل 484 والتقنيات 46 والفئة الأولى 20 منتجاً — صحيحة، لكن السجل والتقنيات موجودان في ملفات «_new» مؤقتة، والسجلات الرسمية لم تُحدَّث منذ 09:16. **لا يوجد شيء من التحايل على ضوابط الوصول مجدولاً**، إلا أن قرار المجلس D-085 (حدود «إعادة الاتصال» في B-0608 وB-0662 وRTF-0006) لم يُطبَّق في أي ملف. **ولا شيء يشترط التسجيل لدى Google** إلا حالة اختبار واحدة فعّالة (TC-00567) ما زالت تفحص «تسجيل التحقق من المطوّر». أخطر ما وجدت: (1) المرحلتان 3 و4 لا مخرجات لهما في المشروع إطلاقاً (قاعدة البيانات الرئيسية خارج المشروع، ولا سجل ضبط جودة ولا خط أساس)، وملف الردود على اعتراضات الفريق الأحمر غير موجود؛ (2) 12 من منتجات الفئة الأولى العشرين بلا ملف تدقيق؛ (3) 1,110 سجلات من نسخة 1DM+ المقرصنة ما زالت «مؤكَّدة» رغم أن قرار المجلس D-082 جعلها غير مقبولة؛ (4) 26 سجلاً ما زالت «مؤكَّدة» مع أن مراجعة الدمج الثانية أزالت دليلها الوحيد، منها 19 بأولوية P0 في الإصدار الأول. التوصية: المرحلة 1 مقبولة بشروط؛ المرحلة 2 مرفوضة كبوابة (الملفات الثمانية مقبولة بشروط)؛ المرحلتان 3 و4 مرفوضتان؛ المرحلة 5 مرفوضة كبوابة (التقرير نفسه جيد)؛ المراحل 6 و7 و8 و9 و10 مقبولة بشروط. **لا يستطيع المجلس الآن إصدار حزمة المرحلة 11 بتوصية موافقة**؛ يمكنه فقط إرسال حزمة حالة بتوصية «مرفوض — يلزم بحث إضافي» أو طلب إعفاء صريح من صاحب المشروع.

## 1. Per-phase verdicts

| Phase | §27 exit condition | Exit met now? | Recommended verdict | Conditions / reasons |
|---|---|---|---|---|
| **1 Discovery** | Registries verified; independent search done; coverage report per category; sponsor approves the Tier 1 list | **Met with conditions.** 1X, 1Y, 1Z done; 9 coverage reports; Verifier pass; Tier 1 list (20 products, 21 records) approved by the Board under delegation (D-081), not by the sponsor in person | **ACCEPTED WITH CONDITIONS** | (1) The sponsor confirms the Tier 1 list in the Phase 11 package (§27 names the sponsor; D-081 lets him overrule). (2) Promote the `*_new` staging registries into `APPLICATION_REGISTRY.csv` / `TECHNOLOGY_REGISTRY.csv` / `SOURCE_REGISTRY.csv` and update the traceability matrix (IR4-07). (3) Verifier report to say 180 of 265 rows were re-read against a source, not 265 (IR4-08). (4) 552 of 661 versions UNKNOWN: carry as open tasks (§22). (5) Chinese stores stay NOT INVESTIGATED (D-080) in every coverage figure |
| **2 Audits** | Every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted | **Not met.** 8 dossiers exist (7 Tier 1 products + DSK-003 documentation-only); 12 of 20 Tier 1 products and all 137 Tier 2 have none (IR4-02) | **REJECTED — FURTHER WORK REQUIRED** (as a gate). The 8 existing dossiers: **ACCEPTED WITH CONDITIONS** (DSK-003 as documentation-only, D-082 (3)) | Write the 12 missing Tier 1 dossiers (Download Navi, DAP, Loader Droid, XDM, Motrix, Persepolis, uGet, EagleGet, yt-dlp, qBittorrent, Cat-Catch, Xunlei), or obtain an explicit sponsor ruling that narrows the Wave 1 gate; DT-002 remains the only remedy for 1DM; DR-F-13 source labels when the registries exist |
| **3 Consolidation** | Database QC passed; every feature traces to evidence | **Not met.** No deliverable in the project: `All_Features.md`, `Feature_Matrix.csv`, `Feature_Traceability.csv`, `FEATURE_REGISTRY.csv` are the 09:16 templates; no `Quality_Control_Record.md`, no `Category_Scheme.md`; the master lives outside the tree (`/home/claude/out/`) with no A–F class per row (IR4-01). No earlier review covered Phase 3 | **REJECTED — FURTHER WORK REQUIRED** | Import the master (and per-row A–F evidence) into `04_MASTER_FEATURE_DATABASE/`; write the QC record; fix IR4-03, IR4-04, IR4-10 |
| **4 Baseline** | Draft baseline issued; §21 conditions 1–8 and 10 met | **Not met.** `Minimum_Baseline.md` "NOT ESTABLISHED"; no `Evidence_Coverage_Report.md`, no `Unverified_Findings.md`; RT-OBJ-001 open | **REJECTED — FURTHER WORK REQUIRED** | Issue the draft baseline after Phase 3 QC |
| **5 Red Team** | Every major objection answered in writing; condition 9 met; baseline formally approved | **Not met.** Condition 9 met by the report; `05_RED_TEAM/Objection_Responses.md` does not exist (answers are scattered across correction logs, and 6 objections are still OPEN, §3); no baseline exists to approve | **REJECTED — FURTHER WORK REQUIRED** (as a gate). The Red Team report itself remains accepted with conditions | Write `Objection_Responses.md` (all 3 Critical and 10 High); amend RT-OBJ-005 wording (P17-F-03); refresh RT §3 (P17-F-07) |
| **6 Innovation** | Each proposal has the ten fields and a prior-art search | **Met.** All 105 prioritised innovations (109 in-scope ideas) appear in a prior-art verdict (36 first round + 75 correction round, 0 overlap, 0 missing); ten-field tables present; 3 novelty survivors re-searched and upheld (§6.5) | **ACCEPTED WITH CONDITIONS** | 2 patents unread; N-051 folded into a staging row that does not exist (IR4-11); re-run on the full baseline (D-075) |
| **7 Feasibility** | Technical, legal, financial sign-offs (security DEFERRED); BD-06 §24 check; distribution and licence decisions | **Partly met.** Sign-offs present (provisional); distribution decided by D-077, licence by D-076 (lawyer pending); **BD-06 §24 check still not done** (third review in a row: P17-F-10, P8-F-21) | **ACCEPTED WITH CONDITIONS** — the BD-06 check is a condition precedent to any Phase 11 package | BD-06 check; refresh `Phase_7_Signoff.md` (still says no Risk_Register; P17-F-07); merge FS-R1…FS-R14 into `Risk_Register.md` |
| **8 Requirements** | Every feature has ID, priority, criteria and tests; essential-safety section in NFRs | **Met for P0/P1; P2–P4 deferred by D-083 (2).** Recounted: 2,609 prioritised, every prioritised row in exactly one FR and listed there, 381 active FRs; P0 FRs 87/87 and non-held P0 rows 444/445 named by an active case; every P1 FR with a scheduled row has an active case | **ACCEPTED WITH CONDITIONS** | IR4-03/IR4-04 re-check of P0 rows before the R1a freeze (the 17-row weak-evidence list ignores Tier 1 NOT FOUND/CONTRADICTED/stale results); IR4-05 (D-085 boundary in B-0608/B-0662, FR-185/FR-370); sponsor confirms the D-083 (2) deferral; NF-3 before R2 test entry. Phase 8 rests on a baseline that has not passed Phases 3–5: re-derive after baseline approval (RT-OBJ-001) |
| **9 Architecture** | Alternatives, trade-offs and risks for every major decision | **Met** (19 ADRs; D-077 carried into ADR-009/015; not re-reviewed in depth here) | **ACCEPTED WITH CONDITIONS** | OkHttp still unexercised (RT-OBJ-014); NF-4 edges; same re-derivation condition as Phase 8 |
| **10 Roadmap** | Dependency map complete; no unsupported timelines | **Met.** R2a 426 / R2b 223 / 0 FRs spanning, 80 / 40 FRs, held 206 / 463 (296 B2) all reproduce; durations still labelled unmeasured | **ACCEPTED WITH CONDITIONS** | TC-00567 (IR4-06); `SPIKES/DEVICE_SPIKE_REQUESTS.md` still asks the sponsor to install test builds, contrary to D-083 (3) (IR4-09); NF-4 hand review; same re-derivation condition |

## 2. Recount results

All counts by Python from the files named. "Claim" is the figure in MASTER_PROJECT_STATUS (sync block) and the cited file.

| Item | Claim | Recount | Result |
|---|---|---|---|
| `Feature_Prioritization.csv` rows / unique IDs | 2,863 | 2,863 / 2,863 | Match |
| Prioritised P0–P4 | 2,609 (P0 446, P1 1,446, P2 536, P3 98, P4 83) | 446 / 1,446 / 536 / 98 / 83 = 2,609 | Match |
| Releases | R1a 350, R1b 101, R2 649, R3 481, R4 162, R5 25, R5+ 63, Unscheduled 83, legal review 15, held 680 (669 for R2) | 350 / 101 / 649 / 481 / 162 / 25 / 63 / 83 / 15 / 680 (668 + 1 for R2) | Match |
| Release × priority table (FP.md §2.2) | e.g. R1a 343/3/0/4/0, R4 1 P0 (Android TV), held 1/676/3 | identical; the R4 P0 is C-0463, the held P0 is ODM-1347 | Match |
| FP.md §2.1 baseline/innovation split and §2.3 category table (26 categories) | as printed | every cell identical | Match |
| Development_Roadmap R2a / R2b | 426 (421 + 5 innov.) / 223 (222 + 1); 80 / 40 FRs; held 206 / 463, 296 B2 | 421 + 5 / 222 + 1; 75 + 5 / 39 + 1 FRs; 206 / 463 / 296; 0 FRs spanning | Match |
| PRD §7 | R1a 350, R1b 101, R2 649 = 643 P1 + N-111 + 5 P3 | same | Match |
| FR mapping, CSV → FR file | every prioritised row's `fr_id` exists and the FR lists it | 0 missing FRs, 0 unlisted rows | Match |
| FR mapping, FR file → CSV | every listed source row maps back with the same FR and is prioritised; `Rows:` and `Priority:` agree | 0 mismatches; 384 FR blocks, 381 active (FR-277, FR-297, FR-304 empty, priority "—") | Match |
| Test inventory | 1,117 (767 active, 49 HELD, 301 retired) | 1,117 / 767 / 49 / 301; IDs unique | Match. Canonical `Test_Case_Inventory.csv` is still header-only (RT-OBJ-021) |
| FR test references | none retired | 756 references, 663 distinct; 1 retired reference (TC-01060 in inactive FR-304) | 1 minor residue (IR4-11) |
| Coverage | P0 FRs 87/87; P1 157/201; non-held P0 rows 444/445; P1 747/769 | 87/87; 157/201 (the 44 others have held rows only); 444/445 (A-0056 not named); 748/770 | Match (P1 rows ±1 from the 1 N-111 row) |
| Discovery records | 661; tiers 21 / 137 / 503 | 661 unique; 21 / 137 / 503 | Match |
| Application registry | 484 | 484 in `APPLICATION_REGISTRY_wave1_new.csv` (= new candidates; 48/50 1X, 68/69 1Y, 27/27 1Z inside); live `APPLICATION_REGISTRY.csv` = 26 seed rows, unchanged since 09:16 | Match for the staging file; not promoted (IR4-07) |
| Technology registry | 46 | 46 in `TECHNOLOGY_REGISTRY_wave1_new.csv`; live file header-only; 24 discovery TEC- records (e.g. TEC-010 yt-dlp engine) are not in it | Match for staging; gap noted |
| Tier 1 | 20 products / 21 records | 21 records with tier 1 (TEC-010 is the yt-dlp engine row of ADJ-001) | Match |
| Master `/home/claude/out/baseline_master.csv` | 2,738 rows; SHA-256 `f0050153…` with 796 overrides; `210d5082…` without | Re-ran a copy of `merge.py` writing to `/tmp`: 2,738 rows, SHA-256 `f00501537d99…ecda965bc` (identical); without overrides `210d5082…` (identical); log: `override_applied` 796, `override_missing` 0 | Match — master reproducible |
| Overrides | 775 D-079 notes + 21 restricted | 775 `notes_append` + 21 `android_feasibility`; the 775 IDs are exactly the rows whose `found_in` is "1DM+ 20.0" alone; 680 held + 89 not-a-feature + 5 payment + 1 deferred = 775 | Match |
| Tier 1 evidence CSV | 2,540 records; 2,341 / 56 / 37 / 81 / 5 / 20 | same | Match; but 1,110 of the 2,341 are inadmissible (IR4-03) |
| Merge maps (current) | ADM 488/55/10; FDM 249/37/2; Turbo 187/42/12; torrents 256/16/2 dup; 1DM+ 578/778/13 | same; AND-005 and AND-002 dossiers cite these exact figures | Match (DR-F-02 closed) |

## 3. Status of earlier findings

Vocabulary: CLOSED (defect gone, no residue found by evidence), PARTLY CLOSED (fixed in part or a material residue remains), OPEN.

### 3.1 Phases 1–7 review (P17-F-01…F-14)

| # | Status | Evidence |
|---|---|---|
| P17-F-01 Phase 1 gate | PARTLY CLOSED | 1X/1Y/1Z, Verifier, coverage reports, sourced tier reasons (0 "NOT RE-ASSESSED", 0 star criterion, 661 distinct reasons) done; Tier 1 approved by Board (D-081), not the sponsor; 552/661 versions UNKNOWN; registries not promoted |
| P17-F-02 Tier 1 cross-references | PARTLY CLOSED | `verification_basis` column honest (985 merge map, 921 delta, 614 direct); 0 records CONFIRMED on a `likely`-only delta row; but 26 records still CONFIRMED after merge review 2 removed their only link (IR4-04) and 1,110 repackaged records CONFIRMED (IR4-03) |
| P17-F-03 Merge-review conflict | PARTLY CLOSED | Substance closed: merge review 2 on all 703 + ADM 489 matches; my sample 13 OK / 2 PARTIAL / 0 WRONG (§5.3). RT-OBJ-005 text still says "never reviewed" |
| P17-F-04 Phase 6 prior art | CLOSED | 109/109 in-scope searched; RT-OBJ-015 absorbed (§6.2); N-048 → R-0070 |
| P17-F-05 Circumvention pending counsel | CLOSED | 21 class (a) rows EXCLUDED, no FR, not scheduled (census); TL-8 reclassed; EJS "no challenge solver ships". Residue under C-9 / IR4-05 |
| P17-F-06 Dossiers unreviewed / class mismatch | CLOSED | IR-03 review recorded in all 8; D-079 classes applied (0 class C cells in APK dossiers) |
| P17-F-07 Stale statements; FS-R not in register | PARTLY CLOSED | Roadmap §7 cross-references FS-R ↔ RR (C-17); `Phase_7_Signoff.md` (18:00) still says "no Risk_Register"; RT §3 unchanged; `Risk_Register.md` has 0 FS-R rows |
| P17-F-08 Protocol matrix sources | OPEN | `Protocol_Transfer_Matrix_staging.csv`: 78/78 `source_ids` PENDING, 0 TEC- IDs, 60 class A; canonical file header-only |
| P17-F-09 Number errors | PARTLY CLOSED | Turbo and totals fixed; `Tier1_Verification_report.md` §2 class breakdown still pre-D-079 (A 459 / E 2 vs CSV A 378 / E 66) and says the ADM map is not reviewed |
| P17-F-10 BD-06 §24 check | OPEN | `Phase_7_Signoff.md` l.22 "Not done"; NFR header "has not taken place"; no BD-06 check record in any file |
| P17-F-11 Security-scope edge | PARTLY CLOSED | Ruled by D-083 (1) and D-085; N-111 narrow, N-052 DEFERRED; D-085 limit on RTF-0006 not applied (`Red_Team_Missing_Features.csv` still "APK signing-certificate check before install"; SESSION_HANDOFF lists it as left over) |
| P17-F-12 Brazil | OPEN | Release_Strategy l.80 and RS-Q8 still unresolved |
| P17-F-13 ADM IAP stated as fact | PARTLY CLOSED | Tier reason carries the conflict; `pricing` field of W1-0001 still states IAP as fact |
| P17-F-14 Three record errors | CLOSED | A-0458 JD → PARTIAL; B-0104 location corrected; ADM-0448 FDM → NOT FOUND |

**Count: 4 CLOSED, 7 PARTLY CLOSED, 3 OPEN.**

### 3.2 Phase 1–7 → Phase 8–10 conflicts (C-1…C-18)

| # | Status | Evidence |
|---|---|---|
| C-1 D-077 | PARTLY CLOSED | RS-D3 "Do not register"; S13 key custody only; SP-4 withdrawn; ADR-009/015, Maintenance updated; NFR-COMP-06 cleaned. **Residue:** active P0 release-blocker test TC-00567 still "developer verification registration per D-076", step 2 checks verification status (IR4-06) |
| C-2 ≥ 200 testers | CLOSED | Roadmap R1 exit 6 replaced; TQAP E8 |
| C-3 Evasion rows in scope | CLOSED | A-0266, A-0342, A-0252, B-0279, B-0287, A-0458 and debrid unlock rows EXCLUDED (census) |
| C-4 B-0357 vs B-0427; FR-149 | CLOSED | Boundary in rationale; B-0358 to legal review |
| C-5 1DM+ permission rows | CLOSED | ODM-1309…1314 annex; ODM-1338 struck; R2a re-verification gate |
| C-6 T0→P0 non-features | CLOSED | C-0407 P1; C-0510, C-0368, A-0018, A-0019 not features; C-0515 excluded. (T0 evidence residue is IR4-04) |
| C-7 Merge-derived status | PARTLY CLOSED | Maps re-reviewed; downstream Tier 1 results and master `adm_evidence` not refreshed (IR4-04) |
| C-8 Innovation labels | CLOSED | Signature list updated; N-048/050/051 folded |
| C-9 N-111 / RTF-0006 | PARTLY CLOSED | N-111 P1 R2 narrow; RTF-0006 limit not applied (IR4-05) |
| C-10 Retry persistence | CLOSED | FR-003 criterion ≥ 128 × 16 s |
| C-11 ADM "Smart" | CLOSED | FR-001 [A-0016] UNKNOWN, DT-001 |
| C-12 libcurl row | CLOSED | A-0221 P2 R3, reason "ADR-002 Option C" |
| C-13 specialUse / UIDT | CLOSED | ADR-005 option D and competitor practice |
| C-14 Firebase Test Lab | CLOSED | TQAP Q-T2 |
| C-15 32 connections | CLOSED | PEP §4.2 item 6 |
| C-16 P2–P4 tests | CLOSED (by ruling) | D-083 (2) defers P2–P4; sponsor confirmation is a Phase 8 condition |
| C-17 Risk cross-reference | PARTLY CLOSED | Roadmap §7 only; Risk_Register unchanged |
| C-18 Restricted Android rows | CLOSED | B-0276, A-0043, A-0220 "restricted: separately distributed pack or companion only"; Wi-Fi toggles excluded |

**Count: 14 CLOSED, 4 PARTLY CLOSED, 0 OPEN.**

### 3.3 Phase 2 dossier review (DR-F-01…DR-F-20)

| # | Status | Evidence |
|---|---|---|
| DR-F-01 Evidence classes | CLOSED | 0 class C cells and 0 "Officially documented" misuse in AND-006/AND-005/DSK-003; DSK-003 QML D Low; import relabelled (8 import F rows keep old wording — IR4-11) |
| DR-F-02 Merge counts | CLOSED | AND-005 187/42/12, 241 rows; AND-002 578/778/13 — equal to current maps |
| DR-F-03 Stale Tier 1 sections | CLOSED | DSK-001 228/23/7 = CSV; Tier 1 sections in all 8 |
| DR-F-04 Cracked source | CLOSED (ruled) | D-079 (5), D-082 (1); residue in the CSV result column is IR4-03 |
| DR-F-05 AND-002 lines 3, 13 | CLOSED | Both PARTIAL; 15 lines flagged provisional pending DT-002 |
| DR-F-06 JD circumvention | CLOSED | Captcha services, reconnect, debrid labelled restricted (DSK-002 l.79–80, 160, 165) |
| DR-F-07 IDM memory values | CLOSED | U1 "no values from recollection" |
| DR-F-08 DSK-003 | CLOSED | Documentation-only banner; D-082 (3) |
| DR-F-09 ADM version | CLOSED | C8 conflict, 14.0.44 UNCONFIRMED (discovery W1-0001 tier reason still states it as fact — Low, noted) |
| DR-F-10 Over-stated lines | CLOSED | DSK-001 13, DSK-002 14, AND-005 3 PARTIAL; DSK-008 4 NOT INVESTIGATED |
| DR-F-11 Per-row class | CLOSED | JD split; aria2 per-row from master |
| DR-F-12 DT-001 links | CLOSED | U8 "no request raised" |
| DR-F-13 Local source labels | PARTLY CLOSED | SRC IDs added beside S-labels; live SOURCE_REGISTRY still 7 rows |
| DR-F-14 SRC-00633 | CLOSED | "8 default, up to 32" now cited to I-NEWS/SRC-00599 |
| DR-F-15 Security drift | CLOSED | T-A6-01, T-A6-06 DEFERRED |
| DR-F-16 HLS key sentence | CLOSED | AND-002 l.330 |
| DR-F-17 S1 vs S2 | CLOSED | AND-005 item 5 records both |
| DR-F-18 Wording | CLOSED | — |
| DR-F-19 "80 rows" | CLOSED | DSK-008 now 159 rows recounted |
| DR-F-20 §15 re-check | PARTLY CLOSED | This review re-checks a sample (§7); every dossier header still says "corrections await a re-check" |

**Count: 18 CLOSED, 2 PARTLY CLOSED, 0 OPEN.**

### 3.4 Red Team objections (RT-OBJ-001…021)

| # | Sev. | Status | Evidence |
|---|---|---|---|
| 001 Baseline gate fails §21 | Critical | OPEN | Phases 3–4 have no deliverables (IR4-01) |
| 002 775 rows from repackaged 1DM+ | Critical | PARTLY CLOSED | Held, annexed, never scheduled (0 non-held prioritised 1DM+-only rows); but still "confirmed"/T1 (IR4-03) |
| 003 ~245 UI strings | High | PARTLY CLOSED | 99 UI copy + 22 annex + 5 claims reclassed (126); no census reconciling the ~245 estimate |
| 004 Duplicates in T0 | High | PARTLY CLOSED | 9 T0 pairs aliased; master still 54 duplicate names over 191 rows (condition 6) |
| 005 Merge maps unreviewed | High | PARTLY CLOSED | Review done; objection text not amended |
| 006 Status vs evidence | High | OPEN | 83 master rows "confirmed" whose own text says unverified/not verified; no A–F per master row |
| 007 T0 rows ADM lacks | High | PARTLY CLOSED | 6 removed from P0; 5 T0 rows rest on ADM links the reviewed map rejected; 3 P0 T0 rows (A-0012, A-0275, C-0112) are NOT FOUND for ADM and have no APK ID (IR4-04) |
| 008 Tier errors | Medium | OPEN | R-0078 T4, A-0152 T2, A-0017 T1, A-0123 "unverified" unchanged in the master |
| 009 D-077 not carried | Critical | PARTLY CLOSED | See C-1; TC-00567 residue |
| 010 Evasion scheduled | High | PARTLY CLOSED | Class (a) excluded; D-085 boundary missing (IR4-05) |
| 011 Tests cover bundles | High | PARTLY CLOSED | P0/P1 row-level done; P2–P4 deferred (D-083 (2)); nothing executed |
| 012 R1 too big | High | CLOSED | R1a 350 / R1b 101; velocity gate in R0 |
| 013 Android limits untested | High | PARTLY CLOSED | Made release gates; still untested (device spikes) |
| 014 Libraries unexercised | Medium | PARTLY CLOSED | Fallbacks in ADRs; OkHttp still not run |
| 015 "New" innovations exist | High | CLOSED | Absorbed in Prior_Art §6.2 |
| 016 Missing features | Medium | OPEN | RTF-0001…0006 not in any registry staging (RTF-0005 excluded only) |
| 017 Over-bundled rows | Medium | PARTLY CLOSED | B-0215/B-0223 split only in rationale; A-0434/A-0436 bundle excluded unlock parts |
| 018 Phase order / independence | Medium | PARTLY CLOSED | Teams rerun, reviews done; Phases 3–4 still skipped |
| 019 Brazil conflict | Low | OPEN | RS-Q8 open |
| 020 Monetisation in T0 | Low | CLOSED | 10 payment T0 rows recorded only |
| 021 Copies outside the tree | Low | OPEN | Master in `/home/claude/out`; canonical test inventory and protocol matrix header-only beside `_staging` files |

**Count: 3 CLOSED, 12 PARTLY CLOSED, 6 OPEN.** No `Objection_Responses.md` exists.

### 3.5 Phase 8–10 first review (P8-F-1…F-21), re-review (N-1…N-15), final check (NF-1…NF-6)

| Finding | Status | Evidence |
|---|---|---|
| P8-F-1, F-4…F-7, F-9…F-11, F-13…F-19 (15) | CLOSED | No regression: counts and FR↔CSV mapping recounted (§2); one retired reference on inactive FR-304 (IR4-11) |
| P8-F-2, P8-F-3 criteria/tests for every feature | CLOSED (by ruling) | D-083 (2); P0/P1 met (§2) |
| P8-F-8 security residue | CLOSED | Tamper-monitoring row removed (Release_Strategy l.41) |
| P8-F-12 spike scope | PARTLY CLOSED | Ruled by D-083 (3); `DEVICE_SPIKE_REQUESTS.md` (10:29) still asks for test builds |
| P8-F-20 S16 mirror record | OPEN | `SPIKES/X6_multi_mirror/mirror_runs.csv` unchanged since 10:32 |
| P8-F-21 BD-06 | OPEN | As P17-F-10 |
| N-1 test substance | PARTLY CLOSED | P0 closed; 4 P1 FRs still old facet cases (TC-00071, -00163, -00273, -00472) |
| N-2, N-3, N-4, N-8, N-9, N-10, N-12, N-14, N-15 | CLOSED | N-4 re-verified by my recount; N-9: only history lines keep the old marker |
| N-5 mechanical edges | PARTLY CLOSED | See NF-4 |
| N-6 P2–P4 shown as met | CLOSED (by ruling) | D-083 (2) |
| N-7 spike scope | PARTLY CLOSED | As P8-F-12 |
| N-11 correction evidence | OPEN | `EVIDENCE_STORE/Evidence_Manifest.csv` header-only (09:16) |
| N-13 CSV field splits | PARTLY CLOSED | B-0215/B-0223 still single rows |
| NF-1 test-status statements | PARTLY CLOSED | English text synced; Testing_QA_Plan Arabic summary still "1,084 / 794 / 299 placeholders" |
| NF-2 tamper row | CLOSED | Removed |
| NF-3 P1 facet cases | PARTLY CLOSED | Unchanged; accepted as an R2 test-entry condition |
| NF-4 dependency edges | OPEN | FR-275 no ADR-008, FR-322 no ADR-006, FR-333 no ADR-019 (Dependency_Map l.600, 647, 658) |
| NF-5 two P0 matches | CLOSED | TC-00137 now drags/moves; TC-00074 compares SHA-256 with a reference list |
| NF-6 certificate pinning | CLOSED | A-0265 rationale note |

**Counts: P8-F 18 CLOSED / 1 PARTLY / 2 OPEN; N 10 / 4 / 1; NF 3 / 2 / 1.**

### 3.6 Totals

| Set | CLOSED | PARTLY CLOSED | OPEN | Total |
|---|---|---|---|---|
| P17-F-01…14 | 4 | 7 | 3 | 14 |
| C-1…C-18 | 14 | 4 | 0 | 18 |
| DR-F-01…20 | 18 | 2 | 0 | 20 |
| RT-OBJ-001…021 | 3 | 12 | 6 | 21 |
| P8-F-1…21 | 18 | 1 | 2 | 21 |
| N-1…N-15 | 10 | 4 | 1 | 15 |
| NF-1…NF-6 | 3 | 2 | 1 | 6 |
| **All** | **70** | **32** | **13** | **115** |

## 4. New findings

Severity as in the earlier reviews: Critical = blocks the gate or invalidates downstream work; High = fix before the gate is re-submitted; Medium = fix in the next pass or accept explicitly; Low = record.

| # | Severity | Phase | Finding | Evidence | Required action |
|---|---|---|---|---|---|
| IR4-01 | **Critical** | 3, 4, 5, 11 | Phases 3 and 4 have produced nothing in the project, and no review has ever examined them. `All_Features.md`, `Minimum_Baseline.md`, `Feature_Matrix.csv`, `Feature_Traceability.csv`, `PROJECT_CONTROL/FEATURE_REGISTRY.csv` are the 09:16 templates (header-only CSVs); `Quality_Control_Record.md`, `Category_Scheme.md`, `Evidence_Coverage_Report.md`, `Unverified_Findings.md` and `05_RED_TEAM/Objection_Responses.md` do not exist anywhere on disk (`find /`). The master is at `/home/claude/out/` without per-row A–F classes. Phase 5's exit (written answers; baseline approved) therefore cannot be met, and §27's Phase 11 entry ("All above") is unmet | file listing and times; Deliverables_Map l.16, 39, 40, 98, 99, 105 | Run Phase 3 (import master + evidence into `04_…`, QC record, category scheme) and Phase 4 (draft baseline, coverage and unverified reports); write Objection_Responses; then re-check Phases 8–10 against the approved baseline |
| IR4-02 | **High** | 2 | Phase 2 exit requires every Tier 1 and Tier 2 dossier; 12 of the 20 Board-approved Tier 1 products have no dossier (Download Navi, DAP, Loader Droid, XDM, Motrix, Persepolis, uGet, EagleGet, yt-dlp, qBittorrent, Cat-Catch, Xunlei), nor do the 137 Tier 2 records. No status file says the Phase 2 gate is unmet in these terms | `02_INDIVIDUAL_AUDITS/` (8 dossiers); `Wave1_Discovery_Records.csv` tiers | Audit them, or put an explicit scoping question to the sponsor |
| IR4-03 | **High** | 1, 2, 3, 8 | Inadmissible evidence still counted as verified. D-079 (5) and D-082 (1): the repackaged 1DM+ copy "is not an admissible source" and "counts toward no verified or T0/T1 status". Yet 1,110 Tier 1 records labelled "D (static APK reading; repackaged source)" have `verification_result` CONFIRMED (the headline 2,341 CONFIRMED includes them; admissible CONFIRMED is 1,231), and in the master and Phase 8 CSV the 775 1DM+-only rows keep tier **T1** with status **confirmed** (764) — only a note was appended. Anyone reading the status columns sees them as verified | Tier1 CSV cross-tab; master and FP CSV (§2) | Set those results to a non-verified value (e.g. "NOT ADMISSIBLE — pointer only"), master status to "unverified — repackaged source", tier to a held marker; restate the totals |
| IR4-04 | **High** | 1, 3, 8 | Stale and unsupported evidence behind P0 rows. (a) 42 Tier 1 records carry "Merge review 2 removed the link … needs a re-check"; 26 of them still say CONFIRMED, 19 of those are P0 (16 R1a, 3 R1b: A-0136, A-0225, A-0392, ADM-0226, B-0088, B-0366, B-0579, B-0625, C-0018, C-0024, C-0047, C-0062, C-0132, C-0142, C-0206, C-0367, C-0369, C-0434, C-0459). (b) Census: 29 of 985 merge-map cross-references are no longer supported by the current maps. (c) Master `adm_evidence` was not refreshed: 5 T0 rows rest only on ADM IDs the reviewed map rejected (A-0225, A-0392, B-0625, C-0209 — all P0 — and C-0499); 46 T0 rows have no APK ID, of which 9 are ADM NOT FOUND and 2 NOT CHECKED. (d) 22 P0 rows have a Tier 1 NOT FOUND/CONTRADICTED result for some product while Phase 8 shows them `confirmed`, and three P0 T0 rows (A-0012, A-0275, C-0112) are NOT FOUND for ADM with no APK ID; the D-084 (4) R1a weak-evidence list (17 rows) ignores all of this because it uses only the CSV `evidence_status` | `t1.py` census; Tier1 `correction_2026_11_18`; master; FP CSV | Re-check the 42 records; refresh master `adm_evidence`/tier from the reviewed ADM map; extend the R1a freeze list (F-c) to every P0 row with a stale, NOT FOUND or CONTRADICTED Tier 1 result |
| IR4-05 | Medium | 5, 7, 8 | D-085 is applied nowhere (the only hits for "D-085" outside the Decision_Log are IDs such as AND-085). B-0608 (P4) and B-0662 (P2, **R4 scheduled**, FR-370) keep "reconnect" actions/triggers with only a captcha boundary; FR-185/FR-370 statements list "reconnect" without the own-network limit; RTF-0006 is still "APK signing-certificate check before install" (third-party APKs), not D-085's "update of this product signed with the same key" | FP CSV l.1712, 1734 rationale; FR l.3062–3077; Red_Team_Missing_Features.csv row 7 | Apply D-085 to the two rows, both FRs and RTF-0006 |
| IR4-06 | Medium | 8, 10 | D-077 residue: TC-00567 (P0, PLANNED, "release blocker if it fails") is titled "developer verification registration per D-076" and step 2 checks the package's developer-verification status. NFR-COMP-06 was cleaned but its test was not | Test inventory row TC-00567; NFR correction log l.181 | Rewrite to D-077 (key custody, refused-update fallback) |
| IR4-07 | Medium | 1, all | Live control records not updated: `APPLICATION_REGISTRY.csv` (26 seed rows), `TECHNOLOGY_REGISTRY.csv`, `FEATURE_REGISTRY.csv`, `SOURCE_REGISTRY.csv` (7 rows), `REQUIREMENT_TRACEABILITY_MATRIX.csv` and `EVIDENCE_STORE/Evidence_Manifest.csv` are all unchanged since 09:16. §16 requires the matrix to be updated at every gate; D-051 requires the evidence manifest; "registries verified" is true only of the `*_new` staging files | file times; row counts (§2) | Promote staging registries; update the matrix by script; populate the evidence manifest |
| IR4-08 | Medium | 1 | The Verifier's "265 re-checked" includes 85 rows not re-read against any source (65 TBD imports tiered from the import row; 16 "NOT RE-READ (tier held)"; others "record fields only"). 180 were re-read; §23's one-in-five for non-Tier-1 rows is still met (≈159 of 640, 25%). Some Verifier facts were not carried into the record (ADJ-005: Verifier cites GitHub stars, record keeps import-only source and UNKNOWN maintenance) | `Phase1_Verifier_Recheck.csv` `verdict`/`source_checked` | Restate the figure; carry Verifier facts into the records |
| IR4-09 | Medium | 2, 7, 10, 11 | Stale statements filed as current: `DEVICE_SPIKE_REQUESTS.md` asks the sponsor to install test builds (contra D-083 (3)); `Phase_7_Signoff.md` says no Risk_Register exists; Tier1 report class breakdown pre-D-079; Testing_QA_Plan Arabic summary (1,084/794/299); Non_Functional_Requirements l.170 and Dependency_Map l.600 (FR-275) say the owning-domain reports (UA-4 etc.) are missing although `Authentication_Encryption_Report.md` exists; `Final_Board_Approval_Report.md` is the 11:57 draft that says Phases 1–7 are missing | files and lines cited in §3 | Refresh before any package goes to the sponsor |
| IR4-10 | Medium | 3, 4 | Master quality issues behind RT-OBJ-004/006/008: 83 "confirmed" rows whose own text says unverified; 54 duplicate names over 191 rows; master status vocabulary is still confirmed/likely/unverified, not A–F | master (script) | Part of Phase 3 QC |
| IR4-11 | Low | 6, 8, import | FR-304 (inactive) cites retired TC-01060; 8 import records still say static-APK class "is for the sponsor/Board to define"; N-051 folded into a staging row that does not exist; A-0434 / A-0436 bundle excluded unlock parts inside class (c) rows; four GitHub star counts in discovery records are 2–4 % above the repository page (TorrServer 3,239 vs 3.1k, Pinchflat 5,473 vs 5.3k, jed2k 177 vs 170, Cat-Catch 23,015 vs 22.5k) | as stated | Clean up in the next pass |
| IR4-12 | Info | all | §15: this review re-checked the corrections listed in §7 by sample and census. Corrections made after this review must again be re-checked by a reviewer other than their author | — | Schedule it |

No Critical or High finding concerns circumvention or Google registration.

## 5. Sample results (40 sampled records plus censuses)

### 5.1 Tier 1 evidence records — 12 random records with a correction (seed 20261122)

| # | Record | Label after D-079 | Result field | Verdict |
|---|---|---|---|---|
| T1 | ADM-0152 ADM | D static, Medium | CONFIRMED | Correct |
| T2 | B-0468 FDM desktop | E High (features page) | CONFIRMED | Correct (D-079 (4)) |
| T3 | ODM-0909 1DM | D repackaged, Low | CONFIRMED | Label correct; result contradicts D-082 (1) (IR4-03) |
| T4 | C-0122 ADM | D static, Medium | CONFIRMED | Correct |
| T5 | ODM-0648 1DM | D repackaged, Low | CONFIRMED | As T3 |
| T6 | ODM-0825 1DM | D repackaged, Low | CONFIRMED | As T3 |
| T7 | C-0097 FDM Android | D static, Medium | CONFIRMED | Over-stated: FDM-0082 shows the URL page only, not Start vs Add → PARTIAL |
| T8 | A-0070 FDM Android | D static, Medium | PARTIAL | Correct result; its merge link was removed in review 2 (stale basis) |
| T9 | A-0225 ADM | D static, Medium | CONFIRMED | Stale: link ADM-0105 removed as WRONG in review 2, not re-checked (IR4-04) |
| T10 | C-0125 ADM | D static, Medium | CONFIRMED | Correct (ADM-0035…0038 up/down/top/bottom) |
| T11 | ODM-0654 1DM | D repackaged, Low | CONFIRMED | As T3 |
| T12 | ODM-1336 1DM | D repackaged, Low | CONFIRMED | As T3 (component row, an APK annex item in Phase 8) |

Labels 12/12 correct. Results: 5 correct, 5 inadmissible-but-CONFIRMED, 2 over-stated or stale. Census on all 2,540 records: no "D (static APK reading)" record above Medium; all 1,133 repackaged records Low; 0 records CONFIRMED on a `likely`-only delta row; 29 of 985 merge-map cross-references unsupported by the current maps.

### 5.2 Phase 1 Verifier re-check — 10 random rows (seed 2026111804) plus targeted fetches

| # | Row | Verifier verdict | My check | Result |
|---|---|---|---|---|
| V1 | ADJ-110 MultCloud | NOT RE-READ (tier held) | File only | No re-check was performed |
| V2 | ADJ-077 TorrServer | CONFIRMED (3,239 stars, push 2026-11-16) | Fetched github.com/YouROK/TorrServer: 3.1k stars, torrent→HTTP server with DLNA; dates not shown | Substance confirmed; star figure not reproduced |
| V3 | AND-024 Snaptube | TIER ASSIGNED from import row + tribuneindia | Not fetched | Import-based |
| V4 | ADJ-066 Pinchflat | CONFIRMED (5,473 stars, push 2025-12-16) | Fetched: 5.3k stars, yt-dlp-based YouTube manager | Substance confirmed; figure not reproduced |
| V5 | DSK-138 ClipGrab | CONFIRMED (AlternativeTo) | Not fetched | — |
| V6 | ADJ-106 Webtor.io | NOT RE-READ | File only | No re-check performed |
| V7 | AND-049 BitComet | CONFIRMED; version 2.23 | Fetched bitcomet.com/en: 2.23 for Windows, macOS, Linux, Android; BitTorrent/HTTP/FTP | **Confirmed** |
| V8 | TEC-070 UDT | TIER ASSIGNED from import row | File only | Import-based |
| V9 | ADJ-005 N_m3u8DL-RE | TIER ASSIGNED; cites GitHub API | Record keeps import-only source, maintenance UNKNOWN | Verifier fact not carried into record (IR4-08) |
| V10 | AND-087 Mule on Android | DOWNGRADED 2→3 (177 stars, push 2024-04-06) | Fetched github.com/a-pavlov/jed2k: 170 stars, eD2K library + Android client | Substance confirmed |
| V11 (targeted, Tier 1) | AND-050 Xunlei | UPGRADED 2→1 | Fetched sj.qq.com: 迅雷 V25.2.10 (25.2.10.195), 2026.8.28, 2.6亿 downloads, 4.7 | **Confirmed exactly** |
| V12 (targeted, Tier 1) | DSK-221 Cat-Catch | UPGRADED 2→1 (23,015 stars) | Fetched: 22.5k stars, resource-sniffing extension | Substance confirmed |
| V13 (targeted, Tier 1) | DSK-029 qBittorrent | 5.3.0, 2026-10-19 | Fetched qbittorrent.org/news: "Mon Oct 19th 2026 – qBittorrent v5.3.0 release" | **Confirmed** |
| V14 (targeted, corrected row) | DSK-006 Persepolis | CORRECTED maintenance; 7,500 stars | Fetched: 7.5k stars | **Confirmed** |

Of 8 sources re-fetched: 4 confirmed exactly, 4 confirmed in substance with GitHub star counts 2–4 % higher than the page. No tier decision changes. 4 of the 10 random rows were never re-read by the Verifier.

### 5.3 Merge maps — 15 random MATCH pairs judged by meaning against the master (seed 20261118, 3 per map)

| Map | Pair | Verdict |
|---|---|---|
| ADM | ADM-0524 QS tiles → C-0171, C-0200, B-0167 | OK |
| ADM | ADM-0365 Clear cache → B-0211 Clear cookies, history and cache | OK (component of umbrella) |
| ADM | ADM-0486 "Data" section title → C-0316 settings sections map | OK |
| 1DM+ | ODM-0458 Start all → A-0512 | OK |
| 1DM+ | ODM-0894 Validate file after download → A-0093 checksum option | OK |
| 1DM+ | ODM-0126 TS→MP4/AAC → B-0366 | OK |
| FDM | FDM-0015 per-row start/pause button → C-0062 tap to start/stop, tap finished to open | PARTIAL (no "open finished") |
| FDM | FDM-0219 Launch at startup → C-0322 Autostart after boot | OK |
| FDM | FDM-0006 Sort dialog → C-0026 sort keys | OK |
| Turbo | TDM-0076 Block popups → B-0221 | OK |
| Turbo | TDM-0126 dataSync FGS → A-0040, X-0009 | OK |
| Turbo | TDM-0109 data: URI → A-0206, B-0196 | OK |
| Torrents | TTL-0135 Interstitial ad → C-0478 | OK |
| Torrents | TTL-0097 Pause/resume torrent → C-0081 ADM item context menu | PARTIAL (over-broad target) |
| Torrents | FLD-0094 Shutdown → C-0330 Terminate app | OK |

**13 OK, 2 PARTIAL, 0 WRONG** (13 %; consistent with the ≈14 % residual measured before merge review 2's corrections and with review 2's findings).

### 5.4 Circumvention — census and grep

- All 21 class (a) rows in `Feature_Prioritization.csv`: priority EXCLUDED, scope EXCLUDED, no `fr_id`, release "Not scheduled" (0 exceptions); same 21 rows "restricted or infeasible" in the master. No other row carries an EXCLUDED-circumvention priority.
- All 16 class (c) rows: "Not scheduled — legal review" (ODM-0974 held and legal review). Two active tests (TC-00260, TC-00642) mention class (c) rows inside larger FR tests; nothing schedules them.
- Grep of every `.md`/`.csv` (outside history records) for X-Forwarded-For, TLS fingerprint/JA3/impersonate, PO token, peer-ID spoofing, unrestrict/link unlock, captcha, Cloudflare, IP reconnect, ByeDPI/DPI, challenge solver/EJS, watermark, geo bypass: every hit is an exclusion, a refusal rule, a user-solves boundary, a competitor fact, or history. EJS "retired: no challenge solver ships" (Media spec l.167, Roadmap l.233).
- **Answer: nothing classed as circumvention is scheduled.** Gaps: D-085's own-network limit is missing on B-0608 / B-0662 (B-0662 is P2 R4 with a "reconnect" script trigger) and on RTF-0006 (IR4-05); A-0434 / A-0436 still bundle excluded unlock parts inside unscheduled class (c) rows (IR4-11).

### 5.5 D-077 — does anything still require Google registration?

Grep over all project files (excluding pre-Phase-1 import records and history logs) for registration, developer verification, Play Console, US$25: RS-D3 "Do not register"; S13 reduced to key custody; SP-4 withdrawn; ADR-015 "No developer registration"; Roadmap F-d and exit 6 reachable without registration; Maintenance "No registration". **One requirement remains:** TC-00567 (P0, PLANNED, release blocker) "developer verification registration per D-076", step 2 "Check developer-verification status of the package" (IR4-06). The pre-Phase-1 build plan and team7 report still say "register now"; they are import records under D-074, not live requirements.

### 5.6 Innovation novelty — 3 survivor labels re-searched

| Idea | Project label | Search | Result |
|---|---|---|---|
| N-001 Link-expiry clock | "no prior art found in these searches" | Expiring signed-URL warning in a download manager | Only storage-vendor docs and a developer article on detecting presigned-URL expiry; no download manager — **upheld** |
| N-087 Decision trace ("why?") | same | "Why is this download waiting" explanation feature | Forum questions about queued states only — **upheld** |
| N-021 Visit mode | same | Download only what finishes before a Wi-Fi/voucher session ends | Hotspot voucher admin docs, a Play "queue for Wi-Fi" report — **upheld** |

The project never calls an idea unprecedented; the three labels are as strong as the evidence allows.

## 6. §15 re-check: which corrections I re-checked

I am a reviewer other than the authors of every correction below.

| Correction | How re-checked | Result |
|---|---|---|
| D-079 relabel (Tier1 CSV, import, 8 dossiers) | Census of class × confidence × result on 2,540 records; 12-record sample; class cells in dossiers; import class profile | Labels correct; result column not aligned with D-082 (IR4-03) |
| Merge review 2 (all five maps) | 15-pair sample; census of Tier 1 links against current maps; master reproduction | Maps sound; downstream not refreshed (IR4-04) |
| Phase 1 Verifier and Tier 1 list | 10-row random sample + 4 targeted rows, 8 fetches; tier/registry recounts | Facts hold; "265" overstated (IR4-08) |
| Phase 2 correction round (8 dossiers) | Each of DR-F-01…F-20 checked in the dossier text | 18 closed, 2 partly |
| Circumvention exclusions, D-082 (2), D-084 (1) | Census of 21 + 16 rows; master overrides; grep | Closed except D-085 (IR4-05) |
| D-083 (1)/(2)/(3), D-084 (2)–(4) | N-111, N-052, N-013 rows; R1a 17-row list; spike requests file | Applied, except D-083 (3) in the spike-request file (IR4-09) |
| Phase 8 round 3 and sync pass counts | Full recount (§2) | All match |
| Master `merge.py` determinism and 796 overrides | Re-ran a copy into `/tmp` with and without overrides | Byte-identical SHA-256 |
| Phase 6 prior-art completion | Coverage census (105/105); 3 novelty searches | Closed |
| D-077 carry-through (C-1) | Grep across all files | One residue (IR4-06) |
| Phase 10 R2a/R2b split | Recount by category and FR | Match |

**Not re-checked:** Phase 9 ADR content beyond D-077 lines and the counts; UI_UX_Specification; Performance_Standards; Android/media/browser/engine specifications beyond greps; Legal reports' substance; Batch 1Y/1Z records beyond the sample; the import package manifest hashes; Executive_Research_Report.

## 7. Recommendation on the Phase 11 package

**The Board should not issue a Phase 11 approval package to the sponsor now.** Under §27, Phase 11 needs every earlier gate; today the exits of Phases 2, 3, 4 and 5 are not met (IR4-01, IR4-02), Phase 7 lacks the BD-06 check, and two High data-integrity findings (IR4-03, IR4-04) touch P0 rows of the first release. The existing `Final_Board_Approval_Report.md` is the 11:57 draft and describes a different project state.

What the Board can properly send now is a **status-and-decision package** with the recommendation **REJECTED — FURTHER RESEARCH REQUIRED**, stating that Phases 6–10 are acceptable with conditions and asking the sponsor three explicit questions: (1) confirm the Tier 1 list (D-081); (2) confirm the D-083 (2) deferral of P2–P4 criteria and tests; (3) either fund the missing Phase 2 dossiers or narrow the Wave 1 Phase 2 gate.

Minimum work before a Phase 11 approval package can be issued:
1. Phase 3: master and per-row evidence imported into `04_MASTER_FEATURE_DATABASE/`, QC record, category scheme (IR4-01, IR4-10).
2. Phase 4: draft baseline, evidence coverage report, unverified findings.
3. Phase 5: `Objection_Responses.md` for every Critical and High objection.
4. IR4-03 and IR4-04 fixed, and the R1a freeze list extended accordingly.
5. BD-06 §24 check; D-085 applied (IR4-05); TC-00567 rewritten (IR4-06); live registries and traceability matrix updated (IR4-07); stale statements refreshed (IR4-09).
6. A fresh reviewer re-checks those corrections (§15).

## 8. Agent evaluation

Not given here (Research_Standards §26: the evaluator is the owner named in `Agent_Assignments.md`).

## Review record

| Reviewer | Date | Outcome | Findings |
|---|---|---|---|
| IR-04 (fresh independent agent) | 2026-11-18 | Phase 1, 6, 7, 8, 9, 10 ACCEPTED WITH CONDITIONS; Phases 2, 3, 4, 5 REJECTED — FURTHER WORK REQUIRED (gates); Phase 11 approval package not recommended now | IR4-01…IR4-12; earlier findings 70 CLOSED / 32 PARTLY CLOSED / 13 OPEN |
