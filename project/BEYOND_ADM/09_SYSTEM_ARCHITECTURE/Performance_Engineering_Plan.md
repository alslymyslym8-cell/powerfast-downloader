# Performance Engineering Plan — Download Module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 9 (continues in 10) — fast track D-075 |
| Owner role | Team K (performance), with AR (Deliverables_Map item 17) |
| Date | 2026-11-18 |
| Status | DRAFT — correction round 3 (Chief Architect, 2026-11-18): C-15 32-connection sweep, benchmark method alignment, RT-13/RT-14, D-078 markers (see Correction log — correction round 3). Earlier: revised after independent review (correction round 1). Entry condition not met: Phase 8 not accepted (review F-7; D-075, approved by sponsor ruling D-078). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. |
| Inputs used | BP §6 (spikes S1–S20), §7.1–7.3; T7 §8.1–8.3; Research_Standards §9c; System_Architecture.md; ADR-002, ADR-003, ADR-004, ADR-016, ADR-017, ADR-019; filed spike results `SPIKES/SUMMARY.md`, `S2`, `S16`, `X2`–`X6` `RESULT.md`; `SPIKES/DEVICE_SPIKE_REQUESTS.md`; `08_PRODUCT_REQUIREMENTS/Performance_Standards.md` (PS-01 to PS-24); review F-4, F-5, F-18 |
| Limits | No Android device was used. Every numeric budget below is a **proposal** from BP §7.3 / T7 §8.2 or marked [estimate]; none is a measured result for this product. Workspace numbers come from a Linux VM (2 vCPU Xeon 2.1 GHz, OpenJDK 21, JDK HTTP clients; **no OkHttp code ran**) and do not predict phone performance. No competitor was measured (S18 pending). |

**ملخص عربي.** (عُدّلت في جولة التصحيح الأولى: ربط أرقام PB بمعايير PS في المرحلة 8، ونتائج الـ spikes المسجّلة بدل الأرقام المؤقتة، واختبارات جديدة لـ OkHttp وللحد الأدنى للسرعة وبوابة الدخول وتغيّر الطول وسجل الكتل وسجل البيانات.) هذه الخطة تحدد ميزانيات الأداء (السرعة، المعالج، الذاكرة، الإقلاع، صحة الاستئناف، كلفة الـ checkpoint، البطارية، الحجم) كاقتراحات لا كحقائق، وتحدد كيف تُقاس: على JVM بخادم يحقن الأعطال، ثم على مصفوفة أجهزة حقيقية تشمل جهازاً بذاكرة 2 GB وجهاز Android Go. لا ندّعي أن الاتصالات الأكثر أسرع؛ كل رقم يحتاج منهج قياس وشروط خادم. الأهداف النهائية تُثبَّت بعد قياس ADM و 1DM و FDM على نفس الجهاز والشبكة والملفات (S18). للأجهزة الضعيفة سياسة «وضع الذاكرة المنخفضة» تقلل التوازي والمقاطع وحجم المخازن المؤقتة.

---

## 1. Principles

1. Never assume more parallel connections improve performance. Every performance statement states its measurement method and the server conditions (Research_Standards §9c).
2. Measurements that cannot run in the research environment are recorded as required tests, not results (§9c).
3. There is no authoritative public benchmark for Android download managers; IDM's "up to 5×" has no published method (T7 §8.1 [V]). Targets are fixed only after measuring competitors on the same device, network and files (S18), and the method is published (BP §7.3).
4. Correctness budgets (byte-exact resume) are absolute; speed budgets are relative to a baseline.
5. Budgets are tracked per device class: reference (Pixel), mid-range, low-end 2 GB, Android Go.

## 2. Performance budgets

**Crosswalk to Performance_Standards (review F-18).** The Phase 8 standards PS-01 to PS-24 govern the product; where a PB value differs from its PS, the PS wins. PB items without a PS counterpart are internal engineering budgets for profiling, not product commitments. PS items without a PB are listed after the table.

