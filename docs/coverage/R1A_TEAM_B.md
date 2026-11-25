# R1a team B coverage (engine, network, queues, capture, post-download, automation, innovations)

Scope: the 59 rows of `docs/R1A_COVERAGE.csv` (branch `r1a-inc3`) that were NOT DONE or PARTIAL (before increment 3) in categories A1, A2, A3, A5, A6, B1, B5, B6 and INNOVATION.

| | DONE | PARTIAL | NOT DONE |
|---|---|---|---|
| Before | 0 | 25 | 34 |
| After | 53 | 6 | 0 |

Support status (D-107): every row here is at most **Partially Supported** — logic is JVM-tested, nothing was run on a device or emulator in this increment.

## Rows still PARTIAL

- **A-0142** Refresh download address through the browser (P0): TaskToolsScreen: 'Get a new link in the browser' opens the source page, 'Use the copied link' calls refreshLink (same-file check). Missing: the built-in browser handing the new link back to the same task by itself (needs a :browser bridge message) — ALSO built by Team A in increment 3 (ui/inc3/ItemDialogs.kt LinkDialog → DownloadsApi.refreshLink (same-file check in the service)); two entry points now exist, the lead keeps one
- **A-0275** Browser-session cookies for login-required sites (P0): unchanged: browser hand-off passes the session headers; needs a device/emulator login-fixture test
- **B-0632** Auto-add of intercepted downloads (P0): Links intercepted from other apps (share / open with) are added without the editor when quick add is on. Missing: the built-in browser still asks (its dialog lives in :browser)
- **N-004** Self-healing block ledger for power cuts (P3): unchanged (P3): 2-slot CRC journal; no per-block checksum ledger
- **N-008** Survival self-test and kill forensics (P1): r1ab/KillForensics (ApplicationExitInfo, Android 11+) explained in Arabic with the fix step; survival self-test keeps the host for 2 minutes and reports pass/fail on return (ForensicsScreen). Missing: a real dummy transfer and per-brand steps
- **N-085** Screen-reader-complete experience (P3): see C-0467 (Team C); team-B screens use headings, labelled buttons, live regions and 48 dp targets

## All rows

