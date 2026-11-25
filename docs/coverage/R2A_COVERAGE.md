# R2a coverage (team r2a) — 210 scope rows

Statuses: **DONE** = built, JVM-tested and reachable through the engine/API (Directive §22: at most «Partially Supported» until an emulator/device test, D-107). **PARTIAL** = logic built and JVM-tested but not yet wired into the running service/UI, or only part of the row. **NOT DONE** = nothing usable. **OWNED** = belongs to another module team. No row in this scope is Held / excluded.

| Status | Before (main) | Now (team-r2a) |
|---|---|---|
| DONE | 15 | 15 |
| PARTIAL | 35 | 35 |
| NOT DONE | 154 | 154 |
| OWNED | 6 | 6 |


## A1 Download engine

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0004 | Dynamic file segmentation | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/Segments.kt SegmentPlanner.split + SegmentedDownloader dynamicSplit |
| A-0007 | Total split count per file (--split) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0008 | Piece length boundary for HTTP/FTP | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0009 | Segment selection algorithm | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0010 | Sequential (in-order) download for preview | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0011 | Direct-to-final-file writing (no merge step) | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt positional writes into one pre-sized file; no merge step |
| A-0013 | Merge parts on phone storage / force phone storage | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0015 | Advanced download method (extra queued parts) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0017 | Turbo mode | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0021 | Adaptive segmentation from probe and bandwidth | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0025 | Max connections per server | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/Rules.kt HostLimits.connectionsFor (per-host rule only; no global per-server option) |
| A-0030 | Live change of connection limit on a running download | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0031 | Range fallback for servers without ranges or unknown size | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/SingleStreamDownloader.kt (no ranges / unknown size) |
| A-0033 | Fixed-size HTTP chunk requests against throttling | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0036 | Dry run (existence check only) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0037 | HEAD for first request | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0042 | Hand-off to Android system downloader | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0044 | Parallel post-processing | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0051 | Continue a partial file started by another tool | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0052 | Always-resume and max resume-failure tries | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/VerifiedResume.kt, RetryPolicy.kt (no always-resume / max-resume-failure option) |
| A-0053 | Allow overwrite / remove control file | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0054 | Allow piece-length change | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0057 | Conditional GET (only if newer) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0058 | Re-download if the file changed ("check for update") | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0062 | Session list backups | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0066 | Unlimited retries with custom delay | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0067 | Always retry (even unrecoverable errors) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0068 | Retry wait with HTTP 503 retry | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/Probe.kt retryAfterMs; RetryPolicy.delayMs honours Retry-After (no retry-wait option) |
| A-0069 | Max file-not-found count | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0072 | Per-download retry flag | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0073 | Retry all failed / restart failed | PARTIAL | PARTIAL | model DownloadsApi.retry(id) only; no retry-all |
| A-0074 | Separate retry counters and backoff functions | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/RetryPolicy.kt task level + DownloadConfig.maxRetriesPerSegment (one back-off function) |
| A-0076 | Connection timeout setting | PARTIAL | PARTIAL | core transport/OkHttpTransport.kt connectTimeoutMs fixed 15 s; no setting |
| A-0077 | I/O (socket) timeout | PARTIAL | PARTIAL | core transport/OkHttpTransport.kt readTimeoutMs fixed 30 s; no setting |
| A-0079 | Stop after N seconds / download time limit | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0080 | Write buffer size | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt DownloadConfig.bufferSize (no setting) |
| A-0081 | Disk cache | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0082 | Memory-mapped file I/O | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0083 | Socket receive buffer size | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0086 | File allocation modes | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0087 | Sparse file allocation | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt DownloadConfig.presize (sparse set-length only) |
| A-0092 | Disk-error safety (full disk / missing folder) | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/Rules.kt SpaceRule + FailureKind.NO_SPACE / STORAGE_DENIED (no missing-folder handling) |
| A-0097 | Piece-level integrity check and repair | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt block ledger verifyLedger (CRC32 re-check on resume, no repair by hash list) |
| A-0098 | Real-time chunk checksum | PARTIAL | PARTIAL | core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt newLedgerBlocks (CRC per block at checkpoint) |
| A-0099 | Hash-check-only mode | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0100 | Want-Digest header control | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0101 | Error handler against corrupt files | PARTIAL | PARTIAL | model FailureKind.CHECKSUM_MISMATCH; downloads/src/main/kotlin/com/powerfast/downloads/engine/TaskRunner.kt |
| A-0102 | Multi-source (mirror) download | PARTIAL | PARTIAL | downloads/src/main/kotlin/com/powerfast/downloads/engine/Sources.kt mirror fail-over (one source at a time) |
| A-0104 | Mirror selection strategy | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0105 | Per-server performance profile | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0106 | Reuse used URIs | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0111 | GitHub / HuggingFace mirror acceleration | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0113 | Speed presets / traffic modes | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0115 | Speed limit per piece | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0118 | Remember limiter state across restarts | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0123 | One-click temporary throttle ("Snail mode") | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0127 | Daily download / data-usage limit | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0128 | Download limit inside the scheduler | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0130 | Data-usage optimisation options | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0132 | Block HTML page downloads | PARTIAL | PARTIAL | downloads/src/main/kotlin/com/powerfast/downloads/engine/Discovery.kt htmlInsteadOfFile -> portal wait (no user option) |
| A-0135 | Expired redirect URL retry | PARTIAL | PARTIAL | downloads/src/main/kotlin/com/powerfast/downloads/engine/TaskRunner.kt LINK_EXPIRED + DownloadsApi.refreshLink (manual) |
| A-0137 | Server file time on local file | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0138 | Server file-name parsing | DONE | DONE | core util/FileNames.kt fromContentDisposition (RFC 6266 / 8187) |
| A-0140 | Download diagnostics and logs | DONE | DONE | downloads/src/main/kotlin/com/powerfast/downloads/engine/EventLog.kt, ops/Reports.kt diagnosticReport |
| A-0141 | Distinct exit / error codes | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0144 | Listen for URL update | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0146 | Change URL / headers / proxy mid-download | PARTIAL | PARTIAL | model DownloadsApi.refreshLink (URL + headers); proxy cannot change mid-download |
| FDM-0032 | Save and complete | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0009 | Retry classification switches (connection refused, chosen HTTP codes, host errors) with linear back-off cap | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0015 | File naming after redirects and from Content-Disposition as explicit options | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0016 | Defensive Connection | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0092 | HTTP client selector | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0094 | Connection balancer | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0154 | Web page URL choice: download HTML, open in browser or get files | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0041 | Jittered exponential back-off (full or decorrelated jitter) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0042 | Adaptive concurrency controller driven by throttling signals (429 / 503 / stalls) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A2 Protocols and sources

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0150 | HTTP/1.1 keep-alive | DONE | DONE | OkHttp connection pool keep-alive (core transport/OkHttpTransport.kt) |
| A-0154 | Content decoding gzip / deflate / Brotli | PARTIAL | PARTIAL | OkHttp transparent gzip on non-range requests only; no Brotli; no policy |
| A-0155 | No-cache request headers | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0158 | M3U playlists as link sources | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0159 | FTP | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0160 | FTP passive / active mode | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0161 | FTP transfer type binary / ASCII | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0162 | FTP control-connection reuse | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0163 | FTP login / anonymous defaults | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0164 | FTPS (explicit and implicit TLS) | OWNED | OWNED | owned by :protocols team (feat-protocols) |
| A-0206 | data: URLs | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0207 | blob: URLs | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A3 Network

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0225 | Per-download allowed network type | PARTIAL | PARTIAL | model NetworkRule ANY/WIFI_ONLY/UNMETERED_ONLY per AddRequest; downloads/src/main/kotlin/com/powerfast/downloads/net/NetworkMonitor.kt |
| A-0229 | Cellular prompt (once / always / never) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0230 | Roaming control | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0231 | Large-file alert on mobile data | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0233 | Wi-Fi lock | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0234 | Multi-network boost (Wi-Fi + cellular + Ethernet) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0235 | Bind to interface or source address | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0236 | Split requests across several interfaces | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0238 | SOCKS5 proxy | DONE | DONE | core net/Socks5SocketFactory.kt, OT2/OT3 tests (fail closed) |
| A-0240 | Per-protocol proxy and proxy types | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0241 | PAC script | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0242 | Use system proxy | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0243 | Proxy bypass list | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0244 | Proxy authentication schemes | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0245 | Proxy method (GET or CONNECT tunnel) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0247 | Scoped proxy (downloads / updates / trackers) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0255 | Custom DNS servers | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0256 | DNS-over-HTTPS (DoH) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0257 | DNS-over-TLS (DoT) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0258 | Asynchronous DNS toggle | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0259 | IPv6 support and dual-stack racing | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0260 | Force IPv4 / disable IPv6 | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0264 | TLS client certificate (mTLS) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0267 | Own TLS 1.3 stack for old Android | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0273 | Referer field | DONE | DONE | core transport/DecoratingTransport.kt per-task headers; app AddSheet referer field |
| A-0274 | Authorization only after challenge | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0277 | Load / save cookie files | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0278 | Cookie import via external-browser login | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0280 | Per-site cookie generation via WebView login | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0283 | Saved site logins list | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0284 | Per-download credentials | PARTIAL | PARTIAL | AddRequest.headers Authorization stored encrypted (downloads/src/main/kotlin/com/powerfast/downloads/SecretBox.kt); no user/password fields |
| A-0286 | Basic auth without password | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0287 | Global HTTP user/password and URI credentials | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0288 | netrc credentials file | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0290 | Auth detection and 401/403 prompt | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| FLD-0050 | Apply proxy now or on restart | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| FLD-0054 | First-run Wi-Fi-only choice | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0008 | Network mode: User Defined | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0009 | User Defined Networks chooser | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0010 | Enable Wifi and Mobile (system settings shortcut) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0021 | Use Only Wifi on Auto-Retry | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0141 | Prompt to enable multi-network boost | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0144 | Disallow cellular background usage | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TTL-0024 | Wi-Fi SSID whitelist | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0048 | OAuth 2.0 for native apps: external browser, PKCE mandatory, no embedded WebView | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0049 | OAuth redirect URI choices: reverse-domain private scheme or claimed https link | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0050 | Device authorization grant with polling rules | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0052 | Temporary-credential awareness for signed links | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A4 Torrent/P2P

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0392 | Torrent statistics and peer views | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.kt PeerView/TrackerView/PiecesView; ui/TorrentDetailsScreen.kt |
| A-0295 | Add by bare info-hash | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0296 | Auto-follow downloaded .torrent | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0297 | Magnet metadata options | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.kt inspect(metadataTimeoutSeconds) only |
| A-0299 | BitTorrent v2 and hybrid torrents (BEP 52) | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/logic/MagnetLink.kt btmh; TorrentMetadata.isV2/isHybrid (no device test) |
| A-0300 | Private torrents (BEP 27) | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentMetadata.isPrivate; engine DISABLE_PEX flag (no DHT/LSD rule test) |
| A-0303 | WebTorrent (WebRTC peers) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0307 | DHT tuning options | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0309 | Peer Exchange (PEX) toggle | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/TorrentSettings.pex + engine TorrentFlags.DISABLE_PEX |
| A-0314 | Multi-tracker tiers and UDP trackers | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/logic/SessionPlan.kt TrackerRules (udp/http supported); TrackerView.tier read-only |
| A-0315 | Edit trackers per torrent | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0317 | Fetch tracker list from URL / subscription | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0318 | Always contact all trackers | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0320 | Tracker timing options | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0321 | Report external IP to trackers | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0331 | Proxy for peers and trackers | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/engine/TorrentEngine.kt proxy_peer_connections / proxy_tracker_connections verified (ADR-019) |
| A-0335 | IP filter / blocklists | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0339 | Peer-request speed threshold | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0341 | QoS / ToS / DSCP marking | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0345 | File and folder priorities | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/logic/Rules.kt PriorityMapping; logic/FileTree.kt folder toggle |
| A-0346 | Change selection and priority mid-download | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.setFilePriorities on a running torrent |
| A-0348 | First and last piece priority | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0349 | Streaming while downloading | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.setSequential only (no piece deadlines / local stream server) |
| A-0350 | Rename files inside a torrent | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0351 | Remove unselected files on completion | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0353 | Verification options | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.forceRecheck only |
| A-0355 | Disk pre-allocation for torrents | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0356 | Incomplete-download handling | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0357 | Move on completion / move storage | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0359 | SAF / SD-card storage for torrents | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/android/TorrentPublisher.kt publishes after completion (not direct SAF writing) |
| A-0364 | Add-torrent dialog options | DONE | DONE | torrent/src/main/kotlin/com/powerfast/torrent/ui/TorrentAddDialog.kt (files, sequential, start paused) |
| A-0365 | .torrent file archiving | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0366 | Safe torrent removal | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentApi.remove(id, deleteData) (no containment plan test) |
| A-0367 | Stop torrent at zero speed | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0368 | Max open files | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0372 | Seeding items detached from the download limit | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentSettings.maxActiveSeeds separate from maxActiveDownloads |
| A-0384 | Seed mode and share mode | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0409 | Built-in browser, file manager and Wi-Fi transfer in a torrent app | PARTIAL | PARTIAL | :browser module exists (R1b); file manager and Wi-Fi transfer are outside the R2a modules |
| A-0410 | Completion hook after hash check | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0411 | Wi-Fi-only and network/battery rules for torrents | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentSettings.networkRule + stopSeedingOnMeteredNetwork (no battery rule) |
| FDM-0080 | Availability and Last seen complete | PARTIAL | PARTIAL | torrent/src/main/kotlin/com/powerfast/torrent/TorrentItem.availability (no last-seen-complete) |
| ODM-0100 | Automatically add trackers to duplicate torrents | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| ODM-0990 | Do you want to add trackers to existing download? | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TTL-0047 | Use custom search app | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A6 Queues and concurrency

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| A-0515 | Independent limits for tasks, stream connections and BT peers | PARTIAL | PARTIAL | model Settings.maxParallelDownloads + defaultConnections; torrent TorrentSettings.maxConnections (no stream limit) |
| A-0516 | Auto-increase parallel downloads on low speed | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0517 | Auto-tune concurrency from bandwidth | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0519 | Limit the queue to one download at a time | PARTIAL | PARTIAL | Settings.maxParallelDownloads = 1 gives one at a time; no per-queue switch |
| A-0520 | Random delay between downloads | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0521 | Pause slow downloads so others go first | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0522 | Multiple named queues | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0525 | Periodic queue runs | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0527 | Queue selection on add | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0528 | Queue membership column and context actions | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0530 | Download without a queue | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0532 | Simultaneous files per queue | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0534 | Per-queue start / stop schedule | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0540 | Start Now / Start Queue / Stop Queue controls | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0541 | Clear all queue items | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0545 | Queue position on add | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0547 | Per-download priority | PARTIAL | PARTIAL | downloads/src/main/kotlin/com/powerfast/downloads/db/Entities.kt TaskEntity.priority column exists but is not used by the scheduler |
| A-0551 | Pause the real download after metadata | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| A-0552 | Kept-results limit and purge | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TDM-0163 | Enqueue / Reset (all or selected) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0044 | Download dependencies between tasks (start B only after A succeeds) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0045 | Dependency failure policy (cancel, skip or hold dependants) | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| R-0046 | Priority classes with pre-emption and time-sharing inside a class | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A3 Network

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| FDM-0197 | Default User-Agent imitates Chrome on Android | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A4 Torrent/P2P

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| FLD-0071 | Regex filter for feed items | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| FLD-0074 | Feed refresh interval | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| TTL-0062 | RSS refresh interval | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |

## A1 Download engine

| ID | Feature | Before | Now | Evidence |
|---|---|---|---|---|
| S-0001 | Length probe with "Range: bytes=0-" when the server sends no Content-Length | DONE | DONE | core/src/main/kotlin/com/powerfast/core/engine/Probe.kt sends Range: bytes=0- (OT-5 test) |
| S-0002 | Request "Accept-Encoding: identity" so byte offsets match the file | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
| S-0005 | Store temporary redirects (302 / 307) as the item's permanent URL | NOT DONE | NOT DONE | no implementation found on main (grep of :core, :downloads, :torrent, :app) |
