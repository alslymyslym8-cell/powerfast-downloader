# Team 7 — Platform and Technical Ground Truth for an Android Download Manager (off-Play APK)

Research date: 18 November 2026. Research-only phase, no code.

**How to read this report**

- **[V]** = verified this session against the cited source (URL and the page's own date where it showed one; otherwise "fetched 2026-11-18").
- **[K]** = from the team's engineering knowledge, NOT re-verified this session. Treat as a hypothesis to confirm before it drives design.
- **[U]** = looked for and could not verify. Do not rely on it.
- Sources are paraphrased. Nothing here is legal advice.

**Ten constraints that shape the whole build plan**

1. On Android 15+ (target SDK 35+), a `dataSync` foreground service may run only 6 hours per 24 hours in total; the classic "one eternal download service" design is dead. [V]
2. The replacement for user-started downloads on Android 14+ is the user-initiated data transfer (UIDT) job, which can only be scheduled while the app is visible (or has a background-activity-launch exemption). [V]
3. On Android 16+, jobs that run alongside a foreground service, and WorkManager long-running workers, now consume job runtime quota. [V]
4. A `BOOT_COMPLETED` receiver cannot start a `dataSync` foreground service (target SDK 35+). [V]
5. Google's developer verification is live: enforcement started 30 Sep 2026 in Brazil, Indonesia, Singapore and Thailand for participating stores, with global rollout to all installs on certified devices "2027 and beyond". An unregistered APK will then need ADB or a one-day-delay "advanced flow". [V]
6. Lost signing key = cannot register the package. Key management is now a business-continuity issue. [V]
7. `MANAGE_EXTERNAL_STORAGE` is usable off-Play and gives direct paths including SD/USB roots, but not `Android/data`. [V]
8. OkHttp (5.3.1 in the changelog we read) has no HTTP/3; Cronet has it, but the OkHttp-Cronet bridge drops most OkHttp features. [V]
9. youtubedl-android is GPL-3.0 and aria2 is GPL-2.0: both are incompatible with a closed-source app if linked in. [V]
10. Paddle does not serve sellers in Yemen; Lemon Squeezy does not pay out to Yemen and says it is closing on 31 Mar 2027. Payment collection is a first-order business risk. [V]

---

## 1. Android platform constraints for long-running downloads (Android 12 → 17)

### 1.1 Verified facts

**Platform status**

| Fact | Tag | Source |
|---|---|---|
| Android 17 is described as "now available"; API level 37; QPR1 (37.1) and QPR2 (37.2) betas listed. Exact release date not on the page. | [V] | https://developer.android.com/about/versions/17 (page updated 2026-07-01) |
| Android 16 = API 36. | [V] | https://developer.android.com/about/versions/16/behavior-changes-all (updated 2026-10-28) |
| Minimum `targetSdkVersion` an APK needs in order to install: 23 on Android 14; 24 on Android 15, 16 and 17. | [V] | https://bayton.org/android/android-minimum-targetsdk-matrix/ (fetched 2026-11-18) |

**Foreground service (FGS) types and time limits**

| Fact | Tag | Source |
|---|---|---|
| For apps targeting API 35+, `dataSync` and `mediaProcessing` each get 6 hours per 24-hour period, tracked per type and shared by all of the app's services of that type. | [V] | https://developer.android.com/develop/background-work/services/fgs/timeout |
| At the limit the system calls `Service.onTimeout(int, int)`; the service has a few seconds to `stopSelf()`, otherwise a fatal `RemoteServiceException` ("did not stop within its timeout"). | [V] | same |
| The timer resets when the user brings the app to the foreground. With the budget exhausted, starting another service of that type throws `ForegroundServiceStartNotAllowedException` until then. | [V] | same |
| Timeouts can be tested with `adb shell am compat enable FGS_INTRODUCE_TIME_LIMITS <pkg>` and shortened with `device_config put activity_manager data_sync_fgs_timeout_duration <ms>`. | [V] | same |
| `dataSync` needs `FOREGROUND_SERVICE_DATA_SYNC`; `mediaProcessing` needs `FOREGROUND_SERVICE_MEDIA_PROCESSING`; `specialUse` needs `FOREGROUND_SERVICE_SPECIAL_USE` plus a `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` manifest property that Play reviewers read. No time limit is stated for `specialUse`. | [V] | https://developer.android.com/develop/background-work/services/fgs/service-types |
| `shortService`: about 3 minutes, not sticky, cannot start other FGS; battery-optimisation exemption does not lift its timeout. | [V] | same |
| `systemExempted` is available to apps holding `SCHEDULE_EXACT_ALARM` or `USE_EXACT_ALARM` (among other eligibility routes). | [V] | same |
| Target SDK 35+: a `BOOT_COMPLETED` receiver cannot start `dataSync`, `camera`, `mediaPlayback`, `phoneCall`, `mediaProjection` or `microphone` FGS. | [V] | https://developer.android.com/about/versions/15/behavior-changes-15 |
| Target SDK 35+: `SYSTEM_ALERT_WINDOW` alone no longer exempts background FGS starts; a visible overlay window is also required. | [V] | same |
| Android 14+: every FGS (including WorkManager long-running workers) must declare a type. | [V] | https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running |
| Apps cannot start an FGS from the background on Android 12+ except for listed exemptions (e.g. exact alarm firing, user action on a notification, battery-optimisation exemption). | [K] — the restrictions page was not fetched this session; the alarms page does confirm exact alarms are unaffected by FGS launch restrictions [V] | https://developer.android.com/develop/background-work/services/alarms/schedule |

**User-initiated data transfer (UIDT) jobs**

| Fact | Tag | Source |
|---|---|---|
| Android 14 (API 34)+ only; plain `JobScheduler`, no Jetpack wrapper. Needs `RUN_USER_INITIATED_JOBS` and `JobInfo.Builder.setUserInitiated(true)`. | [V] | https://developer.android.com/develop/background-work/background-tasks/uidt |
| Can only be scheduled while the app is visible or when it qualifies to launch activities from the background. An activity sitting in Recents does not count. Otherwise scheduling returns `RESULT_FAILURE`. | [V] | same |
| No fixed duration; runs "as system conditions allow". Not subject to App Standby Bucket quotas. Several can run at once. | [V] | same |
| A notification via `setNotification()` in `onStartJob()` is mandatory; job appears in Task Manager. | [V] | same |
| Supply `setEstimatedNetworkBytes()` (and `updateEstimatedNetworkBytes()` later); the system uses it to judge how long the job should run. | [V] | same |
| System may stop the job on unmet constraint, thermal state, "ran longer than necessary", or low memory; it then retries. `onStopJob()` is not guaranteed, so state must be persisted continuously. | [V] | same |
| If the user presses Stop in Task Manager the whole process dies, `onStopJob()` is not called, and the job is not rescheduled. | [V] | same |
| Allowed builder options include `setPersisted()`, `setRequiredNetwork()`, `setRequiresCharging()`, `setRequiresStorageNotLow()`, `setMinimumNetworkChunkBytes()`. | [V] | same |
| Google's own guidance: on < Android 14, fall back to a WorkManager foreground-service worker. | [V] | same |

**JobScheduler / WorkManager on Android 16+**

| Fact | Tag | Source |
|---|---|---|
| Applies to all apps on Android 16 regardless of target SDK: jobs started while the app is visible that continue after it is hidden, and jobs running concurrently with an FGS, now obey the job runtime quota. WorkManager and `DownloadManager` are affected. | [V] | https://developer.android.com/about/versions/16/behavior-changes-all |
| New stop reason `STOP_REASON_TIMEOUT_ABANDONED`; `JobScheduler#getPendingJobReasonsHistory` added in Android 16. | [V] | same |
| WorkManager long-running workers can exhaust job quota on Android 16+; the doc itself suggests a directly launched FGS or UIDT for user-triggered downloads. | [V] | https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running |
| WorkManager is recommended for deferrable transfers under about 10 minutes; UIDT for user-started transfers needing progress. | [V] | https://developer.android.com/develop/background-work/background-tasks/data-transfer-options |

**Doze, App Standby, battery optimisation**

| Fact | Tag | Source |
|---|---|---|
| In Doze: network suspended, wake locks ignored, jobs and WorkManager deferred, standard alarms deferred. | [V] | https://developer.android.com/training/monitoring-device-state/doze-standby |
| `setAndAllowWhileIdle()` / `setExactAndAllowWhileIdle()` fire at most once per 9 minutes per app. `setAlarmClock()` always fires. | [V] | same |
| An app exempt from battery optimisation may use the network and hold partial wake locks in Doze and App Standby. Check with `isIgnoringBatteryOptimizations()`; request with `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. Play restricts who may ask (off-Play this is not enforced). | [V] | same |
| Whether an FGS by itself keeps network access during deep Doze. | [U] — the page does not say; must be measured on devices. | same |

**OEM background killers**

| Fact | Tag | Source |
|---|---|---|
| dontkillmyapp.com ranking (worst first): Huawei, Xiaomi, OnePlus, Samsung (all 5/5), then Meizu, Asus, Ulefone, Oppo (4/5), then Wiko, Lenovo, Vivo, realme, Motorola, Blackview, Tecno (3/5), Sony, Unihertz (2/5). Pixel/AOSP, Nokia, HTC score 0. | [V] | https://dontkillmyapp.com/ (fetched 2026-11-18) |
| The site offers a per-vendor API with user instructions and a benchmark app. | [V] | same |
| Exact per-OEM settings paths (autostart, "no restrictions", lock in recents) for HyperOS, One UI 7/8, ColorOS, EMUI/HarmonyOS in 2026. | [U] — not read per vendor this session. | — |

**Notifications**

| Fact | Tag | Source |
|---|---|---|
| Live Updates need: manifest permission `POST_PROMOTED_NOTIFICATIONS` (non-runtime), `setOngoing(true)`, a content title, a promotion request (`setRequestPromotedOngoing`), an allowed style (standard, BigText, Call, Progress, Metric), no custom `RemoteViews`, not colorized, not a group summary, channel not `IMPORTANCE_MIN`. | [V] | https://developer.android.com/develop/ui/views/notifications/live-update |
| Intended for ongoing, user-initiated, time-sensitive activities. Navigation, calls, delivery tracking are named as appropriate. Downloads are not named either way. OEMs may add criteria. | [V] | same |
| `canPostPromotedNotifications()` and `ACTION_MANAGE_APP_PROMOTED_NOTIFICATIONS` expose the user's setting. | [V] | same |
| `POST_NOTIFICATIONS` is a runtime permission from Android 13; if denied, FGS/UIDT notifications still appear in Task Manager but not the shade. | [K] | — |
| Which Android version introduced Live Updates / `ProgressStyle` (believed Android 16 and 16 QPR1). | [K] | — |

**Exact alarms (scheduler feature)**

| Fact | Tag | Source |
|---|---|---|
| Target 31+: must declare `SCHEDULE_EXACT_ALARM` or (33+) `USE_EXACT_ALARM`, else `SecurityException`. | [V] | https://developer.android.com/develop/background-work/services/alarms/schedule |
| `SCHEDULE_EXACT_ALARM` is not pre-granted on fresh installs for apps targeting 33+; the user grants it via `ACTION_REQUEST_SCHEDULE_EXACT_ALARM`. Check `canScheduleExactAlarms()` and listen for `ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`. | [V] | same |
| `USE_EXACT_ALARM` is auto-granted and not revocable, but restricted by Play policy to alarm/calendar apps (irrelevant off-Play, though it may still affect other stores). | [V] | same |
| Alarms are cancelled on shutdown; reschedule from a boot receiver (app must have been launched once). | [V] | same |

**Other platform changes that touch a downloader**

| Fact | Tag | Source |
|---|---|---|
| Android 17, all apps: system memory limiter kills outliers (`ApplicationExitInfo` description contains `MemoryLimiter:AnonSwap`). | [V] | https://developer.android.com/about/versions/17/behavior-changes-all |
| Android 17, all apps: `usesCleartextTraffic` slated for deprecation; use a Network Security Config. Cross-profile loopback blocked. Implicit URI grants on `ACTION_SEND` go away in Android 18. | [V] | same |
| Target 37: `ACCESS_LOCAL_NETWORK` mandatory for LAN access (NAS, local HTTP/FTP/SMB servers, casting). | [V] | https://developer.android.com/about/versions/17/behavior-changes-17 |
| Target 37: Certificate Transparency on by default; ECH on by default where the HTTP stack supports it; native libraries loaded with `System.load()` must be read-only; `static final` fields cannot be modified by reflection/JNI; background-activity-launch hardening extends to `IntentSender`. | [V] | same |
| Target 37: on screens ≥ 600 dp, orientation/resizability/aspect-ratio locks are ignored with no opt-out (opt-out existed at target 36). | [V] | same |
| Target 35: edge-to-edge enforced. | [V] | https://developer.android.com/about/versions/15/behavior-changes-15 |
| Target 35: TLS 1.0/1.1 no longer usable through the platform stack. | [V per our read of the page; re-check wording before relying on it] | same |
| 16 KB pages: NDK r28+ and AGP 8.5.1+ align by default; Play has required it since 1 Nov 2025 for native apps targeting 15+; Android 16 shows a compatibility dialog for 4 KB-aligned apps. Every bundled `.so` (libtorrent, ffmpeg, Python, aria2) must comply. | [V] | https://android-developers.googleblog.com/2025/07/transition-to-16-kb-page-sizes-android-apps-games-android-studio.html ; https://developer.android.com/about/versions/16/behavior-changes-all |

### 1.2 Implications for the app

- A single always-on `dataSync` service cannot carry multi-day queues, torrent seeding or 100 GB downloads on Android 15+. The engine must be a state machine that can be stopped at any moment and resumed by a different host (UIDT job, FGS, WorkManager worker, or the visible activity).
- UIDT is the best host for "user tapped Download", but it cannot be scheduled from a 02:00 scheduler alarm, a boot receiver, or a share intent handled without UI. Those paths need another host.
- Running a job and an FGS together to "double up" protection now burns job quota on Android 16+.
- Torrent seeding and "browser extension catches a link while the app is closed" are background-initiated by nature and get the weakest guarantees.
- On Huawei/Xiaomi/OnePlus/Samsung, nothing in AOSP rules guarantees survival; user-side whitelisting is required.

### 1.3 Recommended approach

A pluggable "execution host" layer, chosen per Android version and trigger:

| Trigger | Android 12–13 | Android 14 | Android 15–17 |
|---|---|---|---|
| User taps Download while app visible | FGS `dataSync` (no timeout on these versions) | UIDT job | UIDT job |
| Scheduled start (alarm) or auto-resume when Wi-Fi returns | Exact alarm → FGS `dataSync` | Exact alarm → FGS `dataSync`; or persisted job with network constraint | Exact alarm → FGS `dataSync` (6 h budget) with `onTimeout` hand-off; persisted job with network constraint as second path |
| After reboot | Boot receiver → FGS | Boot receiver → FGS | No `dataSync` from boot. Use persisted UIDT/regular job where it re-runs, otherwise post a "Resume downloads" notification whose tap brings the app visible and schedules UIDT |
| ffmpeg mux/convert, archive extraction | FGS `dataSync` | FGS `dataSync` | FGS `mediaProcessing` (separate 6 h budget) for media; UIDT or `dataSync` for the rest |
| Torrent seeding / very long unattended queues | FGS `dataSync` | FGS `dataSync` | Evaluate `specialUse` FGS (no stated timeout; no Play review off-Play) as an opt-in "unlimited background" mode, clearly user-controlled |

Supporting rules:

1. Always implement `onTimeout()`: checkpoint, stop within about a second, then post a notification that lets the user continue with one tap (the tap makes the app visible, which resets the budget and allows UIDT).
2. Persist segment offsets every few seconds and on every state change; assume process death without callbacks.
3. Track remaining FGS budget yourself and warn before exhaustion.
4. Onboarding "reliability check-up": notification permission, battery-optimisation exemption, exact-alarm permission, OEM-specific autostart instructions pulled from the dontkillmyapp API, and a self-test that detects whether the last session was killed (`ApplicationExitInfo`).
5. Progress notification: standard `ProgressStyle` progress; request Live Update promotion only for the single active foreground-priority download, with an "unpin" action, and degrade silently when promotion is refused.
6. Scheduler: `SCHEDULE_EXACT_ALARM` with graceful fallback to inexact windows when not granted; `setAlarmClock()` only for user-visible "start at" times.
7. Target SDK: ship at 36 first (keeps the large-screen opt-out and avoids target-37 changes), plan target 37 after a compatibility pass (local network permission, CT, read-only native libs). Min SDK 26 is a sensible floor (matches developer-verification scope and F-Droid 2.0's direction of travel); min 24 is the hard technical floor. Decision for the architect.

### 1.4 Risks

- Google may tighten `specialUse` or UIDT further; Android 18 is unknown.
- UIDT "ran longer than necessary" stops are opaque; wrong byte estimates may shorten runs.
- OEM killers ignore AOSP contracts; UIDT behaviour on HyperOS/EMUI/ColorOS is undocumented.
- Task Manager "Stop" kills everything without callbacks.
- Android 17 memory limiter could kill a process hosting browser + torrent + Python + ffmpeg together.

### 1.5 Open questions

- Does a persisted UIDT job re-run after reboot without the app being visible? [U] — needs a device test.
- Does an FGS retain network in deep Doze without battery-optimisation exemption? [U]
- Does the `dataSync` window slide or reset at a fixed point? The doc does not say. [U]
- Is `specialUse` enforced in any way on-device for sideloaded apps? [U]
- Per-OEM handling of UIDT jobs and Live Updates. [U]

---

## 2. Storage

### 2.1 Verified facts

| Fact | Tag | Source |
|---|---|---|
| `MANAGE_EXTERNAL_STORAGE` grants read/write to all shared storage, `MediaStore.Files`, and the root of SD cards and USB-OTG drives, using direct file paths. It does not grant write access to `Android/data` or other apps' private directories. | [V] | https://developer.android.com/training/data-storage/manage-all-files |
| Requested by sending the user to `ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION`; checked with `Environment.isExternalStorageManager()`. Play restricts it to file managers, backup, antivirus and similar; that review does not apply off-Play. | [V] | same |
| On Android 10+, an app needs no permission to create and later access its own files in `MediaStore.Downloads` (the `Download/` folder). Other apps' downloads require SAF. | [V] | https://developer.android.com/training/data-storage/shared/media |
| `IS_PENDING = 1` hides a file from other apps while it is being written. | [V] | same |
| Android 11+: direct file paths work for files the app owns in shared media/download folders. Sequential access is comparable to MediaStore; random reads/writes through direct paths can be up to about twice as slow. | [V] | same |
| MediaStore: only the primary volume is described as modifiable; `getExternalVolumeNames()` lists others. Writing to SD via MediaStore is not documented on that page. | [V] (absence) | same |
| SAF `ACTION_OPEN_DOCUMENT_TREE` (API 21+) grants a subtree; grants persist across reboot only after `takePersistableUriPermission()`; access is lost if the folder is moved or deleted. | [V] | https://developer.android.com/training/data-storage/shared/documents-files |
| Android 11+: the tree picker cannot grant the internal-storage root, the root of "reliable" SD volumes, or the `Download` directory; `Android/data` and `Android/obb` are off limits. | [V] | same |
| `ACTION_CREATE_DOCUMENT` never overwrites (adds a suffix). `DocumentFile.canWrite()` is unreliable; check `FLAG_SUPPORTS_WRITE`. Enumerating big trees is slow. | [V] | same |
| Android common kernel lists ext4, f2fs, FUSE, vfat, exFAT (kernel 5.10+), incfs, EROFS as supported filesystems; sdcardfs is deprecated. | [V] | https://source.android.com/docs/core/architecture/android-kernel-file-system-support |
| FAT32 caps a single file at 4 GiB − 1 byte; exFAT does not. | [K] | — |
| FAT32/exFAT have no sparse files, so "seek to offset N and write" forces the filesystem to materialise everything before N (slow on first out-of-order write). ext4/f2fs support sparse files and `fallocate`. | [K] | — |
| `StorageManager.getAllocatableBytes()` / `allocateBytes()` (API 26+) reserve space and can trigger cache clearing; `ACTION_MANAGE_STORAGE` opens the free-up-space UI. | [K] — reference page content could not be read this session | https://developer.android.com/reference/android/os/storage/StorageManager |
| Whether a SAF `ParcelFileDescriptor` opened `"rw"` is seekable depends on the provider; the built-in external storage provider returns a real file descriptor, cloud providers may return pipes. | [K] | — |
| Measured throughput cost of SAF vs direct path for segmented random writes on SD/USB. | [U] — no trustworthy 2024–2026 benchmark found; must be measured in-house. | — |
| Persisted URI grant cap per app (historically 128, raised to 512 on Android 11+). | [K] | — |

### 2.2 Implications

- Three storage back-ends are needed behind one interface: direct file (`RandomAccessFile`/`FileChannel`), MediaStore, and SAF document URIs.
- Segmented downloading requires positional writes. That is cheap on internal ext4/f2fs, slower through FUSE, and potentially very slow on FAT32/exFAT removable media.
- The `Download/` folder cannot be granted through the SAF tree picker, so "save to Downloads" must go through MediaStore or all-files access.
- A file over 4 GiB cannot land on a FAT32 card at all; the app must detect this before starting.

### 2.3 Recommended approach

1. **Default (zero permissions):** write to `MediaStore.Downloads` with `IS_PENDING`, or to app-specific external storage, then publish. Works for every user from first launch.
2. **Power mode (opt-in):** `MANAGE_EXTERNAL_STORAGE` with a clear explanation. Enables any folder, SD/USB roots, direct positional I/O, and the file-manager features users expect from ADM/1DM.
3. **SAF mode:** for users who refuse all-files access but want a custom folder or removable drive. Persist grants, re-validate at start, and prompt to re-pick when lost.
4. **Write strategy chosen per destination:**
   - ext4/f2fs: pre-size the file (sparse or `fallocate`), write segments in place.
   - FAT32/exFAT or non-seekable provider: either download segments to internal temp files and concatenate at the end (needs 2× space briefly), or fall back to few/ordered segments. Let the user choose; default to the safe path.
5. **Pre-flight checks:** free space including temp overhead, 4 GiB limit on FAT32, filename legality for the target filesystem (reserved characters, 255-byte names, case-insensitive collisions).
6. **Low-space handling:** watch free space during the transfer, pause (not fail) at a threshold, surface "free up space" action, use `setRequiresStorageNotLow()` on jobs.
7. Keep partial-file metadata in the database, not in sidecar files on removable media.

### 2.4 Risks

- OEMs differ on what counts as a "reliable" SD volume and on FUSE passthrough performance.
- Users unplug OTG drives mid-write; treat every write error as resumable and verify file length on resume.
- Future Android versions could narrow all-files access for sideloaded apps (see section 4, restricted settings trend).
- MediaStore can rename or relocate entries; never store only a path.

### 2.5 Open questions

- Real SAF and FUSE overhead for 8–32 parallel positional writers on Android 14–17 (benchmark task).
- Does `allocateBytes(fd)` work on public volumes? [U]
- Can MediaStore insert into a secondary (SD) volume on current releases? [U]
- Behaviour of exFAT positional writes on kernels < 5.10 with vendor drivers. [U]

---

## 3. Networking

### 3.1 Verified facts

| Fact | Tag | Source |
|---|---|---|
| OkHttp changelog's newest entry at time of reading: 5.3.1 (2025-11-16). No HTTP/3, QUIC or ECH support is mentioned anywhere in the changelog. A newer release may exist. | [V] | https://square.github.io/okhttp/changelogs/changelog |
| OkHttp 5 has Happy Eyeballs ("fast fallback") enabled by default, racing IPv6 and IPv4; DNS-over-HTTPS is a stable module; Kotlin Multiplatform support was dropped before 5.0. | [V] | same |
| Cronet supports HTTP/1.1, HTTP/2, HTTP/3 over QUIC, Brotli, caching and request priorities. | [V] | https://developer.android.com/develop/connectivity/cronet |
| `cronet-transport-for-okhttp` (Apache-2.0) bypasses OkHttp's core: no network interceptors, OkHttp caching/retries/auth not run, proxies and pinning must be set on the Cronet engine, response `handshake` empty, cancellation delayed, no WebSockets. | [V] | https://github.com/google/cronet-transport-for-okhttp |
| aria2: GPL-2.0 (with an OpenSSL licence file); HTTP(S), FTP, SFTP, BitTorrent, Metalink 3/4 with chunk checksums, JSON-RPC; ships Android build scripts (NDK r21e, static c-ares/OpenSSL/expat/zlib/libssh2). | [V] | https://github.com/aria2/aria2 |
| IDM dynamic segmentation, as IDM documents it: segments are not fixed up front; each newly available connection takes the largest remaining segment and starts at its midpoint; a connection that finishes is reassigned the same way; segments below a minimum size are not split; connections are reused without reconnect/login; positions are saved several times a minute. | [V] | https://www.internetdownloadmanager.com/support/segmentation.html |
| `If-Range` makes a `Range` request conditional: unchanged → 206 with the part; changed → 200 with the full body. Only one validator; weak ETags (`W/`) must not be used. | [V] | https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/If-Range |
| `Last-Modified` is only a strong validator under conditions set by RFC 9110. | [K] | https://datatracker.ietf.org/doc/rfc9110/ |
| Android 17 (target 37): Certificate Transparency default-on; ECH used when the HTTP library and server support it; Network Security Config gains `<domainEncryption>`. | [V] | https://developer.android.com/about/versions/17/behavior-changes-17 |
| Multi-network: `ConnectivityManager.requestNetwork()` with `TRANSPORT_CELLULAR` brings up mobile data alongside Wi-Fi without changing the default network; `Network.bindSocket()`, `Network.getSocketFactory()`, `Network.openConnection()` bind individual sockets; `NET_CAPABILITY_NOT_METERED` and `getRestrictBackgroundStatus()` expose metering and Data Saver. | [K] — the reference page body could not be read this session; these are long-standing public APIs | https://developer.android.com/reference/android/net/ConnectivityManager |
| DNS must also be bound: `Network.getAllByName()` resolves on that network. | [K] | — |
| `java.net.Proxy` SOCKS in OkHttp has weak SOCKS5 username/password support; a custom `SocketFactory` is the usual workaround. | [K] / [U] | — |
| Platform `HttpEngine` (Cronet in the OS) from Android 14. | [K] | — |
| aria2 defaults: max 16 connections per server, 1 MiB minimum split. | [K] | — |

### 3.2 Engine options

| Option | Pros | Cons | Licence |
|---|---|---|---|
| **OkHttp 5** | Full control of sockets (per-`Network` socket factory and DNS), interceptors, proxy selector, authenticators, DoH module, certificate pinner, event listener for metrics; mature on Android; small | No HTTP/3; HTTP/2 multiplexes onto one connection, which defeats naive segmentation | Apache-2.0 [K] |
| **Cronet (embedded or `HttpEngine`)** | HTTP/3, QUIC connection migration, Brotli; Chrome's stack | About 5 MB+ per ABI when embedded [K]; per-socket control limited; network binding only on newer APIs [K]; bridge to OkHttp loses features | BSD-style (Chromium) [K] |
| **libcurl via JNI** | Protocol breadth (FTP/SFTP/SMB/…); HTTP/3 via ngtcp2/quiche; shared with a desktop core | Own TLS stack and CA store to maintain; JNI complexity; network binding needs a socket callback | curl licence (MIT-style) [K] |
| **Embedded aria2** | Segmentation, Metalink, BitTorrent, mirrors already built | GPL-2.0; process management; no dynamic IDM-style splitting [K]; Android 10+ only lets you exec binaries packaged as native libs [K] | GPL-2.0 [V] |

### 3.3 Recommended approach

1. **Own engine on OkHttp 5** as the primary HTTP/HTTPS transport. Write the segmentation, resume and scheduling logic ourselves; this is the product's core IP and must not be GPL-encumbered.
2. **Segmentation over separate TCP connections:** force HTTP/1.1 for segmented transfers, or use one `ConnectionPool`/client per segment, because HTTP/2 puts all streams on one connection and shares one congestion window. Probe first: one request with `Range: bytes=0-` to learn 206 support, length, validators and `Accept-Ranges`.
3. **Dynamic splitting, IDM style:** start with one connection, add connections up to the limit, each new or freed connection bisecting the largest remaining segment, with a minimum segment size (for example 1–4 MiB, tunable). Add what IDM does not document: per-connection speed sampling, work-stealing from slow connections, back-off when the server returns 429/503 or resets, automatic reduction of connection count per host.
4. **Resume validation:** store strong ETag, else `Last-Modified`, plus length. Send `If-Range` on every resumed range. Treat 200 as "resource changed" and restart; treat 416 as a length mismatch and re-probe. If only a weak ETag exists, compare `Content-Length` + `Last-Modified` and offer hash verification of the last block. Handle servers that ignore ranges, signed URLs that expire (re-fetch via the original page), and `Content-Encoding` (request `identity` for ranged transfers).
5. **Optional HTTP/3 lane:** a Cronet-backed transport behind the same interface, used for single-stream or few-stream transfers to hosts that advertise `h3`. Do not route it through the OkHttp bridge if interceptors or per-network binding are needed.
6. **Multi-network:** request Wi-Fi and cellular `Network` objects explicitly, give each its own OkHttp client (socket factory + DNS bound to that `Network`), and let the scheduler assign segments across them ("Wi-Fi + mobile boost"). Per-download rule: Wi-Fi only / any / specific network. Respect metered state and Data Saver by default; ask before using mobile data for large files.
7. **Proxy / VPN:** per-download HTTP(S) proxy via OkHttp; SOCKS5 with authentication via a custom socket factory; detect active VPN (`TRANSPORT_VPN`) and note that binding to an underlying network bypasses the VPN (privacy warning, off by default).
8. **DNS:** system resolver by default, DoH option (OkHttp DoH module), bootstrap IPs, per-network resolution.
9. **TLS:** platform trust store + Network Security Config; no user-added CAs by default; optional pinning only for our own update/licence endpoints; opt-in "allow insecure/legacy server" per download with a clear warning rather than a global switch.
10. **IPv6:** rely on Happy Eyeballs; expose a "prefer IPv4" switch for broken networks.
11. **Speed limiter:** token bucket at the socket read loop, hierarchical (global → per network → per download → per connection), with a schedule (e.g. unlimited at night). Apply to torrents via libtorrent's own rate settings so one global budget covers both.
12. **Mirrors / multi-source:** accept several URLs per file and Metalink (RFC 5854 / RFC 6249) with piece hashes; assign segments across mirrors; verify with the supplied hash; demote failing mirrors.
13. **Other protocols:** FTP/SFTP/SMB/WebDAV through separate modules later; torrents via libtorrent4j (section 5).

### 3.4 Risks

- Many CDNs cap connections per IP; aggressive segmentation triggers throttling or bans. Defaults must be conservative (e.g. 4–8) with a hard ceiling.
- HTTP/2-only or HTTP/3-only origins make "N connections" impossible; fall back gracefully.
- Carriers may count hotspot/tether or dual-network use differently; user data bills are a reputational risk.
- Bundling Cronet adds size and a 16 KB-alignment obligation.
- OkHttp may ship HTTP/3 or change APIs; keep the transport behind an interface.

### 3.5 Open questions

- Latest OkHttp version and roadmap for HTTP/3/ECH as of November 2026. [U]
- Does Cronet/`HttpEngine` expose per-request network binding on Android 14+? [U]
- Does OkHttp's SOCKS path support username/password today? [U]
- Real-world gain of Wi-Fi + cellular aggregation on target devices (benchmark).

---

## 4. Sideloading landscape in 2026

### 4.1 Verified facts

**Developer verification**

| Fact | Tag | Source |
|---|---|---|
| Timeline: June 2026 verifier system service rollout; July 2026 status/console APIs; August 2026 limited-distribution accounts and the advanced flow; 30 Sep 2026 enforcement begins in Brazil, Indonesia, Singapore and Thailand; "2027 and beyond" global rollout to all apps on certified devices, extending to all third-party stores. | [V] | https://developer.android.com/developer-verification/guides (updated 2026-08-18); https://developer.android.com/developer-verification |
| Applies to certified devices on Android 8 (API 26)+. | [V] | same |
| First phase covers installs from participating stores only: Google Play, Samsung Galaxy Store, Xiaomi GetApps, OPPO App Market, vivo V-Appstore, HONOR App Market, Transsion Palm Store. The FAQ says sideloaded apps and other stores are not affected yet. | [V] | https://developer.android.com/developer-verification/guides ; https://developer.android.com/developer-verification/guides/faq |
| Some press reported the 30 Sep block as covering installs on certified devices more broadly; the official FAQ wording above is narrower. | [V] (discrepancy noted) | https://thehackernews.com/2026/06/google-sets-sept-30-deadline-for.html |
| Off-Play developers register in the Android Developer Console: create account, verify identity (individual or organisation; organisations need a D-U-N-S number and a verified website), then register each package name by uploading an APK signed with the private key. | [V] | guides + FAQ above |
| Full distribution costs a one-time $25. Limited-distribution accounts need no ID or fee but cap at 20 devices. Limited can be upgraded to full, not the reverse. | [V] | FAQ |
| A lost signing key means the package cannot be registered. Multiple keys per package can be added. APIs exist for CI/CD registration; Android Studio Panda 4+ shows status at signing time. | [V] | FAQ |
| Unregistered apps: ADB installs are unaffected. Otherwise the user needs the advanced flow: enable developer mode, confirm they are not being coached, restart and re-authenticate, wait one day, confirm with biometrics/PIN, then allow installs for 7 days or indefinitely; a warning still shows. With the flow off, updates to unregistered apps fail. | [V] | FAQ |
| Developers in comprehensively sanctioned countries cannot complete verification; the check does not run on devices located in those countries. The FAQ names no countries. | [V] | FAQ |
| Yemen is listed as supported for both Google Play developer registration and merchant registration (default currency USD). | [V] | https://support.google.com/googleplay/android-developer/answer/9306917 (fetched 2026-11-18) |
| Whether the Android Developer Console accepts identity documents and the $25 payment from Yemen. | [U] | — |
| Yemen is under targeted (not comprehensive) US sanctions programmes. | [K]; context in https://www.merip.org/2026/09/remittances-at-risk-sanctions-war-and-informal-finance-in-yemen/ [V] | — |
| F-Droid opposed the scheme (open letter 24 Feb 2026 with EFF, FSFE and others); F-Droid 2.0 shipped 24 Sep 2026 (Kotlin/Compose rewrite, min Android 7, auto-updates on by default, privileged extension dropped). About 85% of its catalogue is signed with F-Droid's own keys, which clashes with per-developer key registration. | [V] | https://pinggy.io/amp/blog/f_droid_2_0_android_developer_verification/ |
| What has actually happened on devices since 30 Sep 2026, and any firm 2027 date. | [U] — the one first-wave article found could not be fetched. | — |

**Play Protect and install-time friction**

| Fact | Tag | Source |
|---|---|---|
| Play Protect "enhanced fraud protection" blocks installation of apps sideloaded from browsers, messaging apps or file managers if they request sensitive permissions such as reading SMS; launched in Malaysia on 14 Apr 2026, after earlier pilots (Singapore 2024, India 2024, others). | [V] | https://blog.google/intl/ms-my/company-news/technology/google-launches-enhanced-protection-in-google/ ; https://techcrunch.com/2024/02/07/google-starts-blocking-users-from-sideloading-certain-apps-in-singapore/ (title only) |
| "Restricted settings" (Android 13+) and Android 15's enhanced confirmation mode block sideloaded apps from accessibility, notification listener, device admin, overlay, usage access, default dialer/SMS roles and the SMS runtime permission until the user lifts the restriction per app. Apps installed through the session-based installer API (as stores do) are not restricted. | [V] | https://androidauthority.com/android-15-restricted-settings-sideloading-3481098 |
| Play Protect scans unknown apps at install time and may show "unknown developer / send for scan" prompts. | [K] | — |

**Self-update**

| Fact | Tag | Source |
|---|---|---|
| `PackageInstaller` sessions, `REQUEST_INSTALL_PACKAGES`, and `setRequireUserAction(USER_ACTION_NOT_REQUIRED)` (Android 12+, needs `UPDATE_PACKAGES_WITHOUT_USER_ACTION`, the app must be the installer of record/update owner, and the update must target a recent API level) allow silent self-updates. | [K] — reference page body could not be read | https://developer.android.com/reference/android/content/pm/PackageInstaller.SessionParams |
| Target 37: native libraries loaded dynamically must be read-only files (affects downloadable plug-in engines). | [V] | https://developer.android.com/about/versions/17/behavior-changes-17 |

**Channels**

| Channel | Notes | Tag |
|---|---|---|
| Own website + GitHub Releases | Full control; works with Obtainium-style updaters that track release feeds | [K]; Obtainium existence [V via search results only] |
| F-Droid main repo | Requires fully open-source app and reproducible/from-source builds; signs with its own key for most apps | [V] pinggy article / [K] |
| Self-hosted F-Droid-format repo | Lets closed or own-signed APKs be delivered through F-Droid clients | [K] |
| Samsung Galaxy Store, Xiaomi GetApps, OPPO, vivo, HONOR, Transsion | All are "participating stores" in developer verification; each has its own content policy and regional developer-account rules | [V] participation; policies [U] |
| Huawei AppGallery | Not in the participating list; Huawei devices without GMS are not "certified" so verification does not apply there | [V] absence from list; rest [K] |
| Aptoide, APKPure, Uptodown, APKMirror | Third-party catalogues; APKMirror hosts only apps that are also on Play [K]; re-hosting by others creates tampered-copy risk | [K] |

### 4.2 Implications

- Registering as a verified developer is effectively mandatory for mainstream reach from 2027. Without it, each new user faces a one-day wait and developer-mode steps, and updates break when the advanced flow is off.
- Verification ties a real identity to an app whose category (media capture, torrents) attracts takedown pressure. Google can presumably revoke a registration; that is a single point of failure. [inference]
- The app must not request SMS, accessibility, notification-listener or device-admin access: those trigger Play Protect blocks and restricted settings on sideloaded installs. "Catch links from other apps" must use share targets, clipboard-on-foreground and the in-app browser instead of an accessibility service.
- Overlay permission (floating download bubble, as in 1DM) is on the restricted list for sideloaded apps; treat as optional.
- Because a lost key is unrecoverable, signing keys need HSM-grade custody and a rotation plan from day one.

### 4.3 Recommended approach

1. **Register now** in the Android Developer Console (or a Play Console account, which Yemen supports) as an organisation if a legal entity exists, otherwise as an individual; register the package name and signing key before public launch. Confirm Yemen eligibility and payment route for the $25 first (open question).
2. **Package identity:** pick the final application ID early; register debug/beta variants separately or use limited distribution for testers.
3. **Signing:** APK Signature Scheme v3/v3.1 with a rotation lineage [K]; root key generated offline, stored in an HSM or hardware token with two geographically separate encrypted backups; a separate online upload/CI key is not possible for raw APKs, so sign releases on a locked-down machine. Document a succession procedure.
4. **Release integrity:** publish SHA-256 and a detached signature (minisign or Sigstore) with each APK; keep builds reproducible if feasible.
5. **In-app updater:** signed update manifest fetched over TLS from our domain with a pinned public key for the manifest signature (not just TLS pinning); staged rollout percentages; delta or full APK; verify APK signer matches the installed app before invoking `PackageInstaller`; use session install so we become installer of record; attempt silent update where allowed, otherwise standard prompt; never download executable code outside the APK.
6. **Channels in order:** own site + GitHub Releases (Obtainium-friendly) → self-hosted F-Droid-format repo → Galaxy Store / Xiaomi / Huawei where policy allows a "download manager" build → third-party catalogues monitored for tampering.
7. **Flavours:** a "store-safe" build without site-specific media extraction for stores with strict policies, and a full build for direct distribution. One code base, feature modules.
8. **First-run install help:** a web page explaining unknown-sources permission, Play Protect prompts and, where needed, the advanced flow.

### 4.4 Risks

- Registration could be refused or later revoked (identity, sanctions screening, policy complaints).
- Global enforcement date in 2027 is unannounced; rules may change again.
- Play Protect may flag a downloader heuristically (it downloads and can open APKs).
- Third-party stores may delist over copyright complaints.
- Tampered clones on APK sites damage trust; verification may actually help here.

### 4.5 Open questions

- Is Yemen accepted in the Android Developer Console for identity verification and fee payment? [U]
- Does Google publish revocation/appeal rules for verified developers? [U] (press listed this as unanswered in June 2026)
- Exact 2027 global date and whether direct-download sideloads are included from day one. [U]
- Current policies of Galaxy Store, GetApps, AppGallery on video downloaders and torrent clients. [U]
- Exact conditions for silent self-update on Android 14–17. [K → verify]

---

## 5. Tech-stack options

### 5.1 Verified facts

| Fact | Tag | Source |
|---|---|---|
| Kotlin Multiplatform core is Stable on Android, iOS, desktop JVM; Compose Multiplatform is Stable on Android, iOS and desktop JVM; web (Wasm) is Beta. | [V] | https://kotlinlang.org/docs/multiplatform/supported-platforms.html |
| Jetpack KMP libraries: Room 2.8.5 (Android, iOS, JVM; no web), DataStore 1.3.0, SQLite 2.7.1, Paging 3.5.3, Lifecycle/ViewModel 2.11.0, Navigation 2.10.2. Android, JVM and iOS are tier 1; macOS/Linux tier 2; Windows-native tier 3 (desktop JVM on Windows is tier 1 as JVM). | [V] | https://developer.android.com/kotlin/multiplatform |
| OkHttp is JVM/Android only (KMP dropped). | [V] | https://square.github.io/okhttp/changelogs/changelog |
| libtorrent4j: MIT licence; tracks libtorrent master; ABIs armeabi-v7a, arm64-v8a, x86, x86_64. Latest version/date and 16 KB status not shown on the page. | [V] | https://github.com/aldenml/libtorrent4j |
| youtubedl-android: GPL-3.0; bundles Python 3.8 and yt-dlp, optional ffmpeg and aria2c modules; yt-dlp is updated at runtime via `updateYoutubeDL()` (stable/nightly); example version 0.18.1. | [V] | https://github.com/yausername/youtubedl-android |
| Seal (a popular yt-dlp front end): GPL-3.0, Kotlin + Compose, built on youtubedl-android, distributed via GitHub and F-Droid, not Play. | [V] | https://github.com/JunkFood02/Seal |
| FFmpegKit: the original repo is archived (read-only since 2 Jul 2026 per the page); the library is LGPL-3.0, or GPL-3.0 when built with GPL components; a source-only successor "FFmpegKitNext" by the original author is named, plus community forks on Maven Central. | [V] | https://github.com/arthenica/ffmpeg-kit |
| Community replacements named in 2026 write-ups: FFmpegKitNext, `dev.ffmpegkit-maintained` Maven group, other forks of uneven maintenance. | [V] | https://www.itpathsolutions.com/ffmpegkit-shutdown-what-to-do-next |
| Original FFmpegKit retirement was announced January 2025 with binaries removed later that year. | [K] | — |
| GeckoView is the engine behind Firefox for Android, embeddable, with WebExtension support; MPL-2.0. | [K] (Mozilla docs located, not read) | https://firefox-source-docs.mozilla.org/mobile/android/geckoview/index.html |

### 5.2 Options with pros and cons

**UI / app framework**

| Option | Pros | Cons | Licence |
|---|---|---|---|
| Kotlin + Jetpack Compose (Android-only) | First-class access to every API in sections 1–3; best tooling; Material 3 adaptive; simplest hiring | Desktop app later needs a second UI | Apache-2.0 [K] |
| Kotlin Multiplatform, shared core + Compose Multiplatform UI | Stable on Android and desktop JVM [V]; Room/DataStore/ViewModel shared [V]; engine logic written once | OkHttp is not KMP (use it via JVM targets only, or Ktor client with OkHttp engine); iOS would need another HTTP engine; more build complexity | Apache-2.0 [K] |
| Flutter | One UI everywhere | Every platform feature here (UIDT, FGS, SAF, `Network` binding, PackageInstaller) needs Kotlin platform channels; background isolates are awkward; effectively two apps | BSD-3 [K] |
| Rust or C++ core via JNI | Shared with desktop/CLI; deterministic memory; reuse libcurl/libtorrent natively | JNI surface, 16 KB alignment, per-ABI builds, harder Android network binding and SAF access (must pass file descriptors down), smaller talent pool | depends on crates/libs |

**Libraries**

| Component | Choice | Licence | Closed-source implication |
|---|---|---|---|
| HTTP | OkHttp 5 | Apache-2.0 [K] | Fine; attribution |
| HTTP/3 | Cronet | BSD-style [K] | Fine; attribution |
| Torrent | libtorrent (arvidn) via libtorrent4j | BSD-3 [K] + MIT [V] | Fine; attribution. Bundles Boost (BSL-1.0) and OpenSSL (Apache-2.0) [K] |
| Media extraction | youtubedl-android + yt-dlp | GPL-3.0 wrapper [V]; yt-dlp Unlicense [K]; Python PSF [K] | GPL-3.0 wrapper cannot be linked into a closed app. See 5.3 |
| Media extraction (alt) | NewPipeExtractor | GPL-3.0 [K] | Same problem |
| Mux/convert | FFmpeg (self-built or FFmpegKitNext) | LGPL-2.1+ by default; GPL if `--enable-gpl` (x264, x265) [K]; wrapper LGPL-3.0 [V] | LGPL is usable in a closed app only with dynamic linking, relinkability and notices; GPL builds are not |
| Mux/play (alt) | Media3 (ExoPlayer, Transformer, Muxer) | Apache-2.0 [K] | Fine. Covers playback, HLS/DASH parsing, MP4 muxing and transcoding with platform codecs; no broad format conversion |
| Segmented/multi-protocol (alt) | aria2 | GPL-2.0 [V] | Not linkable in a closed app |
| Browser | Android System WebView | part of OS | Fine |
| Browser (alt) | GeckoView | MPL-2.0 [K] | Usable in closed apps; modified MPL files must be published. Adds roughly 50–80 MB per ABI [K/U] |
| DB | Room / SQLite | Apache-2.0 / public domain [K] | Fine |
| Settings | DataStore | Apache-2.0 [K] | Fine |
| DI | Hilt (Android only) or Koin (KMP) | Apache-2.0 [K] | Fine |
| Async | kotlinx.coroutines / Flow | Apache-2.0 [K] | Fine |
| Background | WorkManager, JobScheduler | Apache-2.0 / OS | Fine |
| Archive | libarchive (BSD) or Apache Commons Compress (Apache-2.0); 7-Zip-JBinding (LGPL + unRAR restriction) | [K] | unRAR licence forbids building a RAR compressor; extraction only |
| DB encryption | SQLCipher community | BSD-style [K] | Fine |

### 5.3 Recommended approach

1. **Kotlin Multiplatform with a shared core, Android-first.** Modules: `engine-core` (pure Kotlin: segmentation scheduler, resume logic, queue, rate limiter, persistence interfaces), `transport-okhttp` (JVM: Android + desktop), `platform-android` (execution hosts, storage back-ends, network binding), `ui` (Compose; start Android-only Compose with adaptive layouts, move to Compose Multiplatform when desktop starts). This keeps the desktop option open at low cost because both targets are JVM.
2. **No Rust/C++ core for HTTP.** Native code only where unavoidable: libtorrent, ffmpeg, optional Cronet.
3. **Room (KMP) + DataStore**, Koin if KMP is adopted (Hilt if Android-only), coroutines/Flow throughout.
4. **Browser:** System WebView by default (zero size, auto-updated). Media sniffing through `shouldInterceptRequest`, `DownloadListener`, and injected scripts. Evaluate GeckoView later as an optional downloadable flavour for extension support, not in the base APK.
5. **Torrent:** libtorrent4j, after confirming a current release and 16 KB-aligned binaries.
6. **Media extraction — licence decision required.** Options:
   - (a) Open-source the whole app under GPL-3.0 and monetise through services/donations (the Seal model).
   - (b) Keep the app closed and ship the extractor as a **separate, optional, GPL-3.0 open-source companion APK** that talks to the main app over a documented IPC/intent interface. This is the common "arm's length" pattern but its GPL sufficiency is a legal question for counsel, not an engineering fact.
   - (c) Write a proprietary extractor framework (generic HLS/DASH/progressive sniffing plus a few site plug-ins). Highest maintenance cost; sites change weekly.
   - Recommended: (c) generic sniffing in the core for the closed app, plus (b) for yt-dlp-class coverage, pending legal review.
7. **Media processing:** Media3 for playback, HLS/DASH download and MP4 muxing first; a self-built LGPL-only FFmpeg (no `--enable-gpl`, dynamically linked, 16 KB aligned) as an optional module for remux/convert. Do not depend on unmaintained FFmpegKit binaries.
8. **Licence hygiene:** generate an OSS notices screen and SBOM in CI; fail the build on any GPL/AGPL dependency in closed modules.

### 5.4 Risks

- GPL contamination through transitive dependencies or copy-pasted code.
- Bundled Python + yt-dlp adds tens of MB and runtime-updated code, which conflicts with "never download executable code" and with target-37 native-loading rules for any native parts.
- libtorrent4j release cadence is unclear from the repo page.
- FFmpeg forks may stall again; owning the build script is the only durable answer.
- Compose Multiplatform desktop has gaps for system tray, native file dialogs, browser integration.

### 5.5 Open questions

- Latest libtorrent4j release date and 16 KB status. [U]
- Does youtubedl-android pass 16 KB alignment and target-37 read-only native loading? [U]
- Licence of FFmpegKitNext and whether it publishes Android build recipes for NDK r28+. [U]
- Counsel's view on option 6(b).
- GeckoView size and whether it supports the request interception needed for media sniffing. [U]

---

## 6. Security and privacy

### 6.1 Verified facts

| Fact | Tag | Source |
|---|---|---|
| Zip path traversal: `java.util.zip` does not sanitise entry names; mitigation is to resolve each entry's canonical path and confirm it stays inside a destination directory that only the app can write, and to extract into an empty directory. | [V] | https://developer.android.com/privacy-and-security/risks/zip-path-traversal |
| Google documents a separate risk class for trusting filenames supplied by another app's `ContentProvider` (the "Dirty Stream" pattern). | [V] (page located; title read) | https://developer.android.com/privacy-and-security/risks/untrustworthy-contentprovider-provided-filename |
| Android 16 hardens against intent redirection by default; Android 15 adds `StrictMode.detectUnsafeIntentLaunch()`. | [V] | https://developer.android.com/about/versions/16/behavior-changes-all ; https://developer.android.com/about/versions/15/behavior-changes-15 |
| Android 17: implicit URI grants on share intents are being removed (Android 18); use explicit `FLAG_GRANT_READ_URI_PERMISSION`. `StrictMode.detectImplicitUriPermissionGrant()` exists. | [V] | https://developer.android.com/about/versions/17/behavior-changes-all |
| Android 17 (target 37): Keystore capped at 50,000 keys per app; `setContentCaptureEnabled(false)` no longer works, use `FLAG_SECURE`; CT on by default. | [V] | behavior-changes-all / behavior-changes-17 |
| Android 14 (target 34) makes `ZipFile`/`ZipInputStream` throw on entries containing `..` or starting with `/`. | [K] — not confirmed on the page read | — |
| Android Keystore keys can be bound to user authentication (biometric/credential) and hardware (StrongBox/TEE); `BiometricPrompt` with a `CryptoObject` ties unlock to a key operation. | [K] | — |
| Jetpack Security (`EncryptedSharedPreferences`/`EncryptedFile`) was deprecated in 2025. | [K] | — |
| ACRA is an open-source crash reporter that can post to a self-hosted back end; Sentry can be self-hosted. | [V] existence via search; licences Apache-2.0 / MIT SDK [K] | https://github.com/ACRA/acra |

### 6.2 Threat model (downloader-specific)

| Threat | Vector | Control |
|---|---|---|
| Path traversal / overwrite | `Content-Disposition`, URL path, torrent file lists, Metalink names, archive entries, names from other apps' providers | One sanitiser for every inbound name: strip separators, `..`, control and bidi-override characters, reserved names, trailing dots/spaces; cap length; resolve canonical path and confirm containment; never write into app-private code or config directories; collision → rename |
| Malicious content | APK, script, macro documents, double extensions (`.pdf.apk`), MIME/extension mismatch | Show true type from magic bytes; warn on executables/APKs; never auto-open or auto-install; optional hash lookup against a reputation service (opt-in, hash only); verify user-supplied checksums |
| Archive bombs | Nested or highly compressed archives | Limits on ratio, total size, entry count and depth; extract to empty private directory, then move |
| MITM / downgrade | HTTP downloads, redirects from HTTPS to HTTP, rogue CAs | HTTPS-first; warn on cleartext and on downgrade redirects; no user CAs by default; checksum verification; signed update manifest |
| SSRF-like local access | Links to `localhost`, RFC 1918 hosts, `file://`, `content://` | Block `file:`/`content:` schemes from web-originated requests; confirm before fetching private-range hosts; local-network permission gate at target 37 |
| WebView compromise | Hostile pages in the built-in browser | No `addJavascriptInterface` on arbitrary origins (use `WebMessageListener` with an origin allow-list [K]); `allowFileAccess=false`, `allowContentAccess=false`, no universal file access; Safe Browsing on; no mixed content; separate WebView data directory/profile for incognito; consider running the browser in its own process; keep downloads' cookies scoped; userscripts are opt-in and sandboxed |
| Intent spoofing / confused deputy | Other apps sending crafted `VIEW`/`SEND` intents or deep links | Minimal exported components; exported entry points only parse and show a confirmation UI; no silent download start from intents; validate every extra; `PendingIntent`s immutable; internal broadcasts explicit and non-exported; providers non-exported with `FileProvider` path allow-lists |
| Credential theft | Site passwords, proxy/FTP credentials, cookies, premium-host tokens | Encrypt with a Keystore-held AES-GCM key (hardware-backed where available); never log; exclude from backups; redact in crash reports |
| Private folder exposure | Shoulder surfing, device borrowed, forensic copy | Per-file streaming encryption with a key wrapped by a Keystore key that requires user authentication; `BiometricPrompt` (Class 3) with device-credential fallback; `FLAG_SECURE`; hide from Recents; files stored in app-private storage; documented consequence: uninstall or biometric reset loses access unless the user exported a recovery key |
| Supply chain | Tampered APKs on mirror sites; malicious plug-ins; runtime-updated extractors | Verified signing + published hashes; no unsigned plug-ins; extractor updates signed and declarative (rules/data) rather than native code where possible |
| Torrent-specific | IP exposure, malicious peers, DHT | VPN-binding option ("only on this network"), encryption preferences, IP filter, clear disclosure that the IP is visible to peers |
| Update channel hijack | DNS/TLS compromise | Manifest signed with an offline key; version monotonicity; signer check before install |

### 6.3 Recommended approach

1. **Permissions:** baseline is `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`, FGS permissions, `RUN_USER_INITIATED_JOBS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`. Opt-in and requested in context only: all-files access, exact alarms, battery-optimisation exemption, `CHANGE_NETWORK_STATE` (multi-network), `REQUEST_INSTALL_PACKAGES` (self-update), `ACCESS_LOCAL_NETWORK`, overlay. Never: SMS, contacts, location, accessibility, device admin.
2. **Privacy by default:** no ads SDK and no analytics in the base build; no account required; history, cookies and credentials stay on device; incognito browser mode; optional cloud backup is end-to-end encrypted.
3. **Crash reporting without tracking:** off by default or asked at first crash; ACRA (or self-hosted Sentry) to our own EU-hosted endpoint; no device identifiers, IP not stored, URLs/filenames/paths scrubbed; user can view the report before sending.
4. **GDPR posture:** short plain-language privacy policy (English and Arabic), data-minimisation statement, contact address, retention periods for crash data and licence records, a data-processing agreement with any payment provider, and an EU representative if EU users are targeted at scale (counsel to confirm).
5. **Assurance:** OWASP MASVS as the checklist; StrictMode VM policies in debug builds; an external penetration test before 1.0 focused on WebView, intents and file handling; a `security.txt` and disclosure policy.

### 6.4 Risks

- The built-in browser enlarges the attack surface more than any other feature.
- Runtime-updated extractor code is hard to reconcile with a strong supply-chain story.
- Biometric-bound keys are invalidated when biometrics change; users will lose "locked folder" content without a recovery path.
- A reputation lookup, even hash-only, is a privacy trade-off.

### 6.5 Open questions

- Confirm Android 14 zip-entry validation behaviour and opt-out. [K → verify]
- WebView process isolation options and multi-profile API availability across WebView versions. [U]
- Which self-hosted crash back end to operate, and where.
- Whether to offer a non-biometric passphrase vault for devices without Class 3 biometrics.

---

## 7. Legal and business

### 7.1 Verified facts

**Copyright / anti-circumvention history**

| Fact | Tag | Source |
|---|---|---|
| October 2020: GitHub removed youtube-dl after an RIAA notice based on DMCA §1201 (anti-circumvention), not on hosted infringing content. Reinstated 16 Nov 2020 after EFF argued the "signature" mechanism is not an effective access control and the test references were fair use (and were removed). GitHub then added expert review and a pre-takedown dispute step for §1201 claims. | [V] | https://www.eff.org/deeplinks/2020/11/github-reinstates-youtube-dl-after-riaas-abuse-dmca |
| Germany: Hamburg Regional Court (2023) and then the Higher Regional Court of Hamburg (reported 27 Nov 2024) held hosting provider Uberspace liable for hosting youtube-dl's website, treating the tool as circumventing YouTube's protection measures; the site went offline in 2023. | [V] | https://torrentfreak.com/court-rejects-appeal-of-youtube-dl-hosting-provider-uberspace-241127/ |
| USA: Yout v. RIAA — the stream-ripper's suit seeking a declaration of legality was dismissed by the district court; appeal argued 9 Feb 2024; still undecided as of 13 Apr 2026; parties filed letters on the Supreme Court's Cox v. Sony ruling (contributory liability turns on intent, shown by inducement or a service tailored to infringement). | [V] | https://www.digitalmusicnews.com/2026/04/13/yout-v-riaa-cox-decision/ |
| March 2022: YouTube Vanced shut down after a cease-and-desist from Google. | [V] (multiple headlines) | https://www.androidauthority.com/youtube-vanced-discontinued-3132147/ |
| Media-downloader apps are generally absent from Google Play because Play policy bars facilitating unauthorised downloading of streaming content; such apps distribute by direct APK. | [V] (secondary source) | https://www.androidheadlines.com/2026/05/beyond-the-app-store-why-the-best-media-downloaders-arent-on-google-play.html |
| 1DM+ is on Google Play (100K+ installs, updated 15 Oct 2026) offering torrents, browser with ad block, userscripts, scheduler, up to 30 parallel downloads. | [V] | https://play.google.com/store/apps/details?id=idm.internet.download.manager.plus |

**Monetisation of comparable products**

| Product | Model | Price | Tag |
|---|---|---|---|
| IDM (Windows) | Paid licence after trial; regional resellers and local payment methods (prepaid cards, Fawry, CashU, mobile-credit transfer, bank transfer) | $24.95 "special price" (list $29.95) on a regional sale page; licence term not stated there | [V] https://www.internetdownloadmanager.com/sale-ps.html |
| IDM | 30-day trial; 1-year vs lifetime tiers | — | [U] |
| 1DM / 1DM+ | Free with ads; separate paid ad-free app | Price not shown on the listing we read | [V] model per listing reviews / [U] price |
| ADM | Free with ads; Pro unlock | Price | [V] "free with ads" https://androidauthority.com/best-android-download-managers-1019918 / [U] price |
| FDM (Android) | Free, ad-free | 0 | [V] same |
| Seal | Free, GPL-3.0, donations | 0 | [V] https://github.com/JunkFood02/Seal |
| JDownloader | Free; bundled offers/affiliate premium-host links | 0 | [K] |
| Typical Android Pro unlock range | one-time roughly $2–$5 | — | [K] |

**Payments from Yemen**

| Fact | Tag | Source |
|---|---|---|
| Paddle lists Yemen among countries where it cannot work with sellers. | [V] | https://www.paddle.com/help/start/intro-to-paddle/which-countries-are-supported-by-paddle |
| Lemon Squeezy: no bank payouts to Yemen, blocks purchases from Yemen, has stopped new sign-ups and states it will shut down on 31 Mar 2027. | [V] | https://docs.lemonsqueezy.com/help/getting-started/supported-countries |
| Google Play merchant registration is available in Yemen. | [V] | https://support.google.com/googleplay/android-developer/answer/9306917 |
| Yemen's banking is split between Aden and Sana'a authorities; after the January 2025 US sanctions on one Yemeni bank and the March 2025 FTO redesignation of the Houthis, foreign banks increasingly reject Yemen-linked payments ("de-risking"); hawala and exchange houses carry much of the flow. | [V] | https://www.merip.org/2026/09/remittances-at-risk-sanctions-war-and-informal-finance-in-yemen/ |
| Stripe and PayPal merchant accounts are not available to Yemen-resident businesses. | [K] | — |
| Payoneer / Wise availability for Yemen residents; legality and practicality of stablecoin acceptance. | [U] | — |

### 7.2 Implications

- The legal risk concentrates in two features: circumventing a site's technical protection (rolling cipher, DRM) and marketing aimed at specific services. Generic HTTP downloading, torrents as a protocol, and capturing unprotected media streams carry lower but non-zero risk.
- Jurisdiction matters: German courts have gone further than GitHub/EFF's US reading. Hosting providers, domain registrars, payment processors and Google's verification registry are all pressure points.
- Being a verified developer makes the developer personally identifiable to complainants.
- Standard merchant-of-record services are closed to a Yemen-resident seller; revenue collection needs its own plan.

### 7.3 Recommended approach

**Legal hygiene (to be confirmed by counsel)**

1. Never touch DRM (Widevine, PlayReady, FairPlay); detect it and say "protected content cannot be downloaded".
2. Keep site-specific extraction out of the closed core (section 5.3 item 6); the core does generic sniffing of what the page itself requests.
3. No third-party brand names, logos or "YouTube downloader" wording in app name, store listings, screenshots or ads. Position as a general download manager.
4. Terms of use: users must have rights to what they download; no inducement language anywhere, including support replies and social posts (the Cox intent standard).
5. Publish a copyright contact and a prompt complaint-handling process. Note that DMCA safe harbours protect hosts of user content; they are not a shield for a tool-maker against §1201 claims, so do not rely on them. [K]
6. Do not host or index content, torrent search, or "popular downloads".
7. Infrastructure resilience: registrar and hosting outside the most plaintiff-friendly forums, mirrored release hosting, and no dependency on a single distribution account.
8. Check export-control and sanctions implications of distributing encryption-containing software and receiving payments (counsel).

**Monetisation**

1. Free core with no ads in the base build. Ads in a downloader's built-in browser are a malware-reputation risk and conflict with section 6.
2. One-time **Pro unlock** (suggested test range $4.99–$9.99, regional pricing) for power features: unlimited parallel downloads/segments beyond a generous free cap, multi-network boost, scheduler rules, private vault, themes, remote control. Optional **supporter tier/donations**.
3. Avoid subscriptions unless a real recurring cost exists (cloud relay, remote-download service).
4. **Licensing:** offline-verifiable licence keys signed with Ed25519 (public key in app), optional online activation with a device limit and generous re-activation; no always-online check; accept that cracks will exist and compete on updates and trust. Server-side value (sync, remote) is the only robust anti-piracy.

**Payment collection options for a Yemen/Middle East developer (ranked by realism; all need verification)**

| Option | Notes |
|---|---|
| Foreign legal entity (e.g. UAE free zone, Türkiye, Estonia e-Residency, US LLC via an agent) + merchant of record or Stripe under that entity | Most scalable; also solves developer-verification organisation identity (D-U-N-S). Needs a lawful resident director/banking arrangement and tax advice. [K] |
| Regional reseller network and local methods, as IDM does (prepaid cards, mobile-credit transfer, Fawry-type cash networks, local wallets, exchange-house transfer), delivering licence keys | Proven by IDM in the region [V]; operationally heavy; good for Arabic-speaking markets |
| Crypto (stablecoins) via a non-custodial gateway or direct wallet, issuing licence keys | Works without banks; narrow buyer base; regulatory and sanctions-screening questions [U] |
| A Play-distributed "licence key" or cut-down companion app using Play Billing (Yemen merchant accounts exist) | Possible in principle [V for merchant availability]; Play policy risk if it unlocks functionality Play forbids [K] |
| Donations platforms (GitHub Sponsors, Open Collective, Ko-fi, Buy Me a Coffee) | Country support for payouts to Yemen is doubtful [U] |
| Trusted partner abroad as licensee/publisher on revenue share | Fast; depends on contract and trust |

### 7.4 Risks

- Cease-and-desist or lawsuit from rights holders or platforms; hosting/registrar/payment de-platforming.
- Developer-verification revocation following complaints.
- Payment accounts frozen through de-risking, even for lawful business.
- Piracy of the Pro build, especially in price-sensitive markets.
- Tax and corporate compliance for a foreign entity.

### 7.5 Open questions

- Outcome of Yout v. RIAA; any 2026 EU/US rulings on stream-ripping tools. [U]
- Any yt-dlp-specific takedowns in 2025–2026. [U]
- Verified current prices for 1DM+, ADM Pro, IDM tiers. [U]
- Which payment and payout rails actually work today for the client's exact location (Aden vs Sana'a matters). [U]
- Counsel's view on the companion-APK structure and on which jurisdiction should publish the app.

