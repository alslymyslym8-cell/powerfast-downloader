# Application Dossier — qBittorrent (desktop BitTorrent client with WebUI)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, every template part present |
| Owner role | Audit team C (Phase 2 fast track); product of the Torrent and P2P category (registry UA-3 / Team D). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-02 / N-10 applied in the D-090 correction round by VR-C2 (see correction log); awaits re-check by a reviewer other than VR-C2 |
| Application ID | DSK-029 |
| Inputs used | `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` W1-0065; `Tier1_List_for_Sponsor.md` row 19; `/home/claude/research/team5_protocols.md` §2, §2.6 client table, §4.3 row 187, §5, §9 (S8–S11); `/home/claude/research/board_B_review.md` (rows 8–10, 13; licence table; added rows 27–30); `/home/claude/out/baseline_master.csv` (97 rows with qBittorrent in `found_in`; 2 more mention it in text only); `09_SYSTEM_ARCHITECTURE/ADR/ADR-007`, `ADR-013` (names only, for §24 consistency); ten WebFetch calls on 2026-11-18, one of which failed (Q1–Q8 below); **D-090 correction round:** read-only `git clone`s in `/home/claude/clones/` — `qbittorrent/qBittorrent` at d9aae7f (2026-11-17), its wiki `qBittorrent.wiki` at 52a1881 (2026-11-18), and the website source `qBittorrent-website` at bd20fae (2026-11-14, shallow) |
| Limits | qBittorrent was not installed, built or run; no screenshots were read. **D-090:** the first draft read documentation and one source file through WebFetch (a summarising helper; Q2 and Q3 only in their first 100,000 characters). In the correction round every cited repository file or page source was re-read verbatim from the clones: Q1 `Explanation-of-Options-in-qBittorrent.mediawiki`, Q3 `WebUI-API-(qBittorrent-5.0).md` (in full), Q5 `Home.md`, Q2 `src/news.md` and `src/old_news.md` (in full), Q6 `src/download.liquid` and `src/versions.json`, Q4 `src/gui/advancedsettings.cpp`, Q8 `COPYING`; plus, for defaults only, `src/base/preferences.cpp` and `src/base/bittorrent/sessionimpl.cpp` (named lines). Q7 (Wikipedia, D) was not re-read. The rendered pages may differ from their source files in layout only. The options wiki (Q1) was last edited 3 Sep 2026 and lags the source (conflict CQ-3). No performance figure was measured. SRC / EV IDs not assigned; local labels Q1–Q11 with registered SRC IDs where they exist |

**ملخص عربي.** ملف تدقيق كامل لـ qBittorrent، أشهر عميل BitTorrent مفتوح المصدر لسطح المكتب (ويندوز 10+، ماك 13+، لينكس، FreeBSD، ونسخة بلا واجهة qbittorrent-nox مع واجهة ويب). الإصدار الحالي 5.3.0 (19 أكتوبر 2026) على محرّك libtorrent 2.1.2 (أو 1.2.20)، وماك ما يزال على 5.2.3. قرأنا شرح الخيارات في الويكي، وأخبار الإصدارات 5.0–5.3، وتوثيق واجهة برمجة الويب WebUI API، وملف الشيفرة الذي يعرّف كل الإعدادات المتقدمة (91 سطراً بعد إعادة القراءة الحرفية: 34 + 57)، وصفحة التحميل وملف الترخيص. الترخيص: الشيفرة GPLv2 أو أحدث، والملفات التنفيذية GPLv3 أو أحدث، مع استثناء OpenSSL — مرجع تصميم فقط وليس مكوّناً. من 97 سطراً في القائمة الرئيسية تذكر qBittorrent: أكدنا 91، و6 جزئية (بعد التصحيح وفق D-090: القراءة الحرفية الكاملة لأخبار الإصدارات وتوثيق الواجهة أكّدت التورنتات الخاصة واختراق NAT، وجعلت تبادل المتتبعات وIPv6 جزئية). لا يحتوي qBittorrent على ميزات تحايل في ما قرأناه. نقترح 15 سطراً جديداً، أهمها: إعادة الإعلان للمتتبعات عند تغيّر عنوان IP أو المنفذ (مهم للهاتف الذي ينتقل بين الشبكات)، وحدود حماية من ملفات تورنت مشوّهة، وخيارات تحصين واجهة الويب (CSRF، حظر بعد فشل الدخول، مفتاح API).

