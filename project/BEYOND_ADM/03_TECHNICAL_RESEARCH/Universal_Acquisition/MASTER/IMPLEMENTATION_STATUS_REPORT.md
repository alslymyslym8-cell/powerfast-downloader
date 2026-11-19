# Implementation Status Report — Universal Acquisition (project-wide)

| Field | Value |
|---|---|
| Directive | Universal Acquisition Master Directive §20.3 item 39, §24 last two rules ("report actual tested coverage and distinguish it from the total discovered technology landscape") |
| Decision | D-105 (c) — research deliverables, honest statuses |
| Owner | UA research lead (D-105 (c)) |
| Date | 2026-11-19 |
| Status | DRAFT — NOT INDEPENDENTLY VERIFIED (Research_Standards §15). Numbers are produced by `tools/build_*.py` from the files named; re-run to refresh |
| Evidence used | GitHub Actions results of the private product repository read with `gh run list` on 2026-11-19 ~05:30Z (SRC-01010); test sources of the branches (SRC-01011…SRC-01014); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv`; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`; the 17 MASTER registries of this folder |
| Related module report | `:discovery` keeps its own module-level report (`docs/IMPLEMENTATION_STATUS_REPORT.md` on branch `r1a-discovery`); this file is the project-wide view |

**ملخص عربي.** هذا التقرير يفصل بين ما بُني واختُبر فعلاً وبين حجم المشهد التقني الكامل. لا توجد اليوم أي قدرة «مدعومة بالكامل» (Fully Supported): لم يُشغَّل أي اختبار وظيفي من مخزون الاختبارات على جهاز أو مختبر، ولا يوجد إصدار APK يحوي هذه الوحدات. الموجود هو كود على فروع المشروع اجتازت اختباراته JVM في GitHub Actions: محرك HTTP المجزّأ مع الاستئناف، ووحدة الاكتشاف :discovery (توقيعات، ملفات بث، سبع فئات حماية، تقارير الموارد المجهولة)، ومحلّلات HLS/DASH وتنزيل المقاطع في :streams-core، ومنطق المتصفح (التصنيف والتجميع)، ومنطق التورنت. لذلك أعلى حالة مستخدمة في السجلات هي «مدعوم جزئياً» (Partially Supported) أو «اكتشاف فقط/تحليل فقط». من أصل 435 صيغة في سجل الصيغ: 388 لها تعرّف مختبر باختبارات اصطناعية، و0 مدعومة بالكامل.

## 1. Rule used for every status

| Evidence available | Highest §22 status used | Why |
|---|---|---|
| Functional test of `Test_Case_Inventory` passed on the rig/emulators, code in a released build | Fully Supported | Directive §22 "passed its required functional tests" |
| Code on a project branch whose JVM tests passed in CI | Partially Supported (capability); Detection Only / Analysis Only (resource as a whole, when retrieval is missing) | "important limitations remain": synthetic or localhost fixtures, no device run, not integrated |
| Code on a branch without a passing test, or no code | Unsupported | "No implementation currently exists" (in working, tested form) |
| Protected by DRM / access control | Protected / Not Downloadable | NFR-LEG-01, NFR-LEG-03, Circumvention_Exclusions |
| Needs a vendor SDK / special hardware | Requires External Dependency / Requires Specialized Hardware | §22 |

The `:discovery` module's own registries self-report "Fully Supported" for 38 capabilities (scheme recognition, some encryption-signal detection, HTTP transfer) on the strength of JVM tests. These registries cap them at "Partially Supported"; every difference is listed in `STATUS_RECONCILIATION_D105.csv` for a Board ruling on the rule.

## 2. What exists and passed its tests today (JVM, CI)

