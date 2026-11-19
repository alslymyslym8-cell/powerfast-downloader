# Dependency Map — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD (Deliverables_Map.md, "Dependency map (Part 1 §11)") |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-091 (2026-11-18): §9 release and safety cells of 9 FRs re-read (FR-021, FR-062, FR-063, FR-101, FR-141, FR-158, FR-175, FR-279, FR-290); FR-385…FR-387 dependencies reviewed by hand (the D-088 copies from same-category FRs were wrong); §11.1 re-run (383 active FRs). Earlier: Board ruling D-088 (2026-11-18): §9 release cells of 60 FRs re-read from Feature_Prioritization.csv, FR-211 emptied, FR-385…FR-387 added (dependencies copied from a same-category FR); §11 re-run (383 active FRs). Earlier: sync pass after Phase 8 correction round 3 (PM with the Chief Architect, 2026-11-18, evening): §9 FR table regenerated for FR-001…FR-384 from the Phase 8 CSV and FR file, §11 counts re-run, D-083 (1) (FR-324 N-111 now P1 R2) and D-083 (2) applied (see Correction log — sync pass). Before that: correction round 3 (Chief Architect with RD, 2026-11-18): D-077 (S13, SP-4, CP-4 no longer require registration), D-078 markers, D-079 (1DM+-only rows held), R1 split into R1a/R1b with spikes as gates; Phases 1–7 review C-1, C-5, C-6 (FR-302), C-13, C-17; Red Team RT-OBJ-009, -012, -013 (see Correction log — correction round 3). Before that: revised after re-review (correction round 2), RD, 2026-11-18 (findings N-3, N-4, N-5, N-8, N-9 of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`: ADR-018 and ADR-019 added, split FRs reviewed by hand, counts re-run, ON-13 removed; changes listed in Development_Roadmap.md, Correction log). Earlier: aligned after correction round 1 (FR table re-run for FR-001…FR-381). Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15). **Entry condition not met:** Phase 9 is not accepted and D-075 was approved by sponsor ruling D-078. Overnight decisions OD-1…OD-8 cited here are approved by sponsor ruling D-078 |
| Inputs used | `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (column `dependencies`, `fr_id`, `essential_safety_24`) and `.md` §5; `Functional_Requirements.md` (FR-001…FR-381 after correction round 1); `Non_Functional_Requirements.md`; `Performance_Standards.md`; `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §4–§6, §9.7, §10–§13 (§13.1 "ADR / section" column used for ADR-018 and ADR-019); the 19 ADRs ADR-001…ADR-019 in `09_SYSTEM_ARCHITECTURE/ADR/`; `PROJECT_CONTROL/Overnight_Open_Decisions.md` (OD-1…OD-4 and OD-6…OD-8 approved by sponsor ruling D-078; OD-5 open until device tests); `API_Specifications.md`; `Performance_Engineering_Plan.md` §6; `SPIKES/SUMMARY.md` and each `RESULT.md`; `SPIKES/DEVICE_SPIKE_REQUESTS.md`; `/home/claude/out/build_plan.md` (cited "BP §n") §2, §5, §6, §12; Decision_Log D-075, D-076 |
| Not available | Phase 2 deliverables (dossiers, Download Engine Specification, Authentication and Encryption Report, Browser and Content Detection Architecture, File_Format_Registry rows, Website_Platform_Compatibility_Matrix rows), Phase 5 (Red Team, Risk Register), Phase 6 (Global Innovation Proposal) and Phase 7 (feasibility, legal, distribution decision): their teams were stopped at 10:16 (AUTONOMOUS_PLAN.md log). Nothing in this map is taken from them; where a requirement depends on them the dependency is listed as an open node (§7) — *Sync-pass note (2026-11-18, evening): this line describes the 11:00 state. Phases 2, 5, 6, 7 now exist as drafts (Phases_1_7_Independent_Review.md) and were used in correction round 3; the open nodes that cite them remain until their gates pass.* |
| Limits | The FR-level map is derived mechanically from the Phase 8 `dependencies` field (66 distinct strings) and mapped to modules and ADRs with the rules in §9.1, which are RD's reading of System_Architecture §4. No dependency was tested. Device tests are the spike requests in `SPIKES/DEVICE_SPIKE_REQUESTS.md`; no `PROJECT_CONTROL/DEVICE_TESTS/DT-###.md` file exists yet, so no DT- ID is cited. No diagram is used: every relation is a table row |

## ملخص عربي

(جولة التصحيح الثالثة: لا تسجيل لدى Google (D-077)، فلم يعد S13 ولا SP-4 ولا CP-4 شرطاً لأي إصدار؛ بقي فقط تجميد اسم الحزمة وحفظ المفتاح. قُسم R1 إلى R1a (نواة التنزيل) وR1b (التورنت والمتصفح والوسائط)، وصارت كل spike شرطاً للإصدار الذي يحتاجها. صفوف 1DM+ القائمة على النسخة المعاد تغليفها وحدها معلّقة (D-079).) (محدّثة بعد إعادة المراجعة، جولة التصحيح الثانية: أُضيف سجلا القرار ADR-018 (حجب الإعلانات) و ADR-019 (طبقة البروكسي) وربطناهما بالمتطلبات التي يحكمانها، ومنها FR-032 و FR-037 و FR-108 و FR-116، مع نتيجة الـ spike S16 أن عميل JDK تجاوز بروكسي SOCKS بصمت؛ وراجعنا المتطلبات المقسومة يدوياً؛ وحذفنا العقدة المفتوحة ON-13 لأن المرحلة 8 أغلقتها.) هذه خريطة الاعتمادات لوحدة التنزيل: بين الموديولات، وبين المتطلبات (FR و NFR)، وسجلات القرار المعماري (ADR)، والـ spikes، واختبارات الأجهزة، وأعمال صاحب المشروع والمحامي. كل سطر فيها له مصدر مكتوب. التغطية: المتطلبات الوظيفية الـ 381 كلها (FR-001 إلى FR-381) لها سطر اعتمادات بمصدر، والمتطلبات غير الوظيفية الـ 77 كلها، وسجلات القرار الـ 19 كلها، وكل الـ spikes. لكن الخريطة ليست «محلولة» بالكامل: عدد من المتطلبات (انظر §11) يعتمد على عقدة مفتوحة (قرار بلا ADR، أو تقرير من المرحلة 2 أو 7 لم يُكتب لأن فرقها أُوقفت، أو رأي محامٍ، أو عمل لصاحب المشروع). المسار الحرج يبدأ بأعمال صاحب المشروع (اسم الحزمة، مفتاح التوقيع، التسجيل لدى Google، رأي المحامي، جرد ADM على جهاز حقيقي) ثم اختبارات الأجهزة S2 و S6 و S1، ولا برمجة قبل موافقة المرحلة 11.

## 1. How to read this map

| Node type | ID scheme | Defined in |
|---|---|---|
| Module | name in backticks, e.g. `engine-core` | System_Architecture.md §4 (BP §3.2) |
| Functional requirement | FR-001…FR-381 | Functional_Requirements.md |
| Non-functional requirement | NFR-<group>-nn | Non_Functional_Requirements.md |
| Performance standard | PS-01…PS-24 | Performance_Standards.md |
| Architecture decision | ADR-001…ADR-019 | 09_SYSTEM_ARCHITECTURE/ADR/ |
| Spike (server workspace) | S2, S16, X2–X6 | SPIKES/<id>/RESULT.md; SPIKES/SUMMARY.md |
| Spike or device test (needs a phone, a lawyer or the sponsor) | S1–S20 | BP §6; SPIKES/DEVICE_SPIKE_REQUESTS.md |
| Release | R0, R1, R2a, R2b, R3, R4, R5, R5+ | Development_Roadmap.md §3 (R2a/R2b split by this phase) |
| Sponsor or external action | SP-n (this document only) | §6 |
| Open node | ON-n (this document only) | §7 |

Rule: "A depends on B" means A cannot be accepted (or, for an ADR, cannot leave status Proposed) before B exists or has a written verdict. Every row names its source.

## 2. Module-to-module dependencies

All rules are checked by a module-graph check in CI (System_Architecture §5; BP §3.3).

| # | From | To | Kind | Source |
|---|---|---|---|---|
| M1 | `app` | every feature module, public interfaces only | compile | System_Architecture §5 DR1 |
| M2 | `browser`, `capture`, `remote`, `torrent`, `media`, `hosters` | `engine-core`, `data`, `security` | compile; no feature-to-feature edges, events through `engine-core` | DR2 |
| M3 | `scheduler` | `engine-core`, `net`, `data` | compile; `engine-core` gets a `HostLease`, never depends on `scheduler` | DR3; API_Specifications §2.4 |
| M4 | `protocol-*`, `storage`, `net` | interfaces in `engine-core` (`Transport`, `StorageBackend`, `NetworkSelector`) | dependency inversion | DR4; API_Specifications §2.1, §2.2, §2.5 |
| M5 | `data` | `Journal` interface in `engine-core` | dependency inversion | API_Specifications §2.3; ADR-004 |
| M6 | `engine-core`, `rules`, `pipeline-core` | Kotlin stdlib, kotlinx.coroutines only (no Android) | constraint | DR5; ADR-001 |
| M7 | `plugin-host` | public interfaces of `capture`, `rules`, `pipeline` | compile | DR6; ADR-012 |
| M8 | closed core modules | no GPL/AGPL dependency (licence scan fails the build) | constraint | DR7; NFR-COMP-08 |
| M9 | core APK and Extractor Pack | published IPC contract only; no shared code | runtime (bound service) | DR8; ADR-009; API_Specifications §3 |
| M10 | every module | SQLite only through `data`; only the main process opens the main DB | runtime | DR9; ADR-016 |
| M11 | `torrent`, optional `media-ffmpeg`, optional `protocol-h3` | 16 KB alignment check | constraint | DR10; NFR-COMP-03 |
| M12 | `:browser` process | main process | bound-service messages "discovery", "request cookies for origin" | System_Architecture §6; API_Specifications §2.7 |
| M13 | `:media` process (FFmpeg, archive extraction) | main process | bound service, job in / progress out; own `mediaProcessing` FGS budget | System_Architecture §6; ADR-011; ADR-005 |
| M14 | `:sandbox` process | main process broker | bound service, declared capabilities | System_Architecture §6; ADR-012 |
| M15 | `updater` | `engine-core` (fetches updates as downloads) | compile | ADR-015 Decision item 8 |
| M16 | `remote` | `capture` validation; a live `HostLease` | runtime | ADR-013 Decision |
| M17 | `torrent` | `engine-core` rate limiter (`ADR-017`) and journal | runtime | ADR-016 Decision; ADR-017 Decision |
| M18 | every module that opens a network connection (`protocol-http`, `protocol-h3`, `protocol-ftp/sftp/smb`, `torrent`, `browser`, `plugin-host` and the Extractor Pack, `updater`, `hosters`, `sync`) | `net` `ProxyResolver` | runtime; a transport that cannot honour the resolved proxy refuses the request (PROXY_UNSUPPORTED), never connects directly | System_Architecture §5 DR11; ADR-019 Decision items 1, 4 |
| M19 | `browser` ad-block engine | core download engine (filter-list updates are downloads, so proxy, network rules and byte accounting apply) | runtime | ADR-018 Decision item 1 |

## 3. Module → ADR → gating spike or device test

| Module | ADR(s) | Decision status (ADR header) | Gated by | Source |
|---|---|---|---|---|
| `app` | ADR-001 | Proposed (rests on D-076 (a)) | S9 (Arabic text at target 36) | System_Architecture §4; ADR-001; Feature_Prioritization.md §5.1 |
| `engine-core` | ADR-001, ADR-002, ADR-004, ADR-017 | Proposed; ADR-004 pending S2/X2 and S2 device part; ADR-017 pending X4 | S2, X2, X4 (filed), S2 device part (not run) | System_Architecture §4; ADR headers |
| `protocol-http` | ADR-002, ADR-003 | ADR-003 pending S16 | S16 (filed, INCONCLUSIVE), S16 device part, S18 | ADR-003 header; SPIKES/S16/RESULT.md |
| `protocol-h3` | ADR-002 | Proposed | S20 | ADR-002 |
| `protocol-ftp/sftp/smb` | ADR-002 (library choice not a separate ADR), ADR-019 (proxy) | Proposed | — | ADR-002 Decision; ADR-019 Decision item 4; System_Architecture §11 |
| `torrent` | ADR-007 | wrapper and version pinned by S3 | S3 | ADR-007 header |
| `media` | ADR-011 | pending S11 | S11, S5 (DRM) | ADR-011 header |
| `browser` | ADR-008, ADR-018 (ad-block engine), ADR-019 (WebView proxy override) | capture limits pending S5; ADR-018 and ADR-019 Proposed | S5 | ADR-008, ADR-018, ADR-019 headers; System_Architecture §4 row 6 |
| `capture` | ADR-008; API_Specifications §4 | Proposed | S5; ADM 14.0.38 extras (API §4.3) | System_Architecture §4 |
| `pipeline` | ADR-011 | pending S11 | S11; archive library (no ADR, ON-4) | System_Architecture §4, §11 |
| `rules` | — | no ADR | — | System_Architecture §4 (Main ADR "—") |
| `plugin-host` | ADR-009, ADR-010, ADR-012 | ADR-009 legal sufficiency for counsel; ADR-010 decided by S4 | S4, S12, S17 | ADR headers |
| `storage` | ADR-006 | pending S1, S19, X3 | S1, S19 (not run), X3 (filed, INCONCLUSIVE for phones) | ADR-006 header; SPIKES/X3 |
| `data` | ADR-004, ADR-016; Database_Design | Proposed | S2, X2, S17 | System_Architecture §4 |
| `scheduler` | ADR-005 | pending S6, S7, S8 | S6, S7, S8 | ADR-005 header |
| `net` | ADR-002, ADR-019 (proxy stack; multi-network has no ADR, ON-3) | Proposed | S10, S20, X5; S16 (proxy bypass found on JVM), S16 device part (OkHttp, OT-2/OT-3), RT-1 | System_Architecture §4 row 14, §11; ADR-019 |
| `remote` | ADR-013 | Proposed | — (AriaNg compatibility untested) | ADR-013 |
| `diagnostics` | ADR-014 | hosting jurisdiction open | — | ADR-014 header |
| `updater` | ADR-015 | pending S15 | S15 (incl. refused update of an unverified app, D77-4); S13 is key custody only (D-077) | ADR-015 header |
| `security` | System_Architecture §9 (no ADR) | — | owning-domain reports (ON-6) | System_Architecture §9 |
| `sync`, `hosters` | none ("Outside Wave 1 depth") | — | lawyer review (hosters) | System_Architecture §4 rows 16, 21 |

## 4. ADR → evidence state on 2026-11-18

| ADR | Needs | Evidence now | Can it leave "Proposed"? | Source |
|---|---|---|---|---|
| ADR-001 Pure Kotlin/JVM core | D-076 (a) | Working decision in force (sponsor instruction) | Yes, at the Phase 11 gate | ADR-001; D-076 |
| ADR-002 OkHttp 5 + own segmentation | S16 device part (OkHttp never ran) | JDK client only; OkHttp could not be fetched | No: S16 device part | SPIKES/S16/RESULT.md Verdict |
| ADR-003 HTTP/1.1 multi-connection | S16 | Shown on JVM: shared HTTP/2 client = 1 TCP connection; pool per segment = N | Not yet: criterion targets OkHttp on Android | SPIKES/S16/RESULT.md |
| ADR-004 Journal write → sync → commit | S2, X2, S2 device part | 1,306 kills, 55/55 SHA-256; X2 WAL PASS; power cuts NOT RUN | No: S2 device part | SPIKES/S2/RESULT.md; SPIKES/X2/RESULT.md |
| ADR-005 Execution host | S6, S7, S8 | None (device only) | No | ADR-005; DEVICE_SPIKE_REQUESTS |
| ADR-006 Storage back-ends | S1, S19, X3 | X3 ext4 only (INCONCLUSIVE for phones) | No | SPIKES/X3/RESULT.md |
| ADR-007 libtorrent wrapper | S3 | None | No | ADR-007 |
| ADR-008 WebView behind interface | S5 | None | Decision yes (D-076); capture limits no | ADR-008 |
| ADR-009 Extractor Pack over IPC | S12, lawyer | None | No: counsel | ADR-009; BP §2.1 |
| ADR-010 yt-dlp runtime in pack | S4 | None | No | ADR-010 |
| ADR-011 Media3 first, LGPL FFmpeg | S11 | None | No | ADR-011 |
| ADR-012 Plug-in sandbox | S17 (memory) | None | Structure only; sandbox security research DEFERRED (§25) | ADR-012 |
| ADR-013 Local RPC | AriaNg test (R3 exit) | None | Yes for design; acceptance at R3 | ADR-013; BP §5.5 |
| ADR-014 Crash reporting | hosting decision (BC M22) | None | Design yes; hosting open | ADR-014 |
| ADR-015 Self-updater | S15 (S13 = key custody only, D-077) | None | No | ADR-015 |
| ADR-016 Process model | S17 | None | No | ADR-016 |
| ADR-017 Rate limiter | X4 | PASS at 0.1 s burst, FAIL at 1 s burst (JVM) | Yes with "burst ≈ 0.1 s per node"; phone accuracy is RT-5 | SPIKES/X4/RESULT.md |
| ADR-018 Ad-block engine (hosts matcher R1, adblock-rust from R2) | S5 (capture limits touch it); R2 JNI wrapper estimate; split of B-0223 (OD-6, approved by sponsor ruling D-078) | None: no engine prototyped or measured (ADR-018 Limits) | R1 part yes at design level; R2 part no (no Android binding of adblock-rust, T6 line 311) | ADR-018; System_Architecture §11 |
| ADR-019 Proxy stack (one resolver, own SOCKS5 handshake, fail closed) | S16 device part with OkHttp (OT-2, OT-3); RT-1 proxy conformance for every transport; S3 (libtorrent proxy), S5 (WebView proxy override) | S16 on the JVM: JDK `HttpClient` returned 206 while the SOCKS server saw 0 connections (silent bypass); `HttpURLConnection` with SOCKS5 auth moved 4 ranges through 4 authenticated connections, SHA-256 match; OkHttp, WebView, libtorrent, Cronet untested | No: OkHttp untested; RT-1 not run | SPIKES/S16/RESULT.md "SOCKS5"; SUMMARY defect 7; ADR-019 |

