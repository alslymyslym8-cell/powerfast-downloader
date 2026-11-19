# Free Download Manager for Android 6.36.0.7132 — feature and settings inventory read from the APK

Package `org.freedownloadmanager.fdm`, versionCode 14265, minSdk 28, targetSdk 36, arm64-v8a only. Static reading only: nothing from the APK was executed.

## 1. How much of the interface was recovered

**Resources were decompressed; the strings fallback was not needed for the interface.**

- The app is Qt 6 / QML. Five Qt resource collections are embedded in `lib/arm64-v8a/libfdm_arm64-v8a.so` without the `qres` file header (tree, names and data arrays sit in `.rodata`). The name tables were located by checking the Qt name hash, the trees by matching name offsets. 1,174 files (16.4 MB) were extracted: 882 stored plain, 292 zlib-compressed, none zstd.
- **554 QML files were recovered as full source text** (no `qv4cdata` bytecode in the binary). 273 of them make up the Android interface (`qml_ui/mobile` 216, `qml_ui/common` 48, `qml_ui/bt` 9); the other 281 are the desktop interface, shipped in the APK but not loaded on a phone.
- **100 translation files** were parsed: 34 interface languages × 2 (main + torrents) and 32 Qt base files. The Arabic file holds 1,429 source strings with translations (the fullest file, Russian, holds 1,526) plus 32 torrent strings.
- `assets/android_rcc_bundle.rcc` is a valid `qres` v3 bundle but holds only Qt's own `qmldir` module files, no app content. `assets/www/interceptheader.html` is the script the built-in browser injects.
- The Java side (80 app classes in `classes.dex`: service, notifications, built-in browser, bookmarks, QR scanner, share targets) was mapped from class, method and string-constant tables.
- Native code was used for three things only: enum key names of `AppSettings`, `DmCoreSettings` and `AppFeatures` (Qt meta-object strings), library identification, and a disassembly of the 17 calls to `AppFeaturesManager::addFeature` to see which feature flags this build can switch on.

Share recovered, by my estimate: every screen, dialog, menu and translatable string of the mobile interface (459 distinct QML strings plus the C++-side strings in the translation files), and every option list and limit that is written in QML. What is **not** in resources is listed next.

### Rows by confidence

The inventory has 288 rows: 229 confirmed from APK resources, 22 confirmed from the manifest, 37 inferred from symbols, Java constants or loose strings.

## 2. What remains unverified

1. **Default values held in C++.** Defaults written in QML are known (theme System, batch cap 100, MP3 256 kbps, battery threshold 15 %, backup 3 hours). Defaults of engine settings are not: the Low / Medium / High speed and connection numbers, which switches start on, the partial-file suffix.
2. **Which feature flags are live at run time.** The disassembly shows this build can register Autorun, OpenFolder, AllowedNetworkTypesList, BrowsersIntegration, SystemNotifications, PreventOsAutoSleep, ComputerShutdown, BT, CreatePortableVersion, Battery, Plugins, RemoteControlClient, BuiltinWebBrowser, LocalDownloadManager, SubmitBugReport, ShareFile and Donate, and never registers Updates, FilesQuickLook, Telemetry, YT, SelfTest, RemoteControlServer, MarkOfTheWeb or the system-default-apps flags. Several of the registrations sit behind conditions I did not trace, and the enum numbering is assumed to start at 0.
3. **Video-site support.** HLS, fragment and FFmpeg merge code is present and the browser has "Download media", but which sites work was not tested. The desktop add-on system (Python / Deno based) has no page in the mobile interface; whether any add-on runs on Android is unknown. The YouTube flag is off in this build.
4. **Segment count per download.** The traffic settings cap connections in total and per server; no per-download thread setting exists in the interface and the engine's own maximum was not recovered.
5. **Notification details.** Texts and the two action buttons are confirmed; per-download notifications, completion notifications and their conditions are inferred from strings and setting keys.
6. **Built-in browser layout.** Menu items and behaviour come from Java constants and translations; the layout XML was not decoded, so toolbar button order is unknown, and history / forward controls beyond `showHistory` were not confirmed.
7. **Remote control.** The client side is confirmed; protocol, encryption strength and what the relay server sees were not analysed.
8. **Scheduler granularity** is whatever the time picker allows (minutes, by its hour / minute model); not checked on a device.
9. **Protocols.** libcurl lists many protocols; only HTTP, HTTPS, FTP and SFTP have interface evidence. Metalink was not found.
10. **Nothing was run**, so hidden-by-state items (for example menu entries that appear only for some download types) are described from their QML conditions only.

## 3. Manifest, components and third-party code

**Permissions (14):** INTERNET, ACCESS_NETWORK_STATE, WRITE_EXTERNAL_STORAGE, POST_NOTIFICATIONS, FOREGROUND_SERVICE, FOREGROUND_SERVICE_SPECIAL_USE, WAKE_LOCK, RECEIVE_BOOT_COMPLETED, CAMERA, RECORD_AUDIO, MODIFY_AUDIO_SETTINGS, BLUETOOTH, com.google.android.gms.permission.AD_ID, com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE. Not requested: MANAGE_EXTERNAL_STORAGE, REQUEST_INSTALL_PACKAGES, SYSTEM_ALERT_WINDOW, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, location, READ_MEDIA_*.

**Application flags:** allowBackup true, usesCleartextTraffic true, requestLegacyExternalStorage and preserveLegacyExternalStorage true, extractNativeLibs true, enableOnBackInvokedCallback false.

| Component | Exported | Process | Role |
|---|---|---|---|
| activity `MyActivity` (label FDM, launchMode singleInstance) | yes | main | Launcher; VIEW for http/https (any MIME), magnet, application/x-bittorrent (http, https, content), file://…\*.torrent, `fdm://`, http/https by 967 file extensions; SEND \*/\* (twice) |
| activity `WebViewActivity` | no | main, task `:webbrowser` | Built-in browser; internal SEND |
| activity `BookmarkActivity` | no | main | Browser bookmarks |
| activity `SendActivity` (label FDM) | yes | `:custom_activity` | Share target, text/plain |
| activity `SendToBrowserActivity` (label FDM Browser) | yes | `:custom_activity` | Share target that opens the built-in browser |
| activity `QRCodeScannerActivity` | no | main | QR scan for remote-control pairing |
| activity `ProcessPhoenix` | no | `:phoenix` | App restart helper |
| service `MyService` | no | `:service` | Download engine; foregroundServiceType specialUse (0x40000000) with a written justification; started with `-service` |
| service `MyService$NotificationActionService` | no | `:service` | Notification buttons `pauseAll`, `toggleSnail` |
| receiver `AutoStartBroadcastReceiver` | yes | main | BOOT_COMPLETED, QUICKBOOT_POWERON, ACTION_POWER_CONNECTED |
| receiver `MyAlarmReceiver` | yes | `:service` | Alarm that starts the service for scheduled downloads |
| provider `DownloadFileProvider`, `FileProvider` (qtprovider) | no | — | Read-only sharing / opening of downloaded files |
| Firebase / Google measurement services, receiver and init provider | no | — | Analytics |

No widget, Quick Settings tile, launcher shortcuts, SEND_MULTIPLE filter, ftp:// or sftp:// link filter, or Android TV (leanback) entry is declared.

**Third-party code found**

- Analytics: Google Analytics for Firebase (`com.google.firebase.analytics`, `com.google.android.gms.measurement`), Firebase Installations, Play services basement / tasks / stats / ads-identifier, Play install referrer permission. Firebase project id `free-download-manager-49ddb`.
- No advertising SDK, no Play Billing, no Crashlytics (the app has its own crash and bug reporter posting to `up.freedownloadmanager.org`).
- Java libraries: ZXing (QR), Gson, ProcessPhoenix, AndroidX (appcompat, webkit, core, swiperefreshlayout and others), Kotlin coroutines, Qt for Android bindings.
- Native libraries: Qt 6 (Core, Gui, Qml, Quick, QuickControls2 styles, Network, Multimedia, Sql + SQLite driver, Svg, Widgets), OpenSSL 3 (`libssl_3`, `libcrypto_3`), libcurl 8.7.1 with libssh2 1.11.0 and zlib (`libdownloadswww`), libtorrent 2.x (`libdownloadsbt`), FFmpeg (libavformat 62) with libmp3lame and dav1d (`libffmpeg.so`), QuaZip, a QR code generator, Blowfish.
- App modules: `libfdm` (UI + core), `libvmsclshared` (shared download core), `libdownloadswww` (HTTP / FTP / SFTP), `libdownloadsbt` (torrents), `libdownloadsm3u` (HLS), `libdownloadsfragments` (segmented media), `libdownloadsbatch` (batches), `libdownloadstest` (self-test).

## 4. Inventory by screen

IDs refer to `fdm_apk_delta.csv`. "libfdm qrc" = resource embedded in `lib/arm64-v8a/libfdm_arm64-v8a.so`; `fdm_ar.qm` = the parsed Arabic translation file (source string + context).

### Main list

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0001 | Main list | Single unified download list (HTTP and torrent items together) | screen | One list for all download types; batch parents shown as one row | libfdm qrc qml_ui/mobile/DownloadsPage.qml; mobile/V2/DownloadsView_V2.qml | confirmed from APK resources |
| FDM-0002 | Main list | Filter bar (Classic UI): All / Active / Completed | list | 3 quick filters above the list | libfdm qrc qml_ui/mobile/MainFiltersBar.qml:26-36 | confirmed from APK resources |
| FDM-0003 | Main list | Filter menu (New UI): All files / Active / Completed / Uncompleted | list | 'Uncompleted' only appears while unfinished downloads exist; button label 'Filter' | libfdm qrc qml_ui/common/Core/AllDownloadsFilterModeButtonMenuHelper.qml:85-91; mobile/V2/AllDownloadsFilterModeButton.qml:19 | confirmed from APK resources |
| FDM-0004 | Main list | 'Missing Files' filter | list | Shown only when at least one download has missing files; auto-resets when none remain | libfdm qrc qml_ui/common/Core/AllDownloadsFilterModeButtonMenuHelper.qml:19 | confirmed from APK resources |
| FDM-0005 | Main list | Sort menu (New UI): Old / Newest, A-Z / Z-A, By size: small / large, By status: ascending / descending | list | 8 options, button label 'Sort'; stored in AppSettings SortBy + SortAscendingOrder | libfdm qrc qml_ui/common/Core/AllDownloadsSortModeButtonMenuHelper.qml:40-47; mobile/V2/AllDownloadsSortModeButton.qml:19 | confirmed from APK resources |
| FDM-0006 | Main list | Sort dialog (Classic UI): By date / By name / By size with Ascending / Descending | list | Radio list + direction | libfdm qrc qml_ui/mobile/Dialogs/SelectSortFieldDialog.qml:29-131 | confirmed from APK resources |
| FDM-0007 | Main list | Search in downloads by title | action | Search field / toolbar; live title filter; message 'No results found for "…"' with 'Show all' | libfdm qrc qml_ui/mobile/DownloadsPage.qml:323-352; mobile/SearchToolbar.qml:45; mobile/V2/DownloadsPageHeader_V2.qml:17 | confirmed from APK resources |
| FDM-0008 | Main list | Empty-state messages | message | 'Download list is empty. Add new download URL.', 'No active downloads', 'No completed downloads' | libfdm qrc qml_ui/mobile/DownloadsPage.qml:275,324,325 | confirmed from APK resources |
| FDM-0009 | Main list | Multi-select mode (long-press a row) | action | Long press checks the row; header shows 'Selected: %1' with an abort (X) button | libfdm qrc qml_ui/mobile/V2/DownloadsViewItem_V2.qml (onLongPressed); mobile/V2/AppWindowHeader.qml:207; mobile/SelectModeTopBar.qml:23 | confirmed from APK resources |
| FDM-0010 | Main list | Select menu: All / Downloads only / Uploads only / Completed / Stopped | list | Checks every row of the chosen state in one tap; button label 'Select' | libfdm qrc qml_ui/common/Core/AllDownloadsCheckBoxButtonMenuHelper.qml:16-36; mobile/V2/AllDownloadsCheckBoxButton.qml:21 | confirmed from APK resources |
| FDM-0011 | Main list | Selection action bar: Start, Pause, Delete, Select all / none, More | action | 5 buttons; 'More' opens the context menu for the whole selection | libfdm qrc qml_ui/mobile/SelectModeBar.qml | confirmed from APK resources |
| FDM-0012 | Main list | Tap behaviour on a row | action | Finished file -> open; finished folder -> open folder; batch parent -> show children; otherwise -> details page | libfdm qrc qml_ui/mobile/V2/DownloadsViewItem_V2.qml (onTapped) | confirmed from APK resources |
| FDM-0013 | Main list | Row content: title, progress bar, download / upload speed, status text, priority mark | message | Speed shown while running; '%1 left' remaining time; locked rows dimmed to 40 % | libfdm qrc qml_ui/mobile/V2/DownloadsViewItem_V2.qml; mobile/DownloadsViewItemFileInfo.qml:243-317 | confirmed from APK resources |
| FDM-0014 | Main list | File icon / media preview thumbnail in each row | message | Preview image per download; video thumbnails extracted with FFmpeg | libfdm qrc qml_ui/common/DownloadPreviewImage.qml; libfdm symbols QtFfmpegVideoFileThumbnailExtractor, image://item_preview/%1 | confirmed from APK resources |
| FDM-0015 | Main list | Per-row start / pause button | action | Round action button on every row; shows a check mark when selected | libfdm qrc qml_ui/mobile/V2/DownloadsViewItemActionButton_V2.qml | confirmed from APK resources |
| FDM-0016 | Main list | Per-row menu button (three dots) | action | Opens the item context menu | libfdm qrc qml_ui/mobile/V2/DownloadsViewItem_V2.qml -> DownloadsViewItemContextMenu.qml | confirmed from APK resources |
| FDM-0021 | Main list | Batch (parent) download drill-down | action | Parent row -> 'Show downloads'; child list with a back header showing the batch title; Android Back closes it | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml (Show downloads); mobile/main.qml showBatchDownloads() | confirmed from APK resources |

