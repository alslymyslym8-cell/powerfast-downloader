# Torrent Engine Architecture

| Field | Value |
|---|---|
| Directive | §8.1–§8.4, §4.3, §19.5, §20.3 item 31, §24 item 11 ("torrent functionality remains intact") |
| Decision | D-104 (R1b `:torrent` module), ADR-007 (libtorrent behind a wrapper; Option B chosen by S3), ADR-019 (proxy fail-closed), ADR-017 (one rate-limit budget), D-105 (placement unchanged for torrent; registries and tests added) |
| Builds on | `System_Architecture.md` §8.3 (torrent data flow), §4 module 4; `09_SYSTEM_ARCHITECTURE/ADR/ADR-007_Torrent_Engine_libtorrent_Wrapper.md`; branch doc `docs/S3_Torrent_Wrapper.md` (r1b-torrent, a1aa6aa) |
| Code | `:torrent` on `r1b-torrent` (CI run 44460843661, green): TorrentApi, logic (magnet, priorities, seeding rules, paths, proxy plans, tracker rules, resume record, piece map), Compose add dialog and details tabs |
| Registries | `MASTER_PROTOCOL_REGISTRY.csv` PRT-025/026/027/079–086 (BitTorrent v1, v2/hybrid, WebTorrent, magnet, DHT, PEX, LSD, web seeds, trackerless, UDP and HTTP trackers), `MASTER_MANIFEST_REGISTRY.csv` (BitTorrent metainfo), adapter ADP "Torrent session engine" |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED. Logic is JVM-tested; **no libtorrent transfer has run in any test** |

**ملخص عربي.** محرك التورنت مبني على libtorrent 2.1.0.0 عبر libtorrent4j 2.1.0-38 (MIT) الذي يدعم v1 وv2 والهجين، وقد قيست محاذاة 16 KB في CI. المنطق المختبر حالياً: تحليل روابط magnet بأنواعها، الأولويات، قواعد البذر (يتوقف البذر على بيانات الجوال افتراضياً)، إبقاء أسماء الملفات داخل مجلد الحفظ، ورفض أي اتصال مباشر إذا تعذّر البروكسي. لم يُشغَّل بعدُ أي تنزيل فعلي عبر libtorrent ولا DHT ولا PEX؛ هذه حالات الاختبار المقترحة TC-01200…TC-01211.

## 1. Directive coverage map

| Directive item | Component | Feature rows | State |
|---|---|---|---|
| §8.1 v1, v2, hybrid, magnet, .torrent, multi-file | libtorrent 2.1 line; MagnetLink parser | A-0293, A-0294, A-0299, A-0343 | magnet v1/v2/hybrid parsing *implemented* (TorrentLogicTest); transfer untested |
| §8.2 DHT, PEX, LSD, trackers, UDP/HTTP trackers, web seeds, trackerless | libtorrent session settings | A-0306, A-0309, A-0310, A-0314, A-0316, A-0302 | design; tracker rules (UDP dropped behind a proxy, WebTorrent always dropped) *implemented* |
| §8.3 selective files, priorities, sequential, priority order, play while downloading, per-torrent and global limits, seeding rules, peer/tracker inspection, piece map, verification, resume, queue, storage | wrapper + rules + UI | A-0343, A-0345, A-0347, A-0349, A-0112, A-0114, A-0380, A-0382, A-0392, ADM-0149, A-0352, A-0048, A-0370, A-0357 | priority mapping, tri-state folder selection, 10,000-file search/sort, seeding limits and actions, resume record round trip, piece-map downsampling *implemented*; play-while-downloading R2a |
| §8.4 proxy, proxy auth, DNS-leak prevention, IPv6, diagnostics, routing policy, no silent direct fallback | proxy plan (SOCKS5 / HTTP with `proxy_peer_connections`, `proxy_tracker_connections`, `proxy_hostnames`; DHT, LSD, uTP, UPnP/NAT-PMP, incoming and UDP trackers off behind a proxy; unsupported proxy types refused, session not created) | A-0331, A-0237, A-0330, N-066; NFR-PRIV-08 | rules *implemented* ("behind a proxy nothing can leave directly"); libtorrent's real routing not yet verified by connection counting (RT-1, device) |
| §8.4 conservative default seeding, especially on mobile data | seeding rules | A-0380, A-0382; proposed S-0149 | *implemented* ("metered network stops by default, not when the user forced seeding") |

## 2. Data flow (System_Architecture §8.3, unchanged)

`capture` receives `magnet:` or a `.torrent` → confirmation sheet → metadata-only add for magnets → file list with names sanitised one by one (TC-01148; `hostile paths stay inside the save folder`) → host per ADR-005 (UIDT when user-started on 14+, FGS otherwise) → rate limits from the hierarchical limiter so HTTP and torrent share one budget (ADR-017) → resume data saved on every state change and checkpoint tick → piece hashing is the verification step → seeding per ratio/time limits; long unattended seeding only as an opt-in `specialUse` mode after S7.

## 3. Engine choice (from `docs/S3_Torrent_Wrapper.md`, branch r1b-torrent)

libtorrent4j 2.1.0-38 (MIT) on libtorrent 2.1.0.0 (BSD-3-Clause; LICENSE read verbatim for both, SRC-01022, SRC-01024 in `SOURCE_REGISTRY_staging_D105.csv`), natives built for API 24 with NDK r28c; 2.1.0-39 rejected because it requires API 28 (minSdk is 26). 16 KB alignment measured in CI: arm64-v8a and x86_64 PASS, armeabi-v7a 4 KB (32-bit). jlibtorrent (MIT) remains the documented fallback.

## 4. Security and privacy rules

Announce URLs of private trackers carry passkeys: never logged (redaction, S-0156). Peer IDs and client identity are the app's own (spoofing is class (a) EXCLUDED, A-0342). WebTorrent off by default (libtorrent 2.1 attack-surface warning, SA §8.3). Torrent upload counts against the same data budget as downloads (NFR-DATA-06).

## 5. Tests

Logic: 30 JVM test functions (TorrentLogicTest). Functional, proposed: TC-01200…TC-01211 (§19.5 v1, v2, hybrid, magnet, multi-file, selective, DHT, PEX, resume after kill, piece verification, proxy routing with packet capture, interrupted connections) and TC-01169 (protocol conformance with a local swarm), plus existing TC-01148 (name containment). Device steps of S3 still open: 16 KB-page device or emulator, API 26 emulator, legal reference torrents.
