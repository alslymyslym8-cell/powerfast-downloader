package com.powerfast.downloader.ideas

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.powerfast.downloader.nearby.CodeCamera
import com.powerfast.downloader.nearby.KeepScreenOn
import com.powerfast.downloader.nearby.isWide
import kotlinx.coroutines.launch

/** Idea 17: reads picture after picture on the camera's own thread. An address counts when two pictures in a row show it. */
@Composable
internal fun PaperCamera(onFound: (List<String>) -> Unit, onFail: (String) -> Unit) {
    KeepScreenOn()
    val scope = rememberCoroutineScope()
    AndroidView(
        factory = { c ->
            var reader: PaperLink.Reader? = null
            var last: String? = null
            var over = false
            CodeCamera(
                c, onText = {},
                onPicture = { y, stride, w, h, turn ->
                    if (!over) try {
                        val r = reader ?: PaperLink.Reader().also { reader = it }
                        val l = r.read(PaperLink.upright(y, stride, w, h, turn))
                        val first = l.firstOrNull()
                        if (first != null && first == last) { over = true; r.close(); reader = null; scope.launch { onFound(l) } }
                        last = first
                    } catch (e: Exception) { over = true; scope.launch { onFail(e.message ?: "camera") } } catch (e: LinkageError) { over = true; scope.launch { onFail("text reader") } }
                },
                onEnd = { over = true; reader?.close(); reader = null },
                onFail = { e -> scope.launch { onFail(e) } },
            )
        },
        onRelease = { it.close() },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth().aspectRatio(if (isWide()) 16f / 9 else 9f / 16),
    )
}
