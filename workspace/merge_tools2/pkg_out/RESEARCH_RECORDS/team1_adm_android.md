# Team 1 research: ADM — Advanced Download Manager for Android (com.dv.adm)

Research date: 2026-11-18. Research-only phase; no code. **Revision 3 (APK-based round; revision 2 was the remediation round after Board review A).**

**Status after revision 3.** The client supplied the ADM APK (com.dv.adm 14.0.38, versionCode 140038, minSdk 26, targetSdk 34). Its 566 own UI strings (576 with URLs and labels), the manifest, the XML resources, the decoded layouts and the string/number constants of the app's own classes (`com.dv.get.*`) were read as data; nothing from the APK was executed. Section 2A is the result: 553 rows organised by screen. This closes most of the former "needs a device walkthrough" list: every settings category and option name, the Editor and Site manager fields, context-menu actions, Properties rows, the complete status/error message list, torrent settings with defaults, proxy, retry and pause options, checksum algorithms, widget, tiles, shortcuts, permissions, intent filters and the bundled SDKs. Version caveat: the APK is 14.0.38 (October 2024 on mirrors); the latest release is 14.0.44 (November 2026, release notes "Fixed bugs"), so later changes are not covered. Where an earlier row in sections 1-3 disagrees with section 2A, section 2A wins.

**Status after remediation.** The Board rejected revision 1 as the baseline because no settings screen was read from the app itself. That is still true. In this round every remote route was tried again and most are closed to this environment: the official site's inner pages (FAQ, Russian page) returned errors, advdownload.com and GitHub HTML pages refuse automated readers, the Wayback Machine is blocked, APKMirror refused every 9.x-14.x release page again, APKPure/4PDA/AppBrain stayed unreachable, and the Crowdin translation project (`crowdin.com/project/comadm`) exists but exposes no source files or strings to a visitor. What this round did achieve: the Board's seven corrections are applied, the intent contract was read from integrator source code, the seeding rows were split and confirmed, the Play date, in-app purchase flag and minimum Android versions were re-read, and a candidate language list was found. No new settings screen content was obtained. Section 4 lists every screen that still needs a device walkthrough or APK string dump.

**How to read this report**

- Confidence levels: **confirmed** = stated by the developer (store listing, official site, developer changelog as mirrored on APKMirror/Aptoide) or by two independent sources; **likely** = stated by one third-party source, or a reasonable reading of a terse developer line; **unverified** = not found in any source fetched in this session (either analyst recall of the app or a claim from a low-quality source). Unverified rows must be checked on a real device before they are relied on.
- Free/Pro: the developer's own listing says the only stated difference is that Pro removes ads. "Free" below means "available in the free build"; all such features are also in Pro.
- Sources are cited by ID (S1...S45); the full URL list is in section 5. The research was done with WebSearch/WebFetch only. No APK was installed or decompiled, so individual setting names and value ranges are mostly known from changelog lines and tutorials, not from the settings screens themselves.
- Research limits that affect completeness: (a) the shared web-search budget ran out after about 22 searches, (b) 4PDA (both ADM threads), AppBrain, Amazon Appstore, Huawei AppGallery, CafeBazaar, APKPure and the Google Play page of the Pro app could not be fetched, (c) APKMirror throttled most per-version release pages, so the changelog between 8.5 and 14.0.x is thin (only 10.0.8, 10.5.2c, 12.3 and 13.0.8 were read).

---

## 1. Overview

| Item | Finding | Source | Confidence |
|---|---|---|---|
| Product | Advanced Download Manager (ADM), Android download manager with built-in browser, media sniffer and torrent client | [S1] [S15] | confirmed |
| Package | `com.dv.adm` | [S1] | confirmed |
| Developer / publisher names over time | "DimonVideo" / "DimonVideo Tools" (2012-2016 era), "AdvancedApp" (APKMirror, Uptodown), "admtorrent" (current Play publisher name). Play "About the developer" lists an individual, with an address in Pavlodar, Kazakhstan. Official site advancedapp.kz, support mail advdman@gmail.com | [S1] [S22] [S25] [S28] [S29] | confirmed |
| First release | January 2012 (per a tertiary encyclopedia page); on Amazon Appstore since January 2014 | [S31] | likely |
| Current version | 14.0.44. Google Play shows "Updated on Nov 9, 2026" with the note "Fixed bugs" (re-read in this round; the Aug 22 date in revision 1 was wrong). Mirrors list 14.0.44 around Nov 15-17, 2026 and 14.0.43 around late Aug / early Sep 2026. Mirror dates are unreliable: Uptodown's list is out of order (14.0.38 dated Jul 2025 between 2026 builds, 14.0.37 dated Oct 2026) and Softpedia and Uptodown disagree on 14.0.21 (Jan 2023 vs Aug 2023) | [S1] [S28] [S46] [S47] | confirmed (version and Play date); mirror dates unreliable |
| Version lineage seen | 3.5.6 (date not established: one tertiary page says May 2016, which conflicts with a December 2015 review that tested 5.0.9, so treat the 3.5.6 date as unknown), 5.0.9 (reviewed Dec 2015), 5.1.2 (Dec 2016), 6.0.1-6.4.0 (Sep-Nov 2017), 7.x (2018-2019, "o" suffix builds such as 7.22o and 7.7.8o), 8.0-8.5 (Android 10 adaptation), 9.0 (Aug 2020), 10.0.8 (torrent support), 10.5.2c (Oct 2020), 11.x, 12.3-12.7 (2021), 13.0.4-13.0.8 (2022-2023, a small ~4 MB legacy line for Android 5+), 14.0.4-14.0.44 (2022-2026, Android 8+) | [S3] [S5] [S6] [S12] [S14] [S27] [S37] | confirmed |
| Minimum Android | 5.1.2: Android 4.0+. 13.0.x legacy line: Android 5.0+ (about 3.4-8.5 MB, last seen Dec 2023). 14.0.x up to 14.0.43: Android 8.0+ (target API 33 on 14.0.3x). 14.0.44: Android 10+ on two independent mirrors; one mirror lists its 32-bit (armeabi-v7a) build as Android 12.1+ | [S27] [S46] [S47] | confirmed (14.0.44 = Android 10: two mirrors); 32-bit 12.1+ claim: likely |
| Installs / rating | 100M+ installs, 4.4 stars from about 1.0M reviews on Google Play | [S1] | confirmed |
| Platforms | Android phones and tablets only. Stores: Google Play, Huawei AppGallery (link on official site), Amazon Appstore, plus APK mirrors. No iOS, desktop or web version exists in any store or vendor page read | [S15] [S19] | confirmed |
| Pricing | Free with ads. Vendor text: ads are removed by buying "Advanced Download Manager Pro". The Play listing shows both "Contains ads" and "In-app purchases" (re-read in this round), and reviewers describe an in-app ad-removal button, so the current purchase path is in-app. Whether a separate paid Pro package is still sold could not be checked (its Play page is unreachable; the package ID `com.dv.adm.pay` is recollection only) | [S1] [S2] [S3] [S20] | confirmed (in-app purchase exists); separate Pro package: unverified |
| Pro price points reported | About USD 1.99 (Play review, 2023); about USD 4 (GuidingTech); Rs 130 in India (2019 article). One-time purchase | [S1] [S17] [S32] | likely |
| Pro vs Free | Only stated difference: no ads. A blog's table claiming more threads, "full" scheduling and unlimited site profiles in Pro is not supported by any developer text | [S3] [S21] | confirmed / blog claim unverified |
| Sibling build (DVGet) | Facts only: a 4PDA thread is titled "DVGet (Advanced Download Manager)"; a 2024 Play reviewer mentions an "alternate version on 4PDA" offered by the developer; ADM's own intent extras use the prefix `com.dv.get`, which shows shared code. Team 4 reports DVGet as the author's earlier app (5.1.1, April 2016). Whether a current DVGet build is still maintained is unresolved; 4PDA could not be read by any team | [S2] [S48] | unverified (needs a human reading of 4PDA) |
| Companion browser extension | None found. Search results for an ADM extension only returned an unrelated Chrome extension of the same name and the AB Download Manager add-on | search results, no page | unverified (absence) |
| YouTube | Explicitly not supported "under the rules" (Play policy) | [S3] [S15] | confirmed |

---

## 2. Feature inventory

### 2.1 Download engine

| # | Feature | Detailed description (behaviour, limits, numbers) | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 1 | Simultaneous downloads | Up to 5 files at once in current versions (was 3 up to the 7.x era). User-adjustable count | Free | [S1] [S3] [S25] | confirmed |
| 2 | Multithreaded segmented download | Each file split into up to 16 parts in current versions (was 9 up to the 7.x era); parts merged at the end. Progress bar shows the individual parts | Free | [S3] [S33] [S24] | confirmed |
| 3 | Adjustable thread count | Global "max number of parts/threads" in Settings - Downloading; also adjustable per download | Free | [S23] [S24] | confirmed |
| 4 | Resume / pause / restart | Pause and resume any download if the server supports ranges; restart (re-download from zero) available | Free | [S3] [S44] | confirmed |
| 5 | Auto-resume after errors or connection loss | "Auto Resume" toggle, on by default; continues after network drop or app restart | Free | [S3] [S20] | confirmed |
| 6 | Background downloading | Runs as a foreground service with a persistent notification icon | Free | [S3] [S22] | confirmed |
| 7 | Large files | Files over 2 GB supported | Free | [S3] | confirmed |
| 8 | Parallel queue | Extra downloads wait in a queue until a slot frees up | Free | [S3] [S42] | confirmed |
| 9 | Smart download | "Smart download" toggle ("smart algorithm for increased speed"); tutorials advise leaving it on | Free | [S3] [S18] [S20] | confirmed (inner logic unknown) |
| 10 | Turbo mode | Named option for faster downloading; exact behaviour not documented | Free | [S3] | confirmed (behaviour unverified) |
| 11 | Mobile-network accelerator | "Boost downloader for 2G, 3G and 4G networks" | Free | [S3] | confirmed (behaviour unverified) |
| 12 | Speed limit, live | Maximum speed can be changed while downloads run. Tutorials describe speed presets (Low/Medium/Max, or "Smart/Maximum", or a "normal mode speed" toggle) | Free | [S3] [S23] [S38] | confirmed (preset names: likely) |
| 13 | Per-download speed and threads | Vendor listing promises "fine-tuning for each download"; a review states that each download's thread count and speed can be adjusted. An Arabic review adds per-download priority (that part: likely) | Free | [S3] [S24] [S21] | confirmed (priority: likely) |
| 14 | Pre-allocation | "Create an empty file" of full size before downloading to speed up writing | Free | [S3] [S32] | confirmed |
| 15 | Get file size and name | Option to fetch the size and a "beautiful" (cleaned) file name before the download starts | Free | [S3] | confirmed |
| 16 | Auto-add naming | File-name detection during Auto-add was improved in 8.5 | Free | [S12] | confirmed |
| 17 | Quick auto-add | "Quick autoadd": add a captured link without showing the Editor | Free | [S3] | confirmed (exact UI unverified) |
| 18 | Checksum | Editor advanced field "Checksum" with a Check action; algorithms MD5, SHA-1, SHA-256 (labels in Editor and Properties); messages "checksum calculation" and "checksum does not match" | Free | [S5]; ADM 14.0.38 APK (s711-s713, code constants) | confirmed from APK |
| 19 | Per-download Downloading options | Editor gained "Downloading" options per download (6.3.5) | Free | [S5] | confirmed |
| 20 | Duplicate detection | Import screen has "Delete duplicates"; an Arabic blog says the app warns when a file was already downloaded | Free | [S5] [S39] | confirmed / likely |
| 21 | Retry on failure | Per connection profile: "Maximum number of errors" (default 128) and "Pause after error" in seconds (default 16); status "too many errors" when exhausted; Auto-resume toggle | Free | ADM 14.0.38 APK (s220-s223, keys DOWN_ERRORS_*, DOWN_TIMEOUT_*) | confirmed from APK |
| 22 | Redirect handling | Follows redirects; users report "redirect" failures mid-download on some hosts | Free | [S1] | likely |
| 23 | Non-direct links open in browser | If a link returns a web page instead of a file, ADM opens it in the built-in browser to obtain a fresh link | Free | [S24] [S33] | confirmed |
| 24 | Link refresh | Exists: Editor "Refresh" action, statuses "link is outdated - need to refresh it" and "link has been refreshed"; the app remembers the source page of browser-added downloads and the Editor's Browser button reopens it to renew the link. "Edit" in the context menu reopens the item in the Editor | Free | ADM 14.0.38 APK (s015, s055, s056, s397, s107) | confirmed from APK (runtime flow unverified) |
| 25 | Mirrors / multi-source HTTP | No string, key or layout for mirrors in 14.0.38 | n/a | ADM 14.0.38 APK | confirmed absent in APK strings |
| 26 | Download statistics | "Detailed statistics on past downloads" per one review | Free | [S18] | likely |

### 2.2 Protocols and link sources

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 27 | HTTP / HTTPS | Core protocols; an https-link fix is recorded in 6.3.5 | Free | [S5] | confirmed |
| 28 | FTP | Not registered: the manifest handles only http, https, magnet, file and content; an "unsupported protocol" error exists. No FTP string anywhere | n/a | ADM 14.0.38 APK manifest | confirmed absent (manifest) |
| 29 | BitTorrent (.torrent) | Since 10.0.8 | Free | [S37] [S3] | confirmed |
| 30 | Magnet links | Added from Editor, clipboard, browser or file explorer | Free | [S3] | confirmed |
| 31 | HLS (m3u8) | Via the media sniffer in the built-in browser | Free | [S3] | confirmed |
| 32 | MPEG-DASH | Via the media sniffer | Free | [S3] | confirmed |
| 33 | Browser link interception | Registers "ADM Editor" as a handler in Android's "Complete action using" dialog for links tapped in browsers | Free | [S3] | confirmed |
| 34 | Share / Send target | "ADM Editor" appears in the system share sheet for links; long-press a link then Share | Free | [S3] | confirmed |
| 35 | Share page to ADM Browser | Developer advises using Share/Send from another browser to send a web page to ADM Browser | Free | [S2] | confirmed |
| 36 | Clipboard interception | Background service picked up copied links automatically; automatic interception was removed for Android 10+ in 8.5 because of the OS restriction. The Editor keeps an "Insert links from clipboard" button | Free | [S12] | confirmed |
| 37 | Add button | "+" opens the Editor; paste link, edit name, Start or Add (queue) | Free | [S22] [S34] | confirmed |
| 38 | Open .torrent from file managers | ADM registers as a handler for torrent files | Free | [S3] | confirmed |
| 39 | Disable Editor from system | Settings - Automation option so the Editor stops intercepting files system-wide (7.7) | Free | [S10] | confirmed |
| 40 | Intent API (announced 6.2.4) | Vendor changelog announces integration through intents. Contract as used by a shipping third-party app: explicit component `com.dv.adm` / `com.dv.adm.AEditor` (built as package name + `.AEditor`, so other `com.dv.adm*` packages work too), action VIEW, no data URI. See rows 186-189 for the extras | Free | [S6] [S48] | confirmed (integrator code, not vendor documentation) |
| 41 | Sniffed "social network accelerator" | Listing claims accelerated downloading from social networks and file-sharing sites | Free | [S3] [S15] | confirmed (marketing claim) |

### 2.3 Editor (add/edit download dialog)

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 42 | Link + file name fields | Link and editable name; buttons Start (download now) and Add (put in queue) | Free | [S22] [S34] | confirmed |
| 43 | Multi-link Editor | Several links can be inserted at once; "Start all" and "Change all" buttons act on the selected rows (6.3.5) | Free | [S5] | confirmed |
| 44 | Per-download Scheduler | Confirmed in 14.0.38: Editor advanced row "Scheduler" opens a per-download dialog (start time, stop time, mobile internet, Wi-Fi, silent mode, turn off scheduler, close program, system alarm clock) | Free | [S5]; ADM 14.0.38 APK (stub_expa edit_plan, dialog_plan) | confirmed from APK |
| 45 | Free-space display | Editor shows free space of the target SD card/folder | Free | [S26] | confirmed |
| 46 | Per-download advanced options | "Advanced (path, speed, etc.)": Path, Threads per download, Download speed, Upload speed, Category, Downloading flags, Scheduler, After finishing, Checksum, User-Agent, Proxy, each with its own enable checkbox; "Remember these settings" | Free | ADM 14.0.38 APK (layout stub_expa) | confirmed from APK |
| 47 | Authentication | Browser shows an "Authorization" dialog with username and password for HTTP auth. The Editor has no login/password field in its layout; an Authorization header can arrive through the intent headers bundle | Free | ADM 14.0.38 APK (s705-s707; AEditor constants) | confirmed (browser dialog); Editor field confirmed absent |
| 48 | Custom headers / referer / cookies per download | No visible fields except User-Agent. Code handles header names Cookie, User-Agent, Authorization and Referer coming from the browser or from the intent headers bundle | Free | ADM 14.0.38 APK (AEditor constants) | inferred from code strings |

### 2.4 Built-in browser ("ADM Browser")

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 49 | Multi-tab browser | Multiple tabs; from 7.22o the browser's left menu shows only Tabs with "Close all tabs" | Free | [S3] [S11] | confirmed |
| 50 | History | Browsing history | Free | [S3] | confirmed |
| 51 | Bookmarks | Bookmarks, with import/export (see backup) | Free | [S3] [S11] | confirmed |
| 52 | Send file to downloader | Links tapped in the browser are passed to the Editor | Free | [S3] | confirmed |
| 53 | MP3 / MP4 interception | Catches MP3 from "popular archives" and MP4 from video sites | Free | [S15] | confirmed |
| 54 | Custom User-Agent | Browser setting "User-Agent" with presets plus "Custom"; also per connection profile, per site and per download. Preset strings in code: Android Chrome WebView 121 (default), Chrome 18 Galaxy Nexus, Android 4.1 "DV Build/Donut", Chrome 88 Windows, Firefox 54, Safari 10 macOS, MSIE 10, Opera 12.17 | Free | ADM 14.0.38 APK (s700, s701, keys BROW_USER, BROW_USEM) | confirmed (setting); preset list inferred from code strings |
| 55 | Login-required sites | Browser used for sites that need a signed-in session before download | Free | [S2] | confirmed |
| 56 | File upload | Uploading files to websites through the built-in browser (10.5.2c) | Free | [S14] | confirmed |
| 57 | Top menu: Send and Open | Send (share) and Open (in another app) for the current page (6.4.0) | Free | [S7] | confirmed |
| 58 | Registered as a system browser | Browser added to the system list of browsers (6.4.0) | Free | [S7] | confirmed |
| 59 | Separate launcher icon | Setting to place a browser icon in the launcher (6.4.0) | Free | [S7] | confirmed |
| 60 | Disable browser from system | Settings - Browser - "Disable Browser from System" (7.5) | Free | [S8] | confirmed |
| 61 | Clear cookies / history / cache | Settings - Browser (7.22o) | Free | [S11] | confirmed |
| 62 | Left menu and selection mode | Browser left menu and item selection reworked in 6.2.4 | Free | [S6] | confirmed |
| 63 | Pop-up ad blocker | A Play reviewer values the browser's pop-up ad blocker | Free | [S1] | likely |
| 64 | Blank-page fix | Some sites rendered blank; fixed in 6.3.5 (indicates a WebView-based browser) | Free | [S5] | confirmed |
| 65 | Other browser options | Present: Desktop mode, Search system (Google, Bing, Yahoo, Baidu, Yandex), Dark web mode, Enable JavaScript, Load images, Save open tabs, Pop-up tabs with open mode, Block Ads with host sources, bookmark folders, address bar at bottom, Home button. Not present in strings: incognito/private mode, home page URL setting | Free | ADM 14.0.38 APK (section 2A, Settings > Browser) | confirmed from APK |

### 2.5 Media / streams

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 66 | Media sniffer | Detects streaming audio and video on pages in the built-in browser and offers them for download | Free | [S3] | confirmed |
| 67 | m3u8 download | HLS playlists downloaded as segments | Free | [S3] | confirmed |
| 68 | MPEG-DASH download | DASH streams downloaded | Free | [S3] | confirmed |
| 69 | TS to MP4 conversion | TS output converted to MP4 after completion | Free | [S3] | confirmed |
| 70 | Stream selection | Editor has a "Streams" chooser for a detected stream and a "converting file" status; no quality, audio-track or subtitle strings exist | Free | ADM 14.0.38 APK (s1003, s1005) | confirmed (chooser exists); contents unverified |
| 71 | YouTube | Not supported by policy | n/a | [S3] | confirmed (absent) |
| 72 | Embedded player capture from other browsers | Not possible; a top-voted review asks for it | n/a | [S1] | confirmed (absent) |
| 73 | DRM, subtitles, audio-track selection, audio extraction | Not found | - | none | unverified (probably absent) |

