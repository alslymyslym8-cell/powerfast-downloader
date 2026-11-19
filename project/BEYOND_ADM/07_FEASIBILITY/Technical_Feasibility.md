# Technical Feasibility — Download Module (fast track, Wave 1)

| Field | Content |
|---|---|
| Phase | 7 — technical feasibility (security part DEFERRED) |
| Owner role | FS (Feasibility team). Not a named deliverable in Deliverables_Map; produced at the caller's request alongside the Android Feasibility Report slot (item 7, UA-10, not written in this fast track) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Decisions treated as decided | D-076 (strategy (b); WebView; Android-first pure Kotlin/JVM core; minSdk 26 / targetSdk 36); D-077 (no Google developer registration); D-078 (OD-1…OD-4, OD-6…OD-8 approved; OD-5 open) |
| Inputs used | `SPIKES/SUMMARY.md` and `SPIKES/DEVICE_SPIKE_REQUESTS.md` (measured JVM results); `research/team7_platform_tech.md` = **T7**; `research/board_C_review.md` = **BC**; `research/board_B_review.md` = **BB**; `research/team5_protocols.md` = **T5**; `research/team6_media_capture.md` = **T6**; `out/build_plan.md` §3, §6, §10 = **BP**; ADR-001…ADR-019; NFR-COMP-01…08; Distribution_Options.md; Legal_Licensing_Review.md |
| Limits | **No measurement was made on an Android phone.** Spike numbers come from a Linux VM (2 vCPU Xeon 2.10 GHz, 8 GB RAM, ext4, OpenJDK 21.0.13, localhost) using JDK HTTP clients because OkHttp could not be fetched (SPIKES/SUMMARY.md). Platform facts are as verified by T7 and Board C from developer.android.com on 2026-11-18. Risk_Register.md does not exist in 07_FEASIBILITY, so the Phase 7 risks are in §5 of this file |

## ملخص عربي

الحكم العام: **ممكن تقنياً بشروط (مؤقت، بانتظار موافقة الراعي)** لوحدة التنزيل في الموجة الأولى. ما قسناه على JVM مشجّع: 55 تنزيلاً من 55 خرجت مطابقة بايتاً ببايت بعد 1,306 عملية قتل للعملية، وتكلفة كتابة نقطة الحفظ 0.53 ms، والتقسيم الديناميكي أسرع بكثير حين تختلف سرعات الاتصالات، والـ HTTP/2 المشترك يضع كل المقاطع على اتصال واحد فيبطئ. لكن لا شيء قيس على هاتف. أكبر المجهولات: التنفيذ في الخلفية (حد 6 ساعات، شروط UIDT، قتلة المصنّعين)، الكتابة على بطاقات SD عبر SAF، ومكتبات torrent و FFmpeg على صفحات 16 KB. الاستخراج الخاص بالمواقع (Extractor Pack) **معلّق** حتى رأي المحامي ونتيجة Spike S4. تكامل debrid **غير مسموح الآن**. والتوزيع ممكن اليوم، لكنه يضعف كثيراً بعد التعميم العالمي لتحقق Google بسبب قرار عدم التسجيل (D-077). الـ spikes التي تحسم كل شيء: S6 و S7 و S8 (الخلفية)، S1 و S19 (التخزين)، S3 (torrent)، S4 و S12 (الـ pack)، S5 (المتصفح)، S11 (FFmpeg)، S17 (الذاكرة)، S9 (العربية).

## 1. Verdict key

| Verdict | Meaning |
|---|---|
| **GO** | Feasible on current evidence; normal engineering risk |
| **GO (conditional)** | Feasible if the named spikes pass; design has a fallback |
| **PENDING** | Cannot be judged until a named spike or counsel answers; no build work before that |
| **NO-GO (now)** | Not to be built in this roadmap without a new decision |

All verdicts are **provisional, sponsor approval pending**.

## 2. Measured evidence (JVM, no phone)

