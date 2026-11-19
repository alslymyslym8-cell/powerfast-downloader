# Benchmark Method — fair comparison of download managers on one device and one network

| Field | Value |
|---|---|
| Phase | 2 Technical Research (Wave 1, download module); method for spike S18 and device test DT-004; feeds `08_PRODUCT_REQUIREMENTS/Performance_Standards.md` (PS-01…PS-24) and `09_SYSTEM_ARCHITECTURE/Performance_Engineering_Plan.md` (PEP) §4 |
| Owner role | Team K (Deliverables_Map "Benchmark method") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Entry condition | Phase 2 needs an approved Tier 1 list; not met (fast track D-075, sponsor review pending) |
| Inputs used | `PROJECT_CONTROL/DEVICE_TESTS/DT-004.md`; `SPIKES/DEVICE_SPIKE_REQUESTS.md` (S2 device part, S16 device part, S18); `SPIKES/S16/RESULT.md` (connection counting method), `S2/RESULT.md` (kill harness, SHA-256 verification); Performance_Standards §2 reference conditions and §3 PS rows; PEP §4.1–4.4, §5, RT-1…RT-12; `team7_platform_tech.md` (T7) §8.1–8.3; Research_Standards §9c, §14; `Test_Case_Inventory_staging.csv` (TC-00578…TC-00601 measurement procedures) |
| Limits | **Methods only. No benchmark was run and no result is reported here.** Tool names are proposals; where a tool's behaviour is from general knowledge it is marked [K]. Competitor apps are closed, so some internal measures (their fsync time, their journal) are not observable and are replaced by external measures |

## ملخص عربي

هذه طريقة قياس عادلة لمقارنة مديري التنزيل (ADM و 1DM و FDM و Turbo وتطبيقنا لاحقاً) على الهاتف نفسه والشبكة نفسها والملفات نفسها. نحدد: الأجهزة وتحضيرها، وخادماً نتحكم فيه يسجل كل اتصال وكل نطاق بايت، وتشكيل الشبكة لمحاكاة شبكات ضعيفة مثل 1.3 ميغابت في الثانية مع فقد للحزم، وملفات اختبار ببصمات معروفة، والمقاييس (الزمن، السرعة مقارنة بـ curl، عدد الاتصالات الحقيقي، المعالج، الذاكرة، الطاقة، الحرارة، البدء البارد)، واختبارات القتل وإغلاق التطبيق وقطع الكهرباء والشاشة المطفأة وتبديل الشبكة، وقواعد الإنصاف (ترتيب عشوائي، تبريد الجهاز، خمس تكرارات على الأقل، الوسيط و p95). اختبار DT-004 الذي طلبناه منك هو تجربة أولية سريعة بتكرار واحد، تعطينا صورة أولى لكنها لا تكفي لتثبيت عتبات الأداء؛ العتبات تأتي من S18 بهذه الطريقة الكاملة. لم يُشغَّل أي قياس بعد.

## 1. Principles

1. **One variable at a time.** Same device, network, server, file, storage back-end and time window for every app in a comparison cell (PEP §4.2 item 1).
2. **No assumption that more connections are faster** (Research_Standards §9c). Connection count is a measured factor, swept explicitly.
3. **Measure from outside wherever the apps are closed.** Bytes, ranges and connections are counted at our server; energy and CPU at the device; correctness by SHA-256 of the output file.
4. **Two settings regimes per app:** "as shipped" (defaults: what users get) and "matched" (same connection count and limits where the app allows it). Both are reported; neither alone decides a PS threshold.
5. **Everything reproducible:** versions, settings screenshots, device state and raw data are archived with each result; the method is published with any figure (PEP §4.2 item 5; PS §5).
6. **Legal content only**: our own generated files or openly licensed files (DT-004 note).

## 2. Two tiers

| Tier | What | Who | Runs | Use of results |
|---|---|---|---|---|
| T0 pilot | DT-004: ADM, 1DM, FDM from Google Play, one ~500 MB legal file, default settings, Wi-Fi; swipe-away at half-way; 10 min screen off | Sponsor, own phone and Wi-Fi | One per app | First look at speed order and background survival on a real user setup. **Not used to set PS thresholds** (one run, public server, no server logs, no shaping) |
| T1 full | S18 with this method; adds Turbo DM (AND-005) and, from R1, our app | Team with sponsor devices | ≥ 5 per cell (PS §2) | Sets the "best competitor" values in PS-01…PS-05, PS-09, PS-10, PS-13, PS-16, PS-17 |

