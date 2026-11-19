# Performance Standards — Download Module (fast track)

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (fast track D-075, download module only) |
| Owner role | Team K with the CQO (Deliverables_Map.md, "Performance Standards (Part 3 §15)") |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-091 (2026-11-18): count block added; no PS changed. Earlier: correction round 3 (PR, 2026-11-18): OD markers final per D-078; R1 split into R1a/R1b; D-077 effect on the beta population; review C-15 checked (see the correction log at the end). Earlier: aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: §4 cites SPIKES/SUMMARY.md; PS-15 per OD-1). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) carried the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced (marker resolved in correction round 3: the sponsor approved OD-1…OD-4 and OD-6…OD-8 in D-078; OD-5 stays open); requirement substance unchanged. |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, pending sponsor review) |
| Inputs used | `/home/claude/out/build_plan.md` §3.6, §3.9, §6 (spikes), §7.1–§7.3; Research_Standards §9c, §18; `team8_user_needs.md` §2.1; `SPIKES/DEVICE_SPIKE_REQUESTS.md`; `Non_Functional_Requirements.md` (this phase); `SPIKES/SUMMARY.md` and the RESULT.md and CSV files of S2, S16, X2, X3, X4, X5, X6; `09_SYSTEM_ARCHITECTURE/Performance_Engineering_Plan.md` §2 (PB budgets, for the crosswalk in §6); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` |
| Workspace measurements | Cited in §4 from `/home/claude/project/SPIKES/SUMMARY.md` and the spike RESULT.md files filed 10:28–10:40 (review finding F-4; the old statement that no spike result exists is withdrawn). Spikes not listed in SUMMARY.md (S1, S3–S15, S17–S20) have no workspace result and stay device-test requests. They are measurements on a Linux VM (2 vCPU, ext4, OpenJDK 21, localhost), not on Android, and do not fix any device threshold |
| Limits | No benchmark of Android download managers exists in our research; IDM's "up to 5×" is marketing without a published method (build plan §7.3). Therefore every threshold below is set **after** measuring ADM and 1DM (and FDM, Chrome where named) on the same device, network and files (spike S18). Numbers shown as "build-plan proposal" come from Team 7 via build plan §7.3; they are proposals, not facts, and are not targets until S18 confirms or replaces them |


> **Current counts — Board ruling D-091 (2026-11-18); master SHA-256 and test counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04)** (Python, from `Feature_Prioritization.csv`, `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv`; master 2,845 rows, SHA-256 `ba17d035…1a6889cb` after the IR7-01 rebuild; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271): 2,690 prioritised of 2,970 CSV rows — P0 438, P1 1,447, P2 610, P3 98, P4 97; 665 held pending DT-002 (D-079); 18 not scheduled until legal review; R1a 343, R1b 100, R2 669 (R2a 439, R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; 383 active FRs (FR-001…FR-387); 1,151 test cases (798 active, 49 held, 304 retired; D-093). Figures elsewhere in this file that differ are history (the round or ruling named beside them).

## ملخص عربي

هذه معايير الأداء: لكل مقياس تعريف، وطريقة قياس قابلة للتكرار، ومن نقارن به، وكيف يُثبَّت الرقم المستهدف. لا نخترع أرقاماً: لا يوجد قياس منشور موثوق لمديري التنزيل على Android، لذلك نقيس ADM و 1DM على الجهاز والشبكة والملفات نفسها أولاً (Spike S18)، ثم نثبّت الهدف بحيث لا نكون أسوأ من أفضل منافس. استثناءان مطلقان لا يحتاجان قياساً: صحة الاستئناف 100%، وصفر بايت على شبكة ممنوعة. الأرقام المقترحة في خطة البناء مذكورة كاقتراحات فقط.

## 1. Rules

1. **Method first.** Each standard states what is measured, on which device class, network profile, server and file set, with which tool, how many runs, and which statistic (median, p95).
2. **Same conditions for comparators.** ADM 14.0.x, 1DM / 1DM+, FDM (and Chrome for battery) are measured on the same device, same network profile, same server and same files, in the same session order randomised across runs.
3. **No connection-count assumption.** More connections are never assumed faster (Research_Standards §9c). Throughput is measured at 1, 4, 8, 16 and 32 connections; CDNs that limit connections per IP are part of the server set.
4. **Server conditions recorded.** Every result names the server: local rig (fault-injection server), a CDN-hosted file, a throttling server (per-connection cap), an HTTP/2 server. Results on one server class are not generalised.
5. **Thresholds fixed in R0.** S18 produces the comparator table; Team K and the CQO then write the threshold into this document (version-controlled), with the rule "not worse than the best competitor measured", unless the standard says otherwise.
6. **Absolute targets** (no measurement needed): correctness (PS-06) and network-rule leakage (PS-15 leakage part). These are 100% / 0 and are not negotiable (build plan §7.3).

## 2. Reference conditions

| Item | Definition | Source |
|---|---|---|
| Device classes | D1 low-end (≈ 2 GB RAM, Android Go class or Tecno/Infinix), D2 mid-range Samsung or Xiaomi, D3 Pixel on current Android; one device with 16 KB pages | build plan §7.2; Team 8 need 11; SPIKES/DEVICE_SPIKE_REQUESTS.md (S2, S3) |
| Network profiles | N1 fast Wi-Fi (unshaped LAN); N2 shaped 8.5 Mbps; N3 shaped 1.3 Mbps; N4 1 Mbps with 5% loss; N5 intermittent (drop for 10–120 s at random); shaping by `tc netem` or Toxiproxy | build plan §7.1, §7.3; Team 8 §2.1 (1.3 Mbps press figure, ~8.5 Mbps Pulse mobile average) — the speeds are used as test profiles, not as claims about every user |
| Servers | S-rig fault-injection server (range support, faults on demand); S-cdn real CDN file; S-cap server limiting connections per IP; S-h2 HTTP/2 server | build plan §7.1; SPIKES/_rig |
| File set | 10 MB, 100 MB, 1 GB, 4.5 GB (beyond FAT32 limit), many-small-files torrent | build plan §7.1 |
| Runs | ≥ 5 runs per cell; report median and p95; discard nothing without a written reason | Team K rule (this document) |

## 3. Standards

| ID | Metric | Definition and method | Comparators | Threshold rule | Build-plan proposal (not a target yet) | Gating spike |
|---|---|---|---|---|---|---|
| PS-01 | Throughput ratio | Bytes/s over the transfer (first byte to fsync of last byte) divided by curl on the same server and network; devices D1–D3; networks N1–N3; servers S-rig, S-cdn, S-cap, S-h2; connections 1/4/8/16/32; the real TCP connection count is recorded per run (spike S16 method) | curl; ADM; 1DM; FDM | ≥ best competitor measured, per cell; ratio to curl reported | ≥ 95% of curl up to 1 Gbit/s | S16, S18 |
| PS-02 | Weak-link completion | Time to complete 100 MB on N4 (1 Mbps, 5% loss) and on N5 (intermittent); also bytes re-downloaded | ADM; 1DM | Not worse than the better of ADM and 1DM; re-downloaded bytes reported | None given | S18 |
| PS-03 | Engine CPU | CPU time per GB at the device's maximum sustainable rate on D2; and at 100 MB/s where reachable | ADM; 1DM | Not worse than the best competitor per GB | < 15% of one big core at 100 MB/s | S18 |
| PS-04 | Engine memory | PSS of the engine process with 8 downloads × 8 segments, sampled every 10 s over 1 h; growth slope | ADM; 1DM | Not worse than the best competitor; slope ≈ 0 (no growth beyond run-to-run noise) | < 64 MB without growth (on a 2 GB device) | S17, S18 |
| PS-05 | Cold start | Process start to first interactive frame (macrobenchmark StartupTimingMetric), D1 and D3, 20 runs | ADM | Not worse than ADM on the same device | < 600 ms median; < 1.2 s on weak devices | S18 |
| PS-06 | Resume correctness | Random kill -9 at random byte offsets, then resume; SHA-256 vs source; rig with faults | — | **100% match in 10,000 cycles** (absolute) | Same | S2 (server part run as a spike; device part requested) |
| PS-07 | Checkpoint loss | Bytes re-fetched per segment after a hard kill, expressed as seconds of transfer at the measured rate | — | Fixed after S2 from the measured checkpoint cost/benefit | ≤ 2 s of data per segment | S2 |
| PS-08 | Checkpoint overhead | Throughput with checkpointing on vs off, same conditions | — | Fixed after S2 on device flash (eMMC/UFS) | ≤ 5% of throughput (S2 pass criterion) | S2, X2 |
| PS-09 | List smoothness | Frame timing while scrolling 10,000 history rows and 500 queued items (macrobenchmark FrameTimingMetric), D1 and D3 | ADM | p95 frame time within the display's frame budget on D3; D1 threshold after measurement; not worse than ADM | 60 fps without jank | S18 |
| PS-10 | Battery | Energy per GB (on-device power rail or Battery Historian estimate) downloading the same file on N1 Wi-Fi, screen off, D2 and D3 | Chrome; ADM | Not worse than Chrome by more than the margin fixed after measurement | Within 10% of Chrome for the same file | S18 |
| PS-11 | Stability | Crash-free sessions and ANR rate from opt-in reports (NFR-PRIV-03), beta population size stated with every figure | — | Set per release gate | R1 beta: ≥ 99.5% crash-free, ANR < 0.2% with ≥ 200 testers; 1.0: ≥ 99.8%, ANR < 0.1% | — |
| PS-12 | APK size | Base APK per ABI without optional engines or the Extractor Pack | ADM APK size (same ABI) for context | Fixed after the first full build in R0 | < 25 MB | S4, S11 (sizes of optional parts) |
| PS-13 | Network-switch recovery | Time from the new network becoming validated to all eligible segments transferring again (Wi-Fi → cellular, cellular → Wi-Fi, airplane on/off) | ADM; 1DM | Not worse than the best competitor | < 3 s | S10, S18 |
| PS-14 | Rate-limit accuracy | Average rate over a sliding window vs configured limit for global, per-queue, per-download and torrent limits; window and tolerance stated; includes the case "a sibling download stops while others are capped" (spike X4 failure mode) | 1DM; FDM (speed modes) | Tolerance fixed after the X4 spike and S18 | None given | X4 |
| PS-15 | Byte accounting and leakage | (a) Bytes counted by the app vs bytes on the interface (device traffic counter) per network; (b) bytes on a forbidden network | — | (a) tolerance fixed after measurement; a hard kill may leave up to one checkpoint interval of transfer uncounted (bounded, crash-consistent accounting, NFR-DATA-03; alignment decision OD-1) (overnight decision OD-1, approved by the sponsor in D-078; it replaced "exact" byte accounting); (b) **0 bytes** (absolute) | None given | S10 |
| PS-16 | UI responsiveness | Tap-to-visible-feedback latency for the 10 most used actions (add, pause, resume, open, share…) | ADM | Not worse than ADM | None given | S18 |
| PS-17 | Capture latency | Share/VIEW intent received → add dialog fully filled (name, size probed) on N2 | ADM; 1DM | Not worse than the best competitor | None given | S18 |
| PS-18 | Scheduler accuracy | Actual start minus scheduled start, with and without exact-alarm grant, in Doze, after reboot and after swipe-away | ADM | Tolerance fixed per host path after S7/S8 (inexact path reported separately) | None given | S7, S8 |
| PS-19 | Storage write cost | Throughput through SAF on SD (FAT32, exFAT) and USB-OTG vs direct path on the same medium, 8/16/32 writers | — | Decides the write strategy (NFR-STO-04) | SAF ≥ 70% of direct path [estimate] (S1 pass criterion) | S1, X3 |
| PS-20 | Pre-allocation | Time and success of space reservation per filesystem; sparse support | — | Behaviour matrix, not a threshold | — | S19, X3 |
| PS-21 | Low-RAM profile | PSS and kill count with browser, torrent and media merge active on D1 for 1 h | 1DM (reported resource-heavy, Team 8 need 11) | 0 MemoryLimiter kills (S17 pass criterion); memory not worse than 1DM | No kill in 1 h on a 4 GB device | S17 |
| PS-22 | Thermal | Time to first thermal-status rise and throughput lost under sustained download on D1/D2 at 30 °C ambient | ADM | Back-off before the system's severe status; reported vs ADM | — | — |
| PS-23 | Extractor time | Time to resolve formats on 10 reference sites on D1 (Extractor Pack) | — | Fixed after S4 | ≤ 10 s on a 2 GB device [estimate] (S4 pass criterion) | S4 |
| PS-24 | Browser capture rate | Share of reference pages where the media manifest is captured; DRM pages detected | — | Fixed after S5 | ≥ 80% of 30 unprotected pages; 100% of 10 DRM pages (S5 pass criterion) | S5 |

## 4. Workspace measurements

Source: `/home/claude/project/SPIKES/SUMMARY.md` and each spike's RESULT.md (numbers re-computed from the CSVs by the independent reviewer, claims 50–56 CONFIRMED). Platform: Linux VM, JVM, localhost. Label: "workspace measurement, VM/JVM, not Android". They inform the method and the lower-level design; device thresholds still need device runs.

| Spike (verdict) | Measurement | Informs | Effect on the standard |
|---|---|---|---|
| S2 (INCONCLUSIVE, partial PASS) | 1,306 kill -9 over 55 downloads (1 MiB–2 GiB): 55/55 SHA-256 match; re-fetch per kill median 0.80 s, p90 1.80 s of transfer; checkpoint medians 277.6 MB/s (none), 311.7 (2 s), 352.1 (500 ms), 346.7 (100 ms); power cuts not run | PS-06, PS-07, PS-08 | Method of PS-06 confirmed on the rig; PS-07 proposal (≤ 2 s per segment) not contradicted; PS-08: no measurable cost at 2 s on the VM, device flash still decides |
| S16 (INCONCLUSIVE) | Dynamic splitting 7.15 s vs fixed 26.44 s at 8 connections with unequal connection speeds; +1.2 % to +6.5 % slower on equal links; HTTP/2 shared client: 4 segments on 1 TCP connection, 3.85 MB/s, vs one client per segment: 5 connections, 13.08 MB/s; HTTP/1.1: connection count equal to configured count in every run; one HTTP client silently bypassed a SOCKS proxy | PS-01, PS-15 (leakage), NFR-PRIV-08 | PS-01 cells must include unequal-speed and HTTP/2 servers (S-cap, S-h2) and report connection counts; proxy-leak test added to the acceptance set |
| X2 (PASS) | SQLite WAL, synchronous FULL, 8 downloads × 32 segments: p95 0.532 ms and 12,328 B per checkpoint; rollback journal 1.473 ms and 32,768 B | PS-08 | Journal cost is small on the VM; device flash latency still unmeasured |
| X3 (INCONCLUSIVE for phones) | 4 GiB: sparse 0.001 s (reserves nothing), fallocate 0.009 s, zero-fill 6.195 s; 32 writers: up to 65 extents sparse vs 18 fallocated | PS-19, PS-20 | PS-20 behaviour matrix must record "reserved or not" per filesystem; S1/S19 still decide on phones |
| X4 (PASS at 0.1 s burst, FAIL at 1 s) | Global cap 40.00 ± 0.02 MB/s; max-min fair shares 18.31 / 9.70 / 11.99 MB/s; with a 1 s burst one download ran at 27.35 MB/s against a 25 MB/s cap (9.4 % over) after a sibling stopped | PS-14 | PS-14 method adds the "sibling stops" case; tolerance fixed after device runs; design burst about 0.1 s per node |
| X5 (PASS, simulated case only) | 22 injected HTML login pages over 10 downloads: 10/10 files intact | NFR-REL-04 (correctness, not a PS) | Captive-portal check before ETag logic |
| X6 (PASS, own criterion) | 64 MiB, slow mirror first: first-only 12.82 s, round-robin 6.89 s, adaptive 6.29 s; flaky mirror share cut from 21 % to 8 % | PS-01 (multi-source cells) | Multi-mirror cells added to PS-01 when Metalink/mirrors ship (R2) |

## 5. Publication rule

Any speed or efficiency statement made to users or in marketing must cite a PS- measurement with its method, device, network profile and server class (build plan §1.3.7; Research_Standards §9c). Without that, no claim is made.

## 6. Crosswalk to the architecture budgets (PB) — correction round 1, finding F-18

`Performance_Engineering_Plan.md` (Phase 9) uses engineering budgets PB1–PB21. Rule: the PS standards in this document are the product acceptance thresholds; a PB budget is an internal design target and may be stricter. Where a PB has no PS, it is not a release criterion unless a PS is added here.

| PB | PS | Note |
|---|---|---|
| PB1 Throughput | PS-01 | Same proposal (≥ 95 % of curl) |
| PB2 Weak-link completion | PS-02 | — |
| PB3 Engine CPU | PS-03 | — |
| PB4 Engine memory | PS-04 | — |
| PB5 Cold start | PS-05 | — |
| PB6 Resume correctness | PS-06 | Absolute in both |
| PB7 Checkpoint loss | PS-07 | — |
| PB8 Checkpoint cost | PS-08 | — |
| PB9 Checkpoint latency (< 100 ms p95, estimate) | none | Design budget under PS-08 |
| PB10 List scale | PS-09 | — |
| PB11 Battery | PS-10 | — |
| PB12 Idle | none (NFR-BAT-02) | Covered by NFR-BAT-02: 0 wake locks outside active work |
| PB13 Stability | PS-11 | PS-11 also keeps the R1 beta values (≥ 99.5 %, ANR < 0.2 %) |
| PB14 Base APK size | PS-12 | — |
| PB15 Network switch recovery | PS-13 | — |
| PB16 Add-sheet latency (< 500 ms, estimate) | PS-17 | PS-17 rule governs (not worse than the best competitor); PB16's 500 ms is recorded as a candidate proposal, not a target |
| PB17 First byte (< 1.5 s, estimate) | none | Design budget; a PS is added only if Phase 10 makes it a release criterion |
| PB18 Extraction latency | PS-23 | Same S4 proposal |
| PB19 Pack size | PS-12 (optional parts) | Recorded, no budget |
| PB20 Memory-limiter safety | PS-21 | Same S17 criterion |
| PB21 UI progress rate (≤ 4 per second per task) | none | Design budget supporting PS-16 and NFR-A11Y-02 |


## Correction log — correction round 3 (PR, 2026-11-18)

| Change | Where |
|---|---|
| D-078: the OD-1 marker in PS-15 now reads "overnight decision OD-1, approved by the sponsor in D-078" (1 place(s)). No threshold changed | PS-15 |
| R1 split (Feature_Prioritization.md §12.2): "R1" in this file means R1a and R1b together; the R1 beta values of PS-11 are measured on R1a first and again on R1b | PS-11, §6 PB13 |
| D-077 (no Google developer registration): PS-11 figures must state the beta population; while Google's verification does not apply to testers' devices a direct-APK beta is possible; after it applies, free limited distribution reaches at most 20 devices (`07_FEASIBILITY/Distribution_Options.md` F5), so a ≥ 200-tester beta is not assumed | PS-11 |
| Review C-15 (32-connection sweep): no change needed — PS-01 already sweeps 1/4/8/16/32 connections; the change belongs to `Performance_Engineering_Plan.md` §4.2 (other team) | PS-01 |
| Counts: this file holds 24 standards (PS-01…PS-24) and no feature counts; none changed | — |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| Current-count block added; no PS threshold depends on a D-091 row (S-0103 bandwidth reserve is P2, R3, measured with PS rate-limiter standards when scheduled) | header |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Current-count block: master SHA-256 `bc829411…996a7a00` (current as of 2026-11-18, D-091) → `ba17d035…1a6889cb` (IR7-01 rebuild, 2026-11-19); classes and baseline 1,271 added; test cases 1,138 (787 / 49 / 302) → 1,151 (798 active, 49 held, 304 retired; D-093). Final_Independent_Review_3.md IR8-04 | count block at top |