### 2.6 Torrent

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 74 | Torrent client | Added in 10.0.8 | Free | [S37] | confirmed |
| 75 | Add torrent / magnet | Through Editor, clipboard, browsers and file explorers | Free | [S3] | confirmed |
| 76 | File and folder selection | Choose files/folders inside a torrent; shows size and type per item | Free | [S3] | confirmed |
| 77 | Search and sort inside file list | Search by name, sorting | Free | [S3] | confirmed |
| 78 | Right-menu filters | Filter list by Torrents and by Seeding | Free | [S3] | confirmed |
| 79 | Left-menu quick torrent options | Quick options for torrents in the left drawer | Free | [S3] | confirmed (which options: unverified) |
| 80 | Settings - Torrent section | Fully listed in section 2A: enable, sequential, default trackers, seeding, simultaneous seeding, upload speed, share-ratio limit, seeding-time limit, own folder/cataloging, watch directory, connections (210 / 70 per torrent / 4 upload slots), DHT, LSD, uTP, UPnP, NAT-PMP, incoming connections, anonymous mode, encryption mode and directions, random port or range 37000-57010 | Free | ADM 14.0.38 APK (s910-s966) | confirmed from APK |
| 81 | Force check and Announce | Offered in the context menu of a running torrent | Free | [S14] | confirmed |
| 82 | Properties window | Shows torrent information | Free | [S3] | confirmed |
| 83 | Site Manager profiles for torrents | Site Manager supports profiles for torrents | Free | [S3] | confirmed |
| 84 | Separate torrent folder | Separate download folder for torrents, with optional separate cataloging (10.5.2c) | Free | [S14] | confirmed |
| 85 | Other torrent controls | Confirmed present: DHT, LSD, uTP, UPnP, NAT-PMP, port range, encryption, connection limits, share-ratio and seeding-time limits, sequential download, default trackers, watch directory. Not present in strings: PEX toggle, per-torrent tracker editor, torrent proxy setting, torrent creation, IP filter | Free | ADM 14.0.38 APK | confirmed from APK |

### 2.7 Scheduling and automation

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 86 | Scheduler | Start downloading at a chosen time; "automatic operation on a schedule" | Free | [S3] | confirmed |
| 87 | Use system alarm | Scheduler option "Use system alarm" (6.3.5) for reliable wake-ups | Free | [S5] | confirmed |
| 88 | Scheduler Wi-Fi on/off | Scheduler could switch Wi-Fi on and off; removed on Android 10+ (8.5) | Free | [S12] | confirmed (legacy) |
| 89 | Wi-Fi only | Download only over Wi-Fi; downloads auto-start/stop as Wi-Fi turns on/off | Free | [S3] [S2] | confirmed |
| 90 | Wait for Wi-Fi above a size | Can wait for Wi-Fi when a file exceeds a set size | Free | [S18] | likely |
| 91 | Auto-cancel large downloads | Automation option "Auto-cancel downloads large size" (6.3.5) | Free | [S5] | confirmed |
| 92 | Battery auto-stop | Stop downloads when battery is low; threshold configurable per one source | Free | [S3] [S35] | confirmed (threshold: likely) |
| 93 | Actions after completion | Global multi-choice "After finishing": Send, Delete, Open, Exit, turn off Wi-Fi (string for turn off mobile internet also exists); same list per download in the Editor; "Exit after finishing" quick toggle | Free | ADM 14.0.38 APK (s270, s110, s104, s111, s103, s273, s274, s131) | confirmed from APK |
| 94 | Clear old finished downloads | Settings - Automation - "Clear old finished downloads" | Free | [S11] | confirmed |
| 95 | Connection-type profiles | "Use profiles for each type of connection": separate sets for mobile internet and Wi-Fi (or one combined set). Each set: simultaneous downloads, threads, speed, minimum thread size, maximum errors, pause after error, multi-threading algorithm (Classic/Smart), User-Agent | Free | ADM 14.0.38 APK (s207-s222, s702-s704) | confirmed from APK |
| 96 | Autostart after boot | App launches after the phone powers on | Free | [S2] | confirmed |
| 97 | Site Manager (site profiles) | Fields: Site, Folder for files, Simultaneous downloads, Threads per download, Download speed, Simultaneous seeding, Upload speed, Downloading flags, User-Agent, Proxy | Free | ADM 14.0.38 APK (layout activity_site) | confirmed from APK |
| 98 | Auto-add | Automation that adds intercepted downloads automatically | Free | [S12] | confirmed |

### 2.8 Queue and list management

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 99 | Tabs | Download list split into tabs (tutorials name Queue and Done/Finished); swipe left/right to change tab (12.3) | Free | [S4] [S20] [S22] | confirmed |
| 100 | Tap gestures | Tap = start/stop; tap finished item = open file; long-press = context menu | Free | [S3] | confirmed |
| 101 | Context menu | Long-press menu; third-party descriptions list delete, rename, share, properties, redownload | Free | [S3] [S21] [S35] | confirmed (item list: likely) |
| 102 | Multi-select and bulk actions | Bottom gear/menu with Select all, Start all, Stop all, Delete all | Free | [S20] | likely |
| 103 | Counter | Shows the number of completed downloads | Free | [S20] | likely |
| 104 | Right menu: filter and sort | All filtering and sorting moved to a right drawer (6.2.4) | Free | [S6] | confirmed |
| 105 | Filters | By type (category) and by status | Free | [S3] | confirmed |
| 106 | Sort keys | Order, size, name (listing); time and category added in 6.2.4 | Free | [S3] [S6] | confirmed |
| 107 | Apply sorting | "Apply sorting" button in Right menu - Sorting (6.3.5), which appears to make the sorted order the real queue order | Free | [S5] | confirmed (semantics: likely) |
| 108 | Manual reorder / priority | Reordering and priority changes claimed by one review | Free | [S36] | likely |
| 109 | Info per item | Speed, size and time shown per download | Free | [S3] | confirmed |
| 110 | Open with preferred app | Finished files open through the system chooser | Free | [S3] | confirmed |
| 111 | Send downloads and links | Share a finished file or its link (fixed in 8.5) | Free | [S12] | confirmed |
| 112 | File categories | Video, music, images, documents, archives, programs (apps); torrents separate | Free | [S3] [S17] | confirmed |

### 2.9 File management and storage

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 113 | Default folder | Settings - Downloading - "Folder for files" | Free | [S22] | confirmed |
| 114 | Cataloging | Settings - Cataloging: a different folder per file type | Free | [S3] [S6] | confirmed |
| 115 | SD card access | Vendor listing: saving to SD card on Lollipop and Marshmallow (Android 5 and 6). The folder grant is at Settings - Downloading - Folder for files - "Access on SD-card". A vendor troubleshooting note mirrored for 5.1.2 addresses "Android 5/6/7" when SD downloads stop working, which is the only place Android 7 is named. SD-card button in path pickers for Cataloging and Data (6.2.4) | Free | [S3] [S25] [S6] | confirmed for Android 5-6; Android 7 wording: likely (single mirrored note) |
| 116 | USB storage | Dropped from the baseline on the Board's order (tertiary source only) | n/a | [S31] | dropped (unverified) |
| 117 | File-name cleanup | "Beautiful file name" option | Free | [S3] | confirmed |
| 118 | Install APK after download | 14.0.38 does not declare REQUEST_INSTALL_PACKAGES; finished files open through the system chooser via FileProvider | Free | ADM 14.0.38 APK manifest | corrected: permission absent in 14.0.38 |
| 119 | Rename / move / delete file with list entry | Rename and delete in context menu per third-party review; move not found | Free | [S21] | likely / move unverified |
| 120 | Built-in file browser, archive extraction, media player/preview | Not found | - | none | unverified (probably absent) |

### 2.10 UI / UX

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 121 | Material design | Light Material UI by default after the redesign; older versions offered Material and Holo variants | Free | [S13] [S33] | confirmed |
| 122 | Dark theme | Settings - Interface - Theme - dark; quick toggle in left menu; auto-switch with system dark mode (Android 10) | Free | [S13] [S11] [S12] | confirmed |
| 123 | Pure black theme | Dark theme can be set to pure black (12.3) | Free | [S4] | confirmed |
| 124 | Toolbar colors | Settings - Interface: change toolbar colors (12.3) | Free | [S4] | confirmed |
| 125 | Color picker | Color picker with preset colors and transparency (6.4.0) | Free | [S7] | confirmed |
| 126 | Bottom toolbar | Bottom toolbar added in 12.3; can be switched off in the left menu | Free | [S4] | confirmed |
| 127 | Edge-to-edge list | Download list edge to edge (12.3) | Free | [S4] | confirmed |
| 128 | Floating action button | Corner FAB for adding; can be disabled in Settings - Interface or the left menu | Free | [S13] [S11] | confirmed |
| 129 | Left menu (quick options) | Drawer with quick options only: sliders/toggles for simultaneous downloads, parts per download, speed mode, Smart download, Auto resume, torrent, notifications | Free | [S6] [S20] | confirmed (control types: likely) |
| 130 | Speed graph | Live speed graph in the left menu (6.4.0); one review describes it as showing speed and data use | Free | [S7] [S17] | confirmed |
| 131 | Summary progress | Total progress of running downloads in the left menu (6.4.0) | Free | [S7] | confirmed |
| 132 | Size units option | Interface setting for unit style: gmk/GMK and b/B | Free | [S7] | confirmed |
| 133 | "Buttons in menu" | Menu item that collects buttons the user has disabled (10.5.2c) | Free | [S14] | confirmed |
| 134 | Home-screen widget | One resizable widget (min 40x40 dp) with up to five progress rows and a scheduler indicator; configuration screen: dark theme, transparency, six statistics | Free | ADM 14.0.38 APK (res/xml/widget.xml, back_widget, ANote) | confirmed from manifest |
| 135 | Quick Settings tiles | Two tiles; action of each is configurable (Service of app, List of downloads, Editor +, Paste, Browser, Settings, Scheduler); long-press opens Settings | Free | ADM 14.0.38 APK (CustomTile, CustomTileTwo, s1052-s1055) | confirmed from manifest |
| 136 | App shortcuts | Three static shortcuts: Browser, Settings, Editor | Free | ADM 14.0.38 APK (res/xml-v25/shortcuts.xml) | confirmed from manifest |
| 137 | Adaptive and round icons | Android 7.1 / 8 icon formats | Free | [S8] | confirmed |
| 138 | Help menu | FAQ, Telegram chat group, e-mail to developer (10.5.2c) | Free | [S14] | confirmed |
| 139 | Battery-optimization warnings | Two warnings proposing to turn off Battery saver and battery optimization (6.2.4) | Free | [S6] | confirmed |
| 140 | Tablet layout | Listed as supporting Android tablets; no dedicated two-pane layout found | Free | [S19] | likely / layout unverified |

### 2.11 Notifications and overlays

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 141 | Service notification | Persistent icon with progress and speed | Free | [S3] | confirmed |
| 142 | Per-download notifications | Separate "icons downloads" notifications; two notification channels on Android 8+ (Service icon, Icons downloads) | Free | [S8] | confirmed |
| 143 | Notification command buttons | Vendor changelog: Settings - Notifications has command buttons Add, Settings, Browser (6.4.0). Separately, one review says all downloads can be started/stopped from the notification | Free | [S7] [S24] | confirmed (Add/Settings/Browser buttons); start/stop all: likely |
| 144 | Priority, lock screen, clear on exit | Settings - Notifications: Priority, Show on lock screen, Clear after closing program | Free | [S11] | confirmed |
| 145 | Completion sound and vibration | Sound and/or vibration on completion; a custom tone can be chosen per one blog | Free | [S3] [S39] | confirmed (custom tone: likely) |
| 146 | Overlay progress bar | Transparent progress bar drawn over all windows (needs "Draw over other apps"); text label disabled with fixed maximum width since 6.4.0 | Free | [S3] [S7] [S9] | confirmed |
| 147 | Always-on-top window | Russian listing describes an on-top window listing active downloads | Free | [S2] | confirmed |
| 148 | Status types | Notifications for finished, queued and failed downloads | Free | [S32] | likely |

### 2.12 Settings map (sections confirmed to exist)

| # | Section | Options confirmed in sources | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 149 | Settings - Downloading | Folder for files (+ Access on SD-card), max simultaneous downloads, max parts/threads, speed mode, Wi-Fi only, Smart download, auto-resume, create empty file, get size/name | Free | [S22] [S23] [S25] | confirmed (complete list unverified) |
| 150 | Settings - Cataloging | Per-type folders, SD-card button | Free | [S6] | confirmed |
| 151 | Settings - Torrent | See row 80 and section 2A | Free | ADM 14.0.38 APK | confirmed from APK |
| 152 | Settings - Automation | Auto-add, disable Editor from system, auto-cancel large downloads, clear old finished downloads, after-completion actions, battery stop; clipboard interception (legacy) | Free | [S10] [S5] [S11] [S12] | confirmed |
| 153 | Settings - Scheduler | Time-based start, use system alarm, Wi-Fi on/off (legacy) | Free | [S5] [S12] | confirmed |
| 154 | Settings - Interface | Theme (light/dark/black), toolbar colors, FAB toggle, size units, color picker | Free | [S4] [S7] [S13] | confirmed |
| 155 | Settings - Notifications | Priority, lock screen, clear on exit, command buttons, sound/vibration | Free | [S7] [S11] | confirmed |
| 156 | Settings - Browser | Disable from system, launcher icon, clear cookies/history/cache, User-Agent | Free | [S8] [S7] [S11] | confirmed |
| 157 | Settings - Data | Export downloads to txt, backup/restore, import/export bookmarks, SD-card path | Free | [S6] [S11] | confirmed |
| 158 | Site Manager | Per-site profiles (Downloading options; torrent profiles) | Free | [S5] [S3] | confirmed |
| 159 | Connection profiles | Per connection type | Free | [S3] | confirmed |
| 160 | Options: App | Policy, app info, "disable ads" purchase button | Free | [S20] | likely |

### 2.13 Network

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 161 | Wi-Fi-only and mobile profiles | See #89 and #95 | Free | [S3] | confirmed |
| 162 | Enable Wi-Fi from app | Tutorial lists an "enable Wi-Fi" option; Wi-Fi switching was removed on Android 10+ | Free | [S20] [S12] | likely (legacy) |
| 163 | Proxy and network options | Proxy exists: global (Settings > Downloading), per site and per download, with a saved proxy list; entry format host:port per hint; type (HTTP/SOCKS) and credentials not present in strings. Not present: custom DNS/DoH, roaming rule, IPv6 preference. Mobile-data guard: auto-stop when file is larger than a set size on mobile internet | Free | ADM 14.0.38 APK (s1043, keys DOWN_PROXY, DOWN_PROXY_LIST, s731-s733) | confirmed (proxy exists); type unverified |
| 164 | Timeouts, buffer size, retry settings | Present: maximum number of errors, pause after error (sec.), minimum size of thread (kbyte). Not present in strings: connection timeout, buffer size | Free | ADM 14.0.38 APK (s218-s223) | confirmed from APK |

### 2.14 Security and privacy

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 165 | No account | Works as a local utility without sign-in | Free | [S36] | likely |
| 166 | Third-party SDKs | Privacy policy names Google Play Services, AdMob, Facebook, AppBrain, Huawei, Appodeal; log data on errors may include IP, device name, OS version | Free | [S16] | confirmed |
| 167 | Play data-safety declaration | Declares possible sharing of personal info and app activity; data not encrypted in transit; data cannot be deleted | Free | [S1] | confirmed |
| 168 | Permissions | 15 app permissions: INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE, SCHEDULE_EXACT_ALARM, WRITE/READ_EXTERNAL_STORAGE, RECEIVE_BOOT_COMPLETED, SYSTEM_ALERT_WINDOW, WAKE_LOCK, VIBRATE, FOREGROUND_SERVICE, FOREGROUND_SERVICE_DATA_SYNC, POST_NOTIFICATIONS; plus 6 advertising permissions (AD_ID, AdServices AD_ID/ATTRIBUTION/TOPICS, install referrer, AppLovin). Cleartext traffic allowed; system backup of databases and preferences enabled | Free | ADM 14.0.38 APK manifest | confirmed from manifest |
| 169 | Checksum verification | See #18 | Free | [S5] | confirmed |
| 170 | App lock, hidden downloads, encrypted storage, malware scan, HTTPS-only | No strings for any of these. Torrent "Anonymous mode" and SSL certificate error dialog in the browser exist | n/a | ADM 14.0.38 APK | confirmed absent in APK strings |

### 2.15 Integrations

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 171 | Works with third-party browsers | Via "open with" and Share from Chrome, Firefox and others; it is not the system default downloader, so plain browser downloads are not captured automatically | Free | [S22] [S36] | confirmed |
| 172 | Intent API for other apps | See rows 40 and 186-189. Media apps list ADM by package name as a selectable external downloader | Free | [S6] [S48] | confirmed (integrator code) |
| 173 | Desktop browser extension / PC companion / remote control / cloud sync | None found | - | none | unverified (absence) |

### 2.16 Backup, import, export

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 174 | Backup of downloads and settings | Export/Import list of downloads as a .db file; Export/Import settings as an .xml file; Reset settings. Android system backup also includes databases and preferences | Free | ADM 14.0.38 APK (s350-s354; Pref constants ".db", ".xml") | confirmed from APK |
| 175 | Import links from text file | Bulk import from a .txt file; Import screen has Stop, Sorting, Delete duplicates | Free | [S3] [S5] | confirmed |
| 176 | Export downloads to txt | Settings - Data - "Export downloads to txt-file" (6.2.4) | Free | [S6] | confirmed |
| 177 | Import/export browser bookmarks | Settings - Data | Free | [S11] | confirmed (format unverified) |
| 178 | Purchase restore across devices | Problematic: a reviewer reports Pro lost after switching phones | Pro | [S2] | likely |

### 2.17 Accessibility and localization

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 179 | Languages | 29 resource locales besides English: ar, bg, cs, de, es, fa, fr, hi, hu, in, it, iw, ja, ko, ms, pl, pt, pt-BR, pt-PT, ru, sq, th, tr, uk, vi, zh, zh-CN, zh-HK, zh-TW. Arabic covers 563 of 566 UI strings (99.5%); Russian 566 of 566 | Free | ADM 14.0.38 APK (locales.json, strings_ar.xml) | confirmed from APK |
| 180 | RTL quality | Dropped from the baseline on the Board's order (tertiary source only) | n/a | [S31] | dropped (unverified) |
| 181 | Screen-reader use | Listed on a blind-users software site, which suggests it is usable with TalkBack; no explicit accessibility features documented | Free | [S42b] | likely |

### 2.18 Monetization

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 182 | Banner ad | Constant bottom banner on the home screen | Free | [S1] [S17] | confirmed |
| 183 | Full-screen ads | Occasional interstitials reported (2019 article, 2024 review); GuidingTech saw none | Free | [S32] [S2] [S17] | likely |
| 184 | Ad networks and SDKs | AdMob/Google Mobile Ads with UMP, AppLovin MAX, Appodeal with BidMachine and Bidon, Pangle (ByteDance), Mintegral, Unity Ads, Vungle, Amazon APS, AppBrain, Huawei HMS/AGConnect with Huawei IAP, Sentry, APM Insight, IAB OM SDK, Google Play Billing | Free | ADM 14.0.38 APK manifest and class packages | confirmed from manifest |
| 185 | Remove ads | "Disable Ads" entry and "Buy" button; purchase dialog has five options with ids monthly, annual, lifetime, cheap, expensive, so subscriptions as well as a lifetime purchase exist in 14.0.38; Google Play Billing and Huawei IAP are both bundled. Prices come from the store at run time | Pro | ADM 14.0.38 APK (dialog_buy, s369, s1072) | confirmed from APK (prices unverified) |

### 2.19 Rows added in the remediation round (intent contract, seeding, store flags)

