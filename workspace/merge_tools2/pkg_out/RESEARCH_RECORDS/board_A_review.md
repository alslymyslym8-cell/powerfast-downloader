# Board review A: Team 1 (ADM Android), Team 2 (IDM / 1DM), Team 4 (other Android apps)

Review date: 2026-11-18. Reviewer: Board member A. Research-only phase; no code.

**Method.** Each report was read in full. Claims were re-checked against the cited source by page fetch, and for the open-source apps by downloading the raw string and manifest files from GitHub and searching them directly. Page fetches return a machine summary of the page, so a "verified" verdict means the summary supports the claim, not that every word was compared. Six of my roughly ten web searches were used; none returned a new ADM source.

**What I could not do.** I could not read any ADM changelog for versions 9, 10.2, 10.5, 11.x, 12.6.x or 14.0.x (APKMirror release pages refused every request), nor 4PDA, APKPure, AppBrain, Huawei AppGallery, Amazon, the Wayback Machine, or the Play page of the ADM Pro package. The ADM torrent settings, retry/timeout options and proxy question are therefore still open after this review. Only the intent API gap was closed.

---

## 1. Verdicts

| Report | Verdict | Main reasons |
|---|---|---|
| team1_adm_android.md | **REJECTED** (as the baseline for the primary reference; the confirmed rows may be kept) | What it states is accurate: 23 of 26 checks held. But the client's primary reference must be the most complete report and it is the least complete: 185 rows against 389 (Team 2) and 642 (Team 4). No settings screen is enumerated from the app itself. Torrent settings, retry/timeout/buffer, proxy, Editor fields, context-menu items, Site Manager fields, completion actions, checksum algorithms, widget variants and the language list are all "unverified" or "contents unknown". No APK was installed or its strings dumped, which is the only method that closes these gaps. One factual error (Play update date) and one case where the team's own source answered a row it left "unverified". |
| team2_idm_1dm.md | **ACCEPTED WITH CONDITIONS** | Strong vendor sourcing; 26 of 30 checks held. Conditions: fix four errors below, add the intent and torrent details the team's own sources contain, resolve the IDM rows written from memory (batch dialog, menus, context menu, connection dropdown), and settle the free-tier limits of 1DM. |
| team4_android.md | **ACCEPTED WITH CONDITIONS** | The nine open-source apps are very well covered and every string/manifest claim I tested was correct; 22 of 26 checks held. Conditions: fix four errors below, re-scope the "no app has a widget or quick-settings tile" statement, and deepen the closed-source apps (FDM, Turbo DM, Snaptube, VidMate, Videoder, TubeMate) which rest on one or two third-party pages each. |

Totals: **82 claims checked, 11 failed**, plus 1 that could not be checked either way (Team 1: 3 failed; Team 2: 4 failed and 1 uncheckable; Team 4: 4 failed).

---

## 2. Spot-check table

Verdict key: V = verified; W = wrong; N = source does not say this; U = unreachable or not shown.

### 2.1 Team 1 (ADM)

