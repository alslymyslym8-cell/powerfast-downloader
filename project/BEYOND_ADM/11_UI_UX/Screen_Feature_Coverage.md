# Screen–feature coverage audit (design artboards vs prioritised features)

| Field | Value |
|---|---|
| Date | 2026-11-18 |
| Inputs | 42 artboards `/home/claude/design/project/*.dc.html` (text, labels and controls read); `UI_UX_Specification.md`; `Feature_Prioritization.csv` (snapshot read once at start: 2,863 rows, 2,609 with priority P0–P4); `baseline_master.csv` (descriptions); `Functional_Requirements.md` (FR ids) |
| Output | `Screen_Feature_Coverage.csv` (one row per prioritised feature) and this file |
| Method | Keyword rules on `feature_en` against the extracted artboard text, then a row-by-row review in batches (by release, then by category) with manual overrides. Judgement calls are recorded in the CSV `element` and `note` columns |
| Status | DRAFT — audit of mock-ups, not independently verified |


> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## Rules used

- **USER-FACING**: the feature needs its own control, setting, status text, message, sheet or notification. **BACKGROUND**: engine or platform behaviour with no UI of its own; the CSV `note` names the generic element that shows its effect (row state chip, Details › Why/Log, add sheet entry point, or none).
- **COVERED**: the specific control or text is drawn on an artboard (the `element` column quotes it). **PARTLY**: the artboard that should hold it exists but the specific control is not drawn (`note` starts with ADD:). **MISSING**: no artboard exists for it; `artboard` names the NEW artboard needed.
- A group summary row (simple Settings, "خيارات متقدمة" link, a tab label whose content is not drawn) does not count as coverage of a specific setting; those rows are PARTLY or MISSING.
- Releases are taken from `release_phase`: rows held pending DT-002 or legal review are shown as HELD/LEGAL with their proposed release; P4 rows are UNSCHEDULED.

## 1. Totals by release

| Release | Rows | Background | User-facing | Covered | Partly | Missing | Covered % of user-facing |
|---|---|---|---|---|---|---|---|
| **R1a** | 346 | 39 | 307 | 117 | 53 | 137 | 38% |
| **R1b** | 100 | 5 | 95 | 22 | 17 | 56 | 23% |
| R1 (a+b) | 446 | 44 | 402 | 139 | 70 | 193 | 35% |
| R2 | 654 | 101 | 553 | 74 | 122 | 357 | 13% |
| R3 | 481 | 85 | 396 | 33 | 125 | 238 | 8% |
| R4 | 162 | 14 | 148 | 14 | 60 | 74 | 9% |
| R5 | 25 | 1 | 24 | 12 | 5 | 7 | 50% |
| R5+ | 63 | 8 | 55 | 8 | 18 | 29 | 15% |
| HELD(prop. R1) | 1 | 1 | 0 | 0 | 0 | 0 | — |
| HELD(prop. R2) | 669 | 12 | 657 | 36 | 96 | 525 | 5% |
| HELD(prop. R3) | 7 | 0 | 7 | 0 | 4 | 3 | 0% |
| HELD(prop. R4) | 3 | 0 | 3 | 0 | 1 | 2 | 0% |
| LEGAL(prop. R2) | 2 | 1 | 1 | 0 | 1 | 0 | 0% |
| LEGAL(prop. R3) | 1 | 1 | 0 | 0 | 0 | 0 | — |
| LEGAL(prop. R4) | 12 | 2 | 10 | 0 | 10 | 0 | 0% |
| UNSCHEDULED(P4) | 83 | 27 | 56 | 0 | 19 | 37 | 0% |
| Scheduled R1a–R5+ | 1831 | 253 | 1578 | 280 | 400 | 898 | 18% |
| **All prioritised rows** | 2609 | 297 | 2312 | 316 | 531 | 1465 | 14% |

## 2. Totals by release and priority

| Release | Priority | Rows | User-facing | Covered | Partly | Missing |
|---|---|---|---|---|---|---|
| R1a | P0 | 339 | 303 | 113 | 53 | 137 |
| R1a | P1 | 3 | 1 | 1 | 0 | 0 |
| R1a | P3 | 4 | 3 | 3 | 0 | 0 |
| R1b | P0 | 100 | 95 | 22 | 17 | 56 |
| R2 | P1 | 649 | 549 | 71 | 122 | 356 |
| R2 | P3 | 5 | 4 | 3 | 0 | 1 |
| R3 | P1 | 57 | 47 | 5 | 14 | 28 |
| R3 | P2 | 423 | 349 | 28 | 111 | 210 |
| R3 | P3 | 1 | 0 | 0 | 0 | 0 |
| R4 | P0 | 1 | 1 | 1 | 0 | 0 |
| R4 | P1 | 64 | 60 | 8 | 25 | 27 |
| R4 | P2 | 97 | 87 | 5 | 35 | 47 |
| R5 | P3 | 25 | 24 | 12 | 5 | 7 |
| R5+ | P3 | 63 | 55 | 8 | 18 | 29 |
| HELD(prop. R1) | P0 | 1 | 0 | 0 | 0 | 0 |
| HELD(prop. R2) | P1 | 669 | 657 | 36 | 96 | 525 |
| HELD(prop. R3) | P1 | 4 | 4 | 0 | 4 | 0 |
| HELD(prop. R3) | P2 | 3 | 3 | 0 | 0 | 3 |
| HELD(prop. R4) | P1 | 3 | 3 | 0 | 1 | 2 |
| LEGAL(prop. R2) | P1 | 2 | 1 | 0 | 1 | 0 |
| LEGAL(prop. R3) | P2 | 1 | 0 | 0 | 0 | 0 |
| LEGAL(prop. R4) | P2 | 12 | 10 | 0 | 10 | 0 |
| UNSCHEDULED(P4) | P4 | 83 | 56 | 0 | 19 | 37 |

| Priority (all releases) | Rows | User-facing | Covered | Partly | Missing |
|---|---|---|---|---|---|
| P0 | 441 | 399 | 136 | 70 | 193 |
| P1 | 1451 | 1322 | 121 | 263 | 938 |
| P2 | 536 | 449 | 33 | 156 | 260 |
| P3 | 98 | 86 | 26 | 23 | 37 |
| P4 | 83 | 56 | 0 | 19 | 37 |

## 3. Gaps on existing artboards (controls to add)

Each line: feature id (release) — what must be drawn. R1a/R1b rows are listed first in each artboard. Only PARTLY rows appear here.

### SiteGrabber.dc.html — 52 controls to add (0 in R1a/R1b)

- B-0433 (R3, P2) — Project templates
- B-0434 (R3, P2) — Start page and protocol
- B-0435 (R3, P2) — Site login for crawling
- B-0436 (R3, P2) — Logout page exclusion
- B-0437 (R3, P2) — Named saved projects
- B-0438 (R3, P2) — Save by category or to a single folder
- B-0439 (R3, P2) — Keep relative sub-folders
- B-0440 (R3, P2) — Convert links for offline browsing
- B-0441 (R3, P1) — Overwrite existing files
- B-0442 (R3, P2) — Add checked files to the main list
- B-0444 (R3, P2) — Ignore popup windows
- B-0447 (R3, P2) — JavaScript processing while crawling
- B-0448 (R3, P2) — Page include / exclude filters
- B-0450 (R3, P2) — Search files on this site only
- B-0451 (R3, P2) — Hide duplicates found in different locations
- B-0452 (R3, P1) — Size and path filters
- B-0453 (R3, P2) — Auto-download all matches
- B-0455 (R3, P2) — Grabber item actions
- B-0456 (R3, P2) — Grabber statistics window
- B-0457 (R3, P2) — Thumbnail view for grabbed pictures
- B-0458 (R3, P2) — Grabber concurrency settings
- B-0459 (R3, P2) — Link text used as description
- B-0461 (R3, P2) — Grabber retry limit
- B-0462 (R3, P2) — Back navigation in the wizard
- B-0463 (R3, P2) — Scheduled grabber projects
- B-0465 (R3, P2) — Page requisites
- B-0466 (R3, P2) — Mirror update / timestamping
- B-0467 (R3, P2) — Pre-fetch and delete
- B-0468 (R3, P2) — Site Explorer / FTP browser
- B-0469 (R3, P2) — Integrated offline reader
- R-0002 (R3, P2) — Mirror preset (recursion + timestamping + infinite depth)
- R-0003 (R3, P2) — Convert links for offline viewing and fetch page requisites
- R-0005 (R3, P2) — Accept / reject lists by suffix, wildcard and full-URL regex
- R-0006 (R3, P2) — Spider mode: check that links exist without saving
- R-0007 (R3, P2) — Polite crawl pacing: fixed wait and random wait
- X-0023 (R3, P2) — Content catalogue with size variants
- ODM-0600 (HELD(prop. R2), P1) — Search
- ODM-0601 (HELD(prop. R2), P1) — Filter
- ODM-0602 (HELD(prop. R2), P1) — Sort
- ODM-0603 (HELD(prop. R2), P1) — Sort: Size desc
- ODM-0604 (HELD(prop. R2), P1) — Sort: Size asc
- ODM-0605 (HELD(prop. R2), P1) — Sort: Detected asc
- ODM-0606 (HELD(prop. R2), P1) — Sort: Detected desc
- ODM-0607 (HELD(prop. R2), P1) — Sort: Name desc
- ODM-0608 (HELD(prop. R2), P1) — Sort: Name asc
- ODM-0609 (HELD(prop. R2), P1) — Sort: File type
- ODM-0610 (HELD(prop. R2), P1) — Set number of threads
- ODM-0965 (HELD(prop. R2), P1) — Select tabs to grab
- ODM-0966 (HELD(prop. R2), P1) — Export all page links
- B-0460 (UNSCHEDULED(P4), P4) — Look up files in browser cache
- B-0493 (UNSCHEDULED(P4), P4) — Git / code repository capture
- B-0494 (UNSCHEDULED(P4), P4) — Proxy-based capture of other devices

### Browser.dc.html — 43 controls to add (9 in R1a/R1b)

- ADM-0375 (R1b, P0) — navigation buttons (back/forward/home/refresh)
- ADM-0376 (R1b, P0) — navigation buttons (back/forward/home/refresh)
- ADM-0377 (R1b, P0) — navigation buttons (back/forward/home/refresh)
- ADM-0378 (R1b, P0) — navigation buttons (back/forward/home/refresh)
- ADM-0400 (R1b, P0) — WebView error page
- B-0190 (R1b, P0) — Tapped links are passed to the download editor
- B-0191 (R1b, P0) — Long-press image download
- B-0195 (R1b, P0) — File upload from the browser
- B-0205 (R1b, P0) — Capture audio/video toggle
- B-0192 (R2, P1) — Configurable long-press menus
- B-0193 (R2, P1) — Floating download button over pages
- B-0199 (R2, P1) — Captured list: size and type filters
- B-0200 (R2, P1) — Captured list: duration, resolution and language filters
- B-0201 (R2, P1) — Captured list: regex name search and page title
- B-0202 (R2, P1) — Captured list: hide experimental or no-audio items
- B-0203 (R2, P1) — Captured list: multi-download and share link
- FDM-0121 (R2, P1) — First-use explanation dialog
- FDM-0126 (R2, P1) — 'Back to FDM' menu item
- FDM-0135 (R2, P1) — POST / form-submit capture for downloads
- TDM-0227 (R2, P1) — WebView update prompt
- B-0290 (R3, P2) — "Download this video" floating panel
- B-0291 (R3, P2) — Capture from the start regardless of playback position
- B-0293 (R3, P2) — Panel file-type list
- B-0294 (R3, P2) — Minimum size for the video button
- B-0295 (R3, P2) — Disable panel globally or per site
- R-0103 (R3, P2) — Download-button detection inside pages
- B-0286 (R4, P1) — social-media download button
- N-042 (R5+, P3) — real-link finder result
- ODM-0178 (HELD(prop. R2), P1) — Show download floating button at bottom right instead of showing download button in toolbar
- ODM-0296 (HELD(prop. R2), P1) — Show webpage title in captured file list
- ODM-0353 (HELD(prop. R2), P1) — Download
- ODM-0354 (HELD(prop. R2), P1) — Remove link
- ODM-0355 (HELD(prop. R2), P1) — Copy download link
- ODM-0357 (HELD(prop. R2), P1) — Show download link
- ODM-0358 (HELD(prop. R2), P1) — Search by image
- ODM-0359 (HELD(prop. R2), P1) — Search by image in background
- ODM-0382 (HELD(prop. R2), P1) — Download count
- ODM-0971 (HELD(prop. R2), P1) — Show video links which don't have audio
- ODM-0974 (HELD(prop. R2), P1) — Click here to view captured AES-128 decryption keys
- ODM-0978 (HELD(prop. R2), P1) — Disable custom sniffing
- ODM-0980 (HELD(prop. R2), P1) — Content type/Mime type
- ODM-1148 (HELD(prop. R2), P1) — Hand button to reach the top of the screen
- B-0296 (UNSCHEDULED(P4), P4) — Legacy player panels and FLV saving

### AddExpert.dc.html — 38 controls to add (8 in R1a/R1b)