---

## 8. Quality

### 8.1 Verified facts

| Fact | Tag | Source |
|---|---|---|
| No authoritative public benchmark suite for Android download managers was found. IDM's "up to 5×" claim is marketing with no published method. | [V] (absence) | https://www.internetdownloadmanager.com/support/segmentation.html |
| FGS timeouts and job quotas can be simulated: `am compat enable FGS_INTRODUCE_TIME_LIMITS`, `device_config ... data_sync_fgs_timeout_duration`, `cmd jobscheduler run -f`, `cmd jobscheduler timeout`, `am set-standby-bucket`, `OVERRIDE_QUOTA_ENFORCEMENT_TO_TOP_STARTED_JOBS` / `..._TO_FGS_JOBS`. | [V] | https://developer.android.com/develop/background-work/services/fgs/timeout ; https://developer.android.com/develop/background-work/background-tasks/uidt ; https://developer.android.com/about/versions/16/behavior-changes-all |
| Android 17 memory limiter can be exercised with `am memory-limiter ...`. | [V] | https://developer.android.com/about/versions/17/behavior-changes-all |
| 16 KB testing: emulator images exist; Pixel 8+ have a developer toggle from Android 15 QPR1; `getconf PAGE_SIZE`. | [V] | https://android-developers.googleblog.com/2025/07/transition-to-16-kb-page-sizes-android-apps-games-android-studio.html |
| Android 16 deprecates `announceForAccessibility`; use pane titles, live regions and `setError`. Predictive back applies to 3-button navigation too. | [V] | https://developer.android.com/about/versions/16/behavior-changes-all |
| Target 37 removes the opt-out from forced resizability on ≥ 600 dp screens: adaptive layouts are mandatory. | [V] | https://developer.android.com/about/versions/17/behavior-changes-17 |
| Developer verification enforcement covers phones and tablets; other form factors are recommended, not enforced, for non-Play distribution. | [V] | https://developer.android.com/developer-verification/guides/faq |
| Google publishes adaptive-app guidance for TV. | [V] (page located) | https://developer.android.com/develop/adaptive-apps/guides/tv/build-adaptive-apps-for-tv |
| TV apps need a leanback launcher intent/banner and full D-pad operability; Wear OS and Android Auto restrict app categories and sideloading; ChromeOS runs Android apps in a container/VM with its own Downloads mapping. | [K] | — |