| # | PS | Metric | Definition and method | Provisional budget | Basis | Fixed by |
|---|---|---|---|---|---|---|
| PB1 | PS-01 | Throughput | Download speed ÷ curl baseline, same server, network, file; internal storage | ≥ 95% up to 1 Gbit/s | Proposal (BP §7.3; T7 §8.2) | S18; not below best competitor on same device |
| PB2 | PS-02 | Weak-link completion | Time to complete 100 MB at 1 Mbit/s with 5% loss (netem) | No number | BP §7.3 | After ADM/1DM measured under same shaping |
| PB3 | PS-03 | Engine CPU | CPU time of main process at 100 MB/s on a mid-range SoC | < 15% of one big core | Proposal | Device profiling (§5) |
| PB4 | PS-04 | Engine memory | Main-process heap + native for 8 downloads × 8 segments | < 64 MB, no growth over time | Proposal | 2 GB device |
| PB5 | PS-05 | Cold start | Launch to interactive | < 600 ms mid-range; < 1.2 s low-end | Proposal | Macrobenchmark; not worse than ADM on same device |
| PB6 | PS-06 | Resume correctness | Byte-exact file after randomised kill/resume | 100% over 10,000 cycles | Absolute target (BP §7.3) | S2 (JVM) + S2 device part |
| PB7 | PS-07 | Checkpoint loss | Data re-downloaded after a hard kill, per segment | ≤ 2 s of transfer | Proposal; VM: median 0.80 s, p90 1.80 s (S2 RESULT) | S2 device part |
| PB8 | PS-08 | Checkpoint cost | Throughput with checkpoints on ÷ throughput with checkpoints off | Cost ≤ 5% | S2 pass criterion (BP §6); VM: no measurable cost at 2 s (S2 RESULT) | S2 device part (flash sync latency) |
| PB9 | — (internal; supports PS-08) | Checkpoint latency | p95 duration of one tick (file syncs + DB transaction) for 8 × 8 segments | < 100 ms [estimate] | This plan | X2 + device |
| PB10 | PS-09 | List scale | Scroll 10,000 history items and 500 queued items | 60 fps, no jank | Proposal | Macrobenchmark |
| PB11 | PS-10 | Battery | Active Wi-Fi download energy vs Chrome for the same file | Within 10% | Proposal | Device energy measurement |
| PB12 | — (internal; NFR-BAT-02) | Idle | Idle queue | No wake locks held; no network | Proposal (T7 §8.2) | Device dumps |
| PB13 | PS-11 | Stability | Crash-free sessions; ANR rate | ≥ 99.8%; < 0.1% at 1.0 | Proposal | Opt-in reports (ADR-014) |
| PB14 | PS-12 | Base APK size | Per ABI, without optional engines | < 25 MB | Proposal | First full build |
| PB15 | PS-13 | Network switch recovery | Time to resume all segments after Wi-Fi ↔ cellular | < 3 s | Proposal | Device test |
| PB16 | PS-17 (PS gives no number; PB16 is internal) | Add-sheet latency | Share intent received → confirmation sheet visible | < 500 ms mid-range [estimate] | This plan | Macrobenchmark |
| PB17 | — (internal) | First byte | Confirm tap → first body byte written (fast server) | < 1.5 s [estimate] | This plan | Device trace |
| PB18 | PS-23 | Extraction latency | Pack `extract` → final result for a reference URL set | ≤ 10 s on a 2 GB device [estimate] (EJS-solving cases removed 2026-11-18: no challenge solver ships) | BP §6 S4 threshold | S4 |
| PB19 | PS-12 (pack size, context only) | Pack size | Extractor Pack per ABI | Recorded and shown to sponsor; no budget yet | BP §6 S4 | S4 |
| PB20 | PS-21 | Memory-limiter safety | No `MemoryLimiter` kill in one hour of stress (browser + torrent + media) on a 4 GB device | Zero kills | BP §6 S17 | S17 |
| PB21 | — (internal) | UI progress rate | Progress events delivered to UI | ≤ 4 per second per task [estimate] | API §2.9 | Profiling |

PS items with no PB row, and where this plan covers them: PS-14 rate-limit accuracy → RT-5 (ADR-017, X4); PS-15 byte accounting and leakage → RT-1, RT-12 (System_Architecture §13.3); PS-16 UI responsiveness → §5 profiling; PS-18 scheduler accuracy → §4.4; PS-19 storage write cost → RT-4 (S1); PS-20 pre-allocation → ADR-006 (X3, S19); PS-22 thermal → §5; PS-24 browser capture rate → S5 (ADR-008).

## 3. Memory budgets per process

Proposed budgets [estimate] for the mid-range class; low-RAM values in §7.

| Process | Budget | Main consumers | Controls |
|---|---|---|---|
| Main | PB4 for the engine part; UI on top | Segment buffers, OkHttp connection pools (one per segment for HTTP/2-only origins, ADR-003), block checksums in progress, libtorrent session cache, Room | Fixed read buffer per connection (initial 64 KiB [estimate]); bounded write queue per task; libtorrent cache size setting; no per-byte buffering growth |
| `:browser` | Not budgeted yet | WebView renderer, ad-block lists (ADR-018) | One tab rendered at a time on low-RAM; killable without affecting downloads |
| `:media` | Not budgeted yet | FFmpeg, archive extraction | One job at a time; streaming I/O |
| `:sandbox` | Small, hard cap per plug-in call | QuickJS-NG heap | Per-call memory and time limit, for stability (ADR-012; the security broker was removed in correction round 1 (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a plug-in security broker)) |
| Extractor Pack | Recorded in S4 | Python + yt-dlp + JS runtime | Unbind after idle (API §3.1) |

