# 1DM+ for Android 20.0 - feature and settings inventory from static APK reading

## 1. Provenance and method

- Package `idm.internet.download.manager.plus`, versionName 20.0, versionCode 30257, minSdk 24, targetSdk 35, ABIs arm64-v8a and armeabi-v7a, APK size about 92 MB.
- **This inventory comes from a repackaged copy of v20.0, not the developer's original build.** The signing certificate file is `META-INF/BALA.RSA`, and the dex contains strings that belong to a third-party repackager (`LITEAPKS`, `https://liteapks.com/app.html`, `https://update.9mod.com/`, "Endless Modded Apps & Games ..."). Those strings were ignored. Premium features are presumably unlocked in this copy; the Google Play licensing classes are still present. A Telegram support-group string (`help_telegram_idm_group`) is part of the original app resources and is kept.
- Nothing from the APK was executed. Sources read: 21 preference XML files, 51 menu XML files, 570 layouts (about 60 key dialogs read field by field), 3,402 default strings (3,068 app strings after removing 334 library strings), 65 resource arrays, the manifest, and the string pools of 4 dex files (about 125,000 strings).
- Row IDs `ODM-0001` ... `ODM-1369` are the same IDs used in `onedm_apk_delta.csv` and `onedm_merge_map.csv`.
- Confidence values: "confirmed from APK preference XML", "confirmed from APK layout/menu XML" (same evidence level, for dialogs and menus), "confirmed from strings", "confirmed from manifest", "inferred from code strings".
- Preferences whose title is set in code (no `android:title` in XML) were named from the matching string resource by key name; this is noted in the options column where it applies.

## 2. Preferences decoded per screen file

| Preference file | Screen | Entries decoded | Note |
|---|---|---|---|
| `res/xml/pref_headers.xml` | Downloader settings (sections) | 9 | section list of downloader settings |
| `res/xml/pref_general_n.xml` | General Settings | 39 | Android 7+ variant of General (adds 4 tile-action entries) |
| `res/xml/pref_general.xml` | General Settings | 35 | pre-Android 7 variant |
| `res/xml/pref_automation.xml` | Automation | 7 |  |
| `res/xml/pref_notification.xml` | Notification settings | 23 |  |
| `res/xml/pref_retry.xml` | Retry settings | 4 |  |
| `res/xml/pref_proxy.xml` | Proxy settings | 8 |  |
| `res/xml/pref_torrent.xml` | Torrent settings | 30 |  |
| `res/xml/pref_advanced.xml` | Advanced Settings | 30 |  |
| `res/xml/pref_overlay.xml` | Overlay notification window | 14 |  |
| `res/xml/preferences_headers.xml` | Browser settings (sections) | 11 | section list of browser settings (8 fragments + Site settings list + Userscripts + FAQ link) |
| `res/xml/preference_general.xml` | Browser General Settings | 25 |  |
| `res/xml/preference_media.xml` | Browser Media Settings | 19 |  |
| `res/xml/preference_bookmarks.xml` | Browser Bookmark Settings | 7 |  |
| `res/xml/preference_display.xml` | Browser Display Settings | 12 |  |
| `res/xml/preference_privacy.xml` | Browser Privacy Settings | 18 | pre-Android 8 variant |
| `res/xml/preference_privacy_o.xml` | Browser Privacy Settings | 17 | Android 8+ variant (drops "Save form data") |
| `res/xml/preference_website_permissions.xml` | Browser Website permissions | 9 |  |
| `res/xml/preference_accessibility.xml` | Browser Accessibility Settings | 14 |  |
| `res/xml/preference_advanced_q.xml` | Browser Advanced Settings | 32 | Android 10+ variant (adds navigation gesture override) |
| `res/xml/preference_advanced.xml` | Browser Advanced Settings | 31 | pre-Android 10 variant |

Total entries decoded: 394 across 21 files; 311 unique entries after merging the OS-version variants (291 preferences and 20 section headers) (`pref_empty.xml` is empty).

## 3. Inventory by screen

Columns: ID | Category (group inside the screen) | Item (English title) | Arabic title if present in the APK | Type | Options / default / limits | Preference key or resource name | Confidence.

### Downloader settings (sections) (9)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0001 | Settings sections | General Settings | الاعدادات العامة | section | fragment GeneralPreferenceFragment | `pref_headers.xml:@string/settings_general` | confirmed from APK preference XML |
| ODM-0002 | Settings sections | Automation | التشغيل الآلي | section | fragment AutomationPreferenceFragment | `pref_headers.xml:@string/automation` | confirmed from APK preference XML |
| ODM-0003 | Settings sections | Notification settings | إعدادات الإشعار | section | fragment NotificationPreferenceFragment | `pref_headers.xml:@string/notification_settings` | confirmed from APK preference XML |
| ODM-0004 | Settings sections | Retry settings | إعدادات إعادة المحاولة | section | fragment RetryPreferenceFragment | `pref_headers.xml:@string/retry_settings` | confirmed from APK preference XML |
| ODM-0005 | Settings sections | Proxy settings | إعدادات البروكسي | section | fragment ProxyPreferenceFragment | `pref_headers.xml:@string/proxy_settings` | confirmed from APK preference XML |
| ODM-0006 | Settings sections | Torrent settings | إعدادات تورينت | section | fragment TorrentPreferenceFragment | `pref_headers.xml:@string/torrent_settings` | confirmed from APK preference XML |
| ODM-0007 | Settings sections | Advanced Settings | الإعدادات المتقدمة | section | fragment AdvancePreferenceFragment | `pref_headers.xml:@string/settings_advanced` | confirmed from APK preference XML |
| ODM-0008 | Settings sections | Overlay notification window | نافذة الاشعارات المتراكبة | section | fragment OverlayPreferenceFragment | `pref_headers.xml:@string/overlay_notification_window` | confirmed from APK preference XML |
| ODM-0009 | Settings sections | Browser settings |  | section | fragment BrowserPreferenceFragment | `pref_headers.xml:@string/browser_settings` | confirmed from APK preference XML |

### Downloader settings > General Settings (39)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0010 | General Settings | App icon |  | action/dialog | Options: Default / Cloud One / Progress Ring / 1DM+ Tile / Download Tray (activity-alias switch; app restarts) | `app_icon` | confirmed from APK preference XML |
| ODM-0011 | General Settings | Theme | السمة | list | Options: Light / Dark / Custom Light / Custom Dark; Default: Light (0) | `idm_pref_theme` | confirmed from APK preference XML |
| ODM-0012 | General Settings | Follow System Theme if supported by device |  | switch | Default: false | `folsystm` | confirmed from APK preference XML |
| ODM-0013 | General Settings | Language | اللغة | list | Options (31): English, Default(Android OS), हिंदी, Türkçe, Afrikaans, Amharic, Chinese(Traditional), Chinese(Simplified), Czech, Español, Español(Latin America), French, German, Greek, עברית, Italiano, Indonesian, Japanese, 한국어, Kurdî, Magyar, Persian(فارسی), Português, Português(Brazil), Русский, Polish, Slovak, Serbian, Ukrainian, Vietnamese, العربية; Default: English (en) | `idm_pref_language` | confirmed from APK preference XML |
| ODM-0014 | General Settings | Select ... tile action: Primary |  | action/dialog | Select Primary tile action (Android 7+ only; pref_general_n.xml); Android 7+ variant only | `idm_pref_primary_tile` | confirmed from APK preference XML |
| ODM-0015 | General Settings | Select ... tile action: Secondary |  | action/dialog | Select Secondary tile action; Android 7+ variant only | `idm_pref_secondary_tile` | confirmed from APK preference XML |
| ODM-0016 | General Settings | Select ... tile action: Third |  | action/dialog | Select Third tile action; Android 7+ variant only | `idm_pref_tertiary_tile` | confirmed from APK preference XML |
| ODM-0017 | General Settings | Select ... tile action: Fourth |  | action/dialog | Select Fourth tile action; Android 7+ variant only | `idm_pref_quaternary_tile` | confirmed from APK preference XML |
| ODM-0018 | General Settings | Smart download | التحميل الذكي | switch | Enable smart downloading to capture downloadable links from clipboard; Default: false | `idm_pref_smart_download` | confirmed from APK preference XML |
| ODM-0019 | General Settings | Show persistent notification | إظهار الإشعار المستمر | switch | Default: false; Depends on: idm_pref_smart_download | `idm_pref_show_persistent_notification` | confirmed from APK preference XML |
| ODM-0020 | General Settings | Capture all valid urls | التقاط جميع عناوين الارتباطات الصالحة | switch | Capture all valid urls including web pages; Default: false; Depends on: idm_pref_smart_download | `idm_pref_smart_download_all` | confirmed from APK preference XML |
| ODM-0021 | General Settings | Exclude extensions | استبعاد الإضافات | edit | Exclude selected file extensions from smart download. Extensions should be entered without dot(.) and separated by comma(,) or space( ) | `idm_pref_smart_download_exclude_extensions` | confirmed from APK preference XML |
| ODM-0022 | General Settings | Auto open webpage in browser | فتح تلقائي لصفحات الانترنت في المتصفح | switch | Automatically open download link in browser if it is a webpage; Default: false | `idm_pref_auto_open_webpage_browser` | confirmed from APK preference XML |
| ODM-0023 | General Settings | Automatically rename file and start/add download if download with same file name exists but the size is different |  | switch | Default: false | `arfsdfeasd` | confirmed from APK preference XML |
| ODM-0024 | General Settings | Skip download editor | تخطي محرر التحميل | switch | Skip download editor and add the download to queue; Default: false | `idm_pref_skip_editor` | confirmed from APK preference XML |
| ODM-0025 | General Settings | Show action dialog when any of these conditions are met |  | action/dialog | Depends on: idm_pref_skip_editor; Multi-choice of conditions that still show the action dialog when the editor is skipped (list built in code) | `seactioncond` | confirmed from APK preference XML |
| ODM-0026 | General Settings | Autostart download | تحميل تلقائي | switch | Autostart download after adding to download queue; Default: true; Depends on: idm_pref_skip_editor | `skip_editor_auto_start` | confirmed from APK preference XML |
| ODM-0027 | General Settings | Disable download added/started/errored toast message |  | switch | Default: false; Depends on: idm_pref_skip_editor | `ddasetm` | confirmed from APK preference XML |
| ODM-0028 | General Settings | Disable vibration when link is captured from external app or clipboard |  | list | Options: No / On success / On failure / On success & failure; Default: No (0) | `idm_pref_dvlc` | confirmed from APK preference XML |
| ODM-0029 | General Settings | Disable app animations |  | switch | Default: false | `idm_pref_disable_animations` | confirmed from APK preference XML |
| ODM-0030 | General Settings | Disable cataloging | تعطيل الفهرسة | switch | Use a single folder to store all downloaded files; Default: false | `idm_pref_disable_cataloguing` | confirmed from APK preference XML |
| ODM-0031 | General Settings | Wifi only | وايفاي فقط | switch | Ignore mobile internet; Default: false | `idm_pref_wifi` | confirmed from APK preference XML |
| ODM-0032 | General Settings | Show file type filter | عرض فلتر نوع الملف | switch | Show file type filter in navigation drawer; Default: true | `idm_pref_show_file_types_filter` | confirmed from APK preference XML |
| ODM-0033 | General Settings | Show time filter | عرض فلتر الوقت | switch | Show time filter in navigation drawer; Default: false | `idm_pref_show_time_filter` | confirmed from APK preference XML |
| ODM-0034 | General Settings | Disable refresh |  | switch | Disable pull to refresh in download list; Default: false | `idm_pref_disable_pull_refresh_download_list` | confirmed from APK preference XML |
| ODM-0035 | General Settings | Hide help |  | switch | Hide help buttons in download list; Default: false | `idm_pref_hide_help_download_list` | confirmed from APK preference XML |
| ODM-0036 | General Settings | Hide VPN offer | اخفاء عرض الشبكة الافتراضية VPN | switch | Hide offer message if VPN is not connected. I understand the risks; Default: false | `idm_pref_hide_vpn_message` | confirmed from APK preference XML |
| ODM-0037 | General Settings | Show download & upload speeds in bits per second instead of bytes per second |  | switch | Default: false | `sdusbps` | confirmed from APK preference XML |
| ODM-0038 | General Settings | Customize progress bar | تخصيص شريط التقدم | list | Display progress as % / MB; Default: 0; Options (strings): Display progress as MB / MB; Display progress as % / MB | `idm_pref_customize_progress_bar` | confirmed from APK preference XML |
| ODM-0039 | General Settings | Show download active time in ETA (Estimated Time) |  | switch | Default: true | `show_active_time_eta` | confirmed from APK preference XML |
| ODM-0040 | General Settings | Show multipart download | عرض الأجزاء المتعددة من التحميل | switch | Show download progress for individual parts; Default: true | `idm_pref_show_multi_part` | confirmed from APK preference XML |
| ODM-0041 | General Settings | Show floating button at bottom to open browser quickly | إظهار الزر العائم في الأسفل لفتح المتصفح بسرعة | switch | Default: false | `idm_pref_show_browser_fab` | confirmed from APK preference XML |
| ODM-0042 | General Settings | Swap browser floating button and action floating button |  | switch | Default: false | `idm_pref_swap_fabs_home` | confirmed from APK preference XML |
| ODM-0043 | General Settings | Open browser on back button long press action in home screen |  | switch | Default: false | `hsbblpa` | confirmed from APK preference XML |
| ODM-0044 | General Settings | Download progress bar height (dp) |  | seekbar | Range 0-50; Default: 0 | `idm_pref_download_progress_height` | confirmed from APK preference XML |
| ODM-0045 | General Settings | Select download row instead of expanding/collapsing file name when icon is clicked in download progress bar |  | switch | Default: false | `sdrwiic` | confirmed from APK preference XML |
| ODM-0046 | General Settings | Show full file name in download progress bar |  | switch | Default: false | `show_full_name_progress_bar` | confirmed from APK preference XML |
| ODM-0047 | General Settings | Show download progress bar at the bottom |  | switch | Default: false | `idm_pref_download_progress_bottom` | confirmed from APK preference XML |
| ODM-0048 | General Settings | Reset all notification opt outs made |  | action/dialog | Action | `reset_all_notification_opt_outs` | confirmed from APK preference XML |

### Downloader settings > Automation (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0049 | Automation | Remove download links from list after downloads are finished (Files will not be deleted) |  | switch | Default: false | `idm_pref_remove_link_download_finish` | confirmed from APK preference XML |
| ODM-0050 | Automation | Move files after downloads are finished (Files will be moved to new location) |  | action/dialog | Default: false; Dialog: target location, non-torrent / torrent toggles, different-storage-only, disable cataloging in target | `idm_pref_move_files_download_finish` | confirmed from APK preference XML |
| ODM-0051 | Automation | Remove links after (n) days |  | edit | Remove old download links after %s days, downloaded files will not be deleted; numeric input | `idm_pref_delete_links_after_days` | confirmed from APK preference XML |
| ODM-0052 | Automation | Only remove finished download links after (n) days |  | switch | Default: true | `idm_pref_delete_links_after_days_only_finished` | confirmed from APK preference XML |
| ODM-0053 | Automation | Switch off Wifi after all downloads are finished or errored |  | switch | Default: false | `switch_off_wifi_all_downloads_finish` | confirmed from APK preference XML |
| ODM-0054 | Automation | Switch off Wifi only after all downloads are finished |  | switch | Default: false | `switch_off_wifi_all_downloads_finish_only` | confirmed from APK preference XML |
| ODM-0055 | Automation | App behavior after all downloads are finished/paused/stopped/errored |  | list | Options: Default / Exit download service (applicable only if smart download is disabled) / Exit app UI (applicable only if UI is in background) / Exit app UI (forced) / Exit app UI (applicable only if UI is in background) + Exit download service (applicable only if smart download is disabled) / Exit app UI (forced) + Exit download service (applicable only if smart download is disabled); Default: Exit download service (applicable only if smart download is disabled) (1) | `idm_pref_adfa` | confirmed from APK preference XML |

### Downloader settings > Notification settings (23)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0056 | Notification settings | Notifications | الإشعارات | switch | Show notification while downloading; Default: true | `idm_pref_notifications` | confirmed from APK preference XML |
| ODM-0057 | Notification settings | Don't show individual download progress notifications if device screen is off |  | switch | Default: false | `dsidpniso` | confirmed from APK preference XML |
| ODM-0058 | Notification settings | Hide download notifications from lock screen |  | switch | Default: false | `hide_dn_lock_sc` | confirmed from APK preference XML |
| ODM-0059 | Notification settings | Close the app when ... is clicked inside the notification |  | switch | Default: false; Close the app when Exit is clicked inside the notification | `idm_pref_close_app_on_exit_click` | confirmed from APK preference XML |
| ODM-0060 | Notification settings | Show progressbar in notification | عرض شريط التقدم في الاشعار | switch | Default: true; Depends on: idm_pref_notifications | `idm_pref_show_progressbar_notification` | confirmed from APK preference XML |
| ODM-0061 | Notification settings | Show action buttons in individual notifications if combined notification mode is not used |  | switch | Default: true; Depends on: idm_pref_notifications | `idm_pref_show_action_buttons_notification` | confirmed from APK preference XML |
| ODM-0062 | Notification settings | Combine notifications | دمج الإشعارات | switch | Combine multiple notifications into one notification; Default: false; Depends on: idm_pref_notifications | `idm_pref_combine_notifications` | confirmed from APK preference XML |
| ODM-0063 | Notification settings | Display detailed notification | عرض إشعاراً مفصلاً | switch | Display total(T), downloading(D), queued(Q), finished(F), paused(P), errored(E) count in notification; Default: true; Depends on: idm_pref_combine_notifications | `idm_pref_combine_notifications_show_detailed` | confirmed from APK preference XML |
| ODM-0064 | Notification settings | Show filename as title (combined notification non detailed mode) if single file is downloading |  | switch | Default: false; Depends on: idm_pref_combine_notifications | `idm_pref_show_filename_in_title` | confirmed from APK preference XML |
| ODM-0065 | Notification settings | Disable download added/started toast | تعطيل مصغرات التحميلات المضافة / المبتدأة | switch | Disable toast message when a download link is added/started; Default: false | `idm_pref_disable_toast_download_added_started` | confirmed from APK preference XML |
| ODM-0066 | Notification settings | Clear notifications | مسح الإشعارات | switch | Clear notifications after download completion; Default: false; Depends on: idm_pref_notifications | `idm_pref_clear_notifications` | confirmed from APK preference XML |
| ODM-0067 | Notification settings | Show toast on error | عرض تنبيه عند الخطأ | switch | Show a toast message on download error; Default: false | `idm_pref_show_toast_error` | confirmed from APK preference XML |
| ODM-0068 | Notification settings | Show toast on completion | عرض تنبيه عند الاكتمال | switch | Show a toast message on download completion; Default: false | `idm_pref_show_toast_complete` | confirmed from APK preference XML |
| ODM-0069 | Notification settings | Play sound | تشغيل الصوت | switch | Default: false | `idm_pref_sound_options` | confirmed from APK preference XML |
| ODM-0070 | Notification settings | Download starts | بدأ التحميل | ringtone | Depends on: idm_pref_sound_options | `idm_pref_sound_ringtone_start` | confirmed from APK preference XML |
| ODM-0071 | Notification settings | Download errors | اخطاء التحميل | ringtone | Default: content://settings/system/notification_sound; Depends on: idm_pref_sound_options | `idm_pref_sound_ringtone_error` | confirmed from APK preference XML |
| ODM-0072 | Notification settings | Download completes | إنتهاء التحميل | ringtone | Default: content://settings/system/notification_sound; Depends on: idm_pref_sound_options | `idm_pref_sound_ringtone_complete` | confirmed from APK preference XML |
| ODM-0073 | Notification settings | All download completes |  | ringtone | Default: content://settings/system/notification_sound; Depends on: idm_pref_sound_options | `idm_pref_sound_ringtone_complete_all` | confirmed from APK preference XML |
| ODM-0074 | Notification settings | Vibrate | الاهتزاز | switch | Default: false | `idm_pref_vibrate_options` | confirmed from APK preference XML |
| ODM-0075 | Notification settings | Download starts | بدأ التحميل | seekbar | Range 0-100 ms (step x10); Default: 0; Depends on: idm_pref_vibrate_options | `idm_pref_vibrate_start` | confirmed from APK preference XML |
| ODM-0076 | Notification settings | Download errors | اخطاء التحميل | seekbar | Range 0-100 ms (step x10); Default: 30; Depends on: idm_pref_vibrate_options | `idm_pref_vibrate_error` | confirmed from APK preference XML |
| ODM-0077 | Notification settings | Download completes | إنتهاء التحميل | seekbar | Range 0-100 ms (step x10); Default: 20; Depends on: idm_pref_vibrate_options | `idm_pref_vibrate_complete` | confirmed from APK preference XML |
| ODM-0078 | Notification settings | All download completes |  | seekbar | Range 0-100 ms (step x10); Default: 20; Depends on: idm_pref_vibrate_options | `idm_pref_vibrate_complete_all` | confirmed from APK preference XML |

### Downloader settings > Retry settings (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0079 | Retry settings | Always retry download even if the server error is unrecoverable |  | switch | Enabling this option will result in too much data wastage and high battery usage so be cautious; Default: false | `always_retry_download` | confirmed from APK preference XML |
| ODM-0080 | Retry settings | Retry | إعادة المحاولة | switch | Retry on download error; Default: true | `idm_pref_retry` | confirmed from APK preference XML |
| ODM-0081 | Retry settings | Retry count(0 for unlimited) | عدد المحاولات (0 لعدد لامحدود) | edit | hint "0 for unlimited retries"; numeric input; Default: 999999; Depends on: idm_pref_retry | `idm_pref_retry_count` | confirmed from APK preference XML |
| ODM-0082 | Retry settings | Retry interval(seconds) | الفصل بين إعادة المحاولات (بالثواني) | edit | numeric input; Default: 5; Depends on: idm_pref_retry | `idm_pref_retry_interval` | confirmed from APK preference XML |

### Downloader settings > Proxy settings (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0083 | Proxy settings | Use proxy | استخدام البروكسي | switch | Use proxy while downloading; Default: false | `idm_pref_proxy` | confirmed from APK preference XML |
| ODM-0084 | Proxy settings | Disable WebRTC when using proxy | تعطيل WebRTC عند استخدام البروكسي | switch | Enabling this option will disable Javascript in the browser so some websites might not work properly; Default: false | `idm_pref_proxy_disable_webrtc` | confirmed from APK preference XML |
| ODM-0085 | Proxy settings | Proxy provider | مزود البروكسي | list | Options: Manual / Orbot / I2P; Default: Manual (0); Depends on: idm_pref_proxy | `idm_pref_proxy_provider` | confirmed from APK preference XML |
| ODM-0086 | Proxy settings | Proxy type | نوع البروكسي | list | Default: 0; Depends on: idm_pref_proxy; Options: NONE / HTTP/HTTPS / SOCKS4 / SOCKS5 (entries set in code from pref_proxy_titles) | `idm_pref_proxy_type` | confirmed from APK preference XML |
| ODM-0087 | Proxy settings | Proxy host | المضيف | edit | Depends on: idm_pref_proxy | `idm_pref_proxy_host` | confirmed from APK preference XML |
| ODM-0088 | Proxy settings | Proxy port | منفذ البروكسي | edit | max length 5; numeric input; Depends on: idm_pref_proxy | `idm_pref_proxy_port` | confirmed from APK preference XML |
| ODM-0089 | Proxy settings | Proxy username | اسم المستخدم | edit | Depends on: idm_pref_proxy | `idm_pref_proxy_user` | confirmed from APK preference XML |
| ODM-0090 | Proxy settings | Proxy password | كلمة المرور | password | Depends on: idm_pref_proxy | `idm_pref_proxy_pass` | confirmed from APK preference XML |

### Downloader settings > Torrent settings (30)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0091 | Torrent settings | Disable torrent support | تعطيل دعم تورنت | switch | Default: false | `disable_torrent` | confirmed from APK preference XML |
| ODM-0092 | Torrent settings | Set torrent client name |  | edit |  | `idm_pref_torrent_user_agent` | confirmed from APK preference XML |
| ODM-0093 | Torrent settings | Use random port | استخدام منفذ عشوائي | switch | Default: true | `use_random_port` | confirmed from APK preference XML |
| ODM-0094 | Torrent settings | Set port number | تعيين رقم المنفذ | edit | max length 5; numeric input; Depends on: use_random_port | `custom_port_number` | confirmed from APK preference XML |
| ODM-0095 | Torrent settings | Always contact all trackers |  | switch | Default: true | `acatracker` | confirmed from APK preference XML |
| ODM-0096 | Torrent settings | Fetch tracker list (must be in plain text format) from url |  | action/dialog | Dialog: tracker list URL + "Auto update default trackers from url" | `dturl` | confirmed from APK preference XML |
| ODM-0097 | Torrent settings | Use default trackers |  | action/dialog | Dialog: multi-line default tracker list applied to new torrents | `default_trackers` | confirmed from APK preference XML |
| ODM-0098 | Torrent settings | Fetch metadata from magnet link | جلب البيانات الوصفية من الرابط | switch | Fetch metadata from magnet link before adding/starting download; Default: true | `idm_pref_fetch_metadata` | confirmed from APK preference XML |
| ODM-0099 | Torrent settings | Display peer info | عرض معلومات الاقران | switch | Display peer info in torrent details window. If enabling this option causes random app crash then disable this option; Default: false | `idm_pref_display_peerinfo` | confirmed from APK preference XML |
| ODM-0100 | Torrent settings | Automatically add trackers to duplicate torrents |  | switch | Default: false | `idm_pref_add_tracker_auto` | confirmed from APK preference XML |
| ODM-0101 | Torrent settings | Validate HTTPS tracker certificates |  | switch | Verify server certificates for HTTPS trackers and web seeds. Turning this off may improve compatibility, but server identity will not be verified.; Default: false | `validate_https_trackers` | confirmed from APK preference XML |
| ODM-0102 | Torrent settings | Enable DHT | تمكين DHT | switch | Default: true | `enable_dht` | confirmed from APK preference XML |
| ODM-0103 | Torrent settings | Enable LSD | تفعيل LSD | switch | Default: true | `enable_lsd` | confirmed from APK preference XML |
| ODM-0104 | Torrent settings | Enable PeX |  | switch | Default: true | `enable_pex` | confirmed from APK preference XML |
| ODM-0105 | Torrent settings | Enable μTP | تفعيل μTP | switch | Default: false | `enable_utp` | confirmed from APK preference XML |
| ODM-0106 | Torrent settings | Enable UPnP | تفعيل UPnP | switch | Default: true | `enable_upnp` | confirmed from APK preference XML |
| ODM-0107 | Torrent settings | Enable NAT-PMP | تفعيل NAT-PMP | switch | Default: true | `enable_nat_pmp` | confirmed from APK preference XML |
| ODM-0108 | Torrent settings | Sequential download | التحميل المتتابع | switch | Default: false | `sequential_download` | confirmed from APK preference XML |
| ODM-0109 | Torrent settings | Make folder view the default view for torrent file selection |  | switch | Default: false | `folder_view_default` | confirmed from APK preference XML |
| ODM-0110 | Torrent settings | Seed finished torrents | عدد ملفات التورينت المشاركة | switch | Seed torrents after they're finished; Default: false | `seed_finished_torrent` | confirmed from APK preference XML |
| ODM-0111 | Torrent settings | Encrypt incoming connection | تشفير الاتصال الوارد | list | Options: Prefer encryption / Require encryption / Disable encryption; Default: Prefer encryption (0) | `encrypt_incoming_connection` | confirmed from APK preference XML |
| ODM-0112 | Torrent settings | Encrypt outgoing connection | تشفير الاتصال الصادر | list | Options: Prefer encryption / Require encryption / Disable encryption; Default: Prefer encryption (0) | `encrypt_outgoing_connection` | confirmed from APK preference XML |
| ODM-0113 | Torrent settings | Encryption level | مستوى التشفير | list | Options: Both / Both (prefer full stream) / Handshake only / Full stream only; Default: Both (0) | `encrypt_level_connection` | confirmed from APK preference XML |
| ODM-0114 | Torrent settings | Maximum number of connections | عدد الاتصالات الأقصى | edit | numeric input; Default: 500 | `max_connection` | confirmed from APK preference XML |
| ODM-0115 | Torrent settings | Maximum number of peers | عدد الاقران الاقصى | edit | numeric input; Default: 500 | `max_peers` | confirmed from APK preference XML |
| ODM-0116 | Torrent settings | Enable IP filtering | تفعيل تصفية IP | switch | Default: false | `enable_ip_filtering` | confirmed from APK preference XML |
| ODM-0117 | Torrent settings | IP filter file path(.dat, .p2p) | مسار ملف فلتر الاي بي(dat,p2p) | action/dialog | Depends on: enable_ip_filtering; File picker for .dat / .p2p; "Auto update ip filter file from url" string present | `ip_filter_path` | confirmed from APK preference XML |
| ODM-0118 | Torrent settings | Separate disk thread |  | switch | Write and read torrent files on a thread of their own, so disk work does not hold up the network. Changes apply after the app restarts.; Default: true | `torrent_disk_thread` | confirmed from APK preference XML |
| ODM-0119 | Torrent settings | Verify pieces from memory: largest piece |  | list | Options: Off / 256 KB / 512 KB / 1 MB / 2 MB / 4 MB / 8 MB / 16 MB; Default: 4 MB (4194304) | `torrent_hash_piece_size` | confirmed from APK preference XML |
| ODM-0120 | Torrent settings | Merge disk writes: buffer size |  | list | Options: Off / 64 KB / 128 KB / 256 KB / 512 KB / 1 MB / 2 MB / 4 MB; Default: 1 MB (1048576) | `torrent_merge_buffer_size` | confirmed from APK preference XML |

### Downloader settings > Advanced Settings (30)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0121 | Advanced Settings | Select default app |  | action/dialog | Opens a per-file-type default app chooser ("Select default app to open %s files") | `idm_pref_select_default_app_open_file_types` | confirmed from APK preference XML |
| ODM-0122 | Advanced Settings | Manage adblock hosts & filters |  | action/dialog | Add/Delete hosts file to block ads in the inbuilt browser; Opens Hosts & filters management | `idm_pref_manage_hosts_file` | confirmed from APK preference XML |
| ODM-0123 | Advanced Settings | Always keep screen on when app is being used |  | switch | Default: false | `ksowiu` | confirmed from APK preference XML |
| ODM-0124 | Advanced Settings | Acquire wake lock | الوصول للقفل | switch | Acquire wake lock so device doesn't go into sleep mode while download is in progress; Default: true | `idm_pref_wake_lock` | confirmed from APK preference XML |
| ODM-0125 | Advanced Settings | Acquire wifi lock | الحصول على قفل واي فاي | switch | Acquire wifi lock so wifi doesn't get disconnected while download is in progress; Default: true | `idm_pref_wifi_lock` | confirmed from APK preference XML |
| ODM-0126 | Advanced Settings | Convert ts files to mp4 (video) and aac (audio) |  | switch | Default: true | `idm_convert_ts_files_ffmpeg` | confirmed from APK preference XML |
| ODM-0127 | Advanced Settings | Merge files as ... files if audio/video conversion fails |  | switch | Default: true; Fallback when ffmpeg conversion fails: keep merged file in original container | `idm_convert_ts_files_ffmpeg_error` | confirmed from APK preference XML |
| ODM-0128 | Advanced Settings | Force use of Phone storage for downloading files with large number of smaller parts (e.g. m3u8, mp-dash files) |  | switch | Enabling this option will increase/stabilize download speed compared to SD card (specially on a slow SD card). This setting will be ignored in case of Custom download path/location; Default: false | `idm_pref_use_phone_storage_for_multi_part_files` | confirmed from APK preference XML |
| ODM-0129 | Advanced Settings | Use a separate service to delete m3u8/mp-dash temp files. This will improve the time required to complete m3u8/mp-dash downloads but in case of any error the temp files will remain in the storage so you need to delete them manually by using ... option |  | switch | Default: false; Speeds up completion of m3u8/mp-dash downloads; on error temp files stay and must be removed with "Remove leftover part files" | `usstdmtf` | confirmed from APK preference XML |
| ODM-0130 | Advanced Settings | Disable automatic subtitle capture in browser |  | switch | Default: false | `idm_pref_disable_subtitle_capture` | confirmed from APK preference XML |
| ODM-0131 | Advanced Settings | Download subtitles inside Videos folder |  | switch | Default: true | `idm_pref_download_subtitles_videos_folder` | confirmed from APK preference XML |
| ODM-0132 | Advanced Settings | Use advance download method | استخدام طريقة التحميل المتقدم | switch | Default: true | `idm_pref_advance_download_method` | confirmed from APK preference XML |
| ODM-0133 | Advanced Settings | Use real OkHttp provider |  | switch | Use the OkHttp library for new HTTP requests instead of the built-in HttpURLConnection provider; Default: true | `idm_pref_use_real_okhttp_provider` | confirmed from APK preference XML |
| ODM-0134 | Advanced Settings | Create empty file | إنشاء ملف فارغ | switch | Create an empty file to accelerate the download; Default: true | `idm_pref_create_empty_file` | confirmed from APK preference XML |
| ODM-0135 | Advanced Settings | Add newly added links to scheduled files list |  | switch | Default: true | `idm_pref_schedule_new_links` | confirmed from APK preference XML |
| ODM-0136 | Advanced Settings | Select visible tabs | حدد علامات التبويب المرئية | action/dialog | Select which tabs are shown in main window; Multi-choice of main tabs (ALL, DOWNLOADING, FINISHED, ERROR, SCHEDULED FILES, SCHEDULER, torrents) | `idm_pref_select_tabs` | confirmed from APK preference XML |
| ODM-0137 | Advanced Settings | Show download count with tab name |  | switch | Default: true | `sdcwtn` | confirmed from APK preference XML |
| ODM-0138 | Advanced Settings | Disable downloader's url handler | تعطيل معالج تنزيل الروابط | switch | Disable http/https url handling by the downloader. If you disable this option, urls will not be captured by the downloader; Default: false | `idm_pref_disable_url_handler_downloader` | confirmed from APK preference XML |
| ODM-0139 | Advanced Settings | Disable browser's url handler | تعطيل معالج الروابط للمتصفح | switch | Disable http/https url handling by the browser. If you disable this option, urls will not be captured by the inbuilt browser; Default: false | `idm_pref_disable_url_handler_browser` | confirmed from APK preference XML |
| ODM-0140 | Advanced Settings | Auto restart non resumable links | إعادة تشغيل تلقائي للروابط الغير قابلة للاستئناف | switch | Enabling this option will auto restart non resumable links from 0 if any error occurs; Default: false | `idm_pref_auto_restart_non_resumable_links` | confirmed from APK preference XML |
| ODM-0141 | Advanced Settings | Connection timeout(seconds) | مهلة الاتصال (بالثواني) | edit | numeric input; Default: 60 | `idm_pref_timeout` | confirmed from APK preference XML |
| ODM-0142 | Advanced Settings | User Agent | وكيل المستخدم | action/dialog | Dialog with Default plus preset/custom user agents (list built in code) | `idm_pref_user_agent` | confirmed from APK preference XML |
| ODM-0143 | Advanced Settings | Number of downloads | عدد التحميلات | seekbar | Range 0-29; Default: 2; Shown as 1-30 (stored 0-29); default stored 2 = 3 simultaneous downloads | `idm_pref_download_count` | confirmed from APK preference XML |
| ODM-0144 | Advanced Settings | Number of parts | عدد الأجزاء | seekbar | Range 0-31; Default: 7; Shown as 1-32 (stored 0-31); default stored 7 = 8 parts | `idm_pref_download_part` | confirmed from APK preference XML |
| ODM-0145 | Advanced Settings | Stop downloads if battery level is low (ignored if device is charging) |  | seekbar | Range 0-80 %; min label "Off"; Default: 0 | `idm_pref_battery_limit` | confirmed from APK preference XML |
| ODM-0146 | Advanced Settings | Enable speed limit | تمكين حد السرعة | switch | On/Off to control download speed; Default: false | `idm_pref_speed_limiter` | confirmed from APK preference XML |
| ODM-0147 | Advanced Settings | Apply speed limit to all |  | switch | Apply speed limit to both new and existing downloads; Default: false; Depends on: idm_pref_speed_limiter | `idm_pref_speed_limiter_cascade` | confirmed from APK preference XML |
| ODM-0148 | Advanced Settings | Download speed limit | حدود سرعة التحميل | seekbar | Default: 10240; Depends on: idm_pref_speed_limiter; Custom speed slider (msbp_speedLimit); default stored 10240; per-download slider scale 8.0KB/s ... MAX | `idm_pref_speed_limit` | confirmed from APK preference XML |
| ODM-0149 | Advanced Settings | Upload speed limit | حدود سرعة الرفع | seekbar | Reducing upload limit may reduce your download speed for some torrents; Default: 10240; Depends on: idm_pref_speed_limiter; Custom speed slider (upload); default stored 10240; per-download slider scale 1.0KB/s ... MAX | `idm_pref_up_speed_limit` | confirmed from APK preference XML |
| ODM-0150 | Advanced Settings | Download diagnostics |  | switch | Keep a private log of download service events to help find why downloads stop. Links and file names are never recorded. Tap the share icon to send the log files.; Default: false | `download_diagnostics` | confirmed from APK preference XML |

