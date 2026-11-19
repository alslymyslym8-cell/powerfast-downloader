# Board review B — team3_desktop, team5_protocols, team6_media_capture

Reviewer: Board member B (did not write the reports). Review date: 2026-11-18. Research-only phase; no code.

**How this review was done.** All three reports were read in full. Claims were checked against the cited sources or the upstream repositories by direct fetch: licence files and READMEs from raw.githubusercontent.com, repository trees by shallow clone (JDownloader mirror, pyLoad, Deluge), and official pages (qBittorrent news, Real-Debrid, AllDebrid, Premiumize, TorBox OpenAPI, Android developer docs, vendor sites). No web search was needed. Everything below is paraphrased. Anything not fetched in this session is labelled "board member recollection — unverified".

**Limits of this review.** Pages that could not be read: Dropbox HTTP docs (JavaScript-only), Synology knowledge-base article body, TorBox Swagger UI (the OpenAPI JSON was read instead), Maven Central metadata (proxy refused), GitHub HTML via curl (WebFetch worked), Android `WebView` reference (truncated before the class). FDM 6 has no official settings reference that I could find; that gap stays open. MediaFire, FlashGet, Download Master beyond its Wikipedia entry, Mipony, BitComet, DLNA libraries and WARC-on-Android were not fetched.

---

## 1. Verdicts

| Report | Verdict | Claims checked | Failed | Reason in one line |
|---|---|---|---|---|
| team3_desktop.md | **ACCEPTED WITH CONDITIONS** | 28 | 4 | Accurate where it looked (aria2, JDownloader, XDM, Gopeed, AB DM all check out), but a whole product category (Xunlei/Thunder offline-cloud download and P2SP) is absent, FDM 6 settings are missing, and two licence statements are wrong or imprecise. |
| team5_protocols.md | **ACCEPTED WITH CONDITIONS** (rows 169–172, 185, 192 rejected pending rework) | 31 | 3 | Sourced rows are reliable (28 of 31 verified), but 71 ID rows carry an UNVERIFIED tag and 11 rows cite no source at all. Nine library licences the team left unread were settled by this review with one fetch each, so the gap was effort, not access. |
| team6_media_capture.md | **ACCEPTED WITH CONDITIONS** | 26 | 2 | The most accurate of the three (24 of 26 verified), but it admits not researching e-book downloaders, WARC/MHTML on Android, DLNA, PGP and JDownloader specifics, and it mis-states the licence position of the FFmpeg build it recommends. |

Totals: **85 claims checked, 9 failed** (wrong, imprecise on a licence, or not supported by the cited source).

### 1.1 team3_desktop — reasons

- Strengths: the aria2 catalogue is exact (197 option directives counted in the manual source; defaults spot-checked), and the JDownloader settings were read from source and match the mirror today.
- The report says 544 of 554 rows are "confirmed". That overstates it: several "confirmed" rows carry a bracketed "likely" or "unverified" part (rows for JD auto-clean, delete-after-extraction, reconnect methods, Anti-standby, pyLoad addons, Persepolis scheduling). Count those as partial.
- Coverage holes the team itself lists: FDM 6 settings, Folx (nine hidden table rows), Neat, Ninja, and 17 named products never opened. I confirm the Neat and Ninja vendor pages contain nothing beyond what the team captured, so those two are thin because the vendors publish little, not because the team missed it.
- Not acceptable as final: no row anywhere on Xunlei/Thunder, Synology Download Station, Internet Download Accelerator/Download Master, BitComet HTTP features or Mipony. The brief said "every feature".
- Section 4 (Android porting analysis) is unsourced engineering opinion. It is labelled as such, which is correct, but it must not be merged into the baseline as fact.

### 1.2 team5_protocols — reasons

- The brief quoted "92 of 203 rows tagged UNVERIFIED". The file has 92 occurrences of the tag; they sit in **71 of 203 ID rows**, plus the client-notes and short-list tables. 11 ID rows give "none" as their source.
- This review cleared at least one tag in **29 rows** (18 fully, 11 partly) and corrected one tagged statement. None had to be struck as false. About 42 tagged rows remain open (list in section 7).
- Row 203, the licence summary, is rated High confidence while section 7 of the same report says the jed2k and tor-android licences were "not read" and libtorrent's is unverified. That row must be replaced by the board table in section 5.
- IDs are out of order (198–203 appear before 164; 163 appears last). All 203 are unique, so this is cosmetic.
- Rejected rows: 169 Dropbox (endpoints still unread), 170–171 MEGA (crypto and quota unread), 172 MediaFire (nothing read), 185 seedbox workflow (no source), 192 AirDC++ remote (API unread). These are in scope and currently contain nothing checkable.

### 1.3 team6_media_capture — reasons

- yt-dlp, EJS, youtubedl-android, NewPipe Extractor, cobalt, streamlink, gallery-dl, Media3, VirusTotal and OpenSubtitles claims all verified.
- 38 of 222 feature rows carry an UNVERIFIED tag, concentrated in section 3C (browser capture) where 1DM and ADM were described from a directory listing only. That section leans on teams 2 and 4 and must be cross-referenced before merge.
- Open question 11 in the report is a list of scope items that were simply not done.

---

## 2. Spot-check table

Verdict key: **V** verified · **W** wrong · **I** imprecise on a point that matters · **N** cited source does not say this · **U** unreachable.

### 2.1 team3_desktop (28 checked, 4 failed)

