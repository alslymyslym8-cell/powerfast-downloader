# Board Review C — Team 7 (platform and technical ground truth) and Team 8 (user needs and innovations)

Reviewer: Board member C (Android platform engineering, security, law, business).
Review date: 18 November 2026. Research-only phase; no code.

Conventions used here:

- "Fetched" means the board member read the page this session; the URL is given.
- "Board member recollection — unverified" marks anything the board member believes but did not source this session. Do not build on it.
- Nothing in this review is legal advice.
- Sources are paraphrased.

---

## 1. Verdicts

### Team 7 — `team7_platform_tech.md`: ACCEPTED WITH CONDITIONS

Reasons for acceptance:

- 47 of 61 Team 7 claims checked were confirmed (6 partial, 3 failed, 5 unverifiable); no fabricated source was found.
- The tagging discipline ([V]/[K]/[U]) is honest. Three items the team marked [K] were confirmed by the board (background-start exemptions, Android 14 zip validation, targeted nature of Yemen sanctions).
- The core architecture conclusion (a resumable engine hosted by interchangeable execution hosts) follows from the verified platform rules.

Reasons for conditions:

- One mandatory platform rule is missing: a user-initiated data transfer job must declare a network constraint (correction C1).
- One library fact is wrong in substance: the Python version inside youtubedl-android (C2).
- The target-SDK recommendation (ship at 36) omits three target-36 consequences, one of which changes Arabic text rendering (C3).
- The identity requirements for an individual developer are understated, which matters for a Yemen resident (C4).
- The PayPal statement is unsupported and partly contradicted by PayPal's own Yemen page (C5).
- A verified 16 KB-compliant torrent wrapper (jlibtorrent) documented by Team 5 was ignored (C6).
- Several platform topics the board asked about are absent: Private Space, media permissions, package stopped state, background network restrictions, Play Protect old-SDK warning (section 4).
- Internal conflict: "never download executable code outside the APK" versus the report's own runtime-updated extractor options (contradiction X9).

### Team 8 — `team8_user_needs.md`: ACCEPTED WITH CONDITIONS

Reasons for acceptance:

- Sections 0–5 (method, unmet needs, Yemen context, market, adjacent categories) are candid about limits, cite their evidence, and are usable for prioritisation.
- The team itself warns that "not found" covers about a dozen product descriptions only.

Reasons for conditions:

- Section 6 does not survive cross-checking. Of 50 innovations, only 15 remain "not found" after grepping the sibling reports in the same folder; 8 already exist in a named Android app and 27 partially exist. The "Result" column of section 6 is struck and replaced by the board's table (section 5).
- Five specific "not found" statements are contradicted by Teams 2 and 4 (X1–X5).
- Three proposals conflict with verified platform rules: resume-on-boot (innovation 3), SMS/USSD reading (16) and SMS intake (33).
- Demand evidence is thin (no Reddit, XDA, 4PDA, Arabic forums; three or four Play reviews per app). Priorities in section 7 are hypotheses, not findings.
- No feasibility or platform-cost rating was given per innovation; the board supplies one.

---

## 2. Verification table

Verdict key: CONFIRMED / PARTIAL (true but stale or materially incomplete) / FAILED (wrong, contradicted, or a mandatory fact omitted) / UNVERIFIABLE (board could not check this session).

Totals: 70 claims checked — 51 confirmed, 6 partial, 8 failed, 5 unverifiable.

### 2.1 Android platform (Team 7 section 1–2)