### Downloader settings > Overlay notification window (14)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0151 | Overlay notification window | Apply changes |  | action/dialog | Action: apply overlay changes immediately | `idm_pref_overlay_apply_changes` | confirmed from APK preference XML |
| ODM-0152 | Overlay notification window | Show notification window | عرض نافذة الاشعار | switch | over all windows; Default: false | `idm_pref_show_window_overlay` | confirmed from APK preference XML |
| ODM-0153 | Overlay notification window | Combine notifications | دمج الإشعارات | switch | Combine multiple notifications into one notification; Default: false; Depends on: idm_pref_show_window_overlay | `idm_pref_combine_notifications_overlay` | confirmed from APK preference XML |
| ODM-0154 | Overlay notification window | Information shown in window | المعلومات المعروضة في النافذة | action/dialog | Depends on: idm_pref_show_window_overlay; Multi-choice of fields shown in overlay window | `idm_pref_information_shown_window_overlay` | confirmed from APK preference XML |
| ODM-0155 | Overlay notification window | Width of the window | عرض النافذة | seekbar | Range 0-75 px (step x4) (percent of screen); Default: 75; Depends on: idm_pref_show_window_overlay | `idm_pref_window_width_overlay` | confirmed from APK preference XML |
| ODM-0156 | Overlay notification window | Height of the window | ارتفاع النافذة | seekbar | Range 0-50 px (step x4) (percent of screen); Default: 30; Depends on: idm_pref_show_window_overlay | `idm_pref_window_height_overlay` | confirmed from APK preference XML |
| ODM-0157 | Overlay notification window | Text size | حجم النص | seekbar | Range 0-99 dp; Default: 11; Depends on: idm_pref_show_window_overlay | `idm_pref_text_size_overlay` | confirmed from APK preference XML |
| ODM-0158 | Overlay notification window | Text color | لون النص | color | Default: #FFFFFF; Depends on: idm_pref_show_window_overlay | `idm_pref_overlay_text_color` | confirmed from APK preference XML |
| ODM-0159 | Overlay notification window | Background color | لون الخلفية | color | Default: #CCF46C36; Depends on: idm_pref_show_window_overlay | `idm_pref_background_color_overlay` | confirmed from APK preference XML |
| ODM-0160 | Overlay notification window | Progressbar color | لون شريط التقدم | color | Default: #CC8CA638; Depends on: idm_pref_show_window_overlay | `idm_pref_progressbar_color_overlay` | confirmed from APK preference XML |
| ODM-0161 | Overlay notification window | Horizontal alignment | محاذاة افقية | list | Options: Left / Center / Right; Default: Left (0); Depends on: idm_pref_show_window_overlay | `idm_pref_horizontal_alignment_overlay` | confirmed from APK preference XML |
| ODM-0162 | Overlay notification window | Vertical alignment | محاذاة عمودية | list | Options: Top / Center / Bottom; Default: Top (0); Depends on: idm_pref_show_window_overlay | `idm_pref_vertical_alignment_overlay` | confirmed from APK preference XML |
| ODM-0163 | Overlay notification window | Horizontal offset | ازاحة افقية | seekbar | Range 0-50 px (step x4) (percent of screen); Default: 0; Depends on: idm_pref_show_window_overlay | `idm_pref_horizontal_offset_overlay` | confirmed from APK preference XML |
| ODM-0164 | Overlay notification window | Vertical offset | ازاحة عمودية | seekbar | Range 0-50 px (step x4) (percent of screen); Default: 0; Depends on: idm_pref_show_window_overlay | `idm_pref_vertical_offset_overlay` | confirmed from APK preference XML |

### Browser settings (sections) (11)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0165 | Settings sections | General Settings | الاعدادات العامة | section | fragment GeneralSettingsFragment | `preferences_headers.xml:@string/settings_general` | confirmed from APK preference XML |
| ODM-0166 | Settings sections | Media Settings |  | section | fragment MediaSettingsFragment | `preferences_headers.xml:@string/settings_media` | confirmed from APK preference XML |
| ODM-0167 | Settings sections | Bookmark Settings | إعدادات الإشارات المرجعية | section | fragment BookmarkSettingsFragment | `preferences_headers.xml:@string/bookmark_settings` | confirmed from APK preference XML |
| ODM-0168 | Settings sections | Display Settings | اعدادات العرض | section | fragment DisplaySettingsFragment | `preferences_headers.xml:@string/settings_display` | confirmed from APK preference XML |
| ODM-0169 | Settings sections | Privacy Settings | إعدادات الخصوصية | section | fragment PrivacySettingsFragment | `preferences_headers.xml:@string/settings_privacy` | confirmed from APK preference XML |
| ODM-0170 | Settings sections | Website permissions |  | section | fragment WebsitePermissionsFragment | `preferences_headers.xml:@string/website_permissions` | confirmed from APK preference XML |
| ODM-0171 | Settings sections | Site settings list |  | section | opens activity | `preferences_headers.xml:@string/site_settings_list` | confirmed from APK preference XML |
| ODM-0172 | Settings sections | Userscripts |  | section | opens activity | `preferences_headers.xml:@string/userscripts` | confirmed from APK preference XML |
| ODM-0173 | Settings sections | Accessibility Settings |  | section | fragment AccessibilitySettingsFragment | `preferences_headers.xml:@string/accessibility_settings` | confirmed from APK preference XML |
| ODM-0174 | Settings sections | Advanced Settings | الإعدادات المتقدمة | section | fragment AdvancedSettingsFragment | `preferences_headers.xml:@string/settings_advanced` | confirmed from APK preference XML |
| ODM-0175 | Settings sections | FAQ | الأسئلة المتكررة | section | Frequently Asked Questions; opens activity | `preferences_headers.xml:@string/faq` | confirmed from APK preference XML |

### Browser settings > General Settings (25)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0176 | General Settings | Disable refresh |  | switch | Disable pull to refresh in browser; Default: false | `disable_pull_refresh_download_list` | confirmed from APK preference XML |
| ODM-0177 | General Settings | Don't select url on address bar click |  | switch | Default: false | `dont_sel_url_abc` | confirmed from APK preference XML |
| ODM-0178 | General Settings | Show download floating button at bottom right instead of showing download button in toolbar |  | switch | Default: false | `fab_download_br` | confirmed from APK preference XML |
| ODM-0179 | General Settings | Show floating button at bottom to switch to home screen (download list) quickly |  | switch | Default: false | `fab_switch_idm` | confirmed from APK preference XML |
| ODM-0180 | General Settings | Show switch to home screen button on left side |  | switch | Default: false; Depends on: fab_switch_idm | `fab_switch_idm_left_side` | confirmed from APK preference XML |
| ODM-0181 | General Settings | Skip download editor when row is clicked in Captured file list inside the Browser |  | switch | Default: false | `skip_editor_row_click` | confirmed from APK preference XML |
| ODM-0182 | General Settings | Skip download editor when ... option is clicked in Captured file list inside the Browser |  | switch | Default: false | `skip_editor_download_click` | confirmed from APK preference XML |
| ODM-0183 | General Settings | Skip download editor when download image option is used by long pressing on an image |  | switch | Default: false | `sdedio` | confirmed from APK preference XML |
| ODM-0184 | General Settings | Use filename returned from the server for image download |  | switch | Default: false | `ufnrfsfid` | confirmed from APK preference XML |
| ODM-0185 | General Settings | Skip download editor when website initiates a download |  | switch | Default: false | `sdebdl` | confirmed from APK preference XML |
| ODM-0186 | General Settings | Enable Adobe Flash | تفعيل مشغل الفلاش | switch | Default: false | `cb_flash` | confirmed from APK preference XML |
| ODM-0187 | General Settings | Block Images | حظر الصور | switch | Default: false | `cb_images` | confirmed from APK preference XML |
| ODM-0188 | General Settings | Enable JavaScript | تفعيل الجافا | switch | Default: true | `cb_javascript` | confirmed from APK preference XML |
| ODM-0189 | General Settings | Enable Color Mode | تمكين وضع الألوان | switch | Default: false | `cb_colormode` | confirmed from APK preference XML |
| ODM-0190 | General Settings | Enable tab reordering in tab drawer | تفعيل إعادة ترتيب النوافذ في قائمة النوافذ | switch | Default: true | `etrbtd` | confirmed from APK preference XML |
| ODM-0191 | General Settings | User Agent | وكيل المستخدم | action/dialog | Options: Default / Desktop / Mobile / Custom | `agent` | confirmed from APK preference XML |
| ODM-0192 | General Settings | Make ... selection persistent and apply in all tabs |  | switch | Default: false; Make "Request desktop site" selection persistent and apply in all tabs | `cb_req_desktop_persist` | confirmed from APK preference XML |
| ODM-0193 | General Settings | Use simple homepage |  | switch | Search engine logo and search box, without shortcuts or news; Default: false | `use_simple_start_page` | confirmed from APK preference XML |
| ODM-0194 | General Settings | Homepage | الصفحة الرئيسية | action/dialog | Options: Default / Blank Page / Bookmarks / Webpage | `home` | confirmed from APK preference XML |
| ODM-0195 | General Settings | Search Engine | محرك البحث | action/dialog | Search engine (normal browser); engines with bundled logos: Google, Bing, DuckDuckGo, Brave, Startpage, Yahoo, Yahoo JP, Yandex, Yandex RU, Baidu, AOL; custom URL | `search` | confirmed from APK preference XML |
| ODM-0196 | General Settings | Search Suggestions | اقتراحات البحث | action/dialog | Options: Powered by Google / Powered by DuckDuckGo / Powered by Baidu / No search suggestions | `suggestions_choice` | confirmed from APK preference XML |
| ODM-0197 | General Settings | Search by image |  | action/dialog | Options: Powered by Google / Powered by Sogou | `rv_img_srch` | confirmed from APK preference XML |
| ODM-0198 | General Settings | Search Engine (Incognito) | محرك البحث | action/dialog | Search engine for Incognito browser (separate value) | `search_inc` | confirmed from APK preference XML |
| ODM-0199 | General Settings | Search Suggestions (Incognito) | اقتراحات البحث | action/dialog | Search suggestions for Incognito browser; Options: Powered by Google / Powered by DuckDuckGo / Powered by Baidu / No search suggestions | `suggestions_choice_inc` | confirmed from APK preference XML |
| ODM-0200 | General Settings | Search by image (Incognito) |  | action/dialog | Search by image provider for Incognito browser | `rv_img_srch_inc` | confirmed from APK preference XML |

### Browser settings > Media Settings (19)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0201 | Media Settings | Enable Overlay Video Player |  | switch | Default: true | `enovp` | confirmed from APK preference XML |
| ODM-0202 | Media Settings | Play video in landscape mode when entering Full-screen |  | switch | Default: true | `play_video_landscape_mode` | confirmed from APK preference XML |
| ODM-0203 | Media Settings | Try to keep Video aspect ratio in PIP mode |  | switch | Default: true | `maintain_pip_aspect_ratio` | confirmed from APK preference XML |
| ODM-0204 | Media Settings | Media playback on minimize |  | action/dialog | Options (strings): None / Picture-in-picture (Video) / PiP for video, background play for audio / Background play; note PiP may not work on some websites | `mpbonmin` | confirmed from APK preference XML |
| ODM-0205 | Media Settings | Play with screen off |  | switch | Keep audio and video playing with lock-screen controls; Default: false | `media_playback_on_screen_lock` | confirmed from APK preference XML |
| ODM-0206 | Media Settings | Match refresh rate to video |  | switch | In fullscreen, set the screen refresh rate to suit the video frame rate for smoother playback; Default: false | `match_video_refresh_rate` | confirmed from APK preference XML |
| ODM-0207 | Media Settings | Overlay Player Actions |  | action/dialog | Select/reorder overlay toolbar actions: Aspect, Bg play, Boost, Controls, Download, Drag, EQ, Info, Lock, Loop, Minimize, Mute, PiP, Report, Reset, Rotate, Settings, Speed, Subs, Collapse | `overlay_player_actions` | confirmed from APK preference XML |
| ODM-0208 | Media Settings | Show buffering indicator |  | switch | Default: true | `overlay_buffering_indicator_enabled` | confirmed from APK preference XML |
| ODM-0209 | Media Settings | Overlay toolbar position (portrait) |  | action/dialog | Position chooser (Top / Bottom / Left / Right / Center strings) | `overlay_toolbar_position_portrait` | confirmed from APK preference XML |
| ODM-0210 | Media Settings | Overlay toolbar position (landscape) |  | action/dialog | Position chooser (Top / Bottom / Left / Right / Center strings) | `overlay_toolbar_position_landscape` | confirmed from APK preference XML |
| ODM-0211 | Media Settings | Single-line scrollable overlay toolbar |  | switch | Default: false | `overlay_toolbar_single_line_scroll_enabled` | confirmed from APK preference XML |
| ODM-0212 | Media Settings | Show overlay toolbar icon labels |  | switch | Default: true | `overlay_toolbar_labels_enabled` | confirmed from APK preference XML |
| ODM-0213 | Media Settings | Overlay auto-hide delay |  | edit | numeric input; Default: 3; Seconds; minimum enforced in code | `overlay_auto_hide_delay_seconds` | confirmed from APK preference XML |
| ODM-0214 | Media Settings | Overlay gesture area height |  | edit | max length 3; numeric input; Default: 60; Percent of screen height (top area) used for gestures | `overlay_gesture_top_area_percentage` | confirmed from APK preference XML |
| ODM-0215 | Media Settings | Double-tap skip interval |  | action/dialog | Choice of N seconds for double-tap skip | `overlay_seek_step_seconds` | confirmed from APK preference XML |
| ODM-0216 | Media Settings | Touch and hold to seek |  | switch | Touch and hold the left or right third of the player to rewind or fast-forward continuously. It speeds up the longer you hold.; Default: true | `overlay_long_press_seek_enabled` | confirmed from APK preference XML |
| ODM-0217 | Media Settings | Player gesture help |  | action/dialog | Shows gesture help text | `overlay_gesture_guide` | confirmed from APK preference XML |
| ODM-0218 | Media Settings | Subtitle display settings |  | action/dialog | Dialog: text colour, background colour, size %, paddings | `overlay_subtitle_display_settings` | confirmed from APK preference XML |
| ODM-0219 | Media Settings | Video Player Overlay Persist Settings |  | action/dialog | Choose which player settings persist ("%d of %d persisted") | `overlay_persist_settings` | confirmed from APK preference XML |

### Browser settings > Bookmark Settings (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0220 | Bookmark Settings | Show bookmark folders first |  | switch | Default: false | `bookmark_show_folders_first` | confirmed from APK preference XML |
| ODM-0221 | Bookmark Settings | Exclude bookmarks from search suggestion |  | switch | Default: false | `exclude_bookmark_search_sug` | confirmed from APK preference XML |
| ODM-0222 | Bookmark Settings | Allow bookmarklets in search suggestion |  | switch | Default: true | `allow_bookmarklet_search_sug` | confirmed from APK preference XML |
| ODM-0223 | Bookmark Settings | Bookmark item width to be used in bookmark page |  | edit | max length 3; numeric input | `bm_item_width` | confirmed from APK preference XML |
| ODM-0224 | Bookmark Settings | Export bookmarks to backup | تصدير الاشارات المرجعية الى نسخة احتياطية | action/dialog | Action | `export_bookmark` | confirmed from APK preference XML |
| ODM-0225 | Bookmark Settings | Import bookmarks from backup | استيراد الإشارات المرجعية من النسخة الاحتياطية | action/dialog | Action | `import_bookmark` | confirmed from APK preference XML |
| ODM-0226 | Bookmark Settings | Delete all bookmarks | حذف كل الاشارات المرجعية | action/dialog | Action with confirmation | `delete_bookmarks` | confirmed from APK preference XML |

### Browser settings > Display Settings (12)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0227 | Display Settings | Enable dark mode in browser |  | list | Options: Based on theme / Always ON / Always OFF; Default: Based on theme (0) | `webview_dark_mode` | confirmed from APK preference XML |
| ODM-0228 | Display Settings | Disable dark mode in preview dialog | تعطيل الوضع المظلم في معاينة الحوار | switch | Default: false | `ddmpd` | confirmed from APK preference XML |
| ODM-0229 | Display Settings | Swap bookmark and tab drawers | مبادلة الاشارات المرجعية و ادراج التبويب | switch | Default: false | `cb_swapdrawers` | confirmed from APK preference XML |
| ODM-0230 | Display Settings | Hide status bar while browsing | إخفاء شريط الحالة أثناء التصفح | switch | Default: false | `fullScreenOption` | confirmed from APK preference XML |
| ODM-0231 | Display Settings | Force enable zoom in pages which don't support zoom |  | switch | Default: false | `webview_force_zoom` | confirmed from APK preference XML |
| ODM-0232 | Display Settings | Show current tab number along with total tab count |  | switch | Default: false | `sctnb` | confirmed from APK preference XML |
| ODM-0233 | Display Settings | Show page loaded time below tab name |  | switch | Default: true | `splt` | confirmed from APK preference XML |
| ODM-0234 | Display Settings | Full-screen Mode | وضع ملء الشاشة | switch | Default: false | `fullscreen` | confirmed from APK preference XML |
| ODM-0235 | Display Settings | Use wide viewport | استخدام إطار عرض واسع | switch | Recommended; Default: true | `wideViewPort` | confirmed from APK preference XML |
| ODM-0236 | Display Settings | Load pages in overview mode | تحميل الصفحات في نظرة عامة | switch | Recommended; Default: true | `overViewMode` | confirmed from APK preference XML |
| ODM-0237 | Display Settings | Enable text reflow | تفعيل إلتفاف النص | switch | Default: false | `text_reflow` | confirmed from APK preference XML |
| ODM-0238 | Display Settings | Text size | حجم النص | action/dialog | Options: Largest / Large / Normal / Small / Smallest (with live preview dialog) | `text_size` | confirmed from APK preference XML |

### Browser settings > Privacy Settings (18)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0239 | Privacy Settings | Password manager |  | action/dialog | Opens password manager (PIN/biometric) | `password_manager` | confirmed from APK preference XML |
| ODM-0240 | Privacy Settings | Custom DNS settings |  | action/dialog | Opens Custom DNS dialog (DNS / DoT / DoH) | `custom_dns_settings` | confirmed from APK preference XML |
| ODM-0241 | Privacy Settings | Block 3rd Party Cookies | منع ملفات ارتباط الطرف الثالث | switch | Default: false | `third_party` | confirmed from APK preference XML |
| ODM-0242 | Privacy Settings | Ignore ssl errors on websites and continue browsing |  | switch | Default: false | `issle` | confirmed from APK preference XML |
| ODM-0243 | Privacy Settings | Enable secure mode in Incognito browser |  | switch | Default: false | `enable_secure_incognito_mode` | confirmed from APK preference XML |
| ODM-0244 | Privacy Settings | Save form data |  | switch | Recommended; Default: true; Removed on Android 8+ (absent from preference_privacy_o.xml) | `password` | confirmed from APK preference XML |
| ODM-0245 | Privacy Settings | Request 'Save-Data' |  | switch | Default: false | `save_data` | confirmed from APK preference XML |
| ODM-0246 | Privacy Settings | Request 'Do Not Track' | طلب "لا تتبع" | switch | Default: false | `do_not_track` | confirmed from APK preference XML |
| ODM-0247 | Privacy Settings | Remove Identifying Headers | إزالة تحديد الرؤوس | switch | Default: false | `remove_identifying_headers` | confirmed from APK preference XML |
| ODM-0248 | Privacy Settings | Prevent WebRTC leak |  | switch | Blocks WebRTC peer connection APIs in browser pages without disabling Javascript; Default: false | `block_webrtc_leak` | confirmed from APK preference XML |
| ODM-0249 | Privacy Settings | Clear cache on exit | محو ذاكرة التخزين المؤقتة عند الخروج | switch | Default: false | `clear_cache_exit` | confirmed from APK preference XML |
| ODM-0250 | Privacy Settings | Clear history on exit | محو السجل عند الخروج | switch | Default: false | `clear_history_exit` | confirmed from APK preference XML |
| ODM-0251 | Privacy Settings | Clear cookies on exit | محو ملفات الارتباط عند الخروج | switch | Default: false | `clear_cookies_exit` | confirmed from APK preference XML |
| ODM-0252 | Privacy Settings | Clear web storage on exit | محو تخزين الويب عند خروج | switch | Default: false | `clear_webstorage_exit` | confirmed from APK preference XML |
| ODM-0253 | Privacy Settings | Clear Cache | محو الكاش | action/dialog | Action | `clear_cache` | confirmed from APK preference XML |
| ODM-0254 | Privacy Settings | Clear Browser History | محو سجل التصفح | action/dialog | Action with confirmation | `clear_history` | confirmed from APK preference XML |
| ODM-0255 | Privacy Settings | Clear Browser Cookies | محو ملفات تعريف الارتباط | action/dialog | Action with confirmation | `clear_cookies` | confirmed from APK preference XML |
| ODM-0256 | Privacy Settings | Clear Web Storage | محو تخزين الويب | action/dialog | Action | `clear_webstorage` | confirmed from APK preference XML |

### Browser settings > Website permissions (9)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0257 | Website permissions | Camera access |  | list | Options: Block / Always Ask=-1; Default: Always Ask (-1); Allow websites to request Camera permission (normal browser) | `wbcmara` | confirmed from APK preference XML |
| ODM-0258 | Website permissions | Microphone access |  | list | Options: Block / Always Ask=-1; Default: Always Ask (-1); Allow websites to request Microphone permission (normal browser) | `wbmpara` | confirmed from APK preference XML |
| ODM-0259 | Website permissions | Location Access | الوصول موقع | list | Options: Block / Always Ask=-1; Default: Always Ask (-1); Allow websites to request Location permission (normal browser) | `wbloara` | confirmed from APK preference XML |
| ODM-0260 | Website permissions | Camera access (Incognito) |  | list | Options: Block / Always Ask=-1; Default: Block (0); Camera permission in Incognito browser | `wbcmaraig` | confirmed from APK preference XML |
| ODM-0261 | Website permissions | Microphone access (Incognito) |  | list | Options: Block / Always Ask=-1; Default: Block (0); Microphone permission in Incognito browser | `wbmparaig` | confirmed from APK preference XML |
| ODM-0262 | Website permissions | Location Access (Incognito) |  | list | Options: Block / Always Ask=-1; Default: Block (0); Location permission in Incognito browser | `wbloaraig` | confirmed from APK preference XML |
| ODM-0263 | Website permissions | Allow sites to open new windows | السماح للمواقع بالفتح في نوافذ جديدة | switch | Recommended; Default: true | `allow_new_window` | confirmed from APK preference XML |
| ODM-0264 | Website permissions | Allow website to open external apps |  | action/dialog | Options: Always Ask / Allow / Block | `a_o_e_app` | confirmed from APK preference XML |
| ODM-0265 | Website permissions | Allow website to open preview dialog |  | switch | Default: true | `pv_o_a` | confirmed from APK preference XML |

### Browser settings > Accessibility Settings (14)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0266 | Accessibility Settings | Create shortcut | انشاء اختصار | action/dialog | Action: add 1DM+ Browser shortcut to home screen | `create_browser_shortcut` | confirmed from APK preference XML |
| ODM-0267 | Accessibility Settings | Add ... launcher icon in app drawer |  | action/dialog | Add browser / incognito launcher icon in app drawer (enables MainActivityLauncher / IncognitoActivityLauncher) | `add_browser_launcher` | confirmed from APK preference XML |
| ODM-0268 | Accessibility Settings | Move address bar to the bottom |  | switch | Browser needs to be restarted to reflect the change; Default: false | `bottom_address_bar` | confirmed from APK preference XML |
| ODM-0269 | Accessibility Settings | Reverse tab & bookmark drawer list if bottom address bar is enabled |  | switch | Default: true; Depends on: bottom_address_bar | `rtbldbab` | confirmed from APK preference XML |
| ODM-0270 | Accessibility Settings | Translation Settings |  | action/dialog | Opens translation settings dialog | `translation_settings` | confirmed from APK preference XML |
| ODM-0271 | Accessibility Settings | Height percentage used for browser menu |  | edit | max length 2; numeric input | `bmhpct` | confirmed from APK preference XML |
| ODM-0272 | Accessibility Settings | Enable left/right swipe gestures in address bar to switch tabs |  | switch | Default: true | `enable_lr_ges_ab_sw_tabs` | confirmed from APK preference XML |
| ODM-0273 | Accessibility Settings | Shortcuts in address bar |  | action/dialog | Select/reorder shortcut items (count limited by width) | `shortcuts_address_bar` | confirmed from APK preference XML |
| ODM-0274 | Accessibility Settings | Add extra space in address bar icons for people with bigger fingers |  | edit | max length 2; numeric input; Default: 0 | `esabi` | confirmed from APK preference XML |
| ODM-0275 | Accessibility Settings | Shortcut menu strip |  | action/dialog | Opens Shortcut menu strip settings screen | `shortcut_menu_strip` | confirmed from APK preference XML |
| ODM-0276 | Accessibility Settings | Height percentage used in hand mode |  | edit | max length 2; numeric input; Default: 60 | `hand_mode_height_percentage` | confirmed from APK preference XML |
| ODM-0277 | Accessibility Settings | Back button press action in Browser if no url left in back stack of current tab |  | list | Options: Do nothing / Close current tab if no url left in back stack and close browser if no tab left / Close all tabs and exit browser / Remember tabs & Exit Browser / Return to 1DM+; Default: Close current tab if no url left in back stack and close browser if no tab left (1) | `back_button_press` | confirmed from APK preference XML |
| ODM-0278 | Accessibility Settings | Back button long press action in Browser |  | list | Options: Default / Close current tab / Close other tabs / Close all tabs / Close all tabs and exit browser / Remember tabs & Exit Browser / Show url stack / Return to 1DM+ / Reload all tabs / Load all lazy tabs; Default: Default (0) | `back_button_long_press` | confirmed from APK preference XML |
| ODM-0279 | Accessibility Settings | Use old method for long press action in browser because new method doesn't work |  | switch | Default: false | `uomlpab` | confirmed from APK preference XML |

### Browser settings > Advanced Settings (32)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0280 | Advanced Settings | Capture additional file types in Browser media/resource sniffer |  | action/dialog | Dialog: extra extensions and MIME types, "!" prefix to ignore, disable custom sniffing | `additional_file_types_in_sniffer` | confirmed from APK preference XML |
| ODM-0281 | Advanced Settings | Ask before opening new tabs | السؤال قبل فتح علامة تبويب جديدة | switch | Default: false | `ask_new_tabs_open` | confirmed from APK preference XML |
| ODM-0282 | Advanced Settings | Open new tabs in background | فتح النوافذ الجديدة في الخلفية | switch | Default: false | `open_new_tabs_background` | confirmed from APK preference XML |
| ODM-0283 | Advanced Settings | Force enable text selection/copy/paste in pages which don't support them |  | switch | Some websites might require you to use Force context menu (long press) option available in Browser menu; Default: false | `enable_selection_copy_paste` | confirmed from APK preference XML |
| ODM-0284 | Advanced Settings | Popup handling | معالجة النوافذ المنبثقه | list | Options: Default / Always ask (popups only) / Always ask (popups, overlays, javascript links) / Block (popups only) / Block popups + Ask overlays/javascript links / Block all (popups, overlays, javascript links); Default: Always ask (popups, overlays, javascript links) (2) | `popup_handling` | confirmed from APK preference XML |
| ODM-0285 | Advanced Settings | Set bottom margin (dp) |  | action/dialog | Number dialog (dp) | `bsbm` | confirmed from APK preference XML |
| ODM-0286 | Advanced Settings | Show target url in popup message |  | switch | Default: true | `stupm` | confirmed from APK preference XML |
| ODM-0287 | Advanced Settings | Set maximum number of characters for target url shown in the popup/new tab warning dialog | تعيين العدد الأعظم للشخصيات في الرابط المستهدف و المبين في النافذة المنبثقة أو الجديدة | edit | numeric input; Default: 128 | `tumnoc` | confirmed from APK preference XML |
| ODM-0288 | Advanced Settings | Show message when these are blocked: ... |  | action/dialog | Multi-choice: Popup / New Tab / Download / Load url / Open external app / Camera access / Microphone access / Location Access | `smbpndetc` | confirmed from APK preference XML |
| ODM-0289 | Advanced Settings | Make Incognito tab default | تعيين نافذة التصفح المخفي كإفتراضي | switch | Default: false | `incognito_default` | confirmed from APK preference XML |
| ODM-0290 | Advanced Settings | Disable swipe to open drawer in Browser |  | switch | Default: false | `dstodb` | confirmed from APK preference XML |
| ODM-0291 | Advanced Settings | Override system navigation gesture |  | action/dialog | Android 10+ only (preference_advanced_q.xml): left/right edge exclusion height; Android 10+ variant only | `nav_gesture_override` | confirmed from APK preference XML |
| ODM-0292 | Advanced Settings | Show tab closed message when a tab is closed with Undo option |  | switch | Default: false | `show_tab_closed` | confirmed from APK preference XML |
| ODM-0293 | Advanced Settings | Tab closed message duration |  | edit | max length 6; numeric input; Default: 4000; Depends on: show_tab_closed; Milliseconds; minimum enforced in code | `tab_closed_snackbar_duration_ms` | confirmed from APK preference XML |
| ODM-0294 | Advanced Settings | Download link capture behaviour | سلوك التقاط رابط التحميل | switch | After download link is added/started, close current tab and close browser if no tab left; Default: false | `download_link_capture_close_tab` | confirmed from APK preference XML |
| ODM-0295 | Advanced Settings | Use webpage title as file name | استخدم عنوان صفحة الويب كإسم للملف | switch | Use webpage title as file name for captured audio and video files in inbuilt browser; Default: true | `capture_page_title` | confirmed from APK preference XML |
| ODM-0296 | Advanced Settings | Show webpage title in captured file list | عرض اسم صفحة الويب في قائمة الملفات المستخرجة | switch | Default: false | `sptcl` | confirmed from APK preference XML |
| ODM-0297 | Advanced Settings | Enable Cookies | تفعيل ملفات تعريف الارتباط | switch | Recommended; Default: true | `allow_cookies` | confirmed from APK preference XML |
| ODM-0298 | Advanced Settings | Enable Cookies in Incognito Mode | تمكين ملفات الارتباط في وضع التخفي | switch | Default: true | `incognito_cookies` | confirmed from APK preference XML |
| ODM-0299 | Advanced Settings | Restore tabs on start. Incognito tabs will not be restored |  | switch | Default: true | `restore_tabs` | confirmed from APK preference XML |
| ODM-0300 | Advanced Settings | Enable safe browsing | تفعيل التصفح السليم | switch | Default: true | `wbsbe` | confirmed from APK preference XML |
| ODM-0301 | Advanced Settings | Pause Javascript timers when Browser Tab is paused or switched |  | switch | Default: true | `pjstoap` | confirmed from APK preference XML |
| ODM-0302 | Advanced Settings | DRM protected video handling |  | action/dialog | Options: Block / Allow / Always Ask / Ask & save choice in current session for reuse / Ask & save choice in database for reuse | `drm_protected_video_handling` | confirmed from APK preference XML |
| ODM-0303 | Advanced Settings | Text Encoding | ترميز النص | action/dialog | Encodings found in code: ISO-8859-1, UTF-8, GBK, Big5, ISO-2022-JP, EUC-JP, EUC-KR | `text_encoding` | confirmed from APK preference XML |
| ODM-0304 | Advanced Settings | Rendering Mode | وضع التقديم | action/dialog | Options: Normal / Inverted / Grayscale / Inverted Grayscale / Increase Contrast | `rendering_mode` | confirmed from APK preference XML |
| ODM-0305 | Advanced Settings | URL Box Contents | محتويات صندوق العناوين | action/dialog | Options: Domain / URL / Title / URL without http/https/www / Domain without http/https/www | `url_contents` | confirmed from APK preference XML |
| ODM-0306 | Advanced Settings | Set directory for saving web pages | تعيين مكان حفظ صفحات الويب | action/dialog | Folder picker | `wbpsf` | confirmed from APK preference XML |
| ODM-0307 | Advanced Settings | If possible use webpage title as file name while saving webpages |  | switch | Default: true | `uwtaffsp` | confirmed from APK preference XML |
| ODM-0308 | Advanced Settings | Enable old preview url style | تفغيل إعادة معاينة الرابط | switch | Default: false | `eodpus` | confirmed from APK preference XML |
| ODM-0309 | Advanced Settings | Set website domain to app mapping |  | action/dialog | Opens Domain to app mapping screen | `swdtamap` | confirmed from APK preference XML |
| ODM-0310 | Advanced Settings | Skip ad blocker scriptlets in Cloudflare challenge frames |  | switch | Default: true | `sasicf` | confirmed from APK preference XML |
| ODM-0311 | Advanced Settings | Enable WebView debugging |  | switch | Default: false | `webview_debugging_enabled` | confirmed from APK preference XML |

### Custom theme editor (38)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0312 | Colours | Accent color | اللون الثانوي | color | Set the accent color of the app | `accent_color_title` | confirmed from strings |
| ODM-0313 | Colours | Add link menu color | لون قائمة إضافة الرابط | color | Set the color of add link floating menu | `add_link_menu_color_title` | confirmed from strings |
| ODM-0314 | Colours | Background color (Window) | لون الخلفية(النافذة ) | color | Set the color of background window | `background_color_title` | confirmed from strings |
| ODM-0315 | Colours | Background color (Dialog) |  | color | Set the color of dialog background | `background_dialog_color_title` | confirmed from strings |
| ODM-0316 | Colours | Background color (Popup menu) | لون الخلفية(القائمة المنبثقة ) | color | Set the color of popup menu background | `background_popup_color_title` | confirmed from strings |
| ODM-0317 | Colours | Browser address bar focus overlay color |  | color | Set the color of background overlay when address bar is in focus | `browser_address_bar_focus_overlay_color_title` | confirmed from strings |
| ODM-0318 | Colours | Browser address bar inner background color |  | color | Set the color of address bar inner background | `browser_address_bar_inner_background_color_title` | confirmed from strings |
| ODM-0319 | Colours | Browser page loading progress color |  | color | Set the color of progress bar used for displaying page loading status | `browser_address_bar_progress_color_title` | confirmed from strings |
| ODM-0320 | Colours | Browser current tab selection color |  | color | Set the browser current tab selection color | `browser_current_tab_selection_color_title` | confirmed from strings |
| ODM-0321 | Colours | From clipboard menu color | من لون قائمة الحافظة | color | Set the color of from clipboard floating menu | `clipboard_menu_color_title` | confirmed from strings |
| ODM-0322 | Colours | List divider color | لون حاجز القائمة | color | Set the row divider color in lists | `divider_color_title` | confirmed from strings |
| ODM-0323 | Colours | EditText color | لون تحرير النص | color | Set the edit text color of the app | `edittext_color_title` | confirmed from strings |
| ODM-0324 | Colours | Floating action button color |  | color | Set the color of the floating action button | `fab_color_title` | confirmed from strings |
| ODM-0325 | Colours | Failure text color | لون نص الفشل | color | Set the failure text color | `failure_color_title` | confirmed from strings |
| ODM-0326 | Colours | Icon color | لون الايقونه | color | Set color of icons | `icon_color_title` | confirmed from strings |
| ODM-0327 | Colours | Import from file menu color | استيراد من ملف لون القائمة | color | Set the color of import from text file floating menu | `import_text_menu_color_title` | confirmed from strings |
| ODM-0328 | Colours | Navigation bar color |  | color | Set the color of navigation bar at the bottom | `navigation_bar_color_title` | confirmed from strings |
| ODM-0329 | Colours | Floating menu overlay color | لون قائمة التراكيب العائمة | color | Set the color of floating menu overlay | `overlay_color_title` | confirmed from strings |
| ODM-0330 | Colours | Popup menu icon color |  | color | Set the color of popup menu icon | `popup_icon_color_title` | confirmed from strings |
| ODM-0331 | Colours | Popup menu text color | لون خط القائمة المنبثقة | color | Set the color of popup menu text | `popup_text_color_title` | confirmed from strings |
| ODM-0332 | Colours | Primary color | اللون أساسي | color | Set the primary color of the app | `primary_color_title` | confirmed from strings |
| ODM-0333 | Colours | Progress view background color |  | color | Set the progress view background color | `progressview_background_color_title` | confirmed from strings |
| ODM-0334 | Colours | Progress view color (Error) | لون عرض التقدم(الخطأ ) | color | Set the progress view error color | `progressview_error_color_title` | confirmed from strings |
| ODM-0335 | Colours | Progress view color (Finished) |  | color | Set the progress view color for finished downloads | `progressview_finish_color_title` | confirmed from strings |
| ODM-0336 | Colours | Progress view color (Normal) | لون عرض التقدم(عادي ) | color | Set the progress view color | `progressview_normal_color_title` | confirmed from strings |
| ODM-0337 | Colours | Progress view color (Paused/Stopped) | لون عرض التقدم (متوقف مؤقتاً/متوقف) | color | Set the progress view color for paused/stopped downloads | `progressview_pause_color_title` | confirmed from strings |
| ODM-0338 | Colours | Progress view color (Selection) | لون عرض التقدم(التحديد ) | color | Set the progress view selection color | `progressview_selection_color_title` | confirmed from strings |
| ODM-0339 | Colours | Progress view color (Text) | لون عرص التقدم(الخط ) | color | Set the text color of progress view | `progressview_text_color_title` | confirmed from strings |
| ODM-0340 | Colours | Status bar color |  | color | Set the color of status bar | `status_bar_color_title` | confirmed from strings |
| ODM-0341 | Colours | Success text color | لون نص النجاح | color | Set the success text color | `success_color_title` | confirmed from strings |
| ODM-0342 | Colours | Tab active color | لون التبويب النشط | color | Set text color of active tab | `tab_active_text_color_title` | confirmed from strings |
| ODM-0343 | Colours | Tab inactive color | لون التبويب غير النشط | color | Set text color of inactive tab | `tab_inactive_text_color_title` | confirmed from strings |
| ODM-0344 | Colours | Tab selection color | لون تحديد التبويب | color | Set the tab selection color | `tab_selection_color_title` | confirmed from strings |
| ODM-0345 | Colours | Text color | لون النص | color | Set the text color of the app | `text_color_title` | confirmed from strings |
| ODM-0346 | Colours | Toolbar color | لون شريط الادوات | color | Set the color of toolbar | `toolbar_color_title` | confirmed from strings |
| ODM-0347 | Colours | Toolbar text color | لون خط شريط الادوات | color | Set the text color of toolbar | `toolbar_text_color_title` | confirmed from strings |
| ODM-0348 | Colours | VPN state text color | لون نص حالة الشبكة الافتراضية | color | Set the VPN connection state text color | `vpn_offer_color_title` | confirmed from strings |
| ODM-1259 | Themes | Custom theme | سمة مخصصة | screen | Custom Light / Custom Dark theme editor (ColorSelection) with search, reset, export, import, share, submit, download themes, live preview | `activity_color_selection; menu_custom_theme` | confirmed from APK layout/menu XML |

