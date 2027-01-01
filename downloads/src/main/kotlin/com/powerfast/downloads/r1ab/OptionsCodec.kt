package com.powerfast.downloads.r1ab

import com.powerfast.core.r1ab.FolderNames
import com.powerfast.core.r1ab.TlsChoice
import com.powerfast.core.util.Json
import com.powerfast.model.CompletionAction
import com.powerfast.model.EngineOptions
import com.powerfast.model.HostProfile
import com.powerfast.model.SplitMode
import com.powerfast.model.TrickleMode
import com.powerfast.model.UniqueOptions

/** Per-download record kept beside the task row (no Room change): choices of the add sheet and engine notes. */
internal data class TaskRecord(
    val folder: String? = null,
    val onComplete: String? = null,
    val pageUrl: String? = null,
    val forced: Boolean = false,
    val hashes: Map<String, String> = emptyMap(),
    val trickle: Boolean = false,
    val lastSpeed: Long? = null,
    /** X06: ETag or Last-Modified of the downloaded version, even a weak one (it is only compared, never resumed from). */
    val syncTag: String? = null,
    val keepInSync: Boolean = false,
    val syncCheckedAt: Long = 0,
    val syncSame: Int = 0,
    /** R12: the OpenTimestamps proof, Base64. */
    val timeProof: String? = null,
) {
    val isEmpty: Boolean get() = this == EMPTY

    companion object {
        val EMPTY = TaskRecord()
    }
}

/**
 * JSON form of [EngineOptions] and [TaskRecord] (pure; tested on the JVM). Host passwords are never part of the
 * options JSON: [secrets] / [withSecrets] carry them separately so they can be stored encrypted.
 */
internal object OptionsCodec {
    fun clamp(o: EngineOptions): EngineOptions = o.copy(
        maxRetries = o.maxRetries.coerceIn(-1, 1000),
        checkpointSeconds = o.checkpointSeconds.coerceIn(1, 30),
        speedFloorBytesPerSecond = o.speedFloorBytesPerSecond.coerceIn(0, 1L shl 20),
        speedFloorWindowSeconds = o.speedFloorWindowSeconds.coerceIn(3, 120),
        autoHash = o.autoHash?.lowercase()?.takeIf { it in HASHES },
        maxSizeOnMobileBytes = o.maxSizeOnMobileBytes.coerceAtLeast(0),
        wifiAboveBytes = o.wifiAboveBytes.coerceAtLeast(0),
        userAgent = o.userAgent?.trim()?.filter { it.code >= 0x20 && it.code != 0x7F }?.take(400)?.takeIf { it.isNotEmpty() },
        minTls = TlsChoice.normalize(o.minTls),
        hostProfiles = o.hostProfiles.map {
            it.copy(
                pattern = it.pattern.trim().lowercase(),
                speedLimitBytesPerSecond = it.speedLimitBytesPerSecond?.takeIf { v -> v > 0 },
                userAgent = it.userAgent?.trim()?.filter { c -> c.code >= 0x20 && c.code != 0x7F }?.takeIf { v -> v.isNotEmpty() },
                username = it.username?.takeIf { v -> v.isNotEmpty() && ':' !in v },
                password = it.password?.takeIf { v -> v.isNotEmpty() },
            )
        }.filter { it.pattern.isNotEmpty() && it.pattern.none { c -> c.isWhitespace() || c == '/' } }.distinctBy { it.pattern }.take(100),
        maxParallelOnMobile = o.maxParallelOnMobile.coerceIn(0, 10),
        forceExtraSlots = o.forceExtraSlots.coerceIn(1, 5),
        defaultFolder = FolderNames.clean(o.defaultFolder),
        recentFolders = o.recentFolders.map { FolderNames.clean(it) }.filter { it.isNotEmpty() }.distinct().take(FolderNames.MAX_RECENT),
        windowDays = o.windowDays.filter { it in 1..7 }.toSet(),
        pauseBelowBatteryPercent = o.pauseBelowBatteryPercent.coerceIn(0, 90),
        numerals = if (o.numerals == "arabic") "arabic" else "latin",
        unique = o.unique.copy(bondingMonthlyCapBytes = o.unique.bondingMonthlyCapBytes.coerceIn(0, 1L shl 40)),
    )

    val HASHES = setOf("md5", "sha1", "sha256")

    fun javaAlgorithm(name: String): String? = when (name.lowercase().replace("-", "")) {
        "md5" -> "MD5"
        "sha1" -> "SHA-1"
        "sha256" -> "SHA-256"
        "sha512" -> "SHA-512"
        else -> null
    }

    fun toJson(o: EngineOptions): String = Json.stringify(
        linkedMapOf<String, Any?>(
            "splitMode" to o.splitMode.name, "maxRetries" to o.maxRetries, "preallocate" to o.preallocate,
            "checkpointSeconds" to o.checkpointSeconds, "speedFloor" to o.speedFloorBytesPerSecond,
            "speedFloorWindow" to o.speedFloorWindowSeconds, "autoHash" to o.autoHash, "maxSizeOnMobile" to o.maxSizeOnMobileBytes,
            "trickle" to o.trickle.name, "wifiAbove" to o.wifiAboveBytes, "userAgent" to o.userAgent, "minTls" to o.minTls,
            "hostProfiles" to o.hostProfiles.map {
                linkedMapOf<String, Any?>("pattern" to it.pattern, "speed" to it.speedLimitBytesPerSecond, "userAgent" to it.userAgent, "username" to it.username)
            },
            "maxParallelOnMobile" to o.maxParallelOnMobile, "forceExtraSlots" to o.forceExtraSlots,
            "linkHandler" to o.linkHandlerEnabled, "quickAdd" to o.quickAdd, "autoAddIntercepted" to o.autoAddIntercepted,
            "clipboardWatch" to o.clipboardWatch, "beautifyNames" to o.beautifyNames, "catalogByType" to o.catalogByType,
            "defaultFolder" to o.defaultFolder, "recentFolders" to o.recentFolders, "windowDays" to o.windowDays.sorted(),
            "closeAfterScheduledStop" to o.closeAfterScheduledStop, "pauseBelowBattery" to o.pauseBelowBatteryPercent,
            "onlyWhenCharging" to o.onlyWhenCharging, "onComplete" to o.onComplete.name, "exitWhenAllDone" to o.exitWhenAllDone,
            "soundOnComplete" to o.soundOnComplete, "numerals" to o.numerals, "expertMode" to o.expertMode,
            "unique" to o.unique.let {
                linkedMapOf<String, Any?>(
                    "hedgeTail" to it.hedgeTail, "learnSites" to it.learnSites, "edgesFirst" to it.edgesFirst,
                    "fullSpeedWhenIdle" to it.fullSpeedWhenIdle, "politeSpeed" to it.politeSpeed,
                    "bonding" to it.bonding, "bondingCap" to it.bondingMonthlyCapBytes, "betterQuality" to it.betterQuality, "allServers" to it.allServers,
                )
            },
        ),
    )

    fun fromJson(json: String?): EngineOptions {
        val m = parseObject(json) ?: return EngineOptions()
        val d = EngineOptions()
        fun str(k: String): String? = m[k] as? String
        fun int(k: String, def: Int): Int = (m[k] as? Number)?.toInt() ?: def
        fun long(k: String, def: Long): Long = (m[k] as? Number)?.toLong() ?: def
        fun bool(k: String, def: Boolean): Boolean = m[k] as? Boolean ?: def
        return clamp(
            EngineOptions(
                splitMode = enumOr(str("splitMode"), d.splitMode),
                maxRetries = int("maxRetries", d.maxRetries),
                preallocate = bool("preallocate", d.preallocate),
                checkpointSeconds = int("checkpointSeconds", d.checkpointSeconds),
                speedFloorBytesPerSecond = long("speedFloor", d.speedFloorBytesPerSecond),
                speedFloorWindowSeconds = int("speedFloorWindow", d.speedFloorWindowSeconds),
                autoHash = str("autoHash"),
                maxSizeOnMobileBytes = long("maxSizeOnMobile", 0),
                trickle = enumOr(str("trickle"), d.trickle),
                wifiAboveBytes = long("wifiAbove", 0),
                userAgent = str("userAgent"),
                minTls = str("minTls") ?: d.minTls,
                hostProfiles = (m["hostProfiles"] as? List<*>).orEmpty().mapNotNull { e ->
                    val p = e as? Map<*, *> ?: return@mapNotNull null
                    HostProfile(
                        pattern = p["pattern"] as? String ?: return@mapNotNull null,
                        speedLimitBytesPerSecond = (p["speed"] as? Number)?.toLong(),
                        userAgent = p["userAgent"] as? String,
                        username = p["username"] as? String,
                    )
                },
                maxParallelOnMobile = int("maxParallelOnMobile", 0),
                forceExtraSlots = int("forceExtraSlots", d.forceExtraSlots),
                linkHandlerEnabled = bool("linkHandler", true),
                quickAdd = bool("quickAdd", false),
                autoAddIntercepted = bool("autoAddIntercepted", false),
                clipboardWatch = bool("clipboardWatch", true),
                beautifyNames = bool("beautifyNames", false),
                catalogByType = bool("catalogByType", false),
                defaultFolder = str("defaultFolder").orEmpty(),
                recentFolders = (m["recentFolders"] as? List<*>).orEmpty().filterIsInstance<String>(),
                windowDays = (m["windowDays"] as? List<*>).orEmpty().mapNotNull { (it as? Number)?.toInt() }.toSet(),
                closeAfterScheduledStop = bool("closeAfterScheduledStop", false),
                pauseBelowBatteryPercent = int("pauseBelowBattery", 0),
                onlyWhenCharging = bool("onlyWhenCharging", false),
                onComplete = enumOr(str("onComplete"), CompletionAction.NONE),
                exitWhenAllDone = bool("exitWhenAllDone", false),
                soundOnComplete = bool("soundOnComplete", false),
                numerals = str("numerals") ?: "latin",
                expertMode = bool("expertMode", false),
                unique = (m["unique"] as? Map<*, *>).orEmpty().let { u ->
                    fun flag(k: String, def: Boolean) = u[k] as? Boolean ?: def
                    UniqueOptions(
                        hedgeTail = flag("hedgeTail", d.unique.hedgeTail),
                        learnSites = flag("learnSites", d.unique.learnSites),
                        edgesFirst = flag("edgesFirst", d.unique.edgesFirst),
                        fullSpeedWhenIdle = flag("fullSpeedWhenIdle", d.unique.fullSpeedWhenIdle),
                        politeSpeed = flag("politeSpeed", d.unique.politeSpeed),
                        bonding = flag("bonding", d.unique.bonding),
                        bondingMonthlyCapBytes = (u["bondingCap"] as? Number)?.toLong() ?: d.unique.bondingMonthlyCapBytes,
                        betterQuality = flag("betterQuality", d.unique.betterQuality),
                        allServers = flag("allServers", d.unique.allServers),
                    )
                },
            ),
        )
    }

    /** pattern → password, as JSON (to be encrypted); null when there is none. */
    fun secrets(o: EngineOptions): String? {
        val m = o.hostProfiles.filter { it.password != null }.associate { it.pattern to it.password }
        return if (m.isEmpty()) null else Json.stringify(m)
    }

    fun withSecrets(o: EngineOptions, secretsJson: String?): EngineOptions {
        val m = parseObject(secretsJson) ?: return o
        return o.copy(hostProfiles = o.hostProfiles.map { it.copy(password = m[it.pattern] as? String) })
    }

    fun taskToJson(r: TaskRecord): String = Json.stringify(
        linkedMapOf<String, Any?>(
            "folder" to r.folder, "onComplete" to r.onComplete, "pageUrl" to r.pageUrl, "forced" to r.forced,
            "hashes" to r.hashes, "trickle" to r.trickle, "lastSpeed" to r.lastSpeed,
            "syncTag" to r.syncTag, "keepInSync" to r.keepInSync, "syncCheckedAt" to r.syncCheckedAt, "syncSame" to r.syncSame, "timeProof" to r.timeProof,
        ),
    )

    fun taskFromJson(json: String?): TaskRecord {
        val m = parseObject(json) ?: return TaskRecord.EMPTY
        return TaskRecord(
            folder = m["folder"] as? String,
            onComplete = m["onComplete"] as? String,
            pageUrl = m["pageUrl"] as? String,
            forced = m["forced"] as? Boolean ?: false,
            hashes = (m["hashes"] as? Map<*, *>).orEmpty().entries.mapNotNull { (k, v) -> if (k is String && v is String) k to v else null }.toMap(),
            trickle = m["trickle"] as? Boolean ?: false,
            lastSpeed = (m["lastSpeed"] as? Number)?.toLong(),
            syncTag = m["syncTag"] as? String,
            keepInSync = m["keepInSync"] as? Boolean ?: false,
            syncCheckedAt = (m["syncCheckedAt"] as? Number)?.toLong() ?: 0,
            syncSame = (m["syncSame"] as? Number)?.toInt() ?: 0,
            timeProof = m["timeProof"] as? String,
        )
    }

    private fun parseObject(json: String?): Map<*, *>? = if (json.isNullOrBlank()) null else try {
        Json.parse(json) as? Map<*, *>
    } catch (e: Json.ParseException) {
        null
    }

    private inline fun <reified E : Enum<E>> enumOr(code: String?, fallback: E): E =
        code?.let { c -> enumValues<E>().firstOrNull { it.name == c } } ?: fallback
}
