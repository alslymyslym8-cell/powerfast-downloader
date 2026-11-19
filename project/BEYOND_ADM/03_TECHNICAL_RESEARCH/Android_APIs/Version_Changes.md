# Android API paper — Version changes, target-SDK rules and distribution constraints

| Field | Value |
|---|---|
| Phase | 2 — Technical research (fast track D-075, download module only) |
| Owner role | Team I (Android platform), with UA-10 (Deliverables_Map "Android API papers") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/research/team7_platform_tech.md` §1, §4, §5, §6, §8 (T7); `/home/claude/research/board_C_review.md` V15–V22, V26–V38, V43, V44, V70, C3, C4, M2–M9, M16, M17 (BC; **Board C corrections win**); `00_GOVERNANCE/Decision_Log.md` D-076, D-077, D-078; `09_SYSTEM_ARCHITECTURE/System_Architecture.md` AD9, AD10, AD14 (SA); ADR-005, ADR-007, ADR-010, ADR-011, ADR-015; `13_ROADMAP/Release_Strategy.md`, `Dependency_Map.md` (read for consistency only); `SPIKES/DEVICE_SPIKE_REQUESTS.md` S3, S9, S13, S15 |
| Limits | Documentation only. Developer-verification facts come from Google's guides and FAQ as read by Team 7 and Board C; what has happened on devices since 30 Sep 2026 is UNKNOWN (T7 §4.1). Android 18 behaviour is UNKNOWN. Tags as in the other papers: [V] / [K] / [U]. Not legal advice. No code. |

**ملخص عربي.** هذه الورقة تجمع ما يتغيّر بين Android 12 و 17 ويمس مدير التنزيل، وقواعد اختيار targetSdk، وشرط محاذاة المكتبات الأصلية لصفحات 16 KB، والتحقق من هوية المطوّر. قرار صاحب المشروع D-077: لن نسجّل كمطوّر لدى Google الآن. النتيجة: اليوم يعمل التثبيت المباشر خارج البرازيل وإندونيسيا وسنغافورة وتايلاند وخارج المتاجر السبعة المشاركة. لكن بعد التطبيق العالمي («2027 وما بعدها») سيحتاج كل مستخدم على جهاز معتمد إما ADB أو «المسار المتقدم»: تفعيل وضع المطوّر، وتأكيد عدم وجود من يوجّهه، وإعادة التشغيل، وانتظار يوم كامل، ثم تأكيد ببصمة أو رمز. وإذا لم يُفعَّل هذا المسار تفشل التحديثات. هذا يمس المحدِّث الذاتي (ADR-015) وحزمة الاستخراج المنفصلة (ADR-009)، ونقترح تعديل خطة الإصدار وخارطة الطريق لأنها ما زالت تفترض التسجيل (S13).

---

## 1. Per-version changes that touch a download manager

"All apps" means the change applies regardless of target SDK; "target N" means only when the app targets API N or higher.

| Android (API) | Scope | Change | Effect on this product | Tag | Source |
|---|---|---|---|---|---|
| 12 (31) | All apps | Background FGS starts blocked except listed exemptions (exact alarm, notification action, battery exemption, boot, high-priority FCM, background-activity-start apps) | Scheduler and auto-resume start FGS only from an exemption | [V] | BC V6 |
| 12 (31) | Target 31 | Exact alarms need `SCHEDULE_EXACT_ALARM` or (33+) `USE_EXACT_ALARM` | Scheduler permission flow | [V] | T7 §1.1 |
| 13 (33) | All apps | `POST_NOTIFICATIONS` runtime permission | Ask at first download; FGS/UIDT still listed in Task Manager | [K] | T7 §1.1 |
| 13 (33) | Target 33 | `SCHEDULE_EXACT_ALARM` not pre-granted on fresh installs | "May start late" fallback (SA §8.5 step 2) | [V] | T7 §1.1 |
| 13 (33) | All apps, sideloaded | "Restricted settings": accessibility, notification listener, device admin, overlay, usage access, default SMS/dialer, SMS permission blocked until the user lifts the restriction per app; session-installer (store) installs are not restricted | No accessibility capture; overlay optional | [V] | T7 §4.1 |
| 14 (34) | All apps | User-initiated data transfer jobs; FGS type mandatory | UIDT is the host for user-started downloads | [V] | BC V8; T7 §1.1 |
| 14 (34) | All apps | Minimum installable `targetSdkVersion` 23 | — | [V] | T7 §1.1 (secondary source) |
| 14 (34) | Target 34 | `ZipFile`/`ZipInputStream` reject `..` and leading `/`; opt-out `ZipPathValidator.clearCallback()` | Keep it on (SA §9.3) | [V] | BC V26 |
| 14 (34) | Target 34 | Dynamically loaded DEX/JAR/APK must be read-only | Extractor Pack Python updates, plug-ins | [V] | BC M5 |
| 14 (34) | All apps | Platform `HttpEngine` (Cronet in the OS) | Possible HTTP/3 lane without bundling Cronet (S20) | [K] | T7 §3.1 |
| 15 (35) | Target 35 | `dataSync` and `mediaProcessing` FGS: 6 h per 24 h per type; `onTimeout` | No eternal download service (ADR-005) | [V] | BC V1–V3 |
| 15 (35) | Target 35 | Boot receiver cannot start `dataSync` FGS | No boot resume through a service | [V] | BC V4 |
| 15 (35) | Target 35 | `SYSTEM_ALERT_WINDOW` exemption needs a visible overlay | Overlay is not a background-start trick | [V] | BC V5 |
| 15 (35) | Target 35 | TLS 1.0/1.1 not usable through the platform stack | No legacy TLS lane (SA AD14) | [V] | BC V19 |
| 15 (35) | Target 35 | Edge-to-edge enforced | UI | [V] | BC V18 |
| 15 (35) | All apps | Stopped state cancels pending intents; `BOOT_COMPLETED` only after next launch | Rebuild alarms/jobs at every start | [V] | BC M2 |
| 15 (35) | All apps | Network requests outside a valid process lifecycle fail | Engine runs only under a host | [V] | BC M3 |
| 15 (35) | All apps | Private Space: apps stopped when the space locks | Detect and warn | [V] | BC M6 |
| 15 (35) | All apps | Minimum installable `targetSdkVersion` 24 | — | [V] | BC V20 (primary source) |
| 15 (35) | All apps | `StrictMode.detectUnsafeIntentLaunch()` | Debug checks for exported entry points | [V] | T7 §6.1 |
| 15 (35) | Sideloaded | Enhanced confirmation mode extends restricted settings | As 13 above | [V] | T7 §4.1 |
| 16 (36) | All apps | Jobs continuing after hide, and jobs alongside an FGS, use the job runtime quota; WorkManager and `DownloadManager` affected; UIDT interaction undocumented | Never job + FGS for the same work; S6 | [V] / [U] | BC V13, M12 |
| 16 (36) | All apps | `STOP_REASON_TIMEOUT_ABANDONED`; `getPendingJobReasonsHistory` | Diagnostics | [V] | BC V14 |
| 16 (36) | All apps | Compatibility dialog for apps with 4 KB-aligned native libraries | Every `.so` must be 16 KB aligned (§3) | [V] | BC V21 |
| 16 (36) | All apps | Intent-redirection hardening by default | Exported entry points | [V] | T7 §6.1 |
| 16 (36) | All apps | Predictive back also with 3-button navigation; `announceForAccessibility` deprecated | Browser back handling; accessibility | [V] | BC V22 |
| 16 (36) | All apps | Photo picker pre-selects app-owned photos | Viewer without all-files access | [V] | BC M7 |
| 16 (36) | **Target 36** (our target, D-076) | Edge-to-edge opt-out disabled; predictive back on by default (`onBackPressed` no longer called); `elegantTextHeight` ignored and the Arabic "UI font" discontinued; `scheduleAtFixedRate` catch-up change | Arabic line heights must be tested (S9); browser back stack must use the new back API | [V] | BC V18, C3, M4 |
| 17 (37) | All apps | Memory limiter kills outliers | Process split (SA §6); S17 | [V] | BC V16 |
| 17 (37) | All apps | `usesCleartextTraffic` slated for deprecation; use Network Security Config. Cross-profile loopback blocked. Implicit URI grants on `ACTION_SEND` removed in Android 18 | Cleartext http downloads must be allowed through Network Security Config; shares use explicit grants | [V] | BC V16 |
| 17 (37) | All apps | Background-audio hardening | Player and completion sounds | [V] | BC M11 |
| 17 (37) | Target 37 | `ACCESS_LOCAL_NETWORK` mandatory for LAN access (NAS, local FTP/SMB/HTTP, LSD, UPnP, casting, local RPC in LAN mode) | Permission flow before target 37 | [V] | BC V17 |
| 17 (37) | Target 37 | Certificate Transparency on by default; ECH by default where the stack supports it; `<domainEncryption>` in Network Security Config | Check self-signed/private-CA servers before moving to 37 | [V] | BC V17 |
| 17 (37) | Target 37 | Native libraries loaded with `System.load()` must be read-only; `static final` not modifiable by reflection/JNI; BAL hardening extends to `IntentSender` | Optional FFmpeg module, Extractor Pack runtime | [V] | BC V17 |
| 17 (37) | Target 37 | On screens ≥ 600 dp orientation/resizability locks ignored, no opt-out | Adaptive layouts mandatory | [V] | BC V17 |
| 17 (37) | Target 37 | Keystore capped at 50,000 keys per app; `setContentCaptureEnabled(false)` ineffective, use `FLAG_SECURE` | One key per purpose (SA §9.1) | [V] | T7 §6.1 |
| 18 | — | Behaviour changes not published in our sources | Annual review | [U] | — |

## 2. Target-SDK rules

| Rule | Value | Tag | Source |
|---|---|---|---|
| Working decision | minSdk 26, targetSdk 36 | Decision | D-076 (a); SA W4 |
| Minimum installable target | 24 on Android 15, 16, 17 | [V] | BC V20 |
| Play Protect old-SDK warning | Shown when the app's target is more than two API levels below the device's | [V] | BC V70 |
| Effect of the warning on target 36 | Devices at API 36–38 show no warning; a device above API 38 would. The API level of Android 18 is not in our sources | inference / [U] | BC V70 |
| Why stay on 36 for R1 | Keeps the large-screen opt-out; avoids target-37 duties (local-network permission, CT default, read-only native libraries) until a compatibility pass | [V] | T7 §1.3 item 7, corrected by BC C3 |
| What 36 already costs | Edge-to-edge, predictive back, Arabic font change (row above) | [V] | BC C3, M4 |
| Off-Play freedom | A sideloaded APK is not bound by Play's yearly target deadline, but the Play Protect warning (BC V70) creates the same yearly pressure in practice | inference | BC V70; T7 §4.1 |

Proposed rule (for the Phase 10 maintenance plan): review target SDK every year when a new Android version ships; move to target 37 only after the four target-37 items above pass a compatibility check.

## 3. 16 KB memory pages

| Fact | Tag | Source |
|---|---|---|
| NDK r28+ and AGP 8.5.1+ align native libraries to 16 KB by default; Play required it from 1 Nov 2025 for native apps targeting 15+; Android 16 shows a compatibility dialog for 4 KB-aligned apps. | [V] | BC V21 |
| Test aids: emulator images; Pixel 8+ developer toggle from Android 15 QPR1; `getconf PAGE_SIZE`. | [V] | T7 §8.1 |
| jlibtorrent states 16 KB-compatible native libraries; its natives are built for API 26+ (Board B correction of Team 5's "min SDK 24"). | [V] | BC V43; `board_B_review.md` §2.2 row 3 |
| youtubedl-android added 16 KB support in 0.18.0. | [V] | BC M10; `team6_media_capture.md` §4 |
| libtorrent4j's 16 KB status. | [U] | T7 §5.5; S3 |

Native libraries in this design and their 16 KB duty (SA DR10): libtorrent wrapper (ADR-007, S3), optional own LGPL FFmpeg (ADR-011, S11), optional Cronet (`protocol-h3`), R2 ad-block engine (ADR-018). The Extractor Pack's Python runtime and QuickJS-NG are native too (ADR-010, S4). The alignment check is a release gate (SA AD10).

## 4. Developer verification and sponsor decision D-077

### 4.1 Verified rules

| # | Fact | Tag | Source |
|---|---|---|---|
| DV-1 | Timeline: June 2026 verifier service; July 2026 console APIs; August 2026 limited-distribution accounts and the advanced flow; 30 Sep 2026 enforcement in Brazil, Indonesia, Singapore and Thailand; global rollout "2027 and beyond", extending to all third-party stores. No global date. | [V] | BC V27 |
| DV-2 | First phase: installs from seven participating stores only (Google Play, Samsung Galaxy Store, Xiaomi GetApps, OPPO App Market, vivo V-Appstore, HONOR App Market, Transsion Palm Store); direct sideloads and other stores not yet affected. Some press described a broader block; the FAQ wording is narrower. | [V] | BC V28; T7 §4.1 |
| DV-3 | Applies to certified devices on Android 8 (API 26)+; off-Play enforcement on phones and tablets only. | [V] | BC V29 |
| DV-4 | Full distribution: one-time US$25 and identity (individual: government photo ID, proof of address, verified email and phone; organisation: D-U-N-S, verified website). Limited distribution: no ID, no fee, 20 devices; can move to full, not back. | [V] | BC V30, V31, C4 |
| DV-5 | Package registration needs proof of the signing key; a lost key means the package cannot be registered; several keys allowed. When two parties claim a package name, priority goes to the key with most known installs, otherwise to the first to register. | [V] | BC V32 |
| DV-6 | ADB installs are unaffected. Otherwise an unregistered app needs the **advanced flow**: enable developer mode, confirm the user is not being coached, restart and re-authenticate, wait one day, confirm with biometrics/PIN, then allow installs for 7 days or indefinitely; a warning still shows. **With the flow off, updates to unregistered apps fail.** | [V] | BC V33 |
| DV-7 | Developers in comprehensively sanctioned countries cannot verify; the check does not run on devices located in those countries; Google names no countries. Yemen is under targeted, list-based US sanctions, not comprehensive ones. | [V] | BC V34, V36 |
| DV-8 | An "open-source registry" path is listed on the overview page; its guide could not be fetched. | [V] (existence) / [U] | BC M9 |

### 4.2 D-077 and its consequences

D-077 (sponsor, 17:46): do not register as a Google developer for now; distribute without a verified identity; record the consequences; revisit before release. It replaces the registration part of D-076 (a).

| # | Consequence | Applies | Basis |
|---|---|---|---|
| D77-1 | Direct-APK installs work today on devices outside Brazil, Indonesia, Singapore and Thailand, and in those four countries too when installed outside the seven participating stores. | Now | DV-2 |
| D77-2 | The seven participating stores (Galaxy Store, GetApps, OPPO, vivo, HONOR, Transsion) cannot be used as channels in the four enforcement countries, and from the global phase anywhere. Release_Strategy lists Galaxy Store / Xiaomi / Huawei as later channels; only Huawei AppGallery (not a participating store; Huawei devices without GMS are not certified [K]) remains possible. | Now (4 countries); 2027+ (all) | DV-1, DV-2; T7 §4.1 channels table |
| D77-3 | **First install after the global phase:** each user on a certified phone or tablet needs ADB or the advanced flow, including a one-day wait and developer mode. This is a large conversion loss for non-technical users. Whether the "7 days or indefinitely" permission is per app or device-wide is not stated in our sources. | 2027+ | DV-6 |
| D77-4 | **Updates:** when the user has not left the advanced flow on, updates to our unregistered app fail. The self-updater (ADR-015) and any store-less update channel (GitHub Releases, Obtainium, own site) are affected; the updater must detect this case and explain the advanced flow instead of reporting a generic install error. | 2027+ | DV-6; ADR-015 |
| D77-5 | **Two packages:** the core APK and the Extractor Pack APK (ADR-009) are both unregistered; a user needs the advanced-flow path for both (unless the permission is device-wide, D77-3). | 2027+ | DV-6; ADR-009 |
| D77-6 | **Offline phone-to-phone hand-over** of the APK (FR-323, R5; BC M17) meets the same rule on the receiving phone. | 2027+ | DV-6; ADR-015 item 6 |
| D77-7 | **Package-name claim risk:** a third party (for example a repackaged clone) could register our package name with its own key; priority then goes to the key with most known installs, else first registrant. The sources do not say what happens to installs of the unregistered original after another party registers the name. | Now | DV-5; [U] for the effect |
| D77-8 | **Keep the option open:** registration later remains possible only with the same signing key. Key generation and two-place backup (Roadmap SP-3, CP-3) stay necessary even without registration. | Now | DV-5 |
| D77-9 | **Testers:** free limited distribution (no ID, no fee, 20 devices) remains available; it is a registration of sorts and needs a sponsor ruling whether D-077 covers it. Decision_Log D-077 names it as "remains possible". | Now | DV-4; D-077 |
| D77-10 | **Not affected:** ADB installs; non-certified devices (for example Huawei without GMS [K]); TV and other non-phone form factors off-Play; devices located in comprehensively sanctioned countries (Yemen is not one, so the rule will apply to users in Yemen once enforcement reaches it — inference from DV-7). | — | DV-3, DV-6, DV-7 |
| D77-11 | **Play Protect** is independent of D-077: scan prompts for unknown apps (an appeal does not remove the "send for security check" prompt) and the old-target warning still apply. | Now | BC V37, V38, V70 |
| D77-12 | **Identity exposure avoided:** not registering avoids tying the sponsor's legal identity to a media-capable downloader (BC §7 D4) and avoids the unknown eligibility and US$25 payment route from Yemen (BC M16). | Now | BC D4, M16 |

### 4.3 Other sideloading constraints (independent of D-077)

| Fact | Tag | Source |
|---|---|---|
| Play Protect blocks installs from browsers, messaging apps or file managers when the app declares SMS, notification-listener or accessibility permissions, in select markets. | [V] | BC V37 |
| Restricted settings (13+) and enhanced confirmation mode (15) block accessibility, notification listener, device admin, overlay, usage access, SMS and default-role access for sideloaded apps until the user lifts them per app. | [V] | T7 §4.1 |
| Silent self-update through `PackageInstaller` needs `UPDATE_PACKAGES_WITHOUT_USER_ACTION`, installer-of-record status and a recent target; conditions on 14–17 not verified. | [K] | T7 §4.1; S15 |

## 5. Contradictions with Phases 8–10 caused by D-077 (proposed changes, not edited here)

| Where | Current text | Proposed change |
|---|---|---|
| `13_ROADMAP/Release_Strategy.md` RS-D3 | "Register for Google developer verification" (D-076 (a)) | Replace with D-077: no registration; consequences D77-1…D77-12; revisit gate before R1 public beta |
| `13_ROADMAP/Release_Strategy.md` channel table row 1, V3, V5; `Dependency_Map.md` S13, SP-4, CP-4; `Development_Roadmap.md` R0 exit 4 | Registration attempt (S13) as a gate | Remove S13 as a gate; keep SP-2 (freeze package names) and SP-3 (keys) as D77-8 requires; add a "registration revisit" decision point |
| `ADR-015` risk table | "Register package name early (S13; D-076 (a))" | Replace with: detect the "update blocked for unregistered app" case and guide the user through the advanced flow (D77-4); keep the key backed up (D77-8) |
| `ADR-009` Consequences | "Two signing keys and two package names to freeze and register" | "…to freeze and back up; registration not planned (D-077)" |
| `Maintenance_Strategy.md` | "registration kept valid" | "watch the global enforcement date quarterly; re-open D-077 when a date is announced" |
| Release_Strategy channels | Galaxy Store / Xiaomi as later channels | Mark as unavailable without registration (D77-2) |
| `SPIKES/DEVICE_SPIKE_REQUESTS.md` S15 | "how it interacts with developer verification and the advanced flow" | Add an explicit case: update of an unregistered app with the advanced flow on and off (D77-4) |
