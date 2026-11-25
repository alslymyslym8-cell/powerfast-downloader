# R1a coverage audit (343 scope rows, 132 artboards)

Source of the rows: `r1a/R1a_scope.csv` (branch `project-docs`). Each row was checked against the code of this branch.

Meaning of the words: **DONE** = the behaviour is in the code (pure logic has unit tests where noted). **PARTIAL** = part of the row works; the evidence column says what is missing. **NOT DONE** = nothing for this row yet.

Under D-107 none of these rows is called "Fully Supported": no row here has an emulator or device test from this increment. DONE means "built", not "verified on a device".

## Totals

| Status | Before increment 3 | Now |
|---|---|---|
| DONE | 139 | 139 |
| PARTIAL | 70 | 70 |
| NOT DONE | 134 | 134 |
| Total | 343 | 343 |

## By priority (now)

| Priority | DONE | PARTIAL | NOT DONE |
|---|---|---|---|
| P0 | 138 | 66 | 132 |
| P1 | 1 | 1 | 1 |
| P3 | 0 | 3 | 1 |

## By category

| Category | Rows | DONE before | DONE now | PARTIAL now | NOT DONE now |
|---|---|---|---|---|---|
| A1 Download engine | 37 | 25 | 25 | 8 | 4 |
| A2 Protocols and sources | 2 | 1 | 1 | 0 | 1 |
| A3 Network | 16 | 8 | 8 | 5 | 3 |
| A5 Cloud, hosters, debrid, remote control and sync | 1 | 0 | 0 | 1 | 0 |
| A6 Queues and concurrency | 9 | 5 | 5 | 2 | 2 |
| B1 Link capture and adding downloads | 27 | 13 | 13 | 3 | 11 |
| B5 Post-download processing | 8 | 4 | 4 | 1 | 3 |
| B6 Scheduling and automation | 16 | 7 | 7 | 1 | 8 |
| C1 Main interface and download list | 96 | 42 | 42 | 16 | 38 |
| C2 Notifications, widgets, tiles, overlays and dialogs | 29 | 6 | 6 | 7 | 16 |
| C3 Appearance and personalisation | 20 | 8 | 8 | 4 | 8 |
| C4 File management and storage | 20 | 3 | 3 | 2 | 15 |
| C5 Settings and profiles | 21 | 6 | 6 | 7 | 8 |
| C6 Security and privacy | 9 | 5 | 5 | 1 | 3 |
| C7 Statistics, logs and diagnostics | 5 | 3 | 3 | 0 | 2 |
| C8 Platform integration and accessibility | 17 | 2 | 2 | 7 | 8 |
| C9 Monetisation and distribution | 3 | 0 | 0 | 1 | 2 |
| INNOVATION 01 Reliability & recovery | 4 | 1 | 1 | 2 | 1 |
| INNOVATION 08 UX & accessibility | 3 | 0 | 0 | 2 | 1 |

## Rows still open (PARTIAL or NOT DONE)

