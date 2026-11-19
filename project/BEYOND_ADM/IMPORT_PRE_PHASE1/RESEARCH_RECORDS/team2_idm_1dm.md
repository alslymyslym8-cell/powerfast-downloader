# Team 2 Research Report: Internet Download Manager (Windows) and 1DM / 1DM+ / 1DM Lite (Android)

Research date: 2026-11-18. Research-only phase; no code. All text is paraphrased from the sources.

## How to read this report

- **Confidence**: `confirmed` = stated on a vendor page or vendor changelog that we read; `likely` = stated by a third-party source, or stated by the vendor for a sibling edition (for example 1DM Lite changelog used for 1DM+); `unverified` = analyst recollection of the product that we could not find in a source during this research. Unverified rows must be re-checked on a real install before they drive design.
- **Free/Paid (IDM)**: IDM is a single paid product with a 30-day full-feature trial, so nearly every row is "Trial+Paid". Exceptions are flagged.
- **Free/Paid (1DM)**: "Free" = in the free, ad-supported 1DM; "Plus" = only in paid 1DM+; "All" = stated for free and paid; "Lite" = stated for 1DM Lite. Where the vendor changelog is shared between 1DM and 1DM+ (version 20.0 lists both version codes 20257 and 30257) the row is "All" unless the vendor says otherwise.
- **Source keys** are resolved in the legend below (one key = one URL).

### Source legend

| Key | URL |
|---|---|
| I-FEAT | https://www.internetdownloadmanager.com/features2.html |
| I-NEWS | https://www.internetdownloadmanager.com/news.html |
| I-OPT | https://www.internetdownloadmanager.com/support/options.html |
| I-OPT-OLD | https://test.internetdownloadmanager.com/support/old/support/options.html |
| I-USE | https://www.internetdownloadmanager.com/support/using_idm/using_idm.html |
| I-START | https://www.internetdownloadmanager.com/support/using_idm/starting.html |
| I-PROP | https://www.internetdownloadmanager.com/support/using_idm/properties.html |
| I-COMPL | https://www.internetdownloadmanager.com/support/using_idm/completeD.html |
| I-CLI | https://www.internetdownloadmanager.com/support/command_line.html |
| I-SCHED | https://www.internetdownloadmanager.com/support/idm-scheduler/idm_scheduler.html |
| I-GRAB | https://www.internetdownloadmanager.com/support/idm-grabber/idm_grabber.html |
| I-GWIZ | https://www.internetdownloadmanager.com/support/idm-grabber/grabber_wizard.html |
| I-GMAIN | https://www.internetdownloadmanager.com/support/idm-grabber/grabber_main_dialog.html |
| I-GSET | https://www.internetdownloadmanager.com/support/idm-grabber/grabber_settings.html |
| I-GSCH | https://www.internetdownloadmanager.com/support/idm-grabber/grabber_scheduler.html |
| I-SEG | https://www.internetdownloadmanager.com/support/segmentation.html |
| I-IMP | https://www.internetdownloadmanager.com/support/import_downloads.html |
| I-BUY | https://secure.internetdownloadmanager.com/buy.html |
| I-FAQ-F | https://www.internetdownloadmanager.com/register/new_faq/functions_main.cgi (index of functions1..22 and problems1..14 pages) |
| I-F1 | https://www.internetdownloadmanager.com/register/new_faq/functions1.html |
| I-F4 | https://www.internetdownloadmanager.com/register/new_faq/functions4.html |
| I-F5 | https://www.internetdownloadmanager.com/register/new_faq/functions5.html |
| I-F8 | https://www.internetdownloadmanager.com/register/new_faq/functions8.html |
| I-F9 | https://www.internetdownloadmanager.com/register/new_faq/functions9.html |
| I-F10 | https://www.internetdownloadmanager.com/register/new_faq/functions10.html |
| I-F11 | https://www.internetdownloadmanager.com/register/new_faq/functions11.html |
| I-F15 | https://www.internetdownloadmanager.com/register/new_faq/functions15.html |
| I-F17 | https://www.internetdownloadmanager.com/register/new_faq/functions17.html |
| I-F21 | https://www.internetdownloadmanager.com/register/new_faq/functions21.html |
| I-F22 | https://www.internetdownloadmanager.com/register/new_faq/functions22.html |
| I-REFRESH | https://www.internetdownloadmanager.com/register/new_faq/sites2_3.html |
| I-FAQ-V | https://www.internetdownloadmanager.com/register/new_faq/video_main.cgi |
| I-V4 | https://www.internetdownloadmanager.com/register/new_faq/video4.html |
| I-V5 | https://www.internetdownloadmanager.com/register/new_faq/video5.html |
| I-V10 | https://www.internetdownloadmanager.com/register/new_faq/video10.html |
| I-V16 | https://www.internetdownloadmanager.com/register/new_faq/video16.html |
| I-GDRIVE | https://www.internetdownloadmanager.com/register/new_faq/download-from-google-drive.html |
| I-FAQ-S | https://www.internetdownloadmanager.com/register/new_faq/sites_main.cgi |
| I-FAQ-B | https://www.internetdownloadmanager.com/register/new_faq/bi_main.cgi |
| I-P3 | https://www.internetdownloadmanager.com/register/new_faq/problems3.html |
| X-WIKI | https://en.wikipedia.org/wiki/Internet_Download_Manager |
| X-HDG | https://helpdeskgeek.com/does-internet-download-manager-increase-download-speed/ |
| X-SOFTP | https://www.softpedia.com/get/Internet/Download-Managers/Internet-Download-Manager.shtml |
| X-SFL | https://www.sflorg.com/2026/03/rev03222601.html |
| X-TJ | https://www.techjockey.com/question/9427/what-are-the-limitations-of-internet-download-manager |
| D-PLAY | https://play.google.com/store/apps/details?id=idm.internet.download.manager |
| D-PLAYP | https://play.google.com/store/apps/details?id=idm.internet.download.manager.plus |
| D-PLAYL | https://play.google.com/store/apps/details?id=idm.internet.download.manager.adm.lite |
| D-SITE | https://www.apps2sd.info/idm |
| D-FAQ | https://www.apps2sd.info/idmp/faq |
| D-CLP | https://www.apps2sd.info/idmp/changelog.html (1DM+ changelog, 11.0 to 20.0) |
| D-CL | https://www.apps2sd.info/idm/changelog.html (1DM changelog) |
| D-CLL | https://www.apps2sd.info/idml/changelog.html (1DM Lite changelog, 5.0 to 15.2) |
| X-ALT | https://alternativeto.net/software/1dm/about |
| X-GS | https://grand-screen.com/apps/1dm-browser-video-download/reviews/ |
| X-APKM | https://apkmirror.com/apk/vicky-bonick/1dm-lite-browser-downloader |

---

# PART A. Internet Download Manager (IDM) for Windows

## A1. Overview

| Item | Finding | Source | Confidence |
|---|---|---|---|
| Developer | Tonec. The vendor site footer says "Tonec FZE"; Wikipedia says "Tonec Inc., an American company". The two disagree on the legal entity. | I-FEAT, X-WIKI | confirmed (name), entity unresolved |
| First release | Version 2.8 on 2 June 2001; vendor copyright line starts at 1999 | I-NEWS, X-WIKI, I-FEAT | confirmed |
| Current version | 6.43 Build 18, dated 4 Nov 2026 (installer `idman643build18.exe`, about 10 to 11 MB) | I-NEWS, I-FEAT | confirmed |
| Release cadence | Very frequent builds: the 6.42 line alone ran from Nov 2023 to May 2026 and reached build 64; most builds are "fixed video recognition / fixed 403 Forbidden" maintenance | I-NEWS | confirmed |
| Platforms | Windows 7, 8/8.1, 10, 11 (32 and 64 bit). Windows on ARM browser integration added in 6.42 build 1. XP/Vista ended at 6.41 build 2; Windows 98/ME ended at 6.05. No macOS, Linux, Android, iOS. | I-F1, I-NEWS | confirmed |
| Implementation | Native C/C++ on the Win32 API; state kept in the registry (`HKCU\Software\DownloadManager`) plus files on disk | X-WIKI, X-SFL, I-F17 | confirmed / likely |
| Licence and price | Proprietary. One-year licence 11.95 USD for 1 PC; lifetime licence 24.95 USD for 1 PC; for 2 or more PCs 9.95 USD (one year) or 19.95 USD (lifetime) per PC. Serial number delivered right after payment. | I-BUY | confirmed |
| Trial | 30 days with all features, no email or card needed | I-FEAT | confirmed |
| Marketing speed claim | "Up to 8 times" in page body, "up to 5 times" in the meta description of the same page | I-FEAT, I-SEG | confirmed (inconsistent) |
| Languages | Vendor lists 30+ named translations "among others"; Wikipedia says more than 50 | I-FEAT, X-WIKI | confirmed |
| Official Android app | None. The vendor FAQ states IDM is not compatible with Android. Apps named "IDM" on Android are unrelated to Tonec. | I-F1 | confirmed |

## A2. Feature inventory (IDM)

Row IDs are stable identifiers for cross-team reference.

### A2.1 Download engine and segmentation