### 8.2 Proposed performance targets (proposals, not verified benchmarks)

| Metric | Target |
|---|---|
| Throughput vs line capacity (single unthrottled server, Wi-Fi 6, internal storage) | ≥ 95% of an `iperf`/curl baseline up to 1 Gbit/s |
| Engine CPU at 100 MB/s on a mid-range 2023 SoC | < 15% of one big core equivalent |
| Engine memory | < 64 MB for 8 downloads × 8 segments; no per-byte buffering growth |
| Cold start to interactive | < 600 ms on mid-range; < 1.2 s on low-end (2 GB RAM) |
| Resume correctness | 100% byte-exact over 10,000 randomised kill/resume cycles |
| Checkpoint loss after hard kill | ≤ 2 s of data per segment |
| Queue scale | 10,000 history items scroll at 60 fps; 500 queued items without jank |
| Battery | Idle queue: no wake locks; active download on Wi-Fi: within 10% of Chrome for the same file |
| Crash-free sessions | ≥ 99.8%; ANR rate < 0.1% |
| APK size (base, per ABI) | < 25 MB without optional engines |
| Time to recover after network switch | < 3 s to resume all segments |

Benchmark against ADM, 1DM, FDM and Chrome on the same device, network and files; publish the method.

### 8.3 Test strategy