| # | Feature | Detailed description | Free/Pro | Source | Confidence |
|---|---|---|---|---|---|
| 186 | Intent extra: add download | String extra `com.dv.get.ACTION_LIST_ADD` = URL + literal `<info>` + file name (one string) | Free | [S48] | confirmed (integrator code) |
| 187 | Intent extra: target folder | String extra `com.dv.get.ACTION_LIST_PATH` = destination folder path | Free | [S48] | confirmed (integrator code) |
| 188 | Intent extra: request headers | Bundle extra `android.media.intent.extra.HTTP_HEADERS` with one string per header. The integrator rewrites "http" to "h_ttp" inside header values before sending, which suggests ADM splits or mis-parses URLs found inside header values | Free | [S48] | confirmed (key); parsing quirk: likely |
| 189 | Selectable external downloader | Third-party media apps let the user pick ADM (any package starting `com.dv.adm`) as the external downloader and hand over URL, name, folder and headers | Free | [S48] | confirmed |
| 190 | Seeding scope | With seeding enabled, the torrent context menu offers Seeding All and Seeding for a single torrent | Free | [S14] | confirmed |
| 191 | Upload speed for seeding | Upload speed can be adjusted from the same context menu when seeding is enabled; range and units unknown | Free | [S14] | confirmed (range unverified) |
| 192 | Help: quick support chat link | The 10.5.2c notes mention a direct chat link (Telegram group) besides FAQ and e-mail | Free | [S14] | confirmed |
| 193 | Play flags | "Contains ads" and "In-app purchases" both shown on the Play listing | Free | [S1] | confirmed |

---

## 2A. ADM 14.0.38 — inventory read from the APK

Method: static reading of the client-supplied APK as data. Sources of evidence: `strings_default.xml` (566 app UI strings `s…`, 10 further app strings; the other 510 of 1,086 belong to SDKs), `strings_ar.xml`, the manifest, `res/xml` files, decoded layouts, and constants used by the app's own classes. Row IDs `A…` are local to this section; the same rows are in `adm_apk_delta.csv` as `ADM-0001…`.

How to read the evidence column: `s215` is a string resource name; `Pref key DOWN_THREADS_WF` is a preference key constant from the settings class; `layout stub_expa` is a decoded layout. Defaults quoted from code are constants stored next to the key in the defaults method; they are reliable as values, but slider minimum, maximum and step tables are not readable without running the app. Screen grouping follows the order in which the settings class builds its screens; exact placement of a few items inside a screen may differ.

Key numbers recovered: defaults per connection profile are threads 4 (mobile), 6 (Wi-Fi), 5 (combined); simultaneous downloads 2 on Wi-Fi; minimum thread size 256 / 1024 / 512 kbyte; maximum errors 128; pause after error 16 s; speed limit default at the top step. Torrent defaults: 210 connections, 70 per torrent, 4 upload slots, 5 simultaneous seedings, port range 37000-57010. Vibration defaults 50 / 150 / 300 / 500 ms. Scheduler default window 00:01-07:59. Overlay defaults: width 350 px, line height 37, text size 9, transparency 70. The handler for browser links registers 937 file extensions.

#### Main list

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A001 | Queue | قائمة الانتظار | label | Tab "Queue"; tabs can be merged (Single list) | s027; stub_primary action_que | confirmed from APK strings |
| A002 | Finished | المكتملة | label | Tab "Finished" with badge counter | s028; stub_primary action_fin | confirmed from APK strings |
| A003 | Torrents | ملفات التورنت | label | Tab/filter "Torrents" in list header | s908; Main.e0 | confirmed from APK strings |
| A004 | All | الكل | label | "All" tab/filter label | s310; Main.e0 | confirmed from APK strings |
| A005 | Add — Add | إضافة — إضافة | action | Add download (opens Editor); also FAB/bottom bar button | s012, s101; stub_primary action_add | confirmed from APK strings |
| A006 | Start all | بدء الكل | action | Start all downloads | s019; stub_primary action_start_all; intent com.dv.get.ACTION_START_ALL | confirmed from APK strings |
| A007 | Stop all | إيقاف الكل | action | Stop all downloads | s020; stub_primary action_stop_all; intent com.dv.get.ACTION_STOP_ALL | confirmed from APK strings |
| A008 | Clear all | مسح الكل | action | Clear all (asks "Clear list?") | s021; Main options menu | confirmed from APK strings |
| A009 | Clear failed | مسح الفاشلة | action | Clear failed downloads | s022; Main options menu | confirmed from APK strings |
| A010 | Clear successful | مسح الناجحة | action | Clear successful downloads | s023; Main options menu | confirmed from APK strings |
| A011 | To seed all | توزيع الكل | action | To seed all (start seeding all torrents) | s986; Main options menu | confirmed from APK strings |
| A012 | Search | بحث | action | Search in the list (SearchView; hint uses "Name") | s100; Main.F | confirmed from APK strings |
| A013 | Help | مساعدة | action | Help menu: FAQ, Chat, Email (+ Buy) | s682; Main.V id/menu_help | confirmed from APK strings |
| A014 | List | القائمة | action | "List" overflow button in the bar | s102; stub_primary action_list | confirmed from APK strings |
| A015 | Filter | تصفية | action | Filter button (opens filter drawer) | s656; stub_primary action_filter | confirmed from APK strings |
| A016 | Settings | الإعدادات | action | Open Settings | s001; stub_primary action_pref / footer | confirmed from APK strings |
| A017 | Browser | المتصفح | action | Open built-in Browser | s002; stub_primary action_brow / footer | confirmed from APK strings |
| A018 | Exit | خروج | action | Exit program | s103; stub_primary action_exit / footer | confirmed from APK strings |
| A019 | Select all | تحديد الكل | action | Select all (multi-select mode) | s112; Main.onCreateOptionsMenu | confirmed from APK strings |
| A020 | Invert | عكس التحديد | action | Invert selection | s113; Main.onCreateOptionsMenu | confirmed from APK strings |
| A021 | Interval | الفترة | action | Select interval (range between two selected items) | s625; Main.onCreateOptionsMenu | confirmed from APK strings |
| A022 | Service is started | الخدمة قيد التشغيل | message | Toast when the background service starts | s026; Back | confirmed from APK strings |
| A023 | list is empty | القائمة فارغة | message | Empty-list placeholder | s690 | confirmed from APK strings |

#### Download context menu / action bar

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A024 | Start | بدء | action | Start selected download | s014; stub_secondary; Main.onOptionsItemSelected | confirmed from APK strings |
| A025 | Stop — Stop | إيقاف — إيقاف | action | Stop selected download | s152, s710; Main.onOptionsItemSelected | confirmed from APK strings |
| A026 | Restart | إعادة التشغيل | action | Restart (asks "Restart download?") | s106; stub_secondary action_anew | confirmed from APK strings |
| A027 | Delete | حذف | action | Delete: choices "OK" (list only), "With file", for torrents "With torrent" / "With torr. and files" | s104; stub_secondary action_remove | confirmed from APK strings |
| A028 | With file | مع الملف | action | Delete together with the downloaded file | s105; Main.n | confirmed from APK strings |
| A029 | With torrent | مع التورنت | action | Delete with the .torrent | s967; Main.n | confirmed from APK strings |
| A030 | With torr. and files | مع التورنت والملفات | action | Delete with torrent and downloaded files | s968; Main.n | confirmed from APK strings |
| A031 | Properties | الخصائص | action | Open Properties window | s600; stub_secondary action_info | confirmed from APK strings |
| A032 | Edit | تعديل | action | Edit (re-open in Editor: link, name, advanced options) | s107; stub_secondary action_edit | confirmed from APK strings |
| A033 | Send | مشاركة | action | Send (share file via ACTION_SEND with FileProvider stream) | s110; stub_secondary action_share | confirmed from APK strings |
| A034 | Open | فتح | action | Open finished file with system chooser | s111; stub_secondary action_open | confirmed from APK strings |
| A035 | Up | أعلى | action | Move up in queue | s109; stub_secondary action_up | confirmed from APK strings |
| A036 | Down | أسفل | action | Move down in queue | s108; stub_secondary action_down | confirmed from APK strings |
| A037 | To top | إلى الأعلى | action | Move to top of queue | s114; Main.onOptionsItemSelected | confirmed from APK strings |
| A038 | To bottom | إلى الأسفل | action | Move to bottom of queue | s115; Main.onOptionsItemSelected | confirmed from APK strings |
| A039 | Force recheck | فرض إعادة التحقق | action | Force recheck (torrent) | s988; Main.onOptionsItemSelected | confirmed from APK strings |
| A040 | Force announce | فرض الإعلان | action | Force announce (torrent) | s989; Main.onOptionsItemSelected | confirmed from APK strings |
| A041 | To seed | توزيع | action | To seed (start seeding this torrent) | s985; Main.onOptionsItemSelected | confirmed from APK strings |
| A042 | Options | الخيارات | action | "Options" entry of the overflow | s121; Main.onCreateOptionsMenu | confirmed from APK strings |

#### Confirmation dialogs

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A043 | Clear list? | مسح القائمة؟ | dialog | Clear list? | s088 | confirmed from APK strings |
| A044 | Delete download? | حذف التحميل؟ | dialog | Delete download? | s089 | confirmed from APK strings |
| A045 | Restart download? | إعادة تشغيل التحميل؟ | dialog | Restart download? | s090 | confirmed from APK strings |
| A046 | Stop downloading without support resuming? | إيقاف التحميل من ملف لا يدعم استئناف التحميل؟ | dialog | Shown when stopping a download whose server cannot resume | s091 | confirmed from APK strings |
| A047 | Stop running downloads and exit program? | إيقاف التحميلات والخروج من التطبيق؟ | dialog | Shown on exit while downloads run | s092 | confirmed from APK strings |
| A048 | Disable scheduler and exit program? | تعطيل الجدولة والخروج من التطبيق؟ | dialog | Shown on exit while scheduler is on | s093 | confirmed from APK strings |
| A049 | Stop or force download? | إيقاف أو فرض التحميل؟ | dialog | Choice for a queued item: Stop or force start beyond the limit | s809 | confirmed from APK strings |
| A050 | Open or download again? | الفتح أو التحميل مرة أخرى؟ | dialog | Tap on finished item whose file exists: Open or download again | s813 | confirmed from APK strings |
| A051 | Apply sorting? | تطبيق الفرز؟ | dialog | Makes the current sort order the real queue order | s729 | confirmed from APK strings |
| A052 | Close without saving? | الإغلاق بدون حفظ؟ | dialog | Close Site manager/Editor without saving | s619 | confirmed from APK strings |
| A053 | Set default settings? | تعيين الإعدادات الافتراضية؟ | dialog | Reset settings confirmation | s355 | confirmed from APK strings |
| A054 | Clear Browser cache? | مسح ذاكرة التخزين المؤقت للمتصفح؟ | dialog | Clear browser cache confirmation | s357 | confirmed from APK strings |
| A055 | Clear Browser cookies? | مسح ملفات تعريف ارتباط المتصفح؟ | dialog | Clear cookies confirmation | s817 | confirmed from APK strings |
| A056 | Clear Browser history? | مسح تاريخ التصفح؟ | dialog | Clear history confirmation | s827 | confirmed from APK strings |
| A057 | OK — Cancel — Close — Yes — No — Don't ask again | موافق — إلغاء — إغلاق — نعم — لا — عدم السؤال مرة أخرى | label | Dialog buttons: OK, Cancel, Close, Yes, No, "Don't ask again" | s016, s017, s018, s626, s627, s1061 | confirmed from APK strings |
| A058 | Warning | تنبيه | label | Title "Warning" for tips and warnings | s390 | confirmed from APK strings |

#### Options drawer (quick settings)

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A059 | Downloading | التحميل | label | Section "Downloading" of quick options | s200; Main.u SRIGHT1 | confirmed from APK strings |
| A060 | Folder for files | مجلد الملفات | action | Quick: Folder for files | s201; Main.u S201 | confirmed from APK strings |
| A061 | Simultaneous downloads — downloads | عدد التحميلات في نفس الوقت — تحميلات | number | Quick slider: Simultaneous downloads | s213, s214; Main.u S213 | confirmed from APK strings |
| A062 | Threads per download — threads | عدد الأجزاء لكل تحميل — أجزاء | number | Quick slider: Threads per download | s215, s216; Main.u S215 | confirmed from APK strings |
| A063 | Download speed | سرعة التحميل | number | Quick slider: Download speed (top position shown as MAX) | s217; Main.u S217 | confirmed from APK strings |
| A064 | Smart download | التحميل الذكي | toggle | Quick toggle: Smart download | s122; Main.u S122 | confirmed from APK strings |
| A065 | Auto-resume | الاستئناف تلقائياً | toggle | Quick toggle: Auto-resume | s204; Main.u S204 | confirmed from APK strings |
| A066 | Torrent | التورنت | label | Section "Torrent" of quick options: folder, Download torrents, Sequential download, Seeding torrents, Simultaneous seeding, Upload speed | s909; Main.u SRIGHT7 | confirmed from APK strings |
| A067 | Notifications | الإشعارات | label | Section "Notifications": Pop-up messages, Icons downloads, Vibration, Sounds toggles | s224; Main.u SRIGHT2 | confirmed from APK strings |
| A068 | Options | الخيارات | label | Section "Options": Exit after finishing, Only via Wi-Fi, Cataloging, Scheduler, Top window | s121; Main.u SRIGHT3 | confirmed from APK strings |
| A069 | Exit after finishing | الخروج بعد الانتهاء | toggle | Exit after finishing (close app when all downloads finish) | s131; Main.u S131 | confirmed from APK strings |
| A070 | Interface | الواجهة | label | Section "Interface": Material You, Dark theme, Single list, Bottom action bar, Top bar at bottom, Colored icons, Swap side menus | s330; Main.u SRIGHT6 | confirmed from APK strings |
| A071 | Dark theme | الوضع المظلم | toggle | Dark theme quick toggle | s806; Main.u S806 | confirmed from APK strings |
| A072 | Tools | الأدوات | label | Section "Tools": Site manager, Batch loading, Export downloads in txt file, Import downloads from txt file | s670; Main.u SRIGHT4 | confirmed from APK strings |
| A073 | Site manager | مدير المواقع | action | Open Site manager | s672; Main.u S672 | confirmed from APK strings |
| A074 | Batch loading | التحميل المتعدد | action | Open Batch loading (pattern generator in Editor) | s683; Main.u S683 | confirmed from APK strings |
| A075 | Export downloads in txt file | تصدير التحميلات إلى ملف txt | action | Export downloads in txt file | s657; Main.u S657 | confirmed from APK strings |
| A076 | Import downloads from txt file | استيراد تحميلات من ملف txt | action | Import downloads from txt file | s349; Main.u S349 | confirmed from APK strings |
| A077 | App | التطبيق | label | Section "App": About, Send feedback, Rate this App, Disable Ads, Privacy policy | s671; Main.u SRIGHT5 | confirmed from APK strings |
| A078 | Show folders | عرض المجلدات | toggle | Show folders (torrent file tree view) | s902 | confirmed from APK strings |

#### Filter drawer

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A079 | Category | الفئة | list | Filter by Category: All, Others, Archives, Programs, Video, Music, Images, Documents, Torrents | s116; Main.u SLEFT1 | confirmed from APK strings |
| A080 | Status | الحالة | list | Filter by Status: All, Stopped, Running, Failed, Successful, Seeding | s129; Main.u SLEFT2 | confirmed from APK strings |
| A081 | Stopped — Running — Failed — Successful — Seeding — Seeding | متوقف — يعمل — فشل — نجح — يتم التوزيع — يتم التوزيع | label | Status values: Stopped, Running, Failed, Successful, Seeding | s125, s126, s127, s128, s987, s903; Main.c0 | confirmed from APK strings |
| A082 | Time | الوقت | list | Filter by Time: All, Today, Yesterday, Week, Month, Year | s650; Main.u SLEFT3 | confirmed from APK strings |
| A083 | Today — Yesterday — Week — Month — Year | اليوم — الأمس — أسبوع — شهر — سنة | label | Time filter values | s651, s652, s653, s654, s655; Main.u | confirmed from APK strings |
| A084 | Sorting | الفرز | list | Sorting: Order, Size, Name, Time, Category, each in two directions (keys S1181/S1182, S1191/S1192, S0111/S0112, S6502/S6503, S1161/S1162) | s117; Main.u SLEFT4 | confirmed from APK strings |
| A085 | Order — Size | الترتيب — الحجم | label | Sort keys Order and Size | s118, s119; Main.u | confirmed from APK strings |

#### Editor (add / edit download)

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A086 | Editor | المحرر | label | Activity title; exported activity com.dv.get.AEditor and alias com.dv.adm.AEditor | s000; activity_editor | confirmed from APK strings |
| A087 | Link | الرابط | field | Link field (multi-line; several links accepted, list view of links; badges host / TORRENT / STREAM) | s010; activity_editor id/link, link_torr, link_strm | confirmed from APK strings |
| A088 | Name | الاسم | field | Name field with auto-complete; shows size (name_size, torr_size, strm_size) | s011; activity_editor id/name | confirmed from APK strings |
| A089 | Start | بدء | action | Start (download now) | s014; activity_editor id/start | confirmed from APK strings |
| A090 | Add | إضافة | action | Add (append to queue without starting) | s012; activity_editor id/append | confirmed from APK strings |
| A091 | Close | إغلاق | action | Close | s018; activity_editor id/close | confirmed from APK strings |
| A092 | Refresh | تحديث | action | Refresh (re-request link information / refresh outdated link) | s015 | confirmed from APK strings |
| A093 | Paste | اللصق | action | Paste links from clipboard | s1051 | confirmed from APK strings |
| A094 | Add all | إضافة الكل | action | Add all (multi-link) | s994; AEditor | confirmed from APK strings |
| A095 | Start all | بدء الكل | action | Start all (multi-link selection) | s019; activity_editor id/start_all | confirmed from APK strings |
| A096 | Change all | تغيير الكل | action | Change all (apply options to all selected links) | s734; activity_editor id/change_all | confirmed from APK strings |
| A097 | Files | الملفات | action | Files: choose files/folders inside a torrent | s969; AEditor NAME_FILE_INT | confirmed from APK strings |
| A098 | Streams | بثوث | action | Streams: choose streams/parts of a detected media stream | s1003; AEditor NAME_PART_INT | confirmed from APK strings |
| A099 | Advanced (path, speed, etc.) | متقدم (المسار، السرعة، إلخ.) | toggle | Expand "Advanced (path, speed, etc.)"; each advanced row has its own enable checkbox | s618; activity_editor id/c618; stub_expa | confirmed from APK strings |
| A100 | Path | المسار | field | Advanced: Path (folder picker); states default / saved / cataloged / remembered | s604; stub_expa edit_path; s630-s633 | confirmed from APK strings |
| A101 | default — saved — cataloged — remembered | الافتراضي — تم الحفظ — تمت الفهرسة — تم التذكر | label | Path state labels: default, saved, cataloged, remembered | s630, s631, s632, s633; AEditor | confirmed from APK strings |
| A102 | Threads per download | عدد الأجزاء لكل تحميل | number | Advanced: Threads per download (slider) | s215; stub_expa seek_threads | confirmed from APK strings |
| A103 | Download speed | سرعة التحميل | number | Advanced: Download speed (slider, top = MAX) | s217; stub_expa seek_speed | confirmed from APK strings |
| A104 | Upload speed | سرعة الرفع | number | Advanced: Upload speed (torrents) | s933; stub_expa seek_upload | confirmed from APK strings |
| A105 | Category | الفئة | list | Advanced: Category | s116; stub_expa edit_type | confirmed from APK strings |
| A106 | Downloading | التحميل | list | Advanced: Downloading flags per download: Smart download, Auto-resume, Only via Wi-Fi, Sequential download, Seeding torrents (or "disabled") | s200; stub_expa edit_down; AEditor.C | confirmed from APK strings |
| A107 | Scheduler | الجدولة | list | Advanced: per-download Scheduler (dialog_plan): Start time, Stop time (defaults 00:01 / 07:59), Turn on/off mobile internet, Turn on/off Wi-Fi, Prohibit notifications, Turn off scheduler, Close program, Use system alarm clock | s250; stub_expa edit_plan; dialog_plan; AEditor.N | confirmed from APK strings |
| A108 | After finishing | بعد الانتهاء | list | Advanced: After finishing per download: Open, Send, Delete, Exit, turn off mobile internet, turn off Wi-Fi (or "disabled") | s270; stub_expa edit_auto; AEditor.A | confirmed from APK strings |
| A109 | Checksum | المجموع الاختباري | field | Advanced: Checksum to verify; algorithms MD5, SHA-1, SHA-256 (labels "MD5: ", "SHA-1: ", "SHA-256: " in Editor and Properties) | s711; stub_expa edit_hash; AEditor.I | confirmed from APK strings |
| A110 | User-Agent | عميل المستخدم | field | Advanced: User-Agent per download | s700; stub_expa edit_user | confirmed from APK strings |
| A111 | Proxy | البروكسي | field | Advanced: Proxy per download (pick from saved list or "disabled") | s1043; stub_expa edit_prox; DOWN_PROXY_LIST | confirmed from APK strings |
| A112 | Remember these settings | تذكر هذه الإعدادات | toggle | Remember these settings | s637 | confirmed from APK strings |
| A113 | Remember this folder | تذكر هذا المجلد | toggle | Remember this folder | s123; stub_opts id/rems | confirmed from APK strings |
| A114 | Cataloging | الفهرسة | toggle | Cataloging checkbox in folder options | s299; stub_opts id/cats | confirmed from APK strings |
| A115 | Rename new download — Rename download in list — Delete download from list | إعادة تسمية التحميل الجديد — إعادة تسمية التحميل في القائمة — حذف التحميل من القائمة | action | Duplicate link handling: Rename new download / Rename download in list / Delete download from list | s083, s084, s085; activity_editor dupl_load | confirmed from APK strings |
| A116 | Rename file in folder — Delete file from folder | إعادة تسمية الملف في المجلد — حذف الملف من المجلد | action | Existing file handling: Rename file in folder / Delete file from folder (plus rename new) | s086, s087; activity_editor dupl_file | confirmed from APK strings |
| A117 | After adding download from ADM Browser the program remembers the address of the web-page. To refresh outdated links open the Editor and click on the Browser. | بعد إضافة تحميل من متصفح ADM سيتذكر التطبيق عنوان صفحة الويب. لتحديث الروابط منتهية الصلاحية قم بفتح المحرر واضغط على المتصفح. | message | Help: the app remembers the source web page of browser-added downloads; to refresh an outdated link open the Editor and tap Browser | s397; AEditor | confirmed from APK strings |
| A118 | If the program detects, that the link is a web-page, you will be prompted to open it in ADM Browser. Perhaps for downloading from this site requires registration in ADM Browser. In the Settings you can turn off Automation - Auto-open web-pages. | إذا تعرَّف التطبيق على الرابط بأنه صفحة ويب، فسيتم تنبيهك لكي تقوم فتحها في متصفح ADM. ربما يتطلب التحميل من هذا الموقع التسجيل في متصفح ADM. بإمكانك تعطيل ذلك في الإعدادات - المهام التلقائية - فتح المواقع تلقائياً. | message | Help: links that are web pages are offered to ADM Browser; can be disabled in Automation | s395; AEditor | confirmed from APK strings |
| A119 | Check | تحقق | action | Check (checksum check button) | s681 | confirmed from APK strings |

