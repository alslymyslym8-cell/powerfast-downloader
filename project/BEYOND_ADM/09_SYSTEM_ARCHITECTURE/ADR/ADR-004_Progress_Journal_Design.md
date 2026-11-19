# ADR-004 — Progress journal: data first, fdatasync, then commit offsets, block checksums and byte counts in one batched transaction

Phase 9 · Owner AR, Team K · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; **S2 INCONCLUSIVE** (kill half PASS on a VM; power-cut half not run); **X2 PASS** (VM) · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §3.5, §3.6, §6 (S2), §7.3; T7 §1.3 rule 2, §3.3 item 4; BC V12; SPIKES/S2/RESULT.md, X2_journal_write_cost/RESULT.md, SUMMARY.md; FR-318 (N-004), FR-327 (N-003); FP §5.2, NFR-DATA-03, PS-15; review F-4, F-6. Limits: SQLite WAL behaviour on power loss on cheap devices is UNKNOWN (BP §3.6 item 3); a VM `kill -9` keeps the page cache, so it does not test fsync ordering; no device measurement.

**ملخص عربي.** نكتب البيانات في الملف أولاً، ثم نثبّتها بـ fdatasync، ثم نسجّل في معاملة واحدة كل ثانيتين: إزاحات كل المقاطع النشطة، وبصمات الكتل المكتملة (سجل الكتل ذاتي الإصلاح N-004)، وعدّادات البايتات المستهلكة. هذا الترتيب صمد في الـ spike: 1,306 قتلاً عبر 55 تنزيلاً و 55 ملفاً مطابقاً، والـ checkpoint كل ثانيتين بلا كلفة مقاسة. لكن قطع الكهرباء الحقيقي لم يُختبر، فالحكم غير حاسم حتى اختبار الجهاز. ممنوع إيقاف عمليات الملفات بمقاطعة الـ thread.

## Context

- The process can die at any time with no callback (BC V12; Task Manager Stop, OEM killers, memory limiter).
- Goal: byte-exact resume after `kill -9` or power cut (BP §3.6); target 100 % over 10,000 randomised cycles (BP §7.3, proposal; PS-06).
- S2 pass criterion: 1,000 kill cycles and 50 power cuts with no byte difference; checkpoint cost ≤ 5 % of throughput (BP §6 S2; PS-08).
- IDM saves positions "several times a minute" (T7 §3.1 [V]).
- FR-318 (N-004, R1) needs a durable per-block checksum; NFR-DATA-03 needs byte accounting per task, network and day that a kill cannot wipe out for a long period (System_Architecture §13.2, §13.3).

**Filed spike results (VM, OpenJDK 21, JDK HttpClient, own fault-injecting server):**

| Measure | Result | Source |
|---|---|---|
| `kill -9` cycles | 1,306 across 55 downloads (1 MiB–2 GiB, 11 of 2 GiB); 55/55 SHA-256 identical; 7 finished on a changed server version | S2/RESULT.md "Kill campaign" |
| Negative controls | Journal ahead of data: 6 of 7 files corrupted; no `If-Range` with content changes: 1 of 2 | S2 "Negative controls" |
| Crash-model check (journalled range always inside synced data) | 0 violations in 31 jobs; flags the injected defect | S2 "Kill campaign" |
| Re-download per kill | median 0.80 s, p90 1.80 s of transfer at the job's rate | S2 "Kill campaign" (review claim 50; replaces the interim 0.78 s, claim 37) |
| Checkpoint cost, 1 GiB, 4 connections | No checkpoint 277.6 MB/s; every 2 s 311.7; every 500 ms 352.1; every 100 ms 346.7 (medians; ±15 % run-to-run) | S2 "Checkpoint cost" |
| Journal write cost per checkpoint (8 × 32 segments) | WAL FULL p95 0.532 ms, 12,328 B; WAL NORMAL 0.131 ms, 8,232 B; atomic-rename file 0.923 ms, 12,288 B; rollback journal 1.473 ms, 32,768 B | X2/RESULT.md |
| Power cuts | NOT RUN (a VM cannot cut power) | S2 "Verdict" |

## Options

| Option | For | Against |
|---|---|---|
| **A. Ordered write: data → fdatasync → one batched DB transaction for all active segments; Room/SQLite WAL** | Offsets never ahead of durable data (S2 controls show the order is load-bearing); one transaction per tick regardless of segment count; state queryable by UI; X2: sub-millisecond on the VM | Sync cost on cheap flash; WAL power-loss behaviour must be tested |
| B. Append-only journal file per task (sidecar), atomic rename snapshots | No database contention; simple recovery | Second persistence system; X2: not cheaper than WAL (0.923 vs 0.532 ms p95); sidecar files on removable media are fragile (BP §3.5 notes) |
| C. Per-segment row update on every write | Finest granularity | Write amplification grows with segments × downloads; unnecessary |
| D. No journal; re-validate file by hashing on resume | No runtime cost | Needs server hashes, which most servers do not publish; slow for large files |