| # | Claim | Source fetched by the board | Verdict |
|---|---|---|---|
| V1 | `dataSync` and `mediaProcessing` foreground services: 6 h per 24 h, per type, shared by all the app's services of that type, for apps targeting API 35+ | https://developer.android.com/develop/background-work/services/fgs/timeout (updated 2026-11-16) | CONFIRMED |
| V2 | At the limit the system calls `Service.onTimeout(int, int)`; the service has a few seconds to stop, otherwise a fatal `RemoteServiceException` | same; https://developer.android.com/about/versions/15/behavior-changes-15 | CONFIRMED. Note: the service-types page describes the failure as an ANR for `mediaProcessing`. Google's pages disagree on the label; treat it as "the app dies". |
| V3 | Timer resets when the user brings the app to the foreground; with budget spent, starting another throws `ForegroundServiceStartNotAllowedException` | same | CONFIRMED |
| V4 | Target 35+: a `BOOT_COMPLETED` receiver cannot start `dataSync`, `camera`, `mediaPlayback`, `phoneCall`, `mediaProjection`, `microphone` services | https://developer.android.com/about/versions/15/behavior-changes-15 (updated 2026-10-28) | CONFIRMED. The exception is `ForegroundServiceStartNotAllowedException`. |
| V5 | Target 35+: `SYSTEM_ALERT_WINDOW` exemption needs a visible overlay window | same | CONFIRMED |
| V6 | Background foreground-service starts are blocked on Android 12+ except listed exemptions such as exact alarm, notification interaction, battery-optimisation exemption (Team 7 tagged [K]) | https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start (updated 2026-11-16) | CONFIRMED. The list also includes boot broadcasts (subject to V4), high-priority FCM, and apps allowed to start activities from the background. |
| V7 | `systemExempted` type is available to apps holding an exact-alarm permission | https://developer.android.com/develop/background-work/services/fgs/service-types (updated 2026-11-16) | PARTIAL. The eligibility line exists. Board member recollection — unverified: the full wording restricts it to continuing alarms. It must not be read as a download host. |
| V8 | User-initiated data transfer (UIDT) jobs: Android 14 (API 34)+, `RUN_USER_INITIATED_JOBS`, `setUserInitiated(true)`, no Jetpack wrapper | https://developer.android.com/develop/background-work/background-tasks/uidt (updated 2026-10-28) | CONFIRMED |
| V9 | UIDT can be scheduled only while the app is visible or may start activities from the background; an activity in Recents does not count; otherwise `RESULT_FAILURE` | same; https://developer.android.com/reference/android/app/job/JobInfo.Builder | CONFIRMED |
| V10 | UIDT network constraint | https://developer.android.com/reference/android/app/job/JobInfo.Builder (`setUserInitiated`) | FAILED (omission). The reference says a user-initiated job must specify a required network through `setRequiredNetwork` or `setRequiredNetworkType`; scheduling a job with a network constraint also needs `ACCESS_NETWORK_STATE`. Team 7 lists the setter only as "allowed". |
| V11 | UIDT is not subject to App Standby quotas; a notification is mandatory; estimated bytes inform run time | UIDT guide; `JobInfo.Builder` reference | CONFIRMED. The reference adds: maximum priority, cannot be changed. |
| V12 | UIDT stop conditions (constraint lost, ran longer than needed, thermal, low memory); Task Manager Stop kills the process with no callback and no reschedule | UIDT guide | CONFIRMED |
| V13 | Android 16, all apps: jobs started while visible that continue hidden, and jobs running alongside a foreground service, obey the runtime quota; WorkManager and `DownloadManager` affected | https://developer.android.com/about/versions/16/behavior-changes-all (updated 2026-10-28) | CONFIRMED. Gap: the page does not say whether UIDT jobs are exempt from this change; the reference page says UIDT is not subject to quotas. Needs a device test. |
| V14 | `STOP_REASON_TIMEOUT_ABANDONED`; `getPendingJobReasonsHistory` | same | CONFIRMED |
| V15 | Android 17 is available; API level 37; QPR1/QPR2 betas listed | https://developer.android.com/about/versions/17 (updated 2026-07-01); https://www.techrepublic.com/article/news-android-17-pixel-rollout/ (19 Jun 2026) | CONFIRMED. Press dated 19 Jun 2026 reports the stable rollout to Pixel phones in progress. |
| V16 | Android 17, all apps: memory limiter, `usesCleartextTraffic` deprecation plan, cross-profile loopback block, implicit URI grants removed in Android 18 | https://developer.android.com/about/versions/17/behavior-changes-all (updated 2026-11-09) | CONFIRMED |
| V17 | Target 37: `ACCESS_LOCAL_NETWORK`, Certificate Transparency default, ECH, read-only native libraries, large-screen opt-out removed, `IntentSender` hardening | https://developer.android.com/about/versions/17/behavior-changes-17 (updated 2026-11-11) | CONFIRMED. Omitted by Team 7: background-audio hardening (matters for a built-in player and completion sounds). |
| V18 | Target 35 enforces edge-to-edge; recommendation to ship at target 36 | https://developer.android.com/about/versions/16/behavior-changes-16 (updated 2026-10-28) | PARTIAL. Edge-to-edge is confirmed. The recommendation omits that at target 36 the edge-to-edge opt-out is disabled, predictive back is on by default (`onBackPressed` no longer called), and `elegantTextHeight` is ignored with the Arabic "UI font" discontinued. |
| V19 | Target 35: TLS 1.0/1.1 disallowed | Android 15 behaviour-changes page | CONFIRMED |
| V20 | Minimum installable `targetSdkVersion` is 24 on Android 15+ | https://developer.android.com/about/versions/15/behavior-changes-all (updated 2026-10-28) | CONFIRMED from the primary source (Team 7 used a secondary one). |
| V21 | 16 KB pages: NDK r28+, AGP 8.5.1+, Play requirement from 1 Nov 2025, Android 16 compatibility dialog | https://android-developers.googleblog.com/2025/07/transition-to-16-kb-page-sizes-android-apps-games-android-studio.html ; Android 16 all-apps page | CONFIRMED |
| V22 | Android 16: predictive back with 3-button navigation; `announceForAccessibility` deprecated | Android 16 all-apps page | CONFIRMED |
| V23 | `MANAGE_EXTERNAL_STORAGE`: all shared storage, `MediaStore.Files`, roots of SD and USB-OTG, direct paths; no write to `Android/data`; requested through the all-files settings screen | https://developer.android.com/training/data-storage/manage-all-files (updated 2026-11-13) | CONFIRMED. "Play review does not apply off-Play" is an inference; the page is silent on non-Play apps. |
| V24 | SAF tree picker on Android 11+ cannot grant the internal root, the root of "reliable" SD volumes, or `Download`; `Android/data` and `Android/obb` are off limits | https://developer.android.com/training/data-storage/shared/documents-files (updated 2026-11-13) | CONFIRMED |
| V25 | Persistable URI grants; `ACTION_CREATE_DOCUMENT` never overwrites; `DocumentFile.canWrite()` unreliable | same | CONFIRMED |
| V26 | Target 34: `ZipFile`/`ZipInputStream` throw on `..` or leading `/` (Team 7 tagged [K]) | https://developer.android.com/about/versions/14/behavior-changes-14 | CONFIRMED. Opt-out exists via `ZipPathValidator.clearCallback()`. |

### 2.2 Sideloading and developer verification (Team 7 section 4)

| # | Claim | Source fetched by the board | Verdict |
|---|---|---|---|
| V27 | Timeline: August 2026 limited distribution and advanced flow; 30 Sep 2026 enforcement in Brazil, Indonesia, Singapore, Thailand; global in 2027 with no date | https://developer.android.com/developer-verification/guides (updated 2026-08-18); https://developer.android.com/developer-verification | CONFIRMED |
| V28 | First phase covers installs from seven participating stores only; direct sideloads and other stores not yet affected | https://developer.android.com/developer-verification/guides/faq (updated 2026-11-17); guides page | CONFIRMED. A 4 Oct 2026 press article calls it an identity check at seven stores, not a sideloading ban: https://www.notebookcheck.net/Google-implements-Android-s-new-mandatory-sideloading-rules-officially-in-four-countries.1415672.0.html |
| V29 | Certified devices on Android 8+; off-Play enforcement on phones and tablets only | FAQ; overview page | CONFIRMED |
| V30 | Full distribution: one-time US$25. Limited distribution: no ID, no fee, 20 devices; can move to full, not back | FAQ; guides | CONFIRMED |
| V31 | Identity requirements | https://developer.android.com/developer-verification/guides/full-distribution | PARTIAL. Organisation requirements (D-U-N-S, verified website) are right. Omitted: an individual needs a government photo ID, a proof-of-address document (utility bill, bank or card statement, and similar), and an email and phone number each verified by one-time code; documents vary by location. |
| V32 | Package registration by signing-key proof; lost key means the package cannot be registered; several keys allowed | https://developer.android.com/developer-verification/guides/android-developer-console ; FAQ | CONFIRMED. Omitted: when two parties claim a package name, priority goes to the key with most known installs, otherwise first to register. |
| V33 | ADB installs unaffected; advanced flow (developer mode, coaching check, restart and re-authenticate, one-day wait, biometric/PIN, 7 days or indefinite); updates to unregistered apps fail with the flow off | FAQ | CONFIRMED |
| V34 | Developers in sanctioned countries cannot verify; checks do not run on devices located in comprehensively sanctioned countries; no country list | FAQ | CONFIRMED |
| V35 | Yemen is supported for Play developer and merchant registration (USD) | https://support.google.com/googleplay/android-developer/answer/9306917 | CONFIRMED |
| V36 | Yemen is under targeted, not comprehensive, US sanctions (Team 7 tagged [K]) | https://ofac.treasury.gov/sanctions-programs-and-country-information/yemen-related-sanctions | CONFIRMED. The programme is list-based (Executive Order 13611, 31 CFR Part 552). Whether Google treats Yemen as eligible in the Android Developer Console remains unknown. |
| V37 | Play Protect blocks installs from browsers, messaging apps or file managers when the app declares SMS, notification-listener or accessibility permissions, in select markets | https://developers.google.com/android/play-protect/warning-dev-guidance | CONFIRMED from Google's own page (Team 7 used press). |
| V38 | Play Protect shows scan prompts for unknown apps (Team 7 tagged [K]) | same | CONFIRMED. An appeal does not remove the "send for security check" prompt. |

### 2.3 Libraries and licences (Team 7 sections 3 and 5)

