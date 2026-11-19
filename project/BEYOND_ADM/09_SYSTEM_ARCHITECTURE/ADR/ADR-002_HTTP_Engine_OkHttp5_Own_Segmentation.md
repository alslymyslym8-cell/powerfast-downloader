# ADR-002 — HTTP engine: own segmentation on OkHttp 5 (versus Cronet, libcurl, aria2)

Phase 9 · Owner AR, Team K · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; S16 INCONCLUSIVE; **OkHttp behaviour untested** (rests on documentation until tests OT-1 to OT-6 run)
Inputs: BP §3.9, §4; T7 §3.1–3.5; BC V39, V40, V41, C7; BB-L §5; T3 lines 144–154; SPIKES/SUMMARY.md, S2/RESULT.md, S16/RESULT.md, X6/RESULT.md; review F-4, F-5. Limits: no throughput comparison between the options was measured; no Android run; **no OkHttp code ran in any spike** (Maven Central refused by the workspace proxy, HTTP 403; the spikes used the JDK `HttpClient` and `HttpURLConnection`).

**ملخص عربي.** نبني منطق التقسيم والاستئناف بأنفسنا فوق OkHttp 5 (ترخيص Apache-2.0)، لأنه يعطي تحكماً كاملاً في الـ sockets والـ DNS لكل شبكة. تصحيح مهم: OkHttp لم يُجرَّب في أي spike، لأن تنزيله من Maven Central رُفض؛ كل القياسات كانت بعملاء JDK. لذلك سلوك OkHttp (عدد الاتصالات لكل مقطع، SOCKS5 بالمصادقة، تسرب البروكسي، مهلة قراءة الجسم) غير مختبر، وأضفنا ستة اختبارات له (OT-1 إلى OT-6). Cronet يبقى مساراً اختيارياً لاحقاً لـ HTTP/3. libcurl مرفوض للنواة بسبب كلفة JNI وإدارة TLS. aria2 مرفوض لأنه GPL ولا يدعم التقسيم الديناميكي.

## Context

- Segmentation, resume and scheduling are the product's core intellectual property and must not be GPL-encumbered (T7 §3.3 item 1; W1 closed core).
- The engine must bind sockets and DNS to a specific `Network` (Wi-Fi or cellular), honour per-download proxies without any bypass (ADR-019), and expose per-connection metrics.
- OkHttp: Apache-2.0, no HTTP/3; latest version seen in the README 5.5.1 (BC V39, C7); minimum Android API 21. `SPIKES/_deps/pom.xml` only declares an OkHttp dependency; it was never fetched and **no OkHttp code ran in any spike** (S2/RESULT.md "Setup"; SUMMARY.md). Correction round 1 removed an earlier sentence that said otherwise (review F-5).
- What the spikes did measure, with JDK clients on a Linux VM (S16/RESULT.md): one shared HTTP/2 client multiplexed 4 segments on 1 TCP connection; a client per segment gave real connections; the JDK `HttpClient` silently ignored a SOCKS proxy; `HttpURLConnection` with SOCKS5 user/password worked. S2 found that the JDK `HttpClient` has no body read timeout (S2 defect 4). These are facts about the JDK clients only.
- Cronet: HTTP/1.1, HTTP/2, HTTP/3, Brotli; BSD 3-clause (BC V40); `cronet-transport-for-okhttp` bypasses OkHttp interceptors, caching, retries, auth; proxies and pinning must be set on the Cronet engine (T7 §3.1 [V]).
- aria2: GPL-2.0-or-later with OpenSSL exception (BB-L); HTTP(S), FTP, SFTP, BitTorrent, Metalink, JSON-RPC; Android build scripts (T7 §3.1); no dynamic IDM-style splitting [K] (T7 §3.2).

## Options

