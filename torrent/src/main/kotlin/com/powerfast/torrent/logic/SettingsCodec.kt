package com.powerfast.torrent.logic

import com.powerfast.model.NetworkRule
import com.powerfast.torrent.EncryptionMode
import com.powerfast.torrent.SeedLimitAction
import com.powerfast.torrent.TorrentSettings

/** TorrentSettings <-> flat string map (SharedPreferences). Unknown or broken values fall back to defaults. */
object SettingsCodec {
    fun encode(s: TorrentSettings): Map<String, String> = buildMap {
        put("enabled", s.enabled.toString())
        put("sequentialByDefault", s.sequentialByDefault.toString())
        put("addDefaultTrackers", s.addDefaultTrackers.toString())
        put("defaultTrackers", s.defaultTrackers.joinToString("\n"))
        put("watchFolderEnabled", s.watchFolderEnabled.toString())
        s.watchFolderUri?.let { put("watchFolderUri", it) }
        put("removeAddedTorrentFiles", s.removeAddedTorrentFiles.toString())
        put("seedingEnabled", s.seedingEnabled.toString())
        put("maxActiveSeeds", s.maxActiveSeeds.toString())
        put("seedRatioLimit", s.seedRatioLimit?.toString() ?: "")
        put("seedTimeLimitMinutes", s.seedTimeLimitMinutes?.toString() ?: "")
        put("seedLimitAction", s.seedLimitAction.name)
        put("stopSeedingOnMeteredNetwork", s.stopSeedingOnMeteredNetwork.toString())
        put("downloadLimit", s.downloadLimit?.toString() ?: "")
        put("uploadLimit", s.uploadLimit?.toString() ?: "")
        put("seedingUploadLimit", s.seedingUploadLimit?.toString() ?: "")
        put("maxConnections", s.maxConnections.toString())
        put("maxConnectionsPerTorrent", s.maxConnectionsPerTorrent.toString())
        put("uploadSlotsPerTorrent", s.uploadSlotsPerTorrent.toString())
        put("maxActiveDownloads", s.maxActiveDownloads.toString())
        put("dht", s.dht.toString())
        put("lsd", s.lsd.toString())
        put("pex", s.pex.toString())
        put("utp", s.utp.toString())
        put("portMapping", s.portMapping.toString())
        put("incomingConnections", s.incomingConnections.toString())
        put("randomPort", s.randomPort.toString())
        put("listenPort", s.listenPort.toString())
        put("anonymousMode", s.anonymousMode.toString())
        put("encryption", s.encryption.name)
        put("networkRule", s.networkRule.name)
        put("bindToNetwork", s.bindToNetwork.toString())
        put("mergeSwarms", s.mergeSwarms.toString())
        put("peerRulesOn", s.peerRulesOn.toString())
        put("peerRules", s.peerRules)
        put("peerBlockHours", s.peerBlockHours.toString())
        put("bothNetworks", s.bothNetworks.toString())
        put("dhtIndex", s.dhtIndex.toString())
        put("i2pPort", s.i2pPort.toString())
    }

