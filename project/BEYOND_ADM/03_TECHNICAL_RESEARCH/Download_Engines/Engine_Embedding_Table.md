# Engine Embedding Table — which product embeds which engine and version

| Field | Value |
|---|---|
| Phase | 2 Technical Research (Wave 1, download module) |
| Owner role | B-T5 (Deliverables_Map "Engine-embedding table") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Entry condition | Phase 2 needs an approved Tier 1 list; not met (fast track D-075, sponsor review pending) |
| Inputs used | Static APK readings: `team1_adm_android.md` §2A (ADM 14.0.38), `onedm_android_apk.md` (1DM+ 20.0, third-party repackaged copy), `fdm_android_apk.md` (FDM Android 6.36.0), `turbodm_android_apk.md` (Turbo DM 8.05), `torrent_apps_apk.md` (Flud 1.8.3.1, tTorrent Lite 1.8.3). Reports: `team3_desktop.md` (T3), `team4_android.md` (T4), `team5_protocols.md` (T5), `team6_media_capture.md` (T6), `team7_platform_tech.md` (T7). Licences: `board_B_review.md` §5 (BB-L) |
| Limits | APK readings are static (strings, manifests, library names, symbols); nothing was executed. "Confirmed" = read in the APK or a primary source, never tested. Versions are given only where a file name, version string or peer fingerprint shows them; otherwise UNVERSIONED. Report-based rows are only as good as the report's source (column "Basis") |

## ملخص عربي

هذا الجدول يبيّن أي محرك يستخدمه كل منافس وبأي إصدار، كما قرأناه من ملفات APK أو من تقارير الفرق. أبرز ما فيه: ADM يستخدم jlibtorrent 1.2.19.0 للتورنت ولا يحمل FFmpeg؛ و 1DM+ يستخدم OkHttp 5.3.2 و jlibtorrent و ffmpeg-kit؛ و FDM يستخدم libcurl 8.7.1 و libtorrent 2.x و FFmpeg خاصاً به؛ و Turbo لديه عميل HTTP خاص به ولا تورنت ولا FFmpeg؛ و Flud و tTorrent على libtorrent 1.1 و 1.2 بلا دعم BitTorrent v2. لا أحد من تطبيقات Android يستخدم Cronet للتنزيل ولا aria2 إلا تطبيقات مفتوحة المصدر (Aria2App، و Seal و YTDLnis كخيار).

## 1. Android products read from the APK

| App ID | Product and version | HTTP engine | Torrent engine | Media processing | Player | TLS / other natives | Process model | Basis |
|---|---|---|---|---|---|---|---|---|
| AND-001 | ADM 14.0.38 (com.dv.adm; minSdk 26, targetSdk 34) | NOT IDENTIFIED in the reading; Cronet present only inside the Google Mobile Ads SDK | **jlibtorrent 1.2.19.0** (`libjlibtorrent-1.2.19.0.so`, arm64-v8a, armeabi-v7a, x86, x86_64) → libtorrent 1.2 line | **No FFmpeg**; TS → MP4 conversion done in Java code | ExoPlayer only inside AppLovin MAX SDK | Ad and crash SDK natives only (libsentry, AppLovin, Pangle …) | FGS `dataSync` `com.dv.get.Back` | T1 A531, A532, A533, A534, A525, A493 (confirmed from manifest / lib listing) |
| AND-002 | 1DM+ 20.0 (idm.internet.download.manager.plus; minSdk 24, targetSdk 35) — **repackaged copy** | **OkHttp 5.3.2** (`okhttp/5.3.2` user-agent string) with a built-in HttpURLConnection provider, switch `idm_pref_use_real_okhttp_provider` default OkHttp; legacy `com.squareup.okhttp` and `org.apache.http.legacy` also present | **jlibtorrent**, UNVERSIONED (`libjlibtorrent.so`, arm64-v8a, armeabi-v7a) | **ffmpeg-kit** (`libffmpegkit.so`, libavcodec, libavformat, libavfilter, libavdevice, libswresample, libswscale) | androidx.media3 UI classes, `exo_*` strings | Conscrypt/BouncyCastle JSSE hooks | FGS `specialUse` in process `:DownloadService` | ODM-1355, ODM-0133, ODM-1362, ODM-1194, ODM lines 2238–2241, ODM-1300, ODM-1334 (inferred from code strings / confirmed from manifest) |
| AND-006 | FDM Android 6.36.0 (org.freedownloadmanager.fdm; minSdk 28, targetSdk 36; arm64-v8a only) | **libcurl 8.7.1** with **libssh2 1.11.0** and zlib (module `libdownloadswww`: HTTP, HTTPS, FTP, SFTP) | **libtorrent 2.x** (module `libdownloadsbt`, symbols `libtorrent::v2_*`), exact version UNVERSIONED | **Own FFmpeg build** (`libffmpeg.so`, libavformat 62, libmp3lame, dav1d; LGPL; 16 KB link flags) | Qt Multimedia | **OpenSSL 3** (`libssl_3`, `libcrypto_3`); Qt 6 UI | FGS `specialUse` in process `:service`; own modules `libvmsclshared`, `libdownloadsm3u` (HLS), `libdownloadsfragments` | FDM line 64, FDM-0188, FDM-0170, FDM-0154, FDM-0284, FDM-0281, FDM-0282 |
| AND-005 | Turbo DM 8.05 (com.okythoos.android.tdmpro; minSdk 26, targetSdk 34) | **Own client**: subclasses `HttpURLConnection`/`HttpsURLConnection`, own sockets from a `SocketFactory`, `InetAddress.getAllByName`, SNI; hidden selector Native/OkHttp/Custom (default Custom) but **no OkHttp classes in the dex** | **None** | **None** (no HLS merger, muxer or FFmpeg) | Mozilla Android Components media service (browser) | — | FGS `dataSync` `TDMDownloadService`; WorkManager | TDM-0092, TDM line 493, TDM-0133, TDM line 570, TDM-0126 |
| — | Flud 1.8.3.1 (com.delphicoder.flud; targetSdk 29; copy holds x86_64 only) | Volley (third-party SDK list) | **libtorrent 1.1.13** (`libclient.so`, version 1.1.13.0, fingerprint `-LT11D0-`) | — | — | **OpenSSL 1.1.1d** | Service with notification, no FGS type | torrent_apps_apk lines 10, 17, 187, 214, 95 |
| — | tTorrent Lite 1.8.3 (hu.tagsoft.ttorrent.lite; targetSdk 30) | NanoHTTPD (web interface) | **libtorrent 1.2.17** (`libtorrent_wrapper.so`, SWIG; `-LT12H0-`), Boost 1.74 | — | — | **OpenSSL 1.1.1q** | TorrentService, no FGS type; JobService; WorkManager | torrent_apps_apk lines 10, 326, 372, 408, 423 |

