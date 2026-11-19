# Baseline completeness audit (independent)

Scope: `team2`–`team8` reports and Board reviews A, B, C in `/home/claude/research/`, checked against `baseline_A.csv` (552 rows), `baseline_B.csv` (734) and `baseline_C.csv` (515), 1,801 rows in total. `team1_adm_android.md` and `adm_apk_delta.csv` were ignored as instructed. No web research, no product code.

Outputs: `/home/claude/research/baseline_additions.csv` (25 rows, X-0001 to X-0025, same 11 columns, parsed back with Python `csv`) and this file.

## 1. Result in short

- **2,377 source rows examined**: 2,303 rows from feature tables, plus Board C's 24 "missing considerations" and its 50-row innovation table.
- **25 rows added.** The baselines are close to complete at row level: almost every source row has a baseline row with the same or a near-identical title.
- **10 source rows skipped because a Board dropped them**; none of them is in the baselines.
- **184 cross-file duplicate pairs** (164 groups, 11 of them with three rows).
- **The weaker spot is detail, not rows**: 22 baseline entries bundle or blur more than about six settings (section 5), and 9 rows keep the title but lose the settings the source named (section 6).

## 2. Method

1. A Python parser extracted every markdown table row from the ten files (3,402 rows in 263 tables) with file, line, heading path and header.
2. Tables were classed as feature tables (2,303 rows) or non-feature tables (source legends, spot-check and verdict tables, licence and library tables, market tables, platform fact tables, complaint lists).
3. Each feature row was scored against all 1,801 baseline rows (TF-IDF on words and character n-grams over sub-category, feature name, description and notes).
4. Rows scoring 0.45 or more (1,083) were accepted after two checks: a 40-row random sample read by hand (40 of 40 correct) and a listing of all 42 rows whose best match shared no word with the source title (all 42 correct).
5. Rows scoring under 0.45 (1,220) were all read by hand next to their best matches; doubtful ones were checked with targeted regex searches of the baseline text (about 200 patterns).
6. Three literal sweeps covered what fuzzy matching can miss: every back-ticked identifier in the feature rows; every word of each feature row that occurs nowhere in the baselines; and comma/semicolon fragments of multi-setting rows.
7. Board "missing features" lists (31 + 52 rows) were checked row by row; Board C's lists were read in full.

## 3. Per report

| Report | Source rows examined | Accepted by score ≥ 0.45 | Read by hand (< 0.45) | Source rows that produced additions | Rows added | Skipped: dropped by a Board |
|---|---|---|---|---|---|---|
| team2_idm_1dm | 413 | 264 | 149 | 0 | 0 | 1 (I-025 Download Logic Optimizer) |
| team3_desktop | 628 | 243 | 385 | 7 | 11 | 0 |
| team4_android | 662 | 272 | 390 | 1 | 1 | 9 (four "other clones" rows, Loader Droid Music Library, UC built-in cloud storage, InsTube, Unchained, Chrome parallel-downloading flag) |
| team5_protocols | 231 | 134 | 97 | 0 | 0 | 0 |
| team6_media_capture | 239 | 120 | 119 | 0 | 0 | 0 |
| team7_platform_tech | 18 (threat model 12, form factors 6) | 1 | 17 | 9 | 9 | 0 |
| team8_user_needs | 29 (needs 10, adjacent categories 19) | 0 | 29 | 2 | 2 | 0 |
| board_A_review, section 4 | 31 | 19 | 12 | 1 | 1 | 0 |
| board_B_review, section 4 | 52 | 30 | 22 | 1 | 1 | 0 |
| board_C_review, sections 4 and 5 | 74 | — | 74 | 0 | 0 | 0 |
| **Total** | **2,377** | **1,083** | **1,294** | **21** | **25** | **10** |

