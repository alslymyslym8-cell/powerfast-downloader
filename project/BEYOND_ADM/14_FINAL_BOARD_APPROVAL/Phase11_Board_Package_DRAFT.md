# Phase 11 Board Package — download module (Wave 1 fast track) — DRAFT / حزمة المرحلة 11 للمجلس — مسودة

| Field | Value |
|---|---|
| Phase | 11 — Final Board Approval (Research_Standards §27), download module only (fast track D-075, approved by the sponsor in D-078) |
| Owner role | Board of Directors (BD-01…BD-10; BD-05 CISO DEFERRED, D-043), drafted by the Board secretary (Deliverables_Map item 23) |
| Date | 2026-11-19 |
| Status | **DRAFT — NOT FOR ISSUE.** Every count is a placeholder token `{{…}}` (Appendix A). The final independent review IR-07 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_2.md`, 2026-11-19 01:50–02:05) has been read and its per-phase verdicts are carried into §3 and §4 word for word (IR7-03 fix, 2026-11-19). IR-07 found the package **not issuable yet**: CP-1 (tokens unfilled) and CP-2 (High finding IR7-01 open; RT-OBJ-001 Critical only partly closed, depends on SD-12) were not met. The short non-author check IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md`, 2026-11-19 02:10–02:30) closed IR7-01 and found no new Critical or High; its text fixes (IR8-01…IR8-05; §7 now lists every partly closed High item, IR8-03) were applied by PM-1 on 2026-11-19, so **CP-2 is met**; CP-1 stays open until the tokens are filled. Before this goes to the sponsor: (1) the IR7 fixes and the D-093 pass finish; (2) the count synchronisation fills every token in one pass; (3) a short non-author check of those changes. This is a Board **recommendation**; the sponsor decides (§27, D-007). Nothing here says the sponsor approved anything beyond what the Decision_Log records |
| Supersedes when issued | `Final_Board_Approval_Report.md` and `Executive_Research_Report.md` in this folder. Both were drafted before correction rounds 3–4, Phases 3–4 and rulings D-077…D-091 and are outdated; they are left unchanged as history |
| Inputs used | `00_GOVERNANCE/Research_Standards.md` (§17, §24, §25, §27); `00_GOVERNANCE/Decision_Log.md` D-073…D-093; `PROJECT_CONTROL/BATCH_REPORTS/` (latest first: `Final_Independent_Review_3.md` IR-08 (short non-author check of the IR7 fixes and D-093; IR7-01 CLOSED; CP-2 wording, §7), `Final_Independent_Review_2.md` IR-07 (verdicts in §3 follow it), `Phase2_Tier1_Gate_Record.md` (VR-D1, D-092 (4)), `Phase_2_Dossier_Review_3.md` IR-06, `Final_Independent_Review_Phases_1_10.md` IR-04, `Phase_2_Dossier_Review_2.md` IR-05, `Tier1_Verification_report.md`, `Phases_1_7_Independent_Review.md`, `Phase_2_Dossier_Review.md`, `Batch_1A_1B_Wave1_report.md`, `Phase_8_10_Final_Check.md`, `Phase_8_10_Re_Review.md`, `Phase_8_9_Independent_Review.md`); `11_UI_UX/Screen_Feature_Coverage*.md` (passes 1–3); `/home/claude/project/AUTONOMOUS_PLAN.md` (log to 01:37, 19 Nov); `07_FEASIBILITY/Counsel_Brief.md`; `PROJECT_CONTROL/DEVICE_TESTS/Sponsor_Phone_Test_Guide.md`; `PROJECT_CONTROL/UNRESOLVED_QUESTIONS.md`; `13_ROADMAP/Development_Roadmap.md` §4; `07_FEASIBILITY/Risk_Register.md`; `05_RED_TEAM/Objection_Responses.md` |
| Limits | The secretary read files; nothing was re-counted, run or tested for this draft. Work done after IR-05 was reviewed by IR-07; the D-093 safety fixes and the IR7 fixes made after IR-07 (IR7-01 relabel, IR7-02 redraw, IR7-03…IR7-05 text and registry fixes) were checked by IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md`); the IR-08 text fixes applied by PM-1 on 2026-11-19 have **not** been re-checked by a non-author. All Board seats and reviewers are agents on the same underlying model (§15 standing disclosure). **No legal conclusions:** legal items are questions for counsel. Payment is OUT OF CURRENT SCOPE and security beyond the §24 essential considerations is DEFERRED (§25); neither is assessed here |

---

# القسم العربي

## ملخص للراعي

**ما المطلوب منك:** ثلاثة أشياء، وكلها في نموذج القرار (§10) وفي الورقة المختصرة `Sponsor_Decision_Sheet.md`:
1. **قرار المرحلة 11:** موافقة، أو موافقة بشروط، أو رفض.
2. **تأكيد أو نقض قرارات المجلس** التي اتخذها نيابة عنك بتفويضك («افعلوا ما توصون به»، D-076)، وهي القرارات D-079 إلى D-093. لكل قرار سطر واحد والتوصية بجانبه (§6).
3. **القرارات التي لا يملكها أحد غيرك** (§7): اسم التطبيق واسم الحزمة، واختبارات الهاتف، والمحامي، ونقل ByeDPI، ونطاق وثيقة المتطلبات الثانية، وموعد مراجعة قرار عدم التسجيل لدى Google، والبحث في المتاجر الصينية، وصور IDM على Windows، وغيرها.

**توصية المجلس (مسودة):** **موافقة بشروط — R0 فقط؛ والمراحل 2 و4 و5 مشروطة بقرارك SD-12.** تبدأ البرمجة بمرحلة الأساس R0 فقط، ولا تبدأ أي ميزة من الإصدار الأول R1a إلا بعد استيفاء شروط تجميده (اختبارات الهاتف DT-001 وS6/S7، قياس سرعة الفريق في R0، إعادة فحص الصفوف ضعيفة الدليل، ومسار تجربة لا يحتاج تسجيلاً لدى Google). **المراحل 2 و4 و5 مرفوضة كبوابات** حسب المراجعة المستقلة النهائية IR-07، لأن ملفات تدقيق المستوى الثاني لم تُنجز، **إلا إذا قررت تضييق الموجة الأولى إلى المستوى الأول (SD-12)**؛ عندها تصبح «موافقة بشروط». شرط الخروج من المرحلة 4 **غير متحقق** حتى تقرر SD-12. الاعتراض الحرج RT-OBJ-001 مغلق جزئياً فقط ويُغلق بقرار SD-12. هذه التوصية **صالحة فقط** إذا: اكتملت مزامنة الأرقام، ولم تبقَ ملاحظة حرجة مفتوحة وكل ملاحظة عالية مغلقة أو معروضة عليك في §7، وأُنهيت إصلاحات السلامة D-093 وفُحصت (سجل فحص BD-06 موجود الآن بنتيجة «مغطى مع ثغرات»)، وأجبت عن SD-12. إذا لم يتحقق أي شرط من هذه، تصبح التوصية **«مرفوض — يلزم بحث إضافي»** وتُعاد الحزمة.

**ما أُنجز (وحدة التحميل فقط):** اكتشاف {{DISCOVERY_RECORDS}} منتجاً وتقنية؛ قائمة المستوى الأول {{TIER1_PRODUCTS}} منتجاً لكلٍّ منها ملف تدقيق ({{DOSSIERS_DOC_ONLY}} منها من الوثائق فقط)؛ قاعدة ميزات موحدة من {{MASTER_ROWS}} صفاً بفئة دليل لكل صف؛ مسودة خط أساس من {{BASELINE}} ميزة (غير معتمدة)؛ رد مكتوب على اعتراضات الفريق الأحمر؛ {{FR_ACTIVE}} متطلباً وظيفياً و{{PRIORITISED_TOTAL}} ميزة مرتبة الأولوية؛ {{ADRS}} قراراً معمارياً؛ خارطة طريق من R0 إلى R5؛ {{TESTS_ACTIVE}} حالة اختبار فعّالة (مكتوبة فقط، لم يُشغَّل منها شيء)؛ وتصاميم شاشات تغطي {{COV_R1A}} من ميزات R1a الظاهرة للمستخدم.

**أهم المخاطر بلغة بسيطة:** (1) عدم التسجيل لدى Google يعني أن التثبيت والتحديث سيصعبان على المستخدمين بعد بدء التطبيق العالمي للتحقق (2027)؛ (2) لم يُختبر شيء على هاتف حقيقي بعد، وحدود العمل في الخلفية على Android قد تُفشل التحميلات الطويلة؛ (3) جزء كبير من الأدلة ضعيف أو غير مقبول (نسخة 1DM+ المعدَّلة)، فالصفوف المعتمدة عليه موقوفة حتى اختبار 1DM الأصلي؛ (4) بنود قانونية كثيرة تنتظر المحامي، ولا يُطلق أي بند منها قبل رأيه المكتوب (D-089)؛ (5) كل المراجعين نماذج ذكاء اصطناعي من النوع نفسه، فقد يشتركون في الأخطاء نفسها.

**ما ليس في هذه الحزمة:** لا استنتاجات قانونية (أسئلة للمحامي فقط)؛ الدفع خارج النطاق الحالي؛ الأمن خارج بنود السلامة الأساسية في §24 مؤجَّل.

## ملخص المراحل (التفاصيل في القسم الإنجليزي §2 و§3)

| المرحلة | شرط الخروج (§27) | الحالة الآن | توصية المجلس |
|---|---|---|---|
| 1 الاكتشاف | سجلات متحقق منها، بحث مستقل، تقرير تغطية لكل فئة، موافقتك على قائمة المستوى الأول | متحقق بشروط؛ القائمة اعتمدها المجلس (D-081) وتنتظر تأكيدك؛ سجل التطبيقات حُدّث (IR7-04) | **مقبول بشروط** (ACCEPTED WITH CONDITIONS) |
| 2 التدقيق | كل ملفات المستوى الأول والثاني متحقق منها ومقبولة | المستوى الأول كامل ({{DOSSIERS_TOTAL}} ملفاً)؛ المستوى الثاني لم يُدقَّق ({{TIER2_AUDITED}} من {{TIER2_RECORDS}}) | **مرفوض كبوابة — يلزم عمل إضافي**؛ يصبح «مقبول بشروط» إذا ضيّقت الموجة الأولى إلى المستوى الأول (SD-12) |
| 3 التوحيد | ضبط الجودة ناجح، وكل ميزة لها دليل | متحقق؛ أُعيد بناء القائمة بايتاً ببايت؛ صُحِّحت تسميات فئات الدليل A/C (IR7-01، مغلق بمراجعة IR-08) | **مقبول بشروط** |
| 4 خط الأساس | مسودة صادرة وشروط الاكتمال 1–8 و10 مستوفاة | **غير متحقق حتى تقرر SD-12**: الشرط 2 يفشل لأن المستوى الثاني لم يُدقَّق؛ الشرطان 3 و8 متحققان جزئياً؛ المسودة ({{BASELINE}} ميزة) سليمة كمسودة | **مرفوض كبوابة — يلزم عمل إضافي**؛ يصبح «مقبول بشروط (مسودة)» إذا قررت SD-12 وقبلت الشرطين 3 و8 كمتحققين جزئياً |
| 5 الفريق الأحمر | رد مكتوب على كل اعتراض رئيسي؛ الشرط 9؛ اعتماد خط الأساس | الردود حُدّثت بعد المرحلتين 3–4 (IR7-05)؛ {{RT_OPEN}} مفتوحة؛ RT-OBJ-001 (حرج) مغلق جزئياً؛ لا يُعتمد خط الأساس والمرحلة 4 غير متحققة | **مرفوض كبوابة — يلزم عمل إضافي**؛ يصبح «مقبول بشروط» مع SD-12 |
| 6 الابتكار | الحقول العشرة وبحث سابق لكل فكرة | مستوفى | **مقبول بشروط** |
| 7 الجدوى | توقيعات تقنية وقانونية ومالية؛ فحص BD-06؛ قرارات التوزيع والترخيص | سجل فحص BD-06 موجود («مغطى مع ثغرات»، D-093)؛ إصلاحاته جارية ولم تُفحص بعد | **مقبول بشروط** |
| 8 المتطلبات | لكل ميزة معرّف وأولوية ومعايير واختبارات | مستوفى لـ P0 وP1؛ P2–P4 مؤجلة (D-083) | **مقبول بشروط** |
| 9 المعمارية | البدائل والمفاضلات والمخاطر لكل قرار | مستوفى | **مقبول بشروط** |
| 10 خارطة الطريق | خريطة الاعتماديات كاملة؛ لا جداول زمنية بلا سند | مستوفى؛ المدد تقديرية غير مقيسة | **مقبول بشروط** |
| تصاميم الشاشات | لكل ميزة ظاهرة للمستخدم مكان في الشاشات | متحقق في معظمه؛ يُعاد رسم S-0016 دون Deno (IR7-02) | **مقبول بشروط** |

## بماذا تبدأ البرمجة

**R0 (الأساس) أولاً:** لا ميزات للمستخدم. يشمل تجارب على الهاتف (S1، S2، S6، S7، S8، S18، S19)، واختبارات OkHttp، وقائمة مطابقة ADM الموقّعة من نتائج DT-001، وتثبيت أسماء الحزم وتوليد مفاتيح التوقيع ونسخها احتياطياً، ونموذجاً أولياً يستأنف التحميل بعد القتل المفاجئ، وقياس سرعة الفريق. **ثم R1a (نواة التحميل)** بعد خروج R0 وشروط التجميد الأربعة F-a…F-d. لن يُطلب منك تثبيت أي نسخة من المشروع قبل R0 ومراجعتها (D-083 (3)).

---

# English section

## 1. Purpose and how to use this package

This package asks the sponsor for three things: (a) the Phase 11 decision (§10 form); (b) to confirm or overrule each ruling the Board made under his delegation D-076 (§6); (c) the decisions only he can make (§7). `Sponsor_Decision_Sheet.md` is the one-page checkbox version.

Counts are tokens until the synchronisation fills them (Appendix A). Rulings are quoted from the Decision_Log; any numbers inside ruling text are left out here and can be read in the log.

## 2. What was done, phase by phase (evidence links)

Links are relative to this folder.

| Phase | What was done | Evidence |
|---|---|---|
| 0 Governance | Approved by the sponsor at 09:16 (D-073); Phase 1 authorised | [Decision_Log D-073](../00_GOVERNANCE/Decision_Log.md); [Phase_0_Final_Consolidated_Report](../00_GOVERNANCE/Phase_0_Final_Consolidated_Report.md) |
| 1 Discovery | {{DISCOVERY_RECORDS}} discovery records (tiers {{TIER1_RECORDS}} / {{TIER2_RECORDS}} / {{TIER3_RECORDS}}); blind independent search 1X and batches 1Y, 1Z; {{COVERAGE_REPORTS}} coverage reports; Verifier re-check; registries promoted ({{APP_REGISTRY}} applications, {{TECH_REGISTRY}} technologies); Tier 1 list of {{TIER1_PRODUCTS}} products ({{TIER1_RECORDS}} records) approved by the Board (D-081); discovery paused with recorded gaps (D-080); {{VERSIONS_UNKNOWN}} versions UNKNOWN | [Wave1_Discovery_Records.csv](../01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv); [Tier1_List_for_Sponsor](../01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md); [Batch_1X report](../01_COMPETITOR_DISCOVERY/Batch_1X_Independent_Search_Report.md); [1Y](../01_COMPETITOR_DISCOVERY/Batch_1Y_Report.md); [1Z](../01_COMPETITOR_DISCOVERY/Batch_1Z_Report.md); `Coverage_Report_Wave1_*.md`; [Phase1_Verifier_Recheck.csv](../01_COMPETITOR_DISCOVERY/Phase1_Verifier_Recheck.csv) |
| 2 Audits | {{DOSSIERS_TOTAL}} dossiers, one per Tier 1 product: {{DOSSIERS_FULL}} full-form, {{DOSSIERS_DOC_ONLY}} documentation-only (D-082 (3), D-086, D-087). Two independent dossier reviews (IR-03, IR-05); XDM rejected by IR-05 and redone from a clone (VR-B2); yt-dlp, qBittorrent, Cat-Catch, Xunlei corrected (VR-C2); Tier 1 evidence verification per row. Tier 2: {{TIER2_AUDITED}} of {{TIER2_RECORDS}} audited | `../02_INDIVIDUAL_AUDITS/`; [Phase_2_Dossier_Review_2](../PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review_2.md); [Phase_2_Dossier_Review](../PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md); [Tier1_Evidence_Verification.csv](../04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv); [Tier1_Verification_report](../PROJECT_CONTROL/BATCH_REPORTS/Tier1_Verification_report.md) |
| 3 Consolidation | Master imported into the project: {{MASTER_ROWS}} rows (SHA-256 `{{MASTER_SHA}}`), one evidence class per row (A {{CLASS_A}}, B {{CLASS_B}}, C {{CLASS_C}}, D {{CLASS_D}}, E {{CLASS_E}}, F {{CLASS_F}}); {{T0_ROWS}} T0 rows; QC {{QC_PASSED}} of {{QC_TOTAL}} checks, met with {{T0_EXCEPTIONS}} recorded T0 exceptions (D-088 (1)); category scheme; duplicate record; {{REPACKAGED_ROWS}} rows resting only on the repackaged 1DM+ copy marked unverified | [FEATURE_REGISTRY.csv](../PROJECT_CONTROL/FEATURE_REGISTRY.csv); [Quality_Control_Record](../04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md); [Category_Scheme](../04_MASTER_FEATURE_DATABASE/Category_Scheme.md); [Duplicate_Merge_Record](../04_MASTER_FEATURE_DATABASE/Duplicate_Merge_Record.md); [All_Features](../04_MASTER_FEATURE_DATABASE/All_Features.md) |
| 4 Baseline | Draft baseline {{BASELINE}} features (floor {{BASELINE_FLOOR}}, Android {{BASELINE_ANDROID}}, desktop-derived {{BASELINE_DESKTOP}}, specialised {{BASELINE_SPECIALISED}}, outside download managers {{BASELINE_OUTSIDE}}); built only from {{AUDITED_APPS}} full-form audited apps; class F never counted; {{UNVERIFIED_ITEMS}} unverified findings listed, none deleted. **Not approved. Phase 4 exit NOT MET pending SD-12** (`Minimum_Baseline.md` §3: condition 2 fails because Tier 2 is not audited, {{TIER2_AUDITED}} of {{TIER2_RECORDS}}; Tier 1 audits are complete; conditions 3 and 8 partly met) | [Minimum_Baseline](../04_MASTER_FEATURE_DATABASE/Minimum_Baseline.md); [Evidence_Coverage_Report](../04_MASTER_FEATURE_DATABASE/Evidence_Coverage_Report.md); [Unverified_Findings](../04_MASTER_FEATURE_DATABASE/Unverified_Findings.md) |
| 5 Red Team | {{RT_OBJECTIONS}} objections, missing-feature list, risk register ({{RISKS}} risks); written answers, refreshed after Phases 3–4 on 2026-11-19 (IR7-05): {{RT_CLOSED}} closed, {{RT_PARTLY}} partly closed, {{RT_OPEN}} open; RT-OBJ-001 (Critical) partly closed, closes only with SD-12 | [Red_Team_Report](../05_RED_TEAM/Red_Team_Report.md); [Objection_Responses](../05_RED_TEAM/Objection_Responses.md); [Red_Team_Missing_Features.csv](../05_RED_TEAM/Red_Team_Missing_Features.csv); [Risk_Register](../07_FEASIBILITY/Risk_Register.md) |
| 6 Innovation | {{INNOV_INSCOPE}} in-scope ideas, each with the ten fields; prior-art search for {{INNOV_PRIOR_ART_DONE}}; {{INNOV_SIGNATURE}} signature ideas; the project never calls an idea unprecedented | [Global_Innovation_Proposal](../06_INNOVATION/Global_Innovation_Proposal.md); [Prior_Art_Searches](../06_INNOVATION/Prior_Art_Searches.md) |
| 7 Feasibility | Technical, Android, legal-licensing, legal-restrictions, distribution and cost files; sign-off GO WITH CONDITIONS (provisional); circumvention exclusions (class (a) {{CIRC_CLASS_A}} items excluded; class (c) {{CIRC_CLASS_C}} items with counsel); counsel brief of {{COUNSEL_QUESTIONS}} questions. **BD-06 §24 check: {{BD06_STATUS}}** | [Phase_7_Signoff](../07_FEASIBILITY/Phase_7_Signoff.md); [Technical_Feasibility](../07_FEASIBILITY/Technical_Feasibility.md); [Android_Feasibility_Report](../07_FEASIBILITY/Android_Feasibility_Report.md); [Legal_Licensing_Review](../07_FEASIBILITY/Legal_Licensing_Review.md); [Legal_Restrictions_Report](../07_FEASIBILITY/Legal_Restrictions_Report.md); [Distribution_Options](../07_FEASIBILITY/Distribution_Options.md); [Circumvention_Exclusions](../07_FEASIBILITY/Circumvention_Exclusions.md); [Counsel_Brief](../07_FEASIBILITY/Counsel_Brief.md) |
| 8 Requirements | {{FP_ROWS}} rows, {{PRIORITISED_TOTAL}} prioritised (P0 {{P0}}, P1 {{P1}}, P2 {{P2}}, P3 {{P3}}, P4 {{P4}}); releases R1a {{R1A}}, R1b {{R1B}}, R2 {{R2}}, R3 {{R3}}, R4 {{R4}}, R5 {{R5}}, R5+ {{R5PLUS}}, unscheduled {{UNSCHEDULED}}; held for DT-002 {{HELD}}; legal review {{LEGAL_REVIEW}}; excluded as circumvention {{EXCLUDED_CIRC}}; {{FR_ACTIVE}} active FRs; {{NFR}} NFR IDs with the essential safety section; P2–P4 criteria and tests deferred (D-083 (2)) | [PRD](../08_PRODUCT_REQUIREMENTS/PRD.md); [Feature_Prioritization.md](../08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md) and [.csv](../08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv); [Functional_Requirements](../08_PRODUCT_REQUIREMENTS/Functional_Requirements.md); [Non_Functional_Requirements](../08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md); [Performance_Standards](../08_PRODUCT_REQUIREMENTS/Performance_Standards.md) |
| 9 Architecture | {{ADRS}} ADRs with alternatives, trade-offs and risks; D-077 carried into ADR-009/015; JVM spikes (research only, D-076 (c)) | [System_Architecture](../09_SYSTEM_ARCHITECTURE/System_Architecture.md); `../09_SYSTEM_ARCHITECTURE/ADR/`; [Database_Design](../09_SYSTEM_ARCHITECTURE/Database_Design.md); [API_Specifications](../09_SYSTEM_ARCHITECTURE/API_Specifications.md); [Performance_Engineering_Plan](../09_SYSTEM_ARCHITECTURE/Performance_Engineering_Plan.md); `/home/claude/project/SPIKES/SUMMARY.md` |
| 10 Roadmap and testing | R0–R5 with entry/exit gates; R2 split R2a {{R2A}} / R2b {{R2B}}; dependency map; tests {{TESTS}} ({{TESTS_ACTIVE}} active, {{TESTS_HELD}} held, {{TESTS_RETIRED}} retired; none executed); durations labelled as unmeasured estimates | [Development_Roadmap](../13_ROADMAP/Development_Roadmap.md); [Dependency_Map](../13_ROADMAP/Dependency_Map.md); [Release_Strategy](../13_ROADMAP/Release_Strategy.md); [Maintenance_Strategy](../13_ROADMAP/Maintenance_Strategy.md); [Testing_QA_Plan](../12_TESTING/Testing_QA_Plan.md); [Quality_Acceptance_Standards](../12_TESTING/Quality_Acceptance_Standards.md); `../03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` |
| UI/UX (Phase 8 deliverable) | {{ARTBOARDS}} screen artboards (Arabic first, with expert, English, dark, large-text, tablet and TV variants); three coverage audits by an auditor who did not draw them: user-facing coverage R1a {{COV_R1A}}, R1b {{COV_R1B}}, all releases {{COV_ALL}}. A coverage audit of mock-ups, not a usability test | [UI_UX_Specification](../11_UI_UX/UI_UX_Specification.md); [Pass 3](../11_UI_UX/Screen_Feature_Coverage_Pass3.md); [Pass 2](../11_UI_UX/Screen_Feature_Coverage_Pass2.md); [Pass 1](../11_UI_UX/Screen_Feature_Coverage.md); `../11_UI_UX/Screen_Designs/` |
| Device tests (sponsor) | DT-001…DT-004 written, combined in one plain-language guide (about {{PHONE_TEST_HOURS}} hours, an estimate); none run yet | [Sponsor_Phone_Test_Guide](../PROJECT_CONTROL/DEVICE_TESTS/Sponsor_Phone_Test_Guide.md) |

## 3. Board recommendation per phase, with §27 exit status

Verdicts below are the final independent review's (IR-07, `Final_Independent_Review_2.md` §1, 2026-11-19), carried word for word; the Board adopts them as its draft recommendation. IR-07 uses ACCEPTED WITH CONDITIONS and REJECTED — FURTHER WORK REQUIRED for phase gates. Any later review that changes a line will be carried the same way.

| Phase | §27 exit gate | Exit status now (IR-07) | Board recommendation (= IR-07 verdict) | Conditions |
|---|---|---|---|---|
| 1 Discovery | Registries verified; independent search done; coverage report per category; sponsor approves the Tier 1 list | **Met with conditions.** {{DISCOVERY_RECORDS}} records; 1X/1Y/1Z, Verifier, registries promoted; Tier 1 list approved by the Board (D-081), not yet by the sponsor. IR7-04 registry gaps fixed 2026-11-19 (Tier 1 seed rows refreshed; cited application IDs promoted, {{APP_IDS_UNRESOLVED}} unresolved) — not yet re-checked by a non-author | **ACCEPTED WITH CONDITIONS** | Sponsor confirms D-081 (§6); IR7-04 fix re-checked; {{VERSIONS_UNKNOWN}} versions UNKNOWN carried; Chinese stores NOT INVESTIGATED (D-080 (3)); SOURCE_REGISTRY, traceability matrix and evidence manifest still to be populated (IR7-04 (c)) |
| 2 Audits | Every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted | **Tier 1: met** ({{TIER1_PRODUCTS}} products: {{DOSSIERS_FULL}} audited, {{DOSSIERS_DOC_ONLY}} documentation-only; every dossier names a non-author Verifier; gate record filed under D-092 (4)). **Tier 2: {{TIER2_AUDITED}} of {{TIER2_RECORDS}}** | **REJECTED — FURTHER WORK REQUIRED** as the §27 gate. Becomes **ACCEPTED WITH CONDITIONS** the moment the sponsor narrows Wave 1 to Tier 1 (SD-12 / CP-4) | D-090 relabel of vendor-page class A in AND-001, AND-006, DSK-001, DSK-003, DSK-008 (gate record V-01; IR7-01; dossier text labels set to D / Low by PM-1 on 2026-11-19, non-author check pending); DSK-004 header names IR-06 as Verifier (D-092 (1); header fixed 2026-11-19); Tier 2 audits in the Wave 1 re-run (D-075) |
| 3 Consolidation | Database QC passed; every feature traces to evidence | **Met.** Master reproduced byte for byte by IR-07; {{MASTER_ROWS}} of {{MASTER_ROWS}} rows traced; QC checks re-derived | **ACCEPTED WITH CONDITIONS** | IR7-01 (High): class A / C labels resting only on summarising reads relabelled under D-090 and the class counts restated — CLOSED by IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 1); IR7-04 registry gaps; IR7-07 stale dossier line references; {{T0_EXCEPTIONS}} T0 exceptions closed by DT-001 |
| 4 Baseline | Draft baseline issued; completeness conditions 1–8 and 10 met | **NOT MET pending SD-12.** `Minimum_Baseline.md` §3: condition 2 fails — Tier 1 audits are complete, Tier 2 is not audited ({{TIER2_AUDITED}} of {{TIER2_RECORDS}}); conditions 3 and 8 partly met. The draft ({{BASELINE}} rows, no class F) recounts exactly and is sound as a draft | **REJECTED — FURTHER WORK REQUIRED** as a gate. Becomes **ACCEPTED WITH CONDITIONS (draft)** if the sponsor narrows Wave 1 to Tier 1 (SD-12) and accepts conditions 3 and 8 as partly met | Condition-2 wording in `Minimum_Baseline.md` §3 to be corrected by its owner (it says "Tier 1 audits incomplete … 0 pending"; the failing part is Tier 2); formal baseline approval at the Phase 5 gate; re-run on the full baseline after the other waves (D-075) |
| 5 Red Team | Every major objection answered in writing; condition 9 met; baseline formally approved | **Not met.** Answers refreshed to the current state on 2026-11-19 (IR7-05): {{RT_CLOSED}} closed, {{RT_PARTLY}} partly closed, {{RT_OPEN}} open; RT-OBJ-001 (Critical) partly closed; the baseline cannot be formally approved while the Phase 4 exit is not met | **REJECTED — FURTHER WORK REQUIRED** as a gate; the Red Team report remains accepted with conditions. Becomes **ACCEPTED WITH CONDITIONS** if the sponsor narrows Wave 1 to Tier 1 (SD-12) | RT-OBJ-001 closes only with SD-12; RT-OBJ-005 text amended by RT-1; refreshed answers re-checked by a non-author; outside reviewer question (SD-13) |
| 6 Innovation | Ten fields and a prior-art search per proposal | **Met** | **ACCEPTED WITH CONDITIONS** | Unread patents recorded; N-051 CSV note (now S-0076); re-run on the full baseline (D-075) |
| 7 Feasibility (security part DEFERRED) | Technical, legal, financial sign-offs; BD-06 §24 check; distribution and licence decisions | **Partly met.** BD-06 record exists (`07_FEASIBILITY/BD06_Safety_Coverage_Check.md`, COVERED WITH GAPS; D-093 (4) records CP-3 as done); D-093 fixes being applied; `Phase_7_Signoff.md` not yet refreshed | **ACCEPTED WITH CONDITIONS** | D-093 fix pass finished and re-checked by a non-author (§15); Phase_7_Signoff refreshed; FS-R risks merged into the Risk_Register (C-17); counsel engaged (SD-03) |
| 8 Requirements | ID, priority, criteria and tests per feature; essential safety section in NFRs | **Met for P0 and P1; P2–P4 deferred by D-083 (2)** | **ACCEPTED WITH CONDITIONS** | Counts re-synced after D-093 (tests {{TESTS}}); FR-033 / X-8 boundary for D-091 (2) (IR7-06); sponsor confirms D-083 (§6); freeze list ({{FREEZE_LIST}} rows: R1a {{FREEZE_R1A}}, R1b {{FREEZE_R1B}}) re-checked before freeze |
| 9 Architecture | Alternatives, trade-offs and risks for every major decision | **Met** ({{ADRS}} ADRs) | **ACCEPTED WITH CONDITIONS** | OkHttp tests OT-1…OT-6 at R0 exit (RT-OBJ-014); D-093 certificate rule reflected in the ADRs; failed spikes reopen the named ADR |
| 10 Roadmap | Dependency map complete; no unsupported timelines | **Met** (durations are labelled estimates) | **ACCEPTED WITH CONDITIONS** | NF-4 dependency edges; spike-request file aligned with D-083 (3); velocity measured in R0 before any R1a estimate is used |
| Screen designs (Phase 8 deliverable) | Every user-facing scheduled feature has a place | **Substantially met** ({{ARTBOARDS}} artboards) | **ACCEPTED WITH CONDITIONS** | IR7-02: redraw S-0016 without the Deno / JavaScript-challenge path (class (a), D-091 (2)); IR7-08 chip fixes |
| **11 Final approval** | All above; then the sponsor's decision | Not issuable until CP-1 is met (IR-07 §7); CP-2 met after IR-08 and the §7 listing (2026-11-19) | **APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12** (§4) | See §4 |

## 4. Overall recommendation

**APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12.** Coding may start with R0 (Foundations) only. R1a build starts only after the R0 exit and the R1a freeze conditions (§8), each passed through its own Board gate and the sponsor's decision. Phases 2, 4 and 5 are **REJECTED as gates unless the sponsor narrows Wave 1 to Tier 1 (SD-12)**; with that answer they become ACCEPTED WITH CONDITIONS (Phase 4 as a draft baseline). Without it, Tier 2 audits must be done first and the Phase 4 exit stays NOT MET.

This recommendation stands only if all four conditions precedent hold when the package is issued; if any fails, the recommendation becomes **REJECTED — FURTHER RESEARCH REQUIRED** and the package is re-issued:

| # | Condition precedent | State at IR-07 (2026-11-19), updated after IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md`) | Evidence that it holds |
|---|---|---|---|
| CP-1 | Count synchronisation finished; every token in Appendix A filled from the named file | NOT MET (tokens unfilled). The count sync of IR-08 (IR8-01, IR8-04, IR8-05: stale lines, master SHA, manifest row) was done by PM-1 on 2026-11-19; the token fill remains | Sync report; Appendix A filled |
| CP-2 | Final independent review: no Critical finding open; each High finding closed or listed in §7 for the sponsor to accept | **MET** (2026-11-19): IR7-01 (High) CLOSED by IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1); no new Critical or High; RT-OBJ-001 (Critical, partly closed) listed under SD-12 and every partly closed High item (IR4-02, R-05, RT-OBJ-003, -004, -005, -007, -010, -011, -013) listed in §7 for the sponsor to accept. At IR-07: NOT MET (IR7-01 open; seven High objections not listed) | `{{FINAL_REVIEW_FILE}}`, verdict {{FINAL_REVIEW_VERDICT}}, open Critical/High {{FINAL_REVIEW_CRIT_HIGH_OPEN}} |
| CP-3 | BD-06 Chief Architect's §24 essential-safety coverage check recorded | Record exists (COVERED WITH GAPS); D-093 fix pass re-checked by IR-08 and holds (F-7 open, F-9 and F-11 partly, as the BD-06 file records) | {{BD06_STATUS}} |
| CP-4 | Phase 2 gate: sponsor narrows Wave 1 to Tier 1 (SD-12), or Tier 2 audits are done | Open — sponsor's decision; Phases 2, 4 and 5 depend on it | §7 SD-12 answer |

