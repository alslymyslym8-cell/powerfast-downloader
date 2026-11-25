package com.powerfast.updater

enum class UpdateError {
    SOURCE_UNREACHABLE, MANIFEST_INVALID,
    DOWNLOAD_FAILED, NO_SPACE,
    SIZE_MISMATCH, HASH_MISMATCH, APK_UNREADABLE, WRONG_PACKAGE, VERSION_MISMATCH, DOWNGRADE, CERT_MISMATCH,
    /** Platform refused: blocked by policy, an unverified developer, or the advanced flow is off (D-077). */
    INSTALL_BLOCKED,
    /** The user pressed Cancel in the system dialog. */
    INSTALL_ABORTED,
    INSTALL_CONFLICT, INSTALL_INCOMPATIBLE, INSTALL_INVALID, INSTALL_STORAGE, INSTALL_FAILED;

    /** Refusals after which the fallback (download page, advanced flow, ADB help) is offered — ADR-015 item 9. */
    val isInstallRefusal: Boolean
        get() = this == INSTALL_BLOCKED || this == INSTALL_CONFLICT || this == INSTALL_INCOMPATIBLE ||
            this == INSTALL_INVALID || this == INSTALL_FAILED || this == CERT_MISMATCH

    /** The file is not trustworthy and must be deleted, never offered again. */
    val discardsFile: Boolean
        get() = this == SIZE_MISMATCH || this == HASH_MISMATCH || this == APK_UNREADABLE || this == WRONG_PACKAGE ||
            this == VERSION_MISMATCH || this == DOWNGRADE || this == CERT_MISMATCH
}

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val reason: NoUpdateReason) : UpdateState

    /** [metered]: the active network is metered, so nothing downloads without the user's say. */
    data class Available(val release: UpdateRelease, val metered: Boolean, val partialBytes: Long = 0) : UpdateState
    data class Downloading(val release: UpdateRelease, val downloadedBytes: Long, val totalBytes: Long) : UpdateState {
        val fraction: Float get() = if (totalBytes <= 0) 0f else (downloadedBytes.toDouble() / totalBytes).coerceIn(0.0, 1.0).toFloat()
    }
    data class Verifying(val release: UpdateRelease) : UpdateState
    data class ReadyToInstall(val release: UpdateRelease, val apkPath: String) : UpdateState

    /** "Install unknown apps" is not granted for this app; the UI opens the system setting. */
    data class NeedsInstallPermission(val release: UpdateRelease, val apkPath: String) : UpdateState
    data class Installing(val release: UpdateRelease, val apkPath: String, val awaitingUser: Boolean = false) : UpdateState
    data class Installed(val release: UpdateRelease) : UpdateState

    /** [apkPath] is set when a verified APK was kept (refused install: no silent retry, ADR-015 item 9). */
    data class Failed(
        val error: UpdateError,
        val release: UpdateRelease? = null,
        val apkPath: String? = null,
        val detail: String? = null,
    ) : UpdateState

    val isBusy: Boolean get() = this is Checking || this is Downloading || this is Verifying || this is Installing
}

sealed interface UpdateEvent {
    data object CheckStarted : UpdateEvent
    data class NoUpdate(val reason: NoUpdateReason) : UpdateEvent
    data class Found(val release: UpdateRelease, val metered: Boolean, val partialBytes: Long) : UpdateEvent
    data class FoundVerified(val release: UpdateRelease, val apkPath: String) : UpdateEvent
    data class CheckFailed(val error: UpdateError, val detail: String? = null) : UpdateEvent
    data object DownloadStarted : UpdateEvent
    data class Progress(val downloadedBytes: Long, val totalBytes: Long) : UpdateEvent
    data class DownloadStopped(val partialBytes: Long, val metered: Boolean) : UpdateEvent
    data class DownloadFailed(val error: UpdateError, val detail: String? = null) : UpdateEvent
    data object VerifyStarted : UpdateEvent
    data class Verified(val apkPath: String) : UpdateEvent
    data class VerifyFailed(val error: UpdateError) : UpdateEvent
    data object PermissionNeeded : UpdateEvent
    data object InstallStarted : UpdateEvent
    data object UserActionPending : UpdateEvent
    data object InstallSucceeded : UpdateEvent
    data class InstallFailed(val error: UpdateError, val detail: String? = null) : UpdateEvent
    data object Dismissed : UpdateEvent
}

