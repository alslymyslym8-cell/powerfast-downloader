# Turbo Download Manager for Android 8.05: feature and settings inventory from the APK

Package `com.okythoos.android.tdmpro`, versionName 8.05 (versionCode 805), minSdk 26, targetSdk 34. Static reading only: resources.arsc, binary XML, dex string pools and method references, manifest. Nothing from the APK was executed. Inventory rows: 241 (IDs TDM-0001 to TDM-0241), the same IDs as `turbodm_apk_delta.csv` and `turbodm_merge_map.csv`.

## 1. Headline findings

- **Settings**: 70 preference entries decoded from 13 settings XML files (15 categories); 61 are real settings or actions and 9 are navigation entries on the settings home. Three screens are empty shells (debug, embedded-link search, service).
- **Limits in this build**: connections per download 1-9 (default 3); simultaneous downloads 1-4 (default 1); per-download speed slider 0-1000 with 1000 = MAX; buffer 512 B to 128 KiB (default 32 KiB); read timeout 20-60 s (default 20 s); auto-retry trials 1-20 (default 5); queue retry interval 2-60 min (default 5).
- **Multi-network**: one list setting with four modes, default single network. The mechanism visible in code is `ConnectivityManager.getAllNetworks()` plus per-`Network` `openConnection` / `bindSocket` / `getSocketFactory`, with a second path that binds sockets to a `NetworkInterface` address. No `requestNetwork` or `registerNetworkCallback` call appears in the app code.
- **"Turbo" is not multi-source**: the only Turbo setting is "Maximize All Open Connections". There are no mirror, multi-URL or Metalink strings, fields or tables.
- **Protocols**: HTTP, HTTPS and `data:` only. FTP/FTPS are explicitly rejected. No torrent, HLS/DASH downloader, proxy setting or scheduler exists.
- **Browser**: built on Mozilla Android Components with the system WebView engine (not GeckoView). It is the launcher screen.
- **Hidden and dormant items**: 28 preference keys are read in code but not declared in any settings XML, and 250 of the 686 app strings are not referenced by code or XML in 8.05 (e.g. overwrite policy, exit action, upload, plugins). These rows are marked "likely".
- **Arabic**: no app translation. App strings exist in English, Spanish, French, Italian and Portuguese only.
- **SDKs**: Google Mobile Ads (AdMob) with UMP consent and the gms measurement classes; AndroidX incl. WorkManager and Room; Mozilla Android Components; Material; Kotlin coroutines. No billing, Firebase SDK, Crashlytics or other ad network.

## 2. Method and evidence classes

| Evidence | Meaning | Rows |
|---|---|---|
| P | confirmed from APK preference XML | 69 |
| S | confirmed from strings | 73 |
| M | confirmed from manifest | 17 |
| L | confirmed from APK layout/menu XML | 26 |
| C | inferred from code strings | 56 |

Resource file paths in the APK are obfuscated, so XML files were located through the resource table (type and name to path) and decoded with androguard. String usage was tested by scanning the dex files for each resource id constant and the decoded XML for references; a string with no hit is called "unreferenced". App code is R8-obfuscated (short class names), so code findings rest on string constants and on framework method references only.

### Preference XML census

| File | Categories | Entries | Types |
|---|---|---|---|
| settings_autoretry.xml | 2 | 6 | CheckBoxPreference 4, ListPreference 2 |
| settings_background.xml | 1 | 4 | Preference 4 |
| settings_debug.xml | 0 | 0 | - |
| settings_file.xml | 1 | 5 | Preference 1, CheckBoxPreference 4 |
| settings_main.xml | 2 | 9 | Preference 9 |
| settings_network.xml | 1 | 4 | CheckBoxPreference 3, ListPreference 1 |
| settings_notifications.xml | 1 | 9 | CheckBoxPreference 8, ListPreference 1 |
| settings_searchwebpages.xml | 1 | 0 | - |
| settings_service.xml | 1 | 0 | - |
| settings_speedopt.xml | 1 | 8 | OkySeekBarPreference 3, ListPreference 2, Preference 2, CheckBoxPreference 1 |
| settings_thumbnails.xml | 2 | 10 | CheckBoxPreference 8, ListPreference 2 |
| settings_userinterface.xml | 1 | 2 | CheckBoxPreference 1, ListPreference 1 |
| settings_webbrowser.xml | 1 | 13 | Preference 4, ListPreference 2, CheckBoxPreference 7 |
| **Total** | **15** | **70** | |

## 3. Inventory by screen

### Settings > Downloads

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0001 | Settings > Downloads | Engine / Download Speed | Max Connections | SeekBar | SeekBar "Max Connections": range 1-9, default 3; summary "More connections increase speed, though too many might cause failures." | numDownThreadsPref; @integer/numDownloadsConnsDefault=3; @integer/maxDownloadsConnsDefault=9; min 1 set in code | confirmed from APK preference XML |
| TDM-0002 | Settings > Downloads | Queue / Download Speed | Max Downloads (simultaneous) | SeekBar | SeekBar "Max Downloads": range 1-4, default 1; summary "Too Many Downloads running at the same time might cause slowness or failures." | numConcurrDownloadsPref; @integer/numConcurrentDownloadsDefault=1; @integer/maxConcurrentDownloadsDefault=4 | confirmed from APK preference XML |
| TDM-0003 | Settings > Downloads | Engine / Download Speed | Max Speed per download | SeekBar | SeekBar "Max Speed" (summary "Max Speed per download"): 0-1000, default 1000 shown as "MAX" (unlimited). Code maps value/1000 x 5,242,880 bytes/s, i.e. up to about 5 MB/s in about 5.2 KB/s steps (scale inferred from code). | maxSpeedDownloadPref; @integer/maxSpeedDownloadDefault=1000 | confirmed from APK preference XML |
| TDM-0004 | Settings > Downloads | Network / Multi-network | Multiple Network Boost | List | List "Multiple Network Boost": Wifi Only (Single) / Any (Single) / All (Multiple: Wifi and Cell) / User Defined; default "Any (Single)" (value 1); summary "Choose Multiple Networks for Faster Speeds". | networkAdapterTypePref; entries listNetworkAdapterTypeArray; values 0,1,2,3 | confirmed from APK preference XML |
| TDM-0005 | Settings > Downloads | Network / Multi-network | Network mode: Wifi Only (Single) | List option | Option value 0 of Multiple Network Boost: downloads use Wi-Fi only, single network. | networkAdapterTypePref=0; string WifiOnly; enum WifiOnly | confirmed from APK preference XML |
| TDM-0006 | Settings > Downloads | Network / Multi-network | Network mode: Any (Single) | List option | Option value 1 (default): one network, whichever the system provides. | networkAdapterTypePref=1; string AnyNetwork; enum AnyNetwork | confirmed from APK preference XML |
| TDM-0007 | Settings > Downloads | Network / Multi-network | Network mode: All (Multiple: Wifi and Cell) | List option | Option value 2: connections of one download are spread over all active networks (Wi-Fi and cellular) at once. | networkAdapterTypePref=2; string AllMultiple; enum AllMultiple | confirmed from APK preference XML |
| TDM-0008 | Settings > Downloads | Network / Multi-network | Network mode: User Defined | List option | Option value 3: only the networks ticked in "User Defined Networks" are used. | networkAdapterTypePref=3; string UserDefined; enum UserDefined | confirmed from APK preference XML |
| TDM-0009 | Settings > Downloads | Network / Multi-network | User Defined Networks chooser | Dialog (multi-choice) | Preference "User Defined Networks" opens a multi-choice dialog titled "Networks" listing detected adapters; the selection is stored as a comma-separated list. | networkAdapterTypeCustomListPref; stored in networkAdaptersListPref (code, default empty) | confirmed from APK preference XML |
| TDM-0010 | Settings > Downloads | Network / Multi-network | Enable Wifi and Mobile (system settings shortcut) | Action | Preference "Enable Wifi and Mobile": opens system data settings; help text says to enable Mobile Data and, on some devices, add the app to "Mobile Data Only Apps"; multiple network icons appear on the download row when it works. | enableMobileDataOnlyAppsPref; string enableMobileDataOnlyAppsSummary; intent android.settings.DATA_USAGE_SETTINGS (code) | confirmed from APK preference XML |
| TDM-0011 | Settings > Downloads | Engine / Download Speed | Maximize All Open Connections (Turbo mode) | Checkbox | Checkbox "Maximize All Open Connections": "Use All Available Connections to Maximize Speed (Recommended)"; default on. This is the only setting behind the "Turbo" label; no mirror or multi-source option exists. | enableTurboModePref; default true | confirmed from APK preference XML |
| TDM-0012 | Settings > Downloads | Engine / Download Speed | Buffer Size | List | List "Buffer Size": 512, 1024, 2048, 4096, 8192, 16384, 32768, 65536, 131072 bytes; default 32768; summary "Large buffer size is better for High End devices". | bufferSizePref; listBufferSizeArray; unused "Lite" array adds 262144 and 524288 | confirmed from APK preference XML |

### Settings > Keep Alive (Network)

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0013 | Settings > Keep Alive (Network) | Network / Network | Keep Wifi On | Checkbox | Checkbox "Keep Wifi On": "Keeps Wifi On While Downloading"; default on. | wifiOnPref; WifiManager.WifiLock in code | confirmed from APK preference XML |
| TDM-0014 | Settings > Keep Alive (Network) | Network / Network | Connection Read Timeout | List | List "Connection Read Timeout": 20 secs / 30 secs / 45 secs / 1 min; default 20 s; "Download stops if no data are received within amount of time". | connTimeoutIntervalPref; values 20000,30000,45000,60000 | confirmed from APK preference XML |
| TDM-0015 | Settings > Keep Alive (Network) | Network / Network | Keep Alive (HTTP) | Checkbox | Checkbox "Keep Alive": "Keep Http Connections Alive. (Do Not modify Unless Certain!)"; default off (sends Connection: close when off). | enableKeepAlivePref; default false | confirmed from APK preference XML |
| TDM-0016 | Settings > Keep Alive (Network) | Engine / Network | Defensive Connection | Checkbox | Checkbox "Defensive Connection": "Reduce errors due to Servers not supporting multiple Connections"; default on. | connModeDefPref; default true | confirmed from APK preference XML |

### Settings > Automatic Download Retry/Reconnect

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0017 | Settings > Automatic Download Retry/Reconnect | Engine / Auto retry | Reconnect when Downloads disconnect | Checkbox | Checkbox "Reconnect when Downloads disconnect (Recommended)"; default on. | autoReconnectFailedDownloadsPref; default true | confirmed from APK preference XML |
| TDM-0018 | Settings > Automatic Download Retry/Reconnect | Engine / Auto retry | Auto Retry upon Internet Available | Checkbox | Checkbox "Auto Retry upon Internet Available": "Automatic Retry when device is reconnected to the Internet (Recommended)"; default on. | autoRetryWhenInternetAvailPref; default true | confirmed from APK preference XML |
| TDM-0019 | Settings > Automatic Download Retry/Reconnect | Scheduling/Automation / Auto retry | Retry Queue on Time Interval | Checkbox | Checkbox "Retry Queue on Time Interval": "Retry Queue periodically (Recommended)"; default off. | autoRetryQueueOnIntervalPref; default false; AlarmManager.setAndAllowWhileIdle in code | confirmed from APK preference XML |
| TDM-0020 | Settings > Automatic Download Retry/Reconnect | Scheduling/Automation / Auto retry | Retry Queue Time Interval | List | List "Retry Queue Time Interval": 2, 5, 10, 15, 30, 45 min, 1 hour; default 5 min; enabled only when "Retry Queue on Time Interval" is on. | autoRetryIntervalPref; dependency autoRetryQueueOnIntervalPref; values 2,5,10,15,30,45,60 | confirmed from APK preference XML |
| TDM-0021 | Settings > Automatic Download Retry/Reconnect | Network / Auto retry > Advanced | Use Only Wifi on Auto-Retry | Checkbox | Checkbox "Use Only Wifi on Auto-Retry": "Prevents Mobile Data Charges. (Recommended)"; XML default off (code fallback reads true when unset). | autoRetryOnlyWifiPref; XML default false | confirmed from APK preference XML |
| TDM-0022 | Settings > Automatic Download Retry/Reconnect | Engine / Auto retry > Advanced | Max Auto Retry Trials | List | List "Max Auto Retry Trials": 1-20; default 5; "Maximum number of Trials before Giving up". After the limit: "Download reached Max Auto Retries, please resume manually". | autoRetryTrialsPref; DB column TRIALS | confirmed from APK preference XML |
| TDM-0023 | Settings > Automatic Download Retry/Reconnect | Scheduling/Automation / Auto retry | Interval-retry reliability warning | Message | Warning text: auto-retry intervals are not guaranteed on newer Android and may not work with the screen off; keep the app visible, screen on and charger plugged in for large downloads. | string autoRetryOnIntervalWarning | confirmed from strings |

### Settings > Background

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0024 | Settings > Background | Network / Background | Keep Wifi On during Sleep (system shortcut) | Action | Preference "Keep Wifi On during Sleep": "Tap here to change"; opens the system Wi-Fi settings screen. | keepWifiOnDuringSleepPref; intent android.settings.WIFI_IP_SETTINGS (code) | confirmed from APK preference XML |
| TDM-0025 | Settings > Background | Platform integration / Background | Background Mobile Data status and shortcut | Action + status | Preference "Background Mobile Data": summary shows Restricted / Not Restricted / Allowed and opens the per-app data-saver exception screen. | showBackgroundRestriction; ConnectivityManager.getRestrictBackgroundStatus; android.settings.IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS | confirmed from APK preference XML |
| TDM-0026 | Settings > Background | Platform integration / Background | Battery Optimization status and shortcut | Action + status | Preference "Battery Optimization": summary shows Enabled / Disabled and opens the ignore-battery-optimisation settings. | showBatteryOptSettings; PowerManager.isIgnoringBatteryOptimizations; android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS | confirmed from APK preference XML |
| TDM-0027 | Settings > Background | Platform integration / Background | Battery Saver status and shortcut | Action + status | Preference "Battery Saver": "Tap here to Modify Battery Saver settings for performance"; shows Enabled / Disabled. | showOtherBatterySettings; PowerManager.isPowerSaveMode; android.settings.BATTERY_SAVER_SETTINGS | confirmed from APK preference XML |
| TDM-0028 | Settings > Background | Platform integration / Background | Battery optimisation warning dialog | Dialog | Dialog: "This app is Battery Optimized or Background Restricted. Downloads might be slow and disconnect if the app is in the background or the device screen is off"; choice remembered. | strings batteryOptimizationInstructions, optimizedInstructions, notOptimizedInstructions; flag batteryOptimizationRememberPref | confirmed from strings |

