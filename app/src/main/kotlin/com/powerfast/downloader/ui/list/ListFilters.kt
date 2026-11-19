package com.powerfast.downloader.ui.list

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import java.time.LocalDate
import java.time.ZoneId

internal enum class SortKey { ORDER, SIZE, NAME, TIME, CATEGORY }
internal enum class PurgeGroup { ALL, FINISHED, FAILED }

internal fun fileGroup(item: DownloadItem): String {
    val mime = item.mimeType.orEmpty().substringBefore(';').lowercase()
    val type = mime.substringBefore('/')
    if (type in setOf("audio", "video", "image", "text")) return type
    val ext = item.fileName.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "mp4", "mkv", "webm", "mov", "avi", "ts" -> "video"
        "mp3", "m4a", "aac", "ogg", "flac", "wav", "opus" -> "audio"
        "png", "jpg", "jpeg", "gif", "webp", "avif" -> "image"
        "pdf", "doc", "docx", "txt", "csv", "epub", "odt" -> "text"
        "zip", "rar", "7z", "gz", "tar", "bz2", "xz", "tgz" -> "archive"
        "apk", "exe", "dmg", "msi" -> "app"
        else -> "other"
    }
}

internal fun sortItems(items: List<DownloadItem>, key: SortKey, descending: Boolean): List<DownloadItem> {
    val order: Comparator<DownloadItem> = when (key) {
        SortKey.ORDER -> compareBy { it.queuePosition }
        SortKey.SIZE -> compareBy { it.totalBytes }
        SortKey.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.fileName }
        SortKey.TIME -> compareBy { it.createdAtMillis }
        SortKey.CATEGORY -> compareBy { fileGroup(it) }
    }
    return items.sortedWith((if (descending) order.reversed() else order).thenBy { it.queuePosition }.thenBy { it.id })
}

internal fun filterItems(items: List<DownloadItem>, group: String?, state: DownloadState?, startDay: Long?, endDay: Long?,
                        zone: ZoneId = ZoneId.systemDefault()): List<DownloadItem> {
    val start = startDay?.let { LocalDate.ofEpochDay(it).atStartOfDay(zone).toInstant().toEpochMilli() } ?: Long.MIN_VALUE
    val end = endDay?.let { LocalDate.ofEpochDay(it + 1).atStartOfDay(zone).toInstant().toEpochMilli() } ?: Long.MAX_VALUE
    return items.filter { (group == null || group == fileGroup(it)) && (state == null || state == it.state) &&
        it.createdAtMillis >= start && it.createdAtMillis < end }
}

internal fun purgeIds(items: List<DownloadItem>, group: PurgeGroup): List<Long> = items.filter {
    when (group) {
        PurgeGroup.ALL -> true
        PurgeGroup.FINISHED -> it.state == DownloadState.COMPLETED
        PurgeGroup.FAILED -> it.state == DownloadState.FAILED
    }
}.map { it.id }
