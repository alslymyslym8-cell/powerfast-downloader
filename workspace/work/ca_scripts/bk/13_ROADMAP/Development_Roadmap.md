# Development Roadmap — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD (Deliverables_Map.md item 20), with CQO for gates |
| Date | 2026-11-18 |
| Status | DRAFT — Final-check sync (2026-11-18, NF-1, wording and references only) and NF-2: exit-check test row re-synced; Release_Strategy §2.2 tamper-monitoring row removed (see Correction log). Before that: revised after re-review (correction round 2), RD, 2026-11-18 (all Phase 10 findings of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; see the Correction log at the end). Earlier: aligned after correction round 1. Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15); this round has not been re-reviewed. Nothing here is sponsor-approved. **Entry condition not met:** Phase 9 is not accepted (re-review recommendation: accepted with conditions; the Board and the sponsor have not decided) and D-075 is pending the sponsor's review. Overnight decisions OD-1…OD-8 cited here are approved by sponsor ruling D-078 |
| Inputs used | `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (2,847 rows; row counts in this file recomputed with Python, `python3 -I`, read-only, 2026-11-18 correction round 2) and `.md`, `PRD.md`, `Functional_Requirements.md` (FR-001…FR-381), `Non_Functional_Requirements.md`, `Performance_Standards.md`; `11_UI_UX/UI_UX_Specification.md`; `12_TESTING/Quality_Acceptance_Standards.md`; `09_SYSTEM_ARCHITECTURE/` (System_Architecture incl. §9.7 removal list and §13.1 FR trace, 19 ADRs ADR-001…ADR-019, Database_Design, API_Specifications, Performance_Engineering_Plan); `PROJECT_CONTROL/Overnight_Open_Decisions.md` (OD-1…OD-8); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; `/home/claude/project/SPIKES/SUMMARY.md`, each `RESULT.md`, `DEVICE_SPIKE_REQUESTS.md`; `/home/claude/out/build_plan.md` (cited "BP §n"; payment- and security-stripped copy) §5, §6, §12; `/home/claude/out/baseline_master.csv` (found_in column, for the R2 split); Decision_Log D-073 to D-076; Research_Standards §12, §17, §24, §25, §27; companion files `Dependency_Map.md`, `Release_Strategy.md`, `Maintenance_Strategy.md`, `../12_TESTING/Testing_QA_Plan.md` |
| Not available | Phase 2 deliverables, Phase 5 Red Team and Risk Register, Phase 6 innovation proposal, Phase 7 feasibility (legal, distribution, implementation-class confirmation). Their teams were stopped at 10:16 (AUTONOMOUS_PLAN.md log); nothing here is taken from them and nothing is invented in their place |
| Limits | Durations are the build plan's labelled estimates, reused with their stated assumptions; no new duration is created here. No calendar date is given. No measurement of team productivity exists (BP §5, "assumptions"). Release contents are Phase 8's, which ran without Phases 5–7 |

## ملخص عربي

هذه خارطة تطوير وحدة التنزيل من الآن حتى الإصدار الخامس. قبل أي برمجة: موافقة المرحلة 11، ثم «R0» (تجميد اسم الحزمة، مفتاح التوقيع، التسجيل لدى Google، رأي المحامي، جرد ADM على جهاز حقيقي، واختبارات الأجهزة التي تغيّر المعمارية: قطع الكهرباء S2، وسلوك الخلفية S6، والكتابة على بطاقة SD عبر SAF S1). الإصدار الأول R1 يعادل ADM (498 صفاً: 491 من أولوية P0 و 7 ابتكارات). الإصدار الثاني ضخم (1,399 صفاً، منها 371 صف متصفح، 301 منها مقروءة من نسخة 1DM+ معاد تغليفها)، فقسمناه إلى R2a (المحرك والشبكة والتورنت والطوابير والالتقاط والوسائط والتخزين: 691 صفاً) و R2b (المتصفح والواجهة والمظهر: 708 صفوف)، مع شرط دخول لـ R2b: إعادة التحقق من صفوف 1DM+ على التطبيق الأصلي. لكل إصدار شروط دخول وخروج قابلة للقياس. المدد كلها تقديرات من خطة البناء (90–116 أسبوعاً لمطوّر منفرد مع وكلاء AI، أو 52–66 أسبوعاً لفريق من أربعة، بهامش ±30%) ولا نضيف أي مدة من عندنا، ولا تاريخاً تقويمياً؛ وهي تقديرات غير مقيسة وُضعت لنطاق خطة البناء لا لنطاق المرحلة 8 الحالي. حذفنا في جولة التصحيح الثانية العمل الأمني الذي استبعده صاحب المشروع (اختبار fuzzing، ملف التحديث الموقَّع بمفتاح offline والمفاتيح المثبتة، التوقيع الإضافي للإضافات والحزم)، وأضفنا ADR-018 و ADR-019 إلى خريطة الاعتمادات. القرارات الليلية OD-1…OD-8 مؤقتة بانتظار صاحب المشروع. في آخر الوثيقة: فحص الخروج من المرحلة 10 (النتيجة: الشرط الأول متحقق جزئياً فقط) وسجل التصحيح.

## 1. Two kinds of phase

Research phases (0–11) and build releases (R0–R5) are different things. "R" is used for build releases so they are not confused with research phases (Feature_Prioritization.md §1, release legend).

| Step | What it is | State on 2026-11-18 | Source |
|---|---|---|---|
| Research Phase 10 (this phase) | Roadmap, dependency map, test plan, test cases, release and maintenance strategy for the download module | Draft, fast track | D-075 |
| Research Phase 11 | Final Board approval, then the sponsor's decision. No product coding before it | Not started | Research_Standards §27 |
| Re-run of Phases 5–10 on the full baseline | Required by D-075 after the other waves; Phases 2, 5, 6, 7 of Wave 1 also still owe their deliverables | Not started | D-075; AUTONOMOUS_PLAN.md log 10:16 |
| R0 | Foundations: sponsor actions, device spikes, ADM inventory, engineering base | Not started; JVM spikes S2, S16, X2–X6 done on a server (throwaway, D-076 (c)) | BP §5.2; SPIKES/SUMMARY.md |
| R1 … R5 | Build releases | Not started | BP §5.3–§5.7; Feature_Prioritization.md §2.2 |

## 2. Release overview

Row counts are from `Feature_Prioritization.csv` (2,847 rows: 2,756 prioritised, 91 not scheduled), recomputed with Python in correction round 2. FR counts are the number of distinct `fr_id` values with rows in that release. Every FR now has exactly one release (0 FRs span releases; FR-349…FR-381 were split off in Phase 8 correction round 1).

| Release | Purpose | Rows | FRs | Main content | Source |
|---|---|---|---|---|---|
| R0 Foundations | Decisions, device spikes, ADM device inventory and baseline, engineering base | 0 features | — | SP-1…SP-11 of Dependency_Map §6; spikes S1–S20; S18 measurements; CI, licence scan, 16 KB check, product fault-injection server | BP §5.2, §12; PRD §7 |
| R1 MVP — ADM parity core | Replace ADM for a Yemeni user from day one, without ads, more reliable | 498 (491 P0 + 7 P3 principle innovations) | 92 | Segmented HTTP engine with verified resume and journal; retry, stall watchdog, checksum; HTTP(S) headers/cookies/auth; Wi-Fi-only, metered rules, speed limits, basic proxy; one queue; share/VIEW capture and intent API; built-in browser with sniffer and hosts-list ad blocking (ADR-018; split of B-0223 by OD-6, approved by sponsor ruling D-078); HLS/DASH merge, DRM refusal; basic torrent; scheduling; Arabic/English UI, TalkBack, RTL; notifications, widget, tile; self-updater (TLS, SHA-256 match, Android's own signer rule: OD-4, approved by sponsor ruling D-078) | PRD §7; BP §5.3 |
| R2a Android parity — engine and data | Engine, network, protocols, torrent, queues, capture, media, post-processing, scheduling, storage, privacy, diagnostics | 691 (690 P1 + N-007); 686 (685 P1 + N-007) after the circumvention correction of 2026-11-18 | 99 | Categories A1–A6, B1, B3, B5, B6, C4, C6, C7, content detection; FR-333 (N-007) | §3 of this document |
| R2b Android parity — browser and interface | Built-in browser, site capture, list UI, notifications, appearance, settings, platform integration | 708 (707 P1 + N-002) | 71 | Categories B2, B4, C1, C2, C3, C5, C8, C9; FR-332 (N-002) | §3 |
| R3 Desktop parity | What transfers from IDM, JDownloader, aria2 and torrent clients | 488 (427 P2 + 61 P1); 485 (424 P2 + 61 P1) after the circumvention correction | 37 | Named queues, site grabber, link-grabber rules, safe archive extraction, Metalink and mirrors, SFTP/SMB/WebDAV, aria2-compatible RPC and web UI, RSS rules, large screens | PRD §7; BP §5.5 |
| R4 Universal sources and plug-ins | One app for everything through a plug-in system | 184 (116 P2 + 67 P1 + 1 P0, C-0463 Android TV, FR-373); 165 (97 P2 + 67 P1 + 1 P0) after the circumvention correction, with 12 R4 rows held for legal review | 29 | Extractor Pack (no challenge solver, no PO tokens), plug-in SDK, debrid (after lawyer review; never hoster-link unlocking) and hosters (the user's own accounts), cloud drives, Usenet/ed2k/IPFS, gallery and e-book capture, TV interface | PRD §7; BP §5.6 |
| R5 Signature innovations | Data economy, offline sharing, usability | 29 P3 | 19 | Commit card, spend history, ledger, planners, visit mode, offline sharing, sneakernet, phone-to-phone update, provenance, decision trace | PRD §7; BP §5.7 |
| R5+ | P3 innovations after R5 | 68 P3 | 12 | To be placed after R5 measurements | Feature_Prioritization.md §2.2 |
| Unscheduled | P4 experimental | 90 | 22 | Revisit after Phase 7 feasibility | Feature_Prioritization.md §1 rule 9 |
| Not scheduled | Out of scope (45), deferred (17), blocked (20), excluded (8 non-goal + 1 infeasible) | 91 | — | Kept on record; never built in this roadmap | Feature_Prioritization.md §4 |

Check: 498 + 691 + 708 + 488 + 184 + 29 + 68 + 90 = 2,756 prioritised rows; + 91 not scheduled = 2,847. Every baseline row (2,727) now has a priority or a listed scope status (Phase 8 correction round 1; re-review F-1), so the former open node ON-13 is closed and removed.

## 3. Splitting the overloaded R2

### 3.1 The problem

Phase 8 put 1,399 rows in R2 (after its correction round 1) and asked Phase 10 to split it (Feature_Prioritization.md §2.2 "Finding"). Counted again from the CSV with Python (correction round 2):

| Fact | Value | Source |
|---|---|---|
| R2 rows | 1,399 (1,397 P1 + N-002 + N-007) | Feature_Prioritization.csv |
| R2 rows in category B2 Built-in browser | 371 | same |
| of which carry ODM- IDs (read from the 1DM+ 20.0 APK, a third-party repackaged copy) | 301 | same; `onedm_android_apk.md` |
| of which are B-/TDM-/FDM- rows whose `found_in` names 1DM | 56 | `/home/claude/out/baseline_master.csv` column `found_in` |
| of which do not name 1DM | 14 | same |
| All R2 rows with ODM- IDs (all categories) | 759 | Feature_Prioritization.csv |
| Phase 8's earlier wording "368 of them are 1DM+ 20.0 built-in-browser settings" | counted the whole B2 group; by ID, 301 are 1DM+ APK rows | this check |

The risk is not only size. The 1DM+ rows come from a third-party repackaged APK, so some P1 rows may not exist in the genuine app (PRD §10). Phase 8 itself recommended a split "R2a engine, network, torrent and queues; R2b browser and appearance parity" (Feature_Prioritization.md §2.2).

### 3.2 The split

Rule: whole categories move together, so no FR is split between R2a and R2b (checked: 0 FRs span both). The browser-dependent categories go to R2b; everything that changes download outcomes goes to R2a.

| | R2a — engine and data parity | R2b — browser and interface parity |
|---|---|---|
| Categories | A1 engine (85), A2 protocols (13), A3 network (59), A4 torrent (76), A5 remote (1), A6 queues (27), B1 link capture (101), B3 media (70), B5 post-processing (48), B6 scheduling (23), C4 files and storage (63), C6 privacy (40), C7 statistics and diagnostics (81), content detection (3), N-007 voucher and captive-network guard (1) | B2 browser (371), B4 site capture (22), C1 list UI (110), C2 notifications and widgets (46), C3 appearance (63), C5 settings (53), C8 platform integration (37), C9 distribution (5), N-002 link re-capture (1) |
| Rows | 691 | 708 |
| FRs | 99 | 71 |
| Rows with ODM- IDs | 271 | 488 |
| Rows with evidence "likely" or "unverified" | 39 | 26 |
| Rows whose dependency string names S5 | 70 (all B3, for DRM detection, not the browser) | 393 |
| Main spikes gating it | S1, S19, S16, X4, S2, S3, S10, S20, S6–S8; S4/S11/S12 for B3 rows that need the pack | S5, S9, S6, S8 |
| Why this order | Its rows extend R1's engine, journal, queue and storage; it carries the data-cost rules users depend on (Team 8 needs 5, 6, 9 via Feature_Prioritization.md §3) | Its rows extend R1's browser and UI; N-002 needs R2a's FR-305 (HTML-instead-of-file) (Feature_Prioritization.md §5.2) |
| Order | First | Second; may run in parallel with R2a for a team of four once R2a's FR-305 is done |

Counts by category are from Feature_Prioritization.csv; the split rule is RD's (this phase), following Phase 8's suggestion.

Follow-up for the Phase 8 re-run (Dependency_Map §8.1): 70 B3 rows in R2a carry the Extractor Pack dependency string although the pack ships in R4, so each must be checked before the R2a scope freeze. (The former second follow-up, 16 unprioritised rows, is closed: Phase 8 now prioritises every baseline row.)

## 4. Gates: entry and exit criteria per release

Rules for every gate: the Board marks the gate (APPROVED, APPROVED WITH CONDITIONS, REJECTED); the sponsor decides (D-007, Research_Standards §27). A release ships with 0 open blockers and 0 open critical defects (Quality_Acceptance_Standards §1). Every result needs a stored record (Quality_Acceptance_Standards §4). Test-level entry and exit criteria are in `../12_TESTING/Testing_QA_Plan.md` §7.

Items removed from the build plan's exit criteria, with the reason:

| Build-plan criterion | Release | Treatment | Reason |
|---|---|---|---|
| "Internal security review against the §7.5 list, no critical item open" | R1 (BP §5.3 exit 8) | Replaced by: every NFR-SAF-01…06 acceptance test for the release's scope passes, checked by the Chief Architect (BD-06) | Dedicated security research DEFERRED (Directive Part 6; Research_Standards §25); the six §24 considerations stay (§24) |
| "External penetration test of WebView, intents and file handling, no critical item" | R2 (BP §5.4) | Not a gate. Kept only the §24 checks: WebView file/content access off and mixed content blocked (NFR-SAF-02), manifest review and scripted intent tests of exported components (NFR-SAF-04, TC-01083), safe-extraction suite (NFR-SAF-06). Fuzzing removed (correction round 2) | Security review and security testing DEFERRED (§25); System_Architecture §9.7 |
| "First real sale with a licence key" | R2 (BP §5.4) | Removed | Payment OUT OF CURRENT SCOPE (Directive Part 6; D-040) |
| "Sandbox escape test with no success" | R4 (BP §5.6) | Not a gate; the plug-in sandbox structure (ADR-012) is tested for function only | Sandboxing is listed as deferred security research (§25) |
| Signed update manifest with offline key and pinned keys; signed plug-in repository; signed pack/rule manifests | R1, R4 (BP §3.12, §9.1; full build plan §9.3) | Not built and not tested. Update checks are TLS, SHA-256 match and Android's own signer rule only | Supply-chain security DEFERRED (§25); System_Architecture §9.7 items 4–6; OD-4 (approved by sponsor ruling D-078) |

### 4.1 R0 Foundations

| Entry | Exit (all required) | Source |
|---|---|---|
| Phase 11 approval by the sponsor (SP-1) | 1. A written verdict for every spike S1–S20 (S14 defined or struck); S12 and S13 have a verdict or an active fallback (BP §12 C) | BP §5.2 exit 1; §12 C |
| | 2. Signed ADM parity list from the ADM 14.0.x device inventory, with the yes/no answers BP §5.2 lists (proxy, retry, timeout, buffer, torrent settings, checksum algorithms, backup format) | BP §5.2 exit 2; SP-9 |
| | 3. Client decisions signed and the lawyer's written opinion on strategy (b) (SP-5) | BP §5.2 exit 3; D-076 |
| | 4. Package names frozen; signing keys generated and backed up in two places, recovery tested once; registration attempted with its result documented (S13) | BP §5.2 exit 4; §9.1; D-076 |
| | 5. Prototype: a segmented download resumes after kill -9 on three storage back-ends | BP §5.2 exit 5 |
| | 6. PS thresholds fixed from S18 and written into Performance_Standards (rule 5) | Performance_Standards §1 rule 5 |
| | 7. ADR-002…ADR-008 re-read against the verdicts; each accepted or reopened | System_Architecture §10 |
| | 8. Engineering base: module-graph check, CI with licence scan, SBOM, 16 KB alignment, product fault-injection server, reference devices and media | BP §12 E |
| | 9. Sponsor answers Q1 (numerals), Q2 (help bundling), Q3 (device models), Q7 (Huawei) received or recorded as absent | PRD §9 |

### 4.2 R1 MVP — ADM parity core

| Entry | Exit (all required) | Source |
|---|---|---|
| R0 exit met | 1. ≥ 95% of the signed ADM parity list passes; the rest is in the exceptions register with a reason | BP §5.3 exit 1; G8 |
| The 23 P0 rows with evidence "likely" or "unverified" re-checked or closed | 2. 10,000 random kill/resume cycles: 100% byte match (PS-06) | BP §5.3 exit 2; NFR-REL-01 |
| S11 and S15 verdicts before the media merge and updater features are accepted; S16 device part (OkHttp proxy path, ADR-019) before FR-032 is accepted | 3. 200 power cuts on 3 devices: 0 silently corrupted files | BP §5.3 exit 3; NFR-REL-01 |
| | 4. 72-hour soak on Pixel, Samsung, Xiaomi (and Huawei if Q7 confirms): no lost download; every kill detected and explained | BP §5.3 exit 4; NFR-REL-09 |
| | 5. Manual Arabic and English TalkBack pass on every screen: 0 blocking issues; 0 first-class RTL defects | BP §5.3 exit 5; NFR-A11Y-07; NFR-RTL-01 |
| | 6. Beta with ≥ 200 testers: crash-free ≥ 99.5%, ANR < 0.2% (build-plan proposal, PS-11) | BP §5.3 exit 6 |
| | 7. Base APK per ABI within the target fixed in R0 (build-plan proposal < 25 MB, PS-12) | BP §5.3 exit 7 |
| | 8. NFR-SAF-01…05 acceptance passes for R1 scope (replaces BP exit 8, see the table above) | NFR §12; §24 |
| | 9. Quality standards 1–13 for R1 scope; every P0/P1 test case of R1 FRs designed (no placeholder, Testing_QA_Plan §9.2 W7) and executed with a record; spike-defect tests TC-00602…TC-00608 green; RT-1 proxy conformance green for every R1 transport (ADR-019: proxy honoured or request refused) | Quality_Acceptance_Standards §2–§3; PEP §9; Test_Case_Inventory_staging.csv |
| | 10. PS thresholds met on the reference devices; 0 bytes on a forbidden network (PS-15 b) | Performance_Standards; NFR-DATA-01 |

### 4.3 R2a Android parity — engine and data

| Entry | Exit (all required) | Source |
|---|---|---|
| R1 shipped | 1. ≥ 90% of the R2a share of the unified Android list passes (BP's ≥ 90% applies to R2 as a whole; applying it to each half is RD's proposal) | BP §5.4 |
| S10 and S20 verdicts (multi-network, HTTP/3 lane) | 2. Crash-free ≥ 99.5% in public beta (PS-11) | BP §5.4 |
| Each of the 70 B3 rows with the Extractor Pack dependency checked: ships in R2a only if it needs no pack | 3. Published performance comparison with ADM, 1DM and FDM on the same device, with method (PS-01…PS-05; Performance_Standards §5) | BP §5.4 |
| R2a's 271 ODM- rows re-checked against the genuine 1DM app or closed | 4. RT-1 proxy conformance green for SOCKS5 and authenticated proxies; multi-network: 0 bytes on a forbidden network (NFR-DATA-01) | PEP §6; NFR-DATA-01 |
| | 5. All R1 gates still pass (regression) | Quality_Acceptance_Standards §3 |

### 4.4 R2b Android parity — browser and interface

| Entry | Exit (all required) | Source |
|---|---|---|
| R1 shipped; R2a's FR-305 accepted (for N-002) | 1. ≥ 90% of the R2b share of the unified Android list passes (RD's proposal, as for R2a) | BP §5.4 |
| S5 verdict; capture threshold PS-24 fixed | 2. Browser capture rate meets PS-24 on the S5 page set; 100% of DRM pages refused (NFR-LEG-01) | PS-24; NFR-LEG-01 |
| All 488 ODM- rows of R2b (301 of them B2) re-checked against the genuine 1DM app; rows not found there are closed, not built | 3. WebView file/content access off and mixed content blocked, 100% (NFR-SAF-02, TC-01084; no wider hardening checklist, §25); incognito leaves no data (NFR-PRIV-07) | PRD §10; NFR |
| | 4. Crash-free ≥ 99.5% in public beta | BP §5.4 |
| | 5. All R1 and R2a gates still pass | Quality_Acceptance_Standards §3 |

### 4.5 R3 Desktop parity

| Entry | Exit (all required) | Source |
|---|---|---|
| R2a and R2b shipped | 1. ≥ 85% of the portable list passes | BP §5.5 |
| P2 group FRs split into row-level criteria and test cases | 2. AriaNg drives the app without modification | BP §5.5; ADR-013 |
| ADR for the archive library recorded (ON-4) | 3. Site grabber passes on 50 reference sites | BP §5.5 |
| | 4. 72-hour soak with the API server running | BP §5.5 |
| | 5. Safe-extraction suite: 0 escapes (NFR-SAF-06); served API without credentials returns 401 in 100% of calls (NFR-SAF-02) | NFR §12 |

### 4.6 R4 Universal sources and plug-ins

| Entry | Exit (all required) | Source |
|---|---|---|
| R3 shipped | 1. An extractor fix reaches users ≤ 72 hours after the upstream yt-dlp release | BP §5.6 |
| Lawyer opinions SP-5 (pack) and SP-6 (debrid and hosters) in writing | 2. Three third-party plug-ins work with the SDK alone | BP §5.6 |
| S4 and S12 verdicts; ADR-009, ADR-010, ADR-012 accepted; `hosters` design recorded (ON-5) | 3. Pack size and extraction time within the S4 limits (PS-23); EJS solve time retired 2026-11-18 (no challenge solver ships) | BP §5.6 |
| | 4. Tokens and passwords meet NFR-SAF-01; revoked tokens leave storage | A5 FR criteria |

### 4.7 R5 Signature innovations

| Entry | Exit (all required) | Source |
|---|---|---|
| R4 shipped (BP order); success and correctness measure written for each innovation before build | 1. Each innovation's predefined success measure measured in beta | BP §5.7 |
| ≥ 10 Yemeni users recruited per feature (SP-10) | 2. Usability test with ≥ 10 Yemeni users per feature reaches the task-success rate of Testing_QA_Plan §6.6 | BP §5.7; Testing_QA_Plan |

## 5. Duration estimates (labelled; not commitments)

### 5.1 Source and assumptions

Every number in this section is the build plan's own estimate, tagged **[estimate]** there, with a stated margin of ±30%. The build plan says: "No productivity measurement exists in the reports" (BP §5, "assumptions"). This roadmap adds no duration of its own.

| Assumption (BP §5) | Text |
|---|---|
| A1 | Scenario (i) solo developer with AI agents: one full-time expert Android engineer using AI coding agents daily, with part-time external help (designer, Arabic reviewer, lawyer). The bottleneck is device testing and review, not writing code |
| A2 | Scenario (ii) team of four: engine and network engineer, two Android engineers (UI and platform), one QA and release engineer; the team also uses AI agents; product, design and legal are part-time outside the four |
| A3 | Client decisions D1–D6 are settled in Phase 0 without delay; every week of delay is added as is |
| A4 | The parity list of each phase is the confirmed report rows after the Board corrections, minus the exceptions register |
| A5 | For the team, Phase 4 and Phase 5 can overlap partly, which shortens the total [estimate] |
| A6 | Continuous tracks (BP §5.8) run throughout; their time is inside the phase figures |
| A7 | Each spike is bounded to 2–5 working days [estimate] (BP §6) |

### 5.2 Estimates by release

| Release | Build-plan phase | Solo + AI agents, weeks [estimate] | Team of four, weeks [estimate] | Source |
|---|---|---|---|---|
| R0 | Phase 0 | 6–8 | 4–5 | BP §5.1 |
| R1 | Phase 1 | 18–22 | 10–12 | BP §5.1 |
| R2a + R2b together | Phase 2 | 16–20 (both halves together) | 9–11 (both halves together) | BP §5.1 |
| R3 | Phase 3 | 20–26 | 12–15 | BP §5.1 |
| R4 | Phase 4 | 18–24 | 10–14 | BP §5.1 |
| R5 | Phase 5 | 12–16 | 7–9 | BP §5.1 |
| **Total R0–R5** | | **90–116** | **52–66** | BP §5.1 (sums checked: 6+18+16+20+18+12 = 90; 8+22+20+26+24+16 = 116; 4+10+9+12+10+7 = 52; 5+12+11+15+14+9 = 66) |
| R2a alone, R2b alone | — | **No estimate** | **No estimate** | No source gives one; a split by row count would be an unsupported assumption |
| R5+ (68 P3), Unscheduled (91 P4) | — | **Not estimated** | **Not estimated** | Outside BP §5.1 |
| Calendar dates | — | **None** | **None** | Start depends on SP-1…SP-5; no date can be supported |

### 5.3 Why the estimates may not fit the current scope

These are reasons to re-estimate, not new numbers.

| # | Issue | Effect | Source |
|---|---|---|---|
| E1 | The build plan sized its phases on its own scope lists (BP §5.3–§5.7). Phase 8 (after its correction round 1) assigns 498 rows to R1 and 1,399 to R2 (691 R2a + 708 R2b) from the frozen 2,727-row baseline (2,847 CSV rows) | Whether 18–22 / 10–12 weeks covers 498 R1 rows and 16–20 / 9–11 weeks covers 1,399 R2 rows is UNKNOWN; no productivity measurement exists | BP §5.1, §5.4; Feature_Prioritization.md §2.2; Feature_Prioritization.csv |
| E2 | The ADM device inventory may add rows | BP lists "scope growth from the ADM inventory" as a Phase 1 risk | BP §5.3 risks; §10 risk 11, 12 |
| E3 | Device spikes not yet run; a failure (S1, S6, S2 device part) changes the design | BP §5.2 risks | BP §5.2; §6 last line |
| E4 | Sponsor, lawyer and registration turnaround are outside the team's control | Added week for week (A3) | BP §5 assumption |
| E5 | Re-verifying 759 ODM- rows of R2 against the genuine 1DM app is new work not in the build plan | Not estimated | PRD §10; §3 above |
| E6 | Wave 2–6 work and the Phase 5–10 re-runs (D-075) are outside these figures | Not estimated | D-075 |

Re-estimation method (not a number): at the R1 gate, measure delivered rows and test cases per week for R1, then re-estimate R2a, R2b and later releases from that rate; publish the method with the figure (Research_Standards §9c applied by analogy).

## 6. Continuous tracks

| Track | Activity | Cadence [estimate] | Source |
|---|---|---|---|
| Quality | Release gates; soak per manufacturer; corpus of real-world server misbehaviour | Every release; monthly soak | BP §5.8 |
| Licence and dependency review | Licence scan, SBOM, dependency review | Weekly automated | BP §5.8 (the external penetration-test and fuzzing parts of that track are DEFERRED, §25; removed in correction round 2) |
| Localisation | Native-speaker Arabic review; pseudo-locale and forced RTL in CI; Arabic help content | Every release | BP §5.8; NFR-L10N-03 |
| Extractor maintenance | Track yt-dlp releases; daily automated run on reference sites; publish T1 rules | Daily automated; publish as needed | BP §5.8; Maintenance_Strategy.md |
| Platform | Follow Android 18 previews; yearly targetSdk raise; developer-verification dates | Quarterly | BP §5.8; Maintenance_Strategy.md |
| Legal | Complaint log; review of marketing wording | Monthly | BP §5.8 |

## 7. Roadmap risks

| # | Risk | Effect on the roadmap | Mitigation in this roadmap | Source |
|---|---|---|---|---|
| RR-1 | Phases 2, 5, 6, 7 have no deliverables | Priorities, implementation classes and channel decisions may change; R-release contents are provisional | Re-run gate before R1 scope freeze; open nodes listed | Dependency_Map §7 |
| RR-2 | 1DM+ rows from a repackaged APK | R2 scope may shrink | R2b and R2a entry gates re-check ODM- rows | PRD §10 |
| RR-3 | Device spikes fail | ADRs reopen; R1 slips | Run S2, S6, S1 first | BP §6 |
| RR-4 | Developer registration refused or delayed | Distribution after global enforcement | Fallback channels in Release_Strategy §4 | BP §2.3; team7 §4.4 |
| RR-5 | Lawyer rejects GPL separation | R4 content | Permissive pack with the same IPC contract | ADR-009 |
| RR-6 | Estimates do not fit Phase 8 scope (E1) | Total longer than 90–116 / 52–66 weeks | Re-estimate at the R1 gate from measured rate | §5.3 |
| RR-7 | Solo developer is a single point of failure | Everything | Key succession, documentation, part-time second reviewer | BP §10 risk 22 |

## Phase 10 exit check

Research_Standards §27, Phase 10 exit gate: "Dependency map complete; no unsupported timelines." Re-done by RD on 2026-11-18 in correction round 2, against the files as they stand after this round. This is RD's self-check; it is not a Board or sponsor decision. RD wrote the files it checks, so this check is not independent (§15); the previous version of this section overstated the result (re-review claim #29, OUTDATED).

| Condition | Verdict | Evidence |
|---|---|---|
| Dependency map complete — coverage | **Met.** Every FR-001…FR-381 (381 of 381), every NFR (77 of 77, NFR-PRIV-08 added), every ADR ADR-001…ADR-019 (19 of 19; ADR-018 and ADR-019 were missing before this round), 20 modules, spikes S1–S20 and X2–X6, 7 spike defects and 11 sponsor actions have a sourced place. ADR-018 is linked to FR-103, FR-108, FR-116, FR-128, FR-132; ADR-019 decides FR-032, FR-037, FR-043, FR-044, FR-045, FR-377 and binds 193 FRs in all through DR11; S16's silent SOCKS bypass is recorded on FR-032, FR-037, NFR-PRIV-08 and defect 7 | Dependency_Map §1–§4, §8.2, §8.3, §9.1 rules 8–9, §11 (Python counts) |
| Dependency map complete — correctness | **Partly met.** The FR table is still derived mechanically from Phase 8's category-level dependency strings. The wrong edges the re-review found (FR-373, FR-318) and four more found in a hand review of all 33 split FRs (FR-349, FR-352, FR-360, FR-367) are corrected. The 34 innovation FRs and the 315 non-split FRs were not reviewed by hand; inherited category edges may still be wrong (e.g. FR-176, a P4 archive group, carries the HTTP/3 lane from its category string) | Dependency_Map §9.1 rule 9, §11.3 |
| Dependency map complete — resolution | **Not met.** 112 of 381 FRs (29.4%) depend on at least one of 13 open nodes or on an overnight decision awaiting the sponsor (OD-6 for FR-108/FR-116; OD-8 for FR-357/FR-358). The open nodes are named, not hidden; most need Phases 2, 5, 6, 7 or a Phase 8/9 re-run, lawyers or the sponsor | Dependency_Map §7, §11 |
| **Condition 1 overall** | **PARTLY MET.** Complete as an inventory of dependencies; not complete as a verified, resolved dependency graph. RD does not claim the condition is met | — |
| No unsupported timelines | **Met, with a reservation.** No calendar date is given. Every duration is the build plan's own estimate, tagged [estimate] with ±30% and its assumptions (BP §5.1; re-review claims #21–#22 CONFIRMED). No duration was created: R2a and R2b have no separate estimate; R5+ and P4 are not estimated. Reservation (re-review N-10): the estimates are the build-plan author's judgement, not measurements ("no productivity measurement exists"), and were sized on the build plan's scope, not on Phase 8's 498 R1 and 1,399 R2 rows, so their fit is UNKNOWN (§5.3 E1, now with current counts). The Board should read 90–116 / 52–66 weeks as indicative only. Re-estimation method at the R1 gate is defined | §5 |
| Scope (security, payment) | **Met after this round.** Excluded security work removed from all five Phase 10 files (list in the Correction log); only the six §24 items and the OD-4 update checks remain, and OD-4 is marked provisional. No payment item is scheduled | Correction log; System_Architecture §9.7 |
| Test cases (deliverable of this phase, not a §27 exit condition) | **Met for P0 in design; mostly met for P1; not met for P2–P4; nothing executed** (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1). 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run | Testing_QA_Plan header, "Test design status (correction round 2)"; final check NF-1 |
| Entry condition (Phase 9 accepted) | **Not met.** Phase 9 not accepted; D-075 pending the sponsor; Phases 2, 5, 6, 7 have no deliverables | Header; Dependency_Map ON-1, ON-9…ON-11 |
| Independent review | **Not met for this round.** IR-01 reviewed the previous version (Phase 10: REJECTED — FURTHER WORK REQUIRED, recommendation only); correction round 2 has not been re-reviewed | Research_Standards §15; re-review §8 |

**Result of the exit check: NOT MET as a whole.** Condition 1 (dependency map complete) is PARTLY MET: coverage complete including ADR-018/ADR-019, correctness partly reviewed, resolution not complete (112 FRs on open nodes or pending decisions). Condition 2 (no unsupported timelines) is MET with the reservation that the only durations are unmeasured build-plan estimates. RD's recommendation to the Board (the Board decides, then the sponsor): do not mark the Phase 10 gate passed on this self-check. At most, after an independent re-review of this round, "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)" with these conditions: (1) the 13 open nodes and the pending overnight decisions OD-1…OD-8 are carried into the Phase 11 package as named conditions and the sponsor rules on OD-1…OD-8 and on the §9.7 removals; (2) a hand review of the innovation FRs and of the category-level edges before the R1 scope freeze; (3) the 13 OUTLINE and 4 facet-only P1 designs completed before R2 test entry, and the 2 PARTIAL P0 matches (FR-074.1, FR-046.1) completed before R1 test entry (P0 designs: 330 of 330 done); (4) Phases 2, 5, 6 and 7 deliver before the R1 scope freeze; (5) the build-plan estimates are re-estimated at the R1 gate from a measured rate.

## Correction log

### Correction round 2 (RD, 2026-11-18, after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`)

