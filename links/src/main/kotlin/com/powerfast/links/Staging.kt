package com.powerfast.links

import com.powerfast.r3.common.Glob
import com.powerfast.r3.common.SafeRegex
import com.powerfast.r3.common.Urls

/** One link waiting in the staging area before it becomes a download (B-0137). */
data class StagedLink(
    val url: String,
    val fileName: String,
    val sizeBytes: Long? = null,
    val status: LinkStatus = LinkStatus.UNKNOWN,
    val host: String = Urls.host(url) ?: "",
    val sourcePage: String? = null,
    val description: String? = null,
    val selected: Boolean = true,
)

data class StagedPackage(val name: String, val links: List<StagedLink>, val folder: String? = null, val comment: String? = null, val archivePasswords: List<String> = emptyList(), val autoExtract: Boolean? = null) {
    val totalBytes: Long get() = links.sumOf { it.sizeBytes ?: 0 }
    val online: Int get() = links.count { it.status == LinkStatus.ONLINE }
}

/** A reusable filter (B-0148 permanent exclusion, B-0149 views, B-0151 mass selection, C-0037…C-0039). All given conditions must hold. */
data class LinkFilter(
    val name: String = "",
    val hostPatterns: List<String> = emptyList(),
    val nameWildcards: List<String> = emptyList(),
    val nameRegex: String? = null,
    val extensions: Set<String> = emptySet(),
    val minBytes: Long? = null,
    val maxBytes: Long? = null,
    val statuses: Set<LinkStatus> = emptySet(),
    val urlContains: String? = null,
) {
    fun matches(l: StagedLink): Boolean {
        if (hostPatterns.isNotEmpty() && hostPatterns.none { Urls.hostMatches(it, l.host) }) return false
        if (nameWildcards.isNotEmpty() && nameWildcards.none { Glob.matches(it, l.fileName) }) return false
        if (nameRegex != null) { val r = SafeRegex.compile(nameRegex) ?: return false; if (!SafeRegex.contains(r, l.fileName)) return false }
        if (extensions.isNotEmpty() && Urls.extension(l.fileName) !in extensions.map { it.lowercase().trimStart('.') }) return false
        if (minBytes != null && (l.sizeBytes == null || l.sizeBytes < minBytes)) return false
        if (maxBytes != null && (l.sizeBytes == null || l.sizeBytes > maxBytes)) return false
        if (statuses.isNotEmpty() && l.status !in statuses) return false
        if (urlContains != null && !l.url.contains(urlContains, ignoreCase = true)) return false
        return true
    }
}

data class StagingOptions(
    /** Links matching any of these never enter the staging area (B-0148). */
    val exclusions: List<LinkFilter> = emptyList(),
    /** One package per host inside each package (B-0146). */
    val splitByHost: Boolean = false,
    /** Offline links go to a package of their own (B-0144). */
    val offlinePackage: Boolean = true,
    /** Single files with no set go to one shared package (B-0144). */
    val variousPackage: Boolean = true,
    val offlineName: String = "Offline",
    val variousName: String = "Various",
    /** Auto-confirm (B-0143): move online links to the list without asking; [autoStart] also starts them. */
    val autoConfirm: Boolean = false,
    val autoStart: Boolean = false,
)

object Staging {
    private val SET_SUFFIX = Regex("(?i)(\\.part\\d+\\.rar|\\.r\\d{2}|\\.rar|\\.z\\d{2}|\\.zip|\\.7z|\\.tar\\.gz|\\.tgz|\\.\\d{3}|\\.(?:7z|zip)\\.\\d{3})$")

    /** Package name for a file: multi-part archive members share their base name (B-0145 archive packagizer). */
    fun packageNameFor(fileName: String): String? {
        val m = SET_SUFFIX.find(fileName) ?: return null
        val base = fileName.substring(0, m.range.first)
        val isPart = Regex("(?i)(\\.part\\d+\\.rar|\\.r\\d{2}|\\.z\\d{2}|\\.\\d{3})$").containsMatchIn(fileName)
        return if (isPart && base.isNotEmpty()) base.removeSuffix(".7z").removeSuffix(".zip").removeSuffix(".7Z").removeSuffix(".ZIP") else null
    }

    fun stage(links: List<StagedLink>, options: StagingOptions = StagingOptions()): List<StagedPackage> {
        val admitted = links.filter { l -> options.exclusions.none { it.matches(l) } }.distinctBy { it.url }
        val groups = LinkedHashMap<String, MutableList<StagedLink>>()
        for (l in admitted) {
            val key = when {
                options.offlinePackage && (l.status == LinkStatus.OFFLINE || l.status == LinkStatus.EXPIRED) -> options.offlineName
                else -> packageNameFor(l.fileName) ?: if (options.variousPackage) options.variousName else l.fileName.substringBeforeLast('.', l.fileName)
            }
            groups.getOrPut(key) { ArrayList() } += l
        }
        val out = ArrayList<StagedPackage>()
        for ((name, members) in groups) {
            if (options.splitByHost && name != options.offlineName && members.map { it.host }.distinct().size > 1) {
                members.groupBy { it.host }.forEach { (h, ls) -> out += StagedPackage("$name ($h)", ls.sortedBy { it.fileName.lowercase() }) }
            } else out += StagedPackage(name, members.sortedBy { it.fileName.lowercase() })
        }
        return out
    }