Why not REJECTED outright: every phase has its deliverables in the project, the numbers behind them reproduce (IR-07 §4), the earlier blocking findings (IR4-01…IR4-04) were acted on, and R0 contains no user feature — it is where the untested assumptions (phone background limits, OkHttp, storage) get measured. Why not unconditional APPROVED: three phase gates depend on SD-12, no feature has been run on a phone, part of the evidence is weak (IR7-01), legal questions are open, and the D-093 and IR7 fixes are not yet independently checked.

## 5. What the sponsor is not asked to decide here

Already decided by the sponsor and not reopened: D-073 (Phase 0, Phase 1), D-074 (import), D-075 fast track and OD-1…OD-4, OD-6…OD-8 and D-076 (c) as read by PM-1 (all by D-078), D-076 working decisions (licence strategy (b) subject to counsel, Android System WebView, Android first with a JVM core, minSdk 26 / targetSdk 36), D-077 (no Google developer registration for now). Payment (OUT OF CURRENT SCOPE) and dedicated security research (DEFERRED) are not assessed (§25).

## 6. Board rulings under delegation D-076 — confirm or overrule

The sponsor told the team at 09:33 "Do what you and your team recommend" (D-076). The Board used that to rule on the items below so work could continue. Each is in force but can be overruled. Recommended answer for every line: **CONFIRM**.

