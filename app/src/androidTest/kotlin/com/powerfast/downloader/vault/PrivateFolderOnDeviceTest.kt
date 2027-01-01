package com.powerfast.downloader.vault

import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.downloader.r1ac.R1acNav
import com.powerfast.downloads.vault.PrivateFolder
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/** The real app on an emulator: the choice, the password, and where the files of a private download are. */
@RunWith(AndroidJUnit4::class)
class PrivateFolderOnDeviceTest {
    // The default dispatcher of the rule goes on wherever a coroutine ended: after the password was hashed in the
    // background it recomposed there while the UI thread did the same, and Compose broke (API 26 and 35). This one waits for the UI thread.
    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @get:Rule val ui = createEmptyComposeRule(kotlinx.coroutines.test.StandardTestDispatcher())
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val app = inst.targetContext.applicationContext
    private val folder get() = PrivateFolder.get(app)
    private val server = PictureServer()

    @Before fun setUp() {
        // Android 8 and 9 give shared storage only to an app with both storage permissions (the system dialog grants both).
        val permissions = when {
            Build.VERSION.SDK_INT >= 33 -> listOf("android.permission.POST_NOTIFICATIONS")
            Build.VERSION.SDK_INT <= 28 -> listOf("android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE")
            else -> emptyList()
        }
        for (p in permissions) {
            // UiAutomation.grantRuntimePermission needs Android 9. Reading to the end waits for the command.
            ParcelFileDescriptor.AutoCloseInputStream(inst.uiAutomation.executeShellCommand("pm grant ${app.packageName} $p")).use { it.readBytes() }
        }
        inst.runOnMainSync { R1acNav.firstLaunchPending = false }
        runBlocking { folder.eraseEverything() }
    }

    @After fun tearDown() {
        server.close()
        runBlocking { folder.eraseEverything() }
    }

    private fun text(id: Int, vararg a: Any) = app.getString(id, *a)
    private fun waitFor(text: String, ms: Long = 20_000) = ui.waitUntil("\"$text\" shows", ms) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    /** File names are read out whole, so they are a description, not a text. */
    private fun waitForFile(name: String) = ui.waitUntil("the file $name shows", 20_000) { ui.onAllNodesWithContentDescription(name).fetchSemanticsNodes().isNotEmpty() }
    /** Right after typing, the keyboard slides in and moves the button, so a touch at its old place can miss it. */
    private fun press(label: Int) = ui.onNodeWithText(text(label)).assertIsEnabled().performSemanticsAction(SemanticsActions.OnClick)
    private fun type(label: Int, value: String) = ui.onNode(hasText(text(label)) and hasSetTextAction()).performTextInput(value)

    /** Names with [part] that other apps can see: the media index, and the shared and app folders on shared storage. */
    private fun visible(part: String): List<String> {
        val indexed = app.contentResolver.query(MediaStore.Files.getContentUri("external"), arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?", arrayOf("%$part%"), null)!!
            .use { c -> generateSequence { if (c.moveToNext()) c.getString(0) else null }.toList() }
        @Suppress("DEPRECATION")
        val dirs = listOfNotNull(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), app.getExternalFilesDir(null))
        return indexed + dirs.flatMap { d -> d.walkTopDown().filter { it.isFile && (part in it.name || it.readBytes().contentEquals(server.picture)) }.map { it.path }.toList() }
    }

