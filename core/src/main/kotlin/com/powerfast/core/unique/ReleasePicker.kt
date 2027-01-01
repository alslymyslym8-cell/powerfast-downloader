package com.powerfast.core.unique

/** R25: the file of a release page that fits this phone. */
object ReleasePicker {
    private val ABI = mapOf(
        "arm64-v8a" to listOf("arm64-v8a", "arm64", "aarch64", "armv8"),
        "armeabi-v7a" to listOf("armeabi-v7a", "armeabi", "armv7a", "armv7", "arm32"),
        "x86_64" to listOf("x86_64", "x86-64", "amd64", "x64"),
        "x86" to listOf("i686", "i386", "x86"),
    )
    private val UNIVERSAL = listOf("universal", "fat", "noarch", "all")
    private val SIDE_FILES = Regex("\\.(?:sha\\d*|sha\\d+sum|md5|asc|sig|minisig|sbom|json|txt|idsig|pem|blockmap|apk\\..+)$|debug|unsigned|symbols|mapping", RegexOption.IGNORE_CASE)

    /** The public API address for a GitHub or Codeberg project or release page; null for any other link. */
    fun apiUrl(page: String): String? {
        val m = Regex("^https?://(?:www\\.)?(github\\.com|codeberg\\.org)/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+?)(?:\\.git)?/?(?:/releases(?:/(?:latest|tag/([^/?#]+)))?/?)?(?:[?#].*)?$").find(page) ?: return null
        val (host, owner, repo, tag) = m.destructured
        val root = if (host == "github.com") "https://api.github.com/repos" else "https://codeberg.org/api/v1/repos"
        return "$root/$owner/$repo/releases/" + if (tag.isEmpty()) "latest" else "tags/$tag"
    }

    /** The ABI named in [name], null when none is. The longest word wins: "x86_64" is not "x86". */
    fun abiOf(name: String): String? {
        val n = name.lowercase()
        return ABI.flatMap { (abi, words) -> words.map { it to abi } }.sortedByDescending { it.first.length }
            .firstOrNull { (w, _) -> Regex("(?<![a-z0-9])${Regex.escape(w)}(?![a-z0-9])").containsMatchIn(n) }?.second
    }

    /** Installable files, best first; files for another processor are left out. [abis] = Build.SUPPORTED_ABIS. */
    fun rank(names: List<String>, abis: List<String>): List<String> = names
        .filter { it.lowercase().endsWith(".apk") && !SIDE_FILES.containsMatchIn(it) }
        .mapNotNull { n ->
            val abi = abiOf(n)
            val score = when {
                abi != null -> abis.indexOf(abi).takeIf { it >= 0 } ?: return@mapNotNull null
                UNIVERSAL.any { Regex("(?<![a-z0-9])$it(?![a-z0-9])").containsMatchIn(n.lowercase()) } -> 50
                else -> 60
            }
            n to score
        }.sortedWith(compareBy({ it.second }, { it.first.length })).map { it.first }
}