1. **Unit (JVM):** segmentation scheduler, range maths, resume validator matrix (strong/weak ETag, Last-Modified, none, changed length), filename sanitiser (fuzzed), rate limiter, queue state machine. Property-based tests for "any interleaving of pause/kill/resume yields a byte-identical file".
2. **Integration with a fault-injecting origin:** local server (MockWebServer or a custom Ktor/nginx rig) that can drop connections mid-body, stall, throttle, return 200 to a range, wrong `Content-Length`, change ETag mid-download, 429/503 with `Retry-After`, redirect loops, expiring signed URLs, HTTPS→HTTP redirects, gzip on ranges, HTTP/2 GOAWAY. Network shaping with `tc netem` or Toxiproxy: latency, loss, reordering, bandwidth steps, captive portal.
3. **Instrumentation on devices:** execution-host matrix from section 1.3 using the adb switches above; Doze (`dumpsys deviceidle force-idle`), standby buckets, process kill, reboot, Task Manager stop, Wi-Fi↔cellular hand-over, airplane mode, VPN on/off, Data Saver, storage full, SD/OTG removal, permission revocation mid-download, time-zone and clock changes for the scheduler.
4. **Storage matrix:** internal ext4/f2fs, MediaStore, SAF on SD (FAT32, exFAT), USB-OTG, > 4 GiB files, 100,000-file torrents, long and non-ASCII (Arabic, emoji, RTL-override) filenames.
5. **Security tests:** intent fuzzing of exported components, archive traversal/bomb corpus, WebView configuration assertions, MITM proxy runs, static analysis (Android Lint, detekt, MobSF), dependency and licence scanning.
6. **Device matrix (minimum):** Pixel (Android 14, 15, 16, 17; one with 16 KB pages), Samsung One UI (two generations, one foldable, one tablet), Xiaomi/Redmi/POCO HyperOS, Huawei (EMUI/HarmonyOS without GMS), Oppo/realme/OnePlus ColorOS/OxygenOS, vivo, Tecno/Infinix (important in MENA/Africa), a 2 GB-RAM Android Go device on Android 12–13, Chromebook, Android TV / Google TV box, Fire TV if targeted. Use a device farm for breadth and owned devices for long-running soak tests.
7. **Soak and chaos:** 72-hour queue runs per OEM with random kills; daily automated run against real CDNs.
8. **Release gates:** macrobenchmark and baseline profiles for start-up, leak detection, StrictMode clean, 16 KB alignment check, licence scan, reproducible-build check.

