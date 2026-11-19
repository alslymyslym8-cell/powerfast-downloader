# Team 5 Research Report: Torrents, Non-HTTP Protocols, Cloud/Hoster and Remote-Control Integrations

Scope: everything beyond plain HTTP downloading for a universal Android download manager distributed as an APK outside Google Play. Research only; no code.
Research date: 2026-11-18.

## 0. How to read this report

- Every catalogued feature has a numeric ID (1 to 203). The count in the summary is the number of ID rows.
- Table columns: ID | Feature | Detailed description | Found in which products | Android library / feasibility | Source | Confidence.
- The Source column uses keys (S1, S2, ...) that resolve to full URLs in section 9.
- Confidence scale:
  - High = read on an official or primary page during this research session.
  - Medium = read on a secondary page (Wikipedia, store listing, third-party mirror) this session, or primary page with partial detail.
  - Low/Unverified = not confirmed in this session; taken from general background knowledge of the team. These are explicitly tagged "UNVERIFIED" and must be re-checked before design decisions.
- Product abbreviations: qBT = qBittorrent, TR = Transmission, DEL = Deluge, BBT = BiglyBT (desktop), µT = µTorrent/BitTorrent (Rainberry), TIX = Tixati, LT = LibreTorrent, FLUD = Flud, tT = tTorrent, BBT-A = BiglyBT Android, ZETA = zetaTorrent, aT = aTorrent, FW = FrostWire, lt = libtorrent (Rasterbar), aria2 = aria2.
- Research limitations (important):
  - The shared web-search budget for this run was exhausted after 20 executed WebSearch calls (the brief asked for 30+). The remainder of the research was done with about 95 direct page fetches of primary sources. Follow-up searches are still needed for the gaps listed in section 8.
  - Pages that could not be read: Deluge plugin list (bot wall), Tixati support site, zetaTorrent Play listing, MediaFire developer docs, TorBox API docs (robots), Gemini FAQ (robots), Synology help article body, MEGA SDK README, Dropbox HTTP docs body. Items depending on these are tagged UNVERIFIED.
  - Wikipedia's client comparison table is known to lag behind releases (for example it still lists Transmission as lacking sequential download, which Transmission 4.1 added). Where a primary source contradicts it, the primary source is used.

## 1. Executive findings

