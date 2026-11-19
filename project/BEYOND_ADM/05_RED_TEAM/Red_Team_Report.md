# Red Team Report — Phase 5, download module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 5 — Independent Red Team Review (fast track D-075; Phases 5 onward re-run on the full baseline later) |
| Owner role | RT-1 Red Team Lead, with RT-2 (missing features), RT-3 (Android and legal), RT-4 (cost, battery, complexity). Reports to CEO (BD-01); reviewed by IR-01, then the sponsor |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/out/baseline_master.csv` (2,727 rows); `/home/claude/research/` (team1–team8, board_A/B/C, `*_apk*.md`, `*_apk_delta.csv`, `*_merge_map.csv`, `*_merge_review.csv`, `innovations.csv`, `requirements_report.md`); `/home/claude/out/build_plan.md`; `08_PRODUCT_REQUIREMENTS/` (Feature_Prioritization.csv 2,847 rows, PRD, FR, NFR); `09_SYSTEM_ARCHITECTURE/` (System_Architecture.md, ADR-001…019); `13_ROADMAP/` (Development_Roadmap.md, Release_Strategy.md, Dependency_Map.md); `12_TESTING/`; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` (1,099 cases); `03_TECHNICAL_RESEARCH/Android_APIs/Background_Execution.md`; `SPIKES/SUMMARY.md`; `00_GOVERNANCE/` (Directive Part 2 §21, Research_Standards, Decision_Log D-075…D-078) |
| Limits | Same underlying model as every other agent (Research_Standards §15 standing disclosure); I did not write any input. No application was run; "checked" means I read the cited file or page. Web checks: 11 searches and 13 page fetches (limit 15 searches). Page fetches return a machine summary of the page, so quoted text is as the fetch tool reported it. Row checks are a sample (≈100 rows), not a census. Security-vulnerability search is DEFERRED (§25); only the six §24 considerations are raised |


> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

راجع الفريق الأحمر خط الأساس (2,727 صفاً) والمتطلبات والمعمارية وخارطة الطريق والاختبارات والابتكارات. النتيجة: **لا يجوز اعتماد خط الأساس الآن**. من شروط الاكتمال العشرة في §21 لم يتحقق إلا جزء قليل: سجل المنافسين فارغ في مجلد المشروع، والتدقيقات الفردية غير مكتملة، ولا توجد فئات أدلة A–F ولا تاريخ وصول ولا إصدار لكل صف، والتكرار لم يُعالج، وقاعدة البيانات الموحدة لم تمر بضبط الجودة. أخطر النتائج: (1) 775 صفاً (28%) مصدرها الوحيد نسخة 1DM+ معاد تغليفها من طرف ثالث، ومنها أذونات حساسة (الكاميرا، الميكروفون، الموقع، QUERY_ALL_PACKAGES) ومكونات قد يكون المعيد أضافها (خدمة VPN، نظام لافتات)، وكلها مسجلة «مؤكدة» وذات أولوية P1؛ (2) قرار صاحب المشروع D-077 (عدم التسجيل لدى Google) لم يُنقل إلى خطة الإصدار ولا خارطة الطريق ولا المُحدِّث الذاتي، ومن 2027 لن يُثبَّت التطبيق على الأجهزة المعتمدة إلا عبر «المسار المتقدم»، وقد تفشل التحديثات؛ (3) نحو 245 صفاً هي نصوص رسائل أو أسماء أذونات وليست ميزات، و9 أزواج مكررة على الأقل داخل الحد الأدنى T0 مرتبطة بمتطلبات مختلفة؛ (4) ميزات تتحايل على ضوابط الوصول (تزوير X-Forwarded-For، تقليد بصمة TLS، رموز PO، انتحال هوية العميل في التورنت) مجدولة داخل النطاق خلافاً لقواعد المشروع §8 و§23؛ (5) تغطية الاختبارات شكلية: 6 فقط من 543 صفاً بأولوية P2 لها أي اختبار، ولم يُنفّذ أي اختبار؛ (6) سبعة «ابتكارات» موصوفة بأنها «غير موجودة في أي تطبيق» موجودة فعلاً (Unpaywall، KOReader/OPDS، AppVerifier، OONI Probe، F-Droid Nearby، تحديثات Google Play التفاضلية، Zotero)، واثنان منها موجودان أصلاً في خط الأساس نفسه. وجدنا 6 ميزات ناقصة موثقة بأدلة فقط؛ تغطية خط الأساس للميزات واسعة جداً، والمشكلة الكبرى هي الجودة والتكرار والأدلة لا النقص. العدد: 21 اعتراضاً (3 حرجة، 10 عالية، 5 متوسطة، 3 منخفضة). سجل المخاطر فُتح في `07_FEASIBILITY/Risk_Register.md`.

## 1. Verdict

**Baseline: NOT READY FOR APPROVAL.** Condition 9 of Part 2 §21 (Red Team gap analysis) is met by this report; conditions 1, 2, 4, 6 and 10 are NOT MET and 3, 5, 7 and 8 are PARTLY MET (section 3). The Board should record "REJECTED — FURTHER RESEARCH REQUIRED" for the baseline gate, or at most "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)" with the Critical objections as named conditions. Phases 8–10 were drafted on this baseline before Phases 1–7 existed (PRD and Development_Roadmap header "ran without Phases 5–7"); every Critical and High objection below changes their files, listed as proposed changes, not edits.