| Option | For | Against | Licence |
|---|---|---|---|
| **A. Own engine on OkHttp 5** | Socket control (per-`Network` socket factory and DNS), interceptors, proxy selector and authenticators, DoH module, event listener, read timeout (all documented, T7 §3.1; untested here); small; mature | No HTTP/3; HTTP/2 multiplexing defeats naive segmentation (handled by ADR-003); we write and maintain the engine; behaviour not yet tested by us | Apache-2.0 |
| B. Cronet (embedded or platform `HttpEngine`) as main transport | HTTP/3, QUIC migration, Brotli | About 5 MB per ABI embedded [K]; limited per-socket control; per-request network binding UNKNOWN (S20); OkHttp bridge loses features | BSD 3-clause |
| C. libcurl through JNI | Protocol breadth; HTTP/3 via ngtcp2/quiche; shareable with a native desktop core. **Feasible on Android:** FDM Android 6.36.0 ships libcurl 8.7.1 with libssh2 (Engine_Design_Studies conclusion 3; FDM APK reading, class D per D-079) | Rejected for ownership cost, not infeasibility: own TLS stack and CA store to maintain; JNI; network binding through socket callback; 16 KB alignment duty | curl (MIT-style) |
| D. Embedded aria2 process | Segmentation, Metalink, BitTorrent, mirrors exist | GPL; closed core cannot link it; separate executable needs counsel; no IDM-style dynamic split; process management on Android 10+ | GPL-2.0-or-later |

## Decision

Option A, conditional on tests OT-1 to OT-6 below. `protocol-http` wraps OkHttp 5 (pin the newest stable at build time; 5.5.1 was the newest seen on 2026-11-18). `engine-core` owns segmentation, resume, response classification, watchdog, retry, mirror scheduling and rate limiting; OkHttp is only the transport. Transport rules from the spikes (System_Architecture §10.3):

1. Segments never share one HTTP/2 client (SR-10; ADR-003).
2. Every call has a body read timeout; the engine's minimum-speed watchdog sits on top of it (SR-3, SR-4; API §2.1).
3. The probe streams and returns after headers; no body is buffered whole (SR-5).
4. Every connection takes its route from `ProxyResolver` (ADR-019); if OkHttp cannot honour the resolved proxy for a request, the request is refused, never sent direct (SR-7).
5. Calls are cancelled by closing them, never by interrupting threads that also write files (SR-1).
6. Mirrors (FR-015, R2): adaptive choice with demotion, as X6 measured (adaptive 6.29 s vs round-robin 6.89 s vs first-only 12.82 s); the scheduler learns whether a mirror limits per connection or per host, and keeps per-mirror validators before mixing bytes (SR-13).

Cronet becomes `protocol-h3`, optional and later, for single-stream transfers to hosts advertising `h3`, never through the OkHttp bridge. aria2 is available only as a T3 companion for users who want it (BP §3.12), never in the core. FTP, SFTP and SMB use Apache Commons Net, sshj and smbj behind the same `Transport` interface (BP §4; licences BB-L).

## Required OkHttp tests (new in correction round 1)