#### Batch loading

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A120 | Batch loading | التحميل المتعدد | action | Batch loading mode of the Editor | s683; stub_batch | confirmed from APK strings |
| A121 | Use $ to specify one or more places where you want to insert incrementing numbers or characters. To insert leading zeros use several $ characters. For example, $$$ will be replaced with 001. | استعمل الرمز $ لتحديد خانة واحدة أو أكثر حيث تريد إدراج الأرقام أو الأحرف المتزايدة. لإدراج أصفار البداية استعمل الرمز $ عدة مرات. على سبيل المثال، سيتم استبدال $$$ بـ 001. | message | Pattern help: $ marks incrementing place; several $ give leading zeros ($$$ = 001) | s684; stub_batch | confirmed from APK strings |
| A122 | From — To — Step | من — إلى — خطوة | field | From / To / Step for numbers (defaults 0-9 step 1); From / To for letters (A-Z); radio numbers vs symbols | s685, s686, s687; stub_batch numb_*, symb_* | confirmed from APK strings |
| A123 | Generate | إنشاء | action | Generate the link list | s688; AEditor | confirmed from APK strings |

#### Folder picker

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A124 | Path | المسار | label | Title "Path" | s604; APath | confirmed from APK strings |
| A125 | New folder | مجلد جديد | action | New folder | s124; APath | confirmed from APK strings |
| A126 | SD-card | بطاقة SD | action | SD-card button (storage access grant) | s501; APath; key CARD_PATH | confirmed from APK strings |
| A127 | Clear all | مسح الكل | action | Clear all remembered paths (asks Clear list?) | s021; APath | confirmed from APK strings |
| A128 | Give permission STORAGE | قم بمنح صلاحية التخزين | message | Prompt to give STORAGE permission | s1039 | confirmed from APK strings |

#### Properties window

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A129 | Status | الحالة | info | Property row: Status | s601; AProp | confirmed from APK strings |
| A130 | Name | الاسم | info | Property row: Name | s011; AProp | confirmed from APK strings |
| A131 | Category | الفئة | info | Property row: Category | s116; AProp | confirmed from APK strings |
| A132 | Path | المسار | info | Property row: Path | s604; AProp | confirmed from APK strings |
| A133 | Link | الرابط | info | Property row: Link | s010; AProp | confirmed from APK strings |
| A134 | Percent | النسبة المؤية | info | Property row: Percent | s233; AProp | confirmed from APK strings |
| A135 | Size | الحجم | info | Property row: Size | s119; AProp | confirmed from APK strings |
| A136 | Total size | الحجم الإجمالي | info | Property row: Total size (torrent) | s974; AProp | confirmed from APK strings |
| A137 | Downloaded | تم تحميل | info | Property row: Downloaded | s234; AProp | confirmed from APK strings |
| A138 | Remaining | الوقت المتبقي | info | Property row: Remaining | s608; AProp | confirmed from APK strings |
| A139 | Uploaded | تم رفع | info | Property row: Uploaded (torrent) | s981; AProp | confirmed from APK strings |
| A140 | Share ratio | معدل المشاركة | info | Property row: Share ratio (torrent) | s983; AProp | confirmed from APK strings |
| A141 | Speed | السرعة | info | Property row: Speed | s236; AProp | confirmed from APK strings |
| A142 | Upload | رفع | info | Property row: Upload speed now (torrent) | s905; AProp | confirmed from APK strings |
| A143 | Download time | وقت التحميل | info | Property row: Download time | s237; AProp | confirmed from APK strings |
| A144 | Time left | الوقت المتبقي | info | Property row: Time left | s238; AProp | confirmed from APK strings |
| A145 | Seeding time | وقت التوزيع | info | Property row: Seeding time | s982; AProp | confirmed from APK strings |
| A146 | Availability | التوافر | info | Property row: Availability | s980; AProp | confirmed from APK strings |
| A147 | Peers | النظراء | info | Property row: Peers | s984; AProp | confirmed from APK strings |
| A148 | Seeds | الموزعين | info | Property row: Seeds | s976; AProp | confirmed from APK strings |
| A149 | Leechers | المستهلكين | info | Property row: Leechers | s977; AProp | confirmed from APK strings |
| A150 | Selected files | الملفات المحددة | info | Property row: Selected files | s975; AProp | confirmed from APK strings |
| A151 | Pieces | القطع | info | Property row: Pieces | s979; AProp | confirmed from APK strings |
| A152 | Piece size | حجم القطعة | info | Property row: Piece size | s978; AProp | confirmed from APK strings |
| A153 | Threads per download | عدد الأجزاء لكل تحميل | info | Property row: Threads per download | s215; AProp | confirmed from APK strings |
| A154 | Download speed | سرعة التحميل | info | Property row: Download speed limit | s217; AProp | confirmed from APK strings |
| A155 | Upload speed | سرعة الرفع | info | Property row: Upload speed limit | s933; AProp | confirmed from APK strings |
| A156 | Message | رسالة | info | Property row: Message (last status/error) | s617; AProp | confirmed from APK strings |
| A157 | Downloading | التحميل | info | Property row: Downloading flags | s200; AProp | confirmed from APK strings |
| A158 | Scheduler | الجدولة | info | Property row: Scheduler | s250; AProp | confirmed from APK strings |
| A159 | After finishing | بعد الانتهاء | info | Property row: After finishing | s270; AProp | confirmed from APK strings |
| A160 | Checksum | المجموع الاختباري | info | Property row: Checksum (MD5 / SHA-1 / SHA-256) | s711; AProp | confirmed from APK strings |
| A161 | Resuming | الاستئناف | info | Property row: Resuming supported or not | s616; AProp | confirmed from APK strings |
| A162 | Creation time | وقت الإنشاء | info | Property row: Creation time (torrent) | s972; AProp | confirmed from APK strings |
| A163 | Addition time | وقت الإضافة | info | Property row: Addition time | s990; AProp | confirmed from APK strings |
| A164 | Starting time | وقت البدء | info | Property row: Starting time | s614; AProp | confirmed from APK strings |
| A165 | Finishing time | وقت الانتهاء | info | Property row: Finishing time | s615; AProp | confirmed from APK strings |
| A166 | Hash sum | مجموع التجزئة | info | Property row: Hash sum (info-hash) | s971; AProp | confirmed from APK strings |
| A167 | Comment | التعليق | info | Property row: Comment (torrent) | s970; AProp | confirmed from APK strings |
| A168 | Created in app | تم الإنشاء في التطبيق | info | Property row: Created in app (torrent) | s973; AProp | confirmed from APK strings |
| A169 | User-Agent | عميل المستخدم | info | Property row: User-Agent | s700; AProp | confirmed from APK strings |
| A170 | Proxy | البروكسي | info | Property row: Proxy | s1043; AProp | confirmed from APK strings |
| A171 | trackers | خوادم التتبع | info | Trackers label | s946 | confirmed from APK strings |
| A172 | copied | تم النسخ | message | "copied" toast when a property value is copied | s904 | confirmed from APK strings |
| A173 | Copy link | نسخ الرابط | action | Copy link | s1025 | confirmed from APK strings |

#### Site manager (per-site profile)

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A174 | Site manager | مدير المواقع | label | Title; list of sites with add/menu buttons; Clear all | s672; activity_site | confirmed from APK strings |
| A175 | Site | موقع | field | Site (host name) | s714; activity_site hname | confirmed from APK strings |
| A176 | Folder for files | مجلد الملفات | field | Folder for files for this site | s201; activity_site hpath | confirmed from APK strings |
| A177 | Simultaneous downloads | عدد التحميلات في نفس الوقت | number | Simultaneous downloads for this site | s213; activity_site loads | confirmed from APK strings |
| A178 | Threads per download | عدد الأجزاء لكل تحميل | number | Threads per download for this site | s215; activity_site thrds | confirmed from APK strings |
| A179 | Download speed | سرعة التحميل | number | Download speed for this site | s217; activity_site speds | confirmed from APK strings |
| A180 | Simultaneous seeding | التوزيع في نفس الوقت | number | Simultaneous seeding (torrent profile) | s963; activity_site uplss | confirmed from APK strings |
| A181 | Upload speed | سرعة الرفع | number | Upload speed (torrent profile) | s933; activity_site uplds | confirmed from APK strings |
| A182 | Downloading | التحميل | list | Downloading flags: Smart download, Auto-resume, Only via Wi-Fi, Sequential download, Seeding torrents | s200; activity_site hdown; ASite | confirmed from APK strings |
| A183 | User-Agent | عميل المستخدم | field | User-Agent for this site | s700; activity_site huser | confirmed from APK strings |
| A184 | Proxy | البروكسي | field | Proxy for this site | s1043; activity_site hprox | confirmed from APK strings |

#### Settings > Downloading

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A185 | Folder for files | مجلد الملفات | action | Folder picker; URI variant stored for SAF | s201; Pref key DOWN_DIRS | confirmed from APK strings |
| A186 | Create empty file — to accelerate downloading | إنشاء ملف فارغ — لتسريع التحميل | toggle | Pre-create the file before downloading | s202, s203; Pref key DOWN_FILENEW | confirmed from APK strings |
| A187 | Auto-resume — after error occurs and break connection — downloading will be resumed after | الاستئناف تلقائياً — بعد الأخطاء وانقطاع الاتصال — سيتم استئناف التحميل بعد | toggle | Auto-resume after errors and connection breaks | s204, s205, s206; Pref key DOWN_RESTART | confirmed from APK strings |
| A188 | Proxy | البروكسي | list | Global proxy; list of saved proxies (New / Change / Paste / File import / Clear list); entry format shown by hint "111.222.333.444:8080" (host:port); proxy type and authentication not present in strings | s1043; Pref keys DOWN_PROXY, DOWN_PROXY_LIST; Pref.w | confirmed from APK strings |
| A189 | Use profiles — for each type of connection | استعمال إعدادات مخصصة — لكل نوع اتصال | toggle | Use separate profiles for each type of connection | s207, s208; Pref key DOWN_PROFLAG | confirmed from APK strings |
| A190 | Profile settings for | الإعدادات المخصصة لـ | list | Profile being edited: "mobile internet" / "internet via Wi-Fi" (or the combined "mobile internet and Wi-Fi" when profiles are off) | s209; Pref key DOWN_PROFILE; s210 s211 s212 | confirmed from APK strings |
| A191 | mobile internet and Wi-Fi — mobile internet — internet via Wi-Fi | انترنت الهاتف والـWi-Fi — انترنت الهاتف — الانترنت عبر Wi-Fi | label | Profile names | s210, s211, s212; Pref.U | confirmed from APK strings |
| A192 | Simultaneous downloads — downloads | عدد التحميلات في نفس الوقت — تحميلات | number | Per profile. Default Wi-Fi 2 (code constant); slider maximum 5 inferred from constant next to the builder and vendor listing | s213, s214; Pref keys DOWN_LOADS_3G / _WF / _3GWF | confirmed from APK strings |
| A193 | Threads per download — threads | عدد الأجزاء لكل تحميل — أجزاء | number | Per profile. Defaults: mobile 4, Wi-Fi 6, combined 5 (code constants); maximum 16 inferred | s215, s216; Pref keys DOWN_THREADS_3G / _WF / _3GWF | confirmed from APK strings |
| A194 | Download speed | سرعة التحميل | number | Per profile speed limit slider; default 961 = top step (MAX, no limit); step table not readable; display unit follows Interface > Speed | s217; Pref keys _DOWN_SPEED_3G / _WF / _3GWF | confirmed from APK strings |
| A195 | Minimum size of thread — kbyte | أقل حجم للجزء — كيلوبايت | number | Minimum size of a thread in kbyte. Defaults: mobile 256, Wi-Fi 1024, combined 512 | s218, s219; Pref keys DOWN_MINSIZE_* | confirmed from APK strings |
| A196 | Maximum number of errors — errors | أقصى عدد من الأخطاء — أخطاء | number | Maximum number of errors before the download fails ("too many errors"). Default 128 | s220, s221; Pref keys DOWN_ERRORS_* | confirmed from APK strings |
| A197 | Pause after error — sec. | إيقاف مؤقت بعد الخطأ — ثواني | number | Pause after error in seconds. Default 16 | s222, s223; Pref keys DOWN_TIMEOUT_* | confirmed from APK strings |
| A198 | Multi-Threading | تعدد الأجزاء | list | Multi-Threading algorithm: Classic / Smart | s702; Pref keys DOWN_ALGORITM_*; s703 s704 | confirmed from APK strings |
| A199 | Classic — Smart | كلاسيكي — ذكي | label | Algorithm names Classic and Smart | s703, s704; Pref.U | confirmed from APK strings |
| A200 | User-Agent | عميل المستخدم | list | User-Agent preset per profile, or Custom. Preset strings found in code: Android WebView Chrome 121 (SM-S911B, default), Chrome 18 Galaxy Nexus, Android 4.1 "DV Build/Donut", Chrome 88 Windows, Firefox 54 Windows, Safari 10 macOS, MSIE 10, Opera 12.17; which of these appear in this list is not provable from strings | s700; Pref keys DOWN_USERAGENT_* | inferred from code strings |
| A201 | Custom | مخصص | field | Custom User-Agent text | s701; Pref key DOWN_CUSTOM | confirmed from APK strings |
| A202 | If the server limits multi-threading, or does not support resuming, try option: Left menu - Downloads - Smart download | إذا كان الخادم يضيق تعدد الأجزاء، أو لا يدعم الاستئناف، جرب هذا الخيار: القائمة اليسرى - التحميل - التحميل الذكي | message | Tip: if the server limits multi-threading or resume, try Smart download | s393; note key NOTE_SMARTDL | confirmed from APK strings |
| A203 | The file is created before downloading to speed up the process. If before downloading large files the process hangs - turn off the creation of an empty file. | يتم إنشاء الملف قبل التحميل لتسريع العملية. إذا كانت العملية تتشنج قبل تحميل الملفات الكبيرة - قم بتعطيل خاصية إنشاء الملف الفارغ. | message | Tip: turn off empty-file creation if large files hang before start | s399; note key NOTE_NEWFILE | confirmed from APK strings |
| A204 | To download a file larger than 4GB need to have a SD-card with the file system NTFS or exFAT | لتحميل ملف حجمة أكبر من 4 جيجابايت يجب أن يكون لديك بطاقة SD بنظام ملفات NTFS أو exFAT | message | Warning: files over 4 GB need exFAT/NTFS SD card | s391; note key NOTE_BIGSIZE | confirmed from APK strings |
| A205 | System allows downloading on SD-card only in temporary folder of program. But after uninstalling temporary folder will be deleted along with your files. | النظام يسمح بالتحميل على بطاقة SD فقط في مجلد مؤقت للتطبيق. لكن بعد إزالة تثبيت التطبيق سيتم حذف المجلد المؤقت بالإضافة إلى ملفاتك. | message | Warning: on SD card the system allows writing only in the app temp folder, removed on uninstall | s394; note key NOTE_KITKATE | confirmed from APK strings |

#### Settings > Torrent

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A206 | Download torrents | تحميل ملفات التورنت | toggle | Download torrents (enable torrent engine) | s910; Pref key TORR_FLAG | confirmed from APK strings |
| A207 | Sequential download | تحميل تتابعي | toggle | Sequential download | s911; Pref key TORR_SEQUENTIAL | confirmed from APK strings |
| A208 | Default trackers | خوادم التتبع الافتراضية | field | Default trackers (text list appended to torrents) | s953; Pref key TORR_TRACKERS | confirmed from APK strings |
| A209 | Seeding torrents | توزيع التورنت | toggle | Seeding torrents | s912; Pref key TORR_UPLOAD | confirmed from APK strings |
| A210 | Simultaneous seeding — seedings | التوزيع في نفس الوقت — عمليات توزيع | number | Simultaneous seeding; default 5 (code constant) | s963, s964; Pref key TORR_UPLOADMAX | confirmed from APK strings |
| A211 | Upload speed | سرعة الرفع | number | Upload speed limit; default 961 = top step (MAX) | s933; Pref key TORR_MAXUPLOADSPEED | confirmed from APK strings |
| A212 | Limit share ratio | الحد من معدل المشاركة | number | Limit share ratio (stop seeding at ratio); value range not readable (constant 900 seen, meaning unverified) | s965; Pref key TORR_UPLOADRATE | confirmed from APK strings |
| A213 | Limit seeding time | الحد من وقت التوزيع | number | Limit seeding time; unit shown with "minutes"; range not readable | s966; Pref key TORR_UPLOADTIME | confirmed from APK strings |
| A214 | Individual settings | الإعدادات الفردية | toggle | Individual settings: separate torrent folder and cataloging | s959; Pref key TORR_MYPATH | confirmed from APK strings |
| A215 | Cataloging | الفهرسة | toggle | Cataloging for torrents | s299; Pref key TORR_MYCATS | confirmed from APK strings |
| A216 | Folder for files | مجلد الملفات | action | Folder for torrent files | s201; Pref key TORR_FOLDER, TORR_FOLDER_URI | confirmed from APK strings |
| A217 | Auto-add torrents | إضافة التورنت تلقائياً | toggle | Auto-add torrents from a watch directory | s960; Pref key TORR_WATCHFLAG | confirmed from APK strings |
| A218 | Remove added torrents | إزالة ملفات التورنت المضافة | toggle | Remove added .torrent files from the watch directory | s958; Pref key TORR_WATCHREM | confirmed from APK strings |
| A219 | Watch directory | المسار للمراقبة | action | Watch directory picker | s961; Pref key TORR_WATCHPATH, TORR_WATCHPATH_URI | confirmed from APK strings |
| A220 | Number of connections | عدد الاتصالات | number | Number of connections (global). Default 210 | s930; Pref key TORR_MAXCONNECT | confirmed from APK strings |
| A221 | Number of connections per torrent | عدد الاتصالات لكل تورنت | number | Number of connections per torrent. Default 70 | s931; Pref key TORR_MAXCONNECTPER | confirmed from APK strings |
| A222 | Number of upload slots per torrent | عدد خانات الرفع لكل تورنت | number | Number of upload slots per torrent. Default 4 | s932; Pref key TORR_MAXUPLOADPER | confirmed from APK strings |
| A223 | Use DHT | استعمال DHT | toggle | Use DHT (bootstrap nodes in code: dht.libtorrent.org:25401, router.bittorrent.com:6881, router.utorrent.com:6881, dht.transmissionbt.com:6881, router.silotis.us:6881) | s920; Pref key TORR_DHT | confirmed from APK strings |
| A224 | Use LSD | استعمال LSD | toggle | Use LSD (local peer discovery) | s921; Pref key TORR_LSD | confirmed from APK strings |
| A225 | Use uTP | استعمال uTP | toggle | Use uTP | s922; Pref key TORR_UTP | confirmed from APK strings |
| A226 | Use uPnP | استعمال uPnP | toggle | Use UPnP port mapping | s923; Pref key TORR_UPNP | confirmed from APK strings |
| A227 | Use NAT-PMP | استعمال NAT-PMP | toggle | Use NAT-PMP port mapping | s924; Pref key TORR_NATPNP | confirmed from APK strings |
| A228 | Incoming connections | الاتصالات الواردة | toggle | Incoming connections (key name TORR_OUTGOING) | s913; Pref key TORR_OUTGOING | confirmed from APK strings |
| A229 | Anonymous mode | الوضع المتخفي | toggle | Anonymous mode | s914; Pref key TORR_ANONYMOUS | confirmed from APK strings |
| A230 | Encryption mode | وضع التشفير | list | Encryption mode: disable encryption / prefer encryption / require encryption | s940; Pref key TORR_ENCMODE | confirmed from APK strings |
| A231 | prefer encryption — require encryption — disable encryption | تفضيل التشفير — إلزام التشفير — تعطيل التشفير | label | Encryption mode values | s941, s942, s943; Pref key TORR_ENCMODE | confirmed from APK strings |
| A232 | Incoming connections | الاتصالات الواردة | toggle | Apply encryption to incoming connections | s944; Pref key TORR_ENCIN | confirmed from APK strings |
| A233 | Outgoing connections | الاتصالات الصادرة | toggle | Apply encryption to outgoing connections | s945; Pref key TORR_ENCOUT | confirmed from APK strings |
| A234 | Use random port | استعمال منفذ عشوائي | toggle | Use random port | s950; Pref key TORR_PORTRANDOM | confirmed from APK strings |
| A235 | Start of range | بداية المدى | number | Start of port range. Default 37000 | s951; Pref key TORR_PORTSTART | confirmed from APK strings |
| A236 | End of range | نهاية المدى | number | End of port range. Default 57010 | s952; Pref key TORR_PORTSTOP | confirmed from APK strings |
| A237 | Hidden or legacy torrent preference keys (Wi-Fi/charging conditions, move after completion) |  | number | Preference keys present with no matching visible string: TORR_WIFI, TORR_CHARGING, TORR_UWIFI, TORR_UCHARGING, TORR_MYWIFICHARG, TORR_UMYWIFICHARG (download/upload restricted to Wi-Fi / charging), TORR_MOVEFLAG, TORR_MOVEONLY, TORR_MOVEPATH, TORR_BEFORE. Value seen, meaning unverified | Pref.C | inferred from code strings |

