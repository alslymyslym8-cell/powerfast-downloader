package com.powerfast.plugins

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object Fixtures {
    fun keyPair(): KeyPair = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

    fun manifest(
        id: String = "org.example.media", version: String = "1.0.0", kind: String = "declarative-extractor",
        caps: List<String> = listOf("extract", "network"), hosts: List<String> = listOf("https://*.example.org/*"),
        extra: String = "", entry: String? = "extractor.json",
    ): String = """{"id":"$id","name":{"en":"Example","ar":"مثال"},"version":"$version","apiVersion":1,"kind":"$kind",
        "capabilities":[${caps.joinToString(",") { "\"$it\"" }}],"hostPermissions":[${hosts.joinToString(",") { "\"$it\"" }}]
        ${entry?.let { ",\"entry\":\"$it\"" } ?: ""} $extra}"""

    fun zip(files: Map<String, ByteArray>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z -> files.forEach { (n, b) -> z.putNextEntry(ZipEntry(n)); z.write(b); z.closeEntry() } }
        return out.toByteArray()
    }

    fun sign(bytes: ByteArray, keys: KeyPair): ByteArray = Signature.getInstance("SHA256withECDSA").run { initSign(keys.private); update(bytes); sign() }

    /** A signed package as ZIP bytes. */
    fun signedZip(manifestJson: String, keys: KeyPair?, keyId: String = "pub1", files: Map<String, ByteArray> = mapOf("extractor.json" to "{}".toByteArray())): ByteArray {
        val all = LinkedHashMap<String, ByteArray>()
        all["manifest.json"] = manifestJson.toByteArray()
        all.putAll(files)
        if (keys != null) {
            val sig = PackageSignature(keyId, sign(PluginPackage(all, null).digest(), keys))
            return zip(all + ("SIGNATURE" to sig.encode().toByteArray()))
        }
        return zip(all)
    }

    fun pkg(manifestJson: String, keys: KeyPair?, keyId: String = "pub1", files: Map<String, ByteArray> = mapOf("extractor.json" to "{}".toByteArray())): PluginPackage =
        PluginPackage.read(ByteArrayInputStream(signedZip(manifestJson, keys, keyId, files)))
}

/** Scripted HTTP for tests: records requests, answers from a queue or a function. */
class FakeHttp(private val handler: (HttpRequest) -> HttpResponse) : HttpFetcher {
    val requests = ArrayList<HttpRequest>()
    override fun fetch(request: HttpRequest): HttpResponse { requests += request; return handler(request) }

    companion object {
        fun text(status: Int, body: String, headers: Map<String, List<String>> = emptyMap()) = HttpResponse(status, headers, body.toByteArray())
    }
}
