package com.powerfast.cloud

import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Base64

class UploadsTest {
    private val data = ByteArray(2500) { (it * 7).toByte() }

    /** A tiny in-memory tus server. */
    private class TusServer(var failNextPatch: Int = 0) {
        val stored = ByteArrayOutputStream(); var length = -1L; var gone = false; val metadata = ArrayList<String>(); var deleted = false
        fun handle(r: HttpRequest): HttpResponse = when (r.method) {
            "OPTIONS" -> HttpResponse(204, mapOf("Tus-Version" to listOf("1.0.0,0.2.2"), "Tus-Extension" to listOf("creation,expiration,checksum,termination,concatenation"), "Tus-Max-Size" to listOf("1000000"), "Tus-Checksum-Algorithm" to listOf("sha1,sha256")))
            "POST" -> { length = r.headers["Upload-Length"]?.toLong() ?: -1; r.headers["Upload-Metadata"]?.let { metadata += it }; r.headers["Upload-Concat"]?.let { metadata += "concat:$it" }
                if (length > 1_000_000) HttpResponse(413) else HttpResponse(201, mapOf("Location" to listOf("/files/u1"))) }
            "HEAD" -> if (gone) HttpResponse(404) else HttpResponse(200, mapOf("Upload-Offset" to listOf(stored.size().toString()), "Upload-Length" to listOf(length.toString())))
            "PATCH" -> {
                val off = r.headers.getValue("Upload-Offset").toLong()
                val sum = r.headers["Upload-Checksum"]
                when {
                    r.headers["Tus-Resumable"] != "1.0.0" -> HttpResponse(412)
                    off != stored.size().toLong() -> HttpResponse(409)
                    failNextPatch > 0 -> { failNextPatch--; stored.write(r.body!!, 0, r.body!!.size / 2); HttpResponse(460) }
                    sum != null && sum != "sha256 " + Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(r.body!!)) -> HttpResponse(460)
                    else -> { stored.write(r.body!!); HttpResponse(204, mapOf("Upload-Offset" to listOf(stored.size().toString()), "Upload-Expires" to listOf("Wed, 25 Nov 2026 12:00:00 GMT"))) }
                }
            }
            "DELETE" -> { deleted = true; HttpResponse(204) }
            else -> HttpResponse(405)
        }
    }

    @Test
    fun tusCreateUploadAndResumeAfterPartialChunk() {
        val server = TusServer(failNextPatch = 1)
        val http = Script { server.handle(it) }
        val tus = TusClient(http, chunkSize = 1000)
        val info = tus.options("https://up.example.org/files")
        assertTrue("checksum" in info.extensions); assertEquals(1_000_000L, info.maxSize)
        val url = tus.create("https://up.example.org/files", data.size.toLong(), mapOf("filename" to "ملف.bin"))
        assertEquals("https://up.example.org/files/u1", url)
        assertEquals("filename " + Base64.getEncoder().encodeToString("ملف.bin".toByteArray()), server.metadata[0])
        val seen = ArrayList<Long>()
        val p = tus.upload(url, ArraySource(data), "sha256") { seen += it.offset }
        assertTrue(p.done)
        assertArrayEquals(data, server.stored.toByteArray())
        assertEquals(2500L, seen.last())
        assertEquals(1795608000L, tus.expires(HttpResponse(204, mapOf("Upload-Expires" to listOf("Wed, 25 Nov 2026 12:00:00 GMT")))))
    }

    @Test
    fun tusContinuesFromServerOffsetAndReportsGoneUploads() {
        val server = TusServer(); server.length = data.size.toLong(); server.stored.write(data, 0, 1700)
        val http = Script { server.handle(it) }
        val tus = TusClient(http, chunkSize = 1000)
        tus.upload("https://up.example.org/files/u1", ArraySource(data))
        assertArrayEquals(data, server.stored.toByteArray())
        assertEquals(listOf("1700", "2500").size, http.requests.count { it.method == "PATCH" } + 1)
        server.gone = true
        assertEquals("tus-gone", assertThrows(SourceException::class.java) { tus.upload("https://up.example.org/files/u1", ArraySource(data)) }.code)
        tus.terminate("https://up.example.org/files/u1"); assertTrue(server.deleted)
        assertEquals("too-large", assertThrows(SourceException::class.java) { tus.create("https://up.example.org/files", 2_000_000) }.code)
        tus.create("https://up.example.org/files", 0, concatOf = listOf("/files/a", "/files/b"))
        assertEquals("concat:final;/files/a /files/b", server.metadata.last())
    }

    @Test
    fun googleResumableSessionResumesFromCommittedRange() {
        val stored = ByteArrayOutputStream(); stored.write(data, 0, 512)
        val http = Script { r ->
            val range = r.headers["Content-Range"] ?: ""
            when {
                r.method == "POST" -> HttpResponse(200, mapOf("Location" to listOf("https://up.example.org/session/1")))
                range.startsWith("bytes */") -> HttpResponse(308, mapOf("Range" to listOf("bytes=0-${stored.size() - 1}")))
                else -> {
                    val start = range.removePrefix("bytes ").substringBefore('-').toInt()
                    if (start != stored.size()) HttpResponse(400) else { stored.write(r.body!!); if (stored.size() == data.size) HttpResponse(200, emptyMap(), "{}".toByteArray()) else HttpResponse(308, mapOf("Range" to listOf("bytes=0-${stored.size() - 1}"))) }
                }
            }
        }
        val up = GoogleResumableUpload(http, { mapOf("Authorization" to "Bearer T") }, chunkSize = 256 * 1024)
        val session = up.start("https://www.googleapis.com/upload/drive/v3/files?uploadType=resumable", "{\"name\":\"a\"}", data.size.toLong(), "application/octet-stream")
        assertEquals(200, up.upload(session, ArraySource(data))!!.status)
        assertArrayEquals(data, stored.toByteArray())
        assertFalse(http.requests.drop(1).any { it.headers.containsKey("Authorization") })
        assertThrows(IllegalArgumentException::class.java) { GoogleResumableUpload(http, { emptyMap() }, chunkSize = 1000) }
    }

    @Test
    fun sigV4MatchesTheAwsTestSuiteVector() {
        val creds = S3Credentials("AKIDEXAMPLE", "wJalrXUtnFEMI/K7MDENG+bPxRfiCYEXAMPLEKEY")
        val auth = SigV4.authorization("GET", "/", emptyMap(), mapOf("Host" to "example.amazonaws.com", "X-Amz-Date" to "20150830T123600Z"),
            SigV4.sha256Hex(ByteArray(0)), creds, "us-east-1", "service")
        assertEquals("AWS4-HMAC-SHA256 Credential=AKIDEXAMPLE/20150830/us-east-1/service/aws4_request, SignedHeaders=host;x-amz-date, Signature=5fa00fa31553b73ebf1942676e86291e8372ff2a2260956d9b8aae1d763fbf31", auth)
        assertFalse(creds.toString().contains("wJalr"))
        assertEquals("20150830T123600Z", SigV4.amzDate(1440938160))
    }

    @Test
    fun s3MultipartResumesByListingParts() {
        val parts = HashMap<Int, ByteArray>(); parts[1] = data.copyOfRange(0, 1000); parts[2] = ByteArray(10)
        var completed: String? = null
        val http = Script { r ->
            val q = r.url.substringAfter('?', "")
            when {
                r.method == "POST" && q.startsWith("uploads") -> HttpResponse(200, emptyMap(), "<InitiateMultipartUploadResult><UploadId>UP1</UploadId></InitiateMultipartUploadResult>".toByteArray())
                r.method == "GET" -> HttpResponse(200, emptyMap(), ("<ListPartsResult><IsTruncated>false</IsTruncated>" + parts.entries.sortedBy { it.key }.joinToString("") { "<Part><PartNumber>${it.key}</PartNumber><ETag>\"e${it.key}\"</ETag><Size>${it.value.size}</Size></Part>" } + "</ListPartsResult>").toByteArray())
                r.method == "PUT" -> { val n = Regex("partNumber=(\\d+)").find(q)!!.groupValues[1].toInt(); parts[n] = r.body!!; HttpResponse(200, mapOf("ETag" to listOf("\"n$n\""))) }
                r.method == "POST" -> { completed = String(r.body!!); HttpResponse(200, emptyMap(), "<CompleteMultipartUploadResult><ETag>\"final-3\"</ETag></CompleteMultipartUploadResult>".toByteArray()) }
                else -> HttpResponse(204)
            }
        }
        val s3 = S3MultipartUpload(http, "https://bucket.s3.example.org", "eu-west-1", S3Credentials("AK", "SK"), partSize = 1000, now = { 1440938160 })
        assertEquals("UP1", s3.create("dir/my file.bin"))
        assertEquals("\"final-3\"", s3.upload("dir/my file.bin", "UP1", ArraySource(data)))
        // Part 1 was already there with the right size: not sent again. Part 2 had the wrong size: replaced. Part 3 is new.
        assertEquals(listOf(2, 3), http.requests.filter { it.method == "PUT" }.map { Regex("partNumber=(\\d+)").find(it.url)!!.groupValues[1].toInt() })
        assertArrayEquals(data, parts[1]!! + parts[2]!! + parts[3]!!)
        assertTrue(completed!!.contains("<PartNumber>1</PartNumber><ETag>\"e1\"</ETag>") && completed!!.contains("<ETag>\"n3\"</ETag>"))
        assertTrue(http.requests.all { it.headers.getValue("Authorization").startsWith("AWS4-HMAC-SHA256 Credential=AK/20150830/eu-west-1/s3/aws4_request") })
        assertTrue(http.requests[0].url.startsWith("https://bucket.s3.example.org/dir/my%20file.bin?"))
        assertThrows(IllegalArgumentException::class.java) { S3MultipartUpload(http, "http://bucket.example.org", "r", S3Credentials("a", "b")) }
    }

    @Test
    fun relayStreamsInChunksAndResumesFromTheDestinationOffset() {
        class Sink(initial: ByteArray) : ChunkSink {
            val out = ByteArrayOutputStream().also { it.write(initial) }; var finished: Pair<Long, String>? = null; var maxChunk = 0
            override fun committed() = out.size().toLong()
            override fun write(offset: Long, chunk: ByteArray) { check(offset == out.size().toLong()); maxChunk = maxOf(maxChunk, chunk.size); out.write(chunk) }
            override fun finish(totalBytes: Long, sha256Hex: String) { finished = totalBytes to sha256Hex }
        }
        val fresh = Sink(ByteArray(0))
        val r = Relay.run({ off -> ByteArrayInputStream(data, off.toInt(), data.size - off.toInt()) }, fresh, data.size.toLong(), chunkSize = 600)
        assertArrayEquals(data, fresh.out.toByteArray()); assertEquals(600, fresh.maxChunk)
        assertEquals(SigV4.sha256Hex(data), r.sha256Hex); assertEquals(2500L to r.sha256Hex, fresh.finished)
        val resumed = Sink(data.copyOf(1300))
        val r2 = Relay.run({ off -> ByteArrayInputStream(data, off.toInt(), data.size - off.toInt()) }, resumed, data.size.toLong(), chunkSize = 600)
        assertArrayEquals(data, resumed.out.toByteArray()); assertEquals(1300L, r2.resumedFrom)
        assertEquals("relay-short", assertThrows(SourceException::class.java) { Relay.run({ ByteArrayInputStream(data, 0, 100) }, Sink(ByteArray(0)), data.size.toLong()) }.code)
    }

    @Test
    fun syncSafetyOptions() {
        val src = listOf(SyncEntry("a.txt", 1, 100), SyncEntry("b.txt", 2, 200), SyncEntry("new.txt", 3, 300))
        val dst = listOf(SyncEntry("a.txt", 1, 100), SyncEntry("b.txt", 9, 150), SyncEntry("old.txt", 4, 50), SyncEntry(".backup/x", 1, 1))
        fun types(o: SyncOptions) = SyncPlanner.plan(src, dst, o).associate { it.path to it.type }
        assertEquals(mapOf("a.txt" to SyncActionType.UP_TO_DATE, "b.txt" to SyncActionType.OVERWRITE, "new.txt" to SyncActionType.COPY_NEW, "old.txt" to SyncActionType.KEEP_EXTRA, ".backup/x" to SyncActionType.KEEP_EXTRA), types(SyncOptions()))
        val imm = types(SyncOptions(immutable = true, deleteExtraneous = true))
        assertEquals(SyncActionType.SKIP_IMMUTABLE, imm["b.txt"]); assertEquals(SyncActionType.SKIP_IMMUTABLE, imm["old.txt"]); assertEquals(SyncActionType.COPY_NEW, imm["new.txt"])
        val plan = SyncPlanner.plan(src, dst, SyncOptions(backupDir = ".backup", deleteExtraneous = true, backupSuffix = ".bak"))
        assertEquals(SyncAction(SyncActionType.BACKUP_THEN_OVERWRITE, "b.txt", ".backup/b.txt.bak"), plan.first { it.path == "b.txt" })
        assertEquals(SyncAction(SyncActionType.BACKUP_THEN_DELETE, "old.txt", ".backup/old.txt.bak"), plan.first { it.path == "old.txt" })
        assertTrue(plan.none { it.path == ".backup/x" })
        assertEquals(SyncActionType.DELETE, types(SyncOptions(deleteExtraneous = true))["old.txt"])
        assertThrows(SourceException::class.java) { SyncPlanner.plan(listOf(SyncEntry("../x", 1, 1)), emptyList(), SyncOptions()) }
    }

    @Test
    fun backupIsSealedWithThePassphraseAndTamperingIsDetected() {
        val sections = mapOf("settings" to "{\"theme\":\"dark\"}", "queue" to "[\"مهمة\"]")
        val sealed = BackupCodec.seal(sections, "correct horse".toCharArray(), iterations = 10_000)
        assertFalse(String(sealed, Charsets.ISO_8859_1).contains("theme"))
        assertEquals(sections, BackupCodec.open(sealed, "correct horse".toCharArray()))
        assertEquals("backup-passphrase", assertThrows(SourceException::class.java) { BackupCodec.open(sealed, "wrong horse!".toCharArray()) }.code)
        val flipped = sealed.copyOf(); flipped[flipped.size - 5] = (flipped[flipped.size - 5] + 1).toByte()
        assertEquals("backup-passphrase", assertThrows(SourceException::class.java) { BackupCodec.open(flipped, "correct horse".toCharArray()) }.code)
        val header = sealed.copyOf(); header[12] = (header[12] + 1).toByte()
        assertThrows(SourceException::class.java) { BackupCodec.open(header, "correct horse".toCharArray()) }
        assertEquals("backup-format", assertThrows(SourceException::class.java) { BackupCodec.open(ByteArray(80), "correct horse".toCharArray()) }.code)
        assertThrows(IllegalArgumentException::class.java) { BackupCodec.seal(sections, "short".toCharArray()) }
    }
}