The JDK results do not transfer to OkHttp. These tests decide whether Option A stands. Each uses the method of the named spike; each runs on a JVM once OkHttp can be fetched (needs the sponsor's ruling on the scope of D-076 (c), review F-12) and again on a device (DEVICE_SPIKE_REQUESTS S16 device part).

| ID | Test | Pass | Method from |
|---|---|---|---|
| OT-1 | N segments → N TCP connections, (a) with HTTP/1.1 forced on segment calls toward an HTTP/2-capable server, (b) with a separate connection pool per segment toward an HTTP/2-only server | Connections counted at the server (and by packet capture on the device) equal N (+1 probe) | S16 HTTP/2 table |
| OT-2 | SOCKS5 with username/password through our socket factory (ADR-019); wrong password | All bytes through the proxy, connections counted at the proxy; wrong password refused with an error | S16 SOCKS5 table |
| OT-3 | Proxy bypass: proxy set for probe, segments, redirects to another host, DNS, retries | 0 connections and 0 DNS queries direct; any unsupported case refuses | S16 SOCKS T1; RT-1 |
| OT-4 | Read timeout and watchdog: silent server; slow-loris (1 byte every 2 s) | Silence ends the call at the read timeout; slow-loris is ended by the engine's speed floor | S2 defects 3, 4 |
| OT-5 | Streaming probe against a server that ignores `Range` and sends a 2 GiB 200 | Memory stays bounded; call closed or adopted after headers | S2 defect 5 |
| OT-6 | Cancelling calls while file writes and syncs are in progress | No closed file channel; no corrupted file (SHA-256) | S2 defect 1 |

## Consequences

- We own a significant engine; quality depends on the fault-injection test rig (BP §7.1) that already exists in throwaway form (`SPIKES/_rig/src/FaultServer.java`).
- One HTTP stack for all features (browser cookies hand-in, pack-returned URLs, update downloads), one place for TLS policy and one route for proxies.
- No HTTP/3 in the first releases.
- Until OT-1 to OT-6 pass, every statement about OkHttp behaviour in Phase 9 documents is documentation-based only.

## Risks

| Risk | Mitigation |
|---|---|
| OkHttp behaves differently from the JDK clients measured (pooling across segments, SOCKS5 auth, timeouts) | OT-1 to OT-6 before Phase 11 freezes the transport; `Transport` interface allows a change |
| SOCKS5 with username/password through OkHttp's own path is UNKNOWN (T7 line 250, [K]/[U]) | Own SOCKS5 handshake in `net` (ADR-019); OT-2 |
| A transport silently bypasses the proxy (seen with JDK `HttpClient`, S16) | ADR-019 fail-closed rule; OT-3 and RT-1 for every transport |
| OkHttp changes API or adds HTTP/3 | Transport behind interface; upgrade with regression suite |
| HTTP/2-only or HTTP/3-only origins | HTTP/2-only: connection pool per segment (ADR-003; S16: 5 connections, 13.08 MB/s vs 1 connection, 3.85 MB/s, JDK); HTTP/3-only: single stream through `protocol-h3` when added |
| Engine bugs cause data corruption | ADR-004 journal and block ledger; property-based kill/resume tests |
| **Library unavailable** (RT-OBJ-014): OkHttp 5 cannot be fetched or fails OT-1/OT-3 | Fallback order, all behind the `Transport` interface: (1) `HttpURLConnection` per segment — the S16 spike's SOCKS5-with-auth path that worked; no HTTP/2; (2) Cronet/HttpEngine lane (S20). JDK `HttpClient` is excluded (silent SOCKS bypass, S16). OT-1…OT-6 run on the JVM as soon as the dependency can be fetched (R0 exit, Development_Roadmap §4.0) |

## Evidence

T7 §3.1 [V] (OkHttp changelog, Cronet docs, cronet-transport-for-okhttp README, aria2 README, IDM segmentation page); T7 §3.2 option table; T7 line 250 [K]/[U]; BC V39–V41; BB-L §5; S16/RESULT.md (INCONCLUSIVE: HTTP/2 and SOCKS tables, JDK clients, VM); S2/RESULT.md "Setup" (OkHttp refused, HTTP 403) and defects 1, 3, 4, 5; X6/RESULT.md (mirror policies); SUMMARY.md.

## Revisit when

OT-1 to OT-6 results arrive (any failure of OT-1 or OT-3 reopens this ADR); S20 shows Cronet binds per network; OkHttp ships HTTP/3.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-12 | Option C wording: libcurl is feasible on Android (FDM ships it) and rejected for ownership cost. Feature row A-0221 "embedded libcurl engine" (P1 R2, FR-350) conflicts with this decision; proposed for Phase 8: mark it satisfied-by-alternative or P2 (Download_Engine_Specification P-4). Not edited here (Phase 8 file) | Engine_Design_Studies §conclusions 3; Phases_1_7 review C-12 |
| RT-OBJ-014 | "Library unavailable" fallback row added | Red_Team_Report |
| D-078 | "pending sponsor review" on D-075 replaced | D-078 |

## Correction log — Board ruling D-091 (2026-11-18) (Chief Architect note, recorded by PR)

| Change | Where |
|---|---|
| DSK-004 dossier P-05: `xdm-core` ≥ 9.0.10 is GPL-3.0-or-later with additional terms, so no XDM engine code can enter the closed core; the Apache-2.0 snapshot at 9.0.9 (805ded0) is a counsel question (Counsel_Brief C-33), not an option this ADR adopts. The decision (own segmentation on OkHttp 5) is unchanged | Evidence |
