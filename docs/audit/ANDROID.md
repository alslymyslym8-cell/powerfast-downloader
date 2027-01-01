# Audit — ANDROID (platform wiring)

Scope: every AndroidManifest.xml (app, downloads, updater, browser, torrent, streams; read as the merged manifest),
`PowerFastApp` start-up in the main and `:browser` processes, every Service, Receiver, Activity, JobService and Provider
compared with its code, runtime permissions, intent filters, PendingIntents, notification channels, FileProvider, backup
rules, R8, minSdk 26 API guards, 16 KB pages and locale config. Base: main 7be4d76.

Status: compiled and JVM-tested only. **CI did not run (GitHub Actions billing block from ~03:12Z).** Nothing here
has been tried on a device or an emulator.

Severity: P0 = crash, data loss or security; P1 = feature broken; P2 = degraded; P3 = minor.

## Findings

### ANDROID-1 (P1, FIXED) — sharing a .torrent file never offers PowerFast
`app/src/main/AndroidManifest.xml` (old lines 154–162): one filter held both `VIEW` and `SEND` with
`<data android:scheme="content"/><data android:scheme="file"/>` and `mimeType="application/x-bittorrent"`.
A share-sheet `SEND` intent has no data URI (the file is in `EXTRA_STREAM`/ClipData). `IntentFilter.matchData`
rejects a data-less intent when the filter lists schemes: it checks `schemes.contains("")`, which is false. So the
share sheet never listed the app for .torrent files. `IncomingCapture` already handled `SEND` with `EXTRA_STREAM`,
but the intent never reached it.
Fix: separate `SEND` filter with only the MIME type and no scheme. `VIEW` keeps the content/file schemes.

### ANDROID-2 (P0 security, FIXED) — device-to-device transfer copied main.db, so the proxy fails open on the new phone
`app/src/main/AndroidManifest.xml:14` had `allowBackup="false"` and no `dataExtractionRules`. For targetSdk 31+,
Android's docs say `allowBackup="false"` "doesn't disable device-to-device transfers" on some devices. main.db holds
the proxy and the login headers sealed with an Android Keystore key (`SecretBox`), and that key never leaves the
device. On the new phone `SecretBox.decrypt` returns null. `DownloadsRuntime.kt:239` and `DownloadsApiImpl.kt:61`
then read the proxy as `null`, which means **no proxy**: traffic goes out directly, against ADR-019 fail-closed.
Logins fail without any message. The WebView cookies in `:browser` would be copied too.
Fix: `res/xml/data_extraction_rules.xml` excludes every domain from both cloud backup and device transfer.
**For the engine/downloads team:** the same fail-open happens on one device if the Keystore key is lost (for
example after some lock-screen resets). A `proxyCipher` that is present but cannot be decrypted should block
network work until the user sets the proxy again. It must not mean "no proxy".

### ANDROID-3 (P2, OPEN) — database opened and integrity-checked on the main thread at every cold start
`DownloadsRuntime` constructor → `DownloadsDatabase.openWithRecovery` (`db/DownloadsDatabase.kt:102–119`): runs
`check(file)` (open + `PRAGMA quick_check`), the migration and `SELECT COUNT(*)`. It is reached from
`PowerFastApp.onCreate` (`Downloads.api(this)`), `BootReceiver`, `ScheduleAlarmReceiver`,
`NotificationActionReceiver` and the job services, all on the main thread. A large queue, the event log or a
v1→v2 migration can cause an ANR at launch or in a receiver (10 s broadcast limit). The class KDoc says "Nothing
here touches the database on the caller's thread", which is not true for the open.
Suggested fix (downloads team): open lazily on the `brain` dispatcher and let `api` suspend until it is ready.
Not changed here: it changes the module's start-up contract.

### ANDROID-4 (P2, FIXED) — StreamMergeService could crash the process when startForeground is refused
`streams/.../service/StreamMergeService.kt:72`: `startForeground` was not guarded. On Android 15, once the
mediaProcessing budget is used up (or the type is refused), `startForeground` throws
`ForegroundServiceStartNotAllowedException` and the main process (downloads included) crashes. The caller
(`ForegroundMergeHost`) already falls back to merging inline.
Fix: try/catch, log, `stopSelf()`.

### ANDROID-5 (P3, FIXED) — reopening from Recents replays the old share, magnet or stream intent
`MainActivity.onCreate` handled `intent` whenever `savedInstanceState == null`. After the user backs out and
reopens from Recents, the system re-delivers the task's first intent with `FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY`.
The add or torrent sheet then reopened with an old link.
Fix: skip intents launched from history.

### ANDROID-6 (P3, FIXED) — browser→main bridge never rebinds after the binding dies
`integration/BrowserBridge.kt`: `onBindingDied` (API 28+, for example after an app update while `:browser` lives)
was not handled. `bound` stayed true, so every later probe or add waited 30 s and failed until the browser
process restarted.
Fix: `onBindingDied` fails the pending calls, unbinds and clears `bound`, so the next call binds again.

### ANDROID-7 (P3, OPEN) — per-app language not applied in `:browser` and in notifications below Android 13
The browser (`BrowserActivity`, `ComponentActivity`) and the Overlay settings screen are not `AppCompatActivity`, and
the notifications use the application context. Below API 33 the language chosen in the app (AppCompat
`setApplicationLocales`) does not reach them: they follow the system language. On 13+ the system applies it everywhere.

