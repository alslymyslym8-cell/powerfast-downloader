package com.powerfast.mdmui

import com.powerfast.mdm.MdmSnapshot
import com.powerfast.mdm.MdmVideo
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import java.util.Locale

/** One line of the list, ready to draw. */
data class MdmRow(
    val id: Long,
    val name: String,
    val state: DownloadState,
    /** 0..1, or null when the size is not known (an indeterminate bar while running, none otherwise). */
    val fraction: Float?,
    val percent: Int?,
    val downloadedBytes: Long,
    val totalBytes: Long?,
    val bytesPerSecond: Long,
    val etaSeconds: Long?,
    val error: String?,
    val canPause: Boolean,
    val canStart: Boolean,
    val canRedownload: Boolean,
)

object MdmRows {
    fun row(item: DownloadItem): MdmRow {
        val total = item.totalBytes?.takeIf { it > 0 }
        val done = item.downloadedBytes.coerceAtLeast(0)
        val fraction = when {
            item.state == DownloadState.COMPLETED -> 1f
            total != null -> (done.toDouble() / total).toFloat().coerceIn(0f, 1f)
            else -> null
        }
        val running = item.state == DownloadState.RUNNING
        return MdmRow(
            id = item.id,
            name = item.fileName.ifBlank { item.url },
            state = item.state,
            fraction = fraction,
            percent = fraction?.let { (it * 100).toInt().coerceIn(0, 100) },
            downloadedBytes = done,
            totalBytes = total,
            bytesPerSecond = if (running) item.bytesPerSecond.coerceAtLeast(0) else 0,
            etaSeconds = if (running) item.etaSeconds?.takeIf { it >= 0 } else null,
            error = if (item.state == DownloadState.FAILED) item.failureDetail?.takeIf { it.isNotBlank() } else null,
            canPause = running || item.state == DownloadState.QUEUED,
            canStart = item.state == DownloadState.PAUSED || item.state == DownloadState.FAILED,
            canRedownload = item.state == DownloadState.COMPLETED || item.state == DownloadState.FAILED,
        )
    }

    /** Rows in the engine's order; an item without an id cannot be acted on and is left out. */
    fun rows(snapshot: MdmSnapshot?): List<MdmRow> = snapshot?.downloads.orEmpty().filter { it.id >= 0 }.map(::row)

    /**
     * Downloads that need the process kept alive: transferring now, or waiting in a queue that is running
     * (the next one starts as soon as a place is free). A queued download in a stopped queue does not count,
     * or the foreground service would never go away.
     */
    fun activeCount(snapshot: MdmSnapshot?): Int {
        snapshot ?: return 0
        val inRunningQueue = snapshot.queues.filter { it.running }.flatMap { it.ids }.toSet()
        return snapshot.downloads.count { it.state == DownloadState.RUNNING || (it.state == DownloadState.QUEUED && it.id in inRunningQueue) }
    }

    fun hasFinished(snapshot: MdmSnapshot?): Boolean = snapshot?.downloads.orEmpty().any { it.state == DownloadState.COMPLETED }
}

/** Text with Western digits and Latin units, as the rest of the app formats sizes; the screen converts the digits. */
object MdmFormat {
    private const val KB = 1024L
    private const val MB = KB * 1024
    private const val GB = MB * 1024

    fun bytes(value: Long): String {
        val b = value.coerceAtLeast(0)
        return when {
            b < KB -> "$b B"
            b < MB -> "${b / KB} KB"
            b < GB -> {
                val mb = b.toDouble() / MB
                if (mb < 100) String.format(Locale.US, "%.1f MB", mb) else String.format(Locale.US, "%.0f MB", mb)
            }
            else -> String.format(Locale.US, "%.1f GB", b.toDouble() / GB)
        }
    }

    /** "3.0 MB / 10.0 MB", or only the part received when the size is not known. */
    fun progress(row: MdmRow): String = row.totalBytes?.let { "${bytes(row.downloadedBytes)} / ${bytes(it)}" } ?: bytes(row.downloadedBytes)

    enum class EtaUnit { SECONDS, MINUTES, HOURS, DAYS }