### Captured file row menu (browser) (11)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0349 | Actions | Stream | البث | menu action | hidden by default, shown contextually | `captured_download_row#action_stream` | confirmed from APK layout/menu XML |
| ODM-0350 | Actions | Stream | البث | menu action | hidden by default, shown contextually | `captured_download_row#action_stream_audio` | confirmed from APK layout/menu XML |
| ODM-0351 | Actions | Preview | معاينة | menu action | hidden by default, shown contextually | `captured_download_row#action_preview` | confirmed from APK layout/menu XML |
| ODM-0352 | Actions | Preview | معاينة | menu action | hidden by default, shown contextually | `captured_download_row#action_preview_audio` | confirmed from APK layout/menu XML |
| ODM-0353 | Actions | Download | تحميل | menu action | Menu action | `captured_download_row#action_download` | confirmed from APK layout/menu XML |
| ODM-0354 | Actions | Remove link | ازالة الرابط | menu action | Menu action | `captured_download_row#action_delete` | confirmed from APK layout/menu XML |
| ODM-0355 | Actions | Copy download link | نسخ رابط التحميل | menu action | Menu action | `captured_download_row#action_copy_link` | confirmed from APK layout/menu XML |
| ODM-0356 | Actions | Share link |  | menu action | Menu action | `captured_download_row#action_share_link` | confirmed from APK layout/menu XML |
| ODM-0357 | Actions | Show download link | إظهار رابط التحميل | menu action | Menu action | `captured_download_row#action_show_link` | confirmed from APK layout/menu XML |
| ODM-0358 | Actions | Search by image |  | menu action | hidden by default, shown contextually | `captured_download_row#action_search_by_image` | confirmed from APK layout/menu XML |
| ODM-0359 | Actions | Search by image in background |  | menu action | hidden by default, shown contextually | `captured_download_row#action_search_by_image_background` | confirmed from APK layout/menu XML |

### Folder picker menu (10)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0360 | Actions | File Chooser | اختيار الملفات | menu action | hidden by default, shown contextually | `folder_picker#action_file_chooser` | confirmed from APK layout/menu XML |
| ODM-0361 | Actions | Search | بحث | menu action | Menu action | `folder_picker#action_search` | confirmed from APK layout/menu XML |
| ODM-0362 | Actions | Sort | الترتيب | menu action | Opens sort submenu | `folder_picker#action_sort` | confirmed from APK layout/menu XML |
| ODM-0363 | Sort | Sort: Date desc | التاريخ تنازلي | menu option | Sort option | `folder_picker#date_desc` | confirmed from APK layout/menu XML |
| ODM-0364 | Sort | Sort: Date asc | التاريخ تصاعدي | menu option | Sort option | `folder_picker#date_asc` | confirmed from APK layout/menu XML |
| ODM-0365 | Sort | Sort: Name desc | الاسم تنازلي | menu option | Sort option | `folder_picker#name_desc` | confirmed from APK layout/menu XML |
| ODM-0366 | Sort | Sort: Name asc | الاسم تصاعدي | menu option | Sort option | `folder_picker#name_asc` | confirmed from APK layout/menu XML |
| ODM-0367 | Sort | Sort: Size desc | الحجم تنازلي | menu option | Sort option | `folder_picker#size_desc` | confirmed from APK layout/menu XML |
| ODM-0368 | Sort | Sort: Size asc | الحجم تصاعدي | menu option | Sort option | `folder_picker#size_asc` | confirmed from APK layout/menu XML |
| ODM-0369 | Actions | Create folder | أنشئ مجلد | menu action | hidden by default, shown contextually | `folder_picker#action_create_folder` | confirmed from APK layout/menu XML |

### Hosts management menu (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0370 | Actions | Hosts sources |  | menu action | Menu action | `host_management#action_hosts_sources` | confirmed from APK layout/menu XML |
| ODM-0371 | Actions | Manage whitelist |  | menu action | Menu action | `host_management#action_manage_whitelist` | confirmed from APK layout/menu XML |
| ODM-0372 | Actions | Use hosts entry to block entire website |  | menu action | checkable | `host_management#action_use_hosts_to_block_website` | confirmed from APK layout/menu XML |
| ODM-0373 | Actions | Disable default hosts file | تعطيل ملف المضيف الافتراضي | menu action | checkable | `host_management#action_disable_default_hosts_file` | confirmed from APK layout/menu XML |
| ODM-0374 | Actions | Download and rebuild hosts |  | menu action | Menu action | `host_management#action_download_rebuild_hosts` | confirmed from APK layout/menu XML |
| ODM-0375 | Actions | Auto download and rebuild hosts every %s days |  | menu action | Checkable/auto interval in days | `host_management#action_download_rebuild_hosts_auto` | confirmed from APK layout/menu XML |
| ODM-0376 | Actions | Help | مساعدة | menu action | Menu action | `host_management#action_help` | confirmed from APK layout/menu XML |

### Hosts sources menu (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0377 | Actions | Add | اضافة | menu action | Menu action | `hosts_sources#action_add_host` | confirmed from APK layout/menu XML |

### Hosts whitelist menu (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0378 | Actions | Search | بحث | menu action | Menu action | `hosts_whitelist_sources#action_search` | confirmed from APK layout/menu XML |
| ODM-0379 | Actions | Delete all | حذف الكل | menu action | Menu action | `hosts_whitelist_sources#action_delete_all` | confirmed from APK layout/menu XML |
| ODM-0380 | Actions | Import from text file | استيراد من ملف نصي | menu action | Menu action | `hosts_whitelist_sources#action_import` | confirmed from APK layout/menu XML |
| ODM-0381 | Actions | Export to a text file |  | menu action | Menu action | `hosts_whitelist_sources#action_export` | confirmed from APK layout/menu XML |

### Browser menu (65)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0382 | Actions | Download count | عدد التنزيلات | menu action | Toolbar badge with number of captured downloadable files; opens captured files list | `incognito#action_download_count` | confirmed from APK layout/menu XML |
| ODM-0383 | Actions | New Tab | علامة تبويب جديدة | menu action | Menu action | `incognito#action_new_tab` | confirmed from APK layout/menu XML |
| ODM-0384 | Actions | Switch to Incognito |  | menu action | Menu action | `incognito#action_switch_tab` | confirmed from APK layout/menu XML |
| ODM-0385 | Actions | Exit Browser | إغلاق المتصفح | menu action | Menu action | `incognito#action_exit_browser` | confirmed from APK layout/menu XML |
| ODM-0386 | Actions | Use proxy | استخدام البروكسي | menu action | checkable; Checkable: route browser traffic through configured proxy | `incognito#action_use_proxy` | confirmed from APK layout/menu XML |
| ODM-0387 | Actions | Block Ads | منع الإعلانات | menu action | checkable; Checkable: ad blocking on/off | `incognito#action_disable_ads` | confirmed from APK layout/menu XML |
| ODM-0388 | Actions | Add domain to whitelist |  | menu action | hidden by default, shown contextually | `incognito#action_add_domain_whitelist` | confirmed from APK layout/menu XML |
| ODM-0389 | Actions | Remove domain from whitelist |  | menu action | hidden by default, shown contextually | `incognito#action_remove_domain_whitelist` | confirmed from APK layout/menu XML |
| ODM-0390 | Actions | Capture audio/video | التقاط الصوت/الفيديو | menu action | checkable; Checkable: media sniffer on/off | `incognito#action_capture_audio_video` | confirmed from APK layout/menu XML |
| ODM-0391 | Actions | Grabber | التقاط | menu action | Menu action | `incognito#action_grabber` | confirmed from APK layout/menu XML |
| ODM-0392 | Actions | History | السجل | menu action | Menu action | `incognito#action_history` | confirmed from APK layout/menu XML |
| ODM-0393 | Actions | Print page |  | menu action | Menu action | `incognito#action_print_page` | confirmed from APK layout/menu XML |
| ODM-0394 | Actions | Bookmarks | العلامات المرجعية | menu action | Menu action | `incognito#action_bookmarks` | confirmed from APK layout/menu XML |
| ODM-0395 | Actions | Share | مشاركة | menu action | Menu action | `incognito#action_share` | confirmed from APK layout/menu XML |
| ODM-0396 | Actions | Find in Page | البحث في الصفحة | menu action | Menu action | `incognito#action_find` | confirmed from APK layout/menu XML |
| ODM-0397 | Actions | Request desktop site | اطلب موقع سطح مكتب | menu action | checkable | `incognito#action_desktop` | confirmed from APK layout/menu XML |
| ODM-0398 | Actions | Enable JavaScript | تفعيل الجافا | menu action | checkable; Checkable per session | `incognito#action_enable_javascript` | confirmed from APK layout/menu XML |
| ODM-0399 | Actions | Reader Mode | وضع القارئ | menu action | Menu action | `incognito#action_reading_mode` | confirmed from APK layout/menu XML |
| ODM-0400 | Actions | Return to 1DM+ | العودة الى مدير التنزيل | menu action | Menu action | `main#action_return_idm` | confirmed from APK layout/menu XML |
| ODM-0401 | Actions | Remember tabs & Exit Browser |  | menu action | Menu action | `main#action_remember_tabs_exit_browser` | confirmed from APK layout/menu XML |
| ODM-0402 | Actions | Login using external browser |  | menu action | Cookie import flow through an external browser | `main#action_external_login` | confirmed from APK layout/menu XML |
| ODM-0403 | Actions | Clear browsing data | محو بيانات التصفح | menu action | Menu action | `main#action_clear_browsing_data` | confirmed from APK layout/menu XML |
| ODM-0404 | Actions | View page source | اظهار مصدر الصفحة | menu action | Menu action | `main#action_view_source` | confirmed from APK layout/menu XML |
| ODM-0405 | Actions | View page source with |  | menu action | Open page source in an external viewer/app | `main#action_view_source_with` | confirmed from APK layout/menu XML |
| ODM-0406 | Actions | Save page | حفظ الصفحة | menu action | Menu action | `main#action_save_page` | confirmed from APK layout/menu XML |
| ODM-0407 | Actions | Saved pages | الصفحات المحفوظة | menu action | Menu action | `main#action_saved_pages` | confirmed from APK layout/menu XML |
| ODM-0408 | Actions | Copy link | نسخ الرابط | menu action | Menu action | `main#action_copy` | confirmed from APK layout/menu XML |
| ODM-0409 | Actions | Add to Homescreen | إضافة إلى الشاشة الرئيسية | menu action | Menu action | `main#action_add_to_homescreen` | confirmed from APK layout/menu XML |
| ODM-0410 | Actions | Add to Shortcuts |  | menu action | Menu action | `main#action_add_to_shortcuts` | confirmed from APK layout/menu XML |
| ODM-0411 | Actions | Force context menu (long press) |  | menu action | hidden by default, shown contextually | `main#action_enable_context_menu` | confirmed from APK layout/menu XML |
| ODM-0412 | Actions | Add Bookmark | إضافة إلى العلامات المرجعية | menu action | Menu action | `main#action_add_bookmark` | confirmed from APK layout/menu XML |
| ODM-0413 | Actions | About | حول التطبيق | menu action | Menu action | `main#action_about` | confirmed from APK layout/menu XML |
| ODM-0414 | Actions | Hosts & filters |  | menu action | hidden by default, shown contextually | `main#action_hosts_management` | confirmed from APK layout/menu XML |
| ODM-0415 | Actions | Scan QR code |  | menu action | hidden by default, shown contextually | `main#action_scan_qr_code` | confirmed from APK layout/menu XML |
| ODM-0416 | Actions | Settings | الإعدادات | menu action | Menu action | `main#action_settings` | confirmed from APK layout/menu XML |
| ODM-0417 | Actions | Clone Tab |  | menu action | hidden by default, shown contextually | `main#action_clone_tab` | confirmed from APK layout/menu XML |
| ODM-0418 | Actions | Read webpage aloud |  | menu action | hidden by default, shown contextually | `main#action_read_webpage_aloud` | confirmed from APK layout/menu XML |
| ODM-0419 | Actions | Open tab for all links available in clipboard |  | menu action | hidden by default, shown contextually | `main#action_open_from_clipboard` | confirmed from APK layout/menu XML |
| ODM-0420 | Actions | Site settings |  | menu action | hidden by default, shown contextually | `main#action_site_settings` | confirmed from APK layout/menu XML |
| ODM-0421 | Actions | Remember tabs & Exit app |  | menu action | hidden by default, shown contextually | `main#action_remember_tabs_exit_app` | confirmed from APK layout/menu XML |
| ODM-0422 | Actions | Exit app |  | menu action | hidden by default, shown contextually | `main#action_exit_app` | confirmed from APK layout/menu XML |
| ODM-0423 | Actions | View Page Resources |  | menu action | hidden by default, shown contextually | `main#action_view_page_resources` | confirmed from APK layout/menu XML |
| ODM-0424 | Actions | Open in App |  | menu action | hidden by default, shown contextually | `main#action_open_in_app` | confirmed from APK layout/menu XML |
| ODM-0425 | Actions | Block Images | حظر الصور | menu action | hidden by default, shown contextually | `main#action_block_images` | confirmed from APK layout/menu XML |
| ODM-0426 | Actions | Ask before opening new tabs | السؤال قبل فتح علامة تبويب جديدة | menu action | hidden by default, shown contextually | `main#action_ask_new_tabs_open` | confirmed from APK layout/menu XML |
| ODM-0427 | Actions | Save open tabs and restore on next launch | احفظ النوافذ و استرجاعها عند اعادة التشغيل | menu action | hidden by default, shown contextually | `main#action_save_open_tabs` | confirmed from APK layout/menu XML |
| ODM-0428 | Actions | Dark mode |  | menu action | hidden by default, shown contextually | `main#action_dark_mode` | confirmed from APK layout/menu XML |
| ODM-0429 | Actions | View all page sources with |  | menu action | hidden by default, shown contextually | `main#action_view_all_page_sources` | confirmed from APK layout/menu XML |
| ODM-0430 | Actions | Share link to browser |  | menu action | hidden by default, shown contextually | `main#action_share_link_browser` | confirmed from APK layout/menu XML |
| ODM-0431 | Actions | Bookmark all tabs |  | menu action | hidden by default, shown contextually | `main#action_add_bookmark_all_tabs` | confirmed from APK layout/menu XML |
| ODM-0432 | Actions | Clear website data |  | menu action | Menu action | `main#action_clear_website_data` | confirmed from APK layout/menu XML |
| ODM-0433 | Actions | Copy all tab links |  | menu action | hidden by default, shown contextually | `main#action_copy_all_tab_links` | confirmed from APK layout/menu XML |
| ODM-0434 | Actions | Import cookies |  | menu action | hidden by default, shown contextually | `main#action_import_cookies` | confirmed from APK layout/menu XML |
| ODM-0435 | Actions | Captured links |  | menu action | hidden by default, shown contextually | `main#captured_links` | confirmed from APK layout/menu XML |
| ODM-0436 | Actions | Fix cloudflare issue |  | menu action | hidden by default, shown contextually | `main#fix_cloudflare_issue` | confirmed from APK layout/menu XML |
| ODM-0437 | Actions | Connect custom DNS |  | menu action | hidden by default, shown contextually | `main#connect_custom_dns` | confirmed from APK layout/menu XML |
| ODM-0438 | Actions | Disconnect custom DNS |  | menu action | hidden by default, shown contextually | `main#disconnect_custom_dns` | confirmed from APK layout/menu XML |
| ODM-0439 | Actions | Userscripts |  | menu action | hidden by default, shown contextually | `main#action_userscripts` | confirmed from APK layout/menu XML |
| ODM-0440 | Actions | Translate page |  | menu action | hidden by default, shown contextually | `main#action_translate_page` | confirmed from APK layout/menu XML |
| ODM-0441 | Actions | Password manager |  | menu action | hidden by default, shown contextually | `main#action_password_manager` | confirmed from APK layout/menu XML |
| ODM-0442 | Actions | Hide element |  | menu action | hidden by default, shown contextually | `main#action_hide_element` | confirmed from APK layout/menu XML |
| ODM-0443 | Actions | Force video fullscreen |  | menu action | hidden by default, shown contextually | `main#action_force_video_fullscreen` | confirmed from APK layout/menu XML |
| ODM-0444 | Actions | Enter picture-in-picture |  | menu action | hidden by default, shown contextually | `main#action_enter_pip` | confirmed from APK layout/menu XML |
| ODM-0445 | Actions | Background play |  | menu action | hidden by default, shown contextually | `main#action_background_play` | confirmed from APK layout/menu XML |
| ODM-1147 | Menu | Select/Reorder menu items |  | screen | Select/Reorder browser menu items | `select_reorder_menu_items` | confirmed from strings |

### Main screen toolbar / overflow menu (52)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0446 | Actions | Search | بحث | menu action | Menu action | `main_menu_idm#action_search` | confirmed from APK layout/menu XML |
| ODM-0447 | Actions | Sort | الترتيب | menu action | Opens sort submenu | `main_menu_idm#action_sort` | confirmed from APK layout/menu XML |
| ODM-0448 | Sort | Sort: Date desc | التاريخ تنازلي | menu option | Sort option | `main_menu_idm#date_desc` | confirmed from APK layout/menu XML |
| ODM-0449 | Sort | Sort: Date asc | التاريخ تصاعدي | menu option | Sort option | `main_menu_idm#date_asc` | confirmed from APK layout/menu XML |
| ODM-0450 | Sort | Sort: Name desc | الاسم تنازلي | menu option | Sort option | `main_menu_idm#name_desc` | confirmed from APK layout/menu XML |
| ODM-0451 | Sort | Sort: Name asc | الاسم تصاعدي | menu option | Sort option | `main_menu_idm#name_asc` | confirmed from APK layout/menu XML |
| ODM-0452 | Sort | Sort: Size desc | الحجم تنازلي | menu option | Sort option | `main_menu_idm#size_desc` | confirmed from APK layout/menu XML |
| ODM-0453 | Sort | Sort: Size asc | الحجم تصاعدي | menu option | Sort option | `main_menu_idm#size_asc` | confirmed from APK layout/menu XML |
| ODM-0454 | Sort | Sort: Custom | مخصص | menu option | Sort option; Custom (manual) order - enables Move up / Move down | `main_menu_idm#custom` | confirmed from APK layout/menu XML |
| ODM-0455 | Actions | Browser | المتصفح | menu action | Menu action | `main_menu_idm#action_open_browser` | confirmed from APK layout/menu XML |
| ODM-0456 | Actions | Add torrent | إضافة تورنت | menu action | Menu action | `main_menu_idm#action_add_torrent` | confirmed from APK layout/menu XML |
| ODM-0457 | Actions | Action | إجراء | menu action | Menu action | `main_menu_idm#action_action` | confirmed from APK layout/menu XML |
| ODM-0458 | Actions | Start all | بدء الكل | menu action | Menu action | `main_menu_idm#action_start_all` | confirmed from APK layout/menu XML |
| ODM-0459 | Actions | Pause all | ايقاف مؤقت للكل | menu action | Menu action | `main_menu_idm#action_pause_all` | confirmed from APK layout/menu XML |
| ODM-0460 | Actions | Select all | تحديد الكل | menu action | Menu action | `main_menu_idm#action_select_all` | confirmed from APK layout/menu XML |
| ODM-0461 | Actions | Remove all | إزالة الكل | menu action | Menu action | `main_menu_idm#action_remove_all` | confirmed from APK layout/menu XML |
| ODM-0462 | Actions | Remove all finished | ازالة كل المنتهي | menu action | Menu action | `main_menu_idm#action_remove_all_finished` | confirmed from APK layout/menu XML |
| ODM-0463 | Actions | Remove leftover part files |  | menu action | Deletes leftover part/temp files after confirmation | `main_menu_idm#action_remove_part_files` | confirmed from APK layout/menu XML |
| ODM-0464 | Actions | Import download (exported in 1DM download format) |  | menu action | Menu action | `main_menu_idm#action_import_download` | confirmed from APK layout/menu XML |
| ODM-0465 | Actions | Other stuffs | إجراءات اخرى | menu action | Menu action | `main_menu_idm#action_other_stuffs` | confirmed from APK layout/menu XML |
| ODM-0466 | Actions | Preview video | معاينة الفيديو | menu action | Menu action | `main_menu_idm#action_preview` | confirmed from APK layout/menu XML |
| ODM-0467 | Actions | Batch download | التحميل الدفعي | menu action | Menu action | `main_menu_idm#action_batch_download` | confirmed from APK layout/menu XML |
| ODM-0468 | Actions | Export download links | تصدير روابط التحميل | menu action | Menu action | `main_menu_idm#action_export_links` | confirmed from APK layout/menu XML |
| ODM-0469 | Actions | Clear inactive notifications | محو الإشعارات غير النشطة | menu action | Menu action | `main_menu_idm#action_clear_notification` | confirmed from APK layout/menu XML |
| ODM-0470 | Actions | Password manager |  | menu action | Menu action | `main_menu_idm#action_view_saved_passwords` | confirmed from APK layout/menu XML |
| ODM-0471 | Actions | Limit number of parts for domains |  | menu action | Menu action | `main_menu_idm#action_domain_part_limit` | confirmed from APK layout/menu XML |
| ODM-0472 | Actions | Website download limit | حد تنزيل موقع الويب | menu action | Menu action | `main_menu_idm#action_website_limit` | confirmed from APK layout/menu XML |
| ODM-0473 | Actions | Storage info | معلومات التخزين | menu action | Menu action | `main_menu_idm#action_storage_info` | confirmed from APK layout/menu XML |
| ODM-0474 | Actions | Capture app log |  | menu action | Menu action | `main_menu_idm#action_capture_app_log` | confirmed from APK layout/menu XML |
| ODM-0475 | Actions | Clear %s data & cache |  | menu action | Menu action | `main_menu_idm#action_clear_data` | confirmed from APK layout/menu XML |
| ODM-0476 | Actions | Download theme | تحميل السمة | menu action | Menu action | `main_menu_idm#action_download_theme` | confirmed from APK layout/menu XML |
| ODM-0477 | Actions | Download Location | موقع التحميلات | menu action | Menu action | `main_menu_idm#action_change_download_location` | confirmed from APK layout/menu XML |
| ODM-0478 | Actions | Manage adblock hosts & filters |  | menu action | Menu action | `main_menu_idm#action_manage_adblocker` | confirmed from APK layout/menu XML |
| ODM-0479 | Actions | Grabber | التقاط | menu action | Menu action | `main_menu_idm#action_grabber` | confirmed from APK layout/menu XML |
| ODM-0480 | Actions | Update app | تحديث التطبيق | menu action | hidden by default, shown contextually; Shown when an update is available | `main_menu_idm#action_update_app` | confirmed from APK layout/menu XML |
| ODM-0481 | Actions | Disable battery optimization | تعطيل تحسين البطارية | menu action | hidden by default, shown contextually | `main_menu_idm#action_disable_battery_optimization` | confirmed from APK layout/menu XML |
| ODM-0482 | Actions | Data usage limit |  | menu action | hidden by default, shown contextually; Opens data usage limit dialog (hidden unless supported) | `main_menu_idm#action_data_usage_limit` | confirmed from APK layout/menu XML |
| ODM-0483 | Actions | Settings search |  | menu action | Menu action | `main_menu_idm#action_settings_search` | confirmed from APK layout/menu XML |
| ODM-0484 | Actions | Help | مساعدة | menu action | Menu action | `main_menu_idm#action_help` | confirmed from APK layout/menu XML |
| ODM-0485 | Actions | FAQs | الأسئلة الأكثر شيوعًا | menu action | Menu action | `main_menu_idm#action_faq` | confirmed from APK layout/menu XML |
| ODM-0486 | Actions | Watch Tutorial | مشاهدة البرنامج التعليمي | menu action | Menu action | `main_menu_idm#action_tutorial` | confirmed from APK layout/menu XML |
| ODM-0487 | Actions | Scheduler not working | الجدولة لا تعمل | menu action | Menu action | `main_menu_idm#action_scheduler_not_working` | confirmed from APK layout/menu XML |
| ODM-0488 | Actions | Fix background downloading issue | اصلاح التحميل في الخلفية | menu action | Menu action | `main_menu_idm#action_suggestion` | confirmed from APK layout/menu XML |
| ODM-0489 | Actions | Backup & Restore |  | menu action | Menu action | `main_menu_idm#action_backup_restore` | confirmed from APK layout/menu XML |
| ODM-0490 | Actions | Save tokens |  | menu action | hidden by default, shown contextually; Save site tokens (hidden unless relevant) | `main_menu_idm#action_save_tokens` | confirmed from APK layout/menu XML |
| ODM-0491 | Actions | Give Folder permission |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_give_folder_permission` | confirmed from APK layout/menu XML |
| ODM-0492 | Actions | Export data |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_export_settings` | confirmed from APK layout/menu XML |
| ODM-0493 | Actions | Import data |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_import_settings` | confirmed from APK layout/menu XML |
| ODM-0494 | Actions | Manage open tabs |  | menu action | Menu action | `main_menu_idm#action_manage_tabs` | confirmed from APK layout/menu XML |
| ODM-0495 | Actions | Submit feedback/report issue |  | menu action | Menu action | `main_menu_idm#action_submit_feedback` | confirmed from APK layout/menu XML |
| ODM-0496 | Actions | Join our Reddit community |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_reddit` | confirmed from APK layout/menu XML |
| ODM-0497 | Actions | About | حول التطبيق | menu action | Menu action | `main_menu_idm#action_about` | confirmed from APK layout/menu XML |

### Download row context menu (33)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0498 | Actions | Resume | استئناف | menu action | Menu action | `main_menu_idm#action_resume` | confirmed from APK layout/menu XML |
| ODM-0499 | Actions | Remove | ازالة | menu action | Menu action | `main_menu_idm#action_remove` | confirmed from APK layout/menu XML |
| ODM-0500 | Actions | Move up | تحريك للأعلى | menu action | Menu action | `main_menu_idm#action_up` | confirmed from APK layout/menu XML |
| ODM-0501 | Actions | Move down | تحريك للاسفل | menu action | Menu action | `main_menu_idm#action_down` | confirmed from APK layout/menu XML |
| ODM-0502 | Actions | Select all | تحديد الكل | menu action | hidden by default, shown contextually | `main_menu_idm#action_select_all_2` | confirmed from APK layout/menu XML |
| ODM-0503 | Actions | Decrypt file |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_decrypt` | confirmed from APK layout/menu XML |
| ODM-0504 | Actions | Merge file |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_merge` | confirmed from APK layout/menu XML |
| ODM-0505 | Actions | Merge files on ... |  | menu action | hidden by default, shown contextually; Merge files on Phone storage (when SD card merge fails) | `main_menu_idm#action_merge_phone_storage` | confirmed from APK layout/menu XML |
| ODM-0506 | Actions | Force file merge |  | menu action | hidden by default, shown contextually; Skip missing parts and merge | `main_menu_idm#action_force_merge` | confirmed from APK layout/menu XML |
| ODM-0507 | Actions | Merge audio and video |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_merge_audio_video` | confirmed from APK layout/menu XML |
| ODM-0508 | Actions | Open | فتح | menu action | hidden by default, shown contextually | `main_menu_idm#action_open` | confirmed from APK layout/menu XML |
| ODM-0509 | Actions | Share | مشاركة | menu action | hidden by default, shown contextually | `main_menu_idm#action_share` | confirmed from APK layout/menu XML |
| ODM-0510 | Actions | Open folder |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_open_folder` | confirmed from APK layout/menu XML |
| ODM-0511 | Actions | Seed | توزيع | menu action | hidden by default, shown contextually | `main_menu_idm#action_seed` | confirmed from APK layout/menu XML |
| ODM-0512 | Actions | Torrent details | تفاصيل التورنت | menu action | hidden by default, shown contextually | `main_menu_idm#action_view_torrent_details` | confirmed from APK layout/menu XML |
| ODM-0513 | Actions | Force recheck | إجبار إعادة التحقق | menu action | hidden by default, shown contextually | `main_menu_idm#action_force_recheck` | confirmed from APK layout/menu XML |
| ODM-0514 | Actions | Force start | بدء إجباري | menu action | hidden by default, shown contextually | `main_menu_idm#action_force_start` | confirmed from APK layout/menu XML |
| ODM-0515 | Actions | Login to ... account |  | menu action | hidden by default, shown contextually; Login to <site> account (site-specific, e.g. Mega / Google Drive) | `main_menu_idm#action_login` | confirmed from APK layout/menu XML |
| ODM-0516 | Actions | Create ... account |  | menu action | hidden by default, shown contextually; Create <site> account | `main_menu_idm#action_register` | confirmed from APK layout/menu XML |
| ODM-0517 | Actions | Refresh link | تجديد الرابط | menu action | Fetch a fresh URL for an expired link (keeps downloaded data) | `main_menu_idm#action_refresh` | confirmed from APK layout/menu XML |
| ODM-0518 | Actions | Refresh link in browser | تجديد الرابط في المتصفح | menu action | Opens the referer page in the browser to capture a new link for the same download | `main_menu_idm#action_refresh_browser` | confirmed from APK layout/menu XML |
| ODM-0519 | Actions | Update Download/Referer page link |  | menu action | Menu action | `main_menu_idm#action_update_referrer` | confirmed from APK layout/menu XML |
| ODM-0520 | Actions | Add to scheduler | إضافة إلى التحميل المجدول | menu action | hidden by default, shown contextually | `main_menu_idm#action_add_scheduler` | confirmed from APK layout/menu XML |
| ODM-0521 | Actions | Remove from scheduler | إزالة من التحميل المجدول | menu action | hidden by default, shown contextually | `main_menu_idm#action_remove_scheduler` | confirmed from APK layout/menu XML |
| ODM-0522 | Actions | Change settings | تغيير الاعدادات | menu action | Menu action | `main_menu_idm#action_change_settings` | confirmed from APK layout/menu XML |
| ODM-0523 | Actions | Redownload | اعادة التحميل | menu action | Menu action | `main_menu_idm#action_redownload` | confirmed from APK layout/menu XML |
| ODM-0524 | Actions | Redownload with additional options | اعادة التحميل مع خيارات إضافية | menu action | Redownload with extra options dialog | `main_menu_idm#action_redownload_additional` | confirmed from APK layout/menu XML |
| ODM-0525 | Actions | Copy download link | نسخ رابط التحميل | menu action | Menu action | `main_menu_idm#action_copy_url` | confirmed from APK layout/menu XML |
| ODM-0526 | Actions | Copy download link | نسخ رابط التحميل | menu action | Copies download link together with file name (multi-select variant) | `main_menu_idm#action_copy_url_and_file_name` | confirmed from APK layout/menu XML |
| ODM-0527 | Actions | Export download | تصدير التحميل | menu action | Menu action | `main_menu_idm#action_export_download` | confirmed from APK layout/menu XML |
| ODM-0528 | Actions | Copy/Move/Rename file(s) | نسخ/نقل/إعادة تسمية الملفات | menu action | Menu action | `main_menu_idm#action_copy_move_rename` | confirmed from APK layout/menu XML |
| ODM-0529 | Actions | Update decryption key |  | menu action | hidden by default, shown contextually | `main_menu_idm#action_update_decryption_key` | confirmed from APK layout/menu XML |
| ODM-0530 | Actions | Properties | الخصائص | menu action | Menu action | `main_menu_idm#action_properties` | confirmed from APK layout/menu XML |

### Adblock manual filter source row menu (10)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0531 | Actions | Warning | تحذير | menu action | Menu action | `menu_adblocker_manual_source_row#action_manual_warning` | confirmed from APK layout/menu XML |
| ODM-0532 | Actions | Add filters |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_add_manual_combined` | confirmed from APK layout/menu XML |
| ODM-0533 | Actions | Edit filters |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_edit_manual` | confirmed from APK layout/menu XML |
| ODM-0534 | Actions | Edit filters (combined mode) |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_edit_manual_combined` | confirmed from APK layout/menu XML |
| ODM-0535 | Actions | Delete filters |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_delete_manual` | confirmed from APK layout/menu XML |
| ODM-0536 | Actions | Copy filters |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_copy_manual` | confirmed from APK layout/menu XML |
| ODM-0537 | Actions | Share filters |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_share_manual` | confirmed from APK layout/menu XML |
| ODM-0538 | Actions | Save filters |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_save_manual` | confirmed from APK layout/menu XML |
| ODM-0539 | Actions | Save filters (As high priority) |  | menu action | Menu action | `menu_adblocker_manual_source_row#action_save_manual_high_priority` | confirmed from APK layout/menu XML |
| ODM-0540 | Actions | Details | التفاصيل | menu action | Menu action | `menu_adblocker_manual_source_row#action_details` | confirmed from APK layout/menu XML |

### Hosts & filters (adblock sources) menu (13)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0541 | Actions | Search | بحث | menu action | Menu action | `menu_adblocker_source_list#action_search` | confirmed from APK layout/menu XML |
| ODM-0542 | Actions | Help | مساعدة | menu action | Menu action | `menu_adblocker_source_list#action_help` | confirmed from APK layout/menu XML |
| ODM-0543 | Actions | Add filter source |  | menu action | Menu action | `menu_adblocker_source_list#action_add_filters` | confirmed from APK layout/menu XML |
| ODM-0544 | Actions | Filter settings |  | menu action | Menu action | `menu_adblocker_source_list#action_settings` | confirmed from APK layout/menu XML |
| ODM-0545 | Actions | Update filters |  | menu action | Menu action | `menu_adblocker_source_list#action_update_filters` | confirmed from APK layout/menu XML |
| ODM-0546 | Actions | Force update filters |  | menu action | Menu action | `menu_adblocker_source_list#action_force_update_filters` | confirmed from APK layout/menu XML |
| ODM-0547 | Actions | Manage website whitelist |  | menu action | Menu action | `menu_adblocker_source_list#action_manage_website_whitelist` | confirmed from APK layout/menu XML |
| ODM-0548 | Actions | Manage hosts whitelist |  | menu action | Menu action | `menu_adblocker_source_list#action_manage_whitelist` | confirmed from APK layout/menu XML |
| ODM-0549 | Actions | Manage disabled filters |  | menu action | Menu action | `menu_adblocker_source_list#action_manage_disabled_filters` | confirmed from APK layout/menu XML |
| ODM-0550 | Actions | Manage hide elements |  | menu action | Menu action | `menu_adblocker_source_list#action_manage_hide_elements` | confirmed from APK layout/menu XML |
| ODM-0551 | Actions | Delete filter cache |  | menu action | Menu action | `menu_adblocker_source_list#action_delete_cache` | confirmed from APK layout/menu XML |
| ODM-0552 | Actions | Reset Adblocker to default |  | menu action | Menu action | `menu_adblocker_source_list#action_reset_adblocker_default` | confirmed from APK layout/menu XML |
| ODM-0553 | Actions | Watch Tutorial | مشاهدة البرنامج التعليمي | menu action | Menu action | `menu_adblocker_source_list#action_tutorial` | confirmed from APK layout/menu XML |

### Adblock filter source row menu (9)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0554 | Actions | Update | تحديث | menu action | Menu action | `menu_adblocker_source_row#action_update` | confirmed from APK layout/menu XML |
| ODM-0555 | Actions | Force update |  | menu action | Menu action | `menu_adblocker_source_row#action_force_update` | confirmed from APK layout/menu XML |
| ODM-0556 | Actions | Edit | تعديل | menu action | Menu action | `menu_adblocker_source_row#action_edit` | confirmed from APK layout/menu XML |
| ODM-0557 | Actions | Delete | حذف | menu action | Menu action | `menu_adblocker_source_row#action_delete` | confirmed from APK layout/menu XML |
| ODM-0558 | Actions | Copy link | نسخ الرابط | menu action | Menu action | `menu_adblocker_source_row#action_copy_link` | confirmed from APK layout/menu XML |
| ODM-0559 | Actions | Share link |  | menu action | Menu action | `menu_adblocker_source_row#action_share_link` | confirmed from APK layout/menu XML |
| ODM-0560 | Actions | View source file |  | menu action | hidden by default, shown contextually | `menu_adblocker_source_row#action_view_source_file` | confirmed from APK layout/menu XML |
| ODM-0561 | Actions | Delete filter cache |  | menu action | Menu action | `menu_adblocker_source_row#action_delete_cache` | confirmed from APK layout/menu XML |
| ODM-0562 | Actions | Details | التفاصيل | menu action | Menu action | `menu_adblocker_source_row#action_details` | confirmed from APK layout/menu XML |

### Saved pages (archive) row menu (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0563 | Actions | View | عرض | menu action | Menu action | `menu_archive_row#action_view` | confirmed from APK layout/menu XML |
| ODM-0564 | Actions | Reader Mode | وضع القارئ | menu action | Menu action | `menu_archive_row#action_reading_mode` | confirmed from APK layout/menu XML |
| ODM-0565 | Actions | View in browser | عرض في المتصفح | menu action | Menu action | `menu_archive_row#action_view_browser` | confirmed from APK layout/menu XML |
| ODM-0566 | Actions | View live page | عرض الصفحة الأصلية | menu action | Menu action | `menu_archive_row#action_view_live` | confirmed from APK layout/menu XML |
| ODM-0567 | Actions | Edit | تعديل | menu action | Menu action | `menu_archive_row#action_edit` | confirmed from APK layout/menu XML |
| ODM-0568 | Actions | Delete | حذف | menu action | Menu action | `menu_archive_row#action_delete` | confirmed from APK layout/menu XML |
| ODM-0569 | Actions | Share | مشاركة | menu action | Menu action | `menu_archive_row#action_share` | confirmed from APK layout/menu XML |
| ODM-0698 | Actions | Select all | تحديد الكل | menu action | hidden by default, shown contextually | `menu_saved_pages#action_select_all` | confirmed from APK layout/menu XML |