Every examined row that is not in the "additions" or "skipped" columns was judged covered or not a feature. "Not a feature" means rows that state an absence ("BitTorrent: not supported"), a complaint, a platform fact or a pure product fact; I did not count these separately. Of the 2,303 table rows, 163 sit in derived tables (cross-product matrices, "unique features" and "desktop features with no Android equivalent" lists) that repeat rows from the catalogues.

Board lists in detail:
- Board A section 4: 30 of 31 covered; row 31 (foreground-service types) added as X-0009. Row 8 (24 languages) is superseded by C-0231, which records 29 locales read from the APK. Section 5 ("recollection, do not merge") was not merged.
- Board B section 4: 51 of 52 covered; row 26 (XDM Android edition) added as X-0025.
- Board C section 4 (M1–M24): these are platform, legal and process considerations. M6 is already a row (C-0402). M17 is folded into the note of X-0022. The rest were not turned into rows; M7 (media and selected-photos permissions) is the one closest to a feature and is left for the security lead.
- Board C section 5: all 8 "EXISTS" innovations and the evidence lines of the 27 "PARTIAL" ones point to features that have baseline rows (for example A-0485 MCP endpoint, A-0133 error explanations, A-0234 multi-network boost, A-0078 stall watchdog). The 15 "NOT FOUND" items belong in `innovations.csv`, not the baseline.

## 4. Rows added (25)

| id | Category | Feature | Found in | Tier | Status | Source |
|---|---|---|---|---|---|---|
| X-0001 | C4 File management and storage | Create destination folder at download start | JDownloader 2 | T2 | confirmed | team3_desktop.md line 296 |
| X-0002 | B6 Scheduling and automation | Info Bar extension | JDownloader 2 | T2 | confirmed | team3_desktop.md line 398 |
| X-0003 | B6 Scheduling and automation | Chat extension | JDownloader 2 | T2 | confirmed | team3_desktop.md line 398 |
| X-0004 | B6 Scheduling and automation | Translator extension | JDownloader 2 | T2 | confirmed | team3_desktop.md line 398 |
| X-0005 | C7 Statistics, logs and diagnostics | Console read-out formatting controls | aria2 | T2 | confirmed | team3_desktop.md line 183 |
| X-0006 | C7 Statistics, logs and diagnostics | Quiet mode, stderr routing and result-summary format | aria2 | T2 | confirmed | team3_desktop.md line 183 |
| X-0007 | C5 Settings and profiles | Help filtered by tag or keyword | aria2 | T2 | confirmed | team3_desktop.md line 34 |
| X-0008 | C3 Appearance and personalisation | Scroll button toggle | TubeMate | T1 | likely | team4_android.md line 1257 |
| X-0009 | C8 Platform integration and accessibility | Foreground-service type declarations (specialUse / dataSync) | YTDLnis; Seal; Gopeed | T1 | confirmed | board_A_review.md section 4 row 31 |
| X-0010 | C7 Statistics, logs and diagnostics | Log marker addon | pyLoad | T2 | likely | team3_desktop.md line 745 |
| X-0011 | B7 Hoster/account and captcha features | Plugin update manager addon | pyLoad | T2 | likely | team3_desktop.md line 745 |
| X-0012 | A1 Download engine | Engine plug-in matching order | uGet | T2 | confirmed | team3_desktop.md line 590 |
| X-0013 | B5 Post-download processing | In-app FFmpeg installer | JDownloader 2 | T2 | confirmed | team3_desktop.md line 306 |
| X-0014 | C6 Security and privacy | Archive-bomb and zip-slip limits on extraction | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "Archive bombs" |
| X-0015 | C6 Security and privacy | HTTPS-first with cleartext and downgrade warnings | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "MITM / downgrade" |
| X-0016 | C6 Security and privacy | Local-network and local-scheme request guard | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "SSRF-like local access" |
| X-0017 | C6 Security and privacy | Hardened WebView for the built-in browser | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "WebView compromise" |
| X-0018 | C6 Security and privacy | Confirmation before downloads requested by other apps | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "Intent spoofing / confused deputy" |
| X-0019 | C6 Security and privacy | Keystore encryption of stored credentials, cookies and tokens | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "Credential theft" |
| X-0020 | C6 Security and privacy | Screenshot blocking and Recents hiding for the private area | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "Private folder exposure" |
| X-0021 | C6 Security and privacy | Signed plug-ins and extractor updates only | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "Supply chain" |
| X-0022 | C8 Platform integration and accessibility | Signed update manifest with rollback protection | none found in surveyed apps | T3 | unverified | team7_platform_tech.md section 6.2 threat model, row "Update channel hijack" |
| X-0023 | B4 Site and content capture | Content catalogue with size variants | Kiwix | T3 | likely | team8_user_needs.md section 4 adjacent-categories table, row "Offline knowledge |
| X-0024 | A5 Cloud, hosters, debrid, remote control and sync | Share installed apps offline | Xender; SHAREit | T3 | likely | team8_user_needs.md section 4 adjacent-categories table, row "App sharing" |
| X-0025 | C9 Monetisation and distribution | Android edition sharing the desktop engine in one repository | XDM | T1 | confirmed | board_B_review.md section 4 row 26 |

