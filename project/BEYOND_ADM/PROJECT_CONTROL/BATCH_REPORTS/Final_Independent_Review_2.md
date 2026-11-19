# Final Independent Review 2 — Phases 1 to 10 and screen designs (download module, fast track D-075)

| Field | Value |
|---|---|
| Phase | Final independent review before the Phase 11 package (`14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md`, conditions CP-1…CP-4). Covers the work logged in `/home/claude/project/AUTONOMOUS_PLAN.md` after IR-04 (19:47, 18 Nov): correction round 4, the 12 new Tier 1 dossiers, Phases 3–4 build, D-088 and D-091 syncs, Objection_Responses, Counsel_Brief, screen designs and coverage passes 1–3, dossier reviews 2–3, VR-D1, BD-06 |
| Reviewer | IR-07, a freshly started agent. It wrote none of the reviewed files, took part in no earlier review or correction, and received no author reasoning beyond the files themselves |
| Date | 2026-11-19, 01:50–02:05 (Asia/Aden) |
| Status | Reviewer's report. Recommendations only: the Board decides each gate, then the sponsor (Research_Standards §27, D-007). Nothing here is a Board or sponsor decision |
| Governance applied | Research_Standards §2, §8, §11, §15, §16, §21, §23, §24, §25, §27; Decision_Log D-073, D-076–D-078 (sponsor) and D-079–D-093 (Board under D-076) |
| Findings tracked | IR4-01…IR4-12; every finding IR-04 left PARTLY CLOSED or OPEN (P17-F, C-, DR-F-, RT-OBJ-, P8-F-, N-, NF-); IR-06 R-01…R-06 (`Phase_2_Dossier_Review_3.md`) |
| Method | Evidence, not correction logs. Read-only Python (`python3 -I`, scripts in `/tmp/ir07`, outside the tree). Full re-run of a copy of `/home/claude/work/merge.py` writing to `/tmp`. Censuses where cheap (FR mapping both ways, tests, circumvention classes, screen tags against `Feature_Prioritization.csv`, dossier line references, override application). Stratified random samples with fixed seeds (registry rows seed 20261119; staging rows seed 107; overrides seed 91; screen tags seed 1515). Verbatim re-reads: 4 JDownloader source files and 1 uGet file by `curl` from raw.githubusercontent.com; qBittorrent clone `/home/claude/clones/vrc2_qBittorrent*` read with `grep`. Web: 2 WebFetch reads (summarising, so they count as class D under D-090), vendor sites refused `curl` (proxy 403) |
| Limits | Same underlying model as every author (§15 standing disclosure); the project controller wrote the brief. Samples are samples. Three other agents were writing while I read: the screen-row agent (all `11_UI_UX/Screen_Designs/*.html` rewritten at 01:48), VR-D1 (seven dossiers and `Phase2_Tier1_Gate_Record.md`, 01:54–01:58) and a D-093 safety-fix team (`Functional_Requirements.md` and `Test_Case_Inventory_staging.csv` at 02:00–02:01). Where a count moved during the review the table says so. Nothing was installed, built or run. No project file other than this report was written |

## ملخص بالعربية

راجعتُ كل ما أُنجز بعد المراجعة IR-04 بالأدلة لا بسجلات التصحيح. **الأرقام سليمة:** أعدتُ بناء القائمة الرئيسية بالسكربت فخرجت مطابقة بايتاً ببايت (2,845 صفاً، البصمة ‎bc829411…7a00‎، 2,816 تعديلاً مطبَّقاً)، والنسخة داخل المشروع وبيان الملفات مطابقان؛ الفئات A ‏670 / C ‏200 / D ‏950 / E ‏107 / F ‏918، وT0 ‏467، وخط الأساس 1,267؛ ملف الأولويات 2,970 صفاً منها 2,690 مرتَّبة بنفس توزيع الأولويات والإصدارات المذكور في PRD وخارطة الطريق وملف الحالة؛ الربط بين الصفوف والمتطلبات سليم في الاتجاهين (383 متطلباً، صفر أخطاء)؛ السجل 514 تطبيقاً؛ أسئلة المحامي 34. **لا شيء من الفئة (a) مجدول**، و**لا شيء يشترط التسجيل لدى Google**. لكن: (1) **قرار المجلس D-090 لم يُطبَّق على سجلات التحقق من الفئة الأولى**: 313 صفاً من الفئة A و83 من الفئة C تستند فقط إلى قراءات WebFetch الملخِّصة (و100 صف A أخرى إلى سجلات الاستيراد بطريقة قراءة غير مسجلة)، فيجب أن تصبح D منخفضة الثقة؛ الحقائق التي أعدتُ قراءتها حرفياً صحيحة كلها (6 من 6)، فالخطأ في التصنيف لا في المضمون — هذا الاكتشاف الوحيد بدرجة «عالٍ». (2) شاشة SettingsMedia ما زالت تعرض مسار Deno لحل تحديات JavaScript، وهو من الفئة (a) بقرار D-091. (3) المرحلة 4 نفسها تقول إن شرط الاكتمال 2 «غير متحقق»، بينما مسودة الحزمة تقول إن الشروط متحققة. (4) أثناء المراجعة غيّر فريق إصلاحات السلامة (D-093) ملف المتطلبات وملف الاختبارات (1,138 ← 1,151 حالة)، فصارت أرقام الحزمة قديمة وهذه التغييرات لم يراجعها أحد بعد. **التوصية: لا يستطيع المجلس إصدار حزمة المرحلة 11 الآن**: CP-1 غير متحقق (86 سطراً فيها رموز فارغة)، وCP-2 غير متحقق (اكتشاف عالٍ مفتوح، والاعتراض الحرج RT-OBJ-001 معلّق على قرار الراعي SD-12)، وCP-3 صار له سجل (BD-06 «مغطى مع ثغرات») لكن إصلاحاته جارية. الإصلاحات صغيرة ويمكن إنجازها في جولة واحدة ثم فحص قصير من مراجع آخر.

