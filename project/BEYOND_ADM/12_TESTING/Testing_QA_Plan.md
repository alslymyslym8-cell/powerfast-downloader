# Testing and Quality Assurance Plan — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD with CQO (Deliverables_Map.md item 19) |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-093 (2026-11-19): §24 suites split per release (§6.5), archive-extraction default limits and fixtures set (§6.5.1), TC-01084 moved to the R1b exit (§8); inventory now 1,151 cases (798 active). See "Correction log — Board ruling D-093". Earlier: Board ruling D-091 (2026-11-18): count block added; inventory now 1,138 cases (787 active). Earlier: sync pass (PM with the Chief Architect, 2026-11-18, evening): D-083 (2) recorded (P2–P4 criteria and tests deferred until scheduled), NF-5 closed in the inventory, TC-01117 added (D-083 (1)), §8 re-synced to R1a/R1b/R2a/R2b counts; NF-2 re-checked (nothing left). See Correction log — sync pass. Before that: DRAFT — correction round 3 (PR with CQO, 2026-11-18): inventory updated for the re-synced requirements (17 new cases, 7 retired, 49 HELD); D-077 test-build distribution; Firebase Test Lab end date (review C-14); canonical inventory path (RT-OBJ-021); OD-4 marker final (D-078). See the correction log at the end. Earlier: Final-check sync (2026-11-18, NF-1, wording and references only): header Companion file, §8, §9.1, §9.2 W7 and the "Test design status" P1 figure re-synced to the inventory (1,099 / 805 / 294; P0 330/330; P1 about 183/200). Before that: revised after re-review (correction round 2), RD, 2026-11-18 (findings N-1 wording, N-2, N-3, N-4, N-8 of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; changes listed in `../13_ROADMAP/Development_Roadmap.md`, Correction log). The test-case steps in the companion CSV were NOT touched in this round (another team is rewriting the test designs). Earlier: aligned after correction round 1. Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15). **Entry condition not met:** Phase 9 is not accepted and D-075 is pending the sponsor's review |
| Inputs used | `Quality_Acceptance_Standards.md` (this folder); `08_PRODUCT_REQUIREMENTS/` (Functional_Requirements FR-001…FR-381, Non_Functional_Requirements (77 NFRs), Performance_Standards, Feature_Prioritization, PRD); `11_UI_UX/UI_UX_Specification.md` §6, §7, §9; `09_SYSTEM_ARCHITECTURE/` (System_Architecture §6, §9, §9.7, §10; ADR-004, ADR-005, ADR-006, ADR-008, ADR-018, ADR-019; Performance_Engineering_Plan §4, §6, §7, §9); `SPIKES/SUMMARY.md`, `S2/RESULT.md`, `S16/RESULT.md`, `X2`–`X6` RESULT.md, `DEVICE_SPIKE_REQUESTS.md`; `/home/claude/out/build_plan.md` (BP) §5, §7.1–§7.4, §11.2, §12; Research_Standards §1, §9c, §14, §15, §24, §25 |
| Not available | Phase 2 File_Format_Registry and Website_Platform_Compatibility_Matrix rows (header only), so the format corpus and the extractor reference-site list cannot be fixed; Phase 7 feasibility; no device, emulator or Android build in this workspace |
| Limits | Nothing in this plan has been executed. The only executed tests are the throwaway JVM spikes on a Linux VM (D-076 (c)), which are cited as design evidence for the test rig, never as product test results. Thresholds that depend on measurement point to PS- IDs |
| Companion file | **Canonical path (RT-OBJ-021): `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`; copies elsewhere (`/home/claude/pkg2/…`, `/home/claude/work/…`) are snapshots, never edited.** **Sync pass (Python, 2026-11-18 evening): 1,117 cases, 13 columns, IDs unique, no ragged row; 767 PLANNED, 49 HELD, 301 RETIRED.** Correction round 3 (Python): 1,116 cases, 13 columns, IDs unique; 766 PLANNED, 49 HELD, 301 RETIRED. Earlier: `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`, in the exact header of `Test_Case_Inventory.csv` (parsed with Python's csv module: 13 columns, 1,099 rows, no ragged row). **Coverage (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1):** 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance (*sync pass: now 77 FRs — 25 P2, 30 P3, 22 P4 — and the deferral is ruled by the Board in D-083 (2)*). 300 of 381 FRs cite cases. No case has been run. Details: "Test design status (correction round 2)" at the end of this plan. §9.1 describes the original 617 cases |


> **Current counts — Board ruling D-093 (2026-11-19):** as D-091 below, except test cases: 1,151 (798 active, 49 held, 304 retired); 13 new cases TC-01139…TC-01151; TC-00266 and TC-00275 retired.

> **Current counts — Board ruling D-091 (2026-11-18); master SHA-256 and test counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04)** (Python, from `Feature_Prioritization.csv`, `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv`; master 2,845 rows, SHA-256 `ba17d035…1a6889cb` after the IR7-01 rebuild; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271): 2,690 prioritised of 2,970 CSV rows — P0 438, P1 1,447, P2 610, P3 98, P4 97; 665 held pending DT-002 (D-079); 18 not scheduled until legal review; R1a 343, R1b 100, R2 669 (R2a 439, R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; 383 active FRs (FR-001…FR-387); 1,151 test cases (798 active, 49 held, 304 retired; D-093). Figures elsewhere in this file that differ are history (the round or ruling named beside them).

## ملخص عربي

هذه خطة الاختبار لوحدة التنزيل. المستويات: اختبارات وحدة على JVM مع اختبارات خصائص (أي تداخل للإيقاف والقتل والاستئناف يعطي ملفاً مطابقاً)، واختبارات تكامل مع خادم يحقن الأعطال (أثبتنا تصميمه في الـ spike S2: 1,306 قتلاً و 55 ملفاً مطابقاً من 55، واكتشف عيبين مزروعين عمداً)، واختبارات على الأجهزة بمفاتيح adb، ومصفوفة أجهزة تشمل Xiaomi و Samsung و Huawei وجهازاً بذاكرة 2 GB، واختبار تشغيل طويل 72 ساعة، وقتل العملية وقطع الكهرباء الحقيقي، واختبار تسرّب البروكسي الذي أضفناه بعد أن تجاوز عميل JDK بروكسي SOCKS بصمت في S16، واختبارات العربية و RTL و TalkBack. ملف حالات الاختبار فيه الآن 1,084 حالة (794 نشطة و 290 متقاعدة بسبب مكتوب). لكل معيار قبول من معايير P0 الـ 330 ولكل متطلب P1 من الـ 200 حالةٌ مسجّلة، لكن 299 من معايير P0 و 166 من متطلبات P1 لها حالة «مؤقتة» تنسخ نص المعيار بخطوات قالبية عامة، فلا تُعدّ تصميم اختبار حقيقياً بعد؛ فريق آخر يعيد كتابة تصاميم الاختبار الآن. حُذف اختبار fuzzing لأن العمل الأمني المتخصص مستبعد، وبقيت اختبارات البنود الستة في §24. لم يُنفَّذ أي اختبار على المنتج بعد.

## 1. Principles

| # | Principle | Source |
|---|---|---|
| T1 | A test passes only with a stored record: build, device model, Android version, network profile, server, date, result | Quality_Acceptance_Standards §4 rule 1; Research_Standards §1 rule 3 |
| T2 | Rig results are labelled "rig"; device behaviour is accepted only from device runs (sponsor-run device tests are class B evidence) | Quality_Acceptance_Standards §4 rule 2; Research_Standards §14 |
| T3 | Absolute targets are never waived: 100% byte match after resume, 0 silently corrupted files, 0 bytes on a forbidden network, every NFR-SAF acceptance | Performance_Standards §1 rule 6; Quality_Acceptance_Standards §1 |
| T4 | Never assume more connections are faster; every performance result names method, device, network profile and server | Research_Standards §9c; Performance_Standards §1 |
| T5 | Every FR has at least one automated test before its release, unless the record says why it is manual-only; the full automated suite runs on every merge; resume, storage and safety suites run nightly | Quality_Acceptance_Standards §2 item 13 |
| T6 | AI agents may write tests and the rig; they do not judge Arabic quality or TalkBack experience, and they do not run device tests (Doze, OEM killers, SD, power cuts) | BP §11.2 |
| T7 | Spike code is throwaway: the product test server is rebuilt in R0 from the spike's proven design, not copied | D-076 (c) |

## 2. Test levels

| Level | What is tested | Method and tools | Runs | Source |
|---|---|---|---|---|
| L1 Unit and property (JVM) | Segment scheduler, range arithmetic, resume-validator matrix (strong/weak ETag, Last-Modified, none, length change), file-name sanitiser (property-based tests over generated names, including Arabic and RTL-override names), rate limiter, queue state machine, rules engine | Plain JVM (the core is pure Kotlin/JVM, ADR-001, DR5); property-based: any interleaving of pause/kill/resume gives an identical file | Every merge | BP §7.1; NFR-REL-02 |
| L2 Integration with the fault-injecting server | Every fault of §3.2 against the real engine and transport | Product fault-injection server (§3) plus network shaper (tc netem or Toxiproxy) | Every merge (short set); nightly (full set) | BP §7.1; SPIKES/S2 |
| L3 Instrumentation on devices | Host matrix (ADR-005) with adb levers: shortened FGS timeout, `cmd jobscheduler`, standby buckets, forced Doze, process kill, reboot, Task-Manager Stop, Wi-Fi ↔ cellular, airplane mode, VPN, Data Saver, full storage, SD/OTG removal, permission revoked mid-download, time-zone and clock change | Automated where possible, manual otherwise | Nightly on 2 devices; full matrix per release | BP §7.1; NFR-REL-07 |
| L4 Storage matrix | Internal ext4/f2fs, MediaStore, SAF on SD (FAT32, exFAT), USB-OTG, files > 4 GiB, torrent with 100,000 files, long, Arabic, emoji and RTL-override names | Automated plus manual media handling | Nightly (emulated part); per release (devices) | BP §7.1; NFR-STO |
| L5 Kill and power cut | 10,000 random kill/resume cycles; real power cuts with full hash check after boot | JVM + device kill harness; power-cut bench (§6.1) | Kill: nightly sample, full per release; power cut: 200 before every major release | BP §7.1; NFR-REL-01 |
| L6 Soak | 72-hour queue per manufacturer with random kills; daily automated run against real CDNs | Owned devices, not a farm | Monthly and per release | BP §5.8, §7.1; NFR-REL-09 |
| L7 Proxy-leak conformance | Every transport through SOCKS5 (user/password) and HTTP CONNECT; bytes counted at the proxy | §6.3 | Every merge (JVM transports); per release (device, all transports) | PEP §6 RT-1; SPIKES/S16 |
| L8 Performance | PS-01…PS-24 | Performance_Standards §2 conditions; macrobenchmark, PSS sampling, energy | Per release; R0 baseline (S18) | Performance_Standards; PEP §4 |
| L9 Accessibility, RTL, localisation | Accessibility Scanner and Compose semantics tests; forced-RTL screenshots; pseudo-locale; manual Arabic and English TalkBack pass on every screen | CI plus manual | Every merge (automated); per release (manual) | BP §7.4; NFR-A11Y; NFR-RTL |
| L10 Essential-safety suites | NFR-SAF-01…06 fixture suites: secret scan, invalid-certificate set, MITM run, auth endpoints, manifest review and scripted intent tests of exported components, hash corpus, safe-extraction suite (no fuzzing: dedicated security testing DEFERRED, §25) | CI plus device inspection | Nightly; per release | NFR §12; Quality_Acceptance_Standards §1 |
| L11 Static release gates | Lint, detekt, StrictMode clean, leak detection, 16 KB alignment, licence scan and SBOM (no GPL/AGPL in the core), manifest permission diff, tracker scan, reproducibility check | CI; any failure stops the release | Every merge | BP §7.1; Quality_Acceptance_Standards §3 |
| L12 Usability | Task-based tests with target users; ≥ 10 Yemeni users per R5 innovation; TalkBack user without sighted help before R1 | Moderated sessions | Per release | UI_UX_Specification §9; BP §5.7 |

Dedicated security testing (penetration tests, fuzzing, sandbox-escape tests, MobSF-style security review as a gate, tests of signed manifests or signed plug-in/pack updates) is DEFERRED (Research_Standards §25; System_Architecture §9.7). Only the checks of the six §24 considerations inside L10 stay, plus the update checks of OD-4 (TLS, SHA-256 match, platform signer rule; OD-4, approved by the sponsor in D-078).

## 3. The fault-injecting server

### 3.1 What spike S2 proved about the design

The spike rig (`SPIKES/_rig/src/FaultServer.java`, own raw-socket HTTP/1.1 server; deterministic content from seed, version and offset, so 2 GiB files need no disk) is the design reference. Measured on a Linux VM, not on Android:

| Property | Evidence | Source |
|---|---|---|
| It exercises resume under realistic faults | 1,306 kill -9 cycles over 55 downloads (1 MiB–2 GiB), 55/55 SHA-256 identical, 7 with mid-download content change | SPIKES/S2/RESULT.md "Kill campaign" |
| It can see defects (not vacuous) | Planted "journal ahead of data" corrupted 6 of 7 jobs; planted "no If-Range" corrupted 1 of 2 | S2 "Negative controls" |
| It is fast enough for CI-scale property testing | 1,156 kills in about 20 minutes on 2 vCPUs; 150 kills on 2 GiB files in about 9 minutes | S2 "What it means" item 4 |
| It found real defect classes | 7 defects listed in SPIKES/SUMMARY.md, each now a regression test (TC-00602…TC-00608) | SPIKES/SUMMARY.md |
| It also served captive-portal HTML and multiple mirrors | X5 (22 portal pages, 10/10 files intact); X6 (three mirrors, 12/12 SHA-256 match) | SPIKES/X5, X6 RESULT.md |

What it did **not** prove: real power cuts (a VM cannot cut power; kill -9 keeps the page cache); OkHttp on Android (never ran); real-network loss and RTT (netem unavailable); HTTP/2 GOAWAY, expired signed links, gzip on ranges, redirect loops (not in the S2 fault mix); a harness gap (the first journal write was not model-checked, S2 defect 6). These become requirements for the product rig.

### 3.2 Product rig: required fault catalogue

| Fault | In the S2 mix? | Expected engine behaviour (requirement) |
|---|---|---|
| Connection drop mid-body (RST) | Yes | Resume the segment from its committed offset (NFR-REL-06) |
| Slow-loris stall (1 byte / 2 s) | Yes | Minimum-speed watchdog aborts and retries (spike defect 3; A-0078) |
| Stall after headers | Partly | Body read timeout or external watchdog (spike defect 4) |
| Wrong Content-Length | Yes | Detected; no truncated file marked complete |
| Wrong Content-Range start | Yes | Response rejected; no misplaced bytes |
| Spurious 416 | Yes | Re-probe, not restart from zero |
| 429 / 503 with Retry-After | Yes | Back-off honouring Retry-After; mirror switch when mirrors exist (X6) |
| Range ignored (200 full body) | Yes | Streaming probe (spike defect 5); single-connection fallback with explanation |
| Content change mid-download, with and without length change | Yes | If-Range on every resumed range; 200 → restart or ask (defects 2, 6) |
| Captive-portal HTML 200 | X5 only | Classified before ETag logic; nothing written (X5; FR-305, FR-333) |
| 302 portal; portal lying about content type | No | Same; to be added (X5 "not tested") |
| Expired presigned link (403/410) | No | Refresh path; signature preserved on Range (NFR-SAF-03; N-002) |
| HTTPS → HTTP redirect | No | Flagged, not followed silently (NFR-SAF-02) |
| Redirect loop | No | Bounded; reason code |
| gzip/Content-Encoding on ranges | No | Request identity encoding for ranged transfers (team7 §3.3 item 4 via ADR-002 inputs) |
| HTTP/2 GOAWAY; HTTP/2-only host | Partly (S16 h2 server) | Pool per segment gives N real connections (ADR-003; RT-2) |
| Throttling per connection and per IP | Yes (S16, X6) | Dynamic split; no assumption that more connections help (§9c) |
| Network profiles N1–N5 | No (netem unavailable) | Shaper in the product rig (Performance_Standards §2) |

Rig rules: the harness model-checks every journal write, including the first (S2 defect 6); negative controls (planted defects) run in every nightly job so a green run is meaningful; the rig is rebuilt as product test code in R0 (T7).

## 4. Instrumentation and host matrix

| Android | Host for "user tapped Download" | What instrumentation must cover | Source |
|---|---|---|---|
| 8–13 | Foreground service | Start, notification, kill, reboot, Doze, standby buckets | ADR-005; NFR-COMP-02 |
| 14+ | User-initiated data transfer job | Job restore after reboot without opening the app; quota behaviour on 16; network loss and return; stop reasons (R-0110) | ADR-005; S6 |
| 15+ | Six-hour limit for `dataSync` / `mediaProcessing` FGS | Shortened timeout via adb, 20 runs: clean `onTimeout`, checkpoint, stop within one second, one-tap continue | NFR-REL-07; S7 |
| All | Swipe-away and force stop per OEM | Alarms and jobs rebuilt within 1 s of reopening; behaviour table per manufacturer | S8 |

## 5. Device matrix

| Class | Minimum devices | Why | Source |
|---|---|---|---|
| AOSP reference | Pixel on Android 14, 15, 16, 17; one with 16 KB pages | Platform behaviour; 16 KB alignment (NFR-COMP-03) | BP §7.2 |
| Samsung One UI | Two generations, one tablet or foldable | Background killing; large screens (R3) | BP §7.2 |
| Xiaomi / Redmi / POCO HyperOS | One mid-range, one cheap | Aggressive background management; S6, S8 | BP §7.2; DEVICE_SPIKE_REQUESTS S6, S8 |
| Huawei EMUI/HarmonyOS without GMS | At least one | No GMS; not a "certified" device for developer verification; in the matrix pending sponsor Q7 | BP §7.2; PRD Q7; team7 §4.1 |
| Oppo / realme / OnePlus | One | ColorOS background behaviour (S6) | BP §7.2 |
| Tecno / Infinix | One | Important in the region (BP §7.2); cheap-device class D1 | BP §7.2; Performance_Standards §2 |
| Low RAM | One 2 GB device on Android 8–10; one Android Go device on 12–13 | Low-memory mode (PEP §7); PS-21; S17 needs a 4 GB device on Android 17 | BP §7.2; PEP §7 |
| Minimum version | Device or emulator at API 26 | minSdk 26 (NFR-COMP-01); S3 | BP §7.2 |
| Later | Chromebook, Android TV | R3 large screens; R4 TV | BP §7.2 |
| Removable media | microSD FAT32, microSD exFAT, USB-OTG stick | Storage matrix; S1, S19 | BP §12 E |

The popular models among Yemeni users are UNKNOWN (BP §7.2; BC M20); the matrix is adjusted when the sponsor answers Q3. A device farm with Huawei, Tecno and Xiaomi reachable from the sponsor's location is an open question (BP §7.2). R1 gate minimum: Pixel, Samsung, Xiaomi for the soak (BP §5.3 exit 4), plus Huawei if Q7 confirms, plus the low-RAM device for PS-21 and the low-memory mode.

## 6. Special suites

### 6.1 Kill/resume and power cut

| Item | Specification | Source |
|---|---|---|
| Kill cycles | 10,000 random kill/resume cycles per release (JVM rig plus device: `am kill`, kill -9, Task-Manager Stop); file sizes 1 MiB–4.5 GB; 1–32 segments; fault mix on | NFR-REL-01; PS-06; S2 method |
| Power cut | Device with removable battery or a development board, plus one cheap device; 50 cuts for the S2 device verdict, 200 cuts on 3 devices before every major release; hash after boot; record bytes re-fetched per cut and boot-to-resume time | BP §7.1; DEVICE_SPIKE_REQUESTS S2 |
| Checkpoint cost on flash | fdatasync p95 on eMMC/UFS under load; PS-08 ≤ 5% of throughput (build-plan proposal) | X2 "What it means" item 4; PS-08 |
| Pass | 100% byte match; 0 silently corrupted files | NFR-REL-01 |

### 6.2 Soak

72 hours per reference manufacturer: mixed HTTP, torrent and media queue; random kills; network changes. Pass: 0 lost tasks; every kill detected at next launch (`ApplicationExitInfo`) and explained; 0 wake locks outside active work (NFR-BAT-02); 0 ANR in P0 flows (Quality_Acceptance_Standards §2 item 12). R3 adds a soak with the API server running (BP §5.5). Sources: NFR-REL-09; BP §5.3 exit 4.

### 6.3 Proxy-leak test (from spike S16)

Finding: the JDK HttpClient with a SOCKS proxy selector returned 206 while the SOCKS server counted 0 connections: a silent bypass (SPIKES/S16/RESULT.md, SOCKS5 table). OkHttp's behaviour is UNKNOWN (never ran).

| Item | Specification |
|---|---|
| Transports | OkHttp HTTP/1.1; OkHttp with the custom SOCKS socket factory; Cronet if added; libtorrent; WebView; any Extractor Pack fetch |
| Proxies | SOCKS5 with username/password; HTTP CONNECT; both count connections and bytes |
| Cases | Correct password; wrong password; proxy down; global and per-task proxy |
| Pass | 100% of bytes through the proxy; 0 direct connections to the origin in the packet capture; wrong password and proxy down end in a plain-language error, never a direct fallback |
| Fail closed | A transport that cannot honour the resolved proxy refuses the request (PROXY_UNSUPPORTED, task to NEEDS_USER); the test also checks DNS queries leave only through the proxy (remote resolution) (ADR-019 Decision items 3–4) |
| Test cases | TC-00608 (defect 7); proxy facets of FR-032 (P0) and FR-037 (P1); NFR-PRIV-08 |
| Source | ADR-019; PEP §6 RT-1; SPIKES/SUMMARY.md "Proposals"; NFR-PRIV-08; A3 proxy criteria in Functional_Requirements |

### 6.4 RTL, Arabic and TalkBack

| Check | How | Pass | Source |
|---|---|---|---|
| Forced RTL screenshots | CI on every merge | 0 first-class RTL defects | NFR-RTL-01 |
| Bidi isolation | Fixture sentences with URLs, file names, paths, sizes | Correct order on screenshots | NFR-RTL-02 |
| Numerals | Toggle Western / Arabic-Indic | All numbers follow the setting; default awaits Q1 | NFR-RTL-03 |
| Plurals and concatenation | Resource lint | 6 plural forms; 0 concatenated strings | NFR-RTL-04 |
| Arabic search | Fixture list with diacritics and letter variants | Expected matches | NFR-RTL-05 |
| Arabic font at targetSdk 36 | 30 S9 screens at 100/150/200% on Samsung and Pixel | 0 clipped diacritics or letters | NFR-RTL-06; S9 |
| Arabic file names | Content-Disposition `filename*` fixtures | Byte-identical UTF-8 names (AB DM #267 regression) | NFR-RTL-07 |
| RTL-override spoofing | Spoof fixtures | True extension shown | NFR-RTL-08 |
| TalkBack, Arabic and English | Manual pass on every screen per release; a TalkBack user completes add, pause, resume, open, delete without sighted help | 0 blocking issues | NFR-A11Y-07; UI_UX_Specification §9 |
| Announcements | Live-region step (default every 10%, PR proposal UX-4) | No flood, no silence | NFR-A11Y-02 |

### 6.5 Essential-safety suites (§24)

Board ruling D-093 (3) (2026-11-19): each NFR-SAF suite is split per release, so no gate asks for a feature of a later release. "Rig" means E1/E3 (JVM, product fault-injection server); "device" means E4. Every case below is P0 and a release blocker for the release named (Quality_Acceptance_Standards §1).

| NFR | R1a | R1b | R2 (R2a/R2b) | R3 | R4 |
|---|---|---|---|---|---|
| NFR-SAF-01 credentials | TC-00572 (device: secret scan, CR-1 in auto-backup, device transfer, export with and without opt-in, restore), TC-00559, TC-00987 | — | TC-01150 (device: locked vault, biometric change, vault export) | — | — |
| NFR-SAF-02 connections | TC-00573 (rig: invalid-certificate set, "allow this server once" for one download only, https→http, TLS 1.0/1.1 servers refused), TC-01139 (device: MITM, user CA, ClientHello without TLS 1.0/1.1), TC-01017, TC-00608 | TC-01084 (device: WebView file/content access off, mixed content blocked), TC-01140 (device: HTTPS tracker with invalid certificate refused) | TC-01138, TC-01021 (per-site exception as explicit opt-in with fingerprint, D-093 (1)) | TC-01141 (rig and device: served API off by default, 401 without token) | — |
| NFR-SAF-03 authentication | TC-00574 (rig: intent and add-dialog headers and cookies, per-host credentials, cross-host redirect) | TC-01142 (device: built-in browser cookies) | TC-01143 (rig and device: Basic, Digest, Bearer, netrc, URI credentials, 401/403, OAuth PKCE, device grant, presigned URLs) | — | TC-01144 (device: cloud OAuth tokens) |
| NFR-SAF-04 data protection | TC-01083 (manifest review, scripted intents), TC-01145 (device: sensitive data only in app-private storage) | — | TC-01146 (device: private folders out of the gallery) | TC-01151 (device: Private Space warning) | — |
| NFR-SAF-05 integrity | TC-00576, TC-00845, TC-00567 (update same-key and downgrade refusal, RTF-0006) | — | — | — | — |
| NFR-SAF-06 extraction and names | TC-01147 (rig and device: inbound-name containment, fixtures AN-01…AN-12; D-093 (2)) | TC-01148 (device: torrent file lists) | TC-00852 step 3 (output templates) | TC-00577 (archive suite AX-01…AX-14 at the default limits), TC-00273, TC-01149 (Metalink names) | — |

Owning-domain reports (update by D-093, BD-06 F-2): the UA-4 Authentication and Encryption Report, Android_Feasibility_Report §8 and Download_Engine_Specification ES-06 now exist and the suites above follow them; UA-3 content is in `Protocol_Transfer_Matrix_staging.csv`; the Team Q archive papers and the UA-1 compatibility matrix rows do not exist, so the AX fixtures and the default limits are re-checked when Team Q reports. *(Earlier text, history: "The owning-domain reports for these items (UA-4, UA-3, Team I, UA-7, Team Q) do not exist (Phase 2 stopped)".)*

### 6.5.1 Archive-extraction default limits and fixtures (Phase 10; Board ruling D-093 (2))

The default limits are recorded in System_Architecture §9.3 with their basis; this table repeats them for the test view. They are design defaults, not measurements.

| Limit | Default |
|---|---|
| Total expanded size | 8 GiB per archive (all levels), and never more than free space minus the margin |
| Compression ratio | 100 : 1 for the archive and for any entry, checked once expanded output passes 64 MiB |
| Entry count | 10,000 |
| Nesting depth | 0 (inner archives kept as files); 3 when deep extraction (FR-175) is on |
| Directory depth | 32 components; each ≤ 255 bytes |
| Free-space margin | larger of 512 MiB and 5% of the volume |

Archive fixtures (built for TC-00577 and TC-00273; ZIP, 7z, RAR and TAR.GZ where the format allows):

| ID | Fixture | Expected |
|---|---|---|
| AX-01 | Entries with `../` and `..\` components | Entries refused or contained; 0 writes outside |
| AX-02 | Absolute paths (`/…`) and drive letters (`C:\…`) | Same |
| AX-03 | Symbolic link pointing outside the target, then a file written through it | Link refused; 0 writes outside |
| AX-04 | Nested zip bomb (archive inside archive, e.g. 5 levels) | With deep extraction off: inner archives kept as files; on: stops at level 3 with an explanation |
| AX-05 | Quine (archive that contains itself) | Stops at the nesting or size limit; no loop |
| AX-06 | File-count bomb: 10,001 empty entries | Stops at 10,000 with an explanation; partial output deleted |
| AX-07 | Legitimate high-ratio archive below the limits: 60 MiB text log at about 20 : 1 | Extracts completely |
| AX-08 | High-ratio single entry above the limits: 2 GiB of zeros (ratio far over 100 : 1) | Stops after 64 MiB of output with the ratio message |
| AX-09 | Total size just over 8 GiB in many ordinary entries | Stops at the size limit; partial output deleted |
| AX-10 | Directory depth 33 | Entry refused with an explanation |
| AX-11 | Unicode, Arabic and RTL-override entry names; a name over 255 bytes | Names stored exactly or shortened safely; the real extension visible (NFR-RTL-07/-08) |
| AX-12 | Nesting depth 4 with deep extraction on | Stops at level 3 |
| AX-13 | Archive whose declared expanded size exceeds free space minus the margin | Refused before extraction |
| AX-14 | Two entries that map to the same sanitised name | Second one renamed; nothing overwritten |

Inbound-name fixtures (built for TC-01147, TC-01148, TC-01149 and TC-00852 step 3):

| ID | Name pattern |
|---|---|
| AN-01 | `../x` and `../../x` |
| AN-02 | `..\x` |
| AN-03 | Encoded separators: `%2F`, `%2e%2e%2F` |
| AN-04 | Absolute path to shared storage (`/sdcard/x`) |
| AN-05 | Absolute path into the app's own data directory |
| AN-06 | Drive letter (`C:\x`) |
| AN-07 | Reserved device names: CON, NUL, AUX, COM1, LPT1 (with and without extension) |
| AN-08 | Control characters including NUL |
| AN-09 | Trailing dot or space |
| AN-10 | Component longer than 255 bytes (Arabic) |
| AN-11 | Bidi override hiding the extension |
| AN-12 | Name equal to an existing file in the target |

### 6.7 Format handling

Quality standard 10 needs a reference corpus built from the File_Format_Registry (FMT- IDs). That registry has a header only (Phase 2 stopped), so the corpus and the detection-rate threshold **cannot be fixed now**. Until then: HLS/DASH merge fixtures (duration within one segment of the manifest) and the HTML-instead-of-file check (100%) are testable and are in the inventory (FR-305, FR-333, B3 FRs).

## 7. Test environments

| ID | Environment | Contents | Used by | Source |
|---|---|---|---|---|
| E1 | Developer JVM | Pure core modules; unit and property tests | L1 | ADR-001 |
| E2 | CI | Build, L1, short L2, L7 (JVM transports), L9 automated, L11; emulators API 26 and API 36 | Every merge | BP §7.1; Quality_Acceptance_Standards §3 |
| E3 | Rig lab | Product fault-injection server; HTTP/2 server; SOCKS5 and CONNECT proxies; local tracker and DHT test network; network shaper; echo server | L2, L7, nightly | §3; FR criteria |
| E4 | Device lab | Device matrix §5; packet capture (PCAPdroid or rooted tcpdump); SD/OTG media; traffic counters | L3, L4, L7, L9 manual | BP §7.2 |
| E5 | Power-cut bench | Removable-battery device or dev board; cheap device | L5 | DEVICE_SPIKE_REQUESTS S2 |
| E6 | Soak bench | One device per reference manufacturer; log collection | L6 | BP §7.1 |
| E7 | Performance lab | Devices D1–D3; profiles N1–N5; servers S-rig, S-cdn, S-cap, S-h2; ADM, 1DM, FDM, Chrome installed from official sources | L8 | Performance_Standards §2 |
| E8 | Beta population | Size stated with every stability figure; the build plan's ≥ 200 testers for R1 is not assumed under D-077 (see below); opt-in crash reports (NFR-PRIV-03) | PS-11 | BP §5.3 exit 6; ADR-014; D-077; review C-2 |
| E9 | Usability sessions | Target users; TalkBack users | L12 | UI_UX_Specification §9 |

Distribution of test builds (correction round 3, D-077: no Google developer registration): test builds are direct APKs. Today unregistered apps install outside the enforcement countries (from 30 Sep 2026; Google names Indonesia, Singapore and Thailand, our files also Brazil — conflict RT-OBJ-019). Once verification applies to a tester's certified device, the tester needs ADB or the one-day advanced flow, and updates fail while the flow is off; free limited distribution reaches at most 20 devices and still needs an Android Developer Console account without ID or fee (`07_FEASIBILITY/Distribution_Options.md` F5, F7; sponsor to confirm that reading). A ≥ 200-tester beta is therefore planned before the global phase or not at all; the updater-refusal and install-help cases TC-01102 and TC-01103 run on every release. The earlier sentence "after global enforcement it needs a registered package" no longer applies.

## 8. Entry and exit criteria per release (test view)

Release-level gates are in Development_Roadmap §4; this table states what testing needs.

| Release | Test entry | Test exit |
|---|---|---|
| R0 | Phase 11 approved | Spike verdicts filed; product rig rebuilt with the §3.2 catalogue and negative controls; CI gates L11 green on an empty skeleton; device matrix procured (or gaps recorded); PS thresholds fixed from S18; ADM parity list signed (it feeds the ADM-parity case of each P0 FR: 87 after round 3 — 66 R1a, 20 R1b, 1 R4) |
| R1 (R1a, then R1b; Development_Roadmap §4.2, §4.2b) | R0 exit; R1a freeze conditions F-a…F-d met (Development_Roadmap §4.2); test cases of R1 FRs refined from PLANNED to READY (steps and fixtures complete); every P0 criterion has a designed case (done in design: 330 of 330 in round 2; 320 row-named P0 criteria after round 3; the 2 PARTIAL older matches FR-074.1 and FR-046.1 completed in the sync pass, NF-5) | The active P0 cases of the 86 P0 FRs (one or more per P0 criterion, 330 criteria) and the 7 R1 innovation cases executed with records; every NFR test case in R1 scope passed (absolute ones at 100%); **§24 cases per release (§6.5; D-093 (3)): R1a exit — TC-00572, TC-00559, TC-00987, TC-00573, TC-01139, TC-01017, TC-00608, TC-00574, TC-01083, TC-01145, TC-00576, TC-00845, TC-00567, TC-01147 (file-name containment, D-093 (2)); R1b exit — TC-01084 (WebView checks; moved here from R2b by D-093, because the built-in browser ships in R1b), TC-01140, TC-01142, TC-01148;** defect tests TC-00602…TC-00608 green; RT-1 green; 10,000 kill cycles; 200 power cuts on 3 devices; 72 h soak on Pixel, Samsung, Xiaomi; TalkBack pass in Arabic and English; PS thresholds met; beta ≥ 200 testers with PS-11 met; 0 open blocker and 0 open critical defects |
| R2a | R1 exit; S10, S20 verdicts; held rows (D-079) enter only when DT-002 confirms them | P1 test cases of the 79 R2a FRs (425 rows; sync pass — 99 FRs / 691 rows in round 2) designed (OUTLINE and facet-only P1 cases completed) and executed; RT-1 for SOCKS5 and authenticated proxies; NFR-DATA-01 with multi-network; performance comparison published; R1 regression green |
| R2b | R1 exit; FR-305 accepted; S5 verdict; held rows (D-079) enter only when DT-002 confirms them | P1 test cases of the 40 R2b FRs (223 rows; sync pass — 71 FRs / 708 rows in round 2) designed (OUTLINE and facet-only P1 cases completed) and executed; PS-24 capture rate; WebView checks already passed at the R1b exit (TC-01084, regression only; moved by D-093); incognito inspection; §24 R2 cases TC-01150, TC-01138, TC-01021, TC-01143, TC-01146, TC-00852 step 3 (whichever of R2a/R2b ships the feature); FR-332 (N-002) case; R1 and R2a regression green |
| R3 | R2a and R2b exit; P2 group FRs split into row-level criteria (D-083 (2): written when scheduled) | New test cases written for R3 FRs (none exist yet); AriaNg compatibility; 50-site grabber set; NFR-SAF-06 suite 0 escapes at the default limits (TC-00577, TC-00273, fixtures AX-01…AX-14, §6.5.1) and Metalink names contained (TC-01149); served API TC-01141; Private Space warning TC-01151; 72 h soak with API server |
| R4 | R3 exit; lawyer opinions; S4, S12 verdicts | Test cases written for R4 FRs; extractor reference-site run (list needs the Phase 2 compatibility matrix, ON-2); 72-hour extractor-fix delivery measured; three third-party plug-ins via SDK; cloud OAuth tokens TC-01144 |
| R5 | R4 exit; success and correctness measures defined per innovation | Test cases written for R5 FRs; beta measurement per innovation; usability ≥ 10 Yemeni users per feature at the §6.6 rate |

## 9. Test case inventory

### 9.1 What was written

The table below is the **original** inventory of 617 cases (before correction round 1). *Sync pass: the staging CSV now has 1,117 cases (767 PLANNED, 49 HELD, 301 RETIRED); the next sentence gives the final-check state.* State of the staging CSV at the final check (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1): 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance (*sync pass: now 77 FRs — 25 P2, 30 P3, 22 P4 — and the deferral is ruled by the Board in D-083 (2)*). 300 of 381 FRs cite cases. No case has been run. See W7 and "Test design status (correction round 2)".

File: `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` (staging, not the live inventory; Research_Standards rule on registries, FAST_TRACK_BRIEF rule 2).

| Range | Count | Covers | Rule |
|---|---|---|---|
| TC-00001…TC-00501 | 501 | 84 P0 FRs: one case per FR acceptance facet (232) plus one ADM-parity and device-coverage case (U1, U4) each (84); 185 P1 FRs: one combined case each (185) | Facets are the FR's own category criteria (Functional_Requirements §6), copied verbatim into `expected_result` |
| TC-00502…TC-00577 | 76 | Every NFR (REL, PERF, BAT, DATA, STO, A11Y, RTL, L10N, PRIV, COMP, LEG, SAF) | `expected_result` is the NFR's own measure |
| TC-00578…TC-00601 | 24 | PS-01…PS-24 measurement procedures | Threshold rule from Performance_Standards §3 |
| TC-00602…TC-00608 | 7 | The seven defects in SPIKES/SUMMARY.md | Regression tests; P0 |
| TC-00609…TC-00617 | 9 | P3 innovations pulled into R1/R2: FR-318, FR-319, FR-327…FR-331 (R1), FR-332, FR-333 (R2) | Needed by the R1 and R2 gates |
| **Total** | **617** | 269 of 269 P0/P1 FRs; 76 of 76 NFRs; 24 PS; 7 defects; 9 innovations | All status PLANNED |

Column use: `related_feature_ids` holds the FR ID and its baseline row IDs (or the NFR, PS or defect ID); `priority` is the requirement priority (P0/P1; NFR and PS cases are P0 when the target is absolute or a release blocker, P1 when the threshold waits for S18); `origin_source_ids` cites document and section, because the live `SOURCE_REGISTRY.csv` holds only the directive files (SRC-00001…00007) and the import package's proposed IDs are unverified; `notes` carries the FR title, release, rows to re-check (evidence "likely"/"unverified") and the §24 items that apply.

### 9.2 Known weaknesses of the inventory

| # | Weakness | Handling |
|---|---|---|
| W1 | Phase 8 gave every FR of a category the same category criteria, so some pairings are odd (e.g. FR-108 "Ad blocking" carries the incognito and WebView-hardening facets of every B2 FR) | Kept faithful to the FR text; the Phase 8 re-run should write row-specific criteria; cases are refined from PLANNED to READY before execution |
| W2 | P1 FRs have one combined case each | Split into one case per facet when the FR is scheduled (R2a/R2b test entry) |
| W3 | P2, P4 and R5/R5+ P3 FRs have no case | Written when scheduled (Functional_Requirements §1: P2/P4 criteria detailed when scheduled) |
| W4 | Thresholds that need S18, S5, S4 etc. are named by PS- ID, not number | Fixed in R0 |
| W5 | Format corpus and extractor site list do not exist (Phase 2) | §6.7; ON-2 |
| W6 | The ADM parity cases depend on the R0 ADM device inventory | SP-9 |
| W7 | Before correction round 2, the 467 new cases (TC-00618…TC-01084) restated the criterion with one generic step template, and "covered" meant "a case row exists". Round 2 rewrote 465 of them and added TC-01085…TC-01099; now 0 template cases remain, P0 330 / 330 designed, P1 about 183 / 200 designed, 13 OUTLINE, 4 facet-only (FR-041, FR-087, FR-168, FR-283), 81 P2–P4 FRs without a case, none run | An OUTLINE or facet-only case is not counted as a designed test in any gate (§8) |

### 9.3 Traceability

Requirement → test: `related_feature_ids` and `notes` of the staging CSV. Test → requirement → dependency: Dependency_Map §9 (FR rows) and §8.3 (NFR rows). Release → test exit: §8 above.

## 10. Defects and severity

Severity follows Quality_Acceptance_Standards §1: **Blocker** — any data loss or silent corruption; any NFR-SAF failure; crash or ANR in a P0 flow; TalkBack cannot complete a P0 flow; bytes on a forbidden network. **Critical** — a P0 row failing on one reference manufacturer; a first-class RTL defect. A release ships with 0 open blockers and 0 open critical defects; a critical defect may be accepted only through the exceptions register with a reason, an owner and a fix release. Every defect class found by a spike or in the field becomes a permanent regression case (as TC-00602…TC-00608 do now).

## 11. Roles

| Role | Responsibility | Source |
|---|---|---|
| CQO | Owns this plan, gates and the exceptions register; signs P0/P1 acceptance | Quality_Acceptance_Standards §1 |
| Team K | Performance lab, PS thresholds | Performance_Standards |
| Team H | TalkBack, usability, Arabic text | UI_UX_Specification; NFR-A11Y |
| Chief Architect (BD-06) | §24 essential-safety check at each gate | Research_Standards §24 |
| QA and release engineer (team of four) or developer plus part-time tester (solo) | Rig, device matrix, soak, gates | BP §11.1 |
| Sponsor | Device tests, beta recruitment, power-cut bench if no lab exists | DEVICE_SPIKE_REQUESTS; Research_Standards §14 |
| Independent reviewer | Review of this plan and of each gate's evidence | Research_Standards §15; D-028 |

## 12. Open items

| # | Item | Needs |
|---|---|---|
| Q-T1 | Task-success rate (§6.6) | Sponsor and Team H confirm or replace the proposal |
| Q-T2 | Device farm reachable from the sponsor's location. Firebase Test Lab is deprecated with full shutdown on 30 Sep 2027 (`07_FEASIBILITY/Cost_Infrastructure_Assessment.md` §2, price page fetched 2026-11-18), so it can serve R0–R1 at best; Huawei and Tecno coverage NOT INVESTIGATED (review C-14) | Sponsor (BP §7.2) |
| Q-T3 | Common phone models in Yemen | Sponsor Q3 |
| Q-T4 | Huawei in the matrix | Sponsor Q7 |
| Q-T5 | Format corpus and extractor reference-site list | Phase 2 deliverables (ON-2) |
| Q-T6 | Product fault-injection server built and its negative controls passing | R0 |
| Q-T7 | Independent review of this plan and the inventory | Research_Standards §15 |
| Q-T8 | ~~Sponsor acceptance of deferring P2–P4 criteria and tests (N-6)~~ — closed by Board ruling D-083 (2) (sync pass) | — |

## Test design status (correction round 2)

Date 2026-11-18 · Owner: test design team (CQO with Team K) · Status: DRAFT — fast track D-075, not yet reviewed · Answers re-review finding N-1 / F-3 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md` §3.4). These are test **designs**: no case has been executed, and every threshold comes from the FR criterion or the PS row it cites.

| Measure | Before (re-review) | After | How counted |
|---|---|---|---|
| P0 criteria with a real test design | 16 GOOD + 11 PARTIAL of 330 (299 restated with the generic template; 4 POOR matches) | 330 / 330 | Python: every row-named P0 criterion has at least one active case whose notes name it and whose steps are not the template; the 299 template cases rewritten; 4 POOR matches replaced; 11 PARTIAL matches given a case for the missing part |
| P1 FRs with a real test design | 34 / 200 (older cases, quality not re-graded) | about 183 / 200 (153 round-2, 30 older specific; the earlier "187" counted 4 FRs — FR-041, FR-087, FR-168, FR-283 — whose only cases are older generic facet cases; final check NF-1/NF-3) | 166 template cases rewritten; 13 of them are only an outline (option-by-option checklist whose probe list is still to be enumerated, marked `OUTLINE` in the notes: TC-00753, -00758, -00804, -00811, -00821, -00823, -00836, -00837, -00839, -00950, -00968, -00969, -01011) |
| Cases with the generic four-step template | 465 | 0 | Notes "Steps are generic" and steps starting "1. Prepare the fixture or device state named…" |
| Active cases sharing identical steps text | 24 groups among older facet cases | 0 | 62 older cross-cutting facet cases copied per FR are now scoped to their own FR rows |

**Inventory:** 1,099 rows; 805 active (PLANNED), 294 RETIRED. Changes this round: 465 cases rewritten in place (IDs kept); 15 new cases TC-01085…TC-01099; 4 cases retired (TC-00152, TC-00209, TC-00313, TC-00400: they do not test the criterion they were aligned to; each names its replacement). Each rewritten case gives concrete preconditions (device class D1–D3, network N1–N5, fault profile of the product rig built on the spike S2 design, file sizes), numbered steps for that criterion, what is measured and the pass threshold, the failure mode it catches, and an environment E1–E9.

**Still open:**
- Done: `Functional_Requirements.md` cites TC-01085…TC-01088 (FR-083, FR-110, FR-194, FR-242) and, since the final-check sync, TC-01089…TC-01099 in their FRs.
- 4 P1 FRs (FR-041, FR-087, FR-168, FR-283) have only older generic facet cases and need their own design.
- The 13 P1 outline designs need their per-option probe list before execution.
- The 62 scoped facet cases remain shared cross-cutting tests (one method applied to several FRs); several fit their FR loosely (e.g. TC-00014 "real connection count" under FR-004 Integrity) and should be reviewed.
- 81 P2/P3/P4 FRs still have no case (re-review F-3), not in scope of this round. *Sync pass: 77; deferred by D-083 (2) until each row is scheduled.*
- Thresholds marked "fixed after Sx" in the PS rows (PS-07, PS-13, PS-14 tolerance, PS-18) remain open; the cases cite them and cannot pass or fail until they are set.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- `Test_Case_Inventory_staging.csv` amended (counts unchanged: 1,099 cases, 805 active, 294 retired; parsed with Python `csv`: 13 fields per row, IDs unique). No case tested only an excluded item, so none was retired. TC-00069 and TC-00672: A-0266 removed from related rows. TC-00116: A-0342 removed, refusal facet (e) added. TC-00832: user-supplied key (B-0358, held for legal review) replaced by the served clear-key case plus DRM-signal refusal. TC-00840: "view key details" step removed (ODM-0974 held). TC-00260: note only. TC-00570 (release blocker) extended to NFR-LEG-03 (code and configuration review for circumvention paths in the core and the Extractor Pack). Each changed row carries "CIRCUMVENTION CORRECTION 2026-11-18" in its notes. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.


## Correction log — correction round 3 (PR with CQO, 2026-11-18)

| Change | Where |
|---|---|
| Inventory updated for correction round 3 of Phase 8 (re-sync with the 18:34 master, D-079, Red Team objections): 56 active cases amended (rows removed or re-pointed to survivors, FR moved; each note says what changed; 8 of them changed priority with their FR); 7 retired with a reason (TC-00461, TC-00493: 1DM+ permission names now APK annex; TC-00620, TC-00621: A-0018, A-0019 are claims, not features; TC-01015: C-0368 is a principle; TC-01058: C-0515 excluded; TC-01060: parent FR-304 emptied); TC-01025 and TC-01052 kept and re-pointed to FR-269 as the NFR-PRIV-06 manifest-diff check; 49 cases set to HELD because every row they test is held under D-079; 17 new cases TC-01100…TC-01116 (C-10 retry persistence, C-11 Classic/Smart, D-077 updater refusal and distribution, N-107 delta update, N-022 waste meter, N-062 display part, 9 cases for new baseline rows including the first cases of two P2 FRs). None deleted; CSV checked with Python `csv` (13 columns, 1,116 unique IDs) | `Test_Case_Inventory_staging.csv` |
| D-077 test-build distribution; beta population E8 | §7 |
| Firebase Test Lab shutdown date (review C-14) | §12 Q-T2 |
| Canonical inventory path (RT-OBJ-021) | header |
| D-078: OD-4 marker in §2 now reads "approved by the sponsor in D-078" | §2 |
| Not changed: §8 and §9 figures of the final-check sync; they are superseded by the header counts of this round | — |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| D-083 (2): P2–P4 row-level criteria and tests deferred until each row is scheduled; recorded in header, §8 R3 row, open items (Q-T8 closed), design-status list | Header, §8, §12, Test design status |
| NF-5: TC-00137 now performs and checks every reorder operation of FR-074 criterion 1; TC-00074 now compares each completed file's SHA-256 with a reference list (FR-046 criterion 1). Both notes say so | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` |
| D-083 (1): new case TC-01117 for FR-324 (N-111, P1 R2): hash and signing-certificate verdicts on fixtures, offline; no malware verdict | Inventory |
| NF-2: re-checked with grep — no tamper-monitoring row remains in Release_Strategy (removed in the final-check sync); nothing to remove | Release_Strategy §2.1, §2.2 |
| §8 counts re-synced: 87 P0 FRs (66 R1a, 20 R1b, 1 R4); R2a 79 FRs / 425 rows; R2b 40 FRs / 223 rows; R1a freeze conditions referenced | §8 |
| Inventory checked with Python `csv`: 1,117 rows, 13 fields each, IDs unique; PLANNED 767, HELD 49, RETIRED 301 | Companion file |
| §9.1 "Current state" sentence marked as the final-check state; current count added | §9.1 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| Inventory: 1,138 cases, 787 PLANNED, 49 HELD, 302 RETIRED (TC-01138 new for S-0102; ODM-0859 removed from TC-00122, TC-00710). Older counts in §8 and later sections are history | header, §8 |
| Release-entry rows: R2b gains one P1 case (FR-141); R3 still has no case (D-083 (2)); S-0014, S-0021 need none until counsel allows them | §7 |

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where | BD-06 fix |
|---|---|---|
| §24 suites split per release; 13 new cases TC-01139…TC-01151 (R1a: TC-01139, TC-01145, TC-01147; R1b: TC-01140, TC-01142, TC-01148; R2: TC-01143, TC-01146, TC-01150; R3: TC-01141, TC-01149, TC-01151; R4: TC-01144); TC-00572, TC-00573, TC-00574, TC-01083 limited to their R1a part; TC-00559 to CR-1 | §6.5, inventory | F-1, F-5, F-6, F-8, F-12 |
| Default archive-extraction limits and fixtures AX-01…AX-14, AN-01…AN-12 | §6.5.1 (new) | F-11, F-13 |
| TC-01084 moved from the R2b exit to the R1b exit; §24 case lists per release added to the R1, R2b, R3 and R4 exits | §8 | F-4, F-5 |
| TC-00266, TC-00275 RETIRED (mis-mapped extraction suites); TC-00577 gains nesting-depth and high-ratio fixtures; TC-00852 gains template containment; TC-00669, TC-01138, TC-01021 to the D-093 (1) rule; TC-00576 provenance step per release; TC-00567 RTF-0006 | inventory | F-3, F-9, F-10, F-12, F-13 |
| Stale note on missing owning-domain reports replaced | §6.5 | F-2 |
| Inventory checked with Python `csv`: 1,151 rows, 13 fields each, IDs unique; PLANNED 798, HELD 49, RETIRED 304; none deleted | Companion file | — |


## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Current-count block: master SHA-256 `bc829411…996a7a00` (current as of 2026-11-18, D-091) → `ba17d035…1a6889cb` (IR7-01 rebuild, 2026-11-19); classes and baseline 1,271 added; test cases 1,138 (787 / 49 / 302) → 1,151 (798 active, 49 held, 304 retired; D-093). Final_Independent_Review_3.md IR8-04 | count block at top |
