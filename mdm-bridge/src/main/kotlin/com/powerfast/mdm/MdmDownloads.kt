package com.powerfast.mdm

import com.powerfast.core.util.Json.bool
import com.powerfast.core.util.Json.list
import com.powerfast.core.util.Json.long
import com.powerfast.core.util.Json.str
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule
import java.util.UUID

/** A queue of the engine, as its list reports it. */
data class MdmQueue(val name: String, val running: Boolean, val ids: List<Long>)

/** A paired or found MDM (Send to device). */
data class MdmDevice(val id: String, val name: String, val url: String, val edition: String)

data class MdmDevices(val paired: List<MdmDevice>, val found: List<MdmDevice>, val pairing: String?, val sending: Int)

/** A new pairing code for the engine's remote control. */
data class MdmPairCode(val code: String, val minutes: Int, val urls: List<String>)

/** One quality of a video page. */
data class MdmVideoChoice(val index: Int, val label: String, val sizeBytes: Long?, val approximate: Boolean, val audioOnly: Boolean)

data class MdmSubtitle(val code: String, val label: String, val automatic: Boolean)

/** Where a video look-up is: `pending` (ask again with [token]), `ready`, or `failed` with [message]. */
data class MdmVideo(
    val state: String,
    val token: String?,
    val title: String?,
    val message: String?,
    val choices: List<MdmVideoChoice>,
    val subtitles: List<MdmSubtitle>,
)

/**
 * Where a finished download is: its file, or a torrent's (or gallery's) folder. [kind]: `video`, `torrent`, `gallery`,
 * or null for a plain file. [finishedAt]: seconds since 1970, 0 when the list does not know.
 */
data class MdmFile(val path: String, val kind: String?, val finishedAt: Long)

data class MdmSnapshot(
    val downloads: List<DownloadItem>,
    val bytesPerSecond: Long,
    val queues: List<MdmQueue>,
    val categories: List<String>,
    val freeBytes: Long?,
    /** The finished downloads' files, by download id. */
    val files: Map<Long, MdmFile> = emptyMap(),
)

/**
 * The engine's automation API in PowerFast's own terms (:model). Every call blocks on a socket:
 * call it from a background dispatcher.
 */
class MdmDownloads(private val client: MdmClient) {

    fun snapshot(): MdmSnapshot {
        val answer = client.ask(mapOf("query" to "list"))
        return MdmSnapshot(
            downloads = answer.objects("downloads").mapIndexed { i, d -> item(d, i) },
            bytesPerSecond = answer.long("speed") ?: 0,
            queues = answer.objects("queues").map { q ->
                MdmQueue(q.str("name").orEmpty(), q.bool("running") == true, q.list("ids").orEmpty().mapNotNull { (it as? Number)?.toLong() })
            },
            categories = answer.objects("categories").mapNotNull { it.str("key") },
            freeBytes = answer.long("free"),
            files = answer.objects("downloads").filter { it.str("status") == "Complete" }.mapNotNull { d ->
                val id = d.long("id") ?: return@mapNotNull null
                val path = d.str("path")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                id to MdmFile(path, d.str("kind"), d.long("finished") ?: 0)
            }.toMap(),
        )
    }

    /**
     * Adds [request]. The engine's own API takes the address, name, checksum, Referer, User-Agent and
     * cookies; [category] and [queue] are the engine's. Connections, a speed limit, a proxy or other
     * headers of [request] are not sent here (they go through the engine's aria2 interface).
     */
    fun add(request: AddRequest, category: String? = null, queue: String? = null) {
        val headers = request.headers.mapKeys { it.key.lowercase() }
        client.ask(
            mapOf(
                "url" to request.url,
                "name" to request.fileName,
                "checksum" to request.checksum,
                "silent" to true,
                "later" to request.startPaused,
                "category" to category,
                "queue" to queue,
                "referer" to headers["referer"],
                "user_agent" to headers["user-agent"],
                "cookies" to headers["cookie"],
                "id" to UUID.randomUUID().toString(),
            ),
        )
    }

    fun pause(ids: List<Long>) = act("pause", ids)
    fun start(ids: List<Long>) = act("start", ids)

    /** Takes the downloads off the list and keeps their files. */
    fun remove(ids: List<Long>) = act("remove", ids)

    /** Takes the downloads off the list and deletes their files. */
    fun delete(ids: List<Long>) = act("delete", ids)

    fun redownload(id: Long) {
        client.ask(mapOf("recent_act" to mapOf("act" to "redownload", "id" to id)))
    }

    fun clearFinished() {
        client.ask(mapOf("recent_act" to mapOf("act" to "clear-done", "id" to 0)))
    }

    fun startQueue(name: String? = null) {
        client.ask(mapOf("action" to "start_queue", "queue" to name))
    }

    fun stopQueue(name: String? = null) {
        client.ask(mapOf("action" to "stop_queue", "queue" to name))
    }

    // ---- Videos ----

    fun lookUpVideo(pageUrl: String, cookies: String? = null): MdmVideo =
        video(client.ask(mapOf("video_lookup" to mapOf("address" to pageUrl, "silent" to true), "referer" to pageUrl, "cookies" to cookies)), null)