## 1. Verdict table (§27 exit, decided now)

| Phase | §27 exit gate | Exit met now? | Recommended verdict | Conditions / reasons |
|---|---|---|---|---|
| **1 Discovery** | Registries verified; independent search; coverage per category; sponsor approves Tier 1 list | Met with conditions: 661 records (21 / 137 / 503), 1X/1Y/1Z, Verifier, registries promoted (514 apps, 46 tech); Tier 1 list approved by the Board (D-081), not yet by the sponsor | **ACCEPTED WITH CONDITIONS** | Sponsor confirms D-081; IR7-04 (live registry holds stale seed rows for 17 Tier 1 products and lacks 141 app IDs that feature rows cite); 552 / 661 versions UNKNOWN carried; Chinese stores NOT INVESTIGATED (D-080) |
| **2 Audits** | Every Tier 1 and Tier 2 dossier verified, cross-reviewed, accepted | Tier 1: met (20 products, 15 full + 5 documentation-only; every dossier now names a non-author Verifier; gate record filed 01:58). Tier 2: 0 of 137 | **REJECTED — FURTHER WORK REQUIRED** as the §27 gate. Becomes **ACCEPTED WITH CONDITIONS** the moment the sponsor narrows Wave 1 to Tier 1 (SD-12 / CP-4) | VR-D1 edits spot-checked here (§6) and hold; D-090 relabel of vendor-page class A in AND-001, AND-006, DSK-001, DSK-003, DSK-008 (gate record V-01; IR7-01) |
| **3 Consolidation** | Database QC passed; every feature traces to evidence | Met: master reproduced byte for byte; 2,845 / 2,845 rows traced; 18 QC checks re-derived where scriptable, all agree | **ACCEPTED WITH CONDITIONS** | IR7-01 (class A/C labels not D-090-compliant for 396 rows, 100 more undetermined); IR7-04 (registry referential gaps); IR7-07 (87 stale dossier line references) |
| **4 Baseline** | Draft baseline issued; §21 conditions 1–8 and 10 met | **Not met by its own record**: `Minimum_Baseline.md` §3 "Phase 4 exit (conditions 1–8 and 10): NOT MET — condition 2 fails"; conditions 3 and 8 PARTLY. The draft (1,267 rows) itself recounts exactly and excludes class F | **REJECTED — FURTHER WORK REQUIRED** as a gate; the draft baseline is sound as a draft. Becomes **ACCEPTED WITH CONDITIONS (draft)** if the sponsor narrows Wave 1 (SD-12) and accepts conditions 3 and 8 as partly met | Package must say "not met" (IR7-03); condition-2 wording "Tier 1 audits incomplete … 0 pending" is self-contradictory — the failing part is Tier 2 |
| **5 Red Team** | Every major objection answered in writing; condition 9 met; baseline formally approved | Not met: answers exist, but `Objection_Responses.md` (20:15) was not refreshed after Phases 3–4 and still shows RT-OBJ-001/006/008/016 "nothing fixed"; the baseline cannot be formally approved while Phase 4 is not met | **REJECTED — FURTHER WORK REQUIRED** as a gate; the Red Team report remains accepted with conditions | Refresh Objection_Responses to the evidence in §3.4 here (IR7-05); RT-OBJ-001 (Critical) closes only with SD-12; amend RT-OBJ-005 text |
| **6 Innovation** | Ten fields and prior-art search per proposal | Met (not re-examined beyond residues; nothing found changed since IR-04) | **ACCEPTED WITH CONDITIONS** | 2 patents unread; N-051 CSV note stale (it is now S-0076); re-run on the full baseline (D-075) |
| **7 Feasibility** | Technical, legal, financial sign-offs; BD-06 §24 check; distribution and licence decisions | Partly met: BD-06 record now exists (`07_FEASIBILITY/BD06_Safety_Coverage_Check.md`, 01:51, "COVERED WITH GAPS", self-check disclosed); D-093 fixes being applied while I read; `Phase_7_Signoff.md` still says the check is "Not done" and that no Risk_Register exists | **ACCEPTED WITH CONDITIONS** | D-093 fix pass finished and re-checked by a non-author (§15); Phase_7_Signoff refreshed; FS-R1…R14 into Risk_Register (C-17) |
| **8 Requirements** | ID, priority, criteria, tests; essential-safety section in NFRs | Met for P0/P1; P2–P4 deferred by D-083 (2). Recount exact (§4); NFR-SAF-01…06 present | **ACCEPTED WITH CONDITIONS** | Re-sync counts after D-093 (tests 1,138 → 1,151 during this review); FR-033/X-8 boundary for D-091(2) (IR7-06); NF-1/NF-3/N-1 residues; sponsor confirms D-083 (2) |
| **9 Architecture** | Alternatives, trade-offs, risks per major decision | Met: 19 ADRs; SA §13.1 has all 387 FR rows (383 active) | **ACCEPTED WITH CONDITIONS** | OkHttp still unexercised (RT-OBJ-014); NF-4 edges; D-093 certificate rule to be reflected in ADRs if not already |
| **10 Roadmap** | Dependency map complete; no unsupported timelines | Met: Dependency_Map has all 387 FR rows; durations labelled estimates; release counts reproduce | **ACCEPTED WITH CONDITIONS** | NF-4 (FR-275 / FR-322 / FR-333 edges) open; `SPIKES/DEVICE_SPIKE_REQUESTS.md` still asks the sponsor to run test builds (D-083 (3)) |
| **Screen designs** (11_UI_UX/Screen_Designs, coverage passes 1–3) | Phase 8 deliverable: every user-facing scheduled feature has a place | Substantially met: 132 artboards; 2,382 distinct IDs on screens, 0 unknown IDs, 0 EXCLUDED IDs; 2,365 of 2,690 prioritised IDs placed; S-0101…S-0106 drawn at 01:48; 15 / 15 sampled tags correct | **ACCEPTED WITH CONDITIONS** | IR7-02 (Deno / JS-challenge path still drawn for S-0016); ODM-0859 chip still HELD (now P2 R3); passes 1–3 predate D-091, so the six new rows are drawn but not re-audited |

