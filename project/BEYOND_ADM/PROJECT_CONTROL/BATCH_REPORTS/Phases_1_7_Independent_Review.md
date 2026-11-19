# Phases 1–7 Independent Review (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | Review of Phases 1–7 deliverables written after the 17:50 update (fast track D-075) |
| Reviewer | IR-02 (freshly started agent; author of none of the reviewed files) |
| Date | 2026-11-18 (review started 18:09 +03) |
| Status | REVIEW RECORD — recommendations only; no reviewed file was edited |
| Inputs | `FAST_TRACK_BRIEF.md` (incl. 17:50 update); `Research_Standards.md` §1–7, §11, §15, §22–27; `Decision_Log.md` D-073, D-076, D-077, D-078; files listed in §1; `/home/claude/research/`; `/home/claude/out/baseline_master.csv` |
| Limits | Static reading only; WebFetch limited to 10 primary-source fetches; no device; sampling, not a census. Standing disclosure (§15): all agents run on the same underlying model and the project controller writes their briefs |

## ملخص بالعربية

راجعتُ مخرجات المراحل 1–7 التي كُتبت بعد تحديث 17:50 مراجعةً مستقلة صارمة. مرحلة الاكتشاف (المرحلة 1) كانت جارية أثناء المراجعة: ظهر ملف سجلات الاكتشاف (515 سجلاً) وتسعة تقارير تغطية بين 18:10 و18:13، لكن البحث المستقل (1X) لم يُجرَ، ولم تُعرض قائمة المستوى الأول على الراعي، لذلك لم تتحقق شروط الخروج. في نزاع مراجعة الدمج: المراجعة التي أُجريت الساعة 09:25 حدثت فعلاً وطُبِّقت (35 تغييراً، منها 30 مطابقة خاطئة أو جزئية من 719 = 4.2%)، لكن رقم «4% خطأ» هو نسبة التغييرات وليس نسبة الخطأ المتبقية؛ وعيّنتي العشوائية من 42 مطابقة حالية وجدت 36 صحيحة و6 جزئية و0 خاطئة (14% غير كاملة). أما رقم الفريق الأحمر (22%) فمأخوذ من عيّنة مختلطة معظم أمثلتها من خريطة 1DM+ التي رُوجعت سابقاً، وقوله إن المطابقات «لم تُراجَع أبداً» غير صحيح. التفاصيل والنتائج المرقّمة والتوصيات لكل مرحلة أدناه.

## 1. Method

| Step | What was done | Scale |
|---|---|---|
| Scope | Every file under `BEYOND_ADM/` modified after 17:50 (51 files, listed by `find -newermt`), plus `01_COMPETITOR_DISCOVERY/` files that appeared during the review (18:10–18:13) | Phases 1, 2, 5, 6, 7 and the import package |
| Claim tracing | Numeric and factual claims picked across all phases and traced to `/home/claude/research/`, the APK readings and deltas, `baseline_master.csv`, `SPIKES/`, the import package, or a primary web page | 80 claims (§2) |
| Web checks | WebFetch on primary pages only: IDM news.html; 1DM changelog (apps2sd.info); JDownloader `GeneralSettings.java` and `LinkgrabberSettings.java` (GitHub mirror); freedownloadmanager.org/features.htm; advancedapp.kz; Google developer-verification help page 16561738; Android FGS timeout page; Firebase Test Lab docs | 9 of the 10 allowed fetches |
| Tier 1 re-grade | 23 CONFIRMED records drawn at random (seed 1118, stratified by product and class) and 7 targeted records whose APK evidence comes through merge matches | 30 records (§3) |
| Merge conflict | Script recount of the three maps and their `_before_review` copies; 42 current MATCH decisions drawn at random (seed 20261118) and graded by hand | §4 |
| Exit and scope checks | §27 exit conditions per phase; §8, §23, §24, §25 scope; sponsor-approval wording against D-073, D-076, D-077, D-078 | §5, §6 |
| Consistency | Every "proposed changes to Phases 8–10" section in the reviewed files read; conflicts verified in the Phase 8–10 files (unchanged since 11:06–12:00) | §7 |