/** Pure transition function. An event that is not legal in the current state leaves the state unchanged. */
object UpdateStateMachine {
    fun reduce(s: UpdateState, e: UpdateEvent): UpdateState = when (e) {
        UpdateEvent.CheckStarted -> if (s.isBusy) s else UpdateState.Checking
        is UpdateEvent.NoUpdate -> if (s is UpdateState.Checking) UpdateState.UpToDate(e.reason) else s
        is UpdateEvent.Found -> if (s is UpdateState.Checking) UpdateState.Available(e.release, e.metered, e.partialBytes) else s
        is UpdateEvent.FoundVerified -> if (s is UpdateState.Checking) UpdateState.ReadyToInstall(e.release, e.apkPath) else s
        is UpdateEvent.CheckFailed -> if (s is UpdateState.Checking) UpdateState.Failed(e.error, detail = e.detail) else s
        UpdateEvent.DownloadStarted -> when (s) {
            is UpdateState.Available -> UpdateState.Downloading(s.release, s.partialBytes, s.release.apk.sizeBytes)
            is UpdateState.Failed ->
                if (s.release != null && s.apkPath == null) UpdateState.Downloading(s.release, 0, s.release.apk.sizeBytes) else s
            else -> s
        }
        is UpdateEvent.Progress -> if (s is UpdateState.Downloading) s.copy(downloadedBytes = e.downloadedBytes, totalBytes = e.totalBytes) else s
        is UpdateEvent.DownloadStopped -> if (s is UpdateState.Downloading) UpdateState.Available(s.release, e.metered, e.partialBytes) else s
        is UpdateEvent.DownloadFailed -> if (s is UpdateState.Downloading) UpdateState.Failed(e.error, s.release, null, e.detail) else s
        UpdateEvent.VerifyStarted -> when (s) {
            is UpdateState.Downloading -> UpdateState.Verifying(s.release)
            else -> s
        }
        is UpdateEvent.Verified -> if (s is UpdateState.Verifying) UpdateState.ReadyToInstall(s.release, e.apkPath) else s
        is UpdateEvent.VerifyFailed -> when (s) {
            is UpdateState.Verifying -> UpdateState.Failed(e.error, s.release)
            // Re-check just before the installer: the kept file changed on disk.
            is UpdateState.ReadyToInstall -> UpdateState.Failed(e.error, s.release)
            is UpdateState.NeedsInstallPermission -> UpdateState.Failed(e.error, s.release)
            is UpdateState.Failed -> if (s.apkPath != null) UpdateState.Failed(e.error, s.release) else s
            else -> s
        }
        UpdateEvent.PermissionNeeded -> when (s) {
            is UpdateState.ReadyToInstall -> UpdateState.NeedsInstallPermission(s.release, s.apkPath)
            is UpdateState.Failed ->
                if (s.release != null && s.apkPath != null) UpdateState.NeedsInstallPermission(s.release, s.apkPath) else s
            else -> s
        }
        UpdateEvent.InstallStarted -> when (s) {
            is UpdateState.ReadyToInstall -> UpdateState.Installing(s.release, s.apkPath)
            is UpdateState.NeedsInstallPermission -> UpdateState.Installing(s.release, s.apkPath)
            // Only the user starts a new attempt after a refusal; never automatic.
            is UpdateState.Failed ->
                if (s.release != null && s.apkPath != null) UpdateState.Installing(s.release, s.apkPath) else s
            else -> s
        }
        UpdateEvent.UserActionPending -> if (s is UpdateState.Installing) s.copy(awaitingUser = true) else s
        UpdateEvent.InstallSucceeded -> if (s is UpdateState.Installing) UpdateState.Installed(s.release) else s
        is UpdateEvent.InstallFailed ->
            if (s is UpdateState.Installing) UpdateState.Failed(e.error, s.release, s.apkPath, e.detail) else s
        UpdateEvent.Dismissed -> if (s.isBusy) s else UpdateState.Idle
    }
}

/** PackageInstaller.EXTRA_STATUS values (same numbers as the platform constants; kept here for JVM tests). */
object InstallStatus {
    const val PENDING_USER_ACTION = -1
    const val SUCCESS = 0
    const val FAILURE = 1
    const val FAILURE_BLOCKED = 2
    const val FAILURE_ABORTED = 3
    const val FAILURE_INVALID = 4
    const val FAILURE_CONFLICT = 5
    const val FAILURE_STORAGE = 6
    const val FAILURE_INCOMPATIBLE = 7
    const val FAILURE_TIMEOUT = 8

    fun toEvent(status: Int, message: String? = null): UpdateEvent = when (status) {
        PENDING_USER_ACTION -> UpdateEvent.UserActionPending
        SUCCESS -> UpdateEvent.InstallSucceeded
        FAILURE_BLOCKED -> UpdateEvent.InstallFailed(UpdateError.INSTALL_BLOCKED, message)
        FAILURE_ABORTED -> UpdateEvent.InstallFailed(UpdateError.INSTALL_ABORTED, message)
        FAILURE_INVALID -> UpdateEvent.InstallFailed(UpdateError.INSTALL_INVALID, message)
        FAILURE_CONFLICT -> UpdateEvent.InstallFailed(UpdateError.INSTALL_CONFLICT, message)
        FAILURE_STORAGE -> UpdateEvent.InstallFailed(UpdateError.INSTALL_STORAGE, message)
        FAILURE_INCOMPATIBLE -> UpdateEvent.InstallFailed(UpdateError.INSTALL_INCOMPATIBLE, message)
        else -> UpdateEvent.InstallFailed(UpdateError.INSTALL_FAILED, message)
    }
}