### Statuses

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0017 | Statuses | Download status set | message | Requesting info, Queued, Paused / Stopped, Download complete / Completed, Unknown file size, '%1 left', n/a, Checking files, Merging media streams, upload paused, seeding | libfdm qrc qml_ui/common/Tools/DownloadsItemTools2.qml:10-29; mobile/DownloadsViewItemFileInfo.qml:313-317; fdm_ar.qm ctx QObject/StatusItem | confirmed from APK resources |
| FDM-0018 | Statuses | Long-operation states | message | Moving, Converting to mp3, Converting to mp4, Calculating hash (Checking for viruses exists in the shared code) | libfdm qrc qml_ui/common/Tools/DownloadsItemTools.qml:37-41 | confirmed from APK resources |
| FDM-0019 | Statuses | Missing-file states: 'Disk is missing' / 'File is missing' | message | Shown on finished rows whose storage or file disappeared | libfdm qrc qml_ui/common/Tools/DownloadsItemTools.qml:122-123 | confirmed from APK resources |
| FDM-0020 | Statuses | Environment wait reasons | message | Low battery, Data roaming disabled, No Internet connection, Mobile data use disabled (shown in the toolbar status area) | libfdm qrc qml_ui/common/Tools/EnvTools.qml:14-17; mobile/MainToolbarStatus.qml | confirmed from APK resources |

### Navigation

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0022 | Navigation | Bottom navigation bar (New UI) | action | Downloads list, Search, centre Add (+) button, Settings, Menu | libfdm qrc qml_ui/mobile/V2/MainPageFooter_V2.qml | confirmed from APK resources |
| FDM-0023 | Navigation | Left drawer + floating '+' button (Classic UI) | action | Hamburger opens a drawer with the main menu and 'Add new download'; round '+' button hides while scrolling | libfdm qrc qml_ui/mobile/LeftDrawer.qml:160; mobile/DownloadsPage.qml (RoundButton) | confirmed from APK resources |
| FDM-0029 | Navigation | Android Back key handling | action | Pops the page stack, leaves select / search mode, closes batch view, then exits | libfdm qrc qml_ui/mobile/main.qml (onClosing) | confirmed from APK resources |

### Main menu

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0024 | Main menu | Main menu action set | list | Paste urls from clipboard, Paste urls from file, Start/Stop all seeding downloads, Browser, Settings, Contact support, Submit a bug report, Connect to / Disconnect from remote FDM, Support development, About, Quit | libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml:64-93; mobile/V2/MainMenu/MainMenuDrawer_V2.qml:19 | confirmed from APK resources |
| FDM-0025 | Main menu | Paste urls from clipboard | action | Adds every URL found in the clipboard (multi-link) | libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml (pasteUrlsFromClipboard); fdm_ar.qm ctx MainMenu | confirmed from APK resources |
| FDM-0026 | Main menu | Paste urls from file | action | File dialog: Text files (*.txt) / All files; one URL per line; errors 'Line %1 contains an invalid URL…', 'The file contains no URLs…', 'Unable to import the list of URLs from the file: %1' | libfdm qrc qml_ui/mobile/main.qml (importUrlsDlg); fdm_ar.qm ctx CppQmlApp, ImportExportFailedDialog | confirmed from APK resources |
| FDM-0027 | Main menu | Quit with confirmation | action | 'Are you sure you want to quit?' | libfdm qrc qml_ui/mobile/Dialogs/QuitConfirmationDialog.qml:17; MainMenuHelper.qml:93 | confirmed from APK resources |
| FDM-0028 | Main menu | Quit warning listing operations that cannot be resumed | message | 'There are operations with no resume capability in progress': Downloads with no resume support (%1), Converting files to mp3/mp4 (%1), Merging media streams (%1), Moving files (%1), Renaming files (%1), Deleting files | fdm_ar.qm ctx AppQuitConfirmationUiManager, AppDenyShutdownIfHasOpsWithNoResumeSupportSwitch | confirmed from APK resources |
| FDM-0064 | Main menu | Start all seeding downloads / Stop all seeding downloads | action | Shown when seeding-capable finished downloads exist | libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml; libfdm qrc qml_ui/bt/BtStrings.qml | confirmed from APK resources |
| FDM-0264 | Main menu | 'Self Test' menu item / Self Test Mode | action | Only when the self-test module is available; SelfTest feature is not registered in this build | libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml; mobile/main.qml (isSelfTestMode) | inferred from symbols or loose strings |
| FDM-0267 | Main menu | Contact support | action | External link to freedownloadmanager.org/support.htm | libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml:75; libfdm string https://www.freedownloadmanager.org/support.htm | confirmed from APK resources |

### Main toolbar

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0030 | Main toolbar | Traffic usage mode button (Low / Medium / High / Snail) | action | Opens the mode dialog; current mode shown in the toolbar / status area; title 'Traffic usage mode' | libfdm qrc qml_ui/common/Core/TumButtonHelper.qml:13-16; mobile/V2/TumButton_V2.qml:30 | confirmed from APK resources |
| FDM-0031 | Main toolbar | Header colour changes while Snail mode is on | message | appTitleBgColorInSnailMode replaces the normal title colour | libfdm qrc qml_ui/mobile/main.qml; mobile/V2/AppWindowHeader.qml; mobile/Themes/Theme_V2.qml | confirmed from APK resources |

### Download context menu

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0032 | Download context menu | Save and complete | action | Visible when the download can be finalised early (e.g. unknown-size / stream download); keeps what was received | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:52 | confirmed from APK resources |
| FDM-0033 | Download context menu | Abort (running file operation) | action | Aborts a long operation such as moving, converting or hashing | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:61 | confirmed from APK resources |
| FDM-0034 | Download context menu | Set priority: High / Normal / Low | list | Checkable group; also for a multi-selection | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:73; common/UiCoreBase.qml:31-33 | confirmed from APK resources |
| FDM-0035 | Download context menu | Restart | action | Re-downloads from scratch | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:98 | confirmed from APK resources |
| FDM-0036 | Download context menu | Open | action | Opens the finished file with the system handler (hidden in remote-control mode) | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:106; classes.dex Tools.openFile | confirmed from APK resources |
| FDM-0037 | Download context menu | Show in folder | action | Opens the containing folder (Samsung My Files intent or generic folder intent); 'No supported file managers found.' otherwise | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:116; mobile/Dialogs/FileManagerSupportDialog.qml:12; classes.dex Tools.getOpenFolderIntent | confirmed from APK resources |
| FDM-0038 | Download context menu | Share file | action | ACTION_SEND with EXTRA_STREAM through the app's FileProvider; chooser title 'Share File' | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:123; classes.dex Tools.shareFile; AndroidManifest.xml provider DownloadFileProvider | confirmed from APK resources |
| FDM-0039 | Download context menu | Report problem (failed download) | action | Sends an error report for the failed download; consent dialog 'A bug report will be sent to the server… We do not collect your personal data…' with 'I agree (do not show it again)'; result message afterwards | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:133; mobile/Dialogs/PrivacyDialog.qml:21-47; mobile/main.qml:203 | confirmed from APK resources |
| FDM-0040 | Download context menu | Enable auto retry for this kind of errors | toggle | Per-error-class user override of the auto-retry policy; restarts the download when switched on | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:139; libfdm symbols AbstractDownloadsAutoRetryManager, DownloadsErrorsAllowedToAutoRetrySqlTable | confirmed from APK resources |
| FDM-0041 | Download context menu | Show info | action | Opens the download details page | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:164 | confirmed from APK resources |
| FDM-0042 | Download context menu | Files | action | Opens the details page on the Files tab | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:170 | confirmed from APK resources |
| FDM-0043 | Download context menu | Rename file | action | Finished single-file downloads; page 'Rename file' / 'Enter new name'; error 'A file with that name already exists.' | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:178; mobile/RenameDownloadFilePage.qml:17-67 | confirmed from APK resources |
| FDM-0044 | Download context menu | Move to... | action | Folder picker; failure dialog 'Moving download failed' / 'Unable to move: %1' with Try again / Cancel | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:185; mobile/Dialogs/MovingFailedDialog.qml:18-57 | confirmed from APK resources |
| FDM-0045 | Download context menu | Delete file | action | Dialog 'Delete this file?' / 'Delete selected files?' with OK / 'Delete files', 'Remove from list', Cancel | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:190; mobile/Dialogs/DeleteDownloadsDialog.qml:21-49 | confirmed from APK resources |
| FDM-0046 | Download context menu | Remove from list | action | Removes the entry and keeps the file | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:198 | confirmed from APK resources |
| FDM-0049 | Download context menu | Sequential download | toggle | Shown when the download type supports it (torrent) | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:208 | confirmed from APK resources |
| FDM-0050 | Download context menu | Play file while it is still downloading | toggle | Shown when supported (previewable media) | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:217; libfdm symbol MediaPlayAsapUtils | confirmed from APK resources |
| FDM-0051 | Download context menu | Add mirror | action | Page 'Add mirror' / 'Enter mirror URL' for downloads flagged SupportsMirrors | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:225; mobile/AddMirrorPage.qml:13-35 | confirmed from APK resources |
| FDM-0052 | Download context menu | Open download page | action | Opens the source web page of the download | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:239 | confirmed from APK resources |
| FDM-0053 | Download context menu | Copy link | action | Copies the download URL | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:243 | confirmed from APK resources |
| FDM-0054 | Download context menu | Check for update | action | Checks whether the remote resource changed | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:248 | confirmed from APK resources |
| FDM-0055 | Download context menu | Change URL | action | Page 'Change download URL': 'Enter new URL', 'File location: %1', 'Start download' option | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:260; mobile/ChangeUrlPage.qml:13-54 | confirmed from APK resources |
| FDM-0056 | Download context menu | Convert to mp3 | action | Opens the MP3 converter page for one or several downloads | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:271 | confirmed from APK resources |
| FDM-0057 | Download context menu | Convert to mp4 | action | Opens the MP4 converter page | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:279 | confirmed from APK resources |
| FDM-0058 | Download context menu | File integrity | action | Finished single-file downloads whose file is present | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:289 | confirmed from APK resources |
| FDM-0059 | Download context menu | Schedule | action | Opens the scheduler dialog for the item or the selection | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml:301 | confirmed from APK resources |
| FDM-0060 | Download context menu | Add trackers | action | Text area, one tracker per line; last entry remembered (btAddTString) | libfdm qrc qml_ui/bt/mobile/AddTMenuItem.qml; AddTPage.qml; fdm_ar.qm (torrents) ctx DownloadContextMenu | confirmed from APK resources |
| FDM-0061 | Download context menu | Disable seeding | toggle | Per download (disablePostFinishedTasks) | libfdm qrc qml_ui/bt/mobile/DisableSMenuItem.qml | confirmed from APK resources |
| FDM-0062 | Download context menu | Ignore upload ratio limit | toggle | Per download override of 'Stop seeding at ratio' | libfdm qrc qml_ui/bt/mobile/IgnoreURatioMenuItem.qml | confirmed from APK resources |
| FDM-0063 | Download context menu | Force reannounce | action | Only for running torrents | libfdm qrc qml_ui/bt/mobile/ForceReannMenuItem.qml | confirmed from APK resources |