| # | Claim | Source checked | Verdict |
|---|---|---|---|
| 1 | aria2 manual has 197 options | aria2c.rst in aria2/aria2 (counted 197 option directives) | V |
| 2 | aria2 defaults: 1 connection per server, TLSv1.2 minimum, 16M disk cache, 55 BT peers, 2M RPC request cap, 1000 results kept, 5M no-allocation limit, 86400 s server-stat timeout | same file | V |
| 3 | 36 RPC methods and 6 notifications | same file (42 function directives) | V |
| 4 | aria2 licence "GPL-2.0 (with OpenSSL exception)" | src/main.cc header | **I** — the header grants version 2 or any later version, plus the OpenSSL exception. "Or later" matters for combining with GPL-3.0 code. |
| 5 | Motrix v1: 10 concurrent tasks, 64 threads, UPnP/NAT-PMP, daily tracker update | Motrix raw README | V |
| 6 | Motrix front page advertises "Turbo" v2.0.0-beta.30 with QuickJS plugins, CLI, headless server, speed profiles | github.com/agalwood/Motrix | V |
| 7 | Rayburst: protocol list, HLS/DASH, lightweight mode, 10 colour schemes, 27 languages | motrix-next raw README | V (licence MIT now confirmed from the repo; the team had it from AlternativeTo only) |
| 8 | JD defaults: 3 simultaneous downloads, 1 chunk (1–20), pause speed 10240 B/s, 128 MB kept free, 500 KB buffer (100–100480), 3 plugin retries, 50 KiB/s stored limit | GeneralSettings.java in mirror/jdownloader | V |
| 9 | JD LinkCrawler has five rule types | LinkCrawlerRule.java | V |
| 10 | JD Scheduler action list | ActionHelper.java (18 action classes, one of them a debug action) | V |
| 11 | JD Event Scripter trigger list | EventTrigger.java (26 triggers) | V — but the knowledge-base article cited alongside names no triggers; cite the source file only |
| 12 | JD Folder Watch: default folder `folderwatch`, 10 s interval | FolderWatchConfig.java | V |
| 13 | MyJDownloader direct modes LAN / LAN+WAN manual / LAN+WAN UPnP, port 3129, device ports 80 and 10101 | MyJDownloaderSettings.java | V |
| 14 | JD extraction: CPU priority HIGH, no delete by default, sub-folder threshold 2, password list | ExtractionConfig.java | V |
| 15 | JD extension list (8 named) | extensions directory in mirror | V, incomplete — a `growl` extension directory also exists |
| 16 | FDM features page names 6.35, 24 languages, Android remote start, add-ons; legacy 3.9 list | freedownloadmanager.org/features.htm | V |
| 17 | FDM three traffic modes (low/medium/high) | features page and Wikipedia | V via Wikipedia; the features page does not describe modes |
| 18 | XDM 9: GPL-3.0, localhost port 8597, no YouTube, no DRM, JDK 25, headless CLI, MP4 muxing without ffmpeg | xdm raw README | V |
| 19 | AB Download Manager: Apache-2.0, Android build, not on Google Play | repo LICENSE and README | V |
| 20 | Gopeed: GPL-3.0, MCP endpoint, ed2k, platform list | repo LICENSE and README | V |
| 21 | Persepolis: 64 connections, scheduling, GPL-3.0 | repo README and LICENSE | V |
| 22 | Neat DM: all 13 feature rows | neatdownloadmanager.com | V |
| 23 | Ninja DM: all vendor-page rows | ninjadownloadmanager.com | V |
| 24 | Folx: 2 vs 20 threads, tags + Spotlight, v5.34 June 2026, 10 languages | mac.eltima.com | V |
| 25 | Folx: torrent and magnet "in the free tier" | same page | **N** — the comparison table's tier marks do not render; the tier is not stated |
| 26 | EagleGet: protocols, browsers, MD5/SHA1, AV hook, scheduler, silent mode, export, failed sniffer test | Softpedia review | V (9 of 9) |
| 27 | DAP: Mirror Search timing, Link Checker, Basket, browser, imports, global scheduler, DAPsters, four filters; add-ons "trace cleaner, file shredder" | Softpedia review | V for 9 points; **N** for "file shredder" in that source |
| 28 | DownThemAll licence "GPL-2.0" | repo LICENSE.md | **W** — the core is MIT; only the interface is GPL-2.0 |

Also confirmed without counting: DownThemAll TODO list; pyLoad AGPL-3.0 and addon names (list incomplete, see section 4); ArrowDL LGPL-3.0.
Not checkable: uGet licence (no licence file found at the expected repository path).

### 2.2 team5_protocols (31 checked, 3 failed)

| # | Claim | Source checked | Verdict |
|---|---|---|---|
| 1 | libtorrent4j is MIT | repo LICENSE.md | V |
| 2 | jlibtorrent is MIT and 16 KB page-size compatible | repo LICENSE.md and README | V |
| 3 | jlibtorrent "min SDK 24" | repo README | **W** — the README says the native libraries are built for API 26 (Android 8.0) and up |
| 4 | libtorrent is BSD (tagged unverified) | arvidn/libtorrent LICENSE | V — BSD 3-clause |
| 5 | LibreTorrent feature list; GPLv3+; 4.1.1 on 28 Jul 2026; Android 7.0+ | repo README, F-Droid page | V |
| 6 | "BEP 17 web seeds removed in libtorrent 2.1" | docs/features.rst on master; ChangeLog | **N** — the official features page on master still lists BEP 17 and BEP 19, and I found no removal line in the ChangeLog. The claim rests on a third-party release mirror only. |
| 7 | libtorrent has WebTorrent with a STUN-server setting | settings_pack.hpp | V (existence). "On by default in 2.1.0" not re-confirmed. |
| 8 | qBittorrent 5.3.0 on 19 Oct 2026 with libtorrent 2.1.x default, STUN setting, I2P PEX, IP-range ban, multiple mail recipients | qbittorrent.org/news | V |
| 9 | qBittorrent 5.2 (API key, per-category share limits, SOCKS4 for search, WebUI creator), 5.1 (tracker list from URL, cookies, web seeds), 5.0 (SSL torrents, Mark-of-the-Web, subcategories) | same page | V |
| 10 | qBittorrent options: watched folders, `.!qB`, tracker port 9000, anonymous mode, interface binding, SSRF mitigation, IDN, privileged ports, choker, UPnP lease, external program, e-mail, pre-allocation, alternative limits, uTP mixed mode | qBittorrent options wiki | V (15 of 15) |
| 11 | Transmission RPC: JSON-RPC 2.0 and snake_case in 4.1, 409 session handshake, port_test, group_set, sequential download plus start-from-piece | docs/rpc-spec.md | V |
| 12 | Transmission licence GPL-2.0-only or GPL-3.0-only | COPYING | V (also allows OpenSSL linking; some files are more permissive) |
| 13 | qBittorrent licence conflict (GPLv3+ vs GPL-2.0-or-later) | COPYING | V, resolved — source is GPLv2-or-later, binaries GPLv3-or-later, both with an OpenSSL exception |
| 14 | sshj 0.40.0, Apache-2.0, SFTP v0–3, Terrapin affects up to 0.37.0 | README.adoc, LICENSE | V |
| 15 | smbj 0.13.0 | README.adoc | V |
| 16 | jcifs-ng is LGPL-2.1 | LICENSE | V |
| 17 | yajsync is GPLv3 | LICENSE | V |
| 18 | Real-Debrid: 250 requests/minute; unrestrict, torrents, streaming, hosts endpoints; device flow issuing per-user credentials; no instantAvailability | api.real-debrid.com | V |
| 19 | AllDebrid: 12/s and 600/min; PIN flow; AUTH_BLOCKED; delayed links; live-mode deltas; redirector; cache host lists | docs.alldebrid.com | V |
| 20 | Premiumize: transfer, directdl, cache/check, services/list, zip, folder endpoints; device code and PKCE | premiumize.me/api | V |
| 21 | dataSync foreground services: 6 h per 24 h for apps targeting API 35+ while in background; crash if not stopped | Android FGS timeout page | V |
| 22 | TDLib is BSL-1.0 and supports Android | LICENSE_1_0.txt, README | V |
| 23 | i2pd-android is BSD-3-Clause | LICENSE | V |
| 24 | Deluge built-in plugin names (tagged unverified) | deluge/plugins tree | V — all ten names exact |
| 25 | BiglyBT feature claims (swarm merging, tag/peer-set/network limits, WebTorrent tracker, VPN detection, Tor for search, DLNA, chat, ratings) | biglybt.com/features.php | V |
| 26 | aria2: documented Android build on NDK r21e; RPC over HTTP and WebSocket; monthly release schedule stated | README.rst | V |
| 27 | aria2 licence "GPL-2.0" | src/main.cc | **I** — GPL-2.0-or-later with OpenSSL exception |
| 28 | gomobile-ipfs archived, unmaintained since 2023 | repo README | V |
| 29 | JGit is EDL 1.0 (BSD-3-Clause); JGit 6+ needs Java 11 | eclipse-jgit README | V |
| 30 | jed2k: keyword search via servers and Kad, source lookup | repo README | V |
| 31 | LocalSend is Apache-2.0 | repo LICENSE | V |

