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
import android.webkit.MimeTypeMap
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.powerfast.core.util.Conflict
import com.powerfast.core.util.ConflictRules
import com.powerfast.core.util.FileNames
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.FailureKind
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

/**
 * Storage (ADR-006, S1 device result): bytes go to app-specific external storage while downloading; at
 * completion the file is published to public Download/PowerFast — MediaStore on API 29+, a direct file on
 * API 26–28 (WRITE_EXTERNAL_STORAGE, maxSdk 28). The name is sanitised again here and never leaves the
 * folder; an existing name gets " (1)", " (2)", … (A-0148).
 */
internal class Publisher(private val context: Context) {
    class PublishException(val kind: FailureKind, message: String) : IOException(message)

    data class Published(val uri: String, val name: String, val keptExisting: Boolean = false)

    val authority: String get() = "${context.packageName}.powerfast.downloads"

    /** Working folder for partial files; app-specific external storage when mounted, else internal. */
    fun tempDir(): File {
        val ext = try {
            context.getExternalFilesDir("partial")
        } catch (e: RuntimeException) {
            null
        }
        val dir = ext ?: File(context.filesDir, "partial")
        dir.mkdirs()
        return dir
    }

    fun tempFile(publicId: String): File = File(tempDir(), "$publicId.part")

    /** MIME type from the extension first (MediaStore renames files whose extension disagrees with the MIME type). */
    fun mimeFor(name: String, serverMime: String?): String {
        val ext = FileNames.split(name).second.lowercase()
        val fromExt = if (ext.isNotEmpty()) MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) else null
        return fromExt ?: serverMime?.substringBefore(';')?.trim()?.lowercase()?.takeIf { it.contains('/') } ?: "application/octet-stream"
    }

    fun extensionFor(mime: String?): String? {
        val m = mime?.substringBefore(';')?.trim()?.lowercase() ?: return null
        if (m == "application/octet-stream") return null
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(m)
    }

    /**
     * [policy] (A-0148) decides what happens when Download/PowerFast already holds [wantedName]: RENAME (and ASK,
     * since nobody can be asked in the background) writes "name (1).ext"; OVERWRITE replaces the old file when
     * this app may delete it (else renames); SKIP keeps the existing file and discards the new copy.
     */
    @Synchronized
    fun publish(src: File, wantedName: String, serverMime: String?, policy: ConflictPolicy = ConflictPolicy.RENAME, destination: String? = null): Published {
        val name = FileNames.sanitize(wantedName)
        if (destination?.startsWith("content://") == true) {
            return try {
                TreePublisher(context.contentResolver).publish(src, Uri.parse(destination), name, mimeFor(name, serverMime), policy)
            } catch (e: Exception) {
                throw classify(e)
            }
        }
        val existing = findExisting(name)
        val decision = ConflictRules.onExistingFile(Conflict.valueOf(policy.name), existing != null)
        when (decision) {
            ConflictRules.FileDecision.KEEP_EXISTING -> {
                src.delete()
                return Published(existing!!, name, keptExisting = true)
            }
            ConflictRules.FileDecision.OVERWRITE, ConflictRules.FileDecision.WRITE_NEW_NAME -> Unit
        }
        val overwrite = decision == ConflictRules.FileDecision.OVERWRITE
        return if (Build.VERSION.SDK_INT >= 29) {
            publishMediaStore(src, name, mimeFor(name, serverMime), existing.takeIf { overwrite })
        } else {
            publishLegacy(src, name, overwrite)
        }
    }

    /** Only a positively identified filesystem imposes this limit; opaque/cloud trees stay eligible. */
    fun fatSizeError(destination: String, size: Long?): String? {
        if (size == null || size <= FileSizeLimit.FAT_MAX_BYTES || !destination.startsWith("content://")) return null
        val tree = Uri.parse(destination)
        if (tree.authority != "com.android.externalstorage.documents") return null
        val volume = runCatching { android.provider.DocumentsContract.getTreeDocumentId(tree).substringBefore(':') }.getOrNull() ?: return null
        val fat = runCatching {
            File("/proc/self/mounts").useLines { lines -> FileSizeLimit.knownFatVolume(lines, volume) }
        }.getOrDefault(false)
        return if (fat) context.getString(com.powerfast.downloads.R.string.pf_fat_file_limit) else null
    }

    /** URI of a file named [name] in Download/PowerFast that this app can see, or null. */
    fun findExisting(name: String): String? = try {
        if (Build.VERSION.SDK_INT >= 29) {
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            context.contentResolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
                arrayOf(name, "${Environment.DIRECTORY_DOWNLOADS}/$SUBDIR/"),
                null,
            )?.use { c -> if (c.moveToFirst()) android.content.ContentUris.withAppendedId(collection, c.getLong(0)).toString() else null }
        } else {
            val f = File(publicDirLegacy(), name)
            if (f.isFile) FileProvider.getUriForFile(context, authority, f).toString() else null
        }
    } catch (e: Exception) {
        null
    }

    @RequiresApi(29)
    private fun publishMediaStore(src: File, name: String, mime: String, replaceUri: String?): Published {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$SUBDIR")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = try {
            resolver.insert(collection, values)
        } catch (e: Exception) {
            throw PublishException(FailureKind.STORAGE_DENIED, "MediaStore insert failed: ${e.message}")
        } ?: throw PublishException(FailureKind.STORAGE_DENIED, "MediaStore insert returned no URI")
        try {
            val pfd = resolver.openFileDescriptor(uri, "w") ?: throw IOException("no descriptor for $uri")
            pfd.use { d ->
                FileOutputStream(d.fileDescriptor).channel.use { out ->
                    FileInputStream(src).use { input ->
                        input.copyTo(java.nio.channels.Channels.newOutputStream(out))
                    }
                    out.force(true)
                }
            }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            if (resolver.update(uri, values, null, null) != 1) throw IOException("MediaStore did not publish $uri")
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw classify(e)
        }
        // Keep the previous file until its replacement is durable and visible.
        if (replaceUri != null && runCatching { resolver.delete(Uri.parse(replaceUri), null, null) }.getOrNull() == 1) {
            values.clear()
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            runCatching { resolver.update(uri, values, null, null) }
        }
        val finalName = runCatching { resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } }.getOrNull() ?: name
        src.delete()
        return Published(uri.toString(), finalName)
    }

    @Suppress("DEPRECATION")
    private fun publicDirLegacy(): File = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), SUBDIR)

    private fun publishLegacy(src: File, name: String, overwrite: Boolean): Published {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            throw PublishException(FailureKind.STORAGE_DENIED, "storage permission not granted (needed on Android 8–9)")
        }
        val dir = publicDirLegacy()
        if (!dir.isDirectory && !dir.mkdirs()) throw PublishException(FailureKind.STORAGE_DENIED, "cannot create $dir")
        val finalName = if (overwrite) name else FileNames.deduplicate(name) { File(dir, it).exists() }
        val dest = File(dir, finalName)
        // §24 containment: the canonical target must stay inside Download/PowerFast.
        if (dest.canonicalFile.parentFile != dir.canonicalFile) throw PublishException(FailureKind.STORAGE_DENIED, "name escapes the folder")
        try {
            if (!src.renameTo(dest)) {
                // Cross-volume copy: stage beside the destination so the final rename is atomic.
                val stage = File.createTempFile(".powerfast-", ".part", dir)
                try {
                    FileOutputStream(stage).use { out ->
                        FileInputStream(src).use { input -> input.copyTo(out) }
                        out.fd.sync()
                    }
                    if (!stage.renameTo(dest)) throw IOException("cannot publish $finalName")
                    src.delete()
                } finally {
                    stage.delete()
                }
            }
        } catch (e: Exception) {
            throw classify(e)
        }
        MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), null, null)
        val uri = FileProvider.getUriForFile(context, authority, dest)
        return Published(uri.toString(), finalName)
    }

    /** Removes a published file (delete with "also delete the file"). */
    fun deletePublished(uri: String?, name: String) {
        if (uri == null) return
        try {
            val target = Uri.parse(uri)
            if (android.provider.DocumentsContract.isDocumentUri(context, target)) {
                android.provider.DocumentsContract.deleteDocument(context.contentResolver, target)
            } else if (Build.VERSION.SDK_INT >= 29) {
                context.contentResolver.delete(target, null, null)
            } else {
                val f = File(publicDirLegacy(), FileNames.sanitize(name))
                if (f.canonicalFile.parentFile == publicDirLegacy().canonicalFile) f.delete()
            }
        } catch (e: Exception) {
            // already gone or no longer ours: nothing to do
        }
    }

    private fun classify(e: Exception): PublishException {
        if (e is PublishException) return e
        val msg = e.message ?: e.javaClass.simpleName
        if (msg.contains("EFBIG", ignoreCase = true) || msg.contains("File too large", ignoreCase = true)) {
            return PublishException(FailureKind.STORAGE_DENIED, context.getString(com.powerfast.downloads.R.string.pf_file_too_large))
        }
        val kind = if (isNoSpace(msg)) FailureKind.NO_SPACE else FailureKind.STORAGE_DENIED
        return PublishException(kind, "publish failed: $msg")
    }

    companion object {
        const val SUBDIR = "PowerFast"

        fun isNoSpace(message: String?): Boolean =
            message != null && (message.contains("ENOSPC") || message.contains("No space", ignoreCase = true))
    }
}
