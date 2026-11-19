# Flud and tTorrent Lite for Android: feature and settings inventory from the APKs

Static reading of two uploaded APKs: Flud 1.8.3.1 (`com.delphicoder.flud`, versionCode 2000095, minSdk 16, targetSdk 29) and tTorrent Lite 1.8.3 (`hu.tagsoft.ttorrent.lite`, versionCode 30000168, minSdk 21, targetSdk 30). Sources read: resources.arsc (strings, string-arrays, integer/bool values), every binary preference, menu and main layout XML, the manifest, dex string pools, const-string and framework-call references inside the app packages, and printable strings of the native torrent libraries. Nothing from the APKs was executed.

Row IDs FLD-0001 to FLD-0137 and TTL-0001 to TTL-0137 are the same as in `torrent_apps_delta.csv` and `torrent_apps_merge_map.csv`.

## 1. Headline findings

- **Settings decoded**: Flud has 75 preference entries in 11 XML files (9 are navigation entries on the settings home, so 66 settings or actions; 15 categories). tTorrent Lite has 79 entries in its 3 default XML files (preferences, interface, network settings) plus three version variants: `xml-v26/preferences_interface.xml` (5 entries), `xml-v29` and `xml-v30/preferences_network_settings.xml` (23 and 22 entries).
- **Engines**: Flud uses libtorrent **1.1.13** (`1.1.13.0`, peer fingerprint `-LT11D0-`) with OpenSSL 1.1.1d in `libclient.so`. tTorrent Lite uses libtorrent **1.2.17** (`libtorrent/1.2.17.0`, `-LT12H0-`) with OpenSSL 1.1.1q and Boost 1.74 in `libtorrent_wrapper.so` (SWIG wrapper). Neither engine supports BitTorrent v2 (it arrived in libtorrent 2.0) or WebTorrent (libtorrent 2.1). No v2 strings such as `piece layers` were found.
- **Exposure of engine options** comes from the JNI surface, not from the settings_pack name table. Both libraries contain libtorrent's full setting-name table, so it shows nothing about what the apps expose. Flud's JNI (`TorrentDownloaderService_*`, 109 natives) sets DHT, LSD, UPnP, NAT-PMP, uTP, encryption, proxy, port, connection limit, rate limits, active limits, contact-all-trackers, IP filter, and per-torrent limits, sequential, first/last pieces, name, trackers and storage move. tTorrent's `SessionImpl_*` and `TorrentImpl_*` cover the same session switches plus `set_ratio_limit`, `set_seeding_time_limit`, `set_auto_remove_torrents`, `set_dont_count_slow_torrents` and `set_max_uploads`, along with a `CreateTorrent` class (trackers, url/http seeds, comment, creator, private flag).
- **What only one app has**: Flud has per-torrent speed limits, first-and-last-pieces-first, add on top of queue, always contact all trackers, encryption split into incoming, outgoing and level, scheduled start/stop with Wi-Fi switching, session statistics, saving .torrent copies, per-feed save path, completion broadcasts and the Downloads-app hand-off. tTorrent has seeding limits (ratio, time, auto-remove), labels with colour and save path, create torrent, a web interface (HTTP/HTTPS, Basic auth, Transdroid support), an automatic IP-blocklist update, a Wi-Fi SSID whitelist (before Android 10), feed export/import, boot start, Android backup and Force English.
- **Version variants (tTorrent)**: `xml-v26` removes the "Status notification" switch because the notification channel replaces it. `xml-v29` removes the SSID whitelist preference, and the `values-v29` array drops the fourth Network usage option. `xml-v30` removes the IP filter file path and sets "Automatic IP filter updates" to on and disabled, because scoped storage leaves the downloaded list as the only source.
- **Monetisation**: Flud Free shows an AdMob banner and has interstitials controlled by Remote Config (`show_interstitials=false` by default, probability 0.7, 120 s gap). It mediates through AppLovin and Unity Ads. The only paid offer in this APK is "Get ad-free version", a separate package `com.delphicoder.flud.paid`. tTorrent Lite shows Unity Mediation ads (Unity Ads and Vungle adapters, a banner and an interstitial). It sells the ad-free app `hu.tagsoft.ttorrent.noads` and still accepts a legacy PayPal serial. Neither APK lists features as Pro-only besides ad removal, and no Play Billing library is present in either.
- **Lite speed cap**: master row A-0379 says tTorrent Lite is capped at 250 kB/s. That cap is not visible in the Java layer: the limit preferences default to 0, and `DOWNLOAD_RATE_LIMIT` is passed straight to `set_download_rate_limit`. No 250 kB/s string or constant was found. A cap inside the native wrapper was not checked.
- **Arabic**: Flud covers 339 of 381 app strings (89.0%). The missing ones are mainly consent, onboarding, licence and channel-name texts. tTorrent covers 459 of 479 (95.8%), missing the SimpleStorage access helper texts, the changelog and the What's new texts.
- **Third-party SDKs**: Flud has Google Mobile Ads, AppLovin SDK and MAX mediation, Unity Ads, Firebase Analytics, Remote Config, A/B Testing, IID/Messaging, Crashlytics (Fabric-era, with NDK), Volley, Rome RSS parser and Gson. tTorrent Lite has Unity Mediation, Unity Ads, Vungle, IAB OMID, Firebase Crashlytics (with NDK), Performance, Remote Config, Analytics connector, Installations, A/B Testing, Google Datatransport, OkHttp3, ORMLite, RxJava, Joda-Time, Otto event bus, NanoHTTPD (embedded), SimpleStorage, LicensesDialog, ReLinker and WorkManager.
- **This Flud copy is an x86_64-only split.** It carries `lib/x86_64` only and the manifest has `com.android.vending.derived.apk.id=27`. The tTorrent copy is signed with `META-INF/BNDLTOOL.RSA` and carries four ABIs (universal APK built by bundletool).

## 2. Method and evidence classes

| Confidence label | Evidence | Flud rows | tTorrent rows |
|---|---|---|---|
| confirmed from APK preference XML | Decoded preference XML, with @string/@array references resolved from resources.arsc | 64 | 76 |
| confirmed from strings | String resources, including strings wired into decoded menu/layout XML and remote-config defaults | 57 | 50 |
| confirmed from manifest | AndroidManifest.xml components, permissions, meta-data | 9 | 8 |
| inferred from code strings | Dex const-strings, JNI export names or native-library strings; marked "likely" in the CSV | 7 | 3 |

Tools (in `/home/claude/apk_tools/torr/`): `ax.py` (binary XML dump), `vals.py` and `arr2.py` (arrays and values, English and Arabic), `prefs.py` (preference decoder with reference resolution), `menus.py` (menu/layout decoder), `strs.py` (app vs library strings), `cls.py` (const-strings and framework calls per app class), `dis.py` (single-method disassembly for limits), and `nat.py` (native printable strings). The extractions are in `/home/claude/apk_out/<app>/extracted/` (`prefs_decoded.txt`, `layouts_decoded.txt`, `app_strings.tsv`, `app_code.tsv`, `dex_strings.tsv`, `*_strings.txt`, `arrays.json`).

Limits marked "in code" (for example the Flud number-dialog maxima) come from integer constants passed to the dialog builder. The argument order was inferred, so treat them as likely.

## 3. Flud 1.8.3.1

### 3.1 Preference XML census

| File | Categories | Entries | Types |
|---|---|---|---|
| preference_root.xml | 0 | 9 | Preference 9 (section links) |
| preferences_storage.xml | 3 | 7 | Preference 4, CheckBox 3 |
| preferences_bandwidth.xml | 2 | 3 | Preference 2, EditText 1 |
| preferences_torrent.xml | 2 | 7 | Preference 4, CheckBox 3 |
| preferences_interface.xml | 1 | 6 | List 2, CheckBox 4 |
| preferences_network.xml | 5 | 15 | CheckBox 9, List 3, EditText 1, ProxyPreference 1, Preference 1 |
| preferences_proxy.xml | 0 | 7 | List 1, EditText 4, CheckBox 2 |
| preferences_power_mangement.xml | 1 | 7 | CheckBox 6, Preference 1 |
| preferences_scheduling.xml | 0 | 5 | TimePreference 2, CheckBox 3 |
| preferences_feeds.xml | 0 | 2 | Preference 2 |
| preferences_about.xml | 1 | 7 | Preference 5, CheckBox 2 |
| **Total** | 15 | 75 |  |