### 2.3 team6_media_capture (26 checked, 2 failed)

| # | Claim | Source checked | Verdict |
|---|---|---|---|
| 1 | yt-dlp source is Unlicense; PyInstaller builds are GPLv3+ | repo LICENSE, README | V |
| 2 | yt-dlp needs Python 3.11+ | README | V |
| 3 | EJS: Deno ≥ 2.3, Node ≥ 22, QuickJS, Bun deprecated; only Deno on by default | yt-dlp EJS wiki, README | V (also: Bun minimum 1.2.11; QuickJS minimum build 2023-12-9; every QuickJS-NG build accepted) |
| 4 | Options exist: live-from-start (experimental), impersonate, preset aliases, xff, throttled-rate, http-chunk-size, hls-use-mpegts, concat-playlist, wait-for-video | README | V |
| 5 | youtubedl-android: GPL-3.0; needs extractNativeLibs; README still says Python 3.8; direct writes limited to Download/Documents; optional ffmpeg and aria2c modules | repo LICENSE, README | V |
| 6 | youtubedl-android releases: 0.18.1 pre-release adds QuickJS; 0.18.0 adds 16 KB pages; 0.17.1 moved to FFmpeg 7.0.1, aria2 1.37.0, Python 3.11.10 | releases page | V (years still not shown) |
| 7 | NewPipe Extractor: five services, GPL-3.0-or-later, desugaring below API 33 | README, LICENSE | V |
| 8 | ffmpeg-kit retired; LGPL-3.0, GPL-3.0 with GPL libraries | README, LICENSE | V |
| 9 | cobalt: 21 services, AGPL-3.0, picker for multi-item posts, TikTok without watermark | api/README.md, LICENSE | V |
| 10 | gallery-dl: GPL-2.0, 1.32.x, development moved to Codeberg, OAuth sites, PostgreSQL archive | repo page, LICENSE | V |
| 11 | streamlink 8.6.3, BSD 2-clause, option list, segment threads 1–10, no DRM wording | cli docs, LICENSE | V |
| 12 | N_m3u8DL-RE: MIT, IPTV M3U channel pick, `doctor`, `concat` | LICENSE, README | V (default thread count not re-checked) |
| 13 | 7-Zip-JBinding-4Android: LGPL-2.1, 7-Zip 16.02 engine, format list | LICENSE, README | V |
| 14 | libarchive-android: Apache-2.0, v1.1.6, bundled codecs | LICENSE, README | V |
| 15 | adblock-rust MPL-2.0; AdblockAndroid LGPL-2.1 | LICENSE files | V |
| 16 | VirusTotal public API: 4/min, 500/day, not for commercial products | VirusTotal docs | V |
| 17 | OpenSubtitles: 5/day anonymous, 20/day free account | OpenSubtitles help | V |
| 18 | Media3 1.10 on 30 Mar 2026: Dolby Vision profile 10, VVC in MP4, redundant-stream fallback, frame-rate cap | Android Developers blog | V |
| 19 | IDM refuses protected streams with a legal-reasons message; optional panel for protected content | IDM FAQ | V |
| 20 | YTDLnis 1.9.1.1 on 19 Oct 2026; nightly 2 Nov 2026; lrclib lyrics; burn-subtitles plugin; cookies into NewPipe Extractor; separate WebView process | releases page | V |
| 21 | Row A15: subscriptions with auto-download found in 4K Video Downloader Plus (only) | YTDLnis README | **W** — YTDLnis lists "observe sources": watch playlists and channels, auto-download new uploads, optional sync |
| 22 | Legal note 7 and row E01: FFmpeg builds fall under LGPL; use the FFmpeg bundled in youtubedl-android | youtubedl-android BUILD_FFMPEG.md; Termux ffmpeg recipe | **I** — that FFmpeg is built from the Termux recipe, which enables GPL and version-3 options with x264/x265 and declares GPL-3.0. It is not an LGPL build. |
| 23 | SingleFile AGPL-3.0; HTTrack GPL-3.0; AntennaPod GPL-3.0; Instaloader MIT; Chaquopy MIT; spotDL MIT; vdhcoapp GPL-2.0 | LICENSE files | V |
| 24 | Seal and YTDLnis are GPL-3.0 and reserve their names | LICENSE, READMEs | V |
| 25 | Media3 is Apache-2.0 (tagged unverified) | androidx/media LICENSE | V |
| 26 | Android 10+ blocks background clipboard reads (tagged unverified) | Android 10 privacy changes page | V — only the default input method or the focused app may read it |

Still unconfirmed after trying: SponsorBlock database licence (the API page refers to a licence without naming it in the text fetched; CC BY-NC-SA 4.0 is board member recollection — unverified); `WebView.saveWebArchive` and print adapter (reference page truncated; board member recollection — unverified).