## 4. Measurement plan

### 4.1 Environments

| Environment | Purpose | Status |
|---|---|---|
| JVM workspace rig (fault-injecting HTTP/1.1 server, HTTP/2 server, SOCKS5 server, verifier) | Logic correctness, relative costs, regression | Exists as throwaway spike code (`SPIKES/_rig/`), never product code (D-076 (c)) |
| CI JVM suite (product) | Property-based kill/resume, range maths, limiter accuracy | To be built in Phase 11+ |
| Device lab (BP §7.2 matrix) | Timing, energy, storage, OEM behaviour | Requires sponsor devices (DEVICE_SPIKE_REQUESTS.md) |
| Network shaping | Latency, loss, reorder, bandwidth steps: `tc netem` or Toxiproxy (BP §7.1) | Planned |

### 4.2 Method for throughput claims (PB1, PB2)

1. Same device, same network, same server, same file, same storage back-end; record Android version, device model, free storage, battery level and thermal state.
2. Baseline: curl (or `iperf` for line capacity) on the same path (T7 §8.2).
3. Competitors: ADM, 1DM (genuine build; the repackaged copy is not a benchmark subject, D-079), FDM, Turbo DM (AND-005, the only Android app read with Wi-Fi + cellular for one file) and Chrome run on the same setup (S18), each at its default and at matched connection counts. All processes of each app are measured (1DM+ and FDM run their engines in separate processes). For closed apps the end point is "server last byte sent" and "app shows complete"; fsync of the last byte is measured for our app only (Benchmark_Method B-P3, B-P4, B-P5).
4. Server conditions recorded: HTTP version, connection limit per IP, TLS, CDN or origin.
5. Five runs minimum per cell; report median and spread; publish the method with any figure.
6. Connection-count sweeps (1, 2, 4, 8, 16, **32**) are run per server type — 32 matches PS-01 and the 32-part ceiling of IDM and 1DM+ and our expert setting (ADR-003 item 4); the default, and whether it differs per network profile (mobile vs Wi-Fi, as ADM does), is chosen from data, not assumed (review C-15; Download_Engine_Specification P-2, P-6; Benchmark_Method B-P2).

### 4.3 Correctness measurement (PB6–PB9)

| Test | Where | Pass |
|---|---|---|
| Randomised kill/resume, mixed sizes (1 MiB to 2 GiB), single/fixed/dynamic segmentation, with fault injection (drops, stalls, 416, 429, 503, wrong length, bad Content-Range, ignored range, resource change) | JVM rig, then device (`am kill`, `kill -9`) | Zero byte differences |
| Negative controls: journal written ahead of data; resume without `If-Range` | JVM rig | Must produce detectable corruption, proving the test can fail (VM: 6 of 7 and 1 of 2) |
| Crash-model check on every journal write, including the first at task start (S2 defect 6, SR-12) | JVM rig | 0 violations; the check flags an injected journal-ahead defect |
| Real power cuts | Device with removable battery or dev board; cheap device | 50 cuts per S2 run, 200 before each major release; zero differences |
| Checkpoint interval sweep (0, 100 ms, 500 ms, 2 s) with `synchronous=FULL` and the block and byte ledgers in the tick | JVM, then device flash | PB8 met at the chosen interval |

### 4.4 Platform-behaviour measurement (performance-relevant)

Execution-host matrix with adb switches listed in T7 §8.1 [V]: shortened FGS timeout, `cmd jobscheduler`, standby buckets, forced Doze, process kill, reboot, Task Manager stop; memory limiter with `am memory-limiter`; 16 KB page devices. Outputs: time lost per hand-off, bytes re-downloaded per hand-off.

## 5. Profiling plan