### 8.4 Accessibility

- TalkBack labels and state descriptions for every control; progress exposed as range info with throttled live-region announcements (not per-percent spam); no reliance on `announceForAccessibility` (deprecated in 16).
- Touch targets ≥ 48 dp; contrast ≥ 4.5:1; colour never the only state signal; font scale to 200%; reduce-motion respected.
- Full keyboard, D-pad and switch access (also required for TV and Chromebook); visible focus.
- Accessibility Scanner and Compose semantics tests in CI; manual TalkBack pass per release, in Arabic too.

### 8.5 RTL / Arabic localisation

- Arabic as a first-class launch language alongside English; `supportsRtl=true`; start/end everywhere; Compose mirrors layouts automatically but direction-sensitive icons (back, progress arrows) need mirrored variants, while media-playback and progress-bar conventions need a deliberate decision. [K]
- Bidi isolation (`BidiFormatter` / Unicode isolates) around URLs, filenames, paths, speeds and sizes embedded in Arabic sentences; URLs and paths stay LTR.
- Numerals: follow locale default with a user override (Western vs Eastern Arabic digits); locale-aware size/speed/date formatting; Hijri calendar is optional.
- Arabic plural rules (six categories) in resources; no string concatenation.
- Fonts with good Arabic coverage and line height; test truncation and ellipsis in RTL.
- Per-app language (Android 13+ `localeConfig`) [K]; pseudo-locale and RTL-forced runs in CI; native-speaker review.
- Filename sanitiser must neutralise RTL-override characters used to disguise extensions (security overlap).