| Spike | Question | Result | What it settles | What it does not |
|---|---|---|---|---|
| S2 (partial) | Byte-correct resume after random kills | 1,306 `kill -9` over 55 downloads (1 MiB–2 GiB): **55/55 SHA-256 identical**, incl. 7 with content changed mid-transfer; checkpoint every 2 s had no measurable cost; re-download per kill median 0.80 s, p90 1.80 s; planted bugs caught (journal-ahead corrupted 6 of 7; no If-Range corrupted 1 of 2) | The write → fdatasync → journal order and If-Range design are correct on ext4 | Real power cuts; phone storage (f2fs/FUSE/SAF); the 10,000-cycle CI target |
| S16 (partial) | Dynamic vs fixed segmentation; HTTP/1.1 vs HTTP/2; SOCKS5 | Dynamic 7.15 s vs fixed 26.44 s at 8 connections with unequal speeds; 1.2–6.5% slower when equal. HTTP/2 shared client put 4 segments on 1 TCP connection (3.85 MB/s) vs HTTP/1.1 four connections (15.09 MB/s). **JDK HttpClient silently ignored the SOCKS proxy (IP leak)**; HttpURLConnection with SOCKS5 auth worked | Dynamic splitting with an equal-speed rule; HTTP/1.1 or pool-per-segment (ADR-003) | OkHttp behaviour on a device; real CDNs |
| X2 | Journal write cost | SQLite WAL synchronous=FULL: 0.53 ms p95, 12.3 KB per checkpoint (8 downloads × 32 segments); rollback journal 1.47 ms | WAL + 2 s cadence (ADR-004) | Phone flash wear and latency |
| X3 | Pre-allocation and sparse files (ext4 stand-in) | 4 GiB sparse 0.001 s; fallocate 0.009 s; zero-fill 6.195 s; 32 writers up to 65 extents sparse vs 18 fallocated | Pre-allocate on ext4-class storage | FAT32/exFAT, SAF, f2fs on phones (S1, S19) |
| X4 | Hierarchical rate limiter | Global cap held 40.00 ± 0.02 MB/s, max-min fair at 0.1 s burst; at 1 s burst one download ran 9.4% over its cap | Small bursts per node (ADR-017) | Torrent integration with one global budget |
| X5 | Captive-portal HTML 200 | 22 injected login pages over 10 downloads: 10/10 files intact | Check for portal HTML before ETag logic | — |
| X6 | Multi-mirror scheduling | 64 MiB, slow mirror first: first-only 12.82 s, round-robin 6.89 s, adaptive 6.29 s | Adaptive mirror scheduling | Real mirrors |

**Seven defects the spikes exposed** (SPIKES/SUMMARY.md) are design requirements, not blockers: shared FileChannel closed by one thread's interrupt; endless retries when length changes and If-Range is ignored; slow-loris defeats a silence-only watchdog (minimum-speed watchdog needed, OD-5 open); no body read timeout in the JDK client; size probe that buffers a whole body; silent version mixing without If-Range; proxy silently bypassed (IP leak).

## 3. Go / no-go per category

