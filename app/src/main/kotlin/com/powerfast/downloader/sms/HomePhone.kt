package com.powerfast.downloader.sms

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.powerfast.core.unique.DailyCount
import com.powerfast.core.unique.TextOrder
import com.powerfast.core.util.FileNames
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.integration.TorrentUrl
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.DuplicateLinkException
import com.powerfast.model.FailureKind
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.TorrentState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/**
 * "Text your home phone" (docs/HOME_PHONE.md): a trusted number sends the secret word and a link by SMS, this phone
 * downloads it and answers by SMS. Off by default; the receiver is enabled only while it is on. Messages that are not
 * orders are never stored, logged or answered.
 */
@SuppressLint("StaticFieldLeak") // the application context
object HomePhone {
    enum class Replies { DONE, ALL, NEVER }

    /** One line of the history on the screen; never the text or the number. */
    data class Event(val at: Long, val what: What, val name: String)
    enum class What { ADDED, DONE, FAILED, COMMAND, LIMIT, NO_REPLY }

    private data class Job(val kind: String, val id: String, val to: String, val sub: Int, val name: String, val at: Long)

    private const val DAILY_LINKS = 40
    private const val DAILY_REPLIES = 40
    private const val DAY = 86_400_000L

    private lateinit var app: Context
    private val lock = Mutex()
    private val jobs = MutableStateFlow<List<Job>>(emptyList())
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    fun init(context: Context) {
        app = context.applicationContext
        jobs.value = Lab.list("sms_jobs").mapNotNull { m ->
            runCatching { Job(m["kind"].toString(), m["id"].toString(), m["to"].toString(), (m["sub"] as Number).toInt(), m["name"].toString(), (m["at"] as Number).toLong()) }.getOrNull()
        }
        _events.value = Lab.list("sms_events").mapNotNull { m ->
            runCatching { Event((m["at"] as Number).toLong(), What.valueOf(m["what"].toString()), m["name"].toString()) }.getOrNull()
        }
        Lab.scope.launch {
            combine(AppGraph.api.downloads, AppGraph.torrents.torrents, jobs) { d, t, j -> Triple(d, t, j) }.collect { (d, t, j) ->
                for (job in j) try { when (job.kind) {
                    "file" -> d.firstOrNull { it.id.toString() == job.id }?.let { watchFile(job, it) }
                    else -> t.firstOrNull { it.id == job.id }?.let { i ->
                        when (i.state) {
                            TorrentState.SEEDING, TorrentState.COMPLETED -> finish(job, What.DONE, i.name, text(R.string.hp_sms_done, short(i.name), Fmt.bytes(i.totalWanted)))
                            TorrentState.ERROR -> finish(job, What.FAILED, i.name, text(R.string.hp_sms_failed, short(i.name), text(R.string.hp_why_other)))
                            else -> Unit
                        }
                    }
                } } catch (e: CancellationException) { throw e } catch (_: Exception) { } // one bad entry must not stop the others
            }
        }
    }

    // ---- settings ----

    val enabled: Boolean get() = Lab.get("sms_on") == "1"
    val word: String get() = Lab.secret("sms_word")
    val numbers: List<String> get() = Lab.secret("sms_numbers").lines().filter { it.isNotBlank() }
    val replies: Replies get() = runCatching { Replies.valueOf(Lab.get("sms_replies")) }.getOrDefault(Replies.DONE)

    fun hasSms(context: Context): Boolean = context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
    fun canReceive(context: Context): Boolean = granted(context, Manifest.permission.RECEIVE_SMS)
    fun canSend(context: Context): Boolean = sendPermissions.all { granted(context, it) }

