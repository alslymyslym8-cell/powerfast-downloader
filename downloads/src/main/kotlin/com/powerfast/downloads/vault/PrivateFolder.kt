package com.powerfast.downloads.vault

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.PublishedFile
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.security.SecureRandom

/** Private downloads carry their mark in the public id, so it survives restarts and a rebuilt queue without a new column. */
internal object PrivateId {
    private const val PREFIX = "pv-"
    fun new(): String = PREFIX + ByteArray(12).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(java.util.Locale.ROOT, it) }
    fun isPrivate(publicId: String): Boolean = publicId.startsWith(PREFIX)
}

/**
 * The private folder (main process only): files kept in the app's internal storage and shown only inside the app,
 * after the password. Files can be added while it is locked; listing them needs [unlocked].
 */
class PrivateFolder private constructor(private val context: Context) {
    private val prefs = context.getSharedPreferences("pf_private_folder", Context.MODE_PRIVATE)
    internal val files = VaultFiles(File(context.filesDir, DIR))
    private val lock = VaultLock(object : VaultStore {
        override fun get(key: String): String? = prefs.getString(key, null)
        override fun put(values: Map<String, String?>) {
            prefs.edit().apply { values.forEach { (k, v) -> putString(k, v) } }.commit()
        }
    })

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked.asStateFlow()
    private val _items = MutableStateFlow<List<PrivateFile>>(emptyList())
    /** Empty while locked. */
    val items: StateFlow<List<PrivateFile>> = _items.asStateFlow()

    val hasPassword: Boolean get() = lock.isSet
    fun waitSeconds(): Long = lock.waitSeconds()

    var fingerprint: Boolean
        get() = prefs.getBoolean(FINGERPRINT, false)
        set(v) { prefs.edit().putBoolean(FINGERPRINT, v).apply() }

    suspend fun createPassword(password: String) = withContext(Dispatchers.Default) { lock.create(password) }

    suspend fun unlock(password: String): VaultLock.Result = withContext(Dispatchers.Default) { lock.check(password) }.also { if (it == VaultLock.Result.Ok) open() }

    /** After the system confirmed the fingerprint. */
    suspend fun unlockWithFingerprint() { if (fingerprint && hasPassword) open() }

    suspend fun changePassword(old: String, new: String): VaultLock.Result = withContext(Dispatchers.Default) { lock.change(old, new) }

    private suspend fun open() {
        val list = withContext(Dispatchers.IO) { files.list() }
        _unlocked.value = true
        _items.value = list
    }

    fun lock() {
        _unlocked.value = false
        _items.value = emptyList()
    }

    @Volatile private var leftAt = 0L
    @Volatile private var expectReturn = false

    /** The app itself opens a file picker or another app: coming back within a minute needs no new password. */
    fun expectReturn() { expectReturn = true }

    /** The app's window is no longer visible. */
    fun onLeave() {
        leftAt = SystemClock.elapsedRealtime()
        if (!expectReturn) lock()
    }

    fun onReturn() {
        if (expectReturn && SystemClock.elapsedRealtime() - leftAt > RETURN_MS) lock()
        expectReturn = false
    }

    internal fun changed() { if (_unlocked.value) _items.value = files.list() }

