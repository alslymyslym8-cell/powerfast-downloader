# ADR-019 — Proxy stack: one resolver for every transport, own SOCKS5 handshake, fail closed

Phase 9 · Owner AR, Team K · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1), new ADR (review F-13) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; S16 SOCKS evidence is for JDK clients only; OkHttp untested (ADR-002 OT-2, OT-3)
Inputs: FR-032 (P0, R1: HTTP/HTTPS proxy with authentication, per-download proxy, proxy manager; rows A-0237, A-0246, A-0248), FR-037 (P1, R2: SOCKS5, SOCKS4/4a, per-protocol proxy, PAC, system proxy, bypass list, auth schemes, CONNECT, scoped proxy; rows A-0238 to A-0245, A-0247, FLD-0050, ODM-0085, ODM-0089, ODM-0386); `SPIKES/S16/RESULT.md` "SOCKS5" and point 4; SUMMARY.md defect 7; T7 lines 250, 271, 291; NFR-SAF-02 ("no silent bypass"), NFR-SAF-04, NFR-DATA-01; PS-15 (b). Limits: no proxy was tested with OkHttp, WebView, libtorrent or Cronet; WebView and libtorrent proxy behaviour is UNKNOWN.

**ملخص عربي.** كل اتصال شبكي في التطبيق يأخذ مساره من «محلِّل بروكسي» واحد في وحدة `net`: إعداد التنزيل، ثم ملف الموقع، ثم الإعداد العام، ثم بروكسي النظام، مع قائمة الاستثناء. بروكسي HTTP/HTTPS عبر OkHttp. أما SOCKS5 بالمصادقة فنكتب مصافحته بأنفسنا (RFC 1928/1929) لأن دعم OkHttp له غير مؤكد. القاعدة الأهم من S16: عميل JDK الحديث تجاهل بروكسي SOCKS بصمت واتصل مباشرة، وهذا تسرب لعنوان المستخدم. لذلك أي وسيلة نقل لا تستطيع احترام البروكسي ترفض الطلب ولا تتصل مباشرة أبداً، واختبار يعدّ الاتصالات عند البروكسي لكل وسيلة نقل.

## Context

- **S16 (VM, JDK):** `HttpClient` with a `ProxySelector` returning a SOCKS proxy: request succeeded (206) but the SOCKS server saw 0 connections — a silent bypass. `HttpURLConnection` with a SOCKS proxy and an `Authenticator`: wrong password refused ("SOCKS : authentication failed"); 4 parallel ranges of 64 MiB went through 4 authenticated SOCKS connections, SHA-256 match (S16 "SOCKS5" table). S16 point 4: every transport (OkHttp, Cronet, WebView, torrent) must use the proxy or refuse; a proxy kill-switch test belongs in the test plan.
- OkHttp: per-client proxy and proxy authenticator for HTTP proxies (T7 §3.1 [V]); SOCKS5 username/password through `java.net.Proxy` is weak, a custom socket factory is the usual workaround (T7 line 250, [K]/[U]); open question (T7 line 291).
- Binding to an underlying network bypasses an active VPN (T7 line 271): a privacy warning, off by default.
- Users ask for per-download, per-site and per-protocol proxies, PAC and bypass lists (FR-032, FR-037).

## Options

| Option | For | Against |
|---|---|---|
| A. Each transport configured separately with its library's own proxy support | Least code | Many places to get wrong; S16 shows a library can silently ignore the setting; SOCKS5 auth in OkHttp unknown |
| **B. One `ProxyResolver` in `net`; HTTP(S) proxies through OkHttp's proxy support; SOCKS4/4a/5 through our own socket-level handshake; every transport must use the resolver and refuse when it cannot** | One rule for the whole app; SOCKS5 auth under our control and testable on a JVM; leaks are detectable | Own SOCKS code to maintain; each new transport needs an adapter |
| C. Local forwarding proxy inside the app that all transports point at | One choke point | Extra hop and buffers; still needs each transport to honour it |
| D. Route all app traffic through a VPN service | Covers every socket | Needs VPN permission and a persistent service; conflicts with the user's own VPN; heavy |