| Ruling | One-line summary | Recommended |
|---|---|---|
| D-079 | Evidence classes: reading a closed app's files is class D (not C); "likely" inferences are D Low; vendor manuals class A, store listings class E; the repackaged 1DM+ copy is D Low and counts toward nothing | CONFIRM |
| D-080 | Wave 1 discovery closed (paused) category by category; browser extensions and Arabic carried to Wave 2; Chinese stores NOT INVESTIGATED and never called saturated; discovery no longer blocks Phases 8–11 | CONFIRM |
| D-081 | Tier 1 list approved (ADM, 1DM/1DM+, Download Navi, DAP, Turbo DM, FDM Android, Loader Droid, IDM, JDownloader 2, FDM desktop, XDM, Motrix, Persepolis, uGet, aria2, EagleGet, yt-dlp, qBittorrent, Cat-Catch, Xunlei); named Tier 2 products audited first; you may strike or add any product | CONFIRM (or name changes) |
| D-082 | A repackaged ("cracked") APK is never admissible evidence; features that get around a site's access controls can never be product functionality; "documentation-only dossier" defined | CONFIRM |
| D-083 | Checking hashes and signatures of downloads and of our own updates stays in scope, judging third-party software as malicious is DEFERRED; P2–P4 criteria and tests written when each row is scheduled; spikes are research and you are never asked to install an unreviewed build before R0 | CONFIRM |
| D-084 | Reconnecting to reset a hoster's per-IP limit is excluded (ordinary reconnect after network loss stays); N-052 DEFERRED; N-013 moved to R2a; the CSV is the source of truth for weak-evidence rows | CONFIRM |
| D-085 | Update check limited to "same signing key as the installed copy"; scheduler and script "reconnect" actions only for the user's own network | CONFIRM |
| D-086 | Documentation-only dossiers may mark a line PARTIAL (class A or E) but never INSPECTED; DAP Android and DAP desktop are separate products | CONFIRM |
| D-087 | Documentation-only PARTIAL may also rest on credible third-party evidence (class D); EagleGet is documentation-only; unconfirmed citations go to the unverified-findings file, not deleted | CONFIRM |
| D-088 | Phase 3–4 open items: out-of-scope T0 rows leave the floor, weakly evidenced T0 rows stay as recorded exceptions until DT-001; staging rows, aliases, splits and dossier widenings accepted; class F never counted; three registry additions; today's dossiers are drafts until re-checked | CONFIRM |
| D-089 | Anything sent to counsel does not ship until counsel's written opinion allows it; if counsel is silent at a freeze, it moves to the next release; spike S4 excludes challenge solving, PO tokens and impersonation | CONFIRM |
| D-090 | Class A and C need a verbatim read of the page or file (read-only clone for open source); summarised reads are D Low; XDM redone; each dossier names a Verifier who is not its author | CONFIRM |
| D-091 | Corrected dossiers' proposals accepted; imitating another client's identity or a vendor's own client is excluded; the challenge-solving part of S-0016 excluded; S-0021, S-0014 and the xdm-core snapshot go to counsel; DSK-035 added to the registry | CONFIRM |
| D-092 | Phase 2 Tier 1 gate: IR-06's review is the independent check of the VR-B2 / VR-C2 corrections (IR-06 is DSK-004's Verifier of record); a Verifier who wrote none of them (VR-D1) verifies and signs AND-001, AND-005, AND-006, DSK-001, DSK-003, DSK-007, DSK-008 and makes the small fixes; the gate record lists 15 audited applications and 5 documentation-only dossiers separately; the Tier 1 gate closes when that is done; Phase 2 exit for Tier 2 stays open (SD-12) | CONFIRM |
| D-093 | BD-06 §24 safety check (COVERED WITH GAPS): R1a offers only "allow this server once, for this download" on certificate errors, the per-site exception (S-0102) comes in R2 as an explicit opt-in showing the fingerprint; file-name containment (no '../', absolute paths or device names) is a P0 R1a requirement with a release-blocking test; archive-extraction limits get defaults now; fixes F-1…F-14 applied and cross-release tests split; CP-3 recorded as done, covered with gaps being fixed | CONFIRM (the fix pass still needs a non-author check) |

