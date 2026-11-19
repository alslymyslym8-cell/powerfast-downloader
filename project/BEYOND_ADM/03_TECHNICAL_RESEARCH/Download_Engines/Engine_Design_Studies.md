# Engine Design Studies — OkHttp, Cronet, libcurl, aria2, libtorrent wrappers, yt-dlp

| Field | Value |
|---|---|
| Phase | 2 Technical Research (Wave 1, download module), research layer under ADR-002 (HTTP engine), ADR-003, ADR-007 (torrent), ADR-009/ADR-010 (extractor pack) |
| Owner role | Team K (Deliverables_Map "Engine design studies") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Entry condition | Phase 2 needs an approved Tier 1 list; not met (fast track D-075, sponsor review pending) |
| Inputs used | Licences: **`board_B_review.md` §5 only** (BB-L), as instructed; capability and maintenance: `team7_platform_tech.md` (T7) §3, §5; `team5_protocols.md` (T5); `team6_media_capture.md` (T6); `team3_desktop.md` (T3) §1.1; `board_C_review.md` (BC) V39–V46, M5, M10, M19 for versions and platform facts (not for licences); APK readings (Engine_Embedding_Table.md); SPIKES S16, S2; ADR-002, ADR-003, ADR-007, ADR-010 |
| Limits | No engine was built or run here. No OkHttp, Cronet, libcurl, aria2, libtorrent or yt-dlp code ran in any spike (S16 and S2 used JDK clients; Maven Central was refused). Versions are "newest seen" on the date read; release pages for the torrent wrappers did not render (T5 line 415). Licence facts are restricted to the Board B table; where Board B has no row, the licence is marked NOT IN BOARD B TABLE |

## ملخص عربي

قارنّا ست تقنيات تنزيل: OkHttp و Cronet و libcurl و aria2 ومكتبة libtorrent بغلافيها (libtorrent4j و jlibtorrent) و yt-dlp، من حيث القدرات والترخيص الموثّق (من جدول المجلس B فقط) والملاءمة لـ Android والصيانة. النتيجة تؤكد قرارات المعمارية: OkHttp (Apache-2.0) ناقلاً لمحرك نكتبه بأنفسنا، و Cronet مساراً لاحقاً لـ HTTP/3 (ترخيصه غير مذكور في جدول المجلس B، والمجلس C أكده BSD)، و libcurl مرفوض للنواة رغم أن FDM يثبت أنه يعمل على Android، و aria2 مرفوض لأنه GPL ولا يقسّم ديناميكياً، و libtorrent (BSD) عبر غلاف MIT، و yt-dlp (Unlicense) داخل حزمة منفصلة. لا شيء من هذا جُرِّب فعلياً بعد؛ أهم اختبار مفقود هو سلوك OkHttp نفسه (OT-1 إلى OT-6).

## 1. Requirements the engines are judged against

Derived from `Download_Engine_Specification.md` (ES-nn) and the Phase 9 transport rules (System_Architecture §10.3):

| Code | Requirement | Source |
|---|---|---|
| Q1 | Real separate TCP connections per segment, or per-segment pools (no single shared HTTP/2 connection) | ES-03.1; SR-10; S16 |
| Q2 | Dynamic IDM-style splitting under our control | ES-02.1; ADR-003 |
| Q3 | Body read timeout on every read; cancellation by closing, not by thread interrupt | ES-05.4; SR-1, SR-4 |
| Q4 | Streaming probe (headers first, no buffered body) | ES-01.1; SR-5 |
| Q5 | Every socket and DNS lookup bindable to a chosen Android `Network` | ES-13.3; T7 §3.3 item 6 |
| Q6 | Proxy honoured or refused; SOCKS5 with username/password | ES-14.1; SR-7; S16 |
| Q7 | HTTP/1.1, HTTP/2; HTTP/3 optional later | ES-16; A-0152, A-0153 |
| Q8 | Licence compatible with a closed core (licence strategy b, D-076) | BB-L; ADR-009 |
| Q9 | 16 KB page-size native libraries where native code exists; minSdk 26 | BC V21, M10; NFR-COMP-01, -03 |
| Q10 | Maintained: recent release, active project | Research_Standards §13 |

## 2. HTTP transports

### 2.1 Comparison

