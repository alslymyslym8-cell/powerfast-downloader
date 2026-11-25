package com.powerfast.protocols

import com.powerfast.discovery.Capability
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.ADAPTER_INTERFACE_VERSION
import com.powerfast.discovery.adapter.Adapter
import com.powerfast.discovery.adapter.AdapterCategory
import com.powerfast.discovery.adapter.AdapterDependency
import com.powerfast.discovery.adapter.AdapterDescriptor
import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.AdapterTrust
import com.powerfast.discovery.adapter.AndroidCompatibility
import com.powerfast.discovery.adapter.RegistrationResult

/**
 * The engines of this module described for `:discovery`'s adapter registry (Directive §12, §13, §22).
 *
 * Statuses follow D-107: every capability here is verified by JVM tests against in-process servers in
 * CI and by nothing else yet, so the highest status claimed is «Partially Supported». None may be
 * raised to «Fully Supported» before the same functions pass on an emulator or a device.
 */
object ProtocolAdapters {
    private fun caps(vararg pairs: Pair<Capability, SupportStatus>): Map<Capability, SupportStatus> =
        Capability.entries.associateWith { c -> pairs.firstOrNull { it.first == c }?.second ?: SupportStatus.UNSUPPORTED }

    private class Static(override val descriptor: AdapterDescriptor) : Adapter

    private const val NOT_ON_ANDROID_YET = "verified by JVM tests against in-process servers only; not yet run on an Android emulator or device (D-107)"
    private val COMMON_SECURITY = listOf(
        "credentials are passed in memory, never logged, never written to the journal or to events",
        "proxy route honoured (SOCKS5 with remote name resolution, HTTP CONNECT) or the transfer refuses (ADR-019: no silent direct connection)",
        "names received from the server are accepted only as single safe path segments (no path traversal)",
    )
    private val STREAMING = mapOf("streaming-manifest" to "downloading a playlist file is not downloading the stream (Directive §5)")

    val ftp: Adapter = Static(AdapterDescriptor(
        id = "protocols.ftp",
        name = "PowerFast FTP/FTPS engine (:protocols-core)",
        version = "0.1.0",
        interfaceVersion = ADAPTER_INTERFACE_VERSION,
        category = AdapterCategory.PROTOCOL_CLIENT,
        supportedFormats = setOf("*"),
        supportedProtocols = setOf("ftp", "ftps"),
        unsuitableCategories = STREAMING,
        detectionMethods = emptySet(),
        requiredDependencies = emptyList(), // own client on JDK sockets and JSSE
        androidCompatibility = AndroidCompatibility.COMPATIBLE_WITH_LIMITATIONS,
        capabilities = caps(Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED, Capability.RESUME to SupportStatus.PARTIALLY_SUPPORTED),
        securityRequirements = COMMON_SECURITY + listOf(
            "FTPS: certificate chain and host name always verified; no option to disable; data channel always encrypted (PROT P)",
            "explicit TLS never falls back to clear text when the server refuses AUTH TLS",
            "the address in a PASV reply is ignored (no connection to a third host)",
            "plain ftp:// sends the password unencrypted: the UI must say so",
        ),
        knownLimitations = listOf(
            NOT_ON_ANDROID_YET,
            "passive mode only (EPSV, PASV); no active mode",
            "binary transfers only; no ASCII type",
            "one control connection per segment; control connections are not reused between requests",
            "resume needs REST and MDTM on the server; without MDTM the file is fetched as one stream and not resumed",
            "FTPS servers that demand TLS session reuse on the data connection may refuse the data channel",
            "no client certificates; no ACCT; no FXP",
            "server-side checksum only where the server offers XSHA256/XSHA1/XMD5/XSHA512 or HASH",
        ),
        testCoverage = listOf(":protocols-core FtpEngineTest"),
        trust = AdapterTrust.BUILT_IN,
    ))

    val sftp: Adapter = Static(AdapterDescriptor(
        id = "protocols.sftp",
        name = "PowerFast SFTP engine (:protocols-core, JSch)",
        version = "0.1.0",
        interfaceVersion = ADAPTER_INTERFACE_VERSION,
        category = AdapterCategory.PROTOCOL_CLIENT,
        supportedFormats = setOf("*"),
        supportedProtocols = setOf("sftp"),
        unsuitableCategories = STREAMING,
        detectionMethods = emptySet(),
        requiredDependencies = listOf(AdapterDependency("jsch", "0.2.16", "BSD-3-Clause", bundled = true)),
        androidCompatibility = AndroidCompatibility.COMPATIBLE_WITH_LIMITATIONS,
        capabilities = caps(Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED, Capability.RESUME to SupportStatus.PARTIALLY_SUPPORTED),
        securityRequirements = COMMON_SECURITY + listOf(
            "host key always verified: stored key, or first-use acceptance of the shown SHA-256 fingerprint; a changed key is always refused",
            "no user name, password or key signature is sent before the host key is accepted",
            "private keys are given as bytes in memory, never as file paths",
        ),
        knownLimitations = listOf(
            NOT_ON_ANDROID_YET,
            "Ed25519 and Curve25519 need Android API 33+ (or Bouncy Castle on the classpath); older devices negotiate ECDSA/RSA and ECDH/DH",
            "password and public-key login only; no agent, no GSSAPI, no multi-step keyboard-interactive",
            "no server-side checksum (integrity is the SSH transport MAC plus an expected hash if the user has one)",
            "all segments share one SSH connection: a server limit on channels per connection (OpenSSH MaxSessions, default 10) bounds the segment count",
        ),
        testCoverage = listOf(":protocols-core SshEngineTest"),
        trust = AdapterTrust.BUILT_IN,
    ))

