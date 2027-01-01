package com.powerfast.downloader.vault

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.powerfast.downloader.R
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloads.vault.PrivateFile
import com.powerfast.downloads.vault.PrivateFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Opens the private folder's screen from anywhere in the main window. */
object PrivateNav {
    var open by mutableStateOf(false)
}

/** What the row menu and the private screen do with files. Long moves go on when the screen closes. */
object PrivateActions {
    private val scope: CoroutineScope = MainScope()

    /** Running moves; the screen shows a bar while it is above zero. */
    var busy by mutableIntStateOf(0)
        private set

    private fun work(context: Context, block: suspend (PrivateFolder) -> String?) {
        val app = context.applicationContext
        scope.launch {
            busy++
            try {
                block(PrivateFolder.get(app))?.let { Platform.toast(app, it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Platform.toast(app, context.getString(R.string.private_failed, e.message ?: e.javaClass.simpleName))
            } finally {
                busy--
            }
        }
    }

    /** A finished public download goes into the private folder. Without a password the user sets one first. */
    fun moveIn(context: Context, downloadId: Long) {
        if (!PrivateFolder.get(context).hasPassword) {
            Platform.toast(context, context.getString(R.string.private_set_first))
            PrivateNav.open = true
            return
        }
        work(context) { it.moveIn(downloadId); context.getString(R.string.private_moved_in) }
    }

    fun moveOut(context: Context, file: PrivateFile) = work(context) {
        val out = it.moveOut(file)
        context.getString(R.string.private_moved_out, Fmt.isolate(out.name))
    }

    fun delete(context: Context, file: PrivateFile) = work(context) { it.delete(file.id); null }

    fun addFiles(context: Context, uris: List<Uri>) = work(context) { folder ->
        var kept = 0
        for (uri in uris) if (!folder.import(uri)) kept++
        if (kept > 0) context.getString(R.string.private_original_stays) else context.getString(R.string.private_moved_in)
    }

    fun eraseEverything(context: Context) = work(context) {
        AppGraph.streams.erasePrivate()
        it.eraseEverything()
        context.getString(R.string.private_erased)
    }

    /** A file the app cannot show itself: another app may read this one file, and only while it is open there. */
    fun openElsewhere(context: Context, file: PrivateFile) {
        val folder = PrivateFolder.get(context)
        val uri = folder.shareUri(file)
        val view = Intent(Intent.ACTION_VIEW).setDataAndType(uri, file.mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        view.clipData = ClipData.newRawUri(null, uri)
        try {
            context.startActivity(Intent.createChooser(view, null))
            folder.expectReturn()
        } catch (e: ActivityNotFoundException) {
            Platform.toast(context, context.getString(R.string.no_app_to_open))
        }
    }
}

/** Android's own fingerprint dialog; the app never sees the fingerprint. */
internal object Fingerprint {
    fun available(context: Context): Boolean = when {
        Build.VERSION.SDK_INT >= 30 ->
            context.getSystemService(android.hardware.biometrics.BiometricManager::class.java)
                ?.canAuthenticate(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG) == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS
        Build.VERSION.SDK_INT == 29 -> @Suppress("DEPRECATION")
            (context.getSystemService(android.hardware.biometrics.BiometricManager::class.java)?.canAuthenticate() == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS)
        Build.VERSION.SDK_INT == 28 -> context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_FINGERPRINT)
        else -> false
    }

    /** Cancelling the returned signal closes the dialog. */
    fun ask(context: Context, onOk: () -> Unit): CancellationSignal? {
        if (Build.VERSION.SDK_INT < 28) return null
        val cancel = CancellationSignal()
        val b = android.hardware.biometrics.BiometricPrompt.Builder(context)
            .setTitle(context.getString(R.string.private_title))
            .setNegativeButton(context.getString(R.string.private_use_password), context.mainExecutor) { _, _ -> }
        if (Build.VERSION.SDK_INT >= 30) b.setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
        b.build().authenticate(cancel, context.mainExecutor, object : android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: android.hardware.biometrics.BiometricPrompt.AuthenticationResult) = onOk()
        })
        return cancel
    }
}
