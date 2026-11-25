package com.powerfast.protocols

import com.powerfast.core.net.ProxyRoute
import com.powerfast.protocols.ftp.FtpEngine
import com.powerfast.protocols.net.TlsSettings
import com.powerfast.protocols.sftp.HostKeyPrompt
import com.powerfast.protocols.sftp.HostKeyStore
import com.powerfast.protocols.sftp.SshEngine
import com.powerfast.protocols.webdav.OkHttpPort
import com.powerfast.protocols.webdav.WebDavEngine
import okhttp3.OkHttpClient
import java.io.Closeable

/**
 * One place that builds the engines for a task with the task's proxy route (the wiring point for
 * `:downloads`). `http://` and `https://` are deliberately not mapped here: they stay with `:core`'s HTTP
 * engine. Close it when the task ends (it holds the SSH connections).
 */
class ProtocolEngines(
    route: ProxyRoute,
    hostKeys: HostKeyStore,
    hostKeyPrompt: HostKeyPrompt = HostKeyPrompt.RejectUnknown,
    okHttp: OkHttpClient = OkHttpClient(),
    tls: TlsSettings = TlsSettings(),
    allowBasicOverCleartext: Boolean = false,
) : Closeable {
    private val ftp by lazy { FtpEngine(route, tls) }
    private val ssh by lazy { SshEngine(route, hostKeys, hostKeyPrompt) }
    private val webdav by lazy { WebDavEngine(OkHttpPort(okHttp, route), allowBasicOverCleartext) }
    @Volatile private var sshUsed = false

    val schemes: Set<String> = setOf("ftp", "ftpes", "ftps", "sftp", "scp", "dav", "davs", "webdav", "webdavs")

    /** The engine for [scheme] (lower case), or null if this module has none. */
    fun engineFor(scheme: String): TransferEngine? = when (scheme.lowercase()) {
        "ftp", "ftpes", "ftps" -> ftp
        "sftp", "scp" -> { sshUsed = true; ssh }
        "dav", "davs", "webdav", "webdavs" -> webdav
        else -> null
    }

    override fun close() { if (sshUsed) ssh.close() }
}