| Question | Tooling (proposed) | Device class | Output |
|---|---|---|---|
| CPU per MB transferred, by stage (TLS, read loop, write, checkpoint) | Method tracing / system trace on device | Mid-range, low-end | Flame chart; CPU % at 10, 50, 100 MB/s |
| Allocation churn in the read loop | Allocation tracking | Low-end | Zero allocations per buffer in steady state (goal) |
| I/O pattern and sync latency | System trace with block I/O; per-tick timing in debug `journal_tick` | Cheap eMMC device | p50/p95 tick time |
| Wake locks, alarms, jobs | Platform dumps of jobs, alarms, wake locks | All | PB12 |
| Start-up | Macrobenchmark + baseline profiles (BP §7.1 release gate) | All | PB5 |
| Memory over 72 h soak | Heap dumps at intervals; leak detection | Low-end | No growth |
| Energy | Device energy counters; same-file comparison with Chrome | Mid-range | PB11 |

## 6. Required tests added by this phase

| ID | Test | Reason |
|---|---|---|
| RT-1 | **Proxy conformance (release gate, ADR-019):** for every transport (OkHttp HTTP/1.1 and pool-per-segment, OkHttp with our SOCKS5 socket factory, FTP/SFTP/SMB, libtorrent, WebView, Cronet if added, updater and filter-list downloads, Extractor Pack requests), count connections, bytes and DNS queries at the proxy and fail if any byte or query goes direct; include SOCKS5 user/password and wrong-password cases; a transport that cannot honour the proxy must refuse | S16 RESULT (VM): the JDK `HttpClient` returned 206 while the SOCKS server saw 0 connections, a silent bypass; SUMMARY defect 7 |
| RT-2 | N real TCP connections for N segments against an HTTP/2-capable server and an HTTP/2-only server (pool per segment), verified by connection count at the server and packet capture on a device | ADR-003 depends on it; S16 showed the mechanism with JDK clients only |
| RT-3 | Resume after `onTimeout` hand-off: bytes re-downloaded and seconds lost | ADR-005 |
| RT-4 | MediaStore / SAF / direct write throughput with 1, 8, 32 writers on internal, SD (FAT32, exFAT), OTG | ADR-006 (S1) |
| RT-5 | Rate-limiter accuracy at 50 KB/s, 1 MB/s, 10 MB/s with HTTP + torrent sharing one budget, burst 0.1 s per node, including a download stopping mid-run | ADR-017; X4 FAIL at 1 s burst (9.4 % over cap) |
| RT-6 | Torrent with 100,000 files: add time, list scroll, DB update cost | Database_Design §4.7 |
| RT-7 | OkHttp test set OT-1 to OT-6 (connections per segment, SOCKS5 auth, proxy bypass, read timeout and slow-loris, streaming probe, cancellation without closing files) | ADR-002: no OkHttp code ran in any spike (Maven Central refused) |
| RT-8 | Minimum-speed watchdog: slow-loris (1 byte per 2 s), silent server, and shaped slow links (1 Mbit/s, 256 kbit/s) where legitimate slow transfers must not be aborted | S2 defect 3; API §2.1b; OD-5 |
| RT-9 | Captive portal: HTML-200 portal (X5 method), 302 portal, portal that labels HTML as binary, and Android's captive-portal signal on a device | X5 tested only the HTML-200 style |
| RT-10 | Length change with `If-Range` ignored by the server: no livelock; outcome within the retry budget | S2 defect 2 |
| RT-13 | Retry persistence: an intermittent link (up 20 s / down 5 min [estimate]) for 40 min; the task must still be resumable after ADM's ≈ 34 min, then complete with SHA-256 match (API §2.1c) | Review C-10 |
| RT-14 | Retry timer in a cached process never starts a transfer outside a host lease (device) | Reliability R-P5; BC M3 |
| RT-11 | Block ledger: after a power cut only the tail is re-checked; blocks corrupted on disk are detected and only they are re-fetched | FR-318 (N-004); System_Architecture §13.2 |
| RT-12 | Byte accounting: app ledger vs device traffic counter per network after normal runs and after hard kills | PS-15 (a); System_Architecture §13.3; OD-1 |

## 7. Low-RAM devices

Device classes from BP §7.2: a 2 GB RAM device on Android 8–10 and an Android Go device on Android 12–13. Popular models in Yemen are UNKNOWN (BP §7.2; BC M20); the sponsor is asked for data.

Low-memory mode, entered automatically when the platform reports a low-RAM device or total RAM ≤ 3 GB [estimate], and available as a setting:

| Area | Normal default | Low-memory default [estimate] |
|---|---|---|
| Parallel downloads | 3 | 2 |
| Connections per download | 4 | 2 |
| Read buffer per connection | 64 KiB | 32 KiB |
| Torrent session cache | Library default | Reduced; one active torrent download at a time |
| Browser | Multiple live tabs | One live tab; others snapshotted |
| Media processing | One job | One job, only while charging or screen on (user can override) |
| Extractor Pack | Bound on demand | Bound on demand; unbind immediately after result |
| Thumbnails in lists | On | Off |
| History list | Paged | Paged, smaller pages |

