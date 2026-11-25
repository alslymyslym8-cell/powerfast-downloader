# S3 — Torrent wrapper spike answer (ADR-007), R1b :torrent

Date 2026-11-19 · Sponsor ruling D-104 (build R1b now) · Directive D-105 §8 (torrent engine) · Branch `r1b-torrent`

**ملخص عربي.** اخترنا libtorrent4j الإصدار 2.1.0-38 (ترخيص MIT) المبني على libtorrent 2.1.0.0 (ترخيص BSD-3) مع NDK r28c وحد أدنى API 24، فهو يدعم تورنت v2 والهجين. الإصدار الأحدث 2.1.0-39 يتطلب API 28 فلا يناسب minSdk 26. قاس CI محاذاة 16 KB: مكتبات arm64-v8a و x86_64 محاذاة 16384 بايت (نجاح)، و armeabi-v7a محاذاة 4096 (مسموح لأن شرط 16 KB يخص 64-بت فقط). مع البروكسي: SOCKS5 و HTTP (مع أو بدون مصادقة) فقط، وتُعطَّل كل الطرق التي قد تتسرب مباشرة (DHT و LSD و uTP ومتتبعات UDP و WebTorrent ومصادر الويب والاتصالات الواردة و UPnP)؛ أي بروكسي آخر يُرفض ولا يبدأ المحرك. لم يُختبر التسرب على جهاز بعد.

## Answer

