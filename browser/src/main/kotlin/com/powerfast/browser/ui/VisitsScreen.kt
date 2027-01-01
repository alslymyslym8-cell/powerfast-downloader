package com.powerfast.browser.ui

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.powerfast.browser.R
import com.powerfast.browser.logic.Urls
import com.powerfast.core.unique.SavedParts
import com.powerfast.core.unique.VisitArchive
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** R22: search in the pages that were kept while browsing. */
@Composable
internal fun VisitsScreen(c: BrowserController) {
    var open by remember { mutableStateOf<VisitArchive.Visit?>(null) }
    var query by remember { mutableStateOf("") }
    var version by remember { mutableIntStateOf(0) }
    var hits by remember { mutableStateOf<List<VisitArchive.Hit>?>(null) }
    var confirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val df = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
    LaunchedEffect(query, version) {
        delay(300)
        hits = withContext(Dispatchers.IO) { if (query.isBlank()) c.visits.list().take(300).map { VisitArchive.Hit(it, "") } else c.visits.search(query) }
    }
    fun change(f: (VisitArchive) -> Unit) { scope.launch { withContext(Dispatchers.IO) { f(c.visits) }; version++ } }

    open?.let { v -> VisitPage(c, v) { open = null }; return }
    ScreenFrame(c, stringResource(R.string.uq_visits), actions = { TextButton(onClick = { confirm = true }, enabled = !hits.isNullOrEmpty()) { Text(stringResource(R.string.uq_visits_clear)) } }) {
        OutlinedTextField(query, { query = it }, label = { Text(stringResource(R.string.uq_visits_search)) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(16.dp))
        if (hits?.isEmpty() == true) Text(stringResource(R.string.empty_list), Modifier.padding(24.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(hits.orEmpty(), key = { it.visit.id }) { h ->
                val v = h.visit
                Column(Modifier.fillMaxWidth().clickable { open = v }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(v.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text((Urls.host(v.url) ?: "") + " · " + df.format(Date(v.at)), style = MaterialTheme.typography.bodySmall)
                    if (h.around.isNotEmpty()) Text(h.around, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Row {
                        TextButton(onClick = { change { it.keep(v.id, !v.keep) } }) { Text(stringResource(if (v.keep) R.string.uq_visits_unkeep else R.string.uq_visits_keep)) }
                        TextButton(onClick = { change { it.remove(v.id) } }) { Text(stringResource(R.string.delete)) }
                    }
                }
            }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text(stringResource(R.string.uq_visits_clear)) }, text = { Text(stringResource(R.string.uq_visits_clear_body)) },
        confirmButton = { TextButton(onClick = { confirm = false; change { it.clear() } }) { Text(stringResource(R.string.delete)) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

/** A kept page: no network and no scripts, only what was saved. */
@Composable
private fun VisitPage(c: BrowserController, v: VisitArchive.Visit, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var failed by remember(v.id) { mutableStateOf(false) }
    val parts by produceState<SavedParts?>(null, v.id) {
        value = withContext(Dispatchers.IO) { try { SavedParts(c.visits.page(v.id)) } catch (e: Exception) { null } catch (e: OutOfMemoryError) { null } }
        failed = value == null
    }
    ScreenFrame(c, v.title, onBack = onBack, actions = { TextButton(onClick = { c.screen = Screen.BROWSER; c.load(v.url) }) { Text(stringResource(R.string.uq_visits_live)) } }) {
        val p = parts
        if (failed) Text(stringResource(R.string.uq_page_failed), Modifier.padding(24.dp)) else if (p == null) CircularProgressIndicator(Modifier.padding(24.dp)) else AndroidView(
            factory = { x ->
                WebView(x).apply {
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                            val f = p.get(request.url.toString()) ?: return WebResourceResponse("text/plain", "utf-8", 404, "Not saved", emptyMap(), ByteArray(0).inputStream())
                            return WebResourceResponse(f.mime, if (f.mime.startsWith("text/")) "utf-8" else null, f.data.inputStream())
                        }
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = request.isForMainFrame
                    }
                    settings.javaScriptEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    loadUrl(p.start)
                }
            },
            modifier = Modifier.fillMaxSize(), onRelease = { it.destroy() },
        )
    }
}