| ID | Feature | Detailed description (behaviour, limits, numbers) | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-001 | Dynamic file segmentation | The file is split while the download runs, not once at the start. A newly free connection takes the largest remaining segment and halves it, starting at the midpoint. | Trial+Paid | I-SEG, I-FEAT | confirmed |
| I-002 | Connection reuse | A connection that finishes its segment is reassigned without a new connect and login stage | Trial+Paid | I-SEG | confirmed |
| I-003 | Minimum segment guard | A segment that is too small for the connection type is not split further | Trial+Paid | I-SEG | confirmed |
| I-004 | Segment assembly | After all segments finish, the parts are assembled into one file (sequential write; can be slow on large files, see complaints) | Trial+Paid | I-SEG, I-FAQ-F | confirmed |
| I-005 | Max connections per download | Default 8; selectable up to 32 (32 added in 6.18 build 8). Vendor advice: 16 or 32 on broadband, 1 or 2 on dial-up; older manual advised staying at 4 to 8. | Trial+Paid | I-NEWS, I-F8, X-HDG, I-OPT-OLD | confirmed |
| I-006 | Selectable values for max connections | Dropdown values 1, 2, 4, 8, 16, 24, 32 | Trial+Paid | not found in a source | unverified |
| I-007 | Connection type/speed setting | A setting describing the line type, used to tune behaviour; a third-party article names the top choice as "High speed: direct connection (Ethernet/Cable) / Wi-Fi / Mobile 4G / other" | Trial+Paid | I-OPT-OLD, X-HDG | confirmed (exists); full list unverified |
| I-008 | Per-server connection exceptions | Table of sites with a custom number of connections each (for example FTP servers capped at 1 or 2) | Trial+Paid | I-OPT | confirmed |
| I-009 | Resume | Continues interrupted downloads after lost connection, network problems, shutdown or power failure; positions saved several times per minute | Trial+Paid | I-FEAT, I-SEG | confirmed |
| I-010 | Resume capability indicator | Progress dialog shows whether the server supports resume | Trial+Paid | I-USE | confirmed |
| I-011 | Ignore file modification time on resume | Checkbox that prevents a restart from zero when a server changes timestamps on every request | Trial+Paid | I-OPT | confirmed |
| I-012 | Refresh download address | Context-menu action for expired or one-time links: IDM opens the original page, waits for the user to trigger the download again, captures the new link (asks for confirmation if unsure) and resumes the old partial file | Trial+Paid | I-REFRESH | confirmed |
| I-013 | Resume for temporary/expiring links | Added in 5.16 (2009) | Trial+Paid | I-NEWS | confirmed |
| I-014 | One-time-link site rules | 6.33: reporting and updated rules for sites using one-time temporary links; 6.40: improved capture from sites that refuse a second request | Trial+Paid | I-NEWS | confirmed |
| I-015 | Speed limiter (global switch) | Downloads menu and tray menu: Turn on, Turn off, Settings. Off by default. The limit applies per download, so total = limit x number of downloads. | Trial+Paid | I-F11 | confirmed |
| I-016 | Per-download speed limit | Added in 6.07 (2011) | Trial+Paid | I-NEWS | confirmed |
| I-017 | Speed limiter "always turn on" option | A checkbox in limiter settings to enable the limiter at every start | Trial+Paid | not found in a source | unverified |
| I-018 | Download limits (quota) | Checkbox with "no more than N MB per M hours" (examples 40 MB/hour, 150 MB/4 hours); IDM pauses at the cap and resumes automatically. Aimed at fair-access-policy links. | Trial+Paid | I-OPT, I-FEAT, I-SCHED | confirmed |
| I-019 | Duplicate link handling | Dialog offering a choice of action when an already-listed link is added (5.05) | Trial+Paid | I-NEWS | confirmed |
| I-020 | Automatic capture of split files | 5.12 build 8 | Trial+Paid | I-NEWS | confirmed |
| I-021 | Large list performance | 6.41 build 14 sped up sorting of big download lists | Trial+Paid | I-NEWS | confirmed |
| I-022 | Set file date from server | Option to set the file creation date from server data (6.12 build 10) | Trial+Paid | I-NEWS | confirmed |
| I-023 | Custom User-Agent for manual downloads | Text box; applies only to downloads added through Add URL; browser-initiated downloads use the browser's agent | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-024 | Temporary directory | Parts are written to a configurable temporary folder, then moved | Trial+Paid | I-OPT | confirmed |
| I-025 | Download Logic Optimizer | A third-party article says registration unlocks a "Download Logic Optimizer" | Paid | X-HDG | likely (marketing term) |
| I-026 | Timeout setting | Segmentation page says timeout and connection count are selectable | Trial+Paid | I-SEG | confirmed (no values given) |

### A2.2 Protocols and transport

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-027 | HTTP | Supported | Trial+Paid | I-FEAT | confirmed |
| I-028 | HTTPS | Supported; TLS 1.3 since 6.37 | Trial+Paid | I-FEAT, I-NEWS | confirmed |
| I-029 | HTTP/2 | Changelog 6.43 build 10 improves HTTP/2 downloading | Trial+Paid | I-NEWS, X-SFL | confirmed |
| I-030 | FTP | Supported; passive mode checkbox | Trial+Paid | I-FEAT, I-OPT | confirmed |
| I-031 | MMS | Supported since 5.03 | Trial+Paid | I-FEAT, I-NEWS | confirmed |
| I-032 | RTMP | RTMP resume (6.07 build 10) and resolution selection for RTMP streams (6.23) | Trial+Paid | I-NEWS | confirmed (legacy) |
| I-033 | IPv6 | Since 6.26 | Trial+Paid | I-NEWS | confirmed |
| I-034 | HTTP 308 redirects | Handled since 6.38 build 11 | Trial+Paid | I-NEWS | confirmed |
| I-035 | Cookies | Cookies passed from the browser; 6.40 build 11 fixed cookie retrieval for non-browser downloads | Trial+Paid | I-NEWS, X-WIKI | confirmed |
| I-036 | BitTorrent | Not supported ("for legal reasons") | n/a | I-F4 | confirmed (absent) |
| I-037 | SFTP, magnet, ed2k, metalink | No mention anywhere on the vendor site | n/a | not found | unverified (assumed absent) |

### A2.3 Browser integration

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-038 | Supported browsers | Edge, Chrome, Firefox, Opera, Internet Explorer, Safari, MSN Explorer, AOL, Mozilla Firebird, Avant, Maxthon and "all other popular browsers" | Trial+Paid | I-FEAT | confirmed |
| I-039 | Integration module extension | "IDM Integration Module" extension for Chrome, Firefox, Edge; Chrome version updated for Manifest V3 in 6.42 build 42 | Trial+Paid | I-FEAT, I-NEWS | confirmed |
| I-040 | Click monitoring | Automatic takeover of a clicked link when its extension is in the File Types list | Trial+Paid | I-START | confirmed |
| I-041 | Basic vs advanced integration | Advanced integration can catch downloads from any application (network-level); if it misbehaves, switch to basic | Trial+Paid | I-OPT, I-FEAT | confirmed |
| I-042 | Add Browser button | Point IDM at any browser executable; it detects the version and integrates | Trial+Paid | I-OPT | confirmed |
| I-043 | IE click-monitor module | Checkbox to run a separate module (IEMonitor) for IE-based browsers | Trial+Paid | I-OPT | confirmed |
| I-044 | Per-browser enable/disable | Each detected browser can be toggled in Options > General | Trial+Paid | I-OPT | confirmed |
| I-045 | Force/prevent keys | "Keys" dialog: one key combination forces IDM to take a link, another prevents it. Documented behaviour: Ctrl-click forces, Alt-click leaves it to the browser; vendor recommends Ins (force) and Del (prevent, added 6.33). | Trial+Paid | I-START, I-F10, I-NEWS | confirmed |
| I-046 | Context menu "Download with IDM" | Single link | Trial+Paid | I-START, I-FEAT | confirmed |
| I-047 | Context menu for selected text | Select part of a page and add all links inside the selection | Trial+Paid | I-START | confirmed |
| I-048 | "Download all links with IDM" | Adds every link on the current page; the dialog lets the user filter and tick links | Trial+Paid | I-FEAT | confirmed (filter dialog details unverified) |
| I-049 | Customizable context menu items | Items can be customized (5.11 b7); option to turn them off in Chrome (6.40 b7) | Trial+Paid | I-NEWS | confirmed |
| I-050 | Download panel for selected links | A floating panel appears when several links are selected on a page (5.19; Chrome 6.15 b2) | Trial+Paid | I-NEWS | confirmed |
| I-051 | File Types list | Editable list of extensions the browser hands to IDM | Trial+Paid | I-OPT | confirmed |
| I-052 | Site exclusion list | Sites from which IDM must not auto-capture; asterisk wildcards (since 5.11 b9) | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-053 | Address exceptions list | "Edit list" dialog of specific URLs not to capture | Trial+Paid | I-OPT | confirmed |
| I-054 | URL clipboard monitoring | Watches the clipboard for URLs with a supported extension and shows a start dialog | Trial+Paid | I-OPT, I-START | confirmed |
| I-055 | Use browser's proxy for the request | Uses whichever proxy the originating browser uses, including proxy/VPN extensions; auto-fallback to browser proxy when a direct download fails (6.35) | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-056 | HTTPS capture in Chrome | Since 6.18 | Trial+Paid | I-NEWS | confirmed |
| I-057 | Capture for file-hosting sites | Automatic capture rules for hosting sites (5.18 b4); setup guides for DepositFiles, Uploaded, TurboBit, MediaFire, FileFactory, Rapidgator, Worldbytez, Terabytez, FileStore | Trial+Paid | I-NEWS, I-FAQ-S | confirmed |
| I-058 | Google Drive downloads | Captured through the normal Drive download button; multi-select arrives as a ZIP built by Google | Trial+Paid | I-GDRIVE | confirmed |
| I-059 | Built-in browser | IDM has no general browser; the Grabber can open a browser window for manual login only | n/a | I-GWIZ | confirmed (absent) |

