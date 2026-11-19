# -*- coding: utf-8 -*-
"""Protocol additions, streaming technologies, manifests detail, segment representations,
browser resource types, encryption schemes, DRM systems (D-105 registries 8-14).
Cells cite: STG = Protocol_Transfer_Matrix_staging.csv rows (project, PENDING-SRC ids kept);
M3X = SRC-01004 (Media3 source, verbatim); SHK = SRC-01005 (Shaka Player source, verbatim);
DIF = SRC-01006 (DASH-IF identifiers page, summarising fetch); EXO = SRC-01008; AND = SRC-01007;
BCD = Browser_Content_Detection_Architecture.md; MAS = Media_Acquisition_Specification.md; [K] = model knowledge (class F).
"""

# New protocol rows (PRT-079 onward). Fields:
# name | group | spec | identification | android | libraries (licence) | auth | resume | parallel | integrity | security | limitations | fdb ids | release | note
PROTOCOLS_NEW = r"""
Magnet URI (BEP 9 metadata exchange)|P2P|BEP 9; magnet URI scheme (de facto) [K]|scheme magnet:?xt=urn:btih: / urn:btmh: (v2)|libtorrent via wrapper (ADR-007); native .so|libtorrent BSD-3; jlibtorrent MIT; libtorrent4j MIT (LICENSE read)|none|via torrent resume data|swarm|piece hashes after metadata|magnet hash only identifies; metadata from peers is untrusted until hashed|needs peers or DHT for metadata|A-0294, B-0006, A-0297, A-0298|R1b|DIR §4.3, §8.1
Mainline DHT (BEP 5)|P2P|BEP 5|bootstrap nodes; UDP|libtorrent (native)|as above|none|n/a|n/a|node IDs, tokens|leaks IP to DHT peers; proxy routing limits (ADR-019)|UDP only; blocked on some networks|A-0306, A-0307, S-0054|R1b|DIR §4.3, §8.2
Peer Exchange (PEX, BEP 11)|P2P|BEP 11|ut_pex extension message|libtorrent|as above|none|n/a|swarm|n/a|disabled on private torrents (private flag)|—|A-0309|R2a|DIR §4.3, §8.2
Local Service Discovery (BEP 14)|P2P|BEP 14|multicast 239.192.152.143:6771 [K]|libtorrent; needs ACCESS_LOCAL_NETWORK at target 37 (Implementation_Dependencies §3)|as above|none|n/a|LAN peers|n/a|multicast on LAN reveals presence|MulticastLock may be needed on Android [K]|A-0310|R1b|DIR §4.3 'Local Peer Discovery', §8.2
Web seeds (BEP 19 GetRight / BEP 17 Hoffman)|P2P|BEP 19, BEP 17|url-list / httpseeds keys in metainfo|libtorrent|as above|HTTP auth per server|HTTP Range|torrent pieces from HTTP|piece hashes|mixed HTTP+P2P|server must keep identical file layout|A-0302, A-0340|R3|DIR §4.3, §8.2
Trackerless torrents (DHT-only)|P2P|BEP 5 (nodes key)|metainfo without announce, nodes list|libtorrent|as above|none|via resume data|swarm|piece hashes|—|slower first peers|A-0306|R1b|DIR §4.3, §8.2
UDP tracker protocol (BEP 15)|P2P|BEP 15|udp:// announce URL|libtorrent|as above|connection ID handshake|n/a|n/a|n/a|UDP through SOCKS5 only with UDP ASSOCIATE|proxy support varies|A-0314|R2a|DIR §8.2
HTTP/HTTPS tracker protocol (BEP 3, BEP 23 compact)|P2P|BEP 3, BEP 23|http(s):// announce URL|libtorrent|as above|passkey in URL (private trackers) — secret, redact|n/a|n/a|TLS for https trackers|announce URL carries passkeys: never log|—|A-0314, A-0316, ODM-0101|R1b|DIR §8.2
eMule extended protocol (Kad, AICH, obfuscation)|P2P|eMule protocol extensions (community docs) [K]|ed2k:// links; Kad nodes.dat|no maintained Android library verified (STG PRT-029 jed2k licence ambiguous)|jed2k licence ambiguous (STG)|none|part files|multi-source|MD4 / AICH hashes|legacy network; legal exposure|STG PRT-029: workaround/restricted|A-0185, A-0186|R4|DIR §4.3 'eMule'
IPNS name resolution|Decentralized|IPNS spec (IPFS docs) [K]|/ipns/<key> or DNSLink|via HTTP gateway only (no native node, STG PRT-037)|OkHttp Apache-2.0|none|gateway Range|gateway|record signatures (gateway-trusted unless verified)|gateway sees requests|mutable pointer; gateway availability|A-0198, A-0201|R4|DIR §4.3 'IPNS'
Multi-source HTTP download|Distribution|engine design (ADR-003 split rule)|several URLs for one file (mirrors, Metalink, user list)|Own engine on OkHttp|OkHttp Apache-2.0 (LICENSE read)|per source|per source with strong validator|segments across sources|identical length + validator required; hash where published|mixed-origin bytes: validator/hash must match|servers must serve identical bytes|A-0102, A-0104, A-0109|R2a|DIR §4.4, §9.2
Mirror-based downloading (mirror lists, fail-over)|Distribution|Metalink RFC 5854 / RFC 6249 (STG PRT-011/012)|mirror list in Metalink, Link: rel=duplicate (RFC 6249)|Own engine|Own|per mirror|yes|yes|Metalink hashes|demote bad mirrors (X6 spike)|—|A-0102, A-0104, A-0107, A-0109, B-0084|R2a|DIR §4.4, §9.2
Distributed content delivery (P2P CDN / peer-assisted HLS)|Distribution|vendor-specific (WebRTC-based peer CDNs) [K]|player script loads peer library; segments via WebRTC data channels|not applicable to the downloader (in-page only)|n/a|n/a|n/a|n/a|segment hashes vendor-specific|peer IP exposure|record as detection only; bytes are still available over HTTP CDN|—|Unscheduled|DIR §4.4 'Distributed content delivery'
TFTP|File transfer|RFC 1350 (+ RFC 2347-2349 options) [K]|tftp:// URL, UDP 69|own code feasible on UDP sockets|Own|none (no auth)|no (block retransmit only)|no|none|cleartext, LAN only|no auth, no TLS; LAN only|S-0085|R3|DIR §4.2
AFP (Apple Filing Protocol)|File transfer|Apple AFP 3.x [K]|afp:// URL, TCP 548|no maintained Java/Kotlin client verified|none verified|DHX2 user auth [K]|unknown|unknown|none|Apple deprecated AFP in favour of SMB [K]|legacy; no library|—|Unscheduled|DIR §4.2 'where relevant and feasible'
WebDAV over HTTPS|File transfer|RFC 4918 over TLS|https:// + PROPFIND|sardine-android on OkHttp|sardine-android Apache-2.0 (LICENSE read)|Basic/Digest/Bearer|HTTP Range|segments (GET)|ETag; no standard hash|TLS validation as HTTP (SA §9.2)|server-dependent Range support|A-0170|R3|DIR §4.1, §11.5
QUIC transport (RFC 9000)|Web|RFC 9000|ALPN h3 over UDP 443|Cronet / platform HttpEngine (Android 14+ per STG PRT-004)|Cronet BSD-3 (STG)|as HTTP|as HTTP/3|single stream lane (ADR-002)|TLS 1.3 integrity|UDP blocked on some networks; fallback to TCP must not bypass proxy policy|no QUIC in OkHttp (STG PRT-004)|A-0153|R3|DIR §4.1
HTTP Alternative Services (Alt-Svc, RFC 7838) and HTTPS DNS records (RFC 9460)|Web|RFC 7838; RFC 9460 [K]|Alt-Svc response header; HTTPS/SVCB DNS RR|parsable in own code; DNS RR needs DoH or platform resolver|Own|n/a|n/a|n/a|n/a|alternative endpoint must present valid certificate for origin|cache must honour ma=|R-0027|R3|Addition (§17, sponsor brief: QUIC/HTTP-3 alt-svc)
HTTP/2 server-side flow control and GOAWAY handling|Web|RFC 9113|ALPN h2|OkHttp|OkHttp Apache-2.0|as HTTP|as HTTP|per-connection only (ADR-003)|—|—|already covered by ADR-003 rule|A-0152|R2a|Addition (detail of §4.1 HTTP/2)
Syncthing Block Exchange Protocol|Decentralized|Syncthing BEP spec [K]|device IDs, relay/discovery servers|no Android library in scope; Syncthing app exists [K]|MPL-2.0 [K]|device certificates|block-level|multi-device|SHA-256 blocks|—|sync tool, not a downloader|—|Unscheduled|Addition (§17)
Hypercore / Dat|Decentralized|Hypercore protocol [K]|hyper:// keys|Node.js only [K]|MIT [K]|none|n/a|swarm|Merkle tree|—|no JVM library|—|Unscheduled|Addition (§17)
Hyphanet (Freenet)|Decentralized|Hyphanet [K]|CHK@/SSK@/USK@ keys|requires node|GPL [K]|none|n/a|n/a|key-based|anonymity network|external node only|—|Unscheduled|Addition (§17): detection only
"""