### 8.6 Form factors

| Form factor | Recommendation |
|---|---|
| Phones | Baseline |
| Tablets / foldables | Material 3 adaptive (list-detail, navigation rail), window size classes, posture awareness, drag-and-drop of links/files, multi-window and multi-instance; mandatory at target 37 |
| Chromebook / desktop windowing | Keyboard shortcuts, mouse/trackpad, context menus, resizable windows; test file paths on ChromeOS |
| Android TV / Google TV | Separate Compose-for-TV UI with D-pad focus, leanback launcher entry, "send link from phone" (QR/local pairing) and remote control via local network (needs local-network permission at target 37); no built-in browser on TV in v1 |
| Wear OS | Companion only: progress tile/notification bridging and pause/resume; no on-watch engine |
| Android Auto / Automotive | Out of scope: download managers are not an allowed app category and there is no user value while driving [K] |

### 8.7 Risks

- OEM diversity makes "works on Pixel" meaningless; soak testing per OEM is expensive but unavoidable.
- Real-world servers behave worse than any mock; keep a corpus of captured misbehaviours.
- RTL bugs in a browser + file-manager UI are numerous and subtle.
- Proposed targets may prove unrealistic on low-end devices; revisit after the first benchmark pass.

### 8.8 Open questions

- Which device farm reaches Huawei/Tecno/Xiaomi hardware affordably from the client's location?
- Is TV in the first release or a later milestone?
- Baseline numbers for ADM/1DM/FDM on our rig (first benchmark task).
- Arabic digit default preference for the target audience.