Notes on the additions:
- X-0014 to X-0022 are requirements from Team 7's threat model, not features seen in a product. I added them because Baseline C already set that convention (C-0401, C-0402, C-0238, all "none found in surveyed apps", T3, unverified). If the client reads "baseline" strictly as "exists in a product", these nine rows belong in the build plan instead.
- X-0002 to X-0004, X-0010 and X-0011 are names-only: the source confirms that the extension or addon exists, not what it does.
- X-0005 to X-0007 close the aria2 option list (see section 7). They are console-only and have low value on Android.
- X-0023 and X-0024 come from adjacent apps (Kiwix, Xender/SHAREit), tier T3; related ideas are already in `innovations.csv` (N-049, N-028).

## 5. Over-bundled baseline rows (flagged, no rows added)

One line holding more than about six distinct settings, actions or sub-features. Each should be split or have its sub-items listed before it is used as an acceptance checklist.

| Baseline id | Feature | What is bundled |
|---|---|---|
| A-0481 | RPC method set and notifications | 36 aria2 RPC methods and 6 notifications; about 12 methods named, the rest behind "…" |
| A-0470 | MyJDownloader remote | MyJDownloader: clients, 5 functions and 27 API namespaces (7 named) |
| A-0490 | Web front-end for a download daemon | AriaNg: 10 separate features (sorting, search, retry, drag reorder, filters, charts, settings editor, URL API, export/import, polling) |
| A-0467 | qBittorrent remote (WebAPI v2) | qBittorrent WebAPI: 8 functional areas in one row |
| A-0431 | AllDebrid: link unlock and magnets | AllDebrid: 9 functions plus rate limits and magnet cap |
| A-0469 | Synology Download Station remote | Synology remote: task control plus five protocols, RSS, auto-unzip and BT search |
| A-0174 | Long-tail libcurl protocols | 12 libcurl protocols (DICT … WS/WSS) in one row |
| A-0369 | Disk I/O tuning | qBittorrent disk I/O tuning: "advanced disk settings" stands for I/O threads, file pool size, disk cache, OS cache, piece extent affinity, send-buffer watermarks |
| A-0495 | Daemon and config-file options | 10 daemon and config switches of aria2 and pyLoad |
| A-0307 | DHT tuning options | 7 aria2 DHT options |
| A-0406 / B-0675 | Plugin architecture / Addon / plugin frameworks in server-type managers | 10 Deluge plugins by name; most have their own rows; Toggle has none |
| B-0679 | Crawl-job fields | 19 crawl-job fields, 5 named |
| B-0674 | Built-in extension modules | "JDownloader extension list" with no extension named (see X-0002 to X-0004) |
| B-0140 | Crawler retry tasks by error type | 11 crawler retry classes |
| C-0090 | Properties window | ADM Properties window: about 45 rows |
| C-0081 | Item context menu | ADM item context menu: 16 actions |
| C-0129 | Main menu actions | ADM main menu: 14 actions |
| C-0098 | Editor sections: Scheduler, Checksum, Downloading | ADM Editor "Advanced": 11 sections |
| C-0074 | Main toolbar button set | IDM toolbar: 11 buttons |
| C-0336 | Site Manager (per-site profiles) | ADM Site Manager: 10 fields |
| C-0244 | Individual colour settings | ADM individual colours: 9 colour slots |
| C-0369 | Requested permission set | ADM permission set: 15 permissions (a manifest list rather than settings) |

