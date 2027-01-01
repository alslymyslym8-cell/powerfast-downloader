package com.powerfast.downloader.ideas

import android.Manifest
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.RectF
import android.net.Uri
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.CalendarContract
import android.provider.DocumentsContract.Document
import android.provider.DocumentsContract.Root
import android.provider.DocumentsProvider
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.powerfast.core.ideas.CalendarLinks
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import java.io.FileNotFoundException
import java.time.ZonedDateTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Idea 1: PowerFast as a place in Android's own file picker. Finished files open as they are; a ghost is downloaded
 * again when an app opens it, and that app waits. Only apps the user picked a file for can read, and only that file.
 */
class GhostProvider : DocumentsProvider() {
    override fun onCreate() = true

    private fun items(): List<DownloadItem> = runBlocking { AppGraph.api.downloads.first() }.filter { it.state == DownloadState.COMPLETED || IdeaApp.core.isGhost(it.id) }

    override fun queryRoots(projection: Array<out String>?): Cursor = MatrixCursor(projection ?: arrayOf(Root.COLUMN_ROOT_ID, Root.COLUMN_TITLE, Root.COLUMN_DOCUMENT_ID, Root.COLUMN_FLAGS, Root.COLUMN_ICON, Root.COLUMN_MIME_TYPES)).apply {
        newRow().add(Root.COLUMN_ROOT_ID, ROOT).add(Root.COLUMN_TITLE, context!!.getString(R.string.app_name)).add(Root.COLUMN_DOCUMENT_ID, ROOT)
            .add(Root.COLUMN_FLAGS, Root.FLAG_SUPPORTS_RECENTS or Root.FLAG_SUPPORTS_SEARCH).add(Root.COLUMN_ICON, R.mipmap.ic_launcher).add(Root.COLUMN_MIME_TYPES, "*/*")
    }

    private fun table(projection: Array<out String>?) = MatrixCursor(projection ?: arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE, Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED, Document.COLUMN_FLAGS, Document.COLUMN_SUMMARY))

    private fun MatrixCursor.add(i: DownloadItem) {
        val ghost = IdeaApp.core.ghosts.value[i.id]
        newRow().add(Document.COLUMN_DOCUMENT_ID, i.id.toString()).add(Document.COLUMN_DISPLAY_NAME, i.fileName).add(Document.COLUMN_MIME_TYPE, mime(i)).add(Document.COLUMN_SIZE, ghost?.size ?: i.totalBytes)
            .add(Document.COLUMN_LAST_MODIFIED, i.completedAtMillis ?: i.createdAtMillis).add(Document.COLUMN_FLAGS, 0).add(Document.COLUMN_SUMMARY, if (ghost != null) context!!.getString(R.string.id_ghost_summary) else null)
    }

    private fun mime(i: DownloadItem) = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(i.fileName.substringAfterLast('.', "").lowercase()) ?: i.mimeType?.substringBefore(';') ?: "application/octet-stream"

    override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor = table(projection).apply {
        if (documentId == ROOT) newRow().add(Document.COLUMN_DOCUMENT_ID, ROOT).add(Document.COLUMN_DISPLAY_NAME, context!!.getString(R.string.app_name)).add(Document.COLUMN_MIME_TYPE, Document.MIME_TYPE_DIR).add(Document.COLUMN_FLAGS, 0)
        else add(item(documentId))
    }

    override fun queryChildDocuments(parentDocumentId: String, projection: Array<out String>?, sortOrder: String?): Cursor = table(projection).apply { items().sortedByDescending { it.completedAtMillis ?: 0 }.forEach { add(it) } }
    override fun queryRecentDocuments(rootId: String, projection: Array<out String>?): Cursor = table(projection).apply { items().sortedByDescending { it.completedAtMillis ?: 0 }.take(30).forEach { add(it) } }
    override fun querySearchDocuments(rootId: String, query: String, projection: Array<out String>?): Cursor = table(projection).apply { items().filter { it.fileName.contains(query, true) }.take(100).forEach { add(it) } }
    override fun isChildDocument(parentDocumentId: String, documentId: String) = parentDocumentId == ROOT

    private fun item(id: String) = items().firstOrNull { it.id.toString() == id } ?: throw FileNotFoundException(id)

    override fun openDocument(documentId: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor {
        if (mode != "r") throw FileNotFoundException("only for reading")
        val i = item(documentId)
        val uri = runBlocking {
            if (IdeaApp.core.isGhost(i.id)) {
                // The other app waits; when it gives up, the download goes on and the file is here next time.
                val work = Lab.scope.launch { IdeaApp.back(i.id) }
                while (work.isActive) { signal?.throwIfCanceled(); delay(200) }
                if (IdeaApp.core.isGhost(i.id)) throw FileNotFoundException("the file did not come back")
            }
            AppGraph.api.openTarget(i.id)
        } ?: throw FileNotFoundException(documentId)
        IdeaApp.opened(i.id)
        return context!!.contentResolver.openFileDescriptor(Uri.parse(uri), "r") ?: throw FileNotFoundException(documentId)
    }

    override fun openDocumentThumbnail(documentId: String?, sizeHint: Point?, signal: CancellationSignal?): AssetFileDescriptor = throw FileNotFoundException()

    private companion object { const val ROOT = "powerfast" }
}

