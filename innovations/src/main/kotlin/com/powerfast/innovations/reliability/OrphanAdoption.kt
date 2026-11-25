package com.powerfast.innovations.reliability

import java.io.File
import java.io.RandomAccessFile

/**
 * N-011 — adopt orphaned partial files (browser `.crdownload` / `.part`, other apps). A partial file is adopted
 * only when sampled windows of it equal the same byte ranges of the link (overlap check); otherwise refused.
 * N-012 — live relocation plan when storage fails. Pure logic: the caller supplies the remote bytes.
 */
object OrphanAdoption {
    private val SUFFIXES = listOf(".crdownload", ".part", ".partial", ".download", ".tmp", ".opdownload", ".!ut", ".pfpart")

    /** Partial-file candidates for [fileName] among [names] of a folder. */
    fun candidates(fileName: String, names: List<String>): List<String> = names.filter { n ->
        val l = n.lowercase(); val f = fileName.lowercase()
        SUFFIXES.any { l == f + it } || (l.startsWith(f.substringBeforeLast('.')) && SUFFIXES.any { l.endsWith(it) })
    }

    data class Window(val offset: Long, val length: Int)

    /** Windows to compare: the first block, the last block before the end of the partial, and evenly spread samples. */
    fun sampleWindows(partialLength: Long, window: Int = 64 * 1024, samples: Int = 4): List<Window> {
        if (partialLength <= 0) return emptyList()
        if (partialLength <= window) return listOf(Window(0, partialLength.toInt()))
        val out = LinkedHashSet<Window>(); out += Window(0, window)
        for (i in 1 until samples) out += Window(((partialLength - window) * i / samples), window)
        out += Window(partialLength - window, window)
        return out.toList()
    }

    sealed class Decision {
        /** Resume from [resumeFrom]; the prefix is not fetched again. */
        data class Adopt(val resumeFrom: Long, val bytesCompared: Long) : Decision()
        data class Refuse(val reason: String) : Decision()
    }

    /**
     * [fetch] returns the remote bytes of a window (a ranged GET) or null when the server has no range support.
     * Trailing bytes of a partial may be garbage after a crash, so the last [trimTail] bytes are dropped.
     */
    fun decide(partial: File, remoteLength: Long?, trimTail: Long = 4096, fetch: (Window) -> ByteArray?): Decision {
        val len = (partial.length() - trimTail).coerceAtLeast(0)
        if (len == 0L) return Decision.Refuse("partial file is empty")
        if (remoteLength != null && partial.length() > remoteLength) return Decision.Refuse("partial file is longer than the remote file")
        var compared = 0L
        RandomAccessFile(partial, "r").use { raf ->
            for (w in sampleWindows(len)) {
                val remote = fetch(w) ?: return Decision.Refuse("server does not support ranges; cannot prove the files match")
                if (remote.size != w.length) return Decision.Refuse("server returned a different range length")
                val local = ByteArray(w.length); raf.seek(w.offset); raf.readFully(local)
                if (!local.contentEquals(remote)) return Decision.Refuse("content differs at offset ${w.offset}")
                compared += w.length
            }
        }
        return Decision.Adopt(len, compared)
    }
}

object Relocation {
    enum class Trigger { STORAGE_FULL, VOLUME_REMOVED, WRITE_ERROR }
    data class Volume(val id: String, val label: String, val freeBytes: Long, val removable: Boolean, val writable: Boolean)
    data class Plan(val pauseFirst: Boolean, val target: Volume?, val movePartial: Boolean, val bytesToMove: Long, val refetchBytes: Long, val reasonCode: String)

    /**
     * Always pause first. The partial data and its ledger move together when the old volume is still readable
     * (0 completed blocks re-fetched); when it was removed, the task waits for the card or restarts elsewhere
     * only on the user's choice.
     */
    fun plan(trigger: Trigger, partialBytes: Long, remainingBytes: Long?, current: String, volumes: List<Volume>, marginBytes: Long = 50L * 1024 * 1024): Plan {
        val oldReadable = trigger != Trigger.VOLUME_REMOVED
        val need = (remainingBytes ?: 0) + (if (oldReadable) partialBytes else partialBytes + 0) + marginBytes
        val target = volumes.filter { it.id != current && it.writable && it.freeBytes >= need }.maxByOrNull { it.freeBytes }
        return when {
            target == null -> Plan(true, null, false, 0, 0, if (oldReadable) "no_volume_with_space" else "wait_for_volume")
            oldReadable -> Plan(true, target, true, partialBytes, 0, "move_partial_and_ledger")
            else -> Plan(true, target, false, 0, partialBytes, "old_volume_gone_user_choice")
        }
    }
}
