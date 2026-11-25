# Audit MODULES: how the modules are wired together (D-114)

Branch `audit-modules`, base main 7be4d76. Area: `:app` integration (TorrentWork, StreamsHost, BrowserBridge,
UpdaterWiring, FinishedStreams, PowerFastApp/AppGraph), HostedWork in `:downloads`, the `:torrent` engine
lifecycle, `:updater` wiring and `:discovery` in the probe.

Status words: **FIXED** means compiled-by-review and JVM-tested where a test is given. CI did not run (GitHub
Actions billing block) and nothing here was run on a device or emulator.

| # | Sev | Status | Short |
|---|---|---|---|
| 01 | P0 | FIXED | Torrent session started before the proxy was known (direct connections at app start) |
| 02 | P1 | OPEN (browser team) | Browser goes direct when the proxy cannot be fetched from the main process |
| 03 | P2 | FIXED | Hosted-work callbacks (attach / release / proxy) could run out of order |
| 04 | P2 | FIXED | Magnet metadata fetch (60 s) killed by the 45 s host grace |
| 05 | P2 | FIXED | Finished torrent files could be published twice; record updates lost |
| 06 | P1 | FIXED | A stored proxy that cannot be decrypted became "direct" |
| 07 | P2 | FIXED | Share sheet never offered the app for .torrent files |
| 08 | P2 | OPEN | Disk and database work on the main thread in Application.onCreate (ANR risk) |
| 09 | P2 | OPEN | Torrents waiting for Wi-Fi never resume while the app is in the background |
| 10 | P2 | OPEN (streams team) | Stream jobs ignore host loss (Android 15 dataSync timeout) |
| 11 | P2 | OPEN (browser/streams teams) | Browser hand-off detects manifests by extension only |
| 12 | P2 | OPEN (discovery team) | Discovery blocks manifests and .torrent as "not in this build"; its failures are silent |
| 13 | P3 | OPEN | A torrent without resume data is never restored and cannot be resumed |
| 14 | P3 | OPEN | Browser bridge: HandlerThread/scope never closed; binding death not handled |
| 15 | P3 | OPEN | Library modules use English as the default `values/`, the app uses Arabic |
| 16 | P3 | OPEN | Watched folder runs only while a session runs; "handled" set trimmed arbitrarily |
| 17 | P3 | OPEN | Updater init failure hides the update settings with no trace |
| 18 | P3 | OPEN | Turning torrents back on in settings does nothing until the next action |

Count: P0 1 (fixed 1) · P1 2 (fixed 1, open 1) · P2 9 (fixed 4, open 5) · P3 6 (open 6).

---

## 01 · P0 · Torrent session started before the proxy was known (FIXED)
`app/.../integration/TorrentWork.kt:53-63` (init → `ensureRunning()` → `engine.start()`), `downloads/.../DownloadsRuntime.kt:78-85`.
At app start TorrentWork's `init` calls `ensureRunning()` when torrents exist. That reaches `engine.start()` →
`reconcile()` with `proxyState == null` → `ProxyPlan.Direct`, and the session restores and resumes every torrent
directly. Settings.proxy was delivered by another coroutine (`registerWork` → `onProxy(settingsNow().proxy)`) that
has to read the database first, so it usually lost the race. Peers, trackers and DHT saw the real address until
the proxy arrived, which breaks ADR-019 SR-7 ("nothing is ever sent directly for a moment"). A UI call in that window did the same.
**Fix:** TorrentWork keeps a `proxyKnown` deferred, completed by the first `onProxy`. `ensureRunning` waits up to
10 s for it and otherwise does not start (fail-closed: the call reports NOT_STARTED). `onHostAttached` does not
start without it. `onProxy` starts the session when a host is already attached. The runtime delivers the proxy
before the attach (see 03).

## 02 · P1 · Browser goes direct when the proxy setting cannot be fetched (OPEN, browser team)
`browser/.../ui/BrowserController.kt:136-140`: `withTimeoutOrNull(3000) { try { api.settings.first().proxy } catch (e: Exception) { null } }`.
A timeout, a bridge error, or `downloads == null` (the `return`) all count as "no proxy". `engine.setProxy(null)` then
clears the WebView override, and ad-block lists are fetched directly. A cold main process with a big database
can easily take more than 3 s (see 08).
**Fix (suggested):** treat a failure as "unknown": keep the WebView fail-closed (`failClosed = true`, block loads)
and retry. Only an answered `null` means direct. Also re-read the proxy when the browser comes back to the
foreground, so a proxy changed in the main app takes effect.

