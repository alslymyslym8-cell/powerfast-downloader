# Protocol engines — status (`:protocols-core`)

Directive §4 (Universal File Transfer Protocol Engine), D-109. Module: `:protocols-core` (pure Kotlin/JVM,
no Android classes). Branch `feat-protocols`. Last update: 2026-11-25.

Statuses use the exact words of Directive §22. Under D-107 a capability that is proven only by JVM tests
in CI is at most **Partially Supported**; nothing here has run on an emulator or a device yet.

## 1. What exists

| Protocol | Schemes | Engine | Download | Resume | Listing | Status (§22) | Evidence |
|---|---|---|---|---|---|---|---|
| FTP | `ftp://` | `FtpEngine` (own client on JDK sockets) | parallel segments (REST) | yes, needs REST + MDTM | MLSD, LIST | Partially Supported | `FtpEngineTest` (23 tests) |
| FTPS explicit TLS | `ftpes://` | `FtpEngine` | as FTP | as FTP | as FTP | Partially Supported | `FtpEngineTest` |
| FTPS implicit TLS | `ftps://` | `FtpEngine` | as FTP | as FTP | as FTP | Partially Supported | `FtpEngineTest` |
| SFTP | `sftp://` | `SshEngine` (JSch fork) | parallel segments (offset reads, one SSH connection) | yes | yes | Partially Supported | `SshEngineTest` (11 tests) |
| SCP (read) | `scp://` | `SshEngine` | one stream | no (protocol has no offset) | no | Partially Supported (download only) | `SshEngineTest.scpReadsAWholeFileAsOneStream` |
| WebDAV / WebDAVS | `dav://` `webdav://` `davs://` `webdavs://` | `WebDavEngine` (OkHttp) | parallel segments (Range) | yes, needs Range + ETag or Last-Modified | PROPFIND depth 1 | Partially Supported | `WebDavEngineTest` (10), `WebDavOkHttpTest` (2) |
| Metalink 4 (RFC 5854) and 3 | `.meta4`, `.metalink` | `MetalinkParser`, `MirrorPlan`, `PieceVerifier` | — (plan only) | — | — | Partially Supported (analyse) | `MetalinkTest` (6 tests) |
| SMB2/3 | `smb://` | none | — | — | — | Requires External Dependency | §4 below |
| NFS, TFTP, rsync, AFP, IPFS, eD2k, NNTP/NZB | | none | — | — | — | see §4 | §4 below |

All tests run against servers started inside the test JVM: an own FTP/FTPS server fixture, Apache MINA SSHD
(SFTP subsystem) with a small `scp -f` source command, the JDK HTTP(S) server as WebDAV server, and own
SOCKS5 and HTTP CONNECT proxy fixtures. No test talks to the network.

## 2. Design

- **One interface**: `TransferEngine` — `probe` (size, modification time, resumable), `open(offset, length)`
  (ranged read), `list`, `remoteChecksum`, with `Credentials` and a `CancelSignal`.
- **No second download engine**: `EngineTransport` presents an engine as a `:core` `Transport`. `:core`'s
  `SegmentedDownloader` then does segmentation, the two-slot CRC journal, checkpoints (2 s or 16 MiB),
  the tail-CRC resume check, retry and pause for every protocol, exactly as for HTTP.
  - The journal validator is the server's ETag (WebDAV) or `size + modification time`; if it changes between
    sessions the task fails with `RESOURCE_CHANGED` instead of mixing two versions of a file.
  - No validator (e.g. FTP server without MDTM) → one stream, never resumed.
- **Integrity**: `EngineDownload` hashes the finished file and compares it with an expected value (from the
  user or from a Metalink), or with the server's own checksum where the protocol has one (FTP `XSHA256`,
  `XSHA1`, `XMD5`, `XSHA512`, `HASH`). Result: `VERIFIED`, `MISMATCH` or `NOT_CHECKED` — never "verified" without a comparison.
- **Adapters**: `ProtocolAdapters` describes the engines for `:discovery`'s `AdapterRegistry`
  (`protocols.ftp`, `protocols.sftp`, `protocols.scp`, `protocols.webdav`, `protocols.metalink`), with
  limitations, security rules and the tests behind every claim.

## 3. Security rules (all covered by tests)