| Criterion | OkHttp 5 | Cronet (embedded or platform `HttpEngine`) | libcurl via JNI |
|---|---|---|---|
| Protocols | HTTP/1.1, HTTP/2; no HTTP/3, QUIC or ECH in the changelog (T7 §3.1 [V]; BC V39) | HTTP/1.1, HTTP/2, HTTP/3 over QUIC, Brotli, caching, priorities (T7 §3.1 [V]) | Very wide list incl. FTP(S), SFTP/SCP (libssh2), SMB, Gopher, IMAP, MQTT…; HTTP/3 via ngtcp2 (non-experimental) or quiche (experimental) (T5 rows 103, 123, 162) |
| Q1 segment connections | Mechanism expected (pool per client); **untested** (ADR-002 OT-1) | Per-socket control limited (T7 §3.2) | Easy-handle per segment; untested here |
| Q2 dynamic splitting | Ours, above the transport | Ours, above the transport | Ours, above the transport |
| Q3 timeouts and cancel | `readTimeout` documented (S2 defect 4 note); behaviour untested (OT-4, OT-6) | Delayed cancellation through the OkHttp bridge (T7 §3.1 [V]) | Low-speed limit and timeouts are native options [K]; JNI cancellation design needed |
| Q5 network binding | Per-`Network` socket factory and DNS (T7 §3.3 item 6) [K] | Per-request binding UNKNOWN; spike S20 | Through a socket-open callback (T7 §3.2) |
| Q6 proxy | Proxy selector and authenticators; SOCKS5 username/password weak in `java.net.Proxy`, custom socket factory usual (T7 §3.1 [K]/[U]); untested (OT-2, OT-3) | Proxies must be set on the Cronet engine; the OkHttp bridge bypasses OkHttp interceptors, retries, auth and caching (T7 §3.1 [V]) | Rich proxy support incl. SOCKS5 auth [K] |
| Size | Small (T7 §3.2) | About 5 MB+ per ABI when embedded [K]; zero if the platform `HttpEngine` (Android 14+) [K] is used | Native library plus our own TLS stack and CA store |
| Q9 native duty | None (JVM) | Native when embedded: 16 KB alignment duty (T7 §3.4) | Native: per-ABI builds, 16 KB alignment, own TLS (T7 §3.2) |
| Q8 licence (BB-L) | **Apache-2.0** ("OkHttp … Apache-2.0, LICENSE files, Usable") | **NOT IN BOARD B TABLE** (Board C V40 read BSD 3-clause from the Chromium LICENSE; not used here as the licence source) | **curl licence (MIT-style)** ("curl / libcurl … COPYING, Usable") |
| Q10 maintenance | Changelog newest entry 5.3.1 (2025-11-16) when Team 7 read it; README names 5.5.1 (BC V39); minimum API 21 | Chromium project; release cadence not recorded here | curl 8.23.1 man page cited by the requirements rows (R- rows, `baseline_master.csv`); FDM ships libcurl 8.7.1 |
| In competitors | 1DM+ 20.0: OkHttp 5.3.2 with an HttpURLConnection fallback switch (ODM-1355, ODM-0133) | ADM: only inside the AdMob SDK (T1 A533) | FDM Android 6.36.0: libcurl 8.7.1 + libssh2 1.11.0 + OpenSSL 3 (FDM-0188) |

### 2.2 Findings

1. **OkHttp fits every requirement on paper and is the only option with pure-JVM socket and DNS control** (Q5) and no native duty (Q9). Its one hard gap is HTTP/3 (Q7, P2 rows A-0153, R-0027). The decisive gap is evidence: none of Q1, Q3, Q4, Q6 has been tested with OkHttp. The S16 finding that the JDK `HttpClient` bypassed a SOCKS proxy without an error is a JDK fact only; it shows why OT-3 must run for OkHttp before the transport is frozen (ADR-002 "Revisit when").
2. **1DM+ is the market precedent for OkHttp 5 on Android in a download manager** (OkHttp 5.3.2; ODM-1355). Its switch back to HttpURLConnection (ODM-0133) suggests the developer kept a fallback path; why is UNKNOWN. Caveat: the copy read is a third-party repackage (ODM line 6).
3. **Cronet suits a single-stream HTTP/3 lane, not the segmented core**: proxies and network binding live outside OkHttp's control, and binding per request is UNKNOWN (S20). Using the platform `HttpEngine` on Android 14+ avoids the 5 MB per ABI [K] but leaves Android 8–13 without HTTP/3.
4. **libcurl is proven on Android by FDM** (libcurl 8.7.1 with libssh2 and OpenSSL 3, one native module for HTTP/FTP/SFTP; FDM-0188, FDM line 64). That weakens one argument against it (feasibility) but not the others: own TLS stack and CA store to patch, JNI, per-ABI 16 KB builds, network binding by callback (T7 §3.2). ADR-002's rejection for the core stands. FDM's design is a useful reference for protocol breadth (FTP/SFTP in one stack) if Commons Net/sshj/smbj (ADR-002) prove weak.
5. **Licence:** all three are usable in a closed core by the Board B table, with Cronet's licence not in that table (see §6 item 1).