    /** [a] of [unit]; [b] is the smaller part for hours (minutes) and days (hours). */
    data class Eta(val unit: EtaUnit, val a: Long, val b: Long = 0)

    fun eta(seconds: Long): Eta {
        val s = seconds.coerceAtLeast(0)
        return when {
            s < 60 -> Eta(EtaUnit.SECONDS, s)
            s < 3600 -> Eta(EtaUnit.MINUTES, (s + 59) / 60)
            s < 86_400 -> Eta(EtaUnit.HOURS, s / 3600, (s % 3600) / 60)
            else -> Eta(EtaUnit.DAYS, s / 86_400, (s % 86_400) / 3600)
        }
    }
}

/** What the add field accepts. */
object MdmLinks {
    enum class Kind { HTTP, FTP, MAGNET }

    fun kind(text: String): Kind? {
        val t = text.trim()
        if (t.isEmpty() || t.any { it.isWhitespace() || it.isISOControl() }) return null
        val lower = t.lowercase(Locale.ROOT)
        return when {
            (lower.startsWith("http://") && t.length > 7) || (lower.startsWith("https://") && t.length > 8) -> Kind.HTTP
            (lower.startsWith("ftp://") && t.length > 6) || (lower.startsWith("ftps://") && t.length > 7) -> Kind.FTP
            lower.startsWith("magnet:?") && lower.contains("xt=urn:") -> Kind.MAGNET
            else -> null
        }
    }

    /** A page address for the video look-up: http or https only. */
    fun isPage(text: String): Boolean = kind(text) == Kind.HTTP

    private val ALGO_BY_LENGTH = mapOf(32 to "md5", 40 to "sha1", 64 to "sha256", 128 to "sha512")
    private val HEX = Regex("[0-9a-fA-F]+")

    sealed interface Checksum {
        data object None : Checksum
        data class Ok(val value: String) : Checksum
        data object Invalid : Checksum
    }

    /**
     * The engine takes a checksum as its command line does: `sha256:<hex>`. Bare hex is given the algorithm
     * its length says (32 md5, 40 sha1, 64 sha256, 128 sha512); `algo:hex` is passed on in lower case.
     */
    fun checksum(text: String): Checksum {
        val t = text.trim()
        if (t.isEmpty()) return Checksum.None
        val algo = t.substringBefore(':', "").trim().lowercase(Locale.ROOT)
        val hex = t.substringAfter(':').trim()
        if (!HEX.matches(hex)) return Checksum.Invalid
        if (algo.isEmpty()) {
            val guessed = ALGO_BY_LENGTH[hex.length] ?: return Checksum.Invalid
            return Checksum.Ok("$guessed:${hex.lowercase(Locale.ROOT)}")
        }
        if (!algo.all { it.isLetterOrDigit() || it == '-' }) return Checksum.Invalid
        return Checksum.Ok("$algo:${hex.lowercase(Locale.ROOT)}")
    }

    /** A file name only: no folders, no control characters. Null for "let the engine name it". */
    fun fileName(text: String): String? =
        text.trim().substringAfterLast('/').substringAfterLast('\\').filterNot { it.isISOControl() }.trim().takeIf { it.isNotEmpty() && it != "." && it != ".." }

    fun request(url: String, name: String, checksum: Checksum, paused: Boolean): AddRequest =
        AddRequest(url = url.trim(), fileName = fileName(name), checksum = (checksum as? Checksum.Ok)?.value, startPaused = paused)
}

/** What the app's own classification (discovery engine, stream probe) says about an address. */
sealed interface MdmPageVerdict {
    data object Clear : MdmPageVerdict

    /** DRM, a protection that is not downloaded, or an authorisation the session does not have. [message] is the app's wording. */
    data class Protected(val message: String) : MdmPageVerdict

    /** The address could not be classified (no network, an error of the probe). */
    data class Unknown(val detail: String? = null) : MdmPageVerdict
}

/** The app's classification, given by :app (DownloadsApi.probe → Identification.blockedReason; StreamsApi.probe → Refusal). */
fun interface MdmPageGate {
    suspend fun check(url: String): MdmPageVerdict
}

