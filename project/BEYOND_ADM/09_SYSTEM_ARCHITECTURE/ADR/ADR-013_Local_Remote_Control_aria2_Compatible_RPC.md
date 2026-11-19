# ADR-013 — Local remote-control API: aria2-compatible JSON-RPC subset, off by default, token mandatory

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §3.2 module 15; NFR-SAF-02; T3 lines 144–154, 809, 896; T5 rows 81, 186, 188; BC V17 (`ACCESS_LOCAL_NETWORK` at target 37); FDM APK (`fdm://remote_control`, FDM-0116). Limits: no compatibility test against AriaNg or other clients was done.

**ملخص عربي.** نقدم خادماً محلياً اختيارياً يتكلم بروتوكول JSON-RPC المتوافق مع aria2، لأنه المعيار الفعلي وتستخدمه واجهات جاهزة مثل AriaNg. مغلق افتراضياً، ومربوط بـ localhost افتراضياً، ويحتاج token إلزامياً. الاتصال من الشبكة المحلية اختيار صريح من المستخدم.

## Context

- aria2's RPC (JSON-RPC over HTTP and WebSocket, XML-RPC) is off by default, uses `token:SECRET`, has 36 methods; Gopeed users ask for aria2-compatible RPC; "aria2 is the de-facto standard" (T3 lines 144–154, 809).
- Transmission and qBittorrent have their own remote APIs (T5 rows 81, 188).
- FDM Android pairs remote control through `fdm://remote_control/?id=…&password=…` (FDM-0116).
- Target 37 introduces `ACCESS_LOCAL_NETWORK` (BC V17).

## Options

| Option | For | Against |
|---|---|---|
| **A. aria2-compatible JSON-RPC subset (+ WebSocket notifications) and a small REST layer** | Existing clients (AriaNg, browser extensions) work; documented standard | aria2 semantics (GID, options) must be mapped; some methods not applicable |
| B. Transmission-compatible RPC | Torrent remotes work | Poor fit for HTTP downloads |
| C. Own REST only | Clean design | No existing clients |
| D. No local API | No exposure | Loses automation and desktop control use cases |

## Decision

Option A. Supported subset listed in API_Specifications §5. Defaults (NFR-SAF-02: off by default, authenticated, LAN-bound only on request): server off; bound to loopback; random port chosen at enable time; a 128-bit-or-longer secret token generated and shown once, passed as `token:SECRET` like aria2 (T3 line 146); LAN binding only after explicit user action, with a warning. TLS for LAN mode is optional and uses a self-generated certificate whose fingerprint is shown (aria2 also offers TLS for RPC, T3 line 147). The separate "add-only" LAN token and the failed-token back-off were removed in correction round 1 (System_Architecture §9.7 item 7) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping the "add-only" token and the back-off). Outgoing webhooks (PRD R2) are specified in API §5.4. Requests run through the same `capture` validation as intents; added downloads appear in the queue with origin "RPC". The server runs only while a host lease exists (the app is visible or a job/FGS is active), because network requests outside a valid lifecycle fail on Android 15 (BC M3).

## Consequences

- A GID mapping table is needed (Database_Design §4.9).
- When the app is in the background without a host, the RPC is unreachable; documented.

## Risks

| Risk | Mitigation |
|---|---|
| Exposure on a shared Wi-Fi | Loopback default; mandatory token; LAN opt-in with warning; optional TLS |
| Clients rely on unsupported methods | Return aria2-style "method not found"; publish subset |

## Evidence

T3 (team3_desktop.md) lines 144–154, 809, 896; T5 rows 81, 186, 188; FDM-0116 (`fdm_android_apk.md` line 243); BC V17; NFR-SAF-02.

## Revisit when

Phase 8 assigns priority; compatibility testing with AriaNg.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| DSK-008 | Consistent with the aria2 1.37.0 manual (token auth, 2 MiB request cap); no change | DSK-008 dossier §24 |
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