## 2. Products from reports (not APK readings)

| App ID / name | Engine(s) | Version where stated | Basis |
|---|---|---|---|
| DSK-001 IDM | Own engine (dynamic segmentation; HTTP/2 improvements in 6.43 build 10) | — | T2 I-001, I-029 |
| DSK-002 JDownloader 2 | Own Java engine | — | T3 line 273 |
| DSK-003 FDM desktop | Proprietary since v5; shared core with Android (`libvmsclshared` seen in the Android APK) | 6.34 (May 2026) "redesigned core" | T3 line 422; FDM line 65 |
| DSK-004 XDM 9 | Own Java engine (ground-up rewrite) | 9 | T3 line 459. Board ruling D-091 (2026-11-18) (3): `xdm-core` is Apache-2.0 up to 9.0.9 and GPL-3.0-or-later with additional terms from the next release (current 9.0.11, 2026-11-15; DSK-004 dossier §19, C1, P-05): not reusable in the closed core; the 9.0.9 snapshot (805ded0) is a counsel question (Counsel_Brief C-33), not a recommendation |
| DSK-005 Motrix v1 | **aria2** + Electron | — | T3 line 218 |
| Rayburst (ex Motrix Next) | **"Aria2 Next"** (maintained aria2 fork adding ED2K and HLS/DASH) + Tauri/Rust | — | T3 line 251 |
| DSK-006 Persepolis | Own engine `persepolis_lib` since 5.0.0; **aria2** before | 5.2.0 (Jul 2025) | T3 line 555 |
| DSK-007 uGet | Own engine plus **aria2** plug-in (multi-source, torrent) chosen by plug-in matching order | 2.2.3 | T3 lines 575, 590 |
| DSK-008 aria2 | Itself | 1.37.0 shipped by packagers | BB contradiction 2 |
| Varia | Front-end for **aria2** and **yt-dlp** | — | T3 line 776 |
| AB Download Manager (Android since 1.8.0) | Own Kotlin engine (Apache-2.0) | 1.10.2 | T4 line 487; T3 line 487 |
| Gopeed (Android APK) | Own **Go core** over FFI with Flutter UI; ed2k since 1.9.3 | 2.0.0 Beta 3 | T4 line 367; T3 line 522 |
| AND-003 Download Navi | Native HTTP(S) engine; **not aria2** (a 2026 list claiming aria2 contradicts the source) | 1.6.2 (Mar 2022) | T4 lines 218, 1416 |
| Aria2App | **aria2** embedded in the app (and Aria2Android runs an aria2 server) | — | T4 line 623 |
| Seal | **youtubedl-android** (yt-dlp + Python); optional **aria2c** | — | T7 §5.1 [V]; T4 line 907 |
| YTDLnis | **youtubedl-android**; swappable Python, FFmpeg, Node/Deno, aria2c packages | 1.9 (package approach) | T4 lines 1037, 1054; T6 line 296 |
| LibreTorrent | **libtorrent4j** | 4.1.1 (28 Jul 2026) | T5 line 167 |
| FrostWire Android | **jlibtorrent** (FrostWire maintains it) | 2.9.4 (Dec 2024) | T5 line 173 |
| qBittorrent (desktop) | **libtorrent 2.1.x** (default from 5.3) + Qt 6 | 5.3.0 (19 Oct 2026) | T5 line 161 |
| Deluge | **libtorrent** + Python | 2.2.0 (28 Apr 2025) | T5 line 163 |
| Transmission | libtransmission (own) | 4.1.3 (30 Jun 2026) | T5 line 162 |
| BiglyBT / BiglyBT Android | Own Java core (Vuze fork) | 1.3.4.3 Android (Oct 2023) | T5 lines 164, 170 |
| youtubedl-android (library) | Python 3.11.10, **FFmpeg 7.0.1**, **aria2 1.37.0** (since 0.17.1); QuickJS since 0.18.1 | 0.18.1 pre-release | T6 line 302 |

