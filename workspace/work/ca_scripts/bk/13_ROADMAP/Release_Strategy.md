# Release Strategy — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD (Deliverables_Map.md, "Release strategy") |
| Date | 2026-11-18 |
| Status | DRAFT — final-check sync (2026-11-18, NF-2): §2.2 row "Monitoring of third-party catalogues for tampered copies" removed and §2.1 wording aligned (excluded security work; Development_Roadmap Correction log). Before that: revised after re-review (correction round 2), RD, 2026-11-18 (findings N-2, N-8, N-9, N-14 of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; changes listed in Development_Roadmap.md, Correction log). Earlier: aligned after correction round 1 (OD-4). Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15). **Entry condition not met:** Phase 9 is not accepted and D-075 is pending the sponsor's review. Nothing here is sponsor-approved |
| Inputs used | Decision_Log D-009, D-012, D-076; Research_Standards §12, §25; `/home/claude/research/requirements_report.md` §5 (per-channel restriction table, with URLs); `/home/claude/research/team7_platform_tech.md` §4 (sideloading landscape, developer verification, Play Protect, channels; tags [V] verified from a primary source, [K] known but not re-read, [U] unverified); `/home/claude/out/build_plan.md` (BP) §2.1, §2.3, §3.12, §9.1, §9.2, §9.4, §9.6, §11.2 (only where not removed by System_Architecture §9.7; the full build plan §9.3 is an excluded source and is no longer cited); ADR-009, ADR-010, ADR-012, ADR-014, ADR-015; `PROJECT_CONTROL/Overnight_Open_Decisions.md` (OD-4); API_Specifications §3.2; NFR-COMP-06, NFR-COMP-08; SPIKES/DEVICE_SPIKE_REQUESTS.md (S13, S15) |
| Not available | Phase 7 distribution and licence decisions (Phase 7 team stopped). Research_Standards §12 says the channel strategy is "fixed no earlier than Phase 7"; this document is therefore a **working release plan under D-012 and D-076, not the final channel decision** |
| Limits | No source was re-read today; facts are as Team 7 and the requirements report recorded them on 2026-11-18, with their tags. Store policies of Xiaomi GetApps and Huawei AppGallery were not read ([U]). Not legal advice. Payment, licence keys and monetisation are OUT OF CURRENT SCOPE (Directive Part 6) and are not covered |

## ملخص عربي

نعمل على افتراض أن التوزيع الأول يكون بملف APK مباشرة (موقعنا الخاص و GitHub Releases، ومتوافق مع Obtainium). هذا «افتراض عمل أولي» سجّله D-012، وليس قراراً نهائياً من صاحب المشروع: استراتيجية القنوات لا تُحسم قبل المرحلة 7، وكل قناة تُدرس. نبني من كود واحد عدة «نكهات» للقنوات: نكهة كاملة للتوزيع المباشر فيها المحدِّث الذاتي، وحزمة Extractor Pack منفصلة؛ ونكهة «آمنة للمتاجر» بلا استخراج خاص بالمواقع وبلا محدِّث ذاتي وبلا تثبيت APK؛ ونكهة Google Play إن قُرر لاحقاً، بقيود Play المكتوبة. مفتاح التوقيع يُولَّد offline ويُحفظ في جهاز عتادي مع نسختين مشفّرتين في مكانين، ولا يلمسه وكيل AI أبداً؛ فقدانه يعني استحالة تسجيل الحزمة لدى Google. التسجيل في «التحقق من المطوّر» لدى Google عمل لصاحب المشروع يبدأ بتجميد اسم الحزمة وتوليد المفتاح (Spike S13). الإصدارات تمر بقنوات: داخلي، Beta، مستقر، إصلاح عاجل، مع نشر مرحلي بالنسب ومفتاح إيقاف. محرك yt-dlp يُحدَّث داخل الـ Extractor Pack دون تحديث التطبيق، بملفات Python تُجلب عبر TLS ويُتحقق من بصمتها (hash) وقابلة للتراجع، والكود الأصلي فقط عبر إصدار APK جديد. المحدِّث يعتمد على TLS ومطابقة بصمة SHA-256 وتحقق Android نفسه من توقيع الحزمة (القرار الليلي OD-4، مؤقت بانتظار صاحب المشروع)؛ لا ملف تحديث موقَّع بمفتاح offline ولا مفاتيح مثبتة. القرار النهائي للقنوات ينتظر المرحلة 7.

## 1. Decisions this strategy rests on

