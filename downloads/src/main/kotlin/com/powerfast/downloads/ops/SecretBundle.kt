package com.powerfast.downloads.ops

import com.powerfast.core.util.Json

/**
 * Plain text inside a password-encrypted export (CR-1): the normal export plus the secrets that a plain export
 * leaves out. Only ever written after encryption by [com.powerfast.core.inc3.PasswordBox].
 */
internal object SecretBundle {
    data class Bundle(
        val export: String,
        val proxy: String?,
        val proxies: List<Pair<String, String>>,
        val taskSecrets: List<Pair<String, Map<String, String>>>,
        val extraSettings: Map<String, Any?>,
    )

    fun encode(
        export: String,
        proxy: String?,
        proxies: List<Pair<String, String>>,
        taskSecrets: List<Map<String, Any?>>,
        extraSettings: Map<String, Any?>,
    ): String = Json.stringify(
        linkedMapOf(
            "format" to "powerfast-secret-bundle",
            "version" to 1,
            "export" to export,
            "proxy" to proxy,
            "proxies" to proxies.map { linkedMapOf("name" to it.first, "spec" to it.second) },
            "taskSecrets" to taskSecrets,
            "extraSettings" to extraSettings,
        ),
    )

    @Throws(IllegalArgumentException::class)
    fun decode(text: String): Bundle {
        val o = try {
            Json.parseObject(text)
        } catch (e: Exception) {
            throw IllegalArgumentException("not a PowerFast encrypted export")
        }
        if (o["format"] != "powerfast-secret-bundle") throw IllegalArgumentException("not a PowerFast encrypted export")
        val export = o["export"] as? String ?: throw IllegalArgumentException("export part missing")
        val proxies = (o["proxies"] as? List<*>).orEmpty().mapNotNull { p ->
            val m = p as? Map<*, *> ?: return@mapNotNull null
            val n = m["name"] as? String ?: return@mapNotNull null
            val s = m["spec"] as? String ?: return@mapNotNull null
            n to s
        }
        val secrets = (o["taskSecrets"] as? List<*>).orEmpty().mapNotNull { p ->
            val m = p as? Map<*, *> ?: return@mapNotNull null
            val url = m["url"] as? String ?: return@mapNotNull null
            val h = (m["headers"] as? Map<*, *>).orEmpty().entries
                .mapNotNull { (k, v) -> if (k is String && v is String) k to v else null }.toMap()
            if (h.isEmpty()) null else url to h
        }
        val extra = (o["extraSettings"] as? Map<*, *>).orEmpty().entries.mapNotNull { (k, v) -> if (k is String) k to v else null }.toMap()
        return Bundle(export, o["proxy"] as? String, proxies, secrets, extra)
    }
}