#### Torrent status

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A238 | checking files | جار التحقق من الملفات | message | Status: checking files | s901 | confirmed from APK strings |
| A239 | torrent error | خطأ في التورنت | message | Status: torrent error | s1007 | confirmed from APK strings |

#### Settings > Notifications

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A240 | Pop-up messages — after finishing | الرسائل المنبثقة — بعد الانتهاء | toggle | Pop-up (toast) messages after finishing | s225, s226; Pref key NOTE_MESS | confirmed from APK strings |
| A241 | Service icon — in Notification Bar — need to restart program | أيقونة الخدمة — في شريط الإشعارات — يجب إعادة تشغل التطبيق | toggle | Service icon in the notification bar (foreground service notification); changing needs restart | s227, s228, s229; Pref key SERV_FLAG_2 | confirmed from APK strings |
| A242 | Priority | الأولولية | list | Priority of the service notification: max / high / default / low / min | s820; Pref key NOTE_IMPOS; s821-s825 | confirmed from APK strings |
| A243 | max — high — default — low — min | القصوى — مرتفعة — الافتراضية — منخفضة — الآدنى | label | Priority values | s821, s822, s823, s824, s825; Pref | confirmed from APK strings |
| A244 | Show — on lock screen | عرض — على شاشة القفل | toggle | Show service notification on lock screen | s814, s815; Pref key NOTE_LOCKS | confirmed from APK strings |
| A245 | Command buttons | أزرار الأوامر | list | Command buttons on the service notification (multi-choice, 8 slots NOTE_BUTT_0..7): Start all, Stop all, Add, Scheduler, Settings, Browser, Exit are the labels built in the service class | s230; Pref key NOTE_COMM, NOTE_BUTT_0..7; Back | confirmed from APK strings |
| A246 | Show command names | عرض أسماء الأوامر | toggle | Show command names under the buttons | s751 | confirmed from APK strings |
| A247 | Download statistics | إحصائيات التحميل | list | Download statistics shown in the service notification (multi-choice of 6): Percent, Downloaded, Size, Speed, Download time, Time left | s232; Pref keys NOTE_WINO_1..6 | confirmed from APK strings |
| A248 | Percent — Downloaded — Speed — Download time — Time left | النسبة المؤية — تم تحميل — السرعة — وقت التحميل — الوقت المتبقي | label | Statistic names: Percent, Downloaded, Speed, Download time, Time left | s233, s234, s236, s237, s238; Pref | confirmed from APK strings |
| A249 | Icons downloads — in Notification Bar | أيقونات التحميلات — في شريط الإشعارات | toggle | Per-download notifications ("Icons downloads" in Notification Bar) | s231, s228; Pref key NOTE_FLAG | confirmed from APK strings |
| A250 | Priority | الأولولية | list | Priority of per-download notifications: max / high / default / low / min | s820; Pref key NOTE_IMPOD | confirmed from APK strings |
| A251 | Show — on lock screen | عرض — على شاشة القفل | toggle | Show per-download notifications on lock screen | s814, s815; Pref key NOTE_LOCKD | confirmed from APK strings |
| A252 | Clear notifications — after closing program | مسح الإشعارات — بعد إغلاق البرنامج | toggle | Clear notifications after closing program | s807, s808; Pref key NOTE_CLEAR | confirmed from APK strings |
| A253 | Vibration | الاهتزاز | toggle | Vibration master switch | s239; Pref key VIBR_FLAG | confirmed from APK strings |
| A254 | Vibration of intercept — millisec. | الاهتزاز عند الاعتراض — ملي ثانية. | number | Vibration of intercept, milliseconds. Default 50 (slider max 900 inferred) | s240, s243; Pref key VIBR_ADD_2 | confirmed from APK strings |
| A255 | Vibration of success | الاهتزاز عند النجاح | number | Vibration of success. Default 150 ms | s241; Pref key VIBR_FUL_2 | confirmed from APK strings |
| A256 | Vibration of error | الاهتزاز عند الخطأ | number | Vibration of error. Default 300 ms | s242; Pref key VIBR_ERR_2 | confirmed from APK strings |
| A257 | Vibration of total finish | الاهتزاز عند الانتهاء الإجمالي | number | Vibration of total finish (all downloads done). Default 500 ms | s991; Pref key VIBR_FIN_2 | confirmed from APK strings |
| A258 | Sounds | الأصوات | toggle | Sounds master switch | s244; Pref key SOND_FLAG | confirmed from APK strings |
| A259 | Sound of intercept | الصوت عند الاعتراض | list | Sound of intercept; default bundled Add.mp3; picker Internal / External | s245; Pref key SOND_ADD; res/raw/add.mp3 | confirmed from APK strings |
| A260 | Sound of success | الصوت عند النجاح | list | Sound of success; default Done.mp3 | s246; Pref key SOND_FUL; res/raw/done.mp3 | confirmed from APK strings |
| A261 | Sound of error | الصوت عند الخطأ | list | Sound of error; default Error.mp3 | s247; Pref key SOND_ERR; res/raw/error.mp3 | confirmed from APK strings |
| A262 | Sound of total finish | الصوت عند الانتهاء الإجمالي | list | Sound of total finish; default Finish.mp3 | s992; Pref key SOND_FIN; res/raw/finish.mp3 | confirmed from APK strings |
| A263 | Internal — External | الأصوات الداخلية — الأصوات الخارجية | label | Sound source: Internal / External | s248, s249 | confirmed from APK strings |
| A264 | Stream | البث | list | Audio stream used for sounds: music / notification / alarm / ring / system | s675; Pref key SOND_CHAN; s676-s680 | confirmed from APK strings |
| A265 | alarm — music — notification — ring — system | منبه — موسيقى — إشعار — رنين — النظام | label | Stream values | s676, s677, s678, s679, s680; Pref | confirmed from APK strings |
| A266 | Icon of service does not allow the system to close the program. If downloading is interrupted in background - turn on the service icon. | أيقونة الخدمة تمنع النظام من إغلاق التطبيق. إذا تمت عرقلة التحميل في الخلفية - قم بتفعيل أيقونة الخدمة. | message | Tip: the service icon prevents the system from closing the app | s396; note key NOTE_NOTICON | confirmed from APK strings |

#### Settings > Automation

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A267 | Add downloads | إضافة التحميلات | list | Add downloads: to top of list / to bottom of list | s276; Pref key DOWN_ADD; s277 s278 | confirmed from APK strings |
| A268 | to top of list — to bottom of list | إلى أعلى القائمة — إلى أسفل القائمة | label | Values: to top of list / to bottom of list | s277, s278; Pref | confirmed from APK strings |
| A269 | After finishing | بعد الانتهاء | list | After finishing (multi-choice, keys DOWN_NEXT0..6): Send, Delete, Open, Exit, turn off Wi-Fi (also turn off mobile internet string) | s270; Pref keys DOWN_NEXT0..6 | confirmed from APK strings |
| A270 | turn off mobile internet — turn off Wi-Fi | تعطيل انترنت الهاتف — تعطيل الـWi-Fi | label | After-finishing values: turn off mobile internet, turn off Wi-Fi (network switching depends on Android version) | s273, s274; Pref | confirmed from APK strings |
| A271 | Auto-interception links — from clipboard | اعتراض الروابط تلقائياً — من الحافظة | toggle | Auto-interception of links from clipboard | s279, s280; Pref key _INTR_FLAG | confirmed from APK strings |
| A272 | Auto-request for information — after opening the Editor | طلب المعلومات تلقائياً — بعد فتح المحرر | toggle | Auto-request for information (size/name) after opening the Editor | s281, s282; Pref key _INTR_SIZE | confirmed from APK strings |
| A273 | Auto-open web-pages — through the built-in Browser | فتح صفحات الويب تلقائياً — عبر المتصفح المدمج | toggle | Auto-open web-pages through the built-in Browser | s283, s284; Pref key BRWR_AUTO | confirmed from APK strings |
| A274 | Auto-add downloads — without opening the Editor — added to list | إضافة التحميلات تلقائياً — بدون فتح المحرر — أضيف إلى القائمة | toggle | Auto-add downloads without opening the Editor ("added to list" toast) | s285, s286, s287; Pref key EDIT_FLAG | confirmed from APK strings |
| A275 | Auto-start downloads — after adding | بدء التحميلات تلقائياً — بعد إضافتها | toggle | Auto-start downloads after adding | s288, s289; Pref key EDIT_AUTO | confirmed from APK strings |
| A276 | Auto-start downloads — after starting service | بدء التحميلات تلقائياً — بعد بدأ الخدمة | toggle | Auto-start downloads after starting service | s288, s741; Pref key SERV_RUNS | confirmed from APK strings |
| A277 | Auto-start service — after turning on phone | بدء الخدمة تلقائياً — بعد تشغيل الهاتف | toggle | Auto-start service after turning on phone (BOOT_COMPLETED) | s264, s265; Pref key SERV_AUTO; receiver Deep | confirmed from APK strings |
| A278 | Auto-stop service — if program is inactive — minutes | إيقاف الخدمة تلقائياً — إذا كان التطبيق غير نشط — دقائق | number | Auto-stop service if program is inactive, after N minutes (constant 90 seen next to the control, meaning unverified) | s266, s267, s730; Pref key SERV_STOP_2 | confirmed from APK strings |
| A279 | Start/stop downloads — after turning on/off Wi-Fi | بدء/إيقاف التحميلات — بعد تشغيل/تعطيل الـWi-Fi | toggle | Start/stop downloads after turning on/off Wi-Fi | s292, s293; Pref key WIFI_AUTO | confirmed from APK strings |
| A280 | Only via Wi-Fi — ignore mobile internet | فقط عبر الـWi-Fi — تجاهل انترنت الهاتف | toggle | Only via Wi-Fi (ignore mobile internet) | s290, s291; Pref key WIFI_FLAG | confirmed from APK strings |
| A281 | Auto-start downloads — after connecting to Wi-Fi | بدء التحميلات تلقائياً — بعد الاتصال بالـWi-Fi | toggle | Auto-start downloads after connecting to Wi-Fi | s288, s742; Pref key WIFI_AUTO_S | confirmed from APK strings |
| A282 | Auto-stop downloads — if file size is big for mobile internet — if file size is larger than | إيقاف التحميلات تلقائياً — إذا كان حجم الملف كبير بالنسبة لإنترنت الهاتف — إذا كان حجم الملف أكبر من | number | Auto-stop downloads if file size is big for mobile internet: threshold "if file size is larger than N" (constant 900 seen, unit not readable) | s294, s731, s732; Pref key LARGE_FLAG | confirmed from APK strings |
| A283 | Auto-start downloads — after connecting to Wi-Fi | بدء التحميلات تلقائياً — بعد الاتصال بالـWi-Fi | toggle | Resume those large downloads after connecting to Wi-Fi | s288, s742; Pref key LARGE_AUTO_S | confirmed from APK strings |
| A284 | Auto-stop downloads — if battery level is low — if battery level is less than | إيقاف التحميلات تلقائياً — إذا كانت البطارية منخفضة — إذا كانت البطارية أقل من | number | Auto-stop downloads if battery level is less than N percent (constant 90 seen as bound) | s294, s295, s296; Pref key POWR_STOP | confirmed from APK strings |
| A285 | Start/stop downloads — after start/stop of charging | بدء/إيقاف التحميلات — بعد بدء/انتهاء الشحن | toggle | Start/stop downloads after start/stop of charging | s292, s297; Pref key POWR_AUTO | confirmed from APK strings |
| A286 | Auto-start downloads — after restoring battery level | بدء التحميلات تلقائياً — بعد استعادة نسبة البطارية | toggle | Auto-start downloads after restoring battery level | s288, s743; Pref key POWR_AUTO_S | confirmed from APK strings |
| A287 | Clear finished downloads — older than — days | مسح التحميلات المكتملة — الأقدم من — أيام | number | Clear finished downloads older than N days (constant 365 seen as bound) | s810, s811, s812; Pref key OLDER_AUTO | confirmed from APK strings |
| A288 | Disable Editor from System — Editor will not intercept files | تعطيل المحرر من النظام — المحرر لن يعترض الملفات | toggle | Disable Editor from System (Editor will not intercept files) | s804, s805; Pref key AEDIT_FLAG; aliases AEditorBrow/AEditorTorr | confirmed from APK strings |
| A289 | Keep the Screen On | إبقاء الشاشة تعمل | toggle | Keep the screen on | s735; Pref key LIST_KEEP | confirmed from APK strings |
| A290 | First tile action | إجراء الإعداد السريع الأول | list | First Quick Settings tile action: Service of app, List of downloads, Editor +, Paste, Browser, Settings, Scheduler | s1052; Pref key TILE_FIRST (default "0") | confirmed from APK strings |
| A291 | Second tile action | إجراء الإعداد السريع الثاني | list | Second tile action: same family (Service of app, List of downloads, Settings, Scheduler...); default "-1" = disabled | s1053; Pref key TILE_SECOND | confirmed from APK strings |
| A292 | Service of app — List of downloads | خدمة التطبيق — قائمة التحميلات | label | Tile action names: Service of app, List of downloads | s1054, s1055; Pref | confirmed from APK strings |
| A293 | Automation | المهام التلقائية | label | Section title Automation | s263; Pref | confirmed from APK strings |

#### Settings > Cataloging

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A294 | Sort files — into folders by category | ترتيب الملفات — في مجلدات حسب الفئة | toggle | Sort files into folders by category; per-category enable flags | s300, s640; Pref keys CATS_FLAG, CATS_ARCHIVE/PROGRAM/VIDEO/MUSIC/IMAGE/TEXT/OTH | confirmed from APK strings |
| A295 | Folder name | اسم المجلد | field | Folder name per category (defaults = category names) | s301; Pref keys NAME_ARCHIVE/PROGRAM/VIDEO/MUSIC/IMAGE/TEXT/OTH | confirmed from APK strings |
| A296 | Extensions | الصيغ | field | Editable extension list per category. Built-in defaults are long comma lists (e.g. Archives: zip,rar,cab,tar,7z,gz,...; Programs: apk,exe,sis,ipa,xap,jar,...,xapk,...; Video: avi,mp4,mkv,3gp,wmv,flv,...; Music: mp3,aac,ac3,wma,ogg,flac,...; Images: jpg,gif,png,jpeg,...; Documents: doc,xls,pdf,txt,djvu,...) | s302; Pref keys TYPE_ARCHIVE/PROGRAM/VIDEO/MUSIC/IMAGE/TEXT | confirmed from APK strings |
| A297 | Folder for files | مجلد الملفات | action | Folder for files per category (with SAF URI) | s201; Pref keys PATH_*/PATH_*_URI | confirmed from APK strings |
| A298 | Others — Archives — Programs — Video — Music — Images — Documents | آخرى — ملفات مضغوطة — برامج — فيديو — موسيقى — صور — مستندات | label | Categories: Others, Archives, Programs, Video, Music, Images, Documents | s303, s304, s305, s306, s307, s308, s309; Pref | confirmed from APK strings |

#### Settings > Scheduler

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A299 | Download files — on schedule | تحميل الملفات — في جدول زمني | toggle | Download files on schedule | s251, s252; Pref key SCHD_FLAG; receiver ReceiverPlan; actions com.dv.get.ACTION_PLANNING_START/STOP | confirmed from APK strings |
| A300 | Start time | وقت البدء | field | Start time (HH:MM). Default 00:01 | s253; Pref key SCHD_START | confirmed from APK strings |
| A301 | Stop time | وقت الإيقاف | field | Stop time (HH:MM). Default 07:59 | s254; Pref key SCHD_STOP | confirmed from APK strings |
| A302 | Turn on/off mobile internet — after starting/stopping | تشغيل/إيقاف انترنت الهاتف — بعد البدء/الإيقاف | toggle | Turn on/off mobile internet after starting/stopping | s255, s257; Pref key SCHD_MOBI | confirmed from APK strings |
| A303 | Turn on/off Wi-Fi — after starting/stopping | تشغيل/إيقاف الـWi-Fi — بعد البدء/الإيقاف | toggle | Turn on/off Wi-Fi after starting/stopping | s256, s257; Pref key SCHD_WIFI; CHANGE_WIFI_STATE permission | confirmed from APK strings |
| A304 | Prohibit notifications — to silent mode | منع التنبيهات — في وضع الصامت | toggle | Prohibit notifications (switch to silent mode) during schedule | s258, s259; Pref key SCHD_MODE | confirmed from APK strings |
| A305 | Turn off scheduler — after stopping | تعطيل الجدولة — بعد التوقف | toggle | Turn off scheduler after stopping (one-shot instead of daily) | s260, s261; Pref key SCHD_REPE | confirmed from APK strings |
| A306 | Close program — after stopping | إغلاق التطبيق — بعد التوقف | toggle | Close program after stopping | s262, s261; Pref key SCHD_EXIT | confirmed from APK strings |
| A307 | Use system alarm clock — for precise work in background | استعمال ساعة منبه النظام — للعمل الدقيق في الخلفية | toggle | Use system alarm clock for precise work in background | s715, s716; Pref key SCHD_ALARM; SCHEDULE_EXACT_ALARM | confirmed from APK strings |
| A308 | For downloading on schedule requires a running service of program. Do not close the service after enabling the scheduler. | التحميل على الجدول الزمني يتطلب تشغيل خدمة التطبيق. لا تغلق الخدمة بعد تفعيل الجدولة. | message | Tip: scheduling needs the running service | s398; note key NOTE_PLANING | confirmed from APK strings |