# Streaming technologies: STR-###. Fields:
# name | class | transport | manifest | segment formats | spec | live/vod | Media3 (EXO/M3X) | workflow (file retrieval vs capture/recording) | fdb ids | release | note
STREAMING = r"""
HLS (HTTP Live Streaming)|Adaptive HTTP|HTTP(S)|M3U8 multivariant + media playlists|MPEG-TS, fMP4/CMAF, ADTS, MP3, WebVTT|RFC 8216 (HLS); RFC 8216bis drafts [K]|VOD, live, event|EXO: HLS yes (TS, fMP4/CMAF, ADTS, MP3; AES-128 yes; SAMPLE-AES NO; Widevine API 19+ cenc / 25+ cbcs)|file retrieval (segment download + merge)|A-0156, B-0357, B-0359, B-0360, B-0369, B-0389|R1b|DIR §5.1
MPEG-DASH|Adaptive HTTP|HTTP(S)|MPD (static, dynamic)|fMP4/CMAF, WebM, Matroska (EXO); MPEG-TS NO in Media3|ISO/IEC 23009-1|VOD, live|EXO: DASH yes; demuxed only; Widevine, PlayReady SL2000 (TV), ClearKey API 21+ cenc|file retrieval|A-0157, B-0362|R1b|DIR §5.1
Microsoft Smooth Streaming|Adaptive HTTP|HTTP(S)|ISM (server) / ISMC client manifest|fMP4 fragments (QualityLevels/Fragments URLs)|MS-SSTR (Microsoft open spec) [K]|VOD, live|EXO: SmoothStreaming yes (FMP4, TTML; PlayReady SL2000 Android TV only)|file retrieval|B-0363|R1b (detection, D-105 (b)); R3 retrieval|DIR §5.1
Adobe HTTP Dynamic Streaming (HDS)|Adaptive HTTP (legacy)|HTTP(S)|F4M|F4F fragments (Seg1-Frag1 URLs)|Adobe HDS spec [K]|VOD, live|not in Media3 (M3X DefaultExtractorsFactory has no F4F)|file retrieval (needs own F4F→FLV/MP4 assembly)|B-0388|R1b (detection, D-105 (b)); Unscheduled retrieval|DIR §5.1
CMAF (Common Media Application Format)|Packaging|HTTP(S)|referenced by HLS or DASH|cmfv/cmfa/cmft chunks, fMP4|ISO/IEC 23000-19|VOD, live, low-latency|EXO: FMP4/CMAF yes in HLS and DASH|file retrieval|B-0359|R2a|DIR §5.1
Low-Latency HLS (Apple)|Adaptive HTTP|HTTP(S) (blocking reload)|M3U8 with EXT-X-PART, EXT-X-PRELOAD-HINT, EXT-X-SERVER-CONTROL (tags in M3X HlsPlaylistParser)|partial segments (parts)|RFC 8216bis [K]|live|EXO: Low-latency HLS (Apple) yes; Community LL-HLS NO|recording workflow (live)|B-0396|R3|DIR §5.1
Low-Latency DASH (chunked CMAF)|Adaptive HTTP|HTTP(S) chunked transfer|MPD with availabilityTimeOffset / ServiceDescription [K]|CMAF chunks|DASH-IF IOP LL [K]|live|EXO: Ultra low-latency CMAF live yes|recording workflow (live)|B-0396|R3|DIR §5.1
MPEG Transport Stream delivery|Container/transport|HTTP, UDP multicast, RTP|none or HLS|188-byte TS packets|ISO/IEC 13818-1|VOD, live|EXO: MPEG-TS progressive yes (not seekable per AND)|file retrieval (progressive) or recording (multicast)|B-0369|R1b|DIR §5.1
Fragmented MP4 delivery|Container|HTTP(S)|none (progressive) or HLS/DASH|moof/mdat fragments|ISO/IEC 14496-12|VOD, live|EXO: FMP4 yes|file retrieval|B-0359|R1b|DIR §5.1
Progressive HTTP download / pseudo-streaming|Progressive|HTTP(S) Range|none|whole file|RFC 9110|VOD|EXO: progressive containers yes|file retrieval (core engine)|A-0149, A-0001|R1a|Addition (§17): baseline delivery method
RTMP|Real-time|TCP 1935|none (stream key / app path)|FLV tags (H.264/AAC)|Adobe RTMP spec 1.0 (2012) [K]|live|not in core Media3 (RTMP extension exists in Media3 repo [K])|capture/recording workflow|A-0177, B-0387|R4|DIR §5.2
RTMPS|Real-time|RTMP over TLS (443)|none|FLV tags|as RTMP + TLS|live|as RTMP|capture/recording workflow|A-0177|R4|DIR §5.2
RTMPE (encrypted RTMP)|Real-time (protected)|RTMP with Adobe encryption|none|FLV|proprietary|live/VOD|—|EXCLUDED: B-0429 lists RTMPE with DRM circumvention (Circumvention_Exclusions §3)|B-0429|Not scheduled|Addition: recorded for detection and refusal only
RTSP|Real-time control|TCP 554 (+RTP over UDP or interleaved TCP)|SDP|RTP payloads (H.264, AAC, AC3 per EXO)|RFC 7826 (RTSP 2.0), RFC 2326 (1.0) [K]|live, VOD|EXO: RTSP live + on-demand; H264/AAC/AC3; RTP over UDP unicast or interleaved TCP|capture/recording workflow|A-0176, B-0387, S-0084|R4|DIR §5.2
RTP|Real-time transport|UDP|SDP|RTP payload formats|RFC 3550|live|via RTSP in Media3 (EXO)|recording workflow (with RTSP/SDP)|A-0176|R4|DIR §5.2
RTCP|Real-time control|UDP (paired with RTP)|SDP|control packets (SR/RR)|RFC 3550|live|via RTSP in Media3 [K]|part of RTP session (no file)|—|R4|DIR §5.2 — control protocol, never a download
SRT (Secure Reliable Transport)|Real-time contribution|UDP|none (srt:// URL, stream ID)|MPEG-TS payload|IETF draft-sharabayko-srt [K]|live|not in Media3 [K]; libsrt MPL-2.0 (LICENSE read)|recording workflow (caller/listener)|—|R4|DIR §5.2; name collides with SubRip .srt
RIST (Reliable Internet Stream Transport)|Real-time contribution|UDP/RTP|none (rist:// URL)|MPEG-TS over RTP|VSF TR-06 [K]|live|not in Media3; librist BSD-2 [K] (not on GitHub, licence not read)|recording workflow|—|R4|DIR §5.2
WebRTC|Real-time interactive|UDP (SRTP/DTLS), ICE|SDP offer/answer via app signalling|RTP (VP8/VP9/H.264/AV1, Opus)|W3C WebRTC; RFC 8825-8835 [K]|live|not a downloadable stream; in-page only|capture of an own session only (no generic acquisition)|B-0216|Unscheduled|DIR §5.2; DTLS-SRTP keys are per session: no recording of third-party sessions
WHIP / WHEP (WebRTC-HTTP ingest/egress)|Real-time interactive|HTTP signalling + WebRTC|none|RTP|RFC 9725 (WHIP) [K]; WHEP draft [K]|live|not in Media3|recording workflow via WebRTC stack (R4+)|—|Unscheduled|Addition (§17)
Zixi|Real-time contribution (proprietary)|UDP|none|MPEG-TS|proprietary (Zixi SDK)|live|no public SDK for Android [K]|requires vendor SDK and licence|—|Unscheduled|DIR §5.2 — Requires External Dependency (commercial)
Icecast (HTTP audio streaming)|Internet radio|HTTP(S)|PLS/M3U/XSPF playlists; ICY metadata|continuous MP3/AAC/Ogg/Opus|Icecast docs (Xiph) [K]|live|EXO: ICY metadata (M3X MimeTypes APPLICATION_ICY)|recording workflow (endless HTTP body)|A-0217|R3|DIR §5.2
SHOUTcast (v1/v2)|Internet radio|HTTP (ICY 200 OK legacy)|PLS|continuous MP3/AAC|Nullsoft SHOUTcast [K]|live|EXO: ICY metadata|recording workflow|—|R3|DIR §5.2; ICY status line is not valid HTTP/1.1 [K]
NDI (Network Device Interface)|LAN production|TCP/UDP multicast on LAN|mDNS discovery|NDI codec (SpeedHQ) / H.264/HEVC (NDI HX)|NewTek/Vizrt NDI SDK (proprietary) [K]|live|no Media3; NDI SDK licence required [K]|requires vendor SDK; LAN only|—|Unscheduled|DIR §5.2 — Requires External Dependency (proprietary SDK)
SMPTE ST 2110|Broadcast IP|RTP multicast (PTP-timed)|SDP|uncompressed video (2110-20), PCM audio (2110-30), ancillary (2110-40)|SMPTE ST 2110 suite|live|no Android support; needs PTP and 10/25 GbE [K]|Requires Specialized Hardware|—|Unscheduled|DIR §5.2 — Requires Specialized Hardware
MMS (Microsoft Media Server)|Legacy streaming|TCP/UDP 1755|ASX|ASF packets|MS-MMSP [K]|live, VOD|not in Media3|recording workflow (FFmpeg)|A-0175, B-0387|Unscheduled|Addition (legacy, existing baseline row)
RealMedia RTSP / PNM|Legacy streaming|RTSP (Real dialect) / PNM|RAM/RPM|RealMedia|proprietary [K]|live, VOD|not in Media3|recording workflow (FFmpeg) — low value|—|Unscheduled|Addition (§3.5 RAM/RPM point to it)
HTTP-FLV (live)|Live HTTP|HTTP(S) chunked|none|FLV tags|de facto (Chinese live platforms) [K]|live|EXO: FLV progressive (not seekable)|recording workflow (endless body)|—|R3|Addition (§17)
WebSocket / fMP4 over WebSocket live|Live|WebSocket (wss://)|player-specific|fMP4 or MPEG-TS chunks [K]|RFC 6455 transport only|live|not in Media3|browser-only detection; recording needs per-site adapter|—|Unscheduled|Addition (§17)
Media over QUIC (MoQ)|Emerging live|QUIC / WebTransport|MoQ catalog [K]|CMAF/LOC objects [K]|IETF moq-transport draft [K]|live|not in Media3 [K]|future adapter (§18 emerging)|—|Unscheduled|Addition (§18 emerging)
HESP (High Efficiency Streaming Protocol)|Emerging low-latency|HTTP|HESP manifest [K]|CMAF + initialization packets [K]|HESP Alliance spec [K]|live|not in Media3 [K]|future adapter|—|Unscheduled|Addition (§18)
HLS Content Steering|Adaptive control|HTTP(S)|EXT-X-CONTENT-STEERING tag (M3X HlsPlaylistParser TAG_CONTENT_STEERING) + steering JSON|n/a (selects CDN pathway)|RFC 8216bis [K]|VOD, live|tag parsed by Media3 (M3X)|affects which CDN serves segments|A-0063|R2a|Addition (§17, sponsor brief)
DASH MPD Patch|Adaptive control|HTTP(S)|PatchLocation + MPD Patch document|n/a|ISO/IEC 23009-1 (5th ed.) [K]|live|not stated (EXO)|manifest refresh efficiency|B-0362|R3|Addition (§17, sponsor brief)
HLS Interstitials / SGAI|Adaptive ad insertion|HTTP(S)|EXT-X-DATERANGE CLASS="com.apple.hls.interstitial" (string in M3X)|separate asset playlists|RFC 8216bis Appendix [K]|VOD, live|EXO: partially (VOD with X-ASSET-URI)|separate assets; do not merge ads silently|B-0360|R3|Addition (§17)
SCTE-35 cue signalling|Ad signalling|in TS / EXT-X-DATERANGE / DASH EventStream|tags|n/a|ANSI/SCTE 35|live|EXO: SCTE-35 NO in HLS|marker only|B-0360|R3|Addition (§17)
CMCD (Common Media Client Data)|Telemetry|HTTP query/header|n/a|n/a|CTA-5004|VOD, live|EXO: CMCD yes|the downloader must not send it by default (privacy)|—|R2a|Addition (§17; privacy rule, §16)
DVB-DASH / HbbTV profiles|Adaptive HTTP profile|HTTP(S)|MPD profile urn:dvb:dash:profile:dvb-dash (string in M3X DashManifestParser)|fMP4|ETSI TS 103 285 [K]|VOD, live|parsed as DASH (M3X)|file retrieval|A-0157|R1b|Addition (§17)
Apple offline HLS package (.movpkg)|Offline package|local|boot.xml + playlists [K]|fMP4/TS|Apple AVFoundation [K]|VOD|n/a|not acquirable (device-local, often FairPlay)|—|Unscheduled|Addition (§17): detection only
"""

