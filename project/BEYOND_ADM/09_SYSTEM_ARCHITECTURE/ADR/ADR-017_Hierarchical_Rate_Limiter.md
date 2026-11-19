# ADR-017 — Hierarchical token-bucket rate limiter, one budget for HTTP and torrent, burst of 0.1 s per node

Phase 9 · Owner AR, Team K · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; burst rule set from **X4: PASS at 0.1 s burst, FAIL at 1 s burst** (VM)
Inputs: BP §3.9 item 13; T7 §3.3 item 11; SPIKES/X4_rate_limiter/RESULT.md and `htb_per_second.csv`; SUMMARY.md; PS-14; review F-4. Limits: X4 measured three levels (global, download, connection), not five; one 20 s run per burst setting; localhost, JDK HttpClient; torrent sharing, lock contention at 8 × 8 and phone accuracy are untested.

**ملخص عربي.** محدِّد السرعة هرمي: عام ← لكل شبكة ← لكل طابور ← لكل تنزيل ← لكل اتصال، مع جدول زمني. القاعدة الجديدة من X4: رصيد الـ burst لكل عقدة يساوي عُشر ثانية من سرعتها، لا أكثر. مع burst ثانية واحدة تجاوز تنزيلٌ سقفه بنسبة 9.4% لمدة 8 ثوانٍ بعد توقف تنزيل آخر (فشل)، ومع 0.1 ثانية بقي السقف العام 40.00 MB/s وتوزعت الحصص بعدل. التورنت يأخذ حدوده من نفس الميزانية عبر إعدادات libtorrent.

## Context

- Users set global, per-download and scheduled limits (ADM and 1DM offer speed limits; T1 §2A, `onedm_android_apk.md`); FR-016 (P1, R2) and PS-14 measure accuracy.
- Torrent traffic is generated inside libtorrent, not our socket loop.
- **X4 (filed, VM):** tree global 40 MB/s → D1 (cap 25, 4 connections), D2 (cap 10, 4 connections, stops at t = 10 s), D3 (no cap, 4 connections at 3 MB/s each); 16 KiB reads, each preceded by a token take; one lock over the tree.

| Burst | Phase | D1 MB/s | D2 MB/s | D3 MB/s | Total MB/s |
|---|---|---|---|---|---|
| 0.1 s | D2 active | 18.31 ± 0.85 | 9.70 ± 0.86 | 11.99 ± 0.16 | 40.00 ± 0.02 |
| 0.1 s | D2 stopped | 24.95 ± 0.15 | 0 | 11.98 ± 0.07 | 36.93 ± 0.22 |
| 1.0 s | D2 active | 18.26 ± 0.70 | 9.74 ± 0.74 | 12.00 ± 0.14 | 40.00 ± 0.02 |
| 1.0 s | D2 stopped | **27.35 ± 1.22** | 0 | 12.00 ± 0.12 | 39.35 ± 1.24 |

Own criterion: aggregate within ±2 % of the global cap; each capped node within +2 % of its cap. With a 1 s burst D1 ran 9.4 % over its cap for 8 s: a node that was starved while D2 ran "saved up" tokens and spent them after D2 stopped. Shares matched max-min fairness (hand-computed D2 = 10, D3 = 12, D1 = 18).

## Options

| Option | For | Against |
|---|---|---|
| **A. Hierarchical token bucket in the socket read loop; torrent limits set from the same budget** | One user-visible budget; per-level fairness (X4) | Torrent share must be re-assigned periodically |
| B. Independent limiters per feature | Simple | Sum exceeds the user's cap |
| C. OS-level traffic shaping | Accurate | Not available to apps |

## Decision

Option A. Levels: global → per network → per queue → per download → per connection; time schedules switch the global value.

1. **Burst rule (SR-9):** every node's bucket holds at most 0.1 s of that node's own rate. The burst is per node, never only global. An idle or starved node cannot accumulate more than its 0.1 s bucket.
2. **Read size:** a read takes at most the tokens available at every level on its path; at low limits the read size shrinks below the 16–64 KiB buffer instead of overshooting (at 50 KB/s a 0.1 s bucket is 5 KB) [design inference; RT-5 checks it at 50 KB/s].
3. **Redistribution:** unused budget flows to other nodes through the tree; caps of each node still apply (max-min fairness, as X4 measured).
4. **Torrent:** every few hundred milliseconds the limiter re-computes the torrent share from demand and sets libtorrent's session and per-torrent rates.
5. Reads block in the socket loop when tokens are exhausted, keeping buffers small (memory budget, PEP §3).

## Consequences

- Limiter lives in `engine-core` (pure JVM); unit-testable; X4's harness shows a simple tree with one lock held 12 connections on 2 vCPUs.
- TCP receive buffers still absorb bursts at socket level (X4 point 3); accuracy is measured as averages over a window (PS-14).

## Risks

| Risk | Mitigation |
|---|---|
| Inaccuracy at low limits (bursty TCP) | 0.1 s burst per node; shrinking reads; RT-5 at 50 KB/s, 1 MB/s, 10 MB/s |
| Lock contention at 8 downloads × 8 segments on a phone | Measure in PEP §5; per-level counters if needed |
| Torrent share lags demand | Re-computation interval tuned in RT-5 (HTTP + torrent sharing one budget) |
| CPU cost at high speed | Measure in PEP §5 |

## Evidence

X4/RESULT.md (PASS at 0.1 s, FAIL at 1.0 s; table above; "What it means" points 1–3); `htb_per_second.csv` (recomputed by IR-02, review claim 53, CONFIRMED); BP §3.9 item 13; T7 §3.3 item 11; SUMMARY.md "Keep rate-limiter bursts small per node (about 0.1 s)".

## Revisit when

RT-5 on a device fails PS-14 at the 0.1 s burst; torrent sharing shows the cap is exceeded; five-level trees behave differently from X4's three levels.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |
