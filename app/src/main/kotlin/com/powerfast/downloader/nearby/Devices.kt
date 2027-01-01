package com.powerfast.downloader.nearby

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.ImageReader
import android.media.MediaRecorder
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
import android.view.TextureView
import com.powerfast.core.unique.Qr
import com.powerfast.core.unique.SoundCode
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/** Loudspeaker and microphone for [SoundCode] (X13). */
object Sound {
    /** Plays [data] once. Ends when the sound has ended or the caller is cancelled. */
    suspend fun play(data: ByteArray) = withContext(Dispatchers.Default) {
        val s = SoundCode.encode(data)
        val t = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setSampleRate(SoundCode.RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(s.size * 2)
            .build()
        try {
            t.write(s, 0, s.size)
            t.play()
            delay(s.size * 1000L / SoundCode.RATE + 200)
        } finally {
            t.release()
        }
    }

    /** Listens until a message arrives or the caller is cancelled. The sound is not stored. */
    @SuppressLint("MissingPermission")
    suspend fun listen(): ByteArray = withContext(Dispatchers.Default) {
        val min = AudioRecord.getMinBufferSize(SoundCode.RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        // VOICE_RECOGNITION: the source without noise suppression, which would remove steady tones.
        val r = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, SoundCode.RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(min, SoundCode.RATE))
        if (r.state != AudioRecord.STATE_INITIALIZED) { r.release(); throw IOException("the microphone is not available") }
        var got: ByteArray? = null
        val l = SoundCode.Listener { got = it }
        val b = ShortArray(4096)
        try {
            r.startRecording()
            while (isActive) {
                val n = r.read(b, 0, b.size)
                if (n < 0) throw IOException("microphone error $n")
                l.feed(b, n)
                got?.let { return@withContext it }
            }
            throw kotlinx.coroutines.CancellationException()
        } finally {
            r.release()
        }
    }
}

/** Camera preview that reads QR codes. [onText] is called on a camera thread for every picture with a code. */
@SuppressLint("MissingPermission", "ViewConstructor")
class CodeCamera(
    context: Context,
    private val onText: (String) -> Unit,
    /** When set, gets the grey picture instead of the codes in it: bytes, line length, width, height, turn to upright. */
    private val onPicture: ((ByteArray, Int, Int, Int, Int) -> Unit)? = null,
    /** Runs on the camera thread after the last picture. */
    private val onEnd: () -> Unit = {},
    private val onFail: (String) -> Unit,
) : TextureView(context), TextureView.SurfaceTextureListener {
    private val thread = HandlerThread("pf-camera").apply { start() }
    private val handler = Handler(thread.looper)
    private var device: CameraDevice? = null
    private var reader: ImageReader? = null
    @Volatile private var closed = false

    init { surfaceTextureListener = this }

    override fun onSurfaceTextureAvailable(t: SurfaceTexture, w: Int, h: Int) { turn(w, h); open(t) }
    override fun onSurfaceTextureSizeChanged(t: SurfaceTexture, w: Int, h: Int) = turn(w, h)
    override fun onSurfaceTextureUpdated(t: SurfaceTexture) = Unit
    override fun onSurfaceTextureDestroyed(t: SurfaceTexture): Boolean { close(); return true }

    /** The camera turns its picture for an upright phone; other positions of the screen are turned here. */
    private fun turn(w: Int, h: Int) {
        val r = when (display?.rotation) { Surface.ROTATION_90 -> -90f; Surface.ROTATION_180 -> 180f; Surface.ROTATION_270 -> 90f; else -> 0f }
        val m = Matrix()
        val cx = w / 2f; val cy = h / 2f
        if (r == 90f || r == -90f) {
            val view = RectF(0f, 0f, w.toFloat(), h.toFloat())
            val pic = RectF(0f, 0f, h.toFloat(), w.toFloat()).apply { offset(cx - centerX(), cy - centerY()) }
            m.setRectToRect(view, pic, Matrix.ScaleToFit.FILL)
        }
        m.postRotate(r, cx, cy)
        setTransform(m)
    }

    private fun screenDegrees() = when (display?.rotation) { Surface.ROTATION_90 -> 90; Surface.ROTATION_180 -> 180; Surface.ROTATION_270 -> 270; else -> 0 }
    @Volatile private var turned = 90

    private fun open(texture: SurfaceTexture) {
        try {
            val cm = context.getSystemService(CameraManager::class.java)
            val id = cm.cameraIdList.firstOrNull { cm.getCameraCharacteristics(it)[CameraCharacteristics.LENS_FACING] == CameraCharacteristics.LENS_FACING_BACK } ?: cm.cameraIdList.firstOrNull() ?: return onFail("camera")
            turned = cm.getCameraCharacteristics(id)[CameraCharacteristics.SENSOR_ORIENTATION] ?: 90
            val sizes = cm.getCameraCharacteristics(id)[CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP]?.getOutputSizes(ImageFormat.YUV_420_888).orEmpty()
            // 16:9 and about 720 lines: fine enough for one code, small enough to read many pictures a second.
            val size = sizes.filter { it.width * 9 == it.height * 16 && it.height >= 720 }.minByOrNull { it.width } ?: sizes.filter { it.height >= 480 }.minByOrNull { it.width } ?: return onFail("camera")
            texture.setDefaultBufferSize(size.width, size.height)
            val r = ImageReader.newInstance(size.width, size.height, ImageFormat.YUV_420_888, 2)
            reader = r
            r.setOnImageAvailableListener({ src ->
                val image = try { src.acquireLatestImage() } catch (e: IllegalStateException) { null } ?: return@setOnImageAvailableListener
                val text = image.use {
                    val p = it.planes[0]
                    // The last line may be shorter than the others.
                    val y = ByteArray(p.rowStride * it.height)
                    p.buffer.get(y, 0, minOf(y.size, p.buffer.remaining()))
                    if (onPicture != null) { onPicture.invoke(y, p.rowStride, it.width, it.height, (turned - screenDegrees() + 360) % 360); null }
                    else Qr.readLuma(y, p.rowStride, it.width, it.height)
                }
                if (text != null && !closed) onText(text)
            }, handler)
            cm.openCamera(id, object : CameraDevice.StateCallback() {
                override fun onOpened(d: CameraDevice) {
                    if (closed) return d.close()
                    device = d
                    try { start(d, Surface(texture), r.surface) } catch (e: Exception) { onFail(e.message ?: "camera") }
                }
                override fun onDisconnected(d: CameraDevice) { d.close(); if (!closed) onFail("camera") }
                override fun onError(d: CameraDevice, error: Int) { d.close(); onFail("camera $error") }
            }, handler)
        } catch (e: Exception) {
            onFail(e.message ?: "camera")
        }
    }

    private fun start(d: CameraDevice, preview: Surface, codes: Surface) {
        @Suppress("DEPRECATION")
        d.createCaptureSession(listOf(preview, codes), object : CameraCaptureSession.StateCallback() {
            override fun onConfigured(s: CameraCaptureSession) {
                if (closed) return
                try {
                    s.setRepeatingRequest(d.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                        addTarget(preview); addTarget(codes)
                        set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                    }.build(), null, handler)
                } catch (e: Exception) {
                    if (!closed) onFail(e.message ?: "camera")
                }
            }
            override fun onConfigureFailed(s: CameraCaptureSession) = onFail("camera")
        }, handler)
    }

    fun close() {
        if (closed) return
        closed = true
        runCatching { device?.close() }
        handler.post { runCatching { reader?.close() }; runCatching(onEnd); thread.quitSafely() }
    }
}