| # | Category (Wave 1) | Verdict | Blocking risks | Spikes that settle it | Fallback |
|---|---|---|---|---|---|
| T-1 | **Segmented HTTP engine, resume, journal, retry, rate limit, mirrors** | **GO** (conditional on device confirmation) | Power-cut behaviour; FUSE/SAF write paths; OkHttp proxy/SOCKS5 auth on device | S2 device part, S16 with OkHttp on device, S1 | Ordered or temp-file segments on slow media |
| T-2 | **Background execution** (UIDT, FGS, alarms, boot, OEM killers) | **GO (conditional)** — highest platform risk | `dataSync` capped at 6 h per 24 h at target 35+; UIDT only schedulable while visible and must declare a network constraint (BC C1); boot cannot start `dataSync`; Android 16 quota applies to jobs alongside FGS, UIDT interaction undocumented (BC M12); force-stop cancels alarms (BC M2); OEM killers (Huawei, Xiaomi, OnePlus, Samsung rated 5/5, T7 §1.1) | S6 (UIDT on 4 OEMs; 20 GB screen-off), S7 (FGS in deep Doze; 6 h handoff), S8 (stopped state, swipe-away) | Per-OEM FGS path; one-tap "resume" notification; readiness check-up |
| T-3 | **Storage** (MediaStore, SAF, all-files, SD/OTG) | **GO (conditional)** | SAF/FUSE positional-write cost unmeasured (T7 §2.1 [U]); FAT32 4 GiB limit [K]; exFAT sparse behaviour; MediaStore on secondary volume [U] | S1 (≥ 70% of direct-path throughput [estimate threshold]), S19 | Download to internal temp segments, then concatenate (needs 2× space briefly) |
| T-4 | **Networking** (multi-network, proxy, DNS, HTTP/3) | HTTP/1.1 multi-connection, proxy, DoH: **GO (conditional)**. Wi-Fi + cellular aggregation: **GO (conditional)**. HTTP/3: **PENDING** (optional) | Proxy leak class of defect (S16); UIDT network constraint vs dual-network (BC C1); Cronet network binding [U] | S16 device, S10, S20 | Single network; HTTP/1.1 only |
| T-5 | **Torrent / P2P** (libtorrent via jlibtorrent or libtorrent4j) | **GO (conditional)** | 16 KB page compliance (jlibtorrent states it; libtorrent4j [U]); natives built for API 26 (matches minSdk 26); seeding vs the 6 h cap; memory limiter with browser + torrent | S3, S17 | libtorrent4j if jlibtorrent fails; seeding as opt-in `specialUse` mode (T7 §1.3) |
| T-5b | Other P2P (ed2k, Gnutella, DC++, Soulseek, IPFS node, rsync) | **PENDING / later (R4+)** | Weak or GPL-only libraries; jed2k licence ambiguous; enforcement history (T5 §1, §6) | None in R0; evaluate in R4 | IPFS via HTTP gateways |
| T-6 | **Media/stream acquisition in the core** (generic HLS/DASH sniffing, Media3, DRM refusal) | **GO (conditional)** | Media3 output lands in a cache and needs export (BP §4); own LGPL FFmpeg build with NDK r28+ and 16 KB alignment unproven; codec patents [counsel] | S11 (HLS→MP4, DASH→MP4/MKV, 10 samples), S5 (DRM detection 100% of 10 protected pages) | Media3-only muxing (MP4) without FFmpeg |
| T-7 | **Site-specific extraction — Extractor Pack** (yt-dlp, Python 3.11+; yt-dlp-ejs and PO-token providers excluded 2026-11-18 as access-control circumvention) | **PENDING** | Counsel on separation (Legal_Licensing_Review L1–L3); Chaquopy feasibility unmeasured; pack size per ABI unknown; QuickJS solve time on weak ARM; runtime-updated Python at target 37 [U]; weekly extractor breakage (BP §10 risk 10); legal exposure (Hamburg) | S4, S12; lawyer | Permissive pack (Chaquopy) if counsel rejects GPL separation; youtubedl-android (GPL) pack if Chaquopy fails; no pack at all if counsel advises against shipping site extraction |
| T-8 | **Browser capture** (System WebView, sniffing, hosts-list ad block) | **GO (conditional)** | `shouldInterceptRequest` gives no request bodies; blob/MSE not downloadable as URLs; service workers; WebView process isolation and profile API across versions [U] | S5 (≥ 80% manifest capture on 30 unprotected reference pages) | JS hooks; GeckoView evaluation (not planned under D-076) |
| T-9 | **Remote control** (aria2-compatible JSON-RPC, web UI on the phone) | **GO (conditional)** | Long-running server hits the 6 h cap; `ACCESS_LOCAL_NETWORK` needed at target 37 (target 36 at launch) | S7 | Session-bound server while app visible |
| T-10 | **Cloud drives** (Drive, OneDrive, Dropbox, MEGA, pCloud, rclone) | **GO later (R4)** | OAuth app registration per vendor; F-Droid builds cannot ship registered keys; vendor API terms (T5 §6) | OAuth spike listed in requirements_report §8.3 (not in BP §6) | User-supplied client IDs |
| T-11 | **Debrid / hoster accounts** | **NO-GO (now)** | Legal pressure on Real-Debrid; OD-8 deferral; counsel first (Legal_Restrictions_Report §5). Hoster-link unlocking is EXCLUDED outright (access-control circumvention, 2026-11-18); other debrid rows held for counsel | Counsel | — |
| T-12 | **Vendor cloud/offline download service** | **NO-GO** | Explicit non-goal; server cost (BP §1.4) | — | — |
| T-13 | **Self-update and distribution** | Today: **GO**. After Google's global verification phase: **GO (conditional)** under D-077 | Advanced flow and failing updates (Distribution_Options §4); silent-update conditions [K] | S15 | ADB/advanced-flow help page; revisit D-077 |
| T-14 | **Arabic/RTL UI at targetSdk 36** | **GO (conditional)** | `elegantTextHeight` ignored and Arabic UI font discontinued at target 36; predictive back default; edge-to-edge forced (BC C3) | S9 (30 screens, font scale 200%) | Bundle a tested Arabic font (licence: Legal_Licensing_Review O7) |
| T-15 | **Native libraries and memory** (16 KB pages, Android 17 memory limiter) | **GO (conditional)** | Every `.so` must be 16 KB aligned (NFR-COMP-03); memory limiter kills outliers | S3, S11, S17 (no `MemoryLimiter` kill in 1 h stress on a 4 GB device) | Process separation (ADR-016); low-RAM profile |
| T-16 | **minSdk 26 / targetSdk 36** (D-076) | **GO** | Device base in Yemen UNKNOWN (BC M20); Play Protect old-SDK warning forces yearly raises (BC V70) | Sponsor data | Re-open minSdk if data shows Android 7 share |

