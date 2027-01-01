package com.powerfast.media.engine

import android.annotation.SuppressLint
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import com.powerfast.media.core.TrackType
import com.powerfast.media.core.plan.AndroidMime
import com.powerfast.media.core.plan.OutputContainer
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

/** One source file and the tracks to take from it: (type, n-th track of that type, expected codec id). */
internal class CopyInput(val file: File, val picks: List<Pick>) {
    class Pick(val type: TrackType, val ordinal: Int, val codec: String)
}

internal class CopyFailure(message: String) : Exception(message)

/**
 * Sample copy with the platform MediaExtractor and MediaMuxer: no decoder and no encoder is
 * involved, so quality is untouched. Used for WebM, Ogg, raw MP3, key-frame trim, specific track
 * selection, and as the fallback when Media3 Transformer cannot transmux.
 */
internal object StreamCopier {
    private fun mimePrefix(type: TrackType) = if (type == TrackType.VIDEO) "video/" else "audio/"

    /** Extractor track index of the [pick], or a [CopyFailure] that says what the device does not expose. */
    private fun locate(ex: MediaExtractor, pick: CopyInput.Pick, file: File): Int {
        var seen = 0
        for (i in 0 until ex.trackCount) {
            val mime = ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
            if (!mime.startsWith(mimePrefix(pick.type))) continue
            if (seen++ == pick.ordinal) {
                val codec = AndroidMime.codecOf(mime)
                if (codec != pick.codec) throw CopyFailure("the device reads track ${pick.ordinal} of ${file.name} as $mime, the file structure says ${pick.codec}")
                return i
            }
        }
        throw CopyFailure("the device extractor does not expose ${pick.type.name.lowercase()} track ${pick.ordinal} (${pick.codec}) of ${file.name}")
    }

    @SuppressLint("WrongConstant")
    private fun muxerFormat(container: OutputContainer): Int = when (container) {
        OutputContainer.MP4, OutputContainer.M4A -> MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
        OutputContainer.WEBM, OutputContainer.WEBM_AUDIO -> MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM
        OutputContainer.OGG -> if (Build.VERSION.SDK_INT >= 29) MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG else throw CopyFailure("Ogg output needs Android 10")
        else -> throw CopyFailure("no device muxer for ${container.name}")
    }

