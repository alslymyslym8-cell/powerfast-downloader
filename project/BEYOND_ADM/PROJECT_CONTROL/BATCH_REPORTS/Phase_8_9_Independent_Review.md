# Independent Review — Phase 8 (Product Requirements) and Phase 9 (System Architecture), download-module fast track

| Field | Value |
|---|---|
| Phase | Review of Phases 8 and 9 (fast track D-075, download module only) |
| Reviewer | IR-02 (Independent Reviewer, Evidence). A freshly started agent; it wrote none of the reviewed documents |
| Date | 2026-11-18 |
| Status | Reviewer's report. Recommendations only: the Board decides the gate, then the sponsor decides (Research_Standards §27, D-007). Nothing here is a Board or sponsor decision |
| Reviewed | `08_PRODUCT_REQUIREMENTS/` (PRD.md, Feature_Prioritization.md and .csv, Functional_Requirements.md, Non_Functional_Requirements.md, Performance_Standards.md); `11_UI_UX/UI_UX_Specification.md`; `12_TESTING/Quality_Acceptance_Standards.md`; `09_SYSTEM_ARCHITECTURE/` (System_Architecture.md, ADR-001 to ADR-017, Database_Design.md, API_Specifications.md, Performance_Engineering_Plan.md); `/home/claude/project/SPIKES/` (SUMMARY.md, DEVICE_SPIKE_REQUESTS.md, every RESULT.md and its CSV) |
| Sources used for tracing | `/home/claude/out/baseline_master.csv`, `/home/claude/out/build_plan.md` (stripped copy) and `/home/claude/research/build_plan.md` (full copy, to see what was stripped), `/home/claude/out/HANDOFF.md`, `/home/claude/research/` (team1, team3, team5–team8 reports, board_C_review.md, onedm/fdm/turbodm/torrent APK readings, innovations.csv), Research_Standards §1–4, §15, §17, §18, §24–27, Decision_Log D-073 to D-076, Deliverables_Map.md |
| Limits | Sample-based: 58 claims traced, not every claim. No web source was fetched (none was needed to settle a doubt). No device, nothing executed except Python re-computations over the spike CSVs (`python3 -I`, read-only). Standing disclosure (§15): reviewer and authors run on the same underlying model, and the project controller wrote the brief. The reviewed files were not edited |

## ملخص عربي

راجعتُ وثائق المرحلتين 8 و 9 ونتائج الـ spikes مراجعةً مستقلة صارمة. تتبّعتُ 58 ادعاءً إلى مصادرها، وأعدتُ حساب الأرقام الرئيسية للـ spikes من ملفات CSV بـ Python فطابقت (S2: 1,306 قتلاً و 55/55 تطابقاً؛ S16: 7.15 ث مقابل 26.44 ث؛ X4: السقف العام 40.00 والتجاوز 9.4%). النتيجة: 6 ادعاءات فاشلة، و 2 متقادمة، و 4 جزئية. أخطر المشكلات: (1) ملف الأولويات لم يعد مطابقاً لخط الأساس الحالي (2,727 صفاً لا 2,711؛ 24 صفاً بلا أولوية منها صف T0)؛ (2) معايير القبول قوالب عامة مكرّرة لا تختبر الميزة نفسها، ولا توجد حالات اختبار؛ (3) سجلات القرار (ADR) لم تُحدَّث بعد صدور نتائج الـ spikes، ومنها فشل X4 مع burst ثانية واحدة ونتيجة S16 غير الحاسمة؛ (4) ADR-002 يزعم أن OkHttp 5.3.2 «جُرِّب» في الـ spike، والحقيقة أنه لم يُنزَّل أصلاً؛ (5) المعمارية لا تربط المتطلبات بالمكوّنات، وابتكار R1 «سجل الكتل ذاتي الإصلاح» (N-004) لا مكان له بل يتعارض مع تصميم قاعدة البيانات. توصيتي (والقرار للمجلس ثم لصاحب المشروع): المرحلة 8 «مرفوضة — يلزم عمل إضافي»، والمرحلة 9 «مقبولة بشروط» لا تسري قبل قبول المرحلة 8. لم أجد أي وثيقة تقول إن صاحب المشروع وافق على شيء لم يوافق عليه، ولا كوداً في الوثائق، ولا ميزة دفع مجدولة للإصدار، لكن وجدتُ بنوداً أمنية خارج البنود الستة وبنداً «للبيع الأول بمفتاح ترخيص» يدخل عبر معايير الخروج.

## 1. Method

