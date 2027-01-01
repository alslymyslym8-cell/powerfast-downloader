package com.powerfast.downloads.r1ac

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.storage.Publisher
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Save locations beyond the fixed Download/PowerFast (FR-242…FR-244): another folder under public Download
 * (MediaStore on Android 10+, a file on Android 8–9), or a folder the user picked with the system picker (SAF),
 * which is also how SD cards and USB drives are written. Bytes still download into app-specific storage first
 * and are copied here at completion (ADR-006), so a removed card can only fail the copy; the partial file stays
 * and the task can be retried (NFR-STO-05).
 */
internal object StorageRouter {
    /**
     * Publishes [src] for task [taskId] when a non-default location applies; null = use the standard publisher.
     * The name is sanitised and never leaves the target folder (FR-246 containment).
     */
    fun publish(context: Context, publisher: Publisher, src: File, wantedName: String, serverMime: String?, policy: ConflictPolicy, taskId: Long?, keepSource: Boolean = false): Publisher.Published? {
        if (taskId == null) return null
        val name = FileNames.sanitize(wantedName)
        val dest = Routing.destination(
            taskFolder = R1acStore.taskFolder(context, taskId),
            defaultFolder = R1acStore.defaultFolder(context),
            cataloguing = R1acStore.cataloguing(context),
            taskCataloguing = R1acStore.taskCataloguing(context, taskId),
            fileName = name,
            custom = R1acStore.customCategories(context),
            mimeType = serverMime,
        ) ?: return null
        if (!dest.isTree && dest.value == Publisher.SUBDIR) return null
        val mime = publisher.mimeFor(name, serverMime)
        val out = try {
            FileInputStream(src).use { input -> write(context, publisher, dest, name, mime, policy, input, src) }
        } catch (e: Publisher.PublishException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message ?: e.javaClass.simpleName
            throw Publisher.PublishException(if (Publisher.isNoSpace(msg)) FailureKind.NO_SPACE else FailureKind.STORAGE_DENIED, "saving to ${dest.label} failed: $msg")
        }
        if (!keepSource) src.delete() // audit ENGINE-6: the runner deletes it after the COMPLETED write
        return out
    }

    /** Writes [input] as [name] in [dest]. [srcFile] lets the Android 8–9 path rename instead of copying. */
    fun write(context: Context, publisher: Publisher, dest: FolderRef, name: String, mime: String, policy: ConflictPolicy, input: InputStream, srcFile: File?): Publisher.Published =
        when {
            dest.isTree -> writeTree(context, dest, name, mime, policy, input)
            Build.VERSION.SDK_INT >= 29 -> writeMediaStore(context, dest, name, mime, policy, input)
            else -> writeLegacy(context, publisher, dest, name, policy, input)
        }

    // ---- SAF tree (C-0269…C-0271) ----

    /** Document URI of the folder [dest] points to, creating sub-folders as needed. */
    fun treeFolder(context: Context, dest: FolderRef, create: Boolean): Uri? {
        val tree = Uri.parse(dest.value)
        var doc = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        for (segment in dest.sub.split('/').filter { it.isNotEmpty() }) {
            val existing = findChild(context, tree, doc, segment)
            doc = when {
                existing != null && existing.second -> existing.first
                existing != null -> throw IOException("'$segment' is a file, not a folder")
                !create -> return null
                else -> DocumentsContract.createDocument(context.contentResolver, doc, DocumentsContract.Document.MIME_TYPE_DIR, segment)
                    ?: throw IOException("cannot create folder '$segment'")
            }
        }
        return doc
    }