| Branch (latest green CI run) | Module | Test functions (annotations counted in the checkout) | What the tests prove | What is not proven |
|---|---|---|---|---|
| `r1a-engine` (run 44461519636, 5d321ad) and `main` (44462646973, 559d8d7) | `:core`, `:downloads` | 65 + 5 | Segmented HTTP/1.1 transfer byte-exact under injected faults; resume after repeated SIGKILL of a child JVM; journal torn-slot recovery; HTTP/2 never multiplexes segments; SOCKS5 with auth, fail-closed proxy, no local DNS; read-timeout and speed-floor watchdogs; back-off 2–60 s and retry budget; rate limiter; Content-Disposition (RFC 6266/8187), name sanitising and path containment; MD5/SHA-1/SHA-256/SHA-512 checks; captive-portal guard; header-injection rejection; FIFO queue | Android process death (emulator power-cut workflow exists, last device-test run failed: 44461366426), public-server TLS, device storage back-ends |
| `r1a-discovery` (44464971173, 92ad0de) | `:discovery` | 196 annotations incl. dynamic test factories | 471 signature rules each match synthesised bytes and refuse truncated input; ZIP/OPC/ODF structure detection; text sniffing; HLS/DASH/Smooth/HDS first look; seven protection classes; URL classes (presigned, CDN, magnet v1/v2/hybrid, ed2k, data/blob, IPFS, real-time schemes); redaction; unknown-resource report; adapter registry; capability separation; registry consistency (DASH-IF system IDs) | Real-file corpus (proposed TC-01152…TC-01162), integration in the R1a probe |
| `r1b-streams` (44461465980, a92a856) | `:streams-core` | 38 | HLS/DASH parsing (variants, renditions, keys, LL tags, templates, timelines, sidx), quality modes, codec-based output container, manifest validation, segment journal, TS join, pause/resume of missing parts, crash resume with torn journal, AES-128 clear-key decryption with the playlist's own key URI, DRM in init segment stops the job, subtitle side file | Media3 remux on device, live recording, real CDNs; AES-128 path still referred to counsel (FR-149) |
| `r1b-browser` (44462917778, 131d009) | `:browser` | 51 | MIME-then-extension classification; grouping of variants/segments/renditions under the master; byte-range collapse; non-media binaries ignored; seven classes and DRM propagation; SourceBuffer codecs; cookie hand-off only with consent; protected items never handed over; hosts-list ad blocking; address input | WebView capture rate (spike S5 plan exists: `docs/S5_Capture.md`), service-worker coverage |
| `r1b-torrent` (44460843661, a1aa6aa) | `:torrent` | 30 | Magnet parsing v1/v2/hybrid, priorities, seeding rules (metered stops by default), hostile paths contained, proxy fail-closed rules, UDP trackers dropped behind a proxy, resume record, piece-map downsampling; wrapper choice libtorrent4j 2.1.0-38 recorded in `docs/S3_Torrent_Wrapper.md` | No libtorrent transfer, DHT/PEX/LSD or swarm test has run |

Nothing in this table has run as a functional test of `Test_Case_Inventory_staging.csv` (1,151 cases: 798 planned, 49 held, 304 retired) or of the 82 cases proposed here (`proposed_test_cases_D105.csv`, TC-01152…TC-01233).

## 3. Tested coverage against the discovered landscape

Counts are rows of the D-105 registries (`overall_status` column). "Partially Supported", "Detection Only" and "Analysis Only" here all rest on JVM/CI evidence only.