    /** Forgotten password: deletes every private file and the password. Running private downloads go too. */
    suspend fun eraseEverything() = withContext(Dispatchers.IO) {
        val rt = Downloads.runtime(context)
        for (t in rt.dao.all()) if (PrivateId.isPrivate(t.publicId)) rt.api.delete(t.id, deleteFile = true)
        files.clear()
        lock.clear()
        fingerprint = false
        lock()
    }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        files.remove(id)
        changed()
    }

    fun fileOf(item: PrivateFile): File = files.file(item.id)

    /** A one-time readable address for another app; the caller grants it for that app only. */
    fun shareUri(item: PrivateFile): Uri = FileProvider.getUriForFile(context, authority(), fileOf(item), item.name)

    private fun authority() = Downloads.runtime(context).publisher.authority

    /** Takes a finished file of another engine (streams). [src] is gone on success. */
    suspend fun take(src: File, name: String, mime: String?) = withContext(Dispatchers.IO) {
        val p = Downloads.runtime(context).publisher
        val clean = FileNames.sanitize(name)
        files.moveIn(PrivateId.new(), src, clean, p.mimeFor(clean, mime))
        changed()
    }

    /** Moves a private file to public Download/PowerFast. */
    suspend fun moveOut(item: PrivateFile): PublishedFile = withContext(Dispatchers.IO) {
        val p = Downloads.runtime(context).publisher.publish(fileOf(item), item.name, item.mime, ConflictPolicy.RENAME, keepSource = true)
        files.remove(item.id)
        changed()
        PublishedFile(p.uri, p.name)
    }

    /** Moves a finished public download in and takes it off the list. Fails, changing nothing, when the public copy cannot be deleted. */
    suspend fun moveIn(downloadId: Long) = withContext(Dispatchers.IO) {
        val rt = Downloads.runtime(context)
        val t = rt.dao.get(downloadId)?.takeIf { it.state == DownloadState.COMPLETED.name } ?: throw IOException("the download is not finished")
        val uri = Uri.parse(t.destinationRef ?: throw IOException("the file is not available"))
        val id = copyIn(uri, t.displayName, rt.publisher.mimeFor(t.displayName, t.mimeType))
        if (!deleteSource(uri)) {
            files.remove(id)
            throw IOException("Android did not allow deleting the public copy")
        }
        if (Build.VERSION.SDK_INT <= 28) {
            // The file went, but the gallery still lists its name; scanning a missing file does not remove the entry.
            // The path comes from our own FileProvider address (pf_download_paths.xml), so it is right for every folder.
            val root = if (uri.pathSegments.firstOrNull() == "downloads") "Download/PowerFast" else "Download"
            val old = File(File(Environment.getExternalStorageDirectory(), root), uri.pathSegments.drop(1).joinToString("/"))
            @Suppress("DEPRECATION")
            runCatching { context.contentResolver.delete(MediaStore.Files.getContentUri("external"), MediaStore.MediaColumns.DATA + " = ?", arrayOf(old.path)) }
        }
        rt.api.delete(downloadId, deleteFile = false)
        rt.events.forget(downloadId)
        changed()
    }

    /** Moves a file the user picked in. False: it was copied, but the original could not be deleted. */
    suspend fun import(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }
        val clean = FileNames.sanitize(name?.takeIf { it.isNotBlank() } ?: "file")
        copyIn(uri, clean, Downloads.runtime(context).publisher.mimeFor(clean, context.contentResolver.getType(uri)))
        changed()
        deleteSource(uri)
    }

    private fun copyIn(uri: Uri, name: String, mime: String): String {
        val id = PrivateId.new()
        val size = runCatching { context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } }.getOrNull() ?: -1L
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException("the file cannot be read")
        input.use { files.copyFrom(id, it, name, mime, size) }
        return id
    }

    private fun deleteSource(uri: Uri): Boolean = try {
        if (DocumentsContract.isDocumentUri(context, uri)) DocumentsContract.deleteDocument(context.contentResolver, uri)
        else context.contentResolver.delete(uri, null, null) > 0
    } catch (e: Exception) {
        false
    }

    companion object {
        internal const val DIR = "private/files"
        internal const val PARTIAL = "private/partial"
        private const val FINGERPRINT = "fingerprint"
        private const val RETURN_MS = 60_000L

        @Volatile private var instance: PrivateFolder? = null
        fun get(context: Context): PrivateFolder =
            instance ?: synchronized(this) { instance ?: PrivateFolder(context.applicationContext).also { it.files.sweep(); instance = it } }
    }
}
