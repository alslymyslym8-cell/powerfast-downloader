package com.powerfast.torrent.android

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import com.powerfast.torrent.logic.TorrentNames
import java.io.File
import java.io.IOException

/**
 * Publishes finished torrent files to Download/PowerFast like the HTTP engine: MediaStore on API 29+ (pending until
 * the copy is complete, so other apps never see a partial file), the public Download folder on API 26-28.
 * libtorrent keeps its own copy in app-specific storage for seeding; that copy is deleted when the torrent is
 * removed (or by the seeding limit action "remove").
 */
class TorrentPublisher(private val context: Context) {

    /** One file to publish: [source] on disk, [relativePath] already sanitised ("Folder/sub/name.ext" or "name.ext"). */
    data class Item(val source: File, val relativePath: String)

    /** Returns the URIs (content:// on 29+, file:// before) of the published files. */
    @Throws(IOException::class)
    fun publish(items: List<Item>): List<String> = items.map { item ->
        val rel = TorrentNames.relativePath(item.relativePath)
        if (Build.VERSION.SDK_INT >= 29) publishMediaStore(item.source, rel) else publishLegacy(item.source, rel)
    }

    /** Deletes published copies (remove with data). Errors are ignored: the user may have moved the files. */
    fun unpublish(uris: List<String>) {
        for (u in uris) {
            runCatching {
                val uri = Uri.parse(u)
                if (uri.scheme == "file") File(requireNotNull(uri.path)).delete()
                else context.contentResolver.delete(uri, null, null)
            }
        }
    }

    @RequiresApi(29)
    private fun publishMediaStore(source: File, rel: String): String {
        val dir = rel.substringBeforeLast('/', "")
        val name = rel.substringAfterLast('/')
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + ROOT + (if (dir.isEmpty()) "" else "/$dir") + "/")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: throw IOException("MediaStore refused $name")
        try {
            resolver.openOutputStream(uri, "w").use { out ->
                requireNotNull(out) { "no output stream" }
                source.inputStream().use { it.copyTo(out, 256 * 1024) }
            }
            resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
            return uri.toString()
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw IOException("publish failed: ${e.message}", e)
        }
    }

    @Suppress("DEPRECATION")
    private fun publishLegacy(source: File, rel: String): String {
        val root = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), ROOT)
        if (!TorrentNames.isContained(root, rel)) throw IOException("path escapes the download folder")
        var target = File(root, rel)
        target.parentFile?.mkdirs()
        var n = 2
        val stem = target.nameWithoutExtension
        val ext = target.extension.let { if (it.isEmpty()) "" else ".$it" }
        while (target.exists()) target = File(target.parentFile, "$stem (${n++})$ext") // never overwrite
        source.copyTo(target, overwrite = false)
        MediaScannerConnection.scanFile(context, arrayOf(target.absolutePath), null, null)
        return Uri.fromFile(target).toString()
    }

    companion object {
        const val ROOT = "PowerFast"
        const val LABEL = "Download/PowerFast"
    }
}
