package com.powerfast.extractors

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse

class FakeHttp(private val pages: Map<String, HttpResponse>) : HttpFetcher {
    val requests = ArrayList<HttpRequest>()
    override fun fetch(request: HttpRequest): HttpResponse {
        requests += request
        return pages[request.url] ?: HttpResponse(404, emptyMap(), ByteArray(0))
    }

    companion object {
        fun html(body: String, status: Int = 200) = HttpResponse(status, mapOf("Content-Type" to listOf("text/html; charset=utf-8")), body.toByteArray())
        fun json(body: String, status: Int = 200) = HttpResponse(status, mapOf("Content-Type" to listOf("application/json")), body.toByteArray())
        fun xml(body: String, type: String = "application/rss+xml") = HttpResponse(200, mapOf("Content-Type" to listOf(type)), body.toByteArray())
    }
}
