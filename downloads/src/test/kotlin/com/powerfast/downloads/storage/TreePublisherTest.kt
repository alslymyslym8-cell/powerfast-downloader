package com.powerfast.downloads.storage

import android.content.Context
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.DocumentsProvider
import androidx.test.core.app.ApplicationProvider
import com.powerfast.model.ConflictPolicy
import java.io.File
import java.io.FileNotFoundException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowContentResolver

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class TreePublisherTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val provider = TestDocuments()
    private val tree = DocumentsContract.buildTreeDocumentUri(AUTHORITY, "root")

    @Before fun installProvider() {
        val info = ProviderInfo().apply {
            authority = AUTHORITY
            exported = true
            grantUriPermissions = true
            readPermission = android.Manifest.permission.MANAGE_DOCUMENTS
            writePermission = android.Manifest.permission.MANAGE_DOCUMENTS
        }
        provider.attachInfo(context, info)
        ShadowContentResolver.registerProviderInternal(AUTHORITY, provider)
    }

    @Test fun preservesBytesAndKeepsTheOriginalOnWriteFailure() {
        val body = ByteArray(131073) { (it % 251).toByte() }
        val stage = File(context.cacheDir, "part").apply { writeBytes(body) }
        val publisher = Publisher(context)
        val result = publisher.publish(stage, "ملف.bin", null, ConflictPolicy.RENAME, tree.toString())
        assertEquals("ملف.bin", result.name)
        assertArrayEquals(body, provider.dir.resolve(result.name).readBytes())
        assertFalse(stage.exists())

        stage.writeBytes(byteArrayOf(4, 5, 6))
        provider.failWrite = true
        assertTrue(runCatching { publisher.publish(stage, result.name, null, ConflictPolicy.OVERWRITE, tree.toString()) }.isFailure)
        assertArrayEquals(body, provider.dir.resolve(result.name).readBytes())
        assertArrayEquals(byteArrayOf(4, 5, 6), stage.readBytes())
        assertEquals(listOf(result.name), provider.dir.list().orEmpty().toList())
    }

    private class TestDocuments : DocumentsProvider() {
        lateinit var dir: File
        var failWrite = false
        override fun onCreate(): Boolean {
            dir = File(requireNotNull(context).cacheDir, "user-selected-folder").apply { mkdirs() }
            return true
        }
        override fun isChildDocument(parentDocumentId: String, documentId: String) = parentDocumentId == "root"
        override fun queryRoots(projection: Array<out String>?): Cursor = MatrixCursor(projection ?: emptyArray<String>())
        override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor = rows(listOf(documentId), projection)
        override fun queryChildDocuments(parentDocumentId: String, projection: Array<out String>?, sortOrder: String?): Cursor =
            rows(dir.list().orEmpty().toList(), projection)
        private fun rows(names: List<String>, projection: Array<out String>?): Cursor {
            val columns = projection ?: arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME)
            return MatrixCursor(columns).apply {
                for (name in names) {
                    addRow(columns.map { if (it == Document.COLUMN_MIME_TYPE) "application/octet-stream" else name })
                }
            }
        }
        override fun createDocument(parentDocumentId: String, mimeType: String, displayName: String): String {
            check(parentDocumentId == "root" && dir.resolve(displayName).createNewFile())
            return displayName
        }
        override fun openDocument(documentId: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor {
            if (failWrite) throw FileNotFoundException("simulated provider failure")
            return ParcelFileDescriptor.open(dir.resolve(documentId), ParcelFileDescriptor.parseMode(mode))
        }
        override fun deleteDocument(documentId: String) { check(dir.resolve(documentId).delete()) }
    }

    companion object { private const val AUTHORITY = "com.powerfast.downloads.folder-test" }
}