## 03 · P2 · Hosted-work callbacks could run out of order (FIXED)
`DownloadsRuntime.kt` `worksAttached`/`worksReleased`/`onSettingsChanged`/`registerWork`: every callback was a separate
`scope.launch` on Dispatchers.IO, so nothing kept them in order. On a "released then attached again" (Android 15
dataSync timeout handing over to a job, a service restart) the release could run last, which stopped the torrent
session while a host was attached. Nothing restarted it, because the host was already "ready". Two quick proxy
changes could leave the older proxy in the engine.
**Fix:** new `SerialRunner` (`downloads/.../SerialRunner.kt`) runs these callbacks one after another, in order.
A failing callback does not block the ones after it. Test: `ModulesAuditTest.serialRunnerKeepsOrderAndSurvivesFailures`.

## 04 · P2 · Magnet metadata fetch killed by the host grace (FIXED)
`TorrentWork.kt` `pin()` (GRACE_MS 45 s) against `TorrentApi.inspect(metadataTimeoutSeconds = 60)`. During
`fetchMagnet`, `hasActiveWork` is false. After 45 s `needsHost` dropped, the scheduler released the host, and
`onHostReleased`/the pin timer stopped the session in the middle of the fetch. Magnets that need 45–60 s
always failed when nothing else was downloading.
**Fix:** an in-flight counter around every HostedTorrentApi call. The pin timer and `onHostReleased` keep the
session while a call runs, and the grace time starts again when the call ends.

## 05 · P2 · Finished torrent files could be published twice; record updates lost (FIXED)
`torrent/.../engine/TorrentEngine.kt` `onFinished`. TORRENT_FINISHED arrives again on every session start (files
checked), after a recheck, and after a rebuild (proxy or interface change). Remove-keeping-data publishes too.
Passes ran at the same time on Dispatchers.IO. A second pass during a long copy saw the same unpublished files and
published them again ("name (2)" in Download/PowerFast). The record was rewritten from a copy taken before the copy,
so a pause or limit change made meanwhile was lost. One failing file also lost the URIs of the files already
published, which were then published again on the next pass.
**Fix:** a Mutex around the whole pass. The record is updated on the `lt` thread from the latest copy after each
file. If the torrent was removed with its data during the copy, the new copy is unpublished. The error is kept
only for the files that failed.

## 06 · P1 · A stored proxy that cannot be decrypted became "direct" (FIXED)
`DownloadsRuntime.loadSettings` and `DownloadsApiImpl.settings`: `SecretBox.decrypt(e?.proxyCipher) ?: memoryProxy`.
A Keystore key that was lost or is unusable gives null, and null means direct for HTTP downloads, the torrent
session, the updater and the browser. A proxy saved while the Keystore was unusable was kept in memory only and
was gone (direct) after the next restart.
**Fix:** `downloads/.../ProxySecret.kt`. An undecryptable cipher, or the new `MEMORY_ONLY` marker after a restart,
reads as `unreadable://stored-proxy-cannot-be-read`. Every consumer refuses that value: core ProxySpec, torrent
ProxyPlan, updater ProxySpec and the WebView override. The user sees it in Settings and enters the proxy again or
clears it. The named proxy list already fails closed (MissingProxyException). Tests: `ModulesAuditTest` (6 cases).

## 07 · P2 · Share sheet never offered the app for .torrent files (FIXED)
`app/src/main/AndroidManifest.xml`: the type filter listed `ACTION_SEND` together with `scheme content/file`.
ACTION_SEND has no data URI (the file is in EXTRA_STREAM), and a filter that names schemes never matches an intent
without one. **Fix:** a separate SEND filter with only `mimeType application/x-bittorrent`.
`IncomingCapture` already handles it.

## 08 · P2 · Disk and database work on the main thread at start-up (OPEN)
`PowerFastApp.onCreate` → `Downloads.api()` → `DownloadsRuntime` constructor: `DownloadsDatabase.openWithRecovery`
runs `PRAGMA quick_check` and opens the database writable with migrations and a `SELECT COUNT(*)`
(`db/DownloadsDatabase.kt:102-111`), then reads OverrideStore prefs. `TorrentWork` → `TorrentEngine` constructor:
`store.cleanTemp()` plus reading every record file, `getExternalFilesDir`. `StreamsHost`: two SharedPreferences
reads and `mkdirs`. A fresh install is fast, but a large `main.db` (event_log) can bring a cold start close to
an ANR, and the same path runs for every receiver or job that starts the process.
**Fix (suggested):** open the database on the runtime's `pf-scheduler` thread behind a facade whose flows and
suspend calls wait for it. Measure first with StrictMode on the emulator (D-103).

## 09 · P2 · Torrents waiting for Wi-Fi never resume in the background (OPEN)
`TorrentWork.pin` timer → `engine.stop()` when there is no host and no active work. A session in WAITING_NETWORK
(Wi-Fi-only rule on mobile data, or offline) has no active work, so 45 s after start it is stopped:
`wanted = false` and the NetworkWatcher is unregistered. When Wi-Fi comes back nothing starts the session until
the user opens the app and acts, or HTTP work brings a host.
**Fix (suggested):** when stopping with runnable torrents in WAITING_NETWORK, schedule a JobScheduler wake with the
network constraint (like `HostManager.scheduleWake`) whose start calls `ensureRunning()`.