The seven ADM rows are listed because they are baseline rows; ADM itself was outside this audit. C-0067 (ADM drawer) is a milder case of the same kind.

## 6. Thin rows and attribution gaps (covered, but detail lost)

These count as covered because a row with the same title exists, but the description dropped settings the source named. Fix by editing the description, not by adding rows.

| Baseline id | Feature | Missing detail |
|---|---|---|
| A-0340 | Tracker / web-seed security options | says "qBittorrent advanced options"; source (team5 row 37) names four: validate HTTPS tracker certificates, SSRF mitigation, IDN support, block peers on privileged ports |
| A-0385 | Upload slot and choking policy | "piece suggestions" missing (team5 row 74) |
| A-0354 | Fast resume data | does not say that piece and peer state are persisted (team5 row 60) |
| A-0335 | IP filter / blocklists | import formats missing: eMule .dat and PeerGuardian (team5 row 33) |
| A-0294 | Magnet links with metadata download | "preload": see the file list before starting (team5 row 2) |
| A-0487 | Torrent web UI and remote API | WebUI dark theme and path autocompletion in qBittorrent 5.x (team5 row 80) |
| B-0530 | FFmpeg command templates | only "configurable paths"; source lists mux to MP4/MKV/WebM, DASH audio to M4A/AAC/Opus/Ogg, demux to AAC/M4A/MP3, convert to Ogg Vorbis (team3 line 306) |
| B-0141 | LinkCrawler rules (five types) | the five types are not named: DIRECTHTTP, DEEPDECRYPT, REWRITE, SUBMITFORM, FOLLOWREDIRECT (team3 line 321) |
| B-0589 | Split-APK / OBB installer | Universal Installer details missing: pre-install preview (permissions, size, architectures), OBB placement, silent install via Shizuku, LAN file server (team8 line 163) |

Attribution gaps (feature present, product missing from `found_in`):
- C-0322 / B-0630 / A-0060 "Autostart after boot" list Android apps only. The desktop equivalents were not recorded: IDM "Run at Windows start" (I-168, team2 line 303), Motrix v2 "launch at startup" (team3 line 246), Persepolis "start at login" (team3 line 568).
- A-0240 covers per-protocol proxy credentials, but `--all-proxy-user` and `--all-proxy-passwd` are not named (A-0237 names `--all-proxy` only).
- A-0479 covers `--rpc-secure` "with certificate and private key" without naming `--rpc-certificate` and `--rpc-private-key`.

## 7. aria2 option coverage

- Team 3 says the manual has 197 options. The aria2 section of the report literally names 184 distinct `--options`, and shorthand accounts for 8 more (`-user`/`-passwd` for three proxies, `--dht-entry-point6`, `--dht-file-path6`): 192. I could not identify the other 5 from the report alone.
- Of the 184, 166 appear by name in the baselines. The other 18: 9 console options and `--help` are now X-0005 to X-0007; `--dir`, `--out`, `--input-file`, `--torrent-file` are covered by meaning (default folder, file name, B-0125, A-0293); the last four are the attribution gaps in section 6.

## 8. Cross-file duplicates