---

## 3. Errors to correct

1. **team3, aria2 overview.** Licence is GPL-2.0-or-later with an OpenSSL linking exception, not plain GPL-2.0.
2. **team3, DownThemAll overview.** Licence is MIT for the core and GPL-2.0 for the interface; forks must be GPL-2.0 and use their own name and logo.
3. **team3, Folx "Torrent + magnet" row.** Remove "in the free tier" or find a source; the cited page does not state the tier.
4. **team3, DAP "Extra add-ons" row.** "File shredder" is not in the Softpedia review; cite AlternativeTo alone for it or drop it.
5. **team3, Event Scripter row.** Drop the knowledge-base citation for the trigger list; only the source file supports it.
6. **team3, JD extension list.** Add the Growl extension.
7. **team3, JD reconnect row.** Upgrade from "likely": the source tree has LiveHeader, UPnP, external-program, batch, Speedport Hybrid and EasyBox 804 reconnect plugins.
8. **team3, JD Usenet row.** Upgrade "NZB: unverified": the tree has an NZB container class and a generic NZB decrypter.
9. **team3, XDM overview.** Add that `xdm-core` up to 9.0.9 was Apache-2.0, and that the Android module is GPL-3.0 with additional terms covering the name and logo.
10. **team3, header.** Replace "544 rows are confirmed" with a count that treats rows carrying a bracketed "likely/unverified" part as partial.
11. **team3, matrix rows "RSS auto-download — Folx only" and "Torrent search inside the app — Folx only".** Scope the wording to "in this product set"; Synology Download Station and every torrent client in team5 have both.
12. **team5, executive finding 1 and section 7.** jlibtorrent natives target API 26, not min SDK 24.
13. **team5, row 16.** Mark "BEP 17 removed in libtorrent 2.1" as disputed until confirmed from the upstream ChangeLog; the upstream features page still lists it.
14. **team5, rows 161, 203 and section 7.** aria2 is GPL-2.0-or-later with OpenSSL exception. Also "monthly cadence stated" describes the README's policy, not practice: Termux and youtubedl-android both still ship 1.37.0.
15. **team5, row 117.** Delete "needs BouncyCastle/EdDSA on Android": sshj's release notes say the hard BouncyCastle dependency became optional and the EdDSA dependency was removed.
16. **team5, row 203.** Replace with the table in section 5; confidence there was overstated.
17. **team5, section 0.** State the real tag count: 71 ID rows, 92 occurrences.
18. **team5, row 170 and legal note on MEGA.** The MEGA SDK repository is BSD 2-clause with SWIG Java bindings and an Android example. The "code review licence" wording does not describe the SDK.
19. **team5, section 7 short-list.** Fill "Not read" cells: jed2k (see section 5, ambiguous text), tor-android (BSD 3-clause for the Orbot-derived wrapper).
20. **team6, row A15.** Add YTDLnis ("observe sources") next to 4K Video Downloader Plus.
21. **team6, legal note 7, row E01, key finding 3.** State that youtubedl-android's FFmpeg module is a GPL-3.0 build. A closed-source product cannot use it and needs its own LGPL-only FFmpeg build (no x264/x265).
22. **team6, product table.** FFmpeg row: default licence is LGPL-2.1-or-later, GPL when GPL parts are enabled (now verified; raise from Low). youtube-dl is Unlicense (verified). aria2c is GPL-2.0-or-later (verified).
23. **team6, key finding 1.** "Every serious Android media downloader wraps yt-dlp through youtubedl-android" conflicts with the report's own note that YTDLnis 1.9 ships its own upgradable Python, FFmpeg, Node and Deno packages. Reword.
24. **team6, rows C17, C21, C24, E20, E30, E34.** Remove the UNVERIFIED tags on JDownloader items by citing team3, which confirmed link-crawler rules, clipboard observer, MyJDownloader extensions, Event Scripter, delete-after-extract and Packagizer from source.
25. **team6, section 0.** "About 50 searches/fetches" against 64 listed sources; state the real numbers.

---

## 4. Missing features found (to merge into the baseline)

Confidence: High = read in a primary source this session; Medium = Wikipedia or one secondary source; names-only = file or directory name confirmed, behaviour inferred.

