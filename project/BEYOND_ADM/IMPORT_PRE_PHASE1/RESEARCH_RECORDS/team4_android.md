# Team 4 research report: Android download managers other than ADM and 1DM

Research-only deliverable, compiled 18 November 2026. No code was written.

## How to read this report

- **Scope:** 21 sections covering general download managers, built-in and browser managers, media downloaders, and apps discovered along the way. ADM and 1DM are out of scope and appear only where a source compares them.
- **Feature rows catalogued:** 642 (510 confirmed, 110 likely, 22 unverified). A row can bundle a few closely related settings.
- **Confidence:** *confirmed* = first-party evidence (store listing, official README/docs/release notes, or the app's own source strings and manifest); *likely* = reputable third-party review or secondary listing; *unverified* = single weak source, conflicting sources, or not found.
- **Free/Paid:** tier in which the feature is available; "Unknown" where the source did not say.
- **Method:** web searches and page fetches of listings, READMEs, changelogs and reviews; for the nine open-source apps the repositories were cloned and the English string resources and Android manifests were read directly, which is why their settings lists are far more complete than those of closed-source apps. Text is paraphrased.
- **Limit:** the shared web-search budget ran out after 23 searches, so several closed-source apps are thinly covered. See section 25.

## Rows per app

| Section | Rows |
|---|---|
| 1. Free Download Manager (FDM) for Android | 25 |
| 2. Turbo Download Manager (TDM) - Point Blank | 26 |
| 3. Loader Droid | 27 |
| 4. Download Navi (also listed as "Navi Download Manager") | 72 |
| 5. GigaGet | 13 |
| 6. Gopeed (Android) | 68 |
| 7. AB Download Manager (Android) | 74 |
| 8. Aria2App (plus Aria2Android) | 35 |
| 9. Download Accelerator Plus (DAP) for Android | 23 |
| 10. DVGet, "Download Manager for Android" and similar clones | 17 |
| 11. Built-in download managers: Chrome, Samsung Internet, Xiaomi, Android system | 14 |
| 12. Browsers with strong download managers: UC Browser, Kiwi, Via, Opera | 16 |
| 13. Seal | 49 |
| 14. YTDLnis | 81 |
| 15. NewPipe | 19 |
| 16. LibreTube (downloads) | 10 |
| 17. Snaptube | 12 |
| 18. VidMate | 15 |
| 19. Videoder | 14 |
| 20. TubeMate | 16 |
| 21. Other apps found during discovery | 16 |

---

# 1. Free Download Manager (FDM) for Android

**Developer:** SoftDeluxe, Inc. **License:** proprietary freeware. **Status:** active (Play listing updated 31 Jul 2026; APKMirror build 6.35.1.7021 uploaded 22 Sep 2026). **Pricing:** free, no paid tier found. **Ads:** none reported by reviewers; IzzyOnDroid flags a Firebase SDK. Play: 1M+ installs, about 4.8 stars; data-safety form declares no data collected or shared.


### Protocols and engine

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| HTTP/HTTPS segmented download | Splits a file into sections and fetches them simultaneously; listing claims up to 10x speed-up | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| BitTorrent download | Downloads .torrent content with the BitTorrent protocol inside the same list as normal downloads | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Magnet link support | Accepts magnet: links as torrent sources | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Torrent file priorities | Per-file priority control inside a torrent | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Seeding disabled | A reviewer reports torrents are download-only (no seeding) on Android | Free | https://www.guidingtech.com/best-download-managers-for-android/ | likely |
| Resume broken downloads | Interrupted transfers continue from where they stopped | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Resume expired links | Listing says downloads whose links expired can be resumed (link refresh) | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Media format handling | Listing names WEBM, AVI, MKV, MP4, MP3 as supported media types | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| No YouTube downloading | Explicitly unsupported for ToS reasons | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |

### Queue, scheduling, network rules

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multiple simultaneous downloads | Several files download at once with central control | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Traffic-usage modes (Fast / Moderate / Slow) | Three presets that cap speed and adjust the number of simultaneous downloads so browsing stays usable | Free | https://www.guidingtech.com/best-download-managers-for-android/ | likely |
| Traffic adjustment (generic) | Bandwidth can be tuned to browse and download together | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Pause slow downloads so others go first | New setting (2026 What's New) that deprioritises stalled/slow items | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Scheduler | Start downloads at a set time | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Wi-Fi-only auto download | Downloads run automatically only when on Wi-Fi | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Pause / resume per item | Standard controls; some servers do not allow pause (user review) | Free | https://www.guidingtech.com/best-download-managers-for-android/ | likely |

### Files and storage

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Auto-sort by file type | Finished files go to predefined folders per type | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |
| Save-to folder setting | Default destination can be changed; per-download options exist | Free | https://www.makeuseof.com/tag/android-download-manager-apps/ | likely |
| Storage permission only | Listing states only file-write and network permissions are requested | Free | https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm | confirmed |

### Browser, UI, misc

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Built-in web browser | In-app browser to find and start downloads; users say it is slow and buried in settings with no home shortcut | Free | https://www.guidingtech.com/best-download-managers-for-android/ | likely |
| Light and dark themes | Two colour modes | Free | https://www.androidauthority.com/best-android-download-managers-1019918/ | likely |
| 20+ UI languages | Localised interface | Free | https://www.guidingtech.com/best-download-managers-for-android/ | likely |
| No ads | Reviewers describe the app as ad-free | Free | https://www.androidauthority.com/best-android-download-managers-1019918/ | likely |
| Firebase SDK present | Analytics/crash library flagged by IzzyOnDroid | Free | https://android.izzysoft.de/applists/category/named/network_downloadmanager?lang=en | likely |
| Clipboard monitoring, widgets, QS tile, checksum, proxy, speed-limit number field | Not found in any source for the Android build | Unknown | (no source found) | unverified |

---

# 2. Turbo Download Manager (TDM) - Point Blank

**Developer:** Point Blank (package com.okythoos.android.tdmpro). **License:** proprietary (one 2026 list calls it open source; no repository found, treat that as wrong). **Status:** maintenance only; last build 8.05 (29 Aug 2024, Android 14 compatibility). **Pricing:** free. **Ads:** yes (AdMob and Firebase flagged by IzzyOnDroid). Languages: EN, ES, PT, FR, IT.


### Engine

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-threaded acceleration | Splits a download across multiple connections; depends on server support | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Up to 10 threads per download | Third-party listing gives 10 sub-connections as the cap | Free | https://malavida.com/en/soft/turbo-download-manager/android | likely |
| Turbo mode | Toggle that unlocks the maximum thread count | Free | https://malavida.com/en/soft/turbo-download-manager/android | likely |
| Multi-network boost | Combines Wi-Fi, cellular and Ethernet interfaces simultaneously for one download | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Automatic retry | Failed downloads are retried automatically | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Resume failed downloads | Recovery of interrupted items | Free | https://malavida.com/en/soft/turbo-download-manager/android | likely |
| Checksum verification | MD5, SHA1 and SHA256 | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| No file-size limit | Large files supported | Free | https://malavida.com/en/soft/turbo-download-manager/android | likely |
| No YouTube | Explicitly excluded | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |

### Queue and control

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download queue with pause/resume | Queued and concurrent items | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Background downloading | Continues when the app is not in front | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Per-download speed adjustment | Speed limit can be set per item | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Scheduling | One list claims scheduling; not in the first-party description | Free | https://en.androidguias.com/download-manager-for-android-that-you-should-download/ | unverified |

### Files

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Direct download to external SD card | Destination may be removable storage | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Automatic file renaming | Avoids name collisions | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Download history | List of past downloads | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Media thumbnails | Thumbnails for media files in the list | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |

### Media

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Built-in media player | Plays video, audio and images in-app | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Play while downloading | Media can be previewed before the download completes | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |

### Notifications

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Visual and sound notifications | Notification type is selectable | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |

### Turbo Browser

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download detection in browser | Built-in browser detects downloadable files | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Bookmarks and history | Standard browser features | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Mobile / desktop view switch | User-agent mode toggle | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Content block manager | Blocks images, ads and scripts | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Open link in external browser | Hand-off option | Free | https://www.apkmirror.com/apk/point-blank/turbo-download-manager-and-browser-2 | confirmed |
| Intercept links from Chrome/Firefox | Appears as a handler for links opened in other browsers; another review says share-menu only | Free | https://malavida.com/en/soft/turbo-download-manager/android | likely |

---

# 3. Loader Droid

**Developer:** Dmitry Voronkevich (package org.zloy.android.downloader). **License:** proprietary. **Status:** discontinued (AlternativeTo: website gone; last builds v1.0.1 in 2018, last store update 30 Jan 2019). **Pricing:** free with ads; paid Pro licence key removes ads and unlocks extras. **Ads/SDKs:** AdMob, Google Analytics.


### Capture

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Automatic link interception | Registers as a handler so downloads started in the stock browser and most apps are offered to Loader Droid with no setup | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| LD Ultimate Link Interceptor companion app | Separate add-on from the same developer that widens interception | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Share-menu entry | Any shared link can be sent to the app | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Manual add (+ button) | Paste or type a URL | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Embedded browser with link detection | Tapping a downloadable link in the built-in browser adds it | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Clipboard link capture | One list says links are captured from the clipboard | Free | https://en.androidguias.com/download-manager-for-android-that-you-should-download/ | unverified |
| Media discovery on web pages | Finds audio/video on a page that was shared instead of a file | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Special page mode | When a share resolves to an HTML page, lets the user navigate to and pick the real media link | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Block page-only downloads | HTML pages are not downloaded by default | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |

### Engine

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Split download in parts | Typically 3 connections per file | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Resume | Continues from the interruption point after drops or manual pause | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Auto pause on connection loss / auto resume on return | Connectivity-driven state changes | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Link replacement | Swap an expired URL for a new one or a mirror and keep progress | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |

### Rules and scheduling

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Per-link allowed connection type | Each download declares which networks it may use (Wi-Fi, 3G; Wi-Fi-only default; mobile and roaming optional) | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Scheduled downloads / time window | Downloads run only at chosen times | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Download while charging condition | One 2026 list describes conditional starts such as charging | Unknown | https://geekchamp.com/?p=250596 | unverified |
| Speed limit | Cap to avoid lag | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Add-download dialog / add automatically | A dialog lets you edit details before start; a preference skips it | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |

### Files and UI

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Auto-grouping by file type | List grouped by type | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Media rescan | Finished media is pushed to the Android media database | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Notification progress | Progress in notification bar | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Completion sound (can be disabled) | Audible alert at finish | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Light / dark colour scheme | Two themes | Free | https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | confirmed |
| Built-in tutorial pages | Skippable readme shown at first run | Free | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Music Library | Listed as a feature tag without detail | Unknown | https://alternativeto.net/software/loader-droid/about | unverified |

### Paid

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Ad removal / ad area shows download info | Pro removes ads or reuses the banner area for stats | Paid | https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | likely |
| Higher connection limits and extended rules in Premium | Claimed by one 2026 list | Paid | https://geekchamp.com/?p=250596 | unverified |

---

# 4. Download Navi (also listed as "Navi Download Manager")

**Developer:** Tachibana General Laboratories / Yaroslav Pronin. **License:** GPL-3.0-or-later. **Status:** stalled (last F-Droid release 1.6.2, 19 Mar 2022; last repo commit 24 May 2025; 124 open issues; AlternativeTo marks it discontinued). **Pricing:** free. **Ads/trackers:** none. Android 4.4+. Rows marked source are taken from the app's own strings/manifest. Note: one 2026 list claims it is aria2-based with FTP/magnet support; the source shows a native HTTP(S) engine and an ftp:// intent filter only, no torrent code.


### Capture and intents

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Open http/https/ftp links | Manifest registers VIEW handlers for http, https and ftp schemes | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/AndroidManifest.xml | confirmed |
| Share-sheet target | ACTION_SEND handlers accept shared links | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/AndroidManifest.xml | confirmed |
| Launcher app shortcut: Add download | Static shortcut opens the add dialog | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/AndroidManifest.xml | confirmed |
| Clipboard picker in add dialog | "Clipboard" action offers links found in the clipboard | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Auto connect on opening add dialog | Setting: fetch file info as soon as the dialog opens | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Built-in browser (Navi Browser) | WebView browser with long-press Download / Copy link | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Add-download dialog

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Link, name, description fields | Editable before start | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Size and free-space display | Shows file size and free space of the chosen folder; errors if insufficient | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Number of pieces slider | Per-download piece count (max 16) | Free | https://github.com/TachibanaGeneralLaboratories/download-navi | confirmed |
| Per-download user agent | Pick or add a user agent string | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Referer header field | Advanced field for Referer | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Checksum field | Optional MD5 or SHA-256 to verify after download | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Per-download unmetered-only and retry flags | Toggles in the dialog | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Uncompress archive flag | Per-download auto-extract | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Folder picker with new-folder | Internal chooser plus system (SAF) picker option | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Replace-file prompt | Asks before overwriting an existing file | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Partial-download warning | Tells the user when the server does not support pause/pieces | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Engine and limits

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-part download | Up to 16 pieces per file | Free | https://github.com/TachibanaGeneralLaboratories/download-navi | confirmed |
| Maximum active downloads | Setting, default 3 | Free | https://github.com/TachibanaGeneralLaboratories/download-navi | confirmed |
| Maximum retries | Setting; 0 disables retries | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Timeout | Connection timeout in ms; 0 means infinite | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Speed limit per piece | KiB/s per piece; 0 is unlimited | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Replace duplicate downloads | Setting: a new item with the same URL replaces the old one | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Pre-allocate disk space | Reserve the full size at start (Android 5+) | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Google Drive link handling | Fixed progress and pause for Drive links (v1.5) | Free | https://f-droid.org/en/packages/com.tachibana.downloader | confirmed |
| Content-Disposition parsing, HTTP 307 handling | File-name detection and redirect fixes | Free | https://f-droid.org/en/packages/com.tachibana.downloader | confirmed |

### Network and power rules

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Unmetered connections only | Global setting (Wi-Fi/Ethernet) | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Roaming control | Allow or block downloading while roaming | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Download only when charging | Pauses everything when unplugged | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Battery control | Pause all when battery falls below a default threshold; not applied while charging | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Custom battery percentage | User-chosen threshold | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Keep CPU awake | Wake-lock option for screen-off slowdowns | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Battery-optimisation prompt | Asks to exempt the app for reliable background work | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Autostart at boot | Starts app after boot and resumes items not manually paused | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Storage and post-actions

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Save downloads in (default folder) | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Move after download | Move finished files to another folder | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Delete file if an error occurs | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Auto-uncompress | Android 8+: zip, tar, 7z, ar, cpio, dump plus gzip, bzip2, xz, lzma, Pack200, DEFLATE(64), Z; RAR removed for licence reasons | Free | https://f-droid.org/en/packages/com.tachibana.downloader | confirmed |
| Hide non-writable directories | Built-in file chooser hides them on Android 11+ | Free | https://f-droid.org/en/packages/com.tachibana.downloader | confirmed |

### List, filters, details

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Queued / Completed tabs | Two main lists | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Drawer filter: category | Others, Documents, Images, Video, APK, Audio, Archives | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Drawer filter: status | Running / Stopped | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Drawer filter: date added | Today, Yesterday, Week, Month, Year | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Sorting | Date added, name, size, category, none | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Search | Search in list | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Multi-select, select all | Batch delete/share | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Delete with downloaded file | Checkbox in delete confirmation | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Pause all / Resume all | Global actions (also in notification) | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Redownload | Restart a finished/failed item | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Share file / Share URL / Open using | Item actions | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Details sheet | Downloaded/total, pieces, date, user agent, edit name/URL/folder with "applying params" job | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Hash calculation | Calculate MD5 and SHA-256 on demand in details | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Row template | Progress, size, ETA and speed in one line | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Notifications

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Progress notification toggle | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Finish notification toggle | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Pending notification toggle | Setting for queued/waiting items | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Sound on/off and custom sound | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| LED indicator and LED colour | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Vibration | Setting | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Foreground notification with Shutdown | Persistent notification with pause-all/resume-all and shutdown of the service | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Waiting for network / waiting for retry states | Shown in the notification | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Browser settings

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Address bar at bottom | Layout option | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Start page and search engine | Settings | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Allow JavaScript / popup windows | Toggles | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Cache and cookies toggles, clear cache, delete cookies | Privacy controls | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Do Not Track | Sends DNT | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Desktop version toggle | Per-page | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Bookmarks | Add, edit, list | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Browser icon in launcher / hide from menu / disable as system link handler | Three separate switches | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Appearance and platform

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Themes: Light, Dark, Black | Requires app restart | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Android TV and Chrome OS support | Leanback launcher entry | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/AndroidManifest.xml | confirmed |
| Crash report dialog | User can add a comment and send the report | Free | https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml | confirmed |

---

# 5. GigaGet

**Developer:** Peter Cai / PaperAirplane Dev Team. **License:** GPL-3.0-or-later. **Status:** discontinued (repo description says so; last commit 4 Oct 2015; users report crashes on Android 6). **Pricing:** free, no ads. Historically important because NewPipe's downloader was derived from it.


### Features (from source strings and manifest)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-thread download | "New mission" dialog with a per-download thread count | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Fetch file name | Button resolves the file name from the URL/server | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Server-unsupported detection | Error when server cannot do ranged downloads | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Start / pause / view / delete per mission | Item menu | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Mission details | URL, path, created date, total size, downloaded size, speed, blocks count, threads count | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Checksum | MD5 and SHA1 of a finished file | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| List / grid switch | Two layouts for the mission list | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Simple Browser | Minimal in-app browser | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Video detector | Scans the current page for video URLs ("Oops, no video detected" on failure) | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Open with GigaGet | VIEW handler for http/https plus share target | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Download directory setting | Needs restart to apply | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Foreground "GigaGet is running" notification | Tap for details | Free | https://github.com/PaperAirplane-Dev-Team/GigaGet | confirmed |
| Crash on Android 6 | Reported by an F-Droid forum user after the project stopped | Free | https://forum.f-droid.org/t/alternative-for-gigaget-downloader/480 | likely |

---

# 6. Gopeed (Android)

**Developer:** GopeedLab (monkeyWie). **License:** GPL-3.0. **Status:** very active (commits Nov 2026; 2.0.0 Beta 3 is the public beta with a new native Flutter UI and Go core over FFI). **Pricing:** free; donations. **Ads:** none; optional anonymous usage analytics toggle. Android min API 21. Strings are shared across platforms; rows are limited to items that apply to mobile or are platform-neutral.


### Protocols

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| HTTP/HTTPS multi-connection | Connections count setting; multi-threaded segments | Free | https://github.com/GopeedLab/gopeed | confirmed |
| BitTorrent | DHT, PEX, uTP, web seeds, UPnP, WebTorrent listed in docs | Free | https://gopeed.com/docs | confirmed |
| Magnet links | Manifest registers the magnet: scheme | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| .torrent file association | Opens file:// and content:// torrents by extension and MIME type | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| ed2k | TCP/UDP listen ports, server addresses, server.met and nodes.dat sources | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| FTP with encryption choice | None, explicit TLS (FTPES), implicit TLS (FTPS) | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### Capture and intents

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Open http/https links | VIEW handler | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| Share target (single and multiple) | SEND and SEND_MULTIPLE | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| Text-selection action | PROCESS_TEXT entry lets selected text in any app be sent to Gopeed | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| gopeed:// deep-link scheme | Custom URL scheme for automation | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| VIEW_DOWNLOADS handler | Can act as the system "view downloads" target | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/android/app/src/main/AndroidManifest.xml | confirmed |
| Set as default BT client | Setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Browser extension hand-off | Chrome/Edge/Firefox extension sends downloads to the app (desktop pairing) | Free | https://github.com/GopeedLab/gopeed | confirmed |

### Create-task flow

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-line link entry | One link per line; HTTP, HTTPS, magnet; drop torrent file | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Resolve step with file list | Resolves the resource and lets the user tick files before creating the task | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Direct Download / skip resolving | Create tasks immediately without the resolve step; can be the default | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| History links | Recently used URLs offered in the create dialog | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Rename | Rename before download; "keep original name" mode | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Custom HTTP headers | Header name/value pairs per task | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Per-task connections | Advanced option | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Per-task proxy | Proxy can be picked in the create flow | Free | https://www.pulse.bot/consumer-tech/news/this-open-source-app-made-every-download-manager-i-used-before-feel-unnecessary-8e691628-ecb3-4ef8-9405-bd359ade8e3f/ | likely |
| Per-task trackers | One tracker URL per line | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Checksum verify | Algorithm plus expected hash, validated for length and hex | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Path placeholders | Insert year, month, day, full date into the download path | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Quick folders / category picker | Choose a category or a recent folder | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### Task management

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Pause, continue, retry, delete | Per task and batch | Free | https://github.com/GopeedLab/gopeed | confirmed |
| Start all / pause all | Global actions | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Multi-select | Select, select all, deselect, batch delete with "delete downloaded files" option | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Search and status filters | Search downloads; filter by status | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Task recovery after restart | State persisted | Free | https://github.com/GopeedLab/gopeed | confirmed |
| Auto-start incomplete tasks on startup | Setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Auto delete missing-file tasks | Setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Concurrent downloads limit | Setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Max retries | Setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Update URL (manual) | Replace an expired link and resume | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Listen for URL update | Task waits; when a matching new URL arrives the app offers to update the pending task instead of creating a new one | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Task detail tabs | Details, files, statistics; piece map, connection status with retry counts | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Torrent statistics | Peers, seeders, leechers, uploaded, share ratio, share duration, client names | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Open file / open folder / share / copy | Item actions | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### Torrent settings

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Tracker subscription | Subscribe to tracker lists with daily auto-update; add custom trackers | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Seed config | Keep seeding until stopped, or stop at seed ratio or seed time (minutes) | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| DHT and PEX toggles | Settings | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Auto create BT task from .torrent and delete the .torrent | Two settings | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### Files and storage

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Default download directory | Setting; "save as default" in dialog | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Android storage mode choice | App storage (reliable, removed on uninstall) or shared Download/Gopeed (kept after uninstall, device-dependent) | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Download categories | Music, Video, Document, Program plus custom; auto-route by extension to category folder | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Use server time for file | Setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Automatic archive extraction | Auto-extract, archive password, delete archives after extraction, multi-part "waiting for parts" | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### Network

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Proxy | None, system, custom (server, username, password) | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Default User-Agent | Setting for HTTP(S) | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Skip certificate verification | Per-task option | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| GitHub mirror acceleration | Rewrites GitHub URLs through configurable mirrors | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### Extensibility and automation

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| JavaScript extensions | Decentralised extensions add sources (video sites, model hubs, cloud drives) | Free | https://github.com/GopeedLab/gopeed | confirmed |
| Extension store | In-app market with search, sort by stars/installs/updated, install from URL or local folder, update, uninstall | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| REST API | TCP port or socket, API token, start/stop/restart from settings | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| MCP endpoint for AI agents | Tools to resolve, create, list, pause, continue, delete tasks; setup guide in app | Free | https://github.com/GopeedLab/gopeed | confirmed |
| Webhooks | HTTP POST on task complete/fail; multiple endpoints; test button | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Post-download scripts | Run scripts after successful download | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |

### UI and system

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Themes | System, light, dark | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Accent colour | Eight colours (green, red, rose, orange, cyan, blue, amber, purple) | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Responsive phone/tablet layout | Adaptive UI | Free | https://github.com/GopeedLab/gopeed | confirmed |
| 20+ languages | i18n | Free | https://github.com/GopeedLab/gopeed | confirmed |
| Background service notification | "Downloads can continue in the background"; task completed/error notifications | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| In-app updater | Notify for updates, release notes, verified install | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Usage analytics toggle | Opt in/out of anonymous usage data | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Log directory | Developer setting | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Press back again to exit | Exit confirmation gesture | Free | https://github.com/GopeedLab/gopeed/blob/main/ui/flutter/lib/l10n/app_en.arb | confirmed |
| Speed limit, scheduler, queue priorities | Not found in strings or README | Unknown | (no source found) | unverified |

---

# 7. AB Download Manager (Android)

**Developer:** amir1376 and contributors. **License:** Apache-2.0. **Status:** very active; Android support arrived in v1.8.0 and is extended in every release (latest seen v1.10.2). **Pricing:** free; donations. **Ads:** none. Strings are shared with desktop; desktop-only items (system tray, shutdown system, native menu bar, browser-extension server) are excluded or marked.


### Capture and add

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| In-app browser | Added for Android; tabs, open in new/background tab, paste-and-go | Free | https://github.com/amir1376/ab-download-manager/blob/master/CHANGELOG.md | confirmed |
| Browser bookmarks | Add, edit, remove (v1.8.5) | Free | https://newreleases.io/project/github/amir1376/ab-download-manager/release/v1.8.5 | confirmed |
| Browser as launcher icon / default browser | In-app browser can appear as its own launcher icon and be set as the default browser, which is how link interception works on Android | Free | https://newreleases.io/project/github/amir1376/ab-download-manager/release/v1.8.5 | confirmed |
| VIEW handler for http/https | Manifest; no ACTION_SEND filter found in the manifest | Free | https://github.com/amir1376/ab-download-manager/blob/master/android/app/src/main/AndroidManifest.xml | confirmed |
| Scan QR code | Add a download by scanning; needs camera permission | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Import from clipboard | Imports all links found in the clipboard | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Batch download with wildcards | URL pattern with *, numeric range from/to, wildcard length, first/last link preview, max list size | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Multi-add save strategy | Each item to its own category, all in one category, or all in one location | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Duplicate handling | Choose: add numbered file, override existing, update existing link and credentials, or show the existing item | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Remember last queue + long-press Add | Long-pressing Add sends the download straight to the remembered queue | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Disable Add button while loading | Setting to wait for file info | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Export / import download list as JSON | Backup of the list | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |

### Per-download options

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Thread count | 0 means default | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Speed limit | Per item | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Username / password | HTTP auth for protected links | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Download page (referrer) | Stores the originating page | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Custom User-Agent | Per item | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| File checksum | Saved expected hash per item | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Edit download / refresh link | "Update from download page": with the edit window open, re-trigger the download in the browser to refresh an expired link; warns on size mismatch | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |

### Engine

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Dynamic part creation | When a part finishes, the largest remaining part is split again | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Minimum part size | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Global thread count | Maximum threads per item, with resource warning | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Maximum retries | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Max concurrent downloads (unqueued) | Default changed from unlimited to 3 in v1.9.0 | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Global speed limiter | On/off with a global limit value | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Sparse file allocation | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Append .part to incomplete files | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Use server Last-Modified time | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Ignore SSL certificates | Setting with warning | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Delete partial file on cancel | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Track deleted files on disk | Removes list entries whose files were deleted or moved | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| HLS stream recognition | HLS support mentioned in the 1.8.0 fixes | Free | https://www.neowin.net/software/ab-download-manager-180/ | likely |
| Resume-unsupported indicator | Main page flags items that cannot resume (Android, v1.9.0) and warns before stopping them | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |

### Network

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Proxy | None, system, manual (type, address, port, auth), PAC URL, bypass list with wildcards | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| DNS | System DNS or built-in DNS-over-HTTPS (v1.10.2) | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Default User-Agent | Setting; default UA when none given | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Per-host settings | Rules by hostname (wildcards) auto-apply thread count, speed limit, credentials, UA to matching downloads | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |

### Queues and scheduler

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multiple named queues | Add, remove, reorder items (move up/down), start, stop, empty | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Per-queue max concurrent | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Queue scheduler | Active weekdays, auto start time, auto stop time | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Automatic stop when queue empty | Setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Download without queue | Button on multi-download page | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Sort and remove queue items on Android | Added per changelog (#996) | Free | https://github.com/amir1376/ab-download-manager/blob/master/CHANGELOG.md | confirmed |

### Categories and files

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Categories with file-type rules | Each category has extensions, URL patterns and its own download folder | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Auto-categorise | Uncategorised items are assigned automatically; reset to defaults | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Reorder categories | v1.8.8 | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Default download folder / use category by default | Settings | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Storage root selection (SD card) | Android directory picker can switch storage root (v1.8.7) | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Checksum checker tool | Calculates and compares hashes for selected items; default algorithm setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |

### List and status

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Status filters | All, finished, unfinished; per category | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Search in list | Search box | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Sort by | Sort selector on Android | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Selection tools | Select all, select inside, invert | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Item actions | Open, open with, open folder, share, resume, pause, restart, copy link, properties, move to queue/category | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Parts info | Per-part state: connecting, receiving, disconnected | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Friendly error messages | Each HTTP/IO error has an explanation and a suggested fix (401, 403, 404, 407, 429, 5xx, ETag mismatch, size changed, HTML instead of file, no disk space, write error, timeout, DNS, reset, TLS) | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Average vs exact speed | Display setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Size and speed units | Display settings | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Relative date/time | Display setting | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |

### Notifications and background

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Foreground service only when needed | Runs for active downloads, active or scheduled queues; tells user why it is running | Free | https://github.com/amir1376/ab-download-manager/blob/master/CHANGELOG.md | confirmed |
| Completion notifications (optional) | Android, v1.9.2 | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Custom notification sounds | General, error and success sounds (v1.9.1); respects mute | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Keep device awake while downloading | v1.9.2 | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Start on boot | Boot receiver in manifest | Free | https://github.com/amir1376/ab-download-manager/blob/master/android/app/src/main/AndroidManifest.xml | confirmed |
| Launcher badge disabled | Notification dots turned off deliberately | Free | https://github.com/amir1376/ab-download-manager/blob/master/CHANGELOG.md | confirmed |

### Onboarding and permissions

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Permission setup wizard | Explains storage, all-files access, notifications, battery optimisation, camera, each with reason | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| In-app updater | Check, release notes, install (REQUEST_INSTALL_PACKAGES) | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |

### Appearance

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Themes | Dark, light, black, Twilight; separate default dark and light themes when following system | Free | https://github.com/amir1376/ab-download-manager/releases | confirmed |
| Font and UI scale | Settings | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |
| Language | Crowdin-translated | Free | https://github.com/amir1376/ab-download-manager | confirmed |
| Show icon labels | Toolbar labels toggle | Free | https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties | confirmed |

### Integration (mostly desktop)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| HTTP API with API key | Local server port and key; REST-API.yml in repo | Free | https://github.com/amir1376/ab-download-manager | confirmed |
| Browser extensions | Firefox/Chrome extensions talk to the desktop app; Android applicability not confirmed | Free | https://github.com/amir1376/ab-download-manager | unverified |
| Torrent support | Not present | Unknown | (no source found) | unverified |

---

# 8. Aria2App (plus Aria2Android)

**Developer:** devgianlu (Gianluca Altomani). **License:** GPL-3.0. **Status:** maintained slowly (last Play update 13 Jul 2025, "updated libraries"). **Pricing:** free. Aria2App is a front-end for aria2 over JSON-RPC and since a later update embeds an in-app aria2 so it works standalone; Aria2Android (separate app) runs an aria2 server on the device and is flagged with Crashlytics/Firebase by IzzyOnDroid.


### Protocols and adding

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| HTTP(S), FTP, SFTP, BitTorrent, Metalink | Everything aria2 supports | Free | https://play.google.com/store/apps/details?id=com.gianlu.aria2app | confirmed |
| Intent handlers | http, https, ftp, sftp, magnet schemes and share target | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/AndroidManifest.xml | confirmed |
| Add URI / torrent / Metalink | Three add flows; URIs can be mirrors for one file | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Batch add | Queue many torrents, Metalinks or a URI list file in one go | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Pause download when added | Option | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Queue position on add | Leave empty to append | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Add best trackers | Auto-append tracker list (XIU2 collection) to new torrents | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Built-in torrent search | Multi-engine search; get torrent or magnet; seeders/leeches shown | Free | https://play.google.com/store/apps/details?id=com.gianlu.aria2app | confirmed |
| WebView capture | Browse a site inside the app and grab non-permanent links; desktop mode; clear cookies; home-screen shortcut to WebView; skip dialog on share | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Profiles and connectivity

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multiple server profiles | Manage several aria2 servers; long-press to edit | Free | https://play.google.com/store/apps/details?id=com.gianlu.aria2app | confirmed |
| Connection methods | HTTP or WebSocket, TLS, custom certificate, hostname verifier, token or user/password auth | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Connectivity conditions | A profile can switch endpoint by network type (Wi-Fi, mobile, Ethernet, Bluetooth) or by Wi-Fi SSID list | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Test connection | Button in profile editor | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Import / export profiles | Single file | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| In-app downloader | Bundled aria2 so no external server is needed | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Control and info

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Pause, resume, stop, remove, restart, move in queue | Per download | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Pause all / resume all / purge results | Global | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Filters and search | By status, by name or GID | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Sort | Status, progress, speeds, length etc. | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Customisable card info | Choose which stats show on a download card | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Detail tabs | Info, files, servers, peers (choking flags, peer ID, health) | Free | https://play.google.com/store/apps/details?id=com.gianlu.aria2app | confirmed |
| File selection | Select/deselect files or whole directories in multi-file downloads | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Global and per-download options | Any aria2 option editable; Quick options favourites; export options | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Real-time network chart | Toggleable speed graph on main screen | Free | https://itsfoss.com/news/aria2app/ | likely |
| UI update rate and network timeout | Settings | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Hide linked metadata | Hides metadata downloads that spawned another download | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Save session | Trigger aria2 session save | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |

### DirectDownload

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Fetch files from server to phone | Pulls finished files from the remote server via web server, FTP, SFTP or Samba | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Max simultaneous / resume at startup / download path | DirectDownload settings | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Use external downloader | Hand the file to the system or another app | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Stream video | Offer to stream a remote file in a player | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Notifications

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Notification service per profile | Live notifications for start, pause, stop, complete, error, BT complete; selectable types | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Start notification service at boot | Setting | Free | https://github.com/devgianlu/Aria2App/blob/master/app/src/main/res/values/strings.xml | confirmed |

### Reported gaps

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Auto-clear finished downloads | Requested by reviewer, absent | Unknown | https://play.google.com/store/apps/details?id=com.gianlu.aria2app | confirmed |
| Power-user complexity | Reviewers call it unsuitable for ordinary users | Unknown | https://www.androidauthority.com/best-android-download-managers-1019918/ | likely |

---

# 9. Download Accelerator Plus (DAP) for Android

**Developer:** rubycell (support address on APKMirror; one list names a different publisher). **License:** proprietary. **Status:** abandoned (last build 20211021, Oct 2021). **Pricing:** free with ads; premium subscription. **SDKs:** AdMob, Google Analytics, Crashlytics, Firebase.


### Features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-thread split download | File splitting, multi-threading and buffer-size optimisation; third-party claim of up to 600% | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Auto-detect links on copy or open | Clipboard and intent capture | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Works with stock browser, Chrome, Firefox | Link hand-off | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Add from TXT file | Import a list of links | Free | https://malavida.com/en/soft/download-accelerator-plus/android | likely |
| Add from QR code | Scan to download | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Pause / resume and auto-resume on network error | Thread-level error handling | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Refresh dead links | Update an expired URL to resume | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Speed limits (quotas) | Max speed setting | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Simultaneous or queued | Queue for later | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Direct to SD card | Not on Android 4.4; default media location on SD | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Extra file extensions | User-defined types to catch | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Media scan | Makes files visible to players | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Proxy server | Connection through proxy | Free | https://malavida.com/en/soft/download-accelerator-plus/android | likely |
| Data-usage optimisation options | Advanced settings | Free | https://malavida.com/en/soft/download-accelerator-plus/android | likely |
| Built-in browser | Tabs, history, bookmarks; catches music/video links; restore tab | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Sort and group | Sort by name, size, type, order; group by type | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Tablet multi-pane UI | Landscape two-pane layout | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Context menu, material design | UI | Free | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Link integrity check | One list says broken links are detected and recovered | Unknown | https://drfone.wondershare.com/android-manage/app-fast-downloader.html | unverified |
| Scheduled downloads | Premium | Paid | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Private mode | Premium: passcode, hidden files, file encryption | Paid | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Theme customisation | Premium | Paid | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |
| Ad removal | Premium | Paid | https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | confirmed |

---

# 10. DVGet, "Download Manager for Android" and similar clones

**DVGet:** by DimonVideo (the ADM author's earlier app), v5.1.1, last updated 29 Apr 2016, proprietary, free. **Download Manager for Android:** Renkmobil Bilisim (com.tt.android.dm.view), v5.10, free with IAP (about 2.99 USD items). **Download Manager (Magdalm):** free with IAP from 1 USD. **"Fast Download Manager", "IDM: Download Manager", "Download Manager Pro/Accelerator":** generic Play clones; no first-party source could be read, so their rows are low confidence.


### DVGet

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-stream download | Several connections per file | Free | https://pdalife.com/dvget-menedzher-zakachek-android-a20585.html | likely |
| Parallel files | Several files at once | Free | https://pdalife.com/dvget-menedzher-zakachek-android-a20585.html | likely |
| Add torrents from browser | Torrent hand-off | Free | https://pdalife.com/dvget-menedzher-zakachek-android-a20585.html | likely |
| Auto start/stop of downloads | Automatic control (resume on reconnect) | Free | https://pdalife.com/dvget-menedzher-zakachek-android-a20585.html | likely |
| Home-screen widget | Widget included | Free | https://pdalife.com/dvget-menedzher-zakachek-android-a20585.html | likely |
| Status-bar icon | Persistent notification icon | Free | https://pdalife.com/dvget-menedzher-zakachek-android-a20585.html | likely |

### Download Manager for Android (Renkmobil)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Built-in browser | Start downloads in a few taps; reviewed as slow | Free | https://www.androidauthority.com/best-android-download-managers-1019918/ | likely |
| Built-in file manager | Full directory access from a left drawer | Free | https://download-manager-for-android.fileplanet.com/apk | likely |
| Built-in media player and image preview | Plays audio/video in-app | Free | https://download-manager-for-android.fileplanet.com/apk | likely |
| Pause/resume large downloads | Standard | Free | https://download-manager-for-android.fileplanet.com/apk | likely |
| Social-media video download | Claims Facebook etc. | Free | https://www.androidauthority.com/best-android-download-managers-1019918/ | likely |
| Speed boost | Multi-connection claim | Free | https://www.androidauthority.com/best-android-download-managers-1019918/ | likely |

### Magdalm Download Manager

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Paste link into browser to download | Single-tab browser; no torrent, no scheduling per reviewer | Free | https://www.guidingtech.com/best-download-managers-for-android/ | likely |

### Other clones (unverified)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| IDM: Download Manager - scheduling, browser integration, custom notifications | Claims from one list only | Unknown | https://en.androidguias.com/download-manager-for-android-that-you-should-download/ | unverified |
| Download Manager Pro - share integration, 2 GB+ files, parallel parts, media downloader | Old list | Unknown | https://www.phonearena.com/news/5-download-accelerator-and-manager-apps-for-Android_id89433 | unverified |
| Download Manager Accelerator - schedules, Wi-Fi only | Old list | Unknown | https://www.phonearena.com/news/5-download-accelerator-and-manager-apps-for-Android_id89433 | unverified |
| Fast Download Manager | No readable source located | Unknown | (no source found) | unverified |

---

# 11. Built-in download managers: Chrome, Samsung Internet, Xiaomi, Android system

Pre-installed, free, no extra ads. They define the baseline users compare against: single connection, weak resume, little queue control.


### Chrome for Android

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download later dialog | Flag-gated prompt offering: now, when on Wi-Fi, or at a chosen date and time | Free | https://www.androidpolice.com/2020/07/20/google-is-bringing-scheduled-downloads-to-chrome-for-android/ | confirmed |
| Show download-later on Wi-Fi | Second flag extends the prompt beyond cellular | Free | https://www.androidpolice.com/2020/07/20/google-is-bringing-scheduled-downloads-to-chrome-for-android/ | confirmed |
| Ask where to save | Location prompt per download | Free | https://www.androidpolice.com/2020/07/20/google-is-bringing-scheduled-downloads-to-chrome-for-android/ | confirmed |
| Parallel downloading flag | Experimental multi-connection flag; current state not verified | Free | https://www.androidpolice.com/2020/07/20/google-is-bringing-scheduled-downloads-to-chrome-for-android/ | unverified |

### Samsung Internet

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Rename prompt | Asks for a file name at download start | Free | https://www.androidpolice.com/2018/01/10/samsung-internet-beta-v6-4-offers-enhanced-download-management-apk-download/ | likely |
| Download confirmation popup toggle | Setting to turn the confirm dialog on/off | Free | https://developer.samsung.com/internet/release-note.html | confirmed |
| Progress notification with pause | Pause from notification for large files | Free | https://www.androidpolice.com/2018/01/10/samsung-internet-beta-v6-4-offers-enhanced-download-management-apk-download/ | likely |
| Completion snackbar | "Open" prompt at the bottom of the screen | Free | https://www.androidpolice.com/2018/01/10/samsung-internet-beta-v6-4-offers-enhanced-download-management-apk-download/ | likely |
| Download history page | By date, delete entries, reached from notification | Free | https://www.androidpolice.com/2018/01/10/samsung-internet-beta-v6-4-offers-enhanced-download-management-apk-download/ | likely |
| Save all images | Bulk image save with pause/resume | Free | https://developer.samsung.com/internet/release-note.html | confirmed |
| Video Assistant | Floating video controls with gestures (playback helper, not a downloader) | Free | https://developer.samsung.com/internet/release-note.html | confirmed |
| Ghost download notifications | Bug fixed in release notes; shows notification state is a common failure point | Free | https://developer.samsung.com/internet/release-note.html | confirmed |

### Xiaomi / HyperOS Downloads

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Features | Could not be verified from any readable source in this pass | Unknown | (no source found) | unverified |

### Android system DownloadManager (baseline)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Single connection, limited resume and queue control | Described as the baseline all third-party managers improve on | Free | https://geekchamp.com/?p=250596 | likely |

---

# 12. Browsers with strong download managers: UC Browser, Kiwi, Via, Opera

**UC Browser:** UCWeb/Alibaba, proprietary, ads; banned in India since June 2020; long record of privacy findings. **Kiwi:** open source Chromium fork, archived January 2025. **Opera/Opera Mini:** proprietary, free. **Via:** not verified.


### UC Browser

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Fast download (multi-part) | Splits files and downloads parts simultaneously | Free | https://en.wikipedia.org/wiki/UC_Browser | confirmed |
| Simultaneous downloads, pause, resume | Standard set | Free | https://en.wikipedia.org/wiki/UC_Browser | confirmed |
| Background download after app close | Continues with the browser closed | Free | https://en.wikipedia.org/wiki/UC_Browser | confirmed |
| Auto-resume interrupted | Handles intermittent connections | Free | https://en.wikipedia.org/wiki/UC_Browser | confirmed |
| Fix mislabeled files | Handles wrongly typed files | Free | https://en.wikipedia.org/wiki/UC_Browser | confirmed |
| Sort by type into folders | File-type folders | Free | https://en.wikipedia.org/wiki/UC_Browser | confirmed |
| Cloud acceleration / data compression | Proxying through UCWeb servers | Free | https://www.codegenes.net/blog/uc-browser-download/ | likely |
| Video download (UC Turbo) | Enhanced video download in lighter variant | Free | https://www.codegenes.net/blog/uc-browser-download/ | unverified |
| Built-in cloud storage | Listed without detail | Free | https://www.codegenes.net/blog/uc-browser-download/ | unverified |

### Kiwi Browser

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| External download manager setting | Routes downloads to a third-party app such as ADM | Free | https://www.xda-developers.com/kiwi-browser-text-reflow-translator-external-download/ | confirmed |
| Chrome extensions on Android | Allowed desktop download extensions; project archived Jan 2025 | Free | https://www.neowin.net/news/kiwi-browser-takes-final-breath-but-at-least-some-of-it-will-live-on-in-microsoft-edge/ | confirmed |

### Opera Mini / Opera

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Concurrent download cap | 1 to 5 on mobile data, or unlimited | Free | https://www.fonearena.com/blog/166853/opera-mini-13-for-android-brings-improved-download-manager-search-categories-and-more.html | likely |
| Large-file alert | Notification for files over 15 MB | Free | https://www.fonearena.com/blog/166853/opera-mini-13-for-android-brings-improved-download-manager-search-categories-and-more.html | likely |
| Wait for Wi-Fi | For files over 15 MB choose download now or wait; resumes automatically on Wi-Fi | Free | https://blogs.opera.com/mobile/?p=227 | confirmed |
| Save location | Default folder or ask each time | Free | https://www.fonearena.com/blog/166853/opera-mini-13-for-android-brings-improved-download-manager-search-categories-and-more.html | likely |

### Via

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download features | Not verified in this pass | Unknown | (no source found) | unverified |

---

# 13. Seal

**Developer:** JunkFood02. **License:** GPL-3.0 (name is reserved). **Status:** active but slow (F-Droid 1.13.1 added 6 Jan 2026 after 1.13.0 in Aug 2024; 701 open issues). **Pricing:** free; sponsorship. **Ads/trackers:** none; F-Droid anti-feature note for GitHub API use to update yt-dlp. A yt-dlp GUI, Material 3, Android 5+.


### Capture

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Share target | Reads a video link from shared content | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| VIEW handler for http/https | "Download videos from the URL" | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/AndroidManifest.xml | confirmed |
| Paste from clipboard button | Matches a URL in the clipboard | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Quick download vs configure before download | Either start immediately with presets or open a per-download sheet | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Saved links | Keep links for later | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Formats

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Save as audio | Extract audio instead of video | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Format selection page | Lists all formats with resolution and size; video-only, audio, suggested | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Video quality limit and preferred format | Best, lowest, capped resolution; legacy MP4/H.264 vs quality AV1/VP9/H.265 presets | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Audio format and bitrate | Preferred format, convert to format, quality cap | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Format sorting (-S) | Custom yt-dlp sort string | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Merge multiple audio streams | Into a single file | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Remux to MKV | Container option | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Clip video | Start/end cut in format page (experimental, via FFmpeg) | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Split video by chapters | One file per chapter | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Subtitles and metadata

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download subtitles | Languages list, auto captions, auto-translated subtitles | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Embed subtitles / keep subtitle files / convert subtitle format | Soft-subs remux to MKV | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Embed metadata and thumbnail | For audio via mutagen; crop artwork to square | Free | https://github.com/JunkFood02/Seal | confirmed |
| Save thumbnail as file | Option | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| SponsorBlock | Remove or mark chosen categories | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Playlists and queue

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Playlist download | Range (start/end) or pick items; select all | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Download queue | Task list with states enqueued, fetching, downloading, finished, cancelled, error; restart; resume | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Download archive | Records IDs to avoid duplicates; clear archive | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Engine and network

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Embedded aria2c | Optional external downloader | Free | https://github.com/JunkFood02/Seal | confirmed |
| Multi-threaded fragments | Concurrent DASH/HLS fragment threads | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Rate limit | Maximum download speed | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Download using cellular | Blocked by default on metered; prompt allow once / always / don't allow | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Proxy | Setting | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Force IPv4 | Setting | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Cookies | Generate cookies by logging in through a WebView per site; Netscape cookies; clear all; User-Agent header option | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| yt-dlp updater | Manual update and auto-update interval (daily, weekly, monthly) | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Custom commands

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Command templates | Create, edit, import/export templates via clipboard or file; shortcuts to compose them | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Running tasks with log | Live log, copy log | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Custom command directory | Separate output folder | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Storage

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Video and audio folders | Separate directories; SD card folder | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Save to subdirectory | Folders by playlist title or website | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Output template presets | File-name template with preview | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Restrict filenames | Compatible characters only | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Private directory | Store in a hidden folder | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Temporary files | Stored internally; clear temp files (kept to resume cancelled downloads) | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### History and privacy

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download history | Filter audio/video, search, multi-select delete with or without file | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Backup | Export/import history, templates, full backup to file or clipboard | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Incognito | Disable history | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Disable preview | No thumbnails during download | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

### UI and system

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Dynamic colour, dark, high-contrast dark | Material You theming | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Display language picker | In-app | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Notification with progress, tap to open | Notification permission prompt | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Battery optimisation prompt | Asks for unrestricted battery | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| App auto-update | Stable or preview channel | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Troubleshooting page | Common errors and issue tracker links; copy error report | Free | https://github.com/JunkFood02/Seal/blob/main/app/src/main/res/values/strings.xml | confirmed |

---

# 14. YTDLnis

**Developer:** Denis Cerri. **License:** GPL-3.0 (name reserved). **Status:** very active (commits Nov 2026). **Pricing:** free. **Ads/trackers:** none. yt-dlp front-end with the deepest feature set of the media group; Android 7+.


### Capture and integration

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Share-sheet bottom card | Download card appears over the sharing app without opening YTDLnis | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| Quick download | Skip the card and start at once; optional "download immediately" share entry | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Terminal in share menu | Optional share target that opens the terminal | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Display over apps | Keep the download card on top | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Clipboard check on home screen | Detects a copied URL and offers it ("Link you copied") | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Tasker / intent API | Intents with TYPE (audio, video, command) and BACKGROUND flag for silent starts | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| Launcher app shortcuts | Static shortcuts declared in manifest | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/AndroidManifest.xml | confirmed |
| Text-file import | A text file of links, playlists or search terms, one per line | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| In-app search | Search engine choice, suggestions, stacked multi-search, history | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Home recommendations | Optional recommended/trending feed; YouTube watch-later, liked, history feeds with cookies | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Download card

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Audio / video / command tabs | Remember or set preferred type | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Format picker | Format ID, codec, bitrate, sample rate, size; filter; smallest per resolution; update formats | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Preferred codec, container, format ID, size, language | Preferences plus format importance ordering | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Multiple audio tracks in video | Pick several audio formats | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| Also download as audio | Second output from one item | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Remove audio | Video without audio | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Cut | By timestamps or chapters, unlimited cuts, merge cuts, force keyframes | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Crop | Aspect ratio, dimensions, offsets | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Split by chapters | One file per chapter | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Edit metadata | Title, author, album, track, disc, year, genre and many more tags; autofill | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Lyrics | Fetch from lrclib.net, embed, save .lrc, synced or plain, offset | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Extra commands per item | Append yt-dlp flags | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Recode / compatible video | Recode to a format other apps accept | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Burn subtitles | Hard-sub via FFmpeg preset | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Save for later | Park an item in Saved | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Schedule | Pick date/time for this item | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Processing

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Embed subtitles, save subtitles, auto subs, subtitle format/languages | Full subtitle set; delete subs after embedding | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Embed thumbnail / crop thumbnail / thumbnail format | Cover art | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Embed metadata; all artists in album-artist; playlist name as album | Tagging options | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Add chapters; SponsorBlock remove or mark as chapters; custom API URL | Segment handling | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Save description / info JSON control | Write description file; disable info-json | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Set mtime from server | Last-Modified as file time | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Queue and scheduling

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download queue screen | Running, queued, scheduled, cancelled, errored, saved tabs with counts | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Reorder queue | Drag; move to top/bottom | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Pause / resume, pause all / resume all | Controls | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Concurrent downloads | Setting | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Download on schedule | Daily window with start and end | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| AlarmManager fallback | Use exact alarms instead of WorkManager when the device restricts it | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Download delay | Random min/max seconds between downloads | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Prevent duplicate downloads | By URL and type, full configuration, or yt-dlp archive | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Retry all / download anyway for failed fetches | Recovery | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Live streams | Live from start, wait for video, retry interval | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Observe sources

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Watch playlists/channels | Periodic check (every N hours/days/weeks/months, start/end, occurrences) and auto-download with saved config | Free | https://ytdlnis.org/ | confirmed |
| Future uploads only / skip backlog | Ignore existing items | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Sync with source | Delete local items missing from the source | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Retry missing downloads | Re-fetch items absent from history | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Engine and network

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| aria2c downloader | Optional | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Concurrent fragments | DASH/HLS parallel fragments | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Limit rate | Bytes per second | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Retries, fragment retries, socket timeout, buffer size | Tuning | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Metered-network rule | Wait for unmetered unless allowed | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Proxy | HTTP/HTTPS/SOCKS | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Force IPv4; skip certificate validation | Network flags | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Cookies | WebView login per site, cookie list, desktop mode | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| PO token and player-client settings | YouTube anti-bot workarounds; local POT provider server | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Keep fragments; no .part files | File-handling flags | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Terminal, templates, packages

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Built-in terminal | Multiple sessions, colour highlighting, wrap, text size | Free | https://ytdlnis.org/ | confirmed |
| Command templates and shortcuts | Create, import/export, use for data fetching, preferred template | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Packages | Swap Python, FFmpeg, Node/Deno, aria2c versions without app update | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| yt-dlp source | Stable, nightly, master or a custom fork; update while downloading | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Storage

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Audio, video, command folders; recent folders | Destinations | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Access all directories | All-files permission option | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Cache downloads first | Download to internal cache then move; custom cache folder | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Filename templates | Saved templates, preview, restrict and trim filenames | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Save to subdirectory by metadata | Folder per tag | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Storage check | Warns when free space is insufficient | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Temporary-files manager | Sizes per class (unfinished, info-json, yt-dlp cache, configs, APKs) with clear buttons | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### History and logs

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| History | Sort, filter by site/type/status, remove deleted, remove duplicates, redownload | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Swipe gestures | Swipe left redownload, right delete; long-press redownload opens card | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| Per-download logs | Optional log file per download; copy log | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Incognito | No history or logs | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| Backup and restore | Settings, history, queue, cookies, templates, sources; select categories; automatic backup | Free | https://ytdlnis.org/ | confirmed |

### Notifications and system

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Notification channels | Progress, command, finished, errored; open or share file from completion notification | Free | https://github.com/deniscerri/ytdlnis | confirmed |
| Install downloaded APK | Offer to install a downloaded file; installer choice | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Background update checks | Daily check for app, yt-dlp, packages; beta channel | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Onboarding wizard | Permissions (storage, notifications, battery, alarms), restore, update policy | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Terminate app | Stops all downloads and force-closes | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

### Appearance

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Theme, accent, high contrast, pure black | Material You plus blue, red, green, purple, yellow, orange, monochrome accents | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| App icon choice | Alternate icons | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| List or grid layout; hide thumbnails; nav-bar label visibility; preferred home screen | Layout options | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |
| Quick action button | Configurable action | Free | https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml | confirmed |

---

# 15. NewPipe

**Developer:** Team NewPipe. **License:** GPL-3.0-or-later. **Status:** active. **Pricing:** free. **Ads/trackers:** none, no Google services. Streaming front-end (YouTube, PeerTube, SoundCloud, Bandcamp, media.ccc.de) with a built-in downloader descended from GigaGet.


### Download features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download video, audio, subtitles | Three stream types in one dialog; remembers last type | Free | https://github.com/TeamNewPipe/NewPipe | confirmed |
| Threads per download | Thread slider in the download dialog; falls back to 1 when server refuses | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Share / open-with capture | SEND and VIEW handlers for supported sites | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/AndroidManifest.xml | confirmed |
| Separate video and audio folders | Settings | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Ask where to download | Prompt per download | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| System folder picker (SAF) | Needed for SD card; mandatory from Android 10 | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Maximum retries | Setting | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Interrupt on metered networks | Pauses when switching to mobile data | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Limit download queue | One download at a time | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Start / pause all downloads | Menu actions | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Overwrite handling | Detects existing file, in-progress or pending item with the same name | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Checksum | MD5/SHA-1 hash of finished file with its own notification channel | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Clear download history / delete downloaded files | Two-level cleanup | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Post-processing | Muxes separate video and audio streams ("cannot recover" and no-space errors exposed) | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | likely |
| Unsupported streams hidden | Dialog hides formats the downloader cannot handle | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |

### Related

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Hold to enqueue | Long-press gesture adds to play queue | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/res/values/strings.xml | confirmed |
| Popup and background players | Display-over-apps permission | Free | https://github.com/TeamNewPipe/NewPipe | confirmed |
| Android TV entry | Leanback launcher | Free | https://github.com/TeamNewPipe/NewPipe/blob/dev/app/src/main/AndroidManifest.xml | confirmed |
| Breakage after site changes | Extraction breaks until an update ships | Free | https://www.itechguides.com/5-best-free-video-downloader-apps-for-android-devices-in-2026/ | likely |

---

# 16. LibreTube (downloads)

**Developer:** libre-tube team. **License:** GPL-3.0-or-later. **Status:** active. **Pricing:** free, no ads or tracking. Piped-based YouTube client.


### Download features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Download video with quality choice | Pick maximum video and audio quality and subtitle language | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Download playlist | Enqueues all items with a notification | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Max concurrent downloads | Limit with user message when reached | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Pause / resume downloads | "Resume Downloads" action; paused state | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Download service notification | Progress and completion | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| External download provider | Setting: package name of another app to receive downloads | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Play from download folder prompt | Offers the offline copy when available | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Already-downloaded check | Duplicate warning | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| Backup and restore | App backup; import/export subscriptions and playlists | Free | https://github.com/libre-tube/LibreTube/blob/master/app/src/main/res/values/strings.xml | confirmed |
| SponsorBlock, DeArrow, RYD | Playback add-ons | Free | https://github.com/libre-tube/LibreTube | confirmed |

---

# 17. Snaptube

**Developer:** Mobiuspace (from general knowledge, not verified in this pass). **License:** proprietary. **Status:** active, distributed outside Google Play. **Pricing:** free; ad-supported (modded "ad-free" builds circulate). No first-party feature list could be read apart from a help-centre article; most rows come from promotional articles.


### Features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-site download | 50+ platforms including YouTube, Facebook, Instagram, X, TikTok, Dailymotion, Vimeo, SoundCloud, WhatsApp Status | Free | https://geekvibesnation.com/why-snaptube-is-the-only-video-downloader-you-need-in-2026/ | likely |
| Resolution choice | 144p to 4K | Free | https://snaptubeapp.zendesk.com/hc/en-us/articles/14350015078556-Enhancing-User-Experience-with-SnapTube-App | confirmed |
| MP3 extraction | Audio from any video | Free | https://snaptubeapp.zendesk.com/hc/en-us/articles/14350015078556-Enhancing-User-Experience-with-SnapTube-App | confirmed |
| Batch download | Queue several videos | Free | https://snaptubeapp.zendesk.com/hc/en-us/articles/14350015078556-Enhancing-User-Experience-with-SnapTube-App | confirmed |
| Built-in search | Search across platforms | Free | https://snaptubeapp.zendesk.com/hc/en-us/articles/14350015078556-Enhancing-User-Experience-with-SnapTube-App | confirmed |
| Download manager | Pause, resume, cancel | Free | https://snaptubeapp.zendesk.com/hc/en-us/articles/14350015078556-Enhancing-User-Experience-with-SnapTube-App | confirmed |
| Resume after drop | Continues interrupted downloads | Free | https://geekvibesnation.com/why-snaptube-is-the-only-video-downloader-you-need-in-2026/ | likely |
| Dark mode | Setting | Free | https://snaptubeapp.zendesk.com/hc/en-us/articles/14350015078556-Enhancing-User-Experience-with-SnapTube-App | confirmed |
| No account needed | Start without sign-up | Free | https://geekvibesnation.com/why-snaptube-is-the-only-video-downloader-you-need-in-2026/ | likely |
| Content categories | Browsable catalogue | Free | https://geekvibesnation.com/why-snaptube-is-the-only-video-downloader-you-need-in-2026/ | likely |
| Floating player, vault, status saver | Not confirmed by any source read | Unknown | (no source found) | unverified |
| Privacy and stability concerns | Error pop-ups, sideload risk, removed from Play | Free | https://videoconverter.wondershare.com/video-converters/snaptube-alternatives.html | likely |

---

# 18. VidMate

**Developer:** Alibaba-linked according to press coverage of the 2019 findings; current ownership not verified. **License:** proprietary. **Status:** active outside Play (v6.1.9 cited). **Pricing:** free, ad-supported. **Security history:** Upstream Secure-D (2019) documented hidden ads, fake clicks, silent subscription attempts and IMEI/IMSI collection.


### Features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-site download | YouTube, Facebook, Instagram, Dailymotion, Vimeo, regional short-video apps | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Resolutions 144p to 4K/HDR | Quality picker | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Formats MP4, 3GP, MP3 | Output types | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Batch download | Multiple files | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Background download, pause/resume | Standard | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Built-in browser | Search and stream | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Built-in player | Preview and offline playback | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Live TV | 1000+ channels claimed | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Playlist download and preview before download | From comparison article | Free | https://videoconverter.wondershare.com/video-converters/snaptube-alternatives.html | likely |
| Dark mode | Added 2025 | Free | https://www.codegenes.net/blog/vidmate-download/ | likely |
| Wi-Fi-only toggle, push notifications, in-app marketplace | Mentioned in a TubeMate comparison | Free | https://sourceforge.net/app/tubemate/ | likely |
| Hidden ad fraud | Background ads and simulated clicks via third-party SDK | Free | https://www.upstreamsystems.com/secure-d-uncovers-vidmate-android-app-hides-background-activity-generating-fake-clicks-installing-other-suspicious-apps-without-users-consent/ | confirmed |
| Silent subscription attempts | Simulated sign-ups to paid services | Free | https://www.upstreamsystems.com/secure-d-uncovers-vidmate-android-app-hides-background-activity-generating-fake-clicks-installing-other-suspicious-apps-without-users-consent/ | confirmed |
| Identifier exfiltration | IMEI, IMSI, IP sent without consent | Free | https://www.upstreamsystems.com/secure-d-uncovers-vidmate-android-app-hides-background-activity-generating-fake-clicks-installing-other-suspicious-apps-without-users-consent/ | confirmed |
| Data and battery drain | Over 3 GB per month measured in lab | Free | https://www.upstreamsystems.com/secure-d-uncovers-vidmate-android-app-hides-background-activity-generating-fake-clicks-installing-other-suspicious-apps-without-users-consent/ | confirmed |

---

# 19. Videoder

**Developer:** package com.rahul.videoderbeta; developer name not verified in this pass. **License:** proprietary. **Status:** unclear; a 2026 guide treats 14.4.3 as latest stable but upkeep is doubtful. **Pricing:** free with full-screen video ads; a premium ad-free version is reported.


### Features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| 1000+ sites | YouTube, Facebook, Instagram, X, Vimeo, Dailymotion, TikTok | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Resolutions to 4K | Quality picker | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Formats MP4, 3GP, FLV, AVI, MOV; MP3 extraction | Outputs | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Batch download | Playlists, channels, multiple files | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Quick Load | Multi-connection acceleration with thread count setting | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Pause, resume, cancel | Including after disconnect | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Default quality | Setting | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Save location incl. SD card | Setting | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Dark mode | Native | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Built-in browser with floating download button | Button at bottom right | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| In-app preview | Before download | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Share integration | From YouTube, Instagram etc. | Free | https://www.codegenes.net/blog/videoder-download/ | likely |
| Ad-free / faster batch in premium | Paid | Paid | https://www.opensourcefeed.org/insights/best-video-downloaders-without-ads | likely |
| Large 4K files fail on unstable links | Reported weakness | Free | https://www.codegenes.net/blog/videoder-download/ | likely |

---

# 20. TubeMate

**Developer:** Devian Studio (from general knowledge, not verified in this pass). **License:** proprietary. **Status:** active outside Play. **Pricing:** free with ads.


### Features

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Multi-connection fast download | Parallel chunks | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Resolution list | From 240p to 1080p and above depending on video | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Container and audio format choice | WEBM/MP4; OGG, M4A/AAC, MP3 (MP3 needs a separate converter app) | Free | https://sourceforge.net/app/tubemate/ | likely |
| Background and simultaneous downloads | Several at once | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Resume | Resumable downloads | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Pause all / resume all | One tap | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Wi-Fi-only mode | Setting | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Playlist download | As video or audio; captions/subtitles | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Playlist manager | Local playlists, drag-and-drop | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Built-in player | Music and video; shuffle, repeat | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Search | Local and YouTube, voice search, history | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Proxy (experimental) | Setting | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| URL editor | Edit the page URL | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Scroll button toggle | UI option | Free | https://www.techspot.com/downloads/5649-tubemate.html | likely |
| Save to SD card | Storage location | Free | https://videoconverter.wondershare.com/video-converters/snaptube-alternatives.html | likely |
| Floating download button | Lower-right button | Free | https://sourceforge.net/app/tubemate/ | likely |

---

# 21. Other apps found during discovery

Found through AlternativeTo, IzzyOnDroid/F-Droid lists and 2026 round-ups. Only briefly examined.


### Ghost Downloader 3 (GPL-3.0, Android 11+ arm64, active)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Protocols | HTTP, BitTorrent/magnet, FTP, M3U8, MPEG-DASH, eD2k | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| Smart chunking without merge | Segments written in place; automatic bandwidth detection | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| Browser TLS fingerprint | Imitates real-browser TLS to pass anti-bot checks | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| Change URL/headers/proxy mid-download | Without losing progress | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| aria2-compatible RPC | Third-party front-ends can connect | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| Video site support | YouTube and Bilibili with clip selection, quality, subtitles, playlists | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| Mirror acceleration | GitHub and HuggingFace | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |
| Feature Packs | Plugin ecosystem | Free | https://github.com/xiaoyouchr/ghost-downloader-3 | confirmed |

### FluxDown (AGPL-3.0 per AlternativeTo; Android availability unconfirmed)

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| Adaptive segmentation | 512 KB probe, segment count from size, bandwidth and cores; idle workers steal from slowest segment | Free | https://dev.to/zhiwei_ma_0fc08a668c1eb51/fluxdown-a-free-download-manager-built-with-rust-flutter-3ace | likely |
| HLS with AES-128 and DASH quality selection | Streaming protocols | Free | https://dev.to/zhiwei_ma_0fc08a668c1eb51/fluxdown-a-free-download-manager-built-with-rust-flutter-3ace | likely |
| Token-bucket speed limit | 50 ms refill | Free | https://dev.to/zhiwei_ma_0fc08a668c1eb51/fluxdown-a-free-download-manager-built-with-rust-flutter-3ace | likely |

### Others noted

| Feature | Detailed description | Free/Paid | Source URL | Confidence |
|---|---|---|---|---|
| uGet for Android | aria2 remote/front-end; marked discontinued | Free | https://alternativeto.net/software/advanced-download-manager | likely |
| ReteGet | F-Droid manager with its own TLS 1.3 stack for Android 2.3+ | Free | https://android.izzysoft.de/applists/category/named/network_downloadmanager?lang=en | likely |
| Unchained | Real-Debrid client (debrid-style remote downloading) | Free | https://android.izzysoft.de/applists/category/named/network_downloadmanager?lang=en | unverified |
| LibreTorrent, BiglyBT | Open-source torrent clients often paired with Download Navi | Free | https://geekchamp.com/?p=250596 | likely |
| InsTube | Video downloader with built-in video locker and compression | Free | https://www.opensourcefeed.org/insights/best-video-downloaders-without-ads | unverified |
---

# 22. Cross-app list of unique / standout features

Features that one app in this group has and the rest lack (or do much worse). All are sourced in the tables above.

| App | Standout feature(s) | Why it matters for our build |
|---|---|---|
| FDM | Three traffic presets (fast / moderate / slow); "pause slow downloads so others go first"; torrent and HTTP in one list with no ads | One-tap bandwidth control is simpler than a KB/s field; slow-item demotion is a queue rule nobody else exposes |
| Turbo DM | Multi-network boost (Wi-Fi + cellular + Ethernet for one file); play media while downloading; SHA-256 next to MD5/SHA-1 | Only app here that bonds interfaces |
| Loader Droid | Per-link allowed-network rule; "special page mode" for picking the real media link when a share resolves to a web page; link replacement by mirror; companion interceptor app | Per-item network policy is the cleanest answer to mobile-data fear |
| Download Navi | Battery threshold pause with custom percentage; charging-only rule; three notification toggles plus LED colour; pre-allocate space; auto-uncompress of 15 formats; date-added filter; browser can be hidden from launcher, menu and link handling separately | Best catalogue of small settings in a FOSS manager |
| GigaGet | Video detector inside a minimal browser; list/grid switch | Ancestor of NewPipe's downloader |
| Gopeed | Text-selection (PROCESS_TEXT) capture; "listen for URL update" to refresh expired links; JavaScript extension store; REST API, webhooks, post-download scripts, MCP endpoint for AI agents; ed2k; tracker subscriptions; GitHub mirrors; storage-mode choice with plain-language trade-off; path placeholders | The most automatable app; only one with an extension marketplace on Android |
| AB Download Manager | Per-host settings; dynamic part creation; wildcard batch dialog; four-way duplicate resolution; per-error explanations with suggested fixes; queue scheduler by weekday; QR scan; DoH; PAC proxy; permission wizard with reasons; long-press Add to last queue; resume-unsupported badge | Best error UX and best queue model in the group |
| Aria2App | Remote aria2 control with multi-server profiles that switch endpoint by SSID or network type; DirectDownload from server to phone over HTTP/FTP/SFTP/Samba; built-in torrent meta-search; Metalink; SFTP; quick options | Only remote-server manager; only Metalink/SFTP support |
| DAP | Add from TXT file and QR; premium private mode with passcode and encryption; tablet two-pane layout | Hidden/encrypted downloads appear nowhere else in this group |
| DVGet | Home-screen widget | The only widget found in this group |
| Chrome | Download-later dialog (now / on Wi-Fi / at date-time) at the moment of download | Good micro-interaction for deferring |
| Samsung Internet | Rename prompt, confirm-popup toggle, save-all-images with pause/resume | Bulk image grab |
| Opera Mini | Large-file threshold (15 MB) with wait-for-Wi-Fi; separate concurrency cap for mobile data | Size-based network rule |
| UC Browser | Continues after browser close; fixes mislabeled files | Reliability reputation, privacy disaster |
| Kiwi / LibreTube | "External download manager" setting (package name) | Shows demand for being the hand-off target |
| Seal | Cellular prompt with allow once / always / never; per-site cookie generation via WebView; download archive; private directory; format-preference presets (compatibility vs quality) | Simple surface over yt-dlp |
| YTDLnis | Observe sources (auto-download new uploads); share card drawn over the source app; Tasker intents with background flag; swap-able runtime packages; built-in terminal; cut, crop, burn subtitles, lyrics, metadata editor; download delay; AlarmManager fallback for OEM-restricted devices; temp-file manager; selective automatic backup; onboarding wizard | Deepest media feature set; several ideas transfer to a general manager |
| NewPipe | SAF-first storage with ask-each-time; interrupt on metered; stream muxing; hash notification channel | Clean storage model |
| VidMate / Snaptube / Videoder / TubeMate | Catalogue browsing, live TV, floating download button over in-app browser, quality sheet before download | UX reach, but trust problems |
| Ghost Downloader 3 | Browser-like TLS fingerprint; change URL/headers/proxy mid-download; aria2-compatible RPC | Anti-bot evasion is new in the category |

**Features that NO app in this group was found to have** (candidate differentiators; absence is based on the sources read, not proof): quick-settings tile; modern home-screen widget (only 2016 DVGet has one); Android 14+ user-initiated data-transfer jobs; per-app or per-SSID network rules in a standalone manager (only Aria2App profiles); cloud-drive targets; built-in VPN/Tor routing; download hand-off between devices; Wear/Auto surfaces; accessibility statement.

# 23. UX patterns worth copying, and UX failures to avoid

## Patterns worth copying

1. **Explain every permission before asking.** AB DM and YTDLnis both run a first-launch wizard listing storage, notifications, battery exemption (and alarms / camera) with a one-line reason each ([AB strings](https://github.com/amir1376/ab-download-manager/blob/master/shared/resources/src/commonMain/resources/com/abdownloadmanager/resources/locales/en_US.properties), [YTDLnis strings](https://github.com/deniscerri/ytdlnis/blob/main/app/src/main/res/values/strings.xml)).
2. **Errors with a cause and a next step.** AB DM maps each failure (401/403/404/407/429/5xx, ETag or size changed, HTML returned instead of a file, disk full, TLS failure) to an explanation and a suggestion (same AB source).
3. **Tell the user up front when resume is impossible.** Download Navi warns in the add dialog; AB DM badges the item and confirms before stopping ([Navi strings](https://github.com/TachibanaGeneralLaboratories/download-navi/blob/master/app/src/main/res/values/strings.xml), [AB releases](https://github.com/amir1376/ab-download-manager/releases)).
4. **Refresh an expired link without losing progress.** Three designs: Gopeed "listen for URL update", AB DM "update from download page", Loader Droid/DAP link replacement.
5. **Duplicate handling as an explicit choice** (number it, overwrite, update link, show existing) rather than a silent rename (AB DM).
6. **Network policy at the right granularity.** Per-item (Loader Droid), size-threshold (Opera Mini), ask once/always/never (Seal), at-download-time deferral (Chrome).
7. **Power rules the user can see.** Battery threshold, charging-only, keep-CPU-awake with a stated battery cost (Download Navi).
8. **Foreground service only while needed, and say why it is running** (AB DM changelog).
9. **Share-sheet card over the source app** so the user never leaves the browser (YTDLnis); quick-download switch for people who want zero dialogs (Seal, YTDLnis).
10. **Storage clarity.** Gopeed states the trade-off between app storage and shared storage; NewPipe offers SAF picker plus ask-every-time; AB DM lets the picker change storage root for SD cards; YTDLnis downloads to cache then moves.
11. **Housekeeping screens.** YTDLnis temp-file manager with sizes; Seal "clear temporary files" with a warning that they enable resume.
12. **Backup/restore of everything** with category selection and automatic backups (YTDLnis); JSON list export (AB DM).
13. **Automation hooks.** Intents with a background flag (YTDLnis), deep-link scheme and PROCESS_TEXT (Gopeed), REST/webhooks/scripts (Gopeed), API key (AB DM).
14. **Traffic presets** (FDM) next to exact limits.
15. **In-app updater with release notes and channel choice**, essential for an APK distributed outside Play (Seal, YTDLnis, AB DM, Gopeed).

## Failures to avoid

| Failure | Evidence | Lesson |
|---|---|---|
| Hidden ad fraud, silent subscriptions, identifier harvesting | VidMate: background ads and fake clicks, IMEI/IMSI exfiltration, 3 GB+/month data use ([Upstream Secure-D](https://www.upstreamsystems.com/secure-d-uncovers-vidmate-android-app-hides-background-activity-generating-fake-clicks-installing-other-suspicious-apps-without-users-consent/)) | No third-party ad SDKs with remote code; publish a tracker-free build |
| Proxying user traffic and insecure module loading | UC Browser: Citizen Lab, C-DAC, Doctor Web findings; India ban ([Wikipedia](https://en.wikipedia.org/wiki/UC_Browser)) | No server-side "acceleration" of user traffic; all code in the signed APK |
| Full-screen ads after each download | Videoder ([guide](https://www.codegenes.net/blog/videoder-download/)); also reported for 1DM free ([GuidingTech](https://www.guidingtech.com/best-download-managers-for-android/)) | Never interrupt the completion moment |
| Ad and analytics SDK sprawl | Loader Droid, DAP, TDM flagged with AdMob/Analytics; FDM with Firebase ([IzzyOnDroid](https://android.izzysoft.de/applists/category/named/network_downloadmanager?lang=en)) | Users who sideload check these lists |
| Background kills by OEM battery managers | Vendor ranking led by Huawei, Xiaomi, OnePlus, Samsung ([dontkillmyapp](https://dontkillmyapp.com/)); scheduled Loader Droid jobs fail unless whitelisted ([GeekChamp](https://geekchamp.com/?p=250596)); YTDLnis ships an AlarmManager fallback | Detect OEM, guide the user, offer exact-alarm fallback, verify after the fact |
| Platform time limits on foreground services | Android 15: dataSync services capped at 6 h per 24 h and cannot start from BOOT_COMPLETED ([Android docs](https://developer.android.com/about/versions/15/behavior-changes-15)); recommended replacement is user-initiated data transfer jobs ([Android docs](https://developer.android.com/develop/background-work/background-tasks/uidt)) | Architecture decision needed before any code: UIDT jobs on 14+, foreground service fallback below |
| Downloads stall, notification lies or vanishes | Brave Android thread ([Brave community](https://community.brave.app/t/download-manager-issues-on-brave-android-downloads-stop-broken-notifications/647261)); Samsung fixed "ghost" download notifications ([release notes](https://developer.samsung.com/internet/release-note.html)); AB DM fixed laggy ongoing notification on One UI | Notification state must be derived from engine state, rate-limited, and tested per OEM |
| Storage / SD-card breakage across Android versions | DAP could not write SD on 4.4; AB DM had an Android 10 storage bug; NewPipe states only SAF works from Android 10; Seal only supports Download/ and Documents/ without all-files access; Gopeed cannot write to Download/Gopeed on some devices | SAF-first design, all-files access optional, test matrix per API level |
| Abandonment | Loader Droid (2019), GigaGet (2015), DAP (2021), Download Navi (2022 release), Kiwi (2025) | Users are actively looking for a maintained replacement |
| Slow or buried built-in browser | FDM ([GuidingTech](https://www.guidingtech.com/best-download-managers-for-android/), Play reviews), Renkmobil ([Android Authority](https://www.androidauthority.com/best-android-download-managers-1019918/)) | If a browser ships, it needs first-class entry points and performance |
| Dense, dated UI | Loader Droid, TDM, ADM described as not beginner-friendly | Progressive disclosure: simple default, advanced on demand |
| Extraction breaks when sites change | NewPipe, Seal, YTDLnis depend on parser updates ([iTechGuides](https://www.itechguides.com/5-best-free-video-downloader-apps-for-android-devices-in-2026/)) | Updatable extractor component separate from the app release (YTDLnis packages model) |
| Sideload-only distribution confusion | Fake/modded APKs for Snaptube, VidMate, Videoder | Signed releases, published hashes, in-app verified updater |

# 24. Top user complaints and most-requested missing features

**Complaints (ranked by how often they recur across the sources read)**

1. Ads, especially full-screen or post-download ads, and bundled trackers (1DM free, Videoder, Snaptube, VidMate, DAP, Loader Droid, TDM).
2. Downloads die in the background or overnight; must whitelist from battery optimisation; schedules silently missed.
3. Resume fails: server does not support ranges, link expired, or app restarted the file; users want to be told in advance and want link refresh.
4. Storage problems: cannot pick SD card, permission loops, files not visible to gallery/media players, Android-version-specific breakage.
5. Notification problems: missing, stuck or inaccurate progress; no resume action.
6. Privacy and security fears with closed-source or sideloaded apps (VidMate, UC, Snaptube clones).
7. Built-in browser quality (slow, single tab, hard to reach).
8. Interfaces too complex for casual users (Aria2App, Loader Droid, ADM, YTDLnis, Seal settings) and, conversely, too little detail in simplified UIs (FDM's new UI hides size and remaining amount).
9. Media sites break after site changes; no YouTube in Play-distributed managers.
10. Abandoned apps and no updates for new Android versions.

**Most-requested missing features**

- Per-file scheduling, not only whole-app scheduling ([GuidingTech on ADM](https://www.guidingtech.com/best-download-managers-for-android/)).
- Auto-clear finished items from the list (Aria2App Play review).
- Home-screen shortcut to the browser and its history; size and remaining bytes on every row (FDM Play reviews).
- External-download-manager hand-off from browsers: users ask Brave and Vivaldi for it; Kiwi and LibreTube added it.
- One app for HTTP + torrent + media extraction, free of subscriptions (Gopeed coverage).
- Open-source, tracker-free alternative with ADM/1DM-level speed (F-Droid forum; AlternativeTo lists).
- Torrent controls beyond basics in hybrid managers: seeding rules, trackers, peers (GeekChamp on 1DM; FDM has no seeding).
- Reliable overnight queues without manual battery whitelisting.
- Quick-settings tile and modern widgets: not offered by any app examined, so demand could not be measured, only the gap.

# 25. Open questions and verification gaps

**Research limits in this pass.** 23 web searches were run before the shared search budget for the session was exhausted (the brief asked for 30+); the rest of the work used about 75 direct page fetches plus inspection of the source code of nine open-source apps (strings and manifests cloned on 18 Nov 2026). More searching is needed for the items below.

**Pages that could not be read:** Google Play listings for Turbo Download Manager and Loader Droid; GitHub issue lists for Gopeed, Download Navi, Seal, YTDLnis, AB DM (blocked or rate-limited, so "most-upvoted requests" are missing); MakeTechEasier's list; the Russian wiki page on GigaGet; AlternativeTo's FluxDown page.

**Unverified items**

1. **Xiaomi/HyperOS Downloads app and Mi Browser downloader:** no readable source; feature set unknown.
2. **Via browser:** download settings (external downloader, resource sniffing) not verified.
3. **Opera for Android (full browser, current version):** only Opera Mini 2014-2016 material was found.
4. **Chrome parallel-downloading flag and download-later:** whether these are still available in 2026 builds.
5. **Samsung Internet:** current pause/resume and SD-card behaviour.
6. **FDM Android:** exact settings tree (speed numbers per mode, max connections, proxy, checksum), whether seeding is really off, whether clipboard monitoring exists.
7. **Turbo DM:** scheduling claim; share-menu-only vs link interception; "open source" claim (believed wrong).
8. **Loader Droid:** exact Pro feature list; charging condition; clipboard capture.
9. **DAP Android publisher** (rubycell vs another name) and current availability.
10. **Fast Download Manager and other generic clones:** no first-party information.
11. **Snaptube, VidMate, Videoder, TubeMate:** current settings screens, floating player/vault/status-saver features, developer identities, and whether 2019-era adware findings still apply; Snaptube-specific fraud reports were not retrieved.
12. **AB DM on Android:** whether the browser-integration server and API are active on Android; whether share-sheet capture exists (no SEND filter in the manifest).
13. **Gopeed 2.0 on Android:** whether speed limit and scheduling exist anywhere outside the strings file; behaviour of the browser extension with the mobile app.
14. **Aria2App:** whether the in-app aria2 is on by default.
15. **GeekChamp's 2026 list** contradicts source code on Download Navi (claims aria2 engine and magnet support) and on Turbo DM licensing; treat that list as low reliability.
16. **Widgets and quick-settings tiles:** none found in the manifests of the nine open-source apps; closed-source apps could not be inspected.
17. **Reddit r/androidapps sentiment:** not retrieved.
