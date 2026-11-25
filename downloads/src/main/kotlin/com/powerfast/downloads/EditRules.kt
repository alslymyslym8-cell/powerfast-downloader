package com.powerfast.downloads

import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.DownloadState
import com.powerfast.model.EditRequest

/** Pure row changes for "edit download" (C-0088) and "download again" (C-0085); tested on the JVM. */
internal object EditRules {
    /**
     * [newName] is already sanitised, [checksum] already parsed to its canonical text. [resume]: the edit paused a
     * running transfer, so the task goes back to the queue.
     */
    fun apply(
        cur: TaskEntity,
        change: EditRequest,
        newName: String?,
        checksum: String?,
        plainHeadersJson: String?,
        replaceHeaders: Boolean,
        secretCipher: String?,
        resume: Boolean,
    ): TaskEntity {
        var next = cur
        if (newName != null && newName != cur.displayName) next = next.copy(displayName = newName, nameFromUser = true)
        val connections = change.connections
        if (connections != null) next = next.copy(maxConnections = connections.coerceIn(1, Mapping.MAX_CONNECTIONS))
        val limit = change.speedLimitBytesPerSecond
        if (limit != null) next = next.copy(speedLimit = limit.takeIf { it > 0 })
        val rule = change.networkRule
        if (rule != null) next = next.copy(networkPolicy = rule.name)
        if (change.checksum != null) next = next.copy(expectedHash = checksum, hashState = if (checksum != null) "PENDING" else "NONE")
        if (replaceHeaders) next = next.copy(headersJson = plainHeadersJson)
        if (secretCipher != null) next = next.copy(secretHeaders = secretCipher)
        if (resume && next.state == DownloadState.PAUSED.name) next = next.copy(state = DownloadState.QUEUED.name)
        return next
    }

    /** The row of a download that starts again from zero. Name, link, headers, limits and folder stay. */
    fun restarted(cur: TaskEntity): TaskEntity = cur.copy(
        state = DownloadState.QUEUED.name, stateReason = null, errorDetail = null,
        retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null, scheduledAt = null,
        probed = false, dataComplete = false, doneBytes = 0, journalSeq = 0, journalComplete = false, validator = null,
        completedAt = null, startedAt = null, destinationRef = null,
        hashState = if (cur.expectedHash != null) "PENDING" else "NONE",
        sizeRechecks = 0, portalAttempts = 0, waitReason = null,
    )
}