    /** (document URI, isDirectory) of the child named [name], or null. */
    fun findChild(context: Context, tree: Uri, parent: Uri, name: String): Pair<Uri, Boolean>? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getDocumentId(parent))
        context.contentResolver.query(
            children,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE),
            null, null, null,
        )?.use { c ->
            while (c.moveToNext()) {
                if (c.getString(1) == name) {
                    return DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)) to (c.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR)
                }
            }
        }
        return null
    }

    private fun writeTree(context: Context, dest: FolderRef, name: String, mime: String, policy: ConflictPolicy, input: InputStream): Publisher.Published {
        val resolver = context.contentResolver
        val tree = Uri.parse(dest.value)
        val folder = treeFolder(context, dest, create = true) ?: throw IOException("folder not found")
        var finalName = name
        val existing = findChild(context, tree, folder, name)
        if (existing != null) {
            when (policy) {
                ConflictPolicy.SKIP -> return Publisher.Published(existing.first.toString(), name, keptExisting = true)
                ConflictPolicy.OVERWRITE -> if (!runCatching { DocumentsContract.deleteDocument(resolver, existing.first) }.getOrDefault(false)) {
                    finalName = FileNames.deduplicate(name) { findChild(context, tree, folder, it) != null }
                }
                else -> finalName = FileNames.deduplicate(name) { findChild(context, tree, folder, it) != null }
            }
        }
        val doc = DocumentsContract.createDocument(resolver, folder, mime, finalName) ?: throw IOException("the folder refused the new file")
        try {
            val out = resolver.openOutputStream(doc, "w") ?: throw IOException("cannot open the new file")
            out.use { copy(input, it) }
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, doc) }
            throw e
        }
        // The provider may have changed the name (for example a duplicate on FAT): report the real one.
        val real = resolver.query(doc, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: finalName
        return Publisher.Published(doc.toString(), real)
    }

    // ---- MediaStore, Download/<path> (Android 10+) ----

    private fun relativePath(dest: FolderRef): String = Environment.DIRECTORY_DOWNLOADS + "/" + Folders.cleanPath(dest.value).ifEmpty { Publisher.SUBDIR }

    private fun findMediaStore(context: Context, dest: FolderRef, name: String): Uri? {
        if (Build.VERSION.SDK_INT < 29) return null
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        return context.contentResolver.query(
            collection,
            arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
            arrayOf(name, relativePath(dest) + "/"),
            null,
        )?.use { c -> if (c.moveToFirst()) ContentUris.withAppendedId(collection, c.getLong(0)) else null }
    }

    private fun writeMediaStore(context: Context, dest: FolderRef, name: String, mime: String, policy: ConflictPolicy, input: InputStream): Publisher.Published {
        if (Build.VERSION.SDK_INT < 29) throw IOException("MediaStore Downloads needs Android 10")
        val resolver = context.contentResolver
        val existing = runCatching { findMediaStore(context, dest, name) }.getOrNull()
        if (existing != null) {
            when (policy) {
                ConflictPolicy.SKIP -> return Publisher.Published(existing.toString(), name, keptExisting = true)
                ConflictPolicy.OVERWRITE -> runCatching { resolver.delete(existing, null, null) }
                else -> Unit // MediaStore gives the new file a free name itself
            }
        }
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(dest))
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: throw IOException("MediaStore insert returned no URI")
        try {
            val out = resolver.openOutputStream(uri, "w") ?: throw IOException("cannot open $uri")
            out.use { copy(input, it) }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }
        val real = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: name
        return Publisher.Published(uri.toString(), real)
    }

    // ---- Android 8–9: a file under public Download ----

    @Suppress("DEPRECATION")
    fun legacyDir(dest: FolderRef): File =
        File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), Folders.cleanPath(dest.value).ifEmpty { Publisher.SUBDIR })

    private fun writeLegacy(context: Context, publisher: Publisher, dest: FolderRef, name: String, policy: ConflictPolicy, input: InputStream): Publisher.Published {
        val dir = legacyDir(dest)
        if (!dir.isDirectory && !dir.mkdirs()) throw Publisher.PublishException(FailureKind.STORAGE_DENIED, "cannot create $dir (storage permission is needed on Android 8–9)")
        var target = File(dir, name)
        if (target.exists()) {
            when (policy) {
                ConflictPolicy.SKIP -> return Publisher.Published(FileProvider.getUriForFile(context, publisher.authority, target).toString(), name, keptExisting = true)
                ConflictPolicy.OVERWRITE -> target.delete()
                else -> target = File(dir, FileNames.deduplicate(name) { File(dir, it).exists() })
            }
        }
        if (target.canonicalFile.parentFile != dir.canonicalFile) throw Publisher.PublishException(FailureKind.STORAGE_DENIED, "name escapes the folder")
        try {
            FileOutputStream(target).use { out ->
                copy(input, out)
                out.fd.sync()
            }
        } catch (e: Exception) {
            target.delete()
            throw e
        }
        android.media.MediaScannerConnection.scanFile(context, arrayOf(target.absolutePath), null, null)
        return Publisher.Published(FileProvider.getUriForFile(context, publisher.authority, target).toString(), target.name)
    }

    private fun copy(input: InputStream, out: OutputStream) {
        val buf = ByteArray(1 shl 16)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            out.write(buf, 0, n)
        }
        out.flush()
    }

    /** True when the published file behind [uri] can still be opened (C-0302). */
    fun exists(context: Context, uri: String): Boolean = try {
        val u = Uri.parse(uri)
        if (u.authority?.endsWith(".powerfast.downloads") == true) {
            // FileProvider (Android 8–9): opening is the only check.
            context.contentResolver.openFileDescriptor(u, "r")?.use { true } ?: false
        } else {
            context.contentResolver.query(u, null, null, null, null)?.use { it.moveToFirst() } ?: false
        }
    } catch (e: SecurityException) {
        true // not ours to see any more: unknown, do not report it as deleted
    } catch (e: Exception) {
        false
    }
}

