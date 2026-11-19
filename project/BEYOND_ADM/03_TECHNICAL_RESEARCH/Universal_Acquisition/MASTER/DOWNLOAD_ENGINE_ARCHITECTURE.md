# Download Engine Architecture — multiple acquisition engines behind one manager

| Field | Value |
|---|---|
| Directive | §9.1–§9.3, §4.4–§4.5, §11.5, §19.2, §19.7, §20.3 item 30, §24 items 4, 12, 13; AR-02 (cloud), AR-04 (benchmarking), AR-08 (import/export), AR-10 (backup and recovery) |
| Decision | D-101 (R1a engine), D-105 (c)/(d): protocols and cloud adapters R2–R4 through the backlog |
| Builds on | `System_Architecture.md` §4 (engine-core, protocol-*, net, scheduler, data), §7 (task state machine), §8.2 (segmented HTTP with resume; response classification order), §8.5 (scheduled start); ADR-002 (OkHttp 5 + own segmentation), ADR-003 (HTTP/1.1 per segment), ADR-004 (journal), ADR-005 (hosts), ADR-006 (storage), ADR-017 (rate limiter), ADR-019 (proxy); `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md`, `Benchmark_Method.md`; `Reliability_Recovery_Specification.md` |
| Code | `:core` and `:downloads` on `r1a-engine` (CI run 44461519636, 5d321ad) and `main`/`r1a` (559d8d7), all green |
| Registries | `MASTER_PROTOCOL_REGISTRY.csv` (100), `MASTER_ADAPTER_REGISTRY.csv` (25 download engines) |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED |

**ملخص عربي.** مدير تنزيل واحد يقود عدة محركات مستقلة عبر واجهة `Transport` في نواة Kotlin نقية: محرك HTTP المجزّأ (مُنفّذ ومختبر JVM)، والمحرك أحادي الاتصال للخوادم التي لا تدعم Range، ومحرك مقاطع البث، ومحرك التورنت، ثم FTP وSFTP وSMB وWebDAV وMetalink وIPFS وNNTP والمحوّلات السحابية في إصدارات لاحقة. كل المحركات تشترك في طابور واحد ومحدّد سرعة واحد وسجل بايتات واحد وسجل تقدّم يتحمّل القتل المفاجئ، وكلها تأخذ مسارها من محلّل البروكسي وترفض الاتصال المباشر إذا تعذّر البروكسي.

## 1. Engines (from `MASTER_ADAPTER_REGISTRY.csv`, engine_type = Download engine)

| Engine | Protocols | Release | State |
|---|---|---|---|
| Segmented HTTP(S) | HTTP/1.1, HTTPS, HTTP/2 origins (pool per segment) | R1a | *implemented*, JVM-tested: byte-exact under faults, kill-resume, journal, HTTP/2 policy, proxy fail-closed, watchdogs, back-off, rate limit, checksums, captive-portal guard |
| Single-stream HTTP | servers without Range | R1a | *implemented*, JVM-tested |
| HLS/DASH segment engine | HLS, DASH (CMAF, byte ranges) | R1b | *implemented*, JVM-tested on `r1b-streams` (STREAMING_ENGINE_ARCHITECTURE.md) |
| Torrent session | BitTorrent v1/v2/hybrid | R1b | logic JVM-tested, transfer untested (TORRENT_ENGINE_ARCHITECTURE.md) |
| FTP/FTPS (Commons Net, Apache-2.0), SFTP/SCP (sshj, Apache-2.0) | FTP, FTPS, SFTP, SCP | R2a | design |
| Metalink / multi-source / mirrors | Metalink v3/v4, RFC 6249 | R2a–R3 | design (X6 spike: demote a mirror at once on 429/503) |
| SMB (smbj Apache-2.0 / jcifs-ng LGPL-2.1), WebDAV (sardine-android Apache-2.0) | SMB2/3, WebDAV(S) | R3 | design |
| Live recording, Icecast recorder | live HLS/DASH, ICY | R2a / R3 | design |
| IPFS gateway (+ CAR verification), NNTP/NZB, cloud adapters (Google Drive, OneDrive, Dropbox, pCloud, MEGA, S3-compatible, WebDAV-compatible) | — | R3–R4 | design; official APIs and the user's own authorisation only (AR-02) |
| RTSP/ONVIF, RTMP/SRT/RIST recorders | real-time | R4 | design; recording workflow, not file download (§4.5) |
| NFS, AFP, rsync, TFTP | — | R3 / Unscheduled | §23 answers in UNSUPPORTED_CAPABILITIES_REPORT.md where no library is usable |