    data class Confirmation(val toDownload: List<StagedLink>, val startNow: Boolean, val kept: List<StagedLink>)

    /** What leaves the staging area on its own (B-0143): only links known to be online; the rest wait for the user. */
    fun autoConfirm(packages: List<StagedPackage>, options: StagingOptions): Confirmation {
        val all = packages.flatMap { it.links }
        if (!options.autoConfirm) return Confirmation(emptyList(), false, all)
        val (go, stay) = all.partition { it.status == LinkStatus.ONLINE && it.selected }
        return Confirmation(go, options.autoStart, stay)
    }

    fun select(packages: List<StagedPackage>, filter: LinkFilter, selected: Boolean = true): List<StagedPackage> =
        packages.map { p -> p.copy(links = p.links.map { if (filter.matches(it)) it.copy(selected = selected) else it }) }

    fun view(packages: List<StagedPackage>, filter: LinkFilter): List<StagedPackage> =
        packages.mapNotNull { p -> p.links.filter { filter.matches(it) }.takeIf { it.isNotEmpty() }?.let { p.copy(links = it) } }

    /**
     * Direct-HTTP acceptance policy (B-0142): is a plain web link a file worth offering? Yes when the server
     * names a file, or the type is not a web page and the size passes the floor, or the extension is listed.
     */
    fun acceptDirect(check: LinkCheck, minBytes: Long = 0, extensions: Set<String> = emptySet()): Boolean {
        if (check.status != LinkStatus.ONLINE) return false
        val ext = Urls.extension(check.fileName ?: check.url)
        if (ext.isNotEmpty() && ext in extensions) return true
        val type = check.contentType?.lowercase() ?: ""
        if (type.startsWith("text/html") || type.startsWith("application/xhtml")) return false
        if (extensions.isNotEmpty() && ext !in extensions && type.isEmpty()) return false
        return (check.sizeBytes ?: 0) >= minBytes
    }
}

/** Remembered choices for the add dialog (B-0104 folder / package-name history, B-0116 and S-0041 "use last settings", C-0386 clear). */
class AddHistory(private val max: Int = 20) {
    private val folders = ArrayList<String>()
    private val packages = ArrayList<String>()
    private val urls = ArrayList<String>()
    var lastSettings: Map<String, String> = emptyMap()
        private set

    private fun push(list: MutableList<String>, v: String) { val t = v.trim(); if (t.isEmpty()) return; list.remove(t); list.add(0, t); while (list.size > max) list.removeAt(list.size - 1) }

    @Synchronized fun remember(folder: String?, packageName: String?, settings: Map<String, String> = emptyMap(), url: String? = null) {
        folder?.let { push(folders, it) }; packageName?.let { push(packages, it) }
        // Add-URL history keeps the address without its query so no token is stored.
        url?.let { push(urls, Urls.redact(it)) }
        if (settings.isNotEmpty()) lastSettings = settings.filterKeys { !it.contains("password", true) && !it.contains("cookie", true) && !it.contains("authorization", true) }
    }

    @Synchronized fun folders(): List<String> = ArrayList(folders)
    @Synchronized fun packageNames(): List<String> = ArrayList(packages)
    @Synchronized fun urls(): List<String> = ArrayList(urls)
    @Synchronized fun clearUrls() = urls.clear()
    @Synchronized fun clearAll() { folders.clear(); packages.clear(); urls.clear(); lastSettings = emptyMap() }

    @Synchronized fun toMap(): Map<String, Any?> = mapOf("folders" to ArrayList(folders), "packages" to ArrayList(packages), "urls" to ArrayList(urls), "last" to lastSettings)

    @Suppress("UNCHECKED_CAST")
    @Synchronized fun load(m: Map<String, Any?>) {
        clearAll()
        (m["folders"] as? List<*>)?.filterIsInstance<String>()?.asReversed()?.forEach { push(folders, it) }
        (m["packages"] as? List<*>)?.filterIsInstance<String>()?.asReversed()?.forEach { push(packages, it) }
        (m["urls"] as? List<*>)?.filterIsInstance<String>()?.asReversed()?.forEach { push(urls, it) }
        lastSettings = (m["last"] as? Map<String, Any?>)?.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }?.toMap() ?: emptyMap()
    }
}