### ANDROID-8 (P3, OPEN) — file:// .torrent links on Android 10+
The `file` scheme filters (`AndroidManifest.xml`, .torrent filters) accept `file://` paths. On API 29+ the app has
no read access to shared storage, so `TorrentEngine.kt:729` (`openInputStream`) fails. The error comes from the
torrent add dialog. This only affects old file managers and is harmless; noted for completeness.

### ANDROID-9 (P3, OPEN) — no release build or lint in CI
`isMinifyEnabled = false` for release (`app/build.gradle.kts:46`). R8 cannot break a release build today. Consumer
rules exist for :downloads (Room) and :torrent (libtorrent4j JNI). :streams (Media3), :browser (Room) and :updater
have none, so turning R8 on later needs keep rules first. CI never ran `assembleRelease` or lint on the merged
manifest. A CI step was added (end of the build job): `:app:assembleRelease` plus `:app:lintDebug` with
`checkDependencies = true`, with the NewApi, manifest and permission findings printed to the log. **It has not run yet
(billing block).** Once CI runs, read that step's log: any `NewApi` there is a real crash on API 26–xx.

## Checked and found correct (no change)
- FGS: DownloadsService `dataSync` + `FOREGROUND_SERVICE_DATA_SYNC`. StreamMergeService `dataSync|mediaProcessing`
  + both permissions, type chosen by API level. OverlayService is a plain started service (not FGS). Android 15
  `onTimeout(int,int)` is implemented in both FGS and stops in time. The background-start refusal is caught and
  falls back to a JobScheduler job (`HostManager`). Android 15 BOOT_COMPLETED → no dataSync start (`fromBoot`).
  `MY_PACKAGE_REPLACED` is exempt. Restarts of the sticky service from the background are caught.
- Android 14 user-initiated job: `RUN_USER_INITIATED_JOBS` declared, network constraint set, `setNotification`
  called in `onStartJob`, scheduled only while visible.
- Receivers are all `exported=false`. System broadcasts (BOOT_COMPLETED, SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
  and own PendingIntents still reach them. No dynamic `registerReceiver` (so no Android 14 flag crash).
- PendingIntents: all `FLAG_IMMUTABLE`, except the PackageInstaller status one, which must be MUTABLE and is explicit
  (component + package), so it is allowed at targetSdk 34+.
- Notification channels are created before every post (`Notifier.ensureChannels` is called in each builder; updater
  and streams create theirs on post). POST_NOTIFICATIONS is asked on 13+ with a rationale. WRITE_EXTERNAL_STORAGE is
  asked on 26–28 only (maxSdk 28). Exact alarms are checked and the grant screen is offered. Overlay and "install
  unknown apps" go through the system settings screens.
- FileProvider `${applicationId}.powerfast.downloads` = `Publisher.authority`. The path `Download/PowerFast/` matches
  `publicDirLegacy()`. The provider is used only on 26–28.
- Processes: `PowerFastApp` returns early in `:browser`, and nothing in `:browser` touches `AppGraph`, Room main.db or
  the engines. The browser module does not depend on :downloads. The `:browser` WebView data dir has a suffix (API 28+),
  and the main process does not use WebView. Browser prefs and browser DB are used only in `:browser`, and overlay
  prefs only in the main process, so no SharedPreferences is shared across processes.
- Intents: share text → magnet first, then http link → add sheet. VIEW http(s) by MIME type or extension → add sheet.
  magnet: → torrent dialog. Launcher shortcut `ACTION_ADD` → add sheet. Browser hand-off `PICK_STREAM` (random token,
  in memory) → quality picker. singleTask `onNewIntent` → `setIntent` + handle. Updater notification extra → update sheet.
  The Android 16 "explicit intents must match filters" rule is opt-in (`intentMatchingFlags`), only applies across apps,
  and is not set.
- Strings: every key in `values/` exists in `values-ar/` (and `values-en/` where present) for all modules.
  `locales_config` = ar, en.
- minSdk 26: version-gated calls checked by hand (getProcessName 28, setDataDirectorySuffix 28, FGS types 29,
  canScheduleExactAlarms 31, stopReason 31, UIDT 34, MediaStore.Downloads 29). In the pure-JVM modules: no JDK 9+
  collection/stream/IO APIs found (java.time is API 26). A full NewApi pass still needs the lint step (ANDROID-9).
- Android 16 (targetSdk 36): predictive back. The app uses Compose `BackHandler` only, with no `onBackPressed` or
  KEYCODE_BACK. Edge-to-edge: both activities pad with `safeDrawingPadding` or `enableEdgeToEdge`.
- 16 KB: `jniLibs.useLegacyPackaging = false`, and the CI zipalign + ELF checks exist.

## For other teams / lead
- Engine/downloads: proxy fail-open when `proxyCipher` cannot be decrypted (see ANDROID-2). Main-thread DB open
  (ANDROID-3).
- CI on main: the job "Publish test APKs (direct download link)" failed on run 45537920340 (7be4d76). Build and licence
  jobs were green.