184 pairs of rows in different files describe the same feature (164 groups; 11 groups have three rows). They were found by title and description similarity and then read; 19 further pairs looked similar but are related rather than identical and are listed after the table. The baseline summaries say overlap is "flagged in notes"; I did not verify each note. A merged master list needs one owner row per group.

| Row 1 | Row 2 | Feature (row 1 title) |
|---|---|---|
| B-0009 | C-0448 | Text-selection action (PROCESS_TEXT) |
| B-0102 | C-0267 | Multi-add save strategy |
| A-0537 | B-0613 | Automatic stop when the queue is empty |
| A-0498 | B-0027 | Cross-edition link hand-off |
| A-0045 | B-0525 | Automatic capture of split files |
| B-0567 | C-0390 | Trace cleaner and file shredder add-ons |
| A-0129 | B-0619 | Auto-cancel large downloads |
| B-0121 | C-0355 | Export / import download list as JSON |
| A-0497 | C-0313 | Export / import an unfinished download |
| B-0244 | C-0338 | Per-domain part count |
| A-0099 | B-0506 | Hash-check-only mode |
| A-0455 | B-0716 | Built-in captcha OCR |
| A-0440 | B-0689 | Hoster and decrypter plugin ecosystem |
| A-0460 | B-0721 | Captcha quality rules and skip logic |
| A-0090 | C-0295 | Delete partial file on cancel |
| A-0281 | B-0397 | Cookies from an installed browser profile |
| A-0445 | B-0692 | Per-plugin settings |
| B-0550 | C-0255 | Separate video and audio folders |
| A-0196 | B-0522 | PAR2 repair and auto-unpack |
| B-0107 | C-0187 | Download confirmation popup toggle |
| B-0095 | C-0107 | URL history in add dialog |
| A-0224 | B-0626 | Connection-type profiles |
| B-0684 | C-0460 | Tasker-callable exit |
| B-0587 | C-0305 | Install APK after download |
| B-0074 | C-0101 | Per-download priority |
| A-0485 | B-0686 | MCP endpoint for AI agents |
| A-0131 | B-0022 | Non-direct link opens in built-in browser |
| A-0453 | B-0727 | External IP check |
| A-0044 | B-0532 | Parallel post-processing |
| A-0036 | B-0733 | Dry run (existence check only) |
| A-0088 | C-0278 | Free-space check before start |
| A-0282 | B-0242 | Site Manager (per-site profiles) |
| A-0270 | B-0078 | Per-download User-Agent |
| B-0643 | C-0329 | App behaviour after finish / pause / stop / error |
| B-0105 | C-0252 | Ask where to save each time |
| A-0438 | B-0711 | Supported-host detection |
| B-0655 | C-0191 | E-mail notification on completion |
| B-0030 | C-0103 | Insert links from clipboard button |
| B-0160 | C-0456 | Multi-file intent keys |
| A-0397 | C-0335 | Process memory priority |
| A-0280 | B-0239 | Per-site cookie generation via WebView login |
| B-0542 | C-0287 | Automatic renaming on name collision |
| B-0062 | C-0058 | Multi-link Editor with Start all / Change all |
| B-0211 | C-0385 | Clear cookies, history and cache |
| B-0068 | C-0102 | Free-space display in the editor |
| B-0648 | C-0183 | Completion dialog toggle (global and per download) |
| B-0538 | C-0400 | Mark-of-the-Web / quarantine flag |
| A-0444 | B-0704 | Account usage rules |
| A-0456 | B-0717 | Captcha dialogs |
| B-0065 | C-0110 | Auto-connect when the add dialog opens |
| B-0630 | C-0322 | Autostart after boot |
| A-0107 | B-0559 | Mirror detection by name and size |
| A-0121 | B-0609 | Speed schedule by weekday and time |
| B-0337 | C-0383 | Incognito downloads |
| A-0545 | B-0092 | Queue position on add |
| B-0536 | C-0304 | Media rescan |
| B-0162 | C-0458 | Open-browser intents |
| A-0230 | B-0622 | Roaming control |
| A-0547 | B-0074 | Per-download priority |
| B-0628 | C-0340 | Profile switching by network type or SSID |
| B-0094 | C-0253 | Path placeholders (date) |
| A-0261 | C-0394 | TLS 1.3 and minimum TLS version |
| A-0229 | B-0624 | Cellular prompt (once / always / never) |
| A-0547 | C-0101 | Per-download priority |
| B-0156 | C-0452 | ADM intent: target folder |
| A-0430 | B-0715 | Debrid streaming / transcode links |
| A-0282 | C-0336 | Site Manager (per-site profiles) |
| A-0093 | B-0495 | Checksum option in Editor |
| A-0358 | C-0256 | Separate torrent folder and cataloging |
| A-0450 | B-0058 | Click'n'Load 2 listener |
| A-0464 | C-0340 | Endpoint switching by network or SSID |
| A-0484 | B-0685 | REST API with token |
| B-0242 | C-0336 | Site Manager (per-site profiles) |
| A-0546 | C-0028 | Apply sorting as queue order |
| A-0223 | B-0618 | Wait for Wi-Fi above a file size |
| A-0089 | C-0291 | Incomplete-file suffix (.part) |
| A-0435 | B-0714 | Cache check (instant availability) |
| B-0120 | C-0354 | Export links / downloads to a text file |
| A-0074 | B-0382 | Separate retry counters and backoff functions |
| B-0645 | C-0307 | Clear old finished downloads |
| B-0626 | C-0339 | Connection-type profiles |
| A-0447 | B-0707 | Only-premium mode |
| A-0034 | B-0381 | Throttle detection and re-extraction |
| A-0283 | C-0381 | Saved site logins list |
| A-0141 | C-0425 | Distinct exit / error codes |
| B-0682 | C-0461 | Automation intents with type and background flag |
| A-0422 | B-0134 | Cloud folder expansion |
| B-0339 | C-0416 | Per-download logs |
| A-0224 | C-0339 | Connection-type profiles |
| B-0265 | C-0072 | Movable floating browser button |
| A-0520 | B-0348 | Random delay between downloads |
| B-0070 | C-0248 | Folder picker with new-folder and SAF option |
| B-0563 | C-0396 | Named scanner presets |
| A-0514 | B-0627 | Separate concurrency cap on mobile data |
| A-0120 | C-0341 | Named speed-limit profiles |
| B-0616 | C-0350 | Scheduled or automatic backups |
| B-0012 | C-0450 | Extra share entry "download immediately" |
| B-0565 | C-0398 | Hash lookup against VirusTotal |
| A-0003 | B-0072 | Per-download thread count |
| B-0019 | C-0454 | Selectable as external downloader by package name |
| A-0433 | B-0713 | New-location login verification |
| A-0446 | B-0693 | Plugin defect / outdated reporting |
| B-0066 | C-0109 | Disable Add button until file info is loaded |
| A-0128 | B-0598 | Download limit inside the scheduler |
| A-0507 | B-0683 | Service-control intents (start all / pause all) |
| B-0015 | C-0437 | Disable link handler / Editor from system |
| A-0251 | B-0285 | Geo-verification proxy |
| B-0268 | C-0174 | Separate launcher icon for the browser |
| B-0158 | C-0444 | Web-link intent with custom scheme |
| A-0458 | B-0719 | Paid captcha-solver services |
| A-0222 | B-0617 | Wi-Fi-only downloading |
| A-0035 | B-0064 | Fetch size and name before start |
| B-0555 | C-0298 | Move after download |
| A-0278 | B-0238 | Cookie import via external-browser login |
| A-0060 | C-0322 | Autostart after boot and resume |
| B-0683 | C-0459 | Start-all / pause-all service intents |
| B-0157 | C-0453 | ADM intent: request headers |
| B-0217 | C-0391 | Ignore SSL errors |
| A-0459 | B-0720 | Remote captcha solving / relay |
| A-0028 | B-0077 | Per-download "Downloading" options in Editor |
| A-0512 | C-0053 | Start all / stop all / pause all |
| A-0073 | C-0059 | Retry all failed / restart failed |
| A-0062 | C-0353 | Session list backups |
| B-0163 | C-0443 | App deep-link scheme |
| A-0363 | B-0681 | Watched folders |
| A-0464 | B-0628 | Endpoint switching by network or SSID |
| A-0157 | B-0361 | MPEG-DASH (mpd) as a download protocol |
| A-0263 | C-0391 | Ignore SSL errors / skip certificate verification |
| A-0448 | B-0696 | One-click hosting downloads with stored credentials |
| A-0442 | B-0694 | Free-hoster handling |
| A-0496 | B-0688 | COM / SDK API for third-party programs |
| A-0279 | B-0705 | Cookie login with pasted browser export |
| A-0452 | B-0726 | Reconnect timing and retries |
| A-0483 | B-0687 | aria2-compatible RPC served by the app |
| A-0114 | B-0073 | Per-download speed limit |
| A-0060 | B-0630 | Autostart after boot and resume |
| B-0658 | C-0296 | Delete file if an error occurs |
| A-0508 | C-0454 | Selectable external downloader role |
| B-0552 | C-0256 | Separate torrent folder with optional cataloguing |
| A-0432 | B-0712 | Device-friendly debrid authentication |
| A-0058 | B-0602 | Re-download if the file changed ("check for update") |
| A-0507 | C-0459 | Service-control intents (start all / pause all) |
| A-0542 | B-0698 | One-file-per-site queue recipe |
| A-0043 | B-0347 | External downloader engine (aria2c) |
| B-0564 | C-0397 | Multi-antivirus check |
| A-0387 | C-0035 | Filters for Torrents and Seeding |
| A-0275 | B-0237 | Browser-session cookies for login-required sites |
| B-0018 | C-0442 | System download handler with dialog mode |
| B-0267 | C-0438 | Registered as a system browser |
| B-0553 | C-0261 | Category rules by extension, URL pattern and site |
| A-0254 | B-0649 | Hang up when done |
| A-0398 | B-0676 | RSS auto-download (broadcatching) |
| A-0041 | C-0334 | Wake lock / keep CPU awake |
| B-0155 | C-0451 | ADM intent: add download |
| A-0032 | C-0018 | Resume-capability detection and indicator |
| A-0493 | B-0165 | Command-line switches |
| A-0148 | C-0289 | File-exists conflict policy |
| B-0693 | C-0429 | Plugin defect / outdated status |
| A-0014 | C-0290 | Temporary directory for parts |
| B-0008 | C-0446 | Share a web page to the built-in browser |
| A-0451 | B-0725 | Automatic IP reconnect |
| B-0071 | C-0094 | Description field |
| B-0059 | C-0178 | Drop target window / download basket |
| A-0446 | C-0429 | Plugin defect / outdated reporting |
| A-0156 | B-0356 | HLS (m3u8) as a download protocol |
| B-0235 | C-0379 | Password autofill, save prompts, multiple accounts and notes |
| A-0092 | C-0280 | Disk-error safety (full disk / missing folder) |
| A-0227 | B-0085 | Per-download unmetered-only flag |
| A-0454 | B-0729 | Reconnect methods and wizard |
| A-0508 | B-0019 | Selectable external downloader role |
| A-0133 | C-0423 | Plain-language error explanations with fixes |
| A-0449 | B-0127 | Container files (DLC / CCF / RSDF and others) |
| A-0443 | B-0701 | Premium / multi-hoster account manager |
| A-0059 | C-0323 | Auto-start unfinished downloads on launch |
| A-0358 | B-0552 | Separate torrent folder and cataloging |
| A-0273 | B-0079 | Referer field |
| B-0243 | C-0337 | Per-host settings rules |
| B-0017 | C-0442 | VIEW_DOWNLOADS handler |
| B-0500 | C-0096 | Compare hash with clipboard |
| B-0123 | C-0356 | Import lists from other download managers |
| B-0061 | C-0097 | Add button and Editor with Start / Add |
| B-0011 | C-0449 | Download card drawn over the sharing app |
| A-0079 | B-0604 | Stop after N seconds / download time limit |
| A-0499 | C-0347 | Cloud backup and restore of app data |

