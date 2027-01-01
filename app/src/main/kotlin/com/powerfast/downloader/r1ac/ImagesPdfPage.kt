package com.powerfast.downloader.r1ac

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.googlecode.tesseract.android.TessBaseAPI
import com.powerfast.downloader.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun ImagesPdfPage(onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var images by rememberSaveable { mutableStateOf(arrayListOf<Uri>()) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<Int?>(null) }
    var recognized by remember { mutableStateOf("") }

    fun runTask(error: Int, task: suspend () -> Int?) {
        busy = true
        status = null
        scope.launch {
            try {
                status = task()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                status = error
            } catch (_: LinkageError) {
                status = error
            } finally {
                busy = false
            }
        }
    }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { selected ->
        if (selected.isNotEmpty()) {
            images = ArrayList(selected)
            recognized = ""
            status = null
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val pages = images.toList()
        runTask(R.string.images_failed) {
            withContext(Dispatchers.IO) {
                val temp = File.createTempFile("pages-", ".pdf", app.cacheDir)
                try {
                    exportPages(app.contentResolver, pages, temp)
                    requireNotNull(app.contentResolver.openOutputStream(uri, "wt")).use { output ->
                        temp.inputStream().use { it.copyTo(output) }
                    }
                } finally {
                    temp.delete()
                }
            }
            R.string.images_saved
        }
    }
    val saveText = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = recognized
        runTask(R.string.ocr_save_failed) {
            withContext(Dispatchers.IO) {
                require(text.isNotBlank())
                requireNotNull(app.contentResolver.openOutputStream(uri, "wt")).bufferedWriter().use {
                    it.write(text)
                }
            }
            R.string.ocr_saved
        }
    }
    R1acPage(stringResource(R.string.images_pdf), onBack) {
        BodyNote(stringResource(R.string.images_pdf_note))
        Button(enabled = !busy, onClick = { pick.launch(arrayOf("image/*")) }) {
            Text(stringResource(R.string.images_pick))
        }
        if (images.isNotEmpty()) {
            Button(enabled = !busy, onClick = { save.launch("PowerFast.pdf") }) {
                Text(stringResource(R.string.images_save, images.size))
            }
            Button(enabled = !busy, onClick = {
                val pages = images.toList()
                runTask(R.string.ocr_failed) {
                    recognized = withContext(Dispatchers.IO) { recognizeImages(app, pages) }
                    if (recognized.isBlank()) R.string.ocr_empty else null
                }
            }) {
                Text(stringResource(R.string.ocr_extract))
            }
        }
        if (busy) LinearProgressIndicator()
        status?.let { BodyNote(stringResource(it)) }
        if (recognized.isNotBlank()) {
            Button(enabled = !busy, onClick = { saveText.launch("PowerFast.txt") }) {
                Text(stringResource(R.string.ocr_save))
            }
            SelectionContainer { Text(recognized) }
        }
    }
}

private fun exportPages(resolver: ContentResolver, images: List<Uri>, output: File) {
    require(images.isNotEmpty())
    val document = PdfDocument()
    try {
        images.forEachIndexed { index, uri ->
            val image = decodePage(resolver, uri)
            try {
                val scale = 842f / maxOf(image.width, image.height)
                val width = (scale * image.width).toInt().coerceAtLeast(1)
                val height = (scale * image.height).toInt().coerceAtLeast(1)
                val page = document.startPage(PdfDocument.PageInfo.Builder(width, height, index + 1).create())
                try {
                    page.canvas.drawBitmap(image, null, RectF(0f, 0f, width.toFloat(), height.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
                } finally {
                    document.finishPage(page)
                }
            } finally {
                image.recycle()
            }
        }
        output.outputStream().use { document.writeTo(it) }
    } finally {
        document.close()
    }
}

private fun decodePage(resolver: ContentResolver, uri: Uri): Bitmap {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    require(options.outWidth > 0 && options.outHeight > 0)
    options.inJustDecodeBounds = false
    while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize.coerceAtLeast(1) > 2048) {
        options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
    }
    return requireNotNull(resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    })
}

/** A reader for [languages]; the caller recycles it. */
internal fun ocrEngine(app: Context, languages: String): TessBaseAPI {
    // Tesseract needs a filesystem path. Publish only complete files across simultaneous screens.
    val root = File(app.noBackupFilesDir, "ocr-fast-v1")
    val data = File(root, "tessdata")
    check(data.mkdirs() || data.isDirectory)
    for (language in listOf("ara", "eng")) {
        val model = File(data, "$language.traineddata")
        if (model.isFile) continue
        val temp = File.createTempFile("ocr", ".tmp", data)
        try {
            app.assets.open("tessdata/${model.name}").use { input ->
                temp.outputStream().use { input.copyTo(it) }
            }
            check(temp.renameTo(model) || model.isFile)
        } finally {
            temp.delete()
        }
    }
    val engine = TessBaseAPI()
    if (!engine.init(root.absolutePath, languages)) { engine.recycle(); throw IllegalStateException("text reader") }
    return engine
}

private suspend fun recognizeImages(app: Context, pages: List<Uri>): String {
    val engine = ocrEngine(app, "ara+eng")
    try {
        val results = mutableListOf<String>()
        for (uri in pages) {
            currentCoroutineContext().ensureActive()
            val image = decodePage(app.contentResolver, uri)
            try {
                engine.setImage(image)
                results.add(engine.getUTF8Text().orEmpty().trim())
            } finally {
                image.recycle()
                engine.clear()
            }
        }
        return results.joinToString("\n\n").trim()
    } finally {
        engine.recycle()
    }
}