/** File operations on existing downloads (FR-245) and list clean-up (C-0307). Results carry a plain message for the UI. */
object R1acFileOps {
    class OpException(message: String) : Exception(message)

    /**
     * C-0297: a finished download's file is renamed; an unfinished one gets the new final name. An existing
     * name is never overwritten: the next free "name (n).ext" is used and returned.
     */
    suspend fun rename(context: Context, id: Long, newName: String): String = withContext(Dispatchers.IO) {
        val rt = Downloads.runtime(context)
        val wanted = FileNames.sanitize(newName)
        val t = rt.dao.get(id) ?: throw OpException("no such download")
        if (t.state != DownloadState.COMPLETED.name) {
            rt.mutate(id) { it.copy(displayName = wanted, nameFromUser = true) } ?: throw OpException("no such download")
            rt.events.info(id, "RENAMED", wanted)
            return@withContext wanted
        }
        val ref = t.destinationRef ?: throw OpException("the file is not available")
        val uri = Uri.parse(ref)
        val resolver = context.contentResolver
        var finalName = wanted
        var newRef = ref
        try {
            when {
                DocumentsContract.isDocumentUri(context, uri) -> {
                    val renamed = DocumentsContract.renameDocument(resolver, uri, wanted) ?: throw OpException("the storage provider refused the new name")
                    newRef = renamed.toString()
                    finalName = resolver.query(renamed, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: wanted
                }
                uri.authority == MediaStore.AUTHORITY -> {
                    val taken = resolver.query(uri, arrayOf(MediaStore.MediaColumns.RELATIVE_PATH), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                    val free = FileNames.deduplicate(wanted) { candidate -> mediaStoreNameTaken(context, taken, candidate) }
                    val v = ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, free) }
                    if (resolver.update(uri, v, null, null) <= 0) throw OpException("the file could not be renamed")
                    finalName = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: free
                }
                else -> {
                    // Android 8–9 FileProvider file under public Download.
                    val dir = legacyDirOf(t.destinationLabel)
                    val from = File(dir, FileNames.sanitize(t.displayName))
                    val free = FileNames.deduplicate(wanted) { File(dir, it).exists() }
                    val to = File(dir, free)
                    if (!from.isFile || to.canonicalFile.parentFile != dir.canonicalFile || !from.renameTo(to)) throw OpException("the file could not be renamed")
                    newRef = FileProvider.getUriForFile(context, rt.publisher.authority, to).toString()
                    finalName = free
                }
            }
        } catch (e: OpException) {
            throw e
        } catch (e: Exception) {
            throw OpException(e.message ?: e.javaClass.simpleName)
        }
        rt.mutate(id) { it.copy(displayName = finalName, destinationRef = newRef, nameFromUser = true) }
        rt.events.info(id, "RENAMED", finalName)
        finalName
    }

    private fun mediaStoreNameTaken(context: Context, relativePath: String?, name: String): Boolean {
        if (Build.VERSION.SDK_INT < 29 || relativePath == null) return false
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        return context.contentResolver.query(
            collection, arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?", arrayOf(name, relativePath), null,
        )?.use { it.moveToFirst() } ?: false
    }