Any ruling made after D-093 (for example on the IR-07 fixes) is appended here before issue: {{LAST_RULING}}.

## 7. Decisions only the sponsor can make

| # | Decision | Why only you | Recommended answer | Blocks | Source |
|---|---|---|---|---|---|
| SD-01 | **App name and package names** (core and Extractor Pack), then signing keys generated offline by you or your release manager with two backups and one recovery test | Ownership and identity; keys must never be held by an AI agent | Choose the name and both package names now; put the name to counsel as trademark question C-03 before the public release | R0 exit 4 (keys need frozen names) | UNRESOLVED SP-B; Dependency_Map SP-2, SP-3; Development_Roadmap §4.1 |
| SD-02 | **Phone tests DT-001…DT-004** with genuine apps from Google Play only | Only a person with a phone can produce class B evidence | Run Part 1 (ADM, DT-001) first; the rest as time allows (about {{PHONE_TEST_HOURS}} hours, estimate) | DT-001 is an R1a freeze condition; DT-002 gates the {{HELD}} held rows | Sponsor_Phone_Test_Guide; UNRESOLVED SP-D |
| SD-03 | **Engage counsel** and hand over the Counsel Brief ({{COUNSEL_QUESTIONS}} questions; {{COUNSEL_R1A}} of them block R1a) | Engaging a lawyer is your act; the project gives no legal conclusions | Engage counsel during R0 | R1a public release questions; R4 (Extractor Pack) | Counsel_Brief; UNRESOLVED SP-C; D-089 |
| SD-04 | **ByeDPI-type DPI-circumvention transport (RTF-0005)** | A product-direction choice the team may not make for you | Keep it OUT; a user's own external app can still sit behind the ordinary SOCKS5 proxy setting | Nothing scheduled | UNRESOLVED SP-A; Circumvention_Exclusions §3; Counsel_Brief Annex B; RR-RT-21 |
| SD-05 | **Scope of the second requirements document** | Only you know what it is; the files give no detail | State its scope (or send it) so it is traced into the requirement matrix before the R1a freeze | Traceability (§16) | UNRESOLVED SP-G |
| SD-06 | **D-077 revisit date** (Google developer registration) | D-077 is your decision | Set a dated revisit point before the first public release; the Board suggests reviewing it at the R1a freeze | R0 exit 4 requires the date | UNRESOLVED SP-I; Release_Strategy RS-D3 |
| SD-07 | **Chinese-store searches** (Huawei AppGallery, Xiaomi, Coolapk, HarmonyOS NEXT, Tencent) | Needs a person with a device or a readable source | Accept them as NOT INVESTIGATED for Wave 1 for now (never reported as saturated); arrange a helper with a Chinese phone when one is available | Coverage completeness only | UNRESOLVED SP-E; D-080 (3) |
| SD-08 | **IDM screenshots on Windows** (trial install) | Needs a Windows PC; no test request exists yet | Do it if a Windows PC is available; the team writes the request first | Evidence for IDM rows (now NOT CHECKED); not an R0/R1a gate in the roadmap | UNRESOLVED SP-H; DSK-001 dossier |
| SD-09 | **OD-5: default speed floor and watchdog window** | Left open by you in D-078 | Decide after the device spikes S6–S8 and S18 | R1a engine defaults | UNRESOLVED SP-F; Overnight_Open_Decisions |
| SD-10 | **RS-Q7: is a free limited-distribution Google account (no ID, no fee, small device cap) compatible with D-077?** | Interprets your own decision | Your call; the closed test can run by direct APK either way | Before the R1a closed test | Release_Strategy RS-Q7, V4 |
| SD-11 | **Device set:** which phones you can actually test on, and whether Huawei (no Google services) is included | Only you know your devices | List the phones now | R0 exit 9; every device-dependent exit | Development_Roadmap §4.1 exit 9; PRD Q3, Q7 |
| SD-12 | **Phase 2 gate for Wave 1:** accept it on the Tier 1 dossiers, with Tier 2 audits ({{TIER2_AUDITED}} of {{TIER2_RECORDS}} done) moved to the Wave 1 re-run (D-075). This one answer decides three gates: Phases 2, 4 and 5 are **REJECTED as gates unless you narrow Wave 1 to Tier 1**; with it they become ACCEPTED WITH CONDITIONS (Phase 4 exit: **NOT MET pending SD-12**, then met as a draft with conditions 3 and 8 partly met). Items that close or convert with it: **RT-OBJ-001 (Critical, partly closed)** — baseline gate fails §21 condition 2 only on Tier 2; **IR4-02 (High, partly closed)** — Tier 2 without dossiers | §27 names every Tier 2 dossier; only you can narrow a gate | Narrow it, recorded as an exception | CP-2 and CP-4 of this package; Phases 2, 4, 5 gates | IR-07 §1, §2.2, §7 (`Final_Independent_Review_2.md`); `Minimum_Baseline.md` §3; Research_Standards §27 |
| SD-13 | **Outside reviewer:** should a human, or a differently built reviewer, check the Critical objections? | Cost and choice of reviewer are yours | Recommended for the R1a freeze, not required for R0 | Independence (RT-OBJ-018, RR-RT-25) | Objection_Responses RT-OBJ-018; Risk_Register RR-RT-25 |