## 2. Shared core (SA §4 module 2; DR1–DR11)

One task state machine persisted at every transition (SA §7: QUEUED … COMPLETED/FAILED/CANCELLED with reason codes); one queue and scheduler for all engines (X-2); dynamic segment scheduler with the ADR-003 split rule; response classification before validator logic (SA §8.2 table: transport error → captive portal → wrong range → length change → 200 on If-Range → 416 → 429/503 with Retry-After → 401/403/410 → accept); journal "write → fdatasync → commit" every ~2 s (ADR-004); block ledger and byte ledger in the same transaction; hierarchical rate limiter with 0.1 s burst per node (ADR-017); retry budget = count **and** minimum persistence time; stall watchdog by speed floor (AD16); every connection's route from `ProxyResolver`, fail closed (ADR-019).

## 3. §9 capabilities and where they stand

| §9 item | Where | State |
|---|---|---|
| Multi-connection, Range, resumable, interrupted recovery, automatic retries, exponential back-off, timeouts | engine-core + protocol-http | JVM-tested (EngineTest, KillResumeTest, ReviewFixesTest, OT-1…OT-6, LogicTest) |
| Per-download and global limits | ADR-017 limiter | JVM-tested (rateLimiterHoldsTheRate) |
| Scheduling, queue, priority, batch, clipboard, import/export, history, background, network-aware, Wi-Fi/mobile rules, destination | scheduler, capture, data, storage | R1a/R2a feature rows (FR-006, FR-031, FR-073…FR-085, FR-244); queue FIFO JVM-tested |
| Multi-source, mirrors, checksums (MD5, SHA-256, SHA-512), integrity, duplicates, name conflicts, categorisation, metadata preservation, diagnostics, failed-download recovery, storage quota | engine-core, pipeline | checksums JVM-tested (Checksums.kt: MD5, SHA-1, SHA-256, SHA-512); duplicate names JVM-tested; rest designed (proposed S-0150 metadata preservation) |
| §9.3 interruption, network switching, background limits, battery, low storage, rate limits, 403/404/416/429/5xx, Retry-After, expiring signed URLs, session expiry | SA §8.2 classification; ADR-005; ADR-006 free-space pause | partly JVM-tested (503 retried, 404 not); session expiry proposed S-0151; "never claim resume of an expired URL" = NFR-REL-04, X-4 |

## 4. Benchmarking (AR-04; proposed S-0165, TC-01230)

Method from `Download_Engines/Benchmark_Method.md` and Research_Standards §9c: a stated server profile (per-connection cap, latency, loss), device and network; measured throughput, concurrent connections actually opened (packet capture, OT-1 method), CPU and RAM (process stats), battery (energy per GB, NFR-BAT-01), recovery reliability (kills per GB, bytes re-fetched per kill), network efficiency (bytes on wire vs file size, NFR-DATA-04). No comparative claim without both sides measured on the same device and server.

## 5. Import/export and backup (AR-08, AR-10)

Import: text link lists, `.torrent`, supported manifests, Metalink, aria2 input files and other documented formats (proposed S-0169); export of lists and unfinished downloads (A-0497). Backup and recovery of queues, settings, metadata and resumable state across termination, upgrade and restart: C-0345, C-0366, A-0061 (R1a, FR-258/FR-348) plus TC-01231.

## 6. Tests

JVM: 65 + 5 functions on `r1a-engine`. Functional, existing: TC-00001… (FR-001 family). Proposed: TC-01163…TC-01172 (§19.2 protocols), TC-01219…TC-01229 (§19.7 stress and regression), TC-01230 (benchmark), TC-01231 (backup/upgrade).