## 2. Finding-status table

Vocabulary: CLOSED (defect gone, no residue found by evidence), PARTLY (fixed in part or a material residue remains), OPEN.

### 2.1 IR-04 findings (IR4-01…IR4-12)

| # | Sev. | Status | Evidence I checked |
|---|---|---|---|
| IR4-01 Phases 3–4 never produced | Critical | **CLOSED** | `04_MASTER_FEATURE_DATABASE/` holds QC record, Category_Scheme, Evidence_Coverage, Unverified_Findings (1,331), Minimum_Baseline (+CSV), Feature_Matrix/Traceability (4,061); `FEATURE_REGISTRY.csv` 2,845 rows, one class per row; master copy in tree, SHA equal; Objection_Responses exists. (Phase 4 exit itself is a separate matter, §1) |
| IR4-02 Tier 1 without dossiers | High | **PARTLY** | All 20 Tier 1 products have a dossier; all 20 name a non-author Verifier (grep of headers 01:59); gate record filed. Residue: Tier 2 0 / 137 (SD-12); DSK-004 header still names VR-B2, not IR-06 (D-092 (1)) |
| IR4-03 Inadmissible evidence counted | High | **CLOSED** | Tier1 CSV: all 1,133 repackaged records `INADMISSIBLE (D-082)`; master: 774 1DM+-only rows all `unverified (repackaged source, D-082)`, class F, none in the baseline; T1 letter kept as pointer under D-088 (5) |
| IR4-04 Stale / unsupported evidence behind P0 | High | **CLOSED** | 42 stale-link records: 21 NOT FOUND, 9 PARTIAL, 12 CONFIRMED each with a written re-check naming the links still standing; A-0225, A-0392, B-0625, C-0209, C-0112 re-tiered T1, A-0012 T2 (kept P0 by rule 8); freeze list 51 rows |
| IR4-05 D-085 not applied | Medium | **CLOSED** | FR-185 and FR-370 statements carry the own-network limit; FR-370 criterion [B-0662] refuses IP-change reconnects; B-0662 rationale; RTF-0006 reworded |
| IR4-06 TC-00567 registration | Medium | **CLOSED** | TC-00567 now "without Google developer registration (D-077)"; tests foreign-key/downgrade refusal and refused-update fallback |
| IR4-07 Live control records | Medium | **PARTLY** | Apps (514) and tech (46) promoted. Residue: `SOURCE_REGISTRY.csv` 7 rows, `REQUIREMENT_TRACEABILITY_MATRIX.csv` and `EVIDENCE_STORE/Evidence_Manifest.csv` unchanged since 09:16 (manifest header-only); IR7-04 |
| IR4-08 Verifier "265" | Medium | **CLOSED** | `Tier1_List_for_Sponsor.md` l.10 now states 66 of 265 rest mainly on record or import fields |
| IR4-09 Stale statements | Medium | **PARTLY** | Fixed: Tier1 report class breakdown (l.86). Still stale: `DEVICE_SPIKE_REQUESTS.md` ("Run a test build", no D-083 (3) note); `Phase_7_Signoff.md` l.21–22, l.84; Testing_QA_Plan Arabic summary (1,084 / 794 / 299); NFR l.173 "none of the owning domain reports exists" (Authentication_Encryption_Report.md exists); Dependency_Map l.600 |
| IR4-10 Master quality | Medium | **CLOSED** | A–F per row; status derived from class (QC check 10, 0 mismatches — consistent with my master/registry cross-tab); 54 same-name groups decided; 81 "confirmed" rows whose text says partly unverified are flagged, 79 capped Low and listed |
| IR4-11 Low residues | Low | **PARTLY** | FR-304 now "No active test case"; A-0434 / A-0436 split. Residue: FR-211 (inactive) cites retired TC-00921; FP CSV N-051 still "folded into a new staging row … not yet in the master" though it is S-0076; star counts unchanged (TorrServer 3,239 etc.) |
| IR4-12 §15 re-check | Info | **CLOSED** | Performed by this review (§6). Corrections after this review (D-093, any IR7 fixes) again need a non-author check |

### 2.2 Earlier findings IR-04 left PARTLY or OPEN