**Critical and High items listed for the sponsor (CP-2, IR-07 §7; completed for IR-08 finding IR8-03).** None is new Critical; IR-08 found no new Critical or High. The sponsor is asked to accept the residues below or to wait for their fix.

| Item | Severity | Status (IR-07; IR-08 where named) | What closes it |
|---|---|---|---|
| RT-OBJ-001 Baseline gate fails §21 | Critical | PARTLY closed | SD-12 (above); then the Phase 4 and 5 gates |
| IR4-02 Tier 1 / Tier 2 without dossiers | High | PARTLY closed (Tier 1 done; Tier 2 open) | SD-12; DSK-004 Verifier line (D-092 (1); fixed 2026-11-19) |
| R-05 Seven dossiers without Verifier | High | PARTLY closed (Verifier signed; D-090 vendor-page residue in the text of AND-001, AND-006, DSK-001, DSK-003, DSK-008 — IR-08) | Dossier text labels set to class D, Low (PM-1, 2026-11-19); non-author check of that edit |
| IR7-01 D-090 not applied to Tier 1 evidence classes | High | **CLOSED** (IR-08, `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 1: relabel and class counts verified; 15 verbatim records and 25 relabelled records sampled) | Closed — nothing for the sponsor to accept |
| RT-OBJ-003 About 245 rows are UI strings or permission names | High | PARTLY CLOSED (`05_RED_TEAM/Objection_Responses.md` §2, §5) | Census against the ≈245 estimate (CB, PR) |
| RT-OBJ-004 Duplicate features inside T0 mapped to different FRs | High | PARTLY CLOSED (Objection_Responses §2, §5) | 4 overlaps (B-0579, C-0062, C-0142, C-0206) resolved in wording (CB) |
| RT-OBJ-005 FDM, Turbo DM and torrent merge matches never reviewed | High | PARTLY CLOSED — fixed in substance; report text not amended (Objection_Responses §2, §5) | RT-1 amends the "never reviewed" text in `Red_Team_Report.md` |
| RT-OBJ-007 T0 rows ADM lacks, non-features and unbuildable claims | High | PARTLY CLOSED (Objection_Responses §2, §5) | Sponsor phone test DT-001 ({{T0_EXCEPTIONS}} T0 exceptions) |
| RT-OBJ-010 Access-control evasion scheduled as features | High | PARTLY CLOSED (Objection_Responses §2, §5; IR7-02 CLOSED by IR-08) | Per-row legal class (Team P); IR7-06, IR7-09 (CB, PR); counsel (SD-03) |
| RT-OBJ-011 Requirements and tests cover bundles; P2–P3 untested | High | PARTLY CLOSED (Objection_Responses §2, §5) | 4 P1 facet cases; P2–P4 criteria and tests when scheduled (D-083 (2)) (CQO / Team K) |
| RT-OBJ-013 Android limits known but untested on core scenarios | High | PARTLY CLOSED (Objection_Responses §2, §5) | Device spikes S6–S8 (sponsor); overlay text (AR / UX lead) |

Open for the release manager, not the sponsor: RS-Q8 (whether Brazil is among the first enforcement countries) — read Google's page in full before the first public release.

## 8. What coding starts with

Coding of the product starts only after the sponsor's Phase 11 decision (SP-1). Spikes already run were throwaway JVM research (D-076 (c), D-083 (3)) and are not product code.

**R0 — Foundations (no user features).** Entry: Phase 11 approval by the sponsor. Exit (all required; Development_Roadmap §4.1):
1. Written verdicts for the R0-gated spikes: S1, S2 device part, S6, S7, S8, S18, S19, and OkHttp tests OT-1…OT-6.
2. Signed ADM parity list for R1a from DT-001; T0 rows without ADM evidence re-tiered or closed.
3. Licence scan of the R1a dependency set (all permissive). Counsel's opinion on the Extractor Pack is requested in R0 but gates R4.
4. Package names frozen; signing keys generated and backed up in two places, recovery tested once; no developer registration (D-077); D-077 revisit date set (SD-01, SD-06).
5. Prototype: a segmented download resumes after a forced kill on three storage back-ends.
6. Performance thresholds fixed from S18.
7. The R0-relevant ADRs re-read against the spike verdicts; each accepted or reopened.
8. Engineering base: module-graph check, CI with licence scan, SBOM, 16 KB alignment, fault-injection server, reference devices and media.
9. Device set declared (SD-11).
10. Velocity measured, and R1a re-estimated from it.

**R1a — Download core** ({{R1A}} rows, {{R1A_FRS}} FRs). Entry: R0 exit met, and all four freeze conditions:

| # | Freeze condition |
|---|---|
| F-a | Velocity measured in R0 and the R1a estimate redone from it |
| F-b | Device results of S6 and S7 (background survival, six-hour limit) and DT-001 in hand |
| F-c | The weak-evidence P0 freeze list ({{FREEZE_LIST}} rows) re-checked or closed, including the recorded T0 exceptions of D-088 (1) |
| F-d | A beta route that needs no Google registration (direct APK; limited distribution only if SD-10 allows) |

No row whose only evidence is the repackaged 1DM+ copy enters R1a (D-079 (5)); no item awaiting counsel ships without counsel's written opinion (D-089). R1b (torrent, browser, streams) follows with its own gate.

## 9. Risks the sponsor should know

| # | Risk (plain words) | Effect | What is done about it | Source |
|---|---|---|---|---|
| K-1 | No Google developer registration (D-077) | From the global rollout (2027) users need extra steps to install; updates can fail; Google Play and participating stores closed; package-name squatting possible | Updater fallback to the download page; keys kept so registration stays possible; dated revisit (SD-06) | RR-RT-04, RR-RT-05; Release_Strategy RS-R1; FS-R1 |
| K-2 | Nothing has run on a real phone | Android background limits may stop long or scheduled downloads | Device spikes S6–S8 are R1a freeze conditions; visible fallbacks required | RR-RT-12, RR-RT-13; Development_Roadmap §4.0 |
| K-3 | Weak or inadmissible evidence | Building features competitors do not have, or wrong parity | {{REPACKAGED_ROWS}} repackaged-source rows marked unverified and held ({{HELD}}); class F ({{CLASS_F}}) never counted; R1a freeze list | D-079, D-082, D-088; Unverified_Findings |
| K-4 | Legal questions open | Some features may never ship; licence model depends on counsel | Nothing sent to counsel ships before a written opinion (D-089); circumvention excluded (D-082 (2)) | Counsel_Brief; Circumvention_Exclusions |
| K-5 | All reviewers are the same kind of AI model | Shared blind spots | Fresh reviewers per round; outside reviewer question (SD-13) | RR-RT-25; LIM-1 |
| K-6 | Estimates unmeasured; one developer, one sponsor | Schedule slips; single points of failure | Velocity pilot in R0; second key holder | RR-RT-17 |
| K-7 | Device-lab exit criteria may exceed the phones available | R1a gate may not close | Declared device set (SD-11); reduced matrix with recorded risk | RR-RT-18 |
| K-8 | Network stack unproven (OkHttp not yet run; a JDK client leaked past a SOCKS proxy in a spike) | Traffic leak for users relying on a proxy | OT-1…OT-6 at R0 exit; proxy conformance test per transport | RR-RT-15; ADR-002, ADR-019 |
| K-9 | Third-party engines change or stop (yt-dlp, torrent library, FFmpeg build) | Breakage after release | Pinned versions, fallbacks per ADR, maintenance time | RR-RT-16 |
| K-10 | Coverage gaps (Chinese stores, extensions, Arabic regional apps, Tier 2 not audited) | Missed competitor features | Recorded as gaps, never as saturation; Wave 1 re-run (D-075) | D-080; Evidence_Coverage_Report |
| K-11 | Phases 5 onward will be re-run on the full baseline after the other waves (D-075) | Requirements and roadmap may change after R0 starts | R0 has no user features; each release has its own gate | D-075; RT-OBJ-001 |

## 10. Decision form (one page)

**Phase 11 — Final Board Approval, download module (Wave 1 fast track)**
Board recommendation: **APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12**, subject to CP-1…CP-4 (§4). Phase verdicts (IR-07): Phases 1, 3, 6, 7, 8, 9, 10 and screen designs ACCEPTED WITH CONDITIONS; Phases 2, 4 and 5 REJECTED — FURTHER WORK REQUIRED as gates unless the sponsor narrows Wave 1 to Tier 1 (SD-12). Phase 4 exit: NOT MET pending SD-12.

**A. Sponsor's decision (tick one)**

- [ ] **APPROVE** — coding may start with R0; R1a still needs its own gate.
- [ ] **APPROVE WITH CONDITIONS** — coding of R0 only, on the conditions in §4 and §8, plus any I add here: ______________________________
- [ ] **REJECT** — no coding; further research required. Reason or work wanted: ______________________________

**B. Board rulings under D-076 (§6)**

- [ ] I confirm all rulings D-079…D-093{{LAST_RULING_SUFFIX}}.
- [ ] I confirm all except (write the ruling and what you want instead): ______________________________

**C. Sponsor-only decisions (§7)** — answer on `Sponsor_Decision_Sheet.md` (SD-01…SD-13).

**D. Not asked:** payment (OUT OF CURRENT SCOPE); security beyond §24 (DEFERRED); legal conclusions (counsel only).

Sponsor: ______________________  Date and time (Asia/Aden): ______________________

---

## Appendix A. Placeholder tokens

Fill every token from the file named, at the same moment, after the count synchronisation ends. Paths are relative to `/home/claude/project/BEYOND_ADM/` unless absolute. "FP CSV" = `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv`; "registry" = `PROJECT_CONTROL/FEATURE_REGISTRY.csv`; "test inventory" = `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` (or the canonical `Test_Case_Inventory.csv` if the sync promotes it). Counts by script (`python3 -I`, `csv` module), not from prose, except where the method says "as stated in".

| Token | Source file | How to compute |
|---|---|---|
| `{{DISCOVERY_RECORDS}}` | `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` | Count of unique `record_id` |
| `{{TIER1_RECORDS}}` / `{{TIER2_RECORDS}}` / `{{TIER3_RECORDS}}` | same | Count of rows with `provisional_tier` = 1 / 2 / 3 |
| `{{TIER1_PRODUCTS}}` | `01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md`; D-081 | Number of products on the approved list (Tier 1 records less engine-only rows such as TEC-010) |
| `{{VERSIONS_UNKNOWN}}` | Wave1_Discovery_Records.csv | Rows with `current_version` = UNKNOWN |
| `{{COVERAGE_REPORTS}}` | `01_COMPETITOR_DISCOVERY/` | Number of `Coverage_Report_Wave1_*.md` files |
| `{{APP_REGISTRY}}` | `PROJECT_CONTROL/APPLICATION_REGISTRY.csv` | Data rows |
| `{{APP_IDS_UNRESOLVED}}` | `PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `APPLICATION_REGISTRY.csv`; `TECHNOLOGY_REGISTRY.csv` | Distinct IDs in `source_app_ids` (split on ";", ignoring "none (document or standard)") that are in neither registry's first column (IR7-04 (b); 0 expected) |
| `{{TECH_REGISTRY}}` | `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` | Data rows |
| `{{DOSSIERS_TOTAL}}` | `02_INDIVIDUAL_AUDITS/**` | Dossier files (exclude `_Dossier_Template.md`); must cover every Tier 1 product |
| `{{DOSSIERS_FULL}}` / `{{DOSSIERS_DOC_ONLY}}` | dossier headers; `04_MASTER_FEATURE_DATABASE/Evidence_Coverage_Report.md` §1 | Dossiers without / with the "documentation-only" label (D-082 (3), D-086, D-087) |
| `{{AUDITED_APPS}}` | Evidence_Coverage_Report.md §1 | "Audited (full-form dossier, counted)" |
| `{{TIER2_AUDITED}}` | Evidence_Coverage_Report.md §1; dossiers | Tier 2 records with a dossier |
| `{{MASTER_ROWS}}` | registry | Data rows; must equal rows of `/home/claude/out/baseline_master.csv` and `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` (stop and report if not) |
| `{{MASTER_SHA}}` | `/home/claude/out/baseline_master.csv` | First 8 hex characters of SHA-256 followed by "…" |
| `{{CLASS_A}}` `{{CLASS_B}}` `{{CLASS_C}}` `{{CLASS_D}}` `{{CLASS_E}}` `{{CLASS_F}}` | registry | Rows per value of `evidence_class` (B is 0 until a sponsor device test is filed) |
| `{{T0_ROWS}}` | registry | Rows with `tier` = T0 |
| `{{REPACKAGED_ROWS}}` | registry | Rows whose `verification_status` contains "repackaged" |
| `{{QC_PASSED}}` / `{{QC_TOTAL}}` | `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md` | Checks passed / checks run, as stated in its verdict and check table |
| `{{T0_EXCEPTIONS}}` | Quality_Control_Record.md §1; D-088 (1) | Recorded T0 exceptions still open |
| `{{BASELINE}}` | `04_MASTER_FEATURE_DATABASE/Minimum_Baseline.csv` | Rows with `in_draft_baseline` = YES |
| `{{BASELINE_FLOOR}}` `{{BASELINE_ANDROID}}` `{{BASELINE_DESKTOP}}` `{{BASELINE_SPECIALISED}}` `{{BASELINE_OUTSIDE}}` | same | Rows with YES per `baseline_layer`: FLOOR (in ADM) / ANDROID COMPETITIVE / DESKTOP-DERIVED / SPECIALISED TOOLS / OUTSIDE DOWNLOAD MANAGERS |
| `{{UNVERIFIED_ITEMS}}` | `04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv` | Data rows |
| `{{RT_OBJECTIONS}}` | `05_RED_TEAM/Red_Team_Report.md` | Number of RT-OBJ-### objections |
| `{{RT_CLOSED}}` / `{{RT_PARTLY}}` / `{{RT_OPEN}}` | `05_RED_TEAM/Objection_Responses.md` §2 summary table (refreshed 2026-11-19 after Phases 3–4, IR7-05), or a later review's objection table if newer | Objections RT-OBJ-001…021 with status CLOSED / PARTLY CLOSED / OPEN in the "Status now" column |
| `{{RISKS}}` | `07_FEASIBILITY/Risk_Register.md` | Register rows (RR-… plus any FS-R rows merged in) |
| `{{INNOV_INSCOPE}}` | `06_INNOVATION/Global_Innovation_Proposal.md`, `Prior_Art_Searches.md` | In-scope ideas |
| `{{INNOV_PRIOR_ART_DONE}}` | Prior_Art_Searches.md | Ideas with a recorded prior-art verdict |
| `{{INNOV_SIGNATURE}}` | Global_Innovation_Proposal.md (signature list) | Ideas on the signature list |
| `{{COUNSEL_QUESTIONS}}` | `07_FEASIBILITY/Counsel_Brief.md` | Number of `### C-` question headings |
| `{{COUNSEL_R1A}}` | Counsel_Brief.md §3 | Questions under "Questions blocking R1a" |
| `{{CIRC_CLASS_A}}` / `{{CIRC_CLASS_C}}` | `07_FEASIBILITY/Circumvention_Exclusions.md` §3 | Items in class (a) / class (c) |
| `{{BD06_STATUS}}` | BD-06 check record (if created); `07_FEASIBILITY/Phase_7_Signoff.md` line "Chief Architect's §24 …"; `08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md` coverage note | "DONE (file, date)" or "NOT DONE". If NOT DONE, CP-3 fails |
| `{{FP_ROWS}}` | FP CSV | Data rows |
| `{{PRIORITISED_TOTAL}}` | FP CSV | Rows with `priority` in P0–P4 |
| `{{P0}}` … `{{P4}}` | FP CSV | Rows per `priority` value P0, P1, P2, P3, P4 |
| `{{R1A}}` `{{R1B}}` `{{R2}}` `{{R3}}` `{{R4}}` `{{R5}}` `{{R5PLUS}}` | FP CSV | Prioritised rows whose `release_phase` starts with "R1a", "R1b", "R2", "R3", "R4", "R5 (", "R5+" |
| `{{R2A}}` / `{{R2B}}` | `13_ROADMAP/Development_Roadmap.md` §3.2 and §8 (count sync) | R2a / R2b row totals (by the roadmap's split rule) |
| `{{UNSCHEDULED}}` | FP CSV | `release_phase` starts with "Unscheduled" |
| `{{HELD}}` | FP CSV | `release_phase` starts with "Held pending DT-002" |
| `{{LEGAL_REVIEW}}` | FP CSV | `release_phase` starts with "Not scheduled — legal review" |
| `{{EXCLUDED_CIRC}}` | FP CSV | `priority` = "EXCLUDED (access-control circumvention)" |
| `{{FR_ACTIVE}}` | `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` + FP CSV | FR blocks with at least one listed prioritised row (IR-04 method: check both directions) |
| `{{R1A_FRS}}` | FP CSV | Distinct `fr_id` among R1a prioritised rows |
| `{{NFR}}` | Non_Functional_Requirements.md | Distinct NFR-… IDs |
| `{{FREEZE_LIST}}` / `{{FREEZE_R1A}}` / `{{FREEZE_R1B}}` | `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` (latest freeze-list section, now §18.3); Development_Roadmap §4.2 F-c | Rows on the R1a/R1b weak-evidence freeze list: total / R1a / R1b |
| `{{ADRS}}` | `09_SYSTEM_ARCHITECTURE/ADR/` | Number of `ADR-*.md` files |
| `{{TESTS}}` | test inventory | Data rows |
| `{{TESTS_ACTIVE}}` / `{{TESTS_HELD}}` / `{{TESTS_RETIRED}}` | test inventory | Rows with `status` = PLANNED / HELD / RETIRED |
| `{{ARTBOARDS}}` | latest `11_UI_UX/Screen_Feature_Coverage_Pass*.md` (now Pass 3, "Inputs") | Number of artboards audited |
| `{{COV_R1A}}` / `{{COV_R1B}}` / `{{COV_ALL}}` | same, §1 table | "Covered %" for R1a / R1b / all releases (user-facing rows) |
| `{{PHONE_TEST_HOURS}}` | `PROJECT_CONTROL/DEVICE_TESTS/Sponsor_Phone_Test_Guide.md`, "Time estimate" | Total estimated hours, with the range given there; keep the word "estimate" |
| `{{FINAL_REVIEW_FILE}}` | `PROJECT_CONTROL/BATCH_REPORTS/` | File name of the final independent review that follows the sync |
| `{{FINAL_REVIEW_VERDICT}}` | that file, verdict table | Its Phase 11 recommendation, quoted |
| `{{FINAL_REVIEW_CRIT_HIGH_OPEN}}` | that file, findings table | Open Critical and open High findings, as "n Critical / m High" |
| `{{LAST_RULING}}` | `00_GOVERNANCE/Decision_Log.md` | "None after D-093", or one table row per later Board ruling under D-076, added to §6 |
| `{{LAST_RULING_SUFFIX}}` | same | Empty if no ruling after D-093; otherwise ", D-094…D-nnn" |

After filling: change the Status line to "DRAFT — counts synced, awaiting final review" (then to the issued status after the review), and re-run a search for `{{` to confirm none is left, in this file and in `Sponsor_Decision_Sheet.md`.

## Correction log

| Date | By | Change | Reason |
|---|---|---|---|
| 2026-11-19 | Board secretary with PM-1 | Status, inputs and limits updated; §3 verdicts replaced by IR-07's word for word (Phases 2, 4, 5 REJECTED — FURTHER WORK REQUIRED as gates unless SD-12; all others ACCEPTED WITH CONDITIONS; screen-design row added); Phase 4 exit shown as NOT MET pending SD-12 (§2, §3); §4 recommendation "APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12" with CP states at IR-07; D-092 and D-093 added to §6 and to the §10 confirmation line; RT-OBJ-001 (Critical, partly closed) and IR4-02 listed under SD-12, Critical/High list added to §7; Arabic summary and phase table aligned; token `{{APP_IDS_UNRESOLVED}}` added to Appendix A; `{{LAST_RULING}}` rules moved to "after D-093". All counts stay tokens | IR-07 finding IR7-03 and CP-2 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_2.md` §1, §3, §7) |
| 2026-11-19 | PM-1 | §7: the seven partly closed High objections RT-OBJ-003, -004, -005, -007, -010, -011, -013 listed (owners from Objection_Responses §5); IR7-01 row marked CLOSED citing `Final_Independent_Review_3.md`; R-05 and IR4-02 rows updated for the dossier text fixes. §4: CP-2 set to MET (IR-08 closed IR7-01; every partly closed High item now in §7); CP-1 and CP-3 cells updated (sync pass done, tokens still unfilled; D-093 re-checked by IR-08). Status, inputs (IR-08 added) and limits updated; §3 rows 2, 3, 11 and the Arabic phase row updated for IR7-01. Tokens kept as tokens | IR-08 finding IR8-03 and CP-2 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §2, §4) |
