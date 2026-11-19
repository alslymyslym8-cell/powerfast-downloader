# Spikes summary — 2026-11-18 (throwaway, JVM only; decision D-076)

All numbers were measured on the server workspace (Linux VM, 2 vCPU Xeon 2.10 GHz, 8 GB RAM, ext4, OpenJDK 21.0.13, localhost). None were measured on an Android phone. OkHttp could not be fetched (Maven Central refused by the proxy), so the JDK HTTP clients were used. Details and raw data: each folder's RESULT.md and CSV.

| Spike | Question | Verdict | Key measured result |
|---|---|---|---|
| S2 | Does resume stay byte-correct after random process kills? | INCONCLUSIVE (partial PASS) | 1,306 `kill -9` across 55 downloads (1 MiB–2 GiB): 55 of 55 SHA-256 identical, including 7 with mid-transfer content change. Checkpoint every 2 s: no measurable cost. Re-download per kill: median 0.80 s, p90 1.80 s. Planted bugs were caught (journal-ahead corrupted 6 of 7; no If-Range corrupted 1 of 2). Real power cuts not possible on a VM |
| S16 | Dynamic vs fixed segmentation; HTTP/1.1 vs HTTP/2; SOCKS5 | INCONCLUSIVE | Dynamic splitting 7.15 s vs fixed 26.44 s at 8 connections when connection speeds differ; 1.2–6.5% slower when they are equal. HTTP/2 shared client put 4 segments on 1 TCP connection (3.85 MB/s) vs HTTP/1.1 4 connections (15.09 MB/s). JDK HttpClient silently ignored the SOCKS proxy (IP leak); HttpURLConnection with SOCKS5 auth worked |
| X2 | Journal write cost | PASS | SQLite WAL synchronous=FULL: 0.53 ms p95, 12.3 KB per checkpoint (8 downloads × 32 segments); rollback journal 1.47 ms, 32.8 KB |
| X3 | Pre-allocation and sparse files (ext4 stand-in for S1/S19) | INCONCLUSIVE for phones | 4 GiB sparse 0.001 s; fallocate 0.009 s; zero-fill 6.195 s; 32 writers: up to 65 extents sparse vs 18 fallocated |
| X4 | Hierarchical rate limiter | PASS at 0.1 s burst, FAIL at 1 s burst | Global cap held 40.00 ± 0.02 MB/s, max-min fair; with 1 s burst one download ran 9.4% over its cap |
| X5 | Captive-portal detection (HTML 200) | PASS | 22 injected login pages over 10 downloads, 10 of 10 files intact |
| X6 | Multi-mirror scheduling | PASS (own criterion) | 64 MiB, slow mirror first: first-only 12.82 s, round-robin 6.89 s, adaptive 6.29 s |

## Defects the spikes exposed (design must prevent them)
1. A thread interrupt closes a shared Java FileChannel for every thread.
2. Endless retries when the file length changes and the server ignores If-Range.
3. Slow-loris (1 byte every 2 s) defeats a silence-only watchdog: a minimum-speed watchdog is needed.
4. The JDK client has no body read timeout.
5. A size probe that buffers the whole body is dangerous when a server ignores Range.
6. Without If-Range, two versions of a file mix silently.
7. A proxy setting can be silently bypassed by the HTTP stack (IP leak).

## Proposals for the plan
- Keep the write → fdatasync → journal order and a 2 s checkpoint cadence; SQLite WAL.
- HTTP/1.1, or one connection pool per segment, for segmented downloads; dynamic splitting with a rule for equal-speed links.
- Add a proxy-leak test that counts connections at the proxy for every transport.
- Keep rate-limiter bursts small per node (about 0.1 s).
- Check for captive-portal HTML before ETag logic.

## Still needs a phone
See `DEVICE_SPIKE_REQUESTS.md` (S1, the power-cut part of S2, S3–S13, S15, S16 with OkHttp on a device, S17–S20).