# Manifest details (MAN-### keyed to format names in data_formats where cat == MAN):
# format name | parser path | what can be extracted (§5.3 items) | encryption metadata | live/VOD signal | release | fdb ids
MANIFESTS = r"""
M3U8 / HLS playlist|own parser or Media3 HlsPlaylistParser (M3X)|variants (EXT-X-STREAM-INF BANDWIDTH, RESOLUTION, FRAME-RATE, CODECS), renditions (EXT-X-MEDIA audio/subtitles/CC, LANGUAGE), segments (EXTINF), init (EXT-X-MAP), byte ranges (EXT-X-BYTERANGE), I-frame playlists|EXT-X-KEY / EXT-X-SESSION-KEY METHOD (NONE, AES-128, SAMPLE-AES, SAMPLE-AES-CTR), KEYFORMAT (identity, com.widevine, com.microsoft.playready, com.apple.streamingkeydelivery [K])|EXT-X-ENDLIST present = VOD; EXT-X-PLAYLIST-TYPE EVENT/VOD; absent ENDLIST = live; EXT-X-START, PROGRAM-DATE-TIME for DVR|R1b|A-0156, B-0301, B-0357, B-0393
DASH MPD|own parser or Media3 DashManifestParser (M3X)|Periods, AdaptationSets, Representations (bandwidth, width, height, frameRate, codecs), lang, Role, SegmentTemplate/Timeline/Base/List, Initialization, BaseURL|ContentProtection schemeIdUri (urn:mpeg:dash:mp4protection:2011 value cenc/cbcs; urn:uuid:<system>), cenc:pssh, cenc:default_KID|MPD@type static/dynamic; timeShiftBufferDepth; availabilityStartTime; minimumUpdatePeriod|R1b|A-0157, B-0362, B-0393
DASH MPD Patch|own parser|patch operations on a live MPD (add/replace/remove)|inherits MPD|live only|R3|B-0362
Smooth Streaming client manifest|Media3 SsManifestParser (M3X) or own|StreamIndex (Type, Language), QualityLevel (Bitrate, MaxWidth, MaxHeight, FourCC, CodecPrivateData), chunk durations, Url template|Protection/ProtectionHeader SystemID (PlayReady)|IsLive attribute; DVRWindowLength|R1b (detection), R3 (retrieval)|B-0363
Smooth Streaming server manifest|detection only (server-side file)|switch group list (SMIL)|—|—|R1b|B-0363
Adobe HDS manifest (F4M)|own XML parser|media elements (bitrate, width, height, url), bootstrapInfo (abst), drmAdditionalHeader|drmAdditionalHeader → Adobe Access (Primetime) DRM|streamType live/recorded|R1b (detection)|B-0388
M3U playlist|own text parser|entries (URL), EXTINF title/duration, IPTV attributes (tvg-*) [K]|—|n/a|R2a|A-0158
PLS playlist|own INI parser|FileN, TitleN, LengthN|—|stream URLs usually Icecast/SHOUTcast live|R2a|A-0158
XSPF playlist|own XML parser|track location, title, creator, duration|—|n/a|R2a|A-0158
JSPF playlist|own JSON parser|as XSPF|—|n/a|R3|—
SMIL presentation|own XML parser|video/audio src, switch (bitrate), par/seq timing|—|n/a|R3|—
Advanced Stream Redirector|own XML parser|ENTRY REF HREF (mms://, http://)|—|mms live|R3|B-0387
Windows Media audio redirector|as ASX|as ASX|—|—|R3|—
Windows Media video redirector|as ASX|as ASX|—|—|R3|—
Windows Media Player playlist|own XML parser|media src|—|—|R3|—
RealAudio metadata|own text parser|rtsp:// / pnm:// / http:// lines|—|—|Unscheduled|B-0387
RealPlayer plug-in metadata|own text parser|URL lines|—|—|Unscheduled|—
QuickTime link (QTL)|own XML parser|src attribute|—|—|Unscheduled|—
HLS Content Steering manifest|own JSON parser|PATHWAY-PRIORITY, PATHWAY-CLONES, TTL, RELOAD-URI|—|—|R2a|A-0063
CUE sheet|own text parser|FILE, TRACK, INDEX, TITLE, PERFORMER|—|—|R3|—
Session Description Protocol|own SDP parser|m= lines (media, port, payload), a=rtpmap, a=fmtp (SPS/PPS)|a=crypto / a=fingerprint (SRTP/DTLS) [K]|session type|R4|A-0176
Kodi STRM link|own text parser|single URL|—|—|R3|—
Metalink 4|own XML parser|file name, size, hashes (sha-256…), urls with priority/location, pieces|signature element (PGP)|—|R3|A-0178, A-0183, B-0505
Metalink 3|own XML parser|as Metalink 4 (v3 schema)|—|—|R3|A-0178
NZB file|own XML parser|file subject, groups, segments (message-ids, bytes)|—|—|R4|A-0194
BitTorrent metainfo|libtorrent (bencode) or own bencode reader|info hash v1/v2, files, piece length, trackers, web seeds, private flag|—|—|R1b|A-0293, A-0299
ed2k collection|own parser|ed2k links|—|—|R4|A-0185
Internet shortcut|own INI/plist parser|URL|—|—|R2a|—
"""