Files changed (each marked "DRAFT — revised after re-review (correction round 2)"): `13_ROADMAP/Development_Roadmap.md`, `13_ROADMAP/Dependency_Map.md`, `13_ROADMAP/Release_Strategy.md`, `13_ROADMAP/Maintenance_Strategy.md`, `12_TESTING/Testing_QA_Plan.md`; one line added to `PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-4 "Files changed" (the earlier claim that Release_Strategy was aligned was false, re-review claim #20). Not touched: the test-case steps in `Test_Case_Inventory_staging.csv` (another team is rewriting them), `Quality_Acceptance_Standards.md`, Phase 8 and 9 files.

| Finding | What was done | Where |
|---|---|---|
| N-4 stale counts | All Phase 10 counts recomputed with Python from `Feature_Prioritization.csv` (2,847 rows; 2,756 prioritised): R1 498 (491 P0 + 7 P3), 92 FRs; R2 1,399 → R2a 691 (99 FRs) / R2b 708 (71 FRs); R3 488 (427 P2 + 61 P1); R4 184 (116 P2 + 67 P1 + 1 P0); R5 29; R5+ 68 (12 FRs); Unscheduled P4 90; Not scheduled 91; 0 FRs span releases; B2 in R2 371 (301 ODM-); B2 in CSV 421. FR range FR-001…FR-381, 19 ADRs, 77 NFRs, 2,756 prioritised rows (ON-11). ON-13 (16 unprioritised rows) closed by Phase 8 and removed; Dependency_Map §11 recomputed (362 FRs with an ADR, 276 with a spike, 112 with an open node) | Development_Roadmap header, Arabic summary, §2, §3, §5.3 E1, exit check; Dependency_Map header, Arabic summary, §1, §5, §7, §11; Testing_QA_Plan header, §8, §9.1 |
| N-3 ADR-018/ADR-019 missing | Both ADRs added to §1, §2 (M18, M19), §3, §4, §5 (S3, S5, S16), §8.1, §8.2 defect 7, §8.3 (NFR-PRIV-08 row added; NFR-SAF-02, NFR-SAF-04, NFR-COMP-03), §9.1 rule 8, §9 rows, §10 CP-8/CP-9, §11. ADR-018 → FR-103, FR-108, FR-116, FR-128, FR-132. ADR-019 → FR-032, FR-037, FR-043, FR-044, FR-045, FR-377 as deciding ADR, and to every FR with a network-opening module (DR11): 193 FRs in all. S16's proxy-bypass finding linked to FR-032, FR-037 (with RT-1, TC-00608, S16 device part), NFR-PRIV-08 and defect 7; FR-032 and FR-037 no longer point to ON-3 | Dependency_Map; Testing_QA_Plan §6.3 |
| N-5 inherited edges | All 33 split FRs compared by hand with their own rows: FR-349, FR-352, FR-360, FR-367, FR-373 corrected; FR-318 given S2 device part and RT-11. Innovation FRs not reviewed one by one (stated) | Dependency_Map §9.1 rule 9, §9 rows |
| N-2 excluded security work | Removed (list below) from all Phase 10 files; only the six §24 items and the OD-4 update checks kept | Release_Strategy header, §2, §3, §5–§8, §10; Maintenance_Strategy §2, §5, §6; Testing_QA_Plan §2, §6.5; Development_Roadmap §4, §6 |
| N-9 (Phase 10 part) | Every Phase 10 mention of OD-1, OD-4, OD-6, OD-8 now reads "provisional — overnight decision awaiting the sponsor"; headers say so for OD-1…OD-8 | Dependency_Map §5 S15, §8.1, §8.4, §9.1, FR-108/FR-116 rows; Release_Strategy §5, §6, §8; Development_Roadmap §2, §4 |
| N-14 Arabic summary | Release_Strategy Arabic summary now says direct APK is a working assumption (D-012), not a sponsor decision; RS-D1 status reworded; `MANAGE_EXTERNAL_STORAGE` temporary-exception nuance added | Release_Strategy |
| N-8 headers | Entry-condition statement added to all five files | Headers |
| N-1 (wording only) | Coverage claim restated as "case row exists; 299 P0 criteria and 166 P1 FRs have placeholders" (superseded by the final-check sync below); placeholders do not count at R1 test entry. Test-case steps not touched | Testing_QA_Plan header, §8, §9.2 W7; exit check |
| N-10 | E1 now uses current scope; exit check states the estimates are unmeasured and indicative | §5.3, exit check |
| Exit check | Redone (above): NOT MET as a whole; condition 1 PARTLY MET, condition 2 MET with reservation | This section |

**Removed because the sponsor excluded dedicated security work (§25) and Phase 9 removed it (System_Architecture §9.7):**

| # | Removed item | File and section (before this round) | §9.7 item | What remains |
|---|---|---|---|---|
| 1 | Update manifest signed with an offline key, two public keys pinned in the app | Release_Strategy §6 "Signed manifest" row | 5 | Manifest over TLS with platform trust store; SHA-256 match; Android's own signer rule (OD-4, provisional) |
| 2 | Update-manifest key and plug-in repository key in the key list | Release_Strategy §5 "Separate keys" | 4, 5 | Core APK and Extractor Pack APK signing keys (needed for registration) |
| 3 | Update-manifest key rotation readiness (second pinned public key) | Maintenance_Strategy §6 | 5 | — |
| 4 | yt-dlp Python files "hash-verified against a manifest signed with an offline key" | Release_Strategy §7; Maintenance_Strategy §2.2 | 4 | TLS + hash check against the update manifest (NFR-SAF-02, -05); read-only storage (AD9) |
| 5 | T1 rules in a "signed manifest" / "signed JSON" | Release_Strategy §3 flavour table, §7; Maintenance_Strategy §2.2 and Arabic summary | 4 | TLS + hash check, versions only move forward (ADR-012) |
| 6 | Signed plug-in repository; "unsigned only in developer mode" | Release_Strategy §7; Maintenance_Strategy §2.2 | 4 | Basic isolation in `:sandbox` for stability (ADR-012) |
| 7 | "Signed list of mirrors" | Release_Strategy §8 | 5 | Mirror list delivered with the manifest over TLS |
| 8 | Anti-tampering: published signing-certificate fingerprint, in-app "is this copy authentic" screen, monitoring of third-party catalogues; support answer pointing to them | Release_Strategy §5, §8; Maintenance_Strategy §5 | 5 (with OD-4: detached signature DEFERRED) | Published SHA-256 per APK (file integrity) |
| 9 | `security.txt` on the download page | Release_Strategy §8 | (security disclosure process; §25) | — |
| 10 | Exported-component fuzzing; file-name fuzzing; TC-00575 (RETIRED) cited for NFR-SAF-04 | Testing_QA_Plan §2 L1, L10, §6.5; Development_Roadmap §4, §6 | (NFR-SAF-04 fuzzing removed in Phase 8; §25) | Manifest review and scripted intent tests (TC-01083); property-based file-name tests |
| 11 | Citations of the excluded full build plan §9.3 ("BP-full §9.3") | Release_Strategy header, §3, §6 | 10 | — |

Each item can be reinstated only on the sponsor's instruction (Research_Standards §25). RD asks for none of them to be reinstated.

### Final-check sync (2026-11-18, after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md`, wording and references only)

