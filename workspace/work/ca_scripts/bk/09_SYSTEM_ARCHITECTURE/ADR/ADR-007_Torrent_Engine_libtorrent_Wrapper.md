# ADR-007 — Torrent engine: libtorrent through jlibtorrent (libtorrent4j as fallback), libtorrent 2.0 line or later

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, wrapper and exact version pinned by device spike S3 · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) now carries the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §2.6, §4, §6 S3; T5 lines 23, 37, 50, 53, 167, 173, 265, 392, 415; BB-L §5; BC V42, V43, C6, X8; T1 A531; torrent_apps_apk.md line 432. Limits: exact current versions of both wrappers and the libtorrent version each tracks are UNKNOWN (release pages did not render, T5 line 415). Nothing was built or run.

**ملخص عربي.** نستخدم libtorrent (ترخيص BSD) عبر غلاف Java بترخيص MIT. نفضّل jlibtorrent لأنه يعلن توافق صفحات 16 KB، و libtorrent4j بديل. نشترط سلسلة libtorrent 2.0 أو أحدث لدعم تورنت v2 والهجين. ADM نفسه يستخدم jlibtorrent 1.2.19.0 (سلسلة 1.2). الإصدار الدقيق يُثبَّت بعد اختبار S3 على جهاز 16 KB ومحاكي API 26.

## Context

- libtorrent covers v1, v2 and hybrid torrents, DHT, PEX, LSD, uTP, magnet metadata, web seeds, super-seeding, IP filter, NAT-PMP/UPnP, sequential download; 2.1 enables WebTorrent by default with a warning about attack surface (T5 line 23, 53).
- v2/hybrid (BEP 52) needs libtorrent 2.x (T5 line 50).
- Licences: libtorrent BSD 3-clause; libtorrent4j MIT; jlibtorrent MIT (BB-L; BC V42).
- jlibtorrent states 16 KB-compatible native libraries (BC V43). Minimum SDK: Board C read 24, Board B read natives built for API 26+ (BB-L); both are ≤ our minSdk 26, so the conflict does not affect us.
- libtorrent4j tracks libtorrent master; LibreTorrent 4.1.1 (July 2026) ships on it; its 16 KB status is UNKNOWN (T5 lines 167, 265, 415).
- Competitor engines from APK readings: ADM 14.0.38 ships `libjlibtorrent-1.2.19.0.so` (T1 A531); Flud libtorrent 1.1.13; tTorrent Lite 1.2.17; FDM libtorrent 2.x (torrent_apps_apk.md line 432).

## Options

| Option | For | Against |
|---|---|---|
| **A. jlibtorrent (FrostWire)** | MIT; states 16 KB compliance; maintained by FrostWire; used by ADM | Exact libtorrent line in current release UNKNOWN; FrostWire-specific API |
| B. libtorrent4j | MIT; tracks master (newest features); proven by LibreTorrent 4.1.1 | 16 KB status UNKNOWN; release cadence unclear (T7 §5.4) |
| C. Own JNI binding to libtorrent | Full control of version and features | Large native maintenance; 16 KB duty on us |
| D. Pure-Java engine (e.g. BiglyBT core) | No native code | GPL-2.0 (BB-L) — not usable in closed core |

## Decision

Option A, with B as fallback, decided by S3. Requirements on whichever wrapper is chosen: libtorrent **2.0 line or later** (v2 and hybrid torrents); 16 KB-aligned `.so` for arm64-v8a and armeabi-v7a (x86_64 for emulators); runs on API 26. If S3 shows jlibtorrent's current release is still on the 1.2 line, choose libtorrent4j provided it passes 16 KB; if neither passes, Option C becomes the fallback. WebTorrent disabled by default. The torrent session runs in the main process; its rate limits are set from the global limiter (ADR-017); resume data is saved on the journal tick (ADR-004).

## Consequences

- One native library to keep updated quarterly or on CVE (BP §9.6).
- Seeding on Android 15+ consumes `dataSync` budget (ADR-005).
- IP visibility to peers is disclosed; "only on this network" binding offered as a network rule (A3/A4 FRs, e.g. FR-047, FR-056) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced citing this rule to the excluded full build plan §7.5). Peer and tracker connections take their proxy from `ProxyResolver` (ADR-019); libtorrent's proxy behaviour is UNKNOWN until S3.
- Rate limits come from the shared budget with the 0.1 s burst rule (ADR-017, X4); torrent sharing of the budget is untested (RT-5).

## Risks

| Risk | Mitigation |
|---|---|
| Neither wrapper current on 2.x with 16 KB | Option C budgeted as fallback in roadmap |
| Large torrents (100,000 files) stress UI and DB | Paged file list; TorrentFile table indexed by task (Database_Design) |
| Memory of libtorrent session on 2 GB devices | Session cache limits; measured in PEP §5 |

## Evidence

T5 (team5_protocols.md) lines 23, 50, 53, 167, 173, 265, 392, 415; BB-L §5; BC V42, V43, C6, X8; T1 A531 (ADM APK native library name); torrent_apps_apk.md line 432.

## Revisit when

S3 result; a wrapper publishes a release on the libtorrent 2.1 line with 16 KB notes.