# Segment representations (SEG-###): name | where used | identification | handling rule | Media3 | release | fdb ids
SEGMENTS = r"""
Initialization segment (ftyp+moov)|DASH Initialization, HLS EXT-X-MAP, CMAF header|ftyp/moov boxes, no moof|download once per representation; prepend before media segments; part of resume state|FragmentedMp4Extractor (M3X)|R1b|B-0359
fMP4 media segment (styp/moof/mdat)|DASH, HLS fMP4, CMAF|styp or moof at start (MIME video/iso.segment)|order by sequence/time; validate moof sequence_number continuity|FragmentedMp4Extractor (M3X)|R1b|B-0359
CMAF chunk (low latency)|LL-DASH, LL-HLS parts|moof+mdat pair inside a segment|append chunks; segment complete only at last chunk|EXO: ultra low-latency CMAF live|R3|B-0396
LL-HLS partial segment (EXT-X-PART)|LL-HLS|EXT-X-PART URI, INDEPENDENT=YES (tag in M3X)|for recording prefer full segments; parts only near live edge|EXO: LL-HLS (Apple) yes|R3|B-0396
MPEG-TS segment|HLS (classic)|0x47 sync every 188 bytes|binary concatenation valid within one discontinuity sequence; remux to MP4 needs PTS continuity|TsExtractor (M3X)|R1b|A-0156, B-0369
Byte-range segment (EXT-X-BYTERANGE / SegmentBase indexRange)|HLS v4+, DASH SegmentBase/sidx|Range request into one file; sidx box gives sub-ranges|fetch with Range, validate 206 Content-Range (SA §8.2 classification)|supported by Media3 parsers (M3X tags)|R1b|A-0156, A-0157
DASH SegmentTemplate ($Number$ / $Time$)|DASH|URL template with $RepresentationID$, $Number$, $Time$, $Bandwidth$|expand template; SegmentTimeline gives times; check @startNumber|DashManifestParser (M3X)|R1b|A-0157
DASH SegmentList|DASH|explicit SegmentURL list|ordered list|DashManifestParser (M3X)|R1b|A-0157
Packed audio segment (ADTS AAC / MP3 / AC-3 / E-AC-3 in HLS)|HLS|ADTS sync FF F1/F9; ID3 PRIV timestamp (com.apple.streaming.transportStreamTimestamp) [K]|timestamp from ID3 PRIV; concatenate or remux|AdtsExtractor / Mp3Extractor / Ac3Extractor (M3X)|R2a|A-0156
WebVTT segment (HLS subtitles)|HLS subtitles rendition|WEBVTT header + X-TIMESTAMP-MAP|join cues, apply X-TIMESTAMP-MAP offset|EXO: WebVTT yes|R2a|B-0349
TTML / WebVTT in fMP4 (stpp, wvtt)|DASH, CMAF|MP4RA stpp / wvtt sample entries|extract samples to sidecar file|EXO: TTML/WebVTT embedded in FMP4 (ISO/IEC 14496-30)|R2a|B-0349
CEA-608/708 in video SEI|HLS, DASH|SEI GA94; DASH Accessibility urn:scte:dash:cc:cea-608:2015 (string in M3X)|cannot be a separate download; extract via demux to SCC/SRT|EXO: CEA-608/708 yes|R3|B-0349
Smooth Streaming fragment|Smooth|URL QualityLevels({bitrate})/Fragments(video={start})|build per-track fMP4 with init from CodecPrivateData|SsManifestParser (M3X)|R3|B-0363
HDS fragment (SegN-FragM)|HDS|abst bootstrap (segment run / fragment run tables)|assemble FLV from fragments (own code)|not in Media3|Unscheduled|B-0388
emsg / ID3 timed metadata|DASH, HLS|emsg box; ID3 in TS PID|keep or drop; never treat as media|EXO: EMSG / ID3 yes|R3|—
Elementary H.264/H.265/H.266 Annex B|raw streams, some players|start codes 00 00 01|wrap into MP4/MKV with parameter sets (remux only)|not as standalone in Media3 [K]|R3|B-0526
AV1 OBU stream / IVF frames|test vectors, WebCodecs dumps|OBU temporal delimiter / DKIF|wrap into MP4/WebM/MKV|not standalone in Media3 [K]|R3|B-0526
Discontinuity sequence|HLS EXT-X-DISCONTINUITY, DASH multi-period|tag / new Period|split output or remux per part; never byte-join across discontinuities with different codecs|M3X tags|R2a|B-0360
Encrypted segment (AES-128 whole-segment)|HLS METHOD=AES-128|EXT-X-KEY METHOD=AES-128, IV or sequence-derived IV|decrypt only with the playlist's own key URI in the authorised session, no DRM signal (Circumvention_Exclusions §5 B-0357)|EXO: AES-128 yes|R2a|B-0357
Sample-encrypted segment (SAMPLE-AES / CENC / CBCS)|HLS SAMPLE-AES, DASH CENC|EXT-X-KEY SAMPLE-AES*, tenc/senc/saiz boxes|classify (DRM registry); never decrypted unless Clear Key test content made by the project (DRM lab)|EXO: SAMPLE-AES NO (HLS)|R1b (classification)|B-0425
"""

