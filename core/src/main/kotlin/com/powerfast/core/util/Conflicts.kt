package com.powerfast.core.util

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** Duplicate-link key (A-0136, B-0087): same scheme, host, port, path and query; case of scheme/host and the fragment ignored. */
object UrlKey {
    fun normalize(url: String): String {
        val u = url.trim().toHttpUrlOrNull() ?: return url.trim()
        val port = if (u.port == okhttp3.HttpUrl.defaultPort(u.scheme)) "" else ":${u.port}"
        val query = u.encodedQuery?.let { "?$it" } ?: ""
        return "${u.scheme}://${u.host.lowercase()}$port${u.encodedPath}$query"
    }

    fun sameOrigin(left: String, right: String): Boolean {
        val a = left.toHttpUrlOrNull() ?: return false
        val b = right.toHttpUrlOrNull() ?: return false
        return a.scheme == b.scheme && a.host == b.host && a.port == b.port
    }

    fun host(url: String?): String? = url?.trim()?.toHttpUrlOrNull()?.host?.lowercase()
}

/** Policy for a duplicate link or an existing file (A-0136, A-0148). Mirrors model's ConflictPolicy codes. */
enum class Conflict { ASK, RENAME, OVERWRITE, SKIP }

object ConflictRules {
    sealed class LinkDecision {
        /** Add a new task (with [rename] = true: under a unique name). */
        data class Add(val rename: Boolean) : LinkDecision()
        data class Skip(val existingId: Long) : LinkDecision()
        data class Replace(val existingId: Long) : LinkDecision()
    }

    /**
     * Duplicate link on add. [interactive]: the add dialog has already asked the user (B-0087), so ASK adds.
     * Non-interactive adds (import, intent) cannot ask: ASK behaves as SKIP there.
     */
    fun onDuplicateLink(policy: Conflict, existingId: Long?, interactive: Boolean): LinkDecision {
        if (existingId == null) return LinkDecision.Add(rename = false)
        return when (policy) {
            Conflict.ASK -> if (interactive) LinkDecision.Add(rename = false) else LinkDecision.Skip(existingId)
            Conflict.SKIP -> LinkDecision.Skip(existingId)
            Conflict.RENAME -> LinkDecision.Add(rename = true)
            Conflict.OVERWRITE -> LinkDecision.Replace(existingId)
        }
    }

    enum class FileDecision { WRITE_NEW_NAME, OVERWRITE, KEEP_EXISTING }

    /**
     * A file of the same name exists in the destination at publish time. Nobody can be asked in the background,
     * so ASK falls back to a new name (the safe choice: nothing is lost). OVERWRITE replaces only a file this
     * app may delete; the caller falls back to a new name otherwise.
     */
    fun onExistingFile(policy: Conflict, exists: Boolean): FileDecision = when {
        !exists -> FileDecision.WRITE_NEW_NAME
        policy == Conflict.OVERWRITE -> FileDecision.OVERWRITE
        policy == Conflict.SKIP -> FileDecision.KEEP_EXISTING
        else -> FileDecision.WRITE_NEW_NAME
    }
}