Objection count: **21** — Critical 3, High 10, Medium 5, Low 3. Evidenced missing features: **6** (`05_RED_TEAM/Red_Team_Missing_Features.csv`, RTF-0001…RTF-0006).

## 2. Method

| Angle | What was done | Scale |
|---|---|---|
| (a) Missing features | Listed power-user features of IDM, JDownloader 2, aria2, qBittorrent, yt-dlp, 1DM, Xunlei and needs of Arabic/Persian users on throttled networks from my own question list, then searched the baseline (feature_en, description_en, subcategory) by regular expression | ≈190 probes; 11 web searches, 13 fetches to confirm gaps and prior art |
| (b) False or overclaimed rows | Sample 1: 32 random APK-to-baseline merge matches (seed fixed) compared with the APK delta row. Sample 2: 22 random T0 rows compared with `adm_apk_delta.csv`. Sample 3: 30 market rows stratified by tier and status, checked against team reports. Plus ≈20 targeted rows | 84 sampled + targeted |
| (c) Wrong tiers | T0 rows without `adm_evidence`; rows with ADM evidence not in T0; `adm_tier_fixes.csv`; tier against found_in | All 479 T0 rows screened |
| (d) Duplicates, bundling | Exact-name duplicates; hand-checked semantic pairs inside T0; umbrella rows | Whole file |
| (e) Android limits | Feasibility of P0/R1 rows against `Background_Execution.md`, ADR-005, team7 §4 | R1 (498 rows) |
| (f) Legal | Research_Standards §8, §23; D-077; Release_Strategy; channel facts | Whole file |
| (g) Requirements, architecture, roadmap | Coverage of tests per priority (script over the test inventory); R1 composition; spikes; estimates | 2,847 + 1,099 rows |
| (h) Innovations | Prior-art search on the 52 "not found in any app" ideas | 7 confirmed prior art |

## 3. Directive Part 2 §21 completeness conditions, tested one by one

| # | Condition | Result | Evidence |
|---|---|---|---|
| 1 | Competitor discovery registry reviewed | **NOT MET** | `01_COMPETITOR_DISCOVERY/Android_Apps`, `Desktop_Apps`, `Browsers`, `Emerging_Technologies` are empty; `Wave1_Discovery_Records.csv` does not exist; `PROJECT_CONTROL/APPLICATION_REGISTRY.csv` holds the 26 seed rows only (27 lines). The pre-Phase-1 team reports list apps but are not a reviewed registry |
| 2 | All priority applications have completed individual audits | **NOT MET** | `02_INDIVIDUAL_AUDITS/1DM`, `FDM`, `IDM`, `JDownloader`, `Other_Applications` unchanged since 09:16; only `ADM/` changed (17:53, in progress by another team). No 24-section dossier is accepted |
| 3 | All feature categories examined | **PARTLY MET** | 22 categories plus 4 "NEW" categories exist; my probes found few gaps (section 6). But Part 1 checklist lines are not recorded as INSPECTED / PARTIAL / NOT INVESTIGATED per app (Research_Standards §5) |
| 4 | Every finding has an evidence classification | **NOT MET** | Baseline uses confirmed / likely / unverified, not classes A–F (§2). No per-row source URL, access date or version (§3); `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv` is a header line. 80 "confirmed" rows say in their own text that behaviour is unverified (RT-OBJ-006) |
| 5 | Unknown and unverified items explicitly documented | **PARTLY MET** | 38 unverified and 177 likely rows are flagged; no Unverified Findings register; status not recomputed after merges (27 rows with APK evidence still likely/unverified) |
| 6 | Duplicate features reconciled | **NOT MET** | 54 exact duplicate names over 191 rows; at least 9 semantic duplicate pairs inside T0 mapped to different FRs (RT-OBJ-004); HANDOFF §5 item 3 estimates 18% near-duplicates among 1DM+ new rows and says no de-duplication pass was run |
| 7 | Desktop-only and Android-only separated | **PARTLY MET** | Tier T2 marks desktop-only; some tiers wrong (RT-OBJ-008); Android-only is not marked as such |
| 8 | Technical and legal restrictions assessed | **PARTLY MET** | `android_feasibility` exists for all rows; no per-row legal classification; no `channel_restrictions` field (Research_Standards §12 requires it); access-control-evasion rows are in scope (RT-OBJ-010) |
| 9 | Independent Red Team gap analysis completed | **MET by this report** (draft; needs IR-01 review and written answers in `05_RED_TEAM/Objection_Responses.md`) | This file |
| 10 | Consolidated database passed quality control | **NOT MET** | The baseline lives outside the project tree (`/home/claude/out/`); `04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv` and `FEATURE_REGISTRY.csv` are header-only. The quality problems in RT-OBJ-002…008 would fail QC |

Coverage statement (Research_Standards §11): 2,727 discovered features, not 100% of features that exist. My probes covered nine named products and one user group; sections of the market I did not probe are listed in RT-OBJ-016 as NOT INVESTIGATED.

## 4. Objections

Severity: **Critical** = blocks the baseline gate or invalidates a downstream phase; **High** = must be fixed before the R1 scope freeze; **Medium** = fix before the Phase 11 package; **Low** = record and fix when convenient.

### RT-OBJ-001 — The baseline gate cannot pass: §21 conditions 1, 2, 4, 6 and 10 are not met — **Critical**