## 3. Engine view (who embeds what)

| Engine | Licence (BB-L) | Embedded by (Android, APK-read) | Embedded by (reports) |
|---|---|---|---|
| OkHttp | Apache-2.0 | 1DM+ 20.0 (5.3.2) | Turbo lists it in a hidden selector but does not ship it |
| libcurl | curl licence (MIT-style) | FDM 6.36.0 (8.7.1) | — |
| Cronet | NOT IN BOARD B TABLE | None as a download engine (ADM only inside the ad SDK) | — |
| aria2 | GPL-2.0-or-later + OpenSSL exception | None of the APKs read | Aria2App, Seal and YTDLnis (optional), youtubedl-android (1.37.0), Motrix v1, uGet plug-in, Varia; Rayburst fork |
| libtorrent (direct or own wrapper) | BSD 3-clause | FDM (2.x), Flud (1.1.13), tTorrent Lite (1.2.17) | qBittorrent (2.1.x), Deluge |
| jlibtorrent | MIT | ADM (1.2.19.0), 1DM+ (unversioned) | FrostWire |
| libtorrent4j | MIT | — | LibreTorrent 4.1.1 |
| FFmpeg | LGPL-2.1-or-later default; GPL if GPL parts enabled | FDM (own LGPL build), 1DM+ (via ffmpeg-kit; ffmpeg-kit is "Do not adopt" in BB-L) | youtubedl-android (GPL-3.0 build) |
| yt-dlp | Unlicense (PyInstaller binaries GPLv3+) | None of the APKs read | Seal, YTDLnis via youtubedl-android; Varia |

## 4. Findings

1. **BitTorrent v2 gap in the Android market:** of the five Android torrent engines read, only FDM's is on libtorrent 2.x; ADM (jlibtorrent 1.2.19.0), tTorrent Lite (1.2.17) and Flud (1.1.13) are on 1.x lines, which lack v2/hybrid support (T5 line 50). 1DM+'s jlibtorrent version is unknown.
2. **Out-of-support TLS libraries:** Flud ships OpenSSL 1.1.1d and tTorrent Lite 1.1.1q (torrent_apps_apk line 10). Recorded as fact only; security research is deferred (Research_Standards §25).
3. **Two competitors run the engine in a separate process** (1DM+ `:DownloadService`, FDM `:service`), both as `specialUse` foreground services (see Reliability_Recovery_Specification §9.2).
4. **No Android competitor read embeds aria2 or yt-dlp in a closed app**; both appear only in GPL apps (Aria2App, Seal, YTDLnis), consistent with the licence constraints in BB-L.
5. **ADM has no FFmpeg**: TS → MP4 is done in Java (T1 A532). The ADM-parity bar for HLS output therefore does not require FFmpeg; Media3-first (ADR-011) meets or exceeds it.

## 5. Proposed changes (not applied)

| Target | Change | Evidence |
|---|---|---|
| ADR-007 Context, competitor engine line | Add 1DM+ 20.0 (jlibtorrent, unversioned) and qBittorrent 5.3 (libtorrent 2.1.x) | ODM-1362; T5 line 161 |
| `PROJECT_CONTROL/TECHNOLOGY_REGISTRY` (via `_staging`, not done here) | Record per-competitor engine versions above as evidence for the "maintenance status" field (Research_Standards §13) | This table |

## 6. Not investigated

- HTTP stacks of ADM, Loader Droid, Download Accelerator Plus and IDM (no APK or source read for them).
- Exact libtorrent version inside FDM's `libdownloadsbt` and 1DM+'s `libjlibtorrent.so`.
- Genuine (non-repackaged) 1DM+ build (DT-002).

## Correction log — Board ruling D-091 (2026-11-18)

| Change | Where |
|---|---|
| DSK-004 dossier P-05 applied: XDM row notes the xdm-core licence change and the counsel question C-33 | DSK-004 row |