    fun pollVideo(token: String): MdmVideo = video(client.ask(mapOf("video_poll" to token)), token)

    fun pickVideo(token: String, choice: Int, subtitleCode: String? = null, subtitlesOnly: Boolean = false, thumbnailOnly: Boolean = false) {
        client.ask(
            mapOf(
                "video_pick" to mapOf(
                    "token" to token,
                    "choice" to choice,
                    "sub_lang" to subtitleCode,
                    "subs_only" to subtitlesOnly,
                    "thumb_only" to thumbnailOnly,
                ).filterValues { it != null },
            ),
        )
    }

    // ---- Other devices ----

    fun newPairCode(): MdmPairCode {
        val a = client.ask(mapOf("pair" to true))
        return MdmPairCode(a.str("code").orEmpty(), (a.long("minutes") ?: 0).toInt(), a.list("urls").orEmpty().filterIsInstance<String>())
    }

    fun devices(): MdmDevices = devices(client.ask(mapOf("send_to" to mapOf("do" to "devices"))))

    fun pairWith(address: String, code: String): MdmDevices =
        devices(client.ask(mapOf("send_to" to mapOf("do" to "pair", "address" to address, "code" to code))))

    fun sendTo(device: String, ids: List<Long>): MdmDevices =
        devices(client.ask(mapOf("send_to" to mapOf("do" to "send", "device" to device, "ids" to ids))))

    fun forget(device: String): MdmDevices = devices(client.ask(mapOf("send_to" to mapOf("do" to "forget", "device" to device))))

    // ---- Mapping ----

    private fun act(action: String, ids: List<Long>) {
        require(ids.isNotEmpty()) { "no downloads given" }
        client.ask(mapOf("action" to action, "ids" to ids))
    }

    private fun devices(a: Map<String, Any?>): MdmDevices {
        fun list(key: String) = a.objects(key).map { MdmDevice(it.str("id").orEmpty(), it.str("name").orEmpty(), it.str("url").orEmpty(), it.str("edition").orEmpty()) }
        return MdmDevices(list("paired"), list("found"), a.str("pairing"), (a.long("sending") ?: 0).toInt())
    }

    private fun video(a: Map<String, Any?>, asked: String?): MdmVideo = MdmVideo(
        state = a.str("state").orEmpty(),
        token = a.str("token") ?: asked,
        title = a.str("title"),
        message = a.str("message") ?: a.str("reason"),
        choices = a.objects("choices").mapIndexed { i, c ->
            MdmVideoChoice(i, c.str("label").orEmpty(), c.long("size"), c.bool("approx") == true, c.bool("audio") == true)
        },
        subtitles = a.objects("subtitles").map { MdmSubtitle(it.str("code").orEmpty(), it.str("label").orEmpty(), it.bool("automatic") == true) },
    )

    internal companion object {
        @Suppress("UNCHECKED_CAST")
        fun Map<String, Any?>.objects(key: String): List<Map<String, Any?>> =
            list(key).orEmpty().filterIsInstance<Map<*, *>>() as List<Map<String, Any?>>

        fun stateOf(status: String?): DownloadState = when (status) {
            "Downloading" -> DownloadState.RUNNING
            "Queued" -> DownloadState.QUEUED
            "Stopped" -> DownloadState.PAUSED
            "Complete" -> DownloadState.COMPLETED
            "Error" -> DownloadState.FAILED
            else -> DownloadState.QUEUED
        }

        fun failureOf(error: String?): FailureKind? = when {
            error == null -> null
            "checksum" in error.lowercase() -> FailureKind.CHECKSUM_MISMATCH
            "space" in error.lowercase() -> FailureKind.NO_SPACE
            "proxy" in error.lowercase() -> FailureKind.PROXY_FAILED_CLOSED
            Regex("""\b[45]\d\d\b""").containsMatchIn(error) -> FailureKind.HTTP
            else -> FailureKind.UNKNOWN
        }

        fun item(d: Map<String, Any?>, position: Int): DownloadItem {
            val state = stateOf(d.str("status"))
            val error = d.str("error")
            return DownloadItem(
                id = d.long("id") ?: -1,
                url = d.str("url").orEmpty(),
                fileName = d.str("file").orEmpty(),
                mimeType = null,
                totalBytes = d.long("size"),
                downloadedBytes = d.long("downloaded") ?: 0,
                bytesPerSecond = d.long("speed") ?: 0,
                etaSeconds = d.long("left"),
                state = state,
                failure = if (state == DownloadState.FAILED) failureOf(error) ?: FailureKind.UNKNOWN else null,
                failureDetail = error,
                resumable = true,
                connections = 0,
                segments = emptyList(),
                queuePosition = position,
                networkRule = NetworkRule.ANY,
                destinationLabel = d.str("path").orEmpty(),
                createdAtMillis = 0,
                completedAtMillis = d.long("finished")?.let { it * 1000 },
                checksum = null,
                checksumVerified = null,
            )
        }
    }
}
