# Device-test requests for the sponsor / طلبات اختبار على أجهزة حقيقية

Phase: pre-Phase-11 throwaway spikes (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: `/home/claude/out/build_plan.md` §6 (spike table), §3.6, §3.9, §7.2 · Limits: nothing below was run; these are requests.

**ملخص عربي:** هذه الـ spikes لا يمكن تشغيلها على خادم بلا جهاز Android. لكل واحدة فقرة تقول ما نحتاجه منك: الأجهزة، والإعداد، وما يجب قياسه، ومعيار النجاح من خطة البناء. بعضها ليس اختبار جهاز بل عمل إداري أو قانوني (S12 و S13)، وذكرناها حتى لا تُنسى. كما نطلب جزأين من S2 و S16 لم يُمكن اختبارهما على الخادم: قطع الكهرباء الحقيقي، و OkHttp على Android.

Each request: what to run, on which devices, what to record, and the pass criterion copied from build_plan.md §6 (thresholds marked [estimate] there remain estimates).

## S1 — Random-write cost through SAF and FUSE
Needs: one Pixel (Android 14 or later), one Samsung, one Xiaomi; a microSD card formatted FAT32 and another exFAT; a USB-OTG stick. Run a test build that writes one 2 GiB file with 8, 16 and 32 concurrent positional writers (64 KiB chunks) through (a) the app-private direct path, (b) a MediaStore Downloads URI, (c) a SAF tree URI on SD and OTG. Record MB/s including the final sync, and whether `seek`/`position` works on the SAF file descriptor at all. Pass: SAF ≥ 70% of direct-path throughput on the same medium [estimate]. The server-side X3 spike gives the ext4 reference shape only (it measured 1 vs 8 vs 32 writers on a VM disk, not FUSE).

## S2 (device part) — Real power cut and journal durability
The server spike passed 1,000+ `kill -9` cycles and a model-based power-cut check, but a VM cannot cut power, and `kill -9` does not lose the page cache. Needs: one device with removable battery or a dev board, plus one cheap device (Tecno/Infinix or Android Go). Run the spike engine (ported) on a 1–4 GiB download, cut power at random points 50 times (build plan says 50; 200 before every major release), boot, resume, and verify SHA-256. Also run 1,000 `adb shell am kill` / `kill -9` cycles on device. Record: mismatches, data re-downloaded per cut, time from boot to resume, and checkpoint p95 latency on the device's flash (fdatasync on eMMC/UFS is far slower than on the VM). Pass: 50 power cuts with zero byte differences and checkpoint cost ≤ 5% of throughput.

## S3 — Torrent wrapper on 16 KB-page devices
Needs: a Pixel 8 or later with the 16 KB page-size developer option, and an API 26 emulator (an emulator is fine for API 26). Install test builds with jlibtorrent and libtorrent4j; complete a magnet download and a seed. Record: whether the "page-size compatibility" dialog appears, the libtorrent version each wraps, crash logs. Pass: full magnet download on the 16 KB Pixel and API 26 without a compatibility dialog; the newest passing wrapper is chosen.

## S4 — yt-dlp on Android
Needs: one 2 GB-RAM ARM device and one mid-range device. Build both Chaquopy (Python 3.11+) and youtubedl-android variants, with no challenge solver, no PO-token provider and no impersonation component (ADR-010; Circumvention_Exclusions.md; D-082). Extract formats from the 10 reference sites, choosing only sites that serve media without access-control challenges; time extraction; record APK/AAB size per ABI; test whether updating the Python files works with targetSdk 37. Pass: extraction on all 10 sites in ≤ 10 s on the 2 GB device [estimate], sizes recorded for the sponsor. (Reworded 2026-11-18 by the lead: the earlier text asked to time EJS challenge solving, which ADR-010 excludes.)

## S5 — WebView capture limits
Needs: any two devices with current Android System WebView; 30 unprotected reference pages and 10 known DRM pages (list to be agreed). Record what `shouldInterceptRequest` sees, whether service-worker requests arrive, whether blob/MSE streams are visible, whether a separate process and profile isolate incognito, and which DRM signals are reliable. Pass: manifest captured on ≥ 80% of the 30 pages and DRM detected on 100% of the 10.

## S6 — UIDT behaviour across manufacturers
Needs: Pixel, Samsung (One UI), Xiaomi (HyperOS), Huawei (EMUI/HarmonyOS without GMS), Oppo/realme (ColorOS). Run a 20 GB download as a user-initiated data transfer job with the screen off; reboot mid-transfer; toggle Wi-Fi off and on; check Android 16 quota behaviour. Record per manufacturer: completion, job restoration after reboot without opening the app, behaviour on network loss and return. Pass: 20 GB completes screen-off on 4 manufacturers after the readiness check; any failing manufacturer gets the FGS fallback path documented.

## S7 — Foreground service in deep Doze and the 6-hour limit
Needs: one Pixel on Android 15+ and one Samsung. Force deep Doze via adb, no battery exemption; shorten the FGS timeout via adb and run 20 timeouts. Record whether network stays up under FGS in Doze, whether the 6-hour window is sliding or fixed, and whether `onTimeout` is delivered cleanly. Pass: no crash at timeout in 20 attempts; documented answers to both questions.

## S8 — "Stopped" state after swipe-from-Recents
Needs: Xiaomi, Samsung, Huawei. Swipe the app away from Recents during a download; compare with Settings → Force stop; reopen. Record per manufacturer whether swipe equals force stop, and the time to rebuild alarms and jobs after reopening. Pass: alarms and jobs rebuilt within 1 s of opening; a behaviour table per manufacturer.

## S9 — Arabic text at targetSdk 36
Needs: two devices (one Samsung, one Pixel) at font scale 100%, 150%, 200%. Render the 30 sample screens with the candidate bundled Arabic font after `elegantTextHeight` is ignored. Record screenshots and any clipped diacritics or letters. Pass: no clipping on the 30 screens up to 200% font scale.

## S10 — Multi-network binding
Needs: one device with Wi-Fi and a mobile data SIM (and a metered-data budget approved by the sponsor). Run two clients bound to Wi-Fi and cellular inside one UIDT job on the same file. Record per-network throughput alone and together, and confirm with a traffic counter that no bytes leave on a network the policy forbids. Pass: gain ≥ 30% over the weaker network's speed [estimate], no leakage. Note from S16 here: segment-to-connection assignment must be per-network-client, which the spike engine's per-segment-client mode already models.

## S11 — Custom FFmpeg build and Media3 coverage
Needs: a build machine with NDK r28+ (not a phone), then one 16 KB-page device for the alignment check. Build LGPL-only, dynamic, 16 KB-aligned FFmpeg; mux 10 HLS→MP4 and DASH→MP4/MKV samples; list what Media3 covers alone. Pass: 10 samples muxed, alignment check passes, configure line documented. (This could be run on a server with an NDK; the NDK was not available in this workspace.)

## S12 — T3 IPC interface and legal separation (not a device test)
Needs a lawyer's written opinion plus a prototype extractor that talks over public IPC only. Listed for completeness; it cannot be settled by measurement.

## S13 — Developer registration from Yemen (not a device test)
Needs the sponsor's own documents and a USD 25 payment attempt via Play Console or Android Developer Console from his location. Record whether verification succeeds and the path used. Pass: verified account and registered package.

## S15 — Self-update via PackageInstaller
Needs: devices on Android 14, 15, 16 and 17. Install an update from inside the app; record which conditions allow a one-tap or silent update and how it interacts with developer verification and the advanced flow. Pass: at least one-tap update on every version; conditions documented.

## S16 (device part) — OkHttp 5 on Android, real network
The server spike used the JDK HttpClient because Maven Central was refused by the workspace proxy; OkHttp 5 was never run. Needs: one mid-range device on real Wi-Fi to a public test server the team controls (HTTP/1.1 and HTTP/2 endpoints). Run N segments with one shared OkHttpClient versus one client per segment, and capture packets (PCAPdroid or tcpdump on a rooted device). Also test SOCKS5 with username/password through OkHttp's `proxy` + `proxyAuthenticator`/socket factory. Pass: N real TCP connections proven by packet capture toward an HTTP/2 server.

## S17 — Android 17 memory limiter
Needs: one 4 GB-RAM device on Android 17. Run browser + torrent + FFmpeg together for one hour of pressure. Record any `MemoryLimiter` kill and engine PSS/RSS per process. Pass: no kill in one hour; engine memory measured.

## S18 — Baseline of ADM, 1DM, FDM and ADM settings inventory
Needs: one mid-range device, the same Wi-Fi, the same files (served from the team's own server), ADM, 1DM and FDM installed from their official sources. Record speed, CPU, memory, battery and cold start with a repeatable method; list every ADM setting. Pass: measurement table with a repeatable method; signed ADM parity list.

## S19 — Pre-allocation and volumes
Needs: devices with SD and OTG (FAT32 and exFAT). Test `StorageManager.allocateBytes` on public volumes, MediaStore insert on a secondary volume, exFAT positional writes, and files > 4 GiB on FAT32 (must fail cleanly). X3 measured ext4 on a server: sparse `ftruncate` is instant and allocates 0 bytes, `posix_fallocate` of 4 GiB took 0.009 s; these numbers say nothing about FAT32/exFAT or FUSE. Pass: behaviour matrix per combination.

## S20 — Cronet / HttpEngine network binding
Needs: one device on Android 14+ with Wi-Fi and cellular. Bind a Cronet or `HttpEngine` request to a specific `Network`; confirm with a traffic counter which interface carried it. Pass or fail decides whether HTTP/3 can be combined with multi-network.