### Backup & Restore menu (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0570 | Actions | Reset configurations |  | menu action | Menu action | `menu_backup_restore#action_reset` | confirmed from APK layout/menu XML |

### Browser history menu (16)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0571 | Actions | Search | بحث | menu action | Menu action | `menu_browser_history#action_search` | confirmed from APK layout/menu XML |
| ODM-0572 | Actions | Sort | الترتيب | menu action | Opens sort submenu | `menu_browser_history#action_sort` | confirmed from APK layout/menu XML |
| ODM-0573 | Sort | Sort: Date desc | التاريخ تنازلي | menu option | Sort option | `menu_browser_history#date_desc` | confirmed from APK layout/menu XML |
| ODM-0574 | Sort | Sort: Date asc | التاريخ تصاعدي | menu option | Sort option | `menu_browser_history#date_asc` | confirmed from APK layout/menu XML |
| ODM-0575 | Sort | Sort: Name desc | الاسم تنازلي | menu option | Sort option | `menu_browser_history#name_desc` | confirmed from APK layout/menu XML |
| ODM-0576 | Sort | Sort: Name asc | الاسم تصاعدي | menu option | Sort option | `menu_browser_history#name_asc` | confirmed from APK layout/menu XML |
| ODM-0577 | Actions | Filter | عزل | menu action | Menu action | `menu_browser_history#action_filter` | confirmed from APK layout/menu XML |
| ODM-0578 | Actions | Limit |  | menu action | Limit number of history rows shown | `menu_browser_history#action_limit` | confirmed from APK layout/menu XML |
| ODM-0579 | Actions | Select all | تحديد الكل | menu action | hidden by default, shown contextually | `menu_browser_history#action_select_all` | confirmed from APK layout/menu XML |
| ODM-0580 | Actions | Share | مشاركة | menu action | hidden by default, shown contextually | `menu_browser_history#action_share` | confirmed from APK layout/menu XML |
| ODM-0581 | Actions | Delete | حذف | menu action | hidden by default, shown contextually | `menu_browser_history#action_delete` | confirmed from APK layout/menu XML |
| ODM-0582 | Actions | Open in new tab | فتح في علامة تبويب جديدة | menu action | hidden by default, shown contextually | `menu_browser_history#action_new_tab` | confirmed from APK layout/menu XML |
| ODM-0583 | Actions | Open in background tab | فتح في علامة تبويب خلفية | menu action | hidden by default, shown contextually | `menu_browser_history#action_background_tab` | confirmed from APK layout/menu XML |
| ODM-0584 | Actions | Open in incognito tab | فتح في تبويب في وضع التخفي | menu action | hidden by default, shown contextually | `menu_browser_history#action_new_incognito_tab` | confirmed from APK layout/menu XML |
| ODM-0585 | Actions | Copy link | نسخ الرابط | menu action | hidden by default, shown contextually | `menu_browser_history#action_copy` | confirmed from APK layout/menu XML |
| ODM-0586 | Actions | Clear History | مسح السجل | menu action | Menu action | `menu_browser_history#action_delete_all` | confirmed from APK layout/menu XML |

### Custom theme editor menu (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0587 | Actions | Search | بحث | menu action | Menu action | `menu_custom_theme#action_search` | confirmed from APK layout/menu XML |
| ODM-0588 | Actions | Reset | اعادة تعيين | menu action | Menu action | `menu_custom_theme#action_reset` | confirmed from APK layout/menu XML |
| ODM-0589 | Actions | Export theme | تصدير السمة | menu action | Menu action | `menu_custom_theme#action_export_theme` | confirmed from APK layout/menu XML |
| ODM-0590 | Actions | Import theme | استيراد السمة | menu action | Menu action | `menu_custom_theme#action_import_theme` | confirmed from APK layout/menu XML |
| ODM-0591 | Actions | Share theme | مشاركة السمة | menu action | Menu action | `menu_custom_theme#action_share_theme` | confirmed from APK layout/menu XML |
| ODM-0592 | Actions | Submit theme | تطبيق السمة | menu action | Menu action | `menu_custom_theme#action_submit_theme` | confirmed from APK layout/menu XML |
| ODM-0593 | Actions | Download theme | تحميل السمة | menu action | Menu action | `menu_custom_theme#action_download_theme` | confirmed from APK layout/menu XML |
| ODM-0594 | Actions | About | حول التطبيق | menu action | Menu action | `menu_custom_theme#action_about` | confirmed from APK layout/menu XML |

### Domain part limit menu (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0595 | Actions | Export data |  | menu action | Menu action | `menu_domain_part_limit#action_export` | confirmed from APK layout/menu XML |
| ODM-0596 | Actions | Import data |  | menu action | Menu action | `menu_domain_part_limit#action_import` | confirmed from APK layout/menu XML |
| ODM-0597 | Actions | Delete all | حذف الكل | menu action | Menu action | `menu_domain_part_limit#action_delete_all` | confirmed from APK layout/menu XML |

### Generic list menus (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0598 | Actions | Edit | تعديل | menu action | Menu action | `menu_edit_delete_row#action_edit` | confirmed from APK layout/menu XML |
| ODM-0599 | Actions | Delete | حذف | menu action | Menu action | `menu_edit_delete_row#action_delete` | confirmed from APK layout/menu XML |
| ODM-0632 | Actions | Search | بحث | menu action | Menu action | `menu_object_crud_list#action_search` | confirmed from APK layout/menu XML |
| ODM-0633 | Actions | Help | مساعدة | menu action | hidden by default, shown contextually | `menu_object_crud_list#action_help` | confirmed from APK layout/menu XML |
| ODM-0634 | Actions | Import | استيراد | menu action | hidden by default, shown contextually | `menu_object_crud_list#action_import` | confirmed from APK layout/menu XML |
| ODM-0635 | Actions | Export | تصدير | menu action | hidden by default, shown contextually | `menu_object_crud_list#action_export` | confirmed from APK layout/menu XML |
| ODM-0636 | Actions | Reset | اعادة تعيين | menu action | hidden by default, shown contextually | `menu_object_crud_list#action_reset` | confirmed from APK layout/menu XML |

### Grabber menu (12)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0600 | Actions | Search | بحث | menu action | Menu action | `menu_grabber#search` | confirmed from APK layout/menu XML |
| ODM-0601 | Actions | Filter | عزل | menu action | Menu action | `menu_grabber#action_filter` | confirmed from APK layout/menu XML |
| ODM-0602 | Actions | Sort | الترتيب | menu action | Opens sort submenu | `menu_grabber#action_sort` | confirmed from APK layout/menu XML |
| ODM-0603 | Sort | Sort: Size desc | الحجم تنازلي | menu option | Sort option | `menu_grabber#size_desc` | confirmed from APK layout/menu XML |
| ODM-0604 | Sort | Sort: Size asc | الحجم تصاعدي | menu option | Sort option | `menu_grabber#size_asc` | confirmed from APK layout/menu XML |
| ODM-0605 | Sort | Sort: Detected asc | تصاعدي | menu option | Sort option | `menu_grabber#detected_asc` | confirmed from APK layout/menu XML |
| ODM-0606 | Sort | Sort: Detected desc | تنازلي | menu option | Sort option | `menu_grabber#detected_desc` | confirmed from APK layout/menu XML |
| ODM-0607 | Sort | Sort: Name desc | الاسم تنازلي | menu option | Sort option | `menu_grabber#name_desc` | confirmed from APK layout/menu XML |
| ODM-0608 | Sort | Sort: Name asc | الاسم تصاعدي | menu option | Sort option | `menu_grabber#name_asc` | confirmed from APK layout/menu XML |
| ODM-0609 | Sort | Sort: File type | نوع الملف | menu option | Sort option | `menu_grabber#file_type` | confirmed from APK layout/menu XML |
| ODM-0610 | Actions | Set number of threads |  | menu action | Number of threads used by the grabber | `menu_grabber#action_number_thread` | confirmed from APK layout/menu XML |
| ODM-0611 | Actions | Export links! | تصدير الروابط! | menu action | Menu action | `menu_grabber#action_export_links` | confirmed from APK layout/menu XML |

### Hide-element rules menu (5)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0612 | Actions | Search | بحث | menu action | Menu action | `menu_hide_element_filters#action_search` | confirmed from APK layout/menu XML |
| ODM-0613 | Actions | Delete | حذف | menu action | Menu action | `menu_hide_element_filters#action_delete` | confirmed from APK layout/menu XML |
| ODM-0614 | Actions | Edit filters |  | menu action | Menu action | `menu_hide_element_filters#action_edit` | confirmed from APK layout/menu XML |
| ODM-0615 | Actions | Import | استيراد | menu action | Menu action | `menu_hide_element_filters#action_import` | confirmed from APK layout/menu XML |
| ODM-0616 | Actions | Export | تصدير | menu action | Menu action | `menu_hide_element_filters#action_export` | confirmed from APK layout/menu XML |

### Browser history row menu (6)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0617 | Actions | Open in new tab | فتح في علامة تبويب جديدة | menu action | Menu action | `menu_history_row#action_new_tab` | confirmed from APK layout/menu XML |
| ODM-0618 | Actions | Open in background tab | فتح في علامة تبويب خلفية | menu action | Menu action | `menu_history_row#action_background_tab` | confirmed from APK layout/menu XML |
| ODM-0619 | Actions | Open in incognito tab | فتح في تبويب في وضع التخفي | menu action | Menu action | `menu_history_row#action_new_incognito_tab` | confirmed from APK layout/menu XML |
| ODM-0620 | Actions | Copy link | نسخ الرابط | menu action | Menu action | `menu_history_row#action_copy` | confirmed from APK layout/menu XML |
| ODM-0621 | Actions | Share | مشاركة | menu action | Menu action | `menu_history_row#action_share` | confirmed from APK layout/menu XML |
| ODM-0622 | Actions | Delete | حذف | menu action | Menu action | `menu_history_row#action_delete` | confirmed from APK layout/menu XML |

### Hosts file row menu (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0623 | Actions | View | عرض | menu action | Menu action | `menu_hosts_row#action_view` | confirmed from APK layout/menu XML |
| ODM-0624 | Actions | Edit | تعديل | menu action | Menu action | `menu_hosts_row#action_edit` | confirmed from APK layout/menu XML |
| ODM-0625 | Actions | Share | مشاركة | menu action | Menu action | `menu_hosts_row#action_share` | confirmed from APK layout/menu XML |
| ODM-0626 | Actions | Delete | حذف | menu action | Menu action | `menu_hosts_row#action_delete` | confirmed from APK layout/menu XML |

### Hosts source row menu (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0627 | Actions | Edit | تعديل | menu action | Menu action | `menu_hosts_source_row#action_edit` | confirmed from APK layout/menu XML |
| ODM-0628 | Actions | Delete | حذف | menu action | Menu action | `menu_hosts_source_row#action_delete` | confirmed from APK layout/menu XML |

### Manual filters menu (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0629 | Actions | Search | بحث | menu action | Menu action | `menu_manual_filters#action_search` | confirmed from APK layout/menu XML |
| ODM-0630 | Actions | Edit filters |  | menu action | Menu action | `menu_manual_filters#action_edit` | confirmed from APK layout/menu XML |
| ODM-0631 | Actions | Delete filters |  | menu action | Menu action | `menu_manual_filters#action_delete` | confirmed from APK layout/menu XML |

### Page resources: cosmetic row menu (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0637 | Actions | Copy | نسخ | menu action | Menu action | `menu_page_resources_cosmetic_row#action_copy` | confirmed from APK layout/menu XML |
| ODM-0638 | Actions | Share | مشاركة | menu action | Menu action | `menu_page_resources_cosmetic_row#action_share` | confirmed from APK layout/menu XML |
| ODM-0639 | Actions | Details | التفاصيل | menu action | Menu action | `menu_page_resources_cosmetic_row#action_details` | confirmed from APK layout/menu XML |

### Page resources list menu (27)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0640 | Actions | Search | بحث | menu action | Menu action | `menu_page_resources_list#action_search` | confirmed from APK layout/menu XML |
| ODM-0641 | Actions | Status | الحالة | menu action | Menu action | `menu_page_resources_list#action_status_filter` | confirmed from APK layout/menu XML |
| ODM-0642 | Status filter | Status filter: All | الكل | menu option | Status filter option | `menu_page_resources_list#type_status_all` | confirmed from APK layout/menu XML |
| ODM-0643 | Status filter | Status filter: Blocked |  | menu option | Status filter option | `menu_page_resources_list#type_blocked` | confirmed from APK layout/menu XML |
| ODM-0644 | Status filter | Status filter: Redirected |  | menu option | Status filter option | `menu_page_resources_list#type_redirected` | confirmed from APK layout/menu XML |
| ODM-0645 | Status filter | Status filter: Allowed |  | menu option | Status filter option | `menu_page_resources_list#type_allowed` | confirmed from APK layout/menu XML |
| ODM-0646 | Status filter | Status filter: Whitelisted |  | menu option | Status filter option | `menu_page_resources_list#type_whitelisted` | confirmed from APK layout/menu XML |
| ODM-0647 | Status filter | Status filter: Cosmetic filter |  | menu option | Status filter option | `menu_page_resources_list#type_cosmetic` | confirmed from APK layout/menu XML |
| ODM-0648 | Status filter | Status filter: First party | طرف أولي | menu option | Status filter option | `menu_page_resources_list#type_first_party` | confirmed from APK layout/menu XML |
| ODM-0649 | Status filter | Status filter: Third party | طرف ثالث (خارجي) | menu option | Status filter option | `menu_page_resources_list#type_third_party` | confirmed from APK layout/menu XML |
| ODM-0650 | Actions | Type |  | menu action | Menu action | `menu_page_resources_list#action_type_filter` | confirmed from APK layout/menu XML |
| ODM-0651 | Type filter | Type filter: All | الكل | menu option | Type filter option | `menu_page_resources_list#type_all` | confirmed from APK layout/menu XML |
| ODM-0652 | Type filter | Type filter: Webpage | صفحة ويب | menu option | Type filter option | `menu_page_resources_list#type_webpage` | confirmed from APK layout/menu XML |
| ODM-0653 | Type filter | Type filter: IFrame |  | menu option | Type filter option | `menu_page_resources_list#type_iframe` | confirmed from APK layout/menu XML |
| ODM-0654 | Type filter | Type filter: Popup |  | menu option | Type filter option | `menu_page_resources_list#type_popup` | confirmed from APK layout/menu XML |
| ODM-0655 | Type filter | Type filter: New Tab | علامة تبويب جديدة | menu option | Type filter option | `menu_page_resources_list#type_new_tab` | confirmed from APK layout/menu XML |
| ODM-0656 | Type filter | Type filter: Download | تحميل | menu option | Type filter option | `menu_page_resources_list#type_download` | confirmed from APK layout/menu XML |
| ODM-0657 | Type filter | Type filter: Load url |  | menu option | Type filter option | `menu_page_resources_list#type_load_url` | confirmed from APK layout/menu XML |
| ODM-0658 | Type filter | Type filter: JS |  | menu option | Type filter option | `menu_page_resources_list#type_js` | confirmed from APK layout/menu XML |
| ODM-0659 | Type filter | Type filter: CSS |  | menu option | Type filter option | `menu_page_resources_list#type_css` | confirmed from APK layout/menu XML |
| ODM-0660 | Type filter | Type filter: Image | صورة | menu option | Type filter option | `menu_page_resources_list#type_image` | confirmed from APK layout/menu XML |
| ODM-0661 | Type filter | Type filter: Audio | صوت | menu option | Type filter option | `menu_page_resources_list#type_audio` | confirmed from APK layout/menu XML |
| ODM-0662 | Type filter | Type filter: Video | فيديو | menu option | Type filter option | `menu_page_resources_list#type_video` | confirmed from APK layout/menu XML |
| ODM-0663 | Type filter | Type filter: Font |  | menu option | Type filter option | `menu_page_resources_list#type_font` | confirmed from APK layout/menu XML |
| ODM-0664 | Type filter | Type filter: Ajax |  | menu option | Type filter option | `menu_page_resources_list#type_ajax` | confirmed from APK layout/menu XML |
| ODM-0665 | Type filter | Type filter: WebSocket |  | menu option | Type filter option | `menu_page_resources_list#type_websocket` | confirmed from APK layout/menu XML |
| ODM-0666 | Type filter | Type filter: unknown | غير معروف | menu option | Type filter option | `menu_page_resources_list#type_unknown` | confirmed from APK layout/menu XML |

### Page resources: network row menu (21)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0667 | Actions | Preview | معاينة | menu action | Menu action | `menu_page_resources_network_row#action_preview` | confirmed from APK layout/menu XML |
| ODM-0668 | Actions | Disable the blocking filter |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_disable_blocking_filter` | confirmed from APK layout/menu XML |
| ODM-0669 | Actions | Disable the whitelisting filter | تعطيل القائمة البيضاء للتصفية | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_disable_whitelisting_filter` | confirmed from APK layout/menu XML |
| ODM-0670 | Actions | Allow this resource |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_allow_this_resource` | confirmed from APK layout/menu XML |
| ODM-0671 | Actions | Allow this popup |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_allow_this_popup` | confirmed from APK layout/menu XML |
| ODM-0672 | Actions | Allow this new tab |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_allow_this_new_tab` | confirmed from APK layout/menu XML |
| ODM-0673 | Actions | Allow this download |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_allow_this_download` | confirmed from APK layout/menu XML |
| ODM-0674 | Actions | Allow this load url request |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_allow_this_load_url_request` | confirmed from APK layout/menu XML |
| ODM-0675 | Actions | Block resource domain |  | menu action | Menu action | `menu_page_resources_network_row#action_block_resource_domain` | confirmed from APK layout/menu XML |
| ODM-0676 | Actions | Block resource url |  | menu action | Menu action | `menu_page_resources_network_row#action_block_resource_url` | confirmed from APK layout/menu XML |
| ODM-0677 | Actions | Block resource using filter |  | menu action | Menu action | `menu_page_resources_network_row#action_block_resource_using_filter` | confirmed from APK layout/menu XML |
| ODM-0678 | Actions | Block popup using filter |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_block_popup_using_filter` | confirmed from APK layout/menu XML |
| ODM-0679 | Actions | Block new tab using filter |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_block_new_tab_using_filter` | confirmed from APK layout/menu XML |
| ODM-0680 | Actions | Block download using filter |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_block_download_using_filter` | confirmed from APK layout/menu XML |
| ODM-0681 | Actions | Block load url request using filter |  | menu action | hidden by default, shown contextually | `menu_page_resources_network_row#action_block_load_url_request_using_filter` | confirmed from APK layout/menu XML |
| ODM-0682 | Actions | Open in new tab | فتح في علامة تبويب جديدة | menu action | Menu action | `menu_page_resources_network_row#action_open_new_tab` | confirmed from APK layout/menu XML |
| ODM-0683 | Actions | Open in incognito tab | فتح في تبويب في وضع التخفي | menu action | Menu action | `menu_page_resources_network_row#action_open_incognito_tab` | confirmed from APK layout/menu XML |
| ODM-0684 | Actions | Open link in download editor |  | menu action | Menu action | `menu_page_resources_network_row#action_open_link_download_editor` | confirmed from APK layout/menu XML |
| ODM-0685 | Actions | Copy link | نسخ الرابط | menu action | Menu action | `menu_page_resources_network_row#action_copy_link` | confirmed from APK layout/menu XML |
| ODM-0686 | Actions | Share link |  | menu action | Menu action | `menu_page_resources_network_row#action_share_link` | confirmed from APK layout/menu XML |
| ODM-0687 | Actions | Details | التفاصيل | menu action | Menu action | `menu_page_resources_network_row#action_details` | confirmed from APK layout/menu XML |

### Password manager menu (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0688 | Actions | Search | بحث | menu action | Menu action | `menu_password_manager#action_search` | confirmed from APK layout/menu XML |
| ODM-0689 | Actions | Settings | الإعدادات | menu action | Menu action | `menu_password_manager#action_password_manager_settings` | confirmed from APK layout/menu XML |
| ODM-0690 | Actions | Delete | حذف | menu action | Menu action | `menu_password_manager#action_password_manager_delete` | confirmed from APK layout/menu XML |
| ODM-0691 | Actions | Import | استيراد | menu action | Menu action | `menu_password_manager#action_password_manager_import` | confirmed from APK layout/menu XML |
| ODM-0692 | Actions | Export | تصدير | menu action | Menu action | `menu_password_manager#action_password_manager_export` | confirmed from APK layout/menu XML |
| ODM-0693 | Actions | Change PIN |  | menu action | Menu action | `menu_password_manager#action_password_manager_change_pin` | confirmed from APK layout/menu XML |
| ODM-0694 | Actions | Lock Password Manager |  | menu action | Menu action | `menu_password_manager#action_password_manager_lock_now` | confirmed from APK layout/menu XML |

### Saved passwords row menu (downloader) (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0695 | Actions | Update | تحديث | menu action | Menu action | `menu_password_row#action_update` | confirmed from APK layout/menu XML |
| ODM-0696 | Actions | Delete | حذف | menu action | Menu action | `menu_password_row#action_delete` | confirmed from APK layout/menu XML |

### Saved passwords menu (downloader) (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0697 | Actions | Delete all | حذف الكل | menu action | Menu action | `menu_passwords#action_delete_all` | confirmed from APK layout/menu XML |

### Site settings menu (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0699 | Actions | Search | بحث | menu action | Menu action | `menu_site_settings#action_search` | confirmed from APK layout/menu XML |
| ODM-0700 | Actions | Site settings list |  | menu action | Menu action | `menu_site_settings#action_view_all` | confirmed from APK layout/menu XML |

### Site settings list menu (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0701 | Actions | Search | بحث | menu action | Menu action | `menu_site_settings_list#action_search` | confirmed from APK layout/menu XML |
| ODM-0702 | Actions | Delete | حذف | menu action | Menu action | `menu_site_settings_list#action_delete` | confirmed from APK layout/menu XML |

### Text / page-source viewer menu (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0703 | Actions | Search | بحث | menu action | Menu action | `menu_text_viewer#action_search` | confirmed from APK layout/menu XML |
| ODM-0704 | Actions | Save | حفظ | menu action | Menu action | `menu_text_viewer#save` | confirmed from APK layout/menu XML |
| ODM-0705 | Actions | Text size | حجم النص | menu action | Menu action | `menu_text_viewer#text_size` | confirmed from APK layout/menu XML |
| ODM-0706 | Actions | Word wrap | التفاف الكلمة | menu action | checkable | `menu_text_viewer#wrap` | confirmed from APK layout/menu XML |

### Torrent details menu (18)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0707 | Actions | Resume | استئناف | menu action | Menu action | `menu_torrent_details#action_torrent_resume` | confirmed from APK layout/menu XML |
| ODM-0708 | Actions | Pause | إيقاف مؤقت | menu action | hidden by default, shown contextually | `menu_torrent_details#action_torrent_pause` | confirmed from APK layout/menu XML |
| ODM-0709 | Actions | Sort | الترتيب | menu action | hidden by default, shown contextually; Opens sort submenu | `menu_torrent_details#action_sort` | confirmed from APK layout/menu XML |
| ODM-0710 | Sort | Sort: Default | الافتراضي | menu option | Sort option | `menu_torrent_details#default_sort` | confirmed from APK layout/menu XML |
| ODM-0711 | Sort | Sort: Name desc | الاسم تنازلي | menu option | Sort option | `menu_torrent_details#name_desc` | confirmed from APK layout/menu XML |
| ODM-0712 | Sort | Sort: Name asc | الاسم تصاعدي | menu option | Sort option | `menu_torrent_details#name_asc` | confirmed from APK layout/menu XML |
| ODM-0713 | Sort | Sort: Size desc | الحجم تنازلي | menu option | Sort option | `menu_torrent_details#size_desc` | confirmed from APK layout/menu XML |
| ODM-0714 | Sort | Sort: Size asc | الحجم تصاعدي | menu option | Sort option | `menu_torrent_details#size_asc` | confirmed from APK layout/menu XML |
| ODM-0715 | Sort | Sort: Progress desc |  | menu option | Sort option | `menu_torrent_details#progress_desc` | confirmed from APK layout/menu XML |
| ODM-0716 | Sort | Sort: Progress asc |  | menu option | Sort option | `menu_torrent_details#progress_asc` | confirmed from APK layout/menu XML |
| ODM-0717 | Actions | Force recheck | إجبار إعادة التحقق | menu action | Menu action | `menu_torrent_details#action_torrent_recheck` | confirmed from APK layout/menu XML |
| ODM-0718 | Actions | Force reannounce | إجبار إعادة الإعلان | menu action | Menu action | `menu_torrent_details#action_torrent_reannounce` | confirmed from APK layout/menu XML |
| ODM-0719 | Actions | Copy torrent hash | نسخ توقيع التورنت | menu action | Menu action | `menu_torrent_details#action_torrent_copy_hash` | confirmed from APK layout/menu XML |
| ODM-0720 | Actions | Copy magnet link | نسخ رابط التعقب | menu action | Menu action | `menu_torrent_details#action_torrent_copy_magnet` | confirmed from APK layout/menu XML |
| ODM-0721 | Actions | Save torrent file | حفظ ملف تورنت | menu action | Save .torrent file to storage | `menu_torrent_details#action_torrent_save_torrent` | confirmed from APK layout/menu XML |
| ODM-0722 | Actions | Remove torrent | إزالة تورنت | menu action | Menu action | `menu_torrent_details#action_torrent_remove` | confirmed from APK layout/menu XML |
| ODM-0723 | Actions | Edit trackers | تعديل المتتبعين | menu action | Menu action | `menu_torrent_details#action_torrent_edit_trackers` | confirmed from APK layout/menu XML |
| ODM-0724 | Actions | Speed limit | حدود السرعة | menu action | Menu action | `menu_torrent_details#action_torrent_speed_limit` | confirmed from APK layout/menu XML |

### Domain to app mapping menu (12)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0725 | Actions | Search | بحث | menu action | Menu action | `menu_url_to_app_mapping#action_search` | confirmed from APK layout/menu XML |
| ODM-0726 | Actions | Help | مساعدة | menu action | hidden by default, shown contextually | `menu_url_to_app_mapping#action_help` | confirmed from APK layout/menu XML |
| ODM-0727 | Actions | Sort | الترتيب | menu action | hidden by default, shown contextually; Opens sort submenu | `menu_url_to_app_mapping#action_sort` | confirmed from APK layout/menu XML |
| ODM-0728 | Sort | Sort: Domain name asc |  | menu option | Sort option | `menu_url_to_app_mapping#domain_name_asc` | confirmed from APK layout/menu XML |
| ODM-0729 | Sort | Sort: Domain name desc |  | menu option | Sort option | `menu_url_to_app_mapping#domain_name_desc` | confirmed from APK layout/menu XML |
| ODM-0730 | Sort | Sort: Mapping asc |  | menu option | Sort option | `menu_url_to_app_mapping#mapping_asc` | confirmed from APK layout/menu XML |
| ODM-0731 | Sort | Sort: Mapping desc |  | menu option | Sort option | `menu_url_to_app_mapping#mapping_desc` | confirmed from APK layout/menu XML |
| ODM-0732 | Actions | Delete | حذف | menu action | Menu action | `menu_url_to_app_mapping#action_delete` | confirmed from APK layout/menu XML |
| ODM-0733 | Actions | Import | استيراد | menu action | hidden by default, shown contextually | `menu_url_to_app_mapping#action_import` | confirmed from APK layout/menu XML |
| ODM-0734 | Actions | Export | تصدير | menu action | hidden by default, shown contextually | `menu_url_to_app_mapping#action_export` | confirmed from APK layout/menu XML |
| ODM-0735 | Actions | Export all |  | menu action | hidden by default, shown contextually | `menu_url_to_app_mapping#action_export_all` | confirmed from APK layout/menu XML |
| ODM-0736 | Actions | Reset | اعادة تعيين | menu action | hidden by default, shown contextually | `menu_url_to_app_mapping#action_reset` | confirmed from APK layout/menu XML |

### Userscript row menu (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0737 | Actions | View | عرض | menu action | Menu action | `menu_userscript_item#action_view_info` | confirmed from APK layout/menu XML |
| ODM-0738 | Actions | Export | تصدير | menu action | Menu action | `menu_userscript_item#action_export` | confirmed from APK layout/menu XML |
| ODM-0739 | Actions | Delete | حذف | menu action | Menu action | `menu_userscript_item#action_delete` | confirmed from APK layout/menu XML |
| ODM-0740 | Actions | View logs |  | menu action | Menu action | `menu_userscript_item#action_view_logs` | confirmed from APK layout/menu XML |
| ODM-0741 | Actions | Copy source url |  | menu action | Menu action | `menu_userscript_item#action_copy_source_url` | confirmed from APK layout/menu XML |
| ODM-0742 | Actions | Check for updates |  | menu action | Menu action | `menu_userscript_item#action_check_updates` | confirmed from APK layout/menu XML |
| ODM-0743 | Actions | Manage permissions |  | menu action | Menu action | `menu_userscript_item#action_manage_permissions` | confirmed from APK layout/menu XML |

### Userscripts list menu (20)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0744 | Actions | Search | بحث | menu action | Menu action | `menu_userscript_list#action_search` | confirmed from APK layout/menu XML |
| ODM-0745 | Actions | Help | مساعدة | menu action | hidden by default, shown contextually | `menu_userscript_list#action_help` | confirmed from APK layout/menu XML |
| ODM-0746 | Actions | Sort | الترتيب | menu action | hidden by default, shown contextually; Opens sort submenu | `menu_userscript_list#action_sort` | confirmed from APK layout/menu XML |
| ODM-0747 | Sort | Sort: Name asc | الاسم تصاعدي | menu option | Sort option | `menu_userscript_list#name_asc` | confirmed from APK layout/menu XML |
| ODM-0748 | Sort | Sort: Name desc | الاسم تنازلي | menu option | Sort option | `menu_userscript_list#name_desc` | confirmed from APK layout/menu XML |
| ODM-0749 | Sort | Sort: Date added asc |  | menu option | Sort option | `menu_userscript_list#date_added_asc` | confirmed from APK layout/menu XML |
| ODM-0750 | Sort | Sort: Date added desc |  | menu option | Sort option | `menu_userscript_list#date_added_desc` | confirmed from APK layout/menu XML |
| ODM-0751 | Sort | Sort: Date updated asc |  | menu option | Sort option | `menu_userscript_list#date_updated_asc` | confirmed from APK layout/menu XML |
| ODM-0752 | Sort | Sort: Date updated desc |  | menu option | Sort option | `menu_userscript_list#date_updated_desc` | confirmed from APK layout/menu XML |
| ODM-0753 | Sort | Sort: Execution count asc |  | menu option | Sort option | `menu_userscript_list#execution_count_asc` | confirmed from APK layout/menu XML |
| ODM-0754 | Sort | Sort: Execution count desc |  | menu option | Sort option | `menu_userscript_list#execution_count_desc` | confirmed from APK layout/menu XML |
| ODM-0755 | Actions | Enable all |  | menu action | Menu action | `menu_userscript_list#action_enable_all` | confirmed from APK layout/menu XML |
| ODM-0756 | Actions | Disable all |  | menu action | Menu action | `menu_userscript_list#action_disable_all` | confirmed from APK layout/menu XML |
| ODM-0757 | Actions | Check for updates automatically |  | menu action | checkable | `menu_userscript_list#action_auto_update_check` | confirmed from APK layout/menu XML |
| ODM-0758 | Actions | Import | استيراد | menu action | hidden by default, shown contextually | `menu_userscript_list#action_import` | confirmed from APK layout/menu XML |
| ODM-0759 | Actions | Export | تصدير | menu action | hidden by default, shown contextually | `menu_userscript_list#action_export` | confirmed from APK layout/menu XML |
| ODM-0760 | Actions | Export all |  | menu action | hidden by default, shown contextually | `menu_userscript_list#action_export_all` | confirmed from APK layout/menu XML |
| ODM-0761 | Actions | Delete | حذف | menu action | Menu action | `menu_userscript_list#action_delete` | confirmed from APK layout/menu XML |
| ODM-0762 | Actions | Delete all | حذف الكل | menu action | Menu action | `menu_userscript_list#action_delete_all` | confirmed from APK layout/menu XML |
| ODM-0763 | Actions | View logs |  | menu action | Menu action | `menu_userscript_list#action_view_logs` | confirmed from APK layout/menu XML |

### Userscript logs menu (6)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0764 | Actions | Search | بحث | menu action | Menu action | `menu_userscript_log#action_search` | confirmed from APK layout/menu XML |
| ODM-0765 | Actions | Delete | حذف | menu action | Menu action | `menu_userscript_log#action_delete` | confirmed from APK layout/menu XML |
| ODM-0766 | Actions | Filter | عزل | menu action | Menu action | `menu_userscript_log#action_filter` | confirmed from APK layout/menu XML |
| ODM-0767 | Actions | Settings | الإعدادات | menu action | Menu action | `menu_userscript_log#action_log_settings` | confirmed from APK layout/menu XML |
| ODM-0768 | Actions | Newer logs |  | menu action | Menu action | `menu_userscript_log#action_newer_logs` | confirmed from APK layout/menu XML |
| ODM-0769 | Actions | Older logs |  | menu action | Menu action | `menu_userscript_log#action_older_logs` | confirmed from APK layout/menu XML |

### Reader mode menu (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0770 | Actions | Search | بحث | menu action | Menu action | `reading#action_search` | confirmed from APK layout/menu XML |
| ODM-0771 | Actions | Text to speech | نص إلى حديث | menu action | Menu action | `reading#tts_item` | confirmed from APK layout/menu XML |
| ODM-0772 | Actions | Invert color | عكس اللون | menu action | Menu action | `reading#invert_item` | confirmed from APK layout/menu XML |
| ODM-0773 | Actions | Text size | حجم النص | menu action | Menu action | `reading#text_size_item` | confirmed from APK layout/menu XML |
| ODM-0774 | Actions | Text color | لون النص | menu action | Menu action | `reading#text_color_item` | confirmed from APK layout/menu XML |
| ODM-0775 | Actions | Reset text color & size |  | menu action | Menu action | `reading#text_reset_item` | confirmed from APK layout/menu XML |
| ODM-0776 | Actions | Save | حفظ | menu action | Menu action | `reading#save_item` | confirmed from APK layout/menu XML |