Low-RAM acceptance (required tests): PB4, PB5 (low-end value), PB6 and PB20 measured on the 2 GB and Go devices; 72-hour soak with random kills per OEM (BP §7.1).

## 8. Workspace measurements (filed RESULT.md files)

All filed between 10:28 and 10:40 on 2026-11-18. Linux VM, OpenJDK 21, local fault-injecting servers, throwaway code, JDK HTTP clients (no OkHttp). They are not Android results. Interim figures used in the first draft (47 jobs, 0.78 s) are replaced.

| Spike (verdict) | Observation | How this plan uses it |
|---|---|---|
| S2 (INCONCLUSIVE, partial PASS) | 1,306 `kill -9` across 55 downloads, 55/55 SHA-256; negative controls caught (6 of 7; 1 of 2); re-download per kill median 0.80 s, p90 1.80 s; 2 s checkpoint: no measurable cost (311.7 vs 277.6 MB/s median, ±15 % noise); 50 power cuts not run | PB6 logic supported on a JVM; PB7 consistent on the VM; PB8 not decided (device flash); RT-8, RT-10, RT-11 added from its defects |
| S16 (INCONCLUSIVE) | Dynamic 8: 7.15 s vs fixed 8: 26.44 s on very mixed links; +1.2 % / +6.5 % on uniform links; HTTP/2 shared client 1 connection 3.85 MB/s vs client per segment 5 connections 13.08 MB/s; JDK HttpClient silent SOCKS bypass | Default connection policy (ADR-003); RT-1, RT-2, RT-7 |
| X2 (PASS, VM) | WAL FULL 8 × 32: p95 0.532 ms, 12.3 KB per checkpoint | PB9 has wide margin on the VM; `synchronous=FULL` chosen (Database_Design §7.1) |
| X3 (INCONCLUSIVE for phones) | 4 GiB sparse 0.001 s, fallocate 0.009 s, zero-fill 6.195 s; 32 writers up to 65 extents sparse vs 18 | Never zero-fill; pre-allocate where possible (ADR-006); RT-4 on devices |
| X4 (PASS 0.1 s / FAIL 1 s burst) | Global 40.00 ± 0.02 MB/s; 1 s burst: D1 9.4 % over its cap | Burst rule in ADR-017; RT-5 |
| X5 (PASS, simulated) | 22 HTML portal pages, 10/10 files intact | RT-9 |
| X6 (PASS, own criterion) | Adaptive mirrors 6.29 s vs round-robin 6.89 s vs first-only 12.82 s | FR-015 (R2) scheduler; per-mirror validators before mixing |

## 9. Release gates (performance part)

From BP §7.1: macrobenchmark and baseline profiles; leak detection; StrictMode clean; 16 KB alignment check. Added by this plan: PB6 kill/resume suite green on JVM and on at least one device; RT-1 proxy conformance green; RT-7 OkHttp set green before the transport is frozen; no regression > 5% [estimate] on PB1, PB3, PB5 against the previous release on the reference device.

## 10. Open items

| Item | Needs |
|---|---|
| Final values for PB1, PB2, PB3, PB5, PB11 | S18 competitor measurements on sponsor devices |
| Checkpoint interval; confirm `synchronous=FULL` on device flash | S2 device part (X2 filed) |
| Default connection count; split-cost rule | S16 device part (OkHttp); S18 |
| Speed floor and watchdog window | RT-8 (OD-5) |
| OkHttp behaviour | RT-7 (ADR-002 OT-1 to OT-6) |
| Pack size and extraction latency (EJS retired 2026-11-18) | S4 |
| Memory-limiter behaviour | S17 |
| Device models common among target users | Sponsor data (BC M20) |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- PB18 and the open-measurement row no longer measure JavaScript challenge solving (B-0278 EXCLUDED). Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-15 | §4.2 item 6: sweep 1, 2, 4, 8, 16 and 32; default per network profile decided from data | Phases_1_7 review C-15; Download_Engine_Specification P-2, P-6; Benchmark_Method B-P2 |
| Benchmark method | §4.2 item 3: Turbo DM added; all processes measured; competitor end point defined; genuine 1DM only (D-079) | Benchmark_Method B-P3…B-P5; D-079 |
| C-10 | RT-13 retry-persistence test | API §2.1c |
| R-P5 | RT-14 no transfer outside a lease | Reliability_Recovery_Specification R-P5 |
| D-078 | OD-2 marker replaced; OD-5 (speed floor) still open | D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