    val scp: Adapter = Static(AdapterDescriptor(
        id = "protocols.scp",
        name = "PowerFast SCP read engine (:protocols-core, JSch)",
        version = "0.1.0",
        interfaceVersion = ADAPTER_INTERFACE_VERSION,
        category = AdapterCategory.PROTOCOL_CLIENT,
        supportedFormats = setOf("*"),
        supportedProtocols = setOf("scp"),
        unsuitableCategories = STREAMING,
        detectionMethods = emptySet(),
        requiredDependencies = listOf(AdapterDependency("jsch", "0.2.16", "BSD-3-Clause", bundled = true)),
        androidCompatibility = AndroidCompatibility.COMPATIBLE_WITH_LIMITATIONS,
        capabilities = caps(Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED),
        securityRequirements = COMMON_SECURITY + listOf(
            "host key rules as for SFTP",
            "the remote path is passed as one quoted shell word; it cannot inject a command",
        ),
        knownLimitations = listOf(
            NOT_ON_ANDROID_YET,
            "one stream from the start of the file: the SCP protocol has no offset, so no resume and no segments",
            "tested against a test implementation of the scp source side, not against OpenSSH's scp",
            "single files only; no recursive copy",
        ),
        testCoverage = listOf(":protocols-core SshEngineTest.scpReadsAWholeFileAsOneStream"),
        trust = AdapterTrust.BUILT_IN,
    ))

    val webdav: Adapter = Static(AdapterDescriptor(
        id = "protocols.webdav",
        name = "PowerFast WebDAV engine (:protocols-core, OkHttp)",
        version = "0.1.0",
        interfaceVersion = ADAPTER_INTERFACE_VERSION,
        category = AdapterCategory.PROTOCOL_CLIENT,
        supportedFormats = setOf("*"),
        supportedProtocols = setOf("webdav"),
        unsuitableCategories = STREAMING,
        detectionMethods = emptySet(),
        requiredDependencies = listOf(AdapterDependency("okhttp", "5.1.0", "Apache-2.0", bundled = false)),
        androidCompatibility = AndroidCompatibility.COMPATIBLE_WITH_LIMITATIONS,
        capabilities = caps(Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED, Capability.RESUME to SupportStatus.PARTIALLY_SUPPORTED),
        securityRequirements = COMMON_SECURITY + listOf(
            "TLS validation is OkHttp's default and is never altered; https to http redirects are not followed",
            "credentials are sent only in answer to a 401 challenge; Digest preferred; Basic over plain HTTP refused unless the user allows it",
            "XML with a DOCTYPE is refused (no entity expansion, no external entities)",
            "listing entries are accepted only as direct children of the requested collection",
        ),
        knownLimitations = listOf(
            NOT_ON_ANDROID_YET,
            "Basic and Digest (MD5, SHA-256, qop=auth) only; no bearer/OAuth, NTLM or Negotiate",
            "read only: PROPFIND and GET; no PUT, LOCK, MKCOL",
            "resume needs Range support and an ETag or Last-Modified from the server",
            "no server-side checksum (no standard WebDAV property for it)",
        ),
        testCoverage = listOf(":protocols-core WebDavEngineTest", ":protocols-core WebDavOkHttpTest"),
        trust = AdapterTrust.BUILT_IN,
    ))

    val metalink: Adapter = Static(AdapterDescriptor(
        id = "protocols.metalink",
        name = "PowerFast Metalink parser and mirror plan (:protocols-core)",
        version = "0.1.0",
        interfaceVersion = ADAPTER_INTERFACE_VERSION,
        category = AdapterCategory.MANIFEST_ANALYSER,
        supportedFormats = setOf("metalink"),
        supportedProtocols = setOf("*"),
        detectionMethods = emptySet(),
        requiredDependencies = emptyList(),
        androidCompatibility = AndroidCompatibility.COMPATIBLE_WITH_LIMITATIONS,
        capabilities = caps(Capability.ANALYSE to SupportStatus.PARTIALLY_SUPPORTED),
        securityRequirements = listOf(
            "XML with a DOCTYPE is refused; document and list sizes are bounded",
            "file names are accepted only as safe relative paths that stay inside the download folder (RFC 5854 §4.1.2.1)",
            "a download is 'verified' only against a hash from the document; MD5/SHA-1-only documents are flagged as weak",
        ),
        knownLimitations = listOf(
            NOT_ON_ANDROID_YET,
            "parser and source plan only: `:downloads` must run the plan (one source after the other; simultaneous multi-source transfer is not implemented)",
            "OpenPGP signatures are detected, not verified",
            "Metalink/HTTP (RFC 6249 Link/Digest headers) is not implemented",
            "torrent metaurls are listed for the torrent module, not fetched here",
        ),
        testCoverage = listOf(":protocols-core MetalinkTest"),
        trust = AdapterTrust.BUILT_IN,
    ))

    fun all(): List<Adapter> = listOf(ftp, sftp, scp, webdav, metalink)

    /** Registers every adapter of this module; returns the registry's answers so the caller can log refusals. */
    fun registerAll(registry: AdapterRegistry): List<RegistrationResult> = all().map { registry.register(it) }
}