### Main screen (download list) (36)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0777 | Tabs | ALL | الكل | tab | Main-list tab "ALL"; visible tabs selectable via idm_pref_select_tabs; count badge optional (sdcwtn) | `tab_all` | confirmed from strings |
| ODM-0778 | Tabs | DOWNLOADING | جارى التحميل | tab | Main-list tab "DOWNLOADING" | `tab_downloading` | confirmed from strings |
| ODM-0779 | Tabs | FINISHED | المنتهي | tab | Main-list tab "FINISHED" | `tab_finished` | confirmed from strings |
| ODM-0780 | Tabs | ERROR | خطأ | tab | Main-list tab "ERROR" | `tab_error` | confirmed from strings |
| ODM-0781 | Scheduler | SCHEDULED FILES | الملفات المجدولة | tab | Tab listing files queued for the scheduler ("SCHEDULED FILES"; older label "SCHEDULED") | `tab_scheduled_files` | confirmed from strings |
| ODM-0782 | Scheduler | SCHEDULER | جدولة | tab | Tab that hosts the scheduler settings page ("SCHEDULER") | `tab_scheduler` | confirmed from strings |
| ODM-0783 | List | Torrents | ملفات تورينت | tab | Torrents list/filter label in main window | `torrents` | confirmed from strings |
| ODM-0784 | Tabs | Customize home tabs |  | action | String for customising which home tabs are shown/ordered (see idm_pref_select_tabs) | `customize_home_tabs` | confirmed from strings |
| ODM-0806 | Add menu | Add link | إضافة رابط | action | FAB menu item: add a single download link (opens download editor); help text "Use plus button to add a download link" | `add_link` | confirmed from strings |
| ODM-0807 | Add menu | From clipboard | من الحافظة | action | FAB menu item: add download from clipboard link(s) | `from_clipboard` | confirmed from strings |
| ODM-0808 | Add menu | Import from text file | استيراد من ملف نصي | action | FAB menu item: import links from a text file (also .urls files via intent filter) | `import_from_text_file` | confirmed from strings |
| ODM-0809 | Add menu | Add multiple links(1 per line) | اضافة روابط متعددة (واحد لكل سطر ) | action | Add multiple links, one per line (multi-line input) | `add_multiple_links` | confirmed from strings |
| ODM-0810 | Add | Torrent or Magnet link | التورنت او رابط التعقب | action | Add torrent dialog input: torrent URL or magnet link; help text "Use magnet icon to add torrent file or magnet link" | `torrent_magnet_url` | confirmed from strings |
| ODM-0811 | Add | Pick torrent | اخذ التورنت | action | Pick a .torrent file from storage (torrent_picker_row list) | `pick_torrent` | confirmed from strings |
| ODM-0812 | List | Storage: %s free | التخزين: %s فارغ | indicator | Free-storage indicator "Storage: %s free" shown in the main window | `storage_free` | confirmed from strings |
| ODM-0813 | List | Show thumbnail of image & video in download list |  | option | Option string: show image and video thumbnails in the download list (UI placement not verified) | `show_thumbnail_in_download_list` | confirmed from strings |
| ODM-0814 | List | Compact mode |  | option | Option string "Compact mode" (denser list rows; placement not verified) | `compact_mode` | confirmed from strings |
| ODM-0815 | List | Show quick scroll button while scrolling |  | option | Option string: show quick scroll button while scrolling (scroll to top/bottom) | `show_quick_scroll_button` | confirmed from strings |
| ODM-0816 | List | Enable expand/collapse |  | option | Option string: enable expand/collapse of rows/file names | `enable_expand_collapse` | confirmed from strings |
| ODM-0817 | List | Hide not writable message |  | option | Option: hide the "download location not writable" message in the download list | `hide_location_not_writable_title` | confirmed from strings |
| ODM-0818 | List | T:%s F:%s D:%s Q:%s P:%s E:%s | T:%s F:%s D:%s Q:%s P:%s E:%s | indicator | Counter format T/F/D/Q/P/E = total, finished, downloading, queued, paused, errored | `detailed_notification_format` | confirmed from strings |
| ODM-0819 | Selection | Total selected: %d / %d | اجمالي المحدد: %d من %d | indicator | Multi-select mode counter "Total selected: n / m" | `total_selected` | confirmed from strings |
| ODM-0820 | List | Link (Resume: %s) | الرابط (استئناف:%s) | indicator | Row info "Link (Resume: yes/no)" - resume capability shown per download | `link_resume` | confirmed from strings |
| ODM-0920 | Download export | Export download | تصدير التحميل | action | Export a download (with its state) to a file for import elsewhere; "Download exported @ %s" | `export_download` | confirmed from strings |
| ODM-1022 | Cleanup | Delete file(s) from storage as well | حذف الملفات من التخزين كذلك | action | Delete confirmation with checkbox "Delete file(s) from storage as well" | `delete_files_from_storage` | confirmed from strings |
| ODM-1023 | Scoped storage | Android has introduced Scoped storage which restricts file access to apps. %s needs access to %s folder to ... |  | message | Scoped-storage prompt asking the user to grant access to a specific folder; re-grant flow when the wrong folder was granted | `note_android_scoped_storage_changes_part; err_access_to_x_was_granted_need_y_access` | confirmed from strings |
| ODM-1024 | Limits | File too large for this storage's file system (FAT32: at most 4 GB per file) |  | message | Error: file too large for the storage file system (FAT32: at most 4 GB per file); phone storage suggested for files larger than 2GB | `file_too_large_for_location; err_use_phone_storage` | confirmed from strings |
| ODM-1047 | Legacy export | Export settings | تصدير الإعدادات | action | Legacy export settings / import settings to a file ("Settings exported @ %s") | `export_settings; import_settings` | confirmed from strings |
| ODM-1195 | Merge | Use %s option to skip missing parts and merge |  | message | Hint: use "Force file merge" to skip missing parts and merge; "Merge files on Phone storage" variant | `use_force_file_merge_option; merge_file_on_x` | confirmed from strings |
| ODM-1266 | Diagnostics | Capture app log |  | action | Capture app log (LogcatCaptureService) and share log; "Log file saved at %s" | `capture_app_log; share_app_log; LogcatCaptureService` | confirmed from strings |
| ODM-1269 | Battery | Disable battery optimization | تعطيل تحسين البطارية | action | Disable battery optimization prompt/dialog; Samsung "sleeping apps" warning; "Fix background downloading issue" help | `disable_battery_optimization; dialog_battery_optimization; warn_battery_optimization_enabled; warn_samsung_sleeping_apps` | confirmed from strings |
| ODM-1270 | Help | Troubleshoot the issue |  | action | Troubleshooting links: FAQ site (apps2sd.info/idmp/faq), tutorial video, view steps online, Telegram support group, Reddit community | `troubleshoot_the_issue; view_steps_online; telegram_group` | confirmed from strings |
| ODM-1273 | Update | Update app | تحديث التطبيق | action | In-app update check and download ("Downloading update %d"; CheckAppVersion service; REQUEST_INSTALL_PACKAGES); APK variant mismatch note | `update_app; downloading_update; note_apk_mismatch_use_x_version_code_y_or_higher` | confirmed from strings |
| ODM-1274 | Reset | Make sure you have exported the data if it needs to be imported later.Are you sure you want to clear %s data? |  | action | Clear app data and cache with recommended procedure; reset all options | `q_clear_data; clear_idm_data_recommendation; q_reset_options` | confirmed from strings |
| ODM-1285 | Affiliate | VPN not connected, click here to Install NordVPN and download torrents and other files fully anonymous | الشبكة الافتراضية غير متصلة، اضغط هنا لتثبيت الشبكة الافتراضية نورد وتحميل التورنت و ملفات اخرى مجهوله تماما | banner | VPN affiliate offer when VPN is not connected (NordVPN install link; referral commission disclaimer); can be hidden in settings | `vpn_offer; disclaimer_referral_commission; click_install_nordvpn` | confirmed from strings |
| ODM-1287 | Cross-promotion | Remote banner system (banner_details table) |  | banner | Server-driven banners with icon, title, action, colours, country targeting, package-installed conditions, start/end time, is_ad flag; "Sponsored" label; Shoppers Search app promo | `banner_details; sponsored; install_shoppers_search` | inferred from code strings |

### Navigation drawer (21)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0785 | Drawer filters | All files | كل الملفات | filter | File-type filter: All files (drawer filter shown when idm_pref_show_file_types_filter = true) | `all_files` | confirmed from strings |
| ODM-0786 | Drawer filters | Compressed | الملفات المضغوطة | filter | File-type filter/category: Compressed | `compressed` | confirmed from strings |
| ODM-0787 | Drawer filters | Documents | المستندات | filter | File-type filter/category: Documents | `documents` | confirmed from strings |
| ODM-0788 | Drawer filters | Music | الموسيقى | filter | File-type filter/category: Music | `music` | confirmed from strings |
| ODM-0789 | Drawer filters | Programs | البرامج | filter | File-type filter/category: Programs | `programs` | confirmed from strings |
| ODM-0790 | Drawer filters | Videos | الفيديو | filter | File-type filter/category: Videos | `videos` | confirmed from strings |
| ODM-0791 | Drawer filters | Photos | الصور | filter | File-type filter/category: Photos | `photos` | confirmed from strings |
| ODM-0792 | Drawer filters | Apk |  | filter | File-type filter/category: Apk | `apk` | confirmed from strings |
| ODM-0793 | Drawer filters | Others | الأخرى | filter | File-type filter/category: Others | `others` | confirmed from strings |
| ODM-0794 | Drawer filters | Today | اليوم | filter | Time filter: Today (shown when idm_pref_show_time_filter = true) | `today` | confirmed from strings |
| ODM-0795 | Drawer filters | Yesterday |  | filter | Time filter: Yesterday | `yesterday` | confirmed from strings |
| ODM-0796 | Drawer filters | This week | هذا الاسبوع | filter | Time filter: This week | `this_week` | confirmed from strings |
| ODM-0797 | Drawer filters | This month | هذا الشهر | filter | Time filter: This month | `this_month` | confirmed from strings |
| ODM-0798 | Drawer filters | This year | هذه السنه | filter | Time filter: This year | `this_year` | confirmed from strings |
| ODM-0799 | Drawer filters | All time | كل الاوقات | filter | Time filter: All time | `all_time` | confirmed from strings |
| ODM-0800 | Drawer filters | Active downloads | التنزيلات النشطة | filter | Status group: Active downloads | `active_downloads` | confirmed from strings |
| ODM-0801 | Drawer filters | Inactive downloads |  | filter | Status group: Inactive downloads | `inactive_downloads` | confirmed from strings |
| ODM-0802 | Drawer filters | Finished downloads |  | filter | Status group: Finished downloads | `finished_downloads` | confirmed from strings |
| ODM-0803 | Drawer filters | Errored downloads |  | filter | Status group: Errored downloads | `errored_downloads` | confirmed from strings |
| ODM-0804 | Drawer filters | Scheduled downloads |  | filter | Status group: Scheduled downloads | `scheduled_downloads` | confirmed from strings |
| ODM-0805 | Drawer controls | Drawer row types: switch, seekbar, dropdown, text |  | control | Navigation drawer is built from row layouts navigation_switch / navigation_seekbar / navigation_dropdown / navigation_textview (+ _selection variants): quick toggles and sliders live in the drawer | `navigation_switch; navigation_seekbar; navigation_dropdown` | confirmed from APK layout/menu XML |