| # | Status | Evidence |
|---|---|---|
| P17-F-01 Phase 1 gate | PARTLY | Registries promoted; Tier 1 still Board-approved only (package asks the sponsor, §6); 552 / 661 versions UNKNOWN |
| P17-F-02 Tier 1 cross-references | CLOSED | See IR4-03, IR4-04 (the separate D-090 point is IR7-01) |
| P17-F-03 Merge-review conflict | PARTLY | Substance closed; `Red_Team_Report.md` RT-OBJ-005 still says "never reviewed" |
| P17-F-07 Signoff stale; FS-R not in register | PARTLY | Signoff unchanged on both points; `Risk_Register.md` 0 FS-R rows |
| P17-F-08 Protocol matrix sources | OPEN | Staging CSV 78 rows, `source_ids` all PENDING; canonical file header-only |
| P17-F-09 Number errors | PARTLY | Class breakdown fixed; Tier1 report l.23 still says the ADM map "was not reviewed row by row" (reviewed 18:34) |
| P17-F-10 BD-06 check | OPEN → in progress | Record now exists (01:51) but it is a self-check by the co-author of NFR §12 (its own §15 note) and its fixes (D-093) were being applied while I read; Signoff still "Not done". Counted OPEN until the D-093 pass is re-checked |
| P17-F-11 Security-scope edge | CLOSED | D-085 applied (IR4-05) |
| P17-F-12 Brazil | OPEN | Release_Strategy l.83 "Conflict open" |
| P17-F-13 ADM IAP as fact | PARTLY | W1-0001 `pricing` still states in-app purchase as fact |
| C-1 D-077 | CLOSED | TC-00567 fixed; grep (§5.5) finds no live requirement to register |
| C-7 Merge-derived status | CLOSED | Tier 1 stale records re-checked; master `adm_evidence` refreshed (A-0017 cleared) |
| C-9 N-111 / RTF-0006 | CLOSED | RTF-0006 = same-key update check (D-085) |
| C-17 Risk cross-reference | PARTLY | As P17-F-07 |
| DR-F-13 Source labels | PARTLY | Live SOURCE_REGISTRY still 7 rows |
| DR-F-20 §15 re-check of dossier corrections | PARTLY | IR-05, IR-06 and VR-D1 done; VR-D1's own edits spot-checked here; 5 dossiers keep vendor-page class A without a verbatim record |
| RT-OBJ-001 Baseline gate (Critical) | PARTLY | Phases 3–4 exist; Phase 4 exit NOT MET on §21 condition 2 (Tier 2), 3 and 8 partly |
| RT-OBJ-002 Repackaged 1DM+ (Critical) | CLOSED | See IR4-03 |
| RT-OBJ-003 UI strings | PARTLY | 99 UI copy + 22 annex + 5 claim rows reclassed (126); no census against the ≈245 estimate |
| RT-OBJ-004 Duplicates | PARTLY | Groups decided; QC check 16 leaves 4 overlaps (B-0579, C-0062, C-0142, C-0206) open in wording |
| RT-OBJ-005 Merge maps | PARTLY | Text not amended |
| RT-OBJ-006 Status vs evidence | CLOSED | Status derived from class; 0 mismatches |
| RT-OBJ-007 T0 rows ADM lacks | PARTLY | 8 recorded-only, C-0407 re-tiered, 13 exceptions provisional until DT-001 |
| RT-OBJ-008 Tier errors | CLOSED | R-0078 T1, A-0017 stale ADM IDs cleared, A-0123 confirmed by FDM evidence; A-0152 now T4 |
| RT-OBJ-009 D-077 (Critical) | CLOSED | As C-1 |
| RT-OBJ-010 Evasion scheduled | PARTLY | Nothing class (a) scheduled (§5.4); per-row legal class not done; IR7-02, IR7-06 |
| RT-OBJ-011 Tests cover bundles | PARTLY | P0/P1 row-level; P2–P4 deferred (D-083 (2)); nothing executed |
| RT-OBJ-013 Android limits untested | PARTLY | Device spikes not run |
| RT-OBJ-014 Libraries unexercised | PARTLY | OkHttp not run |
| RT-OBJ-016 Missing features | PARTLY | RTF-0001…0004 now staged rows in the master; RTF-0005 excluded; NOT INVESTIGATED searches not run |
| RT-OBJ-017 Over-bundled rows | PARTLY | A-0434 / A-0436 split; B-0215 / B-0223 still single rows |
| RT-OBJ-018 Phase order | PARTLY | Phases 3–4 built after Phase 8 |
| RT-OBJ-019 Brazil | OPEN | As P17-F-12 |
| RT-OBJ-021 Copies outside tree | PARTLY | Master now in tree; protocol matrix and test inventory canonical files still header-only / staging (path declared) |
| P8-F-12 Spike scope | PARTLY | Spike request file unchanged on this point |
| P8-F-20 S16 mirror record | OPEN | `SPIKES/X6_multi_mirror/mirror_runs.csv` unchanged since 10:32 |
| P8-F-21 BD-06 | OPEN → in progress | As P17-F-10 |
| N-1 Test substance | PARTLY | TC-00071, -00163, -00273, -00472 still facet cases |
| N-5 Mechanical edges | PARTLY | See NF-4 |
| N-7 Spike scope | PARTLY | As P8-F-12 |
| N-11 Correction evidence | OPEN | Evidence_Manifest header-only |
| N-13 CSV field splits | PARTLY | B-0215 / B-0223 not split |
| NF-1 Test-status statements | PARTLY | TQAP Arabic summary still 1,084 / 794 / 299 |
| NF-3 P1 facet cases | PARTLY | As N-1 |
| NF-4 Dependency edges | OPEN | Dependency_Map l.600, 647, 658 unchanged |

### 2.3 IR-06 findings (R-01…R-06)

| # | Sev. | Status | Evidence |
|---|---|---|---|
| R-01 Verifier wrote the text | Medium | PARTLY | Gate record lists IR-06 as DSK-004's Verifier of record; DSK-004 header l.14 still "Verifier: VR-B2" |
| R-02 D-091 wording | Low | CLOSED | DSK-005 no longer says "proposed class (a)", cites S-0107 / A-0342; DSK-004 log row 15 for S-0014 (one review-response row, l.372, still says "proposed") |
| R-03 Releases pages class A | Low | CLOSED | ADJ-001 Y2 and DSK-221 K10 now "D, confidence Low (D-090)" |
| R-04 hls-hook lines | Low | CLOSED | DSK-004 log row 16, l.105–107 / l.138 |
| R-05 Seven dossiers without Verifier | High | PARTLY | All seven name VR-D1 and the gate record shows VR-D1 verdicts (101 / 0 / 6); residue: the D-090 vendor-page point VR-D1 itself raised (DSK-001 V-01 Medium) is not fixed |
| R-06 DSK-007 COPYING | Low | CLOSED | Sentence "the COPYING file itself was not read" gone |