| # | Feature | Product | Description | Source URL | Confidence |
|---|---|---|---|---|---|
| 1 | P2SP multi-source acceleration | Xunlei (Thunder) | Vendor network indexes the same file across HTTP/FTP servers and peer clients and pulls from all of them at once | https://zh.wikipedia.org/wiki/迅雷 | Medium |
| 2 | Offline (cloud) download | Xunlei | Vendor servers fetch the file first, the user then downloads from those servers; paid; one task may hold up to 2,000 files | https://zh.wikipedia.org/wiki/迅雷 | Medium |
| 3 | High-speed channel | Xunlei | Members download from vendor mirror servers; works only for files mirrored there or fetched offline; monthly traffic allowance, charged at half rate 02:00–12:00 | https://zh.wikipedia.org/wiki/迅雷 | Medium |
| 4 | Remote download to other devices | Xunlei | Web interface starts downloads on a remote NAS, router or PC | https://zh.wikipedia.org/wiki/迅雷 | Medium |
| 5 | Cloud drive tied to the downloader | Xunlei | Personal cloud storage (added 2020) with sharing and offline download into it | https://zh.wikipedia.org/wiki/迅雷 | Medium |
| 6 | Membership tiers that remove ads and unlock speed | Xunlei | Adware client; VIP login disables banners and unlocks channels; levels rise with points | https://en.wikipedia.org/wiki/Xunlei | Medium |
| 7 | Built-in browser and skins | Xunlei | Browser inside the manager; changeable skins | https://en.wikipedia.org/wiki/Xunlei | Medium |
| 8 | `thunder://` link handler | Rayburst | Registers as handler for magnet, ed2k, thunder and its own scheme (link decoding rule: board member recollection — unverified) | https://raw.githubusercontent.com/AnInsomniacy/motrix-next/main/README.md | High |
| 9 | Dock badge/progress, tray speed readout, first-launch language detection | Rayburst | macOS Dock progress and optional tray speed; picks UI language from the system at first start | same | High |
| 10 | NAS download service protocol set | Synology Download Station | BT, FTP, HTTP, NZB and eMule in one service | https://www.synology.com/en-global/dsm/packages/DownloadStation | High |
| 11 | BT search with built-in and user-added engines | Synology Download Station | Search torrents through default engines and ones the user adds | same | High |
| 12 | RSS subscription, auto-unzip, file-hosting site downloads | Synology Download Station | Feed subscriptions; extracts archives on the NAS after download; fetches from several file-hosting sites | same | High |
| 13 | Archive content preview before download | Internet Download Accelerator / Download Master | Shows what is inside a remote ZIP or RAR before fetching it | https://en.wikipedia.org/wiki/Internet_Download_Accelerator | Medium |
| 14 | FTP server browser, automatic speed mode, browser takeover incl. Yandex and Maxthon | Internet Download Accelerator | Browse FTP sites; manual or automatic speed limiting; captures downloads and streaming video from seven browsers; URL lists from clipboard or drag-and-drop | same | Medium |
| 15 | Account usage rules | JDownloader 2 | Per-host rules that order and group accounts (which account or free mode is tried first) | https://github.com/mirror/jdownloader/tree/master/src/org/jdownloader/controlling/hosterrule | names-only |
| 16 | Extra container and import formats | JDownloader 2 | NZB, SFDL, AMZ, Metalink, internet-shortcut files, JD2 list and account import, SFT | https://github.com/mirror/jdownloader/tree/master/src/org/jdownloader/container | names-only |
| 17 | Reconnect plugin set | JDownloader 2 | LiveHeader router scripts, UPnP, external program, batch file, plus device-specific Speedport Hybrid and EasyBox 804 | https://github.com/mirror/jdownloader/tree/master/src/jd/controlling/reconnect/pluginsinc | names-only |
| 18 | Generic NZB decrypter and generic Usenet account | JDownloader 2 | NZB files are parsed into Usenet downloads | https://github.com/mirror/jdownloader/blob/master/src/jd/plugins/decrypter/GenericNZBDecrypter.java | names-only |
| 19 | Growl notification extension | JDownloader 2 | Sends notifications to Growl | https://github.com/mirror/jdownloader/tree/master/src/org/jdownloader/extensions | names-only |
| 20 | PAC-file proxy selector, proxy list import/export | JDownloader 2 | Automatic proxy script support and export/import of the proxy table ("rotation" as such not confirmed) | https://github.com/mirror/jdownloader/tree/master/src/jd/controlling/proxy | names-only |
| 21 | Plugin volume | JDownloader 2 | Mirror snapshot holds 1,104 hoster plugin files and 680 decrypter plugin files | https://github.com/mirror/jdownloader | High (snapshot count) |
| 22 | Hand-off of torrents to Transmission | pyLoad | `TransmissionRPC` addon; `TORRENT` and `NZB` addons and containers | https://github.com/pyload/pyload/tree/develop/src/pyload/plugins/addons | names-only |
| 23 | More notifier and captcha addons | pyLoad | DiscordNotifier, BypassCaptcha, CaptchaAI, Solvecha in addition to those team3 listed | same | names-only |
| 24 | Container, extractor and interactive-captcha plugin sets | pyLoad | Containers CCF, DLC, NZB, RSDF, TORRENT, TXT; extractors HJSplit, 7z, UnRar, UnTar, UnZip; handlers for reCAPTCHA, hCaptcha, Turnstile, SolveMedia, CircleCaptcha | https://github.com/pyload/pyload/tree/develop/src/pyload/plugins | names-only |
| 25 | Plugin counts | pyLoad | About 210 downloader, 71 decrypter and 110 account plugin files | same | High (snapshot count) |
| 26 | Android app in the same repository | XDM 9 | `xdm-android` shares the engine; F-Droid and GitHub APKs are pure GPL-3.0, store builds may add proprietary parts | https://raw.githubusercontent.com/subhra74/xdm/master/README.md | High |
| 27 | Append category/label to save path | qBittorrent | Option adds the torrent's label as a sub-folder | https://github.com/qbittorrent/qBittorrent/wiki/Explanation-of-Options-in-qBittorrent | High |
| 28 | Process memory priority | qBittorrent | OS memory-priority setting for the client | same | High |
| 29 | Desktop behaviour toggles | qBittorrent | Double-click action, start minimised, splash screen, exit confirmation, minimise/close to tray, update check, recheck confirmation, bring add-dialog to front | same | High |
| 30 | File-type and magnet association switches | qBittorrent | Per-type toggle for `.torrent` files and magnet links | same | High |
| 31 | Default trackers for public torrents | Transmission | Session setting holding announce URLs, with blank lines separating tiers | https://github.com/transmission/transmission/blob/main/docs/rpc-spec.md | High |
| 32 | Built-in plugin set | Deluge | AutoAdd, Blocklist, Execute, Extractor, Label, Notifications, Scheduler, Stats, Toggle, WebUi | https://github.com/deluge-torrent/deluge/tree/master/deluge/plugins | names-only |
| 33 | Web JSON-RPC at `/json` | Deluge | JSON-RPC v1; includes fetching a torrent from a URL with an optional cookie; core methods exposed too | https://deluge.readthedocs.io/en/latest/reference/webapi.html | High |
| 34 | Capacity limits | BiglyBT | Overall transfer caps for ISP allowances, separate from rate limits | https://www.biglybt.com/features.php | High |
| 35 | Decentralised content replication plugin | BiglyBT | Plugin that replicates modifiable files between peers | same | High |
| 36 | Restricted add-only API key | SABnzbd | Separate key that may only add jobs; full key for everything else | https://sabnzbd.org/wiki/configuration/4.5/api | High |
| 37 | Queue and history operations over API | SABnzbd | Add by URL, upload or server path; per-job priority, rename, category, script; retry one or all failed; speed limit; read/write any config key | same | High |
| 38 | Cache check for torrents, Usenet and web links | TorBox | `checkcached` for each of the three download types | https://api.torbox.app/openapi.json | High |
| 39 | Download-link request, single and batch; async job creation | TorBox | `requestdl` (+ batch) and asynchronous create endpoints for torrents, Usenet and web downloads | same | High |
| 40 | Push finished downloads to other clouds | TorBox | Upload jobs to Google Drive, Dropbox, OneDrive, GoFile, 1fichier and Pixeldrain with job-status polling | same | High |
| 41 | RSS, queued downloads, stream creation, device-code login | TorBox | Feed management; queue for over-limit items; stream endpoints; device-code sign-in | same | High |
| 42 | New-location verification and magnet cap | AllDebrid | Login from a new device is blocked until confirmed by e-mail (status poll and one resend); at most 30 active magnets | https://docs.alldebrid.com/ | High |
| 43 | LAN discovery by multicast with HTTP fallback | LocalSend protocol | UDP multicast announce on default port 53317; fingerprint prevents self-discovery; HTTP path for devices without multicast | https://raw.githubusercontent.com/localsend/protocol/main/README.md | High |
| 44 | Embeddable build of rclone | rclone | `librclone` C-shared library and a gomobile binding exist upstream | https://raw.githubusercontent.com/rclone/rclone/master/librclone/README.md | High |
| 45 | Android aria2 remote client | Aria2App | GPL-3.0 Android app controlling aria2 | https://github.com/devgianlu/Aria2App | High |
| 46 | Observe sources | YTDLnis | Watches playlists and channels, downloads new uploads automatically, optional sync | https://raw.githubusercontent.com/deniscerri/ytdlnis/main/README.md | High |
| 47 | Multi-cut with merge | YTDLnis | Any number of cuts by timestamp or chapter, optionally merged into one file | same | High |
| 48 | Bulk edit and sort of playlist items; file-name templates with live preview | YTDLnis | Change type, format, path and template for all items at once; sort by author, duration, title, date | same | High |
| 49 | Third-party app hook by package name | YTDLnis | Other apps address it through its published package name | same | High |
| 50 | Privacy-preserving segment lookup | SponsorBlock API | Query by the first 4–32 characters of the video ID's SHA-256 so the server does not learn the exact video | https://wiki.sponsor.ajay.app/w/API_Docs | High |
| 51 | Web serial to e-book with incremental update | FanFicFare | Builds EPUB or HTML from 100+ story sites; re-run fetches only new chapters into the existing EPUB; Calibre plugin and pip CLI | https://github.com/JimmXinu/FanFicFare | High |
| 52 | Panel for protected content with fallback attempt | IDM | Optional panel on protected videos; pressing it tries an unprotected protocol before showing the legal-reasons warning (already in team6 C03; confirm in baseline) | https://internetdownloadmanager.com/register/new_faq/video11.html | High |