---

## Appendix A — Items the architect should treat as unverified until tested or re-sourced

1. Android 12+ background-FGS-start exemption list (page not fetched).
2. UIDT persisted-job behaviour after reboot; FGS network access in deep Doze.
3. `StorageManager` allocation APIs, `PackageInstaller` silent-update conditions, `ConnectivityManager`/`Network` binding details — reference pages were too large to read; statements are from long-standing API knowledge.
4. SAF/FUSE performance numbers; sparse-file behaviour on exFAT.
5. Latest versions of OkHttp, libtorrent4j, youtubedl-android; 16 KB compliance of each native dependency.
6. All competitor prices except the single IDM regional price.
7. Android Developer Console eligibility for Yemen; what has happened on devices since 30 Sep 2026; the 2027 global date.
8. Licences marked [K] in section 5 (confirm from each project's LICENSE file during dependency intake).
9. Android 15 TLS 1.0/1.1 statement and Android 14 zip-entry validation.
10. Every payment option for Yemen other than the Paddle and Lemon Squeezy exclusions.

## Appendix B — Primary sources used (all fetched 2026-11-18)

- https://developer.android.com/develop/background-work/services/fgs/timeout
- https://developer.android.com/develop/background-work/services/fgs/service-types
- https://developer.android.com/develop/background-work/background-tasks/uidt
- https://developer.android.com/develop/background-work/background-tasks/data-transfer-options
- https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running
- https://developer.android.com/develop/background-work/services/alarms/schedule
- https://developer.android.com/training/monitoring-device-state/doze-standby
- https://developer.android.com/develop/ui/views/notifications/live-update
- https://developer.android.com/about/versions/15/behavior-changes-15
- https://developer.android.com/about/versions/16/behavior-changes-all
- https://developer.android.com/about/versions/17 , /17/behavior-changes-all , /17/behavior-changes-17
- https://developer.android.com/training/data-storage/manage-all-files
- https://developer.android.com/training/data-storage/shared/media
- https://developer.android.com/training/data-storage/shared/documents-files
- https://source.android.com/docs/core/architecture/android-kernel-file-system-support
- https://developer.android.com/develop/connectivity/cronet
- https://square.github.io/okhttp/changelogs/changelog
- https://github.com/google/cronet-transport-for-okhttp
- https://github.com/aria2/aria2
- https://www.internetdownloadmanager.com/support/segmentation.html
- https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/If-Range
- https://developer.android.com/developer-verification , /guides , /guides/faq
- https://thehackernews.com/2026/06/google-sets-sept-30-deadline-for.html
- https://pinggy.io/amp/blog/f_droid_2_0_android_developer_verification/
- https://support.google.com/googleplay/android-developer/answer/9306917
- https://blog.google/intl/ms-my/company-news/technology/google-launches-enhanced-protection-in-google/
- https://androidauthority.com/android-15-restricted-settings-sideloading-3481098
- https://bayton.org/android/android-minimum-targetsdk-matrix/
- https://android-developers.googleblog.com/2025/07/transition-to-16-kb-page-sizes-android-apps-games-android-studio.html
- https://dontkillmyapp.com/
- https://kotlinlang.org/docs/multiplatform/supported-platforms.html
- https://developer.android.com/kotlin/multiplatform
- https://github.com/aldenml/libtorrent4j
- https://github.com/yausername/youtubedl-android
- https://github.com/JunkFood02/Seal
- https://github.com/arthenica/ffmpeg-kit
- https://www.itpathsolutions.com/ffmpegkit-shutdown-what-to-do-next
- https://developer.android.com/privacy-and-security/risks/zip-path-traversal
- https://www.eff.org/deeplinks/2020/11/github-reinstates-youtube-dl-after-riaas-abuse-dmca
- https://torrentfreak.com/court-rejects-appeal-of-youtube-dl-hosting-provider-uberspace-241127/
- https://www.digitalmusicnews.com/2026/04/13/yout-v-riaa-cox-decision/
- https://www.androidheadlines.com/2026/05/beyond-the-app-store-why-the-best-media-downloaders-arent-on-google-play.html
- https://play.google.com/store/apps/details?id=idm.internet.download.manager.plus
- https://androidauthority.com/best-android-download-managers-1019918
- https://www.internetdownloadmanager.com/sale-ps.html
- https://www.paddle.com/help/start/intro-to-paddle/which-countries-are-supported-by-paddle
- https://docs.lemonsqueezy.com/help/getting-started/supported-countries
- https://www.merip.org/2026/09/remittances-at-risk-sanctions-war-and-informal-finance-in-yemen/

Pages that failed to load or were unreadable: the Android Authority first-wave verification article, the restricted `BOOT_COMPLETED` page, IDM's main purchase page, and the bodies of the `ConnectivityManager`, `StorageManager` and `PackageInstaller.SessionParams` reference pages.
