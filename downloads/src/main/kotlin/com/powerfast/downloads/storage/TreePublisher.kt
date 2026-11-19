package com.powerfast.downloads.storage

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import com.powerfast.core.util.Conflict
import com.powerfast.core.util.ConflictRules
import com.powerfast.core.util.FileNames
import com.powerfast.model.ConflictPolicy
import java.io.File
import java.io.IOException

/** Final publication through a persisted ACTION_OPEN_DOCUMENT_TREE grant (including removable volumes). */
internal class TreePublisher(private val resolver: ContentResolver) {
    fun publish(src: File, tree: Uri, name: String, mime: String, policy: ConflictPolicy): Publisher.Published {
        val folderId = DocumentsContract.getTreeDocumentId(tree)
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, folderId)
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, folderId)
        val names = mutableSetOf<String>()
        var existing: Uri? = null
        val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
        val cursor = resolver.query(children, columns, null, null, null) ?: throw IOException("cannot list the selected folder")
        cursor.use {
            while (it.moveToNext()) {
                val displayName = it.getString(1) ?: continue
                names += displayName
                if (displayName == name && it.getString(2) != Document.MIME_TYPE_DIR) {
                    existing = DocumentsContract.buildDocumentUriUsingTree(tree, it.getString(0))
                }
            }
        }
        val old = existing
        val decision = ConflictRules.onExistingFile(Conflict.valueOf(policy.name), old != null)
        if (old != null && decision == ConflictRules.FileDecision.KEEP_EXISTING) {
            src.delete()
            return Publisher.Published(old.toString(), name, keptExisting = true)
        }
        // Create a separate document even for OVERWRITE, so failed writes preserve the original.
        val proposed = FileNames.deduplicate(name) { it in names }
        var doc = DocumentsContract.createDocument(resolver, parent, mime, proposed)
            ?: throw IOException("cannot create a document in the selected folder")
        try {
            val output = resolver.openOutputStream(doc, "w") ?: throw IOException("cannot write the new document")
            output.use { out -> src.inputStream().use { input -> input.copyTo(out) } }
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, doc) }
            throw e
        }
        if (old != null && decision == ConflictRules.FileDecision.OVERWRITE &&
            runCatching { DocumentsContract.deleteDocument(resolver, old) }.getOrDefault(false)) {
            doc = runCatching { DocumentsContract.renameDocument(resolver, doc, name) }.getOrNull() ?: doc
        }
        val actualName = runCatching {
            resolver.query(doc, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }.getOrNull() ?: proposed
        src.delete()
        return Publisher.Published(doc.toString(), actualName)
    }
}