| Registry | Rows (landscape) | Fully Supported | Partially Supported | Detection Only | Analysis Only | Protected / Not Downloadable | Requires Ext. Dep. / Auth. / Hardware | Unsupported / N/A |
|---|---|---|---|---|---|---|---|---|
| Formats (`MASTER_FORMAT_REGISTRY`) | 435 | 0 | 388 (identification) | — | — | — | — | 47 |
| Extensions | 1,958 | 0 | 564 | — | — | — | — | 1,394 |
| MIME types | 3,327 | 0 | 296 | — | — | — | — | 3,031 |
| File signatures | 1,757 (1,287 Tika rules + 470 shipped `:discovery` rules) | 0 | 470 | — | — | — | — | 1,287 |
| Media containers | 30 | 0 | — | 29 | — | — | — | 1 |
| Video codecs | 71 | 0 | — | 9 | — | — | — | 62 |
| Audio codecs | 56 | 0 | — | 16 | — | — | — | 38 + 2 N/A |
| Transfer protocols | 100 | 0 | 3 (HTTP/1.1+HTTPS, HTTP/2 policy, SOCKS5) | 17 | 6 | — | 3 | 71 |
| Streaming technologies | 38 | 0 | 2 (HLS, DASH) | 11 | 6 | 1 (RTMPE) | 3 | 15 |
| Manifests | 28 | 0 | 2 (+10 detection-level rows counted as Partially) | 8 | 2 | — | — | 6 |
| Media segments | 38 | 0 | 23 | 1 | — | 1 | — | 13 |
| Browser resource types | 31 | 0 | 14 | — | — | 1 (EME) | — | 16 |
| Encryption schemes | 25 | 0 | 2 (AES-128 HLS, TLS) | 7 | — | 4 | — | 12 |
| DRM systems | 33 | 0 | — (detection Partially for 27) | — | — | 29 | — | 4 |
| Archives | 38 | 0 | — | 36 | — | — | — | 2 |
| Specialised categories | 23 | 0 | — | — | — | — | — | 23 |
| Adapters and engines | 50 | 0 | 14 | — | 1 (torrent) | — | — | 35 |

**Headline:** 0 of 2,970 feature-database rows and 0 of the registry capabilities are Fully Supported; the HTTP(S) engine, the discovery core, HLS/DASH stream logic, browser classification and torrent logic are Partially Supported on JVM evidence. 100% of discovered items are *registered*; that is not support (Directive §24).

## 4. Feature-database view (product scope)

| Release (Feature_Prioritization.csv) | Rows | Rows with any passing JVM test (approximate, by the module that owns them) |
|---|---|---|
| R1a | 343 | engine-core rows of FR-001…FR-006, FR-031, FR-032, FR-034, FR-073, FR-246, FR-348 (code on `r1a-engine` / `main`) — no row is accepted as done until its TC passes |
| R1b | 100 | torrent, browser, streams rows partly coded on `r1b-*` branches |
| R2 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97, held 665, legal review 18 | — | none |

The D-105 gap analysis adds 64 proposed rows (S-0108…S-0171); 90 gap items marked NEW already have code on a branch (`code_state_on_branches` column) — they are NEW only because the feature database has no row for them yet.

## 5. Failed or pending runs (not hidden, §25)

| Run | Branch | Result |
|---|---|---|
| 44461366426 | `powercut-emulator` "Device tests (emulator)" | failure (2026-11-19T04:53Z) — emulator power-cut workflow; analysis belongs to R0 |
| 44457104029 | `r1b` | failure (base branch, e453b38) |
| 44457811642, 44455114906 and earlier | `r1a-engine`, `main` | failures fixed by later green runs (listed in `gh run list`) |
| `r1a-discovery` 6806118 | newer local commit | CI result not read at generation time; statuses use 92ad0de |

## 6. Increment report template (Directive §25, nine items)

Every development increment that changes a registry status must report: 1 what was implemented; 2 modules changed; 3 tests passed (run IDs); 4 tests failed; 5 what remains incomplete; 6 new dependencies (and their row in `MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx`); 7 compatibility issues; 8 known limitations; 9 next steps. Then update `tools/evidence.py` and re-run `tools/build_registries.py`, `build_gap.py`, `build_backlog.py`, `build_xlsx.py`.

## 7. Reports of §20.2 not produced yet

| Report | Why not | Needs |
|---|---|---|
| MASTER_BROWSER_DETECTION_TESTS.xlsx | No browser detection test has run on a WebView page set | Spike S5 / proposed TC-01188…TC-01199 run on emulators (D-100) |
| MASTER_DRM_TEST_REPORT.xlsx | The authorized DRM lab does not exist | R4 lab (DRM_RESEARCH_ARCHITECTURE.md), proposed DRM cases TC-01212…TC-01218 |
| MASTER_REGRESSION_TEST_REPORT.xlsx | No post-integration regression run of the full suite exists; only per-branch CI | `integrate` branch full suite + emulator suites (proposed TC-01229) |
