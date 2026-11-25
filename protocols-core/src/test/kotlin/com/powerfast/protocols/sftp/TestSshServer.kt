package com.powerfast.protocols.sftp

import org.apache.sshd.common.file.virtualfs.VirtualFileSystemFactory
import org.apache.sshd.common.keyprovider.KeyPairProvider
import org.apache.sshd.common.config.keys.KeyUtils
import org.apache.sshd.server.Environment
import org.apache.sshd.server.ExitCallback
import org.apache.sshd.server.SshServer
import org.apache.sshd.server.channel.ChannelSession
import org.apache.sshd.server.command.Command
import org.apache.sshd.sftp.server.SftpSubsystemFactory
import java.io.Closeable
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PublicKey
import java.util.concurrent.atomic.AtomicInteger

/**
 * In-process SSH server for the JVM tests: Apache MINA SSHD with its SFTP subsystem over a temporary
 * folder, password and public-key login, and a small `scp -f` source command (test fixture, not product code).
 */
class TestSshServer(val root: File, private val user: String = "alice", private val password: String = "s3cret-Pa55", hostKey: KeyPair = newKey()) : Closeable {
    val passwordAttempts = AtomicInteger()
    val keyAttempts = AtomicInteger()
    @Volatile var acceptedKey: PublicKey? = null
    private val sshd: SshServer = SshServer.setUpDefaultServer()
    val port: Int get() = sshd.port

    init {
        sshd.host = "127.0.0.1"
        sshd.port = 0
        sshd.keyPairProvider = KeyPairProvider.wrap(hostKey)
        sshd.setPasswordAuthenticator { u, p, _ -> passwordAttempts.incrementAndGet(); u == user && p == password }
        sshd.setPublickeyAuthenticator { u, k, _ -> keyAttempts.incrementAndGet(); u == user && acceptedKey != null && KeyUtils.compareKeys(acceptedKey, k) }
        sshd.subsystemFactories = listOf(SftpSubsystemFactory())
        sshd.fileSystemFactory = VirtualFileSystemFactory(root.toPath())
        sshd.setCommandFactory { _, command -> ScpSource(command) }
        sshd.start()
    }

    /** Source side of scp: `scp [-p] -f 'path'` → [T line], C line, bytes, status. */
    private inner class ScpSource(private val command: String) : Command {
        private lateinit var inp: InputStream
        private lateinit var out: OutputStream
        private lateinit var exit: ExitCallback
        override fun setInputStream(i: InputStream) { inp = i }
        override fun setOutputStream(o: OutputStream) { out = o }
        override fun setErrorStream(e: OutputStream) {}
        override fun setExitCallback(c: ExitCallback) { exit = c }
        override fun destroy(channel: ChannelSession) {}
        override fun start(channel: ChannelSession, env: Environment) {
            Thread({
                try {
                    val path = command.substringAfter("-f ").trim().removeSurrounding("'").replace("'\\''", "'")
                    val f = File(root, path.trimStart('/'))
                    inp.read()
                    if (!f.isFile) {
                        out.write(1); out.write("scp: $path: No such file or directory\n".toByteArray()); out.flush()
                    } else {
                        if (command.contains("-p")) {
                            out.write("T${f.lastModified() / 1000} 0 ${f.lastModified() / 1000} 0\n".toByteArray()); out.flush(); inp.read()
                        }
                        out.write("C0644 ${f.length()} ${f.name}\n".toByteArray()); out.flush(); inp.read()
                        f.inputStream().use { it.copyTo(out) }
                        out.write(0); out.flush(); inp.read()
                    }
                    exit.onExit(0)
                } catch (_: Exception) {
                    runCatching { exit.onExit(1) }
                }
            }, "test-scp").apply { isDaemon = true }.start()
        }
    }

    override fun close() { runCatching { sshd.stop(true) } }

    companion object {
        fun newKey(): KeyPair = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
    }
}