### Dialogs

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0047 | Dialogs | Delete-failure dialog: Try again / Ignore / Ignore all / Abort | action | 'Download deleting failed' | libfdm qrc qml_ui/mobile/Dialogs/DeleteDownloadsFailedDialog.qml:21-53 | confirmed from APK resources |
| FDM-0048 | Dialogs | Extraneous-files warning when deleting a download folder | message | 'Extraneous files are detected' — 'The following folder contains extraneous files. Do you still want to delete it?' Delete anyway / Cancel | libfdm qrc qml_ui/mobile/Dialogs/ConfirmDeleteExtraneousFilesDialog.qml:20-50 | confirmed from APK resources |
| FDM-0100 | Dialogs | 'The download already exists' dialog | action | Skip / Skip all (%1) / Download | libfdm qrc qml_ui/mobile/Dialogs/MergeDownloadsDialog.qml:15-48 | confirmed from APK resources |
| FDM-0101 | Dialogs | HTTP authentication prompt | action | 'Authentication required', 'The site says: "%1"', Username, Password, Remember | libfdm qrc qml_ui/mobile/AuthenticationPage.qml:18-110; mobile/Dialogs/AuthDialog.qml | confirmed from APK resources |
| FDM-0102 | Dialogs | Proxy authentication prompt | message | 'The proxy %1 requires a username and password.' | libfdm qrc qml_ui/common/Tools/BuildDownloadTools.qml:107 | confirmed from APK resources |
| FDM-0103 | Dialogs | Saved credentials ('Remember') | toggle | Stored by host / realm | libfdm qrc qml_ui/mobile/AuthenticationPage.qml:97; libfdm symbol QtNetworkPasswordsKeeperInSql | confirmed from APK resources |
| FDM-0104 | Dialogs | SSL certificate warning | action | 'Security risk' — 'SSL Certificate is not valid.' with SHA-256 and SHA1 fingerprints; Accept / Continue remembers the host; Cancel | libfdm qrc qml_ui/mobile/Dialogs/SslDialog.qml:17-97; libfdm symbol QtKnownSslHostsKeeperInSql | confirmed from APK resources |
| FDM-0105 | Dialogs | Unknown SSH host key prompt | message | 'The authenticity of the host can't be established.', '%1 key fingerprints', 'If you trust this host, select Accept to remember the key…' | libfdm qrc qml_ui/mobile/Dialogs/SslDialog.qml:29-80; fdm_ar.qm ctx QObject 'Unknown host key' | confirmed from APK resources |
| FDM-0106 | Dialogs | Mobile data usage prompt | action | 'Waiting for Wi-Fi to start download.' — 'Would you like to enable usage of mobile data? *' Yes / No, 'Don't ask again', '* additional charges may apply' | libfdm qrc qml_ui/mobile/Dialogs/MobileDataUsageDialog.qml:16-59 | confirmed from APK resources |
| FDM-0107 | Dialogs | File-exists dialog | action | 'Warning: file exists already': Rename (countdown, auto-chosen) / Overwrite / Abort; 'Remember my choice for all downloads' | libfdm qrc qml_ui/mobile/Dialogs/FilesExistsDialog.qml:26-76 | confirmed from APK resources |
| FDM-0108 | Dialogs | 'Remote resource changed' dialog | action | Always re-download / Re-download / Cancel | libfdm qrc qml_ui/mobile/Dialogs/RemoteResourceChangedDialog.qml:15-74; DmCoreSettings AutoRestartFinishedDownloadIfRemoteResourceChanged | confirmed from APK resources |
| FDM-0109 | Dialogs | Expired-link dialog ('Download Failure') | action | 'Can't resume download. Download link likely expired…' — 'Update download' opens the source page; Close | libfdm qrc qml_ui/mobile/Dialogs/DownloadExpiredDialog.qml:20-66; libfdm symbol ExpiredDownloadsManager | confirmed from APK resources |
| FDM-0110 | Dialogs | Pause warning for non-resumable downloads | action | 'This download can't be resumed after pausing' — Pause / Cancel | libfdm qrc qml_ui/mobile/Dialogs/StopDownloadDialog.qml:25-70 | confirmed from APK resources |
| FDM-0172 | Dialogs | Merge trackers when the same torrent is added again | action | String 'Merge trackers' in the torrent translation file; shown by the duplicate-download logic | fdm_ar.qm (torrents) ctx QObject 'Merge trackers'; libfdm qrc qml_ui/common/Tools/MergeDownloadsTools.qml | inferred from symbols or loose strings |

### Download details

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0065 | Download details | Details page tabs: Info, Details, Files, Connections, Converted | screen | Tabs appear according to download type; toolbar menu button opens the context menu | libfdm qrc qml_ui/mobile/DownloadItemPage/Page.qml:115-132 | confirmed from APK resources |
| FDM-0066 | Download details | Size and progress fields | message | State, Total size / Downloaded '%1 of %2', Remaining, Progress | libfdm qrc qml_ui/mobile/DownloadItemPage/GeneralTab.qml:122-290; V2/GeneralTab_V2.qml:77-205 | confirmed from APK resources |
| FDM-0067 | Download details | Download speed / Upload speed fields | message | Live values | libfdm qrc qml_ui/mobile/DownloadItemPage/GeneralTab.qml:159,173 | confirmed from APK resources |
| FDM-0068 | Download details | Uploaded amount and ratio | message | 'Uploaded … ratio …' | libfdm qrc qml_ui/mobile/DownloadItemPage/GeneralTab.qml:145-149; libfdm qrc qml_ui/bt/BtStrings.qml:14-15 | confirmed from APK resources |
| FDM-0069 | Download details | Added at | message | Date / time the download was added; 'Today' / 'Yesterday' relative labels | libfdm qrc qml_ui/mobile/DownloadItemPage/V2/GeneralTab_V2.qml:120; fdm_ar.qm ctx CppQmlLocalizations | confirmed from APK resources |
| FDM-0070 | Download details | Saved in / File | message | Destination folder and file name | libfdm qrc qml_ui/mobile/DownloadItemPage/V2/GeneralTab_V2.qml:129,148 | confirmed from APK resources |
| FDM-0071 | Download details | Web page / Domain | message | Source page link and host | libfdm qrc qml_ui/mobile/DownloadItemPage/V2/GeneralTab_V2.qml:139; GeneralTab.qml:187 | confirmed from APK resources |
| FDM-0072 | Download details | Priority selector inside details | list | High / Normal / Low | libfdm qrc qml_ui/mobile/DownloadItemPage/V2/GeneralTab_V2.qml:168 | confirmed from APK resources |
| FDM-0073 | Download details | Progress map (segment map) | message | Graphical map of downloaded parts | libfdm qrc qml_ui/common/ProgressMap.qml; common/ProgressMapControl.qml; libfdm symbol QtQuickProgressMapControl | confirmed from APK resources |
| FDM-0074 | Download details | Connections tab: Host / Port / Connection count | message | 'There are no connections' when empty | libfdm qrc qml_ui/mobile/DownloadItemPage/ConnectionsTab.qml:23-68 | confirmed from APK resources |
| FDM-0075 | Download details | Files tab: tree with Name / Size / Progress / Priority | list | 'Filter by name...' field in the New UI | libfdm qrc qml_ui/mobile/FilesTree/FilesTree.qml:29-53; FilesTree/V2/FilesTree_V2.qml:61-77 | confirmed from APK resources |
| FDM-0076 | Download details | Per-file priority: High / Normal / Low / Skip | list | Changeable while downloading | libfdm qrc qml_ui/mobile/FilesTree/FilesTreeContextMenu.qml:25-43; FilesTree/V2/FilesTreeItemPriorityButton_V2.qml | confirmed from APK resources |
| FDM-0077 | Download details | File actions inside the tree | action | Open, Show in folder, File integrity, Convert video to mp3, Convert to mp4 | libfdm qrc qml_ui/mobile/FilesTree/FilesTreeContextMenu.qml:55-93 | confirmed from APK resources |
| FDM-0078 | Download details | Converted tab | list | Converted files and folders with 'Filter by name...', Open, Show in folder / Open folder, '%n file(s)', Collapse / Expand | libfdm qrc qml_ui/mobile/DownloadItemPage/ConvertedTab.qml:66; ConvertedFileRow.qml:125-138; ConvertedFolderRow.qml:26-77 | confirmed from APK resources |
| FDM-0079 | Download details | Torrent details: Peers / Seeds with connected counts | message | 'Peers: N (connected: %1)', 'Seeds: N (connected: %1)' | libfdm qrc qml_ui/bt/mobile/BtDetailsTab.qml:26-28; fdm_ar.qm (torrents) ctx BtDetailsTab | confirmed from APK resources |
| FDM-0080 | Download details | Availability and Last seen complete | message | Hidden once the torrent is finished; 'N/A' when unknown | libfdm qrc qml_ui/bt/mobile/BtDetailsTab.qml:18; fdm_ar.qm (torrents) | confirmed from APK resources |
| FDM-0081 | Download details | Tracker table: Tracker URL + Status | list | Status 'Updating...', 'OK', error text or warning, colour-coded | libfdm qrc qml_ui/bt/mobile/BtDetailsTab.qml:200-288 | confirmed from APK resources |

