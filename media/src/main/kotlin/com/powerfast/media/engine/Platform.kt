package com.powerfast.media.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import com.powerfast.media.core.ByteSource
import com.powerfast.media.core.Codecs
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.IntegrityWarning
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackType
import com.powerfast.media.core.plan.AndroidMime
import com.powerfast.media.core.plan.DeviceCodecs
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

internal const val TAG = "PfMedia"

/** Decoders and encoders of this device, from MediaCodecList (queried once). */
internal class AndroidDeviceCodecs : DeviceCodecs {
    private val decoders = HashSet<String>()
    private val encoders = HashSet<String>()

    init {
        try {
            for (info in MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos) {
                val set = if (info.isEncoder) encoders else decoders
                info.supportedTypes.forEach { set += it.lowercase() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "codec list not available", e)
        }
    }

    override fun hasDecoder(codec: String): Boolean = AndroidMime.of(codec)?.let { it in decoders } ?: false
    override fun hasEncoder(codec: String): Boolean = AndroidMime.of(codec)?.let { it in encoders } ?: false
}

/** A content:// document as random-access bytes (the provider must give a seekable descriptor). */
internal class DescriptorSource(private val pfd: ParcelFileDescriptor) : ByteSource {
    private val stream = FileInputStream(pfd.fileDescriptor)
    private val channel: FileChannel = stream.channel
    override val size: Long = try { channel.size() } catch (e: Exception) { -1 }

    override fun read(position: Long, buffer: ByteArray, offset: Int, length: Int): Int =
        channel.read(ByteBuffer.wrap(buffer, offset, length), position)

    override fun close() {
        runCatching { stream.close() }
        runCatching { pfd.close() }
    }
}

/** Fallback inspection with the platform extractor, for containers :media-core does not read (ASF, FLV, 3GP variants, AMR, MIDI…). */
internal object PlatformInspector {
    private fun MediaFormat.int(key: String): Int? = if (containsKey(key)) runCatching { getInteger(key) }.getOrNull() else null
    private fun MediaFormat.long(key: String): Long? = if (containsKey(key)) runCatching { getLong(key) }.getOrNull() else null
    private fun MediaFormat.str(key: String): String? = if (containsKey(key)) runCatching { getString(key) }.getOrNull() else null

    private fun containerOf(mime: String?): ContainerFormat = when (mime?.lowercase()) {
        "video/mp4", "audio/mp4", "audio/mp4a-latm", "video/3gpp", "audio/3gpp" -> ContainerFormat.MP4
        "video/quicktime" -> ContainerFormat.MOV
        "video/webm", "audio/webm" -> ContainerFormat.WEBM
        "video/x-matroska", "audio/x-matroska" -> ContainerFormat.MATROSKA
        "video/mp2ts", "video/mp2t" -> ContainerFormat.MPEG_TS
        "audio/ogg", "application/ogg", "video/ogg" -> ContainerFormat.OGG
        "audio/x-wav", "audio/wav" -> ContainerFormat.WAV
        "audio/flac" -> ContainerFormat.FLAC
        "audio/mpeg" -> ContainerFormat.MP3
        "audio/aac", "audio/aac-adts" -> ContainerFormat.AAC_ADTS
        "video/avi", "video/x-msvideo" -> ContainerFormat.AVI
        else -> ContainerFormat.UNKNOWN
    }

    fun inspect(sizeBytes: Long?, setExtractor: (MediaExtractor) -> Unit, setRetriever: (MediaMetadataRetriever) -> Unit): MediaInfo? {
        val tracks = ArrayList<TrackInfo>()
        var durationUs = 0L
        val extractor = MediaExtractor()
        try {
            setExtractor(extractor)
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.str(MediaFormat.KEY_MIME) ?: continue
                val type = when {
                    mime.startsWith("video/") -> TrackType.VIDEO
                    mime.startsWith("audio/") -> TrackType.AUDIO
                    mime.startsWith("text/") || mime.contains("subrip") || mime.contains("ttml") -> TrackType.SUBTITLE
                    else -> TrackType.OTHER
                }
                val d = f.long(MediaFormat.KEY_DURATION)
                if (d != null && d > durationUs) durationUs = d
                val fps = f.int(MediaFormat.KEY_FRAME_RATE)?.toDouble() ?: runCatching { if (f.containsKey(MediaFormat.KEY_FRAME_RATE)) f.getFloat(MediaFormat.KEY_FRAME_RATE).toDouble() else null }.getOrNull()
                tracks += TrackInfo(
                    index = i, id = i.toLong(), type = type, codec = AndroidMime.codecOf(mime), codecTag = mime,
                    width = f.int(MediaFormat.KEY_WIDTH).takeIf { type == TrackType.VIDEO }, height = f.int(MediaFormat.KEY_HEIGHT).takeIf { type == TrackType.VIDEO },
                    frameRate = fps?.takeIf { type == TrackType.VIDEO && it > 0 },
                    channels = f.int(MediaFormat.KEY_CHANNEL_COUNT), sampleRate = f.int(MediaFormat.KEY_SAMPLE_RATE), bitrate = f.int(MediaFormat.KEY_BIT_RATE)?.toLong()?.takeIf { it > 0 },
                    language = f.str(MediaFormat.KEY_LANGUAGE)?.takeIf { it.isNotBlank() && it != "und" }, durationMs = d?.let { it / 1000 },
                )
            }
        } catch (e: Exception) {
            Log.i(TAG, "platform extractor cannot read this source: ${e.javaClass.simpleName}")
        } finally {
            runCatching { extractor.release() }
        }

