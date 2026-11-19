# Functional Requirements Specification — Download Module (fast track)

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (fast track D-075, download module only) |
| Owner role | PR (Deliverables_Map.md item 10) |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-093 (2026-11-19) applied (see "Correction log — Board ruling D-093" at the end): BD-06 safety-check fixes F-2, F-3, F-8, F-9, F-11…F-14 in 20 FR blocks; P0 R1a file-name containment criterion in FR-246 (D-093 (2)); single certificate rule in FR-273 and FR-141 (D-093 (1)); no FR added or removed (383 active). Earlier: Board ruling D-091 (2026-11-18) applied (see "Correction log — Board ruling D-091" at the end): 8 dossier proposals accepted as S-0100…S-0107 (7 prioritised and mapped to existing FRs, S-0107 EXCLUDED as class (a)); ODM-0859 moved FR-062 → FR-063 (P2, R3; XDM desktop evidence, no longer held); S-0014 and S-0021 held for legal review in FR-158 (class (c)); no new FR. Earlier: Board ruling D-088 (2026-11-18) applied (see "Correction log — Board ruling D-088" at the end): 99 accepted staging rows (S-0001…S-0099) prioritised and mapped (95 prioritised, 4 not); 14 aliases and R-0021 left their FRs; 6 split parents became umbrella headers; B-0579, C-0062, C-0206 P0 → P1 (T0 → T1 on evidence); C-0142 and C-0467 stay P0 by rule 8; 12 rows re-prioritised after their tier changed; FR-385…FR-387 new, FR-211 emptied. Earlier: Board ruling D-084 (2026-11-18) applied (see "Correction log — Board ruling D-084" at the end): five IP-reconnect rows EXCLUDED and refusal rules in FR-072 and FR-189; N-052 DEFERRED and removed from FR-338; FR-313 (N-013) moved to R2 (roadmap R2a). Correction round 3 (2026-11-18, PR): re-synced with the 2,738-row master of 18:34; D-077, D-078 (overnight decisions final), D-079 (1DM+ holds), Red Team objections, review conflicts C-1…C-18 and Phase 6 changes GIP C-1…C-17 applied as listed in "Correction log — correction round 3" at the end; NOT INDEPENDENTLY VERIFIED. Earlier: circumvention correction 2026-11-18 (Team P with the Chief Architect; see the correction log at the end and `07_FEASIBILITY/Circumvention_Exclusions.md`). Aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: test references re-aligned; decisions OD-1, OD-3, OD-6, OD-7, OD-8 applied, see `PROJECT_CONTROL/Overnight_Open_Decisions.md`). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15) |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, pending sponsor review) |
| Inputs used | Correction round 3: `/home/claude/out/baseline_master.csv` (2,738 rows, 18:34, SHA-256 210d5082…aa31be3); `00_GOVERNANCE/Decision_Log.md` D-077…D-079; `05_RED_TEAM/Red_Team_Report.md`; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (C-1…C-18), `Phase_8_10_Final_Check.md`; `06_INNOVATION/Global_Innovation_Proposal.md` §5, §7, §9 and `Prior_Art_Searches.md` §4, §6.4; `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` §5; `07_FEASIBILITY/Distribution_Options.md`, `Android_Feasibility_Report.md` §9. Earlier rounds: `Feature_Prioritization.csv` (re-synced in correction round 1); `/home/claude/out/baseline_master.csv` (2,727 rows, rebuilt 10:39, SHA-256 89b6f423…5991ab); `/home/claude/research/innovations.csv`; `/home/claude/out/build_plan.md` §5, §6, §7; `team8_user_needs.md`; Research_Standards §17, §18, §24; `/home/claude/project/SPIKES/SUMMARY.md` and each spike's RESULT.md (S2, S16, X2–X6); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` |
| Test references | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` — **Board ruling D-093 (2026-11-19): 1,151 cases (798 active, 49 HELD, 304 retired); 13 new cases TC-01139…TC-01151 (the §24 cases split per release, file-name containment, HTTPS trackers, storage location, private folders); TC-00266 and TC-00275 RETIRED (mis-mapped, BD-06 F-13). FRs citing at least one active case unchanged: P0 87 of 87, P1 157 of 201, P2 8 of 34, P3 8 of 38, P4 0 of 23; 260 of 383 active FRs cite an active case and 304 an active or HELD case.** **Board ruling D-091 (2026-11-18): 1,138 cases (787 active, 49 HELD, 302 retired); 1 new case TC-01138 for the new P1 row S-0102; ODM-0859 removed from TC-00122 and TC-00710. FRs citing at least one active case: P0 87 of 87, P1 157 of 201, P2 8 of 34, P3 8 of 38, P4 0 of 23; 260 of 383 active FRs cite an active case and 304 an active or HELD case.** **Board ruling D-088 (2026-11-18): 1,137 cases (786 active, 49 HELD, 302 retired); 20 new cases TC-01118…TC-01137 for the 17 newly P1 accepted rows and C-0062, C-0206, R-0078; 26 cases edited (rows moved, aliases, split children), TC-00921 retired with emptied FR-211. FRs citing at least one active case: P0 87 of 87, P1 157 of 201 (44 more cite only HELD cases), P2 8 of 34, P3 8 of 38, P4 0 of 23; 260 of 383 active FRs cite an active case and 304 an active or HELD case (304 of 381 before, same count). Every P0 or P1 row added or moved by D-088 is named in at least one active case (Python check; older rows are tested per FR criterion as before).** **correction round 3 (counted with Python, 2026-11-18): 1,116 cases TC-00001…TC-01116: 766 active (PLANNED), 49 HELD (every row they test is held under D-079), 301 RETIRED with a reason (7 retired this round, none deleted); 17 new cases TC-01100…TC-01116. FRs citing at least one active case: P0 87 of 87, P1 156 of 200 (44 more cite only HELD cases), P2 8 of 33, P3 8 of 39, P4 0 of 22; 303 of 381 active FRs cite cases. *Sync pass (2026-11-18, evening): 1,117 cases, 767 active — TC-01117 added for FR-324 (now P1); P1 157 of 201 with an active case (44 HELD-only), P3 8 of 38; 304 of 381 cite cases; NF-5 cases TC-00137 and TC-00074 upgraded. P2–P4 cases are deferred by D-083 (2). D-084 (2026-11-18): counts unchanged (1,117 cases; 767 active, 49 HELD, 301 retired; 304 of 381 FRs cite cases); no case tested only the five IP-reconnect rows, N-052 or N-013, so none was retired; TC-00570's NFR-LEG-03 review list extended to IP reconnect.* The per-criterion figures below are from the final-check sync and are not re-graded this round.** Final-check sync: (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1): 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run. Each FR cites only active cases that test one of its criteria; TC-01089…TC-01099 added to the test references of FR-001, FR-003, FR-006, FR-032, FR-048, FR-073, FR-082, FR-167, FR-177 and FR-232. Full status: `12_TESTING/Testing_QA_Plan.md`, "Test design status (correction round 2)" |
| Limits | Statements list the rows' own names; full behaviour is the baseline `description_en`. P0 criteria are written per FR and name the rows each criterion tests; P1 criteria are written per distinct behaviour of each FR; P2 and P4 groups keep provisional category-level criteria until scheduled. Spike numbers are workspace measurements on a Linux VM (JVM, localhost), not on Android (SPIKES/SUMMARY.md). Thresholds that depend on device measurement use PS- IDs |


> **Count note — Board ruling D-093 (2026-11-19):** FRs and prioritised rows unchanged (383 active FRs; 2,690 prioritised rows); test cases 1,151 (798 active, 49 held, 304 retired). The D-091 note below is history for the test figures.

> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

تحديث قرار المجلس D-093 ‏(19-11-2026): طبّقنا إصلاحات فحص السلامة BD-06: صار احتواء أسماء الملفات الواردة (Content-Disposition وقوائم ملفات التورنت وMetalink) معياراً من أولوية P0 في الإصدار R1a داخل FR-246 مع اختبار مانع للإصدار، وتوحّدت قاعدة أخطاء الشهادات (في R1a «السماح لهذا الخادم مرة واحدة» فقط، وفي R2 استثناء لكل موقع باختيار صريح يُظهر البصمة ويمكن حذفه)، وأُعيدت صياغة معايير لاحقة كانت تذكر حزماً وبيانات موقَّعة إلى صيغة D-083/D-085 (تطابق SHA-256 ونفس مفتاح التوقيع) مع تأجيل الباقي. عدد المتطلبات بلا تغيير (383)، وحالات الاختبار 1,151 (798 فعّالة).

تحديث قرار المجلس D-091 ‏(18-11-2026): الأرقام كما في 18-11-2026 (عدد حالات الاختبار الحالي 1,151 منها 798 فعّالة، بقرار D-093 أعلاه): 383 متطلباً فعّالاً (FR-001…FR-387؛ لا متطلب جديد)، تغطي 2,690 صفاً مرتَّباً (P0 ‏438، P1 ‏1,447، P2 ‏610، P3 ‏98، P4 ‏97)، و1,138 حالة اختبار (787 فعّالة). قُبلت ثمانية مقترحات من ملفات التدقيق المصحّحة (S-0100…S-0107)، ورُبطت السبعة المرتَّبة منها بمتطلبات قائمة، ولصف P1 الجديد (استثناء الشهادة لكل موقع) حالة اختبار؛ واستُبعد قالب User-Agent الذي يقلّد عميل مورّد بعينه (S-0107). وصار الصفان S-0014 وS-0021 بانتظار رأي المحامي، وانتقل ODM-0859 (اختيار ملفات التورنت) إلى P2 في R3 بعد أن صار دليله من XDM لسطح المكتب.

تحديث قرار المجلس D-088 ‏(18-11-2026): الأرقام الحالية: 383 متطلباً فعّالاً (FR-001…FR-387؛ الجديدة FR-385 وFR-386 وFR-387، وأُفرغ FR-211)، تغطي 2,683 صفاً مرتَّباً (P0 ‏438، P1 ‏1,447، P2 ‏604، P3 ‏98، P4 ‏96)، و1,137 حالة اختبار (786 فعّالة). دخلت 99 ميزة مقبولة من قائمة الانتظار إلى القائمة الرئيسية (S-0001…S-0099) ورُبطت كل ميزة مرتَّبة منها بمتطلب، ولكل صف جديد في P1 حالة اختبار. ونزلت ثلاث ميزات من P0 إلى P1 لأن الدليل أثبت أنها ليست في ADM (فتح الملف بالتطبيق المفضل، والنقر للتشغيل والإيقاف، ونمط Material)، وبقيت قنوات الإشعارات وقابلية الاستخدام بقارئ الشاشة في P0 بالقاعدة 8. الأرقام السابقة أدناه تاريخية.

تحديث المزامنة (مساء 18-11-2026): الأرقام الحالية: المتطلبات FR-001…FR-384 (381 فعّالة)، تغطي 2,609 صفوف مرتَّبة بعد قرار المجلس D-084 (كانت 2,615)، و1,117 حالة اختبار (767 فعّالة). بموجب D-084 استُبعدت خمسة صفوف لإعادة الاتصال بتغيير عنوان IP لتصفير حدود المستضيف وأُضيفت قاعدة رفض في FR-072 وFR-189، وأُجّل N-052 فخرج من FR-338، ونُقل FR-313 (بطاقة الالتزام N-013) إلى R2 (R2a). الأرقام 2,727 و2,756 و2,742 و2,615 أدناه تاريخية.

هذه الوثيقة تحوّل كل ميزة مرتَّبة إلى متطلب وظيفي له رقم، ونص، وأولوية، وأرقام الصفوف المصدر، ومعايير قبول، ومرجع اختبار. في جولة التصحيح الأولى بعد المراجعة المستقلة: أعدنا مزامنة الصفوف مع خط الأساس الحالي (2,727 صفاً)، وكتبنا معايير قبول خاصة بكل متطلب P0 تسمّي الصفوف التي يختبرها (330 معياراً)، ومعايير خاصة بكل سلوك في متطلبات P1 (264 معياراً) بدل القوالب المكررة، واستعملنا نتائج الـ spikes المقيسة (مراقب الحد الأدنى للسرعة ضد slow-loris، وقاعدة If-Range، واختبار تسرّب البروكسي، و burst قدره 0.1 ثانية لمحدِّد السرعة، وفحص بوابة الدخول قبل ETag). نقلنا الاستئناف بعد موت العملية وانقطاع الكهرباء إلى الإصدار الأول كأولوية P0 في متطلب جديد FR-348، وقسمنا كل متطلب كان يمتد على أكثر من إصدار. صار العدد 381 متطلباً تغطي 2,756 صفاً. بعد المواءمة (فريق المواءمة، 18-11-2026): كل متطلب يذكر فقط حالات الاختبار الفعّالة التي تختبر معاييره فعلاً؛ بعد جولة التصحيح الثانية (عُدّت بـ Python، مزامنة الفحص النهائي NF-1): 1,099 حالة اختبار، منها 805 فعّالة و294 متقاعدة (RETIRED) مع سبب؛ لكل معايير P0 الـ330 تصميم اختبار حقيقي (في عينة الفحص النهائي من 40 معياراً: 38 جيدة و2 جزئية)؛ ونحو 183 من متطلبات P1 الـ200 لها تصميم حقيقي، و13 لها مخطط OUTLINE فقط، و4 (FR-041 وFR-087 وFR-168 وFR-283) ليس لها إلا حالات facet عامة مشتركة؛ و81 متطلباً من P2–P4 بلا حالة اختبار (تأجيل يحتاج قبول صاحب المشروع الصريح)؛ ولم تُنفَّذ أي حالة بعد؛ الحالات القديمة غير المطابقة صارت RETIRED مع سبب ولم تُحذف. وقرارات الليلة (OD-1 إلى OD-4 و OD-6 إلى OD-8) وافق عليها صاحب المشروع في D-078، فصار كل موضع طُبّقت فيه يحمل «approved by the sponsor in D-078» مع البديل الذي حلّ محله؛ و OD-5 ما زال مفتوحاً حتى اختبارات الأجهزة.

تصحيح 18-11-2026 (الفريق P مع كبير المعماريين): استُبعدت 14 ميزة مرتَّبة لأنها تتجاوز ضوابط الوصول (ترويسة X-Forwarded-For مزيفة، تقليد بصمة TLS، انتحال هوية عميل التورنت، حل تحديات YouTube ورموز PO، حل الكابتشا آلياً أو بخدمات مدفوعة، فتح روابط المستضيفات عبر debrid، فك حاويات الروابط، نسخ بلا علامة مائية)، ومعها صفّا DRM ‏B-0428 وB-0429؛ فصار عدد الصفوف المرتَّبة 2,742. و21 صفاً تبقى في متطلباتها لكنها لا تُجدوَل قبل رأي مكتوب من المحامي. السجل الكامل في 07_FEASIBILITY/Circumvention_Exclusions.md.

تصحيح الجولة الثالثة (18-11-2026): أعدنا مزامنة المتطلبات مع خط الأساس الجديد (2,738 صفاً). نصوص الرسائل وأسماء الأذونات لم تعد متطلبات مستقلة بل نصوصاً ملحقة بمتطلبها الأصلي، والصفوف المكررة دُمجت، والصفوف التي مصدرها الوحيد نسخة 1DM+ المعاد تغليفها بقيت في متطلباتها لكنها معلّقة حتى التأكد منها على التطبيق الأصلي (D-079). قُسم الإصدار الأول إلى R1a (المحرك والاستئناف والالتقاط والطابور والإشعارات والتخزين) و R1b (التورنت والمتصفح والوسائط والنوافذ العائمة). أضفنا معايير لقرار عدم التسجيل لدى Google ‏(D-077): المُحدِّث لا يفشل بصمت إذا رفض النظام التحديث، وصفحة مساعدة للتثبيت. صارت قرارات الليل نهائية بقرار صاحب المشروع D-078. عدد المتطلبات الفعالة 381 (أضيفت ثلاثة وأُفرغت ثلاثة).

## 1. How to read this document

- **One FR per group.** For P0 and P1, each FR covers one subcategory of one category at one priority; subcategories with fewer than three rows at that priority are collected in "Other P0/P1 features of this category". P2 and P4 rows are grouped per category. Innovations: one FR each for the 21 signature and pulled-forward innovations, then grouped per angle.
- **One release per FR (new in correction round 1).** An FR whose rows fell in more than one release was split: the majority release keeps the original ID, each other release gets a new ID (FR-349 to FR-381) marked "Split from". FR-348 is new: resume after process death and power loss (P0, R1).
- **Statement.** "The download module shall provide…" followed by every row's feature name. The full behaviour of each row is its baseline `description_en` (and for innovations, `innovations.csv`), which is part of the requirement by reference.
- **Priority** is the priority of every row in the FR (an FR never mixes priorities). **Release** shows the R-phase from `Feature_Prioritization.csv`.
- **Acceptance criteria.** P0: each criterion starts with the row IDs it tests in brackets, and every P0 row is named in at least one criterion. P1: criteria test the FR's own behaviour (retry, integrity, resume, scheduling, proxy, and so on). P2 and P4 groups: provisional category-level criteria, labelled as such; row-level criteria are a condition for scheduling. Universal criteria U1–U4 below apply as stated in each FR. "100%" means every case in the named test set. Where a threshold depends on a measurement not yet made, the FR names the PS- standard instead of a number.
- **Spike references.** Measured results from `/home/claude/project/SPIKES/` are quoted where they set or justify a criterion. They come from a Linux VM, not a phone, and are evidence for the method, not device thresholds.
- **Every prioritised row maps to exactly one FR**; the mapping is the `fr_id` column of `Feature_Prioritization.csv` (2,690 of 2,690 prioritised rows mapped after Board ruling D-091 (2026-11-18), checked with Python; 2,683 after Board ruling D-088; 2,609 after Board ruling D-084; 2,615 after correction round 3; 2,742 after the circumvention correction; 2,756 before). Rows that are not features (UI copy, APK evidence annex, claims), duplicates, retired IDs and folded innovations have no FR; held rows (D-079) keep their FR and are marked in it.

## 2. Universal acceptance criteria

| ID | Criterion | Applies to |
|---|---|---|
| U1 | Row coverage: each listed row behaves as its baseline description says on the R1 reference devices (build plan §7.2: Pixel on AOSP, Samsung One UI, Xiaomi HyperOS; Huawei pending sponsor answer Q7). 100% of rows pass, or the row is entered in the exceptions register with a reason (build plan §5.3 exit 1 allows ≤ 5% of the ADM list there at R1) | All baseline FRs |
| U2 | Accessibility and RTL: every control the FR introduces has Arabic and English TalkBack labels; 0 unlabeled controls in Accessibility Scanner; 0 first-class RTL defects in the Arabic locale (NFR-A11Y-01..07, NFR-RTL-01..09) | All FRs with UI |
| U3 | No reliability regression: the kill/resume suite (PS-06) and the storage matrix still pass after the FR's rows are added | All FRs |
| U4 | ADM parity for T0 rows: on the same device, side by side with ADM 14.0.x, the function exists and is reachable in no more taps than in ADM, or the UI/UX Specification records why it differs | FRs with T0 rows |

## 3. Coverage

| Priority | FRs | Rows covered | Treatment |
|---|---|---|---|
| P0 | 87 | 438 (D-091; was 438 after D-088) | Individual subcategory FRs; row-named criteria; R1 split into R1a and R1b (FR-384 new); 1 held row (ODM-1347) and Android TV (R4); D-088: B-0579, C-0062, C-0206 → P1; C-0142, C-0467 kept by rule 8; D-091: unchanged |
| P1 | 201 | 1,447 (D-091; was 1,447 after D-088) | Individual subcategory FRs; behaviour-specific criteria; 676 rows held under D-079; N-003, N-006, N-008 now P1 (GIP C-1); N-111 now P1 (GIP C-2 narrow, D-083 (1); sync pass); D-088: 17 accepted rows + B-0579, C-0062, C-0206, R-0078 in; 12 tier-changed rows out to P2/P4, 14 aliases out; FR-385 new, FR-211 emptied; D-091: S-0102 in (FR-141); ODM-0859 out to P2 |
| P2 | 34 | 610 (D-091; was 604 after D-088) | Grouped per category (and release); provisional criteria until scheduled; D-088: 62 accepted rows; FR-386 new; D-091: 6 accepted rows + ODM-0859 in; S-0014, S-0021 held for legal review in FR-158 |
| P3 | 38 | 98 (D-091; was 98 after D-088) | Individual innovation FRs (FR-382, FR-383 new) + groups by angle with per-idea criteria (GIP C-8); N-052 DEFERRED (D-084 (2)), FR-313 in R2 (D-084 (3)); D-088: unchanged; D-091: unchanged |
| P4 | 23 | 97 (D-091; was 96 after D-088) | Grouped per category / angle; 5 IP-reconnect rows EXCLUDED (D-084 (1)); D-088: 14 accepted rows (incl. split children); FR-387 new; D-091: S-0104 in (FR-101) |
| **Total** | **383** (+4 emptied: FR-211, FR-277, FR-297, FR-304) | **2,690** | |

Circumvention correction (2026-11-18): 14 rows left the FRs as EXCLUDED (access-control circumvention) — P1 2, P2 9, P4 3; 21 rows stay in their FRs but are marked "legal review required before scheduling" (`07_FEASIBILITY/Circumvention_Exclusions.md`). Board ruling D-084 (2026-11-18) (1): 5 of those 21 (A-0451, A-0452, A-0454 in FR-072; B-0728, B-0730 in FR-189) moved to class (a) and left the FRs as EXCLUDED; 15 rows remain held for legal review; 19 rows have left FRs as access-control circumvention in all.

Correction round 3: 99 UI-copy rows, 22 APK-annex rows, 5 non-feature claims, 9 duplicate aliases, 5 retired IDs and 3 folded innovations also have no FR (Feature_Prioritization.md §12). Rows not prioritised (out of scope, deferred, blocked, excluded: 105 before this round, of which 16 are EXCLUDED as access-control or DRM circumvention since 2026-11-18) have no FR; they are listed with reasons in `Feature_Prioritization.md` §4. Test coverage (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1): 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run.

## 4. Cross-cutting functional requirements

These behaviours apply across categories. They are realised by the FRs in brackets and are stated here so they are not lost in the grouping.

| ID | Requirement | Realised by |
|---|---|---|
| X-1 | Every task has one state machine (queued, waiting with a reason, connecting, downloading, verifying, paused, failed with a reason, completed, completed-verified). Every waiting or failed state carries a machine-readable reason code and an Arabic/English plain-language text | A6 and A1 FRs; N-087 (FR for decision trace) |
| X-2 | All transfers (HTTP, FTP, torrent, media) share one queue, one scheduler and one byte ledger | A6, B6, A3 data-usage FRs; Team 8 need 5 |
| X-3 | Before starting any transfer, a pre-flight check confirms space (with temporary and merge overhead), filesystem limits and network rules | A1 allocation FR; C4 FRs; NFR-STO |
| X-4 | No feature writes bytes to the final file that were not validated as belonging to it (validator or overlap check) | FR-348 (A-0056), A1 link-refresh FRs; N-003 |
| X-5 | Every automatic action that spends data, battery or storage is visible and reversible from the task | B6, C2, C7 FRs |
| X-6 | Engine rules from the spikes (new in correction round 1): never interrupt a thread that writes the file (S2 defect 1); re-probe once on a length or total mismatch (defect 2); minimum-speed watchdog, not a silence timeout (defect 3); an engine-level body read timeout (defect 4); a streaming size probe (defect 5); If-Range on every resumed range (defect 6); proxy-leak test for every transport (defect 7); captive-portal classification before ETag logic (X5); limiter burst about 0.1 s per node (X4) | FR-001, FR-002, FR-003, FR-006, FR-011, FR-032, FR-037, FR-348 |
| X-7 | Byte accounting is crash-consistent and bounded, not "exact" after a hard kill (alignment decision OD-1) (overnight decision OD-1, approved by the sponsor in D-078; it replaced "exact" byte accounting): counters are committed in the same checkpoint transaction as segment offsets, so committed counts are never lost and no byte is counted twice; after a hard kill or power cut, the bytes received after the last checkpoint (at most one checkpoint interval of transfer per active connection; spike S2 measured a median of 0.80 s and p90 of 1.80 s of re-fetched transfer per kill on the VM) may be missing. Without a hard kill, the counted bytes equal the bytes received; against the device interface counter they agree within the PS-15 (a) tolerance. An optional reconciliation with the platform's per-app counters after a kill (rows marked "estimated") is decided after device test S10 |  A3 data-usage FRs; NFR-DATA-03 |
| X-8 | Access-control boundary (circumvention correction 2026-11-18; Research_Standards §8, §23; client_requirements §3, §7): the product never defeats an access control, DRM or authorisation. It never fabricates client-address headers (X-Forwarded-For), imitates another client's TLS fingerprint or peer ID, solves or outsources captchas or JavaScript anti-bot challenges, provisions proof-of-origin (PO) tokens, unlocks hoster links through debrid services, decrypts protected link containers, fetches variants a service withholds, or uses a DRM key. Kept with a boundary: standard User-Agent strings; the user's own login cookies and accounts; captchas and site checks shown to the user to solve by hand; clear-key AES-128 HLS with the key from the playlist's own key URI and no DRM signal (still referred to counsel with FR-149). Each row's class is in `07_FEASIBILITY/Circumvention_Exclusions.md` | Every FR; NFR-LEG-01, NFR-LEG-03 |

## 5. Index

| FR | Title | Priority | Rows | Release |
|---|---|---|---|---|
| FR-001 | Segmentation | P0 | 6 | R1a (6) |
| FR-002 | Connections | P0 | 4 | R1a (4) |
| FR-003 | Retry | P0 | 3 | R1a (3) |
| FR-004 | Integrity | P0 | 3 | R1a (3) |
| FR-005 | Error handling | P0 | 3 | R1a (3) |
| FR-006 | Other P0 features of this category | P0 | 13 | R1a (13) |
| FR-348 | Resume after process death and power loss | P0 | 5 | R1a (5) |
| FR-007 | Segmentation | P1 | 10 | R2 (10) |
| FR-008 | Connections | P1 | 7 | R2 (6); not scheduled until legal review (1: A-0034) |
| FR-009 | Resume | P1 | 8 | R2 (7); held pending DT-002 (D-079) (1) |
| FR-010 | Retry | P1 | 9 | R2 (9) |
| FR-011 | Timeouts | P1 | 3 | R2 (3) |
| FR-012 | Buffers and I/O | P1 | 4 | R2 (4) |
| FR-013 | Allocation | P1 | 3 | R2 (3) |
| FR-014 | Integrity | P1 | 5 | R2 (5) |
| FR-015 | Mirrors | P1 | 5 | R2 (5) |
| FR-016 | Speed limiting | P1 | 4 | R2 (4) |
| FR-017 | Quotas | P1 | 3 | R2 (3) |
| FR-018 | Error handling | P1 | 6 | R2 (6) |
| FR-019 | Link refresh | P1 | 2 | R2 (2) |
| FR-020 | Other P1 features of this category | P1 | 17 | R2 (12); held pending DT-002 (D-079) (5) |
| FR-021 | Grouped P2 requirements | P2 | 40 | R3 (40) |
| FR-349 | Grouped P2 requirements — R4 part | P2 | 2 | R4 (2) |
| FR-022 | Grouped P4 requirements | P4 | 2 | Unscheduled (2) |
| FR-023 | HTTP family | P0 | 1 | R1a (1) |
| FR-384 | HLS and DASH as download protocols — R1b part | P0 | 2 | R1b (2) |
| FR-024 | Other P0 features of this category | P0 | 1 | R1a (1) |
| FR-025 | HTTP family | P1 | 4 | R2 (4) |
| FR-026 | FTP family | P1 | 6 | R2 (6) |
| FR-027 | Metalink | P1 | 8 | R3 (8) |
| FR-028 | Other P1 features of this category | P1 | 3 | R3 (3) |
| FR-350 | Other P1 features of this category — R2 part | P1 | 2 | R2 (2) |
| FR-351 | Other P1 features of this category — R4 part | P1 | 1 | R4 (1) |
| FR-029 | Grouped P2 requirements | P2 | 30 | R3 (30) |
| FR-352 | Grouped P2 requirements — R4 part | P2 | 11 | R4 (11) |
| FR-030 | Grouped P4 requirements | P4 | 13 | Unscheduled (13) |
| FR-031 | Wi-Fi and mobile rules | P0 | 5 | R1a (5) |
| FR-032 | Proxy | P0 | 3 | R1a (3) |
| FR-033 | User-Agent | P0 | 4 | R1a (4) |
| FR-034 | Other P0 features of this category | P0 | 4 | R1a (4) |
| FR-035 | Wi-Fi and mobile rules | P1 | 5 | R2 (5) |
| FR-036 | Multi-network | P1 | 7 | R2 (7) |
| FR-037 | Proxy | P1 | 13 | R2 (10); held pending DT-002 (D-079) (3) |
| FR-038 | DNS | P1 | 6 | R2 (6) |
| FR-039 | TLS | P1 | 2 | R2 (2) |
| FR-040 | Cookies | P1 | 3 | R2 (3) |
| FR-041 | Authentication | P1 | 10 | R2 (10) |
| FR-042 | Data usage limit | P1 | 2 | held pending DT-002 (D-079) (2) |
| FR-043 | Other P1 features of this category | P1 | 9 | R2 (6); held pending DT-002 (D-079) (3) |
| FR-044 | Grouped P2 requirements | P2 | 20 | R3 (19); held pending DT-002 (D-079) (1) |
| FR-045 | Grouped P4 requirements | P4 | 3 | Unscheduled (3) |
| FR-046 | Sources and metadata | P0 | 3 | R1b (3) |
| FR-047 | Transport and connectivity | P0 | 6 | R1b (6) |
| FR-048 | Files and download control | P0 | 6 | R1b (6) |
| FR-049 | Seeding | P0 | 4 | R1b (4) |
| FR-050 | Settings and info | P0 | 4 | R1b (4) |
| FR-051 | Properties | P0 | 11 | R1b (11) |
| FR-052 | Settings | P0 | 3 | R1b (3) |
| FR-053 | Other P0 features of this category | P0 | 7 | R1b (7) |
| FR-054 | Sources and metadata | P1 | 6 | R2 (6) |
| FR-353 | Sources and metadata — R3 part | P1 | 1 | R3 (1) |
| FR-055 | Trackers | P1 | 7 | R2 (7) |
| FR-056 | Transport and connectivity | P1 | 5 | R2 (5) |
| FR-057 | Files and download control | P1 | 20 | R2 (20) |
| FR-354 | Files and download control — R3 part | P1 | 2 | R3 (2) |
| FR-058 | Queueing | P1 | 1 | R2 (1) |
| FR-059 | RSS | P1 | 3 | R3 (3) |
| FR-060 | Torrent settings | P1 | 13 | R2 (1); held pending DT-002 (D-079) (12) |
| FR-061 | Details | P1 | 12 | held pending DT-002 (D-079) (12) |
| FR-062 | Other P1 features of this category | P1 | 12 | R2 (7); held pending DT-002 (D-079) (5) |
| FR-355 | Other P1 features of this category — R3 part | P1 | 3 | R3 (3) |
| FR-063 | Grouped P2 requirements | P2 | 45 | R3 (45) |
| FR-064 | Grouped P4 requirements | P4 | 7 | Unscheduled (7) |
| FR-065 | Other P0 features of this category | P0 | 1 | R1a (1) |
| FR-066 | Cloud storage | P1 | 2 | R4 (2) |
| FR-067 | Remote control of other tools | P1 | 8 | R3 (8) |
| FR-068 | Served API and web UI | P1 | 11 | R3 (11) |
| FR-069 | Cross-device | P1 | 2 | R3 (2) |
| FR-356 | Cross-device — R4 part | P1 | 2 | R4 (2) |
| FR-070 | Other P1 features of this category | P1 | 4 | R3 (4) |
| FR-357 | Other P1 features of this category — R2 part | P1 | 1 | held pending DT-002 (D-079) (1) |
| FR-358 | Other P1 features of this category — R4 part | P1 | 1 | R4 (1) |
| FR-071 | Grouped P2 requirements | P2 | 27 | R4 (17); not scheduled until legal review (10: A-0449, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, S-0096, S-0098) |
| FR-359 | Grouped P2 requirements — R3 part | P2 | 28 | R3 (28) |
| FR-072 | Grouped P4 requirements | P4 | 6 | Unscheduled (6) |
| FR-073 | Concurrency | P0 | 7 | R1a (7) |
| FR-074 | Other P0 features of this category | P0 | 2 | R1a (2) |
| FR-075 | Concurrency | P1 | 6 | R2 (6) |
| FR-076 | Multiple queues | P1 | 5 | R2 (5) |
| FR-077 | Per-queue settings | P1 | 4 | R2 (4) |
| FR-078 | Ordering and priority | P1 | 4 | R2 (4) |
| FR-079 | Per-domain parts | P1 | 3 | held pending DT-002 (D-079) (3) |
| FR-080 | Other P1 features of this category | P1 | 4 | R2 (4) |
| FR-081 | Grouped P2 requirements | P2 | 20 | R3 (20) |
| FR-082 | Share and open-with | P0 | 8 | R1a (8) |
| FR-083 | Add-download dialog | P0 | 10 | R1a (10) |
| FR-084 | Import and export of link lists | P0 | 3 | R1a (3) |
| FR-085 | Other P0 features of this category | P0 | 6 | R1a (6) |
| FR-086 | Share and open-with | P1 | 17 | R2 (17) |
| FR-087 | Clipboard | P1 | 3 | R2 (3) |
| FR-088 | Desktop browser integration | P1 | 4 | R2 (4) |
| FR-089 | Add-download dialog | P1 | 12 | R2 (12) |
| FR-090 | Batch and pattern URLs | P1 | 3 | R2 (3) |
| FR-091 | Link grabber and crawler | P1 | 9 | R2 (9) |
| FR-092 | Intent API and deep links | P1 | 3 | R2 (3) |
| FR-093 | Add download (batch) | P1 | 3 | R2 (3) |
| FR-094 | Download editor | P1 | 12 | held pending DT-002 (D-079) (12) |
| FR-095 | Export links | P1 | 5 | held pending DT-002 (D-079) (5) |
| FR-096 | Batch download | P1 | 6 | held pending DT-002 (D-079) (6) |
| FR-097 | Import | P1 | 1 | held pending DT-002 (D-079) (1) |
| FR-098 | Thumbnails > Advanced | P1 | 3 | R2 (3) |
| FR-099 | Other P1 features of this category | P1 | 23 | R2 (14); held pending DT-002 (D-079) (9) |
| FR-100 | Grouped P2 requirements | P2 | 47 | R3 (47) |
| FR-360 | Grouped P2 requirements — R4 part | P2 | 1 | R4 (1) |
| FR-101 | Grouped P4 requirements | P4 | 14 | Unscheduled (14) |
| FR-102 | Settings | P0 | 8 | R1b (8) |
| FR-103 | Browser UI | P0 | 9 | R1b (9) |
| FR-104 | Tabs | P0 | 4 | R1b (4) |
| FR-105 | Bookmarks and history | P0 | 4 | R1b (4) |
| FR-106 | Download hooks | P0 | 3 | R1b (3) |
| FR-107 | Resource sniffer | P0 | 3 | R1b (3) |
| FR-108 | Ad blocking | P0 | 3 | R1b (3) |
| FR-109 | System integration | P0 | 3 | R1b (3) |
| FR-110 | Other P0 features of this category | P0 | 8 | R1b (8) |
| FR-111 | Tabs | P1 | 13 | R2 (8); held pending DT-002 (D-079) (5) |
| FR-112 | Bookmarks and history | P1 | 4 | R2 (4) |
| FR-113 | Download hooks | P1 | 3 | R2 (3) |
| FR-114 | Resource sniffer | P1 | 7 | R2 (7) |
| FR-115 | Privacy | P1 | 10 | R2 (10) |
| FR-116 | Ad blocking | P1 | 6 | R2 (6) |
| FR-117 | Passwords, cookies and login | P1 | 5 | R2 (5) |
| FR-118 | Site rules | P1 | 3 | R2 (3) |
| FR-119 | Reading and page tools | P1 | 7 | R2 (7) |
| FR-120 | Search and start page | P1 | 3 | R2 (3) |
| FR-121 | Toolbar and gestures | P1 | 3 | R2 (3) |
| FR-122 | General | P1 | 8 | held pending DT-002 (D-079) (8) |
| FR-123 | Bookmarks | P1 | 4 | held pending DT-002 (D-079) (4) |
| FR-124 | Display | P1 | 10 | held pending DT-002 (D-079) (10) |
| FR-125 | Browser privacy | P1 | 4 | held pending DT-002 (D-079) (4) |
| FR-126 | Accessibility | P1 | 8 | held pending DT-002 (D-079) (8) |
| FR-127 | Advanced | P1 | 16 | held pending DT-002 (D-079) (16) |
| FR-128 | Adblock | P1 | 65 | held pending DT-002 (D-079) (65) |
| FR-129 | Browser menu | P1 | 16 | held pending DT-002 (D-079) (16) |
| FR-130 | Saved pages | P1 | 6 | held pending DT-002 (D-079) (6) |
| FR-131 | History | P1 | 19 | held pending DT-002 (D-079) (19) |
| FR-132 | Hide element | P1 | 5 | held pending DT-002 (D-079) (5) |
| FR-133 | Page resources | P1 | 47 | held pending DT-002 (D-079) (47) |
| FR-134 | Site settings | P1 | 4 | held pending DT-002 (D-079) (4) |
| FR-135 | Text viewer | P1 | 4 | held pending DT-002 (D-079) (4) |
| FR-136 | Open in app | P1 | 13 | held pending DT-002 (D-079) (13) |
| FR-137 | Userscripts | P1 | 30 | held pending DT-002 (D-079) (30) |
| FR-138 | Reader | P1 | 5 | held pending DT-002 (D-079) (5) |
| FR-139 | Options (strings only) | P1 | 6 | held pending DT-002 (D-079) (6) |
| FR-140 | Engine | P1 | 3 | R2 (2); held pending DT-002 (D-079) (1) |
| FR-141 | Other P1 features of this category | P1 | 23 | R2 (11); held pending DT-002 (D-079) (12) |
| FR-142 | Grouped P2 requirements | P2 | 3 | R3 (2); held pending DT-002 (D-079) (1) |
| FR-143 | Other P0 features of this category | P0 | 3 | R1b (3) |
| FR-144 | Extraction engine | P1 | 9 | R4 (9) |
| FR-145 | Formats and quality | P1 | 12 | R4 (12) |
| FR-146 | Playlists and channels | P1 | 11 | R4 (11) |
| FR-147 | Workflow | P1 | 5 | R2 (5) |
| FR-148 | Subtitles | P1 | 5 | R4 (4); held pending DT-002 (D-079) (1) |
| FR-149 | Stream protocols | P1 | 9 | R2 (8); not scheduled until legal review (1: B-0358) |
| FR-361 | Stream protocols — R4 part | P1 | 1 | R4 (1) |
| FR-150 | Live streams | P1 | 3 | R2 (3) |
| FR-151 | Metadata | P1 | 5 | R4 (5) |
| FR-362 | Metadata — R2 part | P1 | 4 | R2 (4) |
| FR-152 | SponsorBlock | P1 | 4 | R4 (4) |
| FR-153 | Sniffer | P1 | 12 | held pending DT-002 (D-079) (12) |
| FR-154 | Browser media | P1 | 13 | held pending DT-002 (D-079) (13) |
| FR-155 | Stream | P1 | 2 | held pending DT-002 (D-079) (2) |
| FR-156 | Overlay player | P1 | 11 | held pending DT-002 (D-079) (11) |
| FR-363 | Overlay player — R4 part | P1 | 2 | held pending DT-002 (D-079) (2) |
| FR-157 | Other P1 features of this category | P1 | 5 | R2 (2); held pending DT-002 (D-079) (3); not scheduled until legal review (1: ODM-0974) |
| FR-364 | Other P1 features of this category — R4 part | P1 | 1 | R4 (1) |
| FR-158 | Grouped P2 requirements | P2 | 39 | R3 (36); not scheduled until legal review (3: B-0386, S-0014, S-0021) |
| FR-365 | Grouped P2 requirements — R4 part | P2 | 32 | R4 (31); not scheduled until legal review (1: B-0277) |
| FR-159 | Grouped P4 requirements | P4 | 10 | Unscheduled (10) |
| FR-160 | Site grabber | P1 | 1 | R3 (1) |
| FR-161 | Page saving | P1 | 2 | R2 (2) |
| FR-366 | Page saving — R4 part | P1 | 1 | R4 (1) |
| FR-162 | Grabber | P1 | 15 | held pending DT-002 (D-079) (15) |
| FR-163 | Other P1 features of this category | P1 | 4 | R2 (3); held pending DT-002 (D-079) (1) |
| FR-164 | Grouped P2 requirements | P2 | 56 | R3 (55); not scheduled until legal review (1: S-0012) |
| FR-367 | Grouped P2 requirements — R4 part | P2 | 7 | R4 (7) |
| FR-165 | Grouped P4 requirements | P4 | 5 | Unscheduled (5) |
| FR-166 | Checksums | P0 | 4 | R1a (4) |
| FR-167 | Other P0 features of this category | P0 | 4 | R1a (4) |
| FR-168 | Archive extraction | P1 | 6 | R3 (6) |
| FR-169 | Conversion | P1 | 3 | R2 (2); held pending DT-002 (D-079) (1) |
| FR-170 | Renaming | P1 | 4 | R2 (4) |
| FR-171 | Duplicates | P1 | 2 | R2 (2) |
| FR-368 | Duplicates — R3 part | P1 | 1 | R3 (1) |
| FR-172 | Player and viewer | P1 | 16 | R2 (16) |
| FR-173 | Move after finish | P1 | 3 | held pending DT-002 (D-079) (3) |
| FR-174 | Other P1 features of this category | P1 | 20 | R2 (15); held pending DT-002 (D-079) (5) |
| FR-175 | Grouped P2 requirements | P2 | 29 | R3 (29) |
| FR-176 | Grouped P4 requirements | P4 | 3 | Unscheduled (3) |
| FR-177 | Scheduler | P0 | 8 | R1a (8) |
| FR-178 | Conditions | P0 | 3 | R1a (3) |
| FR-179 | Actions after completion | P0 | 4 | R1a (4) |
| FR-180 | Other P0 features of this category | P0 | 1 | R1a (1) |
| FR-181 | Scheduler | P1 | 15 | R2 (7); held pending DT-002 (D-079) (8) |
| FR-182 | Extensions and plugins | P1 | 4 | R4 (4) |
| FR-183 | Other P1 features of this category | P1 | 8 | R2 (6); held pending DT-002 (D-079) (2) |
| FR-369 | Other P1 features of this category — R4 part | P1 | 2 | R4 (2) |
| FR-184 | Grouped P2 requirements | P2 | 24 | R3 (23); held pending DT-002 (D-079) (1) |
| FR-370 | Grouped P2 requirements — R4 part | P2 | 11 | R4 (11) |
| FR-185 | Grouped P4 requirements | P4 | 13 | Unscheduled (13) |
| FR-186 | Saved passwords | P1 | 3 | held pending DT-002 (D-079) (3) |
| FR-187 | Other P1 features of this category | P1 | 3 | R3 (2); held pending DT-002 (D-079) (1) |
| FR-188 | Grouped P2 requirements | P2 | 7 | R4 (6); not scheduled until legal review (1: B-0710) |
| FR-371 | Grouped P2 requirements — R3 part | P2 | 7 | R3 (7) |
| FR-189 | Grouped P4 requirements | P4 | 1 | Unscheduled (1) |
| FR-190 | Quick options | P0 | 3 | R1a (3) |
| FR-191 | Properties | P0 | 25 | R1a (25) |
| FR-192 | Lists and tabs | P0 | 6 | R1a (6) |
| FR-193 | Row content | P0 | 8 | R1a (8) |
| FR-194 | Filtering | P0 | 4 | R1a (4) |
| FR-195 | Multi-select | P0 | 3 | R1a (3) |
| FR-196 | Bulk actions | P0 | 3 | R1a (3) |
| FR-197 | Gestures | P0 | 3 | R1a (3) |
| FR-198 | Drawers and toolbars | P0 | 11 | R1a (11) |
| FR-199 | Context menu | P0 | 8 | R1a (8) |
| FR-200 | Editor | P0 | 13 | R1a (13) |
| FR-201 | Other P0 features of this category | P0 | 9 | R1a (9) |
| FR-202 | Lists and tabs | P1 | 6 | R2 (6) |
| FR-203 | Grouping | P1 | 3 | R2 (3) |
| FR-204 | Bulk actions | P1 | 3 | R2 (3) |
| FR-205 | Drawers and toolbars | P1 | 4 | R2 (4) |
| FR-206 | Properties | P1 | 5 | R2 (5) |
| FR-207 | Editor | P1 | 5 | R2 (5) |
| FR-208 | General | P1 | 11 | held pending DT-002 (D-079) (11) |
| FR-209 | Tabs | P1 | 3 | held pending DT-002 (D-079) (3) |
| FR-210 | Main menu | P1 | 9 | held pending DT-002 (D-079) (9) |
| FR-211 | Selection | — | 0 | none — emptied by Board ruling D-088 (2026-11-18) |
| FR-212 | Drawer filters | P1 | 5 | held pending DT-002 (D-079) (5) |
| FR-213 | List | P1 | 5 | held pending DT-002 (D-079) (5) |
| FR-214 | States | P1 | 16 | held pending DT-002 (D-079) (16) |
| FR-215 | Other P1 features of this category | P1 | 33 | R2 (25); held pending DT-002 (D-079) (8) |
| FR-216 | Grouped P2 requirements | P2 | 26 | R3 (26) |
| FR-217 | Service notification | P0 | 3 | R1a (3) |
| FR-218 | Command buttons | P0 | 2 | R1a (2) |
| FR-219 | Notification settings | P0 | 7 | R1a (7) |
| FR-220 | Sounds and vibration | P0 | 7 | R1a (7) |
| FR-221 | Overlay | P0 | 6 | R1b (6) |
| FR-222 | Other P0 features of this category | P0 | 10 | R1a (10) |
| FR-223 | Notification settings | P1 | 7 | R2 (7) |
| FR-224 | Notification content | P1 | 4 | R2 (4) |
| FR-225 | Sounds and vibration | P1 | 3 | R2 (3) |
| FR-226 | Completion dialogs | P1 | 3 | R2 (3) |
| FR-227 | Notifications | P1 | 12 | R2 (4); held pending DT-002 (D-079) (8) |
| FR-228 | Overlay window | P1 | 4 | held pending DT-002 (D-079) (4) |
| FR-229 | Other P1 features of this category | P1 | 12 | R2 (6); held pending DT-002 (D-079) (6) |
| FR-230 | Grouped P2 requirements | P2 | 9 | R3 (9) |
| FR-231 | Grouped P4 requirements | P4 | 1 | Unscheduled (1) |
| FR-232 | Themes | P0 | 4 | R1a (4) |
| FR-233 | Colours | P0 | 5 | R1a (5) |
| FR-234 | Languages | P0 | 3 | R1a (3) |
| FR-235 | Screen sizes | P0 | 3 | R1a (3) |
| FR-236 | Other P0 features of this category | P0 | 5 | R1a (5) |
| FR-237 | Themes | P1 | 14 | R2 (7); held pending DT-002 (D-079) (7) |
| FR-238 | Custom theme colours | P1 | 37 | held pending DT-002 (D-079) (37) |
| FR-239 | Other P1 features of this category | P1 | 13 | R2 (11); held pending DT-002 (D-079) (2) |
| FR-240 | Grouped P2 requirements | P2 | 7 | R3 (7) |
| FR-241 | Grouped P4 requirements | P4 | 1 | Unscheduled (1) |
| FR-242 | Save locations | P0 | 5 | R1a (5) |
| FR-243 | Categories | P0 | 4 | R1a (4) |
| FR-244 | SD card and external storage | P0 | 3 | R1a (3) |
| FR-245 | File operations | P0 | 3 | R1a (3) |
| FR-246 | Other P0 features of this category | P0 | 5 | R1a (5) |
| FR-247 | Save locations | P1 | 5 | R2 (5) |
| FR-248 | Categories | P1 | 4 | R2 (4) |
| FR-249 | SD card and external storage | P1 | 4 | R2 (4) |
| FR-250 | Naming | P1 | 4 | R2 (4) |
| FR-251 | Temporary files | P1 | 7 | R2 (7) |
| FR-252 | File operations | P1 | 7 | R2 (4); held pending DT-002 (D-079) (3) |
| FR-253 | Folder picker | P1 | 9 | held pending DT-002 (D-079) (9) |
| FR-254 | Download editor | P1 | 3 | held pending DT-002 (D-079) (3) |
| FR-255 | Other P1 features of this category | P1 | 18 | R2 (13); held pending DT-002 (D-079) (5) |
| FR-256 | Grouped P2 requirements | P2 | 10 | R3 (10) |
| FR-257 | Grouped P4 requirements | P4 | 2 | Unscheduled (2) |
| FR-258 | Backup | P0 | 3 | R1a (3) |
| FR-259 | Startup | P0 | 4 | R1a (4) |
| FR-260 | Exit behaviour | P0 | 3 | R1a (3) |
| FR-261 | Profiles | P0 | 3 | R1a (3) |
| FR-262 | Other P0 features of this category | P0 | 8 | R1a (8) |
| FR-263 | Settings structure | P1 | 5 | R2 (5) |
| FR-264 | Exit behaviour | P1 | 3 | R2 (3) |
| FR-265 | Backup | P1 | 14 | R2 (6); held pending DT-002 (D-079) (8) |
| FR-266 | Settings sections | P1 | 12 | held pending DT-002 (D-079) (12) |
| FR-267 | Other P1 features of this category | P1 | 18 | R2 (16); held pending DT-002 (D-079) (2) |
| FR-268 | Grouped P2 requirements | P2 | 3 | R3 (3) |
| FR-387 | Grouped P4 requirements | P4 | 1 | Unscheduled (1) |
| FR-269 | Permissions | P0 | 5 | R1a (5) |
| FR-270 | Other P0 features of this category | P0 | 5 | R1a (4); held pending DT-002 (D-079) (1) |
| FR-271 | Password vault | P1 | 4 | R2 (4) |
| FR-272 | Privacy | P1 | 4 | R2 (4) |
| FR-273 | Certificates | P1 | 3 | R2 (3) |
| FR-274 | Browser privacy | P1 | 3 | held pending DT-002 (D-079) (3) |
| FR-275 | Website permissions | P1 | 9 | held pending DT-002 (D-079) (9) |
| FR-276 | Password manager | P1 | 7 | held pending DT-002 (D-079) (7) |
| FR-277 | Permissions | — | 0 | none — FR emptied in Correction round 3 (2026-11-18); kept as a numbered record |
| FR-278 | Other P1 features of this category | P1 | 5 | R2 (3); held pending DT-002 (D-079) (2) |
| FR-279 | Grouped P2 requirements | P2 | 6 | R3 (6) |
| FR-280 | Error explanations | P0 | 3 | R1a (3) |
| FR-281 | Other P0 features of this category | P0 | 2 | R1a (2) |
| FR-282 | History | P1 | 4 | R2 (4) |
| FR-283 | Logs | P1 | 7 | R2 (7) |
| FR-284 | Debug export | P1 | 3 | R2 (3) |
| FR-285 | Help | P1 | 4 | held pending DT-002 (D-079) (4) |
| FR-286 | Userscripts | P1 | 6 | held pending DT-002 (D-079) (6) |
| FR-287 | Properties | P1 | 9 | held pending DT-002 (D-079) (9) |
| FR-288 | Errors | P1 | 1 | held pending DT-002 (D-079) (1) |
| FR-289 | Other P1 features of this category | P1 | 8 | R2 (7); held pending DT-002 (D-079) (1) |
| FR-290 | Grouped P2 requirements | P2 | 7 | R3 (7) |
| FR-372 | Grouped P2 requirements — R4 part | P2 | 2 | R4 (2) |
| FR-291 | Grouped P4 requirements | P4 | 2 | Unscheduled (2) |
| FR-292 | Link handling | P0 | 4 | R1a (4) |
| FR-293 | Intent API | P0 | 5 | R1a (5) |
| FR-294 | Other P0 features of this category | P0 | 8 | R1a (8) |
| FR-373 | Android TV interface (R4 part, split from FR-294) | P0 | 1 | R4 (1) |
| FR-295 | Link handling | P1 | 4 | R2 (4) |
| FR-296 | Intent API | P1 | 5 | R2 (5) |
| FR-297 | Permissions | — | 0 | none — FR emptied in Correction round 3 (2026-11-18); kept as a numbered record |
| FR-298 | System download service | P1 | 6 | R2 (6) |
| FR-299 | Other P1 features of this category | P1 | 12 | R2 (7); held pending DT-002 (D-079) (5) |
| FR-300 | Grouped P2 requirements | P2 | 12 | R3 (12) |
| FR-301 | Grouped P4 requirements | P4 | 2 | Unscheduled (2) |
| FR-302 | Distribution | P0 | 3 | R1a (3) |
| FR-303 | Distribution | P1 | 4 | R2 (4) |
| FR-304 | Other P1 features of this category | — | 0 | none — FR emptied in Correction round 3 (2026-11-18); kept as a numbered record |
| FR-386 | Grouped P2 requirements | P2 | 1 | R3 (1) |
| FR-305 | Other P1 features of this category | P1 | 3 | R2 (3) |
| FR-306 | Grouped P2 requirements | P2 | 19 | R3 (19) |
| FR-307 | Grouped P4 requirements | P4 | 6 | Unscheduled (6) |
| FR-308 | Grouped P2 requirements | P2 | 15 | R4 (15) |
| FR-309 | Grouped P4 requirements | P4 | 1 | Unscheduled (1) |
| FR-385 | Other P1 features of this category | P1 | 1 | R4 (1) |
| FR-310 | Other P1 features of this category | P1 | 1 | R4 (1) |
| FR-311 | Grouped P2 requirements | P2 | 7 | R4 (7) |
| FR-312 | Grouped P4 requirements | P4 | 1 | Unscheduled (1) |
| FR-313 | Commit card: cost, time and risk before download (N-013) | P3 | 1 | R2 (1) |
| FR-314 | Use-it-before-it-expires planner (N-016) | P3 | 1 | R5 (1) |
| FR-315 | Bundle ledger with expiry and voucher types (N-015) | P3 | 1 | R5 (1) |
| FR-316 | Visit mode: fill a limited-time connection (N-021) | P3 | 1 | R5 (1) |
| FR-317 | Link-expiry clock and expiry-aware queue (N-001) | P3 | 1 | R5 (1) |
| FR-318 | Self-healing block ledger for power cuts (N-004) | P3 | 1 | R1a (1) |
| FR-319 | Survival self-test and kill forensics (N-008) | P1 | 1 | R1a (1) |
| FR-320 | Decision trace: a 'why?' on everything (N-087) | P3 | 1 | R5 (1) |
| FR-321 | Built-in offline sharing with resume and verification (N-028) | P3 | 1 | R5 (1) |
| FR-322 | Sneakernet shopping list (N-029) | P3 | 1 | R5 (1) |
| FR-323 | Offline app and engine updates phone to phone (N-106) | P3 | 1 | R5 (1) |
| FR-324 | Genuine-copy verifier (N-111) | P1 | 1 | R2 (1) |
| FR-325 | Provenance record for every file (N-061) | P3 | 1 | R5 (1) |
| FR-326 | Family profiles with an approval queue (N-064) | P3 | 1 | R5+ (1) |
| FR-327 | Verified resume by overlap and sampling (N-003) | P1 | 1 | R1a (1) |
| FR-328 | Trickle mode for very slow links (N-006) | P1 | 1 | R1a (1) |
| FR-329 | Arabic-first interface engineering (N-084) | P3 | 1 | R1a (1) |
| FR-330 | Screen-reader-complete experience (N-085) | P3 | 1 | R1a (1) |
| FR-331 | Simple and expert modes with bundled searchable Arabic help (N-086) | P3 | 1 | R1a (1) |
| FR-332 | Re-capture recipe for expired links (N-002) | P3 | 1 | R2 (1) |
| FR-333 | Voucher and captive-network guard (N-007) | P3 | 1 | R2 (1) |
| FR-334 | Grouped P3 innovations: 01 Reliability & recovery | P3 | 4 | R5+ (4) |
| FR-374 | Grouped P3 innovations: 01 Reliability & recovery — R5 part | P3 | 1 | R5 (1) |
| FR-335 | Grouped P3 innovations: 02 Data cost & weak networks | P3 | 8 | R5 (8) |
| FR-382 | Waste meter and true on-wire cost (N-022) | P3 | 1 | R2 (1) |
| FR-375 | Grouped P3 innovations: 02 Data cost & weak networks — R5+ part | P3 | 6 | R5+ (6) |
| FR-336 | Grouped P4 innovations: 02 Data cost & weak networks | P4 | 1 | Unscheduled (1) |
| FR-337 | Grouped P3 innovations: 03 Intelligence (on-device) | P3 | 9 | R5+ (9) |
| FR-376 | Grouped P3 innovations: 03 Intelligence (on-device) — R5 part | P3 | 1 | R5 (1) |
| FR-338 | Grouped P3 innovations: 04 Universality & plugins | P3 | 9 | R5+ (9) |
| FR-339 | Grouped P3 innovations: 05 Trust & safety | P3 | 2 | R5 (2) |
| FR-377 | Grouped P3 innovations: 05 Trust & safety — R5+ part | P3 | 2 | R5+ (2) |
| FR-340 | Grouped P3 innovations: 06 Multi-device & remote | P3 | 6 | R5+ (6) |
| FR-378 | Grouped P3 innovations: 06 Multi-device & remote — R5 part | P3 | 1 | R5 (1) |
| FR-341 | Grouped P4 innovations: 06 Multi-device & remote | P4 | 1 | Unscheduled (1) |
| FR-342 | Grouped P3 innovations: 07 Organisation & lifecycle | P3 | 8 | R5+ (8) |
| FR-343 | Grouped P3 innovations: 08 UX & accessibility | P3 | 5 | R5+ (5) |
| FR-379 | Grouped P3 innovations: 08 UX & accessibility — R5 part | P3 | 2 | R5 (2) |
| FR-344 | Grouped P3 innovations: 09 Developer & power-user surface | P3 | 6 | R5+ (6) |
| FR-345 | Grouped P3 innovations: 10 Energy & device health | P3 | 4 | R5+ (4) |
| FR-380 | Grouped P3 innovations: 10 Energy & device health — R5 part | P3 | 1 | R2 (1) |
| FR-346 | Grouped P3 innovations: 11 Community & distribution | P3 | 3 | R5+ (3) |
| FR-383 | Delta updates for the app itself (N-107) | P3 | 1 | R3 (1) |
| FR-381 | Grouped P3 innovations: 11 Community & distribution — R5 part | P3 | 1 | R5 (1) |
| FR-347 | Grouped P4 innovations: 11 Community & distribution | P4 | 1 | Unscheduled (1) |

## 6. Requirements

### Category: A1 Download engine

#### FR-001 — Segmentation

- **Statement:** The download module shall provide these capabilities of "Segmentation" in A1 Download engine: Multi-part segmented download; Global maximum parts/threads setting; Per-download thread count; Minimum segment size guard; Part assembly (merge) at completion; Smart download toggle. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 6 · **Release:** R1a (6)
- **Source row IDs:** A-0001, A-0002, A-0003, A-0006, A-0012, A-0016 (Correction round 3 (2026-11-18) removed: A-0018 — not a feature (RT-OBJ-007); A-0019 — not a feature (RT-OBJ-007))
- **Acceptance criteria:**
  - [A-0001, A-0012] A file fetched with 1, 4, 16 and 32 segments from the fault-injection rig (fault mix of spike S2) is byte-identical to the source (SHA-256) in 100% of runs; where parts are joined at completion, the join is verified by the same hash.
  - [A-0002, A-0003] The global maximum and the per-download segment count are honoured: on an HTTP/1.1 origin the number of concurrent TCP connections sampled every 50 ms (S16 method) never exceeds the configured value and reaches it when the file is large enough. On an HTTP/2 origin each segment gets its own connection, or the task records that the origin multiplexed and shows the real connection count (S16: a shared HTTP/2 client put 4 segments on 1 connection, 3.85 MB/s, vs 13.08 MB/s with one client per segment).
  - [A-0006] No segment smaller than the configured minimum is created: a file below twice the minimum is fetched with one connection, verified in the task log.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows. (Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: A-0012 is now T2 — ADM evidence is two old third-party articles, class D Low — and stays P0 by Feature_Prioritization.md rule 8 because Download_Engine_Specification ES-02.5 needs the hash-checked join where the back-end has no positional write; U4 does not apply to A-0012.)
  - [A-0016] (review C-11; Download_Engine_Specification ES-02.2, P-1) 'Classic' (fixed equal split) and 'Smart' reproduce ADM's behaviour as observed in device test DT-001; what ADM's Smart does is UNKNOWN (ADM's tip recommends it for servers that limit multi-threading or refuse resume, which reads like a compatibility mode). The engine's dynamic splitting runs behind both: on the rig profile with unequal per-connection speeds it completes faster than fixed splitting (S16: 7.15 s vs 26.44 s at 8 connections), and on equal-speed links it is not slower than fixed by more than the margin fixed after S18 (S16: 1.2–6.5%).
  - (Correction round 3 (2026-11-18)) Criteria reworded from the review C-items or D-077 (old text begins): - [A-0016] With Smart (dynamic) splitting on, a fast connect.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [A-0018] The mobile-network profile (2G/3G/4G) applies its | - [A-0019] The 'social-network / file-host accelerator' clai.
- **Test reference:** TC-00001, TC-00002, TC-00004, TC-00618, TC-00619, TC-01089, TC-01101 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00620, TC-00621 (retired or moved); added TC-01101.

#### FR-002 — Connections

- **Statement:** The download module shall provide these capabilities of "Connections" in A1 Download engine: Per-server connection exceptions table; Per-host rule set (threads, speed, credentials, UA); Per-download "Downloading" options in Editor; Fetch size and name before start.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** A-0026, A-0027, A-0028, A-0035
- **Acceptance criteria:**
  - [A-0026, A-0027] A per-host rule (wildcard host, thread count, speed cap, credentials, User-Agent) is applied automatically to a new download from a matching host and not to a non-matching host: the request headers, connection count and rate observed at the test server equal the rule's values in 100% of the fixture cases.
  - [A-0028] Per-download 'Downloading' options set in the editor override the global and per-host values for that task only; other tasks keep their values.
  - [A-0035] 'Fetch size and name before start' fills size and a cleaned name before the user confirms; the probe streams and stops after the headers: against a server that ignores Range, the probe reads no more than the header block plus one buffer and app memory does not grow with file size (spike S2 defect 5, TC-00606).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00008, TC-00606, TC-00622, TC-00623 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-003 — Retry

- **Statement:** The download module shall provide these capabilities of "Retry" in A1 Download engine: Automatic retry on failure; Maximum retries setting; "Too many errors" stop condition.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** A-0064, A-0065, A-0075
- **Acceptance criteria:**
  - [A-0064] After a mid-body cut, a 429 or 503 with Retry-After, a wrong Content-Length or a spurious 416 on the rig, the task retries automatically and finishes with a SHA-256 match; the wait before the retry respects Retry-After when it is given.
  - [A-0065] The maximum-retries value is honoured exactly: with N set and a permanently failing server, exactly N retries are seen at the server, then the task goes to 'failed' with its reason code; 0 disables retries.
  - [A-0075] 'Too many errors' stops the task when the error count passes the limit and shows the last cause; a task whose server changes the file length and ignores If-Range does not loop: the engine re-probes once and restarts or asks, and never retries the same range endlessly (spike S2 defect 2, TC-00603).
  - [A-0064, A-0075] Re-check before build: both rows have evidence 'likely'; ADM's defaults (128 errors, pause between errors) are confirmed on the R0 device inventory.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (A-0064, A-0075) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [A-0064, A-0065] (review C-10; Download_Engine_Specification P-3) With default settings the task never gives up sooner than ADM on an intermittent link: against a rig server that fails every attempt, the default budget keeps retrying for at least the ADM default persistence of 128 errors × 16 s ≈ 34 min before 'failed'; a user-set maximum still applies exactly.
- **Test reference:** TC-00012, TC-00603, TC-00624, TC-00625, TC-00626, TC-01090, TC-01100 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01100.

#### FR-004 — Integrity

- **Statement:** The download module shall provide these capabilities of "Integrity" in A1 Download engine: Checksum option in Editor; Hash of finished file (MD5 / SHA-1 / SHA-256); Expected-hash verification per download.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** A-0093, A-0094, A-0095
- **Acceptance criteria:**
  - [A-0093, A-0094] MD5, SHA-1 and SHA-256 of a finished file equal the output of a reference tool on 100% of the fixture files, including one larger than 4 GiB.
  - [A-0095, A-0093] With an expected hash entered (editor or add dialog), a matching file is marked 'completed-verified' and a corrupted fixture is marked 'failed verification', never 'completed'; the hash field rejects a value of the wrong length or with non-hex characters.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (Board ruling D-093 (2026-11-19), BD-06 F-13: "Authentication compatibility" removed — no authentication behaviour in these rows.) (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00016, TC-00627, TC-00628, TC-00265, TC-00267, TC-00268, TC-00845 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00265, TC-00266, TC-00267, TC-00268, TC-00845. (Board ruling D-093 (2026-11-19)): dropped TC-00266 (safe-extraction suite, mis-mapped; RETIRED, BD-06 F-13).

#### FR-005 — Error handling

- **Statement:** The download module shall provide these capabilities of "Error handling" in A1 Download engine: Redirect handling (incl. 307/308); Duplicate link policy; File-exists conflict policy.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** A-0134, A-0136, A-0148
- **Acceptance criteria:**
  - [A-0134] Redirects 301, 302, 303, 307 and 308 are followed with the right method and body (307/308 keep the method); a redirect loop stops after the configured limit with the 'redirect error' message; an HTTPS→HTTP redirect is flagged, not followed silently (NFR-SAF-02).
  - [A-0136] Adding a link that is already in the list opens the duplicate-link choice (skip, add again, update link, show existing); the chosen action is applied and 'remember' keeps it for later adds.
  - [A-0148] When the target file exists, the configured policy (ask, rename with a numbered suffix, overwrite, skip) is applied; rename never overwrites another existing file, verified on a folder that already holds name, name(1) and name(2).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00020, TC-00629, TC-00630, TC-00631 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-006 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in A1 Download engine: Large-file support (over 2 GB / 4 GB); Background downloading service; Pause / resume / restart; Auto-resume after errors or connection loss; Pre-allocation ("create empty file"); FAT32 4 GB limit error; Global speed limit, changeable live; Per-download speed limit; Auto-cancel large downloads; Refresh download address through the browser; Manual URL replacement on an existing download; Settings > Downloading: Multi-Threading; Lowest-speed limit (stall watchdog).
- **Priority:** P0 · **Rows:** 13 · **Release:** R1a (13)
- **Source row IDs:** A-0039, A-0040, A-0046, A-0047, A-0085, A-0091, A-0112, A-0114, A-0129, A-0142, A-0143, ADM-0196, A-0078
- **Acceptance criteria:**
  - [A-0039] Files larger than 4 GiB complete with a SHA-256 match on internal storage and exFAT; offsets above 2^32 are correct (fixture 4.5 GB).
  - [A-0091] A file larger than 4 GiB targeted at a FAT32 volume is refused before the first byte with the FAT32 message and a suggested fix; no partial file is left.
  - [A-0040] Downloads continue with the app swiped from Recents and the screen off; the user-visible job or foreground-service notification is present for the whole transfer (S6–S8 device runs).
  - [A-0046] Pause stops all segments within 1 s and resume continues from the journalled offsets with no byte re-fetched beyond the last checkpoint; restart deletes the partial data and starts from zero after confirmation. Pausing never interrupts a thread that is writing the file (spike S2 defect 1, TC-00602).
  - [A-0047] With Auto-resume on, a task paused by network loss restarts by itself within the PS-13 time after a validated network returns, under the active network rules.
  - [A-0078] The stall watchdog is a minimum-speed watchdog, not a silence timeout: a connection that delivers less than the configured floor over the window is dropped and its range re-assigned. On the rig's slow-loris fault (1 byte every 2 s) the connection is dropped within the window (spike S2 defect 3: a silence-only watchdog took 41 s instead of about 6 s; the spike's floor was 4 KiB/s over 3 s), TC-00604.
  - [A-0085] With pre-allocation on, the full size is reserved before transfer where the filesystem supports it (fallocate or StorageManager allocateBytes), so 'disk full' cannot appear mid-download; where it is not supported, the app falls back to a free-space check with a margin and says so (spike X3: fallocate reserved 4 GiB in 0.009 s, zero-fill took 6.195 s).
  - [A-0112, A-0114] Global and per-download speed limits hold within the PS-14 tolerance; changing the global limit while downloads run takes effect within 1 s without restarting segments. The per-node burst is about 0.1 s of rate: with a 1 s burst a download ran 9.4% over its cap after a sibling stopped (spike X4); the product test repeats that case and must stay within tolerance.
  - [ADM-0196] (review C-11) The Multi-Threading setting 'Classic / Smart' is offered with ADM's labels; each mode reproduces ADM's behaviour as observed in DT-001, with the engine's dynamic splitting behind both (FR-001 criterion [A-0016]).
  - [A-0129] Above the user's size threshold on mobile data, a new download is not started (or is stopped) and the user is told why; on Wi-Fi the same download starts.
  - [A-0142, A-0143] Refreshing the address (through the browser or by entering a new URL) keeps the downloaded bytes only if the new link serves the same resource: same length and a matching validator, or, without a validator, an overlap check of already-written bytes (N-003). A link to a different file is refused and the partial data is kept.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - (Correction round 3 (2026-11-18)) Criteria reworded from the review C-items or D-077 (old text begins): - [ADM-0196] The Multi-Threading setting 'Classic / Smart' s.
- **Test reference:** TC-00024, TC-00602, TC-00604, TC-00632, TC-00633, TC-00634, TC-00635, TC-00636, TC-00637, TC-00638, TC-00639, TC-00640, TC-01091, TC-00195, TC-00418, TC-00419, TC-00777, TC-00981, TC-01101 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00195, TC-00418, TC-00419, TC-00777, TC-00981, TC-01101.

#### FR-348 — Resume after process death and power loss

- **Statement:** The download module shall provide these capabilities of "Resume after process death and power loss" in A1 Download engine: Auto-resume after process death / crash; Resume after shutdown or power failure with frequent checkpoints; Control-file auto-save interval; Validator checks on resume (ETag / size change); Session save and restore.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** A-0048, A-0049, A-0050, A-0056, A-0061
- **Acceptance criteria:**
  - [A-0048] After kill -9 at a random byte offset (and after Android stops the process), every running task resumes without user action at the next process start, from its journalled offsets: 100% SHA-256 match in 10,000 random kill/resume cycles on the rig (PS-06; the server part of spike S2 measured 1,306 kills over 55 jobs with 55 of 55 matches).
  - [A-0049] After a power cut (device test, S2 device part), no file is ever silently corrupted: 0 corrupted files in 200 power cuts on 3 devices, every task resumes from data that was fdatasync'ed before its offset was journalled (order: write → fdatasync → journal; NFR-REL-02).
  - [A-0050] The checkpoint interval is configurable with a default of 2 s; the data re-fetched after a hard kill stays within PS-07 (S2 measured a median of 0.80 s and p90 of 1.80 s of transfer re-fetched per kill, and no measurable throughput cost for a 2 s checkpoint on the VM).
  - [A-0056] Every resumed range carries If-Range with the stored strong validator (ETag or Last-Modified). A 206 continues; a 200 with the expected binary type means the resource changed: the task restarts from zero or asks, and never mixes versions (spike S2: without If-Range one of two content-change runs produced a mixed file). A 200 with an HTML content type, or HTML magic bytes, for a non-HTML resource is classified as a captive-portal suspect before any ETag logic: nothing is written and nothing restarts (spike X5: 22 injected login pages over 10 downloads, 10 of 10 files intact). A length change with an ignored If-Range leads to one re-probe, not a retry loop (S2 defect 2).
  - [A-0061] The queue itself survives process death: task list, order, states, per-task settings and schedules after a kill are identical to the state at the last checkpoint (field-by-field comparison), and tasks the user had paused stay paused.
  - [A-0048, A-0049] Every system-initiated stop is detected at the next launch (ApplicationExitInfo) and explained on the task ('stopped by Android, resumed automatically'), NFR-REL-07.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00505, TC-00607, TC-01062, TC-01063, TC-01064, TC-01065, TC-01066 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-007 — Segmentation

- **Statement:** The download module shall provide these capabilities of "Segmentation" in A1 Download engine: Dynamic file segmentation; Total split count per file (--split); Piece length boundary for HTTP/FTP; Segment selection algorithm; Sequential (in-order) download for preview; Direct-to-final-file writing (no merge step); Merge parts on phone storage / force phone storage; Advanced download method (extra queued parts); Turbo mode; Adaptive segmentation from probe and bandwidth.
- **Priority:** P1 · **Rows:** 10 · **Release:** R2 (10)
- **Source row IDs:** A-0004, A-0007, A-0008, A-0009, A-0010, A-0011, A-0013, A-0015, A-0017, A-0021
- **Acceptance criteria:**
  - Segmentation behaviour: with dynamic splitting, adaptive segmentation and the 'extra queued parts' / turbo modes, a fast connection takes over the remaining range of a slow one; on the rig profile with unequal connection speeds completion is faster than fixed splitting (S16: 7.15 s vs 26.44 s at 8 connections) and never more than the PS-01 margin slower on equal links (S16: +1.2–6.5%).
  - Split count, piece-length boundary and segment-selection settings produce exactly the segment layout configured (task log of ranges); sequential mode delivers bytes in order within the read-ahead window so a media file opens before completion.
  - Direct-to-final-file writing and 'merge on phone storage' both end with a SHA-256 match; with direct writing no merge step runs (no temporary part files after completion).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0021) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00641 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-008 — Connections

- **Statement:** The download module shall provide these capabilities of "Connections" in A1 Download engine: Max connections per server; Live change of connection limit on a running download; Range fallback for servers without ranges or unknown size; Fixed-size HTTP chunk requests against throttling; Throttle detection and re-extraction [legal review required before scheduling]; Dry run (existence check only); HEAD for first request.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (6); not scheduled until legal review (1: A-0034)
- **Source row IDs:** A-0025, A-0030, A-0031, A-0033, A-0034, A-0036, A-0037
- **Acceptance criteria:**
  - Max connections per server is never exceeded (connections sampled every 50 ms, S16 method) and a live change applies to the running task within 1 s without restarting segments.
  - Against a server without Range or without a size, the task falls back to one connection and completes; fixed-size chunk requests against a throttling server keep each request at the set size (server log).
  - Dry run makes no body request beyond headers; 'HEAD for first request' sends HEAD first and falls back to GET when HEAD is refused (405/501). Throttle detection on the rig's per-connection cap triggers re-extraction once, not in a loop (A-0034: legal review required before scheduling, because on YouTube the throttled rate signals an unsolved challenge; generic link refresh is unaffected). Boundary (A-0033): fixed-size chunks are standard Range requests and never override 429/503 or Retry-After.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00642 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-009 — Resume

- **Statement:** The download module shall provide these capabilities of "Resume" in A1 Download engine: Continue a partial file started by another tool; Always-resume and max resume-failure tries; Allow overwrite / remove control file; Allow piece-length change; Conditional GET (only if newer); Re-download if the file changed ("check for update"); Session list backups; Auto restart non resumable links.
- **Priority:** P1 · **Rows:** 8 · **Release:** R2 (7); held pending DT-002 (D-079) (1)
- **Source row IDs:** A-0051, A-0052, A-0053, A-0054, A-0057, A-0058, A-0062, ODM-0140
- **Acceptance criteria:**
  - Resume options: a partial file started by another tool is continued only after its existing bytes are validated (validator or overlap check, N-003); otherwise the user is asked to restart.
  - Always-resume and maximum resume-failure tries: after N failed resume attempts the task restarts from zero or stops, as set, and never loops; removing or overwriting the control file restarts cleanly with no stale offsets.
  - Conditional GET and 'check for update' re-download only when the server reports a newer resource (304 leads to no transfer); non-resumable links restart from zero automatically only when the user enabled it; session list backups restore the session after the main session file is deleted.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0140 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00643 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-010 — Retry

- **Statement:** The download module shall provide these capabilities of "Retry" in A1 Download engine: Unlimited retries with custom delay; Always retry (even unrecoverable errors); Retry wait with HTTP 503 retry; Max file-not-found count; Per-download retry flag; Retry all failed / restart failed; Separate retry counters and backoff functions; Retry classification switches (connection refused, chosen HTTP codes, host errors) with linear back-off cap; Jittered exponential back-off (full or decorrelated jitter). (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 9 · **Release:** R2 (9)
- **Source row IDs:** A-0066, A-0067, A-0068, A-0069, A-0072, A-0073, A-0074, R-0009, R-0041 (Correction round 3 (2026-11-18) removed: A-0070 — moved to FR-021 (P2, R3))
- **Acceptance criteria:**
  - Retry policy per error class: for each rig fault class (connection refused, chosen HTTP codes, host errors, 503 with Retry-After, file not found) the number of retries and the waits seen at the server equal the configured counters, delays and back-off function; Retry-After overrides the computed wait.
  - Jittered exponential back-off: over 1,000 simulated retries the waits stay within the configured cap and are spread (full or decorrelated jitter), not synchronised across tasks.
  - 'Retry all failed' restarts exactly the failed tasks; the per-download retry flag overrides the global setting; 'always retry' still never retries a length change with an ignored If-Range without re-probing (S2 defect 2, TC-00603).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00603, TC-00028 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00028.

#### FR-011 — Timeouts

- **Statement:** The download module shall provide these capabilities of "Timeouts" in A1 Download engine: Connection timeout setting; I/O (socket) timeout; Stop after N seconds / download time limit.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** A-0076, A-0077, A-0079
- **Acceptance criteria:**
  - Connection timeout and I/O (socket) timeout fire at the set values on the rig (server that never accepts; server that stops sending mid-body); a body read that blocks forever is ended by the engine's own watchdog because some HTTP clients have no body read timeout (spike S2 defect 4, TC-00605).
  - 'Stop after N seconds' stops the task at N seconds ± 1 s with a checkpoint; the task can be resumed later.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00605 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-012 — Buffers and I/O

- **Statement:** The download module shall provide these capabilities of "Buffers and I/O" in A1 Download engine: Write buffer size; Disk cache; Memory-mapped file I/O; Socket receive buffer size.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** A-0080, A-0081, A-0082, A-0083
- **Acceptance criteria:**
  - Write buffer, disk cache and socket receive buffer sizes take effect (engine log) and, with every allowed value, the kill/resume suite still gives 100% SHA-256 match: no buffered byte is journalled before it is synced (NFR-REL-02).
  - Memory-mapped I/O, where offered, passes the same kill/resume and storage-matrix suites as the default path; where a back-end cannot map files (SAF, FAT), the option is not offered.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00644 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-013 — Allocation

- **Statement:** The download module shall provide these capabilities of "Allocation" in A1 Download engine: File allocation modes; Sparse file allocation; Disk-error safety (full disk / missing folder).
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** A-0086, A-0087, A-0092
- **Acceptance criteria:**
  - File allocation modes: 'none' (sparse), 'prealloc' (fallocate / allocateBytes) and 'full' behave as labelled per filesystem (behaviour matrix PS-20; spike X3: fallocate 0.009 s, zero-fill 6.195 s for 4 GiB on ext4; sparse files fragment with many writers).
  - Disk-error safety: a full disk or a missing target folder mid-download pauses the task with the reason, never corrupts written data, and the task resumes with a SHA-256 match once space or the folder is back.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00645 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-014 — Integrity

- **Statement:** The download module shall provide these capabilities of "Integrity" in A1 Download engine: Piece-level integrity check and repair; Real-time chunk checksum; Hash-check-only mode; Want-Digest header control; Error handler against corrupt files.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** A-0097, A-0098, A-0099, A-0100, A-0101
- **Acceptance criteria:**
  - Piece-level and real-time chunk checksums (where the source provides them: Metalink pieces, Want-Digest/Digest headers) detect a corrupted chunk injected by the rig and re-fetch only that chunk; the finished file matches its hash.
  - Hash-check-only mode verifies an existing file against its hash without downloading; the 'error handler against corrupt files' marks a corrupted result 'failed verification', never 'completed' (NFR-SAF-05).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00646 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-015 — Mirrors

- **Statement:** The download module shall provide these capabilities of "Mirrors" in A1 Download engine: Multi-source (mirror) download; Mirror selection strategy; Per-server performance profile; Reuse used URIs; GitHub / HuggingFace mirror acceleration.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** A-0102, A-0104, A-0105, A-0106, A-0111
- **Acceptance criteria:**
  - Multi-source download from several mirrors completes with a SHA-256 match and is faster than the first mirror alone on the X6 rig profile (one slow mirror listed first, one flaky, one fast: X6 measured 12.82 s first-only, 6.89 s round-robin, 6.29 s adaptive).
  - Mirror selection: a mirror with repeated failures or 429/503 is demoted (X6: the flaky mirror's share fell from 21% to 8%); a mirror that serves different bytes (different ETag or failed piece hash) is excluded and its bytes are not kept; per-mirror validators are checked.
  - Per-server performance profiles and 'reuse used URIs' persist across restarts; GitHub/HuggingFace mirror acceleration only uses mirrors the user enabled.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00647 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-016 — Speed limiting

- **Statement:** The download module shall provide these capabilities of "Speed limiting" in A1 Download engine: Speed presets / traffic modes; Speed limit per piece; Remember limiter state across restarts; One-click temporary throttle ("Snail mode").
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** A-0113, A-0115, A-0118, A-0123
- **Acceptance criteria:**
  - Speed presets / traffic modes and the one-tap temporary throttle ('snail mode') apply their configured rates within the PS-14 tolerance and switch within 1 s; per-piece limits are honoured.
  - The limiter state (on/off and values) is the same after a process restart; limiter bursts stay at about 0.1 s of rate per node so a download does not exceed its cap after a sibling stops (spike X4: a 1 s burst ran 9.4% over cap).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0113, A-0123) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00648 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-017 — Quotas

- **Statement:** The download module shall provide these capabilities of "Quotas" in A1 Download engine: Daily download / data-usage limit; Download limit inside the scheduler; Data-usage optimisation options.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** A-0127, A-0128, A-0130
- **Acceptance criteria:**
  - Daily data limit: when the day's counted bytes reach the limit, tasks on that network pause with the reason; bytes counted equal interface bytes within PS-15; the counter resets at the set time.
  - A download limit inside the scheduler stops the scheduled run when its quota is used; data-usage optimisation options reduce bytes as described (for example no thumbnails on cellular) and are visible in the task.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0130) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00649 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-018 — Error handling

- **Statement:** The download module shall provide these capabilities of "Error handling" in A1 Download engine: Block HTML page downloads; Expired redirect URL retry; Server file time on local file; Server file-name parsing; Download diagnostics and logs; Distinct exit / error codes.
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** A-0132, A-0135, A-0137, A-0138, A-0140, A-0141
- **Acceptance criteria:**
  - 'Block HTML page downloads': a response with an HTML content type or HTML magic bytes for a link expected to be a file is not saved as the file; the user is told and offered the browser (captive-portal check before any ETag logic, spike X5).
  - Expired redirect URLs (403/410 after a redirect) are retried once from the original URL; server file time is set on the local file when enabled; server file names from Content-Disposition (including filename*) are used and sanitised.
  - Diagnostics and distinct error codes: every failure has a stable code that appears in the per-download log and the error catalogue (NFR-REL-05).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0132) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00650 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-019 — Link refresh

- **Statement:** The download module shall provide these capabilities of "Link refresh" in A1 Download engine: Listen for URL update; Change URL / headers / proxy mid-download. (Board ruling D-088 (2026-11-18): removes Automatic refresh of expired links [A-0145, moved to FR-021 (P1 → P2; tier T1 → T2)].)
- **Priority:** P1 · **Rows:** 2 · **Release:** R2 (2)
- **Source row IDs:** A-0144, A-0146 (Board ruling D-088 (2026-11-18): removed A-0145 — moved to FR-021 (P1 → P2; tier T1 → T2))
- **Acceptance criteria:**
  - Automatic refresh of expired links and 'listen for URL update': when a signed link expires (403/410/expired signature), a new link captured for the same task keeps the written bytes only if length and validator match or the overlap check passes (N-003); otherwise the user is asked.
  - Changing URL, headers or proxy mid-download applies to new requests at once; the proxy change passes the proxy-leak test (0 direct connections after the change).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified () are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00651 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-020 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A1 Download engine: Hand-off to Android system downloader; Parallel post-processing; Save and complete; Apply speed limit to all; Remove; Change settings; Canceling; Number of parts; File naming after redirects and from Content-Disposition as explicit options; Defensive Connection; HTTP client selector; Connection balancer; Web page URL choice: download HTML, open in browser or get files; Adaptive concurrency controller driven by throttling signals (429 / 503 / stalls). (Board ruling D-088 (2026-11-18): adds Length probe with "Range: bytes=0-" when the server sends no Content-Length; Request "Accept-Encoding: identity" so byte offsets match the file; Store temporary redirects (302 / 307) as the item's permanent URL.)
- **Priority:** P1 · **Rows:** 17 · **Release:** R2 (12); held pending DT-002 (D-079) (5)
- **Source row IDs:** A-0042, A-0044, FDM-0032, ODM-0147, ODM-0499, ODM-0522, ODM-0832, ODM-0874, R-0015, TDM-0016, TDM-0092, TDM-0094, TDM-0154, R-0042, S-0001, S-0002, S-0005 (Board ruling D-088 (2026-11-18): added S-0001, S-0002, S-0005)
- **Acceptance criteria:**
  - Each listed engine control (hand-off to the system downloader, parallel post-processing, save-and-complete, apply speed limit to all, remove, change settings, cancel, number of parts, connection balancer, HTTP client selector, defensive connection, adaptive concurrency) performs its labelled action on the task and leaves other tasks unchanged (one scripted case per row).
  - File naming after redirects and from Content-Disposition follows the explicit option chosen; the web-page URL choice offers 'download HTML / open in browser / get files from page' when a URL returns a web page.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (TDM-0092, TDM-0094, R-0042) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0147, ODM-0499, ODM-0522, ODM-0832, ODM-0874 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [S-0001] (Board ruling D-088 (2026-11-18)) When a server sends no Content-Length, the size probe sends "Range: bytes=0-" and reads the total from Content-Range; the probe stops after the headers and the task shows the real size (or "size unknown" when the server ignores Range).
  - [S-0002] (Board ruling D-088 (2026-11-18)) Every engine request for a file body sends "Accept-Encoding: identity"; a server that would gzip the body returns identity bytes, and a resumed range continues at the right byte offset (SHA-256 match).
  - [S-0005] (Board ruling D-088 (2026-11-18)) Option off by default: when on, a 302 or 307 target is stored as the item's URL so resume and re-download use it; when the stored URL later fails (expired link), the original URL is tried again (design review with A-0144…A-0146).
- **Test reference:** TC-00652, TC-01118, TC-01119, TC-01122 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01118, TC-01119, TC-01122.

#### FR-021 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 36 P2 capabilities of A1 Download engine listed here, each as described in its baseline row: Event-poll method and open-file limit; Mixed HTTP/FTP + BitTorrent for one file; Connection reuse without reconnect; Acceleration modes (normal to extreme); Work stealing / slow-worker handling; Dynamic connection spawn; Automatic reset of hanging connections; Connection type / line speed setting; Pre-download while the dialog is open (toggle); Automatic capture of split files; Ignore file modification time on resume; CDN URL caching for resume; Automatic hash check after download (CRC/SFV/MD5/SHA1); Mirror detection by name and size; Mirror fail-over across workers; Limiter applied per download (not aggregate); Limiter "always turn on at start"; Pause mode as trickle throttle; Speed schedule by weekday and time; Automatic slow-down when other apps use the network; Token-bucket limiter; Rolling download quota (N MB per M hours); Link checker before download; One-time-link site rules; Timestamping: download only if the remote copy is newer or the size differs; Start download at an arbitrary byte offset; Byte quota for an automatic batch; Redirect-chain limit, chain record and credential policy across hosts; Arbitrary byte-range fetch forms; Transient-error set with exponential back-off, Retry-After and total retry time; ETag save / compare and time conditions for re-download only when changed; Reconnect back-off with base, multiplier and maximum; Random rate range per file; Idle-bandwidth mode that yields to interactive traffic; Per-error-class retry wait times; Named speed-limit profiles. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Automatic refresh of expired links; Retry only the failed items of a finished batch; File-access retries.) (Board ruling D-091 (2026-11-18): adds Reserve a share of the connection for other apps (limit computed from the user's link speeds or an estimate from recent peak speeds).)
- **Priority:** P2 · **Rows:** 40 · **Release:** R3 (40)
- **Source row IDs:** A-0084, A-0103, A-0005, A-0020, A-0022, A-0023, A-0024, A-0029, A-0038, A-0045, A-0055, A-0063, A-0096, A-0107, A-0109, A-0116, A-0117, A-0119, A-0121, A-0122, A-0124, A-0126, A-0139, A-0147, R-0008, R-0011, R-0012, R-0016, R-0022, R-0023, R-0028, R-0039, A-0125, R-0043, A-0070, A-0120, A-0145, S-0018, S-0047, S-0103 (added in Correction round 3 (2026-11-18): A-0070, A-0120) (Board ruling D-088 (2026-11-18): added A-0145, S-0018, S-0047) (Board ruling D-091 (2026-11-18): added S-0103)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Downloads from the fault-injection rig with 1, 4, 16 and 32 segments are byte-identical to the source (SHA-256 match) in 100% of runs.
  - Provisional, category level (correction round 1): The number of TCP connections seen in a packet capture equals the configured segment count (method of spike S16).
  - Provisional, category level (correction round 1): Throughput meets PS-01 and engine CPU and memory meet PS-03 and PS-04 once those thresholds are fixed.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; File integrity verification.; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0020, A-0038, A-0117, A-0124) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [A-0120] Named speed-limit profiles can be created, renamed and switched; switching applies within 1 s without restarting segments (FR-006 limiter rule).
  - (Board ruling D-088 (2026-11-18)) Added rows A-0145, S-0018, S-0047 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) Added rows S-0103 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** TC-00028, TC-01115 (`Test_Case_Inventory_staging.csv`) Correction round 3 (2026-11-18): added TC-00028, TC-01115.

#### FR-349 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 2 P2 capabilities of A1 Download engine listed here, each as described in its baseline row: Plugin retry count; Engine plug-in matching order.
- **Priority:** P2 · **Rows:** 2 · **Release:** R4 (2) · **Split from:** FR-021 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0071, X-0012
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Downloads from the fault-injection rig with 1, 4, 16 and 32 segments are byte-identical to the source (SHA-256 match) in 100% of runs.
  - Provisional, category level (correction round 1): The number of TCP connections seen in a packet capture equals the configured segment count (method of spike S16).
  - Provisional, category level (correction round 1): Throughput meets PS-01 and engine CPU and memory meet PS-03 and PS-04 once those thresholds are fixed.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-022 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 2 P4 capabilities of A1 Download engine listed here, each as described in its baseline row: Automatic mirror search; Store the source URL and referrer in file extended attributes.
- **Priority:** P4 · **Rows:** 2 · **Release:** Unscheduled (2)
- **Source row IDs:** A-0108, R-0020
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Downloads from the fault-injection rig with 1, 4, 16 and 32 segments are byte-identical to the source (SHA-256 match) in 100% of runs.
  - Provisional, category level (correction round 1): The number of TCP connections seen in a packet capture equals the configured segment count (method of spike S16).
  - Provisional, category level (correction round 1): Throughput meets PS-01 and engine CPU and memory meet PS-03 and PS-04 once those thresholds are fixed.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0108) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: A2 Protocols and sources

#### FR-023 — HTTP family

- **Statement:** The download module shall provide these capabilities of "HTTP family" in A2 Protocols and sources: HTTP / HTTPS. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** A-0149 (Correction round 3 (2026-11-18) removed: A-0156 — moved to FR-384 (P0, R1b); A-0157 — moved to FR-384 (P0, R1b))
- **Acceptance criteria:**
  - [A-0149] HTTP and HTTPS downloads from the rig and from a public CDN file complete with a SHA-256 match; Range, chunked transfer encoding and compressed transfer coding are handled (fixture set of build plan §7.1).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [A-0156] An HLS (m3u8) reference stream, including AES-128 | - [A-0157] An MPEG-DASH (mpd) reference stream with separate.
- **Test reference:** TC-00042, TC-00653 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00654, TC-00655 (retired or moved).

#### FR-384 — HLS and DASH as download protocols — R1b part

- **Statement:** The download module shall provide these capabilities of "HTTP family" in A2 Protocols and sources: HLS (m3u8) as a download protocol; MPEG-DASH (mpd) as a download protocol.
- **Priority:** P0 · **Rows:** 2 · **Release:** R1b (2) · **Split from:** FR-023 (correction round 3, RT-OBJ-012: R1 split into R1a/R1b, one release per FR)
- **Source row IDs:** A-0156, A-0157
- **Acceptance criteria:**
  - [A-0156] An HLS (m3u8) reference stream, including AES-128 with key URI and IV, is downloaded and merged to a playable file whose duration is within one segment of the playlist; a missing segment is retried, not skipped silently.
  - [A-0157] An MPEG-DASH (mpd) reference stream with separate audio and video is downloaded and muxed into one playable file with both tracks; DRM-signalled manifests (ContentProtection) are refused with the DRM message (NFR-LEG-01).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00654, TC-00655, TC-00042 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00653 (retired or moved); added TC-00042.

#### FR-024 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in A2 Protocols and sources: file: and content: URIs.
- **Priority:** P0 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** A-0208
- **Acceptance criteria:**
  - [A-0208] A .torrent or link list opened through file:// or content:// (from the system file picker, a file manager and the share sheet) is read through the content resolver and added; the app needs no storage permission for it.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00046, TC-00656 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-025 — HTTP family

- **Statement:** The download module shall provide these capabilities of "HTTP family" in A2 Protocols and sources: HTTP/1.1 keep-alive; Content decoding gzip / deflate / Brotli; No-cache request headers; M3U playlists as link sources.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** A-0150, A-0154, A-0155, A-0158
- **Acceptance criteria:**
  - HTTP/1.1 keep-alive reuses connections across range requests (server connection log); gzip, deflate and Brotli transfer coding is decoded, while a file whose Content-Encoding is part of the resource (a .gz file) is saved byte-identical.
  - No-cache request headers are sent when enabled; an M3U playlist used as a link source expands to its entries.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00657 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-026 — FTP family

- **Statement:** The download module shall provide these capabilities of "FTP family" in A2 Protocols and sources: FTP; FTP passive / active mode; FTP transfer type binary / ASCII; FTP control-connection reuse; FTP login / anonymous defaults; FTPS (explicit and implicit TLS).
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** A-0159, A-0160, A-0161, A-0162, A-0163, A-0164
- **Acceptance criteria:**
  - FTP and FTPS (explicit and implicit TLS) download a reference file from a local test server with a SHA-256 match, in passive and active mode, binary and ASCII type as set; resume uses REST offsets.
  - Anonymous login is used only when no credentials are set; FTPS certificates are validated as in NFR-SAF-02; the control connection is reused across files of one batch.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00048 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-027 — Metalink

- **Statement:** The download module shall provide these capabilities of "Metalink" in A2 Protocols and sources: Metalink v3 and v4 files; Auto-follow downloaded Metalink; Metalink variant filters; Metalink protocol preference; Metalink base URI; Metalink/HTTP (RFC 6249). (Board ruling D-088 (2026-11-18): adds Metalink PGP signature verification; Metalink P2P links (torrent, ed2k, magnet) beside mirrors; removes Metalink signatures and P2P links [A-0184, umbrella header, split into S-0091, S-0092 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 8 · **Release:** R3 (8)
- **Source row IDs:** A-0178, A-0179, A-0180, A-0181, A-0182, A-0183, S-0091, S-0092 (Board ruling D-088 (2026-11-18): added S-0091, S-0092; removed A-0184 — umbrella header, split into S-0091, S-0092 (D-088 (2)))
- **Acceptance criteria:**
  - Metalink v3/v4 and Metalink/HTTP (RFC 6249): a reference Metalink yields a file with a SHA-256 match using the listed mirrors, the protocol preference and base URI; variant filters pick the right file.
  - Piece hashes from the Metalink are checked per piece and a mirror that serves a bad piece is blamed and dropped; Metalink signatures are shown as present/absent (verification of signatures follows the safe-network rules); auto-follow downloads the target of a downloaded Metalink.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (S-0091, S-0092) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built. (Board ruling D-088 (2026-11-18): A-0184 replaced by its split children)
  - [S-0091] (Board ruling D-088 (2026-11-18)) A Metalink with a PGP signature is checked against a key the user has imported; the result (valid, invalid, no key) is shown and an invalid signature stops the download unless the user overrides it.
  - [S-0092] (Board ruling D-088 (2026-11-18)) P2P links (torrent, magnet; ed2k is shown but not used) listed in a Metalink beside the mirrors are offered as extra sources; a torrent source joins the transfer only when the user allows P2P for that item.
  - [A-0178] (Board ruling D-093 (2026-11-19) (2)) File names taken from a Metalink go through the shared name sanitiser: 0 writes outside the target folder in 100% of crafted Metalink fixtures.
- **Test reference:** TC-00049, TC-01149 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). (Board ruling D-093 (2026-11-19)): added TC-01149 (R3 part of the D-093 (2) containment requirement).

#### FR-028 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A2 Protocols and sources: SFTP; SSH host-key pinning; SMB / CIFS.
- **Priority:** P1 · **Rows:** 3 · **Release:** R3 (3)
- **Source row IDs:** A-0166, A-0167, A-0171
- **Acceptance criteria:**
  - SFTP and SMB/CIFS download a reference file from local test servers with resume and SHA-256 match; credentials are stored per NFR-SAF-01.
  - SSH host-key pinning: the first connection shows the key fingerprint for the user to accept; a changed key is refused with a warning.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00658, TC-00050 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00050.

#### FR-350 — Other P1 features of this category — R2 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A2 Protocols and sources: data: URLs; blob: URLs. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 2 · **Release:** R2 (2) · **Split from:** FR-028 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0206, A-0207 (Correction round 3 (2026-11-18) removed: A-0221 — moved to FR-029 (P2, R3))
- **Acceptance criteria:**
  - data: and blob: URLs captured in the browser are saved with the right bytes (fixture pages with known content).
  - The embedded libcurl engine option, if built, passes the same rig suite (fault mix, kill/resume) as the default engine; otherwise the row stays unbuilt with a reason.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01067 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-351 — Other P1 features of this category — R4 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A2 Protocols and sources: ed2k links and transfers. (Board ruling D-088 (2026-11-18): removes Tor / .onion downloads [A-0202, moved to FR-352 (P1 → P2; tier T1 → T3)].)
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-028 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0185 (Board ruling D-088 (2026-11-18): removed A-0202 — moved to FR-352 (P1 → P2; tier T1 → T3))
- **Acceptance criteria:**
  - ed2k links and transfers complete against a local test network, and Tor/.onion downloads go only through the configured Tor proxy (proxy-leak test: 0 direct connections), or the rows are closed after the R4 feasibility check with a reason.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01068 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-029 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 24 P2 capabilities of A2 Protocols and sources listed here, each as described in its baseline row: HTTP/1.1 pipelining; HTTP/2; FTP site browser / recursive folder download; FTP extras: wildcard globbing, symlink handling, permission preservation, implicit FTPS with fallback; Per-task HTTP version forcing with or without fallback; Directory mirror between a server and local storage with segmented per-file transfer; HTTP/3 over QUIC; SFTP authentication methods; SCP; WebDAV; Amazon S3 and S3-compatible stores; Azure Blob Storage; Google Cloud Storage; rclone as universal backend; Git clone / fetch; Git LFS; OCI / Docker registry pulls; Package registries; Podcast / RSS enclosures; Email attachments (IMAP/POP3); DLNA / UPnP media-server pull; Embedded libcurl engine. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Mail protocols (IMAP/S, POP3/S, SMTP/S) as download sources; Directory protocol (LDAP/S) queries as download source; MQTT/S topic retrieval; RTSP stream retrieval through libcurl; TFTP download; WebSocket (WS/WSS) transfer; Legacy text protocols (DICT, GOPHER/S, TELNET); FILE: URL handling; removes Long-tail protocol set of a general transfer library [R-0021, alias of A-0174 (D-088 (2))]; Long-tail libcurl protocols [A-0174, umbrella header, split into S-0081, S-0082, S-0083, S-0084, S-0085, S-0086, S-0087, S-0088 (D-088 (2))].)
- **Priority:** P2 · **Rows:** 30 · **Release:** R3 (30)
- **Source row IDs:** A-0151, A-0152, A-0165, R-0017, R-0033, R-0037, A-0153, A-0168, A-0169, A-0170, A-0209, A-0210, A-0211, A-0212, A-0213, A-0214, A-0215, A-0216, A-0217, A-0218, A-0219, A-0221, S-0081, S-0082, S-0083, S-0084, S-0085, S-0086, S-0087, S-0088 (added in Correction round 3 (2026-11-18): A-0221) (Board ruling D-088 (2026-11-18): added S-0081, S-0082, S-0083, S-0084, S-0085, S-0086, S-0087, S-0088; removed R-0021 — alias of A-0174 (D-088 (2)); A-0174 — umbrella header, split into S-0081, S-0082, S-0083, S-0084, S-0085, S-0086, S-0087, S-0088 (D-088 (2)))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each listed scheme downloads a reference file from a local test server for that protocol with SHA-256 match.
  - Provisional, category level (correction round 1): Resume works wherever the protocol supports offsets (HTTP Range, FTP REST, SFTP offset); where it does not, the UI says so before start.
  - Provisional, category level (correction round 1): TLS variants (HTTPS, FTPS, SFTP host keys) follow NFR-SAF-02: invalid certificates or unknown host keys are refused by default with an explanation.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Basic data protection.; File integrity verification.; Safe network connections (TLS); Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0165, A-0210, A-0211, A-0216, A-0217, A-0218, A-0219) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0081, S-0082, S-0083, S-0084, S-0085, S-0086, S-0087, S-0088 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** TC-00050, TC-01067 (`Test_Case_Inventory_staging.csv`) Correction round 3 (2026-11-18): added TC-00050, TC-01067.

#### FR-352 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 11 P2 capabilities of A2 Protocols and sources listed here, each as described in its baseline row: thunder:// link handler; NNTP binary download; NZB files; yEnc / uuencode decoding; NZB automation (RSS, indexer search); IPFS via HTTP gateway; IPFS trustless (verified) retrieval; IPNS names; Gemini; Gopher. (Board ruling D-088 (2026-11-18): adds Tor / .onion downloads; removes I2P / eepsite downloads [A-0203, moved to FR-030 (P2 → P4; tier T1 → T3)].)
- **Priority:** P2 · **Rows:** 11 · **Release:** R4 (11) · **Split from:** FR-029 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0188, A-0193, A-0194, A-0195, A-0197, A-0198, A-0199, A-0201, A-0204, A-0205, A-0202 (Board ruling D-088 (2026-11-18): added A-0202; removed A-0203 — moved to FR-030 (P2 → P4; tier T1 → T3))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each listed scheme downloads a reference file from a local test server for that protocol with SHA-256 match.
  - Provisional, category level (correction round 1): Resume works wherever the protocol supports offsets (HTTP Range, FTP REST, SFTP offset); where it does not, the UI says so before start.
  - Provisional, category level (correction round 1): TLS variants (HTTPS, FTPS, SFTP host keys) follow NFR-SAF-02: invalid certificates or unknown host keys are refused by default with an explanation.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification.; Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0194, A-0195, A-0197, A-0204) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows A-0202 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-030 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 12 P4 capabilities of A2 Protocols and sources listed here, each as described in its baseline row: MMS; RTSP; RTMP; NFS; Kad (eMule Kademlia); ed2k server search; Gnutella / Gnutella2; Soulseek; Direct Connect (NMDC / ADC); Advanced DC features; PAR2 repair and auto-unpack; IPFS native node on device. (Board ruling D-088 (2026-11-18): adds I2P / eepsite downloads.)
- **Priority:** P4 · **Rows:** 13 · **Release:** Unscheduled (13)
- **Source row IDs:** A-0175, A-0176, A-0177, A-0172, A-0186, A-0187, A-0189, A-0190, A-0191, A-0192, A-0196, A-0200, A-0203 (Board ruling D-088 (2026-11-18): added A-0203)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each listed scheme downloads a reference file from a local test server for that protocol with SHA-256 match.
  - Provisional, category level (correction round 1): Resume works wherever the protocol supports offsets (HTTP Range, FTP REST, SFTP offset); where it does not, the UI says so before start.
  - Provisional, category level (correction round 1): TLS variants (HTTPS, FTPS, SFTP host keys) follow NFR-SAF-02: invalid certificates or unknown host keys are refused by default with an explanation.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0172, A-0189, A-0191, A-0196) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows A-0203 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: A3 Network

#### FR-031 — Wi-Fi and mobile rules

- **Statement:** The download module shall provide these capabilities of "Wi-Fi and mobile rules" in A3 Network: Wi-Fi-only downloading; Wait for Wi-Fi above a file size; Unmetered-only global rule; Per-download unmetered-only flag; Interrupt on metered networks.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** A-0222, A-0223, A-0226, A-0227, A-0228 (Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: A-0225 moved to FR-035 (P1, R2) — T0 → T1: ADM has only a per-download Only-via-Wi-Fi flag, which C-0132 carries)
- **Acceptance criteria:**
  - [A-0222] With Wi-Fi-only active (globally or for the task) and Wi-Fi off, 0 task bytes pass over cellular in a 30-minute test (device traffic counter, PS-15b); when Wi-Fi returns, the task starts by itself.
  - [A-0223] A file above the 'wait for Wi-Fi' size is held in 'waiting for Wi-Fi' on cellular and starts on Wi-Fi; a file below the size starts on cellular.
  - [A-0226, A-0227] With unmetered-only set (global or per download), a metered Wi-Fi hotspot is treated as metered: 0 bytes pass over it.
  - [A-0228] When the active network becomes metered during a transfer, the affected tasks pause within 1 s (no more than one checkpoint interval of bytes counted on the metered network) and show 'waiting for an unmetered network'.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (A-0223) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00051, TC-00054, TC-00659, TC-00660, TC-00661 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-032 — Proxy

- **Statement:** The download module shall provide these capabilities of "Proxy" in A3 Network: HTTP/HTTPS proxy with authentication; Per-download proxy; Proxy manager with multiple proxies.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** A-0237, A-0246, A-0248
- **Acceptance criteria:**
  - [A-0237] With an HTTP/HTTPS proxy with authentication configured, every download connection goes through the proxy: a proxy-leak test counts connections at the proxy and at the origin and finds 0 direct connections to the origin for every transport in the build (HTTP engine, WebView capture, torrent where proxied), TC-00608. Spike S16 found a client stack that ignored a configured SOCKS proxy without an error.
  - [A-0237, A-0246] When the proxy fails or rejects the credentials, the task stops with a plain-language reason; traffic never falls back to a direct connection without the user's explicit choice (TC-00056).
  - [A-0246] A per-download proxy applies to that task only; a second task without a proxy goes direct (connection counts at proxy and origin).
  - [A-0248] The proxy list stores several proxies; selecting another proxy applies to new connections at once; proxy passwords are stored per NFR-SAF-01.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0246) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00055, TC-00056, TC-00057, TC-00608, TC-00662, TC-00663, TC-01092, TC-00150, TC-00151, TC-00153, TC-00734 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00150, TC-00151, TC-00153, TC-00734.

#### FR-033 — User-Agent

- **Statement:** The download module shall provide these capabilities of "User-Agent" in A3 Network: Custom User-Agent for downloads; Mobile / desktop User-Agent choice; Per-download User-Agent; User-Agent presets / switcher.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** A-0268, A-0269, A-0270, A-0271
- **Acceptance criteria:**
  - [A-0268, A-0270] The User-Agent seen at the test server equals the global value, or the per-download value when one is set, on every request of the task, including retries and redirects.
  - [A-0269, A-0271] Choosing the mobile or desktop preset, or another preset from the switcher, changes the header to the preset's exact string for new downloads; running downloads keep their value.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00061, TC-00664, TC-00665 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-034 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in A3 Network: Custom request headers; Browser-session cookies for login-required sites; TLS 1.3 and minimum TLS version; CA bundle and certificate verification.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** A-0272, A-0275, A-0261, A-0262
- **Acceptance criteria:**
  - [A-0272] Custom request headers (name/value pairs, and the HTTP_HEADERS bundle of the intent API) are sent unchanged on every request of the task, including range requests after resume.
  - [A-0275] A download started from a logged-in page in the built-in browser carries that session's cookies and succeeds where the same URL without cookies returns 401/403 (login fixture site).
  - [A-0261] TLS 1.2 is the minimum by default and TLS 1.3 is used when offered; a TLS 1.0/1.1-only test server is refused with an explanation (NFR-SAF-02).
  - [A-0262] Certificate verification is on by default: 100% of the invalid-certificate fixtures (expired, wrong host, self-signed, untrusted root) are refused; the only bypass in R1a is "allow this server once" for one download, explicit, warned and recorded on the Source row; nothing is stored per site and there is no global switch (Board ruling D-093 (1), 2026-11-19; the R2 per-site opt-in is FR-141 [S-0102]). (D-093 (1) replaced: "any bypass is per task or per site, explicit, warned and logged".)
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00064, TC-00666, TC-00667, TC-00668, TC-00669 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-035 — Wi-Fi and mobile rules

- **Statement:** The download module shall provide these capabilities of "Wi-Fi and mobile rules" in A3 Network: Cellular prompt (once / always / never); Roaming control; Large-file alert on mobile data; Wi-Fi lock; Per-download allowed network type.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** A-0229, A-0230, A-0231, A-0233, A-0225 (Correction round 4 (Verifier with PR, 2026-11-18): A-0225 added from FR-031, IR4-04)
- **Acceptance criteria:**
  - The cellular prompt (once / always / never) appears before the first cellular transfer and its answer is applied; roaming control blocks all task bytes while roaming when set (traffic counter).
  - The large-file alert appears on mobile data above its threshold; the Wi-Fi lock is held only while a transfer runs on Wi-Fi (NFR-BAT-02).
  - [A-0225] (Correction round 4 (Verifier with PR, 2026-11-18)) A per-download allowed network set (Wi-Fi, mobile, roaming) is honoured: a device traffic counter shows 0 task bytes on a disallowed network over a 30-minute test, and the task waits with the reason shown.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0231) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00670 (A-0225 added to its scope in correction round 4) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-036 — Multi-network

- **Statement:** The download module shall provide these capabilities of "Multi-network" in A3 Network: Multi-network boost (Wi-Fi + cellular + Ethernet); Bind to interface or source address; Split requests across several interfaces; Network mode: User Defined; User Defined Networks chooser; Enable Wifi and Mobile (system settings shortcut); Prompt to enable multi-network boost.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** A-0234, A-0235, A-0236, TDM-0008, TDM-0009, TDM-0010, TDM-0141
- **Acceptance criteria:**
  - Multi-network boost uses Wi-Fi and cellular together only after the user enabled it and acknowledged the data cost; bytes per network are counted separately (PS-15); turning it off returns to one network within 1 s.
  - Binding to an interface or source address sends the task's traffic only over that interface (capture per interface); splitting requests across interfaces completes with a SHA-256 match (S10, S20 device runs).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0236) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00671 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-037 — Proxy

- **Statement:** The download module shall provide these capabilities of "Proxy" in A3 Network: SOCKS5 proxy; Per-protocol proxy and proxy types; PAC script; Use system proxy; Proxy bypass list; Proxy authentication schemes; Proxy method (GET or CONNECT tunnel); Scoped proxy (downloads / updates / trackers); Apply proxy now or on restart; Proxy provider; Proxy username; Use proxy; Default User-Agent imitates Chrome on Android. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes SOCKS4 / SOCKS4a proxy [A-0239, moved to FR-044 (P1 → P2; tier T1 → T2)].)
- **Priority:** P1 · **Rows:** 13 · **Release:** R2 (10); held pending DT-002 (D-079) (3)
- **Source row IDs:** A-0238, A-0240, A-0241, A-0242, A-0243, A-0244, A-0245, A-0247, FLD-0050, ODM-0085, ODM-0089, ODM-0386, FDM-0197 (added in Correction round 3 (2026-11-18): FDM-0197) (Board ruling D-088 (2026-11-18): removed A-0239 — moved to FR-044 (P1 → P2; tier T1 → T2))
- **Acceptance criteria:**
  - SOCKS5 (with username/password), SOCKS4/4a, HTTP CONNECT and per-protocol proxies: for every transport in the build, a proxy-leak test counts connections at the proxy and at the origin and finds 0 direct connections (spike S16: one HTTP client stack silently bypassed a configured SOCKS proxy; the classic socket stack worked with SOCKS5 auth, 4 authenticated connections). A wrong proxy password is refused with a message, never bypassed.
  - PAC scripts, system proxy and the bypass list route each fixture URL as specified (bypass hosts go direct; all others via the proxy).
  - Scoped proxy (downloads / updates / trackers) and 'apply now or on restart' behave as labelled; proxy credentials are stored per NFR-SAF-01.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - [FDM-0197] The default User-Agent is a standard, current Chrome-on-Android string (boundary class b, `07_FEASIBILITY/Circumvention_Exclusions.md`); no TLS-fingerprint imitation (A-0266 EXCLUDED).
  - Held rows (D-079): ODM-0085, ODM-0089, ODM-0386 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00067, TC-00608, TC-01111 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01111.

#### FR-038 — DNS

- **Statement:** The download module shall provide these capabilities of "DNS" in A3 Network: Custom DNS servers; DNS-over-HTTPS (DoH); DNS-over-TLS (DoT); Asynchronous DNS toggle; IPv6 support and dual-stack racing; Force IPv4 / disable IPv6.
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** A-0255, A-0256, A-0257, A-0258, A-0259, A-0260
- **Acceptance criteria:**
  - With custom DNS, DoH or DoT configured, a capture shows 0 queries to the system resolver for task hosts; failure of the custom resolver is reported, with fallback only if the user allowed it.
  - IPv6 dual-stack racing connects over the faster family; 'force IPv4' sends no IPv6 traffic; the asynchronous DNS toggle changes the resolver path without changing results.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00068 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-039 — TLS

- **Statement:** The download module shall provide these capabilities of "TLS" in A3 Network: TLS client certificate (mTLS); Own TLS 1.3 stack for old Android.
- **Priority:** P1 · **Rows:** 2 · **Release:** R2 (2)
- **Source row IDs:** A-0264, A-0267 (A-0266 EXCLUDED 2026-11-18, access-control circumvention)
- **Acceptance criteria:**
  - A TLS client certificate (mTLS) from the user's store is presented only to the hosts it is assigned to; a server requiring it succeeds and others never see it.
  - An own TLS 1.3 stack for old Android versions, if built, passes the invalid-certificate fixture set exactly like the system stack (NFR-SAF-02).
  - Refusal rule (circumvention correction 2026-11-18): the product never imitates another client's TLS fingerprint (ClientHello) to pass a bot check; every handshake carries the stack's own fingerprint (A-0266 restricted or infeasible, Research_Standards §23; NFR-LEG-03).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0267) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00672 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-040 — Cookies

- **Statement:** The download module shall provide these capabilities of "Cookies" in A3 Network: Load / save cookie files; Cookie import via external-browser login; Per-site cookie generation via WebView login.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** A-0277, A-0278, A-0280
- **Acceptance criteria:**
  - Cookie files (Netscape format) load and save without loss (round-trip test); cookies imported from the external-browser log or generated per site through WebView are sent on the task's requests (test server log).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
  - (Board ruling D-093 (2026-11-19)) (BD-06 F-2; UA-4 proposal A-2) A cookie-file export falls under rule CR-1: without the "include passwords" opt-in it holds no cookie values; with it, the values are encrypted under the export password (cookies are credentials under NFR-SAF-01). Tested by TC-00673 step 4.
- **Test reference:** TC-00673 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-041 — Authentication

- **Statement:** The download module shall provide these capabilities of "Authentication" in A3 Network: Saved site logins list; Per-download credentials; Basic auth without password; Global HTTP user/password and URI credentials; netrc credentials file; Auth detection and 401/403 prompt; OAuth 2.0 for native apps: external browser, PKCE mandatory, no embedded WebView; OAuth redirect URI choices: reverse-domain private scheme or claimed https link; Device authorization grant with polling rules; Temporary-credential awareness for signed links.
- **Priority:** P1 · **Rows:** 10 · **Release:** R2 (10)
- **Source row IDs:** A-0283, A-0284, A-0286, A-0287, A-0288, A-0290, R-0048, R-0049, R-0050, R-0052
- **Acceptance criteria:**
  - Basic, Digest and Bearer reference endpoints succeed with saved site logins, per-download credentials, netrc and global credentials, in that precedence; 401/403 always leads to a credentials prompt, never to an endless retry.
  - OAuth 2.0 for native apps uses the external browser with PKCE and a registered redirect URI; the device authorization grant polls at the server's interval; tokens are stored per NFR-SAF-01.
  - Presigned (temporary-credential) URLs resume without signature errors: no header that would break the signature is added to range requests (R-0054 fixtures).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - (Board ruling D-093 (2026-11-19)) (BD-06 F-2; UA-4 proposal A-3) netrc files and credentials embedded in URLs are imported into the vault; the app keeps no plain-text credential file.
- **Test reference:** TC-00071, TC-01143 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). (Board ruling D-093 (2026-11-19)): added TC-01143 (NFR-SAF-03 R2 part; first specific case for this FR, BD-06 G3-4).

#### FR-042 — Data usage limit

- **Statement:** The download module shall provide these capabilities of "Data usage limit" in A3 Network: Wifi data; Count data used by all applications instead of just %s. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 2 · **Release:** held pending DT-002 (D-079) (2)
- **Source row IDs:** ODM-1000, ODM-1002 (Correction round 3 (2026-11-18) removed: ODM-1004 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Wi-Fi data and 'all applications' data counters equal the system's network statistics for the same period within PS-15; when the session data limit is exceeded, tasks stop with the limit message.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1004 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-1000, ODM-1002 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00674 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-043 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A3 Network: Referer field; Authorization only after challenge; First-run Wi-Fi-only choice; Type; Auto connect custom DNS when browser starts; Disconnect custom DNS when app closes; Use Only Wifi on Auto-Retry; Disallow cellular background usage; Wi-Fi SSID whitelist. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 9 · **Release:** R2 (6); held pending DT-002 (D-079) (3)
- **Source row IDs:** A-0273, A-0274, FLD-0054, ODM-0650, ODM-1135, ODM-1136, TDM-0021, TDM-0144, TTL-0024 (Correction round 3 (2026-11-18) removed: ODM-1338 — APK evidence annex (RT-OBJ-002))
- **Acceptance criteria:**
  - Each listed network option behaves as labelled in one scripted case: Referer sent as set; authorization only after a challenge; first-run Wi-Fi-only choice stored; custom DNS connects with the browser and disconnects when the app closes; 'use only Wi-Fi on auto-retry'; 'disallow cellular background usage' (0 cellular bytes in background); Wi-Fi SSID whitelist (0 bytes on other SSIDs).
  - The VPN-service based option (IDMVpnService) is re-checked before build: it requires the VPN permission and conflicts with the user's own VPN; it is closed unless a feasibility note justifies it.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (TDM-0144) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0650, ODM-1135, ODM-1136 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00675 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-044 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 17 P2 capabilities of A3 Network listed here, each as described in its baseline row: Cloud acceleration / compression proxy; Subscriber ID; Keep Wifi On during Sleep (system shortcut); Cookie login with pasted browser export; HTTP authentication schemes; Encrypted site-password manager; Separate DNS, connect and read timeouts; HSTS cache that upgrades http:// to https://; Request compressed responses and decompress on the fly; Alt-Svc cache for alternative endpoints (HTTP/3 discovery); Bearer token as a first-class credential (per host or per task); Automatic choice of the strongest offered HTTP auth scheme; Proxy chaining (SOCKS pre-proxy), bypass list and proxy scheme set; Host-to-address pinning and connect-to overrides (edge / CDN node selection); Certificate pinning; Site login with 2FA; Per-source API key / access-token store. (Board ruling D-088 (2026-11-18): adds SOCKS4 / SOCKS4a proxy; Credential helper command; Captive-portal network state from the platform (hold downloads until login).)
- **Priority:** P2 · **Rows:** 20 · **Release:** R3 (19); held pending DT-002 (D-079) (1)
- **Source row IDs:** A-0250, ODM-1003, TDM-0024, A-0279, A-0285, A-0289, R-0010, R-0014, R-0019, R-0027, R-0029, R-0030, R-0031, R-0032, A-0265, A-0291, R-0051, A-0239, S-0051, S-0080 (A-0252 EXCLUDED 2026-11-18) (Board ruling D-088 (2026-11-18): added A-0239, S-0051, S-0080)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): With a proxy configured for a task, a packet capture shows 0 direct connections to the origin for that task; proxy authentication succeeds against the reference proxy (SOCKS5 and HTTP CONNECT).
  - Provisional, category level (correction round 1): Proxy failure is reported in plain language; traffic never falls back to a direct connection without the user's explicit setting.
  - Refusal rule (circumvention correction 2026-11-18): the product never adds a fabricated client-address header (X-Forwarded-For, Forwarded, X-Real-IP) to answer a geographic access control (A-0252 EXCLUDED; NFR-LEG-03). Cookie login (A-0279) uses only the user's own session.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Safe network connections (TLS).; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0250, A-0265) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-1003 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - (Board ruling D-088 (2026-11-18)) Added rows A-0239, S-0051, S-0080 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-045 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 3 P4 capabilities of A3 Network listed here, each as described in its baseline row: Use the originating browser's proxy; Cookies handed over by browser extension; TCP keep-alive time and TCP Fast Open switches.
- **Priority:** P4 · **Rows:** 3 · **Release:** Unscheduled (3)
- **Source row IDs:** A-0249, A-0276, R-0035
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): With a proxy configured for a task, a packet capture shows 0 direct connections to the origin for that task; proxy authentication succeeds against the reference proxy (SOCKS5 and HTTP CONNECT).
  - Provisional, category level (correction round 1): Proxy failure is reported in plain language; traffic never falls back to a direct connection without the user's explicit setting.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: A4 Torrent/P2P

#### FR-046 — Sources and metadata

- **Statement:** The download module shall provide these capabilities of "Sources and metadata" in A4 Torrent/P2P: Built-in torrent client; Add .torrent file / URL; Magnet links with metadata download.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** A-0292, A-0293, A-0294
- **Acceptance criteria:**
  - [A-0292] The built-in torrent client completes a legal reference torrent (single file and multi-file) on a local tracker and DHT test network with a piece-hash and SHA-256 match.
  - [A-0293] A .torrent added from file, URL, clipboard and share sheet opens the torrent-add screen with the correct file list and total size.
  - [A-0294] A magnet link fetches metadata from peers and shows the file list before download; without peers the task waits in 'fetching metadata' with a reason.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - [A-0293] (Board ruling D-093 (2026-11-19) (2)) The file list of an added torrent (file or magnet) is passed through the shared name sanitiser before anything is written: paths with "..", absolute paths, reserved names or separators inside a name stay inside the save folder; 0 writes outside it in 100% of the crafted test torrents.
- **Test reference:** TC-00074, TC-00078, TC-00676, TC-00677, TC-01148 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). (Board ruling D-093 (2026-11-19)): added TC-01148 (R1b part of the D-093 (2) containment requirement).

#### FR-047 — Transport and connectivity

- **Statement:** The download module shall provide these capabilities of "Transport and connectivity" in A4 Torrent/P2P: uTP and transport preference; Protocol encryption (MSE/PE); UPnP / NAT-PMP / PCP port mapping; Listening port control; Anonymous mode; Connection and slot limits.
- **Priority:** P0 · **Rows:** 6 · **Release:** R1b (6)
- **Source row IDs:** A-0326, A-0327, A-0328, A-0329, A-0334, A-0338
- **Acceptance criteria:**
  - [A-0326] With uTP preferred, a peer that supports only TCP is still reached; the transport in use is shown per peer.
  - [A-0327] With encryption set to 'required', connections to a plaintext-only test peer are refused and encrypted peers connect; with 'enabled', both connect.
  - [A-0328] On a router fixture with UPnP and NAT-PMP, the listening port is mapped and the mapping is removed when the client stops; without a router mapping the client still downloads (outgoing peers).
  - [A-0329] The configured listening port (or a random port when chosen) is the port opened, checked with a local port probe.
  - [A-0334] In anonymous mode the client does not send its client name or version in the handshake and tracker requests (packet capture on the test network).
  - [A-0338] Global and per-torrent connection limits and upload slots are never exceeded over a 30-minute swarm run (peer count sampled every second).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00083, TC-00678, TC-00679, TC-00680, TC-00681, TC-00682, TC-00683 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-048 — Files and download control

- **Statement:** The download module shall provide these capabilities of "Files and download control" in A4 Torrent/P2P: File and folder selection; Search and sort inside the file list; Sequential download; Force check (recheck); Watched folders; Fast resume data.
- **Priority:** P0 · **Rows:** 6 · **Release:** R1b (6)
- **Source row IDs:** A-0343, A-0344, A-0347, A-0352, A-0363, A-0354
- **Acceptance criteria:**
  - [A-0343] Unselected files receive 0 bytes beyond the pieces they share with selected files; selection changes during download apply without restarting the torrent.
  - [A-0344] Search and sort in the torrent file list return the correct subset and order on a 10,000-file test torrent.
  - [A-0347] With sequential download on, pieces arrive in order (allowing the configured read-ahead window), so a video file can be opened before completion.
  - [A-0352] 'Force check' re-hashes existing data and marks only valid pieces as complete; a deliberately corrupted piece is re-downloaded.
  - [A-0363] A .torrent placed in a watched folder is added within the scan interval, with the folder's rules; with 'remove added torrents' on, the file is removed after adding.
  - [A-0354] Fast-resume data is saved at the checkpoint interval: after kill -9 a torrent resumes without a full re-check, and data written after the last fast-resume save is re-verified by piece hash, never trusted blindly (0 corrupted pieces in the kill suite).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00085, TC-00088, TC-00117, TC-00684, TC-00685, TC-00686, TC-00687, TC-00688, TC-01093 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-049 — Seeding

- **Statement:** The download module shall provide these capabilities of "Seeding" in A4 Torrent/P2P: Enable / disable seeding and scope; Share-ratio limit; Seeding time limit and limit actions; Filters for Torrents and Seeding.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1b (4)
- **Source row IDs:** A-0380, A-0381, A-0382, A-0387
- **Acceptance criteria:**
  - [A-0380] 'Seeding off' uploads 0 bytes after completion; seeding can be turned on for all torrents or for one torrent, and only that scope seeds.
  - [A-0381, A-0382] Seeding stops when the share ratio or the seeding time reaches its limit (first reached), and the configured limit action (stop, remove) is applied.
  - [A-0387] The Torrents and Seeding filters list exactly the torrent tasks and the seeding tasks.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00093, TC-00689, TC-00690, TC-00691 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-050 — Settings and info

- **Statement:** The download module shall provide these capabilities of "Settings and info" in A4 Torrent/P2P: Settings > Torrent section; Left-menu quick torrent options; Torrent properties window; Site Manager profiles for torrents. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 4 · **Release:** R1b (4)
- **Source row IDs:** A-0388, A-0389, A-0390, A-0391 (Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: A-0392 moved to FR-062 (P1, R2) — T0 → T1: ADM shows only the count rows that A-0390 carries) (Correction round 3 (2026-11-18) removed: A-0395 — moved to FR-063 (P2, R3))
- **Acceptance criteria:**
  - [A-0388] Every option in Settings > Torrent changes engine behaviour as labelled (setting-to-behaviour check per option on the reference swarm); the exact ADM option list is confirmed on the R0 device inventory (the sources do not enumerate it).
  - [A-0389] The quick torrent options in the drawer show the current values and apply at once to running torrents; the list is confirmed on the R0 inventory (evidence names the drawer, not its options).
  - [A-0390] The torrent properties screen shows peers, seeds, uploaded bytes, share ratio and seeding time that match the engine's own counters at the moment of display.
  - [A-0391] A site-manager profile for torrents (folder, limits, seeding) is applied to a new torrent whose tracker or source matches the profile.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [A-0395] With the .torrent and magnet association switches.
- **Test reference:** TC-00098, TC-00692, TC-00693, TC-00695 (correction round 4: TC-00694 moved to FR-062 with A-0392) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00696 (retired or moved).

#### FR-051 — Properties

- **Statement:** The download module shall provide these capabilities of "Properties" in A4 Torrent/P2P: Properties window: Total size; Properties window: Upload; Properties window: Availability; Properties window: Selected files; Properties window: Pieces; Properties window: Piece size; Properties window: Creation time; Properties window: Hash sum; Properties window: Comment; Properties window: Created in app; Properties window: trackers.
- **Priority:** P0 · **Rows:** 11 · **Release:** R1b (11)
- **Source row IDs:** ADM-0134, ADM-0140, ADM-0144, ADM-0148, ADM-0149, ADM-0150, ADM-0160, ADM-0164, ADM-0165, ADM-0166, ADM-0169
- **Acceptance criteria:**
  - [ADM-0134, ADM-0140, ADM-0144, ADM-0148, ADM-0149, ADM-0150, ADM-0160, ADM-0164, ADM-0165, ADM-0166, ADM-0169] Each listed torrent property row is shown and its value equals the value read from the reference torrent or the engine (total size, current upload speed, availability, selected files, piece count, piece size, creation time, info-hash, comment, creating app, trackers); tapping a value copies it.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00103, TC-00697 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-052 — Settings

- **Statement:** The download module shall provide these capabilities of "Settings" in A4 Torrent/P2P: Settings > Torrent: Download torrents; Settings > Torrent: Remove added torrents; Settings > Torrent: Incoming connections.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** ADM-0204, ADM-0216, ADM-0226
- **Acceptance criteria:**
  - [ADM-0204] With 'Download torrents' off, adding a torrent or magnet is refused with a message pointing to the setting; with it on, torrents start.
  - [ADM-0216] With 'Remove added torrents' on, a .torrent file in the watch folder is deleted after a successful add and kept when the add fails.
  - [ADM-0226] With 'Incoming connections' off, the client opens no listening port (port probe) and still downloads from outgoing peers.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00108, TC-00698, TC-00699, TC-00700 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-053 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in A4 Torrent/P2P: Mainline DHT (BEP 5); Local Peer Discovery (LSD); Default / auto-added tracker list; Manual announce; Torrent queueing; Global upload / download limits; Upload speed for seeding. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 7 · **Release:** R1b (7)
- **Source row IDs:** A-0306, A-0310, A-0316, A-0322, A-0370, A-0374, A-0375 (Correction round 3 (2026-11-18) removed: ADM-0236 — UI copy, not a feature (RT-OBJ-003); ADM-0237 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - [A-0306, A-0310] With DHT on, a trackerless magnet resolves on the DHT test network; with LSD on, a peer on the same LAN is found without a tracker; each switch off stops that discovery (packet capture).
  - [A-0316] The default tracker list is added to new torrents when enabled, and not when disabled; the list is user-editable.
  - [A-0322] 'Announce' sends an immediate announce to every tracker of a running torrent (tracker log shows it within 2 s).
  - [A-0370] With a maximum of K active torrents, never more than K download at once over a one-hour run; the next torrent in queue order starts when one finishes.
  - [A-0374, A-0375] Global download and upload limits and the per-torrent upload speed for seeding hold within the PS-14 tolerance on the reference swarm.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - [UI copy, RT-OBJ-003] The attached messages ADM-0236, ADM-0237 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [ADM-0236, ADM-0237] The states 'checking files' and 'torr.
- **Test reference:** TC-00113, TC-00701, TC-00702, TC-00703, TC-00704, TC-00705, TC-00706 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-054 — Sources and metadata

- **Statement:** The download module shall provide these capabilities of "Sources and metadata" in A4 Torrent/P2P: Add by bare info-hash; Auto-follow downloaded .torrent; Magnet metadata options; BitTorrent v2 and hybrid torrents (BEP 52); Private torrents (BEP 27); WebTorrent (WebRTC peers).
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** A-0295, A-0296, A-0297, A-0299, A-0300, A-0303
- **Acceptance criteria:**
  - A bare info-hash, a magnet with metadata options and a downloaded .torrent (auto-follow) each start the right torrent; BitTorrent v2 and hybrid test torrents complete with piece-hash verification; private torrents (BEP 27) never use DHT, PeX or LSD (packet capture).
  - WebTorrent peers are re-checked for feasibility before build; if built, a WebRTC-only test peer serves pieces.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00114 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-353 — Sources and metadata — R3 part

- **Statement:** The download module shall provide these capabilities of "Sources and metadata" in A4 Torrent/P2P: Web seeding (BEP 19 / BEP 17).
- **Priority:** P1 · **Rows:** 1 · **Release:** R3 (1) · **Split from:** FR-054 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0302
- **Acceptance criteria:**
  - Web seeds (BEP 19/17) supply pieces over HTTP when no peers exist; a web seed serving wrong data is dropped after a piece-hash failure.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01069 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-055 — Trackers

- **Statement:** The download module shall provide these capabilities of "Trackers" in A4 Torrent/P2P: Multi-tracker tiers and UDP trackers; Edit trackers per torrent; Fetch tracker list from URL / subscription; Always contact all trackers; Tracker timing options; Report external IP to trackers; Do you want to add trackers to existing download?.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** A-0314, A-0315, A-0317, A-0318, A-0320, A-0321, ODM-0990
- **Acceptance criteria:**
  - Multi-tier and UDP trackers are announced to in tier order (or all at once when 'always contact all trackers' is on); edited tracker lists apply to the running torrent; a subscribed tracker list URL is fetched at its interval.
  - Tracker timing options and 'report external IP' change the announce requests as set (tracker log); the prompt to add trackers to an existing torrent appears when a duplicate is added.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00707 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-056 — Transport and connectivity

- **Statement:** The download module shall provide these capabilities of "Transport and connectivity" in A4 Torrent/P2P: Proxy for peers and trackers; IP filter / blocklists; Peer-request speed threshold; QoS / ToS / DSCP marking; Wi-Fi-only and network/battery rules for torrents.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** A-0331, A-0335, A-0339, A-0341, A-0411 (A-0342 EXCLUDED 2026-11-18)
- **Acceptance criteria:**
  - Peer and tracker traffic go through the configured proxy when enabled (proxy-leak test for the torrent engine: 0 direct peer connections); IP filter / blocklists block every listed address (test peer in the list cannot connect).
  - Wi-Fi-only and battery rules for torrents produce 0 torrent bytes on a forbidden network; QoS marking and the peer-request speed threshold are applied as set.
  - Refusal rule (circumvention correction 2026-11-18): the client always announces its own peer-ID prefix and client name (or none in anonymous mode); there is no setting to impersonate another client to a tracker (A-0342 restricted or infeasible; NFR-LEG-03).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00116 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-057 — Files and download control

- **Statement:** The download module shall provide these capabilities of "Files and download control" in A4 Torrent/P2P: File and folder priorities; Change selection and priority mid-download; First and last piece priority; Streaming while downloading; Rename files inside a torrent; Remove unselected files on completion; Verification options; Disk pre-allocation for torrents; Incomplete-download handling; Move on completion / move storage; SAF / SD-card storage for torrents; Add-torrent dialog options; .torrent file archiving; Safe torrent removal; Stop torrent at zero speed; Max open files; Completion hook after hash check; Regex filter for feed items; Feed refresh interval; RSS refresh interval. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 20 · **Release:** R2 (20)
- **Source row IDs:** A-0345, A-0346, A-0348, A-0349, A-0350, A-0351, A-0353, A-0355, A-0356, A-0357, A-0359, A-0364, A-0365, A-0366, A-0367, A-0368, A-0410, FLD-0071, FLD-0074, TTL-0062 (added in Correction round 3 (2026-11-18): FLD-0071, FLD-0074, TTL-0062)
- **Acceptance criteria:**
  - File priorities, first/last-piece priority and mid-download selection changes are honoured: unselected or 'skip' files receive 0 bytes beyond shared pieces; streaming while downloading lets a video play before completion.
  - Renaming files inside a torrent, removing unselected files on completion, move on completion and SAF/SD storage all end with the files where expected and verified by piece hash; disk pre-allocation follows the allocation rules of FR-013.
  - Safe torrent removal asks whether to delete data; .torrent archiving keeps a copy when enabled; incomplete-download handling uses the incomplete folder and suffix as set.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - [FLD-0071, FLD-0074, TTL-0062] A feed item is downloaded only if it matches the user's regular expression; the feed is refreshed at the set interval (minimum and maximum enforced) and not more often (request log at the test server).
- **Test reference:** TC-00117, TC-01108 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01108.

#### FR-354 — Files and download control — R3 part

- **Statement:** The download module shall provide these capabilities of "Files and download control" in A4 Torrent/P2P: Categories with save paths; Tags / labels.
- **Priority:** P1 · **Rows:** 2 · **Release:** R3 (2) · **Split from:** FR-057 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0360, A-0361
- **Acceptance criteria:**
  - Categories with save paths and tags/labels: a torrent assigned a category is saved under that category's path; filtering by tag returns exactly the tagged torrents.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01070 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-058 — Queueing

- **Statement:** The download module shall provide these capabilities of "Queueing" in A4 Torrent/P2P: Seeding items detached from the download limit. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes Force start [A-0371, moved to FR-063 (P1 → P2; tier T1 → T2)].)
- **Priority:** P1 · **Rows:** 1 · **Release:** R2 (1)
- **Source row IDs:** A-0372 (Correction round 3 (2026-11-18) removed: A-0373 — moved to FR-063 (P2, R3)) (Board ruling D-088 (2026-11-18): removed A-0371 — moved to FR-063 (P1 → P2; tier T1 → T2))
- **Acceptance criteria:**
  - Force start runs a torrent outside the queue limit; seeding items detached from the download queue do not take download slots; pausing the whole session pauses every torrent within 1 s and resumes them with fast-resume data intact.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00118 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-059 — RSS

- **Statement:** The download module shall provide these capabilities of "RSS" in A4 Torrent/P2P: Per-feed storage path; Remove old feed items; Export / import feeds.
- **Priority:** P1 · **Rows:** 3 · **Release:** R3 (3)
- **Source row IDs:** FLD-0072, FLD-0075, TTL-0066
- **Acceptance criteria:**
  - Per-feed storage paths, removal of old feed items after the set age, and export/import of feeds work as labelled (round-trip test of the feed list).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00708 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-060 — Torrent settings

- **Statement:** The download module shall provide these capabilities of "Torrent settings" in A4 Torrent/P2P: Disable torrent support; Use random port; Set port number; Display peer info; Automatically add trackers to duplicate torrents; Validate HTTPS tracker certificates; Enable μTP; Make folder view the default view for torrent file selection; Maximum number of connections; Maximum number of peers; Separate disk thread; Verify pieces from memory: largest piece; Merge disk writes: buffer size.
- **Priority:** P1 · **Rows:** 13 · **Release:** R2 (1); held pending DT-002 (D-079) (12)
- **Source row IDs:** ODM-0091, ODM-0093, ODM-0094, ODM-0099, ODM-0100, ODM-0101, ODM-0105, ODM-0109, ODM-0114, ODM-0115, ODM-0118, ODM-0119, ODM-0120
- **Acceptance criteria:**
  - Each torrent setting (disable support, random or set port, μTP, peer info display, auto-add trackers to duplicates, HTTPS tracker certificate validation, maximum connections and peers, disk thread, piece verification and write merging) changes engine behaviour as labelled, verified by one scripted case per setting on the reference swarm.
  - With HTTPS tracker validation on, a tracker with an invalid certificate is refused (NFR-SAF-02).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0091, ODM-0093, ODM-0094, ODM-0099, ODM-0101, ODM-0105, ODM-0109, ODM-0114, ODM-0115, ODM-0118, ODM-0119, ODM-0120 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00120 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-061 — Details

- **Statement:** The download module shall provide these capabilities of "Details" in A4 Torrent/P2P: Pause; Sort; Sort: Default; Sort: Name desc; Sort: Name asc; Sort: Size desc; Sort: Size asc; Sort: Progress asc; Copy magnet link; Save torrent file; Files; Download finished before your file changes were applied.
- **Priority:** P1 · **Rows:** 12 · **Release:** held pending DT-002 (D-079) (12)
- **Source row IDs:** ODM-0708, ODM-0709, ODM-0710, ODM-0711, ODM-0712, ODM-0713, ODM-0714, ODM-0716, ODM-0720, ODM-0721, ODM-0987, ODM-0993
- **Acceptance criteria:**
  - The torrent details actions (pause, sort orders, copy magnet link, save torrent file, files view) work on the reference torrent: the copied magnet re-adds the same info-hash; the saved .torrent is byte-identical to the original metadata.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0708, ODM-0709, ODM-0710, ODM-0711, ODM-0712, ODM-0713, ODM-0714, ODM-0716, ODM-0720, ODM-0721, ODM-0987, ODM-0993 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00709 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-062 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A4 Torrent/P2P: DHT tuning options; Peer Exchange (PEX) toggle; Seed mode and share mode; Built-in browser, file manager and Wi-Fi transfer in a torrent app; Availability and Last seen complete; Remove leftover part files; Torrents; Pick torrent; Select files; Select all; Search file names; Use custom search app; Torrent statistics and peer views. (Board ruling D-091 (2026-11-18): removes Select files [ODM-0859, moved to FR-063 (P2, R3): XDM desktop evidence, T2; D-079 hold no longer applies (D-091 (1))].)
- **Priority:** P1 · **Rows:** 12 · **Release:** R2 (7); held pending DT-002 (D-079) (5)
- **Source row IDs:** A-0307, A-0309, A-0384, A-0409, FDM-0080, ODM-0463, ODM-0783, ODM-0811, ODM-0982, ODM-0983, TTL-0047, A-0392 (Correction round 4 (Verifier with PR, 2026-11-18): A-0392 added from FR-050, IR4-04) (Board ruling D-091 (2026-11-18): removed ODM-0859 — moved to FR-063 (P2, R3): XDM desktop evidence, T2; D-079 hold no longer applies (D-091 (1)))
- **Acceptance criteria:**
  - DHT tuning, PeX toggle, seed mode and share mode change engine behaviour as labelled (packet capture shows PeX messages only when on); 'remove leftover part files' deletes only the app's own part files.
  - Availability and 'last seen complete' match the engine's values and are hidden once the torrent is finished; 'use custom search app' hands the query to the chosen app and the app itself performs no content search (A-0399 stays excluded).
  - [A-0392] (Correction round 4 (Verifier with PR, 2026-11-18)) The peer list (address, client name, flags, rates) and the piece map match the engine's own peer and piece state at the moment of display.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0409) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0463, ODM-0783, ODM-0811, ODM-0982, ODM-0983 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00710, TC-00694 (TC-00694 moved here with A-0392 in correction round 4) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-091 (2026-11-18): ODM-0859 removed from TC-00122 and TC-00710.

#### FR-355 — Other P1 features of this category — R3 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A4 Torrent/P2P: Granular limits (torrent / tag / peer / network); Torrent creation; RSS auto-download (broadcatching).
- **Priority:** P1 · **Rows:** 3 · **Release:** R3 (3) · **Split from:** FR-062 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0377, A-0386, A-0398
- **Acceptance criteria:**
  - Granular limits per torrent, tag and peer hold within the PS-14 tolerance; torrent creation produces a .torrent whose info-hash matches a reference tool for the same files and piece size; RSS auto-download rules add exactly the matching feed items once (no duplicates).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01071 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-063 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 30 P2 capabilities of A4 Torrent/P2P listed here, each as described in its baseline row: Swarm merging; Vuze DHT (second DHT); Swarm discoveries; Cloud / video-site search integration; Licensed content portal; SSL torrents; Tracker exchange (lt_trackers); NAT hole punching (BEP 55); Tracker health checks / probing; Tracker status filter; Embedded tracker; Cookies for tracker / site downloads; IPv6 peers, trackers and DHT; Network interface / IP binding (VPN binding); VPN detection and integration; Peer banning; Tor for metadata traffic; Tracker / web-seed security options; Automatic torrent management; Disk I/O tuning; Alternative limits and bandwidth scheduler; Capacity limits (overall transfer caps); Super-seeding (BEP 16); Upload slot and choking policy; Deep swarm diagnostics; GeoIP peer flags and hostnames; Power management while torrents are active; Magnet file-index selection (BEP 53); File-type and magnet association switches; Pause / resume whole session. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Force start; Reannounce when IP or port changes; Limits against malformed `.torrent` files; Custom DHT bootstrap nodes; Outgoing connection rate and peer request tuning; Start session paused; Hashing threads / asynchronous piece hashing; Resume-data storage type; RSS smart episode filter and repack / proper handling; RSS rule cloning and per-feed refresh interval; Skip hash check when adding a torrent; Torrent content layout on add (Original / Subfolder / NoSubfolder); Stop condition on add (after metadata received / after files checked).) (Board ruling D-091 (2026-11-18): adds Select files; Magnet file-selection window with a timeout; download all files if no choice is made.)
- **Priority:** P2 · **Rows:** 45 · **Release:** R3 (45)
- **Source row IDs:** A-0305, A-0308, A-0313, A-0401, A-0408, A-0301, A-0311, A-0312, A-0319, A-0323, A-0324, A-0325, A-0330, A-0332, A-0333, A-0336, A-0337, A-0340, A-0362, A-0369, A-0376, A-0378, A-0383, A-0385, A-0393, A-0394, A-0396, A-0298, A-0395, A-0373, A-0371, S-0052, S-0053, S-0054, S-0055, S-0056, S-0057, S-0058, S-0059, S-0060, S-0077, S-0078, S-0079, ODM-0859, S-0106 (added in Correction round 3 (2026-11-18): A-0395, A-0373) (Board ruling D-088 (2026-11-18): added A-0371, S-0052, S-0053, S-0054, S-0055, S-0056, S-0057, S-0058, S-0059, S-0060, S-0077, S-0078, S-0079) (Board ruling D-091 (2026-11-18): added ODM-0859, S-0106)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Reference swarms (legal test torrents on a local tracker and DHT test network) complete with 100% piece-hash verification, from both .torrent and magnet.
  - Provisional, category level (correction round 1): File selection: 0 bytes of unselected files are written beyond pieces shared with selected files.
  - Provisional, category level (correction round 1): Upload and download limits, ratio and seeding-time limits are respected within the PS-14 tolerance; seeding stops at the limit.
  - Provisional, category level (correction round 1): Torrent state (pieces, priorities, trackers) survives process death and reboot: resume re-checks only unverified pieces.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0401, A-0408, A-0311, A-0312, A-0385) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows A-0371, S-0052, S-0053, S-0054, S-0055, S-0056, S-0057, S-0058, S-0059, S-0060, S-0077, S-0078, S-0079 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) Added rows ODM-0859, S-0106 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** TC-00115, TC-00098, TC-00118, TC-00696 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00098, TC-00118, TC-00696.

#### FR-064 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 6 P4 capabilities of A4 Torrent/P2P listed here, each as described in its baseline row: I2P torrents; Publishing feeds; Decentralized chat, ratings and comments; Content replication plugin; Plugin architecture. (Board ruling D-088 (2026-11-18): adds Media transcoding of downloaded torrent content (BiglyBT); DLNA browsing and sending to devices (BiglyBT); removes Media conversion and device casting [A-0405, umbrella header, split into S-0089, S-0090 (D-088 (2))].)
- **Priority:** P4 · **Rows:** 7 · **Release:** Unscheduled (7)
- **Source row IDs:** A-0304, A-0400, A-0402, A-0404, A-0406, S-0089, S-0090 (Board ruling D-088 (2026-11-18): added S-0089, S-0090; removed A-0405 — umbrella header, split into S-0089, S-0090 (D-088 (2)))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Reference swarms (legal test torrents on a local tracker and DHT test network) complete with 100% piece-hash verification, from both .torrent and magnet.
  - Provisional, category level (correction round 1): File selection: 0 bytes of unselected files are written beyond pieces shared with selected files.
  - Provisional, category level (correction round 1): Upload and download limits, ratio and seeding-time limits are respected within the PS-14 tolerance; seeding stops at the limit.
  - Provisional, category level (correction round 1): Torrent state (pieces, priorities, trackers) survives process death and reboot: resume re-checks only unverified pieces.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0089, S-0090 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: A5 Cloud, hosters, debrid, remote control and sync

#### FR-065 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in A5 Cloud, hosters, debrid, remote control and sync: Intent API to add a download.
- **Priority:** P0 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** A-0506
- **Acceptance criteria:**
  - [A-0506] An intent to the add-download entry with the ADM-compatible extras (link list with name separators, target folder, HTTP headers bundle) creates the same tasks, names, folder and headers as ADM does for the same intent (fixture calls side by side, NFR-COMP-07); the user sees and confirms the add (NFR-SAF-04).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00126, TC-00711 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-066 — Cloud storage

- **Statement:** The download module shall provide these capabilities of "Cloud storage" in A5 Cloud, hosters, debrid, remote control and sync: Google Drive file and folder download; MEGA public file and folder links. (Board ruling D-088 (2026-11-18): removes Dropbox download [A-0416, moved to FR-071 (P1 → P2; tier T1 → T3)]; MEGA account, cloud drive and transfer quota [A-0418, moved to FR-071 (P1 → P2; tier T1 → T3)].)
- **Priority:** P1 · **Rows:** 2 · **Release:** R4 (2)
- **Source row IDs:** A-0412, A-0417 (Board ruling D-088 (2026-11-18): removed A-0416 — moved to FR-071 (P1 → P2; tier T1 → T3); A-0418 — moved to FR-071 (P1 → P2; tier T1 → T3))
- **Acceptance criteria:**
  - Google Drive, Dropbox and MEGA public links and account downloads complete against the provider's sandbox or a recorded fixture with a SHA-256 match; tokens are stored per NFR-SAF-01 and revoking access in the app removes them.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified () are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00127, TC-01144 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). (Board ruling D-093 (2026-11-19)): added TC-01144 (NFR-SAF-03 R4 part: cloud OAuth tokens; tests criterion 1).

#### FR-067 — Remote control of other tools

- **Statement:** The download module shall provide these capabilities of "Remote control of other tools" in A5 Cloud, hosters, debrid, remote control and sync: aria2 remote client (JSON-RPC); Multiple server profiles; Remote connection methods; Remote notification service; DirectDownload from server to phone; Transmission remote (RPC); Remote start on PC from Android app. (Board ruling D-088 (2026-11-18): adds Send captured items to a user HTTP endpoint.)
- **Priority:** P1 · **Rows:** 8 · **Release:** R3 (8)
- **Source row IDs:** A-0461, A-0462, A-0463, A-0465, A-0466, A-0468, A-0475, S-0070 (Board ruling D-088 (2026-11-18): added S-0070)
- **Acceptance criteria:**
  - The aria2 JSON-RPC and Transmission RPC remote clients drive a local aria2c / transmission-daemon: add, pause, resume and remove reflect on the server within 2 s; several server profiles are kept; RPC secrets are stored per NFR-SAF-01.
  - Remote notifications, direct download from server to phone and remote start on a PC work against the local test server, with the chosen connection method (LAN, TLS).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS).; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - [S-0070] (Board ruling D-088 (2026-11-18)) Captured items are sent to a user-set HTTP endpoint with the chosen method (GET, POST or PUT), body and header templates, automatically or by hand; HTTPS is the default and plain HTTP needs an explicit choice (§24).
- **Test reference:** TC-00712, TC-01130 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01130.

#### FR-068 — Served API and web UI

- **Statement:** The download module shall provide these capabilities of "Served API and web UI" in A5 Cloud, hosters, debrid, remote control and sync: JSON-RPC / XML-RPC / WebSocket server; RPC authentication and TLS; RPC CORS and request-size limits; RPC method set and notifications; Caller-chosen download ID; aria2-compatible RPC served by the app; REST API with token; MCP endpoint for AI agents; Torrent web UI and remote API served by the client; Compatibility with existing remotes; Daemon / thin-client split.
- **Priority:** P1 · **Rows:** 11 · **Release:** R3 (11)
- **Source row IDs:** A-0478, A-0479, A-0480, A-0481, A-0482, A-0483, A-0484, A-0485, A-0487, A-0488, A-0489
- **Acceptance criteria:**
  - The served APIs (aria2-compatible JSON-RPC/XML-RPC/WebSocket, REST, torrent web UI, MCP endpoint) are off by default, bind to the LAN only when enabled, and refuse calls without the token: 100% of unauthenticated calls return 401 (NFR-SAF-02); CORS and request-size limits are enforced.
  - AriaNg and at least one other existing aria2 remote drive the app unmodified (R3 exit criterion); the RPC method set and notifications match the aria2 manual list the API specification adopts; a caller-chosen download ID is kept.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Safe network connections (TLS) (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00129 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-069 — Cross-device

- **Statement:** The download module shall provide these capabilities of "Cross-device" in A5 Cloud, hosters, debrid, remote control and sync: Export / import an unfinished download; Portable session file. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 2 · **Release:** R3 (2)
- **Source row IDs:** A-0497, A-0500 (Correction round 3 (2026-11-18) removed: A-0498 — retired ID)
- **Acceptance criteria:**
  - An unfinished download exported to a file and imported on a second phone continues from its offsets with a SHA-256 match (validator checked); a link sent from another edition or device is received into the add sheet; a portable session file restores the queue.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00713 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-356 — Cross-device — R4 part

- **Statement:** The download module shall provide these capabilities of "Cross-device" in A5 Cloud, hosters, debrid, remote control and sync: Cloud backup and restore of app data. (Board ruling D-088 (2026-11-18): adds Multi-device library and task sync (PC, phone, TV, NAS).)
- **Priority:** P1 · **Rows:** 2 · **Release:** R4 (2) · **Split from:** FR-069 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0499, S-0011 (Board ruling D-088 (2026-11-18): added S-0011)
- **Acceptance criteria:**
  - Cloud backup and restore of app data, if built, is a user export under NFR-SAF-01: credentials and cookies are left out unless the user opts in and sets an export password (the file is then encrypted) (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export); restore restores the list and settings field by field.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - [S-0011] (Board ruling D-088 (2026-11-18)) Library and task state (list, progress, categories) sync between two phones of the same user through the sync channel chosen at scheduling time, without a vendor account; conflicting edits keep both versions. Class E source: re-checked before scheduling.
- **Test reference:** TC-01072, TC-01126 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01126.

#### FR-070 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A5 Cloud, hosters, debrid, remote control and sync: Pair by scanning a QR code; Automatically connect at start-up; Local-only actions hidden during a remote session; UPnP for web interface port. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 4 · **Release:** R3 (4)
- **Source row IDs:** FDM-0272, FDM-0273, FDM-0276, TTL-0056 (added in Correction round 3 (2026-11-18): FDM-0276, TTL-0056)
- **Architecture:** DEFERRED. The `hosters`/`sync` modules are outside Wave 1 depth; this FR is designed when its release is planned (System_Architecture §13.1; alignment decision OD-8 in `PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-8, approved by the sponsor in D-078; it replaced designing `hosters`/`sync` now). The priority and release are unchanged.
- **Acceptance criteria:**
  - Pairing by QR code connects the remote client to the app only after the user confirms on both sides; 'connect at start-up' reconnects to the last paired server.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - [FDM-0276, TTL-0056] During a remote session, actions that only work locally are hidden; UPnP mapping of the web-interface port is off by default and needs the user's explicit choice (NFR-SAF-02 served-API rule).
- **Test reference:** TC-00714, TC-01110 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01110.

#### FR-357 — Other P1 features of this category — R2 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A5 Cloud, hosters, debrid, remote control and sync: Wifi only.
- **Priority:** P1 · **Rows:** 1 · **Release:** held pending DT-002 (D-079) (1) · **Split from:** FR-070 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** ODM-1038
- **Architecture:** DEFERRED. The `hosters`/`sync` modules are outside Wave 1 depth; this FR is designed when its release is planned (System_Architecture §13.1; alignment decision OD-8 in `PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-8, approved by the sponsor in D-078; it replaced designing `hosters`/`sync` now). The priority and release are unchanged.
- **Acceptance criteria:**
  - The remote-control 'Wi-Fi only' option blocks remote-control traffic on cellular (traffic counter).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-1038 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01073 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-358 — Other P1 features of this category — R4 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A5 Cloud, hosters, debrid, remote control and sync: Source extensions / add-ons for sites.
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-070 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0441
- **Architecture:** DEFERRED. The `hosters`/`sync` modules are outside Wave 1 depth; this FR is designed when its release is planned (System_Architecture §13.1; alignment decision OD-8 in `PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-8, approved by the sponsor in D-078; it replaced designing `hosters`/`sync` now). The priority and release are unchanged.
- **Acceptance criteria:**
  - Source extensions/add-ons for sites install only from the plugin system of R4 with its permission list shown before install; an add-on that fails to load does not affect other downloads.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01074 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-071 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 25 P2 capabilities of A5 Cloud, hosters, debrid, remote control and sync listed here, each as described in its baseline row: Cloud-relayed remote control without port forwarding; MediaFire links; Free-hoster handling; Premium / multi-hoster account manager; Account usage rules; Per-plugin settings; One-click hosting downloads with stored credentials; Container files (DLC / CCF / RSDF and others); Click'n'Load 2 listener; Google Workspace document export; Drive public links, abuse flag and quota handling; OneDrive / SharePoint download; pCloud; Telegram file downloads; OAuth client patterns; Real-Debrid: cloud torrents; Debrid streaming / transcode links; Device-friendly debrid authentication; New-location login verification; Cache check (instant availability); Push finished downloads to other clouds; Supported-host detection; Only-premium mode. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Dropbox download; MEGA account, cloud drive and transfer quota; Premiumize: cloud transfers (create from URI or file, list, retry, delete, folders, zip); TorBox: torrent and Usenet downloads (requestdl, async create, queued over-limit items, RSS); removes Premiumize: transfers and direct download [A-0434, umbrella header, split into S-0096, S-0097 (D-088 (2))]; TorBox: torrents, Usenet and web downloads [A-0436, umbrella header, split into S-0098, S-0099 (D-088 (2))].)
- **Priority:** P2 · **Rows:** 27 · **Release:** R4 (17); not scheduled until legal review (10: A-0449, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, S-0096, S-0098)
- **Source row IDs:** A-0501, A-0419, A-0442, A-0443, A-0444, A-0445, A-0448, A-0449, A-0450, A-0413, A-0414, A-0415, A-0420, A-0421, A-0423, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, A-0447, A-0416, A-0418, S-0096, S-0098 (A-0428, A-0431, A-0439 EXCLUDED 2026-11-18) (added in Correction round 3 (2026-11-18): A-0447) (Board ruling D-088 (2026-11-18): added A-0416, A-0418, S-0096, S-0098; removed A-0434 — umbrella header, split into S-0096, S-0097 (D-088 (2)); A-0436 — umbrella header, split into S-0098, S-0099 (D-088 (2)))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each provider or remote API flow passes against the provider's sandbox or recorded fixtures; failures are reported with the provider's reason.
  - Provisional, category level (correction round 1): Tokens and passwords meet NFR-SAF-01; revoking a token in the app removes it from storage (verified by storage inspection on a debug build).
  - Provisional, category level (correction round 1): Served APIs (RPC, web UI) are off by default, bound to localhost or LAN only when enabled, and require authentication (NFR-SAF-02).
  - Refusal rule (circumvention correction 2026-11-18): no hoster link is unlocked, unrestricted or turned into a premium link through a debrid service, and no protected link container is decrypted through a provider (A-0428, A-0431, A-0439 EXCLUDED; the direct-download part of S-0096 and the web-download part of S-0098 likewise). Free-hoster handling (A-0442) honours wait times and per-IP limits; premium and one-click hosting use only the user's own hoster accounts (A-0443, A-0448) (NFR-LEG-03). (Board ruling D-088 (2026-11-18): A-0434 replaced by its split children) (Board ruling D-088 (2026-11-18): A-0436 replaced by its split children)
  - Legal review (class c): the remaining debrid rows and the DLC/CCF/RSDF part of A-0449 are not scheduled until counsel's written opinion (SP-6; Legal_Restrictions_Report §5, R3).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; File integrity verification.; Secure credential storage; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0419, A-0444, A-0414, A-0421) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [A-0447] Only-premium mode uses only the user's own premium hoster accounts (not app payment; final check NF-6); it never unlocks links through a debrid service (X-8).
  - (Board ruling D-088 (2026-11-18)) Added rows A-0416, A-0418, S-0096, S-0098 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-088 (2026-11-18)) S-0096, S-0098: legal review required before scheduling (class (c), 07_FEASIBILITY/Circumvention_Exclusions.md); the unlocking parts of the same services are EXCLUDED (D-082 (2)).
- **Test reference:** TC-01116 (`Test_Case_Inventory_staging.csv`) Correction round 3 (2026-11-18): added TC-01116.

#### FR-359 — Grouped P2 requirements — R3 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 23 P2 capabilities of A5 Cloud, hosters, debrid, remote control and sync listed here, each as described in its baseline row: External IP check; Captcha dialogs; Browser-based captcha solver (user solves); Remote captcha solving / relay (to the user's own device); Captcha quality rules and skip logic; MyJDownloader remote; MyJDownloader direct connection modes; Remote extraction and account management; Remote download to NAS / router / PC; Hand-off of torrents to another client; Self-hosted web UI / headless server; Web front-end for a download daemon; Local deprecated API port; Command-line switches; Upload manager / file sharing; qBittorrent remote (WebAPI v2); Synology Download Station remote; Deluge remote; NZBGet / SABnzbd remote; LocalSend-compatible LAN transfer; Nearby Connections transfer; Wi-Fi Direct / hotspot HTTP file server; Share installed apps offline. (Board ruling D-088 (2026-11-18): adds Remote-access secret generator (random 16-character token, masked field with brief reveal); WebUI hardening options; Login-failure ban and session timeout; Local-subnet authentication bypass; Publish captured items over MQTT.)
- **Priority:** P2 · **Rows:** 28 · **Release:** R3 (28) · **Split from:** FR-071 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** A-0453, A-0456, A-0457, A-0459, A-0460, A-0470, A-0471, A-0472, A-0476, A-0477, A-0486, A-0490, A-0491, A-0493, A-0505, A-0467, A-0469, A-0473, A-0474, A-0502, A-0503, A-0504, X-0024, S-0022, S-0061, S-0062, S-0063, S-0071 (Board ruling D-088 (2026-11-18): added S-0022, S-0061, S-0062, S-0063, S-0071)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each provider or remote API flow passes against the provider's sandbox or recorded fixtures; failures are reported with the provider's reason.
  - Provisional, category level (correction round 1): Tokens and passwords meet NFR-SAF-01; revoking a token in the app removes it from storage (verified by storage inspection on a debug build).
  - Provisional, category level (correction round 1): Served APIs (RPC, web UI) are off by default, bound to localhost or LAN only when enabled, and require authentication (NFR-SAF-02).
  - Refusal rule (circumvention correction 2026-11-18): every captcha is shown to the user, who solves it by hand; no paid, human-farm or automated captcha-solving service is ever contacted and no captcha is solved by the app (A-0458 EXCLUDED; NFR-LEG-03). A relayed captcha goes only to the same user's own device.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (A-0476, A-0477, A-0469, A-0473, A-0504, X-0024) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0022, S-0061, S-0062, S-0063, S-0071 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-072 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 4 P4 capabilities of A5 Cloud, hosters, debrid, remote control and sync listed here, each as described in its baseline row: Hoster and decrypter (link-crawler) plugin ecosystem; Remote control by chat (IRC / XMPP); Headless CLI download; Daemon and config-file options. (Board ruling D-088 (2026-11-18): adds Alternative WebUI; Dynamic DNS update.)
- **Priority:** P4 · **Rows:** 6 · **Release:** Unscheduled (6)
- **Source row IDs:** A-0440, A-0492, A-0494, A-0495, S-0064, S-0065 (A-0455 EXCLUDED 2026-11-18; A-0451 Automatic IP reconnect, A-0452 Reconnect timing and retries, A-0454 Reconnect methods and wizard EXCLUDED by Board ruling D-084 (2026-11-18) (1): IP reconnect to reset per-IP hoster limits is access-control circumvention, D-082 (2)) (Board ruling D-088 (2026-11-18): added S-0064, S-0065)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each provider or remote API flow passes against the provider's sandbox or recorded fixtures; failures are reported with the provider's reason.
  - Provisional, category level (correction round 1): Tokens and passwords meet NFR-SAF-01; revoking a token in the app removes it from storage (verified by storage inspection on a debug build).
  - Provisional, category level (correction round 1): Served APIs (RPC, web UI) are off by default, bound to localhost or LAN only when enabled, and require authentication (NFR-SAF-02).
  - Refusal rule (circumvention correction 2026-11-18): no built-in captcha OCR or other automated captcha solving (A-0455 EXCLUDED); no plug-in may defeat an access control, captcha or DRM ("decrypter" means link crawler only) (NFR-LEG-03).
  - Refusal rule (circumvention correction 2026-11-18, Board ruling D-084 (2026-11-18) (1); D-082 (2)): the product never changes, renews or requests a new IP address (router reconnect, UPnP or LiveHeader scripts, external reconnect programs, a reconnect wizard, or reconnect actions from the scheduler or the API) in order to reset a hoster's per-IP limit, wait time or free-download quota; it honours those limits (A-0442 boundary). A-0451, A-0452, A-0454, B-0728 and B-0730 are EXCLUDED as access-control circumvention (NFR-LEG-03). A plain reconnect after network loss (R-0039 back-off, FR-003 retry) is not affected. (Replaces the criterion "Legal review (class c): IP reconnect exists to reset a hoster's per-IP limit; not scheduled until counsel's opinion.")
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0492) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0064, S-0065 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: A6 Queues and concurrency

#### FR-073 — Concurrency

- **Statement:** The download module shall provide these capabilities of "Concurrency" in A6 Queues and concurrency: Maximum simultaneous downloads; Implicit waiting queue; Add to queue vs start now; Start all / stop all / pause all; Max simultaneous downloads per host; Separate concurrency cap on mobile data; Force download (bypass the limit).
- **Priority:** P0 · **Rows:** 7 · **Release:** R1a (7)
- **Source row IDs:** A-0509, A-0510, A-0511, A-0512, A-0513, A-0514, A-0518
- **Acceptance criteria:**
  - [A-0509, A-0510] With a limit of K simultaneous downloads, sampling every second over a one-hour soak never shows more than K running; extra tasks wait in 'queued' and start in queue order as slots free.
  - [A-0511] 'Start' begins the task now (within the limit) and 'Add' puts it in the queue without starting it.
  - [A-0512] Start all, stop all and pause all act on every eligible task within 1 s, from the main menu and from the notification.
  - [A-0513] With a per-host limit of H, no more than H tasks of the same host run at once while other hosts' tasks still use free slots.
  - [A-0514] On cellular, the separate mobile cap applies; switching to Wi-Fi raises the running count to the Wi-Fi cap without restarting tasks.
  - [A-0518] 'Force download' starts the chosen task above the limit, up to the configured extra slots; it does not count against the normal limit for other tasks.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (A-0512, A-0514) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00132, TC-00134, TC-00135, TC-00715, TC-00716, TC-00717, TC-00718, TC-01094, TC-01096, TC-00150, TC-00151, TC-00153, TC-00358, TC-00737, TC-00926 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00150, TC-00151, TC-00153, TC-00358, TC-00737, TC-00926.

#### FR-074 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in A6 Queues and concurrency: Manual reorder of the queue; Move to top / bottom.
- **Priority:** P0 · **Rows:** 2 · **Release:** R1a (2)
- **Source row IDs:** A-0543, A-0544
- **Acceptance criteria:**
  - [A-0543, A-0544] Manual reorder (drag, move up/down, to top/bottom) changes the real start order: in a scripted run, tasks start in the displayed order in 100% of cases, and the order survives a process kill.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (A-0543) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00137, TC-00139 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-075 — Concurrency

- **Statement:** The download module shall provide these capabilities of "Concurrency" in A6 Queues and concurrency: Independent limits for tasks, stream connections and BT peers; Auto-increase parallel downloads on low speed; Auto-tune concurrency from bandwidth; Limit the queue to one download at a time; Random delay between downloads; Pause slow downloads so others go first.
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** A-0515, A-0516, A-0517, A-0519, A-0520, A-0521
- **Acceptance criteria:**
  - Independent limits for tasks and stream connections hold over a one-hour soak; auto-increase and auto-tune of concurrency raise the number of running tasks only while total throughput rises and lower it when it falls (logged decisions with reason codes, FR X-1).
  - 'One download at a time', random delay between downloads and 'pause slow downloads so others go first' behave as labelled in scripted queues.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0521) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00719 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-076 — Multiple queues

- **Statement:** The download module shall provide these capabilities of "Multiple queues" in A6 Queues and concurrency: Multiple named queues; Periodic queue runs; Queue selection on add; Queue membership column and context actions; Download without a queue.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** A-0522, A-0525, A-0527, A-0528, A-0530
- **Acceptance criteria:**
  - Multiple named queues: a task belongs to at most one queue; queue selection on add, the queue membership column and 'download without a queue' are consistent; periodic queue runs start at their times (PS-18).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00720 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-077 — Per-queue settings

- **Statement:** The download module shall provide these capabilities of "Per-queue settings" in A6 Queues and concurrency: Simultaneous files per queue; Per-queue start / stop schedule; Start Now / Start Queue / Stop Queue controls; Clear all queue items. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** A-0532, A-0534, A-0540, A-0541 (Correction round 3 (2026-11-18) removed: A-0537 — retired ID)
- **Acceptance criteria:**
  - Per-queue simultaneous files, start/stop schedule, 'stop when empty', Start Now / Start Queue / Stop Queue and 'clear all queue items' act on that queue only; other queues are unchanged (scripted checks).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00721 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-078 — Ordering and priority

- **Statement:** The download module shall provide these capabilities of "Ordering and priority" in A6 Queues and concurrency: Queue position on add; Per-download priority; Pause the real download after metadata; Kept-results limit and purge.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** A-0545, A-0547, A-0551, A-0552
- **Acceptance criteria:**
  - Queue position on add and per-download priority decide start order in 100% of scripted cases; 'pause after metadata' stops a task after its probe and before the body; the kept-results limit purges the oldest finished results only.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0547) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00722 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-079 — Per-domain parts

- **Statement:** The download module shall provide these capabilities of "Per-domain parts" in A6 Queues and concurrency: Export data; Import data; Delete all.
- **Priority:** P1 · **Rows:** 3 · **Release:** held pending DT-002 (D-079) (3)
- **Source row IDs:** ODM-0595, ODM-0596, ODM-0597
- **Acceptance criteria:**
  - Per-domain part settings can be exported, imported (round trip identical) and deleted all at once.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0595, ODM-0596, ODM-0597 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00723 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-080 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in A6 Queues and concurrency: Enqueue / Reset (all or selected); Download dependencies between tasks (start B only after A succeeds); Dependency failure policy (cancel, skip or hold dependants); Priority classes with pre-emption and time-sharing inside a class.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** TDM-0163, R-0044, R-0045, R-0046
- **Acceptance criteria:**
  - Download dependencies: a dependent task starts only after the task it depends on completes; the dependency failure policy (cancel, skip, wait) is applied when that task fails; priority classes pre-empt lower classes with a checkpoint (no bytes lost); enqueue/reset act on all or selected tasks.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (R-0044, R-0045) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00724 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-081 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 17 P2 capabilities of A6 Queues and concurrency listed here, each as described in its baseline row: Main (one-time) download queue; Synchronization queue; Queues by category; Move items between queues; Packages / groups as queue units; Per-queue speed limit; Retry limit per file in a queue; Queue auto-advance; Start queues on app launch; One-file-per-site queue recipe; Stop mark / stop after current download; Exclude from queue; Start options per item; Request-start rate limit (transfers per time unit); Parallel transfers with a cap and multiplexing preference; Per-site sequential command queue with at / repeat scheduling; Separate limits for checkers (metadata probes) and transfers. (Board ruling D-088 (2026-11-18): adds Queue option to download the bottom of the list first (reverse order); Fixed wait time between queue items; Offline mode, including start in offline mode.)
- **Priority:** P2 · **Rows:** 20 · **Release:** R3 (20)
- **Source row IDs:** A-0523, A-0524, A-0526, A-0529, A-0531, A-0533, A-0535, A-0538, A-0539, A-0542, A-0548, A-0549, A-0550, R-0024, R-0026, R-0040, R-0047, S-0032, S-0036, S-0039 (Board ruling D-088 (2026-11-18): added S-0032, S-0036, S-0039)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): With a concurrency limit K, sampling every second over a one-hour soak never shows more than K active tasks.
  - Provisional, category level (correction round 1): Queue order and priority are honoured in 100% of scripted cases, including after process death and reboot.
  - Provisional, category level (correction round 1): Start-all / stop-all act on every eligible task within one UI refresh.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (A-0549, A-0550) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0032, S-0036, S-0039 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B1 Link capture and adding downloads

#### FR-082 — Share and open-with

- **Statement:** The download module shall provide these capabilities of "Share and open-with" in B1 Link capture and adding downloads: Share-sheet target for links (ACTION_SEND); Share multiple items (ACTION_SEND_MULTIPLE); Open-with handler for http/https links (ACTION_VIEW); magnet: link handler; .torrent file association; Share a web page to the built-in browser; Disable link handler / Editor from system; Non-direct link opens in built-in browser.
- **Priority:** P0 · **Rows:** 8 · **Release:** R1a (8)
- **Source row IDs:** B-0001, B-0002, B-0003, B-0006, B-0007, B-0008, B-0015, B-0022
- **Acceptance criteria:**
  - [B-0001, B-0002] A link shared from Chrome, Firefox, Samsung Internet and a messaging app (single share and multi-item share) opens the add sheet with every link listed; text with one link inside is parsed to that link.
  - [B-0003] The app appears in the 'open with' chooser for http/https links; choosing it opens the add sheet with the link.
  - [B-0006, B-0007] A magnet link and a .torrent file opened from another app open the torrent-add screen.
  - [B-0008] A page URL shared to the built-in browser entry opens that page in the in-app browser.
  - [B-0015] With the link handler disabled in settings, the app no longer appears for http/https links (chooser check) and re-appears when enabled.
  - [B-0022] A link that returns HTML instead of a file opens the page in the built-in browser so the user can get a direct link, instead of saving the HTML as the file.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00146, TC-00149, TC-00725, TC-00726, TC-00727, TC-00728, TC-00729, TC-01097, TC-00490, TC-01045 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00490, TC-01045.

#### FR-083 — Add-download dialog

- **Statement:** The download module shall provide these capabilities of "Add-download dialog" in B1 Link capture and adding downloads: Multi-line link entry (one link per line); Quick auto-add without editor; Per-download destination folder; Per-download Scheduler option; Checksum field in the add dialog; Duplicate-link dialog on add; Resume-unsupported warning; Category picker and recent folders; Rename before download / keep original name; Open page URL from editor. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 10 · **Release:** R1a (10)
- **Source row IDs:** B-0063, B-0067, B-0069, B-0075, B-0076, B-0087, B-0088, B-0093, B-0096, B-0098 (Correction round 3 (2026-11-18) removed: B-0083 — duplicate, merged into A-0246; B-0089 — duplicate, merged into A-0511)
- **Acceptance criteria:**
  - [B-0063] Pasting several links, one per line (HTTP, HTTPS, magnet), creates one entry per valid line; invalid lines are shown, not dropped silently.
  - [B-0067] With quick auto-add on, a captured link is added with the default settings without showing the editor, and a confirmation is shown or announced.
  - [B-0069, B-0093] The folder and category chosen in the add sheet are where the file is saved; recent folders list the last used folders; 'save as default' changes the default for later adds.
  - [B-0075] A per-download schedule set in the add sheet starts the task at that time (within PS-18) and not before.
  - [B-0076] An expected hash entered at add time is verified at completion (see FR-004 criteria).
  - [B-0087] Adding a duplicate link shows the duplicate choices and applies the chosen one (see FR-005).
  - [B-0088] When the probe shows no Range support, the add sheet warns 'cannot resume or pause' before start; the task row keeps the resume indicator 'No'.
  - [B-0096] A name typed before start is used for the file; 'keep original name' uses the server name (Content-Disposition, then URL).
  - [B-0098] 'Open page URL' opens the source page of the link in the built-in browser.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification.; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0075) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [B-0083] A proxy picked at add time is used by that task o | - [B-0089] 'Download later' adds the task paused; it does no.
- **Test reference:** TC-01085, TC-00153, TC-00730, TC-00731, TC-00732, TC-00733, TC-00735, TC-00736, TC-00738, TC-00739, TC-00150, TC-00151 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00734, TC-00737 (retired or moved); added TC-00150, TC-00151.

#### FR-084 — Import and export of link lists

- **Statement:** The download module shall provide these capabilities of "Import and export of link lists" in B1 Link capture and adding downloads: Import links from a text file; Import screen tools: Stop, Sorting, Delete duplicates; Export links / downloads to a text file.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** B-0117, B-0118, B-0120
- **Acceptance criteria:**
  - [B-0117] Importing a text file with mixed content adds every URL found and lists them for review before adding.
  - [B-0118] On the import screen, Stop halts parsing, Sorting orders the list, and 'Delete duplicates' leaves one entry per identical URL.
  - [B-0120] 'Export downloads in txt file' writes one URL per line for the selected scope; re-importing that file recreates the same URL list.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00157, TC-00740, TC-00741, TC-00742 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-085 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in B1 Link capture and adding downloads: Code: text encoding: CP1251 fallback when reading link lists / names; Background clipboard monitoring; Batch pattern downloader with * placeholder; Letter ranges in batch patterns; Launcher app shortcut "Add download"; Quick Settings tile as capture entry.
- **Priority:** P0 · **Rows:** 6 · **Release:** R1a (6)
- **Source row IDs:** ADM-0552, B-0029, B-0110, B-0111, B-0166, B-0167
- **Acceptance criteria:**
  - [ADM-0552] Link lists and names in CP1251 (fixture without a byte-order mark) are decoded correctly when UTF-8 decoding fails; UTF-8 input is never re-decoded.
  - [B-0029] Clipboard capture works in the platform-compliant form: on Android 10+ a copied URL is offered when the app comes to the foreground (no background clipboard read); the ADM setting name is kept and its behaviour is explained.
  - [B-0110, B-0111] A batch pattern with a numeric range (with zero-padded width) or a letter range expands to exactly the expected list (fixture patterns with known output).
  - [B-0166, B-0167] The 'Add download' launcher shortcut and the Quick Settings tile open the add sheet (with the clipboard link pre-filled when one is present).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (ADM-0552) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00159, TC-00161, TC-00743, TC-00744, TC-00745 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-086 — Share and open-with

- **Statement:** The download module shall provide these capabilities of "Share and open-with" in B1 Link capture and adding downloads: ftp:// link handler; sftp:// link handler; Text-selection action (PROCESS_TEXT); Shared text file of links as batch input; Download card drawn over the sharing app; Extra share entry "download immediately"; Terminal entry in share menu; Keep download card on top (display over apps); Set as default BitTorrent client; Automatic interception of downloads started in other apps; Companion link-interceptor add-on app; Special page mode for shared pages; Block page-only downloads; Media discovery on a shared web page; File-types list for automatic capture; Saved links for later; Cross-edition link hand-off. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 17 · **Release:** R2 (17)
- **Source row IDs:** B-0004, B-0005, B-0009, B-0010, B-0011, B-0012, B-0013, B-0014, B-0016, B-0020, B-0021, B-0023, B-0024, B-0025, B-0026, B-0028, B-0027 (added in Correction round 3 (2026-11-18): B-0027)
- **Acceptance criteria:**
  - Each extra capture entry (ftp:// and sftp:// handlers, PROCESS_TEXT action, shared text file of links, 'download immediately' share entry, default BitTorrent client switch, companion interceptor, special page mode) delivers the link or links to the add flow; the user sees what was captured before anything starts unless they chose 'download immediately' (NFR-SAF-04).
  - The download card drawn over the sharing app needs the overlay permission and degrades to a normal screen without it; 'block page-only downloads' refuses HTML pages; media discovery on a shared page lists the media found.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0020, B-0021, B-0023, B-0024, B-0025) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [B-0027] A link handed over from another edition (ADM/1DM intent extras) opens the add sheet with every field the caller sent.
- **Test reference:** TC-00746, TC-00713, TC-01113 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00713, TC-01113.

#### FR-087 — Clipboard

- **Statement:** The download module shall provide these capabilities of "Clipboard" in B1 Link capture and adding downloads: Clipboard check when app comes to foreground; Multi-link clipboard import; Add-links dialog pre-filled from clipboard.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0031, B-0032, B-0037
- **Acceptance criteria:**
  - On return to the foreground, a URL on the clipboard is offered once (no background clipboard read on Android 10+); several links on the clipboard are imported as one list; the add dialog is pre-filled from the clipboard when enabled.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00163 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-088 — Desktop browser integration

- **Statement:** The download module shall provide these capabilities of "Desktop browser integration" in B1 Link capture and adding downloads: Add all links inside selected text; "Download all links" on a page with filter dialog; Browser cookies and session passed to downloader; Desktop extension sends links to the phone app.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** B-0047, B-0048, B-0056, B-0057
- **Acceptance criteria:**
  - 'Add all links inside selected text' and 'download all links on a page' list every link with filters before adding; cookies and session of the page are passed to the downloader (test server log); a desktop extension sends links to the phone only after pairing.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00747 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-089 — Add-download dialog

- **Statement:** The download module shall provide these capabilities of "Add-download dialog" in B1 Link capture and adding downloads: Custom HTTP headers per task; Cookies per download; Username / password per download; Mirrors field; Per-download auto-extract flag; Queue picker on add; Remember last queue + long-press Add; Name and extension split fields; Resolve step with file list; Direct download (skip resolving); Download-later prompt (now / on Wi-Fi / at time). (Board ruling D-088 (2026-11-18): adds Add dialog remembers its last options.)
- **Priority:** P1 · **Rows:** 12 · **Release:** R2 (12)
- **Source row IDs:** B-0080, B-0081, B-0082, B-0084, B-0086, B-0090, B-0091, B-0097, B-0100, B-0101, B-0106, S-0007 (Board ruling D-088 (2026-11-18): added S-0007)
- **Acceptance criteria:**
  - Custom headers, cookies and username/password set per download in the add dialog are sent only for that task (test server log); a mirrors field adds sources used under FR-015 rules.
  - Queue picker, 'remember last queue', name/extension split fields, the resolve step with file list, 'direct download (skip resolving)', the per-download auto-extract flag and the download-later prompt (now / on Wi-Fi / later) each produce the labelled result.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0106) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [S-0007] (Board ruling D-088 (2026-11-18)) The add dialog reopens with the last used folder, queue, connection count and start option; "reset to defaults" clears them.
- **Test reference:** TC-00748, TC-01124 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01124.

#### FR-090 — Batch and pattern URLs

- **Statement:** The download module shall provide these capabilities of "Batch and pattern URLs" in B1 Link capture and adding downloads: BigNumber support in batch patterns; Pattern preview and list-size cap; Batch as one group or one download per link.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0112, B-0113, B-0115
- **Acceptance criteria:**
  - Batch patterns with very large numbers expand correctly; the preview shows the first items and the total, and the list-size cap stops expansion above it; a batch can be added as one group or as one download per item.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00749 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-091 — Link grabber and crawler

- **Statement:** The download module shall provide these capabilities of "Link grabber and crawler" in B1 Link capture and adding downloads: Page-level link grabber; Grabber: multiple start URLs, recursion level, thread count; Grabber: regex search, size filter, export links; Cloud folder expansion in grabber; Open a tab for all links; Magnet links from page preview; Deep analyse of arbitrary pages; Sub-folder by package; Save all images on a page.
- **Priority:** P1 · **Rows:** 9 · **Release:** R2 (9)
- **Source row IDs:** B-0131, B-0132, B-0133, B-0134, B-0135, B-0136, B-0138, B-0150, B-0152
- **Acceptance criteria:**
  - The page link grabber and crawler (several start URLs, recursion depth, regex, size and extension filters) return exactly the links that match the filters on the reference site set; cloud-folder expansion, 'open a tab for all links', magnet links from page preview, deep analysis and 'save all images' each produce their list before anything is downloaded.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00750 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-092 — Intent API and deep links

- **Statement:** The download module shall provide these capabilities of "Intent API and deep links" in B1 Link capture and adding downloads: Named intent extras for one download; Intent flags: secure_uri, force_editor, hide_browser_option; Remote intake through a chat bot.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0159, B-0161, B-0168
- **Acceptance criteria:**
  - Named intent extras for one download (name, cookies, referer, user agent) and the flags secure_uri and force_editor produce the documented task; remote intake through a chat bot is re-checked before build (third-party service) and closed if not feasible.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0168) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00751 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-093 — Add download (batch)

- **Statement:** The download module shall provide these capabilities of "Add download (batch)" in B1 Link capture and adding downloads: Selection cap of 100 links per batch; 'Load more' lazy retrieval of further links; Skipped-links summary.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** FDM-0097, FDM-0098, FDM-0099
- **Acceptance criteria:**
  - A batch add caps the selection at 100 links, 'load more' retrieves further links on request, and a summary lists skipped links with the reason.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00752 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-094 — Download editor

- **Statement:** The download module shall provide these capabilities of "Download editor" in B1 Link capture and adding downloads: Show action dialog when any of these conditions are met; Autostart download; Skip download editor when row is clicked in Captured file list inside the Browser; Skip download editor when ... option is clicked in Captured file list inside the Browser; Skip download editor when website initiates a download; Download link; Stream link (linkStream); Open in browser (open_browser); Size; If possible use webpage title as file name while saving webpages; A possible download link for the requested link is found. It may not be correct though; Use link text as file name. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 12 · **Release:** held pending DT-002 (D-079) (12)
- **Source row IDs:** ODM-0025, ODM-0026, ODM-0181, ODM-0182, ODM-0185, ODM-0848, ODM-0849, ODM-0851, ODM-0858, ODM-0863, ODM-0890, ODM-0893 (Correction round 3 (2026-11-18) removed: ODM-0891 — UI copy, not a feature (RT-OBJ-003); ODM-0892 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - The download-editor options (action dialog conditions, autostart, skip editor on row click / when an option is set / when a site starts a download, 'use page title as file name', 'use link text as file name', stream link handling, 'open in browser') each produce the labelled behaviour in one scripted case; an invalid file type from the server shows its message.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0891, ODM-0892 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0025, ODM-0026, ODM-0181, ODM-0182, ODM-0185, ODM-0848, ODM-0849, ODM-0851, ODM-0858, ODM-0863, ODM-0890, ODM-0893 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00753 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-095 — Export links

- **Statement:** The download module shall provide these capabilities of "Export links" in B1 Link capture and adding downloads: Export links!; Export all download links; Export only selected download links; Export file name as well; Export download links to a text file.
- **Priority:** P1 · **Rows:** 5 · **Release:** held pending DT-002 (D-079) (5)
- **Source row IDs:** ODM-0611, ODM-0921, ODM-0922, ODM-0923, ODM-0924
- **Acceptance criteria:**
  - Export of links (all, selected only, with file names) writes one entry per line in the stated format; re-importing the export recreates the same links and names.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0611, ODM-0921, ODM-0922, ODM-0923, ODM-0924 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00754 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-096 — Batch download

- **Statement:** The download module shall provide these capabilities of "Batch download" in B1 Link capture and adding downloads: Use the asterisk(*) wildcard for the file name pattern. For example: http://www.domain.com/images/img*.jpg; No wildcard(*) character in download link; Discard links with error; Discard duplicate links; Skip server connection; Shared per-download options in batch dialog.
- **Priority:** P1 · **Rows:** 6 · **Release:** held pending DT-002 (D-079) (6)
- **Source row IDs:** ODM-0904, ODM-0907, ODM-0908, ODM-0909, ODM-0910, ODM-0911
- **Acceptance criteria:**
  - Batch download with the * wildcard expands as specified, a list without a wildcard is accepted as plain links, and 'discard links with error', 'discard duplicate links', 'skip server connection' and shared per-download options apply to every item.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0904, ODM-0907, ODM-0908, ODM-0909, ODM-0910, ODM-0911 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00755 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-097 — Import

- **Statement:** The download module shall provide these capabilities of "Import" in B1 Link capture and adding downloads: Hide duplicate. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes Import from text file [ODM-0916, alias of ODM-0808 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 1 · **Release:** held pending DT-002 (D-079) (1)
- **Source row IDs:** ODM-0917 (Correction round 3 (2026-11-18) removed: ODM-0918 — UI copy, not a feature (RT-OBJ-003)) (Board ruling D-088 (2026-11-18): removed ODM-0916 — alias of ODM-0808 (D-088 (2)))
- **Acceptance criteria:**
  - Import from a text file hides duplicates when set and reports the total of links imported, equal to the number of unique valid URLs in the fixture file.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0918 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0917 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00756 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-098 — Thumbnails > Advanced

- **Statement:** The download module shall provide these capabilities of "Thumbnails > Advanced" in B1 Link capture and adding downloads: Retrieve File Size for Images; Video Preview for large files only; Retrieve File Size for Videos.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** TDM-0042, TDM-0044, TDM-0045
- **Acceptance criteria:**
  - With 'retrieve file size for images/videos' on, the sizes shown match the Content-Length of the fixtures; 'video preview for large files only' generates previews only above the threshold.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00757 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-099 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B1 Link capture and adding downloads: Import with download-location choice; Add a download by scanning a QR code; Short code / URL entry with a TV remote; POST / form-submit capture for downloads; Capture all valid urls; Exclude extensions; Auto open webpage in browser; Use filename returned from the server for image download; Copy download link; Import from text file; Redownload file and remove old download link; Add anyway; Disable download link extraction from webpage html; URL validation messages; Iframe content scan; Signed-header caveat for Range / If-Range on presigned URLs. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Recognise share codes / links in the clipboard locally before any upload; Capture-rule regex tester; Copy templates for captured items; Hand-off to an external downloader with an argument template; Captured-list grouping by time; Captured-list auto-clear policy; Site opt-out list; removes Copy download link [ODM-0525, alias of C-0084 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 23 · **Release:** R2 (14); held pending DT-002 (D-079) (9)
- **Source row IDs:** B-0119, B-0153, B-0154, FDM-0135, ODM-0020, ODM-0021, ODM-0022, ODM-0184, ODM-0526, ODM-0808, ODM-0885, ODM-0888, ODM-1179, TDM-0155, TDM-0201, R-0054, S-0009, S-0067, S-0068, S-0069, S-0072, S-0073, S-0075 (Correction round 3 (2026-11-18) removed: ODM-1188 — UI copy, not a feature (RT-OBJ-003)) (Board ruling D-088 (2026-11-18): added S-0009, S-0067, S-0068, S-0069, S-0072, S-0073, S-0075; removed ODM-0525 — alias of C-0084 (D-088 (2)))
- **Acceptance criteria:**
  - Each listed capture or add option (import with location choice, QR-code add, short code / TV-remote entry, POST / form-submit capture, capture all valid URLs, exclude extensions, auto-open page in browser, server file name, copy link, redownload and remove old, add anyway, disable link extraction) produces the labelled result in one scripted case.
  - POST / form-submit capture replays the method and body so the server returns the file (test server checks method and body).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0154, TDM-0201) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1188 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0020, ODM-0021, ODM-0022, ODM-0184, ODM-0526, ODM-0808, ODM-0885, ODM-0888, ODM-1179 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [S-0009] (Board ruling D-088 (2026-11-18)) A share code or download link copied to the clipboard is recognised on the device and offered for adding; nothing is uploaded or sent before the user confirms (network capture shows no request).
  - [S-0067] (Board ruling D-088 (2026-11-18)) The capture-rule tester shows, for a URL and a rule (expression and flags), whether the rule matches and what it captures, before the rule is saved; an invalid expression is rejected with a message.
  - [S-0068] (Board ruling D-088 (2026-11-18)) Copy templates per type (m3u8, mpd, other) fill the URL, Referer, User-Agent, title and clipboard tags; the tag tester shows the result for a sample item; the copied text equals the expected template output.
  - [S-0069] (Board ruling D-088 (2026-11-18)) A captured stream is handed to another installed app by an explicit intent with the URL and the template parameters as extras, after a confirm step; nothing is sent when the user cancels.
  - [S-0072] (Board ruling D-088 (2026-11-18)) The captured list groups items by capture-time window and can show newest first; the grouping does not change what is downloaded.
  - [S-0073] (Board ruling D-088 (2026-11-18)) The captured list is cleared on navigation per the chosen policy (never, normal, more frequent); items already added to downloads are never removed.
  - [S-0075] (Board ruling D-088 (2026-11-18)) Capture is not offered on domains in the maintained site opt-out list; the list is updated through the pack channel and accepted only when its SHA-256 matches the published value (D-083 (1) form; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14), and the user can see why capture is off on that site. DEFERRED (§25): signed-pack verification of the list (N-109 channel signing); recorded, not deleted. Previous text: "the list is updated with signed packs (N-109 channel)".
- **Test reference:** TC-00758, TC-01125, TC-01127, TC-01128, TC-01129, TC-01131, TC-01132, TC-01134 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01125, TC-01127, TC-01128, TC-01129, TC-01131, TC-01132, TC-01134.

#### FR-100 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 46 P2 capabilities of B1 Link capture and adding downloads listed here, each as described in its baseline row: Clipboard capture can skip the editor; Credentials in clipboard prompt; Clipboard monitoring filtered by extension list; Global hotkey to add URL from clipboard; Pre-parser finds archive passwords in pasted text; Force / prevent capture keys; Context menu "Download with ..."; Floating panel for selected links; Site exclusion list for capture; Address exceptions list; Local listener port for extension hand-off; Drag and drop links onto the main window; Start downloading while the dialog is shown; Add-links dialog package fields; Download-folder and package-name history; Archive content preview before download; Partial ZIP download; Parameterised URIs with sets and stepped ranges; OneClick! reuse of last selection settings; Import / export of the manager's own list file; Import links from an HTML page or playlist file; Input file with mirrors and per-URI options; Deferred reading of huge input lists; Extra container and import formats; Auto-import and auto-open containers after download; LinkGrabber staging area; Crawler thread pool; Crawler retry tasks by error type; LinkCrawler rules (five types); Direct-HTTP acceptance policy; Auto-confirm and auto-start of grabbed links; Offline package and Various package; Archive packagizer; Split package by hoster; File-name correction across split parts; LinkGrabber filters (permanent exclusion); Views (quick filters); Mass selection with reusable filters; Custom protocol handlers (motrix://, thunder://, ed2k://); Form-based (POST) download with custom method and body; Bulk import from bookmarks, history, RSS and read-later exports; API call recipe that returns the real download URL; Recognise S3 presigned URLs and plan around their expiry; Recognise Google Cloud Storage V4 signed URLs; Recognise Azure SAS tokens (start / expiry / permissions); Download-button detection inside pages. (Board ruling D-088 (2026-11-18): adds Apply the most recent download settings to new downloads.)
- **Priority:** P2 · **Rows:** 47 · **Release:** R3 (47)
- **Source row IDs:** B-0033, B-0034, B-0035, B-0036, B-0038, B-0045, B-0046, B-0050, B-0051, B-0052, B-0054, B-0060, B-0099, B-0103, B-0104, B-0108, B-0109, B-0114, B-0116, B-0122, B-0124, B-0125, B-0126, B-0128, B-0129, B-0137, B-0139, B-0140, B-0141, B-0142, B-0143, B-0144, B-0145, B-0146, B-0147, B-0148, B-0149, B-0151, B-0164, R-0013, B-0130, R-0036, R-0053, R-0055, R-0056, R-0103, S-0041 (Board ruling D-088 (2026-11-18): added S-0041)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Share and VIEW intents from the reference app set (at least: Chrome, Firefox, Samsung Internet, Telegram, WhatsApp, a file manager) open the add dialog with URL, file name and size pre-filled; latency meets PS-17.
  - Provisional, category level (correction round 1): Clipboard capture works only while the app is in the foreground (Android 10+ rule); nothing is read in the background.
  - Provisional, category level (correction round 1): Batch add and import from text: 100% of valid links in the fixture file are added; invalid lines are listed, not silently dropped.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Basic data protection.; Secure credential storage; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0124, B-0128, R-0103) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0041 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** TC-00175 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-360 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 1 P2 capabilities of B1 Link capture and adding downloads listed here, each as described in its baseline row: Embedded extension API with confirmation and hints.
- **Priority:** P2 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-100 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0055
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Share and VIEW intents from the reference app set (at least: Chrome, Firefox, Samsung Internet, Telegram, WhatsApp, a file manager) open the add dialog with URL, file name and size pre-filled; latency meets PS-17.
  - Provisional, category level (correction round 1): Clipboard capture works only while the app is in the foreground (Android 10+ rule); nothing is read in the background.
  - Provisional, category level (correction round 1): Batch add and import from text: 100% of valid links in the fixture file are added; invalid lines are listed, not silently dropped.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-101 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 8 P4 capabilities of B1 Link capture and adding downloads listed here, each as described in its baseline row: Browser extension / integration module; Automatic takeover of browser downloads; Advanced (network-level) capture from any application; Add Browser button for custom browsers; Per-browser enable/disable; IE click-monitor module; Customisable browser context-menu items; Native messaging launches the app. (Board ruling D-088 (2026-11-18): adds Extension ↔ app version handshake with warning badge; Browser keyboard shortcut to grab all links on the page; First-launch consent before registering URL-scheme / desktop integration; Start the download manager when the browser starts; Per-browser integration switch that installs or removes the native-messaging host.) (Board ruling D-091 (2026-11-18): adds Browser-companion pairing with identity tiers (official / verified / unverified) and a user-managed trusted-ID list.)
- **Priority:** P4 · **Rows:** 14 · **Release:** Unscheduled (14)
- **Source row IDs:** B-0039, B-0040, B-0041, B-0042, B-0043, B-0044, B-0049, B-0053, S-0019, S-0020, S-0030, S-0033, S-0034, S-0104 (Board ruling D-088 (2026-11-18): added S-0019, S-0020, S-0030, S-0033, S-0034) (Board ruling D-091 (2026-11-18): added S-0104)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Share and VIEW intents from the reference app set (at least: Chrome, Firefox, Samsung Internet, Telegram, WhatsApp, a file manager) open the add dialog with URL, file name and size pre-filled; latency meets PS-17.
  - Provisional, category level (correction round 1): Clipboard capture works only while the app is in the foreground (Android 10+ rule); nothing is read in the background.
  - Provisional, category level (correction round 1): Batch add and import from text: 100% of valid links in the fixture file are added; invalid lines are listed, not silently dropped.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0019, S-0020, S-0030, S-0033, S-0034 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) Added rows S-0104 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B2 Built-in browser

#### FR-102 — Settings

- **Statement:** The download module shall provide these capabilities of "Settings" in B2 Built-in browser: Settings > Browser: Visit history; Settings > Browser: Playing video in landscape; Settings > Browser: Question — New tab — In background — Open; Settings > Browser: Swap side menus — swap Left and Right menus; Settings > Browser: Reverse order — open tabs in Left Menu; Settings > Browser: Bottom action bar — for context menu; Settings > Browser: Option list — in left menu; Settings > Browser: Bottom action bar — in left menu.
- **Priority:** P0 · **Rows:** 8 · **Release:** R1b (8)
- **Source row IDs:** ADM-0348, ADM-0352, ADM-0359, ADM-0368, ADM-0369, ADM-0371, ADM-0372, ADM-0373
- **Acceptance criteria:**
  - [ADM-0348] With 'visit history' off, no browsing history is stored (storage inspection); with it on, history is recorded.
  - [ADM-0352] With 'playing video in landscape' on, full-screen video rotates to landscape.
  - [ADM-0359] Each choice for new-window links (Question, New tab, In background, Open) produces that behaviour on a pop-up test page.
  - [ADM-0368, ADM-0369, ADM-0371, ADM-0372, ADM-0373] Each browser menu-layout switch (swap side menus, reverse tab order, bottom action bar for the context menu and the left menu, option list in the left menu) changes the layout as labelled and the change survives restart; mirrored correctly in RTL.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00179, TC-00759, TC-00760, TC-00761, TC-00762 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-103 — Browser UI

- **Statement:** The download module shall provide these capabilities of "Browser UI" in B2 Built-in browser: Browser: Url; Browser: Back; Browser: Forward; Browser: Home; Browser: Refresh; Browser: Copy link; Browser: Ad blocker is outdated — Ad blocker update — Update manually; Browser: Authorization — username — password; Browser: WebView error. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 9 · **Release:** R1b (9)
- **Source row IDs:** ADM-0374, ADM-0375, ADM-0376, ADM-0377, ADM-0378, ADM-0391, ADM-0396, ADM-0398, ADM-0400 (Correction round 3 (2026-11-18) removed: ADM-0399 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - [ADM-0374, ADM-0375, ADM-0376, ADM-0377, ADM-0378] Address bar (URL or search fallback through the chosen engine), back, forward, home and refresh work on the browser test pages, with TalkBack labels in Arabic and English.
  - [ADM-0391] 'Copy link' on a long-pressed link puts the exact URL on the clipboard.
  - [ADM-0396] When the ad-block list is older than its update interval, the 'ad blocker is outdated' banner appears; 'update manually' downloads and applies the list and the banner disappears.
  - [ADM-0398] An HTTP authorization request on a page shows the username/password dialog; correct credentials load the page, wrong ones show the error again.
  - [ADM-0400] A WebView failure (missing or disabled provider, renderer crash) shows the WebView error text and a way to recover; the download list is unaffected (NFR-COMP-04).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS).; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - [UI copy, RT-OBJ-003] The attached messages ADM-0399 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [ADM-0399] Certificate errors (date invalid, expired, host.
- **Test reference:** TC-00183, TC-00763, TC-00764, TC-00765, TC-00766, TC-00767, TC-00768 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-104 — Tabs

- **Statement:** The download module shall provide these capabilities of "Tabs" in B2 Built-in browser: Multiple tabs; Close all tabs; Remember tabs on exit; Open link in new or background tab.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1b (4)
- **Source row IDs:** B-0170, B-0171, B-0177, B-0178
- **Acceptance criteria:**
  - [B-0170, B-0178] Several tabs can be open; 'open in new tab' and 'open in background tab' put the page in a new foreground or background tab.
  - [B-0171] 'Close all tabs' closes every tab after confirmation.
  - [B-0177] With 'remember tabs on exit' on (default), the same tabs are restored after the app is closed and after a process kill; incognito tabs are not restored unless the user enabled it.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00187, TC-00769, TC-00770, TC-00771 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-105 — Bookmarks and history

- **Statement:** The download module shall provide these capabilities of "Bookmarks and history" in B2 Built-in browser: Bookmarks; Bookmark folders with custom sort; Import / export bookmarks; Browsing history.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1b (4)
- **Source row IDs:** B-0182, B-0183, B-0186, B-0187
- **Acceptance criteria:**
  - [B-0182, B-0183] Bookmarks can be added, edited, removed and placed in folders; the 'folders at top' sort works.
  - [B-0186] Bookmark export then import restores the same bookmarks and folders (format confirmed on the R0 inventory; ADM's format is unverified).
  - [B-0187] The history list shows visited pages newest first and can be cleared.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00191, TC-00772, TC-00773, TC-00774 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-106 — Download hooks

- **Statement:** The download module shall provide these capabilities of "Download hooks" in B2 Built-in browser: Tapped links are passed to the download editor; Long-press image download; File upload from the browser. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** B-0190, B-0191, B-0195 (Correction round 3 (2026-11-18) removed: B-0194 — duplicate, merged into A-0142)
- **Acceptance criteria:**
  - [B-0190] A tapped download link in the browser opens the download editor with the URL, referer, cookies and User-Agent of the page (headers observed at the test server).
  - [B-0191] Long-press on an image offers 'download image'; the file is saved with the server name or the chosen name.
  - [B-0195] A file-upload form on a test page lets the user pick a file through the system picker and the upload completes.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [B-0194] 'Refresh an expired link from the browser' attach.
- **Test reference:** TC-00195, TC-00775, TC-00776, TC-00778 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00777 (retired or moved).

#### FR-107 — Resource sniffer

- **Statement:** The download module shall provide these capabilities of "Resource sniffer" in B2 Built-in browser: Media sniffer in the browser; Sniffer badge and captured list; Capture audio/video toggle.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** B-0197, B-0198, B-0205
- **Acceptance criteria:**
  - [B-0197] On the S5 reference pages, streaming audio and video (progressive MP4/MP3, HLS, DASH) are detected; the capture rate meets PS-24 once fixed (S5 proposal: ≥ 80% of 30 unprotected pages; 100% of 10 DRM pages detected and refused).
  - [B-0198] The sniffer badge shows the number of captured items; tapping it opens the list with type and size where known.
  - [B-0205] With capture switched off, no media is captured on any page (for example on login or CAPTCHA pages).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00196, TC-00199, TC-00779, TC-00780 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-108 — Ad blocking

- **Statement:** The download module shall provide these capabilities of "Ad blocking" in B2 Built-in browser: Pop-up blocker; Ad blocker — hosts-list part only in R1 (the network-rule and cosmetic-filter part of B-0223 is in FR-116, R2, per ADR-018; alignment decision OD-6) (overnight decision OD-6, approved by the sponsor in D-078; it replaced keeping all of B-0223, filter engine included, in R1); Default filter sources with auto-update.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** B-0221, B-0223, B-0224
- **Acceptance criteria:**
  - [B-0221] On the pop-up test page, unrequested pop-up windows are blocked and a user-tapped window opens.
  - [B-0223] (hosts-list part, R1) The ad blocker blocks requests to hosts on the active hosts lists (ADM floor, ADR-018 option A): 100% of listed test hosts are blocked and 0 unlisted hosts; a list older than its update interval shows the 'list is outdated' banner. Network-rule and cosmetic filtering are not part of R1: they are FR-116 (R2) (overnight decision OD-6, approved by the sponsor in D-078; it replaced keeping all of B-0223, filter engine included, in R1).
  - [B-0224] The default filter sources update at their interval and on demand; a failed update keeps the previous list and reports it.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (B-0221) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00203, TC-00781, TC-00782, TC-00783 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-109 — System integration

- **Statement:** The download module shall provide these capabilities of "System integration" in B2 Built-in browser: Top menu Send and Open; Disable browser from system; Tabs-only left menu and selection mode.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** B-0266, B-0269, B-0271
- **Acceptance criteria:**
  - [B-0266] 'Send' shares the current page URL; 'Open' hands it to the external browser chosen by the user.
  - [B-0269] 'Disable browser from system' removes the app's browser from the system browser choice; enabling it restores it.
  - [B-0271] The tabs-only left menu lists open tabs and its selection mode closes several tabs at once.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00207, TC-00784, TC-00785, TC-00786 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-110 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in B2 Built-in browser: Built-in web browser; Custom User-Agent; Desktop mode; Clear cookies, history and cache; Dark mode for web pages; JavaScript toggle and block images; Search engine choice; Bottom address bar.
- **Priority:** P0 · **Rows:** 8 · **Release:** R1b (8)
- **Source row IDs:** B-0169, B-0207, B-0208, B-0211, B-0252, B-0255, B-0257, B-0261
- **Acceptance criteria:**
  - [B-0169] The built-in browser runs on Android System WebView and loads the browser test set; downloads started inside it enter the common queue.
  - [B-0207, B-0208] The browser's User-Agent setting and desktop mode change the User-Agent string seen at the test server and the page layout; desktop mode can be per site.
  - [B-0211] 'Clear cookies, history and cache' leaves no cookies, history entries or cache files (storage inspection).
  - [B-0252] Web dark mode darkens pages that have no dark theme and follows the system setting when chosen.
  - [B-0255] With JavaScript off, a script test page shows no script output; with 'block images' on, no image requests are made (request log).
  - [B-0257] The search engine chosen is used for address-bar searches; 'no suggestions' sends no keystrokes to a suggestion provider (capture).
  - [B-0261] The bottom address-bar layout places the bar at the bottom on every browser screen and survives restart.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-01086, TC-00211, TC-00787, TC-00788, TC-00789, TC-00790, TC-00791, TC-00792 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-111 — Tabs

- **Statement:** The download module shall provide these capabilities of "Tabs" in B2 Built-in browser: Tab drawer with drag reorder; Clone tab; Multi-select and range-select tabs; Frozen tabs; Reopen closed tabs / undo close; Paste-and-go; Swipe on address bar to switch tabs; Multi-window and tablet toolbar; Manage open tabs; Url stack; Load all lazy tabs; CPU: %s RAM: %s Open Tabs: %s; Max Tabs Reached. (Board ruling D-088 (2026-11-18): removes Clone Tab [ODM-1139, alias of B-0173 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 13 · **Release:** R2 (8); held pending DT-002 (D-079) (5)
- **Source row IDs:** B-0172, B-0173, B-0174, B-0175, B-0176, B-0179, B-0180, B-0181, ODM-0494, ODM-1159, ODM-1160, ODM-1161, ODM-1162 (Board ruling D-088 (2026-11-18): removed ODM-1139 — alias of B-0173 (D-088 (2)))
- **Acceptance criteria:**
  - Tab management actions (drawer with drag reorder, clone, multi/range select, frozen tabs, reopen closed tab, paste-and-go, swipe on address bar, lazy tab loading, open-tab manager) produce the labelled result; the tab limit message appears at the maximum and no tab is lost after a process kill.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0494, ODM-1159, ODM-1160, ODM-1161, ODM-1162 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00793 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-112 — Bookmarks and history

- **Statement:** The download module shall provide these capabilities of "Bookmarks and history" in B2 Built-in browser: Open all bookmarks in a folder; Bookmark all tabs; History multi-select and open in background tab; Bookmarklets.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** B-0184, B-0185, B-0188, B-0189
- **Acceptance criteria:**
  - 'Open all bookmarks in a folder' opens one tab per bookmark; 'bookmark all tabs' saves every open tab; history multi-select opens selected pages in background tabs; bookmarklets run on the current page.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00794 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-113 — Download hooks

- **Statement:** The download module shall provide these capabilities of "Download hooks" in B2 Built-in browser: Configurable long-press menus; Floating download button over pages; blob: and data: URI downloads.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0192, B-0193, B-0196
- **Acceptance criteria:**
  - blob: and data: URI downloads save the exact bytes the page produced (fixture pages); the floating download button and the configurable long-press menus offer the download for the link or media under the finger.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0193) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00795 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-114 — Resource sniffer

- **Statement:** The download module shall provide these capabilities of "Resource sniffer" in B2 Built-in browser: Captured list: size and type filters; Captured list: duration, resolution and language filters; Captured list: regex name search and page title; Captured list: hide experimental or no-audio items; Captured list: multi-download and share link; Custom sniffer types; View page source and page resources.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** B-0199, B-0200, B-0201, B-0202, B-0203, B-0204, B-0206
- **Acceptance criteria:**
  - The captured-media list filters by size, type, duration and resolution and by regex name; experimental or no-audio items are hidden when set; multi-download and share act on the selected items; custom sniffer types add the user's MIME types; 'view page source and resources' lists every request of the page.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00796 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-115 — Privacy

- **Statement:** The download module shall provide these capabilities of "Privacy" in B2 Built-in browser: Incognito mode; Incognito-specific options; Clear browsing data on exit; Cache and cookies enable toggles; Do Not Track; Save-Data header (the Safe Browsing toggle in the same baseline row B-0215 is DEFERRED, out of current scope: alignment decision OD-3) (overnight decision OD-3, approved by the sponsor in D-078; it replaced keeping the Safe Browsing toggle as a plain browser setting); WebRTC blocking; SSL padlock details; External-app confirmation; Block website.
- **Priority:** P1 · **Rows:** 10 · **Release:** R2 (10)
- **Source row IDs:** B-0209, B-0210, B-0212, B-0213, B-0214, B-0215, B-0216, B-0218, B-0219, B-0220
- **Acceptance criteria:**
  - Incognito tabs and incognito-specific options leave no history, cookies, cache or thumbnails after the tabs are closed (storage inspection, NFR-PRIV-07); 'clear browsing data on exit' and the cache/cookie toggles act as labelled.
  - Do Not Track and Save-Data headers are sent when enabled (test server log); WebRTC blocking prevents local IP exposure on the WebRTC test page; external-app opening asks for confirmation; blocked websites do not load. No Safe Browsing toggle is built and the app does not change the WebView's Safe Browsing default: malicious-URL protection is dedicated security work, not one of the six §24 items, and is DEFERRED (§25; alignment decision OD-3) (overnight decision OD-3, approved by the sponsor in D-078; it replaced keeping the Safe Browsing toggle as a plain browser setting).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00797 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-116 — Ad blocking

- **Statement:** The download module shall provide these capabilities of "Ad blocking" in B2 Built-in browser: Popup handler with preview; "Subscribe" links add filter lists; Per-site ad-block disable; Blocked counter and reset; Filter creation dialog and loadurl rule type; Hide element picker. It also carries the filter-engine part of B-0223 (network-rule and cosmetic filters, EasyList/uBO syntax, ADR-018 option B), split from FR-108 by alignment decision OD-6 (overnight decision OD-6, approved by the sponsor in D-078; it replaced keeping all of B-0223, filter engine included, in R1); B-0223 stays counted once, under FR-108.
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** B-0222, B-0225, B-0226, B-0227, B-0228, B-0229
- **Acceptance criteria:**
  - Pop-ups are handled with a preview; 'subscribe' links add filter lists after confirmation; per-site ad-block disable, the blocked counter and its reset, filter creation from a request and the hide-element picker each produce the labelled result on the ad-block test page.
  - Universal criteria U1, U2 and U3 apply.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [B-0223, filter-engine part] (provisional — overnight deci.
- **Test reference:** TC-00798 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-117 — Passwords, cookies and login

- **Statement:** The download module shall provide these capabilities of "Passwords, cookies and login" in B2 Built-in browser: Password manager vault; Password autofill, save prompts, multiple accounts and notes; Password import / export; Separate WebView process for incognito cookies; Cloudflare / CAPTCHA fix option.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** B-0234, B-0235, B-0236, B-0240, B-0241
- **Acceptance criteria:**
  - The password vault stores site logins per NFR-SAF-01 (0 plain-text secrets on storage inspection); autofill fills only on the matching origin; save prompts appear once per new login; password export always uses the encrypted format with an export password (no plain CSV export, NFR-SAF-01 single rule) (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export); CSV import is accepted with a plain-text warning.
  - Incognito tabs run in a separate WebView data directory or process where Android allows it; the Cloudflare/CAPTCHA option opens the challenge page for the user to solve, never solves it automatically (boundary, class b, `07_FEASIBILITY/Circumvention_Exclusions.md`).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00799 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-118 — Site rules

- **Statement:** The download module shall provide these capabilities of "Site rules" in B2 Built-in browser: Site logins scoped by URL path; Per-site browser permissions; Per-site display settings.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0245, B-0246, B-0247
- **Acceptance criteria:**
  - Site logins scoped by URL path, per-site permissions and per-site display settings apply only to their site (scripted checks on two test origins).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Basic data protection.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00800 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-119 — Reading and page tools

- **Statement:** The download module shall provide these capabilities of "Reading and page tools" in B2 Built-in browser: Reader mode; Read page aloud; Page translation; Print page; Find in page; Reverse image search; Forced interactions.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** B-0248, B-0249, B-0250, B-0251, B-0253, B-0254, B-0256
- **Acceptance criteria:**
  - Reader mode, read aloud, translation, print, find in page, reverse image search and forced interactions each work on the browser test pages (one scripted case per tool), and read-aloud uses the system TTS in the page's language.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00801 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-120 — Search and start page

- **Statement:** The download module shall provide these capabilities of "Search and start page" in B2 Built-in browser: Start page shortcuts and voice search; News feed and simple homepage switch; In-browser search to download.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0258, B-0259, B-0260
- **Acceptance criteria:**
  - Start-page shortcuts, voice search, the simple-homepage switch and in-browser search to download behave as labelled; voice search uses the system recogniser and sends nothing else.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0260) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00802 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-121 — Toolbar and gestures

- **Statement:** The download module shall provide these capabilities of "Toolbar and gestures" in B2 Built-in browser: Address bar actions; Reorderable shortcut / menu strip; One-hand mode and gesture options.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0262, B-0263, B-0264
- **Acceptance criteria:**
  - Address-bar actions, the reorderable shortcut strip and one-hand mode/gestures perform their actions; the layout mirrors correctly in RTL.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00803 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-122 — General

- **Statement:** The download module shall provide these capabilities of "General" in B2 Built-in browser: Disable refresh; Don't select url on address bar click; Show floating button at bottom to switch to home screen (download list) quickly; Show switch to home screen button on left side; Enable Color Mode; Make ... selection persistent and apply in all tabs; Homepage; Search by image (Incognito).
- **Priority:** P1 · **Rows:** 8 · **Release:** held pending DT-002 (D-079) (8)
- **Source row IDs:** ODM-0176, ODM-0177, ODM-0179, ODM-0180, ODM-0189, ODM-0192, ODM-0194, ODM-0200
- **Acceptance criteria:**
  - Each general browser option listed (disable refresh, address-bar selection, floating home buttons, colour mode, persistent selection, homepage, search by image in incognito) changes the behaviour as labelled and survives restart (one case per option).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0176, ODM-0177, ODM-0179, ODM-0180, ODM-0189, ODM-0192, ODM-0194, ODM-0200 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00804 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-123 — Bookmarks

- **Statement:** The download module shall provide these capabilities of "Bookmarks" in B2 Built-in browser: Exclude bookmarks from search suggestion; Allow bookmarklets in search suggestion; Bookmark item width to be used in bookmark page; Delete all bookmarks.
- **Priority:** P1 · **Rows:** 4 · **Release:** held pending DT-002 (D-079) (4)
- **Source row IDs:** ODM-0221, ODM-0222, ODM-0223, ODM-0226
- **Acceptance criteria:**
  - Bookmark options (exclusion from suggestions, bookmarklets in suggestions, item width, delete all with confirmation) act as labelled.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0221, ODM-0222, ODM-0223, ODM-0226 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00805 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-124 — Display

- **Statement:** The download module shall provide these capabilities of "Display" in B2 Built-in browser: Swap bookmark and tab drawers; Hide status bar while browsing; Force enable zoom in pages which don't support zoom; Show current tab number along with total tab count; Show page loaded time below tab name; Full-screen Mode; Use wide viewport; Load pages in overview mode; Enable text reflow; Text size.
- **Priority:** P1 · **Rows:** 10 · **Release:** held pending DT-002 (D-079) (10)
- **Source row IDs:** ODM-0229, ODM-0230, ODM-0231, ODM-0232, ODM-0233, ODM-0234, ODM-0235, ODM-0236, ODM-0237, ODM-0238
- **Acceptance criteria:**
  - Display options (swap drawers, hide status bar, force zoom, tab number, page load time, full screen, wide viewport, overview mode, text reflow, text size) change page rendering as labelled on the test pages and survive restart.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0229, ODM-0230, ODM-0231, ODM-0232, ODM-0233, ODM-0234, ODM-0235, ODM-0236, ODM-0237, ODM-0238 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00806 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-125 — Browser privacy

- **Statement:** The download module shall provide these capabilities of "Browser privacy" in B2 Built-in browser: Clear cache on exit; Clear history on exit; Clear cookies on exit; Clear web storage on exit.
- **Priority:** P1 · **Rows:** 4 · **Release:** held pending DT-002 (D-079) (4)
- **Source row IDs:** ODM-0249, ODM-0250, ODM-0251, ODM-0252
- **Acceptance criteria:**
  - 'Clear cache / history / cookies / web storage on exit' leaves 0 such items after exit (storage inspection).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0249, ODM-0250, ODM-0251, ODM-0252 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00807 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-126 — Accessibility

- **Statement:** The download module shall provide these capabilities of "Accessibility" in B2 Built-in browser: Add ... launcher icon in app drawer; Reverse tab & bookmark drawer list if bottom address bar is enabled; Height percentage used for browser menu; Add extra space in address bar icons for people with bigger fingers; Height percentage used in hand mode; Back button press action in Browser if no url left in back stack of current tab; Back button long press action in Browser; Use old method for long press action in browser because new method doesn't work.
- **Priority:** P1 · **Rows:** 8 · **Release:** held pending DT-002 (D-079) (8)
- **Source row IDs:** ODM-0267, ODM-0269, ODM-0271, ODM-0274, ODM-0276, ODM-0277, ODM-0278, ODM-0279
- **Acceptance criteria:**
  - The browser layout aids (launcher icon, reversed drawer lists, menu and hand-mode heights, extra address-bar spacing, back-button press and long-press actions) act as labelled; TalkBack still reaches every control with the changed layout.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0267, ODM-0269, ODM-0271, ODM-0274, ODM-0276, ODM-0277, ODM-0278, ODM-0279 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00808 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-127 — Advanced

- **Statement:** The download module shall provide these capabilities of "Advanced" in B2 Built-in browser: Ask before opening new tabs; Force enable text selection/copy/paste in pages which don't support them; Set bottom margin (dp); Show target url in popup message; Set maximum number of characters for target url shown in the popup/new tab warning dialog; Show message when these are blocked: ...; Disable swipe to open drawer in Browser; Tab closed message duration; Pause Javascript timers when Browser Tab is paused or switched; Text Encoding; Rendering Mode; URL Box Contents; Enable old preview url style; Set website domain to app mapping; Skip ad blocker scriptlets in Cloudflare challenge frames; Enable WebView debugging.
- **Priority:** P1 · **Rows:** 16 · **Release:** held pending DT-002 (D-079) (16)
- **Source row IDs:** ODM-0281, ODM-0283, ODM-0285, ODM-0286, ODM-0287, ODM-0288, ODM-0290, ODM-0293, ODM-0301, ODM-0303, ODM-0304, ODM-0305, ODM-0308, ODM-0309, ODM-0310, ODM-0311
- **Acceptance criteria:**
  - Each advanced browser option listed (ask before new tabs, force text selection, bottom margin, target URL popup, blocked-item message, swipe-to-open drawer, tab-closed message, pause JS timers in background, text encoding, rendering mode, URL box contents, domain-to-app mapping) changes behaviour as labelled in one scripted case.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0281, ODM-0283, ODM-0285, ODM-0286, ODM-0287, ODM-0288, ODM-0290, ODM-0293, ODM-0301, ODM-0303, ODM-0304, ODM-0305, ODM-0308, ODM-0309, ODM-0310, ODM-0311 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00809 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-128 — Adblock

- **Statement:** The download module shall provide these capabilities of "Adblock" in B2 Built-in browser: Manage whitelist; Disable default hosts file; Download and rebuild hosts; Auto download and rebuild hosts every %s days; Help; Add; Search; Delete all; Import from text file; Export to a text file; Warning; Add filters; Edit filters; Edit filters (combined mode); Delete filters; Copy filters; Share filters; Save filters; Save filters (As high priority); Search; Help; Filter settings; Update filters; Force update filters; Manage hosts whitelist; Manage hide elements; Delete filter cache; Reset Adblocker to default; Watch Tutorial; Update; Force update; Edit; Delete; Copy link; View source file; Delete filter cache; Details; View; Edit; Delete; Edit; Delete; Search; Edit filters; Delete filters; Enable cosmetic filters to hide html elements; Enable generic cosmetic filters (Note: it may add some delay in initial page request but it'll block more ads); Save raw filter lines while building the filter engine so they can be viewed in page resource list; Number of parts used for filter download; Enable iframe url caching so they can be matched & blocked (Note: it may add some delay in initial page req...; Filter name (optional); Trusted filter source; Details; Create filter; Manual filters; Manage disabled filters; Adblock whitelist; Hosts management; Page Resources; This page wants to add a filter list; Disable Adblocker on this website; Fix Adblocker issues; Default filter lists (built-in subscriptions); Scriptlet / redirect resources (uBlock-style); Block normally. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes Details [ODM-1056, alias of ODM-0562 (D-088 (2))]; Manage disabled filters [ODM-1059, alias of ODM-0549 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 65 · **Release:** held pending DT-002 (D-079) (65)
- **Source row IDs:** ODM-0371, ODM-0373, ODM-0374, ODM-0375, ODM-0376, ODM-0377, ODM-0378, ODM-0379, ODM-0380, ODM-0381, ODM-0531, ODM-0532, ODM-0533, ODM-0534, ODM-0535, ODM-0536, ODM-0537, ODM-0538, ODM-0539, ODM-0540, ODM-0541, ODM-0542, ODM-0544, ODM-0545, ODM-0546, ODM-0548, ODM-0549, ODM-0550, ODM-0551, ODM-0552, ODM-0553, ODM-0554, ODM-0555, ODM-0556, ODM-0557, ODM-0558, ODM-0560, ODM-0561, ODM-0562, ODM-0623, ODM-0624, ODM-0626, ODM-0627, ODM-0628, ODM-0629, ODM-0630, ODM-0631, ODM-1048, ODM-1049, ODM-1050, ODM-1052, ODM-1053, ODM-1054, ODM-1055, ODM-1057, ODM-1058, ODM-1060, ODM-1061, ODM-1062, ODM-1064, ODM-1065, ODM-1066, ODM-1067, ODM-1068, ODM-1069 (Correction round 3 (2026-11-18) removed: ODM-1063 — UI copy, not a feature (RT-OBJ-003)) (Board ruling D-088 (2026-11-18): removed ODM-1056 — alias of ODM-0562 (D-088 (2)); ODM-1059 — alias of ODM-0549 (D-088 (2)))
- **Acceptance criteria:**
  - Hosts-file ad blocking: the default hosts file can be disabled, rebuilt on demand and on its schedule; the whitelist exempts its domains; filters can be added, edited, searched, imported and exported (round trip identical) and deleted all at once.
  - After a rebuild, 100% of hosts in the active lists are blocked and 0 whitelisted hosts are blocked on the ad-block test page; a failed download of a list keeps the previous list.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (ODM-1067, ODM-1068) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1063 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0371, ODM-0373, ODM-0374, ODM-0375, ODM-0376, ODM-0377, ODM-0378, ODM-0379, ODM-0380, ODM-0381, ODM-0531, ODM-0532, ODM-0533, ODM-0534, ODM-0535, ODM-0536, ODM-0537, ODM-0538, ODM-0539, ODM-0540, ODM-0541, ODM-0542, ODM-0544, ODM-0545, ODM-0546, ODM-0548, ODM-0549, ODM-0550, ODM-0551, ODM-0552, ODM-0553, ODM-0554, ODM-0555, ODM-0556, ODM-0557, ODM-0558, ODM-0560, ODM-0561, ODM-0562, ODM-0623, ODM-0624, ODM-0626, ODM-0627, ODM-0628, ODM-0629, ODM-0630, ODM-0631, ODM-1048, ODM-1049, ODM-1050, ODM-1052, ODM-1053, ODM-1054, ODM-1055, ODM-1057, ODM-1058, ODM-1060, ODM-1061, ODM-1062, ODM-1064, ODM-1065, ODM-1066, ODM-1067, ODM-1068, ODM-1069 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00810 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-129 — Browser menu

- **Statement:** The download module shall provide these capabilities of "Browser menu" in B2 Built-in browser: Exit Browser; Add domain to whitelist; Remove domain from whitelist; Return to 1DM+; Copy link; Add to Homescreen; Force context menu (long press); Hosts & filters; Settings; Read webpage aloud; Open in App; Block Images; Ask before opening new tabs; Save open tabs and restore on next launch; Share link to browser; Copy all tab links.
- **Priority:** P1 · **Rows:** 16 · **Release:** held pending DT-002 (D-079) (16)
- **Source row IDs:** ODM-0385, ODM-0388, ODM-0389, ODM-0400, ODM-0408, ODM-0409, ODM-0411, ODM-0414, ODM-0416, ODM-0418, ODM-0424, ODM-0425, ODM-0426, ODM-0427, ODM-0430, ODM-0433
- **Acceptance criteria:**
  - Each browser-menu entry (exit, whitelist add/remove, return to the app, copy link, add to home screen, force context menu, hosts and filters, settings, read aloud, open in app, block images, ask before new tabs, save and restore open tabs) performs its action on the current page or tab.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0385, ODM-0388, ODM-0389, ODM-0400, ODM-0408, ODM-0409, ODM-0411, ODM-0414, ODM-0416, ODM-0418, ODM-0424, ODM-0425, ODM-0426, ODM-0427, ODM-0430, ODM-0433 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00811 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-130 — Saved pages

- **Statement:** The download module shall provide these capabilities of "Saved pages" in B2 Built-in browser: View; View in browser; View live page; Edit; Delete; Select all.
- **Priority:** P1 · **Rows:** 6 · **Release:** held pending DT-002 (D-079) (6)
- **Source row IDs:** ODM-0563, ODM-0565, ODM-0566, ODM-0567, ODM-0568, ODM-0698
- **Acceptance criteria:**
  - A saved page can be viewed offline, in the browser, as the live page, edited, deleted and selected all; the offline view shows the saved content with the network off.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0563, ODM-0565, ODM-0566, ODM-0567, ODM-0568, ODM-0698 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00812 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-131 — History

- **Statement:** The download module shall provide these capabilities of "History" in B2 Built-in browser: Search; Sort; Sort: Date desc; Sort: Date asc; Sort: Name desc; Sort: Name asc; Select all; Delete; Open in new tab; Open in incognito tab; Copy link; Clear History; Open in new tab; Open in incognito tab; Copy link; Delete; Filter; Limit; Allow duplicate urls in Browsing History. (Board ruling D-088 (2026-11-18): removes Filter [ODM-1141, alias of ODM-0577 (D-088 (2))]; Limit [ODM-1142, alias of ODM-0578 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 19 · **Release:** held pending DT-002 (D-079) (19)
- **Source row IDs:** ODM-0571, ODM-0572, ODM-0573, ODM-0574, ODM-0575, ODM-0576, ODM-0577, ODM-0578, ODM-0579, ODM-0581, ODM-0582, ODM-0584, ODM-0585, ODM-0586, ODM-0617, ODM-0619, ODM-0620, ODM-0622, ODM-1143 (Board ruling D-088 (2026-11-18): removed ODM-1141 — alias of ODM-0577 (D-088 (2)); ODM-1142 — alias of ODM-0578 (D-088 (2)))
- **Acceptance criteria:**
  - Browser history search, sort (date, name, both directions), filter, limit, select all, delete, open in new or incognito tab, copy link and clear history return the expected entries and actions on a fixture history of 1,000 visits.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0571, ODM-0572, ODM-0573, ODM-0574, ODM-0575, ODM-0576, ODM-0577, ODM-0578, ODM-0579, ODM-0581, ODM-0582, ODM-0584, ODM-0585, ODM-0586, ODM-0617, ODM-0619, ODM-0620, ODM-0622, ODM-1143 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00813 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-132 — Hide element

- **Statement:** The download module shall provide these capabilities of "Hide element" in B2 Built-in browser: Search; Delete; Edit filters; Import; Export.
- **Priority:** P1 · **Rows:** 5 · **Release:** held pending DT-002 (D-079) (5)
- **Source row IDs:** ODM-0612, ODM-0613, ODM-0614, ODM-0615, ODM-0616
- **Acceptance criteria:**
  - Hide-element filters can be searched, deleted, edited, imported and exported (round trip identical); an element hidden by a filter stays hidden after reload.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0612, ODM-0613, ODM-0614, ODM-0615, ODM-0616 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00814 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-133 — Page resources

- **Statement:** The download module shall provide these capabilities of "Page resources" in B2 Built-in browser: Copy; Details; Search; Status; Status filter: All; Status filter: Blocked; Status filter: Redirected; Status filter: Allowed; Status filter: Whitelisted; Status filter: Cosmetic filter; Status filter: First party; Status filter: Third party; Type filter: All; Type filter: Webpage; Type filter: IFrame; Type filter: Popup; Type filter: New Tab; Type filter: Download; Type filter: Load url; Type filter: JS; Type filter: CSS; Type filter: Image; Type filter: Audio; Type filter: Video; Type filter: Font; Type filter: Ajax; Type filter: WebSocket; Type filter: unknown; Disable the blocking filter; Disable the whitelisting filter; Allow this resource; Allow this popup; Allow this new tab; Allow this download; Allow this load url request; Block resource domain; Block resource url; Block resource using filter; Block popup using filter; Block new tab using filter; Block download using filter; Block load url request using filter; Open in new tab; Open in incognito tab; Open link in download editor; Copy link; Details.
- **Priority:** P1 · **Rows:** 47 · **Release:** held pending DT-002 (D-079) (47)
- **Source row IDs:** ODM-0637, ODM-0639, ODM-0640, ODM-0641, ODM-0642, ODM-0643, ODM-0644, ODM-0645, ODM-0646, ODM-0647, ODM-0648, ODM-0649, ODM-0651, ODM-0652, ODM-0653, ODM-0654, ODM-0655, ODM-0656, ODM-0657, ODM-0658, ODM-0659, ODM-0660, ODM-0661, ODM-0662, ODM-0663, ODM-0664, ODM-0665, ODM-0666, ODM-0668, ODM-0669, ODM-0670, ODM-0671, ODM-0672, ODM-0673, ODM-0674, ODM-0675, ODM-0676, ODM-0677, ODM-0678, ODM-0679, ODM-0680, ODM-0681, ODM-0682, ODM-0683, ODM-0684, ODM-0685, ODM-0687
- **Acceptance criteria:**
  - The page-resources view lists every request of the page with status (blocked, redirected, allowed, whitelisted, cosmetic, first/third party) and type; each filter and search returns exactly the matching requests on the resource test page; copy and details show the request URL and headers.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0637, ODM-0639, ODM-0640, ODM-0641, ODM-0642, ODM-0643, ODM-0644, ODM-0645, ODM-0646, ODM-0647, ODM-0648, ODM-0649, ODM-0651, ODM-0652, ODM-0653, ODM-0654, ODM-0655, ODM-0656, ODM-0657, ODM-0658, ODM-0659, ODM-0660, ODM-0661, ODM-0662, ODM-0663, ODM-0664, ODM-0665, ODM-0666, ODM-0668, ODM-0669, ODM-0670, ODM-0671, ODM-0672, ODM-0673, ODM-0674, ODM-0675, ODM-0676, ODM-0677, ODM-0678, ODM-0679, ODM-0680, ODM-0681, ODM-0682, ODM-0683, ODM-0684, ODM-0685, ODM-0687 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00815 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-134 — Site settings

- **Statement:** The download module shall provide these capabilities of "Site settings" in B2 Built-in browser: Search; Search; Delete; Use browser setting.
- **Priority:** P1 · **Rows:** 4 · **Release:** held pending DT-002 (D-079) (4)
- **Source row IDs:** ODM-0699, ODM-0701, ODM-0702, ODM-1150
- **Acceptance criteria:**
  - Site settings can be searched and deleted; 'use browser setting' returns a site to the default.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0699, ODM-0701, ODM-0702, ODM-1150 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00816 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-135 — Text viewer

- **Statement:** The download module shall provide these capabilities of "Text viewer" in B2 Built-in browser: Search; Save; Text size; Word wrap.
- **Priority:** P1 · **Rows:** 4 · **Release:** held pending DT-002 (D-079) (4)
- **Source row IDs:** ODM-0703, ODM-0704, ODM-0705, ODM-0706
- **Acceptance criteria:**
  - The text viewer opens a text file, searches, saves, changes text size and word wrap.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0703, ODM-0704, ODM-0705, ODM-0706 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00817 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-136 — Open in app

- **Statement:** The download module shall provide these capabilities of "Open in app" in B2 Built-in browser: Search; Help; Sort; Sort: Domain name asc; Sort: Domain name desc; Sort: Mapping asc; Sort: Mapping desc; Delete; Import; Export; Export all; Reset; Domain to app mapping.
- **Priority:** P1 · **Rows:** 13 · **Release:** held pending DT-002 (D-079) (13)
- **Source row IDs:** ODM-0725, ODM-0726, ODM-0727, ODM-0728, ODM-0729, ODM-0730, ODM-0731, ODM-0732, ODM-0733, ODM-0734, ODM-0735, ODM-0736, ODM-1151
- **Acceptance criteria:**
  - Domain-to-app mappings can be added, searched, sorted, deleted, imported, exported and reset; a mapped domain opens in its app after confirmation (external-app confirmation of FR-115).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0725, ODM-0726, ODM-0727, ODM-0728, ODM-0729, ODM-0730, ODM-0731, ODM-0732, ODM-0733, ODM-0734, ODM-0735, ODM-0736, ODM-1151 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00818 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-137 — Userscripts

- **Statement:** The download module shall provide these capabilities of "Userscripts" in B2 Built-in browser: View; Export; Delete; Copy source url; Check for updates; Search; Help; Sort; Sort: Name asc; Sort: Name desc; Sort: Date added asc; Sort: Date added desc; Sort: Date updated asc; Sort: Date updated desc; Sort: Execution count asc; Sort: Execution count desc; Enable all; Disable all; Import; Export; Export all; Delete; Delete all; Install from url; Userscript sources; Manage permissions; Check for updates automatically; Allow download without confirmation; GM_* API surface; Subresource integrity for @require/@resource. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes Manage permissions [ODM-1089, alias of ODM-0743 (D-088 (2))]; Check for updates automatically [ODM-1092, alias of ODM-0757 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 30 · **Release:** held pending DT-002 (D-079) (30)
- **Source row IDs:** ODM-0737, ODM-0738, ODM-0739, ODM-0741, ODM-0742, ODM-0743, ODM-0744, ODM-0745, ODM-0746, ODM-0747, ODM-0748, ODM-0749, ODM-0750, ODM-0751, ODM-0752, ODM-0753, ODM-0754, ODM-0755, ODM-0756, ODM-0757, ODM-0758, ODM-0759, ODM-0760, ODM-0761, ODM-0762, ODM-1086, ODM-1087, ODM-1093, ODM-1096, ODM-1097 (Correction round 3 (2026-11-18) removed: ODM-1090 — UI copy, not a feature (RT-OBJ-003); ODM-1091 — UI copy, not a feature (RT-OBJ-003)) (Board ruling D-088 (2026-11-18): removed ODM-1089 — alias of ODM-0743 (D-088 (2)); ODM-1092 — alias of ODM-0757 (D-088 (2)))
- **Acceptance criteria:**
  - Userscripts can be installed, viewed, exported, deleted, searched, sorted and updated; 'check for updates' fetches from the script's source URL; each script runs only on the sites its metadata and the user's permissions allow (test pages on matching and non-matching origins).
  - A script's permissions are shown before install and can be changed later; a disabled script does not run.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection.; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (ODM-1096, ODM-1097) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1090, ODM-1091 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0737, ODM-0738, ODM-0739, ODM-0741, ODM-0742, ODM-0743, ODM-0744, ODM-0745, ODM-0746, ODM-0747, ODM-0748, ODM-0749, ODM-0750, ODM-0751, ODM-0752, ODM-0753, ODM-0754, ODM-0755, ODM-0756, ODM-0757, ODM-0758, ODM-0759, ODM-0760, ODM-0761, ODM-0762, ODM-1086, ODM-1087, ODM-1093, ODM-1096, ODM-1097 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00819 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-138 — Reader

- **Statement:** The download module shall provide these capabilities of "Reader" in B2 Built-in browser: Search; Invert color; Text size; Reset text color & size; Save.
- **Priority:** P1 · **Rows:** 5 · **Release:** held pending DT-002 (D-079) (5)
- **Source row IDs:** ODM-0770, ODM-0772, ODM-0773, ODM-0775, ODM-0776
- **Acceptance criteria:**
  - Reader view supports search, invert colour, text size, reset and save; the saved reader page opens offline.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0770, ODM-0772, ODM-0773, ODM-0775, ODM-0776 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00820 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-139 — Options (strings only)

- **Statement:** The download module shall provide these capabilities of "Options (strings only)" in B2 Built-in browser: Stop video auto play in browser; Close current tab after opening new tab; Capture anchor & image long press event; Try to fix the keyboard fluctuation when browser menu is opened while keyboard is open in bottom address ba...; Show tabs in navigation drawer; Set maximum number of lines for target url shown in the popup/new tab warning dialog.
- **Priority:** P1 · **Rows:** 6 · **Release:** held pending DT-002 (D-079) (6)
- **Source row IDs:** ODM-1173, ODM-1174, ODM-1175, ODM-1176, ODM-1177, ODM-1178
- **Acceptance criteria:**
  - Each listed option (stop video autoplay, close current tab after opening a new one, capture long-press events, keyboard fix, tabs in the navigation drawer, target-URL line limit) changes behaviour as labelled; options known only from strings are re-checked against the genuine app before build.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-1173, ODM-1174, ODM-1175, ODM-1176, ODM-1177, ODM-1178 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00821 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-140 — Engine

- **Statement:** The download module shall provide these capabilities of "Engine" in B2 Built-in browser: Lightning browser base (acr.browser.lightning); Fullscreen video in browser; System WebView update prompt.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (2); held pending DT-002 (D-079) (1)
- **Source row IDs:** ODM-1365, TDM-0226, TDM-0227
- **Acceptance criteria:**
  - Full-screen video works in the browser; when Android System WebView is outdated, the update prompt opens its store or settings page; the 'Lightning browser base' row is a 1DM+ implementation detail and is not built as a feature (closed with that reason).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (ODM-1365, TDM-0226) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-1365 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00822 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-141 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B2 Built-in browser: Userscript manager; Per-script permissions and updates; Hide browser from the app menu; Home-screen shortcut to the WebView; First-use explanation dialog; 'Back to FDM' menu item; Skip download editor when download image option is used by long pressing on an image; Disable dark mode in preview dialog; Make Incognito tab default; Download link capture behaviour; Enable Cookies in Incognito Mode; Browser; Shortcut tiles; Never offer or auto-translate these languages; Select/Reorder shortcut items; Hand button to reach the top of the screen; Set as default browser; Text encoding list; Enable Fullscreen for videos; Address bar with URL autocomplete and search; Block Domain / Block Link / Block Image from page. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Browser mixed-content compatibility mode; removes Rendering Mode [ODM-1171, alias of ODM-0304 (D-088 (2))].) (Board ruling D-091 (2026-11-18): adds Per-site certificate exception with fingerprint, reviewable and removable in Settings.)
- **Priority:** P1 · **Rows:** 23 · **Release:** R2 (11); held pending DT-002 (D-079) (12)
- **Source row IDs:** B-0231, B-0232, B-0270, B-0272, FDM-0121, FDM-0126, ODM-0183, ODM-0228, ODM-0289, ODM-0294, ODM-0298, ODM-0455, ODM-1124, ODM-1131, ODM-1146, ODM-1148, ODM-1166, ODM-1172, TDM-0086, TDM-0209, TDM-0220, S-0006, S-0102 (Correction round 3 (2026-11-18) removed: ODM-1083 — UI copy, not a feature (RT-OBJ-003); ODM-1164 — UI copy, not a feature (RT-OBJ-003)) (Board ruling D-088 (2026-11-18): added S-0006; removed ODM-1171 — alias of ODM-0304 (D-088 (2))) (Board ruling D-091 (2026-11-18): added S-0102)
- **Acceptance criteria:**
  - Each listed browser feature (userscript manager and per-script permissions and updates, hide browser from app menu, WebView home-screen shortcut, first-use explanation, return-to-download-list menu item, skip editor for images, preview-dialog dark mode, incognito by default, link-capture behaviour, cookies in incognito, password-manager reset, shortcut tiles, address bar with autocomplete and search, block domain / link / image from page) produces its labelled result in one scripted case.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection.; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (ODM-1172, TDM-0086) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1083, ODM-1164 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0183, ODM-0228, ODM-0289, ODM-0294, ODM-0298, ODM-0455, ODM-1124, ODM-1131, ODM-1146, ODM-1148, ODM-1166, ODM-1172 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [S-0006] (Board ruling D-088 (2026-11-18)) Mixed-content compatibility mode is off by default; when the user turns it on for a site, HTTP sub-resources load on that HTTPS page only, and a warning names the risk (§24 safe connections).
  - [S-0102] (Board ruling D-091 (2026-11-18); scope per Board ruling D-093 (1), 2026-11-19: the default choice on the dialog is "allow once" and stores nothing; the per-site exception is a separate explicit opt-in that shows the SHA-256 fingerprint before storing) Choosing the opt-in "remember for this site" on the certificate-error dialog (ADM-0399) stores an exception for that host and that SHA-256 fingerprint only; the exception is listed in Settings with host, fingerprint and date and can be removed; a changed certificate or another host shows the error again; nothing is stored without the user's explicit choice (§24 safe network connections).
- **Test reference:** TC-00823, TC-01123, TC-01138 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01123. Board ruling D-091 (2026-11-18): added TC-01138.

#### FR-142 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 3 P2 capabilities of B2 Built-in browser listed here, each as described in its baseline row: Real browser-extension support; Enable Adobe Flash; uBO-syntax scriptlets, redirect resources and user rules.
- **Priority:** P2 · **Rows:** 3 · **Release:** R3 (2); held pending DT-002 (D-079) (1)
- **Source row IDs:** B-0233, ODM-0186, B-0230
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Downloads started from pages in the built-in browser are captured on the S5 reference page set at the rate fixed after spike S5 (build plan proposal: manifest captured on ≥ 80% of 30 unprotected pages).
  - Provisional, category level (correction round 1): Incognito tabs leave no cookies, history or cache after close (storage inspection).
  - Provisional, category level (correction round 1): WebView hardening checklist (file access off, mixed content blocked, JavaScript bridges limited) passes 100% (NFR-SAF-02).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0186 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B3 Media and stream download

#### FR-143 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in B3 Media and stream download: Editor (add / edit download): Streams; Progressive media files; TS to MP4 conversion.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1b (3)
- **Source row IDs:** ADM-0097, B-0355, B-0366
- **Acceptance criteria:**
  - [ADM-0097] For a detected stream with several variants or parts, the editor lists them with resolution, bitrate and size where known, and only the selected streams are downloaded.
  - [B-0355] A progressive media file (MP4, MP3) downloads through the normal engine with resume and SHA-256 match.
  - [B-0366] A finished TS file is converted to MP4 without re-encoding; the MP4 plays, its duration is within one segment of the source, and on failure the TS is kept (fallback to TS).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00246, TC-00824, TC-00825, TC-00826 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-144 — Extraction engine

- **Statement:** The download module shall provide these capabilities of "Extraction engine" in B3 Media and stream download: Site extractor framework; Generic extractor fallback; Self-update of the extractor engine; Player-client selection; Extractor arguments; Hidden-browser assisted extraction; Runtime packages upgradable separately; Social-media download buttons; WhatsApp Status and similar status saving. (Board ruling D-088 (2026-11-18): removes Multi-item picker for carousel posts [B-0288, moved to FR-365 (P1 → P2; tier T1 → T3)].)
- **Priority:** P1 · **Rows:** 9 · **Release:** R4 (9)
- **Source row IDs:** B-0273, B-0274, B-0275, B-0280, B-0281, B-0282, B-0284, B-0286, B-0289 (Board ruling D-088 (2026-11-18): removed B-0288 — moved to FR-365 (P1 → P2; tier T1 → T3))
- **Acceptance criteria:**
  - The Extractor Pack (separately distributed, licence strategy b) resolves formats on the reference site set within PS-23 on D1 (S4 proposal: ≤ 10 s on a 2 GB device); the generic fallback extracts media from pages without a site extractor.
  - Self-update of the extractor and its runtime packages (reworded by Board ruling D-093 (2026-11-19), BD-06 F-14, to the D-083 (1)/D-085 form) installs a pack APK only when its SHA-256 matches the published value and it carries the same signing key as the installed pack, and a runtime package only when its SHA-256 matches the published value; the user confirms; it can roll back to the previous version; a broken pack never stops plain HTTP downloads. DEFERRED (§25): offline-key-signed post-install updates of the pack's Python files (System_Architecture §9.7 item 4); recorded, not deleted; only the sponsor can reinstate them. Previous text: "installs only signed packs and can roll back to the previous version; a broken pack never stops plain HTTP downloads".
  - Social-media buttons, carousel multi-item picker and status savers list every item of the reference posts; player-client selection, extractor arguments and hidden-browser assisted extraction change the extraction as labelled.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0289) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00827 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-145 — Formats and quality

- **Statement:** The download module shall provide these capabilities of "Formats and quality" in B3 Media and stream download: Format listing; Format sorting string; Quality / codec / container presets; Quality picker for sniffed streams; Multiple audio / video streams in one file; Merge output container choice; One-tap audio-only / mute / remux variants; Audio extraction with format and quality; Dubbed audio / preferred language; Format filters in the picker; Audio / video / command tabs with remembered type; Hide unsupported streams.
- **Priority:** P1 · **Rows:** 12 · **Release:** R4 (12)
- **Source row IDs:** B-0297, B-0299, B-0300, B-0301, B-0303, B-0304, B-0306, B-0307, B-0308, B-0309, B-0310, B-0311
- **Acceptance criteria:**
  - Format listing equals the extractor's format list for the reference videos; sorting strings, presets, filters and the quality picker select the expected format in 100% of fixture cases; separate audio and video streams merge into the chosen container without re-encoding; audio-only extraction gives the chosen format and quality.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00828 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-146 — Playlists and channels

- **Statement:** The download module shall provide these capabilities of "Playlists and channels" in B3 Media and stream download: Playlist download; Per-item playlist editing; Bulk edit and sort of playlist items; Channel download; Observe sources / subscriptions; Future uploads only; Sync with source; Retry missing downloads of a source; Download archive; Search as input; M3U / IPTV channel lists.
- **Priority:** P1 · **Rows:** 11 · **Release:** R4 (11)
- **Source row IDs:** B-0315, B-0316, B-0317, B-0319, B-0320, B-0321, B-0322, B-0323, B-0330, B-0331, B-0334
- **Acceptance criteria:**
  - Playlist and channel downloads fetch every item once; the download archive prevents re-downloading items already done; observed sources fetch only new items (future uploads only when set); 'retry missing' fetches only failed items; M3U/IPTV lists expand to their channels.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00829 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-147 — Workflow

- **Statement:** The download module shall provide these capabilities of "Workflow" in B3 Media and stream download: Quick-download mode / Smart Mode; Retry failed fetches; Custom command templates; Built-in terminal; Custom post-processor arguments / extra flags per item.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** B-0336, B-0338, B-0340, B-0341, B-0346
- **Acceptance criteria:**
  - Quick-download (smart) mode starts with the default format without the picker; failed fetches are retried per FR-010 rules; custom command templates and post-processor arguments run only in the Extractor Pack context and are shown to the user before use.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00830 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-148 — Subtitles

- **Statement:** The download module shall provide these capabilities of "Subtitles" in B3 Media and stream download: Subtitle capture in the sniffer; Subtitle download with language list; Embed subtitles; Subtitle format conversion; Download subtitles inside Videos folder.
- **Priority:** P1 · **Rows:** 5 · **Release:** R4 (4); held pending DT-002 (D-079) (1)
- **Source row IDs:** B-0349, B-0350, B-0351, B-0353, ODM-0131
- **Acceptance criteria:**
  - Subtitles captured by the sniffer or listed by the extractor download in the chosen languages, embed into the container or convert format as set, and are saved in the chosen folder; the timing of an embedded subtitle equals the source file.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0131 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00831 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-149 — Stream protocols

- **Statement:** The download module shall provide these capabilities of "Stream protocols" in B3 Media and stream download: HLS AES-128 clear-key decryption; HLS key and IV supplied by the user [legal review required before scheduling]; Merge separate audio and video; Force merge with missing parts; MKV output; Download sections / clip by time or chapter; Concurrent fragment downloads; Keep fragments; blob: / MSE playback detection.
- **Priority:** P1 · **Rows:** 9 · **Release:** R2 (8); not scheduled until legal review (1: B-0358)
- **Source row IDs:** B-0357, B-0358, B-0364, B-0365, B-0368, B-0373, B-0377, B-0379, B-0384
- **Acceptance criteria:**
  - HLS with AES-128 clear-key, the key fetched from the playlist's own key URI in the same authorised session, decrypts to a playable file; separate audio and video merge; 'force merge with missing parts' produces a file and reports which parts are missing; MKV output, clip download by time or chapter, concurrent fragment download and 'keep fragments' behave as labelled.
  - blob:/MSE playback is detected and the underlying manifest is offered when one exists; DRM-signalled streams are refused (NFR-LEG-01).
  - Refusal rule (circumvention correction 2026-11-18): any DRM signal (KEYFORMAT other than identity, SAMPLE-AES or SAMPLE-AES-CTR, DASH ContentProtection, an EME licence request) stops the task before any key is fetched or used; no key is ever accepted for such a stream. B-0357 (clear-key, not DRM) is kept and referred to counsel with this FR before R2; this settles B-0357 against B-0427 ("never decrypt" applies to DRM).
  - Legal review (class c): B-0358 "HLS key and IV supplied by the user" is not scheduled until counsel's written opinion; if released it accepts only METHOD=AES-128 playlists with no DRM signal (Media_Acquisition_Specification P-1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0384) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00832 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-361 — Stream protocols — R4 part

- **Statement:** The download module shall provide these capabilities of "Stream protocols" in B3 Media and stream download: Multi-cut with merge.
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-149 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0374
- **Acceptance criteria:**
  - Multi-cut with merge produces one file containing exactly the chosen ranges in order (duration check).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01075 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-150 — Live streams

- **Statement:** The download module shall provide these capabilities of "Live streams" in B3 Media and stream download: Live stream recording; Live from start; Wait for scheduled video.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** B-0389, B-0391, B-0392
- **Acceptance criteria:**
  - Live-stream recording records until stopped or until the set duration; 'live from start' begins at the earliest available segment; 'wait for scheduled video' starts when the stream goes live (fixture live server).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00833 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-151 — Metadata

- **Statement:** The download module shall provide these capabilities of "Metadata" in B3 Media and stream download: Embed thumbnail / cover art; Save thumbnail as file; Embed metadata tags; Album-artist and playlist-as-album options; Embed chapters.
- **Priority:** P1 · **Rows:** 5 · **Release:** R4 (5)
- **Source row IDs:** B-0403, B-0404, B-0405, B-0407, B-0409
- **Acceptance criteria:**
  - Thumbnails, cover art, metadata tags, album-artist options and chapters are embedded (or saved as files) and read back equal to the source metadata by a reference tool.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00834 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-362 — Metadata — R2 part

- **Statement:** The download module shall provide these capabilities of "Metadata" in B3 Media and stream download: Edit metadata before download; Split by chapters; Metadata sidecar files; Lyrics fetch and embed.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4) · **Split from:** FR-151 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0406, B-0410, B-0413, B-0414
- **Acceptance criteria:**
  - Metadata edited before download, chapter splitting, sidecar files and lyrics embedding produce the expected files and tags (reference tool read-back).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01076 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-152 — SponsorBlock

- **Statement:** The download module shall provide these capabilities of "SponsorBlock" in B3 Media and stream download: SponsorBlock: mark segments as chapters; SponsorBlock: remove segments; SponsorBlock custom API URL; DeArrow and Return YouTube Dislike add-ons.
- **Priority:** P1 · **Rows:** 4 · **Release:** R4 (4)
- **Source row IDs:** B-0420, B-0421, B-0422, B-0424
- **Acceptance criteria:**
  - SponsorBlock segments are marked as chapters or removed as set, using the configured API URL; the removed duration equals the segments' total; DeArrow and Return YouTube Dislike add-ons are re-checked before build (third-party services, privacy note shown).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00835 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-153 — Sniffer

- **Statement:** The download module shall provide these capabilities of "Sniffer" in B3 Media and stream download: Show download floating button at bottom right instead of showing download button in toolbar; Show webpage title in captured file list; Download; Remove link; Copy download link; Show download link; Search by image; Search by image in background; Download count; Show video links which don't have audio; Disable custom sniffing; Content type/Mime type. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 12 · **Release:** held pending DT-002 (D-079) (12)
- **Source row IDs:** ODM-0178, ODM-0296, ODM-0353, ODM-0354, ODM-0355, ODM-0357, ODM-0358, ODM-0359, ODM-0382, ODM-0971, ODM-0978, ODM-0980 (Correction round 3 (2026-11-18) removed: ODM-0972 — UI copy, not a feature (RT-OBJ-003); ODM-0973 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - The sniffer options (floating button, page title in captured list, download/remove/copy/show link, search by image, download count, video-without-audio items, custom sniffing off, MIME type display) act as labelled on the S5 reference pages.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0972, ODM-0973 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0178, ODM-0296, ODM-0353, ODM-0354, ODM-0355, ODM-0357, ODM-0358, ODM-0359, ODM-0382, ODM-0971, ODM-0978, ODM-0980 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00836 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-154 — Browser media

- **Statement:** The download module shall provide these capabilities of "Browser media" in B3 Media and stream download: Play video in landscape mode when entering Full-screen; Try to keep Video aspect ratio in PIP mode; Media playback on minimize; Show buffering indicator; Overlay toolbar position (portrait); Overlay toolbar position (landscape); Single-line scrollable overlay toolbar; Show overlay toolbar icon labels; Overlay auto-hide delay; Overlay gesture area height; Double-tap skip interval; Touch and hold to seek; Video Player Overlay Persist Settings.
- **Priority:** P1 · **Rows:** 13 · **Release:** held pending DT-002 (D-079) (13)
- **Source row IDs:** ODM-0202, ODM-0203, ODM-0204, ODM-0208, ODM-0209, ODM-0210, ODM-0211, ODM-0212, ODM-0213, ODM-0214, ODM-0215, ODM-0216, ODM-0219
- **Acceptance criteria:**
  - Browser media options (landscape on full screen, PiP aspect ratio, playback on minimise, buffering indicator, overlay toolbar position/labels/auto-hide/gesture area, double-tap skip, touch-and-hold seek, persisted overlay settings) act as labelled on the video test page.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0202, ODM-0203, ODM-0204, ODM-0208, ODM-0209, ODM-0210, ODM-0211, ODM-0212, ODM-0213, ODM-0214, ODM-0215, ODM-0216, ODM-0219 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00837 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-155 — Stream

- **Statement:** The download module shall provide these capabilities of "Stream" in B3 Media and stream download: Stream; Stream using. (Board ruling D-088 (2026-11-18): removes Stream [ODM-0350, alias of ODM-0349 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 2 · **Release:** held pending DT-002 (D-079) (2)
- **Source row IDs:** ODM-0349, ODM-1122 (Board ruling D-088 (2026-11-18): removed ODM-0350 — alias of ODM-0349 (D-088 (2)))
- **Acceptance criteria:**
  - 'Stream' and 'stream using' open a supported media link in the internal or chosen external player without downloading the whole file first.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0349, ODM-1122 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00838 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-156 — Overlay player

- **Statement:** The download module shall provide these capabilities of "Overlay player" in B3 Media and stream download: Mute; Rotate; Custom speed; Visual Boost; Bg play; Minimize; Download; Video info; Jump to time; Drag toolbar; Report playback issue. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 11 · **Release:** held pending DT-002 (D-079) (11)
- **Source row IDs:** ODM-1101, ODM-1102, ODM-1104, ODM-1106, ODM-1108, ODM-1109, ODM-1110, ODM-1111, ODM-1112, ODM-1118, ODM-1119 (Correction round 3 (2026-11-18) removed: ODM-1120 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Overlay player controls (mute, rotate, speed, visual boost, background play, minimise, download, video info, jump to time, drag toolbar, report playback issue) act as labelled; an undecodable video shows its message.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1120 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-1101, ODM-1102, ODM-1104, ODM-1106, ODM-1108, ODM-1109, ODM-1110, ODM-1111, ODM-1112, ODM-1118, ODM-1119 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00839 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-363 — Overlay player — R4 part

- **Statement:** The download module shall provide these capabilities of "Overlay player" in B3 Media and stream download: Subtitle delay (milliseconds); Subtitle text color.
- **Priority:** P1 · **Rows:** 2 · **Release:** held pending DT-002 (D-079) (2) · **Split from:** FR-156 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** ODM-1116, ODM-1117
- **Acceptance criteria:**
  - Subtitle delay and subtitle text colour apply in the overlay player (visual check against a timed subtitle fixture).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-1116, ODM-1117 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01077 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-157 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B3 Media and stream download: File name from page title; DRM play-request handling option; Enter both the video link and the audio link; Click here to view captured AES-128 decryption keys; DRM video playback choices. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (2); held pending DT-002 (D-079) (3); not scheduled until legal review (1: ODM-0974)
- **Source row IDs:** B-0292, B-0427, ODM-0903, ODM-0974, ODM-1193 (Correction round 3 (2026-11-18) removed: ODM-0899 — UI copy, not a feature (RT-OBJ-003); ODM-1337 — APK evidence annex (RT-OBJ-002))
- **Acceptance criteria:**
  - File names from the page title are used when set; when the user supplies a video link and an audio link they are merged into one file; DRM play requests are refused or handed to the system player, never captured or decrypted (NFR-LEG-01).
  - Legal review (class c): viewing captured AES-128 keys (ODM-0974) is not scheduled until counsel's opinion, because it exposes keys for reuse outside the session.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0899 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0903, ODM-0974, ODM-1193 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00840 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-364 — Other P1 features of this category — R4 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B3 Media and stream download: Cookie injection into the native extractor.
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-157 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0402
- **Acceptance criteria:**
  - Cookies injected into the Extractor Pack are those of the matching site only (test server log).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-01078 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-158 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 36 P2 capabilities of B3 Media and stream download listed here, each as described in its baseline row: Crop video; SABR-era YouTube delivery handling; "Download this video" floating panel; Capture from the start regardless of playback position; Panel file-type list; Minimum size for the video button; Disable panel globally or per site; MP4 instead of TS switch; Track selection filters; Live stream stop-and-save; DRM detection and refusal; Panel for protected content with fallback attempt; Config files, aliases and presets; Simulate / JSON metadata dump; Custom progress template; Compatibility options; HLS fMP4 / CMAF segments; HLS discontinuities and ad-segment filtering; DASH live (dynamic MPD); Smooth Streaming (ISM); MPEG-TS container for live HLS; Partial range of a stream; Binary merge vs remux modes; Skip or abort on unavailable fragments; HTTP chunk size for throttled hosts; Offline cache download with requirements; HLS redundant-stream failover and interstitials; Live edge, DVR window and catch-up; Record while playing; Username / password, 2FA and netrc; OAuth login to sites; Video password; Parse / replace metadata by regex; Remove chapters by regex; Comments download; Container fixups. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Skip duplicate stream manifests in the media sniffer; Minimum media size threshold for sniffed video (XDM default 1024 KB); HLS playlist capture by an injected page hook script.)
- **Priority:** P2 · **Rows:** 39 · **Release:** R3 (36); not scheduled until legal review (3: B-0386, S-0014, S-0021)
- **Source row IDs:** B-0375, B-0386, B-0290, B-0291, B-0293, B-0294, B-0295, B-0367, B-0370, B-0390, B-0425, B-0426, B-0342, B-0343, B-0344, B-0345, B-0359, B-0360, B-0362, B-0363, B-0369, B-0372, B-0376, B-0378, B-0380, B-0383, B-0385, B-0393, B-0395, B-0398, B-0399, B-0400, B-0408, B-0411, B-0417, B-0418, S-0014, S-0015, S-0021 (Correction round 3 (2026-11-18) removed: B-0387 — moved to FR-159 (P4, Unscheduled)) (Board ruling D-088 (2026-11-18): added S-0014, S-0015, S-0021) (Board ruling D-091 (2026-11-18): S-0021, S-0014 held for legal review (class (c), D-091 (2)))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): HLS and DASH reference streams merge to a playable file; the merged duration is within one segment of the manifest duration and the container parses with Media3.
  - Provisional, category level (correction round 1): DRM-protected streams are detected and refused with an explanation on 100% of the S5 DRM reference pages; no decryption is attempted (NFR-LEG-01).
  - Provisional, category level (correction round 1): Extractor-based items (Extractor Pack) pass the reference-site list; an extractor update reaches users within the time target of build plan §5.6 (≤ 72 h from upstream release).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0386, B-0359) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0014, S-0015, S-0021 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) S-0021, S-0014 are class (c) and held for counsel (07_FEASIBILITY/Circumvention_Exclusions.md, Counsel_Brief.md); they are not built or shipped in any release until counsel's written opinion allows it (D-089).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-365 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 24 P2 capabilities of B3 Media and stream download listed here, each as described in its baseline row: YouTube downloading [legal review required before scheduling]; Extractor plugin system; Recommendations and personal feeds; Live TV channel catalogue; Burn-in subtitles; 4K / 8K and AV1 recognition; Variants per media link; Single video or whole playlist prompt; Format selection expressions; Check formats before download; Prefer free formats; HDR / Dolby Vision / VVC awareness; Date filters; Match filters; File-size limits for items; Age limit; Max downloads / break on existing; Skip playlist after N errors; External subtitle search; Multi-audio and multi-subtitle muxing; Embed info JSON; Internet shortcut files; Concatenate playlist into one file; Privacy-preserving segment lookup. (Board ruling D-088 (2026-11-18): adds Multi-item picker for carousel posts; Mark as watched on the site; Resume from saved metadata; Extractor allow / deny list; Per-site "currently broken" status; In-process embedding API with hooks; Pin or roll back the engine version; Random playlist order.)
- **Priority:** P2 · **Rows:** 32 · **Release:** R4 (31); not scheduled until legal review (1: B-0277) · **Split from:** FR-158 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0277, B-0283, B-0332, B-0335, B-0352, B-0313, B-0314, B-0318, B-0298, B-0302, B-0305, B-0312, B-0324, B-0325, B-0326, B-0327, B-0328, B-0329, B-0354, B-0371, B-0412, B-0415, B-0419, B-0423, B-0288, S-0042, S-0043, S-0044, S-0046, S-0048, S-0049, S-0050 (Board ruling D-088 (2026-11-18): added B-0288, S-0042, S-0043, S-0044, S-0046, S-0048, S-0049, S-0050)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): HLS and DASH reference streams merge to a playable file; the merged duration is within one segment of the manifest duration and the container parses with Media3.
  - Provisional, category level (correction round 1): DRM-protected streams are detected and refused with an explanation on 100% of the S5 DRM reference pages; no decryption is attempted (NFR-LEG-01).
  - Provisional, category level (correction round 1): Extractor-based items (Extractor Pack) pass the reference-site list; an extractor update reaches users within the time target of build plan §5.6 (≤ 72 h from upstream release).
  - Refusal rule (circumvention correction 2026-11-18): the Extractor Pack ships no JavaScript challenge solver (yt-dlp-ejs or equivalent) and no PO-token provider, and does not fetch a variant a service withholds (watermark-free copies); an extractor that needs them reports "not supported" (B-0278, B-0279, B-0287 EXCLUDED; NFR-LEG-03).
  - Legal review (class c): B-0277 YouTube downloading is not scheduled until counsel's opinion (Legal_Restrictions_Report R1); without B-0278/B-0279 it may not be feasible at all.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0335) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows B-0288, S-0042, S-0043, S-0044, S-0046, S-0048, S-0049, S-0050 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-159 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 9 P4 capabilities of B3 Media and stream download listed here, each as described in its baseline row: Legacy player panels and FLV saving; Adobe HDS; Metadata-driven music matching; Real-time merge while recording; Low-latency and platform options; TV-provider (Adobe Pass) login; Extended attributes; Licensed offline DRM playback; RTMP / MMS / RTSP legacy streams. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds External yt-dlp integration with user-set yt-dlp, ffmpeg and Deno paths and extra arguments.)
- **Priority:** P4 · **Rows:** 10 · **Release:** Unscheduled (10)
- **Source row IDs:** B-0296, B-0388, B-0333, B-0394, B-0396, B-0401, B-0416, B-0430, B-0387, S-0016 (B-0285 EXCLUDED 2026-11-18) (added in Correction round 3 (2026-11-18): B-0387) (Board ruling D-088 (2026-11-18): added S-0016)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): HLS and DASH reference streams merge to a playable file; the merged duration is within one segment of the manifest duration and the container parses with Media3.
  - Provisional, category level (correction round 1): DRM-protected streams are detected and refused with an explanation on 100% of the S5 DRM reference pages; no decryption is attempted (NFR-LEG-01).
  - Provisional, category level (correction round 1): Extractor-based items (Extractor Pack) pass the reference-site list; an extractor update reaches users within the time target of build plan §5.6 (≤ 72 h from upstream release).
  - Refusal rule (circumvention correction 2026-11-18): no geo-verification workaround and no fabricated X-Forwarded-For (B-0285 EXCLUDED; NFR-LEG-03). Licensed offline DRM playback (B-0430) only through a licensed integration agreed with the rights holder.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
  - (Board ruling D-088 (2026-11-18)) Added rows S-0016 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B4 Site and content capture

#### FR-160 — Site grabber

- **Statement:** The download module shall provide these capabilities of "Site grabber" in B4 Site and content capture: Crawl depth levels. (Board ruling D-088 (2026-11-18): removes Overwrite existing files [B-0441, moved to FR-164 (P1 → P2; tier T1 → T2)]; File-type filters [B-0449, moved to FR-164 (P1 → P2; tier T1 → T2)]; Size and path filters [B-0452, moved to FR-164 (P1 → P2; tier T1 → T2)]; Grabber main window [B-0454, moved to FR-164 (P1 → P2; tier T1 → T2)].)
- **Priority:** P1 · **Rows:** 1 · **Release:** R3 (1)
- **Source row IDs:** B-0443 (Board ruling D-088 (2026-11-18): removed B-0441 — moved to FR-164 (P1 → P2; tier T1 → T2); B-0449 — moved to FR-164 (P1 → P2; tier T1 → T2); B-0452 — moved to FR-164 (P1 → P2; tier T1 → T2); B-0454 — moved to FR-164 (P1 → P2; tier T1 → T2))
- **Acceptance criteria:**
  - The site grabber main window: crawl depth levels, file-type, size and path filters return the links that match the filters on the 50-site reference set (R3 exit criterion); 'overwrite existing files' follows the conflict policy of FR-005; a grab never downloads more than the user-confirmed estimate.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00841 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-161 — Page saving

- **Statement:** The download module shall provide these capabilities of "Page saving" in B4 Site and content capture: Page to PDF; Reader-mode text extraction.
- **Priority:** P1 · **Rows:** 2 · **Release:** R2 (2)
- **Source row IDs:** B-0478, B-0480
- **Acceptance criteria:**
  - A page saved to PDF opens in a PDF reader with the page text; reader-mode extraction gives the article text without navigation and ads.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0478, B-0480) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00842 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-366 — Page saving — R4 part

- **Statement:** The download module shall provide these capabilities of "Page saving" in B4 Site and content capture: Save page offline.
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-161 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0470
- **Acceptance criteria:**
  - 'Save page offline' stores the page with its resources and opens it with the network off.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01079 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-162 — Grabber

- **Statement:** The download module shall provide these capabilities of "Grabber" in B4 Site and content capture: Search; Filter; Sort; Sort: Size desc; Sort: Size asc; Sort: Detected asc; Sort: Detected desc; Sort: Name desc; Sort: Name asc; Sort: File type; Set number of threads; Recurse into pages which are from same domain only; Select file types to grab; Select tabs to grab; Export all page links. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 15 · **Release:** held pending DT-002 (D-079) (15)
- **Source row IDs:** ODM-0600, ODM-0601, ODM-0602, ODM-0603, ODM-0604, ODM-0605, ODM-0606, ODM-0607, ODM-0608, ODM-0609, ODM-0610, ODM-0962, ODM-0963, ODM-0965, ODM-0966 (Correction round 3 (2026-11-18) removed: ODM-0967 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Grabber search, filter, sort (size, detected, name, type, both directions), thread count, recursion to same-site pages, file-type selection and tab selection return the expected lists on the grabber test site; the number of threads never exceeds the setting.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0967 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0600, ODM-0601, ODM-0602, ODM-0603, ODM-0604, ODM-0605, ODM-0606, ODM-0607, ODM-0608, ODM-0609, ODM-0610, ODM-0962, ODM-0963, ODM-0965, ODM-0966 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00843 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-163 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B4 Site and content capture: Podcast subscription; Create ... account; Image Preview for URL Link; Grabber limit and error notices.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (3); held pending DT-002 (D-079) (1)
- **Source row IDs:** B-0492, ODM-0516, TDM-0041, TDM-0205
- **Acceptance criteria:**
  - Podcast subscriptions fetch new episodes; image preview for URL links shows the image when enabled; grabber limit and error notices appear when the item cap, request cap or errors are hit (fixture site); the 'create account' row is re-checked and closed if it needs a vendor account.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0492) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0516 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00844 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-164 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 51 P2 capabilities of B4 Site and content capture listed here, each as described in its baseline row: Site grabber / spider; Four-step grabber wizard; Project templates; Start page and protocol; Site login for crawling; Logout page exclusion; Named saved projects; Save by category or to a single folder; Keep relative sub-folders; Convert links for offline browsing; Add checked files to the main list; Ignore popup windows; Do not explore parent directories; Explore all sites within the main domain; JavaScript processing while crawling; Page include / exclude filters; Search files on this site only; Hide duplicates found in different locations; Auto-download all matches; Grabber item actions; Grabber statistics window; Thumbnail view for grabbed pictures; Grabber concurrency settings; Link text used as description; Grabber retry limit; Back navigation in the wizard; Scheduled grabber projects; Mirror update / timestamping; Site Explorer / FTP browser; Integrated offline reader; Social-media profile saver; Recursive retrieval with depth limit; Mirror preset (recursion + timestamping + infinite depth); Convert links for offline viewing and fetch page requisites; Crawl scope controls: no-parent, directory include/exclude, host spanning with domain lists; Accept / reject lists by suffix, wildcard and full-URL regex; Spider mode: check that links exist without saving; Polite crawl pacing: fixed wait and random wait; Crawl limits and robots.txt; Page requisites; Pre-fetch and delete; Single-file HTML page; Annotate before saving; MHTML web archive; WARC capture; Full-page screenshot; Multi-format snapshot bundle; Ugoira conversion; Version compare of saved files; Incremental profile sync; Content catalogue with size variants. (Board ruling D-088 (2026-11-18): adds Overwrite existing files; File-type filters; Size and path filters; Grabber main window; In-app resource search across sites with recommendations.)
- **Priority:** P2 · **Rows:** 56 · **Release:** R3 (55); not scheduled until legal review (1: S-0012)
- **Source row IDs:** B-0431, B-0432, B-0433, B-0434, B-0435, B-0436, B-0437, B-0438, B-0439, B-0440, B-0442, B-0444, B-0445, B-0446, B-0447, B-0448, B-0450, B-0451, B-0453, B-0455, B-0456, B-0457, B-0458, B-0459, B-0461, B-0462, B-0463, B-0466, B-0468, B-0469, B-0486, R-0001, R-0002, R-0003, R-0004, R-0005, R-0006, R-0007, B-0464, B-0465, B-0467, B-0471, B-0473, B-0476, B-0477, B-0479, B-0481, B-0484, B-0485, B-0487, X-0023, B-0441, B-0449, B-0452, B-0454, S-0012 (Board ruling D-088 (2026-11-18): added B-0441, B-0449, B-0452, B-0454, S-0012)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): On the reference site set (build plan §5.5: 50 sites) the grabber returns the links that match the filter and respects depth and domain limits in 100% of cases.
  - Provisional, category level (correction round 1): A grab never downloads more than the user-confirmed estimate without asking again.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; File integrity verification.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0469, B-0464, B-0476, B-0477, B-0479, X-0023) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows B-0441, B-0449, B-0452, B-0454, S-0012 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-088 (2026-11-18)) S-0012: legal review required before scheduling (class (c), 07_FEASIBILITY/Circumvention_Exclusions.md); the unlocking parts of the same services are EXCLUDED (D-082 (2)).
- **Test reference:** TC-00261 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-367 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 7 P2 capabilities of B4 Site and content capture listed here, each as described in its baseline row: Manga chapter download; Auto-save pages; Image gallery download; Gallery filters and ranges; Comic archive output (CBZ / ZIP); Web serial to e-book with incremental update; News / recipe-based e-book builder.
- **Priority:** P2 · **Rows:** 7 · **Release:** R4 (7) · **Split from:** FR-164 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0488, B-0472, B-0482, B-0483, B-0489, B-0490, B-0491
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): On the reference site set (build plan §5.5: 50 sites) the grabber returns the links that match the filter and respects depth and domain limits in 100% of cases.
  - Provisional, category level (correction round 1): A grab never downloads more than the user-confirmed estimate without asking again.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0491) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-165 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 5 P4 capabilities of B4 Site and content capture listed here, each as described in its baseline row: Look up files in browser cache; Self-extracting ZIP page; Proof of existence and cloud upload of saved pages; Git / code repository capture; Proxy-based capture of other devices.
- **Priority:** P4 · **Rows:** 5 · **Release:** Unscheduled (5)
- **Source row IDs:** B-0460, B-0474, B-0475, B-0493, B-0494
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): On the reference site set (build plan §5.5: 50 sites) the grabber returns the links that match the filter and respects depth and domain limits in 100% of cases.
  - Provisional, category level (correction round 1): A grab never downloads more than the user-confirmed estimate without asking again.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0493, B-0494) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B5 Post-download processing

#### FR-166 — Checksums

- **Statement:** The download module shall provide these capabilities of "Checksums" in B5 Post-download processing: MD5; SHA-1; SHA-256; On-demand hash calculation in details. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** B-0496, B-0497, B-0498, B-0502 (Correction round 3 (2026-11-18) removed: B-0501 — duplicate, merged into A-0095)
- **Acceptance criteria:**
  - [B-0496, B-0497, B-0498] MD5, SHA-1 and SHA-256 computed by the app equal a reference tool on 100% of the hash corpus, including files larger than 4 GiB.
  - [B-0502] On-demand hash calculation from the details screen shows progress, can be cancelled, and produces the same value as at completion.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (Board ruling D-093 (2026-11-19), BD-06 F-13: "Authentication compatibility" removed — no authentication behaviour in these rows.) (see Non_Functional_Requirements.md, NFR-SAF).
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [B-0501] After download, a file is checked against the exp.
- **Test reference:** TC-00265, TC-00268, TC-00846, TC-00267 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00845 (retired or moved); added TC-00266, TC-00267. (Board ruling D-093 (2026-11-19)): dropped TC-00266 (safe-extraction suite, mis-mapped; RETIRED, BD-06 F-13).

#### FR-167 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in B5 Post-download processing: "Beautiful" file-name cleanup; Cataloguing by file type; Already-downloaded warning; Install APK after download. (Board ruling D-088 (2026-11-18): removes Open with preferred app [B-0579, moved to FR-172 (P0 → P1; tier T0 → T1)].)
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** B-0541, B-0551, B-0556, B-0587 (Board ruling D-088 (2026-11-18): removed B-0579 — moved to FR-172 (P0 → P1; tier T0 → T1))
- **Acceptance criteria:**
  - [B-0541] The 'beautiful file name' option removes URL encoding, tracking parameters and duplicate extensions on the fixture names and never changes the real extension.
  - [B-0551] With cataloguing by type on, finished files land in the folder of their type (fixture of one file per category).
  - [B-0556] Adding a link whose file already exists in the target folder or in the finished list shows the 'already downloaded' warning with open / download again choices.
  - (Board ruling D-088 (2026-11-18)) Criterion moved with B-0579 (moved to FR-172 (P0 → P1; tier T0 → T1)): "Tapping a finished item opens it with the preferred app for its type, through a content URI grant (NFR-STO-06)."
  - [B-0587] For a finished APK, 'install' opens the system installer only after the user confirms; without the install-unknown-apps permission the app explains how to grant it; nothing installs silently.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (B-0556) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00271, TC-00272, TC-00847, TC-00848, TC-00849, TC-01098, TC-00418, TC-00419, TC-00982 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00418, TC-00419, TC-00982. Board ruling D-088 (2026-11-18): moved out TC-00850 (case follows its row).

#### FR-168 — Archive extraction

- **Statement:** The download module shall provide these capabilities of "Archive extraction" in B5 Post-download processing: Auto-extract after download; Supported archive formats; Multi-part archives; Archive password; Delete archives after extraction; Extraction queue and progress.
- **Priority:** P1 · **Rows:** 6 · **Release:** R3 (6)
- **Source row IDs:** B-0508, B-0509, B-0511, B-0512, B-0514, B-0519
- **Acceptance criteria:**
  - Auto-extract after download handles the supported formats and multi-part archives with the stored password; every extraction passes the safe-extraction suite (path traversal, absolute paths, symlink escape, zip bomb, file-count bomb, RTL-override names): 0 escapes, 0 overwrites outside the target (NFR-SAF-06).
  - 'Delete archives after extraction' deletes only after a successful extraction; the extraction queue shows progress and can be cancelled without leaving partial files.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe archive extraction; Secure credential storage (archive passwords). (Board ruling D-093 (2026-11-19), BD-06 F-13: tag line corrected.) (see Non_Functional_Requirements.md, NFR-SAF).
  - (Board ruling D-093 (2026-11-19)) (BD-06 F-11) Extraction stops at the default limits of System_Architecture §9.3 (expanded size, entry count, compression ratio, nesting depth, directory depth, free-space margin), deletes the partial output and explains which limit was reached; the user can raise a limit for one archive after a warning. Fixtures AX-01…AX-14 (Testing_QA_Plan §6.5.1).
- **Test reference:** TC-00273 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-169 — Conversion

- **Statement:** The download module shall provide these capabilities of "Conversion" in B5 Post-download processing: Remux container; Transcode / convert format; Merge files as ... files if audio/video conversion fails. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (2); held pending DT-002 (D-079) (1)
- **Source row IDs:** B-0526, B-0527, ODM-0127 (Correction round 3 (2026-11-18) removed: ODM-1196 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Remux changes the container without re-encoding (stream hashes equal); transcode produces the chosen format playable by a reference player; conversion warnings appear before conversion starts.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1196 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0127 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00851 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-170 — Renaming

- **Statement:** The download module shall provide these capabilities of "Renaming" in B5 Post-download processing: Illegal-character fix and fallback name; Restrict and trim file names; Output name templates; Sub-directory by playlist, site or tag.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** B-0543, B-0544, B-0545, B-0549
- **Acceptance criteria:**
  - Illegal-character fixes, trimming, output name templates and sub-directories by playlist, site or tag produce the expected names and paths on the fixture set; names stay within the filesystem limits (NFR-STO-03).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Safe archive extraction. (see Non_Functional_Requirements.md, NFR-SAF).
  - (Board ruling D-093 (2026-11-19)) (BD-06 F-12) A template or sub-directory rule whose fields expand to "..", an absolute path or a separator never places a file outside the target folder; the shared sanitiser (System_Architecture §9.5) applies (TC-00852 step 3).
- **Test reference:** TC-00852 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-171 — Duplicates

- **Statement:** The download module shall provide these capabilities of "Duplicates" in B5 Post-download processing: Replace duplicate downloads; History clean-up: remove duplicates and deleted.
- **Priority:** P1 · **Rows:** 2 · **Release:** R2 (2)
- **Source row IDs:** B-0557, B-0561
- **Acceptance criteria:**
  - 'Replace duplicate downloads' replaces the older item after confirmation; history clean-up removes duplicates and entries whose files are missing.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00853 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-368 — Duplicates — R3 part

- **Statement:** The download module shall provide these capabilities of "Duplicates" in B5 Post-download processing: Prevent duplicates by URL, config or archive.
- **Priority:** P1 · **Rows:** 1 · **Release:** R3 (1) · **Split from:** FR-171 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0558
- **Acceptance criteria:**
  - Duplicate prevention by URL, configuration or archive refuses a second identical download and names the existing one.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01080 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-172 — Player and viewer

- **Statement:** The download module shall provide these capabilities of "Player and viewer" in B5 Post-download processing: Built-in media player; Play while downloading; Preview before download; Picture-in-picture and background play; Player gestures; Playback speed, loop, zoom, aspect, rotation, lock; External subtitles in the player; Equalizer and "Go live"; Match display refresh rate to video; Local playlist manager; Offer the offline copy; Built-in viewers; Stream a remote file; Floating video controls; Hand-off to an external player or local HTTP. (Board ruling D-088 (2026-11-18): adds Open with preferred app.)
- **Priority:** P1 · **Rows:** 16 · **Release:** R2 (16)
- **Source row IDs:** B-0568, B-0569, B-0570, B-0571, B-0572, B-0573, B-0574, B-0575, B-0576, B-0577, B-0578, B-0580, B-0581, B-0582, B-0583, B-0579 (Board ruling D-088 (2026-11-18): added B-0579)
- **Acceptance criteria:**
  - The built-in player plays the media fixture set; play-while-downloading starts within the sequential window; PiP, background play, gestures, speed, loop, zoom, external subtitles, equaliser and refresh-rate matching act as labelled; 'offer the offline copy' opens the local file instead of streaming when one exists.
  - Built-in viewers open their file types; streaming a remote file plays without saving it.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0577, B-0580) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [B-0579] (Board ruling D-088 (2026-11-18)) Tapping a finished item opens it with the preferred app for its type, through a content URI grant (NFR-STO-06); a per-type default app chosen by the user is used without the chooser (TC-00850 moved here).
- **Test reference:** TC-00854, TC-00850 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-00850.

#### FR-173 — Move after finish

- **Statement:** The download module shall provide these capabilities of "Move after finish" in B5 Post-download processing: Target location; Move files only if source and target paths are on different storage partitions; Disable cataloging in target location.
- **Priority:** P1 · **Rows:** 3 · **Release:** held pending DT-002 (D-079) (3)
- **Source row IDs:** ODM-1006, ODM-1009, ODM-1010
- **Acceptance criteria:**
  - 'Move after finish' moves the file to the target location (verified by SHA-256 after the move); 'only if source and target differ' skips identical paths; cataloguing is disabled in the target when set.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-1006, ODM-1009, ODM-1010 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00855 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-174 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B5 Post-download processing: Checksum checker tool for several items; File time from server; Fix mislabelled files; Category rules by extension, URL pattern and site; Auto-categorise with reset; APK family types recognised; Split-APK / OBB installer; Converted tab; 'Ready to play' notification; Destination-exists policy for conversion; 'Convert failed' dialog with the list of failed files; Hash algorithms: MD5 / SHA-1 / SHA-256 / SHA-512; Use a separate service to delete m3u8/mp-dash temp files. This will improve the time required to complete m3u8/mp-dash downloads but in case of any error the temp files will remain in the storage so you need to delete them manually by using ... option; Overlay Player Actions; Delete old files; Delete old links; ffmpeg-kit post-processing; Enable Photo Strip; Media Library with categories. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds File name from a page element.)
- **Priority:** P1 · **Rows:** 20 · **Release:** R2 (15); held pending DT-002 (D-079) (5)
- **Source row IDs:** B-0503, B-0539, B-0540, B-0553, B-0554, B-0588, B-0589, FDM-0078, FDM-0147, FDM-0152, FDM-0153, FDM-0155, ODM-0129, ODM-0207, ODM-0901, ODM-0902, ODM-1194, TDM-0046, TDM-0179, S-0074 (Correction round 3 (2026-11-18) removed: ODM-1335 — APK evidence annex (RT-OBJ-002)) (Board ruling D-088 (2026-11-18): added S-0074)
- **Acceptance criteria:**
  - The checksum checker verifies several items at once with MD5/SHA-1/SHA-256/SHA-512 equal to a reference tool; 'fix mislabelled files' corrects extensions from magic bytes (content-detection corpus); category rules by extension and URL pattern assign the expected category.
  - APK family files are recognised; split-APK/OBB installation goes through the system installer with user confirmation; the 'ready to play' notification opens the partial media; conversion conflicts and failures show their dialogs; the m3u8 temp clean-up service removes only the app's temp files.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0589, ODM-1194) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0129, ODM-0207, ODM-0901, ODM-0902, ODM-1194 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [S-0074] (Board ruling D-088 (2026-11-18)) The file name can be taken from page text chosen by a CSS selector and refined by a regular expression; an empty or invalid result falls back to the normal name and is reported.
- **Test reference:** TC-00856, TC-01133 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01133.

#### FR-175 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 27 P2 capabilities of B5 Post-download processing listed here, each as described in its baseline row: CRC / SFV; Automatic hash check with retry; Sidecar / Metalink checksum compare; RAR / RAR5 extraction; Password list with auto-try; Custom extraction path and sub-folder pattern; Deep extraction; Do-not-extract file blacklist; Extraction overwrite policy and CPU priority; ZIP preview and extract during download; Skip recovery volumes; Join split files (.001 / HJSplit); Converter device presets; FFmpeg command templates; Tags per download with OS search; Renaming masks that create sub-folders; Regex file-name clean-up maps; DLNA / UPnP send and media server; In-app FFmpeg installer; PGP signature verification; Archive creation; Hardware transcode and edit on export; Metadata refresh of an existing library; Media-server naming presets; Path routing by file role; Duplicate detection by content hash; Cast to Chromecast-class devices. (Board ruling D-088 (2026-11-18): adds Archive extraction with entry-path and size / count checks (negative lesson from Navi).) (Board ruling D-091 (2026-11-18): adds External helper-tool installer that checks SHA-256 against the publisher's digest and test-runs the binary before replacing the old one.)
- **Priority:** P2 · **Rows:** 29 · **Release:** R3 (29)
- **Source row IDs:** B-0499, B-0504, B-0505, B-0510, B-0513, B-0515, B-0516, B-0517, B-0518, B-0520, B-0523, B-0524, B-0528, B-0530, B-0534, B-0546, B-0547, B-0586, X-0013, B-0507, B-0521, B-0529, B-0533, B-0537, B-0548, B-0560, B-0585, S-0008, S-0101 (Board ruling D-088 (2026-11-18): added S-0008) (Board ruling D-091 (2026-11-18): added S-0101)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Computed checksums (MD5, SHA-1, SHA-256 and others listed) equal a reference tool on 100% of test files.
  - Provisional, category level (correction round 1): Archive extraction passes the safe-extraction suite of NFR-SAF-06 (path traversal, absolute paths, symlinks, bombs, file-count and size limits) with 0 escapes.
  - Provisional, category level (correction round 1): APK installation always goes through the system installer confirmation; nothing installs silently.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification.; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0505, B-0520, B-0523, B-0507, B-0585) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0008 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) Added rows S-0101 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-176 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 3 P4 capabilities of B5 Post-download processing listed here, each as described in its baseline row: Sound editor add-on; Add tagged downloads to music playlists; Quick Look preview.
- **Priority:** P4 · **Rows:** 3 · **Release:** Unscheduled (3)
- **Source row IDs:** B-0531, B-0535, B-0584
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Computed checksums (MD5, SHA-1, SHA-256 and others listed) equal a reference tool on 100% of test files.
  - Provisional, category level (correction round 1): Archive extraction passes the safe-extraction suite of NFR-SAF-06 (path traversal, absolute paths, symlinks, bombs, file-count and size limits) with 0 escapes.
  - Provisional, category level (correction round 1): APK installation always goes through the system installer confirmation; nothing installs silently.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0531) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B6 Scheduling and automation

#### FR-177 — Scheduler

- **Statement:** The download module shall provide these capabilities of "Scheduler" in B6 Scheduling and automation: Settings > Scheduler: Close program — after stopping; Scheduler: start at a set time; Use system alarm for exact starts; Start and stop times; One-time or recurring schedule; Daily download window; Start queues or unfinished tasks at launch; Scheduler survives reboot.
- **Priority:** P0 · **Rows:** 8 · **Release:** R1a (8)
- **Source row IDs:** ADM-0303, B-0590, B-0591, B-0593, B-0595, B-0596, B-0614, B-0599
- **Acceptance criteria:**
  - [B-0590, B-0593] Scheduled start and stop times fire within the PS-18 tolerance with the screen off and in Doze; tasks stop at the stop time with a checkpoint.
  - [B-0591] With 'use system alarm' on and the exact-alarm grant, starts are exact; without the grant the app shows that starts are inexact and the measured delay (S7, S8).
  - [B-0595, B-0596] One-time, recurring (weekdays) and daily-window schedules start and stop on the right days and times over a simulated week.
  - [B-0614] With 'start unfinished tasks at launch' on, unfinished tasks start when the app starts; with it off they stay as they were.
  - [ADM-0303] With 'close program after stopping' on, the app's service ends after a scheduled stop and the notification is removed.
  - [B-0599] Schedules survive a reboot and a power cut: after boot the next scheduled start still fires within PS-18, and a window that is active at boot starts its tasks (C-0322 boot rules of Android 15 respected).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00280, TC-00283, TC-00296, TC-00857, TC-00858, TC-00859, TC-00860, TC-00861, TC-01099 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-178 — Conditions

- **Statement:** The download module shall provide these capabilities of "Conditions" in B6 Scheduling and automation: Battery low auto-stop; Download only when charging; Unmetered-only / metered interrupt.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** B-0620, B-0621, B-0623 (Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: B-0625 moved to FR-183 (P1, R2) — T0 → T1: ADM has only a per-download Only-via-Wi-Fi flag, which C-0132 carries)
- **Acceptance criteria:**
  - [B-0620] Downloads pause when the battery falls below the set level and not while charging; they resume above the level.
  - [B-0621] With 'only when charging', unplugging pauses all affected tasks within 5 s and plugging in resumes them.
  - [B-0623] The scheduler's unmetered-only condition holds a scheduled start on a metered network until an unmetered one is available.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00287, TC-00862, TC-00863, TC-00865 (correction round 4: TC-00864 moved to FR-183 with B-0625) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-179 — Actions after completion

- **Statement:** The download module shall provide these capabilities of "Actions after completion" in B6 Scheduling and automation: Automatic actions after completion; Exit app on completion; Per-download on-completion options; Open file or folder automatically.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** B-0640, B-0642, B-0653, B-0654
- **Acceptance criteria:**
  - [B-0640, B-0653] After-completion actions set globally or per download (open, send, delete from list, exit, sound) run once when the task completes and not on failure.
  - [B-0642] 'Exit app on completion' closes the service and the notification after the last task finishes; unfinished tasks are checkpointed first.
  - [B-0654] 'Open file or folder automatically' opens the finished file (or its folder) with the system chooser.
  - [B-0653] Re-check before build: evidence 'unverified' (recalled by Team 2); confirmed on the R0 inventory or closed.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (B-0642, B-0653) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00291, TC-00866, TC-00867, TC-00868, TC-00869 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-180 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in B6 Scheduling and automation: Auto-add of intercepted downloads.
- **Priority:** P0 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** B-0632
- **Acceptance criteria:**
  - [B-0632] With auto-add on, a download intercepted from the browser or another app is added with default settings and named correctly (Content-Disposition, then URL), without the editor.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00295, TC-00870 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-181 — Scheduler

- **Statement:** The download module shall provide these capabilities of "Scheduler" in B6 Scheduling and automation: Weekday selection; Wi-Fi-only scheduler; Disable auto scheduling; Wake device for a scheduled queue; Scheduled actions: start, stop, pause, unpause; Per-queue scheduler; Add newly added links to scheduled files list; Custom retry count; Scheduler speed limit (speedLimit); Disable notifications; Enable vibration; Enable sound; Select ringtone; Recurrence picker (recurrencepicker); Automatic stop when the queue is empty. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 15 · **Release:** R2 (7); held pending DT-002 (D-079) (8)
- **Source row IDs:** B-0594, B-0597, B-0600, B-0603, B-0606, B-0612, ODM-0135, ODM-0950, ODM-0951, ODM-0952, ODM-0953, ODM-0954, ODM-0955, ODM-0956, B-0613 (Correction round 3 (2026-11-18) removed: ODM-0957 — UI copy, not a feature (RT-OBJ-003); ODM-0959 — UI copy, not a feature (RT-OBJ-003)) (added in Correction round 3 (2026-11-18): B-0613)
- **Acceptance criteria:**
  - Weekday selection, per-queue schedules, recurrence picker and scheduled actions (start, stop, pause) fire on the right days and times over a simulated week within PS-18; 'wake device' wakes the device for a scheduled queue (exact alarm where granted).
  - The scheduler's Wi-Fi-only rule, speed limit, retry count, notifications, sound and vibration options apply to scheduled runs only; 'disable auto scheduling' stops all automatic starts.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - [B-0613] With 'stop when the queue is empty' on, the service stops within 5 s after the last task finishes and the notification is removed.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0957, ODM-0959 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0135, ODM-0950, ODM-0951, ODM-0952, ODM-0953, ODM-0954, ODM-0955, ODM-0956 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00871, TC-00721, TC-01112 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00721, TC-01112.

#### FR-182 — Extensions and plugins

- **Statement:** The download module shall provide these capabilities of "Extensions and plugins" in B6 Scheduling and automation: JavaScript extension system; In-app extension store; Extension developer mode; Feature Packs.
- **Priority:** P1 · **Rows:** 4 · **Release:** R4 (4)
- **Source row IDs:** B-0668, B-0669, B-0670, B-0672
- **Acceptance criteria:**
  - Extensions and feature packs install only through the R4 plugin system after the user sees the requested capabilities; a failing extension is disabled without stopping downloads; developer mode is off by default.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00872 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-183 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B6 Scheduling and automation: Large-file threshold alert; Remove finished entries automatically; Tasker-callable exit; Service relaunch when the charger is connected; Remove links after (n) days; Internal broadcast/service actions; State broadcasts; Per-link allowed connection type.
- **Priority:** P1 · **Rows:** 8 · **Release:** R2 (6); held pending DT-002 (D-079) (2)
- **Source row IDs:** B-0631, B-0644, B-0684, FDM-0220, ODM-0051, ODM-1350, ODM-1351, B-0625 (Correction round 4 (Verifier with PR, 2026-11-18): B-0625 added from FR-178, IR4-04)
- **Acceptance criteria:**
  - The large-file alert, automatic removal of finished entries and links after N days, the Tasker-callable exit, service relaunch on charger connect, and internal broadcast and state broadcasts behave as labelled; broadcasts carry no URLs or file names unless the receiver holds the app's permission (NFR-SAF-04).
  - [B-0625] (Correction round 4 (Verifier with PR, 2026-11-18)) A per-link allowed connection type (Wi-Fi, mobile, roaming) is honoured: 0 bytes of that task on a disallowed network (traffic counter).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (ODM-1350, ODM-1351) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0051, ODM-1350 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00873, TC-00864 (TC-00864 moved here with B-0625 in correction round 4) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-369 — Other P1 features of this category — R4 part

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B6 Scheduling and automation: Post-download scripts; Webhooks.
- **Priority:** P1 · **Rows:** 2 · **Release:** R4 (2) · **Split from:** FR-183 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0665, B-0666
- **Acceptance criteria:**
  - Post-download scripts run only after the user enabled scripting and see the exact command; a failing script does not change the download's state.
  - Webhooks: on each subscribed event (added, started, paused, completed, failed, verified) the app sends one HTTP POST with a JSON body (task ID, event, time, name, size, hash when known) to the configured URL; failed deliveries are retried with back-off up to the set count and logged; webhooks are off by default and never send cookies or credentials (closes reviewer finding F-17 on the requirements side; the API specification must match).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01081 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-184 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 23 P2 capabilities of B6 Scheduling and automation listed here, each as described in its baseline row: Switch off Wifi only after all downloads are finished; Periodic synchronisation runs; Scheduler rule types; Scheduled actions: speed, chunks, connections, stop mark; Global scheduler with queue insertion; Start mode per download; Domain rules; Packagizer rule engine; Packagizer actions: folder, name, rename, move; Packagizer actions: priority, extract, start, chunks; Packagizer variables; Link filter addon; Restart failed downloads automatically; Open a file or run a program; Post-actions skipped on manual stop; E-mail notification on completion; Push notification services; Folder Watch with job files; Crawl-job fields; Hot folder for link files; Abort rule on maximum file size; Device-idle requirement; Generic feed watch that queues enclosures. (Board ruling D-088 (2026-11-18): adds Weekly 7 × 24 hour-grid scheduler with a state per hour (off / limited speed / normal) and a separate "scheduled" bandwidth limit.)
- **Priority:** P2 · **Rows:** 24 · **Release:** R3 (23); held pending DT-002 (D-079) (1)
- **Source row IDs:** ODM-0054, B-0601, B-0605, B-0607, B-0610, B-0611, B-0633, B-0634, B-0635, B-0636, B-0637, B-0638, B-0639, B-0651, B-0652, B-0655, B-0656, B-0678, B-0679, B-0680, R-0025, B-0629, B-0677, S-0038 (Board ruling D-088 (2026-11-18): added S-0038)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Scheduled starts and stops fire within the PS-18 tolerance, including after reboot and after the app was swiped away (spike S8 behaviour table).
  - Provisional, category level (correction round 1): Conditions (network type, charging, battery level, time window) are respected in 100% of scripted cases; a task never runs outside its window.
  - Provisional, category level (correction round 1): Every waiting task shows why it waits (decision trace, N-087).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0610, B-0611, B-0638, B-0639, B-0656, B-0680, B-0677) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0054 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - (Board ruling D-088 (2026-11-18)) Added rows S-0038 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-370 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 8 P2 capabilities of B6 Scheduling and automation listed here, each as described in its baseline row: Event Scripter (JavaScript); Script triggers: download and package events; Script triggers: extraction, crawler, reconnect (the user's own network connection only (D-085): reconnecting the user's own router or mobile data after a drop; a reconnect used to obtain a new IP address to reset a file host's per-IP waiting time or download limit is excluded (D-084 (1), D-082 (2)) and refused), captcha (starts user-facing actions only, no solving), timer, API; Custom-button script triggers; Site add-ons; Built-in extension modules; Info Bar extension; Translator extension. (Board ruling D-088 (2026-11-18): adds Plugin manifest with declared capabilities and URL-scoped host permissions shown before granting; Signed plugin packages; unsigned optional installs refused or flagged; Plugin lifecycle hooks: before create, before finalize, after complete, on error.)
- **Priority:** P2 · **Rows:** 11 · **Release:** R4 (11) · **Split from:** FR-184 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0660, B-0661, B-0662, B-0663, B-0673, B-0674, X-0002, X-0004, S-0023, S-0024, S-0025 (Board ruling D-088 (2026-11-18): added S-0023, S-0024, S-0025)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Scheduled starts and stops fire within the PS-18 tolerance, including after reboot and after the app was swiped away (spike S8 behaviour table).
  - Provisional, category level (correction round 1): Conditions (network type, charging, battery level, time window) are respected in 100% of scripted cases; a task never runs outside its window.
  - Provisional, category level (correction round 1): Every waiting task shows why it waits (decision trace, N-087).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - [B-0662] (Correction round 4 (Verifier with PR, 2026-11-18), IR4-05, D-085) The 'reconnect' trigger acts only on the user's own network connection. A script that asks for a reconnect in order to change the public IP address for a file host (a hoster wait-time or per-IP limit as the trigger or the stated goal) is refused with a plain-language reason, and no script, trigger or setting offers per-hoster reconnect or IP-change rules (D-084 (1)). A plain reconnect after network loss is allowed.
  - Universal criteria U1, U2 and U3 apply.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0023, S-0024, S-0025 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-185 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 11 P4 capabilities of B6 Scheduling and automation listed here, each as described in its baseline row: Scheduled actions: accounts, reconnect (the user's own network connection only (D-085): reconnecting the user's own router or mobile data after a drop; a reconnect used to obtain a new IP address to reset a file host's per-IP waiting time or download limit is excluded (D-084 (1), D-082 (2)) and refused), captcha service (switches only between user-solving modes), restart; Scheduled launch of programs or shutdown; Shutdown / sleep / hibernate; Shutdown per download and per queue with cancellable warning; Force processes to terminate; Growl notifications; Grabber completion actions; Command hooks on download events; Chat extension; Exec hooks in extractor tools. (Board ruling D-088 (2026-11-18): adds pyLoad addon framework; Deluge plugin framework (AutoAdd, Blocklist, Execute, Extractor, Label, Notifications, Scheduler, Stats, Toggle, WebUi); BiglyBT plugin framework; removes Addon / plugin frameworks in server-type managers [B-0675, umbrella header, split into S-0093, S-0094, S-0095 (D-088 (2))].)
- **Priority:** P4 · **Rows:** 13 · **Release:** Unscheduled (13)
- **Source row IDs:** B-0608, B-0615, B-0646, B-0647, B-0650, B-0657, B-0659, B-0664, X-0003, B-0667, S-0093, S-0094, S-0095 (Board ruling D-088 (2026-11-18): added S-0093, S-0094, S-0095; removed B-0675 — umbrella header, split into S-0093, S-0094, S-0095 (D-088 (2)))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Scheduled starts and stops fire within the PS-18 tolerance, including after reboot and after the app was swiped away (spike S8 behaviour table).
  - Provisional, category level (correction round 1): Conditions (network type, charging, battery level, time window) are respected in 100% of scripted cases; a task never runs outside its window.
  - Provisional, category level (correction round 1): Every waiting task shows why it waits (decision trace, N-087).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - [B-0608] (Correction round 4 (Verifier with PR, 2026-11-18), IR4-05, D-085) The scheduled 'reconnect' action acts only on the user's own network connection. A schedule that asks for a reconnect in order to reset a file host's per-IP limit (a hoster limit as the trigger, or an IP change as the goal) is refused with a plain-language reason; no per-hoster reconnect rule exists (D-084 (1)).
  - Universal criteria U2 and U3 apply.
  - Rows with evidence status likely/unverified (B-0657) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0093, S-0094, S-0095 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: B7 Hoster/account and captcha features

#### FR-186 — Saved passwords

- **Statement:** The download module shall provide these capabilities of "Saved passwords" in B7 Hoster/account and captcha features: Update; Delete; Delete all.
- **Priority:** P1 · **Rows:** 3 · **Release:** held pending DT-002 (D-079) (3)
- **Source row IDs:** ODM-0695, ODM-0696, ODM-0697
- **Acceptance criteria:**
  - Saved hoster passwords can be updated, deleted one by one and deleted all; storage follows NFR-SAF-01.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0695, ODM-0696, ODM-0697 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00874 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-187 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in B7 Hoster/account and captcha features: Pause media capture during site checks; Broken-link detection and recovery; Use the password for all subdomains (Note: use this option carefully since it'll pass the credential to all.... (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 3 · **Release:** R3 (2); held pending DT-002 (D-079) (1)
- **Source row IDs:** B-0724, B-0734, ODM-0880 (Correction round 3 (2026-11-18) removed: ODM-1026 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Media capture pauses during site checks; broken-link detection marks dead links and offers recovery; 'use the password for all subdomains' applies a login to subdomains only when set; sign-in completes in the built-in browser.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0734) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1026 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0880 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00875 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-188 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 7 P2 capabilities of B7 Hoster/account and captcha features listed here, each as described in its baseline row: Silent plugin updates; Plugin blacklist; Hoster-unavailable retry waits; Capture rules and guides for file-hosting sites; Premium on/off toggle and account refresh; Plugin update manager addon; Delayed-link polling and redirector extraction. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P2 · **Rows:** 7 · **Release:** R4 (6); not scheduled until legal review (1: B-0710)
- **Source row IDs:** B-0690, B-0691, B-0695, B-0697, B-0702, X-0011, B-0710 (B-0709 EXCLUDED 2026-11-18) (Correction round 3 (2026-11-18) removed: B-0707 — retired ID)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Login and captcha flows for the reference hosts complete inside the built-in browser with the user solving the captcha; no third-party, paid or automated captcha-solving service is ever contacted (circumvention correction 2026-11-18; A-0458, A-0455 EXCLUDED; NFR-LEG-03).
  - Provisional, category level (correction round 1): Account credentials meet NFR-SAF-01.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (X-0011) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-371 — Grouped P2 requirements — R3 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 7 P2 capabilities of B7 Hoster/account and captcha features listed here, each as described in its baseline row: Account temp-disable timeouts; Download password for protected hoster files; Browser / WebView captcha solver; Silent mode for captcha dialogs; Interactive captcha handlers; Bulk online-status check; Colour-coded link checker.
- **Priority:** P2 · **Rows:** 7 · **Release:** R3 (7) · **Split from:** FR-188 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** B-0703, B-0706, B-0718, B-0722, B-0723, B-0731, B-0732
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Login and captcha flows for the reference hosts complete inside the built-in browser with the user solving the captcha; no third-party, paid or automated captcha-solving service is ever contacted (circumvention correction 2026-11-18; A-0458, A-0455 EXCLUDED; NFR-LEG-03).
  - Provisional, category level (correction round 1): Account credentials meet NFR-SAF-01.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (B-0723, B-0732) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-189 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 1 P4 capability of B7 Hoster/account and captcha features listed here, as described in its baseline row: File-hosting site downloads on a NAS service.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** B-0699 (B-0700 EXCLUDED 2026-11-18: its Cloudflare handler solves anti-bot challenges; B-0728 Reconnect wizard and B-0730 Reconnect control from scheduler and API EXCLUDED by Board ruling D-084 (2026-11-18) (1): IP reconnect to reset per-IP hoster limits is access-control circumvention, D-082 (2))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Login and captcha flows for the reference hosts complete inside the built-in browser with the user solving the captcha; no third-party, paid or automated captcha-solving service is ever contacted (circumvention correction 2026-11-18; A-0458, A-0455 EXCLUDED; NFR-LEG-03).
  - Provisional, category level (correction round 1): Account credentials meet NFR-SAF-01.
  - Refusal rule (circumvention correction 2026-11-18, Board ruling D-084 (2026-11-18) (1); D-082 (2)): the product never changes, renews or requests a new IP address (router reconnect, UPnP or LiveHeader scripts, external reconnect programs, a reconnect wizard, or reconnect actions from the scheduler or the API) in order to reset a hoster's per-IP limit, wait time or free-download quota; it honours those limits (A-0442 boundary). A-0451, A-0452, A-0454, B-0728 and B-0730 are EXCLUDED as access-control circumvention (NFR-LEG-03). A plain reconnect after network loss (R-0039 back-off, FR-003 retry) is not affected.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C1 Main interface and download list

#### FR-190 — Quick options

- **Statement:** The download module shall provide these capabilities of "Quick options" in C1 Main interface and download list: Options drawer (quick settings): Notifications; Options drawer (quick settings): Options; Options drawer (quick settings): Interface.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** ADM-0066, ADM-0067, ADM-0069
- **Acceptance criteria:**
  - [ADM-0066, ADM-0067, ADM-0069] Each toggle of the quick-options drawer (Notifications: pop-ups, icons, vibration, sounds; Options: exit after finishing, only via Wi-Fi, cataloguing, scheduler, top window; Interface: Material You, dark theme, single list, bottom bar, top bar at bottom, coloured icons, swap side menus) changes the same behaviour as the matching full setting and shows the same state in both places.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00303, TC-00876 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-191 — Properties

- **Statement:** The download module shall provide these capabilities of "Properties" in C1 Main interface and download list: Properties window: Status; Properties window: Name; Properties window: Category; Properties window: Path; Properties window: Link; Properties window: Percent; Properties window: Size; Properties window: Downloaded; Properties window: Remaining; Properties window: Speed; Properties window: Download time; Properties window: Time left; Properties window: Threads per download; Properties window: Download speed; Properties window: Upload speed; Properties window: Downloading; Properties window: Scheduler; Properties window: After finishing; Properties window: Addition time; Properties window: Starting time; Properties window: Finishing time; Properties window: User-Agent; Properties window: Proxy; Properties window; Hashes in properties with clipboard compare.
- **Priority:** P0 · **Rows:** 25 · **Release:** R1a (25)
- **Source row IDs:** ADM-0127, ADM-0128, ADM-0129, ADM-0130, ADM-0131, ADM-0132, ADM-0133, ADM-0135, ADM-0136, ADM-0139, ADM-0141, ADM-0142, ADM-0151, ADM-0152, ADM-0153, ADM-0155, ADM-0156, ADM-0157, ADM-0161, ADM-0162, ADM-0163, ADM-0167, ADM-0168, C-0090, C-0096
- **Acceptance criteria:**
  - [C-0090, ADM-0127, ADM-0128, ADM-0129, ADM-0130, ADM-0131, ADM-0132, ADM-0133, ADM-0135, ADM-0136, ADM-0139, ADM-0141, ADM-0142, ADM-0151, ADM-0152, ADM-0153, ADM-0155, ADM-0156, ADM-0157, ADM-0161, ADM-0162, ADM-0163, ADM-0167, ADM-0168] The Properties screen shows each listed row (status, name, category, path, link, percent, size, downloaded, remaining, speed, download time, time left, threads, speed limits, flags, scheduler, after-finishing action, addition/start/finish times, User-Agent, proxy) and each value equals the engine's record at the moment of display; tapping a value copies it.
  - [C-0096] The properties hash rows show MD5 and SHA-256 equal to a reference tool, and 'compare with clipboard' reports match or mismatch correctly.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00306, TC-00877, TC-00878 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-192 — Lists and tabs

- **Statement:** The download module shall provide these capabilities of "Lists and tabs" in C1 Main interface and download list: Tabbed download list (Queue / Finished); Swipe between tabs; Download count on tabs / completed counter; Unified list for HTTP and torrent items; Single list (merge Queue and Finished); Empty-list placeholder.
- **Priority:** P0 · **Rows:** 6 · **Release:** R1a (6)
- **Source row IDs:** C-0001, C-0002, C-0005, C-0010, C-0119, C-0120
- **Acceptance criteria:**
  - [C-0001, C-0002, C-0005] The list has Queue and Finished tabs (plus All); swiping changes tab; each tab's count equals its number of items.
  - [C-0010] HTTP and torrent tasks appear in the same list and the torrent filter shows only torrents.
  - [C-0119] 'Single list' merges Queue and Finished into one list and the toggle in the drawer does the same.
  - [C-0120] An empty list shows the placeholder text, read by TalkBack.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00309, TC-00879, TC-00880, TC-00881, TC-00882 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-193 — Row content

- **Statement:** The download module shall provide these capabilities of "Row content" in C1 Main interface and download list: Row info: speed, size, time; Customisable card info; Resume-capability indicator; Average vs exact speed display; Size units style; Speed unit: bits or bytes; Additional statistics in rows; Mark finished item whose file is missing.
- **Priority:** P0 · **Rows:** 8 · **Release:** R1a (8)
- **Source row IDs:** C-0013, C-0015, C-0018, C-0019, C-0020, C-0021, C-0121, C-0122
- **Acceptance criteria:**
  - [C-0013, C-0121, C-0015] Each row shows speed, size and time, plus the additional statistics the user selected; the selection changes the rows at once.
  - [C-0018] The resume indicator shows 'Yes' or 'No' from the probe; stopping a task that cannot resume asks for confirmation first.
  - [C-0019] Average and instant speed modes show the average over the transfer and the current rate (checked against the engine counters).
  - [C-0020, C-0021] Size unit style and bits/bytes choice change every displayed size and speed consistently (fixture values).
  - [C-0122] A finished item whose file was deleted outside the app is marked 'file missing' at the next list refresh.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00312, TC-00883, TC-00884, TC-00885, TC-00886, TC-00887 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-194 — Filtering

- **Statement:** The download module shall provide these capabilities of "Filtering" in C1 Main interface and download list: Right drawer for filter and sort; Filter by file type / category; Filter by status; Filter by date added.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** C-0032, C-0033, C-0034, C-0036
- **Acceptance criteria:**
  - [C-0032, C-0033, C-0034, C-0036] The right-hand drawer filters by category, status and date added; each filter returns exactly the matching items on a 10,000-item fixture list.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-01087, TC-00315 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-195 — Multi-select

- **Statement:** The download module shall provide these capabilities of "Multi-select" in C1 Main interface and download list: Multi-select mode; Select all; Invert selection / select inside.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0049, C-0050, C-0052
- **Acceptance criteria:**
  - [C-0049, C-0050, C-0052] Long-press enters multi-select; select all, invert and interval (range between two selected items) select exactly the expected rows.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00318, TC-00888 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-196 — Bulk actions

- **Statement:** The download module shall provide these capabilities of "Bulk actions" in C1 Main interface and download list: Delete all / Remove all; Multi-link editor: Start all / Change all; Clear finished / purge results.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0054, C-0058, C-0060
- **Acceptance criteria:**
  - [C-0054, C-0060] Clear all, clear failed and clear successful remove exactly those items after the confirmation; files are kept unless the user ticks 'with file'.
  - [C-0058] In the multi-link editor, 'Start all', 'Change all' and 'Add all' apply to every selected row.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00321, TC-00889, TC-00890 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-197 — Gestures

- **Statement:** The download module shall provide these capabilities of "Gestures" in C1 Main interface and download list: Long-press opens context menu; Open-or-download-again prompt; Stop-or-force prompt for queued items. (Board ruling D-088 (2026-11-18): removes Tap to start/stop, tap finished to open [C-0062, moved to FR-215 (P0 → P1; tier T0 → T1)].)
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0063, C-0123, C-0124 (Board ruling D-088 (2026-11-18): removed C-0062 — moved to FR-215 (P0 → P1; tier T0 → T1))
- **Acceptance criteria:**
  - [C-0123] Tap starts or stops a task; tap on a finished item opens the file, and when the file exists the 'open or download again?' prompt appears where configured. (Board ruling D-088 (2026-11-18): C-0062 left this FR — moved to FR-215 (P0 → P1; tier T0 → T1))
  - [C-0063] Long-press opens the item's context menu; TalkBack exposes the same actions as custom actions.
  - [C-0124] Tapping a queued item offers 'stop or force download'; force starts it above the limit (see FR-073 A-0518).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00324, TC-00891, TC-00892, TC-00893 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-198 — Drawers and toolbars

- **Statement:** The download module shall provide these capabilities of "Drawers and toolbars" in C1 Main interface and download list: Left drawer with quick options; Live speed graph in drawer; Summary progress of running downloads; Bottom toolbar (can be switched off); Floating add button (FAB) with off switch; "Buttons in menu" overflow; Top bar at bottom; Swap side menus; Swap Exit and Browser buttons; Main menu actions; Tools section in drawer.
- **Priority:** P0 · **Rows:** 11 · **Release:** R1a (11)
- **Source row IDs:** C-0067, C-0068, C-0069, C-0070, C-0071, C-0073, C-0126, C-0127, C-0128, C-0129, C-0130
- **Acceptance criteria:**
  - [C-0067, C-0130] The left drawer holds the quick options and the Tools section (site manager, batch loading, export and import of downloads) and each entry opens its function.
  - [C-0068, C-0069] The live speed graph and the summary progress match the engine totals sampled at the same moment.
  - [C-0070, C-0071, C-0073] The bottom toolbar and the floating add button can be switched off; buttons the user hides appear in the 'buttons in menu' overflow.
  - [C-0126, C-0127, C-0128] Each layout toggle (top bar at bottom, swap side menus, swap Exit and Browser buttons) changes the layout as labelled, mirrored correctly in RTL.
  - [C-0129] Every main-menu action (Add, Start all, Stop all, Clear all, Clear failed, Clear successful, To seed all, Search, Help, List, Filter, Settings, Browser, Exit) performs its function.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00327, TC-00894, TC-00895, TC-00896, TC-00897, TC-00898 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-199 — Context menu

- **Statement:** The download module shall provide these capabilities of "Context menu" in C1 Main interface and download list: Item context menu; Open / Open with / Open folder; Share file and share link; Copy link; Redownload / restart; Delete with downloaded file; Edit download; Move up / down / to top / to bottom.
- **Priority:** P0 · **Rows:** 8 · **Release:** R1a (8)
- **Source row IDs:** C-0081, C-0082, C-0083, C-0084, C-0085, C-0086, C-0088, C-0125
- **Acceptance criteria:**
  - [C-0081, C-0125] Every context-menu action (start, stop, restart, delete, properties, edit, send, open, up/down/top/bottom, force recheck, force announce, to seed) performs its function on the item; moves change the real queue order.
  - [C-0082, C-0083, C-0084] Open, open with, open folder, share file, share link and copy link work through URI grants and the clipboard.
  - [C-0085] Restart asks 'restart download?' and then fetches from zero.
  - [C-0086] Delete offers list only / with file; 'with file' removes the file, 'list only' keeps it.
  - [C-0088] Editing name, URL or folder of an existing task applies the change (a folder change moves the partial or finished file and the task continues), under FR-006 A-0142 rules for a new URL.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00330, TC-00899, TC-00900, TC-00901, TC-00902, TC-00903 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-200 — Editor

- **Statement:** The download module shall provide these capabilities of "Editor" in C1 Main interface and download list: Editor: link and file name with Start / Add; Editor sections: Scheduler, Checksum, Downloading; Per-download threads and speed; Per-download folder; Free-space display in editor; Insert links from clipboard button; Header, referer, cookie and User-Agent fields; Auto-connect when add dialog opens; Per-download category; Per-download flags and after-finishing action; Remember these settings / Remember this folder; Refresh button in Editor; Link badges and name auto-complete.
- **Priority:** P0 · **Rows:** 13 · **Release:** R1a (13)
- **Source row IDs:** C-0097, C-0098, C-0099, C-0100, C-0102, C-0103, C-0105, C-0110, C-0131, C-0132, C-0133, C-0134, C-0135
- **Acceptance criteria:**
  - [C-0097] The editor holds link and editable name; Start begins the task now, Add puts it in the queue.
  - [C-0098, C-0099, C-0100, C-0131, C-0132] Each advanced editor row (scheduler, checksum, downloading flags, threads, speed, folder, category, after-finishing action) applies to that task only when its checkbox is enabled.
  - [C-0102] The free space of the target folder is shown and a download larger than the free space (with temporary overhead, NFR-STO-01) is refused before start.
  - [C-0103] 'Paste' inserts the links on the clipboard.
  - [C-0105] Header, referer, cookie and User-Agent fields are sent as entered (test server log).
  - [C-0110] With 'auto-request information after opening the editor', the probe runs when the editor opens and fills size and name.
  - [C-0133] 'Remember these settings' and 'remember this folder' keep the values for the next add.
  - [C-0134] 'Refresh' re-requests link information; for a browser-added item it refreshes through the remembered source page.
  - [C-0135] Host, TORRENT and STREAM badges appear on the matching links; the name field auto-completes and shows the size.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00333, TC-00904, TC-00905, TC-00906, TC-00907, TC-00908, TC-00909, TC-00910, TC-00911, TC-00912 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-201 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C1 Main interface and download list: Main list: List; Main list: Settings; Download context menu / action bar: Options; Download status set; Waiting-for-network and waiting-for-retry states; Sort keys: order, size, name, time, category; Apply sorting to queue order; Search in download list; Tree / folder view of multi-file tasks.
- **Priority:** P0 · **Rows:** 9 · **Release:** R1a (9)
- **Source row IDs:** ADM-0014, ADM-0016, ADM-0042, C-0023, C-0024, C-0026, C-0028, C-0041, C-0047 (Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: C-0112 moved to FR-215 (P1, R2) — T0 → T1: no ADM 14.0.38 evidence; FDM Android and Turbo DM APKs have it)
- **Acceptance criteria:**
  - [ADM-0014, ADM-0016, ADM-0042] The List, Settings and Options entries of the bar and overflow open their screens.
  - [C-0023, C-0024] Every task state of the state machine (FR X-1), including 'waiting for network' and 'waiting for retry', is shown in the row and in the notification with its reason text.
  - [C-0026, C-0028] Sorting by order, size, name, time and category in both directions gives the expected order; 'apply sorting' makes the sorted order the real queue order.
  - [C-0041] Search returns the items whose name or URL contains the query (Arabic search per NFR-RTL-05).
  - [C-0047] Multi-file tasks show a folder tree when 'show folders' is on.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00336, TC-00913, TC-00914, TC-00915, TC-00916, TC-00917 (correction round 4: TC-00918 moved to FR-215 with C-0112) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-202 — Lists and tabs

- **Statement:** The download module shall provide these capabilities of "Lists and tabs" in C1 Main interface and download list: Rearrangeable home tabs; "Started" tab; Status tabs for the queue screen; Queues shown on home next to categories; List / grid layout switch; Media thumbnails in the list.
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** C-0003, C-0004, C-0006, C-0009, C-0011, C-0012
- **Acceptance criteria:**
  - Home tabs can be rearranged and shown/hidden; the 'Started' tab and status tabs list exactly the tasks in those states; queues appear on home next to categories; list/grid switch and media thumbnails render on a 10,000-item list within PS-09.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00337 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-203 — Grouping

- **Statement:** The download module shall provide these capabilities of "Grouping" in C1 Main interface and download list: Group list by file type; Group list by time; Packages (grouped links).
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0044, C-0045, C-0046
- **Acceptance criteria:**
  - Grouping by file type, by time and by package groups every item exactly once; collapsing a group hides its items; group counts equal item counts.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0044) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00919 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-204 — Bulk actions

- **Statement:** The download module shall provide these capabilities of "Bulk actions" in C1 Main interface and download list: Batch delete with "delete files" option; Batch share; Move selection to queue or category.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0055, C-0056, C-0061
- **Acceptance criteria:**
  - Batch delete (with the 'delete files' option), batch share and 'move selection to queue or category' act on exactly the selected items.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00339 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-205 — Drawers and toolbars

- **Statement:** The download module shall provide these capabilities of "Drawers and toolbars" in C1 Main interface and download list: Movable floating button; Icon labels toggle; Configurable quick action button; Preferred home screen.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0072, C-0076, C-0077, C-0078
- **Acceptance criteria:**
  - The floating button can be moved, the icon labels toggled, the quick action button configured and the preferred home screen chosen; each choice survives restart.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00340 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-206 — Properties

- **Statement:** The download module shall provide these capabilities of "Properties" in C1 Main interface and download list: Details sheet; Task detail tabs; Servers and peers tabs; Description / comment field; Source page link.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** C-0091, C-0092, C-0093, C-0094, C-0095
- **Acceptance criteria:**
  - The details sheet and its tabs (servers and peers, description, source page link) show values equal to the engine's record; the source page link opens the page in the built-in browser.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00341 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-207 — Editor

- **Statement:** The download module shall provide these capabilities of "Editor" in C1 Main interface and download list: Login and password fields; Name / extension split, preview and page URL; URL history in add dialog; Disable Add button until file info loads; Fetch file name button.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** C-0104, C-0106, C-0107, C-0109, C-0111
- **Acceptance criteria:**
  - Login and password fields in the editor are stored per NFR-SAF-01; name/extension split with preview, URL history, 'disable Add until info is loaded' and 'fetch file name' behave as labelled.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00342 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-208 — General

- **Statement:** The download module shall provide these capabilities of "General" in C1 Main interface and download list: Disable refresh; Hide help; Customize progress bar; Show download active time in ETA (Estimated Time); Show floating button at bottom to open browser quickly; Swap browser floating button and action floating button; Open browser on back button long press action in home screen; Download progress bar height (dp); Select download row instead of expanding/collapsing file name when icon is clicked in download progress bar; Show full file name in download progress bar; Show download progress bar at the bottom.
- **Priority:** P1 · **Rows:** 11 · **Release:** held pending DT-002 (D-079) (11)
- **Source row IDs:** ODM-0034, ODM-0035, ODM-0038, ODM-0039, ODM-0041, ODM-0042, ODM-0043, ODM-0044, ODM-0045, ODM-0046, ODM-0047
- **Acceptance criteria:**
  - Each listed list option (disable refresh, hide help, progress-bar style, height and position, active time in ETA, floating buttons, back long-press browser, row selection mode, full file name in progress) changes the list as labelled and survives restart.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0034, ODM-0035, ODM-0038, ODM-0039, ODM-0041, ODM-0042, ODM-0043, ODM-0044, ODM-0045, ODM-0046, ODM-0047 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00343 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-209 — Tabs

- **Statement:** The download module shall provide these capabilities of "Tabs" in C1 Main interface and download list: Select visible tabs; ALL; Customize home tabs. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 3 · **Release:** held pending DT-002 (D-079) (3)
- **Source row IDs:** ODM-0136, ODM-0777, ODM-0784 (Correction round 3 (2026-11-18) removed: ODM-0778 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Visible tabs can be selected; the ALL and DOWNLOADING tabs list exactly those tasks; home tabs can be customised.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0778 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0136, ODM-0777, ODM-0784 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00920 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-210 — Main menu

- **Statement:** The download module shall provide these capabilities of "Main menu" in C1 Main interface and download list: Search; Sort; Sort: Date desc; Sort: Date asc; Sort: Name desc; Sort: Name asc; Sort: Size desc; Action; Other stuffs.
- **Priority:** P1 · **Rows:** 9 · **Release:** held pending DT-002 (D-079) (9)
- **Source row IDs:** ODM-0446, ODM-0447, ODM-0448, ODM-0449, ODM-0450, ODM-0451, ODM-0452, ODM-0457, ODM-0465
- **Acceptance criteria:**
  - Main-menu search and sort (date, name, size, both directions) return the expected order on a 10,000-item list; the action menu acts on the current selection.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0446, ODM-0447, ODM-0448, ODM-0449, ODM-0450, ODM-0451, ODM-0452, ODM-0457, ODM-0465 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00345 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-211 — Selection

- **Statement:** The download module shall provide these capabilities of "Selection" in C1 Main interface and download list: Select all. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes Select all [ODM-0460, alias of C-0050 (D-088 (2))]; Select all [ODM-0502, alias of C-0050 (D-088 (2))].)
- **Priority:** — · **Rows:** 0 · **Release:** none — FR emptied by Board ruling D-088 (2026-11-18); kept as a numbered record (was: P1 · **Rows:** 2 · **Release:** held pending DT-002 (D-079) (2))
- **Source row IDs:** none (Correction round 3 (2026-11-18) removed: ODM-0819 — UI copy, not a feature (RT-OBJ-003)) (Board ruling D-088 (2026-11-18): removed ODM-0460 — alias of C-0050 (D-088 (2)); ODM-0502 — alias of C-0050 (D-088 (2)))
- **Acceptance criteria:**
  - Select all and the 'total selected: x / y' counter are correct on lists with filters applied.
  - Universal criteria U1, U2 and U3 apply.
  - [UI copy, RT-OBJ-003] The attached messages ODM-0819 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00921 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-212 — Drawer filters

- **Statement:** The download module shall provide these capabilities of "Drawer filters" in C1 Main interface and download list: All files; Photos; Finished downloads; Errored downloads; Scheduled downloads.
- **Priority:** P1 · **Rows:** 5 · **Release:** held pending DT-002 (D-079) (5)
- **Source row IDs:** ODM-0785, ODM-0791, ODM-0802, ODM-0803, ODM-0804
- **Acceptance criteria:**
  - Drawer filters (all files, photos, finished, errored, scheduled) list exactly the matching items.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0785, ODM-0791, ODM-0802, ODM-0803, ODM-0804 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00347 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-213 — List

- **Statement:** The download module shall provide these capabilities of "List" in C1 Main interface and download list: Storage: %s free; Show quick scroll button while scrolling; Enable expand/collapse; Hide not writable message; T:%s F:%s D:%s Q:%s P:%s E:%s.
- **Priority:** P1 · **Rows:** 5 · **Release:** held pending DT-002 (D-079) (5)
- **Source row IDs:** ODM-0812, ODM-0815, ODM-0816, ODM-0817, ODM-0818
- **Acceptance criteria:**
  - The list footer shows free storage equal to the system value; the quick-scroll button and expand/collapse work; the T/F/D/Q/P/E counters equal the number of tasks in each state.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0812, ODM-0815, ODM-0816, ODM-0817, ODM-0818 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00922 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-214 — States

- **Statement:** The download module shall provide these capabilities of "States" in C1 Main interface and download list: Pausing; Allocating space; Creating file; Fetching file details; Fetching parts list; Merging files (%.1f%%); Merging video file; Converting file (%.1f%%); Decrypting files (%.1f%%); Decompressing file (%.1f%%); Deleting temp files (%.1f%%); Moving file (%.1f%%); Downloading metadata; Connecting to peers; Seeding; No peers connected.
- **Priority:** P1 · **Rows:** 16 · **Release:** held pending DT-002 (D-079) (16)
- **Source row IDs:** ODM-0825, ODM-0830, ODM-0831, ODM-0833, ODM-0834, ODM-0835, ODM-0836, ODM-0837, ODM-0838, ODM-0839, ODM-0840, ODM-0841, ODM-0844, ODM-0845, ODM-0846, ODM-0847
- **Acceptance criteria:**
  - Each listed long-operation state (pausing, allocating space, creating file, fetching details or parts list, merging, converting, decrypting, decompressing, deleting temp files, moving, downloading metadata, connecting to peers) appears while that operation runs, with its percentage where given, and has a reason text (FR X-1).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0825, ODM-0830, ODM-0831, ODM-0833, ODM-0834, ODM-0835, ODM-0836, ODM-0837, ODM-0838, ODM-0839, ODM-0840, ODM-0841, ODM-0844, ODM-0845, ODM-0846, ODM-0847 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00349 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-215 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C1 Main interface and download list: Progress display options; Relative or absolute dates; Per-part connection state; Sort by progress, speed, remaining time, status; Natural (alphanumeric) name sort; History filters by site, type, status; Total size of selection; Swipe actions on rows; Drag to reorder in the list; Delete options: list only, trash, permanent; Piece map; 'Missing Files' filter; Select menu: All / Downloads only / Uploads only / Completed / Stopped; Tap behaviour on a row; Long-operation states; Android Back key handling; Abort (running file operation); Redownload with additional options; Share link; Share; Share; Share; Share; Share; Share link; Network icons on each download row; Total speed in the drawer header; Navigation drawer; File-type icon set; Display download speed first; Sort by. (Board ruling D-088 (2026-11-18): adds Tap to start/stop, tap finished to open.)
- **Priority:** P1 · **Rows:** 33 · **Release:** R2 (25); held pending DT-002 (D-079) (8)
- **Source row IDs:** C-0014, C-0022, C-0025, C-0027, C-0029, C-0040, C-0051, C-0064, C-0066, C-0087, C-0114, FDM-0004, FDM-0010, FDM-0012, FDM-0018, FDM-0029, FDM-0033, ODM-0524, ODM-0559, ODM-0569, ODM-0580, ODM-0621, ODM-0625, ODM-0638, ODM-0686, TDM-0139, TDM-0150, TDM-0151, TDM-0183, TTL-0049, TTL-0083, C-0112, C-0062 (Correction round 4 (Verifier with PR, 2026-11-18): C-0112 Segmented progress bar added from FR-201, IR4-04) (Board ruling D-088 (2026-11-18): added C-0062)
- **Acceptance criteria:**
  - Progress display options, relative/absolute dates, per-part connection state, natural name sort and sorts by progress, speed and remaining time give the expected display and order on fixtures.
  - Swipe actions, drag to reorder (changes the real queue order), delete options (list only, trash, permanent), piece map, the 'missing files' filter (shown only when such items exist), tap behaviour per item type, long-operation states, selection menus and sort keys including torrent sort keys each behave as labelled in one scripted case.
  - [C-0112] (Correction round 4 (Verifier with PR, 2026-11-18)) The segmented progress bar shows each active part's progress, matching the engine's segment offsets.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (TDM-0183) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0524, ODM-0559, ODM-0569, ODM-0580, ODM-0621, ODM-0625, ODM-0638, ODM-0686 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [C-0062] (Board ruling D-088 (2026-11-18)) Tapping a running or queued row starts or stops it and the row state changes within one second; tapping a finished row opens the file (C-0123, P0).
- **Test reference:** TC-00350, TC-00918, TC-01135 (TC-00918 moved here with C-0112 in correction round 4) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01135.

#### FR-216 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 25 P2 capabilities of C1 Main interface and download list listed here, each as described in its baseline row: Recycled (trash) status view; Category tree with status folders; Main list columns; Column customisation; Click column header to sort; Fast sorting of very large lists; Filter by file extension; Combined custom filters; Saved views and permanent filters; Persistent search bar with find-next; Regex search; Tags / labels on downloads; Batch change folder; Configurable double-click action; Main toolbar button set; Toolbar customisation; Customisable dashboard; Summary pane / side panel; Drag finished files out of the app; Start transfer while dialog is open; Per-connection segment chart; Per-task speed chart; Per-download progress window; Progress window tab chooser; Progress window start view. (Board ruling D-088 (2026-11-18): adds Manual interface recovery without stopping downloads.)
- **Priority:** P2 · **Rows:** 26 · **Release:** R3 (26)
- **Source row IDs:** C-0007, C-0008, C-0016, C-0017, C-0030, C-0031, C-0037, C-0038, C-0039, C-0042, C-0043, C-0048, C-0057, C-0065, C-0074, C-0075, C-0079, C-0080, C-0089, C-0108, C-0113, C-0115, C-0116, C-0117, C-0118, S-0028 (Board ruling D-088 (2026-11-18): added S-0028)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Every listed action is reachable from the main list or the task context menu; a 10,000-row history list scrolls per PS-09.
  - Provisional, category level (correction round 1): Filters, sorting and search return the correct subset in 100% of fixture cases, including Arabic names (NFR-RTL-05).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0028 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C2 Notifications, widgets, tiles, overlays and dialogs

#### FR-217 — Service notification

- **Statement:** The download module shall provide these capabilities of "Service notification" in C2 Notifications, widgets, tiles, overlays and dialogs: Persistent service notification; Shutdown / exit action in notification; Statistics shown in service notification.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0136, C-0138, C-0193
- **Acceptance criteria:**
  - [C-0136] While any transfer runs, the service or job notification is present with progress and speed (required for UIDT and FGS); the ADM toggle is honoured where Android allows it.
  - [C-0138] 'Exit' from the notification checkpoints and stops every task, then ends the service.
  - [C-0193] The statistics chosen for the service notification (percent, downloaded, size, speed, download time, time left) are the ones displayed, with values matching the engine.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00354, TC-00923, TC-00924, TC-00925 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-218 — Command buttons

- **Statement:** The download module shall provide these capabilities of "Command buttons" in C2 Notifications, widgets, tiles, overlays and dialogs: Notification command buttons: Add, Settings, Browser; Show command names. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 2 · **Release:** R1a (2)
- **Source row IDs:** C-0143, C-0194 (Correction round 3 (2026-11-18) removed: C-0144 — duplicate, merged into A-0512)
- **Acceptance criteria:**
  - [C-0143] Each notification command button chosen (Start all, Stop all, Add, Scheduler, Settings, Browser, Exit) performs its action from the notification shade and the lock screen where allowed.
  - [C-0194] 'Show command names' shows text labels under the buttons; TalkBack reads them in both languages.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00358, TC-00926, TC-00927 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-219 — Notification settings

- **Statement:** The download module shall provide these capabilities of "Notification settings" in C2 Notifications, widgets, tiles, overlays and dialogs: Notification priority; Lock-screen visibility; Clear notifications on exit; Progress notification toggle; Notifications for finished, queued and failed; Pop-up (toast) message after finishing; Silent mode during schedule.
- **Priority:** P0 · **Rows:** 7 · **Release:** R1a (7)
- **Source row IDs:** C-0145, C-0146, C-0147, C-0148, C-0151, C-0195, C-0196
- **Acceptance criteria:**
  - [C-0145] Notification priority set separately for the service and per-download notifications maps to the matching channel importance.
  - [C-0146] Lock-screen visibility (show, hide content, hide) is applied separately to service and per-download notifications (checked on a locked device).
  - [C-0147, C-0148] 'Clear after closing program' removes the app's notifications on exit; the progress-notification toggle hides per-download progress notifications.
  - [C-0151] Finished, queued and failed events each produce a notification when enabled, and none when disabled.
  - [C-0195] The pop-up message after finishing appears once per completed task when enabled.
  - [C-0196] During a schedule with 'prohibit notifications' on, no sound or heads-up is produced; the ongoing notification stays.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (C-0151) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00362, TC-00928, TC-00929, TC-00930, TC-00931, TC-00932, TC-00933 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-220 — Sounds and vibration

- **Statement:** The download module shall provide these capabilities of "Sounds and vibration" in C2 Notifications, widgets, tiles, overlays and dialogs: Completion sound; Custom completion tone; Vibration on completion; Vibration duration; Per-event sounds; Audio stream for sounds; Intercept sound and vibration.
- **Priority:** P0 · **Rows:** 7 · **Release:** R1a (7)
- **Source row IDs:** C-0161, C-0162, C-0164, C-0165, C-0166, C-0197, C-0198
- **Acceptance criteria:**
  - [C-0161, C-0162, C-0166] The completion, error and success sounds play the chosen tone (internal or external) once per event and respect the device's mute and do-not-disturb state.
  - [C-0164, C-0165] Vibration on completion uses the set duration per event; the master switch turns all vibration off.
  - [C-0197] Sounds play on the chosen audio stream (music, notification, alarm, ring, system).
  - [C-0198] Link interception and 'all downloads finished' have their own sound and vibration, each switchable.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00366, TC-00934, TC-00935, TC-00936, TC-00937 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-221 — Overlay

- **Statement:** The download module shall provide these capabilities of "Overlay" in C2 Notifications, widgets, tiles, overlays and dialogs: Overlay progress bar over all windows; Always-on-top window of active downloads; Overlay statistics selection; Overlay colours; Overlay size and transparency; Overlay alignment and offsets.
- **Priority:** P0 · **Rows:** 6 · **Release:** R1b (6)
- **Source row IDs:** C-0175, C-0176, C-0201, C-0202, C-0203, C-0204
- **Acceptance criteria:**
  - [C-0175, C-0176] With the 'draw over other apps' permission granted, the overlay progress bar and the top window of active downloads appear over other apps; without it, the app explains the permission (restricted setting for sideloaded apps) and nothing else breaks.
  - [C-0201, C-0202, C-0203, C-0204] The overlay shows the selected statistics with the chosen colours, size, transparency, alignment and offsets; defaults equal ADM's (transparency 70, width 350, line height 37, text size 9) on the R0 inventory.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00370, TC-00938, TC-00939 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-222 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C2 Notifications, widgets, tiles, overlays and dialogs: Per-download notifications; Notification channels; Home-screen widget; Quick Settings tile; Launcher app shortcuts; Separate launcher icon for the built-in browser; Launch file automatically on completion; Widget configuration; Configurable tile actions; Confirmation dialogs with "Don't ask again".
- **Priority:** P0 · **Rows:** 10 · **Release:** R1a (10)
- **Source row IDs:** C-0139, C-0142, C-0170, C-0171, C-0173, C-0174, C-0184, C-0199, C-0200, C-0205
- **Acceptance criteria:**
  - [C-0139, C-0142] Per-download notifications appear in their own channel, separate from the service channel; the user can mute each channel in system settings.
  - [C-0170, C-0199] The home-screen widget shows up to 5 downloads with progress and the scheduler indicator, matches the engine state within 2 s, and the configuration screen (dark theme, transparency, statistics) applies.
  - [C-0171, C-0200] The Quick Settings tile(s) perform the configured action (service, list, editor, paste, browser, settings, scheduler); long-press opens settings.
  - [C-0173, C-0174] The launcher shortcuts (Browser, Settings, Editor) open their screens; the separate browser launcher icon can be added and removed.
  - [C-0184] 'Launch file on completion' opens the file once when its task completes.
  - [C-0205] Each confirmation dialog listed in the row appears before its action; 'don't ask again' suppresses that dialog only, and a reset restores it.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00374, TC-00940, TC-00941, TC-00942, TC-00943, TC-00944, TC-00945 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-223 — Notification settings

- **Statement:** The download module shall provide these capabilities of "Notification settings" in C2 Notifications, widgets, tiles, overlays and dialogs: Finish notification toggle; Pending notification toggle; Selectable notification event types; Hide notification when screen is off; Notification update interval; Opt-out of event / push notifications; Launcher badge disabled.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** C-0149, C-0150, C-0152, C-0153, C-0154, C-0155, C-0156
- **Acceptance criteria:**
  - Finish and pending notification toggles, selectable event types (start, pause, stop, complete, error), 'hide when screen off', update interval, push opt-out and launcher badge behave as labelled; the update interval never posts more often than Android's notification rate limit.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00946 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-224 — Notification content

- **Statement:** The download module shall provide these capabilities of "Notification content" in C2 Notifications, widgets, tiles, overlays and dialogs: Network-wait and retry-wait shown in notification; Open or share from completion notification; Promoted ongoing (Live Update) notification; Completion snackbar with Open.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0157, C-0158, C-0159, C-0160
- **Acceptance criteria:**
  - Network-wait and retry-wait states appear in the notification with their reason; Open and Share work from the completion notification and snackbar; the promoted ongoing (Live Update) notification is used only for the main active download on Android versions that support it, with a silent fallback.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (C-0160) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00947 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-225 — Sounds and vibration

- **Statement:** The download module shall provide these capabilities of "Sounds and vibration" in C2 Notifications, widgets, tiles, overlays and dialogs: Sound picker with search; Sound event list: complete, failed, queue started, queue stopped; Visual or sound notification type.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0163, C-0167, C-0168
- **Acceptance criteria:**
  - The sound picker searches and previews tones; each event in the sound event list plays its own sound; visual-only mode plays no sound.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0167) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00948 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-226 — Completion dialogs

- **Statement:** The download module shall provide these capabilities of "Completion dialogs" in C2 Notifications, widgets, tiles, overlays and dialogs: Completion dialog toggle, global and per download; Cancellable warning before post-download action; Download confirmation popup toggle.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0183, C-0185, C-0187
- **Acceptance criteria:**
  - The completion dialog (global and per download), the cancellable warning before post-download actions and the download confirmation pop-up appear or not as set.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0183, C-0185) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00949 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-227 — Notifications

- **Statement:** The download module shall provide these capabilities of "Notifications" in C2 Notifications, widgets, tiles, overlays and dialogs: Notification action 'SNAIL MODE' / 'DISABLE SNAIL MODE'; 'Actions required' notice; Don't show individual download progress notifications if device screen is off; Close the app when ... is clicked inside the notification; Show progressbar in notification; Show action buttons in individual notifications if combined notification mode is not used; Show filename as title (combined notification non detailed mode) if single file is downloading; Disable download added/started toast; Clear notifications; Show toast on error; On Notification Press action. (Board ruling D-088 (2026-11-18): adds Notifications for post-download failures (file move failed, checksum mismatch, extraction failed).)
- **Priority:** P1 · **Rows:** 12 · **Release:** R2 (4); held pending DT-002 (D-079) (8)
- **Source row IDs:** FDM-0238, FDM-0241, ODM-0057, ODM-0059, ODM-0060, ODM-0061, ODM-0064, ODM-0065, ODM-0066, ODM-0067, TDM-0058, S-0003 (Board ruling D-088 (2026-11-18): added S-0003)
- **Acceptance criteria:**
  - Each notification option listed (snail-mode and other actions, 'actions required' notice, hide individual progress, close app from notification, progress bar, action buttons, filename as title, toasts on add/start/error, clear notifications, press action) acts as labelled in one scripted case.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (FDM-0241, TDM-0058) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0057, ODM-0059, ODM-0060, ODM-0061, ODM-0064, ODM-0065, ODM-0066, ODM-0067 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [S-0003] (Board ruling D-088 (2026-11-18)) A failure after the transfer (file move failed, checksum mismatch, extraction failed) raises its own notification naming the step and the reason in Arabic and English, distinct from download-failure notifications.
- **Test reference:** TC-00950, TC-01120 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01120.

#### FR-228 — Overlay window

- **Statement:** The download module shall provide these capabilities of "Overlay window" in C2 Notifications, widgets, tiles, overlays and dialogs: Apply changes; Height of the window; Text size; Information shown in window. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 4 · **Release:** held pending DT-002 (D-079) (4)
- **Source row IDs:** ODM-0151, ODM-0156, ODM-0157, ODM-1255 (Correction round 3 (2026-11-18) removed: ODM-1256 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Overlay window height, text size and shown information apply after 'apply changes'; without the overlay permission the app explains it and links to the setting.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - [UI copy, RT-OBJ-003] The attached messages ODM-1256 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0151, ODM-0156, ODM-0157, ODM-1255 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00951 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-229 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C2 Notifications, widgets, tiles, overlays and dialogs: Foreground service only while needed; Action buttons on download notifications; Combined notification; Up to four configurable tiles; Overlay settings with combined progress; Disable download added/started/errored toast message; Clear inactive notifications; Text color; Notification action intents; Media Playback; Toggle Smart download; Notification Thumbnails. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 12 · **Release:** R2 (6); held pending DT-002 (D-079) (6)
- **Source row IDs:** C-0137, C-0140, C-0141, C-0172, C-0177, ODM-0027, ODM-0469, ODM-0774, ODM-1251, ODM-1254, ODM-1258, TDM-0038 (Correction round 3 (2026-11-18) removed: ODM-1252 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - The foreground service runs only while transfers, merges or extractions are active (NFR-BAT-02); the combined notification groups tasks; action buttons and notification intents act on the right task; up to four tiles perform their configured actions.
  - The remaining listed options (overlay with combined progress, toast suppression, clearing inactive notifications, text colour, guidance when notifications are hidden, media-playback notification, smart-download toggle, thumbnails) behave as labelled.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (ODM-1251) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1252 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0027, ODM-0469, ODM-0774, ODM-1251, ODM-1254, ODM-1258 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00952 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-230 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 8 P2 capabilities of C2 Notifications, widgets, tiles, overlays and dialogs listed here, each as described in its baseline row: LED indicator and LED colour; Floating drop target / basket; Floating task monitor; Download-complete dialog; Silent mode (no dialogs); In-app notification centre; Silent / gaming mode; Third-party notification relays. (Board ruling D-088 (2026-11-18): adds Notification sound volume setting.)
- **Priority:** P2 · **Rows:** 9 · **Release:** R3 (9)
- **Source row IDs:** C-0169, C-0178, C-0179, C-0182, C-0186, C-0188, C-0190, C-0192, S-0035 (Board ruling D-088 (2026-11-18): added S-0035)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): The progress notification shows name, percentage, speed and actions; actions work from the notification shade and lock screen in 100% of scripted cases.
  - Provisional, category level (correction round 1): Widgets and Quick Settings tiles reflect the true queue state after each state change.
  - Provisional, category level (correction round 1): Completion and failure are announced by TalkBack and, when enabled, by sound and vibration (NFR-A11Y-03).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0192) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0035 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-231 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 1 P4 capabilities of C2 Notifications, widgets, tiles, overlays and dialogs listed here, each as described in its baseline row: Configurable notification bubbles.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** C-0189
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): The progress notification shows name, percentage, speed and actions; actions work from the notification shade and lock screen in 100% of scripted cases.
  - Provisional, category level (correction round 1): Widgets and Quick Settings tiles reflect the true queue state after each state change.
  - Provisional, category level (correction round 1): Completion and failure are announced by TalkBack and, when enabled, by sound and vibration (NFR-A11Y-03).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C3 Appearance and personalisation

#### FR-232 — Themes

- **Statement:** The download module shall provide these capabilities of "Themes" in C3 Appearance and personalisation: Dark theme; Follow system dark mode; Quick dark-theme toggle in drawer; Dynamic colour (Material You). (Board ruling D-088 (2026-11-18): removes Material design interface [C-0206, moved to FR-237 (P0 → P1; tier T0 → T1)].)
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** C-0207, C-0208, C-0210, C-0212 (Correction round 4 (Verifier with PR, 2026-11-18), IR4-04: C-0209 moved to FR-237 (P1, R2) — T0 → T1: ADM 14.0.38 theme is light/dark only) (Board ruling D-088 (2026-11-18): removed C-0206 — moved to FR-237 (P0 → P1; tier T0 → T1))
- **Acceptance criteria:**
  - [C-0207] Light and dark themes apply to every screen; text contrast is at least 4.5:1 in each (NFR-A11Y-04). (Board ruling D-088 (2026-11-18): C-0206 left this FR — moved to FR-237 (P0 → P1; tier T0 → T1))
  - [C-0208] 'Follow system' switches theme when the system dark mode changes, without restarting downloads.
  - [C-0210] The drawer's quick dark-theme toggle changes the theme at once.
  - [C-0212] Material You dynamic colour takes the system palette on Android 12+ and falls back to the default palette on older versions.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00382, TC-00383, TC-00384, TC-00953, TC-00954, TC-01095 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-233 — Colours

- **Statement:** The download module shall provide these capabilities of "Colours" in C3 Appearance and personalisation: Toolbar colours; Colour picker with presets and transparency; Accent colour choice; Individual colour settings; Coloured icons in menus and dialogs.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** C-0219, C-0220, C-0221, C-0244, C-0245
- **Acceptance criteria:**
  - [C-0219, C-0220, C-0221, C-0244] Toolbar, accent and individual colours chosen through the picker (palette, presets, transparency) are applied to the named elements and survive restart; any user colour pair below 4.5:1 contrast shows a warning.
  - [C-0245] 'Coloured icons in menus and dialogs' switches icon colouring; state is still shown with icon and text, never colour alone.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00387, TC-00955, TC-00956 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-234 — Languages

- **Statement:** The download module shall provide these capabilities of "Languages" in C3 Appearance and personalisation: Multi-language interface; Community translation; First-launch language detection. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0231, C-0235, C-0234 (Correction round 3 (2026-11-18) removed: C-0232 — duplicate, merged into C-0231)
- **Acceptance criteria:**
  - [C-0231] Arabic and English are complete at launch (0 untranslated strings, NFR-L10N-01); further locales are added without code changes.
  - [C-0231] The in-app language picker changes the UI language at once and keeps it after restart (per-app language on Android 13+, in-app on older versions).
  - [C-0234] At first launch the UI language follows the system language when it is supported (Arabic system → Arabic UI), otherwise English.
  - [C-0235] A documented community translation workflow exists before R2 (NFR-L10N-05).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00390, TC-00957, TC-00958, TC-00959, TC-00960 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-235 — Screen sizes

- **Statement:** The download module shall provide these capabilities of "Screen sizes" in C3 Appearance and personalisation: Tablet support; Multi-window support; Permanent side menu on tablets.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0239, C-0242, C-0246
- **Acceptance criteria:**
  - [C-0239, C-0246] On a tablet in landscape, the left menu is a fixed pane unless 'hide left menu' is on; all screens fit without clipped text.
  - [C-0242] The app works in split-screen and freeform windows; resizing does not restart downloads.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00393, TC-00961, TC-00962 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-236 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C3 Appearance and personalisation: Settings > Interface: Show in menu; Adaptive and round icons; Edge-to-edge list; Right-to-left languages; Bidi-safe text and numeral choice.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** ADM-0347, C-0222, C-0227, C-0237, C-0238
- **Acceptance criteria:**
  - [ADM-0347] The 'show in menu' choices add or remove the chosen entries from the menu.
  - [C-0222] Adaptive and round launcher icons display correctly on Android 8+ launchers.
  - [C-0227] The download list draws edge to edge with system bars inset correctly on gesture and button navigation.
  - [C-0237, C-0238] In Arabic, every screen is right-to-left with correct mirroring (NFR-RTL-01); URLs, file names, paths, speeds and sizes are bidi-isolated (NFR-RTL-02); numerals follow the user's choice (NFR-RTL-03); 0 first-class RTL defects in the forced-RTL screenshot run.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (C-0238) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00396, TC-00963, TC-00964, TC-00965, TC-00966 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-237 — Themes

- **Statement:** The download module shall provide these capabilities of "Themes" in C3 Appearance and personalisation: High-contrast dark theme; Named theme set; Separate default dark and light themes; Custom light / dark themes; Theme marketplace; Search; Reset; Export theme; Import theme; Apply custom theme in %s; Submit theme; Black Theme (AMOLED); Pure black theme. (Board ruling D-088 (2026-11-18): adds Material design interface; removes Submit theme [ODM-1261, alias of ODM-0592 (D-088 (2))].)
- **Priority:** P1 · **Rows:** 14 · **Release:** R2 (7); held pending DT-002 (D-079) (7)
- **Source row IDs:** C-0211, C-0213, C-0214, C-0215, C-0216, ODM-0587, ODM-0588, ODM-0589, ODM-0590, ODM-0592, ODM-1181, ODM-1262, C-0209, C-0206 (Correction round 4 (Verifier with PR, 2026-11-18): C-0209 added from FR-232, IR4-04) (Board ruling D-088 (2026-11-18): added C-0206; removed ODM-1261 — alias of ODM-0592 (D-088 (2)))
- **Acceptance criteria:**
  - High-contrast dark, AMOLED black, separate default dark and light themes and custom themes apply to every screen with text contrast ≥ 4.5:1; themes can be exported and imported (round trip identical) and reset; theme marketplace and 'submit theme' are re-checked before build (they need a vendor server) and closed if so.
  - [C-0209] (Correction round 4 (Verifier with PR, 2026-11-18)) The pure black theme applies to every screen with text contrast ≥ 4.5:1 (NFR-A11Y-04).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0209) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0587, ODM-0588, ODM-0589, ODM-0590, ODM-0592, ODM-1181, ODM-1262 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [C-0206] (Board ruling D-088 (2026-11-18)) The interface follows the Material 3 component set across screens (buttons, dialogs, lists, top bars), checked against the 11_UI_UX component list; Material You colours remain C-0212 (P0).
- **Test reference:** TC-00967, TC-01136 (C-0209 added to its scope in correction round 4) (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01136.

#### FR-238 — Custom theme colours

- **Statement:** The download module shall provide these capabilities of "Custom theme colours" in C3 Appearance and personalisation: Accent color; Add link menu color; Background color (Window); Background color (Dialog); Background color (Popup menu); Browser address bar focus overlay color; Browser address bar inner background color; Browser page loading progress color; Browser current tab selection color; From clipboard menu color; List divider color; EditText color; Floating action button color; Failure text color; Icon color; Import from file menu color; Navigation bar color; Floating menu overlay color; Popup menu icon color; Popup menu text color; Primary color; Progress view background color; Progress view color (Error); Progress view color (Finished); Progress view color (Normal); Progress view color (Paused/Stopped); Progress view color (Selection); Progress view color (Text); Status bar color; Success text color; Tab active color; Tab inactive color; Tab selection color; Text color; Toolbar color; Toolbar text color; VPN state text color.
- **Priority:** P1 · **Rows:** 37 · **Release:** held pending DT-002 (D-079) (37)
- **Source row IDs:** ODM-0312, ODM-0313, ODM-0314, ODM-0315, ODM-0316, ODM-0317, ODM-0318, ODM-0319, ODM-0320, ODM-0321, ODM-0322, ODM-0323, ODM-0324, ODM-0325, ODM-0326, ODM-0327, ODM-0328, ODM-0329, ODM-0330, ODM-0331, ODM-0332, ODM-0333, ODM-0334, ODM-0335, ODM-0336, ODM-0337, ODM-0338, ODM-0339, ODM-0340, ODM-0341, ODM-0342, ODM-0343, ODM-0344, ODM-0345, ODM-0346, ODM-0347, ODM-0348
- **Acceptance criteria:**
  - Each custom colour slot listed changes exactly the named element; a combination below 4.5:1 contrast for text shows a warning; reset restores the theme defaults.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0312, ODM-0313, ODM-0314, ODM-0315, ODM-0316, ODM-0317, ODM-0318, ODM-0319, ODM-0320, ODM-0321, ODM-0322, ODM-0323, ODM-0324, ODM-0325, ODM-0326, ODM-0327, ODM-0328, ODM-0329, ODM-0330, ODM-0331, ODM-0332, ODM-0333, ODM-0334, ODM-0335, ODM-0336, ODM-0337, ODM-0338, ODM-0339, ODM-0340, ODM-0341, ODM-0342, ODM-0343, ODM-0344, ODM-0345, ODM-0346, ODM-0347, ODM-0348 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00968 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-239 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C3 Appearance and personalisation: App icon choice; Custom font; UI scale; Partial translations shipped; Two-pane tablet layout; Responsive adaptive layout; UI style: New / Classic; Piece map style; Disable app animations; Compact mode; Icon/Thumbnail Size; Icon/Thumbnail Quality; Scroll button toggle.
- **Priority:** P1 · **Rows:** 13 · **Release:** R2 (11); held pending DT-002 (D-079) (2)
- **Source row IDs:** C-0223, C-0224, C-0225, C-0236, C-0240, C-0241, FDM-0247, FLD-0027, ODM-0029, ODM-0814, TDM-0039, TDM-0040, X-0008
- **Acceptance criteria:**
  - App icon choice, custom font, UI scale, compact mode, animations off, icon size and quality, piece-map style and scroll button act as labelled; two-pane and responsive layouts appear on tablets and large windows; text is not clipped at 200% font scale with any UI scale.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (X-0008) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - Held rows (D-079): ODM-0029, ODM-0814 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00969 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-240 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 7 P2 capabilities of C3 Appearance and personalisation listed here, each as described in its baseline row: Skins; Desktop style and icon set; High-DPI rendering; Show / hide interface parts; Splash screen toggle; Per-app language via system settings; Foldable posture support.
- **Priority:** P2 · **Rows:** 7 · **Release:** R3 (7)
- **Source row IDs:** C-0217, C-0218, C-0226, C-0228, C-0230, C-0233, C-0243
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Every theme gives text contrast ≥ 4.5:1 (NFR-A11Y-04); state is never shown by colour alone.
  - Provisional, category level (correction round 1): Theme changes apply without restarting downloads.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0233, C-0243) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-241 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 1 P4 capabilities of C3 Appearance and personalisation listed here, each as described in its baseline row: Compact menubar-app mode.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** C-0229
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Every theme gives text contrast ≥ 4.5:1 (NFR-A11Y-04); state is never shown by colour alone.
  - Provisional, category level (correction round 1): Theme changes apply without restarting downloads.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C4 File management and storage

#### FR-242 — Save locations

- **Statement:** The download module shall provide these capabilities of "Save locations" in C4 File management and storage: Default download folder; Folder picker with new-folder; Recent and favourite folders; Save as default from dialog; Separate torrent folder.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** C-0247, C-0248, C-0250, C-0251, C-0256
- **Acceptance criteria:**
  - [C-0247] Files are saved to the default folder (MediaStore Downloads by default, NFR-STO-02) unless a task sets another.
  - [C-0248, C-0250, C-0251] The folder picker creates a new folder, offers the SAF picker and SD card, lists recent and favourite folders, and 'remember this folder' / 'save as default' set the default.
  - [C-0256] With a separate torrent folder set, torrent data goes there and HTTP downloads do not; with separate cataloguing on, torrent files are sorted by type inside that folder.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-01088, TC-00403, TC-00970, TC-00971 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-243 — Categories

- **Statement:** The download module shall provide these capabilities of "Categories" in C4 File management and storage: Cataloging: folder per file type; Built-in category list; Custom categories with extension lists; Auto-categorise on add.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** C-0258, C-0259, C-0260, C-0262
- **Acceptance criteria:**
  - [C-0258, C-0259, C-0262] With cataloguing on, a finished file goes to the folder of its category (built-in list: Others, Archives, Programs, Video, Music, Images, Documents); the category is suggested at add time from the extension.
  - [C-0260] A custom category with its own folder and extension list catches files with those extensions; editing or deleting it does not move already finished files without asking.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00407, TC-00972, TC-00973 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-244 — SD card and external storage

- **Statement:** The download module shall provide these capabilities of "SD card and external storage" in C4 File management and storage: Save to SD card; SD-card button in path pickers; System folder picker (SAF).
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0269, C-0270, C-0271
- **Acceptance criteria:**
  - [C-0269, C-0270, C-0271] A download to an SD card through the SAF picker completes with a SHA-256 match on FAT32 and exFAT cards (S1, S19 device runs); removing the card mid-write gives a resumable error, not corruption (NFR-STO-05).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00411, TC-00974 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-245 — File operations

- **Statement:** The download module shall provide these capabilities of "File operations" in C4 File management and storage: Rename; Change folder of an existing download; Track files deleted outside the app.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0297, C-0299, C-0302
- **Acceptance criteria:**
  - [C-0297] Renaming a finished or running task renames the file (or the final name for a running one) and shows success or the error message; an existing name is never overwritten.
  - [C-0299] Changing the folder of an existing download moves the file (or partial file) and the task continues from its offset with a SHA-256 match.
  - [C-0302] A file deleted outside the app is detected and the item is marked or removed per the setting.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00415, TC-00975, TC-00976, TC-00977 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-246 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C4 File management and storage: Editor (add / edit download): Cataloging; Code: MIME map: Built-in extension to MIME table (zip, pdf, doc, epub, jar, xls, ppt, cab, apk, sisx, exe, 7z, rar, xap, swf, ac3, ogg, mp3, flac, webm, aac, wav, aiff, wma, gif, png, bmp, jpeg, tiff, svg, djvu, psd, rtf, csv, txt, avi, mp4, 3gp, mpg, qt, flv, wmv, mkv); Free-space check before start; Clear old finished downloads automatically; Unicode and Arabic file names. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** ADM-0113, ADM-0551, C-0278, C-0307, C-0283 (Correction round 3 (2026-11-18) removed: C-0279 — duplicate, merged into A-0091; C-0281 — duplicate, merged into B-0541)
- **Acceptance criteria:**
  - [ADM-0113] The cataloguing checkbox in the editor's folder options turns cataloguing on or off for that task only.
  - [ADM-0551] When the server sends only a content type, the file gets the extension from the built-in MIME table (fixture of the listed types).
  - [C-0278] Before start, free space is checked including temporary and merge overhead; an insufficient-space case is refused or held with the 'not enough space' message, and a running task pauses (not fails) when space runs low (NFR-STO-01).
  - [C-0307] Finished downloads older than N days are cleared from the list automatically (files kept unless chosen) on a clock-shifted test.
  - [C-0283] Arabic and other Unicode file names, including Content-Disposition filename*, are saved byte-identical in UTF-8 (NFR-RTL-07); RTL-override characters cannot hide the real extension (NFR-RTL-08).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (ADM-0551) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [C-0279] See FR-006 A-0091: FAT32 limit refused before sta | - [C-0281] The cleaned-name option produces the cleaned name.
  - [C-0283] (Board ruling D-093 (2026-11-19) (2); P0, R1a, release blocker) Containment of inbound file names: a name taken from Content-Disposition (filename and filename*), the URL path, a redirect target or another app's intent never places a file outside the target folder. Names containing "../" or "..\\", encoded separators, absolute paths, drive letters, reserved device names (CON, NUL, AUX, COM1, LPT1) or control characters are reduced by the shared sanitiser (System_Architecture §9.5) to a name inside the target; collisions get a new name and never overwrite. The same sanitiser serves torrent file lists (FR-046, R1b) and Metalink names (FR-027, R3). 0 writes outside the target in 100% of fixtures AN-01…AN-12 (Testing_QA_Plan §6.5.1; NFR-SAF-06).
- **Test reference:** TC-00418, TC-00419, TC-00978, TC-00979, TC-00980, TC-00983, TC-01147 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-00981, TC-00982 (retired or moved). (Board ruling D-093 (2026-11-19)): added TC-01147 (release-blocking R1a containment case required by D-093 (2)).

#### FR-247 — Save locations

- **Statement:** The download module shall provide these capabilities of "Save locations" in C4 File management and storage: Hide non-writable directories; Ask where to save each time; Path placeholders; Sub-folder per site, playlist or metadata; Separate video and audio folders.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** C-0249, C-0252, C-0253, C-0254, C-0255
- **Acceptance criteria:**
  - Hidden non-writable directories, 'ask where to save each time', path placeholders, sub-folders per site/playlist/metadata and separate audio/video folders produce the expected target paths on the fixture set.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00420 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-248 — Categories

- **Statement:** The download module shall provide these capabilities of "Categories" in C4 File management and storage: Reorder categories; Reset categories to defaults; Use category folder by default; Multi-add save strategy.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0264, C-0265, C-0266, C-0267
- **Acceptance criteria:**
  - Categories can be reordered and reset to defaults; 'use category folder by default' saves into the category folder; the multi-add save strategy (each item to its own category, all in one category, all in one location) places every item as chosen.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00421 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-249 — SD card and external storage

- **Statement:** The download module shall provide these capabilities of "SD card and external storage" in C4 File management and storage: Storage root selection; USB OTG storage; App-private storage and storage-mode choice; All-files access option.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0272, C-0273, C-0274, C-0275
- **Acceptance criteria:**
  - Storage root selection, USB-OTG storage, app-private storage and the optional all-files access each save with a SHA-256 match on the storage matrix (S1, S19); all-files access is requested only when the user picks that mode, with a reason.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00422 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-250 — Naming

- **Statement:** The download module shall provide these capabilities of "Naming" in C4 File management and storage: Illegal-character and long-name fixes; File-name templates with preview; Fix mislabeled file types; Extra recognised file types.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0282, C-0284, C-0285, C-0286
- **Acceptance criteria:**
  - Illegal-character and long-name fixes, name templates with preview, mislabelled-type fixes and extra recognised types produce names that pass the filesystem-limit fixtures (NFR-STO-03) and keep Arabic names intact (NFR-RTL-07).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00984 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-251 — Temporary files

- **Statement:** The download module shall provide these capabilities of "Temporary files" in C4 File management and storage: Temporary folder for parts; Incomplete-file suffix; Download to cache then move; Clear temporary files; Temp-file manager with sizes; Delete partial file on cancel; Delete file on error.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** C-0290, C-0291, C-0292, C-0293, C-0294, C-0295, C-0296
- **Acceptance criteria:**
  - A temporary folder for parts, the incomplete-file suffix and 'download to cache then move' end with the final file in place and no temporary files left; the temp-file manager shows sizes and clears only the app's temporary files; 'delete partial file on cancel' and 'delete file on error' act as labelled.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00424 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-252 — File operations

- **Statement:** The download module shall provide these capabilities of "File operations" in C4 File management and storage: Move after download; Use server time for the file; Media rescan; Default apps per file type; Open; Copy/Move/Rename file(s); Copy file(s).
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (4); held pending DT-002 (D-079) (3)
- **Source row IDs:** C-0298, C-0303, C-0304, C-0306, ODM-0508, ODM-0528, ODM-1017
- **Acceptance criteria:**
  - Move after download, server file time, media rescan (the file appears in the gallery or music app), default apps per type, open, copy, move and rename act as labelled; moves are verified by SHA-256.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0508, ODM-0528, ODM-1017 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00425 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-253 — Folder picker

- **Statement:** The download module shall provide these capabilities of "Folder picker" in C4 File management and storage: Search; Sort; Sort: Date desc; Sort: Date asc; Sort: Name desc; Sort: Name asc; Sort: Size desc; Sort: Size asc; Create folder.
- **Priority:** P1 · **Rows:** 9 · **Release:** held pending DT-002 (D-079) (9)
- **Source row IDs:** ODM-0361, ODM-0362, ODM-0363, ODM-0364, ODM-0365, ODM-0366, ODM-0367, ODM-0368, ODM-0369
- **Acceptance criteria:**
  - The folder picker searches, sorts (date, name, size, both directions) and creates folders on internal storage and on SAF trees.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0361, ODM-0362, ODM-0363, ODM-0364, ODM-0365, ODM-0366, ODM-0367, ODM-0368, ODM-0369 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00985 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-254 — Download editor

- **Statement:** The download module shall provide these capabilities of "Download editor" in C4 File management and storage: Save as; Download Location; Keep folder structure while downloading.
- **Priority:** P1 · **Rows:** 3 · **Release:** held pending DT-002 (D-079) (3)
- **Source row IDs:** ODM-0857, ODM-0861, ODM-0895
- **Acceptance criteria:**
  - 'Save as', 'download location' and 'keep folder structure' in the editor produce the expected target path for single files and multi-file tasks.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0857, ODM-0861, ODM-0895 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-00986 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-255 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C4 File management and storage: Storage info screen; Automatic renaming on name collision; Replace-file prompt; Remove links after download; Built-in file manager; Hidden folder; Private directory; Delete-failure dialog: Try again / Ignore / Ignore all / Abort; Extraneous-files warning when deleting a download folder; Path macros for the fixed folder; Removable-storage monitoring; Show hidden files/folders; Automatically rename file and start/add download if download with same file name exists but the size is different; Set directory for saving web pages; If possible use webpage title as file name while saving webpages; Change settings; Delete file(s) from storage as well. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Add a missing file extension from the MIME type after adding.)
- **Priority:** P1 · **Rows:** 18 · **Release:** R2 (13); held pending DT-002 (D-079) (5)
- **Source row IDs:** C-0277, C-0287, C-0288, C-0309, C-0310, C-0311, C-0312, FDM-0047, FDM-0048, FDM-0228, FDM-0234, FLD-0013, ODM-0023, ODM-0306, ODM-0307, ODM-0912, ODM-1022, S-0004 (Correction round 3 (2026-11-18) removed: ODM-1020 — UI copy, not a feature (RT-OBJ-003); ODM-1023 — UI copy, not a feature (RT-OBJ-003); ODM-1336 — APK evidence annex (RT-OBJ-002)) (Board ruling D-088 (2026-11-18): added S-0004)
- **Acceptance criteria:**
  - Each listed storage function (storage info, automatic rename on collision, replace prompt, remove links after download, built-in file manager, hidden and private folders, delete-failure dialog, extraneous-files warning, path macros for the fixed folder, removable-storage monitoring, show hidden files, web-page save folder) behaves as labelled in one scripted case; private folders are excluded from the gallery.
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0310, FDM-0234) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1020, ODM-1023 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0023, ODM-0306, ODM-0307, ODM-0912, ODM-1022 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - [S-0004] (Board ruling D-088 (2026-11-18)) When the saved name has no extension, the extension is added from the response MIME type (for example application/pdf → .pdf) right after the item is added; a name that already has an extension is not changed; overlaps with A-0138 name parsing are checked in the same case.
- **Test reference:** TC-00428, TC-01121, TC-01146 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01121. (Board ruling D-093 (2026-11-19)): added TC-01146 (NFR-SAF-04: private folders kept out of the gallery; tests criterion 1).

#### FR-256 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 8 P2 capabilities of C4 File management and storage listed here, each as described in its baseline row: Create category from the add dialog; Categories with own limits; Move / rename follow-through; Delete empty sub-folders; Auto-clean finished items policy; Create destination folder at download start; Append label to save path; Zero-permission default save. (Board ruling D-088 (2026-11-18): adds Migration assistant importing tasks from an older version as paused records, never auto-resumed; Save a category (queue) with its downloads to a file and open it later.)
- **Priority:** P2 · **Rows:** 10 · **Release:** R3 (10)
- **Source row IDs:** C-0263, C-0268, C-0300, C-0301, C-0308, X-0001, C-0257, C-0276, S-0026, S-0040 (Board ruling D-088 (2026-11-18): added S-0026, S-0040)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Saving works on every back-end of the build plan §7.1 storage matrix (internal, MediaStore, SAF on SD FAT32/exFAT, USB-OTG) with SHA-256 match.
  - Provisional, category level (correction round 1): Files larger than 4 GiB to a FAT32 target are refused before start with an explanation (NFR-STO-03).
  - Provisional, category level (correction round 1): Arabic, long and emoji file names are stored exactly; RTL-override characters are neutralised (NFR-RTL-07, NFR-RTL-08).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - (Board ruling D-088 (2026-11-18)) Added rows S-0026, S-0040 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-257 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 2 P4 capabilities of C4 File management and storage listed here, each as described in its baseline row: Custom data directory / portable mode; Tags searchable by the OS.
- **Priority:** P4 · **Rows:** 2 · **Release:** Unscheduled (2)
- **Source row IDs:** C-0314, C-0315
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Saving works on every back-end of the build plan §7.1 storage matrix (internal, MediaStore, SAF on SD FAT32/exFAT, USB-OTG) with SHA-256 match.
  - Provisional, category level (correction round 1): Files larger than 4 GiB to a FAT32 target are refused before start with an explanation (NFR-STO-03).
  - Provisional, category level (correction round 1): Arabic, long and emoji file names are stored exactly; RTL-override characters are neutralised (NFR-RTL-07, NFR-RTL-08).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C5 Settings and profiles

#### FR-258 — Backup

- **Statement:** The download module shall provide these capabilities of "Backup" in C5 Settings and profiles: Settings > Data: successfully saved — successfully loaded — error saving — error loading; Backup and restore of downloads and settings; Android system backup.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** ADM-0407, C-0345, C-0366
- **Acceptance criteria:**
  - [C-0345, ADM-0407] Export then import of the download list and of settings restores 100% of items and settings (field-by-field comparison); each step shows its success or error message.
  - [C-0366] Android system backup and device transfer include the download list and settings and exclude credentials and cookies (NFR-SAF-01 single rule); restore on a second device shows the same list.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00429, TC-00431, TC-00987 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-259 — Startup

- **Statement:** The download module shall provide these capabilities of "Startup" in C5 Settings and profiles: Autostart after boot; Resume unfinished downloads at launch; Auto-start downloads after adding; Add new downloads to top or bottom.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** C-0322, C-0323, C-0363, C-0364
- **Acceptance criteria:**
  - [C-0322] After boot, the app restarts its unfinished, not manually paused tasks within the Android 15 boot rules (no forbidden foreground-service type from the boot receiver; user-initiated jobs where needed).
  - [C-0323] With 'auto-start downloads after launch', unfinished tasks start when the app starts.
  - [C-0363] With 'auto-start downloads after adding', a new task starts immediately (within the concurrency limit).
  - [C-0364] New downloads go to the top or bottom of the list as set.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00434, TC-00988, TC-00989, TC-00990, TC-00991 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-260 — Exit behaviour

- **Statement:** The download module shall provide these capabilities of "Exit behaviour" in C5 Settings and profiles: Exit options; Exit on completion; Auto-stop service when inactive.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0327, C-0328, C-0365
- **Acceptance criteria:**
  - [C-0327] Exit from the menu or notification asks 'stop running downloads and exit?', checkpoints every task, stops the service and removes the app from Recents.
  - [C-0328] 'Exit after finishing' exits after the last task completes.
  - [C-0365] 'Auto-stop service if inactive' ends the service after N minutes with no active task and no schedule pending.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00437, TC-00992, TC-00993, TC-00994 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-261 — Profiles

- **Statement:** The download module shall provide these capabilities of "Profiles" in C5 Settings and profiles: Site Manager (per-site profiles); Per-domain part count; Connection-type profiles.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0336, C-0338, C-0339
- **Acceptance criteria:**
  - [C-0336] A Site Manager profile (folder, simultaneous downloads, threads, speeds, seeding) is applied to every new task from that host; the applied values are visible in Properties.
  - [C-0338] The per-domain part count overrides the global thread count for that domain.
  - [C-0339] With connection-type profiles on, the mobile profile's values apply on cellular and the Wi-Fi profile's on Wi-Fi, switching without restarting tasks.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00440, TC-00995, TC-00996, TC-00997 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-262 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C5 Settings and profiles: Settings sections map; Keep screen on; Live limit change while downloading; Settings and profile export / import; Reset / clear app data; Help menu; App info and policy page; In-settings tips and warnings. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 8 · **Release:** R1a (8)
- **Source row IDs:** C-0316, C-0333, C-0343, C-0357, C-0358, C-0359, C-0361, C-0367 (Correction round 3 (2026-11-18) removed: ADM-0305 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - [C-0316] The settings are grouped as in UI_UX_Specification S-12, and every ADM top-level settings group maps to a group (map checked against the R0 inventory).
  - [C-0333] 'Keep screen on' keeps the screen on while the app is in the foreground with active downloads, and not otherwise.
  - [C-0343] Changing the speed limit with the drawer slider while downloads run takes effect within 1 s (see FR-006 A-0112).
  - [C-0357] Settings and profile export then import restore every setting and site profile (field-by-field); credentials are excluded unless the user opts in with an export password (NFR-SAF-01) (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export).
  - [C-0358] 'Reset settings' asks for confirmation and restores the defaults without touching the download list.
  - [C-0359] The help entry opens bundled Arabic/English help offline (NFR-L10N-04) and the project's own contact channels.
  - [C-0361] The About page shows version, signing-certificate fingerprint and the privacy policy; there is no 'disable ads' entry (no ads exist).
  - [C-0367] Each in-settings tip appears under its setting in Arabic and English.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - [UI copy, RT-OBJ-003] The attached messages ADM-0305 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [ADM-0305] The scheduler screen states that scheduled down.
- **Test reference:** TC-00443, TC-00998, TC-00999, TC-01000, TC-01001, TC-01002, TC-01003, TC-01004, TC-01005, TC-01006 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-263 — Settings structure

- **Statement:** The download module shall provide these capabilities of "Settings structure" in C5 Settings and profiles: Grouped settings tree; Settings search; Full engine-option editor; Quick-options favourites; UI update rate.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** C-0317, C-0318, C-0319, C-0320, C-0321
- **Acceptance criteria:**
  - The settings tree groups match UI_UX_Specification S-12; settings search finds every setting by Arabic and English name; the full engine-option editor validates values; quick-option favourites and the UI update rate act as labelled.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01007 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-264 — Exit behaviour

- **Statement:** The download module shall provide these capabilities of "Exit behaviour" in C5 Settings and profiles: App behaviour after finish, pause, stop or error; Terminate app; Press back again to exit.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0329, C-0330, C-0331
- **Acceptance criteria:**
  - Behaviour after finish, pause and stop, 'terminate app' and 'press back again to exit' act as labelled; terminating checkpoints all tasks first.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01008 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-265 — Backup

- **Statement:** The download module shall provide these capabilities of "Backup" in C5 Settings and profiles: Selective export / import of data; Password-protected backup; Selective restore; Scheduled / automatic backups; Backup Wi-Fi and retention rules; Backup to clipboard; Reset configurations; Run automatically; Interval (hours); Backups to keep; Delete Backups; Save all settings; Select providers to reset; Backup file associations (.1dmbak, .idmbak, .1dmpw, .1dmus). (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 14 · **Release:** R2 (6); held pending DT-002 (D-079) (8)
- **Source row IDs:** C-0346, C-0348, C-0349, C-0350, C-0351, C-0352, ODM-0570, ODM-1035, ODM-1036, ODM-1037, ODM-1041, ODM-1043, ODM-1044, ODM-1046 (Correction round 3 (2026-11-18) removed: ODM-1042 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Selective export/import and selective restore restore exactly the chosen parts; scheduled backups run at the interval, respect the Wi-Fi rule and keep the set number of backups; 'last successful backup' shows the right time.
  - A password-protected backup cannot be restored without the password; credentials are included only when the user opted in with a password (NFR-SAF-01 single rule); 'reset configurations' resets only the selected providers.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - [UI copy, RT-OBJ-003] The attached messages ODM-1042 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0570, ODM-1035, ODM-1036, ODM-1037, ODM-1041, ODM-1043, ODM-1044, ODM-1046 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01009 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-266 — Settings sections

- **Statement:** The download module shall provide these capabilities of "Settings sections" in C5 Settings and profiles: General Settings; Retry settings; Proxy settings; Browser settings; General Settings; Media Settings; Bookmark Settings; Display Settings; Privacy Settings; Website permissions; Accessibility Settings; Advanced Settings.
- **Priority:** P1 · **Rows:** 12 · **Release:** held pending DT-002 (D-079) (12)
- **Source row IDs:** ODM-0001, ODM-0004, ODM-0005, ODM-0009, ODM-0165, ODM-0166, ODM-0167, ODM-0168, ODM-0169, ODM-0170, ODM-0173, ODM-0174
- **Acceptance criteria:**
  - Each settings section listed opens and holds the settings of its area; every setting appears in exactly one section.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0001, ODM-0004, ODM-0005, ODM-0009, ODM-0165, ODM-0166, ODM-0167, ODM-0168, ODM-0169, ODM-0170, ODM-0173, ODM-0174 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01010 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-267 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C5 Settings and profiles: First-run tutorial; Onboarding wizard with restore; Keep device awake (wake lock / Wi-Fi lock); Per-host rules with wildcards; Profile switching by network or SSID; Speed mode presets; Speed limiter on/off switch; Export / import download list as JSON; In-app changelog, help pages and feedback; Tell a Friend; Quit warning listing operations that cannot be resumed; 'Restart is required' link that restarts the app; Keep running in background; Export settings; Sync settings; Action on Back Press; Validation of traffic settings; Proxy validation. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 18 · **Release:** R2 (16); held pending DT-002 (D-079) (2)
- **Source row IDs:** C-0325, C-0326, C-0334, C-0337, C-0340, C-0342, C-0344, C-0355, C-0360, C-0362, FDM-0028, FDM-0270, FLD-0057, ODM-1047, ODM-1272, TDM-0064, FDM-0183, FDM-0211 (Correction round 3 (2026-11-18) removed: ODM-1274 — UI copy, not a feature (RT-OBJ-003); ODM-1341 — APK evidence annex (RT-OBJ-002)) (added in Correction round 3 (2026-11-18): FDM-0183, FDM-0211)
- **Acceptance criteria:**
  - First-run tutorial and onboarding with restore, wake/Wi-Fi lock while downloading, per-host rules with wildcards, profile switching by network or SSID, speed presets, the limiter switch and JSON export/import of the download list behave as labelled (round-trip test for the JSON export).
  - The in-app changelog and help open offline; the quit warning lists operations that cannot be resumed; 'restart is required' restarts the app; 'keep running in background' keeps the service with torrents paused when set (Flud behaviour); 'action on back press' is re-checked (dormant in Turbo DM 8.05).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection.; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (C-0325, C-0342, TDM-0064) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [FDM-0183, FDM-0211] Invalid traffic-limit or proxy values are refused with a message naming the field; nothing invalid is saved.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1274, TDM-0143 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-1047, ODM-1272 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01011, TC-01109 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01109.

#### FR-268 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 3 P2 capabilities of C5 Settings and profiles listed here, each as described in its baseline row: Launch countdown before auto-start; Export / import lists in own format and from other managers; Help filtered by tag or keyword. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P2 · **Rows:** 3 · **Release:** R3 (3)
- **Source row IDs:** C-0324, C-0356, X-0007 (Correction round 3 (2026-11-18) removed: C-0341 — retired ID)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Export, wipe, import restores 100% of settings, site profiles and the task list (field-by-field comparison).
  - Provisional, category level (correction round 1): Exported files contain no secrets unless the user chooses an encrypted export (NFR-SAF-01).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).



#### FR-387 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 1 P4 capability of C5 Settings and profiles listed here, each as described in its baseline row: Application instance name.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1) · **New:** Board ruling D-088 (2026-11-18) (no FR of this category had this priority and release)
- **Source row IDs:** S-0066
- **Acceptance criteria:**
  - Provisional, category level: each listed capability behaves as its baseline description says on one scripted case; row-level criteria are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1; D-083 (2)).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).
### Category: C6 Security and privacy

#### FR-269 — Permissions

- **Statement:** The download module shall provide these capabilities of "Permissions" in C6 Security and privacy: Requested permission set; Storage permission prompt; Permission wizard with reasons; Minimal-permission posture; Notification permission prompt.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** C-0369, C-0403, C-0370, C-0371, C-0372
- **Acceptance criteria:**
  - [C-0369, C-0371] The manifest requests only the approved permission list (CI diff, NFR-PRIV-06); legacy storage permissions are limited to the Android versions that need them.
  - [C-0403, C-0370] Each sensitive permission is requested only when its feature is first used, with a one-screen reason; refusing it leaves the rest of the app working.
  - [C-0372] On Android 13+, the notification permission is asked before the first download with a reason; if refused, the app still downloads and explains that progress will not be visible.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00449, TC-00451, TC-01012, TC-01013, TC-01025, TC-01052 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01025, TC-01052.

#### FR-270 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C6 Security and privacy: About, help and purchase: https://advancedapp.kz/faq_en.htm — https://adm.dimonvideo.ru/data; Privacy policy and data-safety declaration; Cleartext HTTP allowed; Tracker-free build; Network security config. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (4); held pending DT-002 (D-079) (1)
- **Source row IDs:** ADM-0492, C-0389, C-0404, C-0388, ODM-1347 (Correction round 3 (2026-11-18) removed: C-0368 — not a feature (RT-OBJ-007))
- **Acceptance criteria:**
  - [ADM-0492] The About and Help screens open the project's own help pages; no purchase entry exists (the purchase part is OUT OF CURRENT SCOPE).
  - [C-0389] A privacy policy and a data-safety statement exist, match the real data flows (network capture, NFR-PRIV-02) and are reachable from About.
  - [C-0404, ODM-1347] Cleartext HTTP is allowed only for http:// URLs the user chose; an HTTPS→HTTP downgrade is flagged; the network security config trusts system CAs and user CAs only when the user opts in for debugging (NFR-SAF-02).
  - [C-0388] The tracker scan of the APK finds 0 tracker or ad SDKs, and a capture of an idle app shows 0 connections except the update check the user enabled (NFR-PRIV-01, -02).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Safe network connections (TLS).; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-1347 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [C-0368] Every download function works with no account and.
- **Test reference:** TC-00454, TC-01014, TC-01016, TC-01017, TC-01018 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-01015 (retired or moved).

#### FR-271 — Password vault

- **Statement:** The download module shall provide these capabilities of "Password vault" in C6 Security and privacy: Encrypted password vault; PIN / biometric unlock; Password generator; Encrypted import / export and CSV import.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0376, C-0377, C-0378, C-0380
- **Acceptance criteria:**
  - The encrypted vault (NFR-SAF-01) unlocks with PIN or biometric and locks after the set time; the password generator creates passwords of the chosen length and classes; encrypted import/export round-trips; CSV import warns that the file is plain text.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-01019, TC-01150 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). (Board ruling D-093 (2026-11-19)): added TC-01150 (NFR-SAF-01 R2 part: locked vault and vault export; tests criterion 1).

#### FR-272 — Privacy

- **Statement:** The download module shall provide these capabilities of "Privacy" in C6 Security and privacy: Secure URL mode; Incognito downloads; Disable previews; Usage-analytics toggle.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0382, C-0383, C-0384, C-0387
- **Acceptance criteria:**
  - Secure URL mode hides URLs in the list and notifications; incognito downloads leave no history entry; 'disable previews' generates no thumbnails; the usage-analytics toggle is off by default and no analytics SDK exists (NFR-PRIV-02).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01020 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-273 — Certificates

- **Statement:** The download module shall provide these capabilities of "Certificates" in C6 Security and privacy: Ignore SSL certificate errors; Certificate details view; Custom CA and client certificate.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0391, C-0392, C-0393
- **Acceptance criteria:**
  - 'Ignore SSL certificate errors' (C-0391) follows the single certificate rule of Board ruling D-093 (1): from R1a only 'allow this server once', for one download, with a warning naming the problem, recorded on the Source row (System_Architecture §9.2); from R2 also the per-site exception of S-0102 (FR-141), only as an explicit opt-in that shows the SHA-256 fingerprint before it is stored, bound to host and fingerprint, listed and removable in Settings; never a global switch (NFR-SAF-02). The certificate details view shows the chain; a custom CA or client certificate applies only to its hosts. (D-093 (1) replaced: "exists only per task or per site, explicit, with a warning and a log entry, never as a global switch".)
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification.; Safe network connections (TLS); Safe network connections (TLS). (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-01021 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-274 — Browser privacy

- **Statement:** The download module shall provide these capabilities of "Browser privacy" in C6 Security and privacy: Save form data; Request 'Do Not Track'; Remove Identifying Headers.
- **Priority:** P1 · **Rows:** 3 · **Release:** held pending DT-002 (D-079) (3)
- **Source row IDs:** ODM-0244, ODM-0246, ODM-0247
- **Acceptance criteria:**
  - Form data is saved only when enabled; the Do Not Track request header is sent when set; 'remove identifying headers' strips the listed headers (test server log).
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0244, ODM-0246, ODM-0247 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01022 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-275 — Website permissions

- **Statement:** The download module shall provide these capabilities of "Website permissions" in C6 Security and privacy: Camera access; Microphone access; Location Access; Camera access (Incognito); Microphone access (Incognito); Location Access (Incognito); Allow sites to open new windows; Allow website to open external apps; Allow website to open preview dialog.
- **Priority:** P1 · **Rows:** 9 · **Release:** held pending DT-002 (D-079) (9)
- **Source row IDs:** ODM-0257, ODM-0258, ODM-0259, ODM-0260, ODM-0261, ODM-0262, ODM-0263, ODM-0264, ODM-0265
- **Acceptance criteria:**
  - Camera, microphone and location requests from a site (normal and incognito) prompt the user and follow the per-site choice; 'open new windows', 'open external apps' and 'open preview dialog' are blocked or allowed per site as set.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0257, ODM-0258, ODM-0259, ODM-0260, ODM-0261, ODM-0262, ODM-0263, ODM-0264, ODM-0265 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01023 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-276 — Password manager

- **Statement:** The download module shall provide these capabilities of "Password manager" in C6 Security and privacy: Search; Settings; Delete; Import; Export; Lock when Password Manager is paused; Vault excluded from Android backup.
- **Priority:** P1 · **Rows:** 7 · **Release:** held pending DT-002 (D-079) (7)
- **Source row IDs:** ODM-0688, ODM-0689, ODM-0690, ODM-0691, ODM-0692, ODM-1075, ODM-1084
- **Acceptance criteria:**
  - The password manager searches, deletes, imports and exports; it locks when paused; the vault is excluded from Android backup (storage inspection of a backup: 0 secrets).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-0688, ODM-0689, ODM-0690, ODM-0691, ODM-0692, ODM-1075, ODM-1084 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01024 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-277 — Permissions

- **Statement:** The download module shall provide these capabilities of "Permissions" in C6 Security and privacy: HIDE_OVERLAY_WINDOWS; MANAGE_EXTERNAL_STORAGE; REQUEST_INSTALL_PACKAGES.
- **Status:** EMPTIED in correction round 3 — no prioritised row is left; the number is not reused.
- **Priority:** — · **Rows:** 0 · **Release:** none — FR emptied in Correction round 3 (2026-11-18); kept as a numbered record
- **Source row IDs:** none (was: ODM-1305, ODM-1307, ODM-1308; ODM-1305 APK evidence annex (RT-OBJ-002); ODM-1307 APK evidence annex (RT-OBJ-002); ODM-1308 APK evidence annex (RT-OBJ-002))
- **Acceptance criteria:**
  - HIDE_OVERLAY_WINDOWS, MANAGE_EXTERNAL_STORAGE and REQUEST_INSTALL_PACKAGES are each requested only when their feature is first used, with a reason; refusing leaves other functions working; the manifest diff lists them as approved optional permissions (NFR-PRIV-06).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** No active test case (correction round 3: dropped TC-01025 (retired or moved)).

#### FR-278 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C6 Security and privacy: File encryption for private downloads; Enable Cookies; Backup and vault cryptography; Enable Third Party Cookies; Cookie and tracking policy. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (3); held pending DT-002 (D-079) (2)
- **Source row IDs:** C-0375, ODM-0297, ODM-1364, TDM-0074, TDM-0083 (Correction round 3 (2026-11-18) removed: ODM-1045 — UI copy, not a feature (RT-OBJ-003); ODM-1275 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - File encryption for private downloads encrypts the file at rest and decrypts on open after unlock; 'continue without encryption?' (ODM-1045): an export without an export password goes ahead with passwords and tokens left out, never written in raw format (NFR-SAF-01 single rule) (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export); first-party and third-party cookie switches act as labelled; backup and vault cryptography follow NFR-SAF-01; the cookie and tracking policy text matches the real behaviour.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection.; File integrity verification.; Secure credential storage; Secure credential storage. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (ODM-1364, TDM-0083) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [UI copy, RT-OBJ-003] The attached messages ODM-1045, ODM-1275 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-0297, ODM-1364 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01026 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-279 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 3 P2 capabilities of C6 Security and privacy listed here, each as described in its baseline row: Clear add-URL history; Dangerous file-type warning; Private Space warning. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): adds Proxy password kept in memory only, never written to disk; Remote server HTTPS by default; plain HTTP only by explicit opt-in with warning.) (Board ruling D-091 (2026-11-18): adds Loopback integration endpoint that refuses web-page origins, non-loopback Host names and state-changing GETs.)
- **Priority:** P2 · **Rows:** 6 · **Release:** R3 (6)
- **Source row IDs:** C-0386, C-0401, C-0402, S-0017, S-0029, S-0100 (Correction round 3 (2026-11-18) removed: ODM-1311 — APK evidence annex (RT-OBJ-002)) (Board ruling D-088 (2026-11-18): added S-0017, S-0029) (Board ruling D-091 (2026-11-18): added S-0100)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): The installed APK requests only the permissions on the approved list (manifest check in CI); each runtime permission is asked at the point of use with a reason (NFR-PRIV-06).
  - Provisional, category level (correction round 1): Privacy items pass their storage inspection: no history, cookies or previews retained where the setting says so.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (C-0401, C-0402) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0017, S-0029 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) Added rows S-0100 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C7 Statistics, logs and diagnostics

#### FR-280 — Error explanations

- **Statement:** The download module shall provide these capabilities of "Error explanations" in C7 Statistics, logs and diagnostics: Status and error message catalogue; Last message in Properties; Site-specific help message.
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0432, C-0433, C-0434
- **Acceptance criteria:**
  - [C-0432, C-0434] Every message in the status and error catalogue has an Arabic and an English text and one suggested action (NFR-REL-05); the site-specific hint appears for its host.
  - [C-0433] The Properties 'Message' row holds the last status or error text of the item.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-00465, TC-00466, TC-01027 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-281 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C7 Statistics, logs and diagnostics: Finished / history list; Crash prompt asking for a video. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 2 · **Release:** R1a (2)
- **Source row IDs:** C-0406, C-0435 (Correction round 3 (2026-11-18) removed: ADM-0420 — UI copy, not a feature (RT-OBJ-003); ADM-0421 — UI copy, not a feature (RT-OBJ-003); ADM-0422 — UI copy, not a feature (RT-OBJ-003); ADM-0423 — UI copy, not a feature (RT-OBJ-003); ADM-0424 — UI copy, not a feature (RT-OBJ-003); ADM-0425 — UI copy, not a feature (RT-OBJ-003); ADM-0426 — UI copy, not a feature (RT-OBJ-003); ADM-0427 — UI copy, not a feature (RT-OBJ-003); ADM-0428 — UI copy, not a feature (RT-OBJ-003); ADM-0429 — UI copy, not a feature (RT-OBJ-003); ADM-0430 — UI copy, not a feature (RT-OBJ-003); ADM-0431 — UI copy, not a feature (RT-OBJ-003); ADM-0432 — UI copy, not a feature (RT-OBJ-003); ADM-0433 — UI copy, not a feature (RT-OBJ-003); ADM-0434 — UI copy, not a feature (RT-OBJ-003); ADM-0435 — UI copy, not a feature (RT-OBJ-003); ADM-0436 — UI copy, not a feature (RT-OBJ-003); ADM-0441 — UI copy, not a feature (RT-OBJ-003); ADM-0443 — UI copy, not a feature (RT-OBJ-003); ADM-0445 — UI copy, not a feature (RT-OBJ-003); ADM-0448 — UI copy, not a feature (RT-OBJ-003); ADM-0451 — UI copy, not a feature (RT-OBJ-003); ADM-0454 — UI copy, not a feature (RT-OBJ-003); ADM-0455 — UI copy, not a feature (RT-OBJ-003); ADM-0475 — UI copy, not a feature (RT-OBJ-003); C-0407 — moved to FR-282 (P1, R2))
- **Acceptance criteria:**
  - [C-0406] The Finished list shows completed items with completion time and can be filtered.
  - [C-0435] The crash prompt offers an opt-in crash report (NFR-PRIV-03); nothing is sent without consent.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility. (see Non_Functional_Requirements.md, NFR-SAF).
  - [UI copy, RT-OBJ-003] The attached messages ADM-0420, ADM-0421, ADM-0422, ADM-0423, ADM-0424, ADM-0425, ADM-0426, ADM-0427, ADM-0428, ADM-0429, ADM-0430, ADM-0431, ADM-0432, ADM-0433, ADM-0434, ADM-0435, ADM-0436, ADM-0441, ADM-0443, ADM-0445, ADM-0448, ADM-0451, ADM-0454, ADM-0455, ADM-0465, ADM-0475 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [ADM-0420, ADM-0421, ADM-0422, ADM-0423, ADM-0424, ADM-042 | - [C-0407] Statistics on past downloads (count, bytes per da.
- **Test reference:** TC-00470, TC-01028, TC-01029, TC-01031, TC-00467, TC-00468, TC-00469 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-01030 (retired or moved); added TC-00467, TC-00468, TC-00469.

#### FR-282 — History

- **Statement:** The download module shall provide these capabilities of "History" in C7 Statistics, logs and diagnostics: History sort, de-duplicate and redownload; History search and multi-delete; Clear history / delete downloaded files; Database-backed history with stale-record cleanup. (Correction round 3 (2026-11-18): statement re-listed from the current rows.) (Board ruling D-088 (2026-11-18): removes Statistics on past downloads [C-0407, moved to FR-290 (P1 → P2; tier T0 → T4)].)
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0408, C-0409, C-0410, C-0411 (added in Correction round 3 (2026-11-18): C-0407) (Board ruling D-088 (2026-11-18): removed C-0407 — moved to FR-290 (P1 → P2; tier T0 → T4))
- **Acceptance criteria:**
  - History sort, de-duplicate, redownload, search, multi-delete and 'delete with file' act on the expected entries; stale records whose files are gone are flagged; the history database passes an integrity check after a kill.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01032, TC-00467, TC-00468, TC-00469, TC-00470 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-00467, TC-00468, TC-00469, TC-00470, TC-01030. Board ruling D-088 (2026-11-18): moved out TC-01030 (case follows its row).

#### FR-283 — Logs

- **Statement:** The download module shall provide these capabilities of "Logs" in C7 Statistics, logs and diagnostics: Per-download logs; Live task log; Diagnostics switch with log sharing; Log directory setting; Logger enabled on demand; Log window and log levels; Peer and DHT event logs.
- **Priority:** P1 · **Rows:** 7 · **Release:** R2 (7)
- **Source row IDs:** C-0416, C-0417, C-0418, C-0419, C-0420, C-0421, C-0422
- **Acceptance criteria:**
  - Per-download and live task logs show each request, response status and retry with timestamps; logs contain no passwords, tokens or cookies (automated scan); the diagnostics switch, log directory, on-demand logger, log levels and peer/DHT logs act as labelled; log sharing goes only where the user sends it.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-00472 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-284 — Debug export

- **Statement:** The download module shall provide these capabilities of "Debug export" in C7 Statistics, logs and diagnostics: Diagnostic ZIP export; Database integrity check; Crash-report dialog with comment.
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** C-0426, C-0427, C-0428
- **Acceptance criteria:**
  - The diagnostic ZIP contains logs and settings with secrets redacted (automated scan: 0 secrets); the database integrity check reports and repairs or explains; the crash-report dialog sends nothing without consent (NFR-PRIV-03).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** TC-01033 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-285 — Help

- **Statement:** The download module shall provide these capabilities of "Help" in C7 Statistics, logs and diagnostics: Help; Watch Tutorial; Scheduler not working; Fix background downloading issue.
- **Priority:** P1 · **Rows:** 4 · **Release:** held pending DT-002 (D-079) (4)
- **Source row IDs:** ODM-0484, ODM-0486, ODM-0487, ODM-0488
- **Acceptance criteria:**
  - Help, the tutorial link and the 'scheduler not working' and 'fix background downloading' pages open offline in Arabic and English and lead to the readiness check.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0484, ODM-0486, ODM-0487, ODM-0488 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01034 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-286 — Userscripts

- **Statement:** The download module shall provide these capabilities of "Userscripts" in C7 Statistics, logs and diagnostics: Search; Delete; Filter; Settings; Newer logs; Older logs.
- **Priority:** P1 · **Rows:** 6 · **Release:** held pending DT-002 (D-079) (6)
- **Source row IDs:** ODM-0764, ODM-0765, ODM-0766, ODM-0767, ODM-0768, ODM-0769
- **Acceptance criteria:**
  - Userscript logs can be searched, filtered, deleted and paged (newer/older); settings for script logging apply.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0764, ODM-0765, ODM-0766, ODM-0767, ODM-0768, ODM-0769 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01035 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-287 — Properties

- **Statement:** The download module shall provide these capabilities of "Properties" in C7 Statistics, logs and diagnostics: Name; Download page; Download link; Wifi only; Size; Date added; Active time; Date completed; Additional information.
- **Priority:** P1 · **Rows:** 9 · **Release:** held pending DT-002 (D-079) (9)
- **Source row IDs:** ODM-0926, ODM-0927, ODM-0928, ODM-0930, ODM-0932, ODM-0935, ODM-0936, ODM-0937, ODM-0938
- **Acceptance criteria:**
  - The details rows (name, download page, link, Wi-Fi only, size, dates added and completed, active time, additional information) equal the engine's record.
  - Universal criteria U1, U2 and U3 apply.
  - Held rows (D-079): ODM-0926, ODM-0927, ODM-0928, ODM-0930, ODM-0932, ODM-0935, ODM-0936, ODM-0937, ODM-0938 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01036 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-288 — Errors

- **Statement:** The download module shall provide these capabilities of "Errors" in C7 Statistics, logs and diagnostics: Connection timeout(seconds). (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 1 · **Release:** held pending DT-002 (D-079) (1)
- **Source row IDs:** ODM-1207 (Correction round 3 (2026-11-18) removed: ODM-1198 — UI copy, not a feature (RT-OBJ-003); ODM-1200 — UI copy, not a feature (RT-OBJ-003); ODM-1202 — UI copy, not a feature (RT-OBJ-003); ODM-1203 — UI copy, not a feature (RT-OBJ-003); ODM-1204 — UI copy, not a feature (RT-OBJ-003); ODM-1205 — UI copy, not a feature (RT-OBJ-003); ODM-1209 — UI copy, not a feature (RT-OBJ-003); ODM-1212 — UI copy, not a feature (RT-OBJ-003); ODM-1215 — UI copy, not a feature (RT-OBJ-003); ODM-1216 — UI copy, not a feature (RT-OBJ-003); ODM-1219 — UI copy, not a feature (RT-OBJ-003); ODM-1220 — UI copy, not a feature (RT-OBJ-003); ODM-1221 — UI copy, not a feature (RT-OBJ-003); ODM-1223 — UI copy, not a feature (RT-OBJ-003); ODM-1225 — UI copy, not a feature (RT-OBJ-003); ODM-1226 — UI copy, not a feature (RT-OBJ-003); ODM-1227 — UI copy, not a feature (RT-OBJ-003); ODM-1228 — UI copy, not a feature (RT-OBJ-003); ODM-1229 — UI copy, not a feature (RT-OBJ-003); ODM-1230 — UI copy, not a feature (RT-OBJ-003); ODM-1231 — UI copy, not a feature (RT-OBJ-003); ODM-1232 — UI copy, not a feature (RT-OBJ-003); ODM-1233 — UI copy, not a feature (RT-OBJ-003); ODM-1234 — UI copy, not a feature (RT-OBJ-003); ODM-1236 — UI copy, not a feature (RT-OBJ-003); ODM-1237 — UI copy, not a feature (RT-OBJ-003); ODM-1238 — UI copy, not a feature (RT-OBJ-003); ODM-1239 — UI copy, not a feature (RT-OBJ-003); ODM-1240 — UI copy, not a feature (RT-OBJ-003); ODM-1241 — UI copy, not a feature (RT-OBJ-003); ODM-1242 — UI copy, not a feature (RT-OBJ-003); ODM-1243 — UI copy, not a feature (RT-OBJ-003); ODM-1244 — UI copy, not a feature (RT-OBJ-003); ODM-1245 — UI copy, not a feature (RT-OBJ-003); ODM-1246 — UI copy, not a feature (RT-OBJ-003); ODM-1248 — UI copy, not a feature (RT-OBJ-003); ODM-1249 — UI copy, not a feature (RT-OBJ-003); ODM-1250 — UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - Each listed error message is produced by its trigger on the rig or device (access denied, forbidden, part not found, auth failed, invalid credentials, timeout, unresolved host, Wi-Fi-only block, stream error, unsupported code, wrong size, invalid type, web page returned, and the rest of the list), shows Arabic and English text and one suggested action, and the suggested action, when taken, leads to the documented next state (one forced-error UI test per message).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Basic data protection.; Safe network connections (TLS).; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
  - [UI copy, RT-OBJ-003] The attached messages ODM-1198, ODM-1200, ODM-1202, ODM-1203, ODM-1204, ODM-1205, ODM-1209, ODM-1212, ODM-1215, ODM-1216, ODM-1219, ODM-1220, ODM-1221, ODM-1223, ODM-1225, ODM-1226, ODM-1227, ODM-1228, ODM-1229, ODM-1230, ODM-1231, ODM-1232, ODM-1233, ODM-1234, ODM-1236, ODM-1237, ODM-1238, ODM-1239, ODM-1240, ODM-1241, ODM-1242, ODM-1243, ODM-1244, ODM-1245, ODM-1246, ODM-1248, ODM-1249, ODM-1250 exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.
  - Held rows (D-079): ODM-1207 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01037 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-289 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C7 Statistics, logs and diagnostics: Per-task statistics tab; Global transfer statistics and charts; Test-connection button; Friendly error messages with fixes; Troubleshooting page; Report problem (failed download); Firebase Cloud Messaging + Installations + DataTransport; Debug settings category (empty). (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 8 · **Release:** R2 (7); held pending DT-002 (D-079) (1)
- **Source row IDs:** C-0412, C-0413, C-0415, C-0423, C-0424, FDM-0039, ODM-1368, TDM-0088 (Correction round 3 (2026-11-18) removed: ODM-1339 — APK evidence annex (RT-OBJ-002))
- **Acceptance criteria:**
  - Per-task statistics and global transfer charts equal the sum of task byte counters; the test-connection button reports reachability and Range support of a URL; friendly error messages and the troubleshooting page give one fix per cause.
  - 'Report problem' sends a report only after the user sees its content and consents (NFR-PRIV-03); Firebase Cloud Messaging / Installations and logcat capture are not included (no third-party SDKs, NFR-PRIV-02): those rows are met by the opt-in report path; the empty Turbo DM debug category is closed after re-check if no behaviour remains.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; Safe network connections (TLS) (see Non_Functional_Requirements.md, NFR-SAF).
  - Held rows (D-079): ODM-1368 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01038 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-290 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 4 P2 capabilities of C7 Statistics, logs and diagnostics listed here, each as described in its baseline row: Connection test; Per-transfer metrics report from a user template; Log marker addon; Debug and dry-run start flags. (Board ruling D-088 (2026-11-18): adds Statistics on past downloads; Show engine config, session and log file locations in settings.) (Board ruling D-091 (2026-11-18): adds Network diagnostics: NAT-type detection by STUN and incoming-port reachability check, each marked as using a third-party service.)
- **Priority:** P2 · **Rows:** 7 · **Release:** R3 (7)
- **Source row IDs:** C-0414, R-0034, X-0010, C-0431, C-0407, S-0027, S-0105 (Board ruling D-088 (2026-11-18): added C-0407, S-0027) (Board ruling D-091 (2026-11-18): added S-0105)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Statistics totals equal the sum of task byte counters exactly; the per-day view matches the event log.
  - Provisional, category level (correction round 1): Exported logs contain no passwords, tokens or cookies (automated scan of the export).
  - Provisional, category level (correction round 1): Every error shown to the user has a plain-language Arabic and English message and a suggested action (NFR-REL-05).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (X-0010) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows C-0407, S-0027 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
  - (Board ruling D-091 (2026-11-18)) Added rows S-0105 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** TC-00473, TC-01030 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Board ruling D-088 (2026-11-18): added TC-01030.

#### FR-372 — Grouped P2 requirements — R4 part

- **Statement:** Grouped P2 requirement: the download module shall provide the 1 P2 capabilities of C7 Statistics, logs and diagnostics listed here, each as described in its baseline row: Plugin-defect status and error reports. (Board ruling D-088 (2026-11-18): adds Request and page dump for diagnostics.)
- **Priority:** P2 · **Rows:** 2 · **Release:** R4 (2) · **Split from:** FR-290 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** C-0429, S-0045 (Board ruling D-088 (2026-11-18): added S-0045)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Statistics totals equal the sum of task byte counters exactly; the per-day view matches the event log.
  - Provisional, category level (correction round 1): Exported logs contain no passwords, tokens or cookies (automated scan of the export).
  - Provisional, category level (correction round 1): Every error shown to the user has a plain-language Arabic and English message and a suggested action (NFR-REL-05).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0045 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** TC-00473 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-291 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 2 P4 capabilities of C7 Statistics, logs and diagnostics listed here, each as described in its baseline row: Console read-out formatting controls; Quiet mode, stderr routing and result-summary format.
- **Priority:** P4 · **Rows:** 2 · **Release:** Unscheduled (2)
- **Source row IDs:** X-0005, X-0006
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Statistics totals equal the sum of task byte counters exactly; the per-day view matches the event log.
  - Provisional, category level (correction round 1): Exported logs contain no passwords, tokens or cookies (automated scan of the export).
  - Provisional, category level (correction round 1): Every error shown to the user has a plain-language Arabic and English message and a suggested action (NFR-REL-05).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C8 Platform integration and accessibility

#### FR-292 — Link handling

- **Statement:** The download module shall provide these capabilities of "Link handling" in C8 Platform integration and accessibility: Link handler in "Complete action using"; Browser registered and removable as system browser; File-type handler for .torrent; Extra scheme handlers: magnet, ftp, sftp.
- **Priority:** P0 · **Rows:** 4 · **Release:** R1a (4)
- **Source row IDs:** C-0436, C-0438, C-0439, C-0440
- **Acceptance criteria:**
  - [C-0436] The app appears in 'complete action using' for http/https links and for the registered file extensions; choosing it opens the add sheet.
  - [C-0438] The built-in browser can be chosen as the system browser and removed again ('disable browser from system').
  - [C-0439, C-0440] .torrent files and magnet links open in the app; ftp:// links open the add sheet when FTP support is present (R2), otherwise they are not claimed.
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00482, TC-01039, TC-01040, TC-01041 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-293 — Intent API

- **Statement:** The download module shall provide these capabilities of "Intent API" in C8 Platform integration and accessibility: Intent: add a download; Intent: target folder; Intent: request headers; Selectable as external downloader; Start-all / pause-all service actions.
- **Priority:** P0 · **Rows:** 5 · **Release:** R1a (5)
- **Source row IDs:** C-0451, C-0452, C-0453, C-0454, C-0459
- **Acceptance criteria:**
  - [C-0451, C-0452, C-0453] Fixture intents with com.dv.get.ACTION_LIST_ADD (several links with name separators), ACTION_LIST_PATH and the HTTP_HEADERS bundle create the same tasks, folder and headers as ADM 14.0.x creates for the same intents (NFR-COMP-07); the user confirms before anything starts (NFR-SAF-04).
  - [C-0454] Media apps that offer 'external downloader' (reference set: at least NewPipe and one browser) list the app and hand over the URL, name and headers.
  - [C-0459] The start-all and pause-all service actions work from an adb shell command and from another app on Android 8+ (foreground start rules respected).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-00486, TC-01042, TC-01043, TC-01044 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-294 — Other P0 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P0 features of this category" in C8 Platform integration and accessibility: Multi-item share (SEND_MULTIPLE); Screen-reader (TalkBack) usability; Battery-saver and battery-optimisation warnings; Large text / OS font scale; Background-survival guidance; In-app updater; Periodic update check with change list; User-initiated data transfer job: stop reasons, user Stop and estimated-bytes updates. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 8 · **Release:** R1a (8)
- **Source row IDs:** C-0447, C-0467, C-0470, C-0468, C-0471, C-0473, C-0475, R-0110 (Correction round 3 (2026-11-18) removed: C-0445 — duplicate, merged into B-0001)
- **Acceptance criteria:**
  - [C-0447] The app accepts SEND and SEND_MULTIPLE with any MIME type and opens the add sheet with every link.
  - [C-0467, C-0468] A TalkBack user completes add, pause, resume, open and delete in Arabic and English without sighted help; at 200% font scale no text is clipped (NFR-A11Y-05, -07).
  - [C-0470, C-0471] When battery saver or battery optimisation is on, the readiness check warns and opens the right system screen; the manufacturer-specific steps shown match the device's maker (S6 set).
  - [C-0473, C-0475] The updater checks only when the user enabled it, shows the change list, installs only APKs signed with the release key and refuses downgrades in 100% of fixture cases.
  - [R-0110] On Android 14+, a user-started download runs as a user-initiated data transfer job with a network constraint; when the system stops it, the stop reason is recorded and shown, the user's Stop action works from the notification, and estimated-bytes updates are sent as the transfer progresses (S7, S8).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - Rows with evidence status likely/unverified (C-0467) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - [C-0473, C-0475] (D-077; RT-OBJ-009 resolution 3) When Android refuses to install an update — for example after Google's developer verification reaches the user's device and the advanced flow is off (07_FEASIBILITY/Distribution_Options.md F7) — the updater detects the refusal, keeps the installed version working, and posts one notification that opens the download page with install help (advanced flow, ADB); no silent failure and no retry loop, in 100% of fixture cases (installer refusal simulated).
  - [C-0473, C-0475] (Board ruling D-093 (2026-11-19)) (BD-06 F-9; RTF-0006 in the D-085 form) Before the installer is opened, the updater compares the signing certificate of the downloaded APK with that of the installed copy and refuses a mismatch with a plain message; the platform signer rule is the second check. No signature check of other apps and no judgement of other software (D-083 (1), D-085). Tested by TC-00567.
- **Test reference:** TC-00490, TC-01045, TC-01046, TC-01047, TC-01048, TC-01049, TC-01102, TC-00567 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01102. (Board ruling D-093 (2026-11-19)): added TC-00567 (NFR-COMP-06 / RTF-0006 case; it already named FR-294).

#### FR-373 — Android TV interface (R4 part, split from FR-294)

- **Statement:** The download module shall provide these capabilities of "Android TV interface (R4 part, split from FR-294)" in C8 Platform integration and accessibility: Android TV (leanback).
- **Priority:** P0 · **Rows:** 1 · **Release:** R4 (1) · **Split from:** FR-294 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** C-0463
- **Acceptance criteria:**
  - [C-0463] On an Android TV device or emulator, the app shows a leanback launcher entry; every R4 TV screen is operable with the D-pad only with visible focus; a link sent from the phone appears in the TV queue (build plan §5.6).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
- **Test reference:** TC-01082 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-295 — Link handling

- **Statement:** The download module shall provide these capabilities of "Link handling" in C8 Platform integration and accessibility: Default BT client and association switches; System download handler / VIEW_DOWNLOADS; Custom deep-link scheme; Web-link intent.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0441, C-0442, C-0443, C-0444
- **Acceptance criteria:**
  - The default BitTorrent client switch, the VIEW_DOWNLOADS handler, a custom deep-link scheme and web-link intents each route to the right screen; the deep-link scheme never starts a download without the user's confirmation (NFR-SAF-04).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01050 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-296 — Intent API

- **Statement:** The download module shall provide these capabilities of "Intent API" in C8 Platform integration and accessibility: Named extras for name, cookies, referer, User-Agent; Multi-file intent keys; Intent behaviour flags; Open-browser intents; Tasker intents with type and background flag.
- **Priority:** P1 · **Rows:** 5 · **Release:** R2 (5)
- **Source row IDs:** C-0455, C-0456, C-0457, C-0458, C-0461
- **Acceptance criteria:**
  - Named extras for name, cookies, referer and user agent, multi-file keys, behaviour flags, open-browser intents and Tasker intents (with background type) produce the documented tasks in fixture calls; intents from other apps always pass the visible-confirmation rule unless the user allowed that caller.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01051 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-297 — Permissions

- **Statement:** The download module shall provide these capabilities of "Permissions" in C8 Platform integration and accessibility: FOREGROUND_SERVICE_MEDIA_PLAYBACK; QUERY_ALL_PACKAGES; PACKAGE_USAGE_STATS; CAMERA; RECORD_AUDIO; ACCESS_FINE_LOCATION; USE_BIOMETRIC / USE_FINGERPRINT; INSTALL_SHORTCUT; c2dm RECEIVE.
- **Status:** EMPTIED in correction round 3 — no prioritised row is left; the number is not reused.
- **Priority:** — · **Rows:** 0 · **Release:** none — FR emptied in Correction round 3 (2026-11-18); kept as a numbered record
- **Source row IDs:** none (was: ODM-1299, ODM-1309, ODM-1310, ODM-1312, ODM-1313, ODM-1314, ODM-1315, ODM-1317, ODM-1318; ODM-1299 APK evidence annex (RT-OBJ-002); ODM-1309 APK evidence annex (RT-OBJ-002); ODM-1310 APK evidence annex (RT-OBJ-002); ODM-1312 APK evidence annex (RT-OBJ-002); ODM-1313 APK evidence annex (RT-OBJ-002); ODM-1314 APK evidence annex (RT-OBJ-002); ODM-1315 APK evidence annex (RT-OBJ-002); ODM-1317 APK evidence annex (RT-OBJ-002); ODM-1318 APK evidence annex (RT-OBJ-002))
- **Acceptance criteria:**
  - Each listed permission is in the approved list only if a scheduled feature needs it, is requested in context with a reason, and its absence leaves other functions working; QUERY_ALL_PACKAGES, PACKAGE_USAGE_STATS, location and c2dm RECEIVE are not requested unless the feature that needs them is approved (manifest diff in CI, NFR-PRIV-06).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection.; Secure credential storage (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** No active test case (correction round 3: dropped TC-01052 (retired or moved)).

#### FR-298 — System download service

- **Statement:** The download module shall provide these capabilities of "System download service" in C8 Platform integration and accessibility: System DownloadManager capability envelope for hand-off decisions; System downloader constraints: metered, roaming, charging, device idle, extra headers; System downloader destination limits and automatic clean-up on Android 10+; System downloader status and reason codes surfaced in our list; Publish finished files through MediaStore.Downloads instead of addCompletedDownload; System recommended size limit over mobile data as an advisory default.
- **Priority:** P1 · **Rows:** 6 · **Release:** R2 (6)
- **Source row IDs:** R-0104, R-0105, R-0106, R-0107, R-0109, R-0108
- **Acceptance criteria:**
  - Hand-off to the system DownloadManager respects its constraints (metered, roaming, destination limits); its status and reason codes are shown in the app; finished files are published through MediaStore; the system's recommended mobile size limit is shown as advice (R-0108).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01053 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-299 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C8 Platform integration and accessibility: Hand-off to another downloader; Chrome OS support; Update channels; 64-bit only build, Android 9+; Android DownloadManager supports only flagged direct HTTP(S) downloads; Optional hardware features; Add to Homescreen; Native ABIs; Multi-process architecture; Background Mobile Data status and shortcut; Foreground-service type declarations (specialUse / dataSync); Service intent actions. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P1 · **Rows:** 12 · **Release:** R2 (7); held pending DT-002 (D-079) (5)
- **Source row IDs:** C-0462, C-0464, C-0474, FDM-0284, ODM-1247, ODM-1319, ODM-1333, ODM-1366, ODM-1367, TDM-0025, X-0009, TDM-0127 (Correction round 3 (2026-11-18) removed: ODM-1340 — APK evidence annex (RT-OBJ-002); ODM-1343 — APK evidence annex (RT-OBJ-002)) (added in Correction round 3 (2026-11-18): TDM-0127)
- **Acceptance criteria:**
  - Hand-off to another downloader passes URL, name and headers; ChromeOS support runs the app in a resizable window; update channels (stable/beta) install only signed builds; the declared foreground-service types match the work done (Android 14+ check); the background mobile-data status and shortcut open the per-app data-saver screen; build-level rows (ABIs, 64-bit, multi-process, receivers) are verified by build inspection.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Basic data protection. (see Non_Functional_Requirements.md, NFR-SAF).
  - [TDM-0127] Documented service intent actions (start, pause, stop) reach the engine only from the app itself or a caller the user approved (NFR-SAF-04).
  - Held rows (D-079): ODM-1247, ODM-1319, ODM-1333, ODM-1366, ODM-1367 rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).
- **Test reference:** TC-01054, TC-01114 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01114.

#### FR-300 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 10 P2 capabilities of C8 Platform integration and accessibility listed here, each as described in its baseline row: Keyboard shortcuts; Wear OS companion; Samsung DeX readiness: resizable windows, runtime configuration changes, no touchscreen requirement; Keep the download process alive across the phone / DeX switch; External monitor / connected-display support with display-change robustness; Multi-instance windows and launching a window on a chosen display; Full keyboard operation: shortcuts, shortcut helper, Tab / arrow focus, Enter / Space activation; Mouse and trackpad support: right-click context menus, hover feedback, pointer icons, wheel scrolling; Cross-app drag and drop of links and files on Android; Large-screen quality tiers as acceptance targets with a reference device set. (Board ruling D-088 (2026-11-18): adds User-remappable keyboard shortcuts with key capture; F-Droid-compatible repository client.)
- **Priority:** P2 · **Rows:** 12 · **Release:** R3 (12)
- **Source row IDs:** C-0469, C-0465, R-0111, R-0112, R-0113, R-0114, R-0115, R-0116, R-0117, R-0118, S-0037, S-0076 (Board ruling D-088 (2026-11-18): added S-0037, S-0076)
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): The intent API accepts the ADM-compatible extras listed in the rows and produces the same task as an in-app add, in 100% of fixture calls.
  - Provisional, category level (correction round 1): The readiness check reports the device's background state correctly on the S6/S8 device set.
  - Provisional, category level (correction round 1): Accessibility and RTL rows pass NFR-A11Y-01..07 and NFR-RTL-01..09 on every screen they touch.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (C-0465) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
  - (Board ruling D-088 (2026-11-18)) Added rows S-0037, S-0076 are covered by the provisional category-level criteria above; row-level criteria are a condition for scheduling (D-083 (2)).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-301 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 2 P4 capabilities of C8 Platform integration and accessibility listed here, each as described in its baseline row: Firewall / security-software guide; Media-library hand-off by tag.
- **Priority:** P4 · **Rows:** 2 · **Release:** Unscheduled (2)
- **Source row IDs:** C-0472, C-0476
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): The intent API accepts the ADM-compatible extras listed in the rows and produces the same task as an in-app add, in 100% of fixture calls.
  - Provisional, category level (correction round 1): The readiness check reports the device's background state correctly on the S6/S8 device set.
  - Provisional, category level (correction round 1): Accessibility and RTL rows pass NFR-A11Y-01..07 and NFR-RTL-01..09 on every screen they touch.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: C9 Monetisation and distribution

#### FR-302 — Distribution

- **Statement:** The download module shall provide these capabilities of "Distribution" in C9 Monetisation and distribution: Separate legacy build line; Store-policy exclusions; Store fallback message. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P0 · **Rows:** 3 · **Release:** R1a (3)
- **Source row IDs:** C-0508, C-0511, C-0514 (Correction round 3 (2026-11-18) removed: C-0505 — not a feature (RT-OBJ-007); C-0510 — not a feature (RT-OBJ-007); C-0515 — excluded (channel: no google play listing, d-077))
- **Acceptance criteria:**
  - [C-0508] (D-077, sponsor 17:46: no Google developer registration) The APK is published on the project's own website and its mirrors (channels per `13_ROADMAP/Release_Strategy.md`) and installs on Android 8–17 with no Google account; an Arabic and English install-help page explains unknown sources, Play Protect prompts and, once Google's verification applies to the device, the advanced flow or ADB, with the warning that a 7-day allowance makes later updates fail (Distribution_Options.md F5, F7). A legacy build line is not created unless the sponsor decides it.
  - [C-0511] Store-policy exclusions are applied only where a store requires them for that channel; a refused site shows a plain-language message.
  - [C-0514] When an update source is unreachable, the app names an alternative official source (website mirror or self-hosted repository); it never points to a Google Play listing (D-077).
  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.
  - (Correction round 3 (2026-11-18)) Criteria reworded from the review C-items or D-077 (old text begins): - [C-0505, C-0508, C-0510] The distribution channels for eac | - [C-0514] When an update source is unreachable, the app nam.
  - (Correction round 3 (2026-11-18)) Criteria removed because every row they named left this FR: - [C-0515] 'Rate this app' opens the listing of the channel .
- **Test reference:** TC-00497, TC-01055, TC-01056, TC-01057, TC-01103 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): dropped TC-01058 (retired or moved); added TC-01103.

#### FR-303 — Distribution

- **Statement:** The download module shall provide these capabilities of "Distribution" in C9 Monetisation and distribution: Off-Play distribution; Open-source licensing; Lite edition; Android edition sharing the desktop engine in one repository.
- **Priority:** P1 · **Rows:** 4 · **Release:** R2 (4)
- **Source row IDs:** C-0506, C-0507, C-0509, X-0025
- **Acceptance criteria:**
  - Off-Play distribution follows the working assumption D-012 (direct APK; channel strategy open until Phase 7); open-source licence notices list every bundled library (licence scan, NFR-COMP-08); a 'lite edition' or shared desktop engine is re-checked before build and closed unless the Phase 10 roadmap schedules it.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01059 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-304 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in C9 Monetisation and distribution: It would really help me to continue development and support of the app if you took a moment to rate it. Thi....
- **Status:** EMPTIED in correction round 3 — no prioritised row is left; the number is not reused.
- **Priority:** — · **Rows:** 0 · **Release:** none — FR emptied in Correction round 3 (2026-11-18); kept as a numbered record
- **Source row IDs:** none (was: ODM-1290; ODM-1290 UI copy, not a feature (RT-OBJ-003))
- **Acceptance criteria:**
  - The project-support message (1DM+ string) contains no payment or donation flow in this scope; if kept, it links only to the project's help page (payment is OUT OF CURRENT SCOPE).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** No active test case (correction round 3: dropped TC-01060 (retired or moved)).



#### FR-386 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 1 P2 capability of C9 Monetisation and distribution listed here, each as described in its baseline row: Release ships a dependency inventory, licence texts and SPDX SBOM.
- **Priority:** P2 · **Rows:** 1 · **Release:** R3 (1) · **New:** Board ruling D-088 (2026-11-18) (no FR of this category had this priority and release)
- **Source row IDs:** S-0031
- **Acceptance criteria:**
  - Provisional, category level: each listed capability behaves as its baseline description says on one scripted case; row-level criteria are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1; D-083 (2)).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).
### Category: NEW: Content detection and file identification

#### FR-305 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in NEW: Content detection and file identification: Layered detection order: magic first, then file name, then declared type; Detect an HTML or XML page delivered in place of the expected file; Post-download structure validation (ZIP directory, MP4 moov, PDF trailer).
- **Priority:** P1 · **Rows:** 3 · **Release:** R2 (3)
- **Source row IDs:** R-0083, R-0087, R-0101
- **Acceptance criteria:**
  - Content detection checks magic bytes before extension and MIME type and labels the content-detection corpus (FMT registry) at the rate fixed in Phase 10; an HTML or XML page delivered instead of a file is flagged in 100% of fixtures (captive-portal rule, spike X5); post-download structure validation of ZIP, PDF and media containers detects truncated files.
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility.; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (R-0101) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** TC-00500 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-306 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 19 P2 capabilities of NEW: Content detection and file identification listed here, each as described in its baseline row: Adjust extension from the declared content type; Magic-byte rule engine (offset / type / test, nested and indirect rules); Container-aware detection (look inside ZIP and OLE2 containers); User-defined file types (custom signature and glob definitions); Browser-grade MIME sniffing on the first 1445 bytes; Font file signatures (TTF, OTF, TTC, WOFF, WOFF2, EOT); Archive signatures (GZIP, ZIP, RAR 4.x); Container sniffing algorithms for MP4, WebM and MP3 plus image / audio tables; HDF5 signature at offsets 0, 512, 1024, 2048 ...; Parquet detection and remote footer peek by Range request; NetCDF classic and other scientific containers (FITS, MAT, NPY); 3D model formats (GLB / glTF, STL, OBJ, FBX, PLY, 3MF); Database files (SQLite and others); E-book containers (EPUB, MOBI / AZW, FB2, DjVu, CBZ); Office and document families (OOXML, ODF, OLE2, PDF, RTF); Executable and package types (ELF, PE, Mach-O, DEX, APK / AAB / XAPK, scripts); Text, source-code and subtitle identification (BOM, charset, shebang, WEBVTT header); Specialised technical formats (disk images, firmware, GIS, CAD) through rule packs; Identification from embedded metadata (EXIF, ID3, PDF info, container tags).
- **Priority:** P2 · **Rows:** 19 · **Release:** R3 (19)
- **Source row IDs:** R-0018, R-0082, R-0084, R-0085, R-0086, R-0088, R-0089, R-0090, R-0091, R-0092, R-0093, R-0094, R-0095, R-0096, R-0097, R-0098, R-0099, R-0100, R-0102
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Detection results equal the labels of the reference corpus (built from the FMT- registry in Phase 10) at the rate fixed in Phase 10; a page delivered instead of the expected file is flagged in 100% of fixture cases.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Rows with evidence status likely/unverified (R-0093, R-0094, R-0095, R-0096, R-0097, R-0098, R-0099, R-0100, R-0102) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: NEW: Enterprise and managed-device transfer

#### FR-307 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 6 P4 capabilities of NEW: Enterprise and managed-device transfer listed here, each as described in its baseline row: OS-level managed transfer service model (jobs that outlive the app, upload-reply jobs); Managed configurations: administrator-set download policies; Feedback to the management console through keyed app states; Proprietary UDP-based high-speed transfer (Aspera FASP, Signiant); Open UDP-based bulk transfer protocols (UDT and successors); LAN peer caching of already-downloaded content.
- **Priority:** P4 · **Rows:** 6 · **Release:** Unscheduled (6)
- **Source row IDs:** R-0119, R-0120, R-0121, R-0122, R-0123, R-0124
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Managed-configuration keys are honoured on a test device-policy controller.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
  - Rows with evidence status likely/unverified (R-0122, R-0123) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: NEW: Research, education and open-data sources

#### FR-308 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 16 P2 capabilities of NEW: Research, education and open-data sources listed here, each as described in its baseline row: arXiv API search and PDF fetch with pacing; Zenodo records API with rate-limit handling and MD5 checksums; Zenodo OAI-PMH endpoint with DCAT distribution links; Legal open-access copy lookup by DOI (Unpaywall API); Hugging Face Hub repository download with file patterns, revision pinning and dry run; Kaggle API dataset and competition download with token; GitHub Releases API: list assets, direct asset download, published SHA-256 digest; PyPI JSON API file list with digests and yanked flag; Internet Archive item metadata API with per-file checksums; Internet Archive download by item and file name with alternative servers; OAI-PMH harvesting of repository metadata; DOI resolution with content negotiation for metadata; Course-material download from learning platforms through their official interfaces; Open-data portal client (dataset search and resource download); Forum thread attachment harvest through official forum APIs. (Board ruling D-088 (2026-11-18): removes OPDS 1.2 catalogue client with acquisition-type filtering [R-0078, moved to FR-385 (P2 → P1; tier T4 → T1)].)
- **Priority:** P2 · **Rows:** 15 · **Release:** R4 (15)
- **Source row IDs:** R-0065, R-0066, R-0068, R-0070, R-0071, R-0073, R-0074, R-0075, R-0076, R-0077, R-0067, R-0069, R-0079, R-0080, R-0081 (Board ruling D-088 (2026-11-18): removed R-0078 — moved to FR-385 (P2 → P1; tier T4 → T1))
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each listed source type works against its public reference endpoint (or a recorded fixture) and the downloaded files match published checksums where given.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
  - Rows with evidence status likely/unverified (R-0070, R-0073, R-0077, R-0079, R-0080, R-0081) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-309 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 1 P4 capabilities of NEW: Research, education and open-data sources listed here, each as described in its baseline row: Chunk-deduplicated transfer (Xet storage) for model and dataset files.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** R-0072
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Each listed source type works against its public reference endpoint (or a recorded fixture) and the downloaded files match published checksums where given.
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).



#### FR-385 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in NEW: Research, education and open-data sources: OPDS 1.2 catalogue client with acquisition-type filtering.
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1) · **New:** Board ruling D-088 (2026-11-18) (no FR of this category had this priority and release)
- **Source row IDs:** R-0078
- **Acceptance criteria:**
  - [R-0078] (Board ruling D-088 (2026-11-18)) An OPDS 1.2 catalogue is browsed and searched; acquisition links are filtered by type (open access, borrow, buy shown but not followed); a chosen open-access book downloads with its title as file name.
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01137 (`Test_Case_Inventory_staging.csv`)
### Category: NEW: Transfer modes and resumable upload

#### FR-310 — Other P1 features of this category

- **Statement:** The download module shall provide these capabilities of "Other P1 features of this category" in NEW: Transfer modes and resumable upload: Transfer mode as a task attribute: direct download, remote transfer, synchronisation, server-side transfer.
- **Priority:** P1 · **Rows:** 1 · **Release:** R4 (1)
- **Source row IDs:** R-0057
- **Acceptance criteria:**
  - Each task records its transfer mode (direct, proxy, mirror, torrent, …) and the mode shown in details equals the transport actually used (capture).
  - Universal criteria U1, U2 and U3 apply.
- **Test reference:** TC-01061 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-311 — Grouped P2 requirements

- **Statement:** Grouped P2 requirement: the download module shall provide the 7 P2 capabilities of NEW: Transfer modes and resumable upload listed here, each as described in its baseline row: Server-side copy / move inside one cloud remote; Cloud-to-cloud transfer relayed through the device as a stream; Sync safety options: immutable files and backup directory for overwritten items; S3 multipart upload with resume by listing parts; Google resumable upload session; tus 1.0.0 resumable upload client; tus extensions: creation, expiration, checksum, termination, concatenation.
- **Priority:** P2 · **Rows:** 7 · **Release:** R4 (7)
- **Source row IDs:** R-0058, R-0059, R-0060, R-0063, R-0064, R-0061, R-0062
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Resumable uploads resume after process death with the server-side offset equal to the client offset (tus reference server).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U1, U2 and U3 apply.
  - Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification. (see Non_Functional_Requirements.md, NFR-SAF).
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-312 — Grouped P4 requirements

- **Statement:** Grouped P4 requirement: the download module shall provide the 1 P4 capabilities of NEW: Transfer modes and resumable upload listed here, each as described in its baseline row: FXP: direct server-to-server FTP transfer.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** R-0038
- **Acceptance criteria:**
  - Provisional, category level (correction round 1): Resumable uploads resume after process death with the server-side offset equal to the client offset (tus reference server).
  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


### Category: Innovations (P3 differentiators and P4 experimental ideas)

#### FR-313 — Commit card: cost, time and risk before download (N-013)

- **Statement:** The download module shall provide Commit card: cost, time and risk before download: Before any download starts, one card shows the size, the approximate cost in riyals from your bundle, its share of what is left, the expected time at your real measured speed and whether the server supports resume. From it you choose: now, in the cheapest window, or a smaller variant.
- **Priority:** P3 · **Rows:** 1 · **Release:** R2 (1) — roadmap sub-release R2a; GIP C-5 applied by Board ruling D-084 (2026-11-18) (3) after the roadmap check (Development_Roadmap §3.3); was R5. Ships with a user-entered tariff only; the tariff pack N-109 (FR-381), ledger N-015 and planner N-016 stay R5, so "from the tariff they entered or N-109" below means the entered tariff until R5
- **Source row IDs:** N-013
- **Acceptance criteria:**
  - Before any download larger than the user threshold, one card shows size, estimated cost in the user's currency (from the tariff they entered or N-109), share of remaining bundle and estimated time at the measured speed; choices: now, cheapest window, smaller variant.
  - Cost estimate within ±10% of the user-entered tariff calculation on 100% of fixture cases (build plan §5.7 example metric).
  - The card can be switched off; with it off, no extra tap is added.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-314 — Use-it-before-it-expires planner (N-016)

- **Statement:** The download module shall provide Use-it-before-it-expires planner: When a bundle is about to expire with data that would be lost, the app proposes items from the wish list and deferred queue that fit the remaining allowance, and starts them on one approval.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-016
- **Acceptance criteria:**
  - When a bundle with remaining balance nears expiry, the planner proposes queued items whose total size fits the balance; one approval starts them.
  - Proposed total never exceeds the remaining balance minus the safety margin the user set.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-315 — Bundle ledger with expiry and voucher types (N-015)

- **Statement:** The download module shall provide Bundle ledger with expiry and voucher types: The user records the bundle: size and expiry date per SIM or network, or a Wi-Fi voucher sold by time or by megabytes. The app shows the remainder live, applies soft and hard limits and counts every protocol in one ledger.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-015
- **Acceptance criteria:**
  - The user records bundles with size, price and expiry per SIM; the ledger subtracts measured bytes (PS-15 tolerance) and shows the remaining balance and expiry.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-316 — Visit mode: fill a limited-time connection (N-021)

- **Statement:** The download module shall provide Visit mode: fill a limited-time connection: On joining a good but temporary network (a friend's house, a café, a timed voucher) the app asks how long you will stay, then picks from the queue what can really finish in that time at the measured speed, ordered by importance, and does not start what cannot finish.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-021
- **Acceptance criteria:**
  - The user enters how long the connection lasts; only tasks predicted to finish in that time start, ordered by importance; no task is started that the prediction says cannot finish.
  - Prediction error is reported after each visit (predicted vs actual completed bytes).
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-317 — Link-expiry clock and expiry-aware queue (N-001)

- **Statement:** The download module shall provide Link-expiry clock and expiry-aware queue: Reads the expiry time of a link when it is visible in the URL or response headers (signed-URL expiry parameters, dated tokens), shows a countdown per download, orders the queue so the soonest-expiring link goes first, and warns when the link will die before the file can finish at the measured speed.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-001
- **Acceptance criteria:**
  - For links whose expiry is visible in the URL or headers, a countdown is shown; the queue orders the soonest-expiring first; a warning appears before start when the link will expire before completion at the measured speed.
  - Links without visible expiry are labelled "expiry unknown", never guessed silently.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-318 — Self-healing block ledger for power cuts (N-004)

- **Statement:** The download module shall provide Self-healing block ledger for power cuts: The app computes a checksum for every block as it arrives and stores it in a durable journal. After a power cut or kill it re-checks only the last unconfirmed blocks and re-fetches just the damaged ones. The same ledger later reveals corruption caused by a bad SD card.
- **Priority:** P3 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-004
- **Acceptance criteria:**
  - After a power cut (S2 device part), only the unverified tail is re-checked and re-fetched; SHA-256 match in 100% of the 50 power-cut cycles of S2.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** TC-00609 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-319 — Survival self-test and kill forensics (N-008)

- **Statement:** The download module shall provide Survival self-test and kill forensics: An automated test runs a small dummy transfer with the screen off and checks that the app survived; it then reads the system's recorded reason for the last process death and explains it in Arabic with the exact step needed on this phone brand.
- **Priority:** P1 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-008
- **Acceptance criteria:**
  - The self-test runs a short screen-off transfer and reports pass/fail for this phone; when the system stops the app, the next launch explains the cause in Arabic and the step to fix it (UIDT stop reasons, R-0110).
  - On the S6 manufacturer set, the reported cause matches the stop reason recorded by the system in 100% of induced stops.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - (GIP C-1, C-13) Priority P1 (prior art: DontKillMyApp benchmark); no longer a signature idea.
- **Test reference:** TC-00610 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-320 — Decision trace: a 'why?' on everything (N-087)

- **Statement:** The download module shall provide Decision trace: a 'why?' on everything: Every state and every automatic decision has a 'why?' button: why this download is waiting (for the night bundle, saving so many riyals), why only two connections, why it stopped. Every setting explains its effect on data and battery in one sentence.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-087
- **Acceptance criteria:**
  - Every waiting state and every automatic decision has a one-tap "why?" explanation naming the rule and its effect; 100% of task states in the state machine have a why-text in Arabic and English.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-321 — Built-in offline sharing with resume and verification (N-028)

- **Statement:** The download module shall provide Built-in offline sharing with resume and verification: Finished files are shared with a nearby phone over a direct link and a QR code. The receiver needs only a browser, the transfer resumes after interruption and is verified by hash, and a 'shelf' lets the friend browse what is offered.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-028
- **Acceptance criteria:**
  - A finished file is sent to a nearby phone by QR pairing; the receiver needs only a browser; transfer resumes after interruption and is verified by SHA-256 on 100% of test transfers.
  - Location / nearby-devices permission is requested only when sharing starts, with the reason (decision recorded in the PRD open items).
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-322 — Sneakernet shopping list (N-029)

- **Statement:** The download module shall provide Sneakernet shopping list: The user exports the queue as a small 'shopping list' file. A friend or a shop with better internet fetches it with the same app, or from any computer using an attached page, the files come back on a card or flash drive, and the app imports them, verifies hashes, files them in place and closes the requests.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-029
- **Acceptance criteria:**
  - A small request file is exported; returned files on removable storage are imported, verified against the requested size/hash where known, and the requests closed; 0 mobile bytes used by the import.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-323 — Offline app and engine updates phone to phone (N-106)

- **Statement:** The download module shall provide Offline app and engine updates phone to phone: The user passes the app package and its resolver and rule packs to a friend's phone locally; the receiving phone verifies the signature and that the version is not older before accepting.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-106
- **Acceptance criteria:**
  - An app or engine update received from another phone installs only if the signature matches the release key and the version is newer (N-111); downgrades and foreign signatures are refused in 100% of fixture cases.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - (GIP C-9, C-16) Works with no Google account and no Play metadata on either phone; once Google's developer verification applies to the receiving phone it needs the advanced flow or ADB to install (D-077), and the app says so before the transfer starts. Alternatives on record: F-Droid nearby swap and USB/SD repository mirrors; the claimed novelty is app plus engine and rule packs, no-downgrade, without Play or the F-Droid client.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-324 — Genuine-copy verifier (N-111)

- **Statement:** The download module shall provide Genuine-copy verifier: The app shows its signing fingerprint as a QR code and inspects any APK of the app received from a friend, confirming before installation that it comes from the same publisher and is not a clone. Scope (Board ruling D-083 (1)): only the hash and the signing certificate of copies of this app are checked (§24 file integrity verification); judging whether any other software is malicious or safe is DEFERRED (§25).
- **Priority:** P1 · **Rows:** 1 · **Release:** R2 (1) · GIP C-2 applied in the narrow form of D-083 (1) (sync pass, 2026-11-18 evening; was P3, R5)
- **Source row IDs:** N-111
- **Acceptance criteria:**
  - The genuine-copy check compares the signing certificate and the SHA-256 of an APK of this app with the published release-key fingerprint and SHA-256 and reports pass/fail offline, with the reason; an altered copy and a copy signed with another key fail in 100% of fixture cases.
  - It shows no verdict on whether any other app or file is malicious or safe (D-083 (1); supply-chain and malware defence DEFERRED, §25).
  - Universal criteria U2 and U3 apply.
  - (GIP C-9) The check works with no Google account and no Play metadata (the existing offline-verification route is Play-only, W-08). Review C-9 closed by D-083 (1).
- **Test reference:** TC-01117 (`Test_Case_Inventory_staging.csv`, sync pass).

#### FR-325 — Provenance record for every file (N-061)

- **Statement:** The download module shall provide Provenance record for every file: Every file has a 'birth certificate': source page, redirect chain, server certificate fingerprint, download time and network, hash and verification result. It shows on one tap, can be exported, and travels with the file in offline sharing so the receiver knows where it came from.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1)
- **Source row IDs:** N-061
- **Acceptance criteria:**
  - Every finished file has a provenance record: source URL, redirects, time, hash and verification result; the record travels with the file on share (sidecar or metadata) and is readable on the receiving phone.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-326 — Family profiles with an approval queue (N-064)

- **Statement:** The download module shall provide Family profiles with an approval queue: A child profile that the child can see: allowed sources and file types, a data allowance, and requests that wait for a parent's approval by PIN or from the parent's phone on the local network. No hidden monitoring.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5+ (1)
- **Source row IDs:** N-064
- **Acceptance criteria:**
  - A child profile has visible allowed sources and a data quota; requests outside them wait for the parent's approval; the UI never presents it as a security barrier.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - (GIP C-4, C-13) No longer a signature idea; priority unchanged.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-327 — Verified resume by overlap and sampling (N-003)

- **Statement:** The download module shall provide Verified resume by overlap and sampling: Before resuming after a long gap, a link change or a changed validator, the app re-fetches a few overlapping kilobytes plus small random samples and compares them with local data. A match lets it continue instead of restarting; a mismatch is explained with options.
- **Priority:** P1 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-003
- **Acceptance criteria:**
  - On resume, an overlap of already-written bytes is re-fetched and compared; a mismatch triggers restart of that segment only; detection in 100% of rig cases where the server file changed.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - (GIP C-1) Priority P1 (prior art: Wget2 issue #580 overlap proposal). Per-idea criterion (GIP §5 field 10): Changed server file detected in 100% of rig cases (FR-327); unchanged file resumes with ≤64 KB overlap plus ≤8 samples of 4 KB; mismatch restarts only the affected segment; UI states that sampling is not proof
- **Test reference:** TC-00611 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-328 — Trickle mode for very slow links (N-006)

- **Statement:** The download module shall provide Trickle mode for very slow links: A dedicated profile for very low speeds: one connection, long timeouts, small range requests, no speculative parts, and progress saved after every small piece. It switches on by itself when measured speed falls below a threshold.
- **Priority:** P1 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-006
- **Acceptance criteria:**
  - Trickle mode completes a 100 MB file over the 1 Mbps / 5% loss rig profile without user action; completion time is reported against PS-02.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - (GIP C-1) Priority P1 (prior art: Chunk, open-source tool for slow servers).
- **Test reference:** TC-00612 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-329 — Arabic-first interface engineering (N-084)

- **Statement:** The download module shall provide Arabic-first interface engineering: An interface designed in Arabic and then translated, not the reverse: correct mirroring, direction isolation for links, filenames and paths inside Arabic sentences, a choice of digit style, the six plural forms, Arabic sorting and search, and line-height testing on Android 16.
- **Priority:** P3 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-084
- **Acceptance criteria:**
  - Arabic is a launch language with full coverage (0 untranslated strings in release builds), RTL acceptance NFR-RTL-01..09 met on every screen.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-062 display part] (GIP C-3) File names always show their true final extension, and right-to-left override and other bidi control characters in names are isolated so they cannot reorder the extension or the sentence around it, in 100% of the fixture names.
- **Test reference:** TC-00613, TC-01107 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests). Correction round 3 (2026-11-18): added TC-01107.

#### FR-330 — Screen-reader-complete experience (N-085)

- **Statement:** The download module shall provide Screen-reader-complete experience: Every control is labelled, progress is announced at milestones the user chooses rather than every percent, results are spoken and signalled by vibration, nothing is conveyed by colour alone, and layouts hold at 200% font size.
- **Priority:** P3 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-085
- **Acceptance criteria:**
  - A manual TalkBack pass in Arabic and English on every screen per release finds 0 blocking issues (NFR-A11Y-07).
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** TC-00614 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-331 — Simple and expert modes with bundled searchable Arabic help (N-086)

- **Statement:** The download module shall provide Simple and expert modes with bundled searchable Arabic help: Simple mode is the default with few choices; expert mode opens on request. Arabic help ships inside the app, works offline, is searchable, and opens from an error directly at the relevant paragraph.
- **Priority:** P3 · **Rows:** 1 · **Release:** R1a (1)
- **Source row IDs:** N-086
- **Acceptance criteria:**
  - Simple mode is the default; it exposes only the actions listed for simple mode in the UI/UX Specification; expert settings are one switch away; Arabic help is bundled and searchable offline.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** TC-00615 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-332 — Re-capture recipe for expired links (N-002)

- **Statement:** The download module shall provide Re-capture recipe for expired links: At first capture the app stores a recipe: the origin page and the steps that led to the download link. When the link expires it replays the recipe in the built-in web view, calls the user only for a captcha or login, then proves the file is the same by an overlap comparison before continuing.
- **Priority:** P3 · **Rows:** 1 · **Release:** R2 (1)
- **Source row IDs:** N-002
- **Acceptance criteria:**
  - When a link expires (403/410/expired signature), the stored origin page is reopened in the built-in browser; the user is called only for captcha or login; the new link is accepted only after the overlap check of N-003.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** TC-00616 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-333 — Voucher and captive-network guard (N-007)

- **Statement:** The download module shall provide Voucher and captive-network guard: Uses the system signal that the network sits behind a sign-in page to pause everything, open the sign-in page for the user and resume by itself after sign-in. It also notices a voucher running out mid-download, so an HTML page is never saved in place of the file.
- **Priority:** P3 · **Rows:** 1 · **Release:** R2 (1)
- **Source row IDs:** N-007
- **Acceptance criteria:**
  - A captive portal or voucher login page returned in place of the file is detected (HTML-instead-of-file check, R-0087) in 100% of fixture cases; the task pauses, no bytes are written to the file, and the user is told why.
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - (GIP C-4, C-13) Signature idea. Per-idea criterion (GIP §5 field 10): Portal or voucher page in place of file detected in 100% of fixtures; 0 HTML bytes written to the target file; sign-in page opened in one tap; auto-resume within 30 s of validated network (FR-333)
- **Test reference:** TC-00617 (`Test_Case_Inventory_staging.csv`, re-aligned after correction round 1: each cited case tests one of the criteria above, or universal criteria U1/U4 for the ADM-parity case; the case notes name the criterion it tests).

#### FR-334 — Grouped P3 innovations: 01 Reliability & recovery

- **Statement:** Grouped P3 innovation requirement for angle "01 Reliability & recovery": the module shall provide each listed innovation as described in innovations.csv: Outage pattern learner; Background time meter and host hand-over; Usable-early download order; Adopt orphaned partial files; Live relocation when storage fails.
- **Priority:** P3 · **Rows:** 4 · **Release:** R5+ (4)
- **Source row IDs:** N-005, N-010, N-011, N-012
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-005] (GIP C-8, §5 field 10) After 14 days of history, predicted outage hours match actual in ≥70% of hours on field logs; checkpoint interval halves in the hour before a predicted cut; feature can be switched off
  - [N-010] (GIP C-8, §5 field 10) For ZIP, MP4 (moov) and PDF fixtures, the index region is fetched first in 100% of cases; a 50%-complete MP4 plays its first half; completed ZIP entries extract before the download ends
  - [N-011] (GIP C-8, §5 field 10) Partial files from the system browser and two other apps are adopted when they match (overlap check) in 100% of fixtures and refused when they differ; 0 bytes re-fetched for the adopted prefix
  - [N-012] (GIP C-8, §5 field 10) On SD removal or full storage mid-download: safe pause in 100% of fixtures, no corrupted bytes, relocation with ledger and resume with 0 re-fetched completed blocks
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-374 — Grouped P3 innovations: 01 Reliability & recovery — R5 part

- **Statement:** Grouped P3 innovation requirement for angle "01 Reliability & recovery": Background time meter and host hand-over.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1) · **Split from:** FR-334 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-009
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-335 — Grouped P3 innovations: 02 Data cost & weak networks

- **Statement:** Grouped P3 innovation requirement for angle "02 Data cost & weak networks": the module shall provide each listed innovation as described in innovations.csv: Spend history by file, site and day; Tariff windows with their own price; Deadline planner; Pre-download duplicate guard by digest and fingerprint; Remote archive file picker on the phone; Variant advisor with cost labels across file types; Torrent upload inside the data budget; Link inbox with zero-cost triage. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P3 · **Rows:** 8 · **Release:** R5 (8)
- **Source row IDs:** N-014, N-018, N-019, N-024, N-025, N-027, N-030, N-033 (Correction round 3 (2026-11-18) removed: N-022 — moved to FR-382 (P3, R2))
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-014] (GIP C-8, §5 field 10) Per-file/site/day totals equal ledger sums exactly; bytes spent on re-downloads shown separately; export to CSV in ≤5 s for 10,000 entries
  - [N-018] (GIP C-8, §5 field 10) Named windows with price drive the commit card and queue: tasks assigned to a window start within 2 min of window opening on 10 consecutive test days (exact alarm granted); price shown per window on the card
  - [N-019] (GIP C-8, §5 field 10) Plan for a deadline shown with cost; warning issued when predicted completion passes the deadline, at least 1 h before it, in 100% of rig scenarios
  - [N-024] (GIP C-8, §5 field 10) Same content under a new link detected before payload download in 100% of fixtures with announced digest; head-fingerprint matches confirmed by user; probe cost ≤1 MB
  - [N-025] (GIP C-8, §5 field 10) Remote ZIP listing shown after fetching ≤ central directory + 64 KB; selected single entry fetched with ≤ entry size + 1% overhead; falls back with a message when the server has no range support
  - [N-027] (GIP C-8, §5 field 10) Every variant listed with size and cost; for the media fixture set the cheapest variant that meets the user's minimum quality is pre-selected in 100% of cases
  - [N-030] (GIP C-8, §5 field 10) Upload bytes deducted from the same bundle ledger exactly; seeding stops within 1 MB of the byte limit on rig runs
  - [N-033] (GIP C-8, §5 field 10) Captured links spend 0 payload bytes until released; batch size probe under policy (e.g. Wi-Fi only) costs ≤2 KB per link; total cost shown before release
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-382 — Waste meter and true on-wire cost (N-022)

- **Statement:** The download module shall provide Waste meter and true on-wire cost: it shows how many bytes were paid for twice (restarts, failed resumes) and how far real consumption exceeded the file size, per download and per month.
- **Priority:** P3 · **Rows:** 1 · **Release:** R2 (1) · **Split from:** FR-335 (correction round 3, GIP C-13/C-14)
- **Source row IDs:** N-022
- **Acceptance criteria:**
  - (GIP §5 field 10) Waste ratio (bytes paid ÷ file size) shown per download and per month; bytes re-fetched after failed resumes counted exactly on rig runs; label says counters are the app's own
  - Signature idea (GIP C-13); reads the crash-consistent byte ledger committed in R1 (X-7, OD-1 approved by the sponsor in D-078).
  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** TC-01106 (`Test_Case_Inventory_staging.csv`, added in correction round 3).

#### FR-375 — Grouped P3 innovations: 02 Data cost & weak networks — R5+ part

- **Statement:** Grouped P3 innovation requirement for angle "02 Data cost & weak networks": Balance from a pasted or shared operator message; Learned speed map; Archive-aware delta without server support; Streaming extraction on low-storage phones; Polite mode driven by latency; Network cost labels without mandatory location.
- **Priority:** P3 · **Rows:** 6 · **Release:** R5+ (6) · **Split from:** FR-335 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-017, N-020, N-023, N-026, N-031, N-034
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-017] (GIP C-8, §5 field 10) For each operator message format in the client-supplied fixture set, remaining data and expiry parsed correctly in ≥95% of samples; unknown formats ask the user, never guess
  - [N-020] (GIP C-8, §5 field 10) Speed map built from ≥7 days of history; time estimates using it have lower median absolute error than plain current-speed estimates on recorded field traces
  - [N-023] (GIP C-8, §5 field 10) For a ZIP/APK fixture pair differing in 10% of entries, bytes fetched ≤ changed entries + central directory + 5%; rebuilt file hash equals the new remote file
  - [N-026] (GIP C-8, §5 field 10) Peak storage used ≤ extracted size + 10% for ZIP fixtures; resume after kill restarts from the last completed entry; solid RAR/7z refused with explanation
  - [N-031] (GIP C-8, §5 field 10) When rig latency rises by ≥100 ms above baseline, the app lowers its rate within 10 s and restores within 60 s after latency returns
  - [N-034] (GIP C-8, §5 field 10) New network prompts a label within 10 s of connecting; rules by label apply in 100% of rig runs; app fully usable with location permission denied
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-336 — Grouped P4 innovations: 02 Data cost & weak networks

- **Statement:** Grouped P4 innovation requirement for angle "02 Data cost & weak networks": the module shall provide each listed innovation as described in innovations.csv: Nearby library check before spending data.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** N-032
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-337 — Grouped P3 innovations: 03 Intelligence (on-device)

- **Statement:** Grouped P3 innovation requirement for angle "03 Intelligence (on-device)": the module shall provide each listed innovation as described in innovations.csv: Natural-language rules in Arabic and English; 'What is this file?' card; Failure-risk forecast; Fix memory per host; Learned filing and naming that keeps Arabic names; Standards-based mirror finder; 'Why is it slow?' bottleneck explainer; Real-link finder on download pages; Paste-anything harvester with gap detection; Multi-volume archive doctor.
- **Priority:** P3 · **Rows:** 9 · **Release:** R5+ (9)
- **Source row IDs:** N-035, N-036, N-037, N-039, N-040, N-041, N-042, N-043, N-044
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-035] (GIP C-8, §5 field 10) For a 100-sentence Arabic/English test set, ≥90% become the intended rule; every rule shown as an editable structured rule before enabling
  - [N-036] (GIP C-8, §5 field 10) Card shown for ≤64 KB fetched; true type matches the content in 100% of the type fixtures
  - [N-037] (GIP C-8, §5 field 10) On recorded history, forecasts above 70% failure risk are followed by actual failure in ≥60% of cases (calibration report); an alternative is proposed for every high-risk forecast
  - [N-039] (GIP C-8, §5 field 10) Arabic file names preserved byte-for-byte in 100% of fixtures; suggestions accepted ≥50% of the time after 50 user moves (beta measure)
  - [N-040] (GIP C-8, §5 field 10) Failover to a verified mirror within 30 s of primary failure on rig; no mirror used without a content check; no content search or indexing
  - [N-041] (GIP C-8, §5 field 10) For each rig bottleneck (server cap, line, Wi-Fi signal, thermal, own rule) the explainer names the right one in ≥90% of runs
  - [N-042] (GIP C-8, §5 field 10) On a 30-page fixture set of download pages, the top-ranked link is the real file link in ≥85% of pages
  - [N-043] (GIP C-8, §5 field 10) All links extracted from mixed text fixtures (100%); numbered series grouped and missing parts flagged in 100% of fixtures; total cost shown before start
  - [N-044] (GIP C-8, §5 field 10) Missing or damaged volume identified in 100% of fixture sets; only that volume (or its damaged blocks where a ledger exists) re-fetched
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-376 — Grouped P3 innovations: 03 Intelligence (on-device) — R5 part

- **Statement:** Grouped P3 innovation requirement for angle "03 Intelligence (on-device)": Fix memory per host.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1) · **Split from:** FR-337 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-038
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-338 — Grouped P3 innovations: 04 Universality & plugins

- **Statement:** Grouped P3 innovation requirement for angle "04 Universality & plugins": the module shall provide each listed innovation as described in innovations.csv: Signed declarative resolver packs with permission and budget; Universal identifier box; Model and dataset repository mode; Offline knowledge packs catalogue, Arabic-first; Watch any source within a budget; Survey-first site grab with a budget; Open directory and remote folder browser; Verified multi-gateway IPFS retrieval; Large-file passport for firmware and disk images. (Correction round 3 (2026-11-18): statement re-listed from the current rows; Board ruling D-084 (2026-11-18) (2): "Package pre-install report" (N-052) removed.)
- **Priority:** P3 · **Rows:** 9 · **Release:** R5+ (9)
- **Source row IDs:** N-045, N-046, N-047, N-049, N-053, N-054, N-055, N-056, N-057 (Board ruling D-084 (2026-11-18) (2) removed: N-052 — DEFERRED, dedicated security research (§25; D-083 (1)): a pre-install report that judges whether a package is malicious or safe. Correction round 3 (2026-11-18) removed: N-048 — folded into a baseline row (GIP C-11); N-050 — folded into a baseline row (GIP C-11); N-051 — folded into a baseline row (GIP C-11))
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-045] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) A resolver pack is accepted only when its SHA-256 matches the published value and, for an update of an installed pack, it carries the same signing key; the user confirms; mismatches are refused in 100% of fixtures; per-pack data cap enforced within 1 MB. DEFERRED (§25): the declared-host restriction "a pack cannot contact undeclared hosts" (System_Architecture §9.7 item 3) and a signed pack repository (item 4); recorded, not deleted; only the sponsor can reinstate them. Previous text: "Packs with invalid signature refused in 100% of fixtures; a pack cannot contact undeclared hosts (100% blocked in tests); per-pack data cap enforced within 1 MB".
  - [N-046] (GIP C-8, §5 field 10) Each supported identifier type is recognised and routed correctly in 100% of a 50-item fixture set
  - [N-047] (GIP C-8, §5 field 10) Each selected file resumes at chunk level and verifies against the published hash in 100% of fixture downloads
  - [N-049] (GIP C-8, §5 field 10) Catalogue lists editions with size and cost; update detection flags a newer edition within 24 h of catalogue refresh; hand-over to the reader app works
  - (Criterion removed by Board ruling D-084 (2026-11-18) (2) with N-052, which is DEFERRED: "[N-052] Report shows signer match, added permissions, architecture fit for 100% of split-APK fixtures; no install without user confirmation".)
  - [N-053] (GIP C-8, §5 field 10) Per-subscription data cap never exceeded by more than one item; checks run only in the allowed window on 10 test days
  - [N-054] (GIP C-8, §5 field 10) Survey estimate of total size within ±30% of actual on fixture sites; crawl stops at the fixed cap within one file
  - [N-055] (GIP C-8, §5 field 10) Folder sizes and costs shown before selection on open-index, FTP and WebDAV fixtures; folder structure preserved in 100% of downloads
  - [N-056] (GIP C-8, §5 field 10) Content fetched from ≥2 gateways and verified block by block in 100% of fixtures; a gateway serving a wrong block is detected
  - [N-057] (GIP C-8, §5 field 10) Files >4 GB to a FAT32 target split with a manifest in 100% of fixtures; rejoined file hash equals source
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-339 — Grouped P3 innovations: 05 Trust & safety

- **Statement:** Grouped P3 innovation requirement for angle "05 Trust & safety": the module shall provide each listed innovation as described in innovations.csv: Right-to-left spoof and masquerade guard; Expectation mismatch alarm; Privacy receipt: what the server saw; Route policy per source with leak guard.
- **Priority:** P3 · **Rows:** 2 · **Release:** R5 (2)
- **Source row IDs:** N-062, N-063
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-062] (GIP C-8, §5 field 10) Files with direction-override characters or double extensions are shown with the true extension and a warning in 100% of fixtures; Arabic sentences containing file names render with isolated direction in 100% of screenshot tests
  - [N-063] (GIP C-8, §5 field 10) Type mismatch (e.g. executable where video expected) or size difference >1% stops the task before the file becomes openable in 100% of fixtures
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-377 — Grouped P3 innovations: 05 Trust & safety — R5+ part

- **Statement:** Grouped P3 innovation requirement for angle "05 Trust & safety": Privacy receipt: what the server saw; Route policy per source with leak guard.
- **Priority:** P3 · **Rows:** 2 · **Release:** R5+ (2) · **Split from:** FR-339 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-065, N-066
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-065] (GIP C-8, §5 field 10) Receipt lists network, user agent, referrer, cookies sent and hosts contacted, matching a packet capture of the rig in 100% of fields
  - [N-066] (GIP C-8, §5 field 10) When the required route drops, the task pauses within 2 s and sends 0 further bytes on the direct route (rig)
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-340 — Grouped P3 innovations: 06 Multi-device & remote

- **Statement:** Grouped P3 innovation requirement for angle "06 Multi-device & remote": the module shall provide each listed innovation as described in innovations.csv: Household web page with no install; Shared family queue with fair shares; Old-phone download box mode; Zero-storage pass-through; Friend relay with pairing by QR; One-step hand-off of an unfinished download; Rule and settings passport by QR.
- **Priority:** P3 · **Rows:** 6 · **Release:** R5+ (6)
- **Source row IDs:** N-068, N-069, N-070, N-071, N-072, N-075
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-068] (GIP C-8, §5 field 10) Any browser on the LAN adds a link and pulls a finished file with the access code; requests without the code refused in 100% of tests
  - [N-069] (GIP C-8, §5 field 10) Shares sum to the bundle; a member exceeding the share waits for approval in 100% of fixtures
  - [N-070] (GIP C-8, §5 field 10) Box mode runs 24 h on a charger with thermal back-off and serves files on the LAN (S6 device subset)
  - [N-071] (GIP C-8, §5 field 10) Peak internal storage use ≤64 MB for a 4 GB file written to OTG; destination hash equals source
  - [N-072] (GIP C-8, §5 field 10) Request via QR reaches the helper; download starts only after the helper approves; hand-over verified by hash in 100% of tests
  - [N-075] (GIP C-8, §5 field 10) Exported QR imports on another phone with a preview of all changes; 0 settings changed without confirmation
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-378 — Grouped P3 innovations: 06 Multi-device & remote — R5 part

- **Statement:** Grouped P3 innovation requirement for angle "06 Multi-device & remote": One-step hand-off of an unfinished download.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1) · **Split from:** FR-340 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-073
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-341 — Grouped P4 innovations: 06 Multi-device & remote

- **Statement:** Grouped P4 innovation requirement for angle "06 Multi-device & remote": the module shall provide each listed innovation as described in innovations.csv: Cooperative download across phones.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** N-074
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-342 — Grouped P3 innovations: 07 Organisation & lifecycle

- **Statement:** Grouped P3 innovation requirement for angle "07 Organisation & lifecycle": the module shall provide each listed innovation as described in innovations.csv: Arabic-normalised full-text library search; Storage forecast; Cost-aware cleanup with a recycle bin; Offload with verified restore; Archive guard: scheduled scrub and optional parity; Storage health check for fake or failing cards; Tiered storage with a live index; Catalogue of detached media.
- **Priority:** P3 · **Rows:** 8 · **Release:** R5+ (8)
- **Source row IDs:** N-076, N-077, N-078, N-079, N-080, N-081, N-082, N-083
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-076] (GIP C-8, §5 field 10) Arabic queries match across hamza forms, ta marbuta and diacritics in 100% of a 100-pair fixture set; Latin transliteration matches ≥80%
  - [N-077] (GIP C-8, §5 field 10) Queue pre-check including merge/extraction space warns before start in 100% of fixtures that would run out mid-download
  - [N-078] (GIP C-8, §5 field 10) Before deletion, re-download cost and source liveness shown; deleted items recoverable from the bin for the set period
  - [N-079] (GIP C-8, §5 field 10) Offloaded file restored and proven identical by hash in 100% of fixtures; warning when the source has disappeared
  - [N-080] (GIP C-8, §5 field 10) Scrub detects 100% of injected single-block corruptions; with parity on, repairs them without download
  - [N-081] (GIP C-8, §5 field 10) Fake-capacity card fixtures detected in 100% of cases; measured write speed reported
  - [N-082] (GIP C-8, §5 field 10) Rule moves files to the card; library opens 100% of moved files from their new place
  - [N-083] (GIP C-8, §5 field 10) Search finds files on detached media by name in 100% of fixtures; duplicate warning before downloading a file already on detached media
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-343 — Grouped P3 innovations: 08 UX & accessibility

- **Statement:** Grouped P3 innovation requirement for angle "08 UX & accessibility": the module shall provide each listed innovation as described in innovations.csv: Life-situation setup presets; Anchored time estimates; Audio-guided mode for low literacy; Spoken status and voice entry; Whole-app one-hand layout independent of text direction; Adaptive low-end profile with resource labels; Zero-data practice mode.
- **Priority:** P3 · **Rows:** 5 · **Release:** R5+ (5)
- **Source row IDs:** N-089, N-090, N-091, N-092, N-094
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-089] (GIP C-8, §5 field 10) Estimates expressed relative to user anchors are correct (before/after) in 100% of rig cases
  - [N-090] (GIP C-8, §5 field 10) Low-literacy participants complete add-download and resume tasks with ≥70% success in a dedicated usability test
  - [N-091] (GIP C-8, §5 field 10) Status read aloud on request; dictated commands recognised ≥80% where on-device Arabic recognition exists
  - [N-092] (GIP C-8, §5 field 10) All primary actions reachable in the bottom third of the screen; hand preference independent of language direction
  - [N-094] (GIP C-8, §5 field 10) Practice mode runs entirely offline and spends 0 bytes (verified by traffic counters)
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-379 — Grouped P3 innovations: 08 UX & accessibility — R5 part

- **Statement:** Grouped P3 innovation requirement for angle "08 UX & accessibility": Life-situation setup presets; Adaptive low-end profile with resource labels.
- **Priority:** P3 · **Rows:** 2 · **Release:** R5 (2) · **Split from:** FR-343 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-088, N-093
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-088] (GIP C-8, §5 field 10) First-run questionnaire of ≤6 questions sets profiles and rules; in the usability test ≥80% complete it in ≤3 min
  - [N-093] (GIP C-8, §5 field 10) On the 2 GB-RAM reference phone, app memory stays below the Phase 10 budget with 1,000 history items; each optional module shows its memory, battery and size cost before enabling
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-344 — Grouped P3 innovations: 09 Developer & power-user surface

- **Statement:** Grouped P3 innovation requirement for angle "09 Developer & power-user surface": the module shall provide each listed innovation as described in innovations.csv: Budget-scoped access tokens; Structured command line over adb and Termux; Capability-sandboxed scripting; Rule simulator with history replay; Signed reproducible job manifest; Automation-app plug-in with budget and window conditions.
- **Priority:** P3 · **Rows:** 6 · **Release:** R5+ (6)
- **Source row IDs:** N-095, N-096, N-097, N-098, N-099, N-100
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-095] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) A token's data cap is enforced within 1 MB and revocation is effective within 5 s; tokens are stored per NFR-SAF-01. DEFERRED (§25): separate add-only token scope (System_Architecture §9.7 item 7); recorded, not deleted; only the sponsor can reinstate it. Previous text: "A token with add-only scope cannot read or control (100% of API tests); data cap enforced within 1 MB; revocation effective within 5 s".
  - [N-096] (GIP C-8, §5 field 10) All documented commands return valid JSON; unauthorised calls refused in 100% of tests
  - [N-097] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) Scripts cannot exceed their time, memory or data limits (100% of limit tests; stability limits of the `:sandbox` process, OD-2). DEFERRED (§25): capability grants and the declared-host restriction (System_Architecture §9.7 item 3); recorded, not deleted; only the sponsor can reinstate them. Previous text: "Scripts cannot exceed declared hosts, time, memory or data limits (100% of limit tests)".
  - [N-098] (GIP C-8, §5 field 10) Replay of 30 days of history against a new rule completes in ≤10 s and reports MB saved, delayed and blocked
  - [N-099] (GIP C-8, §5 field 10) A signed manifest reproduces the job on another phone; tampered manifests refused in 100% of fixtures
  - [N-100] (GIP C-8, §5 field 10) Events, conditions and actions documented; each fires correctly in 100% of plug-in tests
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-345 — Grouped P3 innovations: 10 Energy & device health

- **Statement:** Grouped P3 innovation requirement for angle "10 Energy & device health": the module shall provide each listed innovation as described in innovations.csv: Thermal back-off; Battery budget and energy estimate; Flash-friendly write mode; Heavy-work scheduler for cool and charging periods; Device impact report.
- **Priority:** P3 · **Rows:** 4 · **Release:** R5+ (4)
- **Source row IDs:** N-102, N-103, N-104, N-105
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-102] (GIP C-8, §5 field 10) Battery estimate before start within ±5 percentage points of measured drain on two reference devices; "keep N%" rule respected in 100% of runs
  - [N-103] (GIP C-8, §5 field 10) Total bytes written reported; on removable cards no zero-fill pre-allocation; written bytes ≤1.1× file size on rig
  - [N-104] (GIP C-8, §5 field 10) CPU-heavy steps deferred until charging and cool in 100% of runs unless "do it now" is pressed
  - [N-105] (GIP C-8, §5 field 10) Monthly report generated with bytes written, radio hours, battery share and thermal events
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-380 — Grouped P3 innovations: 10 Energy & device health — R5 part

- **Statement:** Grouped P3 innovation requirement for angle "10 Energy & device health": Thermal back-off.
- **Priority:** P3 · **Rows:** 1 · **Release:** R2 (1) · **Split from:** FR-345 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-101
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-346 — Grouped P3 innovations: 11 Community & distribution

- **Statement:** Grouped P3 innovation requirement for angle "11 Community & distribution": the module shall provide each listed innovation as described in innovations.csv: Signed community rule packs; Multi-channel verified update fetch; Neighbourhood mirror mode. (Correction round 3 (2026-11-18): statement re-listed from the current rows.)
- **Priority:** P3 · **Rows:** 3 · **Release:** R5+ (3)
- **Source row IDs:** N-108, N-110, N-112 (Correction round 3 (2026-11-18) removed: N-107 — moved to FR-383 (P3, R3))
- **Acceptance criteria:**
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
  - [N-108] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14, to the D-083 (1)/D-085 form) A rule pack is accepted only when its SHA-256 matches the value published with it and, where the pack is an APK, it carries the same signing key as the installed copy; the user confirms each install; a mismatch is refused in 100% of fixtures; packs pass between phones offline. DEFERRED (§25): a signing chain for community packs (System_Architecture §9.7 item 4); recorded, not deleted; only the sponsor can reinstate it. Previous text: "Packs with invalid signature refused in 100% of fixtures; packs pass between phones offline".
  - [N-110] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) An update fetched from any channel is installed only when the APK's SHA-256 matches the value in the update manifest and the APK carries the same signing key as the installed copy (RTF-0006, D-085); the user confirms; a tampered channel file is refused in 100% of tests. DEFERRED (§25): verification against a signed manifest (System_Architecture §9.7 item 5; OD-4); recorded, not deleted; only the sponsor can reinstate it. Previous text: "Updates fetched from each channel verify against the signed manifest; a tampered channel file is refused in 100% of tests".
  - [N-112] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) Packs and updates served by a neighbour are checked on the receiving phone by SHA-256 match and the same-key rule above, and installed only after the user confirms, in 100% of tests. DEFERRED (§25): any signing chain beyond the same-key rule; recorded, not deleted. Previous text: "Served packs and updates verify on receiving phones in 100% of tests".
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-383 — Delta updates for the app itself (N-107)

- **Statement:** The download module shall provide delta updates for the app itself: an update is fetched as a binary difference against the installed package and rebuilt on the phone.
- **Priority:** P3 · **Rows:** 1 · **Release:** R3 (1) · **Split from:** FR-346 (correction round 3, GIP C-15)
- **Source row IDs:** N-107
- **Acceptance criteria:**
  - (GIP C-15) Before the system installer is called, the rebuilt package's SHA-256 equals the published full-package hash and its signing certificate equals the installed app's; a failed check falls back to the full package, in 100% of fixture cases (corrupted patch, wrong base, foreign signature).
  - The download size of each delta is reported next to the full size on the update screen (metered users, D-077: every update is an off-Play download).
  - If Android refuses the install (FR-294 updater rule, D-077), the delta path behaves like the full path: the installed version keeps working and the user gets one notification with install help.
  - Universal criteria U2 and U3 apply.
- **Test reference:** TC-01104, TC-01105 (`Test_Case_Inventory_staging.csv`, added in correction round 3).

#### FR-381 — Grouped P3 innovations: 11 Community & distribution — R5 part

- **Statement:** Grouped P3 innovation requirement for angle "11 Community & distribution": Operator tariff catalogue pack.
- **Priority:** P3 · **Rows:** 1 · **Release:** R5 (1) · **Split from:** FR-346 (correction round 1, finding F-19: one release per FR)
- **Source row IDs:** N-109
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).

#### FR-347 — Grouped P4 innovations: 11 Community & distribution

- **Statement:** Grouped P4 innovation requirement for angle "11 Community & distribution": the module shall provide each listed innovation as described in innovations.csv: 'What works here' reachability packs.
- **Priority:** P4 · **Rows:** 1 · **Release:** Unscheduled (1)
- **Source row IDs:** N-113
- **Acceptance criteria:**
  - Each listed innovation gets a success measure and a correctness measure before build (build plan §5.7 rule), measured in beta.
  - Usability test with at least 10 target users per feature (build plan §5.7).
  - Universal criteria U2 and U3 apply.
- **Test reference:** No active test case yet. P2/P3/P4 criteria are provisional; cases are written when the group is scheduled (Phase 10).


## 7. Changes in correction round 1

| Finding (Phase_8_9_Independent_Review.md) | Change in this document |
|---|---|
| F-1 baseline drift | Rows re-synced with the 2,727-row baseline: C-0256 (T0) in FR-242 as P0; 21 new APK rows placed in their category FRs; 8 retired IDs removed (mapping in Feature_Prioritization.md §8); 6 re-tiered rows moved to the P2 groups; counts recomputed |
| F-2 template criteria | Every P0 FR has its own criteria naming the rows tested; every P1 FR has behaviour-specific criteria; P2/P4 template criteria are labelled provisional |
| F-3 no tests | Re-aligned by the alignment team: each FR cites only active cases that test its criteria (all P0 criteria and all P1 FRs covered); P2/P3/P4 groups get cases when scheduled |
| F-4 (Phase 8 part) spike results | Criteria quote S2, S16, X3, X4, X5, X6 results and the seven defect classes (X-6) |
| F-6 (Phase 8 part) ledger exactness | X-7 states the requirement; aligned with System_Architecture §13.3 (bounded by one checkpoint, alignment decision OD-1) |
| F-10 payment row in P0 | ADM-0492 criteria test About and Help only; purchase excluded |
| F-11 resume in R2 | FR-348 (P0, R1) holds A-0048, A-0049, A-0050, A-0056, A-0061; A-0354 moved to FR-048; B-0599 to FR-177 |
| F-17 (requirements side) webhooks | FR-369 states event set, payload and retry |
| F-19 multi-release FRs | 33 splits (FR-349 to FR-381) |

## Alignment log (after correction round 1)

Alignment team PM-1 with PR, AR, RD, 2026-11-18. Decisions recorded for the sponsor in `PROJECT_CONTROL/Overnight_Open_Decisions.md`.

| Item | Change |
|---|---|
| Test references | Every FR now cites only active cases of the re-aligned `Test_Case_Inventory_staging.csv` that test one of its criteria (1084 cases: 794 active, 290 retired, 467 new). P0 criteria covered: 330 of 330. P1 FRs covered: 200 of 200 (round-1 figures, superseded by the final-check sync row below) |
| OD-1 | X-7 rewritten: bounded, crash-consistent byte accounting |
| OD-3 | FR-115: Safe Browsing toggle not built (DEFERRED); Save-Data header kept |
| OD-6 | FR-108 holds the hosts-list part of B-0223 (R1); FR-116 the filter-engine part (R2), with a new criterion |
| OD-7 | FR-117, FR-278, FR-356 aligned with the single credential rule CR-1 |
| OD-8 | FR-070, FR-357, FR-358 marked "Architecture: DEFERRED" |
| Correction round 2 (re-review N-9) | Marker "provisional — overnight decision OD-n awaiting the sponsor", with the alternative it replaced, added at X-7 (OD-1); FR-070, FR-357, FR-358 (OD-8); FR-108 statement and criterion, FR-116 statement and criterion (OD-6); FR-115 statement and criterion (OD-3); FR-117, FR-278, FR-356 and the C-0357 criterion (OD-7). Requirement substance unchanged |
| Correction round 2 (re-review N-1, N-6, wording only) | Header "Test references", §3 coverage sentence and the Arabic summary re-worded: 31 P0 criteria with a designed case, 299 P0 criteria and 166 P1 FRs with a placeholder case only; P2–P4 deferral needs the sponsor's explicit acceptance; the Arabic summary notes the provisional markers (superseded by the next row) |
| Final-check sync (2026-11-18, NF-1, wording and references only) | Header "Test references", §3 coverage sentence and Arabic summary re-synced to the inventory: 1,099 cases (805 active, 294 retired); P0 330 / 330 designed (sample 38 GOOD / 2 PARTIAL of 40); P1 about 183 / 200 designed, 13 OUTLINE, 4 facet-only (FR-041, FR-087, FR-168, FR-283); 81 P2–P4 FRs without a case; none run. TC-01089…TC-01099 cited in the test references of their FRs (from each case's `related_feature_ids` and notes). Requirement substance and test steps unchanged |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

| Change | Where |
|---|---|
| 14 rows removed from FRs as EXCLUDED (restricted or infeasible, access-control circumvention, Research_Standards §8, §23; client_requirements §3, §7): A-0266 (FR-039), A-0252 (FR-044), A-0342 (FR-056), A-0428, A-0431, A-0439 (FR-071), A-0458 (FR-359), A-0455 (FR-072), B-0278, B-0279, B-0287 (FR-365), B-0285 (FR-159), B-0709 (FR-188), B-0700 (FR-189); refusal rules added to each of those FRs; statements, row counts and §3 totals updated (2,742 prioritised rows) | §1, §3, FRs named |
| 21 rows marked "legal review required before scheduling" (class c) in FR-008, FR-071, FR-072, FR-149, FR-157, FR-158, FR-188, FR-189, FR-365; Release lines show them as not scheduled | FRs named |
| X-8 access-control boundary added; FR-149 settles B-0357 (clear-key, kept, to counsel) against B-0427 ("never decrypt" = DRM); captcha criteria in FR-188, FR-371, FR-189 no longer allow an opt-in solver service | §4, FRs named |
| Register of every item, class, change and reason | `07_FEASIBILITY/Circumvention_Exclusions.md` |


## Correction log — correction round 3 (PR, 2026-11-18)

Scope: re-sync with the master of 18:34 (2,738 rows), D-077, D-078, D-079, Red Team objections that concern Phase 8, review conflicts C-1…C-18, final-check open items, and Phase 6 changes GIP C-1…C-17. All counts were produced with Python over `Feature_Prioritization.csv`, this file and `Test_Case_Inventory_staging.csv`; the check "every prioritised row is in exactly one FR and every FR source ID exists and maps back" passes (2,615 rows, 381 active FRs, 0 errors).

| Item | Change | FRs |
|---|---|---|
| Re-sync with the master | Source lists, row counts, release lines and statements re-generated from the CSV for every FR whose rows changed (68 FRs). Removed rows are named with their reason in the FR's source line; criteria naming only removed rows were removed and quoted in the FR; aliases re-pointed to their survivors | FR-001, FR-010, FR-021, FR-023, FR-029, FR-037, FR-042, FR-043, FR-050, FR-053, FR-057, FR-058, FR-063, FR-069, FR-070, FR-071, FR-077, FR-083, FR-086, FR-094, FR-097, FR-099, FR-103, FR-106, FR-128, FR-137, FR-141, FR-153, FR-156, FR-157, FR-158, FR-159, FR-162, FR-166, FR-169, FR-174, FR-181, FR-187, FR-188, FR-209, FR-211, FR-218, FR-228, FR-229, FR-234, FR-246, FR-255, FR-262, FR-265, FR-267, FR-268, FR-270, FR-277, FR-278, FR-279, FR-281, FR-282, FR-288, FR-289, FR-294, FR-297, FR-299, FR-302, FR-304, FR-335, FR-338, FR-346, FR-350 |
| New FRs | FR-382 Waste meter (N-022, P3, R2; GIP C-13/C-14); FR-383 Delta self-updates (N-107, P3, R3; GIP C-15, hash and signing-certificate check before install); FR-384 HLS and DASH protocols (A-0156, A-0157, P0, R1b; split from FR-023 for the R1 split) | FR-382, FR-383, FR-384 |
| Emptied FRs | FR-277 and FR-297 (1DM+ permission names, now APK evidence annex, RT-OBJ-002) and FR-304 (1DM+ rating message, now UI copy). Numbers kept, not reused; their manifest-diff cases TC-01025 and TC-01052 re-pointed to FR-269 / NFR-PRIV-06 | FR-277, FR-297, FR-304 |
| D-079 holds | Rows resting only on the repackaged 1DM+ 20.0 APK stay in their FRs with a "Held rows (D-079)" criterion; release lines count them as "held pending DT-002" | 87 FRs |
| RT-OBJ-003 UI copy | Message and label rows attached to their parent FR as UI copy, with one criterion each parent (both languages, reason code, one suggested action) | FR-281 and other parents |
| RT-OBJ-004 duplicates | 9 pairs merged; criteria re-pointed to survivors (C-0459 kept separate: different mechanism, ADM merge review 2) | FR-004, FR-006, FR-032, FR-073, FR-082, FR-083, FR-106, FR-166, FR-167, FR-218, FR-234, FR-246, FR-294 |
| RT-OBJ-007 / C-6 | A-0018, A-0019, C-0368, C-0505, C-0510 not features; C-0515 excluded (no Play listing, D-077); C-0407 to P1 R2; A-0395 to P2 R3 | FR-001, FR-050, FR-063, FR-270, FR-281, FR-282, FR-302 |
| RT-OBJ-009 / C-1 / D-077 | Updater refusal criterion (FR-294); distribution and install-help criterion, no Play link (FR-302); FR-323 and FR-324 work with no Google account; FR-383 refusal behaviour | FR-294, FR-302, FR-323, FR-324, FR-383 |
| RT-OBJ-012 R1 split | Release lines show R1a or R1b; FR-384 split so no FR spans both | all R1 FRs |
| C-10 | Retry persistence ≥ ADM default (128 × 16 s ≈ 34 min) | FR-003 |
| C-11 | Classic/Smart = ADM behaviour observed in DT-001, dynamic splitting behind both | FR-001, FR-006 |
| C-12 | A-0221 libcurl engine to P2, R3 (ADR-002 Option C) | FR-350, FR-029 |
| GIP C-1, C-3, C-4/C-13, C-8, C-9, C-11, C-14, C-15, C-16, C-17 | N-003, N-006, N-008 to P1; N-062 display part into FR-329; signature notes on FR-319, FR-326, FR-333, FR-382; per-idea criteria from GIP §5 field 10 replace the generic "success measure" line in grouped innovation FRs; N-048, N-050, N-051 leave FR-338; N-106 alternatives (F-Droid swap) in FR-323 | FR-319, FR-323, FR-324, FR-326, FR-327, FR-328, FR-329, FR-333, FR-334…FR-347, FR-374…FR-383 |
| D-078 | Every "(provisional — overnight decision OD-n awaiting the sponsor; it replaced …)" marker now reads "(overnight decision OD-n, approved by the sponsor in D-078; it replaced …)" (13 places). OD-5 stays open (device tests). Log rows above that quote the old marker are history and are not changed | X-7, FR-070, FR-108, FR-115, FR-116, FR-117, FR-278, FR-356, FR-357, FR-358 |
| New rows (18:34 master) | 13 new prioritised rows placed in their category FRs, each with a criterion and a new test case | FR-021, FR-037, FR-057, FR-070, FR-071, FR-086, FR-181, FR-267, FR-299 |
| Tests | 17 new cases TC-01100…TC-01116; 7 cases retired with a reason; 49 cases HELD; test references re-synced in 38 FRs | see `Test_Case_Inventory_staging.csv` notes |
| Not done here | GIP C-2 (N-111 P1 R2) and review C-9 wait for the Board ruling on F-11; GIP C-5 (N-013 in R2) needs a roadmap check; C-13, C-14 (ADR-005, Firebase Test Lab) belong to Phase 9 and the test plan; RT-OBJ-014 (unexercised libraries) belongs to the ADRs; RT-OBJ-017 row splitting belongs to the baseline owner | — |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | FRs |
|---|---|
| GIP C-2 applied in the narrow form of Board ruling D-083 (1): N-111 P3 R5 → P1 R2; statement and criteria limited to hash and signing-certificate checks of copies of this app; usability criterion replaced by a measurable fixture criterion; review C-9 closed; new case TC-01117. Counts: P1 201 FRs / 1,446 rows, P3 38 FRs / 99 rows | FR-324; §3; summary table |
| NF-5: TC-00137 and TC-00074 rewritten so they test the whole criterion (reorder operations; SHA-256 against a reference); test references unchanged | FR-074, FR-046 |
| D-083 (2): row-level criteria and tests for P2–P4 deferred until each row is scheduled; Phase 8 exit "met for P0 and P1; P2–P4 deferred by D-083" | header note |
| Arabic summary: current counts sentence added; older figures marked historical | Arabic summary |

## Correction log — Board ruling D-084 (PR with the PM, 2026-11-18)

| Change | FRs |
|---|---|
| D-084 (1), applying D-082 (2): A-0451, A-0452, A-0454 left FR-072 and B-0728, B-0730 left FR-189 as EXCLUDED (access-control circumvention: IP reconnect to reset per-IP hoster limits); statements, row counts, release lines and source lines re-written; the class (c) legal-review criterion of FR-072 replaced by a refusal rule, and the same refusal rule added to FR-189. A plain reconnect after network loss (R-0039, FR-003) stays a feature. FR-072 7 → 4 rows, FR-189 3 → 1 | FR-072, FR-189; §3; index |
| D-084 (2), applying D-083 (1): N-052 DEFERRED (§25); removed from FR-338's statement, source line and criteria (criterion quoted). FR-338 10 → 9 rows | FR-338; §3; index |
| D-084 (3): FR-313 (N-013 commit card) release R5 → R2 (roadmap R2a; GIP C-5), user-entered tariff only; priority P3 unchanged | FR-313; index |
| Counts (Python over `Feature_Prioritization.csv`): 381 active FRs unchanged (P0 87, P1 201, P2 33, P3 38, P4 22); rows P3 99 → 98, P4 88 → 83, prioritised 2,615 → 2,609, all mapped; tests unchanged (1,117; 767 active, 49 HELD, 301 retired), TC-00570 amended | §1, §3, header |
| Arabic summary: current-counts sentence updated | Arabic summary |

## Correction log — correction round 4 (Verifier with PR, 2026-11-18)

| Finding | Change | FRs |
|---|---|---|
| IR4-04 (Final_Independent_Review_Phases_1_10.md) | Five T0 rows re-tiered on evidence (ADM 14.0.38 lacks them) and moved P0 → P1 with their criteria and test cases: A-0225 FR-031 → FR-035; B-0625 FR-178 → FR-183; A-0392 FR-050 → FR-062; C-0112 FR-201 → FR-215; C-0209 FR-232 → FR-237. A-0012 now T2, stays P0 in FR-001 by rule 8 (ES-02.5). A-0275 stays T0 (ADM string s395). Index rows updated | FR-001, FR-031, FR-035, FR-050, FR-062, FR-178, FR-183, FR-201, FR-215, FR-232, FR-237 |
| IR4-05 (D-085) | 'reconnect' in B-0662 and B-0608 limited to the user's own network; reconnect to reset a file host's per-IP limit refused; row-level criterion added | FR-370, FR-185 |
| IR4-03 (D-082) | No FR text change: the 1DM+-only rows were already held and listed as held in their FRs; their evidence status is now "unverified (repackaged source, D-082)" in Feature_Prioritization.csv | — |

Coverage after this round: P0 87 FRs, 441 rows; P1 201 FRs, 1,451 rows; total prioritised unchanged at 2,609; 381 active FRs (no FR emptied or created).

## Correction log — Board ruling D-088 (2026-11-18) (PR with the consolidation team)

Basis: `00_GOVERNANCE/Decision_Log.md` D-088; `04_MASTER_FEATURE_DATABASE/Phase8_Change_Proposals_from_Phase3_4.md`; `Feature_Prioritization.md` §18. Rows, priorities and FRs are taken from `Feature_Prioritization.csv` (Python `csv`).

| Change | FRs |
|---|---|
| D-088 (2): 99 staging rows accepted into the master as S-0001…S-0099 (F- IDs unchanged). 95 prioritised under the normal rules and mapped to one FR each (P1 19, P2 62, P4 14); 4 not prioritised (XL cloud playback and album backup EXCLUDED as non-goals; Premiumize and TorBox hoster-link unlocking EXCLUDED, D-082 (2)). Newly P1 rows carry a row-named criterion and a test case | see table |
| D-088 (2): 14 same-name aliases and R-0021 (alias of A-0174) left their FRs; split parents A-0174, A-0184, A-0405, A-0434, A-0436, B-0675 became umbrella headers and their children carry the requirement (criteria naming a parent now name its children) | FR-029, FR-027, FR-064, FR-071, FR-185 and alias FRs |
| Phase 3/4 change proposals §1: B-0579 FR-167 → FR-172, C-0062 FR-197 → FR-215, C-0206 FR-232 → FR-237 (P0 → P1, T0 → T1 on evidence); their P0 criteria quoted as moved and P1 criteria added. C-0142 (FR-222) and C-0467 (FR-294) stay P0 by rule 8; C-0475 stays P0 (FR-294) | FR-167, FR-172, FR-197, FR-215, FR-232, FR-237 |
| Phase 3/4 change proposals §2 and D-088 (1): rule 6/7 re-applied where the tier changed: A-0145, A-0239, A-0371, B-0441, B-0449, B-0452, B-0454 P1 → P2 (R3); A-0202, A-0416, A-0418, B-0288 P1 → P2 (R4); A-0203 P2 → P4; R-0078 P2 → P1 (new FR-385); C-0407 P1 → P2 (FR-282 → FR-290) | see table |
| New FRs (no FR of the category had that priority and release): FR-385 (NEW: Research… P1 R4), FR-386 (C9 P2 R3), FR-387 (C5 P4). Emptied: FR-211 (both rows are aliases of C-0050), kept as a numbered record | FR-211, FR-385, FR-386, FR-387 |
| Counts (Python): 383 active FRs (P0 87, P1 201, P2 34, P3 38, P4 23); prioritised rows 2,609 → 2,683 (P0 438, P1 1,447, P2 604, P3 98, P4 96), every one mapped to exactly one FR and every FR's source list equal to its CSV rows; tests 1,137 (786 active, 49 HELD, 302 retired) | §1, §3, header, index |

| FR | Rows before → after | Change |
|---|---|---|
| FR-019 | 3 → 2 | removed A-0145 |
| FR-020 | 14 → 17 | added S-0001, S-0002, S-0005 |
| FR-021 | 36 → 39 | added A-0145, S-0018, S-0047 |
| FR-027 | 7 → 8 | added S-0091, S-0092; removed A-0184 |
| FR-029 | 24 → 30 | added S-0081, S-0082, S-0083, S-0084, S-0085, S-0086, S-0087, S-0088; removed R-0021, A-0174 |
| FR-030 | 12 → 13 | added A-0203 |
| FR-037 | 14 → 13 | removed A-0239 |
| FR-044 | 17 → 20 | added A-0239, S-0051, S-0080 |
| FR-058 | 2 → 1 | removed A-0371 |
| FR-063 | 30 → 43 | added A-0371, S-0052, S-0053, S-0054, S-0055, S-0056, S-0057, S-0058, S-0059, S-0060, S-0077, S-0078, S-0079 |
| FR-064 | 6 → 7 | added S-0089, S-0090; removed A-0405 |
| FR-066 | 4 → 2 | removed A-0416, A-0418 |
| FR-067 | 7 → 8 | added S-0070 |
| FR-071 | 25 → 27 | added A-0416, A-0418, S-0096, S-0098; removed A-0434, A-0436 |
| FR-072 | 4 → 6 | added S-0064, S-0065 |
| FR-081 | 17 → 20 | added S-0032, S-0036, S-0039 |
| FR-089 | 11 → 12 | added S-0007 |
| FR-097 | 2 → 1 | removed ODM-0916 |
| FR-099 | 17 → 23 | added S-0009, S-0067, S-0068, S-0069, S-0072, S-0073, S-0075; removed ODM-0525 |
| FR-100 | 46 → 47 | added S-0041 |
| FR-101 | 8 → 13 | added S-0019, S-0020, S-0030, S-0033, S-0034 |
| FR-111 | 14 → 13 | removed ODM-1139 |
| FR-128 | 67 → 65 | removed ODM-1056, ODM-1059 |
| FR-131 | 21 → 19 | removed ODM-1141, ODM-1142 |
| FR-137 | 32 → 30 | removed ODM-1089, ODM-1092 |
| FR-141 | 22 → 22 | added S-0006; removed ODM-1171 |
| FR-144 | 10 → 9 | removed B-0288 |
| FR-155 | 3 → 2 | removed ODM-0350 |
| FR-158 | 36 → 39 | added S-0014, S-0015, S-0021 |
| FR-159 | 9 → 10 | added S-0016 |
| FR-160 | 5 → 1 | removed B-0441, B-0449, B-0452, B-0454 |
| FR-164 | 51 → 56 | added B-0441, B-0449, B-0452, B-0454, S-0012 |
| FR-167 | 5 → 4 | removed B-0579 |
| FR-172 | 15 → 16 | added B-0579 |
| FR-174 | 19 → 20 | added S-0074 |
| FR-175 | 27 → 28 | added S-0008 |
| FR-184 | 23 → 24 | added S-0038 |
| FR-185 | 11 → 13 | added S-0093, S-0094, S-0095; removed B-0675 |
| FR-197 | 4 → 3 | removed C-0062 |
| FR-211 | 2 → 0 | removed ODM-0460, ODM-0502 |
| FR-215 | 32 → 33 | added C-0062 |
| FR-216 | 25 → 26 | added S-0028 |
| FR-227 | 11 → 12 | added S-0003 |
| FR-230 | 8 → 9 | added S-0035 |
| FR-232 | 5 → 4 | removed C-0206 |
| FR-237 | 14 → 14 | added C-0206; removed ODM-1261 |
| FR-255 | 17 → 18 | added S-0004 |
| FR-256 | 8 → 10 | added S-0026, S-0040 |
| FR-279 | 3 → 5 | added S-0017, S-0029 |
| FR-282 | 5 → 4 | removed C-0407 |
| FR-290 | 4 → 6 | added C-0407, S-0027 |
| FR-300 | 10 → 12 | added S-0037, S-0076 |
| FR-308 | 16 → 15 | removed R-0078 |
| FR-351 | 2 → 1 | removed A-0202 |
| FR-352 | 11 → 11 | added A-0202; removed A-0203 |
| FR-356 | 1 → 2 | added S-0011 |
| FR-359 | 23 → 28 | added S-0022, S-0061, S-0062, S-0063, S-0071 |
| FR-365 | 24 → 32 | added B-0288, S-0042, S-0043, S-0044, S-0046, S-0048, S-0049, S-0050 |
| FR-370 | 8 → 11 | added S-0023, S-0024, S-0025 |
| FR-372 | 1 → 2 | added S-0045 |
| FR-385 | 0 → 1 | added R-0078 |
| FR-386 | 0 → 1 | added S-0031 |
| FR-387 | 0 → 1 | added S-0066 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

Inputs: `00_GOVERNANCE/Decision_Log.md` D-091; the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); `Feature_Prioritization.csv` after D-091 (2,970 rows); `Test_Case_Inventory_staging.csv` (1,138 cases). Checked with Python: every prioritised row maps to exactly one FR (2,690 of 2,690); every FR named in the CSV exists here; every Source row ID list equals the CSV rows of that FR for the FRs below.

| FR | Rows before → after | Added | Removed | Held for legal review (class (c)) |
|---|---|---|---|---|
| FR-021 | 39 → 40 | S-0103 | — | — |
| FR-062 | 13 → 12 | — | ODM-0859 | — |
| FR-063 | 43 → 45 | ODM-0859, S-0106 | — | — |
| FR-101 | 13 → 14 | S-0104 | — | — |
| FR-141 | 22 → 23 | S-0102 | — | — |
| FR-158 | 39 → 39 | — | — | S-0021, S-0014 |
| FR-175 | 28 → 29 | S-0101 | — | — |
| FR-279 | 5 → 6 | S-0100 | — | — |
| FR-290 | 6 → 7 | S-0105 | — | — |

- New rows S-0100…S-0106 are prioritised by the normal rules (Feature_Prioritization.md §19) and mapped to existing FRs of their category, priority and release; no new FR was needed (S-0101 joins X-0013 in FR-175, R3). S-0107 is EXCLUDED (class (a)) and has no FR.
- S-0102 (P1) has a row-named criterion in FR-141 and test case TC-01138. P2 and P4 rows keep the provisional category-level criteria (D-083 (2)).
- S-0014 and S-0021 stay in FR-158 with their proposed priority, marked "not scheduled until legal review" (D-089).
- Coverage: 383 active FRs; P0 87, P1 201, P2 34, P3 38, P4 23; FRs citing an active case: 260 (P0 87 of 87, P1 157 of 201).

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

Inputs: `00_GOVERNANCE/Decision_Log.md` D-093; `07_FEASIBILITY/BD06_Safety_Coverage_Check.md` F-1…F-14; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Authentication_Encryption_Report.md` proposals A-2, A-3. No row moved; `Feature_Prioritization.csv` unchanged; 383 active FRs. Checked with Python: every FR test reference cites a case that names the FR, and every new case's FRs cite it (both directions, for every case and FR touched).

| FR | Change | Fix |
|---|---|---|
| FR-004, FR-166 | §24 tag line: "Authentication compatibility" removed; TC-00266 (extraction suite, mis-mapped) dropped and RETIRED | F-13 |
| FR-168 | §24 tag line now "Safe archive extraction; Secure credential storage (archive passwords)"; new criterion on the default extraction limits (System_Architecture §9.3; fixtures AX-01…AX-14) | F-11, F-13 |
| FR-170 | New criterion: templates never place a file outside the target (TC-00852 step 3); TC-00275 RETIRED (was never cited here) | F-12, F-13 |
| FR-040 | New criterion (UA-4 A-2): cookie-file export under CR-1 (TC-00673 step 4) | F-2 |
| FR-041 | New criterion (UA-4 A-3): netrc and URI credentials imported into the vault; TC-01143 added | F-2, F-5 |
| FR-034, FR-273, FR-141 | Single certificate rule of D-093 (1) (FR-034 [A-0262] is the R1a form; TC-00669 aligned): R1a "allow this server once" per download; R2 per-site exception only as an explicit opt-in that shows the fingerprint, removable | F-3 |
| FR-294 | New criterion: RTF-0006 same-key check by the updater before the installer (D-085 form); TC-00567 now cited (it already named FR-294) | F-9 |
| FR-246 | New P0 R1a criterion [C-0283]: containment of inbound file names (D-093 (2)); TC-01147 (release blocker) | F-12 |
| FR-046, FR-027 | New criteria: torrent file lists (R1b, TC-01148) and Metalink names (R3, TC-01149) contained | F-12 |
| FR-255, FR-066, FR-271 | TC-01146 (private folders out of the gallery), TC-01144 (cloud OAuth tokens), TC-01150 (locked vault) added; each tests an existing criterion | F-8, F-5, F-1 |
| FR-346 (N-108, N-110, N-112), FR-338 (N-045), FR-344 (N-095, N-097), FR-144, FR-099 (S-0075) | Provisional criteria reworded to the D-083 (1)/D-085 form (SHA-256 match plus same signing key, user-confirmed); signing chain, signed manifest, host allow-list, capability grants and add-only token scope marked DEFERRED (§25), with the previous text kept | F-14 |


## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
| Arabic summary, D-091 paragraph: "current numbers" marked as of 2026-11-18, with the current test count 1,151 (798 active; D-093). Final_Independent_Review_3.md IR8-04 | Arabic summary |