### Add download

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0082 | Add download | Add download page with URL field | screen | Label 'Enter URL or choose torrent file'; title 'Add download' | libfdm qrc qml_ui/mobile/BuildDownloadPage.qml; BuildDownloadPageHeader.qml:15; fdm_ar.qm (torrents) ctx QObject | confirmed from APK resources |
| FDM-0083 | Add download | URL pre-filled from the clipboard when it holds an acceptable link | action | Checked with AcceptableUrlTool, text is selected | libfdm qrc qml_ui/mobile/BuildDownloadPage.qml (resetUi); common/Tools/AcceptableUrlTool.qml | confirmed from APK resources |
| FDM-0084 | Add download | Choose a .torrent file from storage | action | Folder button next to the URL field; filter 'Bittorrent files (*.torrent)' | libfdm qrc qml_ui/mobile/BuildDownloadPage.qml (openFileDlg, cdShowOpenFileBtn); libfdm strings 'Bittorrent files', '*.torrent' | confirmed from APK resources |
| FDM-0085 | Add download | Query file info before starting | message | 'Querying info. Please wait...' with a busy indicator; then the options page opens | libfdm qrc qml_ui/common/Tools/BuildDownloadTools.qml:412 | confirmed from APK resources |
| FDM-0086 | Add download | Download / Download later buttons | action | 'Download later' adds the item paused; available already while info is being queried | libfdm qrc qml_ui/mobile/BuildDownloadPage.qml:154-167; TuneAndAddDownloadPage.qml:297-308 | confirmed from APK resources |
| FDM-0087 | Add download | 'Server has returned a web page.' error with open-in-browser link | message | 'Click to open it in the web browser.' | libfdm qrc qml_ui/common/BaseBaseErrorLabel.qml:23-25 | confirmed from APK resources |
| FDM-0088 | Add download | 'Save to' combo with recent folders | list | Recent folders list; each entry removable with an X | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml:84; libfdm symbol UiRecentFoldersInDb | confirmed from APK resources |
| FDM-0089 | Add download | Folder picker button for this download | action | Opens the in-app folder picker | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml (filePicker) | confirmed from APK resources |
| FDM-0090 | Add download | File name field | action | Editable before the download starts | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml:179 | confirmed from APK resources |
| FDM-0091 | Add download | Size / free-space line and write-access check | message | 'Size: %1 (Disk space: %2)', 'Disk space: %1', 'Size: %1', 'No write access to the selected directory' (Download disabled) | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml:30-33 | confirmed from APK resources |
| FDM-0092 | Add download | 'Play file while it is still downloading' checkbox | toggle | Only for previewable media files of at least 40 MB | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml:209 | confirmed from APK resources |
| FDM-0093 | Add download | Scheduler button in the add page | action | Highlighted when a schedule is set | libfdm qrc qml_ui/mobile/BaseElements/SchedulerButton.qml:44; TuneAndAddDownloadPage.qml | confirmed from APK resources |
| FDM-0094 | Add download | File selection tree at add time | list | For multi-file downloads; selected size updates the size line | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml (FilesTree createDownloadDialog) | confirmed from APK resources |

### Add download (batch)

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0095 | Add download (batch) | 'Create subfolder' field for batch downloads | action | Replaces 'File name' when several links are added | libfdm qrc qml_ui/mobile/TuneAndAddDownloadPage.qml (FileName ctx) | confirmed from APK resources |
| FDM-0096 | Add download (batch) | Link list with per-link check boxes, Select all / Select none | list | 'Download links (%1 selected)' | libfdm qrc qml_ui/mobile/BatchDownloadsList.qml | confirmed from APK resources |
| FDM-0097 | Add download (batch) | Selection cap of 100 links per batch | message | 'You can select no more than %1 links at a time'; batchDownloadMaxUrlsCount default 100 | libfdm qrc qml_ui/mobile/BatchDownloadsList.qml; common/Tools/UiSettingsTools.qml (batchDownloadMaxUrlsCount: 100) | confirmed from APK resources |
| FDM-0098 | Add download (batch) | 'Load more' lazy retrieval of further links | action | Also triggered when the list is scrolled to the end | libfdm qrc qml_ui/mobile/BatchDownloadsList.qml:95 | confirmed from APK resources |
| FDM-0099 | Add download (batch) | Skipped-links summary | message | 'Skipped downloads: duplicates (%1), invalid (%1), unsupported (%1)' | libfdm qrc qml_ui/mobile/BatchDownloadsList.qml (DownloadsList ctx) | confirmed from APK resources |

### System integration

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0111 | System integration | Open-with handler for http / https links (any MIME type) | action | ACTION_VIEW, BROWSABLE, scheme http/https, mimeType */* | AndroidManifest.xml MyActivity intent-filter #2 | confirmed from manifest |
| FDM-0112 | System integration | Link handler by file extension (967 extensions) | list | http/https pathPattern for 967 extensions (7z, apk, avi, exe, iso, mkv, mp3, mp4, pdf, rar, torrent, zip …), up to 7 dots in the path | AndroidManifest.xml MyActivity intent-filter #10 (6769 pathPattern entries) | confirmed from manifest |
| FDM-0113 | System integration | magnet: link handler | action | ACTION_VIEW scheme magnet | AndroidManifest.xml MyActivity intent-filter #3 | confirmed from manifest |
| FDM-0114 | System integration | .torrent handler (MIME application/x-bittorrent over http, https, content) | action | ACTION_VIEW | AndroidManifest.xml MyActivity intent-filters #4, #9 | confirmed from manifest |
| FDM-0115 | System integration | Local *.torrent file handler (file:// path pattern) | action | ACTION_VIEW scheme file, pathPattern *.torrent | AndroidManifest.xml MyActivity intent-filter #8 | confirmed from manifest |
| FDM-0116 | System integration | fdm:// custom scheme | action | Used for remote-control pairing: fdm://remote_control/?id=%1&password=%2 | AndroidManifest.xml MyActivity intent-filter #5; libfdm string 'fdm://remote_control/?id=%1&password=%2' | confirmed from manifest |
| FDM-0117 | System integration | Share target on the main activity (ACTION_SEND */*) | action | Text links and shared file content (file name read from _display_name) | AndroidManifest.xml MyActivity intent-filters #6, #7; classes.dex org.freedownloadmanager.fdm.MyActivity (getContentName, onNewDownloadFromBytes) | confirmed from manifest |
| FDM-0118 | System integration | Share target 'FDM' for text links (SendActivity) | action | ACTION_SEND text/plain, excluded from recents | AndroidManifest.xml activity SendActivity | confirmed from manifest |
| FDM-0119 | System integration | Share target 'FDM Browser' (SendToBrowserActivity) | action | ACTION_SEND text/plain; opens the shared link in the built-in browser | AndroidManifest.xml activity SendToBrowserActivity | confirmed from manifest |
| FDM-0283 | System integration | Interface language follows the Android locale by default | message | AppSettings keys LocaleName, AndroidActivitySystemLocaleName | libfdm metaobject strings AppSettings | inferred from symbols or loose strings |

### Built-in browser

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0120 | Built-in browser | Built-in web browser (WebView, separate task) | screen | Menu item 'Browser'; task affinity ':webbrowser'; removed from recents automatically | AndroidManifest.xml activity WebViewActivity; libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml:64 | confirmed from manifest |
| FDM-0121 | Built-in browser | First-use explanation dialog | message | 'You're about to open a built-in web browser. It helps you to add downloads… (e.g. Google Drive downloads) can be added using this browser only…' Continue | libfdm qrc qml_ui/mobile/Dialogs/BrowserIntroDialog.qml:17-28 | confirmed from APK resources |
| FDM-0122 | Built-in browser | Tabs: New tab / Close tab, tab strip | action | Several tabs; tab state saved (browserTabs, selectedBrowserTab) | fdm_ar.qm ctx Browser; classes.dex org.freedownloadmanager.fdm.WebViewActivity (createTab, closeTab, restoreTabs) | confirmed from APK resources |
| FDM-0123 | Built-in browser | Open in new tab (link context menu) | action | Long-press on a link | fdm_ar.qm ctx Browser; classes.dex org.freedownloadmanager.fdm.WebViewActivity (onCreateContextMenu) | confirmed from APK resources |
| FDM-0124 | Built-in browser | Address bar ('Enter URL') with Google search fallback | action | Non-URL text is sent to https://www.google.com/search?q=…; no search-engine choice | fdm_ar.qm ctx Browser; classes.dex org.freedownloadmanager.fdm.WebViewActivity strings | confirmed from APK resources |
| FDM-0125 | Built-in browser | Refresh / Stop buttons and page progress bar | action | — | classes.dex org.freedownloadmanager.fdm.WebViewActivity (onRefreshClick, onStopClick, m_progressBar) | inferred from symbols or loose strings |
| FDM-0126 | Built-in browser | 'Back to FDM' menu item | action | 'Back to %1' returns to the download list | fdm_ar.qm ctx 'Browser MainMenu' | confirmed from APK resources |
| FDM-0127 | Built-in browser | Bookmarks: Add bookmark / Remove bookmark / Bookmarks list | action | Separate Bookmarks screen with pull-to-refresh; long-press to remove with 'Are you sure you want to remove this bookmark?'; toasts 'Bookmark added' / 'Bookmark removed'; 'There are no bookmarks at the moment' | fdm_ar.qm ctx Browser, 'Browser MainMenu'; AndroidManifest.xml activity BookmarkActivity | confirmed from APK resources |
| FDM-0128 | Built-in browser | Download media | action | Menu item enabled when the page has detected media (bibHasMedia / bibDownloadMedia) | fdm_ar.qm ctx 'Browser MainMenu'; classes.dex org.freedownloadmanager.fdm.MyJavaNatives (bibHasMedia, bibDownloadMedia); libfdm symbol MediaRequestsCollector | confirmed from APK resources |
| FDM-0129 | Built-in browser | Download all links | action | Collects a[href] and img[src] from the page; 'No links found' / 'Unable to collect links' | fdm_ar.qm ctx 'Browser MainMenu', Browser; classes.dex org.freedownloadmanager.fdm.WebViewActivity (downloadPageLinks) | confirmed from APK resources |
| FDM-0130 | Built-in browser | Download selected links | action | Only links inside the current text selection; 'No links in selection' | fdm_ar.qm ctx 'Browser MainMenu', Browser | confirmed from APK resources |
| FDM-0131 | Built-in browser | Desktop site | toggle | Per tab; rewrites the User-Agent to an X11 Linux profile and widens the viewport | fdm_ar.qm ctx 'Browser MainMenu'; classes.dex org.freedownloadmanager.fdm.WebViewActivity (setDesktopSite, applyDesktopViewport) | confirmed from APK resources |
| FDM-0132 | Built-in browser | Clear cookies | action | Confirm 'Clear all browser cookies? This will sign you out of websites.' YES / NO; toast 'Cookies cleared' | fdm_ar.qm ctx 'Browser MainMenu', Browser | confirmed from APK resources |
| FDM-0133 | Built-in browser | Clear site data | action | Confirm 'Clear all browser cookies and website storage?…'; toast 'Site data cleared' | fdm_ar.qm ctx 'Browser MainMenu', Browser | confirmed from APK resources |
| FDM-0134 | Built-in browser | Downloads started in the browser are handed to the download manager | action | URL, cookies, request and response headers and page URL are passed (NewDownloadInfo) | classes.dex org.freedownloadmanager.fdm.BibDownloadListener.onDownloadStart; MyJavaNatives$NewDownloadInfo (cookies, postData, requestHeaders, responseHeaders, url, webPageUrl) | inferred from symbols or loose strings |
| FDM-0135 | Built-in browser | POST / form-submit capture for downloads | action | Injected script hooks form submit and XMLHttpRequest so POST bodies reach the downloader | assets/www/interceptheader.html; classes.dex org.freedownloadmanager.fdm.BibWebViewClient (injectJs), BidPostDataMonitor | confirmed from APK resources |
| FDM-0136 | Built-in browser | SSL error prompt in the browser | action | 'SSL Certificate Error' with reason (not trusted / hostname mismatch / expired / not yet valid) and continue / cancel | classes.dex org.freedownloadmanager.fdm.BibWebViewClient.onReceivedSslError strings | inferred from symbols or loose strings |
| FDM-0137 | Built-in browser | Web pages follow the app dark theme | toggle | WebView ALGORITHMIC_DARKENING / FORCE_DARK driven by the app theme | classes.dex org.freedownloadmanager.fdm.WebViewActivity (configureWebViewTheme), BrowserThemeActivity | inferred from symbols or loose strings |
| FDM-0138 | Built-in browser | Clipboard URL offered in the address bar | action | m_allowAutoPasteFromClipboard / getUrlFromClipboard | classes.dex org.freedownloadmanager.fdm.WebViewActivity (getUrlFromClipboard) | inferred from symbols or loose strings |
| FDM-0139 | Built-in browser | Persistent cookie store shared with downloads | message | Cookies kept in SharedPreferences 'cookieStore' | classes.dex org.freedownloadmanager.fdm.PersistentCookieStore, SerializableHttpCookie | inferred from symbols or loose strings |