| Item | Result | Evidence |
|---|---|---|
| Wrapper chosen | **libtorrent4j** (Option B of ADR-007) | ADR-007 decision rule: use libtorrent4j if it passes 16 KB (it does, below). Published on Maven Central, so CI resolves it with no extra repository; jlibtorrent (Option A) is distributed by FrostWire outside Maven Central. |
| Version | **2.1.0-38** (2025-09-14) | `gradle/libs.versions.toml`; release list on libraries.io (2.1.0-39 on 2026-02-07 is the newest) |
| Why not 2.1.0-39 | Its changelog says "minimum supported Android API >= 28"; our minSdk is 26 (D-094). 2.1.0-38 builds its natives with `aarch64-linux-android24-clang++` (API 24) | libtorrent4j `changelog.txt`; `swig/config/android-*-config.jam` at tags v2.1.0-38 and v2.1.0-39 |
| libtorrent line | **2.1.0.0** (libtorrent master, submodule commit a01469c8) → v1, v2 and hybrid torrents (BEP 52) | `include/libtorrent/version.hpp` at that commit: `LIBTORRENT_VERSION "2.1.0.0"`. Shown at run time in `EngineStatus.libtorrentVersion` (`LibTorrent.version()`) |
| NDK | r28c (16 KB page alignment by default for 64-bit) | `.github/workflows/android.yml` at v2.1.0-38 |
| Licence | libtorrent4j MIT ("The MIT License" in its POM); libtorrent BSD-3-Clause; bundled OpenSSL 3.5 Apache-2.0; Boost BSL-1.0 (header code) | CI licence job `checkLicense` passes with `:torrent` included (allow-list unchanged) |
| ABIs | arm64-v8a, armeabi-v7a, x86_64 (artifacts `libtorrent4j-android-arm64`, `-arm`, `-x86_64`); x86 not shipped | `torrent/build.gradle.kts` |
| 16 KB alignment (measured in CI) | arm64-v8a `libtorrent4j.so`: PT_LOAD align 16384, stored, zip offset 16 KB aligned — **PASS**. x86_64: 16384 — **PASS**. armeabi-v7a: 4096 — reported as WARN (32-bit; Android's 16 KB rule covers 64-bit ABIs). `zipalign -c -P 16` on the APK: Verification successful | CI step "16 KB check of the torrent native libraries", runs 44459503535 and 44460302632 (https://github.com/alslymyslym8-cell/powerfast-downloader/actions/runs/44460302632): `torrent/scripts/check_so_alignment.py` on `torrent-debug-androidTest.apk` |
| API 26 | Natives target API 24 ≤ 26; module `minSdk = 26` builds. Not yet run on an API 26 emulator or phone | Device test pending (below) |

How the 16 KB check reaches the native code: `:app` does not depend on `:torrent` yet, so CI builds `:torrent:assembleDebugAndroidTest` — an APK that contains the library and its dependencies, including the three `libtorrent4j.so` files — and checks it with `zipalign -c -P 16` and with an ELF program-header reader (fails the build when a 64-bit library has PT_LOAD alignment < 16384 or is stored unaligned). When the lead adds `:torrent` to `:app`, the existing APK check covers it as well.

## Proxy behaviour (ADR-019, SR-7 fail-closed) — design, not yet measured on a device

| Configured proxy (`Settings.proxy`) | Torrent engine |
|---|---|
| none | Direct session per the user's switches |
| `socks5://[user:pass@]host:port` (or `socks5h`) | libtorrent `proxy_type` socks5 / socks5_pw; `proxy_peer_connections`, `proxy_tracker_connections`, `proxy_hostnames` = true (host names resolved by the proxy, no local DNS for trackers) |
| `http://[user:pass@]host:port` | libtorrent `proxy_type` http / http_pw (CONNECT for peers), same three flags |
| `socks4`, `socks4a`, `https://` (TLS to the proxy), anything else, or an unparsable value | **Refused**: the session is not created, `EngineStatus.state = REFUSED`, error `PROXY_UNSUPPORTED` with a message that points to the fix. Nothing connects directly. |

Behind any accepted proxy, everything that libtorrent cannot route through it, or that could reveal the device on the local network, is turned off: DHT, LSD, uTP (in and out), UPnP / NAT-PMP, incoming connections, UDP trackers (removed from every torrent and magnet), WebTorrent `ws://`/`wss://` trackers (always removed — WebTorrent off by default, ADR-007), web seeds (removed from params and from the handle before the torrent is released from its paused add state). After the session starts the engine reads the live settings back; if any proxy-critical key differs, it stops the session and reports REFUSED. Changing the proxy rebuilds the session, so no socket of the old route survives. There is no "temporary direct" path anywhere.

Remaining risk (stated, not hidden): libtorrent's own claim that every TCP peer connection, HTTP tracker request and host-name lookup goes through the proxy is not yet verified by connection counting. RT-1 (PEP §6) must run on a device: SOCKS5 server that counts connections + a packet capture on the device's interface; 0 direct packets to peers, trackers or DNS. Until then the proxy mode is "designed fail-closed, unmeasured".

IPv6: a direct session listens on `0.0.0.0` and `[::]`; peers on IPv6 are used when the network offers it. Behind a proxy, all peer connections (IPv4 and IPv6 targets) go to the proxy; the listen socket stays but incoming connections are refused. With "use only the current network" the session binds to that interface name (`listen_interfaces` / `outgoing_interfaces`), which bypasses an active VPN — the setting says so and is off by default.

## Device tests still needed before the R1b freeze

1. S3 on a 16 KB-page device (Pixel 8+ with 16 KB mode, or Android 15+ 16 KB emulator) and on an API 26 emulator: load `libtorrent4j.so`, start the session, download a legal reference torrent (single and multi-file, v1, v2-only and hybrid), FR-046 A-0292.
2. RT-1 proxy leak test for torrent (above).
3. kill -9 suite for fast resume (FR-048 A-0354).
4. RT-5: HTTP + torrent sharing the ADR-017 budget.

## D-105 §8 coverage in this increment

| D-105 §8 item | Status in `:torrent` |
|---|---|
| v1, v2, hybrid, magnet, .torrent, multi-file | Built (libtorrent 2.1; magnet parser accepts `urn:btih` hex/base32 and `urn:btmh`; Info tab shows v1/v2 hashes). Device-tested: no |
| DHT, PEX, LSD, trackers, UDP + HTTP(S) trackers, web seeds, trackerless | Built (switches; PEX per torrent flag; HTTPS trackers validated, `validate_https_trackers`, `ssrf_mitigation`); trackerless via DHT/PEX/LSD |
| Selective files, priorities, sequential, priority order | Built (file tree, 4 priorities, sequential flag) |
| Download while playing | Partial: sequential download only; first/last-piece priority and a streaming reader are R2 (A-0348, A-0349) |
| Per-torrent and global limits | Built (per torrent handle limits; global from settings and the ADR-017 budget hook) |
| Seeding rules, conservative on mobile data | Built: seeding stops on a metered network by default; ratio 2.0 / 60 min (artboard defaults), limit action stop/remove/remove with files; "seeding off" pauses on the finished alert |
| Peer / tracker inspection, piece map | Built (Peers, Trackers, Pieces tabs) |
| Verification | libtorrent piece hashes; Force check (A-0352) |
| Resume after interruption | Built: resume data on every state change, on `checkpoint()` (journal tick) and at stop; atomic file replace; restored at start |
| Queue management | Built: libtorrent auto-management with `active_downloads`, `dont_count_slow_torrents = false` |
| Storage management | Partial: app-specific storage while active, published to Download/PowerFast (MediaStore 29+); double space while seeding on 29+; SAF / SD card targets are R2 (A-0359) |
| Proxy, proxy authentication, DNS-leak prevention, routing policies, no silent direct fallback | Built as above; unmeasured on a device |
| IPv6 considerations | Documented above; no IPv6-specific setting in R1b |
| Connection diagnostics | Partial: `EngineStatus` (state, error, rates, DHT nodes, libtorrent version), per-tracker message; swarm diagnostics view is R3 (A-0393) |
