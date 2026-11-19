# Release Strategy — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD (Deliverables_Map.md, "Release strategy") |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-091 (2026-11-18): count block added; no channel decision changed. Earlier: correction round 3 (Chief Architect with RD, 2026-11-18): D-077 applied (no Google developer registration; RS-D3, §2, §4, §5, §9, §10 rewritten), D-078 markers removed; Phases 1–7 review C-1, C-2; RT-OBJ-009, RT-OBJ-019 (see Correction log — correction round 3). Before that: final-check sync (2026-11-18, NF-2): §2.2 row "Monitoring of third-party catalogues for tampered copies" removed and §2.1 wording aligned (excluded security work; Development_Roadmap Correction log). Before that: revised after re-review (correction round 2), RD, 2026-11-18 (findings N-2, N-8, N-9, N-14 of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; changes listed in Development_Roadmap.md, Correction log). Earlier: aligned after correction round 1 (OD-4). Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15). **Entry condition not met:** Phase 9 is not accepted and D-075 was approved by sponsor ruling D-078. Nothing here is sponsor-approved |
| Inputs used | Decision_Log D-009, D-012, D-076, D-077, D-078; Google help page support.google.com/android-developer-console/answer/16561738 (re-read by WebFetch 2026-11-18, summary only); `03_TECHNICAL_RESEARCH/Android_APIs/Version_Changes.md` §5 (D77-1…D77-12); `07_FEASIBILITY/Distribution_Options.md`, `Technical_Feasibility.md` §5 (FS-R1, FS-R2); Red_Team_Report RT-OBJ-009, RT-OBJ-019; Research_Standards §12, §25; `/home/claude/research/requirements_report.md` §5 (per-channel restriction table, with URLs); `/home/claude/research/team7_platform_tech.md` §4 (sideloading landscape, developer verification, Play Protect, channels; tags [V] verified from a primary source, [K] known but not re-read, [U] unverified); `/home/claude/out/build_plan.md` (BP) §2.1, §2.3, §3.12, §9.1, §9.2, §9.4, §9.6, §11.2 (only where not removed by System_Architecture §9.7; the full build plan §9.3 is an excluded source and is no longer cited); ADR-009, ADR-010, ADR-012, ADR-014, ADR-015; `PROJECT_CONTROL/Overnight_Open_Decisions.md` (OD-4); API_Specifications §3.2; NFR-COMP-06, NFR-COMP-08; SPIKES/DEVICE_SPIKE_REQUESTS.md (S13, S15) |
| Not available | Phase 7 distribution and licence decisions are drafts (Phase_7_Signoff: APPROVED WITH CONDITIONS, provisional; distribution plan SP7-1 awaits the sponsor). Research_Standards §12 says the channel strategy is "fixed no earlier than Phase 7"; this document is therefore a **working release plan under D-012 and D-076, not the final channel decision** |
| Limits | Only the Google verification page was re-read (correction round 3; the fetch tool returns a summary); facts are as Team 7 and the requirements report recorded them on 2026-11-18, with their tags. Store policies of Xiaomi GetApps and Huawei AppGallery were not read ([U]). Not legal advice. Payment, licence keys and monetisation are OUT OF CURRENT SCOPE (Directive Part 6) and are not covered |