### Engine modules

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0140 | Engine modules | HLS (m3u8) download module | message | libdownloadsm3u: extended M3U parser, stream download, playlist reloader | lib/arm64-v8a/libdownloadsm3u_arm64-v8a.so (extendedm3u.cpp, m3ustreamdownload.cpp) | inferred from symbols or loose strings |
| FDM-0141 | Engine modules | Live playlist reloading for HLS | message | m3umediaplaylistreloader | libdownloadsm3u strings m3umediaplaylistreloader.cpp | inferred from symbols or loose strings |
| FDM-0142 | Engine modules | Fragment / segment downloader for media | message | libdownloadsfragments; independentsegmentsdownloader in the shared core | lib/arm64-v8a/libdownloadsfragments_arm64-v8a.so; libvmsclshared strings independentsegmentsdownloader.cpp | inferred from symbols or loose strings |
| FDM-0143 | Engine modules | Merge separate audio and video streams with FFmpeg | message | Status 'Merging media streams'; error '%1 returned non-zero (%2) exit status' | fdm_ar.qm ctx QtFfmpegAvMerger, StatusItem; libvmsclshared qtffmpegavmerger.cpp | confirmed from APK resources |
| FDM-0144 | Engine modules | Default preferred video height 1080 (no quality picker in the mobile UI) | number | defaultPreferredVideoHeight: 1080; quality / file-type / subtitle pickers exist only in the desktop QML | libfdm qrc qml_ui/common/Tools/BuildDownloadTools.qml:46; no selector in mobile/TuneAndAddDownloadPage.qml | confirmed from APK resources |
| FDM-0145 | Engine modules | Subtitle language defaults in the download builder | list | defaultSubtitlesList (Afrikaans, Albanian, Amharic …); no mobile selector | libfdm qrc qml_ui/common/Tools/BuildDownloadTools.qml:84-94 | inferred from symbols or loose strings |
| FDM-0154 | Engine modules | Bundled FFmpeg (LGPL) with libmp3lame and dav1d | message | Built without network; mp4 muxer, mpegts demuxer, concat/file protocols; errors 'FFmpeg was not found.', 'FFmpeg has no mp3 support.' | lib/arm64-v8a/libffmpeg.so configuration string; libfdm strings | inferred from symbols or loose strings |
| FDM-0169 | Engine modules | Magnet metadata retrieval | message | Status 'Requesting info' | AndroidManifest.xml scheme magnet; libfdm qrc qml_ui/common/Tools/DownloadsItemTools2.qml:10 | inferred from symbols or loose strings |
| FDM-0170 | Engine modules | Torrent engine: libtorrent 2.x | message | libdownloadsbt (10.3 MB); DHT bootstrap dht.libtorrent.org:25401 | lib/arm64-v8a/libdownloadsbt_arm64-v8a.so symbols libtorrent::v2_* | inferred from symbols or loose strings |
| FDM-0171 | Engine modules | Fast-resume data with rejection handling | message | Error 'Fast resume failure' | fdm_ar.qm ctx QObject; libdownloadsbt symbols onTorrentFastResumeDataRejected | confirmed from APK resources |
| FDM-0186 | Engine modules | Multi-connection segmented HTTP download | message | Sections with Range requests (wwwdownloadsection); per-server connection caps from the traffic mode | libdownloadswww strings wwwdownloadsection.cpp, 'Range: bytes=%s' | inferred from symbols or loose strings |
| FDM-0187 | Engine modules | Resume detection | message | Accept-Ranges / Content-Range parsing; error 'No resume support' | libdownloadswww symbols HttpHeadersParser::acceptRanges; fdm_ar.qm ctx QObject | inferred from symbols or loose strings |
| FDM-0188 | Engine modules | Embedded libcurl 8.7.1 transfer engine | message | With zlib and libssh2 1.11.0; OpenSSL 3 | libdownloadswww strings 'libcurl/8.7.1', 'SSH-2.0-libssh2_1.11.0'; lib/arm64-v8a/libssl_3.so | inferred from symbols or loose strings |
| FDM-0189 | Engine modules | HTTP / HTTPS downloads | message | — | AndroidManifest.xml schemes http/https; libdownloadswww | confirmed from manifest |
| FDM-0190 | Engine modules | FTP downloads | message | FTP proxy fields in settings; curl ftp / ftps protocol strings | libfdm qrc qml_ui/mobile/SettingsPage/NetworkSettings.qml:173; libdownloadswww protocol table | inferred from symbols or loose strings |
| FDM-0191 | Engine modules | SFTP downloads through libssh2 | message | SFTP / SCP code linked in; host-key prompt in the UI | libdownloadswww strings libssh2_sftp_*; libfdm qrc qml_ui/mobile/Dialogs/SslDialog.qml:42 | inferred from symbols or loose strings |
| FDM-0195 | Engine modules | ETag comparison between downloads | message | WwwDownloadSection::compareDownloadsByHttpEtag | libdownloadswww symbol compareDownloadsByHttpEtag | inferred from symbols or loose strings |
| FDM-0196 | Engine modules | File name from Content-Disposition (quoted, RFC 5987 UTF-8, base64 encoded-word) | message | Four regular expressions for filename / filename* | libfdm strings '.*filename\*=\s*UTF-8''([^;\s]*)' etc. | inferred from symbols or loose strings |
| FDM-0197 | Engine modules | Default User-Agent imitates Chrome on Android | message | 'Mozilla/5.0 (Linux; Android %1) … Chrome/114.0.5735.196 Mobile Safari/537.36'; key UseSystemDefaultUserAgent; no UA field in the mobile UI | libfdm / libdownloadswww string; DmCoreSettings UseSystemDefaultUserAgent | inferred from symbols or loose strings |
| FDM-0198 | Engine modules | Suffix for partial files | message | DmCoreSettings key PartialDownloadFileSuffix (value not recovered) | libfdm metaobject strings DmCoreSettings | inferred from symbols or loose strings |
| FDM-0204 | Engine modules | Downloads reset on network change | message | ResetDownloadsOnNetworkChangeManager | libfdm symbol ResetDownloadsOnNetworkChangeManager | inferred from symbols or loose strings |

### Store build

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0146 | Store build | YouTube downloading is switched off in this build | message | Feature flag YT (11) is never registered; string 'YouTube downloads are not available' | libfdm disassembly: no AppFeaturesManager::addFeature(11); fdm_ar.qm ctx QObject | inferred from symbols or loose strings |