| Id | Feature | Pri | Status | What is there / missing |
|---|---|---|---|---|
| A-0016 | Smart download toggle | P0 | NOT DONE | no smart-download toggle |
| A-0027 | Per-host rule set (threads, speed, credentials, UA) | P0 | PARTIAL | per-host connections only; no per-host speed/credentials/User-Agent |
| A-0028 | Per-download "Downloading" options in Editor | P0 | PARTIAL | options at add time only; no edit of an existing download |
| A-0065 | Maximum retries setting | P0 | PARTIAL | retry budget in minutes (Settings.retryBudgetMinutes), no retry-count setting |
| A-0085 | Pre-allocation ("create empty file") | P0 | NOT DONE | no pre-allocation option |
| A-0091 | FAT32 4 GB limit error | P0 | NOT DONE | no FAT32 4 GB check |
| A-0094 | Hash of finished file (MD5 / SHA-1 / SHA-256) | P0 | PARTIAL | hash computed only when an expected hash was given |
| A-0129 | Auto-cancel large downloads | P0 | NOT DONE | no auto-cancel size limit |
| A-0142 | Refresh download address through the browser | P0 | PARTIAL | DownloadsApi.refreshLink exists; no UI |
| A-0143 | Manual URL replacement on an existing download | P0 | PARTIAL | DownloadsApi.refreshLink exists; no UI |
| A-0050 | Control-file auto-save interval | P0 | PARTIAL | fixed checkpoint interval, no setting |
| A-0078 | Lowest-speed limit (stall watchdog) | P0 | PARTIAL | core SpeedFloorWatchdog with a fixed floor; no user setting |
| A-0208 | file: and content: URIs | P0 | NOT DONE | only http(s) links are accepted |
| A-0223 | Wait for Wi-Fi above a file size | P0 | NOT DONE | no size threshold for Wi-Fi |
| A-0246 | Per-download proxy | P0 | PARTIAL | AddRequest.proxyName exists; no UI |
| A-0268 | Custom User-Agent for downloads | P0 | PARTIAL | per-download User-Agent only; no global setting |
| A-0269 | Mobile / desktop User-Agent choice | P0 | NOT DONE | no mobile/desktop choice |
| A-0271 | User-Agent presets / switcher | P0 | NOT DONE | no presets |
| A-0272 | Custom request headers | P0 | PARTIAL | Referer, Cookie, User-Agent fields only |
| A-0275 | Browser-session cookies for login-required sites | P0 | PARTIAL | browser hand-off passes headers (integration/BrowserBridge.kt); not device-tested |
| A-0261 | TLS 1.3 and minimum TLS version | P0 | PARTIAL | platform/OkHttp default (TLS 1.2+1.3); no minimum-version setting |
| A-0506 | Intent API to add a download | P0 | PARTIAL | action ADD opens the sheet; no url/extras |
| A-0514 | Separate concurrency cap on mobile data | P0 | NOT DONE | no separate cap on mobile data |
| A-0518 | Force download (bypass the limit) | P0 | NOT DONE | no force start |
| A-0543 | Manual reorder of the queue | P0 | PARTIAL | DownloadsApi.move exists; no UI |
| A-0544 | Move to top / bottom | P0 | PARTIAL | DownloadsApi.move exists; no UI |
| B-0002 | Share multiple items (ACTION_SEND_MULTIPLE) | P0 | NOT DONE | no SEND_MULTIPLE filter |
| B-0008 | Share a web page to the built-in browser | P0 | PARTIAL | browser claims VIEW http(s) through an alias; no SEND target for pages |
| B-0015 | Disable link handler / Editor from system | P0 | NOT DONE | no switch to disable the link handler |
| B-0022 | Non-direct link opens in built-in browser | P0 | NOT DONE | HTML answer is reported only |
| B-0029 | Background clipboard monitoring | P0 | PARTIAL | clipboard read when the app opens (Android 10+ forbids background reads) |
| B-0063 | Multi-line link entry (one link per line) | P0 | NOT DONE | single link field |
| B-0067 | Quick auto-add without editor | P0 | NOT DONE | no quick add |
| B-0069 | Per-download destination folder | P0 | NOT DONE | one fixed folder |
| B-0093 | Category picker and recent folders | P0 | NOT DONE | no categories, no recent folders |
| B-0098 | Open page URL from editor | P0 | NOT DONE | no open-page action in the sheet |
| B-0110 | Batch pattern downloader with * placeholder | P0 | NOT DONE | no batch pattern |
| B-0111 | Letter ranges in batch patterns | P0 | NOT DONE | no batch pattern |
| B-0118 | Import screen tools: Stop, Sorting, Delete duplicates | P0 | PARTIAL | import removes duplicates; no sort/stop tools |
| B-0167 | Quick Settings tile as capture entry | P0 | NOT DONE | no tile |
| B-0502 | On-demand hash calculation in details | P0 | NOT DONE | no on-demand hash |
| B-0541 | "Beautiful" file-name cleanup | P0 | NOT DONE | sanitising only |
| B-0551 | Cataloguing by file type | P0 | NOT DONE | no categories |
| B-0587 | Install APK after download | P0 | PARTIAL | Open hands the file to the system chooser; the app never installs by itself |
| ADM-0303 | Settings > Scheduler: Close program — after stopping | P0 | NOT DONE |  |
| B-0595 | One-time or recurring schedule | P0 | PARTIAL | one-time start and a daily window; no weekly recurrence |
| B-0620 | Battery low auto-stop | P0 | NOT DONE | no battery rule |
| B-0621 | Download only when charging | P0 | NOT DONE | no charging rule |
| B-0632 | Auto-add of intercepted downloads | P0 | NOT DONE | browser always asks |
| B-0640 | Automatic actions after completion | P0 | NOT DONE |  |
| B-0642 | Exit app on completion | P0 | NOT DONE |  |
| B-0653 | Per-download on-completion options | P0 | NOT DONE |  |
| B-0654 | Open file or folder automatically | P0 | NOT DONE |  |
| ADM-0042 | Download context menu / action bar: Options | P0 | NOT DONE | no row menu |
| ADM-0066 | Options drawer (quick settings): Notifications | P0 | PARTIAL | settings screen only; no quick-options sheet |
| ADM-0067 | Options drawer (quick settings): Options | P0 | PARTIAL | settings screen only; no quick-options sheet |
| ADM-0069 | Options drawer (quick settings): Interface | P0 | PARTIAL | settings screen only; no quick-options sheet |
| ADM-0129 | Properties window: Category | P0 | NOT DONE | no category |
| ADM-0152 | Properties window: Download speed | P0 | NOT DONE | speed limit not shown |
| ADM-0153 | Properties window: Upload speed | P0 | PARTIAL | upload speed exists for torrents only (torrent details) |
| ADM-0155 | Properties window: Downloading | P0 | PARTIAL | network rule shown; no editable section |
| ADM-0156 | Properties window: Scheduler | P0 | NOT DONE | scheduled time not shown in properties |
| ADM-0157 | Properties window: After finishing | P0 | NOT DONE |  |
| ADM-0162 | Properties window: Starting time | P0 | NOT DONE | start time not stored |
| ADM-0167 | Properties window: User-Agent | P0 | NOT DONE | not shown |
| ADM-0168 | Properties window: Proxy | P0 | NOT DONE | not shown |
| C-0010 | Unified list for HTTP and torrent items | P0 | PARTIAL | torrents have their own tab; streams are a section in the list |
| C-0015 | Customisable card info | P0 | NOT DONE |  |
| C-0019 | Average vs exact speed display | P0 | NOT DONE |  |
| C-0020 | Size units style | P0 | NOT DONE |  |
| C-0021 | Speed unit: bits or bytes | P0 | NOT DONE |  |
| C-0026 | Sort keys: order, size, name, time, category | P0 | NOT DONE |  |
| C-0028 | Apply sorting to queue order | P0 | NOT DONE |  |
| C-0032 | Right drawer for filter and sort | P0 | NOT DONE |  |
| C-0033 | Filter by file type / category | P0 | NOT DONE |  |
| C-0036 | Filter by date added | P0 | NOT DONE |  |
| C-0054 | Delete all / Remove all | P0 | PARTIAL | select all + delete; no single command |
| C-0058 | Multi-link editor: Start all / Change all | P0 | NOT DONE |  |
| C-0060 | Clear finished / purge results | P0 | NOT DONE |  |
| C-0063 | Long-press opens context menu | P0 | PARTIAL | long-press starts selection; no menu |
| C-0067 | Left drawer with quick options | P0 | NOT DONE | no drawer (bottom navigation instead, approved artboards) |
| C-0068 | Live speed graph in drawer | P0 | NOT DONE |  |
| C-0070 | Bottom toolbar (can be switched off) | P0 | PARTIAL | bottom bar, cannot be switched off |
| C-0071 | Floating add button (FAB) with off switch | P0 | PARTIAL | FAB, no off switch |
| C-0073 | "Buttons in menu" overflow | P0 | NOT DONE |  |
| C-0081 | Item context menu | P0 | NOT DONE |  |
| C-0082 | Open / Open with / Open folder | P0 | PARTIAL | Open only |
| C-0083 | Share file and share link | P0 | PARTIAL | share link only |
| C-0085 | Redownload / restart | P0 | PARTIAL | retry for failed/cancelled only |
| C-0088 | Edit download | P0 | NOT DONE |  |
| C-0096 | Hashes in properties with clipboard compare | P0 | NOT DONE |  |
| C-0100 | Per-download folder | P0 | NOT DONE |  |
| C-0105 | Header, referer, cookie and User-Agent fields | P0 | PARTIAL | Referer, Cookie, User-Agent; no free header |
| C-0121 | Additional statistics in rows | P0 | NOT DONE |  |
| C-0122 | Mark finished item whose file is missing | P0 | NOT DONE |  |
| C-0123 | Open-or-download-again prompt | P0 | NOT DONE |  |
| C-0124 | Stop-or-force prompt for queued items | P0 | NOT DONE |  |
| C-0125 | Move up / down / to top / to bottom | P0 | NOT DONE |  |
| C-0126 | Top bar at bottom | P0 | NOT DONE |  |
| C-0127 | Swap side menus | P0 | NOT DONE |  |
| C-0128 | Swap Exit and Browser buttons | P0 | NOT DONE |  |
| C-0129 | Main menu actions | P0 | PARTIAL | start all / stop all / search only |
| C-0130 | Tools section in drawer | P0 | NOT DONE |  |
| C-0131 | Per-download category | P0 | NOT DONE |  |
| C-0132 | Per-download flags and after-finishing action | P0 | NOT DONE |  |
| C-0133 | Remember these settings / Remember this folder | P0 | NOT DONE |  |
| C-0135 | Link badges and name auto-complete | P0 | PARTIAL | badges for size/resume; no name auto-complete |
| C-0138 | Shutdown / exit action in notification | P0 | NOT DONE |  |
| C-0143 | Notification command buttons: Add, Settings, Browser | P0 | NOT DONE |  |
| C-0145 | Notification priority | P0 | PARTIAL | through Android channel settings only |
| C-0146 | Lock-screen visibility | P0 | PARTIAL | through Android channel settings only |
| C-0147 | Clear notifications on exit | P0 | NOT DONE |  |
| C-0148 | Progress notification toggle | P0 | NOT DONE |  |
| C-0151 | Notifications for finished, queued and failed | P0 | PARTIAL | finished and failed notifications; no switches |
| C-0161 | Completion sound | P0 | PARTIAL | channel default sound |
| C-0162 | Custom completion tone | P0 | PARTIAL | through Android channel settings only |
| C-0164 | Vibration on completion | P0 | PARTIAL | through Android channel settings only |
| C-0165 | Vibration duration | P0 | NOT DONE |  |
| C-0166 | Per-event sounds | P0 | NOT DONE |  |
| C-0170 | Home-screen widget | P0 | NOT DONE |  |
| C-0171 | Quick Settings tile | P0 | NOT DONE |  |
| C-0184 | Launch file automatically on completion | P0 | NOT DONE |  |
| C-0193 | Statistics shown in service notification | P0 | PARTIAL | active count + speed of HTTP downloads only |
| C-0194 | Show command names | P0 | NOT DONE |  |
| C-0196 | Silent mode during schedule | P0 | NOT DONE |  |
| C-0197 | Audio stream for sounds | P0 | NOT DONE |  |
| C-0198 | Intercept sound and vibration | P0 | NOT DONE |  |
| C-0199 | Widget configuration | P0 | NOT DONE |  |
| C-0200 | Configurable tile actions | P0 | NOT DONE |  |
| C-0205 | Confirmation dialogs with "Don't ask again" | P0 | NOT DONE |  |
| ADM-0347 | Settings > Interface: Show in menu | P0 | NOT DONE |  |
| C-0210 | Quick dark-theme toggle in drawer | P0 | PARTIAL | theme in settings only |
| C-0219 | Toolbar colours | P0 | NOT DONE |  |
| C-0220 | Colour picker with presets and transparency | P0 | NOT DONE |  |
| C-0221 | Accent colour choice | P0 | NOT DONE |  |
| C-0235 | Community translation | P0 | NOT DONE |  |
| C-0239 | Tablet support | P0 | PARTIAL | phone layout stretches; no two-pane |
| C-0242 | Multi-window support | P0 | PARTIAL | resizable by default; not tested |
| C-0244 | Individual colour settings | P0 | NOT DONE |  |
| C-0245 | Coloured icons in menus and dialogs | P0 | NOT DONE |  |
| C-0246 | Permanent side menu on tablets | P0 | NOT DONE |  |
| C-0238 | Bidi-safe text and numeral choice | P0 | PARTIAL | bidi isolation yes; no numeral choice |
| ADM-0113 | Editor (add / edit download): Cataloging | P0 | NOT DONE |  |
| C-0247 | Default download folder | P0 | PARTIAL | fixed Download/PowerFast, shown read-only |
| C-0248 | Folder picker with new-folder | P0 | NOT DONE |  |
| C-0250 | Recent and favourite folders | P0 | NOT DONE |  |
| C-0251 | Save as default from dialog | P0 | NOT DONE |  |
| C-0256 | Separate torrent folder | P0 | PARTIAL | torrent folder picker exists in torrent UI |
| C-0258 | Cataloging: folder per file type | P0 | NOT DONE |  |
| C-0259 | Built-in category list | P0 | NOT DONE |  |
| C-0260 | Custom categories with extension lists | P0 | NOT DONE |  |
| C-0262 | Auto-categorise on add | P0 | NOT DONE |  |
| C-0269 | Save to SD card | P0 | NOT DONE |  |
| C-0270 | SD-card button in path pickers | P0 | NOT DONE |  |
| C-0271 | System folder picker (SAF) | P0 | NOT DONE |  |
| C-0297 | Rename | P0 | NOT DONE |  |
| C-0299 | Change folder of an existing download | P0 | NOT DONE |  |
| C-0302 | Track files deleted outside the app | P0 | NOT DONE |  |
| C-0307 | Clear old finished downloads automatically | P0 | NOT DONE |  |
| C-0316 | Settings sections map | P0 | PARTIAL | one settings page with groups; no section map or search |
| C-0322 | Autostart after boot | P0 | PARTIAL | BootReceiver always on; no switch |
| C-0327 | Exit options | P0 | NOT DONE |  |
| C-0328 | Exit on completion | P0 | NOT DONE |  |
| C-0333 | Keep screen on | P0 | NOT DONE |  |
| C-0336 | Site Manager (per-site profiles) | P0 | PARTIAL | host rules (connections) only |
| C-0339 | Connection-type profiles | P0 | NOT DONE |  |
| C-0345 | Backup and restore of downloads and settings | P0 | PARTIAL | JSON export + import of the queue; settings are not restored |
| C-0357 | Settings and profile export / import | P0 | PARTIAL | JSON export; no settings import |
| C-0358 | Reset / clear app data | P0 | NOT DONE |  |
| C-0359 | Help menu | P0 | NOT DONE |  |
| C-0361 | App info and policy page | P0 | PARTIAL | About + licences; no policy page |
| C-0363 | Auto-start downloads after adding | P0 | PARTIAL | per add (start paused); no default switch |
| C-0364 | Add new downloads to top or bottom | P0 | NOT DONE |  |
| C-0366 | Android system backup | P0 | NOT DONE | allowBackup=false on purpose (CR-1: Keystore-bound secrets) |
| ADM-0492 | About, help and purchase: https://advancedapp.kz/faq_en.htm — https:// | P0 | NOT DONE | no help/FAQ links (and none of ADM's endpoints are used) |
| C-0389 | Privacy policy and data-safety declaration | P0 | NOT DONE |  |
| C-0404 | Cleartext HTTP allowed | P0 | NOT DONE | no usesCleartextTraffic/network-security-config: http:// is refused by the platform default at targetSdk 36 |
| C-0370 | Permission wizard with reasons | P0 | PARTIAL | notification rationale only |
| C-0434 | Site-specific help message | P0 | NOT DONE |  |
| C-0435 | Crash prompt asking for a video | P0 | NOT DONE |  |
| C-0438 | Browser registered and removable as system browser | P0 | PARTIAL | browser alias handles http(s); role request not built |
| C-0440 | Extra scheme handlers: magnet, ftp, sftp | P0 | PARTIAL | magnet only (ftp/sftp are later releases) |
| C-0447 | Multi-item share (SEND_MULTIPLE) | P0 | NOT DONE |  |
| C-0451 | Intent: add a download | P0 | PARTIAL | action ADD without extras |
| C-0452 | Intent: target folder | P0 | NOT DONE |  |
| C-0453 | Intent: request headers | P0 | NOT DONE |  |
| C-0454 | Selectable as external downloader | P0 | PARTIAL | VIEW filters make it selectable; no documented API |
| C-0459 | Start-all / pause-all service actions | P0 | NOT DONE |  |
| C-0467 | Screen-reader (TalkBack) usability | P0 | PARTIAL | labels, headings, custom actions; no progress announcements |
| C-0470 | Battery-saver and battery-optimisation warnings | P0 | NOT DONE |  |
| C-0468 | Large text / OS font scale | P0 | PARTIAL | sp text and flow rows; no test |
| C-0471 | Background-survival guidance | P0 | NOT DONE |  |
| C-0473 | In-app updater | P0 | NOT DONE |  |
| C-0475 | Periodic update check with change list | P0 | NOT DONE |  |
| R-0110 | User-initiated data transfer job: stop reasons, user Stop and estimate | P0 | PARTIAL | UIDT job with estimate of HTTP tasks only |
| C-0508 | Separate legacy build line | P0 | NOT DONE | single build line (minSdk 26) |
| C-0511 | Store-policy exclusions | P0 | PARTIAL | distribution outside the store by decision; no written list in the app |
| C-0514 | Store fallback message | P0 | NOT DONE |  |
| N-004 | Self-healing block ledger for power cuts | P3 | PARTIAL | 2-slot CRC journal; no block ledger |
| N-006 | Trickle mode for very slow links | P1 | NOT DONE |  |
| N-008 | Survival self-test and kill forensics | P1 | PARTIAL | spikes app only |
| N-084 | Arabic-first interface engineering | P3 | PARTIAL | Arabic default, RTL, isolation; no numeral choice |
| N-085 | Screen-reader-complete experience | P3 | PARTIAL | see C-0467 |
| N-086 | Simple and expert modes with bundled searchable Arabic help | P3 | NOT DONE |  |

