package com.powerfast.plugins.rules

import com.powerfast.discovery.util.Json
import com.powerfast.discovery.util.Redactor
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.UrlSafety
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** A webhook the user configured (B-0666). The signing secret comes from the app's encrypted store. */
class WebhookTarget(val url: String, val secret: ByteArray? = null, val allowLocalNetwork: Boolean = false, val includeFullUrl: Boolean = false) {
    override fun toString(): String = "WebhookTarget(${Redactor.url(url)})"
}

sealed class Delivery {
    data class Delivered(val status: Int, val attempts: Int) : Delivery()
    data class Failed(val reason: String, val attempts: Int, val retryable: Boolean) : Delivery()
}

object Webhooks {
    const val SIGNATURE_HEADER = "X-PowerFast-Signature"
    val BACKOFF_SECONDS = listOf(0L, 2L, 10L, 60L)

    /** JSON body. The source URL is redacted unless the user chose to include it; headers and cookies are never sent. */
    fun payload(event: Event, target: WebhookTarget, timestampSeconds: Long): String {
        val fields = event.fields.filterKeys { !Redactor.isSensitiveParam(it) }.mapValues { (k, v) ->
            if (k == "url" && !target.includeFullUrl) Redactor.url(v) else if (k == "url") v else Redactor.freeText(v)
        }
        return Json.write(mapOf("event" to event.type.wire, "timestamp" to timestampSeconds, "data" to fields), indent = false)
    }

    fun sign(secret: ByteArray, timestampSeconds: Long, body: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret, "HmacSHA256"))
        return "t=$timestampSeconds,sha256=" + mac.doFinal("$timestampSeconds.$body".toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    fun request(event: Event, target: WebhookTarget, timestampSeconds: Long): HttpRequest {
        val v = UrlSafety.check(target.url, allowHttp = target.allowLocalNetwork, allowLocal = target.allowLocalNetwork)
        if (v is UrlSafety.Verdict.Refused) throw RuleException("webhook address refused: ${v.reason}")
        val body = payload(event, target, timestampSeconds)
        val headers = LinkedHashMap<String, String>()
        headers["User-Agent"] = "PowerFast-Webhook/1"
        target.secret?.let { headers[SIGNATURE_HEADER] = sign(it, timestampSeconds, body) }
        return HttpRequest.postJson(target.url, body, headers)
    }

    /** Delivers with retries on network errors, 429 and 5xx. [sleep] receives seconds; redirects are not followed by design. */
    fun deliver(event: Event, target: WebhookTarget, http: HttpFetcher, timestampSeconds: Long, sleep: (Long) -> Unit = {}): Delivery {
        val req = try { request(event, target, timestampSeconds) } catch (e: RuleException) { return Delivery.Failed(e.message ?: "refused", 0, false) }
        var last = "no attempt"
        BACKOFF_SECONDS.forEachIndexed { i, wait ->
            if (wait > 0) sleep(wait)
            try {
                val r = http.fetch(req)
                if (r.isSuccess) return Delivery.Delivered(r.status, i + 1)
                last = "HTTP ${r.status}"
                if (r.status != 429 && r.status < 500) return Delivery.Failed(last, i + 1, false)
            } catch (e: java.io.IOException) {
                last = "network error"
            }
        }
        return Delivery.Failed(last, BACKOFF_SECONDS.size, true)
    }
}