        var containerMime: String? = null
        val tags = LinkedHashMap<String, String>()
        var retrieverMs: Long? = null
        val r = MediaMetadataRetriever()
        try {
            setRetriever(r)
            containerMime = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
            retrieverMs = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }?.let { tags["title"] = it }
            r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }?.let { tags["artist"] = it }
            r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() }?.let { tags["album"] = it }
            r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE)?.takeIf { it.isNotBlank() }?.let { tags["date"] = it }
        } catch (e: Exception) {
            Log.i(TAG, "metadata retriever cannot read this source: ${e.javaClass.simpleName}")
        } finally {
            runCatching { r.release() }
        }
        if (tracks.isEmpty() && containerMime == null) return null
        val durationMs = (durationUs / 1000).takeIf { it > 0 } ?: retrieverMs?.takeIf { it > 0 }
        return MediaInfo(
            container = containerOf(containerMime),
            containerDetail = "platform extractor" + (containerMime?.let { ": $it" } ?: ""),
            tracks = tracks, durationMs = durationMs,
            bitrate = if (sizeBytes != null && sizeBytes > 0 && durationMs != null) sizeBytes * 8000 / durationMs else null,
            sizeBytes = sizeBytes, tags = tags,
            warnings = listOfNotNull(
                IntegrityWarning(IntegrityCode.NO_TRACKS, "the platform extractor found no track").takeIf { tracks.isEmpty() },
                IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "the platform reports no duration").takeIf { durationMs == null },
            ),
        )
    }

    /**
     * Fills what the structural inspection could not know (MPEG-TS resolution, sample rate, frame
     * rate) from the platform's view of the same file. Tracks are matched by type and order; a
     * value the structure already gave is never overwritten.
     */
    fun augment(info: MediaInfo, platform: MediaInfo?): MediaInfo {
        if (platform == null) return info
        val byType = platform.tracks.groupBy { it.type }
        val seen = HashMap<TrackType, Int>()
        val tracks = info.tracks.map { t ->
            val n = seen.getOrDefault(t.type, 0); seen[t.type] = n + 1
            val p = byType[t.type]?.getOrNull(n)
            if (p == null || (p.codec != t.codec && t.codec != Codecs.UNKNOWN && p.codec != Codecs.UNKNOWN)) t else t.copy(
                width = t.width ?: p.width, height = t.height ?: p.height, frameRate = t.frameRate ?: p.frameRate, channels = t.channels ?: p.channels,
                sampleRate = t.sampleRate ?: p.sampleRate, bitrate = t.bitrate ?: p.bitrate, durationMs = t.durationMs ?: p.durationMs,
            )
        }
        return info.copy(tracks = tracks, tags = platform.tags + info.tags)
    }

    fun needsAugment(info: MediaInfo): Boolean = info.tracks.any {
        (it.type == TrackType.VIDEO && (it.width == null || it.frameRate == null)) || (it.type == TrackType.AUDIO && (it.sampleRate == null || it.channels == null))
    }
}

internal object Thumbnails {
    fun of(file: File, atMs: Long?, maxSizePx: Int): Bitmap? {
        val size = maxSizePx.coerceIn(16, 4096)
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(file.absolutePath)
            val hasVideo = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes"
            if (hasVideo) {
                val durationMs = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                val timeUs = (atMs ?: (durationMs / 10)).coerceIn(0, maxOf(0, durationMs)) * 1000
                val frame = if (Build.VERSION.SDK_INT >= 27) {
                    r.getScaledFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, size, size)
                } else {
                    r.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { scale(it, size) }
                }
                if (frame != null) return frame
            }
            val art = r.embeddedPicture ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(art, 0, art.size, bounds)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= size || bounds.outHeight / (sample * 2) >= size) sample *= 2
            BitmapFactory.decodeByteArray(art, 0, art.size, BitmapFactory.Options().apply { inSampleSize = sample })?.let { scale(it, size) }
        } catch (e: Exception) {
            Log.i(TAG, "no thumbnail: ${e.javaClass.simpleName}")
            null
        } finally {
            runCatching { r.release() }
        }
    }

    private fun scale(b: Bitmap, max: Int): Bitmap {
        val longest = maxOf(b.width, b.height)
        if (longest <= max) return b
        val f = max.toFloat() / longest
        return Bitmap.createScaledBitmap(b, maxOf(1, (b.width * f).toInt()), maxOf(1, (b.height * f).toInt()), true)
    }
}

internal fun openDescriptor(context: Context, uri: Uri): ParcelFileDescriptor? =
    if (uri.scheme == "file" || uri.scheme == null) uri.path?.let { ParcelFileDescriptor.open(File(it), ParcelFileDescriptor.MODE_READ_ONLY) }
    else context.contentResolver.openFileDescriptor(uri, "r")