### Download row (73)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0821 | States | Queued | في قائمة الانتظار | status | Download state | `queued` | confirmed from strings |
| ODM-0822 | States | Connecting | يتصل | status | Download state | `connecting` | confirmed from strings |
| ODM-0823 | States | Downloading | جارى التحميل | status | Download state | `downloading` | confirmed from strings |
| ODM-0824 | States | Paused | متوقف مؤقتاً | status | Download state | `paused` | confirmed from strings |
| ODM-0825 | States | Pausing | جاري الإيقاف | status | Transitional state | `pausing` | confirmed from strings |
| ODM-0826 | States | Stopped | متوقف | status | Download state | `stopped` | confirmed from strings |
| ODM-0827 | States | Completed | تم التحميل | status | Download state | `completed` | confirmed from strings |
| ODM-0828 | States | Errored | اخطأ | status | Download state | `errored` | confirmed from strings |
| ODM-0829 | States | Retrying | إعادة المحاولة | status | Download state while auto-retry is waiting | `retrying` | confirmed from strings |
| ODM-0830 | States | Allocating space | تخصيص مساحة | status | State: pre-allocating file space | `allocating_space` | confirmed from strings |
| ODM-0831 | States | Creating file | إنشاء ملف | status | State: creating (empty) target file | `creating_file` | confirmed from strings |
| ODM-0832 | States | Canceling | إلغاء | status | Transitional state | `canceling` | confirmed from strings |
| ODM-0833 | States | Fetching file details |  | status | State: fetching file details (HEAD/size probe) | `fetching_file_details` | confirmed from strings |
| ODM-0834 | States | Fetching parts list |  | status | State: fetching HLS/DASH segment list | `fetching_parts_list` | confirmed from strings |
| ODM-0835 | States | Merging files (%.1f%%) |  | status | State with percentage: merging segment files | `merging_files_x` | confirmed from strings |
| ODM-0836 | States | Merging video file | دمج ملف الفيديو | status | State: merging video file | `merging_video_file` | confirmed from strings |
| ODM-0837 | States | Converting file (%.1f%%) |  | status | State with percentage: converting file (ffmpeg) | `converting_file_x` | confirmed from strings |
| ODM-0838 | States | Decrypting files (%.1f%%) |  | status | State with percentage: decrypting AES-128 segments | `decrypting_files_x` | confirmed from strings |
| ODM-0839 | States | Decompressing file (%.1f%%) |  | status | State with percentage: decompressing downloaded content (content-encoding) | `decompressing_file_x` | confirmed from strings |
| ODM-0840 | States | Deleting temp files (%.1f%%) |  | status | State with percentage: deleting temp segment files | `deleting_temp_files_x` | confirmed from strings |
| ODM-0841 | States | Moving file (%.1f%%) |  | status | State with percentage: moving file to final/target location | `moving_file_x` | confirmed from strings |
| ODM-0842 | States | Merging audio and video… |  | status | State: merging separately downloaded audio and video | `av_merging` | confirmed from strings |
| ODM-0843 | States | Checking files | فحص الملفات | status | Torrent state: checking files | `checking_files` | confirmed from strings |
| ODM-0844 | States | Downloading metadata | تحميل بيانات التعريف | status | Torrent state: downloading metadata (magnet) | `downloading_metadata` | confirmed from strings |
| ODM-0845 | States | Connecting to peers | الاتصال بالاقران | status | Torrent state: connecting to peers | `connecting_peers` | confirmed from strings |
| ODM-0846 | States | Seeding | يوزع | status | Torrent state: seeding | `seeding` | confirmed from strings |
| ODM-0847 | States | No peers connected | لا اقران متصلين | status | Torrent status text | `no_peers_connected` | confirmed from strings |
| ODM-1198 | Errors | Access denied by server. Resume after sometime |  | message | Server error message | `access_denied_resume_later` | confirmed from strings |
| ODM-1199 | Errors | Access to file forbidden by server | تم منع الوصول الى الملف من قبل الخادم | message | Server error (HTTP 403) | `access_forbidden` | confirmed from strings |
| ODM-1200 | Errors | Access forbidden by server | تم رفض الوصول من قبل الخادم | message | Server error (HTTP 403) | `access_forbidden_server` | confirmed from strings |
| ODM-1201 | Errors | File not found on server | لم يتم العثور على الملف على الخادم | message | Server error (HTTP 404) | `file_not_found_server` | confirmed from strings |
| ODM-1202 | Errors | File part(s) not found on server |  | message | Segment(s) missing on server | `file_parts_not_found_server` | confirmed from strings |
| ODM-1203 | Errors | Authentication failed | فشل المصادقة | message | Authentication failed | `auth_failed` | confirmed from strings |
| ODM-1204 | Errors | Invalid login credentials | اعتماد تسجيل الدخول غير صالح | message | Invalid login credentials | `invalid_login_credentials` | confirmed from strings |
| ODM-1205 | Errors | Invalid login credentials or missing browser cookies | معرِّف دخول (Login) غير صالح او ملفات تعريف ارتباط المتصفح نقاصة (Cookies) | message | Invalid credentials or missing browser cookies | `invalid_login_credentials_missing_browser_cookies` | confirmed from strings |
| ODM-1206 | Errors | Connect error | خطأ في الاتصال | message | Connect error | `connect_error` | confirmed from strings |
| ODM-1207 | Errors | Connection timeout(seconds) | مهلة الاتصال (بالثواني) | message | Connection timeout | `connection_timeout` | confirmed from strings |
| ODM-1208 | Errors | Unable to connect to host name | تعذر الاتصال بالمضيف | message | Unable to connect to host name | `unable_connect_host` | confirmed from strings |
| ODM-1209 | Errors | Unable to resolve host name | تعذر حل اسم المضيف | message | Unable to resolve host name (DNS) | `unable_resolve_host` | confirmed from strings |
| ODM-1210 | Errors | No network connection | لا يتوفر اتصال بالشبكة | message | No network connection | `no_network_connection` | confirmed from strings |
| ODM-1211 | Errors | Wifi not connected | غير متصل بالـ wifi | message | Wifi not connected (Wifi-only downloads wait) | `wifi_not_connected` | confirmed from strings |
| ODM-1212 | Errors | Wifi only is enabled for download(s) but wifi is not connected. Do you want to download using mobile data? | تم تمكين التحميل عبر واي فاي فقط ، لكنك غير متصل بشبكة واي فاي. هل تريد التنزيل باستخدام بيانات الجوال؟ | message | Prompt: Wifi only is enabled but wifi is not connected - use mobile data? | `wifi_only_warning` | confirmed from strings |
| ODM-1213 | Errors | Protocol error | خطأ في البروتوكول | message | Protocol error | `protocol_error` | confirmed from strings |
| ODM-1214 | Errors | IO error | خطأ IO | message | IO error | `io_error` | confirmed from strings |
| ODM-1215 | Errors | http get inputStream error | http تلقت مدخلات خطأ في التدفق | message | HTTP input stream error | `http_in_stream_error` | confirmed from strings |
| ODM-1216 | Errors | UnSupported response code | رمز استجابة غير مدعوم | message | Unsupported response code | `unsupported_response_code` | confirmed from strings |
| ODM-1217 | Errors | Server error |  | message | Server error | `server_error` | confirmed from strings |
| ODM-1218 | Errors | File size mismatch | حجم الملف غير متطابق | message | File size mismatch | `file_size_mismatch` | confirmed from strings |
| ODM-1219 | Errors | Wrong file size sent from the server | خطأ في حجم الملف من الخادم | message | Wrong file size sent from the server | `wrong_filesize_from_server` | confirmed from strings |
| ODM-1220 | Errors | Invalid file type received from server |  | message | Invalid file type received from server | `invalid_filetype_from_server` | confirmed from strings |
| ODM-1221 | Errors | The url returned a web page | تم تحويل الرابط الى صفحة ويب | message | The url returned a web page ("Web page received"; tap to open in a browser) | `url_returned_webpage` | confirmed from strings |
| ODM-1222 | Errors | Download link is expired | انتهت صلاحية رابط التحميل | message | Download link is expired - refresh link | `download_link_expired` | confirmed from strings |
| ODM-1223 | Errors | Refresh download link. If you continue to face issue refresh link after few hours (in some cases more than ... | قم بتحديث رابط التنزيل. في حالة استمرار المشكلة حال بعد بضع ساعات (في بعض الحالات أكثر من 24 ساعة) | message | Refresh download link; if it continues refresh after few hours (sometimes more than 24 hours) | `refresh_link_after_some_time` | confirmed from strings |
| ODM-1224 | Errors | Download resume is not supported by the server | الاستئناف غير مدعوم من قبل الخادم | message | Resume not supported by the server; warning before pausing | `resume_not_supported_server` | confirmed from strings |
| ODM-1225 | Errors | File doesn't exist, it might have been deleted. Resuming the download will corrupt the file so make sure th... |  | message | File missing on storage - resuming will corrupt the file | `file_deleted_resuming_will_corrupt` | confirmed from strings |
| ODM-1226 | Errors | Download link exists but downloaded file doesn't exist |  | message | Download link exists but downloaded file doesn't exist | `note_download_link_exists_but_file_doesnt_exist` | confirmed from strings |
| ODM-1227 | Errors | Invalid file name. Please rename and resume | اسم الملف غير صالح. يرجى إعادة التسمية واستئناف التحميل | message | Invalid file name - rename and resume | `invalid_filename` | confirmed from strings |
| ODM-1228 | Errors | Error creating file | حدث خطأ أثناء إنشاء الملف | message | Error creating file | `error_creating_file` | confirmed from strings |
| ODM-1229 | Errors | Error merging file |  | message | Error merging file / video file | `error_merging_file` | confirmed from strings |
| ODM-1230 | Errors | Error decrypting file |  | message | Error decrypting file; decryption key invalid / not found / file decryption needed | `error_decrypting_file` | confirmed from strings |
| ODM-1231 | Errors | Error moving file: %s |  | message | Error moving file | `error_moving_file` | confirmed from strings |
| ODM-1232 | Errors | There is not enough space left in download location | لا تتوفر مساحة كافية في موقع التنزيل | message | Not enough space left in download location | `not_enough_space` | confirmed from strings |
| ODM-1233 | Errors | Permission denied on download location | تم رفض الاذن على موقع التحميل | message | Permission denied on download location / write permission denied | `err_permission_denied` | confirmed from strings |
| ODM-1234 | Errors | Download location is read only | موقع التحميل للقراءة فقط | message | Download location is read only / mounted read only | `err_read_only` | confirmed from strings |
| ODM-1235 | Errors | Download location not found | لم يتم العثور على موقع التنزيل | message | Download location not found / directory not found | `err_location_not_found` | confirmed from strings |
| ODM-1236 | Errors | Write access denied to SD card. Using Phone/Emulated storage | تم رفض وصول الكتابة الى الذاكره الخارجية. استخدام ذاكرة الهاتف | message | Write access denied to SD card - falling back to phone storage | `write_access_denied_using_phone_storage` | confirmed from strings |
| ODM-1237 | Errors | The folder is not writable. Please use %s menu option in home window to provide write access | المجلد غير قابل للكتابة. الرجاء استخدام %s خيار القائمة في النافذة الرئيسية لتوفير الوصول إلى الكتابة | message | Folder not writable - use "Give Folder permission" menu option | `war_folder_non_writable` | confirmed from strings |
| ODM-1238 | Errors | The download location is not writable. You might have to reinstall the app to fix the issue |  | message | Download location not writable - may require reinstall | `phone_storage_not_writable_reinstall` | confirmed from strings |
| ODM-1239 | Errors | Failed to connect to proxy | أخفق الاتصال بالخادم الوكيل | message | Proxy errors: failed to connect, cannot resolve proxy host, proxy requires authentication, invalid proxy credentials, protocol error for proxy | `err_connect_proxy; unable_resolve_host_proxy; proxy_requires_auth; invalid_login_credentials_proxy; protocol_error_proxy` | confirmed from strings |
| ODM-1240 | Errors | I2P is not running. |  | message | I2P / Orbot state messages: I2P not running, tunnels not ready, install Orbot prompt, "use Tor?" / "use I2P?" prompts | `i2p_not_running; i2p_tunnels_not_ready; install_orbot; use_tor_prompt; use_i2p_prompt` | confirmed from strings |
| ODM-1241 | Errors | Download stopped because battery level was below %d%% |  | message | Download stopped because battery level was below N% | `download_stopped_battery_level_below_x` | confirmed from strings |
| ODM-1242 | Errors | Torrent file is invalid | ملف التورنت غير صالح | message | Torrent errors: file invalid / missing, link invalid, already exists, already downloading, already finished, not running, unable to create torrent file | `torrent_file_invalid; torrent_file_missing; torrent_link_invalid; torrent_exists` | confirmed from strings |
| ODM-1247 | System DownloadManager | Android DownloadManager supports only flagged direct HTTP(S) downloads |  | message | Android DownloadManager supports only flagged direct HTTP(S) downloads; entry not found; unavailable | `system_download_manager_direct_http_only; system_download_manager_*` | confirmed from strings |

### Add download dialog (52)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0848 | Download editor | Download link | رابط التحميل | field | URL field (multi-line URI input) with copy / share / paste / show-hide toggles and an edit button | `new_download:link` | confirmed from APK layout/menu XML |
| ODM-0849 | Download editor | Stream link (linkStream) |  | action | Icon to stream the link in an external player ("Stream using"; error "No streaming app found") | `new_download:linkStream` | confirmed from APK layout/menu XML |
| ODM-0850 | Download editor | Preview audio/video (preview_audio_video) |  | action | Icon to preview audio/video before downloading | `new_download:preview_audio_video` | confirmed from APK layout/menu XML |
| ODM-0851 | Download editor | Open in browser (open_browser) |  | action | Icon in dialog title to open the link in the built-in browser | `new_download:open_browser` | confirmed from APK layout/menu XML |
| ODM-0852 | Download editor | Storage info (storage_info) |  | action | Icon opening storage info (Total / Used / Free) for the target location | `new_download:storage_info` | confirmed from APK layout/menu XML |
| ODM-0853 | Download editor | This is a secure url |  | indicator | Secure-URL mode: link is hidden ("This is a secure url"), with Refresh link button; secure links cannot be exported | `new_download:secureUri` | confirmed from APK layout/menu XML |
| ODM-0854 | Encrypted HLS | Decryption key (base64 format) |  | field | Manual AES-128 decryption key (base64, 16 bytes) for encrypted HLS | `new_download:decryption_key` | confirmed from APK layout/menu XML |
| ODM-0855 | Encrypted HLS | Decryption iv (base64 format) |  | field | Optional AES IV (base64); hint "leave empty if not sure" | `new_download:decryption_iv` | confirmed from APK layout/menu XML |
| ODM-0856 | Headers | Download/Referer page link |  | field | Download/Referer page link field (collapsible; hint "leave empty if not sure") | `new_download:referrer` | confirmed from APK layout/menu XML |
| ODM-0857 | Download editor | Save as | حفظ باسم | field | File name field ("Save as:") via layout_filename | `new_download:layout_filename` | confirmed from APK layout/menu XML |
| ODM-0858 | Download editor | Size | الحجم | indicator | Size line (probed from server; "~" prefix marks a guessed size) | `new_download:size` | confirmed from APK layout/menu XML |
| ODM-0859 | Add | Select files | تحديد الملفات | action | Button: select files inside the torrent (visible for torrents) | `new_download:select_torrent_files` | confirmed from APK layout/menu XML |
| ODM-0860 | Add | Edit trackers | تعديل المتتبعين | action | Button: edit trackers before adding the torrent | `new_download:edit_trackers` | confirmed from APK layout/menu XML |
| ODM-0861 | Download editor | Download Location | موقع التحميلات | field | Download location field with recent-folders button and folder browser | `new_download:location; fmDestRecent; fmDestBrowse` | confirmed from APK layout/menu XML |
| ODM-0862 | Download editor | Save to external SD card | حفظ إلى بطاقة الذاكرة الخارجية | checkbox | Checkbox: save to external SD card (shown when SD card present) | `new_download:cbSdcard` | confirmed from APK layout/menu XML |
| ODM-0863 | Download editor | If possible use webpage title as file name while saving webpages |  | checkbox | Checkbox "Use webpage title as file name" (cbUseWebpageTitle; shown for browser captures; label string capture_page_title_title) | `new_download:cbUseWebpageTitle` | confirmed from APK layout/menu XML |
| ODM-0864 | Per-download | Wifi only | وايفاي فقط | checkbox | Per-download "Wifi only" (default checked in layout; effective default follows idm_pref_wifi) | `new_download:cbWifi` | confirmed from APK layout/menu XML |
| ODM-0865 | Per-download | Retry | إعادة المحاولة | checkbox | Per-download "Retry" (default checked) | `new_download:cbRetry` | confirmed from APK layout/menu XML |
| ODM-0866 | Per-download | Use proxy | استخدام البروكسي | checkbox | Per-download "Use proxy" | `new_download:cbProxy` | confirmed from APK layout/menu XML |
| ODM-0867 | Per-download | Hidden file | ملف مخفي | checkbox | Per-download "Hidden file" (hidden from media scanner/gallery; DB column hidden) | `new_download:cbHidden` | confirmed from APK layout/menu XML |
| ODM-0868 | Per-download | Use advance download method | استخدام طريقة التحميل المتقدم | checkbox | Per-download "Use advance download method": extra parts are created but queued and started when other parts finish; may use additional data | `new_download:cbAdvanceDownload` | confirmed from APK layout/menu XML |
| ODM-0869 | Per-download | Sequential download | التحميل المتتابع | checkbox | Per-torrent "Sequential download" (visible for torrents) | `new_download:cbSequential` | confirmed from APK layout/menu XML |
| ODM-0870 | Per-download | Disable file move |  | checkbox | Per-download "Disable file move" (visible when move-after-finish automation is on) | `new_download:cbDisableFileMove` | confirmed from APK layout/menu XML |
| ODM-0871 | Per-download | Advance option | خيارات متقدمة | checkbox | "Advance option" checkbox reveals category, parts, speed limits, user agent, authorization | `new_download:cbAdvanceOption` | confirmed from APK layout/menu XML |
| ODM-0872 | System DownloadManager | Use system download manager (1DM+ can't manage this download) |  | checkbox | Hand the download to Android DownloadManager ("1DM+ can't manage this download"); only flagged direct HTTP(S) | `new_download:cbSystemDownloadManager` | confirmed from APK layout/menu XML |
| ODM-0873 | Categories | Category | الفئة | list | Category spinner (file-type folder: Compressed, Documents, Music, Programs, Videos, Photos, Apk, Others...) | `new_download:category` | confirmed from APK layout/menu XML |
| ODM-0874 | Per-download | Number of parts | عدد الأجزاء | seekbar | Per-download parts slider 1-32 (SeekBar max 31; label placeholder "Number of parts: 4") | `new_download:sliderThreadNum` | confirmed from APK layout/menu XML |
| ODM-0875 | Per-download | Download speed limit | حدود سرعة التحميل | seekbar | Per-download download speed limit slider, 8.0KB/s ... MAX (SeekBar 0-100) | `new_download:sliderSpeed` | confirmed from APK layout/menu XML |
| ODM-0876 | Per-download | Upload speed limit | حدود سرعة الرفع | seekbar | Per-torrent upload speed limit slider, 1.0KB/s ... MAX (SeekBar 0-100) | `new_download:sliderUpSpeed` | confirmed from APK layout/menu XML |
| ODM-0877 | Per-download | User Agent | وكيل المستخدم | list | Per-download User Agent spinner | `new_download:userAgent` | confirmed from APK layout/menu XML |
| ODM-0878 | Authorization | Use authorization | استخدام التفويض | field | HTTP authorization block: username + password fields | `new_download:user; pass` | confirmed from APK layout/menu XML |
| ODM-0879 | Authorization | Save password | حفظ كلمة المرور | checkbox | Save the credentials for the host (stored in credentials table) | `new_download:savepassword` | confirmed from APK layout/menu XML |
| ODM-0880 | Authorization | Use the password for all subdomains (Note: use this option carefully since it'll pass the credential to all... |  | checkbox | Use the saved password for all subdomains (warning: passes credential to all subdomains) | `new_download:use4Subdomain` | confirmed from APK layout/menu XML |
| ODM-0881 | Duplicate handling | Add duplicate with numbered file name | إضافة نسخة مكررة باستخدام اسم الملف مرقم | action | Duplicate dialog option: add duplicate with numbered file name | `add_duplicate_file` | confirmed from strings |
| ODM-0882 | Duplicate handling | Add with numbered file name | إضافة مع اسم الملف مرقم | action | Duplicate dialog option: add with numbered file name | `add_numbered_file` | confirmed from strings |
| ODM-0883 | Duplicate handling | Overwrite existing file | الكتابة على المستند الموجود | action | Duplicate dialog option: overwrite existing file | `overwrite_file` | confirmed from strings |
| ODM-0884 | Duplicate handling | Overwrite existing file and remove old download link | الكتابة فوق الملف الموجود وإزالة رابط التحميل القديم | action | Duplicate dialog option: overwrite existing file and remove old download link | `overwrite_file_remove_download` | confirmed from strings |
| ODM-0885 | Duplicate handling | Redownload file and remove old download link |  | action | Duplicate dialog option: redownload file and remove old download link | `redownload_file_remove_download` | confirmed from strings |
| ODM-0886 | Duplicate handling | Rename file and download | إعادة تسمية الملف وتحميله | action | Duplicate dialog option: rename file and download | `rename_file_and_download` | confirmed from strings |
| ODM-0887 | Duplicate handling | Update existing download link | تحديث رابط التحميل الحالي | action | Duplicate dialog option: update existing download link (refresh URL of existing item) | `update_existing_link` | confirmed from strings |
| ODM-0888 | Duplicate handling | Add anyway | اضافة على اية حال | action | Duplicate dialog option: add anyway | `add_anyway` | confirmed from strings |
| ODM-0889 | Duplicate handling | Open existing |  | action | Duplicate dialog option: open the existing file/download | `open_existing` | confirmed from strings |
| ODM-0890 | Download editor | A possible download link for the requested link is found. It may not be correct though | تم العثور على رابط تنزيل ممكن للارتباط المطلوب. قد لا يكون صحيحا على الرغم من ذلك | message | Editor suggests a "possible download link" extracted for a requested webpage link | `possible_download_link` | confirmed from strings |
| ODM-0891 | Download editor | Select any file to download. (%s represents a possible download link for the requested link) | حدد اي ملف لتنزيله. (/%s يمثل رابط تحميل ممكن للارتباط المطلوب ) | message | Multi-result picker: "Select any file to download" | `select_any_file_1` | confirmed from strings |
| ODM-0892 | Download editor | Server returned an invalid file type %s. If you know the correct file type (e.g. audio, video, image etc) p... |  | message | Warning when server returns an unexpected MIME type; user may change file extension before downloading | `invalid_mime_type_from_server` | confirmed from strings |
| ODM-0893 | Download editor | Use link text as file name |  | action | Option: use link text as file name | `use_link_text_title` | confirmed from strings |
| ODM-0894 | Checksum | Validate file after download (Checksum) |  | option | Option string: validate file after download (checksum) | `validate_file_checksum` | confirmed from strings |
| ODM-0895 | Download editor | Keep folder structure while downloading |  | option | Option string: keep folder structure while downloading (folder downloads e.g. Mega) | `keep_folder_structure_while_downloading` | confirmed from strings |
| ODM-1016 | Recent folders | Recent folders list (recent_folders table) |  | action | Recently used download folders offered through the fmDestRecent button | `recent_folders` | inferred from code strings |
| ODM-1244 | Errors | Can only download "http" or "https" URLs. | روابط التحميل فقط \"http\"أو \"https\ | message | Can only download "http" or "https" URLs (WebView download listener) | `cannot_download` | confirmed from strings |
| ODM-1245 | Errors | Valid url not found | لم يتم العثور على رابط صالح | message | Valid url not found / invalid url / no link found | `err_invalid_url` | confirmed from strings |
| ODM-1246 | Errors | Download link already exists! | رابط التحميل موجود مسبقاً! | message | Download link already exists / file already exists | `download_exists` | confirmed from strings |

### Video + audio download dialog (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0896 | Video+audio | Video + audio download |  | screen | Dedicated editor for separate video and audio streams merged after download (new_download_audio_video) | `new_download_audio_video` | confirmed from APK layout/menu XML |
| ODM-0897 | Video+audio | Video link |  | field | Video link field | `new_download_audio_video:video_link` | confirmed from APK layout/menu XML |
| ODM-0898 | Video+audio | Audio link |  | field | Audio link field | `new_download_audio_video:audio_link` | confirmed from APK layout/menu XML |
| ODM-0899 | Video+audio | %1$s (video %2$s + audio %3$s) |  | indicator | Size shown as total (video X + audio Y) | `av_size_breakdown` | confirmed from strings |
| ODM-0900 | Video+audio | Merge audio and video |  | action | Merge audio and video (ffmpeg mux); result message "Merged into %s" | `av_merge_audio_video` | confirmed from strings |
| ODM-0901 | Video+audio | Delete old files |  | action | After merge: delete old files | `av_delete_old_files` | confirmed from strings |
| ODM-0902 | Video+audio | Delete old links |  | action | After merge: delete old links | `av_delete_old_links` | confirmed from strings |
| ODM-0903 | Video+audio | Enter both the video link and the audio link |  | message | Validation: both links required; links must differ; must be direct media links; size may be unknown | `av_err_links_required; av_err_same_links; av_link_not_media_file; av_link_size_unknown` | confirmed from strings |

### Batch download dialog (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0904 | Batch download | Use the asterisk(*) wildcard for the file name pattern. For example: http://www.domain.com/images/img*.jpg | استخدم علامة النجمة(*) لنوع اسم الملف. مثال على ذلك: http://www.domain.com/images/img*.jpg | field | Pattern URL with asterisk (*) wildcard, e.g. http://www.domain.com/images/img*.jpg | `new_download_batch:link` | confirmed from APK layout/menu XML |
| ODM-0905 | Batch download | Number | عدد | option | Numeric range mode: From (default 0), To (default 100), Digits (zero-padding width, default 1) | `new_download_batch:rbNumber; fromNumber; toNumber; digitsNumber` | confirmed from APK layout/menu XML |
| ODM-0906 | Batch download | Letter range (rbLetter) |  | option | Letter range mode: From a To z, single character each, with "case sensitive" label | `new_download_batch:rbLetter; fromLetter; toLetter` | confirmed from APK layout/menu XML |
| ODM-0907 | Batch download | No wildcard(*) character in download link | لا حرف بدل(*) في رابط التحميل | indicator | Live preview line / validation "No wildcard(*) character in download link" | `new_download_batch:previewText` | confirmed from APK layout/menu XML |
| ODM-0908 | Batch download | Discard links with error | تجاهل الروابط مع الخطأ | checkbox | Discard links with error (default checked) | `new_download_batch:cbDiscardError` | confirmed from APK layout/menu XML |
| ODM-0909 | Batch download | Discard duplicate links | تجاهل الروابط المكررة | checkbox | Discard duplicate links | `new_download_batch:cbDiscardDuplicate` | confirmed from APK layout/menu XML |
| ODM-0910 | Batch download | Skip server connection | تخطي اتصال الخادم | checkbox | Skip server connection (add links without probing each URL) | `new_download_batch:cbSkipServerConnection` | confirmed from APK layout/menu XML |
| ODM-0911 | Batch download | Shared per-download options in batch dialog |  | option | Wifi only, Retry, Use proxy, Hidden file, Advance download method, Advance option (parts 1-32, speed limit, User Agent, authorization, save password) | `new_download_batch` | confirmed from APK layout/menu XML |

### Change settings dialog (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0912 | Change settings | Change settings | تغيير الاعدادات | screen | Bulk/individual change of: Wifi only, Retry, Use proxy, skip-if-url-exists, skip-if-file-exists, advance method, disable file move, download and upload speed limits, parts 1-32, download location | `change_settings_dialog` | confirmed from APK layout/menu XML |
| ODM-0913 | Duplicate handling | Skip download if url exists |  | checkbox | Skip download if url exists | `change_settings_dialog:cbSkipDuplicateUrl` | confirmed from APK layout/menu XML |
| ODM-0914 | Duplicate handling | Skip download if file exists |  | checkbox | Skip download if file exists | `change_settings_dialog:cbSkipDuplicateFile` | confirmed from APK layout/menu XML |

### Browser multi-link download dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0915 | Multi-link | Multi-link download options (dialog_browser_multi_link_download) |  | screen | Options applied to several captured links at once: Wifi only, Retry, proxy, advance method, speed limits, parts, location, use webpage title, title used as filename | `dialog_browser_multi_link_download` | confirmed from APK layout/menu XML |

### Import links dialog (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0916 | Import | Import from text file | استيراد من ملف نصي | screen | Import list: select all, skip server connection, hide/show duplicate, per-row selection, target location with recent folders | `import_urls` | confirmed from APK layout/menu XML |
| ODM-0917 | Import | Hide duplicate | اخفاء النسخة المكررة | checkbox | Hide duplicate / Show duplicate toggle in import list | `import_urls:cbHideDuplicate` | confirmed from APK layout/menu XML |
| ODM-0918 | Import | Total links imported: %s | إجمالي الروابط التي تم استيرادها: %s | indicator | Result "Total links imported: %s"; "%d links added to download queue" | `total_links_imported` | confirmed from strings |

### Import download dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0919 | Download export | Import download (exported in 1DM download format) |  | screen | Import a single download exported in 1DM download format: link, file name, size, location, Wifi only, Retry, proxy, advance method | `import_download` | confirmed from APK layout/menu XML |

### Export links dialog (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0921 | Export links | Export all download links |  | option | Export scope: all download links | `export_all_download_links` | confirmed from strings |
| ODM-0922 | Export links | Export only selected download links |  | option | Export scope: only selected download links | `export_only_selected_download_links` | confirmed from strings |
| ODM-0923 | Export links | Export file name as well |  | option | Export file name as well (link + file name) | `export_file_name` | confirmed from strings |
| ODM-0924 | Export links | Export download links to a text file | تصدير روابط التحميل الى ملف نصي | action | Export download links to a text file | `export_download_links_txt_file` | confirmed from strings |

### Download properties dialog (18)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0925 | Properties | Hash | توقيع رقمي | field | Info hash (torrents) | `download_property:hash` | confirmed from APK layout/menu XML |
| ODM-0926 | Properties | Name | الاسم | field | File name | `download_property:name` | confirmed from APK layout/menu XML |
| ODM-0927 | Properties | Download page | تنزيل الصفحة | field | Download (referer) page | `download_property:page` | confirmed from APK layout/menu XML |
| ODM-0928 | Properties | Download link | رابط التحميل | field | Download link | `download_property:url` | confirmed from APK layout/menu XML |
| ODM-0929 | Properties | Path | المسار | field | Path on storage | `download_property:path` | confirmed from APK layout/menu XML |
| ODM-0930 | Properties | Wifi only | وايفاي فقط | field | Wifi only flag | `download_property:wifi_only` | confirmed from APK layout/menu XML |
| ODM-0931 | Properties | Resume | استئناف | field | Resume supported (yes/no) | `download_property:resume` | confirmed from APK layout/menu XML |
| ODM-0932 | Properties | Size | الحجم | field | Size | `download_property:size` | confirmed from APK layout/menu XML |
| ODM-0933 | Properties | Finished | المنتهي | field | Finished bytes | `download_property:finished` | confirmed from APK layout/menu XML |
| ODM-0934 | Properties | Speed | السرعة | field | Current speed; string "Average speed" also present | `download_property:speed; average_speed` | confirmed from APK layout/menu XML |
| ODM-0935 | Properties | Date added |  | field | Date added | `download_property:date_added` | confirmed from APK layout/menu XML |
| ODM-0936 | Properties | Active time | وقت التشغيل | field | Active time (time spent downloading) | `download_property:active_time` | confirmed from APK layout/menu XML |
| ODM-0937 | Properties | Date completed |  | field | Date completed | `download_property:date_completed` | confirmed from APK layout/menu XML |
| ODM-0938 | Properties | Additional information |  | field | Additional information table (up to 5 label/value rows, loaded asynchronously; e.g. duration, bitrate, resolution) | `download_property:additional_information` | confirmed from APK layout/menu XML |
| ODM-0939 | Checksum | MD5 checksum | MD5 الاختباري | action | Calculate MD5 checksum on demand; copy to clipboard | `download_property:calculateMd5` | confirmed from APK layout/menu XML |
| ODM-0940 | Checksum | SHA-256 checksum (calculateSha256) |  | action | Calculate SHA-256 checksum on demand ("%s checksum") | `download_property:calculateSha256; x_checksum` | confirmed from APK layout/menu XML |
| ODM-0941 | Checksum | Compare with the hash in clipboard |  | action | Compare computed hash with the hash in clipboard; results "Hash matched" / "Hash didn't match" | `compare_with_hash_in_clipboard; hash_matched; hash_didnt_matched` | confirmed from strings |
| ODM-0942 | Properties | Copy file name to clipboard | نسخ اسم الملف إلى الحافظة | action | Copy file name / path / link / download-page url to clipboard from properties | `copy_filename_clipboard; copy_path_clipboard; copy_link_clipboard; copy_page_url_clipboard` | confirmed from strings |

### Scheduler screen (17)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0943 | Scheduler | Schedule downloads | جدولة التنزيلات | switch | Master checkbox "Download files on a schedule" (default off) | `scheduler:scheduler` | confirmed from APK layout/menu XML |
| ODM-0944 | Scheduler | Start time | وقت البدء | time | Start time picker (validation: must be greater than 12:00 A.M) | `scheduler:start` | confirmed from APK layout/menu XML |
| ODM-0945 | Scheduler | Stop time | وقت الايقاف | time | Stop time picker (empty, or at least 2 minutes after start; cannot equal start; cannot be 12:00 A.M) | `scheduler:stop` | confirmed from APK layout/menu XML |
| ODM-0946 | Scheduler | Use system alarm clock for scheduling |  | switch | Use system alarm clock for scheduling (use if scheduler is not starting on time); default off; needs SCHEDULE_EXACT_ALARM | `scheduler:alarm_clock` | confirmed from APK layout/menu XML |
| ODM-0947 | Scheduler | Wifi only | وايفاي فقط | switch | Scheduler: download only if wifi is connected (default on) | `scheduler:wifi` | confirmed from APK layout/menu XML |
| ODM-0948 | Scheduler | Switch on wifi | تشغيل wifi | switch | Switch on wifi before download scheduler starts (default on) | `scheduler:wifiOn` | confirmed from APK layout/menu XML |
| ODM-0949 | Scheduler | Switch off wifi | إيقاف wifi | switch | Switch off wifi after download scheduler stops | `scheduler:wifiOff` | confirmed from APK layout/menu XML |
| ODM-0950 | Scheduler | Custom retry count |  | edit | Custom retry count for scheduled runs (default "Default") | `scheduler:custom_retry_count` | confirmed from APK layout/menu XML |
| ODM-0951 | Scheduler | Scheduler speed limit (speedLimit) |  | seekbar | Speed limit slider (0-100) with enabling checkbox for scheduled runs | `scheduler:speedLimit; speedLimitCB` | confirmed from APK layout/menu XML |
| ODM-0952 | Scheduler | Disable notifications | تعطيل الاشعارات | switch | Disable notifications for silent mode | `scheduler:notification` | confirmed from APK layout/menu XML |
| ODM-0953 | Scheduler | Enable vibration | تفعيل الاهتزاز | switch | Enable vibration after downloads are finished or stopped | `scheduler:vibrate` | confirmed from APK layout/menu XML |
| ODM-0954 | Scheduler | Enable sound | تفعيل الصوت | switch | Enable sound after downloads are finished or stopped | `scheduler:sound` | confirmed from APK layout/menu XML |
| ODM-0955 | Scheduler | Select ringtone | حدد نغمة | ringtone | Select ringtone for scheduler completion | `scheduler:ringtone` | confirmed from APK layout/menu XML |
| ODM-0956 | Scheduler | Recurrence picker (recurrencepicker) |  | recurrence | Recurrence dialog layouts and strings: repeat hourly/daily/weekly/monthly/yearly, every N, on weekdays, nth weekday of month, end forever / until date / for N events; "Every weekday (Mon-Fri)", "Every 2 Days" | `recurrencepicker; recurrence_freq; freq_daily; every_weekday` | confirmed from APK layout/menu XML |
| ODM-0957 | Scheduler | Note: If you use a task killer to kill the app or kill the app from recent tasks list, scheduler will not w... | ملاحظة: إذا كنت تستخدم قاتل المهمات لقتل التطبيق أو قتل التطبيق من قائمة المهام الأخيرة، الجدولة لن تعمل. لذا يرجى تجنب ذلك! أيضا تأكد من السماح للبيانات في الخلفية الى التطبيق | message | Note: scheduler will not work if the app is killed by a task killer or from recents; background data must be allowed | `scheduler:header` | confirmed from APK layout/menu XML |
| ODM-0958 | Scheduler | Download(s) scheduled! | جدولة التنزيلات | message | Toasts: "Download(s) scheduled!", "Download scheduler stopped!", "You can set the scheduler now" | `downloads_scheduled; download_scheduler_stopped` | confirmed from strings |
| ODM-0959 | Scheduler | In order to use download scheduler the app requires schedule alarms permission. Do you want to continue? |  | permission | Prompt to grant schedule-alarms permission required by the download scheduler | `desc_schedule_alarm_access` | confirmed from strings |

### Grabber screen (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0960 | Grabber | Grabber | التقاط | screen | Link grabber: paste text or select a file with URLs/pages to scan; note says use browser Grabber for pages needing Javascript | `dialog_grabber` | confirmed from APK layout/menu XML |
| ODM-0961 | Grabber | Recursion level |  | edit | Recursion level (default 1, max 2 digits) with warning about slow grabbing at high levels | `dialog_grabber_level:levelCount` | confirmed from APK layout/menu XML |
| ODM-0962 | Grabber | Recurse into pages which are from same domain only |  | checkbox | Recurse into pages from the same domain only (default off) | `dialog_grabber_level:subdomainsOnly` | confirmed from APK layout/menu XML |
| ODM-0963 | Grabber | Select file types to grab | اختر انواع الملفات لالتقاطها | filter | Select file types to grab (type checklist) before grabbing | `select_file_types_to_grab` | confirmed from APK layout/menu XML |
| ODM-0964 | Grabber | Grabber filter (grabber_filter_dialog) |  | filter | Filter results by minimum/maximum size (with unit spinner) and minimum/maximum time (with unit spinner) | `grabber_filter_dialog` | confirmed from APK layout/menu XML |
| ODM-0965 | Grabber | Select tabs to grab |  | action | Browser grabber: select which open tabs to grab | `select_tabs_grabber` | confirmed from strings |
| ODM-0966 | Grabber | Export all page links |  | action | Export all page links / export all processed links | `export_all_page_links; export_all_processed_links` | confirmed from strings |
| ODM-0967 | Grabber | Grabber is already running. Please cancel it or let it finish | الخاطف(Grabber) يعمل. يرجى إلغائه أو تركه حتى ينتهي | message | Only one grabber run at a time; prompts to replace an open grabber or reset its state | `grabber_already_running_cancel_or_finish; q_grabber_already_open; q_reset_grabber_state` | confirmed from strings |

### Captured files list (browser) (10)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0968 | Sniffer | File(s) detected! | تم اكتشاف ملف (ملفات)! | screen | Browser media/resource sniffer list "File(s) detected!"; toolbar download icon shows count | `files_detected; please_check_download_icon_toolbar_for_captured_links` | confirmed from strings |
| ODM-0969 | Sniffer | Captured list filter (dialog_captured_list_filter) |  | filter | Filter by file name, min/max size, min/max time, types Video / Audio / Image / Subtitle / Custom extensions, "Show experimental links", "Show video links which don't have audio", "Save filter settings" | `dialog_captured_list_filter` | confirmed from APK layout/menu XML |
| ODM-0970 | Sniffer | Show experimental links | عرض الروابط التجريبية | checkbox | Show experimental links (default on); note that experimental videos may have audio issues | `dialog_captured_list_filter:cbExperimental` | confirmed from APK layout/menu XML |
| ODM-0971 | Sniffer | Show video links which don't have audio | عرض روابط الفيديو التي لا صوت فيها | checkbox | Show video links which don't have audio (default on); row label "No audio - Use Preview" | `dialog_captured_list_filter:cbNoAudio` | confirmed from APK layout/menu XML |
| ODM-0972 | Sniffer | 1) If the Video player provides multiple video source and video is not captured, please select different vi... |  | message | Help: switch video source / resolution in the page player if video is not captured; "~" marks a guessed size | `hint_video_not_captured` | confirmed from strings |
| ODM-0973 | Sniffer | Note: Always preview link using the %s or %s option from the 3 dot menu before downloading to avoid any iss... |  | message | Note: always preview the link (Preview/Stream) before downloading to avoid no-sound or blank-screen issues | `note_preview_before_downloading` | confirmed from strings |
| ODM-0974 | Encrypted HLS | Click here to view captured AES-128 decryption keys |  | action | View captured AES-128 decryption keys ("AES-128 decryption key(s) detected!"); reset via button; "Play the audio/video and try again" when none | `click_to_view_aes_decryption_key; aes_decryption_key_detected; no_aes_key_found_play_video_try_again` | confirmed from strings |
| ODM-0975 | Convert to audio | Download %s file and convert to audio file |  | action | Download a media file and convert it to an audio file | `download_x_file_and_convert_to_audio` | confirmed from strings |
| ODM-0976 | Sniffer | Download %s files |  | action | Download all N captured files at once | `download_x_files` | confirmed from strings |
| ODM-0977 | Subtitles | Subtitles | الترجمات المصاحبة | feature | Subtitle links are captured automatically (can be disabled) and saved in the Videos folder | `subtitles; idm_pref_disable_subtitle_capture` | confirmed from strings |

### Browser additional file types dialog (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0978 | Sniffer | Disable custom sniffing |  | switch | Disable custom sniffing | `dialog_additional_file_type_sniffer:disable` | confirmed from APK layout/menu XML |
| ODM-0979 | Sniffer | File extension |  | edit | Extra file extensions to capture (no dot; comma/space/tab/newline separated; prefix "!" to ignore) | `dialog_additional_file_type_sniffer:file_extension` | confirmed from APK layout/menu XML |
| ODM-0980 | Sniffer | Content type/Mime type |  | edit | Extra Content-Type / MIME types to capture (prefix "!" to ignore) | `dialog_additional_file_type_sniffer:content_type` | confirmed from APK layout/menu XML |

### Torrent file selection dialog (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0981 | File selection | Folder view | عرض المجلد | checkbox | Folder view toggle in torrent file selection | `torrent_file_selection_dialog:cbFolderView` | confirmed from APK layout/menu XML |
| ODM-0982 | File selection | Select all | تحديد الكل | checkbox | Select all files | `torrent_file_selection_dialog:cbSelectAll` | confirmed from APK layout/menu XML |
| ODM-0983 | File selection | Search file names | البحث في أسماء الملفات | edit | Search file names inside the torrent | `torrent_file_selection_dialog:search` | confirmed from APK layout/menu XML |
| ODM-0984 | File selection | Priority | الأولوية | option | Per-file priority (High / Medium / Normal strings) in torrent files list | `priority; high; medium; normal` | confirmed from strings |

### Torrent details: Status tab (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0985 | Details | Status | الحالة | field | Status tab fields: Status, Speed, Downloaded, Uploaded, Share ratio, ETA, Peers (leechers), Seeders, Active time, Seeding time, Availability, Pieces | `tab_torrent_status` | confirmed from APK layout/menu XML |

### Torrent details: Details tab (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0986 | Details | Torrent info | معلومات التورنت | field | Details tab fields: Hash, Name, Storage path, Total size, Number of files, Speed limits, Date added, Date completed, Comment, Torrent creation date | `tab_torrent_details` | confirmed from APK layout/menu XML |

### Torrent details: Files tab (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0987 | Details | Files | ملفات | field | Files tab with per-file progress rows, sort (default/name/size/progress) and folder navigation (row_up) | `tab_torrent_files` | confirmed from APK layout/menu XML |

### Torrent details: Trackers tab (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0988 | Details | Trackers | المتتبعون | field | Trackers tab listing trackers with status; edit trackers dialog (multi-line box) | `tab_torrent_trackers; dialog_tracker` | confirmed from APK layout/menu XML |

### Torrent details: Peers tab (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0989 | Details | Peers | أقران | field | Peers tab (only when "Display peer info" is enabled) | `tab_torrent_peers` | confirmed from APK layout/menu XML |

### Edit trackers dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0990 | Trackers | Do you want to add trackers to existing download? | هل تريد اضافة المتتبعين للتحميل الحالي؟ | action | Prompt to add trackers to an existing (duplicate) torrent; result "Trackers added to '%s' successfully" | `q_add_trackers; trackers_added_x` | confirmed from strings |

### Torrent settings (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0991 | Trackers | Auto update default trackers from url |  | option | Auto update default trackers from url (option inside "Fetch tracker list" dialog) | `auto_update_default_tracker_from_url` | confirmed from strings |
| ODM-0992 | IP filter | Auto update ip filter file from url |  | option | Auto update IP filter file from url | `auto_update_ip_filter_file_from_url` | confirmed from strings |
| ODM-1243 | Errors | Failed to add IP Filter. Look like file is corrupted or has an incorrect format | فشل اضافة فلتر اي بي . مثل ملف تالف او تنسيق غير صحيح | message | Failed to add IP filter (corrupted or incorrect format) | `ip_filter_add_error` | confirmed from strings |

### Torrent details (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0993 | Details | Download finished before your file changes were applied |  | message | Message when download finished before file-selection changes were applied | `torrent_file_changes_not_applied` | confirmed from strings |

### Limit number of parts for domains (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0994 | Per-domain parts | Limit number of parts for domains |  | screen | List of domain -> max parts rules (add/edit/delete, import/export, delete all) | `activity_domain_part_limit` | confirmed from APK layout/menu XML |
| ODM-0995 | Per-domain parts | Domain | المجال | field | Rule fields: domain, part limit (number), "Use for subdomains as well" | `dialog_save_domain_part_limit` | confirmed from APK layout/menu XML |

### Website download limit (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0996 | Per-site concurrency | Website download limit | حد تنزيل موقع الويب | screen | List of website -> concurrent download limit rules | `activity_website_limit` | confirmed from APK layout/menu XML |
| ODM-0997 | Per-site concurrency | Concurrent download limit | حد التنزيل المتزامن | field | Rule fields: website address, concurrent download limit, match against "Download link" and/or "Download page" (both default on) | `dialog_save_website_limit` | confirmed from APK layout/menu XML |

### Data usage limit dialog (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-0998 | Data usage limit | Data usage limit |  | screen | Data usage limit with three independent profiles (Mobile data, Wifi data, Wifi & mobile data); requires App usage access permission | `dialog_data_usage_limit` | confirmed from APK layout/menu XML |
| ODM-0999 | Data usage limit | Mobile data |  | switch | Mobile data profile: enable, include upload data, session period (number + unit), data limit (MB), current session start/end/usage, reset session | `dialog_data_usage_limit:mobile_data` | confirmed from APK layout/menu XML |
| ODM-1000 | Data usage limit | Wifi data |  | switch | Wifi data profile: enable, include upload, session period, data limit (MB), current session details, reset | `dialog_data_usage_limit:wifi_data` | confirmed from APK layout/menu XML |
| ODM-1001 | Data usage limit | Wifi & mobile data |  | switch | Combined Wifi & mobile data profile with the same fields | `dialog_data_usage_limit:wifi_mobile_data` | confirmed from APK layout/menu XML |
| ODM-1002 | Data usage limit | Count data used by all applications instead of just %s |  | switch | Count data used by all applications instead of just 1DM+ | `dialog_data_usage_limit:use_data_entire_device` | confirmed from APK layout/menu XML |
| ODM-1003 | Data usage limit | Subscriber ID |  | edit | Subscriber ID needed for the mobile data limit; obtained through a separate "Mobile data usage plugin" app (idm.app.mobiledatausageplugin) | `dialog_data_usage_limit:subscriber_id` | confirmed from APK layout/menu XML |
| ODM-1004 | Data usage limit | Data usage has exceeded the limit in current session. To fix it disable the limit or reset the session or i... |  | message | Downloads stop when the session limit is exceeded; user must disable/reset/increase the limit to resume | `data_usage_exceeded_current_session_disable_limit_reset_session_or_increase_limit` | confirmed from strings |

### Move files dialog (6)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1005 | Move after finish | Disable file move |  | switch | Master "Disable file move" | `dialog_move_files_download_finish:disable` | confirmed from APK layout/menu XML |
| ODM-1006 | Move after finish | Target location |  | field | Target location with folder browser | `dialog_move_files_download_finish:location; idm_pref_move_files_download_finish_path` | confirmed from APK layout/menu XML |
| ODM-1007 | Move after finish | Enable file move for non Torrent files |  | checkbox | Enable file move for non-torrent files (default on) | `idm_pref_move_files_download_finish_non_torrent` | confirmed from APK layout/menu XML |
| ODM-1008 | Move after finish | Enable file move for Torrent |  | checkbox | Enable file move for torrents (default on) | `idm_pref_move_files_download_finish_torrent` | confirmed from APK layout/menu XML |
| ODM-1009 | Move after finish | Move files only if source and target paths are on different storage partitions |  | checkbox | Move files only if source and target are on different storage partitions (default on) | `idm_pref_move_files_different_storage` | confirmed from APK layout/menu XML |
| ODM-1010 | Move after finish | Disable cataloging in target location |  | checkbox | Disable cataloging in target location (default on) | `idm_pref_move_file_disable_cataloguing` | confirmed from APK layout/menu XML |

### Download location dialog (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1011 | Download location | Phone/Emulated storage | الهاتف/ محاكي التخزين | option | Storage choice: Phone/Emulated storage (tip: better/stable speed) | `select_download_location:phone_storage` | confirmed from APK layout/menu XML |
| ODM-1012 | Download location | External SD card | الذاكرة الخارجية | option | Storage choice: External SD card (SAF write access tutorial in 5 steps) | `select_download_location:external_sd_card` | confirmed from APK layout/menu XML |
| ODM-1013 | Download location | Custom path | مسار مخصص | option | Storage choice: Custom path (note: slower due to scoped storage restrictions) | `select_download_location:custom_sd_card` | confirmed from APK layout/menu XML |
| ODM-1014 | Download location | Disable cataloging | تعطيل الفهرسة | checkbox | Disable cataloging for the chosen location (single folder instead of per-type folders) | `select_download_location:disable_cataloguing` | confirmed from APK layout/menu XML |

### Folder picker (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1015 | Folder picker | Select folder | حدد مجلدًا | screen | Built-in folder picker with search, sort (date/name/size asc/desc), create folder and optional file chooser | `activity_folder_picker; folder_picker` | confirmed from APK layout/menu XML |

### Copy/Move/Rename dialog (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1017 | File operations | Copy file(s) | نسخ الملفات | action | Copy file(s) to another location with progress ("Copying") | `copy_files` | confirmed from strings |
| ODM-1018 | File operations | Move file(s) | نقل الملفات | action | Move file(s) to another location ("Moving"); warns if the original could not be removed completely | `move_files` | confirmed from strings |
| ODM-1019 | File operations | Rename file | إعادة تسمية الملف | action | Rename file; message if the list kept the old name; "Characters %s not allowed in file name" | `rename_file` | confirmed from strings |

### Advanced Settings (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1020 | Open with | Select default app to open %s files |  | action | Select default app per file type; also "Select file explorer app to open folders" | `select_default_app_to_open_x_files; select_file_explorer_app_to_open_folders` | confirmed from strings |
| ODM-1189 | Inter-app | Capture download requests sent to 1DM/1DM Lite by other apps and download using 1DM+ |  | option | Capture download requests sent to 1DM / 1DM Lite by other apps and download using 1DM+ | `capture_download_requests_sent_to_1dm_free_versions; use_1dm_plus_to_download_links_sent_to_x_by_other_apps` | confirmed from strings |
| ODM-1196 | Conversion | Note: If you enable file conversion external subtitles might get out of sync in some cases |  | message | Note: with file conversion enabled external subtitles might get out of sync | `note_file_conversion_subtitle_out_of_sync` | confirmed from strings |

### Storage info dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1021 | Storage info | Storage info | معلومات التخزين | screen | Storage info: Total / Used / Free per storage; "%s Stats" | `storage_info; storage_details; storage_stats_title` | confirmed from strings |

### Saved passwords (downloader) (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1025 | Saved passwords | Saved passwords | كلمات المرور المحفوظة | screen | List of saved HTTP-auth credentials per domain (update / delete / delete all); note: used for basic authentication only; password applies to subdomains when chosen | `activity_saved_passwords; note_password_manger` | confirmed from APK layout/menu XML |

### Authentication dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1026 | Auth prompt | Sign In | تسجل الدخول | screen | HTTP auth prompt: username, password, Save password (default on), use for all subdomains | `dialog_auth` | confirmed from APK layout/menu XML |

### Backup & Restore (20)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1027 | Backup | Backup location |  | list | Backup location spinner. Providers found in code: Local Storage, Google Drive, Dropbox, Custom Server (REST) | `activity_backup_restore:spinnerProvider` | confirmed from APK layout/menu XML |
| ODM-1028 | Backup | Local Storage |  | option | Provider: Local Storage (folder chosen by user; default folder name 1DMP_Settings_Backups) | `local_storage; LocalStorageProvider` | confirmed from strings |
| ODM-1029 | Backup | Google Drive provider |  | option | Provider: Google Drive (OAuth sign-in, upload, list, delete, storage quota) | `GoogleDriveProvider` | inferred from code strings |
| ODM-1030 | Backup | Dropbox |  | option | Provider: Dropbox (official SDK, OAuth via AuthActivity; manual "Dropbox Access Token" dialog also present) | `dropbox; DropboxProvider; dialog_dropbox_token` | confirmed from strings |
| ODM-1031 | Backup | Custom Server Setup |  | option | Provider: Custom Server (self-hosted REST): API Base URL, API prefix (optional, e.g. /api/v1), username, password, Help, Test Connection | `activity_backup_restore:etApiBaseUrl; etApiPrefix; etUsername; etPassword; btnTestConnection` | confirmed from APK layout/menu XML |
| ODM-1032 | Backup | Data to Backup |  | list | "Data to Backup": selectable data categories with Select all; at least one category required | `activity_backup_restore:tvDataSummary; row_backup_data_category` | confirmed from APK layout/menu XML |
| ODM-1033 | Backup | Backup password (recommended) |  | edit | Backup password (recommended): encrypted backup file; password required to decrypt on restore | `activity_backup_restore:etBackupPassword` | confirmed from APK layout/menu XML |
| ODM-1034 | Backup | Automatic backups |  | switch | Automatic backups switch (summary Off by default) | `activity_backup_restore:switchSchedule` | confirmed from APK layout/menu XML |
| ODM-1035 | Backup | Run automatically |  | list | "Run automatically" trigger spinner: Periodically / When app opens / When app closes | `activity_backup_restore:spinnerAppAction` | confirmed from APK layout/menu XML |
| ODM-1036 | Backup | Interval (hours) |  | edit | Interval (hours); runs only when last successful backup is at least this old | `activity_backup_restore:etFrequencyHours` | confirmed from APK layout/menu XML |
| ODM-1037 | Backup | Backups to keep |  | edit | Backups to keep (retention; 0 = unlimited); older backups deleted after an automatic backup | `activity_backup_restore:etMaxBackups` | confirmed from APK layout/menu XML |
| ODM-1038 | Backup | Wifi only | وايفاي فقط | switch | Automatic backup over Wifi only | `activity_backup_restore:switchWifiOnly` | confirmed from APK layout/menu XML |
| ODM-1039 | Backup | Backup |  | action | Backup now (progress: Preparing / Uploading backup) | `activity_backup_restore` | confirmed from APK layout/menu XML |
| ODM-1040 | Backup | Restore |  | action | Restore from a chosen backup (confirmation: overwrites current data; password prompt; partial restore warnings) | `activity_backup_restore; dialog_backup_selection` | confirmed from APK layout/menu XML |
| ODM-1041 | Backup | Delete Backups |  | action | Delete backups (multi-select bottom sheet with search and filter: all / password protected / without password) | `bottom_sheet_backup_files` | confirmed from APK layout/menu XML |
| ODM-1042 | Backup | Last successful backup: %s |  | indicator | Last successful backup time and last error; storage capacity / backup size info | `last_backup_at; last_backup_error; backup_storage_capacity` | confirmed from strings |
| ODM-1043 | Backup | Save all settings |  | action | Save all settings (unsaved-changes prompt on leave) | `activity_backup_restore:btnSave` | confirmed from APK layout/menu XML |
| ODM-1044 | Backup | Select providers to reset |  | action | Reset configurations: select providers to reset | `reset_configurations_title` | confirmed from strings |
| ODM-1045 | Backup | Continue without encryption? Passwords and tokens will be in raw format, which is a security risk. |  | message | Browser passwords need encryption or explicit confirmation to be backed up unencrypted (raw passwords and tokens are a security risk) | `browser_passwords_raw_backup_warning` | confirmed from strings |
| ODM-1046 | Backup | Backup file associations (.1dmbak, .idmbak, .1dmpw, .1dmus) |  | file type | Intent filters register backup, password-export and userscript-export file extensions; MIME application/vnd.1dm.backup | `AndroidManifest: pathPattern .1dmbak .idmbak .1dmpw .1dmus` | confirmed from manifest |

### Hosts & filters (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1048 | Adblock | Enable cosmetic filters to hide html elements |  | switch | Enable cosmetic filters to hide html elements | `dialog_adblocker_filter_settings:enable_cosmetic_filters` | confirmed from APK layout/menu XML |
| ODM-1049 | Adblock | Enable generic cosmetic filters (Note: it may add some delay in initial page request but it'll block more ads) |  | switch | Enable generic cosmetic filters (more ads blocked, slight delay on initial request) | `dialog_adblocker_filter_settings:enable_generic_cosmetic_filters` | confirmed from APK layout/menu XML |
| ODM-1050 | Adblock | Save raw filter lines while building the filter engine so they can be viewed in page resource list |  | switch | Save raw filter lines while building the engine so they can be viewed in the page resource list | `dialog_adblocker_filter_settings:save_raw_filter_lines` | confirmed from APK layout/menu XML |
| ODM-1051 | Adblock | Enable filter auto update |  | switch | Enable filter auto update with interval in days (max 3 digits) | `dialog_adblocker_filter_settings:enable_auto_update; auto_update_interval` | confirmed from APK layout/menu XML |
| ODM-1052 | Adblock | Number of parts used for filter download |  | edit | Number of parts used for filter download (max 2 digits) | `dialog_adblocker_filter_settings:number_of_parts` | confirmed from APK layout/menu XML |
| ODM-1053 | Adblock | Enable iframe url caching so they can be matched & blocked (Note: it may add some delay in initial page req... |  | option | Enable iframe url caching so they can be matched and blocked | `enable_cache_iframe_urls` | confirmed from strings |
| ODM-1067 | Adblock | Default filter lists (built-in subscriptions) |  | feature | URLs embedded in code: EasyList, EasyPrivacy, EasyList Germany, ABP anti-adblock, AdGuard filters (ublock builds 2,3,4,9,11,14,17,19; windows 1,13), uBlock Origin filters / privacy / badware / resource-abuse / unbreak / quick-fixes / annoyances, Fanboy annoyance / cookiemonster / indian, ABPindo, HaGeZi Pro, OISD, Energized, 1Hosts Lite, URLhaus malware filter, LegitimateURLShortener, anti-adblock killer, pgl.yoyo hosts, hostsfile.org | `dex strings: filter list URLs` | inferred from code strings |
| ODM-1068 | Adblock | Scriptlet / redirect resources (uBlock-style) |  | feature | assets/adblocker contains noop media/js/html redirect resources and scriptlets (noeval, nobab, nofab, window.open-defuser, popads, google-ima shim, click2load) and js_resources.txt | `assets/adblocker/*` | inferred from code strings |

### Add filter source dialog (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1054 | Adblock | Filter name (optional) |  | field | Filter source: name (optional; empty uses list title), Online file URL or Local file path, Enable filter, Download filter, Trusted filter source (may run scriptlets/raw JavaScript) | `dialog_add_filter_source` | confirmed from APK layout/menu XML |
| ODM-1055 | Adblock | Trusted filter source |  | checkbox | Trusted filter source: may run powerful scriptlets and raw JavaScript (default off) | `dialog_add_filter_source:trusted` | confirmed from APK layout/menu XML |

### Filter source details (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1056 | Adblock | Details | التفاصيل | field | Source details: name, enabled, source type, source url, source size, source last modified, cache path, cache size, cache last updated, last status text, filter count | `dialog_adblocker_source` | confirmed from APK layout/menu XML |

### Create filter dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1057 | Adblock | Create filter | إنشاء قلاتر | screen | Guided filter builder: action (Block/Allow) + network request type + URL match + origin (first/third party) + exception clause; result editable as filter text | `dialog_create_filter` | confirmed from APK layout/menu XML |

### Manual filters (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1058 | Adblock | Manual filters |  | screen | Manual filter list (network filters, cosmetic filters, high-priority saving); performance warning for very large manual lists | `activity_manual_filters; warn_manual_filter_performance` | confirmed from APK layout/menu XML |

### Disabled filters (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1059 | Adblock | Manage disabled filters |  | screen | "Bad/disabled filters" management screen | `activity_bad_filters_management` | confirmed from APK layout/menu XML |

### Adblock whitelist (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1060 | Adblock | Adblock whitelist |  | screen | Website adblock whitelist + hosts whitelist (import/export text file) | `activity_adblock_whitelist; activity_hosts_whitelist` | confirmed from APK layout/menu XML |

### Hosts management (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1061 | Adblock | Hosts management | ادارة المضيفين | screen | Hosts files: add/view/edit/share/delete local hosts files and online hosts sources; totals of domains / unique domains | `activity_hosts_management; activity_hosts_source_management` | confirmed from APK layout/menu XML |

### Page resources (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1062 | Adblock | Page Resources |  | screen | Per-page resource log with status and type filters; details: page url, resource url, time, resource type, filter type, status, matching filter and its sources, whitelisting filter | `activity_page_resource_list; dialog_page_resource` | confirmed from APK layout/menu XML |

### Browser (37)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1063 | Adblock | Adblock filters are outdated. Do you want to update them? |  | message | Prompt when adblock filters are outdated; rebuild-engine prompts; background rebuild notices | `adblock_filters_outdated; q_rebuild_filter_engine; rebuilding_filters_background` | confirmed from strings |
| ODM-1064 | Adblock | This page wants to add a filter list |  | action | Web pages can offer a filter list subscription (abp: subscribe link); warning for http and for too many lists | `page_wants_to_add_filter_list; warn_add_filter_list_x_y; warn_filter_list_http` | confirmed from strings |
| ODM-1065 | Adblock | Disable Adblocker on this website |  | action | Disable Adblocker on this website / disable and reload | `disable_adblocker_website; disable_adblocker_reload` | confirmed from strings |
| ODM-1066 | Adblock | Fix Adblocker issues |  | action | "Fix Adblocker issues" helper; "Fix all errors" | `fix_adblocker_issue; fix_all_errors` | confirmed from strings |
| ODM-1121 | Preview | Preview video | معاينة الفيديو | action | Preview video / image / link before download (bottomsheet_preview, image_preview, link_preview) | `preview_video; preview_image` | confirmed from strings |
| ODM-1122 | Stream | Stream using | البث باستخدام | action | Stream a media link with an external app ("Stream using") | `stream_using` | confirmed from strings |
| ODM-1132 | Translation | Translate to %s |  | action | Translate bar: translate to X, show original, choose another language, always/never translate this site | `translate_bar_translate_to; translate_bar; bottom_sheet_translation` | confirmed from strings |
| ODM-1148 | One-hand | Hand button to reach the top of the screen |  | feature | Hand mode: hand button to reach the top of the screen (page shifted down by configured height %) | `hand_mode; title_hand_mode` | confirmed from strings |
| ODM-1152 | Cloudflare | Fix cloudflare issue |  | action | Fix cloudflare issue: opens a helper WebView to pass the challenge and reuse cookies | `dialog_cloudflare_issue` | confirmed from APK layout/menu XML |
| ODM-1153 | Cookies | Login using external browser |  | action | Login using external browser: run a provided script in Chrome/Firefox and import cookies back ("%d cookies imported") | `login_external_browser_desc; import_cookies; x_cookies_imported` | confirmed from strings |
| ODM-1154 | Long-press | What would you like to do with this link? | ماذا تريد أن تفعل مع هذا الرابط؟ | action | Link long-press menu: open in new tab / background tab / incognito tab, copy link, copy link text, share link, open link in download editor, download | `dialog_link; copy_link_text; open_link_download_editor` | confirmed from strings |
| ODM-1155 | Long-press | What would you like to do with this image? | ماذا تريد أن تفعل مع هذه الصورة؟ | action | Image long-press menu: view image, download image, copy image link, share image / image link, search by image, open image in Google Lens | `dialog_image; view_image; share_image; open_image_in_google_lens` | confirmed from strings |
| ODM-1156 | Save page | Save page as pdf |  | action | Save page as PDF; save page for offline (saved pages archive); print page | `save_page_as_pdf; saved_pages table` | confirmed from strings |
| ODM-1159 | Tabs | Url stack |  | feature | Url back stack / forward stack viewer per tab | `url_stack; url_back_stack; url_forward_stack` | confirmed from strings |
| ODM-1160 | Tabs | Load all lazy tabs | حمل جميع النوافذ الكسولة ( Lazy Tabs ) | feature | Lazy tab loading (restored tabs load on demand); "Load all lazy tabs"; "%d lazy tabs loaded" | `load_all_lazy_tabs` | confirmed from strings |
| ODM-1161 | Tabs | CPU: %s RAM: %s Open Tabs: %s |  | feature | Resource line "CPU / RAM / Open Tabs" in manage-open-tabs | `x_cpu_y_ram_z_open_tabs` | confirmed from strings |
| ODM-1162 | Tabs | Max Tabs Reached | تم الوصول إلى الحد الاقصى لعلامات التبويب | message | "Max Tabs Reached" limit message | `max_tabs` | confirmed from strings |
| ODM-1163 | SSL | SSL status |  | screen | SSL certificate info dialog: issued to, issued by, issued on, expires on, fingerprint; secure/unsecure status | `dialog_ssl_info` | confirmed from APK layout/menu XML |
| ODM-1164 | Permissions | %s would like to use your %s |  | message | Site permission prompt for camera / microphone / location with per-site remember and default action | `website_request_access_message; remember_my_choice_for_this_website` | confirmed from strings |
| ODM-1165 | QR | Scan QR code |  | action | Scan QR code to open a URL (CAMERA permission) | `scan_qr_code` | confirmed from strings |
| ODM-1166 | Default browser | Set as default browser | التعيين كالمتصفح الرئيسي | action | Prompt to set 1DM+ as default browser | `set_as_default_browser` | confirmed from strings |
| ODM-1173 | Options (strings only) | Stop video auto play in browser | إيقاف التشغيل الذاتي للفيديو في المتصفح | option | Stop video auto play in browser (string only; placement not verified) | `stop_video_auto_play_browser` | confirmed from strings |
| ODM-1174 | Options (strings only) | Close current tab after opening new tab |  | option | Close current tab after opening new tab | `close_current_tab_after_open_new_tab` | confirmed from strings |
| ODM-1175 | Options (strings only) | Capture anchor & image long press event |  | option | Capture anchor and image long press event | `capture_anchor_image_long_press_event` | confirmed from strings |
| ODM-1176 | Options (strings only) | Try to fix the keyboard fluctuation when browser menu is opened while keyboard is open in bottom address ba... |  | option | Try to fix keyboard fluctuation when the browser menu opens in bottom address bar mode | `fix_keyboard_fluctuation_menu_open` | confirmed from strings |
| ODM-1177 | Options (strings only) | Show tabs in navigation drawer | عرض علامات التبويب في درج التنقل | option | Show tabs in navigation drawer | `tabs_in_drawer` | confirmed from strings |
| ODM-1178 | Options (strings only) | Set maximum number of lines for target url shown in the popup/new tab warning dialog | تعيين العدد الأعظم للعدد السطور للرابط المستهدف و المبين في حوار التحذير الخاص بالنافذة المنبثقة أو الجديدة | option | Maximum number of lines for target url in popup/new tab warning dialog | `set_num_line_target_url_popup_war_dialog` | confirmed from strings |
| ODM-1179 | Options (strings only) | Disable download link extraction from webpage html |  | option | Disable download link extraction from webpage html | `disable_download_link_extraction_webpage_html` | confirmed from strings |
| ODM-1180 | Social download button | Enable download button in social media posts if it's supported |  | option | Enable download button in social media posts if supported (injected per-post button; default media capture disabled on those sites) | `enable_download_button_social_media_posts; browser_download_button_injection table` | confirmed from strings |
| ODM-1181 | Themes | Apply custom theme in %s |  | option | Apply custom theme in incognito browser | `apply_custom_theme_incognito` | confirmed from strings |
| ODM-1193 | DRM | DRM video playback choices |  | option | Options array: Block, Allow, Always Ask, Ask and save choice in current session, Ask and save choice in database | `drm_protected_video_handle_array` | confirmed from APK preference XML |
| ODM-1197 | Blob | Saving blob: %s |  | feature | blob: URL download support ("Saving blob", timeouts, tab-closed errors) via service_worker_download.js | `saving_blob_x; blob_download_failed; assets/service_worker_download.js` | confirmed from strings |
| ODM-1248 | Errors | Browser has crashed so it's going to be closed |  | message | Browser crash handling: tabs saved, option to remove crashed tab from saved tabs / remove saved tabs | `browser_crashed_will_be_closed; remove_crashed_tab_from_saved_tabs` | confirmed from strings |
| ODM-1249 | Errors | WebView package not found, Please make sure WebView provider is installed and updated to latest version |  | message | WebView package not found - install/update the WebView provider | `err_make_sure_webview_installed_and_updated` | confirmed from strings |
| ODM-1250 | Errors | Connection to this site is not secure: %1$s Proceed anyway? | الاتصال بهذا الموقع غير آمن: /%1$s المتابعة على أية حال؟ | message | SSL error prompt with reasons (expired, not yet valid, domain mismatch, untrusted, invalid date); Proceed anyway? | `message_insecure_connection` | confirmed from strings |
| ODM-1286 | Affiliate | You may try a vpn to access the website |  | banner | Browser error page VPN suggestion | `webview_vpn_not_connected_part1` | confirmed from strings |
| ODM-1333 | Shortcuts | Add to Homescreen | إضافة إلى الشاشة الرئيسية | shortcut | Pinned shortcuts: add webpage to home screen, create browser shortcut, webpage shortcut dialog (icon + label) | `action_add_to_homescreen; dialog_browser_shortcut; dialog_home_shortcut` | confirmed from strings |

### Block level (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1069 | Adblock | Block normally | حجب بشكل طبيعي | option | Blocking strength strings: Block normally / Block moderately / Block aggressively | `block_normally; block_moderately; block_aggressively` | confirmed from strings |

### Hide element picker (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1070 | Hide element | Hide element |  | screen | In-page element picker: tap element, Parent / Child navigation, Preview, This / All matches, Hide (saves cosmetic filter), Filters panel per domain | `browser_hide_element_picker_controls; element_picker.js` | confirmed from APK layout/menu XML |

### Hide-element rules (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1071 | Hide element | Hide-element rules |  | screen | Hide-element rules manager: search by domain or filter, select all, delete, edit, import/export, bulk review of valid/invalid lines (format example.com##.ad-banner) | `activity HideElementFilterSourceActivity; dialog_hide_element_filter_bulk_review` | confirmed from APK layout/menu XML |

### Password manager (browser) (13)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1072 | Password manager | Enable password manager |  | switch | Enable password manager | `dialog_password_manager_settings:switch_password_manager_enabled` | confirmed from APK layout/menu XML |
| ODM-1073 | Password manager | Enable Android system Autofill |  | switch | Enable Android system Autofill | `dialog_password_manager_settings:switch_system_autofill_enabled` | confirmed from APK layout/menu XML |
| ODM-1074 | Password manager | Enable Biometric Unlock |  | switch | Enable biometric unlock (fingerprint/face) for the password manager | `dialog_password_manager_settings:switch_password_manager_biometric` | confirmed from APK layout/menu XML |
| ODM-1075 | Password manager | Lock when Password Manager is paused |  | switch | Lock when Password Manager is paused | `dialog_password_manager_settings:switch_password_manager_lock_on_pause` | confirmed from APK layout/menu XML |
| ODM-1076 | Password manager | Set Up PIN |  | feature | PIN protection: minimum 6 digits, change PIN, lock now, lock-out after too many failed attempts ("Try again in %d seconds") | `pm_setup_pin_subtitle; pm_too_many_attempts` | confirmed from strings |
| ODM-1077 | Password manager | Add Password |  | field | Credential fields: website domain (max 512), username/email (max 500), password (max 500, show/hide), Generate password, HTTPS only (default on), notes (max 10000) | `dialog_add_edit_password` | confirmed from APK layout/menu XML |
| ODM-1078 | Password manager | Generate password |  | action | Strong password suggestion in forms; generated passwords kept for recovery up to 24 hours until saved or discarded | `pm_generate_password; pm_suggest_strong_password; pm_generated_recovery_description` | confirmed from strings |
| ODM-1079 | Password manager | Show save/update password prompt |  | action | Show save/update password prompt on form submit ("Save credential for %s?" / "Update credential for %s?" / Save as new) | `pm_show_save_update_prompt; strip_password_save_update` | confirmed from strings |
| ODM-1080 | Password manager | Fill Password |  | action | Fill password into page forms (suggestion strip, multi-credential picker, HTTPS-only refusal) | `pm_fill_password; strip_password_suggestions` | confirmed from strings |
| ODM-1081 | Password manager | Export passwords |  | action | Export passwords: Encrypted (export password at least 12 characters) or Plain text (TSV) with security warning; import with file password | `pm_export_format_title; pm_export_encrypted; pm_export_plaintext_tsv; pm_export_password_too_short` | confirmed from strings |
| ODM-1082 | Password manager | Copy Password |  | action | Row actions: copy domain / username / password, view details, edit, delete (single, group, selected, all) | `pm_copy_password; pm_copy_username; pm_copy_domain; pm_view_details` | confirmed from strings |
| ODM-1083 | Password manager | Reset Password Manager? |  | feature | Reset Password Manager when the encryption key is missing/invalid (deletes all credentials, PIN, biometric preference, keys) | `pm_reset_password_manager_title; pm_reset_password_manager_message` | confirmed from strings |
| ODM-1084 | Password manager | Vault excluded from Android backup |  | feature | backup_rules / data_extraction_rules exclude password_manager_vault DB and pw_mgr_auth_v1 prefs from cloud backup and device transfer | `res/xml/backup_rules.xml; data_extraction_rules.xml` | confirmed from manifest |

### Userscripts (8)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1085 | Userscripts | Userscripts |  | screen | Userscript manager (Tampermonkey-style) with list, enable/disable, sort, search; disclaimer on WebView limitations | `UserScriptListActivity; userscripts_disclaimer` | confirmed from APK layout/menu XML |
| ODM-1086 | Userscripts | Install from url |  | action | Install from url / from file / from clipboard; pages can offer install ("This page wants to install a userscript") | `bottom_sheet_userscript_add; install_from_file; install_from_clipboard; userscript_page_wants_install` | confirmed from APK layout/menu XML |
| ODM-1087 | Userscripts | Userscript sources |  | action | Userscript website sources list (add custom website: title + url) to browse script repositories | `bottom_sheet_userscript_website_sources; dialog_userscript_website_source` | confirmed from APK layout/menu XML |
| ODM-1092 | Userscripts | Check for updates automatically |  | switch | Check for updates automatically; updates asking for more access wait for user review | `userscript_auto_update_check; userscript_update_review_title` | confirmed from strings |
| ODM-1093 | Userscripts | Allow download without confirmation |  | option | Per-script: allow GM_download without confirmation; show toast when downloading | `allow_download_without_confirmation; show_toast_on_download` | confirmed from strings |
| ODM-1094 | Userscripts | Menu injected by Userscripts |  | feature | Menu commands registered by scripts (GM_registerMenuCommand) shown in address bar / shortcut strip; "Run on this page" | `menu_injected_by_userscripts; userscript_menu_run_on_page` | confirmed from strings |
| ODM-1096 | Userscripts | GM_* API surface |  | feature | Greasemonkey API names found in code: GM_xmlhttpRequest, GM_download, GM_multiDownload, GM_downloadAndMerge, GM_getValue/setValue/deleteValue/listValues (+plural forms), GM_addValueChangeListener, GM_getResourceText/URL, GM_openInTab, GM_setClipboard, GM_notification, GM_registerMenuCommand, GM_cookie, GM_getTab/saveTab/getTabs, GM_log, GM_info | `dex strings: GM_*` | inferred from code strings |
| ODM-1097 | Userscripts | Subresource integrity for @require/@resource |  | feature | userscript_resources table stores md5/sha1/sha256/sha384/sha512 hashes and hash mismatch flag ("Resource hash mismatch") | `userscript_resources; userscript_resource_hash_mismatch` | inferred from code strings |

### Userscript information (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1088 | Userscripts | Userscript information |  | field | Metadata shown: name, namespace, version, author, description, license, copyright, run at, run in, matches, includes, excludes, exclude matches, requires, resources, connect urls, tags, anti-features, no frames, methods used, execution count, last executed, last error, source/update/support url | `bottom_sheet_userscript_info` | confirmed from APK layout/menu XML |

### Userscript permissions (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1089 | Userscripts | Manage permissions |  | screen | Per-script permission screen: granted/requested/missing @grant permissions, Grant all, network hosts (@connect) allow/block list with add host | `activity_userscript_permission; item_userscript_host` | confirmed from APK layout/menu XML |
| ODM-1090 | Userscripts | Allow connection? |  | message | Prompt "Allow connection?" when a script contacts an undeclared host: Always allow / Allow on this page / Block | `userscript_connect_prompt_title; userscript_connect_allow_always; userscript_connect_allow_page; userscript_connect_block` | confirmed from strings |
| ODM-1091 | Userscripts | This script uses GM_cookie, so it can steal your cookies. Only use it if you trust it. |  | message | Warning for scripts using GM_cookie (can steal cookies) | `userscript_cookie_access_warning` | confirmed from strings |

### Userscript logs (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1095 | Userscripts | Userscript Logs |  | screen | Userscript log viewer with filter (script, level, method, time from/to), paging (newer/older), delete matching, storage limit in MB (default 100 MB, checked every 3 days) | `activity_userscript_log; dialog_userscript_log_filter; userscript_log_limit_description` | confirmed from APK layout/menu XML |

### Overlay video player (23)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1098 | Overlay player | Play/Pause |  | action | Player action: Play/Pause (double-tap middle) | `overlay_play_pause` | confirmed from strings |
| ODM-1099 | Overlay player | Lock |  | action | Player action: Lock / Unlock controls | `overlay_lock` | confirmed from strings |
| ODM-1100 | Overlay player | Loop |  | action | Player action: Loop on/off | `overlay_loop` | confirmed from strings |
| ODM-1101 | Overlay player | Mute |  | action | Player action: Mute / Unmute | `overlay_mute` | confirmed from strings |
| ODM-1102 | Overlay player | Rotate |  | action | Player action: Rotate (portrait/landscape) | `overlay_rotate` | confirmed from strings |
| ODM-1103 | Overlay player | Aspect Ratio |  | action | Aspect ratio: Original, Fit, Fill, Stretch, 4:3, 16:9, 18:9, 19.5:9, 20:9, 21:9 | `overlay_aspect_ratio; overlay_aspect_*` | confirmed from strings |
| ODM-1104 | Overlay player | Custom speed |  | action | Playback speed incl. custom speed 0.25 to 5 | `overlay_custom_speed_hint` | confirmed from strings |
| ODM-1105 | Overlay player | Equalizer |  | action | Equalizer with band levels (dB), loudness boost and reset | `video_overlay_equalizer_popup` | confirmed from strings |
| ODM-1106 | Overlay player | Visual Boost |  | action | Visual Boost presets: HDR, Cinematic, Samsung Vivid, iPhone Natural, Ultra Clear, Warm Glow, Arctic Blue | `overlay_visual_boost_*` | confirmed from strings |
| ODM-1107 | Overlay player | Picture-in-Picture |  | action | Picture-in-Picture from player | `overlay_picture_in_picture` | confirmed from strings |
| ODM-1108 | Overlay player | Bg play |  | action | Background play toggle (media notification with play/pause/next/previous/stop/close) | `overlay_toolbar_label_bgplay; MediaPlaybackService; acr.browser.lightning.action.MEDIA_*` | confirmed from strings |
| ODM-1109 | Overlay player | Minimize |  | action | Minimize player | `overlay_minimize` | confirmed from strings |
| ODM-1110 | Overlay player | Download |  | action | Download current video from the player toolbar | `overlay_toolbar_label_download` | confirmed from strings |
| ODM-1111 | Overlay player | Video info |  | action | Video info / details: resolution, duration, bitrate | `overlay_video_info` | confirmed from strings |
| ODM-1112 | Overlay player | Jump to time |  | action | Jump to time (mm:ss or hh:mm:ss); elapsed/remaining/total time toggle | `overlay_jump_to_time` | confirmed from strings |
| ODM-1113 | Overlay player | Go live |  | action | Live stream support: LIVE badge, "behind live", Go live, seeking unavailable notice | `overlay_go_live` | confirmed from strings |
| ODM-1114 | Overlay player | Player gesture help |  | gesture | Gestures: tap show/hide, double-tap sides to skip, hold sides to seek continuously, horizontal swipe to seek, left swipe brightness, right swipe volume, pinch to zoom | `overlay_gesture_guide_body` | confirmed from strings |
| ODM-1115 | Overlay player | Load |  | action | Load external subtitle files (srt, vtt, ass, ttml, VobSub .sub/.idx pair); toggle subs; remove | `overlay_load_subtitle; overlay_subtitle_loaded; overlay_subtitle_vobsub_requires_pair` | confirmed from strings |
| ODM-1116 | Overlay player | Subtitle delay (milliseconds) |  | action | Subtitle delay in milliseconds (earlier/later, positive or negative) | `overlay_subtitle_delay_edit` | confirmed from strings |
| ODM-1117 | Overlay player | Subtitle text color |  | field | Subtitle display: text color (#FFFFFF), background color (#FF000000), text size %, bottom padding %, horizontal and vertical padding (dp) | `dialog_overlay_subtitle_display_settings` | confirmed from APK layout/menu XML |
| ODM-1118 | Overlay player | Drag toolbar |  | action | Toolbar: drag, collapse/expand, reset position | `overlay_drag_toolbar` | confirmed from strings |
| ODM-1119 | Overlay player | Report playback issue |  | action | Report playback issue by email (page URL, video URL, title) | `overlay_report_issue` | confirmed from strings |
| ODM-1120 | Overlay player | This video could not be decoded. |  | message | Playback errors: decode error, network error, unsupported source, playback stopped | `overlay_playback_decode_error; overlay_playback_*` | confirmed from strings |

### Browser start page (5)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1123 | Start page | Start page settings |  | feature | Start page settings: shortcut tiles, voice search, image search, news feed toggles | `start_page_settings; homepage.js` | confirmed from strings |
| ODM-1124 | Start page | Shortcut tiles |  | feature | Shortcut tiles: add/edit/delete, name + website address, custom image with "Crop to circle", limit "up to %1$d shortcuts" | `start_page_shortcut_tiles; start_page_add_shortcut; start_page_shortcut_limit` | confirmed from strings |
| ODM-1125 | Start page | News feed |  | feature | News feed: provider Google or Bing, news country, news language, cache time (1 min to 12 hours), hide source / not interested, open in normal or incognito tab, preview | `start_page_news_feed; start_page_news_*` | confirmed from strings |
| ODM-1126 | Start page | Voice search |  | feature | Voice search on the start page (RECORD_AUDIO) | `start_page_voice_search` | confirmed from strings |
| ODM-1127 | Start page | Search by image |  | feature | Reverse image search from start page / long-press: Google Lens, Sogou (also TinEye, SauceNAO, Yandex, Bing URLs in code); upload progress; image-too-large errors | `search_by_image; start_page_reverse_image_*; reverse_image_search` | confirmed from strings |

### Translation settings (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1128 | Translation | Enable translation |  | switch | Enable page translation using Google Translate (page text is sent to Google; consent bar) | `dialog_translation_settings:sw_translate_enabled` | confirmed from APK layout/menu XML |
| ODM-1129 | Translation | Target language |  | list | Target language | `dialog_translation_settings:sp_translate_language` | confirmed from APK layout/menu XML |
| ODM-1130 | Translation | Page translation |  | list | Page translation mode: Offer to translate / Auto-translate pages | `dialog_translation_settings:sp_translate_mode; translate_offer; translate_auto` | confirmed from APK layout/menu XML |
| ODM-1131 | Translation | Never offer or auto-translate these languages |  | list | Never offer or auto-translate these languages | `dialog_translation_settings:tv_never_languages` | confirmed from APK layout/menu XML |

### Custom DNS settings (6)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1133 | Custom DNS | Enable custom DNS |  | switch | Enable custom DNS (implemented through a local VpnService; "Another VPN is already active" conflict) | `dialog_custom_dns:enabled; IDMVpnService` | confirmed from APK layout/menu XML |
| ODM-1134 | Custom DNS | Type |  | list | DNS type: DNS (IPv4/IPv6), DoT (IPv4/IPv6, host or host~port, default port 853, TLS hostname), DoH (query URL) | `dialog_custom_dns:type; custom_dns_doh_url; custom_dns_dot_ipv4` | confirmed from APK layout/menu XML |
| ODM-1135 | Custom DNS | Auto connect custom DNS when browser starts |  | switch | Auto connect custom DNS when browser starts | `dialog_custom_dns:autoConnect` | confirmed from APK layout/menu XML |
| ODM-1136 | Custom DNS | Disconnect custom DNS when app closes |  | switch | Disconnect custom DNS when app closes | `dialog_custom_dns:disconnectOnExit` | confirmed from APK layout/menu XML |
| ODM-1137 | Custom DNS | Custom DNS servers |  | list | Server lists for IPv4 and IPv6 with add/select entries (dialog_custom_dns_entries) | `dialog_custom_dns:dnsIpv4; dnsIpv6` | confirmed from APK layout/menu XML |
| ODM-1138 | Custom DNS | Built-in DoH/DoT presets |  | feature | Preset resolvers in code: Cloudflare (standard, security, family), Google, Quad9, AdGuard (default, family, unfiltered), OpenDNS (standard, FamilyShield), CleanBrowsing (security, family, adult) | `dex strings: dns-query URLs` | inferred from code strings |

### Clone tab dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1139 | Tabs | Clone Tab |  | screen | Clone tab: clone count (default 1, max 3 digits), request desktop site, load page in all cloned tabs | `dialog_clone_tab` | confirmed from APK layout/menu XML |

### Remember tabs dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1140 | Tabs | Remember open tabs |  | screen | Exit dialog: Remember open tabs, Don't show this again (long-press option forces the dialog) | `dialog_remember_tabs_exit` | confirmed from APK layout/menu XML |

### Browser history (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1141 | History | Filter | عزل | filter | History filter by start date / end date | `dialog_browser_history_filter` | confirmed from APK layout/menu XML |
| ODM-1142 | History | Limit |  | list | History row limit: 100, 500, 1000, 5000, 10000, All, Custom | `dialog_browser_history_limit` | confirmed from APK layout/menu XML |
| ODM-1143 | History | Allow duplicate urls in Browsing History |  | option | Allow duplicate urls in browsing history | `allow_duplicate_urls_browser_history` | confirmed from strings |

### Navigation gesture override dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1144 | Navigation | Left edge swipe gesture |  | field | Left / right edge swipe gesture: direction "From top to bottom" (default on) and height in dp (hint 200) | `dialog_navigation_gesture_override` | confirmed from APK layout/menu XML |

### Shortcut menu strip settings (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1145 | Shortcuts | Shortcut menu strip setting |  | screen | Shortcut menu strip: enable strip, enable labels, position, orientation, gravity, strip width/height, item minimum width/height, hide while scrolling, select/reorder items, add custom menu item (icon, URL, label, open in new tab, apply icon color) | `activity_shortcut_menu_strip; dialog_edit_menu_shortcut` | confirmed from APK layout/menu XML |

### Address bar shortcuts (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1146 | Shortcuts | Select/Reorder shortcut items |  | screen | Select/reorder shortcuts shown in the address bar (count limited by available width) | `select_reorder_shortcut_items; note_shortcuts_address_bar` | confirmed from strings |

### Site settings (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1149 | Site settings | Site settings |  | screen | Per-site settings screen with search and "Site settings list"; per-domain overrides stored as feature bitmasks plus user agent, additional extensions and content types | `activity_web_site_settings; site_settings table` | confirmed from APK layout/menu XML |
| ODM-1150 | Site settings | Use browser setting |  | option | Per-site option value "Use browser setting" (inherit global) | `use_browser_setting` | confirmed from strings |

### Domain to app mapping (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1151 | Open in app | Domain to app mapping |  | screen | Domain -> app package mapping (wildcard *. subdomains, multiple apps by priority, intent schemes such as reddit/market), import/export as text; default map in assets/domain_app_mapping.txt | `UrlToAppMappingActivity; dialog_open_in_app_mapping; assets/domain_app_mapping.txt` | confirmed from APK layout/menu XML |

### Reader mode (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1157 | Reader | Reader Mode | وضع القارئ | screen | Reader mode with search, text to speech, invert color, text size, text color, reset, save | `reading_view; reading.xml` | confirmed from APK layout/menu XML |

### Text viewer (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1158 | Text viewer | Page source | مصدر الصفحة | screen | Page source / text viewer with search, save, text size, word wrap | `TextViewerActivity; menu_text_viewer` | confirmed from APK layout/menu XML |

### Bookmarks (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1167 | Bookmarks | Import bookmarks from browser | استيراد العلامات المرجعية من المتصفح | action | Import bookmarks from browser (stock/Chrome content providers) or from backup file; reorder bookmarks; bookmark folders; bookmarklets | `importbookmarks; reorder_bookmarks; bookmarklet` | confirmed from strings |

### Search engine settings (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1168 | Search | Search Engine | محرك البحث | list | Search engine spinner; engines with bundled logos: Google, Bing, DuckDuckGo, Brave, Startpage, Yahoo, Yahoo JP, Yandex, Yandex RU, Baidu, AOL + custom URL; separate setting for incognito | `dialog_search_engine:search_engine; assets/*.png` | confirmed from APK layout/menu XML |
| ODM-1169 | Search | Search Suggestions | اقتراحات البحث | list | Search suggestions: Google / DuckDuckGo / Baidu / none | `dialog_search_engine:search_suggestion; array suggestions` | confirmed from APK layout/menu XML |
| ODM-1170 | Search | Search by image |  | list | Search-by-image provider: Google / Sogou | `dialog_search_engine:search_by_image; array reverse_image_search` | confirmed from APK layout/menu XML |

### Browser Advanced Settings (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1171 | Rendering | Rendering Mode | وضع التقديم | list | Rendering modes: Normal, Inverted, Grayscale, Inverted Grayscale, Increase Contrast | `rendering_mode; name_normal; name_inverted; name_grayscale; name_inverted_grayscale; name_increase_contrast` | confirmed from strings |
| ODM-1172 | Encoding | Text encoding list |  | list | Encodings in code: ISO-8859-1, UTF-8, GBK, Big5, ISO-2022-JP, EUC-JP, EUC-KR | `dex strings` | inferred from code strings |

### Mega (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1182 | Site support | Mega folder download |  | feature | Mega folder download: file list with folder headers; login in WebView or "Set token manually"; errors for suspended account and exceeded transfer quota | `dialog_mega_folder_downloader; dialog_mega_login; bandwidth_transfer_quota_exceeded_upgrade_or_login_new_try_again` | confirmed from strings |

### Google Drive (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1183 | Site support | Please login to your Google drive account in %s if not logged in |  | feature | Google Drive downloads with login in built-in browser when required, then refresh link | `login_drive_account_refresh_link` | confirmed from strings |

### Instagram (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1184 | Site support | Download Instagram files |  | feature | Download Instagram files incl. multi-post/story/slide dialogs; login needed for private posts | `download_instagram_files; dialog_multi_post_download; login_instagram_account; story_number_x; slide_number_x` | confirmed from strings |

### Facebook (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1185 | Site support | Facebook |  | feature | Facebook downloader dialog (list of media with select all, title used as filename) | `dialog_facebook_downloader; row_facebook_url` | confirmed from APK layout/menu XML |

### Social sites (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1186 | Site support | Tiktok |  | feature | Named site handlers: TikTok, Twitter/X, Pinterest, Tumblr, Reddit (strings and URL hosts in code); login prompt for private posts | `tiktok; twitter; pinterest; tumblr; reddit; login_website_x` | confirmed from strings |

### Multi-post download dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1187 | Multi-post | Multi-post download (dialog_multi_post_download) |  | screen | Options: Skip existing download links (default on), Wifi only, Select all, title used as filename, location with recent folders | `dialog_multi_post_download` | confirmed from APK layout/menu XML |

### YouTube (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1188 | Site policy | We are sorry download from Youtube is unavailable as it violates Youtube's terms of service. Please try oth... | نحن آسفون التحميل من اليوتيوب غير متوفر لأنه ينتهك شروط خدمة اليوتيوب. الرجاء تجربة مواقع ويب أخرى لتدفق الفيديو | message | YouTube downloads are refused ("violates Youtube's terms of service"); generic "%s request" blacklist message for other sites; downloader blacklist note | `youtube_request_desc; x_request_desc; note_downloader_blacklist` | confirmed from strings |

### Engine (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1190 | HLS | HLS (m3u8) download |  | feature | Parser strings for EXT-X-STREAM-INF, EXT-X-MEDIA, EXT-X-KEY, EXT-X-MAP, EXT-X-BYTERANGE, EXT-X-DISCONTINUITY, EXT-X-MEDIA-SEQUENCE, playlist types EVENT/LIVE; separate m3u8 thread count column (m3u8threadnum) | `dex strings: #EXT-X-*` | inferred from code strings |
| ODM-1191 | DASH | MPEG-DASH (.mpd) download |  | feature | MIME types application/dash+xml, video/vnd.mpeg.dash.mpd registered; settings text names "mp-dash files" | `AndroidManifest mimeType; dex strings` | inferred from code strings |
| ODM-1192 | Encrypted HLS | AES-128 HLS decryption |  | feature | DB columns is_m3u8_encrypted, m3u8_key_req, m3u8key, m3u8iv; menu "Decrypt file", "Update decryption key"; "Decrypt file later" | `downloads.is_m3u8_encrypted; decrypt_file_later` | inferred from code strings |
| ODM-1194 | ffmpeg | ffmpeg-kit post-processing |  | feature | Native libs libffmpegkit, libavcodec, libavformat, libavfilter, libswresample, libswscale (arm64-v8a, armeabi-v7a): TS to MP4/AAC conversion, audio+video merge, convert to audio | `lib/*/libffmpegkit.so` | inferred from code strings |

### Notification (4)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1251 | Notification actions | Notification action intents |  | action | Per-download and combined notification actions found in code: pause, resume, force resume, stop, cancel, pause all, resume all, stop all, cancel all, exit service | `action_pause_notification; action_resume_notification; action_stop_all_notification; action_exit_service` | inferred from code strings |
| ODM-1252 | Notification | If notification is not shown Android may kill the download process when memory is low. Do you still want to... | إذا لم يتم عرض إشعار الاندرويد قد تقتل عملية التحميل عندما تكون الذاكرة منخفضة. هل ما زلت تريد تعطيل الإشعار؟ | message | Warning when disabling notifications: Android may kill the download process when memory is low | `warn_disable_notification` | confirmed from strings |
| ODM-1253 | Notification | Are you sure you want to opt out from %s notifications? You will not receive notifications about %s in future |  | feature | Per-topic opt-out of promotional/announcement push notifications (Firebase Cloud Messaging) with reset in settings | `q_opt_out_x_notification; NotificationOptOutActivity; IDMFirebaseMessagingService` | confirmed from strings |
| ODM-1254 | Media notification | Media Playback |  | channel | Notification channel "Media Playback" for background media playback | `media_playback_channel_name; media_playback_channel_description` | confirmed from strings |

### Overlay notification window (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1255 | Overlay window | Information shown in window | المعلومات المعروضة في النافذة | field | Information shown in overlay window: file name, progress, percent, speed, ETA (multi-choice); layout has progress view + filename + information lines | `information_shown_window_overlay; overlay_notification; percent_overlay` | confirmed from strings |
| ODM-1256 | Overlay window | %s needs overlay permission to show overlay notification. Press %s to continue | %s يحتاج الى اذن التراكيب لاظهار الاشعارات المتراكبه. اضغط %s للمتابعة | permission | Overlay permission (SYSTEM_ALERT_WINDOW) request text | `overlay_permission_required_desc` | confirmed from strings |

### Quick settings (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1257 | Quick settings tiles | Four Quick Settings tiles (Primary, Secondary, Third, Fourth) |  | tile | IDMTileServicePrimary / Secondary / Tertiary / Quaternary, each with a user-selectable action; tile preferences activity IDMTileSettingsActivity; note to disable battery optimization | `AndroidManifest: IDMTileService*; idm_pref_primary_tile` | confirmed from manifest |
| ODM-1258 | Quick settings tiles | Toggle Smart download |  | option | Tile/shortcut action candidates named in strings: Toggle Smart download, Start/Pause all downloads, Start/Pause scheduled downloads, Download link from clipboard, Toggle custom DNS, Toggle dark mode in browser, Toggle desktop mode, Exit service, Exit app, Exit app and service | `toggle_smart_download; start_pause_all_downloads; start_pause_scheduled_downloads; exit_app_and_service` | confirmed from strings |

### Download theme (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1260 | Themes | Download theme | تحميل السمة | screen | Online theme gallery: search themes, sort (title/author/download/description asc/desc), author and download count, apply; deep link idmtheme:// and apps2sd.info/theme/id/ | `download_theme_list; CustomThemePreviewActivity` | confirmed from APK layout/menu XML |

### Submit theme (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1261 | Themes | Submit theme | تطبيق السمة | screen | Submit theme for review: title, description, author name, email, screenshot of current window | `submit_theme_layout` | confirmed from APK layout/menu XML |

### General Settings (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1262 | Themes | Black Theme (AMOLED) |  | option | Browser theme list: Light Theme, Dark Theme, Black Theme (AMOLED) | `black_theme; array themes` | confirmed from strings |
| ODM-1263 | App icon | Select icon |  | list | Alternative launcher icons: Default, Cloud One, Progress Ring, 1DM+ Tile, Download Tray (activity-alias LauncherAlt01-04); app restarts to apply | `dialog_app_icon_chooser; launcher_icon_alt_0*_name` | confirmed from APK layout/menu XML |
| ODM-1264 | Language | 31 UI languages selectable in app |  | feature | English, Android default, Hindi, Turkish, Afrikaans, Amharic, Chinese Traditional/Simplified, Czech, Spanish, Spanish (Latin America), French, German, Greek, Hebrew, Italian, Indonesian, Japanese, Korean, Kurdish, Hungarian, Persian, Portuguese, Portuguese (Brazil), Russian, Polish, Slovak, Serbian, Ukrainian, Vietnamese, Arabic; resources.arsc holds 92 locale configurations | `array languages; locales.json` | confirmed from APK preference XML |

### Platform (2)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1265 | RTL | RTL layout support |  | feature | android:supportsRtl = true; layout-ldrtl resources present | `AndroidManifest application` | confirmed from manifest |
| ODM-1288 | Licensing | Google Play licensing check (LVL) |  | feature | com.google.android.vending.licensing classes and ILicensingService present; paid app, no ad SDK classes found in this build | `dex types: com/google/android/vending/licensing` | inferred from code strings |

### Submit feedback dialog (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1267 | Feedback | Submit feedback/report issue |  | screen | Feedback form: category (Bug report / Feature Request / App request), message, include screenshot (default on), send device info (default on, viewable); HTTPS endpoint | `dialog_submit_feedback` | confirmed from APK layout/menu XML |

### About dialog (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1268 | About | About | حول التطبيق | screen | About: version name, version code, DB version, Android version, manufacturer, model, WebView version, changelog, open source licenses, privacy policy, translation help, rate, share app | `dialog_about; changelog.html` | confirmed from APK layout/menu XML |
| ODM-1289 | Donation | Donation |  | action | "Donation" string | `donation` | confirmed from strings |
| ODM-1290 | Rating | It would really help me to continue development and support of the app if you took a moment to rate it. Thi... | فتقييمك سوف يساعدني حقاً لمواصلة التطوير والدعم لهذا التطبيق اذا اخذت لحظة لتقييمه. لن يأخذ اكثر من 20 ثانية من وقتك :) | action | Rate-the-app prompt | `rating_desc` | confirmed from strings |

### Settings (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1271 | Settings search | Settings search |  | screen | Search across settings (bottom sheet with result rows; also about:home#settings-search) | `bottom_sheet_settings_search; row_settings_search` | confirmed from APK layout/menu XML |
| ODM-1272 | Remote config | Sync settings |  | action | "Sync settings": refresh server-side settings (rate limited, "can be refreshed again in %d min") | `refresh_server_settings; idm_pref_manual_server_settings_refresh_last_time` | confirmed from strings |
| ODM-1276 | Consent | Change consent |  | action | Change consent regarding data collection for personalized experience (consent form; "not required in your region") | `change_data_collection_consent_title; change_data_collection_consent_desc` | confirmed from strings |

### First run (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1275 | Legal | Before viewing/downloading any file always keep copyright in your mind. Using a copyrighted work without pe... |  | screen | Copyright disclaimer dialog with "I Agree" | `dialog_copyright_info; info_copyright_part2` | confirmed from APK layout/menu XML |

### Scheduler (free build layout) (1)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1277 | Plus features | Upgrade to plus version and avail below features and more | الترقية الى الاصدار الاحترافي والاستفادة من المميزات واكثر | message | Free-build upsell layout lists Plus-only features: Remove all ads, Schedule downloads, Support for proxies, Upto 30 simultaneous download, Upto 32 simultaneous parts per download | `scheduler_free` | confirmed from APK layout/menu XML |

### Free build strings (7)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1278 | Plus features | Proxy is available in plus version only. Please upgrade to plus version | يتوفر الوكيل في اصدار النسخة الاحترافية فقط. يرجى الترقية للاصدار الاحترافي | message | "Proxy is available in plus version only" | `upgrade_required_proxy` | confirmed from strings |
| ODM-1279 | Plus features | Themes are available in plus version only. Please upgrade to plus version | السمات متوفرة فقط في الاصدار الاحترافي. يرجى الترقية الى الإصدار الاحترافي | message | "Themes are available in plus version only" | `upgrade_required_theme` | confirmed from strings |
| ODM-1280 | Plus features | Custom DNS servers are available in plus version only. Please upgrade to plus version |  | message | "Custom DNS servers are available in plus version only" | `upgrade_required_custom_dns` | confirmed from strings |
| ODM-1281 | Plus features | You can change it in settings or upgrade to plus version for individual limit | يمكنك تغييره في الاعدادات او الترقية للاصدار الاحترافي للحد الفردي | message | Free build: global speed limit only - "upgrade to plus version for individual limit"; string "Individual speed limits for downloads" | `speed_limit_desc; individual_speed_limit` | confirmed from strings |
| ODM-1282 | Plus features | Upto 30 simultaneous download | حتى 30 تحميلات في وقت واحد | message | Plus limit text "Upto 30 simultaneous download" (resource name upto_5_downloads implies free limit 5) | `upto_5_downloads` | confirmed from strings |
| ODM-1283 | Plus features | Upto 32 simultaneous parts per download | يصل الى 32 جزء في وقت واحد لكل تحميل | message | Plus limit text "Upto 32 simultaneous parts per download" (resource name upto_16_threads implies free limit 16) | `upto_16_threads` | confirmed from strings |
| ODM-1284 | Upsell | Are you tired of waiting for ads to finish or maybe you'd like to support development of the app? Yes, then... |  | message | Upgrade dialog text (ads fatigue / support development); "1DM+ on sale"; "Get 1DM+"; "Buy Now" | `upgrade_message; idm_plus_on_sale; get_1dm_plus; buy_now` | confirmed from strings |

### Manifest (58)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1291 | Permissions | INTERNET |  | permission | Network access | `android.permission.INTERNET` | confirmed from manifest |
| ODM-1292 | Permissions | ACCESS_NETWORK_STATE |  | permission | Read connectivity state (Wifi-only logic, retry on reconnect) | `android.permission.ACCESS_NETWORK_STATE` | confirmed from manifest |
| ODM-1293 | Permissions | ACCESS_WIFI_STATE |  | permission | Read Wifi state | `android.permission.ACCESS_WIFI_STATE` | confirmed from manifest |
| ODM-1294 | Permissions | CHANGE_WIFI_STATE |  | permission | Switch Wifi on/off (scheduler and automation; restricted for targetSdk 29+) | `android.permission.CHANGE_WIFI_STATE` | confirmed from manifest |
| ODM-1295 | Permissions | CHANGE_NETWORK_STATE |  | permission | Change network state (network binding/requests) | `android.permission.CHANGE_NETWORK_STATE` | confirmed from manifest |
| ODM-1296 | Permissions | WAKE_LOCK |  | permission | Keep CPU awake while downloading (idm_pref_wake_lock) | `android.permission.WAKE_LOCK` | confirmed from manifest |
| ODM-1297 | Permissions | FOREGROUND_SERVICE |  | permission | Foreground services | `android.permission.FOREGROUND_SERVICE` | confirmed from manifest |
| ODM-1298 | Permissions | FOREGROUND_SERVICE_DATA_SYNC |  | permission | Foreground service type dataSync (media scanner, update check, log capture, action backup) | `android.permission.FOREGROUND_SERVICE_DATA_SYNC` | confirmed from manifest |
| ODM-1299 | Permissions | FOREGROUND_SERVICE_MEDIA_PLAYBACK |  | permission | Foreground service type mediaPlayback (background audio/video) | `android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK` | confirmed from manifest |
| ODM-1300 | Permissions | FOREGROUND_SERVICE_SPECIAL_USE |  | permission | Foreground service type specialUse for the main download service ("can run for days ... over 100 GB"), temp-file deletion service, tiles and VPN | `android.permission.FOREGROUND_SERVICE_SPECIAL_USE` | confirmed from manifest |
| ODM-1301 | Permissions | POST_NOTIFICATIONS |  | permission | Notifications on Android 13+ | `android.permission.POST_NOTIFICATIONS` | confirmed from manifest |
| ODM-1302 | Permissions | RECEIVE_BOOT_COMPLETED |  | permission | Restart after boot (DownloadReceiver handles BOOT_COMPLETED and QUICKBOOT_POWERON) | `android.permission.RECEIVE_BOOT_COMPLETED` | confirmed from manifest |
| ODM-1303 | Permissions | SCHEDULE_EXACT_ALARM |  | permission | Exact alarms for the scheduler | `android.permission.SCHEDULE_EXACT_ALARM` | confirmed from manifest |
| ODM-1304 | Permissions | SYSTEM_ALERT_WINDOW |  | permission | Overlay notification window and overlay video player | `android.permission.SYSTEM_ALERT_WINDOW` | confirmed from manifest |
| ODM-1305 | Permissions | HIDE_OVERLAY_WINDOWS |  | permission | Hide other apps' overlays on sensitive screens (password manager) | `android.permission.HIDE_OVERLAY_WINDOWS` | confirmed from manifest |
| ODM-1306 | Permissions | WRITE_EXTERNAL_STORAGE / READ_EXTERNAL_STORAGE |  | permission | Legacy storage access (requestLegacyExternalStorage and preserveLegacyExternalStorage = true) | `android.permission.WRITE_EXTERNAL_STORAGE; READ_EXTERNAL_STORAGE` | confirmed from manifest |
| ODM-1307 | Permissions | MANAGE_EXTERNAL_STORAGE |  | permission | All-files access on Android 11+ (Play policy sensitive) | `android.permission.MANAGE_EXTERNAL_STORAGE` | confirmed from manifest |
| ODM-1308 | Permissions | REQUEST_INSTALL_PACKAGES |  | permission | Install downloaded APKs / in-app update | `android.permission.REQUEST_INSTALL_PACKAGES` | confirmed from manifest |
| ODM-1309 | Permissions | QUERY_ALL_PACKAGES |  | permission | See installed apps (open-with chooser, domain-to-app mapping, banner targeting) | `android.permission.QUERY_ALL_PACKAGES` | confirmed from manifest |
| ODM-1310 | Permissions | PACKAGE_USAGE_STATS |  | permission | App usage access used by the data usage limit (NetworkStatsManager) | `android.permission.PACKAGE_USAGE_STATS` | confirmed from manifest |
| ODM-1311 | Permissions | READ_PHONE_STATE |  | permission | Needed for the mobile data usage limit (subscriber id) | `android.permission.READ_PHONE_STATE` | confirmed from manifest |
| ODM-1312 | Permissions | CAMERA |  | permission | Website camera permission, QR scanner, file chooser camera capture | `android.permission.CAMERA` | confirmed from manifest |
| ODM-1313 | Permissions | RECORD_AUDIO |  | permission | Website microphone permission and voice search | `android.permission.RECORD_AUDIO` | confirmed from manifest |
| ODM-1314 | Permissions | ACCESS_FINE_LOCATION |  | permission | Website geolocation permission | `android.permission.ACCESS_FINE_LOCATION` | confirmed from manifest |
| ODM-1315 | Permissions | USE_BIOMETRIC / USE_FINGERPRINT |  | permission | Biometric unlock of the password manager | `android.permission.USE_BIOMETRIC; USE_FINGERPRINT` | confirmed from manifest |
| ODM-1316 | Permissions | VIBRATE |  | permission | Vibration feedback (download events, link capture) | `android.permission.VIBRATE` | confirmed from manifest |
| ODM-1317 | Permissions | INSTALL_SHORTCUT |  | permission | Legacy home-screen shortcut creation | `com.android.launcher.permission.INSTALL_SHORTCUT` | confirmed from manifest |
| ODM-1318 | Permissions | c2dm RECEIVE |  | permission | Receive Firebase Cloud Messaging pushes | `com.google.android.c2dm.permission.RECEIVE` | confirmed from manifest |
| ODM-1319 | Hardware features | Optional hardware features |  | feature | microphone, camera, camera.autofocus, location, gps, network location, touchscreen, wifi, leanback all declared required=false (installable on TV and devices without touch) | `uses-feature` | confirmed from manifest |
| ODM-1320 | Intent filters | Launcher + Leanback launcher |  | intent | MainActivity has LEANBACK_LAUNCHER; launcher entries are activity-aliases LauncherDefault and LauncherAlt01-04 (alternate icons); application has a TV banner | `MainActivity; LauncherDefault` | confirmed from manifest |
| ODM-1321 | Intent filters | Share target (ACTION_SEND / SENDTO, */*) |  | intent | UrlHandlerDownloader alias receives shared text/files (priority 860/870) - "share link to 1DM+" | `UrlHandlerDownloader: SEND; SENDTO` | confirmed from manifest |
| ODM-1322 | Intent filters | http/https VIEW handler for downloader |  | intent | Handles http(s) links generally (priority 100) and specifically by MIME (video/*, audio/*, HLS, DASH, ogg, sdp, realmedia, flac) and by about 1,030 file extensions through pathPattern (archives, apk/xapk/apks, documents, media, disk images, torrent, subtitles...) | `UrlHandlerDownloader: VIEW http/https` | confirmed from manifest |
| ODM-1323 | Intent filters | magnet: scheme handler |  | intent | VIEW + BROWSABLE for scheme magnet (priority 1000) | `UrlHandlerDownloader: scheme magnet` | confirmed from manifest |
| ODM-1324 | Intent filters | .torrent file handler |  | intent | content:// and file:// with MIME application/x-bittorrent or path ending .torrent | `UrlHandlerDownloader: application/x-bittorrent` | confirmed from manifest |
| ODM-1325 | Automation API | Custom URL schemes 1dmdownload:// and idmdownload:// |  | intent | Downloader activity accepts VIEW with scheme 1dmdownload / idmdownload (deep link to add a download) and plain VIEW without data | `Downloader: scheme 1dmdownload; idmdownload` | confirmed from manifest |
| ODM-1326 | Intent filters | Browser role (APP_BROWSER, http/https VIEW) |  | intent | BrowserLauncher handles http/https VIEW (priority 800/805), SEND/SENDTO, WEB_SEARCH and PROCESS_TEXT (text selection menu); MainActivity declares category APP_BROWSER so the app can be the default browser | `acr.browser.lightning.activity.BrowserLauncher` | confirmed from manifest |
| ODM-1327 | Intent filters | Separate browser / incognito launcher icons |  | intent | Optional launcher activities MainActivityLauncher and IncognitoActivityLauncher (disabled by default, enabled from settings) each with 4 alternate icon aliases and a "Disable" static shortcut | `MainActivityLauncher; IncognitoActivityLauncher` | confirmed from manifest |
| ODM-1328 | Panic | Panic trigger (info.guardianproject.panic.action.TRIGGER) |  | intent | Browser and incognito activities respond to the Guardian Project panic intent | `info.guardianproject.panic.action.TRIGGER` | confirmed from manifest |
| ODM-1329 | Themes | Theme deep links |  | intent | CustomThemePreviewActivity handles idmtheme:// and http(s)://apps2sd.info/theme/id/... | `CustomThemePreviewActivity` | confirmed from manifest |
| ODM-1330 | Automation API | Exported exit activities |  | intent | ExitDownloadService and ExitAppUiAndDownloadService are exported VIEW activities (labels "Exit service" / "Exit app & service") usable from launchers and automation apps | `ExitDownloadService; ExitAppUiAndDownloadService` | confirmed from manifest |
| ODM-1331 | Intent filters | Android settings entry points |  | intent | SettingsActivity handles action SETTINGS; IDMTileSettingsActivity handles QS_TILE_PREFERENCES (long-press on tile) | `SettingsActivity; IDMTileSettingsActivity` | confirmed from manifest |
| ODM-1332 | Shortcuts | Static app shortcuts |  | shortcut | Launcher long-press shortcuts: Settings, New Incognito Tab, New Tab | `res/xml/shortcuts.xml` | confirmed from manifest |
| ODM-1334 | Services | DownloadService (separate process, specialUse FGS) |  | service | Main download service in process :DownloadService, exported, foreground type specialUse; persistent work table download_service_work | `idm.internet.download.manager.DownloadService` | confirmed from manifest |
| ODM-1335 | Services | TempFilesDeletionService |  | service | Separate process service deleting m3u8/mp-dash temp files (specialUse FGS) | `idm.internet.download.manager.TempFilesDeletionService` | confirmed from manifest |
| ODM-1336 | Services | MediaScannerService |  | service | Separate process service that registers finished files with the media store (dataSync FGS) | `idm.internet.download.manager.MediaScannerService` | confirmed from manifest |
| ODM-1337 | Services | MediaPlaybackService |  | service | Background media playback service (mediaPlayback FGS) with media-session actions play/pause/next/previous/stop/close | `acr.browser.lightning.activity.MediaPlaybackService` | confirmed from manifest |
| ODM-1338 | Services | IDMVpnService |  | service | Local VpnService (BIND_VPN_SERVICE, always-on not supported) used for custom DNS; actions VPN_CONNECT / VPN_DISCONNECT / VPN_RESTART / VPN_DISCONNECT_ON_EXIT | `idm.internet.download.manager.IDMVpnService` | confirmed from manifest |
| ODM-1339 | Services | LogcatCaptureService |  | service | Service capturing app log | `idm.internet.download.manager.LogcatCaptureService` | confirmed from manifest |
| ODM-1340 | Services | CheckAppVersion service |  | service | Update-check service (dataSync FGS) | `idm.internet.download.manager.CheckAppVersion` | confirmed from manifest |
| ODM-1341 | Services | AppActionBackupService + WorkManager |  | service | Backup on app open/close runs in AppActionBackupService; periodic backup through WorkManager ("idm_scheduled_backup") | `idm.internet.download.manager.backup.AppActionBackupService` | confirmed from manifest |
| ODM-1342 | Receivers | DownloadReceiver (boot) |  | receiver | Exported receiver for BOOT_COMPLETED, QUICKBOOT_POWERON (incl. HTC) | `idm.internet.download.manager.DownloadReceiver` | confirmed from manifest |
| ODM-1343 | Receivers | SystemDownloadCompleteReceiver |  | receiver | Receives DOWNLOAD_COMPLETE from Android DownloadManager for downloads delegated to it | `DownloadService$SystemDownloadCompleteReceiver` | confirmed from manifest |
| ODM-1344 | Providers | FileProvider and helper providers |  | provider | FileProvider (external, /storage, app data, cache paths), start-page clipboard image provider, Tray multi-process preferences provider | `idm.internet.download.manager.plus.provider; .tray` | confirmed from manifest |
| ODM-1345 | Widgets | No home-screen app widget |  | absence | No AppWidgetProvider receiver is declared in this build; quick access is through 4 Quick Settings tiles, app shortcuts and the overlay window | `AndroidManifest (no APPWIDGET_UPDATE)` | confirmed from manifest |
| ODM-1346 | Automation API | No Tasker/Locale plug-in declared |  | absence | No com.twofortyfouram.locale plug-in activities or receivers in the manifest; automation relies on URL schemes, exported exit activities and tiles | `AndroidManifest` | confirmed from manifest |
| ODM-1347 | Network security | Network security config |  | config | Cleartext HTTP permitted globally; trust anchors = system + user certificates; requestLegacyExternalStorage; allowBackup = true with password vault excluded | `res/xml/network_security_config.xml` | confirmed from manifest |
| ODM-1348 | Android TV | Android TV support |  | feature | LEANBACK_LAUNCHER category, android:banner, touchscreen not required, layout-watch resources also present | `MainActivity: LEANBACK_LAUNCHER` | confirmed from manifest |
| ODM-1349 | PiP | Picture-in-picture activities |  | feature | Browser and incognito activities declare supportsPictureInPicture = true | `acr.browser.lightning.activity.MainActivity` | confirmed from manifest |

### Code (17)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1350 | Automation API | Internal broadcast/service actions |  | api | Action strings (package-prefixed): action_download, action_download_list, action_force_download, action_auto_download, action_pause, action_pause_all, action_start_all, action_toggle_all, action_toggle_scheduled, action_toggle_smart_download, action_remove_queue, action_delete, action_delete_list, action_get_state, action_exit_service, action_exit_app_ui, action_refresh_settings | `idm.internet.download.manager.plus:action_*` | inferred from code strings |
| ODM-1351 | Automation API | State broadcasts |  | api | Broadcast action names: action_download_state_broad_cast (+_minimal), action_download_finished (+_minimal), action_download_broad_cast (+_multi), action_service_started / stopped, action_main_app_started / stopped, ACTION_DOWNLOAD_ROW_INSERTED; extras EXTRA_DOWNLOAD_PROGRESS, EXTRA_DOWNLOAD_STATUS | `idm.internet.download.manager.plus:action_download_state_broad_cast` | inferred from code strings |
| ODM-1352 | Limits | Maximum simultaneous downloads = 30 |  | limit | SeekPreference idm_pref_download_count min 0 max 29 (shown 1-30), default stored 2 (= 3 downloads); matches "Upto 30 simultaneous download" | `idm_pref_download_count; upto_5_downloads` | confirmed from APK preference XML |
| ODM-1353 | Limits | Maximum parts per download = 32 |  | limit | SeekPreference idm_pref_download_part min 0 max 31 (shown 1-32), default stored 7 (= 8 parts); per-download sliders also max 31; matches "Upto 32 simultaneous parts per download" | `idm_pref_download_part; sliderThreadNum` | confirmed from APK preference XML |
| ODM-1354 | Limits | Retry defaults |  | limit | Retry on, retry count 999999 (0 = unlimited), retry interval 5 s, connection timeout 60 s | `idm_pref_retry_count; idm_pref_retry_interval; idm_pref_timeout` | confirmed from APK preference XML |
| ODM-1355 | HTTP stack | OkHttp 5.3.2 and HttpURLConnection providers |  | feature | User-agent string "okhttp/5.3.2"; switch idm_pref_use_real_okhttp_provider chooses OkHttp over the built-in HttpURLConnection provider; org.apache.http.legacy library also declared | `dex string okhttp/5.3.2` | inferred from code strings |
| ODM-1356 | Download core | Segment table with byte ranges |  | feature | threads table: start, end, finished, position, uri_resoluted, content_encoding, has_byte_range, split_file_type; downloads table keeps resume flag, maxretries, speedlimit, wifionly, proxy, useragent, referer, hidden, ordernum | `threads; downloads tables` | inferred from code strings |
| ODM-1357 | Download core | Base library com.aspsine.multithreaddownload |  | feature | Multi-thread download library package present (heavily extended) | `dex types com/aspsine/multithreaddownload` | inferred from code strings |
| ODM-1358 | Checksum | Hash algorithms |  | feature | MD5 and SHA-256 worker threads for file checksums (MD5Thread, SHA256Thread); SHA-1/384/512 used for userscript resources | `dex strings MD5Thread; SHA256Thread` | inferred from code strings |
| ODM-1359 | Protocols | Supported download schemes |  | feature | http, https (cleartext allowed), magnet, .torrent via content/file, blob: and data: from WebView, ftp:// string present; no sftp / rtmp / ed2k strings found | `dex strings; AndroidManifest` | inferred from code strings |
| ODM-1360 | User agent | User-agent presets |  | feature | Browser UA choices Default / Desktop / Mobile / Custom; desktop strings: Chrome 149 on Windows 10 x64 and Chrome 137 on macOS 10_15_7; downloader has its own User Agent preference and per-download UA | `dex strings Mozilla/5.0; array user_agent` | inferred from code strings |
| ODM-1361 | Proxy | Proxy types |  | feature | NONE, HTTP/HTTPS, SOCKS4, SOCKS5; providers Manual, Orbot (Tor, port 9050), I2P (port 4444); browser proxy choices None / Orbot / I2P / Manual | `pref_proxy_titles; proxy_choices_array` | confirmed from APK preference XML |
| ODM-1362 | Engine | jlibtorrent (FrostWire) engine |  | feature | libjlibtorrent.so for arm64-v8a and armeabi-v7a; DHT, LSD, PeX, uTP, UPnP, NAT-PMP, encryption, IP filter, sequential, web seeds, SOCKS5 and I2P alerts | `lib/*/libjlibtorrent.so` | inferred from code strings |
| ODM-1363 | Subtitles | Subtitle formats |  | feature | .srt, .vtt (WEBVTT), .ass, .ttml captured/loaded; MIME application/x-subtitle-vtt, application/ttml+xml | `dex strings` | inferred from code strings |
| ODM-1364 | Encryption | Backup and vault cryptography |  | feature | AES/GCM/NoPadding, AES/CBC, HmacSHA256, Android Keystore; encrypted backup with magic header; password vault DB "password_manager_vault" | `dex strings AES/GCM/NoPadding; BackupCrypto` | inferred from code strings |
| ODM-1365 | Engine | Lightning browser base (acr.browser.lightning) |  | feature | Built-in browser is a modified Lightning browser on Android WebView with androidx.webkit support library; about text credits the library | `dex types acr/browser/lightning; settings_about_desc` | inferred from code strings |
| ODM-1369 | Automation API | Intent extras for adding downloads |  | api | Extra names in code: extra_filename, extra_title, extra_cookies, extra_referer, extra_useragent, extra_headers, extra_audio_url, extra_download_and_merge, extra_conflictaction, extra_file_path(s), extra_use_phone_storage, extra_incognito, extra_open_new_tab; list keys url_list, url_list_delimited, video_list, subs; flags secure_uri, force_editor, use_proxy, mime_type | `dex strings extra_*; secure_uri; force_editor` | inferred from code strings |

### Package (3)

| ID | Category | Item (English title) | Arabic title | Type | Options / default / limits | Key or resource | Confidence |
|---|---|---|---|---|---|---|---|
| ODM-1366 | ABI | Native ABIs |  | feature | lib/arm64-v8a and lib/armeabi-v7a only (no x86); APK size about 92 MB; minSdk 24, targetSdk 35, versionCode 30257 | `lib/` | confirmed from manifest |
| ODM-1367 | Multi-process | Multi-process architecture |  | feature | Separate processes for DownloadService, DownloadReceiver, MediaScannerService, MediaPlaybackService, TempFilesDeletionService, LogcatCaptureService, CheckAppVersion, ActionBackup, IDMTileService, IDMVpnService; largeHeap = true | `AndroidManifest android:process` | confirmed from manifest |
| ODM-1368 | Analytics | Firebase Cloud Messaging + Installations + DataTransport |  | sdk | Push messaging SDK (IDMFirebaseMessagingService); no Crashlytics or Firebase Analytics component registrar present | `ComponentDiscoveryService meta-data` | confirmed from manifest |

## 4. Platform facts read from the manifest

**Permissions (31):** INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_STATE, CHANGE_NETWORK_STATE, WAKE_LOCK, FOREGROUND_SERVICE, FOREGROUND_SERVICE_DATA_SYNC, FOREGROUND_SERVICE_MEDIA_PLAYBACK, FOREGROUND_SERVICE_SPECIAL_USE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, SCHEDULE_EXACT_ALARM, SYSTEM_ALERT_WINDOW, HIDE_OVERLAY_WINDOWS, READ/WRITE_EXTERNAL_STORAGE, MANAGE_EXTERNAL_STORAGE, REQUEST_INSTALL_PACKAGES, QUERY_ALL_PACKAGES, PACKAGE_USAGE_STATS, READ_PHONE_STATE, CAMERA, RECORD_AUDIO, ACCESS_FINE_LOCATION, USE_BIOMETRIC, USE_FINGERPRINT, VIBRATE, INSTALL_SHORTCUT, c2dm RECEIVE, plus the app's own DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION. All hardware features are declared `required=false`.

**Services and foreground-service types**

| Service | Process | Exported | Foreground type | Purpose |
|---|---|---|---|---|
| `DownloadService` | `:DownloadService` | yes (no permission attribute) | specialUse ("main download service ... can run for days ... over 100 GB") | Download engine |
| `TempFilesDeletionService` | own | no | specialUse ("secondary download service ... moves/deletes files") | Temp-file cleanup, file moves |
| `MediaScannerService` | own | yes | dataSync | Media store registration |
| `MediaPlaybackService` | own | no | mediaPlayback | Background audio/video from the browser |
| `IDMVpnService` | own | no (BIND_VPN_SERVICE) | specialUse ("vpn"), always-on not supported | Custom DNS |
| `IDMTileServicePrimary / Secondary / Tertiary / Quaternary` | `:IDMTileService` | yes (BIND_QUICK_SETTINGS_TILE) | specialUse | 4 Quick Settings tiles |
| `LogcatCaptureService` | own | no | dataSync | App log capture |
| `CheckAppVersion` | own | no | dataSync | Update check |
| `backup.AppActionBackupService` | `:ActionBackup` | no | dataSync | Backup on app open/close |
| `IDMFirebaseMessagingService` | main | yes | - | FCM pushes |
| androidx.work `SystemJobService`, `SystemForegroundService`, Room `MultiInstanceInvalidationService` | main | library defaults | - | WorkManager (scheduled backup) |

**Receivers:** `DownloadReceiver` (BOOT_COMPLETED, QUICKBOOT_POWERON, HTC quick boot; exported), `DownloadService$SystemDownloadCompleteReceiver` (DOWNLOAD_COMPLETE, guarded by SEND_DOWNLOAD_COMPLETED_INTENTS), FCM receiver, WorkManager and profile-installer receivers. **No AppWidgetProvider** (no home-screen widget) and **no Tasker/Locale plug-in** components.

**Providers:** FileProvider (`...plus.provider`), start-page clipboard image provider, Tray preferences provider (`...plus.tray`), androidx-startup, FirebaseInitProvider. No DocumentsProvider.

**Intent filters (entry points)**

| Component | Filter | Notes |
|---|---|---|
| `UrlHandlerDownloader` (alias of `Downloader`) | SEND, SENDTO `*/*` | share target, priority 860/870 |
| same | VIEW `magnet:` | priority 1000 |
| same | VIEW `content://` / `file://` with `application/x-bittorrent` or `*.torrent` path | torrent files |
| same | VIEW `http/https` any MIME (priority 100); specific MIME groups (video/*, audio/*, HLS, DASH, ogg, sdp, RealMedia, FLAC); 5,853 pathPattern entries covering 1,032 distinct file extensions | "open with 1DM+" for downloadable links |
| `Downloader` | VIEW schemes `1dmdownload`, `idmdownload`; VIEW without data | automation / deep-link API |
| `BrowserLauncher` | VIEW http/https (priority 800/805), SEND, SENDTO, WEB_SEARCH, PROCESS_TEXT | browser role |
| browser `MainActivity` | MAIN + APP_BROWSER; `info.guardianproject.panic.action.TRIGGER` | default-browser eligibility, panic |
| `IncognitoActivity` | action INCOGNITO; panic trigger | |
| `ReadingActivity` | action READING | reader mode |
| `SettingsActivity` | action SETTINGS | |
| `CustomThemePreviewActivity` | VIEW `idmtheme://`, `http(s)://apps2sd.info/theme/id/` | theme deep links |
| `IDMTileSettingsActivity` | QS_TILE_PREFERENCES | tile long-press |
| `ExitDownloadService`, `ExitAppUiAndDownloadService` | VIEW (exported) | exit shortcuts for automation |
| `MainActivity` | MAIN + LEANBACK_LAUNCHER | Android TV |
| `LauncherDefault`, `LauncherAlt01..04` | MAIN + LAUNCHER | 5 selectable app icons |
| `MainActivityLauncher`, `IncognitoActivityLauncher` (+4 aliases each, disabled by default) | MAIN + LAUNCHER | optional separate browser icons |
| Dropbox `AuthActivity` | VIEW `db-<appkey>://` | Dropbox OAuth return |

**Static shortcuts:** Settings, New Incognito Tab, New Tab (`res/xml/shortcuts.xml`); "Disable" shortcut on each optional browser launcher. **Other exported activities** without filters: WebsiteSettingsListActivity, AdblockerSourceManagementActivity, PageResourceListActivity, ManualFilterSourceActivity, HideElementFilterSourceActivity.

**Application flags:** allowBackup=true (password vault excluded by backup rules), largeHeap=true, supportsRtl=true, requestLegacyExternalStorage and preserveLegacyExternalStorage=true, TV banner, cleartext traffic permitted, user certificates trusted.

## 5. Third-party SDKs and libraries found

| Kind | Found | Evidence |
|---|---|---|
| Ads | none in this build (no AdMob / AppLovin / Unity / Meta ad classes). Leftover strings `admob_id`, `admob_pub_id`, "applovin,bidmachine" and free-build layouts (`scheduler_free`, `banner_view`) show a shared code base with the ad-supported 1DM | dex types, strings |
| Consent | strings for a data-collection consent form ("Change consent", "Consent is not required in your region"); no UMP classes seen | strings |
| Analytics / crash reporting | no Crashlytics, no Firebase Analytics registrar; only Firebase Cloud Messaging + Installations + DataTransport | ComponentDiscoveryService meta-data |
| Push | Firebase Cloud Messaging (`IDMFirebaseMessagingService`, topic opt-out activity) | manifest |
| Billing / licensing | Google Play Licensing (LVL) classes `com.google.android.vending.licensing.*`; no Play Billing client | dex types |
| Cloud backup | Dropbox Core SDK (largest third-party package, 5,454 type references), Google Drive through REST (`googleapis.com`, OAuth, Google Sign-In/auth classes), custom REST server client | dex types, strings |
| Torrent | FrostWire jlibtorrent (`libjlibtorrent.so`) | lib/, dex types |
| Media processing | ffmpeg-kit (`libffmpegkit.so`, libavcodec/avformat/avfilter/avdevice/swresample/swscale) | lib/ |
| Player | androidx.media3 UI classes and `exo_*` strings (overlay player controls) | dex types, strings |
| Networking | OkHttp 5.3.2 (`okhttp/5.3.2`), legacy `com.squareup.okhttp`, `org.apache.http.legacy`, Conscrypt/BouncyCastle JSSE hooks | dex strings, manifest |
| Parsing | jsoup, Gson, Snacktory (reader mode) | dex types, strings |
| Browser base | Lightning browser (`acr.browser.lightning`), androidx.webkit boundary interfaces | dex types |
| Download base | `com.aspsine.multithreaddownload` | dex types |
| UI | Material Components (M3), ButterKnife, material-dialogs, MaterialEditText, MaterialProgressBar (zhanghai), color picker (jaredrummler), BetterPickers (time / recurrence / timezone), Tray preferences (grandcentrix) | dex types, manifest |
| Jetpack | WorkManager, Room, Biometric, Startup, ProfileInstaller, Emoji2 | manifest |
| Repackager additions (ignored) | LITEAPKS / 9mod update-check strings | dex strings |

## 6. Limits and constants

| Item | Value in this APK | Evidence |
|---|---|---|
| Simultaneous downloads | 1-30, default 3 | `idm_pref_download_count` min 0 max 29 default 2; string "Upto 30 simultaneous download" |
| Parts per download | 1-32, default 8 (global); per-download slider 1-32 | `idm_pref_download_part` min 0 max 31 default 7; `sliderThreadNum` max 31 |
| Retry | on; count 999999 (0 = unlimited); interval 5 s | `pref_retry.xml` |
| Connection timeout | 60 s | `idm_pref_timeout` |
| Speed limiter | off by default; stored default 10240; per-download scale 8.0KB/s ... MAX (download), 1.0KB/s ... MAX (upload) | `pref_advanced.xml`, `new_download` layout |
| Battery stop level | 0 (Off) to 80 % | `idm_pref_battery_limit` |
| Torrent | max connections 500, max peers 500, random port on, DHT/LSD/PeX/UPnP/NAT-PMP on, uTP off, sequential off, seed finished off, encryption "prefer" both ways | `pref_torrent.xml` |
| Torrent piece verify from memory | Off / 256 KB ... 16 MB, default 4 MB | `torrent_hash_piece_size` |
| Torrent write merge buffer | Off / 64 KB ... 4 MB, default 1 MB | `torrent_merge_buffer_size` |
| Overlay window | width 0-75 % (default 75), height 0-50 % (default 30), text 0-99 dp (default 11), offsets 0-50 % | `pref_overlay.xml` |
| Vibration | 0-100 x10 ms per event (start 0, error 30, complete 20, all complete 20) | `pref_notification.xml` |
| Password manager | PIN at least 6 digits; export password at least 12 characters; generated passwords kept 24 h; field limits 512 / 500 / 500 / 10000 | strings, `dialog_add_edit_password` |
| Userscript logs | 100 MB default cap, checked every 3 days | string `userscript_log_limit_description` |
| History list limit | 100 / 500 / 1000 / 5000 / 10000 / All / Custom | `dialog_browser_history_limit` |
| Overlay player speed | custom 0.25 to 5 | string `overlay_custom_speed_hint` |
| Free vs Plus (texts only) | Plus-only according to the free-build layout and strings: no ads, scheduler, proxy, themes, custom DNS servers, individual speed limits, 30 downloads, 32 parts. Resource names `upto_5_downloads` and `upto_16_threads` suggest older free limits of 5 downloads and 16 parts | `scheduler_free`, `upgrade_required_*`, `speed_limit_desc` |

## 7. Arabic translation coverage

| Scope | Default strings | With Arabic value | Coverage |
|---|---|---|---|
| All string resources (app + libraries) | 3,402 | 1,395 | 41.0 % |
| App strings only (334 library strings removed) | 3,068 | 1,150 | 37.5 % |
| Preference titles (unique preferences and headers) | 311 | 157 | 50.5 % |
| Menu items (unique per menu family) | 428 | 268 | 62.6 % |
| All inventory rows with an app-supplied Arabic title | 1,369 | 679 | 49.6 % |

For comparison the Russian resource set has 2,377 strings (69.9 %). The Arabic gap is concentrated in newer features: password manager (`pm_*`) 0 of 148, overlay video player (`overlay_*`) 5 of 184, userscripts 0 of 74, backup and restore 0 of 52, translation 0 of 19, start page 3 of 53, hide element 3 of 52, video + audio download 0 of 19, feedback 0 of 21. An Arabic-first product can therefore lead 1DM+ on all 20.0-generation features. In the CSV, `description_ar` uses the app's own Arabic title where it exists and a hand-written Arabic sentence elsewhere.

## 8. Comparison with the master list

Merge map `onedm_merge_map.csv`: **691 MATCH, 665 NEW, 13 NOISE** (1,369 rows). MATCH means a master row names or clearly describes the item; NEW means the item is a granular 1DM+ setting, action or message that no master row names (the nearest umbrella row is quoted in the reason). NOISE is limited to generic list menus, layout or provider plumbing, two absence notes and two implementation details. The matching was done with keyword evidence against hand-picked candidate rows per group plus explicit overrides; spot checks of about 200 MATCH decisions during tuning found roughly 5-8 % wrong or debatable pairings, so the map should be reviewed before rows are merged automatically.

### 8.1 Master rows that this APK contradicts or corrects

| Master row | Claim in master | What the APK shows |
|---|---|---|
| B-0443 Crawl depth levels | note: "1DM has a single recursion level" | The grabber has a numeric "Recursion level" field (default 1, up to 2 digits) and a "Recurse into pages which are from same domain only" option (`dialog_grabber_level`) |
| C-0317 Grouped settings tree | "General, Advanced, Notification, Retry, Automation, Torrent, Overlay, Browser (six sub-groups), Site settings" | Downloader settings have 9 sections: General, Automation, Notification, Retry, **Proxy**, Torrent, Advanced, Overlay, Browser. Browser settings have **8** preference screens (General, Media, Bookmark, Display, Privacy, Website permissions, Accessibility, Advanced) plus Site settings list, Userscripts and an FAQ link |
| A-0239 SOCKS4 / SOCKS4a proxy | found_in does not list 1DM | Proxy type list is NONE / HTTP/HTTPS / SOCKS4 / SOCKS5 (`pref_proxy_titles`); providers Manual / Orbot / I2P |
| A-0127 Daily download / data-usage limit | "daily" limit with scope 1DM only or whole device | Three independent profiles (mobile, Wifi, Wifi + mobile), each with a session period (number + unit, not only daily), limit in MB, optional upload counting and session reset; subscriber ID field for the plug-in |
| C-0346 Selective export / import of data | categories: settings, bookmarks, history, download list, saved pages, hosts | Category constants in code also include PASSWORDS, USERSCRIPTS, cookies, tabs and theme; browser passwords need encryption or explicit confirmation |
| A-0128 Download limit inside the scheduler | "download-limit option alongside its retry option" | The scheduler layout has "Custom retry count" and a speed-limit slider with an enabling checkbox; no data or count limit field is present in `scheduler.xml` |
| C-0200 Configurable tile actions | lists the ADM action set, found_in "ADM; 1DM" | 1DM+ has four tile services with their own action list (strings: Toggle Smart download, Start/Pause all downloads, Start/Pause scheduled downloads, exit variants ...); the ADM list does not apply |

### 8.2 Master notes marked "unverified" that the APK settles

| Master row | Open point | Result |
|---|---|---|
| A-0306 Mainline DHT | "1DM DHT settings unverified" | `enable_dht` switch, default on; also LSD (on), PeX (on), uTP (off), UPnP (on), NAT-PMP (on) |
| A-0327 Protocol encryption | "1DM encryption settings unverified" | Incoming and outgoing: Prefer / Require / Disable (default Prefer); level: Both / Both (prefer full stream) / Handshake only / Full stream only |
| A-0347 Sequential download | "1DM unverified" | Global switch `sequential_download` (default off) and per-torrent checkbox in the add dialog |
| A-0381 Share-ratio limit | "1DM ratio limits unverified" | No ratio or seeding-time limit preference exists in `pref_torrent.xml`; only "Seed finished torrents" (default off) |
| A-0159 FTP | "1DM FTP unverified" | No ftp intent filter; only the literal `ftp://` appears in code and the browser message says "Can only download http or https URLs". FTP support is not evidenced |
| C-0237 Right-to-left languages | "still need a device test" | `supportsRtl=true` and `layout-ldrtl` resources exist; rendering quality still needs a device test |
| C-0487 / A-0509 free limits | "free about 10 (likely)" | Not settled: this is the Plus package; resource names hint at older free limits (5 downloads, 16 parts) |

### 8.3 Master claims confirmed by the APK (selection)

1dmdownload / idmdownload schemes and extras (`extra_filename`, `extra_cookies`, `extra_referer`, `extra_useragent`, `extra_headers`, `url_list`, `url_list_delimited`, `video_list`, `subs`, flags `secure_uri`, `force_editor`, `hide_browser_option`); backup providers local / Google Drive / Dropbox / custom REST with password, schedule, Wifi and retention rules; four Quick Settings tiles; five app icons; MD5 and SHA-256 with clipboard compare; default folder name `1DMP`; export files `.1dm` / `.idm`; Play licence check; no Crashlytics; data-usage plug-in app; per-domain part limits; exit activities; diagnostics switch off by default; system DownloadManager hand-off; FAT32 4 GB error.

## 9. What remains unverified

- **Runtime behaviour.** Nothing was run. Which options are visible on which Android version, what each switch really does, defaults applied in code (for example the stored speed-limit default 10240 and its unit), and whether listed strings are still reachable in the UI are not verified. About 20 option strings were found without a preference or layout that hosts them ("strings only" rows).
- **Free versus Plus.** The Plus-only list comes from upsell texts in shared resources. The free app's real limits (downloads, parts), and whether this repackaged copy changes any gate, could not be settled.
- **Code-built lists.** Entries of dialogs filled in code were not read from bytecode: tile action list, "show action dialog" conditions, downloader user-agent presets, main-tab chooser, backup data categories (only constants seen), overlay toolbar positions, per-site setting names, category extension lists, search-engine list order.
- **Engine internals.** Buffer sizes, segment sizing rules, redirect and cookie handling, HLS live support, DASH variants, FTP, checksum auto-validation and the Mega / Google Drive / social-site extractors were only seen as strings or names.
- **Site list.** Supported hosts are inferred from strings (Facebook, Instagram, TikTok, Twitter/X, Pinterest, Tumblr, Reddit, Mega, Google Drive, Vimeo); server-side "sync settings" may change it.
- **Arabic quality.** Coverage was counted; wording quality and RTL layout were not reviewed on a device.
- **Merge map.** Decisions are keyword-assisted and need human review before automatic merging.