## 10 · P2 · Stream jobs ignore host loss (OPEN, streams team)
`StreamsHost.hostedWork.onHostReleased {}`: when the host goes away (the Android 15 dataSync limit, or a job
stopped), stream jobs keep running in a process with no foreground service and can be killed in the middle of a
segment. They resume after restart from the journal, but the user sees no "continue" path for them.
**Suggested:** pause the running jobs on release and resume them on attach (the request store already records pause state).

## 11 · P2 · Browser hand-off detects manifests by extension only (OPEN, browser/streams teams)
`BrowserBridge.kt:145` `StreamHandoff.isManifest(url, null)`: the ADD message carries no MIME type, so an HLS/DASH
URL without `.m3u8`/`.mpd` (common for CDNs and tokenised URLs) goes to the HTTP queue, where discovery refuses it
(see 12). **Suggested:** send the detected MIME type in the bundle (`K_MIME`) and pass it to `isManifest`.

## 12 · P2 · Discovery blocks manifests and .torrent; its failures are silent (OPEN, discovery team)
`downloads/.../engine/Discovery.kt:80-84`: any selection other than `core.http-segmented` becomes
"needs X, not in this build". `BuiltInAdapters` has no descriptor for `:streams` or `:torrent`, and the HTTP adapter
lists `streaming-manifest` as unsuitable. So a manifest reached through the HTTP path fails as unsupported,
although the streams engine is in the APK. Nothing routes it to the picker. `Discovery.run` turns every exception
into "no verdict" and logs nothing (`catch (e: Exception) { null }`), so an identification bug is invisible in the
event log. **Suggested:** register the R1b engines as adapters and route the verdict (streams → picker, torrent
file → torrent dialog), and log a DISCOVERY_FAILED event.

## 13 · P3 · Torrent without resume data is never restored (OPEN)
`TorrentEngine.restoreAll`: `store.readResume(id) ?: continue`. If the process dies between `add()` and the first
SAVE_RESUME_DATA alert, the record stays, shown PAUSED. Resume throws NOT_STARTED, adding it again gives
DUPLICATE, and only Remove works. **Suggested:** keep the magnet URI or .torrent bytes in the record and re-add from them.

## 14 · P3 · Browser bridge lifecycle (OPEN)
`BrowserBridgeService` never quits its HandlerThread or cancels its scope in `onDestroy` (a thread leaks each time
the service is created). `BrowserBridgeClient` ignores `onBindingDied`/`onNullBinding`, so after a binding death
every call waits the full 30 s timeout.

## 15 · P3 · Default language of module strings (OPEN)
`:torrent`, `:streams`, `:browser` and `:downloads` have English in `values/` and Arabic in `values-ar/`. `:app` has
Arabic in `values/` (D-110). With a device language other than ar/en, the screens mix Arabic (app) and English
(modules). Keys match in every module, so there is no crash.

## 16 · P3 · Watched folder (OPEN)
`WatchFolderScanner` runs only between `engine.start()` and `stop()`, so with no active torrent and no host the
folder is not scanned. Its `handled` set is trimmed with `toList().takeLast(2000)` on an unordered Set (it may drop
recent keys, and those files are then added again → DUPLICATE, which is harmless).

## 17 · P3 · Updater init failure is invisible (OPEN)
`PowerFastApp.onCreate`: `runCatching { AppUpdater.init(this) }` discards the error. The settings row and sheet then
return early (`Updater.peek() ?: return`) and the user just sees no update section.

## 18 · P3 · Re-enabling torrents (OPEN)
`TorrentEngine.updateSettings` reconciles only `if (wanted)`. Turning torrents back on while no session is wanted
starts nothing until the next torrent action.

---

## Checked and found sound
- Engines are built once, in the main process only (`:browser` returns early in `PowerFastApp.onCreate`).
  `AppGraph` is set in `Application.onCreate`, before any service, receiver or job of the main process runs.
- `BrowserBridgeService` is not exported, and every message is checked against our own uid. The stream hand-off token is random.
- `InstallStatusReceiver`: explicit intent, mutable PendingIntent only for the system status extras. The update notification opens the sheet (cold and warm start).
- The updater proxy is fail-closed (`currentProxy` throws when the setting cannot be read). Manifest and APK work runs on IO.
- Torrent proxy refusal (`ProxyPlan.Refused` → REFUSED, `verify()` after start) and the rebuild on a proxy or binding change are correct once the proxy is delivered (01).
- String keys match between values, values-ar and values-en in every module.