**Overall technical verdict: GO WITH CONDITIONS (provisional, sponsor approval pending)** for the Wave 1 download module, with T-7 PENDING and T-11/T-12 NO-GO.

## 4. Spike priority (what to run first)

| Priority | Spikes | Why |
|---|---|---|
| 1 | S6, S7, S8 | Background execution is the product's reliability promise and the least measured area |
| 2 | S1, S19, device part of S2 | Storage correctness and speed on real media |
| 3 | S3, S11, S17 | Native libraries and memory |
| 4 | S5, S9, S16 (device), S15 | Browser capture, Arabic rendering, OkHttp on device, updater |
| 5 | S4, S12 (with counsel) | Extractor Pack (R4), not needed for R1 |
| Suspended | S13 | Registration attempt — purpose removed by D-077 (Distribution_Options C-8) |

All device spikes need the device lab (Cost_Infrastructure_Assessment I-8) and are listed in `SPIKES/DEVICE_SPIKE_REQUESTS.md`.

## 5. Phase 7 risks (07_FEASIBILITY/Risk_Register.md does not exist; recorded here)

Likelihood and impact are the team's judgement [estimate].

| ID | Risk | Likelihood | Impact | Mitigation | Trigger / owner |
|---|---|---|---|---|---|
| FS-R1 | **Unregistered app after Google's global verification phase**: new users need ADB or a one-day advanced flow; updates fail when the flow is off; Play and participating stores unavailable (D-077) | High (date unknown, "2027 and beyond") | Critical for reach | Freeze names and keys now; install-help page; updater failure explanation; sponsor decision point when Google announces the date | Google announcement / sponsor, release manager |
| FS-R2 | **Package-name capture** by a third party registering our package name with their key (priority: most installs, else first) | Medium [estimate] | High | Keep keys ready for fast registration; publish certificate fingerprint; monitor | Clone sightings / release manager |
| FS-R3 | **Background execution fails on OEM devices** (6 h cap, UIDT limits, killers) — unmeasured | High | High | Execution-host layer (ADR-005); readiness check; S6–S8; per-OEM fallback | S6–S8 results / platform engineer |
| FS-R4 | **Counsel rejects GPL separation, or advises against shipping site extraction** | Medium | High | Permissive pack (Chaquopy) with the same contract; core works without pack | Lawyer opinion / architect, sponsor |
| FS-R5 | **Pack certificate check undermines the separation argument** (ADR-009 item 5) and blocks F-Droid distribution of the pack | Medium | Medium | Ask counsel (L2); evaluate user-confirmed binding | Before S12 / architect |
| FS-R6 | **Chaquopy route fails** (size, speed, target-37 Python updates) leaving only the GPL host | Medium | Medium | youtubedl-android in the pack (GPL) | S4 / media engineer |
| FS-R7 | **SAF/FAT32/exFAT write performance or correctness** poor on SD/OTG | High (BP §10 risk 9) | Medium | Temp-segment strategy; pre-flight 4 GiB check | S1, S19 |
| FS-R8 | **Native library not 16 KB-compliant or unmaintained** (libtorrent4j, FFmpeg build) | Medium | Medium | jlibtorrent first; own FFmpeg build script; CI alignment check | S3, S11 |
| FS-R9 | **Proxy leak** class of defect reappears in the production transport | Medium | High (privacy) | Proxy-leak test counting connections at the proxy for every transport (SPIKES proposal) | S16 device |
| FS-R10 | **No device lab reachable** (Firebase Test Lab shuts down 30 Sep 2027; Huawei/Tecno access from Yemen UNKNOWN) | Medium | High (cannot run gates) | Own device set; decide early (Testing_QA_Plan Q-T2) | R0 / QA lead, sponsor |
| FS-R11 | **Vendor de-risking** closes hosting, domain, GitHub or CI accounts | Low to medium | High | Two release providers; repository backups; no single account | Account notice / release manager |
| FS-R12 | **Effort estimates do not fit scope** (498 R1 rows, 1,399 R2 rows) | High | High | Re-estimate at R1 gate from measured rate (DR §5.3) | R1 gate / PM |
| FS-R13 | **Unlicensed bundled data** (ad-block lists, Arabic font) | Medium | Medium | Read licences before R1 (O6, O7) | R1 / Team P |
| FS-R14 | **Entry conditions not met**: Phases 4–6 deliverables (Red Team, Risk Register, innovation review) absent; Phase 7 conclusions may change when they run | Certain | Medium | Re-run Phase 7 after the full baseline (D-075) | Sponsor / PM |

## 6. Consistency with Phases 8–10

| Item | Status |
|---|---|
| Execution hosts, storage back-ends, HTTP/1.1 segments, journal, process model (ADR-001…ADR-006, ADR-016, ADR-017) | Consistent; spikes support them |
| ADR-009 / ADR-010 (pack) | Consistent with D-076; adds counsel question L2 (FS-R5) and a wording fix (Legal_Licensing_Review T-2) |
| ADR-015 (updater) and Release_Strategy | Need D-077 changes (Distribution_Options §8) |
| Dependency_Map S13 / SP-4 / CP-4; Development_Roadmap R0 exit item 4 | Proposed: suspend or narrow S13 (D-077) |
| Testing_QA_Plan device-farm question Q-T2 | Add: Firebase Test Lab shutdown 30 Sep 2027 |
| NFR-PERF-06 (APK < 25 MB proposal) | Consistent only with the pack optional (BC X16) |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- T-7 and T-11 annotated with the circumvention classification; "QuickJS solve time on weak ARM" in T-7 no longer applies to YouTube challenge solving, which is excluded. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.