**52 rows added.** Asked for but not confirmed in this session, so not added: FDM 6 full settings, FlashGet classic features, Download Master catalogue search, MediaFire API, Dropbox endpoints, JDownloader proxy rotation as a named feature, manga downloaders beyond what team6 has, WARC writing on Android, DLNA client libraries, PGP signature checking in any surveyed manager.

---

## 5. Verified licence table

Read from the licence file (or source header where noted) of each repository on 2026-11-18. Where only the licence text was read, "or later" status is not asserted.

| Library / product | Licence found | Basis | Consequence for a closed-source APK |
|---|---|---|---|
| libtorrent (arvidn) | BSD 3-clause | LICENSE | Usable |
| libtorrent4j | MIT | LICENSE.md | Usable |
| jlibtorrent (FrostWire) | MIT | LICENSE.md, README | Usable; natives built for API 26+ |
| aria2 | GPL-2.0-or-later + OpenSSL exception | src/main.cc header, COPYING | Not linkable; separate-process use needs counsel |
| youtubedl-android | GPL-3.0 | LICENSE | Not usable |
| FFmpeg inside youtubedl-android | GPL-3.0 build (GPL and version-3 options, x264, x265) | BUILD_FFMPEG.md + Termux ffmpeg recipe | Not usable |
| FFmpeg upstream | LGPL-2.1-or-later by default; GPL if GPL parts enabled | LICENSE.md | Usable only as an own LGPL build, dynamically linked |
| ffmpeg-kit (retired) | LGPL-3.0; GPL-3.0 for `-gpl` packages | LICENSE, README | Do not adopt |
| yt-dlp | Unlicense (PyInstaller binaries GPLv3+) | LICENSE, README | Source/wheel usable |
| youtube-dl | Unlicense | LICENSE | Usable |
| yt-dlp-ejs | Unlicense, bundling MIT/ISC parts (per yt-dlp README) | yt-dlp README | Usable |
| NewPipe Extractor | GPL-3.0-or-later | LICENSE, README | Not usable |
| Chaquopy | MIT | LICENSE.txt | Usable (route to run yt-dlp without the GPL wrapper) |
| QuickJS-NG / Deno | MIT / MIT | LICENSE files | Usable |
| LibreTorrent | GPL-3.0-or-later | LICENSE.md, F-Droid | Reference only |
| BiglyBT | GPL-2.0 text | LICENSE | Reference only |
| qBittorrent | Source GPL-2.0-or-later; binaries GPL-3.0-or-later; OpenSSL exception | COPYING | Reference only |
| Transmission | GPLv2 or GPLv3; OpenSSL linking allowed; some files more permissive | COPYING | Reference only |
| Deluge | GPL-3.0 + OpenSSL exception | LICENSE | Reference only |
| NZBGet (nzbgetcom) | GPL-2.0 text | COPYING | Not linkable |
| par2cmdline | GPL-2.0 text | COPYING | Not linkable |
| rsync | GPL-3.0 + OpenSSL/xxHash exception | COPYING | Not linkable |
| yajsync | GPL-3.0 | LICENSE | Not linkable |
| Seeker (Android Soulseek) | GPL-3.0 | LICENSE | Not linkable |
| HTTrack | GPL-3.0 | COPYING | Not linkable |
| gallery-dl | GPL-2.0 text | LICENSE | Not linkable |
| vdhcoapp | GPL-2.0 text | LICENSE.txt | Not linkable |
| Seal / YTDLnis | GPL-3.0; names reserved | LICENSE, README | Reference only |
| AntennaPod | GPL-3.0 | LICENSE | Reference only |
| Aria2App | GPL-3.0 | LICENSE | Reference only |
| Gopeed / Persepolis / Brisk | GPL-3.0 | LICENSE | Reference only |
| XDM 9 | GPL-3.0 (v8 and earlier GPL-2.0); `xdm-core` ≤ 9.0.9 Apache-2.0; Android module GPL-3.0 with extra terms | README licence section | Old core versions are permissive; current code is not |
| pyLoad | AGPL-3.0 | LICENSE.md | Reference only |
| cobalt / SingleFile | AGPL-3.0 | LICENSE | Not usable (SingleFile author sells a commercial licence per team6) |
| jcifs-ng | LGPL-2.1 | LICENSE | Usable with LGPL duties |
| libnfs / libsmb2 | LGPL-2.1-or-later for the library; BSD for protocol definitions and DCE/RPC | COPYING | Usable with LGPL duties (dynamic linking) |
| 7-Zip-JBinding-4Android | LGPL-2.1 | LICENSE | Usable with LGPL duties; unRAR terms: board member recollection — unverified |
| AdblockAndroid | LGPL-2.1 | LICENSE | Usable with LGPL duties |
| ArrowDL | LGPL-3.0 | LICENSE.md | Reference only |
| adblock-rust / Varia | MPL-2.0 | LICENSE | Usable; file-level copyleft |
| OkHttp, sshj, sardine-android, libarchive-android, Media3, pCloud Java SDK, PGPainless, ZXing, jwarc, AppAuth-Android, LocalSend, EMC nfs-client, Readability, AB Download Manager | Apache-2.0 | LICENSE files | Usable |
| smbj | Apache-2.0 | LICENSE_HEADER (no root licence file found) | Usable; confirm in the published POM |
| rclone, Dropbox Java SDK, Motrix, Rayburst, AriaNg, N_m3u8DL-RE, spotDL, Instaloader, ArchiveBox, Surge, DLMan, c-ares, ngtcp2 | MIT | LICENSE files | Usable |
| curl / libcurl | curl licence (MIT-style) | COPYING | Usable |
| MEGA SDK | BSD 2-clause | LICENSE | Usable; needs Android 9.0 per README |
| streamlink | BSD 2-clause | LICENSE | Usable |
| i2pd-android | BSD 3-clause | LICENSE | Usable |
| tor-android | BSD 3-clause for the wrapper; file also lists Tor's and other components' own licences | LICENSE | Usable; read component licences |
| JGit | EDL 1.0 (BSD 3-clause) | README | Usable; version 6+ needs Java 11 |
| TDLib | Boost Software License 1.0 | LICENSE_1_0.txt | Usable |
| DownThemAll | MIT core, GPL-2.0 interface | LICENSE.md | Core reusable |
| jed2k | **Ambiguous**: file says Apache-2.0, then prints BSD-style conditions | LICENSE.txt | Permissive either way; counsel to confirm which |
| gomobile-ipfs | MIT / Apache-2.0 dual; archived | README | Do not adopt |
| uGet, jaudiotagger, BiglyBT-Android, SponsorBlock data | **Not verified** | no licence file found at the paths tried | Open |

