package com.powerfast.downloads.storage

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.PublishedFile
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

/**
 * Publishing for engines whose results are folder trees and whose source must stay (r1b: torrents keep their
 * copy for seeding). Same place and same rules as [Publisher] — Download/PowerFast, MediaStore on API 29+
 * (pending until complete), a direct file plus the FileProvider on API 26–28, sanitised names, never
 * overwriting — but the file is COPIED and may go into a sub-folder ("Album/CD1/track.flac").
 */
object TreePublish {
    /** Each component is sanitised by [FileNames.sanitize]; "." and ".." are dropped. Pure. */
    fun cleanRelativePath(raw: String): String {
        val parts = raw.split('/', '\\').filter { it.isNotEmpty() && it != "." && it != ".." }.map { FileNames.sanitize(it) }
        return if (parts.isEmpty()) FileNames.sanitize(null) else parts.joinToString("/")
    }

    /** Copies [src] to Download/PowerFast/[relativePath] and returns where it went. [src] is left in place. */
    @Throws(IOException::class)
    fun publishCopy(context: Context, src: File, relativePath: String, mime: String?): PublishedFile {
        if (!src.isFile) throw IOException("nothing to publish: ${src.name}")
        val rel = cleanRelativePath(relativePath)
        val dir = rel.substringBeforeLast('/', "")
        val name = rel.substringAfterLast('/')
        val app = context.applicationContext
        val publisher = Downloads.runtime(app).publisher
        return if (Build.VERSION.SDK_INT >= 29) mediaStore(app, src, dir, name, publisher.mimeFor(name, mime)) else legacy(app, src, dir, name, publisher.authority)
    }

    /** Deletes a copy made by [publishCopy]. Errors are ignored (the user may have moved or removed the file). */
    fun deletePublished(context: Context, uri: String) {
        try {
            val u = Uri.parse(uri)
            if (u.scheme == "file") File(requireNotNull(u.path)).delete() else context.applicationContext.contentResolver.delete(u, null, null)
        } catch (e: Exception) {
            // already gone or no longer ours
        }
    }

    @RequiresApi(29)
    private fun mediaStore(context: Context, src: File, dir: String, name: String, mime: String): PublishedFile {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val folder = Environment.DIRECTORY_DOWNLOADS + "/" + Publisher.SUBDIR + (if (dir.isEmpty()) "" else "/$dir")
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = try {
            resolver.insert(collection, values)
        } catch (e: Exception) {
            throw IOException("MediaStore insert failed: ${e.message}")
        } ?: throw IOException("MediaStore insert returned no URI")
        try {
            val pfd = resolver.openFileDescriptor(uri, "w") ?: throw IOException("no descriptor for $uri")
            pfd.use { d -> copy(src, FileOutputStream(d.fileDescriptor)) }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw IOException("publish failed: ${e.message}", e)
        }
        val finalName = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: name
        return PublishedFile(uri.toString(), finalName)
    }

    private fun legacy(context: Context, src: File, dir: String, name: String, authority: String): PublishedFile {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            throw IOException("storage permission not granted (needed on Android 8–9)")
        }
        @Suppress("DEPRECATION")
        val root = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), Publisher.SUBDIR)
        val folder = if (dir.isEmpty()) root else File(root, dir)
        // Containment: the folder must stay inside Download/PowerFast.
        val rootPath = root.canonicalFile.path
        val folderPath = folder.canonicalFile.path
        if (folderPath != rootPath && !folderPath.startsWith(rootPath + File.separator)) throw IOException("path escapes the download folder")
        if (!folder.isDirectory && !folder.mkdirs()) throw IOException("cannot create $folder")
        val finalName = FileNames.deduplicate(name) { File(folder, it).exists() }
        val dest = File(folder, finalName)
        if (dest.canonicalFile.parentFile != folder.canonicalFile) throw IOException("name escapes the folder")
        try {
            copy(src, FileOutputStream(dest))
        } catch (e: Exception) {
            dest.delete()
            throw IOException("publish failed: ${e.message}", e)
        }
        MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), null, null)
        return PublishedFile(FileProvider.getUriForFile(context, authority, dest).toString(), finalName)
    }

    private fun copy(src: File, target: FileOutputStream) {
        target.channel.use { out ->
            FileInputStream(src).channel.use { input ->
                var pos = 0L
                val size = input.size()
                while (pos < size) pos += input.transferTo(pos, size - pos, out)
            }
            out.force(true)
        }
    }
}