## Decision

Option A.

1. **Order:** bytes written to the file at the segment's position → file data made durable (fdatasync) → one transaction commits. The committed offset never exceeds durable data (kept per S2 and SUMMARY "Proposals").
2. **Content of the tick transaction:** committed offsets of all active segments of all tasks; checksums of blocks completed since the previous tick (block ledger, N-004, System_Architecture §13.2); byte-ledger deltas per task and network (§13.3); state changes.
3. **Cadence:** about every 2 seconds, plus on every state change (pause, lease lost, `onTimeout`, error). The 2 s cadence is kept (S2: no measurable cost on the VM; loss per kill median 0.80 s, p90 1.80 s, within the ≤ 2 s target of BP §7.3). The interval adapts upward if the measured checkpoint cost exceeds PS-08; the ceiling is set from the S2 device part.
4. **Storage:** Room on SQLite in WAL mode (X2 PASS; rollback journal rejected: about 3× the bytes). The tick transaction runs with `synchronous=FULL` (X2: 0.37–0.53 ms p95, 14.8–22.2 MB per hour on the VM), because it now carries the byte ledger and block checksums, which an older committed state would lose. `NORMAL` stays the fallback if device fsync latency breaks PS-08; with `NORMAL` the data-before-journal order stays safe (an older offset only means more re-download, X2 point 1).
5. **Resume:** trust `committedOffset` only; check file length ≥ the largest committed end; re-check the last committed blocks against the block ledger and roll back to the first mismatch; send `If-Range` (strong validator) on every ranged request; classify every response as in System_Architecture §8.2 step 3 (captive-portal check first; length-change rule; 200 → resource changed or range ignored; 416 → re-probe). Verified resume (N-003, FR-327) re-reads the last N KiB after a long gap, a link change or with no strong validator.
6. **Torrent:** libtorrent resume data saved on the same tick and on state change (ADR-007).
7. **No thread interrupts on file I/O (S2 defect 1, SR-1):** an interrupt during a write or sync closes the shared file channel for all threads (4 of 15 cost-round runs crashed in S2). Transfers stop by flags and by closing network streams; on Android, no I/O is cancelled by thread interruption or interruptible coroutine wrappers.
8. **Pipeline steps** record their own state so a killed step restarts idempotently.
9. **Test harness rule (S2 defect 6, SR-12):** the crash-model check covers every journal write, including the first one at task start.

## Consequences

- At most one checkpoint interval of data per segment is re-downloaded after a hard kill (target ≤ 2 s per segment, BP §7.3 proposal; VM median 0.80 s).
- Byte accounting is crash-consistent with the journal; bytes received after the last tick are not counted (bounded loss; open decision OD-1 in System_Architecture §14) (overnight decision OD-1, approved by sponsor ruling D-078; it replaced "exact" byte accounting).
- Write amplification is bounded by active segments plus completed blocks per tick, not by bytes (Database_Design §7).
- The same journal serves the "kill detection" story: the last checkpoint time is shown after `ApplicationExitInfo` reports a kill (N-008).

## Risks

| Risk | Mitigation |
|---|---|
| fdatasync latency on eMMC/cheap UFS makes 2 s with `synchronous=FULL` too costly | Adaptive interval; `NORMAL` fallback; S2 device part measures p95 sync latency (X2 point 4) |
| Phone storage does not honour fdatasync (data lost although "synced") | Block ledger detects it after the cut (§13.2); 50 real power cuts in S2 device part; 200 before each major release (BP §7.1) |
| WAL corruption on power loss on some devices | Same power-cut runs |
| SAF/MediaStore descriptors where sync semantics differ | Storage back-end reports whether sync is honoured; tested in S1 |
| Block-checksum CPU cost on low-end devices | Profile (PS-03); larger block size per task if needed |

## Evidence

BP §3.6, §6 S2, §7.3; T7 §3.1 [V]; BC V12; S2/RESULT.md (verdict INCONCLUSIVE, partial PASS; kill campaign, negative controls, checkpoint cost, defects 1 and 6); X2/RESULT.md (PASS on the VM; WAL FULL vs NORMAL vs rollback vs file); SUMMARY.md "Proposals for the plan" (keep write → fdatasync → journal order, 2 s cadence, SQLite WAL). Review claims 36 (CONFIRMED), 37 (interim figure now replaced), 50, 51, 54 (CONFIRMED).

## Revisit when

S2 device part (power cuts) fails or shows fsync p95 that breaks PS-08; WAL corruption is observed; the block ledger's CPU cost breaks PS-03.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| SPIKES S2, X2 | No change of decision: S2 (JVM, 55/55 SHA-256 after 1,306 kills) and X2 (WAL synchronous=FULL 0.53 ms p95) support the write → fdatasync → journal order and the 2 s checkpoint; S2 device part (power cut) gates R0 exit | SPIKES/SUMMARY.md |
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