| Rule | How |
|---|---|
| Credentials never logged or stored | Passed as `Credentials` objects; `toString` is redacted; the FTP trace masks `PASS`; the URL given to the journal and to events is `RemoteTarget.redactedUrl` (user info removed). Storing credentials is the caller's job. |
| TLS validation never disabled | `TlsSettings` has no "accept all" switch; chain and host name are always checked. A caller may only supply other trust anchors (a private CA). WebDAV uses OkHttp's validation unchanged. |
| No TLS downgrade | Explicit FTPS stops if the server refuses `AUTH TLS` or `PROT P`; nothing is sent in clear text. WebDAV does not follow https→http redirects. |
| SSH host keys | Stored key, or first-use acceptance of the shown `SHA256:` fingerprint through `HostKeyPrompt` (default: reject). A changed key is always refused; no login data is sent before the key is accepted. |
| Proxy fail-closed (ADR-019) | SOCKS5 (remote name resolution) and HTTP CONNECT carry FTP control + data connections and SSH; WebDAV uses `:core`'s route function. SOCKS4 or a proxy that refuses → `ProxyUnsupportedException`; never a direct connection. |
| Path traversal | Listing and Metalink names pass `SafeNames` (single safe segments; relative paths proven to stay inside the folder). WebDAV entries must be direct children of the listed collection. |
| Injection | CR/LF in FTP arguments and paths is refused; the SCP path is one quoted shell word. |
| Hostile XML | A DOCTYPE is refused before parsing (PROPFIND answers, Metalink); sizes bounded. |
| Server-directed connections | The address in an FTP `PASV` reply is ignored; the control host is used. |
| Basic auth over plain HTTP | Refused unless the caller sets `allowBasicOverCleartext` (an explicit user choice). |

## 4. Not implemented — the six answers of Directive §23

For each: (1) why not, (2) what prevents it, (3) is detection still possible, (4) could another library do
it, (5) is there an alternative workflow, (6) is a future implementation feasible. Library facts marked
"to verify" come from the engineer's knowledge and were not re-checked online in this increment.

### SMB2/3 (`smb://`) — Requires External Dependency
1. Not integrated in this increment: there is no SMB server that can run inside the test JVM, so no claim could have had a passing test, and the rule is "no claim without a test".
2. Test infrastructure, not the library. Candidate: `com.hierynomus:smbj` (Apache-2.0, pure Java; pulls Bouncy Castle, mbassador (MIT), asn-one, slf4j — to verify in the licence job). On Android 16+ (target 37) LAN access also needs the local-network permission.
3. Yes: `smb://` and `cifs://` are in `:discovery`'s protocol registry.
4. `jcifs-ng` exists but is LGPL-2.1 — not allowed by D-076. smbj is the only permissive candidate known.
5. Many NAS devices also serve SFTP, FTP(S) or WebDAV: those engines work today. Android's Storage Access Framework can expose SMB shares through a documents provider.
6. Yes. Plan: `SmbEngine : TransferEngine` on smbj (offset reads map directly to ranged reads; size and change time give the validator); tests against a Samba container in a CI job; proxy: smbj takes a socket factory, so SOCKS5 can be honoured, otherwise refuse.

### NFS (`nfs://`) — Unsupported (Detection Only)
1. No engine. 2. NFSv3/v4 exports normally require a client source port below 1024, which an unrooted Android app cannot bind; the one known permissive Java client (EMC `nfs-client-java`, Apache-2.0, NFSv3 only — to verify) is unmaintained. 3. Yes (registry). 4. No maintained permissive library known. 5. Use SFTP, SMB or WebDAV on the same server. 6. Only for servers exported with the `insecure` option; low priority (R3 or later).

### TFTP (`tftp://`) — Unsupported (Detection Only)
1. No engine. 2. Nothing technical: UDP, RFC 1350 with options RFC 2347–2349; small. It has no authentication, no encryption and no integrity check, and UDP cannot pass the HTTP or (TCP) SOCKS5 proxy route, so it must refuse whenever a proxy is required. 3. Yes. 4. Apache Commons Net has a TFTP client (Apache-2.0); an own client is about as small. 5. None for devices that only speak TFTP. 6. Yes, R3: one stream, no resume (the protocol has none), LAN only, proxy → refuse.

### rsync (`rsync://`) — Unsupported (Detection Only)
1. No engine. 2. Licence: the reference implementation is GPL-3.0 and the only Java implementation known (yajsync) is GPL-3.0 as well (to verify) — both excluded by D-076; the wire protocol is documented mostly by that code. 3. Yes. 4. No permissive library known. 5. rsync servers very often also offer HTTP(S), FTP or SFTP for the same tree; Metalink mirror lists usually include those. 6. Only as an own clean-room client of the rsync daemon protocol (read-only, whole-file) — high effort and maintenance, low priority.

