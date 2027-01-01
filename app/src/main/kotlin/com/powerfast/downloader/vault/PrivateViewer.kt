package com.powerfast.downloader.vault

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.powerfast.downloader.R
import com.powerfast.downloads.vault.PrivateFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal object PrivateViewer {
    /** Pictures, videos and sound are shown inside the app; everything else needs another app. */
    fun shows(f: PrivateFile): Boolean = f.mime.startsWith("image/") && f.mime != "image/svg+xml" || f.mime.startsWith("video/") || f.mime.startsWith("audio/")

    /** The smallest power of two that brings the longer side to [max] or less. */
    fun sample(width: Int, height: Int, max: Int): Int {
        var s = 1
        while (maxOf(width, height) / s > max) s *= 2
        return s
    }
}

private const val MAX_SIDE = 2560

private fun decode(file: File): Bitmap? = runCatching {
    if (Build.VERSION.SDK_INT >= 28) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { d, info, _ -> d.setTargetSampleSize(PrivateViewer.sample(info.size.width, info.size.height, MAX_SIDE)) }
    } else {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, o)
        BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = PrivateViewer.sample(o.outWidth, o.outHeight, MAX_SIDE) })
    }
}.getOrNull()

/** Full-screen viewer for one private file. [onElsewhere]: the phone cannot show it here, so the user may try another app. */
@Composable
internal fun PrivateViewer(item: PrivateFile, file: File, onClose: () -> Unit, onElsewhere: () -> Unit) {
    var failed by remember(item.id) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close), tint = Color.White) }
            Text(item.name, Modifier.weight(1f).padding(end = 16.dp), color = Color.White, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
        }
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds(), contentAlignment = Alignment.Center) {
            when {
                failed -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.private_cannot_show), color = Color.White)
                    TextButton(onClick = onElsewhere) { Text(stringResource(R.string.private_open_elsewhere)) }
                }
                item.mime.startsWith("image/") -> Picture(file) { failed = true }
                else -> AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { c ->
                        VideoView(c).apply {
                            setMediaController(MediaController(c).also { it.setAnchorView(this) })
                            setOnErrorListener { _, _, _ -> failed = true; true }
                            setOnPreparedListener { start() }
                            setVideoPath(file.path)
                        }
                    },
                    onRelease = { it.stopPlayback() },
                )
            }
        }
    }
}

@Composable
private fun Picture(file: File, onFailed: () -> Unit) {
    var bitmap by remember(file) { mutableStateOf<Bitmap?>(null) }
    var scale by remember(file) { mutableFloatStateOf(1f) }
    var offset by remember(file) { mutableStateOf(Offset.Zero) }
    LaunchedEffect(file) {
        bitmap = withContext(Dispatchers.IO) { decode(file) }
        if (bitmap == null) onFailed()
    }
    val b = bitmap
    if (b == null) {
        CircularProgressIndicator()
        return
    }
    Image(
        bitmap = remember(b) { b.asImageBitmap() },
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(file) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 8f)
                    val x = size.width * (scale - 1) / 2
                    val y = size.height * (scale - 1) / 2
                    offset = Offset((offset.x + pan.x).coerceIn(-x, x), (offset.y + pan.y).coerceIn(-y, y))
                }
            }
            .graphicsLayer {
                scaleX = scale; scaleY = scale
                translationX = offset.x; translationY = offset.y
            },
    )
}
