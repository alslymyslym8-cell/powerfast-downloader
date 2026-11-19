package com.powerfast.downloader.ui.common

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.powerfast.downloader.R
import com.powerfast.downloader.capture.Capture

/** Small wrappers around system intents and the clipboard, all failure-safe. */
object Platform {

    fun toast(context: Context, text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

    /** [target] comes from DownloadsApi.openTarget: a content URI (preferred) or a file path. */
    fun openFile(context: Context, target: String?, mime: String?) {
        if (target == null) {
            toast(context, context.getString(R.string.open_unavailable)); return
        }
        if (!target.startsWith("content://")) {
            // A raw path cannot be shared with other apps on Android 7+; the service must give a content URI.
            toast(context, context.getString(R.string.open_failed)); return
        }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(Uri.parse(target), mime ?: "*/*")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            toast(context, context.getString(R.string.no_app_to_open))
        }
    }

    fun openUrl(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            toast(context, context.getString(R.string.no_app_to_open))
        }
    }

    fun copyText(context: Context, label: String, text: String) {
        val cm = context.getSystemService(ClipboardManager::class.java) ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        // Android 13+ shows its own confirmation.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) toast(context, context.getString(R.string.link_copied))
    }

    fun shareFile(context: Context, target: String?, mime: String?) {
        val uri = target?.let(Uri::parse)
        if (uri == null || uri.scheme != "content") {
            toast(context, context.getString(R.string.open_unavailable))
            return
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime ?: "*/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startSafely(context, Intent.createChooser(send, null))
    }

    fun shareText(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        try {
            context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            toast(context, context.getString(R.string.no_app_to_open))
        }
    }

    fun openStorageSettings(context: Context) = startSafely(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        }
        startSafely(context, intent)
    }

    private fun startSafely(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            toast(context, context.getString(R.string.no_app_to_open))
        }
    }

    /** Capture text and web URIs without loading a clipboard provider or opening attachments. */
    fun clipboardUrl(context: Context): String? {
        val cm = context.getSystemService(ClipboardManager::class.java) ?: return null
        val clip = runCatching { cm.primaryClip }.getOrNull() ?: return null
        for (i in 0 until clip.itemCount) {
            val item = clip.getItemAt(i)
            item.text?.let { Capture.firstUrl(it) }?.let { return it }
            item.uri?.toString()?.let { Capture.firstUrl(it) }?.let { return it }
        }
        return null
    }

    fun clipboardTimestamp(context: Context): Long? = runCatching {
        context.getSystemService(ClipboardManager::class.java)?.primaryClipDescription?.timestamp
    }.getOrNull()

    fun freeBytes(context: Context): Long? = runCatching {
        val dir = context.getExternalFilesDir(null) ?: context.filesDir
        android.os.StatFs(dir.path).availableBytes
    }.getOrNull()
}