## 3. Devices and preparation

| Item | Rule | Source |
|---|---|---|
| Device classes | D1 low-end (≈ 2 GB RAM, Android Go class or Tecno/Infinix), D2 mid-range Samsung or Xiaomi, D3 Pixel on current Android; one 16 KB-page device for native-library checks | PS §2 |
| Software state | Record model, Android version, security patch, build number, WebView version, free storage, battery health if shown. Disable auto-updates of apps and system during a campaign | PEP §4.2 item 1 |
| Clean state per app | Install from the official source; clear app data before the first run of a campaign; grant the same permission set the app requests on first launch (notifications, battery exemption only if the app asks — record which) | DT-004 row 1 |
| Settings inventory | Screenshot every engine setting screen of each app before the campaign (ADM inventory is DT-001 / S18) | S18 |
| Battery and charging | Battery 60–90 % at each run start; charger disconnected for energy and screen-off runs; battery saver off unless the cell tests it | DT-004 step 5 |
| Thermal | Start each run only when the battery temperature is within 2 °C of the campaign's starting value (cool-down between runs); log thermal status | PS-22 |
| Background noise | Airplane mode with Wi-Fi on (no cellular) except in cellular cells; no other apps running; same screen brightness and timeout | — |
| Storage target | Same target per cell: internal shared `Download/` by default; SD/OTG cells separately (PS-19) | ADR-006 |

## 4. Network and servers

### 4.1 Topology

Phone ↔ dedicated Wi-Fi access point (fixed channel, no other clients) ↔ Linux shaping host ↔ test servers. The phone is not rooted; shaping happens on the Linux host with `tc netem` or Toxiproxy (PS §2; T7 §8.3 item 2). For the real-CDN cell the shaping host forwards to the internet unshaped. Record RSSI and link rate at each run start.

### 4.2 Network profiles (PS §2)

| Profile | Definition | Purpose |
|---|---|---|
| N1 | Unshaped LAN | Ceiling; CPU and storage limits show |
| N2 | 8.5 Mbps | Typical mobile average (Team 8 figure used as a profile, not a claim) |
| N3 | 1.3 Mbps | Weak link (Team 8 press figure) |
| N4 | 1 Mbps, 5 % loss | Loss handling; PS-02 |
| N5 | Intermittent: drops of 10–120 s at random | Retry and resume; PS-02, PS-13 |
| Latency add-on | +50 ms and +250 ms RTT variants of N2 | Split cost (S16 point 3) |

### 4.3 Servers

| Server | Behaviour | Logged per request |
|---|---|---|
| S-rig | Own HTTP/1.1 server with Range, strong ETag, `If-Range`; faults on demand (S2 fault mix) — rebuilt for the product, spike code is throwaway (D-076 (c)) | Client port, start/end time, Range header, `If-Range`, status, bytes sent |
| S-cap | Same, limiting connections per client IP (e.g. 2 and 4) and per-connection rate | Refused connections |
| S-h2 | HTTP/2-only (ALPN h2) with a per-TCP-connection rate cap (S16 method) | Streams per connection |
| S-cdn | Real CDN-hosted copy of the same files | Not logged (external) |
| Reference | curl (and `iperf3` for line capacity) from the same phone over the same path; if curl cannot run on the device, record "curl baseline UNAVAILABLE" and use iperf3 only | PS-01; PEP §4.2 item 2 |

**Connection counting:** sample ESTABLISHED sockets to the server port every 50 ms on the server (S16 method); a device packet capture (PCAPdroid, non-root) is optional confirmation (DEVICE_SPIKE_REQUESTS S16).

## 5. Test files

| File | Size | Property | Purpose |
|---|---|---|---|
| F10 | 10 MB | Random (incompressible), published SHA-256 | Start-up and probe cost dominate |
| F100 | 100 MB | Random | Main speed and weak-link cell |
| F1G | 1 GB | Random | Sustained rate, CPU, energy |
| F4G5 | 4.5 GB | Random | Beyond FAT32 limit; offsets > 2³² |
| FT | Torrent with many small files | Local tracker or seeded by the team | Torrent cells (Wave 1 torrent apps only) |
| Variants | F100 served without Range; without Content-Length; HTTP/2-only; with content change mid-transfer (S-rig) | Classification and honesty of the UI |

Every file is generated from a seed so the server needs no disk copy (S2 rig design) and every output is verified by SHA-256.

## 6. Metrics