#### Settings > Top window

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A309 | Top window — Show window — over all windows | النافذة العليا — عرض النافذة العليا — فوق جميع النوافذ | toggle | Show window over all windows (overlay progress) | s311, s312, s313; Pref key TOPW_FLAG; SYSTEM_ALERT_WINDOW | confirmed from APK strings |
| A310 | Download statistics | إحصائيات التحميل | list | Statistics shown in the overlay (6 flags): Percent, Downloaded, Size, Speed, Download time, Time left | s232; Pref keys TOPW_WINO1..6 | confirmed from APK strings |
| A311 | Color of text | لون النص | list | Color of text | s318; Pref key TOPW_TCOLR | confirmed from APK strings |
| A312 | Background color | لون الخلفية | list | Background color | s319; Pref key TOPW_BCOLR | confirmed from APK strings |
| A313 | Color of progress-bar | لون شريط التقدم | list | Color of progress-bar | s320; Pref key TOPW_PCOLR | confirmed from APK strings |
| A314 | Transparency of window | شفافية النافذة | number | Transparency of window. Default 70 (0-100 scale inferred) | s321; Pref key TOPW_ALPHA_3 | confirmed from APK strings |
| A315 | Width of window — pixels | عرض النافذة — بكسل | number | Width of window in pixels. Default 350 | s314, s317; Pref key TOPW_WIDTH_3 | confirmed from APK strings |
| A316 | Height of line | ارتفاع الخط | number | Height of line. Default 37 | s315; Pref key TOPW_HEIGHT_3 | confirmed from APK strings |
| A317 | Size of text | حجم النص | number | Size of text. Default 9 | s316; Pref key TOPW_SIZE_3 | confirmed from APK strings |
| A318 | Horizontal alignment — left — right | المحاذاة الأفقية — يسار — يمين | list | Horizontal alignment: left / right | s322, s323, s324; Pref key TOPW_HORI | confirmed from APK strings |
| A319 | Vertical alignment — top — bottom | المحاذاة العمودية — أعلى — أسفل | list | Vertical alignment: top / bottom | s325, s326, s327; Pref key TOPW_VERT | confirmed from APK strings |
| A320 | Horizontal offset | الإزاحة الأفقية | number | Horizontal offset | s328; Pref key TOPW_XCOORD_3 | confirmed from APK strings |
| A321 | Vertical offset | الإزاحة العمودية | number | Vertical offset | s329; Pref key TOPW_YCOORD_3 | confirmed from APK strings |

#### Settings > Interface

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A322 | Material You |  | toggle | Material You dynamic colours | s1081; Pref key COLR_YOU | confirmed from APK strings |
| A323 | Individual settings | الإعدادات الفردية | toggle | Individual settings (custom colours instead of presets) | s959; Pref key COLR_CUS | confirmed from APK strings |
| A324 | Theme — light — dark | التنسيق — فاتح — مظلم | list | Theme: light / dark | s331, s332, s333; Pref key COLR_THEM_3 | confirmed from APK strings |
| A325 | Accent | اللون الثانوي | list | Accent colour (per theme) | s1073; Pref key COLR_ACCENT_LIGHT / _BLACK | confirmed from APK strings |
| A326 | Background color of bars | لون خلفية الأشرطة | list | Background color of bars | s1060; Pref key COLR_TOOLBAR_LIGHT / _BLACK | confirmed from APK strings |
| A327 | Background color of list | لون خلفية القائمة | list | Background color of list | s334; Pref key COLR_MAIN_LIGHT_2 / COLR_MAIN_BLACK_3 | confirmed from APK strings |
| A328 | Color of filename | لون اسم الملف | list | Color of filename | s335; Pref key COLR_NAME_* | confirmed from APK strings |
| A329 | Color of information | لون المعلومات | list | Color of information | s336; Pref key COLR_INFO_* | confirmed from APK strings |
| A330 | Background color of progress-bar | لون خلفية شريط التقدم | list | Background color of progress-bar | s337; Pref key COLR_BACK_* | confirmed from APK strings |
| A331 | Color of progress-bar | لون شريط التقدم | list | Color of progress-bar | s338; Pref key COLR_PROG_* | confirmed from APK strings |
| A332 | Color of creating file | لون إنشاء الملف | list | Color of creating file (pre-allocation progress) | s339; Pref key COLR_CRET_* | confirmed from APK strings |
| A333 | Success message | رسالة النجاح | list | Colour of success message | s736; Pref key COLR_SUCCESS_* | confirmed from APK strings |
| A334 | Error message | رسالة الخطأ | list | Colour of error message | s737; Pref key COLR_ERROR_* | confirmed from APK strings |
| A335 | Size | الحجم | list | Size units style: "g m k" or "G M K", "b" or "B" | s119; Pref key COLR_WIZE1..4 | confirmed from APK strings |
| A336 | Speed — current speed — average speed — byte/sec. — bit/sec. | السرعة — السرعة الحالية — متوسط السرعة — بايت في الثانية — بت في الثانية | list | Speed display: current speed / average speed; byte/sec. / bit/sec. | s236, s341, s342, s343, s344; Pref key COLR_WINI1..4 | confirmed from APK strings |
| A337 | Additional statistics | إحصائيات إضافية | list | Additional statistics in list rows: Percent, Download speed, Addition time, Finishing time, Mark started download (if resuming is not supported), Mark finished download (if file does not exist in folder) | s744; Pref key STAT_PROC, STAT_SPEEDMAX, STAT_TIMEADD, STAT_TIMEFIN, STAT_NOTRESUME, STAT_NOTEXISTS | confirmed from APK strings |
| A338 | Mark started download — if resuming is not supported | تعليم التحميل الذي بدأ — إذا كان الاستئناف غير مدعوم | toggle | Mark started download if resuming is not supported | s745, s746; Pref key STAT_NOTRESUME | confirmed from APK strings |
| A339 | Mark finished download — if file does not exist in folder | تعليم التحميل المكتمل — إذا كان الملف غير موجود في المجلد | toggle | Mark finished download if file does not exist in folder | s747, s748; Pref key STAT_NOTEXISTS | confirmed from APK strings |
| A340 | Single list — combine Queue and Finished | قائمة موحدة — دمج قائمة الانتظار وقائمة المكتملة | toggle | Single list: combine Queue and Finished | s130, s689; Pref key LIST_TABS | confirmed from APK strings |
| A341 | Swap side menus — swap Left and Right menus | تبديل القوائم الجانبية — تبديل القائمتين اليمنى واليسرى | toggle | Swap Left and Right menus | s1074, s1075; Pref key LIST_INVRT | confirmed from APK strings |
| A342 | Hide Left menu — for tablets in landscape orientation | إخفاء القائمة اليسرى — للأجهزة اللوحية في الوضع الأفقي | toggle | Hide Left menu for tablets in landscape orientation (permanent side pane otherwise) | s346, s347; Pref key LIST_LEFT | confirmed from APK strings |
| A343 | Colored icons — in menus and dialogs | أيقونات ملونة — في القوائم والنوافذ | toggle | Colored icons in menus and dialogs | s1068, s1069; Pref key LIST_COLI | confirmed from APK strings |
| A344 | Top bar at bottom — for list of downloads | الشريط العلوي في الأسفل — في قائمة التحميلات | toggle | Top bar at bottom for list of downloads | s1067, s1063; Pref key LIST_TOPB | confirmed from APK strings |
| A345 | Bottom action bar — for list of downloads | شريط الإجراءات السفلي — في قائمة التحميلات | toggle | Bottom action bar for list of downloads | s1062, s1063; Pref key LIST_BOTT | confirmed from APK strings |
| A346 | Buttons in menu | الأزرار في القائمة | list | Buttons in menu: choose which of 8 bar buttons move into the menu | s345; Pref key COLR_BUTT2, 4, 5, 6, 7, 9, 11, 88 | confirmed from APK strings |
| A347 | Bottom action bar — in left menu | شريط الإجراءات السفلي — في القائمة اليسرى | toggle | Bottom action bar in left menu | s1062, s1064; Pref key LIST_BOTL | confirmed from APK strings |
| A348 | Swap buttons — Exit and Browser in Left menu | تبديل أزرار — الخروج والمتصفح في القائمة اليسرى | toggle | Swap buttons Exit and Browser in Left menu | s673, s674; Pref key LIST_REVE | confirmed from APK strings |
| A349 | Palette — Presets | لوحة الألوان — الألوان المسبقة | action | Colour picker dialog with Palette and Presets tabs (dialog_color, custom_palette) | s752, s753; layout dialog_color | confirmed from APK strings |
| A350 | Show in menu | عرض في القائمة | toggle | Show in menu | s1009 | confirmed from APK strings |

