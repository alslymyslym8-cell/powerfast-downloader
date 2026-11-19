# S2 — Resume and journal correctness / صحة الاستئناف والـ journal

Phase: pre-Phase-11 throwaway spike (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: `/home/claude/out/build_plan.md` §3.6, §3.9, §6 (S2 row), §7.1, §7.3 · Limits: **measured on a server workspace (Linux VM), not an Android phone**. No power cut was possible. OkHttp could not be used (see Setup).

**ملخص عربي:** شغّلنا محمّلاً مقسَّماً تجريبياً ضد خادم محلي يحقن الأعطال، وقتلناه بـ `kill -9` في نقاط عشوائية 1,306 مرة عبر 55 تنزيلاً (من 1 MiB إلى 2 GiB، منها 11 تنزيلاً بحجم 2 GiB). كل الملفات الـ 55 طابقت بصمة SHA-256 بايتاً ببايت، ومنها 7 تنزيلات تغيّر محتواها على الخادم أثناء التنزيل. تكلفة الـ checkpoint كل ثانيتين لم تكن قابلة للقياس (لا خسارة في السرعة). البيانات المعاد تنزيلها بعد كل قتل: الوسيط 0.80 ثانية من النقل. اكتشفنا ستة أنواع من العيوب أهمها: مقاطعة الـ thread تغلق ملف الكتابة في Java، وغياب مهلة قراءة الجسم في عميل JDK. الحكم: نجاح لنصف القتل، أما نصف قطع الكهرباء (50 مرة) فلم يُختبر لأنه يحتاج جهازاً، لذا الحكم الكلي غير حاسم حتى اختبار الجهاز.

## Question (from build_plan.md §6)
Does the order "write data → fdatasync → record offset in the journal" give byte-identical files after `kill -9` and power cuts? What does a checkpoint every 2 s cost?
Criterion: PASS = 1,000 kill cycles and 50 power cuts with no byte difference, and checkpoint cost ≤ 5% of throughput. FAIL = change the cadence or the journal mechanism.

## Setup
| Item | Value |
|---|---|
| Machine | Linux VM, kernel 6.18.44, 2 vCPU Intel Xeon @ 2.10 GHz, 8 GB RAM, ext4 on virtio disk `/dev/vda` (reported rotational=1, a VM disk) |
| JDK | OpenJDK 21.0.13 (Ubuntu build) |
| HTTP client | **JDK `java.net.http.HttpClient` (HTTP/1.1)**. OkHttp 5 could not be fetched: the workspace proxy refused `repo.maven.apache.org` and `repo1.maven.org` with HTTP 403 to CONNECT. No OkHttp code ran in any spike. |
| Server | `_rig/src/FaultServer.java`: own raw-socket HTTP/1.1 server on 127.0.0.1. Range/206, strong ETag, If-Range, deterministic content from (seed, version, offset) so 2 GiB files need no server disk. |
| Downloader | `_rig/src/Seg.java`: segmented downloader; modes single / fixed / dynamic (IDM-style split); journal = text file with CRC32, written to `.tmp`, fsync, atomic rename, directory fsync. File pre-sized sparse with `setLength`. Resume trusts only journalled offsets, sends `If-Range` on every range. |
| Harness | `S2/kill_harness.py`: starts the downloader, sends SIGKILL after U(0.3 s, 2.5 s), restarts, repeats 5–40 times per job, then lets it finish and runs `Verify` (SHA-256 of the file against SHA-256 of the generator for the ETag the downloader finished on). |
| Analysis | `S2/aggregate.py` |

Fault mix on the campaign server (probability per request unless noted): connection drop 1% per MiB sent (RST), slow-loris stall 2% (1 byte per 2 s for 8 s, then hang-up), wrong Content-Length 1% (claims more than sent, then closes), wrong Content-Range start 1%, spurious 416 1%, 429 2% and 503 2% with `Retry-After` 1–2 s, Range ignored (200 full body) 0.5%, content change 0.3% (max 2 per file; half of the changes also change the length).

## Method
1. Two harnesses in parallel against one fault server (campaigns `s2_a`, `s2_b`, seeds 101 and 202). The workspace restarted at about 09:54 (uptime reset; all background processes died). Completed jobs were kept; the two in-flight jobs were discarded. Campaigns `s2_c`, `s2_d` (seeds 505, 606) continued with downloader v2 (adds the length-change re-probe fix and the crash-model check below). Campaign `s2_e_2gib` (seed 909, 2 GiB only, same fault mix on a fresh server) ran with v3 (adds the defect-1 fix) to strengthen the large-file end.
2. Size mix per job: 25% ≈1 MiB, 25% ≈16 MiB, 25% ≈128 MiB, 18% ≈512 MiB, 7% 2 GiB (sparse). Mode: dynamic 60%, fixed 20%, single 20%; 2, 4 or 8 connections. Per-connection server rate set so a clean run lasts 6–14 s.
3. Negative controls, to prove the harness can see a defect: `bug=journal-ahead` (journal records offset +4 MiB before the data is synced) and `bug=no-ifrange` (no `If-Range`, server changes content at 5% per request).
4. **Power-cut substitute (model check, not a power cut):** with `crashCheck=true`, every checkpoint checks that each journalled range lies inside data covered by a completed `fdatasync`. Data not synced is assumed lost. A violation is written to a side file, so it is seen even in runs that are later killed.
5. Checkpoint cost: 1 GiB, dynamic, 4 connections, no faults, no throttle, 5 repetitions per setting, settings interleaved.

## Raw numbers
- `kill_cycles.csv`: one row per job (55 main jobs + 9 negative-control jobs).
- `checkpoint_cost.csv`: 25 rows.
- `summary_output.txt`, `server_injection_stats_part2.txt`, `server_injection_stats_part3_2gib.txt`, `first_cost_round_crashes.txt` (the 15-run round that exposed defect 1, copied from the console before its CSV was overwritten).

### Kill campaign (measured)
| Measure | Value |
|---|---|
| Jobs completed | 55 |
| `kill -9` cycles | **1,306** (1,361 downloader processes started) |
| Kills per job | min 5, median 25, max 39 |
| Kills by size | 1 MiB: 231 · 16 MiB: 364 · 128 MiB: 273 · 512 MiB: 218 · 2 GiB: 220 (11 jobs) |
| Kills by mode | dynamic 768 · fixed 238 · single 300 |
| SHA-256 byte-for-byte match | **55 / 55** |
| Jobs that finished on a changed server version (content changed mid-download) | 7 (all match; 6 of them also changed length) |
| Crash-model violations (campaigns c, d, e; 31 jobs) | 0 |
| Data re-downloaded per kill, in seconds of transfer at the job's rate | median 0.80 s, p90 1.80 s |
| Faults injected, second server only (campaigns c, d, 573 kills) | drop 121 · 429: 43 · 503: 39 · 416: 17 · wrong Content-Length 16 · wrong Content-Range 13 · Range ignored 10 · stall 5 · content change 5 · If-Range mismatch → 200: 8 |
| Faults injected, third server (campaign e, 150 kills, 2 GiB) | drop 411 · 503: 31 · 429: 21 · 416: 12 · wrong Content-Range 9 · wrong Content-Length 9 · Range ignored 8 · stall 1 · content change 0 |
| Faults injected, first server | lost in the workspace restart (in-memory counters) |

### Negative controls (measured)
| Control | Jobs | Kills | SHA mismatch | Crash-model flag |
|---|---|---|---|---|
| journal ahead of data, kill only | 3 | 72 | 2 / 3 | not enabled |
| journal ahead of data, with crash model | 4 | 47 | 4 / 4 | 2 / 4 (see defect 6) |
| no `If-Range`, content changes | 2 | 49 | 1 / 2 | — |

The harness detects both injected defects, so the 55/55 result is not vacuous.

### Checkpoint cost (measured, 1 GiB, 4 connections, localhost, MB/s)
| Setting | Median | Mean | Min | Max | Verify |
|---|---|---|---|---|---|
| No checkpoint (one fsync at the end) | 277.6 | 284.4 | 238.7 | 333.7 | 5/5 |
| Every 2 s (fdatasync + journal) | 311.7 | 311.2 | 283.3 | 347.7 | 5/5 |
| Every 500 ms | 352.1 | 347.1 | 321.3 | 361.4 | 5/5 |
| Every 100 ms | 346.7 | 354.8 | 305.6 | 423.6 | 5/5 |
| Every 2 s, journal without any fsync | 263.3 | 258.9 | 236.0 | 292.7 | 5/5 |

The 2 s checkpoint cost no throughput here. It was faster than no checkpoint, probably because periodic syncs spread writeback instead of one large sync at the end; the run-to-run spread is ±15%. Journal latency per checkpoint is in X2 (0.4–0.9 ms p95 on this disk).

## Defect classes hit (all in the spike engine; each one is a requirement for the product engine)
| # | Defect | How it showed | Fix used in spike |
|---|---|---|---|
| 1 | **Thread interrupt closes the file.** `FileChannel` is an `InterruptibleChannel`: interrupting a thread inside `force()`/`write()` closes the channel for all threads (`ClosedByInterruptException`, then `ClosedChannelException`). | 4 of 15 runs crashed at completion in the first cost round (`shutdownNow()` hit a checkpoint in progress). Not seen in the 47 kill jobs that ran before the fix. | Never interrupt threads that touch the channel; stop with flags. On Android: never cancel I/O with `Thread.interrupt()` or `runInterruptible`. |
| 2 | **Livelock when length changes and If-Range is not honoured.** Content-Range total ≠ known size → endless retry. | The first `no-ifrange` control job (`nif404_1`) did not finish in about 4 minutes, before the workspace restart. Code reading showed the endless retry path. After the v2 fix, the control jobs finished. | On a total mismatch, re-probe and restart if ETag or length changed. |
| 3 | **Slow-loris defeats a silence watchdog.** 1 byte every 2 s keeps "last progress" fresh. | 41 s instead of ~6 s for 20 MiB in the smoke test. | Speed floor over a window (4 KiB/s over 3 s) → abort and retry; 6 aborts seen in final runs. |
| 4 | **JDK HttpClient has no body read timeout.** The request timeout covers headers only. | Found in design; closing the body stream from the watchdog thread did unblock `read()`. | External watchdog. (OkHttp has `readTimeout`; untested here.) |
| 5 | **Probe buffers the body.** The probe used a byte-array handler; a server that ignores `Range: bytes=0-0` would push a 2 GiB body into memory. | Not hit in this run, but the server's "Range ignored" fault can hit the probe. | Probe must stream and cancel after headers. |
| 6 | **Model-check gap.** The first journal written at download start is not checked, only periodic checkpoints. | 2 of 4 journal-ahead jobs were caught by SHA only. | Check every journal write, including the initial one. |
| — | Server faults handled correctly: wrong Content-Length (7 seen in final runs), wrong Content-Range start (2), 416 (4), 429/503 with Retry-After (30), Range ignored (1), content change → 200 on If-Range → full restart. | | |

## Verdict
- 1,000 `kill -9` cycles with no byte difference: **PASS** (1,306 cycles, 55/55 SHA-256 match).
- Checkpoint cost ≤ 5% of throughput at a 2 s cadence: **PASS on this VM** (no measurable cost; −12% to +27% noise band).
- 50 power cuts with no byte difference: **NOT RUN.** A VM cannot cut power, and `kill -9` keeps the page cache, so it does not test fsync ordering. The model check (0 violations in 31 jobs, and it flags the injected defect) only shows that the code follows the ordering. It does not show that the phone's storage honours `fdatasync`.
- **Overall: INCONCLUSIVE (partial PASS)** until the device power-cut half runs (see `../DEVICE_SPIKE_REQUESTS.md`, S2 device part).

## What it means for the architecture
1. Keep the §3.6 order (write → fdatasync → journal) and the 2 s cadence. The measured loss per kill (median 0.80 s, p90 1.8 s of transfer) matches the "≤ 2 s per segment" target in §7.3.
2. Atomic rename + CRC is enough for a journal. SQLite WAL (Room) is also cheap enough (X2), so Room can stay. Neither choice is proven against a real power cut.
3. Add these to the engine requirements: no thread interrupts on file I/O; a speed-floor watchdog (not only a silence timeout); re-probe on any length/total mismatch; a streaming probe; `If-Range` on every resumed range (without it, versions mix silently).
4. The property test in §3.6 point 8 is practical. This harness ran 1,156 kills in about 20 minutes of wall time on 2 vCPUs (two harnesses in parallel), plus 150 kills on 2 GiB files in about 9 minutes.