# Browser resource types (BRR-###): name | how observed in Android System WebView | signals | grouping rule | limits (BCD) | release | fdb ids | directive
BROWSER = r"""
HTML5 video element|injected document-start script enumerates <video> currentSrc/src/<source>|element src, type attr, poster, duration|group by element; poster = thumbnail|blob:/MSE src not downloadable (BCD WV-2)|R1b|B-0197, B-0198|§6.1
HTML5 audio element|as video|currentSrc, type|group by element|as video|R1b|B-0197|§6.1
<source> and <track> child elements|DOM scan|src, type, srclang, kind (subtitles/captions)|tracks attach to their media element|—|R1b|B-0349|Addition (§6.1 detail)
Embedded video players (video.js, hls.js, dash.js, Shaka, JW Player config)|script hook on player constructors / config objects [K]; network observation|manifest URLs in config; player name|group under the page media identity|player-specific; hooks may break|R2b|B-0197|§6.1 'Embedded video players', 'Dynamic player configurations'
Nested iframe players|per-frame script injection where WebView allows; shouldInterceptRequest sees frame requests|frame URL, origin|group by top-level media identity; keep frame origin for cookies|cross-origin frame DOM not readable; requests visible [K]|R1b (requests), R2b (DOM)|TDM-0201, B-0197|§6.1 'Nested iframe players'
Multi-level iframe structures|as above, recursive|frame tree|as above|depth limit; sandboxed frames|R2b|TDM-0201|§6.1
JavaScript-generated media sources|fetch/XHR hooks (BCD SN-4); MutationObserver for late elements [K]|URLs created at run time|correlate with player|detail UNVERIFIED (BCD SN-4)|R1b|B-0197|§6.1, §6.2
Blob URLs|hook URL.createObjectURL [K]; blob: is not downloadable as URL (BCD WV-2)|blob: URL + source object type|map blob to the manifest/segments feeding it|blob bridge memory-bound (BCD WV-5)|R2a|A-0207, B-0196, B-0384|§6.1
MediaSource Extensions (MSE)|hook MediaSource.addSourceBuffer (BCD SN-4)|SourceBuffer MIME codecs string|MSE stream = manifest/segment requests group|detail UNVERIFIED|R2a|B-0384|§6.1
Media Source Buffers (SourceBuffer appends)|hook SourceBuffer.appendBuffer [K]|byte counts, codecs|used only to confirm which requests are media|copying appended bytes = possible only for unencrypted; never for EME-protected|R2a|B-0384|§6.1
Encrypted Media Extensions (EME)|hook navigator.requestMediaKeySystemAccess / MediaKeys (BCD SN-5)|key system string (com.widevine.alpha, com.microsoft.playready, org.w3.clearkey, com.apple.fps — SHK), initData type|marks the whole media group DRM PROTECTED (7-class, D-105 (b))|refuse download; no licence request by the downloader (MAS §8)|R1b|B-0425, B-0427|§6.1
Fetch API media requests|shouldInterceptRequest (URL, method, headers; no bodies, BCD WV-1) + fetch hook|URL, Sec-Fetch-Dest [K], Range header|correlate by referer, timing, URL pattern|request bodies not visible|R1b|B-0197|§6.1
XMLHttpRequest media requests|as fetch|URL, responseType arraybuffer [K]|as fetch|as fetch|R1b|B-0197|§6.1
Network response metadata|only for requests the app fetches itself (BCD SN-2)|Content-Type, Content-Length, Content-Range, Content-Disposition|confirms type|WebView's own responses not exposed unless proxied|R1b|B-0197, R-0015|§6.1
Service Worker mediated resources|ServiceWorkerController / ServiceWorkerClient.shouldInterceptRequest (BCD WV-3 UNKNOWN)|SW-scope requests|as fetch|coverage UNKNOWN until spike S5|R2b|—|§6.1
Lazy-loaded media|MutationObserver / IntersectionObserver hooks [K]; requests after scroll|late elements|re-scan on change|—|R2b|B-0197|§6.1, §6.2
Dynamic manifest loading|request observation (m3u8/mpd by MIME/extension, BCD SN-1)|manifest URL appears after play/quality change|group under stream identity|token-bound short-lived URLs (BCD §2 consequence 2)|R1b|A-0156, A-0157, B-0197|§6.1
Byte-range media requests|Range request header visible in shouldInterceptRequest|Range: bytes=…|group ranges of one URL as one resource|—|R1b|A-0001|§6.1
CDN resources|host classification; multiple hosts for one stream|host names, CDN path patterns|group by stream, not by host|—|R2b|A-0063|§6.1
Temporary and signed media URLs|query-signature patterns (X-Amz-Signature, Expires, token) — R-0053, R-0055|expiry parameters|keep page URL for re-capture (N-002)|never claim resume after expiry (§9.3)|R2a|R-0053, R-0055, N-002|§6.1
DownloadListener downloads|WebView DownloadListener (URL, UA, Content-Disposition, MIME, length; BCD CS-1)|attachment navigation|single resource|POST-body downloads not replayable (BCD §2 consequence 1)|R1b|B-0191|Addition (§6.4 browser downloads)
<a download> and data: URIs|DOM hook / DownloadListener|download attribute, data: payload|single resource|data: size limit [K]|R2a|B-0196|Addition (§17)
JSON-LD VideoObject / OpenGraph og:video / oEmbed|DOM/meta scan|contentUrl, embedUrl, og:video|metadata for naming and grouping|metadata may point to players, not files|R2b|—|Addition (§17)
WebCodecs / canvas-rendered video|script hook on VideoDecoder [K]|no URL (frames decoded in page)|Unknown / not acquirable as file|record as detection only|Unscheduled|—|Addition (§18 new browser APIs)
WebSocket / WebTransport media|hook WebSocket constructor [K]|wss:// URL|record; per-site adapter needed|not interceptable in shouldInterceptRequest [K]|Unscheduled|—|Addition (§18)
Web Audio API sources|hook AudioContext.createMediaElementSource [K]|links to an element|attach to element group|—|Unscheduled|—|Addition (§17)
Thumbnails / previews / sprites|URL patterns, image MIME, small size (BCD SN-7)|image/*, VTT thumbnail tracks|classify as preview, never as the video|—|R1b|B-0198|§6.3 'thumbnails or previews'
Unrelated page resources (scripts, styles, beacons, ads)|MIME/extension NONE class (MediaClassifier)|text/javascript, text/css, tracking pixels|exclude from list|—|R1b|B-0197|§6.3 'unrelated page resources'
Cookie- and session-dependent media|CookieManager per origin with consent (BCD §3 'Cookies and headers')|Cookie, Authorization presence|classify 'Authentication required' (7-class)|cookies cross process only per origin with consent|R1b|A-0275, B-0056|§6.2
Redirect chains|request observation + engine probe redirects (A-0134)|3xx chain|final URL = resource identity, keep chain record (R-0016)|—|R1b|A-0134, R-0016|§6.2
Separate video and audio requests|manifest parse (renditions) or two progressive URLs|two media URLs with complementary codecs|pair as one item; mux later (ADR-011)|—|R1b|B-0301|§6.2, §6.3
"""