Arrays resolved: theme_names/values (Set by battery saver=2, Light=0, Dark=1), piece_map_names (Squares, Lines), encryption_names (Enabled, Disabled, Forced), encryption_level_names (Handshake only, Full stream only, Both, Both (prefer full stream)), proxy_type_names ((None), SOCKS4, SOCKS5, HTTP), priorities (Don't download, Normal, High, Max priority), feed_options (Open feed, Edit feed, Remove old items, Remove feed), and torrent_settings_array (Edit trackers, Maximum download speed, Maximum upload speed). Remote Config defaults: show_interstitials=false, interstitial_probability=0.7, interstitial_display_gap=120, translation_crowdsource_link (OneSky), file_status_fragment_artificial_delay=0.

### 3.2 Inventory (137 rows: Torrent 26, Files/Storage 14, Network 12, Scheduling/Automation 12, Security/Privacy 10, Engine 9, Interface 8, Capture 8, Statistics/Logs 8, Queue 6, Notifications/Widgets 6, Platform integration 5, Monetisation 5, Settings/Profiles/Backup 4, Appearance 4)

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| FLD-0001 | Settings | Settings/Profiles/Backup / Settings home | Settings home with nine sections | Preference screen | Sections: Storage, Bandwidth, Torrent, Interface, Network, Power management, Scheduling, Feeds, About (each a fragment with an icon). | preference_root.xml: pref_storage, pref_bandwidth, pref_torrent, pref_interface, pref_network, pref_power, pref_scheduling, pref_feeds, pref_about | confirmed from APK preference XML |
| FLD-0002 | Settings > Storage | Files/Storage / Storage | Storage path | Folder picker | Default save folder for new torrents; default /storage/emulated/0/Download (placeholder); SD card chosen through a document-tree (SAF) grant. | save_path | confirmed from APK preference XML |
| FLD-0003 | Settings > Storage > Move after download | Files/Storage / Storage | Move after download | Toggle | Off by default; moves completed torrents to another folder. | move_after_download | confirmed from APK preference XML |
| FLD-0004 | Settings > Storage > Move after download | Files/Storage / Storage | Move completed to location | Folder picker | Target folder for completed torrents; enabled only when Move after download is on. | move_location (dependency move_after_download) | confirmed from APK preference XML |
| FLD-0005 | Settings > Storage > Copy torrent files | Files/Storage / Storage | Copy torrent files | Toggle | Off by default; keeps a copy of .torrent files; for magnet links the .torrent is written after metadata arrives. | copy_torrent_files | confirmed from APK preference XML |
| FLD-0006 | Settings > Storage > Copy torrent files | Files/Storage / Storage | Copy torrent files to location | Folder picker | Folder that receives copied .torrent files; depends on Copy torrent files. | copy_torrent_location (dependency copy_torrent_files) | confirmed from APK preference XML |
| FLD-0007 | Settings > Storage > Watch incoming directory | Files/Storage / Storage | Watch incoming directory | Toggle | When Flud runs, .torrent files found in the folder are added automatically and then deleted. Implemented with FileObserver. | watch_directory | confirmed from APK preference XML |
| FLD-0008 | Settings > Storage > Watch incoming directory | Files/Storage / Storage | Directory to watch | Folder picker | Folder observed for new .torrent files; depends on Watch incoming directory. | directory_to_watch (dependency watch_directory) | confirmed from APK preference XML |
| FLD-0009 | Folder picker | Files/Storage / Storage | App-specific folder uninstall warning | Dialog | Warns that a folder under Android/data/com.delphicoder.flud is deleted by Android on uninstall; has Do not show again. | deletable_folder_warning_dialog; warning_app_specific_directory; do_not_show_again | confirmed from strings |
| FLD-0010 | Folder picker | Files/Storage / Storage | SD card access through document tree | Dialog | Select SD card, then pick its topmost folder in the system picker (select_document_tree_help, wrong_sd_card_selected). | select_sd_card; select_document_tree_help; wrong_sd_card_selected; sd_card_x | confirmed from strings |
| FLD-0012 | Folder picker | Files/Storage / Storage | Folder chooser with new folder | Dialog | Built-in folder chooser with base-directory spinner (internal / SD cards), New folder and empty-folder hint. | folder_chooser_dialog; new_folder; empty_folder; error_create_dir | confirmed from strings |
| FLD-0011 | Add torrent | Files/Storage / Storage | Free-space display and low-space warning | Dialog field | Add screen shows free space of the target; warns 'not enough free space' with Add anyway. | free; free_space_warning; not_enough_free; add_anyway | confirmed from strings |
| FLD-0088 | Add torrent | Torrent / Add | Download .torrent from URL | Progress screen | HTTP(S) .torrent is fetched with progress; errors for timeout, invalid URL, not a torrent. | fragment_torrent_file_download_progress; download_timeout; torrent_invalid_url | confirmed from strings |
| FLD-0118 | Add torrent | Torrent / Add | Add torrent screen | Screen | Info and Files tabs: editable name, storage path, sequential, first&last pieces, size and free space, hash, comment, creation date, created with. | add_torrent_activity_info; add_torrent_activity_files | confirmed from strings |
| FLD-0120 | Add torrent | Torrent / Add | Magnet metadata fetch before adding | Engine | Magnet is first added for metadata only, then converted (native addMagnetUriForMetadataDownload, convertMetadataMagnetTorrent). | addMagnetUriForMetadataDownload; magnet_uri_info | inferred from code strings |
| FLD-0121 | Add torrent | Torrent / Add | Duplicate torrent handling | Dialog | 'This torrent is already present in the list'; native mergeMagnetUri / mergeTorrent merge trackers into the existing torrent. | torrent_exists; mergeTorrent; mergeMagnetUri | confirmed from strings |
| FLD-0013 | Settings > Interface | Files/Storage / Storage | Show hidden files/folders | Toggle | Off by default; shows dot-folders in Flud's file and folder choosers. | show_hidden_files | confirmed from APK preference XML |
| FLD-0025 | Settings > Interface | Appearance / Theme | Theme | List | Set by battery saver (default) / Light / Dark. | theme (default 2 = Set by battery saver) | confirmed from APK preference XML |
| FLD-0026 | Settings > Interface | Platform integration / System Downloads | Add to Downloads app | Toggle | On by default; registers finished files in the system Downloads app (DownloadManager) with description 'Downloaded using Flud'. | add_to_downloads_app (default true); downloaded_using_flud | confirmed from APK preference XML |
| FLD-0027 | Settings > Interface | Appearance / Piece map | Piece map style | List | Squares (default) / Lines for the Pieces tab. | piece_map_style (default 0 = Squares) | confirmed from APK preference XML |
| FLD-0014 | Settings > Bandwidth | Torrent / Speed | Maximum download speed | Number dialog | Global download limit in KiB/s; 0 = unlimited (speed_pref_message). | max_download_rate (default 0) | confirmed from APK preference XML |
| FLD-0015 | Settings > Bandwidth | Torrent / Speed | Maximum upload speed | Number dialog | Global upload limit in KiB/s; 0 = unlimited. | max_upload_rate (default 0) | confirmed from APK preference XML |
| FLD-0016 | Settings > Bandwidth | Torrent / Speed | Low upload-limit warning | Hint | Warns that a too low upload limit can reduce download speed. | upload_speed_too_low | confirmed from strings |
| FLD-0017 | Settings > Bandwidth > Connection settings | Engine / Connections | Maximum number of connections | Number field | Global connection limit, default 200, digits only, max 6 characters, must not be less than 2. | max_connect (default 200); max_connect_atleast | confirmed from APK preference XML |
| FLD-0018 | Settings > Torrent > Queue | Queue / Queue | Maximum active downloads | Number dialog | Default 3; dialog range up to 20 (code constant). | max_active_downloads (default 3; max 20 in code) | confirmed from APK preference XML |
| FLD-0019 | Settings > Torrent > Queue | Queue / Queue | Maximum active uploads | Number dialog | Default 3; dialog range up to 30 (code constant). | max_active_uploads (default 3; max 30 in code) | confirmed from APK preference XML |
| FLD-0020 | Settings > Torrent > Queue | Queue / Queue | Maximum active torrents | Number dialog | Default 5; dialog range up to 50 (code constant). | max_active (default 5; max 50 in code) | confirmed from APK preference XML |
| FLD-0021 | Settings > Torrent > Queue | Queue / Queue | Add new torrents on top of the queue | Toggle | On by default; new torrents get the first queue position. | add_on_top_of_queue (default true) | confirmed from APK preference XML |
| FLD-0022 | Settings > Torrent > Default settings | Torrent / Trackers | Default trackers | Text dialog | Tracker list (one per line) added to every new torrent; stored in default_trackers.txt; native addTrackersToAllTorrents also exists. | default_trackers | confirmed from APK preference XML |
| FLD-0023 | Settings > Torrent > Default settings | Torrent / Download control | Sequential download by default | Toggle | Off by default; preset of the sequential checkbox on the add screen. | sequential_download (default false) | confirmed from APK preference XML |
| FLD-0024 | Settings > Torrent > Default settings | Torrent / Download control | First and last pieces first by default | Toggle | Off by default; preset for new torrents. | first_and_last_pieces_first (default false) | confirmed from APK preference XML |
| FLD-0028 | Settings > Interface > Notification settings | Notifications/Widgets / Completion | Torrent finish notification | Toggle | On by default; notification when a torrent finishes downloading. | show_notif_on_finish (default true) | confirmed from APK preference XML |
| FLD-0029 | Settings > Interface > Notification settings | Notifications/Widgets / Completion | Play notification sound | Toggle | Off by default; depends on the finish notification. | play_notif_sound (default false; dependency show_notif_on_finish) | confirmed from APK preference XML |
| FLD-0030 | System | Notifications/Widgets / Channels | Notification channels | System channels | Three channels: Downloading/seeding, Scheduled shutdown, Torrent finish (nc_torrent_downloader_service, nc_scheduled_shutdown, nc_torrent_completed); opens system channel settings. | notif_channel_download_service_name; notif_channel_scheduled_shutdown_name; notif_channel_torrent_finish_name | confirmed from strings |
| FLD-0068 | System | Scheduling/Automation / Scheduler | Alarm-based schedule and boot re-arm | Receiver | AlarmReceiver handles START_SERVICE_ACTION / SHUTDOWN_SERVICE_ACTION; BootReceiver (disabled until needed) re-arms after reboot. | receivers.AlarmReceiver; receivers.BootReceiver (enabled=false) | confirmed from manifest |
| FLD-0126 | System | Platform integration / Handlers | magnet: link handler | Intent filter | VIEW, BROWSABLE, scheme magnet on MainActivity. | MainActivity intent-filter scheme=magnet | confirmed from manifest |
| FLD-0127 | System | Platform integration / Handlers | .torrent file and URL handler | Intent filter | application/x-bittorrent and *.torrent for file, content, http and https schemes. | MainActivity intent-filters mimeType application/x-bittorrent; pathPattern .*\.torrent | confirmed from manifest |
| FLD-0128 | System | Platform integration / Service | Torrent foreground service | Service | TorrentDownloaderService runs with a persistent notification and a wake lock; no foregroundServiceType (targetSdk 29). | TorrentDownloaderService; FOREGROUND_SERVICE; WAKE_LOCK | confirmed from manifest |
| FLD-0130 | System | Platform integration / Automation | Completion broadcasts | Broadcast | Code sends com.delphicoder.flud.ACTION_TORRENT_COMPLETE and ACTION_FILE_COMPLETE with EXTRA_TORRENT_HASH, EXTRA_TORRENT_NAME, EXTRA_FILE_PATH, EXTRA_FILE_SIZE. | com.delphicoder.flud.ACTION_TORRENT_COMPLETE; ACTION_FILE_COMPLETE; EXTRA_* | inferred from code strings |
| FLD-0133 | System | Appearance / Language | Interface translations incl. Arabic | Locales | 83 resource locales; Arabic covers 339 of 381 app strings (89%). | strings_ar.xml | confirmed from strings |
| FLD-0031 | Not shown | Notifications/Widgets / Completion | Notification lights and colour | Hidden option | Strings 'Notification lights' and 'Select color' exist but no preference XML uses them in this build. | notification_lights; select_color | inferred from code strings |
| FLD-0032 | Settings > Network > Port settings | Network / Port | Use random port | Toggle | On by default; random port from 49152-65535; disables the port field. | enable_random_port (default true) | confirmed from APK preference XML |
| FLD-0033 | Settings > Network > Port settings | Network / Port | Set a port number | Number field | Default 55623; max 5 digits; errors: zero or above 65535 rejected; warning below 1024; 'Could not set the port number'. | port_number (default 55623); port_cannot_exceed; port_warning; error_port | confirmed from APK preference XML |
| FLD-0034 | Session status | Network / Port | Incoming-connection indicator | Status | Session status shows 'OK with port %d' or 'No incoming connections with port %d'. | port_ok; no_incoming_connections; has_incoming_connections_text | confirmed from strings |
| FLD-0035 | Settings > Network > Network extras | Engine / Peer discovery | Enable DHT | Toggle | On by default. | enable_dht (default true) | confirmed from APK preference XML |
| FLD-0036 | Settings > Network > Network extras | Engine / Peer discovery | Enable LSD | Toggle | On by default (Local Service Discovery). | enable_lsd (default true) | confirmed from APK preference XML |
| FLD-0037 | Settings > Network > Network extras | Engine / Port mapping | Enable UPnP | Toggle | On by default. | enable_upnp (default true) | confirmed from APK preference XML |
| FLD-0038 | Settings > Network > Network extras | Engine / Port mapping | Enable NAT-PMP | Toggle | On by default. | enable_natpmp (default true) | confirmed from APK preference XML |
| FLD-0039 | Settings > Network > Network extras | Engine / Peer discovery | Enable peer exchange | Toggle | On by default; applied after shutdown and restart of Flud. | enable_pex (default true); shutdown_and_restart_to_apply | confirmed from APK preference XML |
| FLD-0040 | Settings > Network > Network extras | Torrent / Trackers | Always contact all trackers | Toggle | Off by default; announce to all trackers instead of tier order. | contact_all_trackers (default false) | confirmed from APK preference XML |
| FLD-0041 | Settings > Network > Network extras | Engine / Transport | Enable uTP | Toggle | On by default. | enable_utp (default true) | confirmed from APK preference XML |
| FLD-0042 | Settings > Network > Encryption | Security/Privacy / Encryption | Encryption for incoming connections | List | Enabled (default) / Disabled / Forced. | enc_incoming (default 0 = Enabled) | confirmed from APK preference XML |
| FLD-0043 | Settings > Network > Encryption | Security/Privacy / Encryption | Encryption for outgoing connections | List | Enabled (default) / Disabled / Forced. | enc_outgoing (default 0 = Enabled) | confirmed from APK preference XML |
| FLD-0044 | Settings > Network > Encryption | Security/Privacy / Encryption | Encryption level | List | Handshake only / Full stream only / Both (default) / Both (prefer full stream). | enc_level (default 2 = Both) | confirmed from APK preference XML |
| FLD-0045 | Settings > Network > Proxy settings | Network / Proxy | Proxy type | List | (None) default / SOCKS4 / SOCKS5 / HTTP; edited in a dialog preference. | proxy_type (default 0 = None) | confirmed from APK preference XML |
| FLD-0046 | Settings > Network > Proxy settings | Network / Proxy | Proxy host | Text | Host name or IP of the proxy. | proxy_host | confirmed from APK preference XML |
| FLD-0047 | Settings > Network > Proxy settings | Network / Proxy | Proxy port | Number field | Max 5 digits; code default 8080. | proxy_port (code default 8080) | confirmed from APK preference XML |
| FLD-0048 | Settings > Network > Proxy settings | Network / Proxy | Also use proxy for peer connections | Toggle | On: trackers, peers and web seeds go through the proxy; off: trackers only. | proxy_peers_too | confirmed from APK preference XML |
| FLD-0049 | Settings > Network > Proxy settings | Network / Proxy | Proxy authentication | Toggle + text | Requires authentication; Username and Password (masked) fields depend on it. | proxy_requires_auth; proxy_username; proxy_password | confirmed from APK preference XML |
| FLD-0050 | Settings > Network > Proxy settings | Network / Proxy | Apply proxy now or on restart | Dialog | After editing, asks to apply now; otherwise applied when Flud restarts; toast 'Proxy has been applied successfully'. | apply_proxy; apply_proxy_summary; proxy_applied | confirmed from strings |
| FLD-0051 | Settings > Network > IP filtering | Security/Privacy / IP filter | Enable IP filtering | Toggle | Off by default; warns about memory use and load time at startup. | enable_ip_filter (default false) | confirmed from APK preference XML |
| FLD-0052 | Settings > Network > IP filtering | Security/Privacy / IP filter | IP filter file | File picker | Formats .dat, .p2p, .p2b; 'Invalid IP filter file' on others; loading can be aborted (native abortIPFiltering). | ip_filter_path (dependency enable_ip_filter); invalid_filter_file | confirmed from APK preference XML |
| FLD-0053 | Settings > Power management | Network / Network type | WiFi only | Toggle | On by default; torrents run only on Wi-Fi; otherwise on Wi-Fi and mobile. | wifi_only (default true) | confirmed from APK preference XML |
| FLD-0056 | Settings > Power management | Scheduling/Automation / Completion | Shutdown when downloads complete | Toggle | Off by default; app exits when all downloads finish in the background, even with Keep running. | shutdown_dl_complete (default false) | confirmed from APK preference XML |
| FLD-0057 | Settings > Power management | Scheduling/Automation / Service | Keep running in background | Toggle | Off by default; keeps the service alive with all torrents paused (for RSS refresh). | keep_flud_running (default false) | confirmed from APK preference XML |
| FLD-0058 | Settings > Power management | Scheduling/Automation / Power | Keep CPU awake | Toggle | Off by default; holds a wake lock if speed drops with the screen off. | cpu_do_not_sleep (default false) | confirmed from APK preference XML |
| FLD-0054 | First run | Network / Network type | First-run Wi-Fi-only choice | Dialog | On first use asks whether to download over Wi-Fi only (checkbox with description). | wifi_only_preference_dialog; firstTimeWifiOnly | confirmed from strings |
| FLD-0083 | First run | Settings/Profiles/Backup / First run | First-time setup: welcome and consent | Screen | Welcome to Flud, policy disclaimer, two consent checkboxes, Accept and continue. | fragment_first_time_setup_consent; welcome_to_flud; accept_and_continue | confirmed from strings |
| FLD-0084 | First run | Security/Privacy / Permissions | Storage permission screen | Screen | 'Flud needs storage access' with Give permission button. | fragment_first_time_setup_storage_permission; give_permission | confirmed from strings |
| FLD-0055 | Main list pause bar | Network / Network type | Pause on metered Wi-Fi | Automatic | 'Wifi is metered. All torrents have been paused.' | wifi_is_metered | confirmed from strings |
| FLD-0059 | Settings > Power management > Battery settings | Scheduling/Automation / Power | Download/upload only when charging | Toggle | Off by default; pauses all torrents when the charger is unplugged; disables the battery limit. | only_when_charging (default false) | confirmed from APK preference XML |
| FLD-0060 | Settings > Power management > Battery settings | Scheduling/Automation / Power | Enable battery limit | Toggle | Off by default; pauses torrents below the battery limit; ignored while charging. | enable_battery_limit (default false; dependency only_when_charging) | confirmed from APK preference XML |
| FLD-0061 | Settings > Power management > Battery settings | Scheduling/Automation / Power | Battery level limit | Number dialog | Percentage; code default 25, maximum 100. | battery_level_limit (code default 25, max 100) | confirmed from APK preference XML |
| FLD-0062 | Main list | Interface / Main list | Pause-reason bar | Banner | Bar above the list explains why torrents are paused (battery low, not charging, Wi-Fi unavailable, Wi-Fi metered) with a settings shortcut button. | pause_reason_bar; battery_low_paused; not_charging; wifi_unavailable | confirmed from strings |
| FLD-0125 | Main list | Interface / Status | Torrent states | Status set | Allocating, Checking files, Checking resume data, Downloading metadata, Downloading, Seeding, Finished, Queued, Queued for seeding, Paused, Error. | allocating; checking_files; queued_for_seed; paused; error | confirmed from strings |
| FLD-0063 | Settings > Scheduling | Scheduling/Automation / Scheduler | Scheduled start time | Time + enable | Daily start time with Enabled checkbox; torrents resume in their state before the last shutdown. | scheduled_start_time; scheduled_start_time_enabled | confirmed from APK preference XML |
| FLD-0064 | Settings > Scheduling | Scheduling/Automation / Scheduler | Scheduled shutdown time | Time + enable | Daily shutdown time with Enabled checkbox; separate notification channel. | scheduled_shutdown_time; scheduled_shutdown_time_enabled; according_to_scheduler | confirmed from APK preference XML |
| FLD-0065 | Settings > Scheduling | Scheduling/Automation / Scheduler | Run only once | Toggle | Off by default; schedule fires once instead of daily. | schedule_run_only_once (default false) | confirmed from APK preference XML |
| FLD-0066 | Settings > Scheduling | Scheduling/Automation / Scheduler | Turn WiFi on/off with schedule | Toggle | Off by default; switches Wi-Fi on at start and off at shutdown (CHANGE_WIFI_STATE). | turn_on_off_wifi (default false) | confirmed from APK preference XML |
| FLD-0067 | Settings > Scheduling | Scheduling/Automation / Scheduler | Resume all at scheduled start | Toggle | Off by default; resumes every torrent at the scheduled start. | schedule_resume_all_torrents (default false) | confirmed from APK preference XML |
| FLD-0069 | Feeds | Capture / RSS | RSS feed manager | Screen | Feeds screen: add feed (name, link), list with refresh button, link, status, last updated; duplicate link rejected. | FeedsMainActivity; add_feed; link_to_rss_feed; feed_exists; last_updated_on | confirmed from strings |
| FLD-0073 | Feeds | Capture / RSS | Feed actions | Menu | Open feed / Edit feed / Remove old items / Remove feed; Refresh all feeds; feed items show title and hash. | feed_options; refresh_all_feeds; remove_this_feed_sure | confirmed from strings |
| FLD-0070 | Add/Edit feed | Capture / RSS | Auto-download torrents from a feed | Toggle | Per feed: automatically download torrents published in the feed. | auto_download_items; feed_auto_download | confirmed from strings |
| FLD-0071 | Add/Edit feed | Capture / RSS | Regex filter for feed items | Toggle + text | Match regular expression checkbox and pattern; only matching items are auto-downloaded. | match_regex; feed_regex | confirmed from strings |
| FLD-0072 | Add/Edit feed | Capture / RSS | Per-feed storage path | Folder picker | Save folder per auto-downloading feed (feed_auto_d_path). | save_path in add_feed_dialog; feed_auto_d_path | confirmed from strings |
| FLD-0074 | Settings > Feeds | Capture / RSS | Feed refresh interval | Number dialog | Minutes; code default 60, range 5-2880. | feed_refresh_interval (code default 60, 5-2880) | confirmed from APK preference XML |
| FLD-0075 | Settings > Feeds | Capture / RSS | Remove old feed items | Number dialog | Cleanup interval in days; code default 5, maximum 365. | feed_clean_interval (code default 5, max 365) | confirmed from APK preference XML |
| FLD-0076 | Settings > About | Settings/Profiles/Backup / About | About Flud | Dialog | Version, developer text, translation credits, follow-us links. | about | confirmed from APK preference XML |
| FLD-0077 | Settings > About | Appearance / Language | Help in translation | Link | Opens the crowd-translation site (Remote Config key translation_crowdsource_link, default OneSky). | translation_help | confirmed from APK preference XML |
| FLD-0078 | Settings > About | Monetisation / Paid version | Get ad-free version | Link | Opens Play page of com.delphicoder.flud.paid ('Get rid of ads'). | get_ad_free_version | confirmed from APK preference XML |
| FLD-0079 | Settings > About | Settings/Profiles/Backup / About | Legal and licences | Dialog | Flud licence text, libtorrent licence and OpenSSL licence (assets lic/). | legal; libtorrent_lic; openssl_lic | confirmed from APK preference XML |
| FLD-0080 | Settings > About | Security/Privacy / Privacy | Privacy policy | Link | iubenda privacy policy page. | privacy_policy | confirmed from APK preference XML |
| FLD-0081 | Settings > About > Privacy settings | Security/Privacy / Consent | Usage statistics and crash reports consent | Toggle | On by default; controls Firebase Analytics / Crashlytics collection. | allow_usage_statistics (default true) | confirmed from APK preference XML |
| FLD-0082 | Settings > About > Privacy settings | Security/Privacy / Consent | Personalised ads consent | Toggle | On by default; asks whether data may be used for relevant ads. | allow_personalized_ads (default true) | confirmed from APK preference XML |
| FLD-0085 | Main | Interface / Main list | List tabs All / Queued / Finished | Tabs | Main list split into three tabs with empty-state hints. | main_navigation_menu: navigation_all, navigation_queued, navigation_finished | confirmed from strings |
| FLD-0086 | Main | Torrent / Add | Add torrent from file | FAB + file chooser | Floating + button opens a .torrent chooser ('Select a .torrent file to add'). | fab; select_torrent_file; add_torrent | confirmed from strings |
| FLD-0095 | Main | Monetisation / Rating | Rate this app prompt | Dialog | After significant events: Rate Now / Remind me later / No, thanks. | rate_this_app_message; rate_this_app_yes; rate_this_app_cancel | confirmed from strings |
| FLD-0096 | Main | Interface / Main list | Multi-select | Selection mode | Checkbox rows, Select all / Select none, 'N torrents selected'; batch pause/resume/recheck/remove (native ...CheckedTorrents). | multi_check_row; select_all; select_none; n_torrents_selected | confirmed from strings |
| FLD-0097 | Main | Interface / Main list | Row pause/resume toggle | Button | Each row has a toggle button to pause or resume that torrent. | activity_main_list_row: toggleButton1 | confirmed from strings |
| FLD-0134 | Main | Monetisation / Ads | Banner ad | Ad view | AdMob banner view in main layout (flud_adview); app id ca-app-pub-8308447967239879. | flud_adview; com.google.android.gms.ads.APPLICATION_ID | confirmed from manifest |
| FLD-0087 | Main menu | Torrent / Add | Add magnet or HTTP link | Dialog | 'Paste a magnet or HTTP link here'; validates magnet (invalid, no info hash, no name). | add_magnet_uri; paste_magnet_uri; invalid_magnet_uri; magnet_sha1_nonexistent | confirmed from strings |
| FLD-0089 | Main menu | Interface / Main list | Sort by | Dialog | Sort dialog with icons; field and direction saved (sortTorrentListBy, sortTorrentListDirection). | sort_by; sort_by_layout | confirmed from strings |
| FLD-0090 | Main menu | Queue / Session | Pause all / Resume all | Menu | Global pause and resume of all torrents. | pause_all; resume_all | confirmed from strings |
| FLD-0091 | Main menu | Queue / Order | Modify queue | Screen | Queued list with up/down buttons per torrent (queue_up_button, queue_down_button). | modify_queue; queue_modifying_row | confirmed from strings |
| FLD-0092 | Main menu | Capture / Search | Torrent search | Screen | Search torrent with recent-query suggestions (clear history), site selector, results list; magnet/link opens add flow; can hand off to web search '<query> torrent'. | TorrentSearchActivity; search_torrent; clear_search_history; def_search_provider; flud_google_search | inferred from code strings |
| FLD-0093 | Main menu | Statistics/Logs / Session | Session status | Screen | Total transfer speeds, incoming-connection state, number of torrents, data transferred this session and all time. | SessionStatusActivity; session_status; transferred_this_session; all_time_transferred | confirmed from strings |
| FLD-0094 | Main menu | Interface / Main menu | Shutdown | Menu | Stops the service and exits ('Flud was shutdown'). | shutdown; flud_was_shutdown | confirmed from strings |
| FLD-0098 | Torrent detail | Torrent / Item actions | Pause / resume torrent | Menu | Per-torrent pause/resume in the detail toolbar. | pause; resume; pause_resume_button_tablet | confirmed from strings |
| FLD-0099 | Torrent detail | Torrent / Item actions | Force recheck | Menu | Confirmation ('Force recheck this torrent?'), warns partially downloaded pieces are lost; also for selected torrents. | force_recheck; force_recheck_this; partial_piece_loss | confirmed from strings |
| FLD-0100 | Torrent detail | Torrent / Item actions | Force reannounce | Menu | Re-announce to trackers now. | force_reannounce | confirmed from strings |
| FLD-0101 | Torrent detail | Torrent / Item actions | Share magnet link | Menu | Shares the torrent's magnet URI as text (SEND text/plain); also copy to clipboard. | share_magnet_uri; copied_to_clipboard | confirmed from strings |
| FLD-0102 | Torrent detail | Torrent / Item actions | Save torrent file | Menu | Saves the .torrent to a chosen folder; blocked until metadata is downloaded. | save_torrent_file; save_torrent_to_folder; metadata_not_downloaded | confirmed from strings |
| FLD-0103 | Torrent detail | Torrent / Item actions | Remove torrent with optional data deletion | Dialog | 'Remove this torrent?' with checkbox 'Delete downloaded data too?'; cannot be undone. | remove_torrent; delete_data; torrents_will_begone | confirmed from strings |
| FLD-0110 | Torrent detail | Statistics/Logs / Details | Details tab | Tab | Name, save path, size (done/total), speed limits, date added, date finished, hash, comment, creation date, created with. | fragment_torrent_details | confirmed from strings |
| FLD-0111 | Torrent detail | Statistics/Logs / Details | Status tab | Tab | State, progress, download/upload rate, downloaded, peers/seeds, share ratio, active time, seeding time, pieces, ETA, availability. | fragment_torrent_status; share_ratio; seeding_time; availability; eta | confirmed from strings |
| FLD-0112 | Torrent detail | Torrent / Files | Files tab with priorities | Tab | Tree with folders, per-file progress and checkbox; priority Don't download / Normal / High / Max (mixed shown for folders); Apply / Reset; Select all / none. | fragment_file_status; priorities; mixed_prio; apply; reset | confirmed from strings |
| FLD-0114 | Torrent detail | Statistics/Logs / Details | Peers tab | Tab | Peer IP, client name, status line. | peer_list_row: peer_ip, peer_client, peer_status | confirmed from strings |
| FLD-0115 | Torrent detail | Statistics/Logs / Details | Trackers tab | Tab | Tracker URL, status, next announce; DHT and LSD shown as pseudo-trackers. | tracker_list_row: tracker_url, tracker_status, tracker_announce_in; **DHT**; **LSD** | confirmed from strings |
| FLD-0116 | Torrent detail | Statistics/Logs / Details | Pieces tab | Tab | Piece count and size plus piece map. | fragment_pieces; piece_map; piece_size | confirmed from strings |
| FLD-0104 | Torrent detail > Torrent settings | Torrent / Per-torrent | Per-torrent speed limits | Dialog | Torrent settings > Maximum download speed / Maximum upload speed per torrent. | torrent_settings_array; speed_limits | confirmed from strings |
| FLD-0105 | Torrent detail > Torrent settings | Torrent / Trackers | Edit trackers per torrent | Dialog | Torrent settings > Edit trackers: list with remove buttons and 'Add trackers (one per line)'. | edit_trackers; add_trackers_one_per_line; edit_trackers_layout | confirmed from strings |
| FLD-0106 | Torrent detail > Details | Torrent / Per-torrent | Rename torrent | Dialog | Edit torrent name on the add screen and in Details (native setBigTorrentName). | edit_torrent_name; editNameButton | confirmed from strings |
| FLD-0107 | Torrent detail > Details | Files/Storage / Per-torrent | Move storage | Folder picker + progress | Change save path of an existing torrent; progress 'Moving files...', success or failure message. | move_storage; please_moving_storage; move_success; move_failed | confirmed from strings |
| FLD-0108 | Torrent detail > Details | Torrent / Per-torrent | Per-torrent sequential download | Checkbox | In Details; also on the add screen. | enable_sequential_download; sequential_download_checkbox | confirmed from strings |
| FLD-0109 | Torrent detail > Details | Torrent / Per-torrent | Per-torrent first and last pieces first | Checkbox | In Details; also on the add screen. | first_and_last_pieces_first_checkbox | confirmed from strings |
| FLD-0113 | Torrent detail > Files | Files/Storage / Files | Open downloaded file | Action | Tap a finished file to open it through FileProvider; messages if no app or not yet downloaded. | no_app_can_open; file_not_created; com.delphicoder.flud.fileprovider | confirmed from strings |
| FLD-0117 | Main (tablet) | Interface / Layout | Tablet two-pane layout | Layout | Wide layouts (w900dp, w1200dp, sw600dp) show list and details side by side with action buttons. | layout-w900dp, layout-w1200dp, action_buttons_tablet | confirmed from strings |
| FLD-0119 | Add torrent > Files | Torrent / Add | File selection when adding | List | Select files to download with size; for magnets the list fills after metadata arrives. | select_files_to_dl; downloading_metadata | confirmed from strings |
| FLD-0122 | Various | Statistics/Logs / Errors | Torrent error messages | Toasts | Invalid torrent file, invalid URL, torrent file not found, I/O save error, external storage inaccessible, folder not writable. | torrent_invalid; invalid_url; torrent_not_found; torrent_file_save_error; extern_inaccess; dir_unwritable | confirmed from strings |
| FLD-0123 | Engine | Engine / Library | libtorrent 1.1.13 engine | Native library | libclient.so: peer fingerprint -LT11D0-, version string 1.1.13.0, OpenSSL 1.1.1d; this APK copy carries only lib/x86_64 (Play-derived split). | lib/x86_64/libclient.so; -LT11D0-; 1.1.13.0 | inferred from code strings |
| FLD-0124 | Engine | Engine / Resume | Fast resume data | Engine | Per-torrent .fastresume files, saveAllResumeData on exit, 'Checking resume data' state. | saveAllResumeData; .fastresume; checking_resume_data | inferred from code strings |
| FLD-0129 | Notification | Notifications/Widgets / Actions | Pause all / Resume all / Shutdown from notification | Broadcasts | ServiceReceiver (not exported) handles PAUSE_ALL_TORRENTS, RESUME_ALL_TORRENTS, SHUTDOWN. | receivers.ServiceReceiver: com.delphicoder.flud.PAUSE_ALL_TORRENTS, RESUME_ALL_TORRENTS, SHUTDOWN | confirmed from manifest |
| FLD-0131 | Notification | Notifications/Widgets / Completion | Notification opens torrent detail | Deep link | Internal URI flud://com.delphicoder.flud/detail?hash=... opens the finished torrent. | flud://com.delphicoder.flud/detail?hash= | inferred from code strings |
| FLD-0132 | Manifest | Security/Privacy / Permissions | Requested permissions | Manifest | INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_STATE, READ/WRITE_EXTERNAL_STORAGE, WAKE_LOCK, FOREGROUND_SERVICE, RECEIVE_BOOT_COMPLETED, DOWNLOAD_WITHOUT_NOTIFICATION, c2dm RECEIVE, install-referrer. | uses-permission x12 | confirmed from manifest |
| FLD-0136 | Manifest | Monetisation / Ads | Ad mediation SDKs | SDK | Google Mobile Ads plus AppLovin (MAX debugger) and Unity Ads activities. | com.applovin.*; com.unity3d.services.ads.*; com.google.android.gms.ads.* | confirmed from manifest |
| FLD-0137 | Manifest | Statistics/Logs / Telemetry | Firebase Analytics, Crashlytics (NDK) and Remote Config | SDK | Collection disabled by default in manifest and switched by consent; Crashlytics NDK enabled; Firebase IID receiver. | firebase_analytics_collection_enabled=false; firebase_crashlytics_collection_enabled=false; firebase_crashlytics_ndk_enabled=true | confirmed from manifest |
| FLD-0135 | Remote | Monetisation / Ads | Interstitial ads via Remote Config | Remote config | Defaults show_interstitials=false, interstitial_probability=0.7, interstitial_display_gap=120 s. | firebase_remote_config_defaults.xml | confirmed from strings |

### 3.3 Menus, tabs and dialogs

- Only two menu XML files exist: `main_navigation_menu` (All, Queued, Finished) and an empty `big_torrent_menu`. Every toolbar menu is built in code: main menu items are MENU_ADD_MAGNET, MENU_SEARCH, MENU_SORT_BY, MENU_PAUSE_ALL, MENU_RESUME_ALL, MENU_MODIFY_QUEUE, MENU_FEEDS, MENU_SESSION_STATUS, MENU_SETTINGS, MENU_RATE_THIS_APP and MENU_SHUTDOWN; torrent menu items are MENU_PAUSE_RESUME, MENU_FORCE_RECHECK, MENU_FORCE_REANNOUNCE, MENU_SHARE_MAGNET, MENU_SAVE_TORRENT, MENU_REMOVE and MENU_TORRENT_SETTINGS.
- Tablet action bar (`action_buttons_tablet`): pause/resume, force recheck, force reannounce, share magnet link, save torrent file, remove, torrent settings.
- Torrent detail tabs: Details, Status, Files, Peers, Trackers, Pieces. Add-torrent tabs: Info, Files.
- Dialogs: add/edit feed (name, link, auto-download, storage path, regex), move storage progress, sort-by list, modify queue (up/down), scheduler time picker with Enabled, Wi-Fi-only first-run, proxy dialog preference, delete-data checkbox, app-folder warning, document-tree SD selection, folder chooser with new folder, edit trackers (list, remove, add one per line).
- Not present in Flud Free 1.8.3.1: create torrent, labels/categories, seeding ratio or time limits, web/remote interface, widgets, Quick Settings tiles, launcher shortcuts, IPv6 or interface binding settings, anonymous mode, per-torrent connection limits.

### 3.4 Strings

- 479 strings: 393 app strings and 86 library strings (27 `abc_`, 18 `common_` Google Play services, plus Firebase, AppLovin and Material). All app strings were read; every user-facing feature they imply is in the table above.
- Status and error texts: Allocating, Checking files, Checking resume data, Downloading metadata, Downloading, Seeding, Finished, Queued, Queued for seeding, Paused, Error. Errors: invalid magnet, missing info hash, invalid torrent, invalid URL, not a torrent URL, download timed out, error creating folder, folder not writable, external storage inaccessible, port error, move failed, torrent file save I/O error, metadata not downloaded, invalid IP filter file.
- Help texts: magnet links carry no metadata (select files later); IP filtering memory warning; PEX applies after restart; random-port range; keep-running reason (RSS); Keep CPU awake reason; battery-limit rule (ignored while charging).
- Hidden strings with no preference: "Default search engine", "Search settings", "Notification lights", "Select color", "System default".
- Paid/ads texts: "Get ad-free version", "Get rid of ads", personalised-ads consent. No string names a Pro-only feature.

### 3.5 Engine and code details

- libtorrent 1.1.13.0, peer fingerprint `-LT11D0-`, OpenSSL 1.1.1d. DHT bootstrap list in the library: dht.libtorrent.org:25401, router.bittorrent.com:6881, router.utorrent.com:6881, dht.transmissionbt.com:6881, dht.aelitis.com:6881.
- Encryption: separate incoming and outgoing policy (enabled/disabled/forced) and level (plaintext handshake, RC4 full stream, both, prefer RC4), matching libtorrent pe_settings in_enc_policy, out_enc_policy and allowed_enc_level.
- Proxy: none/SOCKS4/SOCKS5/HTTP with optional authentication; the scope switch covers trackers only, or trackers plus peers and web seeds. Port default in code: 8080.
- IP filter formats: .dat, .p2p, .p2b (native processFilterFile, abortIPFiltering).
- Defaults: port 55623 (random 49152-65535 when on), connections 200, active 3/3/5.
- Intents: VIEW magnet and .torrent (file, content, http, https), SEARCH (TorrentSearchActivity), SEND text/plain (share magnet). Internal broadcasts: com.delphicoder.flud.PAUSE_ALL_TORRENTS, RESUME_ALL_TORRENTS, SHUTDOWN, START_SERVICE_ACTION, SHUTDOWN_SERVICE_ACTION, LOCAL_APPLY_THEME_ACTION. Outgoing completion broadcasts ACTION_TORRENT_COMPLETE and ACTION_FILE_COMPLETE carry EXTRA_TORRENT_HASH, EXTRA_TORRENT_NAME, EXTRA_FILE_PATH and EXTRA_FILE_SIZE.
- Database (Room `torrents_db`): t_torrents (sha1, firstAndLastPiecesFirst...), t_feeds (feed_link, feed_regex, feed_auto_download, feed_auto_d_path, last_updated), and t_feed_entries. The RSS parser is ROME. Feeds were migrated from libtorrent's RSS (`migratedFromLibtorrent`).
- Search: TorrentSearchActivity with a site selector ("Selected site code") and recent-query suggestions. The empty-result path launches WEB_SEARCH with "<query> torrent". The result source (sites list) is not visible in static strings.

### 3.6 Manifest

- Permissions (12): INTERNET, WRITE/READ_EXTERNAL_STORAGE, ACCESS_NETWORK_STATE, WAKE_LOCK, FOREGROUND_SERVICE, DOWNLOAD_WITHOUT_NOTIFICATION, RECEIVE_BOOT_COMPLETED, ACCESS_WIFI_STATE, CHANGE_WIFI_STATE, finsky BIND_GET_INSTALL_REFERRER_SERVICE, c2dm RECEIVE.
- Application: allowBackup=false, requestLegacyExternalStorage=true, network security config allows cleartext, supportsRtl=true.
- Activities: MainActivity (launcher plus all handlers), AddTorrentActivity, MainPreferenceActivity, ActivityTorrentStatus, FeedsMainActivity, FeedStatusActivity, SessionStatusActivity, TorrentSearchActivity (searchable), FirstTimeSetupActivity, plus the ad SDK activities.
- Service: TorrentDownloaderService, with no foregroundServiceType (targetSdk 29). Receivers: AlarmReceiver (scheduler), BootReceiver (enabled=false, turned on by code), ServiceReceiver (notification actions). Providers: TorrentSearchRecentSuggestionsProvider, FileProvider, Crashlytics, Firebase and MobileAds init.
- Not present: widgets, Quick Settings tiles, launcher shortcuts, direct-share targets, accessibility services, exported automation intents.

## 4. tTorrent Lite 1.8.3

### 4.1 Preference XML census and variants

| File | Categories | Entries | Types | Difference from default |
|---|---|---|---|---|
| xml/preferences.xml | 4 | 49 | Switch 23, Preference 12, SeekBar 2, LimitNumberPicker 2, EditFloat 1, TimeInterval 1, TimeRange 1, EditText 2, EditInteger 1, Password 1, LongList 2, LimitSeekBar 1; 10 sub-screens | - |
| xml/preferences_interface.xml | 1 | 6 | List 1, Switch 5 | - |
| xml-v26/preferences_interface.xml | 1 | 5 | List 1, Switch 4 | No "Status notification" (ONGOING_NOTIFICATIONS_ENABLED); Expanded status loses its dependency |
| xml/preferences_network_settings.xml | 6 | 24 | IntList 3, SSIDList 1, SeekBar 2, EditInteger 2, Switch 12, EditText 3, Password 1 | - |
| xml-v29/preferences_network_settings.xml | 6 | 23 | same without SSIDList | SSID_WHITELIST removed; values-v29 network_usage_values = 0,1,2 (SSID option gone) |
| xml-v30/preferences_network_settings.xml | 6 | 22 | same without SSIDList and IP filter file | IP_FILTER_FILE removed; IP_FILTER_AUTO_DOWNLOAD enabled=false, default true |

Arrays resolved: preference_network_usage (Wifi only, Wifi and WiMAX only, Any available connection, Wifi with specific SSID(s)), encryption_modes (Disabled, Enabled, Forced), preference_proxy_types (SOCKS4, SOCKS5, SOCKS5 with authentication, HTTP, HTTP with authentication; values 1-5), preference_themes (Dark, Light, Set by Battery Saver), rss_keep_times (Forever, 2 days, 1 week, 1 month = 999999/2/7/31 days), rss_update_intervals (15 min to once a day, in ms), and battery_level_limits (5%-90%). Remote Config defaults: perf_enable=false; automatic_ip_filter_url=https://github.com/Naunter/BT_BlockLists/raw/master/bt_blocklists.gz.

### 4.2 Inventory (137 rows: Torrent 25, Files/Storage 13, Network 12, Engine 10, Interface 10, Scheduling/Automation 9, Security/Privacy 8, Capture 8, Platform integration 8, Settings/Profiles/Backup 7, Statistics/Logs 7, Monetisation 6, Queue 5, Notifications/Widgets 5, Appearance 4)

| ID | Screen | Category | Item (English title) | Type | Options / default / limits | Preference key or resource name | Confidence |
|---|---|---|---|---|---|---|---|
| TTL-0001 | Settings | Settings/Profiles/Backup / Settings home | Settings home with ten screens | Preference screen | Directories, Limits, Scheduling, Network settings, Search, Interface, Web interface, RSS settings, Power management, About. | preferences.xml (directories_screen, limits, scheduling, search, web_interface, rss_settings, power_management, about) | confirmed from APK preference XML |
| TTL-0002 | Settings > Directories | Files/Storage / Directories | Set save directory | Folder picker | Default save folder chosen through SAF on Android 11+ (scoped storage); recent save paths remembered. | DEFAULT_SAVE_URI; RECENT_SAVE_PATHS | confirmed from APK preference XML |
| TTL-0003 | Settings > Directories | Files/Storage / Directories | Run media scanner | Toggle | On by default; scans finished torrents so they appear in the gallery. | RUN_MEDIA_SCANNER_ENABLED (default true) | confirmed from APK preference XML |
| TTL-0004 | Settings > Directories | Files/Storage / Directories | External storage access | Picker | Grant write access to an SD card by selecting its root folder (Android 5.0+); SimpleStorage helper. | EXTERNAL_FILESYSTEMS; dialog_select_root_folder_only_message | confirmed from APK preference XML |
| TTL-0005 | Settings > Directories | Files/Storage / Directories | Move completed torrents | Toggle | Off by default; applies only to torrents saved in the default directory. | MOVE_COMPLETED_TORRENTS (default false) | confirmed from APK preference XML |
| TTL-0006 | Settings > Directories | Files/Storage / Directories | Set completed directory | Folder picker | Default /sdcard/torrent/ready; depends on Move completed torrents. | COMPLETED_URI (default /sdcard/torrent/ready) | confirmed from APK preference XML |
| TTL-0007 | Settings > Directories | Files/Storage / Directories | Watch incoming directory | Toggle | Off by default; observes a folder for new .torrent files (e.g. uploaded by FTP). | WATCH_INCOMING_PATH_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0008 | Settings > Directories | Files/Storage / Directories | Set incoming directory | Folder picker | Default /sdcard/torrent/incoming. | INCOMING_URI (default /sdcard/torrent/incoming) | confirmed from APK preference XML |
| TTL-0009 | Settings > Limits | Queue / Torrent settings | Max. active downloads | Seek bar | 0-32, default 3. | MAX_ACTIVE_DOWNLOADS (default 3, max 32) | confirmed from APK preference XML |
| TTL-0010 | Settings > Limits | Queue / Torrent settings | Max. active seeds | Seek bar | 0-32, default 5. | MAX_ACTIVE_SEEDS (default 5, max 32) | confirmed from APK preference XML |
| TTL-0011 | Settings > Limits | Queue / Torrent settings | Start added torrents | Toggle | On by default; torrents start right after adding (preset of 'Start when added'). | START_ADDED_TORRENTS (default true) | confirmed from APK preference XML |
| TTL-0012 | Settings > Limits | Torrent / Download control | Sequential download by default | Toggle | Off by default; preset for the add dialogs. | SEQUENTIAL_DOWNLOAD_BY_DEFAULT (default false) | confirmed from APK preference XML |
| TTL-0013 | Settings > Limits | Queue / Torrent settings | Don't count slow torrents | Toggle | On by default; torrents without payload transfer do not count against active limits. | DONT_COUNT_SLOW_TORRENTS (default true) | confirmed from APK preference XML |
| TTL-0014 | Settings > Limits > Speed limits | Torrent / Speed | Download limit | Number picker | Global limit in kB/s, 0 = No limit; warns not to set below 5% of desired upload. | DOWNLOAD_RATE_LIMIT (default 0) | confirmed from APK preference XML |
| TTL-0015 | Settings > Limits > Speed limits | Torrent / Speed | Upload limit | Number picker | Global limit in kB/s, 0 = No limit; warns not to set below 5% of desired download. | UPLOAD_RATE_LIMIT (default 0) | confirmed from APK preference XML |
| TTL-0016 | Settings > Limits > Seeding limits | Torrent / Seeding | Enable share ratio limit | Toggle | Off by default; stop seeding at a ratio. | SHARE_RATIO_LIMIT_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0017 | Settings > Limits > Seeding limits | Torrent / Seeding | Share ratio value | Decimal field | Uploaded / downloaded; default 1.0; digits and dot only. | SHARE_RATIO_LIMIT (default 1.0) | confirmed from APK preference XML |
| TTL-0018 | Settings > Limits > Seeding limits | Torrent / Seeding | Enable seeding time limit | Toggle | Off by default; stop seeding after a time. | SEEDING_TIME_LIMIT_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0019 | Settings > Limits > Seeding limits | Torrent / Seeding | Seeding time limit | Hours/minutes picker | Default 7200 s (2 h). | SEEDING_TIME_LIMIT (default 7200) | confirmed from APK preference XML |
| TTL-0020 | Settings > Limits > Seeding limits | Torrent / Seeding | Automatically remove torrents after seeding | Toggle | Off by default; removes torrents once seeding limits are reached. | AUTO_REMOVE_TORRENTS_AFTER_SEEDING_COMPLETED (default false) | confirmed from APK preference XML |
| TTL-0021 | Settings > Scheduling | Scheduling/Automation / Scheduler | Enable time range | Toggle | Off by default; distribute torrents only inside the time range while the app runs. | SCHEDULING_TIME_RANGE_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0022 | Settings > Scheduling | Scheduling/Automation / Scheduler | Time range From / To | Time-range picker | Two time pickers in tabs; default 22:00-06:00 (79200-21600 s). | SCHEDULING_TIME_RANGE (default 79200-21600) | confirmed from APK preference XML |
| TTL-0023 | Settings > Network settings > Limits | Network / Network type | Network usage | List | Wifi only (default) / Wifi and WiMAX only / Any available connection / Wifi with specific SSID(s); the SSID option is dropped from Android 10 (values-v29 array). | NETWORK_USAGE (default 0) | confirmed from APK preference XML |
| TTL-0024 | Settings > Network settings > Limits | Network / Network type | Wi-Fi SSID whitelist | Multi-select list | Only in the default XML (pre-Android 10); needs coarse location from Android 8.1 to read the SSID. | SSID_WHITELIST (default empty); permission_coarse_location | confirmed from APK preference XML |
| TTL-0025 | Settings > Network settings > Limits | Engine / Connections | Max. open connections | Seek bar | 2-256, default 64 (outgoing connections). | MAX_CONNECTIONS_LIMIT (default 64, 2-256) | confirmed from APK preference XML |
| TTL-0026 | Settings > Network settings > Limits | Engine / Connections | Max. incoming connections (upload slots) | Seek bar | 0-64, default 4; wired to session set_max_uploads. | MAX_UPLOADS_LIMIT (default 4, 0-64) | confirmed from APK preference XML |
| TTL-0027 | Settings > Network settings > Listening port | Network / Port | Listening port | Number field | 1024-65535, default 6890. | START_PORT (default 6890) | confirmed from APK preference XML |
| TTL-0028 | Settings > Network settings > Listening port | Network / Port | Random port | Toggle | Off by default. | USE_RANDOM_PORT (default false) | confirmed from APK preference XML |
| TTL-0029 | Settings > Network settings > Privacy | Security/Privacy / Encryption | Encryption | List | Disabled / Enabled (default) / Forced. | ENCRYPTION_MODE (default 1 = Enabled) | confirmed from APK preference XML |
| TTL-0030 | Settings > Network settings > Protocols | Engine / Peer discovery | DHT | Toggle | On by default; a few bytes/s of traffic even with no torrents. | DHT_ENABLED (default true) | confirmed from APK preference XML |
| TTL-0031 | Settings > Network settings > Protocols | Engine / Transport | uTP | Toggle | Off by default. | UTP_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0032 | Settings > Network settings > Protocols | Engine / Peer discovery | PeX | Toggle | On by default; restart needed. | PEX_ENABLED (default true) | confirmed from APK preference XML |
| TTL-0033 | Settings > Network settings > Protocols | Engine / Peer discovery | Local Peer Discovery | Toggle | Off by default. | LPD_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0034 | Settings > Network settings > Protocols | Engine / Port mapping | UPnP | Toggle | On by default. | UPNP_ENABLED (default true) | confirmed from APK preference XML |
| TTL-0035 | Settings > Network settings > Protocols | Engine / Port mapping | NAT-PMP | Toggle | On by default. | NATPNP_ENABLED (default true) | confirmed from APK preference XML |
| TTL-0036 | Settings > Network settings > Proxy settings | Network / Proxy | Use proxy | Toggle | Off by default; opens a Proxy settings sub-screen. | PROXY_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0037 | Settings > Network settings > Proxy settings | Network / Proxy | Proxy hostname | Text | Host name or IP. | PROXY_HOSTNAME | confirmed from APK preference XML |
| TTL-0038 | Settings > Network settings > Proxy settings | Network / Proxy | Proxy port | Number field | 0-65535, default 1080. | PROXY_PORT (default 1080) | confirmed from APK preference XML |
| TTL-0039 | Settings > Network settings > Proxy settings | Network / Proxy | Proxy peer connections | Toggle | Off by default; forces peer traffic through the proxy. | PROXY_PEER_CONNECTIONS (default false) | confirmed from APK preference XML |
| TTL-0040 | Settings > Network settings > Proxy settings | Network / Proxy | Proxy tracker connections | Toggle | On by default; trackers and DHT over proxy; UDP trackers fail if the proxy lacks UDP; restart needed. | PROXY_TRACKER_CONNECTIONS (default true) | confirmed from APK preference XML |
| TTL-0041 | Settings > Network settings > Proxy settings | Network / Proxy | Proxy type | List | SOCKS4 / SOCKS5 / SOCKS5 with authentication / HTTP (default) / HTTP with authentication. | PROXY_TYPE (default 4 = HTTP) | confirmed from APK preference XML |
| TTL-0042 | Settings > Network settings > Proxy settings | Network / Proxy | Proxy username and password | Text + password | Credentials used by the authenticated proxy types. | PROXY_USERNAME; PROXY_PASSWORD | confirmed from APK preference XML |
| TTL-0043 | Settings > Network settings > IP Filter | Security/Privacy / IP filter | Enable IP filtering | Toggle | Off by default; warns about memory and startup time; session state 'Loading ipfilter'. | IP_FILTER_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0044 | Settings > Network settings > IP Filter | Security/Privacy / IP filter | Automatic IP filter updates | Toggle | Default false (xml, xml-v29); on Android 11+ (xml-v30) forced on and disabled. URL from Remote Config automatic_ip_filter_url (Naunter BT_BlockLists .gz); ETag check. | IP_FILTER_AUTO_DOWNLOAD; IP_FILTER_FILE_ETAG; automatic_ip_filter_url | confirmed from APK preference XML |
| TTL-0045 | Settings > Network settings > IP Filter | Security/Privacy / IP filter | IP filter file | Text path | Default /sdcard/torrent/nipfilter.dat.gz; formats .p2p, .p2p.gz, .dat, .dat.gz; restart to load; removed in xml-v30. | IP_FILTER_FILE (default /sdcard/torrent/nipfilter.dat.gz) | confirmed from APK preference XML |
| TTL-0046 | Settings > Search | Capture / Search | Search URL | Text | URL opened in the browser for searches; Search menu hidden while empty (default empty since 1.7.3). | SEARCH_URL (default empty) | confirmed from APK preference XML |
| TTL-0047 | Settings > Search | Capture / Search | Use custom search app | Toggle + app picker | Off by default; sends the query to a chosen app instead of the browser. | USE_CUSTOM_SEARCH_APP (default false); activity_app_picker | confirmed from APK preference XML |
| TTL-0048 | Settings > Interface | Appearance / Theme | Theme | List | Dark / Light (default) / Set by Battery Saver. | THEME (default LIGHT) | confirmed from APK preference XML |
| TTL-0049 | Settings > Interface | Interface / Main list | Display download speed first | Toggle | Off by default; reverses the order of speed values in rows. | DISPLAY_DOWNLOAD_SPEED_FIRST (default false) | confirmed from APK preference XML |
| TTL-0050 | Settings > Interface | Appearance / Language | Force English | Toggle | Off by default; ignore system locale; restart needed. | FORCE_ENGLISH (default false) | confirmed from APK preference XML |
| TTL-0051 | Settings > Interface > Notifications | Notifications/Widgets / Status | Status notification | Toggle | On by default; only in the pre-Android 8 XML (xml-v26 drops it; channel used instead). | ONGOING_NOTIFICATIONS_ENABLED (default true; absent in xml-v26) | confirmed from APK preference XML |
| TTL-0052 | Settings > Interface > Notifications | Notifications/Widgets / Status | Expanded status notification | Toggle | On by default; expanded layout of the status notification. | ONGOING_NOTIFICATIONS_EXPANDED_ENABLED (default true) | confirmed from APK preference XML |
| TTL-0053 | Settings > Interface > Notifications | Notifications/Widgets / Completion | Finished notifications | Toggle | Off by default; notification when a download completes. | NOTIFICATIONS_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0054 | Settings > Web interface | Platform integration / Remote control | Web interface | Toggle | Off by default; NanoHTTPD server listing torrents with Add link and Add torrent file forms. | WEB_SERVER_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0055 | Settings > Web interface | Platform integration / Remote control | Web interface port | Number field | 1024-65535, default 1080; summary shows 'Available at' address. | WEB_SERVER_PORT (default 1080) | confirmed from APK preference XML |
| TTL-0056 | Settings > Web interface | Platform integration / Remote control | UPnP for web interface port | Toggle | Off by default; maps the web UI port on the router. | WEB_SERVER_UPNP_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0057 | Settings > Web interface | Platform integration / Remote control | Transdroid support | Info link | Recommends Transdroid with server type tTorrent; web server answers JSON with qBittorrent-style fields (dlspeed, upspeed, num_seeds, pausedDL). | preference_web_interface_transdroid_support_title | confirmed from APK preference XML |
| TTL-0058 | Settings > Web interface > Security | Security/Privacy / Remote control | Web interface SSL | Toggle | Off by default; https. | WEB_SERVER_SSL_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0059 | Settings > Web interface > Security | Security/Privacy / Remote control | Web interface authentication | Toggle + text | Off by default; HTTP Basic auth (realm 'tTorrent Web Interface') with username and password. | WEB_SERVER_AUTHENTICATION_ENABLED; WEB_SERVER_USERNAME; WEB_SERVER_PASSWORD | confirmed from APK preference XML |
| TTL-0060 | Settings > RSS settings | Capture / RSS | Keep RSS items | List | Forever / 2 days / 1 week / 1 month (default). | RSS_KEEP_TIME (default 31) | confirmed from APK preference XML |
| TTL-0061 | Settings > RSS settings | Capture / RSS | Periodic RSS refresh | Toggle | Off by default; background refresh through a JobService (FetcherService) with boot re-registration. | RSS_REFRESH_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0062 | Settings > RSS settings | Capture / RSS | RSS refresh interval | List | Every 15 min / 30 min / 1 h (default) / 3 h / 6 h / twice a day / once a day. | RSS_REFRESH_INTERVAL (default 3600000 ms) | confirmed from APK preference XML |
| TTL-0063 | Feeds | Capture / RSS | RSS feed list | Screen | Add feed, Refresh all, per-feed refresh/edit/remove/mark all as downloaded; shows updated time and downloaded/total. | rss_feed_list_menu; rss_feed_list_context_menu | confirmed from strings |
| TTL-0064 | Feeds > Edit | Capture / RSS | Feed editor | Screen | Feed title (optional), feed link, labels, auto-download toggle, keyword filter (comma list) or regular expression. | activity_edit_feed; dialog_edit_feed_filter; dialog_edit_feed_use_regex_checkbox | confirmed from strings |
| TTL-0065 | Feeds > Items | Capture / RSS | Feed items list | Screen | Per item: Download, Details, Mark as downloaded; refresh. | rss_item_list_context_menu | confirmed from strings |
| TTL-0066 | Feeds menu | Settings/Profiles/Backup / RSS | Export / import feeds | Menu | Export feeds to ttorrent_feeds.json and import them back. | menu_export_feeds; menu_import_feeds; toast_feeds_exported; ttorrent_feeds.json | confirmed from strings |
| TTL-0067 | Settings > Power management | Interface / Screen | Keep screen on | Toggle | Off by default; while the status list is visible. | KEEP_SCREEN_ON (default false) | confirmed from APK preference XML |
| TTL-0068 | Settings > Power management | Scheduling/Automation / Startup | Start at boot | Toggle | Off by default; starts in the background at boot if torrents exist. | START_AT_BOOT (default false) | confirmed from APK preference XML |
| TTL-0069 | Settings > Power management | Scheduling/Automation / Startup | Force start at boot | Toggle | Off by default; start at boot even with no torrents (e.g. for web UI or RSS). | FORCE_START_AT_BOOT (default false; dependency START_AT_BOOT) | confirmed from APK preference XML |
| TTL-0070 | Settings > Power management | Scheduling/Automation / Completion | Shutdown when completed | Toggle | Off by default; exits after downloads complete in the background. | SHUTDOWN_WHEN_COMPLETED (default false) | confirmed from APK preference XML |
| TTL-0071 | Settings > Power management | Scheduling/Automation / Power | Download only when charged | Toggle | Off by default; distribute torrents only on charger. | DOWNLOAD_ONLY_WHEN_CHARGED (default false) | confirmed from APK preference XML |
| TTL-0072 | Settings > Power management | Scheduling/Automation / Power | Battery level limitation | Toggle | Off by default; stop distributing below the battery limit. | BATTERY_LEVEL_LIMIT_ENABLED (default false) | confirmed from APK preference XML |
| TTL-0073 | Settings > Power management | Scheduling/Automation / Power | Shutdown when battery limit reached | Toggle | Off by default; exits the app (background only) at the limit; notification 'tTorrent closed, battery limit reached'. | SHUTDOWN_WHEN_BATTERY_LIMIT_REACHED (default false) | confirmed from APK preference XML |
| TTL-0074 | Settings > Power management | Scheduling/Automation / Power | Battery level limit | Seek list | 5%, 10% (default), 15%, 20%, 25%, 30%, 40%, 50%, 60%, 70%, 80%, 90%. | BATTERY_LEVEL_LIMIT (default 10) | confirmed from APK preference XML |
| TTL-0075 | Settings > About | Settings/Profiles/Backup / About | About tTorrent | Link | Opens ttorrent.org. | about_ttorrent | confirmed from APK preference XML |
| TTL-0078 | Settings > About | Settings/Profiles/Backup / About | Changelog and What's new | Dialog | Changelog dialog; What's new shown once per version. | changelog; WHATS_NEW_VERSION | confirmed from APK preference XML |
| TTL-0079 | Settings > About | Settings/Profiles/Backup / About | Open source licenses | Dialog | LicensesDialog with libtorrent, OpenSSL, NanoHTTPD, SimpleStorage notices. | open_source_licenses | confirmed from APK preference XML |
| TTL-0080 | Settings > About | Appearance / Language | Translate tTorrent | Link | Crowdin project invite. | preference_translate_ttorrent_title | confirmed from APK preference XML |
| TTL-0081 | Settings > About | Settings/Profiles/Backup / About | Suggest improvements | Link | Idea-voting site. | preference_suggest_new_ideas_title | confirmed from APK preference XML |
| TTL-0082 | Settings > About | Security/Privacy / Privacy | Privacy policy | Link | iubenda policy page. | preference_privacy_policy_title | confirmed from APK preference XML |
| TTL-0076 | Settings > About; main menu | Monetisation / Paid version | Buy / unlock ad-free version | Menu + dialog | Menu 'Buy ad free version' and About 'Unlock ad free version' open Play page hu.tagsoft.ttorrent.noads. | menu_buy_ttorrent_full; menu_unlock_ttorrent_full; market://details?id=hu.tagsoft.ttorrent.noads | confirmed from strings |
| TTL-0077 | Unlock dialog | Monetisation / Paid version | Legacy serial unlock | Dialog | 'Enter code' for PRO UPGRADE bought by PayPal before 17 January 2012; serial ....-....-....-.... checked against the device. | activity_enter_serial; dialog_unlock_confirmation; dialog_bad_serial | confirmed from strings |
| TTL-0083 | Main menu | Interface / Main list | Sort by | Menu | By name, size, state, percent downloaded, ratio, upload speed, download speed, finished date, seeding time; ascending/descending saved. | status_list_menu: menu_sort_by_*; SORT_BY; SORT_DESCENDING | confirmed from strings |
| TTL-0084 | Main menu | Torrent / Add | Add magnet link | Menu + screen | Magnet URI field, name and size preview, labels, save to (Change), 'Do not start downloading files, prioritize them later', sequential, start when added. | menu_add_magnet_link; activity_add_magnet | confirmed from strings |
| TTL-0108 | Main menu | Interface / Main menu | Share app | Menu | Share via: 'Take a look at tTorrent' with Play link. | menu_share; share_subject; share_text | confirmed from strings |
| TTL-0109 | Main menu | Interface / Main menu | Shutdown | Menu | Stops the torrent service and closes the app. | menu_shutdown | confirmed from strings |
| TTL-0085 | Add magnet | Torrent / Add | Fetch metadata then choose files | Checkbox | 'Do not start downloading files, prioritize them later' on the magnet dialog. | dialog_do_not_start_downloading_files | confirmed from strings |
| TTL-0086 | Add torrent | Torrent / Add | Add torrent dialog | Screen | Name, size, labels, save to (Change), files selected N of M with Select files, comment, sequential, start when added. | activity_add_torrent | confirmed from strings |
| TTL-0087 | Add torrent | Torrent / Add | File selection when adding | Dialog | File tree with All / None, OK, Back. | dialog_file_selection; dialog_button_select_all; dialog_button_select_none | confirmed from strings |
| TTL-0088 | Add torrent | Files/Storage / Add | FAT32 4 GB limit warning | Dialog | Warns that selected files above 4 GB cannot be saved on FAT32 (native Utils.file_size_limit). | dialog_file_size_limit; Utils_file_size_limit | confirmed from strings |
| TTL-0089 | Add torrent | Files/Storage / Add | Not enough space warning | Dialog | 'Not enough space left to download the torrent'; free space shown in the toolbar. | dialog_not_enough_space; status_indicator_free_space | confirmed from strings |
| TTL-0090 | Add torrent | Torrent / Add | Torrent already added | Dialog | 'This torrent is already added to the list of torrents.' | dialog_torrent_already_added_message | confirmed from strings |
| TTL-0091 | Various | Statistics/Logs / Errors | Torrent error messages | Dialogs/toasts | Invalid torrent (corrupt), invalid magnet link, wrong save path, read-only folder, SD card not mounted, no suitable network. | dialog_torrent_file_error; dialog_magnet_link_error; dialog_wrong_save_path; dialog_read_only_folder; toast_no_suitable_available | confirmed from strings |
| TTL-0092 | Drawer | Interface / Main list | Status drawer filters | Drawer | All / Downloading / Completed / Checking / Paused. | status_list_drawer: drawer_filter_all, drawer_downloading, drawer_uploading, drawer_checking, drawer_paused | confirmed from strings |
| TTL-0093 | Main | Interface / Main list | Session status indicator | Toolbar | Free space plus session state: Battery low, Loading ipfilter, No Wifi network, Paused, Scheduled, Shutting down. | status_indicator; session_state_* | confirmed from strings |
| TTL-0094 | Main | Interface / Main list | Row details | List row | Name, progress bar, state, ETA, down/up speed, size, ratio, peers, seeds, uploaded, error text. | torrent_list_item_long; status_list_* | confirmed from strings |
| TTL-0095 | Main | Interface / Main list | Multi-select action mode | Action mode | Select all, Open, Open containing folder, Pause, Resume, Remove/Delete..., Labels, Prioritize files, Force recheck, Reannounce, Edit trackers, Share magnet link, Move..., queue order. | status_list_action_mode | confirmed from strings |
| TTL-0110 | Main | Monetisation / Rating | Rate prompt | Dialog | 'Please rate tTorrent' after a number of starts (START_COUNTER, FIRST_STARTED_AT). | dialog_please_rate_title; START_COUNTER | confirmed from strings |
| TTL-0134 | Main | Monetisation / Ads | Banner ad | Ad view | Banner fragment under the list (placement Android_Banner). | fragment_banner; Android_Banner | confirmed from strings |
| TTL-0135 | Main | Monetisation / Ads | Interstitial ad | Ad | Placement Android_Interstitial_1. | Android_Interstitial_1; interstitialShown | inferred from code strings |
| TTL-0096 | Main action mode | Files/Storage / Item actions | Open / Open containing folder | Action | Opens the file or its folder. | am_open; am_open_folder | confirmed from strings |
| TTL-0106 | Main action mode | Files/Storage / Item actions | Move storage | Action | Move... moves data to another folder (progress 'Moving files...'). | am_move; dialog_moving_files_title | confirmed from strings |
| TTL-0107 | Main action mode | Queue / Order | Queue order to Top / Up / Down / to Bottom | Submenu | Changes queue position of selected torrents. | am_top_priority; am_increase_priority; am_decrease_priority; am_bottom_priority | confirmed from strings |
| TTL-0097 | Main action mode; details | Torrent / Item actions | Pause / resume torrent | Action | Per torrent and in details toolbar. | am_pause; am_resume; details_menu_pause | confirmed from strings |
| TTL-0098 | Main action mode; details | Torrent / Item actions | Remove / delete options | Submenu | Remove; Delete downloaded data; Delete data and torrent file; Delete torrent file; each with confirmation (single or multiple). | am_remove; am_delete_data; am_delete_data_tfile; am_remove_delete_tfile | confirmed from strings |
| TTL-0099 | Drawer > Labels | Torrent / Labels | Labels | Screen + action | Assign one or more labels to torrents (also from add dialogs and feeds); label list with New label. | context_labels; activity_label_list; menu_new_label | confirmed from strings |
| TTL-0100 | Labels > Edit | Files/Storage / Labels | Label editor with colour and save path | Screen | Label name, colour spinner, optional save path; Delete. | activity_edit_label; dialog_edit_label_color; dialog_edit_label_path | confirmed from strings |
| TTL-0101 | Action mode; details | Torrent / Files | Prioritize files | Screen | File tree with progress and tri-state priority checkbox; Skip all / Download all; total size and path. | file_priorities_menu; activity_file_priorities; PriorityCheckBox | confirmed from strings |
| TTL-0102 | Action mode; details | Torrent / Item actions | Force recheck | Action | Recheck torrent data. | context_recheck | confirmed from strings |
| TTL-0103 | Action mode; details | Torrent / Item actions | Reannounce | Action | Announce to trackers now. | context_reannounce | confirmed from strings |
| TTL-0104 | Action mode; details | Torrent / Trackers | Edit trackers | Screen | Free-text list, one tracker per line, Save; long-tap deletes a tracker from the tracker list (1.7.3). | activity_edit_trackers; edit_trackers_menu; dialog_remove_tracker_title | confirmed from strings |
| TTL-0105 | Action mode; details | Torrent / Item actions | Share magnet link | Action | Share via chooser. | context_share_magnet_link; dialog_button_share_magnet | confirmed from strings |
| TTL-0111 | Torrent details | Statistics/Logs / Details | Torrent details tabs | Screen | General / Files / Peers / Trackers / Pieces. | details_tab_info; details_tab_files; details_tab_peers; details_tab_trackers; details_tab_pieces | confirmed from strings |
| TTL-0112 | Torrent details | Statistics/Logs / Details | General tab | Tab | Save path, total size, pieces, sequential toggle, time active, seeding time, availability, hash, created on, created with, comment; empty values hidden. | details_info_view | confirmed from strings |
| TTL-0113 | Torrent details | Torrent / Per-torrent | Per-torrent sequential download | Checkbox | In the General tab. | details_sequential_download | confirmed from strings |
| TTL-0114 | Torrent details | Statistics/Logs / Details | Peers tab | Tab | Endpoint, client, up/down speed, flags and progress; country flags removed in 1.7.0. | details_view_peer_item | confirmed from strings |
| TTL-0115 | Torrent details | Statistics/Logs / Details | Trackers tab | Tab | URL, peers count, message; Working state; private torrent marker. | details_view_tracker_item; details_tracker_working; details_tracker_private_torrent | confirmed from strings |
| TTL-0116 | Torrent details | Statistics/Logs / Details | Pieces tab | Tab | Piece map view. | details_tab_pieces | confirmed from strings |
| TTL-0117 | Drawer > Filebrowser | Files/Storage / File browser | Built-in file browser | Screen | Browse folders; select all, add torrents, delete, copy, move; not available from Android 11 (changelog 1.8.0). | FileBrowserActivity; filebrowser_action_mode; drawer_filebrowser | confirmed from strings |
| TTL-0118 | File browser > Create torrent | Torrent / Create | Create torrent | Screen | From file browser selection: torrent file name, tracker list (prefilled defaults), piece size (auto optimal), private torrent, comment; 'Calculating piece hashes...'; Start seeding option. | activity_create_torrent; dialog_create_torrent_start_seeding; progress_dialog_calculating_piece_hashes | confirmed from strings |
| TTL-0119 | Create torrent | Torrent / Create | Private torrent flag | Checkbox | Sets the private flag (BEP 27) on created torrents; tracker tab marks private torrents. | create_torrent_private_torrent; CreateTorrent_set_priv | confirmed from strings |
| TTL-0120 | Engine | Torrent / Create | Web seeds in created torrents | Engine | Native CreateTorrent exposes add_url_seed and add_http_seed; no UI string found for them. | CreateTorrent_add_url_seed; CreateTorrent_add_http_seed | inferred from code strings |
| TTL-0131 | Engine | Engine / Library | libtorrent 1.2.17 engine | Native library | libtorrent_wrapper.so (SWIG): libtorrent/1.2.17.0, fingerprint -LT12H0-, OpenSSL 1.1.1q, Boost 1.74; ABIs arm64-v8a, armeabi-v7a, x86, x86_64. | lib/*/libtorrent_wrapper.so; changelog_text | confirmed from strings |
| TTL-0132 | Engine | Engine / Resume | Fast resume data | Engine | SessionImpl.save_fastresume; 'Checking resume data' state. | SessionImpl_save_fastresume; state_checking_resume_data | inferred from code strings |
| TTL-0121 | System | Notifications/Widgets / Channels | Status and Alerts channels | System channels | Channels tTorrent_stats_channel_0 (Status) and tTorrent_alert_channel_0 (Alerts). | notification_status_channel_name; notification_channel_alerts_name | confirmed from strings |
| TTL-0123 | System | Platform integration / Handlers | magnet: link handler | Intent filter | AddMagnetActivity: VIEW BROWSABLE scheme magnet; excluded from recents. | AddMagnetActivity intent-filter scheme=magnet | confirmed from manifest |
| TTL-0124 | System | Platform integration / Handlers | Share text to add magnet | Intent filter | AddMagnetActivity accepts SEND text/plain. | AddMagnetActivity intent-filter SEND text/plain | confirmed from manifest |
| TTL-0125 | System | Platform integration / Handlers | .torrent file handler | Intent filter | AddTorrentActivity: file and content schemes with application/x-bittorrent or application/octet-stream and .torrent pattern. | AddTorrentActivity intent-filters | confirmed from manifest |
| TTL-0126 | System | Platform integration / Service | Torrent foreground service | Service | TorrentService with persistent status notification; boot receivers for the service and the feed fetcher. | torrentservice.TorrentService; BootCompletedBroadcastReceiver x2 | confirmed from manifest |
| TTL-0129 | System | Appearance / Language | Interface translations incl. Arabic | Locales | Arabic covers 459 of 479 app strings (95.8%); missing mostly storage-access helper strings. | strings_ar.xml | confirmed from strings |
| TTL-0122 | Notification | Notifications/Widgets / Actions | Pause / Resume / Shutdown from notification | Notification actions | Actions hu.tagsoft.ttorrent.action.pause, .resume, .shutdown, .clear_notification. | notification_pause; notification_resume; hu.tagsoft.ttorrent.action.* | confirmed from strings |
| TTL-0127 | Manifest | Settings/Profiles/Backup / Backup | Android system backup | Manifest | allowBackup=true with custom BackupAgent and Google backup API key. | application backupAgent=hu.tagsoft.ttorrent.backup.BackupAgent | confirmed from manifest |
| TTL-0128 | Manifest | Security/Privacy / Permissions | Requested permissions | Manifest | INTERNET, ACCESS_WIFI_STATE, ACCESS_NETWORK_STATE, WAKE_LOCK, READ/WRITE_EXTERNAL_STORAGE, RECEIVE_BOOT_COMPLETED, FOREGROUND_SERVICE, AD_ID, install-referrer; coarse location requested at runtime for SSID. | uses-permission x10 | confirmed from manifest |
| TTL-0136 | Manifest | Monetisation / Ads | Ad SDKs | SDK | Unity Mediation with Unity Ads and Vungle adapters, IAB OMID; AD_ID permission. | com.unity3d.mediation.*; com.vungle.warren.*; com.google.android.gms.permission.AD_ID | confirmed from manifest |
| TTL-0137 | Manifest | Statistics/Logs / Telemetry | Firebase Crashlytics (NDK), Performance, Analytics and Remote Config | SDK | Crashlytics collection enabled in manifest; Remote Config defaults perf_enable=false and automatic_ip_filter_url. | firebase_crashlytics_collection_enabled=true; FirebasePerfProvider; remote_config_defaults.xml | confirmed from manifest |
| TTL-0130 | First run | Network / Network type | First-run network usage choice | Dialog | 'Do you want to download torrents only through wifi, or over any available connection?' with Wifi Only / Any connection. | dialog_network_usage; dialog_button_wifi_only; dialog_button_any_connection | confirmed from strings |
| TTL-0133 | Main list | Interface / Status | Torrent states | Status set | Queued for checking, Checking files, Downloading metadata, Downloading, Finished, Seeding, Allocating, Checking resume data, Paused, Scheduled. | state_*; status_list_paused; status_list_scheduled | confirmed from strings |

### 4.3 Menus, tabs and dialogs

- `status_list_menu`: Sort by (9 keys), Add magnet link, Search, Buy ad free version, Share, Shutdown.
- `status_list_action_mode` (long-press): Select all, Open, Open Containing Folder, Pause, Resume, Remove/Delete... (Remove, Delete downloaded data, Delete data and torrent file, Delete torrent file), Labels, Prioritize files, Force Recheck, Reannounce, Edit trackers, Share Magnet Link, and Move... (to Top, Up, Down, to Bottom).
- `details_menu`: Pause/Resume, Remove/Delete..., Force Recheck, Labels, Prioritize files, Reannounce, Edit trackers, Share Magnet Link. Detail tabs: General, Files, Peers, Trackers, Pieces.
- `status_list_drawer`: filters All / Downloading / Completed / Checking / Paused; Filebrowser, Feeds, Labels, Settings.
- RSS menus: feed list (Add feed, Refresh, Settings, Export feeds, Import feeds; context Refresh, Edit, Remove, Mark as downloaded), items (Download, Details, Mark as downloaded). Also `edit_feed_menu` (Save), `edit_trackers_menu` (Save), `file_priorities_menu` (Skip all, Download all), `filebrowser_action_mode` (Select all, Create torrent, Add torrents, Delete, Copy, Move), `folder_picker_menu` (New folder, Select), `label_list_menu` (New label).
- Dialog layouts: add magnet, add torrent, file selection, create torrent (file name, trackers, piece size, private, comment, start seeding), edit feed (title, link, labels, auto download, keyword/regex filter), edit label (name, colour, save path), edit trackers (free text), enter serial, time-range picker (From/To tabs), time-interval picker (hours/minutes), number picker.
- Not present in tTorrent Lite: per-torrent speed limits, first/last piece priority, encryption level or incoming/outgoing split, scheduled start/stop times (only a time window), widgets, tiles, shortcuts, IPv6/interface binding, anonymous mode.

### 4.4 Strings

- 614 strings: 479 app strings and 135 library strings (36 `mtrl_`, 27 `abc_`, 20 `material_`, 15 `m3_` and others). All app strings were read.
- Session states: Battery low, Loading ipfilter, No Wifi network, Paused, Scheduled, Shutting down. Torrent states: Queued for checking, Checking files, Downloading metadata, Downloading, Finished, Seeding, Allocating, Checking resume data.
- Help texts: FAT32 4 GB limit; Android 5.0 needed for external storage writes; DHT generates traffic even when idle; UDP trackers fail through a proxy without UDP; speed-limit 5% rule; coarse location needed for the SSID on Android 8.1+.
- Changelog in the APK (1.7.0 to 1.8.3): libtorrent 1.2 upgrade (1.7.0, peer flags removed); proxy tracker connections (1.7.1); web interface sorting; label change for multiple torrents and long-tap tracker delete (1.7.3); scoped storage, no built-in file browser from Android 11, no SSID whitelist from Android 10, libtorrent 1.2.15 (1.8.0); new blocklist URL (1.8.2); libtorrent 1.2.17 and OpenSSL 1.1.1q (1.8.3).
- Paid/ads texts: Buy/Unlock ad free version, Ad free button, legacy serial for the PRO UPGRADE paid by PayPal before 17 January 2012. Only ad removal is described as paid.

### 4.5 Engine and code details

- libtorrent 1.2.17.0, `-LT12H0-`, OpenSSL 1.1.1q, Boost 1.74 (Boost-for-Android). DHT bootstrap: dht.libtorrent.org:25401, router.bittorrent.com, router.utorrent.com, dht.transmissionbt.com.
- Encryption: one mode (disabled/enabled/forced) through set_encryption_mode. Proxy: SOCKS4, SOCKS5, SOCKS5+auth, HTTP, HTTP+auth, with separate peer and tracker scope.
- IP filter: .p2p, .p2p.gz, .dat, .dat.gz; auto-download with ETag check from the Remote Config URL.
- Defaults: port 6890 (1024-65535), connections 64 (2-256), upload slots 4 (0-64), active downloads 3 and seeds 5 (0-32), share ratio 1.0, seeding time 2 h, time window 22:00-06:00, web UI port 1080, proxy port 1080.
- Web interface: NanoHTTPD with HTML pages (/addLink, /addTorrent, /cmd/downloadFromUrl, /cmd/downloadTorrent, /static/ttorrent.css, jquery). A JSON API uses qBittorrent-like fields (dlspeed, upspeed, num_seeds, num_leechs, state values pausedDL, queuedUP, checkingDL, uploading, downloading). It supports Basic authentication and an optional TLS keystore (BKS).
- Create torrent: CreateTorrent (add_tracker, add_url_seed, add_http_seed, set_comment, set_creator, set_priv, piece_length, cancel) with a progress callback. The default tracker text is udp://tracker.openbittorrent.com:80, http://bt.home-ix.ru/announce.php and udp://tracker.istole.it:80.
- Intents and actions: VIEW magnet (BROWSABLE), SEND text/plain, VIEW .torrent via file/content with application/x-bittorrent or application/octet-stream. Internal actions are hu.tagsoft.ttorrent.action.pause, resume, shutdown, clear_notification and finish_activities.
- Storage: SAF tree URIs and the SimpleStorage library, with a custom AndroidFileRepo exposed to native code (getFdForPath, rename, removeFile, createDirectory) so libtorrent can write through SAF file descriptors.
- Feeds: ORMLite database `torrentfeeds.db`, refreshed by a WorkManager/JobService fetcher, exported as `ttorrent_feeds.json`.

### 4.6 Manifest

- Permissions (10): INTERNET, ACCESS_WIFI_STATE, ACCESS_NETWORK_STATE, WAKE_LOCK, WRITE/READ_EXTERNAL_STORAGE, RECEIVE_BOOT_COMPLETED, FOREGROUND_SERVICE, gms AD_ID, finsky install referrer. ACCESS_COARSE_LOCATION is requested in code (SSID) but not declared.
- Application: allowBackup=true with BackupAgent, usesCleartextTraffic=true, requestLegacyExternalStorage=true, compileSdk 33.
- Activities: SplashActivity (launcher), StatusListActivity, TorrentDetailsActivity, FilePrioritiesActivity, TorrentPreferenceActivity, FileBrowserActivity, CreateTorrentActivity, FolderPickerActivity, AddTorrentActivity and AddMagnetActivity (exported handlers, excluded from recents), EditTrackersActivity, SerialActivity, Feed list/items/edit, Label list/edit, FinishActivity, plus Vungle and Unity ad activities.
- Services: TorrentService, with no foregroundServiceType at targetSdk 30; FetcherService (JobService); WorkManager. Receivers: two BOOT_COMPLETED receivers (torrent service, feed fetcher). Provider: GenericFileProvider.
- Not present: widgets, tiles, launcher shortcuts, direct share.

## 5. Comparison: torrent settings exposed by Flud, tTorrent Lite, ADM and FDM

ADM rows are the "Torrent" category of `adm_apk_delta.csv`, and FDM rows the "Torrent" category of `fdm_apk_delta.csv`. A dash means the setting is not exposed in that app's analysed APK.

| Setting / feature | Flud 1.8.3.1 | tTorrent Lite 1.8.3 | ADM | FDM |
|---|---|---|---|---|
| Engine | libtorrent 1.1.13 (FLD-0123) | libtorrent 1.2.17 (TTL-0131) | jlibtorrent 1.2.19.0 (ADM-0531) | libtorrent 2.x (FDM-0170) |
| Enable/disable torrent engine | - | - | ADM-0204 | - |
| Global download limit | FLD-0014 | TTL-0014 | - | - |
| Global upload limit | FLD-0015 | TTL-0015 | ADM-0209 | - |
| Per-torrent speed limits | FLD-0104 (down and up) | - | ADM-0103 (upload, per download) | - |
| Global connection limit | FLD-0017 (200) | TTL-0025 (64) | ADM-0218 (210) | - |
| Connections per torrent | - | - | ADM-0219 (70) | - |
| Upload slots | - | TTL-0026 (4) | ADM-0220 (4 per torrent) | - |
| Max active downloads | FLD-0018 (3) | TTL-0009 (3) | - | - |
| Max active seeds/uploads | FLD-0019 (3) | TTL-0010 (5) | ADM-0208 (5) | - |
| Max active torrents | FLD-0020 (5) | - | - | - |
| Don't count slow torrents | - | TTL-0013 | - | - |
| New torrents on top of queue | FLD-0021 | - | - | - |
| Queue reorder | FLD-0091 (up/down) | TTL-0107 (top/up/down/bottom) | - | - |
| Start added torrents / fetch metadata then prioritise | - | TTL-0011, TTL-0085 | - | - |
| Sequential download (default and per torrent) | FLD-0023, FLD-0108 | TTL-0012, TTL-0113 | ADM-0205 | - |
| First and last pieces first | FLD-0024, FLD-0109 | - | - | - |
| Default trackers | FLD-0022 | - (create-torrent defaults only) | ADM-0206 | FDM-0166 |
| Edit/add trackers per torrent | FLD-0105 | TTL-0104 | - | FDM-0060 |
| Always contact all trackers | FLD-0040 | - | - | - |
| Force recheck | FLD-0099 | TTL-0102 | ADM-0039 | - |
| Force reannounce | FLD-0100 | TTL-0103 | ADM-0040 | FDM-0063 |
| Share-ratio limit | - | TTL-0016, TTL-0017 | ADM-0210 | FDM-0167 |
| Seeding-time limit | - | TTL-0018, TTL-0019 | ADM-0211 | - |
| Auto-remove after seeding | - | TTL-0020 | - | - |
| Seeding on/off (global or per torrent) | - | - | ADM-0207, ADM-0041 | FDM-0061, FDM-0064 |
| DHT | FLD-0035 | TTL-0030 | ADM-0221 | FDM-0159 |
| LSD / LPD | FLD-0036 | TTL-0033 | ADM-0222 | FDM-0161 |
| PEX | FLD-0039 | TTL-0032 | - | FDM-0160 |
| uTP | FLD-0041 | TTL-0031 | ADM-0223 | FDM-0162 |
| UPnP | FLD-0037 | TTL-0034 | ADM-0224 | FDM-0165 (combined) |
| NAT-PMP | FLD-0038 | TTL-0035 | ADM-0225 | FDM-0165 (combined) |
| Random port | FLD-0032 | TTL-0028 | ADM-0232 | FDM-0163 (system port) |
| Fixed port / range | FLD-0033 (55623) | TTL-0027 (6890) | ADM-0233, ADM-0234 (37000-57010) | FDM-0164 |
| Encryption policy | FLD-0042, FLD-0043 (in/out) | TTL-0029 | ADM-0228, ADM-0230, ADM-0231 | FDM-0158 |
| Encryption level | FLD-0044 | - | - | - |
| Anonymous mode | - | - | ADM-0227 | - |
| Torrent proxy (type, host, port, auth, scope) | FLD-0045 to FLD-0050 | TTL-0036 to TTL-0042 | - (proxy strings in engine only) | - |
| IP filter file | FLD-0051, FLD-0052 | TTL-0043, TTL-0045 | - | - |
| Automatic IP blocklist update | - | TTL-0044 | - | - |
| Wi-Fi only / network usage | FLD-0053 | TTL-0023 | ADM-0235 (hidden TORR_WIFI) | - |
| SSID whitelist | - | TTL-0024 (pre-Android 10) | - | - |
| Only when charging | FLD-0059 | TTL-0071 | ADM-0235 (hidden TORR_CHARGING) | FDM-0168 (no sharing on battery) |
| Battery level limit | FLD-0060, FLD-0061 | TTL-0072 to TTL-0074 | - | - |
| Move after completion | FLD-0003, FLD-0004 | TTL-0005, TTL-0006 | ADM-0235 (hidden keys) | - |
| Copy .torrent files | FLD-0005, FLD-0006 | - | - | - |
| Watch folder | FLD-0007, FLD-0008 | TTL-0007, TTL-0008 | ADM-0215 to ADM-0217 | - |
| Separate torrent folder / label paths | - | TTL-0100 (label save path) | ADM-0212, ADM-0214 | - |
| Labels / cataloging | - | TTL-0099 | ADM-0213 (cataloging) | - |
| File selection and priorities | FLD-0112 (4 levels) | TTL-0101 (tri-state) | ADM-0096 (selection) | FDM-0076 (4 levels) |
| Duplicate torrent / merge trackers | FLD-0121 | TTL-0090 (dialog) | - | FDM-0172 |
| Scheduling | FLD-0063 to FLD-0068 (start/stop times) | TTL-0021, TTL-0022 (time window) | (global scheduler, not torrent-specific) | - |
| RSS auto-download | FLD-0069 to FLD-0075 | TTL-0060 to TTL-0066 | - | - |
| Torrent search | FLD-0092 | TTL-0046, TTL-0047 | - | - |
| Create torrent | - | TTL-0118 to TTL-0120 | - | - |
| Web interface / remote | - | TTL-0054 to TTL-0059 | - | - |
| Torrent statistics (details, peers, trackers, pieces) | FLD-0110 to FLD-0116 | TTL-0111 to TTL-0116 | ADM-0134 to ADM-0169 | FDM-0079 to FDM-0081 |

## 6. Merge against the master list

Every FLD/TTL id appears once in `torrent_apps_merge_map.csv`. Flud: MATCH 131, NEW 6. tTorrent Lite: DUP 2, MATCH 132, NEW 3.

| ID | Decision | Target category | Feature | Reason |
|---|---|---|---|---|
| FLD-0013 | NEW | C4 File management and storage | Show hidden files/folders | No baseline row for showing hidden folders in the picker |
| FLD-0027 | NEW | C3 Appearance and personalisation | Piece map style | Baseline has a piece map (C-0114) but no style choice |
| FLD-0050 | NEW | A3 Network | Apply proxy now or on restart | No baseline row for applying proxy changes live versus at restart |
| FLD-0054 | NEW | A3 Network | First-run Wi-Fi-only choice | No baseline row for a first-run network-type choice |
| FLD-0072 | NEW | A4 Torrent/P2P | Per-feed storage path | Baseline RSS row has no per-feed save folder |
| FLD-0075 | NEW | A4 Torrent/P2P | Remove old feed items | No baseline row for RSS item retention |
| TTL-0024 | NEW | A3 Network | Wi-Fi SSID whitelist | No baseline row for restricting downloads to named Wi-Fi networks |
| TTL-0049 | NEW | C1 Main interface and download list | Display download speed first | No baseline row for choosing the order of up/down speed |
| TTL-0060 | DUP:FLD-0075 | A4 Torrent/P2P | Keep RSS items | Same RSS item retention setting as Flud (FLD-0075 is the NEW row) |
| TTL-0066 | NEW | A4 Torrent/P2P | Export / import feeds | No baseline row for exporting/importing the RSS feed list |
| TTL-0130 | DUP:FLD-0054 | A3 Network | First-run network usage choice | Same first-run network choice as Flud (FLD-0054 is the NEW row) |

When both apps expose the same setting, both rows map to the same baseline row (for example DHT A-0306, Wi-Fi-only A-0411, battery limit B-0620, RSS A-0398, and the waiting/pause-reason indicator C-0024). Master row A-0379, the tTorrent Lite speed cap, is not supported by this APK's Java code (see section 1).

## 7. What remains unverified

- Runtime behaviour: nothing was installed or run. Defaults that are not declared in XML come from code constants.
- Flud number-dialog ranges (active limits 20/30/50, feed refresh 5-2880 min, feed cleanup max 365 days, battery default 25%). Argument order was read from bytecode, not observed.
- Flud torrent search sources: the site list and result provider are not in static strings (likely server-side or Remote Config).
- Flud sort keys: the sort dialog is built in code from drawables and string ids, and the exact key list was not resolved.
- Whether tTorrent Lite caps speed inside the native wrapper (master claim of 250 kB/s).
- tTorrent web-interface API completeness (which commands besides add link/upload) and whether Transdroid uses the JSON endpoints seen.
- Units and maximum of tTorrent LimitNumberPicker (kB/s shown, upper bound not read).
- Which Flud or tTorrent features differ in the paid builds (only ad removal is stated in these APKs; the paid APKs were not analysed).
- Ad frequency and placements at runtime (Remote Config can change Flud interstitials).
- Flud native libraries for ARM ABIs: this copy has x86_64 only, so ARM builds were not inspected.
