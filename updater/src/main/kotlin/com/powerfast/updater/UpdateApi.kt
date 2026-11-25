package com.powerfast.updater

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/** Public surface of the self-updater. One instance per process (see `Updater` in the android package). */
interface UpdateApi {
    val state: StateFlow<UpdateState>
    val settings: UpdateSettings

    /** Official download page shown when a source is unreachable or the install is refused (FR-302). */
    val downloadPageUrl: String?

    /**
     * Checks now. [manual] = the user asked: ignores the staged rollout and a skipped version.
     * Does nothing while a download, verification or install is running.
     */
    suspend fun checkNow(manual: Boolean = true): UpdateState

    /** Periodic entry point: runs [checkNow] only when [CheckPolicy] allows (enabled, Wi-Fi rule, interval). */
    suspend fun checkIfDue(): UpdateState

    /**
     * Downloads (resuming a partial file) and verifies the available release. On a metered network nothing
     * is fetched unless [allowMetered] — the state stays [UpdateState.Available] with `metered = true`.
     * Cancel the calling coroutine to stop; the partial file is kept.
     */
    suspend fun download(allowMetered: Boolean = false): UpdateState

    /**
     * Opens the system installer for the verified APK (user action). The file is verified again first.
     * Further progress arrives through [state] ([UpdateState.Installing] → the process is replaced on
     * success, or [UpdateState.Failed] with the kept APK on a refusal).
     */
    suspend fun install(): UpdateState

    /** The user chose "not now": back to idle; files are kept. */
    fun dismiss()

    /** Do not offer this version again on periodic checks ("check now" still shows it). */
    fun skipAvailableVersion()

    /** Called by the installer status receiver. */
    fun onInstallerStatus(status: Int, message: String?)

    /** Deletes update files that are no longer needed (call once at app start). */
    fun cleanUp()
}

/** Minimal key-value persistence (SharedPreferences on Android, a map in tests). */
interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String?)
}

class UpdateSettings(private val store: KeyValueStore) {
    /** FR-294: "The updater checks only when the user enabled it" — off until the user turns it on. */
    var autoCheckEnabled: Boolean
        get() = store.get("autoCheck") == "1"
        set(v) = store.put("autoCheck", if (v) "1" else "0")

    /** Periodic checks and downloads on unmetered networks only (default on). */
    var wifiOnly: Boolean
        get() = store.get("wifiOnly") != "0"
        set(v) = store.put("wifiOnly", if (v) "1" else "0")

    var channel: String
        get() = store.get("channel") ?: Channels.STABLE
        set(v) = store.put("channel", v.lowercase())

    var lastCheckAtMs: Long
        get() = store.get("lastCheckAt")?.toLongOrNull() ?: 0
        set(v) = store.put("lastCheckAt", v.toString())

    var skippedVersionCode: Long
        get() = store.get("skipped")?.toLongOrNull() ?: 0
        set(v) = store.put("skipped", v.toString())

    /** Random, local only; used for the rollout bucket. Never sent to any server. */
    val installId: String
        get() = store.get("installId") ?: UUID.randomUUID().toString().also { store.put("installId", it) }
}

/** Platform facts the controller needs; `AndroidPlatform` implements it, tests fake it. */
interface UpdaterPlatform {
    fun installedApp(): InstalledApp
    fun inspectApk(file: File): ApkInfo?
    fun isOnline(): Boolean
    fun isMetered(): Boolean
    fun canRequestPackageInstalls(): Boolean
    fun nowMs(): Long = System.currentTimeMillis()
}

/** Hands a verified APK to the system installer. Results come back through [UpdateApi.onInstallerStatus]. */
fun interface ApkInstaller {
    @Throws(IOException::class)
    fun install(apk: File, release: UpdateRelease)
}