| # | Claim | Source fetched by the board | Verdict |
|---|---|---|---|
| V39 | OkHttp: Apache-2.0; no HTTP/3; newest version read was 5.3.1 | https://github.com/square/okhttp | PARTIAL. Licence and absence of HTTP/3 confirmed; the README now names 5.5.1, so the version is stale (Team 7 warned a newer one might exist). Minimum Android API 21. |
| V40 | Cronet is under a BSD-style licence (tagged [K]) | https://chromium.googlesource.com/chromium/src/+/main/LICENSE | CONFIRMED (BSD 3-clause, The Chromium Authors). |
| V41 | aria2 is GPL-2.0; Android build notes use NDK r21e | https://github.com/aria2/aria2 | CONFIRMED. Whether it is "or later" and the scope of the OpenSSL exception were not readable; board member recollection — unverified: GPL-2.0-or-later with an OpenSSL linking exception. |
| V42 | libtorrent4j is MIT; libtorrent is BSD | https://github.com/aldenml/libtorrent4j ; https://raw.githubusercontent.com/arvidn/libtorrent/RC_2_0/LICENSE | CONFIRMED (BSD 3-clause, Arvid Norberg; bundled parts under Boost licence and others). |
| V43 | jlibtorrent: MIT, 16 KB-compatible native libraries, minimum SDK 24 (Team 5's claim) | https://github.com/frostwire/frostwire-jlibtorrent | PARTIAL for Team 7: the claim is CONFIRMED, but Team 7 never mentions jlibtorrent and leaves torrent 16 KB status as unknown. |
| V44 | youtubedl-android is GPL-3.0; yt-dlp updated at runtime; ffmpeg and aria2c are optional modules | https://github.com/yausername/youtubedl-android | CONFIRMED. The README also requires `extractNativeLibs="true"`. |
| V45 | youtubedl-android bundles Python 3.8 | same; https://github.com/yt-dlp/yt-dlp | FAILED. The README text does say 3.8, but yt-dlp states it supports Python 3.11+ only, and Team 6 records Python 3.11.10 from the release notes. The README line is stale; Team 7 repeated it as verified. |
| V46 | yt-dlp is under the Unlicense | https://github.com/yt-dlp/yt-dlp | CONFIRMED. Nuance omitted by Team 7: the PyInstaller release binaries are GPLv3+ combined works; full YouTube support needs yt-dlp-ejs plus an external JavaScript runtime (deno, node, bun or QuickJS). |
| V47 | NewPipeExtractor is GPL-3.0 (tagged [K]) | https://github.com/TeamNewPipe/NewPipeExtractor | CONFIRMED (version 3 or later). Five services only. |
| V48 | FFmpeg is LGPL-2.1+ by default and GPL when built with GPL parts; LGPL use in a closed app needs dynamic linking, relinkability and notices | https://ffmpeg.org/legal.html | PARTIAL. Licence facts confirmed. The FFmpeg checklist also asks for: no `--enable-nonfree`; distributing the exact FFmpeg source and configure line; credit in the about box and licence terms; no reverse-engineering ban in the EULA; no GPL libraries (libx264 named). The page also warns of patent claims on commercial products. |
| V49 | Media3 is Apache-2.0 (tagged [K]) | https://github.com/androidx/media3 (fetch failed) | UNVERIFIABLE. Board member recollection — unverified: Apache-2.0. |
| V50 | GeckoView is MPL-2.0 (tagged [K]) | https://firefox-source-docs.mozilla.org/mobile/android/geckoview/index.html | UNVERIFIABLE. The page names no licence. Board member recollection — unverified: MPL-2.0. |
| V51 | GPL libraries cannot be linked into a closed app; alternatives are open-sourcing, a separate optional companion APK, or a proprietary extractor | Licence texts above; board judgement | CONFIRMED as a general statement, and correctly referred to counsel. Incomplete list of alternatives: see section 6, decision D1. |
| V52 | FFmpegKit repository archived 2 Jul 2026; LGPL-3.0 wrapper | not re-fetched | UNVERIFIABLE this session. Teams 6 and 7 agree with each other. |

### 2.4 Payments (Team 7 section 7)

| # | Claim | Source fetched by the board | Verdict |
|---|---|---|---|
| V53 | Paddle cannot work with sellers in Yemen | https://www.paddle.com/help/start/intro-to-paddle/which-countries-are-supported-by-paddle | CONFIRMED. Paddle also blocks purchases and downloads for buyers in unsupported regions, which would cut off Yemeni customers even if the seller were elsewhere. |
| V54 | Lemon Squeezy: no bank payout to Yemen, purchases from Yemen blocked, sign-ups closed, shutdown 31 Mar 2027 | https://docs.lemonsqueezy.com/help/getting-started/supported-countries | CONFIRMED |
| V55 | Stripe is not available to Yemen-resident businesses (tagged [K]) | https://stripe.com/global | CONFIRMED. Yemen, Türkiye, Egypt and Saudi Arabia are not listed; the UAE is. |
| V56 | PayPal merchant accounts are not available to Yemen-resident businesses (tagged [K]) | https://www.paypal.com/ye/webapps/mpp/home | FAILED verification. PayPal runs a Yemen site whose text says an account is needed to send and to receive payments. It says nothing on business accounts or withdrawal. The claim is unproven either way; a live account test is required. |
| V57 | Gumroad availability for Yemen | https://gumroad.com/help/article/260-your-payout-settings-page | UNVERIFIABLE. Team 7 does not cover Gumroad; the help page lists no countries. Payouts run through Stripe or PayPal, so V55 and V56 decide it. |
| V58 | Crypto acceptance; regional resellers as used by IDM | not re-fetched | UNVERIFIABLE this session. Team 7 already tags crypto [U]. |

### 2.5 Legal cases (Team 7 section 7)

| # | Claim | Source fetched by the board | Verdict |
|---|---|---|---|
| V59 | October 2020: GitHub removed youtube-dl after an RIAA notice resting on DMCA §1201; reinstated in November 2020; GitHub added expert review and a dispute step | https://www.eff.org/deeplinks/2020/11/github-reinstates-youtube-dl-after-riaas-abuse-dmca (17 Nov 2020) | CONFIRMED. The exact reinstatement date (16 Nov) is not in the cited article. |
| V60 | Hamburg Regional Court (2023) and the Higher Regional Court of Hamburg (reported 27 Nov 2024) held host Uberspace liable for hosting youtube-dl's site | https://torrentfreak.com/court-rejects-appeal-of-youtube-dl-hosting-provider-uberspace-241127/ | CONFIRMED. Plaintiffs were Sony, Warner and Universal; the site went offline in 2023 under threat of a €250,000 fine; a further appeal was undecided. |
| V61 | Yout v. RIAA: district court dismissed Yout's suit; appeal pending | https://www.digitalmusicnews.com/2026/04/13/yout-v-riaa-cox-decision/ ; https://torrentfreak.com/yout-com-hopes-supreme-courts-cox-ruling-helps-its-case-riaa-disagrees/ (3 Apr 2026) | CONFIRMED. Dismissal at the end of 2022 (Judge Underhill); appeal before the Second Circuit, docket 22-2760; still pending in April 2026. One board search on 18 Nov 2026 surfaced no decision; that is not proof that none exists. |

### 2.6 Team 8 claims and board's own checks

| # | Claim | Source | Verdict |
|---|---|---|---|
| V62 | Team 8: Android 15 caps `dataSync` at 6 h; UIDT jobs avoid standby quotas | V1, V11 | CONFIRMED |
| V63 | Team 8 innovation 3: "resume on boot" | V4 | FAILED as worded. A `dataSync` service cannot be started from boot at target 35+. Only a job or a user-tapped notification can resume. |
| V64 | Team 8 innovation 35: no MCP interface on Android | `team4_android.md` line 464 (Gopeed Android: MCP endpoint, confirmed from the app's strings) | FAILED |
| V65 | Team 8 innovation 9: dual-network download not found in any app | `team4_android.md` lines 106 and 1307 (Turbo Download Manager: Wi-Fi + cellular + Ethernet for one file, confirmed) | FAILED |
| V66 | Team 8 innovation 13: no data limit in any app | `team2_idm_1dm.md` line 461 (1DM: daily download limit / data usage limit, confirmed) | FAILED (a budget with expiry is still new; a cap is not) |
| V67 | Team 8 innovation 38: no error explainer with fixes | `team4_android.md` line 579 (AB Download Manager: per-error explanation and suggested fix, confirmed) | FAILED |
| V68 | Team 8 innovation 16: reading operator SMS is "sensitive" | V37 | CONFIRMED, and understated: declaring SMS permissions gets a sideloaded APK blocked by Play Protect in select markets. |
| V69 | Board check: GitHub trade-control restrictions name Crimea, Donetsk, Luhansk and North Korea; Yemen is not named; sanctioned individuals are restricted wherever located | https://docs.github.com/en/site-policy/other-site-policies/github-and-trade-controls | CONFIRMED |
| V70 | Board check: Play Protect warns when an app's target SDK is more than two API levels below the device's | https://developers.google.com/android/play-protect/warning-dev-guidance | CONFIRMED |

---

## 3. Numbered corrections

**Team 7**

- **C1 (V10).** Add to section 1.1: every UIDT job must carry a network constraint, and the app needs `ACCESS_NETWORK_STATE` to schedule it. Consequence for the design: a UIDT job is stopped when its network constraint is lost, so "Wi-Fi only" versus "any network" is a job-level decision, and a dual-network download cannot rely on one job's `getNetwork()`.
- **C2 (V45).** Replace "bundles Python 3.8" with: the README still says 3.8, but yt-dlp requires Python 3.11 or newer and Team 6 records 3.11.10 from release notes. Add that YouTube extraction also needs a JavaScript runtime and yt-dlp-ejs, which increases size per ABI.
- **C3 (V18).** Rewrite supporting rule 7 in section 1.3. Target 36 keeps the large-screen opt-out but (a) disables the edge-to-edge opt-out, (b) turns predictive back on by default, (c) ignores `elegantTextHeight` and drops the Arabic "UI font", so Arabic line heights must be tested at target 36.
- **C4 (V31).** State that an individual full-distribution account needs a government photo ID, a proof-of-address document, and a verified email and phone number. Add the package-name priority rule and the advice to register the final package name before any public APK exists.
- **C5 (V56).** Downgrade the PayPal row from [K] to [U] and add the Yemen PayPal site as evidence that accounts exist; capability unknown.
- **C6 (V43).** Add jlibtorrent as a torrent wrapper candidate with stated 16 KB compatibility and minimum SDK 24. Open question 5.5 on libtorrent4j stays open.
- **C7 (V39).** Update OkHttp to 5.5.1 as the latest version seen; keep "no HTTP/3".
- **C8 (V48).** Expand the FFmpeg row with the full FFmpeg LGPL checklist and add codec patents as a separate legal risk.
- **C9 (V7).** Remove `systemExempted` from any list that could be read as a download host, or add a warning that it is not one.
- **C10 (V2).** Note that Google describes the timeout failure both as a fatal exception and as an ANR.
- **C11 (V46).** Note that yt-dlp's PyInstaller binaries are GPLv3+; only the source and wheel are pure Unlicense.
- **C12.** Section 4.3 item 5 says "never download executable code outside the APK". Section 5.3 item 6 and section 6.2 allow signed extractor updates. Reconcile: either the extractor is data-only rules, or the rule is "no unsigned code, and no native code outside the APK".
- **C13.** Section 7.1 lists IDM at US$24.95 with tiers unknown. Team 2 confirmed US$11.95 for one year and US$24.95 lifetime from the vendor's purchase page. Team 2 and Team 8 both give US$3.99 for 1DM+, which Team 7 marks unknown. Align.
- **C14.** Add Paddle's buyer-side block (V53) to section 7: a foreign entity using Paddle still could not sell to customers in Yemen.

**Team 8**

- **C15.** Strike the "Result" column of section 6 and adopt the board's table (section 5).
- **C16.** Innovation 3: replace "resume on boot" with "after reboot, resume through a persisted job where the system re-runs it, otherwise a one-tap notification" (V63).
- **C17.** Innovations 16 and 33: remove SMS reading and SMS intake from the candidate list, or restrict them to manual paste of the operator's reply (V68).
- **C18.** Market table: Loader Droid is discontinued (Team 4: last store update January 2019), not "possibly delisted". "Motrix Next" is now Rayburst (Team 3). Download Navi is stalled rather than formally discontinued (Team 4: last commit May 2025).
- **C19.** FDM row: Team 8 gives an update date of 17 Sep 2026 and rating 4.7; Team 4 gives a Play update of 31 Jul 2026, an APKMirror build of 22 Sep 2026, and about 4.8. Re-read and reconcile.
- **C20.** Section 7 priorities must be relabelled as hypotheses pending the missing sources listed in Team 8's own section 0.

---

## 4. Missing considerations

| # | Consideration | Why it matters to this product | Source |
|---|---|---|---|
| M1 | UIDT jobs require a network constraint | Shapes the job design and Wi-Fi-only logic | https://developer.android.com/reference/android/app/job/JobInfo.Builder |
| M2 | Android 15, all apps: when an app is put in the stopped state the system cancels its pending intents, and `BOOT_COMPLETED` arrives only after the user launches the app again | Scheduler alarms and boot resume vanish after a force stop. Board member recollection — unverified: some OEM skins treat swipe-away as a force stop. | https://developer.android.com/about/versions/15/behavior-changes-all |
| M3 | Android 15, all apps: network requests begun outside a valid process lifecycle fail with host-lookup or socket errors | Every engine request must run inside a job or foreground service; stray retries from a cached process will fail and look like network faults | same |
| M4 | Target 36: edge-to-edge opt-out removed; predictive back default; `elegantTextHeight` ignored and Arabic UI font discontinued; `scheduleAtFixedRate` catch-up change | Direct effect on an Arabic-first interface and on back handling in the built-in browser | https://developer.android.com/about/versions/16/behavior-changes-16 |
| M5 | Target 34: dynamically loaded DEX/JAR/APK files must be read-only; target 37 extends this to native libraries | Constrains "engine packs", plug-ins and runtime-updated extractors (Team 8 innovations 4-related and 31; Team 6 A03) | https://developer.android.com/about/versions/14/behavior-changes-14 ; https://developer.android.com/about/versions/17/behavior-changes-17 |
| M6 | Private Space (Android 15): apps installed there are stopped when the space is locked and cannot run foreground or background work | A user who installs the app in Private Space loses all downloads on lock; the app should detect and warn | https://developer.android.com/about/versions/15/behavior-changes-all |
| M7 | Photo and media permissions: neither report mentions `READ_MEDIA_*` or selected-photos access (`READ_MEDIA_VISUAL_USER_SELECTED`); Android 16 pre-selects app-owned photos in the picker | Needed for any built-in file manager, gallery or "share downloaded file" feature that works without all-files access | https://developer.android.com/about/versions/14/behavior-changes-14 ; https://developer.android.com/about/versions/16/behavior-changes-16 |
| M8 | Play Protect: old-target-SDK warning (more than two levels below the device); unknown-app scan prompt that an appeal cannot clear; blocked permission set also covers notification listener and accessibility | Sets a floor for target SDK each year; fixes the list of permissions the app must never declare | https://developers.google.com/android/play-protect/warning-dev-guidance |
| M9 | Developer verification: individual identity documents; package-name priority by install share; an "open-source registry" path is listed on the overview page | A Yemen resident must hold acceptable ID and proof of address; clones could contest a package name; the open-source path may suit a GPL build | https://developer.android.com/developer-verification/guides/full-distribution ; https://developer.android.com/developer-verification/guides/android-developer-console ; https://developer.android.com/developer-verification (the registry guide itself could not be fetched) |
| M10 | 16 KB pages apply to every native library: Team 7 covers this, but does not record that jlibtorrent states compliance and that Team 6 reports youtubedl-android 0.18.0 added it | Removes two "unknown" items from the stack risk list | https://github.com/frostwire/frostwire-jlibtorrent ; `team6_media_capture.md` line 302 |
| M11 | Background-audio hardening (Android 17) | Built-in player and audible completion alerts need a foreground service with the right capability | https://developer.android.com/about/versions/17/behavior-changes-all |
| M12 | Android 16 quota change versus UIDT: documentation does not state the interaction | Must be tested before UIDT is treated as quota-free on Android 16+ | https://developer.android.com/about/versions/16/behavior-changes-all |
| M13 | Sanctions and export exposure of a Yemen-based developer: US programme is list-based (V36); Google refuses verification to developers in sanctioned countries without naming them (V34); GitHub does not name Yemen (V69); payment providers exclude Yemen (V53–V55) | Each third party applies its own screening. Area of residence (Sana'a versus Aden) may matter after the 2025 designations reported by Team 7's MERIP source. Needs counsel. | URLs in V34, V36, V53–V55, V69 |
| M14 | Encryption export rules for software hosted on US services | Board member recollection — unverified: publicly available open-source encryption software has a notification-based exemption under US export rules; closed binaries are treated differently. Counsel to confirm. | none |
| M15 | Code signing | Android APKs are self-signed; no certificate authority or paid certificate is involved, so there is no code-signing purchase to be blocked. The exposure is key custody and the verification registry (V32). Board member recollection — unverified for the first sentence. | V32 |
| M16 | Paying the US$25 verification fee from Yemen | The FAQ says payment methods were to be announced at console launch; none are documented | https://developer.android.com/developer-verification/guides/faq |
| M17 | Supply chain of the self-updater: Team 7 covers signed manifests, signer check and version monotonicity. Missing: rotation plan for the manifest key, update size on metered links, and how offline APK hand-over between phones (Team 8 innovation 31) interacts with verification and the advanced flow | Yemen users pay per megabyte; an updater that pulls full APKs is a cost | Team 7 section 4.3; V33 |
| M18 | FFmpeg patents and the complete LGPL checklist | Commercial distribution with H.264/HEVC/AAC software codecs may attract licence claims | https://ffmpeg.org/legal.html |
| M19 | yt-dlp runtime needs: Python 3.11+, JavaScript runtime, yt-dlp-ejs | APK size and update volume for low-data users; conflicts with Team 7's 25 MB base-APK target unless optional | https://github.com/yt-dlp/yt-dlp |
| M20 | Installed Android versions and phone models in Yemen | Team 7 proposes minimum SDK 26; no report holds data on the client's device base. Team 8 lists this as an open question. | none found |
| M21 | Android TV and Auto: covered by Team 7 (TV recommended as a later separate UI; Auto out of scope; verification not enforced on TV off-Play) | No gap; recorded for completeness | Team 7 section 8.6; V29 |
| M22 | Crash and analytics choice: covered by Team 7 (ACRA or self-hosted Sentry, opt-in). Missing: who hosts it and under which jurisdiction, given M13-type account risk for a Yemen operator | A hosted account can be closed by de-risking just like a payment account | Team 7 section 6.3 |
| M23 | OEM restrictions: Team 7 has the ranking but no per-vendor steps and no vendor install-time checks | Board member recollection — unverified: some vendor skins add their own install scanners and confirmation timers for sideloaded APKs | https://dontkillmyapp.com/ (not re-fetched) |
| M24 | Accessibility and Arabic RTL: both reports cover the basics. Missing: M4's font change, and a decision on whether Arabic help content ships inside the APK (size) | Client-facing quality | M4 |

---

## 5. Innovation challenge table (Team 8 section 6)

Status key: NOT FOUND (survives against all eight reports) / EXISTS in a named product / PARTIAL (a narrower or manual form exists, or it exists only on desktop).
Feasibility is for a sideloaded Android app under the rules verified above. Value is for users on weak, costly or unstable connections.
Evidence lines refer to files in `/home/claude/research/`.

Result: 15 NOT FOUND, 8 EXISTS, 27 PARTIAL.

| # | Innovation | Status | Evidence | Feasibility | Value |
|---|---|---|---|---|---|
| 1 | Automatic link re-capture | PARTIAL | EagleGet refreshes expired links automatically on desktop (team3 line 627, 830); Gopeed "listen for URL update" waits for a matching new URL (team4 line 424); FDM, 1DM, AB DM manual | Medium (hidden WebView must run while the app has a valid lifecycle; logins and captchas break it) | High |
| 2 | Verified resume by overlap re-fetch | PARTIAL | Validator checks exist: AB DM reports ETag mismatch and size change (team4 line 579); aria2 piece-hash integrity check (team3 line 32). Overlap compare itself not found | High | High |
| 3 | Outage-safe journaling, resume on boot | PARTIAL | IDM saves positions several times a minute and resumes after power failure (team2 line 109); 1DM auto-resumes after process death (team2 line 455); ADM and Download Navi autostart at boot (team1 line 167, team4 line 273) | High for journaling; Low for automatic boot resume (V4) | High |
| 4 | Charge-aware rules | EXISTS in Download Navi | Charging-only rule and battery-threshold pause (team4 lines 268–269); Media3 download requirements (team6 line 165). Thermal back-off not found | High | High |
| 5 | Trickle mode for very slow links | NOT FOUND | Only generic timeout and part-count settings (team4 line 255) | High | High |
| 6 | Stall watchdog | EXISTS in aria2 / Aria2App; FDM | aria2 drops connections under a speed floor (team3 line 49) and Aria2App embeds aria2 on Android (team4 section 8); FDM demotes slow or stalled items (team4 line 68) | High | High |
| 7 | Captive-portal detector | PARTIAL | AB DM has a specific "HTML instead of file" error with advice (team4 line 579). Portal sign-in prompt not found | High | High |
| 8 | Adaptive connection count on Android | PARTIAL | AB DM Android re-splits the largest part dynamically (team4 line 523); aria2 auto-tunes concurrent downloads from bandwidth (team3 line 171); desktop Brisk, Surge | High | Medium |
| 9 | Dual-network download | EXISTS in Turbo Download Manager | Wi-Fi + cellular + Ethernet for one file (team4 lines 106, 1307). Per-network byte limits not found | Medium (two jobs or a service; carrier billing risk) | Medium (costly data is the constraint) |
| 10 | Mirror discovery and failover in a phone UI | PARTIAL | Aria2App on Android accepts mirrors and Metalink (team4 section 8); Gopeed GitHub mirrors (team4 line 1311). Mirror discovery not found | Medium | Medium |
| 11 | Pre-flight storage check | PARTIAL | Download Navi shows size and free space and errors if insufficient (team4 line 237); 1DM gives a clear FAT32 error (team2 line 464); JDownloader checks space first (team3 line 291). SD speed test and merge overhead not found | High | High |
| 12 | Streaming extraction | PARTIAL | Download Accelerator Plus desktop previews and extracts ZIP during download (team3 line 687). Not found on Android | Medium (ZIP yes; RAR/7z solid archives hard) | High on low-storage phones |
| 13 | Data-budget ledger with expiry | PARTIAL | 1DM daily download limit / data usage limit, app-only or whole device (team2 line 461); IDM "N MB per M hours" quota (team2 line 118). Package size plus expiry per SIM not found | High (app's own usage); Medium (whole-device usage needs usage-access permission, which is a restricted setting for sideloaded apps) | High |
| 14 | Cost preview in local currency | NOT FOUND | — | High | High |
| 15 | Spend history per file, site, day | NOT FOUND | ADM has past-download statistics per one review (team1 line 67); no cost history | High | Medium |
| 16 | Balance reading from SMS/USSD | NOT FOUND | — | Low (V37: SMS permissions get a sideloaded APK blocked; contradicts Team 7 section 6.3) | Medium |
| 17 | Tariff-window scheduling | PARTIAL | Clock schedulers (ADM, 1DM, FDM, AB DM weekday scheduler, team4 line 553); JDownloader scheduler changes speed by time (team3 line 399); Aria2App switches profile by SSID (team4 line 1313) | Medium (exact alarms are user-granted; alarms cannot start UIDT) | High |
| 18 | Deadline planner | NOT FOUND | — | Medium | Medium |
| 19 | Learned speed map | NOT FOUND | aria2 keeps per-server speed statistics (team3 line 59), which is a different thing | High | Medium |
| 20 | Preview before you pay | EXISTS in 1DM; Turbo DM | 1DM audio/video preview before download (team2 line 565); Turbo DM play while downloading (team4 line 136); IDM lists ZIP contents before download (team2 line 273) | High | High |
| 21 | Pick files inside a remote ZIP | PARTIAL | FDM 3.9 partial ZIP download and DAP ZIP preview on desktop (team3 lines 451, 828); IDM ZIP preview (team2 line 273). Team 2 notes no Android equivalent (line 727) | High (range requests on the central directory) | High |
| 22 | Smaller-variant advisor | PARTIAL | Quality pickers and audio-only modes in media downloaders (team4 lines 1192, 1219; team6 line 127); Team 8 itself cites size per format in Seal | High | High |
| 23 | Duplicate guard | EXISTS in ADM, AB DM (by link/name) | ADM duplicate detection (team1 line 61); AB DM four-way duplicate resolution (team4 line 1312); JDownloader duplicate manager (team3 line 326). Hash-based check not found | High | High |
| 24 | Delta updates for large files | NOT FOUND | rsync support is absent everywhere (team5 line 208) | Low (needs server-side metadata) | Medium |
| 25 | Polite mode by latency | PARTIAL | FDM manual traffic presets (team4 line 66). Board member recollection — unverified: BitTorrent's uTP transport already backs off on delay | Medium | Medium |
| 26 | Torrent upload inside the data budget | PARTIAL | Ratio and time seeding limits in Gopeed Android (team4 line 434) and desktop clients (team5 lines 121–122). Byte-based limit tied to a budget not found | High | High |
| 27 | Built-in offline sharing | NOT FOUND in a download manager | Exists in sharing apps; Team 5 lists it as unverified (line 255) | Medium (Wi-Fi Direct and hotspot APIs need the nearby-devices permission, or location on older versions — board member recollection, unverified; OEM variance) | High |
| 28 | One-step hand-off of an unfinished download | PARTIAL | 1DM exports an unfinished download plus partial file for another device (team2 line 628); aria2 session files (team3 line 166) | Medium | Medium |
| 29 | Relay download through another phone | PARTIAL | Aria2App DirectDownload from a server to the phone (team4 line 1313); FDM desktop remote control from Android (team3 line 435) | Medium | High |
| 30 | "Someone nearby already has it" | PARTIAL | BitTorrent local peer discovery does this for torrents (team5 line 43; team3 line 115) | Low to Medium (privacy; local-network permission at target 37) | Medium |
| 31 | Offline app and engine updates phone-to-phone | NOT FOUND | — | Medium (M5 read-only rule; verification and advanced flow apply to the receiving phone) | High |
| 32 | Household download server with aria2-compatible API | EXISTS in Aria2Android / Aria2App; Gopeed | Aria2Android runs an aria2 server on the device (team4 section 8); Gopeed Android has a REST API (team4 line 463). Household web UI not found | Medium (long-running server hits the 6 h cap; local-network permission) | Medium |
| 33 | Remote intake by chat bot or SMS | PARTIAL | pyLoad remote control over IRC/XMPP on desktop (team3 line 746); PikPak Telegram bot (Team 8) | Low for SMS (V37); Medium for a bot (needs a persistent connection) | Low |
| 34 | Helper-machine shrinking | PARTIAL | Real-Debrid returns transcoded stream links (team5 line 296); BiglyBT media conversion (team5 line 145) | Medium (needs a second machine most target users lack) | Medium |
| 35 | Agent/automation interface on Android | EXISTS in Gopeed | MCP endpoint, REST, webhooks on Android (team4 lines 463–465); ADM and 1DM intents (team1 line 86; team2 line 673) | High | Low |
| 36 | Natural-language rules | NOT FOUND | — | Medium (on-device model size, or data cost if remote) | Low |
| 37 | "What is this file?" card | PARTIAL | IDM file-info dialog with ZIP preview (team2 lines 273, 290); 1DM preview (line 565). Summary and reputation not found | Medium | Medium |
| 38 | Plain-language failure explainer with fixes | EXISTS in AB Download Manager | Explanation and suggested fix for each error class (team4 lines 579, 1312); Seal troubleshooting page (line 953). One-tap fix buttons not confirmed | High | High |
| 39 | Learned auto-categorise and rename | PARTIAL | IDM categories by type and site (team2 lines 261–264); JDownloader Packagizer rules (team3 line 335); ADM cataloguing (team1 line 195). Learning not found | High for rules; Medium for learning | Low |
| 40 | Legitimate-source finder | PARTIAL | One desktop vendor claim (Team 8); Aria2App torrent meta-search (team4 section 8) | Low (legal exposure: Team 7 says do not index or search content) | Low |
| 41 | Trust report | PARTIAL | Hashes in ADM, 1DM, Turbo DM (team1 line 59; team2 line 623; team4 line 1307); sidecar checksum compare in JDownloader via Metalink (team6 line 275) | Medium | Medium |
| 42 | Built-in split-APK/OBB installer | PARTIAL | ADM installs plain APKs after download (team1 line 199). Split formats not found in any manager | Medium (Play Protect may treat an installer-downloader as risky; Team 7 section 4.4) | Medium |
| 43 | Universal "watch this source" | PARTIAL | YTDLnis observes channels (Team 8); Folx RSS auto-download (team3 line 729); LibreTorrent RSS on Android (team5 line 23); Gopeed tracker subscriptions | Medium (periodic work is quota-bound) | Medium |
| 44 | Model/dataset repository mode | NOT FOUND on Android | Ghost Downloader 3 accelerates Hugging Face mirrors on desktop (team4 line 1278) | High | Low for the target market |
| 45 | Open-access paper fetch by DOI | NOT FOUND | — | High | Low to Medium |
| 46 | Offline library packs catalogue | NOT FOUND in a download manager | — | Medium (catalogue upkeep) | High |
| 47 | Background-survival wizard with self-test | PARTIAL | AB DM permission wizard with reasons (team4 line 599); 1DM guidance with dontkillmyapp link (team2 line 666); ADM warnings (team1 line 225). Automated self-test not found | High | High |
| 48 | Arabic-first interface | PARTIAL | ADM ships Arabic with reported truncation (team1 lines 300–301); IDM lists Arabic, Farsi, Hebrew (team2 line 380). Quality unverified everywhere | High | High |
| 49 | Screen-reader-complete experience | NOT FOUND as a designed feature | ADM appears on a blind-users software site, suggesting basic usability (team1 line 302) | High | Medium |
| 50 | Simple/expert mode with bundled Arabic help | NOT FOUND | Complexity complaints only (team1 line 331) | High | High |

Board reading: the surviving items cluster in data economy (14, 15, 18, 19), offline distribution (27, 31, 46) and usability (5, 49, 50). These are cheap to build and fit the market. The headline "reliability" items (1–12) are mostly prior art; the opportunity there is doing them together and well, not being first.

---

## 6. Contradictions between reports

| # | Contradiction | Files | Board position |
|---|---|---|---|
| X1 | Dual-network download "not found in any app" versus Turbo DM multi-network boost | team8 §6 #9; team4 lines 106, 1307 | Team 4 is sourced; Team 8 is wrong |
| X2 | MCP "not found on Android" versus Gopeed Android MCP endpoint | team8 §6 #35; team4 line 464 | Team 4 is sourced; Team 8 is wrong |
| X3 | "No app has a budget or cap" versus 1DM daily and data-usage limit | team8 §1 #6, §6 #13; team2 line 461 | Team 8 overstated; expiry and cost remain new |
| X4 | "Explainer with fixes not found" versus AB DM error explanations | team8 §6 #38; team4 line 579 | Team 8 is wrong |
| X5 | Charge rules "partial (ADM)" versus Download Navi charging-only and battery threshold | team8 §6 #4; team4 lines 268–269 | Team 8 incomplete |
| X6 | Developer verification scope: "unverified apps installable only via ADB or a 24-hour flow" from 30 Sep 2026 versus "participating stores only for now" | team6 line 357; team7 §4.1 | Team 7 matches Google's FAQ (V28) |
| X7 | Python version in youtubedl-android: 3.8 versus 3.11.10; 16 KB status unknown versus added in 0.18.0 | team7 §5.1, §5.5; team6 line 302 | Team 6 is better sourced (V45) |
| X8 | Torrent wrapper 16 KB status unknown versus jlibtorrent states compliance | team7 §5.5; team5 line 23 | Team 5 confirmed (V43) |
| X9 | "Never download executable code outside the APK" versus runtime-updated extractor (Team 7's own options, Team 6 calls engine self-update essential, Team 8 innovation 31 engine packs) | team7 §4.3, §5.3, §6.2; team6 line 57; team8 §1 #4 | Unresolved; needs a client decision (D1) and correction C12 |
| X10 | "Never: SMS, accessibility" versus SMS/USSD reading and SMS intake, and accessibility-based link capture | team7 §6.3; team8 §6 #16, #33; team2 lines 713, 733; team3 line 893 | Team 7 is right for a sideloaded APK (V37). Team 3's remark that this is acceptable off-Play is wrong. |
| X11 | Boot behaviour: "resume on boot", "foreground service start from alarm", `dataSync` daemon versus the Android 15 boot restriction and 6 h cap | team8 §6 #3; team2 line 723; team3 line 896; team7 §1 | Alarm-started service is allowed (V6) within the 6 h budget; boot-started `dataSync` is not (V4) |
| X12 | Never request location versus hotspot/Wi-Fi Direct sharing | team7 §6.3; team8 §6 #27 | Board member recollection — unverified: these APIs need nearby-devices or location permission. Verify before promising the feature. |
| X13 | 1DM+ price unknown versus US$3.99; IDM tiers unknown versus US$11.95 and US$24.95 | team7 §7.1; team2 lines 87, 432; team8 §3.1 | Team 2 read vendor pages |
| X14 | FDM update date and rating; Loader Droid status; Motrix Next name; Download Navi status | team8 §3.1–3.3; team4 lines 44, 159, 218; team3 line 249 | See C18, C19 |
| X15 | Overlay bubble suggested for clipboard capture versus overlay on the restricted-settings list | team3 line 893; team7 §4.2 | Team 7's caution stands; treat overlay as optional |
| X16 | Team 7's 25 MB base-APK target versus bundling Python, yt-dlp, a JavaScript runtime and FFmpeg | team7 §8.2; team6 lines 302, 363 | Compatible only if extraction is an optional module |
| X17 | Team 8 innovation 42 mentions silent install through Shizuku; Team 7 limits `REQUEST_INSTALL_PACKAGES` to self-update and warns Play Protect may flag an app that installs APKs | team8 §4; team7 §4.4, §6.3 | Security lead to rule before the feature is planned |

---

## 7. Decisions only the client can make

### D1. Licence model: open source or closed

| Option | Consequences |
|---|---|
| (a) Whole app under GPL-3.0 | May link youtubedl-android, NewPipeExtractor, aria2 and reuse GPL code. Source must be offered to every recipient. Anyone may rebuild without paying, so revenue comes from donations, services or convenience. The verification "open-source registry" path may apply (M9, details unread). |
| (b) Closed core plus separate optional GPL companion APK or process talking over intents/IPC | Keeps the core proprietary. Whether this is far enough apart to avoid GPL obligations is legally uncertain and depends on how intimate the interface is; counsel must decide. Two packages to register, sign and update. |
| (c) Closed core; user installs or downloads a third-party GPL tool themselves (for example a separately distributed yt-dlp package) | Lowest licence exposure for the developer if the app ships none of it. Legal uncertainty remains if the app automates the download. Extra steps and data cost for users; M5 read-only rules apply to anything loaded dynamically. |
| (d) Closed core with own extractor (generic stream sniffing plus Media3) and permissive libraries only | No GPL question. Weakest site coverage; continuous maintenance. FFmpeg, if used, under the full LGPL checklist (C8). |

Team 7 recommends (d) plus (b). The board accepts that as a working assumption only after counsel has reviewed (b).

### D2. Monetisation

| Option | Consequences |
|---|---|
| Free with one-time Pro unlock (Team 7 proposal, US$4.99–9.99 test range) | Needs a working payment route (D3) and offline licence keys; piracy expected. Comparable prices confirmed by Team 2: 1DM+ US$3.99, IDM US$24.95 lifetime. |
| Free with donations | Compatible with D1(a). Donation platforms' payouts to Yemen are unverified. |
| Advertising | Rejected by both teams' evidence (top complaint in reviews; security reputation). |
| Subscription for a server-side service (relay, remote fetch) | Only with a real recurring cost; adds hosting, legal and payment exposure. |

### D3. Payment route

| Option | Verified status | Consequences |
|---|---|---|
| Paddle | Excludes Yemen sellers and blocks buyers in unsupported regions (V53) | Not usable, even through a foreign entity, for customers in Yemen |
| Lemon Squeezy | Closing 31 Mar 2027; blocks Yemen purchases (V54) | Not usable |
| Stripe under a foreign entity (UAE is supported) | Yemen unsupported; UAE supported (V55) | Needs a lawful foreign company, bank account and tax advice; buyer-side acceptance of Yemeni cards untested |
| PayPal | Yemen site exists; merchant capability unknown (V56) | Test with a real account before relying on it |
| Gumroad | Unverified (V57) | Depends on Stripe or PayPal payout |
| Google Play Billing through a Play-listed companion | Yemen merchant registration supported (V35) | Play content policy applies to whatever is listed; risk of removal |
| Regional resellers, mobile-credit transfer, exchange houses, issuing licence keys | Used by IDM per Team 7 (not re-checked, V58) | Works for local buyers; manual operations; fraud and reconciliation burden |
| Stablecoins or other crypto | Unverified (V58) | Narrow buyer base; sanctions-screening and local-law questions for counsel |
| Trusted partner abroad as publisher | Not verifiable by research | Fast; contract and trust risk; partner's identity becomes the verified developer |

### D4. Developer-verification registration

| Option | Consequences |
|---|---|
| Register as an individual (full distribution, US$25) | Needs government photo ID, proof of address, verified phone and email (V31). Ties the client's legal identity to a media-capable downloader. Eligibility and fee payment from Yemen are unknown (M16). |
| Register through a foreign organisation | Needs a D-U-N-S number (up to 28 days per the FAQ), verified website and company documents. Aligns with the Stripe route in D3. |
| Register through a Play Console account | Yemen is supported for Play registration (V35); Play accounts register off-Play packages too. Subject to Play account enforcement. |
| Limited distribution only | Free, no ID, but capped at 20 devices: suitable for testing, not for a product. |
| Do not register | Works today outside the four countries and outside the seven stores (V28). After the 2027 global phase each user needs ADB or the one-day advanced flow, and updates fail when that flow is off (V33). |

Whichever option is chosen: fix the final package name now, generate and back up the signing key, and register before the first public APK (V32).

### D5. Smaller decisions that follow

- Minimum Android version (needs data on the client's users, M20).
- Whether site-specific media extraction ships at all, given V60.
- Which features in section 5 the client values; the board's value column is a judgement, not evidence.

---

## 8. Remediation orders

**To Team 7 (before the build plan uses the report)**

1. Apply corrections C1–C14.
2. Add a section covering M2, M3, M5, M6, M7, M8 with the cited sources.
3. Re-verify by fetching: Media3 and GeckoView licence files (V49, V50); the FFmpegKit repository state (V52); the developer-verification open-source registry guide (M9); the `cronet-transport-for-okhttp` limitations.
4. Define device tests, with pass criteria, for: persisted UIDT after reboot; UIDT under the Android 16 quota change (M12); foreground-service network access in deep Doze; behaviour after force stop (M2); Arabic text rendering at target 36 (M4).
5. Resolve X9 with one written rule on code and data loaded after install.
6. Produce a one-page payment fact sheet by live testing, not reading: PayPal Yemen account capabilities, the Android Developer Console sign-up and fee payment from the client's location, and one reseller route.

**To Team 8**

7. Apply corrections C15–C20.
8. Re-issue section 6 using the board's statuses, and add to each surviving item the permission and background cost from Team 7.
9. Remove or redesign innovations 16 and 33 (SMS); restate innovation 3 without boot-started services.
10. Fill the evidence gaps the team listed itself: Arabic-language reviews and forums, Reddit, XDA, 4PDA, and a real sample of Play reviews. Until then, label section 7 as hypotheses.
11. Ask the client directly for: operator bundle structures, night or free-hour offers, neighbourhood Wi-Fi voucher networks, common phone models and Android versions.

**To the programme lead**

12. Do not start architecture on media extraction or payments until D1, D3 and D4 are answered by the client and reviewed by counsel.
13. Circulate section 6 (contradictions) to Teams 2–6 so each corrects its own side.

---

## 9. Limits of this review

- GitHub API access was unavailable; licences were read from repository pages or licence files, one fetch each.
- Pages that could not be fetched: the Android Authority first-wave article, the Media3 repository page, the open-source registry guide.
- Four web searches were used. The Yout v. RIAA status after April 2026 and PayPal's capabilities in Yemen remain open.
- Other teams' reports were used as evidence for the innovation table without re-verifying their sources. A status of EXISTS means "documented by a sibling team with a cited source", not "tested by the board".
- No app was installed or tested.