/** Idea 15 as the wallpaper of the phone. Draws only when it is seen and something changed. */
class DevelopWallpaper : WallpaperService() {
    override fun onCreateEngine(): Engine = Painter()

    private inner class Painter : Engine() {
        private var job: Job? = null
        private val ui = Handler(Looper.getMainLooper())

        override fun onVisibilityChanged(visible: Boolean) {
            job?.cancel()
            if (!visible) return
            Posters.wanted = true
            draw(Posters.now.value)
            job = Lab.scope.launch {
                var last: Posters.Now? = null
                while (isActive) { val n = Posters.now.value; if (n !== last) { last = n; ui.post { if (isVisible) draw(n) } }; delay(2_000) }
            }
        }

        override fun onSurfaceChanged(h: SurfaceHolder, format: Int, w: Int, height: Int) = draw(Posters.now.value)
        override fun onDestroy() { job?.cancel(); if (!isPreview) Posters.wanted = false; super.onDestroy() }

        private fun draw(n: Posters.Now?) {
            val h = surfaceHolder
            val c = runCatching { h.lockCanvas() }.getOrNull() ?: return
            try {
                val all = RectF(0f, 0f, c.width.toFloat(), c.height.toFloat())
                Posters.draw(c, n?.picture ?: idle, n?.cells ?: full, all)
                if (n != null && n.cells.any { it < 1f }) c.drawRect(0f, c.height - 6f, c.width * n.cells.average().toFloat(), c.height.toFloat(), Paint().apply { color = Color.WHITE; alpha = 180 })
            } finally {
                runCatching { h.unlockCanvasAndPost(c) }
            }
        }
    }

    private val idle by lazy { Posters.painted("PowerFast") }
    private val full = FloatArray(Posters.COLUMNS * Posters.ROWS) { 1f }
}

/** Idea 10: looks at tomorrow's appointments on Wi-Fi and gets the files that are linked there. */
class CalendarJob : JobService() {
    private var work: Job? = null
    override fun onStartJob(p: JobParameters): Boolean {
        work = Lab.scope.launch { try { run() } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e } finally { jobFinished(p, false) } }
        return true
    }
    override fun onStopJob(p: JobParameters): Boolean { work?.cancel(); return true }

    companion object {
        private const val ID = 0x1d10
        val on get() = Lab.get("calendar") == "1"
        fun allowed(c: Context) = c.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

        fun plan(c: Context) {
            val js = c.getSystemService(JobScheduler::class.java)
            if (!on) { js.cancel(ID); return }
            if (js.getPendingJob(ID) != null) return
            js.schedule(JobInfo.Builder(ID, ComponentName(c, CalendarJob::class.java)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED).setPeriodic(4 * 3_600_000L).setPersisted(false).build())
        }

        fun find(c: Context): List<CalendarLinks.Find> {
            val day = CalendarLinks.tomorrow(ZonedDateTime.now())
            val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().also { ContentUris.appendId(it, day.first); ContentUris.appendId(it, day.last) }.build()
            val i = CalendarContract.Instances.EVENT_ID; val t = CalendarContract.Instances.TITLE; val d = CalendarContract.Instances.DESCRIPTION; val l = CalendarContract.Instances.EVENT_LOCATION; val b = CalendarContract.Instances.BEGIN
            val events = c.contentResolver.query(uri, arrayOf(i, t, d, l, b), null, null, "$b ASC")?.use { q ->
                generateSequence { if (q.moveToNext()) CalendarLinks.Event(q.getLong(0), q.getString(1).orEmpty(), q.getString(2).orEmpty() + "\n" + q.getString(3).orEmpty(), q.getLong(4)) else null }.toList()
            }.orEmpty()
            return CalendarLinks.find(events)
        }

        /** Gets [f] before its appointment. False when it is already in the list. */
        suspend fun get(f: CalendarLinks.Find): Boolean {
            if (IdeaApp.items().any { it.url == f.url }) return false
            AppGraph.api.add(AddRequest(url = f.url, networkRule = NetworkRule.WIFI_ONLY, onDuplicate = ConflictPolicy.SKIP))
            return true
        }

        suspend fun run() {
            val c = Lab.app
            if (!on || !allowed(c)) return
            val all = find(c)
            val new = all.filter { CalendarLinks.sure(it.url) }.filter { runCatching { get(it) }.getOrDefault(false) }
            if (new.isNotEmpty()) IdeaApp.notify(ID, c.getString(R.string.id_cal_title), c.getString(R.string.id_cal_got, new.size, new.map { it.event.title }.distinct().joinToString(", ")), IdeasScreenIntent.of(c, Idea.CALENDAR))
        }
    }
}

internal object IdeasScreenIntent { fun of(c: Context, i: Idea): Intent = R1ab.screenIntent(c, R1ab.ROUTE_IDEAS).putExtra(R1ab.EXTRA_TEXT, i.name) }