    fun decode(m: Map<String, String>): TorrentSettings {
        val d = TorrentSettings()
        fun b(k: String, def: Boolean) = m[k]?.toBooleanStrictOrNull() ?: def
        fun i(k: String, def: Int) = m[k]?.toIntOrNull() ?: def
        fun nl(k: String, def: Long?) = if (k in m) m[k]!!.toLongOrNull()?.takeIf { it > 0 } else def
        return TorrentSettings(
            enabled = b("enabled", d.enabled),
            sequentialByDefault = b("sequentialByDefault", d.sequentialByDefault),
            addDefaultTrackers = b("addDefaultTrackers", d.addDefaultTrackers),
            defaultTrackers = m["defaultTrackers"]?.let { TrackerRules.parseList(it) } ?: d.defaultTrackers,
            watchFolderEnabled = b("watchFolderEnabled", d.watchFolderEnabled),
            watchFolderUri = m["watchFolderUri"]?.takeIf { it.isNotBlank() },
            removeAddedTorrentFiles = b("removeAddedTorrentFiles", d.removeAddedTorrentFiles),
            seedingEnabled = b("seedingEnabled", d.seedingEnabled),
            maxActiveSeeds = i("maxActiveSeeds", d.maxActiveSeeds),
            seedRatioLimit = if ("seedRatioLimit" in m) m["seedRatioLimit"]!!.toDoubleOrNull() else d.seedRatioLimit,
            seedTimeLimitMinutes = if ("seedTimeLimitMinutes" in m) m["seedTimeLimitMinutes"]!!.toIntOrNull() else d.seedTimeLimitMinutes,
            seedLimitAction = m["seedLimitAction"]?.let { runCatching { SeedLimitAction.valueOf(it) }.getOrNull() } ?: d.seedLimitAction,
            stopSeedingOnMeteredNetwork = b("stopSeedingOnMeteredNetwork", d.stopSeedingOnMeteredNetwork),
            downloadLimit = nl("downloadLimit", d.downloadLimit),
            uploadLimit = nl("uploadLimit", d.uploadLimit),
            seedingUploadLimit = nl("seedingUploadLimit", d.seedingUploadLimit),
            maxConnections = i("maxConnections", d.maxConnections),
            maxConnectionsPerTorrent = i("maxConnectionsPerTorrent", d.maxConnectionsPerTorrent),
            uploadSlotsPerTorrent = i("uploadSlotsPerTorrent", d.uploadSlotsPerTorrent),
            maxActiveDownloads = i("maxActiveDownloads", d.maxActiveDownloads),
            dht = b("dht", d.dht),
            lsd = b("lsd", d.lsd),
            pex = b("pex", d.pex),
            utp = b("utp", d.utp),
            portMapping = b("portMapping", d.portMapping),
            incomingConnections = b("incomingConnections", d.incomingConnections),
            randomPort = b("randomPort", d.randomPort),
            listenPort = i("listenPort", d.listenPort),
            anonymousMode = b("anonymousMode", d.anonymousMode),
            encryption = m["encryption"]?.let { runCatching { EncryptionMode.valueOf(it) }.getOrNull() } ?: d.encryption,
            networkRule = m["networkRule"]?.let { runCatching { NetworkRule.valueOf(it) }.getOrNull() } ?: d.networkRule,
            bindToNetwork = b("bindToNetwork", d.bindToNetwork),
            mergeSwarms = b("mergeSwarms", d.mergeSwarms),
            peerRulesOn = b("peerRulesOn", d.peerRulesOn),
            peerRules = m["peerRules"] ?: d.peerRules,
            peerBlockHours = i("peerBlockHours", d.peerBlockHours).coerceIn(1, 720),
            bothNetworks = b("bothNetworks", d.bothNetworks),
            dhtIndex = b("dhtIndex", d.dhtIndex),
            i2pPort = i("i2pPort", d.i2pPort).coerceIn(0, 65535),
        )
    }
}

/** Watched folder rules (A-0363, ADM-0216): which entries to add, and whether to delete the file afterwards. */
object WatchFolderRules {
    data class Entry(val documentId: String, val name: String, val size: Long, val lastModified: Long)

    /** .torrent files not yet handled (same id + modification time = same file), up to 4 MiB each. */
    fun pending(entries: List<Entry>, handled: Set<String>): List<Entry> = entries.filter {
        it.name.lowercase().endsWith(".torrent") && it.size in 1..(4L * 1024 * 1024) && key(it) !in handled
    }

    fun key(e: Entry) = "${e.documentId}@${e.lastModified}"

    /** The file is deleted only after a successful add and only when the setting is on; a failed add keeps it. */
    fun deleteAfter(addSucceeded: Boolean, removeAddedFiles: Boolean) = addSucceeded && removeAddedFiles
}