- **Evidence:** section 3 above. Research_Standards §27: Phase 4 exit needs conditions 1–8 and 10; Phase 5 exit needs condition 9 plus "baseline formally approved". Phase 8–10 files say they ran without Phases 5–7 (`13_ROADMAP/Development_Roadmap.md` header "Limits").
- **Affected:** `/home/claude/out/baseline_master.csv` (all rows); `08_PRODUCT_REQUIREMENTS/*`; `13_ROADMAP/Development_Roadmap.md` R1 scope; `14_FINAL_BOARD_APPROVAL/`.
- **Resolution:** Board records the baseline gate as not passed. Before re-submission: import the baseline into `04_MASTER_FEATURE_DATABASE` with A–F classes, source ID, version and access date per claim; run the de-duplication pass (RT-OBJ-003, -004); review the merge maps (RT-OBJ-005); finish the Tier 1 dossiers. Phases 8–10 carry a named condition "re-derive after baseline approval".

### RT-OBJ-002 — 775 rows (28%) rest only on a third-party repackaged 1DM+ APK, and some are probably the repackager's additions — **Critical**

- **Evidence:** 775 rows have `found_in` = "1DM+ 20.0" alone (script count); the brief and HANDOFF describe the APK as "a third-party repackaged copy". Rows entered as features include permissions and components: ODM-1312 CAMERA, ODM-1313 RECORD_AUDIO, ODM-1314 ACCESS_FINE_LOCATION, ODM-1309 QUERY_ALL_PACKAGES, ODM-1310 PACKAGE_USAGE_STATS, ODM-1338 IDMVpnService, ODM-1339 LogcatCaptureService, ODM-1287 "Remote banner system (banner_details; sponsored; install_shoppers_search)". All are status "confirmed"; ODM-1309…1314 and ODM-1338 are priority P1, release R2 (Feature_Prioritization.csv). A repackaged copy can contain injected ad, tracking or VPN code; nothing distinguishes original 1DM code from additions. Team7 §4 (line 349) says sideloaded apps must not request sensitive permissions because Play Protect blocks them; §24 "minimum permissions" is an essential safety consideration.
- **Affected:** all ODM-* rows; FR rows that cite them; R2a (691 rows) and R2b (708 rows) in `Development_Roadmap.md` §3 (only R2b carries the re-verification entry condition); NFR basic data protection.
- **Resolution:** (1) Downgrade every ODM-only row to "likely — repackaged source" until read in the genuine 1DM/1DM+ (Play) build or its official documentation. (2) Remove permission, receiver and service names as feature rows; keep them in an APK-evidence annex that explains which feature each permission serves. (3) Strike ODM-1287, ODM-1338, ODM-1339 from scope unless the genuine app shows them. (4) Apply the R2b re-verification entry condition to R2a as well. (5) Add an NFR: no permission outside an approved list, each justified by a feature.

### RT-OBJ-003 — About 245 rows are UI strings, status messages or permission names, not features — **High**

- **Evidence:** script screen (status/error message rows, one-word labels, permission constants, sentences ending in "?" or "."): 245 rows — ODM 191, ADM 29, others 25; 34 of them are P0 in R1, 195 are P1. In R1, 30 rows are status, error or browser message strings (e.g. ADM-0448 "Status and error messages: unknown error :: Unknown", ADM-0451, ADM-0399). 54 names repeat across 191 rows ("Search" 18 times, "Delete" 14, "Text size" 4: ODM-0238, ODM-0705, ODM-0773). Examples of messages as T1 features: ODM-1240 "I2P is not running.", ODM-1243 "Failed to add IP Filter…", ODM-1284 "Are you tired of waiting for ads…".
- **Affected:** baseline counts per tier; FR-246, FR-294 and other "other P0 features" FRs; test inventory rows citing them.
- **Resolution:** move strings into a "UI copy and messages" inventory attached to the parent feature (they remain useful for parity checks and translation); recount tiers after the move. Expect the T0 count to fall by roughly 30 and T1 by roughly 200 (estimate from the screen, to be confirmed by hand).

### RT-OBJ-004 — Duplicate features inside the T0 minimum are mapped to different requirements — **High**

- **Evidence:** hand-checked pairs (Feature_Prioritization.csv `fr_id` in brackets): C-0281 [FR-246] / B-0541 [FR-167] "Beautiful" file name; B-0001 [FR-082] / C-0445 [FR-294] share target; A-0091 [FR-006] / C-0279 [FR-246] FAT32 4 GB error; B-0083 [FR-083] / A-0246 [FR-032] per-download proxy; B-0194 [FR-106] / A-0142 [FR-006] refresh link through the browser; B-0501 [FR-166] / A-0095 [FR-004] expected-hash check; A-0512 [FR-073] / C-0144 [FR-218] / C-0459 [FR-293] start-all / pause-all; B-0089 [FR-083] / A-0511 [FR-073] download later vs add to queue; C-0231 / C-0232 language. Rule 8 forbids merging different features, but these are the same feature described twice.
- **Affected:** the listed rows and FRs; duplicated test cases; R1 count.
- **Resolution:** merge each pair into one row (keep both IDs as aliases), re-point FRs and tests; run the full de-duplication pass that HANDOFF §5 item 3 left undone.

### RT-OBJ-005 — Merge matches from the FDM, Turbo DM and torrent APKs were never reviewed; my sample finds the same error rate as 1DM+ — **High**

