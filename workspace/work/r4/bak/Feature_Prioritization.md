# Feature Prioritization and Dependencies — Download Module (fast track)

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (fast track D-075, download module only) |
| Owner role | PR (Deliverables_Map.md, "Feature prioritization and dependencies") with Teams H and M (UI/UX), Team K (performance), CQO (quality) |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-084 (2026-11-18) applied (§16): IP-reconnect rows A-0451, A-0452, A-0454, B-0728, B-0730 EXCLUDED as access-control circumvention (class (a)); N-052 DEFERRED (§25, D-083 (1)); N-013 moved R5 → R2 (R2a); R1a weak-evidence count corrected to the CSV (17). Correction round 3 (PR, 2026-11-18): re-synced with the 2,738-row master of 18:34; D-077, D-078 and D-079 applied; Red Team objections and review conflicts C-1…C-18 that concern Phase 8 applied or answered; R1 split into R1a and R1b; Phase 6 changes GIP C-1…C-17 applied (C-11…C-17 Board-approved under D-076; C-1, C-3, C-6, C-7, C-8, C-9 adopted by PR); see §12 and §13. NOT INDEPENDENTLY VERIFIED. Earlier: circumvention correction 2026-11-18 (Team P with the Chief Architect: 16 rows EXCLUDED as access-control or DRM circumvention, 21 rows "legal review required before scheduling"; see §11 and `07_FEASIBILITY/Circumvention_Exclusions.md`). Aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: §5.1 spike states cite SPIKES/SUMMARY.md; decisions OD-1, OD-3, OD-4, OD-6 applied; §10). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15) |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, pending sponsor review) |
| Companion file | `Feature_Prioritization.csv` — one row per current baseline row (2,738), one marker row per ID retired at the 18:34 rebuild (5), and one per innovation (120) = 2,863 rows. Same 16-column header as before; IDs unique (Python `csv`, correction round 3) |
| Baseline frozen for this version | `/home/claude/out/baseline_master.csv`, rebuilt 18:34 after merge review 2 (all four APK maps re-checked); 2,738 rows; SHA-256 `210d50823615089164b5bf349fe05343ceb573ddcd95ddddf6f897c61aa31be3`. Previous version: 2,727 rows of 10:39 (SHA-256 `89b6f423…5991ab`). A later rebuild requires a new re-sync |
| Inputs used | Correction round 3: the 18:34 master above; `research/merge_review2_summary.md`, `adm_merge_review2_summary.md` and the `*_merge_review2.csv` files; `00_GOVERNANCE/Decision_Log.md` D-077, D-078, D-079; `05_RED_TEAM/Red_Team_Report.md` (RT-OBJ-001…021); `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (C-1…C-18), `Phase_8_10_Final_Check.md` (NF-1…NF-6); `07_FEASIBILITY/Circumvention_Exclusions.md` (kept), `Android_Feasibility_Report.md` §9, `Distribution_Options.md`, `Cost_Infrastructure_Assessment.md`; `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` §5 (P-1, P-3, P-4); `06_INNOVATION/Global_Innovation_Proposal.md` §5, §7, §9 and `Prior_Art_Searches.md` §4, §6.4. Earlier rounds: `/home/claude/out/baseline_master.csv` (2,727 rows, see above); merge-review records `/home/claude/research/turbodm_merge_review.csv`, `fdm_merge_review.csv` and the baseline `notes` column (for retired IDs); `/home/claude/project/SPIKES/SUMMARY.md` and RESULT.md files; `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md`; `/home/claude/merge_pkg/BEYOND_ADM_IMPORT_PRE_PHASE1/PROJECT_CONTROL/FEATURE_REGISTRY_import.csv` and `_extra.csv` (F- IDs, scope flags, §24 tags); `/home/claude/research/innovations.csv` and `innovations_summary.md`; `requirements_trace.csv` / `requirements_report.md`; `team8_user_needs.md`; `/home/claude/out/build_plan.md` (§1, §5 roadmap, §6 spikes, §7 quality); Research_Standards §17, §24, §25, §27; Decision_Log D-075, D-076 |
| Not available when written | Correction round 3: Phases 5, 6 and 7 outputs now exist and are used (row above). Still missing: an approved baseline (RT-OBJ-001: the baseline gate has not passed), Tier 1 dossiers, the genuine-1DM confirmation DT-002, the ADM device inventory DT-001, the Board ruling on finding F-11, and the full-baseline re-run (D-075) |
| Limits | Phase 8 normally starts after Phase 7 (§27). Here it runs on pre-Phase-1 research (D-074) without Red Team, innovation or feasibility sign-off. Implementation classes are PR's provisional reading (keyword rules plus hand decisions), not the Feasibility team's confirmation (§17). No row was re-verified against its source; the evidence status column is copied from the baseline |

## ملخص عربي

تحديث المزامنة (مساء 18-11-2026): الأرقام الحالية بعد جولة التصحيح الثالثة: خط الأساس 2,738 صفاً، والصفوف المرتَّبة 2,609 (منها 680 معلّقة حتى اختبار DT-002 على تطبيق 1DM الأصلي)، وR1a ‏350، وR1b ‏101، وR2 ‏649، وR3 ‏481، وR4 ‏162، وR5 ‏25، وR5+ ‏63. بعد قرار المجلس D-084: استُبعدت خمسة صفوف لإعادة الاتصال بتغيير عنوان IP لتصفير حدود المستضيف (تجاوز لضابط وصول)، وأُجّل N-052 (تقرير الحكم على الحزم قبل التثبيت، §25)، ونُقل N-013 (بطاقة الالتزام) إلى R2a، وصار عدد صفوف R1a ضعيفة الدليل 17 كما في ملف CSV. الأرقام 2,727 و2,742 و2,615 أدناه تاريخية.

رتّبنا كل صفوف خط الأساس الحالي (2,727 ميزة بعد مراجعة الدمج في 10:39) وكل الابتكارات (120 فكرة) حسب الأولوية P0 إلى P4، وحدّدنا لكل صف: صنف التنفيذ، ومرحلة الإصدار من خارطة خطة البناء (R1 إلى R5)، والاعتمادات، والسبب. القاعدة: كل ميزة موجودة في ADM (الطبقة T0) أولويتها P0، إلا ما يمنعه Android أو ما هو ضد مبادئ المنتج (الإعلانات والتتبع). صفوف الدفع خارج النطاق الحالي، وصفوف الأمن المتخصص مؤجلة، والصفوف المحجوبة (مثل كسر DRM) لا تُرتَّب أبداً. النتيجة بعد جولة التصحيح الأولى: 492 ميزة P0 (491 في الإصدار الأول و Android TV في R4)، و1,525 ميزة P1، و543 ميزة P2، و106 ابتكارات P3، و90 فكرة P4، و91 صفاً غير مرتَّب بسبب مكتوب. رفعنا 29 ميزة من خارج ADM إلى P0، منها سبع جديدة تخص الاستئناف بعد موت العملية وانقطاع الكهرباء لأن نطاق R1 يشترطها. حذفنا ثمانية معرّفات لم تعد موجودة وربطنا كل واحد بالصف الذي دُمج فيه، وأضفنا 24 صفاً جديداً، وحدّثنا ستة صفوف تغيّرت طبقتها. جدول سجل التصحيح في آخر الوثيقة. أهم ملاحظة باقية: الإصدار الثاني (R2) ضخم (1,399 صفاً)، وأكثر من ربعه إعدادات متصفح منقولة من 1DM+؛ نوصي بتقسيمه في خارطة المرحلة 10.

تصحيح 18-11-2026 (الفريق P مع كبير المعماريين): استُبعدت 14 ميزة مرتَّبة لأنها تتجاوز ضوابط الوصول (ترويسة X-Forwarded-For مزيفة، تقليد بصمة TLS، انتحال هوية عميل التورنت، حل تحديات YouTube ورموز PO، حل الكابتشا آلياً أو بخدمات مدفوعة، فتح روابط المستضيفات عبر debrid، فك حاويات الروابط، نسخ بلا علامة مائية)، ومعها صفّا DRM ‏B-0428 وB-0429؛ فصار عدد الصفوف المرتَّبة 2,742. و21 صفاً تبقى في متطلباتها لكنها لا تُجدوَل قبل رأي مكتوب من المحامي. السجل الكامل في 07_FEASIBILITY/Circumvention_Exclusions.md.

تصحيح الجولة الثالثة (18-11-2026): أعدنا المزامنة مع خط الأساس الجديد (2,738 صفاً): أضفنا 16 صفاً وعلّمنا 5 معرّفات متقاعدة دون حذفها. نصوص الرسائل والأخطاء (99 صفاً) وأسماء الأذونات والمكونات (22 صفاً) لم تعد ميزات، ودمجنا 9 أزواج مكررة، وأخرجنا من P0 ستة صفوف ليست ميزات في ADM فعلاً (منها رابط «قيّم التطبيق» لأنه لا توجد صفحة في Google Play بعد قرار D-077). الصفوف التي مصدرها الوحيد نسخة 1DM+ المعاد تغليفها (680 صفاً) معلّقة حتى التأكد منها على التطبيق الأصلي (D-079). قسمنا الإصدار الأول إلى R1a ‏(350 صفاً: المحرك والاستئناف والالتقاط والطابور والإشعارات والتخزين) و R1b ‏(101 صف: التورنت والمتصفح والوسائط والنوافذ العائمة). وطبّقنا نتائج بحث الأسبقية في المرحلة 6، وصارت قرارات الليل نهائية (D-078). المدخلات المنتظرة في §13.

## 1. Rules applied

| # | Rule | Source |
|---|---|---|
| 1 | Priority values P0–P4 with the meanings of §17: P0 essential competitive baseline, P1 important advanced, P2 professional / power-user, P3 innovative differentiator, P4 experimental / future | Research_Standards §17 |
| 2 | Every T0 row (present in ADM) is P0 unless it is infeasible, blocked, a payment row or an anti-feature. Each exception is listed in §4 with its reason | Task brief; build plan §5.3 (MVP = ADM parity) |
| 3 | Payment and monetisation rows: OUT OF CURRENT SCOPE; kept on record, not prioritised | Directive Part 6; §25 |
| 4 | Dedicated-security rows (antivirus, reputation, sandboxing, secure deletion, quarantine): DEFERRED; kept on record. The six essential safety considerations stay in scope | §24, §25 |
| 5 | Rows with android_feasibility = blocked (DRM circumvention, GPL engines that cannot be linked, Wi-Fi toggling, desktop-only OS hooks): NOT PRIORITISED (BLOCKED), class "Restricted or infeasible" | §23 last paragraph; task brief |
| 6 | Non-tier default: T1 → P1; T2 and T3 → P2; T4 (sponsor-requirement gaps outside download managers) → P2; innovations → P3 | §17; task brief |
| 7 | Low Android feasibility lowers one level: T1 low → P2; T2/T3/T4 low → P4; innovation low → P4 | PR judgement: a low-feasibility row cannot carry a release commitment before Phase 7 |
| 8 | Promotions to P0 only where the build plan's R1 list, the R1 scope stated in the PRD, a §24 safety item, or the Arabic-first / accessibility principle requires it (29 rows, §3) | build plan §1.3, §5.3, §7.4; §24; PRD §4 principle 1 and §7 R1 |
| 9 | Release phase: P0 → R1; P1 → R2; P2 → R3; P3 → R5 (or earlier where build plan §5.7 pulls an innovation forward); P4 → Unscheduled. Category rules move rows to R3 or R4 where build plan §5.4–§5.6 places them later (cloud, debrid, extractor pack, plugins, SFTP/SMB/WebDAV, Usenet/ed2k/IPFS, site grabber, archives, large screens, TV) | build plan §5.1–§5.7 |
| 10 | Every prioritised row is linked to one functional requirement (`fr_id`, FR-001 … FR-381) in `Functional_Requirements.md`; an FR covers one release only (correction round 1) | Phase 8 exit (§27) |
| 11 | A row whose ID was retired by a baseline merge is removed and its priority carried by the surviving row; the mapping is kept in §8 | Correction round 1 (finding F-1) |

**Release legend.** R1 = build plan Phase 1 (MVP, ADM parity core). R2 = build plan Phase 2 (Android-market parity). R3 = build plan Phase 3 (desktop parity). R4 = build plan Phase 4 (universal sources and plugins). R5 = build plan Phase 5 (signature innovations). R5+ = after R5, to be placed by the Phase 10 roadmap. "R" is used so these build phases are not confused with the research phases 0–11.

## 2. Results

### 2.1 Totals

Correction round 3 (2026-11-18). "Before" is the circumvention-corrected version of 2,847 rows.

| Priority / status | Baseline rows | Innovations | Total | Before |
|---|---|---|---|---|
| P0 essential baseline | 446 | 0 | 446 | 492 |
| P1 important advanced | 1,442 | 4 | 1,446 | 1,523 |
| P2 professional / power-user | 536 | 0 | 536 | 534 |
| P3 innovative differentiator | 0 | 98 | 98 | 106 |
| P4 experimental / future | 80 | 3 | 83 | 87 |
| **Prioritised (P0–P4)** | **2,504** | **105** | **2,609** | **2,742** |
| of which held pending DT-002 (D-079; §12.3) | 680 | 0 | 680 | — |
| NOT A FEATURE — UI copy and messages (RT-OBJ-003; §12.4) | 99 | 0 | 99 | — |
| NOT A FEATURE — APK evidence annex: permissions and components (RT-OBJ-002; §12.4) | 22 | 0 | 22 | — |
| NOT A FEATURE — claim or fact without behaviour (RT-OBJ-007; §12.6) | 5 | 0 | 5 | — |
| DUPLICATE — alias of a surviving row (RT-OBJ-004; §12.5) | 9 | 0 | 9 | — |
| FOLDED into a baseline row (GIP C-11) | 0 | 3 | 3 | — |
| RETIRED ID (18:34 rebuild; marker row) | 5 | 0 | 5 | — |
| OUT OF CURRENT SCOPE (payment) | 38 | 7 | 45 | 45 |
| DEFERRED (dedicated security) | 13 | 5 | 18 | 17 |
| NOT PRIORITISED (BLOCKED) | 15 | 0 | 15 | 18 |
| EXCLUDED (non-goal, infeasible, channel; §4.1, §12.6) | 12 | 0 | 12 | 9 |
| EXCLUDED (access-control or DRM circumvention; §4.8) | 21 | 0 | 21 | 16 |
| **Total rows** | **2,743** | **120** | **2,863** | **2,847** |

T0 (RT-OBJ-020): the master has 479 T0 rows (plus the retired ADM-0299). **In-scope T0: 420** (418 P0, C-0407 now P1, A-0395 now P2). **Recorded only: 59** — 30 UI-copy rows, 10 payment rows, 8 duplicate aliases (their survivors are P0), 6 excluded (Wi-Fi toggles, anti-features, C-0515), 5 claims or facts. P0 = 418 T0 rows + 28 promotions (§3; C-0232 is now an alias of C-0231). Of the 446 P0 rows, 1 is held (ODM-1347) and 1 is R4 (Android TV); 17 R1a rows (all P0: 15 "likely", 2 "unverified") still have weak evidence and are re-checked before the R1a freeze: A-0064, A-0075, A-0223, A-0246, A-0512, A-0514, A-0543, ADM-0551, ADM-0552, B-0075, B-0556, B-0642, B-0653, C-0151, C-0209, C-0238, C-0467 (D-084 (4): the CSV `evidence_status` column is the source of truth; the earlier figure 24 also counted the 7 R1a innovation rows, whose status is "proposal", not weak evidence).

Earlier text of this section (correction round 1, 2,847-row version) is superseded by the table above. *Sync pass (2026-11-18, evening): N-111 moved P3 R5 → P1 R2 (GIP C-2 in the narrow form of D-083 (1)); P1 1,446 (4 innovations), P3 99; prioritised total unchanged at 2,615.* *Board ruling D-084 (2026-11-18): A-0451, A-0452, A-0454, B-0728, B-0730 EXCLUDED (P4 −5); N-052 DEFERRED (P3 −1); N-013 R5 → R2 (P3 unchanged). Prioritised 2,609 (baseline 2,504, innovations 105); P3 98, P4 83; DEFERRED 18; EXCLUDED as circumvention 21.*

### 2.2 Release phases

| Release | P0 | P1 | P2 | P3 | P4 | Total | Before |
|---|---|---|---|---|---|---|---|
| R1a MVP core: engine, journal, capture, queue, notifications, storage | 343 | 3 | 0 | 4 | 0 | 350 | R1 498 |
| R1b MVP completion: torrent, built-in browser, stream capture, overlays | 101 | 0 | 0 | 0 | 0 | 101 | (in R1) |
| R2 Android parity | 0 | 644 | 0 | 5 | 0 | 649 | 1,394 |
| R3 desktop parity | 0 | 57 | 423 | 1 | 0 | 481 | 485 |
| R4 universal sources and plugins | 1 (Android TV) | 64 | 97 | 0 | 0 | 162 | 165 |
| R5 signature innovations | 0 | 0 | 0 | 25 | 0 | 25 | 29 |
| R5+ (after R5) | 0 | 0 | 0 | 63 | 0 | 63 | 68 |
| Unscheduled (P4) | 0 | 0 | 0 | 0 | 83 | 83 | 82 |
| **Held pending DT-002 (D-079)** — proposed R1 1, R2 669, R3 7, R4 3 | 1 | 676 | 3 | 0 | 0 | 680 | — |
| Not scheduled — legal review required before scheduling (§4.8) | 0 | 2 | 13 | 0 | 0 | 15 | 21 |
| Not scheduled (not a feature, duplicate, retired, folded, excluded, blocked, deferred, out of scope) | | | | | | 254 | 105 |
| **Total** | | | | | | **2,863** | **2,847** |

*Sync pass: R2 648 (was 647) and R5 26 (was 27) after N-111 moved (D-083 (1)).* *Board ruling D-084 (2026-11-18): R2 649 (N-013, roadmap R2a), R5 25, R5+ 63 (N-052 DEFERRED), legal review 15 (the five IP-reconnect rows are EXCLUDED), not scheduled 254.* ODM-0974 is counted once, under "held" (it is also held for legal review). R2 fell from 1,394 to 647 rows mainly because 669 rows that rest only on the repackaged 1DM+ APK are held (297 of them built-in-browser rows, B2): the earlier finding that R2 was too big and browser-heavy is answered by D-079 rather than by a split. If DT-002 confirms them, they return to R2 and the Phase 10 roadmap should then split R2 (R2a engine, network, torrent, queues; R2b browser and appearance), as already proposed.

### 2.3 Priority by category (baseline rows)

Correction round 3. "Held" counts rows inside the P columns that are held under D-079. "Not prioritised" includes UI copy, APK annex, claims, duplicates, retired IDs, payment, deferred, blocked and excluded rows. Totals include the 5 retired marker rows.

| Category | P0 | P1 | P2 | P4 | of which held (D-079) | Not prioritised | Total |
|---|---|---|---|---|---|---|---|
| A1 Download engine | 37 | 84 | 38 | 2 | 6 | 4 | 165 |
| A2 Protocols and sources | 4 | 24 | 35 | 12 | 0 | 2 | 77 |
| A3 Network | 17 | 57 | 17 | 3 | 9 | 8 | 102 |
| A4 Torrent/P2P | 45 | 86 | 30 | 6 | 30 | 8 | 175 |
| A5 Cloud, hosters, debrid, remote control and sync | 1 | 31 | 48 | 4 | 1 | 14 | 98 |
| A6 Queues and concurrency | 9 | 26 | 17 | 0 | 3 | 2 | 54 |
| B1 Link capture and adding downloads | 27 | 98 | 47 | 8 | 35 | 6 | 186 |
| B2 Built-in browser | 45 | 366 | 3 | 0 | 297 | 7 | 421 |
| B3 Media and stream download | 3 | 116 | 60 | 9 | 45 | 12 | 200 |
| B4 Site and content capture | 0 | 27 | 58 | 5 | 16 | 1 | 91 |
| B5 Post-download processing | 9 | 53 | 27 | 3 | 9 | 5 | 97 |
| B6 Scheduling and automation | 17 | 28 | 31 | 11 | 11 | 6 | 93 |
| B7 Hoster/account and captcha features | 0 | 6 | 14 | 1 | 4 | 7 | 28 |
| C1 Main interface and download list | 98 | 108 | 25 | 0 | 59 | 2 | 233 |
| C2 Notifications, widgets, tiles, overlays and dialogs | 35 | 44 | 8 | 1 | 18 | 5 | 93 |
| C3 Appearance and personalisation | 22 | 63 | 7 | 1 | 47 | 1 | 94 |
| C4 File management and storage | 20 | 60 | 8 | 2 | 20 | 5 | 95 |
| C5 Settings and profiles | 21 | 52 | 3 | 0 | 22 | 7 | 83 |
| C6 Security and privacy | 10 | 35 | 3 | 0 | 22 | 19 | 67 |
| C7 Statistics, logs and diagnostics | 5 | 43 | 5 | 2 | 21 | 66 | 121 |
| C8 Platform integration and accessibility | 18 | 27 | 10 | 2 | 5 | 13 | 70 |
| C9 Monetisation and distribution | 3 | 4 | 0 | 0 | 0 | 39 | 46 |
| NEW: Content detection and file identification | 0 | 3 | 19 | 0 | 0 | 0 | 22 |
| NEW: Enterprise and managed-device transfer | 0 | 0 | 0 | 6 | 0 | 0 | 6 |
| NEW: Research, education and open-data sources | 0 | 0 | 16 | 1 | 0 | 0 | 17 |
| NEW: Transfer modes and resumable upload | 0 | 1 | 7 | 1 | 0 | 0 | 9 |
| **Total** | **446** | **1,442** | **536** | **80** | **680** | **239** | **2,743** |

C7 lost most of its P0 rows because ADM status and error strings are UI copy now (RT-OBJ-003); the messages stay attached to C-0432 / FR-280 and FR-281 and are still checked for both languages and reason codes. Media download (B3) keeps 3 P0 rows; site extraction lands in R4 with the separately distributed Extractor Pack (licence strategy b, D-076).

### 2.4 Implementation classes (prioritised rows, provisional)

| Class (§17) | Prioritised rows (correction round 3) |
|---|---|
| Android-native | 2,283 (D-084: −6) |
| Requires native Android integration | 248 |
| Requires third-party service | 51 |
| Requires external application | 16 |
| Requires backend infrastructure | 11 |
| Restricted or infeasible | 0 prioritised (all such rows are not prioritised) |

The class was set by keyword rules on subcategory and feature name, then corrected by hand for the rows in §3–§4. The 21 rows added at the 10:39 merge review were given "Android-native" by PR reading; survivors of merges keep the class of the row they absorbed. It is a PR reading. The Feasibility team must confirm it in Phase 7 (§17); that has not happened. "Requires backend infrastructure" is small on purpose: the build plan's only server needs are a release host for signed updates and optional catalogue packs (N-109, N-108); no vendor cloud (build plan §1.4).

## 3. Promotions to P0 (29 rows, each justified)

| ID | Feature | Tier | Reason |
|---|---|---|---|
| A-0078 | Lowest-speed limit (stall watchdog) | T1 | stall watchdog is in the build plan R1 engine list (§5.3) and Team 8 need 9 |
| A-0226 | Unmetered-only global rule | T1 | metered detection / unmetered-only is in the build plan R1 network list (§5.3); Team 8 need 6 |
| A-0227 | Per-download unmetered-only flag | T1 | per-download unmetered-only is in the build plan R1 network list (§5.3); Team 8 need 6 |
| A-0228 | Interrupt on metered networks | T1 | interrupt on metered network is in the build plan R1 network list (§5.3); Team 8 need 6 |
| A-0261 | TLS 1.3 and minimum TLS version | T1 | TLS minimum version: essential safety §24 (safe network connections) must hold from R1 |
| A-0262 | CA bundle and certificate verification | T1 | certificate verification on by default: essential safety §24 must hold from R1 |
| B-0587 | Install APK after download | T1 | install APK after download with confirmation: build plan R1 file-management row (§5.3) |
| B-0623 | Unmetered-only / metered interrupt | T1 | metered interrupt condition is in the build plan R1 network list (§5.3) |
| C-0232 | In-app language picker | T1 | in-app language picker: Arabic-first launch language (build plan §1.3.3) |
| C-0234 | First-launch language detection | T1 | first-launch language detection: Arabic-first launch language (build plan §1.3.3) |
| C-0238 | Bidi-safe text and numeral choice | T3 | bidi-safe text and numeral choice: Arabic-first principle (build plan §1.3.3, §7.4 RTL items 2-3). Evidence status in baseline: unverified (re-check before build) |
| C-0283 | Unicode and Arabic file names | T2 | Arabic file names kept as-is: build plan §7.4 RTL item 7; Team 8 need 19 (AB DM #267) |
| C-0370 | Permission wizard with reasons | T1 | permission wizard with reasons: build plan principle 5 (least permissions); §24 basic data protection |
| C-0371 | Minimal-permission posture | T1 | minimal-permission posture: essential safety §24 (basic data protection) |
| C-0372 | Notification permission prompt | T1 | notification permission prompt: needed for the R1 progress notification on Android 13+ |
| C-0388 | Tracker-free build | T1 | tracker-free build: build plan principle 4 (no ads, no tracking) and R1 "zero trackers" |
| ODM-1347 | Network security config | T1 | network security config (no cleartext surprises, system CAs): essential safety §24 from R1 |
| C-0468 | Large text / OS font scale | T1 | large text / OS font scale to 200%: accessibility acceptance (build plan §7.4 a11y item 5) |
| C-0471 | Background-survival guidance | T1 | background-survival guidance: build plan R1 "readiness check"; Team 8 need 1 (very high) |
| C-0473 | In-app updater | T1 | signed in-app updater: build plan R1 "Updater" row (§5.3); Team 8 need 13 |
| C-0475 | Periodic update check with change list | T1 | periodic update check: part of the R1 self-updater (§5.3) |
| R-0110 | User-initiated data transfer job: stop reasons, user Stop and estimated-bytes updates | T4 | UIDT stop reasons and user Stop: core of the R1 background-execution strategy (build plan §3.7) |
| A-0048 | Auto-resume after process death / crash | T1 | **Correction round 1 (F-11).** PRD principle 1 ("every download resumes after process death or a power cut"), goal G1, NFR-REL-01/02 and the R1 exit (10,000 kill/resume cycles) need it in R1. New FR-348 |
| A-0049 | Resume after shutdown or power failure with frequent checkpoints | T1 | **F-11.** R1 exit "200 power cuts on 3 devices with no silent corruption" (build plan §5.3 exit 3). FR-348 |
| A-0050 | Control-file auto-save interval | T1 | **F-11.** The checkpoint interval bounds the bytes re-fetched after a kill (PS-07; spike S2: 2 s cadence, median 0.80 s re-fetched per kill). FR-348 |
| A-0056 | Validator checks on resume (ETag / size change) | T1 | **F-11.** Without If-Range on resumed ranges two versions of a file mix silently (spike S2 defect 6); NFR-REL-04 is an R1 requirement. FR-348 |
| A-0061 | Session save and restore | T1 | **F-11.** The queue itself must survive process death for G1 to hold. FR-348 |
| A-0354 | Fast resume data (torrent) | T1 | **F-11.** R1 includes basic torrent; a torrent must resume after process death without a full re-check (principle 1). FR-048 |
| B-0599 | Scheduler survives reboot | T1 | **F-11.** Every power cut ends in a reboot; R1 includes scheduling. FR-177 |

Correction round 3: 28 promotions remain. C-0232 (in-app language picker) is now an alias of C-0231 (RT-OBJ-004), whose P0 row carries the picker. ODM-1347 (network security config) is held under D-079 because its only source is the repackaged 1DM+ APK; the safety property itself is required from R1a by NFR-SAF-02, so nothing is lost. The R1 rows are now R1a or R1b (§12.2).

Promotions were limited on purpose. The seven F-11 rows were found by the independent review (finding F-11) and by a search of all non-P0 rows for resume, crash, power, checkpoint, session, reboot and validator; the other resume rows (for example A-0052 always-resume, A-0057 conditional GET, ODM-0140 auto-restart of non-resumable links) stay P1 because R1 meets G1 without them. 132 T1 rows carry a §24 safety tag in the registry import (for example password manager, proxy authentication); they keep their tier priority. The safety property is a non-functional requirement that applies whenever such a feature ships (NFR-SAF), not a reason to ship the feature earlier.

## 4. Exceptions to the rules

### 4.1 Excluded (non-goal, anti-feature or infeasible)

| ID | Feature | Tier | Status | Reason |
|---|---|---|---|---|
| A-0110 | P2SP multi-source acceleration | T2 | EXCLUDED (non-goal) | P2SP multi-source acceleration needs a vendor-owned server network: build plan §1.4 non-goal. Evidence status in baseline: likely (re-check before build) |
| A-0379 | Free-tier speed cap (anti-feature) | T1 | EXCLUDED (non-goal) | free-tier speed cap is an anti-feature recorded so it is excluded. Evidence status in baseline: likely (re-check before build) |
| A-0399 | In-app torrent search | T1 | EXCLUDED (non-goal) | in-app torrent search: build plan §1.4 non-goal (content search raises contributory-liability risk, Team 5 §6, Team 7 §7.3) |
| A-0424 | Cloud drive tied to the downloader | T2 | EXCLUDED (non-goal) | cloud drive tied to the downloader needs vendor servers: build plan §1.4 non-goal (P2SP / vendor cloud). Evidence status in baseline: likely (re-check before build) |
| A-0425 | Offline (cloud) download | T2 | EXCLUDED (non-goal) | vendor offline (cloud) download needs server infrastructure: build plan §1.4 non-goal. Evidence status in baseline: likely (re-check before build) |
| ADM-0299 | Settings > Scheduler: Turn on/off mobile internet — after starting/stopping | T0 | EXCLUDED (infeasible) | scheduler turns mobile data on/off: infeasible for normal apps on Android 10+ (row notes); substitute = open the system settings panel |
| C-0405 | Advertising identifiers and ad consent | T0 | EXCLUDED (non-goal) | advertising identifiers and ad consent: anti-feature; build plan principle 4 (no ads, no tracking) |
| C-0430 | Third-party crash SDK | T0 | EXCLUDED (non-goal) | third-party crash SDK: anti-feature for sideload users; replaced by opt-in crash reports without tracking (build plan §9.5) |
| A-0407 | Paid add-ons bundle (anti-feature) | T2 | EXCLUDED (non-goal) | **Correction round 1 (F-10).** Monetisation anti-feature, treated like A-0379; it was P4 IN SCOPE in the 10:09 version |

Excluded rows stay in the CSV and the registry; nothing is deleted (§25 rule applied by analogy, build plan §1.4 "exceptions register").

### 4.2 Not prioritised: blocked (15 rows after correction round 3; B-0428 and B-0429 moved to §4.8; A-0232, B-0592, B-0641 to EXCLUDED (infeasible))

Correction round 3 (review C-18; `07_FEASIBILITY/Android_Feasibility_Report.md` §9): A-0232, B-0592 and B-0641 (Wi-Fi/mobile-data toggling) are now EXCLUDED (infeasible), the same class as ADM-0299, which the 18:34 rebuild merged into A-0232 and B-0592. B-0276, A-0043 and A-0220 stay NOT PRIORITISED but are labelled "restricted — separately distributed pack or companion only": they are infeasible only for the closed core (Extractor Pack under ADR-009; companion app under ADR-002) and need counsel. The table below is the earlier list.

| ID | Feature | Tier | Why blocked (baseline notes) |
|---|---|---|---|
| A-0043 | External downloader engine (aria2c) | T1 | aria2 is GPL-2.0-or-later: cannot be linked into a closed app; separate-process use needs counsel. / merged duplicate B-0347 |
| A-0220 | Embedded aria2 engine | T1 | Licence: GPL-2.0-or-later with OpenSSL exception; not linkable in a closed APK; separate-process use needs counsel. |
| A-0173 | rsync | T3 | Licence: rsync and yajsync are GPL-3.0 (not linkable in a closed app); yajsync is unstable. |
| A-0232 | Switch Wi-Fi on/off from the app | T0 | Platform limit: apps cannot toggle Wi-Fi since Android 10; only a settings panel can be opened. |
| A-0253 | Dial-up / VPN connection management | T2 | Platform limit: no dial-up model on Android; VPN is managed by the system. |
| A-0254 | Hang up when done | T2 | Not applicable on Android. / merged duplicate B-0649 |
| A-0281 | Cookies from an installed browser profile | T3 | Platform limit: Android app sandbox blocks reading other browsers' data. / merged duplicate B-0397 |
| A-0397 | Process memory priority | T2 | Platform limit: an Android app cannot set its own memory priority. / merged duplicate C-0335 |
| A-0403 | Channels (chat, link sharing, forums) | T2 | Proprietary protocol; not reusable. |
| A-0496 | COM / SDK API for third-party programs | T2 | Unverified; COM does not exist on Android. / merged duplicate B-0688 |
| A-0536 | Post-queue actions | T2 | Platform limit: shutdown/sleep need root or Shizuku; offer exit app, sound, intent instead. |
| B-0276 | Native in-process extractor (no Python) | T1 | GPL-3.0-or-later library: not usable in a closed-source APK |
| B-0592 | Scheduler switches Wi-Fi on and off | T0 | Platform limit: apps cannot toggle Wi-Fi since Android 10 |
| B-0641 | Turn Wi-Fi off after downloads | T0 | Platform limit: Wi-Fi toggling blocked since Android 10 |
| C-0180 | Tray icon and tray menu | T2 | Android has no system tray; equivalent is the ongoing notification plus Quick Settings tile. |
| C-0181 | Taskbar / Dock progress | T2 | No launcher-icon progress API on Android; use notification progress. |
| C-0332 | Desktop window behaviour toggles | T2 | No tray or window chrome on phones; equivalent is "keep service running after closing the UI". |
| C-0466 | Android Auto | T3 | Download managers are not an Android Auto app category. The baseline note was recalled from memory (Team 7, tag [K]); correction round 1 checked the primary source: the Android for Cars developer page (https://developer.android.com/training/cars, read 2026-11-18) lists media, communication, navigation, POI, IoT and weather, and parked-only video, games and browsers (labs); no download-manager category |

Where an Android substitute exists it is already a separate prioritised row or an NFR: notification progress and Quick Settings tile instead of tray and taskbar (C-0180, C-0181); "open the system Wi-Fi panel" instead of toggling Wi-Fi (A-0232, B-0592, B-0641); exit app, sound or intent instead of shutdown (A-0536); DRM detection and refusal instead of decryption (B-0428, B-0429, NFR-LEG-01). aria2 and rsync are blocked only for linking into the closed core; an aria2 remote-control client (A-0461, P1) is unaffected.

### 4.3 Deferred: dedicated security (18 rows)

| ID | Feature | Tier |
|---|---|---|
| B-0562 | Antivirus scan hook | T2 |
| B-0566 | Community opinions on files | T2 |
| B-0671 | Sandboxed plugin marketplace | T2 |
| C-0373 | Passcode-protected private mode | T1 |
| C-0398 | VirusTotal hash lookup | T1 |
| ODM-1328 | Panic trigger (info.guardianproject.panic.action.TRIGGER) | T1 |
| C-0374 | Lock and hide downloads | T2 |
| C-0390 | Trace cleaner and file shredder add-ons | T2 |
| C-0395 | Virus-scan hook after download | T2 |
| C-0396 | Scanner presets | T2 |
| C-0397 | Multi-antivirus opinion check | T2 |
| C-0399 | Community file opinions | T2 |
| C-0400 | Mark-of-the-Web / quarantine flag | T2 |
| N-058 | Automatic trust report | innovation |
| N-059 | Offline reputation packs with private lookup | innovation |
| N-060 | Sandboxed safe view | innovation |
| N-067 | Quarantine shelf for executables | innovation |
| N-052 | Package pre-install report | innovation (DEFERRED by D-083 (1), applied by D-084 (2), 2026-11-18; was P3, R5+, FR-338) |

The registry import proposed deferring 19 more privacy rows "for a reviewer to confirm". PR did not adopt that proposal for 18 of them because they are privacy or basic data-protection behaviour, which §24 keeps in scope, not security research. After correction round 1, 16 remain on that list: C-0389, C-0382, C-0383, C-0384, C-0387, C-0388, ODM-0244, ODM-0246, ODM-0247, ODM-0297, ODM-1275, TDM-0074, TDM-0083, C-0386, C-0401, C-0402. TDM-0055 was retired by the merge review (now C-0146); ADM-0492 is not a privacy row (finding F-10): it is P0 for About and Help only, and its purchase part is OUT OF CURRENT SCOPE. PR adopted it for C-0390 (file shredder = secure deletion, listed as deferred in §25) and ODM-1328 (panic trigger). The innovations N-058, N-059, N-060 and N-067 are deferred because they are reputation, sandboxing or malware-handling features; N-052 (a pre-install report that judges whether a package is malicious or safe) joined them under D-083 (1), applied by D-084 (2).

### 4.4 Out of current scope: payment (45 rows)

A-0426, A-0427, B-0708, C-0477, C-0478, C-0479, C-0481, C-0484, C-0485, C-0495, C-0499, C-0512, C-0513, C-0480, C-0482, C-0483, C-0486, C-0487, C-0488, C-0489, C-0491, C-0493, C-0494, C-0496, C-0501, C-0504, ODM-0036, ODM-1284, ODM-1285, ODM-1286, ODM-1287, C-0490, C-0492, C-0497, C-0498, C-0500, C-0502, C-0503, N-114, N-115, N-116, N-117, N-118, N-119, N-120.

These are ad, purchase, licence-check, membership, affiliate and business-model rows (including innovations N-114 to N-120). Two related rows are handled elsewhere: A-0407 (paid add-ons, anti-feature) is EXCLUDED (§4.1), and the purchase part of ADM-0492 is out of scope while its About and Help part stays P0. The product principle "no ads, no tracking" (build plan §1.3.4) is carried in the NFRs (NFR-PRIV-01, NFR-PRIV-02), and the principle that reliability and data saving are never behind a paywall (N-117) is recorded in the PRD as a principle, not as a payment feature. A-0426, A-0427, B-0708, C-0490, C-0502 and ODM-1285 were not flagged by the import; PR flagged them because they are membership tiers or affiliate offers.

### 4.5 T0 rows kept at P0 in a platform-compliant form

Correction round 3: C-0515 left this list (EXCLUDED, no Play listing under D-077). B-0029 is built as "offer the copied link when the app comes to the foreground" and is no longer counted as ADM parity for background monitoring (RT-OBJ-013). The overlay rows C-0071, C-0175, C-0176, C-0201…C-0204 carry the note "restricted setting for sideloaded apps" (review C-18; team7 §4, platform text not re-read); FR-221 moved to R1b.

These T0 rows have medium or low Android feasibility. They stay P0 and ship in the form the baseline notes describe (for example clipboard read on return to the app instead of background monitoring, B-0029; exact alarms that start a foreground service instead of a job, B-0590; overlay as an optional permission for sideloaded builds, C-0175; SD card through SAF, C-0269; boot restart within the Android 15 rules, C-0322): A-0040, A-0310, A-0328, A-0363, ADM-0552, B-0029, B-0223, B-0366, ADM-0303, B-0590, B-0591, B-0593, B-0595, B-0596, B-0653, ADM-0066, ADM-0067, C-0132, C-0145, C-0175, C-0176, C-0184, C-0196, C-0201, C-0202, C-0203, C-0204, ADM-0113, ADM-0551, C-0269, ADM-0305, C-0322, C-0369, C-0403, C-0459, C-0463, C-0505, C-0515. C-0463 (Android TV) stays P0 but its release moves to R4 because build plan §5.6 places the TV interface there; it is the only P0 outside R1 and the R1 exit criterion (≥ 95% of the ADM list, build plan §5.3) allows it. It now has its own FR (FR-373) so that no FR spans two releases. C-0256 (separate torrent folder, the survivor of the retired A-0358) is T0 and P0 in R1 (FR-242).

### 4.6 Lowered for low feasibility

T1 rows lowered from P1 to P2: A-0084, A-0103, A-0151, A-0203, A-0250, ODM-1003, TDM-0024, A-0305, A-0308, A-0313, A-0401, A-0408, A-0501, B-0033, B-0233, ODM-0186, B-0277, B-0278, B-0279, B-0283, B-0332, B-0335, B-0352, B-0375, B-0386, B-0387, B-0488, ODM-0054, C-0169, ODM-1311. T2/T3/T4 rows with low feasibility are P4 (87 rows; A-0407 left P4 when it was excluded). Innovations N-032, N-074 and N-113 are P4 for the same reason.

### 4.7 T4 rows (sponsor requirement gaps)

All 59 T4 rows come from the sponsor's requirements document (`requirements_trace.csv`). They are not P4 by default because the sponsor asked for them. Raised to P1 because they protect download correctness or core background behaviour: R-0041, R-0042, R-0048, R-0049, R-0050, R-0052, R-0044, R-0045, R-0046, R-0054, R-0108, R-0083, R-0087, R-0101, R-0057. R-0110 is P0 (see §3). Enterprise rows R-0119 to R-0124 and R-0072 (Xet chunk deduplication) are P4: no target user in Team 8 or the sponsor profile, or low feasibility. The rest are P2.

### 4.8 Excluded as access-control or DRM circumvention, and rows held for legal review (circumvention correction 2026-11-18)

Rule: Research_Standards §8 and §23 and the sponsor's client_requirements §3 ("Do not circumvent access controls") and §7 ("Respect DRM and access restrictions"): a capability that depends on defeating DRM, an access control or authorisation is "restricted or infeasible" and is never a feature. These rows keep their CSV record with priority "EXCLUDED (…circumvention)", scope_status EXCLUDED, implementation class "Restricted or infeasible", no release and no FR. Counsel may only reopen a row by a written opinion recorded in the Decision Log. Full register: `07_FEASIBILITY/Circumvention_Exclusions.md`.

| ID | Feature | Was | Reason |
|---|---|---|---|
| A-0252 | Fake X-Forwarded-For header | P2, R3, FR-044 | fabricates an X-Forwarded-For client address so a site's geographic access control is answered with a false location |
| B-0285 | Geo-verification proxy and X-Forwarded-For workaround | P4, Unscheduled, FR-159 | geo-verification proxy plus fabricated X-Forwarded-For exists to defeat a service's geographic restriction |
| A-0266 | Browser TLS-fingerprint imitation | P1, R2, FR-039 | imitating a browser TLS fingerprint exists to pass bot checks that a site uses to decide who may access it |
| A-0342 | Peer ID / client spoofing | P1, R2, FR-056 | a spoofed peer ID / client string misrepresents the client to trackers that admit only approved clients (private-tracker access rules) |
| B-0278 | JS challenge solving (EJS) | P2, R4, FR-365 | the EJS JavaScript challenge solver defeats YouTube's signature / n-parameter challenge, which the Phase 7 Legal_Restrictions_Report treats as solving a site's protection (High; Hamburg rulings) |
| B-0279 | PO token provisioning | P2, R4, FR-365 | PO-token provisioning produces proof-of-origin attestation tokens so that a non-official client passes YouTube's bot and access check |
| B-0287 | TikTok without watermark and original audio | P2, R4, FR-365 | fetches a variant the service does not offer to the user (no watermark); the watermark is rights-management information and the variant is withheld by the service |
| A-0428 | Real-Debrid: unrestrict hoster links | P2, R4, FR-071 | debrid 'unrestrict' turns free hoster links into premium links through the provider's accounts, bypassing the hoster's paid-access control |
| A-0431 | AllDebrid: link unlock and magnets | P2, R4, FR-071 | AllDebrid /link/unlock is the same hoster-link unlocking; the magnet part of this row cannot be separated from the unlock part in the row as written |
| A-0439 | Link container decryption via provider | P2, R4, FR-071 | decrypting DLC / CCF / RSDF link containers through a provider defeats the container's protection of its link list |
| B-0709 | Debrid link unlock | P2, R4, FR-188 | debrid link unlock (Real-Debrid /unrestrict, AllDebrid /link/unlock, Premiumize directdl) bypasses the hoster's paid-access control |
| A-0458 | Paid captcha-solver services | P2, R3, FR-359 | paid captcha-solver services (human or automated farms) defeat a captcha, an access control that is meant to be answered by the user |
| A-0455 | Built-in captcha OCR | P4, Unscheduled, FR-072 | built-in captcha OCR solves captchas automatically, defeating the access control |
| B-0700 | Generic XFileSharing and Cloudflare handlers | P4, Unscheduled, FR-189 | pyLoad's CloudFlareDdos handler solves Cloudflare anti-bot challenges automatically; the row bundles it with the generic XFileSharing handler, so the row is excluded as written (a hoster handler without challenge solving may be re-proposed as a new row) |
| B-0428 | Key-supplied CENC decryption | NOT PRIORITISED (BLOCKED), Not scheduled | key-supplied CENC decryption is DRM circumvention (17 U.S.C. §1201 and equivalents; was already NOT PRIORITISED (BLOCKED)) |
| B-0429 | CDM key extraction / licence-server spoofing / RTMPE | NOT PRIORITISED (BLOCKED), Not scheduled | CDM key extraction, licence-server spoofing and RTMPE are DRM circumvention (was already NOT PRIORITISED (BLOCKED)) |
| A-0451 | Automatic IP reconnect | P4, not scheduled — legal review (proposed Unscheduled), FR-072 | automatic IP reconnect exists to obtain a new IP address so that a hoster's per-IP free-download limit resets; changing the IP to reset a per-IP limit evades the hoster's access control (D-082 (2); moved from class (c) by D-084 (1)) |
| A-0452 | Reconnect timing and retries | P4, not scheduled — legal review (proposed Unscheduled), FR-072 | as A-0451 (D-084 (1)) |
| A-0454 | Reconnect methods and wizard | P4, not scheduled — legal review (proposed Unscheduled), FR-072 | as A-0451 (D-084 (1)) |
| B-0728 | Reconnect wizard | P4, not scheduled — legal review (proposed Unscheduled), FR-189 | as A-0451 (D-084 (1)) |
| B-0730 | Reconnect control from scheduler and API | P4, not scheduled — legal review (proposed Unscheduled), FR-189 | as A-0451 (D-084 (1)) |

*Board ruling D-084 (2026-11-18) (1): the five IP-reconnect rows above moved from the legal-review list below to this list (21 rows in all). A plain reconnect after network loss (R-0039 reconnect back-off, A-0005 connection reuse) is not affected and stays an ordinary feature.*

Rows kept in their FR but **not scheduled until counsel's written opinion** (class c; scope_status "IN SCOPE — LEGAL REVIEW REQUIRED BEFORE SCHEDULING", release "Not scheduled — legal review required before scheduling (proposed Rn)"; priority kept as the proposal):

| ID | Feature | Proposed priority, release, FR |
|---|---|---|
| B-0277 | YouTube downloading | P2, R4, FR-365 |
| B-0358 | HLS key and IV supplied by the user | P1, R2, FR-149 |
| ODM-0974 | Click here to view captured AES-128 decryption keys | P1, R2, FR-157 |
| A-0034 | Throttle detection and re-extraction | P1, R2, FR-008 |
| A-0449 | Container files (DLC / CCF / RSDF and others) | P2, R4, FR-071 |
| B-0386 | SABR-era YouTube delivery handling | P2, R3, FR-158 |
| A-0429 | Real-Debrid: cloud torrents | P2, R4, FR-071 |
| A-0430 | Debrid streaming / transcode links | P2, R4, FR-071 |
| A-0432 | Device-friendly debrid authentication | P2, R4, FR-071 |
| A-0433 | New-location login verification | P2, R4, FR-071 |
| A-0434 | Premiumize: transfers and direct download | P2, R4, FR-071 |
| A-0435 | Cache check (instant availability) | P2, R4, FR-071 |
| A-0436 | TorBox: torrents, Usenet and web downloads | P2, R4, FR-071 |
| A-0437 | Push finished downloads to other clouds | P2, R4, FR-071 |
| A-0438 | Supported-host detection | P2, R4, FR-071 |
| B-0710 | Delayed-link polling and redirector extraction | P2, R4, FR-188 |

*History: A-0451, A-0452, A-0454 (P4, Unscheduled, FR-072) and B-0728, B-0730 (P4, Unscheduled, FR-189) were on this list until Board ruling D-084 (2026-11-18) (1) moved them to class (a) above; 15 rows remain.*

Rows kept with a stated boundary (class b: standard User-Agent, the user's own cookies and accounts, captchas solved by the user, clear-key HLS without DRM signal, DRM refusal rows): 45 rows, boundary text appended to each row's rationale; list in `07_FEASIBILITY/Circumvention_Exclusions.md`.

## 5. Dependencies

### 5.1 Technical dependencies that gate whole groups

Each prioritised row's `dependencies` field names the component it needs and the build-plan spike that must pass first. The gating chain is:

| Gate | What depends on it | Spike or decision | State on 2026-11-18 |
|---|---|---|---|
| Engine core: segmented HTTP engine with crash-safe journal | Every A1, A2, A3, A6 row; resume of all other categories | S2 (journal), S16 (OkHttp segmentation), X2–X4 (JVM spikes) | Workspace results filed 10:28–10:40 (Linux VM, JVM, not Android; `SPIKES/SUMMARY.md`): S2 INCONCLUSIVE (partial PASS: 1,306 kills, 55/55 SHA-256 match; power cuts not run); S16 INCONCLUSIVE (OkHttp not tested; dynamic 7.15 s vs fixed 26.44 s; silent SOCKS bypass found); X2 PASS; X3 INCONCLUSIVE for phones; X4 PASS at 0.1 s burst, FAIL at 1 s; X5 PASS (simulated portal); X6 PASS. Seven defect classes are now acceptance criteria (Functional_Requirements.md X-6). Device part of S2 and S16 with OkHttp are device-test requests (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Background execution (UIDT / foreground service) | A6, B6, C2, C8 background rows; every long download | S6, S7, S8 (device) | Device-test requests only: listed under "Still needs a phone" in `/home/claude/project/SPIKES/SUMMARY.md` (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Storage back-ends (MediaStore, SAF, SD, OTG) | C4, B5, A4 storage; FR acceptance on all storage | S1, S19 (device) | Device-test requests only: listed under "Still needs a phone" in `/home/claude/project/SPIKES/SUMMARY.md` (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Torrent wrapper on 16 KB pages and API 26 | All A4 rows | S3 (device) | Device-test request only: listed under "Still needs a phone" in `/home/claude/project/SPIKES/SUMMARY.md` (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Android System WebView capture limits | All B2, B4, B7 rows; B3 sniffing | S5 (device); D-076 browser engine | Device-test request only: listed under "Still needs a phone" in `/home/claude/project/SPIKES/SUMMARY.md` (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Media merge (Media3, LGPL-only FFmpeg) | B3 HLS/DASH, conversion rows | S11 | Not run: no workspace result exists for this spike in `/home/claude/project/SPIKES/SUMMARY.md` (it lists S2, S16, X2–X6 only) |
| Extractor Pack (yt-dlp class, separately distributed GPL pack) | B3 extractor rows (R4) | S4, S12; licence strategy (b) under D-076, lawyer review pending | Not run: no workspace result exists for this spike in `/home/claude/project/SPIKES/SUMMARY.md` (it lists S2, S16, X2–X6 only) |
| Arabic text at targetSdk 36 | All UI rows (NFR-RTL) | S9 (device) | Device-test request only: listed under "Still needs a phone" in `/home/claude/project/SPIKES/SUMMARY.md` (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Multi-network binding | A3 multi-network rows | S10, S20 | Device-test requests only: listed under "Still needs a phone" in `/home/claude/project/SPIKES/SUMMARY.md` (`SPIKES/DEVICE_SPIKE_REQUESTS.md`) |
| Self-updater and signing key | C9, C8 self-update rows (C-0473, C-0475 in R1a); N-106, N-111, N-107 (FR-383, R3) | S15; sponsor action on signing key (D-076); D-077 | Not run (no workspace result). Correction round 3: under D-077 the updater must survive Android refusing an unregistered update (FR-294 criterion, TC-01102) |
| Developer verification | Distribution of every release | D-077 (sponsor, 17:46): **no Google developer registration for now**; can be revisited before release | Correction round 3: no registration step exists. Consequences recorded as risks (PRD §10; NFR-COMP-09): today unregistered apps install outside the enforcement countries; after the global phase ("2027 and beyond", no global date) each new user on a certified device needs ADB or the one-day advanced flow, and updates fail while the flow is off; free limited distribution covers at most 20 test devices (`07_FEASIBILITY/Distribution_Options.md` F1, F5, F7). Google Play and the F-Droid main repository are closed to the product (no account; closed core) |

### 5.2 Feature-to-feature dependencies

The CSV records dependencies at component level. Feature-level chains that change the release order:

| Feature or group | Depends on | Consequence |
|---|---|---|
| Commit card N-013, spend history N-014, bundle ledger N-015, planner N-016 | Byte accounting (A3 data-usage rows, PS-15), tariff entry or N-109 | Byte accounting must be crash-consistent and bounded in R1 even though the ledger ships in R5: counters are committed with the same checkpoint as segment offsets, so a hard kill loses at most the bytes received after the last checkpoint and never double-counts (Functional_Requirements.md X-7, NFR-DATA-03). "Exact" across a hard kill is not achievable (no write can follow a kill -9; spike S2) and is no longer required (alignment decision OD-1) (overnight decision OD-1, approved by the sponsor in D-078; it replaced "exact" byte accounting). The architecture now commits the ledger in the checkpoint transaction (System_Architecture §13.3) |
| Link re-capture N-002 | Built-in browser (B2), verified resume N-003, HTML-instead-of-file detection R-0087 | N-003 ships in R1; R-0087 in R2 with N-002 |
| Resume after process death (FR-348) | Engine core journal (S2), validator rule (If-Range), captive-portal classification before ETag (X5) | All in R1 (correction round 1, F-11) |
| Self-healing block ledger N-004 (R1) | Per-block checksums in the durable journal | Phase 8 keeps N-004 in R1 (it carries the power-cut criterion); the reviewer found no block-hash entity in Database_Design (F-6): Phase 9 must design it or propose moving N-004 with a reason |
| Decision trace N-087 | Queue state machine (A6) and scheduler (B6) | Every state must carry a reason code from R1 so R5 can explain it |
| Offline sharing N-028, sneakernet list N-029 | Provenance record N-061, hash verification (B5) | Hash and provenance before sharing |
| Phone-to-phone update N-106 | Genuine-copy verifier N-111, in-app updater C-0473 (APK signature checked by Android's installer, OD-4) (overnight decision OD-4, approved by the sponsor in D-078; it replaced a signed update manifest with pinned keys) | C-0473 in R1 |
| Remote control (aria2 JSON-RPC, web UI) | Served-API safety (NFR-SAF-02: off by default, authenticated) | R3 |
| Archive extraction rows (B5) | Safe extraction NFR-SAF-06 | Cannot ship before the extraction suite passes |
| Debrid / hoster accounts (A5, B7) | Secure credential store NFR-SAF-01; lawyer review (build plan §5.6) | R4 |

## 6. How to read the CSV

| Column | Meaning |
|---|---|
| our_id | Baseline row ID (A-, B-, C-, R-, X-, ADM-, ODM-, TDM-, FDM-, FLD-, TTL-) or innovation ID (N-); exactly one row per current baseline ID |
| feature_id | Permanent F-<DOMAIN>-#### ID from the registry import (Research_Standards §4); innovations keep N- IDs; survivors of merges keep the F- ID of the row they absorbed; the 21 rows added at 10:39 show "F-ID pending" until the registry staging assigns one |
| tier, android_feasibility, evidence_status | Copied from the baseline (or innovations.csv) |
| priority | P0–P4, or OUT OF CURRENT SCOPE, DEFERRED, NOT PRIORITISED (BLOCKED), EXCLUDED (non-goal / infeasible) |
| scope_status | IN SCOPE; IN SCOPE (privacy, deferral proposal not adopted); DEFERRED; OUT OF CURRENT SCOPE |
| implementation_class | One of the six §17 classes (provisional, PR) |
| release_phase | R1–R5, R5+, Unscheduled, Not scheduled |
| dependencies | Component and spike that must exist first |
| essential_safety_24 | Which §24 considerations the registry import tagged on the row |
| fr_id | The functional requirement that covers the row (FR-001 … FR-381) |
| rationale | Why this priority; any exception or evidence caveat |

## 7. Phase 8 exit check for this deliverable

| Condition (§27) | State after correction round 1 |
|---|---|
| Every feature has an ID | Correction round 3: met against the 18:34 baseline (2,738 rows, SHA-256 above; 5 retired IDs kept as marker rows; 13 new rows wait for an F- ID; *sync pass: all rows now have an F- ID from the regenerated import*). Earlier: met against the frozen baseline (2,727 rows): every baseline ID has exactly one row; 120 innovations have N- IDs; 21 new rows wait for an F- ID from registry staging |
| Every feature has a priority | Correction round 3: met — 2,615 rows have P0–P4 (680 of them held under D-079 with the proposal shown); 248 rows have an explicit non-prioritised status with a reason (§2.1). Earlier: Met: 2,756 rows have P0–P4; 91 have an explicit not-prioritised status with reason; all 479 T0 rows are P0 or listed in §4 with a reason |
| Every feature has acceptance criteria | Met for P0 (criteria per FR naming the rows tested) and P1 (criteria per behaviour). **Not met for P2–P4:** the 95 P2/P3/P4 FRs (739 rows) carry only provisional category-level criteria; writing row-level criteria when a group is scheduled is a proposal (QAS §1) that needs the sponsor's explicit acceptance (re-review N-6). **Sync pass: met for P0 and P1; P2–P4 deferred by D-083 (2)** (Board ruling under D-076) |
| Every feature has tests | **Correction round 3 (Python): 1,116 cases (766 active, 49 HELD, 301 RETIRED); FRs with at least one active case — P0 87/87, P1 156/200 (+44 with HELD cases only), P2 8/33, P3 8/39, P4 0/22; non-held rows named by an active case — P0 444/445, P1 747/769, P2 12/533, P3 8/100, P4 0/88. Not met for P2–P4; nothing executed.** *Sync pass: 1,117 cases (767 active, 49 HELD, 301 RETIRED); P1 157/201 FRs with an active case (TC-01117 for FR-324); P2–P4 deferred by D-083 (2).* Earlier wording: **Met for P0 in design; mostly met for P1; not met for P2–P4; nothing executed** (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1). 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run. P1 gaps (13 OUTLINE, 4 facet-only) are to be designed before R2 test entry (Testing_QA_Plan §8) |
| Independent review | Reviewed once (IR-02, REJECTED — further work required). This revision is NOT INDEPENDENTLY VERIFIED |
| Phase 5–7 inputs | **Correction round 3: now used** (Red Team, GIP, feasibility; §12). The baseline gate itself has not passed (RT-OBJ-001): every priority here must be re-derived after baseline approval, and Phase 8 approvals tonight stay provisional (RT-OBJ-018). Earlier: **Not met.** Entry condition not met (D-075, pending sponsor review); priorities must be re-checked when Red Team, innovation and feasibility outputs exist |

## 8. Retired baseline IDs (merge review of 10:39)

| Retired ID | Priority in the 10:09 version | Now carried by | Source of the mapping |
|---|---|---|---|
| A-0358 | P0 (FR-048) | C-0256 "Separate torrent folder", T0, P0, FR-242 | baseline notes of C-0256 ("merged duplicate A-0358") |
| B-0027 | P1 (FR-086) | A-0498 "Cross-edition link hand-off", P1, FR-069 | baseline notes of A-0498 |
| B-0102 | P1 (FR-089) | C-0267 "Multi-add save strategy", P1, FR-248 | baseline notes of C-0267 |
| TDM-0049 | P1 (FR-227) | C-0152 (selectable notification event types), P1 | `research/turbodm_merge_review.csv` (DUPLICATE) |
| TDM-0054 | P1 (FR-227) | C-0169 (LED indicator setting), P2 | `research/turbodm_merge_review.csv` |
| TDM-0055 | P1 (FR-278) | C-0146 (lock-screen visibility), P0 | `research/turbodm_merge_review.csv` |
| FDM-0172 | P1 (FR-062) | ODM-0990 and ODM-0100 (add trackers to an existing torrent), P1 | `research/fdm_merge_review.csv` |
| FDM-0233 | P1 (FR-253) | ODM-0362 (folder-picker sort menu), P1 | `research/fdm_merge_review.csv` |

New rows at 10:39 (24): C-0256, A-0498 and C-0267 (the survivors above) and 21 rows from APK readings: FDM-0004, FDM-0012, FDM-0018, FDM-0039, FDM-0080, FDM-0126, FDM-0135, FDM-0147, FDM-0155, FDM-0228, FLD-0057, TDM-0025, TDM-0041, TDM-0064, TDM-0088, TDM-0154, TDM-0205, TDM-0209, TDM-0220, TTL-0047, TTL-0083. All 21 are T1, so P1 by rule 6, release R2, each placed in the FR of its category and subcategory (or the category's "Other P1" FR). TDM-0064 (dormant preference) and TDM-0088 (empty debug screen) carry re-check notes; TTL-0047 hands a search to another app and does not breach the A-0399 non-goal. Re-tiered rows: A-0323, R-0013, B-0457, B-0461, C-0429 (T1 → T2) and C-0431 (T1 → T3), all now P2 (C-0429 stays R4 with the plugin system).

## 9. Correction log (correction round 1)

| Finding | Severity | What changed | Where |
|---|---|---|---|
| F-1 | HIGH | Re-synced with the current baseline (2,727 rows, rebuilt 10:39, hash in the header): 8 retired IDs removed and mapped to their survivors; 24 new rows added (C-0256 T0 → P0, R1; 23 T1 → P1); 6 re-tiered rows moved to P2; every current ID has exactly one row; T0 rule re-run (463 of 479 T0 rows P0, 16 exceptions listed with reasons); all totals recounted (P0 492, P1 1,525, P2 543, P3 106, P4 90, not prioritised 91; 2,847 rows) | `Feature_Prioritization.csv`; this file header, §1 rule 11, §2, §7, §8; `Functional_Requirements.md` §3, §5, §6; `PRD.md` §1, §7; `Quality_Acceptance_Standards.md` §5 |
| F-2 | HIGH | Category-copied criteria replaced: 330 criteria for the 86 P0 FRs, each naming the rows it tests (every P0 row named); 264 behaviour-specific criteria for the 200 P1 FRs; spike results used (minimum-speed watchdog against slow-loris, If-Range rule, proxy-leak test, 0.1 s limiter burst, captive-portal check before ETag, streaming probe, no thread interrupts, dynamic splitting, mirror demotion, fallocate); P2/P4 template criteria labelled provisional | `Functional_Requirements.md` §1, §3, §4 (X-6, X-7), §6; `Quality_Acceptance_Standards.md` §1, §2 |
| F-3 | HIGH | Test references now cite the TC- IDs of `Test_Case_Inventory_staging.csv` (300 of 381 FRs); the cases were drafted against the old criteria and are flagged for re-alignment; the other FRs keep "tests to be written in Phase 10". Exit condition stated as partly met | `Functional_Requirements.md` (each FR); this file §7; `Quality_Acceptance_Standards.md` §5 |
| F-4 | HIGH (Phase 8 part) | "No RESULT.md exists" statements replaced by the filed spike verdicts and numbers; spike defects carried into requirements | `Performance_Standards.md` header, §3 (PS-01, PS-14), §4; this file §5.1; `Non_Functional_Requirements.md` NFR-REL-03, -04, -06, NFR-PERF-05; `Functional_Requirements.md` X-6 |
| F-6 | HIGH (Phase 8 part) | Ledger exactness defined (counters committed with the segment checkpoint); N-004 kept in R1 with the design gap recorded for Phase 9 | `Functional_Requirements.md` X-7; `Non_Functional_Requirements.md` NFR-DATA-03; this file §5.2 |
| F-7 | MEDIUM | "Entry condition not met (D-075, pending sponsor review)" row added; status changed to "DRAFT — revised after independent review (correction round 1)" | Header of all eight Phase 8 files |
| F-8 | MEDIUM (Phase 8 part) | Fuzzing of exported components removed from NFR-SAF-04 (replaced by scripted intent tests); §12 lists the deferred security work; Safe Browsing toggle limited to the WebView's own setting | `Non_Functional_Requirements.md` §12; `Functional_Requirements.md` FR-115; `Quality_Acceptance_Standards.md` header, §1 |
| F-9 | MEDIUM | Release gates listed in full per release; licence-key sale, penetration test, sandbox-escape test and internal security review listed as "not gates (excluded scope)" | `Quality_Acceptance_Standards.md` §3; `PRD.md` §7 |
| F-10 | MEDIUM | A-0407 paid add-ons → EXCLUDED (non-goal); ADM-0492 → P0 for About and Help only, purchase part OUT OF CURRENT SCOPE, removed from the privacy list | `Feature_Prioritization.csv`; this file §4.1, §4.3, §4.4; `Functional_Requirements.md` FR-270 |
| F-11 | MEDIUM | A-0048, A-0049, A-0050, A-0056, A-0061 promoted to P0/R1 in new FR-348; A-0354 (torrent fast resume) to FR-048 and B-0599 (scheduler survives reboot) to FR-177, both P0/R1 | `Feature_Prioritization.csv`; this file §3, §5.2; `Functional_Requirements.md` FR-348, FR-048, FR-177; `PRD.md` §3, §7; `UI_UX_Specification.md` §3.3; `Quality_Acceptance_Standards.md` §2 item 1 |
| F-14 | MEDIUM (Phase 8 part) | Android Auto exclusion checked against the primary source (developer.android.com/training/cars, read 2026-11-18); truncated row text fixed | `Feature_Prioritization.csv` C-0466; this file §4.2; `PRD.md` §6 |
| F-15 | LOW | Direct APK labelled "working assumption (D-012), channel strategy open until Phase 7" | `PRD.md` §1; `Non_Functional_Requirements.md` NFR-COMP-06; `Functional_Requirements.md` FR-302, FR-303 |
| F-16 | LOW (Phase 8 part) | One credential rule: never in Android backup or device transfer; in a user export only with opt-in and an export password | `Non_Functional_Requirements.md` NFR-SAF-01, NFR-PRIV-05; `UI_UX_Specification.md` S-12, S-14; `Functional_Requirements.md` FR-258, FR-262, FR-265, FR-356; `Quality_Acceptance_Standards.md` §2 item 8 |
| F-17 | LOW (requirements part) | Webhook requirement given an event set, payload and retry rule | `Functional_Requirements.md` FR-369; `PRD.md` §7 R2 |
| F-18 | LOW | PB-to-PS crosswalk added; PS governs acceptance | `Performance_Standards.md` §6 |
| F-19 | LOW | 33 multi-release FRs split (FR-349 to FR-381); FR-294's Android TV row now FR-373 | `Functional_Requirements.md`; `Feature_Prioritization.csv` (fr_id) |
| F-5, F-12, F-13, F-20 | — | Not changed here: they concern ADRs, the spike records, the decision log or Phase 9 documents, outside the PR team's files | Phase 9 owners, spike runner, PM-1 |
| F-4, F-6, F-8, F-14, F-16, F-17 (Phase 9 parts) | — | Not changed here: ADR status lines, Database_Design ledger and block hashes, security controls in the architecture, Jetpack Security claim, credential rule in System_Architecture §9.1 / Database_Design §4.6, API webhook and notification names | Phase 9 owners |
| F-21 | LOW | No change: the §24 owner reports and the BD-06 check belong to the Phase 7 gate; the gap stays disclosed in the NFR header | — |

## 10. Alignment log (after correction round 1)

Alignment team PM-1 with PR, AR, RD, 2026-11-18. Decisions are recorded for the sponsor in `PROJECT_CONTROL/Overnight_Open_Decisions.md`.

| Item | What changed | Where |
|---|---|---|
| OD-1 | §5.2 ledger row: "exact" replaced by bounded, crash-consistent accounting (spike S2: no write can follow a hard kill) | §5.2 |
| OD-3 | B-0215: Safe Browsing toggle part DEFERRED; Save-Data part stays P1/R2 | `Feature_Prioritization.csv` rationale |
| OD-4 | §5.2: "signed updater" replaced by "in-app updater (APK signature checked by Android's installer)" | §5.2 |
| OD-6 | B-0223 split per ADR-018: hosts-list part P0/R1 (FR-108), filter-engine part R2 (FR-116); still one CSV row | `Feature_Prioritization.csv` rationale |
| Step 4 | §5.1 spike states now cite `/home/claude/project/SPIKES/SUMMARY.md` for every gate | §5.1 |
| Correction round 2 (re-review N-9) | Marker "provisional — overnight decision OD-n awaiting the sponsor" added, with the replaced alternative, at §5.2 ledger row (OD-1) and §5.2 updater row (OD-4) here, and in `Feature_Prioritization.csv` rationale of B-0223 (OD-6) and B-0215 (OD-3); also in Functional_Requirements.md, Non_Functional_Requirements.md (NFR-DATA-03, NFR-PRIV-05, NFR-COMP-06 statement and acceptance, NFR-SAF-01), Performance_Standards.md (PS-15) and PRD.md (risk 13), whose changes are recorded in their Status lines. No priority, release or requirement changed | §5.2; CSV; Phase 8 files |
| Correction round 2 (re-review N-1, N-6, wording only) | §7 exit check re-worded: tests "not met in substance" (31 of 330 P0 criteria with a designed case, 299 with a placeholder case; 166 of 200 P1 FRs placeholder only); acceptance criteria and tests "not met for P2–P4", deferral put to the sponsor for explicit acceptance. The test cases themselves are not changed here (other team) | §7 |
| Final-check sync (2026-11-18, NF-1, wording and references only) | §7 "Every feature has tests" re-synced: 1,099 cases (805 active, 294 retired); P0 330 / 330 designed (sample 38 GOOD / 2 PARTIAL of 40); P1 about 183 / 200 designed, 13 OUTLINE, 4 facet-only; 81 P2–P4 FRs without a case; none run. The previous row's "299 placeholder" figures are superseded. Priorities, releases and test steps unchanged | §7 |

## 11. Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

| Change | Where |
|---|---|
| 14 prioritised rows (P1 2, P2 9, P4 3) and the 2 blocked DRM rows B-0428, B-0429 set to EXCLUDED (restricted or infeasible, circumvention); priority removed; fr_id cleared; rationale states the reason and the former priority, release and FR. 21 rows marked "legal review required before scheduling" (release set to "Not scheduled — …"). 45 rows given a boundary sentence. CSV parsed with Python `csv` after the change: 2,847 rows, 16 fields each, IDs unique; 2,742 prioritised rows, all mapped to an FR. A CSV cannot carry a log line without breaking its header, so each changed row carries "Circumvention correction 2026-11-18" in its rationale and this log is the file-level record | `Feature_Prioritization.csv`; §2.1, §2.2, §4.2, §4.8 |
| R-phase totals after the change: R1 498 (unchanged), R2 1,394 (−5), R3 485 (−3), R4 165 (−19), Unscheduled 82 (−8), not scheduled 105 + 21 held for legal review. The roadmap figures that cite the old totals are superseded by these | §2.2; `13_ROADMAP/Development_Roadmap.md` correction log |


## 12. Correction round 3 (PR, 2026-11-18)

Inputs: the 18:34 master (2,738 rows), D-077, D-078, D-079, the Red Team report (21 objections), the Phases 1–7 independent review (C-1…C-18), the Phase 8–10 final check (open items), the Phase 6 prior-art round (GIP §7 C-1…C-10 and §9 C-11…C-17), `07_FEASIBILITY/Circumvention_Exclusions.md` (already applied; kept unchanged). Every count below was produced with Python over the CSVs; the CSVs were parsed with the `csv` module after the change (same 16-column and 13-column headers, IDs unique).

### 12.1 Re-sync with the 18:34 master

| Change | Rows | Detail |
|---|---|---|
| Added | 16 | 13 prioritised: A-0120 (P2, R3; survivor of C-0341), FDM-0197 (P1, R2; standard-UA boundary), FLD-0071, FLD-0074, TTL-0062 (P1, R2, RSS), FDM-0276, TTL-0056 (P1, R3, remote control), A-0447 (P2, R4; survivor of B-0707), B-0027 (P1, R2; survivor of A-0498), B-0613 (P1, R2; survivor of A-0537), FDM-0183, FDM-0211 (P1, R2), TDM-0127 (P1, R2). 3 not features: ADM-0465 and TDM-0143 (UI copy), TDM-0230 (permission, APK annex). Sources: `research/merge_review2_summary.md`, `adm_merge_review2_summary.md` |
| Retired (marked, not deleted) | 5 | A-0498 → B-0027; A-0537 → B-0613; B-0707 → A-0447; C-0341 → A-0120 (each survivor's notes say "merged duplicate …"); ADM-0299 → A-0232, B-0592 (`adm_merge_review2.csv`: MISSED MATCH). Each keeps a marker row: priority "RETIRED (ID no longer in the baseline)" |
| Re-tiered by the master | 3 | A-0070 and A-0373 T1 → T2 (their only Android citation, FDM-0040 / FDM-0064, was WRONG in merge review 2): P1 R2 → P2 R3. B-0387 T1 → T2 with low feasibility: P2 R3 → P4 Unscheduled |
| Evidence status changed by the master | 0 | — |

### 12.2 R1 reduced to a shippable size (RT-OBJ-012)

R1 held 498 rows (491 P0 + 7 innovations), including 48 torrent rows, 47 built-in-browser rows, about 30 message strings and claims without behaviour. It is now two releases:

| Step | Effect on R1 | Rule |
|---|---|---|
| 1. Messages and labels out (RT-OBJ-003) | −29 rows (ADM status and error strings, ADM-0305, ADM-0399) | They stay as UI copy of FR-280 / FR-281 and other parents: both languages, reason code and suggested action are still acceptance criteria |
| 2. Duplicates merged (RT-OBJ-004) | −8 rows | Survivors keep the behaviour and both entry points |
| 3. P0-by-rule exceptions (RT-OBJ-007, C-6) | −8 rows | A-0018, A-0019, C-0368, C-0505, C-0510 not features; C-0515 excluded (no Play listing, D-077); C-0407 → P1 R2; A-0395 → P2 R3 |
| 4. D-079 hold | −1 row | ODM-1347 (the safety property stays required by NFR-SAF-02) |
| 5. Split | R1a 350, R1b 101 | **R1a — MVP core**: engine, journal, resume after process death and power cuts, capture by share / clipboard-on-return / intent, queue, scheduler, notifications, storage, list and settings, Arabic-first, accessibility, updater. **R1b — MVP completion**: all torrent rows (A4), built-in browser (B2), stream capture and HLS/DASH (B3, A-0156, A-0157 in new FR-384), overlay rows (FR-221). No FR spans both |

R1a + R1b = 451 rows (444 P0 + N-003, N-006, N-008 at P1 + N-004, N-084, N-085, N-086 at P3). R1a alone is 350 rows in 73 FRs; most of its rows are single settings or list behaviours of ADM's own screens (C1: 98 rows). It is shippable without torrent and browser because ADM users can add links by share, clipboard and intent from any browser.

Conditions on the R1a freeze (proposed to the Phase 10 roadmap, not edited here): (a) velocity measured in R0 and the estimate re-done from it (Development_Roadmap §5.3 method); (b) device results of S6 and S7 (background survival, six-hour limit) and DT-001 (ADM device inventory) in hand; (c) the 17 R1a rows still "likely" or "unverified" re-checked (§2.1; D-084 (4): the CSV is the source of truth; was written as 24); (d) a beta criterion reachable without Google registration (D-077: limited distribution covers 20 devices; direct APK works until the global verification phase).

### 12.3 D-079 holds

680 prioritised rows rest only on the third-party repackaged 1DM+ 20.0 APK (`found_in` = "1DM+ 20.0" alone in the master). Their release is "Held pending DT-002 (D-079; proposed Rn)"; scope "IN SCOPE — HELD PENDING DT-002"; priority shows the proposal (P1 676, P2 3, P0 1); they stay in their FRs, marked "Held rows (D-079)". By proposed release: R2 669, R3 7, R4 3, R1 1. Largest groups: B2 browser 297, C1 59, C3 47, B3 45, B1 35, A4 30. D-079 speaks of 759 held R2 rows: the difference is the 89 1DM+-only rows that this round classified as UI copy (68) or APK annex (21), which are not features at all, plus 2 rows already classed otherwise. 49 test cases whose every row is held now have status HELD. Tier and evidence status are copied from the master unchanged; the master owner applies the D-079 re-labelling (class D, Low, "repackaged source").

### 12.4 Not features: UI copy and APK evidence annex (RT-OBJ-002, RT-OBJ-003)

- **UI copy and messages — 99 rows** (30 ADM, 68 1DM+, 1 Turbo DM; 29 of them were P0 in R1). Screen used: subcategory "Status/Error…", "Errors", "Status" for strings; sentence strings ending in "?" or "." or holding `%s`; one-word labels such as "DOWNLOADING" and "Sign In"; then checked by hand. False positives kept as features: protocol rows (A-0149, A-0166, A-0176, A-0177), option rows read from strings (ODM-1173…ODM-1179), state machines (C-0023, C-0024, C-0025, FDM-0018), the message catalogue itself (C-0432, C-0433, C-0434, C-0423, C-0424), settings phrased as sentences (ODM-1207, ODM-1002, ODM-0375, ODM-1053, ODM-0880, ODM-0288, ODM-1181), indicators (ODM-0812, ODM-0818, ODM-1161) and ODM-0990 (survivor of FDM-0172). Each UI-copy row names its parent FR in `scope_status`; the parent FR has one criterion for the attached messages.
- **APK evidence annex — 22 rows**: 1DM+ permission names (ODM-1299, ODM-1305, ODM-1307…ODM-1315, ODM-1317, ODM-1318), components (ODM-1335…ODM-1337, ODM-1340, ODM-1341, ODM-1343) and TDM-0230. **Struck from scope** as possible repackager additions: ODM-1338 (VPN service), ODM-1339 (logcat capture), and ODM-1287 (remote banner system; already out of scope as payment). NFR-PRIV-06 now requires every permission to be on the approved list and justified by a named FR.
- The Red Team's screen estimated about 245 rows; this round's hand-checked count is 121 (99 + 22). The difference is mostly single-word option and menu labels (for example "Search", "Delete", "Text size"), which this round left as features because each names a control with behaviour; a finer split is proposed for the full-baseline re-run.

### 12.5 Duplicates (RT-OBJ-004)

| Alias (kept, not deleted) | Survivor | Survivor FR |
|---|---|---|
| C-0281 "Beautiful" cleaned file name | B-0541 | FR-167 |
| C-0445 Share / Send target | B-0001 | FR-082 |
| C-0279 FAT32 large-file error | A-0091 | FR-006 |
| B-0083 Per-task proxy | A-0246 | FR-032 |
| B-0194 Refresh an expired link from the browser | A-0142 | FR-006 |
| B-0501 Verify against an expected hash | A-0095 | FR-004 |
| C-0144 Start / stop all from notification | A-0512 | FR-073 |
| B-0089 Download later / add paused | A-0511 | FR-073 |
| C-0232 In-app language picker | C-0231 | FR-234 |

C-0459 (start-all / pause-all service actions) is kept separate: ADM merge review 2 shows it is the intent-based mechanism, different from the menu actions. Tests that named an alias were re-pointed to the survivor.

### 12.6 P0-by-rule exceptions and other single-row decisions

| Row | Was | Now | Reason |
|---|---|---|---|
| A-0018 Mobile-network accelerator | P0, R1, FR-001 | NOT A FEATURE | Marketing claim without defined behaviour (RT-OBJ-007); measurable behaviour is in FR-001 and N-006 |
| A-0019 File-host accelerator claim | P0, R1, FR-001 | NOT A FEATURE | Marketing claim only |
| C-0368 No account required | P0, R1, FR-270 | NOT A FEATURE | Principle; carried by NFR-PRIV-04 |
| C-0505 Store distribution channels | P0, R1, FR-302 | NOT A FEATURE | Competitor channel fact; our channels follow D-077 |
| C-0510 Sibling build outside the store | P0, R1, FR-302 | NOT A FEATURE | Unverified fact about ADM |
| C-0515 Rate-this-app link | P0, R1, FR-302 | EXCLUDED (channel) | Opens a Play listing; D-077 means none exists |
| C-0407 Statistics on past downloads | P0, R1, FR-281 | P1, R2, FR-282 | No ADM screen (own note) |
| A-0395 Association switches | P0, R1, FR-050 | P2, R3, FR-063 | ADM merge review 2: ADM has no such switches; qBittorrent (desktop) remains |
| A-0221 Embedded libcurl engine | P1, R2, FR-350 | P2, R3, FR-029 | Review C-12; ADR-002 Option C rejects libcurl (Download_Engine_Specification P-4) |
| A-0232, B-0592, B-0641 Wi-Fi toggles | NOT PRIORITISED (BLOCKED) | EXCLUDED (infeasible) | Review C-18 |
| B-0276, A-0043, A-0220 | NOT PRIORITISED (BLOCKED) | same, labelled "pack/companion only" | Review C-18 |
| A-0265 Certificate pinning | P2, R3 | unchanged, note added | Final check NF-6: a user feature, not product supply-chain security |
| 73 rows "confirmed" whose own text says part is unverified | — | note "re-check before build" | RT-OBJ-006 / C-7 |

### 12.7 Phase 6 (innovation) changes

| GIP item | Applied | Rows / FRs |
|---|---|---|
| C-1 | Yes (PR) — N-003, N-006, N-008 P3 → P1, release R1a unchanged | FR-327, FR-328, FR-319 |
| C-2 | **No** in round 3 — N-111 to P1 R2 waited for the Board ruling on finding F-11. **Applied in the sync pass** in the narrow form of D-083 (1): N-111 P1 R2, hash and signing-certificate check of copies of this app only | FR-324 (criteria rewritten; TC-01117) |
| C-3 | In part — the display-safety part of N-062 is a criterion of FR-329 (R1a); the warning part stays P3 R5; nothing malware-related | FR-329, N-062 |
| C-4 / C-13 | Yes — signature list: N-007 and N-022 join; N-008 and N-064 leave; no priority change by itself | FR-333, FR-382, FR-319, FR-326 |
| C-5 | **No** — N-013 commit card in R2 is an option that needs a roadmap check by PM. *Sync pass: roadmap check done (Development_Roadmap §3.3): fits R2a; the move is proposed to PR, not made here.* **Applied by Board ruling D-084 (2026-11-18) (3):** N-013 R5 → R2 (roadmap R2a), user-entered tariff only; P3 unchanged | FR-313 |
| C-6 | Yes (PR) — N-101 thermal back-off R5 → R2 (P3) | FR-380 |
| C-7 / C-12 | Yes — novelty text replaced for all 106 innovation rows that have a verdict in `Prior_Art_Searches.md` §4 / §6.4 (includes the 44 "not found in any app examined" rows and the 18 narrowed labels) | CSV `rationale` |
| C-8 | Yes — per-idea criteria from GIP §5 field 10 replace the generic "success measure" line in grouped innovation FRs | FR-334…FR-347, FR-374…FR-381 |
| C-9 | Yes — "no Google account, no Play metadata"; advanced flow after the global phase (D-077) | FR-323, FR-324 |
| C-10 | Not this round (signature criteria of GIP §3 beyond Phase 8 are for Phase 10) | — |
| C-11 | Yes (Board-approved under D-076) — N-048 → R-0070, N-050 → R-0078, N-051 → a new staging row (F-Droid-compatible repository client, to be proposed to the registry); FR-338 loses three ideas | CSV, FR-338 |
| C-14 | Yes — N-022 waste meter R5 → R2 (P3), own FR-382 | FR-382 |
| C-15 | Yes — N-107 delta self-updates R5+ → R3 (P3), own FR-383 with the hash and signing-certificate check and full-package fallback | FR-383 |
| C-16 | Yes — F-Droid nearby swap and USB/SD mirrors added as alternatives of N-106; novelty narrowed | FR-323 |
| C-17 | Yes — recorded; N-052, N-110, N-112 stay P3 R5+ until the F-11 ruling; reuse the F-Droid trust model if kept. *Board ruling D-084 (2026-11-18) (2): N-052 DEFERRED (§25, D-083 (1)); N-110, N-112 unchanged* | CSV notes; FR-338 |

### 12.8 Red Team objections that concern Phase 8

| Objection | Status in Phase 8 files | Where |
|---|---|---|
| RT-OBJ-001 baseline gate not passed | Recorded: Phase 8 carries the condition "re-derive after baseline approval" | §7 |
| RT-OBJ-002 repackaged 1DM+ rows | **Fixed** for Phase 8: D-079 holds (680), APK annex (22), three struck rows, NFR-PRIV-06 approved-list rule | §12.3, §12.4; NFR |
| RT-OBJ-003 UI strings are not features | **Fixed** (121 rows; residual single-word labels left for the re-run) | §12.4 |
| RT-OBJ-004 duplicates in T0 | **Fixed** (9 pairs) | §12.5 |
| RT-OBJ-005 unreviewed merge maps | Answered upstream: merge review 2 checked all 703 FDM/Turbo/torrent and 489 ADM MATCH rows (7.0% and 4.7% meaning errors); its result is in the 18:34 master used here | §12.1 |
| RT-OBJ-006 status vs evidence | **Partly**: 73 rows flagged "re-check before build"; class A–F per claim is the master owner's job | CSV rationale |
| RT-OBJ-007 T0 rows ADM does not have | **Fixed** for the named rows; the full re-tier from `adm_apk_delta.csv` is the master owner's | §12.6 |
| RT-OBJ-008 tier errors (R-0078, A-0152, A-0017) | Not fixed here (tier is copied from the master); re-tier proposed; R-0078 absorbs N-050 | CSV notes |
| RT-OBJ-009 D-077 not carried | **Fixed** in Phase 8: FR-294, FR-302, FR-323, FR-324, FR-383, NFR-COMP-06/09, PRD §1, §7, §10; test plan §7 | PRD, NFR, FR |
| RT-OBJ-010 access-control evasion | Already fixed (circumvention correction, §4.8); kept | §4.8 |
| RT-OBJ-011 tests cover bundles | **Partly**: tests citing removed rows amended or retired; 17 new cases, including first cases for two P2 FRs; P2–P4 still mostly untested (rule kept: one case per row before its release) | `Test_Case_Inventory_staging.csv`; QAS |
| RT-OBJ-012 R1 too big | **Fixed** in Phase 8 (R1a 350 / R1b 101); roadmap and velocity measurement are Phase 10's | §12.2 |
| RT-OBJ-013 Android limits untested | **Partly**: B-0029 reworded; overlay rows marked; fallback for the six-hour limit already in NFR-REL-07; S6/S7 before R1a freeze proposed | §12.2, §4.5 |
| RT-OBJ-015 innovations with prior art | **Fixed** via GIP C-7/C-11/C-12 | §12.7 |
| RT-OBJ-016 missing features | Not in Phase 8 until verified: RTF-0001…RTF-0006 go to registry staging (RTF-0005 excluded pending the sponsor) | §13 |
| RT-OBJ-017 over-bundled rows | Not fixed (row splitting is the master owner's); FRs unchanged | — |
| RT-OBJ-018 phase order | Recorded: every Phase 8 approval tonight stays provisional | §7 |
| RT-OBJ-020 monetisation rows in T0 | **Fixed** in reporting: in-scope T0 420, recorded only 59 | §2.1 |
| RT-OBJ-014, -019, -021 | Not Phase 8 (ADRs, Release_Strategy, file copies); RT-OBJ-021 noted: the canonical inventory is `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` | Testing_QA_Plan |

### 12.9 Review conflicts C-1…C-18 (Phases_1_7_Independent_Review.md)

| Item | Status in my files | Where |
|---|---|---|
| C-1 D-077 not applied | **Fixed** for Phase 8 and testing (Release_Strategy, roadmap, ADRs are other teams') | PRD §1, §7, §10; NFR-COMP-06, NFR-COMP-09; FR-294, FR-302; Testing_QA_Plan §7 |
| C-2 R1 exit "≥ 200 testers" | **Fixed** in PRD (criterion reworded); roadmap line is Phase 10's | PRD §7 |
| C-3 access-control rows | Already fixed (§4.8) | — |
| C-4 B-0357 vs B-0427, FR-149 DRM guard | Already fixed (circumvention correction; FR-149 refusal rule) | FR-149 |
| C-5 1DM+ permission rows | **Fixed** (APK annex; D-079 hold for all 1DM+-only rows, R2a and R2b alike) | §12.3, §12.4 |
| C-6 T0 → P0 non-features | **Fixed** | §12.6 |
| C-7 merge-derived status | **Partly**: master of 18:34 includes merge review 2; 73 rows flagged | §12.1, §12.6 |
| C-8 innovation labels | **Fixed** (GIP C-1, C-3, C-4, C-6, C-7 applied; C-2 and C-5 open with reason) | §12.7 |
| C-9 N-111 vs §25 | **Not fixed** in round 3. *Closed in the sync pass by D-083 (1)* | §13 |
| C-10 retry budget | **Fixed** | FR-003, TC-01100 |
| C-11 ADM "Smart" | **Fixed** | FR-001, FR-006, TC-01101 |
| C-12 A-0221 libcurl | **Fixed** | §12.6 |
| C-13 specialUse FGS / UIDT | Not Phase 8 (ADR-005) | — |
| C-14 Firebase Test Lab ends 30 Sep 2027 | **Fixed** | Testing_QA_Plan Q-T2 |
| C-15 32-connection sweep | Already consistent: PS-01 sweeps 1/4/8/16/32; the plan to fix is Performance_Engineering_Plan (other team) | Performance_Standards PS-01 |
| C-16 P2/P3 test coverage | **Partly** (see RT-OBJ-011) | QAS §5 |
| C-17 risk register | Not Phase 8 | — |
| C-18 restricted Android rows | **Fixed** | §4.2, §4.5, §12.6 |

Final-check open items: NF-1 coverage figures re-synced again (this round); NF-5 (FR-074.1, FR-046.1 older PARTIAL matches) not changed; NF-6 fixed (A-0265 note); N-6 (sponsor acceptance of the P2–P4 deferral) still open and listed in §13.

### 12.10 Counts before → after

| Measure | Before | After |
|---|---|---|
| CSV rows | 2,847 | 2,863 (+16 new, 5 retired kept as markers) |
| Prioritised rows (P0–P4) | 2,742 | 2,615 (of which 680 held); D-084: 2,609 |
| Rows whose priority value changed | — | 153 (9 between P levels; 140 from a P level to a non-feature, duplicate, excluded, folded or retired status; 4 between non-prioritised statuses) |
| Rows whose release changed without a priority change | — | 1,134 (680 held, 448 R1 → R1a/R1b, 3 innovation moves N-022, N-101, N-107, 3 relabelled "pack/companion only" B-0276, A-0043, A-0220) |
| R1 | 498 | R1a 350 + R1b 101 = 451 |
| R2 / R3 / R4 / R5 / R5+ / Unscheduled | 1,394 / 485 / 165 / 29 / 68 / 82 | 647 / 481 / 162 / 27 / 64 / 83 (sync pass: R2 648, R5 26 after N-111, D-083 (1); D-084: R2 649, R5 25, R5+ 63) |
| FRs | 381 | 384 numbers, 381 active (FR-382, FR-383, FR-384 new; FR-277, FR-297, FR-304 emptied) |
| Test cases | 1,099 (805 active, 294 retired) | 1,116 (766 active, 49 HELD, 301 retired) |

## 13. Pending inputs

| Input | From | Effect on this file when it arrives |
|---|---|---|
| Phase 6 prior-art priority changes | Innovation team (GIP §9) | **Arrived during this round and applied** (§12.7), except GIP C-2 and C-5 below |
| Board ruling on review finding F-11 (security scope) | Board | **Arrived: D-083 (1).** GIP C-2 applied narrowly (N-111 P1 R2), review C-9 closed; RTF-0006 limited to "update signed with the same key" (registry staging); N-052 malware-judging report DEFERRED (§25) — *applied to the CSV by D-084 (2)*; N-110, N-112 stay P3 R5+ |
| Roadmap check of GIP C-5 (N-013 commit card in R2) | PM / Phase 10 | **Done in the sync pass** (Development_Roadmap §3.3): fits R2a with a user-entered tariff only. Moving N-013 and FR-313 to R2 is PR's change, proposed, not made. *Made by D-084 (3) (R2, roadmap R2a)* |
| DT-002 or a genuine 1DM/1DM+ APK | Sponsor (device test) | Releases or closes the 680 held rows (D-079); then split R2 as proposed in §2.2 |
| DT-001 ADM device inventory | Sponsor | Confirms Classic/Smart behaviour (FR-001, FR-006), re-checks the 17 R1a rows with weak evidence (D-084 (4); §2.1), completes the T0 re-tier (RT-OBJ-007) |
| S6, S7, S8 device results; velocity measured in R0 | Sponsor, PM | Entry conditions for the R1a freeze (§12.2) |
| Master re-labelling under D-079 and RT-OBJ-006/007/008/017 | Baseline owner (Phase 4) | New evidence classes and tiers may move priorities by rule; requires a re-sync |
| Registry staging of RTF-0001…RTF-0006 and the N-051 repository-client row | Phase 3 / registry | New rows to prioritise once verified (RTF-0005 needs a sponsor decision) |
| Counsel's opinion on the 15 legal-review rows (20 before D-084 (1)) and the Extractor Pack | Sponsor / lawyer | Schedules or excludes the rows of §4.8 |
| Sponsor acceptance of deferring P2–P4 row-level criteria and tests (final check N-6) | Board (D-083 (2)) | **Arrived:** deferral ruled by the Board under D-076; §7 now reads "met for P0 and P1; P2–P4 deferred by D-083" |
| Revisit of D-077 before the first public release | Sponsor | Changes the distribution criteria of FR-302 and NFR-COMP-09 |
| Full-baseline re-run (D-075) | All phases | Phase 8 is re-derived on the full baseline |

## 14. Correction log — correction round 3 (PR, 2026-11-18)

| Change | Where |
|---|---|
| Re-sync with the 18:34 master: +16 rows, 5 retired IDs marked, 3 re-tiered rows re-prioritised | CSV; §2, §12.1 |
| D-079 holds on 680 rows | CSV `release_phase`, `scope_status`, `rationale`; §12.3 |
| RT-OBJ-002/003/004/007/012/020 and C-5/C-6/C-12/C-18 | CSV; §2, §3, §4.2, §4.5, §12 |
| D-077: developer-verification gate replaced; channel exclusion C-0515 | §5.1; CSV |
| D-078: 2 markers in §5.2 and 2 in the CSV (B-0215, B-0223) now read "approved by the sponsor in D-078"; the §10 log row that quotes the old marker is history | §5.2; CSV |
| GIP C-1, C-3, C-4, C-6…C-9, C-11, C-13…C-17 | CSV; §12.7 |
| Pending inputs listed | §13 |
| CSV checked with Python `csv`: 2,863 rows, 16 fields each, header unchanged, IDs unique; every P0–P4 row has an existing FR; every FR source ID exists and maps back | CSV |

## 15. Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| D-083 (1): GIP C-2 applied in the narrow form — N-111 P3 R5 → P1 R2 (hash and signing-certificate check of copies of this app; nothing that judges third-party software); review C-9 closed. Totals: P1 1,446, P3 99, R2 648, R5 26; prioritised 2,615 unchanged | CSV row N-111; §2.1, §2.2, §12.7, §12.10, §13 |
| D-083 (2): Phase 8 exit for acceptance criteria and tests recorded as "met for P0 and P1; P2–P4 deferred by D-083" | §7, §13 |
| GIP C-5 roadmap check done by PM (Development_Roadmap §3.3); the move itself is proposed to PR | §12.7, §13 |
| Master overrides of the sync pass (D-082 (2)): `android_feasibility` of the 16 class (a) rows set to "restricted or infeasible (access-control circumvention, §23; D-082)" as in the master; the D-079 note is in the master only (this CSV already marks the held rows). The master was rebuilt at the sync pass (`/home/claude/work/merge.py` made deterministic; without overrides it reproduces the 18:34 SHA-256 `210d5082…aa31be3` exactly; with the 791 overrides: `3c51c219…8e56c0f`). IDs unchanged | CSV |
| F- IDs: the 37 rows marked "F-ID pending" (21 from the 10:39 merge review, 16 new in round 3) now carry the F- IDs of the regenerated import package (`IMPORT_PRE_PHASE1/PROJECT_CONTROL/FEATURE_REGISTRY_import_extra.csv`; 21 reused from the previous import, 16 new); 0 mismatches with the import for the other rows | CSV `feature_id` |
| CSV checked with Python `csv`: 2,863 rows, 16 fields, IDs unique, CRLF line endings kept | CSV |
| Arabic summary: current counts sentence added; older figures marked historical | Arabic summary |

## 16. Correction log — Board ruling D-084 (PR with the PM, 2026-11-18)

| Change | Where |
|---|---|
| D-084 (1), applying D-082 (2): A-0451, A-0452, A-0454 (FR-072) and B-0728, B-0730 (FR-189) moved from class (c) to class (a): scope_status EXCLUDED; priority "EXCLUDED (access-control circumvention)"; implementation class "Restricted or infeasible"; release "Not scheduled"; fr_id cleared; android_feasibility "restricted or infeasible (access-control circumvention, §23; D-082, D-084)" (same as the master override); former priority, release and FR in the rationale. A plain reconnect after network loss (R-0039, A-0005) stays a feature | CSV; §2.1, §2.2, §2.3, §2.4, §4.8, §13 |
| D-084 (2), applying D-083 (1): N-052 DEFERRED (dedicated security, §25) in the pattern of N-058…N-067; was P3, R5+, FR-338 | CSV; §2.1, §2.2, §4.3, §12.7, §13 |
| D-084 (3): N-013 R5 → R2 (roadmap R2a; GIP C-5, Development_Roadmap §3.3); P3 and FR-313 unchanged | CSV; §2.2, §12.7, §13 |
| D-084 (4): R1a weak-evidence count corrected to the CSV `evidence_status` column: 17 rows (15 likely, 2 unverified), listed in §2.1 | §2.1, §12.2, §13 |
| Counts (Python `csv`): prioritised 2,615 → 2,609 (P3 99 → 98, P4 88 → 83); R2 648 → 649, R5 26 → 25, R5+ 64 → 63, legal review 20 → 15, not scheduled 248 → 254; FRs 381 active (FR-072 7 → 4 rows, FR-189 3 → 1, FR-338 10 → 9; FR-313 now R2); CSV 2,863 rows × 16 fields, IDs unique, CRLF kept, every P0–P4 row mapped to an FR. Rows changed: 7 | CSV |
