# S7 result — Galaxy Tab S7+ (SM-T970), Android 13 — 2026-11-19 06:31–06:46 (15 min)

- Foreground service (dataSync) started once without error; heartbeat every minute for 15 minutes; no crash, no ANR, no timeout (expected: Android 13 has no 6-hour dataSync limit; the timeout part applies to Android 15+).
- **No byte was downloaded.** Every ~2.7 s the request to https://fsn1-speed.hetzner.com/… failed with "unexpected end of stream" (the connection was closed before any response); three attempts at 06:37–06:38 failed with a 15 s connect timeout. Device address 100.120.131.11 (carrier-grade NAT range).
- The same app downloaded normally from the in-app loopback server in S2, so the failure is on the path to this server (network, operator, or this server refusing the client), not in the service.
- The S2 worker was being killed at the same time (exit-info rows); unrelated to S7.

## Findings
1. S7 not yet valid: needs a test URL that works from the sponsor's network, and a run long enough (≥ 6 h on Android 15+ for the timeout part; Doze needs screen off and no charging).
2. Engine/spike finding: the transfer loop retried every 2 s for 15 min with no back-off. The product engine needs exponential back-off with a persistence budget (FR retry budget, ADM ≈ 34 min) — already specified in API_Specifications §2.1c; the spike loop should follow it and log the HTTP protocol and the server's response.
3. Check from the sponsor's browser whether the URL opens; try another server (Cloudflare, OVH). The CI emulator run of S16 (D-100) also tests this URL from a data centre, which separates a network problem from a client problem.