### A2.4 Media / stream capture

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-060 | "Download this video" panel | Floating button over web players in all major browsers (6.01); click once playback starts; capture starts from the beginning regardless of playback position | Trial+Paid | I-V5, I-NEWS | confirmed |
| I-061 | Quality/format list | Panel lists the formats and resolutions available (resolution selection since 6.12 b24) | Trial+Paid | I-V5, I-NEWS | confirmed |
| I-062 | Background capture | Download continues if playback is paused or stopped; several at once | Trial+Paid | I-V5 | confirmed |
| I-063 | File name from page title | When the server gives no name, the page title is used | Trial+Paid | I-V5 | confirmed |
| I-064 | TS / HLS stream download | TS video streams recognised since 6.20; separate TS audio and video combined (6.35 b8) | Trial+Paid | I-NEWS | confirmed |
| I-065 | Audio+video merge | Since 6.40 b8 separate audio and video streams are merged into one file | Trial+Paid | I-NEWS | confirmed |
| I-066 | MP4 instead of TS | 6.43: sites that offered only TS now also offer MP4; TS can be switched off in settings for MP4-only | Trial+Paid | I-NEWS | confirmed |
| I-067 | TS to MP4 conversion | Built-in conversion, repeatedly fixed and sped up through 6.43 | Trial+Paid | I-NEWS | confirmed |
| I-068 | MKV muxing | Some streams are assembled as MKV | Trial+Paid | I-NEWS, I-FAQ-V | confirmed |
| I-069 | 4K / 8K recognition | Improved Ultra HD recognition in 6.42 b56 and b58 | Trial+Paid | I-NEWS | confirmed |
| I-070 | AV1 | Since 6.32 b11 | Trial+Paid | I-NEWS | confirmed |
| I-071 | Live stream stop-and-save | Stop and keep a live broadcast (6.15 b7) | Trial+Paid | I-NEWS | confirmed |
| I-072 | Panel file-type customization | Options > General > "Customize IDM Download panels in browsers" > Edit: list of file types with Add and Clear All | Trial+Paid | I-V4, I-V16 | confirmed |
| I-073 | Subtitle capture | Add SRT or VTT (or `*` to discover the type) to the panel file types; subtitle then appears in the panel | Trial+Paid | I-V16 | confirmed |
| I-074 | Minimum size for video button | Setting for the smallest file that triggers the button (6.27) | Trial+Paid | I-NEWS | confirmed |
| I-075 | Disable panel globally / per site | FAQ entries exist for disabling completely and on one site | Trial+Paid | I-V4, I-FAQ-V | confirmed |
| I-076 | Legacy player panels | Windows Media Player, RealPlayer ActiveX, Silverlight panels (5.14 to 5.15) and FLV saving (5.11) | Trial+Paid | I-NEWS | confirmed (obsolete) |
| I-077 | DASH (MPD) streams | Not named explicitly; changelog speaks of "several types of video streams" | Trial+Paid | I-NEWS | unverified |
| I-078 | Playlist / whole-page video batch | Not supported: each video must be added by hand | n/a | I-V5 | confirmed (absent) |
| I-079 | DRM-protected video | No DRM circumvention documented | n/a | not found | unverified (assumed absent) |

### A2.5 Site Grabber (spider) and batch

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-080 | Site Grabber | Crawls a site and downloads files matching filters; can mirror a full site for offline browsing (since 5.0) | Trial+Paid | I-GRAB, I-FEAT | confirmed |
| I-081 | Four-step wizard | Step 1 start page, Step 2 save location, Step 3 page filters, Step 4 file filters | Trial+Paid | I-GWIZ | confirmed |
| I-082 | Project templates | All pictures, all video, all audio, complete website; user can save current settings as a new template | Trial+Paid | I-GWIZ | confirmed |
| I-083 | Start page and protocol | HTTP assumed unless another protocol is typed | Trial+Paid | I-GWIZ | confirmed |
| I-084 | Site login | Login/password fields; "enter login and password manually" with a login-page URL that opens a browser window after step 4 | Trial+Paid | I-GWIZ | confirmed |
| I-085 | Logout page exclusion | List of logout URLs the crawler must not open | Trial+Paid | I-GWIZ | confirmed |
| I-086 | Project name and saved projects | Named projects appear under "Grabber projects" in the category tree; context menu Open, Schedule, Delete | Trial+Paid | I-GWIZ, I-GRAB | confirmed |
| I-087 | Save by category or single folder | Either each file to its category folder or everything to one category's folder | Trial+Paid | I-GWIZ | confirmed |
| I-088 | Keep relative subfolders | Recreates the site's directory structure | Trial+Paid | I-GWIZ | confirmed |
| I-089 | Convert links to local | Rewrites links in saved pages (relative for downloaded files, absolute for the rest) | Trial+Paid | I-GWIZ | confirmed |
| I-090 | Overwrite existing files | If off, duplicates get `_2` style suffixes | Trial+Paid | I-GWIZ | confirmed |
| I-091 | Add checked files to IDM | Send the ticked files to the main list on close or by toolbar button | Trial+Paid | I-GWIZ, I-GMAIN | confirmed |
| I-092 | Crawl depth | Separate "levels" counts for the current site and for other sites | Trial+Paid | I-GWIZ | confirmed |
| I-093 | Crawl scope toggles | Ignore popup windows; do not explore parent directories; explore all sites within the main domain | Trial+Paid | I-GWIZ | confirmed |
| I-094 | JavaScript processing | Option to run page scripts to discover more links | Trial+Paid | I-GWIZ | confirmed |
| I-095 | Page include/exclude filters | Domain and path filters with asterisk wildcard | Trial+Paid | I-GWIZ | confirmed |
| I-096 | File filters | Include/exclude by type (comma separated, wildcard, `<start page>` token); Edit Filters dialog | Trial+Paid | I-GWIZ | confirmed |
| I-097 | File filter toggles | Search files on this site only; hide duplicates found in different locations (same name and size) | Trial+Paid | I-GWIZ | confirmed |
| I-098 | Size and path filters | Advanced: include/exclude download paths and domains, minimum and maximum file size | Trial+Paid | I-GWIZ | confirmed |
| I-099 | Auto-download all matches | Checkbox to start all matched files at once | Trial+Paid | I-GWIZ | confirmed |
| I-100 | Grabber main window | Toolbar: start/stop exploring, check/uncheck all, start/stop download, add to IDM, update all, schedule, statistics; file list plus site tree | Trial+Paid | I-GMAIN | confirmed |
| I-101 | Grabber item actions | Open file, open folder, Properties (rename, copy URL or referrer); Shift-click multi-select | Trial+Paid | I-GMAIN | confirmed |
| I-102 | Grabber statistics window | Always-on-top statistics while a project runs | Trial+Paid | I-GMAIN | confirmed |
| I-103 | Thumbnail view | Thumbnail view for grabbed pictures (5.01) | Trial+Paid | I-NEWS | confirmed |
| I-104 | Grabber settings | Number of files to explore at once; number of simultaneous downloads; link text used as description; "look up files in IE cache" (on by default) | Trial+Paid | I-GSET | confirmed |
| I-105 | Grabber scheduler | Per project: explore only, explore and download all, or download checked; start time, stop time; periodic synchronization every N minutes/hours; forces overwrite on | Trial+Paid | I-GSCH | confirmed |
| I-106 | Grabber completion actions | Hang up modem, exit IDM, turn off computer, open a file or run a program (10 second wait first) | Trial+Paid | I-GSCH | confirmed |
| I-107 | Grabber retry limit | Only two start attempts per file; vendor suggests moving files to the main queue for unlimited retries | Trial+Paid | I-GSCH | confirmed |
| I-108 | Back navigation in wizard | Return to any step, change filters or paths, continue from the last stage | Trial+Paid | I-GRAB, I-GMAIN | confirmed |
| I-109 | Add batch download | Tasks menu: URL template with an asterisk, numeric or letter range, wildcard width | Trial+Paid | not found in a fetched page | unverified |
| I-110 | Add batch download from clipboard | Tasks menu: parse all URLs in the clipboard into a tick list | Trial+Paid | I-IMP (nav link "Clipboard Links" only) | likely |
| I-111 | Import from text file | Tasks > Import > From text file: IDM scans for URLs, shows an editable list | Trial+Paid | I-IMP | confirmed |
| I-112 | Import/export IDM lists | Tasks menu import "from IDM" export file; Wikipedia confirms import/export of download jobs. File extension `.ef2` | Trial+Paid | X-SOFTP, X-WIKI | confirmed (function); extension unverified |
| I-113 | Batch change folder | Change the save folder for several selected files at once (6.21) | Trial+Paid | I-NEWS | confirmed |

### A2.6 Scheduler and queues

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-114 | Main download queue | One-time queue; a file leaves the queue on completion | Trial+Paid | I-SCHED | confirmed |
| I-115 | Synchronization queue | Checks whether server files changed, re-downloads changed files, keeps entries | Trial+Paid | I-SCHED | confirmed |
| I-116 | Additional queues | Unlimited user-created queues (no limit stated); only custom queues can switch type | Trial+Paid | I-SCHED | confirmed |
| I-117 | Start time | Checkbox plus time; one-time or recurring on chosen days | Trial+Paid | I-SCHED, X-SOFTP | confirmed |
| I-118 | Stop time | Independent checkbox plus daily stop time | Trial+Paid | I-SCHED | confirmed |
| I-119 | Periodic runs | Synchronization queue repeats every N minutes or hours until stop time or end of day | Trial+Paid | I-SCHED | confirmed |
| I-120 | Retry limit per file | Optional maximum attempts; otherwise infinite. A failed file moves to the queue end; the last remaining file is retried every 30 seconds. | Trial+Paid | I-SCHED | confirmed |
| I-121 | Simultaneous files per queue | List box per queue; no range stated | Trial+Paid | I-SCHED, I-F5 | confirmed |
| I-122 | Post-queue actions | Hang up modem, shut down computer, force processes to terminate, open a file or run a program; sleep or hibernate added in 6.28 b8. Not run when the queue is stopped manually. | Trial+Paid | I-SCHED, I-NEWS | confirmed |
| I-123 | Queue reordering | Arrow buttons or drag and drop; drag files to another queue | Trial+Paid | I-SCHED | confirmed |
| I-124 | Start Now / Start Queue / Stop Queue | Buttons in scheduler and main toolbar | Trial+Paid | I-SCHED, I-USE | confirmed |
| I-125 | Start queues on IDM launch | Option added in 5.14 | Trial+Paid | I-NEWS | confirmed |
| I-126 | Queue selection panel | Checkbox to show a queue picker for "Download Later" and batch adds | Trial+Paid | I-OPT | confirmed |
| I-127 | "Q" column and context menu | Shows queue membership; right-click to add to or remove from a queue | Trial+Paid | I-USE | confirmed |
| I-128 | Wake from sleep | Wakes the PC for a scheduled queue (6.21 b16); needs IDM in tray and Windows wake timers enabled | Trial+Paid | I-NEWS, I-F22 | confirmed |
| I-129 | Limit applies to queues only | Concurrency and shutdown options do not affect manually started downloads | Trial+Paid | I-F5, I-F9 | confirmed |
| I-130 | Per-download "on completion" options | Progress dialog tab with per-download hang up / exit / shut down checkboxes | Trial+Paid | I-NEWS (tab chooser exists) | unverified |