Related but not identical (keep both, cross-reference):

- A-0263 Ignore SSL errors / skip certificate verification / B-0217 Ignore SSL errors
- A-0268 Custom User-Agent for downloads / B-0207 Custom User-Agent
- A-0233 Wi-Fi lock / C-0334 Keep device awake (wake lock / Wi-Fi lock)
- B-0236 Password import / export / C-0380 Encrypted import / export and CSV import
- A-0042 Hand-off to Android system downloader / C-0462 Hand-off to another downloader
- B-0167 Quick Settings tile as capture entry / C-0171 Quick Settings tile
- A-0272 Custom request headers / C-0453 Intent: request headers
- A-0096 Automatic hash check after download (CRC/SFV/MD5/SHA1) / B-0499 CRC / SFV
- A-0390 Torrent properties window / C-0090 Properties window
- A-0361 Tags / labels / C-0048 Tags / labels on downloads
- A-0219 DLNA / UPnP media-server pull / B-0586 DLNA / UPnP send and media server
- B-0095 URL history in add dialog / C-0386 Clear add-URL history
- B-0722 Silent mode for captcha dialogs / C-0186 Silent mode (no dialogs)
- A-0222 Wi-Fi-only downloading / B-0597 Wi-Fi-only scheduler
- A-0269 Mobile / desktop User-Agent choice / B-0207 Custom User-Agent
- A-0094 Hash of finished file (MD5 / SHA-1 / SHA-256) / B-0498 SHA-256
- A-0456 Captcha dialogs / B-0722 Silent mode for captcha dialogs
- A-0270 Per-download User-Agent / B-0207 Custom User-Agent
- A-0036 Dry run (existence check only) / C-0431 Debug and dry-run start flags