# Encryption schemes (ENC-###): name | class (content / transport / archive / document) | where signalled | detection | is it DRM? | product treatment | release | fdb ids
ENCRYPTION = r"""
AES-128 (HLS whole-segment, CBC)|content encryption|EXT-X-KEY METHOD=AES-128 (M3X)|playlist tag|No — key served by the playlist's key URI to the authorised session (Circumvention_Exclusions §5 B-0357)|decrypt only under B-0357 boundary; refuse if any DRM signal|R2a|B-0357, ODM-0838
AES-256 (generic)|cipher|archives (7z, RAR5, ZIP AES), PDF, OOXML|container headers|No|user-supplied password for own files only (§3.12)|R3|B-0706
AES-CBC mode|cipher mode|HLS AES-128; CBC1/CBCS schemes|scheme signalling|No (mode)|as owning scheme|R2a|B-0357
AES-CTR mode|cipher mode|CENC 'cenc' scheme; SAMPLE-AES-CTR (M3X string)|tenc/schm boxes, KEYFORMAT|mode only|as owning scheme|R1b|B-0425
AES-GCM mode|cipher mode (AEAD)|TLS 1.2/1.3 transport, some archive/app formats [K]|TLS handshake|No (transport)|platform TLS; never disabled (§16)|R1a|A-0261
SAMPLE-AES (HLS)|content encryption (sample level)|EXT-X-KEY METHOD=SAMPLE-AES (M3X)|playlist tag|Treated as a DRM signal (Media_Acquisition_Specification §8; FairPlay uses it)|classify; refuse; EXO: Sample AES-128 NO|R1b|B-0425
SAMPLE-AES-CTR / SAMPLE-AES-CENC (HLS)|content encryption|EXT-X-KEY METHOD values in M3X HlsPlaylistParser|playlist tag|DRM signal|classify; refuse|R1b|B-0425
CENC 'cenc' (ISO/IEC 23001-7, AES-CTR full sample)|common encryption scheme|schm box scheme_type 'cenc'; DASH ContentProtection value="cenc" (urn:mpeg:dash:mp4protection:2011, M3X)|MP4 boxes, MPD|Framework used by DRM systems; also Clear Key|classify DRM unless project's own Clear Key test content|R1b|B-0425
CENS (AES-CTR pattern)|common encryption scheme|schm 'cens'|MP4 boxes|as CENC|classify|R1b|B-0425
CBC1 (AES-CBC full sample)|common encryption scheme|schm 'cbc1'|MP4 boxes|as CENC|classify|R1b|B-0425
CBCS (AES-CBC pattern, 1:9)|common encryption scheme|schm 'cbcs'; DASH value="cbcs"|MP4 boxes, MPD|as CENC (FairPlay, Widevine API 25+ per EXO)|classify|R1b|B-0425
Subsample encryption (clear NAL headers)|scheme detail|senc/saiz/saio boxes|MP4 boxes|part of CENC|analysis only|R3|—
Key rotation|scheme detail|multiple EXT-X-KEY tags; DASH per-Period ContentProtection; KID changes (DIF CPIX key rotation docs)|tags/boxes|DRM metadata|analysis only (DRM registry)|R3|—
TLS 1.2 / 1.3 (transport)|transport encryption|HTTPS, FTPS, WebDAVS, RTMPS|handshake|No — connection encryption, kept separate (Research_Standards §8)|validate certificates; never disable (§16)|R1a|A-0261, A-0262
SRTP / DTLS-SRTP|transport encryption|WebRTC, some RTP|SDP a=crypto / a=fingerprint [K]|No (session keys)|no recording of third-party sessions|Unscheduled|—
ZipCrypto (PKWARE traditional)|archive encryption|ZIP general-purpose bit 0|local header flag|No|password from user for own archives; weak cipher warning|R3|B-0706
WinZip AES (AE-1/AE-2)|archive encryption|ZIP extra field 0x9901 [K]|extra field|No|as above|R3|B-0706
7z AES-256|archive encryption|7z coder 06F10701 [K]|header|No|as above; encrypted headers hide file names|R3|B-0706
RAR AES (RAR3 AES-128, RAR5 AES-256)|archive encryption|RAR headers|header flags|No|as above|R3|B-0706
PDF standard security handler (RC4/AES)|document encryption|/Encrypt dictionary|trailer|No (but rights flags exist)|open only with user password; never strip owner restrictions|R3|—
OOXML / ODF document encryption|document encryption|EncryptedPackage (OLE2) / manifest.xml encryption-data|container|No|open with user password only|R3|—
OpenPGP encrypted file|file encryption|-----BEGIN PGP MESSAGE----- / packet tag|header|No|user's own key only; signature verification separate (B-0507)|R3|B-0507
MEGA client-side link-key encryption|service encryption|key in link fragment (STG PRT-058)|URL fragment|No — key given by uploader in the link (Circumvention_Exclusions §7)|R4 via MEGA SDK|R4|A-0417
DVD CSS scrambling|disc protection|VOB sectors scramble flag [K]|sector header|Yes — access control (protected)|Protected / Not Downloadable; detection only|Not scheduled|—
AACS / BD+ (Blu-ray)|disc protection|AACS directory [K]|disc structure|Yes — DRM|Protected / Not Downloadable; detection only|Not scheduled|—
"""