| # | Claim in report | Source checked | Verdict |
|---|---|---|---|
| 1 | 100M+ installs, 4.4 stars, about 1.0M reviews | Play listing (en) | V |
| 2 | Publisher "admtorrent", individual developer in Kazakhstan | Play listing (en) | V |
| 3 | Play "last updated" Aug 22, 2026; 14.0.43 on Play in August | Play listing (en and ru) | **W**: both show 9 Nov 2026 |
| 4 | Up to 5 files at once, 16 parts per file | Play listing, APKMirror 12.3 | V |
| 5 | Data-safety form: may share data, not encrypted, cannot be deleted | Play listing | V |
| 6 | Official site: MP3/MP4 interception, YouTube unsupported, AppGallery link | advancedapp.kz | V (site still says 3 files / 9 parts, as the team notes) |
| 7 | Privacy policy names six SDK vendors; error log data | advancedapp.kz policy | V |
| 8 | 6.3.5: Checksum, Scheduler and Downloading in Editor; Start all / Change all; Use system alarm; Auto-cancel large; Apply sorting; Delete duplicates | APKMirror 6.3.5 | V |
| 9 | 6.2.4: API Intents, export to txt, two battery warnings, right menu, sort by time/category | APKMirror 6.2.4 | V |
| 10 | 6.4.0: speed graph, summary progress, size units, command buttons, colour presets, browser in system list | nokiapoweruser | V |
| 11 | 7.5: quick-settings tile, notification channels, disable browser from system | APKMirror 7.5.2 | V |
| 12 | 7.22o: clear cookies/history/cache, tabs-only browser menu, notification priority / lock screen / clear on exit | APKMirror 7.22o | V |
| 13 | 8.5: clipboard auto-capture and Wi-Fi switching removed on Android 10, auto dark theme | APKMirror 8.5 | V |
| 14 | 10.0.8 added torrent support | APKMirror 10.0.8 | V |
| 15 | 10.5.2c: Help menu, Buttons in menu, torrent folder, browser upload; rows 81 and 85 on seeding | Aptoide | V for the listed items, but **N for row 85**: the same page says seeding can be applied to all or single torrents and upload speed adjusted, yet row 85 lists "upload cap" as found nowhere |
| 16 | Media sniffer, m3u8, MPEG-DASH, TS to MP4 | APKMirror 12.3 | V |
| 17 | 14.0.44 current; newest build needs Android 10 | Uptodown | V |
| 18 | Autostart after boot, on-top window, developer advice to share a page to ADM Browser, Pro lost on phone change | Play listing (ru) | V |
| 19 | Speed graph, app-level scheduling only, USD 4 ad removal, banner ad | GuidingTech | V |
| 20 | Wait for Wi-Fi above a size, statistics, Smart download | MakeUseOf | V |
| 21 | Select all / Start all / Stop all / Delete all, Done counter, Multisite, exit on completion | mawahtsapp tutorial | V |
| 22 | Per-download threads and speed, start/stop all from notification, browser fallback for non-direct links | afd-techtalk | V |
| 23 | Speed mode "Smart / Maximum" | techmanly | V |
| 24 | 6.1.1: light theme default, dark theme option, floating button toggle | APKMirror 6.1.1 | V |
| 25 | Overlay needs "Draw over other apps" | APKMirror 7.6 | V |
| 26 | SD-card access "for Android 5/6/7" | Play listing, APKMirror 12.3, Softpedia, Trashbox | **N**: all four say Android 5 and 6 only; S25 (the team's source for "7") was not re-read |

### 2.2 Team 2 (IDM and 1DM)

| # | Claim in report | Source checked | Verdict |
|---|---|---|---|
| 1 | IDM 6.43 build 18, 4 Nov 2026 | IDM news page | V |
| 2 | 6.42 line ran Nov 2023 to May 2026, build 64 | IDM news page | V |
| 3 | 32 connections added in 6.18 build 8 | IDM news page | V |
| 4 | Per-download speed limit in 6.07 | IDM news page | V (build 7) |
| 5 | SOCKS in 6.07 build 16 | IDM news page | V (also listed under 6.08 beta 3) |
| 6 | Retry limit per file; failed file to queue end; last file retried every 30 s | IDM scheduler page | V |
| 7 | Post-queue actions; sleep/hibernate in 6.28 build 8; not run on manual stop | IDM scheduler and news pages | V |
| 8 | I-116: "Unlimited user-created queues", confirmed | IDM scheduler page | **N**: no limit is stated; "unlimited" is an inference |
| 9 | I-139: Delete Completed only in registered versions | IDM "using" page | V |
| 10 | Eight command-line switches | IDM command-line page | V |
| 11 | Licence prices 11.95 / 24.95 / 9.95 / 19.95 USD | IDM buy page | V |
| 12 | Speed limiter applies per download | IDM FAQ functions11 | V ("off by default" is implied, not stated) |
| 13 | 30 named languages, four auth schemes, named scanners, 8x vs 5x claim | IDM features page | V |
| 14 | Subtitles via SRT / VTT / `*` in panel file types | IDM FAQ video16 | V |
| 15 | No BitTorrent, "legal reasons" | IDM FAQ functions4 | V |
| 16 | I-110: batch add from clipboard, "likely", on the strength of a "Clipboard Links" nav link | IDM clipboard_links page | **N**: that page describes clipboard monitoring of a single URL, not a batch list |
| 17 | I-149: toolbar includes a Grabber button | IDM "using" and "main" pages | **N**: neither page lists it |
| 18 | I-131: predefined categories include General and Compressed | IDM "using" and "main" pages | Partly: vendor pages name Music, Video, Programs, Documents "etc."; the other two rest on Softpedia, not re-read |
| 19 | 1DM 20.0 on 15 Oct 2026; previous 18.2 on 8 Apr 2025 | 1DM+ changelog | V |
| 20 | Intent API: schemes, VIEW intent, headers, cookies, referer, UA, flags | 1DM FAQ | V (several keys omitted, see section 4) |
| 21 | HLS key and IV via URL parameters | 1DM FAQ | V |
| 22 | 1DM+: 30 downloads, 32 parts, proxy with auth, global and per-download limiter, MD5 | Play listing 1DM+ | V |
| 23 | Refund within 15 days | 1DM FAQ | V |
| 24 | "1DM listing says updated 14 Oct 2026" | Play listing 1DM | **W / not reproduced**: page shows 7 Apr 2025, same as 1DM+ |
| 25 | 1DM+ price 3.99 USD | Play listing 1DM+ | U: price not shown in the fetched page |
| 26 | Lite: scheduler in 13.0.5, 10 concurrent in 13.0.1, per-domain parts in 5.6.1, force check in 15.2 | 1DM Lite changelog | V |
| 27 | PeX toggle 15.9, info-hash 15.0, tracker options 17.0 | 1DM+ changelog | V |
| 28 | Up to four tiles with custom icon and label | 1DM+ changelog | V |
| 29 | 1DM 50M+ installs, 4.5 stars, about 597K reviews | Play listing 1DM | V (now 4.6 and about 594K; normal drift) |
| 30 | Wake lock, Wi-Fi lock, combine notifications, parts and downloads settings | 1DM FAQ | V |

### 2.3 Team 4 (other Android apps)

| # | Claim in report | Source checked | Verdict |
|---|---|---|---|
| 1 | Download Navi: timeout in ms, retries (0 = none), speed limit per piece in KiB/s, replace duplicates, pre-allocate | raw strings.xml | V |
| 2 | Navi: battery threshold, custom percentage, charging only, roaming, keep CPU awake, autostart | raw strings.xml | V |
| 3 | Navi: date-added filter, five sort keys, LED colour, pending notification, Black theme | raw strings.xml | V |
| 4 | Navi: ftp scheme, share target, app shortcut, leanback | raw AndroidManifest.xml | V |
| 5 | Navi: default 3 active, max 16 pieces | README | V |
| 6 | Navi 1.6.2 on 19 Mar 2022; RAR removed; archive formats; HTTP 307 | F-Droid | V |
| 7 | Gopeed: PROCESS_TEXT, gopeed scheme, VIEW_DOWNLOADS, SEND_MULTIPLE, magnet | raw AndroidManifest.xml | V |
| 8 | Gopeed: ed2k, FTP TLS modes, webhooks, MCP, GitHub mirrors, listen for URL update, seed ratio; no speed limit or scheduler strings | raw app_en.arb | V |
| 9 | Gopeed: 2.0 beta, FFI core, BitTorrent feature list | README | V |
| 10 | Aria2App: SSID conditions, Samba, Metalink, SFTP and magnet schemes | raw strings and manifest | V |
| 11 | YTDLnis: lrclib lyrics, PO token, observe sources, alarm fallback, download delay, terminal | raw strings.xml | V |
| 12 | YTDLnis: "Display over apps" option | raw strings.xml | V |
| 13 | Seal: cellular prompt, SponsorBlock, private directory, aria2c, force IPv4 | raw strings.xml | V |
| 14 | NewPipe: metered interrupt, max retries, hash | raw strings.xml | V |
| 15 | GigaGet: MD5/SHA1, list/grid switch, video detector | raw strings.xml | V |
| 16 | LibreTube: external download provider, concurrency limit | raw strings.xml | V |
| 17 | Ghost Downloader 3: protocols, TLS fingerprint, aria2 RPC, mid-download URL change | README | V |
| 18 | Ghost Downloader 3: "Android 11+ arm64" | README | **W**: README states Android 9.0+, arm64-v8a |
| 19 | FDM: 1M+ installs, 4.8 stars, 10x claim, torrents, file priorities, expired links, no YouTube | Play listing | V |
| 20 | FDM Play listing updated 31 Jul 2026 | Play listing | **W / stale**: shows 21 Sep 2026 |
| 21 | FDM "pause slow downloads so others go first", confirmed from 2026 What's New | Play listing | **N**: current What's New says only stability improvements; no trace of the setting |
| 22 | FDM: Fast / Moderate / Slow modes, seeding off, 20+ languages | GuidingTech | V |
| 23 | Turbo DM: multi-network boost, MD5/SHA1/SHA256, 8.05 on 29 Aug 2024, five languages | APKMirror | V |
| 24 | Loader Droid: 3 threads, link replacement, per-link network type, schedule, themes | CafeBazaar | V |
| 25 | AB DM: QR scan, wildcard batch, PAC and bypass list, DNS, per-host rules, sparse files, `.part`, dynamic parts, weekday scheduler, three notification sounds | raw en_US.properties | V |
| 26 | Chrome "download later" dialog, confidence "confirmed" | Report's own source (a 2020 article on an experimental flag) | **N for present-day Chrome**: the source proves a 2020 flag only; the row must be "likely (historical)" |

Also verified in passing: none of the manifests I pulled (Navi, Gopeed, Aria2App, YTDLnis, Seal) declares a quick-settings tile service or an app widget, which supports Team 4's statement for the open-source group.

---

## 3. Errors to correct

**Team 1**

1. Play "last updated" is 9 Nov 2026, not 22 Aug 2026. The statement that Play was at 14.0.43 in August needs re-checking against that date.
2. Row 85 lists "upload cap" among items found in no source. The team's own source S14 states that with seeding enabled the user can seed all or individual torrents and adjust upload speed. Split row 85 and move those two items to "confirmed".
3. Row 115 says SD-card access covers Android 5/6/7. Four first- and second-party pages say Android 5 and 6. Either show the "7" source text or correct it.
4. Overview lineage lists "3.5.6 (2016), 5.0.9 (2015)", a lower version dated later than a higher one. Re-check both dates.
5. Row 179 calls the language list unverified. Uptodown gives a count (English plus 23 others); record it and obtain the names.
6. Row 81 does not say where Force check and Announce live. S14 places them in the context menu of a running torrent.
7. The "Current version" row should say that Uptodown's dates are unreliable (its version list is out of order: 14.0.38 dated 2025 between two 2026 builds; Softpedia dates 14.0.21 to Jan 2023, Uptodown to Aug 2023).

**Team 2**

8. I-116: replace "Unlimited user-created queues" with "additional queues can be created; no limit stated", confidence "likely" for unlimited.
9. I-110: the cited nav link leads to a page about clipboard URL monitoring. Downgrade to "unverified" until a real source for a clipboard batch dialog is shown.
10. I-149: remove "Grabber" from the vendor-documented toolbar list or cite a source for it.
11. B1 "Play listing dates": the free 1DM listing showed 7 Apr 2025 when I read it, not 14 Oct 2026. Re-read and record the date and the version actually offered.
12. I-015: "off by default" is not stated on the cited page; mark that part "likely".
13. The 1DM FAQ refers to version codes 20262 and 30262 for the new external service, while the report gives 20257 and 30257 as current. A newer build than the changelog's 20.0 exists or the FAQ runs ahead; state which.
14. I-131: mark "General" and "Compressed" as third-party sourced.

**Team 4**

15. Ghost Downloader 3 minimum is Android 9.0, not 11.
16. FDM listing date is stale (21 Sep 2026 seen).
17. FDM "pause slow downloads so others go first": downgrade from "confirmed" to "unverified" unless the What's New text is archived somewhere; it is also promoted in section 22 as a standout feature on that single reading.
18. Chrome "download later" and "show download-later on Wi-Fi": downgrade to "likely (2020 flag; current state unknown)". Board member recollection — unverified: the flag was later removed from Chrome.
19. Sections 22 and 24 say a quick-settings tile and a modern widget are offered by no app examined and list them as candidate differentiators. True inside Team 4's scope, but ADM has both (Team 1 rows 134, 135) and 1DM has up to four tiles (Team 2 D-086). Add that cross-reference so the merged baseline does not treat them as novel.

---

## 4. Missing features found (to merge into the baseline)

All rows below come from a page or file I read in this review. Anything from memory is in section 5 instead.

| # | Feature | App | Description | Source URL | Confidence |
|---|---|---|---|---|---|
| 1 | Intent contract: add a download | ADM | A third-party app targets component `com.dv.adm` / `com.dv.adm.AEditor` with a VIEW intent and string extra `com.dv.get.ACTION_LIST_ADD` holding the URL, the literal separator `<info>`, then the file name. Closes Team 1 row 40 and open question 6 | https://github.com/aniyomiorg/aniyomi/blob/main/app/src/main/java/eu/kanade/tachiyomi/data/download/anime/AnimeDownloader.kt | confirmed (working integrator code; not vendor documentation) |
| 2 | Intent contract: target folder | ADM | Same intent accepts `com.dv.get.ACTION_LIST_PATH` with the destination folder | same as #1 | confirmed (integrator code) |
| 3 | Intent contract: request headers | ADM | Same intent accepts a Bundle under `android.media.intent.extra.HTTP_HEADERS`. The integrator rewrites "http" inside header values before sending, which suggests ADM mis-parses URLs inside headers | same as #1 | confirmed (key); likely (parsing quirk) |
| 4 | Selectable as external downloader | ADM, 1DM | Media apps offer a setting where the user picks ADM or 1DM by package name as the external downloader, so "being a hand-off target" is an expected role | same as #1 | confirmed |
| 5 | Seeding scope | ADM | With seeding enabled, seed all torrents or chosen individual torrents | https://adm.en.aptoide.com/app | confirmed |
| 6 | Upload speed control | ADM | Upload speed for seeding can be adjusted | https://adm.en.aptoide.com/app | confirmed (range unknown) |
| 7 | Torrent context-menu actions | ADM | Force check and Announce are offered in the context menu of a running torrent | https://adm.en.aptoide.com/app | confirmed |
| 8 | Interface languages | ADM | 24 languages (English plus 23) | https://advanced-download-manager.en.uptodown.com/android | likely (store metadata; names not listed) |
| 9 | Web-link intent | 1DM | An `intent:` URL in a web page with scheme `idmdownload` or `1dmdownload`, a package name and `S.title` for the file name starts a download from any browser | https://www.apps2sd.info/idmp/faq | confirmed |
| 10 | Named extras | 1DM | `extra_filename`, `extra_cookies`, `extra_referer`, `extra_useragent`; headers accepted under four alternative keys (`headers`, `request`, `android.media.intent.extra.HTTP_HEADERS`, `extra_headers`) as a Bundle or alternating string array | https://www.apps2sd.info/idmp/faq | confirmed |
| 11 | Multi-file intent keys | 1DM | `video_list`, `subs`, `url_list` (each with a parallel file-name array) and `url_list_delimited` with a configurable delimiter, newline by default | https://www.apps2sd.info/idmp/faq | confirmed |
| 12 | Open-browser intents | 1DM | Three callable browser entry points: normal, incognito, and "follow user preference", each taking a page URL | https://www.apps2sd.info/idmp/faq | confirmed |
| 13 | Start-all / pause-all service actions | 1DM | `<package>:action_start_all` and `<package>:action_pause_all`; newer builds expose them only through a separate external service that must be started as a foreground service on Android 8+; equivalent `am` shell commands documented | https://www.apps2sd.info/idmp/faq | confirmed |
| 14 | Always contact all trackers | 1DM | Torrent option added in 17.0 | https://www.apps2sd.info/idmp/changelog.html | confirmed |
| 15 | Fetch trackers from a URL | 1DM | Tracker list can be loaded from a URL (17.0) | https://www.apps2sd.info/idmp/changelog.html | confirmed |
| 16 | Magnet from page preview | 1DM | Magnet links can be downloaded from the web-page Preview (15.4) | https://www.apps2sd.info/idmp/changelog.html | confirmed |
| 17 | Download limit inside scheduler | 1DM | Scheduler gained a download-limit option alongside its separate retry option (15.0) | https://www.apps2sd.info/idmp/changelog.html | confirmed |
| 18 | Sort in torrent file details | 1DM | Sort option on the torrent file-details screen (18.0) | https://www.apps2sd.info/idmp/changelog.html | confirmed |
| 19 | Safe torrent removal | 1DM | Remove deletes only the torrent's own files; leftover `.parts` file cleaned after move; a storage error no longer leaves the torrent active (20.0) | https://www.apps2sd.info/idmp/changelog.html | confirmed |
| 20 | Free-tier concurrency | 1DM (free) | 10 simultaneous downloads. Upgrades Team 2's "unverified" row | https://www.makeuseof.com/tag/android-download-manager-apps/ | likely |
| 21 | Post-download interstitial (anti-feature) | 1DM (free) | A full-screen ad of about 10 seconds after a download finishes | https://www.guidingtech.com/best-download-managers-for-android/ | likely |
| 22 | Credentials in clipboard prompt | IDM | The dialog raised by clipboard monitoring lets the user enter a login when the server needs one | https://www.internetdownloadmanager.com/support/clipboard_links.html | confirmed |
| 23 | Drop links on main window | IDM | Links dragged from a browser can be dropped on the main window as well as on the drop target; the target can be re-shown from the main or tray menu | https://www.internetdownloadmanager.com/support/drag_and_drop.html | confirmed |
| 24 | Queue membership rules | IDM | Finished files can be moved only into synchronization queues; order and content changes save at once, other changes on Apply | https://www.internetdownloadmanager.com/support/idm-scheduler/idm_scheduler.html | confirmed |
| 25 | One-file-per-site recipe | IDM | Vendor pattern for single-connection hosts: a dedicated queue set to one file at a time plus a one-connection exception for the host | https://www.internetdownloadmanager.com/support/idm-scheduler/idm_scheduler.html | confirmed |
| 26 | Live stream recording on Android | Ghost Downloader 3 | Records live M3U8 streams on Android and keeps downloading in the background | https://github.com/XiaoYouChR/Ghost-Downloader-3 | confirmed |
| 27 | CLI and self-hosted web UI | Gopeed | README lists a command-line client and a self-hosted web interface besides the REST API; neither is in Team 4's Gopeed rows | https://github.com/GopeedLab/gopeed | confirmed (Android relevance: remote control target) |
| 28 | Shutdown on completion, per download and per queue | AB Download Manager | Per-download and per-queue option to shut the system down on completion or at the queue's scheduled end, with a warning that can be cancelled or triggered at once. Team 4 excluded it as desktop-only; the pattern (cancellable post-action warning) belongs in the baseline | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed (strings); Android applicability unverified |
| 29 | Completion dialog toggle, global and per download | AB Download Manager | "Show download completion dialog" exists as a global setting and as a per-download override | same as #28 | confirmed (strings) |
| 30 | Promoted-notification permission | YTDLnis | Manifest requests `POST_PROMOTED_NOTIFICATIONS`, the permission behind the newer prominent ongoing-progress notifications | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/AndroidManifest.xml | confirmed (declared); behaviour in app unverified |
| 31 | Foreground-service typing choices | YTDLnis, Seal, Gopeed | YTDLnis and Seal declare `specialUse` foreground services (YTDLnis also `dataSync`); Gopeed declares `dataSync`. None of the manifests I pulled declares the user-initiated-jobs permission. Relevant to the time-limit problem Team 4 raises | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/AndroidManifest.xml ; https://github.com/JunkFood02/Seal/blob/main/app/src/main/AndroidManifest.xml ; https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |

**31 missing features added.**

---

## 5. Board member recollection — unverified

None of the following was found in a source during this review. Each line is a hypothesis for the team to test on a device, not a finding. Do not merge into the baseline.

- ADM Settings > Downloading is recalled to include retry count, pause between retries, connection timeout and buffer size. Board member recollection — unverified.
- ADM Settings > Torrent is recalled to include port, DHT, local peer discovery, port mapping, encryption, connection limits, sequential download and upload limit. Board member recollection — unverified (only the upload-speed item is now sourced, row 6 above).
- ADM Editor is recalled to offer folder, threads, speed, login/password and User-Agent per download; Site Manager profiles are recalled to hold the same fields per host. Board member recollection — unverified.
- ADM context menu is recalled to include open, open with, restart, edit, copy link, share, move in queue, properties and remove with file. Board member recollection — unverified.
- ADM Pro package ID `com.dv.adm.pay`. Board member recollection — unverified (page unreachable for me as well).
- IDM Tasks menu "Add batch download" with an asterisk template, numeric or letter range and wildcard width; export to an `.ef2` file; connection dropdown values 1, 2, 4, 8, 16, 24, 32; context-menu items Redownload and Move/Rename. Board member recollection — unverified. This matches what Team 2 already holds as unverified; no vendor help page that I fetched (main, add URL, clipboard, drag and drop, options old and new) documents any of it.
- Chrome removed the "download later" flag after 2020. Board member recollection — unverified.

---

## 6. Contradictions

**Between reports**

1. Widget and quick-settings tile. Team 4 (sections 22, 24) presents both as absent from every app examined and as differentiators. Team 1 confirms ADM has a home-screen widget, a tile and app shortcuts; Team 2 confirms 1DM has up to four configurable tiles. The merged baseline must treat these as existing features.
2. DVGet. Team 1 describes it as a probably separate build still distributed on 4PDA alongside ADM. Team 4 describes it as the ADM author's earlier app, version 5.1.1, last updated April 2016. Both cannot be the current picture; neither team read 4PDA.
3. 1DM concurrency. Team 1 (limitations, item 16) says 1DM allows "10 or more". Team 2 says the free limit is unverified, Lite is 10 and Plus is 30. MakeUseOf supports 10 for the free app.
4. Per-file scheduling in ADM. Team 4 (section 24) repeats the GuidingTech view that ADM schedules only the whole app. Team 1 row 44 cites the 6.3.5 changelog, which adds a Scheduler option inside the Editor. The vendor changelog outranks the review; the reviews may describe a regression. Needs a device.
5. 1DM torrents. Team 4 cites a complaint that 1DM lacks seeding rules, trackers and peers. Team 2 confirms tracker editing, default tracker lists, PeX and IP filter, with seeding unknown. Tracker control exists; seeding remains open.
6. Hidden or private downloads. Team 4 says hidden/encrypted downloads appear "nowhere else in this group" besides DAP. Team 2 confirms 1DM has a hidden folder, and Team 4's own Seal section lists a private directory.

**Inside Team 1**

7. Row 44 (per-download Scheduler, likely) against limitation 8 (only whole-app scheduling). Flagged by the team but unresolved.
8. Row 24 says link refresh is not a named feature, while row 23 describes the same outcome through the browser fallback. State clearly that there is no "update link" action on an existing item, or that this is unknown.
9. Overview says Pro is historically a separate paid app and now an in-app purchase; open question 15 notes that the Play listing shows no in-app purchases. My fetch also showed none. The purchase path is therefore unconfirmed, yet row 185 is "confirmed".
10. Version lineage date order (error 4 above).

**Inside Team 2**

11. I-116 says both "unlimited" and "no limit stated".
12. D-118: the store says the scheduler is Plus-only while the Lite changelog adds a scheduler in 13.0.5. The team flags this; it stays open.
13. D-134: hashes are shown as a Plus listing item and also in the Lite changelog; tier unclear.
14. I-005 gives both "16 or 32 on broadband" and "stay at 4 to 8" as vendor advice, from the new FAQ and the old manual. Mark the second as obsolete.
15. A1 marketing claim 8x against 5x on the same vendor page. Correctly reported; keep as is.

**Inside Team 4**

16. Header says 642 rows with 22 unverified, yet several whole apps (Xiaomi downloader, Via, other clones) are single "not verified" rows; the count overstates coverage of the closed-source group.
17. Section 22 credits FDM with a setting (pause slow downloads) that rests on one unreproducible reading.
18. Magdalm row repeats a source that contradicts itself on torrent support; the row picked one side without saying so.

---

## 7. Judgement on "unverified" rows

**Upgrade**

| Report | Row | New status | Basis |
|---|---|---|---|
| Team 1 | 40, 172 (intent parameters) | confirmed (integrator code) | Section 4 rows 1 to 3 |
| Team 1 | 85, part: upload cap; seeding scope | confirmed | Aptoide description |
| Team 1 | 179 language list | likely, count 24 | Uptodown |
| Team 1 | 13 per-download speed and threads | confirmed | Vendor listing ("fine-tuning for each download") plus afd-techtalk |
| Team 1 | 143 start/stop all from notification | likely stays; add vendor "command buttons" as the confirmed part | 6.4.0 changelog |
| Team 2 | B1 free 1DM simultaneous limit | likely, 10 | MakeUseOf |
| Team 2 | D-118 scheduler in Lite | confirmed for Lite 13.0.5 | Lite changelog |

**Keep as unverified, device test required**

- Team 1: rows 24, 47, 48, 65, 70, the rest of 85, 163, 164; contents of 80/151; rows 54 (presets), 93 (action list), 97 (profile fields), 18 (algorithms).
- Team 2: I-006, I-017, I-109, I-130, I-145, I-146, I-171, I-203, D-031, D-111.
- Team 4: FDM settings row; Turbo DM scheduling; Loader Droid charging rule and Pro limits; AB DM browser-extension use on Android.

**Drop from the baseline**

- Team 1 row 28 (FTP) and row 116 (USB storage): single tertiary encyclopedia page, no vendor support in any listing I read. Drop unless a device test shows them.
- Team 1 row 180 (RTL quality): same weak source.
- Team 1 overview claim of iPhone/PC availability: already judged false by the team; remove rather than carry.
- Team 2 I-025 (Download Logic Optimizer): third-party marketing phrase, no vendor trace.
- Team 4 "Other clones" rows (IDM: Download Manager, Download Manager Pro, Download Manager Accelerator, Fast Download Manager), Loader Droid "Music Library", UC "built-in cloud storage", InsTube and Unchained rows: no first-party evidence and no design value.
- Team 4 Chrome parallel-downloading flag: keep only as a historical note.

---

## 8. Remediation orders

**Team 1 (ADM) — re-research in full; this is the blocking item**

1. Install ADM 14.0.44 (and the 13.0.x legacy line) on a real device or emulator. Capture every screen: all Settings sections, the left and right drawers, the Editor in single and multi-link mode, Site Manager profile editor, connection-type profile editor, the long-press context menu for an HTTP item and for a torrent, Properties for both, the bottom bar, the browser menus and its settings, the widget picker, the tile, the app shortcuts, and every notification with its action buttons. Record each option name, default and value range.
2. In parallel, pull the APK and dump `strings.xml` (English and Russian) and the manifest. Deliver the full permission list, the language list, every intent filter, exported component and receiver. This single step answers open questions 1, 2, 3, 5, 8 and 9.
3. Answer explicitly, yes or no with the screen name: proxy; retry count and interval; connection timeout; buffer size; per-download login/password; per-download headers, referer and cookies; "update link" on an existing item; torrent port, DHT, local discovery, encryption, connection limits, sequential download, share-ratio or time limit, tracker editing; stream quality picker; incognito, desktop mode, search engine and home page in the browser; checksum algorithms; backup file format.
4. Test the intent contract in section 4 rows 1 to 3 with `adb shell am start`, and record any further extras found in the decompiled Editor activity.
5. Obtain the 9.x to 14.0.x changelog by a human reading of APKMirror and the two 4PDA threads in a normal browser. State when 3 became 5 downloads, when 9 became 16 parts and when the media sniffer arrived.
6. Resolve DVGet against Team 4's account, and the Pro purchase path (separate package or in-app; current price).
7. Apply corrections 1 to 7 from section 3.

**Team 2 (IDM / 1DM)**

8. Install the IDM 6.43 trial. Capture the Tasks, File, Downloads, View and Help menus, the item context menu, the batch-download dialog, the export formats, the Connection tab dropdowns, the Sounds tab event list, the speed-limiter dialog and the progress-dialog tabs. This closes every IDM row written from memory.
9. Read the vendor pages not in the source legend: grabber Action dialog, FAQ entries on other operating systems, adding a category, clearing URL history, virus-scanner setup, grabber with video sites, password requests, preventing takeover, and "small HTML file instead of the real file".
10. Install 1DM free and 1DM+ 20.0. Record the free-tier limits (downloads, parts, scheduler, proxy, per-download limiter, hashes), the full Torrent settings screen (seeding, DHT, encryption, sequential, upload limit) and whether FTP links work.
11. Add section 4 rows 9 to 21 and apply corrections 8 to 14.

**Team 4 (other Android apps)**

12. Apply corrections 15 to 19.
13. Install FDM and Turbo DM and capture their settings trees; both are live competitors covered by a store listing and one review each.
14. For Snaptube, VidMate, Videoder and TubeMate, either obtain first-party material or mark the sections "third-party claims only" in the header so the row count is not read as verified coverage.
15. Read the top-voted open issues of Gopeed, AB Download Manager, Seal and YTDLnis by hand to fill the "most-requested features" gap the team reports.
16. Add section 4 rows 26 to 31, and add a note under Gopeed and AB Download Manager on which shared strings are active in the Android build.

**All three teams**

17. Re-date every store figure on the day of delivery; three "last updated" values in these reports did not match what the stores showed today.
18. Where a row's confidence is "confirmed" on the strength of a third-party page, relabel it "likely"; each team's own legend already requires this.