### A2.7 File management and categories

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-131 | Categories tree | Left pane tree; predefined General, Compressed, Documents, Music, Programs, Video; add, edit, delete | Trial+Paid | I-USE, X-SOFTP | confirmed |
| I-132 | Category definition | Name, default folder, list of file extensions | Trial+Paid | I-USE | confirmed |
| I-133 | Site-specific category | A category can be limited to files from given sites (6.11) | Trial+Paid | I-USE, I-NEWS | confirmed |
| I-134 | Auto category on download | Suggested from the file type; silent when dialogs are disabled | Trial+Paid | I-USE | confirmed |
| I-135 | Remember last folder per category | Checkbox so a folder change in the file info dialog becomes the category default | Trial+Paid | I-OPT | confirmed |
| I-136 | Create category from file info dialog | Button added in 5.11 b8 | Trial+Paid | I-NEWS | confirmed |
| I-137 | Status folders in tree | Unfinished, Finished, Grabber projects, Queues nodes | Trial+Paid | I-GRAB, I-SCHED | confirmed (Grabber/Queues); Unfinished/Finished unverified |
| I-138 | Delete with file | Confirmation dialog with a checkbox to also erase the file from disk (5.12 b8) | Trial+Paid | I-F15, I-NEWS | confirmed |
| I-139 | Delete Completed | Removes all completed entries; registered versions only | Paid | I-USE | confirmed |
| I-140 | Properties dialog | Edit save location, URL, description, login; Open button; source (referrer) page link (5.16) | Trial+Paid | I-PROP, I-USE, I-NEWS | confirmed |
| I-141 | Open / Open with / Open folder | From complete dialog and main menu (5.02, 5.04) | Trial+Paid | I-NEWS, I-COMPL | confirmed |
| I-142 | Drag out of IDM | Drag finished files from the list or the complete dialog to another program | Trial+Paid | I-FEAT, I-COMPL | confirmed |
| I-143 | ZIP preview | "Preview" in the file info dialog lists a ZIP's contents before download | Trial+Paid | I-START | confirmed |
| I-144 | Unicode file names | Since 5.18 | Trial+Paid | I-NEWS | confirmed |
| I-145 | Redownload | Context-menu action to download a finished item again | Trial+Paid | not found | unverified |
| I-146 | Move/rename finished file inside IDM | Move/Rename context action | Trial+Paid | not found | unverified |

### A2.8 UI / UX

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-147 | Main list columns | File name, size, status, time left, transfer rate, description, Q, last-try date; "Parent web page" column added 6.39 | Trial+Paid | I-USE, I-NEWS | confirmed |
| I-148 | Column customization | Choose columns, widths, order; drag headers; click header to sort | Trial+Paid | I-USE | confirmed |
| I-149 | Toolbar buttons | Add URL, Resume, Stop, Stop All, Delete, Delete Completed, Options, Scheduler, Start Queue, Stop Queue, Grabber, Tell a Friend | Trial+Paid | I-USE | confirmed |
| I-150 | Toolbar customization | Add/remove/reorder buttons; styles Large 3D, Small 3D, Large Neon, Small Neon; downloadable skins; user-made skins | Trial+Paid | I-USE, I-FEAT, I-NEWS | confirmed |
| I-151 | Dark theme | Windows 10 dark mode support (6.37 b8) with an off switch | Trial+Paid | I-NEWS, I-FEAT | confirmed |
| I-152 | Font selection and accessibility | View menu font option; honours Windows "make text bigger" (6.40) | Trial+Paid | I-NEWS | confirmed |
| I-153 | High DPI | Since 6.18 | Trial+Paid | I-NEWS | confirmed |
| I-154 | Search | SearchBar (6.39) with F3 classic search; Unicode search | Trial+Paid | I-NEWS | confirmed |
| I-155 | Download File Info dialog | URL, category, save-as path, description, Download Later, Start Download, Cancel; folder picker | Trial+Paid | I-START, I-USE, I-NEWS | confirmed |
| I-156 | Start immediately while dialog shown | Checkbox: data starts flowing while the dialog is still open (or is suspended, 5.03) | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-157 | Progress dialog | Progress, average speed, time left, state, resume capability, per-connection segment chart (pink start marks, blue done, white pending); Pause and Cancel | Trial+Paid | I-USE, I-SEG | confirmed |
| I-158 | Progress dialog tabs | Choose which tabs appear (6.07); tabs believed to be Download status, Speed Limiter, Options on completion | Trial+Paid | I-NEWS | confirmed (chooser); tab names unverified |
| I-159 | Progress dialog start view | Normal, minimized, or do not show; minimize to tray (5.02) | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-160 | Download Complete dialog | Open, Open with, Open folder, "don't show again", drag icon | Trial+Paid | I-COMPL, I-NEWS | confirmed |
| I-161 | Silent mode | Disable start, progress and complete dialogs so files go straight to category folders | Trial+Paid | I-OPT | confirmed |
| I-162 | Drop target window | Small always-available basket; Tasks > Show drop target | Trial+Paid | I-START | confirmed |
| I-163 | Tray icon and tray menu | Tray menu with Speed Limiter and drop-target entries; classic tray icon option (5.18 b3) | Trial+Paid | I-F11, I-START, I-NEWS | confirmed |
| I-164 | Taskbar progress | Progress on the Windows 7+ taskbar icon (6.04 b3) | Trial+Paid | I-NEWS | confirmed |
| I-165 | Double-click action | Configurable (6.35 b8) | Trial+Paid | I-NEWS | confirmed |
| I-166 | Add URL history | Dropdown of previous URLs; clearable | Trial+Paid | I-USE, I-FAQ-F | confirmed |
| I-167 | Add URL with authorization | "Use authorization" checkbox with user name and password | Trial+Paid | I-USE | confirmed |
| I-168 | Run at Windows start | Checkbox | Trial+Paid | I-OPT | confirmed |
| I-169 | Tell a Friend | Referral button | Trial+Paid | I-USE | confirmed |

### A2.9 Notifications and sounds

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-170 | Event sounds | Per-event sound file with enable checkbox, Browse and Play preview | Trial+Paid | I-OPT | confirmed |
| I-171 | Sound event list | Download complete, download failed, queue started, queue stopped | Trial+Paid | not listed in source | unverified |
| I-172 | Clipboard prompt | Dialog when a matching URL is copied | Trial+Paid | I-START | confirmed |
| I-173 | Update notice | Weekly check, lists new features, asks before updating | Trial+Paid | I-FEAT | confirmed |

### A2.10 Network / proxy / dial-up

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-174 | Manual proxy per protocol | Separate address/port for each protocol | Trial+Paid | I-OPT | confirmed |
| I-175 | Proxy types | HTTP, HTTPS proxy (6.29), FTP proxy, SOCKS (6.07 b16), Microsoft ISA | Trial+Paid | I-NEWS, I-FEAT | confirmed |
| I-176 | PAC script | Automatic configuration script (6.15); proxy.pac VPN routing (6.29) | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-177 | Use system proxy / Get System | Option to follow system settings (6.30) and a button to copy them | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-178 | Proxy bypass list | Wildcard list of addresses that skip the proxy | Trial+Paid | I-OPT | confirmed |
| I-179 | Proxy authentication | User name and password; digest for proxies (6.07 b10); UTF-8 credentials (6.32 b2) | Trial+Paid | I-OPT, I-NEWS | confirmed |
| I-180 | FTP passive mode | Checkbox | Trial+Paid | I-OPT | confirmed |
| I-181 | Dial-up / VPN connection | Choose a Windows phone-book entry, user/password with Save Password, redial count (0 = endless), redial interval | Trial+Paid | I-OPT | confirmed |
| I-182 | Hang up when done | In scheduler, grabber and CLI (`/h`) | Trial+Paid | I-SCHED, I-CLI | confirmed |
| I-183 | Firewall guidance | Vendor guide for firewall configuration | Trial+Paid | I-FAQ-F | confirmed |

### A2.11 Authentication

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-184 | Site logins list | URL + user + password entries; different directories of one site may have different credentials | Trial+Paid | I-OPT | confirmed |
| I-185 | HTTP auth schemes | Basic, Negotiate, NTLM, Kerberos; Digest for sites (6.07 b14) | Trial+Paid | I-FEAT, I-NEWS | confirmed |
| I-186 | Per-download credentials | In Add URL and in Properties | Trial+Paid | I-USE | confirmed |
| I-187 | Browser session reuse | Cookies and session data handed over by the extension | Trial+Paid | X-SFL, I-NEWS | likely |

### A2.12 Security / antivirus

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-188 | Virus scan hook | Run a chosen scanner executable after each download with parameters and a `[File]` placeholder; parameters auto-filled for known scanners; default is to append the file path | Trial+Paid | I-OPT | confirmed |
| I-189 | Named scanners | AdAware, Avast, Spybot, AVG, McAfee, Norton, SpywareBlaster, CCleaner and others | Trial+Paid | I-FEAT | confirmed |
| I-190 | No adware/spyware claim | Vendor statement | n/a | I-FEAT | confirmed |
| I-191 | Checksum verification | No MD5/SHA verification found in vendor documentation | n/a | not found | unverified (assumed absent) |

### A2.13 Integrations / CLI

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-192 | CLI `/d URL` | Download the URL | Trial+Paid | I-CLI | confirmed |
| I-193 | CLI `/s` | Start the scheduler queue | Trial+Paid | I-CLI | confirmed |
| I-194 | CLI `/p path` | Local folder | Trial+Paid | I-CLI | confirmed |
| I-195 | CLI `/f name` | Local file name | Trial+Paid | I-CLI | confirmed |
| I-196 | CLI `/q` | Exit after success (first running copy only) | Trial+Paid | I-CLI | confirmed |
| I-197 | CLI `/h` | Hang up after success | Trial+Paid | I-CLI | confirmed |
| I-198 | CLI `/n` | Silent mode, no questions | Trial+Paid | I-CLI | confirmed |
| I-199 | CLI `/a` | Add to queue without starting | Trial+Paid | I-CLI | confirmed |
| I-200 | CLI Unicode | Unicode parameters since 6.36 b2 | Trial+Paid | I-NEWS | confirmed |
| I-201 | CLI restriction | Third-party browser extensions may not drive the CLI and can be blocked | n/a | I-START | confirmed |
| I-202 | Silent installer | `/skipdlgs` switch | Trial+Paid | I-F21 | confirmed |
| I-203 | COM / SDK API | A COM-based API for third-party programs | Trial+Paid | not found | unverified |
| I-204 | Capture from any application | Via advanced integration | Trial+Paid | I-FEAT | confirmed |