### 2.4 Totals

| Set | CLOSED | PARTLY | OPEN | Total |
|---|---|---|---|---|
| IR4-01…12 | 8 | 4 | 0 | 12 |
| P17-F (10 carried) | 2 | 5 | 3 | 10 |
| C- (4 carried) | 3 | 1 | 0 | 4 |
| DR-F (2 carried) | 0 | 2 | 0 | 2 |
| RT-OBJ (18 carried) | 4 | 13 | 1 | 18 |
| P8-F (3 carried) | 0 | 1 | 2 | 3 |
| N- (5 carried) | 0 | 4 | 1 | 5 |
| NF- (3 carried) | 0 | 2 | 1 | 3 |
| R-01…R-06 | 4 | 2 | 0 | 6 |
| **All** | **21** | **34** | **8** | **63** |

## 3. New findings

| # | Severity | Phases | Finding | Evidence | Fix |
|---|---|---|---|---|---|
| **IR7-01** | **High** | 1, 2, 3, 4, 11 | **Board ruling D-090 is not applied to the evidence behind the class figures.** D-090: class C and class A "require a verbatim read …; content read only through a summarising fetch counts as class D, confidence Low, until re-read verbatim." `Tier1_Verification_report.md` l.11 and l.190: every Tier 1 page was read "through WebFetch summaries" (curl refused). Yet the Tier1 CSV keeps 378 class A and 120 class C records (High/Medium), and the registry derives row classes from them. Census of `FEATURE_REGISTRY.csv` `evidence_basis`: **313 class A rows and 83 class C rows rest only on these Tier 1 WebFetch records** (79 of them P0, 75 T0; 382 in the draft baseline), and **100 more class A rows rest only on pre-Phase-1 import records** whose read method is not recorded. The class distribution the package shows the sponsor (A 670 / C 200) therefore overstates verbatim-read evidence by up to 496 rows. Baseline membership does not change (class D still counts), and the facts I re-read verbatim all hold (6 / 6 JDownloader settings via `curl` of the raw files; uGet `UgtkSetting.h` [7][24] scheduler; 2 qBittorrent claims in the clone; 2 IDM / 1DM pages via WebFetch held as summaries). The gate record (VR-D1) raises the same point for five dossiers (DSK-001 V-01, Medium) | `Tier1_Evidence_Verification.csv` class × source; registry `evidence_basis` parse (script `/tmp/ir07`); QC §2 rule 7 | Either re-read verbatim (raw.githubusercontent.com is reachable by `curl` here — the 118 JDownloader records can be re-read by script) or relabel the remaining records D / Low by script, rebuild the registry, and restate the class counts everywhere. A few minutes of scripting; then a non-author spot check |
| IR7-02 | Medium | 7, screens | **A class (a) element is still drawn.** D-091 (2): "the JavaScript-challenge-solving part of S-0016 (Deno for yt-dlp) is class (a), excluded". `SettingsMedia.dc.html` still shows S-0016 as "تكامل مع yt-dlp خارجي بمسارات yt-dlp وffmpeg وDeno" (external yt-dlp with yt-dlp, ffmpeg and **Deno** paths), and `Screen_Feature_Coverage_Pass3.csv` l.2603 keeps the pre-D-091 wording. Unscheduled (P4), so nothing ships, but the design canvas the sponsor sees shows an excluded capability | screen text census; Pass3 CSV | Redraw S-0016 with the D-091 wording (no Deno / JS runtime); re-run the screen circumvention scan |
| IR7-03 | Medium | 4, 11 | **The package misstates the Phase 4 exit.** Package §3: Phase 4 "Draft issued. Conditions stated as met in the QC record". `Minimum_Baseline.md` §3: "Phase 4 exit (conditions 1–8 and 10): NOT MET — condition 2 fails; 3 and 8 partly met". The QC record makes no claim about conditions 1–8. Condition 2's own wording ("Tier 1 audits incomplete … 0 pending") also contradicts itself: the failing part is Tier 2 (137) | the two files | Package §3 row 4: exit NOT MET, convertible by SD-12; fix the condition-2 wording |
| IR7-04 | Medium | 1, 3 | **Live registries are not complete or current.** (a) The 26 seed rows were never refreshed: 17 of 20 Tier 1 products show `audit_tier` TBD and 13 show `current_version` UNKNOWN in `APPLICATION_REGISTRY.csv` (ADM: TBD / UNKNOWN), while `Wave1_Discovery_Records.csv` and the dossiers hold the facts. (b) 141 of the 165 application IDs cited in `FEATURE_REGISTRY.csv` `source_app_ids` (1,799 references; e.g. AND-008, AND-021) are in no live registry — all 141 exist only in `IMPORT_PRE_PHASE1/PROJECT_CONTROL/*_REGISTRY_import.csv`. (c) SOURCE_REGISTRY 7 rows, traceability matrix and evidence manifest unchanged since 09:16. §16 traceability and the Phase 1 "registries verified" exit rest on these files | registry scripts | Promote the import application/technology rows (or record why not); refresh Tier 1 seed rows from the discovery records; populate SOURCE_REGISTRY and the manifest |
| IR7-05 | Medium | 5 | **Objection_Responses is stale.** Written 20:15, before Phases 3–4; only a count note was added. It still lists RT-OBJ-001, -006, -008, -016 as "OPEN … nothing fixed in the baseline", while my evidence (§2.2) shows 006 and 008 CLOSED and 016 PARTLY. The Phase 5 exit ("every major objection answered in writing") must be judged on the current state | file vs evidence | Refresh statuses and evidence per objection |
| IR7-06 | Low | 8 | **D-091 (2) boundary not in the requirement text.** FR-033 (P0 R1a) criterion [A-0269, A-0271] lets "another preset from the switcher" set "the preset's exact string" with no exclusion of vendor-client imitation; X-8 lists "standard User-Agent strings" as kept and does not name vendor-client or other-client identity presets. A-0271's description is still "Motrix mock User-Agent presets" (the list that contains 'du' and 'Transmission'); the boundary is only in notes and the CSV rationale | FR-033, X-8, master A-0271 | Add the D-091 (2) sentence to X-8 and an FR-033 criterion; reword A-0271's description |
| IR7-07 | Low | 3 | 87 of 401 dossier line references in registry `evidence_basis` (non-S rows) no longer point at a line naming the row (dossiers were rewritten after the references were taken; e.g. C-0125 → DSK-005 l.245, actual l.151). The claims exist elsewhere in the same dossier | script census | Re-derive line numbers by script |
| IR7-08 | Low | screens | ODM-0859 still tagged "HELD" on TorrentAdd though D-091 moved it to P2 R3; S-0016 chip fine otherwise; SettingsExpert gives the same label to A-0022 and A-0023 | screen census | Relabel |
| IR7-09 | Low | 7, 8 | B-0283 and A-0441 (plug-in system rows, P2 / P1 in R4) are class (c) at document level in Circumvention_Exclusions §4 but their CSV rationale carries no D-089 counsel marker; R4 has a lawyer gate in the roadmap, so nothing ships early | CSV rationale | Add the D-089 note |
| IR7-10 | Low | 3 | `Feature_Traceability.csv`: `verified_by` empty in all 4,061 records; `access_date` 2026-11-18 also on pre-Phase-1 import records (date of import, not of access) | census | Fill or label |
| IR7-11 | Info | 8, 10, 11 | **Counts moved during this review.** A D-093 safety-fix team edited `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv` at 02:00–02:01: tests 1,138 → 1,151 (787 → 798 PLANNED, 302 → 304 RETIRED; TC-01139…TC-01151 added, TC-00266 retired). FR mapping still 0 errors both ways. Every "1,138 / 787" line in PRD, TQAP, Roadmap, MASTER_PROJECT_STATUS and the package token set is now stale, and the D-093 edits have had no §15 re-check | recount at 02:01 | Finish D-093, re-sync counts, then a short non-author check |