Application ID: DSK-029 · Team: C (Phase 2 audit team; registry UA-3) · Lead Analyst: C-T1 (overnight fast-track agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2C (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| qBittorrent wiki (options, WebUI API, index), qbittorrent.org news and download page, repository COPYING | A (D-079 (4): project documentation, release notes, licence statement) |
| qBittorrent source files read directly from a read-only clone (`src/gui/advancedsettings.cpp`; for defaults `src/base/preferences.cpp`, `src/base/bittorrent/sessionimpl.cpp`) | C (D-079 (1), D-090: verbatim read, not run) |
| Wikipedia | D |
| GitHub star counts | E (popularity only) |
| Row not found in any source read | F (UNKNOWN), or D where only Wikipedia states it |

## Sources

| Label | Source | Version covered | Access date | Proposed SRC ID |
|---|---|---|---|---|
| Q1 | Options wiki page — re-read verbatim from the wiki clone, `Explanation-of-Options-in-qBittorrent.mediawiki` (last commit 52568c0, 2026-09-04 +0800) | no single version named | 2026-11-18 | SRC-00395 |
| Q2 | qbittorrent.org news — re-read verbatim in full from the website source, `src/news.md` (90 entries, last change b1aecf3 2026-10-20) and `src/old_news.md` (older history back to v1.5.5) | full history; first draft covered 4.5.0 … 5.3.0 only | 2026-11-18 | SRC-00661 |
| Q3 | WebUI API page — re-read verbatim in full from the wiki clone, `WebUI-API-(qBittorrent-5.0).md` (3,292 lines, 94 method headings). Note: edited 2026-11-17 / 18 after the first read (ToC link, SID-cookie wording `QBT_SID_<port>`, delete-torrents example; commits f150d41, 62e1885, 3c09a9b, 52a1881) — no feature claim here depends on those edits | API for 5.0+ | 2026-11-18 | SRC-00396 |
| Q4 | `src/gui/advancedsettings.cpp` — re-read verbatim from the clone (1,122 lines; last changed d049bdb 2026-11-09 "Add control for setting 'maximum directory depth' when loading torrents") | master d9aae7f | 2026-11-18 | not registered |
| Q5 | Wiki index — `Home.md` in the wiki clone | wiki 52a1881 | 2026-11-18 | not registered |
| Q6 | qbittorrent.org download page — `src/download.liquid` and `src/versions.json` in the website source (last change 68d7396, 2026-11-14) | 5.3.0 (macOS 5.2.3) | 2026-11-18 | not registered |
| Q7 | https://en.wikipedia.org/wiki/QBittorrent | — | 2026-11-18 | SRC-00239 |
| Q8 | `COPYING` — re-read verbatim from the clone (there is no `COPYING.md`; `COPYING.GPLv2` and `COPYING.GPLv3` hold the licence texts) | master d9aae7f | 2026-11-18 | not registered |
| Q9 | `/home/claude/research/team5_protocols.md` (S8–S11 = Q7, Q1, Q2, Q3) | as of team5 | 2026-11-18 | — |
| Q10 | `/home/claude/research/board_B_review.md` | — | 2026-11-18 | SRC-00027 |
| Q11 | `/home/claude/out/baseline_master.csv`; `Wave1_Discovery_Records.csv` W1-0065 | — | 2026-11-18 | SRC-00066; project file |

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: transfer-list behaviours (alternating rows, double-click action), status-bar free space (5.2), filters incl. tracker status (5.2) and "Force start" in filter menus (5.3), speed graphs, tray; no screenshot or main-window layout read | A, C | Q1; Q2; Q4 |
| 2 | Every settings screen and submenu | PARTIAL: Options tabs Behavior, Downloads, Connection, Speed, BitTorrent, Web UI (links only), Advanced read from Q1; the RSS tab is not on Q1; Q3 preference keys fill RSS, WebUI, dynamic DNS and scheduler gaps; dialog layout NOT read | A | Q1; Q3 |
| 3 | Advanced and expert settings | INSPECTED (corrected in the D-090 round): every row of the `AdvSettingsRows` enum (Q4 lines 63–199) and its `addRow` label read verbatim from the clone — **34** rows in the qBittorrent section and **57** in the libtorrent section (the first draft counted 51 and listed 54; the 3 rows missing from its inventory are now listed), with platform and libtorrent-version conditions; value ranges read for the rows cited; defaults from Q1 (50 options carry a default) and, for four security rows, from source | C | Q4; Q1 |
| 4 | Hidden, contextual, long-press actions | PARTIAL: torrent actions known from the API (force start, sequential, first / last piece, super seeding, auto TMM, rename file / folder, set location, category, tags, reannounce, recheck); the GUI context-menu list itself NOT read | A | Q3; Q2 |
| 5 | Task details and context menus | PARTIAL: torrent detail data from the API (generic properties, trackers, web seeds, contents, piece states and hashes, peers); the GUI properties tabs NOT read | A | Q3 |
| 6 | Queue management and scheduling | INSPECTED: queueing with maximum active downloads / uploads / torrents, slow-torrent exclusion with thresholds, alternative speed limits with a from–to time and day scheduler, share-ratio and seeding-time limits with actions, per-category limits | A | Q1; Q3; Q2 |
| 7 | Browser integrations and extensions | PARTIAL: `.torrent` and magnet association; the WebUI is a browser remote; no official browser extension in the sources read (absence not proven) | A | Q1; Q3 |
| 8 | Protocols and file formats | PARTIAL: DHT, PeX, LSD, µTP mixed mode, encryption, UPnP / NAT-PMP, web seeds, SSL torrents, I2P (experimental), WebTorrent STUN, RSS, search plugins; on the full verbatim reads also private torrents (API `isPrivate`, 5.0.0), NAT hole punching (5.0.0 peer flag), hybrid torrents (4.5.0) and IPv6 peers (fixes); tracker exchange only in v2.8-era notes; UDP trackers not stated | A, C | Q1–Q4 |
| 9 | Import and export | PARTIAL: watched folders, copy of `.torrent` files (all / finished), cookies API, tracker list from URL, IP-filter files; settings export / import NOT INVESTIGATED | A | Q1; Q2; Q3 |
| 10 | Notifications and background behavior | INSPECTED: desktop notifications (all, added torrents, timeout on D-Bus builds), e-mail on completion (SMTP, SSL, auth, test mail, several recipients), external program on completion, prevent sleep, tray, start minimised, session start paused, shutdown timeout | A, C | Q1; Q2; Q4 |
| 11 | Error handling and recovery | PARTIAL: recheck on completion, resume-data save interval and storage type, tracker-error filter, session shutdown timeout, `.torrent` size and bdecode limits; the wiki page on I/O errors and crashes NOT read | A, C | Q1; Q2; Q4; Q5 |
| 12 | Advanced configuration | INSPECTED: 91 Advanced rows (line 3) plus about 150 WebAPI preference keys (Q3, read in full) | C, A | Q4; Q3 |
| 13 | Accessibility and customization | PARTIAL: language (about 70 per Q7, D), custom UI themes (wiki pages named), WebUI dark theme (5.0), icons in menus, alternative WebUI; accessibility (screen reader, keyboard) NOT INVESTIGATED | A, C, D | Q5; Q2; Q4; Q7 |
| 14 | Developer APIs and integrations | PARTIAL: WebUI API v2 read in full (correction round): groups Authentication, Application, Log, Sync, Transfer info, Torrent management, RSS (experimental; 12 methods incl. auto-downloading rules), Search (10 methods incl. plugin install / enable / update); API key (5.2), cookie API; parameters of each method not analysed one by one | A | Q3; Q2 |
| 15 | Release-note-only features | PARTIAL: 5.0–5.3 notes read closely (features found only there: STUN, I2P PeX, IP-range ban, match-all share limits, multiple mail recipients, RSS clone rule, NAT hole-punching peer flag, privateness display, security fixes); 4.x and older notes read in full by keyword search only | A | Q2 |
| 16 | Documentation, source code or testing discoveries | PARTIAL: one source file read; it shows rows absent from the wiki (resume-data storage type, content-removing mode, RAM limit, `.torrent` size limit, instance name, bdecode limits, DHT bootstrap nodes, outgoing connections per second, I2P tunnel settings); no testing | C | Q4 |
| 17 | Release history | PARTIAL: `news.md` has 90 entries (35 of them v4.5.0, 27 Nov 2022 → v5.3.0, 19 Oct 2026); `old_news.md` continues back to v1.5.5; headings listed, contents analysed only for 5.x | A | Q2 |
| 18 | Developer documentation | PARTIAL: wiki index lists Development (coding style, contributing, writing search plugins, debugging WebUI) and Compilation guides; none read beyond titles | A | Q5 |

## Screen and setting inventory

No screen was seen. Items come from the options wiki, the WebAPI preference keys and the source.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Main window — transfer list | main window | Alternating row colours; action on double click; filters sidebar (status, categories, tags, trackers, tracker status 5.2, tracker errors 5.0); "Force start torrents" in filter menus (5.3); status bar with free disk space (5.2); speed graphs | PARTIAL | A, C | Q1; Q2; Q4 |
| Add torrent dialog | adding a torrent | Show content and options; bring to front; do not start automatically; attach to main window (not macOS); free disk space (5.3 WebUI); skip dialog (5.3 WebUI) | PARTIAL | A, C | Q1; Q2; Q4 |
| Options → Behavior | Tools → Options | Language; alternating row colours; action on double click; start on Windows start-up; splash screen; start minimised; exit confirmation; notification-area icon, minimise / close to tray; file association for `.torrent` and magnet; check for updates; power management (prevent sleep) | PARTIAL (layout unread) | A | Q1 |
| Options → Downloads | Tools → Options | Show content dialog; do not start automatically; save path; append label to save path; pre-allocate; keep incomplete in (temp folder); append `.!qb`; automatically add torrent from (watched folders); copy `.torrent` files (all / finished); e-mail on completion (from, to, SMTP, SSL, auth, test); run external program on completion | PARTIAL | A | Q1; Q3 |
| Options → Connection | Tools → Options | Listening port; UPnP / NAT-PMP; random port on start; global and per-torrent connections; global and per-torrent upload slots; proxy server (type, host, port, auth, peers, torrents only); IP filtering (file, trackers, banned IPs) | PARTIAL | A | Q1; Q3 |
| Options → Speed | Tools → Options | Global rate limits; alternative limits; scheduler from / to and days; rate limits on µTP, overhead, LAN peers | PARTIAL | A | Q1; Q3 |
| Options → BitTorrent | Tools → Options | DHT, PeX, LSD, anonymous mode, encryption; torrent queuing with slow-torrent rules; share-ratio and seeding-time limits with action; automatically add trackers | PARTIAL | A | Q1; Q3 |
| Options → RSS | Tools → Options | Refresh interval, max articles per feed, processing on, auto-downloading on, repack / proper episodes, smart episode filters | PARTIAL (keys only; not on Q1) | A | Q3 |
| Options → Web UI | Tools → Options | Address, port, UPnP, username, password, CSRF protection, clickjacking protection, secure cookie, max auth failures, ban duration, session timeout, host-header validation, domain list, custom HTTP headers, HTTPS cert / key, bypass local auth, subnet whitelist, alternative WebUI path; dynamic DNS (service, domain, user, password) | PARTIAL (keys only) | A | Q3 |
| Options → Advanced → qBittorrent section | Tools → Options → Advanced | 34 rows (Q4): resume data storage type; torrent content removing mode; RAM usage limit (libtorrent 2, not Linux / macOS); process memory priority (Windows); network interface; bind IP; save resume data interval; save statistics interval; `.torrent` file size limit; confirm recheck; recheck on completion; application instance name; refresh interval; resolve peer host names / countries; notifications and timeout; confirm tag / tracker removal; reannounce when IP or port changed; tracker favicon; save-path history length; speed graphs; icons in menus; attach add dialog; embedded tracker, port, port forwarding; Mark-of-the-Web / quarantine; ignore SSL errors; Python executable path; start session paused; session shutdown timeout | INSPECTED | C | Q4 |
| Options → Advanced → libtorrent section | same | 57 rows (Q4, verbatim enum count; first draft said 51): bdecode depth and token limits; **"Maximum directory depth when loading torrents"** (libtorrent ≥ 2.1.0; range 0 … max int; default 100 per `preferences.cpp` line 364; added by commit d049bdb, 9 Nov 2026); async I/O and hashing threads; file pool size; checking memory; disk cache and expiry (lt 1); disk queue size; disk IO type, read mode, write mode; coalesce reads & writes (lt 1); piece extent affinity; upload piece suggestions; send buffer watermarks; outgoing connections per second; outgoing connections when seeding; socket buffer sizes and backlog; outgoing port range; UPnP lease; DSCP; µTP-TCP mixed mode; resolver cache expiry; IDN; multiple connections from same IP / Peer ID; validate HTTPS tracker certificates; SSRF mitigation; no privileged peer ports; upload slots behaviour; choking algorithm; announce to all trackers / tiers; IP and port reported to trackers; max concurrent HTTP announces; stop-tracker timeout; peer turnover (3 rows); max outstanding requests to / from a peer; DHT bootstrap nodes; WebTorrent STUN server; I2P inbound / outbound quantity (1–16) and length (0–7); **"I2P inbound length variance"** and **"I2P outbound length variance"** (−7 … 7; libtorrent ≥ 2.0.12 with I2P; added by commit 0681c95, 14 Sep 2026) | INSPECTED | C | Q4 |
| Torrent context menu | right-click on a torrent | Known only as API operations: pause / resume, delete (with or without data), recheck, reannounce, force start, sequential, first / last piece, super seeding, auto TMM, set location / name / category, tags, limits, share limits | PARTIAL | A | Q3 |
| Torrent properties | lower panel | General properties, trackers, web seeds (5.1 management), content with file priorities, rename, pieces, peers (add, ban) | PARTIAL | A | Q3; Q2 |
| RSS reader and auto-downloader | RSS tab | Feeds and folders; rules with smart episode filter; per-feed refresh interval (5.2); clone rule (5.3) | PARTIAL | A | Q3; Q2 |
| Search tab | Search tab (needs Python) | Python search plugins; install / enable / update; concurrent searches (5.0 WebUI); SOCKS4 for search (5.2); download `.torrent` via plugin | PARTIAL | A, C | Q3; Q2; Q4 |
| Torrent creator | Tools / toolbar (5.2) | Larger piece sizes (5.0); ignore dotfiles (5.3); WebAPI creator (5.0) | PARTIAL | A | Q2 |
| Statistics / speed graphs | View | Speed graphs; statistics save interval | PARTIAL | C | Q4 |
| Execution log | View → Log | Main log and peer log (API `log/main`, `log/peers`) | PARTIAL | A | Q3 |
| WebUI (browser) | http(s)://host:port | Same functions remotely; dark theme (5.0); new add-torrent experience (5.2); select all / invert (5.3); alternative WebUI | PARTIAL | A | Q2; Q3 |
| qbittorrent-nox (headless) | Linux without X server | WebUI-only operation (wiki titles) | NOT INVESTIGATED (titles only) | — | Q5 |

## Sections

### 1. Application identity and developer

qBittorrent, an open-source BitTorrent client written in C++ with Qt and the libtorrent-rasterbar library; the optional search engine is Python (Q7, D). Original author Christophe Dumez; developers listed include sledgehammer999, Chocobo1, glassez (Q7, D). First release 16 May 2006 (Q7, D). Project site qbittorrent.org; repository github.com/qbittorrent/qBittorrent. The registry's developer field reads UNKNOWN (Q11). Popularity (E): 41,718 GitHub stars, last push 2026-11-16 (Q11). No official Android app; remote apps and alternative WebUIs are separate records (e.g. ADJ-167 qui).

### 2. Supported platforms

| Platform | Evidence | Class |
|---|---|---|
| Windows 10 or later, 64-bit installers; libtorrent 2.1.x or "lt12" (1.2.x) builds | Download page; 5.0.0 notes dropped pre-10 and 32-bit Windows | A (Q6, Q2) |
| macOS 13 or later | Still on 5.2.3 (libtorrent 1.2.x or "lt20" 2.0.x); "barely supported" for lack of macOS developers | A (Q6) |
| Linux | AppImage (built on Ubuntu 22.04) and packages for Alt, Arch, blackPanther, Debian, Docker, Fedora, Flatpak, Gentoo, Mageia, openSUSE, Pardus, Slackware, Ubuntu PPA | A (Q6) |
| FreeBSD, Haiku, eComStation (OS/2) | `pkg install qbittorrent`; HaikuDepot; netlabs.org page | A (Q6) |
| Headless server | qbittorrent-nox with WebUI; Docker; Raspberry Pi guides | A (Q5, titles) |
| Android | None (desktop and server only) | — |

### 3. Current version and research date

**5.3.0**, 19 Oct 2026 (news: "Mon Oct 19th 2026"), with libtorrent 2.1.2 (default) or 1.2.20, Qt 6.11.2, Boost 1.86 / 1.92 (Q2, Q6). macOS stays at 5.2.3 (Q6). The 5.3.0 notes warn that heavy seeders may see slower reads with the libtorrent 2.1.x default and should consider the 1.2.x build (Q2). Research date 2026-11-18.

### 4. Official documentation and sources

Wiki with 73 pages: installing, FAQ, options (current and deprecated), anonymous mode, binding a VPN, portable mode, using qBittorrent as a tracker, themes, translation, WebUI API (5.0, 4.1, older), WebUI authentication (password and API key), reverse-proxy and HTTPS guides, search-plugin writing, compilation guides (Q5). News page with full release notes (Q2). Download page with SHA-256 checksums and PGP signatures (Q6). COPYING licence statement (Q8).

### 5. Complete feature inventory

All 97 master rows with qBittorrent in `found_in` (Q11), checked against Q1–Q4 (and Q7 where only Wikipedia speaks). Result after the D-090 correction round (full verbatim reads of Q1–Q4): **91 CONFIRMED**, **6 PARTIAL**, **0 not confirmed**. The first draft had 86 / 7 / 4: A-0300 private torrents and A-0330 IPv6 rested on Wikipedia only, A-0311 tracker exchange and A-0312 NAT hole punching were found nowhere, A-0239, A-0299 and A-0324 were PARTIAL — all because Q2 and Q3 had been read only in part through a summariser. Two rows mention qBittorrent only in text: C-0278 (a user request, "+111", not a qBittorrent feature) and A-0488 (tTorrent / BiglyBT). CONFIRMED means "Officially documented, not independently verified". EV IDs not assigned.

| Feature ID | Feature (master) | Tier | Android feasibility | Result in this audit | Class | Evidence |
|---|---|---|---|---|---|---|
| A-0085 | Pre-allocation ("create empty file") | T0 | high | CONFIRMED | A | Q1 Downloads "Pre-allocate disk space for all files"; Q3 `preallocate_all` |
| A-0121 | Speed schedule by weekday and time | T2 | high | CONFIRMED | A | Q3 `scheduler_enabled`, `schedule_from_hour/min`, `schedule_to_hour/min`, `scheduler_days`; `alt_dl_limit`, `alt_up_limit` |
| A-0239 | SOCKS4 / SOCKS4a proxy | T2 | high | CONFIRMED | A | Q3 `proxy_type` value `5` "SOCKS4 proxy without authentication" (API lines 462–471); Q2 5.2.0 "SEARCH: Add SOCKS4/SOCKS4a proxy support to search engine" |
| A-0293 | Add .torrent file / URL | T0 | high | CONFIRMED | A | Q3 torrent management "add new torrent" |
| A-0294 | Magnet links with metadata download | T0 | high | CONFIRMED | A | Q1 Behavior "Use qBittorrent for magnet links"; Q3 add new torrent |
| A-0306 | Mainline DHT (BEP 5) | T0 | high | CONFIRMED | A | Q1 BitTorrent "Enable DHT"; Q3 `dht`; Q4 "DHT bootstrap nodes" |
| A-0310 | Local Peer Discovery (LSD) | T0 | medium | CONFIRMED | A | Q1 "Enable Local Peer Discovery"; Q3 `lsd` |
| A-0316 | Default / auto-added tracker list | T0 | high | CONFIRMED | A | Q3 `add_trackers_enabled`, `add_trackers` |
| A-0322 | Manual announce | T0 | high | CONFIRMED | A | Q3 "reannounce torrents" |
| A-0326 | uTP and transport preference | T0 | high | CONFIRMED | A | Q1 "µTP-TCP mixed mode algorithm"; Q3 `bittorrent_protocol`, `utp_tcp_mixed_mode` |
| A-0327 | Protocol encryption (MSE/PE) | T0 | high | CONFIRMED | A | Q3 `encryption`; Q7 "Encrypted connections" |
| A-0328 | UPnP / NAT-PMP / PCP port mapping | T0 | medium | CONFIRMED | A | Q1 "Use UPnP/NAT-PMP port forwarding from my router", "UPnP lease duration"; Q3 `upnp`, `upnp_lease_duration` |
| A-0329 | Listening port control | T0 | high | CONFIRMED | A | Q1 "Port used for incoming connections", "Use different port on each startup", "Outgoing ports"; Q3 `listen_port`, `random_port`, `outgoing_ports_min/max` |
| A-0334 | Anonymous mode | T0 | high | CONFIRMED | A | Q1 "Enable anonymous mode"; Q3 `anonymous_mode` |
| A-0338 | Connection and slot limits | T0 | high | CONFIRMED | A | Q1 Connection Limits (global / per torrent connections and upload slots), "Allow multiple connections from the same IP address", peer turnover |
| A-0343 | File and folder selection | T0 | high | CONFIRMED | A | Q3 "Get torrent contents", "set file priority" |
| A-0347 | Sequential download | T0 | high | CONFIRMED | A | Q3 "toggle sequential download"; Q7 sequential downloading |
| A-0352 | Force check (recheck) | T0 | high | CONFIRMED | A | Q3 "recheck torrents"; Q1 "Confirm torrent recheck" |
| A-0363 | Watched folders | T0 | medium | CONFIRMED | A | Q1 "Automatically add torrent from"; Q3 `scan_dirs`; Q2 5.0.0 seeding limits for watched folders |
| A-0370 | Torrent queueing | T0 | high | CONFIRMED | A | Q1 Torrent Queuing; Q3 `queueing_enabled`, `max_active_downloads/torrents/uploads`, `dont_count_slow_torrents` and thresholds |
| A-0374 | Global upload / download limits | T0 | high | CONFIRMED | A | Q1 Global Rate Limits; Q3 `dl_limit`, `up_limit` |
| A-0381 | Share-ratio limit | T0 | high | CONFIRMED | A | Q3 `max_ratio_enabled`, `max_ratio`, `max_ratio_act`, "set torrent share limit"; Q2 5.2.0 per-category share limits |
| A-0382 | Seeding time limit and limit actions | T0 | high | CONFIRMED | A | Q3 `max_seeding_time_enabled`, `max_seeding_time`, `max_ratio_act`; Q2 5.0.0 per-torrent share-limit action override; 5.3.0 "match all share limits" |
| A-0395 | File-type and magnet association switches | T0 | high | CONFIRMED | A | Q1 "Use qBittorrent for .torrent files", "Use qBittorrent for magnet links" |
| A-0299 | BitTorrent v2 and hybrid torrents (BEP 52) | T1 | high | CONFIRMED | A | Q2 5.0.0 WebUI columns "Info Hash v1", "Info Hash v2"; Q2 4.5.0 "BUGFIX: Store hybrid torrents using `torrent ID` as basename" (news.md line 2113) |
| A-0300 | Private torrents (BEP 27) | T1 | high | CONFIRMED | A | Q3 `isPrivate` "True if torrent is from a private tracker (added in 5.0.0)" (API line 1258); Q2 5.0.0 "Add ability to display torrent "privateness" in UI", WebAPI "private" flag and filter; old notes: PEX / DHT / LSD shown disabled on private torrents (old_news.md line 919) |
| A-0302 | Web seeding (BEP 19 / BEP 17) | T1 | high | CONFIRMED | A | Q2 5.1.0 "Support managing web seeds", "WebAPI for managing torrent webseeds"; Q3 "web seeds" |
| A-0303 | WebTorrent (WebRTC peers) | T1 | medium | CONFIRMED | C | Q4 "STUN server for WebTorrent NAT traversal" (libtorrent 2.0.10+); Q2 5.3.0 "Expose libtorrent setting for WebTorrent STUN server" |
| A-0309 | Peer Exchange (PEX) toggle | T1 | high | CONFIRMED | A | Q1 "Enable Peer Exchange (PeX)"; Q3 `pex` |
| A-0314 | Multi-tracker tiers and UDP trackers | T1 | high | PARTIAL | A | Q1 "Always announce to all trackers in a tier", "Always announce to all tiers"; UDP announce / scrape not stated |
| A-0315 | Edit trackers per torrent | T1 | high | CONFIRMED | A | Q3 "Edit trackers", "Remove trackers", "Add trackers to torrent" |
| A-0317 | Fetch tracker list from URL / subscription | T1 | high | CONFIRMED | A | Q2 5.1.0 "Support fetching tracker list from URL" |
| A-0318 | Always contact all trackers | T1 | high | CONFIRMED | A | Q1 "Always announce to all trackers in a tier"; Q3 `announce_to_all_trackers` |
| A-0320 | Tracker timing options | T1 | high | CONFIRMED | A | Q1 "Max concurrent HTTP announces", "Stop tracker timeout"; Q3 `stop_tracker_timeout` |
| A-0321 | Report external IP to trackers | T1 | high | CONFIRMED | A | Q1 "IP Address to report to trackers"; Q4 also "Port reported to trackers"; Q3 `announce_ip` |
| A-0331 | Proxy for peers and trackers | T1 | high | CONFIRMED | A | Q3 `proxy_peer_connections`, `proxy_torrents_only`, `proxy_type` |
| A-0335 | IP filter / blocklists | T1 | high | CONFIRMED | A | Q1 IP filtering; Q3 `ip_filter_enabled`, `ip_filter_path`, `ip_filter_trackers`; Q7 eMule .dat / PeerGuardian formats (D) |
| A-0341 | QoS / ToS / DSCP marking | T1 | medium | CONFIRMED | C | Q4 "Differentiated Services Code Point (DSCP) for connections to peers"; Q1 "Type of service (ToS)" |
| A-0345 | File and folder priorities | T1 | high | CONFIRMED | A | Q3 "set file priority" |
| A-0348 | First and last piece priority | T1 | high | CONFIRMED | A | Q3 "set first/last piece priority" |
| A-0350 | Rename files inside a torrent | T1 | high | CONFIRMED | A | Q3 "Rename file", "Rename folder" |
| A-0353 | Verification options | T1 | high | PARTIAL | A | Q1 "Recheck torrents on completion"; "queued checking" not read |
| A-0354 | Fast resume data | T1 | high | CONFIRMED | A | Q1 "Save resume data interval"; Q4 "Resume data storage type" |
| A-0355 | Disk pre-allocation for torrents | T1 | high | CONFIRMED | A | Q1 "Pre-allocate disk space for all files" |
| A-0356 | Incomplete-download handling | T1 | high | CONFIRMED | A | Q1 "Keep incomplete torrents in", "Append .!qb extension to incomplete files"; Q3 `temp_path`, `incomplete_files_ext` |
| A-0357 | Move on completion / move storage | T1 | high | CONFIRMED | A | Q3 "Set torrent location"; Q1 incomplete folder then save path |
| A-0360 | Categories with save paths | T1 | high | CONFIRMED | A | Q3 categories API; Q2 5.0.0 / 5.2.0 subcategories, 5.2.0 per-category share limits; Q1 "Append the label of the torrent to the save path" |
| A-0361 | Tags / labels | T1 | high | CONFIRMED | A | Q3 "Add, remove, get, create, and delete tags" |
| A-0364 | Add-torrent dialog options | T1 | high | CONFIRMED | A | Q1 "Display the torrent content and some options", "Do not start the download automatically" |
| A-0365 | .torrent file archiving | T1 | high | CONFIRMED | A | Q1 "Copy .torrent files to", "Copy .torrent files for finished downloads to"; Q3 `export_dir`, `export_dir_fin` |
| A-0366 | Safe torrent removal | T1 | high | CONFIRMED | C | Q3 "delete torrents"; Q4 "Torrent content removing mode" |
| A-0377 | Granular limits (torrent / tag / peer / network) | T1 | high | PARTIAL | A | Q3 per-torrent download / upload limit; per-tag or per-peer limits not read |
| A-0386 | Torrent creation | T1 | high | CONFIRMED | A | Q2 5.0.0 larger piece sizes and torrent-creator WebAPI; 5.2.0 Torrent Creator toolbar button; 5.3.0 "Ignore dotfiles" |
| A-0392 | Torrent statistics and peer views | T1 | high | CONFIRMED | A | Q3 `sync/torrentPeers`, pieces states; Q1 "Resolve peer countries / host names" |
| A-0398 | RSS auto-download (broadcatching) | T1 | medium | CONFIRMED | A | Q3 `rss_*` keys and RSS auto-downloading rules; Q2 5.2.0 per-feed refresh, 5.3.0 "Clone Rule" |
| A-0399 | In-app torrent search | T1 | low | CONFIRMED | A | Q3 Search group (plugins install / enable / update); Q4 "Python executable path"; Q7 Python plugins (D) |
| A-0301 | SSL torrents | T2 | high | CONFIRMED | A | Q2 5.0.0 "WEBAPI: Add support for SSL torrents" |
| A-0304 | I2P torrents | T2 | low | CONFIRMED | C | Q4 I2P inbound / outbound quantity, length and length variance (6 rows); Q2 5.2.0 I2P peers in WebUI, 5.3.0 I2P PeX; Q7 experimental since 4.6.0 (D) |
| A-0311 | Tracker exchange (lt_trackers) | T2 | high | PARTIAL — historical only | A | Q2 old notes v2.7–v2.8: "Tracker exchange extension can be disabled", "Fix tracker exchange advanced setting" (old_news.md lines 1275, 1306); no such row in today's Advanced section (Q4) or options wiki (Q1). Current status UNKNOWN |
| A-0312 | NAT hole punching (BEP 55) | T2 | high | CONFIRMED | A | Q2 5.0.0 "FEATURE: Add a flag in `Peers` tab denoting a connection using NAT hole punching" (news.md line 1259) |
| A-0323 | Tracker status filter | T2 | high | CONFIRMED | A | Q2 5.2.0 "Implement separate (advanced) Tracker status filter"; 5.0.0 tracker-error filter |
| A-0324 | Embedded tracker | T2 | medium | CONFIRMED | A | Q1 "Enable embedded tracker" (default: disabled), "Embedded tracker port" (default: 9000) (wiki lines 133–134); Q4 rows |
| A-0325 | Cookies for tracker / site downloads | T2 | high | CONFIRMED | A | Q2 5.1.0 "Add WebAPI/WebUI for managing cookies"; Q3 `app/cookies`, `setCookies` |
| A-0330 | IPv6 peers, trackers and DHT | T2 | high | PARTIAL | A | Q2 fixes show IPv6 peers and filters: "Fix speed limit not applying to IPv6 peers", "Fix P2P filter parsing for IPv6" (5.3.0), "Fix the issue that IPv6 address can't be banned"; Q1 lists "Listen on IPv6 address" as deprecated (replaced by "Optional IP address to bind to"). IPv6 trackers and DHT not stated |
| A-0332 | Network interface / IP binding (VPN binding) | T2 | medium | CONFIRMED | A | Q1 "Network interface", "Optional IP address to bind to" |
| A-0336 | Peer banning | T2 | high | CONFIRMED | A | Q3 `transfer/banPeers`, `banned_IPs`; Q2 5.3.0 "Allow banning IP range" |
| A-0340 | Tracker / web-seed security options | T2 | high | CONFIRMED | C | Q4 "Validate HTTPS tracker certificates", "Server-side request forgery (SSRF) mitigation", "Disallow connection to peers on privileged ports", "Support internationalized domain name (IDN)" |
| A-0362 | Automatic torrent management | T2 | high | CONFIRMED | A | Q3 `auto_tmm_enabled` and related keys; "Set automatic torrent management" |
| A-0369 | Disk I/O tuning | T2 | medium | CONFIRMED | C | Q4 "Disk IO type", "Disk IO read mode", "Disk IO write mode", "Disk queue size", "Asynchronous I/O threads", "Hashing threads"; Q2 5.3.0 "Pread/pwrite" option |
| A-0371 | Force start | T2 | high | CONFIRMED | A | Q3 "set force start"; Q2 5.3.0 "Force start torrents" in filter menus |
| A-0373 | Pause / resume whole session | T2 | high | CONFIRMED | A | Q2 5.0.0 pause and resume the whole session; 5.3.0 WebUI session pause / resume |
| A-0376 | Alternative limits and bandwidth scheduler | T2 | high | CONFIRMED | A | Q1 "Alternative Global Rate Limits"; Q3 `alt_dl_limit`, `alt_up_limit`, scheduler keys |
| A-0383 | Super-seeding (BEP 16) | T2 | high | CONFIRMED | A | Q3 "set super seeding" |
| A-0385 | Upload slot and choking policy | T2 | high | CONFIRMED | A | Q1 "Upload slots behavior", "Upload choking algorithm"; Q3 `upload_slots_behavior`, `upload_choking_algorithm` |
| A-0393 | Deep swarm diagnostics | T2 | medium | PARTIAL | A | Q3 peers and pieces states; deep diagnostics beyond peers / pieces not read |
| A-0394 | GeoIP peer flags and hostnames | T2 | medium | CONFIRMED | A | Q1 "Resolve peer countries", "Resolve peer host name", "Download tracker's favicon" |
| A-0396 | Power management while torrents are active | T2 | high | CONFIRMED | A | Q1 Behavior "Power Management (prevent sleep while torrents are active)" |
| A-0397 | Process memory priority | T2 | blocked | CONFIRMED | C | Q4 "Process memory priority" (Windows only) |
| A-0487 | Torrent web UI and remote API served by the client | T1 | medium | CONFIRMED | A | Q3 WebUI API v2 (session cookie, named `QBT_SID_<port>` in the wiki since 2026-11-18; `sync/maindata`); Q2 5.2.0 API-key authentication |
| A-0467 | qBittorrent remote (WebAPI v2) | T3 | high | CONFIRMED | A | Q3 method groups auth, app, log, sync, transfer, torrents, RSS, search; Referer / Origin must match Host; Q2 5.2.0 API key |
| B-0007 | .torrent file association | T0 | high | CONFIRMED | A | Q1 "Use qBittorrent for .torrent files" |
| B-0016 | Set as default BitTorrent client | T1 | high | CONFIRMED | A | Q1 file-association switches |
| B-0651 | Open a file or run a program | T2 | medium | CONFIRMED | A | Q1 "Run an external program on torrent completion"; Q3 `autorun_enabled`, `autorun_program` |
| B-0655 | E-mail notification on completion | T2 | medium | CONFIRMED | A | Q1 Email notification upon download completion (SMTP, SSL, auth, test email); Q2 5.3.0 multiple recipients |
| C-0048 | Tags / labels on downloads | T2 | high | CONFIRMED | A | Q3 tags API |
| C-0065 | Configurable double-click action | T2 | medium | CONFIRMED | A | Q1 "Action on double click" |
| C-0230 | Splash screen toggle | T3 | high | CONFIRMED | A | Q1 "Show splash screen on start up" |
| C-0277 | Storage info screen | T1 | high | CONFIRMED | A | Q2 5.2.0 free disk space in the status bar; 5.3.0 free space in the add-torrent window |
| C-0290 | Temporary folder for parts | T1 | high | CONFIRMED | A | Q1 "Keep incomplete torrents in" |
| C-0291 | Incomplete-file suffix | T1 | high | CONFIRMED | A | Q1 "Append .!qb extension to incomplete files" |
| C-0257 | Append label to save path | T3 | high | CONFIRMED | A | Q1 "Append the label of the torrent to the save path" |
| C-0334 | Keep device awake (wake lock / Wi-Fi lock) | T1 | high | CONFIRMED | A | Q1 Power Management |
| C-0332 | Desktop window behaviour toggles | T2 | blocked | CONFIRMED | A | Q1 start minimised, exit confirmation, minimise / close to notification area |
| C-0400 | Mark-of-the-Web / quarantine flag | T2 | blocked | CONFIRMED | C | Q4 "Enable Mark-of-the-Web (MOTW) for downloaded files" (Windows) / "Enable quarantine for downloaded files" (macOS); Q2 5.0.0 |
| C-0413 | Global transfer statistics and charts | T1 | high | CONFIRMED | C | Q4 "Enable speed graphs", "Save statistics interval" |
| C-0441 | Default BT client and association switches | T1 | high | CONFIRMED | A | Q1 file-association switches |
| C-0475 | Periodic update check with change list | T2 | high | CONFIRMED | A | Q1 "Check for program updates"; Q2 5.3.0 FOSSHub update source removed |
**Proposed new rows (features the master lacks; proposed, not added — owner Phase 4 / master-list owner).**

| Proposed ID | Category | Feature | Description | Tier (proposed) | Android feasibility (proposed) | Class | Source |
|---|---|---|---|---|---|---|---|
| P-DSK029-01 | A4 Torrent/P2P | Reannounce when IP or port changes | "Reannounce to all trackers when IP or port changed" — useful on phones that switch between Wi-Fi and mobile data | T2 | high | C | Q4 |
| P-DSK029-02 | A4 Torrent/P2P | Limits against malformed `.torrent` files | ".torrent file size limit", "Bdecode depth limit", "Bdecode token limit" and **"Maximum directory depth when loading torrents"** (libtorrent ≥ 2.1.0, default 100) bound parsing of untrusted metadata and the folder depth a torrent may create | T2 | high (libtorrent settings) | C | Q4 lines 566–580; `preferences.cpp` line 364 |
| P-DSK029-03 | A4 Torrent/P2P | Custom DHT bootstrap nodes | "DHT bootstrap nodes" list, reset to default if empty | T2 | high | C | Q4 |
| P-DSK029-04 | A4 Torrent/P2P | Outgoing connection rate and peer request tuning | "Outgoing connections per second", "Allow outgoing connections when seeding", "Maximum outstanding requests to a single peer" / "from a peer" | T2 | medium (battery and NAT on mobile) | C | Q4 |
| P-DSK029-05 | A4 Torrent/P2P | Start session paused | "Start BitTorrent session in paused state" — come up with everything paused after a restart | T2 | high | C | Q4 |
| P-DSK029-06 | A4 Torrent/P2P | Hashing threads / asynchronous piece hashing | "Hashing threads" (libtorrent 2); 5.2.0 asynchronous piece calculation | T2 | medium (CPU and battery) | C, A | Q4; Q2 |
| P-DSK029-07 | A4 Torrent/P2P | Resume-data storage type | "Resume data storage type (requires restart)" — files or a database | T2 | high | C | Q4 |
| P-DSK029-08 | A4 Torrent/P2P | RSS smart episode filter and repack / proper handling | `rss_smart_episode_filters`, `rss_download_repack_proper_episodes` in the auto-downloader | T2 | medium | A | Q3 |
| P-DSK029-09 | A4 Torrent/P2P | RSS rule cloning and per-feed refresh interval | 5.3.0 "Clone Rule"; 5.2.0 "Allow to set refresh interval per feed" | T2 | medium | A | Q2 |
| P-DSK029-10 | A5 Remote control | WebUI hardening options | CSRF protection, clickjacking protection, secure cookie, host-header validation, domain list, custom response headers; 5.3.0 cross-site detection with Sec-Fetch-Site | T2 | high (ADR-013 local API) | A | Q3; Q2 |
| P-DSK029-11 | A5 Remote control | Login-failure ban and session timeout | `web_ui_max_auth_fail_count`, `web_ui_ban_duration`; login returns 403 when the IP is banned; `web_ui_session_timeout` | T2 | high | A | Q3 |
| P-DSK029-12 | A5 Remote control | Local-subnet authentication bypass | `bypass_local_auth`, `bypass_auth_subnet_whitelist` — skip login for trusted subnets (risk: weakens access control). Defaults: localhost authentication on (`WebUI/LocalHostAuth` true) and subnet whitelist off (`WebUI/AuthSubnetWhitelistEnabled` false) | T3 | medium | A, C | Q3; `preferences.cpp` lines 802, 815 |
| P-DSK029-13 | A5 Remote control | Alternative WebUI | Serve a user-supplied WebUI from a folder (`alternative_webui_enabled`, `alternative_webui_path`) | T3 | low | A | Q3; Q5 |
| P-DSK029-14 | A5 Remote control | Dynamic DNS update | Built-in dynamic-DNS client for the WebUI address (`dyndns_*`; 5.3.0 uses HTTPS) | T3 | low (carrier NAT) | A | Q3; Q2 |
| P-DSK029-15 | C5 Settings and profiles | Application instance name | "Customize application instance name" to tell several instances apart | T3 | low | C | Q4 |

Rows that should be **widened** rather than added (proposals for the master owner): A-0321 also "port reported to trackers" (Q4; 5.1.0 `announce_port`); A-0340 list its items (validate HTTPS tracker certificates, SSRF mitigation, no privileged peer ports, IDN) (Q4); A-0366 add "torrent content removing mode" (Q4); A-0304 add I2P tunnel quantity / length / length variance (Q4).

### 6. Advanced features

libtorrent tuning exposed in 91 Advanced rows (34 + 57; Q4); automatic torrent management by category (A-0362); RSS auto-downloader with smart episode filter (A-0398, P-DSK029-08); Python search plugins (A-0399); embedded tracker (A-0324); I2P (A-0304) and WebTorrent STUN (A-0303); full WebUI API v2 with API key (A-0467, A-0487); SSL torrents (A-0301); IP-range peer ban (A-0336).

### 7. Small features and settings

Save-path history length; tracker favicons; confirm tag / tracker removal; notifications for added torrents; icons in menus; attach add dialog to main window; "Ignore dotfiles" in the creator; test e-mail button; free disk space in status bar and add dialog (Q1, Q2, Q4).

### 8. Hidden or less obvious capabilities — circumvention check

No access-control or DRM circumvention capability was found in the sources read. Items checked against Circumvention_Exclusions.md: anonymous mode (A-0334) hides client identity details from peers and trackers — a privacy setting, not a false identity (no peer-ID spoofing option seen; A-0342 does not cite qBittorrent); proxy and VPN binding (A-0331, A-0332) are ordinary network routing; search plugins (A-0399) carry legal exposure for content search (master note) but defeat no access control. Release-note fact: 5.3.0 "WEBUI: Fix authentication bypass via X-Forwarded-For spoofing" (news.md line 142, Q2) — a vulnerability fixed by qBittorrent, recorded as a fact only. Less obvious: "Ignore SSL errors" exists in the Advanced section (Q4) — see §15.

### 9. Download engine technologies

libtorrent-rasterbar 2.1.2 (default) or 1.2.20 (lt12 builds); 5.2.x used 2.0.12; Qt 6.11.2; Boost; OpenSSL; zlib; optional Python for search (Q2, Q6, Q7). libtorrent is TEC-001 (BSD 3-clause per Board B) and our ADR-007 engine family. Disk I/O types (mmap or pread / pwrite, 5.3.0 WebUI option) and read / write modes are selectable (Q4, Q2).

### 10. Supported protocols and file types

BitTorrent v1, v2 and hybrid (v2 info hash columns; hybrid torrents in 4.5.0 notes, A-0299), magnet links with eXact Length (5.1.0), DHT, PeX, LSD, µTP, protocol encryption, UPnP / NAT-PMP, HTTP and UDP trackers (UDP not confirmed on official pages), private torrents (A-0300), NAT hole punching (A-0312), IPv6 peers (A-0330 PARTIAL), web seeds, SSL torrents, I2P (experimental), WebTorrent (STUN setting); RSS / Atom feeds; IP-filter lists in eMule `.dat` or PeerGuardian format (Q7, D); `.torrent` files (Q1–Q4, Q7).

### 11. Browser integrations

File-type association for `.torrent` and magnet links (Q1). The WebUI (and alternative WebUIs) are reached from any browser (Q3, Q5). No official browser extension in the sources read.

### 12. Automation capabilities

Watched folders; RSS auto-download rules; automatic torrent management by category; scheduler for alternative speed limits; share-limit actions; external program and e-mail on completion; WebUI API v2 for any automation (incremental `sync/maindata`) (Q1–Q3).

### 13. User interface and customization

Qt desktop UI with languages (about 70, Q7, D), custom themes (Q5 titles), tray behaviour, filters sidebar; WebUI with dark theme (5.0), natural sorting, virtual lists (5.2), new add-torrent experience (5.2); alternative WebUI (Q2, Q3, Q5).

### 14. Performance characteristics

No measurements. Known statements: libtorrent 2.1.x default may read slower for heavy seeders (Q2, A); Disk IO type, read / write modes, async I/O and hashing threads are tunable (Q4); 5.2.0 removed the Linux "Physical memory (RAM) usage limit" option, yet the row still exists in source for libtorrent 2 builds other than Linux and macOS (Q2, Q4 — see CQ-3). No figures published in the sources read.

### 15. Security and privacy (six essential considerations only)

| Consideration | What is known | Class |
|---|---|---|
| Secure credential storage | WebUI password is write-only through the API; proxy, SMTP and dynamic-DNS passwords are settings kept in `qBittorrent.ini` (Q3 notes keys depend on that file); storage format and any encryption NOT INVESTIGATED | A |
| Safe network connections | "Validate HTTPS tracker certificates" (default: enabled) and SSRF mitigation (default: enabled) — Q1 lines 157–158 and `sessionimpl.cpp` lines 558–559; an "Ignore SSL errors" row exists in the qBittorrent section, default off (`Preferences/Advanced/IgnoreSSLErrors` false, `preferences.cpp` line 1511; scope NOT read); SMTP with SSL; WebUI over HTTPS with own certificate and key; 5.3.0 HTTPS for dynamic DNS | C, A (Q4, Q3, Q2) |
| Authentication compatibility | WebUI username / password with a session cookie (`QBT_SID_<port>` per the wiki edit of 2026-11-18); API key (5.2.0) and Basic auth (5.2.0); Referer / Origin must match Host; proxy authentication; SMTP authentication; tracker / site cookies (5.1.0) | A (Q3, Q2) |
| Basic data protection | Anonymous mode; Mark-of-the-Web (Windows) and quarantine flag (macOS) on downloaded files; login-failure ban; release-note fixes in 5.3.0 (SMTP injection, auth bypass via X-Forwarded-For spoofing, Sec-Fetch-Site cross-site detection, no torrent entries from unauthenticated announces) — facts only, security research deferred (§25) | A, C (Q1–Q4) |
| File integrity verification | BitTorrent piece hashing; recheck on completion and manual recheck; distribution: a 64-hex-digit hash per installer (SHA-256 length; the page source does not name the algorithm) and PGP signatures ("Starting from v3.3.4 all source tarballs and binaries are signed", key 4096R/5B7CC9A2; download.liquid lines 10–41) | A (Q1, Q6) |
| Safe archive extraction | Not applicable: qBittorrent extracts no archives. Related robustness: `.torrent` file size limit and bdecode depth / token limits on untrusted metadata (P-DSK029-02) | C (Q4) |

### 16. Offline capabilities

Torrent creation, recheck, local file management and settings work offline; transfers, RSS and search need the network. Beyond this NOT INVESTIGATED.

### 17. Limitations

Desktop and server only; macOS lags (5.2.3, "barely supported") (Q6); search needs a Python installation (Q4 "Python executable path"); libtorrent 2.1.x read-performance caveat (Q2); the options wiki lags the source (CQ-3).

### 18. Missing features

No HTTP / FTP downloads outside BitTorrent (web seeds only), no media sniffing, no browser extension, no mobile app (Q1–Q6; absence in documentation only).

### 19. Pricing and licensing

Free (no price or edition on the download page, Q6). Licence (Q8, A; Board B agrees, Q10): "The qBittorrent source code is licensed under the GNU General Public License, version 2 or (at your option) any later version"; "the binary distribution is licensed under GNU General Public License, version 3 or (at your option) any later version"; OpenSSL linking exception. Wikipedia: "GPLv3+ with OpenSSL linking exception" (Q7, D) — conflict CQ-1, resolved. Board B classes it "Reference only" for a closed product (Q10): a design reference, not a component. Payment infrastructure is out of scope.

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Deepest exposed libtorrent tuning of the registered clients (91 Advanced rows) | Desktop only; dense settings for non-experts |
| Complete, versioned WebUI API with API key, used by many remotes and *arr tools | Options wiki lags the code |
| RSS auto-downloader and search plugins | Search depends on Python and on third-party plugins with legal exposure |
| Signed, checksummed releases; WebUI hardening options | macOS poorly supported |
| Fast release cadence with detailed notes (35 entries 2022–2026) | libtorrent 2.x performance caveats for heavy seeders |

### 21. Features worth adopting

Reannounce on IP / port change (P-DSK029-01); malformed-torrent limits (P-DSK029-02); categories with save paths and automatic management (A-0360, A-0362); share-limit actions with per-torrent override and match-all (A-0382); alternative limits with day / time scheduler (A-0376, A-0121); tracker list from URL (A-0317); tracker-status filter (A-0323); safe removal and content-removing mode (A-0366); incomplete folder and suffix (C-0290, C-0291); WebUI-style hardening for our local API (P-DSK029-10, P-DSK029-11; ADR-013); RSS smart episode filter (P-DSK029-08).

### 22. Features worth improving

91 Advanced rows → a small set of mobile presets (battery, data, seeding) with an expert screen; search plugins (Python) → a remote indexer protocol or sandboxed plug-ins (ADR-012), subject to the legal note on A-0399; e-mail notification → Android notifications; process memory priority and power management → Android foreground-service rules.

### 23. Features not worth implementing

Desktop window toggles, splash screen, tray (C-0230, C-0332); process memory priority (A-0397, blocked on Android); dynamic DNS and alternative WebUI on phones (P-DSK029-13, -14 at T3); local-subnet authentication bypass (P-DSK029-12) — weakens access control on shared Wi-Fi; "Ignore SSL errors" as a user option (defeats §24 safe connections); embedded tracker on mobile (A-0324; needs a reachable port).

### 24. Technical feasibility on Android

Master rows (Q11): 97 — tiers T1 40, T2 31, T0 23, T3 3; feasibility high 77, medium 15, blocked 3, low 2; status confirmed 94, likely 3. Most qBittorrent settings are libtorrent settings, so they map onto the libtorrent wrapper of ADR-007; per-setting exposure in the wrapper is UNKNOWN (not read). Blocked rows are desktop-only (memory priority, window behaviour, Mark-of-the-Web). The WebUI API is a candidate compatibility surface for our local remote control (ADR-013 chooses an aria2-compatible RPC; a qBittorrent-compatible API, A-0467, is T3). Mobile constraints: carrier NAT for listening ports and the embedded tracker; local-network permission for LSD and UPnP at target API 37 (master notes).

**Proposed changes to other files (not edited here):** master A-0300 and A-0312 — official class A evidence now exists for qBittorrent (API `isPrivate`; 5.0.0 hole-punching peer flag); A-0330 — class A PARTIAL (IPv6 peers); A-0311 — historical only (v2.8-era), current status UNKNOWN; registry DSK-029 developer and pricing fields (Q7, Q6); widen A-0321, A-0340, A-0366, A-0304 as listed in §5.

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution or task |
|---|---|---|---|---|
| CQ-1 | Licence | Wikipedia: GPLv3+ with OpenSSL exception (Q7) | COPYING: source GPLv2-or-later, binaries GPLv3-or-later, OpenSSL exception (Q8) | Resolved (Board B, Q10): both true for binaries vs source |
| CQ-2 | macOS minimum and version | 5.0 beta / RC notes: macOS 11 minimum (Q2) | Download page: macOS 13+, version 5.2.3 while others have 5.3.0 (Q6) | Newer page wins for current builds; macOS lags one minor version |
| CQ-3 | Advanced options list | Options wiki (edited 3 Sep 2026): e.g. "Enable OS cache", no RAM limit, no resume-data storage type (Q1) | Source: RAM limit (lt 2, not Linux / macOS), resume-data storage type, Disk IO read / write modes, no "Enable OS cache" row (Q4); 5.2.0 notes removed the Linux RAM-limit option (Q2) | Source and notes are newer than the wiki; the dossier inventory follows Q4. Task T-Q-03 to confirm GUI |
| CQ-4 | Embedded tracker default port | Master A-0324: 9000 (team5; Board B verified) | Q1 verbatim: "Embedded tracker port — (default: 9000)" (wiki line 134); the first draft's "no default visible" was a summariser artefact | **Resolved** (correction round): 9000; A-0324 CONFIRMED |
| CQ-5 | Registry fields | W1-0065: developer UNKNOWN, pricing UNKNOWN (Q11) | Q7 names the developers; Q6 shows free downloads | Registry update proposed |

## Unknowns and investigation tasks

| Task | Question | How to close | Device test |
|---|---|---|---|
| T-Q-01 | Remaining after the correction round: A-0314 UDP trackers, A-0330 IPv6 trackers / DHT, A-0311 current tracker-exchange status (A-0300, A-0312, A-0324 closed) | Read the session source (`src/base/bittorrent/sessionimpl.cpp`) | None |
| T-Q-02 | ~~RSS and Search WebAPI method names~~ — **closed** (Q3 read in full: 12 RSS, 10 Search methods) | — | None |
| T-Q-03 | GUI main window, context menus and properties tabs | Read `transferlistwidget.cpp` and `.ui` files, or screenshots | None |
| T-Q-04 | How `qBittorrent.ini` stores passwords (§24 credential storage) | Source reading of preferences storage | None |
| T-Q-05 | Release history before 4.5.0 — headings and keyword search done (news.md, old_news.md); release-by-release analysis open | Read older entries closely | None |
| T-Q-06 | A-0353 queued checking; A-0377 per-tag limits; A-0393 diagnostics (A-0239 closed: `proxy_type` 5 = SOCKS4) | Source reading | None |
| T-Q-07 | ~~Defaults~~ — **closed** for the four rows (Ignore SSL errors off; Validate HTTPS on; SSRF mitigation on; localhost auth on, subnet whitelist off); scope of "Ignore SSL errors" (which connections) open | Source reading of where `isIgnoreSSLErrors` is used | None |
| T-Q-08 | Settings export / import | Wiki or source | None |

No question maps to DT-001…DT-004 (desktop software; no Android app).

## Coverage statement

Checklist lines inspected: 4/18 (3, 6, 10, 12); PARTIAL 14 (1, 2, 4, 5, 7, 8, 9, 11, 13–18); NOT INVESTIGATED 0 · Features by evidence class (97 master rows citing qBittorrent, this audit): A 88 / B 0 / C 9 / D 0 / E 0 / F 0 · Verification: 91 CONFIRMED, 6 PARTIAL, 0 not confirmed · Circumvention items found: 0 · Proposed new rows: 15 (P-DSK029-01…15; P-DSK029-02 widened with the directory-depth limit), plus 4 rows to widen · Open questions: 6 (T-Q-01, -03, -04, -05, -06, -08 open; T-Q-02 and T-Q-07 closed) · Classes A and C rest on verbatim clone reads (D-090); master counts from the 10:39 rebuild (IR-05 N-18)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075); needs a §15 reviewer who did not write it | — |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (12 claims checked / 0 failed / 1 partial) | N-10 (libtorrent section 57 rows, 3 not listed; line 3), N-02 (summarised reads), N-05 (no Verifier) |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Corrections applied under D-090 (log below); every cited repository file and page source re-read verbatim from read-only clones | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source re-read verbatim |
|---|---|---|---|
| 1 | N-02 / D-090 (summarised reads) | Q1, Q2, Q3, Q4, Q5, Q6, Q8 re-read from read-only clones of the repository (d9aae7f), the wiki (52a1881) and the website source (bd20fae); header, Sources and evidence-class rule rewritten; Q7 Wikipedia not re-read (stays D, now cited for nothing on its own) | advancedsettings.cpp, COPYING, options wiki, WebUI API wiki, Home.md, news.md, old_news.md, download.liquid, versions.json |
| 2 | N-10 line 3 / libtorrent rows | Enum recounted: 34 + 57 = 91 rows (first draft: 34 + 51, of which 54 were actually listed). The 3 rows missing from the inventory added with labels, conditions, ranges and dates: "Maximum directory depth when loading torrents" (lt ≥ 2.1.0, default 100, commit d049bdb 9 Nov), "I2P inbound length variance", "I2P outbound length variance" (lt ≥ 2.0.12, −7…7, commit 0681c95 14 Sep). Line 3 kept INSPECTED because every row label is now read and listed (IR-05 N-10 option "complete the list"); "85" → "91" in §6, §20, §22, Arabic summary | advancedsettings.cpp lines 63–199, 566–580, 1060–1093; preferences.cpp line 364 |
| 3 | N-10 proposed row | P-DSK029-02 widened with the directory-depth limit; A-0304 widening adds length variance | as above |
| 4 | Rows changed by the full reads of Q2 / Q3 / Q1 | A-0239, A-0299, A-0324 PARTIAL → CONFIRMED; A-0300, A-0312 not confirmed → CONFIRMED (A); A-0311, A-0330 not confirmed → PARTIAL (A). Tally 86 / 7 / 4 → 91 / 6 / 0; classes A 84 / C 9 / D 2 / F 2 → A 88 / C 9 / D 0 / F 0; CQ-4 resolved; checklist lines 8, 12, 14, 15, 17 reworded | news.md lines 142, 1259, 2113; old_news.md 919, 1275, 1306; API lines 462–471, 1258; wiki lines 133–134 |
| 5 | Defaults (T-Q-07) | Ignore SSL errors off, Validate HTTPS on, SSRF on, localhost auth on, subnet whitelist off — added to §15 and P-DSK029-12 | preferences.cpp lines 802, 815, 1511; sessionimpl.cpp 558–559; wiki 157–158 |
| 6 | Wording | X-Forwarded-For fix quoted exactly; SHA-256 wording narrowed to what the page source shows; SID cookie name updated after the wiki edit of 2026-11-18 (noted as post-dating the first read) | news.md, download.liquid, API wiki |
| 7 | Not changed | §8 circumvention result (none found; IR-05 PASS); proposed rows P-DSK029-01, -03…-15 unchanged; master-derived §24 tallies unchanged | — |