### A2.14 Backup / import / export

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-205 | Settings transfer | Manual: export the registry key `HKCU\Software\DownloadManager`, copy the temp folder and category folders to identical paths | Trial+Paid | I-F17 | confirmed |
| I-206 | Download list export/import | Tasks menu (see I-111, I-112) | Trial+Paid | X-SOFTP, X-WIKI | confirmed |
| I-207 | Cloud backup | None found | n/a | not found | unverified (assumed absent) |

### A2.15 Localization

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-208 | Interface languages | 30+ named (Albanian, Arabic, Azerbaijani, Bosnian, Bulgarian, Chinese, Croatian, Czech, Danish, Dutch, Farsi, French, German, Greek, Hebrew, Hungarian, Italian, Japanese, Korean, Lithuanian, Macedonian, Norwegian, Polish, Portuguese, Romanian, Russian, Serbian, Slovak, Slovenian, Spanish) and more | Trial+Paid | I-FEAT | confirmed |
| I-209 | Community translation | Translation for previously unsupported languages (6.32) | Trial+Paid | I-NEWS | confirmed |
| I-210 | Right-to-left languages | Arabic, Farsi, Hebrew are listed | Trial+Paid | I-FEAT | confirmed |

### A2.16 Monetization and updates

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| I-211 | Licence tiers | See A1 | Paid | I-BUY | confirmed |
| I-212 | Trial | 30 days, full features | Trial | I-FEAT | confirmed |
| I-213 | Registration dialog | Serial-number registration | Paid | I-USE | confirmed |
| I-214 | Quick Update | Weekly check with change list and confirmation; Help > Check for updates | Trial+Paid | I-FEAT, X-HDG | confirmed |
| I-215 | No ads | No advertising in the product | n/a | I-FEAT | confirmed |

**IDM rows catalogued: 215** (about 190 confirmed or likely, about 25 unverified or "assumed absent").

## A3. IDM limitations and user complaints

| # | Limitation / complaint | Detail | Source |
|---|---|---|---|
| 1 | Windows only | No macOS, Linux, Android or iOS; vendor says other platforms "may" come | I-F1, X-TJ, X-SFL |
| 2 | No BitTorrent | Declined for legal reasons | I-F4 |
| 3 | Paid after 30 days; no free tier | | I-BUY, X-TJ |
| 4 | Constant updates | A new build every few weeks, mostly to chase video-site and "403 Forbidden" breakage; vendor has an FAQ on why it updates so often | I-NEWS, I-FAQ-F, X-TJ |
| 5 | Video panel fragility | Recurring fixes for "panel not shown", wrong position, only 360p offered, fragments instead of full video, TS offered instead of MP4 | I-NEWS, I-FAQ-V |
| 6 | No playlist or bulk video capture | Each video added by hand; grabber does not work on streaming video | I-V5, X-TJ |
| 7 | Google Drive video | The panel does not work for Drive video; view-only files cannot be downloaded | I-GDRIVE |
| 8 | Stuck at 99% and slow "rebuilding" | Assembly of temp parts is slow or fails; needs contiguous free space | I-FAQ-F, X-SFL |
| 9 | Security-software conflicts | Antivirus/firewall interference breaks resume, hides the panel, blocks IDMan.exe (Controlled Folder Access) | I-P3, I-FAQ-F, I-NEWS |
| 10 | Unwanted takeover | Users need guides to stop IDM hijacking downloads; duplicate dialogs for one link | I-FAQ-F |
| 11 | Speed limiter is per download | No true global cap | I-F11 |
| 12 | Concurrency limit only inside queues | Manually started downloads ignore it | I-F5 |
| 13 | Registry-based settings | No one-click backup; migration requires registry export and identical folder paths | I-F17, X-SFL |
| 14 | Old-fashioned UI / no major version since 2010 | Softpedia criticism | X-WIKI |
| 15 | Windows on ARM / Parallels issues | Vendor FAQ entry | I-FAQ-F |
| 16 | Proxy/VPN mismatches | "Download is not permitted" and 403 errors when browser and IDM use different routes | I-V10, I-NEWS |
| 17 | Grabber retries only twice | | I-GSCH |
| 18 | No checksum verification, no cloud sync, no remote control | Not found in any vendor page | (absence) |

Note: one third-party page claims IDM cannot pause or resume; that is wrong and contradicts the vendor documentation, so it is disregarded (X-TJ vs I-FEAT).

---

# PART B. 1DM / 1DM+ / 1DM Lite for Android

## B1. Overview

| Item | Finding | Source | Confidence |
|---|---|---|---|
| Developer | Vicky Bonick (Nadia, West Bengal, India); support site apps2sd.info | D-PLAY, D-SITE | confirmed |
| Naming history | IDM / IDM+ / IDM Lite renamed to 1DM / 1DM+ / 1DM Lite in version 12.5 / 12.6 (Jan 2021). Not related to Tonec. | D-CLP, D-CLL | confirmed |
| Editions | 1DM (free, ads; package `idm.internet.download.manager`), 1DM+ (paid; `...manager.plus`), 1DM Lite (free, ads; `...manager.adm.lite`) | D-SITE | confirmed |
| Current version | 1DM and 1DM+ 20.0 (codes 20257 and 30257), changelog dated 15 Oct 2026; the previous release was 18.2 on 8 Apr 2025 (an 18-month gap). 1DM Lite stopped at 15.2 (28 Oct 2021) and its listing tells users to move to 1DM. | D-CLP, D-CL, D-CLL, D-PLAYL | confirmed |
| Play listing dates | 1DM listing says updated 14 Oct 2026; 1DM+ listing still said updated 7 Apr 2025 when read, so 20.0 may not yet be live for 1DM+ on Play | D-PLAY, D-PLAYP | confirmed (as read) |
| Price | 1DM+ list price 3.99 USD one-time (2.67 USD sale seen); AlternativeTo quotes about 1 USD (regional or outdated). Refund within 15 days through the developer. | D-PLAYP, X-ALT, D-FAQ | confirmed |
| Popularity | 1DM 50M+ installs, rating 4.5 (about 597K reviews); 1DM+ 100K+ installs, 4.6 to 4.7; Lite 1M+, 4.5 | D-PLAY, D-PLAYP, D-PLAYL | confirmed |
| Tier limits | Free 1DM: 16 parts per download. 1DM+: 32 parts, 30 simultaneous downloads, scheduler, no ads. Lite: 16 parts, 10 simultaneous downloads. | D-PLAY, D-PLAYP, D-PLAYL | confirmed |
| Free 1DM simultaneous-download limit | Not stated in any source read | - | unverified |
| YouTube | Explicitly not supported | D-PLAYP, D-FAQ | confirmed |
| Key libraries | libtorrent (jlibtorrent) for torrents, FFmpeg for merge/convert, Android System WebView for the browser | D-FAQ, D-CLP | confirmed |

## B2. Feature inventory (1DM family)

### B2.1 Download engine and segmentation

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-001 | Multi-part download | Up to 16 parts (free, Lite), up to 32 parts (Plus) | Free 16 / Plus 32 | D-PLAY, D-PLAYP, D-PLAYL | confirmed |
| D-002 | Simultaneous downloads | Up to 30 (Plus, raised in 13.0), up to 10 (Lite, raised in 13.0.1) | Plus 30 / Lite 10 | D-CLP, D-CLL, D-PLAYP | confirmed |
| D-003 | "Number of downloads" setting | Advanced settings; vendor suggests 2 to 3 if the device overheats | All | D-FAQ | confirmed |
| D-004 | "Number of parts" setting | Advanced settings; lower it for SD cards (under 10) | All | D-FAQ | confirmed |
| D-005 | Per-domain part count | Parts number can be set per server domain (Home menu > Other stuffs) | All | D-CLL (5.6.1), D-CLP (11.6) | confirmed |
| D-006 | Advanced download method | Splits a file into extra queued parts for steadier speed; global and per-download toggle; turn off for servers that return "forbidden" | All | D-FAQ, D-SITE | confirmed |
| D-007 | Pause / resume | Where the server supports it; "Resume: Yes/No" indicator | All | D-PLAYP, D-FAQ | confirmed |
| D-008 | Pause all / Start all / Remove all | Bulk actions, also from the notification | All | D-PLAYP, D-CLP (11.3.2) | confirmed |
| D-009 | Unlimited retries with custom delay | Retry settings screen | All | D-PLAYP | confirmed |
| D-010 | Always retry | Retry even errors classed as unrecoverable | All | D-CLP (12.5) | confirmed |
| D-011 | Auto-resume after process death | Downloads interrupted by Android resume automatically (20.0) | All | D-CL | confirmed |
| D-012 | Refresh link (manual) | Enter a new URL for an existing download, then Update or Start | All | D-FAQ | confirmed |
| D-013 | Refresh link in browser | Open the page in the built-in browser and choose "Update existing download link"; multiple refresh links at once (12.1) | All | D-FAQ, D-CLP | confirmed |
| D-014 | Global speed limit | Speed limiter | All (listed for Lite and Plus) | D-PLAYL, D-PLAYP | confirmed |
| D-015 | Per-download speed limit | | Plus (listed); free unverified | D-PLAYP | confirmed for Plus |
| D-016 | Wi-Fi-only downloads | | All | D-PLAYP, D-PLAYL | confirmed |
| D-017 | Daily download limit / data usage limit | Android 6+; scope "1DM only" or "whole device"; a separate "mobile data usage limit plugin" app exists | All | D-CLP (12.1), D-PLAY | confirmed |
| D-018 | Error handler | Guards against corrupt files; checks that the file still exists during download | All | D-PLAY, D-CLL (15.0) | confirmed |
| D-019 | gzip / deflate streams | | All | D-CLP (11.0) | confirmed |
| D-020 | Large files | Over 2 GB / 4 GB supported except on FAT32 cards (clear error in 20.0) | All | D-FAQ, D-CL | confirmed |
| D-021 | Create empty file (pre-allocate) | Storage option | All | D-SITE | confirmed |
| D-022 | Merge parts on phone storage / force phone storage for many-part downloads | Storage options to avoid slow SD writes | All | D-SITE | confirmed |
| D-023 | User-Agent choice | Mobile or desktop UA in Advanced settings (new downloads only) | All | D-FAQ | confirmed |
| D-024 | Skip if exists / overwrite options | "Download link exists" dialog options; Skip-if-exists (18.0); "Overwrite existing file" keeps the name (20.0) | All | D-CLP, D-CLL | confirmed |
| D-025 | Secure URL mode | Hides/protects URLs in the list; better refresh in this mode | All | D-CLP (13.0.5) | confirmed |
| D-026 | Basic auth without password | | All | D-CLL (15.0) | confirmed |
| D-027 | Android system downloader hand-off | Optional use of the system downloader for eligible direct HTTP(S) files (20.0) | All | D-CLP | confirmed |
| D-028 | Download diagnostics | Advanced switch (off by default) with log sharing (20.0) | All | D-CLP | confirmed |
| D-029 | Parallel post-processing | Merge, move and torrent start no longer block other downloads (20.0) | All | D-CLP | confirmed |

