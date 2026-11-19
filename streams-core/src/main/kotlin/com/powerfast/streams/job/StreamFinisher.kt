package com.powerfast.streams.job

import com.powerfast.streams.model.Container
import com.powerfast.streams.plan.OutputAction
import com.powerfast.streams.plan.OutputContainerPolicy
import com.powerfast.streams.plan.OutputDecision
import com.powerfast.streams.plan.OutputFormat
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.TrackPlan
import java.io.File

/**
 * Remux and merge without re-encoding. The Android module implements it with Media3 Transformer
 * (ADR-011, Media3 first) and the platform MediaExtractor/MediaMuxer as fallback; the JVM has none, so
 * [NoMediaProcessor] reports "not available" and the finisher keeps the delivered container.
 */
interface MediaProcessor {
    /** Single-track container change (TS → MP4). True on success; [output] then holds a playable file. */
    fun remux(input: File, output: File, format: OutputFormat, expectedDurationSec: Double?): Boolean

    /** Video file + audio file → one file in [format]. True on success. */
    fun merge(video: File, audio: File, output: File, format: OutputFormat, expectedDurationSec: Double?): Boolean
}

object NoMediaProcessor : MediaProcessor {
    override fun remux(input: File, output: File, format: OutputFormat, expectedDurationSec: Double?) = false
    override fun merge(video: File, audio: File, output: File, format: OutputFormat, expectedDurationSec: Double?) = false
}

data class FinishedOutput(
    /** Main media files (one when joined or merged; several when kept separate). */
    val files: List<File>,
    val subtitleFiles: List<File>,
    val decision: OutputDecision,
    /** True when the planned remux or merge failed and the delivered container was kept (FR-143 B-0366). */
    val fellBack: Boolean,
    val notes: List<String>,
)

/** Turns joined track files into the final files named after [baseName] in [outDir]. */
class StreamFinisher(private val processor: MediaProcessor = NoMediaProcessor) {
    fun finish(plan: StreamPlan, trackFiles: List<File>, outDir: File, baseName: String): FinishedOutput {
        outDir.mkdirs()
        val name = sanitize(baseName)
        val main = plan.tracks
        val mainFiles = trackFiles.take(main.size)
        val decision = OutputContainerPolicy.decide(main)
        val notes = ArrayList<String>()
        notes += decision.reason
        val duration = main.maxOfOrNull { it.durationSec }?.takeIf { it > 0 }
        var fellBack = false
        val files: List<File> = when (decision.action) {
            OutputAction.COPY -> listOf(move(mainFiles[0], unique(outDir, name, ext(decision.format, main[0]))))
            OutputAction.REMUX -> {
                val out = unique(outDir, name, decision.format.extension)
                if (processor.remux(mainFiles[0], out, decision.format, duration)) {
                    mainFiles[0].delete(); listOf(out)
                } else {
                    out.delete(); fellBack = true
                    notes += "remux to ${decision.format} failed or is not available: the TS file is kept"
                    listOf(move(mainFiles[0], unique(outDir, name, main[0].container.extension)))
                }
            }
            OutputAction.MERGE -> {
                val out = unique(outDir, name, decision.format.extension)
                if (processor.merge(mainFiles[0], mainFiles[1], out, decision.format, duration)) {
                    mainFiles.forEach { it.delete() }; listOf(out)
                } else {
                    out.delete(); fellBack = true
                    notes += "merge failed or is not available: video and audio are kept as separate files"
                    keepSeparate(main, mainFiles, outDir, name)
                }
            }
            OutputAction.KEEP_SEPARATE -> keepSeparate(main, mainFiles, outDir, name)
        }
        val subs = plan.subtitles.mapIndexed { i, t ->
            val src = trackFiles[main.size + i]
            val lang = t.language?.let { ".${sanitize(it)}" } ?: ".${i + 1}"
            val dst = unique(outDir, "$name$lang", t.container.extension)
            if (t.container == Container.WEBVTT && t.segments.size > 1) joinWebVtt(src, dst) else move(src, dst)
        }
        return FinishedOutput(files, subs, decision, fellBack, notes)
    }

    private fun keepSeparate(tracks: List<TrackPlan>, files: List<File>, outDir: File, name: String): List<File> =
        tracks.mapIndexed { i, t -> move(files[i], unique(outDir, "$name.${t.name}", ext(null, t))) }

    private fun ext(format: OutputFormat?, t: TrackPlan): String = when {
        format != null && format != OutputFormat.ORIGINAL -> format.extension
        t.container == Container.FMP4 && t.kind == com.powerfast.streams.model.MediaKind.AUDIO -> "m4a"
        else -> t.container.extension
    }

    private fun move(src: File, dst: File): File {
        if (!src.renameTo(dst)) {
            src.copyTo(dst, overwrite = true); src.delete()
        }
        return dst
    }

    private fun unique(dir: File, base: String, ext: String): File {
        var f = File(dir, "$base.$ext")
        var n = 1
        while (f.exists()) f = File(dir, "$base (${n++}).$ext")
        return f
    }

    /** Segmented WebVTT: one WEBVTT header, the cue blocks of every part after it (X-TIMESTAMP-MAP lines dropped). */
    internal fun joinWebVtt(src: File, dst: File): File {
        val text = src.readText(Charsets.UTF_8)
        val out = StringBuilder("WEBVTT\n\n")
        // Parts were joined byte-for-byte; split them again at each WEBVTT header.
        text.split(Regex("(?m)^\\uFEFF?WEBVTT[^\\n]*\\n")).forEach { part ->
            val body = part.lines().filterNot { it.startsWith("X-TIMESTAMP-MAP") }.joinToString("\n").trim()
            if (body.isNotEmpty()) out.append(body).append("\n\n")
        }
        dst.writeText(out.toString(), Charsets.UTF_8)
        src.delete()
        return dst
    }

    companion object {
        /** File-name containment (System_Architecture §9.5): no separators, no control characters, no leading dots. */
        fun sanitize(name: String): String {
            val s = name.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_").trim().trimStart('.').take(150)
            return s.ifEmpty { "stream" }
        }
    }
}