#### Settings > Browser

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A351 | Visit history | تاريخ الزيارات | toggle | Visit history (keep history) | s161; Pref key BROW_HIST | confirmed from APK strings |
| A352 | Enable JavaScript | تمكين جافا سكريبت | toggle | Enable JavaScript | s163; Pref key BROW_JAVA | confirmed from APK strings |
| A353 | Load images | تحميل الصور | toggle | Load images | s164; Pref key BROW_IMAG | confirmed from APK strings |
| A354 | Save open tabs | حفظ الألسنة المفتوحة | toggle | Save open tabs between sessions | s1040; Pref key BROW_SAVE | confirmed from APK strings |
| A355 | Playing video in landscape | تشغيل الفيديو في الوضف الأفقي | toggle | Playing video in landscape (full-screen video) | s1041; Pref key BROW_FULL | confirmed from APK strings |
| A356 | Folders with bookmarks at top | عرض مجلدات العلامات في الأعلى | toggle | Folders with bookmarks at top | s1037; Pref key BROW_FOLD | confirmed from APK strings |
| A357 | Dark web mode | وضع الإنترنت المظلم | toggle | Dark web mode (force dark pages) | s1027; Pref key BROW_DARK | confirmed from APK strings |
| A358 | Search system | نظام البحث | list | Search system; engine URLs in code: Google, Bing, Yahoo, Baidu, Yandex | s1042; Pref key BROW_SERC | confirmed from APK strings |
| A359 | User-Agent | عميل المستخدم | list | Browser User-Agent preset | s700; Pref key BROW_USER | confirmed from APK strings |
| A360 | Custom | مخصص | field | Custom browser User-Agent | s701; Pref key BROW_USEM | confirmed from APK strings |
| A361 | Pop-up tabs | الألسنة المنبثقة | toggle | Pop-up tabs allowed | s166; Pref key BROW_TABS | confirmed from APK strings |
| A362 | Question — New tab — In background — Open | السؤال — في لسان جديد — في الخلفية — فتح | list | How pop-up/new-window links open: Question / New tab / In background / Open | s1028, s160, s1024, s111; Pref key BROW_TABB | confirmed from APK strings |
| A363 | Block Ads | منع الإعلانات | toggle | Block Ads (hosts-based ad blocker; bundled list res/raw/alive_hosts.txt) | s1001; Pref key BROW_ADSB | confirmed from APK strings |
| A364 | Auto-update hosts — every — days | تحديث العناوين تلقائياً — كل — أيام | number | Auto-update hosts every N days | s1030, s1031, s1032; Pref key BROW_HOST | confirmed from APK strings |
| A365 | Host sources — sources | مصادر العناوين — مصادر | field | Host sources (list of URLs; default https://adm.dimonvideo.ru/alive_hosts.txt; hint "http:\\ex.com\path\hosts.txt") | s1047, s1048; Pref key BROW_SORC | confirmed from APK strings |
| A366 | Clear cookies | مسح ملفات تعريف الارتباط | action | Clear cookies | s816; Pref | confirmed from APK strings |
| A367 | Clear history | مسح التاريخ | action | Clear history | s826; Pref | confirmed from APK strings |
| A368 | Clear cache | مسح ذاكرة التخزين المؤقت | action | Clear cache | s356; Pref | confirmed from APK strings |
| A369 | Browser icon in Launcher | إظهار أيقونة المتصفح في مشغل التطبيقات | toggle | Browser icon in Launcher (enables alias com.dv.get.WebIcon) | s750; Pref key BROW_ICON | confirmed from APK strings |
| A370 | Disable Browser from System — Built-in Browser will not open web-pages | تعطيل المتصفح من النظام — لن يقوم المتصفح بفتح صفحات الويب | toggle | Disable Browser from System (alias com.dv.get.WebBrow stops handling http/https) | s802, s803; Pref key BROW_FLAG | confirmed from APK strings |
| A371 | Swap side menus — swap Left and Right menus | تبديل القوائم الجانبية — تبديل القائمتين اليمنى واليسرى | toggle | Swap side menus in browser | s1074, s1075; Pref key WEBL_INVRT | confirmed from APK strings |
| A372 | Reverse order — open tabs in Left Menu | عكس الترتيب — فتح الألسنة في القائمة اليسرى | toggle | Reverse order of open tabs in Left Menu | s1076, s1077; Pref key WEBL_RVRS | confirmed from APK strings |
| A373 | Address bar at bottom | شريط العنوان في الأسفل | toggle | Address bar at bottom | s1066; Pref key WEBL_TOPB | confirmed from APK strings |
| A374 | Bottom action bar — for context menu | شريط الإجراءات السفلي — لقائمة السياق | toggle | Bottom action bar for context menu | s1062, s1065; Pref key WEBL_BOTT | confirmed from APK strings |
| A375 | Option list — in left menu | عرض قائمة الخيارات — في القائمة اليسرى | toggle | Option list in left menu | s1070, s1064; Pref key WEBL_OPTS | confirmed from APK strings |
| A376 | Bottom action bar — in left menu | شريط الإجراءات السفلي — في القائمة اليسرى | toggle | Bottom action bar in browser left menu | s1062, s1064; Pref key WEBL_BOTL | confirmed from APK strings |

#### Browser

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A377 | Url | الرابط | field | Address bar (hint "Url"); search fallback through selected engine | s150; Web | confirmed from APK strings |
| A378 | Back | السابق | action | Back | s153; Web | confirmed from APK strings |
| A379 | Forward | التالي | action | Forward | s154; Web | confirmed from APK strings |
| A380 | Home | الرئيسية | action | Home | s155; Web | confirmed from APK strings |
| A381 | Refresh | تحديث | action | Refresh page | s015; Web | confirmed from APK strings |
| A382 | Tabs | الألسنة | label | Tabs list in left drawer, with paste and close-all buttons | s159; Web | confirmed from APK strings |
| A383 | New tab | في لسان جديد | action | New tab | s160; Web | confirmed from APK strings |
| A384 | Bookmarks | العلامات | action | Bookmarks (with folders: Folder, New folder) | s156; Web | confirmed from APK strings |
| A385 | History | التاريخ | action | History | s157; Web | confirmed from APK strings |
| A386 | To bookmarks | إضافة إلى العلامات | action | To bookmarks (add current page) | s158; Web | confirmed from APK strings |
| A387 | Media Sniffer | ملتقط الوسائط | toggle | Media Sniffer on/off (drawer option B162) | s162; Web | confirmed from APK strings |
| A388 | Desktop mode | وضع سطح المكتب | toggle | Desktop mode (drawer option) | s165; Web | confirmed from APK strings |
| A389 | Media | الوسائط | label | Right drawer "Media": list of sniffed media with clear button | s1038; Web | confirmed from APK strings |
| A390 | Video | الفيديو | label | Video item label in media list | s1011; Web | confirmed from APK strings |
| A391 | blocked new tab | تم حجب لسان جديد | message | "blocked new tab" notice from pop-up blocker | s167; Web | confirmed from APK strings |
| A392 | Current tab — Others tab — All tab | اللسان الحالي — الألسنة الأخرى — جميع الألسنة | action | Close tabs: Current tab / Others tab / All tab | s1021, s1022, s1023; Web | confirmed from APK strings |
| A393 | In background | في الخلفية | action | Open link in background tab | s1024; Web | confirmed from APK strings |
| A394 | Copy link | نسخ الرابط | action | Copy link (link long-press) | s1025; Web | confirmed from APK strings |
| A395 | Send | مشاركة | action | Send page link (ACTION_SEND text/plain) | s110; Web | confirmed from APK strings |
| A396 | Open | فتح | action | Open in external app | s111; Web | confirmed from APK strings |
| A397 | Save image | حفظ الصورة | action | Save image (image long-press) | s1; Web | confirmed from APK strings |
| A398 | Folder — New folder | المجلد — مجلد جديد | action | Bookmark folder / New folder | s1036, s124; Web | confirmed from APK strings |
| A399 | Ad blocker is outdated — Ad blocker update — Update manually | مانع الإعلانات يحتاج إلى تحديث — تحديث مانع الإعلانات — التحديث يدوياً | message | Ad blocker is outdated banner; Ad blocker update; Update manually | s1034, s1035, s1033; Web | confirmed from APK strings |
| A400 | Import list — Export list | استيراد قائمة — تصدير القائمة | action | Import list / Export list (bookmarks or hosts list) | s1045, s1046; Web | confirmed from APK strings |
| A401 | Authorization — username — password | الصلاحية — اسم المستخدم — كلمة المرور | dialog | HTTP authorization dialog: username, password | s705, s706, s707; Web | confirmed from APK strings |
| A402 | SSL Certificate Error — Date of certificate is invalid. — Certificate is expired. — Hostname mismatch. — Certificate is not yet valid. — Certificate is not trusted. — Certificate is invalid. — Do you want to continue anyway? | خطأ شهادة SSL — تاريخ الشهادة غير صالح. — الشهادة منتهية الصلاحية. — اسم المضيف غير متطابق. — الشهادة غير صالحة بعد. — الشهادة غير موثوقة. — الشهادة غير صالحة. — هل تريد الاستمرار على أي حال؟ | dialog | SSL certificate error dialog with reasons (date invalid, expired, hostname mismatch, not yet valid, not trusted, invalid) and "continue anyway?" | s720, s721, s722, s723, s724, s725, s726, s727; Web | confirmed from APK strings |
| A403 | WebView error | خطأ WebView | message | WebView error | s1078; Web | confirmed from APK strings |
| A404 | New — Change — File | جديد — تغيير — ملف | action | List editing buttons: New / Change / File | s1044, s013, s1049; Web | confirmed from APK strings |

#### Settings > Data

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A405 | Export list of downloads | تصدير قائمة التحميلات | action | Export list of downloads to a .db file | s350; Pref keys DATA_IMP1, DATA_IMP1_URI; ".db" | confirmed from APK strings |
| A406 | Import list of downloads | استيراد قائمة تحميلات | action | Import list of downloads from a .db file | s351; Pref | confirmed from APK strings |
| A407 | Export settings | تصدير الإعدادات | action | Export settings to an .xml file | s352; Pref keys DATA_IMP2, DATA_IMP2_URI; ".xml" | confirmed from APK strings |
| A408 | Import settings | استيراد الإعدادات | action | Import settings from an .xml file | s353; Pref | confirmed from APK strings |
| A409 | Reset settings | إعادة تعيين الإعدادات | action | Reset settings to defaults | s354; Pref | confirmed from APK strings |
| A410 | successfully saved — successfully loaded — error saving — error loading | تم الحفظ بنجاح — تم الاسترجاع بنجاح — خطأ في الحفظ — خطأ في الاسترجاع | message | Results: successfully saved / successfully loaded / error saving / error loading | s358, s359, s360, s361 | confirmed from APK strings |
| A411 | Data | البيانات | label | Section title Data | s348; Pref | confirmed from APK strings |

#### About, help and purchase

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A412 | About — Version — Author — Icon — Thanks | حول — الإصدار — المطور — الأيقونة — شكراً للمترجم | info | About dialog: Version, Author, Icon, Thanks | s362, s363, s364, s365, s366; dialog_about | confirmed from APK strings |
| A413 | Dmitrij Voronoj — Albert Gazetdinov — Ali Gamidov | Omar Namis Mostafa omarjokr@gmail.com | info | Credits: author and icon/thanks names | s370, str01, str02 | confirmed from APK strings |
| A414 | Send feedback — admandtorrent@gmail.com | إرسال ملاحظات | action | Send feedback by e-mail (admandtorrent@gmail.com) | s367, str00 | confirmed from APK strings |
| A415 | Rate this App — market://details?id=com.dv.adm | تقييم هذا التطبيق | action | Rate this App (market://details?id=com.dv.adm) | s368, str03 | confirmed from APK strings |
| A416 | Privacy policy — https://advancedapp.kz/privacy_policy_en.htm | سياسة الخصوصية | action | Privacy policy link | s801, str04 | confirmed from APK strings |
| A417 | Need help? — FAQ — Chat — Email | تحتاج إلى مساعدة؟ — الأسئلة الشائعة — الدردشة — البريد الإلكتروني | action | Need help? FAQ (str05 faq_en.htm), Chat, Email | s915, s916, s917, s918; stub_helping; Main.V | confirmed from APK strings |
| A418 | Join ADM group in Telegram — https://t.me/adm_torrent | الانضمام إلى مجموعة ADM على التلجرام | action | Join ADM group in Telegram (https://t.me/adm_torrent) banner | s919, str06; stub_telegram | confirmed from APK strings |
| A419 | App crash? Send me video! | هل انهار التطبيق؟ قم بإرسال فيديو إلي! | message | "App crash? Send me video!" prompt | s1071 | confirmed from APK strings |
| A420 | Disable Ads | تعطيل الإعلانات | action | Disable Ads (opens purchase) | s369; stub_purchase | confirmed from APK strings |
| A421 | Buy | شراء | action | Buy button; purchase dialog has five radio options with ids radio_monthly, radio_annual, radio_lifetime, radio_cheap, radio_expensive (labels filled at run time) | s1072; dialog_buy | confirmed from APK strings |
| A422 | Google blocked ADM. Get update from AppGallery. — Google can blocked ADM. Install Huawei service. |  | message | Store fallback messages: "Google blocked ADM. Get update from AppGallery." / "Google can blocked ADM. Install Huawei service." | s1082, s1083; Main.n | confirmed from APK strings |
| A423 | Save image — Allow Ad to store image in Picture gallery? — Accept — Decline — Create calendar event — Allow Ad to create a calendar event? — Test Ad | حفظ الصورة — هل تريد السماح للإعلان بتخزين الصورة في معرض الصور؟ — قبول — رفض — إنشاء حدث تقويم — هل تريد السماح للإعلان بإنشاء حدث تقويم؟ — إعلان تجريبي | dialog | Ad consent prompts (MRAID): allow ad to store image / create calendar event; Accept / Decline; Test Ad | s1, s2, s3, s4, s5, s6, s7 | confirmed from APK strings |
| A424 | ADM — ADM Browser |  | info | App labels: ADM and ADM Browser (application label resource "encryptor" is an SDK artefact) | app_main, app_browser; manifest labels | confirmed from APK strings |
| A425 | https://advancedapp.kz/faq_en.htm — https://adm.dimonvideo.ru/data |  | info | Remote URLs: FAQ page and data endpoint https://adm.dimonvideo.ru/data | str05, str07 | confirmed from APK strings |

#### Status and error messages

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A426 | unable to write to file | تعذر كتابة الملف | message | I/O | s035 | confirmed from APK strings |
| A427 | unable to connect to server | تعذر الاتصال بالخادم | message | Network | s036 | confirmed from APK strings |
| A428 | redirect error | خطأ في إعادة التوجيه | message | HTTP | s037 | confirmed from APK strings |
| A429 | client error | خطأ في العميل | message | HTTP 4xx | s038 | confirmed from APK strings |
| A430 | server error | خطأ في الخادم | message | HTTP 5xx | s039 | confirmed from APK strings |
| A431 | use proxy | استعمال بروكسي | message | HTTP 305 | s040 | confirmed from APK strings |
| A432 | bad request | طلب غير صحيح | message | HTTP 400 | s041 | confirmed from APK strings |
| A433 | authentication is required | المصادقة مطلوبة | message | HTTP 401 | s042 | confirmed from APK strings |
| A434 | access is denied | تم رفض الوصول | message | HTTP 403 | s043 | confirmed from APK strings |
| A435 | file not found | لم يتم العثور على الملف | message | HTTP 404 | s044 | confirmed from APK strings |
| A436 | link is deprecated | الرابط مهمل | message | HTTP 410 | s045 | confirmed from APK strings |
| A437 | internal server error | خطأ داخلي في الخادم | message | HTTP 500 | s046 | confirmed from APK strings |
| A438 | bad gateway | بوابة غير صحيحة | message | HTTP 502 | s047 | confirmed from APK strings |
| A439 | service is unavailable | الخدمة غير متاحة | message | HTTP 503 | s048 | confirmed from APK strings |
| A440 | gateway does not answer | المنفذ لا يستجيب | message | HTTP 504 | s049 | confirmed from APK strings |
| A441 | server does not support resuming and multi-threading | الخادم لا يدعم الاستئناف وتعدد الاجزاء | message | Capability | s050 | confirmed from APK strings |
| A442 | unsupported protocol | بروتوكول غير مدعوم | message | Protocol | s051 | confirmed from APK strings |
| A443 | request for information | طلب معلومات | message | State | s052 | confirmed from APK strings |
| A444 | waiting for connection | في انتظار الاتصال | message | State | s053 | confirmed from APK strings |
| A445 | is web-page - open it in browser | صفحة ويب - قم بفتحها في المتصفح | message | Web page detected | s054 | confirmed from APK strings |
| A446 | link is outdated - need to refresh it | الرابط منتهي الصلاحية - يجب تحديثه | message | Link refresh | s055 | confirmed from APK strings |
| A447 | link has been refreshed | تم تحديث الرابط | message | Link refresh | s056 | confirmed from APK strings |
| A448 | not enough space | لا توجد مساحة كافية | message | Storage | s057 | confirmed from APK strings |
| A449 | downloaded | تم تحميله | message | State | s058 | confirmed from APK strings |
| A450 | creating file | جار إنشاء الملف | message | State | s059 | confirmed from APK strings |
| A451 | deleting file | جار حذف الملف | message | State | s060 | confirmed from APK strings |
| A452 | waiting in queue | في قائمة الانتظار | message | State | s061 | confirmed from APK strings |
| A453 | too many errors | توجد عدة أخطاء | message | Retry limit | s062 | confirmed from APK strings |
| A454 | unknown error | خطأ غير معروف | message | Unknown | s063 | confirmed from APK strings |
| A455 | such link is already in list | الرابط موجود في القائمة من قبل | message | Duplicate | s064 | confirmed from APK strings |
| A456 | file has already been downloaded | تم تحميل الملف من قبل | message | Duplicate | s065 | confirmed from APK strings |
| A457 | system can not open file | لا يستطيع النظام فتح الملف | message | Open | s066 | confirmed from APK strings |
| A458 | renaming file | جار إعادة تسمية الملف | message | File ops | s067 | confirmed from APK strings |
| A459 | copying to new file | جار النسخ إلى ملف جديد | message | File ops | s068 | confirmed from APK strings |
| A460 | deleting old file | جار حذف الملف القديم | message | File ops | s069 | confirmed from APK strings |
| A461 | deleting new file | جار حذف الملف الجديد | message | File ops | s070 | confirmed from APK strings |
| A462 | error moving | خطأ في النقل | message | File ops | s071 | confirmed from APK strings |
| A463 | error renaming | خطأ في إعادة تسمية | message | File ops | s072 | confirmed from APK strings |
| A464 | added | تمت الإضافة | message | Toast | s073 | confirmed from APK strings |
| A465 | saved | تم الحفظ | message | Toast | s074 | confirmed from APK strings |
| A466 | deleted | تم الحذف | message | Toast | s075 | confirmed from APK strings |
| A467 | disabled | معطل | message | Value | s076 | confirmed from APK strings |
| A468 | forbidden | محظور | message | Value | s077 | confirmed from APK strings |
| A469 | downloading from YouTube is prohibited by Google policies | التحميل من اليوتيوب محظور بواسطة سياسات جوجل | message | Policy | s078 | confirmed from APK strings |
| A470 | system has blocked SD-card for write | قام النظام بحظر الكتابة على بطاقة SD | message | Storage | s079 | confirmed from APK strings |
| A471 | vkontakte blocked link | رابط محجوب من vkontakte | message | Site specific | s080 | confirmed from APK strings |
| A472 | such download already exists in list | الملف موجود في القائمة من قبل | message | Duplicate | s081 | confirmed from APK strings |
| A473 | such file already exists in folder | الملف موجود في المجلد من قبل | message | Duplicate | s082 | confirmed from APK strings |
| A474 | file moved | تم نقل الملف | message | File ops | s634 | confirmed from APK strings |
| A475 | file renamed | تمت إعادة تسمية الملف | message | File ops | s635 | confirmed from APK strings |
| A476 | checksum calculation | حساب المجموع الاختباري | message | Checksum | s712 | confirmed from APK strings |
| A477 | checksum does not match | مجموع اختباري غير متطابق | message | Checksum | s713 | confirmed from APK strings |
| A478 | file size is big for mobile internet | حجم الملف كبير بالنسبة لإنترنت الهاتف | message | Mobile data guard | s733 | confirmed from APK strings |
| A479 | waiting to connect to Wi-Fi | بانتظار الاتصال بالـWi-Fi | message | Waiting | s738 | confirmed from APK strings |
| A480 | waiting for restoration of battery level | بانتظار استعادة نسبة البطارية | message | Waiting | s739 | confirmed from APK strings |
| A481 | connecting to Wi-Fi is not available | الاتصال بالـWi-Fi غير متوفر | message | Waiting | s740 | confirmed from APK strings |
| A482 | battery level is low | البطارية منخفضة | message | Battery | s298 | confirmed from APK strings |
| A483 | converting file | يتم تحويل الملف | message | Media | s1005 | confirmed from APK strings |
| A484 | Vkontakte blocks the link if there was a break connections or you have tried to continue downloading the file later. Return to the page with the file, re-add the download and agree to refresh the link. | Vkontakte يقوم بحجب الروابط إذا كانت هناك اتصالات مقطوعة أو إذا قمت بمحاولة إكمال تحميل الملف في وقت لاحق. قم بالرجوع إلى صفحة الملف، أعد إضافة التحميل ثم وافق على تحديث الرابط. | message | Site specific | s392 | confirmed from APK strings |
| A485 | Battery saver mode is enabled. It can stop background download. Disable the mode in system settings: Battery - three points - Battery saver | وضع توفير البطارية مفعل. قد يقوم بإيقاف التحميل في الخلفية. قم بتعطيل الوضع في إعدادات النظام: البطارية - الثلاث نقاط - توفير البطارية | message | Battery warning | s660 | confirmed from APK strings |
| A486 | Battery optimization mode is enabled. It can stop background download. Disable the mode in system settings: Battery - three points - Battery optimization - All apps - ADM - Don't optimize | وضع تحسين البطارية مفعل. قد يقوم هذا الوضع بإيقاف التحميل في الخلفية. قم بتعطيل الوضع في إعدادات النظام: البطارية - الثلاث نقاط - تحسين البطارية - جميع التطبيقات - ADM - عدم التحسين | message | Battery warning | s661 | confirmed from APK strings |

#### Home-screen widget

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A487 | Home-screen widget with five progress rows |  | action | Resizable widget (min 40x40 dp, horizontal+vertical resize) showing up to 5 downloads with progress bars and a scheduler indicator; configuration activity ANote | res/xml/widget.xml; layout back_widget (widBar1..5, widText1..5, widSchd) | confirmed from manifest |
| A488 | Dark theme | الوضع المظلم | toggle | Widget config: Dark theme | s806; ANote key WDARK | confirmed from APK strings |
| A489 | Transparency of window | شفافية النافذة | number | Widget config: Transparency | s321; ANote key WTRAN | confirmed from APK strings |
| A490 | Download statistics | إحصائيات التحميل | list | Widget config: statistics shown (Percent, Downloaded, Size, Speed, Download time, Time left) | s232; ANote keys WIDG1..6 | confirmed from APK strings |

#### Settings (root)

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A491 | Settings — Downloading — Torrent — Notifications — Automation — Cataloging — Scheduler — Top window — Interface — Browser — Data | الإعدادات — التحميل — التورنت — الإشعارات — المهام التلقائية — الفهرسة — الجدولة — النافذة العليا — الواجهة — المتصفح — البيانات | label | Settings categories in order: Downloading, Torrent, Notifications, Automation, Cataloging, Scheduler, Top window, Interface, Browser, Data | s001, s200, s909, s224, s263, s299, s250, s311, s330, s002, s348; Pref.T | confirmed from APK strings |

#### Import downloads from txt

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A492 | Delete doubles | حذف المتكرر | action | Delete doubles in the import list (import list also has stop and sorting buttons per layout item_import) | s728; layout item_import | confirmed from APK strings |

#### Manifest: SDK levels

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A493 | minSdk 26 (Android 8.0), targetSdk 34 (Android 14), versionCode 140038 |  | info | requestLegacyExternalStorage=true, usesCleartextTraffic=true, extractNativeLibs=false, allowBackup=true | AndroidManifest uses-sdk / application | confirmed from manifest |

#### Manifest: permissions

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A494 | android.permission.INTERNET |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A495 | android.permission.ACCESS_NETWORK_STATE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A496 | android.permission.ACCESS_WIFI_STATE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A497 | android.permission.CHANGE_WIFI_STATE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A498 | android.permission.CHANGE_NETWORK_STATE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A499 | android.permission.SCHEDULE_EXACT_ALARM |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A500 | android.permission.WRITE_EXTERNAL_STORAGE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A501 | android.permission.READ_EXTERNAL_STORAGE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A502 | android.permission.RECEIVE_BOOT_COMPLETED |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A503 | android.permission.SYSTEM_ALERT_WINDOW |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A504 | android.permission.WAKE_LOCK |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A505 | android.permission.VIBRATE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A506 | android.permission.FOREGROUND_SERVICE |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A507 | android.permission.FOREGROUND_SERVICE_DATA_SYNC |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A508 | android.permission.POST_NOTIFICATIONS |  | info | App-declared permission | AndroidManifest uses-permission | confirmed from manifest |
| A509 | com.google.android.gms.permission.AD_ID |  | info | Permission merged from advertising SDKs | AndroidManifest uses-permission | confirmed from manifest |
| A510 | android.permission.ACCESS_ADSERVICES_AD_ID |  | info | Permission merged from advertising SDKs | AndroidManifest uses-permission | confirmed from manifest |
| A511 | android.permission.ACCESS_ADSERVICES_ATTRIBUTION |  | info | Permission merged from advertising SDKs | AndroidManifest uses-permission | confirmed from manifest |
| A512 | android.permission.ACCESS_ADSERVICES_TOPICS |  | info | Permission merged from advertising SDKs | AndroidManifest uses-permission | confirmed from manifest |
| A513 | com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE |  | info | Permission merged from advertising SDKs | AndroidManifest uses-permission | confirmed from manifest |
| A514 | com.applovin.array.apphub.permission.BIND_APPHUB_SERVICE |  | info | Permission merged from advertising SDKs | AndroidManifest uses-permission | confirmed from manifest |
| A515 | No REQUEST_INSTALL_PACKAGES, no MANAGE_EXTERNAL_STORAGE, no REQUEST_IGNORE_BATTERY_OPTIMIZATIONS in 14.0.38 |  | info | Absent permissions: APK install prompt and all-files access are not declared in this build | AndroidManifest | confirmed from manifest |

#### Manifest: intent API

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A516 | Activity com.dv.adm.AEditor (exported) and com.dv.get.AEditor (exported) |  | action | Custom actions com.dv.get.ACTION_START_ALL and com.dv.get.ACTION_STOP_ALL; SEND and SEND_MULTIPLE with any MIME type | AndroidManifest intent-filter | confirmed from manifest |
| A517 | Extras read by the Editor |  | field | com.dv.get.ACTION_LIST_ADD (links, separators "<line>" between items and "<info>" before the file name), com.dv.get.ACTION_LIST_PATH (folder), com.dv.get.ACTION_LIST_OPEN, android.media.intent.extra.HTTP_HEADERS (Bundle), "headers", android.intent.extra.TEXT / TITLE / SUBJECT, com.android.extra.filename, "uri", "title", "song", "hash", "secure_uri", "secure_loads", "secure_threads", "Backup"; header names handled: Cookie, User-Agent, Authorization, Referer | DEX constants in com.dv.get.AEditor | inferred from code strings |

#### Manifest: link capture

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A518 | Alias com.dv.get.AEditorBrow: VIEW http/https with any MIME type, and by path pattern for 937 file extensions |  | action | Extensions include torrent, m3u8, mpd, zip, apk, apks, xapk, avi, mp4, mkv, mp3, flac, jpg, pdf, doc, iso, 7z, exe, ipa, deb, epub and many more; BROWSABLE so browsers can hand links over | AndroidManifest activity-alias | confirmed from manifest |
| A519 | Alias com.dv.get.AEditorTorr: magnet: scheme, application/x-bittorrent, *.torrent via file:// and content:// |  | action | Opens torrents from file managers and magnet links from browsers | AndroidManifest activity-alias | confirmed from manifest |
| A520 | No ftp:// (or other scheme) intent filter |  | info | Only http, https, magnet, file and content schemes are registered; an "unsupported protocol" error string exists | AndroidManifest | confirmed from manifest |

#### Manifest: browser role

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A521 | Activity com.dv.get.Web (exported): SEND */*; alias WebBrow: VIEW http/https (acts as a browser); alias WebIcon (disabled by default): separate launcher icon with APP_BROWSER category |  | action | Share a page/text to ADM Browser; can be set as a browser; optional second launcher icon | AndroidManifest | confirmed from manifest |

#### Manifest: launcher

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A522 | Launcher activity com.dv.get.Main with LAUNCHER, MULTIWINDOW_LAUNCHER and LEANBACK_LAUNCHER; TV banner; touchscreen and leanback not required |  | info | Runs on Android TV (layouts back_tvbar, item_tvmenu; bool "television") and in Samsung multi-window | AndroidManifest; res/layout-land-television | confirmed from manifest |

#### Manifest: shortcuts

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A523 | Three static app shortcuts: Browser (com.dv.get.Web), Settings (com.dv.get.Pref), Editor (com.dv.get.AEditor) |  | action | ids brow, pref, edit | res/xml-v25/shortcuts.xml | confirmed from manifest |

#### Manifest: Quick Settings tiles

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A524 | Two tile services: CustomTile and CustomTileTwo; long-press opens Settings (QS_TILE_PREFERENCES on Pref) |  | action | Tile actions configurable (see Settings > Automation); tile labels Start / Stop / List / Editor + / Browser / Settings / Scheduler | AndroidManifest services; CustomTile constants | confirmed from manifest |

#### Manifest: services

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A525 | Foreground service com.dv.get.Back (exported, foregroundServiceType dataSync) |  | info | Download service; registers battery, power-connected/disconnected and Wi-Fi state receivers at run time | AndroidManifest; Back constants | confirmed from manifest |

#### Manifest: receivers

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A526 | Receiver com.dv.get.Deep (exported): BOOT_COMPLETED, APPWIDGET_UPDATE, SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED, com.dv.get.ACTION_WIDGET_RECEIVER, com.dv.get.ACTION_WIDGET_UPDATE |  | info | Boot autostart, widget provider and alarm-permission handling | AndroidManifest | confirmed from manifest |
| A527 | Exported receivers ReceiverOpen, ReceiverStart, ReceiverStop, ReceiverExit, ReceiverPlan (no intent filters, explicit broadcasts) |  | action | Notification/command-button targets: open, start all, stop all, exit, scheduler; exported without permission, so other apps can trigger them explicitly | AndroidManifest | confirmed from manifest |

#### Manifest: providers

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A528 | FileProvider com.dv.adm.fileprovider (not exported, grantUriPermissions) and CustomProvider com.dv.adm.customprovider |  | info | Used to share/open downloaded files | AndroidManifest | confirmed from manifest |

#### Manifest: backup

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A529 | Android backup enabled: databases and shared preferences included in cloud backup and device transfer |  | info | allowBackup=true; fullBackupContent and dataExtractionRules include database and sharedpref domains | res/xml/backup_new.xml, backup_old.xml | confirmed from manifest |

#### Manifest: queries

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A530 | Package visibility queries: SEND */*, launcher apps, http/https browsers, Custom Tabs, Chrome, WebView, Play Store, Huawei HMS |  | info | Needed for share targets, browser list and store checks | AndroidManifest queries | confirmed from manifest |

#### Native libraries

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A531 | libjlibtorrent-1.2.19.0.so (arm64-v8a, armeabi-v7a, x86, x86_64) |  | info | Torrent engine is jlibtorrent 1.2.19.0 (FrostWire wrapper of libtorrent); proxy types socks4/socks5/http strings belong to this library | lib/*/libjlibtorrent-1.2.19.0.so; com.frostwire.jlibtorrent classes | confirmed from manifest |
| A532 | Other native libs: libsentry / libsentry-android, libapplovin-native-crash-reporter, libapminsighta/b, libEncryptorP, libnms, libtobEmbedPagEncrypt, libbuffer_pg, libfile_lock_pg |  | info | All belong to advertising or crash-reporting SDKs; no ffmpeg library is present, so TS to MP4 conversion ("converting file") is done in Java code | lib/ listing | confirmed from manifest |

#### Third-party SDKs

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A533 | Google Mobile Ads (AdMob) + UMP consent + Play measurement/appset/ads-identifier + Cronet |  | info | Bundled third-party SDK | com.google.android.gms.ads; APPLICATION_ID ca-app-pub-3617323303641583~4376563950; play-services-*.properties | confirmed from manifest |
| A534 | AppLovin MAX (with bundled ExoPlayer and native crash reporter) |  | info | Bundled third-party SDK | com.applovin.* | confirmed from manifest |
| A535 | Appodeal + Appodeal consent + BidMachine + Bidon + Explorestack IAB (MRAID/VAST) |  | info | Bundled third-party SDK | com.appodeal.*, io.bidmachine.*, org.bidon.*, com.explorestack.* | confirmed from manifest |
| A536 | Pangle / ByteDance (incl. APM Insight, libEncryptorP) |  | info | Bundled third-party SDK | com.bytedance.sdk.openadsdk, com.bykv.vk, com.apm.insight, com.pgl.ssdk | confirmed from manifest |
| A537 | Mintegral |  | info | Bundled third-party SDK | com.mbridge.msdk | confirmed from manifest |
| A538 | Unity Ads |  | info | Bundled third-party SDK | com.unity3d.ads, com.unity3d.services | confirmed from manifest |
| A539 | Vungle / Liftoff |  | info | Bundled third-party SDK | com.vungle.ads | confirmed from manifest |
| A540 | Amazon Publisher Services (APS / DTB) |  | info | Bundled third-party SDK | com.amazon.device.ads, com.amazon.aps | confirmed from manifest |
| A541 | AppBrain |  | info | Bundled third-party SDK | com.appbrain | confirmed from manifest |
| A542 | Huawei HMS Core + AGConnect + Huawei IAP 6.13.0.300 |  | info | Bundled third-party SDK | com.huawei.hms, com.huawei.agconnect; meta-data iap:6.13.0.300 | confirmed from manifest |
| A543 | Sentry crash reporting (DSN at sentry.appodeal.com, auto-init false) |  | info | Bundled third-party SDK | io.sentry; meta-data io.sentry.dsn | confirmed from manifest |
| A544 | IAB Open Measurement SDK (omsdk 1.4.12) |  | info | Bundled third-party SDK | com.iab.omid; res/raw/omsdk_v1_4_12.js | confirmed from manifest |
| A545 | Google Play Billing client |  | info | Bundled third-party SDK | com.android.billingclient classes | confirmed from manifest |
| A546 | Other mediated networks listed as BidMachine assets: A4G, Notsy, GAM |  | info | Bundled third-party SDK | assets/bm_networks/*.bmnetwork | confirmed from manifest |

#### Languages

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A547 | 29 resource locales besides default English: ar, bg, cs, de, es, fa, fr, hi, hu, in, it, iw, ja, ko, ms, pl, pt, pt-BR, pt-PT, ru, sq, th, tr, uk, vi, zh, zh-CN, zh-HK, zh-TW |  | info | Some locales may come only from SDK resources; Arabic and Russian verified as app translations | locales.json | confirmed from manifest |

#### Code: search engines

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A548 | Browser search URL templates: Google, Bing, Yahoo, Baidu, Yandex |  | list | https://www.google.com/search?q= ; https://www.bing.com/search?q= ; https://search.yahoo.com/search?p= ; https://www.baidu.com/s?wd= ; https://yandex.ru/search/?text= | DEX constants in com.dv.get.Web | inferred from code strings |

#### Code: ad blocker

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A549 | Hosts-file ad blocker: bundled res/raw/alive_hosts.txt, remote update from adm.dimonvideo.ru, parses 0.0.0.0 / 127.0.0.1 host lines |  | info | User-editable host sources; auto-update interval in days | Web constants; res/raw/alive_hosts.txt | inferred from code strings |

#### Code: default sounds

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A550 | Four bundled sounds: add.mp3, done.mp3, error.mp3, finish.mp3 |  | info | Defaults for intercept, success, error and total finish | res/raw | confirmed from manifest |

#### Code: MIME map

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A551 | Built-in extension to MIME table (zip, pdf, doc, epub, jar, xls, ppt, cab, apk, sisx, exe, 7z, rar, xap, swf, ac3, ogg, mp3, flac, webm, aac, wav, aiff, wma, gif, png, bmp, jpeg, tiff, svg, djvu, psd, rtf, csv, txt, avi, mp4, 3gp, mpg, qt, flv, wmv, mkv) |  | info | Used to name files when the server sends only a content type | DEX constants in com.dv.get.Pref | inferred from code strings |

#### Code: text encoding

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A552 | CP1251 fallback when reading link lists / names |  | info | Constant "CP1251" in Main and AEditor | DEX constants | inferred from code strings |

#### Code: default User-Agent

| # | Item (English string) | Arabic string | Type | Options / default / limits | Resource name or evidence | Confidence |
|---|---|---|---|---|---|---|
| A553 | Default UA: Android 14 SM-S911B WebView Chrome 121.0.6167.164 |  | info | Used in Main, AEditor, ASite, Web | DEX constants | inferred from code strings |

---

## 3. Known limitations, bugs and top complaints

| # | Issue / request | Detail | Source |
|---|---|---|---|
| 1 | Torrent regressions | Reviews of 14.0.43 say torrents do not connect or stay at zero; 14.0.38 reported as working | [S1] |
| 2 | "Too many errors" / redirect failures | Downloads abort mid-way on some hosts | [S1] |
| 3 | Lost lists | Queue and finished lists emptied; after reinstall, "operation not permitted" write errors (scoped-storage era) | [S1] |
| 4 | SD card confusion | Files land in internal storage although SD card is selected; SD access needs a manual folder grant | [S2] [S25] |
| 5 | Interception gaps | Not the default download handler: Chrome downloads are not captured unless the user shares the link; clipboard auto-capture gone since Android 10 | [S22] [S12] [S2] |
| 6 | No embedded-player capture | Most-upvoted request: capture video playing in other browsers' embedded players | [S1] |
| 7 | No YouTube | By policy | [S3] |
| 8 | Scheduling too coarse | A reviewer says only the whole app can be scheduled, not individual files. This contradicts the vendor's 6.3.5 changelog, which added a Scheduler option inside the Editor (row 44). The vendor line outranks the review, but the option may have been removed later; unresolved without a device | [S17] [S5] |
| 9 | Ads | Banner always; full-screen and adult ads reported by some users; battery drain from background processes alleged | [S2] [S30] |
| 10 | Pro purchase not restored | Pro lost on phone change; "disable ads" button freezing | [S2] |
| 11 | Stagnation | Release notes are only "Fixed bugs" since 2023; users say updates introduce bugs and keep old APKs | [S1] [S2] |
| 12 | Media sniffer lost | A user lost the media sniffer after changing phone/version | [S1] |
| 13 | UI learning curve | Many options overwhelm beginners; confusing icon semantics (play icon pauses); a filter left on "Images" hides other files | [S33] [S17] [S24] |
| 14 | Background kills | Downloads pause with the screen off unless battery optimization is disabled; app itself warns about this | [S6] [S25] |
| 15 | Site blocking | Some hosts reject download managers; link works in browser but not in ADM | [S34] |
| 16 | Parallel cap | 5 simultaneous downloads versus 10 in free 1DM per MakeUseOf (Team 2 holds the exact 1DM tiers) | [S18] |
| 17 | Privacy | Several ad SDKs; data-safety form admits sharing and no deletion | [S1] [S16] |
| 18 | No multithreading benefit on some links | One reviewer saw no speed gain | [S40] |

Gaps a competing product can exploit (not found in ADM in any source): proxy support, per-download headers/cookies/auth, link refresh for expired URLs, mirrors, per-file scheduling with calendars, stream quality picker, torrent fine controls documented for users, desktop/browser companion, cloud backup, app lock/private mode, built-in file manager/player, more than 5 parallel downloads and more than 16 threads.

---

## 4. Still unverified after the APK reading

The APK settled names, structure, defaults and the integration surface. What it cannot settle is listed here; each item needs the app running on a device (or a full decompilation, which was not done).

| # | Open item | Why the APK reading does not settle it |
|---|---|---|
| 1 | Slider ranges and step tables: download speed and upload speed steps (default is step 961 = MAX), real maximum of simultaneous downloads (5 inferred) and threads (16 inferred), bounds of battery level, large-file size, service idle minutes, share ratio and seeding time | Values are computed in obfuscated code; only isolated constants (5, 16, 90, 365, 900, 961) are visible |
| 2 | Proxy type and authentication (HTTP vs SOCKS, user/password) | Only a host:port hint string exists; SOCKS strings belong to the torrent library |
| 3 | Which User-Agent presets are offered in each list and their labels | Preset strings are code constants without resource labels |
| 4 | Exact contents of the notification command-button list (8 slots) and of the "Buttons in menu" list | Lists are built in code from shared labels |
| 5 | Media sniffer behaviour: what is detected, whether quality variants are offered in "Streams", how TS is converted to MP4, DRM handling | Runtime behaviour; no ffmpeg library is bundled |
| 6 | "Smart" versus "Classic" multi-threading and "Smart download": what the algorithms do | Behaviour, not strings |
| 7 | Meaning of hidden torrent keys (TORR_WIFI, TORR_CHARGING, TORR_MOVE*, TORR_BEFORE) and whether they have UI | Keys without visible strings |
| 8 | Whether Wi-Fi / mobile-data switching, clipboard auto-interception and silent mode still work on Android 10-14, or are hidden at run time | Strings remain in the APK even where the OS blocks the action |
| 9 | Layout of the main list on phone, tablet and TV; gestures (swipe between tabs, drawer edges); drag reordering | Placement and gestures are not provable from resources |
| 10 | Purchase prices, which of the five purchase options are shown per store, restore behaviour | Filled from the store at run time |
| 11 | Import/export formats in detail: .db schema, settings .xml keys, txt import syntax (the `<line>` / `<info>` separators are known only for intents) | Formats are produced in code |
| 12 | Differences between 14.0.38 and 14.0.44 (Android 10 minimum, any added or removed settings) | Only 14.0.38 was supplied |
| 13 | Real-world reliability items from reviews (torrent regressions, lost lists, background kills) | Behavioural |
| 14 | Human-reading items carried over: changelog 9.x-14.x, the 4PDA threads and DVGet, the vendor FAQ page (URL now known: advancedapp.kz/faq_en.htm) | Not in the APK |

Closed by the APK in this revision (previously "needs a device walkthrough"): Settings > Downloading, Torrent, Automation, Scheduler, Interface, Notifications, Browser, Data, Cataloging; Site manager and connection profiles; Editor fields and checksum algorithms; context menus and Properties; drawers; widget, tiles and shortcuts; permission list, intent filters and exported components; language list; purchase tiers; SDK list.

Row status changes in sections 2.1-2.19 in this revision: 30 rows rewritten from APK evidence (18, 21, 24, 25, 28, 44, 46, 47, 48, 54, 65, 70, 80, 85, 93, 95, 97, 118, 134, 135, 136, 151, 163, 164, 168, 170, 174, 179, 184, 185). One earlier statement corrected: row 118 (no install-packages permission in 14.0.38).

---

## 5. Sources

| ID | URL |
|---|---|
| S1 | https://play.google.com/store/apps/details?id=com.dv.adm&hl=en |
| S2 | https://play.google.com/store/apps/details?id=com.dv.adm&hl=ru |
| S3 | https://www.apkmirror.com/apk/advancedapp/advanced-download-manager/advanced-download-manager-12-3-release/advanced-download-manager-torrent-downloader-12-3-android-apk-download/ |
| S4 | https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-12-3-release |
| S5 | https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-6-3-5-release/advanced-download-manager-6-3-5-android-apk-download |
| S6 | https://www.apkmirror.com/apk/advancedapp/advanced-download-manager/advanced-download-manager-6-2-4-release/advanced-download-manager-6-2-4-android-apk-download/ |
| S7 | https://nokiapoweruser.com/latest-update-to-advanced-download-manager-adm-brings-list-of-new-features-and-ui-changes/ |
| S8 | https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-5-release/advanced-download-manager-7-5-2-android-apk-download |
| S9 | https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-6-release |
| S10 | https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-7-release/advanced-download-manager-7-7-android-apk-download |
| S11 | https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-22o-release |
| S12 | https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-8-5-release |
| S13 | https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-6-1-1-release/ |
| S14 | https://adm.en.aptoide.com/app |
| S15 | https://advancedapp.kz |
| S16 | https://advancedapp.kz/privacy_policy_en.htm |
| S17 | https://www.guidingtech.com/best-download-managers-for-android/ |
| S18 | https://www.makeuseof.com/tag/android-download-manager-apps/ |
| S19 | https://alternativeto.net/software/advanced-download-manager/about |
| S20 | https://www.mawahtsapp.com/2021/09/Advanced-Download-Manager.html |
| S21 | https://www.tetbekat.com/2020/03/advanced-download-manager-adm-v82-pro.html |
| S22 | https://www.androidtablets.net/threads/pro-tip-get-desktop-like-download-management-on-android.72421 |
| S23 | https://www.techmanly.com/adm-and-fdm-download-manager-setup-for-faster-mtn-and-glo-downloads/ |
| S24 | https://www.afd-techtalk.com/advanced-download-manager/ |
| S25 | https://www.appsapk.com/advanced-download-manager/ |
| S26 | https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-5-1-2-release/advanced-download-manager-5-1-2-android-apk-download |
| S27 | https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-14-0-32-release/advanced-download-manager-14-0-32-android-apk-download/ |
| S28 | https://advanced-download-manager.en.uptodown.com/android |
| S29 | https://advanced-download-manager-torrent-downloader.en.softonic.com/android |
| S30 | https://trashbox.ru/link/advanced-download-manager-android |
| S31 | https://grokipedia.com/page/Advanced_Download_Manager |
| S32 | https://www.techitguides.com/2017/05/adm-best-free-download-manager-app-android.html?m=1 |
| S33 | https://www.tapscape.com/?p=66828 |
| S34 | https://sovety.pp.ua/index.php/ru/stati/android/set/3773-luchshij-menedzher-zakachek-dlya-android-advanced-download-manager |
| S35 | https://getmodpc.net/advanced-download-manager/ |
| S36 | https://geekchamp.com/?p=250596 |
| S37 | https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-10-0-8-release/advanced-download-manager-10-0-8-android-apk-download/ |
| S38 | https://advanced-download-manager.soft112.com/ |
| S39 | https://www.alaswad-online.com/2021/06/advanced-download-manager.html?hl=en |
| S40 | https://helpix.ru/appinion/201607/1703-advanced_download_manager-mnogofunkcionalnyj_menedzher_zagruzok.html |
| S41 | https://www.rockmods.net/apps/advanced-download-manager-mod-apk |
| S42 | https://www.navydroid.com/2020/05/advanced-download-manager-app-review.html |
| S42b | https://blindhelp.net/software/adm-pro-latest |
| S43 | https://appdoze.net/advanced-download-manager-adm/ |
| S44 | https://www.droidviews.com/?p=85071 |
| S45 | https://mobile.softpedia.com/apk/advanced-download-manager/ |
| S46 | https://advanced-download-manager.en.uptodown.com/android/versions |
| S47 | https://advanced-download-manager.apk.cafe/ |
| S48 | https://raw.githubusercontent.com/aniyomiorg/aniyomi/main/app/src/main/java/eu/kanade/tachiyomi/data/download/anime/AnimeDownloader.kt |
| S49 | https://crowdin.com/project/comadm |

Pages that could not be read in either round (blocked, throttled or disallowed): advdownload.com; advancedapp.kz inner pages (FAQ, Russian page); web.archive.org (blocked); github.com HTML pages (raw file used instead); apkcombo (domain no longer serves the store); APKMirror 14.0.15; 4pda.to topics 280941 and 304450; appbrain.com app page; amazon.com Appstore listing; appgallery.huawei.com listing; cafebazaar.ir listing; apkpure pages; Google Play page for the Pro package; softoroom, mobilism and xenvn threads; APKMirror release pages for 9.0, 10.2, 10.5.2, 11.0.5, 11.2, 12.6.7, 12.6.9, 14.0.4, 14.0.9, 14.0.13, 14.0.43.

[S1]: https://play.google.com/store/apps/details?id=com.dv.adm&hl=en
[S2]: https://play.google.com/store/apps/details?id=com.dv.adm&hl=ru
[S3]: https://www.apkmirror.com/apk/advancedapp/advanced-download-manager/advanced-download-manager-12-3-release/advanced-download-manager-torrent-downloader-12-3-android-apk-download/
[S4]: https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-12-3-release
[S5]: https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-6-3-5-release/advanced-download-manager-6-3-5-android-apk-download
[S6]: https://www.apkmirror.com/apk/advancedapp/advanced-download-manager/advanced-download-manager-6-2-4-release/advanced-download-manager-6-2-4-android-apk-download/
[S7]: https://nokiapoweruser.com/latest-update-to-advanced-download-manager-adm-brings-list-of-new-features-and-ui-changes/
[S8]: https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-5-release/advanced-download-manager-7-5-2-android-apk-download
[S9]: https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-6-release
[S10]: https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-7-release/advanced-download-manager-7-7-android-apk-download
[S11]: https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-7-22o-release
[S12]: https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-8-5-release
[S13]: https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-6-1-1-release/
[S14]: https://adm.en.aptoide.com/app
[S15]: https://advancedapp.kz
[S16]: https://advancedapp.kz/privacy_policy_en.htm
[S17]: https://www.guidingtech.com/best-download-managers-for-android/
[S18]: https://www.makeuseof.com/tag/android-download-manager-apps/
[S19]: https://alternativeto.net/software/advanced-download-manager/about
[S20]: https://www.mawahtsapp.com/2021/09/Advanced-Download-Manager.html
[S21]: https://www.tetbekat.com/2020/03/advanced-download-manager-adm-v82-pro.html
[S22]: https://www.androidtablets.net/threads/pro-tip-get-desktop-like-download-management-on-android.72421
[S23]: https://www.techmanly.com/adm-and-fdm-download-manager-setup-for-faster-mtn-and-glo-downloads/
[S24]: https://www.afd-techtalk.com/advanced-download-manager/
[S25]: https://www.appsapk.com/advanced-download-manager/
[S26]: https://apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-5-1-2-release/advanced-download-manager-5-1-2-android-apk-download
[S27]: https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-14-0-32-release/advanced-download-manager-14-0-32-android-apk-download/
[S28]: https://advanced-download-manager.en.uptodown.com/android
[S29]: https://advanced-download-manager-torrent-downloader.en.softonic.com/android
[S30]: https://trashbox.ru/link/advanced-download-manager-android
[S31]: https://grokipedia.com/page/Advanced_Download_Manager
[S32]: https://www.techitguides.com/2017/05/adm-best-free-download-manager-app-android.html?m=1
[S33]: https://www.tapscape.com/?p=66828
[S34]: https://sovety.pp.ua/index.php/ru/stati/android/set/3773-luchshij-menedzher-zakachek-dlya-android-advanced-download-manager
[S35]: https://getmodpc.net/advanced-download-manager/
[S36]: https://geekchamp.com/?p=250596
[S37]: https://www.apkmirror.com/apk/admtorrent/advanced-download-manager/advanced-download-manager-10-0-8-release/advanced-download-manager-10-0-8-android-apk-download/
[S38]: https://advanced-download-manager.soft112.com/
[S39]: https://www.alaswad-online.com/2021/06/advanced-download-manager.html?hl=en
[S40]: https://helpix.ru/appinion/201607/1703-advanced_download_manager-mnogofunkcionalnyj_menedzher_zagruzok.html
[S41]: https://www.rockmods.net/apps/advanced-download-manager-mod-apk
[S42]: https://www.navydroid.com/2020/05/advanced-download-manager-app-review.html
[S42b]: https://blindhelp.net/software/adm-pro-latest
[S43]: https://appdoze.net/advanced-download-manager-adm/
[S44]: https://www.droidviews.com/?p=85071
[S45]: https://mobile.softpedia.com/apk/advanced-download-manager/
[S46]: https://advanced-download-manager.en.uptodown.com/android/versions
[S47]: https://advanced-download-manager.apk.cafe/
[S48]: https://raw.githubusercontent.com/aniyomiorg/aniyomi/main/app/src/main/java/eu/kanade/tachiyomi/data/download/anime/AnimeDownloader.kt
[S49]: https://crowdin.com/project/comadm
