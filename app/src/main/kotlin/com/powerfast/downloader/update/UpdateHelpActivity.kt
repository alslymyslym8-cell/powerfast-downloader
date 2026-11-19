package com.powerfast.downloader.update

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.powerfast.downloader.R

class UpdateHelpActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        title = getString(R.string.pf_install_guide)
        val page = WebView(this)
        setContentView(page)
        page.settings.apply {
            javaScriptEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            blockNetworkLoads = true
        }
        val origin = "https://appassets.androidplatform.net/update/install.html"
        page.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url
                if (url.toString().substringBefore('#') == origin) return false
                if (url.scheme == "https" && request.hasGesture() && request.isForMainFrame) {
                    try { startActivity(Intent(Intent.ACTION_VIEW, url)) }
                    catch (_: android.content.ActivityNotFoundException) {
                        android.widget.Toast.makeText(this@UpdateHelpActivity, url.toString(), android.widget.Toast.LENGTH_LONG).show()
                    }
                }
                return true
            }
        }
        val html = assets.open("update/install.html").bufferedReader().use { it.readText() }
        page.loadDataWithBaseURL(origin, html, "text/html", "UTF-8", null)
    }
}