Grades: CONFIRMED (source says it) · PARTIAL (source supports part, or a number is off) · FAILED (source does not support it, contradicts it, or the claim is out of date) · NOT TRACED (source not reachable). "Confirmed" means read, never tested. Scripts and samples are kept in `/home/claude/ir02/` (reviewer's scratch, not a deliverable).

## 2. Claims traced (80 checked: 62 CONFIRMED, 6 PARTIAL, 12 FAILED)

| # | File (claim) | Source checked | Result |
|---|---|---|---|
| 1 | Red_Team RT-OBJ-005: MATCH counts 253 / 190 / 260 / 578 | merge maps (script) | CONFIRMED |
| 2 | RT-OBJ-005: FDM/Turbo/torrent matches "were never reviewed" | `*_merge_review.csv`, `_before_review` diff (35 applied changes) | **FAILED** |
| 3 | RT-OBJ-005: review files hold 17/12/6 rows, all WRONG/PARTIAL/DUPLICATE | review CSVs | CONFIRMED |
| 4 | RT-OBJ-005: 1DM+ 165 of 691 wrong or partial (24%) | `out/HANDOFF.md` line 75 | CONFIRMED |
| 5 | RT-OBJ-005: 22% imperfect in a 32-match sample, used as the rate for the three maps | RT §5 table (4 of 7 defects are 1DM+ rows) | **FAILED** (sample is mixed; not a rate for these maps) |
| 6 | RT-OBJ-002: 775 rows have `found_in` = "1DM+ 20.0" alone | baseline (script) | CONFIRMED |
| 7 | RT-OBJ-002: ODM-1309…1314, ODM-1338 are P1, R2 | Feature_Prioritization.csv | CONFIRMED (ODM-1311 is P2 R3, not cited by RT) |
| 8 | RT-OBJ-002: ODM-1287 among rows that "are all status confirmed" | baseline: ODM-1287 status `likely` | **FAILED** (minor) |
| 9 | RT-OBJ-007: 40 T0 rows have no `adm_evidence` | baseline (script) | CONFIRMED |
| 10 | RT-OBJ-007: C-0407, C-0510, A-0018, A-0019, C-0515 are T0 / P0 / R1 | baseline; Feature_Prioritization.csv | CONFIRMED |
| 11 | RT-OBJ-002: R2a 691 rows, R2b 708 rows | Development_Roadmap.md lines 37–38 | CONFIRMED |
| 12 | RT-OBJ-010: A-0266 P1 R2; A-0342 P1 R2; A-0252 P2 R3; B-0279 P2 R4; B-0287 P2 R4 | Feature_Prioritization.csv | CONFIRMED |
| 13 | RT-OBJ-009: Google verification starts in Indonesia, Singapore, Thailand on 30 Sep 2026; global 2027; limited distribution 20 devices; "advanced flow" | support.google.com 16561738 (fetched) | CONFIRMED |
| 14 | RT-OBJ-019: Google page omits Brazil, so our files conflict | same page: it says "these four countries" but the summary names three | PARTIAL (likely a fetch-summary artefact, as RT itself warns) |
| 15 | RT §3 cond. 2: `1DM`, `FDM`, `IDM`, `JDownloader`, `Other_Applications` "unchanged since 09:16" | file times 17:55–18:02 | **FAILED** (stale at time of filing) |
| 16 | RT §3 cond. 4: `Feature_Traceability.csv` is a header line | file: 1 line | CONFIRMED |
| 17 | RT §3 cond. 1: APPLICATION_REGISTRY holds 26 seed rows (27 lines) | file | CONFIRMED |
| 18 | RT-OBJ-006: A-0123 "unverified" though FDM-0174 reads Snail mode | baseline; fdm_apk_delta FDM-0174 | CONFIRMED |
| 19 | RT-OBJ-015: baseline already has R-0070 (Unpaywall by DOI) and X-0024 (share apps offline) | baseline | CONFIRMED |
| 20 | RT-OBJ-011: active tests reference P0 491/492, P1 1,327/1,525, P2 6/543, P4 0/90 | Test_Case_Inventory_staging.csv (script) | CONFIRMED (P0, P1, P4 exact; P2 7 by my pattern) |
| 21 | Tier1 report §2: totals 2,444 / 73 / **4** CONTRADICTED / **19** NOT CHECKED | Tier1_Evidence_Verification.csv: 2,444 / 73 / **3** / **20** | PARTIAL |
| 22 | Tier1 report: 1,906 records class "D (static APK reading)" | CSV | CONFIRMED |
| 23 | Tier1 report: IDM latest 6.43 Build 18, 4 Nov 2026 | IDM news.html (fetched) | CONFIRMED |
| 24 | Tier1 report: 1DM changelog newest 20.0, 15 Oct 2026 | apps2sd.info changelog (fetched) | CONFIRMED |
| 25 | Tier1 report: JD defaults 3 downloads, 1–20 chunks, 500 KB buffer, 128 MB reserve | GeneralSettings.java (fetched) | CONFIRMED |
| 26 | Tier1 report: ADM site still says 9 parts and three files | advancedapp.kz (fetched) | CONFIRMED |
| 27 | Tier1 CONTRADICTED A-0128: scheduler limit is 15.4, not 15.0 | changelog (fetched) | CONFIRMED |
| 28 | Tier1 CONTRADICTED C-0511: 12.8 "Removed downloads from facebook and instagram" | changelog (fetched) | CONFIRMED |
| 29 | Tier1 CONTRADICTED B-0443: 12.1 recursion level | changelog (fetched) | CONFIRMED |
| 30 | Tier1 report: 1DM 20.0 changelog says FAT32 4 GB | changelog (fetched) | CONFIRMED |
| 31 | Tier1 §8: ADM on Huawei AppGallery C101486463 | advancedapp.kz (fetched) | CONFIRMED |
| 32 | Tier1 §1.2 and every ADM APK record: "mapped to this baseline row by the reviewed merge map" | IMPORT_NOTE §4 item 2: "The ADM merge map was not reviewed row by row" | **FAILED** (440 ADM records) |
| 33 | Tier1 §3: "No IDM, JDownloader, FDM or ADM row was contradicted" | B-0277 FDM record vs FDM-0146 (§3 below) | **FAILED** |
| 34 | Tier1 §2 / FDM dossier: FDM Android bundles Firebase Analytics with AD_ID (FDM-0277) | fdm_apk_delta FDM-0277 | CONFIRMED |
| 35 | Tier1: FDM Android 6.36.0.7132, versionCode 14265 | fdm_android_apk.md lines 1, 3 | CONFIRMED |
| 36 | ADM dossier: `adm_apk_delta.csv` has 553 rows | file (553 data rows) | CONFIRMED |
| 37 | ADM dossier: 479 T0 rows | baseline | CONFIRMED |
| 38 | ADM dossier: max errors 128, pause after error 16 s | team1 line 66, A196 | CONFIRMED |
| 39 | ADM dossier/Tier1: ADM 14.0.38, versionCode 140038, minSdk 26, targetSdk 34 | team1 line 5, A493 | CONFIRMED |
| 40 | 1DM dossier: signing file BALA.RSA; LITEAPKS strings | onedm_android_apk.md lines 6, 2247 | CONFIRMED |
| 41 | 1DM dossier: delta has 1,369 rows | onedm_apk_delta.csv | CONFIRMED |
| 42 | 1DM: versionCode 30257, targetSdk 35 | onedm_android_apk.md line 5; vendor changelog "Code: 20257 & 30257" | CONFIRMED |
| 43 | FDM dossier S3: 253 MATCH, 33 NEW, 2 NOISE | fdm_merge_map.csv | CONFIRMED |
| 44 | FDM: minSdk 28, targetSdk 36, arm64 only | fdm_android_apk.md line 3 | CONFIRMED |
| 45 | Turbo dossier header and §5: "195 MATCH, 34 NEW, 12 NOISE" | turbodm_merge_map.csv: 190 / 39 / 12 (195/34 is the pre-review copy) | **FAILED** |
| 46 | Turbo dossier: 241 rows TDM-0001…0241 | delta | CONFIRMED |
| 47 | Turbo: Max Connections 1–9 (3); Max Downloads 1–4 (1) | delta TDM-0001, TDM-0002 | CONFIRMED |
| 48 | Turbo: Arabic app coverage effectively 0% | turbodm_android_apk.md line 14 | CONFIRMED |
| 49 | Turbo: minSdk 26, targetSdk 34 | turbodm_android_apk.md line 3 | CONFIRMED |
| 50 | Turbo: 240 baseline rows name Turbo | baseline: 239 | PARTIAL |
| 51 | JD dossier: chunks per file 1 (range 1–20); 128 MB kept | GeneralSettings.java (fetched) | CONFIRMED |
| 52 | Tier1/JD: package-name history 25 (max 250) | LinkgrabberSettings.java (fetched); not in GeneralSettings, as the location text implies | PARTIAL (right value, wrong file in location) |
| 53 | Background_Execution BE-1: target 35+, `dataSync` and `mediaProcessing` 6 h per 24 h, tracked per type, shared by all services of the type | developer.android.com fgs/timeout (fetched) | CONFIRMED |
| 54 | BE-3: timer resets when the user brings the app to the foreground | same page | CONFIRMED |
| 55 | BE-4: sliding vs fixed window not documented | same page (not stated) | CONFIRMED |
| 56 | Protocol matrix PRT-001: dynamic 7.15 s vs fixed 26.44 s | SPIKES/S16/RESULT.md lines 35–36 | CONFIRMED |
| 57 | PRT-003: HTTP/2 shared client 3.85 MB/s vs HTTP/1.1 ×4 15.09 MB/s | S16/RESULT.md lines 43–47 | CONFIRMED |
| 58 | UA README rule: every matrix row's `source_ids` resolve in SOURCE_REGISTRY | staging: 78 of 78 rows "PENDING-SRC" | **FAILED** |
| 59 | Protocol matrix evidence class A for 60 rows | 4 class-A rows say the spec was "not re-read"; sources are team notes | PARTIAL |
| 60 | §20: matrix row notes carry the `TEC-` ID they came from | 0 of 78 rows | **FAILED** |
| 61 | Reliability R-P3: ADM gives up after 128 × 16 s ≈ 34 min | arithmetic on team1 A196/A197 | CONFIRMED |
| 62 | Technical_Feasibility: S2 55/55 SHA-256 identical after 1,306 kills | SPIKES/SUMMARY.md line 7 | CONFIRMED |
| 63 | Legal review: aria2 GPL-2.0-or-later + OpenSSL exception | board_B_review lines 56, 158 | CONFIRMED |
| 64 | Legal: jlibtorrent MIT, natives API 26 | board_B lines 90–91 | CONFIRMED |
| 65 | Legal: TDLib BSL-1.0; i2pd-android BSD-3 | board_B lines 110–111 | CONFIRMED |
| 66 | Legal: adblock-rust MPL-2.0 | board_B line 139 | CONFIRMED |
| 67 | Legal / Auth report: sshj ≤ 0.37.0 affected by Terrapin; 0.40.0 Apache-2.0 | board_B line 102 | CONFIRMED |
| 68 | Cost / Phase 7: Firebase Test Lab deprecated, shutdown 30 Sep 2027 | firebase.google.com/docs/test-lab (fetched) | CONFIRMED |
| 69 | Phase_7_Signoff §1/§6: "Risk_Register.md does not exist"; "Phase 6 has only Prior_Art_Searches.md" | both files exist (18:02) | **FAILED** (stale) |
| 70 | Phase_7_Signoff: Chief Architect §24 check "has not taken place" | NFR status line | CONFIRMED |
| 71 | Global_Innovation_Proposal: 36 of 120 ideas prior-art searched | Prior_Art_Searches.md scope line | CONFIRMED |
| 72 | GIP: N-048 "not found in any app examined" (cites only R-0069) | baseline R-0070 Unpaywall row; RT-OBJ-015 | **FAILED** |
| 73 | GIP: N-050 "not found in any app examined" | baseline R-0078 OPDS row; RT-OBJ-015 (KOReader) | **FAILED** |
| 74 | GIP: 11 ideas downgraded, list matches Prior_Art §4 | Prior_Art_Searches §4 | CONFIRMED |
| 75 | IMPORT_MANIFEST: sizes, SHA-256 and row counts of 67 files | recomputed: 0 mismatches | CONFIRMED |
| 76 | IMPORT_NOTE: FEATURE_REGISTRY_import 2,727 rows, unique feature_id | recomputed | CONFIRMED |
| 77 | IMPORT_NOTE: traceability 3,927 rows; only 109 cite a URL | recomputed | CONFIRMED |
| 78 | IMPORT_NOTE: four-app review "changed 35 of 803 decisions (about 4%)"; "residual errors are likely" | recount | CONFIRMED (worded honestly as a change rate) |
| 79 | Wave1 discovery W1-0001: ADM Play listing shows "In-app purchases" | Tier1 report §5 and ADM dossier C1: the 2026-11-18 re-read shows "Contains ads" only | PARTIAL (copied from import; open conflict not carried) |
| 80 | Coverage reports: stopping condition (1) met per category; 1X "NOT RUN" | Coverage_Report_Wave1_AND_DM.md; §9a | CONFIRMED (condition 1 only; condition 2 unmet, stated honestly) |

## 3. Tier 1 re-grade (30 CONFIRMED records re-checked)

### 3.1 Random sample (23 records)

| # | Record (our_id, product, class) | Cited source checked | Re-grade |
|---|---|---|---|
| 1 | A-0001 IDM, A | news.html 6.18 Build 8 "up to 32 simultaneous connections per download" | CONFIRMED |
| 2 | A-0177 IDM, A | news.html 6.07 b10 rtmp resume; 6.23 b7 rtmp resolution | CONFIRMED |
| 3 | B-0599 1DM, A | changelog 20.0 "schedules were lost after a reboot or force stop" | CONFIRMED |
| 4 | B-0098 1DM, A | changelog 12.5 "open page url in download editor" | CONFIRMED |
| 5 | B-0225 1DM, A | changelog 20.0 "Subscribe" filter links | CONFIRMED |
| 6 | B-0104 JD, C | destination history 25 (GeneralSettings); package history 25, max 250 (LinkgrabberSettings) | CONFIRMED (location text points to the wrong file for the package value) |
| 7 | B-0146 JD, C | LinkgrabberSettings `{PACKAGENAME}-{HOSTNAME}`, merge false | CONFIRMED |
| 8 | B-0504 JD, C | hash check true, retry false, 1 concurrent, 5 min wait | CONFIRMED |
| 9 | A-0441 FDM desktop, A | features.htm "Add-on support" under core (not legacy) | CONFIRMED |
| 10 | A-0475 FDM desktop, A | features.htm "Remote control: Start downloads from Android" (core) | CONFIRMED |
| 11 | C-0063 ADM, A | advancedapp.kz "long press on download to display the context menu" | CONFIRMED |
| 12 | A-0458 JDownloader, A | KB article names 3 of the 8 services in the row (record's own note says so) | **PARTIAL** — CONFIRMED overstated |
| 13 | B-0096 ADM, D | ADM-0087 editor Name field | CONFIRMED |
| 14 | C-0323 ADM, D | ADM-0274 auto-start after service start | CONFIRMED |
| 15 | ADM-0455 ADM, D | ADM-0455 string "deleting new file" | CONFIRMED (a message string, not a feature: RT-OBJ-003) |
| 16 | C-0136 ADM, D | ADM-0239, ADM-0525 | CONFIRMED |
| 17 | X-0009 1DM, D | ODM-1297/1298/1300/1334 (repackaged copy) | CONFIRMED, Medium |
| 18 | A-0310 1DM, D | ODM-0103 Enable LSD | CONFIRMED, Medium |
| 19 | ODM-0551 1DM, D | ODM-0551 | CONFIRMED, Medium |
| 20 | ODM-1237 1DM, D | ODM-1237 (message string) | CONFIRMED, Medium |
| 21 | A-0292 FDM Android, D, **High** | FDM-0170 libtorrent symbols; delta status `likely`, feasibility `medium` | CONFIRMED, confidence should be Medium |
| 22 | ADM-0448 FDM Android, D | cites ADM-0448 and FDM-0200; FDM-0200's message list has no "unknown error" | **NOT SUPPORTED** (should be NOT FOUND) |
| 23 | FDM-0228 FDM Android, D | FDM-0228 macros | CONFIRMED |

Random-sample result: **20 of 23 upheld (87%)**, 1 partial, 1 not supported, 1 confidence overstated. All 11 web-backed records except A-0458 were upheld on the primary page.

### 3.2 Targeted sample: FDM records that rest on merge matches (7 records)

| # | Record | Basis | Re-grade |
|---|---|---|---|
| 24 | B-0277 "YouTube downloading", FDM Android, CONFIRMED High | FDM-0146 says YouTube is **switched off** | **CONTRADICTED** |
| 25 | C-0022 "relative or absolute dates" setting, FDM Android | FDM-0069 shows relative labels, no setting | **PARTIAL** |
| 26 | A-0047 auto-resume after errors, FDM Android, High | FDM-0204 symbol name only; delta status `likely` | **NOT SUPPORTED** |
| 27 | A-0373 pause/resume whole session, FDM Android | FDM-0064 start/stop all seeding | **NOT SUPPORTED** |
| 28 | A-0380 seeding on/off, FDM Android | FDM-0061 Disable seeding | CONFIRMED |
| 29 | C-0511 store-policy exclusions, FDM Android, High | FDM-0146 (delta `likely`, `low`) | CONFIRMED, confidence should be Low |
| 30 | C-0511 ADM | ADM-0463 string | CONFIRMED |

Targeted result: 4 of 7 overturned. Cause: APK-backed records were not re-read; they confirm whatever the merge map links (Tier1 report §1 item 2). By script, **61 CONFIRMED APK records (40 of them High) rest only on delta rows that the original APK reader marked `likely`** (FDM 33, 1DM 21, ADM 7), e.g. A-0001 FDM via FDM-0186 and A-0046 FDM via FDM-0187.

### 3.3 Conclusion on the Tier 1 file

The web-verified part (459 A, 120 C) is reliable on this sample. The 1,906 APK-backed records are a cross-reference to the merge maps, not a verification: their reliability equals the merge maps' (≈14% partial on the FDM/Turbo/torrent sample; ADM map never reviewed row by row; 1DM+ copy repackaged). They should be re-labelled "cross-referenced to static APK reading" with confidence capped at the delta row's own status.

## 4. Merge-review conflict (RT-OBJ-005 vs the 09:25 review)

### 4.1 The two claims

| Claim | Source | What it says |
|---|---|---|
| A | `05_RED_TEAM/Red_Team_Report.md` RT-OBJ-005 (line 80–84) | FDM, Turbo DM and torrent matches "were never reviewed"; ≈700 matches; own random sample of 32 "across all maps": 25 correct, 6 partial, 1 wrong (22% imperfect) |
| B | `AUTONOMOUS_PLAN.md` log 09:25; `IMPORT_PRE_PHASE1/IMPORT_NOTE.md` line 41; `research/*_merge_review.csv` | Four-app review done at 09:25 and applied; "35 of 803 decisions (about 4%)" changed |

### 4.2 What the files show (recounted by script)

| Map | Rows | MATCH now | MATCH before review | Review rows | WRONG | PARTIAL | DUPLICATE (NEW→MATCH) | Rows differing from `_before_review` |
|---|---|---|---|---|---|---|---|---|
| fdm | 288 | 253 | 261 | 17 | 9 | 6 | 2 | 17 |
| turbodm | 241 | 190 | 195 | 12 | 6 | 3 | 3 | 12 |
| torrent_apps | 274 | 260 | 263 | 6 | 4 | 2 | 0 | 6 |
| **Total** | 803 | 703 | 719 | 35 | 19 | 11 | 5 | 35 |

- The review **happened and was applied**: every review row is reflected in the current map, and the current map differs from the `_before_review` copy in exactly those 35 rows. Claim A's "never reviewed" is **false**.
- The review files record only changes. They do not record which rows were examined and judged correct, so the reviewed population and its error rate are **not documented**. "About 4%" (35/803, or 30 WRONG/PARTIAL of 719 MATCH = 4.2%, Wilson 95% CI 2.9–5.9%) is the **change rate**, not a measured residual error rate. Claim B overstates what its own record proves. Claim A's observation that the review files "record defects, not a sample" is correct.
- Claim A's 22% does not measure these three maps: its sample is "across all maps" including 1DM+ (578 MATCH, already reviewed), and four of its five named examples are 1DM+ rows (ODM-1206, ODM-1359, ODM-0964, ODM-1076; all still present in `onedm_merge_map.csv`). Only TDM-0204 → B-0048 is from the three maps (still present, decision MATCH). Its §5 table names all seven defects: four 1DM+ (ODM-1206 wrong; ODM-1076, ODM-0964, ODM-1359 partial) and three from the three maps (FDM-0056, TDM-0204, TTL-0059, all partial). The per-map denominators of its 32 are not given, so its figure cannot be attributed to the FDM/Turbo/torrent maps. Its 7/32 has a 95% CI of 11–39%.

### 4.3 IR-02 sample: 42 current MATCH decisions (seed 20261118; FDM 15, Turbo 13, Flud/tTorrent 14)

Each app row (`*_apk_delta.csv`) was compared with every target row in `baseline_master.csv`. Grade: OK = same function; PARTIAL = one target wrong, over-broad or adds a claim the app row does not support; WRONG = no target is the same function. All 42 targets exist in the baseline and all carry the app in `found_in` (the merge was applied).

| # | App row | Target(s) | Grade | Reason |
|---|---|---|---|---|
| 1 | FDM-0260 enhanced logging toggle | C-0421 | OK | Verbosity toggle = log level |
| 2 | FDM-0191 SFTP (libssh2) | A-0166 | OK | |
| 3 | FDM-0240 added/complete/failed notifications | C-0151 | OK | |
| 4 | FDM-0064 start/stop all seeding | A-0380; A-0373 | PARTIAL | A-0373 is pausing the whole session, not seeding; A-0380 text still says "FDM Android reported download-only", now contradicted by its own `found_in` |
| 5 | FDM-0104 SSL warning, fingerprints, remember host | C-0391; C-0392 | OK | |
| 6 | FDM-0024 main menu | C-0129 | OK | generic |
| 7 | FDM-0015 per-row start/pause | C-0062 | OK | (corrected by 09:25 review) |
| 8 | FDM-0216 weekday selection | B-0594 | OK | |
| 9 | FDM-0006 sort date/name/size asc/desc | C-0026 | OK | |
| 10 | FDM-0069 "Added at", Today/Yesterday labels | ADM-0161; C-0022 | PARTIAL | C-0022 is a relative/absolute **setting**; FDM only shows relative labels |
| 11 | FDM-0114 .torrent handler | B-0007 | OK | |
| 12 | FDM-0094 file tree at add time | A-0343; A-0364 | OK | |
| 13 | FDM-0146 YouTube switched off | C-0511; B-0277 | PARTIAL | B-0277 is "YouTube downloading"; adding FDM to its `found_in` attributes a disabled feature to FDM |
| 14 | FDM-0204 `ResetDownloadsOnNetworkChangeManager` (symbol only) | A-0047 | PARTIAL | A symbol name does not show auto-resume after errors |
| 15 | FDM-0127 bookmarks | B-0182 | OK | |
| 16 | TDM-0224 image long-press menu | B-0191 | OK | |
| 17 | TDM-0059 per-connection progress toggle | C-0112; C-0014 | OK | |
| 18 | TDM-0073 enable cookies | B-0213 | OK | |
| 19 | TDM-0217 Add to Homescreen | B-0272 | OK | |
| 20 | TDM-0001 max connections 1–9 | A-0002 | OK | |
| 21 | TDM-0077 popup blocking | B-0221 | OK | |
| 22 | TDM-0177 EULA / privacy / OSS credits | C-0389; C-0507 | PARTIAL | C-0507 lists apps that **are** open source (GPL/Apache); Turbo only shows third-party credits |
| 23 | TDM-0018 auto-retry when internet returns | A-0047; C-0024 | OK | |
| 24 | TDM-0123 Basic-auth 401 prompt | A-0290 | OK | |
| 25 | TDM-0002 max downloads 1–4 | A-0509 | OK | |
| 26 | TDM-0071 address-bar position | B-0261 | OK | |
| 27 | TDM-0098 save state regularly | A-0049; A-0061 | OK | |
| 28 | TDM-0120 timeout message | A-0077 | PARTIAL | A-0077 is a configurable socket timeout; Turbo shows a message only |
| 29 | FLD-0053 Wi-Fi only | A-0411 | OK | |
| 30 | FLD-0114 peers tab | C-0093 | OK | |
| 31 | TTL-0075 About | C-0361 | OK | |
| 32 | FLD-0081 usage statistics consent | C-0387 | OK | |
| 33 | FLD-0117 tablet two-pane | C-0240 | OK | |
| 34 | FLD-0126 magnet handler | B-0006 | OK | |
| 35 | FLD-0060 battery limit | B-0620 | OK | |
| 36 | TTL-0129 translations incl. Arabic | C-0231 | OK | |
| 37 | TTL-0095 multi-select | C-0049 | OK | |
| 38 | FLD-0118 add-torrent screen | A-0364 | OK | |
| 39 | FLD-0029 completion sound | C-0161 | OK | |
| 40 | TTL-0115 trackers tab | ADM-0169; A-0392 | OK | (corrected by 09:25 review) |
| 41 | FLD-0100 force reannounce | A-0322 | OK | |
| 42 | TTL-0001 settings sections | C-0316 | OK | generic |

**Result:** 36 OK, 6 PARTIAL, 0 WRONG → 14.3% imperfect (Wilson 95% CI 6.7–27.8%); by map: FDM 4/15 imperfect, Turbo 2/13, torrent 0/14. All six defects are over-broad second targets or claim inflation, none a wholly wrong match.

### 4.4 Answer

Neither claim is right as written.
1. B is right that a review took place and was applied (35 changes); A's "never reviewed" is wrong and A's 22% comes from a mixed sample dominated by already-reviewed 1DM+ examples.
2. A is right that the review files do not support an error rate, and B's "about 4% wrong" is a change rate, not a residual error rate. The residual imperfect rate in the current three maps is about **14% (6 of 42; CI 7–28%)**, between the two claims and statistically compatible with A's figure but not with B's 4% read as residual error. On 703 current MATCH rows that is roughly 100 rows (CI ≈ 47–195) with a partial or over-broad target; wrong matches are rare (0 of 42; upper 95% bound ≈ 8%).
3. Required action (unchanged from RT-OBJ-005, narrowed): a documented row-by-row OK/PARTIAL/WRONG pass on the 703 current MATCH rows, starting with multi-target matches (5 of 6 defects had two targets), and correction of RT-OBJ-005's wording ("reviewed for changes only; residual ≈14% partial").

## 5. Per-phase exit check (Research_Standards §27)

| Phase | Exit condition | State found | Met? |
|---|---|---|---|
| 1 Discovery | Registries verified; independent search done; coverage report per category; sponsor approves the Tier 1 list | **In progress during this review.** `Wave1_Discovery_Records.csv` (515 records) and 9 coverage reports appeared at 18:10–18:13, after the Red Team and Phase 7 files were written. Batch 1X "NOT RUN" in every coverage report; no Verifier re-check (§23); live registries untouched; no Tier 1 list put to the sponsor. Tier reasons are templates (115 "NOT RE-ASSESSED", 68 "clone or near-clone" without a cited comparison, 6 "Under 1,000 stars" — a criterion §23 does not contain); 456 of 515 records have version UNKNOWN. Tier 1 evidence verification (separate deliverable) is done but see §3 | **No** |
| 1 (import, D-074) | Not a gate; staging only | Manifest hashes, row counts, unique IDs all recompute correctly; weaknesses stated honestly; nothing promoted | n/a (sound as staging) |
| 2 Audits | Every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted; no superficial audit; dossiers complete with screen inventory | 8 dossiers, each with the 18-line checklist and a screen inventory (12–46 rows), conflicts, unknowns and coverage statement. **None reviewed** (every review record "pending" / "not yet reviewed"). Entry condition (Tier 1 list approved) unmet. DSK-003 FDM desktop: 0 of 18 lines INSPECTED, desktop build not examined, self-flagged "incomplete". AND-005 and DSK-008 are short-form (per-row inventory left in the delta file). Evidence class for the same kind of evidence differs between dossiers (F-06). Technical research: 14 papers present; protocol matrix sources unresolved (F-08) | **No** (content mostly substantive; gate requires review) |
| 5 Red Team | Every major objection answered in writing; §21 condition 9 met; baseline formally approved | Gap analysis complete and evidence-based (21 objections, 6 missing features, 25 risks). No `Objection_Responses.md`; baseline not approved (RT itself recommends against). Two statements stale at filing (F-07), RT-OBJ-005 partly wrong (§4) | **Partly**: condition 9 met; gate not met |
| 6 Innovation | Each proposal has the ten fields and a prior-art search | 109 ideas proposed with ten fields; **prior-art search for 36 only** (34 effective); 73 proposed ideas unsearched; 5 Red Team prior-art hits not absorbed (F-04) | **No** |
| 7 Feasibility | Technical, legal, financial sign-offs (security DEFERRED); Chief Architect's §24 check; distribution and licence decisions made | Three sign-offs present, all "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)"; security correctly DEFERRED; §24 check by BD-06 **not done** (stated); licence decided by D-076; distribution plan is a recommendation awaiting the sponsor (SP7-1); entry conditions unmet (stated honestly) | **Partly** |

## 6. Scope check

| Rule | Result | Evidence |
|---|---|---|
| No payment work | **PASS.** Prices, editions, ad/billing SDKs recorded as competitor facts only (dossier §19; ADM C1; FDM-0285); Cost assessment excludes pricing and revenue (its Scope line); 7 payment ideas held OUT OF CURRENT SCOPE in GIP §6.1 | files cited |
| Security limited to the six §24 items | **PASS WITH QUERIES.** Auth report states "no threat model, no attack analysis"; maintainer advisories (Terrapin) recorded as licence-record facts (§13). Queries for the Board: N-111 genuine-copy verifier (GIP C-2 wants P1 R2), RTF-0006 APK signing-certificate check, N-052 pre-install report ("main malware route") touch supply-chain/malware defence, which §25 DEFERS; they may fit §24 "file integrity verification" only if limited to hash/signature checks of files the user downloads (F-11) | GIP §5, §7; Red_Team_Missing_Features.csv |
| No code | **PASS.** No code blocks or pseudocode found in any reviewed file | grep |
| No access-control circumvention presented as in scope | **PARTLY.** Phase 7 holds the Extractor Pack PENDING and debrid NO-GO, and refuses DRM. But: Media_Acquisition_Specification §9 YT-5 and ADR-linked text plan PO tokens and the EJS challenge solver as pack requirements, which Legal_Restrictions_Report line 23 itself calls solving "a site's protection" (High risk); Authentication_Encryption_Report TL-8 treats browser TLS-fingerprint imitation (A-0266, P1 R2) as a compatibility item; Legal_Restrictions says "no captcha-solving services" while Feature_Prioritization keeps A-0458 P2 IN SCOPE; RTF-0005 DPI circumvention entered as a "confirmed" T3 candidate. §23 requires such rows to be classed "restricted or infeasible", not pending (F-05) | files and lines cited |
| Nothing claimed as sponsor-approved beyond his rulings | **PASS.** Every "approved" refers to D-076, D-077 or D-078 items (OD-1, -2, -4, -6, -7, -8; D-075; D-076 (c)); OD-5 kept open; all gates marked provisional | grep over all reviewed files |

## 7. Consistency with Phases 8–10 — conflicts the correction pass must resolve

Phase 8–10 files are unchanged since 11:06–12:00. Each item names the Phase 1–7 source and the Phase 8–10 target.

| # | Conflict | Phase 1–7 source | Phase 8–10 target |
|---|---|---|---|
| C-1 | D-077 (no Google registration) not applied: RS-D3 still "Register for Google developer verification"; R0 exit 4 "registration attempted"; S13 a gate; ADR-015 and ADR-009 say "register" | RT-OBJ-009; Version_Changes §5; Phase_7_Signoff P-1…P-5; Distribution_Options §8 | Release_Strategy.md line 23; Development_Roadmap R0; Dependency_Map S13/SP-4/CP-4; ADR-009, ADR-015; Maintenance_Strategy |
| C-2 | R1 exit 6 "beta with ≥ 200 testers" is unreachable through limited distribution (20 devices) and needs a plan under D-077 | RT-OBJ-009; Google page (fetched) | Development_Roadmap line 123 |
| C-3 | Access-control-evasion rows in scope: A-0266 P1 R2, A-0342 P1 R2, A-0252 P2 R3, B-0279 P2 R4, B-0287 P2 R4, A-0458 P2, debrid rows | RT-OBJ-010; Legal_Restrictions_Report §4 ("no captcha-solving services") | Feature_Prioritization.csv; FR-039 and grouped FRs |
| C-4 | B-0357 (decrypt clear-key HLS, P1) vs B-0427 ("never decrypt"); FR-149 user-supplied key needs a DRM guard | RT-OBJ-010; Media_Acquisition_Specification P-1 | Feature_Prioritization.csv; FR-149 |
| C-5 | Permission and component rows from the repackaged 1DM+ (ODM-1309…1314, ODM-1338) are P1 R2 features; re-verification entry condition only on R2b | RT-OBJ-002 | Feature_Prioritization.csv; Development_Roadmap §3 (R2a) |
| C-6 | T0→P0 by rule carries non-features into R1 (C-0407, C-0510, C-0368, A-0018, A-0019; C-0515 opens `market://` despite D-077) | RT-OBJ-007, -020 | Feature_Prioritization.md rule; FR-001, FR-294, FR-302 |
| C-7 | Merge-derived `found_in` and "confirmed" status (≈14% partial, §4) feed tiers, priorities and FR citations | §4 of this review; RT-OBJ-005 | Feature_Prioritization.csv (T1 rows whose only Android evidence is a merge) |
| C-8 | Innovation labels: GIP C-7 downgrades 11 ideas, RT-OBJ-015 adds 5 more (N-046, N-048, N-050, N-107, N-113) that GIP has not absorbed; GIP C-1…C-6 re-prioritise N-003, N-006, N-008, N-111, N-062, N-013, N-101 | GIP §7; RT-OBJ-015 | Feature_Prioritization.csv N- rows; FR-313…FR-347 |
| C-9 | N-111 to P1 R2 and RTF-0006 vs §25 supply-chain deferral (needs ruling before Phase 8 change) | GIP C-2; RTF-0006 | FR-324 |
| C-10 | Retry budget: add minimum persistence ≥ ADM's 128 × 16 s ≈ 34 min | Download_Engine_Specification P-3; Reliability R-P3 | FR-003; API §2.1 |
| C-11 | FR-001/FR-006 read ADM "Smart" as dynamic splitting; evidence suggests a compatibility mode | Download_Engine_Specification P-1 | Functional_Requirements FR-001, FR-006 |
| C-12 | A-0221 "embedded libcurl engine" P1 R2 while ADR-002 rejects libcurl | Download_Engine_Specification P-4 | Feature_Prioritization.csv; FR-350 |
| C-13 | Competitors run their engine in a `specialUse` FGS in a separate process; UIDT unproven in market | Reliability R-P1 | ADR-005 |
| C-14 | Firebase Test Lab shuts down 30 Sep 2027 | Cost_Infrastructure §2; Phase_7_Signoff P-6 | Testing_QA_Plan Q-T2 |
| C-15 | Performance sweep should include 32 connections | Download_Engine_Specification P-6 | Performance_Engineering_Plan §4.2 |
| C-16 | Phase 8 TC coverage: P2 7 of 543, P3/P4 near 0 rows exercised by active tests | RT-OBJ-011 | Test_Case_Inventory_staging.csv; Quality_Acceptance_Standards |
| C-17 | Risk_Register (Phase 5) lacks FS-R1…FS-R14 from Technical_Feasibility §5 and the roadmap's RR- risks | Phase_7_Signoff §6; Risk_Register | Development_Roadmap §7 (cross-reference) |
| C-18 | Restricted Android rows: B-0276, A-0043, A-0220 "pack/companion only"; overlay rows need "restricted setting" class; Wi-Fi toggle rows infeasible | Android_Feasibility_Report §9 | Feature_Prioritization.csv `android_feasibility`, release_phase |

Internal conflicts inside Phases 1–7 (fix in the same pass): (a) RT §3 condition 2 and Phase_7_Signoff §1/§6 are stale against files written minutes later; (b) RT-OBJ-005 vs the 09:25 review (§4); (c) Turbo dossier merge counts are pre-review; (d) evidence class of static APK reading: D (ADM, 1DM dossiers, Tier1, import) vs C (FDM Android, Turbo dossiers) — §2 reserves C for source code; (e) GIP vs RT-OBJ-015 novelty; (f) Tier1 report totals vs its CSV; (g) Brazil in the developer-verification country list (team7/Release_Strategy) vs the fetched summary — re-read the page in full; (h) ADM "In-app purchases" flag: discovery W1-0001 states it as fact, ADM dossier C1 and Tier1 §5 record a conflict.

## 8. Findings

Severity: **Critical** = blocks the phase gate or invalidates downstream work; **High** = must be fixed before the gate is re-submitted; **Medium** = fix in the correction pass; **Low** = record and fix when convenient.

| # | Severity | Phase | Finding | Evidence | Required action |
|---|---|---|---|---|---|
| F-01 | **Critical** | 1 | Phase 1 gate unmet, and Phase 2 ran without its entry condition. Discovery output arrived only at 18:10–18:13; independent search 1X not run; no Verifier re-check of provisional Tier 1 rows; no Tier 1 list put to the sponsor. Tier reasons are templates, one of them ("Under 1,000 stars") a criterion §23 does not contain; 68 "clone" verdicts cite no comparison; 456/515 versions UNKNOWN | §5; `Wave1_Discovery_Records.csv` (script) | Run 1X and the Verifier pass; source every tier reason; drop the star criterion or have it ruled; submit the Tier 1 list to the sponsor; re-label Phase 2 dossiers "pre-gate drafts" |
| F-02 | **Critical** | 1 | 1,906 of 2,540 Tier 1 records (75%) are "CONFIRMED" by cross-reference to the merge maps, not by re-reading the APK. 4 of 7 targeted FDM records are wrong (B-0277 contradicted; A-0047, A-0373 not supported; C-0022 partial); 61 CONFIRMED records (40 High) rest only on delta rows the APK reader marked `likely`; the claim that ADM's 440 records come through "the reviewed merge map" is false (ADM map never reviewed row by row). The report's "no FDM row was contradicted" is therefore wrong | §3; IMPORT_NOTE §4 item 2 | Re-label APK records "cross-referenced, not re-read"; cap confidence at the delta row's status; re-check every APK record whose merge target has two or more rows; correct §3 of the Tier1 report |
| F-03 | **High** | 1, 5 | Merge-review conflict: the 09:25 review was real (35 applied changes) but recorded only defects; "about 4%" is a change rate. RT-OBJ-005's "never reviewed" is false and its 22% is from a mixed sample. Residual rate measured here: **6 of 42 partial (14%, CI 7–28%), 0 wrong** | §4 | Documented OK/PARTIAL/WRONG pass on the 703 current MATCH rows (multi-target matches first); amend RT-OBJ-005; publish counts |
| F-04 | **High** | 6 | Phase 6 exit unmet: 73 of the 109 proposed ideas have no prior-art search; five ideas with Red Team prior art (N-046, N-048, N-050, N-107, N-113) still say "not found in any app examined"; N-048 cites R-0069 although R-0070 is the Unpaywall row already in the baseline | GIP §1, lines 349–466; RT-OBJ-015; baseline | Search the remaining 73 (own baseline first); absorb RT-OBJ-015; correct citations |
| F-05 | **High** | 2, 5, 7 | Access-control evasion is "pending counsel" instead of "restricted or infeasible" (§23): PO tokens and the EJS challenge solver planned for the Extractor Pack (Media spec YT-5) although Legal_Restrictions line 23 calls it solving a site's protection; TL-8 treats TLS-fingerprint imitation as compatibility; RTF-0005 DPI circumvention entered as a "confirmed" T3 candidate; Phase 7's "no captcha-solving services" contradicts Phase 8's A-0458 P2 IN SCOPE | files and lines in §6 | Add a legal class per row; class these rows "restricted or infeasible" now, with counsel able to release them later; align Phase 7 and Phase 8 |
| F-06 | **High** | 2 | No dossier has been reviewed (§15); FDM desktop (DSK-003) is self-declared incomplete (0/18 lines INSPECTED, desktop build not examined, built mainly from the features page and secondary reviews), so it fails "no superficial audit" (§10: "dossier built from the homepage or marketing page alone" is close); static APK reading is class D in ADM/1DM dossiers, Tier1 and the import, but class C in the FDM Android and Turbo dossiers (§2 reserves C for source code) | review records; checklists (script); evidence-class rules in each dossier | Fresh-reviewer pass per dossier; one class for static APK reading, ruled by the Board; complete DSK-003 or downgrade it to a registry entry |
| F-07 | **Medium** | 5, 7 | Stale statements filed as findings: RT §3 condition 2 ("dossiers unchanged since 09:16") and Phase_7_Signoff §1/§6 ("no Risk_Register", "Phase 6 has only Prior_Art_Searches") were false within minutes; Risk_Register does not absorb FS-R1…FS-R14 | file times; Risk_Register (no "FS-R") | Re-date or re-run those sections after the correction pass; merge FS-R risks into the register |
| F-08 | **Medium** | 2 | Protocol_Transfer_Matrix_staging: 78/78 rows "PENDING-SRC" (README rule: sources must resolve); 0 rows carry a `TEC-` ID (§20); 60 rows class A although several cite only team notes and specs "not re-read" | staging CSV (script) | Resolve sources against SOURCE_REGISTRY_import; add TEC- IDs; re-class rows without a primary source to D |
| F-09 | **Medium** | 2, 1 | Number errors: Turbo dossier uses pre-review merge counts (195/34/12 vs 190/39/12) and 240 vs 239 rows; Tier1 report totals (4 contradicted, 19 not checked) disagree with its CSV (3, 20); RT says ODM-1287 is "confirmed" (it is `likely`) | §2 rows 8, 21, 45, 50 | Correct the numbers |
| F-10 | **Medium** | 7 | Phase 7 exit partly met: the Chief Architect's §24 coverage check has not happened; distribution plan awaits the sponsor (SP7-1); entry conditions (Phases 4–6) unmet — all stated honestly | Phase_7_Signoff §1–§4 | Run the BD-06 check; keep sign-offs provisional |
| F-11 | **Medium** | 5, 6 | Security-scope edge: N-111 genuine-copy verifier (proposed P1 R2), RTF-0006 APK signature check and N-052 pre-install report are supply-chain or malware defences, which §25 DEFERS; they may belong to §24 "file integrity verification" only in a narrow form | GIP §5, §7 C-2; RTF-0006 | Ask the Board (and the sponsor if needed) to rule before Phase 8 adopts C-2 |
| F-12 | **Low** | 5 | RT-OBJ-019 (Brazil) is probably a fetch-summary artefact: the fetched page refers to "these four countries" while naming three | §2 row 14 | Read the page in full before changing team7 or Release_Strategy |
| F-13 | **Low** | 1 | Discovery W1-0001 states ADM's Play "In-app purchases" flag as fact although the ADM dossier (C1) and Tier1 §5 record a conflict; ADM platform recorded as UNKNOWN | §2 row 79 | Carry the conflict note; fill platform |
| F-14 | **Low** | 1 | Small record errors: A-0458 JDownloader CONFIRMED though the article names 3 of 8 services; B-0104 location attributes the package-history setting to the wrong source file; ADM-0448 FDM cites a message list that lacks the message | §3 rows 6, 12, 22 | Correct the three records |

What is good and should be kept: honest limits sections in every file; the import package's integrity (0 manifest mismatches); the web-verified Tier 1 records (10 of 11 upheld on primary pages); the Red Team's numeric claims (most reproduced exactly); Phase 7's refusal to claim sponsor approval; licence facts traced to Board B; Android platform claims confirmed on the primary page.

## 9. Recommended verdicts (recommendation only; the Board and then the sponsor decide)

| Phase | Recommended verdict | Main conditions |
|---|---|---|
| **1 — Discovery** (in progress at review time) | **REJECTED — FURTHER WORK REQUIRED** | F-01: 1X, Verifier pass, sourced tier reasons, Tier 1 list to the sponsor |
| 1 — Tier 1 evidence verification (sub-deliverable) | ACCEPTED WITH CONDITIONS | F-02, F-09, F-14 |
| 1 — Import package (D-074 staging) | ACCEPTED WITH CONDITIONS | Remains staging; promotion only after its own §5 review steps; F-03 before any merge-derived row is promoted |
| **2 — Audits and technical research** | **ACCEPTED WITH CONDITIONS** (AND-001, AND-002, AND-006, DSK-001, DSK-002 dossiers; AND-005 and DSK-008 as short-form only; technical research papers). **DSK-003: REJECTED — FURTHER WORK REQUIRED** | F-06 reviews and evidence-class ruling; F-08; F-09; F-05 for the media and auth papers; gate cannot close before F-01 |
| **5 — Red Team** | **ACCEPTED WITH CONDITIONS** | Amend RT-OBJ-005 (F-03), refresh stale §3 (F-07), fix ODM-1287; written answers to every Critical/High objection; baseline gate stays closed |
| **6 — Innovation** | **REJECTED — FURTHER WORK REQUIRED** | F-04 (prior-art search for all 109 proposals; absorb RT-OBJ-015); F-11 ruling |
| **7 — Feasibility** | **ACCEPTED WITH CONDITIONS** (all sign-offs remain provisional, sponsor approval pending; security DEFERRED) | F-10 BD-06 check; F-05 alignment with Phase 8; F-07 risk register merge; re-run on the full baseline (D-075) |

## 10. Reviewer's limits

- Sampling, not census: 80 claims, 30 Tier 1 records, 42 merge matches. Rates carry the confidence intervals given.
- WebFetch returns a machine summary; quotes are as the tool reported them. One fetch left unused.
- The discovery records were reviewed by profile and sample only (515 rows, arrived during the review); no discovery record was re-verified against its source page.
- No file under review was edited. Same underlying model as every author (§15 standing disclosure).