**Business reading.** A closed-source product is feasible for the torrent engine (libtorrent + either Java wrapper) and for extraction if yt-dlp is run through a permissive Python runtime rather than youtubedl-android. It is not feasible with youtubedl-android, its FFmpeg, NewPipe Extractor, or linked aria2. This needs counsel; it is not legal advice.

---

## 6. Contradictions

### Between reports

1. **aria2 licence.** team3: GPL-2.0 with OpenSSL exception. team5: GPL-2.0. team6: GPL-2.0+ (unverified). Fact: GPL-2.0-or-later with OpenSSL exception.
2. **aria2 maintenance.** team3 says slow, with a popular "new release?" issue. team5 says "monthly cadence stated". The README states a monthly policy; packagers still ship 1.37.0.
3. **ed2k on Android.** team5 calls ed2k high-risk with only jed2k available. team3 documents Gopeed (Go core, Android APK, ed2k since 1.9.3) and Rayburst's aria2 fork adding ED2K. team5 missed both engines.
4. **HLS in aria2.** team3 lists HLS as absent from aria2 and, separately, an aria2 fork ("Aria2 Next") that adds HLS/DASH and ED2K. team5 row 161 evaluates embedded aria2 without mentioning the fork.
5. **JDownloader internals.** team6 marks link-crawler rules, clipboard observer, Event Scripter, Packagizer, delete-after-extract and DLC handling as unverified and says the official feature page was empty. team3 confirmed all of them from source and knowledge-base articles.
6. **Clipboard on Android.** team3 states the Android 10 restriction as fact; team6 tags it unverified. It is verified.
7. **FFmpeg licence.** team5 row 89 says LGPL/GPL; team6 says LGPL or GPL depending on build (Low) and elsewhere groups "ffmpeg builds" under LGPL while recommending youtubedl-android's GPL build.
8. **Media3 licence.** team6 tags Apache-2.0 as unverified in three places; it is Apache-2.0.
9. **Developer verification.** team5 hedges ("timeline may have shifted", Aug 2025 source); team6 states enforcement began 30 Sep 2026 from a June 2026 source. Use team6's later source and drop team5's hedge.
10. **RSS and in-app torrent search.** team3's matrix calls both "Folx only"; team5 shows them in qBittorrent, BiglyBT, µTorrent, LibreTorrent, Flud and others.
11. **Subscriptions.** team6 A15 credits only 4K Video Downloader Plus; its own YTDLnis source lists the feature.

### Inside team3

12. Header claims 544 confirmed rows while rows are tagged "confirmed (… likely)" or "confirmed (… unverified)".
13. Motrix "64 threads" is marked confirmed while the same row says the 16-per-server aria2 cap makes the mechanism unverified.
14. Folder Watch interval is 10 s in source and 1 s in the article; Folx threads 20 vs 10; FDM languages 24 vs 30. All three are disclosed but left unresolved.
15. Matrix marks pyLoad "IP reconnect: not found" without a source check (pyLoad reconnect support: board member recollection — unverified).

### Inside team5

16. Row 203 rates the licence summary High while section 7 lists two of those licences as "not read" and one as unverified.
17. Row 14 tags Transmission 4.0 v2 support unverified; the 4.0.0 release notes confirm v2 and hybrid torrent use.
18. qBittorrent licence given two ways in the client table (now resolved: both are true for source vs binaries).
19. Executive finding 1 says jlibtorrent states min SDK 24; its README says API 26.
20. IDs run 1–162, then 198–203, then 164–197, then 163.

### Inside team6

21. Key finding 1 (everything goes through youtubedl-android) vs the YTDLnis 1.9 description (own package system).
22. Section 0 says about 50 fetches; the source list has 64 entries.
23. Seal is listed with a stable version and described as lagging "by inference" from one user issue; that is a guess presented in a status column.

---

## 7. Resolution of UNVERIFIED rows in team5

**Rows touched: 29 of 71** (18 fully cleared, 11 partly). **Struck as false: 0. Corrected: 1** (row 117).