## 5. Spikes and device tests: state and what they gate

**Superseded in correction round 3 by Development_Roadmap §4.0 (spikes as gates of the release that needs them; R0 exit needs S1, S2 device part, S6, S7, S8, S18, S19 and OkHttp OT-1…OT-6 only; S3, S5, S11 gate the R1b freeze; S10, S20 R2a entry; S4, S12 R4 entry; S13 no longer a gate).** Earlier text: "Needed before" follows BP §12 group C: S1, S2, S3, S5, S6, S7, S8, S9, S16, S18, S19 need a written verdict before R1 coding; S12, S13 need a verdict or an active fallback; S4, S10, S11, S14, S15, S17, S20 need a verdict or a date before the release that needs them.

| Spike | Question (short) | Where it runs | State on 2026-11-18 | Needed before | Gates | Source |
|---|---|---|---|---|---|---|
| S1 | SAF/FUSE random-write cost | Devices + SD/OTG | NOT RUN (request filed) | R1 coding | ADR-006; NFR-STO-02/-04; PS-19; RT-4; every C4 FR and 186 R2a rows | DEVICE_SPIKE_REQUESTS S1; BP §12 C |
| S2 | Resume and journal correctness | JVM (done) + device power cut | INCONCLUSIVE (partial PASS): 1,306 kills, 55/55 match; power cuts not run | R1 coding | ADR-004; NFR-REL-01..03; PS-06..08; every A1 FR | SPIKES/S2/RESULT.md |
| S3 | Torrent wrapper on 16 KB pages, API 26 | Pixel 16 KB + API 26 emulator | NOT RUN | R1 coding | ADR-007; NFR-COMP-03; all A4 FRs (R1 basic torrent); libtorrent proxy behaviour with connection counting (ADR-019 risks) | DEVICE_SPIKE_REQUESTS S3 |
| S4 | yt-dlp on Android | 2 GB + mid-range devices | NOT RUN | R4 | ADR-010; PS-23; B3 extractor rows | DEVICE_SPIKE_REQUESTS S4; BP §12 C |
| S5 | WebView capture limits, DRM signals | 2 devices | NOT RUN | R1 coding | ADR-008; ADR-018 (ad blocking in `shouldInterceptRequest`); ADR-019 (WebView proxy override); PS-24; NFR-LEG-01; all B2 FRs (421 B2 rows in the CSV), B3 sniffing | DEVICE_SPIKE_REQUESTS S5 |
| S6 | UIDT across manufacturers | Pixel, Samsung, Xiaomi, Huawei, Oppo | NOT RUN | R1 coding | ADR-005; NFR-REL-07/-08; G2; readiness check | DEVICE_SPIKE_REQUESTS S6 |
| S7 | FGS in deep Doze, six-hour limit | Pixel 15+, Samsung | NOT RUN | R1 coding | ADR-005; NFR-REL-07; PS-18 | DEVICE_SPIKE_REQUESTS S7 |
| S8 | Swipe-away "stopped" state | Xiaomi, Samsung, Huawei | NOT RUN | R1 coding | ADR-005; B6 scheduler FRs; PS-18 | DEVICE_SPIKE_REQUESTS S8 |
| S9 | Arabic text at target 36 | Samsung, Pixel | NOT RUN | R1 coding | NFR-RTL-06; NFR-A11Y-05; every FR with UI (Feature_Prioritization.md §5.1 "All UI rows") | DEVICE_SPIKE_REQUESTS S9 |
| S10 | Multi-network binding | Device with Wi-Fi + SIM | NOT RUN | R2a | Multi-network rows (FR-036); NFR-DATA-01; PS-13, PS-15 | DEVICE_SPIKE_REQUESTS S10 |
| S11 | LGPL FFmpeg build, Media3 coverage | Build machine (NDK) + 16 KB device | NOT RUN (NDK unavailable in workspace) | R1 (Media3 merge of HLS/DASH is in R1) | ADR-011; NFR-COMP-03; B3 merge FRs | DEVICE_SPIKE_REQUESTS S11; BP §5.3 |
| S12 | IPC separation; lawyer opinion | Lawyer + prototype | NOT RUN | Before R1 coding per BP §12 A (D1 with lawyer opinion); pack work in R4 | ADR-009; NFR-COMP-08; Extractor Pack | DEVICE_SPIKE_REQUESTS S12; BP §12 A |
| S13 | Formerly "developer registration from Yemen"; **reduced to a key-custody check (D-077)**: package names frozen, signing keys generated and backed up in two places, recovery tested once. No registration attempt | Sponsor | NOT RUN | R0 exit (key custody) | Nothing is gated on registration; distribution under D-077 accepts the verification risk (Release_Strategy §4) | DEVICE_SPIKE_REQUESTS S13; D-077 |
| S14 | — | — | **UNDEFINED**: named in BP §12 C but absent from the BP §6 spike table | — | Nothing known | BP §6, §12 C |
| S15 | Self-update via PackageInstaller | Android 14–17 devices | NOT RUN | R1 (in-app updater is P0, C-0473; APK signature checked by Android: OD-4, approved by sponsor ruling D-078) | ADR-015; FR-294; C9 FRs | DEVICE_SPIKE_REQUESTS S15; Feature_Prioritization.md §3 |
| S16 | Segmentation, HTTP/2, SOCKS5 | JVM (done) + device OkHttp | INCONCLUSIVE: dynamic 7.15 s vs fixed 26.44 s (8 conns, mixed speeds); JDK client bypassed SOCKS silently | R1 coding | ADR-002, ADR-003, ADR-019; RT-1, RT-2; FR-032/FR-037 proxy and every FR whose transport must honour the proxy (§9.1 rule 8); NFR-PRIV-08, NFR-SAF-02 ("no silent bypass") | SPIKES/S16/RESULT.md; ADR-019 |
| S17 | Android 17 memory limiter | 4 GB device on Android 17 | NOT RUN | Before the release that needs it (BP §12 C); RD places it before R2a; R1's low-RAM check uses PS-21 | ADR-012, ADR-016; PS-04, PS-21 | DEVICE_SPIKE_REQUESTS S17 |
| S18 | ADM/1DM/FDM baseline and ADM settings inventory | Mid-range device | NOT RUN | R1 scope freeze | Signed ADM parity list (U4 of every P0 FR); thresholds of PS-01..05, 09, 10, 13, 16, 17 | DEVICE_SPIKE_REQUESTS S18; BP §5.2 |
| S19 | Pre-allocation and volumes | Devices with SD/OTG | NOT RUN | R1 coding | ADR-006; NFR-STO-02/-03; PS-20 | DEVICE_SPIKE_REQUESTS S19 |
| S20 | Cronet / HttpEngine network binding | Android 14+ device | NOT RUN | R2a (HTTP/3 lane) | `protocol-h3`; whether HTTP/3 and multi-network combine | DEVICE_SPIKE_REQUESTS S20 |
| X2 | Journal write cost | JVM | PASS (WAL FULL 0.53 ms p95) | done | ADR-004; Database_Design §7.1 | SPIKES/X2/RESULT.md |
| X3 | Pre-allocation, sparse files (ext4) | JVM | INCONCLUSIVE for phones | done (reference only) | ADR-006 | SPIKES/X3/RESULT.md |
| X4 | Hierarchical rate limiter | JVM | PASS at 0.1 s burst, FAIL at 1 s | done | ADR-017; PS-14; FR-016 speed limiting | SPIKES/X4/RESULT.md |
| X5 | Captive-portal HTML | JVM | PASS (simulated 200-HTML case only) | done | FR-305 (R-0087), FR-333 (N-007); NFR-REL-06 | SPIKES/X5/RESULT.md |
| X6 | Multi-mirror scheduling | JVM | PASS (own criterion) | done | FR-015, FR-021 mirrors | SPIKES/X6/RESULT.md |

## 6. Sponsor, legal and external actions (SP-n)