No Critical finding is new. IR7-01 is the only new High.

## 4. Recount results

All by Python from the named files (at 01:50 unless stated).

| Item | Claim (MASTER_PROJECT_STATUS / 04_ docs / PRD / Roadmap) | Recount | Result |
|---|---|---|---|
| Master `/home/claude/out/baseline_master.csv` | 2,845 rows, SHA-256 `bc829411…996a7a00` | 2,845 rows, 2,845 unique IDs; SHA-256 `bc8294113365ae09729404c40e81c22da3ab99cd67bb598a91988685996a7a00` | Match |
| Master reproduction | merge.py + 2,816 overrides + 107 accepted staging rows | Copy of `merge.py` writing to `/tmp`: identical SHA; log `override_applied 2816`, `d088_accepted_staging 107`; 25 / 25 sampled overrides present | Match |
| In-tree copy and manifest | byte copy; manifest SHA and 2,845 rows | `Registry_Source_baseline_master.csv` identical SHA; `Registry_Source_Manifest.csv` SHA and data_rows equal | Match |
| Evidence classes | A 670 / C 200 / D 950 / E 107 / F 918 | identical (registry = master IDs, 2,845) | Match (labels: IR7-01) |
| Tier | T0 467 | T0 467, T1 1,618, T2 478, T3 217, T4 65 | Match |
| Draft baseline | 1,267 (floor 406, Android 507, desktop 298, specialised 54, outside 2); 0 class F | identical; 0 class F; 0 rows resting only on documentation-only dossiers | Match |
| 1DM+-only rows | "775" in QC §4 and Objection_Responses | 774 (`found_in` = 1DM+ alone; ODM-0859 left by D-091) | Text mismatch (Low, stale prose) |
| Feature_Prioritization.csv | 2,970 rows; 2,690 prioritised; P0 438, P1 1,447, P2 610, P3 98, P4 97 | identical; 125 rows not in master = 120 innovations + 5 retired IDs | Match |
| Releases | R1a 343, R1b 100, R2 669, R3 537, R4 173, R5 25, R5+ 63, unscheduled 97, held 665, legal review 18, EXCLUDED circumvention 24 | identical (22 access-control + 2 DRM) | Match. R2a 439 / R2b 230 has no CSV column; not independently recounted |
| FP ↔ master | tier, status, feasibility identical per row | 0 mismatches each | Match |
| Registry priority | — | equals FP for all 2,845 master rows | Match |
| FR mapping | 383 active, every prioritised row in exactly one FR, both ways | 387 blocks, 383 with rows (FR-211, 277, 297, 304 empty); CSV→FR 0 errors; FR→CSV 0 errors; 0 IDs in two FRs; rows and priority lines agree. Re-run at 02:01 after D-093 edits: still 0 / 0 | Match |
| Tests | 1,138 (787 PLANNED, 49 HELD, 302 RETIRED) | 01:50: 1,138 / 787 / 49 / 302, IDs unique. **02:01: 1,151 / 798 / 49 / 304** (D-093 pass) | Match at 01:50; **now stale everywhere** (IR7-11) |
| Application registry | 514 | 514 unique; technology 46 | Match (content: IR7-04) |
| Discovery | 661; tiers 21 / 137 / 503 | 661; Tier 1 21 records | Match |
| Counsel_Brief | 34 questions; R1a 9, R1b 4, R2 4, R3 3, R4 13, none 1 | 34 `### C-` sections, summary table identical | Match |
| Unverified / traceability | 1,331 / 4,061 | 1,331 / 4,061 (manifest rows) | Match |
| Screens | 132 artboards | 133 files incl. canvas.json; 2,382 distinct IDs, all in FP; 2,365 / 2,690 prioritised IDs present | Consistent |