| # | Decision | Status | Source |
|---|---|---|---|
| RS-D1 | Direct APK is the initial primary working assumption; every channel is assessed; no feature leaves the baseline because one channel restricts it; restrictions are recorded per channel | In force as a working assumption (D-012, S-1); not a final channel decision, which waits for Phase 7 | D-012; Research_Standards §12 |
| RS-D2 | Licence strategy (b): closed core with permissive libraries; optional, separately distributed GPL-3.0 Extractor Pack, subject to a lawyer's review | Working decision | D-076 (a); BP §2.1; ADR-009 |
| RS-D3 | Register for Google developer verification; sponsor action: freeze the package name, generate and back up the signing key first | Working decision | D-076 (a); BP §2.3 |
| RS-D4 | minSdk 26, targetSdk 36 | Working decision | D-076 (a); BP §2.6 |
| RS-D5 | Channel strategy final only after Phase 7 | Rule | Research_Standards §12 |

## 2. Channels

### 2.1 Facts per channel

| Channel | What it requires or forbids | Effect on us | Evidence tag and source |
|---|---|---|---|
| Direct APK (own website, GitHub Releases; Obtainium-style updaters that track release feeds) | No store review. Developer verification applies to installs on certified devices from the global rollout ("2027 and beyond"); today it covers installs from participating stores in four countries only | Every feature possible; self-update is our responsibility | Channel facts [K] (team7 §4.1 "Channels"); verification [V] team7 §4.1 (developer.android.com/developer-verification/guides and FAQ); requirements_report §5 marks direct APK "unverified today" |
| Self-hosted F-Droid-format repository | Lets own-signed or closed APKs reach F-Droid clients | Second direct channel | [K] team7 §4.1 |
| F-Droid main repository | FLOSS only; no proprietary tracking or ad libraries (incl. Play Services, Firebase, Crashlytics); built from source; extra executable downloads (add-ons, self-update) only with explicit opt-in; no API keys registered by F-Droid; anti-features declared; active development ≥ 3 months | The closed core (RS-D2) is not eligible. The GPL Extractor Pack might be, but F-Droid signs most apps with its own key, which conflicts with the pinned pack certificate the core checks before binding (API_Specifications §3.2) — open question RS-Q4 | [V] f-droid.org/docs/Inclusion_Policy and /Anti-Features (requirements_report §5); signing [V] team7 §4.1 (pinggy article) |
| Google Play | No self-update outside Play; no executable code (dex, JAR, .so) downloaded from outside Play (interpreted code in a VM such as WebView JavaScript excepted if it causes no violation); no use of a service against its terms; `MANAGE_EXTERNAL_STORAGE`: download managers are not among the permitted uses; a temporary exception is possible only through the declaration form; every FGS type declared with a video; `dataSync` only for user-initiated work, UIDT recommended | A Play build has no self-updater, no runtime extractor updates, no binary plug-ins; extractors for sites whose terms forbid downloading are off; storage via SAF and MediaStore only | [V] support.google.com answers 9888379, 10467955, 13392821 (requirements_report §5) |
| Samsung Galaxy Store | 1.1.8 no automatic updates; 3.2.2 and 1.2.8 no downloading of another app (APK) from inside the app; 3.2.7 an app that lets users share or download content they do not own needs the owner's permission with proof | 3.2.7 may exclude a general download manager entirely — ask Samsung before investing; APK install after download disabled in that build | [V] developer.samsung.com/galaxy-store/distribution-guide.html (requirements_report §5) |
| Amazon Appstore | Lists "illegal torrents, emulators, and downloaders" among prohibited content; no DRM circumvention; metadata reviewed | Torrent and media extraction risk rejection; description wording matters | [V] developer.amazon.com policy page (requirements_report §5) |
| Xiaomi GetApps, OPPO, vivo, HONOR, Transsion Palm Store | "Participating stores" in developer verification; own content policies and regional account rules | Policy toward downloaders and torrent clients UNKNOWN | Participation [V], policies [U] (team7 §4.1) |
| Huawei AppGallery | Not in the participating list; Huawei devices without GMS are not "certified", so verification does not apply there | A channel outside verification; policy UNKNOWN | Absence [V], rest [K] (team7 §4.1); requirements_report §5 "unverified" |
| Aptoide, APKPure, Uptodown, APKMirror | Third-party catalogues; re-hosting creates tampered-copy risk | Do not rely on (monitoring for tampered copies removed as excluded security work, System_Architecture §9.7; Development_Roadmap Correction log item 8) | [K] team7 §4.1 |

