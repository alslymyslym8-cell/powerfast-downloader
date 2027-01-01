package com.powerfast.torrent.android

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

/** The files below a folder the user picked (X04). */
internal object TreeFiles {
    class Item(val path: String, val size: Long, val uri: Uri)

    fun list(context: Context, tree: Uri, max: Int = 20_000): List<Item> {
        val out = ArrayList<Item>()
        val open = ArrayDeque(listOf(DocumentsContract.getTreeDocumentId(tree) to ""))
        val cols = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_SIZE)
        while (open.isNotEmpty() && out.size < max) {
            val (id, path) = open.removeFirst()
            context.contentResolver.query(DocumentsContract.buildChildDocumentsUriUsingTree(tree, id), cols, null, null, null)?.use { c ->
                while (c.moveToNext() && out.size < max) {
                    val name = path + c.getString(1)
                    if (c.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR) { if (name.count { it == '/' } < 12) open.addLast(c.getString(0) to "$name/") }
                    else out += Item(name, c.getLong(3), DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)))
                }
            }
        }
        return out
    }
}
