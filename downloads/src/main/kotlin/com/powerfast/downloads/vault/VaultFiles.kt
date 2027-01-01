package com.powerfast.downloads.vault

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

/** A file in the private folder. */
data class PrivateFile(val id: String, val name: String, val mime: String, val size: Long, val addedAtMillis: Long)

/**
 * The private folder on disk. [dir] must be app-internal storage: no other app, file manager or gallery can read it
 * (Android sandbox). Each file is `<id>.bin` with its name and type in `<id>.meta`, so no real name is on disk as a
 * file name. The note is written first: after a kill, a note without its file is not listed.
 * The files are not encrypted with the password; the password guards the screen.
 */
class VaultFiles(private val dir: File) {
    private fun check(id: String): String {
        require(id.isNotEmpty() && id.all { it in 'a'..'z' || it in '0'..'9' || it == '-' }) { "bad id" }
        return id
    }

    fun file(id: String): File = File(dir, check(id) + ".bin")
    private fun meta(id: String): File = File(dir, check(id) + ".meta")

    fun has(id: String): Boolean = file(id).isFile && meta(id).isFile

    @Synchronized
    fun list(): List<PrivateFile> = dir.listFiles { f -> f.name.endsWith(".meta") }.orEmpty().mapNotNull { m ->
        val id = m.name.removeSuffix(".meta")
        runCatching {
            val f = file(id)
            if (!f.isFile) return@runCatching null
            DataInputStream(FileInputStream(m).buffered()).use { PrivateFile(id, it.readUTF(), it.readUTF(), f.length(), it.readLong()) }
        }.getOrNull()
    }.sortedByDescending { it.addedAtMillis }

    private fun note(id: String, name: String, mime: String, now: Long) {
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("cannot create the private folder")
        val tmp = File(dir, "$id.meta.tmp")
        FileOutputStream(tmp).use { out ->
            DataOutputStream(out).run { writeUTF(name.take(1_000)); writeUTF(mime.take(200)); writeLong(now); flush() }
            out.fd.sync()
        }
        if (!tmp.renameTo(meta(id))) throw IOException("cannot write to the private folder")
    }

    /** Moves [src] in. On the same volume this is a rename, so it needs no extra space. [src] is gone on success. */
    @Synchronized
    fun moveIn(id: String, src: File, name: String, mime: String, now: Long = System.currentTimeMillis()) {
        note(id, name, mime, now)
        if (src.renameTo(file(id))) return
        FileInputStream(src).use { copyIn(id, it) }
        src.delete()
    }

    /** Copies [input] in. A failed or short copy ([expected] bytes, when known) leaves nothing behind. Returns the bytes written. */
    fun copyFrom(id: String, input: InputStream, name: String, mime: String, expected: Long = -1, now: Long = System.currentTimeMillis()): Long {
        note(id, name, mime, now)
        try {
            val n = copyIn(id, input)
            if (expected >= 0 && n != expected) throw IOException("the copy is incomplete ($n of $expected bytes)")
            return n
        } catch (e: Exception) {
            remove(id)
            throw e
        }
    }

    private fun copyIn(id: String, input: InputStream): Long {
        val part = File(dir, "$id.part")
        try {
            val n = FileOutputStream(part).use { out -> input.copyTo(out, 1 shl 16).also { out.fd.sync() } }
            if (!part.renameTo(file(id))) throw IOException("cannot write to the private folder")
            return n
        } finally {
            part.delete()
        }
    }

    @Synchronized
    fun remove(id: String) {
        file(id).delete()
        meta(id).delete()
    }

    /** Once per process, before anything else uses the folder: what a killed copy left behind. */
    fun sweep() {
        for (f in dir.listFiles().orEmpty()) {
            val orphan = f.name.endsWith(".meta") && !File(dir, f.name.removeSuffix(".meta") + ".bin").isFile
            if (orphan || f.name.endsWith(".part") || f.name.endsWith(".tmp")) f.delete()
        }
    }

    /** Deletes everything in the private folder. */
    @Synchronized
    fun clear() {
        dir.deleteRecursively()
    }
}