## 3. aria2

| Criterion | Fact | Source |
|---|---|---|
| Capability | HTTP(S), FTP, SFTP, BitTorrent, Metalink 3/4 with chunk checksums, multi-source, JSON-RPC; 197 documented options | T7 §3.1 [V]; T3 §1.1 |
| Splitting | Fixed split (`--split`, `--min-split-size`, piece selectors); no IDM-style dynamic split [K] | T3 lines 54–57; T7 §3.2 |
| Connection ceiling | `--max-connection-per-server` compiled ceiling 16; open issue with 33 reactions | T3 line 50 |
| Missing (user demand) | SOCKS proxy support (open issue, 108 reactions), HLS, MEGA, ed2k | T3 line 862 |
| Android fit | Ships Android build scripts (NDK r21e, static c-ares/OpenSSL/expat/zlib/libssh2); Android 10+ only allows executing binaries packaged as native libraries [K]; process management needed | T7 §3.1 [V], §3.2 |
| Licence (BB-L) | **GPL-2.0-or-later + OpenSSL exception** — "Not linkable; separate-process use needs counsel" | BB-L |
| Maintenance | README states a monthly release policy; packagers still ship 1.37.0; "New release?" is a top issue (29 reactions) | BB contradiction 2; T3 line 22 |
| In competitors | Aria2App embeds aria2 (GPL-3.0 app); Seal and YTDLnis offer aria2c as an optional external downloader; youtubedl-android bundles aria2 1.37.0 | T4 lines 623, 907, 1037; T6 line 302 |

Findings: aria2 fails Q2, Q6 (no SOCKS) and Q8 for a closed core. It remains valuable as (a) the **reference specification** for engine options (most A1 rows with aria2 as source map to aria2 flags; Download_Engine_Specification §2) and (b) the **RPC compatibility target** (ADR-013). Its rows A-0043 and A-0220 are correctly BLOCKED.

## 4. libtorrent and its Java wrappers

| Criterion | libtorrent (arvidn) | libtorrent4j | jlibtorrent (FrostWire) |
|---|---|---|---|
| Capability | 2.1: v1, v2, hybrid, DHT, PEX, LSD, uTP, magnet, web seeds, super-seeding, IP filter, NAT-PMP/PCP/UPnP, sequential, share mode, WebTorrent on by default with an attack-surface warning (T5 line 23); v2/hybrid need 2.x (T5 line 50) | Tracks libtorrent master (T7 §5.1 [V]) | Exact libtorrent line of the current release UNKNOWN (ADR-007; T5 line 415) |
| Licence (BB-L) | **BSD 3-clause** | **MIT** | **MIT** ("natives built for API 26+") |
| Android fit | Native C++ | ABIs armeabi-v7a, arm64-v8a, x86, x86_64; **16 KB status UNKNOWN** (T7 §5.1, §5.5) | States 16 KB-compatible native libraries (BC V43, M10); natives for API 26+ (BB-L) vs min SDK 24 (BC V43): both ≤ our minSdk 26 |
| Maintenance | Active (2.1 line) | Release cadence unclear from the repo page (T7 §5.4); LibreTorrent 4.1.1 (28 Jul 2026) ships on it (T5 line 167) | FrostWire maintains it; README carries 2026 copyright and 16 KB notes (T5 line 392); FrostWire Android 2.9.4, Dec 2024 (T5 line 173) |
| In competitors | Flud 1.1.13; tTorrent Lite 1.2.17; FDM 2.x (own build) | LibreTorrent (GPL app) | ADM 14.0.38 (`libjlibtorrent-1.2.19.0.so`), 1DM+ 20.0 (unversioned `libjlibtorrent.so`) |

Findings:
1. **Every Android competitor except FDM ships a libtorrent line without BitTorrent v2** (1.1.13, 1.2.17, jlibtorrent 1.2.19.0 in ADM; torrent_apps_apk line 10, 432). v2/hybrid support (A4 rows, T5 row 14) is therefore a parity-plus feature that requires the 2.x line, as ADR-007 already demands.
2. The choice between wrappers hinges on two unknowns that only S3 can settle: which libtorrent line jlibtorrent's current release wraps, and whether libtorrent4j ships 16 KB-aligned libraries. ADR-007's ordering (jlibtorrent first because it states 16 KB compliance, libtorrent4j as fallback) is consistent with the evidence.
3. Both wrappers are MIT over BSD: usable in the closed core (BB-L), with attribution and the bundled Boost/OpenSSL notices [K] (T7 §5.2).