| Metric | Definition (competitor apps) | Definition (our app, extra) | PS / TC |
|---|---|---|---|
| Completion time | Server first byte sent → app shows "complete" (screen recording timestamp) and server last byte sent; report both | Plus fsync of last byte from the engine log | PS-01; TC-00578 |
| Throughput ratio | File size ÷ completion time, divided by the curl baseline on the same cell | Same | PS-01; TC-00512 |
| Real connections | Max and median concurrent TCP connections at the server | Same, plus engine log | PS-01 (S16 method) |
| Bytes re-downloaded | Bytes sent by the server minus file size | Same | PS-02, PS-07 |
| Weak-link completion | Completion time and bytes re-downloaded on N4, N5 | Same | PS-02; TC-00513, TC-00579 |
| CPU time per GB | Process CPU time (from `/proc/<pid>/stat` via `adb shell` or `dumpsys cpuinfo`) [K] for all processes of the app, ÷ GB | Per stage profiling (PEP §5) | PS-03; TC-00580 |
| Memory | PSS of every app process every 10 s (`dumpsys meminfo`) [K]; slope over 1 h | Same | PS-04; TC-00581 |
| Energy per GB | Preferred: external power monitor on a battery-bypass rig; else on-device power rail counters; else Battery Historian estimate. Chrome as the reference app | Same | PS-10; TC-00518, TC-00587 |
| Thermal | Time to first thermal-status rise; throughput lost under sustained load at 30 °C ambient | Same | PS-22; TC-00599 |
| Cold start | `am start -W` total time [K] for competitors (20 runs, after force stop) | Macrobenchmark StartupTimingMetric | PS-05; TC-00582 |
| UI responsiveness | Tap → visible feedback from a 120 fps screen recording, 10 most used actions | Same | PS-16, PS-17 |
| Correctness | SHA-256 of the output vs the generator hash | Same | PS-06 |
| Background survival | Did the download continue (screen off, swipe-away), and did it resume without user action | Same, plus `ApplicationExitInfo` reason | DT-004 steps 3–4; PS-18 |
| Ad traffic | Bytes to hosts other than the test server during the run (Wi-Fi AP counters) | — | Context for energy and CPU |

## 7. Procedures

### 7.1 Throughput sweep (PS-01)

For each app × file (F100, F1G) × network (N1, N2, N3) × server (S-rig, S-cap, S-h2, S-cdn): run once "as shipped", then "matched" at connection counts 1, 2, 4, 8, 16, 32 where the app allows them (Turbo max 9 → run 8; ADM max 16 inferred; 1DM free 16 / Plus 32). Record the real connection count; a cell whose real count differs from the setting is reported as such, not as the setting.

### 7.2 Kill and close tests (PS-06, PS-07, DT-004 step 3)

| Test | How (competitor apps, non-root) | How (our app, debuggable test build) | Record |
|---|---|---|---|
| Swipe from Recents | At a random point between 10 % and 90 %, swipe the app away; wait 60 s; reopen | Same | Continued? resumed or restarted? bytes re-downloaded; SHA-256 |
| Settings → Force stop | Same timing; reopen after 60 s | Same | Same; also whether the app resumes without user action |
| Process kill | `adb shell am kill` only affects background processes [K]; record whether it applied | `kill -9` via `run-as` at random byte offsets, 1,000 cycles (S2 device part) | Same; time to resume |
| Memory pressure | Open the same set of heavy apps in a fixed order | Same; plus `am memory-limiter` on Android 17 (T7 §8.1 [V]) | Kill observed? resumed? |
| Reboot | Clean reboot mid-download | Same | Resumed without opening the app? (BC V4: `dataSync` cannot start from boot at target 35+) |

Random points are drawn in advance from a seeded list and used for every app in the same order.

### 7.3 Power-cut test (S2 device part)

Only on a device with a removable battery or a development board powered without a battery; sealed phones cannot be power-cut, and a long-press forced reboot is **not** a power cut (it is reported as the "Reboot" row). Cut power at a random point, boot, open the app, let it finish, verify SHA-256. 50 cuts per run, 200 before each major release (PEP §4.3). For competitor apps, report "file corrupted / restarted / resumed" counts; for our app also the block-ledger roll-back size (RT-11).

### 7.4 Screen-off and Doze (DT-004 step 4, PS-18)

Start a F1G download, turn the screen off for 10 minutes (DT-004), then repeat with forced deep Doze (`dumpsys deviceidle force-idle`, T7 §8.1 [V]) and without battery exemption. Record bytes received per minute from the server log: a flat line shows when the app stopped.