### 2.2 Channel order (working plan)

| Order | Channel | When | Condition | Source |
|---|---|---|---|---|
| 1 | Own website + GitHub Releases (Obtainium-compatible) | From R1 beta | Package registered or registration attempt documented (S13) | BP §9.2; team7 §4.3 item 6 |
| 2 | Self-hosted F-Droid-format repository | From R1 stable | Same signing key as channel 1 | BP §9.2; team7 §4.3 item 6 |
| 3 | Galaxy Store, Xiaomi GetApps, Huawei AppGallery with a store-safe build | Only after each store's policy is read and, for Samsung, a written answer on clause 3.2.7 | Phase 7 decision (RS-D5) | BP §9.2; requirements_report §5 |
| — | Google Play | Not planned; assessed in Phase 7 | Would need the Play flavour (§3) | D-012; requirements_report §5 |
| — | F-Droid main repository | Not possible for the closed core; pack eligibility open (RS-Q4) | Phase 7 | requirements_report §5 |

## 3. Build flavours per channel

One code base, feature modules switched per flavour (team7 §4.3 item 7; BP §3.12 "store-safe" build). Each restriction below names the policy that causes it, as Research_Standards §12 requires.

| Feature area | `direct` (website, GitHub, own F-Droid repo) | `storesafe` (Galaxy, GetApps, AppGallery, others) | `play` (only if Phase 7 chooses Play) | Policy source |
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

Flavour rules: no flavour adds trackers or ads (NFR-PRIV-01, -02); the same tests run on every flavour, plus a per-flavour manifest diff in CI (NFR-PRIV-06); each flavour that ships has its own registered package or is the same package signed with the same key — decided with S13 (RS-Q2).

## 4. Google developer verification

### 4.1 Facts (team7 §4.1, [V] from developer.android.com/developer-verification and its FAQ, as read on 2026-11-18)

| Fact | Effect |
|---|---|
| Timeline: verifier service June 2026; console APIs July 2026; limited-distribution accounts and the advanced flow August 2026; enforcement from 30 Sep 2026 in Brazil, Indonesia, Singapore and Thailand for installs from participating stores; global rollout "2027 and beyond" | Today direct sideloads are not affected; after the global rollout an unregistered app loses most new users |
| Applies to certified devices on Android 8 (API 26) and above, phones and tablets | Matches minSdk 26 (RS-D4) |
| Off-Play developers register in the Android Developer Console: identity (individual; organisations need D-U-N-S and a verified website), then register each package name by uploading an APK signed with the private key | Package names and keys must exist first (SP-2, SP-3) |
| Full distribution: one-time USD 25. Limited distribution: no ID or fee, capped at 20 devices; limited can be upgraded, not the reverse | Limited distribution is enough for internal builds only |
| A lost signing key means the package cannot be registered; multiple keys per package can be added | Key custody is a continuity issue (§5) |
| Unregistered apps: ADB unaffected; otherwise the "advanced flow" (developer mode, coaching check, restart, one-day wait, biometric confirm); with the flow off, updates to unregistered apps fail | Our self-updater depends on registration after global rollout |
| Developers in comprehensively sanctioned countries cannot verify; Google names no countries; Yemen is under targeted, not comprehensive, US sanctions [K]; Yemen is supported for Play developer registration [V] | Whether the Android Developer Console accepts documents and payment from Yemen is UNKNOWN [U] → S13 |
| Huawei devices without GMS are not certified | Verification does not apply there |

### 4.2 Plan

| Step | Action | Owner | Source |
|---|---|---|---|
| V1 | Freeze final package names: core and Extractor Pack (two names) | Sponsor | BP §2.3 step 1; ADR-009 consequences |
| V2 | Generate and back up signing keys (§5) before any public APK | Sponsor / release manager | BP §2.3 step 2; D-076 (a) |
| V3 | Live registration attempt from the sponsor's location (S13). First route: a Play Console account as an individual, because Yemen support is confirmed there; second route in parallel if the sponsor creates a foreign legal entity: organisation | Sponsor | BP §2.3 step 3; team7 §4.3 item 1 |
| V4 | Until registration completes: limited distribution (≤ 20 devices) for internal testers; direct-APK beta for wider testers while sideloads remain unaffected | Release manager | BP §2.3 step 4; team7 §4.1 |
| V5 | Register debug and beta variants as separate package names or keep them on limited distribution | Release manager | team7 §4.3 item 2; BP §9.1 |
| V6 | Keep channels that do not pass through verification documented on the support site: Huawei without GMS, ADB, an explanation of the advanced flow | Support | BP §2.3 "Do not depend on one path" |