### B2.2 Protocols

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-030 | HTTP / HTTPS | | All | D-PLAY | confirmed |
| D-031 | FTP | Not mentioned in any source read | - | not found | unverified |
| D-032 | HLS (m3u8) | Download and merge; AES-128; key and IV can be supplied via `m3u8_key_base64` / `m3u8_iv_base64` URL parameters | All | D-FAQ, D-CLP (17.0) | confirmed |
| D-033 | MPEG-DASH (mpd) | Since 12.1 | All | D-CLP | confirmed |
| D-034 | M3U playlists | | All | D-PLAY | confirmed |
| D-035 | BitTorrent | See B2.6 | All | D-PLAY | confirmed |
| D-036 | MEGA | File and folder links, saved token/session ID (14.0) | All | D-CLP, D-FAQ | confirmed |
| D-037 | Google Drive | File downloads; folder downloads with authorization (18.0); sorting by name/size (20.0) | All | D-CLP | confirmed |
| D-038 | blob / data URIs | Blob files (browser cache) handled in move automation; data-URI images | All | D-CLL | confirmed |
| D-039 | Ignore SSL errors | Browser privacy setting | All | D-CLP (12.1) | confirmed |

### B2.3 Built-in browser

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-040 | Tabs | Multiple tabs, tab drawer, drag reorder, clone tab, multi-select and range select, refresh selected, reload all, load all frozen tabs, reopen closed tabs, undo close | All | D-CLP | confirmed |
| D-041 | Remember tabs | Save active tabs on exit (default on); incognito tab restore optional | All | D-CLP (11.4, 14.0) | confirmed |
| D-042 | Incognito mode | Separate search engine settings; clear on exit; incognito secure mode | All | D-PLAY, D-CLP | confirmed |
| D-043 | Bookmarks | Folders, custom sort, open all in folder (with or without subfolders), bookmark all tabs, HTML import/export, item width setting | All | D-CLP | confirmed |
| D-044 | History | Revamped screen, multi-select, open in background tab | All | D-CLP, D-CLL | confirmed |
| D-045 | Ad blocker | Hosts + network + cosmetic filters; many default sources (OISD, FFAdblock, 50k+ default hosts, 1M-record source); auto-update interval; "Subscribe" links add lists; per-site disable; blocked counter; reset; filter creation dialog; `loadurl` rule type | All | D-CLP, D-CLL, D-FAQ | confirmed |
| D-046 | Popup handler | Redesigned with preview, bottom sheet, foreground/background, URL-length warning | All | D-CLP (12.8, 14.0) | confirmed |
| D-047 | Hide element | Pick and preview elements, per-site rules, import/export (20.0) | All | D-CLP | confirmed |
| D-048 | Userscripts | Script manager with menus, logs, dependencies/resources, per-script site and network permissions, manual and daily updates (20.0) | All | D-CLP | confirmed |
| D-049 | Password manager | Encrypted vault, PIN/biometric, generator, multiple accounts, notes, autofill and save prompts, encrypted import/export, CSV import from major browsers and managers (20.0) | All | D-CLP | confirmed |
| D-050 | Page translation | Compact bar, per-tab language, show original, auto-translate, per-site preference (20.0) | All | D-CLP | confirmed |
| D-051 | Custom DNS | DoT and DoH providers, named custom servers; custom entries and some presets need 1DM+ | Partly Plus | D-CLP, D-CL | confirmed |
| D-052 | WebRTC blocking | Global or per site (20.0) | All | D-CLP | confirmed |
| D-053 | Site settings | Per-site: permissions (camera, mic, location, external app), viewport, text size, desktop mode, adblock, refresh-rate match; reached from the padlock | All | D-CLP, D-FAQ | confirmed |
| D-054 | SSL padlock details | Certificate info with SHA-1/SHA-256 | All | D-CLP, D-CLL | confirmed |
| D-055 | Reader mode | With search, save, text-to-speech | All | D-CLP, D-CLL | confirmed |
| D-056 | Read page aloud | Browser menu and quick-settings tile | All | D-CLP | confirmed |
| D-057 | Save page offline | "Save page"; Saved pages list; configurable location | All | D-FAQ, D-CLP | confirmed |
| D-058 | Print page | | All | D-CLP (11.0) | confirmed |
| D-059 | Dark mode for web pages | Plus follow-system theme (17.2) | All | D-CLP | confirmed |
| D-060 | Desktop mode | Persistent option, per-site, toggle shortcut | All | D-CLP | confirmed |
| D-061 | Search engines | Google, Bing, Yahoo, Yahoo Japan, Yandex, Brave, AOL; suggestions provider or none; Ask removed in 20.0 | All | D-CLP | confirmed |
| D-062 | Reverse image search | Google Lens, Bing, Yandex, SauceNAO, TinEye; six engines on start page | All | D-CLP | confirmed |
| D-063 | Start page | Up to 40 editable shortcuts, voice search, optional Google/Bing news feed with blocking, "simple homepage" switch | All | D-CLP | confirmed |
| D-064 | Address bar customization | Bottom address bar, 50+ assignable actions, hide Download button, swipe to switch tabs, URL without scheme | All | D-CLP (12.5, 20.0) | confirmed |
| D-065 | Shortcut/menu strip | 50+ actions, reorderable browser menu, icon colours | All | D-CLP | confirmed |
| D-066 | One-hand mode and gestures | One-hand mode, edge-gesture height, override system gesture navigation, back long-press behaviours | All | D-CLP | confirmed |
| D-067 | Forced interactions | Force zoom, force text selection, force long press | All | D-CLP (11.4) | confirmed |
| D-068 | Long-press menus | Configurable actions for links and images: preview, copy, share, open in editor, search by image | All | D-CLP | confirmed |
| D-069 | Find in page / Chrome-style search | | All | D-CLL | confirmed |
| D-070 | View page source / page resources | | All | D-CLP, D-CLL | confirmed |
| D-071 | QR scanner | | All | D-CLP (11.6) | confirmed |
| D-072 | JavaScript toggle, block images | | All | D-CLP | confirmed |
| D-073 | Privacy headers | Save-Data header; Safe Browsing toggle | All | D-CLP | confirmed |
| D-074 | Clear browsing data | History, cache, cookies, web storage, full WebView data; clear on exit | All | D-PLAY, D-CLP | confirmed |
| D-075 | External app confirmation | Ask before a site opens another app; block-event messages | All | D-CLP, D-CLL | confirmed |
| D-076 | Login via external browser | Copy a script, log in elsewhere, bring cookies back; cookie import (18.0) | All | D-FAQ, D-CLP | confirmed |
| D-077 | Cloudflare / CAPTCHA handling | Fix option (18.0) and guidance to pause media capture during checks | All | D-CLP, D-FAQ | confirmed |
| D-078 | File uploads | Multi-file upload, camera capture | All | D-CLP (17.0, 20.0) | confirmed |
| D-079 | Multi-window, tablets | Multi-window support; back/forward in toolbar on tablets | All | D-CLP | confirmed |
| D-080 | Block website | Hosts-based site blocking | All | D-CLP (12.5, 15.5) | confirmed |
| D-081 | Bookmarklets | Suggested in address bar (20.0) | All | D-CLP | confirmed |
| D-082 | DRM request handling option | Option for how to answer DRM play requests (may make a site fall back to capturable m3u8) | All | D-CLL (5.0), D-CLP | confirmed |

### B2.4 Capture from other apps and browsers

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-083 | Share / open-with capture | Receives links from Chrome, Firefox, stock browser and other apps | All | D-PLAYP, D-FAQ | confirmed |
| D-084 | Smart download (clipboard) | Background service offers to download a copied link; can skip the editor; persistent notification on Android 8+ unless battery optimization is off | All | D-FAQ, D-SITE | confirmed |
| D-085 | Multi-link clipboard import | Parse all links in the clipboard | All | D-CLP (12.1) | confirmed |
| D-086 | Quick-settings tiles | Up to four tiles with custom action, icon and label (Android 7+) | All | D-CLP, D-CLL | confirmed |
| D-087 | Download editor | Dialog with URL, name/extension split, location, parts, preview, open page URL; can be skipped | All | D-CLP | confirmed |
| D-088 | Disable URL handler | Option to stop the downloader from registering as a link handler | All | D-CLL (15.2) | confirmed |