Same numbers in PRD (header and §7), Development_Roadmap (header, §R2a/R2b/R3/unscheduled), MASTER_PROJECT_STATUS (D-091 block) and the 04_ documents: all agree with the recount above. Mismatches: only "775" vs 774 in prose, and every test count after 02:00.

## 5. Sample results

### 5.1 Registry rows — 40 drawn by class (seed 20261119: A 10, C 10, D 8, E 6, F 6)

| Class | Rows | Result |
|---|---|---|
| A (10) | C-0106, C-0208, R-0058, B-0029, A-0058, B-0050, R-0105, B-0651, B-0372, A-0206 | Facts hold where checked (B-0050 IDM 5.19 "Download panel", C-0106 1DM 12.1 / 12.5, A-0206 1DM 13.0 / 15.4 via WebFetch). A-0206 PARTIAL: "data: URLs" rests on a crash fix and blob-name support. **6 of 10 are class A only through Tier 1 WebFetch reads (IR7-01)**; C-0208 rests on release notes mirrored by APKMirror |
| C (10) | B-0144, S-0002, A-0118, S-0038, S-0035, A-0491, S-0067, B-0146, A-0062, C-0125 | All facts hold. Verbatim by me: B-0144, B-0146, A-0118, A-0062, A-0491 (JDownloader raw files), S-0038 (uGet raw). Dossier-based S-0002 (Navi clone), S-0035 (Persepolis), S-0067 (Cat-Catch), C-0125 (Motrix) are D-090 re-reads. **5 of 10 are class C only through Tier 1 WebFetch reads (IR7-01)**; 3 cite a stale dossier line (IR7-07) |
| D (8) | B-0625, ADM-0377, B-0152, TDM-0083, C-0023, ADM-0163, A-0480, FDM-0032 | Correct: APK static readings D Medium, "likely" readings D Low; B-0625 (IR4-04) now T1 P1 |
| E (6) | A-0019, A-0425, A-0424, B-0493, A-0194, A-0267 | Correct: store / marketing sources; none in the baseline; A-0019 not a feature; Xunlei cloud rows non-goal |
| F (6) | ODM-0659, ODM-0772, A-0067, ODM-0590, ODM-0766, ODM-0716 | Correct: 1DM+-only rows held; A-0067 (no admissible record) P1 R2, outside the baseline. Census: 2 class F rows in R1a (C-0238, C-0467, platform needs by rule 8) |

### 5.2 Staging rows S-0001…S-0107

All 107 present in master and registry; 107 in `accepted_staging_rows.csv`, unique. Sample of 15 random (seed 107) + 6 targeted (S-0012, S-0014, S-0021, S-0097, S-0099, S-0107): class and tier match the cited dossier or parent row; S-0097, S-0099, S-0107 EXCLUDED; S-0012, S-0014, S-0021 legal review; S-0016 P4 with the D-091 rewording in the master. Verbatim checks in the qBittorrent clone: S-0055 ("Outgoing connections per second") and S-0062 (`web_ui_max_auth_fail_count`, `web_ui_session_timeout`) hold. Line references for S-0018 (DSK-004 l.262, blank) and S-0070 (DSK-221 l.174, a heading) are stale (IR7-07).

### 5.3 Overrides

2,816 rows (notes 1,651, status 947, found_in 154, feasibility 21, tier 15, descriptions 20, adm_evidence 8). 25 random (seed 91): 25 applied as written. Reproduction confirms all 2,816 applied.

### 5.4 Circumvention — census and grep

- Class (a) in `Circumvention_Exclusions.md` §3: 28 IDs. Every one is EXCLUDED and "Not scheduled" in the CSV, except A-0434 / A-0436 (umbrella headers, no own release; children S-0097 / S-0099 excluded), RTF-0005 (not in the baseline) and S-0016 (only its challenge part is class (a); row reworded, P4 unscheduled).
- Class (c) §4: 23 IDs; 19 "Not scheduled — legal review" or held (ODM-0974), umbrella A-0434 / A-0436, and B-0283 / A-0441 in R4 at document level (IR7-09).
- Keyword scan of every scheduled prioritised row (description + notes): 49 hits, all ordinary features or class (b) with a boundary (captcha shown to the user, own-network reconnect, proxy bypass list, "Cloudflare fix" B-0241 pauses capture only, B-0706 password the uploader gave).
- Screens: 0 EXCLUDED IDs drawn; class (c) IDs carry "awaiting counsel" chips. One class (a) element drawn: Deno path (IR7-02).
- **Answer: nothing classed (a) is scheduled.**

### 5.5 D-077 — does anything require Google registration?

Grep of all live files for developer verification, Play Console, USD 25, registration fee: Release_Strategy RS-D3 "Do not register"; NFR-COMP-09 and TC-00567 test distribution without registration; FR-294 refused-update fallback; Roadmap RR-4 records the risk; Version_Changes and Distribution_Options are facts. Remaining "register" texts are in `IMPORT_PRE_PHASE1` records (D-074) or history logs. **Answer: nothing requires Google registration.**

### 5.6 Screen tags — 15 random (seed 1515)

C-0364, ODM-0612, A-0030, C-0269, ODM-0250, C-0080, A-0225, B-0444, A-0241, A-0509, R-0081, A-0499, ADM-0136, ODM-0319, ODM-0643: **15 / 15 tag the control whose meaning matches the feature.** Census of 575 release chips: 252 held 1DM+ IDs shown as "R2*", explained on each artboard ("* = proposed release pending DT-002"); one wrong chip (ODM-0859 HELD, IR7-08).

