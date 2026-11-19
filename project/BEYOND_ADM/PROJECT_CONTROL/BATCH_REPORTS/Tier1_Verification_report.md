# Tier 1 Evidence Verification — report

| Field | Value |
|---|---|
| Phase | 1 (evidence verification of the pre-Phase-1 baseline), fast track D-075 |
| Owner role | Team Verifier (Tier 1 verification) |
| Date | 2026-11-18 (first issue; correction round the same evening after IR-02 review finding F-02) |
| Status | DRAFT — fast track D-075, not yet reviewed. **Correction round 4 (Verifier with PR, 2026-11-18): IR4-03 and IR4-04 applied (§1.4); the headline is now 1,217 admissible CONFIRMED of 2,540 records; 1,133 records are INADMISSIBLE (D-082).** Earlier: corrected for IR-02 F-02, F-09, F-14; the correction itself has not been reviewed) |
| Output | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (2,540 records, 16 columns, parsed back with Python's csv module: every row has 16 fields). New columns: `verification_basis` (direct vs cross-reference) and `correction_2026_11_18` (what the correction round changed and why) |
| Inputs | `/home/claude/out/baseline_master.csv` (2,727 rows); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (feature_id, priority); research reports team1, team2, team3, team4; APK readings and deltas (`adm_*`, `onedm_*`, `fdm_*` in `/home/claude/research/`); merge maps; about 70 distinct pages read with WebFetch on 2026-11-18. Correction round: `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (F-02, §3, §4, F-09, F-14); `fdm_apk_delta.csv`; `fdm_merge_map.csv`; `fdm_android_apk.md`, `onedm_android_apk.md`, `team1_adm_android.md` (APK readers' own confidence labels) |
| Limits | Static reading only; nothing installed or run. WebFetch returns a summary with short quotes, not the raw page. **75% of the records (1,906) are cross-references to the earlier APK reading, not verifications: the APKs were not re-read** (§1.2, §2a). The correction round re-checked each FDM Android merge match against `fdm_apk_delta.csv` by reading; it did not re-check ADM or 1DM merge matches row by row. "CONFIRMED" means the source says it, not that it was tested. |

## الملخص بالعربية

**تصحيح الجولة الرابعة (18-11-2026):** قرار المجلس D-082 يقول إن نسخة 1DM+ المعاد تغليفها (المكسورة) ليست مصدر دليل مقبولاً. لذلك صارت نتيجة كل سجلاتها الـ1,133 «INADMISSIBLE (D-082)» (غير مقبول دليلاً) بدل «CONFIRMED»؛ فهي مؤشر لما يجب فحصه على التطبيق الأصلي فقط. الرقم الصادق الآن: 1,217 سجلاً مؤكَّداً بدليل مقبول من 2,540 (كان 2,341). وأعدنا فحص 43 سجلاً أزالت مراجعة الدمج الثانية روابطها: بقي 12 مؤكَّداً، وصار 9 جزئياً و6 غير موجود من بين الـ26 التي كانت مؤكَّدة، إضافة إلى C-0209. وقرأنا مصادر ADM مباشرة لثلاثة صفوف: A-0275 مؤكَّد من نصوص ADM ‏14.0.38، وA-0012 وC-0112 «مرجَّح» فقط من مقالين قديمين. التفاصيل في §1.4.

راجع هذا العمل مصدر كل ميزة في القائمة الرئيسية تنسبها القائمة إلى ADM أو 1DM/1DM+ أو IDM أو FDM (أندرويد وسطح المكتب) أو JDownloader: 1,921 صفًا و2,540 سجل دليل. **تصحيح بعد المراجعة المستقلة (F-02):** ليست كل السجلات "متحقَّقًا منها" بالمعنى نفسه. 614 سجلًا فقط تحقّقنا منها مباشرة من مصدر قرأناه اليوم (مواقع رسمية وشيفرة مصدرية)، و1,906 سجلات هي إحالة إلى قراءة سابقة لملفات APK لم نُعِد قراءتها: 985 منها عبر خرائط الدمج و921 تشير إلى صف APK مباشرة، و20 لم تُفحص. وقلنا خطأً إن سجلات ADM جاءت عبر "خريطة دمج مُراجَعة"؛ والصحيح أن خريطة ADM طوبقت بالقراءة ولم تُراجَع صفًا صفًا. وقلنا خطأً إنه لا يوجد تناقض في سجلات FDM؛ والصحيح أن B-0277 (تنزيل يوتيوب) متناقض لأن الميزة معطّلة في APK الخاص بـ FDM، ومثله C-0473 (المحدِّث داخل التطبيق). خفّضنا 63 سجلًا كانت "مؤكدة" وهي تعتمد فقط على صفوف APK وصفها قارئها بـ"محتمل" (likely)، وأعدنا فحص كل سجل FDM يعتمد على مطابقة دمج. النتيجة الجديدة: 2,341 مؤكدًا، و56 محتملًا، و37 مؤكدًا جزئيًا، و81 غير موجود في المصدر، و5 متناقضة، و20 لم تُفحص.

## 1. Method

1. **Scope.** A baseline row is in scope when its `found_in` names ADM, 1DM/1DM+, IDM, FDM (Android or desktop) or JDownloader. That gives 1,921 rows. One record was written per row and product, so a row naming three products has three records. Web and APK mentions of the same product were merged into one record; the APK was used when it existed.
2. **APK-backed records (class "D (static APK reading)").** These are ADM 14.0.38, 1DM+ 20.0 (a repackaged copy) and FDM Android 6.36.0.7132. The version comes from the APK report. The location is the APK delta ID or IDs plus the resource note. The source URL is a `file:` reference to the delta CSV; no web URL was invented. **These records are cross-references, not verifications: the APK was not re-read for them.** Two kinds exist (column `verification_basis`):
   - *Merge map to APK delta* (985): a delta row was linked to the baseline row by a merge map. The merge maps differ in quality. The **ADM map was matched by reading and was not reviewed row by row** (IMPORT_NOTE §4 item 2); the first issue of this report wrongly called it "the reviewed merge map". The 1DM+ map was corrected in an earlier review (`onedm_merge_review.csv`). The FDM map was changed by the 09:25 four-app review, which recorded changes only; IR-02's sample found 4 of 15 FDM matches imperfect (review §4.3).
   - *APK delta row cited directly, no merge map* (921): the baseline row is itself the delta row (for example `ODM-0551`, `FDM-0228`), or the first verifier cited a delta row by hand.
   Where a row note carries a "CORRECTION" from the APK that conflicts with the row text, the record is CONTRADICTED.
3. **Web-only records (direct).** Each claim was checked against a primary page fetched on 2026-11-18. Prompts asked yes/no questions about specific claims and requested short quotes. The quote or setting name is in `location_in_source`. Order of preference: the vendor's help, changelog or store listing first, then source code (class C), then secondary or tertiary pages (class D, Low or Medium confidence). Marketing-only claims are class E even when CONFIRMED.
4. **Order of work.** T0 and P0 rows came first, then IDM, JDownloader and FDM-desktop web rows. The file was saved after each product.
5. **Vocabulary.** CONFIRMED means the source states it. **LIKELY** (new in the correction round) means the only evidence is an APK delta row that its own reader marked `likely` (inferred from symbols, code strings or loose strings, not from a UI resource). **PARTIAL** (new) means the source supports part of the claim; the record says which part is missing. NOT FOUND means the claim is not in the source read; that is not proof of absence (§1 rule 4). CONTRADICTED means the source says something different, and the record states what. NOT CHECKED means no source was read, with the reason given.

### 1.1 Correction round (IR-02 finding F-02), 2026-11-18 evening

Done in four saved steps; each change is written in the record's `correction_2026_11_18` column.

| Step | What was done | Records changed |
|---|---|---|
| 1 | Every CONFIRMED APK record whose cited delta rows **for its own product** are all `likely` was set to LIKELY, confidence Low (the APK readers grade such rows "inferred from symbols or loose strings" / "inferred from code strings"). No record was upgraded: the evidence for these rows is a symbol or code string by nature, so re-reading the binary would again give only an inference. | 63 (FDM 35, 1DM 21, ADM 7). IR-02 counted 61 (FDM 33); its count included two FDM records (ADM-0378, ADM-0399) that also cite an ADM delta row marked `confirmed`, which is not FDM evidence |
| 2 | Each of the 300 FDM Android records that rest on a match to a baseline row (299 linked by `fdm_merge_map.csv`, plus C-0430 whose delta row was cited by hand) was compared, by reading, with the `fdm_apk_delta.csv` row(s) it cites (the other 33 FDM APK records are the delta row itself). Every record the review lists as wrong was corrected. | 47 results changed: FDM 46 (B-0277 and C-0473 CONTRADICTED; 7 NOT FOUND; 37 PARTIAL), JDownloader A-0458 PARTIAL. B-0104 location corrected (result kept); ADM-0455 annotated as a message string |
| 3 | The phrase "mapped to this baseline row by the reviewed merge map" was replaced in all 1,895 APK records that carried it, with the true status of the map used (or "no merge map" where the row is the delta row itself) | 1,895 notes (no result change) |
| 4 | Column `verification_basis` added: DIRECT / CROSS-REFERENCE (merge map) / CROSS-REFERENCE (delta row, no merge map) / NONE | all 2,540 |

Result changes by kind (old → new): CONFIRMED → LIKELY 56; CONFIRMED → PARTIAL 37; CONFIRMED → NOT FOUND 8; CONFIRMED → CONTRADICTED 2. Total 103 records (44 of them P0, 52 P1). Seven records first set to LIKELY in step 1 were then set to NOT FOUND, PARTIAL or CONTRADICTED in step 2, so 63 − 7 = 56 remain LIKELY. Confidence changed on all 103.

### 1.4 Correction round 4 (IR4-03, IR4-04), Verifier with PR, 2026-11-18

Source of the findings: `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_Phases_1_10.md` IR4-03 and IR4-04; rulings D-079 (5) and D-082 (1). Every change is written in the record's `correction_2026_11_18` column, beginning "Correction round 4". Nothing was installed or run; the ADM strings were read from the extracted `strings_default.xml` only.

**New result value — INADMISSIBLE (D-082).** The record's only source is a source that D-082 (1) rules not admissible as evidence: the third-party repackaged ("Premium") 1DM+ 20.0 APK. Such a record is a pointer to what to check on the genuine app (DT-002 on the Play version, or a genuine APK). It is not a verification, it is neither confirmed nor refuted, and it counts toward no verified, T0 or T1 status and toward none of the CONFIRMED / LIKELY / PARTIAL / NOT FOUND / CONTRADICTED totals. The evidence class label stays "D (static APK reading; repackaged source)" (D-079 (5)).

| Step | What was done | Records |
|---|---|---|
| IR4-03 | Every record of class "D (static APK reading; repackaged source)" set to INADMISSIBLE (D-082); previous result kept in the correction column | 1,133 (was CONFIRMED 1,110, LIKELY 21, NOT FOUND 1, CONTRADICTED 1) |
| IR4-04 (a) | The 42 records flagged "Merge review 2 removed the link … needs a re-check", plus C-0209 (ADM), which the census also found unsupported, re-checked against the current `adm_merge_map.csv` / `fdm_merge_map.csv` and the cited `*_apk_delta.csv` rows (and the review-2 reasons). Result set to what the links that remain support | 43: of the 27 CONFIRMED, 12 stay CONFIRMED, 9 become PARTIAL (A-0225, B-0625, A-0392, A-0395, B-0579, C-0209, C-0499, C-0505 for ADM; B-0088 for FDM Android), 6 become NOT FOUND (C-0062, C-0142, C-0206 for ADM; ADM-0226, A-0364, B-0366 for FDM Android); of the 16 non-confirmed, 12 PARTIAL become NOT FOUND, C-0071 stays PARTIAL, 3 NOT FOUND stay |
| IR4-04 (c)/(d) | ADM records of the three P0 T0 rows with no APK ID read again, directly: A-0275 from ADM 14.0.38 string s395 (ADM-0117) → CONFIRMED, class D, Medium; A-0012 and C-0112 from team1 sources S33 (tapscape, 16 Dec 2015, ADM 5.0.9) and S24 (afd-techtalk, 2016, modified 2025) → LIKELY, class D, Low (old versions; nothing in 14.0.38) | 3 |
| Census | After the re-check, 0 records with a merge-map basis rest only on links the current maps no longer hold that are still CONFIRMED (script census of all 985 merge-map records; the 29 unsupported cross-references of IR4-04 (b) are the 28 records above with a merge-map basis plus ADM-0226 for FDM Android) | — |

Tier consequences (master overrides in `/home/claude/work/master_overrides.csv`; Phase 8 in `Feature_Prioritization.md` §17): A-0225, B-0625, A-0392, C-0209, C-0112 T0 → T1 and P0 → P1; A-0012 T0 → T2, stays P0 by rule 8; A-0275 stays T0; C-0499 stays T0 on record only (payment, out of scope). The 775 master rows whose only evidence is the 1DM+ copy now carry status "unverified (repackaged source, D-082)" and the note "tier provisional: rests only on inadmissible evidence".

**Headline after correction round 4: 1,217 admissible CONFIRMED records of 2,540; 1,407 admissible records (1,217 CONFIRMED, 37 LIKELY, 34 PARTIAL, 95 NOT FOUND, 4 CONTRADICTED, 20 NOT CHECKED); 1,133 INADMISSIBLE.** The earlier headline 2,341 CONFIRMED counted 1,110 inadmissible records and is withdrawn.

## 2. Results per product (after correction round 4)

| Product | Records | CONFIRMED | LIKELY | PARTIAL | NOT FOUND | CONTRADICTED | NOT CHECKED | INADMISSIBLE (D-082) |
|---|---|---|---|---|---|---|---|---|
| ADM (AND-001) | 479 | 451 | 9 | 8 | 9 | 0 | 2 | 0 |
| 1DM / 1DM+ (AND-002) | 1,242 | 98 | 0 | 0 | 6 | 2 | 3 | 1,133 |
| IDM (DSK-001) | 258 | 228 | 0 | 0 | 23 | 0 | 7 | 0 |
| JDownloader 2 (DSK-002) | 175 | 144 | 0 | 1 | 23 | 0 | 7 | 0 |
| FDM desktop (DSK-003) | 49 | 37 | 0 | 0 | 11 | 0 | 1 | 0 |
| FDM Android (AND-006) | 337 | 259 | 28 | 25 | 23 | 2 | 0 | 0 |
| **Total** | **2,540** | **1,217** | **37** | **34** | **95** | **4** | **20** | **1,133** |

Before correction round 4 (superseded; it counted the repackaged 1DM+ records as CONFIRMED):

| Product | Rows in scope | Records | CONFIRMED | LIKELY | PARTIAL | NOT FOUND | CONTRADICTED | NOT CHECKED | Direct | Cross-ref. via merge map | Cross-ref. to delta row, no merge map |
|---|---|---|---|---|---|---|---|---|---|---|---|
| ADM (AND-001) | 479 | 479 | 461 | 7 | 0 | 9 | 0 | 2 | 37 | 340 | 100 |
| 1DM / 1DM+ (AND-002) | 1,242 | 1,242 | 1,208 | 21 | 0 | 7 | 3 | 3 | 106 | 346 | 787 |
| IDM (DSK-001) | 258 | 258 | 228 | 0 | 0 | 23 | 0 | 7 | 251 | 0 | 0 |
| JDownloader 2 (DSK-002) | 175 | 175 | 144 | 0 | 1 | 23 | 0 | 7 | 168 | 0 | 0 |
| FDM desktop (DSK-003) | 49 | 49 | 37 | 0 | 0 | 11 | 0 | 1 | 48 | 0 | 0 |
| FDM Android (AND-006) | 337 | 337 | 263 | 28 | 36 | 8 | 2 | 0 | 4 | 299 | 34 |
| **Total** | 1,921 distinct rows | **2,540** | **2,341** | **56** | **37** | **81** | **5** | **20** | **614** | **985** | **921** |

The first issue gave 2,444 / 73 / 4 / 19; its own CSV held 2,444 / 73 / **3** / **20** (IR-02 F-09). The first issue's per-product NOT CHECKED cells already summed to 20; only its total row said 19. The CSV is authoritative.

Evidence classes after correction round 4: 1,133 D (repackaged source, all INADMISSIBLE), 774 D (static APK), 378 A, 120 C, 63 E, 52 D (web), 20 F; confidence 401 High, 872 Medium, 1,267 Low. Before (superseded): 1,906 D (static APK); 459 A (official pages); 120 C (source code: the JDownloader GitHub mirror and the Aniyomi integrator); 33 D (secondary or tertiary web); 2 E (ADM marketing claims); 20 F (NOT CHECKED). Confidence after correction: 1,093 High, 1,294 Medium, 153 Low. The 1DM APK records are at most Medium because the copy is repackaged.

## 2a. Direct verification versus cross-reference — honest counts

After correction round 4:

| Basis | Records | CONFIRMED | LIKELY | PARTIAL | NOT FOUND | CONTRADICTED | NOT CHECKED | INADMISSIBLE (D-082) |
|---|---|---|---|---|---|---|---|---|
| DIRECT | 614 | 540 | 2 | 1 | 69 | 2 | 0 | 0 |
| CROSS-REFERENCE: merge map | 985 | 548 | 31 | 33 | 25 | 2 | 0 | 346 |
| CROSS-REFERENCE: APK delta | 921 | 129 | 4 | 0 | 1 | 0 | 0 | 787 |
| NONE | 20 | 0 | 0 | 0 | 0 | 0 | 20 | 0 |

Before correction round 4 (superseded):

| Basis | Records | CONFIRMED | LIKELY | PARTIAL | NOT FOUND | CONTRADICTED | NOT CHECKED |
|---|---|---|---|---|---|---|---|
| DIRECT: source read by the Verifier on 2026-11-18 (classes A, C, E, D-web) | **614** | 539 | 0 | 1 | 72 | 2 | 0 |
| CROSS-REFERENCE: merge map to APK delta (APK not re-read) | **985** | 900 | 40 | 36 | 7 | 2 | 0 |
| CROSS-REFERENCE: APK delta row cited directly, no merge map (APK not re-read) | **921** | 902 | 16 | 0 | 2 | 1 | 0 |
| NONE (no source read) | **20** | 0 | 0 | 0 | 0 | 0 | 20 |
| **Total** | 2,540 | 2,341 | 56 | 37 | 81 | 5 | 20 |

Only the 614 direct records are verifications in the sense of Research_Standards §1. The 1,906 cross-references are as reliable as the APK reading and, for 985 of them, the merge map: ADM map not reviewed row by row; 1DM+ copy repackaged; FDM map ≈ 27% imperfect on IR-02's 15-row FDM sample before this correction. Of the 1,802 cross-referenced records still CONFIRMED, the FDM ones (263) had their match re-checked by reading in this round; the 1DM (1,208 minus its direct records) and ADM ones did not, apart from step 1. IR-02's recommendation to re-check every APK record whose merge target has two or more rows is done for FDM only.

### Notes per product

- **ADM.** Web-only rows were checked against the Play listing (updated 9 Nov 2026), advancedapp.kz, and developer release notes mirrored on APKMirror (5.1.2, 6.3.5, 7.5, 8.5, 12.3) and Aptoide (10.5.2c). A 6.4.0 news article is used as a secondary source. The official site still says "9 parts" and "three files", while the listing says 16 and five; the site text is older. Two claims are not stated by any vendor page: the per-part progress bar and merging parts at the end. The 340 ADM merge-map records rest on a map that was **not reviewed row by row**; 7 ADM records are now LIKELY (User-Agent presets, intent extras, MIME table, CP1251 fallback: DEX constants only).
- **1DM / 1DM+.** The developer changelog (newest entry 20.0, 15 Oct 2026) and the FAQ confirm almost all web-only rows, including the intent extras, `action_start_all`/`action_pause_all`, and the `idmdownload`/`1dmdownload` schemes. The vendor's own sources conflict on FAT32: the FAQ says files over 2 GB are not supported, while the 20.0 changelog and the APK say 4 GB. 21 records are now LIKELY (code-string evidence only, for example the filter-list URLs, GM_* API names, jlibtorrent, the banner system ODM-1287).
- **IDM.** These rows were checked against news.html (6.43 Build 18, 4 Nov 2026), features2.html, and 19 help and FAQ pages. Changelog builds were corrected where the row was imprecise; for example, the per-download speed limit came in 6.07 Build 7. Not stated by the vendor: the connection-type value list, the "always turn on" limiter, recurring weekday schedules, per-download completion options, the sound event list, export to an IDM list file, and a DRM message.
- **JDownloader.** These rows were checked mainly against source files on the public GitHub mirror (class C, Medium to High). The mirror may lag the live build. Other sources were the official API docs (my.jdownloader.org) and six support-KB articles. Default values in the baseline match the code, for example 3 downloads, 1–20 chunks, 500 KB buffer and 128 MB free-space reserve. The proxy rows rest only on a third-party blog (Low). Corrected: A-0458 is PARTIAL (the KB article names 3 of the 8 services); B-0104's package-name history (25, max 250) is in `LinkgrabberSettings.java`, not `GeneralSettings.java`.
- **FDM desktop.** These rows were checked against the vendor features page; several items there are marked "Special for version 3.9 (LEGACY)". The 6.16.2 items rest on TechSpot (secondary) and the protocol items on Wikipedia (tertiary). "Snail mode" is NOT FOUND.
- **FDM Android.** The 4 web-only rows (the first issue said 5; the CSV holds 4) were confirmed on the Play listing. There is a conflict to log: the listing says "No data collected" and requests file and network permissions only, while APK 6.36.0 bundles Google Analytics for Firebase with the AD_ID permission (FDM-0277). After the match re-check, 263 of 337 FDM records remain CONFIRMED; 36 are PARTIAL (the FDM item covers part of a wider row, mostly a missing option or qualifier), 8 NOT FOUND, 2 CONTRADICTED and 28 LIKELY.

## 3. CONTRADICTED records

| our_id | feature_id | Product | Priority | Row says | Source says | Basis |
|---|---|---|---|---|---|---|
| C-0511 | F-MSC-0020 | 1DM / 1DM+ | **P0** | 1DM "removed Facebook and Instagram buttons in 12.8" | Changelog 12.8: "Removed downloads from facebook and instagram". The YouTube exclusion is confirmed by the listing and FAQ. Minor; correct the wording. | Direct |
| A-0128 | F-ENG-0102 | 1DM / 1DM+ | P1 | 1DM 15.0 scheduler gained a "download limit" | The changelog places it in **15.4**, and the 1DM+ 20.0 APK scheduler has only a speed-limit slider and a retry count, with no data or count limit. | Direct |
| B-0443 | F-BRW-0606 | 1DM / 1DM+ | P1 | "1DM has a single recursion level" | 1DM+ 20.0 APK grabber: a numeric Recursion level field (default 1, up to two digits) and a same-domain option. The changelog 12.1 also lists a recursion level. | Cross-ref. (delta row) |
| **B-0277** | F-MED-0008 | **FDM Android** | P2 | `found_in` names FDM for "YouTube downloading" (added by the FDM merge) | FDM-0146: YouTube downloading is **switched off** in 6.36.0 (feature flag YT never registered; string "YouTube downloads are not available"). The merge map attributes a disabled feature to FDM. Medium. | Cross-ref. (merge map) |
| **C-0473** | F-AOS-0031 | **FDM Android** | **P0** | FDM has an in-app updater | FDM-0256 / FDM-0288: the update toggles are in the shared QML, but the Updates feature is never registered in the Android binary; updates come from Google Play. Low (delta status `likely`). | Cross-ref. (merge map) |

**Correction.** The first issue said "No IDM, JDownloader, FDM or ADM row was contradicted." That was wrong for FDM: B-0277 and C-0473 are contradicted by the FDM APK reading, and 8 further FDM records are NOT FOUND and 36 PARTIAL after the match re-check (§1.1, §3a). No IDM, JDownloader or ADM record is contradicted. Two near-cases remain recorded as NOT FOUND or conflicts:

- **B-0367 (IDM).** 6.43 added MP4 *alongside* TS. A switch to turn TS off was not found.
- **B-0678 (JDownloader).** The Folder Watch interval is 10 s in the code but 1 s in the KB article. The row already records both values.

## 3a. Records changed to NOT FOUND or PARTIAL in the correction round

| our_id | Product | Priority | New result | Reason (short; full text in the CSV) |
|---|---|---|---|---|
| A-0047 | FDM Android | P0 | NOT FOUND | FDM-0204 is a symbol name only; does not show auto-resume after errors |
| ADM-0448 | FDM Android | P0 | NOT FOUND | FDM-0200's error catalogue has no "unknown error"; cited ADM row is not FDM evidence |
| C-0235 | FDM Android | P0 | NOT FOUND | Shipped translations only; no community-translation request |
| A-0373 | FDM Android | P1 | NOT FOUND | FDM-0064 is start/stop all seeding, not pause whole session |
| B-0300 | FDM Android | P1 | NOT FOUND | Quality pickers exist only in the desktop QML |
| B-0350 | FDM Android | P1 | NOT FOUND | Internal subtitle default list; no mobile selector |
| C-0387 | FDM Android | P1 | NOT FOUND | Firebase Analytics with no opt-out switch found |
| C-0430 | FDM Android | EXCLUDED | NOT FOUND | Firebase Analytics is not a crash SDK |
| A-0269, B-0093, B-0599, C-0024, C-0026, C-0067, C-0070, C-0071, C-0133, C-0144, C-0193, C-0250, C-0367 | FDM Android | P0 | PARTIAL | The FDM item covers part of the row; the missing option or qualifier is named in each record |
| A-0070, R-0009, R-0015, A-0244, A-0247, A-0283, A-0317, A-0479, A-0515, B-0026, B-0031, B-0048, B-0316, B-0553, B-0561, C-0022, C-0025, C-0027, C-0046, C-0087, C-0167, C-0360 | FDM Android | P1 | PARTIAL | Same |
| C-0405 | FDM Android | EXCLUDED | PARTIAL | AD_ID comes with Firebase; no ad SDK or ad consent |
| A-0458 | JDownloader 2 | P2 | PARTIAL | KB article names 3 of the 8 services |

These results concern the attribution of a feature to that product only. Many of these rows name other products whose evidence is CONFIRMED.

## 4. P0 rows NOT FOUND or NOT CHECKED

| our_id | feature_id | Product | Result | Remark |
|---|---|---|---|---|
| A-0012 | F-ENG-0005 | ADM | NOT FOUND | Merge at end rests on reviews; APK "Create empty file" suggests pre-allocation |
| A-0275 | F-NET-0013 | ADM | NOT FOUND | Cookie hand-over not documented; APK code handles Cookie headers (inferred) |
| C-0112 | F-UIX-0081 | ADM | NOT FOUND | Per-part progress bar not stated by vendor |
| C-0368 | F-SEC-0001 | ADM | NOT FOUND | No vendor statement on sign-in |
| C-0407 | F-UIX-0445 | ADM | NOT FOUND | No statistics screen in vendor text or APK |
| C-0467 | F-AOS-0016 | ADM | NOT FOUND | No accessibility statement |
| C-0510 | F-MSC-0019 | ADM | NOT CHECKED | 4PDA unreadable (DVGet sibling build) |
| C-0222 | F-UIX-0335 | 1DM | NOT FOUND | No adaptive/round icon statement (ADM part confirmed) |
| C-0235 | F-UIX-0338 | 1DM | NOT FOUND | No translation request (ADM part confirmed) |
| A-0270 | F-NET-0010 | IDM | NOT FOUND | IDM has only a global UA for manual adds |
| B-0595 | F-AUT-0007 | IDM | NOT FOUND | Recurring weekday schedule not on vendor page |
| B-0653 | F-AUT-0017 | IDM | NOT FOUND | Per-download completion options not documented |
| C-0388 | F-CFG-0086 | IDM | NOT FOUND | No tracker statement |
| A-0136 | F-ENG-0029 | JDownloader | NOT FOUND | Duplicate manager not located in the two settings files |
| B-0087 | F-BRW-0017 | JDownloader | NOT FOUND | Same |
| B-0496 | F-FIL-0001 | JDownloader | NOT FOUND | MD5 not named in GeneralSettings |
| B-0497 | F-FIL-0002 | JDownloader | NOT FOUND | SHA-1 not named in GeneralSettings |
| C-0468 | F-AOS-0029 | JDownloader | NOT FOUND | No font-size setting in GeneralSettings |
| A-0343 | F-PRO-0091 | FDM desktop | NOT FOUND | Torrent file selection not stated on vendor pages |
| A-0380 | F-PRO-0100 | FDM desktop | NOT FOUND | Seeding not stated |
| B-0110 | F-BRW-0023 | FDM desktop | NOT FOUND | No batch pattern downloader |
| A-0047 | F-ENG-0016 | FDM Android | NOT FOUND | Added in correction round (§3a) |
| ADM-0448 | F-UIX-0439 | FDM Android | NOT FOUND | Added in correction round (§3a) |
| C-0235 | F-UIX-0338 | FDM Android | NOT FOUND | Added in correction round (§3a) |

P0 records now CONTRADICTED: C-0511 (1DM), C-0473 (FDM Android). P0 records now PARTIAL: 13 (FDM Android, §3a). P0 records now LIKELY: see the CSV (filter `verification_result` = LIKELY). Whether each feature stays in R1 is for Phase 8 to decide.

## 5. Sources that could not be read or were not attempted

| Source | Status |
|---|---|
| 4PDA ADM/DVGet threads | Not attempted. Team1 reports they refuse automated reading. |
| Direct `curl` to any vendor site | The egress proxy refused it (403), so all reading was through WebFetch summaries. |
| Google Play pages | Read. The version is not shown on the page; the price of 1DM+ is not shown; the ADM "In-app purchases" flag was not reported this time, which conflicts with team1's re-read. |
| FDM blog posts (6.29 / 6.31 add-ons) | Not re-fetched; team3 reports the bodies are truncated. |
| 1DM Lite changelog, IDM buy and sale pages, IDM firewall FAQ, the MediaFire guide, JDownloader BubbleNotifyConfig, ChallengeResponseController and the plugin-defect KB | Not fetched in this session (20 NOT CHECKED records; 8 of them are payment or out-of-scope items). |
| JDownloader official SVN | Not used; the GitHub mirror was used and is labelled as such. |
| APK files themselves | Not re-read in either round. All APK-backed records cite the earlier readings (`*_apk*.md`, `*_apk_delta.csv`). |

## 6. What needs the sponsor's device tests

| Test | Records it would settle |
|---|---|
| DT-001 (ADM settings walk-through) | A-0012 merge at end, C-0112 per-part progress bar, C-0068/C-0069 speed graph and summary progress (6.4.0, absent from 14.0.38 strings), C-0102 free space in Editor, A-0275 cookie hand-over, C-0368 sign-in, C-0407 statistics, C-0467 TalkBack, B-0190 tapped links, the 7 LIKELY ADM records, and 440 APK records for differences between 14.0.38 and 14.0.44 |
| DT-002 (genuine 1DM / 1DM+) | All 1,133 APK-backed 1DM records (repackaged copy, Medium or lower; 21 LIKELY); A-0128 scheduler limit; B-0443 recursion level; A-0003 per-download parts in the editor; A-0510 waiting queue; the FAT32 2 GB vs 4 GB conflict |
| DT-003 (Turbo DM multi-network) | None in this scope (Turbo DM is not a Tier 1 product here) |
| DT-004 (ADM, 1DM, FDM baseline) | A-0049 / A-0048 resume after process death (1DM 20.0 claim), C-0322 / C-0323 autostart and resume at launch, background behaviour claims for all three apps; FDM "pause slow downloads" (A-0521); FDM A-0047 auto-resume after network loss; the 28 LIKELY FDM records (engine features seen only as symbols: segmented HTTP, HLS, FTP/SFTP, libtorrent) |

## 7. Proposed changes to Phases 8–10 files (not edited)

1. Feature_Prioritization.csv rationale for C-0511 should say "downloads removed", not "buttons".
2. FR text derived from A-0128 should treat the 1DM scheduler limit as a speed limit.
3. Record conflict notes for the FAT32 limit (1DM), Firebase in FDM Android against its data-safety form, the Folder Watch interval (JDownloader), and the ADM in-app purchase flag.
4. **New (correction round).** Remove FDM from the competitor evidence of B-0277 (YouTube) and C-0473 (in-app updater); B-0277's text already lists FDM among apps that exclude YouTube, so only `found_in` is wrong. The baseline A-0380 text "FDM Android reported download-only" conflicts with FDM-0061 (Disable seeding exists) and should be corrected.
5. **New.** Rows whose only Android evidence is an FDM record now PARTIAL, NOT FOUND, LIKELY or CONTRADICTED should not be treated as "confirmed on Android" when tiers and priorities are derived (IR-02 C-7). P0 cases: A-0047, A-0269, ADM-0448, B-0093, B-0599, C-0024, C-0026, C-0067, C-0070, C-0071, C-0133, C-0144, C-0193, C-0235, C-0250, C-0367, C-0473; most also have ADM evidence, which is unaffected.

## 8. WHAT HAVE WE MISSED?

- **Applications.** None new. ADM's site also lists Huawei AppGallery (C101486463), which is not in the registry as a channel note.
- **Features.** 1DM 20.0 adds a password manager with PIN/biometric lock and a password generator, which is wider than B-0245. IDM 6.43 has a "Parent web page" column and a SearchBar, which are already present. JDownloader LinkCrawler rules also carry headers and a package-name or password pattern, which is wider than B-0141. JDownloader EventTrigger has ON_NEW_FILE and ON_JDOWNLOADER_STARTED, which are not in B-0661/B-0662.
- **Technologies.** JDownloader's FFmpeg templates include dash2Opus, Ogg and WebM muxing (relevant to B-0526 remux).
- **Unanswered questions.** Do the ADM features read from the 14.0.38 APK still exist in 14.0.44? Is the 1DM+ copy's feature set identical to the genuine build? Do JDownloader mirror defaults match the live build? How many of the 340 ADM and 346 1DM merge-map records would fail the same match re-check that moved 46 of 300 FDM records?
- **Coverage honesty (correction round 4).** Only 1,217 records are admissible CONFIRMED; 540 of them were checked directly against a source, 677 are cross-references to admissible APK readings (ADM, FDM Android). The 1,133 repackaged-source records are INADMISSIBLE. *Earlier text:* 2,341 records say the source supports the claim; only 539 of those were checked directly against a source today, and 1,802 are cross-references to earlier APK readings. That covers the 1,921 in-scope rows only; the remaining 806 baseline rows (other products) were not part of this verification.

## Correction log — correction round 4 (Verifier with PR, 2026-11-18)

| Finding | Change | Where |
|---|---|---|
| IR4-03 | New result value INADMISSIBLE (D-082) defined (§1.4); 1,133 repackaged-source records set to it; headline restated: 1,217 admissible CONFIRMED (was 2,341) | CSV `verification_result`, `correction_2026_11_18`; header, Arabic summary, §1.4, §2, §2a, §8 |
| IR4-04 | 43 stale records re-checked against the current maps (26 + C-0209 CONFIRMED: 12 stay, 9 PARTIAL, 6 NOT FOUND); A-0275, A-0012, C-0112 ADM records re-read directly (CONFIRMED, LIKELY, LIKELY) | CSV; §1.4 |
| Check | CSV parsed back with Python's csv module: 2,540 records, 16 fields each, IDs and products unchanged | CSV |