### B2.5 Media / stream capture

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-089 | Media sniffer | Detects audio/video while a page plays; badge in the browser opens the captured list | All | D-FAQ, D-PLAY | confirmed |
| D-090 | Captured list tools | Filter by size (KB/MB), type, min/max duration, resolution, language, regex name search; show page title; hide experimental or no-audio items; multi-download; share link | All | D-CLP, D-CLL | confirmed |
| D-091 | Custom sniffer types | Add or skip file extensions and content types; `!` negation | All | D-CLP | confirmed |
| D-092 | Capture audio/video toggle | Switch capture off for login or CAPTCHA pages | All | D-FAQ | confirmed |
| D-093 | TS to MP4 auto-convert | After download; fallback to merge as TS | All | D-PLAY, D-CLP | confirmed |
| D-094 | Merge separate audio and video | For new or existing downloads (20.0); earlier FAQ said to use another app | All | D-CLP, D-FAQ | confirmed |
| D-095 | Force merge with missing parts | For m3u8/mpd | All | D-CLP (12.5) | confirmed |
| D-096 | Subtitle capture | Automatic subtitle capture toggle; subtitle preview with encoding options and download | All | D-CLP, D-CLL | confirmed |
| D-097 | Social media buttons | Dedicated download buttons for Twitter, TikTok, 9Gag, Reddit, Tumblr, Pinterest, Vimeo; Facebook and Instagram downloads were removed in 12.8 | All | D-CLP | confirmed |
| D-098 | Image download | Long-press image, server file name option, location/name prompt | All | D-CLL | confirmed |
| D-099 | Overlay video player | PiP, background play, notification controls, gestures (seek, brightness, volume), speed, loop, zoom, aspect ratio, rotation, lock, external subtitles (SRT, VTT, ASS) with styling, equalizer, "Go live" (20.0) | All | D-CLP | confirmed |
| D-100 | Match refresh rate to video | Off by default; also per site | All | D-CLP | confirmed |
| D-101 | Preview before download | Audio/video preview with chosen User-Agent | All | D-CLP | confirmed |
| D-102 | YouTube | Not supported by policy | n/a | D-FAQ | confirmed (absent) |

### B2.6 Torrent

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-103 | Sources | Magnet link, torrent URL, local .torrent file, info hash (public torrents) | All | D-PLAY, D-CLL (15.0) | confirmed |
| D-104 | File selection and priority | Choose files; change selection and priority mid-download without pausing (20.0); folder view default; search and sort | All | D-CLP | confirmed |
| D-105 | Trackers | Default tracker list, edit trackers, tracker options (17.0) | All | D-CLP | confirmed |
| D-106 | PeX toggle | | All | D-CLP (15.9) | confirmed |
| D-107 | IP filter | Torrent IPFilter loading | All | D-CLL (15.2) | confirmed |
| D-108 | Force check | Re-verify data | All | D-CLL (15.2) | confirmed |
| D-109 | Separate move rule for torrents | | All | D-CLP (11.4) | confirmed |
| D-110 | SAF folders for torrents | Download into folders granted through the system picker (20.0) | All | D-CLP | confirmed |
| D-111 | Seeding controls, DHT, encryption, sequential download | Not described in sources read | - | not found | unverified |

### B2.7 Grabber and batch

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-112 | Website grabber | Collects static media and file links from a page; multi-URL, recursion level, thread count, cancel, select all, regex search, size filter, export links | All | D-PLAY, D-CLP | confirmed |
| D-113 | Cloud folder expansion | Google Drive and MEGA links expanded into files (20.0) | All | D-CLP | confirmed |
| D-114 | Batch (pattern) downloader | `*` placeholder replaced by a number or letter range with start, end and zero-padded digit count; BigNumber support | All | D-FAQ, D-CLP (15.9) | confirmed |
| D-115 | Import links from text file | With download-location choice | All | D-PLAY, D-CLP | confirmed |
| D-116 | Export links | | All | D-PLAYP | confirmed |
| D-117 | Open tab for all links | | All | D-CLP | confirmed |

### B2.8 Scheduling and automation

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-118 | Download scheduler | Start/stop times; Wi-Fi-only scheduler; separate retry option; survives reboot (fixed 20.0) | Plus (store says Plus-only); Lite changelog 13.0.5 also lists it | D-PLAY, D-CLL | confirmed (tier inconsistent) |
| D-119 | Alarm-clock trigger | Option to use the system alarm manager for exact starts | Plus | D-CLP (13.0.5) | confirmed |
| D-120 | Disable auto scheduling | | All | D-CLP (11.6) | confirmed |
| D-121 | Automation: move after download | Move finished files, per-download toggle | All | D-CLP | confirmed |
| D-122 | Automation: remove links after download | | All | D-CLP (11.0) | confirmed |
| D-123 | Automation: Wi-Fi off after downloads | | All | D-CLP (11.4) | confirmed |
| D-124 | Automation: app behaviour after finish/pause/stop/error | | All | D-CLP (12.5) | confirmed |
| D-125 | Scheduled backups | See B2.13 | All | D-CLP | confirmed |

### B2.9 Queues

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-126 | Global concurrency queue | Extra downloads wait until a slot is free (single implicit queue) | All | D-FAQ | likely |
| D-127 | Named multiple queues | No evidence of user-defined queues | n/a | not found | unverified (assumed absent) |

### B2.10 File management

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-128 | Categories | By type (music, video, document, archive, picture, torrent) or by time | All | D-PLAY, D-PLAYP | confirmed |
| D-129 | Sorting | Name (alphanumeric), size, date | All | D-PLAYP, D-CLP | confirmed |
| D-130 | Home tabs | Rearrangeable tabs, "Started" tab, download count on tab | All | D-CLP, D-CLL | confirmed |
| D-131 | Download location | Internal storage, SD card, USB OTG, private app storage, SAF picker; default folder Download/1DMP | All | D-FAQ, D-CLP | confirmed |
| D-132 | Hidden folder | Hide downloads from gallery and other apps | All | D-PLAY, D-PLAYP | confirmed |
| D-133 | Multi-select and total size | Long-press multi-select with total selected size | All | D-CLL (15.0) | confirmed |
| D-134 | Properties and hashes | MD5, SHA-256, compare with clipboard | Plus listed for MD5; hashes in Lite changelog too | D-PLAYP, D-CLL | confirmed |
| D-135 | Open / share / open folder | Default apps per file type | All | D-PLAYP, D-CLL | confirmed |
| D-136 | APK family types | apks, apkm, xapk recognised | All | D-CLP (14.0) | confirmed |
| D-137 | New image types | AVIF, HEIC, HEIF, JPEG XL (20.0) | All | D-CLP | confirmed |
| D-138 | Storage info | Screen added in 18.0 | All | D-CLP | confirmed |
| D-139 | Export/import unfinished download | `.idm` / `.1dm` file plus the partial file, resumable on another device (5.5.1+) | All | D-FAQ | confirmed |

### B2.11 UI / UX and themes

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-140 | Themes | Light, dark, follow system, custom light/dark | All | D-PLAYP, D-CLP | confirmed |
| D-141 | Theme marketplace | Search, preview, apply, share by URL; many colour slots | All | D-CLP, D-FAQ | confirmed |
| D-142 | App icon choice | 5 icons (20.0); adaptive icon | All | D-CLP | confirmed |
| D-143 | Progress display options | Percent + MB, full file name in progress bar, bottom progress bar, active time, expand/collapse names | All | D-CLP, D-CLL | confirmed |
| D-144 | Speed unit | Bits or bytes per second | All | D-CLL (15.0) | confirmed |
| D-145 | Floating buttons | Movable browser button, swap with action button | All | D-CLP, D-CLL | confirmed |
| D-146 | Settings search | Search across all settings screens | All | D-CLP, D-CLL | confirmed |
| D-147 | Keep screen on | | All | D-CLL (15.0) | confirmed |
| D-148 | Exit options | Exit from menu or notification; Tasker-callable exit activities; removes app from Recents | All | D-CLP | confirmed |
| D-149 | In-app changelog, help pages, feedback with screenshot | | All | D-CLP | confirmed |
| D-150 | Community links | Telegram group, Reddit link | All | D-CLP | confirmed |

### B2.12 Notifications

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-151 | Individual progress notifications | With optional action buttons | All | D-PLAYP, D-CLP | confirmed |
| D-152 | Combined notification | "Combine notifications" and "Display detailed notification" | All | D-FAQ | confirmed |
| D-153 | Hide when screen off | Avoid waking the screen every second | All | D-FAQ, D-CLL | confirmed |
| D-154 | Hide from lock screen | | All | D-CLP (12.5) | confirmed |
| D-155 | Overlay (floating) progress | Overlay notification settings with combined progress | All | D-CLP | confirmed |
| D-156 | Sound and vibration on completion | Sound picker with search, vibration duration | All | D-PLAYP, D-CLP | confirmed |
| D-157 | Notification channels | Downloads, service, other alerts | All | D-CLP | confirmed |
| D-158 | Update interval | Notification refresh changed from 500 ms to 1000 ms (18.0) | All | D-CLP | confirmed |
| D-159 | Push notification opt-outs | Opt out of future event notifications | All | D-CLL | confirmed |

### B2.13 Settings, backup, integration

| ID | Feature | Detailed description | Free/Paid | Source | Confidence |
|---|---|---|---|---|---|
| D-160 | Settings groups | General, Advanced, Notification, Retry, Automation, Torrent, Overlay, Browser (General, Advanced, Display, Privacy, Accessibility, Bookmark), Site settings | All | D-CLP, D-CLL | confirmed |
| D-161 | Wake lock / Wi-Fi lock | "Acquire wake lock", "Acquire wifi lock" | All | D-FAQ | confirmed |
| D-162 | Battery-optimization guidance | In-app/FAQ steps, dontkillmyapp link, convert to system app on rooted devices | All | D-FAQ | confirmed |
| D-163 | Proxy | With or without authentication; SOCKS5 | Plus (Lite listing says proxy is a Plus advantage) | D-PLAYP, D-PLAYL, D-CLP | confirmed |
| D-164 | Saved site credentials | For password-protected downloads | All | D-PLAYP | confirmed |
| D-165 | Export / import data | Settings, bookmarks, history, download list, saved pages, hosts; select-all | All | D-FAQ, D-CLL | confirmed |
| D-166 | Backup and Restore 2.0 | Local, Google Drive, Dropbox, custom REST server; password; selective restore; scheduled or on open/close; Wi-Fi and retention rules (20.0) | All | D-CLP | confirmed |
| D-167 | Reset / clear app data | | All | D-CLP | confirmed |
| D-168 | Intent API | Schemes `idmdownload` / `1dmdownload`; VIEW intent with headers (JSON), cookies, referer, UA, file name, multi-file lists, `secure_uri`, `force_editor`, `hide_browser_option` | All | D-FAQ, D-SITE | confirmed |
| D-169 | Service control intents | Start/pause one or all; `DownloadServiceExternal` as a foreground service on Android 8+ (Lite keeps `DownloadService`); shell commands | All | D-FAQ | confirmed |
| D-170 | Cross-edition hand-off | Lite can accept links sent from 1DM+ | Lite | D-CLL | confirmed |
| D-171 | Languages | 22 listed on Lite; additions include Hindi (complete), Kurdish, Amharic, Hebrew, Persian (partial), Spanish (LatAm) | All | D-PLAYL, D-CLP | confirmed |
| D-172 | Monetization | Free: ads (including full-screen ads per reviews); Plus: one-time purchase, Play licence check; donation option | Free/Plus | D-PLAY, D-FAQ, D-CLP | confirmed |
| D-173 | Privacy posture | Crashlytics added (11.5) then removed (12.1); Play data-safety says no data shared | All | D-CLP, D-PLAY | confirmed |
| D-174 | Antivirus scan hook | None found | n/a | not found | unverified (assumed absent) |