## 5. Signing-key custody

| Item | Rule | Source |
|---|---|---|
| Generation | Offline, on a clean machine that is not connected | BP §9.1 |
| Storage | Hardware token or HSM; there is no separate upload key for raw APKs, so signing happens on a dedicated locked-down machine | BP §9.1; team7 §4.3 item 3 |
| Backup | Two encrypted copies in two separate locations; passphrase split between two people | BP §9.1 |
| Recovery test | Every six months: recover and sign a test build | BP §9.1 |
| Rotation | APK Signature Scheme v3/v3.1 with a lineage [U in BP]; verification allows several keys per package | BP §9.1; team7 §4.1 |
| Succession | Written procedure: who receives the keys if the owner is absent | BP §9.1; BP §10 risk 22 |
| Separate keys | Core APK signing key; Extractor Pack APK signing key (both needed to register the packages, S13). No update-manifest key and no plug-in repository key: the signed manifest and the signed plug-in repository were removed (System_Architecture §9.7 items 4–5; OD-4, approved by sponsor ruling D-078). The licence-key signing key in BP §9.1 is payment-related: OUT OF CURRENT SCOPE | BP §9.1; ADR-015 consequences; Directive Part 6 |
| AI agents | Never hold keys, sign or publish; work in environments without secrets | BP §11.2 rule 4 |
| Release integrity | Publish the SHA-256 of every APK (file integrity, §24; NFR-SAF-05). A detached signature per APK, a published certificate fingerprint and an in-app authenticity screen are anti-tampering / supply-chain work, DEFERRED (§25; OD-4, approved by sponsor ruling D-078) | team7 §4.3 item 4; BP §9.4; ADR-015 |

## 6. Release channels, staged rollout and halting

| Channel | Audience | Cadence [estimate, BP §9.2] | Gate | Notes |
|---|---|---|---|---|
| Nightly / internal | The team | Daily | Every-merge CI gates | Limited distribution (≤ 20 devices) |
| Beta | Volunteer testers | Every two weeks | Nightly gates plus the release-candidate subset of Testing_QA_Plan §8 | Staged rollout by percentage |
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
| T2 plug-ins | JavaScript in `:sandbox` | Added by the user; basic isolation for stability only (ADR-012); author's cadence. No signed plug-in repository (removed: System_Architecture §9.7 item 4, pending the sponsor) | ADR-012 |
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
| RS-R1 | Registration refused or revoked (identity, sanctions screening, complaints) | Register early; two routes; a "clean" core without site extraction; channels outside verification documented | BP §10 risk 1; team7 §4.4 |
| RS-R2 | Signing key lost or leaked | §5 | BP §10 risk 3 |
| RS-R3 | Play Protect flags the app (it downloads and opens APKs) | No restricted permissions; recent targetSdk; no automatic install; help page | BP §10 risk 14; team7 §4.4 |
| RS-R4 | Stores delist after copyright complaints | Direct channels first; mirrors | team7 §4.4 |
| RS-R5 | Hosting, domain or GitHub account closed | Mirrors at different providers; repository backups; no single account | BP §10 risk 21 |
| RS-R6 | Global enforcement date and rules change | Platform track watches dates quarterly (Maintenance_Strategy §3) | team7 §4.4; BP §5.8 |

## 10. Open questions

| # | Question | Needed by | Owner |
|---|---|---|---|
| RS-Q1 | Does the Android Developer Console accept identity documents and the USD 25 payment from Yemen? | R0 (S13) | Sponsor |
| RS-Q2 | One package per flavour or one package with one key? | R0 (with S13) | Sponsor, release manager |
| RS-Q3 | Galaxy Store clause 3.2.7: is a general download manager acceptable? GetApps and AppGallery policies? | Before any store build (Phase 7) | Phase 7 team |
| RS-Q4 | Can the GPL Extractor Pack be offered through F-Droid's main repository, given F-Droid's own signing and the core's expected-certificate check on bind (ADR-009 item 5, kept under §24 credential storage)? | R4 | Phase 7; counsel |
| RS-Q5 | Exact conditions for silent self-update on Android 14–17 | R1 | S15 |
| RS-Q6 | Revocation and appeal rules for verified developers; firm global date | Ongoing | team7 §4.5 [U] |