- **Evidence:** merge maps hold 253 (FDM), 190 (Turbo DM), 260 (Flud/tTorrent) and 578 (1DM+) MATCH decisions. Only the 1DM+ map had a full review (165 of 691 wrong or partial, 24%, HANDOFF §5 item 1). The FDM, Turbo DM and torrent review files contain 17, 12 and 6 rows and every one is WRONG, PARTIAL or DUPLICATE, so they record defects, not a sample; the true error rate of the remaining ≈700 matches is UNKNOWN. My random sample of 32 matches across all maps: 25 correct, 6 partial, 1 wrong (22% imperfect). Examples: ODM-1206 "Connect error" merged into ADM-0475 "connecting to Wi-Fi is not available" (wrong); ODM-1359 merged into C-0440 "Extra scheme handlers: magnet, ftp, sftp" although the 1DM+ row says "no sftp … strings" (adds an app to a row whose claim it contradicts); ODM-0964 grabber time filter merged into B-0452 size filter (time filter lost); TDM-0204 batch selection merged into B-0048 "download all links with filter dialog" (overclaim); ODM-1076 password-manager PIN merged into C-0377 "PIN / biometric unlock" (biometric not shown).
- **Affected:** `found_in` of ≈700 market rows; the "confirmed" status they gained; tier T1 for rows whose only Android evidence is a merge.
- **Resolution:** row-by-row review of the three unreviewed maps, as was done for 1DM+; publish OK / PARTIAL / WRONG counts for the reviewed population; re-run the merge.

### RT-OBJ-006 — Evidence status does not match the evidence — **High**

- **Evidence:** 80 rows are "confirmed" while their own description or notes say the behaviour is unverified (e.g. A-0016 "inner logic undocumented", A-0018 "Marketing-level claim; behaviour unverified", A-0028 "Exact field list unverified", A-0093 "Algorithms unverified", A-0076, A-0080). B-0490 FanFicFare is "confirmed" while its source, team6 line 238, says "UNVERIFIED, not researched". X-0002 "Info Bar extension" is "confirmed" although the row says the report "confirms the name only and does not describe what it shows" (team3 line 398). B-0426 "Panel for protected content with fallback attempt" (IDM): I could not locate the fallback claim in team2 or team6; team6 line 22 says IDM refuses protected streams. The reverse also happens: 27 rows carry APK evidence but stay likely/unverified, e.g. A-0123 "Snail mode" remains "unverified" although FDM-0174 reads the Snail mode switch from the FDM 6.36.0 APK.
- **Affected:** status column; 25 P0 rows with likely/unverified evidence; the "re-check before build" notes in the test inventory.
- **Resolution:** derive status from A–F classes per claim (per app, not per row); a row is "confirmed" for an app only when that app's claim has class A–D.

### RT-OBJ-007 — The T0 minimum (479 rows) contains rows ADM does not have, non-features and unbuildable claims, and "T0 → P0 by rule" carries them into R1 — **High**

- **Evidence:** 40 T0 rows have no `adm_evidence` ID. Of these: C-0407 "Statistics on past downloads" (T0, P0, R1) whose own note says "No separate statistics screen appears in the 14.0.38 strings"; C-0510 "Sibling build outside the store" (unverified, P0, R1); A-0018 "Mobile-network accelerator" and A-0019 "Social-network / file-host accelerator claim" (marketing claims with no ADM APK evidence and no defined behaviour; P0, R1; TC-00001 lists them as covered by a byte-identity test); C-0368 "No account required" (not a feature); C-0515 "Rate-this-app link" opening `market://details?id=com.dv.adm` (P0, R1) although D-077 means no Play listing; monetisation rows C-0477, C-0478, C-0481, C-0485, C-0495 (correctly out of scope, but counted in T0). My random T0 sample of 22: 15 correct, 2 partial (A-0272 ADM part is intent-only; ADM-0226), 3 not a T0 feature (C-0407, C-0510, C-0368), 2 message strings (ADM-0448, ADM-0451).
- **Affected:** T0 count; P0 rule in `Feature_Prioritization.md`; R1 scope (498 rows); FR-001, FR-302, FR-294.
- **Resolution:** re-tier T0 strictly from `adm_apk_delta.csv` or an ADM device inventory (R0 exit 2 already plans one); give "P0 by rule" an exception list for non-features, claims without behaviour and channel-specific rows; replace A-0018/A-0019 by the measurable behaviour the team decides to build (or by innovation N-006).

### RT-OBJ-008 — Tier errors in the other direction — **Medium**