    /** Android 8.0 alone also asks for the phone state before it sends an SMS. */
    val sendPermissions: Array<String> =
        if (Build.VERSION.SDK_INT == 26) arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.READ_PHONE_STATE) else arrayOf(Manifest.permission.SEND_SMS)
    private fun granted(c: Context, p: String) = ContextCompat.checkSelfPermission(c, p) == PackageManager.PERMISSION_GRANTED

    fun setWord(w: String) = Lab.putSecret("sms_word", w.trim())
    fun setNumbers(l: List<String>) { Lab.putSecret("sms_numbers", l.joinToString("\n")); if (l.isEmpty()) setEnabled(false) }
    fun setReplies(r: Replies) = Lab.put("sms_replies", r.name)

    fun setEnabled(on: Boolean) {
        Lab.put("sms_on", if (on) "1" else "0")
        app.packageManager.setComponentEnabledSetting(
            ComponentName(app, SmsReceiver::class.java),
            if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            PackageManager.DONT_KILL_APP,
        )
        if (!on) { jobs.value = emptyList(); saveJobs() }
    }

    /** The language of the screen, for answers written while no screen is open. */
    fun rememberLanguage(tag: String) { if (Lab.get("sms_lang") != tag) Lab.put("sms_lang", tag) }

    // ---- the phone outside: it only prepares a message, so it needs no permission ----

    val homeNumber: String get() = Lab.secret("sms_home_number")
    val homeWord: String get() = Lab.secret("sms_home_word")
    fun setHome(number: String, word: String) { Lab.putSecret("sms_home_number", number.trim()); Lab.putSecret("sms_home_word", word.trim()) }

    // ---- an SMS arrived ----

    suspend fun receive(from: String, body: String, sub: Int) {
        if (!enabled || numbers.none { TextOrder.sameNumber(it, from) }) return
        val order = TextOrder.read(body, word) ?: return
        when (order) {
            is TextOrder.Links -> order.links.forEach { add(it, from, sub) }
            TextOrder.Status -> { note(What.COMMAND, "status"); reply(from, sub, status()) }
            TextOrder.Pause -> {
                AppGraph.api.pauseAll(); runCatching { AppGraph.torrents.pauseAll() }
                note(What.COMMAND, "pause"); reply(from, sub, text(R.string.hp_sms_paused))
            }
            TextOrder.Resume -> {
                AppGraph.api.resumeAll(); runCatching { AppGraph.torrents.resumeAll() }
                note(What.COMMAND, "resume"); reply(from, sub, text(R.string.hp_sms_resumed))
            }
            TextOrder.Nothing -> reply(from, sub, text(R.string.hp_sms_help))
        }
    }

    private suspend fun add(link: String, from: String, sub: Int) {
        if (!take("sms_links_today", DAILY_LINKS)) { note(What.LIMIT, ""); return }
        val name = nameOf(link)
        try {
            val job = if (link.startsWith("magnet:", true) || link.substringBefore('?').endsWith(".torrent", true)) {
                val source = if (link.startsWith("magnet:", true)) TorrentSource.Magnet(link) else TorrentUrl.fetch(app, link, emptyMap())
                Job("torrent", AppGraph.torrents.add(source), from, sub, name, System.currentTimeMillis())
            } else {
                val id = try {
                    AppGraph.api.add(AddRequest(url = link, onDuplicate = ConflictPolicy.SKIP))
                } catch (e: DuplicateLinkException) {
                    val old = AppGraph.api.downloads.first().firstOrNull { it.id == e.existingId }
                    if (old?.state == DownloadState.FAILED || old?.state == DownloadState.CANCELLED) {
                        AppGraph.api.retry(e.existingId)
                        // Otherwise the old failure would be reported as the new result.
                        withTimeoutOrNull(3_000) { AppGraph.api.downloads.first { l -> l.none { it.id == e.existingId && it.state == old.state } } }
                    }
                    e.existingId
                }
                Job("file", id.toString(), from, sub, name, System.currentTimeMillis())
            }
            note(What.ADDED, name)
            if (replies == Replies.ALL) reply(from, sub, text(R.string.hp_sms_added, short(name)))
            val old = System.currentTimeMillis() - 30 * DAY
            lock.withLock { jobs.value = jobs.value.filter { it.at > old && !(it.id == job.id && it.kind == job.kind) } + job; saveJobs() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            note(What.FAILED, name)
            reply(from, sub, text(R.string.hp_sms_failed, short(name), text(R.string.hp_why_other)))
        }
    }

    private suspend fun watchFile(job: Job, i: DownloadItem) {
        when (i.state) {
            DownloadState.COMPLETED -> finish(job, What.DONE, i.fileName, text(R.string.hp_sms_done, short(i.fileName), Fmt.bytes(i.totalBytes ?: i.downloadedBytes)))
            DownloadState.FAILED -> finish(job, What.FAILED, i.fileName, text(R.string.hp_sms_failed, short(i.fileName), text(why(i.failure))))
            DownloadState.CANCELLED -> lock.withLock { drop(job) }
            else -> Unit
        }
    }

    private fun why(f: FailureKind?): Int = when (f) {
        FailureKind.LINK_EXPIRED -> R.string.hp_why_expired
        FailureKind.NO_SPACE -> R.string.hp_why_space
        FailureKind.CAPTIVE_PORTAL -> R.string.hp_why_page
        FailureKind.UNSUPPORTED_RESOURCE -> R.string.hp_why_choose
        FailureKind.PROTECTED -> R.string.hp_why_protected
        FailureKind.NETWORK -> R.string.hp_why_network
        FailureKind.HTTP -> R.string.hp_why_site
        else -> R.string.hp_why_other
    }

    /** The job leaves the list before its answer goes out, so an answer is never sent twice. */
    private suspend fun finish(job: Job, what: What, name: String, message: String) {
        if (!lock.withLock { drop(job) }) return
        note(what, name)
        reply(job.to, job.sub, message)
    }

    private fun drop(job: Job): Boolean {
        if (jobs.value.none { it.id == job.id && it.kind == job.kind }) return false
        jobs.value = jobs.value.filterNot { it.id == job.id && it.kind == job.kind }
        saveJobs()
        return true
    }

    private suspend fun status(): String {
        val d = AppGraph.api.downloads.first()
        val t = withTimeoutOrNull(1_000) { AppGraph.torrents.torrents.first() }.orEmpty()
        val running = d.filter { it.state in RUNNING }.map { i -> short(i.fileName) + (Fmt.percent(i)?.let { " $it%" } ?: "") } +
            t.filter { it.state == TorrentState.DOWNLOADING }.map { short(it.name) + " ${(it.progress * 100).toInt()}%" }
        val waiting = d.count { it.state in WAITING } + t.count { it.state == TorrentState.QUEUED || it.state == TorrentState.WAITING_NETWORK || it.state == TorrentState.FETCHING_METADATA }
        val paused = d.count { it.state == DownloadState.PAUSED } + t.count { it.state == TorrentState.PAUSED }
        val failed = d.count { it.state == DownloadState.FAILED } + t.count { it.state == TorrentState.ERROR }
        val head = text(R.string.hp_sms_status, Fmt.num(running.size), Fmt.num(waiting), Fmt.num(paused), Fmt.num(failed))
        return (listOf(head) + running.take(3)).joinToString("\n")
    }

    // ---- answers ----

    @SuppressLint("MissingPermission") // checked by canSend
    private suspend fun reply(to: String, sub: Int, message: String) {
        if (replies == Replies.NEVER) return
        if (!canSend(app) || !take("sms_replies_today", DAILY_REPLIES)) { note(What.NO_REPLY, ""); return }
        try {
            @Suppress("DEPRECATION")
            val m = when {
                sub >= 0 && Build.VERSION.SDK_INT >= 31 -> app.getSystemService(SmsManager::class.java).createForSubscriptionId(sub)
                sub >= 0 -> SmsManager.getSmsManagerForSubscriptionId(sub)
                else -> SmsManager.getDefault()
            }
            m.sendMultipartTextMessage(to, null, m.divideMessage(message), null, null)
        } catch (e: Exception) {
            Log.w("PowerFastSms", "answer not sent: ${if (e is SecurityException) e.message else e.javaClass.simpleName}")
            note(What.NO_REPLY, "")
        }
    }

    private suspend fun take(key: String, max: Int): Boolean = lock.withLock {
        val day = (System.currentTimeMillis() + java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis())) / DAY
        DailyCount(max).take(Lab.get(key), day)?.let { Lab.put(key, it); true } ?: false
    }

    private fun text(id: Int, vararg a: Any): String {
        val tag = Lab.get("sms_lang")
        val c = if (tag.isEmpty()) app else app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(java.util.Locale.forLanguageTag(tag)) })
        return c.getString(id, *a)
    }

    private fun short(n: String): String = if (n.length <= 40) n else n.take(25) + "…" + n.takeLast(12)

    private fun nameOf(link: String): String =
        if (link.startsWith("magnet:", true)) Regex("[?&]dn=([^&]+)").find(link)?.let { runCatching { java.net.URLDecoder.decode(it.groupValues[1], "UTF-8") }.getOrNull() } ?: "torrent"
        else FileNames.sanitize(runCatching { android.net.Uri.parse(link).let { it.lastPathSegment ?: it.host } }.getOrNull() ?: "file")

    private fun note(what: What, name: String) = synchronized(_events) {
        _events.value = (listOf(Event(System.currentTimeMillis(), what, name)) + _events.value).take(10)
        Lab.putList("sms_events", _events.value.map { mapOf("at" to it.at, "what" to it.what.name, "name" to it.name) })
    }

    private fun saveJobs() = Lab.putList("sms_jobs", jobs.value.map { mapOf("kind" to it.kind, "id" to it.id, "to" to it.to, "sub" to it.sub, "name" to it.name, "at" to it.at) })

    private val RUNNING = setOf(DownloadState.RUNNING, DownloadState.PROBING, DownloadState.VERIFYING)
    private val WAITING = setOf(DownloadState.QUEUED, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING)
}

/** Enabled only while the feature is on. Only the system may send this broadcast (BROADCAST_SMS in the manifest). */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent)?.filterNotNull().orEmpty()
        val from = parts.firstOrNull()?.originatingAddress ?: return
        val body = parts.joinToString("") { it.messageBody.orEmpty() }
        val sub = intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", intent.getIntExtra("subscription", -1))
        val result = goAsync()
        Lab.scope.launch { try { withTimeoutOrNull(9_000) { HomePhone.receive(from, body, sub) } } catch (e: CancellationException) { throw e } catch (_: Exception) { } finally { result.finish() } }
    }
}