/**
 * The rule before anything goes to the engine (AGENTS.md: no DRM circumvention, no access-control bypass).
 *  - a protected address is always refused;
 *  - a video look-up is also refused when the page could not be classified (fail closed: the look-up hands the
 *    page to a helper that finds media on it);
 *  - a direct link that could not be classified is added, as the app's own add sheet does (only a positive
 *    "protected" refuses there).
 * FTP and magnet links are not classified by the app's HTTP probe and go through.
 */
object MdmGate {
    enum class Use { VIDEO_LOOKUP, DIRECT_ADD }

    sealed interface Decision {
        data object Allow : Decision
        data class RefuseProtected(val message: String) : Decision
        data object RefuseUnchecked : Decision
    }

    fun needsCheck(use: Use, kind: MdmLinks.Kind?): Boolean = when (use) {
        Use.VIDEO_LOOKUP -> true
        Use.DIRECT_ADD -> kind == MdmLinks.Kind.HTTP
    }

    fun decide(use: Use, verdict: MdmPageVerdict): Decision = when (verdict) {
        MdmPageVerdict.Clear -> Decision.Allow
        is MdmPageVerdict.Protected -> Decision.RefuseProtected(verdict.message)
        is MdmPageVerdict.Unknown -> if (use == Use.VIDEO_LOOKUP) Decision.RefuseUnchecked else Decision.Allow
    }

    /** Runs the gate; a gate that throws counts as "could not be classified". */
    suspend fun run(gate: MdmPageGate, use: Use, url: String): Decision {
        if (!needsCheck(use, MdmLinks.kind(url))) return Decision.Allow
        val verdict = try {
            gate.check(url.trim())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            MdmPageVerdict.Unknown(e.javaClass.simpleName)
        }
        return decide(use, verdict)
    }
}

/** Where a video look-up stands, from the engine's answer. */
sealed interface MdmVideoOutcome {
    /** Ask again with the token. */
    data class Pending(val token: String) : MdmVideoOutcome
    data class Ready(val video: MdmVideo) : MdmVideoOutcome

    /** The engine's helper (yt-dlp) is not installed. */
    data object NoHelper : MdmVideoOutcome

    /** Nothing on the page that the engine can download. */
    data object NoChoices : MdmVideoOutcome

    /** A playlist or a channel: chosen only in the engine's own window, which this build does not have. */
    data object Playlist : MdmVideoOutcome

    /** Too many look-ups at once. */
    data object Busy : MdmVideoOutcome

    /** The helper says the video is DRM protected: shown with the app's own refusal wording. */
    data object Protected : MdmVideoOutcome
    data class Failed(val message: String?) : MdmVideoOutcome
}

object MdmVideoLogic {
    /** How long a look-up is asked about before the screen gives up (the engine's own wait is shorter). */
    const val POLL_EVERY_MS = 1_000L
    const val MAX_POLLS = 150

    fun outcome(v: MdmVideo): MdmVideoOutcome = when (v.state) {
        "pending" -> v.token?.takeIf { it.isNotEmpty() }?.let { MdmVideoOutcome.Pending(it) } ?: MdmVideoOutcome.Failed(null)
        "ready" -> if (v.choices.isEmpty() || v.token.isNullOrEmpty()) MdmVideoOutcome.NoChoices else MdmVideoOutcome.Ready(v)
        "list" -> MdmVideoOutcome.Playlist
        "busy" -> MdmVideoOutcome.Busy
        "failed" -> when {
            // The bridge puts the engine's `reason` in message when there is no message.
            v.message == "no-ytdlp" -> MdmVideoOutcome.NoHelper
            v.message == "no-choices" -> MdmVideoOutcome.NoChoices
            v.message != null && Regex("""\bDRM\b""", RegexOption.IGNORE_CASE).containsMatchIn(v.message!!) -> MdmVideoOutcome.Protected
            else -> MdmVideoOutcome.Failed(v.message?.takeIf { it != "error" })
        }
        else -> MdmVideoOutcome.Failed(v.state.takeIf { it.isNotEmpty() })
    }
}