- **Evidence:** R-0078 "OPDS 1.2 catalogue client" is T4 (specification only), but KOReader, an Android reader, browses and downloads from OPDS catalogues ("KOReader covers OPDS, RSS and sync"; path "open the file browser, tap the magnifying-glass icon, choose OPDS", https://ocdevel.com/blog/20261013-ereader-opds-rss-calibre-koreader, 2026-10-13) → T1. A-0152 HTTP/2 is T2 "desktop only" while its own `found_in` lists OkHttp and Cronet, Android libraries → T4 at least. A-0017 "Turbo mode" kept ADM evidence IDs (ADM-0196, ADM-0197) after the ADM claim was removed. `adm_tier_fixes.csv` holds 90 upgrades and 5 removals; I found no record that the reverse screen (T0 rows lacking ADM evidence) was run.
- **Affected:** R-0078, A-0152, A-0017 and the T0 screen of RT-OBJ-007.
- **Resolution:** tier rule applied by script from `found_in` app platform, then checked by hand; clear stale `adm_evidence` IDs.

### RT-OBJ-009 — Sponsor decision D-077 (no Google developer registration) is not carried into release, roadmap or architecture — **Critical**

- **Evidence:** D-077 (Decision_Log, 17:46) changes D-076 (a). Still assuming registration: `Release_Strategy.md` RS-D3 "Register for Google developer verification" and §4.2 steps V1–V5; `Development_Roadmap.md` Arabic summary ("التسجيل لدى Google") and R0 exit 4 "registration attempted"; `Dependency_Map.md` FR-302…FR-304 "Sponsor actions: … developer verification (D-076; S13)"; ADR-015 self-updater. Consequences from the primary source: Google says apps from developers who have not completed verification "will be unavailable for new installation" on certified devices in applicable countries, with verification "expected to expand globally in 2027", and an "advanced flow" for advanced users "after acknowledging the potential risks and completing a one-time setup" (https://support.google.com/android-developer-console/answer/16561738, fetched 2026-11-18). Team7 §4 (line 311) adds that with the flow off, updates to unregistered apps fail. Limited distribution is capped at 20 devices (same Google page), but R1 exit 6 requires a beta with ≥ 200 testers. With D-077 and the closed core (RS-D2), Google Play (needs a developer account) and the F-Droid main repository (FLOSS only, Release_Strategy §2.1) are both closed; Samsung, Xiaomi, OPPO, vivo, HONOR and Transsion stores are "participating stores" under verification. What remains is direct APK, a self-hosted F-Droid-format repository and Huawei AppGallery (policy UNKNOWN). The build-plan schedule (R0 6–8 + R1 18–22 weeks solo [estimate]) puts R1 after the start of 2027, inside the global rollout window.
- **Source conflict:** the Google page lists Indonesia, Singapore and Thailand for 30 Sep 2026; team7 §4 and Release_Strategy §4.1 list Brazil as well. Not resolved; see RT-OBJ-019.
- **Affected:** Release_Strategy.md §2, §4; Development_Roadmap.md R0 exit 4, R1 exit 6; ADR-015; FR-302, FR-303, C-0515; Testing_QA_Plan.md test-build distribution (line 200).
- **Resolution:** (1) Rewrite RS-D3 as "not registering (D-077)" with the consequences above as accepted risks. (2) Design the first-run and update path for the advanced flow (instructions, ADB route for technical users), and test it on a certified device once the global flow exists (device-test request). (3) Make the self-updater degrade to "notify and open download page" when the platform refuses the update. (4) Replace R1 exit 6 with a criterion reachable without registration, or bring the public beta forward to before the global rollout. (5) Put a dated revisit point on D-077 before the first public release (the decision log says it can be revisited).

### RT-OBJ-010 — Capabilities that evade access controls are scheduled as product features, against Research_Standards §8 and §23 — **High**

- **Evidence:** §23: "any capability that depends on defeating DRM or access controls is classified 'restricted or infeasible' and never enters the baseline"; §8: "Unauthorized access and DRM circumvention are never researched as product functionality." In scope today (Feature_Prioritization.csv): A-0252 "Fake X-Forwarded-For header" (P2, R3, notes "Legal/ToS sensitivity"); B-0285 geo-verification workaround (P4); A-0266 "Browser TLS-fingerprint imitation" (P1, R2) — imitation of browser fingerprints exists to pass bot checks; B-0279 "PO token provisioning" (P2, R4, "legal and stability review needed"); A-0342 "Peer ID / client spoofing" (P1, R2) — misrepresents the client to trackers; B-0287 "TikTok without watermark" (P2, R4); A-0428, A-0431, A-0439 debrid "unrestrict hoster links" and "link container decryption via provider" (P2, R4; A-0428 notes "API restricted Nov 2024"); A-0458 paid captcha-solver services (P2, R3). B-0357 "HLS AES-128 clear-key decryption" is P1 while B-0427 says "never decrypt"; the two rows give opposite instructions. DRM rows B-0428 and B-0429 are correctly blocked.
- **Affected:** the rows above; FRs that group them; ADR-010 (extractor pack); Legal Restrictions Report (Phase 7, planned).
- **Resolution:** add a per-row legal class (permitted / terms-sensitive / access-control evasion / DRM). Move access-control-evasion rows to "Restricted or infeasible" pending the lawyer's opinion already required by R0 exit 3; settle B-0357 vs B-0427 in writing (clear-key HLS is encryption, not necessarily DRM; the lawyer decides).

### RT-OBJ-011 — Requirements and tests cover bundles, not features; P2–P3 are practically untested — **High**

- **Evidence:** Research_Standards §18: "Every feature must have explicit acceptance criteria and test cases before the Phase 8 gate." FRs group rows (FR-128 holds 68 rows; Functional_Requirements.md line 864: "Grouped P2 requirement … the 23 P2 capabilities … each as described in its baseline row"). Script over `Test_Case_Inventory_staging.csv` (805 active, 294 retired; status PLANNED, none run): rows referenced by at least one active test — P0 491 of 492, P1 1,327 of 1,525, **P2 6 of 543, P3 9 of 106, P4 0 of 90**. 118 active tests each cover 8 or more rows with one expected result (e.g. TC-00001 covers A-0016, A-0018, A-0019 by a byte-identity check that cannot test an "accelerator").
- **Affected:** Functional_Requirements.md grouped FRs; Test_Case_Inventory_staging.csv; Quality_Acceptance_Standards.md.
- **Resolution:** per-feature acceptance criteria for every P0 and P1 row before R1 freeze; a minimal acceptance line and one test per P2/P3 row before their release; tests that cite a row must exercise that row's behaviour.

### RT-OBJ-012 — R1 (498 rows) is not a minimum viable product, and the estimates have no measured basis — **High**

- **Evidence:** R1 = 491 P0 + 7 innovations; it contains 48 torrent rows, 47 built-in browser rows, 30 message-string rows, 6 overlay rows, 25 P0 rows with likely/unverified evidence (script over Feature_Prioritization.csv). The estimate (solo + AI agents 18–22 weeks, team of four 10–12) is the build plan's own, "No productivity measurement exists", sized on the build plan's scope, not on 498 rows (Development_Roadmap §5.3 E1, RR-6). R1 exit criteria need a device lab the project does not have: 72-hour soak on Pixel, Samsung and Xiaomi; 200 power cuts on 3 devices; ≥ 200 beta testers (R1 exits 3, 4, 6). Single points of failure: one developer, one sponsor holding the signing key and the only test phone(s).
- **Affected:** Development_Roadmap.md §4.2, §5; Feature_Prioritization.csv release_phase; Testing_QA_Plan.md §5 device matrix.
- **Resolution:** split R1 into R1a (engine, journal, capture by share/clipboard/intent, queue, notifications, storage — the parts that make ADM useful) and R1b (torrent, browser); remove string rows (RT-OBJ-003); measure velocity in R0 and re-estimate before the R1 freeze (method already in §5.3); state which device tests the sponsor can actually run.

### RT-OBJ-013 — Key Android limits are known but their effect on core user scenarios is untested — **High**

- **Evidence (mechanism of failure):** (1) Night-bundle downloads, the core need of Yemeni users (innovations N-013…N-021; team8), start from an exact alarm, which needs `SCHEDULE_EXACT_ALARM` granted by the user on fresh installs at target 33+ (Background_Execution BE-33), and run as a `dataSync` foreground service limited to 6 h per 24 h on target 35+ (BE-1, BE-34). A night window longer than 6 h, or a slow link, ends with `onTimeout`; whether the window slides or resets is UNKNOWN (BE-4); spike S7 "Requested, not run". (2) B-0029 "Background clipboard monitoring" is P0 in R1 with feasibility "low" because Android 10+ allows clipboard reads only to the focused app or default keyboard (row notes); P0 is kept by re-interpreting it as a check on focus. (3) Six R1 P0 rows need the overlay permission (C-0071, C-0175, C-0201…C-0204); team7 §4 line 350 says overlay is on the restricted-settings list for sideloaded apps (from an Android Authority article, not the platform text — UNVERIFIED by me). (4) Android 15 force-stop cancels pending intents and delays `BOOT_COMPLETED` until the next launch (BE-13); OEM skins may treat swipe-away as force-stop.
- **Affected:** ADR-005; FR for scheduler (B-0075 per-download scheduler, P0); B-0029; overlay FRs FR-221 (P0, R1); NFR background behaviour; DT requests.
- **Resolution:** make S6/S7 device results an entry condition of the R1 freeze (not only of acceptance); write the user-visible fallback for each failure (e.g. "6-hour limit reached — tap to continue"); re-word B-0029 as "offer copied link when the app opens" and stop counting it as ADM parity; verify the overlay restriction against platform documentation.

### RT-OBJ-014 — Architecture choices rest on libraries that were not exercised — **Medium**

- **Evidence:** ADR-002 chooses OkHttp 5, but the spikes could not fetch OkHttp ("Maven Central refused by the proxy") and used the JDK clients; the JDK client "silently ignored the SOCKS proxy (IP leak)" (SPIKES/SUMMARY.md). The OkHttp proxy path is a device-test condition (R1 entry). ADR-007: jlibtorrent's "exact libtorrent line in current release UNKNOWN"; libtorrent4j "16 KB status UNKNOWN". ADR-010: Chaquopy with yt-dlp "UNVERIFIED"; EJS solve time with QuickJS-NG "not measured"; target 37 may reject runtime-updated Python files. ADR-011: ffmpeg-kit retired (binaries pulled April 2025, repository archived July 2026) so an own LGPL FFmpeg build is a standing maintenance load. Each is recorded honestly in its ADR, but none has a fallback test before R1.
- **Affected:** ADR-002, ADR-007, ADR-010, ADR-011, ADR-019.
- **Resolution:** run the OkHttp proxy-leak and segmentation spikes on the JVM as soon as the dependency can be fetched (no device needed); add a "library unavailable" fallback row to each ADR; keep the extractor pack out of R1 (it already is) and do not promise media features in R1 marketing.

### RT-OBJ-015 — Seven "not found in any app" innovations already exist; two are already rows of our own baseline — **High**

- **Evidence:**

| Innovation (innovations.csv) | Claimed novelty | Prior art found | Source |
|---|---|---|---|
| N-048 Open-access paper fetch by DOI | not found in any app | Unpaywall browser add-on "aims to provide access to every paper that's freely available to read in an authorized version"; open source. Our baseline already has R-0070 "Legal open-access copy lookup by DOI (Unpaywall API)" | https://archive.techdirt.com/articles/20170319/02251236949/unpaywall-browser-add-on-that-finds-legal-free-copies-academic-papers-you-see-as-you-browse-web.shtml; baseline R-0070 |
| N-050 Open e-book catalogue browser (OPDS) | not found in any app | KOReader browses OPDS catalogues and downloads books; baseline R-0078 is an OPDS client row | ocdevel.com article 2026-10-13 (RT-OBJ-008); baseline R-0078 |
| N-111 Genuine-copy verifier | not found in any app | AppVerifier BG "verifies that installed Android apps match their expected signing certificate fingerprints", with a built-in database; ISC licence; 0.7.2, 2026-09-07 | https://f-droid.org/en/packages/com.roundsalmon4.appverifier/ |
| N-113 'What works here' reachability packs | not found in any app | OONI Probe tests "Blocking of websites" and "Blocking of instant messaging apps" and "openly publishes OONI Probe test results gathered from around the world" | https://ooni.org/support/ooni-probe-mobile |
| N-106 Offline app and engine updates phone to phone | not found in any app | F-Droid: "No internet? No problem. Download apps from people near you." Baseline already has X-0024 "Share installed apps offline" (Xender, SHAREit) | https://f-droid.org/en/tutorials/swap/; baseline X-0024 |
| N-107 Delta updates for the app itself | not found in any app | Google Play: "App Updates using File-by-File patching are, on average, 65% smaller than the full app" | https://android-developers.googleblog.com/2016/12/saving-data-reducing-the-size-of-app-updates-by-65-percent.html |
| N-046 Universal identifier box | not found in any app | Zotero adds items "if you already know their ISBN, DOI, PubMed ID, arXiv ID, or ADS Bibcode" (metadata only, not files) | https://www.zotero.org/support/adding_items_to_zotero |

  Partial prior art (not counted above): N-023 archive-aware delta overlaps baseline B-0109 "Partial ZIP download" (FDM) and B-0520 ZIP preview (DAP); the innovation's own `closest_existing` says so, so its "not found" label is too strong.
- **Affected:** `/home/claude/research/innovations.csv`, `innovations_summary.md`; signature-feature list; any marketing copy; FR rows for N-ideas.
- **Resolution:** relabel the seven as "improvement over …" with the prior art named; run the prior-art step that Research_Standards §27 (Phase 6 exit) requires for every idea before Phase 6; check every "not found" idea against our own baseline first.

### RT-OBJ-016 — Missing features: few, but real; several areas were never probed — **Medium**

- **Evidence:** ≈190 probes found almost everything (examples present: ed2k, NZB/yEnc/PAR2, Click'n'Load, DLC containers, router reconnect, Packagizer, Event Scripter, Metalink, SponsorBlock, PO tokens, download sections, I2P, BEP 52, web seeds, DoH/DoT, SOCKS chains, Telegram, MEGA, debrid, OTG, Android TV, QR intake, LocalSend). Six evidenced gaps are in `Red_Team_Missing_Features.csv`: qBittorrent skip hash check, content layout and stop condition on add (qBittorrent Web API documentation); captive-portal network state from the Android platform (`NET_CAPABILITY_CAPTIVE_PORTAL`, API 23; spike X5 tests captive-portal HTML but no baseline row exists); DPI-circumvention transport (ByeDPI for Android, GPL-3.0, local VPN plus SOCKS5) — relevant to throttled networks, legally sensitive; APK signing-certificate check before install (AppVerifier).
- **NOT INVESTIGATED (no evidence collected, not added):** Jalali (Solar Hijri) and Hijri calendars in the scheduler; Encrypted Client Hello against SNI blocking; Syncthing / Resilio-style sync sources; Hypercore, Freenet/Hyphanet, Tribler; Termux and Shizuku integration; per-SIM data accounting on dual-SIM phones; Xunlei "thunder://" decoding beyond the existing row A-0188. Each needs a sourced search before it may enter the baseline.
- **Affected:** baseline categories A4, A3, C6, C8; `Red_Team_Missing_Features.csv`.
- **Resolution:** RT-2 rows go to the Phase 3 registry as candidates (staging), each verified by a fresh reviewer; the NOT INVESTIGATED list becomes search tasks for the Wave 1 re-run.

### RT-OBJ-017 — Over-bundled rows hide separate features — **Medium**

- **Evidence:** Research_Standards §1 rule 8 forbids merging technically different features. Rows that bundle several: A-0174 "Long-tail libcurl protocols" and R-0021 "Long-tail protocol set of a general transfer library" (dozens of protocols in one row); A-0405 "Media conversion and device casting"; A-0184 "Metalink signatures and P2P links"; B-0675 "Addon / plugin frameworks in server-type managers"; A-0001 description mixes part counts of 12 apps (a parity target, not one feature); C-0090 "Properties window" was split only partly (ADM-01xx rows).
- **Affected:** rows listed; FR grouping.
- **Resolution:** split where the parts have different implementation or test; keep umbrella rows only as category headers with no tier.

### RT-OBJ-018 — The phase order inverted, and independence is thin — **Medium**

- **Evidence:** Phases 8–10 (requirements, architecture, roadmap, tests) were written and "approved with conditions" before Phases 1–7 deliverables existed (MASTER_PROJECT_STATUS 12:10; Board Phase 11 draft rejected for that reason). All reviews, including this one, are by the same underlying model, and the project controller writes the briefs (Research_Standards §15 standing disclosure). Several reviewed drafts still had the errors above.
- **Affected:** gate records in `14_FINAL_BOARD_APPROVAL/`, `PROJECT_CONTROL/BATCH_REPORTS/`.
- **Resolution:** treat every "approved with conditions" from tonight as provisional until the baseline gate passes; ask the sponsor whether a human or differently built reviewer can check the Critical objections.

### RT-OBJ-019 — Developer-verification facts conflict between our files and Google's page — **Low**

- **Evidence:** Google's page names Indonesia, Singapore and Thailand from 30 Sep 2026 (fetched 2026-11-18); team7 §4 and Release_Strategy §4.1 name Brazil, Indonesia, Singapore and Thailand. The fetch tool returns a summary, so the omission may be the tool's.
- **Affected:** Release_Strategy.md §4.1; team7 §4.
- **Resolution:** open a conflict note (Research_Standards §1 rule 7); re-read both Google pages in full.

### RT-OBJ-020 — Monetisation rows are counted in the T0 minimum — **Low**

- **Evidence:** C9 has 46 rows; T0 includes C-0477 banner ad, C-0478 interstitials, C-0481 store flags, C-0484 remove-ads purchase, C-0485 "What ADM Pro gates", C-0495 purchase restore, C-0512 subscription options. They are correctly OUT OF CURRENT SCOPE in Feature_Prioritization.csv, but they inflate "479 T0 features".
- **Resolution:** report T0 as "in-scope T0" and "recorded only" separately.

### RT-OBJ-021 — Several copies of the same deliverables exist outside the project tree — **Low**

- **Evidence:** `Test_Case_Inventory_staging.csv` exists in the project, in `/home/claude/pkg2/…`, `/home/claude/work/` and `/home/claude/work/backup/`; the baseline lives in `/home/claude/out/` and an xlsx copy. A later edit to the wrong copy would split the record.
- **Resolution:** one canonical path per deliverable in `Deliverables_Map.md`; other copies marked as snapshots.

## 5. Row-check sample (angle b)

| Sample | Rows | Correct | Partial | Wrong / not a feature / overclaimed status | Notes |
|---|---|---|---|---|---|
| APK → baseline merge matches (random, all maps) | 32 | 25 | 6 | 1 | ODM-1206 wrong; partials ODM-1076, ODM-0964, FDM-0056, ODM-1359, TDM-0204, TTL-0059 |
| T0 rows vs `adm_apk_delta.csv` (random) | 22 | 15 | 2 | 5 | C-0407, C-0510, C-0368 not ADM features; ADM-0448, ADM-0451 message strings |
| Market rows vs team reports (stratified by tier and status) | 30 | 24 | 2 | 4 | Overclaimed: X-0002, B-0490; not located: B-0426; status too low: A-0123; partial: A-0169, B-0556. R-0043 and R-0046 (Windows BITS) were traced to `requirements_additions.csv` only, source page not re-fetched |
| Targeted rows (found while screening) | ≈20 | — | — | — | A-0018, A-0019, C-0515, ODM-1287, ODM-1309…1314, ODM-1338, B-0029, B-0357/B-0427, R-0078, A-0152, A-0017 |
| **Total sampled** | **84** | **64 (76%)** | **10 (12%)** | **10 (12%)** | Imperfect share 24%; a census is needed before the baseline is called "confirmed" |

## 6. Proposed changes to Phases 8–10 (not edited here)

| File | Change | Objection |
|---|---|---|
| Feature_Prioritization.csv | Remove string/permission rows from P0/P1; merge duplicate pairs; move access-control-evasion rows to Restricted; drop C-0515 from P0; re-check T0 rows without ADM evidence | 003, 004, 007, 010 |
| Development_Roadmap.md | Split R1; apply 1DM+ re-verification to R2a; replace R1 exit 6; S6/S7 before R1 freeze | 002, 009, 012, 013 |
| Release_Strategy.md | RS-D3 rewritten for D-077; channel table updated for Play/F-Droid closure | 009 |
| ADR-015 | Updater fallback when the platform refuses an unregistered update | 009 |
| Test_Case_Inventory_staging.csv | Tests that cite rows must exercise them; P2/P3 minimum tests | 011 |
| innovations.csv | Relabel seven ideas | 015 |

## 7. Answers required

Every Critical and High objection needs a written answer from its owning team in `05_RED_TEAM/Objection_Responses.md` (Deliverables_Map) before the baseline gate. Risks opened from these objections: `07_FEASIBILITY/Risk_Register.md` (RR-RT-01…).

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Response to RT-OBJ-010 (recorded here by Team P with the Chief Architect; the objection text is unchanged): every listed row was classed. EXCLUDED as restricted or infeasible: A-0252, B-0285, A-0266, B-0279, B-0278, A-0342, B-0287, A-0428, A-0431, A-0439, B-0709, A-0458, A-0455, B-0700, B-0428, B-0429. B-0357 kept (clear-key, no DRM signal, referred to counsel with FR-149); B-0427 "never decrypt" applies to DRM, so the two rows no longer conflict. 21 rows held "legal review required before scheduling" (debrid API use, IP reconnect, YouTube downloading, B-0358, ODM-0974, A-0034, A-0449, B-0386).
- `Red_Team_Missing_Features.csv` RTF-0005 (DPI-circumvention transport, RT-OBJ-016) marked EXCLUDED pending a sponsor decision in its notes (the CSV has no scope column; header kept). Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