## 9. What I could not check

- **The reports themselves.** I checked baseline against reports, not reports against products. A feature no team recorded is invisible here. Known holes named by the teams and Boards: FDM 6 full settings, XDM 9 Android feature set, FlashGet classic features, ADM settings contents, and Team 4's thin coverage of closed-source apps.
- **Prose and bullet lists.** Only table rows were parsed. I read Team 7's "recommended approach" sections, Team 4's section 23 and all three Boards' correction lists, but not every paragraph of every report. Team 7's 200-odd platform fact rows and its prose recommendations were not audited row by row; they are constraints, not features.
- **Rows accepted by score.** 1,083 rows were accepted on similarity plus two spot checks (82 rows read). A wrong match among the rest is possible, most likely where two products have similarly named but different settings.
- **Sub-settings inside matched rows.** The fragment sweep is crude. It found the items in sections 5 and 6; similar losses of detail in other rows are likely, especially for JDownloader, qBittorrent and yt-dlp rows whose baseline description is one short phrase.
- **aria2.** Five of the 197 options cannot be resolved from the report text.
- **ADM.** Excluded by instruction, so T0 tiers and ADM-only rows were not verified; no added row is T0.
- **Tier, feasibility and status of existing baseline rows** were not re-judged. I saw inconsistent tiers for aria2-only rows (T1, T2 and T3 are all used).
- **Duplicates.** Pairs below the similarity threshold, and duplicates inside one file, were not searched.
- **Board-rejected content.** I confirmed the ten dropped source rows are absent from the baselines. I did not re-check every Board correction (dates, licences, prices) against baseline wording.