    @Test fun aPrivateDownloadShowsOnlyInTheAppAfterThePassword() {
        val share = Intent(Intent.ACTION_SEND).setClass(app, MainActivity::class.java).setType("text/plain").putExtra(Intent.EXTRA_TEXT, server.url("holiday-private.png"))
        ActivityScenario.launch<MainActivity>(share).use { activity ->
            // The sheet asks; the first private download asks for a new password.
            waitFor(text(R.string.private_where))
            ui.onNodeWithText(text(R.string.private_title)).performScrollTo().performClick()
            waitFor(text(R.string.private_create))
            type(R.string.private_password, "1234")
            type(R.string.private_password_again, "1234")
            press(R.string.action_save)
            ui.waitUntil("the password is saved", 20_000) { folder.hasPassword }
            ui.waitUntil("the password dialog closes", 20_000) { ui.onAllNodesWithText(text(R.string.private_create)).fetchSemanticsNodes().isEmpty() }
            ui.onNodeWithText(text(R.string.add_confirm)).performScrollTo().performClick()

            runBlocking { withTimeout(60_000) { while (File(app.filesDir, "private/files").listFiles().orEmpty().none { it.name.endsWith(".bin") }) kotlinx.coroutines.delay(100) } }
            runBlocking { withTimeout(10_000) { AppGraph.api.privateDownloads.first { it.isEmpty() } } }
            assertEquals(emptyList<Any>(), runBlocking { AppGraph.api.downloads.first() }.filter { "private" in it.fileName })
            assertEquals(emptyList<String>(), visible("holiday-private"))
            assertTrue("nothing is listed while locked", folder.items.value.isEmpty())

            // Wrong password, then the right one.
            ui.waitUntil(20_000) { ui.onAllNodesWithText(text(R.string.private_where)).fetchSemanticsNodes().isEmpty() }
            ui.onNodeWithContentDescription(text(R.string.private_title)).performClick()
            waitFor(text(R.string.private_unlock))
            type(R.string.private_password, "9999")
            press(R.string.private_unlock)
            waitFor(text(R.string.private_wrong))
            assertFalse(folder.unlocked.value)
            type(R.string.private_password, "1234")
            press(R.string.private_unlock)
            waitForFile("holiday-private.png")
            assertEquals(server.picture.size.toLong(), folder.items.value.single().size)

            // The app's own viewer shows the picture.
            ui.onNodeWithContentDescription("holiday-private.png").performClick()
            ui.onNodeWithContentDescription(text(R.string.action_close)).assertIsDisplayed()
            Thread.sleep(1_500)
            ui.onAllNodesWithText(text(R.string.private_cannot_show)).fetchSemanticsNodes().let { assertTrue("the picture is shown", it.isEmpty()) }
            ui.onNodeWithContentDescription(text(R.string.action_close)).performClick()

            // Leaving the app locks it.
            activity.moveToState(Lifecycle.State.CREATED)
            assertFalse(folder.unlocked.value)
            activity.moveToState(Lifecycle.State.RESUMED)
            waitFor(text(R.string.private_unlock))
            assertTrue(ui.onAllNodesWithContentDescription("holiday-private.png").fetchSemanticsNodes().isEmpty())
        }
    }

    @Test fun filesMoveInAndOut() {
        ActivityScenario.launch(MainActivity::class.java).use {
            runBlocking {
                folder.createPassword("1234")
                folder.unlock("1234")
                val id = AppGraph.api.add(AddRequest(server.url("moving.png")))
                val end = withTimeout(60_000) { AppGraph.api.downloads.first { l -> l.any { it.id == id && it.state in setOf(DownloadState.COMPLETED, DownloadState.FAILED) } } }.first { it.id == id }
                assertEquals("${end.failure} ${end.failureDetail}", DownloadState.COMPLETED, end.state)
                assertTrue("a public download is visible", visible("moving").isNotEmpty())

                folder.moveIn(id)
                assertEquals(emptyList<String>(), visible("moving"))
                assertTrue(AppGraph.api.downloads.first().none { it.id == id })
                val item = folder.items.value.single()
                assertEquals("moving.png", item.name)
                assertTrue(folder.fileOf(item).readBytes().contentEquals(server.picture))

                folder.moveOut(item)
                assertTrue(folder.items.value.isEmpty())
                assertTrue("moved out, it is visible again", visible("moving").isNotEmpty())
            }
        }
    }
}

/** One picture over http on the phone itself, with ranges. */
private class PictureServer : AutoCloseable {
    val picture: ByteArray = ByteArrayOutputStream().also { out ->
        val r = java.util.Random() // another picture for each test
        Bitmap.createBitmap(IntArray(200 * 150) { r.nextInt() or (0xFF shl 24) }, 200, 150, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, out)
    }.toByteArray()
    private val socket = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))

    fun url(name: String) = "http://127.0.0.1:${socket.localPort}/$name"

    init {
        thread(isDaemon = true) { while (true) { val s = try { socket.accept() } catch (e: Exception) { break }; thread(isDaemon = true) { runCatching { s.use(::answer) } } } }
    }

    private fun answer(s: Socket) {
        val lines = generateSequence { s.inputStream.readLineAscii() }.takeWhile { it.isNotEmpty() }.toList()
        val range = lines.firstOrNull { it.startsWith("range: bytes=", ignoreCase = true) }?.substringAfter('=')?.split('-')
        val from = range?.get(0)?.toIntOrNull() ?: 0
        val to = range?.getOrNull(1)?.toIntOrNull()?.coerceAtMost(picture.size - 1) ?: (picture.size - 1)
        val head = StringBuilder(if (range != null) "HTTP/1.1 206 Partial Content\r\nContent-Range: bytes $from-$to/${picture.size}\r\n" else "HTTP/1.1 200 OK\r\n")
            .append("Content-Type: image/png\r\nAccept-Ranges: bytes\r\nETag: \"p1\"\r\nConnection: close\r\nContent-Length: ${to - from + 1}\r\n\r\n")
        s.outputStream.write(head.toString().toByteArray())
        if (!lines.first().startsWith("HEAD")) s.outputStream.write(picture, from, to - from + 1)
        s.outputStream.flush()
    }

    private fun java.io.InputStream.readLineAscii(): String? {
        val b = StringBuilder()
        while (true) {
            val c = read()
            if (c < 0) return null
            if (c == '\n'.code) return b.toString().trimEnd('\r')
            b.append(c.toChar())
        }
    }

    override fun close() = socket.close()
}