## 6. §15 — corrections I re-checked

| Correction (author) | How I re-checked | Result |
|---|---|---|
| Phases 3–4 build and D-088 / D-091 rebuilds (consolidation team with PR) | Master reproduction; registry, baseline, class, tier recounts; 40-row sample; override sample; staging sample | Hold; IR7-01, IR7-04, IR7-07 |
| Correction round 4 (Verifier with PR): IR4-03 / -04 / -05 / -06, D-085 | Tier1 CSV census (1,133 INADMISSIBLE; 42 stale-link records); FR-185 / FR-370 / B-0662 / RTF-0006 text; TC-00567 | Hold |
| 12 new Tier 1 dossiers and VR-B2 / VR-C2 corrections (IR-06 already reviewed) | Verbatim re-reads of sampled claims (JD, uGet, qBittorrent); line-reference census | Facts hold; references stale (IR7-07) |
| VR-D1 fixes R-02, R-03, R-04, R-06 and Verifier lines (D-092 (3)) | Grep of DSK-005, DSK-004, ADJ-001, DSK-221, DSK-007 and the seven headers | Applied; R-01 header residue |
| D-091 Phase 8–10 sync (PR) | FR mapping both ways, priorities, releases, tests; PRD / Roadmap / status lines | Hold (until D-093 moved tests) |
| Circumvention register after D-084 / D-085 / D-091 (Team P, PR) | Census of class (a) and (c) IDs against the CSV; keyword scan; screen scan | Hold; IR7-02, IR7-06, IR7-09 |
| Counsel_Brief C-32…C-34 | Section and table count by release | Hold |
| Screen forks and coverage passes 1–3 | ID census against FP, EXCLUDED scan, chip census, 15-tag sample | Hold; IR7-02, IR7-08 |
| Objection_Responses (PR) | Each status against current evidence | Stale (IR7-05) |
| Phase 1 Verifier restatement (IR4-08) | `Tier1_List_for_Sponsor.md` l.10 | Holds |
| **Not re-checked:** D-093 safety fixes (in progress during this review), BD-06 record content beyond its verdict lines, Phase 6 beyond residues, SA / ADR content beyond FR coverage | — | Need a non-author check |

## 7. Recommendation on the Phase 11 package

**The Board cannot issue the Phase 11 package now.** The recommendation in the draft ("APPROVED WITH CONDITIONS — authorise R0 only") is reasonable in substance, and the numbers behind it are sound, but its own conditions precedent are not met today:

| CP | Status now | What is needed |
|---|---|---|
| **CP-1** count synchronisation, every token filled | **NOT MET.** 86 lines of the package and 3 of the decision sheet still carry `{{…}}` tokens; and the D-093 pass moved the test counts at 02:00 (1,138 → 1,151), so any fill made from the 01:47 sync would already be stale | Let D-093 finish; fill Appendix A in one pass from the files (my §4 figures can be used for everything except tests and anything D-093 touches); the sheet's "D-079…D-091" must include D-092 / D-093 |
| **CP-2** no Critical open; each High closed or listed in §7 | **NOT MET.** New High IR7-01 open. RT-OBJ-001 (Critical) is only PARTLY closed: the Phase 4 exit fails on §21 condition 2 (Tier 2 audits) — it can be listed for the sponsor under SD-12, but the package must say so (IR7-03). IR4-02 and R-05 (High) are PARTLY closed with the same SD-12 dependency and the D-090 residue | Fix IR7-01 (script: verbatim re-read where `curl` works, otherwise relabel D / Low; restate class counts); correct the package's Phase 4 and Phase 5 rows; list RT-OBJ-001 / IR4-02 under SD-12 in §7 |
| CP-3 BD-06 record | Record exists (COVERED WITH GAPS, self-check disclosed); its fixes (D-093) are mid-flight and unreviewed | Finish D-093; non-author spot check; refresh `Phase_7_Signoff.md` |
| CP-4 SD-12 | Sponsor's decision; Phases 2, 4 and 5 gates depend on it | Ask in the package (already there) |

All of this is a short round: one scripted relabel or verbatim re-read (IR7-01), one redraw (IR7-02), text fixes (IR7-03, IR7-05, IR7-06), a count fill, and a brief non-author check of those changes and of D-093. After that, and with SD-12 put plainly to the sponsor, the package can go out with the recommendation it already carries: **APPROVED WITH CONDITIONS — R0 only**, with Phases 2, 4 and 5 shown as "REJECTED as gates unless the sponsor narrows Wave 1 to Tier 1".

## 8. Agent evaluation

Evaluation of the teams is the evaluators' task under §26; no agent here evaluates itself. Observations for the evaluators: the consolidation team's data is reproducible to the byte and internally consistent; the dossier correctors' verbatim work holds on every claim I re-read; the main miss was applying D-090 only to dossiers and not to the Tier 1 evidence that drives the class figures, and leaving prose (Objection_Responses, Phase_7_Signoff, spike requests) behind the data.

## Review record

| Reviewer | Date | Outcome | Findings |
|---|---|---|---|
| IR-07 (fresh independent agent) | 2026-11-19 | Phases 1, 3, 6, 7, 8, 9, 10 and screen designs ACCEPTED WITH CONDITIONS; Phases 2, 4, 5 REJECTED — FURTHER WORK REQUIRED as gates (each convertible by SD-12); Phase 11 package not issuable now (CP-1, CP-2 not met) | IR7-01 (High) … IR7-11; earlier findings 21 CLOSED / 34 PARTLY / 8 OPEN of 63 |