| Row | Tag | Outcome | Source |
|---|---|---|---|
| 12 | Transmission default trackers | Verified: `default_trackers` session field | rpc-spec.md |
| 14 | Transmission 4.0 handles v2/hybrid | Verified | news-4.0.0.md in transmission repo |
| 18 | SSL torrents exposed by wrapper | Verified: libtorrent4j README lists torrents over SSL | libtorrent4j README |
| 29 | SOCKS5 in libtorrent | Verified: settings header documents SOCKS5 proxying incl. UDP | settings_pack.hpp |
| 49 | Deluge Scheduler plugin | Verified | deluge/plugins tree |
| 57 | Deluge AutoAdd plugin | Verified (scoped-storage note still open) | same |
| 64 | Deluge Execute plugin | Verified | same |
| 115 | Synology DS handles FTP | Verified (FTP REST resume still open) | Synology product page |
| 117 | sshj needs BouncyCastle/EdDSA | **Corrected**: dependencies made optional/removed | sshj README release notes |
| 120 | smbj licence | Verified Apache-2.0 (header file) | smbj LICENSE_HEADER |
| 121 | libnfs licence | Verified LGPL-2.1-or-later + BSD parts (other two tags open) | libnfs COPYING |
| 122 | rsync is GPLv3 | Verified | rsync COPYING |
| 123 | curl licence | Verified curl (MIT-style) licence | curl COPYING |
| 124 | Synology DS handles eMule | Verified (AICH still open) | Synology product page |
| 127 | Synology DS handles NZB; SABnzbd is a Usenet downloader | Verified | Synology page; SABnzbd API docs |
| 130 | par2cmdline is GPL | Verified GPL-2.0 (unrar terms open) | par2cmdline COPYING |
| 140 | tor-android licence | Verified BSD 3-clause wrapper (Tor-over-BitTorrent advice open) | tor-android LICENSE |
| 150 | rclone MIT; embeddable | Verified MIT; librclone and gomobile binding exist (third-party Android front-ends open) | rclone COPYING, librclone README |
| 151 | JGit 6+ needs Java 11 | Verified | JGit README |
| 157 | LocalSend protocol | Verified: spec read | localsend/protocol README |
| 161 | Android aria2 wrapper exists | Verified: Aria2App (GPL-3.0) | Aria2App repo |
| 169 | Dropbox SDK licence | Verified MIT; Android 8+ (endpoints still unread) | dropbox-sdk-java |
| 170 | MEGA SDK licence | Verified BSD 2-clause; SWIG Java bindings (cipher details open) | meganz/sdk |
| 173 | pCloud SDK licence | Verified Apache-2.0 | pcloud-sdk-java LICENSE |
| 183 | TorBox API | Verified from OpenAPI JSON | api.torbox.app/openapi.json |
| 189 | Synology DS protocol list | Verified (remote API details open) | Synology product page |
| 191 | Deluge web API | Partly verified: `/json`, JSON-RPC v1 (login flow not on the page) | Deluge docs |
| 193 | SABnzbd remote | Verified | SABnzbd API docs |
| 194 | AppAuth-Android | Verified to exist, Apache-2.0 | AppAuth-Android LICENSE |

Outside the ID rows, also cleared: libtorrent BSD (finding 1, section 7), Deluge plugin names (client table), curl and rclone licences (section 7).

**Still open (about 42 rows):** 7, 20, 27, 31, 43, 55, 61, 75, 78, 80, 99, 102, 103, 105, 107, 119, 129, 131, 136, 142, 144–149, 153–156, 159, 160, 164, 166, 167, 171, 172, 174, 185, 192, 198, 199, and the leftover tags in 57, 115, 121, 124, 130, 140, 150, 169, 170, 189, 191.

---

## 8. Remediation orders

### team3

1. Apply corrections 1–11 from section 3.
2. Add product sections, each from a primary source: Xunlei/Thunder (offline download, P2SP, high-speed channel, remote download, thunder links, mobile app), Synology Download Station, Internet Download Accelerator/Download Master, BitComet HTTP side, Mipony. Start from rows 1–14 of section 4.
3. FDM 6: obtain the settings list from the installed application (screens of every preferences page) or from the vendor's support site. A features-page summary is not a settings catalogue. Until then mark the FDM section "incomplete" in its heading.
4. Folx: recover the nine hidden comparison rows (expand the table in a browser).
5. Merge section 4 rows 15–26 into the JDownloader, pyLoad and XDM catalogues and replace "names-only" with behaviour read from the files.
6. Re-tag every row that carries a bracketed caveat as "partial" and restate the confirmed count.
7. Keep section 4 of the report (Android porting) out of the feature baseline; hand it to team7 as input.

### team5

1. Apply corrections 12–19 from section 3 and replace row 203 with the board's licence table.
2. Apply the 29 resolutions in section 7; remove the cleared tags.
3. Close or strike every still-open row. Rows with source "none" (99, 142, 144, 145, 146, 154, 155, 159, 172, 185, 189) must each get a primary source or be deleted. No row enters the baseline while tagged.
4. Redo rows 169–172, 185 and 192 from primary documentation: Dropbox HTTP reference (open in a real browser), MEGA developer documentation, MediaFire developer portal, one seedbox provider's docs, AirDC++ Web API reference.
5. Settle row 16 (BEP 17) and the "WebTorrent on by default" claim from libtorrent's own ChangeLog, not a release mirror.
6. Add Gopeed's Go ed2k engine and the Aria2 Next fork to the engine short-list, with licences.
7. Confirm libtorrent4j's 16 KB page-size status and the libtorrent version each wrapper tracks (open question 3 in the report); this decides the engine.
8. Renumber the IDs in order.

### team6

1. Apply corrections 20–25 from section 3.
2. Research the items in the report's own open question 11: e-book downloaders (start from FanFicFare, row 51), WARC and MHTML on Android, DLNA/UPnP libraries, PGP verification libraries and which managers verify signatures, 4K Video Downloader Android feature list, HTTrack Android.
3. Section 3C: replace every 1DM and ADM statement sourced from a directory listing with a citation to teams 2 and 4, or re-source it.
4. State the FFmpeg supply decision inputs correctly: youtubedl-android's FFmpeg is GPL-3.0; an LGPL build means no x264/x265 and dynamic linking.
5. Resolve the SponsorBlock data licence from the project's own licence page and record whether commercial use is allowed.
6. Confirm release years for Seal, youtubedl-android and NewPipe Extractor tags.

### All three teams

1. Use one licence vocabulary (SPDX identifiers, with "or-later" stated only when read).
2. Where one team confirmed a fact another team tagged unverified, cross-cite instead of leaving the tag.
3. No row may be rated High or "confirmed" on the strength of AlternativeTo, a Softpedia review or Wikipedia alone; those are Medium.
