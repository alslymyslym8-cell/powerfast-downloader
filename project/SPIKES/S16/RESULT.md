# S16 — Segmentation strategy, HTTP/1.1 vs HTTP/2, SOCKS5 / التقسيم وHTTP/2 و SOCKS5

Phase: pre-Phase-11 throwaway spike (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: `/home/claude/out/build_plan.md` §3.9 (points 2, 4, 5, 10), §6 (S16 row) · Limits: **measured on a server workspace (Linux VM, localhost), not an Android phone or a real network.** The JDK HttpClient was used because OkHttp could not be fetched (Maven Central refused by the proxy). Neither `tc`/netem (kernel built without `CONFIG_NET_SCH_NETEM`) nor tcpdump was available, so throttling and latency are in-server and connection counts come from `/proc/net/tcp`.

**ملخص عربي:** قارنّا اتصالاً واحداً، ومقاطع ثابتة، وتقسيماً ديناميكياً بأسلوب IDM على خادم محلي يخنق كل اتصال. حين تكون الاتصالات متساوية السرعة، المقاطع الثابتة والديناميكية متقاربتان. حين تختلف سرعات الاتصالات كثيراً، التقسيم الديناميكي بثمانية اتصالات أنهى الملف في 7.15 ثانية (وسيط) مقابل 26.44 ثانية للمقاطع الثابتة. في HTTP/2 يجمع عميل JDK الواحد كل الطلبات على اتصال TCP واحد، فلا يفيد التقسيم. عميل مستقل لكل مقطع يعطي اتصالات حقيقية متعددة. عميل JDK الحديث يتجاهل بروكسي SOCKS بصمت ويتصل مباشرة، وهذا تسرب خصوصية. أما HttpURLConnection فيعمل عبر SOCKS5 بمصادقة. الحكم: غير حاسم لأن OkHttp لم يُختبر.

## Question (build_plan.md §6, S16)
Force HTTP/1.1, or one connection pool per segment? Does SOCKS5 with authentication work? What is the state of HTTP/3 in OkHttp? Plus (task brief) dynamic vs fixed vs single segmentation.
Criterion: PASS = N real TCP connections proven by packet capture toward an HTTP/2 server.

## Setup
| Item | Value |
|---|---|
| Machine | Linux VM, kernel 6.18.44, 2 vCPU Xeon @ 2.10 GHz, 8 GB RAM |
| JDK / client | OpenJDK 21.0.13, `java.net.http.HttpClient`; `HttpURLConnection` for SOCKS |
| HTTP/1.1 server | `_rig/src/FaultServer.java` (no faults), per-connection rate via `?rate=`, `latencyMs=50` before each response, optional per-connection jitter and global link cap |
| HTTP/2 server | `_rig/h2server.py`: own server on Python 3.13 + `h2` 4.4.1 (from PyPI, in an isolated venv), TLS with ALPN `h2`, self-signed cert, **4 MB/s cap per TCP connection** |
| SOCKS5 server | `_rig/src/Socks5Server.java`: own RFC 1928 CONNECT + RFC 1929 username/password server |
| Driver | `S16/bench.py` (samples ESTABLISHED client sockets to the server port every 50 ms from `/proc/net/tcp`), `S16/run_s16.sh`, `_rig/src/SocksTest.java` |
| Downloader | `_rig/src/Seg.java`: `mode=single|fixed|dynamic`, `http=1.1|2`, `perSegClient=true` = a separate HttpClient (own pool) per worker. Dynamic = start with one segment; each free worker halves the largest remaining active segment; min segment 1 MiB. |
| File size | 48 MiB (HTTP/1.1 scenarios), 32 MiB (HTTP/2 scenarios); every run verified by SHA-256 |

Scenarios: **U** uniform, 2 MB/s per connection, 50 ms latency. **H** heterogeneous: each connection gets 4 MB/s × U(0.25, 1), with a 12 MB/s global "link" cap. **V** very heterogeneous: 4 MB/s × U(0.05, 1), no link cap. 3 repetitions each.

## Raw numbers
`s16_runs.csv` (57 rows), `socks_results.csv`, `socks_raw_output.txt`.

### Completion time (measured, seconds, median of 3 [min–max]; all 57 runs SHA-256 MATCH)
| Mode | U (uniform) | H (mixed + 12 MB/s link) | V (very mixed) |
|---|---|---|---|
| single | 25.39 [25.36–25.41] | 28.56 [20.94–47.89] | — |
| fixed 4 | 6.51 [6.50–6.52] | 6.84 [6.66–12.64] | 7.18 [6.84–30.93] |
| dynamic 4 | 6.59 [6.58–6.64] | 6.16 [5.79–6.41] | 7.93 [7.64–9.07] |
| fixed 8 | 3.38 [3.36–3.41] | 6.21 [6.13–6.29] | 26.44 [15.51–29.04] |
| dynamic 8 | 3.60 [3.60–3.60] | 5.29 [4.49–5.46] | 7.15 [4.57–7.74] |

Observed TCP connections = the connection count in every HTTP/1.1 run (1, 4 or 8).

### HTTP/2 vs HTTP/1.1 (measured, 32 MiB, server caps each TCP connection at 4 MB/s)
| Scenario | Median s [min–max] | Median MB/s | Max concurrent TCP connections seen |
|---|---|---|---|
| HTTP/2, single segment | 8.71 [8.68–8.74] | 3.85 | 1 |
| HTTP/2, 4 fixed segments, one shared HttpClient | 8.71 [8.70–8.72] | 3.85 | **1** (4 streams multiplexed) |
| HTTP/2, 4 fixed segments, one HttpClient per segment | 2.56 [2.50–2.58] | 13.08 | **5** (4 + probe connection) |
| HTTP/2, dynamic 4, one HttpClient per segment | 2.55 [2.50–2.60] | 13.14 | 5 |
| HTTP/1.1, 4 fixed segments, one shared HttpClient (Java server) | 2.22 [2.19–2.25] | 15.09 | 4 |

The h2 server logged 36 TLS accepts, all negotiating ALPN `h2`.

### SOCKS5 (measured; local SOCKS5 server with username/password)
| Test | Result |
|---|---|
| JDK `HttpClient` + `ProxySelector` returning a SOCKS proxy | **Request succeeded (206) but went direct.** The SOCKS server saw 0 connections. Silent proxy bypass. |
| `HttpURLConnection` + `Proxy(SOCKS)` + `Authenticator`, wrong password | Refused: `SocketException: SOCKS : authentication failed` (server: 1 auth failure) |
| `HttpURLConnection` + `Proxy(SOCKS)` + `Authenticator`, 4 parallel ranges of 64 MiB | 4 × 206, 0.540 s, 124.2 MB/s, 4 authenticated SOCKS connections, SHA-256 MATCH |

## Verdict
- HTTP/2 multiplexing (one shared client → 1 TCP connection) vs a pool per segment (N+1 TCP connections): **shown** at socket level, toward a real HTTP/2 (ALPN h2) server. Forcing HTTP/1.1 also gives N connections.
- Dynamic vs fixed: dynamic wins only when connection speeds differ. With uniform connections it cost +1.2% (4 conns) and +6.5% (8 conns), from split overhead (the split connection closes, a new one opens after 50 ms latency). With mixed speeds it saved 9.9% (4 conns) and 14.8% (8 conns) in H and 73% at 8 connections (V: 7.15 s vs 26.44 s), because fixed segments wait for their slowest connection. Exception: in V at 4 connections, dynamic had a worse median (7.93 s vs 7.18 s) but no long tail (max 9.07 s vs 30.93 s). Three repetitions is a small sample; the tail behaviour is the robust signal.
- SOCKS5 with auth: works with the classic JDK socket stack. **Does not work with the JDK HttpClient**, which bypasses the proxy without an error.
- HTTP/3 in OkHttp: **NOT INVESTIGATED** (no access to OkHttp or its release notes from here; one web search found nothing authoritative).
- **Overall: INCONCLUSIVE.** The mechanism questions are answered for the JDK client, but the criterion targets OkHttp on Android with a real packet capture, and neither was available.

## What it means for the architecture
1. §3.9 point 2 is confirmed in principle: one shared HTTP/2 client collapses N segments onto one TCP connection, so per-connection limits and one congestion window apply. The engine needs either HTTP/1.1 for segmented transfers or a separate connection pool per segment. Both gave N real connections here. Prefer a pool per segment when the host is HTTP/2-only. Verify that OkHttp behaves the same (device request S16).
2. §3.9 point 4 (dynamic IDM-style split) is justified for real networks where connections differ, which is the common case. Add the work-stealing and slow-connection detection the plan mentions: the fixed-8 tail in V shows what one 0.2 MB/s connection does.
3. Split cost is real on uniform links: about 50 ms of latency per new connection plus a dropped connection. A minimum segment size (1 MiB here) and a "split only if the remaining time is longer than about 2 × RTT" rule are worth keeping.
4. **Proxy leakage is a real defect class.** A client stack that ignores a configured SOCKS proxy without an error leaks the user's IP. The product must test that every transport (OkHttp, Cronet, WebView, torrent) either uses the proxy or refuses. A "proxy kill-switch" test belongs in §7.1.
5. The JDK numbers do not transfer to Android. Localhost has no loss and no real RTT, and netem was unavailable, so the HTTP/2 head-of-line and loss effects were not measured.