> **Current counts — Board ruling D-091 (2026-11-18); master SHA-256 and test counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04)** (Python, from `Feature_Prioritization.csv`, `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv`; master 2,845 rows, SHA-256 `ba17d035…1a6889cb` after the IR7-01 rebuild; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271): 2,690 prioritised of 2,970 CSV rows — P0 438, P1 1,447, P2 610, P3 98, P4 97; 665 held pending DT-002 (D-079); 18 not scheduled until legal review; R1a 343, R1b 100, R2 669 (R2a 439, R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; 383 active FRs (FR-001…FR-387); 1,151 test cases (798 active, 49 held, 304 retired; D-093). Figures elsewhere in this file that differ are history (the round or ruling named beside them).

## ملخص عربي

نعمل على افتراض أن التوزيع الأول يكون بملف APK مباشرة (موقعنا الخاص و GitHub Releases، ومتوافق مع Obtainium)، وهو «افتراض عمل» (D-012) وليس قرار القنوات النهائي. **قرار الراعي D-077: لا تسجيل لدى Google كمطوّر الآن.** النتائج المسجّلة كمخاطر مقبولة: (1) من 30 سبتمبر 2026 تفرض Google التحقق من المطوّر في أول الدول (إندونيسيا وسنغافورة وتايلاند في صفحة Google؛ وتضيف مصادرنا البرازيل — تعارض مفتوح)، ثم عالمياً في 2027: تطبيقات المطوّرين غير المتحقق منهم «غير متاحة للتثبيت الجديد» على الأجهزة المعتمدة؛ (2) يبقى التثبيت ممكناً عبر ADB أو «المسار المتقدم» (إعداد لمرة واحدة بعد قبول المخاطر)، وقد تفشل التحديثات حين يكون المسار مغلقاً؛ (3) Google Play والمتاجر المشاركة غير متاحة؛ (4) التوزيع المحدود المجاني (حتى 20 جهازاً، بلا هوية ولا رسوم) ممكن للمختبرين إن رأى الراعي أنه لا يخالف D-077. نُبقي الطريق مفتوحاً: نجمّد اسم الحزمة ونولّد مفتاح التوقيع ونحفظه في مكانين، لأن أي تسجيل لاحق يحتاج المفتاح نفسه، ونضع موعد مراجعة لـ D-077 قبل أول إصدار عام. المحدِّث يعتمد على TLS ومطابقة SHA-256 وتحقق Android من التوقيع (OD-4، معتمد بقرار الراعي D-078)، وعند رفض النظام للتحديث يعرض صفحة التنزيل وتعليمات المسار المتقدم و ADB.

## 1. Decisions this strategy rests on

| # | Decision | Status | Source |
|---|---|---|---|
| RS-D1 | Direct APK is the initial primary working assumption; every channel is assessed; no feature leaves the baseline because one channel restricts it; restrictions are recorded per channel | In force as a working assumption (D-012, S-1); not a final channel decision, which waits for Phase 7 | D-012; Research_Standards §12 |
| RS-D2 | Licence strategy (b): closed core with permissive libraries; optional, separately distributed GPL-3.0 Extractor Pack, subject to a lawyer's review | Working decision | D-076 (a); BP §2.1; ADR-009 |
| RS-D3 | **Do not register as a Google developer for now (no USD 25 full-distribution registration).** Still required: freeze the package names, generate and back up the signing keys (registration later needs the same key, D77-8). Consequences recorded as accepted risks (§4, §9). **Revisit point:** the sponsor re-decides before the first public release (R1a closed test → public) and whenever Google publishes the global enforcement date | In force (sponsor instruction 17:46, D-077; replaces the registration part of D-076 (a)) | D-077; Version_Changes §5; RT-OBJ-009 (1), (5) |
| RS-D4 | minSdk 26, targetSdk 36 | Working decision | D-076 (a); BP §2.6 |
| RS-D5 | Channel strategy final only after Phase 7 | Rule | Research_Standards §12 |

## 2. Channels

### 2.1 Facts per channel

| Channel | What it requires or forbids | Effect on us | Evidence tag and source |
|---|---|---|---|
| Direct APK (own website, GitHub Releases; Obtainium-style updaters that track release feeds) | No store review. Under developer verification, apps of unverified developers "will be unavailable for new installation" on certified devices in applicable countries from 30 Sep 2026, and verification "will be expanded globally … in 2027" (Google help 16561738, re-read 2026-11-18). Whether the first-country rule covers direct sideloads or only participating stores differs between team7 §4.1 (stores only) and the Google summary (new installation, unqualified) — open, re-read the page in full | Every feature possible; self-update is our responsibility. Without registration (D-077) users in enforced countries need the advanced flow or ADB | Channel facts [K] (team7 §4.1 "Channels"); verification [V] team7 §4.1 (developer.android.com/developer-verification/guides and FAQ); requirements_report §5 marks direct APK "unverified today" |
| Self-hosted F-Droid-format repository | Lets own-signed or closed APKs reach F-Droid clients | Second direct channel | [K] team7 §4.1 |
| F-Droid main repository | FLOSS only; no proprietary tracking or ad libraries (incl. Play Services, Firebase, Crashlytics); built from source; extra executable downloads (add-ons, self-update) only with explicit opt-in; no API keys registered by F-Droid; anti-features declared; active development ≥ 3 months | The closed core (RS-D2) is not eligible. The GPL Extractor Pack might be, but F-Droid signs most apps with its own key, which conflicts with the pinned pack certificate the core checks before binding (API_Specifications §3.2) — open question RS-Q4 | [V] f-droid.org/docs/Inclusion_Policy and /Anti-Features (requirements_report §5); signing [V] team7 §4.1 (pinggy article) |
| Google Play | **Closed under D-077** (a Play listing needs a developer account). Policy facts kept for a later revisit: no self-update outside Play; no executable code (dex, JAR, .so) downloaded from outside Play (interpreted code in a VM such as WebView JavaScript excepted if it causes no violation); no use of a service against its terms; `MANAGE_EXTERNAL_STORAGE`: download managers are not among the permitted uses; a temporary exception is possible only through the declaration form; every FGS type declared with a video; `dataSync` only for user-initiated work, UIDT recommended | A Play build has no self-updater, no runtime extractor updates, no binary plug-ins; extractors for sites whose terms forbid downloading are off; storage via SAF and MediaStore only | [V] support.google.com answers 9888379, 10467955, 13392821 (requirements_report §5) |
| Samsung Galaxy Store | 1.1.8 no automatic updates; 3.2.2 and 1.2.8 no downloading of another app (APK) from inside the app; 3.2.7 an app that lets users share or download content they do not own needs the owner's permission with proof | 3.2.7 may exclude a general download manager entirely — ask Samsung before investing; APK install after download disabled in that build | [V] developer.samsung.com/galaxy-store/distribution-guide.html (requirements_report §5) |
| Amazon Appstore | Lists "illegal torrents, emulators, and downloaders" among prohibited content; no DRM circumvention; metadata reviewed | Torrent and media extraction risk rejection; description wording matters | [V] developer.amazon.com policy page (requirements_report §5) |
| Xiaomi GetApps, OPPO, vivo, HONOR, Transsion Palm Store (and Samsung Galaxy Store) | "Participating stores" in developer verification; own content policies and regional account rules | **Unavailable without registration** in enforced countries now and everywhere after the global phase (D77-2); policy toward downloaders UNKNOWN | Participation [V], policies [U] (team7 §4.1) |
| Huawei AppGallery | Not in the participating list; Huawei devices without GMS are not "certified", so verification does not apply there | A channel outside verification; policy UNKNOWN | Absence [V], rest [K] (team7 §4.1); requirements_report §5 "unverified" |
| Aptoide, APKPure, Uptodown, APKMirror | Third-party catalogues; re-hosting creates tampered-copy risk | Do not rely on (monitoring for tampered copies removed as excluded security work, System_Architecture §9.7; Development_Roadmap Correction log item 8) | [K] team7 §4.1 |

### 2.2 Channel order (working plan)

| Order | Channel | When | Condition | Source |
|---|---|---|---|---|
| 1 | Own website + GitHub Releases (Obtainium-compatible) | From the R1a closed test | Package names frozen and keys backed up (S13 key custody); install help for unknown sources, Play Protect, the advanced flow and ADB on the download page. **No registration (D-077)** | BP §9.2; team7 §4.3 item 6; D-077 |
| 2 | Self-hosted F-Droid-format repository | From R1 stable | Same signing key as channel 1 | BP §9.2; team7 §4.3 item 6 |
| 3 | Huawei AppGallery with a store-safe build (not a participating store; Huawei without GMS is not certified) | Only after its policy is read | Phase 7 decision (RS-D5) | BP §9.2; team7 §4.1; D77-2 |
| — | Galaxy Store, Xiaomi GetApps and other participating stores | Not available while D-077 stands (D77-2); re-assessed if D-077 is revisited (Samsung clause 3.2.7 still needs a written answer) | Sponsor revisit of D-077 | Version_Changes D77-2 |
| — | Google Play | Not available while D-077 stands (needs a developer account); would need the Play flavour (§3) | D-012; D-077; requirements_report §5 |
| — | F-Droid main repository | Not possible for the closed core; pack eligibility open (RS-Q4) | Phase 7 | requirements_report §5 |

## 3. Build flavours per channel

One code base, feature modules switched per flavour (team7 §4.3 item 7; BP §3.12 "store-safe" build). Each restriction below names the policy that causes it, as Research_Standards §12 requires.

| Feature area | `direct` (website, GitHub, own F-Droid repo) | `storesafe` (Galaxy, GetApps, AppGallery, others) | `play` (only if Phase 7 chooses Play and the sponsor revisits D-077) | Policy source |
|---|---|---|---|---|
| Self-updater (ADR-015) | On | Off (Galaxy 1.1.8) | Off (Play: no self-update) | requirements_report §5 |
| Install APK after download (B-0587, P0) | On, with system confirmation | Off (Galaxy 3.2.2, 1.2.8) | Allowed only as user-confirmed install; Play Protect risk | requirements_report §5 |
| Extractor Pack link and site-specific extraction | Offered from a separate page | No mention of the pack (ADR-009 rule 6) | Off; extractors for sites whose terms forbid download disabled | ADR-009; requirements_report §5 |
| Runtime extractor updates (yt-dlp Python files) | Inside the pack only (§6) | n/a (no pack) | Not allowed (no executable code from outside Play) | requirements_report §5; BP §3.12 R4 |
| T1 declarative rule updates (JSON, fetched over TLS, hash-checked) | On | On if the store permits data updates (UNKNOWN per store) | Data only; must not change executable behaviour in violation of policy (UNKNOWN whether allowed — Phase 7) | BP §3.12, §9.6 |
| T2 JavaScript plug-ins in `:sandbox` | On (R4) | Phase 7 decision | Only interpreted code in a VM, policy-checked | requirements_report §5; ADR-012 |
| Torrent | On | Store by store (Amazon lists torrents as a rejection risk) | Phase 7 | requirements_report §5 |
| All-files access | Optional for sideloaded builds | Per store | Not a permitted use for download managers; temporary exception only through the declaration form | requirements_report §5 (line 113); ADR-006 |
| Overlay permission (floating bubble) | Optional; restricted for sideloaded installs | Per store | Per Play policy | team7 §4.2 |
| Crash reporting | Opt-in to our endpoint (ADR-014) | Same | Same; no Crashlytics | ADR-014; NFR-PRIV-03 |

Flavour rules: no flavour adds trackers or ads (NFR-PRIV-01, -02); the same tests run on every flavour, plus a per-flavour manifest diff in CI (NFR-PRIV-06); each flavour that ships has its own package name or is the same package signed with the same key (RS-Q2; no registration under D-077).

## 4. Google developer verification — not registering (D-077)

### 4.1 Facts

| Fact | Effect under D-077 | Source |
|---|---|---|
| From 30 Sep 2026, apps of developers who have not completed verification "will be unavailable for new installation" on certified Android devices in the first countries; "Verification capability will be expanded globally for all apps on certified Android devices in 2027" | Our unverified app is blocked for new installs in those countries now and, after the global phase, everywhere on certified devices, except by the paths below | Google help 16561738 (re-read 2026-11-18) |
| First countries: the fetched summary names Indonesia, Singapore and Thailand ("these new developer verification protections will go live for users in Indonesia", followed by Singapore and Thailand); team7 §4.1 and the sponsor's brief name Brazil as well | **Conflict open** (RT-OBJ-019; IR-02 F-12 thinks the omission is the fetch tool's). Plans assume four countries | Google help 16561738; team7 §4.1 |
| "Advanced flow": advanced users can install an app from an unverified developer "after acknowledging the potential risks and completing a one-time setup" (team7: developer mode, coaching check, restart, one-day wait, biometric confirm) | First-run help explains it; a large conversion loss for non-technical users (D77-3) | Google help 16561738; team7 §4.1 |
| "Developers and power users can still use Android Debug Bridge (ADB) to … install modified or unverified apps" | ADB instructions on the download page for technical users | Google help 16561738 |
| Limited distribution account: "no registration fee", "an unlimited number of apps to up to 20 devices", "without needing to provide a government ID" | Possible path for testers; whether it is compatible with D-077 is a sponsor question (D77-9; D-077 itself says it "remains possible") | Google help 16561738; D-077 |
| Updates: the Google page does not say how updates of unverified apps behave; team7 §4.1 says that with the advanced flow off, updates to unregistered apps fail [K] | Self-updater fallback (ADR-015 item 9); device test with the flow on and off (S15, D77-4) | team7 §4.1; Version_Changes D77-4 |
| Applies to certified devices on Android 8+ phones and tablets; Huawei devices without GMS are not certified; ADB unaffected | Huawei without GMS and TV form factors stay outside (D77-10) | team7 §4.1 |
| Registration later needs proof of the signing key; a lost key means no registration; a third party could register our package name with its own key (priority to the key with most installs, else first registrant) | Keys generated and backed up now (D77-8); package-name capture is a risk (RS-R7, FS-R2, D77-7) | team7 §4.1; BC V32 |

