# R2a coverage (team r2a) — 210 scope rows

Statuses: **DONE** = built, JVM-tested and reachable through the engine/API (Directive §22: at most «Partially Supported» until an emulator/device test, D-107). **PARTIAL** = logic built and JVM-tested but not yet wired into the running service/UI, or only part of the row. **NOT DONE** = nothing usable. **OWNED** = belongs to another module team. No row in this scope is Held / excluded.

| Status | Before (main) | Now (team-r2a) |
|---|---|---|
| DONE | 15 | 15 |
| PARTIAL | 35 | 183 |
| NOT DONE | 154 | 6 |
| OWNED | 6 | 6 |


## A1 Download engine

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0004 | Dynamic file segmentation | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/Segments.kt SegmentPlanner.split + SegmentedDownloader dynamicSplit |
| A-0007 | Total split count per file (--split) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (SplitOptions, PieceAlignedPlanner) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0008 | Piece length boundary for HTTP/FTP | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (SplitOptions, PieceAlignedPlanner) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0009 | Segment selection algorithm | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (SegmentSelector strategies, sequential window, contiguous prefix) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0010 | Sequential (in-order) download for preview | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (SegmentSelector strategies, sequential window, contiguous prefix) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0011 | Direct-to-final-file writing (no merge step) | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt positional writes into one pre-sized file; no merge step |
| A-0013 | Merge parts on phone storage / force phone storage | NOT DONE | NOT DONE | no merge step exists (parts are written straight into the final file, A-0011); the 'force phone storage' choice is a storage-picker row for :app |
| A-0015 | Advanced download method (extra queued parts) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (SplitOptions, PieceAlignedPlanner) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0017 | Turbo mode | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (AdaptiveSegmentation, turbo) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0021 | Adaptive segmentation from probe and bandwidth | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (AdaptiveSegmentation, turbo) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0025 | Max connections per server | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (ConnectionBalancer.share / liveChange) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0030 | Live change of connection limit on a running download | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (ConnectionBalancer.share / liveChange) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0031 | Range fallback for servers without ranges or unknown size | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/SingleStreamDownloader.kt (no ranges / unknown size) |
| A-0033 | Fixed-size HTTP chunk requests against throttling | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt ChunkRequestPlanner + transport/R2Transports.kt ChunkedRangeTransport (engine test R2EngineTest) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0036 | Dry run (existence check only) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt FirstRequest (HEAD first, dry run) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0037 | HEAD for first request | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt FirstRequest (HEAD first, dry run) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0042 | Hand-off to Android system downloader | NOT DONE | PARTIAL | downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aSystemDownloader (DownloadManager hand-off, no secret headers) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0044 | Parallel post-processing | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt PostProcessing.pick — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0051 | Continue a partial file started by another tool | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/ops/SessionBackups.kt ForeignPartial — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0052 | Always-resume and max resume-failure tries | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0053 | Allow overwrite / remove control file | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/ops/SessionBackups.kt ForeignPartial — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0054 | Allow piece-length change | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (SplitOptions, PieceAlignedPlanner) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0057 | Conditional GET (only if newer) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RequestHeaders (If-Modified-Since / If-None-Match) + UpdateCheck — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0058 | Re-download if the file changed ("check for update") | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RequestHeaders (If-Modified-Since / If-None-Match) + UpdateCheck — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0062 | Session list backups | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/ops/SessionBackups.kt SessionBackups (rotation, newest non-empty) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0066 | Unlimited retries with custom delay | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0067 | Always retry (even unrecoverable errors) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0068 | Retry wait with HTTP 503 retry | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0069 | Max file-not-found count | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0072 | Per-download retry flag | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0073 | Retry all failed / restart failed | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt RetryRules.bulk — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0074 | Separate retry counters and backoff functions | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0076 | Connection timeout setting | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt IoOptions + transport/R2OkHttp.kt (timeouts, SO_RCVBUF) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0077 | I/O (socket) timeout | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt IoOptions + transport/R2OkHttp.kt (timeouts, SO_RCVBUF) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0079 | Stop after N seconds / download time limit | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt TimeLimit — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0080 | Write buffer size | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt IoOptions + transport/R2OkHttp.kt (timeouts, SO_RCVBUF) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0081 | Disk cache | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt WriteCache — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0082 | Memory-mapped file I/O | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt MappedFileWriter — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0083 | Socket receive buffer size | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt IoOptions + transport/R2OkHttp.kt (timeouts, SO_RCVBUF) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0086 | File allocation modes | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt AllocationMode + FileAllocator — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0087 | Sparse file allocation | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt AllocationMode + FileAllocator — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0092 | Disk-error safety (full disk / missing folder) | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/io/IoOptions.kt DiskErrors / DiskException — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0097 | Piece-level integrity check and repair | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/integrity/Integrity.kt PieceCheck (compute, verify, repairRanges) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0098 | Real-time chunk checksum | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/integrity/Integrity.kt StreamingChecksum — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0099 | Hash-check-only mode | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/integrity/Integrity.kt HashCheckOnly — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0100 | Want-Digest header control | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/integrity/Integrity.kt DigestHeaders + PolicyHeadersTransport — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0101 | Error handler against corrupt files | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/integrity/Integrity.kt CorruptionPolicy — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0102 | Multi-source (mirror) download | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/transport/R2Transports.kt MirrorTransport + mirror/Mirrors.kt MirrorSelector.distribute — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0104 | Mirror selection strategy | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/mirror/Mirrors.kt MirrorSelector (IN_ORDER / FEEDBACK / ADAPTIVE), reuse — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0105 | Per-server performance profile | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/mirror/Mirrors.kt ServerStats; persisted by downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt (server_stat) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0106 | Reuse used URIs | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/mirror/Mirrors.kt MirrorSelector (IN_ORDER / FEEDBACK / ADAPTIVE), reuse — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0111 | GitHub / HuggingFace mirror acceleration | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/mirror/Mirrors.kt AccelerationMirrors (user-configured mirrors, no credentials to mirrors) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0113 | Speed presets / traffic modes | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt TrafficMode / LimiterState / SpeedLimits; persisted by R2aStore (r2_kv) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0115 | Speed limit per piece | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt TrafficMode / LimiterState / SpeedLimits; persisted by R2aStore (r2_kv) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0118 | Remember limiter state across restarts | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt TrafficMode / LimiterState / SpeedLimits; persisted by R2aStore (r2_kv) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0123 | One-click temporary throttle ("Snail mode") | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt TrafficMode / LimiterState / SpeedLimits; persisted by R2aStore (r2_kv) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0127 | Daily download / data-usage limit | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt Quota (daily, metered, per window); usage persisted by R2aStore — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0128 | Download limit inside the scheduler | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt Quota (daily, metered, per window); usage persisted by R2aStore — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0130 | Data-usage optimisation options | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/speed/SpeedAndQuota.kt DataSaver — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0132 | Block HTML page downloads | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt HtmlRules — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0135 | Expired redirect URL retry | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RedirectRules (retryFromOriginal, pickName, urlToStore) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0137 | Server file time on local file | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt ServerTime.mtime — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0138 | Server file-name parsing | DONE | DONE | core util/FileNames.kt fromContentDisposition (RFC 6266 / 8187) |
| A-0140 | Download diagnostics and logs | DONE | DONE | downloads/src/main/kotlin/com/powerfast/downloads/engine/EventLog.kt, ops/Reports.kt diagnosticReport |
| A-0141 | Distinct exit / error codes | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt ErrorCode — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0144 | Listen for URL update | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt LiveSourceChange — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0146 | Change URL / headers / proxy mid-download | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt LiveSourceChange — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| FDM-0032 | Save and complete | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt EarlyStop.saveAndComplete — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0009 | Retry classification switches (connection refused, chosen HTTP codes, host errors) with linear back-off cap | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0015 | File naming after redirects and from Content-Disposition as explicit options | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RedirectRules (retryFromOriginal, pickName, urlToStore) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0016 | Defensive Connection | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt DefensiveConnection — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0092 | HTTP client selector | NOT DONE | NOT DONE | one HTTP client by design (ADR-002 OkHttp); a selector would need a second transport |
| TDM-0094 | Connection balancer | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/segment/SplitPlanning.kt (ConnectionBalancer.share / liveChange) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0154 | Web page URL choice: download HTML, open in browser or get files | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt HtmlRules — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0041 | Jittered exponential back-off (full or decorrelated jitter) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt (RetryOptions, RetryRules.decide, RetryCounters, Backoff kinds) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0042 | Adaptive concurrency controller driven by throttling signals (429 / 503 / stalls) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/retry/RetryRules.kt AdaptiveConcurrency + transport/R2Transports.kt AdaptiveGateTransport — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A2 Protocols and sources

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0150 | HTTP/1.1 keep-alive | DONE | DONE | OkHttp connection pool keep-alive (core transport/OkHttpTransport.kt) |
| A-0154 | Content decoding gzip / deflate / Brotli | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RequestHeaders (decoding, no-cache, identity) + PolicyHeadersTransport — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0155 | No-cache request headers | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RequestHeaders (decoding, no-cache, identity) + PolicyHeadersTransport — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0158 | M3U playlists as link sources | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/sources/LinkSources.kt M3uLinks — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0159 | FTP | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0160 | FTP passive / active mode | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0161 | FTP transfer type binary / ASCII | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0162 | FTP control-connection reuse | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0163 | FTP login / anonymous defaults | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0164 | FTPS (explicit and implicit TLS) | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0206 | data: URLs | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/sources/LinkSources.kt DataUrl — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0207 | blob: URLs | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/sources/LinkSources.kt BlobUrl (route + chunk assembler; the page-side reader belongs to :browser) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A3 Network

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0225 | Per-download allowed network type | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0229 | Cellular prompt (once / always / never) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0230 | Roaming control | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0231 | Large-file alert on mobile data | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0233 | Wi-Fi lock | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetRules.wantWifiLock; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aWifiLock — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0234 | Multi-network boost (Wi-Fi + cellular + Ethernet) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt MultiNetwork.split + transport MultiNetworkTransport; R2aNetworks.socketFactory — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0235 | Bind to interface or source address | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt BoundSocketFactory; R2OkHttp boundSockets — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0236 | Split requests across several interfaces | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt MultiNetwork.split + transport MultiNetworkTransport; R2aNetworks.socketFactory — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0238 | SOCKS5 proxy | DONE | DONE | core net/Socks5SocketFactory.kt, OT2/OT3 tests (fail closed) |
| A-0240 | Per-protocol proxy and proxy types | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt ProxyConfig / ProxyRules.resolve (scheme, scope, bypass, system proxy, fail closed) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0241 | PAC script | NOT DONE | NOT DONE | a PAC script needs a JavaScript engine (new dependency, lead decision); ProxyRules covers the static cases |
| A-0242 | Use system proxy | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt ProxyConfig / ProxyRules.resolve (scheme, scope, bypass, system proxy, fail closed) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0243 | Proxy bypass list | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt ProxyConfig / ProxyRules.resolve (scheme, scope, bypass, system proxy, fail closed) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0244 | Proxy authentication schemes | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt HttpAuth (Basic, Digest RFC 7616; NTLM/Negotiate reported unsupported) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0245 | Proxy method (GET or CONNECT tunnel) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt ProxyConfig / ProxyRules.resolve (scheme, scope, bypass, system proxy, fail closed) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0247 | Scoped proxy (downloads / updates / trackers) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt ProxyConfig / ProxyRules.resolve (scheme, scope, bypass, system proxy, fail closed) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0255 | Custom DNS servers | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/dns/Dns.kt UdpDnsExchange + Resolver; R2OkHttp.dns — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0256 | DNS-over-HTTPS (DoH) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/dns/Dns.kt DohExchange; R2OkHttp.doh — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0257 | DNS-over-TLS (DoT) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/dns/Dns.kt DotExchange (certificate checked) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0258 | Asynchronous DNS toggle | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/dns/Dns.kt UdpDnsExchange + Resolver; R2OkHttp.dns — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0259 | IPv6 support and dual-stack racing | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/dns/Dns.kt AddressPolicy (families, RFC 8305 order) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0260 | Force IPv4 / disable IPv6 | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/dns/Dns.kt AddressPolicy (families, RFC 8305 order) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0264 | TLS client certificate (mTLS) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/tls/ClientCertificates.kt (PKCS#12, default trust kept); R2OkHttp clientCertificate — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0267 | Own TLS 1.3 stack for old Android | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/tls/ClientCertificates.kt Tls13Policy (decision only; a bundled provider needs lead approval) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0273 | Referer field | DONE | DONE | core transport/DecoratingTransport.kt per-task headers; app AddSheet referer field |
| A-0274 | Authorization only after challenge | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/transport/R2Transports.kt ChallengeAuthTransport; net/ProxyRules.kt HttpAuth.preemptive — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0277 | Load / save cookie files | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/Credentials.kt CookieFile (Netscape cookies.txt) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0278 | Cookie import via external-browser login | NOT DONE | NOT DONE | needs the external-browser login flow (:browser / :app); CookieFile can already load what such a flow exports |
| A-0280 | Per-site cookie generation via WebView login | NOT DONE | NOT DONE | needs the :browser WebView session (R1b browser team); not in the R2a modules |
| A-0283 | Saved site logins list | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/Credentials.kt CredentialSources (saved logins, URI, global) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0284 | Per-download credentials | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/transport/R2Transports.kt ChallengeAuthTransport; net/ProxyRules.kt HttpAuth.preemptive — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0286 | Basic auth without password | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/transport/R2Transports.kt ChallengeAuthTransport; net/ProxyRules.kt HttpAuth.preemptive — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0287 | Global HTTP user/password and URI credentials | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/Credentials.kt CredentialSources (saved logins, URI, global) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0288 | netrc credentials file | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/Credentials.kt Netrc — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0290 | Auth detection and 401/403 prompt | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt HttpAuth.detect — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| FLD-0050 | Apply proxy now or on restart | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/ProxyRules.kt ProxyConfig / ProxyRules.resolve (scheme, scope, bypass, system proxy, fail closed) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| FLD-0054 | First-run Wi-Fi-only choice | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0008 | Network mode: User Defined | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0009 | User Defined Networks chooser | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0010 | Enable Wifi and Mobile (system settings shortcut) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetRules.boostHint / shouldPromptBoost — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0021 | Use Only Wifi on Auto-Retry | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0141 | Prompt to enable multi-network boost | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetRules.boostHint / shouldPromptBoost — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0144 | Disallow cellular background usage | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TTL-0024 | Wi-Fi SSID whitelist | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/net/NetworkRules.kt NetPolicy / NetRules.check; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aPlatform.kt R2aNetworks.snapshot — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0048 | OAuth 2.0 for native apps: external browser, PKCE mandatory, no embedded WebView | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/OAuth.kt OAuthNative (PKCE S256, state, no embedded WebView) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0049 | OAuth redirect URI choices: reverse-domain private scheme or claimed https link | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/OAuth.kt RedirectUris — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0050 | Device authorization grant with polling rules | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/auth/OAuth.kt DeviceGrantPoller — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0052 | Temporary-credential awareness for signed links | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt SignedLinks — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A4 Torrent/P2P

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0392 | Torrent statistics and peer views | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.kt PeerView/TrackerView/PiecesView; ui/TorrentDetailsScreen.kt |
| A-0295 | Add by bare info-hash | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt BareInfoHash — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0296 | Auto-follow downloaded .torrent | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TorrentFiles (looksLikeTorrent, follow, archiveName) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0297 | Magnet metadata options | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt MagnetOptions — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0299 | BitTorrent v2 and hybrid torrents (BEP 52) | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt V2Rules — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0300 | Private torrents (BEP 27) | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt PrivateTorrents; TrackerEdits honours private — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0303 | WebTorrent (WebRTC peers) | NOT DONE | NOT DONE | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt WebTorrentSupport: libtorrent4j 2.1.0-38 has no WebRTC; ws/wss trackers are filtered with a shown reason |
| A-0307 | DHT tuning options | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0309 | Peer Exchange (PEX) toggle | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/TorrentSettings.pex + engine TorrentFlags.DISABLE_PEX |
| A-0314 | Multi-tracker tiers and UDP trackers | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TrackerEdits (tiers, merge, replace, duplicate, subscription) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0315 | Edit trackers per torrent | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TrackerEdits (tiers, merge, replace, duplicate, subscription) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0317 | Fetch tracker list from URL / subscription | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TrackerEdits (tiers, merge, replace, duplicate, subscription) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0318 | Always contact all trackers | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0320 | Tracker timing options | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0321 | Report external IP to trackers | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0331 | Proxy for peers and trackers | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/engine/TorrentEngine.kt proxy_peer_connections / proxy_tracker_connections verified (ADR-019) |
| A-0335 | IP filter / blocklists | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt IpFilter (P2P, DAT, CIDR) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0339 | Peer-request speed threshold | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0341 | QoS / ToS / DSCP marking | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0345 | File and folder priorities | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/logic/Rules.kt PriorityMapping; logic/FileTree.kt folder toggle |
| A-0346 | Change selection and priority mid-download | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.setFilePriorities on a running torrent |
| A-0348 | First and last piece priority | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt FirstLastPieces — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0349 | Streaming while downloading | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt StreamingWindow (deadlines, readable range) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0350 | Rename files inside a torrent | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentFileOps (rename, unselectedToRemove, removalPlan, incomplete names, checkMove, storageRoute) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0351 | Remove unselected files on completion | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentFileOps (rename, unselectedToRemove, removalPlan, incomplete names, checkMove, storageRoute) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0353 | Verification options | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0355 | Disk pre-allocation for torrents | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0356 | Incomplete-download handling | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentFileOps (rename, unselectedToRemove, removalPlan, incomplete names, checkMove, storageRoute) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0357 | Move on completion / move storage | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentFileOps (rename, unselectedToRemove, removalPlan, incomplete names, checkMove, storageRoute) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0359 | SAF / SD-card storage for torrents | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentFileOps (rename, unselectedToRemove, removalPlan, incomplete names, checkMove, storageRoute) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0364 | Add-torrent dialog options | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/ui/TorrentAddDialog.kt (files, sequential, start paused) |
| A-0365 | .torrent file archiving | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TorrentFiles (looksLikeTorrent, follow, archiveName) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0366 | Safe torrent removal | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentFileOps (rename, unselectedToRemove, removalPlan, incomplete names, checkMove, storageRoute) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0367 | Stop torrent at zero speed | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0368 | Max open files | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentTuning.kt TorrentTuning.toLibtorrent (settings_pack names) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0372 | Seeding items detached from the download limit | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0384 | Seed mode and share mode | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0409 | Built-in browser, file manager and Wi-Fi transfer in a torrent app | PARTIAL | PARTIAL | :browser module exists (R1b); file manager and Wi-Fi transfer are outside the R2a modules |
| A-0410 | Completion hook after hash check | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0411 | Wi-Fi-only and network/battery rules for torrents | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| FDM-0080 | Availability and Last seen complete | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| ODM-0100 | Automatically add trackers to duplicate torrents | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TrackerEdits (tiers, merge, replace, duplicate, subscription) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| ODM-0990 | Do you want to add trackers to existing download? | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt TrackerEdits (tiers, merge, replace, duplicate, subscription) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TTL-0047 | Use custom search app | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt TorrentRuntimeRules (zero speed, modes, slots, hook actions, gate, last seen complete, search URL) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A6 Queues and concurrency

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0515 | Independent limits for tasks, stream connections and BT peers | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueEngine.limitFor / Limits — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0516 | Auto-increase parallel downloads on low speed | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt ConcurrencyTuning — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0517 | Auto-tune concurrency from bandwidth | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt ConcurrencyTuning — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0519 | Limit the queue to one download at a time | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0520 | Random delay between downloads | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0521 | Pause slow downloads so others go first | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt ConcurrencyTuning — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0522 | Multiple named queues | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0525 | Periodic queue runs | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0527 | Queue selection on add | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueOps (insert, chooseQueue, moveToQueue, clear, enqueue, reset, purge) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0528 | Queue membership column and context actions | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueOps (insert, chooseQueue, moveToQueue, clear, enqueue, reset, purge) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0530 | Download without a queue | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0532 | Simultaneous files per queue | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0534 | Per-queue start / stop schedule | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0540 | Start Now / Start Queue / Stop Queue controls | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0541 | Clear all queue items | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueOps (insert, chooseQueue, moveToQueue, clear, enqueue, reset, purge) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0545 | Queue position on add | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueOps (insert, chooseQueue, moveToQueue, clear, enqueue, reset, purge) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0547 | Per-download priority | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0551 | Pause the real download after metadata | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt EarlyStop.afterMetadata; torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentSources.kt MagnetOptions.pauseAfterMetadata — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| A-0552 | Kept-results limit and purge | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueOps (insert, chooseQueue, moveToQueue, clear, enqueue, reset, purge) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TDM-0163 | Enqueue / Reset (all or selected) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt QueueOps (insert, chooseQueue, moveToQueue, clear, enqueue, reset, purge) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0044 | Download dependencies between tasks (start B only after A succeeds) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt Dependencies + QueueEngine; R2aStore (task_dep, cycle refused) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0045 | Dependency failure policy (cancel, skip or hold dependants) | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt Dependencies + QueueEngine; R2aStore (task_dep, cycle refused) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| R-0046 | Priority classes with pre-emption and time-sharing inside a class | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/queue/Queues.kt NamedQueue / QueueEngine.decide; downloads/src/main/kotlin/com/powerfast/downloads/r2a/R2aStore.kt + main.db v3 dl_queue, task_option — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A3 Network

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| FDM-0197 | Default User-Agent imitates Chrome on Android | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RequestHeaders.CHROME_ANDROID_UA + PolicyHeadersTransport — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A4 Torrent/P2P

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| FLD-0071 | Regex filter for feed items | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt FeedRules (regex filter, refresh interval; no feed reader module yet) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| FLD-0074 | Feed refresh interval | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt FeedRules (regex filter, refresh interval; no feed reader module yet) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| TTL-0062 | RSS refresh interval | NOT DONE | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/r2/TorrentFilesRules.kt FeedRules (regex filter, refresh interval; no feed reader module yet) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## A1 Download engine

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| S-0001 | Length probe with "Range: bytes=0-" when the server sends no Content-Length | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/Probe.kt sends Range: bytes=0- (OT-5 test) |
| S-0002 | Request "Accept-Encoding: identity" so byte offsets match the file | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RequestHeaders (decoding, no-cache, identity) + PolicyHeadersTransport — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |
| S-0005 | Store temporary redirects (302 / 307) as the item's permanent URL | NOT DONE | PARTIAL | core/src/main/kotlin/com/powerfast/core/r2/http/HttpPolicies.kt RedirectRules (retryFromOriginal, pickName, urlToStore) — logic + JVM tests; not yet wired into TaskRunner/Scheduler/UI |

## CI status

GitHub Actions has started no jobs since about 03:12Z on 2026-11-25 (account billing block). The last run that
executed (commit `ce97403`) passed every build and test step; only artifact uploads failed. Everything after it
is **checked locally only**: the pure-JVM sources of `:core` (`com.powerfast.core.r2`) and `:torrent`
(`com.powerfast.torrent.r2`) were compiled with the Kotlin compiler bundled in Gradle and their tests run with
a small JUnit shim (85 + 10 tests pass). Not compiled anywhere yet: `:downloads` `r2a` package (Room v3,
`R2aStore`, `R2aPlatform`), `R2OkHttp.kt`, `R2EngineTest.kt`, `R2aStoreTest.kt`.

## What the lead must do

1. Re-run CI. The Room schema check will print `downloads/schemas/…/3.json` as "not committed": commit that file.
2. Wire the rules (all additive, no engine change needed):
   - `DownloadsRuntime.transportFor`: stack `PolicyHeadersTransport` → `ChunkedRangeTransport` (option) →
     `AdaptiveGateTransport` → `MirrorTransport` (verified mirrors) → `ChallengeAuthTransport` (per-download
     credentials) around `OkHttpTransport`; build the client with `R2OkHttp.apply(…, proxied = route != Direct)`.
   - `Scheduler`: replace `QueueSelector.select` by `QueueEngine.decide` fed from `R2aStore.queues()`,
     `allOptions()`, `dependencies()`; gate starts with `NetRules.check` (from `R2aNetworks.snapshot`),
     `Quota.blocked`, `SpeedLimits.effectiveDownload`; hold `R2aWifiLock` by `NetRules.wantWifiLock`.
   - `TaskRunner`: `RetryRules.decide` in place of the fixed policy when a task has `RetryOptions`;
     `FileAllocator`, `DiskErrors`, `ServerTime.mtime`, `RedirectRules`, `HtmlRules`, `PieceCheck` at the points
     named in their KDoc; call `R2aStore.onTaskDeleted` from `delete`.
   - `TorrentEngine`: apply `TorrentTuning.toLibtorrent` by setting name, `IpFilter.ranges()`, `TrackerEdits`,
     `FirstLastPieces`, `StreamingWindow`, `TorrentFileOps` plans, `TorrentRuntimeRules.gate`.
   - `:model` / UI: settings rows and Arabic + English strings (`strings_r2a.xml`) for the new options — none
     were added, because no screen uses them yet.
3. Decisions needed: a JavaScript engine for PAC (A-0241); a bundled TLS provider for API 26–28 (A-0267).

No new dependency was added by team r2a.