### AFP (`afp://`) — Unsupported (Detection Only)
1. No engine. 2. Apple has deprecated AFP (the server was removed from macOS; SMB is the replacement), and no maintained permissive JVM client is known. 3. Yes. 4. None known. 5. SMB or SFTP on the same Mac/NAS. 6. Not planned; stays in the backlog as Unsupported.

### IPFS (`ipfs://`, `/ipfs/<cid>`) — Analysis Only
1. No native engine. 2. A native node (libp2p, DHT, Bitswap) means a large native dependency, constant background networking and battery use — unsuited to a download manager on Android. 3. Yes: CIDs and gateway paths are recognised by `:discovery`. 4. Native: kubo/libp2p bindings (heavy). 5. **Gateway**: rewrite `ipfs://<cid>/path` to a user-chosen HTTPS gateway and download with `:core`'s HTTP engine (ranges and resume work as for any HTTPS file). The cost: the gateway is trusted unless the content is verified. 6. Gateway rewrite: small and feasible (R3). Verified gateway retrieval (trustless gateway, checking blocks against the CID) is feasible as own code later; a native node is not recommended.

### eD2k (`ed2k://`) — Analysis Only
1. No network client. 2. No maintained permissive JVM client is known (licences of the existing Java clients: to verify, likely GPL); the network needs servers/Kad, long-running peers and upload; the file hash is MD4. 3. Yes: links are parsed (name, size, hash) by `:discovery`. 4. None known that is permissive. 5. None inside the app. 6. Not before R4; needs its own decision (legal review of the network, like torrents).

### NNTP / NZB (`nntp://`, `news:`, `.nzb`) — Unsupported (Detection Only)
1. No engine. 2. Work, not feasibility: an NZB parser (XML, own code), article fetch over NNTP/NNTPS with the user's account (Apache Commons Net has an NNTP client, Apache-2.0; an own client is also small), yEnc decoding with per-part CRC32 (own code), joining parts through the segment journal. PAR2 repair is a separate, larger piece (the reference tools are GPL; it would be own code). 3. Yes: NZB is detected by text sniff. 4. Commons Net for the transport. 5. None inside the app. 6. Yes, R3+: download and yEnc/CRC verification first, PAR2 repair later.

### Also not done inside the implemented engines
| Item | Status | Note |
|---|---|---|
| FTP active mode (A-0160) | Unsupported | Needs an inbound connection to the phone; rarely possible behind mobile NAT. Passive works. |
| FTP ASCII type (A-0161) | Unsupported | Binary only: byte-exact files. |
| FTP control-connection reuse (A-0162) | Unsupported | One login per segment request today; a pool is a later optimisation. |
| FTPS TLS session reuse on the data channel | Unsupported | Servers that require it (e.g. vsftpd `require_ssl_reuse=YES`) may refuse; JSSE gives no direct control. |
| SFTP agent, GSSAPI, multi-step keyboard-interactive | Unsupported | Password and key login only. |
| WebDAV bearer/OAuth, NTLM, Negotiate | Unsupported | Basic and Digest only. |
| Metalink/HTTP (RFC 6249), OpenPGP signature check | Unsupported | Signatures are detected and reported as not verified. |
| Simultaneous multi-source transfer (segments from several mirrors at once) | Unsupported | `MirrorPlan` gives the order; `:downloads` tries one source after the other. `:core` `VerifiedResume` can carry progress across mirrors. |
| Upload (any protocol) | Unsupported | This module only reads. |

## 5. Dependencies

| Dependency | Version | Licence | In the APK | Why |
|---|---|---|---|---|
| `com.github.mwiede:jsch` | 0.2.16 | BSD-3-Clause ("Revised BSD"; bundled JZlib BSD-3-Clause, jBCrypt ISC) | yes, ≈ 545 KB jar before shrinking | SFTP/SCP. Maintained fork of JSch, pure Java, no required dependency, used on Android by other apps. Chosen over sshj (needs Bouncy Castle + eddsa + slf4j) and Apache MINA SSHD (larger, Android support described as experimental) for size and because it could be compiled and tested in the authoring sandbox. |
| `org.apache.sshd:sshd-sftp` (+ sshd-core, sshd-common, slf4j-api) | 2.12.1 | Apache-2.0 (slf4j MIT) | no (tests only) | In-process SFTP test server. |
| OkHttp | 5.1.0 (already in `:core`) | Apache-2.0 | already | WebDAV. |
| FTP/FTPS, Metalink | — | — | — | Own code; JDK sockets, JSSE and the platform XML parser. Apache Commons Net was not needed. |