1. One engine covers almost all torrent features. libtorrent (Rasterbar) 2.1 provides v1, v2 and hybrid torrents, DHT, PEX, LSD, uTP, magnet metadata, web seeds (BEP 19), super-seeding, IP filter, NAT-PMP/PCP/UPnP, sequential download, share mode, and WebTorrent (on by default in 2.1.0, with an explicit warning about wider attack surface). Two Java/Android wrappers exist under the MIT license: libtorrent4j and FrostWire jlibtorrent (the latter states 16 KB page-size compatible native libraries and min SDK 24). LibreTorrent (GPLv3+, latest 4.1.1 in July 2026) is the open-source proof that this stack delivers v2 + WebTorrent + streaming + RSS + creation on Android.
2. Features no libtorrent wrapper gives you for free: search plugins (qBT uses Python plugins; no Python on Android), swarm merging, Vuze DHT, decentralized chat/ratings, tag discovery and built-in I2P router (all BiglyBT, Java core, GPLv2+), Tixati channels, embedded tracker UI, RSS rule engine, categories/automatic torrent management, web UI. These are application-layer work.
3. No single library covers "every protocol". Realistic stack: OkHttp (HTTP/1.1, HTTP/2; no HTTP/3 stated) plus Cronet (HTTP/3/QUIC, Brotli) or libcurl (very wide protocol list, HTTP/3 via ngtcp2 non-experimental); sshj (SFTP/SCP, Apache-2.0); smbj or jcifs-ng (SMB2/3; jcifs-ng is LGPL-2.1); Apache Commons Net (FTP/FTPS/NNTP/IMAP/POP3, v3.13.0 March 2026); sardine-android (WebDAV); aria2 (GPL-2.0) as an optional embedded multi-protocol engine or as a remote target.
4. Weak or missing Android library support (high-risk areas): rsync (yajsync is GPLv3, self-described unstable, last copyright 2016), NFS (EMC nfs-client is NFSv3 only, about 4 years old), ed2k/Kad (jed2k: partial Kad), IPFS native node (gomobile-ipfs archived; use trustless HTTP gateways instead), Gnutella, DC++/ADC and Soulseek (no reusable JVM library found; Seeker is C#), Usenet PAR2 repair (needs native par2 port), MEGA (SDK license not confirmed this session).
5. Cloud and debrid integrations are API work, not protocol work. Real-Debrid, AllDebrid and Premiumize publish documented REST APIs with device-code or PIN flows suited to an open APK. Real-Debrid has restricted API features under legal pressure from French rightsholders (TorrentFreak, Nov 2024), so debrid features are a business-continuity and legal risk.
6. Android platform constraints matter as much as protocols: foreground services of type dataSync are limited to 6 hours per 24 hours for apps targeting API 35+; user-initiated data transfer jobs (API 34+) are the intended replacement but fit user-started downloads better than indefinite seeding. Google's developer-verification programme (first countries September 2026, global 2027) applies to sideloaded APKs on certified devices.
7. Licensing: most torrent-client code that could be reused is GPL (LibreTorrent GPLv3+, BiglyBT GPLv2+, qBT GPLv2+/v3+, aria2 GPL-2.0, NZBGet GPL-2.0, yajsync GPLv3+). libtorrent itself is BSD-licensed (UNVERIFIED this session) and the wrappers are MIT, so a closed-source product is possible only if GPL components are avoided or isolated as separate processes; this needs legal review.

## 2. Part (a): BitTorrent feature catalogue

### 2.1 Torrent sources, metadata and peer discovery

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 1 | .torrent file handling (v1) | Open a metainfo file from storage, an intent, or an HTTP(S) URL; parse files, pieces, trackers; file-type association for .torrent | All clients | lt via libtorrent4j/jlibtorrent (MIT). Easy | S1, S2, S9 | High |
| 2 | Magnet links with metadata download (BEP 9) | Start from an info-hash URI; fetch metadata from peers; "preload" lets the user see the file list before starting. Browser magnet intent capture on Android | qBT, DEL (partial preload), BBT, µT, TIX, TR (preload via patch per Wikipedia), LT, FLUD, tT, µT Android | lt supports BEP 9. Easy | S1, S2, S6, S26, S27, S20 | High |
| 3 | Magnet file-index selection (BEP 53) | Magnet URI carries a list of file indices to download | lt (engine feature); client UI support not confirmed per client | lt. Easy | S2, S32 | High (engine) |
| 4 | Mainline DHT (BEP 5) | Trackerless peer lookup over Kademlia; includes DHT extensions (security BEP 42, read-only nodes BEP 43 listed in BEP index) | qBT, TR, DEL, BBT, µT, TIX, LT, FLUD, tT, BBT-A | lt. Easy; battery/data cost on mobile | S1, S2, S32 | High |
| 5 | Vuze DHT (second DHT) | Separate Azureus/Vuze distributed database used alongside Mainline DHT | BBT, BBT-A only | Only via BiglyBT core (Java, GPLv2+). Hard to reuse | S17 | High |
| 6 | Peer Exchange (PEX, BEP 11) | Connected peers share peer lists | All listed desktop clients; LT, FLUD, BBT-A | lt. Easy | S1, S2 | High |
| 7 | Local Service/Peer Discovery (LSD, BEP 14) | Multicast discovery of peers on the LAN; TR 4.1 adds IPv6 LPD | qBT, TR, DEL, BBT, µT, TIX, LT; not KTorrent/rTorrent | lt. Needs multicast lock on Android (UNVERIFIED) | S1, S2, S12 | High |
| 8 | Multi-tracker and tiers (BEP 12) | Tracker tiers; options to announce to all trackers in a tier and to all tiers | qBT (explicit options), lt-based clients | lt | S2, S9 | High |
| 9 | UDP trackers (BEP 15) | UDP announce/scrape; TR 4.1 adds dual-stack UDP trackers | All except Mainline 5 | lt | S1, S2, S12 | High |
| 10 | Tracker scrape | Query seeds/leechers without announcing | lt-based clients | lt | S2 | High |
| 11 | Tracker exchange (lt_trackers) | Peers exchange tracker URLs | TIX (yes), qBT (partial); others no | lt has lt_trackers | S1, S2 | Medium |
| 12 | Tracker management | Add, edit, remove trackers per torrent; tracker status filter; default/auto-added tracker lists; fetch tracker list from a URL; report custom IP to trackers; stop-tracker timeout; max concurrent HTTP announces | qBT (list from URL in 5.1, status filter 5.2), aT ("autotrackers"), TR (default trackers: UNVERIFIED) | App layer over lt add_tracker/replace_trackers | S9, S10, S29 | High (qBT), Medium (aT) |
| 13 | Private torrents (BEP 27) | Private flag disables DHT, PEX, LSD for that torrent | qBT, lt-based; aria2 states same behaviour | lt | S2, S8, S34 | High |
| 14 | BitTorrent v2 and hybrid torrents (BEP 52) | SHA-256, per-file merkle trees, 16 KiB block verification, hybrid v1+v2 torrents | qBT, DEL, BBT (since 2.5), TIX, BitComet (per Wikipedia protocol column); LT ("BitTorrent 2.0"), BBT-A. TR 4.0 (UNVERIFIED this session). aria2: no mention in manual | lt 2.x via libtorrent4j/jlibtorrent. Easy | S1, S2, S6, S16, S17, S34 | High |
| 15 | Swarm merging | Detects identical files across different torrents and completes or speeds one torrent using another; improved by v2 per-file hashes | BBT, BBT-A only | Not in lt. Would need custom cross-torrent piece mapping. Hard | S15, S16, S17 | High |
| 16 | Web seeding (HTTP/FTP seeds) | BEP 19 GetRight-style URL seeds; BEP 17 Hoffman-style was removed in lt 2.1; managing web seeds per torrent added to qBT WebUI/WebAPI 5.1 | qBT, DEL, µT, TIX, BBT, aria2 | lt (BEP 19) | S1, S2, S3, S10, S33 | High |
| 17 | WebTorrent (WebRTC peers) | BitTorrent wire protocol over WebRTC data channels so browser peers can be reached; lt 2.1.0 enables it by default and warns it widens the attack surface; qBT 5.3 exposes the STUN server setting; BBT also has a built-in WebTorrent tracker | BBT, LT, qBT/DEL (via lt 2.1) | lt 2.1 through libtorrent4j (tracks lt master). Medium: binary size (WebRTC data-channel stack), security exposure | S3, S6, S10, S15, S31 | High |
| 18 | SSL torrents | Torrents whose peer connections are authenticated with certificates; added to qBT 5.0 | qBT 5.0+ (lt feature) | lt; wrapper exposure UNVERIFIED | S10 | Medium |
| 19 | I2P torrents | Anonymous swarms inside I2P via SAM bridge; qBT experimental since 4.6, I2P peers shown in 5.2, I2P PEX settings in 5.3; lt 2.1 adds SAM retries and i2p_pex; BBT installs an I2P plugin by default and can bridge clearnet and I2P swarms | qBT (experimental), BBT (plugin, default), I2PSnark | lt + external I2P router (i2pd-android BSD-3 or I2P Android app). Medium/Hard: needs router process | S1, S3, S8, S10, S15, S16, S64 | High |
| 20 | NAT traversal / hole punching (BEP 55) | uTP hole punching through a relay peer; Tixati advertises UDP hole-punching | qBT, DEL, BBT, µT, TIX (Wikipedia "NAT traversal" column); not TR | lt (ut_holepunch: UNVERIFIED in wrapper) | S1, S22, S32 | Medium |
| 21 | Embedded tracker | Built-in basic tracker for self-hosted swarms (qBT default port 9000); µT embedded tracker for seeding | qBT, BBT, µT, Mainline | App layer (HTTP server). Low priority on mobile | S1, S9, S19 | High |
| 22 | Swarm discoveries | Shows other torrents downloaded by peers who share your torrents (DHT-based recommendation) | BBT, BBT-A only | BiglyBT-specific protocol. Hard | S15, S17 | High |

### 2.2 Transport, connectivity, privacy

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 23 | uTP (BEP 29) and transport preference | UDP transport with delay-based congestion control; qBT exposes uTP-TCP mixed-mode algorithm; TR 4.1 adds preferred_transport setting | qBT, TR, DEL, BBT, µT, TIX, FW, LT, FLUD, BBT-A; not rTorrent/BitComet | lt | S1, S2, S9, S12 | High |
| 24 | Protocol encryption (MSE/PE) | Obfuscated/RC4-encrypted peer connections; modes prefer/require/disable | All listed clients; TIX states RC4; LT, FLUD, tT | lt | S1, S22, S6, S26, S27 | High |
| 25 | UPnP port mapping | Automatic router port forwarding; qBT exposes lease duration | All except rTorrent; LT, FLUD, tT, BBT-A | lt | S1, S2, S9 | High |
| 26 | NAT-PMP and PCP port mapping | NAT-PMP mapping; lt also supports PCP | All except rTorrent; LT, FLUD, tT | lt | S1, S2 | High |
| 27 | Listening port control | Fixed port, random port on each start, outgoing port range, incoming port test (TR port_test for IPv4/IPv6) | qBT, TR | lt + app. On mobile carrier NAT, incoming ports usually unreachable (UNVERIFIED general knowledge) | S9, S13 | High |
| 28 | IPv6 | IPv6 peers, trackers (BEP 7), DHT | qBT, TR, DEL, BBT, µT, TIX; not FW (per Wikipedia) | lt | S1, S2 | High |
| 29 | Proxy support | HTTP(S), SOCKS4/4a/5 for peers and trackers; option to disable connections the proxy cannot carry; qBT 5.2 adds SOCKS4/4a for search engines; TR 4.1 adds proxy for web connections only | qBT, DEL, BBT, µT, KTorrent, BitComet; LT/FLUD (trackers and peers); tT (SOCKS and HTTP) | lt (features page states HTTP proxy; SOCKS5 in lt is UNVERIFIED this session but exposed by LibreTorrent/Flud) | S1, S2, S6, S9, S10, S12, S26, S27 | High |
| 30 | Network interface / IP binding ("VPN binding") | Bind all torrent traffic to a chosen interface or local address so traffic stops if the VPN drops | qBT (Advanced: network interface, optional bind IP) | lt listen/outgoing interface settings. On Android, binding to a VPN tun interface or a specific Network object needs testing | S9 | High (desktop), Low (Android behaviour) |
| 31 | VPN detection and integration | Client detects an active VPN and adapts binding/port settings | BBT only | App layer; Android ConnectivityManager exposes VPN transport (UNVERIFIED) | S15, S16 | High |
| 32 | Anonymous mode | Reduces identifying information sent to peers/trackers | qBT | lt anonymous_mode | S9 | High |
| 33 | IP filtering / blocklists | Block address ranges; import eMule .dat and PeerGuardian formats; TR has blocklist_update RPC | qBT, TR, LT, FLUD, tT, TIX | lt ip_filter; parser at app layer | S2, S6, S8, S13, S22, S26, S27 | High |
| 34 | Peer banning | Ban individual peers; qBT 5.3 adds IP range banning; blocked-peer log | qBT | lt ip_filter | S10, S11 | High |
| 35 | Tor proxying for metadata traffic | Route search results, subscriptions and internal browser via Tor when a site is unreachable (not peer traffic) | BBT only | tor-android (Guardian Project) SOCKS proxy; Medium | S15, S61 | High |
| 36 | Connection and slot limits | Global and per-torrent connection limits, upload slots global/per torrent, peer turnover settings, allow multiple connections from same IP | qBT | lt settings | S9 | High |
| 37 | Tracker/web-seed security options | Validate HTTPS tracker certificates, SSRF mitigation, IDN support, block peers on privileged ports | qBT | lt settings | S9 | High |
| 38 | QoS / ToS marking | Type-of-service byte on peer connections | qBT | lt setting; effect on Android networks unknown | S9 | High |

### 2.3 Download control, files and automation

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 39 | Selective file download | Choose which files in a multi-file torrent to fetch, ideally before start | qBT, DEL, BBT, µT, TIX, LT, FLUD, tT, BBT-A, µT Android, aria2 (--select-file) | lt file priorities (0 = skip) | S1, S2, S6, S17, S20, S26, S27, S34 | High |
| 40 | File and folder priorities | Per-file (and per-folder in Flud) priority levels | qBT, TR, DEL, BBT, µT, TIX, FLUD | lt | S1, S26 | High |
| 41 | Sequential download | Pieces fetched in order for progressive playback; TR 4.1 adds it plus "start from a specific piece" | qBT, DEL, BBT, µT, TIX, TR 4.1, LT, FLUD, tT | lt sequential flag / piece deadlines | S1, S2, S6, S12, S13, S26, S27 | High |
| 42 | First and last piece priority | Prioritise file header/footer so players can read container indexes | qBT (WebAPI toggle); aria2 --bt-prioritize-piece | lt piece priorities | S11, S34 | High |
| 43 | Streaming while downloading / built-in player | Play media before completion; µT Android has built-in audio/video players and playlist playback; BBT has in-client playback; LT lists streaming | LT, µT Android, BBT, µT Web, FW (previews) | lt piece deadlines + local HTTP server + ExoPlayer/Media3 (UNVERIFIED design). Medium | S6, S15, S19, S20, S30 | High (existence) |
| 44 | Torrent queueing | Max active downloads/uploads/torrents; slow torrents not counted; queue order (TR 4.1 persists queue order) | qBT, TR, tT, DEL | lt auto-manage or app layer | S8, S9, S12, S28 | High |
| 45 | Force start | Bypass queue limits for a torrent | qBT | lt | S11 | High |
| 46 | Global speed limits | Upload/download rate caps | All; µT Android advertises "no limits" | lt | S2, S9 | High |
| 47 | Alternative speed limits and bandwidth scheduler | Second limit set toggled manually or by schedule | qBT, µT (scheduler), BBT (time-of-day), TIX (event scheduler) | App layer | S8, S9, S15, S19, S22 | High |
| 48 | Granular limits | Per torrent, per tag, per peer, per peer-set (e.g. country), per network (public vs I2P); TR bandwidth groups (group_set); TIX per-transfer and per-peer priority | BBT (most granular), TR, TIX, qBT (per torrent) | lt per-torrent and peer classes | S11, S13, S15, S23 | High |
| 49 | Task scheduler | Start, stop or seed at set times; LT "scheduling" | µT, TIX, LT, DEL (Scheduler plugin: UNVERIFIED) | App layer (AlarmManager/WorkManager) | S6, S21, S22 | Medium |
| 50 | Network and battery conditions (mobile) | Wi-Fi-only mode, Wi-Fi/WiMAX mode, configurable battery and network rules | LT, FLUD, tT, µT Android, aT | App layer (ConnectivityManager, JobScheduler constraints) | S6, S20, S26, S27, S29 | High |
| 51 | Disk pre-allocation | Reserve full file space up front | qBT; aria2 (file-allocation modes) | lt storage modes | S9, S34 | High |
| 52 | Incomplete-download handling | Separate temp folder; append extension (.!qB) to unfinished files | qBT | App layer + lt rename | S9 | High |
| 53 | Move on completion / move while downloading | Auto-move finished data to another folder or external drive; move storage mid-download | qBT, LT, FLUD, TIX | lt move_storage | S6, S9, S23, S26 | High |
| 54 | Categories with save paths | Category sets save path; subcategories inherit options (qBT 5.0); per-category share limits (5.2); tT labels with custom save paths | qBT, tT, BBT (categories) | App layer | S10, S15, S27 | High |
| 55 | Tags / labels | Free-form labels; BBT tags drive ratio, location and speed rules, plus sorting/grouping/filtering | qBT, BBT, BBT-A, TR (labels), µT (labels: UNVERIFIED) | App layer | S11, S13, S15, S17 | High |
| 56 | Automatic torrent management | Save path derived automatically from category | qBT | App layer | S11 | High |
| 57 | Watched folders | Auto-add .torrent files dropped into a folder | qBT; DEL (AutoAdd plugin: UNVERIFIED) | FileObserver / SAF polling; scoped storage limits (UNVERIFIED) | S9 | High (qBT) |
| 58 | Verification | Manual recheck, recheck on completion, TR 4.1 verify-after-download, queued checking | qBT, TR, lt-based | lt | S2, S9, S12 | High |
| 59 | Rename files and folders | Rename content inside a torrent without breaking seeding | qBT | lt rename_file | S11 | High |
| 60 | Fast resume | Persist piece and peer state to avoid rechecks; configurable save interval | lt-based clients | lt resume data | S2, S9 | High |
| 61 | Disk I/O tuning | I/O threads, file pool size, cache, OS cache, piece extent affinity, send buffer watermarks; lt 2.1 default pread backend vs mmap | qBT (Advanced) | lt settings; mmap vs pread matters on Android storage (UNVERIFIED performance) | S3, S9 | High |
| 62 | External storage / SD card | Save via Storage Access Framework; Play build of LT lacks full file access on Android 12+ | BBT-A (SAF), tT (Android 5+), LT | SAF file descriptors with lt custom storage, or MANAGE_EXTERNAL_STORAGE for a non-Play APK. Medium | S6, S17, S27 | High |
| 63 | Add-torrent dialog options | Choose path, category, priorities; "do not start automatically"; new WebUI add experience (qBT 5.2) | qBT | App layer | S9, S10 | High |
| 64 | Run external program on completion | Execute a command per finished torrent | qBT; DEL (Execute plugin: UNVERIFIED) | Not applicable on Android; replace with intents/Tasker/webhooks | S9 | High |
| 65 | Email notification on completion | SMTP settings, auth, SSL; multiple recipients in qBT 5.3 | qBT | App layer; mobile notifications more relevant | S9, S10 | High |
| 66 | Auto-shutdown | Quit app / reboot / shut down when torrents finish | µT Classic | App can only stop its own service on Android | S21 | Medium |
| 67 | Mark-of-the-Web | Tag downloaded files as internet-origin (Windows/macOS) | qBT 5.0 | Not applicable on Android | S10 | High |
| 68 | Removal options | Remove torrent only or with data; delete to trash | qBT 5.0, µT Android | App layer | S10, S20 | High |
| 69 | Pause/resume entire session | Stop all BitTorrent activity globally; from WebUI in 5.3 | qBT 5.0/5.3 | lt session pause | S10 | High |

### 2.4 Seeding and sharing

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 70 | Share ratio limits | Stop or remove at a target ratio; global, per torrent, per category (qBT 5.2); aria2 --seed-ratio default 1.0 | qBT, BBT (per tag), aria2 | App layer over lt stats | S9, S10, S15, S34 | High |
| 71 | Seeding time limits and limit actions | Time-based limits; action on reaching limit (stop, remove, enable super-seeding); per-torrent override of action (5.0); "match all share limits" (5.3) | qBT, aria2 (--seed-time) | App layer | S10, S34 | High |
| 72 | Super-seeding (BEP 16) | Initial-seed mode that reveals pieces sparingly | qBT, DEL, BBT, µT, TIX, KTorrent, rTorrent; not TR | lt | S1, S2, S11 | High |
| 73 | Seed mode and share mode | Seed mode: assume data complete, verify lazily. Share mode: upload to help swarm while minimising own download | lt engine; UI exposure rare | lt | S2 | High |
| 74 | Upload slot and choking policy | Fixed vs rate-based slots; choker round-robin / fastest-upload / anti-leech; piece suggestions | qBT; TIX advertises tuned choking | lt settings | S9, S22, S23 | High |
| 75 | Torrent creation | Create .torrent from files/folders; handles many/large files; larger piece sizes (qBT 5.0); creation from WebUI (qBT 5.2); v1/v2/hybrid choice (UNVERIFIED per client) | qBT, LT, tT, most desktop clients | lt create_torrent. Easy; hashing large files is battery-heavy | S6, S8, S10, S27 | High |
| 76 | .torrent file archiving | Copy every added .torrent to a folder; copy for finished torrents only | qBT | App layer | S9 | High |

### 2.5 Search, automation, remote control, UI and extras

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 77 | RSS auto-download (broadcatching) | Feed reader with download rules/filters; folders, articles, rule API in qBT; µT can take all or selected feed items; BBT subscriptions | qBT, µT, BBT, TIX (desktop only; not yet on Android), LT (Atom/RSS manager), FLUD, tT, BBT-A; DEL via plugin; not TR | App layer (feed parser + rule engine) | S1, S6, S8, S11, S21, S22, S25, S26, S27 | High |
| 78 | Search engine via plugins | In-app torrent search through user-installed Python plugins; multiple simultaneous searches and search history (5.1) | qBT; µT/BBT have search; tT "torrent search" | Python plugins not runnable on Android without embedding an interpreter; alternative: declarative (Jackett/Torznab-style: UNVERIFIED) or JS-based providers. Legal exposure is higher than for the client itself | S1, S8, S10, S28 | High |
| 79 | Meta-search with custom templates | Search many sites; users add or author site templates | BBT | App layer; template engine | S15 | High |
| 80 | Built-in web UI | Browser interface served by the client; dark theme and path autocompletion in qBT 5.x; tT web interface is Transdroid/Transdrone compatible | qBT, TR, DEL, BBT, µT, TIX (Wikipedia: remote via web yes), tT | Embedded HTTP server (e.g. Ktor/NanoHTTPD: UNVERIFIED choice). Medium; must be secured (TR 4.1.3 fixed a CSRF issue) | S1, S10, S12, S27 | High |
| 81 | Remote API served by the client | qBT WebAPI (cookie SID, API key auth in 5.2, incremental sync endpoints); TR RPC (session-id header, JSON-RPC 2.0 in 4.1); aria2 JSON-RPC/XML-RPC/WebSocket | qBT, TR, aria2, DEL | App layer. Implementing a TR-compatible or qBT-compatible API makes the app controllable by existing remotes | S11, S13, S33, S34 | High |
| 82 | Daemon / thin-client split | Core runs headless; GTK, web and console clients connect remotely | DEL, TR | On Android: core as foreground service; same idea | S14 | High |
| 83 | Acting as remote control for other clients | App manages remote BiglyBT and any Transmission-RPC-compatible client | BBT-A; µT Android remote for µT Classic | See part (c) IDs 186 to 193 | S17, S21 | High |
| 84 | Plugin architecture | Most Deluge features are plugins; BBT plugins (I2P, media player, RSS scanner); lt has its own extension plugin interface | DEL, BBT | App-level plugin system on Android is hard (dynamic code loading and security) | S2, S14, S16 | High |
| 85 | Decentralized chat, ratings and comments | Public/anonymous chat channels per torrent/tag/tracker; ratings and comments visible before adding | BBT only | BiglyBT-specific overlay. Hard; moderation and legal risk | S15 | High |
| 86 | Channels (chat, link sharing, streaming, forums) | Tixati chatrooms with encrypted private messaging, shared searchable link lists, media streaming and an encrypted forum; not yet on Tixati Android | TIX only | Proprietary protocol. Not reusable | S24, S25 | Medium |
| 87 | Deep swarm diagnostics | Peer/piece/file/tracker views, bitfield graphs, per-transfer and per-peer event logs, DHT traffic graphs | TIX (most detailed), qBT (peers, pieces) | lt alerts and stats. Medium UI effort | S23 | High |
| 88 | Statistics and peer info | Speed graphs, resolve peer hostnames and countries (GeoIP), tracker favicons, free disk space in status bar | qBT | App layer; GeoIP DB licensing | S9, S10 | High |
| 89 | Media conversion and device casting | Transcoding, UPnP/DLNA browsing and sending content to devices | BBT | FFmpeg builds (licence: LGPL/GPL) and DLNA stack. Hard | S15 | High |
| 90 | Paid add-ons: antivirus, converter, ad removal, bundled VPN | Pro tiers add malware scanning, file conversion, instant HD playback; Pro+VPN bundles CyberGhost | µT only | Business features, not protocol | S19, S21 | Medium |
| 91 | Android TV / Leanback and Chromebook UI | TV-optimised interface | LT, BBT-A | App layer | S6, S17 | High |
| 92 | Themes and tablet layouts | Light/dark/black themes, Material design, tablet UI | LT, FLUD, BBT-A, aT (tablet UI) | App layer | S6, S17, S26, S29 | High |
| 93 | Power management | Prevent system sleep while torrents are active | qBT | Android wake/Wi-Fi locks; battery-optimisation exemptions | S9 | High |
| 94 | Tag discovery | See how other users tagged a torrent | BBT only | BiglyBT overlay | S15 | High |
| 95 | Publishing feeds | Create RSS feeds/subscriptions to share with others; RSS-to-chat publisher plugin | BBT only | App layer | S15 | High |
| 96 | Cookie management for tracker/site downloads | Supply cookies used when fetching .torrent files or RSS from private sites | qBT 5.1 | App layer (cookie jar) | S10, S11 | High |
| 97 | Licensed content portal | In-app free music/video from partners ("BitTorrent Now") | µT Android only | Business feature | S20 | Medium |
| 98 | Cloud/video-site search integration | Search YouTube, SoundCloud, Archive.org and torrent indexes in one UI; preview stream before download; music library/player | FW only | Out of this team's scope (site extraction); legal risk | S30 | Medium |
| 99 | Built-in browser, file manager, Wi-Fi file transfer | Reported zetaTorrent differentiators | ZETA | UNVERIFIED: store page could not be read this session | none | Low/Unverified |

### 2.6 Client-by-client notes (verified facts only unless tagged)

| Client | Licence | Engine | Latest version seen | Notes |
|---|---|---|---|---|
| qBittorrent | GPLv3+ with OpenSSL exception (Wikipedia article); comparison table says GPL-2.0-or-later | lt (2.1.x default from 5.3) + Qt 6 | 5.3.0, 19 Oct 2026 (S10) | Reference feature set: RSS, Python search plugins, WebUI/WebAPI, sequential, creator, categories, tags, IP filter, experimental I2P. Release notes warn 2.1.x may upload slower for heavy seeders. |
| Transmission | GPL-2.0-only or GPL-3.0-only (S1) | libtransmission | 4.1.3, 30 Jun 2026 (S12) | 4.1 added sequential download, JSON-RPC 2.0, preferred transport, IPv6 LPD. No RSS, no search, no super-seeding per S1. |
| Deluge | GPL-3.0-or-later | lt + Python | 2.2.0, 28 Apr 2025 (S14) | Daemon + GTK/web/console; features delivered as plugins. Built-in plugin names (AutoAdd, Blocklist, Execute, Extractor, Label, Notifications, Scheduler, Stats, Toggle, WebUi) are UNVERIFIED this session. |
| BiglyBT | GPL-2.0-or-later | Own Java core (Vuze fork) | Wikipedia infobox lists 1.3.3 (Sept 2023) for one line; desktop numbering unclear (S16) | Largest set of unique features: swarm merging, Vuze DHT, I2P plugin, chat/ratings, tag and swarm discovery, meta-search templates, media conversion, DLNA, WebTorrent tracker. |
| µTorrent / BitTorrent | Proprietary, adware | Own C++ | Windows 3.6.0 (Jan 2024); Android 8.2.2 (Mar 2024) per Wikipedia; Play listing updated Aug 2026 | History of bundled software incidents (toolbars, 2015 crypto-miner). Android app: players, selective download, Wi-Fi-only, ads. |
| Tixati | Proprietary, no ads | Own C++ | 3.44 (S22) | Android builds are experimental direct-download APKs (Android 7+), without RSS, Channels or Scheduler. |
| LibreTorrent | GPLv3+ | libtorrent4j | 4.1.1, 28 Jul 2026, Android 7.0+ (S7) | Open-source reference for Android. |
| Flud | Proprietary, ad-supported (paid ad-free version: UNVERIFIED) | lt (UNVERIFIED) | Play listing updated 19 Oct 2026; 10M+ installs | Folder priorities, RSS, sequential, move while downloading, proxy, IP filter. |
| tTorrent | Proprietary; Lite has ads and a 250 kB/s cap (S28, third-party) | UNVERIFIED | Play listing updated 5 Apr 2025; 10M+ installs | Torrent creation, labels with paths, Transdroid-compatible web interface, IP filter, proxy. |
| BiglyBT Android | GPL-2.0-or-later | BiglyBT core | 1.3.4.3, Oct 2023 (S17) | Also a remote for BiglyBT/Transmission RPC. F-Droid flags tracking (version check) and non-free network services. No release since 2023 seen. |
| zetaTorrent | Proprietary (UNVERIFIED) | UNVERIFIED | Not retrieved | See ID 99. |
| aTorrent | Proprietary | Changelog cites an lt update | 2.2.0.8, Mar 2017 on Uptodown (S29) | "Autotrackers" (auto-add tracker list), tablet UI, Wi-Fi management. Appears stale. |
| FrostWire | GPL-3.0-or-later | lt via jlibtorrent | Android 2.9.4, Dec 2024 (S30) | Maintains jlibtorrent (MIT). |

## 3. Part (b): Other transfer protocols and sources

### 3.1 HTTP family and multi-source metadata

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 100 | HTTP/1.1 with Range resume | Byte-range requests, persistent connections, chunked encoding, resume of partial files | aria2, curl, every download manager | OkHttp (Apache-2.0, min API 21), libcurl. Easy | S33, S36, S39 | High |
| 101 | Segmented multi-connection download | Split one file across several connections/servers; aria2 defaults: 1 connection per server, 5 splits per download | aria2, IDM-class managers | App layer over any HTTP client. Easy/Medium (merge, retry, server limits) | S33, S34 | High |
| 102 | HTTP/2 | Multiplexed streams on one socket | OkHttp, Cronet, libcurl. aria2 manual does not mention HTTP/2 | OkHttp or Cronet. Note: multiplexing changes the benefit of segmentation (UNVERIFIED performance claim) | S34, S36, S37, S39 | High |
| 103 | HTTP/3 over QUIC | UDP-based transport | Cronet (HTTP/3 over QUIC listed), libcurl (ngtcp2 backend non-experimental; quiche experimental). OkHttp page does not mention HTTP/3 | Cronet (Play Services-provided or embedded; embedding adds several MB: UNVERIFIED) or native libcurl+ngtcp2 build (Hard build). Medium | S36, S37, S38 | High |
| 104 | TLS features | TLS 1.3, ALPN, certificate pinning (OkHttp); client certificate auth and peer verification (aria2) | OkHttp, aria2, curl | OkHttp uses platform TLS; Conscrypt optional | S33, S36 | High |
| 105 | HTTP authentication | Basic, Digest, NTLM, Negotiate/Kerberos (libcurl); netrc (aria2) | curl, aria2 | OkHttp Authenticator for Basic/Digest (Digest/NTLM need add-on code: UNVERIFIED) | S33, S39 | High |
| 106 | Request customisation | Cookies load/save, custom headers, referer, user agent | aria2, curl | OkHttp interceptors + CookieJar. Easy | S33, S34 | High |
| 107 | Proxy support for HTTP downloads | HTTP proxy with auth, SOCKS, environment-style config, proxy tunnelling | aria2, curl | OkHttp Proxy/ProxySelector (SOCKS via java.net.Proxy: UNVERIFIED) | S33, S39 | High |
| 108 | Content decoding | gzip/deflate (aria2, OkHttp transparent gzip), Brotli (Cronet) | aria2, OkHttp, Cronet | Built in | S33, S36, S37 | High |
| 109 | IPv6 and Happy Eyeballs | Dual-stack racing; failover to alternate IPs | aria2, OkHttp | Built in | S33, S36 | High |
| 110 | Checksum verification | Verify whole-file and chunk hashes (aria2 --checksum, Metalink piece hashes) | aria2 | java.security MessageDigest. Easy | S33, S34 | High |
| 111 | Multi-source (mirror) download | One file from several URLs/protocols at once, including mixing HTTP/FTP with BitTorrent | aria2 | App layer; aria2 embedded is the shortcut | S33 | High |
| 112 | Metalink v3 and v4 (RFC 5854) | XML listing mirrors with priority and location, hashes, chunk checksums, PGP signatures, and P2P links (torrent, ed2k, magnet); .metalink and .meta4 | aria2, Wget, KGet; curl removed its support | No Android library identified; XML parser + own logic. Easy/Medium | S33, S35 | High |
| 113 | Metalink/HTTP (RFC 6249) | Mirror and hash metadata in HTTP response headers | aria2 | Header parsing at app layer | S33, S35 | High |
| 114 | Batch input | Read a list of URIs from a file or stdin; pattern/batch add | aria2 | App layer | S33 | High |

### 3.2 File-transfer and network file-system protocols

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 115 | FTP | Passive/active mode, ASCII/binary type, connection reuse, resume (REST: UNVERIFIED), directory listing and recursive folder download | aria2, curl, Synology DS (UNVERIFIED) | Apache Commons Net 3.13.0 (Apache licence; 15 Mar 2026). Easy | S34, S39, S44 | High |
| 116 | FTPS | FTP over TLS (explicit/implicit) | curl, Commons Net | Commons Net FTPSClient. Easy | S39, S44 | High |
| 117 | SFTP | File transfer over SSH; host-key verification (known_hosts), password/public-key/keyboard-interactive auth, security keys | aria2 (via libssh2), curl, rclone | sshj 0.40.0 (Apache-2.0; SFTP v0-3; must be >= 0.38.0 for Terrapin fix). Easy/Medium (needs BouncyCastle/EdDSA on Android: UNVERIFIED) | S33, S40 | High |
| 118 | SCP | Legacy copy over SSH | curl, sshj | sshj. Easy | S39, S40 | High |
| 119 | WebDAV | HTTP extension for remote folders (PROPFIND listing, auth); used by Nextcloud/ownCloud and many NAS (UNVERIFIED examples) | rclone | sardine-android (Apache-2.0, OkHttp-based; release recency unknown) or raw OkHttp. Easy | S43, S45 | High |
| 120 | SMB / CIFS | Windows/NAS shares; SMB2/3, NTLM and SPNEGO auth, signing/sealing, DFS | rclone | smbj 0.13.0 (Nov 2023; licence file not read, Apache-2.0 UNVERIFIED) or jcifs-ng 2.1.9 (LGPL-2.1; SMB1 to 2.1 default, experimental SMB3). Medium: maintenance of both looks slow | S41, S42, S43 | High |
| 121 | NFS | Unix network file system | Kodi-class apps (UNVERIFIED) | EMC nfs-client 1.1.0 (Apache-2.0, NFSv3 only, about 4 years old) or native libnfs via JNI (licence UNVERIFIED). Hard; privileged-port and auth issues (UNVERIFIED) | S47 | Medium |
| 122 | rsync | Delta-transfer sync over rsync daemon or SSH | No Metalink client supports it (S35) | yajsync (GPLv3+, subset of protocol 30, self-described unstable, last copyright 2016), or bundling a native rsync binary (GPLv3: UNVERIFIED). Hard, licence-contaminating | S35, S46 | High |
| 123 | Long-tail libcurl protocols | DICT, FILE, GOPHER(S), IMAP(S), LDAP(S), MQTT(S), POP3(S), RTSP, SMTP(S), TELNET, TFTP, WS/WSS | curl | Native libcurl via JNI (curl licence MIT-style: UNVERIFIED). Commons Net also has TFTP, Telnet, NNTP | S39, S44 | High |

### 3.3 Other P2P networks

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 124 | ed2k links and transfers | ed2k:// links identify files by MD4 hash-list root; 9.28 MB chunks each with MD4; chunk-level sharing during download; MD4 is collision-prone. AICH corruption handling: UNVERIFIED | eMule, aMule, MLDonkey, Shareaza; Synology DS (UNVERIFIED) | jed2k Java library + "Mule on Android" app (licence file not read). Medium/Hard; protocol has no formal spec | S48, S49 | High |
| 125 | Kad (eMule Kademlia) | Serverless keyword and source search | eMule, aMule | jed2k: keyword search and source lookup implemented; firewalled/buddy support and publishing listed as future work. Hard | S48, S49 | High |
| 126 | ed2k server search | Keyword search with size/type filters via servers; server lists change often; fake/hostile servers have existed | eMule family | jed2k supports server search | S48, S49 | High |
| 127 | Usenet / NNTP binary download | Fetch article segments from a paid news server (ports 119, 563 TLS); many connections in parallel; retention matters | NZBGet, SABnzbd (UNVERIFIED), Synology DS (UNVERIFIED), TorBox (cloud) | Commons Net NNTP client, or NZBGet (GPL-2.0, C++; Android 5.0+ aarch64 supported per repo) as bundled binary/remote. Medium | S44, S50, S53 | High |
| 128 | NZB files | XML index of message-IDs, groups, sizes and segment numbers (format 1.1, 2009, from Newzbin) | NZBGet and all Usenet downloaders | XML parsing. Easy | S52 | High |
| 129 | yEnc / uuencode decoding | Binary-to-text decoding and multi-part reassembly | Usenet downloaders | No Java library verified; simple to implement, SIMD-optimised native decoders exist (UNVERIFIED). Medium | S52, S53 | Medium |
| 130 | PAR2 repair and auto-unpack | Parity repair of missing segments; then unrar/unzip | NZBGet (docs list post-processing topics; details not read) | Native par2 port needed (par2cmdline is GPL: UNVERIFIED); unrar licence restrictions (UNVERIFIED). Hard, CPU-heavy on phones | S51, S53 | Medium |
| 131 | NZB automation | RSS feeds with duplicate check; indexer (Newznab-style: UNVERIFIED) search; API | NZBGet | App layer | S51 | Medium |
| 132 | IPFS via HTTP gateway | Fetch /ipfs/{cid} or /ipns/{name} through path or subdomain gateways without running a node | IPFS gateways | Plain HTTP client. Easy | S54 | High |
| 133 | IPFS trustless (verified) retrieval | Request raw blocks or CAR archives (format=raw / format=car, dag-scope, entity-bytes) and verify hashes locally so the gateway need not be trusted | Trustless gateway spec | Needs CID/multihash/UnixFS/CAR decoding; no maintained Kotlin library verified. Medium | S54 | High |
| 134 | IPFS native node on device | Full libp2p/bitswap node | Kubo (desktop) | gomobile-ipfs is archived and unmaintained since 2023. Hard; battery/data heavy. Not recommended | S55 | High |
| 135 | IPNS names | Mutable names resolving to CIDs; signed IPNS records can be fetched verifiably | Gateways | Via gateway; record verification is extra work | S54 | High |
| 136 | Gnutella and Gnutella2 | Decentralised search-and-download network; leaf/ultrapeer topology; active clients per Wikipedia: gtk-gnutella, Shareaza, WireShare; G2 is a separate, smaller protocol | gtk-gnutella, WireShare, Shareaza | No Android/JVM library verified (historic Java code in LimeWire/WireShare lineage: UNVERIFIED). Hard; small user base. Low priority | S56 | Medium |
| 137 | Soulseek | Central-server search and chat, direct single-source transfers, folder downloads, wishlists, queues with donor privileges; third-party clients are discouraged but not prohibited | SoulseekQt, Nicotine+, slskd, Seeker (Android, C#, GPL-3.0 with additional terms) | No JVM library verified; Seeker uses modified Soulseek.NET (C#). Would need a Kotlin port from the Nicotine+ protocol notes. Hard; network-etiquette risk (sharing is expected) | S57, S58 | High |
| 138 | Direct Connect (NMDC and ADC) | Hub-centred network: hub handles discovery/chat, transfers peer-to-peer; TTH (Tiger tree) hashes; upload slots; active/passive modes; NMDC has no official spec | DC++, AirDC++, others | No Android library verified. Hard. Hubs are often private communities | S59 | Medium |
| 139 | Advanced DC features | Segmented multi-source downloads, multiple connections per user, partial file sharing, encrypted transfers, share profiles per hub, partial file lists, Web API | AirDC++ Web Client | Could be driven remotely via AirDC++ Web API rather than implemented | S60 | High |
| 140 | Tor / .onion downloads | Route HTTP(S) and other TCP downloads through Tor; fetch from onion services | Tor Browser, Orbot; BBT uses Tor for search traffic | tor-android 0.4.9.12 (Guardian Project; min API 24; four ABIs; licence file not read, BSD-style UNVERIFIED) exposing SOCKS; or require Orbot. Arti (Rust) says proxy and onion-service support are ready for use but not all C-Tor features exist; Android embedding not documented on its site. Medium. BitTorrent over Tor is discouraged by the Tor Project (UNVERIFIED) | S15, S61, S62 | High |
| 141 | I2P / eepsite downloads | Fetch .i2p sites through the router's HTTP proxy; I2P-internal torrents (see ID 19); apps talk to the router via SAM | I2P Android app, i2pd, I2PSnark, BBT | i2pd-android (BSD-3-Clause) as bundled/companion router, or the official I2P Android app. Medium/Hard: slow tunnel build-up, battery | S63, S64 | High |
| 142 | Gemini | Lightweight TLS-based document protocol (port 1965, trust-on-first-use certificates) | Gemini browsers | UNVERIFIED (official FAQ blocked): no library checked; protocol is simple enough to implement over TLS sockets. Easy | none | Low/Unverified |
| 143 | Gopher | Legacy menu/document protocol (port 70); gophers = over TLS | libcurl supports GOPHER and GOPHERS | libcurl or trivial socket code. Easy | S39 | High (curl support) |

### 3.4 Local, browser, object-store, developer and feed sources

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 144 | data: URLs | Inline base64/percent-encoded payload saved as a file | Browsers | Pure decoding. Easy. UNVERIFIED (no source read) | none | Low/Unverified |
| 145 | blob: URLs | Browser-memory object URLs; only resolvable inside the page that created them, so capture needs an in-app WebView/JS bridge or browser extension | Browsers | Requires in-app browser with injected script. Medium. UNVERIFIED | none | Low/Unverified |
| 146 | file: and content: URIs | Copy/import from local storage or other apps' providers | Android | ContentResolver/SAF. Easy. UNVERIFIED | none | Low/Unverified |
| 147 | Amazon S3 and S3-compatible stores | Object GET with Range, bucket listing, presigned URLs, SigV4 auth; MinIO/Ceph/Wasabi/B2 compatible | rclone | AWS SDK for Kotlin (Android support and min API not confirmed on the page read) or hand-rolled SigV4 over OkHttp; MinIO Java SDK (UNVERIFIED). Medium | S43, S85 | Medium |
| 148 | Azure Blob Storage | Blob GET with Range, SAS URLs | rclone | Azure SDK for Android/Java (UNVERIFIED) or REST over OkHttp. Medium | S43 | Medium |
| 149 | Google Cloud Storage | Object GET (JSON/XML API), signed URLs | rclone | REST over OkHttp; S3-interop mode (UNVERIFIED). Medium | S43 | Medium |
| 150 | rclone as a universal backend | 70+ storage backends (S3, GCS, Drive, Dropbox, OneDrive, Box, B2, SFTP, FTP, WebDAV, SMB, Mega, pCloud, Proton Drive, iCloud Drive, etc.), plus crypt, union, mount, serve | rclone | Go binary; Android embedding via gomobile/librclone not documented on the page read (UNVERIFIED; third-party Android front-ends exist: UNVERIFIED). Licence MIT (UNVERIFIED). Large binary. Medium/Hard | S43 | Medium |
| 151 | Git clone/fetch | Download a repository over HTTPS/SSH (smart protocol), shallow clone | git | Eclipse JGit (EDL 1.0 / BSD-3-Clause; JGit 6+ needs Java 11 APIs, which may not all exist on Android: UNVERIFIED; older 5.x targets Java 8). Medium | S66 | High |
| 152 | Git LFS | Fetch large-file objects via LFS batch API | git-lfs | JGit org.eclipse.jgit.lfs module, or direct HTTP calls. Medium | S66 | High |
| 153 | OCI / Docker registry pulls | GET manifests and blobs by tag/digest, verify digests, Range for resume, referrers API; token auth is outside the spec; do not forward Authorization across hosts on redirect | docker, skopeo (UNVERIFIED) | Plain HTTP + JSON + SHA-256. Easy/Medium (token auth per registry) | S65 | High |
| 154 | Language/OS package registries | Fetch artefacts from npm, PyPI, Maven Central, apt/rpm repos, F-Droid repos with checksum/signature verification | Package managers | All are HTTP + metadata formats; per-registry resolvers at app layer. UNVERIFIED (no sources read) | none | Low/Unverified |
| 155 | Podcast / RSS enclosures | Subscribe to feeds, auto-download enclosure media, episode limits | Podcast apps; same engine as torrent RSS (ID 77) | Feed parser at app layer. Easy. UNVERIFIED | none | Low/Unverified |
| 156 | Email attachments | Connect to IMAP/POP3 mailbox and save attachments by rule | Mail clients | Commons Net has IMAP(S)/POP3(S) primitives; Jakarta/Angus Mail on Android (UNVERIFIED); OAuth needed for Gmail/Outlook (UNVERIFIED). Medium | S44 | Medium |
| 157 | LocalSend-compatible LAN transfer | Cross-platform device-to-device transfer on the local network, HTTPS-encrypted, optional PIN; protocol details not read | LocalSend (Apache-2.0 per site footer) | Implement the open protocol (spec not read: UNVERIFIED). Medium | S67 | Medium |
| 158 | Nearby Connections | Offline peer-to-peer transfer over Bluetooth, BLE and Wi-Fi with bytes/file/stream payloads | Android apps using Google's Nearby SDK | Part of Google Play services Nearby SDK, so unavailable on de-Googled devices (implied, not stated). Easy where available | S68 | High |
| 159 | Wi-Fi Direct / hotspot / built-in HTTP server | Device creates a direct link or serves files over local HTTP so any browser can pull them | SHAREit-class apps, ZETA (UNVERIFIED) | Android WifiP2pManager + embedded HTTP server. Medium. UNVERIFIED | none | Low/Unverified |
| 160 | DLNA / UPnP media-server pull | Browse and download from DLNA servers on the LAN | BBT (serves and sends) | UPnP library needed (UNVERIFIED). Medium | S15 | Medium |
| 161 | Embedded aria2 engine | One native binary handling HTTP(S), FTP, SFTP, BitTorrent (v1), Metalink with JSON-RPC control; documented Android build (NDK r21e, static c-ares/OpenSSL/expat/zlib/libssh2) | aria2; Android wrappers such as Aria2App (UNVERIFIED) | GPL-2.0: running it as a separate executable controlled over RPC is the usual isolation approach (legal review needed). Latest release date not seen. No v2 torrents or HTTP/2 mentioned | S33, S34 | High |
| 162 | Embedded libcurl engine | Native multi-protocol transfer library with stable C API, HTTP/3 option | curl | JNI wrapper needed; build complexity for Android with TLS/QUIC backends. Medium/Hard | S38, S39 | High |

### 3.5 Android platform constraints that cut across every protocol

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 198 | Long-running background transfers | Apps targeting API 35+ get at most 6 hours per 24 hours of dataSync foreground-service time while in background; on timeout the service must stop within seconds or the app crashes. User-initiated data transfer jobs (API 34+, RUN_USER_INITIATED_JOBS, must be scheduled while visible, need a notification) are the documented alternative | All Android download/torrent apps | Design decision: UIDT for downloads; seeding 24/7 has no clean sanctioned path (UNVERIFIED which FGS type competitors use). Lower targetSdk is possible for a non-Play APK but triggers install warnings (UNVERIFIED) | S81, S82 | High |
| 199 | 16 KB page-size native libraries | Native .so files must be built for 16 KB pages on newer devices; jlibtorrent states compliance | Any app with JNI engines (lt, aria2, curl, tor, i2pd) | Rebuild every native dependency; verify libtorrent4j builds (UNVERIFIED) | S5 | Medium |
| 200 | Developer verification for sideloaded apps | From September 2026 in Brazil, Indonesia, Singapore, Thailand and globally in 2027, apps installed on certified Android devices must come from a verified developer, including APKs outside Play | Android platform policy | Register in the Android Developer Console; identity disclosure may matter for a torrent/debrid product | S83 | Medium (news source; timeline may have shifted) |
| 201 | Storage access | Play build of LibreTorrent lacks full file access on Android 12+; SAF used for SD cards | LT, BBT-A | Non-Play APK can request all-files access; engines that want POSIX paths (lt, aria2) are awkward with SAF | S6, S17 | High |
| 202 | Local-network permission | Apps targeting Android 17 (API 37) that talk to LAN devices may need runtime ACCESS_LOCAL_NETWORK | Affects LSD, UPnP/NAT-PMP, SMB, NFS, DLNA, LocalSend, remote control on LAN | Plan permission UX | S61 | Medium (stated in tor-android README) |
| 203 | Licence compatibility of reused engines | GPL: LibreTorrent, BiglyBT, qBT, aria2, NZBGet, yajsync, Seeker. LGPL: jcifs-ng. Permissive: libtorrent4j/jlibtorrent (MIT), OkHttp, sshj, sardine-android, Commons Net, nfs-client (Apache-2.0), JGit (EDL/BSD-3), TDLib (BSL-1.0), i2pd-android (BSD-3) | All | Decide open vs closed source before picking engines | S4, S5, S6, S33, S36, S40, S42, S44, S45, S46, S47, S50, S63, S66, S70 | High |

## 4. Part (c): Cloud, hoster, debrid and remote-control integrations

### 4.1 Cloud storage and messaging sources

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 164 | Google Drive file download | files.get with alt=media; Range for partial/resume; check capabilities.canDownload; long-running files.download operations; revisions | Drive API v3 | REST over OkHttp with OAuth 2.0 (Google Sign-In/Credential Manager on Android: UNVERIFIED flow for non-Play APK; needs Google Cloud project and, for broad Drive scopes, app verification: UNVERIFIED). Medium | S71 | High |
| 165 | Google Workspace document export | files.export to PDF/DOCX/XLSX etc.; exported content capped at 10 MB; no partial download; exportLinks as alternative | Drive API | Same | S71 | High |
| 166 | Drive public links, abuse flag and quota handling | Abuse-flagged files need acknowledgeAbuse=true and only the owner may download; public-link downloads without API (confirm-token page, "download quota exceeded" errors) are UNVERIFIED and change often | Drive | Public-link scraping is brittle; API path preferred | S71 | High (API), Low (public-link behaviour) |
| 167 | OneDrive / SharePoint download | GET .../content returns 302 to a short-lived pre-authenticated URL (also exposed as @microsoft.graph.downloadUrl); send Range to that URL, without Authorization header; Files.Read scope | Microsoft Graph | REST + MSAL for Android (UNVERIFIED) or generic OAuth PKCE. Medium | S72 | High |
| 168 | OneDrive shared-link download | /shares/{encoded sharing URL}/driveItem/content | Microsoft Graph | Same | S72 | High |
| 169 | Dropbox | files/download, shared-link file download, temporary links, zip download of folders, OAuth PKCE | Dropbox API v2 | Official Java SDK (licence MIT: UNVERIFIED). Details UNVERIFIED: docs page body was not retrievable | S84 | Low/Unverified |
| 170 | MEGA public links with client-side decryption | End-to-end encrypted storage; file key travels in the link fragment and data is AES-decrypted on the device (cipher mode details UNVERIFIED) | MEGA apps, MEGAcmd, rclone (Mega backend), JDownloader (UNVERIFIED) | Official C++ SDK with Java bindings (licence: Wikipedia mentions a source-available "Mega Limited Code Review Licence" for client code; SDK licence UNVERIFIED) or independent implementation of the documented crypto (UNVERIFIED). Hard | S43, S74 | Medium |
| 171 | MEGA account, folders and transfer quota | Login, browse cloud drive, folder links; free-tier transfer quota limits (figures UNVERIFIED) | MEGA | As above | S74 | Low/Unverified |
| 172 | MediaFire | Resolve share page to direct link; official developer API status UNVERIFIED (docs page errored); community tools scrape the download page | JDownloader-class tools (UNVERIFIED) | HTML scraping; brittle. Medium | none | Low/Unverified |
| 173 | pCloud | HTTP/JSON API (and binary protocol); getfilelink, public-link download (getpublinkdownload), OAuth 2.0; separate US (api.pcloud.com) and EU (eapi.pcloud.com) hosts; official Java SDK | pCloud, rclone | Official Java SDK (licence UNVERIFIED) or REST. Easy/Medium | S43, S73 | High |
| 174 | Telegram file downloads | Log in as the user and download files/media from chats and channels | Telegram clients | TDLib (BSL-1.0, Android supported, Java via JNI; version 1.8.x). Requires app api_id/api_hash from Telegram and compliance with Telegram API terms (UNVERIFIED this session); file-size limits 2 GB / 4 GB Premium (UNVERIFIED). Large native library. Medium/Hard | S69, S70 | High (library), Low (limits/terms) |

### 4.2 Debrid / premium link generators and cloud-torrent services

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 175 | Real-Debrid: unrestrict hoster links | /unrestrict/check, /unrestrict/link (optional password), /unrestrict/folder; returns direct HTTPS link | Real-Debrid | REST over OkHttp; 250 requests/minute limit. Easy | S75 | High |
| 176 | Real-Debrid: cloud torrents | addMagnet, addTorrent, selectFiles, list/info, activeCount, availableHosts, delete; then unrestrict resulting links | Real-Debrid | REST. Easy. instantAvailability was disabled in Nov 2024 per TorrentFreak, together with hash/keyword filters | S75, S80 | High |
| 177 | Link container decryption | DLC, CCF, CCF3, RSDF container files decoded server-side (RD) or returned as link lists (Premiumize) | Real-Debrid, Premiumize, JDownloader | Via provider API. Easy | S75, S77 | High |
| 178 | Debrid streaming/transcode links | Transcoded stream links and media info per file (RD); stream-quality selection (AllDebrid) | Real-Debrid, AllDebrid | REST | S75, S76 | High |
| 179 | AllDebrid: link unlock and magnets | /link/unlock with delayed-link polling, /link/infos, redirector extraction, magnet upload (URI/hash/file), status with "live mode" deltas, files, restart, delete; saved links and history; 12 req/s and 600 req/min | AllDebrid | REST. Easy | S76 | High |
| 180 | Device-friendly auth for debrid | RD OAuth2 device flow (special variant for open-source apps issuing per-user credentials); AllDebrid PIN flow with new-location verification (AUTH_BLOCKED); Premiumize device code and PKCE | RD, AllDebrid, Premiumize | Easy. Do not embed private API tokens in a public APK | S75, S76, S77 | High |
| 181 | Premiumize: transfers and direct download | transfer/create (URI or file into cloud), transfer/directdl (direct links without storing), list/retry/delete, folder and item browsing, zip generation | Premiumize | REST. Easy | S77 | High |
| 182 | Cache check ("instant" availability) | cache/check tells whether a link/hash is already cached; services/list gives which hosts support cache/directdl/queue plus URL regexes | Premiumize (RD removed its equivalent) | REST | S77, S80 | High |
| 183 | TorBox | Combined torrent, Usenet and web-download/debrid cloud with API and integrations | TorBox | API details UNVERIFIED (docs blocked to our fetcher) | S78 | Low/Unverified |
| 184 | Supported-host detection | Fetch provider host lists, domains and URL regexes to auto-route pasted links to the right debrid account | RD (/hosts, /hosts/regex), AllDebrid (/hosts), Premiumize (services/list) | App layer; cache lists for hours as AllDebrid suggests | S75, S76, S77 | High |
| 185 | Seedbox / remote-download workflow | Send torrent to a remote box (via ruTorrent, qBT, TR, Deluge APIs), then pull finished files over SFTP/FTPS/HTTPS with segmented transfer | Seedbox providers | Combination of IDs 115-118 and 186-191. UNVERIFIED (no provider docs read) | none | Low/Unverified |

### 4.3 Remote control of other download software

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence |
|---|---|---|---|---|---|---|
| 186 | aria2 remote (JSON-RPC) | addUri/addTorrent/addMetalink, pause/unpause/remove, tellStatus/Active/Waiting/Stopped, getPeers/getServers, global and per-task options, saveSession, multicall; HTTP or WebSocket with notifications; rpc-secret token; optional TLS | aria2 | JSON over OkHttp/WebSocket. Easy | S34 | High |
| 187 | qBittorrent remote (WebAPI v2) | Login (SID cookie; API key in 5.2+), incremental sync/maindata, full torrent management, categories/tags, RSS rules, search plugins, preferences, logs; Referer/Origin must match host | qBT | REST. Easy; API differs across versions (4.x vs 5.x) | S10, S11 | High |
| 188 | Transmission remote (RPC) | POST JSON to /transmission/rpc with X-Transmission-Session-Id (409 handshake); torrent_add/get/set/remove, session_get/set, port_test, blocklist_update, free_space, group_set; JSON-RPC 2.0 with snake_case names in 4.1, legacy hyphenated names deprecated | TR, BBT (compatible), tT web interface (Transdroid-compatible) | REST. Easy; support both dialects | S13, S15, S27 | High |
| 189 | Synology Download Station remote | Create/list/pause/delete tasks on a NAS; DS itself handles BT, HTTP/FTP, NZB, eMule and others (protocol list UNVERIFIED) | Synology DSM | Official Web API PDF exists (not read); DSM 7 uses newer DownloadStation2 APIs per community sources. UNVERIFIED details. Medium (2FA/QuickConnect) | none | Low/Unverified |
| 190 | MyJDownloader remote | Cloud-relayed (api.jdownloader.org) or direct control of JDownloader: linkgrabber, downloads, accounts, captcha, extraction, config, events; requests signed with HMAC-SHA256 and payloads AES-128-CBC encrypted with keys derived from email+password | JDownloader 2 | REST + crypto at app layer; no official Android library verified. Medium. Third-party terms of use not read | S79 | High |
| 191 | Deluge remote | Web UI JSON-RPC or daemon RPC | DEL | UNVERIFIED API details | S14 | Low/Unverified |
| 192 | AirDC++ remote | Web API for DC hubs, queue and search | AirDC++ Web Client | API not read. UNVERIFIED | S60 | Low/Unverified |
| 193 | NZBGet / SABnzbd remote | Add NZB, pause/resume, history via API | NZBGet (API reference exists), SABnzbd (UNVERIFIED) | REST/JSON-RPC. Easy | S51 | Medium |
| 194 | OAuth client patterns | Authorization Code + PKCE, device code, refresh tokens across Drive/OneDrive/Dropbox/pCloud/debrid | All cloud APIs | AppAuth-Android (UNVERIFIED) or custom. Per-provider app registration required | S71, S72, S73, S75, S77 | Medium |
| 195 | Captcha relay | List pending captcha jobs from remote JDownloader and solve/skip them from the phone | MyJDownloader | App layer | S79 | High |
| 196 | Remote archive extraction control | Query archive status, set passwords, trigger extraction on remote JDownloader | MyJDownloader | App layer | S79 | High |
| 197 | Premium account management on remote | Add/enable/refresh hoster accounts in JDownloader remotely | MyJDownloader | App layer | S79 | High |
| 163 | Make this app remotely controllable | Expose a Transmission-compatible or qBT-compatible API so existing remotes, *arr tools and browser extensions can drive the Android app | tT (Transdroid-compatible web interface), BBT | App layer (see ID 80, 81) | S27, S15 | High |

## 5. Features unique to a single product (among the products studied)

| Product | Unique feature(s) | IDs | Confidence |
|---|---|---|---|
| BiglyBT | Swarm merging across torrents | 15 | High |
| BiglyBT | Second DHT (Vuze DHT) alongside Mainline | 5 | High |
| BiglyBT | Swarm discoveries and tag discovery | 22, 94 | High |
| BiglyBT | Decentralized public chat, ratings and comments | 85 | High |
| BiglyBT | I2P installed by default as plugin, with clearnet/I2P swarm bridging | 19 | High |
| BiglyBT | VPN detection; Tor routing for search/subscription traffic | 31, 35 | High |
| BiglyBT | Rate limits per tag, peer-set (country), network and peer | 48 | High |
| BiglyBT | Built-in WebTorrent tracker; media conversion; DLNA send-to-device; publishing own feeds | 17, 89, 95 | High |
| Tixati | Channels: chat, encrypted PMs, searchable shared link lists, channel streaming, encrypted forums | 86 | Medium |
| Tixati | Per-peer event logs, DHT traffic graphs, protocol-vs-payload bandwidth charting | 87 | High |
| Tixati | Full tracker exchange support (others partial or none per Wikipedia) | 11 | Medium |
| qBittorrent | Python search-plugin ecosystem with multi-search and history | 78 | High |
| qBittorrent | Mark-of-the-Web, SSL torrents UI, subcategory inheritance, per-category share limits, API-key WebAPI auth, tracker list from URL | 67, 18, 54, 70, 12 | High |
| qBittorrent | Exposes the deepest set of libtorrent tuning options (SSRF mitigation, choker algorithm, peer turnover, watermarks) | 36, 37, 61, 74 | High |
| Transmission | Bandwidth groups; "sequential from piece N"; dual legacy + JSON-RPC 2.0 API | 48, 41, 81 | High |
| Deluge | Feature set built almost entirely from plugins; daemon with three interchangeable front ends | 82, 84 | High |
| µTorrent | Paid tiers with antivirus, converter, bundled VPN; auto-shutdown; licensed content portal on Android; built-in playlist player | 90, 66, 97, 43 | Medium |
| LibreTorrent | Only open-source Android client found with v2 + WebTorrent + streaming + RSS + creation + Android TV in one app | 14, 17, 43, 77, 75, 91 | High |
| Flud | Folder-level priorities stated explicitly | 40 | Medium |
| tTorrent | Transdroid/Transdrone-compatible web interface on the phone; labels with custom save paths | 80, 54 | Medium |
| aTorrent | "Autotrackers" (auto-append tracker list to every torrent); qBT later added a similar URL-sourced list | 12 | Medium |
| FrostWire | Integrated cloud search (YouTube, SoundCloud, Archive.org) with previews and music library | 98 | Medium |
| aria2 | One job downloading the same file simultaneously from HTTP/FTP mirrors and a BitTorrent swarm; Metalink v3/v4 + Metalink/HTTP | 111, 112, 113 | High |
| Premiumize | Public cache-check endpoint and zip generation | 182, 181 | High |
| AllDebrid | "Live mode" delta status polling; redirector link extraction | 179 | High |
| Real-Debrid | Device flow variant that issues per-user client credentials for open-source apps | 180 | High |
| MyJDownloader | Remote captcha solving and end-to-end encrypted relay API | 190, 195 | High |
| zetaTorrent | Built-in browser / file manager / Wi-Fi transfer | 99 | UNVERIFIED |

Note: "unique" is relative to the products examined here; other clients not in scope (BitComet, KTorrent, rTorrent, Vuze) may share some.

## 6. Legal and risk notes per protocol

This is an engineering risk summary, not legal advice. Client counsel should review before release.

| Area | Notes | Source / status |
|---|---|---|
| BitTorrent (general) | The protocol and clients are lawful general-purpose tools; liability arises from what users share. Uploading is inherent to the protocol, so users are exposed to copyright notices; IP addresses are visible to the swarm. Mitigations expected by users: encryption, proxy/VPN binding, IP filters, ratio limits, no upload on mobile data | UNVERIFIED general knowledge |
| Torrent search plugins / built-in indexes | Shipping pre-configured piracy-site search raises contributory-infringement risk far above shipping a neutral client. qBT ships search as user-installed plugins. Google Play once rejected BiglyBT merely over the word "BitTorrent" in its listing | S8, S16 |
| WebTorrent | libtorrent's own release notes warn that enabling it significantly widens attack surface; consider off by default | S3 |
| DHT / PEX / LSD | Background UDP traffic, battery and metered-data cost; LSD and port mapping touch the local network (new permission on Android 17) | S61 (permission); cost UNVERIFIED |
| µTorrent-style monetisation | History of bundled toolbars and a silently installed crypto-miner damaged that brand; avoid | S19 |
| ed2k / Kad | Network has a long enforcement history: Razorback2 seizure (2006), MetaMachine's 30 million USD settlement (2006), server shutdowns by injunction (2007); fake servers run by anti-piracy firms; MD4 collisions allow corrupt chunks | S49 |
| Gnutella | LimeWire shut down by court order in 2010 | S56 |
| Soulseek | Sued by French music-industry groups (2008); network applies blacklists; third-party clients are tolerated but discouraged, and badly behaved clients harm the network | S57 |
| Direct Connect | Protocol abused for DDoS via hub redirects (CTM exploit 2006-2007); hubs can be private and impose share rules | S59 |
| Usenet | Providers rely on safe-harbour style notice-and-takedown; ISPs often block binaries groups; requires paid provider and indexer accounts; some providers log | S53 |
| Tor | Exit-node traffic is observable; heavy downloads burden the volunteer network; torrenting over Tor is discouraged (UNVERIFIED); embedding Tor adds export/censorship considerations in some countries (UNVERIFIED) | S61, S62 |
| I2P | Slow by design; outproxies are few (one default operator named as of 2022); since 2.6.0 I2P is not reachable over Tor | S64 |
| IPFS | Public gateways can rate-limit or block content; untrusted gateways can serve wrong data unless verified retrieval is used | S54 |
| Debrid services | Real-Debrid introduced hash/keyword filters, blocked some hosters, restricted its API and removed instant availability after a formal notice from French film distributors (FNEF); it also announced action against "counterfeit" third-party apps. Any debrid integration can break without notice and may attract rightsholder attention to the app | S80 |
| Hoster scraping (MediaFire, public Drive links, etc.) | Bypassing download pages, wait timers or captchas may breach site terms; behaviour changes frequently | UNVERIFIED |
| Cloud APIs (Drive, OneDrive, Dropbox, pCloud) | Each needs a registered OAuth app; broad scopes can require vendor review; API terms may restrict "download manager" use (UNVERIFIED). Drive requires warning users before acknowledgeAbuse | S71 |
| Telegram | Third-party clients need their own api_id and must follow Telegram's API terms; mass downloading may trigger flood limits or bans (UNVERIFIED) | S69, S70 |
| MEGA | SDK/client licence appears source-available rather than permissive; transfer quotas throttle free users (UNVERIFIED specifics) | S74 |
| MyJDownloader | Credentials-derived keys: the app handles the user's JD password; terms for third-party clients not read | S79 |
| Remote control (qBT, TR) | Web control surfaces are attack targets: Transmission 4.1.3 fixed a CSRF issue; qBT enforces Referer/Origin checks. If this app exposes a web UI, the same hardening applies | S11, S12 |
| GPL reuse | Reusing LibreTorrent, BiglyBT, aria2, NZBGet, yajsync or Seeker code obliges source release under GPL terms for combined works | S6, S16, S33, S46, S50, S58 |
| Android policy | Developer verification for sideloaded APKs (2026-2027 rollout) removes anonymity of the publisher; 6-hour dataSync cap constrains seeding | S81, S83 |
| SSH libraries | sshj versions up to 0.37.0 are vulnerable to Terrapin (CVE-2023-48795) | S40 |

## 7. Suggested library short-list (for the architect; research view, not a design)

| Need | Candidate | Licence | Maintenance signal seen | Risk |
|---|---|---|---|---|
| BitTorrent engine | libtorrent 2.1 via libtorrent4j or jlibtorrent | MIT wrappers; lt BSD (UNVERIFIED) | LibreTorrent 4.1.1 (Jul 2026) ships on libtorrent4j; jlibtorrent README carries 2026 copyright and 16 KB notes | Low |
| HTTP/1.1 + HTTP/2 | OkHttp 5.x | Apache-2.0 | Active | Low |
| HTTP/3 | Cronet, or libcurl + ngtcp2 | BSD-style (UNVERIFIED) / curl licence (UNVERIFIED) | Active | Medium (size, Play Services dependency or native build) |
| FTP/FTPS/NNTP/IMAP/POP3 | Apache Commons Net 3.13.0 | Apache-2.0 | Released Mar 2026 | Low |
| SFTP/SCP | sshj >= 0.38 (0.40.0 current) | Apache-2.0 | Active | Low/Medium |
| SMB | smbj 0.13.0 or jcifs-ng 2.1.9 | Apache-2.0 (UNVERIFIED) / LGPL-2.1 | Slow (last smbj release Nov 2023) | Medium |
| WebDAV | sardine-android | Apache-2.0 | Unknown recency | Low/Medium |
| NFS | EMC nfs-client 1.1.0 (v3 only) | Apache-2.0 | Stale (about 4 years) | High |
| rsync | yajsync | GPLv3+ | Stale, unstable | High |
| Multi-protocol fallback | aria2 as separate process | GPL-2.0 | Monthly cadence stated | Medium (licence isolation, NDK r21e build recipe is old) |
| Cloud breadth | rclone | MIT (UNVERIFIED) | Active | Medium/High (Go binary on Android) |
| ed2k | jed2k | Not read | Unknown | High |
| Usenet | Own NNTP+yEnc on Commons Net; or NZBGet binary | Apache-2.0 / GPL-2.0 | NZBGet fork active | Medium/High (PAR2) |
| IPFS | Trustless gateway client (own code) | n/a | n/a | Medium |
| Tor | tor-android 0.4.9.12 | Not read | Active (reproducible builds) | Medium |
| I2P | i2pd-android | BSD-3-Clause | Has CI; recency unknown | Medium/High |
| Telegram | TDLib | BSL-1.0 | Active | Medium |
| Git / LFS | JGit (+ lfs module) | EDL 1.0 (BSD-3) | Active | Medium (Java 11 API level on Android) |

## 8. Open questions and gaps

1. Open vs closed source: the decision determines whether GPL engines (aria2, BiglyBT core, LibreTorrent code, NZBGet, yajsync) can be used at all. Not answerable by research.
2. Seeding policy on Android 15+: which foreground-service type or job model will be used for long-running seeding given the 6-hour dataSync cap, and what targetSdk will the APK declare? Competitor practice was not verified.
3. libtorrent4j vs jlibtorrent: exact underlying libtorrent version, release cadence, 16 KB page-size status of libtorrent4j, WebTorrent/SSL/I2P exposure in each Java API, and binary size were not confirmed (GitHub release pages did not render).
4. HTTP/3: is Cronet embedded (size) or Play-Services-provided (absent on de-Googled devices) acceptable? OkHttp HTTP/3 status in 2026 was not confirmed (search budget ran out).
5. Search plugins: what replaces qBittorrent's Python plugins on Android (Torznab/Jackett/Prowlarr remote, JS sandbox, declarative templates as in BiglyBT)? And does the client accept the legal exposure of shipping any?
6. MEGA: SDK licence, quota behaviour, and whether an independent implementation is permissible; README could not be read.
7. MediaFire, TorBox, Synology Download Station, Deluge RPC, Dropbox, SABnzbd, AirDC++ Web API: official API documentation was not retrievable in this session; all related rows are UNVERIFIED.
8. zetaTorrent, Flud engine/licence, tTorrent engine, aTorrent current status: store pages gave partial or no data.
9. Deluge built-in plugin list and Tixati's full settings list (support site blocked) remain unverified; Wikipedia's comparison table is outdated for Transmission and should not be used as the sole source for any row.
10. SMB: which library handles SMB 3.1.1 encryption reliably on Android, and is a native alternative (libsmb2, licence UNVERIFIED) better?
11. PAR2/unrar on Android: licences (par2cmdline GPL, unrar restrictions) and performance are unverified.
12. Soulseek, DC++/ADC, Gnutella: no reusable Android/JVM library was found; is the client willing to fund from-scratch protocol implementations for small networks, or accept "remote control of slskd / AirDC++ Web" instead?
13. Telegram: api_id terms for a download-manager use case, flood limits, and current file-size caps need checking against Telegram's own documents.
14. Google/Microsoft OAuth for an app distributed outside Play: verification requirements for sensitive/restricted scopes and whether signing-certificate-bound Android OAuth clients work for sideloaded builds.
15. Developer verification timeline may have changed since the August 2025 announcement; confirm current state and whether the publisher is willing to be identified.
16. Android 17 ACCESS_LOCAL_NETWORK: confirm exact behaviour for multicast (LSD), SSDP (UPnP), mDNS and SMB.
17. "Everything in the world" scope boundary: streaming-media extraction (HLS/DASH, site extractors), DRM content and captcha solving are outside this team's scope but interact with debrid and hoster features.
18. Real-Debrid API state in late 2026 (what was restored or removed after the 2024 changes) was not re-verified beyond the public API reference, which still lists torrent and unrestrict endpoints.

## 9. Sources

All accessed 2026-11-18. Keys are used in the tables above.

| Key | URL | What it was used for |
|---|---|---|
| S1 | https://en.wikipedia.org/wiki/Comparison_of_BitTorrent_clients | Per-client feature matrix, licences |
| S2 | https://www.libtorrent.org/features-ref.html | libtorrent 2.1.0 feature list |
| S3 | https://newreleases.io/project/github/arvidn/libtorrent/release/v2.1.0 | libtorrent 2.1.0 release notes (WebTorrent default, pread backend, i2p, BEP 17 removal) |
| S4 | https://github.com/aldenml/libtorrent4j | libtorrent4j licence, ABIs |
| S5 | https://github.com/frostwire/frostwire-jlibtorrent | jlibtorrent licence, ABIs, 16 KB, min SDK |
| S6 | https://github.com/proninyaroslav/libretorrent | LibreTorrent features and licence |
| S7 | https://f-droid.org/en/packages/org.proninyaroslav.libretorrent/ | LibreTorrent version/date/min Android |
| S8 | https://en.wikipedia.org/wiki/QBittorrent | qBittorrent features, licence |
| S9 | https://github.com/qbittorrent/qBittorrent/wiki/Explanation-of-Options-in-qBittorrent | qBittorrent settings |
| S10 | https://www.qbittorrent.org/news | qBittorrent 5.0 to 5.3 changes |
| S11 | https://github.com/qbittorrent/qBittorrent/wiki/WebUI-API-(qBittorrent-5.0) | qBittorrent WebAPI |
| S12 | https://github.com/transmission/transmission/releases | Transmission 4.1.x |
| S13 | https://github.com/transmission/transmission/blob/main/docs/rpc-spec.md | Transmission RPC |
| S14 | https://en.wikipedia.org/wiki/Deluge_(software) | Deluge |
| S15 | https://www.biglybt.com/features.php | BiglyBT features |
| S16 | https://en.wikipedia.org/wiki/BiglyBT | BiglyBT history, licence |
| S17 | https://f-droid.org/en/packages/com.biglybt.android.client/ | BiglyBT Android |
| S18 | https://github.com/BiglySoftware/BiglyBT-Android | BiglyBT Android repo |
| S19 | https://en.wikipedia.org/wiki/%CE%9CTorrent | µTorrent history, versions |
| S20 | https://play.google.com/store/apps/details?id=com.utorrent.client | µTorrent Android listing |
| S21 | https://utorrent-app.sourceforge.io/desktop/index.html | µTorrent Classic feature list (third-party mirror; treat as Medium) |
| S22 | https://www.tixati.com/ | Tixati headline features, version |
| S23 | https://www.tixati.com/discover/ | Tixati feature descriptions |
| S24 | https://en.wikipedia.org/wiki/Tixati | Tixati channels |
| S25 | https://www.tixati.com/android/ | Tixati Android status |
| S26 | https://play.google.com/store/apps/details?id=com.delphicoder.flud | Flud |
| S27 | https://play.google.com/store/apps/details?id=hu.tagsoft.ttorrent.lite | tTorrent |
| S28 | https://alternativeto.net/software/ttorrent/about | tTorrent (third party) |
| S29 | https://play.google.com/store/apps/details?id=com.mobilityflow.torrent and https://atorrent.en.uptodown.com/android | aTorrent |
| S30 | https://en.wikipedia.org/wiki/FrostWire | FrostWire |
| S31 | https://en.wikipedia.org/wiki/WebTorrent | WebTorrent |
| S32 | https://www.bittorrent.org/beps/bep_0000.html | BEP index and statuses |
| S33 | https://github.com/aria2/aria2 | aria2 features, licence, Android build |
| S34 | https://aria2.github.io/manual/en/html/aria2c.html | aria2 options and RPC |
| S35 | https://en.wikipedia.org/wiki/Metalink | Metalink |
| S36 | https://github.com/square/okhttp | OkHttp |
| S37 | https://developer.android.com/develop/connectivity/cronet | Cronet |
| S38 | https://curl.se/docs/http3.html | curl HTTP/3 status |
| S39 | https://curl.se/libcurl/ | libcurl protocols |
| S40 | https://github.com/hierynomus/sshj | sshj |
| S41 | https://github.com/hierynomus/smbj | smbj |
| S42 | https://github.com/AgNO3/jcifs-ng | jcifs-ng |
| S43 | https://rclone.org/ | rclone backends |
| S44 | https://commons.apache.org/proper/commons-net/ | Commons Net |
| S45 | https://github.com/thegrizzlylabs/sardine-android | sardine-android |
| S46 | https://github.com/perlundq/yajsync | yajsync |
| S47 | https://central.sonatype.com/artifact/com.emc.ecs/nfs-client | NFS client |
| S48 | https://github.com/a-pavlov/jed2k | jed2k |
| S49 | https://en.wikipedia.org/wiki/EDonkey_network | ed2k network, legal history |
| S50 | https://github.com/nzbgetcom/nzbget | NZBGet |
| S51 | https://nzbget.com/documentation/ | NZBGet docs index |
| S52 | https://en.wikipedia.org/wiki/NZB | NZB |
| S53 | https://en.wikipedia.org/wiki/Usenet | Usenet binaries |
| S54 | https://docs.ipfs.tech/reference/http/gateway/ | IPFS gateways |
| S55 | https://github.com/ipfs-shipyard/gomobile-ipfs | gomobile-ipfs (archived) |
| S56 | https://en.wikipedia.org/wiki/Gnutella | Gnutella |
| S57 | https://en.wikipedia.org/wiki/Soulseek | Soulseek |
| S58 | https://github.com/jackBonadies/SeekerAndroid | Seeker |
| S59 | https://en.wikipedia.org/wiki/Direct_Connect_(protocol) | Direct Connect |
| S60 | http://airdcpp.net/docs/general/features.html | AirDC++ Web Client |
| S61 | https://github.com/guardianproject/tor-android | tor-android |
| S62 | https://arti.torproject.org/ | Arti |
| S63 | https://github.com/PurpleI2P/i2pd-android | i2pd-android |
| S64 | https://en.wikipedia.org/wiki/I2P | I2P |
| S65 | https://github.com/opencontainers/distribution-spec/blob/main/spec.md | OCI distribution |
| S66 | https://gerrit.googlesource.com/jgit/+show/refs/heads/master/README.md | JGit |
| S67 | https://localsend.org/ | LocalSend |
| S68 | https://developers.google.com/nearby/connections/overview | Nearby Connections |
| S69 | https://core.telegram.org/tdlib | TDLib overview |
| S70 | https://github.com/tdlib/td | TDLib licence |
| S71 | https://developers.google.com/workspace/drive/api/guides/manage-downloads | Drive downloads |
| S72 | https://learn.microsoft.com/en-us/onedrive/developer/rest-api/api/driveitem_get_content | OneDrive downloads |
| S73 | https://docs.pcloud.com/ | pCloud API |
| S74 | https://en.wikipedia.org/wiki/Mega_(service) | MEGA |
| S75 | https://api.real-debrid.com/ | Real-Debrid API |
| S76 | https://docs.alldebrid.com/ | AllDebrid API |
| S77 | https://www.premiumize.me/api | Premiumize API |
| S78 | https://www.torbox.app/ | TorBox (homepage metadata only) |
| S79 | https://my.jdownloader.org/developers/ | MyJDownloader API |
| S80 | https://torrentfreak.com/real-debrid-implements-extreme-anti-piracy-filters-to-appease-film-companies-241122/ | Real-Debrid restrictions |
| S81 | https://developer.android.com/develop/background-work/services/fgs/timeout | Foreground-service timeouts |
| S82 | https://developer.android.com/develop/background-work/background-tasks/uidt | User-initiated data transfer jobs |
| S83 | https://9to5google.com/2025/08/25/android-apps-developer-verification/ | Developer verification |
| S84 | https://www.dropbox.com/developers/documentation/http/documentation | Dropbox (body not retrieved) |
| S85 | https://docs.aws.amazon.com/sdk-for-kotlin/latest/developer-guide/setup.html | AWS SDK for Kotlin (no Android detail) |
