# X2 — Journal / database write cost per checkpoint / تكلفة كتابة الـ journal

Phase: pre-Phase-11 throwaway spike (D-076), extra spike supporting S2 · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: build_plan.md §3.6 (points 2–3: 2 s batched checkpoint, Room over SQLite WAL) · Limits: **measured on a server workspace (VM ext4 disk), not an Android phone.** Phone flash (eMMC/UFS) fsync latency is typically much higher and must be measured on a device. `write_bytes` counts bytes the process dirtied at page level. It does not count ext4 journal metadata or flash-level amplification.

**ملخص عربي:** قسنا تكلفة checkpoint واحد يحدّث كل المقاطع النشطة دفعة واحدة. على هذا الخادم، SQLite بوضع WAL مع synchronous=FULL كلّف 0.28–0.53 ms (p95) و 8–12 KB لكل checkpoint. ملف journal بإعادة تسمية ذرية كلّف 0.66–0.92 ms و 4–12 KB. وضع DELETE القديم أغلى بثلاث مرات في البايتات. على إيقاع ثانيتين، أسوأ حالة (8 تنزيلات × 32 مقطعاً) تعني نحو 22 MB كتابة في الساعة بوضع WAL FULL. الخلاصة: Room/WAL مقبول، والرقم الحاسم هو زمن fsync على ذاكرة الهاتف.

## Question
What does one batched checkpoint (all active segments in one transaction) cost in latency and bytes written, for the journal options the plan considers?
Criterion (own, derived from S2): a checkpoint every 2 s must be negligible against S2's 5% throughput budget, and the bytes written per hour must be small against flash endurance.

## Setup
Linux VM, 2 vCPU Xeon @ 2.10 GHz, ext4 on virtio disk; Python 3.13.18 with its bundled SQLite **3.53.1** (`sqlite3` module); `X2_journal_write_cost/journal_bench.py`. Schema: one `segment` row per segment (id, download_id, start, end, committed, state), index on download_id. Each checkpoint = one transaction that updates `committed` on every row. File variant = the same steps as the S2 spike journal (write `.tmp`, fsync, rename, fsync directory). 300 checkpoints per cell.

## Raw numbers
`journal_cost.csv` (12 rows).

| Downloads × segments | Journal | p50 ms | p95 ms | max ms | Bytes written per checkpoint | MB per hour at 2 s |
|---|---|---|---|---|---|---|
| 1 × 8 | SQLite WAL, synchronous=NORMAL | 0.008 | 0.017 | 0.266 | 4,109 | 7.4 |
| 1 × 8 | SQLite WAL, FULL | 0.187 | 0.279 | 2.537 | 8,205 | 14.8 |
| 1 × 8 | SQLite rollback (DELETE), FULL | 0.799 | 1.107 | 2.113 | 24,576 | 44.2 |
| 1 × 8 | File, rename + fsync | 0.467 | 0.723 | 2.603 | 4,096 | 7.4 |
| 8 × 8 | WAL NORMAL | 0.049 | 0.080 | 0.345 | 4,109 | 7.4 |
| 8 × 8 | WAL FULL | 0.235 | 0.367 | 1.085 | 8,205 | 14.8 |
| 8 × 8 | DELETE FULL | 0.844 | 1.310 | 5.916 | 24,576 | 44.2 |
| 8 × 8 | File | 0.449 | 0.660 | 0.937 | 4,096 | 7.4 |
| 8 × 32 | WAL NORMAL | 0.103 | 0.131 | 0.162 | 8,232 | 14.8 |
| 8 × 32 | WAL FULL | 0.388 | 0.532 | 0.658 | 12,328 | 22.2 |
| 8 × 32 | DELETE FULL | 1.006 | 1.473 | 6.364 | 32,768 | 59.0 |
| 8 × 32 | File | 0.572 | 0.923 | 4.600 | 12,288 | 22.1 |

## Verdict
**PASS on this machine.** Every option costs under about 1.5 ms p95 per 2 s checkpoint (< 0.1% of wall time), and at most about 59 MB per hour of writes. WAL with synchronous=NORMAL does not fsync on each commit, so it is the fastest, but a commit can be lost on power loss. WAL with FULL is the durable option, and its cost here is small.

## What it means for the architecture
1. Room over SQLite WAL (§3.6 point 3) is acceptable for the checkpoint journal. Use `synchronous=FULL` for the transaction that records `committedOffset`, or accept losing up to the last checkpoint on power loss with NORMAL. With NORMAL, the data-before-journal order is still safe: an older offset only means more re-download.
2. Batch all segments into one transaction (as planned). The bytes written grow slowly with rows: 64 → 256 rows only went from 8 KB to 12 KB per checkpoint (WAL FULL).
3. Avoid rollback-journal mode: about 3× the bytes and 2–4× the latency of WAL.
4. The phone number that matters is fsync latency on cheap eMMC under load. Add it to the S2 device request. On a slow device, fsync p95 in the tens of milliseconds would still fit a 2 s cadence.