- A-0511 (R1a, P0) — add to queue (don't start)
- ADM-0113 (R1a, P0) — Editor (add / edit download): Cataloging
- B-0098 (R1a, P0) — Open page URL from editor
- B-0497 (R1a, P0) — SHA-1 option
- C-0132 (R1a, P0) — Per-download flags and after-finishing action
- C-0133 (R1a, P0) — Remember these settings / Remember this folder
- C-0134 (R1a, P0) — Refresh button in Editor
- C-0135 (R1a, P0) — Link badges and name auto-complete
- A-0010 (R2, P1) — Sequential (in-order) download for preview
- A-0036 (R2, P1) — Dry run (existence check only)
- A-0072 (R2, P1) — Per-download retry flag
- A-0284 (R2, P1) — Per-download credentials
- B-0082 (R2, P1) — Username / password per download
- B-0086 (R2, P1) — Per-download auto-extract flag
- B-0090 (R2, P1) — Queue picker on add
- B-0091 (R2, P1) — Remember last queue + long-press Add
- B-0097 (R2, P1) — Name and extension split fields
- B-0100 (R2, P1) — Resolve step with file list
- B-0101 (R2, P1) — Direct download (skip resolving)
- C-0104 (R2, P1) — Login and password fields
- C-0106 (R2, P1) — Name / extension split, preview and page URL
- C-0107 (R2, P1) — URL history in add dialog
- C-0109 (R2, P1) — Disable Add button until file info loads
- C-0111 (R2, P1) — Fetch file name button
- FDM-0155 (R2, P1) — Hash algorithms: MD5 / SHA-1 / SHA-256 / SHA-512
- B-0099 (R3, P2) — Start downloading while the dialog is shown
- B-0103 (R3, P2) — Add-links dialog package fields
- B-0104 (R3, P2) — Download-folder and package-name history
- B-0108 (R3, P2) — Archive content preview before download
- B-0109 (R3, P2) — Partial ZIP download
- C-0108 (R3, P2) — Start transfer while dialog is open
- R-0011 (R3, P2) — Start download at an arbitrary byte offset
- R-0013 (R3, P2) — Form-based (POST) download with custom method and body
- R-0022 (R3, P2) — Arbitrary byte-range fetch forms
- R-0033 (R3, P2) — Per-task HTTP version forcing with or without fallback
- N-040 (R5+, P3) — find mirrors
- ODM-0903 (HELD(prop. R2), P1) — Enter both the video link and the audio link
- B-0358 (LEGAL(prop. R2), P1) — HLS key and IV supplied by the user

### Main.dc.html — 35 controls to add (6 in R1a/R1b)

- C-0018 (R1a, P0) — row marker
- C-0041 (R1a, P0) — Search in download list
- C-0073 (R1a, P0) — overflow menu
- C-0119 (R1a, P0) — single-list option
- C-0120 (R1a, P0) — Empty-list placeholder
- C-0122 (R1a, P0) — row marker
- C-0004 (R2, P1) — "Started" tab
- C-0006 (R2, P1) — Status tabs for the queue screen
- C-0009 (R2, P1) — Queues shown on home next to categories
- C-0012 (R2, P1) — Media thumbnails in the list
- FDM-0018 (R2, P1) — Long-operation states
- TDM-0151 (R2, P1) — Navigation drawer
- TDM-0183 (R2, P1) — File-type icon set
- TTL-0049 (R2, P1) — Display download speed first
- C-0008 (R3, P2) — Category tree with status folders
- ODM-0446 (HELD(prop. R2), P1) — search field / results
- ODM-0812 (HELD(prop. R2), P1) — Storage: %s free
- ODM-0818 (HELD(prop. R2), P1) — T:%s F:%s D:%s Q:%s P:%s E:%s
- ODM-0825 (HELD(prop. R2), P1) — Pausing
- ODM-0830 (HELD(prop. R2), P1) — Allocating space
- ODM-0831 (HELD(prop. R2), P1) — Creating file
- ODM-0832 (HELD(prop. R2), P1) — Canceling
- ODM-0833 (HELD(prop. R2), P1) — Fetching file details
- ODM-0834 (HELD(prop. R2), P1) — Fetching parts list
- ODM-0835 (HELD(prop. R2), P1) — Merging files (%.1f%%)
- ODM-0836 (HELD(prop. R2), P1) — Merging video file
- ODM-0837 (HELD(prop. R2), P1) — Converting file (%.1f%%)
- ODM-0838 (HELD(prop. R2), P1) — Decrypting files (%.1f%%)
- ODM-0839 (HELD(prop. R2), P1) — Decompressing file (%.1f%%)
- ODM-0840 (HELD(prop. R2), P1) — Deleting temp files (%.1f%%)
- ODM-0841 (HELD(prop. R2), P1) — Moving file (%.1f%%)
- ODM-0844 (HELD(prop. R2), P1) — Downloading metadata
- ODM-0845 (HELD(prop. R2), P1) — Connecting to peers
- ODM-0846 (HELD(prop. R2), P1) — Seeding
- ODM-0847 (HELD(prop. R2), P1) — No peers connected

### Accounts.dc.html — 34 controls to add (0 in R1a/R1b)

- R-0048 (R2, P1) — OAuth / device-code sign-in flow
- R-0050 (R2, P1) — OAuth / device-code sign-in flow
- A-0209 (R3, P2) — Amazon S3 and S3-compatible stores
- A-0210 (R3, P2) — Azure Blob Storage
- A-0211 (R3, P2) — Google Cloud Storage
- A-0212 (R3, P2) — rclone as universal backend
- A-0218 (R3, P2) — Email attachments (IMAP/POP3)
- B-0703 (R3, P2) — Account temp-disable timeouts
- B-0706 (R3, P2) — Download password for protected hoster files
- A-0193 (R4, P2) — NNTP binary download
- A-0413 (R4, P2) — Google Workspace document export
- A-0414 (R4, P2) — Drive public links, abuse flag and quota handling
- A-0415 (R4, P2) — OneDrive / SharePoint download
- A-0416 (R4, P1) — Dropbox download
- A-0417 (R4, P1) — MEGA public file and folder links
- A-0418 (R4, P1) — MEGA account, cloud drive and transfer quota
- A-0419 (R4, P2) — MediaFire links
- A-0420 (R4, P2) — pCloud
- A-0421 (R4, P2) — Telegram file downloads
- A-0423 (R4, P2) — OAuth client patterns
- A-0444 (R4, P2) — Account usage rules
- A-0447 (R4, P2) — Only-premium mode
- R-0058 (R4, P2) — Server-side copy / move inside one cloud remote
- R-0059 (R4, P2) — Cloud-to-cloud transfer relayed through the device as a stream
- ODM-0516 (HELD(prop. R2), P1) — Create ... account
- A-0429 (LEGAL(prop. R4), P2) — Real-Debrid: cloud torrents
- A-0430 (LEGAL(prop. R4), P2) — Debrid streaming / transcode links
- A-0432 (LEGAL(prop. R4), P2) — Device-friendly debrid authentication
- A-0433 (LEGAL(prop. R4), P2) — New-location login verification
- A-0434 (LEGAL(prop. R4), P2) — Premiumize: transfers and direct download
- A-0435 (LEGAL(prop. R4), P2) — Cache check (instant availability)
- A-0436 (LEGAL(prop. R4), P2) — TorBox: torrents, Usenet and web downloads
- A-0437 (LEGAL(prop. R4), P2) — Push finished downloads to other clouds
- A-0438 (LEGAL(prop. R4), P2) — Supported-host detection

### MediaChoice.dc.html — 28 controls to add (0 in R1a/R1b)

- B-0025 (R2, P1) — media found on shared page
- B-0373 (R2, P1) — Download sections / clip by time or chapter
- B-0427 (R2, P1) — DRM play-request handling option
- B-0372 (R3, P2) — Partial range of a stream
- B-0288 (R4, P1) — multi-item (carousel) picker
- B-0298 (R4, P2) — Format selection expressions
- B-0299 (R4, P1) — Format sorting string
- B-0300 (R4, P1) — Quality / codec / container presets
- B-0302 (R4, P2) — Check formats before download
- B-0303 (R4, P1) — Multiple audio / video streams in one file
- B-0304 (R4, P1) — Merge output container choice
- B-0305 (R4, P2) — Prefer free formats
- B-0308 (R4, P1) — Dubbed audio / preferred language
- B-0309 (R4, P1) — Format filters in the picker
- B-0310 (R4, P1) — Audio / video / command tabs with remembered type
- B-0311 (R4, P1) — Hide unsupported streams
- B-0312 (R4, P2) — HDR / Dolby Vision / VVC awareness
- B-0313 (R4, P2) — 4K / 8K and AV1 recognition
- B-0349 (R4, P1) — Subtitle capture in the sniffer
- B-0350 (R4, P1) — Subtitle download with language list
- B-0351 (R4, P1) — Embed subtitles
- B-0352 (R4, P2) — Burn-in subtitles
- B-0353 (R4, P1) — Subtitle format conversion
- B-0354 (R4, P2) — External subtitle search
- B-0371 (R4, P2) — Multi-audio and multi-subtitle muxing
- ODM-1193 (HELD(prop. R2), P1) — DRM video playback choices
- ODM-0131 (HELD(prop. R4), P1) — Download subtitles inside Videos folder
- B-0430 (UNSCHEDULED(P4), P4) — Licensed offline DRM playback

### Plugins.dc.html — 28 controls to add (0 in R1a/R1b)

- A-0071 (R4, P2) — Plugin retry count
- A-0441 (R4, P1) — Source extensions / add-ons for sites
- A-0445 (R4, P2) — Per-plugin settings
- B-0660 (R4, P2) — Event Scripter (JavaScript)
- B-0661 (R4, P2) — Script triggers: download and package events
- B-0662 (R4, P2) — Script triggers: extraction, crawler, reconnect, captcha, timer, API
- B-0663 (R4, P2) — Custom-button script triggers
- B-0665 (R4, P1) — Post-download scripts
- B-0666 (R4, P1) — Webhooks
- B-0668 (R4, P1) — JavaScript extension system
- B-0669 (R4, P1) — In-app extension store
- B-0670 (R4, P1) — Extension developer mode
- B-0672 (R4, P1) — Feature Packs
- B-0673 (R4, P2) — Site add-ons
- B-0674 (R4, P2) — Built-in extension modules
- B-0690 (R4, P2) — Silent plugin updates
- B-0691 (R4, P2) — Plugin blacklist
- B-0697 (R4, P2) — Capture rules and guides for file-hosting sites
- X-0002 (R4, P2) — Info Bar extension
- X-0004 (R4, P2) — Translator extension
- X-0011 (R4, P2) — Plugin update manager addon
- A-0406 (UNSCHEDULED(P4), P4) — Plugin architecture
- A-0440 (UNSCHEDULED(P4), P4) — Hoster and decrypter plugin ecosystem
- B-0664 (UNSCHEDULED(P4), P4) — Command hooks on download events
- B-0667 (UNSCHEDULED(P4), P4) — Exec hooks in extractor tools
- B-0675 (UNSCHEDULED(P4), P4) — Addon / plugin frameworks in server-type managers
- N-113 (UNSCHEDULED(P4), P4) — reachability packs
- X-0003 (UNSCHEDULED(P4), P4) — Chat extension

### SiteProfiles.dc.html — 27 controls to add (1 in R1a/R1b)

- A-0391 (R1b, P0) — torrent-specific profile fields
- A-0163 (R2, P1) — FTP login / anonymous defaults
- A-0277 (R2, P1) — Load / save cookie files
- A-0278 (R2, P1) — Cookie import via external-browser login
- A-0280 (R2, P1) — Per-site cookie generation via WebView login
- A-0286 (R2, P1) — Basic auth without password
- A-0287 (R2, P1) — Global HTTP user/password and URI credentials
- A-0288 (R2, P1) — netrc credentials file
- A-0147 (R3, P2) — One-time-link site rules
- A-0167 (R3, P1) — SSH host-key pinning
- A-0168 (R3, P2) — SFTP authentication methods
- A-0279 (R3, P2) — Cookie login with pasted browser export
- A-0325 (R3, P2) — Cookies for tracker / site downloads
- B-0398 (R3, P2) — Username / password, 2FA and netrc
- B-0399 (R3, P2) — OAuth login to sites
- B-0400 (R3, P2) — Video password
- R-0029 (R3, P2) — Bearer token as a first-class credential (per host or per task)
- R-0036 (R3, P2) — API call recipe that returns the real download URL
- R-0040 (R3, P2) — Per-site sequential command queue with at / repeat scheduling
- R-0051 (R3, P2) — Per-source API key / access-token store
- B-0402 (R4, P1) — Cookie injection into the native extractor
- N-038 (R5, P3) — remembered fixes per host
- ODM-0595 (HELD(prop. R2), P1) — Export data
- ODM-0596 (HELD(prop. R2), P1) — Import data
- ODM-0597 (HELD(prop. R2), P1) — Delete all
- A-0276 (UNSCHEDULED(P4), P4) — Cookies handed over by browser extension
- B-0401 (UNSCHEDULED(P4), P4) — TV-provider (Adobe Pass) login

### Scheduler.dc.html — 25 controls to add (3 in R1a/R1b)

- ADM-0303 (R1a, P0) — Settings > Scheduler: Close program — after stopping
- B-0595 (R1a, P0) — One-time or recurring schedule
- B-0623 (R1a, P0) — Unmetered-only / metered interrupt
- A-0128 (R2, P1) — speed / quota limit inside schedule
- B-0600 (R2, P1) — Disable auto scheduling
- B-0603 (R2, P1) — Wake device for a scheduled queue
- B-0606 (R2, P1) — Scheduled actions: start, stop, pause, unpause
- B-0613 (R2, P1) — Automatic stop when the queue is empty
- A-0121 (R3, P2) — speed / quota limit inside schedule
- B-0601 (R3, P2) — Periodic synchronisation runs
- B-0605 (R3, P2) — Scheduler rule types
- B-0607 (R3, P2) — Scheduled actions: speed, chunks, connections, stop mark
- B-0610 (R3, P2) — Global scheduler with queue insertion
- B-0611 (R3, P2) — Start mode per download
- B-0629 (R3, P2) — Device-idle requirement
- N-104 (R5+, P3) — cool and charging heavy-work window
- ODM-0135 (HELD(prop. R2), P1) — Add newly added links to scheduled files list
- ODM-0951 (HELD(prop. R2), P1) — Scheduler speed limit (speedLimit)
- ODM-0952 (HELD(prop. R2), P1) — Disable notifications
- ODM-0953 (HELD(prop. R2), P1) — Enable vibration
- ODM-0954 (HELD(prop. R2), P1) — Enable sound
- ODM-0955 (HELD(prop. R2), P1) — Select ringtone
- ODM-0956 (HELD(prop. R2), P1) — Recurrence picker (recurrencepicker)
- B-0608 (UNSCHEDULED(P4), P4) — Scheduled actions: accounts, reconnect, captcha service, restart
- B-0615 (UNSCHEDULED(P4), P4) — Scheduled launch of programs or shutdown

### AddSheet.dc.html — 24 controls to add (5 in R1a/R1b)

- B-0088 (R1a, P0) — Resume-unsupported warning
- B-0093 (R1a, P0) — Category picker and recent folders
- C-0102 (R1a, P0) — Free-space display in editor
- C-0103 (R1a, P0) — Insert links from clipboard button
- C-0131 (R1a, P0) — Per-download category
- A-0527 (R2, P1) — queue picker
- A-0530 (R2, P1) — queue picker
- B-0153 (R2, P1) — Add a download by scanning a QR code
- C-0263 (R3, P2) — new category from add sheet
- N-019 (R5, P3) — Deadline planner
- N-046 (R5+, P3) — Universal identifier box
- N-091 (R5+, P3) — voice entry / spoken status
- ODM-0025 (HELD(prop. R2), P1) — Show action dialog when any of these conditions are met
- ODM-0026 (HELD(prop. R2), P1) — Autostart download
- ODM-0181 (HELD(prop. R2), P1) — Skip download editor when row is clicked in Captured file list inside the Browser
- ODM-0182 (HELD(prop. R2), P1) — Skip download editor when ... option is clicked in Captured file list inside the Browser
- ODM-0185 (HELD(prop. R2), P1) — Skip download editor when website initiates a download
- ODM-0849 (HELD(prop. R2), P1) — Stream link (linkStream)
- ODM-0851 (HELD(prop. R2), P1) — Open in browser (open_browser)
- ODM-0863 (HELD(prop. R2), P1) — If possible use webpage title as file name while saving webpages
- ODM-0890 (HELD(prop. R2), P1) — A possible download link for the requested link is found. It may not be correct though
- ODM-0893 (HELD(prop. R2), P1) — Use link text as file name
- ODM-0895 (HELD(prop. R2), P1) — Keep folder structure while downloading
- N-032 (UNSCHEDULED(P4), P4) — Nearby library check before spending data

### SettingsExpert.dc.html — 24 controls to add (3 in R1a/R1b)

- A-0006 (R1a, P0) — minimum segment size
- A-0514 (R1a, P0) — Separate concurrency cap on mobile data
- B-0067 (R1a, P0) — skip editor / quick auto-add
- A-0017 (R2, P1) — Turbo mode
- A-0052 (R2, P1) — always-resume / max resume failures
- A-0066 (R2, P1) — Unlimited retries with custom delay
- A-0067 (R2, P1) — Always retry (even unrecoverable errors)
- A-0068 (R2, P1) — Retry wait with HTTP 503 retry
- A-0069 (R2, P1) — Max file-not-found count
- A-0077 (R2, P1) — I/O (socket) timeout
- A-0079 (R2, P1) — Stop after N seconds / download time limit
- A-0515 (R2, P1) — Independent limits for tasks, stream connections and BT peers
- A-0516 (R2, P1) — Auto-increase parallel downloads on low speed
- A-0517 (R2, P1) — Auto-tune concurrency from bandwidth
- A-0519 (R2, P1) — Limit the queue to one download at a time
- A-0520 (R2, P1) — Random delay between downloads
- A-0521 (R2, P1) — Pause slow downloads so others go first
- R-0009 (R2, P1) — Retry classification switches (connection refused, chosen HTTP codes, host errors) with linear back-off cap
- A-0020 (R3, P2) — Acceleration modes (normal to extreme)
- A-0029 (R3, P2) — Connection type / line speed setting
- A-0038 (R3, P2) — Pre-download while the dialog is open (toggle)
- A-0070 (R3, P2) — Per-error-class retry wait times
- A-0122 (R3, P2) — Automatic slow-down when other apps use the network
- R-0010 (R3, P2) — separate DNS / read timeouts

### QueueManager.dc.html — 17 controls to add (0 in R1a/R1b)

- A-0525 (R2, P1) — Periodic queue runs
- A-0540 (R2, P1) — Start Now / Start Queue / Stop Queue controls
- A-0541 (R2, P1) — Clear all queue items
- A-0545 (R2, P1) — Queue position on add
- A-0547 (R2, P1) — Per-download priority
- A-0551 (R2, P1) — Pause the real download after metadata
- R-0046 (R2, P1) — Priority classes with pre-emption and time-sharing inside a class
- A-0523 (R3, P2) — Main (one-time) download queue
- A-0524 (R3, P2) — Synchronization queue
- A-0526 (R3, P2) — Queues by category
- A-0531 (R3, P2) — Packages / groups as queue units
- A-0533 (R3, P2) — Per-queue speed limit
- A-0535 (R3, P2) — Retry limit per file in a queue
- A-0538 (R3, P2) — Queue auto-advance
- A-0539 (R3, P2) — Start queues on app launch
- A-0542 (R3, P2) — One-file-per-site queue recipe
- A-0548 (R3, P2) — Stop mark / stop after current download

### RemoteControl.dc.html — 17 controls to add (0 in R1a/R1b)

- A-0478 (R3, P1) — JSON-RPC / XML-RPC / WebSocket server
- A-0479 (R3, P1) — RPC authentication and TLS
- A-0480 (R3, P1) — RPC CORS and request-size limits
- A-0481 (R3, P1) — RPC method set and notifications
- A-0483 (R3, P1) — aria2-compatible RPC served by the app
- A-0485 (R3, P1) — MCP endpoint for AI agents
- A-0488 (R3, P1) — Compatibility with existing remotes
- A-0491 (R3, P2) — Local deprecated API port
- FDM-0272 (R3, P1) — Pair by scanning a QR code
- FDM-0273 (R3, P1) — Automatically connect at start-up
- FDM-0276 (R3, P1) — Local-only actions hidden during a remote session
- TTL-0056 (R3, P1) — UPnP for web interface port
- A-0501 (R4, P2) — cloud relay option
- N-068 (R5+, P3) — Household web page with no install
- N-070 (R5+, P3) — Old-phone download box mode
- N-095 (R5+, P3) — Budget-scoped access tokens
- A-0492 (UNSCHEDULED(P4), P4) — Remote control by chat (IRC / XMPP)

### BatchAdd.dc.html — 13 controls to add (1 in R1a/R1b)

- B-0111 (R1a, P0) — Letter ranges in batch patterns
- B-0112 (R2, P1) — BigNumber support in batch patterns
- B-0113 (R2, P1) — Pattern preview and list-size cap
- B-0115 (R2, P1) — Batch as one group or one download per link
- FDM-0097 (R2, P1) — Selection cap of 100 links per batch
- FDM-0098 (R2, P1) — 'Load more' lazy retrieval of further links
- FDM-0099 (R2, P1) — Skipped-links summary
- B-0116 (R3, P2) — OneClick! reuse of last selection settings
- N-043 (R5+, P3) — harvester gap detection
- ODM-0907 (HELD(prop. R2), P1) — No wildcard(*) character in download link
- ODM-0910 (HELD(prop. R2), P1) — Skip server connection
- ODM-0911 (HELD(prop. R2), P1) — Shared per-download options in batch dialog
- A-0449 (LEGAL(prop. R4), P2) — container files

### Notifications.dc.html — 13 controls to add (5 in R1a/R1b)

- A-0046 (R1a, P0) — Pause / resume / restart
- C-0138 (R1a, P0) — Shutdown / exit action in notification
- C-0193 (R1a, P0) — Statistics shown in service notification
- C-0194 (R1a, P0) — Show command names
- R-0110 (R1a, P0) — User-initiated data transfer job: stop reasons, user Stop and estimated-bytes updates
- C-0157 (R2, P1) — Network-wait and retry-wait shown in notification
- C-0158 (R2, P1) — Open or share from completion notification
- C-0159 (R2, P1) — Promoted ongoing (Live Update) notification
- FDM-0147 (R2, P1) — 'Ready to play' notification
- FDM-0238 (R2, P1) — Notification action 'SNAIL MODE' / 'DISABLE SNAIL MODE'
- FDM-0241 (R2, P1) — 'Actions required' notice
- N-012 (R5+, P3) — relocate-to-other-storage action
- ODM-0993 (HELD(prop. R2), P1) — Download finished before your file changes were applied

### TorrentDetails.dc.html — 13 controls to add (7 in R1a/R1b)

- A-0306 (R1b, P0) — Mainline DHT (BEP 5)
- A-0310 (R1b, P0) — Local Peer Discovery (LSD)
- ADM-0144 (R1b, P0) — Properties window: Availability
- ADM-0150 (R1b, P0) — Properties window: Piece size
- ADM-0160 (R1b, P0) — Properties window: Creation time
- ADM-0165 (R1b, P0) — Properties window: Comment
- ADM-0166 (R1b, P0) — Properties window: Created in app
- A-0309 (R2, P1) — Peer Exchange (PEX) toggle
- A-0315 (R2, P1) — Edit trackers per torrent
- FDM-0080 (R2, P1) — Availability and Last seen complete
- A-0323 (R3, P2) — Tracker status filter
- A-0394 (R3, P2) — GeoIP flags / hostnames
- ODM-0987 (HELD(prop. R2), P1) — Files

### Vault.dc.html — 13 controls to add (0 in R1a/R1b)

- B-0235 (R2, P1) — Password autofill, save prompts, multiple accounts and notes
- B-0236 (R2, P1) — Password import / export
- C-0378 (R2, P1) — Password generator
- ODM-0688 (HELD(prop. R2), P1) — Search
- ODM-0689 (HELD(prop. R2), P1) — Settings
- ODM-0690 (HELD(prop. R2), P1) — Delete
- ODM-0691 (HELD(prop. R2), P1) — Import
- ODM-0692 (HELD(prop. R2), P1) — Export
- ODM-1075 (HELD(prop. R2), P1) — Lock when Password Manager is paused
- ODM-0695 (HELD(prop. R3), P1) — Update
- ODM-0696 (HELD(prop. R3), P1) — Delete
- ODM-0697 (HELD(prop. R3), P1) — Delete all
- ODM-0880 (HELD(prop. R3), P1) — Use the password for all subdomains (Note: use this option carefully since it'll pass the credential to all...

### FilterSort.dc.html — 12 controls to add (2 in R1a/R1b)

- C-0028 (R1a, P0) — Apply sorting to queue order
- C-0036 (R1a, P0) — Filter by date added
- C-0027 (R2, P1) — Sort by progress, speed, remaining time, status
- C-0029 (R2, P1) — Natural (alphanumeric) name sort
- C-0040 (R2, P1) — History filters by site, type, status
- FDM-0004 (R2, P1) — missing-files filter
- C-0037 (R3, P2) — Filter by file extension
- C-0038 (R3, P2) — Combined custom filters
- ODM-0449 (HELD(prop. R2), P1) — ascending/descending toggle
- ODM-0785 (HELD(prop. R2), P1) — All files
- ODM-0791 (HELD(prop. R2), P1) — Photos
- ODM-0804 (HELD(prop. R2), P1) — Scheduled downloads

### Settings.dc.html — 12 controls to add (6 in R1a/R1b)

- A-0222 (R1a, P0) — Wi-Fi-only downloading
- A-0223 (R1a, P0) — Wait for Wi-Fi above a file size
- A-0226 (R1a, P0) — Unmetered-only global rule
- C-0238 (R1a, P0) — Bidi-safe text and numeral choice
- C-0247 (R1a, P0) — folder picker setting
- C-0345 (R1a, P0) — Backup and restore of downloads and settings
- A-0127 (R2, P1) — Daily download / data-usage limit
- A-0231 (R2, P1) — Large-file alert on mobile data
- B-0631 (R2, P1) — Large-file threshold alert
- C-0348 (R2, P1) — Password-protected backup
- ODM-0001 (HELD(prop. R2), P1) — General Settings
- ODM-0168 (HELD(prop. R2), P1) — display options

### ListExpert.dc.html — 11 controls to add (5 in R1a/R1b)

- A-0544 (R1a, P0) — Move to top / bottom
- C-0054 (R1a, P0) — Delete all / Remove all
- C-0058 (R1a, P0) — Multi-link editor: Start all / Change all
- C-0060 (R1a, P0) — clear finished action
- C-0125 (R1a, P0) — Move up / down / to top / to bottom
- A-0073 (R2, P1) — retry all failed
- C-0051 (R2, P1) — Total size of selection
- C-0056 (R2, P1) — Batch share
- FDM-0010 (R2, P1) — select menu (all / completed / stopped)
- TDM-0163 (R2, P1) — Enqueue / Reset (all or selected)
- C-0057 (R3, P2) — Batch change folder

### Details.dc.html — 9 controls to add (1 in R1a/R1b)

- C-0047 (R1a, P0) — tree view content
- C-0412 (R2, P1) — statistics tab
- FDM-0078 (R2, P1) — Converted tab
- C-0115 (R3, P2) — Per-task speed chart
- C-0116 (R3, P2) — Per-download progress window
- C-0117 (R3, P2) — Progress window tab chooser
- C-0118 (R3, P2) — Progress window start view
- N-061 (R5, P3) — Provenance record for every file
- N-065 (R5+, P3) — privacy receipt

### Tablet.dc.html — 8 controls to add (2 in R1a/R1b)

- C-0242 (R1a, P0) — Multi-window support
- C-0246 (R1a, P0) — Permanent side menu on tablets
- C-0464 (R2, P1) — Chrome OS support
- C-0089 (R3, P2) — drag file out
- C-0243 (R3, P2) — Foldable posture support
- R-0111 (R3, P2) — Samsung DeX readiness: resizable windows, runtime configuration changes, no touchscreen requirement
- R-0114 (R3, P2) — Multi-instance windows and launching a window on a chosen display
- R-0116 (R3, P2) — Mouse and trackpad support: right-click context menus, hover feedback, pointer icons, wheel scrolling

### Data.dc.html — 6 controls to add (0 in R1a/R1b)

- C-0407 (R2, P1) — Statistics on past downloads
- C-0413 (R2, P1) — Global transfer statistics and charts
- N-014 (R5, P3) — Spend history by file, site and day
- N-109 (R5, P3) — operator tariff pack picker
- N-017 (R5+, P3) — paste operator message
- N-034 (R5+, P3) — cost label per network

### Help.dc.html — 5 controls to add (0 in R1a/R1b)

- C-0362 (R2, P1) — Tell a Friend
- ODM-0484 (HELD(prop. R2), P1) — Help
- ODM-0486 (HELD(prop. R2), P1) — Watch Tutorial
- ODM-0487 (HELD(prop. R2), P1) — Scheduler not working
- ODM-0488 (HELD(prop. R2), P1) — Fix background downloading issue

### WidgetTiles.dc.html — 5 controls to add (3 in R1a/R1b)

- C-0174 (R1a, P0) — Separate launcher icon for the built-in browser
- C-0199 (R1a, P0) — Widget configuration
- C-0200 (R1a, P0) — Configurable tile actions
- C-0172 (R2, P1) — Up to four configurable tiles
- ODM-1258 (HELD(prop. R2), P1) — Toggle Smart download

### ErrorExplainer.dc.html — 3 controls to add (1 in R1a/R1b)

- A-0091 (R1a, P0) — FAT32 4 GB limit explanation
- C-0418 (R2, P1) — Diagnostics switch with log sharing
- C-0426 (R2, P1) — Diagnostic ZIP export

### More.dc.html — 3 controls to add (1 in R1a/R1b)

- C-0130 (R1a, P0) — tools section
- ODM-0457 (HELD(prop. R2), P1) — Action
- ODM-0465 (HELD(prop. R2), P1) — Other stuffs

### Updates.dc.html — 3 controls to add (1 in R1a/R1b)

- ADM-0492 (R1a, P0) — About, help and purchase: https://advancedapp.kz/faq_en.htm — https://adm.dimonvideo.ru/data
- C-0474 (R2, P1) — Update channels
- N-110 (R5+, P3) — update source channels

### OfflineShare.dc.html — 2 controls to add (0 in R1a/R1b)

- N-072 (R5+, P3) — Friend relay with pairing by QR
- N-112 (R5+, P3) — Neighbourhood mirror mode

### Onboarding.dc.html — 2 controls to add (0 in R1a/R1b)

- FLD-0054 (R2, P1) — First-run Wi-Fi-only choice
- N-094 (R5+, P3) — practice mode

### Readiness.dc.html — 2 controls to add (0 in R1a/R1b)

- TDM-0025 (R2, P1) — Background Mobile Data status and shortcut
- C-0472 (UNSCHEDULED(P4), P4) — Firewall / security-software guide

### TorrentAdd.dc.html — 2 controls to add (0 in R1a/R1b)

- A-0359 (R2, P1) — SD/SAF location
- ODM-0983 (HELD(prop. R2), P1) — Search file names

### FamilyProfiles.dc.html — 1 controls to add (0 in R1a/R1b)

- N-069 (R5+, P3) — shared queue with fair shares

### Overlay.dc.html — 1 controls to add (0 in R1a/R1b)

- C-0178 (R3, P2) — drop target

## 4. New artboards needed

Every MISSING row names one of these. Counts are user-facing feature rows that the artboard must show. The Scheduler settings group in expert mode is not listed as new: its controls go on the existing `Scheduler.dc.html` (section 3).

| New artboard | Features | R1a | R1b | R2 | R3 | R4 | R5/R5+ | Held/legal/P4 |
|---|---|---|---|---|---|---|---|---|
| Settings › Browser (expert) | 120 | 0 | 14 | 20 | 0 | 0 | 0 | 86 |
| Browser › Ad-block and filters manager | 83 | 0 | 4 | 6 | 1 | 0 | 0 | 72 |
| Settings › Interface (expert) | 77 | 11 | 0 | 28 | 14 | 0 | 3 | 21 |
| Settings › Torrent (expert) | 72 | 0 | 18 | 23 | 16 | 0 | 1 | 14 |
| Settings › Interface › Theme editor | 59 | 6 | 0 | 6 | 2 | 0 | 0 | 45 |
| Settings › Network (expert) | 58 | 6 | 0 | 35 | 6 | 3 | 0 | 8 |
| Settings › Advanced (expert) | 56 | 15 | 0 | 26 | 8 | 1 | 2 | 4 |
| Browser › Page resources | 54 | 0 | 0 | 2 | 0 | 0 | 0 | 52 |
| Settings › Storage (expert) | 52 | 4 | 0 | 32 | 9 | 0 | 0 | 7 |
| Download details › Overview (properties) | 51 | 26 | 0 | 3 | 9 | 0 | 2 | 11 |
| Media player / viewer | 50 | 0 | 0 | 15 | 2 | 0 | 0 | 33 |
| Settings › Notifications (expert, incl. sounds, overlay, widget) | 49 | 14 | 4 | 12 | 4 | 0 | 0 | 15 |
| Settings › Media and post-processing (expert) | 40 | 0 | 0 | 11 | 12 | 15 | 0 | 2 |
| Browser › Userscripts manager | 38 | 0 | 0 | 1 | 1 | 0 | 0 | 36 |
| Browser › Bookmarks and history | 35 | 0 | 4 | 4 | 0 | 0 | 0 | 27 |
| Settings › Automation (after-completion, rules, scripts) | 32 | 6 | 1 | 2 | 15 | 0 | 1 | 7 |
| Browser › Reader, saved pages and text viewer | 29 | 0 | 0 | 2 | 6 | 2 | 0 | 19 |
| Browser › Overflow menu | 28 | 0 | 4 | 7 | 0 | 0 | 0 | 17 |
| Link grabber (download all links on page) | 26 | 0 | 0 | 13 | 13 | 0 | 0 | 0 |
| Row actions sheet (long-press menu) | 26 | 10 | 0 | 7 | 3 | 0 | 0 | 6 |
| Settings › Backup and restore | 25 | 3 | 0 | 7 | 2 | 1 | 1 | 11 |
| Repository browser (models, datasets, releases, DOI) | 21 | 0 | 0 | 0 | 4 | 16 | 1 | 0 |
| Quick options sheet (speed limiter, modes) | 20 | 7 | 1 | 5 | 5 | 0 | 1 | 1 |
| Subscriptions and feeds (RSS, channels, podcasts) | 19 | 0 | 0 | 4 | 6 | 7 | 1 | 1 |
| Browser › Site permissions | 17 | 0 | 0 | 3 | 0 | 0 | 0 | 14 |
| Browser › Tab switcher | 17 | 0 | 3 | 8 | 0 | 0 | 0 | 6 |
| Archive extraction (password, progress) | 16 | 0 | 0 | 0 | 15 | 0 | 1 | 0 |
| Desktop / companion browser integration settings | 16 | 0 | 0 | 1 | 6 | 1 | 0 | 8 |
| Duplicate / file-exists dialog | 16 | 5 | 0 | 5 | 2 | 0 | 1 | 3 |
| Remote servers (control other clients) | 16 | 0 | 0 | 0 | 16 | 0 | 0 | 0 |
| Folder picker | 15 | 5 | 0 | 1 | 0 | 0 | 0 | 9 |
| Import / export links | 15 | 2 | 0 | 1 | 7 | 0 | 0 | 5 |
| Categories manager | 14 | 5 | 0 | 6 | 2 | 0 | 1 | 0 |
| Playlist / channel picker | 14 | 0 | 0 | 0 | 0 | 13 | 0 | 1 |
| Torrent details › Files tab | 14 | 0 | 1 | 6 | 0 | 0 | 0 | 7 |
| Convert / post-process dialog | 12 | 0 | 0 | 4 | 5 | 1 | 0 | 2 |
| Site-specific capture (gallery, comics, social) | 11 | 0 | 0 | 0 | 4 | 7 | 0 | 0 |
| Storage manager (temp files, cleanup, recycle bin) | 11 | 0 | 0 | 2 | 1 | 0 | 8 | 0 |
| Log viewer and diagnostics export | 9 | 1 | 0 | 5 | 2 | 1 | 0 | 0 |
| Settings › Data (expert: quotas and limits) | 9 | 1 | 0 | 2 | 3 | 0 | 0 | 3 |
| Transfer to another device (hand-off, LAN send) | 9 | 0 | 0 | 0 | 6 | 0 | 2 | 1 |
| Completion dialog / snackbar | 8 | 1 | 0 | 5 | 2 | 0 | 0 | 0 |
| Delete confirmation dialog | 8 | 2 | 0 | 5 | 0 | 0 | 0 | 1 |
| Live stream recording sheet | 8 | 0 | 0 | 3 | 3 | 0 | 0 | 2 |
| Remote folder browser (open directory, FTP, SMB, cloud) | 8 | 0 | 0 | 0 | 4 | 1 | 1 | 2 |
| Captcha / hoster prompt | 7 | 0 | 0 | 0 | 7 | 0 | 0 | 0 |
| Edit download (existing item) | 7 | 2 | 0 | 3 | 0 | 0 | 0 | 2 |
| Browser › Start page | 6 | 0 | 1 | 3 | 0 | 0 | 0 | 2 |
| Settings › Privacy | 6 | 0 | 0 | 4 | 1 | 0 | 0 | 1 |
| Intercept / open-with card (download over other apps) | 5 | 0 | 0 | 5 | 0 | 0 | 0 | 0 |
| Rename / move dialog | 5 | 2 | 0 | 1 | 0 | 0 | 0 | 2 |
| Statistics detail and history | 5 | 0 | 0 | 4 | 0 | 0 | 1 | 0 |
| Link checker results | 4 | 0 | 0 | 0 | 4 | 0 | 0 | 0 |
| Search sources (torrent / video-site / catalogue search) | 4 | 0 | 0 | 0 | 2 | 1 | 0 | 1 |
| Upload manager (resumable uploads) | 4 | 0 | 0 | 0 | 0 | 4 | 0 | 0 |
| Browser › Login (HTTP auth) dialog | 3 | 0 | 1 | 1 | 1 | 0 | 0 | 0 |
| Dangerous-file warning dialog | 3 | 0 | 0 | 0 | 2 | 0 | 1 | 0 |
| Permission prompts (rationale dialogs) | 3 | 2 | 0 | 1 | 0 | 0 | 0 | 0 |
| Rules editor (natural-language rules, simulator, rule packs) | 3 | 0 | 0 | 0 | 0 | 0 | 3 | 0 |
| Search results (download list) | 3 | 0 | 0 | 0 | 2 | 0 | 1 | 0 |
| Connection test | 2 | 0 | 0 | 1 | 1 | 0 | 0 | 0 |
| Expired-link refresh prompt | 2 | 1 | 0 | 1 | 0 | 0 | 0 | 0 |
| Link inbox | 2 | 0 | 0 | 1 | 0 | 0 | 1 | 0 |
| Create torrent | 1 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| File manager | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| Media library view | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| Offline knowledge packs catalogue | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 |
| Quit confirmation dialog | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| Remote archive file picker | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 |
| Wear OS companion | 1 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| Web page link choice sheet | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |

### Feature ids per new artboard

**Settings › Browser (expert)** (120): ADM-0348 Settings > Browser: Visit history [R1b]; ADM-0352 Settings > Browser: Playing video in landscape [R1b]; ADM-0359 Settings > Browser: Question — New tab — In background — Open [R1b]; ADM-0368 Settings > Browser: Swap side menus — swap Left and Right menus [R1b]; ADM-0369 Settings > Browser: Reverse order — open tabs in Left Menu [R1b]; ADM-0371 Settings > Browser: Bottom action bar — for context menu [R1b]; ADM-0372 Settings > Browser: Option list — in left menu [R1b]; ADM-0373 Settings > Browser: Bottom action bar — in left menu [R1b]; B-0207 Custom User-Agent [R1b]; B-0211 Clear cookies, history and cache [R1b]; B-0261 Bottom address bar [R1b]; B-0266 Top menu Send and Open [R1b]; B-0269 Disable browser from system [R1b]; B-0271 Tabs-only left menu and selection mode [R1b]; B-0204 Custom sniffer types [R2]; B-0209 Incognito mode [R2]; B-0210 Incognito-specific options [R2]; B-0212 Clear browsing data on exit [R2]; B-0213 Cache and cookies enable toggles [R2]; B-0214 Do Not Track [R2]; B-0215 Save-Data header and Safe Browsing toggle [R2]; B-0216 WebRTC blocking [R2]; B-0218 SSL padlock details [R2]; B-0219 External-app confirmation [R2]; B-0220 Block website [R2]; B-0241 Cloudflare / CAPTCHA fix option [R2]; B-0262 Address bar actions [R2]; B-0263 Reorderable shortcut / menu strip [R2]; B-0264 One-hand mode and gesture options [R2]; B-0270 Hide browser from the app menu [R2]; B-0272 Home-screen shortcut to the WebView [R2]; TDM-0074 Enable Third Party Cookies [R2]; TDM-0083 Cookie and tracking policy [R2]; TDM-0086 Enable Fullscreen for videos [R2]; ODM-0009 Browser settings [HELD(prop. R2)]; ODM-0022 Auto open webpage in browser [HELD(prop. R2)]; ODM-0167 Bookmark Settings [HELD(prop. R2)]; ODM-0173 Accessibility Settings [HELD(prop. R2)]; ODM-0176 Disable refresh [HELD(prop. R2)]; ODM-0177 Don't select url on address bar click [HELD(prop. R2)]; ODM-0179 Show floating button at bottom to switch to home screen (download list) quickly [HELD(prop. R2)]; ODM-0180 Show switch to home screen button on left side [HELD(prop. R2)]; ODM-0183 Skip download editor when download image option is used by long pressing on an image [HELD(prop. R2)]; ODM-0189 Enable Color Mode [HELD(prop. R2)]; ODM-0192 Make ... selection persistent and apply in all tabs [HELD(prop. R2)]; ODM-0194 Homepage [HELD(prop. R2)]; ODM-0200 Search by image (Incognito) [HELD(prop. R2)]; ODM-0228 Disable dark mode in preview dialog [HELD(prop. R2)]; ODM-0229 Swap bookmark and tab drawers [HELD(prop. R2)]; ODM-0230 Hide status bar while browsing [HELD(prop. R2)]; ODM-0231 Force enable zoom in pages which don't support zoom [HELD(prop. R2)]; ODM-0232 Show current tab number along with total tab count [HELD(prop. R2)]; ODM-0233 Show page loaded time below tab name [HELD(prop. R2)]; ODM-0234 Full-screen Mode [HELD(prop. R2)]; ODM-0235 Use wide viewport [HELD(prop. R2)]; ODM-0236 Load pages in overview mode [HELD(prop. R2)]; ODM-0237 Enable text reflow [HELD(prop. R2)]; ODM-0238 Text size [HELD(prop. R2)]; ODM-0244 Save form data [HELD(prop. R2)]; ODM-0246 Request 'Do Not Track' [HELD(prop. R2)]; ODM-0247 Remove Identifying Headers [HELD(prop. R2)]; ODM-0249 Clear cache on exit [HELD(prop. R2)]; ODM-0250 Clear history on exit [HELD(prop. R2)]; ODM-0251 Clear cookies on exit [HELD(prop. R2)]; ODM-0252 Clear web storage on exit [HELD(prop. R2)]; ODM-0267 Add ... launcher icon in app drawer [HELD(prop. R2)]; ODM-0269 Reverse tab & bookmark drawer list if bottom address bar is enabled [HELD(prop. R2)]; ODM-0271 Height percentage used for browser menu [HELD(prop. R2)]; ODM-0274 Add extra space in address bar icons for people with bigger fingers [HELD(prop. R2)]; ODM-0276 Height percentage used in hand mode [HELD(prop. R2)]; ODM-0277 Back button press action in Browser if no url left in back stack of current tab [HELD(prop. R2)]; ODM-0278 Back button long press action in Browser [HELD(prop. R2)]; ODM-0279 Use old method for long press action in browser because new method doesn't work [HELD(prop. R2)]; ODM-0281 Ask before opening new tabs [HELD(prop. R2)]; ODM-0283 Force enable text selection/copy/paste in pages which don't support them [HELD(prop. R2)]; ODM-0285 Set bottom margin (dp) [HELD(prop. R2)]; ODM-0286 Show target url in popup message [HELD(prop. R2)]; ODM-0287 Set maximum number of characters for target url shown in the popup/new tab warning dialog [HELD(prop. R2)]; ODM-0288 Show message when these are blocked: ... [HELD(prop. R2)]; ODM-0289 Make Incognito tab default [HELD(prop. R2)]; ODM-0290 Disable swipe to open drawer in Browser [HELD(prop. R2)]; ODM-0293 Tab closed message duration [HELD(prop. R2)]; ODM-0294 Download link capture behaviour [HELD(prop. R2)]; ODM-0297 Enable Cookies [HELD(prop. R2)]; ODM-0298 Enable Cookies in Incognito Mode [HELD(prop. R2)]; ODM-0301 Pause Javascript timers when Browser Tab is paused or switched [HELD(prop. R2)]; ODM-0303 Text Encoding [HELD(prop. R2)]; ODM-0304 Rendering Mode [HELD(prop. R2)]; ODM-0305 URL Box Contents [HELD(prop. R2)]; ODM-0306 Set directory for saving web pages [HELD(prop. R2)]; ODM-0307 If possible use webpage title as file name while saving webpages [HELD(prop. R2)]; ODM-0308 Enable old preview url style [HELD(prop. R2)]; ODM-0309 Set website domain to app mapping [HELD(prop. R2)]; ODM-0310 Skip ad blocker scriptlets in Cloudflare challenge frames [HELD(prop. R2)]; ODM-0311 Enable WebView debugging [HELD(prop. R2)]; ODM-0725 Search [HELD(prop. R2)]; ODM-0726 Help [HELD(prop. R2)]; ODM-0727 Sort [HELD(prop. R2)]; ODM-0728 Sort: Domain name asc [HELD(prop. R2)]; ODM-0729 Sort: Domain name desc [HELD(prop. R2)]; ODM-0730 Sort: Mapping asc [HELD(prop. R2)]; ODM-0731 Sort: Mapping desc [HELD(prop. R2)]; ODM-0732 Delete [HELD(prop. R2)]; ODM-0733 Import [HELD(prop. R2)]; ODM-0734 Export [HELD(prop. R2)]; ODM-0735 Export all [HELD(prop. R2)]; ODM-0736 Reset [HELD(prop. R2)]; ODM-1131 Never offer or auto-translate these languages [HELD(prop. R2)]; ODM-1151 Domain to app mapping [HELD(prop. R2)]; ODM-1166 Set as default browser [HELD(prop. R2)]; ODM-1171 Rendering Mode [HELD(prop. R2)]; ODM-1172 Text encoding list [HELD(prop. R2)]; ODM-1173 Stop video auto play in browser [HELD(prop. R2)]; ODM-1174 Close current tab after opening new tab [HELD(prop. R2)]; ODM-1175 Capture anchor & image long press event [HELD(prop. R2)]; ODM-1176 Try to fix the keyboard fluctuation when browser menu is opened while keyboard is open in bottom address ba... [HELD(prop. R2)]; ODM-1177 Show tabs in navigation drawer [HELD(prop. R2)]; ODM-1178 Set maximum number of lines for target url shown in the popup/new tab warning dialog [HELD(prop. R2)]; ODM-1179 Disable download link extraction from webpage html [HELD(prop. R2)]; ODM-0186 Enable Adobe Flash [HELD(prop. R3)]

**Browser › Ad-block and filters manager** (83): ADM-0396 Browser: Ad blocker is outdated — Ad blocker update — Update manually [R1b]; B-0221 Pop-up blocker [R1b]; B-0223 Ad blocker (hosts, network and cosmetic filters) [R1b]; B-0224 Default filter sources with auto-update [R1b]; B-0222 Popup handler with preview [R2]; B-0225 "Subscribe" links add filter lists [R2]; B-0226 Per-site ad-block disable [R2]; B-0227 Blocked counter and reset [R2]; B-0228 Filter creation dialog and loadurl rule type [R2]; B-0229 Hide element picker [R2]; B-0230 uBO-syntax scriptlets, redirect resources and user rules [R3]; ODM-0371 Manage whitelist [HELD(prop. R2)]; ODM-0373 Disable default hosts file [HELD(prop. R2)]; ODM-0374 Download and rebuild hosts [HELD(prop. R2)]; ODM-0375 Auto download and rebuild hosts every %s days [HELD(prop. R2)]; ODM-0376 Help [HELD(prop. R2)]; ODM-0377 Add [HELD(prop. R2)]; ODM-0378 Search [HELD(prop. R2)]; ODM-0379 Delete all [HELD(prop. R2)]; ODM-0380 Import from text file [HELD(prop. R2)]; ODM-0381 Export to a text file [HELD(prop. R2)]; ODM-0531 Warning [HELD(prop. R2)]; ODM-0532 Add filters [HELD(prop. R2)]; ODM-0533 Edit filters [HELD(prop. R2)]; ODM-0534 Edit filters (combined mode) [HELD(prop. R2)]; ODM-0535 Delete filters [HELD(prop. R2)]; ODM-0536 Copy filters [HELD(prop. R2)]; ODM-0537 Share filters [HELD(prop. R2)]; ODM-0538 Save filters [HELD(prop. R2)]; ODM-0539 Save filters (As high priority) [HELD(prop. R2)]; ODM-0540 Details [HELD(prop. R2)]; ODM-0541 Search [HELD(prop. R2)]; ODM-0542 Help [HELD(prop. R2)]; ODM-0544 Filter settings [HELD(prop. R2)]; ODM-0545 Update filters [HELD(prop. R2)]; ODM-0546 Force update filters [HELD(prop. R2)]; ODM-0548 Manage hosts whitelist [HELD(prop. R2)]; ODM-0549 Manage disabled filters [HELD(prop. R2)]; ODM-0550 Manage hide elements [HELD(prop. R2)]; ODM-0551 Delete filter cache [HELD(prop. R2)]; ODM-0552 Reset Adblocker to default [HELD(prop. R2)]; ODM-0553 Watch Tutorial [HELD(prop. R2)]; ODM-0554 Update [HELD(prop. R2)]; ODM-0555 Force update [HELD(prop. R2)]; ODM-0556 Edit [HELD(prop. R2)]; ODM-0557 Delete [HELD(prop. R2)]; ODM-0558 Copy link [HELD(prop. R2)]; ODM-0560 View source file [HELD(prop. R2)]; ODM-0561 Delete filter cache [HELD(prop. R2)]; ODM-0562 Details [HELD(prop. R2)]; ODM-0612 Search [HELD(prop. R2)]; ODM-0613 Delete [HELD(prop. R2)]; ODM-0614 Edit filters [HELD(prop. R2)]; ODM-0615 Import [HELD(prop. R2)]; ODM-0616 Export [HELD(prop. R2)]; ODM-0623 View [HELD(prop. R2)]; ODM-0624 Edit [HELD(prop. R2)]; ODM-0626 Delete [HELD(prop. R2)]; ODM-0627 Edit [HELD(prop. R2)]; ODM-0628 Delete [HELD(prop. R2)]; ODM-0629 Search [HELD(prop. R2)]; ODM-0630 Edit filters [HELD(prop. R2)]; ODM-0631 Delete filters [HELD(prop. R2)]; ODM-1048 Enable cosmetic filters to hide html elements [HELD(prop. R2)]; ODM-1049 Enable generic cosmetic filters (Note: it may add some delay in initial page request but it'll block more ads) [HELD(prop. R2)]; ODM-1050 Save raw filter lines while building the filter engine so they can be viewed in page resource list [HELD(prop. R2)]; ODM-1052 Number of parts used for filter download [HELD(prop. R2)]; ODM-1053 Enable iframe url caching so they can be matched & blocked (Note: it may add some delay in initial page req... [HELD(prop. R2)]; ODM-1054 Filter name (optional) [HELD(prop. R2)]; ODM-1055 Trusted filter source [HELD(prop. R2)]; ODM-1056 Details [HELD(prop. R2)]; ODM-1057 Create filter [HELD(prop. R2)]; ODM-1058 Manual filters [HELD(prop. R2)]; ODM-1059 Manage disabled filters [HELD(prop. R2)]; ODM-1060 Adblock whitelist [HELD(prop. R2)]; ODM-1061 Hosts management [HELD(prop. R2)]; ODM-1062 Page Resources [HELD(prop. R2)]; ODM-1064 This page wants to add a filter list [HELD(prop. R2)]; ODM-1065 Disable Adblocker on this website [HELD(prop. R2)]; ODM-1066 Fix Adblocker issues [HELD(prop. R2)]; ODM-1067 Default filter lists (built-in subscriptions) [HELD(prop. R2)]; ODM-1068 Scriptlet / redirect resources (uBlock-style) [HELD(prop. R2)]; ODM-1069 Block normally [HELD(prop. R2)]

**Settings › Interface (expert)** (77): ADM-0347 Settings > Interface: Show in menu [R1a]; C-0015 Customisable card info [R1a]; C-0019 Average vs exact speed display [R1a]; C-0020 Size units style [R1a]; C-0021 Speed unit: bits or bytes [R1a]; C-0062 Tap to start/stop, tap finished to open [R1a]; C-0121 Additional statistics in rows [R1a]; C-0126 Top bar at bottom [R1a]; C-0127 Swap side menus [R1a]; C-0128 Swap Exit and Browser buttons [R1a]; C-0235 Community translation [R1a]; C-0003 Rearrangeable home tabs [R2]; C-0011 List / grid layout switch [R2]; C-0014 Progress display options [R2]; C-0022 Relative or absolute dates [R2]; C-0044 Group list by file type [R2]; C-0045 Group list by time [R2]; C-0046 Packages (grouped links) [R2]; C-0064 Swipe actions on rows [R2]; C-0066 Drag to reorder in the list [R2]; C-0072 Movable floating button [R2]; C-0076 Icon labels toggle [R2]; C-0077 Configurable quick action button [R2]; C-0078 Preferred home screen [R2]; C-0223 App icon choice [R2]; C-0224 Custom font [R2]; C-0225 UI scale [R2]; C-0321 UI update rate [R2]; FDM-0012 Tap behaviour on a row [R2]; FDM-0247 UI style: New / Classic [R2]; TDM-0039 Icon/Thumbnail Size [R2]; TDM-0040 Icon/Thumbnail Quality [R2]; TDM-0041 Image Preview for URL Link [R2]; TDM-0042 Retrieve File Size for Images [R2]; TDM-0044 Video Preview for large files only [R2]; TDM-0045 Retrieve File Size for Videos [R2]; TDM-0046 Enable Photo Strip [R2]; TDM-0064 Action on Back Press [R2]; X-0008 Scroll button toggle [R2]; B-0033 Clipboard capture can skip the editor [R3]; B-0034 Credentials in clipboard prompt [R3]; B-0035 Clipboard monitoring filtered by extension list [R3]; B-0036 Global hotkey to add URL from clipboard [R3]; B-0038 Pre-parser finds archive passwords in pasted text [R3]; C-0016 Main list columns [R3]; C-0017 Column customisation [R3]; C-0065 Configurable double-click action [R3]; C-0074 Main toolbar button set [R3]; C-0075 Toolbar customisation [R3]; C-0079 Customisable dashboard [R3]; C-0080 Summary pane / side panel [R3]; C-0228 Show / hide interface parts [R3]; C-0230 Splash screen toggle [R3]; N-093 Adaptive low-end profile with resource labels [R5]; N-090 Audio-guided mode for low literacy [R5+]; N-092 Whole-app one-hand layout independent of text direction [R5+]; ODM-0020 Capture all valid urls [HELD(prop. R2)]; ODM-0021 Exclude extensions [HELD(prop. R2)]; ODM-0029 Disable app animations [HELD(prop. R2)]; ODM-0034 Disable refresh [HELD(prop. R2)]; ODM-0035 Hide help [HELD(prop. R2)]; ODM-0038 Customize progress bar [HELD(prop. R2)]; ODM-0039 Show download active time in ETA (Estimated Time) [HELD(prop. R2)]; ODM-0041 Show floating button at bottom to open browser quickly [HELD(prop. R2)]; ODM-0042 Swap browser floating button and action floating button [HELD(prop. R2)]; ODM-0043 Open browser on back button long press action in home screen [HELD(prop. R2)]; ODM-0044 Download progress bar height (dp) [HELD(prop. R2)]; ODM-0045 Select download row instead of expanding/collapsing file name when icon is clicked in download progress bar [HELD(prop. R2)]; ODM-0046 Show full file name in download progress bar [HELD(prop. R2)]; ODM-0047 Show download progress bar at the bottom [HELD(prop. R2)]; ODM-0136 Select visible tabs [HELD(prop. R2)]; ODM-0784 Customize home tabs [HELD(prop. R2)]; ODM-0814 Compact mode [HELD(prop. R2)]; ODM-0815 Show quick scroll button while scrolling [HELD(prop. R2)]; ODM-0816 Enable expand/collapse [HELD(prop. R2)]; ODM-0817 Hide not writable message [HELD(prop. R2)]; C-0229 Compact menubar-app mode [UNSCHEDULED(P4)]

**Settings › Torrent (expert)** (72): A-0316 Default / auto-added tracker list [R1b]; A-0326 uTP and transport preference [R1b]; A-0327 Protocol encryption (MSE/PE) [R1b]; A-0328 UPnP / NAT-PMP / PCP port mapping [R1b]; A-0329 Listening port control [R1b]; A-0334 Anonymous mode [R1b]; A-0338 Connection and slot limits [R1b]; A-0370 Torrent queueing [R1b]; A-0374 Global upload / download limits [R1b]; A-0375 Upload speed for seeding [R1b]; A-0380 Enable / disable seeding and scope [R1b]; A-0381 Share-ratio limit [R1b]; A-0382 Seeding time limit and limit actions [R1b]; A-0387 Filters for Torrents and Seeding [R1b]; A-0388 Settings > Torrent section [R1b]; ADM-0204 Settings > Torrent: Download torrents [R1b]; ADM-0216 Settings > Torrent: Remove added torrents [R1b]; ADM-0226 Settings > Torrent: Incoming connections [R1b]; A-0297 Magnet metadata options [R2]; A-0307 DHT tuning options [R2]; A-0317 Fetch tracker list from URL / subscription [R2]; A-0318 Always contact all trackers [R2]; A-0320 Tracker timing options [R2]; A-0321 Report external IP to trackers [R2]; A-0331 Proxy for peers and trackers [R2]; A-0335 IP filter / blocklists [R2]; A-0339 Peer-request speed threshold [R2]; A-0341 QoS / ToS / DSCP marking [R2]; A-0353 Verification options [R2]; A-0355 Disk pre-allocation for torrents [R2]; A-0356 Incomplete-download handling [R2]; A-0357 Move on completion / move storage [R2]; A-0365 .torrent file archiving [R2]; A-0367 Stop torrent at zero speed [R2]; A-0368 Max open files [R2]; A-0372 Seeding items detached from the download limit [R2]; A-0384 Seed mode and share mode [R2]; A-0411 Wi-Fi-only and network/battery rules for torrents [R2]; FLD-0027 Piece map style [R2]; ODM-0100 Automatically add trackers to duplicate torrents [R2]; TTL-0047 Use custom search app [R2]; A-0308 Vuze DHT (second DHT) [R3]; A-0324 Embedded tracker [R3]; A-0332 Network interface / IP binding (VPN binding) [R3]; A-0333 VPN detection and integration [R3]; A-0336 Peer banning [R3]; A-0337 Tor for metadata traffic [R3]; A-0340 Tracker / web-seed security options [R3]; A-0362 Automatic torrent management [R3]; A-0369 Disk I/O tuning [R3]; A-0376 Alternative limits and bandwidth scheduler [R3]; A-0377 Granular limits (torrent / tag / peer / network) [R3]; A-0378 Capacity limits (overall transfer caps) [R3]; A-0383 Super-seeding (BEP 16) [R3]; A-0385 Upload slot and choking policy [R3]; A-0395 File-type and magnet association switches [R3]; A-0396 Power management while torrents are active [R3]; N-030 Torrent upload inside the data budget [R5]; ODM-0091 Disable torrent support [HELD(prop. R2)]; ODM-0093 Use random port [HELD(prop. R2)]; ODM-0094 Set port number [HELD(prop. R2)]; ODM-0099 Display peer info [HELD(prop. R2)]; ODM-0101 Validate HTTPS tracker certificates [HELD(prop. R2)]; ODM-0105 Enable μTP [HELD(prop. R2)]; ODM-0109 Make folder view the default view for torrent file selection [HELD(prop. R2)]; ODM-0114 Maximum number of connections [HELD(prop. R2)]; ODM-0115 Maximum number of peers [HELD(prop. R2)]; ODM-0118 Separate disk thread [HELD(prop. R2)]; ODM-0119 Verify pieces from memory: largest piece [HELD(prop. R2)]; ODM-0120 Merge disk writes: buffer size [HELD(prop. R2)]; ODM-0463 Remove leftover part files [HELD(prop. R2)]; A-0402 Decentralized chat, ratings and comments [UNSCHEDULED(P4)]

**Settings › Interface › Theme editor** (59): C-0212 Dynamic colour (Material You) [R1a]; C-0219 Toolbar colours [R1a]; C-0220 Colour picker with presets and transparency [R1a]; C-0221 Accent colour choice [R1a]; C-0244 Individual colour settings [R1a]; C-0245 Coloured icons in menus and dialogs [R1a]; C-0209 Pure black theme [R2]; C-0211 High-contrast dark theme [R2]; C-0213 Named theme set [R2]; C-0214 Separate default dark and light themes [R2]; C-0215 Custom light / dark themes [R2]; C-0216 Theme marketplace [R2]; C-0217 Skins [R3]; C-0218 Desktop style and icon set [R3]; ODM-0312 Accent color [HELD(prop. R2)]; ODM-0313 Add link menu color [HELD(prop. R2)]; ODM-0314 Background color (Window) [HELD(prop. R2)]; ODM-0315 Background color (Dialog) [HELD(prop. R2)]; ODM-0316 Background color (Popup menu) [HELD(prop. R2)]; ODM-0317 Browser address bar focus overlay color [HELD(prop. R2)]; ODM-0318 Browser address bar inner background color [HELD(prop. R2)]; ODM-0319 Browser page loading progress color [HELD(prop. R2)]; ODM-0320 Browser current tab selection color [HELD(prop. R2)]; ODM-0321 From clipboard menu color [HELD(prop. R2)]; ODM-0322 List divider color [HELD(prop. R2)]; ODM-0323 EditText color [HELD(prop. R2)]; ODM-0324 Floating action button color [HELD(prop. R2)]; ODM-0325 Failure text color [HELD(prop. R2)]; ODM-0326 Icon color [HELD(prop. R2)]; ODM-0327 Import from file menu color [HELD(prop. R2)]; ODM-0328 Navigation bar color [HELD(prop. R2)]; ODM-0329 Floating menu overlay color [HELD(prop. R2)]; ODM-0330 Popup menu icon color [HELD(prop. R2)]; ODM-0331 Popup menu text color [HELD(prop. R2)]; ODM-0332 Primary color [HELD(prop. R2)]; ODM-0333 Progress view background color [HELD(prop. R2)]; ODM-0334 Progress view color (Error) [HELD(prop. R2)]; ODM-0335 Progress view color (Finished) [HELD(prop. R2)]; ODM-0336 Progress view color (Normal) [HELD(prop. R2)]; ODM-0337 Progress view color (Paused/Stopped) [HELD(prop. R2)]; ODM-0338 Progress view color (Selection) [HELD(prop. R2)]; ODM-0339 Progress view color (Text) [HELD(prop. R2)]; ODM-0340 Status bar color [HELD(prop. R2)]; ODM-0341 Success text color [HELD(prop. R2)]; ODM-0342 Tab active color [HELD(prop. R2)]; ODM-0343 Tab inactive color [HELD(prop. R2)]; ODM-0344 Tab selection color [HELD(prop. R2)]; ODM-0345 Text color [HELD(prop. R2)]; ODM-0346 Toolbar color [HELD(prop. R2)]; ODM-0347 Toolbar text color [HELD(prop. R2)]; ODM-0348 VPN state text color [HELD(prop. R2)]; ODM-0587 Search [HELD(prop. R2)]; ODM-0588 Reset [HELD(prop. R2)]; ODM-0589 Export theme [HELD(prop. R2)]; ODM-0590 Import theme [HELD(prop. R2)]; ODM-0592 Submit theme [HELD(prop. R2)]; ODM-1181 Apply custom theme in %s [HELD(prop. R2)]; ODM-1261 Submit theme [HELD(prop. R2)]; ODM-1262 Black Theme (AMOLED) [HELD(prop. R2)]

**Settings › Network (expert)** (58): A-0228 Interrupt on metered networks [R1a]; A-0237 HTTP/HTTPS proxy with authentication [R1a]; A-0248 Proxy manager with multiple proxies [R1a]; A-0261 TLS 1.3 and minimum TLS version [R1a]; A-0262 CA bundle and certificate verification [R1a]; C-0339 Connection-type profiles [R1a]; A-0160 FTP passive / active mode [R2]; A-0161 FTP transfer type binary / ASCII [R2]; A-0229 Cellular prompt (once / always / never) [R2]; A-0230 Roaming control [R2]; A-0234 Multi-network boost (Wi-Fi + cellular + Ethernet) [R2]; A-0235 Bind to interface or source address [R2]; A-0236 Split requests across several interfaces [R2]; A-0238 SOCKS5 proxy [R2]; A-0239 SOCKS4 / SOCKS4a proxy [R2]; A-0240 Per-protocol proxy and proxy types [R2]; A-0241 PAC script [R2]; A-0242 Use system proxy [R2]; A-0243 Proxy bypass list [R2]; A-0244 Proxy authentication schemes [R2]; A-0245 Proxy method (GET or CONNECT tunnel) [R2]; A-0247 Scoped proxy (downloads / updates / trackers) [R2]; A-0255 Custom DNS servers [R2]; A-0256 DNS-over-HTTPS (DoH) [R2]; A-0257 DNS-over-TLS (DoT) [R2]; A-0258 Asynchronous DNS toggle [R2]; A-0260 Force IPv4 / disable IPv6 [R2]; A-0264 TLS client certificate (mTLS) [R2]; C-0340 Profile switching by network or SSID [R2]; C-0391 Ignore SSL certificate errors [R2]; C-0392 Certificate details view [R2]; C-0393 Custom CA and client certificate [R2]; FDM-0211 Proxy validation [R2]; FLD-0050 Apply proxy now or on restart [R2]; TDM-0008 Network mode: User Defined [R2]; TDM-0009 User Defined Networks chooser [R2]; TDM-0010 Enable Wifi and Mobile (system settings shortcut) [R2]; TDM-0021 Use Only Wifi on Auto-Retry [R2]; TDM-0141 Prompt to enable multi-network boost [R2]; TDM-0144 Disallow cellular background usage [R2]; TTL-0024 Wi-Fi SSID whitelist [R2]; A-0250 Cloud acceleration / compression proxy [R3]; A-0265 Certificate pinning [R3]; R-0016 Redirect-chain limit, chain record and credential policy across hosts [R3]; R-0031 Proxy chaining (SOCKS pre-proxy), bypass list and proxy scheme set [R3]; R-0032 Host-to-address pinning and connect-to overrides (edge / CDN node selection) [R3]; TDM-0024 Keep Wifi On during Sleep (system shortcut) [R3]; A-0198 IPFS via HTTP gateway [R4]; A-0202 Tor / .onion downloads [R4]; A-0203 I2P / eepsite downloads [R4]; ODM-0005 Proxy settings [HELD(prop. R2)]; ODM-0085 Proxy provider [HELD(prop. R2)]; ODM-0089 Proxy username [HELD(prop. R2)]; ODM-0386 Use proxy [HELD(prop. R2)]; ODM-1135 Auto connect custom DNS when browser starts [HELD(prop. R2)]; ODM-1136 Disconnect custom DNS when app closes [HELD(prop. R2)]; A-0249 Use the originating browser's proxy [UNSCHEDULED(P4)]; R-0124 LAN peer caching of already-downloaded content [UNSCHEDULED(P4)]

**Settings › Advanced (expert)** (56): B-0015 Disable link handler / Editor from system [R1a]; B-0614 Start queues or unfinished tasks at launch [R1a]; C-0322 Autostart after boot [R1a]; C-0323 Resume unfinished downloads at launch [R1a]; C-0327 Exit options [R1a]; C-0328 Exit on completion [R1a]; C-0333 Keep screen on [R1a]; C-0358 Reset / clear app data [R1a]; C-0363 Auto-start downloads after adding [R1a]; C-0364 Add new downloads to top or bottom [R1a]; C-0365 Auto-stop service when inactive [R1a]; C-0436 Link handler in "Complete action using" [R1a]; C-0438 Browser registered and removable as system browser [R1a]; C-0439 File-type handler for .torrent [R1a]; C-0440 Extra scheme handlers: magnet, ftp, sftp [R1a]; A-0015 Advanced download method (extra queued parts) [R2]; A-0057 Conditional GET (only if newer) [R2]; A-0080 Write buffer size [R2]; A-0081 Disk cache [R2]; A-0083 Socket receive buffer size [R2]; A-0086 File allocation modes [R2]; A-0104 Mirror selection strategy [R2]; A-0233 Wi-Fi lock [R2]; A-0552 Kept-results limit and purge [R2]; B-0016 Set as default BitTorrent client [R2]; B-0024 Block page-only downloads [R2]; B-0026 File-types list for automatic capture [R2]; C-0319 Full engine-option editor [R2]; C-0329 App behaviour after finish, pause, stop or error [R2]; C-0330 Terminate app [R2]; C-0331 Press back again to exit [R2]; C-0334 Keep device awake (wake lock / Wi-Fi lock) [R2]; C-0441 Default BT client and association switches [R2]; C-0442 System download handler / VIEW_DOWNLOADS [R2]; C-0443 Custom deep-link scheme [R2]; C-0444 Web-link intent [R2]; FDM-0270 'Restart is required' link that restarts the app [R2]; FLD-0057 Keep running in background [R2]; TDM-0016 Defensive Connection [R2]; TDM-0092 HTTP client selector [R2]; TDM-0094 Connection balancer [R2]; A-0125 Random rate range per file [R3]; A-0180 Metalink variant filters [R3]; A-0181 Metalink protocol preference [R3]; C-0324 Launch countdown before auto-start [R3]; R-0008 Timestamping: download only if the remote copy is newer or the size differs [R3]; R-0024 Request-start rate limit (transfers per time unit) [R3]; R-0028 ETag save / compare and time conditions for re-download only when changed [R3]; R-0047 Separate limits for checkers (metadata probes) and transfers [R3]; A-0450 Click'n'Load 2 listener [R4]; N-102 Battery budget and energy estimate [R5+]; N-103 Flash-friendly write mode [R5+]; ODM-0140 Auto restart non resumable links [HELD(prop. R2)]; ODM-0174 Advanced Settings [HELD(prop. R2)]; A-0200 IPFS native node on device [UNSCHEDULED(P4)]; R-0035 TCP keep-alive time and TCP Fast Open switches [UNSCHEDULED(P4)]

**Browser › Page resources** (54): B-0206 View page source and page resources [R2]; TDM-0220 Block Domain / Block Link / Block Image from page [R2]; ODM-0559 Share link [HELD(prop. R2)]; ODM-0625 Share [HELD(prop. R2)]; ODM-0637 Copy [HELD(prop. R2)]; ODM-0638 Share [HELD(prop. R2)]; ODM-0639 Details [HELD(prop. R2)]; ODM-0640 Search [HELD(prop. R2)]; ODM-0641 Status [HELD(prop. R2)]; ODM-0642 Status filter: All [HELD(prop. R2)]; ODM-0643 Status filter: Blocked [HELD(prop. R2)]; ODM-0644 Status filter: Redirected [HELD(prop. R2)]; ODM-0645 Status filter: Allowed [HELD(prop. R2)]; ODM-0646 Status filter: Whitelisted [HELD(prop. R2)]; ODM-0647 Status filter: Cosmetic filter [HELD(prop. R2)]; ODM-0648 Status filter: First party [HELD(prop. R2)]; ODM-0649 Status filter: Third party [HELD(prop. R2)]; ODM-0650 Type [HELD(prop. R2)]; ODM-0651 Type filter: All [HELD(prop. R2)]; ODM-0652 Type filter: Webpage [HELD(prop. R2)]; ODM-0653 Type filter: IFrame [HELD(prop. R2)]; ODM-0654 Type filter: Popup [HELD(prop. R2)]; ODM-0655 Type filter: New Tab [HELD(prop. R2)]; ODM-0656 Type filter: Download [HELD(prop. R2)]; ODM-0657 Type filter: Load url [HELD(prop. R2)]; ODM-0658 Type filter: JS [HELD(prop. R2)]; ODM-0659 Type filter: CSS [HELD(prop. R2)]; ODM-0660 Type filter: Image [HELD(prop. R2)]; ODM-0661 Type filter: Audio [HELD(prop. R2)]; ODM-0662 Type filter: Video [HELD(prop. R2)]; ODM-0663 Type filter: Font [HELD(prop. R2)]; ODM-0664 Type filter: Ajax [HELD(prop. R2)]; ODM-0665 Type filter: WebSocket [HELD(prop. R2)]; ODM-0666 Type filter: unknown [HELD(prop. R2)]; ODM-0668 Disable the blocking filter [HELD(prop. R2)]; ODM-0669 Disable the whitelisting filter [HELD(prop. R2)]; ODM-0670 Allow this resource [HELD(prop. R2)]; ODM-0671 Allow this popup [HELD(prop. R2)]; ODM-0672 Allow this new tab [HELD(prop. R2)]; ODM-0673 Allow this download [HELD(prop. R2)]; ODM-0674 Allow this load url request [HELD(prop. R2)]; ODM-0675 Block resource domain [HELD(prop. R2)]; ODM-0676 Block resource url [HELD(prop. R2)]; ODM-0677 Block resource using filter [HELD(prop. R2)]; ODM-0678 Block popup using filter [HELD(prop. R2)]; ODM-0679 Block new tab using filter [HELD(prop. R2)]; ODM-0680 Block download using filter [HELD(prop. R2)]; ODM-0681 Block load url request using filter [HELD(prop. R2)]; ODM-0682 Open in new tab [HELD(prop. R2)]; ODM-0683 Open in incognito tab [HELD(prop. R2)]; ODM-0684 Open link in download editor [HELD(prop. R2)]; ODM-0685 Copy link [HELD(prop. R2)]; ODM-0686 Share link [HELD(prop. R2)]; ODM-0687 Details [HELD(prop. R2)]

**Settings › Storage (expert)** (52): B-0541 "Beautiful" file-name cleanup [R1a]; C-0256 Separate torrent folder [R1a]; C-0269 Save to SD card [R1a]; C-0307 Clear old finished downloads automatically [R1a]; A-0013 Merge parts on phone storage / force phone storage [R2]; A-0137 Server file time on local file [R2]; B-0539 File time from server [R2]; B-0543 Illegal-character fix and fallback name [R2]; B-0544 Restrict and trim file names [R2]; B-0545 Output name templates [R2]; B-0549 Sub-directory by playlist, site or tag [R2]; C-0249 Hide non-writable directories [R2]; C-0252 Ask where to save each time [R2]; C-0253 Path placeholders [R2]; C-0254 Sub-folder per site, playlist or metadata [R2]; C-0255 Separate video and audio folders [R2]; C-0272 Storage root selection [R2]; C-0273 USB OTG storage [R2]; C-0274 App-private storage and storage-mode choice [R2]; C-0282 Illegal-character and long-name fixes [R2]; C-0284 File-name templates with preview [R2]; C-0290 Temporary folder for parts [R2]; C-0291 Incomplete-file suffix [R2]; C-0292 Download to cache then move [R2]; C-0293 Clear temporary files [R2]; C-0294 Temp-file manager with sizes [R2]; C-0295 Delete partial file on cancel [R2]; C-0296 Delete file on error [R2]; C-0303 Use server time for the file [R2]; C-0306 Default apps per file type [R2]; C-0309 Remove links after download [R2]; C-0311 Hidden folder [R2]; C-0312 Private directory [R2]; C-0375 File encryption for private downloads [R2]; FDM-0228 Path macros for the fixed folder [R2]; R-0015 File naming after redirects and from Content-Disposition as explicit options [R2]; B-0546 Renaming masks that create sub-folders [R3]; B-0547 Regex file-name clean-up maps [R3]; B-0548 Path routing by file role [R3]; C-0257 Append label to save path [R3]; C-0301 Delete empty sub-folders [R3]; C-0308 Auto-clean finished items policy [R3]; R-0018 Adjust extension from the declared content type [R3]; R-0085 User-defined file types (custom signature and glob definitions) [R3]; X-0001 Create destination folder at download start [R3]; ODM-0184 Use filename returned from the server for image download [HELD(prop. R2)]; ODM-0901 Delete old files [HELD(prop. R2)]; ODM-0902 Delete old links [HELD(prop. R2)]; ODM-1006 Target location [HELD(prop. R2)]; ODM-1009 Move files only if source and target paths are on different storage partitions [HELD(prop. R2)]; ODM-1010 Disable cataloging in target location [HELD(prop. R2)]; C-0314 Custom data directory / portable mode [UNSCHEDULED(P4)]

**Download details › Overview (properties)** (51): A-0094 Hash of finished file (MD5 / SHA-1 / SHA-256) [R1a]; ADM-0127 Properties window: Status [R1a]; ADM-0128 Properties window: Name [R1a]; ADM-0129 Properties window: Category [R1a]; ADM-0130 Properties window: Path [R1a]; ADM-0131 Properties window: Link [R1a]; ADM-0132 Properties window: Percent [R1a]; ADM-0133 Properties window: Size [R1a]; ADM-0135 Properties window: Downloaded [R1a]; ADM-0136 Properties window: Remaining [R1a]; ADM-0139 Properties window: Speed [R1a]; ADM-0141 Properties window: Download time [R1a]; ADM-0142 Properties window: Time left [R1a]; ADM-0151 Properties window: Threads per download [R1a]; ADM-0152 Properties window: Download speed [R1a]; ADM-0155 Properties window: Downloading [R1a]; ADM-0156 Properties window: Scheduler [R1a]; ADM-0157 Properties window: After finishing [R1a]; ADM-0161 Properties window: Addition time [R1a]; ADM-0162 Properties window: Starting time [R1a]; ADM-0163 Properties window: Finishing time [R1a]; ADM-0167 Properties window: User-Agent [R1a]; ADM-0168 Properties window: Proxy [R1a]; B-0502 On-demand hash calculation in details [R1a]; C-0090 Properties window [R1a]; C-0096 Hashes in properties with clipboard compare [R1a]; B-0503 Checksum checker tool for several items [R2]; C-0094 Description / comment field [R2]; C-0095 Source page link [R2]; A-0361 Tags / labels [R3]; B-0499 CRC / SFV [R3]; B-0504 Automatic hash check with retry [R3]; B-0505 Sidecar / Metalink checksum compare [R3]; B-0507 PGP signature verification [R3]; B-0533 Metadata refresh of an existing library [R3]; B-0534 Tags per download with OS search [R3]; B-0537 Media-server naming presets [R3]; C-0048 Tags / labels on downloads [R3]; N-036 'What is this file?' card [R5+]; N-057 Large-file passport for firmware and disk images [R5+]; ODM-0926 Name [HELD(prop. R2)]; ODM-0927 Download page [HELD(prop. R2)]; ODM-0928 Download link [HELD(prop. R2)]; ODM-0930 Wifi only [HELD(prop. R2)]; ODM-0932 Size [HELD(prop. R2)]; ODM-0935 Date added [HELD(prop. R2)]; ODM-0936 Active time [HELD(prop. R2)]; ODM-0937 Date completed [HELD(prop. R2)]; ODM-0938 Additional information [HELD(prop. R2)]; B-0535 Add tagged downloads to music playlists [UNSCHEDULED(P4)]; C-0315 Tags searchable by the OS [UNSCHEDULED(P4)]

**Media player / viewer** (50): B-0568 Built-in media player [R2]; B-0569 Play while downloading [R2]; B-0570 Preview before download [R2]; B-0571 Picture-in-picture and background play [R2]; B-0572 Player gestures [R2]; B-0573 Playback speed, loop, zoom, aspect, rotation, lock [R2]; B-0574 External subtitles in the player [R2]; B-0575 Equalizer and "Go live" [R2]; B-0576 Match display refresh rate to video [R2]; B-0577 Local playlist manager [R2]; B-0578 Offer the offline copy [R2]; B-0580 Built-in viewers [R2]; B-0581 Stream a remote file [R2]; B-0582 Floating video controls [R2]; B-0583 Hand-off to an external player or local HTTP [R2]; B-0585 Cast to Chromecast-class devices [R3]; B-0586 DLNA / UPnP send and media server [R3]; ODM-0202 Play video in landscape mode when entering Full-screen [HELD(prop. R2)]; ODM-0203 Try to keep Video aspect ratio in PIP mode [HELD(prop. R2)]; ODM-0204 Media playback on minimize [HELD(prop. R2)]; ODM-0207 Overlay Player Actions [HELD(prop. R2)]; ODM-0208 Show buffering indicator [HELD(prop. R2)]; ODM-0209 Overlay toolbar position (portrait) [HELD(prop. R2)]; ODM-0210 Overlay toolbar position (landscape) [HELD(prop. R2)]; ODM-0211 Single-line scrollable overlay toolbar [HELD(prop. R2)]; ODM-0212 Show overlay toolbar icon labels [HELD(prop. R2)]; ODM-0213 Overlay auto-hide delay [HELD(prop. R2)]; ODM-0214 Overlay gesture area height [HELD(prop. R2)]; ODM-0215 Double-tap skip interval [HELD(prop. R2)]; ODM-0216 Touch and hold to seek [HELD(prop. R2)]; ODM-0219 Video Player Overlay Persist Settings [HELD(prop. R2)]; ODM-0349 Stream [HELD(prop. R2)]; ODM-0350 Stream [HELD(prop. R2)]; ODM-1101 Mute [HELD(prop. R2)]; ODM-1102 Rotate [HELD(prop. R2)]; ODM-1104 Custom speed [HELD(prop. R2)]; ODM-1106 Visual Boost [HELD(prop. R2)]; ODM-1108 Bg play [HELD(prop. R2)]; ODM-1109 Minimize [HELD(prop. R2)]; ODM-1110 Download [HELD(prop. R2)]; ODM-1111 Video info [HELD(prop. R2)]; ODM-1112 Jump to time [HELD(prop. R2)]; ODM-1118 Drag toolbar [HELD(prop. R2)]; ODM-1119 Report playback issue [HELD(prop. R2)]; ODM-1122 Stream using [HELD(prop. R2)]; ODM-1254 Media Playback [HELD(prop. R2)]; ODM-1116 Subtitle delay (milliseconds) [HELD(prop. R4)]; ODM-1117 Subtitle text color [HELD(prop. R4)]; A-0405 Media conversion and device casting [UNSCHEDULED(P4)]; B-0584 Quick Look preview [UNSCHEDULED(P4)]

**Settings › Notifications (expert, incl. sounds, overlay, widget)** (49): C-0142 Notification channels [R1a]; C-0145 Notification priority [R1a]; C-0146 Lock-screen visibility [R1a]; C-0147 Clear notifications on exit [R1a]; C-0148 Progress notification toggle [R1a]; C-0161 Completion sound [R1a]; C-0162 Custom completion tone [R1a]; C-0164 Vibration on completion [R1a]; C-0165 Vibration duration [R1a]; C-0166 Per-event sounds [R1a]; C-0195 Pop-up (toast) message after finishing [R1a]; C-0196 Silent mode during schedule [R1a]; C-0197 Audio stream for sounds [R1a]; C-0198 Intercept sound and vibration [R1a]; C-0201 Overlay statistics selection [R1b]; C-0202 Overlay colours [R1b]; C-0203 Overlay size and transparency [R1b]; C-0204 Overlay alignment and offsets [R1b]; C-0149 Finish notification toggle [R2]; C-0150 Pending notification toggle [R2]; C-0152 Selectable notification event types [R2]; C-0153 Hide notification when screen is off [R2]; C-0154 Notification update interval [R2]; C-0155 Opt-out of event / push notifications [R2]; C-0156 Launcher badge disabled [R2]; C-0163 Sound picker with search [R2]; C-0167 Sound event list: complete, failed, queue started, queue stopped [R2]; C-0168 Visual or sound notification type [R2]; TDM-0038 Notification Thumbnails [R2]; TDM-0058 On Notification Press action [R2]; C-0169 LED indicator and LED colour [R3]; C-0188 In-app notification centre [R3]; C-0190 Silent / gaming mode [R3]; C-0192 Third-party notification relays [R3]; ODM-0027 Disable download added/started/errored toast message [HELD(prop. R2)]; ODM-0057 Don't show individual download progress notifications if device screen is off [HELD(prop. R2)]; ODM-0059 Close the app when ... is clicked inside the notification [HELD(prop. R2)]; ODM-0060 Show progressbar in notification [HELD(prop. R2)]; ODM-0061 Show action buttons in individual notifications if combined notification mode is not used [HELD(prop. R2)]; ODM-0064 Show filename as title (combined notification non detailed mode) if single file is downloading [HELD(prop. R2)]; ODM-0065 Disable download added/started toast [HELD(prop. R2)]; ODM-0066 Clear notifications [HELD(prop. R2)]; ODM-0067 Show toast on error [HELD(prop. R2)]; ODM-0151 Apply changes [HELD(prop. R2)]; ODM-0156 Height of the window [HELD(prop. R2)]; ODM-0157 Text size [HELD(prop. R2)]; ODM-0469 Clear inactive notifications [HELD(prop. R2)]; ODM-1255 Information shown in window [HELD(prop. R2)]; C-0189 Configurable notification bubbles [UNSCHEDULED(P4)]

**Settings › Media and post-processing (expert)** (40): B-0336 Quick-download mode / Smart Mode [R2]; B-0338 Retry failed fetches [R2]; B-0340 Custom command templates [R2]; B-0341 Built-in terminal [R2]; B-0346 Custom post-processor arguments / extra flags per item [R2]; B-0365 Force merge with missing parts [R2]; B-0379 Keep fragments [R2]; B-0406 Edit metadata before download [R2]; B-0410 Split by chapters [R2]; B-0413 Metadata sidecar files [R2]; B-0414 Lyrics fetch and embed [R2]; B-0342 Config files, aliases and presets [R3]; B-0343 Simulate / JSON metadata dump [R3]; B-0344 Custom progress template [R3]; B-0345 Compatibility options [R3]; B-0367 MP4 instead of TS switch [R3]; B-0370 Track selection filters [R3]; B-0376 Binary merge vs remux modes [R3]; B-0378 Skip or abort on unavailable fragments [R3]; B-0408 Parse / replace metadata by regex [R3]; B-0411 Remove chapters by regex [R3]; B-0417 Comments download [R3]; B-0418 Container fixups [R3]; B-0280 Player-client selection [R4]; B-0281 Extractor arguments [R4]; B-0403 Embed thumbnail / cover art [R4]; B-0404 Save thumbnail as file [R4]; B-0405 Embed metadata tags [R4]; B-0407 Album-artist and playlist-as-album options [R4]; B-0409 Embed chapters [R4]; B-0412 Embed info JSON [R4]; B-0415 Internet shortcut files [R4]; B-0419 Concatenate playlist into one file [R4]; B-0420 SponsorBlock: mark segments as chapters [R4]; B-0421 SponsorBlock: remove segments [R4]; B-0422 SponsorBlock custom API URL [R4]; B-0423 Privacy-preserving segment lookup [R4]; B-0424 DeArrow and Return YouTube Dislike add-ons [R4]; ODM-0166 Media Settings [HELD(prop. R2)]; B-0416 Extended attributes [UNSCHEDULED(P4)]

**Browser › Userscripts manager** (38): B-0231 Userscript manager [R2]; B-0233 Real browser-extension support [R3]; ODM-0737 View [HELD(prop. R2)]; ODM-0738 Export [HELD(prop. R2)]; ODM-0739 Delete [HELD(prop. R2)]; ODM-0741 Copy source url [HELD(prop. R2)]; ODM-0742 Check for updates [HELD(prop. R2)]; ODM-0743 Manage permissions [HELD(prop. R2)]; ODM-0744 Search [HELD(prop. R2)]; ODM-0745 Help [HELD(prop. R2)]; ODM-0746 Sort [HELD(prop. R2)]; ODM-0747 Sort: Name asc [HELD(prop. R2)]; ODM-0748 Sort: Name desc [HELD(prop. R2)]; ODM-0749 Sort: Date added asc [HELD(prop. R2)]; ODM-0750 Sort: Date added desc [HELD(prop. R2)]; ODM-0751 Sort: Date updated asc [HELD(prop. R2)]; ODM-0752 Sort: Date updated desc [HELD(prop. R2)]; ODM-0753 Sort: Execution count asc [HELD(prop. R2)]; ODM-0754 Sort: Execution count desc [HELD(prop. R2)]; ODM-0755 Enable all [HELD(prop. R2)]; ODM-0756 Disable all [HELD(prop. R2)]; ODM-0757 Check for updates automatically [HELD(prop. R2)]; ODM-0758 Import [HELD(prop. R2)]; ODM-0759 Export [HELD(prop. R2)]; ODM-0760 Export all [HELD(prop. R2)]; ODM-0761 Delete [HELD(prop. R2)]; ODM-0762 Delete all [HELD(prop. R2)]; ODM-0764 Search [HELD(prop. R2)]; ODM-0765 Delete [HELD(prop. R2)]; ODM-0766 Filter [HELD(prop. R2)]; ODM-0767 Settings [HELD(prop. R2)]; ODM-0768 Newer logs [HELD(prop. R2)]; ODM-0769 Older logs [HELD(prop. R2)]; ODM-1086 Install from url [HELD(prop. R2)]; ODM-1087 Userscript sources [HELD(prop. R2)]; ODM-1089 Manage permissions [HELD(prop. R2)]; ODM-1092 Check for updates automatically [HELD(prop. R2)]; ODM-1093 Allow download without confirmation [HELD(prop. R2)]

**Browser › Bookmarks and history** (35): B-0182 Bookmarks [R1b]; B-0183 Bookmark folders with custom sort [R1b]; B-0186 Import / export bookmarks [R1b]; B-0187 Browsing history [R1b]; B-0184 Open all bookmarks in a folder [R2]; B-0185 Bookmark all tabs [R2]; B-0188 History multi-select and open in background tab [R2]; B-0189 Bookmarklets [R2]; ODM-0221 Exclude bookmarks from search suggestion [HELD(prop. R2)]; ODM-0222 Allow bookmarklets in search suggestion [HELD(prop. R2)]; ODM-0223 Bookmark item width to be used in bookmark page [HELD(prop. R2)]; ODM-0226 Delete all bookmarks [HELD(prop. R2)]; ODM-0571 Search [HELD(prop. R2)]; ODM-0572 Sort [HELD(prop. R2)]; ODM-0573 Sort: Date desc [HELD(prop. R2)]; ODM-0574 Sort: Date asc [HELD(prop. R2)]; ODM-0575 Sort: Name desc [HELD(prop. R2)]; ODM-0576 Sort: Name asc [HELD(prop. R2)]; ODM-0577 Filter [HELD(prop. R2)]; ODM-0578 Limit [HELD(prop. R2)]; ODM-0579 Select all [HELD(prop. R2)]; ODM-0580 Share [HELD(prop. R2)]; ODM-0581 Delete [HELD(prop. R2)]; ODM-0582 Open in new tab [HELD(prop. R2)]; ODM-0584 Open in incognito tab [HELD(prop. R2)]; ODM-0585 Copy link [HELD(prop. R2)]; ODM-0586 Clear History [HELD(prop. R2)]; ODM-0617 Open in new tab [HELD(prop. R2)]; ODM-0619 Open in incognito tab [HELD(prop. R2)]; ODM-0620 Copy link [HELD(prop. R2)]; ODM-0621 Share [HELD(prop. R2)]; ODM-0622 Delete [HELD(prop. R2)]; ODM-1141 Filter [HELD(prop. R2)]; ODM-1142 Limit [HELD(prop. R2)]; ODM-1143 Allow duplicate urls in Browsing History [HELD(prop. R2)]

**Settings › Automation (after-completion, rules, scripts)** (32): B-0632 Auto-add of intercepted downloads [R1a]; B-0640 Automatic actions after completion [R1a]; B-0642 Exit app on completion [R1a]; B-0653 Per-download on-completion options [R1a]; B-0654 Open file or folder automatically [R1a]; C-0184 Launch file automatically on completion [R1a]; A-0363 Watched folders [R1b]; A-0410 Completion hook after hash check [R2]; B-0644 Remove finished entries automatically [R2]; B-0633 Domain rules [R3]; B-0634 Packagizer rule engine [R3]; B-0635 Packagizer actions: folder, name, rename, move [R3]; B-0636 Packagizer actions: priority, extract, start, chunks [R3]; B-0637 Packagizer variables [R3]; B-0638 Link filter addon [R3]; B-0639 Restart failed downloads automatically [R3]; B-0651 Open a file or run a program [R3]; B-0652 Post-actions skipped on manual stop [R3]; B-0655 E-mail notification on completion [R3]; B-0656 Push notification services [R3]; B-0678 Folder Watch with job files [R3]; B-0679 Crawl-job fields [R3]; B-0680 Hot folder for link files [R3]; R-0025 Abort rule on maximum file size [R3]; N-100 Automation-app plug-in with budget and window conditions [R5+]; ODM-0051 Remove links after (n) days [HELD(prop. R2)]; ODM-0054 Switch off Wifi only after all downloads are finished [HELD(prop. R3)]; B-0646 Shutdown / sleep / hibernate [UNSCHEDULED(P4)]; B-0647 Shutdown per download and per queue with cancellable warning [UNSCHEDULED(P4)]; B-0650 Force processes to terminate [UNSCHEDULED(P4)]; B-0657 Growl notifications [UNSCHEDULED(P4)]; B-0659 Grabber completion actions [UNSCHEDULED(P4)]

**Browser › Reader, saved pages and text viewer** (29): B-0478 Page to PDF [R2]; B-0480 Reader-mode text extraction [R2]; B-0471 Single-file HTML page [R3]; B-0473 Annotate before saving [R3]; B-0476 MHTML web archive [R3]; B-0477 WARC capture [R3]; B-0479 Full-page screenshot [R3]; B-0481 Multi-format snapshot bundle [R3]; B-0470 Save page offline [R4]; B-0472 Auto-save pages [R4]; ODM-0563 View [HELD(prop. R2)]; ODM-0565 View in browser [HELD(prop. R2)]; ODM-0566 View live page [HELD(prop. R2)]; ODM-0567 Edit [HELD(prop. R2)]; ODM-0568 Delete [HELD(prop. R2)]; ODM-0569 Share [HELD(prop. R2)]; ODM-0698 Select all [HELD(prop. R2)]; ODM-0703 Search [HELD(prop. R2)]; ODM-0704 Save [HELD(prop. R2)]; ODM-0705 Text size [HELD(prop. R2)]; ODM-0706 Word wrap [HELD(prop. R2)]; ODM-0770 Search [HELD(prop. R2)]; ODM-0772 Invert color [HELD(prop. R2)]; ODM-0773 Text size [HELD(prop. R2)]; ODM-0774 Text color [HELD(prop. R2)]; ODM-0775 Reset text color & size [HELD(prop. R2)]; ODM-0776 Save [HELD(prop. R2)]; B-0474 Self-extracting ZIP page [UNSCHEDULED(P4)]; B-0475 Proof of existence and cloud upload of saved pages [UNSCHEDULED(P4)]

**Browser › Overflow menu** (28): ADM-0391 Browser: Copy link [R1b]; B-0208 Desktop mode [R1b]; B-0252 Dark mode for web pages [R1b]; B-0255 JavaScript toggle and block images [R1b]; B-0248 Reader mode [R2]; B-0249 Read page aloud [R2]; B-0250 Page translation [R2]; B-0251 Print page [R2]; B-0253 Find in page [R2]; B-0254 Reverse image search [R2]; B-0256 Forced interactions [R2]; ODM-0385 Exit Browser [HELD(prop. R2)]; ODM-0388 Add domain to whitelist [HELD(prop. R2)]; ODM-0389 Remove domain from whitelist [HELD(prop. R2)]; ODM-0400 Return to 1DM+ [HELD(prop. R2)]; ODM-0408 Copy link [HELD(prop. R2)]; ODM-0409 Add to Homescreen [HELD(prop. R2)]; ODM-0411 Force context menu (long press) [HELD(prop. R2)]; ODM-0414 Hosts & filters [HELD(prop. R2)]; ODM-0416 Settings [HELD(prop. R2)]; ODM-0418 Read webpage aloud [HELD(prop. R2)]; ODM-0424 Open in App [HELD(prop. R2)]; ODM-0425 Block Images [HELD(prop. R2)]; ODM-0426 Ask before opening new tabs [HELD(prop. R2)]; ODM-0427 Save open tabs and restore on next launch [HELD(prop. R2)]; ODM-0430 Share link to browser [HELD(prop. R2)]; ODM-0433 Copy all tab links [HELD(prop. R2)]; ODM-1333 Add to Homescreen [HELD(prop. R2)]

**Link grabber (download all links on page)** (26): B-0047 Add all links inside selected text [R2]; B-0048 "Download all links" on a page with filter dialog [R2]; B-0131 Page-level link grabber [R2]; B-0132 Grabber: multiple start URLs, recursion level, thread count [R2]; B-0133 Grabber: regex search, size filter, export links [R2]; B-0134 Cloud folder expansion in grabber [R2]; B-0135 Open a tab for all links [R2]; B-0136 Magnet links from page preview [R2]; B-0138 Deep analyse of arbitrary pages [R2]; B-0150 Sub-folder by package [R2]; B-0152 Save all images on a page [R2]; TDM-0201 Iframe content scan [R2]; TDM-0205 Grabber limit and error notices [R2]; B-0137 LinkGrabber staging area [R3]; B-0139 Crawler thread pool [R3]; B-0140 Crawler retry tasks by error type [R3]; B-0141 LinkCrawler rules (five types) [R3]; B-0142 Direct-HTTP acceptance policy [R3]; B-0143 Auto-confirm and auto-start of grabbed links [R3]; B-0144 Offline package and Various package [R3]; B-0145 Archive packagizer [R3]; B-0146 Split package by hoster [R3]; B-0147 File-name correction across split parts [R3]; B-0148 LinkGrabber filters (permanent exclusion) [R3]; B-0149 Views (quick filters) [R3]; B-0151 Mass selection with reusable filters [R3]

**Row actions sheet (long-press menu)** (26): A-0518 Force download (bypass the limit) [R1a]; ADM-0042 Download context menu / action bar: Options [R1a]; B-0579 Open with preferred app [R1a]; C-0063 Long-press opens context menu [R1a]; C-0081 Item context menu [R1a]; C-0082 Open / Open with / Open folder [R1a]; C-0083 Share file and share link [R1a]; C-0084 Copy link [R1a]; C-0085 Redownload / restart [R1a]; C-0124 Stop-or-force prompt for queued items [R1a]; A-0058 Re-download if the file changed ("check for update") [R2]; A-0099 Hash-check-only mode [R2]; A-0371 Force start [R2]; C-0462 Hand-off to another downloader [R2]; FDM-0032 Save and complete [R2]; FDM-0033 Abort (running file operation) [R2]; FDM-0039 Report problem (failed download) [R2]; A-0549 Exclude from queue [R3]; A-0550 Start options per item [R3]; B-0524 Join split files (.001 / HJSplit) [R3]; ODM-0508 Open [HELD(prop. R2)]; ODM-0524 Redownload with additional options [HELD(prop. R2)]; ODM-0525 Copy download link [HELD(prop. R2)]; ODM-0526 Copy download link [HELD(prop. R2)]; ODM-0720 Copy magnet link [HELD(prop. R2)]; ODM-0721 Save torrent file [HELD(prop. R2)]

**Settings › Backup and restore** (25): ADM-0407 Settings > Data: successfully saved — successfully loaded — error saving — error loading [R1a]; C-0357 Settings and profile export / import [R1a]; C-0366 Android system backup [R1a]; A-0062 Session list backups [R2]; C-0346 Selective export / import of data [R2]; C-0349 Selective restore [R2]; C-0350 Scheduled / automatic backups [R2]; C-0351 Backup Wi-Fi and retention rules [R2]; C-0352 Backup to clipboard [R2]; C-0355 Export / import download list as JSON [R2]; A-0500 Portable session file [R3]; C-0356 Export / import lists in own format and from other managers [R3]; A-0499 Cloud backup and restore of app data [R4]; N-075 Rule and settings passport by QR [R5+]; ODM-0570 Reset configurations [HELD(prop. R2)]; ODM-1035 Run automatically [HELD(prop. R2)]; ODM-1036 Interval (hours) [HELD(prop. R2)]; ODM-1037 Backups to keep [HELD(prop. R2)]; ODM-1038 Wifi only [HELD(prop. R2)]; ODM-1041 Delete Backups [HELD(prop. R2)]; ODM-1043 Save all settings [HELD(prop. R2)]; ODM-1044 Select providers to reset [HELD(prop. R2)]; ODM-1046 Backup file associations (.1dmbak, .idmbak, .1dmpw, .1dmus) [HELD(prop. R2)]; ODM-1047 Export settings [HELD(prop. R2)]; ODM-1272 Sync settings [HELD(prop. R2)]

**Repository browser (models, datasets, releases, DOI)** (21): A-0213 Git clone / fetch [R3]; A-0214 Git LFS [R3]; A-0215 OCI / Docker registry pulls [R3]; A-0216 Package registries [R3]; R-0065 arXiv API search and PDF fetch with pacing [R4]; R-0066 Zenodo records API with rate-limit handling and MD5 checksums [R4]; R-0067 OAI-PMH harvesting of repository metadata [R4]; R-0068 Zenodo OAI-PMH endpoint with DCAT distribution links [R4]; R-0069 DOI resolution with content negotiation for metadata [R4]; R-0070 Legal open-access copy lookup by DOI (Unpaywall API) [R4]; R-0071 Hugging Face Hub repository download with file patterns, revision pinning and dry run [R4]; R-0073 Kaggle API dataset and competition download with token [R4]; R-0074 GitHub Releases API: list assets, direct asset download, published SHA-256 digest [R4]; R-0075 PyPI JSON API file list with digests and yanked flag [R4]; R-0076 Internet Archive item metadata API with per-file checksums [R4]; R-0077 Internet Archive download by item and file name with alternative servers [R4]; R-0078 OPDS 1.2 catalogue client with acquisition-type filtering [R4]; R-0079 Course-material download from learning platforms through their official interfaces [R4]; R-0080 Open-data portal client (dataset search and resource download) [R4]; R-0081 Forum thread attachment harvest through official forum APIs [R4]; N-047 Model and dataset repository mode [R5+]

**Quick options sheet (speed limiter, modes)** (20): ADM-0066 Options drawer (quick settings): Notifications [R1a]; ADM-0067 Options drawer (quick settings): Options [R1a]; ADM-0069 Options drawer (quick settings): Interface [R1a]; C-0067 Left drawer with quick options [R1a]; C-0068 Live speed graph in drawer [R1a]; C-0210 Quick dark-theme toggle in drawer [R1a]; C-0343 Live limit change while downloading [R1a]; A-0389 Left-menu quick torrent options [R1b]; A-0113 Speed presets / traffic modes [R2]; A-0123 One-click temporary throttle ("Snail mode") [R2]; C-0320 Quick-options favourites [R2]; C-0342 Speed mode presets [R2]; C-0344 Speed limiter on/off switch [R2]; A-0116 Limiter applied per download (not aggregate) [R3]; A-0117 Limiter "always turn on at start" [R3]; A-0119 Pause mode as trickle throttle [R3]; A-0120 Named speed-limit profiles [R3]; A-0373 Pause / resume whole session [R3]; N-031 Polite mode driven by latency [R5+]; ODM-0147 Apply speed limit to all [HELD(prop. R2)]

**Subscriptions and feeds (RSS, channels, podcasts)** (19): B-0492 Podcast subscription [R2]; FLD-0071 Regex filter for feed items [R2]; FLD-0074 Feed refresh interval [R2]; TTL-0062 RSS refresh interval [R2]; A-0217 Podcast / RSS enclosures [R3]; A-0398 RSS auto-download (broadcatching) [R3]; B-0677 Generic feed watch that queues enclosures [R3]; FLD-0072 Per-feed storage path [R3]; FLD-0075 Remove old feed items [R3]; TTL-0066 Export / import feeds [R3]; A-0197 NZB automation (RSS, indexer search) [R4]; B-0320 Observe sources / subscriptions [R4]; B-0321 Future uploads only [R4]; B-0322 Sync with source [R4]; B-0323 Retry missing downloads of a source [R4]; B-0330 Download archive [R4]; B-0332 Recommendations and personal feeds [R4]; N-053 Watch any source within a budget [R5+]; A-0400 Publishing feeds [UNSCHEDULED(P4)]

**Browser › Site permissions** (17): B-0245 Site logins scoped by URL path [R2]; B-0246 Per-site browser permissions [R2]; B-0247 Per-site display settings [R2]; ODM-0170 Website permissions [HELD(prop. R2)]; ODM-0257 Camera access [HELD(prop. R2)]; ODM-0258 Microphone access [HELD(prop. R2)]; ODM-0259 Location Access [HELD(prop. R2)]; ODM-0260 Camera access (Incognito) [HELD(prop. R2)]; ODM-0261 Microphone access (Incognito) [HELD(prop. R2)]; ODM-0262 Location Access (Incognito) [HELD(prop. R2)]; ODM-0263 Allow sites to open new windows [HELD(prop. R2)]; ODM-0264 Allow website to open external apps [HELD(prop. R2)]; ODM-0265 Allow website to open preview dialog [HELD(prop. R2)]; ODM-0699 Search [HELD(prop. R2)]; ODM-0701 Search [HELD(prop. R2)]; ODM-0702 Delete [HELD(prop. R2)]; ODM-1150 Use browser setting [HELD(prop. R2)]

**Browser › Tab switcher** (17): B-0171 Close all tabs [R1b]; B-0177 Remember tabs on exit [R1b]; B-0178 Open link in new or background tab [R1b]; B-0172 Tab drawer with drag reorder [R2]; B-0173 Clone tab [R2]; B-0174 Multi-select and range-select tabs [R2]; B-0175 Frozen tabs [R2]; B-0176 Reopen closed tabs / undo close [R2]; B-0179 Paste-and-go [R2]; B-0180 Swipe on address bar to switch tabs [R2]; B-0181 Multi-window and tablet toolbar [R2]; ODM-0494 Manage open tabs [HELD(prop. R2)]; ODM-1139 Clone Tab [HELD(prop. R2)]; ODM-1159 Url stack [HELD(prop. R2)]; ODM-1160 Load all lazy tabs [HELD(prop. R2)]; ODM-1161 CPU: %s RAM: %s Open Tabs: %s [HELD(prop. R2)]; ODM-1162 Max Tabs Reached [HELD(prop. R2)]

**Archive extraction (password, progress)** (16): B-0508 Auto-extract after download [R3]; B-0509 Supported archive formats [R3]; B-0510 RAR / RAR5 extraction [R3]; B-0511 Multi-part archives [R3]; B-0512 Archive password [R3]; B-0513 Password list with auto-try [R3]; B-0514 Delete archives after extraction [R3]; B-0515 Custom extraction path and sub-folder pattern [R3]; B-0516 Deep extraction [R3]; B-0517 Do-not-extract file blacklist [R3]; B-0518 Extraction overwrite policy and CPU priority [R3]; B-0519 Extraction queue and progress [R3]; B-0520 ZIP preview and extract during download [R3]; B-0521 Archive creation [R3]; B-0523 Skip recovery volumes [R3]; N-044 Multi-volume archive doctor [R5+]

**Desktop / companion browser integration settings** (16): B-0057 Desktop extension sends links to the phone app [R2]; B-0045 Force / prevent capture keys [R3]; B-0046 Context menu "Download with ..." [R3]; B-0050 Floating panel for selected links [R3]; B-0051 Site exclusion list for capture [R3]; B-0052 Address exceptions list [R3]; B-0054 Local listener port for extension hand-off [R3]; B-0055 Embedded extension API with confirmation and hints [R4]; B-0039 Browser extension / integration module [UNSCHEDULED(P4)]; B-0040 Automatic takeover of browser downloads [UNSCHEDULED(P4)]; B-0041 Advanced (network-level) capture from any application [UNSCHEDULED(P4)]; B-0042 Add Browser button for custom browsers [UNSCHEDULED(P4)]; B-0043 Per-browser enable/disable [UNSCHEDULED(P4)]; B-0044 IE click-monitor module [UNSCHEDULED(P4)]; B-0049 Customisable browser context-menu items [UNSCHEDULED(P4)]; B-0053 Native messaging launches the app [UNSCHEDULED(P4)]

**Duplicate / file-exists dialog** (16): A-0136 Duplicate link policy [R1a]; A-0148 File-exists conflict policy [R1a]; B-0087 Duplicate-link dialog on add [R1a]; B-0556 Already-downloaded warning [R1a]; C-0123 Open-or-download-again prompt [R1a]; B-0557 Replace duplicate downloads [R2]; B-0561 History clean-up: remove duplicates and deleted [R2]; C-0287 Automatic renaming on name collision [R2]; C-0288 Replace-file prompt [R2]; ODM-0990 Do you want to add trackers to existing download? [R2]; B-0558 Prevent duplicates by URL, config or archive [R3]; B-0560 Duplicate detection by content hash [R3]; N-024 Pre-download duplicate guard by digest and fingerprint [R5]; ODM-0023 Automatically rename file and start/add download if download with same file name exists but the size is different [HELD(prop. R2)]; ODM-0885 Redownload file and remove old download link [HELD(prop. R2)]; ODM-0888 Add anyway [HELD(prop. R2)]

**Remote servers (control other clients)** (16): A-0461 aria2 remote client (JSON-RPC) [R3]; A-0462 Multiple server profiles [R3]; A-0463 Remote connection methods [R3]; A-0465 Remote notification service [R3]; A-0466 DirectDownload from server to phone [R3]; A-0467 qBittorrent remote (WebAPI v2) [R3]; A-0468 Transmission remote (RPC) [R3]; A-0469 Synology Download Station remote [R3]; A-0470 MyJDownloader remote [R3]; A-0471 MyJDownloader direct connection modes [R3]; A-0472 Remote extraction and account management [R3]; A-0473 Deluge remote [R3]; A-0474 NZBGet / SABnzbd remote [R3]; A-0475 Remote start on PC from Android app [R3]; A-0476 Remote download to NAS / router / PC [R3]; A-0477 Hand-off of torrents to another client [R3]

**Folder picker** (15): C-0248 Folder picker with new-folder [R1a]; C-0250 Recent and favourite folders [R1a]; C-0251 Save as default from dialog [R1a]; C-0270 SD-card button in path pickers [R1a]; C-0271 System folder picker (SAF) [R1a]; FLD-0013 Show hidden files/folders [R2]; ODM-0361 Search [HELD(prop. R2)]; ODM-0362 Sort [HELD(prop. R2)]; ODM-0363 Sort: Date desc [HELD(prop. R2)]; ODM-0364 Sort: Date asc [HELD(prop. R2)]; ODM-0365 Sort: Name desc [HELD(prop. R2)]; ODM-0366 Sort: Name asc [HELD(prop. R2)]; ODM-0367 Sort: Size desc [HELD(prop. R2)]; ODM-0368 Sort: Size asc [HELD(prop. R2)]; ODM-0369 Create folder [HELD(prop. R2)]

**Import / export links** (15): B-0118 Import screen tools: Stop, Sorting, Delete duplicates [R1a]; B-0120 Export links / downloads to a text file [R1a]; B-0119 Import with download-location choice [R2]; B-0122 Import / export of the manager's own list file [R3]; B-0124 Import links from an HTML page or playlist file [R3]; B-0125 Input file with mirrors and per-URI options [R3]; B-0126 Deferred reading of huge input lists [R3]; B-0128 Extra container and import formats [R3]; B-0129 Auto-import and auto-open containers after download [R3]; B-0130 Bulk import from bookmarks, history, RSS and read-later exports [R3]; ODM-0611 Export links! [HELD(prop. R2)]; ODM-0921 Export all download links [HELD(prop. R2)]; ODM-0922 Export only selected download links [HELD(prop. R2)]; ODM-0923 Export file name as well [HELD(prop. R2)]; ODM-0924 Export download links to a text file [HELD(prop. R2)]

**Categories manager** (14): B-0551 Cataloguing by file type [R1a]; C-0258 Cataloging: folder per file type [R1a]; C-0259 Built-in category list [R1a]; C-0260 Custom categories with extension lists [R1a]; C-0262 Auto-categorise on add [R1a]; B-0553 Category rules by extension, URL pattern and site [R2]; B-0554 Auto-categorise with reset [R2]; C-0264 Reorder categories [R2]; C-0265 Reset categories to defaults [R2]; C-0266 Use category folder by default [R2]; C-0267 Multi-add save strategy [R2]; A-0360 Categories with save paths [R3]; C-0268 Categories with own limits [R3]; N-039 Learned filing and naming that keeps Arabic names [R5+]

**Playlist / channel picker** (14): B-0315 Playlist download [R4]; B-0316 Per-item playlist editing [R4]; B-0317 Bulk edit and sort of playlist items [R4]; B-0318 Single video or whole playlist prompt [R4]; B-0319 Channel download [R4]; B-0324 Date filters [R4]; B-0325 Match filters [R4]; B-0326 File-size limits for items [R4]; B-0327 Age limit [R4]; B-0328 Max downloads / break on existing [R4]; B-0329 Skip playlist after N errors [R4]; B-0334 M3U / IPTV channel lists [R4]; B-0335 Live TV channel catalogue [R4]; B-0333 Metadata-driven music matching [UNSCHEDULED(P4)]

**Torrent details › Files tab** (14): A-0344 Search and sort inside the file list [R1b]; A-0345 File and folder priorities [R2]; A-0346 Change selection and priority mid-download [R2]; A-0348 First and last piece priority [R2]; A-0349 Streaming while downloading [R2]; A-0350 Rename files inside a torrent [R2]; A-0351 Remove unselected files on completion [R2]; ODM-0709 Sort [HELD(prop. R2)]; ODM-0710 Sort: Default [HELD(prop. R2)]; ODM-0711 Sort: Name desc [HELD(prop. R2)]; ODM-0712 Sort: Name asc [HELD(prop. R2)]; ODM-0713 Sort: Size desc [HELD(prop. R2)]; ODM-0714 Sort: Size asc [HELD(prop. R2)]; ODM-0716 Sort: Progress asc [HELD(prop. R2)]

**Convert / post-process dialog** (12): B-0526 Remux container [R2]; B-0527 Transcode / convert format [R2]; FDM-0152 Destination-exists policy for conversion [R2]; FDM-0153 'Convert failed' dialog with the list of failed files [R2]; B-0375 Crop video [R3]; B-0528 Converter device presets [R3]; B-0529 Hardware transcode and edit on export [R3]; B-0530 FFmpeg command templates [R3]; X-0013 In-app FFmpeg installer [R3]; B-0374 Multi-cut with merge [R4]; ODM-0127 Merge files as ... files if audio/video conversion fails [HELD(prop. R2)]; B-0531 Sound editor add-on [UNSCHEDULED(P4)]

**Site-specific capture (gallery, comics, social)** (11): B-0484 Ugoira conversion [R3]; B-0485 Version compare of saved files [R3]; B-0486 Social-media profile saver [R3]; B-0487 Incremental profile sync [R3]; B-0289 WhatsApp Status and similar status saving [R4]; B-0482 Image gallery download [R4]; B-0483 Gallery filters and ranges [R4]; B-0488 Manga chapter download [R4]; B-0489 Comic archive output (CBZ / ZIP) [R4]; B-0490 Web serial to e-book with incremental update [R4]; B-0491 News / recipe-based e-book builder [R4]

**Storage manager (temp files, cleanup, recycle bin)** (11): A-0051 Continue a partial file started by another tool [R2]; C-0277 Storage info screen [R2]; C-0007 Recycled (trash) status view [R3]; N-011 Adopt orphaned partial files [R5+]; N-077 Storage forecast [R5+]; N-078 Cost-aware cleanup with a recycle bin [R5+]; N-079 Offload with verified restore [R5+]; N-080 Archive guard: scheduled scrub and optional parity [R5+]; N-081 Storage health check for fake or failing cards [R5+]; N-082 Tiered storage with a live index [R5+]; N-083 Catalogue of detached media [R5+]

**Log viewer and diagnostics export** (9): C-0435 Crash prompt asking for a video [R1a]; C-0419 Log directory setting [R2]; C-0420 Logger enabled on demand [R2]; C-0421 Log window and log levels [R2]; C-0422 Peer and DHT event logs [R2]; C-0428 Crash-report dialog with comment [R2]; R-0034 Per-transfer metrics report from a user template [R3]; X-0010 Log marker addon [R3]; C-0429 Plugin-defect status and error reports [R4]

**Settings › Data (expert: quotas and limits)** (9): A-0129 Auto-cancel large downloads [R1a]; A-0130 Data-usage optimisation options [R2]; FDM-0183 Validation of traffic settings [R2]; A-0126 Rolling download quota (N MB per M hours) [R3]; R-0012 Byte quota for an automatic batch [R3]; R-0043 Idle-bandwidth mode that yields to interactive traffic [R3]; ODM-1000 Wifi data [HELD(prop. R2)]; ODM-1002 Count data used by all applications instead of just %s [HELD(prop. R2)]; ODM-1003 Subscriber ID [HELD(prop. R3)]

**Transfer to another device (hand-off, LAN send)** (9): A-0497 Export / import an unfinished download [R3]; A-0502 LocalSend-compatible LAN transfer [R3]; A-0503 Nearby Connections transfer [R3]; A-0504 Wi-Fi Direct / hotspot HTTP file server [R3]; A-0505 Upload manager / file sharing [R3]; X-0024 Share installed apps offline [R3]; N-073 One-step hand-off of an unfinished download [R5]; N-071 Zero-storage pass-through [R5+]; N-074 Cooperative download across phones [UNSCHEDULED(P4)]

**Completion dialog / snackbar** (8): B-0587 Install APK after download [R1a]; B-0589 Split-APK / OBB installer [R2]; C-0160 Completion snackbar with Open [R2]; C-0183 Completion dialog toggle, global and per download [R2]; C-0185 Cancellable warning before post-download action [R2]; C-0187 Download confirmation popup toggle [R2]; C-0182 Download-complete dialog [R3]; C-0186 Silent mode (no dialogs) [R3]

**Delete confirmation dialog** (8): C-0086 Delete with downloaded file [R1a]; C-0205 Confirmation dialogs with "Don't ask again" [R1a]; A-0366 Safe torrent removal [R2]; C-0055 Batch delete with "delete files" option [R2]; C-0087 Delete options: list only, trash, permanent [R2]; FDM-0047 Delete-failure dialog: Try again / Ignore / Ignore all / Abort [R2]; FDM-0048 Extraneous-files warning when deleting a download folder [R2]; ODM-1022 Delete file(s) from storage as well [HELD(prop. R2)]

**Live stream recording sheet** (8): B-0389 Live stream recording [R2]; B-0391 Live from start [R2]; B-0392 Wait for scheduled video [R2]; B-0390 Live stream stop-and-save [R3]; B-0393 Live edge, DVR window and catch-up [R3]; B-0395 Record while playing [R3]; B-0394 Real-time merge while recording [UNSCHEDULED(P4)]; B-0396 Low-latency and platform options [UNSCHEDULED(P4)]

**Remote folder browser (open directory, FTP, SMB, cloud)** (8): A-0165 FTP site browser / recursive folder download [R3]; A-0171 SMB / CIFS [R3]; A-0219 DLNA / UPnP media-server pull [R3]; R-0037 Directory mirror between a server and local storage with segmented per-file transfer [R3]; R-0060 Sync safety options: immutable files and backup directory for overwritten items [R4]; N-055 Open directory and remote folder browser [R5+]; A-0172 NFS [UNSCHEDULED(P4)]; R-0038 FXP: direct server-to-server FTP transfer [UNSCHEDULED(P4)]

**Captcha / hoster prompt** (7): A-0456 Captcha dialogs [R3]; A-0457 Browser-based captcha solver [R3]; A-0459 Remote captcha solving / relay [R3]; A-0460 Captcha quality rules and skip logic [R3]; B-0718 Browser / WebView captcha solver [R3]; B-0722 Silent mode for captcha dialogs [R3]; B-0723 Interactive captcha handlers [R3]

**Edit download (existing item)** (7): A-0143 Manual URL replacement on an existing download [R1a]; C-0088 Edit download [R1a]; A-0146 Change URL / headers / proxy mid-download [R2]; R-0044 Download dependencies between tasks (start B only after A succeeds) [R2]; R-0045 Dependency failure policy (cancel, skip or hold dependants) [R2]; ODM-0522 Change settings [HELD(prop. R2)]; ODM-0912 Change settings [HELD(prop. R2)]

**Browser › Start page** (6): B-0257 Search engine choice [R1b]; B-0258 Start page shortcuts and voice search [R2]; B-0259 News feed and simple homepage switch [R2]; B-0260 In-browser search to download [R2]; ODM-1124 Shortcut tiles [HELD(prop. R2)]; ODM-1146 Select/Reorder shortcut items [HELD(prop. R2)]

**Settings › Privacy** (6): C-0382 Secure URL mode [R2]; C-0383 Incognito downloads [R2]; C-0384 Disable previews [R2]; C-0387 Usage-analytics toggle [R2]; C-0386 Clear add-URL history [R3]; ODM-0169 Privacy Settings [HELD(prop. R2)]

**Intercept / open-with card (download over other apps)** (5): B-0011 Download card drawn over the sharing app [R2]; B-0014 Keep download card on top (display over apps) [R2]; B-0020 Automatic interception of downloads started in other apps [R2]; B-0023 Special page mode for shared pages [R2]; B-0027 Cross-edition link hand-off [R2]

**Rename / move dialog** (5): C-0297 Rename [R1a]; C-0299 Change folder of an existing download [R1a]; C-0298 Move after download [R2]; ODM-0528 Copy/Move/Rename file(s) [HELD(prop. R2)]; ODM-1017 Copy file(s) [HELD(prop. R2)]

**Statistics detail and history** (5): C-0408 History sort, de-duplicate and redownload [R2]; C-0409 History search and multi-delete [R2]; C-0410 Clear history / delete downloaded files [R2]; C-0411 Database-backed history with stale-record cleanup [R2]; N-105 Device impact report [R5+]

**Link checker results** (4): A-0139 Link checker before download [R3]; B-0731 Bulk online-status check [R3]; B-0732 Colour-coded link checker [R3]; B-0734 Broken-link detection and recovery [R3]

**Search sources (torrent / video-site / catalogue search)** (4): A-0401 Cloud / video-site search integration [R3]; A-0408 Licensed content portal [R3]; B-0331 Search as input [R4]; A-0187 ed2k server search [UNSCHEDULED(P4)]

**Upload manager (resumable uploads)** (4): R-0061 tus 1.0.0 resumable upload client [R4]; R-0062 tus extensions: creation, expiration, checksum, termination, concatenation [R4]; R-0063 S3 multipart upload with resume by listing parts [R4]; R-0064 Google resumable upload session [R4]

**Browser › Login (HTTP auth) dialog** (3): ADM-0398 Browser: Authorization — username — password [R1b]; A-0290 Auth detection and 401/403 prompt [R2]; A-0291 Site login with 2FA [R3]

**Dangerous-file warning dialog** (3): C-0401 Dangerous file-type warning [R3]; C-0402 Private Space warning [R3]; N-062 Right-to-left spoof and masquerade guard [R5]

**Permission prompts (rationale dialogs)** (3): C-0372 Notification permission prompt [R1a]; C-0403 Storage permission prompt [R1a]; C-0275 All-files access option [R2]

**Rules editor (natural-language rules, simulator, rule packs)** (3): N-035 Natural-language rules in Arabic and English [R5+]; N-098 Rule simulator with history replay [R5+]; N-108 Signed community rule packs [R5+]

**Search results (download list)** (3): C-0042 Persistent search bar with find-next [R3]; C-0043 Regex search [R3]; N-076 Arabic-normalised full-text library search [R5+]

**Connection test** (2): C-0415 Test-connection button [R2]; C-0414 Connection test [R3]

**Expired-link refresh prompt** (2): A-0142 Refresh download address through the browser [R1a]; N-002 Re-capture recipe for expired links [R2]

**Link inbox** (2): B-0028 Saved links for later [R2]; N-033 Link inbox with zero-cost triage [R5]

**Create torrent** (1): A-0386 Torrent creation [R3]

**File manager** (1): C-0310 Built-in file manager [R2]

**Media library view** (1): TDM-0179 Media Library with categories [R2]

**Offline knowledge packs catalogue** (1): N-049 Offline knowledge packs catalogue, Arabic-first [R5+]

**Quit confirmation dialog** (1): FDM-0028 Quit warning listing operations that cannot be resumed [R2]

**Remote archive file picker** (1): N-025 Remote archive file picker on the phone [R5]

**Wear OS companion** (1): C-0465 Wear OS companion [R3]

**Web page link choice sheet** (1): TDM-0154 Web page URL choice: download HTML, open in browser or get files [R2]

## 5. Notes and limits

- Artboards were read as text (labels, aria-labels, placeholders); layout and visual states were not judged.
- `Feature_Prioritization.csv` was read once at the start of the audit (2,863 rows). Rows added later by another agent are not in this audit; re-run against the new file to pick them up.
- Classification of a row as BACKGROUND or USER-FACING is a judgement; borderline engine options exposed as settings by a competitor (for example aria2-style tuning) were counted as USER-FACING and put on Settings › Advanced.
- 1DM+ rows held pending DT-002 (HELD) are many small menu and settings items; they inflate the MISSING count for the browser, ad-block, page-resources and userscript artboards.

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