| Finding | What was done | Where |
|---|---|---|
| NF-2 | Item 8 above was not fully applied: Release_Strategy §2.2 row 4 "Monitoring of third-party catalogues for tampered copies — Continuous" was still there. Removed now; §2.1 "Monitor, do not rely on" changed to "Do not rely on" | Release_Strategy §2.1, §2.2, Status |
| NF-1 | All test-status statements re-synced to one count (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1): 1,099 cases (805 active, 294 retired); P0 330 / 330 designed (final-check sample 38 GOOD / 2 PARTIAL of 40); P1 about 183 / 200 designed, 13 OUTLINE, 4 facet-only (FR-041, FR-087, FR-168, FR-283); 81 P2–P4 FRs without a case; no case run. TC-01089…TC-01099 cited in FR-001, FR-003, FR-006, FR-032, FR-048, FR-073 (×2), FR-082, FR-167, FR-177, FR-232. Requirement substance and test steps unchanged | This file (exit check, condition (3), Status); Testing_QA_Plan; Quality_Acceptance_Standards §5; Functional_Requirements; Feature_Prioritization §7; Overnight_Open_Decisions §2 |

Not fixed in this round (outside Phase 10 or outside RD's remit): N-1 test designs (another team); N-6 (Phase 8 exit wording); N-7 / F-12 spike scope to the sponsor; N-9 for the Phase 8 requirement texts (NFR-DATA-03, NFR-COMP-06, FR-115, FR-108/116, NFR-SAF-01, FR-070/357/358); N-11 evidence store; N-12 Phase 9 header range; N-13 CSV fields; N-15 test environments; F-20, F-21.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Release table: R2a 686, R3 485, R4 165 after 14 rows were EXCLUDED as access-control circumvention and 21 rows marked "legal review required before scheduling" (5 left R2a: A-0266, A-0342 excluded, A-0034, B-0358, ODM-0974 held; 3 left R3; 19 left R4; 8 left Unscheduled). Counts computed with Python from `Feature_Prioritization.csv`. R4 exit 3 no longer measures EJS solving. Estimates were not re-derived. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.
