# ADR-003 — Separate TCP connections for segmented transfers: HTTP/1.1 per segment, a connection pool per segment for HTTP/2-only origins; dynamic splitting with a split-cost rule

Phase 9 · Owner AR, Team K · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; **S16 INCONCLUSIVE** (mechanism shown with JDK clients on a VM; OkHttp and packet capture not available)
Inputs: BP §3.9 items 2–7; T7 §3.1–3.4; IDM segmentation page as read by Team 7; Research_Standards §9c; SPIKES/S16/RESULT.md and `s16_runs.csv` (57 runs); SUMMARY.md; review F-4. Limits: localhost on a Linux VM, no loss and no real RTT (netem unavailable); three repetitions per cell; JDK `HttpClient` only; no claim is made that more connections are faster on real networks.

**ملخص عربي.** عند تقسيم الملف نفتح اتصال TCP منفصلاً لكل مقطع. القاعدة: HTTP/1.1 لكل مقطع، وإن كان الخادم لا يقبل إلا HTTP/2 فمجمّع اتصالات مستقل لكل مقطع، ولا عميل HTTP/2 مشترك أبداً. قياس S16 (عملاء JDK على خادم افتراضي): العميل المشترك وضع 4 مقاطع على اتصال واحد (3.85 MB/s)، والعميل لكل مقطع فتح 5 اتصالات (13.08 MB/s). التقسيم الديناميكي ربح كثيراً حين اختلفت سرعات الاتصالات (7.15 ث مقابل 26.44 ث بثمانية اتصالات) وخسر 1.2–6.5% حين تساوت، لذا نقسم فقط حين يستحق الجزء المتبقي كلفة اتصال جديد. الحكم غير حاسم لأن OkHttp لم يُختبر.

## Context