## Artboards

The design folder has 132 artboards. The ones below belong to R1a screens; the others (browser, torrent, media, remote, plug-ins, TV, Wear, vault, …) belong to R1b or later releases and were not audited here.

| Artboard | Before | Now | Evidence |
|---|---|---|---|
| Main.dc.html | DONE | DONE | ui/list/DownloadsScreen.kt |
| ListEnglish.dc.html | DONE | DONE | values-en |
| ListDark.dc.html | DONE | DONE | ui/theme/Theme.kt |
| ListLargeText.dc.html | PARTIAL | PARTIAL | flow layouts; no 200% test |
| ListExpert.dc.html | NOT DONE | NOT DONE | no expert list mode |
| AddSheet.dc.html | DONE | DONE | ui/add/AddSheet.kt |
| AddExpert.dc.html | PARTIAL | PARTIAL | advanced section; no folder, proxy, free headers |
| BatchAdd.dc.html | NOT DONE | NOT DONE |  |
| Details.dc.html | DONE | DONE | ui/details/DetailsScreen.kt |
| Properties.dc.html | PARTIAL | PARTIAL | properties inside details; fields missing |
| ErrorExplainer.dc.html | DONE | DONE | DetailsScreen ErrorExplainer |
| ExpiredLink.dc.html | NOT DONE | NOT DONE | no refresh-link UI |
| DuplicateDialog.dc.html | DONE | DONE | ui/common/Dialogs.kt |
| DeleteConfirm.dc.html | DONE | DONE | ui/common/Dialogs.kt |
| CompletionSnackbar.dc.html | DONE | DONE | AppRoot |
| CopiedLink.dc.html | PARTIAL | PARTIAL | clipboard link prefilled on open; no prompt card |
| RowMenu.dc.html | NOT DONE | NOT DONE |  |
| EditDownload.dc.html | NOT DONE | NOT DONE |  |
| RenameMove.dc.html | NOT DONE | NOT DONE |  |
| FilterSort.dc.html | NOT DONE | NOT DONE |  |
| QueueManager.dc.html | NOT DONE | NOT DONE |  |
| FolderPicker.dc.html | NOT DONE | NOT DONE |  |
| Categories.dc.html | NOT DONE | NOT DONE |  |
| ChecksumVerify.dc.html | PARTIAL | PARTIAL | verification of an expected hash only |
| Scheduler.dc.html | PARTIAL | PARTIAL | per-download time + daily window in settings |
| QuickOptions.dc.html | NOT DONE | NOT DONE |  |
| QuitConfirm.dc.html | NOT DONE | NOT DONE |  |
| Settings.dc.html | PARTIAL | PARTIAL | one page; no search, no simple/expert switch |
| SettingsExpert.dc.html | NOT DONE | NOT DONE |  |
| SettingsNetwork.dc.html | PARTIAL | PARTIAL | network rule, proxy, proxies, per-host |
| SettingsStorage.dc.html | PARTIAL | PARTIAL | read-only folder, low-space limit |
| SettingsNotifications.dc.html | PARTIAL | PARTIAL | link to Android settings only |
| SettingsInterface.dc.html | PARTIAL | PARTIAL | language, theme, dynamic colour |
| SettingsDataBackup.dc.html | PARTIAL | PARTIAL | import/export without password |
| SettingsPrivacy.dc.html | NOT DONE | NOT DONE |  |
| SettingsAutomation.dc.html | NOT DONE | NOT DONE |  |
| ImportExport.dc.html | PARTIAL | PARTIAL | MoreSettings import/export rows |
| Data.dc.html | NOT DONE | NOT DONE | no data-cost screen |
| Notifications.dc.html | PARTIAL | PARTIAL | progress/finished/failed notifications |
| WidgetTiles.dc.html | NOT DONE | NOT DONE |  |
| Permissions.dc.html | PARTIAL | PARTIAL | notification rationale |
| Onboarding.dc.html | NOT DONE | NOT DONE |  |
| Updates.dc.html | NOT DONE | NOT DONE | separate team (:updater) |
| PhoneUpdate.dc.html | NOT DONE | NOT DONE | separate team (:updater) |
| Help.dc.html | NOT DONE | NOT DONE |  |
| AboutLicences.dc.html | DONE | DONE | ui/settings/AboutScreen.kt |
| More.dc.html | PARTIAL | PARTIAL | More tab = settings |
| Tablet.dc.html | NOT DONE | NOT DONE |  |
| IntentCard.dc.html | NOT DONE | NOT DONE |  |
| LogViewer.dc.html | NOT DONE | NOT DONE | diagnostic report export only |
| DangerousFile.dc.html | NOT DONE | NOT DONE |  |
| Readiness.dc.html | NOT DONE | NOT DONE |  |
| Statistics.dc.html | NOT DONE | NOT DONE | not in R1a scope rows (C7 has 5 rows) |
| StorageManager.dc.html | NOT DONE | NOT DONE |  |
| SiteProfiles.dc.html | PARTIAL | PARTIAL | host rules text editor |

Artboards audited: 55 — DONE 10, PARTIAL 17, NOT DONE 28.

The full table with every row is `docs/R1A_COVERAGE.csv`.