### 4.2 Plan under D-077

| Step | Action | Owner | Source |
|---|---|---|---|
| V1 | Freeze final package names: core and Extractor Pack (two names) | Sponsor | BP §2.3 step 1; ADR-009 consequences |
| V2 | Generate and back up signing keys (§5) before any public APK | Sponsor / release manager | BP §2.3 step 2; D77-8 |
| V3 | **No registration and no registration attempt** (D-077). S13 is reduced to the key-custody check (Development_Roadmap §4.0) | — | D-077 |
| V4 | Testers: direct-APK closed test while sideloads remain possible in the testers' countries; testers in enforced countries use the advanced flow or ADB; a free limited-distribution account (≤ 20 devices) only if the sponsor rules it compatible with D-077 (RS-Q7) | Release manager; sponsor | D-077; D77-9 |
| V5 | Debug and beta variants: separate package names (`.debug`, `.beta`) signed with their own keys; no registration | Release manager | team7 §4.3 item 2; BP §9.1 |
| V6 | Download page and in-app help: unknown sources, Play Protect prompts, the advanced flow, ADB, Huawei without GMS | Support | BP §2.3 "Do not depend on one path"; D77-3 |
| V7 | Refused-update fallback in the updater (ADR-015 item 9) and the S15 case "update of an unverified app with the advanced flow on and off" | Architect; QA | ADR-015; D77-4 |
| V8 | Revisit D-077: before the first public release, and when Google announces the global date (Maintenance_Strategy §3 watches it quarterly) | Sponsor | D-077 ("can be revisited before release"); RT-OBJ-009 (5) |

