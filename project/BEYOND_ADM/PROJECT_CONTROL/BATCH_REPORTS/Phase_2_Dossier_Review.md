# Phase 2 Dossier Review — independent reviewer IR-03

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module); independent verification under Research_Standards §15 |
| Owner role | Independent reviewer IR-03 (fresh agent; wrote none of the dossiers under review) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed. This is a review record. It does not approve anything on the sponsor's behalf. |
| Dossiers reviewed | AND-001 (ADM), AND-002 (1DM / 1DM+), DSK-001 (IDM), AND-006 (FDM Android), DSK-003 (FDM desktop), DSK-002 (JDownloader 2), AND-005 (Turbo DM, short form), DSK-008 (aria2, short form) |
| Inputs used | `02_INDIVIDUAL_AUDITS/_Dossier_Template.md`; Research_Standards §1, §2, §5, §6, §8, §10, §15, §24, §25; `FAST_TRACK_BRIEF.md`; `PROJECT_CONTROL/DEVICE_TESTS/DT-001…DT-004`; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (F-06, F-09); `/home/claude/research/` reports, APK readings, deltas, merge maps and merge reviews; `/home/claude/apk_out/` (ADM root, `odm`, `fdm`, `tdm`) manifests, preference dumps and resource files; `/home/claude/out/baseline_master.csv`; `IMPORT_PRE_PHASE1/…/Feature_Traceability_import.csv` and `SOURCE_REGISTRY_import.csv`; `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (file time 18:25); `09_SYSTEM_ARCHITECTURE/ADR/ADR-003`; `/home/claude/project/SPIKES/SUMMARY.md`; 8 WebFetch reads on 2026-11-18 (listed in §2) |
| Limits | Read only: nothing was executed, installed or edited; the APK extractions were read as data. Counts were recomputed with read-only scripts kept outside the evidence folders. 8 web pages were re-read (the cap); every other URL claim was traced only to the team report that cites it. "Confirmed" below means the cited source says what the dossier says; it does not mean the feature was tested. Standing disclosure (§15): all agents run on the same underlying model and the project controller writes their briefs. |

## ملخص بالعربية

راجعتُ بصفتي مراجعاً مستقلاً (IR-03) ملفات التدقيق الثمانية للمرحلة الثانية مقابل القالب وقائمة الفحص ذات الثمانية عشر بنداً. الأقسام الأربعة والعشرون وجرد الشاشات موجودة في كل الملفات. تتبعتُ 81 ادعاءً إلى مصادرها: فشل 4 وجاء 4 جزئياً، والباقي مؤكد. أخطر الملاحظات: (1) فئة الدليل غير موحّدة — القراءة الثابتة لملف APK مصنفة D في ملفي ADM و1DM وملف التحقق Tier1، وC في ملفي FDM أندرويد وTurbo؛ بل إن ملفات QML نفسها من ملف FDM واحد مصنفة C في ملف أندرويد وD في ملف سطح المكتب؛ (2) أرقام دمج قديمة: ملف Turbo ما يزال يستخدم أرقام ما قبل المراجعة (195/34/12 و240) رغم أن المراجعة السابقة طلبت تصحيحها، وملف 1DM ينسب أرقام ما قبل المراجعة (691/665) إلى الملف المصحَّح (578/778)؛ (3) أقسام التحقق Tier1 قديمة، وأخطرها ملف IDM الذي يقول إن كل الصفوف "لم تُفحص" بينما الملف الحالي يؤكد 228 صفاً؛ (4) كل أدلة 1DM مأخوذة من نسخة مقرصنة معاد تغليفها (Premium)، وهذه مسألة قانونية وأخلاقية تحتاج قرار المجلس والراعي؛ (5) ملف JDownloader يعرض حل الكابتشا المدفوع وإعادة الاتصال لتغيير عنوان IP كميزات متقدمة دون تصنيفها كتحايل على ضوابط الوصول. التوصية: قبول ستة ملفات بشروط، وملف FDM لسطح المكتب يُعاد تصنيفه "ملفاً مختصراً قائماً على التوثيق فقط" بدلاً من رفضه، ولا يُحتسب تدقيقاً كاملاً.

## 1. Verdicts

| Dossier | Recommended verdict | Claims checked / failed / partial | Main conditions |
|---|---|---|---|
| AND-001 ADM | **ACCEPTED WITH CONDITIONS** | 12 / 0 / 1 | Evidence-class ruling (R-1); record that the Play "Updated on" date was not reproduced (F-09); U8 / C1 point to DT-001, which does not include the purchase screen (F-12) |
| AND-002 1DM / 1DM+ | **ACCEPTED WITH CONDITIONS** | 13 / 1 / 0 | Correct merge counts (F-02); Board and sponsor ruling on the cracked-copy source (F-04); lines 3 and 13 to PARTIAL; lines resting only on the repackaged copy labelled provisional until DT-002 (F-05) |
| DSK-001 IDM | **ACCEPTED WITH CONDITIONS** | 9 / 1 / 1 | Replace the stale Tier 1 section (F-03); turn memory-sourced "F" rows into UNKNOWN tasks (F-07); fix the 8 / 32 source attribution (F-14); decision on the trial-install gap |
| AND-006 FDM Android | **ACCEPTED WITH CONDITIONS** | 13 / 0 / 0 | Evidence-class ruling (C is used for static reading; Tier 1 CSV says D for the same 333 rows) (F-01); add the Tier 1 section; update the DT-004 note (the extra FDM step now exists); SRC IDs instead of local labels (F-13) |
| DSK-003 FDM desktop | **REJECTED — FURTHER WORK REQUIRED** as a full audit. Recommended path: **re-class as a short-form "documentation-only" dossier, which I would accept WITH CONDITIONS** (§5) | 9 / 0 / 1 | Re-class label and conditions in §5; class of the desktop QML must match AND-006 (F-01); Tier 1 result (11 NOT FOUND of 49) to be carried |
| DSK-002 JDownloader 2 | **ACCEPTED WITH CONDITIONS** | 8 / 0 / 0 | Classify captcha solving, IP reconnect and debrid unlock under §8 (F-06); per-row C / A split (Tier 1 CSV now gives it); Tier 1 section; line 14 to PARTIAL |
| AND-005 Turbo DM (short form) | **ACCEPTED WITH CONDITIONS** (short form) | 9 / 2 / 0 | Correct 195/34/12 → 190/39/12 and 240 → 239 — second time asked (F-02); evidence-class ruling; line 3 to PARTIAL; reconcile 185/56 (S1) with 176/65 (S2) |
| DSK-008 aria2 (short form) | **ACCEPTED WITH CONDITIONS** (short form) | 8 / 0 / 1 | Line 4 recorded as not applicable, not INSPECTED; blanket class A to be checked per row; "80 rows" wording; route the ADR-003 correction (verified) to the Phase 9 owner |
| **Total** | 7 accepted with conditions, 1 rejected (re-class recommended) | **81 checked / 4 failed / 4 partial** | No dossier has a recorded independent review yet; this report is that review |

Context that applies to all eight: the Phases 1–7 review (F-01) found that Phase 2 ran before the Phase 1 gate closed. These verdicts are on dossier quality only. They do not close the Phase 2 gate; the dossiers remain pre-gate drafts until the Tier 1 list is put to the sponsor.

## 2. Method

1. Each dossier was read in full and compared with the template: header line, 18-line checklist, screen inventory, 24 sections, conflicts, unknowns, coverage statement, review record.
2. Each checklist line was judged against what the dossier itself says and what the cited source shows. "Agree" means the status is justified by the evidence given.
3. At least 8 claims per dossier were traced. Numbers were recomputed from the CSV files; APK claims were checked in `apk_out` (manifest info, preference dumps, integer resources, manifest text) or in the APK reading reports; web claims were re-read with WebFetch where the cap allowed.
4. WebFetch reads (8 of 8 allowed), all 2026-11-18: IDM news page; IDM options help; Google Play ADM listing; 1DM+ changelog (apps2sd.info); aria2 manual (first 100,000 of 176,609 characters); FDM features page; JDownloader download page; FDM download page.
5. Evidence classes were compared across dossiers, the import traceability file and the Tier 1 CSV.
6. Every device-test link was compared with the DT-001…DT-004 request text.
7. Scope was checked against §8, §24 and §25.

## 3. Cross-dossier results

### 3.1 Template conformance

| Dossier | Header + Arabic summary | Template ID line | Checklist 18 lines | Screen inventory | 24 sections | Conflicts / Unknowns / Coverage / Review record | Source IDs | §5 per-row inventory with EV ID |
|---|---|---|---|---|---|---|---|---|
| AND-001 | Yes | Yes | Yes | 34 rows (12 NOT INVESTIGATED marks) | All present, substantive | All present; review "pending" | Proposed SRC IDs | Summary + pointers to 553-row delta and 479 baseline rows; EV IDs not assigned |
| AND-002 | Yes | Yes | Yes | 44 rows (3 NOT INVESTIGATED) | All present, substantive | All present; review "pending" | Proposed SRC IDs | Summary + pointers; EV IDs not assigned |
| DSK-001 | Yes | Yes | Yes | 37 rows; recollection rows marked F instead of NOT INVESTIGATED | All present, substantive | All present; review "pending" | Proposed SRC IDs | Summary + pointers; EV IDs not assigned |
| AND-006 | Yes | Yes | Yes | 46 rows; unknowns noted inside rows | All present, substantive | All present; "Not yet reviewed" | Local labels S1–S12 | All 288 rows listed; EV IDs not assigned |
| DSK-003 | Yes | Yes | Yes (0 INSPECTED) | 19 rows, all PARTIAL or NOT INVESTIGATED | All present; 8, 16 marked NOT INVESTIGATED with reason | All present; self-flagged incomplete | Local labels S1–S10 | 46 rows; EV IDs not assigned |
| DSK-002 | Yes | Yes | Yes | 25 rows, all PARTIAL | All present, substantive | All present | Local labels S1–S9 | All 175 rows (name, tier, feasibility, status, class); no description column; EV IDs not assigned |
| AND-005 | Yes | Yes | Yes | 29 rows | All 24 present inline (short form) | All present | Local labels S1–S7 | Grouped by ID range (short form) |
| DSK-008 | Yes | Yes | Yes | 11 "surfaces" (CLI, no GUI) | All 24 present inline (short form) | All present | Local labels S1–S7 | Pointer only (short form) |

Every section is either substantive or marked NOT INVESTIGATED / UNKNOWN with a reason. No empty section was found. Two systematic gaps: no dossier has EV IDs (registries not yet built), and five dossiers use local source labels instead of SRC IDs (F-13).

### 3.2 Evidence-class consistency (task item 4)

Research_Standards §2: A official and verified; B tested; C accessible source code; D credible independent technical evidence; E advertised; F unknown. The Board has not ruled how static APK reading is classed.

| # | Kind of evidence | Class used, by file | Inconsistency |
|---|---|---|---|
| EC-1 | Static reading of a shipped APK (strings, layouts, preference XML, manifest) | **D**: AND-001, AND-002, Tier1 CSV ("D (static APK reading)" for 440 ADM, 1,133 1DM and all 333 FDM Android rows), import file. **C**: AND-006 (251 rows), AND-005 (185 rows) | Yes. Same kind of evidence, two classes. Tier1 CSV and AND-006 classify the same 333 FDM Android rows differently |
| EC-2 | FDM desktop QML recovered as source text from the **same** FDM Android 6.36.0 library | **C** in AND-006 (rule table, line 1); **D** in DSK-003 (rule table, line 3) | Yes, inside one product family and one file. `fdm_android_apk.md` line 10 says 554 QML files were recovered as full source text, which is the argument for C; the Board must rule once |
| EC-3 | APK rows labelled "likely" / "inferred from code strings" | **E**: AND-001, AND-002, import. **D**: AND-006 (37 rows), AND-005 (56 rows), DSK-002 (7 "likely"), DSK-008 (4 "likely") | Yes |
| EC-4 | Vendor documentation pages | **A**: DSK-001, DSK-002, DSK-003, DSK-008 conventions; Tier1 CSV (IDM A 251). **D** (provisional): import file (IDM D 246, aria2 D 155). DSK-001's own coverage statement reports the import's D 246 next to its A convention | Yes, between files; also inside DSK-001 |
| EC-5 | Google Play listing text | **A** in AND-001, AND-002 ("official, not tested"); **E** in AND-006 (listing claims) | Yes |
| EC-6 | Third-party integrator source code (aniyomi, SRC-00482) used to confirm ADM's intent contract | **D** in AND-001 line 14; **C** in Tier1 CSV row C-0454 (ADM and 1DM) | Yes (minor) |
| EC-7 | Published source of an open-source product (JDownloader mirror, aria2 headers) | **C** in DSK-002 and DSK-008; Tier1 CSV agrees (JD C 118) | Consistent and correct under §2 |
| EC-8 | Combined classes without a per-row split | DSK-002 "C/A" for 167 rows; DSK-008 "A for all confirmed rows" | Not an inconsistency between files, but a per-row class is missing. The Tier1 CSV now gives JD a split (C 118, A 33, D 17, F 7) |
| EC-9 | Status vocabulary | AND-006 labels statically read rows "Officially documented, not independently verified"; AND-001 uses "Read from APK"; DSK-003 uses the §2 vocabulary for web rows | Vocabulary misuse in AND-006: static reading is not official documentation |

**R-1 (recommendation to the Board).** Rule once: (a) static reading of a closed-source binary — strings, resources, manifest, recovered QML — is **D** with confidence noted, or the Board explicitly allows **C** for recovered source text such as QML and records the reason; (b) C is otherwise kept for published source code (JD mirror, aria2, third-party integrator code); (c) "likely" is **E** everywhere; (d) vendor pages are **A** once the per-row link is recorded. Then re-label AND-006, AND-005 and DSK-003 (or AND-001, AND-002 and the Tier1 CSV), and the import file.

### 3.3 Device-test links (task item 5)

| Dossier | Links made | Check against DT text | Result |
|---|---|---|---|
| AND-001 | DT-001 (U1–U8, U10 partly, C1, C2, Tier1 NOT FOUND rows); DT-004 (U9) | DT-001 covers every settings screen, Site manager, Editor, long-press menus, media-sniffer picker and About. It does **not** include the Disable Ads / Buy screen or the store flag (U8, C1), and nothing in it can settle C-0467 accessibility statement or C-0485 "Pro version on site" (Tier1 section says "Device follow-up for these is DT-001") | Mostly correct; U8 / C1 and two Tier1 rows mis-linked (F-12) |
| AND-002 | DT-002 (U1–U4, U6, U9, C2–C5, C10); DT-004 (U5) | DT-002 covers genuine settings, browser settings, upgrade screen, free limits; the 759 R2 rows figure matches DT-002. U6 (open the code-built lists) and U9 (FTP link) are not in DT-002's steps; the dossier says U9 needs the sponsor's agreement | Correct; U6 / U9 need a DT-002 amendment or "not requested" |
| DSK-001 | None; states DT-001/002/004 are Android-only and reports the trial-install gap to the PM | Correct | Correct |
| AND-006 | DT-004 (T-A6-03; T-A6-02 and T-A6-04 "proposed additions") | DT-004 was amended at 18:02 with an FDM extra (traffic-mode numbers, seeding settings). The dossier (17:55) still calls these "proposed" | Correct; note is stale |
| DSK-003 | None (desktop) | Correct | Correct |
| DSK-002 | None (desktop) | Correct | Correct |
| AND-005 | DT-003 (T-A5-01, T-A5-02) | DT-003 asks for mobile-data use, Wi-Fi off / on, and a screenshot showing speed and connections — matches both | Correct |
| DSK-008 | None | Correct | Correct |

### 3.4 Scope rules (task item 6)

| Rule | Result | Notes |
|---|---|---|
| No payment research (§25) | **PASS** in all eight | Prices, editions, purchase SKUs, billing and ad SDKs recorded as competitor facts in §19 only; each dossier states payment infrastructure is out of scope |
| Security limited to §24 | **PASS with two notes** | Each §15 table covers the six considerations. Facts beyond §24 are recorded as facts and marked not researched (IDM virus-scan hook; FDM 2023 Linux incident; JD installer adware history). AND-006 tasks T-A6-01 ("observe network traffic … if the sponsor approves") and T-A6-06 (remote-control encryption strength) drift toward security research; they should be closed as DEFERRED (§25) unless a §24 item needs them (F-15) |
| No circumvention treated as a feature (§8) | **PASS** for AND-001, AND-002, DSK-001, AND-006, DSK-003, AND-005, DSK-008; **CONDITIONAL** for DSK-002 | AND-002 handles the DRM request option correctly (§8, §23). AND-002's "HLS AES-128 with user key" (worth adopting) is decryption with an authorised key, not DRM, but the dossier should say so in the §8 terms (encrypted file vs DRM) (F-16). DSK-002 presents captcha OCR, paid captcha-solving services, remote solving, IP reconnect "for per-IP hoster limits" and debrid unlock as advanced features; §23 rejects reconnect only on feasibility grounds and §22 leaves paid solvers as a non-default option (F-06) |
| Source legality (§8 "used only where legally accessible") | **Open question** for AND-002 | The only 1DM+ APK read is a third-party "Premium" repackage (SRC-00010 file name `1DM_v20_0__Premium_.apk`, signing file BALA.RSA, LITEAPKS strings). The dossier is transparent about it, but whether a cracked copy of a paid app is an admissible research source is not ruled (F-04) |

## 4. Per-dossier review

Status codes in the tables: **Agree** — the dossier's status is justified. **Over** — the status claims more than the evidence. **Under** — less than the evidence supports. Evidence column names what I checked.

### 4.1 AND-001 — ADM

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | INSPECTED (D) | Agree | team1 §2A A001–A023; inventory row "Main list" |
| 2 | INSPECTED (D), ranges unread | Agree, with note | All 10 categories itemised (A491); ranges → DT-001 |
| 3 | PARTIAL (D) | Agree | Hidden TORR_* keys without UI |
| 4 | PARTIAL (D) | Agree | Per-state visibility unknown |
| 5 | INSPECTED (D) | Agree | Properties 45 rows, context menu 19 rows |
| 6 | INSPECTED (D, A) | Agree | Scheduler + per-download scheduler (#44) |
| 7 | INSPECTED (D) | Agree | A516–A521 |
| 8 | INSPECTED (D, A) | Agree | A518 (937 extensions verified in team1), A519, A520 |
| 9 | PARTIAL (D) | Agree | .db / .xml formats unread |
| 10 | PARTIAL (D) | Agree | DT-004 |
| 11 | INSPECTED (D) | Agree | A426–A486; retry 128 / 16 s verified |
| 12 | PARTIAL (D) | Agree | Step tables in code |
| 13 | PARTIAL (D, E) | Agree | TalkBack not investigated |
| 14 | INSPECTED (D) | Agree; class note EC-6 | Tier1 classes the integrator code C |
| 15 | PARTIAL (A) | Agree | Changelogs 9.x–14.x missing |
| 16 | PARTIAL (D) | Agree | No device test |
| 17 | PARTIAL (A, D) | Agree | |
| 18 | NOT INVESTIGATED, reason given | Agree | FAQ unreadable; no API docs found |

Coverage statement 8 / 9 / 1 matches the table.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | `adm_apk_delta.csv` 553 rows, 545 confirmed, 8 likely | CSV recount | CONFIRMED |
| 2 | APK category counts (Engine 87 … Monetisation 5) | CSV recount | CONFIRMED |
| 3 | 479 T0 rows: 454 / 23 / 2; feasibility 435 / 38 / 4 / 2; category split | baseline recount | CONFIRMED |
| 4 | Import: 484 records on 483 IDs, D 451, E 30, F 2, A 1 | Import file (rows whose app_id **contains** AND-001; exact match gives 460) | CONFIRMED (method should be stated) |
| 5 | Tier1: 468 / 9 / 2; D-static 440, A 32, D 2, E 2, F 2, C 1; High 451, Medium 21, Low 7 | Tier1 CSV recount | CONFIRMED |
| 6 | Max errors 128, pause 16 s | team1 #21, A196 | CONFIRMED |
| 7 | jlibtorrent 1.2.19.0 for 4 ABIs | team1 A531 | CONFIRMED |
| 8 | 937 link-capture extensions | team1 A518 | CONFIRMED |
| 9 | 29 locales; Arabic 563 of 566 | team1 #179, A547 | CONFIRMED |
| 10 | 14.0.38, versionCode 140038, minSdk 26, targetSdk 34 | `apk_out/manifest_info.json` | CONFIRMED |
| 11 | Feasibility split 428 / 47 / 25 / 24 / 24 / 5 | CSV recount | CONFIRMED |
| 12 | Play listing: 100M+, 4.4, 1.01M / 957K, "Contains ads", no IAP flag, data may be shared / not encrypted / cannot be deleted; **"Updated on Nov 9, 2026"** | WebFetch of SRC-00464 | **PARTIAL** — all metrics, flags and data-safety lines reproduced; the page served to me showed "Updated on Aug 22, 2026" and no version. The current-version claim 14.0.44 is not reproducible from the listing |

### 4.2 AND-002 — 1DM / 1DM+

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | INSPECTED (D), repackaged | Agree only as "provisional" | Rests solely on SRC-00010 (repackaged); see F-05 |
| 2 | INSPECTED (D), 21 preference files | Agree only as "provisional" | prefs.txt confirms the files; genuine screens NOT INVESTIGATED (own inventory row) |
| 3 | INSPECTED, "code-built lists not read" | **Over** → PARTIAL | The dossier's own qualifier |
| 4 | INSPECTED (D) | Agree only as "provisional" | 51 menu files |
| 5 | INSPECTED (D) | Agree only as "provisional" | |
| 6 | INSPECTED (D, A) | Agree | Vendor rows D-118–D-127 |
| 7 | INSPECTED (D, A) | Agree | D-168 vendor FAQ |
| 8 | INSPECTED (D, A) | Agree | FTP absence stated |
| 9 | INSPECTED (D, A) | Agree | Vendor D-139, D-165, D-166 |
| 10 | PARTIAL | Agree | DT-004 |
| 11 | INSPECTED (D) | Agree only as "provisional" | Strings only |
| 12 | PARTIAL | Agree | |
| 13 | INSPECTED, "TalkBack untested" | **Over** → PARTIAL | AND-001 and AND-006 mark the same situation PARTIAL |
| 14 | INSPECTED (A, D) | Agree | Vendor FAQ SRC-00567 |
| 15 | INSPECTED (A) | Agree | Changelog re-read by WebFetch |
| 16 | PARTIAL | Agree | |
| 17 | PARTIAL (A) | Agree | 11.0 is the oldest published entry (WebFetch) |
| 18 | INSPECTED (A) | Agree | |

Coverage statement 14 / 4 / 0 matches the table; with my two corrections it becomes 12 / 6 / 0.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 1,369 APK rows, 1,341 confirmed, 28 likely | delta recount | CONFIRMED |
| 2 | APK category counts (Browser 407 … Monetisation 15) | delta recount | CONFIRMED |
| 3 | Baseline 1,242: T1 1,022, T0 220; 1,217 / 22 / 3; feasibility 1,158 / 74 / 7 / 3; 778 new rows from the APK | baseline recount (origin column) | CONFIRMED |
| 4 | Import 1,243 records on 1,242 IDs: D 1,209, E 31, F 3 | import file | CONFIRMED |
| 5 | **Merge map "691 MATCH, 665 NEW, 13 NOISE" (`onedm_merge_map.csv`)** | `onedm_merge_map.csv`: 578 / 778 / 13; 691 / 665 / 13 is `onedm_merge_map_before_review.csv` | **FAILED** — pre-review numbers cited as the reviewed map; contradicts the dossier's own "778 new rows" |
| 6 | 165 of 691 matches wrong or partial before correction | `onedm_merge_review.csv` (83 WRONG + 82 PARTIAL); IMPORT_NOTE line 40 | CONFIRMED |
| 7 | Tier1: 1,229 / 7 / 3 / 3; D 1,133, A 105, F 3, C 1; Medium 1,156 | Tier1 CSV | CONFIRMED |
| 8 | Signing file BALA.RSA; LITEAPKS, 9mod strings | `onedm_android_apk.md` line 6 | CONFIRMED |
| 9 | OkHttp 5.3.2 | ODM-1355; report line 2241 | CONFIRMED |
| 10 | Arabic 1,150 of 3,068 (37.5 %) | report line 2275 | CONFIRMED |
| 11 | Parts 1–32 default 8; downloads 1–30 default 3; retry 999,999; timeout 60 s; torrent 500 / 500 | `apk_out/odm/extracted/prefs.txt` (stored 0–31 default 7, 0–29 default 2; displayed +1 per ODM-0144) | CONFIRMED (the +1 display offset is the report's inference) |
| 12 | minSdk 24, targetSdk 35, versionCode 30257, 31 permissions | `apk_out/odm/manifest_info.json` | CONFIRMED |
| 13 | 20.0 (20257 / 30257) 15 Oct 2026; 18.2 8 Apr 2025; 11.0 15 Mar 2020; 20.0 features incl. password manager, userscripts, overlay player, translation, AVIF/HEIC/JPEG XL | WebFetch SRC-00566 | CONFIRMED (the entry says "Backup & Restore", not "2.0") |

### 4.3 DSK-001 — IDM

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | PARTIAL (A, F) | Agree; F rows are recollection (F-07) | SRC-00638 |
| 2 | INSPECTED (A) | Agree | Options page lists nine tabs (WebFetch); note the page text itself says "seven tabs" |
| 3 | PARTIAL (A, F) | Agree | |
| 4 | PARTIAL (A, F) | Agree | |
| 5 | PARTIAL (A, F) | Agree | |
| 6 | INSPECTED (A) | Agree (SRC-00631 not re-fetched by me) | |
| 7 | INSPECTED (A) | Agree | |
| 8 | INSPECTED (A) | Agree | |
| 9 | PARTIAL (A, F) | Agree | `.ef2` from recollection |
| 10 | PARTIAL (A, F) | Agree | |
| 11 | PARTIAL (A) | Agree | |
| 12 | PARTIAL (A) | Agree | |
| 13 | INSPECTED (A) | **Over** → PARTIAL | Screen-reader support not addressed; other dossiers mark this PARTIAL |
| 14 | PARTIAL (A, F) | Agree | |
| 15 | INSPECTED (A) | Agree | News page 2.8 → 6.43 b18 (WebFetch) |
| 16 | NOT INVESTIGATED, reason given | Agree | No binary, no trial |
| 17 | INSPECTED (A) | Agree | WebFetch |
| 18 | PARTIAL (A) | Agree | |

Coverage statement 7 / 10 / 1 matches the table.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Baseline 258: T2 128, T1 70, T0 60; 246 / 7 / 5; feasibility 179 / 51 / 22 / 6 | baseline recount | CONFIRMED |
| 2 | Import 258: D 246, E 7, F 5 | import file | CONFIRMED |
| 3 | Current 6.43 Build 18, 4 Nov 2026; b15 8 Oct; b12 1 Oct; listed fixes | WebFetch SRC-00599 | CONFIRMED |
| 4 | First release 2.8, 2 June 2001 | WebFetch SRC-00599 | CONFIRMED |
| 5 | Options dialog: 9 tabs incl. Site logins, Dial-Up / VPN, Sounds; PAC; download quota | WebFetch SRC-00633 | CONFIRMED |
| 6 | Options > Connection: "default max connections (8 default, up to 32)" cited to SRC-00633 | WebFetch SRC-00633 gives no default or maximum; team2 I-005 cites I-NEWS, I-F8, X-HDG, I-OPT-OLD | **PARTIAL** — value supported via I-005, not by the page cited in the inventory row |
| 7 | **Tier1 section: "All 258 IDM rows are NOT CHECKED … class F, confidence Low"** | Tier1 CSV (time 18:25): 228 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED; A 251, F 7; High 200 | **FAILED** — stale (the CSV was rewritten after the dossier, 17:59); the section must be replaced |
| 8 | SRC IDs (00599 news, 00633 options, 00638 using, 00631 scheduler, 00624 CLI, 00500 buy, 00598 features) | `SOURCE_REGISTRY_import.csv` | CONFIRMED |
| 9 | I-005 content "default 8; selectable up to 32 (6.18 b8)" | team2 line 105 | CONFIRMED |

### 4.4 AND-006 — FDM Android

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | INSPECTED (C) | Status agree; class per R-1 | QML read (S1) |
| 2 | INSPECTED (C); C++ defaults not recovered | Agree, with note | DT-004 extra now asks for the numbers |
| 3 | INSPECTED (C) | Agree | |
| 4 | INSPECTED (C) | Agree | Hidden Troubleshooting page |
| 5 | INSPECTED (C) | Agree | FDM-0032…0081 |
| 6 | INSPECTED (C, D) | Agree | |
| 7 | PARTIAL | Agree | |
| 8 | PARTIAL | Agree | |
| 9 | INSPECTED (C) | Agree | Absence of export stated |
| 10 | PARTIAL | Agree | DT-004 |
| 11 | INSPECTED (C) | Agree | |
| 12 | PARTIAL | Agree | |
| 13 | PARTIAL | Agree | |
| 14 | PARTIAL | Agree | |
| 15 | PARTIAL (E) | Agree | |
| 16 | INSPECTED (C, D) | Agree | |
| 17 | NOT INVESTIGATED, reason given | Agree; Play release history not attempted (T-A6-07) | |
| 18 | NOT INVESTIGATED, reason given | Agree | |

Coverage statement 9 / 7 / 2 matches the table.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 288 rows listed; 251 Read (C) / 37 Inferred (D) | Dossier table recount; delta 251 confirmed / 37 likely | CONFIRMED |
| 2 | Merge map 253 MATCH, 33 NEW, 2 NOISE | `fdm_merge_map.csv` | CONFIRMED |
| 3 | Baseline rows naming "FDM Android 6.36.0 (APK)" 299, "FDM Android 6.36.0" 33, "FDM Android" 16 | baseline recount | CONFIRMED |
| 4 | 6.36.0.7132, versionCode 14265, minSdk 28, targetSdk 36 | `apk_out/fdm/manifest_info.json` | CONFIRMED |
| 5 | 14 permissions incl. CAMERA, RECORD_AUDIO, BLUETOOTH, AD_ID | manifest_info (15 entries, one is the app's own receiver permission) | CONFIRMED |
| 6 | specialUse subtype "… more than 6 hours … dataSync is not suitable anymore" | `apk_out/fdm/AndroidManifest.xml` line 6871 | CONFIRMED |
| 7 | libcurl 8.7.1, libssh2 1.11.0, OpenSSL 3 | `fdm_android_apk.md` lines 64, 290 | CONFIRMED |
| 8 | 967 file extensions in the VIEW filter | report lines 43, 239 | CONFIRMED |
| 9 | Arabic file 1,429 strings | report lines 11, 510 | CONFIRMED |
| 10 | Developer SoftDeluxe, Inc. (per team4) | team4 line 44 | CONFIRMED |
| 11 | Battery threshold default 15 %; font zoom 70–140 % | FDM-0221, FDM-0248 | CONFIRMED |
| 12 | Download page: 6.36.0 armv8 58 MB, armv7 52 MB, Play link | WebFetch S6 | CONFIRMED |
| 13 | Features page still says "Version 6.35 — now available" | WebFetch S7 | CONFIRMED |

### 4.5 DSK-003 — FDM desktop

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | PARTIAL (A, D) | Agree | Feature names only |
| 2 | PARTIAL (D) | Agree, caveat | Desktop QML in the Android library |
| 3 | NOT INVESTIGATED | Agree | |
| 4 | NOT INVESTIGATED | Agree | |
| 5 | PARTIAL (D) | **Over** → NOT INVESTIGATED for context menus | Desktop context items "assumed shared … NOT verified"; only the standalone window has a (TechSpot) source |
| 6 | PARTIAL (D) | Agree | |
| 7 | PARTIAL (D) | Agree | |
| 8 | PARTIAL (D) | Agree | |
| 9 | PARTIAL (D), QML only | Agree, caveat | |
| 10 | PARTIAL (D) | Agree | |
| 11 | NOT INVESTIGATED | Agree | |
| 12 | NOT INVESTIGATED | Agree | |
| 13 | PARTIAL (A, D) | Agree | 24 languages verified (WebFetch) |
| 14 | PARTIAL (A, D) | Agree | Add-on support verified |
| 15 | PARTIAL (A, D) | Agree | |
| 16 | PARTIAL (D) | Agree | |
| 17 | PARTIAL (A) | Agree | Download-page version list verified |
| 18 | NOT INVESTIGATED | Agree | |

Coverage statement 0 / 13 / 5 matches the table; with my correction 0 / 12 / 6.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 49 baseline rows name FDM desktop variants | baseline recount ("FDM", "FDM (desktop)", "FDM (legacy)", "FDM (legacy 3.9)") | CONFIRMED |
| 2 | §5: 46 rows, A 17 / D 27 / F 2 by first class | dossier recount | CONFIRMED |
| 3 | Checklist 0 / 13 / 5 | dossier recount | CONFIRMED |
| 4 | Platform table (Windows 6.36.0 50 MB, 6.24, 3.9.7 XP; macOS ARM 57 / Intel 60, 6.30.3, 6.24, 5.1.38; Linux 40 MB) | WebFetch S5 | CONFIRMED |
| 5 | Features page: "6.35", 24 languages, add-ons, start from Android, "No ads. No charge.", legacy 3.9 items | WebFetch S6 | CONFIRMED |
| 6 | A-0113 traffic modes "Officially documented (concept)", class A, S6 | WebFetch S6: "Traffic control — Balance downloads and browsing"; no modes; board_B row 17 agrees | **PARTIAL** — concept A, modes D (Wikipedia) only |
| 7 | Board B recommendation 3: mark FDM "incomplete" until a settings list exists | board_B line 401 | CONFIRMED |
| 8 | 554 QML files recovered, 281 desktop | `fdm_android_apk.md` line 10 (554 total, 273 Android) | CONFIRMED |
| 9 | Vendor SoftDeluxe, Inc. per team4 | team4 line 44 | CONFIRMED |

Not carried in the dossier: the Tier1 CSV now holds 49 FDM desktop rows (37 CONFIRMED, 11 NOT FOUND, 1 NOT CHECKED; A 34, D 14, F 1).

### 4.6 DSK-002 — JDownloader 2

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | PARTIAL (C, D) | Agree | |
| 2 | PARTIAL (C) | Agree | |
| 3 | PARTIAL (C, A) | Agree | Advanced Settings not read in full |
| 4 | PARTIAL (C) | Agree | |
| 5 | PARTIAL (C, A) | Agree | |
| 6 | INSPECTED (C) | Agree | board_B row 8 verified GeneralSettings.java defaults |
| 7 | PARTIAL (A, C) | Agree | |
| 8 | PARTIAL (C, A, F) | Agree | |
| 9 | PARTIAL (C, F) | Agree | |
| 10 | PARTIAL (C) | Agree | |
| 11 | PARTIAL (C, A) | Agree | |
| 12 | PARTIAL (C) | Agree | |
| 13 | PARTIAL (A, D) | Agree | |
| 14 | INSPECTED "at the level of namespaces; method-level behaviour not read" | **Over** → PARTIAL | Own qualifier |
| 15 | NOT INVESTIGATED, reason given | Agree | Continuous deployment |
| 16 | PARTIAL (C) | Agree | |
| 17 | NOT INVESTIGATED, reason given | Agree | No version on download page (WebFetch) |
| 18 | PARTIAL (A) | Agree | |

Coverage statement 2 / 14 / 2 matches the table; with my correction 1 / 15 / 2.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 175 rows; T2 110, T1 44, T0 19, T3 2; feasibility 107 / 51 / 16 / 1 | baseline recount | CONFIRMED |
| 2 | Classes C/A 167, D 7, F 1 | dossier table recount | CONFIRMED |
| 3 | AppWork GmbH; Java 8+ / OpenJDK 11+ | team3 line 273 | CONFIRMED |
| 4 | Mirror snapshot 1,104 hoster + 680 decrypter files | board_B row 21 | CONFIRMED |
| 5 | MyJDownloader AES-128-CBC + HMAC-SHA256 | team3 line 417 | CONFIRMED |
| 6 | Pause trickle 10,240 B/s; Click'n'Load port 9666 localhost | team3 lines 285, 324 | CONFIRMED |
| 7 | 3 downloads, 1 chunk (1–20), 128 MB kept free | board_B row 8 (GeneralSettings.java) | CONFIRMED |
| 8 | Download page: "free, open-source"; no version; installers incl. Windows alternative "Java 1.8" without offers, four macOS builds, MULTIOS JAR; donate button | WebFetch S4 | CONFIRMED |

Stale: "Tier1_Evidence_Verification.csv did not exist" — it now holds 175 JD rows (145 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED; C 118, A 33, D 17, F 7), which supplies the missing C / A split.

### 4.7 AND-005 — Turbo Download Manager (short form)

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | INSPECTED (C) | Status agree; class per R-1 | |
| 2 | INSPECTED (C) | Agree | 13 preference files, 70 entries |
| 3 | INSPECTED (C, D); hidden keys' effects unknown | **Over** → PARTIAL | Line 12 is PARTIAL for the same keys |
| 4 | PARTIAL | Agree | |
| 5 | PARTIAL | Agree | |
| 6 | INSPECTED | Agree | |
| 7 | INSPECTED | Agree | |
| 8 | INSPECTED | Agree | |
| 9 | INSPECTED | Agree | Absence of export stated |
| 10 | PARTIAL | Agree | DT-003 |
| 11 | INSPECTED | Agree | |
| 12 | PARTIAL (D) | Agree | |
| 13 | PARTIAL | Agree | |
| 14 | INSPECTED | Agree | |
| 15 | NOT INVESTIGATED | Agree | |
| 16 | INSPECTED | Agree | |
| 17 | NOT INVESTIGATED, class "D" | Status agree; class should be "—" | |
| 18 | NOT INVESTIGATED | Agree | |

Coverage statement 10 / 5 / 3 matches the table; with my correction 9 / 6 / 3.

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | **Merge map 195 MATCH, 34 NEW, 12 NOISE** (header and §5) | `turbodm_merge_map.csv`: 190 / 39 / 12; 195 / 34 / 12 is the before-review copy | **FAILED** — same defect as Phases 1–7 review F-09, still not corrected |
| 2 | **240 baseline rows naming Turbo** (S5) | baseline recount: 239 | **FAILED** — same as F-09 |
| 3 | 241 rows TDM-0001…0241 | delta recount | CONFIRMED |
| 4 | C 185 (69 + 73 + 17 + 26) / D 56 | `turbodm_android_apk.md` §2 census | CONFIRMED against S1; but S2's status column says 176 confirmed / 65 likely (the two sources disagree by 9 rows) |
| 5 | Package com.okythoos.android.tdmpro, 8.05, code 805, minSdk 26, targetSdk 34 | `apk_out/tdm/manifest_info.json` | CONFIRMED |
| 6 | Max connections default 3, ceiling 9 | `apk_out/tdm/extracted/integers.xml` lines 58, 82 | CONFIRMED |
| 7 | 13 permissions incl. CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS | manifest_info | CONFIRMED |
| 8 | Checksum MD5 / SHA-1 / SHA-256, no compare field | TDM-0124 | CONFIRMED |
| 9 | AdMob + UMP; no Firebase SDK beyond gms measurement classes | S1 line 15 | CONFIRMED |

### 4.8 DSK-008 — aria2 (short form)

**Checklist**

| # | Dossier status (class) | Review | Evidence / note |
|---|---|---|---|
| 1 | INSPECTED (A) | Agree | |
| 2 | INSPECTED (A) | Agree | 197 options (board_B row 1) |
| 3 | INSPECTED (A) | Agree | |
| 4 | "INSPECTED for applicability, no content" | **Over** → record as NOT APPLICABLE (NOT INVESTIGATED with reason "CLI has no contextual actions") | Nothing was inspected |
| 5 | INSPECTED via RPC | Agree | |
| 6 | INSPECTED | Agree | |
| 7 | PARTIAL (A, D) | Agree | |
| 8 | INSPECTED (A) | Agree | Protocol sentence verified (WebFetch) |
| 9 | INSPECTED | Agree | |
| 10 | INSPECTED | Agree | |
| 11 | INSPECTED | Agree | |
| 12 | INSPECTED | Agree | |
| 13 | PARTIAL | Agree | |
| 14 | INSPECTED | Agree | 36 methods (team3 line 152) |
| 15 | PARTIAL | Agree | |
| 16 | PARTIAL (C, A) | Agree | |
| 17 | PARTIAL | Agree | |
| 18 | INSPECTED | Agree | Manual; second half re-read open (T-D8-02) |

Coverage statement 13 / 5 / 0 matches the table; with my correction 12 / 5 / 1 (not applicable).

**Claim checks**

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 159 rows; T1 119, T0 29, T2 10, T3 1; 155 / 4; feasibility 135 / 15 / 8 / 1 | baseline recount | CONFIRMED |
| 2 | "80 of them name only aria2 or aria2 plus one front-end" | baseline: 80 rows name aria2 plus at most one other product; only 59 if the other must be a front-end | **PARTIAL** — wording |
| 3 | Manual 1.37.0: `-x` default 1; `-s` 5; `-k` 20M (1M–1024M); `-j` 5; check-certificate true; min TLS 1.2; disk cache 16M; protocol sentence | WebFetch S4 | CONFIRMED |
| 4 | ADR-003 states "aria2 defaults to 16 per server and 1 MiB minimum split" | ADR-003 line 14 | CONFIRMED — the proposed ADR-003 correction is valid |
| 5 | 197 option directives | board_B row 1, line 23 | CONFIRMED |
| 6 | 36 RPC methods | team3 line 152 | CONFIRMED |
| 7 | Spike X6: adaptive 6.29 s, round-robin 6.89 s, first-only 12.82 s | `SPIKES/SUMMARY.md` line 13 | CONFIRMED |
| 8 | Licence GPL-2.0-or-later with OpenSSL exception (Board B, `src/main.cc`) | board_B rows 4, 27 | CONFIRMED |

## 5. DSK-003 (FDM desktop): re-class recommendation

**Finding under review.** The Phases 1–7 review (F-06) recorded that DSK-003 inspected 0 of 18 checklist lines, was self-declared incomplete and recommended "complete DSK-003 or downgrade it to a registry entry"; its gate table rejected it.

**What I found.** The 0 / 18 count is accurate and honestly reported. The dossier is not empty: 13 lines are PARTIAL (12 after my correction), 46 feature rows are sourced, the platform and version facts check out against the vendor pages, and the desktop QML from the FDM Android library adds real but caveated evidence (tags, export / import, antivirus hook, add-ons, capture rules, power options). It is not "built from the homepage alone" (§10), but it is not an audit of the desktop product either: no desktop build was read, no setting was observed, and the Tier1 CSV finds 11 of its 49 baseline rows NOT FOUND.

**Recommendation.** Re-class it. Do not delete or downgrade it to a registry entry, because the QML findings and the cross-platform facts are not held anywhere else. As a full Tier 1 audit it stays **REJECTED — FURTHER WORK REQUIRED**. As a re-classed short-form "documentation-only" dossier I would accept it **WITH CONDITIONS**:

| # | Condition |
|---|---|
| 1 | Header and status line say "Short-form, documentation-only dossier — no build examined"; coverage reports "0 INSPECTED by design" |
| 2 | It is not counted as an audited Tier 1 application in any coverage figure (§11); MASTER_PROJECT_STATUS and the Phase 2 gate list it separately |
| 3 | Line 5 to NOT INVESTIGATED (desktop context menus assumed shared) |
| 4 | Desktop-QML class follows the Board ruling R-1 and matches AND-006 |
| 5 | The Tier1 result (37 CONFIRMED, 11 NOT FOUND, 1 NOT CHECKED of 49) is added, and the 11 NOT FOUND rows are marked UNKNOWN for the desktop |
| 6 | T-D3-01 (desktop settings tree) stays open as a Board-tracked gap; if FDM desktop remains Tier 1 after the Phase 1 gate, a full audit (installed build, by a desktop-capable reviewer or vendor support material) is required before Wave 1 closes |
| 7 | The same "documentation-only" label is defined once in the template or Research_Standards so that AND-005 / DSK-008 ("short form, every section present") and DSK-003 are not confused: short form = full evidence, condensed presentation; documentation-only = no product examined |

## 6. Findings

| # | Severity | Dossier(s) | Finding | Evidence | Required action |
|---|---|---|---|---|---|
| F-01 | **High** | All APK dossiers; DSK-003; Tier1 CSV; import | Evidence class for the same kind of evidence differs: static APK reading D (AND-001, AND-002, Tier1, import) vs C (AND-006, AND-005); the same FDM desktop QML is C in AND-006 and D in DSK-003; "likely" E vs D; vendor pages A vs D (import); Play listing A vs E; integrator code D vs C. The Tier1 CSV classes all 333 FDM Android rows D, the dossier 251 of them C | §3.2 EC-1…EC-9 | Board ruling R-1, then one re-label pass across dossiers, Tier1 CSV and import |
| F-02 | **High** | AND-005, AND-002 | Merge counts wrong. AND-005 still cites the before-review 195 / 34 / 12 and 240 rows (correct: 190 / 39 / 12, 239) — the Phases 1–7 review (F-09) asked for this fix and it was not made. AND-002 cites 691 / 665 / 13 as `onedm_merge_map.csv` (correct: 578 / 778 / 13), contradicting its own "778 new rows" | merge maps recounted | Correct both; the controller should check why an earlier correction was not applied |
| F-03 | **High** | DSK-001 (also AND-006, AND-005, DSK-002, DSK-003, DSK-008) | DSK-001's Tier 1 section says all 258 rows are NOT CHECKED, class F, Low. The CSV (rewritten 18:25) says 228 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED; A 251. Five other dossiers say the file did not exist; it now holds rows for AND-006, DSK-002 and DSK-003 that change their class and NOT FOUND picture | Tier1 CSV recount | Replace or add a Tier 1 section in each; carry the NOT FOUND rows as UNKNOWN |
| F-04 | **High** | AND-002 | All 1,369 APK rows (and 759 rows planned for release R2) come from a third-party cracked "Premium" repackage (file `1DM_v20_0__Premium_.apk`, BALA.RSA, LITEAPKS). The dossier is transparent, but §8 ("source code is used only where legally accessible") has not been applied: whether a cracked copy of a paid app is an admissible source is not ruled | SRC-00010; `onedm_android_apk.md` §1 | Board and sponsor ruling; DT-002 on the genuine app is the remedy; until then every row from the copy stays provisional |
| F-05 | Medium | AND-002 | 14 of 18 lines INSPECTED although lines 1–5 and 11 rest only on the repackaged copy; line 3 ("code-built lists not read") and line 13 ("TalkBack untested") are PARTIAL by the dossier's own words and by the standard used in AND-001 / AND-006 | §4.2 | Lines 3 and 13 → PARTIAL; mark lines resting only on SRC-00010 "provisional pending DT-002" |
| F-06 | Medium | DSK-002 | Captcha OCR, paid captcha-solving services, remote solving, IP reconnect "to obtain a new IP for per-IP hoster limits" and debrid unlock are listed as advanced features without a §8 assessment. §23 rejects reconnect on feasibility only; §22 leaves paid solvers as a non-default option. These are means of getting past site access controls and rate limits | DSK-002 §6, §22, §23; rows A-0451–A-0460, B-0709 | Record them as features of the competitor only, assess under §8, and ask the Board to rule whether they may ever be product functionality |
| F-07 | Medium | DSK-001 | Menus, dialogs and values "known only from memory" are recorded as F rows (dropdown values 1, 2, 4, 8, 16, 24, 32; menu-bar contents; `.ef2` export; progress-dialog tab names). §1 rule 2: pretrained knowledge is never evidence | DSK-001 Limits, inventory rows "F" | Convert to UNKNOWN investigation tasks with no values stated |
| F-08 | Medium | DSK-003 | 0 of 18 lines INSPECTED; not an audit of the desktop product | §5 | Re-class as documentation-only with the conditions in §5 |
| F-09 | Medium | AND-001 | Current version 14.0.44 rests on a Play "Updated on Nov 9, 2026" reading that I could not reproduce: the page served on 2026-11-18 showed "Updated on Aug 22, 2026" and no version (all other listing facts reproduced) | WebFetch SRC-00464 | Record as conflict C8; keep 14.0.44 as "per mirrors and the earlier listing read"; DT-001 About screen settles it |
| F-10 | Medium | IDM, JD, AND-005, DSK-008 | Over-stated INSPECTED lines: DSK-001 line 13 (screen reader not addressed), DSK-002 line 14 (namespaces only), AND-005 line 3 (same hidden keys PARTIAL in line 12), DSK-008 line 4 ("INSPECTED for applicability, no content") | §4.3, 4.6, 4.7, 4.8 | Change as shown in the checklist tables and update coverage statements |
| F-11 | Medium | DSK-002, DSK-008 | Per-row class missing: JD "C/A" for 167 rows; aria2 "A for all confirmed rows" asserted without per-row source links | §3.2 EC-8 | Use the Tier1 CSV split for JD; link aria2 rows to manual sections or keep the import's provisional class |
| F-12 | Low | AND-001 | U8 and conflict C1 point to DT-001 "About / Disable Ads", but DT-001 does not ask for the purchase screen; Tier1 NOT FOUND rows C-0467 and C-0485 cannot be settled by any phone screenshot | DT-001 text | Amend DT-001 (one screenshot of the Disable Ads screen, no purchase) or mark these "no request" |
| F-13 | Low | AND-006, DSK-003, DSK-002, AND-005, DSK-008 | Local source labels S1–Sn instead of SRC IDs; no EV IDs in any dossier | §3.1 | Map labels to SRC IDs when the registries are built |
| F-14 | Low | DSK-001 | Inventory row "Options > Connection" cites SRC-00633 for "8 default, up to 32"; that page states neither value (I-005 sources do) | WebFetch SRC-00633; team2 line 105 | Cite I-005's sources |
| F-15 | Low | AND-006 | Tasks T-A6-01 (observe network traffic) and T-A6-06 (remote-control encryption strength) go beyond §24 | §3.4 | Mark DEFERRED (§25) unless a §24 item needs them |
| F-16 | Low | AND-002 | "HLS AES-128 with user key" is listed as worth adopting without stating, in §8 terms, that it is decryption of an encrypted file with an authorised key and not DRM | AND-002 §21, §8 | Add one sentence |
| F-17 | Low | AND-005 | S1 census (185 confirmed / 56 inferred) and S2 status column (176 confirmed / 65 likely) disagree; the dossier uses S1 without noting it | §4.7 claim 4 | Record the difference |
| F-18 | Low | AND-006, AND-001 | AND-006 calls statically read rows "Officially documented, not independently verified" (vocabulary misuse); AND-006 calls the DT-004 FDM steps "proposed" though DT-004 was amended at 18:02; AND-001's import count uses a substring filter without saying so | §3.2 EC-9; DT-004; claim 4.1-4 | Wording fixes |
| F-19 | Low | DSK-008 | "80 rows name only aria2 or aria2 plus one front-end" — the 80 counts any one other product; 59 if it must be a front-end | baseline recount | Reword |
| F-20 | Info | All | No dossier has a recorded independent review; this report is the first. Corrections made after it must be re-checked by a reviewer other than their author (§15) | Review records | Add this review to each review record via the PM; schedule the re-check |

Positive results worth recording: every dossier reports coverage honestly (no "100 %" claims); every unknown is marked; the aria2 dossier found a real error in ADR-003 (verified); AND-002 kept the repackager strings out of the findings; no payment research was done.

## 7. Proposed changes to other phases (not edited here)

| Target | Change | Basis |
|---|---|---|
| ADR-003 Context line 14 | aria2 defaults are 1 connection per server (16 is the ceiling) and 20M minimum split (1M–1024M), not "16 per server and 1 MiB" | aria2 manual 1.37.0 (WebFetch); DSK-008 §24 |
| Tier1_Evidence_Verification.csv | Re-label FDM Android rows after R-1; the CSV and AND-006 must agree | F-01 |
| DT-001 | Optional extra screenshot: the Disable Ads screen (no purchase) | F-12 |
| DT-002 | Optional extra: screenshots of open code-built lists (tile actions, UA presets, backup categories) | AND-002 U6 |

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-03 (fresh independent agent) | 2026-11-18 | 7 ACCEPTED WITH CONDITIONS; DSK-003 REJECTED as a full audit, re-class to documentation-only recommended | F-01…F-20 above |