1. Read FAST_TRACK_BRIEF.md, Research_Standards §1–4, §15, §17, §18, §24–27, Decision_Log D-073 to D-076, Deliverables_Map.md.
2. Read every reviewed document in full except Functional_Requirements.md (4,730 lines), of which I read the header, coverage tables, index, FR-001 to FR-010, FR-294, FR-306, FR-318 and scanned all acceptance-criteria lines by frequency.
3. Re-computed every count in Feature_Prioritization.md §2–§4 and Functional_Requirements.md §3 from the CSV and the FR index; compared Feature_Prioritization.csv row by row with the current `/home/claude/out/baseline_master.csv`.
4. Re-computed headline numbers of four spikes from their CSVs (S2 `kill_cycles.csv` and `checkpoint_cost.csv`; S16 `s16_runs.csv` and `socks_results.csv`; X4 `htb_per_second.csv`; X6 `mirror_runs.csv` and `mirror_bytes_split.txt`), and spot-checked X2, X3 and X5 tables against their CSVs.
5. Traced a sample of 58 factual claims across all reviewed files to the cited source line (table in §2).
6. Checked internal consistency: priorities against the stated rules; requirements against architecture; ADRs against filed spike verdicts; file timestamps (Phase 8 files 10:09–10:17, Phase 9 files 10:05–10:14, spike RESULT.md files 10:28–10:40, baseline_master.csv 10:39).
7. Checked §27 exit conditions for Phases 8 and 9, scope (§24, §25, no code), and every mention of sponsor approval.

Verdict vocabulary for claims: **CONFIRMED** (source says it), **PARTIAL** (source supports part, or a caveat in the source is dropped), **OUTDATED** (true when written, contradicted by material filed later the same day), **FAILED** (source does not support it, or contradicts it).

## 2. Claims checked

