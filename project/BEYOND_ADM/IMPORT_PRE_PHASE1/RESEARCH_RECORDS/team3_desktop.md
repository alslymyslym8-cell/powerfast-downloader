# Team 3 — Desktop download managers (other than IDM): exhaustive feature research

Research-only deliverable. Date of research: 2026-11-18. No code was written.

**How to read this report**

- Every feature row has: Feature | Detailed description | Source | Confidence.
- Confidence levels: **confirmed** = read in a primary source during this session (official manual, official site, project README, project source code, release notes) or in a named third-party review; **likely** = stated by a secondary source only, or a reasonable reading of a primary source that does not spell the detail out; **unverified** = known to the team from prior knowledge but not found in any source fetched in this session. Nothing is invented; unverified rows are flagged so they can be checked later.
- Sources are reference-style links (the key in the Source column is a hyperlink; full URLs are listed at the end of the file).
- Research limits that affect coverage are listed in section 5 (several sites blocked automated reading; the shared web-search quota ran out part-way, after which only direct page fetches were possible).

**Size of catalogue:** 554 feature rows in section 1 (many rows group several related options — e.g. all 197 aria2 options are named across about 120 rows), plus a 54-row cross-product matrix. 544 rows are confirmed, the rest are flagged likely/unverified.

**Products covered (24):** aria2, AriaNg, Motrix (v1 and the v2 "Turbo" beta), Rayburst (ex "Motrix Next"), JDownloader 2 (+ MyJDownloader), Free Download Manager, Xtreme Download Manager, AB Download Manager, Gopeed, Persepolis, uGet, Neat Download Manager, EagleGet, Ninja Download Manager, Download Accelerator Plus, FlashGet, Folx, pyLoad, DownThemAll, plus newly discovered: DLMan, Varia, Brisk, Surge, ArrowDL (short entries).

---

# 1. Per-product feature catalogues

## 1.1 aria2 (engine) 

**Overview.** Command-line, multi-protocol, multi-source download utility. License GPL-2.0 (with OpenSSL exception). Platforms: Linux, Windows, macOS, BSD, Android builds exist (listed on AlternativeTo). Status: maintained slowly — the most-upvoted open issues include "New release?" (29 reactions), which signals a slow release cadence. It is the engine behind Motrix v1, AriaNg, Persepolis (until v5), uGet (plugin), Varia, and many Android apps. All option rows below come from the official manual source; 197 option entries exist in the manual, grouped here so that every option is named.