### Settings > Storage

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0029 | Settings > Storage | Files/Storage / Storage | Download Save Directory | Action | Preference "Download Save Directory": "Directory where Downloads are Saved"; opens the directory picker; confirmation "Directory is set to ...". | showDownloadDir; strings showDownloadDirSummary, directorySetTo; lastDir | confirmed from APK preference XML |
| TDM-0030 | Settings > Storage | Files/Storage / Storage | Preallocate File Space on Disk | Checkbox | Checkbox "Preallocate File Space on Disk (Needs Resolve File Information)"; default off; status "Allocating Space"; error "Could not preallocate file". | preallocateFileSizePref; default false; RandomAccessFile.setLength in code | confirmed from APK preference XML |
| TDM-0031 | Settings > Storage | Capture / Storage | Add Title to Links | Checkbox | Checkbox "Add Title to Links": "Add title to links, images, and videos when available"; default off. | enableTagTitlePref; default false | confirmed from APK preference XML |
| TDM-0032 | Settings > Storage | Capture / Storage | Add webpage Title to Videos | Checkbox | Checkbox "Add webpage Title to Videos": "Add webpage Title to Videos when server info is missing"; default off. | addPageTitleToFileWhenMissingName; default false | confirmed from APK preference XML |
| TDM-0033 | Settings > Storage | Files/Storage / Storage | Add media to Device Media Library | Checkbox | Checkbox "Add media to Device Media Library"; default off; uses the media scanner. | addMediaToLibraryPref; default false; android.intent.action.MEDIA_SCANNER_SCAN_FILE | confirmed from APK preference XML |
| TDM-0034 | Settings > Storage | Files/Storage / Storage | SD card / SAF folder access | Dialog | Folder access through ACTION_OPEN_DOCUMENT_TREE with persistable URI permission; texts "Your Device supports Downloading to External SD Card", "Select Storage", "Root Folder", "SD card is not mounted". | strings deviceSupportsWriteSD, SelectStorage, sd_card_not_mounted; code enableSDCardAccessApiPref, takePersistableUriPermission | confirmed from strings |
| TDM-0035 | Settings > Storage | Files/Storage / Storage | Private (internal-only) storage mode | Hidden flag | Hidden flag for app-private storage: "Internal Only", "Open Private File", "Sharing contents of private file with external app, are you sure?", "Cannot change Directory, Disable Private Storage first". No toggle in the shipped settings XML. | enablePrivateStoragePref (code, default false); strings InternalOnly, OpenPrivateFile, SharingPrivateContentsWithExternalAppQ, CannotChangeDirDisablePrivateStorage | confirmed from strings |
| TDM-0036 | Settings > Storage | Files/Storage / Storage | Download directory validation messages | Message | Messages: "Directory is already used for Android Downloads, please create/choose another directory", "Directory is not supported", "Error: Download directory is not writable!", "Directory does not exist or inaccessible ... then Resume Download". | strings DirectoryAlreadyUsedForDownloads, DirectoryNotSupported, downloadDirNotWriteable, DirectoryNotExists | confirmed from strings |

### Settings > Thumbnails

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0037 | Settings > Thumbnails | Interface / Thumbnails | Enable Thumbnails | Checkbox | Checkbox "Enable Thumbnails (Video, Images)"; default on. | enableThumbnailsPref; default true | confirmed from APK preference XML |
| TDM-0038 | Settings > Thumbnails | Notifications/Widgets / Thumbnails | Notification Thumbnails | Checkbox | Checkbox "Notification Thumbnails": "Enable Notification Thumbnails"; default off. | enableThumbnailsNotifPref; default false | confirmed from APK preference XML |
| TDM-0039 | Settings > Thumbnails | Appearance / Thumbnails | Icon/Thumbnail Size | List | List "Icon/Thumbnail Size": Small / Medium / Large / Very Large; default Large (value 4); "Large Size might Slow Down UI"; depends on Enable Thumbnails. | iconSizePref; values 2,3,4,5; dependency enableThumbnailsPref | confirmed from APK preference XML |
| TDM-0040 | Settings > Thumbnails | Appearance / Thumbnails | Icon/Thumbnail Quality | List | List "Icon/Thumbnail Quality": Low Quality / High Quality / Ultra High Quality; default High (value 2); "High quality might slow down the device". | thumbnailQualityPref; values 1,2,3; dependency enableThumbnailsPref | confirmed from APK preference XML |
| TDM-0041 | Settings > Thumbnails | Capture / Thumbnails > Advanced | Image Preview for URL Link | Checkbox | Checkbox "Image Preview for URL Link"; default on. | enableImagePreviewPref; default true | confirmed from APK preference XML |
| TDM-0042 | Settings > Thumbnails | Capture / Thumbnails > Advanced | Retrieve File Size for Images | Checkbox | Checkbox "Retrieve File Size for Images"; default on. | enableImageSizePref; default true | confirmed from APK preference XML |
| TDM-0043 | Settings > Thumbnails | Capture / Thumbnails > Advanced | Video Preview for URL Link | Checkbox | Checkbox "Video Preview for URL Link"; default off; related text "Uses Network Data to generate thumbnails". | enableVideoPreviewPref; default false | confirmed from APK preference XML |
| TDM-0044 | Settings > Thumbnails | Capture / Thumbnails > Advanced | Video Preview for large files only | Checkbox | Checkbox "Video Preview for large files only"; default on. | enableVideoPreviewLargeOnlyPref; default true | confirmed from APK preference XML |
| TDM-0045 | Settings > Thumbnails | Capture / Thumbnails > Advanced | Retrieve File Size for Videos | Checkbox | Checkbox "Retrieve File Size for Videos"; default on; "Warning! Uses Network Data to retrieve info". | enableVideoSizePref; default true | confirmed from APK preference XML |
| TDM-0046 | Settings > Thumbnails | Media / Thumbnails > Advanced | Enable Photo Strip | Checkbox | Checkbox "Enable Photo Strip"; default off; "Warning! Requires more memory". | enablePhotoStripPref; default false; layout photo_controller thumbnail_list | confirmed from APK preference XML |

### Settings > Notifications

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0047 | Settings > Notifications | Notifications/Widgets / Notifications | Enable Notifications | Checkbox | Checkbox "Enable Notifications"; default on; parent of the other notification options. | notifPref; default true | confirmed from APK preference XML |
| TDM-0048 | Settings > Notifications | Notifications/Widgets / Notifications | Show Multiple Notifications | Checkbox | Checkbox "Show Multiple Notifications": "Show Notification for each Download"; default on; depends on Enable Notifications. | multiNotifPref; default true; dependency notifPref | confirmed from APK preference XML |
| TDM-0049 | Settings > Notifications | Notifications/Widgets / Notifications | Notify On Start | Checkbox | Checkbox "Notify On Start": "Notify when Downloads Start"; default off. | notificationStartedPref; default false; dependency notifPref | confirmed from APK preference XML |
| TDM-0050 | Settings > Notifications | Notifications/Widgets / Notifications | Notify On Completion | Checkbox | Checkbox "Notify On Completion": "Notify when Downloads Complete"; default off. | notificationCompletedPref; default false; dependency notifPref | confirmed from APK preference XML |
| TDM-0051 | Settings > Notifications | Notifications/Widgets / Notifications | Notify On Fail | Checkbox | Checkbox "Notify On Fail": "Notify when Downloads Fail"; default off. | notificationFailedPref; default false; dependency notifPref | confirmed from APK preference XML |
| TDM-0052 | Settings > Notifications | Notifications/Widgets / Notifications | Enable Sound | Checkbox | Checkbox "Enable Sound"; default off. | soundNotifPref; default false; dependency notifPref | confirmed from APK preference XML |
| TDM-0053 | Settings > Notifications | Notifications/Widgets / Notifications | Enable Vibration | Checkbox | Checkbox "Enable Vibration"; default off; VIBRATE permission declared. | vibrationNotifPref; default false; dependency notifPref | confirmed from APK preference XML |
| TDM-0054 | Settings > Notifications | Notifications/Widgets / Notifications | Enable Lights | Checkbox | Checkbox "Enable Lights"; default off. | lightsNotifPref; default false; dependency notifPref | confirmed from APK preference XML |
| TDM-0055 | Settings > Notifications | Security/Privacy / Notifications | Lockscreen Notification Info | List | List "Lockscreen Notification Info": App Information / Download Information / None; default App Information (value 1). | notifLockscreenVisibilityPref; values 1,2,3; dependency notifPref | confirmed from APK preference XML |
| TDM-0056 | Settings > Notifications | Notifications/Widgets / Notifications | Notification channels | System | Code builds separate channels: "<app> Downloads" (low importance), "<app> Alerts" (high) and "<app> Service"; a legacy TDM_DOWNLOADS id is referenced. | channel id suffixes _DOWNLOADS, _LOW, _HIGH, _SERVICE_CHANNEL; TDM_DOWNLOADS | inferred from code strings |
| TDM-0057 | Settings > Notifications | Notifications/Widgets / Notifications | Progress notification layout | Layout | Custom notification row: file-type icon, file name, speed, progress bar, size done/total, percent, time. | layout download_notif_row: FILE_TYPE, FILE_NAME, FILE_SPEED, FILE_PROGRESS, FILE_SIZE, FILE_PERCENT, FILE_TIME | confirmed from APK layout/menu XML |
| TDM-0058 | Settings > Notifications | Notifications/Widgets / Notifications | On Notification Press action | Hidden list | Hidden preference "On Notification Press": Open Queue / Open File if Complete (alt array: Always Open App / Open file when Download Complete); code default 1. Not present in the shipped settings XML; title strings unreferenced. | notificationOpenPref (code default "1"); arrays listNotificationOpenArray, notificationOpenArray; strings notificationOpenPrefTitle (unreferenced) | inferred from code strings |