**1DM rows catalogued: 174** (many rows bundle several individual toggles; the vendor changelog contains several hundred micro-options, summarised here by group).

**Total rows in this report: 389** (215 IDM + 174 1DM).

## B3. 1DM limitations and user complaints

| # | Limitation / complaint | Detail | Source |
|---|---|---|---|
| 1 | Ads in the free edition | Full-screen ads reported by reviewers; editorial "ads can get pretty annoying" | D-PLAY, X-GS |
| 2 | Background kills | Large FAQ section on downloads stopping in background; needs battery exemptions, wake locks, locking in Recents | D-FAQ |
| 3 | Licence check failures | 1DM+ "license check failed" and repeat-payment prompts tied to Play Store state | D-FAQ |
| 4 | No YouTube; Facebook and Instagram removed | Policy-driven removals | D-FAQ, D-CLP |
| 5 | Slow or failed merges | Review reports a 100 MB file taking 45 minutes and then failing to merge | X-GS |
| 6 | SD-card pain | Permission errors, slow writes, FAT32 size limit, scoped-storage changes | D-FAQ, D-CLP |
| 7 | Overheating / crashes at high concurrency | Vendor tells users to drop to 2 or 3 downloads | D-FAQ |
| 8 | Ad blocker breaks sites; CAPTCHA and Cloudflare loops | | D-FAQ, D-CLP |
| 9 | Steep learning curve | "Takes time to figure out all the features"; settings sprawl | X-GS |
| 10 | Long release gaps | 18.2 (Apr 2025) to 20.0 (Oct 2026); Lite abandoned since 2021 | D-CLP, D-CLL |
| 11 | No named queues, no site-mirroring with link conversion, no antivirus hook, no desktop companion | Not found in any source | (absence) |
| 12 | Screen wake / notification spam | Needs special settings to avoid | D-FAQ |
| 13 | WebView dependence | Media capture breaks until System WebView/Chrome is updated | D-FAQ |

Caveat: review-site access was limited (several sites blocked automated reading), so complaint coverage rests mainly on the vendor's own FAQ plus one aggregator.

---

# PART C. IDM desktop features with no (or weak) Android equivalent today

"Today" means in 1DM/1DM+; other Android managers are covered by other teams. The right-hand column is analyst guidance for a sideloaded APK and is not sourced.

| # | IDM feature | Status in 1DM | What would be needed on Android |
|---|---|---|---|
| 1 | Dynamic segmentation (halve the largest segment, reuse connections) | 1DM uses fixed "parts" plus an "advanced download method"; true dynamic re-splitting is not documented | Implement a dynamic range scheduler over a connection pool (HTTP/1.1 keep-alive and HTTP/2 streams), with positional writes into a pre-allocated file so there is no merge step |
| 2 | Capture from any browser and any app (advanced integration) | Only share-intent, clipboard and the built-in browser | Options: (a) local VpnService that observes traffic (TLS limits what can be seen), (b) AccessibilityService to read URLs/links in other browsers, (c) companion extensions for browsers that allow them on Android (Firefox, Kiwi-style), (d) register as handler for download MIME types and schemes. Sideloading permits (a) and (b), which Play policy restricts. |
| 3 | Force/prevent hotkeys | None | Replace with long-press menu, per-site rules and a quick toggle tile |
| 4 | Multiple named queues with own concurrency, schedule and post-actions | Single implicit queue plus one scheduler | Queue entity with per-queue limits, schedules (AlarmManager exact alarms plus WorkManager), and post-actions |
| 5 | Synchronization queue (periodic re-check of changed files) | None | Periodic conditional requests (ETag / Last-Modified) through WorkManager |
| 6 | Site Grabber wizard: depth per site, other-site levels, include/exclude filters, size limits, templates, saved projects, link conversion for offline browsing, scheduled re-sync | 1DM grabber is page-level with recursion level; no mirror or link rewriting | A crawler engine with a project model, HTML parser plus optional WebView rendering for script-built links, link rewriting, and project scheduling |
| 7 | Download quota ("N MB per M hours") | Daily data limit only | Rolling-window quota counter that pauses and resumes |
| 8 | Per-server connection exceptions table | Per-domain part count exists | Already close; add per-host connection and speed rules |
| 9 | Post-download virus scan hook | None | No general command-line scanners on Android; offer hash lookup against online reputation services, intent hand-off to an installed AV app, and APK signature inspection |
| 10 | Command line | Intent API and shell `am` commands | Document intents, add an `adb`/Tasker/Termux-friendly interface and optionally a local HTTP or WebSocket control API |
| 11 | Post-actions: shut down, sleep, hibernate, hang up, run a program | Wi-Fi off, exit app | Shutdown needs root or Shizuku; otherwise offer Wi-Fi/hotspot off, exit, run Tasker task, open a file, send a broadcast |
| 12 | Wake PC from sleep for schedule | Alarm-based scheduler | Exact alarms with `setAlarmClock`, battery-optimization exemption, foreground service start from alarm |
| 13 | Dial-up/VPN connection control, redial | None | Not applicable; replace with "only on chosen networks/SSIDs", "only when VPN is up", metered-network rules |
| 14 | Proxy depth: PAC scripts, per-protocol proxies, bypass list, NTLM/Kerberos/Negotiate | Proxy with auth, SOCKS5 (Plus) | Add PAC evaluation, bypass lists, per-download proxy, NTLM library; Kerberos is rarely practical on Android |
| 15 | Site logins manager scoped by URL path | Saved credentials exist; path scoping unverified | URL-prefix credential store in the Android Keystore |
| 16 | Download File Info with ZIP preview | None found | Read the ZIP central directory through range requests |
| 17 | Drag and drop / drop target | Not applicable | Floating bubble as drop target, share sheet, drag-and-drop in multi-window and on tablets/desktops (DeX) |
| 18 | Category tied to sites, auto-folder rules | Type/time categories only | Rule engine: extension, MIME, host, size, source app to folder and queue |
| 19 | Customizable toolbar, columns, skins | Themes yes; list columns no | Configurable list density, columns on tablets, sort and group presets |
| 20 | Event sounds per event | Completion sound only | Per-event sound and vibration map through notification channels |
| 21 | Registry export of everything; `.ef2`-style list export | 1DM is ahead (cloud backup) | Keep parity and add import of IDM export files and 1DM `.1dm` files |
| 22 | "Download all links" with filter dialog from any browser | Grabber inside built-in browser only | Share a page URL from any browser into the grabber; accessibility-based link harvest |
| 23 | Live-stream stop-and-save, 4K/8K, AV1, MKV muxing | TS/MP4 merging, HLS/DASH; live recording unverified | FFmpeg-based remux pipeline with live HLS/DASH recording and container choice |
| 24 | MMS / RTMP | None | Low value; RTMP through FFmpeg if demanded |

Android platform constraints the architect should plan for (analyst notes, not sourced from the products): foreground-service type and time limits on recent Android versions for long transfers, the "user-initiated data transfer" job type, scoped storage and the Storage Access Framework (broad file access is possible for a sideloaded APK but must still be requested), exact-alarm permission, vendor battery killers, and notification permission. 1DM's own FAQ shows these are the dominant source of user pain.

Areas where 1DM already exceeds IDM and must also be matched: BitTorrent, a full browser with ad blocking, userscripts, password manager, translation, custom DNS, overlay player with PiP, MEGA and Google Drive folder support, hashes, cloud backup, intent API, per-download export/import, themes marketplace.

---

# PART D. Open questions (could not verify)

1. IDM: exact dropdown values for "Connection Type/Speed" and "Default max. conn. number" (believed 1, 2, 4, 8, 16, 24, 32), plus timeout and retry defaults.
2. IDM: the batch-download dialog (asterisk template, from/to, wildcard width, letter ranges) and "add batch download from clipboard" were not reachable on a vendor page; the export file extension (`.ef2`) is from memory.
3. IDM: progress-dialog tab names and whether per-download "on completion" actions (hang up, exit, shut down) exist as remembered.
4. IDM: speed-limiter units and the "always turn on at start" option; whether a true global (aggregate) limit exists.
5. IDM: list of sound events; full list of main-menu items (Tasks, File, Downloads, View, Help, Registration) and context-menu items (Redownload, Move/Rename, Remove, Open with).
6. IDM: whether MPEG-DASH is supported by name; exact DRM stance.
7. IDM: COM/SDK API for third parties; maximum number of queues and of simultaneous files per queue.
8. IDM: legal entity (Tonec FZE vs Tonec Inc.) and refund policy.
9. 1DM: simultaneous-download limit of the free edition; whether the scheduler and proxy are truly Plus-only (store text says so, the Lite changelog lists a scheduler).
10. 1DM: FTP/SFTP support; torrent seeding, DHT, encryption, sequential download and upload-limit settings.
11. 1DM: exact ranges for speed limit, retry delay, and the complete settings tree (needs a hands-on install and screen-by-screen capture).
12. 1DM: changelog before 11.0 (March 2020) is not published on the vendor site.
13. 1DM: whether 20.0 features (password manager, userscripts, backup) are identical in free and Plus apart from custom DNS.
14. Both: independent user-review corpora (Play reviews, Reddit, VideoHelp) were largely blocked to automated reading; a manual review sweep is recommended.

Recommended next step: a hands-on audit (IDM 6.43 trial on Windows; 1DM 20.0 and 1DM+ on Android 14/15) capturing every dialog and settings screen to close the unverified rows.
