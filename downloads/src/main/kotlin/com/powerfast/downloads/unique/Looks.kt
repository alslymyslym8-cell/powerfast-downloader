package com.powerfast.downloads.unique

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.powerfast.core.unique.LookAlike
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.DownloadState

/** R16 on Android: small grey copies of finished pictures and of five moments of finished videos. */
internal object Looks {
    private const val LIMIT = 2_000

    fun groups(rt: DownloadsRuntime): List<List<Long>> {
        val all = rt.dao.inStates(listOf(DownloadState.COMPLETED.name)).takeLast(LIMIT).mapNotNull { t -> runCatching { entry(rt, t) }.getOrNull() }
        return LookAlike.groups(all)
    }

    private fun entry(rt: DownloadsRuntime, t: TaskEntity): LookAlike.Entry<Long>? {
        val uri = Uri.parse(t.destinationRef ?: return null)
        val mime = rt.publisher.mimeFor(t.displayName, t.mimeType)
        return when {
            mime.startsWith("image/") -> picture(rt, uri)?.let { b -> print(b)?.let { LookAlike.Entry(t.id, listOf(it)) } }
            mime.startsWith("video/") -> video(rt, t.id, uri)
            else -> null
        }
    }

    private fun picture(rt: DownloadsRuntime, uri: Uri): Bitmap? {
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        rt.context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, size) }
        if (size.outWidth <= 0) return null
        var sample = 1
        while (minOf(size.outWidth, size.outHeight) / (sample * 2) >= LookAlike.SIDE * 8) sample *= 2
        return rt.context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    }

    private fun video(rt: DownloadsRuntime, id: Long, uri: Uri): LookAlike.Entry<Long>? {
        val m = MediaMetadataRetriever()
        try {
            m.setDataSource(rt.context, uri)
            val ms = m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.takeIf { it > 0 } ?: return null
            val prints = listOf(10, 30, 50, 70, 90).map { p -> m.getFrameAtTime(ms * 10 * p, MediaMetadataRetriever.OPTION_CLOSEST)?.let(::print) ?: return null }
            return LookAlike.Entry(id, prints, ms)
        } finally {
            m.release()
        }
    }

    /** The average brightness of 9 by 9 fields. */
    private fun print(b: Bitmap): LookAlike.Print? {
        val n = LookAlike.SIDE
        val soft = if (b.config == Bitmap.Config.HARDWARE) b.copy(Bitmap.Config.ARGB_8888, false) else b
        try {
            val w = soft.width; val h = soft.height
            if (w < n || h < n) return null
            val sum = LongArray(n * n); val count = LongArray(n * n)
            val line = IntArray(w)
            for (y in 0 until h) {
                soft.getPixels(line, 0, w, 0, y, w, 1)
                val row = y * n / h * n
                for (x in 0 until w) {
                    val c = line[x]
                    val at = row + x * n / w
                    sum[at] += 299L * (c shr 16 and 255) + 587L * (c shr 8 and 255) + 114L * (c and 255)
                    count[at]++
                }
            }
            return LookAlike.print(IntArray(n * n) { (sum[it] / count[it] / 1000).toInt() })
        } finally {
            if (soft !== b) soft.recycle()
            b.recycle()
        }
    }
}