## Decision

Option B.

1. **Resolution order:** task proxy → site profile proxy → per-protocol global proxy → global proxy → system proxy (when the user chose "use system proxy"); then the bypass list; PAC scripts in R2 (FR-037). The resolved route is attached to every connection request, including probes, segments, redirects to other hosts, retries, mirror switches, update and filter-list downloads, plug-in fetches and pack requests.
2. **HTTP/HTTPS proxies (R1, FR-032):** OkHttp proxy with proxy authentication (Basic; other schemes per FR-037 in R2); `CONNECT` tunnelling for https.
3. **SOCKS (R2, FR-037):** own SOCKS5 (RFC 1928, username/password RFC 1929) and SOCKS4/4a handshake in `net`, handed to OkHttp as a socket factory; host names are sent to the proxy (remote resolution), so no DNS query leaves the device directly.
4. **Fail closed (SR-7):** a transport that cannot honour the resolved proxy for a request refuses it with PROXY_UNSUPPORTED (task → NEEDS_USER); it never connects directly. This applies to `protocol-ftp/sftp/smb`, `torrent` (libtorrent proxy settings), `browser` (WebView proxy override [K: AndroidX WebKit proxy API not re-read]), `protocol-h3` (Cronet) and the Extractor Pack (the route is passed in the `extract` request; the pack must use it or answer PROXY_UNSUPPORTED; API §3.3).
5. **No JDK `HttpClient`** anywhere in the product (the S16 bypass); Android does not ship it [K], and the rule also covers JVM tests of the core.
6. **Credentials** for proxies are stored in the vault (§9.1, credential type PROXY).
7. **VPN:** binding to a specific network while a VPN is active shows the T7 warning; off by default.

## Consequences

- RT-1 (PEP §6) becomes a release gate: for every transport, connections and DNS queries are counted at the proxy; any direct byte fails the build.
- New error code PROXY_UNSUPPORTED (API §2.1); `Transport.capabilities` reports "honours proxy types".
- Some transports may stay unavailable behind some proxies until their adapter is done; the user is told, not silently bypassed.

## Risks

| Risk | Mitigation |
|---|---|
| OkHttp ignores or mishandles the socket factory for some calls (e.g. redirects, HTTP/2 coalescing) | ADR-002 OT-2, OT-3 |
| WebView proxy override unavailable on some WebView versions | Fail closed for the browser (warning; browser disabled behind that proxy) until S5 shows support |
| libtorrent peer connections leak outside a SOCKS5 proxy | S3 device test with connection counting; fail closed for torrent |
| **Library unavailable** (RT-OBJ-014): the transport chosen in ADR-002 cannot take our socket factory for every call | Fail closed: the request is refused with a reason code; the fallback transport (`HttpURLConnection`, S16 SOCKS5-with-auth path) is used only if OT-3 shows 0 direct connections and 0 direct DNS queries for it |
| Own SOCKS code has protocol bugs | Conformance tests against the spike's own RFC 1928/1929 server method (`_rig/src/Socks5Server.java` as a throwaway reference) and a third-party server |

## Evidence

S16/RESULT.md "SOCKS5" table and "What it means" point 4 (VM, JDK; review claim 52 CONFIRMED); SUMMARY.md defect 7 and "Add a proxy-leak test that counts connections at the proxy for every transport"; T7 §3.1, lines 250, 271, 291; FR-032, FR-037; NFR-SAF-02, NFR-SAF-04, NFR-DATA-01.

## Revisit when

OT-2/OT-3 or RT-1 results arrive; S3 or S5 show a transport that cannot honour proxies; FR-037 is scheduled in detail (R2).

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| RT-OBJ-014 | "Library unavailable" fallback row | Red_Team_Report |
| D-078 | "pending sponsor review" on D-075 replaced | D-078 |
