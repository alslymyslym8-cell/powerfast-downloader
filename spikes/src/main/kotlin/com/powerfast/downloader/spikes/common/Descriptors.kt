package com.powerfast.downloader.spikes.common

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.MediaStore
import java.io.Closeable
import java.nio.channels.FileChannel

/** A writable file on one storage back-end, opened as a FileChannel (ADR-006 back-ends). */
class OpenedTarget(val label: String, val channel: FileChannel, private val closer: Closeable, private val remover: () -> Unit) : Closeable {
    override fun close() {
        try { channel.close() } catch (_: Exception) { }
        try { closer.close() } catch (_: Exception) { }
    }

    fun delete() {
        try { remover() } catch (_: Exception) { }
    }
}

object Targets {
    fun file(label: String, f: java.io.File): OpenedTarget {
        f.parentFile?.mkdirs()
        val raf = java.io.RandomAccessFile(f, "rw")
        return OpenedTarget(label, raf.channel, raf) { f.delete() }
    }

    private fun fromPfd(label: String, pfd: ParcelFileDescriptor, remover: () -> Unit): OpenedTarget {
        val os = ParcelFileDescriptor.AutoCloseOutputStream(pfd)
        return OpenedTarget(label, os.channel, os, remover)
    }

    /** MediaStore Downloads entry, IS_PENDING until closed (Android 10+). [volume] null = primary. */
    fun mediaStore(c: Context, name: String, volume: String? = null): OpenedTarget? = mediaStoreCreate(c, name, volume)?.first

    fun mediaStoreCreate(c: Context, name: String, volume: String? = null): Pair<OpenedTarget, Uri>? {
        if (Build.VERSION.SDK_INT < 29) return null
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/PowerFastSpikes")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val collection = if (volume == null) MediaStore.Downloads.EXTERNAL_CONTENT_URI else MediaStore.Downloads.getContentUri(volume)
        val uri = c.contentResolver.insert(collection, values) ?: return null
        val pfd = c.contentResolver.openFileDescriptor(uri, "rw") ?: return null
        return fromPfd("MediaStore", pfd) { c.contentResolver.delete(uri, null, null) } to uri
    }

    /** Re-opens an existing content URI (MediaStore or SAF) for writing without truncation. */
    fun reopen(c: Context, label: String, uri: Uri): OpenedTarget? {
        val pfd = c.contentResolver.openFileDescriptor(uri, "rw") ?: return null
        return fromPfd(label, pfd) { }
    }

    /** Creates a document in a SAF tree the user picked. */
    fun safCreate(c: Context, tree: Uri, name: String): Pair<OpenedTarget, Uri>? {
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val doc = DocumentsContract.createDocument(c.contentResolver, parent, "application/octet-stream", name) ?: return null
        val pfd = c.contentResolver.openFileDescriptor(doc, "rw") ?: return null
        return fromPfd("SAF", pfd) { DocumentsContract.deleteDocument(c.contentResolver, doc) } to doc
    }
}