| # | Document, location | Claim (short) | Source checked | Verdict |
|---|---|---|---|---|
| 1 | Feature_Prioritization.md §2.1 | P0 485, P1 1,522, P2 537, P3 106, P4 91, payment 45, deferred 17, blocked 20, excluded 8 | Feature_Prioritization.csv (recount) | CONFIRMED |
| 2 | FP §2.1 | 479 T0 rows; 463 P0; 16 not (4 blocked/infeasible, 10 payment, 2 anti-features) | CSV recount | CONFIRMED |
| 3 | FP §2.1 | P0 evidence: 462 confirmed, 20 likely, 3 unverified | CSV | CONFIRMED |
| 4 | FP §2.2 / PRD §7 | Release split R1 484 P0 + 7 P3; R2 1,392 + 2; R3 62 P1 + 422 P2; R4 1 P0 + 68 P1 + 115 P2; R5 29; R5+ 68 | CSV | CONFIRMED |
| 5 | FP §2.3 | Priority by category (26 categories) | CSV | CONFIRMED (all rows) |
| 6 | FP §2.4 | Classes of prioritised rows 2,379 / 276 / 59 / 16 / 11 | CSV | CONFIRMED |
| 7 | FP header, PRD, FR | "one row per baseline row (2,711)" from `/home/claude/out/baseline_master.csv` | Current baseline: 2,727 rows; 24 rows absent from FP CSV (23 T1, 1 T0: C-0256); 8 FP IDs no longer in baseline (incl. P0 A-0358, B-0027, B-0102); 6 tier differences (e.g. A-0323 T1→T2, C-0431 T1→T3) | FAILED (baseline rewritten at 10:39, after FP at 10:09) |
| 8 | PRD §6; FP §4.2 C-0466 | Android Auto excluded: "not an allowed category" | baseline notes "(Team 7, recalled)"; team7 line 688 tagged [K] (not re-verified) | FAILED (memory-based claim stated as fact) |
| 9 | FR §1, §3 | 347 FRs; 2,741 of 2,741 prioritised rows mapped; P0 84 FRs/485 rows, P1 185/1,522, P2 24/537, P3 32/106, P4 22/91 | FR index; CSV `fr_id` (0 missing) | CONFIRMED |
| 10 | FR §1–§2; QAS §5 | Each FR has measurable acceptance criteria for its rows | FR-003 Retry, FR-004 Integrity, FR-005 Duplicate/file-exists policy, FR-009 Resume all carry only the segmentation criteria (segment byte match, TCP count = segment count, PS-01/03/04); FR-294 (TV, updater, UIDT) carries intent-API criteria | FAILED (template criteria; see F-2) |
| 11 | PRD §2.2 U1 | Bundles 3–25 GB (barran.press); ~1.3 Mbps (Al-Ain); ~8.5 Mbps Pulse, small sample; 8 h off / 2 h on (Al Jazeera, June 2026) | team8 lines 72–76 | CONFIRMED |
| 12 | PRD U5; NFR §6 | CHI 2026 study of 20 blind TalkBack users | team8 lines 58, 190 | CONFIRMED |
| 13 | PRD U5 | Board C: innovation 49 "not found as a designed feature" | build_plan.md §1.2 line 39 | CONFIRMED |
| 14 | PRD §3 rank 6 | qBittorrent request open since 2020 | team8 line 44 (#13231) | CONFIRMED |
| 15 | PRD G7; PS-11 | Crash-free ≥ 99.5 %, ANR < 0.2 % with ≥ 200 testers at R1; ≥ 99.8 % / < 0.1 % at 1.0 | build_plan §5.3 item 6; §7.3 line 694 | CONFIRMED |
| 16 | PRD §7 R1 exit | ≥ 95 % ADM list; 10,000 cycles; 200 power cuts on 3 devices; 72 h soak Pixel/Samsung/Xiaomi | build_plan §5.3 items 1–4 | CONFIRMED (item 8, internal security review, correctly left out; not stated as left out) |
| 17 | PRD §3 rank 4 | ≤ 72 h extractor fix target | build_plan §5.6 line 591 | CONFIRMED |
| 18 | NFR-A11Y-02 | `announceForAccessibility` deprecated in Android 16 | build_plan §7.4 item 2 | CONFIRMED (build-plan level) |
| 19 | PS-21; ADR-016 | S17 pass: no MemoryLimiter kill in 1 h on a 4 GB device | build_plan §6 S17 line 639 | CONFIRMED |
| 20 | PS-12; NFR-PERF-06 | Base APK < 25 MB is a proposal | build_plan §7.3 line 695 | CONFIRMED |
| 21 | PS-19; ADR-006 | SAF ≥ 70 % of direct path [estimate] | build_plan §6 S1; DEVICE_SPIKE_REQUESTS S1 | CONFIRMED |
| 22 | Performance_Standards header, §4; FP §5.1 | No spike RESULT.md exists; no workspace measurement cited | RESULT.md files filed 10:28–10:38 | OUTDATED |
| 23 | System_Architecture AD1 | `dataSync`/`mediaProcessing` 6 h per 24 h at target 35+ | board_C V1, V2 | CONFIRMED |
| 24 | System_Architecture AD8 | Android 17 memory limiter | board_C V16 | CONFIRMED |
| 25 | System_Architecture §9.5 | Implicit URI grants removed in Android 18 | board_C V16 | CONFIRMED |
| 26 | System_Architecture AD14 | TLS 1.0/1.1 disallowed at target 35 | board_C V19 | CONFIRMED |
| 27 | System_Architecture AD3 | UIDT must declare a network constraint | board_C V10 (Team 7 omission corrected) | CONFIRMED |
| 28 | System_Architecture §9.1 | Jetpack Security deprecated in 2025, so not used | team7 line 478, tagged [K] (not re-verified) | PARTIAL (tag disclosed, but used as a design reason) |
| 29 | System_Architecture §9.1; Database_Design §4.6 | Keystore capped at 50,000 keys at target 37 | team7 line 475 [V] | CONFIRMED |
| 30 | System_Architecture §9.4; ADR-006 | 1DM offers MD5 and SHA-256; FAT32 4 GB error | onedm_android_apk.md line 2312 | CONFIRMED |
| 31 | System_Architecture §10; PEP §8 | Interim S2: 47 jobs, 1,156 SIGKILLs, 47/47 match | kill_cycles.csv campaigns s2_a–s2_d (12+12+12+11 jobs; 291+292+281+292 kills) | CONFIRMED (interim) |
| 32 | System_Architecture §10; ADR-003 header; ADR-017 header | "No RESULT.md had been filed"; S16 and X4 "no result yet", ADRs "pending" | S16/RESULT.md (INCONCLUSIVE), X4/RESULT.md (PASS 0.1 s / FAIL 1 s burst) | OUTDATED |
| 33 | ADR-002 Context | "The workspace spike resolved `okhttp-jvm` 5.3.2 from Maven (`SPIKES/_deps/pom.xml`), so the version actually exercised differs from the newest seen" | pom.xml only declares the dependency; S2/RESULT.md: Maven Central refused with HTTP 403, "No OkHttp code ran in any spike"; SUMMARY.md same | FAILED |
| 34 | ADR-002 | OkHttp Apache-2.0, no HTTP/3, README names 5.5.1 | board_C V39 | CONFIRMED |
| 35 | ADR-001 | OkHttp KMP dropped before 5.0; Room 2.8.5, DataStore 1.3.0 | team7 lines 240, 389, 390 [V] | CONFIRMED |
| 36 | ADR-004 | Negative controls: journal-ahead 6 of 7 mismatched; no-If-Range 1 of 2 | kill_cycles.csv (2/3 + 4/4; 1/2) | CONFIRMED |
| 37 | ADR-004; PEP §8 | Re-download per kill median 0.78 s, p90 1.80 s | Final S2 data: median 0.80 s, p90 1.80 s (55 jobs) | PARTIAL (interim figure superseded) |
| 38 | ADR-005 | ADM 14.0.38 uses FGS `com.dv.get.Back`, type `dataSync` | team1 A525 | CONFIRMED |
| 39 | ADR-007 | ADM ships `libjlibtorrent-1.2.19.0.so`; Flud libtorrent 1.1.13; tTorrent 1.2.17; FDM 2.x | team1 A531; torrent_apps_apk.md line 432 | CONFIRMED |
| 40 | ADR-007 | jlibtorrent MIT, 16 KB-compatible; libtorrent BSD | board_C V42, V43 | CONFIRMED |
| 41 | ADR-010 | youtubedl-android 0.18.0 added 16 KB; 0.18.1 adds QuickJS; Python 3.11.10 since 0.17.1 | team6 line 302 | CONFIRMED (source calls 0.18.1 a pre-release; ADR omits it) |
| 42 | ADR-011 | ffmpeg-kit binaries pulled April 2025, repo archived July 2026 | team6 line 20 | CONFIRMED |
| 43 | ADR-013; API §5 | aria2 RPC off by default, `token:SECRET`, 36 methods | team3 lines 144–152 | CONFIRMED |
| 44 | API header and §5.2 | aria2 notification names NOT INVESTIGATED | team3 line 153 lists the six notifications (onDownloadStart … onBtDownloadComplete), "confirmed" from the manual; API cites lines 144–154 | FAILED (understated; the data is in the cited source) |
| 45 | API §4.3 | ADM extras `ACTION_LIST_ADD`, `ACTION_LIST_PATH`, header bundle; actions START_ALL/STOP_ALL | team1 rows 186–188, A006, A007, A516, A517 | CONFIRMED |
| 46 | API §4.4 | 1DM schemes `1dmdownload://`, `idmdownload://`; extras list | onedm ODM-1325, ODM-1369, line 2312 | CONFIRMED |
| 47 | ADR-013 | FDM pairs remote control via `fdm://remote_control/?id=…&password=…` | fdm FDM-0116 | CONFIRMED |
| 48 | UI/UX §2 | 1DM+ main toolbar menu 52 items; FDM bottom bar (FDM-0022), classic drawer (FDM-0023); Turbo DM drawer (TDM-0151); Flud tabs; FDM "Self Test" not registered (FDM-0264) | onedm line 616; fdm lines 106, 107, 120; turbodm line 274; torrent_apps line 152 | CONFIRMED |
| 49 | ADR-014 | 1DM+ has no Crashlytics; diagnostics off by default | onedm line 2312 | CONFIRMED |
| 50 | SUMMARY, S2/RESULT | 1,306 kills, 1,361 runs, 55/55 SHA-256, 11 jobs of 2 GiB (220 kills), 7 jobs on changed versions, 31 crash-model jobs with 0 violations, re-download median 0.80 s / p90 1.80 s | kill_cycles.csv (recomputed; my p90 by a size/time rate approximation is 1.85 s, within method difference) | CONFIRMED |
| 51 | S2/RESULT checkpoint cost | Medians 277.6 (none), 311.7 (2 s), 352.1 (500 ms), 346.7 (100 ms) MB/s | checkpoint_cost.csv (recomputed) | CONFIRMED |
| 52 | SUMMARY, S16/RESULT | 57/57 match; dynamic-8 V 7.15 s vs fixed-8 26.44 s; +1.2 % / +6.5 % on uniform links; HTTP/2 shared client 1 TCP connection 3.85 MB/s; per-segment client 5 connections 13.08 MB/s; HTTP/1.1 connection counts equal configured count in every run; SOCKS T1 bypass | s16_runs.csv, socks_results.csv (recomputed) | CONFIRMED |
| 53 | SUMMARY, X4/RESULT | Global 40.00 ± 0.02 MB/s; shares 18.31 / 9.70 / 11.99; 1 s burst D1 27.35 MB/s (9.4 % over cap) | htb_per_second.csv (recomputed) | CONFIRMED |
| 54 | SUMMARY, X2/RESULT | WAL FULL 8 × 32: p95 0.532 ms, 12,328 B per checkpoint; rollback 1.473 ms, 32,768 B | journal_cost.csv | CONFIRMED |
| 55 | SUMMARY, X3/RESULT | 4 GiB sparse 0.001 s, fallocate 0.009 s, zero-fill 6.195 s; extents 18/35–30/65–49 sparse vs 18 allocated | prealloc.csv | CONFIRMED |
| 56 | SUMMARY, X6/RESULT | Medians 12.824 / 6.890 / 6.290 s; byte split 25/8/67 % (adaptive), 32/21/47 % (round-robin) | mirror_runs.csv, mirror_bytes_split.txt (recomputed) | PARTIAL (numbers correct; CSV `args` column lists only two mirror URLs, mirror A is missing, see F-20) |
| 57 | QAS §3 | R2–R5 gates are "their build plan exit criteria (§5.4–§5.7)" | build_plan §5.4 line 560 includes "first real sale with a licence key" and an external penetration test; §5.6 includes a sandbox-escape test | FAILED (imports out-of-scope criteria, see F-9) |
| 58 | PRD §1; NFR-COMP-06 | Direct APK distribution listed among "working decisions in force (D-076)" | D-076 (a) does not name the channel; D-012: direct APK is the initial working assumption, strategy not finalised before Phase 7 | PARTIAL |

**Totals:** 58 claims checked. 46 CONFIRMED, 6 FAILED (#7, #8, #10, #33, #44, #57), 2 OUTDATED (#22, #32), 4 PARTIAL (#28, #37, #56, #58).

## 3. Findings

Severity: **HIGH** = must be corrected before the gate can pass; **MEDIUM** = must be corrected or explicitly accepted by the Board with a reason; **LOW** = correct when convenient.

### HIGH

**F-1. The prioritisation no longer matches the baseline it claims to cover.** `Feature_Prioritization.csv` (10:09) and `.md` §header, PRD §1, FR header. `/home/claude/out/baseline_master.csv` was rewritten at 10:39 and now has 2,727 rows. 24 baseline rows have no priority and no FR (23 T1, plus T0 row **C-0256 "Separate torrent folder"**, which by rule 2 must be P0). 8 FP rows point at IDs that no longer exist (A-0358 P0, B-0027, B-0102, TDM-0049, TDM-0054, TDM-0055, FDM-0172, FDM-0233; the baseline now keeps A-0498, C-0256, C-0267 as survivors). 6 tiers differ (A-0323, R-0013, B-0457, B-0461, C-0429 now T2; C-0431 now T3). The §27 exit "every feature has ID and priority" therefore fails against the current baseline. *Correction:* freeze the baseline (file hash and row count in the header), regenerate the CSV, `fr_id` mapping and all counts from it, and re-run the T0 rule.

**F-2. Acceptance criteria are category templates, not criteria for the features.** Functional_Requirements.md §6. Every A1 FR repeats the same three criteria (segment byte match at 1/4/16/32 segments; TCP connections = segment count; PS-01/03/04): FR-003 Retry, FR-004 Integrity (hash rows), FR-005 (duplicate-link and file-exists policy) and FR-009 (resume, conditional GET, session restore) are never tested on their own behaviour. FR-294 (Android TV, in-app updater, UIDT stop reasons) carries an intent-API criterion. The 41 B2 FRs share three identical criteria. Research_Standards §18: "Every feature must have explicit acceptance criteria … before the Phase 8 gate." *Correction:* write per-subcategory criteria that test the listed rows (at minimum for all 84 P0 FRs), and split FRs that mix unrelated rows.

**F-3. No test cases exist.** FR header, FP §7, QAS §5. Stated openly, but §18 and §27 require tests before the Phase 8 gate; Phase 10 is not the place the standard allows. *Correction:* write `Test_Case_Inventory_staging.csv` at least for P0 FRs and every NFR-SAF item, or record the condition as unmet and ask the sponsor to accept the gap (rule 10 of §1: no silent relaxation).

**F-4. Phase 9 documents were not reconciled with the spike results filed after them; one ADR ignores a FAIL, others ignore INCONCLUSIVE verdicts and exposed defects.** System_Architecture §10 itself says affected ADRs "must be re-read" when RESULT.md files are filed; that has not happened.
- ADR-017 (status "pending X4") does not set a burst size; X4 **FAILED at a 1 s burst** (one download 9.4 % over its cap) and passed only at about 0.1 s per node.
- ADR-002 and ADR-003 still say "pending S16"; S16 is **INCONCLUSIVE** (OkHttp untested). ADR-003 Consequences say "Downloads from HTTP/2-only origins run single-connection", while S16 shows one client per segment gives N real connections to an HTTP/2 server (5 connections, 13.08 MB/s vs 3.85 MB/s) and recommends that route.
- API_Specifications §2.1 defines `STALL` as "no bytes within watchdog interval", the silence-only watchdog that S2 defect 3 shows is defeated by slow-loris; SUMMARY asks for a minimum-speed watchdog.
- System_Architecture §8.2 step 11 maps any 200 on `If-Range` to "resource changed"; X5 shows a captive-portal 200 must be classified **before** validator logic.
- ADR-004, Database_Design §7.1 and PEP §8 still cite interim S2 data (47 jobs, 0.78 s) and do not record that S2 is INCONCLUSIVE pending power cuts; ADR-006 does not record X3 as INCONCLUSIVE for phones. S2 defects 1 (thread interrupt closes `FileChannel`), 2 (length-change livelock) and 5 (probe buffers body) have no home in the architecture.
- Performance_Standards §4 and FP §5.1 still say no result exists.
*Correction:* re-read each ADR against its RESULT.md, record the verdict in the ADR status line, and carry each SUMMARY defect into an ADR or the engine requirements.

**F-5. ADR-002 states that OkHttp 5.3.2 was exercised in the workspace. It was not.** ADR-002 Context. `SPIKES/_deps/pom.xml` only declares the dependency; S2/RESULT.md and SUMMARY.md say Maven Central was refused (HTTP 403) and "No OkHttp code ran in any spike". This is a claimed test that did not happen (§1 rule 3) and it sits in the evidence for the main transport decision. *Correction:* delete the sentence; state that OkHttp behaviour (connection count per segment, SOCKS5 auth, proxy bypass) is untested and that ADR-002 rests on documentation only until the S16 device request runs.

**F-6. The architecture is not traced to the requirements, and at least one R1 requirement has no home and conflicts with the design.** System_Architecture header: "Phase 8 requirement IDs are therefore not yet referenced". No FR/NFR-to-module table exists. Examples:
- FR-318 / N-004 "Self-healing block ledger" (P3, **R1**) requires a checksum per block in a durable journal; Database_Design §4.4 folds the journal into `segment` offsets with no block hashes and no table for them.
- FP §5.2 says byte accounting "must be exact in R1"; NFR-DATA-03 and PS-15 measure it; Database_Design §7 aggregates the `data_ledger` in memory and flushes once per minute, so a kill loses up to a minute of accounting.
- R5 items (commit card N-013 tariff/price, bundle ledger N-015 price and voucher, provenance N-061, offline sharing N-028, genuine-copy N-111) have no entity or module.
*Correction:* add a trace table (FR/NFR → module, entity, ADR); design N-004 or move it out of R1 with a reason; make the ledger crash-consistent with the checkpoint tick; mark R5 items "architecture deferred" explicitly.

### MEDIUM

**F-7. Phase entry conditions not met.** §27: Phase 8 needs Phase 7; Phase 9 needs Phase 8. `05_RED_TEAM`, `06_INNOVATION`, `07_FEASIBILITY` are empty; Phase 9 files (10:05–10:14) were written before or alongside Phase 8 files (10:09–10:17). The documents disclose this, and D-075 (an author's call taken overnight, awaiting the sponsor's review) is the basis. *Correction:* each status line should state "entry condition not met (D-075, pending sponsor review)"; neither gate can be closed before the sponsor rules on D-075.

**F-8. Security content beyond the six §24 items was restored from sections the sponsor had removed.** System_Architecture inputs cite `/home/claude/research/build_plan.md` §7.5 (Security Review Checklist, a threat-model table) and §9.3, both removed from the out/ copy at the client's request (HANDOFF.md: "skip the security and payment"). Items that fall in the §25 DEFERRED list: Safe Browsing on (malicious-URL protection, ADR-008); a plug-in sandbox with broker (sandboxing, ADR-012), while FP defers B-0671 "Sandboxed plugin marketplace"; signed plug-in repository and update chain (supply-chain security, ADR-012, ADR-015); intent-spoofing controls; fuzzing of exported components (NFR-SAF-04). Some are product behaviour that the build needs, but restoring them is not the author's call. *Correction:* map each security control to one of the six §24 items or list it in `Author_Decisions_for_Approval.md` for a sponsor ruling.

**F-9. Release gates import a payment criterion and security tests.** QAS §3 "R2–R5: their build plan exit criteria (§5.4–§5.7)". Build plan §5.4 includes "first real sale with a licence key" (payment, OUT OF CURRENT SCOPE) and an external penetration test; §5.6 includes a sandbox-escape test (DEFERRED). PRD §7 lists the R2/R4 exits without them but does not say they were removed. *Correction:* list each release's exit criteria explicitly and note the excluded build-plan items and why.

**F-10. Payment and anti-feature rows handled inconsistently.** FP CSV. A-0407 "Paid add-ons bundle (anti-feature)" is P4 IN SCOPE, while the equivalent A-0379 "Free-tier speed cap (anti-feature)" is EXCLUDED. ADM-0492 "About, help and purchase" is P0 with scope "privacy / basic data protection" (FP §4.3 lists it among privacy rows); its purchase part is a payment item and it is not a privacy row. *Correction:* exclude A-0407; split or annotate ADM-0492 (help/about P0; purchase OUT OF CURRENT SCOPE).

**F-11. Resume after process death is placed in R2, contradicting R1 scope.** FR-009 (P1, R2) holds A-0048 "Auto-resume after process death / crash", A-0049 "Resume after shutdown or power failure with frequent checkpoints", A-0050 "Control-file auto-save interval". PRD principle 1, G1, NFR-REL-01/02 and the R1 exit (10,000 kill/resume cycles, 200 power cuts) require them in R1. The rule "T1 → P1" produced this, and §3's promotion list missed it. *Correction:* promote these rows to P0/R1 with the reason, or explain why R1 meets G1 without them.

**F-12. The spikes go beyond the letter of the coding exception, whose scope is itself awaiting the sponsor.** D-076 (c): throwaway spikes "from the build plan that can run without an Android device (JVM only)"; the decision log says the scope of (c) is PM-1's reading, for sponsor review. X2 and X3 are Python benchmarks; S2 and S16 use Python harnesses and a Python HTTP/2 server; X2–X6 are not build-plan spike IDs. DEVICE_SPIKE_REQUESTS asks the sponsor to run "test builds" (S1, S3, S4) and "the spike engine (ported)" on Android (S2), i.e. Android code that nobody is authorised to write before Phase 11. *Correction:* disclose this in SUMMARY.md and the decision log; ask the sponsor to rule on (c); reword device requests so they do not presuppose unauthorised builds.

**F-13. Phase 9 exit not met for every major decision.** System_Architecture §11 lists only 17 ADRs and names missing ones. Two are major for R1: the ad-block engine (B-0223 and ADM-0396 are P0/R1) and the HTTP proxy/SOCKS stack (S16 showed a silent proxy bypass; ADR-002 leaves SOCKS5 auth UNKNOWN). Archive library (R3), FTP/SFTP/SMB libraries and DI are also open. *Correction:* add ADRs for ad-block engine and proxy stack before the gate; schedule the rest.

**F-14. Memory-based claims carried as facts.** PRD §6 non-goals: Android Auto "not an allowed category", traced to baseline C-0466 "(Team 7, recalled)" and team7 [K]; FP §4.2 repeats it (its row text is also truncated mid-sentence). System_Architecture §9.1 uses "Jetpack Security deprecated in 2025" [K] as a design reason. *Correction:* mark both UNVERIFIED (§1 rule 2) or verify from the primary source.

### LOW

**F-15. Distribution channel presented as a decision.** PRD §1 lists "direct APK distribution (D-012)" under "working decisions in force (D-076)"; NFR-COMP-06 makes it a requirement. D-012 makes direct APK the initial working assumption, with the strategy not finalised before Phase 7. *Correction:* label it "working assumption (D-012), channel strategy open until Phase 7".

**F-16. Credential backup rule differs across documents.** NFR-SAF-01 allows secrets in a user-encrypted backup; UI S-14 offers encrypted import/export; System_Architecture §9.1 and Database_Design §4.6 exclude credentials from all backups. *Correction:* pick one rule.

**F-17. API gaps.** PRD R2 promises webhooks; API §5.4 names webhooks in its title but specifies no outgoing call, event set or retry. Notification names are marked NOT INVESTIGATED although team3 line 153 lists them (claim #44).

**F-18. Two performance numbering schemes without a crosswalk.** Performance_Standards uses PS-01…PS-24; Performance_Engineering_Plan uses PB1…PB21 with some different values (PB16 < 500 ms and PB17 < 1.5 s have no PS counterpart; PS-17 "none given"). *Correction:* map PB to PS or retire one scheme.

**F-19. 31 FRs span more than one release** (e.g. FR-294 R1 and R4), so "accepted at release" is ambiguous. *Correction:* split by release.

**F-20. Spike records.** X6 `mirror_runs.csv` `args` column lists only two mirror URLs (ports 18162, 18161); mirror A (18160), listed first in the RESULT, is missing, so the CSV alone does not document the setup. SUMMARY S16 row sets 3.85 MB/s (Python h2 server, 4 MB/s cap per connection) against 15.09 MB/s (Java HTTP/1.1 server): different servers, and it omits the 13.08 MB/s per-segment HTTP/2 result.

**F-21. Chief Architect §24 check (BD-06) not done; the six owner reports do not exist.** Disclosed in NFR §12. Phase 8 exit requires only the section, which exists; the check belongs to the Phase 7 gate, which has not run.

## 4. Scope and sponsor-approval checks

| Check | Result |
|---|---|
| Payment items in scope | No payment feature is scheduled for a release. Exceptions: A-0407 at P4 and the purchase part of ADM-0492 at P0 (F-10); a payment exit criterion enters through QAS §3 (F-9). DEVICE_SPIKE_REQUESTS S13 mentions the sponsor's USD 25 developer-registration fee: a sponsor action, not a payment feature |
| Security limited to the six §24 items | NFR §12 is limited to the six. The architecture and ADRs go beyond them (F-8); QAS §3 imports security tests (F-9) |
| No code or pseudocode in documents | None found (scan for code fences, declarations, SQL, manifest XML; manual reading). Spike code exists under `SPIKES/` under D-076 (c), with the limits noted in F-12 |
| Sponsor approval misstated | None found. Every document marks itself DRAFT, not reviewed; System_Architecture W5 states "nothing here is sponsor-approved"; D-076 is described as a sponsor instruction applied by PM-1; D-075 is cited as the fast-track basis without claiming approval. Minor overstatement of the distribution channel (F-15) |

## 5. Phase exit conditions (Research_Standards §27)

### Phase 8 — Product Requirements

| Condition | State found |
|---|---|
| Entry: Phase 7 complete | Not met (F-7) |
| Every feature has an ID | Met for the 10:09 baseline snapshot; not met for the current baseline (F-1) |
| Every feature has a priority | Same as above (F-1); T0 rule broken for C-0256 by drift; R1 scope contradiction (F-11) |
| Every feature has acceptance criteria | Not met in substance: template criteria (F-2) |
| Every feature has tests | Not met (F-3) |
| Essential safety section in the NFRs | Met (NFR §12, six items with measurable acceptance); owner research absent (F-21) |
| Independent review (§15) | This report |

### Phase 9 — Complete System Architecture

| Condition | State found |
|---|---|
| Entry: Phase 8 accepted | Not met (Phase 8 recommended for rejection; F-7) |
| Alternatives, trade-offs and risks for every major decision | Met for the 17 ADRs written (each has 3–5 options, consequences, risks, evidence). Not met for the ad-block engine and the proxy stack (F-13). ADR evidence is stale or wrong in places (F-4, F-5) |
| Requirements have an architectural home (consistency check of this review) | Not shown: no trace table; N-004 conflict; ledger exactness conflict (F-6) |

## 6. Recommendations (reviewer's recommendation only; the Board and then the sponsor decide)

| Phase | Recommendation | Conditions / reasons |
|---|---|---|
| **Phase 8** | **REJECTED — FURTHER WORK REQUIRED** | Two §27 exit conditions fail (tests; acceptance criteria in substance), and the ID/priority condition fails against the current baseline. Required before resubmission: F-1, F-2, F-3, F-11; also F-9, F-10, F-14. The work is otherwise careful: counts reproduce exactly, exclusions carry reasons, and limits are disclosed |
| **Phase 9** | **ACCEPTED WITH CONDITIONS** | Not effective before Phase 8 is accepted and the sponsor rules on D-075. Conditions: correct F-5 (false OkHttp claim); reconcile all ADRs with the filed spike results, including the X4 FAIL and the S16 INCONCLUSIVE verdicts (F-4); add the requirement-to-architecture trace and resolve N-004 and ledger exactness (F-6); add ADRs for the ad-block engine and the proxy stack (F-13); put the security items beyond §24 to the sponsor (F-8). The 17 ADRs are otherwise well formed, source-cited and honest about UNKNOWNs |

**Spikes.** All recomputed headline numbers match their CSVs (claims 50–56). Verdicts are stated with fitting caution (S2 and S16 INCONCLUSIVE, X3 INCONCLUSIVE for phones, X4 FAIL at 1 s burst). The record issues are minor (F-20). The scope question (F-12) is for the sponsor.

## 7. Agent evaluation

Not given here. Under Research_Standards §26 the evaluator of each author is the owner named in `Agent_Assignments.md`, not IR-02. The findings above are the evidence the evaluators can use.