class UpdateController(
    private val source: ManifestSource,
    private val downloader: ApkDownloader,
    private val installer: ApkInstaller,
    private val platform: UpdaterPlatform,
    store: KeyValueStore,
    /** Private directory for the APK and its partial file (for example `filesDir/updates`). */
    private val updatesDir: File,
    override val downloadPageUrl: String? = null,
    private val checkIntervalMs: Long = CheckPolicy.DEFAULT_INTERVAL_MS,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : UpdateApi {

    override val settings = UpdateSettings(store)
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val state: StateFlow<UpdateState> = _state.asStateFlow()
    private val work = Mutex()

    private fun dispatch(e: UpdateEvent): UpdateState {
        while (true) {
            val old = _state.value
            val new = UpdateStateMachine.reduce(old, e)
            if (_state.compareAndSet(old, new)) return new
        }
    }

    fun apkFile(versionCode: Long) = File(updatesDir, "update-$versionCode.apk")
    fun partFile(versionCode: Long) = File(updatesDir, "update-$versionCode.apk.part")

    override suspend fun checkNow(manual: Boolean): UpdateState {
        if (!work.tryLock()) return _state.value
        try {
            if (dispatch(UpdateEvent.CheckStarted) !is UpdateState.Checking) return _state.value
            val event = withContext(io) { runCheck(manual) }
            return dispatch(event)
        } catch (e: CancellationException) {
            dispatch(UpdateEvent.CheckFailed(UpdateError.SOURCE_UNREACHABLE, "cancelled"))
            dispatch(UpdateEvent.Dismissed)
            throw e
        } finally {
            work.unlock()
        }
    }

    private fun runCheck(manual: Boolean): UpdateEvent {
        val manifest = try {
            source.fetch()
        } catch (e: ManifestException) {
            return UpdateEvent.CheckFailed(UpdateError.MANIFEST_INVALID, e.reason.name)
        } catch (e: IOException) {
            return UpdateEvent.CheckFailed(UpdateError.SOURCE_UNREACHABLE, e.javaClass.simpleName)
        }
        settings.lastCheckAtMs = platform.nowMs()
        val installed = platform.installedApp()
        val selection = UpdateSelector.select(manifest, installed, settings.channel, settings.installId, manual, settings.skippedVersionCode)
        return when (selection) {
            is Selection.None -> {
                deleteAllExcept(null)
                UpdateEvent.NoUpdate(selection.reason)
            }
            is Selection.Update -> {
                val release = selection.release
                deleteAllExcept(release.versionCode)
                val apk = apkFile(release.versionCode)
                if (apk.isFile) {
                    // A finished file from an earlier run: offer it only if it still passes every check.
                    if (ApkVerifier.verify(apk, release, installed, platform::inspectApk) == null) {
                        return UpdateEvent.FoundVerified(release, apk.absolutePath)
                    }
                    apk.delete()
                }
                val part = partFile(release.versionCode)
                val partial = when (ResumePlan.plan(if (part.isFile) part.length() else 0, release.apk.sizeBytes)) {
                    is ResumePlan.Action.Resume, ResumePlan.Action.AlreadyComplete -> part.length()
                    ResumePlan.Action.StartFresh -> { part.delete(); 0L }
                }
                UpdateEvent.Found(release, platform.isMetered(), partial)
            }
        }
    }

    override suspend fun checkIfDue(): UpdateState {
        val decision = CheckPolicy.decide(
            enabled = settings.autoCheckEnabled,
            wifiOnly = settings.wifiOnly,
            online = platform.isOnline(),
            metered = platform.isMetered(),
            lastCheckAtMs = settings.lastCheckAtMs,
            nowMs = platform.nowMs(),
            intervalMs = checkIntervalMs,
        )
        return if (decision == CheckPolicy.Decision.RUN) checkNow(manual = false) else _state.value
    }

    override suspend fun download(allowMetered: Boolean): UpdateState {
        if (!work.tryLock()) return _state.value
        try {
            val release = when (val s = _state.value) {
                is UpdateState.Available -> s.release
                is UpdateState.Failed -> if (s.release != null && s.apkPath == null) s.release else return s
                else -> return s
            }
            val metered = platform.isMetered()
            if (metered && !allowMetered) {
                // ADR-015 item 5: nothing is fetched on a metered network without the user's say.
                val s = _state.value
                if (s is UpdateState.Available && !s.metered) _state.compareAndSet(s, s.copy(metered = true))
                return _state.value
            }
            val apk = apkFile(release.versionCode)
            val part = partFile(release.versionCode)
            updatesDir.mkdirs()
            val have = if (part.isFile) part.length() else 0L
            val need = (release.apk.sizeBytes - have).coerceAtLeast(0)
            if (updatesDir.usableSpace in 1 until need + SPACE_MARGIN_BYTES) {
                dispatch(UpdateEvent.DownloadStarted)
                return dispatch(UpdateEvent.DownloadFailed(UpdateError.NO_SPACE))
            }
            if (dispatch(UpdateEvent.DownloadStarted) !is UpdateState.Downloading) return _state.value
            try {
                withContext(io) {
                    downloader.download(
                        ApkDownloadRequest(release.apk.allUrls, apk, part, release.apk.sizeBytes, release.apk.sha256, release.versionCode, allowMetered),
                    ) { done, total -> dispatch(UpdateEvent.Progress(done, total)) }
                }
            } catch (e: CancellationException) {
                dispatch(UpdateEvent.DownloadStopped(if (part.isFile) part.length() else 0, metered))
                throw e
            } catch (e: DownloadException) {
                if (e.error.discardsFile) { part.delete(); apk.delete() }
                return dispatch(UpdateEvent.DownloadFailed(e.error, e.message))
            } catch (e: IOException) {
                return dispatch(UpdateEvent.DownloadFailed(UpdateError.DOWNLOAD_FAILED, e.javaClass.simpleName))
            }
            dispatch(UpdateEvent.VerifyStarted)
            val error = withContext(io) { ApkVerifier.verify(apk, release, platform.installedApp(), platform::inspectApk) }
            if (error != null) {
                // Never keep or offer a file that failed a check.
                apk.delete()
                part.delete()
                return dispatch(UpdateEvent.VerifyFailed(error))
            }
            return dispatch(UpdateEvent.Verified(apk.absolutePath))
        } finally {
            work.unlock()
        }
    }

    override suspend fun install(): UpdateState {
        if (!work.tryLock()) return _state.value
        try {
            val (release, path) = when (val s = _state.value) {
                is UpdateState.ReadyToInstall -> s.release to s.apkPath
                is UpdateState.NeedsInstallPermission -> s.release to s.apkPath
                is UpdateState.Failed -> if (s.release != null && s.apkPath != null) s.release to s.apkPath else return s
                else -> return s
            }
            val apk = File(path)
            // Verify again right before the installer: the file must still be the one that was checked.
            val error = withContext(io) { ApkVerifier.verify(apk, release, platform.installedApp(), platform::inspectApk) }
            if (error != null) {
                apk.delete()
                return dispatch(UpdateEvent.VerifyFailed(error))
            }
            if (!platform.canRequestPackageInstalls()) return dispatch(UpdateEvent.PermissionNeeded)
            if (dispatch(UpdateEvent.InstallStarted) !is UpdateState.Installing) return _state.value
            try {
                withContext(io) { installer.install(apk, release) }
            } catch (e: IOException) {
                return dispatch(UpdateEvent.InstallFailed(UpdateError.INSTALL_FAILED, e.javaClass.simpleName))
            } catch (e: SecurityException) {
                return dispatch(UpdateEvent.InstallFailed(UpdateError.INSTALL_BLOCKED, e.javaClass.simpleName))
            } catch (e: IllegalStateException) {
                return dispatch(UpdateEvent.InstallFailed(UpdateError.INSTALL_FAILED, e.javaClass.simpleName))
            }
            return _state.value
        } finally {
            work.unlock()
        }
    }

    override fun onInstallerStatus(status: Int, message: String?) {
        dispatch(InstallStatus.toEvent(status, message))
    }

    override fun dismiss() {
        dispatch(UpdateEvent.Dismissed)
    }

    override fun skipAvailableVersion() {
        val release = when (val s = _state.value) {
            is UpdateState.Available -> s.release
            is UpdateState.ReadyToInstall -> s.release
            else -> return
        }
        settings.skippedVersionCode = release.versionCode
        dispatch(UpdateEvent.Dismissed)
    }

    override fun cleanUp() {
        val installed = try { platform.installedApp().versionCode } catch (e: RuntimeException) { return }
        updatesDir.listFiles()?.forEach { f ->
            val code = versionOf(f.name)
            if (code == null || code <= installed) f.delete()
        }
    }

    private fun deleteAllExcept(versionCode: Long?) {
        updatesDir.listFiles()?.forEach { f -> if (versionCode == null || versionOf(f.name) != versionCode) f.delete() }
    }

    private fun versionOf(name: String): Long? =
        Regex("^update-(\\d+)\\.apk(\\.part)?$").find(name)?.groupValues?.get(1)?.toLongOrNull()

    private companion object {
        const val SPACE_MARGIN_BYTES = 8L * 1024 * 1024
    }
}
