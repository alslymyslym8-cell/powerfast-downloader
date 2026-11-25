package com.powerfast.downloader.ui.inc3

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/** List preferences in a preference file of the UI (not part of the download service's settings). */
object ListPrefsStore {
    private const val FILE = "pf_list_prefs"
    private val state = MutableStateFlow(ListPrefs())
    @Volatile private var loaded = false

    val prefs: StateFlow<ListPrefs> = state.asStateFlow()

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val sp = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val map = sp.all.mapValues { it.value as? String }
        set(ListPrefs.fromMap(map))
    }

    fun update(context: Context, f: (ListPrefs) -> ListPrefs) {
        val next = f(state.value)
        if (next == state.value) return
        set(next)
        val e = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
        next.toMap().forEach { (k, v) -> e.putString(k, v) }
        e.apply()
    }

    private fun set(p: ListPrefs) {
        // The formatter reads the unit style directly, so every size and speed in the app follows it.
        Fmt.sizeUnits = p.sizeUnits
        Fmt.speedInBits = p.speedInBits
        state.value = p
    }
}

/** System intents of the row menu, all failure-safe (C-0082, C-0083). */
object ListPlatform {
    /** "Open": the system's default app for the type, without the chooser ("Open with" shows the chooser). */
    fun openDirect(context: Context, target: String?, mime: String?) {
        if (target == null || !target.startsWith("content://")) {
            Platform.toast(context, context.getString(R.string.open_unavailable)); return
        }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(Uri.parse(target), mime ?: "*/*")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Platform.toast(context, context.getString(R.string.no_app_to_open))
        } catch (e: SecurityException) {
            Platform.toast(context, context.getString(R.string.open_failed))
        }
    }

    fun shareFile(context: Context, target: String?, mime: String?) {
        if (target == null || !target.startsWith("content://")) {
            Platform.toast(context, context.getString(R.string.open_unavailable)); return
        }
        val send = Intent(Intent.ACTION_SEND)
            .setType(mime ?: "*/*")
            .putExtra(Intent.EXTRA_STREAM, Uri.parse(target))
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION))
        } catch (e: ActivityNotFoundException) {
            Platform.toast(context, context.getString(R.string.no_app_to_open))
        }
    }

    /** Opens the folder in the system file manager; falls back to the system "Downloads" screen. */
    fun openFolder(context: Context, destinationLabel: String) {
        val path = destinationLabel.trim('/')
        val tries = ArrayList<Intent>()
        if (!path.startsWith("content://") && path.isNotEmpty() && !path.contains("..")) {
            val doc = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:$path")
            tries += Intent(Intent.ACTION_VIEW).setDataAndType(doc, DocumentsContract.Document.MIME_TYPE_DIR)
        }
        tries += Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
        for (i in tries) {
            try {
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (e: ActivityNotFoundException) {
                // try the next one
            } catch (e: SecurityException) {
                // try the next one
            }
        }
        Platform.toast(context, context.getString(R.string.no_app_to_open))
    }

    fun clipboardText(context: Context): String? {
        val cm = context.getSystemService(ClipboardManager::class.java) ?: return null
        val clip = runCatching { cm.primaryClip }.getOrNull() ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()
    }

    /** Hash of a finished file read through its content URI (B-0502, C-0096). [algorithm]: MD5, SHA-1, SHA-256. */
    suspend fun hash(context: Context, target: String, algorithm: String): String = withContext(Dispatchers.IO) {
        val md = MessageDigest.getInstance(algorithm)
        val input = context.contentResolver.openInputStream(Uri.parse(target)) ?: throw java.io.IOException("cannot read the file")
        input.use { s ->
            val buf = ByteArray(1 shl 16)
            while (true) {
                val n = s.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        ListLogic.toHex(md.digest())
    }
}