## 5. yt-dlp and its Android runtimes

| Criterion | yt-dlp | youtubedl-android | Chaquopy (+ QuickJS-NG) |
|---|---|---|---|
| Role | Extractor for media sites; self-update essential because sites break weekly (T6 A03) | Wrapper: bundled Python, yt-dlp, optional FFmpeg and aria2c; runtime update call (T7 §5.1 [V]) | Python runtime in Android via Gradle; yt-dlp integration effort UNVERIFIED (T6 line 314) |
| Licence (BB-L) | **Unlicense** (PyInstaller binaries GPLv3+); yt-dlp-ejs **Unlicense bundling MIT/ISC parts** | **GPL-3.0** — "Not usable" (its FFmpeg build is GPL-3.0 too) | **MIT** — "Usable (route to run yt-dlp without the GPL wrapper)"; QuickJS-NG / Deno **MIT** |
| Requirements | Python 3.11+ (BC V45); YouTube needs yt-dlp-ejs plus Deno, Node or QuickJS since 2025.11.12; only Deno on by default; old QuickJS builds can take minutes (T6 lines 19, 105) | Python 3.11.10, FFmpeg 7.0.1, aria2 1.37.0 since 0.17.1; 16 KB since 0.18.0; QuickJS since 0.18.1; needs `extractNativeLibs=true` (T6 line 302; BC V44) | Python version and size per ABI: to be measured (S4) |
| Android fit | Runtime-updated Python files conflict with target-34/37 read-only loading rules for DEX and (target 37) native code; Python source updates inside the pack only (BC M5; ADR-010) | Proven in Seal and YTDLnis (GPL apps) (T7 §5.1) | Unproven for yt-dlp |
| Maintenance | Very active (weekly site fixes) | 0.18.1 pre-release adds QuickJS (T6 line 302) | "Active (version not shown)" (T6 line 314) |

Findings: the evidence supports ADR-010 (Chaquopy target, youtubedl-android fallback) and ADR-009 (pack over IPC): yt-dlp itself is permissive, and only the wrapper forces GPL. The binding unknowns are all S4 measurements: pack size per ABI, EJS solve time on a 2 GB device with QuickJS-NG, and update behaviour at target 37.

## 6. Conclusions and proposed changes (not applied)

| # | Conclusion | Effect on Phases 8–10 |
|---|---|---|
| 1 | Cronet has no row in the Board B licence table; ADR-002 cites Board C V40 (BSD 3-clause) | Proposed: add Cronet (and cronet-transport-for-okhttp, Apache-2.0 per T7 §3.1, also not in BB-L) to the Board B table / `TECHNOLOGY_REGISTRY` before `protocol-h3` is scheduled |
| 2 | OkHttp remains the right transport; every behavioural claim about it is still documentation-only | No change; OT-1…OT-6 stay the gate (ADR-002) |
| 3 | libcurl works on Android (FDM) | Proposed: ADR-002 Option C "Against" column should say "feasible (FDM ships libcurl 8.7.1 with libssh2), rejected for TLS-stack ownership, JNI and network binding" instead of implying infeasibility; FR-350 A-0221 see Engine Specification P-4 |
| 4 | aria2 is the option reference and RPC target, not an engine | No change |
| 5 | Only FDM among Android competitors ships libtorrent 2.x | Proposed: ADR-007 Context to state that v2/hybrid support is ahead of ADM, 1DM+, Flud and tTorrent (all 1.x lines) |
| 6 | yt-dlp runtime decision waits on S4 | No change |

## 7. Not investigated

- Current release numbers and dates of jlibtorrent and libtorrent4j (release pages did not render).
- OkHttp HTTP/3 roadmap as of November 2026 (T7 §3.5 [U]).
- Cronet per-request network binding (S20).
- Size of an LGPL FFmpeg build and of the Chaquopy pack per ABI (S4, S11).

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- The yt-dlp-ejs and JavaScript-runtime facts in the yt-dlp comparison (rows "Licence" and "Requirements") stay as research record only: the challenge solver is classed restricted or infeasible (B-0278 EXCLUDED) and is not shipped in the Extractor Pack (ADR-010 as corrected). Register `07_FEASIBILITY/Circumvention_Exclusions.md`.