| ID | Action | Owner | Gates | Source |
|---|---|---|---|---|
| SP-1 | Phase 11 approval (no coding of the product before it) | Sponsor after the Board | All of R0 engineering and every release | Research_Standards §27; D-076 (c) |
| SP-2 | Freeze final package names (core and Extractor Pack) | Sponsor | SP-3; ADR-009, ADR-015 | D-076 (a); BP §2.3 steps 1–2 |
| SP-3 | Generate signing keys offline, two encrypted backups, recovery test | Sponsor / release manager (never an AI agent) | Every public APK; any later registration if D-077 is revisited (D77-8) | BP §9.1, §11.2; D-076 (a) |
| SP-4 | **Withdrawn (D-077): no developer-verification registration and no attempt.** Replaced by a decision point: the sponsor revisits D-077 before the first public release and when Google announces the global date (Release_Strategy RS-D3, V8). Nothing depends on SP-4 | Sponsor | — (no release gated) | D-077; Version_Changes §5; Implementation_Dependencies ID-1 |
| SP-5 | Lawyer review of licence strategy (b) and the IPC separation (S12) | Sponsor engages counsel (request in R0) | R4 Extractor Pack (entry condition); ADR-009. No longer an R0 exit (correction round 3: the R1a core uses permissive libraries only, NFR-COMP-08) | D-076 (a); BP §2.1, §12 A |
| SP-6 | Lawyer review of debrid and hoster integration | Sponsor engages counsel | R4 `hosters` rows; also every row held as "legal review required before scheduling" (21 rows, Circumvention_Exclusions.md). Hoster-link unlocking is EXCLUDED, not awaiting counsel | BP §5.6; PRD Q6 |
| SP-7 | Answers Q1–Q7 (numerals, help bundling, phone models in Yemen, voucher networks, nearby permission, lawyer, Huawei in matrix) | Sponsor | Q1 → NFR-RTL-03 default; Q3 → device matrix and low-RAM defaults; Q7 → Huawei in the matrix; Q2 → NFR-L10N-04 and APK size | PRD §9 |
| SP-8 | Run the device tests S1–S11, S15–S20 (or supply devices) | Sponsor (class B evidence, Research_Standards §14) | §5 | DEVICE_SPIKE_REQUESTS.md; D-076 (c) |
| SP-9 | ADM 14.0.x device inventory (every screen and setting) and signed parity list | Sponsor with QA | R1 scope freeze; U4 of every P0 FR | BP §5.2; Board A finding quoted in BP header |
| SP-10 | Recruit testers for the R1a closed direct-APK test (no fixed 200 target: unreachable through limited distribution's 20 devices under D-077, review C-2; session minimum fixed in R0) and ≥ 10 Yemeni users per R5 innovation | Sponsor / PR | R1a exit 6 (crash-free, ANR); R5 exit | Development_Roadmap §4.2 exit 6; BP §5.7 |
| SP-11 | Data on Android versions and devices of target users | Sponsor | minSdk 26 confirmation (BP §2.6); device matrix | BP §2.6, §7.2; BC M20 |

## 7. Open nodes (ON-n): dependencies whose target does not exist

| ID | Missing target | Who would produce it | Requirements and decisions that depend on it | Source |
|---|---|---|---|---|
| ON-1 | Phase 2 domain reports: Authentication and Encryption Report (UA-4), Protocol and Transfer Matrix rows (UA-3), Android Feasibility Report (Team I, UA-10), Download Engine Specification (UA-7), archive papers (Team Q) | Phase 2 teams (stopped) | NFR-SAF-01..06 ("covered in requirements, not yet backed by domain research"); FR-269…FR-279 (C6); every row with a tag in the `essential_safety_24` column | Non_Functional_Requirements.md §12; FAST_TRACK task brief |
| ON-2 | File_Format_Registry and Website_Platform_Compatibility_Matrix rows (header only) | Phase 2 UA-1, UA-2 (stopped) | Content-detection FRs FR-305, FR-306; Quality standard 10 (format handling corpus); extractor reference-site list | 03_TECHNICAL_RESEARCH/Universal_Acquisition/*.csv (header only); Quality_Acceptance_Standards §2 item 10 |
| ON-3 | ADR for multi-network bonding | Phase 9 re-run | 14 FRs (A3 multi-network and S10 rows; FR-032 and FR-037 removed in correction round 2 because their rows are proxy rows decided by ADR-019) | System_Architecture §11 |
| ON-4 | ADR for archive library (libarchive-android vs 7-Zip-JBinding) | Phase 9 re-run | 11 B5 FRs; NFR-SAF-06 | System_Architecture §11 |
| ON-5 | ADR or design for `hosters`, `sync`, cloud | Phase 9 re-run | Up to 12 FRs (A5, B7) | System_Architecture §4, §11 |
| ON-6 | ADR for backup format (only Database_Design) | Phase 9 re-run | 11 C5 FRs | Database_Design; System_Architecture §11 |
| ON-7 | Content-detection module in the module catalogue | Phase 9 re-run | FR-305, FR-306 | System_Architecture §4 (no such module) |
| ON-8 | Correct dependency field for FR-307…FR-312 (enterprise, open-data, transfer-mode categories carry the content-detection string) | Phase 8 re-run | FR-307…FR-312 | Feature_Prioritization.csv rows of those categories (finding of this phase) |
| ON-9 | Phase 5 Red Team objections and Risk Register | Phase 5 (stopped) | Baseline approval (§27 Phase 5 exit); priorities of every FR | Research_Standards §27; Feature_Prioritization.md §7 |
| ON-10 | Phase 6 Global Innovation Proposal with prior-art search | Phase 6 (stopped) | P3 FRs FR-313…FR-346 | Research_Standards §27 |
| ON-11 | Phase 7 feasibility: implementation-class confirmation, legal sign-off, distribution and licence decisions | Phase 7 (stopped) | Implementation class of all 2,615 prioritised rows (§17; 2,756 when this node was written); Release_Strategy channel decision (§12: "fixed no earlier than Phase 7") | Research_Standards §12, §17, §27 |
| ON-12 | Spike S14 definition | Build-plan owner | Unknown | BP §6 vs §12 C |
| ON-14 | Lawyer opinions (SP-5, SP-6) | Counsel | 17 FRs with the Extractor Pack dependency; 8 FRs with "legal review where noted" | §6; Feature_Prioritization.csv |

## 8. Requirement-level dependencies

### 8.1 Feature-to-feature chains that change release order

| Dependent | Depends on | Consequence for the roadmap | Source |
|---|---|---|---|
| N-013 commit card, N-014 spend history, N-015 ledger, N-016 planner (FR-313…FR-315, FR-335) | Crash-consistent, bounded byte accounting (A3 data-usage rows, PS-15; OD-1 relaxes "exact" to "bounded": approved by sponsor ruling D-078) | Byte accounting committed with the checkpoint in R1 although the ledger ships in R5 (the N-013 commit card ships in R2a since D-084 (3), with a user-entered tariff) | Feature_Prioritization.md §5.2 |
| N-002 link re-capture (FR-332, R2b) | B2 browser; N-003 verified resume (FR-327, R1); R-0087 HTML-instead-of-file (FR-305, R2a) | R2b's N-002 cannot pass before R2a's FR-305 | Feature_Prioritization.md §5.2 |
| N-087 decision trace (FR-320, R5) | A6 queue state machine and B6 scheduler | Every state carries a reason code from R1 (FR X-1) | Feature_Prioritization.md §5.2; Functional_Requirements §4 X-1 |
| N-028, N-029 offline sharing (FR-321, FR-322) | N-061 provenance (FR-325); B5 hash verification | Hash and provenance before sharing | Feature_Prioritization.md §5.2 |
| N-106 phone-to-phone update (FR-323) | N-111 verifier (FR-324); C-0473 in-app updater (FR-294, R1) | Updater in R1 | Feature_Prioritization.md §5.2 |
| Remote control (aria2 JSON-RPC, web UI) | NFR-SAF-02 served-API safety | R3 | Feature_Prioritization.md §5.2; ADR-013 |
| B5 archive extraction rows | NFR-SAF-06 extraction suite | Cannot ship before the suite passes | Feature_Prioritization.md §5.2 |
| Debrid / hoster accounts (A5, B7) | NFR-SAF-01 credential store; lawyer review (debrid unlock rows EXCLUDED 2026-11-18) | R4 | Feature_Prioritization.md §5.2; BP §5.6 |
| Every R2b B2 row from 1DM+ (301 ODM- rows) | Re-check against the genuine 1DM app (rows come from a third-party repackaged APK) | R2b entry gate (Development_Roadmap §4) | PRD §10; Feature_Prioritization.md §2.2 |
| FR-116 filter engine (R2b) | FR-108 hosts matcher (R1) behind the same `AdBlockEngine` interface; adblock-rust Android binding | The R1 browser ships hosts blocking only; the filter engine adds a native library in R2 (ADR-018; split by OD-6, approved by sponsor ruling D-078) | ADR-018 Decision items 1–2 |
| Every transport in every release (HTTP, FTP/SFTP/SMB, torrent, WebView, Cronet, Extractor Pack, updater and filter-list downloads) | FR-032 proxy resolver (R1) | Each transport added in a later release needs its proxy adapter or must refuse (PROXY_UNSUPPORTED); RT-1 is a release gate for each | ADR-019 Decision items 1, 4; Consequences |
| B3 R2 rows carrying the Extractor Pack dependency (70 rows) | Extractor Pack (R4) | Rows that truly need the pack cannot ship in R2a; re-check per row before R2a scope freeze | Feature_Prioritization.csv (B3 R2 rows); this phase |

### 8.2 Defects exposed by the spikes → requirements that must prevent them

| # | Defect (SPIKES/SUMMARY.md) | Requirements | Test case | Source |
|---|---|---|---|---|
| 1 | Thread interrupt closes a shared FileChannel | FR-006, FR-009; NFR-REL-01, -02; ADR-004 | TC-00602 | SPIKES/S2/RESULT.md defect 1 |
| 2 | Endless retries when length changes and If-Range is ignored | FR-003, FR-009, FR-010; NFR-REL-04, -06 | TC-00603 | S2 defect 2 |
| 3 | Slow-loris defeats a silence-only watchdog | FR-006 (A-0078, promoted to P0), FR-011; NFR-REL-06 | TC-00604 | S2 defect 3; Feature_Prioritization.md §3 |
| 4 | No body read timeout in the JDK client | FR-011; NFR-REL-06; ADR-002 | TC-00605 | S2 defect 4 |
| 5 | Size probe buffers the whole body | FR-002 (A-0035); NFR-PERF-03 | TC-00606 | S2 defect 5 |
| 6 | Without If-Range, versions mix silently | FR-009, FR-327; NFR-REL-04; ADR-004 | TC-00607 | S2 negative control; SUMMARY defect 6 |
| 7 | Proxy silently bypassed (IP leak) | FR-032, FR-037 and every network FR (§9.1 rule 8); NFR-PRIV-08, NFR-SAF-02; ADR-019 (one resolver, fail closed); RT-1 | TC-00608 | SPIKES/S16/RESULT.md; PEP §6 RT-1; ADR-019 |

### 8.3 Non-functional requirements → performance standards → spikes → modules and ADRs

Module and ADR columns are RD's mapping from the System_Architecture §4 module catalogue and §9; PS and spike columns come from the NFR text and the "Gating spike" column of Performance_Standards §3.

| NFR | PS | Spikes / device tests | Modules | ADR or design section | Source |
|---|---|---|---|---|---|
| NFR-REL-01 | PS-06 | S2 | engine-core, data, scheduler | ADR-004 | Non_Functional_Requirements.md NFR-REL-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-02 | — | S2, X2 | engine-core, data, scheduler | ADR-004 | Non_Functional_Requirements.md NFR-REL-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-03 | PS-07 | S2 | engine-core, data, scheduler | ADR-004 | Non_Functional_Requirements.md NFR-REL-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-04 | — | — | engine-core, data, scheduler | ADR-003, ADR-004 | Non_Functional_Requirements.md NFR-REL-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-05 | — | — | engine-core, data, scheduler | ADR-004 | Non_Functional_Requirements.md NFR-REL-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-06 | — | — | engine-core, data, scheduler | ADR-002, ADR-003 | Non_Functional_Requirements.md NFR-REL-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-07 | — | S6, S7, S8 | engine-core, data, scheduler | ADR-005 | Non_Functional_Requirements.md NFR-REL-07; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-08 | — | S6, S19 | engine-core, data, scheduler | ADR-005, ADR-006, ADR-007 | Non_Functional_Requirements.md NFR-REL-08; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-09 | — | S6, S8 | engine-core, data, scheduler | ADR-004, ADR-005 | Non_Functional_Requirements.md NFR-REL-09; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-10 | PS-13 | S10, S18 | engine-core, data, scheduler | ADR-002, ADR-005 | Non_Functional_Requirements.md NFR-REL-10; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-REL-11 | — | S6, S7, S8 | app, scheduler, updater | ADR-005, ADR-015 (item 9) | Non_Functional_Requirements.md NFR-REL-11 (added in the sync pass after Phase 8 correction round 3); module/ADR: System_Architecture §4, §9 |
| NFR-PERF-01 | PS-01 | S16, S18 | engine-core, protocol-http, app | ADR-002, ADR-003 | Non_Functional_Requirements.md NFR-PERF-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PERF-02 | PS-02 | S18 | engine-core, protocol-http, app | ADR-016, ADR-017 | Non_Functional_Requirements.md NFR-PERF-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PERF-03 | PS-03, PS-04, PS-21 | S17, S18 | engine-core, protocol-http, app | ADR-016, ADR-017 | Non_Functional_Requirements.md NFR-PERF-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PERF-04 | PS-05, PS-09, PS-11, PS-16 | S18 | engine-core, protocol-http, app | ADR-016, ADR-017 | Non_Functional_Requirements.md NFR-PERF-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PERF-05 | PS-08, PS-14 | S2, X2, X4 | engine-core, protocol-http, app | ADR-016, ADR-017 | Non_Functional_Requirements.md NFR-PERF-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PERF-06 | PS-12 | S4, S11 | engine-core, protocol-http, app | ADR-009, ADR-011 | Non_Functional_Requirements.md NFR-PERF-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-BAT-01 | PS-10 | S18 | scheduler | ADR-005 | Non_Functional_Requirements.md NFR-BAT-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-BAT-02 | — | — | scheduler | ADR-005 | Non_Functional_Requirements.md NFR-BAT-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-BAT-03 | PS-22 | — | scheduler | ADR-005 | Non_Functional_Requirements.md NFR-BAT-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-BAT-04 | — | — | scheduler | ADR-005 | Non_Functional_Requirements.md NFR-BAT-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-DATA-01 | — | S10 | net, engine-core, diagnostics | ADR-017 | Non_Functional_Requirements.md NFR-DATA-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-DATA-02 | — | — | net, engine-core, diagnostics | ADR-017 | Non_Functional_Requirements.md NFR-DATA-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-DATA-03 | PS-15 | S10 | net, engine-core, diagnostics | ADR-017 | Non_Functional_Requirements.md NFR-DATA-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-DATA-04 | PS-07 | S2 | net, engine-core, diagnostics | ADR-017 | Non_Functional_Requirements.md NFR-DATA-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-DATA-05 | — | — | net, engine-core, diagnostics | ADR-015 | Non_Functional_Requirements.md NFR-DATA-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-DATA-06 | — | — | net, engine-core, diagnostics | ADR-007, ADR-017 | Non_Functional_Requirements.md NFR-DATA-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-STO-01 | — | — | storage | ADR-006 | Non_Functional_Requirements.md NFR-STO-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-STO-02 | — | S1, S19 | storage | ADR-006 | Non_Functional_Requirements.md NFR-STO-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-STO-03 | — | S19 | storage | ADR-006 | Non_Functional_Requirements.md NFR-STO-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-STO-04 | — | S1, X3 | storage | ADR-006 | Non_Functional_Requirements.md NFR-STO-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-STO-05 | — | S1, S19 | storage | ADR-006 | Non_Functional_Requirements.md NFR-STO-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-STO-06 | — | — | storage | ADR-006 | Non_Functional_Requirements.md NFR-STO-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-01 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-02 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-03 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-04 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-05 | — | S9 | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-06 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-A11Y-07 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-A11Y-07; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-01 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-02 | — | S9 | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-03 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-04 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-05 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-06 | — | S9 | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-07 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-07; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-08 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-08; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-RTL-09 | — | — | app, security (sanitiser) | ADR-001 | Non_Functional_Requirements.md NFR-RTL-09; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-L10N-01 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-L10N-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-L10N-02 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-L10N-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-L10N-03 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-L10N-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-L10N-04 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-L10N-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-L10N-05 | — | — | app | ADR-001 | Non_Functional_Requirements.md NFR-L10N-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-01 | — | — | diagnostics, app, browser | ADR-014 | Non_Functional_Requirements.md NFR-PRIV-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-02 | — | — | diagnostics, app, browser | ADR-014 | Non_Functional_Requirements.md NFR-PRIV-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-03 | — | — | diagnostics, app, browser | ADR-014 | Non_Functional_Requirements.md NFR-PRIV-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-04 | — | — | diagnostics, app, browser | ADR-014 | Non_Functional_Requirements.md NFR-PRIV-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-05 | — | — | diagnostics, app, browser | ADR-014 | Non_Functional_Requirements.md NFR-PRIV-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-06 | — | — | diagnostics, app, browser | ADR-005 | Non_Functional_Requirements.md NFR-PRIV-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-PRIV-08 | — | S16 (JVM, done); S16 device part; S3; S5 | net, protocol-http, protocol-h3, protocol-ftp/sftp/smb, torrent, browser, plugin-host | ADR-019 | Non_Functional_Requirements.md NFR-PRIV-08; ADR-019; PEP §6 RT-1 (row added in correction round 2) |
| NFR-PRIV-07 | — | S5 | diagnostics, app, browser | ADR-008 | Non_Functional_Requirements.md NFR-PRIV-07; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-01 | — | — | all | ADR-001 | Non_Functional_Requirements.md NFR-COMP-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-02 | — | — | all | ADR-005 | Non_Functional_Requirements.md NFR-COMP-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-03 | — | S3, S11 | all | ADR-007, ADR-011, ADR-018 (R2 native filter engine) | Non_Functional_Requirements.md NFR-COMP-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-04 | — | S5 | all | ADR-008 | Non_Functional_Requirements.md NFR-COMP-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-05 | — | S6, S8 | all | ADR-001 | Non_Functional_Requirements.md NFR-COMP-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-06 | — | S15 (S13 key custody) | all | ADR-015 | Non_Functional_Requirements.md NFR-COMP-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-07 | — | — | all | API_Specifications §4 | Non_Functional_Requirements.md NFR-COMP-07; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-08 | — | S12 | all | ADR-009, ADR-010 | Non_Functional_Requirements.md NFR-COMP-08; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-COMP-09 | — | S15 (refused update, D77-4) | updater, app | ADR-015 | Non_Functional_Requirements.md NFR-COMP-09 (added in the sync pass after Phase 8 correction round 3); D-077; Release_Strategy RS-D3 |
| NFR-LEG-01 | — | S5 | media, browser | ADR-008, ADR-011 | Non_Functional_Requirements.md NFR-LEG-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-LEG-02 | — | — | media, browser | ADR-008, ADR-011 | Non_Functional_Requirements.md NFR-LEG-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-LEG-03 | — | S4 (no challenge solver) | plugin-host, net, protocol-http, torrent | ADR-009, ADR-010, ADR-019 | Non_Functional_Requirements.md NFR-LEG-03 (added in the sync pass); `07_FEASIBILITY/Circumvention_Exclusions.md`; D-082 (2) |
| NFR-SAF-01 | — | — | security | System_Architecture §9.1; Database_Design §4.6 | Non_Functional_Requirements.md NFR-SAF-01; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-SAF-02 | — | S16 | security, net | System_Architecture §9.2; ADR-008; ADR-013; ADR-019 | Non_Functional_Requirements.md NFR-SAF-02; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-SAF-03 | — | — | security | System_Architecture §9.6 | Non_Functional_Requirements.md NFR-SAF-03; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-SAF-04 | — | — | security, net | System_Architecture §9.5; ADR-019 (proxy honoured or refused, System_Architecture §9.0) | Non_Functional_Requirements.md NFR-SAF-04; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-SAF-05 | — | — | security | System_Architecture §9.4 | Non_Functional_Requirements.md NFR-SAF-05; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |
| NFR-SAF-06 | — | — | security | System_Architecture §9.3; ADR-016 (:media process) | Non_Functional_Requirements.md NFR-SAF-06; Performance_Standards.md (PS gating spike column); module/ADR: System_Architecture §4, §9 |

### 8.4 Release-to-release dependencies

| Release | Depends on | Why | Source |
|---|---|---|---|
| R1a | R0 complete (reduced, Development_Roadmap §4.1): R0-gated spike verdicts, signed R1a ADM parity list, PS thresholds fixed, SP-1…SP-3, device set declared, velocity re-estimate | "Ready to start coding" list, narrowed per RT-OBJ-012 | BP §12; Performance_Standards §1 rule 5; Development_Roadmap §4.1 |
| R1b | R1a; S3, S5, S11 verdicts | Torrent, browser and media merge extend the R1a engine | Development_Roadmap §4.2b |
| R2a | R1a engine core, journal, queue, storage; R1b torrent; 1DM+-only rows held (D-079) | Every A1/A3/A6 P1 row extends R1 engine components | Feature_Prioritization.csv `dependencies`; Feature_Prioritization.md §5.1 |
| R2b | R1b browser (B2 P0 rows), R2a FR-305 (for N-002); 1DM+-only rows held until confirmed (D-079) | B2 P1 rows extend the R1 browser; N-002 needs R-0087 | Feature_Prioritization.md §5.2; PRD §10 |
| R3 | R2a (mirrors, protocols, queues), R2b (browser for the site grabber), NFR-SAF-06 suite, ON-4 | Desktop-parity rows build on the Android-parity engine; extraction needs the safe-extraction suite | BP §5.5; Feature_Prioritization.md §5.2 |
| R4 | SP-5, SP-6 (lawyer), S4, S12, ADR-009/010/012 accepted, ON-5 | Extractor Pack, plugins, hosters | BP §5.6; ADR-009, ADR-010 |
| R5 | R1 byte accounting (PS-15), R1 reason codes (X-1), FR-325 provenance before FR-321/322, SP-10 (≥ 10 users per innovation) | Innovations rely on crash-consistent, bounded accounting (OD-1, approved by sponsor ruling D-078) and state reasons | Feature_Prioritization.md §5.2; BP §5.7 |

## 9. Functional requirements: dependency table (FR-001…FR-387)

### 9.1 How the table was built

1. For every FR, all rows of `Feature_Prioritization.csv` with that `fr_id` were read (2,615 prioritised rows after Phase 8 correction round 3, of which 680 are held pending DT-002 under D-079; every one has an FR). Earlier runs used 2,756 rows (correction round 1).
2. Their `dependencies` strings (66 distinct strings) were matched to components with fixed rules. Each rule maps a component to modules and ADRs as the System_Architecture §4 module catalogue ("Main ADR" column) lists them. Rule list: built-in browser → `browser`, `capture`, ADR-008; data model and list UI → `data`, `app`, ADR-004, ADR-016; Media3/FFmpeg → `media`, `pipeline`, ADR-011; Extractor Pack → `plugin-host`, ADR-009, ADR-010; DRM detection → ADR-008, ADR-011; intent API → `capture`, `data`, ADR-008; torrent wrapper → `torrent`, ADR-007; storage layer → `storage`, ADR-006; engine core → `engine-core`, `data`, ADR-001, ADR-004 (segmented HTTP adds `protocol-http`, ADR-002, ADR-003); event log → `diagnostics`, ADR-014; UI theme and Arabic text → `app`, ADR-001; archive libraries → `pipeline`, ADR-016 (open node ON-4); provider API → `hosters`, `remote`, `sync`, `security`, ADR-013 (ON-5); network layer → `net`, `protocol-http`, ADR-002, ADR-003; S10 → `net`, ADR-005 (ON-3); S20 → `protocol-h3`, ADR-002; notifications and background → `app`, `scheduler`, ADR-005; protocol client libraries → `protocol-ftp/sftp/smb`, ADR-002; settings and backup → `data`, `sync` (ON-6); essential safety items → `security`, System_Architecture §9 (ON-1); content detection → no module (ON-7); innovation on R1 core → `engine-core`, `data`, ADR-004; updater → `updater`, ADR-015, S13, S15; rate limiter → ADR-017; any FR whose statement names plug-ins → `plugin-host`, ADR-012.
3. Spikes are those named in the strings, plus three additions with their own sources: S18 for every P0 FR (U4 ADM parity needs the R0 device inventory, Functional_Requirements §2, BP §5.2); X6 for FR-015 and FR-021 (mirrors, SPIKES/X6); X5 for FR-305 and FR-333 (captive-portal HTML, SPIKES/X5); S13 and S15 for the FR holding C-0473/C-0475 (updater, Feature_Prioritization.md §3).
4. S9 applies to every FR with a user interface (Feature_Prioritization.md §5.1, "All UI rows"); it is shown only where the Phase 8 string names it, to keep the table faithful to its source.
5. Essential-safety NFRs come from the rows' `essential_safety_24` tags; every B5 FR also carries NFR-SAF-06 (Feature_Prioritization.md §5.2).
6. Source of every row in the table: `Feature_Prioritization.csv` (rows with that `fr_id`, columns `dependencies`, `release_phase`, `essential_safety_24`) plus the rule list above.
7. **Alignment re-run (after correction round 1).** Release and priority are re-read from Functional_Requirements.md (one release per FR). Essential-safety NFRs are recomputed from the current `essential_safety_24` tags. FRs split by release (FR-349…FR-381) carry the components, modules, ADRs and spikes of the FR they were split from: their rows have the same component strings (checked: the innovation splits differ only in phase and effort). FR-348 (new, resume after process death) carries the engine-core string of its rows, as FR-001. FR-070 and its parts FR-357 and FR-358 are marked architecture deferred (`hosters`/`sync` outside Wave 1 depth; OD-8, approved by sponsor ruling D-078).
8. **ADR-018 and ADR-019 (correction round 2, re-review N-3).** ADR-018 is linked to the FRs its Decision names and System_Architecture §13.1 maps to it: FR-103, FR-108, FR-116, FR-128, FR-132. ADR-019 is linked (a) as the deciding ADR to FR-032, FR-037 (System_Architecture §13.1) and FR-043, FR-044, FR-045 (§13.1 "ADR-002, ADR-019"), and FR-377 (N-066 route policy with leak guard); and (b) as a binding rule to every FR whose module set contains a module that opens network connections (`net`, `protocol-http`, `protocol-h3`, `protocol-ftp/sftp/smb`, `torrent`, `browser`, `plugin-host`, `updater`, `hosters`, `sync`), because System_Architecture §5 DR11 makes every such component take its route from the `ProxyResolver` and refuse when it cannot honour it (ADR-019 Decision items 1, 4). The S16 finding (JDK `HttpClient` silently bypassed a SOCKS proxy on the JVM; SUMMARY defect 7) is recorded on FR-032, FR-037, NFR-PRIV-08 and §8.2 defect 7.
9. **Split FRs reviewed by hand (correction round 2, re-review N-5).** Each of FR-349…FR-381 was compared with its own rows' `dependencies` string. Rule 7 had given five of them edges from their parent that their own rows do not have; corrected: FR-349 (plug-in rows: plug-in host and ADR-012 added; scheduler, rate limiter and X6 removed), FR-352 (I2P, thunder://, NNTP: HTTP/3 lane, `protocol-h3` and S20 removed), FR-360 (extension API: HTTP/3 lane and S20 removed; data model added), FR-367 (gallery and page capture: background host and S6/S8 removed, as for FR-366 with the same string), FR-373 (Android TV interface: signing key, self-updater, `updater`, ADR-015, S13, S15 and the sponsor-action open node removed; those belong to C-0473 in FR-294). FR-318 (N-004 block ledger, R1) now shows the S2 device part and RT-11 (System_Architecture §13.2). The other 28 split FRs match their own strings. Innovation FRs FR-313…FR-346 were not reviewed one by one beyond FR-318 and FR-377 (see §11.3).

10. **Sync pass after Phase 8 correction round 3 (2026-11-18, evening).** Priority and "Release (rows)" are re-read from `Functional_Requirements.md` (FR-001…FR-384): R1 is now R1a or R1b; rows held under D-079 are shown as "held pending DT-002 (D-079) (n)" and enter no release until confirmed on the genuine 1DM app. Essential-safety NFRs re-computed from `essential_safety_24` of the prioritised rows only. New FRs: FR-382 (N-022 waste meter, R2) and FR-383 (N-107 delta self-update, R3) take their parent's (FR-335, FR-346) innovation edges, plus byte accounting for FR-382 and `updater`, ADR-015, S15 and NFR-SAF-05 for FR-383 (its criterion checks hash and signing certificate); FR-384 (HLS/DASH, R1b, split from FR-023) takes FR-023's edges plus `media`, `pipeline`, ADR-011 and S11 (HLS/DASH merge gates the R1b freeze, Development_Roadmap §4.0). FR-277, FR-297 and FR-304 were emptied by Phase 8 (no prioritised row left); they keep their line with priority "—" and are not counted in §11. Components, modules, ADRs, spikes and open nodes of the other FRs are unchanged from correction round 2/3 (still mechanical, §11.3).

Category codes: A1–C9 as in Feature_Prioritization; NEW-CD content detection; NEW-ENT enterprise transfer; NEW-OD open-data sources; NEW-TM transfer modes; INNOV innovations.

| FR | Title | Cat. | Pri. | Release (rows) | Components | Modules | ADRs | Spikes / device tests | Essential safety | Open node |
|---|---|---|---|---|---|---|---|---|---|---|
| FR-001 | Segmentation | A1 | P0 | R1a (6) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, S18, X2, X3, X4 | — | — |
| FR-002 | Connections | A1 | P0 | R1a (4) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, S18, X2, X3, X4 | NFR-SAF-01 | — |
| FR-003 | Retry | A1 | P0 | R1a (3) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, S18, X2, X3, X4 | — | — |
| FR-004 | Integrity | A1 | P0 | R1a (3) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, S18, X2, X3, X4 | NFR-SAF-03, NFR-SAF-05 | — |
| FR-005 | Error handling | A1 | P0 | R1a (3) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, S18, X2, X3, X4 | — | — |
| FR-006 | Other P0 features of this category | A1 | P0 | R1a (13) | Engine core; Rate limiter; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-017, ADR-019 | S2, S16, S18, X2, X3, X4 | — | — |
| FR-007 | Segmentation | A1 | P1 | R2 (10) | Engine core; Rate limiter; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-017, ADR-019 | S2, S16, X2, X3, X4 | NFR-SAF-05 | — |
| FR-008 | Connections | A1 | P1 | R2 (6); not scheduled until legal review (1: A-0034) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-009 | Resume | A1 | P1 | R2 (7); held pending DT-002 (D-079) (1) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-010 | Retry | A1 | P1 | R2 (9) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-011 | Timeouts | A1 | P1 | R2 (3) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-012 | Buffers and I/O | A1 | P1 | R2 (4) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-013 | Allocation | A1 | P1 | R2 (3) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-014 | Integrity | A1 | P1 | R2 (5) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | NFR-SAF-03, NFR-SAF-05 | — |
| FR-015 | Mirrors | A1 | P1 | R2 (5) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4, X6 | — | — |
| FR-016 | Speed limiting | A1 | P1 | R2 (4) | Engine core; Rate limiter; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-017, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-017 | Quotas | A1 | P1 | R2 (3) | Background execution host; Engine core; Segmented HTTP transport | data, engine-core, protocol-http, scheduler | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S2, S6, S8, S16, X2, X3, X4 | — | — |
| FR-018 | Error handling | A1 | P1 | R2 (6) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | NFR-SAF-05 | — |
| FR-019 | Link refresh | A1 | P1 | R2 (2) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-020 | Other P1 features of this category | A1 | P1 | R2 (12); held pending DT-002 (D-079) (5) | Engine core; Rate limiter; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-017, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-021 | Grouped P2 requirements | A1 | P2 | R3 (40) | Background execution host; Engine core; Rate limiter; Segmented HTTP transport | data, engine-core, protocol-http, scheduler | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-017, ADR-019 | S2, S6, S8, S16, X2, X3, X4, X6 | NFR-SAF-01, NFR-SAF-03, NFR-SAF-05 | — |
| FR-022 | Grouped P4 requirements | A1 | P4 | Unscheduled (2) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-023 | HTTP family | A2 | P0 | R1a (1) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16, S18 | — | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-024 | Other P0 features of this category | A2 | P0 | R1a (1) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16, S18 | — | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-025 | HTTP family | A2 | P1 | R2 (4) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | — | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-026 | FTP family | A2 | P1 | R2 (6) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | NFR-SAF-02, NFR-SAF-03 | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-027 | Metalink | A2 | P1 | R3 (8) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | NFR-SAF-05 | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-028 | Other P1 features of this category | A2 | P1 | R3 (3) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | NFR-SAF-03 | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-029 | Grouped P2 requirements | A2 | P2 | R3 (30) | Engine core; HTTP/3 lane (Cronet); Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb, protocol-h3 | ADR-001, ADR-002, ADR-004, ADR-019 | S16, S20 | NFR-SAF-01, NFR-SAF-02, NFR-SAF-03, NFR-SAF-04, NFR-SAF-05 | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-030 | Grouped P4 requirements | A2 | P4 | Unscheduled (13) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | NFR-SAF-05 | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-031 | Wi-Fi and mobile rules | A3 | P0 | R1a (5) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S18, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-032 | Proxy | A3 | P0 | R1a (3) | Engine core; Network layer; Proxy stack: one ProxyResolver for every transport, fail closed (ADR-019) | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16 (silent SOCKS bypass of the JDK client on the JVM, SUMMARY defect 7 → SR-7, RT-1, TC-00608), S18, S20; S3 and S5 for torrent and WebView proxy behaviour (ADR-019 risks) | NFR-SAF-01, NFR-SAF-03 | — (proxy decided by ADR-019; the category string's multi-network part does not apply to proxy rows A-0237, A-0246, A-0248, so ON-3 no longer applies) |
| FR-033 | User-Agent | A3 | P0 | R1a (4) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S18, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-034 | Other P0 features of this category | A3 | P0 | R1a (4) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S18, S20 | NFR-SAF-02, NFR-SAF-03 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-035 | Wi-Fi and mobile rules | A3 | P1 | R2 (5) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-036 | Multi-network | A3 | P1 | R2 (7) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-037 | Proxy | A3 | P1 | R2 (10); held pending DT-002 (D-079) (3) | Engine core; Network layer; Proxy stack: own SOCKS4/4a/5 handshake, PAC, bypass list, fail closed (ADR-019) | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16 (silent SOCKS bypass, SUMMARY defect 7 → SR-7, RT-1, TC-00608), S20; S3 and S5 for torrent and WebView proxy behaviour; OkHttp socket-factory path untested (ADR-002 OT-2, OT-3) | NFR-SAF-01, NFR-SAF-03 | — (proxy decided by ADR-019; rows A-0238…A-0245, A-0247, FLD-0050, ODM-0085, ODM-0089, ODM-0386 are proxy rows, so ON-3 no longer applies) |
| FR-038 | DNS | A3 | P1 | R2 (6) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | NFR-SAF-02 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-039 | TLS | A3 | P1 | R2 (2) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | NFR-SAF-02 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-040 | Cookies | A3 | P1 | R2 (3) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | NFR-SAF-03 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-041 | Authentication | A3 | P1 | R2 (10) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | NFR-SAF-01, NFR-SAF-03 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-042 | Data usage limit | A3 | P1 | held pending DT-002 (D-079) (2) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-043 | Other P1 features of this category | A3 | P1 | R2 (6); held pending DT-002 (D-079) (3) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-044 | Grouped P2 requirements | A3 | P2 | R3 (19); held pending DT-002 (D-079) (1) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | NFR-SAF-01, NFR-SAF-02, NFR-SAF-03 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-045 | Grouped P4 requirements | A3 | P4 | Unscheduled (3) | Engine core; HTTP/3 lane (Cronet); Multi-network binding; Network layer | data, engine-core, net, protocol-h3, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-019 | S10, S16, S20 | — | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-046 | Sources and metadata | A4 | P0 | R1b (3) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | — | — |
| FR-047 | Transport and connectivity | A4 | P0 | R1b (6) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | — | — |
| FR-048 | Files and download control | A4 | P0 | R1b (6) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | — | — |
| FR-049 | Seeding | A4 | P0 | R1b (4) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | — | — |
| FR-050 | Settings and info | A4 | P0 | R1b (4) | HTTP/3 lane (Cronet); Storage back-ends; Torrent wrapper | protocol-h3, storage, torrent | ADR-002, ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19, S20 | — | — |
| FR-051 | Properties | A4 | P0 | R1b (11) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | NFR-SAF-05 | — |
| FR-052 | Settings | A4 | P0 | R1b (3) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | — | — |
| FR-053 | Other P0 features of this category | A4 | P0 | R1b (7) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S18, S19 | — | — |
| FR-054 | Sources and metadata | A4 | P1 | R2 (6) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | NFR-SAF-05 | — |
| FR-055 | Trackers | A4 | P1 | R2 (7) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-056 | Transport and connectivity | A4 | P1 | R2 (5) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-057 | Files and download control | A4 | P1 | R2 (20) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | NFR-SAF-05 | — |
| FR-058 | Queueing | A4 | P1 | R2 (1) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-059 | RSS | A4 | P1 | R3 (3) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-060 | Torrent settings | A4 | P1 | R2 (1); held pending DT-002 (D-079) (12) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | NFR-SAF-02 | — |
| FR-061 | Details | A4 | P1 | held pending DT-002 (D-079) (12) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-062 | Other P1 features of this category | A4 | P1 | R2 (7); held pending DT-002 (D-079) (5) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-063 | Grouped P2 requirements | A4 | P2 | R3 (45) | Background execution host; Rate limiter; Storage back-ends; Torrent wrapper | engine-core, scheduler, storage, torrent | ADR-005, ADR-006, ADR-007, ADR-017, ADR-019 | S1, S3, S6, S8, S19, X4 | NFR-SAF-02, NFR-SAF-05 | — |
| FR-064 | Grouped P4 requirements | A4 | P4 | Unscheduled (7) | Plug-in host; Storage back-ends; Torrent wrapper | plugin-host, storage, torrent | ADR-006, ADR-007, ADR-012, ADR-019 | S1, S3, S19 | — | — |
| FR-065 | Other P0 features of this category | A5 | P0 | R1a (1) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | S18 | — | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-066 | Cloud storage | A5 | P1 | R4 (2) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | NFR-SAF-03 | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-067 | Remote control of other tools | A5 | P1 | R3 (8) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | NFR-SAF-01, NFR-SAF-02 | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-068 | Served API and web UI | A5 | P1 | R3 (11) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | NFR-SAF-02, NFR-SAF-03 | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-069 | Cross-device | A5 | P1 | R3 (2) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | — | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-070 | Other P1 features of this category | A5 | P1 | R3 (4) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | NFR-SAF-04 | Architecture deferred: `hosters`/`sync` outside Wave 1 depth (System_Architecture §13.1; Overnight_Open_Decisions OD-8); lawyer review pending (build plan §5.6) |
| FR-071 | Grouped P2 requirements | A5 | P2 | R4 (17); not scheduled until legal review (10: A-0449, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, S-0096, S-0098) | Credential vault; Engine core; Legal review; Plug-in host; Provider or remote API | data, engine-core, hosters, plugin-host, remote, security, sync | ADR-001, ADR-004, ADR-012, ADR-013, ADR-019 | — | NFR-SAF-01, NFR-SAF-03 | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-072 | Grouped P4 requirements | A5 | P4 | Unscheduled (6) | Credential vault; Engine core; Legal review; Plug-in host; Provider or remote API | data, engine-core, hosters, plugin-host, remote, security, sync | ADR-001, ADR-004, ADR-012, ADR-013, ADR-019 | — | — | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-073 | Concurrency | A6 | P0 | R1a (7) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8, S18 | — | — |
| FR-074 | Other P0 features of this category | A6 | P0 | R1a (2) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8, S18 | — | — |
| FR-075 | Concurrency | A6 | P1 | R2 (6) | Background execution host; Engine core; Rate limiter | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005, ADR-017 | S6, S7, S8, X4 | — | — |
| FR-076 | Multiple queues | A6 | P1 | R2 (5) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8 | — | — |
| FR-077 | Per-queue settings | A6 | P1 | R2 (4) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8 | — | — |
| FR-078 | Ordering and priority | A6 | P1 | R2 (4) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8 | — | — |
| FR-079 | Per-domain parts | A6 | P1 | held pending DT-002 (D-079) (3) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8 | — | — |
| FR-080 | Other P1 features of this category | A6 | P1 | R2 (4) | Background execution host; Engine core | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005 | S6, S7, S8 | — | — |
| FR-081 | Grouped P2 requirements | A6 | P2 | R3 (20) | Background execution host; Engine core; Rate limiter | data, engine-core, scheduler | ADR-001, ADR-004, ADR-005, ADR-017 | S6, S7, S8, X4 | — | — |
| FR-082 | Share and open-with | B1 | P0 | R1a (8) | Intent API and share target | capture, data | ADR-008 | S18 | — | — |
| FR-083 | Add-download dialog | B1 | P0 | R1a (10) | Background execution host; HTTP/3 lane (Cronet); Intent API and share target | capture, data, protocol-h3, scheduler | ADR-002, ADR-005, ADR-008, ADR-019 | S6, S8, S18, S20 | NFR-SAF-01, NFR-SAF-03, NFR-SAF-05 | — |
| FR-084 | Import and export of link lists | B1 | P0 | R1a (3) | Intent API and share target | capture, data | ADR-008 | S18 | — | — |
| FR-085 | Other P0 features of this category | B1 | P0 | R1a (6) | HTTP/3 lane (Cronet); Intent API and share target | capture, data, protocol-h3 | ADR-002, ADR-008, ADR-019 | S18, S20 | — | — |
| FR-086 | Share and open-with | B1 | P1 | R2 (17) | Intent API and share target | capture, data | ADR-008 | — | NFR-SAF-04 | — |
| FR-087 | Clipboard | B1 | P1 | R2 (3) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-088 | Desktop browser integration | B1 | P1 | R2 (4) | Intent API and share target | capture, data | ADR-008 | — | NFR-SAF-03 | — |
| FR-089 | Add-download dialog | B1 | P1 | R2 (12) | Intent API and share target | capture, data | ADR-008 | — | NFR-SAF-01, NFR-SAF-03 | — |
| FR-090 | Batch and pattern URLs | B1 | P1 | R2 (3) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-091 | Link grabber and crawler | B1 | P1 | R2 (9) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-092 | Intent API and deep links | B1 | P1 | R2 (3) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-093 | Add download (batch) | B1 | P1 | R2 (3) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-094 | Download editor | B1 | P1 | held pending DT-002 (D-079) (12) | Background execution host; Intent API and share target | capture, data, scheduler | ADR-005, ADR-008 | S6, S8 | — | — |
| FR-095 | Export links | B1 | P1 | held pending DT-002 (D-079) (5) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-096 | Batch download | B1 | P1 | held pending DT-002 (D-079) (6) | Intent API and share target | capture, data | ADR-008 | — | NFR-SAF-01 | — |
| FR-097 | Import | B1 | P1 | held pending DT-002 (D-079) (1) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-098 | Thumbnails > Advanced | B1 | P1 | R2 (3) | Intent API and share target | capture, data | ADR-008 | — | — | — |
| FR-099 | Other P1 features of this category | B1 | P1 | R2 (14); held pending DT-002 (D-079) (9) | Intent API and share target | capture, data | ADR-008 | — | NFR-SAF-04 | — |
| FR-100 | Grouped P2 requirements | B1 | P2 | R3 (47) | HTTP/3 lane (Cronet); Intent API and share target | capture, data, protocol-h3 | ADR-002, ADR-008, ADR-019 | S20 | NFR-SAF-01, NFR-SAF-03, NFR-SAF-04 | — |
| FR-101 | Grouped P4 requirements | B1 | P4 | Unscheduled (14) | Intent API and share target | capture, data | ADR-008 | — | NFR-SAF-04 | — |
| FR-102 | Settings | B2 | P0 | R1b (8) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | — | — |
| FR-103 | Browser UI | B2 | P0 | R1b (9) | Built-in browser; Ad-block engine ("list is outdated" banner, ADM-0396; ADR-018) | browser, capture | ADR-008, ADR-018, ADR-019 | S5, S18 | NFR-SAF-01 | — |
| FR-104 | Tabs | B2 | P0 | R1b (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | — | — |
| FR-105 | Bookmarks and history | B2 | P0 | R1b (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | — | — |
| FR-106 | Download hooks | B2 | P0 | R1b (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | — | — |
| FR-107 | Resource sniffer | B2 | P0 | R1b (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | NFR-SAF-03 | — |
| FR-108 | Ad blocking | B2 | P0 | R1b (3) | Built-in browser; Ad-block engine: hosts-list matcher in R1 (ADR-018) | browser, capture | ADR-008, ADR-018, ADR-019 | S5, S18 | — | Split of B-0223 (hosts part R1 here, filter part R2 in FR-116) by OD-6: approved by sponsor ruling D-078 |
| FR-109 | System integration | B2 | P0 | R1b (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | — | — |
| FR-110 | Other P0 features of this category | B2 | P0 | R1b (8) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5, S18 | — | — |
| FR-111 | Tabs | B2 | P1 | R2 (8); held pending DT-002 (D-079) (5) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-112 | Bookmarks and history | B2 | P1 | R2 (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-113 | Download hooks | B2 | P1 | R2 (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-114 | Resource sniffer | B2 | P1 | R2 (7) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-115 | Privacy | B2 | P1 | R2 (10) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | NFR-SAF-02 | — |
| FR-116 | Ad blocking | B2 | P1 | R2 (6) | Built-in browser; Ad-block engine: adblock-rust filter engine from R2, fourth native library (ADR-018; 16 KB alignment, NFR-COMP-03) | browser, capture | ADR-008, ADR-018, ADR-019 | S5 | — | Filter-engine part of B-0223 placed here by OD-6: approved by sponsor ruling D-078 |
| FR-117 | Passwords, cookies and login | B2 | P1 | R2 (5) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | NFR-SAF-01, NFR-SAF-03 | — |
| FR-118 | Site rules | B2 | P1 | R2 (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | NFR-SAF-01, NFR-SAF-03, NFR-SAF-04 | — |
| FR-119 | Reading and page tools | B2 | P1 | R2 (7) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-120 | Search and start page | B2 | P1 | R2 (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-121 | Toolbar and gestures | B2 | P1 | R2 (3) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-122 | General | B2 | P1 | held pending DT-002 (D-079) (8) | Built-in browser; HTTP/3 lane (Cronet) | browser, capture, protocol-h3 | ADR-002, ADR-008, ADR-019 | S5, S20 | — | — |
| FR-123 | Bookmarks | B2 | P1 | held pending DT-002 (D-079) (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-124 | Display | B2 | P1 | held pending DT-002 (D-079) (10) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-125 | Browser privacy | B2 | P1 | held pending DT-002 (D-079) (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-126 | Accessibility | B2 | P1 | held pending DT-002 (D-079) (8) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-127 | Advanced | B2 | P1 | held pending DT-002 (D-079) (16) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-128 | Adblock | B2 | P1 | held pending DT-002 (D-079) (65) | Built-in browser; Ad-block engine: filter subscriptions (ADR-018) | browser, capture | ADR-008, ADR-018, ADR-019 | S5 | — | — |
| FR-129 | Browser menu | B2 | P1 | held pending DT-002 (D-079) (16) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-130 | Saved pages | B2 | P1 | held pending DT-002 (D-079) (6) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-131 | History | B2 | P1 | held pending DT-002 (D-079) (19) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-132 | Hide element | B2 | P1 | held pending DT-002 (D-079) (5) | Built-in browser; Ad-block engine: cosmetic filters, element hiding (ADR-018) | browser, capture | ADR-008, ADR-018, ADR-019 | S5 | — | — |
| FR-133 | Page resources | B2 | P1 | held pending DT-002 (D-079) (47) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-134 | Site settings | B2 | P1 | held pending DT-002 (D-079) (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-135 | Text viewer | B2 | P1 | held pending DT-002 (D-079) (4) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-136 | Open in app | B2 | P1 | held pending DT-002 (D-079) (13) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-137 | Userscripts | B2 | P1 | held pending DT-002 (D-079) (30) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | NFR-SAF-04, NFR-SAF-05 | — |
| FR-138 | Reader | B2 | P1 | held pending DT-002 (D-079) (5) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-139 | Options (strings only) | B2 | P1 | held pending DT-002 (D-079) (6) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-140 | Engine | B2 | P1 | R2 (2); held pending DT-002 (D-079) (1) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-141 | Other P1 features of this category | B2 | P1 | R2 (11); held pending DT-002 (D-079) (12) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | NFR-SAF-02, NFR-SAF-04 | — |
| FR-142 | Grouped P2 requirements | B2 | P2 | R3 (2); held pending DT-002 (D-079) (1) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | NFR-SAF-05 | — |
| FR-143 | Other P0 features of this category | B3 | P0 | R1b (3) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12, S18 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-144 | Extraction engine | B3 | P1 | R4 (9) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-145 | Formats and quality | B3 | P1 | R4 (12) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-146 | Playlists and channels | B3 | P1 | R4 (11) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-147 | Workflow | B3 | P1 | R2 (5) | DRM detection and refusal; Extractor Pack over IPC; HTTP/3 lane (Cronet); Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host, protocol-h3 | ADR-002, ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12, S20 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-148 | Subtitles | B3 | P1 | R4 (4); held pending DT-002 (D-079) (1) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-149 | Stream protocols | B3 | P1 | R2 (8); not scheduled until legal review (1: B-0358) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-150 | Live streams | B3 | P1 | R2 (3) | Background execution host; DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host, scheduler | ADR-005, ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S6, S8, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-151 | Metadata | B3 | P1 | R4 (5) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-152 | SponsorBlock | B3 | P1 | R4 (4) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-153 | Sniffer | B3 | P1 | held pending DT-002 (D-079) (12) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-154 | Browser media | B3 | P1 | held pending DT-002 (D-079) (13) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-155 | Stream | B3 | P1 | held pending DT-002 (D-079) (2) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-156 | Overlay player | B3 | P1 | held pending DT-002 (D-079) (11) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-157 | Other P1 features of this category | B3 | P1 | R2 (2); held pending DT-002 (D-079) (3); not scheduled until legal review (1: ODM-0974) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-158 | Grouped P2 requirements | B3 | P2 | R3 (36); not scheduled until legal review (3: B-0386, S-0014, S-0021) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg); Plug-in host | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-012, ADR-019 | S4, S5, S11, S12 | NFR-SAF-01, NFR-SAF-03 | Lawyer review of licence strategy (b) pending (D-076; S12); S-0014, S-0021 held for counsel (class (c), Counsel_Brief C-32; Board ruling D-091 (2026-11-18)) |
| FR-159 | Grouped P4 requirements | B3 | P4 | Unscheduled (10) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | NFR-SAF-03 | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-160 | Site grabber | B4 | P1 | R3 (1) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-161 | Page saving | B4 | P1 | R2 (2) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-162 | Grabber | B4 | P1 | held pending DT-002 (D-079) (15) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-163 | Other P1 features of this category | B4 | P1 | R2 (3); held pending DT-002 (D-079) (1) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-164 | Grouped P2 requirements | B4 | P2 | R3 (55); not scheduled until legal review (1: S-0012) | Background execution host; Built-in browser | browser, capture, scheduler | ADR-005, ADR-008, ADR-019 | S5, S6, S8 | NFR-SAF-01, NFR-SAF-03, NFR-SAF-05 | — |
| FR-165 | Grouped P4 requirements | B4 | P4 | Unscheduled (5) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-166 | Checksums | B5 | P0 | R1a (4) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S18, S19 | NFR-SAF-03, NFR-SAF-05, NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-167 | Other P0 features of this category | B5 | P0 | R1a (4) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S18, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-168 | Archive extraction | B5 | P1 | R3 (6) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-01, NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-169 | Conversion | B5 | P1 | R2 (2); held pending DT-002 (D-079) (1) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-170 | Renaming | B5 | P1 | R2 (4) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-171 | Duplicates | B5 | P1 | R2 (2) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-172 | Player and viewer | B5 | P1 | R2 (16) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-173 | Move after finish | B5 | P1 | held pending DT-002 (D-079) (3) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-174 | Other P1 features of this category | B5 | P1 | R2 (15); held pending DT-002 (D-079) (5) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-05, NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-175 | Grouped P2 requirements | B5 | P2 | R3 (29) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-009, ADR-015, ADR-016 | S1, S19 | NFR-SAF-01, NFR-SAF-05, NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) (Board ruling D-091 (2026-11-18): S-0101 helper-tool installer joins; signature and SHA-256 check as ADR-015, pack separation ADR-009/ADR-010) |
| FR-176 | Grouped P4 requirements | B5 | P4 | Unscheduled (3) | Archive and checksum libraries; HTTP/3 lane (Cronet); Storage back-ends | pipeline, protocol-h3, storage | ADR-002, ADR-006, ADR-016, ADR-019 | S1, S19, S20 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-177 | Scheduler | B6 | P0 | R1a (8) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8, S18 | — | — |
| FR-178 | Conditions | B6 | P0 | R1a (3) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8, S18 | — | — |
| FR-179 | Actions after completion | B6 | P0 | R1a (4) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8, S18 | — | — |
| FR-180 | Other P0 features of this category | B6 | P0 | R1a (1) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8, S18 | — | — |
| FR-181 | Scheduler | B6 | P1 | R2 (7); held pending DT-002 (D-079) (8) | Background execution host; Queue engine; Rate limiter | engine-core, scheduler | ADR-001, ADR-005, ADR-017 | S6, S7, S8, X4 | — | — |
| FR-182 | Extensions and plugins | B6 | P1 | R4 (4) | Background execution host; Plug-in host; Queue engine | engine-core, plugin-host, scheduler | ADR-001, ADR-005, ADR-012, ADR-019 | S6, S7, S8 | — | — |
| FR-183 | Other P1 features of this category | B6 | P1 | R2 (6); held pending DT-002 (D-079) (2) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8 | — | — |
| FR-184 | Grouped P2 requirements | B6 | P2 | R3 (23); held pending DT-002 (D-079) (1) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8 | NFR-SAF-01 | — |
| FR-185 | Grouped P4 requirements | B6 | P4 | Unscheduled (13) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8 | — | — |
| FR-186 | Saved passwords | B7 | P1 | held pending DT-002 (D-079) (3) | Built-in browser; Credential vault; Hoster login in browser | browser, capture, hosters, security | ADR-008, ADR-019 | S5 | NFR-SAF-01 | hosters has no ADR (System_Architecture §4, §11) |
| FR-187 | Other P1 features of this category | B7 | P1 | R3 (2); held pending DT-002 (D-079) (1) | Built-in browser; Credential vault; Hoster login in browser | browser, capture, hosters, security | ADR-008, ADR-019 | S5 | NFR-SAF-01 | hosters has no ADR (System_Architecture §4, §11) |
| FR-188 | Grouped P2 requirements | B7 | P2 | R4 (6); not scheduled until legal review (1: B-0710) | Built-in browser; Credential vault; Hoster login in browser; Plug-in host | browser, capture, hosters, plugin-host, security | ADR-008, ADR-012, ADR-019 | S5 | — | hosters has no ADR (System_Architecture §4, §11) |
| FR-189 | Grouped P4 requirements | B7 | P4 | Unscheduled (1) (B-0728, B-0730 EXCLUDED, D-084 (1)) | Background execution host; Built-in browser; Credential vault; Hoster login in browser | browser, capture, hosters, scheduler, security | ADR-005, ADR-008, ADR-019 | S5, S6, S8 | — | hosters has no ADR (System_Architecture §4, §11) |
| FR-190 | Quick options | C1 | P0 | R1a (3) | Data model and list UI; HTTP/3 lane (Cronet) | app, data, protocol-h3 | ADR-002, ADR-004, ADR-016, ADR-019 | S18, S20 | — | — |
| FR-191 | Properties | C1 | P0 | R1a (25) | Background execution host; Data model and list UI | app, data, scheduler | ADR-004, ADR-005, ADR-016 | S6, S8, S18 | NFR-SAF-03, NFR-SAF-05 | — |
| FR-192 | Lists and tabs | C1 | P0 | R1a (6) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-193 | Row content | C1 | P0 | R1a (8) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-194 | Filtering | C1 | P0 | R1a (4) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-195 | Multi-select | C1 | P0 | R1a (3) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-196 | Bulk actions | C1 | P0 | R1a (3) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-197 | Gestures | C1 | P0 | R1a (3) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-198 | Drawers and toolbars | C1 | P0 | R1a (11) | Data model and list UI; HTTP/3 lane (Cronet) | app, data, protocol-h3 | ADR-002, ADR-004, ADR-016, ADR-019 | S18, S20 | — | — |
| FR-199 | Context menu | C1 | P0 | R1a (8) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-200 | Editor | C1 | P0 | R1a (13) | Background execution host; Data model and list UI | app, data, scheduler | ADR-004, ADR-005, ADR-016 | S6, S8, S18 | NFR-SAF-05 | — |
| FR-201 | Other P0 features of this category | C1 | P0 | R1a (9) | Data model and list UI | app, data | ADR-004, ADR-016 | S18 | — | — |
| FR-202 | Lists and tabs | C1 | P1 | R2 (6) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-203 | Grouping | C1 | P1 | R2 (3) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-204 | Bulk actions | C1 | P1 | R2 (3) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-205 | Drawers and toolbars | C1 | P1 | R2 (4) | Data model and list UI; HTTP/3 lane (Cronet) | app, data, protocol-h3 | ADR-002, ADR-004, ADR-016, ADR-019 | S20 | — | — |
| FR-206 | Properties | C1 | P1 | R2 (5) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-207 | Editor | C1 | P1 | R2 (5) | Data model and list UI | app, data | ADR-004, ADR-016 | — | NFR-SAF-01, NFR-SAF-03 | — |
| FR-208 | General | C1 | P1 | held pending DT-002 (D-079) (11) | Data model and list UI; HTTP/3 lane (Cronet) | app, data, protocol-h3 | ADR-002, ADR-004, ADR-016, ADR-019 | S20 | — | — |
| FR-209 | Tabs | C1 | P1 | held pending DT-002 (D-079) (3) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-210 | Main menu | C1 | P1 | held pending DT-002 (D-079) (9) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-211 | Selection | C1 | — | none — emptied by Board ruling D-088 (2026-11-18) (was P1, held pending DT-002 (D-079) (2)) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-212 | Drawer filters | C1 | P1 | held pending DT-002 (D-079) (5) | Background execution host; Data model and list UI | app, data, scheduler | ADR-004, ADR-005, ADR-016 | S6, S8 | — | — |
| FR-213 | List | C1 | P1 | held pending DT-002 (D-079) (5) | Data model and list UI; HTTP/3 lane (Cronet) | app, data, protocol-h3 | ADR-002, ADR-004, ADR-016, ADR-019 | S20 | — | — |
| FR-214 | States | C1 | P1 | held pending DT-002 (D-079) (16) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-215 | Other P1 features of this category | C1 | P1 | R2 (25); held pending DT-002 (D-079) (8) | Data model and list UI; Multi-network binding | app, data, net | ADR-004, ADR-005, ADR-016, ADR-019 | S10 | NFR-SAF-05 | Multi-network bonding has no ADR (System_Architecture §11) |
| FR-216 | Grouped P2 requirements | C1 | P2 | R3 (26) | Data model and list UI | app, data | ADR-004, ADR-016 | — | — | — |
| FR-217 | Service notification | C2 | P0 | R1a (3) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6, S18 | — | — |
| FR-218 | Command buttons | C2 | P0 | R1a (2) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6, S18 | — | — |
| FR-219 | Notification settings | C2 | P0 | R1a (7) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6, S8, S18 | — | — |
| FR-220 | Sounds and vibration | C2 | P0 | R1a (7) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6, S18 | — | — |
| FR-221 | Overlay | C2 | P0 | R1b (6) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6, S18 | — | — |
| FR-222 | Other P0 features of this category | C2 | P0 | R1a (10) | Background execution host; HTTP/3 lane (Cronet); Notifications and overlay | app, protocol-h3, scheduler | ADR-002, ADR-005, ADR-019 | S6, S18, S20 | — | — |
| FR-223 | Notification settings | C2 | P1 | R2 (7) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-224 | Notification content | C2 | P1 | R2 (4) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | NFR-SAF-04 | — |
| FR-225 | Sounds and vibration | C2 | P1 | R2 (3) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-226 | Completion dialogs | C2 | P1 | R2 (3) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-227 | Notifications | C2 | P1 | R2 (4); held pending DT-002 (D-079) (8) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-228 | Overlay window | C2 | P1 | held pending DT-002 (D-079) (4) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-229 | Other P1 features of this category | C2 | P1 | R2 (6); held pending DT-002 (D-079) (6) | Background execution host; HTTP/3 lane (Cronet); Notifications and overlay | app, protocol-h3, scheduler | ADR-002, ADR-005, ADR-019 | S6, S20 | — | — |
| FR-230 | Grouped P2 requirements | C2 | P2 | R3 (9) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-231 | Grouped P4 requirements | C2 | P4 | Unscheduled (1) | Background execution host; Notifications and overlay | app, scheduler | ADR-005 | S6 | — | — |
| FR-232 | Themes | C3 | P0 | R1a (4) | HTTP/3 lane (Cronet); UI theme and Arabic text | app, protocol-h3 | ADR-001, ADR-002, ADR-019 | S9, S18, S20 | — | — |
| FR-233 | Colours | C3 | P0 | R1a (5) | UI theme and Arabic text | app | ADR-001 | S9, S18 | — | — |
| FR-234 | Languages | C3 | P0 | R1a (3) | UI theme and Arabic text | app | ADR-001 | S9, S18 | — | — |
| FR-235 | Screen sizes | C3 | P0 | R1a (3) | UI theme and Arabic text | app | ADR-001 | S9, S18 | — | — |
| FR-236 | Other P0 features of this category | C3 | P0 | R1a (5) | UI theme and Arabic text | app | ADR-001 | S9, S18 | — | — |
| FR-237 | Themes | C3 | P1 | R2 (7); held pending DT-002 (D-079) (7) | UI theme and Arabic text | app | ADR-001 | S9 | — | — |
| FR-238 | Custom theme colours | C3 | P1 | held pending DT-002 (D-079) (37) | UI theme and Arabic text | app | ADR-001 | S9 | — | — |
| FR-239 | Other P1 features of this category | C3 | P1 | R2 (11); held pending DT-002 (D-079) (2) | UI theme and Arabic text | app | ADR-001 | S9 | — | — |
| FR-240 | Grouped P2 requirements | C3 | P2 | R3 (7) | UI theme and Arabic text | app | ADR-001 | S9 | — | — |
| FR-241 | Grouped P4 requirements | C3 | P4 | Unscheduled (1) | UI theme and Arabic text | app | ADR-001 | S9 | — | — |
| FR-242 | Save locations | C4 | P0 | R1a (5) | Storage back-ends | storage | ADR-006 | S1, S18, S19 | — | — |
| FR-243 | Categories | C4 | P0 | R1a (4) | Storage back-ends | storage | ADR-006 | S1, S18, S19 | — | — |
| FR-244 | SD card and external storage | C4 | P0 | R1a (3) | Storage back-ends | storage | ADR-006 | S1, S18, S19 | — | — |
| FR-245 | File operations | C4 | P0 | R1a (3) | Storage back-ends | storage | ADR-006 | S1, S18, S19 | — | — |
| FR-246 | Other P0 features of this category | C4 | P0 | R1a (5) | Storage back-ends | storage | ADR-006 | S1, S18, S19 | — | — |
| FR-247 | Save locations | C4 | P1 | R2 (5) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-248 | Categories | C4 | P1 | R2 (4) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-249 | SD card and external storage | C4 | P1 | R2 (4) | Storage back-ends | storage | ADR-006 | S1, S19 | NFR-SAF-04 | — |
| FR-250 | Naming | C4 | P1 | R2 (4) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-251 | Temporary files | C4 | P1 | R2 (7) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-252 | File operations | C4 | P1 | R2 (4); held pending DT-002 (D-079) (3) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-253 | Folder picker | C4 | P1 | held pending DT-002 (D-079) (9) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-254 | Download editor | C4 | P1 | held pending DT-002 (D-079) (3) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-255 | Other P1 features of this category | C4 | P1 | R2 (13); held pending DT-002 (D-079) (5) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-256 | Grouped P2 requirements | C4 | P2 | R3 (10) | Storage back-ends | storage | ADR-006 | S1, S19 | NFR-SAF-04 | — |
| FR-257 | Grouped P4 requirements | C4 | P4 | Unscheduled (2) | Storage back-ends | storage | ADR-006 | S1, S19 | — | — |
| FR-258 | Backup | C5 | P0 | R1a (3) | Settings store and backup | data, sync | ADR-019 | S18 | — | No ADR for backup format; Database_Design only |
| FR-259 | Startup | C5 | P0 | R1a (4) | Background execution host; Settings store and backup | data, scheduler, sync | ADR-005, ADR-019 | S6, S8, S18 | — | No ADR for backup format; Database_Design only |
| FR-260 | Exit behaviour | C5 | P0 | R1a (3) | Settings store and backup | data, sync | ADR-019 | S18 | — | No ADR for backup format; Database_Design only |
| FR-261 | Profiles | C5 | P0 | R1a (3) | Settings store and backup | data, sync | ADR-019 | S18 | — | No ADR for backup format; Database_Design only |
| FR-262 | Other P0 features of this category | C5 | P0 | R1a (8) | Background execution host; Settings store and backup | data, scheduler, sync | ADR-005, ADR-019 | S6, S8, S18 | — | No ADR for backup format; Database_Design only |
| FR-263 | Settings structure | C5 | P1 | R2 (5) | HTTP/3 lane (Cronet); Settings store and backup | data, protocol-h3, sync | ADR-002, ADR-019 | S20 | — | No ADR for backup format; Database_Design only |
| FR-264 | Exit behaviour | C5 | P1 | R2 (3) | Settings store and backup | data, sync | ADR-019 | — | — | No ADR for backup format; Database_Design only |
| FR-265 | Backup | C5 | P1 | R2 (6); held pending DT-002 (D-079) (8) | Background execution host; Settings store and backup | data, scheduler, sync | ADR-005, ADR-019 | S6, S8 | NFR-SAF-01 | No ADR for backup format; Database_Design only |
| FR-266 | Settings sections | C5 | P1 | held pending DT-002 (D-079) (12) | Settings store and backup | data, sync | ADR-019 | — | NFR-SAF-04 | No ADR for backup format; Database_Design only |
| FR-267 | Other P1 features of this category | C5 | P1 | R2 (16); held pending DT-002 (D-079) (2) | Rate limiter; Settings store and backup | data, engine-core, sync | ADR-017, ADR-019 | X4 | NFR-SAF-01, NFR-SAF-04 | No ADR for backup format; Database_Design only |
| FR-268 | Grouped P2 requirements | C5 | P2 | R3 (3) | Settings store and backup | data, sync | ADR-019 | — | NFR-SAF-05 | No ADR for backup format; Database_Design only |
| FR-269 | Permissions | C6 | P0 | R1a (5) | Essential safety items | security | — | S18 | NFR-SAF-04 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-270 | Other P0 features of this category | C6 | P0 | R1a (4); held pending DT-002 (D-079) (1) | Essential safety items | security | — | S18 | NFR-SAF-01, NFR-SAF-02 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-271 | Password vault | C6 | P1 | R2 (4) | Essential safety items | security | — | — | NFR-SAF-01 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-272 | Privacy | C6 | P1 | R2 (4) | Essential safety items | security | — | — | — | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-273 | Certificates | C6 | P1 | R2 (3) | Essential safety items | security | — | — | NFR-SAF-02, NFR-SAF-05 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-274 | Browser privacy | C6 | P1 | held pending DT-002 (D-079) (3) | Essential safety items | security | — | — | — | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-275 | Website permissions | C6 | P1 | held pending DT-002 (D-079) (9) | Essential safety items | security | — | — | NFR-SAF-04 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-276 | Password manager | C6 | P1 | held pending DT-002 (D-079) (7) | Essential safety items | security | — | — | NFR-SAF-01 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-277 | Permissions | C6 | — | none — emptied in Phase 8 correction round 3 (0 rows; number kept) | Essential safety items | security | — | — | — | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-278 | Other P1 features of this category | C6 | P1 | R2 (3); held pending DT-002 (D-079) (2) | Essential safety items | security | — | — | NFR-SAF-01, NFR-SAF-04, NFR-SAF-05 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing |
| FR-279 | Grouped P2 requirements | C6 | P2 | R3 (6) | Essential safety items | security | ADR-013 | — | NFR-SAF-01, NFR-SAF-02, NFR-SAF-04 | Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Phase 2) missing (Board ruling D-091 (2026-11-18): S-0100 loopback endpoint joins; its home is the local API surface of ADR-013) |
| FR-280 | Error explanations | C7 | P0 | R1a (3) | Event log and statistics | data, diagnostics | ADR-014 | S18 | NFR-SAF-03, NFR-SAF-05 | — |
| FR-281 | Other P0 features of this category | C7 | P0 | R1a (2) | Event log and statistics | data, diagnostics | ADR-014 | S18 | — | — |
| FR-282 | History | C7 | P1 | R2 (4) | Event log and statistics | data, diagnostics | ADR-014 | — | — | — |
| FR-283 | Logs | C7 | P1 | R2 (7) | Event log and statistics | data, diagnostics | ADR-014 | — | — | — |
| FR-284 | Debug export | C7 | P1 | R2 (3) | Event log and statistics; Plug-in host | data, diagnostics, plugin-host | ADR-012, ADR-014, ADR-019 | — | NFR-SAF-05 | — |
| FR-285 | Help | C7 | P1 | held pending DT-002 (D-079) (4) | Background execution host; Event log and statistics | data, diagnostics, scheduler | ADR-005, ADR-014 | S6, S8 | — | — |
| FR-286 | Userscripts | C7 | P1 | held pending DT-002 (D-079) (6) | Event log and statistics | data, diagnostics | ADR-014 | — | — | — |
| FR-287 | Properties | C7 | P1 | held pending DT-002 (D-079) (9) | Event log and statistics | data, diagnostics | ADR-014 | — | — | — |
| FR-288 | Errors | C7 | P1 | held pending DT-002 (D-079) (1) | Event log and statistics | data, diagnostics | ADR-014 | S1, S19 | — | — |
| FR-289 | Other P1 features of this category | C7 | P1 | R2 (7); held pending DT-002 (D-079) (1) | Event log and statistics | data, diagnostics | ADR-014 | — | NFR-SAF-02, NFR-SAF-03 | — |
| FR-290 | Grouped P2 requirements | C7 | P2 | R3 (7) | Event log and statistics | data, diagnostics | ADR-014 | — | NFR-SAF-04 | — |
| FR-291 | Grouped P4 requirements | C7 | P4 | Unscheduled (2) | Event log and statistics | data, diagnostics | ADR-014 | — | — | — |
| FR-292 | Link handling | C8 | P0 | R1a (4) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S1, S6, S8, S9, S18, S19 | — | — |
| FR-293 | Intent API | C8 | P0 | R1a (5) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9, S18 | — | — |
| FR-294 | Other P0 features of this category | C8 | P0 | R1a (8) | Arabic text; Background execution host; Platform integration; Signing key and self-updater | app, capture, scheduler, updater | ADR-001, ADR-005, ADR-015, ADR-019 | S6, S8, S9, S15, S18 | — | Sponsor actions: package-name freeze and signing key (SP-2, SP-3; S13 key custody); no registration (D-077) |
| FR-295 | Link handling | C8 | P1 | R2 (4) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | — | — |
| FR-296 | Intent API | C8 | P1 | R2 (5) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | — | — |
| FR-297 | Permissions | C8 | — | none — emptied in Phase 8 correction round 3 (0 rows; number kept) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | — | — |
| FR-298 | System download service | C8 | P1 | R2 (6) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | — | — |
| FR-299 | Other P1 features of this category | C8 | P1 | R2 (7); held pending DT-002 (D-079) (5) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | NFR-SAF-04 | — |
| FR-300 | Grouped P2 requirements | C8 | P2 | R3 (12) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | — | — |
| FR-301 | Grouped P4 requirements | C8 | P4 | Unscheduled (2) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9 | — | — |
| FR-302 | Distribution | C9 | P0 | R1a (3) | Signing key and self-updater | updater, app | ADR-015, ADR-019 | S15, S18 | — | Sponsor actions: package-name freeze and signing key (SP-2, SP-3; S13 key custody). No developer registration (D-077). C-0515 "Rate this app" hidden in the direct-APK build (no store listing). The updater criterion (release key, no downgrade) is FR-294's, not FR-302's (review C-6) |
| FR-303 | Distribution | C9 | P1 | R2 (4) | Signing key and self-updater | updater | ADR-015, ADR-019 | S15 | — | Sponsor actions: package-name freeze and signing key (SP-2, SP-3). No developer registration (D-077); off-Play distribution only |
| FR-304 | Other P1 features of this category | C9 | — | none — emptied in Phase 8 correction round 3 (0 rows; number kept) | Signing key and self-updater | updater | ADR-015, ADR-019 | S15 | — | Sponsor actions: package-name freeze and signing key (SP-2, SP-3). No developer registration (D-077). Row ODM-1290 rests on the repackaged 1DM+ copy only: held (D-079 (5)) |
| FR-305 | Other P1 features of this category | NEW-CD | P1 | R2 (3) | Content detection | (not in module catalogue) | — | X5 | NFR-SAF-03, NFR-SAF-05 | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only |
| FR-306 | Grouped P2 requirements | NEW-CD | P2 | R3 (19) | Content detection | (not in module catalogue) | — | — | — | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only |
| FR-307 | Grouped P4 requirements | NEW-ENT | P4 | Unscheduled (6) | Content detection | (not in module catalogue) | — | — | — | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only; Phase 8 dependency field gives the content-detection string for a non-content category: real dependency UNKNOWN, correct in Phase 8 re-run |
| FR-308 | Grouped P2 requirements | NEW-OD | P2 | R4 (15) | Content detection | (not in module catalogue) | — | — | NFR-SAF-03, NFR-SAF-05 | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only; Phase 8 dependency field gives the content-detection string for a non-content category: real dependency UNKNOWN, correct in Phase 8 re-run |
| FR-309 | Grouped P4 requirements | NEW-OD | P4 | Unscheduled (1) | Content detection | (not in module catalogue) | — | — | — | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only; Phase 8 dependency field gives the content-detection string for a non-content category: real dependency UNKNOWN, correct in Phase 8 re-run |
| FR-310 | Other P1 features of this category | NEW-TM | P1 | R4 (1) | Content detection | (not in module catalogue) | — | — | — | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only; Phase 8 dependency field gives the content-detection string for a non-content category: real dependency UNKNOWN, correct in Phase 8 re-run |
| FR-311 | Grouped P2 requirements | NEW-TM | P2 | R4 (7) | Content detection | (not in module catalogue) | — | — | NFR-SAF-03, NFR-SAF-05 | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only; Phase 8 dependency field gives the content-detection string for a non-content category: real dependency UNKNOWN, correct in Phase 8 re-run |
| FR-312 | Grouped P4 requirements | NEW-TM | P4 | Unscheduled (1) | Content detection | (not in module catalogue) | — | — | — | Content detection module absent from System_Architecture §4; File_Format_Registry (Phase 2) header only; Phase 8 dependency field gives the content-detection string for a non-content category: real dependency UNKNOWN, correct in Phase 8 re-run |
| FR-313 | Commit card: cost, time and risk before download (N-013) | INNOV | P3 | R2 (1) — R2a, D-084 (3); was R5 | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-314 | Use-it-before-it-expires planner (N-016) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-315 | Bundle ledger with expiry and voucher types (N-015) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-316 | Visit mode: fill a limited-time connection (N-021) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-317 | Link-expiry clock and expiry-aware queue (N-001) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-318 | Self-healing block ledger for power cuts (N-004) | INNOV | P3 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | S2 device part (50 power cuts, SHA-256 match, only the tail re-checked); X2; RT-11 (PEP §6) | — | — |
| FR-319 | Survival self-test and kill forensics (N-008) | INNOV | P1 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-320 | Decision trace: a 'why?' on everything (N-087) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-321 | Built-in offline sharing with resume and verification (N-028) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-322 | Sneakernet shopping list (N-029) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-323 | Offline app and engine updates phone to phone (N-106) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-324 | Genuine-copy verifier (N-111) | INNOV | P1 | R2 (1) | Innovation on R1 core; APK hash and signing-certificate check of copies of this app (D-083 (1) narrow scope) | data, engine-core, updater | ADR-004, ADR-015 | S15 | NFR-SAF-05 | — |
| FR-325 | Provenance record for every file (N-061) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-326 | Family profiles with an approval queue (N-064) | INNOV | P3 | R5+ (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-327 | Verified resume by overlap and sampling (N-003) | INNOV | P1 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-328 | Trickle mode for very slow links (N-006) | INNOV | P1 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-329 | Arabic-first interface engineering (N-084) | INNOV | P3 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-330 | Screen-reader-complete experience (N-085) | INNOV | P3 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-331 | Simple and expert modes with bundled searchable Arabic help (N-086) | INNOV | P3 | R1a (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-332 | Re-capture recipe for expired links (N-002) | INNOV | P3 | R2 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-333 | Voucher and captive-network guard (N-007) | INNOV | P3 | R2 (1) | Innovation on R1 core | data, engine-core | ADR-004 | X5 | — | — |
| FR-334 | Grouped P3 innovations: 01 Reliability & recovery | INNOV | P3 | R5+ (4) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-335 | Grouped P3 innovations: 02 Data cost & weak networks | INNOV | P3 | R5 (8) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-336 | Grouped P4 innovations: 02 Data cost & weak networks | INNOV | P4 | Unscheduled (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-337 | Grouped P3 innovations: 03 Intelligence (on-device) | INNOV | P3 | R5+ (9) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-338 | Grouped P3 innovations: 04 Universality & plugins | INNOV | P3 | R5+ (9) (N-052 DEFERRED, D-084 (2)) | Innovation on R1 core; Plug-in host | data, engine-core, plugin-host | ADR-004, ADR-012, ADR-019 | — | — | — |
| FR-339 | Grouped P3 innovations: 05 Trust & safety | INNOV | P3 | R5 (2) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-340 | Grouped P3 innovations: 06 Multi-device & remote | INNOV | P3 | R5+ (6) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-341 | Grouped P4 innovations: 06 Multi-device & remote | INNOV | P4 | Unscheduled (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-342 | Grouped P3 innovations: 07 Organisation & lifecycle | INNOV | P3 | R5+ (8) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-343 | Grouped P3 innovations: 08 UX & accessibility | INNOV | P3 | R5+ (5) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-344 | Grouped P3 innovations: 09 Developer & power-user surface | INNOV | P3 | R5+ (6) | Innovation on R1 core; Plug-in host | data, engine-core, plugin-host | ADR-004, ADR-012, ADR-019 | — | — | — |
| FR-345 | Grouped P3 innovations: 10 Energy & device health | INNOV | P3 | R5+ (4) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-346 | Grouped P3 innovations: 11 Community & distribution | INNOV | P3 | R5+ (3) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-347 | Grouped P4 innovations: 11 Community & distribution | INNOV | P4 | Unscheduled (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-348 | Resume after process death and power loss | A1 | P0 | R1a (5) | Engine core; Segmented HTTP transport | data, engine-core, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-019 | S2, S16, S18, X2, X3, X4 | — | — |
| FR-349 | Grouped P2 requirements — R4 part (split from FR-021) | A1 | P2 | R4 (2) | Engine core; Segmented HTTP transport; Plug-in host (rows A-0071 plug-in retry count, X-0012 plug-in matching order) | data, engine-core, plugin-host, protocol-http | ADR-001, ADR-002, ADR-003, ADR-004, ADR-012, ADR-019 | S2, S16, X2, X3, X4 | — | — |
| FR-350 | Other P1 features of this category — R2 part (split from FR-028) | A2 | P1 | R2 (2) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | — | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-351 | Other P1 features of this category — R4 part (split from FR-028) | A2 | P1 | R4 (1) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | — | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-352 | Grouped P2 requirements — R4 part (split from FR-029) | A2 | P2 | R4 (11) | Engine core; Protocol client libraries | data, engine-core, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-019 | S16 | NFR-SAF-02, NFR-SAF-05 | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-353 | Sources and metadata — R3 part (split from FR-054) | A4 | P1 | R3 (1) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-354 | Files and download control — R3 part (split from FR-057) | A4 | P1 | R3 (2) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-355 | Other P1 features of this category — R3 part (split from FR-062) | A4 | P1 | R3 (3) | Storage back-ends; Torrent wrapper | storage, torrent | ADR-006, ADR-007, ADR-019 | S1, S3, S19 | — | — |
| FR-356 | Cross-device — R4 part (split from FR-069) | A5 | P1 | R4 (2) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | NFR-SAF-01 | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-357 | Other P1 features of this category — R2 part (split from FR-070) | A5 | P1 | held pending DT-002 (D-079) (1) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | — | Architecture deferred: `hosters`/`sync` outside Wave 1 depth (System_Architecture §13.1; Overnight_Open_Decisions OD-8); lawyer review pending (build plan §5.6) |
| FR-358 | Other P1 features of this category — R4 part (split from FR-070) | A5 | P1 | R4 (1) | Credential vault; Engine core; Legal review; Provider or remote API | data, engine-core, hosters, remote, security, sync | ADR-001, ADR-004, ADR-013, ADR-019 | — | — | Architecture deferred: `hosters`/`sync` outside Wave 1 depth (System_Architecture §13.1; Overnight_Open_Decisions OD-8); lawyer review pending (build plan §5.6) |
| FR-359 | Grouped P2 requirements — R3 part (split from FR-071) | A5 | P2 | R3 (28) | Credential vault; Engine core; Legal review; Plug-in host; Provider or remote API | data, engine-core, hosters, plugin-host, remote, security, sync | ADR-001, ADR-004, ADR-012, ADR-013, ADR-019 | — | NFR-SAF-01, NFR-SAF-03 | Lawyer review pending (build plan §5.6); hosters and sync have no ADR (System_Architecture §4, §11) |
| FR-360 | Grouped P2 requirements — R4 part (split from FR-100) | B1 | P2 | R4 (1) | Intent API and share target; Data model | capture, data | ADR-004, ADR-008, ADR-016 | — | NFR-SAF-03 | — |
| FR-361 | Stream protocols — R4 part (split from FR-149) | B3 | P1 | R4 (1) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-362 | Metadata — R2 part (split from FR-151) | B3 | P1 | R2 (4) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-363 | Overlay player — R4 part (split from FR-156) | B3 | P1 | held pending DT-002 (D-079) (2) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | — | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-364 | Other P1 features of this category — R4 part (split from FR-157) | B3 | P1 | R4 (1) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg) | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-019 | S4, S5, S11, S12 | NFR-SAF-03 | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-365 | Grouped P2 requirements — R4 part (split from FR-158) | B3 | P2 | R4 (31); not scheduled until legal review (1: B-0277) | DRM detection and refusal; Extractor Pack over IPC; Media merge (Media3, LGPL FFmpeg); Plug-in host | browser, media, pipeline, plugin-host | ADR-008, ADR-009, ADR-010, ADR-011, ADR-012, ADR-019 | S4, S5, S11, S12 | NFR-SAF-05 | Lawyer review of licence strategy (b) pending (D-076; S12) |
| FR-366 | Page saving — R4 part (split from FR-161) | B4 | P1 | R4 (1) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-367 | Grouped P2 requirements — R4 part (split from FR-164) | B4 | P2 | R4 (7) | Built-in browser | browser, capture | ADR-008, ADR-019 | S5 | — | — |
| FR-368 | Duplicates — R3 part (split from FR-171) | B5 | P1 | R3 (1) | Archive and checksum libraries; Storage back-ends | pipeline, storage | ADR-006, ADR-016 | S1, S19 | NFR-SAF-06 | Archive library choice has no ADR (System_Architecture §11) |
| FR-369 | Other P1 features of this category — R4 part (split from FR-183) | B6 | P1 | R4 (2) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8 | — | — |
| FR-370 | Grouped P2 requirements — R4 part (split from FR-184) | B6 | P2 | R4 (11) | Background execution host; Queue engine | engine-core, scheduler | ADR-001, ADR-005 | S6, S7, S8 | — | — |
| FR-371 | Grouped P2 requirements — R3 part (split from FR-188) | B7 | P2 | R3 (7) | Built-in browser; Credential vault; Hoster login in browser; Plug-in host | browser, capture, hosters, plugin-host, security | ADR-008, ADR-012, ADR-019 | S5 | NFR-SAF-01 | hosters has no ADR (System_Architecture §4, §11) |
| FR-372 | Grouped P2 requirements — R4 part (split from FR-290) | C7 | P2 | R4 (2) | Event log and statistics | data, diagnostics | ADR-014 | — | — | — |
| FR-373 | Android TV interface (R4 part, split from FR-294) | C8 | P0 | R4 (1) | Arabic text; Background execution host; Platform integration | app, capture, scheduler | ADR-001, ADR-005 | S6, S8, S9, S18 | — | — |
| FR-374 | Grouped P3 innovations: 01 Reliability & recovery — R5 part (split from FR-334) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-375 | Grouped P3 innovations: 02 Data cost & weak networks — R5+ part (split from FR-335) | INNOV | P3 | R5+ (6) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-376 | Grouped P3 innovations: 03 Intelligence (on-device) — R5 part (split from FR-337) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-377 | Grouped P3 innovations: 05 Trust & safety — R5+ part (split from FR-339) | INNOV | P3 | R5+ (2) | Innovation on R1 core; route policy with leak guard (N-066) uses the ProxyResolver (ADR-019) | data, engine-core, net | ADR-004, ADR-019 | — | — | — |
| FR-378 | Grouped P3 innovations: 06 Multi-device & remote — R5 part (split from FR-340) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-379 | Grouped P3 innovations: 08 UX & accessibility — R5 part (split from FR-343) | INNOV | P3 | R5 (2) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-380 | Grouped P3 innovations: 10 Energy & device health — R5 part (split from FR-345) | INNOV | P3 | R2 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-381 | Grouped P3 innovations: 11 Community & distribution — R5 part (split from FR-346) | INNOV | P3 | R5 (1) | Innovation on R1 core | data, engine-core | ADR-004 | — | — | — |
| FR-382 | Waste meter and true on-wire cost (N-022) (split from FR-335) | INNOV | P3 | R2 (1) | Innovation on R1 core; byte accounting (System_Architecture §13.3, PS-15) | data, engine-core | ADR-004 | — | — | — |
| FR-383 | Delta updates for the app itself (N-107) (split from FR-346) | INNOV | P3 | R3 (1) | Innovation on R1 core; self-updater (hash and signing-certificate check, full-package fallback) | data, engine-core, updater | ADR-004, ADR-015 | S15 | NFR-SAF-05 | — |
| FR-384 | HLS and DASH as download protocols — R1b part (split from FR-023) | A2 | P0 | R1b (2) | Engine core; Protocol client libraries; Media3/FFmpeg merge (HLS/DASH) | data, engine-core, media, pipeline, protocol-ftp/sftp/smb | ADR-001, ADR-002, ADR-004, ADR-011, ADR-019 | S11, S16, S18 | — | Protocol library choice not yet a separate ADR (System_Architecture §11) |
| FR-385 | Other P1 features of this category | NEW-OD | P1 | R4 (1) | Segmented HTTP transport; catalogue parsing | capture, protocol-http | ADR-002 | — | NFR-SAF-02 | — (reviewed by hand, Board ruling D-091 (2026-11-18): R-0078 is an OPDS 1.2 catalogue client — HTTP fetch of Atom feeds and acquisition links; the D-088 copy from FR-308 gave a content-detection dependency and an open node that do not apply) |
| FR-386 | Grouped P2 requirements | C9 | P2 | R3 (1) | Release engineering (dependency inventory, licence texts, SPDX SBOM); About / licences screen | app | ADR-015 | — | — | — (reviewed by hand, Board ruling D-091 (2026-11-18): S-0031 is a release artefact checked at each build; it needs no sponsor signing action of its own and no proxy stack — ADR-019, S15 and SP-2/SP-3 copied from FR-303 removed) |
| FR-387 | Grouped P4 requirements | C5 | P4 | Unscheduled (1) | Settings store | data | ADR-016 | — | — | — (reviewed by hand, Board ruling D-091 (2026-11-18): S-0066 application instance name is one setting in the single-writer database; backup format and ADR-019 copied from FR-268 do not apply) |

## 10. Ordered critical path

The path below is the longest chain of "cannot start before" relations from today to the R1 gate, then the release chain. Durations are not part of this map; see Development_Roadmap.md §5 for labelled estimates.

| Step | Item | Cannot start before | Why it is critical | Source |
|---|---|---|---|---|
| CP-1 | Phase 11 decision (Board, then sponsor) | Phase 10 gate | No coding before Phase 11 approval | Research_Standards §27; D-076 (c) |
| CP-2 | SP-2 freeze package names (core, pack) | CP-1 (can be prepared now) | Key generation needs the final names; a later registration (if D-077 is revisited) needs them unchanged | BP §2.3 steps 1–2; D-076 (a); D-077 |
| CP-3 | SP-3 generate and back up signing keys; one recovery test | CP-2 | A lost key means no update path for installed users and no later registration | BP §9.1; team7 §4.1; D77-8 |
| CP-4 | **Removed from the critical path (D-077).** Formerly SP-4 registration attempt (S13). Its place is a non-blocking decision point: D-077 revisit before the first public release | — | Nothing waits on it | D-077; Release_Strategy RS-D3 |
| CP-5 | SP-5 lawyer opinion on strategy (b) and IPC separation (S12) — requested at CP-1, needed at R4 entry (CP-16), not before R1a coding | CP-1 | The R1a core links only permissive libraries (NFR-COMP-08); site extraction is R4 | ADR-009; Development_Roadmap §4.1 exit 3 |
| CP-6 | SP-9 + S18: ADM device inventory, ADM/1DM/FDM baseline | device access | Parity list freezes R1 scope; PS thresholds come from it | BP §5.2, §12 B; Performance_Standards §1 rule 5 |
| CP-7 | Device spikes that can change the R1a architecture: S2 device part, S6, S7, S8, S1, S19; JVM tests OkHttp OT-1…OT-6 | devices (SP-8); OkHttp dependency fetch | S6–S8 are an entry condition of the R1a freeze (RT-OBJ-013); BP §6: "S2, S6, S1 … first because their failure changes the architecture" (S13 dropped by D-077) | BP §6 last line; Development_Roadmap §4.0 |
| CP-8 | Remaining R0 verdicts: S18 (ADM inventory and baseline), S9 (Arabic text) by R1a exit, S16 device part (OkHttp proxy path, ADR-019) before FR-032 is accepted | devices (SP-8) | S16 found a silent proxy bypass on the JVM, so ADR-019 cannot leave Proposed without it. S3, S5 move to the R1b freeze (CP-13b) | Development_Roadmap §4.0 |
| CP-9 | Re-read ADR-002…ADR-006, ADR-016 and ADR-019 against the R0 verdicts; accept or reopen | CP-7, CP-8 | "Any spike marked FAILED reopens its ADR" | System_Architecture §10 |
| CP-10 | R0 engineering base: repository with module-graph check; CI with licence scan, SBOM, 16 KB check; product fault-injection server; reference devices and SD/OTG media | CP-1 | BP §12 E; the spike rig is throwaway and is not reused (D-076 (c)) | BP §12 E; D-076 |
| CP-11 | R1a build, inside-out: `engine-core` + journal → `protocol-http` → `storage` → `scheduler` host → `data` + list UI → `capture` (share, VIEW, copied-link offer, intent API) → `updater` | CP-9, CP-10, R0 velocity re-estimate | Dependency direction points inward (DR1); browser, torrent and media merge are R1b | System_Architecture §5; Development_Roadmap §4.2 |
| CP-12 | S15 verdict (incl. refused update of an unverified app) | before `updater` is accepted (R1a exit) | The in-app updater is R1a P0 content; D-077 makes the refused-update path likely after enforcement | ADR-015 item 9; D77-4 |
| CP-13 | R1a gate (exit criteria in Development_Roadmap §4.2) | CP-11, CP-12; closed direct-APK test (no 200-tester target, review C-2) | First release | Development_Roadmap §4.2; Quality_Acceptance_Standards §3 |
| CP-13b | R1b: S3, S5, S11 verdicts → ADR-007, -008, -011, -018 re-read → `browser` + sniffer → `media` merge → `torrent` → R1b gate (Development_Roadmap §4.2b) | CP-13 (or CP-13 accepted, team of four in parallel) | Rest of ADM's T0 | RT-OBJ-012 |
| CP-14 | R2a, then R2b (R2b's N-002 needs R2a's FR-305); 1DM+-only rows held until confirmed on the genuine app (D-079 (5)) | CP-13b; S10, S17, S20 verdicts | Release chain | §8.1, §8.4; D-079 |
| CP-15 | R3 | R2a, R2b; ON-4 | | BP §5.5 |
| CP-16 | R4 | R3; SP-5, SP-6; S4, S12; ON-5 | Extractor Pack and hosters | BP §5.6 |
| CP-17 | R5 | R4 (BP order); SP-10 | | BP §5.7 |

Parallel tracks off the critical path: D-077 revisit (sponsor, before the first public release); SP-7 answers (needed before the R1a UI freeze: Q1 numerals, Q2 help bundling, Q3 devices, Q7 Huawei); S10, S17, S20 (before R2a); S4 (before R4); the Phase 5–7 re-runs on the full baseline (D-075).

## 11. Coverage and completeness report

### 11.1 Coverage of FR-001…FR-387

Re-computed with Python (`python3 -I`) from the §9 table in the sync pass after Phase 8 correction round 3 (2026-11-18, evening). FR-384 numbers exist; 381 are active, because FR-277, FR-297 and FR-304 were emptied by Phase 8 (no prioritised row) and are not counted. Correction-round-2 values are in brackets where they changed. *Re-checked with Python after Board ruling D-084 (2026-11-18): no figure in this table changes — the 381 active FRs and their priorities are unchanged (FR-072 keeps 4 rows, FR-189 1, FR-338 9; FR-313 moves to R2a at the same priority P3), no test case was added or retired (TC-00570 amended only), and no ADR, spike or open-node link changed.*

**Board ruling D-091 (2026-11-18) (current; re-computed with Python from the §9 table and the test inventory):**

| Priority | FRs | With a sourced dependency row | With ≥ 1 ADR | Linked to ADR-018 | Linked to ADR-019 | With ≥ 1 spike or device test | With ≥ 1 open node | With ≥ 1 active (PLANNED) test case | Only HELD test cases (D-079) | No test case |
|---|---|---|---|---|---|---|---|---|---|---|
| P0 | 87 | 87 | 85 | 2 | 46 | 87 | 19 | 87 | 0 | 0 |
| P1 | 201 | 201 | 192 | 3 | 118 | 152 | 66 | 157 | 44 | 0 |
| P2 | 34 | 34 | 31 | 0 | 17 | 22 | 15 | 8 | 0 | 26 |
| P3 | 38 | 38 | 38 | 0 | 3 | 3 | 0 | 8 | 0 | 30 |
| P4 | 23 | 23 | 20 | 0 | 9 | 13 | 9 | 0 | 0 | 23 |
| **Total** | **383** | **383 (100%)** | **366 (95.6%)** | **5** | **193** | **277 (72.3%)** | **109 (28.5%)** | **260** | **44** | **79** |

Board ruling D-088 (2026-11-18) (history):

| Priority | FRs | With a sourced dependency row | With ≥ 1 ADR | Linked to ADR-018 | Linked to ADR-019 | With ≥ 1 spike or device test | With ≥ 1 open node | With ≥ 1 active (PLANNED) test case | Only HELD test cases (D-079) | No test case |
|---|---|---|---|---|---|---|---|---|---|---|
| P0 | 87 | 87 | 85 | 2 | 46 | 87 | 19 | 87 | 0 | 0 |
| P1 | 201 | 201 | 191 | 3 | 118 | 152 | 67 | 157 | 44 | 0 |
| P2 | 34 | 34 | 30 | 0 | 18 | 23 | 16 | 8 | 0 | 26 |
| P3 | 38 | 38 | 38 | 0 | 3 | 3 | 0 | 8 | 0 | 30 |
| P4 | 23 | 23 | 20 | 0 | 10 | 13 | 10 | 0 | 0 | 23 |
| **Total** | **383** | **383 (100%)** | **364 (95.0%)** | **5** | **195** | **278 (72.6%)** | **112 (29.2%)** | **260** | **44** | **79** |

Before D-088 (history):

| Priority | FRs | With a sourced dependency row | With ≥ 1 ADR | Linked to ADR-018 | Linked to ADR-019 | With ≥ 1 spike or device test | With ≥ 1 open node | With ≥ 1 active (PLANNED) test case | Only HELD test cases (D-079) | No test case |
|---|---|---|---|---|---|---|---|---|---|---|
| P0 | 87 [86] | 87 | 85 [84] | 2 | 46 [45] | 87 [86] | 19 | 87 [86] | 0 | 0 |
| P1 | 201 [200] | 201 | 192 [190] | 3 | 118 [119] | 152 [153] | 66 [69] | 157 [200] | 44 | 0 |
| P2 | 33 | 33 | 29 | 0 | 17 | 22 | 15 | 8 [5] | 0 | 25 |
| P3 | 38 [40] | 38 | 38 [40] | 0 | 3 | 3 [2] | 0 | 8 [9] | 0 | 30 |
| P4 | 22 | 22 | 19 | 0 | 9 | 13 | 9 | 0 | 0 | 22 |
| **Total** | **381** | **381 (100%)** | **363 (95.3%)** | **5** | **193** | **277 (72.7%)** | **109 (28.6%)** [112] | **260** [300] | **44** | **77** |

Notes. (1) 18 active FRs have no ADR: 10 C6 FRs (FR-269…FR-279 less the emptied FR-277) rest on System_Architecture §9 (the six §24 items); 8 NEW-category FRs (FR-305…FR-312) have no design (ON-7, ON-8). (2) ADR-019 counts include FRs linked by the DR11 rule (§9.1 rule 8 (b)); 6 FRs have it as the deciding ADR (FR-032, FR-037, FR-043, FR-044, FR-045, FR-377). (3) Open nodes: 109, down from 112 — FR-108 and FR-116 no longer count (OD-6 approved by sponsor ruling D-078), FR-277 and FR-304 are emptied; FR-384 counts (it inherits FR-023's "protocol library choice not yet a separate ADR"). (4) Priority moves since round 2: FR-319, FR-327, FR-328 (N-008, N-003, N-006) are P1 in R1a (GIP C-1); FR-324 (N-111) is P1 in R2 (GIP C-2 in the narrow form of D-083 (1), sync pass; linked to `updater`, ADR-015, S15); the three emptied FRs are gone; FR-384 adds a P0 FR; FR-382 and FR-383 add two P3 FRs. (5) Test cases (`03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`; Board ruling D-093 (2026-11-19): 1,151 cases, 798 PLANNED, 49 HELD, 304 RETIRED; Board ruling D-091, as of 2026-11-18: 1,138 cases, 787 PLANNED, 49 HELD, 302 RETIRED; sync pass: 1,117 cases: 767 PLANNED, 49 HELD, 301 RETIRED; TC-01117 added for FR-324 in the sync pass): the 44 P1 FRs with only HELD cases are FRs whose cited rows are all held under D-079; their cases return to PLANNED when DT-002 confirms the rows. The 77 P2–P4 FRs without a case are deferred by Board ruling D-083 (2): row-level criteria and tests for P2–P4 are written when each row is scheduled for a release.

### 11.2 Coverage of other node types

| Node type | Total | Placed in the map | Source of the total |
|---|---|---|---|
| NFR | 80 | 80 (§8.3; NFR-REL-11, NFR-COMP-09 and NFR-LEG-03 added in the sync pass) | Non_Functional_Requirements.md: 80 distinct NFR IDs by Python count. The NFR file's own count line says 79 (it does not count NFR-LEG-03 from the circumvention correction); corrected there in the sync pass |
| PS | 24 | 24 (through §8.3 and §5) | Performance_Standards.md §3 |
| ADR | 19 | 19 (§3, §4; every ADR ADR-001…ADR-019 is reached by at least one FR in §9; Python check) | ADR folder |
| Modules | 20 (numbers 1–21, 19 absent) | 20 (§2, §3) | System_Architecture §4 |
| Spikes | S1–S20 and X2–X6 | all; S14 undefined (ON-12) | BP §6; SPIKES/ |
| Spike defects | 7 | 7 (§8.2) | SPIKES/SUMMARY.md |
| Sponsor and external actions | 11 | 11 (§6) | this document |

### 11.3 Verdict on completeness

- **Coverage: complete as a map.** Every active FR (381 of 381; FR-382…FR-384 added, FR-277, FR-297, FR-304 emptied), every NFR (80 of 80) and every ADR (19 of 19) has a sourced place; every module, spike and spike defect is placed.
- **Correctness: improved, not proven.** The FR table is still derived mechanically from Phase 8's category-level `dependencies` strings (§9.1). Correction round 2 fixed the edges the re-review found wrong (FR-373, FR-318) and three more found by the hand review of the 33 split FRs (FR-349, FR-352, FR-360, FR-367); the innovation FRs (FR-313…FR-346, FR-382, FR-383) and the 315 non-split FRs were not reviewed by hand, so other inherited category edges may still be wrong.
- **Resolution: not complete.** 109 FRs depend on at least one open node (§7). Thirteen open nodes remain. ON-1, ON-2, ON-9, ON-10, ON-11 and the lawyer part of ON-14 exist because Phases 2, 5, 6 and 7 are drafts with open gates, and are not RD's to close. ON-3…ON-8 belong to a Phase 8/9 re-run. ON-12 needs the build-plan owner. 87 active FRs carry rows held under D-079 (53 of them hold only held rows); they enter no release until DT-002 or a genuine 1DM APK confirms the rows.
- **Reading for the Phase 10 exit.** See Development_Roadmap.md, "Phase 10 exit check".

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- SP-6 and the debrid dependency row annotated; S4 no longer measures JavaScript challenge solving (ADR-010 as corrected). Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — correction round 3 (Chief Architect with RD, 2026-11-18)

| Item | Change | Where |
|---|---|---|
| C-1, RT-OBJ-009, ID-1 | S13 reduced to key custody; SP-4 withdrawn (replaced by a non-blocking D-077 revisit); CP-4 removed from the critical path; SP-2/SP-3 no longer point to SP-4; NFR-COMP-06 and FR-294 no longer gated on S13 | §3, §4, §5, §6, §8.3, §9, §10 |
| C-6 (FR-302) | FR-302 row: no registration; C-0515 hidden without a store listing; updater criterion belongs to FR-294; FR-303/FR-304 rows aligned (ODM-1290 held, D-079) | §9 |
| RT-OBJ-012, RT-OBJ-013 | Critical path rebuilt for R1a/R1b; S6–S8 before the R1a freeze; S3/S5/S11 at the R1b freeze; SP-5 lawyer opinion moved to R4 entry | §5 note, §6, §8.4, §10 |
| C-2 | CP-13 no longer waits for ≥ 200 beta testers; SP-10 rewritten | §6, §10 |
| C-5, RT-OBJ-002, D-079 | 1DM+-only rows held for R2a and R2b | §8.4, §10 |
| C-13 | ADR-005 risk "UIDT unproven" carried through CP-7 | §10 |
| C-17 | Risk cross-reference is in Development_Roadmap §7 | — |
| D-078 | "provisional — overnight decision awaiting the sponsor" replaced by "approved by sponsor ruling D-078"; header lists OD-1…OD-4, OD-6…OD-8 approved, OD-5 open | Throughout |
| Not redone | The FR table (§9) was not regenerated in this round; counts in §11 were those of correction round 2. **Done in the sync pass below** | §9, §11 |

## Correction log — sync pass after Phase 8 correction round 3 (PM with the Chief Architect, 2026-11-18, evening)

| Item | Change | Where |
|---|---|---|
| Counts "to sync" | §9 FR table regenerated for FR-001…FR-384 from `Functional_Requirements.md` and `Feature_Prioritization.csv` (2,863 rows; 2,615 prioritised; 680 held): priority and release of 213 FRs re-read (R1 → R1a/R1b; held rows shown); essential-safety column re-computed from prioritised rows only; FR-382, FR-383, FR-384 added (§9.1 rule 10); FR-277, FR-297, FR-304 shown as emptied | §9, §9.1 rules 1 and 10 |
| §11 | Re-run with Python: 381 active FRs (P0 87, P1 201, P2 33, P3 38, P4 22), 363 with an ADR, 277 with a spike, 109 with an open node (was 112), 260 with a PLANNED case, 44 with HELD cases only, 77 P2–P4 FRs without a case (deferred by D-083 (2)); NFR total 80 | §11 |
| D-083 (1), GIP C-2 | FR-324 (N-111) P3 R5 → P1 R2, limited to hash and signing-certificate checks of copies of this app; row linked to `updater`, ADR-015, S15 | §9 |
| NFR coverage | NFR-REL-11, NFR-COMP-09, NFR-LEG-03 were missing from §8.3; added | §8.3 |
| D-083 (2) | P2–P4 test deferral recorded as a Board ruling, not an open sponsor question | §11.1 note 5 |
| ON-11 count | 2,756 → 2,615 prioritised rows | §7 |
| Stale "Not available" header line | Phases 2, 5, 6, 7 now exist as drafts (see Development_Roadmap header); the line is kept as written at 11:00 and annotated | Header |

## Correction log — Board ruling D-084 (PM with RD, 2026-11-18)

| Item | Change | Where |
|---|---|---|
| D-084 (1) | FR-072 and FR-189 release cells: the five IP-reconnect rows (A-0451, A-0452, A-0454, B-0728, B-0730) are EXCLUDED, no longer "not scheduled until legal review" | §9 |
| D-084 (2) | FR-338 R5+ (9): N-052 DEFERRED | §9 |
| D-084 (3) | FR-313 R5 → R2 (R2a); feature-to-feature row for the commit card annotated | §9, §8 |
| §11 | Re-checked with Python: unchanged (381 active FRs: P0 87, P1 201, P2 33, P3 38, P4 22; tests 1,117 / 767 active) | §11.1 |

## Correction log — Correction round 4 (Verifier with PR, 2026-11-18)

| Change | Where |
|---|---|
| IR4-04: release-row counts of ten FRs updated after five rows moved P0 → P1 (A-0225 FR-031 → FR-035, B-0625 FR-178 → FR-183, A-0392 FR-050 → FR-062, C-0112 FR-201 → FR-215, C-0209 FR-232 → FR-237); dependencies unchanged (each row joined an FR of the same category and component set) | FR table |

## Correction log — Board ruling D-088 (2026-11-18) (PM with RD)

| Change | Where |
|---|---|
| Release (rows) cells re-read from `Feature_Prioritization.csv` for the 60 FRs whose rows changed (accepted rows S-0001…S-0099, aliases, split children, re-tiered rows); FR-211 emptied (both rows are aliases of C-0050) | §9 |
| FR-385 (NEW: Research… P1 R4), FR-386 (C9 P2 R3), FR-387 (C5 P4) added; components, modules, ADRs, spikes and safety copied from FR-308, FR-303 and FR-268 (same category) — a mechanical placement like §9.1 rule 1, to be reviewed | §9 |
| §11.1 re-run with Python: 383 active FRs (P0 87, P1 201, P2 34, P3 38, P4 23); 364 with an ADR, 278 with a spike or device test, 112 with an open node, 260 with an active case, 44 with HELD cases only, 79 with none. The table before D-088 is kept below it as history | §11.1 |

## Correction log — Board ruling D-091 (2026-11-18) (PM with RD, consolidation team)

| Change | Where |
|---|---|
| §9: release (rows) and essential-safety cells re-read for the FRs touched by D-091: FR-021 col 4: R3 (39) → R3 (40); FR-062 col 4: R2 (7); held pending DT-002 (D-079) (6) → R2 (7); held pending DT-002 (D-079) (5); FR-063 col 4: R3 (43) → R3 (45), col 9: NFR-SAF-02 → NFR-SAF-02, NFR-SAF-05; FR-101 col 4: Unscheduled (13) → Unscheduled (14), col 9: — → NFR-SAF-04; FR-141 col 4: R2 (10); held pending DT-002 (D-079) (12 → R2 (11); held pending DT-002 (D-079) (12), col 9: NFR-SAF-04 → NFR-SAF-02, NFR-SAF-04; FR-158 col 4: R3 (38); not scheduled until legal revie → R3 (36); not scheduled until legal review (3: B-0386, S-0014, col 10: Lawyer review of licence strategy (b) pe → Lawyer review of licence strategy (b) pending (D-076; S12); ; FR-175 col 4: R3 (28) → R3 (29), col 7: ADR-006, ADR-016 → ADR-006, ADR-009, ADR-015, ADR-016, col 10: Archive library choice has no ADR (Syste → Archive library choice has no ADR (System_Architecture §11) ; FR-279 col 4: R3 (5) → R3 (6), col 7: — → ADR-013, col 9: — → NFR-SAF-01, NFR-SAF-02, NFR-SAF-04, col 10: Owning domain reports (UA-4, UA-3, Team  → Owning domain reports (UA-4, UA-3, Team I, UA-7, Team Q; Pha; FR-290 col 4: R3 (6) → R3 (7), col 9: — → NFR-SAF-04 | §9 |
| §9: FR-385 (OPDS catalogue client, R-0078), FR-386 (SBOM and licence texts, S-0031) and FR-387 (application instance name, S-0066) reviewed by hand — the D-088 rows had copied the components, modules, ADRs, spikes and open nodes of FR-308, FR-303 and FR-268, which do not apply; corrected to the rows' own needs (FR-385: `capture`, `protocol-http`, ADR-002, NFR-SAF-02; FR-386: `app`, ADR-015; FR-387: `data`, ADR-016); open nodes removed | §9 |
| §11.1 re-run with Python: 383 active FRs; with ≥ 1 ADR 366; open nodes 109; active test case 260; HELD only 44; none 79 | §11.1 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Note 5: current test counts (D-093: 1,151 cases, 798 PLANNED, 49 HELD, 304 RETIRED) put first; the D-091 counts marked "as of 2026-11-18". Final_Independent_Review_3.md §3 row 11 (IR8-04) | §11 notes, note 5 |
