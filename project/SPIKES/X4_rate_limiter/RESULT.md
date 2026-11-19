# X4 — Hierarchical token bucket accuracy / دقة محدِّد السرعة الهرمي

Phase: pre-Phase-11 throwaway spike (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: build_plan.md §3.9 point 13 (hierarchical token bucket: global → per network → per queue → per download → per connection) · Limits: **measured on a server workspace (localhost, JDK HttpClient), not an Android phone.** Three levels were tested (global, download, connection), not five. One run of 20 s per burst setting.

**ملخص عربي:** طبّقنا token bucket هرمياً على قراءات HTTP حقيقية من خادم محلي: سقف عام 40 MB/s، وتنزيل D1 بسقف 25، وتنزيل D2 بسقف 10، وتنزيل D3 بأربعة اتصالات سقف كل منها 3. السقف العام تحقق بدقة 40.00 ± 0.02 MB/s. وتوزيع الحصص طابق «العدالة القصوى-الدنيا» (D2=9.7، D3=12.0، D1=18.3). لكن مع رصيد burst قدره ثانية واحدة، تجاوز D1 سقفه بنسبة 9% بعد توقف D2. الحل: burst صغير (100 ms) لكل عقدة.

## Question
Does a simple hierarchical token bucket (one lock, a transfer must take tokens from its leaf and every ancestor) hold the configured caps on real transfers, redistribute unused budget, and stay within caps when a download stops?
Criterion (own): aggregate within ±2% of the global cap when saturated; each capped node within +2% of its cap.

## Setup
2 vCPU VM, OpenJDK 21.0.13, `X4_rate_limiter/src/HtbTest.java`, local unthrottled FaultServer. Tree: global 40 MB/s → D1 (cap 25 MB/s, 4 connections), D2 (cap 10 MB/s, 4 connections, stops at t = 10 s), D3 (no download cap, 4 connections each capped at 3 MB/s). 16 KiB reads, each preceded by a token take. Burst = 0.1 s or 1.0 s of the node's rate. 1-second sampling for 20 s. Byte counters in MB = 10^6 bytes.

## Raw numbers
`htb_per_second.csv` (40 rows: 2 runs × 20 s).

| Burst | Phase | D1 MB/s | D2 MB/s | D3 MB/s | Total MB/s |
|---|---|---|---|---|---|
| 0.1 s | D2 active (s 2–10) | 18.31 ± 0.85 | 9.70 ± 0.86 | 11.99 ± 0.16 | 40.00 ± 0.02 |
| 0.1 s | D2 stopped (s 12–20) | 24.95 ± 0.15 | 0 | 11.98 ± 0.07 | 36.93 ± 0.22 |
| 1.0 s | D2 active (s 2–10) | 18.26 ± 0.70 | 9.74 ± 0.74 | 12.00 ± 0.14 | 40.00 ± 0.02 |
| 1.0 s | D2 stopped (s 12–20) | 27.35 ± 1.22 | 0 | 12.00 ± 0.12 | 39.35 ± 1.24 |

(± = population standard deviation of the per-second samples.) Max-min fair share for this tree, computed by hand, is D2 = 10, D3 = 12, D1 = 18 while D2 is active, and D1 = 25, D3 = 12 after it stops.

## Verdict
**PASS with burst 0.1 s; FAIL with burst 1.0 s** against the own criterion. The global cap held at 40.00 MB/s. The shares matched max-min fairness. With a 1 s burst, D1 ran at 27.35 MB/s for 8 seconds after D2 stopped, 9.4% over its 25 MB/s cap.

## What it means for the architecture
1. The planned hierarchical bucket is accurate enough with a small burst (≈100 ms of rate per node). Keep the burst per node, not global. A large bucket lets a starved download "save up" and then exceed its own cap.
2. One lock over the tree was enough for 12 connections on 2 vCPUs. Lock contention at 8 downloads × 8 segments on a phone is unmeasured.
3. The limiter acts on reads, so TCP receive buffers still absorb bursts at the socket level. Phone-side accuracy against a real network (and torrent traffic sharing the budget via libtorrent settings) remains a device test.