## 5. Signing-key custody

| Item | Rule | Source |
|---|---|---|
| Generation | Offline, on a clean machine that is not connected | BP §9.1 |
| Storage | Hardware token or HSM; there is no separate upload key for raw APKs, so signing happens on a dedicated locked-down machine | BP §9.1; team7 §4.3 item 3 |
| Backup | Two encrypted copies in two separate locations; passphrase split between two people | BP §9.1 |
| Recovery test | Every six months: recover and sign a test build | BP §9.1 |
| Rotation | APK Signature Scheme v3/v3.1 with a lineage [U in BP]; verification allows several keys per package | BP §9.1; team7 §4.1 |
| Succession | Written procedure: who receives the keys if the owner is absent | BP §9.1; BP §10 risk 22 |
| Separate keys | Core APK signing key; Extractor Pack APK signing key (kept so that registration stays possible if D-077 is revisited, D77-8; no registration now). No update-manifest key and no plug-in repository key: the signed manifest and the signed plug-in repository were removed (System_Architecture §9.7 items 4–5; OD-4, approved by sponsor ruling D-078). The licence-key signing key in BP §9.1 is payment-related: OUT OF CURRENT SCOPE | BP §9.1; ADR-015 consequences; Directive Part 6 |
| AI agents | Never hold keys, sign or publish; work in environments without secrets | BP §11.2 rule 4 |
| Release integrity | Publish the SHA-256 of every APK (file integrity, §24; NFR-SAF-05). A detached signature per APK, a published certificate fingerprint and an in-app authenticity screen are anti-tampering / supply-chain work, DEFERRED (§25; OD-4, approved by sponsor ruling D-078) | team7 §4.3 item 4; BP §9.4; ADR-015 |