# DRM systems (DRM-###): name | system ID (UUID) | key system string (EME) | sources | Android availability | lab treatment (authorized testing) | product treatment | release
DRM = r"""
Google Widevine|edef8ba9-79d6-4ace-a3c8-27dcd51d21ed|com.widevine.alpha|M3X C.WIDEVINE_UUID; SHK; DIF|MediaDrm on GMS devices; security levels L1/L3 [K]; EXO DASH cenc API 19+, cbcs API 25+|metadata parsing only with own test manifests; playback testing only through Google's licensed partner/developer channel (Directive §7.4) — no key access|Protected / Not Downloadable: detect, classify, refuse (B-0425, NFR-LEG-01)|R1b detection; Unscheduled lab
Microsoft PlayReady|9a04f079-9840-4286-ab92-e65be0885f95|com.microsoft.playready|M3X C.PLAYREADY_UUID; SHK (also 79f0049a-4098-8642-ab92-e65be0885f95 byte-swapped); DIF|EXO: PlayReady SL2000 Android TV only|as Widevine (Microsoft PlayReady test servers / licensing) [K]|Protected / Not Downloadable|R1b detection; Unscheduled lab
Apple FairPlay Streaming|94ce86fb-07ff-4f43-adb8-93d2fa968ca2|com.apple.fps|SHK; DIF|not available on Android [K]|detection only (no Android CDM)|Protected / Not Downloadable|R1b detection
Marlin (Adaptive Streaming Simple Profile)|5e629af5-38da-4063-8977-97ffbd9902d4|— (no common EME string) [K]|DIF|not in Media3 [K]|detection only|Protected / Not Downloadable|R1b detection
Adobe Primetime DRM (Adobe Access) v4|f239e769-efa3-4850-9c16-a903c6932efb|com.adobe.primetime [K]|DIF; F4M drmAdditionalHeader|discontinued platform [K]|detection only|Protected / Not Downloadable|R1b detection
W3C Common PSSH box (Common Encryption)|1077efec-c0b2-4d02-ace3-3c1e52e2fb4b|org.w3.clearkey (SHK maps it)|M3X C.COMMON_PSSH_UUID; SHK; DIF|framework, not a DRM by itself|KID listing in lab parser tests|classify by companion system IDs|R1b
Clear Key (W3C / DASH-IF)|e2719d58-a985-b3c9-781a-b030af78d30e|org.w3.clearkey|M3X C.CLEARKEY_UUID; SHK; DIF 'Clear Key DASH-IF'|EXO: ClearKey API 21+, cenc only|AUTHORIZED LAB: self-generated content with project-owned keys, local licence-server simulator (DRM_RESEARCH_ARCHITECTURE)|outside the lab: 'Encrypted with authorized key access' only for project-made test content; any third-party Clear Key stream is classified and not decrypted|R4 lab
Clear Key AES-128 (HLS CPIX identifier)|3ea8778f-7742-4bf9-b18b-e834b2acbd47|— |DIF (HLS identifiers for CPIX lookups)|n/a (HLS AES-128)|lab: AES-128 HLS test streams made by the project|AES-128 clear-key HLS under B-0357 boundary|R2a
Clear Key SAMPLE-AES (HLS CPIX identifier)|be58615b-19c4-4684-88b3-c8c57e99e957|— |DIF|EXO: Sample AES NO|lab only|classify|R4 lab
Huawei WisePlay / ChinaDRM (conflict)|3d5e6d35-9b9a-41e8-b843-dd3c6e72c42c|com.huawei.wiseplay (SHK)|SHK maps to com.huawei.wiseplay; DIF lists 'ChinaDRM' — CONFLICT recorded (Research_Standards §1 rule 7)|Huawei devices [K]|detection only|Protected / Not Downloadable|R1b detection
Nagra MediaAccess PRM 3.0|adb41c24-2dbf-4a6d-958b-4457c0d27b95|—|DIF|vendor SDK|detection only|Protected / Not Downloadable|R1b detection
Nagra One-way hardware DRM|66472929-a568-69b6-53a2-352f951475e7|—|DIF|hardware|detection only|Protected / Not Downloadable|R1b detection
Verimatrix VCAS|9a27dd82-fde2-4725-8cbc-4234aa06ec09|—|DIF|vendor SDK|detection only|Protected / Not Downloadable|R1b detection
Irdeto Content Protection|80a6be7e-1448-4c37-9e70-d5aebe04c8d2|—|DIF|vendor SDK|detection only|Protected / Not Downloadable|R1b detection
Viaccess-Orca DRM (VODRM)|b4413586-c58c-ffb0-94a5-d4896c1af6c3|—|DIF|vendor SDK|detection only|Protected / Not Downloadable|R1b detection
Synamedia / Cisco / NDS VideoGuard|a68129d3-575b-4f1a-9cba-3223846cf7c3|—|DIF|vendor SDK|detection only|Protected / Not Downloadable|R1b detection
CMLA (OMA DRM)|644fe7b5-260f-4fad-949a-0762ffb054B4|—|DIF|legacy mobile|detection only|Protected / Not Downloadable|R1b detection
DivX DRM Series 5|35bf197b-530e-42d7-8b65-1b4bf415070f|—|DIF|legacy|detection only|Protected / Not Downloadable|R1b detection
Arris Titanium / Commscope Titanium V3|279fe473-512c-48fe-ade8-d176fee6b40f; 37c33258-7b99-4c7e-b15d-19af74482154|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
SecureMedia / SteelKnot|1f83e1e8-6ee9-4f0d-ba2f-5ec4e3ed1a66; 992c46e6-c437-4899-b6a0-50fa91ad0e39|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
Alticast|616c7469-6361-7374-2d50-726f74656374|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
ABV DRM (MoDRM)|6dd8b3c3-45f4-4a68-bf3a-64168d01a4a6|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
CoreCrypt (CoreTrust)|45d481cb-8fe0-49c0-ada9-ab2d2455b2f2|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
DigiCAP SmartXess|dcf4e3e3-62f1-5818-7ba6-0a6fe33ff3dd|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
MobiTV DRM|6a99532d-869f-5922-9a91-113ab7b1e2f3|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
Unitend DRM (UDRM)|aa11967f-cc01-4a4a-8e99-c5d3dddfea2d|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
VisionCrypt (Gospell)|793b7956-9f94-4946-a942-23e7ef7e44b4|—|DIF|vendor|detection only|Protected / Not Downloadable|R1b detection
Windows Media DRM (legacy ASF)|— (ASF Content Encryption objects) [K]|—|[K]|not on Android|detection only|Protected / Not Downloadable|R3 detection
Adobe ADEPT (ebook DRM)|— (META-INF/rights.xml + encryption.xml in EPUB/PDF) [K]|—|[K]|reader apps|detection only|Protected / Not Downloadable|R3 detection
Readium LCP (ebook DRM)|— (license.lcpl in EPUB/PDF package) [K]|—|[K]|Readium toolkits|detection only; user's own licensed reader app opens it|Protected / Not Downloadable (opened only by licensed readers)|R3 detection
Amazon Kindle DRM (AZW/KFX)|— (DRM flag in MOBI header / KFX voucher) [K]|—|[K]|Kindle app only|detection only|Protected / Not Downloadable|R3 detection
Audible AAX/AA protection|— (adrm atom in MP4) [K]|—|[K]|Audible app|detection only|Protected / Not Downloadable|R3 detection
Apple FairPlay (iTunes legacy files)|— (sinf/drms boxes in M4P/M4V) [K]|—|[K]|not on Android|detection only|Protected / Not Downloadable|R3 detection
"""

def table(raw, n):
    out = []
    for line in raw.strip().splitlines():
        if not line.strip() or line.startswith('#'):
            continue
        p = [x.strip() for x in line.split('|')]
        if len(p) != n:
            raise ValueError('%d fields, want %d: %s' % (len(p), n, line))
        out.append(p)
    return out

if __name__ == '__main__':
    print(len(table(PROTOCOLS_NEW, 15)), len(table(STREAMING, 12)), len(table(MANIFESTS, 7)), len(table(SEGMENTS, 7)), len(table(BROWSER, 8)), len(table(ENCRYPTION, 8)), len(table(DRM, 8)))