### Basic options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--dir` (-d) | Folder where downloads are stored. | [A-MAN] | confirmed |
| `--input-file` (-i) | Reads a list of URIs from a file (or stdin with `-`). Several URIs on one line separated by TAB mean mirrors of one file. Per-URI options may follow on indented lines; a gzip-compressed list is accepted. | [A-MAN] | confirmed |
| `--log` (-l) | Log file path; `-` writes to stdout; empty means no log on disk. | [A-MAN] | confirmed |
| `--max-concurrent-downloads` (-j) | Number of queue items downloaded in parallel. Default 5. Independent of per-item connection count. | [A-MAN] | confirmed |
| `--check-integrity` (-V) | Verifies piece hashes or a whole-file hash (BitTorrent, Metalink with checksums, or HTTP/FTP with `--checksum`). With piece hashes, only damaged parts are re-fetched. Default false. | [A-MAN] | confirmed |
| `--continue` (-c) | Resumes a partial file that was started by a browser or another sequential downloader (HTTP/FTP only). | [A-MAN] | confirmed |
| `--help` (-h) | Help filtered by tag (#basic, #advanced, #http, #https, #ftp, #metalink, #bittorrent, #cookie, #hook, #file, #rpc, #checksum, #experimental, #deprecated, #help, #all) or by keyword. | [A-MAN] | confirmed |

### HTTP / FTP / SFTP options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--all-proxy`, `--all-proxy-user`, `--all-proxy-passwd` | One proxy for all protocols, format `[http://][USER:PASSWORD@]HOST[:PORT]`; empty string clears an earlier value. | [A-MAN] | confirmed |
| `--http-proxy`, `--https-proxy`, `--ftp-proxy` (+ `-user`, `-passwd` for each) | Per-protocol proxy overrides with their own credentials. | [A-MAN] | confirmed |
| `--no-proxy` | Comma-separated hosts, domains or network addresses (with optional subnet mask, IPv4 and IPv6) that bypass the proxy. | [A-MAN] | confirmed |
| `--proxy-method` | `get` or `tunnel` (CONNECT). HTTPS always tunnels. Default get. | [A-MAN] | confirmed |
| SOCKS proxy | Not supported. "Support Socks proxies" is the most-upvoted open issue (108 reactions). | [A-ISS] | confirmed |
| `--checksum` | `TYPE=DIGEST` whole-file check for HTTP/FTP (hash types as listed by `aria2c -v`, e.g. sha-1). | [A-MAN] | confirmed |
| `--connect-timeout` | Seconds to establish a connection to server or proxy. Default 60. | [A-MAN] | confirmed |
| `--timeout` (-t) | General I/O timeout in seconds. Default 60. | [A-MAN] | confirmed |
| `--dry-run` | Only checks that the remote file exists; downloads nothing. BitTorrent items are cancelled. | [A-MAN] | confirmed |
| `--lowest-speed-limit` | Drops a connection whose speed is at or under this value (bytes/s, K/M suffixes). 0 disables. Not for BitTorrent. | [A-MAN] | confirmed |
| `--max-connection-per-server` (-x) | Connections to one server per download. Default 1. The compiled-in ceiling is 16 (open issue "Why max-connections-per-server is hardcode limit to 16?", 33 reactions; Persepolis' changelog also cites the 16 limit). | [A-MAN], [A-ISS], [PE-SITE] | confirmed |
| `--max-file-not-found` | Fails the download after N "not found" answers without receiving a byte; 0 disables. Counted against `--max-tries`. | [A-MAN] | confirmed |
| `--max-tries` (-m) | Retry count; 0 = unlimited. Default 5. | [A-MAN] | confirmed |
| `--retry-wait` | Seconds between retries; when above 0 aria2 also retries on HTTP 503. Default 0. | [A-MAN] | confirmed |
| `--min-split-size` (-k) | A range smaller than twice this size is not split. Lets the user stop tiny files being segmented. Default 20M, allowed 1M–1024M. | [A-MAN] | confirmed |
| `--split` (-s) | Total connections used for one file. With more URIs than N the extras are backups; with fewer, URIs are reused. Default 5. Bounded per host by `-x`. | [A-MAN] | confirmed |
| `--piece-length` | Boundary size at which HTTP/FTP files are split; all splits are multiples of it. Ignored for BitTorrent and when Metalink supplies piece hashes. | [A-MAN] | confirmed |
| `--stream-piece-selector` | Segment-selection algorithm for HTTP/FTP: `default` (fewest new connections), `inorder` (sequential — good for previewing media), `random`, `geom` (starts near the beginning then spreads exponentially). | [A-MAN] | confirmed |
| `--uri-selector` | Mirror choice: `inorder`, `feedback` (uses speeds seen in earlier downloads, skips dead mirrors), `adaptive` (picks the best of the tried mirrors, probes untested ones). | [A-MAN] | confirmed |
| `--server-stat-of`, `--server-stat-if`, `--server-stat-timeout` | Save / load a per-server performance profile used by the feedback and adaptive selectors; entries expire after 86400 s (24 h) by default. | [A-MAN] | confirmed |
| `--reuse-uri` | Reuse already-used URIs when no fresh ones remain. Default true. | [A-MAN] | confirmed |
| `--out` (-o) | Output file name, relative to `--dir`. Not for Metalink/BitTorrent. | [A-MAN] | confirmed |
| `--remote-time` (-R) | Applies the server's file timestamp to the local file. Default false. | [A-MAN] | confirmed |
| `--netrc-path`, `--no-netrc` (-n) | Credentials from a `.netrc` file (must be mode 600); can be disabled. Read only at start-up. | [A-MAN] | confirmed |

### HTTP-specific options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--ca-certificate`, `--check-certificate` | PEM bundle of CAs; peer verification on by default. | [A-MAN] | confirmed |
| `--certificate`, `--private-key` | TLS client certificate (PKCS12 with blank password, or PEM + separate key). | [A-MAN] | confirmed |
| `--min-tls-version` | TLSv1.1 / TLSv1.2 / TLSv1.3. Default TLSv1.2. | [A-MAN] | confirmed |
| `--http-user`, `--http-passwd` | HTTP credentials applied to all URIs. | [A-MAN] | confirmed |
| `--http-auth-challenge` | Send the Authorization header only after the server asks (default false = always send; credentials embedded in the URI are always sent). | [A-MAN] | confirmed |
| `--http-accept-gzip` | Advertise gzip/deflate and inflate responses. Default false. | [A-MAN] | confirmed |
| `--http-no-cache` | Sends no-cache headers. Default false. | [A-MAN] | confirmed |
| `--referer` | Referer for all HTTP(S) requests; `*` uses the download URI itself. | [A-MAN] | confirmed |
| `--header` | Adds any request header; repeatable. | [A-MAN] | confirmed |
| `--user-agent` (-U) | Custom User-Agent; default `aria2/VERSION`. | [A-MAN] | confirmed |
| `--load-cookies` | Imports cookies from Firefox 3 (SQLite), Chromium/Chrome (SQLite) or Netscape text format. | [A-MAN] | confirmed |
| `--save-cookies` | Exports cookies (including session cookies) in Netscape format. | [A-MAN] | confirmed |
| `--enable-http-keep-alive` | Persistent connections. Default true. | [A-MAN] | confirmed |
| `--enable-http-pipelining` | HTTP/1.1 pipelining. Default false (manual notes there is usually no gain). | [A-MAN] | confirmed |
| `--use-head` | HEAD for the first request. Default false. | [A-MAN] | confirmed |
| `--no-want-digest-header` | Suppress the Want-Digest request header. Default false. | [A-MAN] | confirmed |
| `--conditional-get` | Download only if the remote file is newer than the local one (HTTP(S) only). | [A-MAN] | confirmed |
| `--content-disposition-default-utf8` | Treat quoted Content-Disposition file names as UTF-8 instead of ISO-8859-1. | [A-MAN] | confirmed |

### FTP / SFTP options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--ftp-user`, `--ftp-passwd` | Defaults `anonymous` / `ARIA2USER@`; password falls back to `.netrc`. | [A-MAN] | confirmed |
| `--ftp-pasv` (-p) | Passive mode (default true); false = active mode. | [A-MAN] | confirmed |
| `--ftp-type` | `binary` (default) or `ascii`. | [A-MAN] | confirmed |
| `--ftp-reuse-connection` | Reuse FTP control connections. Default true. | [A-MAN] | confirmed |
| `--ssh-host-key-md` | Pins the SFTP server key by sha-1 or md5 digest; without it no host-key validation is done. | [A-MAN] | confirmed |

### BitTorrent options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--torrent-file` (-T), `--follow-torrent` | Open a `.torrent`; auto-follow a downloaded `.torrent` (`true`, `false`, or `mem` = keep only in memory). | [A-MAN] | confirmed |
| `--select-file`, `--show-files` (-S) | Pick files by index (`1-5,8,9`); print the file list of torrent/metalink and exit. | [A-MAN] | confirmed |
| `--index-out` (-O) | Rename individual files inside a torrent by index. | [A-MAN] | confirmed |
| `--bt-prioritize-piece` | Fetch first/last pieces of each file first (`head[=SIZE],tail[=SIZE]`) for previewing. | [A-MAN] | confirmed |
| `--bt-remove-unselected-file` | Delete unselected files once the download completes. Default false. | [A-MAN] | confirmed |
| `--bt-metadata-only`, `--bt-save-metadata`, `--bt-load-saved-metadata` | Magnet handling: fetch only metadata; save it as `<infohash>.torrent`; reuse a saved copy before asking DHT. | [A-MAN] | confirmed |
| `--bt-tracker`, `--bt-exclude-tracker` | Add or remove announce URIs (`*` removes all). | [A-MAN] | confirmed |
| `--bt-tracker-connect-timeout` / `--bt-tracker-timeout` / `--bt-tracker-interval` | 60 s / 60 s / 0 (0 = follow the tracker's own interval). | [A-MAN] | confirmed |
| `--bt-max-peers` | Peers per torrent, default 55; 0 = unlimited. | [A-MAN] | confirmed |
| `--bt-request-peer-speed-limit` | If total speed is under this (default 50K) aria2 temporarily tries more peers. | [A-MAN] | confirmed |
| `--bt-max-open-files` | Open files across multi-file downloads. Default 100. | [A-MAN] | confirmed |
| `--bt-stop-timeout` | Stop a torrent after N seconds at zero speed; 0 disables. | [A-MAN] | confirmed |
| `--bt-require-crypto`, `--bt-min-crypto-level` (plain/arc4), `--bt-force-encryption` | Protocol encryption controls; force = obfuscated handshake plus arc4 payload. | [A-MAN] | confirmed |
| `--bt-enable-lpd`, `--bt-lpd-interface` | Local Peer Discovery (off by default; never for private torrents). | [A-MAN] | confirmed |
| `--enable-dht`, `--enable-dht6`, `--dht-listen-port`, `--dht-listen-addr6`, `--dht-entry-point(6)`, `--dht-file-path(6)`, `--dht-message-timeout` | IPv4 DHT on by default (also enables UDP trackers); ports 6881-6999; routing table persisted to `dht.dat`; message timeout 10 s. | [A-MAN] | confirmed |
| `--enable-peer-exchange` | PEX, default true (off for private torrents). | [A-MAN] | confirmed |
| `--listen-port` | TCP port(s)/ranges for BitTorrent, default 6881-6999. | [A-MAN] | confirmed |
| `--bt-external-ip` | External IP reported to trackers and DHT. | [A-MAN] | confirmed |
| `--seed-ratio`, `--seed-time` | Stop seeding at a share ratio or after N (fractional) minutes, whichever comes first; default ratio 1.0; `--seed-time=0` disables seeding. | [A-MAN] | confirmed |
| `--bt-seed-unverified`, `--bt-hash-check-seed` | Seed without re-hashing; continue to seed after a hash check. | [A-MAN] | confirmed |
| `--bt-detach-seed-only` | Seeding-only items stop counting against `-j`, so queued items start. | [A-MAN] | confirmed |
| `--max-upload-limit` (-u), `--max-overall-upload-limit` | Upload caps per torrent and overall; 0 = unlimited. | [A-MAN] | confirmed |
| `--peer-id-prefix`, `--peer-agent` | Custom peer-ID prefix and client string (client spoofing). | [A-MAN] | confirmed |
| `--bt-enable-hook-after-hash-check` | Whether the completion hook fires after a successful re-check. | [A-MAN] | confirmed |
| `--dscp` | DSCP bits on BitTorrent packets for QoS. | [A-MAN] | confirmed |
| Peer block-list | Not available; requested (19 reactions). | [A-ISS] | confirmed |

### Metalink options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--metalink-file` (-M), `--follow-metalink` | Open `.meta4`/`.metalink` (v3 and v4); auto-follow (`true`/`false`/`mem`). | [A-MAN] | confirmed |
| `--metalink-language`, `--metalink-os`, `--metalink-version`, `--metalink-location` | Filter which file variant to fetch and which mirror country to prefer. | [A-MAN] | confirmed |
| `--metalink-preferred-protocol`, `--metalink-enable-unique-protocol` | Prefer http/https/ftp; use only one protocol per mirror. | [A-MAN] | confirmed |
| `--metalink-base-uri` | Base for relative URLs in a local metalink file. | [A-MAN] | confirmed |
| `--realtime-chunk-checksum` | Validates chunks while downloading when chunk checksums exist. Default true. | [A-MAN] | confirmed |
| Mixed-source download | One file can be fetched from HTTP/FTP mirrors and BitTorrent peers at the same time, with data from HTTP uploaded to the swarm. | [A-MAN] | confirmed |

### RPC (remote control)

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--enable-rpc` | JSON-RPC over HTTP, JSON-RPC over WebSocket, and XML-RPC server. Off by default. | [A-MAN] | confirmed |
| `--rpc-listen-port`, `--rpc-listen-all` | Port 6800 (range 1024-65535); loopback only unless listen-all. | [A-MAN] | confirmed |
| `--rpc-secret` (token), deprecated `--rpc-user`/`--rpc-passwd` | Secret token auth passed as `token:SECRET` in each call. | [A-MAN] | confirmed |
| `--rpc-secure`, `--rpc-certificate`, `--rpc-private-key` | TLS for RPC (https / wss). | [A-MAN] | confirmed |
| `--rpc-allow-origin-all` | Adds a permissive CORS header so browser UIs can call the daemon. | [A-MAN] | confirmed |
| `--rpc-max-request-size` | Default 2M. | [A-MAN] | confirmed |
| `--rpc-save-upload-metadata` | Saves torrents/metalinks uploaded through RPC next to the download. | [A-MAN] | confirmed |
| `--pause`, `--pause-metadata` | Add items paused; pause the real download that follows a metadata download. | [A-MAN] | confirmed |
| RPC methods (36) | addUri, addTorrent, addMetalink, remove, forceRemove, pause, pauseAll, forcePause, forcePauseAll, unpause, unpauseAll, tellStatus, getUris, getFiles, getPeers, getServers, tellActive, tellWaiting, tellStopped, changePosition, changeUri, getOption, changeOption, getGlobalOption, changeGlobalOption, getGlobalStat, purgeDownloadResult, removeDownloadResult, getVersion, getSessionInfo, shutdown, forceShutdown, saveSession, system.multicall, system.listMethods, system.listNotifications. | [A-MAN] | confirmed |
| RPC notifications (6, WebSocket) | onDownloadStart, onDownloadPause, onDownloadStop, onDownloadComplete, onDownloadError, onBtDownloadComplete. | [A-MAN] | confirmed |
| JSON-RPC over HTTP GET / JSONP | Calls may be issued as GET with base64 params. | [A-MAN] | confirmed |

### Advanced options

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| `--allow-overwrite` | Restart from scratch when no control file exists. Default false. | [A-MAN] | confirmed |
| `--auto-file-renaming` | Appends `.1`…`.9999` before the extension when the name exists. Default true. | [A-MAN] | confirmed |
| `--always-resume`, `--max-resume-failure-tries` | Abort if resume is impossible, or fall back to a full restart after N non-resumable URIs. | [A-MAN] | confirmed |
| `--allow-piece-length-change` | Continue (losing some progress) if piece length differs from the control file. | [A-MAN] | confirmed |
| `--remove-control-file` | Delete the `.aria2` control file before starting (for proxies that break resume). | [A-MAN] | confirmed |
| `--auto-save-interval` | Control file written every N seconds, 0–600, default 60. | [A-MAN] | confirmed |
| `--save-session`, `--save-session-interval`, `--force-save`, `--save-not-found`, `--keep-unfinished-download-result`, `--max-download-result` | Session persistence of unfinished/errored items (optionally gzipped) that can be fed back with `-i`; periodic saving; keep finished or not-found items; cap on results kept in memory (default 1000). | [A-MAN] | confirmed |
| `--file-allocation`, `--no-file-allocation-limit` | `none`, `prealloc` (default), `trunc`, `falloc`; files under 5M skip allocation. | [A-MAN] | confirmed |
| `--disk-cache` | In-memory write cache shared by all downloads default 16M; 0 disables. | [A-MAN] | confirmed |
| `--enable-mmap`, `--max-mmap-limit` | Memory-mapped file I/O with a size ceiling. | [A-MAN] | confirmed |
| `--max-overall-download-limit`, `--max-download-limit` | Global and per-download speed caps; 0 = unlimited. | [A-MAN] | confirmed |
| `--optimize-concurrent-downloads` | Auto-tunes the number of parallel downloads from observed bandwidth (optional A:B coefficients). | [A-MAN] | confirmed |
| `--parameterized-uri` (-P) | URL templates: `{a,b,c}` sets and `[000-100:2]` numeric ranges with step. | [A-MAN] | confirmed |
| `--force-sequential` (-Z) | Treat each command-line URI as a separate download, fetched one after another. | [A-MAN] | confirmed |
| `--deferred-input` | Read the input file lazily to save memory on huge lists. | [A-MAN] | confirmed |
| `--interface`, `--multiple-interface` | Bind to an interface/IP; split requests across several interfaces (link aggregation). | [A-MAN] | confirmed |
| `--async-dns`, `--async-dns-server`, `--disable-ipv6` | Async resolver on by default; custom DNS servers; IPv6 off switch. | [A-MAN] | confirmed |
| `--socket-recv-buffer-size`, `--event-poll`, `--rlimit-nofile` | Low-level socket and polling tuning (epoll/kqueue/port/poll/select). | [A-MAN] | confirmed |
| Event hooks: `--on-download-start`, `-pause`, `-stop`, `-complete`, `-error`, `--on-bt-download-complete` | Runs an external command with GID, file count and first file path as arguments. | [A-MAN] | confirmed |
| `--gid` | Caller-chosen 16-hex-digit download ID. | [A-MAN] | confirmed |
| `--hash-check-only` | Verify and exit without downloading. | [A-MAN] | confirmed |
| `--stop`, `--stop-with-process` | Exit after N seconds, or when a given PID dies. | [A-MAN] | confirmed |
| `--daemon` (-D), `--conf-path`, `--no-conf` | Daemon mode; config file `aria2.conf`. | [A-MAN] | confirmed |
| Console controls: `--quiet`, `--show-console-readout`, `--truncate-console-readout`, `--summary-interval` (60 s), `--human-readable`, `--enable-color`, `--stderr`, `--console-log-level` (notice), `--log-level` (debug), `--download-result` (default/full/hide) | Output formatting and verbosity. | [A-MAN] | confirmed |
| Exit codes 0–32 | Distinct codes for timeout (2), not found (3), too slow (5), network (6), resume unsupported (8), disk full (9), duplicate download (11/12), file exists (13), DNS failure (19), HTTP auth failed (24), bad torrent (26), bad magnet (27), server overloaded (29), checksum failed (32), etc. | [A-MAN] | confirmed |

### Not present in aria2 (requested by users)

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| HLS/m3u8, ed2k, MEGA, RSS feeds, stdout output, rename during download, delete files via RPC | All are open or closed-unimplemented requests (22, 34+19, 36, 27, 26, 22, 19 reactions respectively). | [A-ISS] | confirmed |

## 1.2 AriaNg (web front-end for aria2)

**Overview.** MIT-licensed pure HTML/JS front-end; runs in any desktop or mobile browser; "all-in-one" single-file build for local use; "AriaNg Native" desktop wrapper exists as a separate project. Status: maintained.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| No runtime | Static files only; can be opened locally or hosted. | [AN-GH] | confirmed |
| Responsive layout | Works on desktop and phone screens. | [AN-GH] | confirmed |
| Task sorting | By name, size, progress, remaining time, speed and more; files and peers also sortable. | [AN-GH] | confirmed |
| Task search, retry, drag-to-reorder | Queue order changed by dragging. | [AN-GH] | confirmed |
| Extra task details | Health percentage, BitTorrent peer client names. | [AN-GH] | confirmed |
| File filters | By type (video, audio, picture, document, application, archive) or by extension. | [AN-GH] | confirmed |
| Tree view | Multi-directory tasks shown as a folder tree. | [AN-GH] | confirmed |
| Speed charts | Up/down chart for the whole daemon or one task. | [AN-GH] | confirmed |
| Full aria2 settings editor | Exposes every aria2 option. | [AN-GH] | confirmed |
| Dark theme | Added after an 18-reaction request. | [AN-GH], [AN-ISS] | confirmed |
| URL command-line API | Actions can be triggered through the page URL. | [AN-GH] | confirmed |
| Completion notification | Browser notification when a task ends. | [AN-GH] | confirmed |
| 11 languages | Includes English, Simplified/Traditional Chinese, German, French, Japanese, Russian. | [AN-GH] | confirmed |
| Multiple RPC hosts | Switch between several aria2 daemons. | [AN-GH] | confirmed |
| Settings export/import | Portable configuration. | [AN-GH] | confirmed |
| Incremental data requests | Only changed data is polled to save bandwidth. | [AN-GH] | confirmed |
| Retry all failed, Pause-all button, seeding category, per-URL file names | Requested by users; issues closed (status of each not individually checked). | [AN-ISS] | likely |

## 1.3 Motrix (v1, aria2 + Electron) and Motrix "Turbo" v2 beta

**Overview.** MIT license. v1: Electron + aria2, Windows/macOS/Linux; development stalled for a long period (top issue, 43 reactions, is about why updates stopped; a long-term fork was announced, 32 reactions). The repository front page now advertises "Motrix Turbo v2" (v2.0.0-beta.30, beta, v1 data migration not yet validated) — the two descriptions were both live during this research, so both are listed.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Protocols (v1) | HTTP, FTP, BitTorrent, Magnet. | [MO-RAW] | confirmed |
| Selective torrent download | Choose files inside a torrent. | [MO-RAW] | confirmed |
| Daily tracker-list auto-update | Tracker list refreshed automatically every day. | [MO-RAW] | confirmed |
| UPnP & NAT-PMP port mapping | Automatic router port forwarding. | [MO-RAW] | confirmed |
| Up to 10 concurrent tasks | v1 limit. | [MO-RAW] | confirmed |
| Up to 64 threads per task | v1 limit as stated in the README (stock aria2 caps at 16 per server, so how 64 is reached was not verified). | [MO-RAW] | confirmed |
| Speed limit | Up/down limit. | [MO-RAW] | confirmed |
| Mock User-Agent | Preset UA spoofing. | [MO-RAW] | confirmed |
| Completion notification | System notification. | [MO-RAW] | confirmed |
| Touch Bar support, tray speed meter | macOS only. | [MO-RAW] | confirmed |
| Resident tray | Quick actions from the tray icon. | [MO-RAW] | confirmed |
| Dark mode | Yes. | [MO-RAW] | confirmed |
| Delete files with task | Optional. | [MO-RAW] | confirmed |
| i18n | Many languages (v1); v2 beta lists Simplified Chinese and English only. | [MO-RAW], [MO-GH] | confirmed |
| Protocol handlers | `motrix://`, `magnet:`, `.torrent` association. | [MO-GH] | confirmed |
| v2: multiple speed-limit profiles | Several named up/down limit profiles. | [MO-GH] | confirmed |
| v2: SQLite-backed sessions | Downloads restored after restart. | [MO-GH] | confirmed |
| v2: tracker health checks | Tracker list management with automatic updates and health checks. | [MO-GH] | confirmed |
| v2: customizable dashboard | Transfer stats and task tiles. | [MO-GH] | confirmed |
| v2: in-app notification center | In addition to system notifications. | [MO-GH] | confirmed |
| v2: plugin system | QuickJS sandbox, fine-grained permissions, in-app marketplace; "URL Resolver" plugins extract media from sites. | [MO-GH] | confirmed |
| v2: browser extension | Chrome and Firefox. | [MO-GH] | confirmed |
| v2: CLI | `@motrix/cli`. | [MO-GH] | confirmed |
| v2: headless server | Node.js or Docker, web UI, device-code pairing (for NAS). | [MO-GH] | confirmed |
| v2: launch at startup, tray | Yes. | [MO-GH] | confirmed |
| v2 platforms | macOS 13+ (arm64/x64), Windows x64 only, Linux x64/arm64 (AppImage, deb, rpm, Snap beta). | [MO-GH] | confirmed |

## 1.4 Rayburst (formerly "Motrix Next"; aria2-next + Tauri)

**Overview.** MIT (per AlternativeTo). Tauri 2 + Rust; engine is "Aria2 Next", a maintained aria2 fork adding ED2K and HLS/DASH. Windows (x64/ARM64), macOS 11+, Linux. Active.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Protocols | HTTP, HTTPS, SFTP, ED2K, BitTorrent, Magnet, `.torrent`. | [RB-RAW] | confirmed |
| HLS and DASH | Track selection, subtitles, live recording, resumable media downloads, MP4/MKV output. | [RB-RAW] | confirmed |
| BitTorrent extras | Selective files, DHT, PEX, encryption controls, metadata caching, GeoIP peer flags, tracker probing. | [RB-RAW] | confirmed |
| Embedded extension API | Separate authentication, download confirmation, "smart auto-submit", file-name hints, referer/cookie forwarding, real-time controls. | [RB-RAW] | confirmed |
| Safe file-name handling | Content-Disposition, RFC 2047, non-UTF-8, percent-encoding, extension-less URLs, path-traversal sanitising. | [RB-RAW] | confirmed |
| Organisation | Favourite and recent folders, optional by-type categorisation, stale-record cleanup, SQLite history. | [RB-RAW] | confirmed |
| Independent concurrency limits | Separate limits for active tasks, stream connections, BitTorrent peers. | [RB-RAW] | confirmed |
| Speed scheduling | Global and per-task up/down limits with day-of-week and time-of-day schedule. | [RB-RAW] | confirmed |
| Lightweight mode | Destroys all WebViews when minimised to tray while the engine keeps running. | [RB-RAW] | confirmed |
| Floating orb | A floating desktop widget exists (mentioned as part of lightweight mode). | [RB-RAW] | likely |
| Power options | Keep-awake during downloads; optional shutdown when done. | [RB-RAW] | confirmed |
| Scoped proxy | Separate proxy scope for downloads, app updates and tracker updates; system proxy detection. | [RB-RAW] | confirmed |
| Update channels | Stable, Beta, "Latest across channels". | [RB-RAW] | confirmed |
| Diagnostics | Structured logs, exportable diagnostic ZIP, DB integrity check, GPU fallback on Linux. | [RB-RAW] | confirmed |
| Personalisation | Light/dark/system, 10 colour schemes, 27 languages. | [RB-RAW] | confirmed |

## 1.5 JDownloader 2 (+ MyJDownloader)

**Overview.** Developer AppWork GmbH. Java (needs Java 8+ / OpenJDK 11+). Windows (x64 and ARM64 installers), macOS (10.6 onwards), Linux, headless/NAS/Docker. License: stated as GPLv3 but partly closed-source (Wikipedia notes some source files are not public); donationware. Status: active with continuous deployment since 2014 — plugin fixes can ship within minutes; silent update check every 10 minutes by default. History: installer adware complaints in 2012 and 2014 (clean installers exist); a 2013 German court ruling touched an RTMPE feature that never reached an official build. Setting names and defaults below were read from the public source mirror, which may lag behind the live build.

### Core download engine

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Max simultaneous downloads | Default 3, min 1 (soft upper limit defined in code). | [J-GS] | confirmed |
| Max chunks (connections) per file | Default 1, range 1–20. Reviews recommend 3–5. | [J-GS], [J-RSB] | confirmed |
| Max simultaneous downloads per host | Optional switch (off by default), default value 1. | [J-GS] | confirmed |
| Forced downloads | "Force download" bypasses the queue; up to 5 more than the normal limit by default. | [J-GS] | confirmed |
| Auto-increase parallel downloads | If total speed is below a chosen byte/s value, JD starts extra downloads (default up to 5, min 10 s between starts). Off by default (0). | [J-GS] | confirmed |
| Global speed limit | Toggle + value (stored default 50 KiB/s); option to remember the toggle across restarts (default on). | [J-GS] | confirmed |
| Pause mode | "Pause" throttles to a trickle (default 10240 B/s) to keep connections and hoster sessions alive instead of stopping. | [J-GS] | confirmed |
| Stop mark | Marks a link/package after which the queue stops; "stop after current download" toggle. | [J-API] | confirmed |
| Priorities | Per link/package, HIGHEST…LOWEST. | [J-FW], [J-API] | confirmed |
| Resume / reset | Resume and reset per link; reconnection-aware resume. | [J-API] | confirmed |
| Plugin retry count | A plugin restarts a failed download up to 3 times by default. | [J-GS] | confirmed |
| Retry wait times | Connection loss 5 min; hash-check failure 5 min; "temporarily unavailable" 30 min; "host unavailable" 60 min; unknown I/O error 10 min; network-issue timeout 15 s. | [J-GS] | confirmed |
| Free-space check | Checks disk space before starting (on by default) and always keeps 128 MB free by default. | [J-GS] | confirmed |
| Write buffer | Max buffer 500 KB (100–100480); flushed at 80 % full or after 2 minutes. Delayed-write mode AUTO. | [J-GS] | confirmed |
| If file exists | Ask for each file (default), with skip/overwrite/rename choices; separate action when skipped because it exists. | [J-GS] | confirmed |
| Hash check after download | CRC/SFV/MD5/SHA1 check on by default; optional retry on failure; 1 concurrent hash check by default. | [J-GS], [J-KB] | confirmed |
| Use server "last modified" date | Optional (off by default). | [J-GS] | confirmed |
| Create folder trigger | Destination folder created when the download starts (default) rather than when links are added. | [J-GS] | confirmed |
| Auto-clean finished items | Remove finished links/packages never (default), at start, when package finished, or immediately. | [J-GS] | confirmed (enum values other than NEVER: likely) |
| Move/rename follow-through | If a package's destination or a link's name changes, already-downloaded files are moved/renamed (on by default). | [J-GS] | confirmed |
| Delete empty sub-folders | After deleting downloaded files (on by default). | [J-GS] | confirmed |
| Delete options | Remove link only, move file to trash, or delete permanently. | [J-RSB] | confirmed |
| Mirror detection | Same-name/same-size links are treated as mirrors (case-insensitive name match; size-equality threshold configurable, 100 % by default). | [J-GS] | confirmed |
| Domain rules | JSON rules matched by domain, plugin, account name or file-name regex that set max chunks (positive = exact, negative = upper bound), max simultaneous downloads, and permission to exceed the global limit. Cannot exceed limits coded in a plugin. | [J-DR] | confirmed |
| File-name clean-up maps | Regex replace maps for invalid characters in file and package names, and for shortening over-long names. | [J-GS] | confirmed |
| Session lists kept | Keeps 5 old download/linkgrabber list backups (0–20). | [J-GS] | confirmed |
| Auto-start on launch | Options for starting downloads at launch, with a countdown dialog (default 10 s, 0–120). | [J-GS] | confirmed |
| HLS / DASH / audio-video muxing via FFmpeg | Configurable ffmpeg/ffprobe paths and command templates: mux to MP4, MKV, WebM; DASH audio to M4A/AAC/Opus/Ogg; demux to AAC/M4A/MP3; convert to Ogg Vorbis. FFmpeg can be installed from inside JD. | [J-FF], [J-RSB] | confirmed |
| Metalink | Supported. | [J-WIKI] | confirmed |
| Usenet (NNTP) | Dedicated provider plugins plus a generic account in the form `nntps://user@server:port/maxConnections`; SSL via nntps. NZB handling not described in the article read. | [J-USENET] | confirmed (NZB: unverified) |
| Proxy manager | HTTP, HTTPS, SOCKS4, SOCKS5, direct, and auto `proxy.pac`; many proxies used at once; list import; system proxy detection; per-proxy host ban timeout 15 min; optional load-balancing of free downloads across connections. | [J-RSB], [J-GS] | confirmed |

### LinkGrabber, crawler and packaging

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| LinkGrabber staging area | Links are collected, checked online/offline, sized and grouped into packages before entering the download list. | [J-VP] | confirmed |
| Clipboard observer | Copied links are captured automatically; "Add links" dialog pre-filled with clipboard content (on by default). | [J-VP], [J-LG] | confirmed |
| "Add links" dialog options | Destination folder, package name, comment, archive password, auto-extract toggle, download password, priority; pre-parser that also searches pasted text for extraction passwords. | [J-RSB], [J-LG] | confirmed |
| Deep analyse | Parses arbitrary pages for links even without a plugin. Deep-decrypt limits: 10 MB page load, 2 MB file size. | [J-FW], [J-LC] | confirmed |
| Crawler threads | Up to 12 crawler threads, idle threads killed after 20 s. | [J-LC] | confirmed |
| Crawler retry tasks | Retry entries are added for crawl errors: captcha, empty folder/profile, file not found, no account, plugin defect, plugin settings, password, geo-block, IP, host rate limit, unsupported livestream, blocked. | [J-LC] | confirmed |
| LinkCrawler rules | User JSON rules of five types: DIRECTHTTP, DEEPDECRYPT, REWRITE, SUBMITFORM, FOLLOWREDIRECT, with name, pattern (regex), maxDecryptDepth, logging, enabled, cookies. | [J-LCR], [J-LCRSRC] | confirmed |
| Direct-HTTP permission | Accept direct links ALWAYS (default) or only via rules; learns new file extensions from links added through the dialog, paste, or MyJD. | [J-LC] | confirmed |
| Container formats | DLC, CCF, RSDF decrypted; containers auto-imported and auto-opened after download. | [J-WIKI], [J-GS], [J-LC] | confirmed |
| Click'n'Load 2 / FlashGot | Local listener on port 9666 (localhost only by default, with an authorised-websites list) lets web pages hand encrypted link lists to JD. | [J-API-CFG], [J-API] | confirmed |
| Auto-confirm / auto-start | Optional automatic move to the download list after a 15 s delay (configurable, plus a max delay); auto-start on by default; options to force, assign priority, handle offline links, clear list afterwards. | [J-LG] | confirmed |
| Duplicate manager | Detects links already in the download list; default action "ask". | [J-GS], [J-LG] | confirmed |
| Offline package / Various package | Offline links go to a separate package; single stray links are pooled into a "Various" package (threshold configurable). | [J-LG], [J-KB] | confirmed |
| Archive packagizer | Each multi-part/RAR archive gets its own package. | [J-LG] | confirmed |
| Split package by hoster | Pattern `{PACKAGENAME}-{HOSTNAME}`; optional merge. | [J-LG], [J-API] | confirmed |
| File-name correction | Plugins align names across split-archive parts; package-matching correction for corrupt names. | [J-LG] | confirmed |
| Variants | For media links one item can offer formats, resolutions, codecs, audio streams, subtitles, thumbnails; "add variant copy". | [J-VP], [J-API] | confirmed |
| Playlist prompt | Choose a single video or the whole playlist. | [J-VP] | confirmed |
| Filters (permanent exclusion) | Rules hide links from LinkGrabber; a "restore N filtered links" button brings them back. Conditions include file name, package name, size, file type, hoster URL, source URL, origin, online status, plugin status, and custom conditions; wildcard or regex. | [J-FILT], [J-FR] | confirmed |
| Views (quick filters) | Same conditions, shown as check-boxes in a sidebar to hide/show; selecting a view selects matching links. | [J-FILT] | confirmed |
| Packagizer | Rule engine (condition → action). Actions: destination folder, priority, package name, rename (file name), move-to, auto-extract on/off, auto-add, link enabled, package key, auto-start, forced start, chunks, comment, rule order. | [J-PK], [J-VP] | confirmed |
| Packagizer variables | `<jd:packagename>`, `<jd:orgpackagename>`, `<jd:orgfilename>`, `<jd:orgfilenamewithoutext>`, `<jd:orgfiletype>`, `<jd:hoster>`, `<jd:source>`, `<jd:env:…>`, `<jd:prop:…>`, `<jd:simpledate:FORMAT>`, `<jd:indexof>`, `<jd:append…>`; regex capture groups from conditions. | [J-PKC], [J-VP] | confirmed |
| Download-folder and package-name history | 25 entries each (package history up to 250). | [J-GS], [J-LG] | confirmed |
| Sub-folder by package | Optional, with a threshold on link count. | [J-LG] | confirmed |
| Online-status check | Bulk availability check without downloading; can be re-run. | [J-API] | confirmed |
| Bottom search bar with regex | Permanent regex search option for both tables. | [J-GS] | confirmed |
| Folder Watch extension | Watches folders (default `folderwatch`, check interval 10 s in source / 1 s in the article) for `.crawljob` (text or JSON) and container files; processed files move to `added`. 19 job fields: priority, comment, text, enabled, type, downloadPassword, downloadFolder, chunks (0–20), packageName, filename, forcedStart, autoStart, autoConfirm, overwritePackagizerEnabled, setBeforePackagizerEnabled, deepAnalyseEnabled, addOfflineLink, extractAfterDownload, extractPasswords. | [J-FW], [J-FWC] | confirmed |

### Hoster plugins, accounts, premium

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Plugin ecosystem | Hoster plugins and decrypter (crawler) plugins for "hundreds" of sites (TechRadar: 300+ decryption plugins); plugin blacklists by name. | [J-WIKI], [J-TR], [J-GS] | confirmed |
| Free-hoster handling | Waits out hoster wait times, handles per-IP limits and one-download-at-a-time restrictions automatically. | [J-WIKI], [J-GS] | confirmed |
| Premium accounts | Account manager for hoster and multi-hoster ("debrid") accounts; premium allows several connections per file; premium on/off toggle; account refresh on by default; temp-disable timeouts (5 min on unknown errors, 60 min on quota events). | [J-WIKI], [J-RSB], [J-ACC], [J-GS], [J-API] | confirmed |
| Cookie login | Paste exported browser cookies (JSON from Cookie-Editor, EditThisCookie V3, FlagCookies) instead of a password; needed by some plugins; breaks if the browser session logs out. | [J-COOKIE] | confirmed |
| Basic-auth store | Saved HTTP/FTP credentials per host. | [J-API] | confirmed |
| Per-plugin settings | Each plugin has its own config; some have extended guides (Pinterest, ARD Mediathek, GoPro Plus). | [J-KB], [J-API] | confirmed |
| "Plugin defect / outdated" reporting | Status shown per link; automated beta error reports exclude IP and file name. | [J-KB], [J-WIKI] | confirmed |

### Captcha handling

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Built-in OCR (JAntiCaptcha / JAC) | Solves some image captchas automatically. | [J-WIKI], [J-CRC] | confirmed |
| Captcha dialogs | Text, click, and multi-click dialog solvers; optional countdowns; file name shown in dialog (toggle); sound on captcha (volume setting). | [J-CRC], [J-CAPCFG], [J-GS], [J-MISC] | confirmed |
| Browser solver | Opens the local browser for interactive captchas (reCAPTCHA v2, hCaptcha); does not handle Cloudflare Turnstile or CutCaptcha. | [J-CRC], [J-CAP] | confirmed |
| Paid solver services | 9kw.eu (text, click, multi-click, puzzle), Anti-Captcha, 2Captcha, DeathByCaptcha, ImageTyperz, CheapCaptcha, CaptchaSolutions, EndCaptcha. Turnstile only via 2captcha/DeathByCaptcha; CutCaptcha only via 9kw. About $1.50 per 1000. | [J-CRC], [J-CAP] | confirmed |
| Remote solving through MyJDownloader | Captchas pushed to the web UI / phone apps and solved there; a separate "MyJDownloader Captchas" iOS app exists. | [J-MYAPPS], [J-API] | confirmed |
| Quality rules / skip logic | Too many wrong or skipped answers lead to "captcha required – skipped"; per-type rate rules in code (e.g. reCAPTCHA v2 max 60 per 10 min). | [J-CAP], [J-CRC] | confirmed |
| Silent mode | Suppresses captcha and other dialogs (useful for games/full screen). | [J-CAP], [J-VP] | confirmed |
| Unsupported types | altcha, powcaptcha → must finish in browser. | [J-CAP] | confirmed |
| Scheduler can switch captcha service | A scheduled action toggles a captcha service. | [J-SCH] | confirmed |

### Archive extraction

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Auto-extract after download | On by default for ZIP, RAR, 7z including multi-part. | [J-RSB], [J-LG] | confirmed |
| Password list + auto-try | Stored password list tried automatically; asks for unknown passwords (dialog timeout 10 min); fast password-finding optimisation. | [J-EX] | confirmed |
| Custom extraction path / sub-path | Optional absolute target; sub-folder pattern (default `%PACKAGENAME%`) used only when the archive root has at least N files/folders (default 2). | [J-EX] | confirmed |
| Deep extraction | Archives inside archives are extracted, with a blacklist (skips ones containing exe, msi, bat, sh…). | [J-EX] | confirmed |
| File-type blacklist | Regex list of files not to extract (e.g. sample folders). | [J-EX] | confirmed |
| Delete after extraction | Archive files: no / recycle / delete; optionally remove the links from the list and info files too. | [J-EX] | confirmed (enum values beyond NO_DELETE: likely) |
| Overwrite policy, CPU priority | If-exists action (ask by default); extraction CPU priority (HIGH default); original file dates and permissions restored. | [J-EX] | confirmed |
| Extraction queue control via API | Add password, cancel, start now, get/set per-archive settings. | [J-API] | confirmed |
| Progress bubbles | Bubble shows archive name, current file, target, duration, progress. | [J-EX] | confirmed |

### Reconnect (new IP for free-hoster limits)

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Automatic reconnect | Requests a new IP from the router when a hoster's IP limit hits; on by default once a method is set up; downloads waiting for a new IP hold back new starts (toggle); may interrupt resumable downloads (toggle). | [J-RC] | confirmed |
| Timing | Wait up to 300 s for IP change, 60 s for offline, 5 s before first IP check; 5 retries. | [J-RC] | confirmed |
| IP check | Built-in check service or custom URL + regex; optional UPnP-based external-IP query. | [J-RC] | confirmed |
| Reconnect wizard | Tests scripts and runs optimisation rounds (default 5, 1–20) to find the fastest. | [J-RC] | confirmed |
| Methods | Router scripts (LiveHeader), UPnP, external program/batch, and community scripts for OpenWRT and OpenVPN. | [J-KB] | likely (OpenWRT/OpenVPN articles confirmed by title; LiveHeader/UPnP/external tool names from prior knowledge) |
| Scheduler/API control | Reconnect now, enable/disable auto reconnect. | [J-SCH], [J-API] | confirmed |

### Automation and extensions

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Extension list | Scheduler, Event Scripter, Folder Watch, Shutdown, Anti-Standby, Info Bar, Chat, Translator (plus Archive Extractor as a module). | [J-EXT] | confirmed |
| Scheduler | Time rules: only once, hourly, daily, specific weekdays, weekdays, chosen interval. Actions: start, stop, pause, unpause downloads; set download speed; disable speed limit; set chunks; set simultaneous connections; set stop mark; add all downloads; enable/disable account; enable/disable reconnect; reconnect now; switch captcha service; restart JDownloader. | [J-SCH] | confirmed |
| Event Scripter | JavaScript automation with a permission prompt per API use. Triggers: download controller start/stop, downloads running/paused/stopped, package finished, archive extracted, generic extraction, JD started, new file, new crawler job, new link, packagizer event, before/after reconnect, before/after captcha challenge, interval timer, remote-API event, and custom buttons (toolbar, main menu, context menus, bottom bars, tray). Community scripts include IFTTT integration and idle auto-update. | [J-ES], [J-ESSRC] | confirmed |
| Shutdown extension | Shut down / standby / hibernate after downloads. | [J-EXT], [J-API] | confirmed |
| Anti-standby | Keeps the PC awake while downloading. | [J-EXT] | confirmed (behaviour inferred from name: likely) |
| Notifications ("bubbles") | For new links, download start/stop, reconnect, updates, background captcha; position, transparency, timeout (15 s), fade (900 ms) configurable; suppressed in silent mode by default. | [J-BUB] | confirmed |
| Themes, languages | Theme support and multilingual UI; font-size setting. | [J-WIKI], [J-KB] | confirmed |
| Updates | Silent plugin updates without restart, update check every 10 min, install on exit, ask-before options. | [J-UPD] | confirmed |
| Portable / headless | Portable build; headless mode for NAS, Synology, Docker (e.g. web GUI on port 5800 in a community image). | [J-KB], [J-RSB] | confirmed |

### MyJDownloader remote control

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Web interface | my.jdownloader.org controls any connected instance; each device has a name. | [J-RSB], [J-MYAPPS] | confirmed |
| Official clients | Android app, browser extensions for Chrome, Firefox, Edge (Opera via Chrome extension); unofficial iOS and Windows apps. | [J-MYAPPS] | confirmed |
| Functions | Start/stop/pause, add links and containers from phone, Click'n'Load from another computer, remote captcha solving. | [J-MYAPPS] | confirmed |
| Direct connection modes | LAN (default), LAN+WAN manual port, LAN+WAN UPnP; default ports 3129; device connect ports 80 and 10101. | [J-MYCFG] | confirmed |
| API surface | Namespaces: accounts(V2), captcha, captchaforward, config, contentV2, device, dialogs, downloadcontroller, downloadevents, downloads(V2), events, extensions, extraction, flash (CNL), jd, linkcollector, linkcrawler, linkgrabberv2, log, plugins, polling, reconnect, session, system, toolbar, ui, update. Examples: setPriority, setStopMark, splitPackageByHoster, setVariant, startOnlineStatusCheck, hibernateOS/shutdownOS/standbyOS, toggleClipboardMonitoring, addLinksFromDOM. | [J-API] | confirmed |
| Transport security | AES-128-CBC payload encryption and HMAC-SHA256 request signatures. | [J-API] | confirmed |
| Local/deprecated API | Optional local API (port 3128, localhost only by default) with security headers. | [J-API-CFG] | confirmed |

## 1.6 Free Download Manager (FDM)

**Overview.** Windows, macOS, Linux (.deb), Android. Proprietary freeware since v5 (open source GPL only for v2.5–3.9.7). First released 2004. Active: 6.29 (new interface, Jul 2025), 6.31 (Dec 2025), 6.34 (May 2026, "redesigned core and modern UI"); the official features page names 6.35 as current. Claims 180 million users. Incidents: YouTube downloading removed on 16 Oct 2021 after a Google complaint; in 2023 the official site was found to have intermittently redirected Linux users to a back-doored build (supply-chain compromise). The vendor now runs a public feature-voting page.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Download acceleration | Splits files into sections fetched in parallel. | [F-FEAT], [F-WIKI] | confirmed |
| Resume | Continues interrupted transfers when the server allows it. | [F-FEAT], [F-WIKI] | confirmed |
| BitTorrent client | Built on libtorrent; magnet links; "one-click torrenting". | [F-WIKI], [J-TR] | confirmed |
| Traffic control modes | Three adjustable bandwidth modes — low, medium, high — to balance browsing and downloading. | [F-WIKI], [F-FEAT] | confirmed |
| "Snail mode" | One-click temporary throttle. | — | unverified |
| Scheduler | Start/stop downloads, launch programs, shut down the PC at set times. | [F-WIKI], [F-TS] | confirmed |
| Smart file management | Groups/categories that route files into folders by extension. | [F-WIKI] | confirmed |
| Media preview and conversion | Preview audio/video before completion; convert format afterwards. | [F-FEAT], [F-TS] | confirmed |
| Add-on support | Add-ons enable downloads from supported websites (6.29 "enhanced add-ons support"; 6.31 "enhanced sandbox behaviour"). | [F-FEAT], [F-BLOG] | confirmed |
| Remote control from Android | Start downloads on the PC from the Android app. | [F-FEAT] | confirmed |
| Browser integration | Detects downloadable content; clipboard URL import; official Firefox extension. | [F-WIKI] | confirmed |
| Batch download and mirrors | Batch lists; simultaneous download from several mirrors. | [F-WIKI] | confirmed |
| Standalone download windows | Per-download window; option to launch the file automatically on completion (6.16.2). | [F-TS] | confirmed |
| "Check for update" re-download | Re-fetch an already downloaded file if it changed (6.16.2). | [F-TS] | confirmed |
| File-exists policy | Rename, overwrite, or ask (desktop; 6.16.2). | [F-TS] | confirmed |
| macOS Dock integration | Total speed and progress bar in the Dock icon. | [F-TS] | confirmed |
| Languages | 24 (features page) to 30 (Wikipedia). | [F-FEAT], [F-WIKI] | confirmed |
| No ads | "Free and safe". | [F-FEAT] | confirmed |
| Tags, per-download connection count, proxy settings, HLS support, checksum display | Believed present in FDM 6 but not found in sources read. | — | unverified |
| Legacy (v3.9, no longer in v6): open source | GPL, modifiable. | [F-FEAT] | confirmed |
| Legacy: web remote control | Add and monitor downloads from another location via browser. | [F-FEAT] | confirmed |
| Legacy: portable mode | Run without installation. | [F-FEAT] | confirmed |
| Legacy: Site Explorer | Browse a site's/FTP folder structure and pick files. | [F-FEAT], [F-WIKI] | confirmed |
| Legacy: Site Manager | Per-site credentials and connection limits. | [F-WIKI] | confirmed |
| Legacy: HTML Spider | Recursive page/site download with extension filter. | [F-FEAT] | confirmed |
| Legacy: partial ZIP download | Fetch only chosen files from inside a remote ZIP. | [F-FEAT] | confirmed |
| Legacy: community opinions | Users flag malicious/useless files; comments visible before download. | [F-FEAT], [F-WIKI] | confirmed |
| Legacy: upload manager | Share files and folders. | [F-TS] | confirmed |
| Legacy: Flash video (FLV), RTSP, MMS | Streaming protocols of that era. | [F-WIKI] | confirmed |
| Legacy: antivirus hook, drag-and-drop "drop box", connection log per download | From the v3-era description. | [F-WIKI] | confirmed |

## 1.7 Xtreme Download Manager (XDM) — v9 rewrite

**Overview.** GPL-3.0 (v8 and earlier GPL-2.0). Java/Swing (FlatLaf), JDK 25 to build. Windows (incl. ARM64), macOS (Apple Silicon + Intel), Linux (Wayland native). Status: long thought dead (issues "Should we consider XDM as dead?"), but the README now states XDM 9 is a ground-up rewrite "in active development as of 2026". The repository also contains an Android app (`xdm-android`; F-Droid and GitHub APKs are pure GPL-3, store builds may include proprietary parts). No accounts, analytics or tracking. Explicitly does not support YouTube or DRM.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-connection segmented download | Splits across several connections. Old README claimed 5–6× speed-up. | [X-RAW], [X-GH] | confirmed |
| Direct-to-final-file writing | No temp parts and no "assembling" step at the end. | [X-RAW] | confirmed |
| Browser takeover | Extension for Chrome (Web Store), Firefox, Edge, Opera, Vivaldi, Brave; hands downloads and detected media to the app over `127.0.0.1:8597`. | [X-RAW] | confirmed |
| Video grabber | Detects HLS (`.m3u8`) and MPEG-DASH (`.mpd`); pick quality and audio track; muxes to MP4 without ffmpeg. | [X-RAW] | confirmed |
| Subtitles | Subtitle track saved as `.srt`, timed to the video. | [X-RAW] | confirmed |
| Torrents | `.torrent` file, link to one, magnet, or bare info-hash; file selection; sequential download; seed until ratio or time limit; DHT, PEX, UPnP/NAT-PMP, encryption, speed limits, extra trackers; peers/trackers view; can register as magnet/.torrent handler. | [X-RAW] | confirmed |
| Bulk page download | Context menu "Download all with XDM": lists every link on a page by type; filter by type, size or name; one folder. | [X-RAW] | confirmed |
| Social-profile bulk download | Saves all videos and images from a social media profile, merging audio+video into MP4 and skipping ads. | [X-RAW] | confirmed |
| Batch download dialog | One batch, or one download per link. | [X-RAW] | confirmed |
| Clipboard paste | Add one link or a list from the clipboard; clipboard monitoring (old README). | [X-RAW], [X-GH] | confirmed |
| Resume and link refresh | Recovers after network loss, crash or power cut; refresh an expired link without restarting. | [X-RAW] | confirmed |
| Disk-error safety | Full disk or missing folder pauses and keeps progress. | [X-RAW] | confirmed |
| Checksum verification | From the completion window or properties. | [X-RAW] | confirmed |
| Download categories | Rules sort downloads into category + folder; folder can be changed, download restarted from list. | [X-RAW] | confirmed |
| Scheduler and queues | Start/stop on schedule, parallel-download limit, shut down when done. | [X-RAW] | confirmed |
| Proxies and auth | HTTP and SOCKS proxies; server and proxy authentication; NTLM (IIS/corporate); older versions listed Kerberos, auto-proxy scripts, ISA. | [X-RAW], [X-GH] | confirmed |
| Antivirus scan | Optional scan of finished files. | [X-RAW] | confirmed |
| Mark-of-the-Web / quarantine flag | Finished files are tagged as internet-sourced so SmartScreen/Gatekeeper check them; can be turned off. | [X-RAW] | confirmed |
| Headless CLI | `xdm-app --headless -o <folder> <url>` for HTTP, HLS, DASH, torrents; `-q best|720p|audio`. | [X-RAW] | confirmed |
| Themes | Light and dark. | [X-RAW] | confirmed |
| Legacy (v7/8): built-in converter | Convert to MP3/MP4 with 100+ device presets; Adobe HDS; FTP. | [X-GH] | confirmed |

## 1.8 AB Download Manager

**Overview.** Apache-2.0. Kotlin / Compose Multiplatform (needs JetBrains Runtime). Windows, Linux, macOS, and Android (since v1.8.0). Active (v1.10.2 latest seen). Not on Google Play; the project warns that store listings are scams. Browser extensions for Firefox and Chrome.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-connection acceleration | "Faster download speed"; per-download part (segment) info view. | [AB-RAW], [AB-REL] | confirmed |
| Queues and schedulers | Named queues; queue start/stop scheduling; queues shown on home next to categories; clear all queue items; remember last queue; long-press Add for quick-add. | [AB-RAW], [AB-REL] | confirmed |
| Max concurrent downloads | Default for un-queued downloads changed from unlimited to 3 (v1.9.0). | [AB-REL] | confirmed |
| Retry count | Default max retries 3 (v1.6.7). | [AB-REL] | confirmed |
| Speed limiter | Global/per-download limiter (behaviour improved in 1.10.0). | [AB-REL] | confirmed |
| Categories | With optional accepted file types; reorderable. | [AB-REL] | confirmed |
| Per-host settings | Save username, password, thread count, user-agent and more per host. | [AB-REL] | confirmed |
| Add-download options | Custom User-Agent, "download page" (referer), headers. | [AB-REL], [AB-API] | confirmed |
| Multi-download page | Add many links, per-item customisation, selected count, Download button. | [AB-REL] | confirmed |
| Browser integration | Captures downloads; native messaging launches the app if closed (1.10.0); manifests for more browsers (1.10.2). | [AB-REL] | confirmed |
| Media from browser | Audio, video and non-encrypted HLS streams (v1.7.0). | [AB-REL] | confirmed |
| Checksum | Saved checksum per download with edit page. | [AB-REL] | confirmed |
| `.part` suffix | Optional for incomplete files (off by default). | [AB-REL] | confirmed |
| Delete partial files on cancel | Option. | [AB-REL] | confirmed |
| Auto-shutdown | When downloads or queues complete. | [AB-REL] | confirmed |
| Keep awake | System kept awake during downloads; Android does not sleep during active downloads. | [AB-REL] | confirmed |
| DNS-over-HTTPS | Built-in DoH (v1.10.2). | [AB-REL] | confirmed |
| Proxy | Added after an 11-reaction request. | [AB-ISS] | confirmed |
| CLI and local REST API | CLI (1.10.0); HTTP API on port 15151 with `/add`, `/queues`, `/start-headless-download` (fields: link, headers, downloadPage, folder, name, queueId, categoryId, startDownload, startQueue); API-key auth. | [AB-API], [AB-REL] | confirmed |
| Import/export | JSON export/import of the download list; "import from clipboard" in tray menu. | [AB-REL] | confirmed |
| File-name fixes | Illegal characters auto-fixed; browser-suggested names corrected; fallback name from link. | [AB-REL] | confirmed |
| Size unit option | Choose the unit system for sizes. | [AB-REL] | confirmed |
| Themes | Dark, Light, Black, Deep Ocean, Obsidian, Light Gray, Twilight; custom font; UI scale; relative/absolute dates. | [AB-RAW], [AB-REL] | confirmed |
| Notification sounds | Customisable. | [AB-REL] | confirmed |
| Custom data directory | Portable-style data location. | [AB-REL] | confirmed |
| In-app update | Including macOS. | [AB-REL] | confirmed |
| Android specifics | Storage root choice (e.g. SD card), optional completion notifications, indicator when resume is unsupported, queue sort/remove, reduced battery use. | [AB-REL] | confirmed |
| Logger | Enabled by a command-line flag; start-up errors always logged. | [AB-REL] | confirmed |

## 1.9 Gopeed

**Overview.** GPL-3.0. Go core + Flutter UI (no Electron/WebView). Windows (incl. ARM), macOS, Linux (deb, rpm, AppImage, Flatpak, Snap), Android (APK), iOS (self-signed IPA), Web, Docker, QNAP. Active: v1.9.3 stable (ed2k added), v2.0.0-beta (new UI, MCP).

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Protocols | HTTP/HTTPS, BitTorrent + magnet, ed2k (v1.9.3). | [G-GH], [G-REL] | confirmed |
| HTTP settings | User-Agent, connections per task, use server file time. | [G-SRC] | confirmed |
| Range fallback logic | Handles servers that ignore ranges, unknown size, expired redirect URLs (retry). | [G-REL] | confirmed |
| TLS fingerprint fallback | HTTP client can mimic browser TLS fingerprints (also inside extensions). | [G-REL] | confirmed |
| BitTorrent | DHT, uTP, web seeds, selective files, tracker management (subscription URLs, auto-update, custom trackers), listen port, peer and piece stats, seed keep / ratio / time, disable DHT/PEX switches; no external trackers added to private torrents. | [G-GH], [G-SRC], [G-REL] | confirmed |
| Auto-torrent | A downloaded `.torrent` automatically becomes a BT task; option to delete the `.torrent` afterwards. | [G-SRC], [G-REL] | confirmed |
| Max running tasks | Global `maxRunning` setting. | [G-SRC] | confirmed |
| Task management | Pause, resume, retry, batch operations, search, status filters, recovery after restart; auto-start unfinished tasks on launch; auto-delete tasks whose files are missing. | [G-GH], [G-SRC] | confirmed |
| Categories | Built-in and custom categories with path and extension lists; auto-categorise; download-directory placeholders. | [G-SRC], [G-REL] | confirmed |
| Batch create with grouping | Batch request with `group` and `groupName`. | [G-SRC] | confirmed |
| Automatic archive extraction | Auto-extract, delete after extract, multi-part support, queue, progress display, GBK names. | [G-SRC], [G-REL] | confirmed |
| Proxy | System or custom proxy (scheme, host, user, password); per-request proxy; skip-certificate-verify flag per request. | [G-SRC] | confirmed |
| GitHub mirrors | Configurable mirror list to speed up GitHub downloads. | [G-GH], [G-REL] | confirmed |
| Extension system | JavaScript extensions (goja engine) with `manifest.json` (name, author, title, description, icon, version, homepage, repository, scripts, settings); `onResolve` event matched by URL patterns; `gopeed.storage`, `gopeed.logger`, `fetch`/XHR; install from a git URL (`#subdir`), deep link, or extension store (v1.9.2); developer mode by tapping install five times; v2 adds WebView for extensions. | [G-EXT], [G-REL] | confirmed |
| REST API + SDKs | TCP mode with chosen IP/port (example `127.0.0.1:9999`) and API token; JS SDK `@gopeed/rest`; community Python SDK. | [G-API] | confirmed |
| MCP endpoint | Tools: resolve_task, create_task, list_tasks, get_task, get_task_status, get_task_stats, pause_task, continue_task, delete_task. | [G-GH] | confirmed |
| Webhooks | URL list; events DOWNLOAD_DONE, DOWNLOAD_ERROR, DOWNLOAD_PAUSE. | [G-SRC] | confirmed |
| Post-download scripts | Script paths run on DOWNLOAD_DONE / DOWNLOAD_ERROR with env vars GOPEED_EVENT, GOPEED_TASK_ID, GOPEED_TASK_NAME, GOPEED_TASK_STATUS, GOPEED_TASK_PATH. | [G-SRC] | confirmed |
| Self-hosted web UI | Port 9999, bind 0.0.0.0, HTTP Basic auth (`-u`, `-p`), API token (`-T`), login page, download-directory whitelist, env vars `GOPEED_*`, PUID/PGID in Docker. | [G-INST], [G-REL] | confirmed |
| Browser extension | Chrome, Edge, Firefox; IPC-based link (v1.8.2). | [G-GH], [G-REL] | confirmed |
| Android integration | Registers as a system download handler; dialog mode for external downloads (v2 beta). | [G-REL] | confirmed |
| iOS background downloads | v2 beta. | [G-REL] | confirmed |
| CLI | `go install …/cmd/gopeed`. | [G-GH] | confirmed |
| Scheme protocol | `gopeed://` deep links (documented page exists; details not read). | [G-INST] | likely |
| UI | System/light/dark theme, 8 accent colours, responsive layouts, 20+ languages, menubar-app mode, percentage and ETA, native notifications on completion/error. | [G-GH], [G-REL] | confirmed |
| Speed limit | Not available as of the issue data (two open requests, 8 and 5 reactions). | [G-ISS] | confirmed |

## 1.10 Persepolis Download Manager

**Overview.** GPL-3.0. Python + Qt (PySide6/PyQt5). GNU/Linux, BSD, macOS, Windows (64-bit only since 4.0.1). Active: 5.2.0 (Jul 2025). Since 5.0.0 aria2 was dropped for its own engine (`persepolis_lib`).

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-segment download | Up to 64 connections (own engine; aria2 era was capped at 16). | [PE-RAW], [PE-SITE] | confirmed |
| Scheduling | Scheduled downloads (README); per-download start and end times are believed to be the mechanism but were not read in a source. | [PE-RAW] | confirmed (mechanism: unverified) |
| Queues | Download queues (since 2.3). | [PE-SITE] | confirmed |
| Video finder | yt-dlp based; separate audio/video quality choice merged with ffmpeg; thumbnails; best quality by default; m3u8 sites; max-links setting. | [PE-SITE], [PE-SRC] | confirmed |
| Browser integration | Chrome/Firefox extension (also Opera, Vivaldi); multi-link selection; link filter by name and extension; app opens with the browser. | [PE-SITE] | confirmed |
| Clipboard | Import links from clipboard; optional auto-detect of copied links. | [PE-SITE] | confirmed |
| Proxy | HTTP and SOCKS5. | [PE-SITE] | confirmed |
| Unknown-size downloads | Supported since 5.1.0. | [PE-SITE] | confirmed |
| Post-download | Move completed files to another folder; highlight file in the file manager; after-download dialog (toggle); notification sounds. | [PE-SITE], [PE-SRC] | confirmed |
| Settings seen in source | Keep-awake, skip certificate check, don't show add-link window, sub-folders by type, tray icon, hide window, start at login, show progress window, side panel, menubar, icon set and size, colour scheme, style, custom font and size, locale, sound. | [PE-SRC] | confirmed |
| UI | Customisable/hideable table columns, multiple selection, tray minimise on close, themes (Fusion dark default, Breeze, Windows 11 style), many translations, redesigned log window. | [PE-SITE] | confirmed |
| Cookies and headers | Cookies file and header passing to the engine. | [PE-SITE] | confirmed |
| Packaging | Standalone Linux bundle (Nuitka), Homebrew on Mac. | [PE-SITE] | confirmed |

## 1.11 uGet

**Overview.** LGPL-2.1 (per AlternativeTo). GTK3. Linux, Windows (portable), BSD, Android. Latest stable 2.2.3 (released roughly seven years before the Flathub listing was read); GitHub looks abandoned; AlternativeTo marks it discontinued.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-connection download | Parallel streams per file. | [U-FH] | confirmed |
| Status views | Active, Queuing, Finished, Recycled, each with counts. | [U-GH] | confirmed |
| Categories | Unlimited categories, each with its own default folder, max active downloads, and max up/down speed. | [U-GH], [U-FH] | confirmed |
| New-download dialog | URL, mirrors, file name, folder, referrer, login, proxy. | [U-GH] | confirmed |
| Clipboard monitor | Catches copied URLs whose extension is in a configurable list. | [U-GH] | confirmed |
| Clipboard batch | Several copied URLs added at once. | [U-GH] | confirmed |
| Quiet mode | Adds downloads without showing the dialog. | [U-GH], [U-FH] | confirmed |
| Batch / sequence downloads | Batch downloads listed among features. | [U-FH] | confirmed |
| Scheduler | Start queue processing at a chosen date/time. | [U-GH] | confirmed |
| Completion actions | Actions after completion. | [U-FH] | confirmed |
| Global speed limits | Max up/down bandwidth. | [U-GH] | confirmed |
| aria2 plugin | Bundled; adds multi-source and torrent/magnet support; selected through "plug-in matching order". | [U-GH] | confirmed |
| Media grabber | YouTube: default resolution (240p–1080p) and format (MP4, WEBM, 3GPP, FLV); blank name fetches the title. | [U-GH] | confirmed |
| Browser integration | Chrome and Firefox extensions via uGet-Integrator (described as outdated). | [U-GH] | confirmed |
| Tray menu | New download, clipboard batch, torrent. | [U-GH] | confirmed |
| Other | Command-line use, keyboard shortcuts, download history, FTP login/anonymous, automatic folder creation, multilingual, column customisation, summary pane. | [U-FH], [U-GH] | confirmed |

## 1.12 Neat Download Manager

**Overview.** Free, closed source. Windows 7+ (v1.4, ~900 KB installer) and macOS 10.10+ (v1.3, ~1.4 MB). Small footprint; reviewers note little recent maintenance.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Dynamic segmentation | Optimised splitting algorithm aimed at using all bandwidth. | [N-SITE] | confirmed |
| Organisation | By status (complete/incomplete) and by file type (video, document…). | [N-SITE] | confirmed |
| Protocols | HTTP, HTTPS, FTP. | [N-SITE] | confirmed |
| Proxy | HTTP proxy and SOCKS. | [N-SITE] | confirmed |
| Authentication | HTTP and proxy auth: Basic, Digest, NTLM. | [N-SITE] | confirmed |
| Pause/resume | Including resume after a crash. | [N-SITE] | confirmed |
| Browser extension | Receives links from the browser and helps grab video/audio. | [N-SITE] | confirmed |
| Live bandwidth limit | Set or change the limit while a download runs. | [N-SITE] | confirmed |
| Live connection limit | Change max connections while a download runs. | [N-SITE] | confirmed |
| HLS | Downloads all `.ts` segments and merges into one `.ts`. | [N-SITE] | confirmed |
| Renew expired links | Refresh the URL of an expired download. | [N-SITE] | confirmed |
| Drag and drop | macOS only. | [N-SITE] | confirmed |
| No queues | A 2026 review lists the lack of queue support as a drawback. | [L-DEV] | confirmed |

## 1.13 EagleGet

**Overview.** Windows freeware, proprietary. Discontinued (last builds 2.0.4.x); AlternativeTo flags bundleware. Portable version existed.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-thread acceleration | Multi-segment downloading. | [E-SP], [E-ALT] | confirmed |
| Protocols | HTTP, HTTPS, FTP, MMS, RTSP. | [E-SP] | confirmed |
| Browser integration | IE, Chrome, Firefox, Opera; add custom browsers. | [E-SP] | confirmed |
| Video sniffer | Detects media playing in the browser (can be disabled). | [E-SP] | confirmed |
| Media grabber | Choose among streams; convert formats. | [E-SP] | confirmed |
| Automatic refresh of expired links | Re-fetches a fresh URL so the download can continue. | [E-ALT] | confirmed |
| Checksum verify | MD5 or SHA1. | [E-SP] | confirmed |
| Malware check | Calls an external antivirus after download. | [E-SP] | confirmed |
| Clipboard and website monitoring | With a website blacklist and a list of sites needing login. | [E-SP] | confirmed |
| File types that auto-start | Configurable extension list. | [E-SP] | confirmed |
| Start options | Immediately, automatic, manual, or scheduled. | [E-SP] | confirmed |
| Scheduler | Fixed time, once or on chosen weekdays; time limit that stops a download. | [E-SP] | confirmed |
| Queues by category | Software, documents, compressed, media; auto-categorise. | [E-SP] | confirmed |
| TaskMonitor | Floating task monitor. | [E-ALT] | confirmed |
| Task cleaner | Clear completed, failed or all tasks, optionally deleting files; auto-remove finished task. | [E-SP] | confirmed |
| Completion actions | Notification, sound, open file/folder; shutdown, sleep, hibernate, exit. | [E-SP] | confirmed |
| Silent (gaming) mode | No notifications during full-screen apps. | [E-SP] | confirmed |
| Connection settings | Retries, max threads, max simultaneous downloads, speed limit, auto-resume at start-up, disable pre-download, keep server file time, custom user agent, proxy (HTTP and SOCKS). | [E-SP], [E-ALT] | confirmed |
| Import/export | Export list as database or text; import lists from other managers. | [E-SP], [E-ALT] | confirmed |
| Sort | By date, type, name, size. | [E-SP] | confirmed |
| Languages | About 20. | [E-ALT] | confirmed |

## 1.14 Ninja Download Manager

**Overview.** Windows and macOS. Proprietary; formerly paid, now free and no longer sold (any key accepted); provided as-is with no promised updates.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-connection download | Claimed up to 20× faster. | [NJ-SITE] | confirmed |
| Sequential file writing | Downloads start-to-finish so media can be previewed while downloading. | [NJ-SITE] | confirmed |
| Pause/resume | Yes. | [NJ-SITE] | confirmed |
| Add now, download later | Save to list without starting. | [NJ-SITE] | confirmed |
| Drag and drop | Drop links onto the app. | [NJ-SITE] | confirmed |
| Multi-add screen | Import a list of links at once. | [NJ-SITE] | confirmed |
| Scheduling | Start/stop on a timetable. | [NJ-SITE] | confirmed |
| Queues | Each queue with its own limits and schedule. | [NJ-SITE] | confirmed |
| Speed control | Per download, per queue, or global. | [NJ-SITE] | confirmed |
| Connection control | Simultaneous downloads and connections per download. | [NJ-SITE] | confirmed |
| Password manager | Encrypted store of site logins, applied automatically. | [NJ-SITE] | confirmed |
| Proxy | HTTP, SOCKS4, SOCKS5. | [NJ-SITE] | confirmed |
| Clipboard monitor | Yes. | [NJ-SITE] | confirmed |
| Video downloader + converter | YouTube/Vimeo downloader and automatic format conversion (per TechRadar). | [J-TR] | likely |
| Privacy | No ads, tracking or bundled software. | [NJ-SITE] | confirmed |

## 1.15 Download Accelerator Plus (DAP)

**Overview.** SpeedBit. Windows (a Mac edition existed). Proprietary freemium (free with ads; Premium perpetual licence). Discontinued: last version 10.0.6.0, July 2014. Bundleware warnings.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Multi-part acceleration | Several connections per file; acceleration modes from normal to extreme. | [D-SP], [D-WIKI] | confirmed |
| Mirror Search | Automatically finds other servers with the same file and switches/combines them. A 1.13 GB test: 4 min 28 s vs ~19 min in a browser. | [D-SP] | confirmed |
| Link Checker | Colour-coded link status before download (green valid, red invalid, grey analysing); can be limited to non-direct links. | [D-SP] | confirmed |
| Download Basket | Always-on-top drop target for links. | [D-SP] | confirmed |
| Built-in browser | Browse and "download all links on this page" with per-file review. | [D-SP] | confirmed |
| Import lists | From DAP list, MP3 playlist, text file, HTML page. | [D-SP] | confirmed |
| Per-file bandwidth control | Added in v10. | [D-SP] | confirmed |
| Scheduler | Global (not per job); once or chosen days; stop time; insert at queue start/end; then hang up, exit or power off. | [D-SP] | confirmed |
| Queue controls | Pause, resume, top/bottom, exclude from queue, re-download. | [D-SP] | confirmed |
| Status filters | Completed, ongoing, queued, paused, scheduled, excluded, cancelled, broken. | [D-SP] | confirmed |
| Categories | Six defaults (software, compressed, music, video, images, documents) plus custom with file types, folder, icon. | [D-SP] | confirmed |
| Custom filters | Up to four at once on host, URL, name, size, dates, progress, status, category. | [D-SP] | confirmed |
| DAPsters | One-click downloads from file-hosting sites with stored credentials; website ignore list. | [D-SP] | confirmed |
| Security add-ons | Multi-antivirus check showing what security products say; external AV scan. | [D-SP], [D-ALT] | confirmed |
| Extra add-ons | Trace cleaner, file shredder, sound editor, MP3 downloader, FTP browser. | [D-SP], [D-ALT] | confirmed |
| Preview features | Video preview during download; ZIP preview/extract during download. | [D-ALT] | confirmed |
| Video | YouTube downloader and convert-to-MP3. | [D-ALT] | confirmed |
| Private downloads | Lock and hide downloads (Premium). | [D-ALT], [D-SP] | confirmed |
| Connection test | Diagnoses acceleration problems. | [D-SP] | confirmed |
| Per-job advanced | Proxy (HTTP/FTP), FTP PASV, site credentials, description, acceleration mode. | [D-SP] | confirmed |
| Auto actions | Disconnect or shut down when finished; clipboard monitoring. | [D-SP] | confirmed |

## 1.16 FlashGet

**Overview.** Windows freeware (Trend Media, China; originally "JetCar"). Last stable 3.7.0.1220, May 2013 — abandoned. History of bundled adware (v3.4) and an update mechanism abused to deliver trojans. The brand now also sells unrelated products (FlashGet Cast, FlashGet Parental Control).

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| MHT (Multi-server Hyper-threading Transportation) | Splits files and downloads sections in parallel from several servers. | [FG-SITE] | confirmed |
| UDCT (Ultra Disk Cache Technology) | Disk-write caching to protect the drive. | [FG-SITE] | confirmed |
| Protocols | HTTP, FTP, BitTorrent, eMule/eDonkey (since 1.8.4), MMS, RTSP; automatic switching between protocols. | [FG-SITE], [FG-WIKI] | confirmed |
| "One Touch" BT | Starts the torrent payload automatically after fetching the seed file. | [FG-SITE] | confirmed |
| Unlimited categories | Each with its own save folder. | [FG-SITE] | confirmed |
| Antivirus call | Runs AV automatically on finished files. | [FG-SITE] | confirmed |
| Sequence download | Downloads a numbered sequence of files. | [FG-WIKI] | confirmed |
| Multi-location download | One file from several URLs. | [FG-WIKI] | confirmed |
| Offline reader | Integrated offline reader. | [FG-WIKI] | confirmed |
| Browser integration | Nine browsers including IE, Chrome, Firefox, Opera, Maxthon. | [FG-WIKI] | confirmed |
| Floating drop window, site explorer, speed-limit modes | Remembered from the classic 1.x line; not in sources read. | — | unverified |

## 1.17 Folx (macOS)

**Overview.** Electronic Team (Eltima). macOS 10.13+. Proprietary; free tier + PRO from $19.95. Active: v5.34 (June 2026).

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Thread splitting | Free: 2 threads; PRO: up to 20 (Folx 2.x doc said 10). | [FX-SITE], [FX-WIKI] | confirmed |
| Tags | One or more tags per download; tagged files searchable through Spotlight. | [FX-SITE] | confirmed |
| Browser integration | Extension for Safari, Firefox, Opera, Chrome; context-menu entries. | [FX-SITE] | confirmed |
| Auto resume | Yes. | [FX-SITE] | confirmed |
| Proxy | Configurable. | [FX-SITE] | confirmed |
| Torrent + magnet | In the free tier. | [FX-SITE] | confirmed |
| Torrent search (PRO) | Searches several trackers from inside the app. | [FX-SITE] | confirmed |
| Smart speed adjustment (PRO) | Manual limits, or automatic slow-down when other apps use the network. | [FX-SITE], [FX-WIKI] | confirmed |
| Scheduler (PRO) | Start and finish times; then shut down, sleep or quit. | [FX-SITE], [FX-WIKI] | confirmed |
| Apple Music / iTunes integration (PRO) | Downloads with a given tag are added to playlists automatically. | [FX-SITE] | confirmed |
| Password saver | Free: 2 entries; PRO: more. | [FX-SITE] | confirmed |
| RSS feed auto-download (PRO, 2.x doc) | All items or only those matching a filter. | [FX-WIKI] | confirmed |
| Quick Look, Retina | macOS integrations. | [FX-SITE] | confirmed |
| Languages | 10. | [FX-SITE] | confirmed |

## 1.18 pyLoad (pyload-ng)

**Overview.** AGPL-3.0+. Python 3.9+. Linux, macOS, Windows, Docker; headless with web UI. Active but officially "no stable release yet" (pre-release installs).

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Web UI | Port 8000; default login pyload/pyload (must be changed). | [PY-GH], [PY-RD] | confirmed |
| Headless / daemon | `--daemon`, `--storagedir`, `--userdir`, `--tempdir`, `--dry-run`, `--reset`, `--debug`. | [PY-RD] | confirmed |
| Plugin types | Hosters, decrypters, addons ("hundreds"); premium accounts; captcha services; link decryption. | [PY-GH] | confirmed |
| Click'N'Load | Port 9666. | [PY-GH] | confirmed |
| REST API | OpenAPI spec, Swagger UI at `/api/`. | [PY-GH] | confirmed |
| Packages | Links are grouped in packages (users ask to edit links inside a package). | [PY-ISS] | confirmed |
| Addons present in the repository (file names verified) | ExtractArchive, ExternalScripts, UnSkipOnFail, ClickNLoad, Checksum, DeleteFinished, DownloadScheduler, HotFolder, IRC, XMPP, MergeFiles, RestartFailed, SkipRev, UpdateManager, AntiVirus, AntiStandby, UserAgentSwitcher, MultiHome, JustPremium, LinkFilter, XFileSharing, CloudFlareDdos, LogMarker, PushOver, PushBullet, AppriseNotify; captcha addons Captcha9Kw, DeathByCaptcha, AntiCaptcha, ImageTyperz, ExpertDecoders. | [PY-ADD] | confirmed (names) / likely (exact behaviour inferred from names) |
| Notable addon behaviours | Hot folder (watch a directory for link files), remote control by IRC/XMPP chat, merge split files, multi-home (several network interfaces), skip recovery volumes, restart failed, scripts on events, push notifications. | [PY-ADD] | likely |
| Requested | Multiple proxies (open), RSS feeds, yt-dlp backend. | [PY-ISS] | confirmed |

## 1.19 DownThemAll (browser extension, v4 WebExtension)

**Overview.** GPL-2.0. Firefox (Recommended badge, ~192k users, 4.1★), Chrome, Opera. Active: 4.16.1 (Oct 2026). A from-scratch rewrite that, by the author's own account, lost many v3 features because of WebExtension limits: it must use the browser's own downloader.

| Feature | Detailed description | Source | Confidence |
|---|---|---|---|
| Mass selection | All links or images/media on a page, with filters. | [DT-SITE], [DT-AMO] | confirmed |
| Custom reusable filters | Fully customisable. | [DT-AMO] | confirmed |
| Renaming masks | Name files and create sub-folders automatically. | [DT-AMO] | confirmed |
| Queue | Global and per-domain concurrency limits; search/filter; pause/resume. | [DT-AMO] | confirmed |
| OneClick! | Re-uses the last selection settings to queue more files instantly. | [DT-AMO] | confirmed |
| Entry points | Toolbar button, context menu, Tools menu, manual add; batch (numeric pattern) downloads. | [DT-AMO] | confirmed |
| Manager UI | Virtual table with resizable/hideable columns; HTML context menus; sounds. | [DT-RAW] | confirmed |
| Impossible in WebExtensions (author's list) | Segmented downloads, speed limiter, checksums, mirrors, Metalink, video sniffing/request manipulation, ask-on-conflict, reliable persistence of downloads across browser restarts. | [DT-TODO] | confirmed |
| Planned | Inter-addon API, drag-and-drop ordering, download priorities. | [DT-TODO] | confirmed |

## 1.20 Newly discovered products (short entries)

| Product | Feature | Detailed description | Source | Confidence |
|---|---|---|---|---|
| DLMan (Rust + Tauri, open source, Win/Mac/Linux, ~5 MB) | Segments | 1–32 segments per file with real-time segment visualisation. | [O-DLMAN] | confirmed |
| DLMan | CDN URL caching | Remembers the redirected CDN URL to skip redirects on resume. | [O-DLMAN] | confirmed |
| DLMan | Limits | Per-download and per-queue speed limits. | [O-DLMAN] | confirmed |
| DLMan | Crash safety | SQLite persistence; auto-resume after crash; automatic retry. | [O-DLMAN] | confirmed |
| DLMan | Scheduling | Queue start/stop times, active weekdays; post-actions sleep/shutdown/hibernate; run custom command; queue auto-advance. | [O-DLMAN] | confirmed |
| DLMan | Site logins | Per-domain credentials, auth detection during URL probe, prompt on 401/403 with retry. | [O-DLMAN] | confirmed |
| DLMan | Ecosystem | CLI; extensions for Chrome, Firefox, Edge. | [O-DLMAN] | confirmed |
| Varia (GTK4/libadwaita, Linux/Windows/macOS experimental) | Engine | Front-end for aria2 and yt-dlp: files, torrents, video/audio streams. | [O-VARIA] | confirmed |
| Varia | Extras | Browser extension (Firefox, Chrome); "shutdown after completion"; auto-updater on Windows. | [O-VARIA] | confirmed |
| Brisk (Flutter/Dart, Win/Mac/Linux) | Dynamic connection spawn | Starts with one connection and adds more as needed. | [O-BRISK] | confirmed |
| Brisk | Dynamic connection reuse | A finished connection is reassigned to help another segment. | [O-BRISK] | confirmed |
| Brisk | Auto connection reset | Hanging connections reset automatically. | [O-BRISK] | confirmed |
| Brisk | Streams | Captures m3u8 from the browser with soft-subtitle support. | [O-BRISK] | confirmed |
| Brisk | Other | Queues and scheduling; global hotkey to add a URL from clipboard; extension extracts all links from a selected text area. | [O-BRISK] | confirmed |
| Surge (Go, TUI + headless server + CLI) | Connections | Up to 16 by default; work-stealing and slow-worker handling. | [O-SURGE] | confirmed |
| Surge | Multiple mirrors | Workers spread across mirrors with automatic fail-over. | [O-SURGE] | confirmed |
| Surge | Sequential (streaming) mode | Strict-order download for preview. | [O-SURGE] | confirmed |
| Surge | Daemon | One background engine shared by many terminals; local HTTP API; themes. | [O-SURGE] | confirmed |
| ArrowDL (C++/Qt, LGPL-3.0) | Page link collector | Downloads a page, parses HTML (Gumbo or embedded Chromium) and collects links; batch of files; video streams; torrents via libtorrent. | [O-ARROW] | confirmed |
| Plexo (MIT) | Multi-network download | One file over several connections at once, including Wi-Fi plus a USB-tethered phone. | [L-ALT] | likely (directory listing only) |
| WFDownloader App (proprietary) | Bulk URL import | Batch downloader that bulk-fetches URLs from files or clipboard. | [L-ALT] | likely |

---

# 2. Cross-product matrix of unique / standout features

Legend: ● = has it (confirmed in section 1), ◐ = partial or via plugin/engine, ○ = absent or not found. "Only" in the last column means no other product in this set was found to have it.

| Standout capability | JD2 | aria2 | FDM | XDM 9 | AB DM | Gopeed | pyLoad | Persepolis | Motrix/Rayburst | Others | Who is unique / best |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Link crawler with staging area (LinkGrabber), packages, online check | ● | ○ | ○ | ◐ page link picker | ◐ multi-add page | ◐ resolve step | ● packages | ○ | ○ | DAP link checker, ArrowDL page parser, DTA selection | JD2 is the reference design |
| Hoster/decrypter plugin ecosystem for one-click hosts | ● (hundreds) | ○ | ◐ add-ons | ○ | ○ | ◐ JS extensions | ● | ○ | ◐ v2 resolver plugins | DAPsters (dead) | JD2, pyLoad |
| Premium / multi-hoster account manager, cookie login | ● | ○ | ○ | ○ | ◐ per-host credentials | ○ | ● | ○ | ○ | Ninja/Folx password store, DLMan site logins | JD2 |
| Captcha solving (OCR, browser solver, paid services, remote phone solving) | ● | ○ | ○ | ○ | ○ | ○ | ◐ services | ○ | ○ | — | JD2 (remote solving is JD-only) |
| IP reconnect to beat per-IP limits | ● | ○ | ○ | ○ | ○ | ○ | ○ (not found) | ○ | ○ | — | JD2 only |
| Container files (DLC/CCF/RSDF) and Click'n'Load (port 9666) | ● | ○ | ○ | ○ | ○ | ○ | ● CNL | ○ | ○ | — | JD2, pyLoad |
| Archive auto-extraction with password list, deep extraction | ● | ○ | ○ | ○ | ○ | ● (no password list found) | ● | ○ | ○ | DAP zip preview | JD2 most complete |
| Rule engine for naming/routing (Packagizer, filters, views, domain rules) | ● | ○ | ◐ groups | ◐ category rules | ◐ categories + per-host | ◐ categories | ◐ LinkFilter | ○ | ◐ | DTA renaming masks, DAP custom filters | JD2 |
| Event scripting (JS) + rich scheduler actions | ● | ◐ shell hooks | ◐ scheduler | ◐ scheduler | ◐ scheduler | ◐ scripts + webhooks | ◐ ExternalScripts | ◐ | ◐ | DLMan custom command | JD2 |
| Folder watch / hot folder | ● crawljob | ◐ input file | ○ | ○ | ○ | ○ | ● HotFolder | ○ | ○ | — | JD2, pyLoad |
| Documented RPC (JSON-RPC, XML-RPC, WebSocket + notifications) | ◐ MyJD API | ● | ○ | ○ | ◐ small REST | ● REST | ● REST/OpenAPI | ○ | ● (aria2) | Surge HTTP API | aria2 is the de-facto standard; Gopeed users ask for aria2-compatible RPC |
| Cloud-relayed remote control without port forwarding | ● MyJDownloader | ○ | ◐ Android → PC | ○ | ○ | ○ | ○ | ○ | ◐ v2 device pairing | — | JD2 |
| Self-hosted web UI / headless server | ● headless | ● + AriaNg | ○ | ● headless CLI | ○ | ● | ● | ○ | ● v2 | Surge | aria2+AriaNg, Gopeed, pyLoad |
| MCP endpoint for AI agents | ○ | ○ | ○ | ○ | ○ | ● | ○ | ○ | ○ | — | Gopeed only |
| Metalink (v3/v4) with mirror/OS/language/location selection | ◐ | ● | ○ | ○ | ○ | ○ | ○ | ○ | ● | — | aria2 |
| Multi-source: HTTP/FTP mirrors + BitTorrent swarm for the same file | ○ | ● | ◐ mirrors (legacy) | ○ | ○ | ○ | ○ | ○ | ● | DAP mirror search, FlashGet MHT, Surge mirrors, uGet mirrors | aria2 only for mixed HTTP+BT |
| Adaptive mirror selection with saved server statistics | ○ | ● | ○ | ○ | ○ | ○ | ○ | ○ | ● | — | aria2 only |
| Automatic mirror discovery | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | DAP Mirror Search | DAP only (service is dead) |
| Link aggregation over several network interfaces | ○ | ● `--multiple-interface` | ○ | ○ | ○ | ○ | ◐ MultiHome | ○ | ● | Plexo | aria2, Plexo |
| Parameterised URLs / numeric batch patterns | ◐ | ● | ● batch | ● batch | ◐ | ◐ | ○ | ◐ | ● | FlashGet sequence, DTA batch, uGet | aria2 syntax is the most complete |
| BitTorrent built in | ○ | ● | ● | ● | ○ (top request) | ● | ○ | ○ | ● | FlashGet, Folx, uGet(aria2), Varia, ArrowDL | — |
| ed2k / eMule | ○ | ○ | ○ | ○ | ○ | ● | ○ | ○ | ● Rayburst | FlashGet | Gopeed, Rayburst |
| SFTP | ○ | ● | ○ | ○ | ○ | ○ | ○ | ○ | ● | — | aria2 |
| Usenet (NNTP) | ● | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | — | JD2 only |
| HLS/DASH capture with track choice and ffmpeg-free muxing | ◐ needs ffmpeg | ○ | ◐ | ● | ◐ non-encrypted HLS | ◐ requested | ○ | ◐ yt-dlp | ● Rayburst | Neat (.ts merge), Brisk | XDM 9, Rayburst (live recording) |
| Subtitles to `.srt` / soft-subs | ◐ variants | ○ | ○ | ● | ○ | ○ | ○ | ○ | ● | Brisk | XDM 9 |
| Whole social-profile media download | ◐ via plugins | ○ | ○ | ● | ○ | ○ | ○ | ○ | ○ | — | XDM 9 (as a headline feature) |
| Variant selection per media link (format/resolution/audio/subs) | ● | ○ | ◐ | ● | ○ | ○ | ○ | ● | ● | uGet, EagleGet | JD2 |
| Media preview while downloading / sequential write | ○ | ● inorder selector | ● | ◐ | ○ | ○ | ○ | ○ | ● | Ninja, DAP, Surge | Ninja, FDM |
| Partial ZIP download / ZIP preview | ○ | ○ | ● legacy | ○ | ○ | ○ | ○ | ○ | ○ | DAP | FDM 3.9, DAP |
| Site explorer / HTML spider / offline reader | ◐ deep analyse | ○ | ● legacy | ○ | ○ | ○ | ○ | ○ | ○ | FlashGet, DAP browser | FDM 3.9 |
| Refresh expired link without losing progress | ◐ plugin re-resolve | ◐ changeUri | ○ | ● | ◐ edit download | ◐ redirect retry | ○ | ○ | ○ | Neat, EagleGet (automatic) | EagleGet (auto), XDM, Neat |
| Change speed/connection limits live on a running download | ● | ● changeOption | ● | ◐ | ● | ○ (no speed limit) | ○ | ○ | ● | Neat | — |
| Speed-limit profiles / time-of-day speed schedule | ● scheduler | ○ | ● 3 modes | ◐ | ○ | ○ | ◐ | ○ | ● | Folx smart speed, DAP modes | Rayburst (weekday+time), Motrix v2 profiles, FDM modes |
| Auto-throttle when other apps use the network | ○ | ◐ optimise-concurrent | ◐ | ○ | ○ | ○ | ○ | ○ | ○ | Folx PRO | Folx only |
| Antivirus scan hook | ○ | ◐ hook | ● legacy | ● | ○ | ○ | ● AntiVirus | ○ | ○ | EagleGet, FlashGet, DAP | — |
| Mark-of-the-Web / quarantine flag on finished files | ○ | ○ | ○ | ● | ○ | ○ | ○ | ○ | ○ | — | XDM 9 only |
| Checksum verification | ● | ● | ◐ | ● | ● | ○ | ● | ○ (requested) | ● | EagleGet | aria2 (piece-level repair) |
| DNS-over-HTTPS | ○ | ○ (custom DNS only) | ○ | ○ | ● | ○ | ○ | ○ | ○ | — | AB DM only |
| TLS fingerprint mimicry | ○ | ○ | ○ | ○ | ○ | ● | ○ | ○ | ○ | — | Gopeed only |
| NTLM / Kerberos proxy auth | ◐ | ○ | ○ | ● | ○ | ○ | ○ | ○ | ○ | Neat (NTLM) | XDM |
| Password manager for sites | ● accounts | ◐ netrc | ◐ legacy site manager | ◐ | ● per-host | ○ | ● | ○ | ○ | Ninja, Folx, DLMan | — |
| Tags + OS search integration | ○ | ○ | ◐ | ○ | ○ | ○ | ○ | ○ | ○ | Folx (Spotlight, Music) | Folx only |
| RSS auto-download | ○ | ○ (rejected) | ○ | ○ | ○ | ○ (requested) | ○ (requested) | ○ | ○ | Folx PRO (2.x) | Folx only |
| Torrent search inside the app | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | Folx PRO | Folx only |
| Floating drop target / task monitor | ○ | ○ | ● legacy | ○ | ○ | ○ | ○ | ○ | ◐ Rayburst orb | DAP basket, EagleGet TaskMonitor | — |
| Silent/gaming mode | ● | ● quiet | ○ | ○ | ○ | ○ | ○ | ○ | ○ | EagleGet | — |
| Keep-awake while downloading | ● | ○ | ○ | ○ | ● | ○ | ● | ● | ● | — | — |
| Lightweight mode that destroys the UI but keeps the engine | ◐ headless | ● daemon | ○ | ◐ | ○ | ◐ | ● | ○ | ● Rayburst | Surge daemon | Rayburst |
| Dynamic connection spawn / reuse (work stealing) | ○ | ◐ | ◐ | ◐ | ◐ | ◐ | ○ | ◐ | ◐ | Brisk, Surge, Neat | Brisk and Surge document it best |
| Writes directly to final file (no merge step) | ◐ | ● | ◐ | ● | ◐ | ◐ | ◐ | ◐ | ● | — | XDM 9 calls it out; aria2 does it by design |
| Up to 64 connections per file | ○ (20) | ○ (16) | ○ | ◐ | ◐ | ◐ | ○ | ● | ● v1 | DLMan 32, Folx 20 | Persepolis, Motrix |
| JavaScript extension store | ○ | ○ | ◐ add-ons | ○ | ○ | ● | ○ | ○ | ● v2 marketplace | — | Gopeed, Motrix v2 |
| Official Android app from the same project | ◐ remote only | ◐ third-party | ● | ● | ● | ● | ○ | ○ | ○ | uGet | FDM, XDM, AB DM, Gopeed |

---

# 3. Top user complaints and most-requested features, per product

Numbers in brackets are 👍 reaction counts on the project's GitHub issues, read through the GitHub search API on 2026-11-18.

| Product | Complaints / requests | Source | Confidence |
|---|---|---|---|
| aria2 | SOCKS proxy support [108, open]; MEGA support [36]; ed2k [34 + 19, closed]; 16-connection hard cap [33]; "New release?" [29]; RSS feeds [27, closed]; output to stdout [26]; progress display for URL lists [25]; rename file during download [22]; HLS [22]; remove auto-added Want-Digest header [20, done]; delete files on removal [19]; peer block-list [19]. | [A-ISS] | confirmed |
| AriaNg | Dark mode [18, done]; retry all failed; pause-all button; seeding category; upload speed column; per-URL file names; regex-based directory selection; batch selection. | [AN-ISS] | confirmed |
| Motrix | Why development stopped [43]; no ed2k [35]; long-term maintained fork [32]; YouTube download [17]; move UI off Electron to Tauri [14]; don't auto-stop seeding [11] and allow seeding finished torrents [10]; Safari extension [10]; anti-leech protection [8]; batch delete [8]; confirmation before taking over Chrome downloads [8]; MEGA [8]; aria2 error 22 from Chrome links [8]. Reviewers: ~100 MB Electron footprint, limited features, no queues. | [MO-ISS], [L-DEV] | confirmed |
| JDownloader 2 | Installer adware (historical); dated UI; clipboard observer is cumbersome and unreliable; captchas that cannot be solved for free (Cloudflare Turnstile, CutCaptcha) → "skipped – captcha required"; "plugin defect/outdated" after site changes; links shown offline; reconnect "not always effective"; Chrome MV3 broke the browser extension install path; HLS download problems; Java dependency; partly closed source despite the GPL label; periodic HDD wake-ups on NAS. | [J-TR], [J-CAP], [J-KB], [J-RSB], [J-WIKI] | confirmed |
| FDM | Pause/resume not reliable (TechRadar; also "unreliable resume on long downloads" in a 2026 comparison); UI feels dated/non-native; YouTube support removed in 2021; closed source since v5 and loss of v3.9 tools (Site Explorer, HTML Spider, partial ZIP, portable mode); 2023 Linux malware incident damaged trust. | [J-TR], [L-DEV], [F-WIKI], [F-FEAT] | confirmed |
| XDM | Browser extension missing/disabled/removed from stores [17, 8, 6, 6, 4]; "is XDM dead?" [8, 5]; manual URL edit + resume [12]; captures random files [4]; YouTube failures [4]; XDG base-dir compliance [4]; UI "annoying", needs redesign [4]; playlists on Linux [4]. v9 explicitly excludes YouTube. | [X-ISS], [X-RAW] | confirmed |
| AB Download Manager | Video/audio download [28, done]; Flatpak/RPM/AppImage packaging [21, 16, 13, 13, 10, 8]; torrent support [20, 12, 11 — still absent]; yt-dlp integration [13]; proxy [11, done]; modifier key to bypass capture for one click [9]. | [AB-ISS] | confirmed |
| Gopeed | aria2-compatible RPC [10]; categorise by file type [9, done]; speed limit [8 + 5, open]; take over browser downloads and sniff media [7]; block leeching peers [7]; pop-up on completion [6]; Windows Defender false positive [6]; ed2k [5, done]; RSS [5]; F-Droid listing [4]; "endless downloading without progress" [5]; m3u8 with auto-merge to MP4 [4]; select-all/none [4, done]. | [G-ISS] | confirmed |
| Persepolis | Google Drive downloads fail [10]; Windows portable build [9]; remote GUI for a remote engine [7 + 3]; global speed limit [6]; total size for groups [4]; Flatpak [4]; max concurrent downloads in queues [3]; checksum field [3]; minimise to tray; confirmation-less browser capture. | [PE-ISS] | confirmed |
| pyLoad | Start-up crash in pyload-ng [7]; edit links of a package [7, open]; Docker image problems [5]; Rapidgator captcha not displayed (X-Frame-Options) [5, 4]; multiple proxies [4, open]; RSS [4]; yt-dlp backend [5]; premium accounts not recognised [4]; no stable release. | [PY-ISS], [PY-GH] | confirmed |
| DownThemAll | Delay between files per domain [11] / pause between files [10, 5]; choose target folder [10]; Firefox containers [8]; keep original file date [7]; multi-segment downloads [7 — impossible]; "Copy links" back [7]; recursive link loading [7]; Save-As integration [5]; HTTPS-only mode conflict [5]; speed limit [4 — impossible]; skip if exists [4]; 145 one-star reviews of 1,005, largely over features lost from v3. | [DT-ISS], [DT-AMO], [DT-TODO] | confirmed |
| uGet | Abandoned (last release ~7 years old); browser extensions outdated and buggy, Firefox's own downloader sometimes takes over; set-up needs manual file edits. | [U-GH], [U-FH], [L-ALT] | confirmed |
| Neat DM | Limited control, occasional resume failures, little maintenance, no queues. | [L-DEV] | confirmed |
| EagleGet | High CPU use (50–60 % reported) attributed to an added resource-sharing component; bundled proxy/"iNewTab" software; crashes/BSOD report; YouTube format selection broken; poor Chromium integration; video sniffer failed in Softpedia's test; discontinued. | [E-ALT], [E-SP] | confirmed |
| Ninja DM | Plain default interface; no longer developed. | [J-TR], [NJ-SITE] | confirmed |
| DAP | Ads hard to avoid; installer offers third-party components; corrupts compressed files (one review); scheduler cannot be set per job; discontinued 2014. | [D-SP], [D-ALT] | confirmed |
| FlashGet | Adware bundling, insecure updater exploited for trojans; abandoned 2013. | [FG-WIKI] | confirmed |
| Folx | Key features (20 threads, scheduler, speed control, torrent search) locked behind PRO; free tier limited to 2 threads and 2 saved passwords. Review-level complaints were not retrieved. | [FX-SITE] | confirmed (paywall facts) / unverified (user sentiment) |

**Cross-cutting demand signals** (appear in three or more trackers): torrent support, yt-dlp/video download, HLS/m3u8 with auto-merge, speed limits (global, per-task, scheduled), RSS auto-download, ed2k, MEGA/Google Drive handling, SOCKS/multiple proxies, aria2-compatible RPC and remote GUIs, per-domain delays, browser-capture opt-out per click, anti-leech peer blocking, portable builds, original-file-date preservation.

---

# 4. Desktop-only features with no straightforward Android equivalent — and what porting would require

This section is the team's engineering analysis (not sourced claims about any product). Android API facts should be re-validated against the target SDK during design.

| Desktop feature | Why it does not map directly to Android | What bringing it to Android would require |
|---|---|---|
| Browser takeover via extension + native messaging (XDM, AB DM, Gopeed, JD) | Chrome for Android has no extension support; native messaging does not exist. | (a) Register as a handler for `ACTION_VIEW`/`ACTION_SEND` on http/https, magnet, ed2k and common MIME types (Gopeed already "registers as Android download handler"); (b) a built-in browser (WebView/GeckoView) with request interception for media sniffing; (c) companion extension for browsers that do allow extensions on Android (Firefox, Kiwi-style forks) talking to a localhost port; (d) share-sheet and clipboard entry points. |
| Media sniffing of HLS/DASH inside the user's browser | No access to another app's network traffic. | In-app browser with `shouldInterceptRequest`, plus an optional local VPN-based capture (heavy, user-hostile) — the in-app browser is the realistic route. Muxing without external binaries (XDM 9 approach) or bundling ffmpeg per ABI. |
| Clipboard monitoring | Since Android 10, background apps cannot read the clipboard. | Read on app foreground, a "paste and go" quick-settings tile / notification action, floating bubble (overlay permission), or an input-method/accessibility approach (store-policy sensitive but acceptable for sideloaded APK — still a trust issue). |
| JDownloader-style IP reconnect (router scripts, UPnP, external batch) | Phones rarely control the router; on mobile data there is no router. | Android-specific analogues: toggle airplane mode / mobile data (not permitted to normal apps since Android 4.2/5; needs root, Shizuku, or an accessibility-driven toggle), VPN server rotation through a VPN app's intent API, proxy rotation, or router UPnP/LiveHeader scripts when on Wi-Fi. Must be opt-in and clearly explained. |
| External-program hooks (aria2 `--on-download-*`, Gopeed scripts, JD Event Scripter, AV scan hook) | No general ability to exec arbitrary programs; no desktop AV to call. | Embedded script engine (QuickJS/Rhino) with a permissioned API; intents/broadcasts to Tasker-type apps; webhooks; Termux bridge (`RUN_COMMAND`) for power users. AV: hand the file to an installed scanner through an intent, or hash look-up services. |
| Daemon / headless server with RPC and web UI (aria2, pyLoad, Gopeed web) | Background execution limits, Doze, foreground-service type rules (Android 14+), battery optimisations. | Foreground service of type `dataSync` with persistent notification (note Android 15 time limits on dataSync — may need user-initiated data transfer jobs), wake/Wi-Fi locks, battery-optimisation exemption prompt, embedded HTTP server bound to LAN with token auth, aria2-compatible JSON-RPC so AriaNg and existing remotes work. |
| Multi-interface link aggregation (aria2 `--multiple-interface`, Plexo) | Desktop binds sockets by interface name. | `ConnectivityManager.requestNetwork` for Wi-Fi and cellular simultaneously and `Network.bindSocket` / per-network `SocketFactory`; needs user consent for metered data and per-network segment scheduling. Feasible and a real differentiator. |
| Folder watch / hot folder (JD `.crawljob`, pyLoad HotFolder, aria2 input file) | Scoped storage restricts directory access; `FileObserver` is unreliable on SAF trees. | User picks a folder through SAF; poll with WorkManager or observe while the service runs; support `.crawljob`, `.txt`, `.dlc`, `.torrent`, `.metalink`, `.nzb` drop-ins. |
| Writing anywhere on disk, pre-allocation, mmap, final-file direct write | Scoped storage; SD cards only through SAF with slow random access; `fallocate` not exposed through SAF. | Offer app-specific dir (fast, random access) plus SAF/MediaStore destinations; consider `MANAGE_EXTERNAL_STORAGE` for the sideloaded build; measure SAF random-write performance and fall back to "download in private dir, then move". |
| Archive extraction with RAR5/7z and password lists | No system library. | Bundle 7-Zip/libarchive/unrar natives per ABI (licence check for unrar), run in a worker with progress notifications, multi-part detection, password list, deep extraction, delete-after-extract. |
| Captcha: local browser solver, desktop dialogs | No desktop browser to pop open. | In-app WebView solver for reCAPTCHA/hCaptcha/Turnstile, notification that deep-links to the solver, optional paid-service API keys (2Captcha, Anti-Captcha, 9kw, DeathByCaptcha…), and cross-device solving (phone solves for another instance). |
| System power actions (shutdown, sleep, hibernate after downloads) | Apps cannot power off the device. | Substitute actions: stop service and release locks, disable Wi-Fi hotspot use, run a Tasker intent, play alarm, "exit app"; on rooted devices real shutdown. |
| Tray icon, floating drop basket, task monitor, Dock/Touch Bar meters | No tray. | Ongoing notification with speed and controls, quick-settings tile, home-screen widget, optional floating bubble (overlay permission), launcher shortcuts. |
| Mark-of-the-Web, Spotlight tags, Apple Music hand-off, Quick Look | OS-specific. | MediaStore metadata insertion and media scanning, in-app tags and search, intents to open with players; "downloaded from" origin stored in app DB. |
| Site Explorer / FTP browser / HTML spider | Not OS-limited, just absent on mobile UIs. | Pure app features: directory-listing parser, FTP/SFTP/WebDAV browser, recursive crawler with depth and extension filters. |
| NTLM/Kerberos proxy auth, system proxy detection, PAC files | Android HTTP stacks lack NTLM/Kerberos out of the box; PAC only via system proxy. | Implement NTLM in the HTTP client layer (e.g. interceptor library), read system proxy from `ProxySelector`, ship a small JS engine for PAC evaluation. |
| Local Peer Discovery, UPnP/NAT-PMP, DHT ports for BitTorrent | Multicast needs `CHANGE_WIFI_MULTICAST_STATE` and a multicast lock; carrier-grade NAT on mobile. | Acquire multicast lock on Wi-Fi only; UPnP/NAT-PMP library; expect no inbound on cellular; uTP + DHT via libtorrent. |
| Plugin/extension ecosystems delivered as code (JD Java plugins updated every few minutes, pyLoad Python plugins, Gopeed/Motrix JS extensions) | Dynamic native/dex code loading is restricted by Play policy (irrelevant for sideloaded APK) and is a security risk. | JS-based plugins in a sandbox (QuickJS) with a manifest, URL match patterns, permission prompts, signed plugin repository with silent updates; optionally bundle yt-dlp through an embedded Python runtime for site coverage. |
| MyJDownloader-style cloud relay for remote control | Needs a server-side relay. | Either run a relay service (cost, privacy: end-to-end encryption like JD's AES+HMAC) or offer LAN/direct mode plus user-supplied tunnels; push notifications without Play Services need a persistent connection or UnifiedPush. |
| Standalone per-download windows, multi-window drag-and-drop | Phone UI. | Bottom sheets, picture-in-picture style progress, multi-window/drag-and-drop on tablets and foldables. |

---

# 5. Open questions and items that could not be verified

1. **Search quota exhausted.** The shared web-search allowance ran out after roughly a dozen searches; the rest of the research used direct page fetches (about 90) and raw source files. Review sites, Reddit and forum threads were therefore under-sampled, especially for user sentiment about FDM, Folx, Neat, Ninja and JDownloader.
2. **Pages that could not be read:** ugetdm.com/features (robots), speedbit.com/dap (robots), wiki.archlinux.org JDownloader page (bot wall), abdownloadmanager.com (JavaScript-only page), flashget.com/en (empty), Gopeed webhook and script doc pages (errors — replaced by reading the Go source), FDM blog post bodies (truncated/failed), GitHub issue list and directory pages (robots — replaced by the search API and raw files), AB Download Manager release pages 2 and 5–7 (rate-limited; pages 1, 3, 4 were read).
3. **JDownloader**: settings were read from a public source mirror that may be older than the live build; the complete Advanced Settings list (GUI settings, link-checker, log, shortcut, container configs), the list of reconnect methods (LiveHeader, UPnP, external tool — named from prior knowledge), NZB handling details, exact enum choices for clean-up and delete-after-extract actions, default captcha dialog timeouts, and the current number of hoster plugins were not confirmed. The Packagizer condition list was inferred from the filter-rule fields.
4. **FDM 6.x**: no official settings reference was retrievable. Unverified: snail mode, tags, per-download connection count limits, proxy types, HLS support, checksum display, which add-ons exist (e.g. a yt-dlp based one), what exactly 6.34's "redesigned core" changed, and whether portable mode returned.
5. **Motrix**: the repository front page describes a v2 "Turbo" beta while the raw README on the default branch still describes v1 — which line is official and who maintains it needs confirmation; Rayburst's licence was taken from AlternativeTo only.
6. **XDM 9**: maximum connections per download, exact scheduler options, and the Android app's feature set (it lives in the same repository) were not read — the Android team should cover it since it is a direct competitor.
7. **AB Download Manager**: maximum thread count per download, queue scheduler fields, proxy types, and features introduced in releases not read (v1.0–v1.6.1 and part of 1.8.4–1.8.6) are missing.
8. **Gopeed**: default connection count, scheme (`gopeed://`) parameters, complete REST endpoint list and extension-store contents were not read; whether a speed limiter landed in v2 beta is unknown.
9. **pyLoad**: addon behaviours are inferred from file names; the full hoster/decrypter list and counts were not enumerated; not every addon file name was probed.
10. **Folx**: nine rows of the official comparison table were hidden on the page; the thread ceiling is quoted as 20 (current site) vs 10 (2.x guide).
11. **Neat DM / Ninja DM**: no numeric limits (max connections, max simultaneous downloads) are published on their sites.
12. **DAP / FlashGet / EagleGet** are dead products; feature lists come from 2013–2018 era reviews and may not match the last binaries. FlashGet classic (1.x) features such as the floating window and site explorer are listed as unverified.
13. **uGet**: licence and Android status come from a directory listing; the MEGA plugin and exact batch-sequence syntax were not confirmed.
14. **Not researched for lack of quota** (worth a follow-up): Internet Download Accelerator, Download Master, Ant Download Manager, Xunlei/Thunder, BitComet's HTTP features, Mipony, FreeRapid, KGet, GetGo, Orbit, iGetter, Leech/Progressive Downloader (macOS), Hitomi Downloader, imFile, yt-dlp front-ends, axel/wget2.

---

# Sources

[A-MAN]: https://aria2.github.io/manual/en/html/aria2c.html "aria2 manual (read from the manual source at raw.githubusercontent.com/aria2/aria2/master/doc/manual-src/en/aria2c.rst)"
[A-ISS]: https://github.com/aria2/aria2/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[AN-GH]: https://github.com/mayswind/AriaNg
[AN-ISS]: https://github.com/mayswind/AriaNg/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[MO-GH]: https://github.com/agalwood/Motrix
[MO-RAW]: https://raw.githubusercontent.com/agalwood/Motrix/master/README.md
[MO-ISS]: https://github.com/agalwood/Motrix/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[RB-RAW]: https://raw.githubusercontent.com/AnInsomniacy/motrix-next/main/README.md
[J-WIKI]: https://en.wikipedia.org/wiki/JDownloader
[J-KB]: https://support.jdownloader.org/en/knowledgebase
[J-GS]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/settings/GeneralSettings.java
[J-LG]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/gui/views/linkgrabber/addlinksdialog/LinkgrabberSettings.java
[J-EX]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/extensions/extraction/ExtractionConfig.java
[J-RC]: https://github.com/mirror/jdownloader/blob/master/src/jd/controlling/reconnect/ReconnectConfig.java
[J-LC]: https://github.com/mirror/jdownloader/blob/master/src/jd/controlling/linkcrawler/LinkCrawlerConfig.java
[J-LCRSRC]: https://github.com/mirror/jdownloader/blob/master/src/jd/controlling/linkcrawler/LinkCrawlerRule.java
[J-LCR]: https://support.jdownloader.org/en/knowledgebase/article/linkcrawler-example-directhttp
[J-PK]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/controlling/packagizer/PackagizerRule.java
[J-PKC]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/controlling/packagizer/PackagizerController.java
[J-FR]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/controlling/filter/FilterRule.java
[J-FILT]: https://support.jdownloader.org/en/knowledgebase/article/linkgrabber-filters-and-views
[J-DR]: https://support.jdownloader.org/en/knowledgebase/article/domain-rules
[J-FW]: https://support.jdownloader.org/en/knowledgebase/article/folder-watch-basic-usage
[J-FWC]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/extensions/folderwatchV2/FolderWatchConfig.java
[J-ES]: https://support.jdownloader.org/en/knowledgebase/article/what-is-the-event-scripter
[J-ESSRC]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/extensions/eventscripter/EventTrigger.java
[J-SCH]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/extensions/schedulerV2/helpers/ActionHelper.java
[J-EXT]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/extensions/ExtensionController.java
[J-CRC]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/captcha/v2/ChallengeResponseController.java
[J-CAPCFG]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/settings/staticreferences/CFG_CAPTCHA.java
[J-CAP]: https://support.jdownloader.org/en/knowledgebase/article/error-skipped-captcha-is-required
[J-COOKIE]: https://support.jdownloader.org/en/knowledgebase/article/account-cookie-login-instructions
[J-USENET]: https://support.jdownloader.org/en/knowledgebase/article/add-usenet-premium-account
[J-ACC]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/settings/AccountSettings.java
[J-FF]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/controlling/ffmpeg/FFmpegSetup.java
[J-BUB]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/gui/notify/gui/BubbleNotifyConfig.java
[J-MISC]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/settings/SoundSettings.java
[J-UPD]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/updatev2/UpdateSettings.java
[J-MYCFG]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/api/myjdownloader/MyJDownloaderSettings.java
[J-API-CFG]: https://github.com/mirror/jdownloader/blob/master/src/org/jdownloader/api/RemoteAPIConfig.java
[J-API]: https://my.jdownloader.org/developers/
[J-MYAPPS]: https://my.jdownloader.org/apps
[J-RSB]: https://www.rapidseedbox.com/blog/jdownloader-tips-and-tricks
[J-VP]: https://www.videoproc.com/download-record-video/how-to-use-jdownloader-2.htm
[J-TR]: https://www.techradar.com/best/free-download-manager?artc_pg=2
[F-FEAT]: https://www.freedownloadmanager.org/features.htm
[F-WIKI]: https://en.wikipedia.org/wiki/Free_Download_Manager
[F-BLOG]: https://www.freedownloadmanager.org/blog/
[F-TS]: https://www.techspot.com/downloads/231-free-download-manager.html
[X-RAW]: https://raw.githubusercontent.com/subhra74/xdm/master/README.md
[X-GH]: https://github.com/subhra74/xdm
[X-ISS]: https://github.com/subhra74/xdm/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[AB-RAW]: https://raw.githubusercontent.com/amir1376/ab-download-manager/master/README.md
[AB-REL]: https://github.com/amir1376/ab-download-manager/releases
[AB-API]: https://raw.githubusercontent.com/amir1376/ab-download-manager/master/REST-API.yml
[AB-ISS]: https://github.com/amir1376/ab-download-manager/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[G-GH]: https://github.com/GopeedLab/gopeed
[G-REL]: https://github.com/GopeedLab/gopeed/releases
[G-EXT]: https://gopeed.com/docs/dev-extension
[G-API]: https://gopeed.com/docs/dev-api
[G-INST]: https://gopeed.com/docs/install
[G-SRC]: https://github.com/GopeedLab/gopeed/blob/main/pkg/base/model.go "also internal/protocol/http/config.go, internal/protocol/bt/config.go, pkg/download/webhook.go, pkg/download/script.go"
[G-ISS]: https://github.com/GopeedLab/gopeed/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[PE-RAW]: https://raw.githubusercontent.com/persepolisdm/persepolis/master/README.md
[PE-SITE]: https://persepolisdm.github.io/
[PE-SRC]: https://github.com/persepolisdm/persepolis/blob/master/persepolis/scripts/setting.py
[PE-ISS]: https://github.com/persepolisdm/persepolis/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[U-GH]: https://www.ghacks.net/?p=158168
[U-FH]: https://flathub.org/en/apps/com.ugetdm.uGet
[N-SITE]: https://www.neatdownloadmanager.com/index.php/en/
[E-SP]: https://www.softpedia.com/reviews/windows/EagleGet-Review-471244.shtml
[E-ALT]: https://alternativeto.net/software/eagleget/about
[NJ-SITE]: https://ninjadownloadmanager.com/
[D-SP]: https://www.softpedia.com/reviews/windows/Download-Accelerator-Plus-Review-425537.shtml
[D-ALT]: https://alternativeto.net/software/download-accelerator-plus/about
[D-WIKI]: https://en.wikipedia.org/wiki/Download_Accelerator_Plus
[FG-SITE]: https://flashget.com/index_en.htm
[FG-WIKI]: https://en.wikipedia.org/wiki/FlashGet
[FX-SITE]: https://mac.eltima.com/download-manager.html
[FX-WIKI]: https://wiki.eltima.com/user-guides/folx/
[PY-GH]: https://github.com/pyload/pyload
[PY-RD]: https://cdn.jsdelivr.net/gh/pyload/pyload@develop/README.md
[PY-ADD]: https://github.com/pyload/pyload/tree/develop/src/pyload/plugins/addons
[PY-ISS]: https://github.com/pyload/pyload/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[DT-SITE]: https://www.downthemall.org/
[DT-AMO]: https://addons.mozilla.org/en-US/firefox/addon/downthemall/
[DT-RAW]: https://raw.githubusercontent.com/downthemall/downthemall/master/Readme.md
[DT-TODO]: https://raw.githubusercontent.com/downthemall/downthemall/master/TODO.md
[DT-ISS]: https://github.com/downthemall/downthemall/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc
[O-DLMAN]: https://raw.githubusercontent.com/novincode/dlman/main/README.md
[O-VARIA]: https://raw.githubusercontent.com/giantpinkrobots/varia/main/README.md
[O-BRISK]: https://raw.githubusercontent.com/BrisklyDev/brisk/main/README.md
[O-SURGE]: https://raw.githubusercontent.com/surge-downloader/surge/main/README.md
[O-ARROW]: https://raw.githubusercontent.com/setvisible/ArrowDL/master/README.md
[L-DEV]: https://dev.to/soroushpng/best-download-managers-in-2026-macos-windows-linux-opb
[L-ALT]: https://alternativeto.net/software/free-download-manager/?tag=download-manager