### Notifications

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0147 | Notifications | 'Ready to play' notification | message | Opens the partially downloaded audio / video with ACTION_VIEW (audio/*, video/*) | fdm_ar.qm ctx Notification; classes.dex org.freedownloadmanager.fdm.NotificationTools.showFileReadyToPlayNotification | confirmed from APK resources |
| FDM-0236 | Notifications | Foreground-service notification with total progress and speed | message | Title 'Downloading...'; progress bar (determinate / indeterminate); text '%1 of %2 at %3' / '%1 of unknown at %2' | classes.dex org.freedownloadmanager.fdm.MyService (buildNotification, m_progress, m_downloadSpeed); fdm_ar.qm ctx QObject | confirmed from APK resources |
| FDM-0237 | Notifications | Notification action 'PAUSE ALL' | action | NotificationActionService action pauseAll | classes.dex org.freedownloadmanager.fdm.MyService$NotificationActionService; fdm_ar.qm ctx QObject 'PAUSE ALL' | confirmed from APK resources |
| FDM-0238 | Notifications | Notification action 'SNAIL MODE' / 'DISABLE SNAIL MODE' | action | NotificationActionService action toggleSnail | classes.dex org.freedownloadmanager.fdm.MyService$NotificationActionService; fdm_ar.qm ctx QObject | confirmed from APK resources |
| FDM-0239 | Notifications | Two notification channels | list | 'Free Download Manager Service Channel' and 'Miscellaneous notifications' | classes.dex org.freedownloadmanager.fdm.NotificationTools (createServiceChannel, createMiscChannel); fdm_ar.qm ctx Notification | confirmed from APK resources |
| FDM-0240 | Notifications | Event notifications: download added / complete / failed | message | 'Download added', 'Download complete', 'Downloads complete', 'Download failed', 'Downloads failed'; keys NotifyOfAddedDownloads / NotifyOfFinishedDownloads / NotifyOfFailedDownloads / NotifyOfDownloadsWhenAppInactiveOnly; no switches in the mobile settings | fdm_ar.qm ctx QObject; libfdm metaobject AppSettings; disassembly AppNotificationsModule::initialize addFeature(SystemNotifications) | inferred from symbols or loose strings |
| FDM-0241 | Notifications | 'Actions required' notice | message | 'Actions are required for the download to proceed' / 'Actions required' | fdm_ar.qm ctx QObject | inferred from symbols or loose strings |

### MP3 converter

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0148 | MP3 converter | Convert to mp3 page: Save to + bitrate mode | screen | 'Convert to mp3 with adjustable bitrate'; 'Constant bitrate of value' or 'Variable bitrate (VBR)'; path validation 'The path contains invalid characters' | libfdm qrc qml_ui/mobile/Mp3ConverterPage.qml:16-149 | confirmed from APK resources |
| FDM-0149 | MP3 converter | Constant bitrate list | list | 320 (CD quality), 256 (High quality, default), 224, 192 (Medium quality), 160, 128 (Radio quality), 112, 96 (Low quality), 80, 64, 48, 40, 32 (Speech), 24, 16, 8 kbps (Lowest quality, smallest file size) | libfdm qrc qml_ui/mobile/BaseElements/BitrateComboBox.qml:95-110; UiSettingsTools.qml (mp3ConverterConstantBitrate: 256) | confirmed from APK resources |
| FDM-0150 | MP3 converter | VBR presets | list | From 220–260, 190–250, 170–210, 150–195, 140–185, 120–150, 100–130, 80–120, 70–105, 45–85 kbps (default 220–260) | libfdm qrc qml_ui/mobile/BaseElements/BitrateComboBox.qml:86 | confirmed from APK resources |

### MP4 converter

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0151 | MP4 converter | Convert to mp4 page: Save to | screen | Destination folder only; last folder remembered (mp4ConverterDestinationDir) | libfdm qrc qml_ui/mobile/Mp4ConverterPage.qml:16-91 | confirmed from APK resources |

### Converter dialogs

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0152 | Converter dialogs | Destination-exists policy for conversion | action | 'Destination files already exists': Overwrite All / Rename All / Skip All / Abort | libfdm qrc qml_ui/mobile/Dialogs/ConvertDestinationFilesExistsDialog.qml:21-69 | confirmed from APK resources |
| FDM-0153 | Converter dialogs | 'Convert failed' dialog with the list of failed files | message | — | libfdm qrc qml_ui/mobile/Dialogs/ConvertFilesFailedDialog.qml:17 | confirmed from APK resources |

### File integrity

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0155 | File integrity | Hash algorithms: MD5 / SHA-1 / SHA-256 / SHA-512 | list | Progress 'Calculating %1%' | libfdm qrc qml_ui/mobile/FileIntegrityPage.qml:19-75 | confirmed from APK resources |
| FDM-0156 | File integrity | 'Compare with' field | action | Result 'Verification OK' / 'Verification failed' | libfdm qrc qml_ui/mobile/FileIntegrityPage.qml:137-157 | confirmed from APK resources |

### BitTorrent settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0157 | BitTorrent settings | BitTorrent settings page | screen | Settings > BitTorrent settings | libfdm qrc qml_ui/bt/mobile/BtSettings.qml; fdm_ar.qm (torrents) ctx Settings | confirmed from APK resources |
| FDM-0158 | BitTorrent settings | Encryption | list | No encryption allowed / Prefer encryption / Require encryption (BtEncryptionPolicy) | libfdm qrc qml_ui/bt/mobile/BtSettings.qml:45-62 | confirmed from APK resources |
| FDM-0159 | BitTorrent settings | Enable DHT to find more peers | toggle | BtEnableDht | libfdm qrc qml_ui/bt/mobile/BtSettings.qml; fdm_ar.qm (torrents) | confirmed from APK resources |
| FDM-0160 | BitTorrent settings | Enable PeX to find more peers | toggle | BtEnablePex; shows 'Restart is required' | libfdm qrc qml_ui/bt/mobile/BtSettings.qml; fdm_ar.qm (torrents) | confirmed from APK resources |
| FDM-0161 | BitTorrent settings | Enable Local Peer Discovery to find more peers | toggle | BtEnableLsd | libfdm qrc qml_ui/bt/mobile/BtSettings.qml; fdm_ar.qm (torrents) | confirmed from APK resources |
| FDM-0162 | BitTorrent settings | Enable uTP | toggle | BtEnableUtp | libfdm qrc qml_ui/bt/mobile/BtSettings.qml; fdm_ar.qm (torrents) | confirmed from APK resources |
| FDM-0163 | BitTorrent settings | Use system defined port for incoming connections | toggle | Shows 'Current port: %1' while on (BtSessionPort <= 0) | libfdm qrc qml_ui/bt/mobile/BtSettings.qml:173 | confirmed from APK resources |
| FDM-0164 | BitTorrent settings | Custom port | number | 0–65535, digits only | libfdm qrc qml_ui/bt/mobile/BtSettings.qml:186 | confirmed from APK resources |
| FDM-0165 | BitTorrent settings | Use UPnP / NAT-PMP port forwarding | toggle | BtEnablePortForwarding | libfdm qrc qml_ui/bt/mobile/BtSettings.qml; fdm_ar.qm (torrents) | confirmed from APK resources |
| FDM-0166 | BitTorrent settings | Enable list of predefined trackers | toggle | Editable list, one per line ('Please enter one item per line'); accepts http, https, udp, ws, wss; help link to github.com/ngosang/trackerslist | libfdm qrc qml_ui/bt/mobile/BtSettings.qml:243; libfdm qrc qml_ui/mobile/BaseElements/BaseStringListArea.qml:61 | confirmed from APK resources |

### Traffic limits

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0167 | Traffic limits | Stop seeding at ratio (per traffic mode) | list | Low / Medium / High each: 1, 2, 3, 4, Unlimited, Custom… (decimal > 0) | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml; MaxURatioComboBox.qml:14-117; fdm_ar.qm (torrents) ctx SettingsPage | confirmed from APK resources |
| FDM-0176 | Traffic limits | Download speed limit per mode (Low / Medium / High) | list | 32, 64, 128, 256, 512, 1024, 1536, 2048, 4096 KB/s, Unlimited, Custom… (whole KB/s, max 6 digits, > 0) | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:110-129; libfdm qrc qml_ui/mobile/SettingsPage/NetworkSpeedLimitComboBox.qml:15-136 | confirmed from APK resources |
| FDM-0177 | Traffic limits | Upload speed limit per mode | list | Same option list as download speed | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:139-159 | confirmed from APK resources |
| FDM-0178 | Traffic limits | Maximum number of connections per mode | number | Integer > 0 for Low / Medium / High | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:170-194; libfdm qrc qml_ui/mobile/SettingsPage/TumSettingTextField.qml | confirmed from APK resources |
| FDM-0179 | Traffic limits | Maximum number of connections per server per mode | number | Integer > 0 | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:205-229 | confirmed from APK resources |
| FDM-0180 | Traffic limits | Maximum number of simultaneous downloads per mode | number | Integer > 0; shown in the mode dialog as 'Maximum parallel downloads' | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:240-263; libfdm qrc qml_ui/mobile/V2/TumRadioButton_V2.qml:145 | confirmed from APK resources |
| FDM-0181 | Traffic limits | Enable additional downloads to optimize speed | toggle | Sets MaxAdditionalSmallDownloads and MaxAdditionalDownloadsIfTotalSpeedIsTooSlow to 1 / 0 | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:308 | confirmed from APK resources |
| FDM-0182 | Traffic limits | Pause slow downloads and let others go first | toggle | 'Speed does not exceed' 0 / 32 / 64 / 128 / 256 / 512 KB/s / Custom 'for' 30 seconds / 1 / 3 / 5 / 10 minutes | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:330-386 | confirmed from APK resources |
| FDM-0183 | Traffic limits | Validation of traffic settings | message | 'Invalid traffic limits settings. Close anyway?' | libfdm qrc qml_ui/mobile/SettingsPage/TrafficLimitsSettings.qml:416; libfdm qrc qml_ui/mobile/SettingsPage/InvalidSettingsMessageDialog.qml:12 | confirmed from APK resources |

### Advanced settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0168 | Advanced settings | Do not share files when running on battery | toggle | DisablePostFinishedTasksOnBattery | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:101 | confirmed from APK resources |
| FDM-0202 | Advanced settings | Backup the list of downloads every … | list | Switch + 5 minutes / 15 minutes / 1 hour / 3 hours (default) / 1 day | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:149; BackupSlider.qml:4-8 | confirmed from APK resources |
| FDM-0219 | Advanced settings | Launch at startup (minimized) | toggle | Autostart after boot (BOOT_COMPLETED, QUICKBOOT_POWERON) | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:85; AndroidManifest.xml receiver AutoStartBroadcastReceiver, RECEIVE_BOOT_COMPLETED | confirmed from APK resources |
| FDM-0221 | Advanced settings | Do not allow downloads if battery level drops below … | list | Switch + 5 %–100 % in 5 % steps, default 15 % | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:119; BatteryComboBox.qml | confirmed from APK resources |
| FDM-0230 | Advanced settings | File exists reaction | list | Rename / Overwrite / Always ask | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:197; ExistingFileReactionCombobox.qml:19-21 | confirmed from APK resources |
| FDM-0248 | Advanced settings | Fonts zoom | list | 70 %, 80 %, 90 %, 100 %, 110 %, 120 %, 130 %, 140 % (New UI only) | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:53 | confirmed from APK resources |
| FDM-0257 | Advanced settings | Enable logging (Restart is required) | toggle | App.setLogDisabled | libfdm qrc qml_ui/mobile/SettingsPage/AdvancedSettings.qml:217 | confirmed from APK resources |

### Traffic mode dialog

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0173 | Traffic mode dialog | Traffic mode dialog: Slow / Moderate / Fast mode cards | action | Each card shows 'Download speed' (or Unlimited) and 'Max. number of simultaneous downloads'; tap selects | libfdm qrc qml_ui/mobile/Dialogs/TumModeDialog/TumModeDialog.qml:94-100; TumModeBlock.qml:44-72 | confirmed from APK resources |
| FDM-0174 | Traffic mode dialog | Snail mode switch | toggle | 'Frees bandwidth without stopping downloads.' / 'Frees up as much Internet bandwidth as possible without stopping downloads' | libfdm qrc qml_ui/mobile/Dialogs/TumModeDialog/TumModeBlock.qml:88-96; mobile/V2/TumButton_V2.qml:81-98 | confirmed from APK resources |
| FDM-0175 | Traffic mode dialog | 'Change traffic limits' shortcut | action | Opens Settings > Traffic limits | libfdm qrc qml_ui/mobile/Dialogs/TumModeDialog/TumModeDialog.qml:68; mobile/V2/TumButton_V2.qml:107 | confirmed from APK resources |

### Engine

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0184 | Engine | Implicit waiting queue ('Queued') | message | Downloads beyond the simultaneous limit wait as 'Queued' | libfdm qrc qml_ui/common/Tools/DownloadsItemTools2.qml:13 | confirmed from APK resources |
| FDM-0185 | Engine | Traffic mode restored at start-up | message | DmCoreSettings keys CurrentTrafficUsageMode, RestoreCurrentTrafficUsageModeAtStartup | libfdm metaobject strings DmCoreSettings | inferred from symbols or loose strings |

### Downloads settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0192 | Downloads settings | Automatically retry failed downloads | toggle | AutoRetryFailedDownloads | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:156 | confirmed from APK resources |
| FDM-0193 | Downloads settings | Do not download web pages | toggle | DetectUnwantedDownloadErrors | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:171 | confirmed from APK resources |
| FDM-0194 | Downloads settings | Use server time for file creation | toggle | TakeLastModifiedDateFromServer | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:186 | confirmed from APK resources |
| FDM-0222 | Downloads settings | Automatically remove completed downloads from download list | list | Switch + 'Immediately' or 'In' N 'days' | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:69-146 | confirmed from APK resources |
| FDM-0223 | Downloads settings | Automatically remove deleted files from download list | toggle | AutoRemoveDownloadsWithMissingFiles | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:55 | confirmed from APK resources |
| FDM-0224 | Downloads settings | Start downloading without confirmation | toggle | SilentModeForNewDownloads; skips the add dialog | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:40 | confirmed from APK resources |
| FDM-0225 | Downloads settings | Default download folder: automatic or fixed | list | 'Choose default download folder automatically' / 'Fixed default download folder' | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:202-259 | confirmed from APK resources |
| FDM-0226 | Downloads settings | Suggest folders based on file type | toggle | DownloadPathDependsOnFileType | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:222 | confirmed from APK resources |
| FDM-0227 | Downloads settings | Suggest folders based on download URL | toggle | DownloadPathDependsOnSourceUrl | libfdm qrc qml_ui/mobile/SettingsPage/DownloadsSettings.qml:240 | confirmed from APK resources |
| FDM-0228 | Downloads settings | Path macros for the fixed folder | list | %content_type%, %server%, %path_on_server%, %year%, %month%, %day%, %date% ('Macros' menu) | libfdm qrc qml_ui/mobile/SettingsPage/MacrosMenu.qml:17-47; FixedDownloadFolderCombobox.qml:109 | confirmed from APK resources |
| FDM-0229 | Downloads settings | Built-in content-type folders | list | Video, Music, Pictures, Documents, Miscellaneous | fdm_ar.qm ctx QObject (Video, Music, Pictures, Documents, Miscellaneous) | confirmed from APK resources |

### Errors

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0199 | Errors | HTTP status error catalogue | message | Named 4xx / 5xx errors (Bad Request, Unauthorized, Forbidden, Not Found, Too Many Requests, Bad Gateway, Service Unavailable, Gateway Timeout …) and 'HTTP Error %1' | fdm_ar.qm ctx QObject (about 60 HTTP status strings) | confirmed from APK resources |
| FDM-0200 | Errors | Transport and file error catalogue | message | Connection refused / closed / failure, Host not found, Timed out, SSL handshake failed, Network error, File open / read / write error, Access to file is denied, There is not enough disk space, Unsupported URL, Operation canceled | fdm_ar.qm ctx QObject | confirmed from APK resources |
| FDM-0201 | Errors | 'Unwanted behavior detected' / 'Resource changed on server' / 'Files were modified' errors | message | Engine-level guard messages | fdm_ar.qm ctx QObject | confirmed from APK resources |
| FDM-0203 | Errors | Damaged download list recovery | message | 'The list of downloads is damaged. %1 has failed to restore it from backup.' — 'Would you like to erase it (this will clear your downloads list and all %1 data)?' | fdm_ar.qm ctx QObject; libfdm symbols QtSqlDatabaseBackupManager | confirmed from APK resources |

### Settings (general)

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0205 | Settings (general) | Use mobile network | toggle | AllowToUseMobileNetworks; off = Wi-Fi only | libfdm qrc qml_ui/mobile/SettingsPage/GeneralSettings2.qml:57 | confirmed from APK resources |
| FDM-0206 | Settings (general) | Allow data roaming | toggle | AllowToUseRoamingNetworks; note 'Using mobile data while roaming may result in additional charges.' | libfdm qrc qml_ui/mobile/SettingsPage/GeneralSettings2.qml:70-84 | confirmed from APK resources |
| FDM-0246 | Settings (general) | Choose theme: System / Light / Dark | list | Default System; note 'A light theme will be used, if the system theme is unknown.' | libfdm qrc qml_ui/mobile/SettingsPage/GeneralSettings2.qml:107-121; libfdm qrc qml_ui/mobile/SettingsPage/ThemeComboBox.qml:14-16 | confirmed from APK resources |
| FDM-0247 | Settings (general) | UI style: New / Classic | list | uiVersion 2 / 1; two complete layouts (bottom bar vs drawer + toolbar) | libfdm qrc qml_ui/mobile/SettingsPage/GeneralSettings2.qml:138-149 | confirmed from APK resources |
| FDM-0249 | Settings (general) | Language picker | list | 35 interface languages (English + 34 translation files) with flag icons | libfdm qrc qml_ui/mobile/SettingsPage/GeneralSettings.qml:41; LanguageDialog.qml:28; libfdm qrc translations/main/fdm_*.qm (34 files) | confirmed from APK resources |
| FDM-0250 | Settings (general) | Shipped translations | list | ar, bg, bn_BD, cs_CZ, da, de, el, es, fa, fr, hi, hu, id, it, ja, ko, lt, lv, my, nl, pl, pt_BR, pt_PT, ro, ru, sl, sr, sv, tr, uk, ur, vi, zh_CN, zh_TW (el and sv are partial) | libfdm qrc translations/main/ (file sizes 34 KB–162 KB) | confirmed from APK resources |
| FDM-0256 | Settings (general) | Check for updates automatically / Install updates automatically | toggle | Present in the QML but gated by the Updates feature, which the Android binary never registers (updates come from Google Play) | libfdm qrc qml_ui/mobile/SettingsPage/GeneralSettings2.qml:20-39; libfdm disassembly: no addFeature(0 Updates) | inferred from symbols or loose strings |

### Proxy settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0207 | Proxy settings | Proxy mode: System proxy / No proxy / Configure manually | list | Page title 'Proxy settings' (menu entry 'Network settings') | libfdm qrc qml_ui/mobile/SettingsPage/NetworkSettings.qml:76-96 | confirmed from APK resources |
| FDM-0208 | Proxy settings | Manual HTTP and HTTPS proxy (Address, Port) | action | Port 1–65535 | libfdm qrc qml_ui/mobile/SettingsPage/NetworkSettings.qml:127-167 | confirmed from APK resources |
| FDM-0209 | Proxy settings | Manual FTP proxy (Address, Port) | action | — | libfdm qrc qml_ui/mobile/SettingsPage/NetworkSettings.qml:173-190 | confirmed from APK resources |
| FDM-0210 | Proxy settings | Manual SOCKS5 proxy (Address, Port) | action | — | libfdm qrc qml_ui/mobile/SettingsPage/NetworkSettings.qml:196-213 | confirmed from APK resources |
| FDM-0211 | Proxy settings | Proxy validation | message | 'Invalid proxy settings' when no host is given or a port is out of range; applied 500 ms after typing | libfdm qrc qml_ui/mobile/SettingsPage/NetworkSettings.qml:249 | confirmed from APK resources |

### Remote control settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0212 | Remote control settings | Don't use network proxy (for remote access) | toggle | DontUseNetworkProxyForRemoteAccess | libfdm qrc qml_ui/mobile/SettingsPage/RemoteControlSettings.qml:16 | confirmed from APK resources |

### Manifest

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0213 | Manifest | Cleartext HTTP allowed | message | usesCleartextTraffic=true | AndroidManifest.xml application | confirmed from manifest |
| FDM-0235 | Manifest | Storage permission with legacy external storage | message | WRITE_EXTERNAL_STORAGE, requestLegacyExternalStorage and preserveLegacyExternalStorage = true; no MANAGE_EXTERNAL_STORAGE | AndroidManifest.xml | confirmed from manifest |
| FDM-0265 | Manifest | Android system backup allowed | message | allowBackup=true, fullBackupOnly=false | AndroidManifest.xml application | confirmed from manifest |
| FDM-0279 | Manifest | Requested permission set | list | INTERNET, ACCESS_NETWORK_STATE, WRITE_EXTERNAL_STORAGE, POST_NOTIFICATIONS, FOREGROUND_SERVICE, FOREGROUND_SERVICE_SPECIAL_USE, WAKE_LOCK, RECEIVE_BOOT_COMPLETED, CAMERA, RECORD_AUDIO, MODIFY_AUDIO_SETTINGS, BLUETOOTH, AD_ID, BIND_GET_INSTALL_REFERRER_SERVICE | AndroidManifest.xml uses-permission (14 entries) | confirmed from manifest |
| FDM-0280 | Manifest | No account or sign-in | message | No login UI in the mobile QML; the only identifiers are the remote-control ID and analytics IDs | Whole mobile QML set (no sign-in page) | inferred from symbols or loose strings |

### Scheduler dialog

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0214 | Scheduler dialog | Per-download Scheduler switch | toggle | 'Start and pause downloads at specified time'; works for a multi-selection | libfdm qrc qml_ui/mobile/Dialogs/SchedulerDialog.qml:49-59 | confirmed from APK resources |
| FDM-0215 | Scheduler dialog | From / To time pickers and 'All the day' | action | Minutes resolution; 'All the day' = 00:00–24:00 | libfdm qrc qml_ui/mobile/Dialogs/SchedulerDialog.qml:80-145; libfdm qrc qml_ui/mobile/BaseElements/V2/TimePicker_V2.qml | confirmed from APK resources |
| FDM-0216 | Scheduler dialog | Weekday selection and 'Everyday' | list | Sun–Sat check boxes, first day follows the locale; Apply disabled until a day is chosen ('Set days of the week to enable Scheduler') | libfdm qrc qml_ui/mobile/Dialogs/SchedulerDialog.qml:169-285; libfdm qrc qml_ui/common/Tools/SchedulerTools.qml:22 | confirmed from APK resources |
| FDM-0217 | Scheduler dialog | Schedule remembered as default for new downloads | message | EnableSchedulerForNewDownloads + ScheduleForNewDownloads saved when set from the add page | libfdm qrc qml_ui/common/Tools/SchedulerTools.qml (setSchedule) | confirmed from APK resources |

### Background

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0218 | Background | Alarm that starts the service at the next schedule time | message | MyAlarmReceiver + setStartServiceAlarm / AndroidAppServiceStartScheduler | AndroidManifest.xml receiver MyAlarmReceiver; classes.dex org.freedownloadmanager.fdm.Tools.setStartServiceAlarm; libfdm symbol AndroidAppServiceStartScheduler | confirmed from manifest |
| FDM-0220 | Background | Service relaunch when the charger is connected | message | AutoStartBroadcastReceiver also listens to ACTION_POWER_CONNECTED | AndroidManifest.xml receiver AutoStartBroadcastReceiver | confirmed from manifest |
| FDM-0234 | Background | Removable-storage monitoring | message | MEDIA_MOUNTED / MEDIA_UNMOUNTED receiver; periodic refresh fallback; feeds the 'Disk is missing' state | classes.dex org.freedownloadmanager.fdm.AndroidStoragesManager$MediaBroadcastReceiver; libfdm string 'No storages mount/unmount events from OS…' | inferred from symbols or loose strings |
| FDM-0245 | Background | Wake lock while the service runs | message | WAKE_LOCK permission; acquireWakeLock / releaseWakeLock | AndroidManifest.xml WAKE_LOCK; classes.dex org.freedownloadmanager.fdm.MyService (acquireWakeLock) | confirmed from manifest |
| FDM-0281 | Background | Foreground service of type specialUse | message | Subtype text: 'This service is used to perform downloads created by the user which could take more than 6 hours to complete, so dataSync is not suitable anymore.' | AndroidManifest.xml service MyService foregroundServiceType=0x40000000, PROPERTY_SPECIAL_USE_FGS_SUBTYPE | confirmed from manifest |
| FDM-0282 | Background | Download engine in a separate ':service' process | message | Same native library started with the '-service' argument; UI and engine talk over local IPC | AndroidManifest.xml service MyService process=':service', meta-data android.app.arguments='-service'; libfdm symbols VhIpc* | confirmed from manifest |

### Folder picker

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0231 | Folder picker | In-app folder picker with storage switcher | screen | 'Select folder' / 'Select file'; storages from Android volumes (label, primary, removable); breadcrumb path; 'Empty folder' | libfdm qrc qml_ui/mobile/FilePicker/FilePickerPage.qml:45-353; StorageListView.qml; classes.dex org.freedownloadmanager.fdm.AndroidStoragesInfos$StorageInfo | confirmed from APK resources |
| FDM-0232 | Folder picker | Create folder | action | Dialog 'Create folder' | libfdm qrc qml_ui/mobile/Dialogs/CreateFolderDialog.qml:17 | confirmed from APK resources |
| FDM-0233 | Folder picker | Sort folder content | list | By date / By name / By size, Ascending / Descending (New UI: Old, Newest, A-Z, Z-A, By size: small / large) | libfdm qrc qml_ui/mobile/FilePicker/FilePickerSortDialog.qml:17-124; FilePicker/V2/FilePickerSortModeDrawer_V2.qml:14-46 | confirmed from APK resources |

### Sounds settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0242 | Sounds settings | Use sounds | toggle | EnableSoundNotifications | libfdm qrc qml_ui/mobile/SettingsPage/SoundsSettings.qml:34 | confirmed from APK resources |
| FDM-0243 | Sounds settings | Per-event sounds | list | Downloads added / Downloads completed / Downloads failed / No active downloads; each with play (test), mute (clear) and browse-file buttons | libfdm qrc qml_ui/mobile/SettingsPage/SoundsSettings.qml:122-137 | confirmed from APK resources |

### Permissions dialog

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0244 | Permissions dialog | Missing-permissions dialog | action | '%1 is missing permissions': Storage '(required)' and Notifications with reasons; 'Grant permissions', 'Don't show again', Quit / Close; hint to use the system Application details screen | libfdm qrc qml_ui/mobile/Dialogs/OsPermissionsDialog.qml:23-96; fdm_ar.qm ctx AppAndroidPermissionsManager | confirmed from APK resources |

### Localisation

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0251 | Localisation | Arabic translation and right-to-left layout | message | fdm_ar.qm: 1,429 main strings + 32 torrent strings; LayoutMirroring enabled for RTL locales | libfdm qrc translations/main/fdm_ar.qm, translations/torrents/fdm_ar.qm; libfdm qrc qml_ui/mobile/main.qml (LayoutMirroring) | confirmed from APK resources |

### Layout

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0252 | Layout | Material-style controls | message | Qt Quick Controls Material; IBM Plex Sans font bundled | libfdm qrc qml_ui/mobile/main.qml (Material.*); libfdm qrc fonts/IBMPlexSans | confirmed from APK resources |
| FDM-0253 | Layout | Adaptive layout for small screens and rotation | message | smallScreen < 500 px, verySmallScreen < 400 px; orientation unspecified | libfdm qrc qml_ui/mobile/main.qml (smallScreen, verySmallScreen); mobile/Tools/AdaptiveTools.qml; AndroidManifest.xml screenOrientation -1 | confirmed from APK resources |

### Settings

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0254 | Settings | Settings map | screen | Language, general switches, Downloads settings, Network settings, Traffic limits, Sounds settings, BitTorrent settings, Remote control settings, Advanced settings, Troubleshooting (hidden) | libfdm qrc qml_ui/mobile/SettingsPage/SettingsPage.qml:19-154 | confirmed from APK resources |
| FDM-0255 | Settings | Reset settings | action | 'Default settings' — 'Restore default settings?'; enabled only when something differs from defaults | libfdm qrc qml_ui/mobile/SettingsPage/SettingsPage.qml:173-198 | confirmed from APK resources |
| FDM-0270 | Settings | 'Restart is required' link that restarts the app | action | Process restart through ProcessPhoenix ('triggering rebirth') | libfdm qrc qml_ui/mobile/SettingsPage/RestartRequiredLabel.qml:16; AndroidManifest.xml activity com.jakewharton.processphoenix.ProcessPhoenix; classes.dex org.freedownloadmanager.fdm.MyActivity.scheduleRebirth | confirmed from APK resources |

### Troubleshooting

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0258 | Troubleshooting | Hidden Troubleshooting page | screen | Revealed by tapping the settings title several times (NClicksTrigger); 'Hide' link removes it again | libfdm qrc qml_ui/mobile/SettingsPage/BaseSettingsPage.qml:41-53; TroubleshootingSettings.qml:13,180; libfdm qrc qml_ui/common/NClicksTrigger.qml | confirmed from APK resources |
| FDM-0259 | Troubleshooting | Archive logs... / Archive service data... | action | Saves a ZIP ('Zip files (*.zip)') through a file dialog; 'Failed' on error | libfdm qrc qml_ui/mobile/SettingsPage/TroubleshootingSettings.qml:48-72; libfdm symbol AppServiceFilesArchiver | confirmed from APK resources |
| FDM-0260 | Troubleshooting | Enable enhanced logging | toggle | Debug verbosity; restart required | libfdm qrc qml_ui/mobile/SettingsPage/TroubleshootingSettings.qml:81 | confirmed from APK resources |
| FDM-0261 | Troubleshooting | Enable LT alerts logging | toggle | libtorrent alerts; restart required | libfdm qrc qml_ui/mobile/SettingsPage/TroubleshootingSettings.qml:99 | confirmed from APK resources |
| FDM-0262 | Troubleshooting | Enable downloads management logging | toggle | Restart required | libfdm qrc qml_ui/mobile/SettingsPage/TroubleshootingSettings.qml:116 | confirmed from APK resources |
| FDM-0263 | Troubleshooting | Debug links 'Show GP vote offer UI' / 'Show Support project UI' | action | Untranslated developer test links | libfdm qrc qml_ui/mobile/SettingsPage/TroubleshootingSettings.qml | confirmed from APK resources |

### Bug report

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0266 | Bug report | Submit a bug report page | screen | Title, Description, Name, E-mail, 'Attach %1 log files (recommended)', 'Required fields', Submit / Submitting; posts to up.freedownloadmanager.org/fdm6/bug_report/ | libfdm qrc qml_ui/mobile/SubmitBugReportPage.qml:14-140; libfdm string https://up.freedownloadmanager.org/fdm6/bug_report/ | confirmed from APK resources |

### About

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0268 | About | About dialog | message | 'Version %1 (%2)', build date, copyright '© %1, %2-%3'; third-party library notices (FFmpeg LGPL, OpenSSL) | libfdm qrc qml_ui/mobile/Dialogs/AboutDialog.qml:16-53; libfdm symbol CppQmlAppThirdPartyLibsInfos | confirmed from APK resources |

### Crash handling

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0269 | Crash handling | Crash reporter with automatic restart | message | 'An internal error occurred. %1 needs to be restarted for further use.', 'Restart %1 automatically', 'Failed to send the report. Check your Internet connection.' | fdm_ar.qm ctx CrashReporter | confirmed from APK resources |

### Remote control

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0271 | Remote control | Connect to remote FDM (desktop) by ID | action | 'Here you can connect to %1 running on your Windows/macOS/Linux PC'; ID field (upper-cased); ID and QR code are shown in the desktop Preferences page | libfdm qrc qml_ui/mobile/Dialogs/ConnectToRemoteAppDialog.qml:20-94; libfdm qrc qml_ui/mobile/BaseElements/MainMenuHelper.qml:85 | confirmed from APK resources |
| FDM-0272 | Remote control | Pair by scanning a QR code | action | QRCodeScannerActivity (ZXing) with CAMERA permission; toast 'Please grant camera permission to use the QR scanner' | libfdm qrc qml_ui/mobile/Dialogs/ConnectToRemoteAppDialog.qml:31; AndroidManifest.xml activity QRCodeScannerActivity, permission CAMERA; fdm_ar.qm ctx Toast | confirmed from APK resources |
| FDM-0273 | Remote control | Automatically connect at start-up | toggle | 'Automatically connect at %1 startup' | libfdm qrc qml_ui/mobile/Dialogs/ConnectToRemoteAppDialog.qml:80 | confirmed from APK resources |
| FDM-0274 | Remote control | Remote session screens | message | 'Connecting to remote %1 (%2)...', 'Getting data from remote %1 (%2)...', 'Loading', 'Connection to %1', 'Error: %1', Retry / Cancel / Abort; window title 'Remote connection to %1'; label 'remote control'; 'Disconnect from remote %1' | libfdm qrc qml_ui/mobile/WaitingPage.qml:12-57; mobile/main.qml:60; fdm_ar.qm ctx AppRcClientLoadManager | confirmed from APK resources |
| FDM-0275 | Remote control | Relay through a vendor master server over TLS | message | fdmrc.freedownloadmanager.org; bundled CA certificate; password inside the pairing URL | libfdm strings fdmrc.freedownloadmanager.org, ':/remote_control/ca.cer'; libfdm qrc remote_control/ca.cer | inferred from symbols or loose strings |
| FDM-0276 | Remote control | Local-only actions hidden during a remote session | message | Open, Show in folder, Share file, Move to and Settings are disabled while connected | libfdm qrc qml_ui/mobile/DownloadsViewItemContextMenu.qml (App.rc.client.active); mobile/V2/MainPageFooter_V2.qml | confirmed from APK resources |

### Third-party SDKs

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0277 | Third-party SDKs | Google Analytics for Firebase | message | AppMeasurement services / receiver, FirebaseInitProvider, AD_ID and install-referrer permissions; no opt-out switch found in the mobile settings | AndroidManifest.xml (AppMeasurementService, FirebaseInitProvider, com.google.android.gms.permission.AD_ID); classes.dex org.freedownloadmanager.fdm.MyActivity.mFirebaseAnalytics | confirmed from manifest |

### Telemetry

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0278 | Telemetry | Vendor telemetry endpoint | message | up.freedownloadmanager.org/fdm6/report/ with telemetryEvent / telemetryCategory parameters, app version, OS version, architecture, locale; the Telemetry feature flag is not registered in this build, so it may be inactive on Android | libfdm strings https://up.freedownloadmanager.org/fdm6/report/, '&telemetryEvent='; symbols QtAppTelemetryModule, AppSettingsTelemetry | inferred from symbols or loose strings |

### Build

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0284 | Build | 64-bit only build, Android 9+ | message | Only lib/arm64-v8a; minSdk 28, targetSdk 36; 16 KB page-size link flags in the FFmpeg build | APK lib/ folder list; AndroidManifest.xml uses-sdk | confirmed from manifest |

### Business model

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0285 | Business model | No advertising SDK and no in-app billing | message | No ad-network or billing classes in classes.dex; AD_ID permission comes with Firebase Analytics | classes.dex package list (no com.google.android.gms.ads, no com.android.billingclient) | inferred from symbols or loose strings |
| FDM-0286 | Business model | Donation prompts | action | Menu 'Support development'; banner 'Help shape %1' with 'Suggest & Support'; 'Support the project' / 'Thank you for using %1!'; dismissible | libfdm qrc qml_ui/mobile/DonateBannerStrip.qml:64-74; mobile/BaseElements/MainMenuHelper.qml:89; common/UiCoreBase.qml:10-11 | confirmed from APK resources |
| FDM-0287 | Business model | In-app rating prompt | action | 'Enjoy %1?' Not, really / Yes! -> 'Thanks a lot! Please rate on Google Play.' (OK, sure! / No, thanks / Later) or 'Let's make it better together! Give us your feedback.' | libfdm qrc qml_ui/mobile/Core/AppReviewUiCore.qml; mobile/V2/AppReview_V2.qml; classes.dex org.freedownloadmanager.fdm.Tools.openAppMarketUrl | confirmed from APK resources |

### Distribution

| ID | Screen | Item (English string) | Type | Options / default / limits | Evidence | Confidence |
|---|---|---|---|---|---|---|
| FDM-0288 | Distribution | Updates delivered by Google Play | message | In-app updater switched off (see update toggles); market:// link used for the store page | classes.dex org.freedownloadmanager.fdm.Tools (market://details?id=); libfdm disassembly (Updates feature not registered) | inferred from symbols or loose strings |

## 5. Present in the APK resources but not part of the Android interface (not counted in the CSV)

These strings and QML files belong to the desktop interface compiled into the same library. No mobile QML file references them, so they are listed for awareness only.

- **Tags:** Add tag, Edit tag, tag colour, extensions auto-assigned to a tag, per-tag default folder, Untag.
- **Export / import:** Export all / selected / completed downloads (own format, CSV, list of URLs), Import downloads, Export / Import settings.
- **Antivirus:** select antivirus, path, arguments with `%path%`, automatic virus check after download.
- **Add-ons (plugins):** Add-ons page, install from `.fda` file, automatic add-on updates, dangerous-permission warnings, Python and Deno dependency installers, "Allow add-ons to use web browser cookies".
- **Browser integration:** capture from desktop browsers, skip domains / extensions, minimum size, INSERT-key bypass.
- **Media pickers:** Quality, Max. video quality, File type (Video / Audio), Download subtitles + language list, Add dates to files names, Language for batches.
- **Power:** Auto shutdown (Shutdown / Sleep / Hibernate), "Prevent sleep mode when downloading files that don't support resuming".
- **Torrent extras:** Monitor folder for new .torrent files, Automatically delete .torrent files once the download is finished, default torrent client and magnet association.
- **Other:** Create portable version, update dialog and What's new, system tray and Dock options, per-download standalone window, user-defined ordering of the list, columns, compact view, "Customize sounds" dialog, remote-control server ("Remote access to FDM is enabled").

## 6. Things looked for and not found in the Android build

Home-screen widget, Quick Settings tile, launcher shortcuts, floating overlay, clipboard monitoring in the background, per-download speed limit, per-download thread count, custom User-Agent or header fields, cookie import, per-download proxy, proxy user / password fields (the keys exist, the mobile page has no fields), named queues, drag reordering, categories editor, statistics or speed graph, app lock or private mode, in-app purchases, advertising, archive extraction, built-in media player, ad blocker, browser history screen, incognito mode, download list export / import, settings export / import, cloud backup.
