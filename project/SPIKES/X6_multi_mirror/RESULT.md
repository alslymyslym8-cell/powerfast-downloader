# X6 — Multi-mirror segment scheduling / توزيع المقاطع على المرايا

Phase: pre-Phase-11 throwaway spike (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: build_plan.md §3.9 point 14 (several URLs per file, Metalink, spread segments across mirrors, demote failing mirrors) · Limits: **measured on a server workspace (three local servers on localhost), not an Android phone or real mirrors.** All mirrors serve identical bytes with the same ETag. Real mirrors usually have different ETags, so per-mirror validators and Metalink piece hashes were NOT tested. No Metalink parsing was done.

**ملخص عربي:** ثلاث مرايا محلية: A بطيئة (1 MB/s لكل اتصال) ومدرجة أولاً، و C متقلبة (50% ردود 503 وقطع متكرر)، و B سريعة (4 MB/s). ملف 64 MiB بستة اتصالات. استخدام المرآة الأولى فقط: 12.82 ثانية (وسيط). التناوب الدائري: 6.89 ثانية. الجدولة التكيفية (قياس سرعة كل مرآة وخفض رتبة الفاشلة): 6.29 ثانية، ونقلت 67% من البايتات عبر B و 8% فقط عبر C. كل الملفات مطابقة. الخلاصة: تعدد المرايا مفيد جداً، والتكيّف أفضل قليلاً من التناوب. ودالة التقييم يجب أن تعرف هل الحد لكل اتصال أم لكل مرآة.

## Question
With one slow mirror listed first, one flaky mirror and one fast mirror, how much do round-robin and adaptive mirror choice gain over "use the first URL", and does demotion keep traffic away from the flaky mirror?
Criterion (own): adaptive no slower than round-robin, and every file byte-identical.

## Setup
2 vCPU VM, OpenJDK 21.0.13, `_rig/src/Seg.java` with `mirrors=` and `mirrorPolicy=first|rr|adaptive` (compiled after the S2/S16 runs). Mirrors: A = FaultServer :18160, 1 MB/s per connection; C = :18162, 3 MB/s per connection, 50% 503 + 20% drop per MiB; B = :18161, 4 MB/s per connection. Order given to the engine: A, C, B. Adaptive policy: score = measured throughput (EWMA, updated per MiB) ÷ (connections in use + 1); unknown mirrors are tried first; 2 consecutive failures demote a mirror for 10 s; on 429/503 it moves to another mirror at once instead of waiting `Retry-After`. 64 MiB file, dynamic segmentation, 6 connections, 3 repetitions, plus one extra run per policy to record the byte split.

## Raw numbers
`mirror_runs.csv` (9 rows), `mirror_bytes_split.txt` (3 rows).

| Policy | Completion s (rep 1 / 2 / 3) | Median | Bytes via A / C / B (extra run) |
|---|---|---|---|
| first URL only | 12.877 / 12.793 / 12.824 | 12.824 | 100% / 0% / 0% |
| round-robin | 7.409 / 6.821 / 6.890 | 6.890 | 32% / 21% / 47% |
| adaptive | 6.338 / 5.942 / 6.290 | 6.290 | 25% / 8% / 67% |

All 12 runs: SHA-256 MATCH.

## Verdict
**PASS** against the own criterion: adaptive median 6.29 s vs round-robin 6.89 s (−8.7%) and first-only 12.82 s (−51%). Demotion cut the flaky mirror's share from 21% to 8%. Ideal for this setup (all 6 connections on B) is about 2.8 s plus latency. The scoring formula assumes a mirror's capacity is shared between its connections, which is false when the limit is per connection, as here. The adaptive policy is therefore still far from ideal.

## What it means for the architecture
1. Multi-source downloads (§3.9 point 14) can halve completion time even with naive round-robin, as long as the engine verifies bytes, because mirrors can disagree.
2. The scheduler needs to learn whether a mirror limits per connection or per host. A simple approach: compare throughput with 1 and 2 connections on the mirror before stacking more.
3. On 429/503, switching mirrors at once is better than obeying `Retry-After` on the same mirror. `Retry-After` should still be honoured for that mirror (it was, via the 10 s demotion).
4. Before a product version: per-mirror ETag/Last-Modified, Metalink piece hashes to blame a mirror that serves bad bytes, and a test where one mirror serves different content.
