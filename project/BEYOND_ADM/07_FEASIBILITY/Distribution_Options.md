# Distribution Options — Download Module (fast track, Wave 1)

| Field | Content |
|---|---|
| Phase | 7 — distribution options report |
| Owner role | Team P (Deliverables_Map: "Distribution options report", Team P, Phase 7) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed. Not legal advice |
| Decisions treated as decided | D-076 (strategy (b); WebView; Android-first JVM core; minSdk 26 / targetSdk 36); **D-077 (do not register as a Google developer; record the consequences)**; D-078 (OD-4: updater integrity = TLS + SHA-256 + Android's own signer rule) |
| Inputs used | `research/team7_platform_tech.md` §4 = **T7**; `research/board_C_review.md` V27–V38, M9, M16–M17 = **BC**; `research/requirements_report.md` §5 (per-channel restriction table with URLs) = **RR**; `out/build_plan.md` §2.3, §3.12, §9 = **BP**; `13_ROADMAP/Release_Strategy.md` = **RS**; ADR-009, ADR-015; Decision_Log D-077; new fetches 2026-11-18: GitHub Releases docs (docs.github.com/en/repositories/releasing-projects-on-github/about-releases), Huawei AppGallery review guidelines (developer.huawei.com/consumer/en/doc/app/50104-03, page undated) |
| Limits | Store policies of Xiaomi GetApps, OPPO, vivo, HONOR, Transsion, Aptoide, APKPure, Uptodown: NOT INVESTIGATED. Huawei: only clause 3.9 read; its intellectual-property section was not in the text retrieved. What has happened on devices since 30 Sep 2026 and the global enforcement date: UNKNOWN (T7 §4.1). Nothing was tested on a device |

## ملخص عربي

قرر الراعي عدم التسجيل كمطوّر لدى Google (D-077). اليوم لا أثر لذلك على التثبيت المباشر: التحقق يُطبَّق حالياً فقط على التثبيت من سبعة متاجر مشاركة في أربع دول. لكن بعد التعميم العالمي («2027 وما بعد»، بلا تاريخ) سيحتاج كل مستخدم جديد على هاتف أو لوح معتمد بـ Android 8 فأعلى إلى ADB أو «المسار المتقدم» (وضع المطوّر، فحص عدم التوجيه، إعادة تشغيل، انتظار يوم كامل، تأكيد ببصمة أو PIN)، والتحديثات تفشل إذا كان المسار مغلقاً. والقرار يغلق عملياً Google Play والمتاجر السبعة المشاركة. ويبقى خطر أن يسجّل طرف آخر اسم حزمتنا لأن الأولوية عند النزاع للمفتاح الأكثر تثبيتاً ثم للأسبق تسجيلاً. للمختبرين: التوزيع المحدود مجاني بلا هوية حتى 20 جهازاً. خطتنا الموصى بها: الموقع + GitHub Releases (مع Obtainium) قناة أولى، ثم مستودع بصيغة F-Droid نستضيفه، ثم Huawei AppGallery ببناء «store-safe» بعد قراءة سياسته كاملة. مفتاح التوقيع يصبح أهم من قبل: هو الإثبات الوحيد لهوية التطبيق، وفقدانه يجبر كل المستخدمين على حذف التطبيق وإعادة تثبيته. نوصي بتجميد اسم الحزمة وتوليد المفاتيح الآن حتى يبقى خيار التسجيل لاحقاً مفتوحاً.

## 1. Summary

| Channel | Usable under D-077? | Main reason |
|---|---|---|
| Own website (direct APK) | **Yes — primary** | No review; works today; after the global phase needs ADB or the advanced flow |
| GitHub Releases (+ Obtainium) | **Yes — primary mirror** | No bandwidth limit stated; 2 GiB per file |
| Self-hosted F-Droid-format repository | **Yes** | Own-signed APKs to F-Droid clients [K] |
| F-Droid main repository | Core: **No** (FLOSS only). Pack: open (RS-Q4) | Inclusion policy |
| Huawei AppGallery | **Possible later** (storesafe flavour) | Not a participating store; clause 3.9 forbids self-update; IP section unread |
| Google Play | **No** | Requires a Play developer account (registration, excluded by D-077); policy also restricts downloaders |
| Samsung Galaxy Store, Xiaomi GetApps, OPPO, vivo, HONOR, Transsion | **No** (in enforcement regions now; globally later) | "Participating stores" in developer verification |
| Amazon Appstore | **No** | Content policy names "downloaders" among prohibited content |
| APKPure, Uptodown, Aptoide, APKMirror | Not a channel we operate; monitor for tampered copies | Policies NOT INVESTIGATED |

## 2. Requirements and prohibitions per channel

| Channel | Requires / forbids | Effect on a downloader | Source |
|---|---|---|---|
| Direct APK (own site) | No store review. Install needs "unknown sources" permission per installer [K]. Play Protect scans unknown apps and may show "send for security check"; an appeal does not remove that prompt. Play Protect warns when targetSdk is more than two levels below the device's | Every feature allowed technically; self-update is ours (ADR-015); yearly targetSdk raise | BC V38, V70 |
| Direct APK, Play Protect enhanced fraud protection | Blocks sideloaded installs from browsers, messaging apps or file managers if the app declares SMS, notification-listener or accessibility permissions, in select markets | The app must never declare those permissions (BP §1.4) | BC V37 |
| Direct APK, restricted settings (Android 13+) | Sideloaded apps cannot use accessibility, notification listener, device admin, overlay, usage access, default dialer/SMS roles until the user lifts the restriction; apps installed via session-based installers are not restricted | Overlay bubble optional; no accessibility link capture | T7 §4.1 [V] |
| GitHub Releases | Up to 1,000 assets per release; each file under 2 GiB; "no limit on the total size of a release, nor bandwidth usage". Trade controls do not name Yemen; sanctioned individuals restricted anywhere | Free primary mirror; Obtainium-style updaters track release feeds [K] | docs.github.com (fetched 2026-11-18); BC V69 |
| Self-hosted F-Droid-format repo | Lets closed or own-signed APKs be delivered through F-Droid clients | Same key as direct channel | T7 §4.1 [K] |
| F-Droid main repository | FLOSS only; no proprietary tracking or ad libraries (incl. Play Services, Firebase, Crashlytics); built from source with FLOSS tools; extra executable downloads (add-ons, self-update) only with explicit opt-in; F-Droid registers no API keys; anti-features declared (hiding them is grounds for rejection); unique application ID; ≥ 3 months active development. About 85% of its catalogue is signed with F-Droid's own keys | Closed core not eligible. The pack might be, but F-Droid signing conflicts with the core's pinned pack certificate (ADR-009 item 5; RS-Q4) | RR §5 (f-droid.org Inclusion_Policy, Anti-Features); T7 §4.1 |
| Google Play | No self-update outside Play; no download of executable code (dex, JAR, .so) from outside Play (interpreted JS in a VM excepted); no use of a service against its terms; `MANAGE_EXTERNAL_STORAGE` not permitted for download managers; each FGS type declared with video; media downloaders generally absent from Play; 1DM+ is on Play | Play flavour would lose self-update, runtime extractor updates, all-files access, site extraction. Excluded anyway by D-077 | RR §5 (Play policy pages 9888379, 10467955, 13392821); T7 §7.1 |
| Samsung Galaxy Store | 1.1.8 no automatic updates; 3.2.2 and 1.2.8 no downloading another app (APK) from inside the app; 3.2.7 an app that lets users share or download content they do not own needs the owner's permission with proof | 3.2.7 may exclude a general download manager entirely. Participating store → needs verification | RR §5 (developer.samsung.com distribution guide); T7 §4.1 |
| Huawei AppGallery | Clause 3.9: the app "does not download, install, or execute code that may modify, replace, or update app features or functions from other sources", does not update automatically before review, and must use AppGallery's update components. Not a participating verification store; Huawei devices without GMS are not "certified" [K] | storesafe flavour: updater off, no runtime extractor updates, no pack mention. IP section (9) not read — read before any submission | developer.huawei.com 50104-03 (fetched 2026-11-18, undated); T7 §4.1 |
| Xiaomi GetApps, OPPO App Market, vivo V-Appstore, HONOR App Market, Transsion Palm Store | Participating stores in developer verification; content policies NOT INVESTIGATED | Excluded under D-077 in enforcement regions | T7 §4.1 [V participation] |
| Amazon Appstore | Lists "illegal torrents, emulators, and downloaders" among prohibited content; forbids DRM bypass; metadata reviewed | Torrent and media features at high rejection risk; not planned | RR §5 (developer.amazon.com content policy) |
| APKPure, Uptodown, Aptoide, APKMirror | APKMirror hosts only apps also on Play [K]; re-hosting by others creates tampered-copy risk | Publish the signing-certificate fingerprint; in-app "check this copy" screen (BP §9.4) | T7 §4.1 [K] |

## 3. Developer verification: facts and timeline

| # | Fact | Source |
|---|---|---|
| F1 | June 2026 verifier service; July 2026 status/console APIs; August 2026 limited-distribution accounts and the advanced flow; **30 Sep 2026** enforcement in Brazil, Indonesia, Singapore and Thailand; **"2027 and beyond"** global rollout to all apps on certified devices, extending to all third-party stores. No global date | BC V27 (developer.android.com/developer-verification, guides updated 2026-08-18) |
| F2 | First phase covers installs from seven participating stores only (Google Play, Galaxy Store, Xiaomi GetApps, OPPO, vivo, HONOR, Transsion Palm Store); sideloads and other stores not affected yet. A 4 Oct 2026 article calls it an identity check at seven stores, not a sideloading ban | BC V28 (FAQ updated 2026-11-17) |
| F3 | Applies to certified devices on Android 8 (API 26)+; off-Play enforcement on phones and tablets only | BC V29 |
| F4 | Full distribution US$25 one-time; individual needs government photo ID, proof of address, verified e-mail and phone; organisation needs D-U-N-S (up to 28 days) and a verified website | BC V30, V31, D4 |
| F5 | **Limited distribution: no ID, no fee, up to 20 devices**; can be upgraded to full, not the reverse | BC V30 |
| F6 | Package registration needs proof of the signing key; a lost key means the package cannot be registered; several keys per package allowed. **If two parties claim a package name, priority goes to the key with most known installs, otherwise to the first to register** | BC V32 |
| F7 | Unregistered apps: **ADB installs unaffected**. Otherwise the **advanced flow**: enable developer mode, confirm not being coached, restart and re-authenticate, **wait one day**, confirm with biometrics/PIN, then allow installs for 7 days or indefinitely; a warning still shows. **With the flow off, updates to unregistered apps fail** | BC V33 |
| F8 | Developers in comprehensively sanctioned countries cannot verify; the check does not run on devices located in those countries | BC V34 |
| F9 | Whether the Android Developer Console accepts identity documents and the fee from Yemen | UNKNOWN (T7 §4.5; BC M16) |
| F10 | An "open-source registry" path is listed on the overview page; its guide could not be fetched | BC M9 |

## 4. Consequences of D-077 (no registration)

### 4.1 By period

| Period | Direct APK (site, GitHub, own F-Droid repo) | Participating stores and Play | Testers |
|---|---|---|---|
| **Now → global phase** | No effect: sideloads are outside the first phase (F2) | Closed in BR/ID/SG/TH now; Play needs a developer account in any case | Plain sideload |
| **After the global phase ("2027 and beyond")** | Every new user on a certified Android 8+ phone or tablet needs ADB or the one-day advanced flow (F7). Existing users keep the app, but **updates fail whenever the advanced flow is off** (for example after a 7-day allowance lapses) | Closed everywhere | **Free limited distribution, up to 20 devices** (F5); or ADB |
| Unaffected at any time | ADB installs; non-certified devices such as Huawei without GMS [K]; TV and other non-phone form factors off-Play (F3); devices in comprehensively sanctioned countries (F8) | — | — |

### 4.2 Consequence list (for the sponsor and the Risk list in Technical_Feasibility §5)

| # | Consequence | Severity | Evidence |
|---|---|---|---|
| C-1 | After the global phase, new-user acquisition requires developer mode plus a one-day wait; most users are unlikely to complete it [inference] | Critical for reach | F7; BC D4 "Do not register" row |
| C-2 | Self-updates (ADR-015) and Extractor Pack updates fail for users whose advanced-flow allowance is off. Our sources do not say whether in-app `PackageInstaller` updates are treated differently; assume they fail | High | F7; ADR-015 item 6 |
| C-3 | Google Play and the seven participating stores are unavailable (now in four countries, later globally) | High | F2, F1 |
| C-4 | **Package-name capture**: another party (for example a repackager) could register our package name with their own key; priority goes to most installs, else first registration. Once captured, our own APK under that name may be treated as unregistered or conflicting [inference] | High | F6 |
| C-5 | If D-077 is reversed later, lead times apply: individual ID + proof of address; organisation D-U-N-S up to 28 days; Yemen eligibility and fee payment unknown (F9). The key must still exist (F6) | Medium | F4, F9 |
| C-6 | Phone-to-phone offline update (N-106, R5) is subject to the same flow on the receiving phone | Medium | BC M17; ADR-015 item 6 |
| C-7 | Upside: the developer's identity is not tied to the package in Google's registry (Legal_Restrictions_Report §8); no Google-side revocation of a registration can happen | — | T7 §4.2, §4.4 |
| C-8 | Spike S13 (registration attempt from Yemen) and roadmap step SP-4 / CP-4 lose their purpose. Proposed: suspend S13, or narrow it to an eligibility check without registering (sponsor's choice) | — | Dependency_Map S13, SP-4 |

### 4.3 Mitigations that stay within D-077

1. Freeze both package names now (core, pack) and generate and back up the signing keys now (SP-2, SP-3 remain valid): this keeps registration possible later and limits C-4 and C-5.
2. Install-help page (Arabic and English): unknown-sources permission, Play Protect prompts, and — when the global phase starts — the advanced flow with a clear note that choosing "7 days" makes later updates fail (C-2).
3. The updater detects a failed install and explains why, with a link to the help page (proposed addition to ADR-015).
4. Watch the verification FAQ quarterly (BP §5.8 "Platform" track) and set a **decision point for the sponsor** as soon as Google announces a global date: revisit D-077 at least 60 days before it [estimate of lead time: D-U-N-S up to 28 days plus key registration].
5. Use free limited distribution (20 devices) for testers once their region is under enforcement. Note: limited distribution still needs an Android Developer Console account, though without ID or fee (F5); D-077's log entry says it "remains possible". Sponsor to confirm this reading.
6. Publish the signing-certificate fingerprint on the website and in-app (BP §9.4).

## 5. Per-channel build flavours

One code base, feature modules switched per flavour (T7 §4.3 item 7; RS §3). Under D-077 the `play` flavour is dormant.

| Feature area | `direct` (site, GitHub, own F-Droid repo) | `storesafe` (Huawei AppGallery; others only if D-077 is reversed) | `play` (dormant) | Policy source |
|---|---|---|---|---|
| Self-updater (ADR-015) | On | Off | Off | Huawei 3.9; Galaxy 1.1.8; Play |
| Install APK after download | On, system confirmation | Off | User-confirmed only | Galaxy 3.2.2/1.2.8; Huawei 3.9 (code from other sources) |
| Extractor Pack mention and IPC binding | On | Off (no mention) | Off | BP §3.12; Play ToS rule |
| Runtime yt-dlp / T1 rule updates | On | T1 data rules only, if the store permits; NOT INVESTIGATED | Off | Huawei 3.9; Play executable-code rule |
| All-files access | Opt-in | Per store policy (UNKNOWN) | Off | Play `MANAGE_EXTERNAL_STORAGE` policy |
| Torrent | On | Per store policy (UNKNOWN; Amazon prohibits) | Off by default | RR §5 |

Package identity per flavour (RS-Q2) is still open; recommendation: one package name and one key for `direct`; a separate package name for `storesafe` so that a store's own signing or update rules never collide with direct installs [inference; decide with the release manager].

## 6. Signing-key custody

Under D-077 the signing key is the **only** proof that an update comes from us: there is no registry entry to fall back on. Android refuses an update not signed with the installed app's certificate [K: platform behaviour, not re-read; OD-4], so a lost key forces every user to uninstall (losing app data) and reinstall a new package, and a later registration of the old package becomes impossible (F6).

| Item | Rule | Source |
|---|---|---|
| Keys | Core APK key; Extractor Pack APK key; debug/beta keys separate. No update-manifest key and no plug-in repository key (removed, OD-4/OD-2, approved by D-078) | RS §5; BP §9.1 |
| Generation | Offline, on a clean machine not connected to the network | BP §9.1 |
| Storage | Hardware token or HSM; signing on a locked-down dedicated machine (no separate upload key exists for raw APKs) | BP §9.1; T7 §4.3 |
| Backups | Two encrypted copies in two separate geographic locations; passphrase split between two people | BP §9.1 |
| Recovery test | Every 6 months: restore and sign a test build | BP §9.1 |
| Rotation | APK Signature Scheme v3/v3.1 with a lineage [U in BP] | BP §9.1 |
| Succession | Written procedure: who receives the keys if the owner is unavailable (single-developer risk, BP §10 risk 22) | BP §9.1 |
| Publication | Certificate fingerprint on the website and in the app | BP §9.4 |

Hardware cost of tokens: NOT INVESTIGATED (Cost_Infrastructure_Assessment §2).

## 7. Recommended channel plan

| Order | Channel | From | Condition |
|---|---|---|---|
| 1 | Own website + GitHub Releases (Obtainium-compatible), with at least two mirrors at different providers and jurisdictions | R1 beta | Package names frozen; keys generated and backed up; install-help page live |
| 2 | Self-hosted F-Droid-format repository, same key | R1 stable | — |
| 3 | Extractor Pack: separate download page with full source; same mirrors | R4 | Counsel's opinion (Legal_Licensing_Review L1–L3); S4, S12 |
| 4 | Huawei AppGallery, `storesafe` flavour | Not before R2; decision at the R2 gate | Full AppGallery policy read (IP section); written answer from Huawei if a general download manager or torrent client is acceptable |
| 5 | F-Droid main repository for the pack only | R4 or later | RS-Q4 resolved (certificate check vs F-Droid signing) |
| — | Google Play, Galaxy Store and other participating stores | Not planned | Only if the sponsor reverses D-077; then read each store's policy (Samsung 3.2.7 first) |
| — | Amazon Appstore | Not planned | Policy names downloaders as prohibited |
| Testers | Sideload now; limited distribution (20 devices) where enforcement applies | R0 onward | Sponsor confirms that a no-ID limited account is within D-077 |

## 8. Changes proposed to Phases 8–10 (not edited here)

| File | Change |
|---|---|
| `13_ROADMAP/Release_Strategy.md` RS-D3, §2.2 row 1 condition, §4.2 plan, §5 "Separate keys" ("needed to register"), RS-R1 | Replace "register for developer verification" with D-077: unregistered; keys and names frozen anyway; limited distribution for testers; decision point when Google announces the global date |
| `13_ROADMAP/Release_Strategy.md` §2.1 | Add Huawei clause 3.9 (fetched 2026-11-18) and Amazon's "downloaders" prohibition; mark Galaxy and the other participating stores "excluded under D-077" |
| `13_ROADMAP/Dependency_Map.md` S13, SP-4, CP-4; `Development_Roadmap.md` R0 exit item 4, RR-4 | Suspend S13/SP-4 or narrow to an eligibility check; R0 exit keeps names and keys, drops "registration attempted" |
| `09_SYSTEM_ARCHITECTURE/ADR/ADR-015` | Consequence: after the global phase, installs fail while the advanced flow is off; updater detects and explains |
| `09_SYSTEM_ARCHITECTURE/ADR/ADR-009` Consequences | "freeze and register" → "freeze" (D-077) |