## 6. Release channels, staged rollout and halting

| Channel | Audience | Cadence [estimate, BP §9.2] | Gate | Notes |
|---|---|---|---|---|
| Nightly / internal | The team | Daily | Every-merge CI gates | Team devices by direct APK or ADB (no registration, D-077) |
| Beta (closed test from R1a) | Testers recruited by the sponsor | Every two weeks | Nightly gates plus the release-candidate subset of Testing_QA_Plan §8 | Direct APK; advanced flow or ADB where verification applies; staged rollout by percentage |
| Stable | Everyone | Every 4–6 weeks | All release gates (Quality_Acceptance_Standards §3) | After the beta has run with no open blocker |
| Hotfix | Everyone | As needed | Same gates, fast path | Used also to "roll forward" (below) |

Staged rollout and halt (ADR-015 decision items 1–3). Update checks follow OD-4 option (a) (approved by sponsor ruling D-078): TLS, SHA-256 match and Android's own signer rule; nothing more.

| Rule | Detail |
|---|---|
| Update manifest | Fetched over TLS from our domain and mirrors, with full certificate validation on the platform trust store; no endpoint pinning (NFR-SAF-02; ADR-015 item 1). It carries the SHA-256 of each APK. It is not signed (signed manifest, offline key and pinned keys removed: System_Architecture §9.7 item 5; OD-4) |
| Percentages | The manifest carries a rollout percentage per channel; clients decide locally whether they are in the current share |
| Halt | A "halt" flag stops a bad release from spreading |
| No downgrades | Monotonic versions only; the updater refuses downgrades (NFR-COMP-06; C9 FR criterion), so a bad release is replaced by a newer fixed build ("roll forward"), never by an older one |
| Integrity checks | The SHA-256 of the downloaded APK must equal the manifest entry (NFR-SAF-05); Android itself refuses an update not signed with the installed app's certificate [K: platform behaviour, not re-read] (ADR-015 item 3) |
| Metered networks | No automatic update download on metered networks; size and estimated cost shown first; delta where possible (NFR-DATA-05) |
| Install | `PackageInstaller` session so we are installer of record; silent update only where Android allows (conditions UNKNOWN → S15), otherwise the standard dialog |
| Offline phone-to-phone | Same checks on the receiving phone; verification and the advanced flow apply there (R5, N-106) |

