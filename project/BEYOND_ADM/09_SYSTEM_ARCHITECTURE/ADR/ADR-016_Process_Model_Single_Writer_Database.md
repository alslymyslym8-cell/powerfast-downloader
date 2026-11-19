# ADR-016 — Process model: engine in the main process; browser, media, sandbox separate; single database writer

Phase 9 · Owner AR, Team K · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, pending S17
Inputs: BP §3.4; T7 §1.4; BC V16; T6 line 23. Limits: memory of each process not measured; Android 17 memory-limiter thresholds not known.

**ملخص عربي.** المحرك والواجهة وقاعدة البيانات في العملية الرئيسية، لأن قاعدة البيانات يجب أن يكون لها كاتب واحد. المتصفح ومعالجة الوسائط وصندوق الإضافات في عمليات منفصلة، لأن انهيارها أو استهلاكها للذاكرة يجب ألا يقتل التنزيلات.

## Context

- Android 17's memory limiter kills outlier processes (BC V16); a process hosting browser + torrent + Python + FFmpeg is at risk (T7 §1.4).
- A crash in the browser should not kill downloads (BP §3.4).

## Options

| Option | For | Against |
|---|---|---|
| A. Everything in one process | Simplest; no IPC | One crash or memory spike kills all downloads |
| **B. Main process (UI, engine, DB, torrent); `:browser`, `:media`, `:sandbox` separate; pack in its own APK** | Crash and memory containment; DB single writer; no IPC on the download hot path | Some IPC; each process has base memory cost |
| C. Engine in its own `:engine` process, UI separate | UI crashes do not stop downloads | Every progress update crosses IPC; two writers or a DB service; more complexity |

## Decision

Option B. Only the main process opens the main database. `:browser` owns its own database. Other processes send typed, size-limited messages through bound services. Torrent stays in the main process for now because it shares the rate limiter and journal; if S17 shows the main process becomes an outlier with large torrent sessions, torrent moves to its own process (pre-planned split).

## Consequences

- Progress updates for UI come from in-process flows, not IPC.
- Process-level memory budgets in PEP §3.

## Risks

| Risk | Mitigation |
|---|---|
| Main process still killed under memory pressure | Buffer caps; torrent split option; S17 |
| IPC message floods from `:browser` | Rate limit discoveries; coalesce |

## Evidence

BP §3.4; T7 §1.4; BC V16.

## Revisit when

S17 result (pass: no `MemoryLimiter` kill in one hour of stress on a 4 GB device).

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |
