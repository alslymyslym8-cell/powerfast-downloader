# S2 result — Galaxy Tab S7+ (SM-T970), Android 13 — 2026-11-19 06:27–06:41

Mode A (process kill, SIGKILL of the separate download process), file back-end, SQLite WAL journal with synchronous=FULL (verified on the writing connection), 1 GiB download from the in-app loopback server.

| Measure | Result |
|---|---|
| Kills | 200 (criterion also asks 1,000) |
| Downloads completed and verified | 4 of 4 — SHA-256 identical to the source every time (37dea35f…5936) |
| Byte differences | **0** |
| Interruptions per completed download | 27, 39, 34, 82 |
| Fifth download | stopped at 251 MB when the 200-kill budget ended (not a failure) |
| Median run between kills | 1.85 s; 104 of 200 runs were shorter than 2 s |
| Progress saved per checkpoint | median 59.6 MiB (min 10.9, max 60.8) — about one checkpoint every 2 s at ~30 MB/s |
| Power cuts (Mode B, forced restart) | **not run yet** (criterion: 50 with zero byte differences) |

## Reading (lead, provisional)
1. **Integrity: PASS so far.** 182 interruptions across 4 full downloads, zero corrupted bytes. This is the core R0 promise.
2. **Instrumentation defects (spike app, not the engine):** `committedAtKill` always equals `committedAtStart`, so `lostBytesEstimate` reports every byte of the run as lost; `checkpointP95Micros` and `checkpointCostFraction` are 0 because the worker does not report them. The checkpoint-cost criterion (≤ 5 %) is therefore NOT MEASURED.
3. **Design finding:** with a time-only checkpoint (2 s), a kill inside the first 2 s of a run loses the whole run. At high speed one checkpoint covers ~60 MB. Proposal for ADR-004 (Board at R0 exit): checkpoint on time OR on bytes, whichever comes first (e.g. every 2 s or every 16 MiB), and measure its cost.
4. Long no-progress stretches (download 4, kills 22–63; download 5, kills 90–100) are consistent with finding 3 (many runs under 2 s), not with data loss.

## Still needed
- Spike app fix (finding 2) and a byte-based checkpoint option (finding 3) — then a rerun of Mode A.
- Mode B: 50 forced restarts during downloads.
- MediaStore and SAF back-ends (R0 exit 5 needs all three).