| ID | Feature | Pri | Before | After | Evidence |
|---|---|---|---|---|---|
| A-0016 | Smart download toggle | P0 | NOT DONE | DONE | EngineOptions.splitMode SMART/CLASSIC → DownloadConfig.dynamicSplit (engine/TaskRunner.kt); setting in r1ab/AdvancedSettingsScreen.kt (expert) |
| A-0027 | Per-host rule set (threads, speed, credentials, UA) | P0 | PARTIAL | DONE | HostProfile (speed, User-Agent, user/password → Basic auth for that host only, stored encrypted): DownloadsRuntime.hostProfile/headersFor/effectiveTaskLimit; core HostMatch + test; editor in AdvancedSettingsScreen |
| A-0028 | Per-download "Downloading" options in Editor | P0 | PARTIAL | DONE | DownloadsExtrasApi.edit (r1ab/ExtrasApiImpl.kt: pause through the journal path, change, queue again); UI r1ab/TaskToolsScreen.kt EditOptions — ALSO built by Team A in increment 3 (ui/inc3/ItemDialogs.kt EditDownloadDialog → DownloadsApi.edit; downloads/EditRules.kt (Inc3LogicTest)); two entry points now exist, the lead keeps one |
| A-0065 | Maximum retries setting | P0 | PARTIAL | DONE | EngineOptions.maxRetries (exact count, 0 = none) → core RetryCount + TaskRunner.transient; test R1abRulesTest.retryCountIsExact |
| A-0085 | Pre-allocation ("create empty file") | P0 | NOT DONE | DONE | r1ab/Prealloc.kt (posix_fallocate) before the transfer; fallback = free-space check with margin, logged PREALLOC_FALLBACK |
| A-0091 | FAT32 4 GB limit error | P0 | NOT DONE | DONE | core Fat32 (fs type from /proc/mounts, 4 GiB rule) + TaskRunner refusal before the first byte with the message and fix; test fat32RefusesFourGigabytes. Limit: the working storage is checked (files are always published to primary shared storage) |
| A-0094 | Hash of finished file (MD5 / SHA-1 / SHA-256) | P0 | PARTIAL | DONE | EngineOptions.autoHash md5/sha1/sha256 computed at completion (TaskRunner step 3b), kept with the download, shown in TaskToolsScreen — ALSO built by Team A in increment 3 (HashDialog: MD5 / SHA-1 / SHA-256 of a finished file on demand (ListPlatform.hash)); two entry points now exist, the lead keeps one |
| A-0129 | Auto-cancel large downloads | P0 | NOT DONE | DONE | EngineOptions.maxSizeOnMobileBytes → core MobileSizeRule.REFUSE → task fails with the reason; starts on Wi-Fi; test sizeRulesOnMobileData |
| A-0142 | Refresh download address through the browser | P0 | PARTIAL | PARTIAL | TaskToolsScreen: 'Get a new link in the browser' opens the source page, 'Use the copied link' calls refreshLink (same-file check). Missing: the built-in browser handing the new link back to the same task by itself (needs a :browser bridge message) — ALSO built by Team A in increment 3 (ui/inc3/ItemDialogs.kt LinkDialog → DownloadsApi.refreshLink (same-file check in the service)); two entry points now exist, the lead keeps one |
| A-0143 | Manual URL replacement on an existing download | P0 | PARTIAL | DONE | TaskToolsScreen 'Enter a new link' → DownloadsApi.refreshLink; a different file is refused with a plain message — ALSO built by Team A in increment 3 (ui/inc3/ItemDialogs.kt LinkDialog (manual new link); details shows "Refresh link" for expired links); two entry points now exist, the lead keeps one |
| A-0050 | Control-file auto-save interval | P0 | PARTIAL | DONE | EngineOptions.checkpointSeconds (1–30, default 2) → DownloadConfig.checkpointIntervalMs |
| A-0078 | Lowest-speed limit (stall watchdog) | P0 | PARTIAL | DONE | EngineOptions.speedFloorBytesPerSecond / speedFloorWindowSeconds → TaskRunner.floorFor / DownloadConfig; test userSpeedFloorIsUsedUnlessALimitIsSet |
| A-0208 | file: and content: URIs | P0 | NOT DONE | DONE | Link-list files opened or shared as content:// / file:// are read through the content resolver (r1ab/BatchAddScreen.readLinkFile, manifest VIEW text/plain + SEND_MULTIPLE); .torrent was already handled |
| A-0223 | Wait for Wi-Fi above a file size | P0 | NOT DONE | DONE | EngineOptions.wifiAboveBytes → MobileSizeRule.WAIT_FOR_WIFI → task becomes Wi-Fi-only and waits (TaskRunner) |
| A-0246 | Per-download proxy | P0 | PARTIAL | DONE | Proxy choice per download in BatchAddScreen and TaskToolsScreen (TaskEdit.proxyName); fail-closed rule unchanged |
| A-0268 | Custom User-Agent for downloads | P0 | PARTIAL | DONE | EngineOptions.userAgent (global) → DownloadsRuntime.headersFor and the probe; core UserAgents.resolve + test |
| A-0269 | Mobile / desktop User-Agent choice | P0 | NOT DONE | DONE | Mobile / desktop presets (UserAgents.PRESETS) chosen in AdvancedSettingsScreen |
| A-0271 | User-Agent presets / switcher | P0 | NOT DONE | DONE | Preset switcher: app, mobile, desktop, Firefox, Safari, curl, Wget, custom |
| A-0272 | Custom request headers | P0 | PARTIAL | DONE | Free 'Name: value' header lines (core HeaderLines + test) in BatchAddScreen and TaskToolsScreen; HTTP_HEADERS bundle of the intent API — ALSO built by Team A in increment 3 (free "Name: value" headers in the add sheet and in edit (ListLogic.parseHeaderLines, tested)); two entry points now exist, the lead keeps one |
| A-0275 | Browser-session cookies for login-required sites | P0 | PARTIAL | PARTIAL | unchanged: browser hand-off passes the session headers; needs a device/emulator login-fixture test |
| A-0261 | TLS 1.3 and minimum TLS version | P0 | PARTIAL | DONE | EngineOptions.minTls 1.2 / 1.3 → OkHttp ConnectionSpec (DownloadsRuntime.http); TLS 1.0/1.1 never offered; handshake refusal explained (TaskRunner.explainTls + test) |
| A-0506 | Intent API to add a download | P0 | PARTIAL | DONE | ADM-compatible extras (ACTION_LIST_ADD with <line>/<info>, ACTION_LIST_PATH, HTTP_HEADERS, filename): core AdmIntentList + test, r1ab/R1ab.parse; always lands on the batch screen for confirmation |
| A-0514 | Separate concurrency cap on mobile data | P0 | NOT DONE | DONE | EngineOptions.maxParallelOnMobile → core ParallelCap in Scheduler.evaluate; test mobileCapAppliesOnlyOnMobileData |
| A-0518 | Force download (bypass the limit) | P0 | NOT DONE | DONE | TaskOptions.force at add time and the extra-slot cap (EngineOptions.forceExtraSlots, core ForceSlots + test) on top of main's DownloadsApi.forceStart / OverrideStore — ALSO built by Team A in increment 3 (DownloadsApi.forceStart; downloads/StartNow.kt OverrideStore; Scheduler skips the parallel limit for forced tasks; row m); two entry points now exist, the lead keeps one |
| A-0543 | Manual reorder of the queue | P0 | PARTIAL | DONE | Move up / down in TaskToolsScreen (DownloadsExtrasApi.moveBy); the order is the real start order and is stored in the database. Drag in the list is not built (buttons only) — ALSO built by Team A in increment 3 (row menu move up/down → DownloadsViewModel.move; ListLogic.moveTarget (ListLogicTest)); two entry points now exist, the lead keeps one |
| A-0544 | Move to top / bottom | P0 | PARTIAL | DONE | Move to top / to bottom in TaskToolsScreen (moveToTop / moveToBottom) — ALSO built by Team A in increment 3 (row menu move to top/bottom); two entry points now exist, the lead keeps one |
| B-0002 | Share multiple items (ACTION_SEND_MULTIPLE) | P0 | NOT DONE | DONE | ACTION_SEND_MULTIPLE filter on r1ab/R1abActivity; every link listed on the batch screen (R1ab.parse) |
| B-0008 | Share a web page to the built-in browser | P0 | PARTIAL | DONE | r1ab/BrowserShareActivity: share-sheet entry 'Open in PowerFast browser' |
| B-0015 | Disable link handler / Editor from system | P0 | NOT DONE | DONE | http(s) VIEW filters moved to activity-alias .LinkHandler; EngineOptions.linkHandlerEnabled switches the component (R1ab.applyLinkHandler) |
| B-0022 | Non-direct link opens in built-in browser | P0 | NOT DONE | DONE | AddSheet: an HTML answer shows the note and 'Open the page in the built-in browser' (R1ab.openInBrowser) |
| B-0029 | Background clipboard monitoring | P0 | PARTIAL | DONE | Platform-compliant form: a newly copied link is offered when the app comes to the front (R1ab.offerClipboard); setting 'Clipboard monitoring' explains the Android 10+ rule |
| B-0063 | Multi-line link entry (one link per line) | P0 | NOT DONE | DONE | BatchAddScreen multi-line field; core LinkLines (HTTP, HTTPS, magnet; invalid lines shown) + test |
| B-0067 | Quick auto-add without editor | P0 | NOT DONE | DONE | EngineOptions.quickAdd → R1ab.intercept / quickAdd adds with the defaults and shows a confirmation toast |
| B-0069 | Per-download destination folder | P0 | NOT DONE | DONE | TaskOptions.folder → Publisher.publish(sub) (MediaStore RELATIVE_PATH / legacy dir, contained in Download/PowerFast); core FolderNames + test. Folders outside Download/PowerFast belong to the storage rows (Team C) |
| B-0093 | Category picker and recent folders | P0 | NOT DONE | DONE | Category chips and recent folders in BatchAddScreen; 'save as the default folder' |
| B-0098 | Open page URL from editor | P0 | NOT DONE | DONE | 'Open the source page' in BatchAddScreen and TaskToolsScreen (TaskOptions.pageUrl / Referer) |
| B-0110 | Batch pattern downloader with * placeholder | P0 | NOT DONE | DONE | core BatchPattern.expandNumbers (* placeholder, zero-padded width) and inline [001-120]; PatternDialog; test |
| B-0111 | Letter ranges in batch patterns | P0 | NOT DONE | DONE | core BatchPattern.expandLetters and inline [a-f]; test |
| B-0118 | Import screen tools: Stop, Sorting, Delete duplicates | P0 | PARTIAL | DONE | BatchAddScreen tools: Stop (file read and add loop), Sort (original / link / name / site), Delete duplicates |
| B-0167 | Quick Settings tile as capture entry | P0 | NOT DONE | DONE | r1ab/CaptureTile (TileService) opens the add sheet, which pre-fills the copied link |
| B-0502 | On-demand hash calculation in details | P0 | NOT DONE | DONE | DownloadsExtrasApi.hash (progress, cancel) + HashSection in TaskToolsScreen — ALSO built by Team A in increment 3 (ui/inc3/ItemDialogs.kt HashDialog from the row menu and details); two entry points now exist, the lead keeps one |
| B-0541 | "Beautiful" file-name cleanup | P0 | NOT DONE | DONE | core NameBeautifier (URL encoding, tracking parameters, doubled extension; real extension kept) + test; EngineOptions.beautifyNames in DownloadsRuntime.resolveName |
| B-0551 | Cataloguing by file type | P0 | NOT DONE | DONE | EngineOptions.catalogByType → core Categories / FolderNames.resolve → type folder at publish; test |
| B-0587 | Install APK after download | P0 | PARTIAL | DONE | 'Install' in TaskToolsScreen hands the APK to the system installer (R1ab.installApk); explains and opens the install-unknown-apps permission; never automatic (core SafeOpen) |
| ADM-0303 | Settings > Scheduler: Close program — after stopping | P0 | NOT DONE | DONE | Scheduler emits scheduledStops when the schedule closes; EngineOptions.closeAfterScheduledStop → R1ab.exitApp (the host has already been released) |
| B-0595 | One-time or recurring schedule | P0 | PARTIAL | DONE | EngineOptions.windowDays → core WeeklyWindow (weekdays, midnight wrap) in Scheduler; simulated-week test |
| B-0620 | Battery low auto-stop | P0 | NOT DONE | DONE | r1ab/PowerMonitor + core PowerRule (pause below N % while not charging) in Scheduler; test |
| B-0621 | Download only when charging | P0 | NOT DONE | DONE | EngineOptions.onlyWhenCharging → PowerRule.NOT_CHARGING |
| B-0632 | Auto-add of intercepted downloads | P0 | NOT DONE | PARTIAL | Links intercepted from other apps (share / open with) are added without the editor when quick add is on. Missing: the built-in browser still asks (its dialog lives in :browser) |
| B-0640 | Automatic actions after completion | P0 | NOT DONE | DONE | EngineOptions.onComplete: open file / open folder / remove from list, plus sound and exit; runs once on success only (TaskRunner → ExtrasStore.completions → R1ab.onCompletion). 'Send' is not included |
| B-0642 | Exit app on completion | P0 | NOT DONE | DONE | EngineOptions.exitWhenAllDone → R1ab.exitApp after the last completion |
| B-0653 | Per-download on-completion options | P0 | NOT DONE | DONE | TaskOptions.onComplete / TaskEdit.onComplete per download (BatchAddScreen, TaskToolsScreen) |
| B-0654 | Open file or folder automatically | P0 | NOT DONE | DONE | OPEN_FILE / OPEN_FOLDER; files that can run code are never opened automatically (core SafeOpen + test); works while the app is in front (Android background-start rule) |
| N-004 | Self-healing block ledger for power cuts | P3 | PARTIAL | PARTIAL | unchanged (P3): 2-slot CRC journal; no per-block checksum ledger |
| N-006 | Trickle mode for very slow links | P1 | NOT DONE | DONE | core Trickle + TaskRunner: one connection, watchdog off, checkpoint every 256 KiB / 1 s, no dynamic split; AUTO from the measured speed of the previous run; test |
| N-008 | Survival self-test and kill forensics | P1 | PARTIAL | PARTIAL | r1ab/KillForensics (ApplicationExitInfo, Android 11+) explained in Arabic with the fix step; survival self-test keeps the host for 2 minutes and reports pass/fail on return (ForensicsScreen). Missing: a real dummy transfer and per-brand steps |
| N-084 | Arabic-first interface engineering | P3 | PARTIAL | DONE | Digit style choice (EngineOptions.numerals → Fmt.arabicDigits, core Numerals + test); Arabic-Indic digits accepted in number fields |
| N-085 | Screen-reader-complete experience | P3 | PARTIAL | PARTIAL | see C-0467 (Team C); team-B screens use headings, labelled buttons, live regions and 48 dp targets |
| N-086 | Simple and expert modes with bundled searchable Arabic help | P3 | NOT DONE | DONE | Simple mode default with 'Expert mode' switch (AdvancedSettingsScreen); bundled searchable help in Arabic and English (r1ab/HelpScreen.kt, core HelpSearch + test); R1ab.helpIntent(topic) opens a paragraph (linking it from the error card is wiring for the lead) |