    /**
     * Copies the picked tracks into [output]. With [startMs]/[endMs] the copy starts at the sync
     * sample at or before [startMs] and stops at [endMs]; timestamps are rebased to zero.
     * @return the timestamp (ms) the copy really started at.
     */
    fun mux(inputs: List<CopyInput>, output: File, container: OutputContainer, startMs: Long?, endMs: Long?, totalMs: Long?, onProgress: (Float) -> Unit, active: () -> Boolean): Long {
        val extractors = ArrayList<MediaExtractor>()
        var muxer: MediaMuxer? = null
        var started = false
        try {
            val m = MediaMuxer(output.absolutePath, muxerFormat(container))
            muxer = m
            val trackMap = HashMap<Pair<Int, Int>, Int>()
            var maxInput = 1 shl 20
            for ((ei, input) in inputs.withIndex()) {
                val ex = MediaExtractor()
                extractors += ex
                ex.setDataSource(input.file.absolutePath)
                for (pick in input.picks) {
                    val ti = locate(ex, pick, input.file)
                    val f = ex.getTrackFormat(ti)
                    if (f.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) maxInput = maxOf(maxInput, f.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                    ex.selectTrack(ti)
                    trackMap[ei to ti] = try { m.addTrack(f) } catch (e: Exception) { throw CopyFailure("the ${container.name} muxer of this device rejects ${f.getString(MediaFormat.KEY_MIME)}: ${e.message}") }
                }
            }
            if (trackMap.isEmpty()) throw CopyFailure("no track selected")

            // Seek every extractor to the sync sample at or before the start; the earliest one sets time zero.
            var baseUs = 0L
            if (startMs != null && startMs > 0) {
                extractors.forEach { it.seekTo(startMs * 1000, MediaExtractor.SEEK_TO_PREVIOUS_SYNC) }
                val videoStart = extractors.indices.mapNotNull { ei ->
                    val ex = extractors[ei]
                    val ti = ex.sampleTrackIndex
                    if (ti >= 0 && ex.getTrackFormat(ti).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true) ex.sampleTime else null
                }.minOrNull()
                baseUs = videoStart ?: extractors.mapNotNull { it.sampleTime.takeIf { t -> t >= 0 } }.minOrNull() ?: (startMs * 1000)
                // audio in the same file was moved with the video; audio in a separate file is aligned to the same base
                extractors.forEach { ex -> if (ex.sampleTime in 0 until baseUs) ex.seekTo(baseUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC) }
            }
            val endUs = endMs?.let { it * 1000 } ?: Long.MAX_VALUE
            val spanUs = ((if (endMs != null) endUs else (totalMs ?: 0) * 1000) - baseUs).coerceAtLeast(1)

            m.start()
            started = true
            val buf = ByteBuffer.allocateDirect(maxInput.coerceAtMost(32 shl 20))
            val info = MediaCodec.BufferInfo()
            val live = extractors.indices.filter { extractors[it].sampleTrackIndex >= 0 }.toMutableList()
            var written = 0L
            var lastReport = 0L
            while (live.isNotEmpty()) {
                if (!active()) throw InterruptedException("cancelled")
                val ei = live.minByOrNull { extractors[it].sampleTime }!!
                val ex = extractors[ei]
                val time = ex.sampleTime
                if (time < 0 || time >= endUs) { live.remove(ei); continue }
                val dst = trackMap[ei to ex.sampleTrackIndex]
                if (dst != null && time >= baseUs) {
                    buf.clear()
                    val size = ex.readSampleData(buf, 0)
                    if (size > 0) {
                        val flags = if (ex.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                        info.set(0, size, time - baseUs, flags)
                        m.writeSampleData(dst, buf, info)
                        written++
                    }
                }
                if (time - lastReport > 500_000) { lastReport = time; onProgress(((time - baseUs).toFloat() / spanUs).coerceIn(0f, 1f)) }
                if (!ex.advance()) live.remove(ei)
            }
            if (written == 0L) throw CopyFailure("no sample was copied")
            m.stop()
            started = false
            onProgress(1f)
            return baseUs / 1000
        } catch (e: CopyFailure) {
            throw e
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            throw CopyFailure("sample copy failed: ${e.javaClass.simpleName}: ${e.message}")
        } finally {
            if (started) runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            extractors.forEach { runCatching { it.release() } }
        }
    }

    /** Writes the MPEG audio frames of one track as they are: an .mp3 file is its own elementary stream. */
    fun rawAudio(input: CopyInput, output: File, totalMs: Long?, onProgress: (Float) -> Unit, active: () -> Boolean) {
        val ex = MediaExtractor()
        try {
            ex.setDataSource(input.file.absolutePath)
            val ti = locate(ex, input.picks.single(), input.file)
            val f = ex.getTrackFormat(ti)
            ex.selectTrack(ti)
            val max = if (f.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) f.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) else 0
            val buf = ByteBuffer.allocate(maxOf(max, 64 * 1024))
            var frames = 0L
            FileOutputStream(output).use { out ->
                while (true) {
                    if (!active()) throw InterruptedException("cancelled")
                    buf.clear()
                    val size = ex.readSampleData(buf, 0)
                    if (size < 0) break
                    if (size > 0) {
                        // every sample must be a whole MPEG audio frame, or the result would not be an MP3 stream
                        if (frames == 0L && (size < 4 || buf.get(0) != 0xFF.toByte() || (buf.get(1).toInt() and 0xE0) != 0xE0)) throw CopyFailure("the device extractor does not deliver whole MPEG audio frames")
                        out.write(buf.array(), buf.arrayOffset(), size)
                        frames++
                    }
                    if (totalMs != null && totalMs > 0 && frames % 200 == 0L) onProgress((ex.sampleTime / 1000f / totalMs).coerceIn(0f, 1f))
                    if (!ex.advance()) break
                }
            }
            if (frames == 0L) throw CopyFailure("no audio frame was copied")
            onProgress(1f)
        } catch (e: CopyFailure) {
            throw e
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            throw CopyFailure("audio copy failed: ${e.javaClass.simpleName}: ${e.message}")
        } finally {
            runCatching { ex.release() }
        }
    }
}