## 7. Extractor updates without app updates

| Component | What may change without an app update | How | Source |
|---|---|---|---|
| yt-dlp inside the Extractor Pack | Python source files only | Fetched over TLS and checked by hash against the update manifest (NFR-SAF-02, NFR-SAF-05); versions only move forward; stored read-only (platform rule AD9); rollback kept; target within 72 hours of a stable upstream release after automated tests [estimate] | ADR-010 decision; ADR-009 rule 7; BP §3.12 R3–R4 |
| Extractor Pack APK (Python runtime, JS runtime, FFmpeg) | Native code | Only by a new pack APK release (signed with the pack's release key, as every APK), monthly or on an upstream fix [estimate] | BP §3.12 R1; ADR-010 |
| T1 rules (sniffing patterns, site profiles, filters, tracker lists) | Declarative data | Fetched over TLS, checked by hash, versions only move forward; weekly or as needed [estimate] | ADR-012 (T1 row); BP §3.12 |
| T2 plug-ins | JavaScript in `:sandbox` | Added by the user; basic isolation for stability only (ADR-012); author's cadence. No signed plug-in repository (removed: System_Architecture §9.7 item 4; OD-2 approved by sponsor ruling D-078) | ADR-012 |
| Core APK | Everything else | Normal release (§6) | BP §3.12 R2: the core loads no DEX, JAR or APK dynamically |

Constraints: at target 37, dynamically loaded native libraries must be read-only files (team7 §4.1 [V], developer.android.com Android 17 behaviour changes); whether runtime-updated Python files work at target 37 is UNKNOWN until S4 (BP §3.12 R4; DEVICE_SPIKE_REQUESTS S4). The F-Droid policy makes extra executable downloads opt-in (requirements_report §5). The Play policy forbids them (requirements_report §5), so the `play` flavour has no runtime extractor updates.

## 8. Website, mirrors and support for releases

| Item | Rule | Source |
|---|---|---|
| Download page | SHA-256 per APK (file integrity, NFR-SAF-05; detached signature DEFERRED, OD-4 approved by sponsor ruling D-078); install help (unknown sources, Play Protect prompts, advanced flow); intent-API and pack IPC documentation; privacy policy and terms | BP §9.4; team7 §4.3 item 8 |
| Mirrors | At least two, with different providers and jurisdictions; GitHub Releases is the first; the mirror list comes with the update manifest over TLS | BP §9.4; BP §10 risk 21 |
| Restricted permissions | No SMS, Accessibility service, notification listener or Device Admin (Play Protect blocks and restricted settings on sideloaded installs) | team7 §4.1, §4.2; NFR-PRIV-06 |

## 9. Risks

| # | Risk | Mitigation | Source |
|---|---|---|---|
| RS-R1 | **Unverified developer after enforcement (accepted under D-077):** from 30 Sep 2026 in the first countries and globally in 2027, new installs blocked on certified devices; updates may fail when the advanced flow is off; Play and participating stores closed | Advanced-flow and ADB help; refused-update fallback (ADR-015 item 9); limited distribution for testers if ruled compatible (RS-Q7); keys kept so registration stays possible; dated revisit of D-077 (RS-D3, V8) | D-077; Google help 16561738; FS-R1 |
| RS-R2 | Signing key lost or leaked | §5 | BP §10 risk 3 |
| RS-R3 | Play Protect flags the app (it downloads and opens APKs) | No restricted permissions; recent targetSdk; no automatic install; help page | BP §10 risk 14; team7 §4.4 |
| RS-R4 | Stores delist after copyright complaints | Direct channels first; mirrors | team7 §4.4 |
| RS-R5 | Hosting, domain or GitHub account closed | Mirrors at different providers; repository backups; no single account | BP §10 risk 21 |
| RS-R6 | Global enforcement date and rules change | Platform track watches dates quarterly (Maintenance_Strategy §3); a published date triggers the D-077 revisit | team7 §4.4; BP §5.8 |
| RS-R7 | Package-name capture: a third party (e.g. a repackaged clone) registers our package name with its own key | Accepted risk under D-077; keys ready for fast registration if the sponsor revisits D-077; monitor clone sightings | FS-R2; Version_Changes D77-7 |

## 10. Open questions

| # | Question | Needed by | Owner |
|---|---|---|---|
| RS-Q1 | Does the Android Developer Console accept identity documents and the USD 25 payment from Yemen? | **Closed while D-077 stands**; reopens with a D-077 revisit | Sponsor |
| RS-Q2 | One package per flavour or one package with one key? | R0 (key custody) | Sponsor, release manager |
| RS-Q3 | Galaxy Store clause 3.2.7: is a general download manager acceptable? GetApps and AppGallery policies? | Before any store build (Phase 7) | Phase 7 team |
| RS-Q4 | Can the GPL Extractor Pack be offered through F-Droid's main repository, given F-Droid's own signing and the core's expected-certificate check on bind (ADR-009 item 5, kept under §24 credential storage)? | R4 | Phase 7; counsel |
| RS-Q5 | Exact conditions for silent self-update on Android 14–17 | R1 | S15 |
| RS-Q6 | Firm global enforcement date | Ongoing (watched quarterly) | team7 §4.5 [U] |
| RS-Q7 | Is a free limited-distribution account (no ID, no fee, ≤ 20 devices) compatible with D-077? | Before the R1a closed test | Sponsor (D77-9) |
| RS-Q8 | Is Brazil among the first enforcement countries? (Google summary names three; team7 four) | Before the first public release | Release manager: read the page in full (RT-OBJ-019) |

## Correction log — correction round 3 (Chief Architect with RD, 2026-11-18)

| Item | Change | Where |
|---|---|---|
| C-1, RT-OBJ-009 (1), (5) | RS-D3 rewritten: no registration (D-077) with a dated revisit point; channel order no longer conditional on registration; §4 rewritten as "not registering" with facts from the re-read Google page; V3 registration attempt removed; keys kept (D77-8) | Arabic summary, §1, §2.2, §4, §5, §6 |
| C-2 | Beta channel replaced by a closed direct-APK test from R1a, not dependent on a 200-tester target | §6; Development_Roadmap §4.2 exit 6 |
| D77-2 | Participating stores and Google Play marked unavailable while D-077 stands; Huawei AppGallery is the only store candidate | §2.1, §2.2 |
| RT-OBJ-009 (2), (3) | Advanced-flow and ADB help (V6); refused-update fallback (V7, ADR-015 item 9) | §4.2 |
| RT-OBJ-019 | Country list conflict recorded as RS-Q8, not resolved | §4.1, §10 |
| New risk | RS-R7 package-name capture (FS-R2, D77-7) | §9 |
| D-078 | Provisional markers on OD-2/OD-4 replaced by "approved by sponsor ruling D-078" | §5, §6, §7, §8 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| Current-count block added; RS-D1…RS-D5 and the channel table unchanged; legal-review rows now 18 (S-0014, S-0021 added, Counsel_Brief C-32) | header |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Current-count block: master SHA-256 `bc829411…996a7a00` (current as of 2026-11-18, D-091) → `ba17d035…1a6889cb` (IR7-01 rebuild, 2026-11-19); classes and baseline 1,271 added; test cases 1,138 (787 / 49 / 302) → 1,151 (798 active, 49 held, 304 retired; D-093). Final_Independent_Review_3.md IR8-04 | count block at top |
