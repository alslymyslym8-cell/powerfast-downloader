package com.powerfast.updater

import java.security.MessageDigest

object Versions {
    /** Versions only move forward (ADR-015 item 2): strictly greater versionCode. */
    fun isUpgrade(installedVersionCode: Long, candidateVersionCode: Long): Boolean =
        candidateVersionCode > installedVersionCode

    /**
     * Compares dotted version names for display and sorting ("0.3.0" < "0.3.1" < "0.10.0";
     * "0.4.0-rc.1" < "0.4.0"). versionCode stays the authority for update decisions.
     */
    fun compareNames(a: String, b: String): Int {
        val (ma, pa) = split(a)
        val (mb, pb) = split(b)
        for (i in 0 until maxOf(ma.size, mb.size)) {
            val c = (ma.getOrElse(i) { 0L }).compareTo(mb.getOrElse(i) { 0L })
            if (c != 0) return c
        }
        if (pa.isEmpty() && pb.isEmpty()) return 0
        if (pa.isEmpty()) return 1
        if (pb.isEmpty()) return -1
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val x = pa.getOrNull(i) ?: return -1
            val y = pb.getOrNull(i) ?: return 1
            val nx = x.toLongOrNull()
            val ny = y.toLongOrNull()
            val c = when {
                nx != null && ny != null -> nx.compareTo(ny)
                nx != null -> -1
                ny != null -> 1
                else -> x.compareTo(y)
            }
            if (c != 0) return c
        }
        return 0
    }

    private fun split(v: String): Pair<List<Long>, List<String>> {
        val t = v.trim().removePrefix("v").removePrefix("V").substringBefore('+')
        val main = t.substringBefore('-')
        val pre = if (t.contains('-')) t.substringAfter('-') else ""
        return main.split('.').map { part -> part.takeWhile { it.isDigit() }.toLongOrNull() ?: 0L } to
            (if (pre.isEmpty()) emptyList() else pre.split('.'))
    }
}

object Rollout {
    /**
     * Stable bucket 0..99 for this install and this version. [installId] is a random value kept on the
     * device; it is never sent anywhere. A new version reshuffles the buckets.
     */
    fun bucket(installId: String, versionCode: Long): Int {
        val d = MessageDigest.getInstance("SHA-256").digest("$installId:$versionCode".toByteArray())
        val n = ((d[0].toLong() and 0xFF) shl 24) or ((d[1].toLong() and 0xFF) shl 16) or
            ((d[2].toLong() and 0xFF) shl 8) or (d[3].toLong() and 0xFF)
        return (n % 100).toInt()
    }

    fun includes(rolloutPercent: Int, bucket: Int): Boolean = bucket < rolloutPercent
}

object Channels {
    const val STABLE = "stable"
    const val BETA = "beta"

    /** A beta user also receives stable releases; a stable user receives stable only. */
    fun accepts(userChannel: String, releaseChannel: String): Boolean =
        releaseChannel == STABLE || releaseChannel == userChannel.lowercase()
}

enum class NoUpdateReason { UP_TO_DATE, HALTED, NOT_IN_ROLLOUT, DEVICE_TOO_OLD, WRONG_PACKAGE, SKIPPED_BY_USER }

sealed interface Selection {
    data class Update(val release: UpdateRelease) : Selection
    data class None(val reason: NoUpdateReason) : Selection
}

object UpdateSelector {
    /**
     * Picks the newest release this install may take. [manual] (the user tapped "check now") ignores the
     * staged-rollout percentage and a skipped version, never a halt, a downgrade, minSdk or the channel.
     */
    fun select(
        manifest: UpdateManifest,
        installed: InstalledApp,
        channel: String,
        installId: String,
        manual: Boolean,
        skippedVersionCode: Long = 0,
    ): Selection {
        if (manifest.packageName != null && manifest.packageName != installed.packageName) {
            return Selection.None(NoUpdateReason.WRONG_PACKAGE)
        }
        if (manifest.halted) return Selection.None(NoUpdateReason.HALTED)
        val newer = manifest.releases.filter {
            Channels.accepts(channel, it.channel) && Versions.isUpgrade(installed.versionCode, it.versionCode)
        }
        if (newer.isEmpty()) return Selection.None(NoUpdateReason.UP_TO_DATE)
        val live = newer.filter { !it.halted }
        if (live.isEmpty()) return Selection.None(NoUpdateReason.HALTED)
        val fits = live.filter { it.minSdk <= installed.sdkInt }
        if (fits.isEmpty()) return Selection.None(NoUpdateReason.DEVICE_TOO_OLD)
        val rolled = fits.filter { manual || Rollout.includes(it.rolloutPercent, Rollout.bucket(installId, it.versionCode)) }
        if (rolled.isEmpty()) return Selection.None(NoUpdateReason.NOT_IN_ROLLOUT)
        val best = rolled.maxByOrNull { it.versionCode }!!
        if (!manual && best.versionCode == skippedVersionCode) return Selection.None(NoUpdateReason.SKIPPED_BY_USER)
        return Selection.Update(best)
    }
}

/** Periodic check policy (FR-294: only when the user enabled it; Wi-Fi only by default, ADR-015 item 5). */
object CheckPolicy {
    const val DEFAULT_INTERVAL_MS = 24L * 60 * 60 * 1000

    enum class Decision { RUN, DISABLED, OFFLINE, METERED, TOO_SOON }

    fun decide(
        enabled: Boolean,
        wifiOnly: Boolean,
        online: Boolean,
        metered: Boolean,
        lastCheckAtMs: Long,
        nowMs: Long,
        intervalMs: Long = DEFAULT_INTERVAL_MS,
    ): Decision = when {
        !enabled -> Decision.DISABLED
        !online -> Decision.OFFLINE
        wifiOnly && metered -> Decision.METERED
        // A clock set back must not block checks for ever.
        lastCheckAtMs in 1..nowMs && nowMs - lastCheckAtMs < intervalMs -> Decision.TOO_SOON
        else -> Decision.RUN
    }
}
