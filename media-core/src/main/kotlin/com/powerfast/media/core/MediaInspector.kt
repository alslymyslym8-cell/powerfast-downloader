package com.powerfast.media.core

import com.powerfast.media.core.container.AdtsInspector
import com.powerfast.media.core.container.BmffInspector
import com.powerfast.media.core.container.FlacInspector
import com.powerfast.media.core.container.Id3
import com.powerfast.media.core.container.MatroskaInspector
import com.powerfast.media.core.container.Mp3Inspector
import com.powerfast.media.core.container.MpegTsInspector
import com.powerfast.media.core.container.OggInspector
import com.powerfast.media.core.container.RiffInspector
import java.io.File

/**
 * Entry point of structural inspection (Directive §10: inspection, container and codec
 * identification, metadata, duration, resolution, frame rate, bitrate, track and subtitle
 * inspection, integrity validation).
 *
 * The container is chosen from the bytes, never from the file name. Nothing is decoded and
 * nothing is decrypted. A parser that fails returns what it had with a MALFORMED warning;
 * only I/O errors of the [ByteSource] propagate.
 */
object MediaInspector {
    fun inspect(file: File): MediaInfo = FileSource(file).use { inspect(it) }

    fun inspect(bytes: ByteArray): MediaInfo = inspect(ByteArraySource(bytes))

    fun inspect(source: ByteSource): MediaInfo {
        val head = source.readAt(0, 64 * 1024)
        return try {
            dispatch(source, head)
        } catch (e: MalformedMedia) {
            MediaInfo(ContainerFormat.UNKNOWN, sizeBytes = source.size.takeIf { it >= 0 }, warnings = listOf(IntegrityWarning(IntegrityCode.MALFORMED, e.message ?: "malformed")))
        } catch (e: IndexOutOfBoundsException) {
            MediaInfo(ContainerFormat.UNKNOWN, sizeBytes = source.size.takeIf { it >= 0 }, warnings = listOf(IntegrityWarning(IntegrityCode.MALFORMED, "structure cut short")))
        } catch (e: ArithmeticException) {
            MediaInfo(ContainerFormat.UNKNOWN, sizeBytes = source.size.takeIf { it >= 0 }, warnings = listOf(IntegrityWarning(IntegrityCode.MALFORMED, "inconsistent header values")))
        }
    }

    private fun dispatch(source: ByteSource, head: ByteArray): MediaInfo {
        if (MatroskaInspector.looksLike(head)) return MatroskaInspector.inspect(source)
        if (OggInspector.looksLike(head)) return OggInspector.inspect(source)
        if (RiffInspector.isWav(head)) return RiffInspector.inspectWav(source)
        if (RiffInspector.isAvi(head)) return RiffInspector.inspectAvi(source)
        if (BmffInspector.looksLike(head)) return BmffInspector.inspect(source)
        if (head.startsWithAscii("fLaC")) return FlacInspector.inspect(source, Id3.Tag(0, emptyMap()))
        if (MpegTsInspector.detect(head) != null && head.size >= 376) return MpegTsInspector.inspect(source, head)

        val id3 = Id3.read(source)
        val after = if (id3.size > 0) source.readAt(id3.size, 64 * 1024) else head
        if (after.startsWithAscii("fLaC")) return FlacInspector.inspect(source, id3)
        if (AdtsInspector.looksLike(after, 0)) return AdtsInspector.inspect(source, id3)
        val mp3 = Mp3Inspector.firstFrame(after)
        // Without an ID3 tag the first frame must be at the very start, or junk would be read as audio.
        if (mp3 == 0 || (mp3 > 0 && id3.size > 0) || (mp3 in 1..4096 && Mp3Inspector.firstFrame(after, mp3 + 1) > mp3)) return Mp3Inspector.inspect(source, id3)

        return MediaInfo(
            container = ContainerFormat.UNKNOWN,
            sizeBytes = source.size.takeIf { it >= 0 },
            warnings = listOf(IntegrityWarning(IntegrityCode.MALFORMED, if (head.isEmpty()) "empty file" else "not one of the containers this module reads")),
        )
    }
}
