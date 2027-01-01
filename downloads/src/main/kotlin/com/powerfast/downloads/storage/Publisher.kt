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

    /** Private downloads are never written to external storage, not even while they run. */
    fun tempFile(publicId: String): File =
        if (com.powerfast.downloads.vault.PrivateId.isPrivate(publicId)) {
            File(File(context.filesDir, com.powerfast.downloads.vault.PrivateFolder.PARTIAL).apply { mkdirs() }, "$publicId.part")
        } else {
            File(tempDir(), "$publicId.part")
        }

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
    /**
     * [keepSource]: the caller deletes [src] itself after it has recorded the result (audit ENGINE-6: a kill between
     * "source deleted" and "task completed" must not make the task download the whole file again).
     */
    fun publish(src: File, wantedName: String, serverMime: String?, policy: ConflictPolicy = ConflictPolicy.RENAME, sub: String = "", taskId: Long? = null, keepSource: Boolean = false): Published {
        // Integration R1: a team-B sub-folder of Download/PowerFast (B-0069 / B-0551) wins; without one, R1a Team C
        // (FR-242…FR-244) may route to another default folder, a per-task folder, a category folder or an SD card.
        if (com.powerfast.core.r1ab.FolderNames.clean(sub).isEmpty()) {
            com.powerfast.downloads.r1ac.StorageRouter.publish(context, this, src, wantedName, serverMime, policy, taskId, keepSource)?.let { return it }
        }
        val name = FileNames.sanitize(wantedName)
        val existing = findExisting(name, sub)
        when (ConflictRules.onExistingFile(Conflict.valueOf(policy.name), existing != null)) {
            ConflictRules.FileDecision.KEEP_EXISTING -> {
                if (!keepSource) src.delete()
                return Published(existing!!, name, keptExisting = true)
            }
            ConflictRules.FileDecision.OVERWRITE -> deletePublished(existing, name, sub)
            ConflictRules.FileDecision.WRITE_NEW_NAME -> Unit
        }
        return if (Build.VERSION.SDK_INT >= 29) publishMediaStore(src, name, mimeFor(name, serverMime), sub, keepSource) else publishLegacy(src, name, sub)
    }

    /** "PowerFast" or "PowerFast/<sub>" (B-0069); [sub] is cleaned again here so it can never leave the folder. */
    private fun subPath(sub: String): String {
        val clean = com.powerfast.core.r1ab.FolderNames.clean(sub)
        return if (clean.isEmpty()) SUBDIR else "$SUBDIR/$clean"
    }

    /** URI of a file named [name] in Download/PowerFast that this app can see, or null. */
    fun findExisting(name: String, sub: String = ""): String? = try {
        if (Build.VERSION.SDK_INT >= 29) {
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            context.contentResolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
                arrayOf(name, "${Environment.DIRECTORY_DOWNLOADS}/${subPath(sub)}/"),
                null,
            )?.use { c -> if (c.moveToFirst()) android.content.ContentUris.withAppendedId(collection, c.getLong(0)).toString() else null }
        } else {
            val f = File(publicDirLegacy(sub), name)
            if (f.isFile) FileProvider.getUriForFile(context, authority, f).toString() else null
        }
    } catch (e: Exception) {
        null
    }

    @RequiresApi(29)
    private fun publishMediaStore(src: File, name: String, mime: String, sub: String = "", keepSource: Boolean = false): Published {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/${subPath(sub)}")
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
                    FileInputStream(src).channel.use { input ->
                        var pos = 0L
                        val size = input.size()
                        while (pos < size) pos += input.transferTo(pos, size - pos, out)
                    }
                    out.force(true)
                }
            }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw classify(e)
        }
        val finalName = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: name
        if (!keepSource) src.delete()
        return Published(uri.toString(), finalName)
    }

    @Suppress("DEPRECATION")
    private fun publicDirLegacy(sub: String = ""): File = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), subPath(sub))

    private fun publishLegacy(src: File, name: String, sub: String = ""): Published {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            throw PublishException(FailureKind.STORAGE_DENIED, "storage permission not granted (needed on Android 8–9)")
        }
        val dir = publicDirLegacy(sub)
        // §24 containment: the folder itself must stay inside Download/PowerFast.
        if (!dir.canonicalPath.startsWith(publicDirLegacy().canonicalPath)) throw PublishException(FailureKind.STORAGE_DENIED, "folder escapes Download/PowerFast")
        if (!dir.isDirectory && !dir.mkdirs()) throw PublishException(FailureKind.STORAGE_DENIED, "cannot create $dir")
        val finalName = FileNames.deduplicate(name) { File(dir, it).exists() }
        val dest = File(dir, finalName)
        // §24 containment: the canonical target must stay inside Download/PowerFast.
        if (dest.canonicalFile.parentFile != dir.canonicalFile) throw PublishException(FailureKind.STORAGE_DENIED, "name escapes the folder")
        try {
            if (!src.renameTo(dest)) {
                FileInputStream(src).channel.use { input ->
                    FileOutputStream(dest).channel.use { out ->
                        var pos = 0L
                        val size = input.size()
                        while (pos < size) pos += input.transferTo(pos, size - pos, out)
                        out.force(true)
                    }
                }
                src.delete()
            }
        } catch (e: Exception) {
            dest.delete()
            throw classify(e)
        }
        MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), null, null)
        val uri = FileProvider.getUriForFile(context, authority, dest)
        return Published(uri.toString(), finalName)
    }

    /** True while a published file can still be opened (C-0122). */
    fun exists(uri: String?): Boolean {
        if (uri == null) return false
        return try {
            context.contentResolver.openAssetFileDescriptor(Uri.parse(uri), "r")?.use { true } ?: false
        } catch (e: Exception) {
            false
        }
    }

    /** Removes a published file (delete with "also delete the file"). */
    fun deletePublished(uri: String?, name: String, sub: String = "") {
        if (uri == null) return
        try {
            val u = Uri.parse(uri)
            if (android.provider.DocumentsContract.isDocumentUri(context, u)) {
                // A folder picked with the system picker (SD card, R1a Team C).
                android.provider.DocumentsContract.deleteDocument(context.contentResolver, u)
                return
            }
            if (Build.VERSION.SDK_INT >= 29) {
                context.contentResolver.delete(u, null, null)
            } else {
                val f = File(publicDirLegacy(sub), FileNames.sanitize(name))
                if (f.canonicalFile.parentFile == publicDirLegacy(sub).canonicalFile) f.delete()
                // Another folder under Download (R1a Team C): the FileProvider deletes its own file.
                runCatching { context.contentResolver.delete(u, null, null) }
            }
        } catch (e: Exception) {
            // already gone or no longer ours: nothing to do
        }
    }

    private fun classify(e: Exception): PublishException {
        if (e is PublishException) return e
        val msg = e.message ?: e.javaClass.simpleName
        val kind = if (isNoSpace(msg)) FailureKind.NO_SPACE else FailureKind.STORAGE_DENIED
        return PublishException(kind, "publish failed: $msg")
    }

    companion object {
        const val SUBDIR = "PowerFast"
        const val BASE_LABEL = "Download/PowerFast"

        /** Human label of the folder a file was published to. */
        fun labelFor(sub: String): String {
            val clean = com.powerfast.core.r1ab.FolderNames.clean(sub)
            return if (clean.isEmpty()) BASE_LABEL else "$BASE_LABEL/$clean"
        }

        /** The sub-folder inside Download/PowerFast named by a destination label ("" for the base folder). */
        fun subOf(label: String?): String =
            if (label != null && label.startsWith("$BASE_LABEL/")) com.powerfast.core.r1ab.FolderNames.clean(label.removePrefix("$BASE_LABEL/")) else ""

        fun isNoSpace(message: String?): Boolean =
            message != null && (message.contains("ENOSPC") || message.contains("No space", ignoreCase = true))
    }
}