    @Suppress("DEPRECATION")
    private fun legacyDirOf(label: String): File {
        val rel = Folders.cleanPath(label.removePrefix("Download/").removePrefix("Download")).ifEmpty { Publisher.SUBDIR }
        return File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), rel)
    }

    /**
     * C-0299: the folder of a download. A finished file is copied to [folder], checked by size, and the old copy is
     * deleted; an unfinished download keeps downloading (its partial file stays in app storage and the journal is
     * untouched) and is saved to [folder] when it completes.
     */
    suspend fun changeFolder(context: Context, id: Long, folder: FolderRef): String = withContext(Dispatchers.IO) {
        val rt = Downloads.runtime(context)
        val t = rt.dao.get(id) ?: throw OpException("no such download")
        if (t.state != DownloadState.COMPLETED.name) {
            R1acStore.setTaskStorage(context, id, folder, false)
            rt.mutate(id) { it.copy(destinationLabel = folder.label) }
            R1acStore.pushRecent(context, folder)
            return@withContext folder.label
        }
        val ref = t.destinationRef ?: throw OpException("the file is not available")
        val src = Uri.parse(ref)
        val resolver = context.contentResolver
        val size = runCatching { resolver.openFileDescriptor(src, "r")?.use { it.statSize } }.getOrNull() ?: -1L
        val published = try {
            val input = resolver.openInputStream(src) ?: throw OpException("the file cannot be read")
            input.use {
                StorageRouter.write(context, rt.publisher, folder, FileNames.sanitize(t.displayName), rt.publisher.mimeFor(t.displayName, t.mimeType), ConflictPolicy.RENAME, it, null)
            }
        } catch (e: OpException) {
            throw e
        } catch (e: Exception) {
            throw OpException(e.message ?: e.javaClass.simpleName)
        }
        val newUri = Uri.parse(published.uri)
        val newSize = runCatching { resolver.openFileDescriptor(newUri, "r")?.use { it.statSize } }.getOrNull() ?: -1L
        if (size >= 0 && newSize >= 0 && size != newSize) {
            runCatching { deleteUri(context, newUri) }
            throw OpException("the copy is incomplete ($newSize of $size bytes); the file was left where it was")
        }
        runCatching { deleteUri(context, src) }
        R1acStore.setTaskStorage(context, id, folder, false)
        R1acStore.pushRecent(context, folder)
        rt.mutate(id) { it.copy(destinationRef = published.uri, displayName = published.name, destinationLabel = folder.label, storageBackend = if (folder.isTree) "SAF" else "MEDIASTORE") }
        rt.events.info(id, "MOVED", folder.label)
        folder.label
    }

    private fun deleteUri(context: Context, uri: Uri) {
        if (DocumentsContract.isDocumentUri(context, uri)) DocumentsContract.deleteDocument(context.contentResolver, uri)
        else context.contentResolver.delete(uri, null, null)
    }

    /** Per-task save location chosen in the add dialog or by a site profile (C-0247 "unless a task sets another"; ADM-0113 cataloguing per task). */
    suspend fun setTaskStorage(context: Context, id: Long, folder: FolderRef?, cataloguing: Boolean?) = withContext(Dispatchers.IO) {
        R1acStore.setTaskStorage(context, id, folder, cataloguing)
        if (folder != null) {
            Downloads.runtime(context).mutate(id) { it.copy(destinationLabel = folder.label) }
            R1acStore.pushRecent(context, folder)
        }
    }

    /** C-0302: ids of finished downloads whose file is gone (deleted or moved outside the app). */
    suspend fun missingFiles(context: Context): Set<Long> = withContext(Dispatchers.IO) {
        val rt = Downloads.runtime(context)
        rt.dao.inStates(listOf(DownloadState.COMPLETED.name))
            // A ghost (docs/ORIGINAL_IDEAS.md 1) let its file go on purpose.
            .filter { t -> !rt.ideas.isGhost(t.id) && t.destinationRef?.let { !StorageRouter.exists(context, it) } ?: false }
            .map { it.id }.toSet()
    }

    /** Removes list entries only; files are not touched. */
    suspend fun removeEntries(context: Context, ids: Collection<Long>) = withContext(Dispatchers.IO) {
        val api = Downloads.api(context)
        for (id in ids) runCatching { api.delete(id, deleteFile = false) }
    }

    /** C-0307, called from the runtime tick: finished entries older than the chosen number of days leave the list. */
    internal fun autoCleanup(rt: DownloadsRuntime, now: Long) {
        val context = rt.context
        val p = R1acStore.prefs(context)
        val days = p.getInt(R1acStore.K_CLEAN_DAYS, 0)
        val live = rt.dao.all()
        R1acStore.pruneTasks(context, live.map { it.id }.toSet())
        if (days <= 0) return
        val withFiles = p.getBoolean(R1acStore.K_CLEAN_FILES, false)
        val finished = live.filter { it.state == DownloadState.COMPLETED.name }
        val expired = Cleanup.expired(finished.map { it.id to it.completedAt }, days, now).toSet()
        for (t in finished) {
            if (t.id !in expired) continue
            if (withFiles) t.destinationRef?.let { ref -> runCatching { deleteUri(context, Uri.parse(ref)) } }
            synchronized(rt.dbLock) {
                rt.dao.deleteSegments(t.id)
                rt.dao.delete(t.id)
            }
            rt.notifier.cancelAll(t.id)
        }
        if (expired.isNotEmpty()) rt.events.info(null, "AUTO_CLEANUP", "removed=${expired.size} olderThanDays=$days files=$withFiles")
    }

    /** Free bytes of the volume behind a save location, or null when unknown (SAF trees do not always tell). */
    fun freeBytes(context: Context, folder: FolderRef?): Long? = try {
        if (folder != null && folder.isTree) {
            val tree = Uri.parse(folder.value)
            val doc = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
            context.contentResolver.openFileDescriptor(doc, "r")?.use { pfd ->
                val st = android.system.Os.fstatvfs(pfd.fileDescriptor)
                st.f_bavail * st.f_bsize
            }
        } else {
            android.os.StatFs(Environment.getExternalStorageDirectory().path).availableBytes
        }
    } catch (e: Exception) {
        null
    }
}