The licence job checks `:protocols-core`'s runtime classpath against `protocols-core/allowed-licenses.json`
(the project allow-list plus the names "Revised BSD", "BSD", "ISC" that JSch declares).

Android notes (not yet verified on a device): the JSch jar is multi-release; Android uses the base classes.
Ed25519/X25519 need API 33+ or Bouncy Castle; without them JSch negotiates ECDSA/RSA host keys and
ECDH/DH key exchange. No reflection-based configuration is needed by this module; R8 rules for JSch
(it loads its algorithm classes by name) must be added when `:app` shrinks code: `-keep class com.jcraft.jsch.** { *; }`.

## 6. Wiring into `:downloads` (not done here — other modules are not edited by this team)

1. `downloads/build.gradle.kts`: `implementation(project(":protocols-core"))`; the licence check of `:protocols-core` already runs in CI.
2. At start-up register the adapters: `ProtocolAdapters.registerAll(adapterRegistry)` on the same `AdapterRegistry` the probe uses (`:discovery` already selects them by scheme; see `ProtocolAdaptersTest`).
3. In the task runner, when `EngineSelection.Selected.adapterId` starts with `protocols.`:
   - `val target = RemoteTarget.parse(url)`; store **`target.redactedUrl`** in Room, and the credentials (from `target.embeddedCredentials` or the login dialog) in the app's credential store — never the raw URL with a password.
   - `val engines = ProtocolEngines(route = ProxyChooser.route(...), hostKeys = FileHostKeyStore(File(filesDir, "ssh_known_hosts")), hostKeyPrompt = …, okHttp = sharedClient)`.
   - `SegmentedDownloader(taskId, target.redactedUrl, EngineTransport(engines.engineFor(target.scheme)!!, target, credentials), storage, roomJournal, config, listener)` — the same call the HTTP path makes, with another `Transport`. Call `engines.close()` when the task ends.
4. UI hooks needed from `:app`: (a) SSH first-use dialog showing host, key type and `SHA256:` fingerprint → `HostKeyPrompt`; the prompt is called on a worker thread and blocks until answered; (b) "host key changed" error (`HostKeyRejectedException.changed`) with no "continue anyway" button — only "remove stored key" in settings; (c) login dialog on `AuthFailedException` / probe code 401; (d) a clear-text warning for `ftp://` and for Basic over `dav://`.
5. Error mapping from the downloader: probe 401 → ask for credentials; 404 → not found; `ProxyUnsupportedException` → proxy error (not retried); `TlsValidationException` / `HostKeyRejectedException` currently surface as failed attempts with their message and are retried by `:core`'s generic retry until the limit — `:downloads` should treat both as final (see §7).
6. Folder downloads: `engine.list(...)` + `target.child(name)`; local paths through `SafeNames.resolveInside`.
7. Metalink: on a `.meta4`/`.metalink` file, `MetalinkParser.parse` → `MirrorPlan.of(metalink, engines.schemes + setOf("http","https"))`; try `plan.next(failed)` in order; pass `plan.checksumSpec` as the task's expected checksum; show `metalink.rejected` and `plan.skipped`; hand `metaUrls` of type `torrent` to `:torrent`.
8. Then: emulator tests (D-103) against real servers (vsftpd/ProFTPD, OpenSSH, Apache mod_dav/Nextcloud) before any status is raised to Fully Supported; update `:discovery`'s `protocols.csv` rows (adapter id, download/resume status) — owned by the discovery team.

## 7. Known gaps in this increment

- `TlsValidationException` and `HostKeyRejectedException` are not in `:core`'s list of non-retryable errors (`:core` is not edited by this team), so a download that hits them fails only after `maxRetriesPerSegment` quick attempts. No credential is sent in any of those attempts (tested). Proposed `:core` change: treat an exception type marked "final" as a configuration error.
- A file of 0 bytes is reported as "size unknown" by `:core`'s engine (existing HTTP behaviour) for these protocols as well.
- SCP was tested against a test implementation of the scp source side, not OpenSSH's.
- Android: nothing was run on an emulator or device; the module is not yet a dependency of `:app`, so the APK is unchanged.