### Settings > User Interface

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0059 | Settings > User Interface | Interface / User Interface | Show Detail Progress | Checkbox | Checkbox "Show Detail Progress": "Display progress for each connection. (Might Slow down older devices)"; default on. | showDownloaderSegmentsDetailPref; default true; view SegmentedDownloadProgressBar | confirmed from APK preference XML |
| TDM-0060 | Settings > User Interface | Interface / User Interface | Speed Format | List | List "Speed Format": MBytes/sec / Mbits/sec; default MBytes/sec (value 1). | speedFormatPref; values 1,2 | confirmed from APK preference XML |
| TDM-0061 | Settings > User Interface | Queue / User Interface (dormant) | Action when Adding Download | Hidden list | Dormant preference "Action when Adding Download": Download immediately / Queue new Downloads ("Download Immediately or Queue only?"). Key is looked up in code but no XML screen declares it. | modePref; listModeArray values 1,2; strings modePrefTitle, modePrefSummary (unreferenced) | inferred from code strings |
| TDM-0062 | Settings > User Interface | Queue / User Interface (dormant) | Upon Completion action | Hidden list | Dormant preference "Upon Completion": Leave Download in queue / Remove from queue. | completionPref; listCompletionArray values 1,2; strings completionPrefTitle (unreferenced) | inferred from code strings |
| TDM-0063 | Settings > User Interface | Queue / User Interface (dormant) | Download priority (Low / Normal / High) | Hidden list | Dormant priority option Low / Normal / High; database keeps a PRIORITY column per download. | prioPref; listPrioArray values 1,2,3; DB column PRIORITY | inferred from code strings |
| TDM-0064 | Settings > User Interface | Interface / User Interface (dormant) | Action on Back Press | Hidden list | Dormant preference "Action on Back Press": Always Prompt me / Pause Downloads and Exit / Work in the Background. Strings unreferenced in 8.05 code. | listExitArray values 1,2,3; strings exitPrefTitle, exitPrefSummary, pause_downloads_and_exit_q; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0065 | Settings > User Interface | Files/Storage / User Interface (dormant) | Overwrite / Rename policy | Hidden list | Dormant preference "Overwrite/Rename": Always prompt if exists / Auto Rename (001) / Overwrite any files / Always Save As. Strings unreferenced in 8.05 code; live behaviour is the "File Exists! Overwrite?" prompt and auto rename. | strings overwritePrefTitle, AlwaysPromptIfExists, AutoRename001, OverwriteAnyFiles, AlwaysSaveAs; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0066 | Settings > User Interface | Capture / Add download | Show Save Dialog toggle (Don't show again) | Checkbox in dialog | Flag promptPref decides whether the save dialog appears for each new link; the dialog carries a hidden "Don't show again" checkbox. No entry in the shipped settings XML. | promptPref (code); layout new_download_dialog_turbo: rememberlayout/dontshowagain; strings promptPrefTitle (unreferenced), DontShowAgain | confirmed from APK layout/menu XML |
| TDM-0067 | Settings > User Interface | Interface / User Interface (hidden) | Keep screen on | Hidden flag | Hidden flag screenOnPref (code default true) with a "Screen Off" action string; no entry in the shipped settings XML. | screenOnPref; string ScreenOff | inferred from code strings |

### Main menu

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0068 | Main menu | Appearance / Language | In-app language chooser | Dialog | Menu "Language": English, Español, Français, Italiano, Português; "Please Stop all Downloads before changing Language"; app restarts. | strings Language, StopDownloadsBeforeChangingLanguage, PleaseRestartTheAppManually; code locale list en, es, fr, it, pt | confirmed from strings |

### Settings > Web Browser

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0069 | Settings > Web Browser | Browser / Web Browser | Home Page | Action | Preference "Home Page": "Web Page to load on startup"; changed from the browser menu ("Set as Home"); default https://google.com. | homePagePref; strings HomePageSummary, UseWebBrowserMenuToChangeHomepage, HomepageSetTo | confirmed from APK preference XML |
| TDM-0070 | Settings > Web Browser | Browser / Web Browser | Search Engine | List | List "Search Engine": Google / Duckduckgo / Bing; default Google (value 1). | searchEnginePref; values 1,2,3 | confirmed from APK preference XML |
| TDM-0071 | Settings > Web Browser | Browser / Web Browser | Address Bar Position | List | List "Address Bar Position": Top / Top (Hidden) / Bottom / Bottom (Hidden); default Top (Hidden) (value 1); "Toolbar position and behaviour". | toolbarLayoutModePref; values 0,1,2,3; layouts browser_fragment_top/_top_hidden/_bottom/_bottom_hidden | confirmed from APK preference XML |
| TDM-0072 | Settings > Web Browser | Browser / Web Browser | Enable Javascript | Checkbox | Checkbox "Enable Javascript": "Many websites require to function properly"; default on. | javasPref; default true | confirmed from APK preference XML |
| TDM-0073 | Settings > Web Browser | Security/Privacy / Web Browser | Enable Cookies | Checkbox | Checkbox "Enable Cookies"; default on; security warning that cookies store credentials. | enableCookiesPref; default true | confirmed from APK preference XML |
| TDM-0074 | Settings > Web Browser | Security/Privacy / Web Browser | Enable Third Party Cookies | Checkbox | Checkbox "Enable Third Party Cookies"; default on; depends on Enable Cookies. | enableThirdPartyCookiesPref; default true; dependency enableCookiesPref | confirmed from APK preference XML |
| TDM-0075 | Settings > Web Browser | Browser / Web Browser | Block Manager toggle | Checkbox | Checkbox "Block Manager": "Detect and Block Content by Domain"; default on. | blockManagerPref; default true | confirmed from APK preference XML |
| TDM-0076 | Settings > Web Browser | Browser / Web Browser | Block Popups (Aggressive Mode) | Checkbox | Checkbox "Block Popups (Aggressive Mode)"; default off; depends on Block Manager. | blockManagerAggressivePref; default false; dependency blockManagerPref | confirmed from APK preference XML |
| TDM-0077 | Settings > Web Browser | Browser / Web Browser | Disable Popup Windows | Checkbox | Checkbox "Disable Popup Windows": "Do Not Allow Javascript to automatically show popups"; default on. | noPopupsPref; default true | confirmed from APK preference XML |
| TDM-0078 | Settings > Web Browser | Browser / Web Browser | Do not load Images | Checkbox | Checkbox "Do not load Images": "Block All Images from Network"; default off. | blockImagesPref; default false | confirmed from APK preference XML |
| TDM-0079 | Settings > Web Browser | Security/Privacy / Web Browser | Clear Web History | Action | Preference "Clear Web History": "Tap here to delete"; toast "History Cleared". | clearWebHistoryPref | confirmed from APK preference XML |
| TDM-0080 | Settings > Web Browser | Security/Privacy / Web Browser | Clear Cookies | Action | Preference "Clear Cookies": "Tap here to delete"; toast "Cookies Cleared". | clearCookiesPref | confirmed from APK preference XML |
| TDM-0081 | Settings > Web Browser | Security/Privacy / Web Browser | Clear Cache | Action | Preference "Clear Cache": "Tap here to delete"; toast "Cache Cleared". | clearCachePref | confirmed from APK preference XML |
| TDM-0082 | Settings > Web Browser | Browser / Web Browser (hidden) | User Agent: Android / Desktop | Hidden list | Hidden list userAgentPref: Android / Desktop (code default 1 = Android); handled in browser settings code but absent from the shipped XML; live control is the "Desktop Site" menu item. No free-text custom User-Agent. | userAgentPref; listUserAgentArray values 1,2; strings UserAgent, ViewSitesMobileDesktop (unreferenced) | inferred from code strings |
| TDM-0083 | Settings > Web Browser | Security/Privacy / Web Browser (hidden) | Cookie and tracking policy | Hidden list | Hidden list cookieAndTrackingPolicyPref: All / Allow Non Tracking / Strict (blocks trackers, analytics, ads, scripts, fingerprinting, cryptomining). Key handled in code, array unreferenced, not in shipped XML. | cookieAndTrackingPolicyPref; listCookiePolicyArray values 1,2,3 | inferred from code strings |
| TDM-0084 | Settings > Web Browser | Capture / Web Browser (dormant) | Enhanced Download Detection | Dormant checkbox | Dormant setting text: "Enhanced Download Detection - Better detection of downloads but might slow down the Web Browser". Strings unreferenced in 8.05. | strings EnhancedDownloadDetectionPrefTitle, EnhancedDownloadDetectionPrefSummary; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0085 | Settings > Web Browser | Browser / Web Browser (dormant) | Enable Plugins (Flash) | Dormant checkbox | Dormant legacy text "Enable Plugins like Flash (May need app restart)". Strings unreferenced. | strings EnablePlugins, EnablePluginslikeFlashMayNeedAppRestart; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0086 | Settings > Web Browser | Browser / Web Browser (dormant) | Enable Fullscreen for videos | Dormant checkbox | Dormant setting text "Enable Fullscreen" / "Enable Fullscreen For Videos (May Need App Restart)"; fullscreen itself is handled by the engine view (mozac_system_engine_fullscreen). | strings EnableBrowserFullScreen, EnableFullscreenForVideosMayNeedAppRestart; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |

### Settings (main)

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0087 | Settings (main) | Settings/Profiles/Backup / Settings Categories | Settings home with nine sections | Navigation | Two groups: "Settings Categories" (Downloads, Web Browser, Storage, Thumbnails, Notifications, User Interface) and "Service Preferences" (Keep Alive, Automatic Download Retry/Reconnect, Background), each with a summary line. | settings_main.xml: speedOptPrefCat, webbrowserPrefCat, filesPrefCat, thumbnailsPrefCat, notificationsPrefCat, userInterfaceCatPref, networkPrefCat, autoRetryPrefCat, backgroundPrefCat | confirmed from APK preference XML |
| TDM-0088 | Settings (main) | Statistics/Logs / Hidden | Debug settings category (empty) | Hidden screen | settings_debug.xml is an empty screen; code references debugPrefCat; queue rows carry a hidden debug text field and a hidden memory panel (current / max / total). | settings_debug.xml; debugPrefCat; layout ids FILE_DEBUG, mem_layout, curr_mem, max_mem, total_mem | confirmed from APK preference XML |
| TDM-0089 | Settings (main) | Capture / Hidden | Search for Embedded Links settings category (empty) | Hidden screen | settings_searchwebpages.xml holds only the category title "Search for Embedded Links"; related text "Enable Searching for Embedded Links on Web pages" is unreferenced. | settings_searchwebpages.xml; webpagePrefCat; strings enableShowEmbeddedLinksTitle (unreferenced) | confirmed from APK preference XML |
| TDM-0090 | Settings (main) | Engine / Hidden | Service Preferences category (empty): auto-stop and keep-alive service | Hidden screen | settings_service.xml holds only the category title; dormant texts: "Auto-Stop Service - Stop Service if no Downloads. (Saves Battery)", "Keep Service Alive - Shows On-Going Event Notification". | settings_service.xml; servicePrefCat; strings stopServicePrefTitle, foregroundPrefTitle (unreferenced) | confirmed from APK preference XML |
| TDM-0091 | Settings (main) | Settings/Profiles/Backup / Absent | No settings export, import or backup | Absence | No export/import/backup strings, screens or providers; manifest sets allowBackup=false. | android:allowBackup=false; no matching strings | confirmed from manifest |

### Hidden engine flags (code only)

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0092 | Hidden engine flags (code only) | Engine / Hidden | HTTP client selector | Hidden list | Key httpClientPref with array Native (Recommended) / OkHttp / Custom (Experimental); code default "3" (custom socket-based client subclassing HttpURLConnection/HttpsURLConnection with SNI). No OkHttp classes are in the dex; no XML entry. | httpClientPref; httpClientArray values 1,2,3; listOkConnectionTypeArray | inferred from code strings |
| TDM-0093 | Hidden engine flags (code only) | Engine / Hidden | Chunk splitting (dynamic segmentation) | Hidden flag | Key enableChunkSplitingPref, code default false; chunk table stores START, END, READ, ORIGSTART, SEGSTART. | enableChunkSplitingPref; table download_chunks | inferred from code strings |
| TDM-0094 | Hidden engine flags (code only) | Engine / Hidden | Connection balancer | Hidden flag | Key enableConnBalancerPref handled in the settings change listener; behaviour not readable from names. | enableConnBalancerPref | inferred from code strings |
| TDM-0095 | Hidden engine flags (code only) | Engine / Hidden | Throttling switch | Hidden flag | Key enableThrottlingPref handled in the settings change listener; pairs with the Max Speed slider. | enableThrottlingPref | inferred from code strings |
| TDM-0096 | Hidden engine flags (code only) | Security/Privacy / Hidden | Trust all SSL certificates | Hidden flag | Key enableSslTrustAllPref, code default false; download code also checks for CertPathValidatorException. | enableSslTrustAllPref | inferred from code strings |
| TDM-0097 | Hidden engine flags (code only) | Engine / Hidden | Buffered input stream | Hidden flag | Key enableBufferedInputStreamPref, code default false. | enableBufferedInputStreamPref | inferred from code strings |
| TDM-0098 | Hidden engine flags (code only) | Engine / Hidden | Save state regularly | Hidden flag | Key enableSaveStateRegularlyPref read by the download task. | enableSaveStateRegularlyPref | inferred from code strings |
| TDM-0099 | Hidden engine flags (code only) | Engine / Hidden | Stop idle downloads | Hidden flag | Key enableStopIdleDownloadsPref read by the download task; SocketTimeoutException raised in the same class. | enableStopIdleDownloadsPref | inferred from code strings |
| TDM-0100 | Hidden engine flags (code only) | Network / Hidden | Force network adapters | Hidden flag | Key enableForceNetworkAdaptersPref read next to the UserDefined / AllMultiple network modes. | enableForceNetworkAdaptersPref | inferred from code strings |
| TDM-0101 | Hidden engine flags (code only) | Engine / Hidden | Retry interval for a failed download | Hidden list | Key autoRetryFailedDownloadIntervalPref with array 5 secs / 30 secs / 1 min / 2 min / 5 min (values 5-300); code fallback "7"; summary text "Auto Retry Every"; no XML entry. | autoRetryFailedDownloadIntervalPref; listAutoRetryDownloadIntervalArray; string autoRetryDownloadIntervalPrefTitle | inferred from code strings |
| TDM-0102 | Hidden engine flags (code only) | Engine / Hidden | Wake and Wi-Fi locks for alarm-triggered retries | Hidden flag | Key enableAlarmPartialLocksPref; lock tags TDM_ALARM_WIFILOCK_KEY and tdm:TDM_SCHEDULER_WIFILOCK_KEY. | enableAlarmPartialLocksPref | inferred from code strings |
| TDM-0103 | Hidden engine flags (code only) | Security/Privacy / Hidden | HTTP authentication switch | Hidden flag | Key enableHTTPAuthPref gates the "User Authentication" prompt; when off the app shows "HTTP Authentication is disabled check Settings". | enableHTTPAuthPref; string HTTPAuthenticationDisabledCheckSettings | inferred from code strings |

### Download engine

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0104 | Download engine | Engine / Segmentation | Segmented multi-connection download with per-chunk state | Engine | Each download is split into chunks tracked in table download_chunks (CHUNK, START, END, READ, ORIGSTART, SEGSTART); up to 9 connections per file. | SQLite TURBODOWNLOADER: tables downloads, download_chunks | inferred from code strings |
| TDM-0105 | Download engine | Engine / Resume | Resume with HTTP Range requests | Engine | Requests carry "Range: bytes=start-end"; Last-Modified is stored per download; menu "Resume"; toast "Resumed". | headers Range, Last-Modified; DB column LAST_MODIFIED; string resume | inferred from code strings |
| TDM-0106 | Download engine | Engine / Resume | No-resume server fallback: Restart (Normal Mode) | Message | Error text: "Server doesn't support Multithreaded Connections or Resume. Tap on Item and Choose Restart (Normal Mode)"; also "Download does not support multiple connections" and "Download failed - Refresh your page and try downloading using fewer Threads/Connections". | code strings in engine; strings normalMode, failureTryNormalMode (unreferenced) | inferred from code strings |
| TDM-0107 | Download engine | Engine / Protocols | Supported schemes: HTTP, HTTPS and data: | Engine | URL check accepts HTTP:, HTTPS: and DATA:; error "Protocol ... not supported" otherwise. | code prefixes HTTP:, HTTPS:, DATA: | inferred from code strings |
| TDM-0108 | Download engine | Engine / Protocols | FTP and FTPS links rejected | Message | Messages "FTP links not supported" and "FTPS links not supported"; code recognises FTP: and FTPS: prefixes only to reject them. | strings ftpLinksNotSupported, ftpsLinksNotSupported | confirmed from strings |
| TDM-0109 | Download engine | Engine / Protocols | data: URI save (base64) | Engine | data: URLs (with "base64,") are decoded and saved; used for inline images. | code strings "data:", "base64," | inferred from code strings |
| TDM-0110 | Download engine | Engine / File naming | File name from Content-Disposition | Engine | Regex on Content-Disposition filename=; invalid characters stripped ([\\/:*?"<>\|]). | code regex ;\s*filename\s*=...; header Content-Disposition | inferred from code strings |
| TDM-0111 | Download engine | Engine / File naming | Auto rename on name collision "(001)" | Engine | Collision handling appends a three-digit counter in parentheses (pattern (.*?)\((\d{3})\)); menu text "Auto Rename"; error enum value Renamed. | string auto_rename; code regex | confirmed from strings |
| TDM-0112 | Download engine | Files/Storage / File naming | File exists: Overwrite? prompt | Dialog | Prompt "File Exists! Overwrite?" with Overwrite / Rename / Save As choices. | strings fileExistsOverwrite_q, SaveAs, rename | confirmed from strings |
| TDM-0113 | Download engine | Engine / Requests | Request headers: Cookie, Referer, User-Agent | Engine | Engine sets Cookie, Referer, User-Agent, Accept: */*, Cache-Control: no-cache and Connection: close/keep-alive; referer, origin URL and user agent are stored per download. | headers in code; DB columns REFERER, ORIGINURL; intent extras referer, userAgent, originUrl | inferred from code strings |
| TDM-0114 | Download engine | Engine / Requests | Browser cookies handed to the downloader | Engine | Code reads android.webkit.CookieManager.getCookie for the URL and installs a java.net.CookieManager. | CookieManager.getCookie; CookieHandler.setDefault | inferred from code strings |
| TDM-0115 | Download engine | Engine / Requests | Redirect handling | Engine | Location header followed manually (setInstanceFollowRedirects); message "URL redirection, please check URL and resubmit" (unreferenced). | header Location; string urlRedirectionResubmit | inferred from code strings |
| TDM-0116 | Download engine | Engine / File info | Resolve file name and size before download | Dialog field | Add-download dialog shows a "Size" field with a spinner while Content-Length is fetched; messages "Could not get file size", "Invalid file size"; dormant setting text "Resolve file info". | layout new_download_dialog_turbo: sizelayout, sizestr, progressBar; header Content-Length; string alwaysResolveFileInfoPrefTitle (unreferenced) | confirmed from APK layout/menu XML |
| TDM-0117 | Download engine | Engine / File info | Unknown-size / chunked transfer handling | Engine | Engine checks Transfer-Encoding "chunked" and missing Content-Length; such downloads run on one connection. | code strings Transfer-Encoding, chunked, "No Content", "Empty Stream" | inferred from code strings |
| TDM-0118 | Download engine | Interface / Status | Download status set | Status | Statuses: Queued, Connecting, Resolving Host, Download in process, Pausing, Paused, Retrying, Allocating Space, Completed / Complete, Failed, Canceling, Canceled, Finished, Started. | strings queued, Connecting, Pausing, paused, Retrying, AllocatingSpace, completed, failed, canceling, canceled | confirmed from strings |
| TDM-0119 | Download engine | Statistics/Logs / Errors | Engine error codes | Error | Error enum: InvalidFileSize, PreallocationFailed, NoNetwork, ResetDownloadFailed, Timeout, Renamed; messages "Could not connect", "Connection timed out", "Cannot connect to Server please check connection and URL". | enum in engine; strings CouldNotConnect, ConnectionTimedOut, cannotConnectToServer | inferred from code strings |
| TDM-0120 | Download engine | Statistics/Logs / Errors | Timeout message | Message | "Timeout reached: Failed to read data from connection, please resume." | string TimeoutReachedFailedToReadData | confirmed from strings |
| TDM-0121 | Download engine | Statistics/Logs / Errors | Troubleshooting checklist on failure | Help text | Ten tips: check Wi-Fi/cell network, keep screen on, enable auto-retry, keep app in foreground, check background data, plug charger, check battery optimisation, increase timeout, use the built-in browser, use 1 connection per download. | string errorInstructions | confirmed from strings |
| TDM-0122 | Download engine | Interface / Errors | Show Error action | Action | Context action "Show Error" on a failed item. | string showError | confirmed from strings |
| TDM-0123 | Download engine | Security/Privacy / Authentication | HTTP Basic authentication prompt | Dialog | Login dialog (username, password, OK, Cancel); texts "Needs Authentication", "User Authentication", "Requires Authentication"; engine parses WWW-Authenticate realm / basic and raises "Code: 401". | layout login_dialog: username, passwd; string needsAuth; header WWW-Authenticate | confirmed from APK layout/menu XML |
| TDM-0124 | Download engine | Post-processing / Checksum | Checksum of downloaded file (MD5, SHA-1, SHA-256) | Action | Action "Checksum" computes MD5, SHA1 and SHA256 and shows them in a dialog ("Calculating Checksum"). No compare-to-expected field is referenced (string "Enter MD5 Hash" is unreferenced). | string check_md5hash; code MessageDigest MD5, SHA-1, SHA-256 | confirmed from strings |
| TDM-0125 | Download engine | Engine / Persistence | Download list stored in SQLite | Storage | Database TURBODOWNLOADER, table downloads: URL_PATH, LOCAL_DIR, BASEFILENAME, MAX_DOWNLOADERS, PRIORITY, SIZE, STATUS, LAST_UPDATED, TIME_ELAPSED, PROGRESS, TRIALS, REFERER, LAST_MODIFIED, ORIGINURL, MAX_SPEED. | SQL CREATE TABLE downloads | inferred from code strings |
| TDM-0126 | Download engine | Engine / Background | Foreground download service (dataSync) | Service | Service TDMDownloadService ("TDM Service"), not exported, foregroundServiceType=dataSync; permissions FOREGROUND_SERVICE and FOREGROUND_SERVICE_DATA_SYNC. | service com.okythoos.android.tdmpro.service.TDMDownloadService | confirmed from manifest |
| TDM-0127 | Download engine | Platform integration / Background | Service intent actions | Intent API | Actions: URL, INIT, NEXT, START, RESUME, PAUSE, PAUSE_ALL, CANCEL_ALL, REMOVE_ALL, CANCEL, REMOVE, START_QUEUE (service not exported, so internal only). Code enum adds MAX_SPEED, RESET, MODE, MAX_DOWNLOADERS, SET_URL, SET_DIR, SET_FILENAME, SET_START_NOW, DELETE, RESTART, DELETE_ALL, ENQUEUE, STOP_SERVICE, SHUTDOWN_SERVICE. | com.okythoos.android.tdmpro.service.action.* | confirmed from manifest |
| TDM-0128 | Download engine | Engine / Background | Wake lock and Wi-Fi lock while downloading | System | WAKE_LOCK permission; code acquires PowerManager.WakeLock and WifiManager.WifiLock in the service. | android.permission.WAKE_LOCK; ACCESS_WIFI_STATE | confirmed from manifest |
| TDM-0129 | Download engine | Engine / Policy | YouTube downloads blocked | Policy | Message "Downloading from YouTube is not allowed"; code lists youtube.com, m.youtube.com, googlevideo.com, ytimg.com. | string DownloadingYouTubeNotAllowed; domain list in code | confirmed from strings |
| TDM-0130 | Download engine | Engine / Links | Update URL (refresh expired link) | Action | Action "Update URL"; toast "URL Updated, press on arrow to download" (unreferenced). | string updateURL; service command ACTION_SET_URL | confirmed from strings |
| TDM-0131 | Download engine | Engine / Per-download options | Per-download connections and speed limit | Dialog field | Each download stores MAX_DOWNLOADERS and MAX_SPEED; the add-download dialog has a "Threads" button opening the chooser; properties show "Max downloaders" and "Max speed". | layout new_download_dialog_turbo: chunkslayout, conns; DB columns MAX_DOWNLOADERS, MAX_SPEED | confirmed from APK layout/menu XML |
| TDM-0132 | Download engine | Engine / Limits | Too many connections warning | Message | Message "Too many Connections might slow down your device." shown from the threads chooser; first-use flag firstNumChunks. | string TooManyConnections; flag firstNumChunks | confirmed from strings |
| TDM-0133 | Download engine | Media / Streams | Stream segment and blob detection (.ts, .m4s, .m3u8) | Engine | Code tags web resources ending in ts / m4s and holds ".m3u8"; tag types None, Image, IFrame, VideoMeta, Blob, Video. No HLS merger, muxer or FFmpeg library is in the APK. | code strings "ts", "m4s", ".m3u8", "blob:" | inferred from code strings |
| TDM-0134 | Download engine | Engine / Legacy | Upload support (dormant) | Dormant | Strings "Upload", "Upload File", "Restart Upload", "Resume for Uploads is not Supported", "Could not find a Google Account" and DB columns UPLOADID, REMOTE_FOLDERID, ACCOUNT exist but are unreferenced in 8.05 code. | strings upload, uploadFile, restart_upload, resumeUploadsNotSupported, couldNotFindAGoogleAccount; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |

### Multi-network

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0135 | Multi-network | Network / Multi-network | Enumerate active networks | Mechanism | Code calls ConnectivityManager.getAllNetworks() and getNetworkInfo(Network) and wraps each Network in an adapter object; no requestNetwork or registerNetworkCallback call appears in the app code. | class b1.c: ConnectivityManager.getAllNetworks | inferred from code strings |
| TDM-0136 | Multi-network | Network / Multi-network | Bind each connection to a specific network | Mechanism | Adapter methods call Network.openConnection(URL), Network.bindSocket(Socket) and Network.getSocketFactory(); the custom socket HTTP client creates sockets from that factory. | class b1.a: Network.openConnection, bindSocket, getSocketFactory | inferred from code strings |
| TDM-0137 | Multi-network | Network / Multi-network | Interface-level binding by local address | Mechanism | Second adapter type built on java.net.NetworkInterface: Socket.bind(InetSocketAddress(interface address, 0)); interface names starting eth / en map to Ethernet and wlan to Wi-Fi. | class z1.c: NetworkInterface.getInetAddresses, Socket.bind | inferred from code strings |
| TDM-0138 | Multi-network | Network / Multi-network | Adapter types recognised | Mechanism | Enum: Ethernet, Wifi, Cellular, WiMax, Bluetooth, Vpn, Other, Null (from NetworkInfo types 9, 1, 0, 6, 7, 17); adapter description lists type, name, display name and IP address. | enum z1.e$a; "Adapter Type: , Name: , Display Name: , IP Address: " | inferred from code strings |
| TDM-0139 | Multi-network | Interface / Multi-network | Network icons on each download row | Indicator | Queue row has hidden icons for Wi-Fi, Cell, Bluetooth, WiMax, Ethernet and VPN that are shown for the networks in use. | layout queue_file_row: NETWORK_TYPE_WIFI, NETWORK_TYPE_CELL, NETWORK_TYPE_BLUETOOTH, NETWORK_TYPE_WIMAX, NETWORK_TYPE_ETHERNET, NETWORK_TYPE_VPN | confirmed from APK layout/menu XML |
| TDM-0140 | Multi-network | Network / Multi-network | Minimum two networks rule | Message | "Not enough Networks: you need at least 2 active Networks for multi-network boost. See Online Help/FAQ for more information?" | string notEnoughMultiNet | confirmed from strings |
| TDM-0141 | Multi-network | Network / Multi-network | Prompt to enable multi-network boost | Dialog | "Enable multiple networks (Wifi and Cell) to increase your download speed? Tap OK to go to settings."; one-time flag promptMultiNetwork; action "Enable Cell Network". | strings enableMobileDataAndIncreaseYourSpeed, EnableCellNetwork; flag promptMultiNetwork | confirmed from strings |
| TDM-0142 | Multi-network | Network / Multi-network | Network selector in the add-download dialog | Spinner | Spinner "Network" with the four network modes inside the add-download dialog; hidden unless flag showNetworksOnDownloadPromptPref is set. | layout new_download_dialog_turbo: networkLayout, networkOption; showNetworksOnDownloadPromptPref | confirmed from APK layout/menu XML |
| TDM-0143 | Multi-network | Network / Multi-network | No networks / mobile data notices | Message | "No Networks Available"; "Make sure you monitor your mobile data usage."; "Mobile Network will disconnect when app is in the background." | strings NoNetworksAvailable, mobileDataAllowed, mobileDataRestricted | confirmed from strings |
| TDM-0144 | Multi-network | Network / Multi-network (dormant) | Disallow cellular background usage | Dormant checkbox | Dormant setting text "Disallow Cellular network background usage - Stop Downloads when using Mobile Data in the Background"; unreferenced in 8.05. | strings disallowBackgroundDownloadOnCellularNetworkTitle, disallowBackgroundDownloadOnCellularNetworkSummary; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0145 | Multi-network | Network / Multi-network (dormant) | Force-enable Wi-Fi on start / on auto retry | Dormant checkbox | Dormant texts "Enable Wifi on Start", "Force Connect Wifi - Turn On Wifi if it is Off when Auto Retry (Warning: Consumes Battery)"; unreferenced; CHANGE_WIFI_STATE is still declared. | strings forceConnectWifiTitle, autoRetryForceReconnectWifiPrefTitle; permission CHANGE_WIFI_STATE; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0146 | Multi-network | Scheduling/Automation / Triggers | Connectivity, screen and power triggers for auto retry | Mechanism | Runtime receivers for CONNECTIVITY_CHANGE, wifi STATE_CHANGE, SCREEN_ON/OFF, ACTION_POWER_CONNECTED/DISCONNECTED and BATTERY_CHANGED; hint "Connect your Power Charger" (unreferenced). | receivers f0.d (NetworkExec), f0.e (ScreenExec), f0.c (BatteryExec) | inferred from code strings |
| TDM-0147 | Multi-network | Scheduling/Automation / Triggers | Alarm receiver for periodic queue retry | Receiver | Receiver TDMServiceAlarmReceiver (not exported) driven by AlarmManager.setAndAllowWhileIdle; this is the only timed automation, there is no start/stop-at-time scheduler. | receiver com.okythoos.android.tdmpro.receiver.TDMServiceAlarmReceiver | confirmed from manifest |

### Downloads (queue) screen

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0148 | Downloads (queue) screen | Interface / Queue screen | Downloads list screen | Screen | TDMQueueActivity: toolbar, list of downloads, navigation drawer, hidden ad container, snackbar area. | layout queue_main: toolbar, queue_list, ad_layout, nav_view | confirmed from APK layout/menu XML |
| TDM-0149 | Downloads (queue) screen | Interface / Queue screen | Download row contents | Row | Row: file-type icon, storage-mode badge, checkbox, file name, mode icon, network icons, speed, segmented progress bar, size done/total, percent, time. | layout queue_file_row: FILE_TYPE, FILE_STORAGE_MODE, FILE_CHECK, FILE_NAME, FILE_MODE, FILE_SPEED, FILE_PROGRESS, FILE_SIZE, FILE_PERCENT, FILE_TIME | confirmed from APK layout/menu XML |
| TDM-0150 | Downloads (queue) screen | Interface / Queue screen | Total speed in the drawer header | Indicator | Navigation header shows the app name and a total-speed text. | layout nav_header_main: totalSpeedNav | confirmed from APK layout/menu XML |
| TDM-0151 | Downloads (queue) screen | Interface / Navigation | Navigation drawer | Menu | Drawer items: Turbo Browser, Downloads, History, Media Library, Settings. | menu activity_main_drawer: nav_browser, nav_downloads, nav_history, nav_media_library, nav_settings | confirmed from APK layout/menu XML |
| TDM-0152 | Downloads (queue) screen | Capture / Add download | Add Download dialog | Dialog | Fields: URL (max 32,768 chars), Save As file name, Choose Save Directory button, Size (resolved), Threads button, Settings shortcut, Save / Cancel; hint "Add URL Link to download: http://..". | layout new_download_dialog_turbo: urlpath, settings, localpath, browse, sizestr, conns, OK, CANCEL; string add_download | confirmed from APK layout/menu XML |
| TDM-0153 | Downloads (queue) screen | Engine / Add download | Threads chooser dialog | Dialog | Dialog with three seekbars: Max Connections, Max Downloads, Max Speed, each with a live value. | layout threads_chooser_dialog: threads_seekbar, downloads_seekbar, maxspeed_seekbar | confirmed from APK layout/menu XML |
| TDM-0154 | Downloads (queue) screen | Capture / Add download | Web page URL choice: download HTML, open in browser or get files | Dialog | "URL seems to be a Web Page. Do you want to Download the page as HTML, open it in the Turbo Browser, or Get Files from the page?" | string urlSeemsToBeWebpageListFilesOrDownload_q | confirmed from strings |
| TDM-0155 | Downloads (queue) screen | Capture / Add download | URL validation messages | Message | "Not a Valid URL:", "Url is Empty or Invalid" (unreferenced), "HTTPS links not supported", "Could not get URL:". | strings notValidURL, httpsLinksNotSupported, failureGetUrl | confirmed from strings |
| TDM-0156 | Downloads (queue) screen | Queue / Actions | Start and Start queue | Action | Actions "Start", "Queue"; confirmations "Do you want to start the queue?" and "Do you want to Start Selected Downloads?". | strings start, queue, startQueueQuestion, startSelectedDownloadsQuestion | confirmed from strings |
| TDM-0157 | Downloads (queue) screen | Queue / Actions | Pause, Pause all, Pause selected | Action | Actions "Pause"; confirmations "Pause all Downloads?", "Pause selected Downloads?"; status "Pausing". | strings pause, pause_all_downloads_q, pause_selected_downloads_q | confirmed from strings |
| TDM-0158 | Downloads (queue) screen | Queue / Actions | Resume | Action | Action "Resume" / "Continue"; toast "Resumed". | strings resume, continueResumeRecover, resumed | confirmed from strings |
| TDM-0159 | Downloads (queue) screen | Queue / Actions | Cancel, Cancel all, Cancel selected | Action | Action "Cancel"; confirmations "Cancel All Downloads?", "Cancel Selected Downloads?"; status "Canceling". | strings cancel, cancel_all_downloads_q, cancel_selected_downloads_q | confirmed from strings |
| TDM-0160 | Downloads (queue) screen | Queue / Actions | Remove, Clear all, Clear completed, Clear selected | Action | Action "Remove"; confirmations "Clear All Downloads?", "Clear Completed Downloads?", "Clear Selected Downloads?". | strings clear, clear_all_downloads_q, clear_completed_downloads_q, clear_selected_downloads_q | confirmed from strings |
| TDM-0161 | Downloads (queue) screen | Files/Storage / Actions | Remove and Delete from disk | Action | Action "Remove and Delete"; confirmation "Delete from Disk?"; notice "Some Files could not be deleted". | strings clearAndDeleteFromDisk, delete_from_disk_q, someFilesNotDeleted | confirmed from strings |
| TDM-0162 | Downloads (queue) screen | Queue / Actions | Restart download | Action | Action "Restart" / "Restart Download"; toast "Download Restarting". | strings restart, restart_download, downloadRestarting | confirmed from strings |
| TDM-0163 | Downloads (queue) screen | Queue / Actions | Enqueue / Reset (all or selected) | Action | Action "Reset"; confirmations "Enqueue/Reset all Downloads?", "Enqueue/Reset selected Downloads?"; toast "Downloads are reset". | strings reset, reset_all_downloads_q, reset_selected_downloads_q, downloadsReset | confirmed from strings |
| TDM-0164 | Downloads (queue) screen | Interface / Selection | Multi-select, Select All, Unselect All | Action | Actions "Multi Select" / "Single Select", "Select All", "Unselect All"; messages "No selections are made" (unreferenced), "Multi-Select Off". | strings multi_select, single_select, selectAll, unselectAll, multiSelectOff | confirmed from strings |
| TDM-0165 | Downloads (queue) screen | Interface / Sorting | Sort by Date, File Name, Size, Type with order | Dialog | Dialog "Sort By": Date, File Name, Size, Type; "Order": Ascending / Descending. | strings sort, sort_by, order_by, date, filename, size, type, ascending, descending | confirmed from strings |
| TDM-0166 | Downloads (queue) screen | Interface / Details | Properties dialog | Dialog | Fields: Filename, Directory, URL, Referer, Size (with bytes), Date, Max downloaders, Max speed. | string properties; code labels Filename, Directory, URL, Referer, Size, Date, Max downloaders, Max speed | confirmed from strings |
| TDM-0167 | Downloads (queue) screen | Files/Storage / File actions | Rename file | Action | Action "Rename" / "Rename File" with "New File Name" (unreferenced label); errors "Could not rename:", "Cannot rename, stop download and retry". | strings rename, renameFile, failureRename | confirmed from strings |
| TDM-0168 | Downloads (queue) screen | Files/Storage / File actions | Move To (Turbo Download Exporter) | Action | Action "Move To" opens TurboDownloadMoverActivity (label "Turbo Download Exporter") with file and overall progress bars and cancel; "Please stop all downloads before moving files"; uses DocumentsContract.moveDocument. | strings MoveTo, Move, PleaseStopAllDownloadsBeforeMoving; activity TurboDownloadMoverActivity; layout file_manager: fileProgress, filesProgress | confirmed from strings |
| TDM-0169 | Downloads (queue) screen | Files/Storage / File actions | Open, Open With, Open Folder With | Action | Actions "Open", "Open With..", "Open Folder With..."; messages "Could not find a suitable application", "No File Managers were found", "If file does not open try opening from within your app". | strings open, openWith, openFolderWith, noApplicationFound, noFileManagersFound | confirmed from strings |
| TDM-0170 | Downloads (queue) screen | Platform integration / File actions | Share / Send file or link | Action | Actions "Share", "Send", "Send with..."; ACTION_SEND with EXTRA_STREAM via FileProvider or text/plain link. | strings share, send, sendWith; FileProvider com.okythoos.android.tdm.fileprovider | confirmed from strings |
| TDM-0171 | Downloads (queue) screen | Interface / File actions | Copy to clipboard | Action | Action "Copy"; toast "Text copied to Clipboard". | strings copy, textCopiedToClipboard | confirmed from strings |
| TDM-0172 | Downloads (queue) screen | Queue / Concurrency | Automatic queueing above the concurrency limit | Engine | Downloads beyond "Max Downloads" stay "Queued" and start when a slot frees (service action NEXT); message "Max Concurrent Downloads Exceeded..." is unreferenced. | status Queued; service action NEXT; numConcurrDownloadsPref | inferred from code strings |
| TDM-0173 | Downloads (queue) screen | Interface / Exit | Exit with pause prompt | Action | Menu "Exit"; prompt "Pause Downloads and Exit?" (prompt string unreferenced in 8.05). | strings exit, pause_downloads_and_exit_q | confirmed from strings |
| TDM-0174 | Downloads (queue) screen | Interface / Help | Help / Instructions and online FAQ | Screen | Menu "Help"; text explains downloading via the built-in browser or sharing links; "Online FAQ" opens pointblankstudio.weebly.com FAQ pages in en, es, fr, it, pt. | strings help, instructionsText; FAQ URLs in code | confirmed from strings |
| TDM-0175 | Downloads (queue) screen | Interface / Help | First-run help hints | Overlay | Help-hints overlay with "Got it"; flags firstInstructions, firstTime; "See Settings for activating Help Hints again" is unreferenced. | layout help_hints; string gotIt; flags firstInstructions, firstTime | confirmed from APK layout/menu XML |
| TDM-0176 | Downloads (queue) screen | Monetisation / About | Rate app prompt and share app | Dialog | "Please Rate this app to show us your support!", "Rate App", "Later", "No, thanks"; flag rated; share text "Check out this Android App!" with the Play Store link. | strings pleaseRateAppToShowSupport, rateApp, rate_this_app, check_out_this_android_app | confirmed from strings |
| TDM-0177 | Downloads (queue) screen | Security/Privacy / About | EULA, Privacy Policy and Open Source Licenses | Screen | First-run licence acceptance ("I Accept" / "I Do Not Accept"), menu "Privacy Policy", "License", "Open Source Licenses" (credits Mozilla Android Components, fonts and icon sets). | strings termsOfLicense, privacyPolicy, OpenSourceLicenses, iaccept, idonotaccept | confirmed from strings |

### History / Media Library / Files

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0178 | History / Media Library / Files | Statistics/Logs / History | Download History screen | Screen | TDMHistoryActivity lists finished downloads (name, details, size, date) with name search, paging ("More") and "Today" / "Yesterday" labels; "History Cleared". | layout history_main, history_file_row, history_list (load_more); strings History, Today, Yesterday, historyCleared | confirmed from APK layout/menu XML |
| TDM-0179 | History / Media Library / Files | Media / Media Library | Media Library with categories | Screen | TDMMediaLibraryActivity: categories All, Videos, Music, Images, Archives, Documents, Other; search; marks missing files. | strings MediaLibrary, VIDEOS, MUSIC, IMAGES, ARCHIVES, DOCUMENTS, Other; code enum All/Videos/Music/Images/Archives/Documents/Other | confirmed from strings |
| TDM-0180 | History / Media Library / Files | Interface / Media Library | List / grid view mode | Toggle | View mode stored in viewModePref; history layout has both a ListView and a GridView; grid item shows thumbnail, name, size, checkbox. | layout history_main: history_list, grid_list; grid_row_item; viewModePref (code) | confirmed from APK layout/menu XML |
| TDM-0181 | History / Media Library / Files | Media / Media Library | Add to Music Library | Action | Action "Add to Music Library"; toast "Adding file, please verify the Music Library in a while". | strings addToMusicLib, addingFileToMusicLib | confirmed from strings |
| TDM-0182 | History / Media Library / Files | Files/Storage / File manager | Built-in directory and file picker | Screen | TDMDirectoryFileManagerActivity: current path, directory list, "Select Directory", "New Folder", multi-select rows with size and date, per-row Open; errors "Cannot List Directory", "Access Denied". | layout file_manager, file_row, file_row_multsel; strings selectDir, cannotListDirectory, accessDenied | confirmed from APK layout/menu XML |
| TDM-0183 | History / Media Library / Files | Interface / File manager | File-type icon set | Assets | 71 bundled file-type icons (aac, avi, doc, exe, iso, mp3, mp4, pdf, rar, zip ...) plus generic archive, audio, document, image, video icons. | assets/Mimetypes/*.png; Mimetypes table columns EXTENSION, TYPE, GROUP | inferred from code strings |
| TDM-0184 | History / Media Library / Files | Interface / File manager | File-type groups (filters) | Filter | Groups: Audio (mp3,wav..), Video (mp4,mkv..), Images (jpg,bmp..), Archives (zip,jar..), Executable (exe,apk..), Documents, Scripts and Languages, Torrent, Others. | strings audio_filter, video_filter, pictures_filter, archive_filter, executable_filter, documents_filter, scripts_filter, torrents_filter, others_filter | confirmed from strings |
| TDM-0185 | History / Media Library / Files | Torrent / Absent | No torrent or magnet engine | Absence | Only a "Torrent" file-type group for .torrent files; no magnet scheme, tracker, DHT or torrent library strings in the dex. | string torrents_filter; no magnet/torrent code strings | confirmed from strings |
| TDM-0186 | History / Media Library / Files | Files/Storage / Per-type folders (dormant) | Per-file-type folder and auto-download rule | Dormant dialog | Layout with path field, Browse, "Set path as default for this file type" and "Download automatically for this file type" checkbox; menu enum FILE_TYPES. No live reference found, likely dormant. | layout filetype_settings: filetypelocaldir, filetypebrowse, setdefault, downloadauto | confirmed from APK layout/menu XML |

### Media player / viewers

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0187 | Media player / viewers | Media / Player | Built-in media player | Screen | TDMMediaPlayerActivity: video surface, audio logo, file name, seek slider, current time / duration, backward / play / forward buttons; built on android.media.MediaPlayer. | layout main_streamer, controller: video_view, seek_bar, curr_time, duration_time, backward, play, forward | confirmed from APK layout/menu XML |
| TDM-0188 | Media player / viewers | Media / Player | Play while downloading (stream and download) | Mode | Player modes "stream", "streamDownload" / "streamAndDownload" and "local"; segmented download progress bar inside the controller; "Forward seek not available in Beta version". | code strings stream, streamAndDownload; layout controller: FILE_PROGRESS | inferred from code strings |
| TDM-0189 | Media player / viewers | Media / Player | Volume and brightness indicators | Overlay | Player shows percentage overlays with speaker and brightness symbols (gesture-driven; gesture type not readable). | code strings "%\n🔊", "%\n🔆" | inferred from code strings |
| TDM-0190 | Media player / viewers | Media / Player | Play with external app | Action | Actions "Start Playing", "Open External App" ("Start Playing With" unreferenced). | strings startPlaying, openExternalApp | confirmed from strings |
| TDM-0191 | Media player / viewers | Media / Player | Network stream playback sources | Engine | Video view accepts rtsp://, http:// and https:// sources and local files / content URIs. | OkyVideoView strings rtsp://, http://, https:// | inferred from code strings |
| TDM-0192 | Media player / viewers | Media / Viewer | Image viewer (Turbo Photo Viewer) | Screen | TDMImageViewerActivity ("Turbo Photo Viewer"): WebView-based image display (GIF supported), file name, optional thumbnail strip. | layout photo_main, photo_controller; activity label "Turbo Photo Viewer" | confirmed from APK layout/menu XML |
| TDM-0193 | Media player / viewers | Media / Viewer | Text / HTML viewer | Screen | Layouts for a text viewer (scrollable text) and a web viewer; menu enum VIEW_TEXT, VIEW_HTML, WRAP_TEXT; strings "View Text", "View Page Source" are unreferenced. | layout urlviewer_textlayout, urlviewer_weblayout; strings viewText, viewPageSource (unreferenced) | confirmed from APK layout/menu XML |

### Capture / link grabber

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0194 | Capture / link grabber | Capture / Intents | Open-with handler for http/https links | Intent filter | TDMDownloadPromptActivity (label "Turbo Download"), exported: ACTION_VIEW, DEFAULT + BROWSABLE, schemes http and https, mimeType */*. | activity TDMDownloadPromptActivity intent-filter VIEW | confirmed from manifest |
| TDM-0195 | Capture / link grabber | Capture / Intents | Share target for text links | Intent filter | ACTION_SEND text/plain on TDMDownloadPromptActivity and on TDMIntentBrowserActivity. | intent-filter SEND text/plain | confirmed from manifest |
| TDM-0196 | Capture / link grabber | Capture / Intents | Second handler: open link in Turbo Browser | Intent filter | TDMIntentBrowserActivity (label "Turbo Browser"), exported: VIEW http/https (also */* MIME) and SEND text/plain; category mozilla.components.pwa.category.SHORTCUT. | activity TDMIntentBrowserActivity | confirmed from manifest |
| TDM-0197 | Capture / link grabber | Platform integration / Intents | Intent extras accepted by the download prompt | Intent API | Extras read: url, android.intent.extra.TEXT, referer, originUrl, userAgent, pageTitle, basename, from, mode. | code strings in b0.r / j0.f | inferred from code strings |
| TDM-0198 | Capture / link grabber | Capture / Link grabber | Get Files from Webpage | Screen | Actions "Get Files from Webpage", "Get Files From Link", "Get Links"; progress "Listing images and url links available on webpage"; "Stop Search"; "Add new Links to List". | strings getFilesFromWebPage, getFilesFromLink, getFileLinks, GetDownloadUrlLinks, stopSearch, AddNewLinksToList; activity TDMGUFileManagerActivity | confirmed from strings |
| TDM-0199 | Capture / link grabber | Capture / Link grabber | Grabber filters: file type, text, terms, regex | Dialog | "Filter" with "File Type" and text modes "All Text", "All Text Matches"; code modes Text / Any / Regex ("containing Text", "containing Terms", "with Regex"). | strings Filter, FileType, allText, allTextMatches; code strings Text, Any, Regex | confirmed from strings |
| TDM-0200 | Capture / link grabber | Capture / Link grabber | HTML sources parsed | Engine | Regexes cover <a href>, <img src/alt>, <video src/title/poster>, <iframe src>, meta og:url / og:video / og:image / og:description, <title>, and quoted http URLs. | regex list in class j2.c | inferred from code strings |
| TDM-0201 | Capture / link grabber | Capture / Link grabber | Iframe content scan | Engine | Injected JavaScript collects each iframe src and inner HTML and passes it to the app (tbjsinterface.processIFrames). | JS string window.getIframeTags; interface tbjsinterface | inferred from code strings |
| TDM-0202 | Capture / link grabber | Capture / Link grabber | Deep Search for files | Hidden flag | Hidden flag enableDeepFileSearchPref (code default false); labels "Deep Search", "Deep Search for files (slow)" are unreferenced. | enableDeepFileSearchPref; strings DeepSearch, DeepSearchForFilesSlow | inferred from code strings |
| TDM-0203 | Capture / link grabber | Capture / Link grabber | Grabber result row | Row | Row: type icon and sub-type badge, checkbox (checked by default), file name, URL, size, image dimensions (e.g. 100x100), date. | layout geturl_row_multsel: FILE_CHECK, FILE_NAME, FILE_PATH, FILE_SIZE, FILE_DIMS, FILE_DATE, FILE_SUBTYPE | confirmed from APK layout/menu XML |
| TDM-0204 | Capture / link grabber | Capture / Link grabber | Batch download of selected links | Action | "Selected Files", "Apply Action to All Files", "Download"; limits "Too many files selected", "No files selected". | strings selectedFiles, applyActionToAllFiles, tooManyFilesSelected, noFilesSelected | confirmed from strings |
| TDM-0205 | Capture / link grabber | Capture / Link grabber | Grabber limit and error notices | Message | "Not all items are displayed, please use filters", "Not all files retrieved, too many requests", "Not all files retrieved, errors have occurred", "No Files Found", "Error while getting links". | strings NotAllItemsDisplayedUseFilters, NotAllFilesRetrivedTooManyRequests, NotAllFilesRetrivedErrorsOccured, noFilesFound, errorWhileGettingLinks | confirmed from strings |
| TDM-0206 | Capture / link grabber | Capture / Browser sniffing | Media detection in the built-in browser | Engine | Browser code watches resource requests (Accept image/ audio/), MIME types video/mp4, video/webm, image/jpg, jpeg, png, gif, webp, click targets (JS processClick) and the WebView DownloadListener. | TDMWebBrowserActivity MIME list; JS tbjsinterface.processClick; WebView.setDownloadListener | inferred from code strings |

### Turbo Browser

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0207 | Turbo Browser | Browser / Engine | Built-in browser on Mozilla Android Components (system WebView engine) | Screen | Launcher activity TDMWebBrowserActivity ("Turbo Browser"); uses mozilla.components browser-engine-system (WebView), not GeckoView; toolbar, awesome bar, engine view. | LAUNCHER activity TDMWebBrowserActivity; classes mozilla.components.browser.engine.system.*; layout browser_fragment_* | confirmed from manifest |
| TDM-0208 | Turbo Browser | Browser / Tabs | Tabs with tabs tray | Screen | Tabs tray panel; actions "Add Tab", "Close All Tabs"; sessions saved to sessions.dat; popup limit text "Maximum number of opened windows is reached" (unreferenced). | layout tabs_fragment, tab_list, tab_row; strings addTab, closeAllTabs | confirmed from APK layout/menu XML |
| TDM-0209 | Turbo Browser | Browser / Address bar | Address bar with URL autocomplete and search | Toolbar | Toolbar hint "Search or URL"; awesome bar suggestions; bundled domain lists per region for autocomplete. | view BrowserAwesomeBar, BrowserToolbar; assets/domains/*; ShippedDomainsProvider | confirmed from APK layout/menu XML |
| TDM-0210 | Turbo Browser | Browser / Page tools | Find in page | Toolbar | FindInPageBar view in every browser layout. | view FindInPageBar id findInPageBar | confirmed from APK layout/menu XML |
| TDM-0211 | Turbo Browser | Browser / Bookmarks | Bookmarks manager | Screen | TDMBookmarksActivity: add ("Add Bookmark", "Add Bookmark Name"), remove, search by name/URL, icon per entry, "Bookmarks Cleared", paging ("More"). | strings bookmarks, addBookmark, addBookmarkName, bookmarkAdded, bookmarksCleared; SQLite FAVTURBODPRO table favorites | confirmed from strings |
| TDM-0212 | Turbo Browser | Browser / History | Web history with search | Screen | TDMWebHistoryActivity: entries with title, URL, date; search; delete; database TURBOBROWSER table history. | strings webBrowserHistory, History; SQL table history | confirmed from strings |
| TDM-0213 | Turbo Browser | Browser / Page tools | Desktop Site toggle | Menu switch | Menu switch "Desktop Site" (toggleDesktopMode); viewport forced to 1024 px in desktop mode. | string RequestDesktopSite; SystemEngineSession.toggleDesktopMode | confirmed from strings |
| TDM-0214 | Turbo Browser | Browser / Page tools | Set as Home | Menu item | Menu "Set as Home"; toast "Homepage set to ...". | strings SetPageAsHome, HomepageSetTo | confirmed from strings |
| TDM-0215 | Turbo Browser | Browser / Page tools | Share webpage | Menu item | Menu "Share Webpage" (ACTION_SEND text/plain). | string shareWebpage | confirmed from strings |
| TDM-0216 | Turbo Browser | Browser / Page tools | Back, Forward, Refresh, Stop | Menu buttons | Toolbar row in the browser menu with navigation buttons; strings "Forward", "Refresh", "Stop". | strings forward, refresh, stop; BrowserMenuItemToolbar | confirmed from strings |
| TDM-0217 | Turbo Browser | Browser / Page tools | Add to Homescreen (web app shortcut) | Menu item | Menu item "Add to Homescreen"; PWA launcher activity mozilla.components.feature.pwa.WebAppLauncherActivity is exported. | MozacToolbar string "Add to Homescreen"; manifest WebAppLauncherActivity | inferred from code strings |
| TDM-0218 | Turbo Browser | Browser / Block Manager | Block Manager screen (domain allow / block list) | Screen | TDMBlockerManagerActivity: entries marked Allowed / Blocked, add ("Site Domain Added to Blocked list"), "Allow Site", "Edit", remove, "Block List cleared", "Site Already Blocked". | strings BlockManager, BlockContentByDomain, SiteAlreadyBlocked, BlockListCleared (unreferenced); code strings Allowed, Blocked, Allow Site | confirmed from strings |
| TDM-0219 | Turbo Browser | Browser / Block Manager | Import domain list (hosts format) | Action | "Import Domain List" / "Import List" with progress and "Import Complete"; parser handles "#" comments and "0.0.0.0" lines. | code strings Import Domain List, Import Complete, 0.0.0.0 | inferred from code strings |
| TDM-0220 | Turbo Browser | Browser / Block Manager | Block Domain / Block Link / Block Image from page | Action | Menu "Block Domain", context actions "Block content", "Block Link", "Block Image"; errors "Could not Block Link/Image". | strings BlockDomain, BlockContent, BlockLink, BlockImage | confirmed from strings |
| TDM-0221 | Turbo Browser | Browser / Block Manager | Blocked-site page | Page | "Website is blocked by Turbo Web Browser. Use the Block Manager to add or remove domains." | HTML string in class u.j$b | inferred from code strings |
| TDM-0222 | Turbo Browser | Browser / Popups | New-window prompt with remember choice | Dialog | "The page is trying to open a new window. Do you want to continue?" with "Remember choice for this link" / "Remember choice for this session", Allow / Block. | code strings in class s.h; string RememberChoiceForSession | inferred from code strings |
| TDM-0223 | Turbo Browser | Browser / Context menu | Link long-press menu | Context menu | Items: "Open Link in New Window", "Save Link As", "Copy", "Share Link", "Add Link to Bookmarks", "Get Files From Link", "Block Link". | strings openLinkInNewWindow, SaveLinkAs, shareLink, addLinksToBookmarks, getFilesFromLink | confirmed from strings |
| TDM-0224 | Turbo Browser | Browser / Context menu | Image long-press menu | Context menu | Items: "Save Image", "Save Image Normal", "Share Image Link", "Add Image to Bookmarks", "Block Image". | strings saveImage, saveImageNormal, shareImageLink, addImageToBookmarks | confirmed from strings |
| TDM-0225 | Turbo Browser | Security/Privacy / SSL | SSL certificate error prompt | Dialog | Browser shows the certificate issue list with "Proceed only if you accept the risk, otherwise click cancel now." (Cancel / Proceed). | string SSLErrorProceed; SslError in class u.j | confirmed from strings |
| TDM-0226 | Turbo Browser | Browser / Engine | Fullscreen video in browser | Engine | Custom view handling tagged mozac_system_engine_fullscreen in the WebChromeClient. | code strings mozac_system_engine_fullscreen | inferred from code strings |
| TDM-0227 | Turbo Browser | Browser / Engine | System WebView update prompt | Dialog | "System WebView Update": "The system WebView needs to be updated for TDM to work properly. Press Ok below to go to the Play market..." | strings WebViewUpdate, WebViewUpdateInstructions; package com.google.android.webview | confirmed from strings |
| TDM-0228 | Turbo Browser | Browser / Engine | Bundled browser extras: error pages, reader view, web-compat, search plugins | Assets | Assets include Mozilla error pages, readerview and webcompat extensions, browser-icons, public suffix list and many search plugins; only Google, DuckDuckGo and Bing are wired to the setting. Use of reader view is not confirmed. | assets/extensions/readerview, assets/extensions/webcompat, assets/searchplugins, assets/publicsuffixes | inferred from code strings |

### Platform / manifest

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0229 | Platform / manifest | Platform integration / Permissions | Declared permissions (13) | Manifest | INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE, WAKE_LOCK, VIBRATE, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE, POST_NOTIFICATIONS, FOREGROUND_SERVICE, FOREGROUND_SERVICE_DATA_SYNC. | uses-permission list | confirmed from manifest |
| TDM-0230 | Platform / manifest | Network / Permissions | CHANGE_NETWORK_STATE for multi-network use | Manifest | CHANGE_NETWORK_STATE and ACCESS_NETWORK_STATE declared; they back the multi-network feature. | android.permission.CHANGE_NETWORK_STATE | confirmed from manifest |
| TDM-0231 | Platform / manifest | Platform integration / Permissions | Runtime requests: notifications and storage | Runtime | Code requests POST_NOTIFICATIONS and WRITE_EXTERNAL_STORAGE / READ_EXTERNAL_STORAGE at runtime. | code strings android.permission.POST_NOTIFICATIONS, WRITE_EXTERNAL_STORAGE | inferred from code strings |
| TDM-0232 | Platform / manifest | Files/Storage / Storage model | Legacy external storage flags | Manifest | requestLegacyExternalStorage=true plus WRITE_EXTERNAL_STORAGE (no MANAGE_EXTERNAL_STORAGE); on current Android writes go through SAF trees. | android:requestLegacyExternalStorage=true | confirmed from manifest |
| TDM-0233 | Platform / manifest | Platform integration / Sharing | FileProvider for opening and sharing files | Provider | androidx FileProvider authority com.okythoos.android.tdm.fileprovider (cache path downloads) plus two Mozilla component providers; none exported. | provider androidx.core.content.FileProvider; xml file_provider_path | confirmed from manifest |
| TDM-0234 | Platform / manifest | Security/Privacy / Network security | Cleartext HTTP allowed | Manifest | usesCleartextTraffic=true. | android:usesCleartextTraffic=true | confirmed from manifest |
| TDM-0235 | Platform / manifest | Notifications/Widgets / Absent | No home-screen widget, quick-settings tile, app shortcuts or boot receiver | Absence | Manifest declares no AppWidget provider, TileService, static shortcuts or app-owned BOOT_COMPLETED receiver (the only boot receiver is WorkManager's, disabled by default). | manifest component list | confirmed from manifest |
| TDM-0236 | Platform / manifest | Platform integration / SDK levels | minSdk 26, targetSdk 34 | Manifest | versionName 8.05, versionCode 805, minSdkVersion 26, targetSdkVersion 34, largeHeap=true, supportsRtl=true. | manifest uses-sdk | confirmed from manifest |
| TDM-0237 | Platform / manifest | Appearance / Theme | Single theme, no dark-mode setting | Resources | Styles AppBaseTheme / AppTheme only, with no night-qualified variants and no theme preference; the WebView code mentions FORCE_DARK. | styles AppTheme, AppBaseTheme (default config only) | inferred from code strings |
| TDM-0238 | Platform / manifest | Appearance / Languages | App translations: English, Spanish, French, Italian, Portuguese | Resources | App strings exist in default (English), es, fr, it, pt. The other 113 resource locales, including ar and ru, come from libraries (Mozilla components, Material, AppCompat): Arabic covers 2 of 686 app strings. | locales.json 118 entries; strings_ar.xml 334 strings of which 2 app-owned (copy, switch_to_tab_description) | confirmed from strings |

### Monetisation / SDKs

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TDM-0239 | Monetisation / SDKs | Monetisation / Ads | AdMob banner on list screens | Ad | AdView created in TDMQueueActivity; hidden ad container in the queue, history and get-files layouts; MobileAds.initialize at start. | layout ad_layout in queue_main, history_main, geturl_main; com.google.android.gms.ads.AdView | confirmed from APK layout/menu XML |
| TDM-0240 | Monetisation / SDKs | Monetisation / Ads | Google Mobile Ads SDK with consent (UMP) classes | SDK | Manifest: com.google.android.gms.ads.APPLICATION_ID, AdActivity, AdService, MobileAdsInitProvider; dex holds gms ads, consent_sdk (UMP) and gms measurement classes. No Firebase SDK, Crashlytics or other ad networks. | meta-data com.google.android.gms.ads.APPLICATION_ID; packages com.google.android.gms.internal.ads, .consent_sdk, .measurement | confirmed from manifest |
| TDM-0241 | Monetisation / SDKs | Monetisation / Purchases | No in-app billing; "Upgrade" label dormant | Absence | No Play Billing classes or BILLING permission; strings "Upgrade", "Ads", "Other Apps" are unreferenced; package id ends in "tdmpro" yet ships ads. | strings upgrade, Ads, OtherApps; no com.android.billingclient; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |

## 4. Multi-network and multi-source: every related setting and string

### 4.1 Settings and UI

| ID | Item | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|
| TDM-0004 | Multiple Network Boost | List "Multiple Network Boost": Wifi Only (Single) / Any (Single) / All (Multiple: Wifi and Cell) / User Defined; default "Any (Single)" (value 1); summary "Choose Multiple Networks for Faster Speeds". | networkAdapterTypePref; entries listNetworkAdapterTypeArray; values 0,1,2,3 | confirmed from APK preference XML |
| TDM-0005 | Network mode: Wifi Only (Single) | Option value 0 of Multiple Network Boost: downloads use Wi-Fi only, single network. | networkAdapterTypePref=0; string WifiOnly; enum WifiOnly | confirmed from APK preference XML |
| TDM-0006 | Network mode: Any (Single) | Option value 1 (default): one network, whichever the system provides. | networkAdapterTypePref=1; string AnyNetwork; enum AnyNetwork | confirmed from APK preference XML |
| TDM-0007 | Network mode: All (Multiple: Wifi and Cell) | Option value 2: connections of one download are spread over all active networks (Wi-Fi and cellular) at once. | networkAdapterTypePref=2; string AllMultiple; enum AllMultiple | confirmed from APK preference XML |
| TDM-0008 | Network mode: User Defined | Option value 3: only the networks ticked in "User Defined Networks" are used. | networkAdapterTypePref=3; string UserDefined; enum UserDefined | confirmed from APK preference XML |
| TDM-0009 | User Defined Networks chooser | Preference "User Defined Networks" opens a multi-choice dialog titled "Networks" listing detected adapters; the selection is stored as a comma-separated list. | networkAdapterTypeCustomListPref; stored in networkAdaptersListPref (code, default empty) | confirmed from APK preference XML |
| TDM-0010 | Enable Wifi and Mobile (system settings shortcut) | Preference "Enable Wifi and Mobile": opens system data settings; help text says to enable Mobile Data and, on some devices, add the app to "Mobile Data Only Apps"; multiple network icons appear on the download row when it works. | enableMobileDataOnlyAppsPref; string enableMobileDataOnlyAppsSummary; intent android.settings.DATA_USAGE_SETTINGS (code) | confirmed from APK preference XML |
| TDM-0011 | Maximize All Open Connections (Turbo mode) | Checkbox "Maximize All Open Connections": "Use All Available Connections to Maximize Speed (Recommended)"; default on. This is the only setting behind the "Turbo" label; no mirror or multi-source option exists. | enableTurboModePref; default true | confirmed from APK preference XML |
| TDM-0013 | Keep Wifi On | Checkbox "Keep Wifi On": "Keeps Wifi On While Downloading"; default on. | wifiOnPref; WifiManager.WifiLock in code | confirmed from APK preference XML |
| TDM-0021 | Use Only Wifi on Auto-Retry | Checkbox "Use Only Wifi on Auto-Retry": "Prevents Mobile Data Charges. (Recommended)"; XML default off (code fallback reads true when unset). | autoRetryOnlyWifiPref; XML default false | confirmed from APK preference XML |
| TDM-0024 | Keep Wifi On during Sleep (system shortcut) | Preference "Keep Wifi On during Sleep": "Tap here to change"; opens the system Wi-Fi settings screen. | keepWifiOnDuringSleepPref; intent android.settings.WIFI_IP_SETTINGS (code) | confirmed from APK preference XML |
| TDM-0100 | Force network adapters | Key enableForceNetworkAdaptersPref read next to the UserDefined / AllMultiple network modes. | enableForceNetworkAdaptersPref | inferred from code strings |
| TDM-0135 | Enumerate active networks | Code calls ConnectivityManager.getAllNetworks() and getNetworkInfo(Network) and wraps each Network in an adapter object; no requestNetwork or registerNetworkCallback call appears in the app code. | class b1.c: ConnectivityManager.getAllNetworks | inferred from code strings |
| TDM-0136 | Bind each connection to a specific network | Adapter methods call Network.openConnection(URL), Network.bindSocket(Socket) and Network.getSocketFactory(); the custom socket HTTP client creates sockets from that factory. | class b1.a: Network.openConnection, bindSocket, getSocketFactory | inferred from code strings |
| TDM-0137 | Interface-level binding by local address | Second adapter type built on java.net.NetworkInterface: Socket.bind(InetSocketAddress(interface address, 0)); interface names starting eth / en map to Ethernet and wlan to Wi-Fi. | class z1.c: NetworkInterface.getInetAddresses, Socket.bind | inferred from code strings |
| TDM-0138 | Adapter types recognised | Enum: Ethernet, Wifi, Cellular, WiMax, Bluetooth, Vpn, Other, Null (from NetworkInfo types 9, 1, 0, 6, 7, 17); adapter description lists type, name, display name and IP address. | enum z1.e$a; "Adapter Type: , Name: , Display Name: , IP Address: " | inferred from code strings |
| TDM-0139 | Network icons on each download row | Queue row has hidden icons for Wi-Fi, Cell, Bluetooth, WiMax, Ethernet and VPN that are shown for the networks in use. | layout queue_file_row: NETWORK_TYPE_WIFI, NETWORK_TYPE_CELL, NETWORK_TYPE_BLUETOOTH, NETWORK_TYPE_WIMAX, NETWORK_TYPE_ETHERNET, NETWORK_TYPE_VPN | confirmed from APK layout/menu XML |
| TDM-0140 | Minimum two networks rule | "Not enough Networks: you need at least 2 active Networks for multi-network boost. See Online Help/FAQ for more information?" | string notEnoughMultiNet | confirmed from strings |
| TDM-0141 | Prompt to enable multi-network boost | "Enable multiple networks (Wifi and Cell) to increase your download speed? Tap OK to go to settings."; one-time flag promptMultiNetwork; action "Enable Cell Network". | strings enableMobileDataAndIncreaseYourSpeed, EnableCellNetwork; flag promptMultiNetwork | confirmed from strings |
| TDM-0142 | Network selector in the add-download dialog | Spinner "Network" with the four network modes inside the add-download dialog; hidden unless flag showNetworksOnDownloadPromptPref is set. | layout new_download_dialog_turbo: networkLayout, networkOption; showNetworksOnDownloadPromptPref | confirmed from APK layout/menu XML |
| TDM-0143 | No networks / mobile data notices | "No Networks Available"; "Make sure you monitor your mobile data usage."; "Mobile Network will disconnect when app is in the background." | strings NoNetworksAvailable, mobileDataAllowed, mobileDataRestricted | confirmed from strings |
| TDM-0144 | Disallow cellular background usage | Dormant setting text "Disallow Cellular network background usage - Stop Downloads when using Mobile Data in the Background"; unreferenced in 8.05. | strings disallowBackgroundDownloadOnCellularNetworkTitle, disallowBackgroundDownloadOnCellularNetworkSummary; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0145 | Force-enable Wi-Fi on start / on auto retry | Dormant texts "Enable Wifi on Start", "Force Connect Wifi - Turn On Wifi if it is Off when Auto Retry (Warning: Consumes Battery)"; unreferenced; CHANGE_WIFI_STATE is still declared. | strings forceConnectWifiTitle, autoRetryForceReconnectWifiPrefTitle; permission CHANGE_WIFI_STATE; strings unreferenced by code (dormant) | confirmed from strings (strings unreferenced by 8.05 code: possibly dormant) |
| TDM-0146 | Connectivity, screen and power triggers for auto retry | Runtime receivers for CONNECTIVITY_CHANGE, wifi STATE_CHANGE, SCREEN_ON/OFF, ACTION_POWER_CONNECTED/DISCONNECTED and BATTERY_CHANGED; hint "Connect your Power Charger" (unreferenced). | receivers f0.d (NetworkExec), f0.e (ScreenExec), f0.c (BatteryExec) | inferred from code strings |
| TDM-0147 | Alarm receiver for periodic queue retry | Receiver TDMServiceAlarmReceiver (not exported) driven by AlarmManager.setAndAllowWhileIdle; this is the only timed automation, there is no start/stop-at-time scheduler. | receiver com.okythoos.android.tdmpro.receiver.TDMServiceAlarmReceiver | confirmed from manifest |
| TDM-0230 | CHANGE_NETWORK_STATE for multi-network use | CHANGE_NETWORK_STATE and ACCESS_NETWORK_STATE declared; they back the multi-network feature. | android.permission.CHANGE_NETWORK_STATE | confirmed from manifest |

### 4.2 Related strings (verbatim)

| String name | Text | Referenced in 8.05 |
|---|---|---|
| MutlipleNetworkBoost | Multiple Network Boost ⚡ | yes |
| networkTypeAdapterPrefSummary | Choose Multiple Networks for Faster Speeds | yes |
| networkTypeAdapterPrefTitle | Network Interface | no |
| WifiOnly | Wifi Only (Single) | yes |
| AnyNetwork | Any (Single) | yes |
| AllMultiple | All (Multiple: Wifi and Cell) ⚡ | yes |
| UserDefined | User Defined | yes |
| UserDefinedNetworks | User Defined Networks | yes |
| PreferedSingle | Prefered (Single) | no |
| CustomMultiple | Multiple | no |
| Networks | Networks | no |
| Network | Network | yes |
| Wifi | Wifi | no |
| Cellular | Cellular | no |
| WifiAndCellular | Wifi and Cellular | no |
| WifiOrCellular | Wifi or Cellular | no |
| enableMobileDataOnlyAppsTitle | Enable Wifi and Mobile | yes |
| enableMobileDataOnlyAppsSummary | To download using multiple networks (Wifi and Mobile Data) tap here to go to settings and enable 'Mobile Data'. Some devices might require you to also enable 'Mobile Data Only Apps'. When downloading a file you will see multiple icons indicating the networks used, if not then try adding the app to the list of 'Mobile Data Only Apps'. | yes |
| enableMobileDataAndIncreaseYourSpeed | Enable multiple networks (Wifi and Cell) to increase your download speed? Tap OK to go to settings. | yes |
| notEnoughMultiNet | Not enough Networks: you need at least 2 active Networks for multi-network boost.\nSee Online Help/FAQ for more information? | yes |
| NoNetworksAvailable | No Networks Available | yes |
| EnableCellNetwork | Enable Cell Network | yes |
| EnableWifiAndCellNetwork | Enable Wifi and Cell Network | no |
| mobileDataAllowed | Make sure you monitor your mobile data usage. | yes |
| mobileDataRestricted | Mobile Network will disconnect when app is in the background. | yes |
| BackgroundMobileData | Background Mobile Data | yes |
| BackgroundDataIsAllowed | Background Mobile Data is Allowed | yes |
| BackgroundDataIsNotRestricted | Background Mobile Data is Not Restricted | yes |
| BackgroundDataIsRestricted | Background Mobile Data is Restricted | yes |
| disallowBackgroundDownloadOnCellularNetworkTitle | Disallow Cellular network background usage | no |
| disallowBackgroundDownloadOnCellularNetworkSummary | Stop Downloads when using Mobile Data in the Background | no |
| autoRetryOnlyWifiPrefTitle | Use Only Wifi on Auto-Retry | yes |
| autoRetryOnlyWifiPrefSummary | Prevents Mobile Data Charges. (Recommended) | yes |
| forceConnectWifiTitle | Enable Wifi on Start | no |
| forceConnectWifiSummary | Enable Wifi when Start Downloading | no |
| autoRetryForceReconnectWifiPrefTitle | Force Connect Wifi | no |
| autoRetryForceReconnectWifiPrefSummary | Turn On Wifi if it is Off when Auto Retry (Warning: Consumes Battery) | no |
| wifiOnPrefTitle | Keep Wifi On | yes |
| wifiOnPrefSummary | Keeps Wifi On While Downloading | yes |
| wifiOnDuringSleepPrefTitle | Keep Wifi On during Sleep | yes |
| enableTurboModePrefTitle | Maximize All Open Connections | yes |
| enableTurboModePrefSummary | Use All Available Connections to Maximize Speed (Recommended) | yes |
| turboMode | Turbo Mode | no |
| normalMode | Normal Mode | no |
| numChunkPrefTitle | Max Connections | yes |
| numChunkPrefSummary | More connections increase speed, though too many might cause failures. | yes |
| numberOfConnections | Number of Connections | yes |
| TooManyConnections | Too many Connections might slow down your device. | yes |
| connModeDefPrefTitle | Defensive Connection | yes |
| connModeDefPrefSummary | Reduce errors due to Servers not supporting multiple Connections | yes |
| failureTryNormalMode | Download failed\nRefresh your page and try downloading using fewer Threads/Connections | no |
| speedOptimizationPrefCatSummary | Connection Threads, Max Downloads, Speed, Networks (Wifi, Cell), Buffers | yes |

### 4.3 What the code names show

- Mode enum: `WifiOnly`, `AnyNetwork`, `AllMultiple`, `UserDefined` (values 0-3 of `networkAdapterTypePref`; code fallback "1").
- Adapter type enum: `Ethernet`, `Wifi`, `Cellular`, `WiMax`, `Other`, `Null`, `Bluetooth`, `Vpn`, mapped from `NetworkInfo.getType()` 9, 1, 0, 6, 7, 17.
- Enumeration: `ConnectivityManager.getAllNetworks()` then `getNetworkInfo(Network)`; each network is wrapped in an adapter object (class `b1.a`).
- Binding path A (per `Network`): `Network.openConnection(URL)`, `Network.bindSocket(Socket)`, `Network.getSocketFactory()`.
- Binding path B (per `NetworkInterface`, class `z1.c`): `NetworkInterface.getInetAddresses()`, `new InetSocketAddress(addr, 0)`, `Socket.bind(...)`; names starting `eth` / `en` are treated as Ethernet and `wlan` as Wi-Fi.
- HTTP layer: a selector key `httpClientPref` (array Native / OkHttp / Custom, fallback "3"). The custom client subclasses `HttpURLConnection` / `HttpsURLConnection`, opens its own `Socket` from a `SocketFactory`, resolves hosts with `InetAddress.getAllByName` and sets SNI (`SNIHostName`). No OkHttp classes exist in the dex.
- Stored selection: `networkAdaptersListPref` (comma-separated); `enableForceNetworkAdaptersPref`; one-time flags `promptMultiNetwork`, `showNetworksOnDownloadPromptPref`.
- Absent from app code: `requestNetwork`, `registerNetworkCallback`, `bindProcessToNetwork`, any `NetworkRequest` builder. How a cellular network is kept up while Wi-Fi is connected is therefore not visible; the help text asks the user to enable "Mobile Data" / "Mobile Data Only Apps" in system settings.
- Multi-source: no evidence. The download table has one `URL_PATH` per item; `ORIGINURL` is the page the link came from, not a mirror.

## 5. Menus

Only three menu XML files exist; all other menus are built in code.

| Menu XML | Items |
|---|---|
| activity_main_drawer | Turbo Browser (nav_browser), Downloads (nav_downloads), History (nav_history), Media Library (nav_media_library), Settings (nav_settings) |
| search_menu | Refresh (action_search, action view button) |
| search_fav | Refresh (action_search, action view button) |

A shared action enum in code (class `s1.a`, about 190 names) covers the code-built menus. Names relevant to this app and backed by referenced strings: ADD, START, STARTQUEUE, START_SELECTED, PAUSE, PAUSEALL, PAUSE_SELECTED, RESUME, CANCEL, CANCELALL, CANCEL_SELECTED, REMOVE, REMOVEALL, REMOVE_COMPLETED, REMOVE_AND_DELETE, CLEAR, CLEAR_SELECTED, ENQUEUE, ENQUEUE_SELECTED, RESTART, START_TURBO, START_NORMAL, RENAME, MOVE, MOVE_SELECTED, OPEN, OPEN_WITH, OPEN_FOLDER, SHARE, SHARE_URL, COPY, PROPERTIES, SHOW_ERROR, UPDATE_URL, CHECK_MD5_HASH, SET_AUTH, MULTISELECT, SELECTALL, UNSELECTALL, SORT, SORTTYPE, SEARCH, VIEW_MODE, ADD_MEDIA_LIB, LANGUAGE, HELP, RATE_APP, PRIVACY_POLICY, LICENSE, OTHER_LICENSES, SETTINGS, QUIT; browser: TABS, FORWARD, BACK, REFRESH, BOOKMARKS, ADDBOOKMARK, REMOVEBOOKMARK, WEBHISTORY, SHAREPAGE, PAGESOURCE, MOBILE_MODE, DESKTOP_MODE, SET_HOMEPAGE, BLOCKER, BLOCKSITE, ADDBLOCKSITE, IMPORT_HOSTS, ADD_WEBPAGE, ADD_WEBPAGE_FROM_LINK, GET_LINKS_FROM_SELECTED, OPEN_IN_BROWSER, CLEARHISTORY, CLEARCACHE, CLEARCOOKIES. The enum also holds names from the developer's other apps (TEMPO, LYRICS, SYNTH, PLAYLISTS, ACCOUNTS, LOGOUT), so an enum name alone is not evidence of a feature here.

## 6. Strings

- `strings_default.xml`: 1,150 strings = 686 app strings + 464 library strings (312 Mozilla components, 56 Material `mtrl_`, 27 AppCompat `abc_`, 20 `material_`, 11 `m3_`, others).
- 436 app strings are referenced by code or XML; 250 are unreferenced.
- Help text (`instructionsText`): "Turbo Download Manager provides fast and easy downloads directly to your external card. You can download files using the built-in Turbo Web Browser or share links and web pages from other web browsers..."
- Failure checklist (`errorInstructions`): check Wi-Fi or cell network; do not turn the screen off; enable auto-retry; do not put the app in the background; check background data restrictions; plug in the charger; check battery optimisation; increase the connection timeout; use the built-in browser; use 1 connection per download.
- Premium/ads texts: "Upgrade", "Ads", "Other Apps" exist but are unreferenced; rate prompt and share-app texts are referenced.
- Unreferenced (dormant) groups: overwrite policy, exit action, add-mode, completion action, notification tap action, resolve-file-info toggle, short toast toggle, auto-stop service, keep-service-alive, force Wi-Fi, include paused/queued in auto retry, cellular background ban, enhanced download detection, plugins, fullscreen toggle, upload and Google-account texts, certificate detail lines, "Enter MD5 Hash", "Deep Search", "View Page Source", "Maximum number of opened windows is reached".

## 7. Code-level limits, defaults and lists

| Item | Value | Source |
|---|---|---|
| Connections per download | 1-9, default 3 | integers + seekbar min set in code |
| Unused wider arrays | connections 1-10 (listChunkLite), simultaneous 1-8 (listDownPlus), buffers to 524288 (listBufferSizeLite) | arrays not referenced by the shipped XML |
| Simultaneous downloads | 1-4, default 1 | integers |
| Max speed slider | 0-1000; 1000 = "MAX"; value/1000 x 5,242,880 B/s | code constants in settings fragment |
| Buffer default | 32768 | XML and code fallback |
| Read timeout default | 20000 ms | XML and code fallback |
| Retry trials default | 5 | XML and code fallback |
| Queue retry interval default | 5 min | XML and code fallback |
| Failed-download retry interval | array 5 s, 30 s, 1 min, 2 min, 5 min; code fallback "7" | hidden key autoRetryFailedDownloadIntervalPref |
| URL field length | 32,768 characters | layout maxLength |
| Schemes accepted | http, https, data | code prefixes |
| Schemes rejected with a message | ftp, ftps | strings + code |
| MIME types watched in browser | text/html, video/mp4, video/webm, image/jpg, image/jpeg, image/png, image/gif, image/webp | browser activity strings |
| Extensions treated as media | mp3, wav, mid, aac, ac3, flac, ogg, oga, m4a; bmp, jpeg, jpg, png, gif, webp; mp4, mkv, 3gp, webm, m4v, ts, m4s | file utility strings |
| Blocked hosts | youtube.com, m.youtube.com, googlevideo.com, ytimg.com | code strings |
| Checksums | MD5, SHA-1, SHA-256 | MessageDigest names |
| Databases | TURBODOWNLOADER (downloads, download_chunks), TURBOBROWSER (history), FAVTURBODPRO (favorites) | SQL strings |
| Search engines wired | Google, DuckDuckGo, Bing | code + array |
| Languages | en, es, fr, it, pt | code list |

Hidden preference keys read in code but absent from every settings XML: autoRetryFailedDownloadIntervalPref, batteryOptimizationRememberPref, completionPref, cookieAndTrackingPolicyPref, enableAlarmPartialLocksPref, enableBufferedInputStreamPref, enableChunkSplitingPref, enableConnBalancerPref, enableDeepFileSearchPref, enableForceNetworkAdaptersPref, enableHTTPAuthPref, enablePrivateStoragePref, enableSDCardAccessApiPref, enableSaveStateRegularlyPref, enableSslTrustAllPref, enableStopIdleDownloadsPref, enableThrottlingPref, httpClientPref, modePref, networkAdaptersListPref, notificationOpenPref, prioPref, promptPref, screenOnPref, showNetworksOnDownloadPromptPref, userAgentPref, viewModePref, autoRetryTriaslPref (legacy misspelling).

## 8. Manifest

- **Permissions (13)**: INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE, WAKE_LOCK, VIBRATE, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE, POST_NOTIFICATIONS, FOREGROUND_SERVICE, FOREGROUND_SERVICE_DATA_SYNC.
- **Application flags**: allowBackup=false, largeHeap=true, supportsRtl=true, usesCleartextTraffic=true, requestLegacyExternalStorage=true.
- **Exported activities**: TDMWebBrowserActivity (MAIN/LAUNCHER, "Turbo Browser"); TDMDownloadPromptActivity ("Turbo Download": VIEW http/https with */*, SEND text/plain); TDMIntentBrowserActivity ("Turbo Browser": VIEW http/https, SEND text/plain); mozilla WebAppLauncherActivity (PWA_LAUNCHER).
- **Other activities (not exported)**: TDMQueueActivity, TDMHistoryActivity, TDMMediaLibraryActivity, TurboDownloadMoverActivity ("Turbo Download Exporter"), TDMDirectoryFileManagerActivity, TDMGUFileManagerActivity, TDMSettingsMainActivity, TDMSettingsActivity, TDMBrowserSettingsActivity, TDMWebHistoryActivity, TDMBookmarksActivity, TDMBlockerManagerActivity, TDMImageViewerActivity ("Turbo Photo Viewer"), TDMMediaPlayerActivity, StorageManagerActivity, AdActivity.
- **Services**: TDMDownloadService (foregroundServiceType dataSync, not exported, 12 internal actions); AdService; Mozilla MediaService and addon-update NotificationHandlerService; WorkManager services; Room MultiInstanceInvalidationService.
- **Receivers**: TDMServiceAlarmReceiver (not exported); WorkManager receivers (its boot receiver is disabled by default). No app-owned BOOT_COMPLETED receiver.
- **Providers**: androidx FileProvider (`com.okythoos.android.tdm.fileprovider`), two Mozilla FileProviders, MobileAdsInitProvider, androidx startup. None exported.
- **Not present**: AppWidget provider, TileService, static shortcuts, ChooserTarget/direct share, accessibility service, VPN service, document provider, custom URL schemes, magnet or file-type handlers.
- **Queries**: VIEW https BROWSABLE and CustomTabsService.

## 9. Third-party SDKs

| SDK | Evidence | Purpose |
|---|---|---|
| Google Mobile Ads (AdMob) | manifest APPLICATION_ID, AdActivity, AdService, MobileAdsInitProvider; AdView in TDMQueueActivity | banner ads |
| Google UMP consent | classes com.google.android.gms.internal.consent_sdk | ad consent |
| Google Play services measurement / basement | classes com.google.android.gms.internal.measurement, common | shipped with the ads SDK; no Firebase SDK classes beyond three exception types |
| Mozilla Android Components | browser-engine-system, toolbar, awesomebar, tabstray, menu, session, search, findinpage, prompts, downloads, pwa, readerview, addons, sitepermissions, contextmenu | browser UI on system WebView |
| AndroidX | core, appcompat, preference, room, work, webkit, browser, documentfile, paging, lifecycle | platform libraries |
| Material Components | com.google.android.material | UI |
| Kotlin stdlib and coroutines | kotlin, kotlinx.coroutines | runtime |
| DiskLruCache | libcore.io.DiskLruCache strings | thumbnail cache |

Not found: Play Billing, Firebase Analytics/Crashlytics SDKs, Facebook, AppLovin, Unity Ads, OkHttp, ExoPlayer/Media3, FFmpeg, any torrent library.

## 10. Arabic and other locales

- Resource table lists 118 locales, but app strings are translated only into es, fr, it and pt (default English).
- `strings_ar.xml` holds 334 strings: 235 Mozilla components, 36 Material, 27 AppCompat and other library strings. Only 2 of the 686 app string names appear in it (`copy`, `switch_to_tab_description`), and both collide with library names. App coverage in Arabic is effectively 0%.
- `strings_ru.xml` holds 384 strings with the same pattern (2 app names).
- supportsRtl=true is set, so layouts mirror, but all app text would stay English on an Arabic device.

## 11. Master-list rows contradicted or corrected by this APK

The master file read here has 1,865 data rows (the brief said 1,741).

| Master row | Claim about Turbo DM | APK 8.05 evidence | Verdict |
|---|---|---|---|
| A-0001 | "Turbo DM 10" parts | Max Connections seekbar max 9 (`maxDownloadsConnsDefault`=9); a 1-10 array exists but is unused | Contradicted: 9 in this build |
| A-0017 | Turbo mode "unlocks the maximum thread count (likely)" | Setting is "Maximize All Open Connections: Use All Available Connections to Maximize Speed", default on; the thread cap is a separate slider | Corrected wording |
| A-0234 | Combines Wi-Fi, cellular and Ethernet | Confirmed in principle; UI text names Wi-Fi and Cell only; code also knows Ethernet, WiMax, Bluetooth, VPN; needs at least 2 active networks; default is single network | Confirmed with detail |
| B-0207 | Custom User-Agent (Turbo DM listed) | Only Android / Desktop, via a hidden key and the "Desktop Site" menu item; no free-text User-Agent | Contradicted for custom UA |
| B-0223 | "content block manager blocks images, ads and scripts" | Block Manager is a domain allow/block list with hosts-format import plus popup blocking and an image-loading switch; no cosmetic or script filters | Partly contradicted |
| B-0590 | Notes: "Turbo DM scheduling unverified" | No scheduler screen, strings or exact-alarm permission; only a periodic "retry queue" alarm | Resolved: no scheduler |
| C-0479 | "Turbo DM: AdMob + Firebase" | AdMob and UMP consent present; no Firebase SDK (only gms measurement classes bundled with ads) | Contradicted for Firebase |
| B-0003 / C-0436 | Turbo DM VIEW handler, noted "third-party source only" | Manifest confirms VIEW http/https with */* on two exported activities | Confirmed, note can be upgraded |
| C-0231 | "Turbo DM 5" languages | en, es, fr, it, pt | Confirmed |
| A-0094, B-0496 to B-0498 | MD5 / SHA-1 / SHA-256 | Confirmed; calculation only, no expected-hash comparison | Confirmed |
| B-0277 / C-0511 | YouTube excluded | Message and host list confirmed | Confirmed |
| C-0477 | Banner ad in the free build | Banner exists in this build although the package id ends in "tdmpro"; no billing library | Confirmed; no paid tier visible |
| B-0266 | Turbo "open link in external browser" | "Open URL With" string is unreferenced; only an enum name OPEN_IN_BROWSER | Unverified |
| A-0039 | "Turbo DM no size limit" | SIZE is a 64-bit column; no limit text; cannot be proven statically | Unverified |
| C-0168 | Notification type selectable between visual and sound | Separate sound, vibration and lights toggles | Confirmed, wording differs |

## 12. Merge summary

MATCH 195, NEW 34, NOISE 12. NOISE holds absence findings (so that Turbo DM is not added to those master rows), unreferenced legacy strings, library-only assets and build metadata.

| ID | NEW item | Target category |
|---|---|---|
| TDM-0008 | Network mode: User Defined | A3 Network |
| TDM-0009 | User Defined Networks chooser | A3 Network |
| TDM-0010 | Enable Wifi and Mobile (system settings shortcut) | A3 Network |
| TDM-0016 | Defensive Connection | A1 Download engine |
| TDM-0021 | Use Only Wifi on Auto-Retry | A3 Network |
| TDM-0024 | Keep Wifi On during Sleep (system shortcut) | A3 Network |
| TDM-0038 | Notification Thumbnails | C2 Notifications, widgets, tiles, overlays and dialogs |
| TDM-0039 | Icon/Thumbnail Size | C3 Appearance and personalisation |
| TDM-0040 | Icon/Thumbnail Quality | C3 Appearance and personalisation |
| TDM-0042 | Retrieve File Size for Images | B1 Link capture and adding downloads |
| TDM-0044 | Video Preview for large files only | B1 Link capture and adding downloads |
| TDM-0045 | Retrieve File Size for Videos | B1 Link capture and adding downloads |
| TDM-0046 | Enable Photo Strip | B5 Post-download processing |
| TDM-0049 | Notify On Start | C2 Notifications, widgets, tiles, overlays and dialogs |
| TDM-0054 | Enable Lights | C2 Notifications, widgets, tiles, overlays and dialogs |
| TDM-0055 | Lockscreen Notification Info | C6 Security and privacy |
| TDM-0058 | On Notification Press action | C2 Notifications, widgets, tiles, overlays and dialogs |
| TDM-0074 | Enable Third Party Cookies | C6 Security and privacy |
| TDM-0083 | Cookie and tracking policy | C6 Security and privacy |
| TDM-0086 | Enable Fullscreen for videos | B2 Built-in browser |
| TDM-0092 | HTTP client selector | A1 Download engine |
| TDM-0094 | Connection balancer | A1 Download engine |
| TDM-0139 | Network icons on each download row | C1 Main interface and download list |
| TDM-0141 | Prompt to enable multi-network boost | A3 Network |
| TDM-0144 | Disallow cellular background usage | A3 Network |
| TDM-0150 | Total speed in the drawer header | C1 Main interface and download list |
| TDM-0151 | Navigation drawer | C1 Main interface and download list |
| TDM-0155 | URL validation messages | B1 Link capture and adding downloads |
| TDM-0163 | Enqueue / Reset (all or selected) | A6 Queues and concurrency |
| TDM-0179 | Media Library with categories | B5 Post-download processing |
| TDM-0183 | File-type icon set | C1 Main interface and download list |
| TDM-0201 | Iframe content scan | B1 Link capture and adding downloads |
| TDM-0226 | Fullscreen video in browser | B2 Built-in browser |
| TDM-0227 | System WebView update prompt | B2 Built-in browser |

## 13. What remains unverified

- Runtime behaviour of every item marked "inferred from code strings" or "possibly dormant": 65 rows rest on code constants or unreferenced strings, and nothing was run.
- How the cellular network is requested and kept alive while Wi-Fi is connected: no `requestNetwork` call is visible in app code.
- How connections are distributed across networks (per chunk, round-robin, by speed) and what "Maximize All Open Connections", the connection balancer and chunk splitting actually do.
- The unit and scale of the Max Speed slider (5 MiB/s full scale is read from two constants only).
- Whether hidden keys (HTTP client, SSL trust-all, private storage, User-Agent, cookie policy, notification tap action, priority, add mode) can be reached from any screen in 8.05.
- The full contents of code-built menus: browser overflow menu, download long-press menu and their exact order.
- Whether reader view, PWA install, add-on support and site permissions from the Mozilla components are exposed to the user.
- HLS handling: `.m3u8`, `ts`, `m4s` are recognised, but no merger is present; whether segments are offered one by one is unknown.
- Player gestures (only volume and brightness overlays are visible), subtitle support and codec coverage.
- Maximum file size, behaviour above 4 GB and on SD cards under scoped storage.
- Whether a consent form is actually shown, which ad formats besides the banner are used, and whether an ad-free build or purchase exists outside this APK.
- Differences between this build and other store variants or older versions (for example the 10-connection and 8-download arrays).