- HTTP/2 multiplexes streams on one TCP connection with one congestion window (T7 §3.2, §3.3 item 2). **Measured (S16, VM, JDK HttpClient, server capping each TCP connection at 4 MB/s, 32 MiB):** 4 fixed segments on one shared HTTP/2 client: 1 TCP connection, median 8.71 s, 3.85 MB/s; one client per segment: 5 connections (4 + probe), 2.56 s, 13.08 MB/s; dynamic 4 with a client per segment: 2.55 s, 13.14 MB/s. HTTP/1.1 with one shared client toward a different (Java) server: 4 connections, 15.09 MB/s; in every HTTP/1.1 run the observed connection count equalled the configured count.
- **Dynamic versus fixed (S16, 48 MiB, HTTP/1.1, all 57 runs SHA-256 match):** uniform links (U): fixed 4 = 6.51 s vs dynamic 4 = 6.59 s (+1.2 %); fixed 8 = 3.38 s vs dynamic 8 = 3.60 s (+6.5 %), from split overhead (a split closes a connection and opens a new one after 50 ms latency). Mixed links (H, 12 MB/s link cap): dynamic saved 9.9 % (4) and 14.8 % (8). Very mixed links (V): dynamic 8 = 7.15 s vs fixed 8 = 26.44 s; at 4 connections dynamic had a worse median (7.93 s vs 7.18 s) but no long tail (max 9.07 s vs 30.93 s).
- Many CDNs cap connections per IP; aggressive segmentation triggers throttling or bans (T7 §3.4).
- Research_Standards §9c: never assume more parallel connections improve performance; every performance statement needs a method and server conditions.
- ADM advertises 16 parts and 1DM+ 32 (BP §3.9 item 5). aria2 1.37.0 defaults (manual, https://aria2.github.io/manual/en/html/aria2c.html, re-read 2026-11-18, class A): `--max-connection-per-server` default **1**; `--split` default 5; `--min-split-size` default **20M**, allowed 1M–1024M ("aria2 does not split less than 2*SIZE byte range"); control file saved every 60 s. The ceiling of 16 connections per server is compiled in (DSK-008 dossier S1; the manual page does not state it, not re-verified here). The earlier line "aria2 defaults to 16 per server and 1 MiB minimum split [K] (T7 §3.1)" was wrong (DSK-008 dossier C3). The decision below does not depend on aria2's numbers; it shows that a mature engine starts conservatively and refuses to split small ranges, which supports item 4 (start at 1 connection) and the minimum-segment rule in item 2.
- IDM documents dynamic splitting: each new or freed connection takes the largest remaining segment from its midpoint; minimum segment size (T7 §3.1 [V]).

## Options

| Option | For | Against |
|---|---|---|
| **A. Force HTTP/1.1 on segment connections, one connection per segment** | Real parallel TCP flows (every S16 HTTP/1.1 run); simple; works through most proxies | More TLS handshakes; fails on origins that refuse HTTP/1.1 |
| **B. HTTP/2 allowed, a separate client and connection pool per segment** | Real parallel connections toward HTTP/2-only origins (S16: 5 connections, 13.08 MB/s) | More memory per client; OkHttp coalescing behaviour untested (ADR-002 OT-1) |
| C. Single HTTP/2 connection with many streams | Fewest connections; polite to servers | Shared congestion window: no gain from segments (S16: 3.85 MB/s, same as one segment) |
| D. Fixed equal split at start (classic) | Simple; slightly faster on uniform links (S16 U) | Waits for the slowest connection (S16 V: 26.44 s vs 7.15 s); idle connections at the end |

## Decision

1. **Connection policy.** Option A by default. Option B when the origin is HTTP/2-only (the HTTP/1.1 attempt is refused or the probe shows no HTTP/1.1 support). Option C is never used for segmented transfers (SR-10). The negotiated protocol is stored per Source (`protocolSeen`).
2. **Splitting.** Dynamic (IDM method) by default, with the S16 split-cost rule (SR-11): a free connection splits the largest remaining segment only if (a) both halves stay at or above the minimum segment size (initial 1 MiB, the S16 value) and (b) the segment's estimated remaining time exceeds about 2 × RTT plus connection set-up time, measured on that host. Split points snap to block boundaries (block ledger, System_Architecture §13.2).
3. **Slow-connection handling.** Per-connection speed sampling; a connection below the speed floor is closed by the watchdog and its range returns to the scheduler (work-stealing; API §2.1); back-off on 429/503 honouring `Retry-After`, or a mirror switch (X6); automatic reduction of the per-host connection count after resets or 429s (T7 §3.3 item 3).
4. **Defaults.** Start with 1 connection; default ceiling 4 per download (the lower end of BP's 4–8); user-settable up to 16 by default and 32 as an expert setting to match ADM and 1DM; per-host limit in a site profile wins. A trickle profile (N-006, FR-328: one connection, long read timeout, low speed floor, small checkpoints) for very poor links.

## Consequences

- Downloads from HTTP/2-only origins keep segmentation through a pool per segment (correction round 1; the earlier text said they run single-connection).
- The probe must record the negotiated protocol per Source (Database_Design §4.2 `protocolSeen`).
- On uniform fast links dynamic splitting may cost a few percent (S16: 1.2–6.5 %); the split-cost rule exists to limit that, and its benefit is unmeasured until device tests.
- Defaults are conservative; speed claims in UI or marketing are prohibited until measured (Performance_Engineering_Plan §2).

## Risks

| Risk | Mitigation |
|---|---|
| OkHttp shares connections across clients or coalesces HTTP/2 connections | ADR-002 OT-1 on JVM and device; separate connection pool per segment client |
| Split-cost rule tuned on localhost (no real RTT, no loss) | Re-tune on device with shaped links (S16 device request; RT-2) |
| Default ceiling too low to compete with ADM/1DM on some servers | Benchmark S18 against ADM and 1DM on the same device, network and files; adjust defaults with published method |
| Server bans after many connections | Per-host auto-reduction; 429/503 back-off |
| TLS handshake cost on low-end CPUs (more for pool-per-segment) | Measure CPU per connection on the 2 GB device (PEP §5) |

## Evidence

S16/RESULT.md (completion-time table, HTTP/2 vs HTTP/1.1 table, verdict and "What it means" points 1–3; INCONCLUSIVE); `s16_runs.csv` (recomputed by IR-02, review claim 52, CONFIRMED); T7 §3.1 [V] IDM segmentation page; T7 §3.2–3.4; BP §3.9; Research_Standards §9c; aria2 manual 1.37.0 (fetched 2026-11-18); `02_INDIVIDUAL_AUDITS/Other_Applications/DSK-008_Dossier.md` §24, C3.

## Revisit when

ADR-002 OT-1 fails (OkHttp cannot hold N separate connections with either policy); device runs with shaped links contradict the split-cost rule; S18 baseline is measured.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| DSK-008 C3 | aria2 defaults corrected: 1 connection per server (not 16), minimum split 20M with range 1M–1024M (not 1 MiB). Verified on the aria2 1.37.0 manual by WebFetch; the 16 ceiling kept as a dossier statement (not on the manual page). Decision unchanged | aria2 manual; DSK-008 dossier |
| C-15 | Performance sweep now includes 32 connections (Performance_Engineering_Plan §4.2), matching the expert ceiling in Decision item 4 | Phases_1_7_Independent_Review C-15 |
| D-078 | "pending sponsor review" on D-075 replaced by "approved by sponsor ruling D-078" | Decision_Log D-078 |