### 7.5 Network switch (PS-13)

During F1G on Wi-Fi: Wi-Fi off (cellular cell), Wi-Fi on, airplane on/off. Time from the new network becoming validated to the first new byte at the server, and to all eligible connections active again.

### 7.6 Energy (PS-10)

F1G on N1, screen off, D2 and D3, each app and Chrome; three cool-down-separated runs per app minimum within the five-run cell. Energy per GB; ad traffic reported beside it.

### 7.7 Long run (PS-04, PS-21)

8 downloads × 8 connections (or each app's maximum below that) for 1 hour on D1 and D2; PSS every 10 s; kills counted.

## 8. Fairness controls

| Risk | Control |
|---|---|
| Order effects (thermal, server cache, time of day) | Latin-square order of apps across repetitions; cool-down rule (§3); server page cache warmed equally before each run |
| Different free/paid limits | Record the tier used; test the free tier "as shipped" and the paid tier only if the sponsor has it, labelled |
| Ads consuming bandwidth and energy | Measure as shipped; report ad traffic separately; never block ads only for some apps |
| App-specific defaults (e.g. Wi-Fi-only, speed caps) | Matched regime sets them equal; differences listed per app |
| Server favouring one client (User-Agent rules) | Server applies no per-client rules; log User-Agent for audit |
| Repackaged or modified builds | Official sources only (DT-004); the repackaged 1DM+ read for the APK study is never benchmarked |
| Observer effect of sampling | Same sampling tools and rates for every app; overhead measured once with no app running |

## 9. Statistics and reporting

- ≥ 5 runs per cell; report median, p95 and min–max; with five runs p95 equals the maximum, so say so.
- Discard nothing without a written reason (PS §2).
- An app is reported as faster than another in a cell only if its median is lower and it is faster in at least 4 of 5 order-paired runs; otherwise the cell reads "no difference shown".
- Results go into one CSV per campaign with one row per run: campaign, cell ID, app, version, regime, device, Android version, network profile, server, file, connection setting, real connections (max, median), completion times (server, UI), bytes sent, SHA-256 match, CPU s, PSS max and slope, energy, thermal start/end, kill test type, outcome, notes. Settings screenshots and screen recordings are stored beside it.
- Every published figure carries the cell definition (PS §5 publication rule).

## 10. Alignment

| Item | How this method serves it |
|---|---|
| DT-004 | Tier T0 pilot (§2); its steps 2–4 are §7.1 "as shipped", §7.2 swipe, §7.4 screen-off |
| S18 | Tier T1 (§2–§9); adds the ADM settings inventory (§3) |
| PEP §4.2 | Same device/network/server/file rules; sweep extended to 32 (see §11) |
| PEP §4.3 | §7.2–7.3 kill and power-cut procedures |
| PS-01…PS-24 | §6 metric table names the PS each metric serves |
| Test cases | TC-00578 (PS-01) … TC-00601 (PS-24) are the procedure cases; TC-00512–TC-00518 the NFR cases; this method does not add cases |

## 11. Proposed changes to Phases 8–10 (not applied)

| ID | Target | Change | Reason |
|---|---|---|---|
| B-P1 | `DT-004.md` row 6 and Performance_Standards §3 "Measured from" | State that DT-004 is a single-run pilot and that PS thresholds are set from S18 under this method | One run per app, public server and no shaping cannot meet the PS §2 rule of ≥ 5 runs per cell |
| B-P2 | PEP §4.2 item 6 | Sweep 1, 2, 4, 8, 16, 32 (PS-01 already lists 32) | IDM and 1DM+ allow 32 (T2 I-005; ODM-1353) |
| B-P3 | PS-01 definition | "first byte to fsync of last byte" cannot be observed for closed competitor apps; define the competitor end point as "server last byte sent" and "app shows complete", and keep fsync for our app only | §6 |
| B-P4 | DEVICE_SPIKE_REQUESTS S18 | Add Turbo DM (AND-005) to the competitor set and the curl/iperf3 reference | Turbo is the only Android app with Wi-Fi + cellular for one file (BC V65); PS-01 needs a curl ratio |
| B-P5 | PS-03 / PS-04 | Measure all processes of each app (1DM+ and FDM run their engines in separate processes) | ODM-1334; FDM-0282 |

## 12. Not investigated

- Whether curl can be run on the reference devices without root (Termux availability on each device).
- Which reference devices expose on-device power rail counters.
- Cost and availability of an external power monitor and a battery-bypass rig for the sponsor's devices.
